#!/usr/bin/env python3
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only
"""Maven's download retry on HTTP 429 and 503, shown against a local stub.

What it proves (PHASE-16 unit 7d round 4; tier 1's ruling of 2026-12-01 on
Maven Central's "429 Too Many Requests"): the policy in ``.mvn/maven.config``
-- Maven's own HTTP transport (maven-resolver-transport-http) retrying a
download on 429 and 503 only, honouring ``Retry-After``, a fixed number of
attempts and a bounded wait -- does what ``docs/developer/testing.rst`` says,
measured with a real ``mvn`` resolving one artefact from a stub repository on
127.0.0.1.  It is a DOWNLOAD retry: no test is ever run again.

Each case writes a throwaway project whose only dependency is an import POM
(``proof.cometgui:retry-bom:1``, the shape of the runner's failure on
``org.junit:junit-bom``), a throwaway ``settings.xml`` mirroring every
repository to the stub, and the project's own ``.mvn/maven.config``: a
byte-for-byte copy of the repository's (the policy under test), or, for the
two controls, that copy with the retry lines removed (Maven's defaults).
``mvn -B validate`` then resolves the import POM into a private local
repository under the work directory.  Nothing reaches a network host, the
repository's real repository list is never changed, and ``_build/m2repo`` is
never read or written.

Cases (each graded on Maven's exit status, its log, the stub's own count of
requests for the POM, and the wall clock):

* red -- 429 with ``Retry-After: 2`` that never clears: count+1 requests,
  "429" in Maven's log, within the bound;
* red -- 503 with no ``Retry-After`` that never clears: count+1 requests on
  the transport's own schedule (interval, 2 x interval, ...), within the bound;
* red -- 429 asking for ``Retry-After: 3600``, beyond the per-wait cap: one
  request, no wait (the bound is never stretched by a server's say-so);
* red -- 404 and red -- 500: one request each, never retried;
* green -- one 429 (``Retry-After: 1``) then the artefact: two requests;
* green -- 429 with no ``Retry-After`` for 45 seconds, then the artefact
  (Maven Central's 429 outlasted the defaults' 30 seconds on the runner);
* control -- that 45-second 429 with the setting removed: red, the defaults'
  four requests over about 30 seconds -- what the setting adds;
* control -- one 429 then the artefact with the setting removed: green, so
  the defaults already retry a single 429 (said, not hidden).
* green -- after a run that failed on a 429, the next run asks again (a 429
  is not remembered); red -- after a 404, the next run does not ask at all
  ("was cached in the local repository"): no retry policy reaches that one.

Usage::

    python3 scripts/ci/maven-retry-proof.py [--work DIR] [--only NAME ...]

Needs ``mvn`` on PATH (``. tools/env.sh``).  About four minutes, most of it the
cases that wait on purpose.  Exit status: 0 every case behaved as stated;
1 a case did not; 2 misuse.
"""

from __future__ import annotations

import argparse
import hashlib
import http.server
import re
import shutil
import subprocess
import sys
import threading
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
CONFIG = ROOT / ".mvn" / "maven.config"
PREFIX = "aether.connector.http.retryHandler."

GROUP, ARTIFACT, VERSION = "proof.cometgui", "retry-bom", "1"
POM_PATH = f"/repo/{GROUP.replace('.', '/')}/{ARTIFACT}/{VERSION}/{ARTIFACT}-{VERSION}.pom"
POM_BYTES = (
    "<?xml version=\"1.0\"?>\n<project><modelVersion>4.0.0</modelVersion>"
    f"<groupId>{GROUP}</groupId><artifactId>{ARTIFACT}</artifactId><version>{VERSION}</version>"
    "<packaging>pom</packaging></project>\n").encode("ascii")
PROJECT = (
    "<?xml version=\"1.0\"?>\n<project><modelVersion>4.0.0</modelVersion>"
    "<groupId>proof.cometgui</groupId><artifactId>retry-proof</artifactId><version>1</version>"
    "<packaging>pom</packaging><dependencyManagement><dependencies><dependency>"
    f"<groupId>{GROUP}</groupId><artifactId>{ARTIFACT}</artifactId><version>{VERSION}</version>"
    "<type>pom</type><scope>import</scope></dependency></dependencies></dependencyManagement>"
    "</project>\n")
SETTINGS = (
    "<?xml version=\"1.0\"?>\n<settings><mirrors><mirror><id>stub</id><mirrorOf>*</mirrorOf>"
    "<url>http://127.0.0.1:{port}/repo</url></mirror></mirrors></settings>\n")

#: Slack on every wall-clock bound: a JVM start and Maven's model building.
SLACK_SECONDS = 60


def policy() -> dict[str, str]:
    """The retry properties .mvn/maven.config sets, by their short name."""
    found = {}
    for raw in CONFIG.read_text(encoding="utf-8").splitlines():
        line = raw.strip()
        match = re.fullmatch(r"-D" + re.escape(PREFIX) + r"(\w+)=(\S+)", line)
        if match:
            found[match.group(1)] = match.group(2)
    return found


