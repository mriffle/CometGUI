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
redirected, broken or timeout; a 429 (or, since unit 16l, a 503) is never
shared and never a pass: the link that met it is re-queued behind the
host's wait, and every other link waiting on the same target is re-queued
behind the same per-host wait.  Where an anchor IS checked (any page outside
``linkcheck_anchors_ignore_for_url``) the anchor is part of the request's
identity, so each such link is still fetched and its anchor looked for.

A Retry-After past the limit is refused (PHASE-16 unit 16g, tier 1's ruling
of 2026-12-05).  Sphinx 9.0.4 honours a 429's Retry-After -- seconds or an
HTTP-date -- with no cap: ``linkcheck_rate_limit_timeout`` bounds only the
wait it chooses itself when there is no header.  A host asking for an hour
would hold the check for an hour.  So a 429 whose Retry-After asks for a wait
longer than ``linkcheck_rate_limit_timeout`` (docs/conf.py: 600 s) -- or one
that cannot be compared with it -- is not waited for: that link is reported
broken, its row naming the header and the wait asked, and the check goes on
with the other links.  The bound is the limit itself, the same bound Sphinx
puts on one wait of its own choosing; a wait within it is honoured as before.
A 503 is red unless the bounded retry recovers it, as a 429 is (PHASE-16 unit
16l, tier 1's ruling p16b-owner-1206, item 3).  Sphinx 9.0.4 does not retry a
503 and reports it "ignored" ('service unavailable'), which the grading
passed: a link whose host was down was never a failure.  "Ignored" is never a
pass.  So a link Sphinx reports ignored for a 503 is put through the 429's
rules here, with the 503's own Retry-After: a wait asked for past the limit,
or one that cannot be compared with it, is not waited for -- the link is
reported broken at once, its row naming the 503, the header and the wait; a
wait within it is taken by Sphinx's own ``limit_rate`` (the header's, or
Sphinx's own 60 s doubling, each wait at most the limit) and the link asked
again; and when ``limit_rate`` will wait no longer (no Retry-After and the
next doubling past the limit) the link is reported broken, its row naming
the 503.  A 503 that a wait turns into an answer is that answer.  To read the
503's status, Retry-After and final URL, which Sphinx's ``_check_uri`` does
not return, each worker's own session's ``request`` is wrapped to note the
last response it returned on that thread; nothing else about the request
changes.  nightly-linkcheck.sh also grades any row still "ignored" with
'service unavailable' broken, so a Sphinx release that changed the words
would not turn a 503 back into a pass.

This wraps two methods of Sphinx's linkcheck worker
(``HyperlinkAvailabilityCheckWorker._check_uri`` and ``limit_rate``) and, per
worker, its session's ``request``.  Sphinx is pinned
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
#: Per worker thread: why the last limit_rate call refused to wait, if it did.
_refusal = threading.local()
#: Per worker thread: (status, final URL, Retry-After) of the last response
#: the worker's session returned (unit 16l; read for a 503).
_last = threading.local()

#: What Sphinx 9.0.4's _check_uri reports for a 503: (_Status.IGNORED, this, 0).
SERVICE_UNAVAILABLE = "service unavailable"


def _reset_state():
    with _state_lock:
        _state.clear()
        _state.update(results={}, inflight={}, asked=0, own=0, shared=0, requeued=0,
                      refused=0, s503=0, s503_waited=0, s503_broken=0)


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


def _asked_wait(linkcheck, retry_after):
    """The wait in seconds a Retry-After value asks for, as Sphinx reads it.

    Mirrors ``limit_rate``: a number is a delay in seconds, otherwise an
    HTTP-date is the time of the next attempt.  None when the value is empty or
    neither (Sphinx then backs off by its own bounded rule).
    """
    if not retry_after:
        return None
    try:
        return float(retry_after)
    except ValueError:
        pass
    try:
        return linkcheck.rfc1123_to_epoch(retry_after) - time.time()
    except (ValueError, TypeError):
        return None


def _watch_session(worker):
    """Note, per thread, the status, final URL and Retry-After of each
    response the worker's own session returns (``requests.Session.head`` and
    ``get`` both go through ``request``).  The response itself is untouched."""
    session = worker._session
    if getattr(session, "_linkcheck_once_watched", False):
        return
    inner = session.request

    def request(method, url, **kwargs):
        response = inner(method, url, **kwargs)
        _last.response = (response.status_code, f"{response.url}",
                          response.headers.get("Retry-After", ""))
        return response

    session.request = request
    session._linkcheck_once_watched = True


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
            ("rfc1123_to_epoch", hasattr(linkcheck, "rfc1123_to_epoch")),
            ("HyperlinkAvailabilityCheckWorker.limit_rate", hasattr(worker_class, "limit_rate")),
            ("_Status.IGNORED", hasattr(getattr(linkcheck, "_Status", None), "IGNORED")),
            ("_Status.BROKEN", hasattr(getattr(linkcheck, "_Status", None), "BROKEN")),
            ("HyperlinkAvailabilityCheckWorker.__init__ setting self._session",
             "self._session = " in inspect.getsource(worker_class.__init__)),
            ("_check_uri reporting a 503 as (IGNORED, 'service unavailable')",
             f"return _Status.IGNORED, '{SERVICE_UNAVAILABLE}', 0"
             in inspect.getsource(worker_class._check_uri)),
        )
        if not present
    ]
    if not missing:
        parameters = list(inspect.signature(worker_class._check_uri).parameters)
        if parameters != ["self", "uri", "hyperlink"]:
            missing.append(f"_check_uri(self, uri, hyperlink) (found {parameters})")
        parameters = list(inspect.signature(worker_class.limit_rate).parameters)
        if parameters != ["self", "response_url", "retry_after"]:
            missing.append(f"limit_rate(self, response_url, retry_after) (found {parameters})")
    if missing:
        raise ExtensionError(
            "linkcheck_once: this Sphinx's linkcheck builder lacks "
            + ", ".join(missing)
            + ". Re-read sphinx/builders/linkcheck.py and scripts/linkcheck_once.py "
            "together before the link check runs again."
        )

    original = worker_class._check_uri
    original_limit_rate = worker_class.limit_rate
    rate_limited = linkcheck._Status.RATE_LIMITED
    broken = linkcheck._Status.BROKEN
    ignored = linkcheck._Status.IGNORED

    def limit_rate(self, response_url, retry_after):
        # Called by Sphinx's _check_uri on a 429 only, and by on_503 below for
        # a 503 (unit 16l).  None tells the caller not to wait: Sphinx then
        # reports the link broken with the 429's own message, on_503 with the
        # 503's.
        asked = _asked_wait(linkcheck, retry_after)
        bound = float(self.rate_limit_timeout)
        if asked is not None and not asked <= bound:
            _refusal.text = (
                f"Retry-After: {retry_after} asks for a wait of {asked:.0f} s, beyond the "
                f"{bound:g} s limit (linkcheck_rate_limit_timeout); not waited for"
            )
            return None
        return original_limit_rate(self, response_url, retry_after)

    def on_503(self, uri, hyperlink):
        # Sphinx reported this link ignored for a 503.  Grade it as a 429 is
        # graded (tier 1's ruling p16b-owner-1206, item 3): red unless the
        # bounded retry recovers it.
        seen = getattr(_last, "response", None)
        with _state_lock:
            _state["s503"] += 1
        if seen is None or seen[0] != 503:
            with _state_lock:
                _state["s503_broken"] += 1
            return (broken, "Sphinx reported 'service unavailable' (a 503), but linkcheck_once "
                    f"saw no 503 response (last: {seen!r}); never a pass", 0)
        _status, response_url, retry_after = seen
        said = f"503 Server Error: Service Unavailable for url: {response_url}"
        # The 429's own rule, word for word: the wrapped limit_rate above
        # refuses a Retry-After past the limit, else Sphinx's limit_rate waits
        # (the header's wait, or its own doubling, each at most the limit) or
        # declines to wait any longer.
        _refusal.text = None
        next_check = self.limit_rate(response_url or uri, retry_after)
        refused, _refusal.text = _refusal.text, None
        if refused is not None:
            with _state_lock:
                _state["s503_broken"] += 1
            return broken, f"{said} -- {refused}", 0
        if next_check:
            self.wqueue.put(linkcheck.CheckRequest(next_check, hyperlink), False)
            with _state_lock:
                _state["s503_waited"] += 1
            return rate_limited, "", 0
        with _state_lock:
            _state["s503_broken"] += 1
        return (broken, f"{said} -- still unavailable when the bounded wait ran out "
                f"({float(self.rate_limit_timeout):g} s limit, linkcheck_rate_limit_timeout); "
                "never a pass", 0)

    def _check_uri(self, uri, hyperlink):
        _watch_session(self)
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
                    _refusal.text = None
                    _last.response = None
                    result = original(self, uri, hyperlink)
                    refused, _refusal.text = _refusal.text, None
                    if refused is not None and result[0] == broken:
                        with _state_lock:
                            _state["refused"] += 1
                        result = (broken, f"{result[1]} -- {refused}", result[2])
                    elif result[0] == ignored and result[1] == SERVICE_UNAVAILABLE:
                        result = on_503(self, uri, hyperlink)
                    return result
                finally:
                    with _state_lock:
                        if result is not None and result[0] != rate_limited:
                            _state["results"][key] = result
                            _state["own"] += 1
                        del _state["inflight"][key]
                    event.set()
            event.wait()
            # The request in flight ended without a final answer (a 429 or a
            # 503 being waited out, or an exception).  Wait out the host's rate limit as Sphinx's own
            # worker loop would, or, if there is none, ask again ourselves.
            limit = self.rate_limits.get(urlsplit(uri).netloc)
            if limit is not None and limit.next_check > time.time():
                self.wqueue.put(linkcheck.CheckRequest(limit.next_check, hyperlink), False)
                with _state_lock:
                    _state["requeued"] += 1
                return rate_limited, "", 0

    _check_uri._linkcheck_once = True
    _check_uri.__wrapped__ = original
    limit_rate.__wrapped__ = original_limit_rate
    worker_class._check_uri = _check_uri
    worker_class.limit_rate = limit_rate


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
        asked, requeued, refused = _state["asked"], _state["requeued"], _state["refused"]
        s503, s503_waited, s503_broken = _state["s503"], _state["s503_waited"], _state["s503_broken"]
    _LOGGER.info(
        "%s %d link(s) answered over the network: %d by their own request, %d by an "
        "earlier identical request; %d distinct target(s); %d request(s) sent, %d of "
        "them without a final answer (a 429 or a 503); %d link(s) re-queued behind a host's wait; "
        "%d 429(s) reported broken for a Retry-After past the %g s limit; "
        "%d 503(s): %d waited out as a 429 is, %d reported broken",
        SUMMARY_PREFIX, own + shared, own, shared, targets, asked, asked - own, requeued,
        refused, float(app.config.linkcheck_rate_limit_timeout), s503, s503_waited, s503_broken,
    )


def setup(app):
    app.connect("builder-inited", _builder_inited)
    app.connect("build-finished", _build_finished)
    return {"version": "1.0", "parallel_read_safe": True, "parallel_write_safe": True}
