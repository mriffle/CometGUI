"""linkcheck_once -- the documentation link check asks each distinct target once.

A Sphinx extension, loaded by docs/conf.py, that acts only under the
``linkcheck`` builder (scripts/ci/nightly-linkcheck.sh).  Standard library and
Sphinx only, so it adds nothing to docs/requirements.txt.

Why (PHASE-16 unit 16a, measured 2026-12-05): Sphinx keeps one entry per
distinct *full* URI, anchor included, and asks the network once per entry.
The developer pages cite Comet's source by line, so one GitHub page such as
``https://github.com/UWPR/Comet/blob/v2026.02.2/Comet.cpp`` is linked under
many ``#L<n>-L<m>`` anchors, and docs/conf.py tells Sphinx not to check those
anchors (``linkcheck_anchors_ignore_for_url``).  Every one of those entries
therefore sends the very same request: 58 github.com links were 12 distinct
pages, one of them asked 38 times.  github.com answers a burst like that with
"429 Too Many Requests" and no Retry-After, Sphinx's wait doubles per 429 up
to ``linkcheck_rate_limit_timeout`` and then reports the link broken -- the
nightly check's intermittent red.

What this changes, and only this: when two links would send the same request
(same URL once the anchor Sphinx would not check is removed, same
authentication and headers), the request is sent once and its answer is
reported for every one of those links.  Every link still has its own row in
output.json with that answer; no link is skipped, ignored or added to
``linkcheck_ignore``.  An answer is shared only once it is final -- working,
redirected, broken, timeout, or Sphinx's own ignored (a 503); a 429 is never
shared and never a pass: the link that met it is re-queued by Sphinx as
before, and every other link waiting on the same target is re-queued behind
the same per-host wait.  Where an anchor IS checked (any page outside
``linkcheck_anchors_ignore_for_url``) the anchor is part of the request's
identity, so each such link is still fetched and its anchor looked for.

This wraps one private method of Sphinx's linkcheck worker
(``HyperlinkAvailabilityCheckWorker._check_uri``).  Sphinx is pinned
(requirements-dev.txt, docs/requirements.txt); if a Sphinx release changes the
pieces relied on here, the build fails at start-up naming what is missing
rather than checking links some other way.  ``bash
scripts/ci/nightly-linkcheck.sh --self-test`` proves the behaviour against a
loopback server.
"""

import inspect
import threading
import time
from urllib.parse import urlsplit

from sphinx.errors import ExtensionError
from sphinx.util import logging as sphinx_logging

_LOGGER = sphinx_logging.getLogger(__name__)

#: The line written to the build log at the end of a link check.  The
#: self-test and nightly-linkcheck.sh read it; keep the words in step.
SUMMARY_PREFIX = "[linkcheck-once]"

_state_lock = threading.Lock()
_state = {}


def _reset_state():
    with _state_lock:
        _state.clear()
        _state.update(results={}, inflight={}, asked=0, own=0, shared=0, requeued=0)


def _request_key(worker, linkcheck, uri):
    """The identity of the request Sphinx would send for ``uri``.

    Mirrors ``_check_uri``'s own steps: the anchor is dropped where Sphinx
    would not check it (``linkcheck_anchors_ignore``,
    ``linkcheck_anchors_ignore_for_url`` or ``linkcheck_anchors = False``);
    authentication and request headers are chosen by the full URI, so they are
    part of the key.
    """
    req_url, delimiter, anchor = uri.partition("#")
    if delimiter and anchor:
        if any(rex.match(anchor) for rex in worker.anchors_ignore):
            anchor = ""
        elif any(rex.match(req_url) for rex in worker.anchors_ignore_for_url):
            anchor = ""
    if anchor and worker.check_anchors:
        req_url = uri
    auth_index = next(
        (index for index, (pattern, _info) in enumerate(worker.auth) if pattern.match(uri)),
        None,
    )
    headers = linkcheck._get_request_headers(uri, worker.request_headers)
    return (req_url, auth_index, tuple(sorted(headers.items())))


def _install(linkcheck):
    worker_class = linkcheck.HyperlinkAvailabilityCheckWorker
    if getattr(worker_class._check_uri, "_linkcheck_once", False):
        return
    missing = [
        name
        for name, present in (
            ("HyperlinkAvailabilityCheckWorker._check_uri", hasattr(worker_class, "_check_uri")),
            ("_Status.RATE_LIMITED", hasattr(getattr(linkcheck, "_Status", None), "RATE_LIMITED")),
            ("CheckRequest", hasattr(linkcheck, "CheckRequest")),
            ("_get_request_headers", hasattr(linkcheck, "_get_request_headers")),
        )
        if not present
    ]
    if not missing:
        parameters = list(inspect.signature(worker_class._check_uri).parameters)
        if parameters != ["self", "uri", "hyperlink"]:
            missing.append(f"_check_uri(self, uri, hyperlink) (found {parameters})")
    if missing:
        raise ExtensionError(
            "linkcheck_once: this Sphinx's linkcheck builder lacks "
            + ", ".join(missing)
            + ". Re-read sphinx/builders/linkcheck.py and scripts/linkcheck_once.py "
            "together before the link check runs again."
        )

    original = worker_class._check_uri
    rate_limited = linkcheck._Status.RATE_LIMITED

    def _check_uri(self, uri, hyperlink):
        key = _request_key(self, linkcheck, uri)
        while True:
            with _state_lock:
                if key in _state["results"]:
                    _state["shared"] += 1
                    return _state["results"][key]
                event = _state["inflight"].get(key)
                owner = event is None
                if owner:
                    event = threading.Event()
                    _state["inflight"][key] = event
                    _state["asked"] += 1
            if owner:
                result = None
                try:
                    result = original(self, uri, hyperlink)
                    return result
                finally:
                    with _state_lock:
                        if result is not None and result[0] != rate_limited:
                            _state["results"][key] = result
                            _state["own"] += 1
                        del _state["inflight"][key]
                    event.set()
            event.wait()
            # The request in flight ended without a final answer (a 429, or an
            # exception).  Wait out the host's rate limit as Sphinx's own
            # worker loop would, or, if there is none, ask again ourselves.
            limit = self.rate_limits.get(urlsplit(uri).netloc)
            if limit is not None and limit.next_check > time.time():
                self.wqueue.put(linkcheck.CheckRequest(limit.next_check, hyperlink), False)
                with _state_lock:
                    _state["requeued"] += 1
                return rate_limited, "", 0

    _check_uri._linkcheck_once = True
    _check_uri.__wrapped__ = original
    worker_class._check_uri = _check_uri


def _builder_inited(app):
    if app.builder.name != "linkcheck":
        return
    from sphinx.builders import linkcheck

    _install(linkcheck)
    _reset_state()


def _build_finished(app, exception):
    if app.builder.name != "linkcheck" or not _state:
        return
    with _state_lock:
        own, shared, targets = _state["own"], _state["shared"], len(_state["results"])
        asked, requeued = _state["asked"], _state["requeued"]
    _LOGGER.info(
        "%s %d link(s) answered over the network: %d by their own request, %d by an "
        "earlier identical request; %d distinct target(s); %d request(s) sent, %d of "
        "them without a final answer (a 429); %d link(s) re-queued behind a host's wait",
        SUMMARY_PREFIX, own + shared, own, shared, targets, asked, asked - own, requeued,
    )


def setup(app):
    app.connect("builder-inited", _builder_inited)
    app.connect("build-finished", _build_finished)
    return {"version": "1.0", "parallel_read_safe": True, "parallel_write_safe": True}