class Stub(http.server.ThreadingHTTPServer):
    """A repository on 127.0.0.1 that answers the POM as its mode says, and logs every request."""

    daemon_threads = True

    def __init__(self):
        super().__init__(("127.0.0.1", 0), Handler)
        self.lock = threading.Lock()
        self.reset(("ok",))

    def reset(self, mode):
        with self.lock:
            self.mode = mode
            self.started = None
            self.pom_requests = []
            self.log = []

    def answer(self, path: str) -> tuple[int, dict[str, str], bytes]:
        body = {POM_PATH: POM_BYTES,
                POM_PATH + ".sha1": hashlib.sha1(POM_BYTES).hexdigest().encode("ascii"),
                POM_PATH + ".md5": hashlib.md5(POM_BYTES).hexdigest().encode("ascii")}.get(path)
        now = time.monotonic()
        with self.lock:
            if self.started is None:
                self.started = now
            elapsed = now - self.started
            kind = self.mode[0]
            if path == POM_PATH:
                self.pom_requests.append(elapsed)
                count = len(self.pom_requests)
                if kind == "status":
                    status, headers = self.mode[1], ({"Retry-After": self.mode[2]} if self.mode[2] else {})
                    self.log.append(f"{elapsed:7.2f} s  GET {path} -> {status}")
                    return status, headers, b""
                if kind == "first" and count <= self.mode[1]:
                    self.log.append(f"{elapsed:7.2f} s  GET {path} -> 429")
                    return 429, ({"Retry-After": self.mode[2]} if self.mode[2] else {}), b""
                if kind == "for" and elapsed < self.mode[1]:
                    self.log.append(f"{elapsed:7.2f} s  GET {path} -> 429")
                    return 429, {}, b""
            status = 200 if body is not None else 404
            self.log.append(f"{elapsed:7.2f} s  GET {path} -> {status}")
            return status, {}, body or b""


class Handler(http.server.BaseHTTPRequestHandler):
    def _respond(self, send_body: bool):
        status, headers, body = self.server.answer(self.path)
        self.send_response(status)
        for name, value in headers.items():
            self.send_header(name, value)
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        if send_body:
            self.wfile.write(body)

    def do_GET(self):  # noqa: N802 (http.server's name)
        self._respond(True)

    def do_HEAD(self):  # noqa: N802
        self._respond(False)

    def log_message(self, *args):
        pass


def run_maven(stub: Stub, case_dir: Path, with_setting: bool, fresh: bool = True) -> tuple[int, float, str]:
    """One real mvn run in a sandbox (fresh, or keeping its local repository); status, wall clock, log."""
    if fresh and case_dir.exists():
        shutil.rmtree(case_dir)
    if not fresh:
        shutil.rmtree(case_dir / "project")
    project = case_dir / "project"
    (project / ".mvn").mkdir(parents=True)
    (project / "pom.xml").write_text(PROJECT, encoding="ascii")
    config = CONFIG.read_text(encoding="utf-8")
    if not with_setting:
        config = "".join(line for line in config.splitlines(keepends=True)
                         if not line.strip().startswith("-D" + PREFIX))
    (project / ".mvn" / "maven.config").write_text(config, encoding="utf-8")
    settings = case_dir / "settings.xml"
    settings.write_text(SETTINGS.format(port=stub.server_address[1]), encoding="ascii")
    repo = case_dir / "repo"
    command = ["mvn", "-B", "-s", str(settings), f"-Dmaven.repo.local={repo}", "validate"]
    started = time.monotonic()
    done = subprocess.run(command, cwd=project, capture_output=True, text=True, check=False)
    wall = time.monotonic() - started
    (case_dir / "maven.log").write_text(done.stdout + done.stderr, encoding="utf-8")
    return done.returncode, wall, done.stdout + done.stderr


def cases(p: dict[str, str]) -> list[dict]:
    count = int(p["count"])
    interval = int(p["interval"]) / 1000
    cap = int(p["intervalMax"]) / 1000
    schedule = sum(interval * n for n in range(1, count + 1))
    return [
        dict(name="never-clears-429", mode=("status", 429, "2"), setting=True, green=False,
             requests=count + 1, words="status code: 429", bound=count * 2),
        dict(name="never-clears-503", mode=("status", 503, None), setting=True, green=False,
             requests=count + 1, words="status code: 503", bound=schedule),
        dict(name="retry-after-beyond-cap", mode=("status", 429, "3600"), setting=True, green=False,
             requests=1, words="status code: 429", bound=0),
        dict(name="not-found-404", mode=("status", 404, None), setting=True, green=False,
             requests=1, words="Could not find artifact", bound=0),
        dict(name="server-error-500", mode=("status", 500, None), setting=True, green=False,
             requests=1, words="status code: 500", bound=0),
        dict(name="one-429-then-ok", mode=("first", 1, "1"), setting=True, green=True,
             requests=2, words="BUILD SUCCESS", bound=1),
        dict(name="429-for-45s-then-ok", mode=("for", 45.0), setting=True, green=True,
             requests=None, words="BUILD SUCCESS", bound=min(schedule, cap * count)),
        dict(name="control-429-for-45s-defaults", mode=("for", 45.0), setting=False, green=False,
             requests=4, words="status code: 429", bound=30),
        dict(name="control-one-429-defaults", mode=("first", 1, "1"), setting=False, green=True,
             requests=2, words="BUILD SUCCESS", bound=1),
        # Is a failed download remembered?  A 429 is not: the next run asks again and succeeds.
        # A 404 is ("was cached in the local repository"), which no retry policy reaches.
        dict(name="after-a-429-asked-again", before=("status", 429, "3600"), mode=("ok",),
             setting=True, green=True, requests=1, words="BUILD SUCCESS", bound=0),
        dict(name="after-a-404-remembered", before=("status", 404, None), mode=("ok",),
             setting=True, green=False, requests=0, words="was cached in the local repository",
             bound=0),
    ]


