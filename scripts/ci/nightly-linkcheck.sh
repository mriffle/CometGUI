#!/usr/bin/env bash
#
# nightly-linkcheck.sh -- the documentation link check.
#
# R-DOC-05: "A scheduled or release job shall also run link checking."  This is
# that job, and it is a REAL check rather than a stub, because unlike the rest
# of the nightly pipeline it needs nothing that does not exist yet.
#
# EXIT CODE 0 PROVES NOTHING HERE EITHER.  `sphinx-build -b linkcheck` exits 0
# when every link is fine AND when it found no links to check at all -- a
# mis-pointed source directory, an empty tree, a builder that read nothing.  So
# this script reads output.json and requires a non-zero number of checked links
# and zero broken ones, and it prints what it found.
#
# Redirects are reported but do not fail the build: an upstream that moves a
# URL is information for a maintainer, not a reason to fail a nightly at 03:00.
# Broken links fail, and so does a link still answered "429 Too Many Requests"
# when Sphinx's wait runs out (Sphinx reports it broken).  So does a 429 whose
# Retry-After (seconds or an HTTP-date) asks for a wait longer than the 600 s
# limit (linkcheck_rate_limit_timeout): Sphinx would wait for it with no cap, so
# linkcheck_once reports that link broken at once, naming the header and the
# wait, and the other links are checked without waiting (Phase 16 unit 16g).
# A 503 is red unless the bounded retry recovers it, as a 429 is (Phase 16
# unit 16l, tier 1's ruling p16b-owner-1206, item 3): Sphinx reports a 503
# "ignored", which was graded a pass; linkcheck_once now puts it through the
# 429's rules, and a row still "ignored" as 'service unavailable' is graded
# broken here.  "Ignored" is never a pass for a 503.  The 600 s limit is
# unchanged.
#
# Each distinct request is sent once (scripts/linkcheck_once.py, loaded by
# docs/conf.py): links to one page that differ only in an anchor Sphinx does not
# check share one request, and every link keeps its own row and status.  The
# build log's "[linkcheck-once]" line says how many links were answered and how
# many requests that took; a run without that line is refused (exit 3).
#
# The counts printed: Sphinx's report has one row per distinct link, in-page
# "#..." links among them, which Sphinx lists as "unchecked" and never fetches;
# "external link(s) resolved" counts the rows that were fetched or resolved
# (working, redirected, broken, timeout).
#
# Usage:
#   bash scripts/ci/nightly-linkcheck.sh
#   bash scripts/ci/nightly-linkcheck.sh --self-test
#   bash scripts/ci/nightly-linkcheck.sh --help
#
# The check needs network access.  --self-test does not: it runs the same build
# and grading over small projects under _build/linkcheck-selftest/ against a
# loopback server and proves the check red on a dead link, on a 429 that never
# clears and on a 429 whose Retry-After asks for an hour (as seconds, and as an
# HTTP-date), green on a 429 that clears, and each target asked once; and
# (unit 16l) green on a 503 that clears, red on a 503 that never clears and on
# a 503 whose Retry-After asks for an hour.
# Each case is bounded in wall-clock time (CASE_BOUND, 60 s; green, every case
# takes under 5 s here): a case over its bound is a FAIL naming the case, its
# Sphinx killed, and the loopback server killed when the self-test ends.
# Without the bound a defect that busy-loops -- linkcheck_once sharing a 429
# answer, which re-queues the link with no new wait -- kept the "clears" case
# running for over 33 minutes, a self-test that cannot go red in time (Phase
# 16 unit 16a's sign-off; bounded since unit 16b).
#
# Exit status:
#   0  every link resolved, and there were links to resolve (--self-test: every
#      case behaved as required)
#   1  at least one broken link (--self-test: a case did not behave)
#   2  harness misuse or a broken environment
#   3  the builder exited 0 but checked nothing, wrote no report, or ran
#      without linkcheck_once seeing every link that needed the network
#   5  (inside --self-test only, for one case) sphinx-build ran past the
#      case's bound and was killed; the self-test then exits 1 naming the case

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
VENV="${PROJECT_ROOT}/.venv"
SPHINX_BUILD="${VENV}/bin/sphinx-build"
OUT="${PROJECT_ROOT}/_build/linkcheck"
SELFTEST_DIR="${PROJECT_ROOT}/_build/linkcheck-selftest"
# The self-test's wall-clock bound per case, in seconds (see --self-test above).
readonly CASE_BOUND=60
# Set only while a self-test case runs: the bound linkcheck() puts on Sphinx.
LINKCHECK_BOUND=""

