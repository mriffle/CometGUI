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
#   5. WINDOWS ONLY: HOW COMET READS comet.params (PHASE-16 unit 10a).  The
#      product writes comet.params as UTF-8 and its database_name is the
#      FASTA's absolute path; this measures what Comet makes of a non-ASCII
#      letter there.
#      5a. Every Windows Comet and Percolator binary manifests/tools.json
#          offers, fetched by its pin (scripts/ci/platform-checks/
#          windows_tool_probe.py): its RT_MANIFEST text or "absent", its
#          activeCodePage (UTF-8 would make the narrow file API UTF-8), and
#          the file-opening and command-line functions it imports.  Graded
#          only that each was fetched at its pin and read; the rest MEASURED.
#      5b. Real Comet searches (2026.03.0, and 2026.02.2 by the file route)
#          of one fixture spectrum file (scripts/fixtures/fetch-fixture.sh)
#          against the committed FASTA copied into a folder named "fasta-
#          ascii", "fasta-é" (in the runner's code page) and "fasta-ł" (not
#          in it), through the product's own classes
#          (scripts/ci/platform-checks/CometParamsProbe.java, on the jars
#          Maven builds for cometgui-tools and cometgui-params-comet):
#          CanonicalParamsWriter's bytes, CometSearchCommands' argument
#          array, the ProcessService with its narrow-command-line guard.
#          Each letter by the file route (database_name only) and, for
#          2026.03.0, also with -D (DatabaseDelivery.COMMAND_LINE).
#          Printed: SEARCHED with the pepXML's spectrum_query count, FAILED
#          with Comet's message, or NOT STARTED (the guard's refusal); the database
#          path Comet recorded, byte for byte.  Graded: the ASCII control
#          searches on both releases (the product depends on it; it also
#          shows the probe can see a search).  The others MEASURED: they are
#          what a later release's fix starts from.
#      5c. THE PRODUCT REFUSES THEM BEFORE COMET STARTS (PHASE-16 unit 10b;
#          the owner's answer of 2026-12-02, option A).  The same FASTA in
#          "fasta-ascii", "fasta-é" and "fasta-ł", through the product's own
#          pre-run path as a run takes it (scripts/ci/platform-checks/
#          PreRunGuardProbe.java, on the jars Maven builds for
#          cometgui-workflow): a project, the fetched Comet selected at its
#          SHA-256, CometWorkflow.check (Run readiness) and then
#          CometWorkflow.prepare, which records a run only when nothing
#          blocks it.  Both releases with no index mode, and 2026.03.0 also
#          with the peptide and fragment-ion index modes (the database then
#          reaches Comet by -D).  Graded: the probe saw Windows by the
#          product's own os.name reading; the ASCII control is PREPARED;
#          every "é" and "ł" case is REFUSED by prepare with the Windows
#          guard's message (the letter's U+ code, the C:\proteomics example)
#          and leaves no run directory, no comet.params and no Comet output
#          -- nothing exists that could have started Comet.  The probe never
#          starts Comet.
#
#   6. WINDOWS ONLY: HOW THE PRODUCT NAMES THE LIMELIGHT CONVERTER'S FILES
#      (PHASE-16 unit 10c; unit 4e's leftovers).  scripts/ci/platform-checks/
#      WorkingDirectoryProbe.java, on the cometgui-tools jar check 5 built,
#      drives LimelightWorkingDirectory on this runner's file system: a run
#      made in the JVM's temporary directory (C:) with a file under it, a file
#      whose name begins with "-", a run beside it; and the checkout's
#      directory (D:) as a run beside and a file in it.  Graded, against
#      expectations the probe writes itself from the platform's separator: the
#      relative names carry "\" (outputs\comet\k562_3.pin, .\-..., ..\<beside>\
#      ...); a directory on another drive given as a run beside does not stop
#      the conversion; a file on another drive is named by its absolute path,
#      with and without it.  All 6 cases must run: the across-drive ones need
#      the run and the checkout on two drives, as the hosted runner has them.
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