def grade(stub: Stub, case: dict, work: Path) -> bool:
    fresh = True
    if "before" in case:
        stub.reset(case["before"])
        first, _, _ = run_maven(stub, work / case["name"], case["setting"])
        if first == 0:
            print(f"  FAIL {case['name']:<30} its first run, meant to fail, succeeded")
            return False
        fresh = False
    stub.reset(case["mode"])
    code, wall, log = run_maven(stub, work / case["name"], case["setting"], fresh)
    requests = list(stub.pom_requests)
    problems = []
    if (code == 0) != case["green"]:
        problems.append(f"mvn exited {code}, expected {'0' if case['green'] else 'non-zero'}")
    if case["requests"] is not None and len(requests) != case["requests"]:
        problems.append(f"{len(requests)} request(s) for the POM, expected {case['requests']}")
    if case["words"] not in log:
        problems.append(f"Maven's log does not say {case['words']!r}")
    if wall > case["bound"] + SLACK_SECONDS:
        problems.append(f"{wall:.0f} s, beyond the bound of {case['bound']:.0f} s (+{SLACK_SECONDS} s slack)")
    if case["name"] == "429-for-45s-then-ok" and requests and requests[-1] < 45.0:
        problems.append("the successful request came before the 429 cleared")
    mode = case["mode"]
    if mode[0] == "status" and mode[2] and int(mode[2]) * 1000 <= int(policy()["intervalMax"]):
        gaps = [later - earlier for earlier, later in zip(requests, requests[1:])]
        if any(gap < int(mode[2]) - 0.2 for gap in gaps):
            problems.append(f"a retry came sooner than Retry-After: {mode[2]} s asked: {gaps}")
    error = "" if code == 0 else next(
        (line for line in log.splitlines() if case["words"] in line), "")
    verdict = "ok  " if not problems else "FAIL"
    print(f"  {verdict} {case['name']:<30} {'green' if code == 0 else 'red  '} {wall:6.1f} s  "
          f"{len(requests)} POM request(s) at {', '.join(f'{t:.1f}' for t in requests)} s"
          f"  (setting {'on' if case['setting'] else 'REMOVED'})")
    if error:
        print(f"       Maven: ...{error[error.find(case['words']) - 120:][:260]}")
    for problem in problems:
        print(f"       PROBLEM: {problem}")
    return not problems


def main(argv: list[str]) -> int:
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    parser.add_argument("--work", type=Path, default=ROOT / "_build" / "maven-retry-proof")
    parser.add_argument("--only", nargs="*", default=None, help="run only these case names")
    args = parser.parse_args(argv)
    sys.stdout.reconfigure(line_buffering=True)
    args.work = args.work.resolve()
    if shutil.which("mvn") is None:
        print("maven-retry-proof: no mvn on PATH; source tools/env.sh", file=sys.stderr)
        return 2
    p = policy()
    missing = {"count", "interval", "intervalMax", "serviceUnavailable"} - set(p)
    if missing:
        print(f"maven-retry-proof: .mvn/maven.config sets no {PREFIX}{sorted(missing)}; "
              "there is no policy to prove", file=sys.stderr)
        return 1
    print(f"maven-retry-proof: .mvn/maven.config retries {p['serviceUnavailable']} up to {p['count']} "
          f"time(s), {int(p['interval']) // 1000} s x attempt apart unless Retry-After says, "
          f"no single wait over {int(p['intervalMax']) // 1000} s; worst case "
          f"{int(p['count']) * int(p['intervalMax']) // 1000} s of waiting per request")
    selected = [c for c in cases(p) if args.only is None or c["name"] in args.only]
    if not selected:
        print("maven-retry-proof: --only named no case", file=sys.stderr)
        return 2
    stub = Stub()
    threading.Thread(target=stub.serve_forever, daemon=True).start()
    args.work.mkdir(parents=True, exist_ok=True)
    print(f"stub repository on 127.0.0.1:{stub.server_address[1]}; sandboxes under {args.work}")
    results = [grade(stub, case, args.work) for case in selected]
    stub.shutdown()
    passed = sum(results)
    print(f"maven-retry-proof: {'OK' if passed == len(results) else 'FAILED'} -- "
          f"{passed}/{len(results)} cases behaved as stated")
    return 0 if passed == len(results) else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