die() { printf 'nightly-linkcheck.sh: %s\n' "$1" >&2; exit "${2:-2}"; }
usage() { sed -n '3,69p' -- "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }

MODE=check
case "${1:-}" in
    "")          ;;
    --self-test) MODE=self-test ;;
    -h|--help)   usage; exit 0 ;;
    *)           die "unknown argument: $1 (try --help)" ;;
esac

[ -x "${SPHINX_BUILD}" ] || die "no sphinx-build at ${SPHINX_BUILD}; run scripts/ci/python-env.sh first"

PYTHON=""
for candidate in "${VENV}/bin/python" "$(command -v python3 || true)"; do
    [ -n "${candidate}" ] && [ -x "${candidate}" ] && { PYTHON="${candidate}"; break; }
done
[ -n "${PYTHON}" ] || die "no Python 3"

# linkcheck SRC OUT -- build SRC with the linkcheck builder into OUT, grade
# OUT/output.json, print the verdict, and return the exit status above.
linkcheck() {
    local src="$1" out="$2" status=0 grade=0
    rm -rf -- "${out}"
    mkdir -p -- "${out}"
    printf 'nightly-linkcheck.sh: + %s -n -W -b linkcheck %s %s\n\n' "${SPHINX_BUILD}" \
        "${src#"${PROJECT_ROOT}/"}" "${out#"${PROJECT_ROOT}/"}"
    if [ -n "${LINKCHECK_BOUND}" ]; then
        # TERM at the bound, KILL 5 s later: a Sphinx that will not stop is not
        # left running behind the self-test.
        timeout --kill-after=5 "${LINKCHECK_BOUND}" \
            "${SPHINX_BUILD}" -n -W -b linkcheck "${src}" "${out}" >"${out}/build.log" 2>&1 || status=$?
        if [ "${status}" -eq 124 ] || [ "${status}" -eq 137 ]; then
            printf 'nightly-linkcheck.sh: sphinx-build ran past its bound of %s s and was killed (exit %s)\n' \
                "${LINKCHECK_BOUND}" "${status}" >&2
            return 5
        fi
    else
        "${SPHINX_BUILD}" -n -W -b linkcheck "${src}" "${out}" >"${out}/build.log" 2>&1 || status=$?
    fi

    if [ ! -f "${out}/output.json" ]; then
        tail -30 -- "${out}/build.log" >&2
        printf 'nightly-linkcheck.sh: the builder wrote no %s\n' "${out}/output.json" >&2
        return 3
    fi

    "${PYTHON}" - "${out}/output.json" "${status}" "${out}/build.log" <<'PY' || grade=$?
import collections, json, re, sys

report, build_status, build_log = sys.argv[1], int(sys.argv[2]), sys.argv[3]
rows = []
with open(report, encoding="utf-8") as handle:
    for line in handle:
        line = line.strip()
        if line:
            rows.append(json.loads(line))

counts = collections.Counter(row.get("status", "?") for row in rows)
print(f"nightly-linkcheck.sh: {len(rows)} link(s) in the report: "
      + ", ".join(f"{status}={n}" for status, n in sorted(counts.items())))

with open(build_log, encoding="utf-8", errors="replace") as handle:
    once = [line.strip() for line in handle if "[linkcheck-once]" in line]
for line in once:
    print(f"nightly-linkcheck.sh: {line}")

for row in rows:
    if row.get("status") == "redirected":
        print(f"    redirect  {row.get('uri')} -> {row.get('info')}"
              f"  ({row.get('filename')}:{row.get('lineno')})")

# A 503 is never a pass (tier 1's ruling p16b-owner-1206, item 3; unit 16l).
# linkcheck_once grades it as a 429 and leaves no row "ignored" for it; a row
# Sphinx still reports ignored as 'service unavailable' means that did not
# happen, and it is red here all the same.
unavailable = [row for row in rows
               if row.get("status") == "ignored" and row.get("info") == "service unavailable"]
for row in unavailable:
    row["info"] = ("a 503 Sphinx reported 'ignored' (service unavailable) and linkcheck_once "
                   "did not grade; never a pass")
broken = [row for row in rows if row.get("status") in ("broken", "timeout")] + unavailable
for row in broken:
    print(f"    BROKEN    {row.get('uri')}  {row.get('info')}"
          f"  ({row.get('filename')}:{row.get('lineno')})", file=sys.stderr)

checked = counts.get("working", 0) + counts.get("redirected", 0) + len(broken)
if checked == 0:
    print("\nnightly-linkcheck.sh: the builder exited without checking a single external "
          "link. That is not a pass: it means it read nothing.", file=sys.stderr)
    sys.exit(3)
if len(once) != 1:
    print(f"\nnightly-linkcheck.sh: the build log holds {len(once)} \"[linkcheck-once]\" "
          "line(s), not one: scripts/linkcheck_once.py did not run, so the links were not "
          "checked the way this check is documented to check them.", file=sys.stderr)
    sys.exit(3)
# Every link that needed the network went through linkcheck_once: the rows Sphinx
# did not pass to its worker are the in-page/unchecked ones and those ignored by
# pattern (no message) or by document exclusion.
needed = sum(
    1 for row in rows
    if str(row.get("uri", "")).startswith(("http:", "https:"))
    and row.get("status") != "unchecked"
    and not (row.get("status") == "ignored"
             and (not row.get("info") or "linkcheck_exclude_documents" in str(row.get("info"))))
)
answered = re.search(r"\] (\d+) link\(s\) answered over the network", once[0])
if answered is None or int(answered.group(1)) != needed:
    print(f"\nnightly-linkcheck.sh: linkcheck_once answered "
          f"{answered.group(1) if answered else 'an unreadable number of'} link(s), but the "
          f"report holds {needed} that needed the network: it did not see every request.",
          file=sys.stderr)
    sys.exit(3)
if broken:
    print(f"\nnightly-linkcheck.sh: FAILED -- {len(broken)} broken link(s).", file=sys.stderr)
    sys.exit(1)
if build_status != 0:
    print(f"\nnightly-linkcheck.sh: FAILED -- sphinx-build exited {build_status} with no "
          f"broken link recorded; read the build log.", file=sys.stderr)
    sys.exit(1)
unchecked = counts.get("unchecked", 0)
print(f"\nnightly-linkcheck.sh: PASSED -- {checked} external link(s) resolved, none broken "
      f"({len(rows)} in the report; {unchecked} unchecked: in-page links, not fetched).")
PY
    return "${grade}"
}

