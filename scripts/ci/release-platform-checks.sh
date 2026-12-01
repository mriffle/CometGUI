#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 The CometGUI authors.
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-platform-checks.sh -- what this runner's file system and the pinned
# JDK do, measured on the release runner itself (PHASE-16 unit 9).  It needs
# no packaged application, so it runs on every platform, macOS included.
#
#   bash scripts/ci/release-platform-checks.sh
#   bash scripts/ci/release-platform-checks.sh --help
#
#   1. THE PRODUCT'S REPLACING WRITES ON THIS FILE SYSTEM.  Maven runs these
#      ToolCacheTest methods on this runner (NTFS on Windows, APFS on macOS):
#        theMarkerIsWrittenAtomically   writeMarker's bare ATOMIC_MOVE
#        aSecondMarkerReplacesTheFirst  the same onto an existing marker
#        aSecondReasonReplacesTheFirst  recordFailure's ATOMIC_MOVE +
#        aFailureIsReplacedAndCleared   REPLACE_EXISTING onto an existing
#                                       record (unit 4's replace-on-write)
#      and grades them from their own surefire report: exactly these four ran,
#      none failed, errored or was skipped.  Zero tests is red.
#   2. THE JDK'S Files.move ON THIS FILE SYSTEM.  scripts/ci/platform-checks/
#      PlatformProbe.java, run with the pinned JDK, moves with ATOMIC_MOVE,
#      with and without REPLACE_EXISTING, onto an existing target in the
#      system temporary directory and in the checkout; both must replace it
#      (what LimelightConverter's bare ATOMIC_MOVE would do in a race).  The
#      same move while another handle holds the target open is MEASURED and
#      printed, not graded.
#   3. THE PINNED JDK'S sun.jnu.encoding -- THE JDK'S OWN java, NOT THE
#      PACKAGED LAUNCHER.  Linux and macOS: started with no locale variable,
#      LANG=C and LC_ALL=POSIX (and a UTF-8 locale as the control), each
#      asked to form, write, read and list a directory named
#      "protéomique łódź".  Linux must refuse it without a UTF-8 locale (the
#      reason packaging/linux/CometGUI.sh exists; it shows this probe can see
#      a refusal) and form it with one.  macOS must form it in all four: if it
#      does not, the macOS launcher needs the Linux repair.  Windows: formed
#      under the runner's own environment, the encoding printed.  A formed
#      name is witnessed independently by Python's directory listing.
#   4. WINDOWS ONLY: WHAT A NATIVE TOOL'S NARROW argv RECEIVES.  The probe
#      starts a child by ProcessBuilder, as the product starts Comet and
#      Percolator, and the child prints GetCommandLineA -- the command line a
#      C runtime builds a narrow argv from.  Graded: an argument survives it
#      exactly when it is encodable in the ANSI code page (the ASCII one
#      must).  A lost argument is printed as RESIDUE: such a path reaches
#      Comet and Percolator damaged.
#
# Output under _build/release-platform-checks/ (gitignored); the transcript is
# printed.  Exit status: 0 every graded check passed; 1 one failed (named);
# 2 misuse or a broken environment.

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
PROBE="${SCRIPT_DIR}/platform-checks/PlatformProbe.java"
WORK="${ROOT}/_build/release-platform-checks"
TESTS="theMarkerIsWrittenAtomically aSecondMarkerReplacesTheFirst aSecondReasonReplacesTheFirst aFailureIsReplacedAndCleared"

usage() { sed -n '7,48p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
die() { printf 'release-platform-checks.sh: %s\n' "$*" >&2; exit 2; }
case "${1:-}" in
    "") ;;
    --help|-h) usage; exit 0 ;;
    *) usage >&2; exit 2 ;;
esac

case "$(uname -s)" in
    Linux) PLATFORM=linux ;;
    Darwin) PLATFORM=macos ;;
    MINGW*|MSYS*|CYGWIN*) PLATFORM=windows ;;
    *) die "unrecognised host $(uname -s)" ;;