usage() { sed -n '7,108p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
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

# ---------------------------------------------------------------------------
if [ "${PLATFORM}" = windows ]; then
    printf '\n== 5. Windows: how Comet reads comet.params (PHASE-16 units 10a and 10b)\n'
    printf -- '-- 5a. the RT_MANIFEST and imports of every offered Windows Comet and Percolator binary\n'
    T5="$(date +%s)"
    tools_log="${WORK}/tool-manifests.txt"
    probe_status=0
    "${PY}" -I "$(native "${SCRIPT_DIR}/platform-checks/windows_tool_probe.py")" \
        --manifest "$(native "${ROOT}/manifests/tools.json")" --cache "$(native "${WORK}/tools")" \
        > "${tools_log}" 2>&1 || probe_status=$?
    sed 's/^/  /' "${tools_log}"
    if [ "${probe_status}" -eq 0 ]; then
        pass "5a every offered Windows Comet and Percolator binary fetched at its pin and read as a PE image ($(grep -c '|activeCodePage|' "${tools_log}") binaries; activeCodePage: $(sed -n 's/^PROBE|\([^|]*\)|activeCodePage|/\1=/p' "${tools_log}" | tr -d '\r' | paste -sd ' ' -))"
    else
        fail "5a a Windows tool binary could not be fetched at its pin or read (above)"
    fi

    printf -- '-- 5b. real Comet searches, comet.params written by the product'"'"'s writer\n'
    fixture_status=0
    bash "${ROOT}/scripts/fixtures/fetch-fixture.sh" > "${WORK}/fixture.txt" 2>&1 || fixture_status=$?
    tail -3 "${WORK}/fixture.txt" | sed 's/^/  /'
    SPECTRUM="${ROOT}/scratch/fixture-ci/20100614_Velos1_TaGe_SA_K562_3.mzML"
    FASTA="${ROOT}/fixtures/human-k562-subset/uniprot-human-2026_02-k562-subset.fasta"
    jars_status=0
    (cd -- "${ROOT}" && mvn -B -Dmaven.repo.local="$(native "${ROOT}/_build/m2repo")" \
        -Dspotless.check.skip=true -Dcheckstyle.skip=true -Dspotbugs.skip=true -Djacoco.skip=true \
        -pl cometgui-tools,cometgui-params-comet,cometgui-workflow -am -DskipTests \
        package dependency:copy-dependencies -DincludeScope=runtime) > "${WORK}/probe-maven.log" 2>&1 || jars_status=$?
    shopt -s nullglob
    jars=("${ROOT}"/cometgui-tools/target/cometgui-tools-*.jar "${ROOT}"/cometgui-params-comet/target/cometgui-params-comet-*.jar \
        "${ROOT}"/cometgui-tools/target/dependency/*.jar "${ROOT}"/cometgui-params-comet/target/dependency/*.jar)
    shopt -u nullglob
    CLASSPATH_5B=""
    for jar in "${jars[@]}"; do
        case "${jar}" in *-sources.jar|*-javadoc.jar|*-tests.jar) continue ;; esac
        CLASSPATH_5B="${CLASSPATH_5B}${CLASSPATH_5B:+;}$(native "${jar}")"
    done
    # 5c's: the workflow module and everything it needs at run time.
    shopt -s nullglob
    jars=("${ROOT}"/cometgui-workflow/target/cometgui-workflow-*.jar "${ROOT}"/cometgui-workflow/target/dependency/*.jar)
    shopt -u nullglob
    CLASSPATH_5C=""
    for jar in "${jars[@]}"; do
        case "${jar}" in *-sources.jar|*-javadoc.jar|*-tests.jar) continue ;; esac
        CLASSPATH_5C="${CLASSPATH_5C}${CLASSPATH_5C:+;}$(native "${jar}")"
    done
    if [ "${fixture_status}" -ne 0 ] || [ ! -s "${SPECTRUM}" ]; then
        fail "5b the fixture spectrum could not be fetched (scripts/fixtures/fetch-fixture.sh exit ${fixture_status}; ${WORK#"${ROOT}/"}/fixture.txt)"
    elif [ "${jars_status}" -ne 0 ] || ! grep -q 'BUILD SUCCESS' "${WORK}/probe-maven.log"; then
        tail -30 "${WORK}/probe-maven.log"
        fail "5b Maven could not build the product jars the probe runs on (exit ${jars_status}; ${WORK#"${ROOT}/"}/probe-maven.log)"
    else
        for release in 2026.03.0 2026.02.2; do
            exe="$(sed -n "s/^PROBE|comet ${release}|file|//p" "${tools_log}" | tr -d '\r' | head -1)"
            if [ -z "${exe}" ]; then fail "5b no fetched Comet ${release} (5a)"; continue; fi
            cases=(ascii:file e-acute:file l-stroke:file)
            [ "${release}" = 2026.03.0 ] && cases+=(e-acute:-D l-stroke:-D)
            log="${WORK}/comet-${release}.txt"
            "${JAVA}" -cp "${CLASSPATH_5B}" "$(native "${SCRIPT_DIR}/platform-checks/CometParamsProbe.java")" \
                "${exe}" "${release}" "$(native "${WORK}/comet")" "$(native "${SPECTRUM}")" "$(native "${FASTA}")" \
                "${cases[@]}" > "${log}" 2>&1 || :
            sed 's/^/  /' "${log}"
            control="$(sed -n "s/^PROBE|comet ${release} ascii file|outcome|//p" "${log}" | tr -d '\r')"
            case "${control}" in
                SEARCHED*) pass "5b Comet ${release} searched with comet.params naming an ASCII FASTA path, as the product writes and starts it: ${control}" ;;
                *) fail "5b Comet ${release}, the ASCII control: ${control:-no answer} -- the product's own Comet start does not search on this runner, or the probe cannot be read" ;;
            esac
            for c in "e-acute file" "l-stroke file" "e-acute -D" "l-stroke -D"; do
                got="$(sed -n "s/^PROBE|comet ${release} ${c}|outcome|//p" "${log}" | tr -d '\r')"
                [ -n "${got}" ] || continue
                printf 'MEASURED: Comet %s, FASTA folder %s: %s; recorded database: %s\n' "${release}" "${c}" "${got}" \
                    "$(sed -n "s/^PROBE|comet ${release} ${c}|pepxml-database|//p" "${log}" | tr -d '\r')"
            done
        done

        printf -- '-- 5c. the product'"'"'s pre-run check refuses those folders before Comet starts\n'
        for release in 2026.03.0 2026.02.2; do
            exe="$(sed -n "s/^PROBE|comet ${release}|file|//p" "${tools_log}" | tr -d '\r' | head -1)"
            if [ -z "${exe}" ]; then fail "5c no fetched Comet ${release} (5a)"; continue; fi
            cases=(ascii:none e-acute:none l-stroke:none)
            [ "${release}" = 2026.03.0 ] && cases+=(e-acute:peptide l-stroke:fragment-ion)
            log="${WORK}/prerun-${release}.txt"
            "${JAVA}" -cp "${CLASSPATH_5C}" "$(native "${SCRIPT_DIR}/platform-checks/PreRunGuardProbe.java")" \
                "${exe}" "${release}" "$(native "${WORK}/prerun")" "$(native "${SPECTRUM}")" "$(native "${FASTA}")" \
                "${cases[@]}" > "${log}" 2>&1 || :
            sed 's/^/  /' "${log}"
            host="$(sed -n "s/^PROBE|pre-run ${release}|host|//p" "${log}" | tr -d '\r')"
            case "${host}" in
                os.name=Windows*) ;;
                *) fail "5c Comet ${release}: the probe did not see Windows by the product's own os.name reading (${host:-no answer}), so it graded nothing" ; continue ;;
            esac
            for c in "${cases[@]}"; do
                label="pre-run ${release} ${c%%:*} ${c#*:}"
                value() { sed -n "s/^PROBE|${label}|$1|//p" "${log}" | tr -d '\r' | head -1; }
                outcome="$(value outcome)"
                left="runs: $(value runs); comet.params: $(value comet-params); Comet outputs: $(value comet-outputs)"
                if [ "${c%%:*}" = ascii ]; then
                    case "${outcome}" in
                        PREPARED*) pass "5c Comet ${release}, the ASCII control (${c#*:}): not refused -- ${outcome}" ;;
                        *) fail "5c Comet ${release}, the ASCII control (${c#*:}): ${outcome:-no answer} -- a plain path must not be refused, or the probe cannot be read" ;;
                    esac
                    continue
                fi
                code="U+00E9"; [ "${c%%:*}" = l-stroke ] && code="U+0142"
                guard="$(value guard)"
                if [[ "${outcome}" == "REFUSED BEFORE COMET:"*", 1 by the Windows guard" ]] \
                    && [[ "${guard}" == *"holds '\\u"*"' (${code}), which is not a plain English letter"* ]] \
                    && [[ "${guard}" == *"for example C:\\proteomics -- and choose it again." ]] \
                    && [ "${left}" = "runs: 0 run directories; comet.params: 0 []; Comet outputs: 0 []" ]; then
                    pass "5c Comet ${release}, FASTA folder ${c%%:*} (${c#*:}): refused before Comet started, with the guard's message naming ${code}; ${left}"
                else
                    fail "5c Comet ${release}, FASTA folder ${c%%:*} (${c#*:}): ${outcome:-no answer}; guard: ${guard:-none}; ${left} -- the refusal must come from the pre-run check, name ${code}, and leave nothing that could start Comet"
                fi
            done
        done
    fi
    printf '  check 5 took %s s\n' "$(( $(date +%s) - T5 ))"

    printf '\n== 6. Windows: how the product names the Limelight converter'"'"'s files (PHASE-16 unit 10c)\n'
    lwd_log="${WORK}/working-directory.txt"
    if [ "${jars_status}" -ne 0 ] || ! grep -q 'BUILD SUCCESS' "${WORK}/probe-maven.log"; then
        fail "6 Maven could not build the cometgui-tools jar the probe runs on (exit ${jars_status}; ${WORK#"${ROOT}/"}/probe-maven.log)"
    else
        lwd_status=0
        "${JAVA}" -cp "${CLASSPATH_5B}" "$(native "${SCRIPT_DIR}/platform-checks/WorkingDirectoryProbe.java")" \
            - "$(native "${ROOT}")" > "${lwd_log}" 2>&1 || lwd_status=$?
        sed 's/^/  /' "${lwd_log}"
        lwd_cases="$(sed -n 's/^PROBE|lwd|cases|//p' "${lwd_log}" | tr -d '\r')"
        lwd_roots="$(sed -n 's/^PROBE|lwd|roots|//p' "${lwd_log}" | tr -d '\r')"
        if [ "${lwd_status}" -eq 0 ] && [ "${lwd_cases}" = 6 ] && ! grep -q '|WRONG|' "${lwd_log}"; then
            pass "6 LimelightWorkingDirectory on this runner (roots ${lwd_roots}): a file under the run, a name beginning with -, the run itself and a run beside it named relative with \\; a directory on the other drive given as a run beside does not stop it, and a file there is named by its absolute path (6 of 6)"
        else
            fail "6 LimelightWorkingDirectory: probe exit ${lwd_status}, ${lwd_cases:-no} case(s) graded (6 required: the across-drive cases need the checkout and the temporary directory on two drives, roots ${lwd_roots:-unknown}); above"
        fi
    fi
fi

printf '\n'
if [ "${FAILED}" -eq 0 ]; then
    printf 'release-platform-checks.sh: PASSED on %s\n' "${PLATFORM}"
else
    printf 'release-platform-checks.sh: FAILED -- %s check(s) on %s (above)\n' "${FAILED}" "${PLATFORM}"
    exit 1
fi