if [ "${MODE}" = check ]; then
    cd -- "${PROJECT_ROOT}"
    rc=0
    linkcheck "${PROJECT_ROOT}/docs" "${OUT}" || rc=$?
    exit "${rc}"
fi

# ------------------------------------------------------------------ self-test --
#
# A loopback HTTP server answers by path, and records every request it is sent:
#   /blob/page.html, /blob/other.html   200
#   /anchored.html                      200, a page with ids "one" and "two"
#   /blob/missing.html                  404 (the planted dead link)
#   /blob/limited.html                  429, no Retry-After, for ever
#   /blob/once.html                     429 with Retry-After: 1 the first time, then 200
#   /blob/hour-seconds.html             429 with Retry-After: 3600, for ever
#   /blob/hour-date.html                429 with Retry-After an HTTP-date an hour ahead, for ever
#   /blob/busy-once.html                503 with Retry-After: 1 the first time, then 200
#   /blob/busy.html                     503, no Retry-After, for ever
#   /blob/busy-hour.html                503 with Retry-After: 3600, for ever
# Paths under /blob/ stand for GitHub's source views: each project's conf.py
# tells Sphinx not to check their anchors, as docs/conf.py does for github.com.

rm -rf -- "${SELFTEST_DIR}"
mkdir -p -- "${SELFTEST_DIR}"
REQUESTS="${SELFTEST_DIR}/requests.log"
PORT_FILE="${SELFTEST_DIR}/port"
: >"${REQUESTS}"