esac
native() {
    if [ "${PLATFORM}" = windows ]; then cygpath -m -- "$1"; else printf '%s' "$1"; fi
}

[ -f "${ROOT}/tools/env.sh" ] || die "tools/env.sh is missing; run scripts/ci/toolchain.sh first"
# shellcheck disable=SC1091
. "${ROOT}/tools/env.sh"
JAVA="${JAVA_HOME}/bin/java"
PY="${ROOT}/.venv/bin/python"
[ -x "${PY}" ] || die "no ${PY}; run scripts/ci/python-env.sh first"
[ -s "${PROBE}" ] || die "no ${PROBE}"

rm -rf -- "${WORK}"
mkdir -p -- "${WORK}"
FAILED=0
pass() { printf '[PASS] %s\n' "$*"; }
fail() { printf '[FAIL] %s\n' "$*"; FAILED=$((FAILED + 1)); }
probe_value() { sed -n "s/^PROBE|$2|//p" "$1" | head -1 | tr -d '\r'; }

printf 'platform: %s (%s %s)\n' "${PLATFORM}" "$(uname -s)" "$(uname -m)"

# ---------------------------------------------------------------------------
printf '\n== 1. ToolCache'"'"'s replacing writes on this file system (Maven, surefire)\n'
selection="ToolCacheTest#$(printf '%s' "${TESTS}" | tr ' ' '+')"
# Surefire writes its reports where the POM says, cometgui-install/target/
# surefire-reports; only a report written by THIS run is graded (its time is
# after this step began), so a stale one from an earlier build cannot pass.
REPORT="${ROOT}/cometgui-install/target/surefire-reports/TEST-org.cometgui.install.cache.ToolCacheTest.xml"
STARTED="$(date +%s)"
status=0
(cd -- "${ROOT}" && mvn -B -Dmaven.repo.local="$(native "${ROOT}/_build/m2repo")" \
    -pl cometgui-install -am test \
    -Dtest="${selection}" -Dsurefire.failIfNoSpecifiedTests=false) > "${WORK}/maven.log" 2>&1 || status=$?
if [ "${status}" -ne 0 ] || ! grep -q 'BUILD SUCCESS' "${WORK}/maven.log"; then
    tail -40 "${WORK}/maven.log"
    fail "1 Maven exited ${status} without BUILD SUCCESS; see ${WORK#"${ROOT}/"}/maven.log"
else
    grep -E 'Tests run:|Running org' "${WORK}/maven.log" | sed 's/^/  maven: /'
    if "${PY}" - "$(native "${REPORT}")" "${STARTED}" ${TESTS} <<'PY'
import os, sys
import xml.etree.ElementTree as ET
report, started, wanted = sys.argv[1], int(sys.argv[2]), sys.argv[3:]
if not os.path.isfile(report):
    print(f"  PROBLEM no surefire report {report}")
    sys.exit(1)
if os.path.getmtime(report) < started - 1:
    print(f"  PROBLEM {report} is older than this step: it was not written by this run")
    sys.exit(1)
files = [report]
ran, bad = [], []
for f in files:
    root = ET.parse(f).getroot()
    suites = [root] if root.tag == "testsuite" else root.findall("testsuite")
    for suite in suites:
        for case in suite.findall("testcase"):
            name = case.get("name", "")
            ran.append((suite.get("name"), name))
            for kind in ("failure", "error", "skipped"):
                if case.find(kind) is not None:
                    bad.append(f"{suite.get('name')}#{name}: {kind}")
names = sorted(n for _, n in ran)
classes = sorted({s for s, _ in ran})
print(f"surefire reports: {len(files)}; tests that ran: {len(ran)} in {classes}")
for s, n in sorted(ran):
    print(f"  ran {s}#{n}")
problems = list(bad)
if classes != ["org.cometgui.install.cache.ToolCacheTest"]:
    problems.append(f"expected only ToolCacheTest to run, ran {classes}")