"${PYTHON}" -I - "${PORT_FILE}" "${REQUESTS}" >"${SELFTEST_DIR}/server.log" 2>&1 <<'PY' &
import email.utils, http.server, sys, threading, time
port_file, log = sys.argv[1], sys.argv[2]
lock = threading.Lock()
seen = {}
PAGE = b"<html><body><p id='one'>one</p><p id='two'>two</p></body></html>"

class Handler(http.server.BaseHTTPRequestHandler):
    def answer(self, body):
        path = self.path.split("?", 1)[0]
        with lock:
            seen[path] = seen.get(path, 0) + 1
            first = seen[path] == 1
        headers = {}
        if path in ("/blob/page.html", "/blob/other.html", "/anchored.html"):
            status = 200
        elif path == "/blob/once.html":
            status = 429 if first else 200
            if first:
                headers["Retry-After"] = "1"
        elif path == "/blob/limited.html":
            status = 429
        elif path == "/blob/hour-seconds.html":
            status = 429
            headers["Retry-After"] = "3600"
        elif path == "/blob/hour-date.html":
            status = 429
            headers["Retry-After"] = email.utils.formatdate(time.time() + 3600, usegmt=True)
        elif path == "/blob/busy-once.html":
            status = 503 if first else 200
            if first:
                headers["Retry-After"] = "1"
        elif path == "/blob/busy.html":
            status = 503
        elif path == "/blob/busy-hour.html":
            status = 503
            headers["Retry-After"] = "3600"
        else:
            status = 404
        with lock, open(log, "a", encoding="utf-8") as handle:
            handle.write(f"{self.command} {path} {status}\n")
        self.send_response(status)
        for key, value in headers.items():
            self.send_header(key, value)
        self.send_header("Content-Type", "text/html")
        self.send_header("Content-Length", str(len(PAGE)))
        self.end_headers()
        if body:
            self.wfile.write(PAGE)
    def do_HEAD(self):
        self.answer(False)
    def do_GET(self):
        self.answer(True)
    def log_message(self, *args):
        pass

server = http.server.ThreadingHTTPServer(("127.0.0.1", 0), Handler)
with open(port_file + ".tmp", "w") as handle:
    handle.write(str(server.server_address[1]))
import os
os.replace(port_file + ".tmp", port_file)
server.serve_forever()
PY
SERVER_PID=$!
trap 'kill "${SERVER_PID}" 2>/dev/null || true; wait "${SERVER_PID}" 2>/dev/null || true' EXIT
for _ in $(seq 1 100); do [ -s "${PORT_FILE}" ] && break; "${PYTHON}" -c 'import time; time.sleep(0.1)'; done
[ -s "${PORT_FILE}" ] || die "self-test: the loopback server did not start; see ${SELFTEST_DIR}/server.log"
BASE="http://127.0.0.1:$(cat -- "${PORT_FILE}")"
export NO_PROXY="127.0.0.1${NO_PROXY:+,${NO_PROXY}}" no_proxy="127.0.0.1${no_proxy:+,${no_proxy}}"

# project NAME LINK... -- a one-page Sphinx project linking to each LINK.
project() {
    local name="$1"; shift
    local dir="${SELFTEST_DIR}/${name}"
    mkdir -p -- "${dir}/src"
    cat >"${dir}/src/conf.py" <<CONF
import sys
sys.path.insert(0, "${PROJECT_ROOT}/scripts")
project = "linkcheck self-test ${name}"
extensions = ["linkcheck_once"]
linkcheck_anchors_ignore_for_url = [r"http://127\\.0\\.0\\.1:[0-9]+/blob/.*"]
linkcheck_workers = 4
linkcheck_rate_limit_timeout = 1.0
CONF
    {
        printf 'Self-test %s\n========================================\n\n' "${name}"
        local link
        for link in "$@"; do printf -- '* `<%s>`__\n' "${link}"; done
    } >"${dir}/src/index.rst"
}

# requests PATH -- how many requests the server has had for PATH.
requests() { grep -c -- " $1 " "${REQUESTS}" || true; }

FAILED=0
case_result() {
    local name="$1" verdict="$2" detail="$3"
    if [ "${verdict}" = ok ]; then
        printf 'nightly-linkcheck.sh: self-test %-12s ok    %s\n' "${name}" "${detail}"
    else
        printf 'nightly-linkcheck.sh: self-test %-12s FAIL  %s\n' "${name}" "${detail}" >&2
        FAILED=$((FAILED + 1))
    fi
}

# rows OUT STATUS -- the number of report rows with STATUS.
rows() { "${PYTHON}" -I -c 'import json,sys; print(sum(1 for l in open(sys.argv[1]) if l.strip() and json.loads(l)["status"] == sys.argv[2]))' "$1/output.json" "$2" 2>/dev/null || printf 'none'; }

# run_case NAME -- check the project NAME under the case bound; sets RC (its
# exit status, 5 past the bound) and ELAPSED (milliseconds).
run_case() {
    local name="$1" started
    started="$(date +%s%N)"
    RC=0
    LINKCHECK_BOUND="${CASE_BOUND}" linkcheck "${SELFTEST_DIR}/${name}/src" "${SELFTEST_DIR}/${name}/out" \
        >"${SELFTEST_DIR}/${name}/check.log" 2>&1 || RC=$?
    ELAPSED=$(( ($(date +%s%N) - started) / 1000000 ))
    printf 'nightly-linkcheck.sh: self-test %-12s took %d.%03d s (bound %d s)\n' "${name}" \
        $((ELAPSED / 1000)) $((ELAPSED % 1000)) "${CASE_BOUND}"
}

# over_bound NAME -- true, with the case recorded as a FAIL naming it, when
# the case's Sphinx ran past the bound and was killed.
over_bound() {
    [ "${RC}" = 5 ] || return 1
    case_result "$1" fail "ran past its bound of ${CASE_BOUND} s (green: under 5 s) and its Sphinx was killed; see ${SELFTEST_DIR}/$1/check.log"
}

# 1. Each target asked once: three anchors of one source view share one request;
#    a checked anchor is still fetched once per anchor.
project once-each "${BASE}/blob/page.html#L1" "${BASE}/blob/page.html#L2-L3" \
    "${BASE}/blob/page.html#L9" "${BASE}/blob/other.html" \
    "${BASE}/anchored.html#one" "${BASE}/anchored.html#two"
run_case once-each; rc="${RC}"
working="$(rows "${SELFTEST_DIR}/once-each/out" working)"
page="$(requests /blob/page.html)"; anchored="$(requests /anchored.html)"
if over_bound once-each; then :
elif [ "${rc}" = 0 ] && [ "${working}" = 6 ] && [ "${page}" = 1 ] && [ "${anchored}" = 2 ] \
    && grep -q 'PASSED -- 6 external link(s) resolved' "${SELFTEST_DIR}/once-each/check.log" \
    && grep -q '\[linkcheck-once\] 6 link(s) answered over the network: 4 by their own request, 2 by an earlier identical request; 4 distinct target(s)' \
        "${SELFTEST_DIR}/once-each/check.log"; then
    case_result once-each ok "exit 0, 6 rows working; /blob/page.html asked ${page} time(s) for 3 links, /anchored.html ${anchored} (anchors checked)"
else
    case_result once-each fail "exit ${rc}, ${working} row(s) working, /blob/page.html asked ${page} time(s) (want 1), /anchored.html ${anchored} (want 2); see ${SELFTEST_DIR}/once-each/check.log"
fi

# 2. A planted dead link: red, named, and every other link still reported.
project dead-link "${BASE}/blob/page.html#L1" "${BASE}/blob/page.html#L2" \
    "${BASE}/blob/missing.html#L4" "${BASE}/blob/missing.html#L5"
run_case dead-link; rc="${RC}"
broken="$(rows "${SELFTEST_DIR}/dead-link/out" broken)"; working="$(rows "${SELFTEST_DIR}/dead-link/out" working)"
if over_bound dead-link; then :
elif [ "${rc}" = 1 ] && [ "${broken}" = 2 ] && [ "${working}" = 2 ] \
    && grep -q 'BROKEN    .*/blob/missing.html#L4 .*404' "${SELFTEST_DIR}/dead-link/check.log" \
    && grep -q 'BROKEN    .*/blob/missing.html#L5 .*404' "${SELFTEST_DIR}/dead-link/check.log" \
    && grep -q 'FAILED -- 2 broken link(s)' "${SELFTEST_DIR}/dead-link/check.log"; then
    case_result dead-link ok "exit 1, both links to the 404 page BROKEN and named, the 2 others working"