if names != sorted(wanted):
    problems.append(f"expected exactly {sorted(wanted)}, ran {names}")
for p in problems:
    print("  PROBLEM " + p)
sys.exit(1 if problems or not ran else 0)
PY
    then
        pass "1 the four ToolCache tests ran on this runner's file system and passed (writeMarker's bare ATOMIC_MOVE onto a new and an existing marker; recordFailure's ATOMIC_MOVE+REPLACE_EXISTING onto an existing record)"
    else
        fail "1 the ToolCache tests' surefire reports (above)"
    fi
fi

# ---------------------------------------------------------------------------
printf '\n== 2. the pinned JDK'"'"'s Files.move onto an existing target, on this runner\n'
SYS_TMP="$("${JAVA}" -XshowSettings:properties -version 2>&1 | sed -n 's/^ *java.io.tmpdir = //p' | tr -d '\r')"
[ -n "${SYS_TMP}" ] || die "the JDK reported no java.io.tmpdir"
MOVE_IN_TMP="${SYS_TMP%/}/cometgui-platform-checks-$$"
for where in "${MOVE_IN_TMP}" "$(native "${WORK}/move")"; do
    log="${WORK}/move-$(printf '%s' "${where}" | cksum | cut -d' ' -f1).txt"
    probe_status=0
    "${JAVA}" "$(native "${PROBE}")" move "${where}" > "${log}" 2>&1 || probe_status=$?
    sed 's/^/  /' "${log}"
    [ "${probe_status}" -eq 0 ] || fail "2 the probe exited ${probe_status} in ${where} (above)"
    for key in move.atomic move.atomic+replace; do
        got="$(probe_value "${log}" "${key}")"
        if [ "${got}" = REPLACED ]; then
            pass "2 ${key} onto an existing file in ${where} ($(probe_value "${log}" filestore)): replaced"
        else
            fail "2 ${key} onto an existing file in ${where}: ${got:-no answer}"
        fi
    done
    printf '  MEASURED (not graded): the same move while the target is held open: %s\n' "$(probe_value "${log}" move.atomic.target-open)"
done
if [ "${PLATFORM}" = windows ]; then rm -rf -- "$(cygpath -u -- "${MOVE_IN_TMP}")"; else rm -rf -- "${MOVE_IN_TMP}"; fi