else
    case_result dead-link fail "exit ${rc}, ${broken} broken, ${working} working (want 1, 2, 2); see ${SELFTEST_DIR}/dead-link/check.log"
fi

# 3. A 429 that never clears is never a pass: Sphinx gives up past its limit
#    (1 s here, below its first 60 s wait) and every link to the page is red.
project never-clears "${BASE}/blob/limited.html#L1" "${BASE}/blob/limited.html#L2" "${BASE}/blob/other.html"
run_case never-clears; rc="${RC}"
broken="$(rows "${SELFTEST_DIR}/never-clears/out" broken)"
if over_bound never-clears; then :
elif [ "${rc}" = 1 ] && [ "${broken}" = 2 ] \
    && grep -q 'BROKEN    .*/blob/limited.html#L1 .*429' "${SELFTEST_DIR}/never-clears/check.log" \
    && grep -q 'BROKEN    .*/blob/limited.html#L2 .*429' "${SELFTEST_DIR}/never-clears/check.log" \
    && ! grep -q 'PASSED' "${SELFTEST_DIR}/never-clears/check.log"; then
    case_result never-clears ok "exit 1, both links to the page that answers 429 for ever BROKEN with the 429 named"
else
    case_result never-clears fail "exit ${rc}, ${broken} broken (want 1, 2); see ${SELFTEST_DIR}/never-clears/check.log"
fi

# 4. A 429 that clears: the wait is honoured, the links waiting on the same page
#    wait with it, and the page is asked twice (the 429, then the answer).
project clears "${BASE}/blob/once.html#L1" "${BASE}/blob/once.html#L2" "${BASE}/blob/once.html#L3"
sed -i 's/^linkcheck_rate_limit_timeout = .*/linkcheck_rate_limit_timeout = 600.0/' "${SELFTEST_DIR}/clears/src/conf.py"
run_case clears; rc="${RC}"
working="$(rows "${SELFTEST_DIR}/clears/out" working)"; once="$(requests /blob/once.html)"
if over_bound clears; then :
elif [ "${rc}" = 0 ] && [ "${working}" = 3 ] && [ "${once}" = 2 ] \
    && grep -q ' /blob/once.html 429$' "${REQUESTS}"; then
    case_result clears ok "exit 0, 3 rows working; /blob/once.html asked ${once} times (one 429 with Retry-After: 1, then 200)"
else
    case_result clears fail "exit ${rc}, ${working} working (want 0, 3), /blob/once.html asked ${once} time(s) (want 2); see ${SELFTEST_DIR}/clears/check.log"
fi

# 5, 6. A 429 whose Retry-After asks for an hour -- as seconds, then as an
#    HTTP-date -- under the real 600 s limit: Sphinx would wait the hour.  Red at
#    once instead: both links to the page BROKEN, each naming the header and the
#    wait asked; the page asked once, not again after a wait; the other link
#    still checked and working.  Past its 60 s bound (the refusal gone) a FAIL.
hour_case() {
    local name="$1" page="$2" header="$3"
    project "${name}" "${BASE}/blob/${page}#L1" "${BASE}/blob/${page}#L2" "${BASE}/blob/other.html"
    sed -i 's/^linkcheck_rate_limit_timeout = .*/linkcheck_rate_limit_timeout = 600.0/' "${SELFTEST_DIR}/${name}/src/conf.py"
    run_case "${name}"; rc="${RC}"
    broken="$(rows "${SELFTEST_DIR}/${name}/out" broken)"; working="$(rows "${SELFTEST_DIR}/${name}/out" working)"
    asked="$(requests "/blob/${page}")"
    local log="${SELFTEST_DIR}/${name}/check.log" wait='asks for a wait of 3[56][0-9][0-9] s, beyond the 600 s limit (linkcheck_rate_limit_timeout); not waited for'
    if over_bound "${name}"; then :
    elif [ "${rc}" = 1 ] && [ "${broken}" = 2 ] && [ "${working}" = 1 ] && [ "${asked}" = 1 ] \
        && grep -q "BROKEN    .*/blob/${page}#L1 .*429.*Retry-After: ${header} ${wait}" "${log}" \
        && grep -q "BROKEN    .*/blob/${page}#L2 .*429.*Retry-After: ${header} ${wait}" "${log}" \
        && grep -q '; 1 429(s) reported broken for a Retry-After past the 600 s limit' "${log}" \
        && ! grep -q 'PASSED' "${log}"; then
        case_result "${name}" ok "exit 1, both links to the page asking for an hour BROKEN, each naming its Retry-After and the wait; asked once; the other link working"
    else
        case_result "${name}" fail "exit ${rc}, ${broken} broken, ${working} working, /blob/${page} asked ${asked} time(s) (want 1, 2, 1, 1; each BROKEN row naming the Retry-After and the wait); see ${log}"
    fi
}
hour_case hour-seconds hour-seconds.html '3600'
hour_case hour-date hour-date.html '[A-Z][a-z][a-z], [0-9][0-9] [A-Z][a-z][a-z] [0-9]\{4\} [0-9:]\{8\} GMT'

# 8-10. A 503 (Phase 16 unit 16l, tier 1's ruling p16b-owner-1206, item 3): red
#    unless the bounded retry recovers it, as a 429 is.  Sphinx alone reports a
#    503 "ignored", which used to pass.

# 8. A 503 that clears: the Retry-After is honoured, the links waiting on the
#    page wait with it, the page is asked twice (the 503, then the answer), and
#    every link is working.
project busy-clears "${BASE}/blob/busy-once.html#L1" "${BASE}/blob/busy-once.html#L2" \
    "${BASE}/blob/busy-once.html#L3"
sed -i 's/^linkcheck_rate_limit_timeout = .*/linkcheck_rate_limit_timeout = 600.0/' "${SELFTEST_DIR}/busy-clears/src/conf.py"
run_case busy-clears; rc="${RC}"
working="$(rows "${SELFTEST_DIR}/busy-clears/out" working)"; ignored="$(rows "${SELFTEST_DIR}/busy-clears/out" ignored)"
busy_once="$(requests /blob/busy-once.html)"
if over_bound busy-clears; then :
elif [ "${rc}" = 0 ] && [ "${working}" = 3 ] && [ "${ignored}" = 0 ] && [ "${busy_once}" = 2 ] \
    && grep -q ' /blob/busy-once.html 503$' "${REQUESTS}" \
    && grep -q '; 1 503(s): 1 waited out as a 429 is, 0 reported broken' "${SELFTEST_DIR}/busy-clears/check.log" \
    && grep -q 'PASSED -- 3 external link(s) resolved' "${SELFTEST_DIR}/busy-clears/check.log"; then
    case_result busy-clears ok "exit 0, 3 rows working, none ignored; /blob/busy-once.html asked ${busy_once} times (one 503 with Retry-After: 1, then 200)"
else
    case_result busy-clears fail "exit ${rc}, ${working} working, ${ignored} ignored (want 0, 3, 0), /blob/busy-once.html asked ${busy_once} time(s) (want 2); see ${SELFTEST_DIR}/busy-clears/check.log"
fi

# 9. A 503 that never clears is never a pass: with no Retry-After Sphinx's own
#    wait (60 s, past this case's 1 s limit) is declined, and every link to the
#    page is BROKEN with the 503 named; the other link working.
project busy-never "${BASE}/blob/busy.html#L1" "${BASE}/blob/busy.html#L2" "${BASE}/blob/other.html"
run_case busy-never; rc="${RC}"
broken="$(rows "${SELFTEST_DIR}/busy-never/out" broken)"; working="$(rows "${SELFTEST_DIR}/busy-never/out" working)"
ignored="$(rows "${SELFTEST_DIR}/busy-never/out" ignored)"
log="${SELFTEST_DIR}/busy-never/check.log" still='503 Server Error: Service Unavailable for url: .* -- still unavailable when the bounded wait ran out (1 s limit, linkcheck_rate_limit_timeout); never a pass'
if over_bound busy-never; then :
elif [ "${rc}" = 1 ] && [ "${broken}" = 2 ] && [ "${working}" = 1 ] && [ "${ignored}" = 0 ] \
    && grep -q "BROKEN    .*/blob/busy.html#L1  ${still}" "${log}" \
    && grep -q "BROKEN    .*/blob/busy.html#L2  ${still}" "${log}" \
    && grep -q '; 1 503(s): 0 waited out as a 429 is, 1 reported broken' "${log}" \
    && ! grep -q 'PASSED' "${log}"; then
    case_result busy-never ok "exit 1, both links to the page that answers 503 for ever BROKEN with the 503 named; the other link working"