# ---------------------------------------------------------------------------
printf '\n== 3. the pinned JDK'"'"'s sun.jnu.encoding -- THE JDK'"'"'s OWN java, NOT THE PACKAGED LAUNCHER\n'
# witness PARENT -- 0 if Python lists "protéomique łódź" (NFC) under PARENT.
witness() {
    "${PY}" - "$(native "$1")" <<'PY'
import os, sys, unicodedata
want = "protéomique łódź"
names = [unicodedata.normalize("NFC", n) for n in os.listdir(sys.argv[1])]
print(f"  witness: Python lists {ascii(names)}")
sys.exit(0 if want in names else 1)
PY
}
# jnu_case LABEL EXPECT ENV... -- EXPECT is "formed:ENCODING" or "refused:ENCODING".
jnu_case() {
    local label="$1" expect="$2" parent log enc path
    shift 2
    parent="${WORK}/jnu-${label}"
    mkdir -p -- "${parent}"
    log="${parent}.txt"
    if [ "${PLATFORM}" = windows ]; then
        "${JAVA}" "$(native "${PROBE}")" jnu "$(native "${parent}")" > "${log}" 2>&1 || :
    else
        env -i PATH=/usr/bin:/bin "$@" "${JAVA}" "${PROBE}" jnu "${parent}" > "${log}" 2>&1 || :
    fi
    enc="$(probe_value "${log}" sun.jnu.encoding)"
    path="$(probe_value "${log}" path)"
    printf '  %-26s sun.jnu.encoding=%s native.encoding=%s path: %s\n' \
        "${label} [${*:-no locale variable}]" "${enc}" "$(probe_value "${log}" native.encoding)" "${path}"
    case "${expect}" in
        formed:*)
            if [ "${path}" = FORMED ] && { [ "${expect#formed:}" = any ] || [ "${enc}" = "${expect#formed:}" ]; } && witness "${parent}"; then
                pass "3 ${label}: the JDK formed the accented path (sun.jnu.encoding ${enc})"
            else
                fail "3 ${label}: expected the accented path formed with sun.jnu.encoding ${expect#formed:}; got ${enc}, ${path:-no answer}"
            fi ;;
        refused:*)
            case "${path}" in
                REFUSED*)
                    if [ "${enc}" = "${expect#refused:}" ]; then
                        pass "3 ${label}: the JDK refused the accented path (sun.jnu.encoding ${enc}) -- the control"
                    else
                        fail "3 ${label}: refused, but with sun.jnu.encoding ${enc}, expected ${expect#refused:}"
                    fi ;;
                *) fail "3 ${label}: expected a refusal under sun.jnu.encoding ${expect#refused:}; got ${enc}, ${path:-no answer}" ;;
            esac ;;
    esac
}
case "${PLATFORM}" in
    linux)
        jnu_case unset refused:ANSI_X3.4-1968
        jnu_case lang-c refused:ANSI_X3.4-1968 LANG=C
        jnu_case lc-all-posix refused:ANSI_X3.4-1968 LC_ALL=POSIX
        jnu_case utf8-control formed:UTF-8 LC_ALL=C.UTF-8 ;;
    macos)
        jnu_case unset formed:UTF-8
        jnu_case lang-c formed:UTF-8 LANG=C
        jnu_case lc-all-posix formed:UTF-8 LC_ALL=POSIX
        jnu_case utf8-control formed:UTF-8 LANG=en_US.UTF-8 ;;
    windows)
        jnu_case runner-environment formed:any ;;
esac

# ---------------------------------------------------------------------------
if [ "${PLATFORM}" = windows ]; then
    printf '\n== 4. Windows: what a native tool'"'"'s narrow argv receives (GetCommandLineA)\n'
    BASE_PY="$("${PY}" -c 'import sys; print(sys._base_executable)' | tr -d '\r')"
    [ -n "${BASE_PY}" ] || die "the virtualenv's Python names no base interpreter"
    log="${WORK}/argv.txt"
    "${JAVA}" "$(native "${PROBE}")" argv "${BASE_PY}" > "${log}" 2>&1 || :
    sed 's/^/  /' "${log}"
    [ "$(probe_value "${log}" argv.child-exit)" = 0 ] || fail "4 the child that prints GetCommandLineA did not run (above)"
    ARGNAMES=(ascii-only "protéomique" "łódź")
    for i in 0 1 2; do
        got="$(probe_value "${log}" "argv.${i}")"
        case "${got}" in
            "SURVIVES encodable-in-"*"=true"|"LOST encodable-in-"*"=false")
                pass "4 argument ${i}: ${got}" ;;
            *) fail "4 argument ${i}: ${got:-no answer} (an argument must survive exactly when the ANSI code page can encode it)" ;;
        esac
        case "${got}" in
            LOST*) printf 'RESIDUE: argument %s (%s) reaches a narrow-argv native tool damaged under ANSI code page %s: a path with such a character cannot be given to Comet or Percolator on this Windows\n' \
                "${i}" "${ARGNAMES[${i}]}" "$(probe_value "${log}" argv.acp)" ;;
        esac
    done
    [ "$(probe_value "${log}" argv.0)" = "SURVIVES encodable-in-$(probe_value "${log}" sun.jnu.encoding)=true" ] \
        || fail "4 the ASCII argument did not survive: the probe cannot be read"
fi

printf '\n'
if [ "${FAILED}" -eq 0 ]; then
    printf 'release-platform-checks.sh: PASSED on %s\n' "${PLATFORM}"
else
    printf 'release-platform-checks.sh: FAILED -- %s check(s) on %s (above)\n' "${FAILED}" "${PLATFORM}"
    exit 1
fi