else
    case_result busy-never fail "exit ${rc}, ${broken} broken, ${working} working, ${ignored} ignored (want 1, 2, 1, 0; each BROKEN row naming the 503); see ${log}"
fi

# 10. A 503 whose Retry-After asks for an hour, under the real 600 s limit: not
#    waited for -- both links BROKEN at once naming the 503, the header and the
#    wait; the page asked once; the other link working.
project busy-hour "${BASE}/blob/busy-hour.html#L1" "${BASE}/blob/busy-hour.html#L2" "${BASE}/blob/other.html"
sed -i 's/^linkcheck_rate_limit_timeout = .*/linkcheck_rate_limit_timeout = 600.0/' "${SELFTEST_DIR}/busy-hour/src/conf.py"
run_case busy-hour; rc="${RC}"
broken="$(rows "${SELFTEST_DIR}/busy-hour/out" broken)"; working="$(rows "${SELFTEST_DIR}/busy-hour/out" working)"
ignored="$(rows "${SELFTEST_DIR}/busy-hour/out" ignored)"; asked="$(requests /blob/busy-hour.html)"
log="${SELFTEST_DIR}/busy-hour/check.log" wait='503 Server Error: Service Unavailable for url: .* -- Retry-After: 3600 asks for a wait of 3600 s, beyond the 600 s limit (linkcheck_rate_limit_timeout); not waited for'
if over_bound busy-hour; then :
elif [ "${rc}" = 1 ] && [ "${broken}" = 2 ] && [ "${working}" = 1 ] && [ "${ignored}" = 0 ] && [ "${asked}" = 1 ] \
    && grep -q "BROKEN    .*/blob/busy-hour.html#L1  ${wait}" "${log}" \
    && grep -q "BROKEN    .*/blob/busy-hour.html#L2  ${wait}" "${log}" \
    && grep -q '; 1 503(s): 0 waited out as a 429 is, 1 reported broken' "${log}" \
    && ! grep -q 'PASSED' "${log}"; then
    case_result busy-hour ok "exit 1, both links to the page whose 503 asks for an hour BROKEN, each naming the 503, its Retry-After and the wait; asked once; the other link working"
else
    case_result busy-hour fail "exit ${rc}, ${broken} broken, ${working} working, ${ignored} ignored, /blob/busy-hour.html asked ${asked} time(s) (want 1, 2, 1, 0, 1; each BROKEN row naming the 503, the Retry-After and the wait); see ${log}"
fi

# 7. Without linkcheck_once the check refuses to grade (exit 3), so a
#    configuration that stops loading it cannot pass unnoticed.
project no-once "${BASE}/blob/other.html"
sed -i 's/^extensions = .*/extensions = []/' "${SELFTEST_DIR}/no-once/src/conf.py"
run_case no-once; rc="${RC}"
if over_bound no-once; then :
elif [ "${rc}" = 3 ] && grep -q 'holds 0 "\[linkcheck-once\]" line(s)' "${SELFTEST_DIR}/no-once/check.log"; then
    case_result no-once ok "exit 3: a run without linkcheck_once is refused"
else
    case_result no-once fail "exit ${rc} (want 3); see ${SELFTEST_DIR}/no-once/check.log"
fi

if [ "${FAILED}" -ne 0 ]; then
    printf '\nnightly-linkcheck.sh: self-test FAILED -- %d case(s) did not behave.\n' "${FAILED}" >&2
    exit 1
fi
printf '\nnightly-linkcheck.sh: self-test PASSED -- 10 case(s), each within its %d s bound; the server was asked %s time(s) in all.\n' \
    "${CASE_BOUND}" "$(wc -l <"${REQUESTS}" | tr -d ' ')"
