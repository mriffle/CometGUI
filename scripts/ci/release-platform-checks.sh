#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-platform-checks.sh -- what this runner's file system and the pinned
# JDK do, measured on the release runner itself (PHASE-16 unit 9).  It needs
# no packaged application, so it runs on every platform, macOS included.
#
#   bash scripts/ci/release-platform-checks.sh
#   bash scripts/ci/release-platform-checks.sh --help
#   bash scripts/ci/release-platform-checks.sh --self-test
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
#      5d. WHAT THE PRODUCT NOW PREPARES AND STILL REFUSES FROM ACCENTED FOLDERS
#          (PHASE-16 unit 10h; the owner's answer of 2026-12-04: repair Comet's
#          pepXML on Windows).  Unit 10f refused any letter above U+007F in the
#          project's runs folder, a spectrum file's folder and its name; since
#          unit 10h run-comet repairs the three pepXML attributes those folders
#          reach, so only what still cannot work is refused.  The same probe as
#          5c, the fetched Comet 2026.03.0, no index mode, the FASTA in
#          "fasta-ascii".  Graded: the ASCII control, project-e-acute (the
#          project under "protéomique run") and spectra-e-acute (the spectrum in
#          "spectres é") PREPARED -- "é" is in the runner's code page 1252;
#          project-l-stroke (the project under "łódź") and spectra-l-stroke (the
#          spectrum in "spectres ł") REFUSED by prepare with exactly one problem,
#          made by the Windows pepXML guard alone, naming U+0142 and saying the
#          code page cannot represent it (the project's refusal says CometGUI
#          cannot move the project; the folder's gives C:\CometData), leaving 0
#          run directories, 0 comet.params and 0 Comet outputs; name-e-acute (the
#          spectrum named "protéome.mzML" in a plain folder) REFUSED the same way
#          with U+00E9 and "Rename the file": a spectrum file's name reaches the
#          PIN and Percolator's files too, which are not repaired (measured,
#          docs/developer/e2e_harness.rst).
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
#      with and without it.  Graded by NAME against the list LWD_CASES below
#      (under-run, dash-name, the-run, beside-run, across-drives-beside,
#      across-drives-file, across-drives-no-beside): each printed exactly once
#      and OK, no WRONG, no case the list does not name, the probe's own count
#      equal to the list's length and its exit 0.  All 7 must run: the
#      across-drive ones need the run and the checkout on two drives, as the
#      hosted runner has them.
#
#   7. WINDOWS ONLY, A DIAGNOSTIC THAT GRADES NOTHING: WHY THE PRODUCT'S PROBE
#      DOES OR DOES NOT OBSERVE PERCOLATOR 3.07.1'S XML OUTPUT (PHASE-16 unit
#      10e; release run 12's Tier B scenario did not).  scripts/ci/
#      platform-checks/PercolatorXmlProbe.java, on check 5's jars, runs the
#      3.07.1 member check 5a fetched and verified: its own -h (exit, version
#      banner, the lines naming --xmloutput and --decoy-xml-output), then the
#      product's own PercolatorCapabilityProbe three times through the
#      product's ProcessService -- the executable in "exe-ascii" with the
#      workspace in "ws-ascii" (the control), the executable in "protéomique
#      run" (Tier B's shape), the workspace in "ws-é" -- printing, for each
#      -X and -X -Z run, the argument array, the exit code, the end of its
#      output, the document's size and PoutDocument's reading of it (or its
#      parse exception), the bytes around its first non-ASCII byte and its
#      <command_line> element as written, then the capabilities the probe
#      returned.  Since unit 10e round 2 (the owner's option B: repair that
#      element on Windows) each document's line is followed by the verdict of
#      the product's PoutCommandLineRepair -- the rule the probe now applies
#      first -- with the code page (sun.jnu.encoding) and the original's and
#      the copy's SHA-256, and a summary line names each verdict.  Every line
#      is labelled DIAGNOSTIC; none is a [PASS] or a [FAIL], and nothing here
#      changes the exit status.
#
#   8. WINDOWS ONLY, A DIAGNOSTIC THAT GRADES NOTHING: DOES COMET'S pepXML
#      CARRY CODE-PAGE BYTES WHEN THE RUN FOLDER IS ACCENTED (PHASE-16 unit
#      10e, the owner's condition 8: measure, do not repair).  scripts/ci/
#      platform-checks/PepXmlRunFolderProbe.java, on check 5's jars, runs the
#      Comet 2026.03.0 check 5a fetched as the product starts a search (its
#      comet.params writer, RunLayout, CometSearchCommands, ProcessService),
#      three times: the project and spectrum on plain paths (the control),
#      the project under "protéomique run" (only the run folder accented),
#      and the project and spectrum both under it (Tier B's shape).  The FASTA
#      stays plain (unit 10b).  For each it prints every attribute or text of
#      the pepXML holding a byte outside ASCII, whether the file is strict
#      UTF-8, whether the product's CometPepXmlValidator accepts it, and
#      whether the JDK's XML parser reads it to the end.
#
#   9. EVERY PLATFORM: A FOLDER HOLDING "&" IS REFUSED BEFORE COMET STARTS
#      (PHASE-16 unit 10f; tier 1's ruling of 2026-12-04).  Comet echoes every
#      parameter's value into its pepXML unescaped, so "&", "<" and '"' in
#      the FASTA's path make the file unreadable on every platform
#      (docs/developer/e2e_harness.rst, measured on Linux).  PreRunGuardProbe
#      .java, on the product's jars (check 5's on Windows, built here
#      elsewhere), with a stand-in Comet executable and a stand-in spectrum
#      file -- the probe never starts Comet, and the pre-run check reads
#      only that each exists, can be read and is named as Comet's input --
#      and the committed FASTA: the ASCII control (prepared) and fasta-amp
#      (the FASTA in "fasta-&").  Graded: the control PREPARED; fasta-amp
#      REFUSED by prepare with exactly one problem, made by the XML
#      character guard, naming U+0026, leaving 0 run directories, 0
#      comet.params and 0 Comet outputs.
#
#  10. WINDOWS ONLY: A REAL SEARCH COMPLETES FROM AN ACCENTED HOME AND AN
#      ACCENTED SPECTRA FOLDER (PHASE-16 unit 10h, the owner's condition 8 of
#      2026-12-04).  scripts/ci/platform-checks/PepXmlRepairRunProbe.java, on
#      5c's jars, runs the fetched Comet 2026.03.0 through the product's own
#      workflow engine -- CometWorkflow.check, prepare and start, every stage a
#      search without Percolator runs, validate-comet-outputs among them -- on
#      the fixture spectrum and the committed FASTA (in "fasta-ascii"), with the
#      project where CometGUI keeps it on Windows, <home>\AppData\Roaming\
#      CometGUI\projects\default: ascii (the control: a plain home and plain
#      spectra), home-e-acute (<home> under "protéomique run") and
#      home-and-spectra-e-acute (the spectrum in <home>\spectres é too).
#      Graded: the probe saw Windows by the product's own os.name reading; each
#      case READY with no problem and COMPLETED (every stage succeeded); the
#      control's repair "not needed", no original written or recorded; each
#      accented case's repair "repaired", the code page in run-comet's detail
#      and in the run's setting equal to sun.jnu.encoding (read at run time),
#      Comet's original and the copy both present with the SHA-256 files[]
#      records, the copy holding "é" as UTF-8 and the original the code page's
#      byte; every case's validate-comet-outputs counted spectrum queries.  On
#      Linux and macOS there is no Windows Comet to run and the repair is never
#      active, so check 10 is not run there (it says so); the never-off-Windows
#      behaviour is the workflow module's CometPepXmlRepairStageTest.
#
#  11. WINDOWS ONLY: A STEP RUN AGAIN OVER ITS OWN READ-ONLY OUTPUTS (PHASE-16
#      unit 16m; tier 1's ruling p16b-owner-1206, item 4).  The product makes
#      a step's raw outputs read-only (PercolatorSteps.makeReadOnly: on NTFS,
#      which offers no POSIX view, the DOS read-only attribute), and a step that
#      runs again first clears that flag and then deletes them
#      (PercolatorSteps.deleteEarlierAttempt and clearReadOnly): Windows'
#      DeleteFile refuses a read-only file.  PepXmlRepairRunProbe.java's case
#      rerun-home-e-acute, on 5c's jars, runs check 10's home-e-acute search
#      through the product's workflow engine -- run-comet repairs the pepXML
#      and makes the original and the copy read-only -- and then the same run
#      again as the application's retry starts it (WorkflowRunPort.retry): one
#      byte appended to the run's k562_3.pin, so a recorded result no longer
#      matches; the engine's reuse check refuses and offers the steps to run
#      again; that attempt is started.  Graded: the probe saw Windows; the
#      first attempt READY, COMPLETED and repaired; the original and the copy
#      carrying the DOS read-only attribute, with no POSIX view (read through
#      the DOS view, not assumed); the control -- a file of the probe's own,
#      made read-only by the product's RunResultFiles.makeReadOnly, REFUSED by a
#      bare Files.delete with AccessDeniedException, the delete a re-run would
#      make without the fix, so this check can see the fix missing; the reuse
#      check refused with run-comet among the steps to run again; the retry's
#      attempt SUCCEEDED with no failure, every step run again succeeded and
#      the rest reused, run-comet's last stage.finished in attempt 2,
#      succeeded and repaired; both files replaced (modified later than the first
#      attempt's) and carrying the DOS read-only attribute again; the probe's
#      exit 0.  On Linux and macOS it is not run (it says so): there the flag
#      is POSIX permissions, which never stop a delete; the Windows refusal is
#      stood in by CometPepXmlRepairStageTest's WindowsDelete (check 11's own
#      sequence: theReleaseChecksRetryReplacesTheReadOnlyFiles).
#
# --self-test grades fake check-6 transcripts (no Java, no Windows): release
# run 9's own green one, and each way it can be wrong (a case missing,
# WRONG, printed twice, unknown, one root, the count differing, exit 1); fake
# pre-run transcripts by the grade checks 5d and 9 share (refused as wanted,
# and each way a refusal can be wrong); check 5d's whole grade on unit 10h's
# verdicts and on release run 15's (unit 10f's "é" refused: red); check
# 10's grade on a completed repair and on each way it can fail to show one;
# and check 11's on a re-run that replaced the read-only files and on each way
# it can fail to show one -- the transcript the probe prints when the flag is
# not cleared (run-comet FAILED with AccessDeniedException, nothing replaced)
# among them.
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

usage() { sed -n '7,250p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
die() { printf 'release-platform-checks.sh: %s\n' "$*" >&2; exit 2; }
FAILED=0
pass() { printf '[PASS] %s\n' "$*"; }
fail() { printf '[FAIL] %s\n' "$*"; FAILED=$((FAILED + 1)); }

# Check 6's cases, by the names WorkingDirectoryProbe.java prints.  The grade
# is by name, not by a count: a case the probe stops printing, prints twice
# or adds is red here until this list says so.
LWD_CASES="under-run dash-name the-run beside-run across-drives-beside across-drives-file across-drives-no-beside"

# names_not_in "A B C" -- each name read from standard input that the list does
# not hold, printed as " name".  A function, not a case inside $( ): macOS's
# bash 3.2 takes a case pattern's ) as the end of a command substitution, a
# syntax error only when it runs (scripts/ci/bash32_compat.py).
names_not_in() {
    local name
    while read -r name; do
        case " $1 " in
            *" ${name} "*) ;;
            *) printf ' %s' "${name}" ;;
        esac
    done
}

# grade_lwd TRANSCRIPT EXIT_STATUS -- check 6's one [PASS] or [FAIL] line.
grade_lwd() {
    local lines status="$2" name printed ok wanted=0 problems="" known extra cases roots
    lines="$(tr -d '\r' < "$1")"
    roots="$(printf '%s\n' "${lines}" | sed -n 's/^PROBE|lwd|roots|//p' | head -1)"
    for name in ${LWD_CASES}; do
        wanted=$((wanted + 1))
        printed="$(printf '%s\n' "${lines}" | grep -c "^PROBE|lwd|${name}|" || true)"
        ok="$(printf '%s\n' "${lines}" | grep -c "^PROBE|lwd|${name}|OK|" || true)"
        if [ "${printed}" -ne 1 ]; then
            problems="${problems}; ${name} printed ${printed} time(s)"
        elif [ "${ok}" -ne 1 ]; then
            problems="${problems}; ${name} not OK"
        fi
    done
    known="separator roots cases ${LWD_CASES}"
    extra="$(printf '%s\n' "${lines}" | sed -n 's/^PROBE|lwd|\([^|]*\)|.*/\1/p' | sort -u \
        | names_not_in "${known}")"
    [ -z "${extra}" ] || problems="${problems}; case(s) the list does not name:${extra}"
    if printf '%s\n' "${lines}" | grep -q '^PROBE|lwd|[^|]*|WRONG|'; then
        problems="${problems}; a WRONG line"
    fi
    cases="$(printf '%s\n' "${lines}" | sed -n 's/^PROBE|lwd|cases|//p')"
    [ "${cases}" = "${wanted}" ] || problems="${problems}; the probe counted ${cases:-no} case(s), the list holds ${wanted}"
    [ "${status}" = 0 ] || problems="${problems}; probe exit ${status}"
    if [ -z "${problems}" ]; then
        pass "6 LimelightWorkingDirectory on this runner (roots ${roots}): a file under the run, a name beginning with -, the run itself and a run beside it named relative with \\; a directory on the other drive given as a run beside does not stop it, and a file there is named by its absolute path, given that run beside and not (${wanted} of ${wanted} by name: ${LWD_CASES// /, })"
    else
        fail "6 LimelightWorkingDirectory:${problems#;} (all ${wanted} by name are required, each once and OK: ${LWD_CASES// /, }; the across-drive cases need the checkout and the temporary directory on two drives, roots ${roots:-unknown}); above"
    fi
}

# --self-test: check 6's grade on fake transcripts.  The green one is release
# run 9's own (job 143929865368, 2026-12-03), which the old count-of-6 grade
# failed.
lwd_self_test() {
    local dir green verdict want name status edit words problems=0 n=0 out
    dir="$(mktemp -d)"
    # Written to a file, not read through $(cat <<...): macOS's bash 3.2 matches the
    # quotes of a here-document inside $( ) as code, and the apostrophe below
    # was "unexpected EOF" there (release run 10).
    cat > "${dir}/green.txt" <<'TRANSCRIPT'
PROBE|lwd|separator|\
PROBE|lwd|roots|C:\|D:\
PROBE|lwd|under-run|OK|outputs\comet\k562_3.pin
PROBE|lwd|dash-name|OK|.\-k562.target.pout.xml
PROBE|lwd|the-run|OK|.
PROBE|lwd|beside-run|OK|..\lwd-beside-8587791478332514818\k562_4.pin
PROBE|lwd|across-drives-beside|OK|the run's working directory was made
PROBE|lwd|across-drives-file|OK|D:\a\CometGUI\CometGUI\lwd-probe-8100.txt
PROBE|lwd|across-drives-no-beside|OK|D:\a\CometGUI\CometGUI\lwd-probe-8100.txt
PROBE|lwd|cases|7
TRANSCRIPT
    green="$(cat "${dir}/green.txt")"
    # name TAB exit TAB verdict TAB the sed program that makes it from the green one TAB words the line must hold
    while IFS=$'\t' read -r name status want edit words; do
        n=$((n + 1))
        printf '%s\n' "${green}" | sed "${edit}" | sed 's/$/\r/' > "${dir}/${name}.txt"
        out="$(grade_lwd "${dir}/${name}.txt" "${status}")"
        verdict="${out%%]*}]"
        if [ "${verdict}" = "${want}" ] && [[ "${out}" == *"${words}"* ]]; then
            printf '  ok   %-22s %s\n' "${name}" "${out:0:160}"
        else
            printf '  BAD  %-22s want %s with "%s"; got: %s\n' "${name}" "${want}" "${words}" "${out}"
            problems=$((problems + 1))
        fi
    done <<'CASES'
green-run-9	0	[PASS]	s/^//	(7 of 7 by name: under-run, dash-name, the-run, beside-run, across-drives-beside, across-drives-file, across-drives-no-beside)
a-case-missing	0	[FAIL]	/across-drives-file|OK/d	across-drives-file printed 0 time(s)
a-case-wrong	1	[FAIL]	s/^PROBE.lwd.beside-run.OK.*/PROBE|lwd|beside-run|WRONG|got C:\\x\\k562_4.pin, want ..\\x\\k562_4.pin/	beside-run not OK; a WRONG line; probe exit 1
wrong-yet-exit-0	0	[FAIL]	s/^PROBE.lwd.the-run.OK.*/PROBE|lwd|the-run|WRONG|got C:\\r, want ./	the-run not OK; a WRONG line
a-case-twice	0	[FAIL]	/the-run|OK/p	the-run printed 2 time(s)
an-unknown-case	0	[FAIL]	/cases/i\PROBE|lwd|across-drives-new|OK|x	case(s) the list does not name: across-drives-new
one-root	0	[FAIL]	/across-drives/d; /cases/i\PROBE|lwd|across-drives|ONE ROOT|C:\\ is the root of both	across-drives-beside printed 0 time(s)
count-says-6	0	[FAIL]	s/cases|7/cases|6/	the probe counted 6 case(s), the list holds 7
count-says-8	0	[FAIL]	s/cases|7/cases|8/	the probe counted 8 case(s), the list holds 7
no-count	0	[FAIL]	/cases/d	the probe counted no case(s), the list holds 7
exit-1-all-ok	1	[FAIL]	s/^//	probe exit 1
empty	0	[FAIL]	d	under-run printed 0 time(s)
CASES
    rm -rf -- "${dir}"
    if [ "${problems}" -eq 0 ]; then
        printf 'release-platform-checks.sh --self-test: PASSED -- %s check-6 transcripts graded as expected\n' "${n}"
    else
        printf 'release-platform-checks.sh --self-test: FAILED -- %s of %s check-6 transcript(s) not graded as expected\n' "${problems}" "${n}"
        exit 1
    fi
}

# refused_problems LOG LABEL GUARDS WORD... -- empty when PreRunGuardProbe's case
# LABEL was refused by prepare with exactly one problem, the guards line is
# GUARDS, the first refusal printed holds every WORD, and nothing was left
# that could start Comet; otherwise what is wrong, for the [FAIL] line.
# Checks 5d and 9 grade with it.
refused_problems() {
    local log="$1" label="$2" guards="$3" word problems="" outcome got guard left
    shift 3
    outcome="$(sed -n "s/^PROBE|${label}|outcome|//p" "${log}" | tr -d '\r' | head -1)"
    got="$(sed -n "s/^PROBE|${label}|guards|//p" "${log}" | tr -d '\r' | head -1)"
    guard="$(sed -n "s/^PROBE|${label}|guard|//p" "${log}" | tr -d '\r' | head -1)"
    left="runs: $(sed -n "s/^PROBE|${label}|runs|//p" "${log}" | tr -d '\r' | head -1)"
    left="${left}; comet.params: $(sed -n "s/^PROBE|${label}|comet-params|//p" "${log}" | tr -d '\r' | head -1)"
    left="${left}; Comet outputs: $(sed -n "s/^PROBE|${label}|comet-outputs|//p" "${log}" | tr -d '\r' | head -1)"
    case "${outcome}" in
        "REFUSED BEFORE COMET: prepare threw RunBlockedException, 1 problem(s),"*) ;;
        *) problems="${problems}; outcome: ${outcome:-none}" ;;
    esac
    [ "${got}" = "${guards}" ] || problems="${problems}; guards: ${got:-none}, wanted ${guards}"
    for word in "$@"; do
        [[ "${guard}" == *"${word}"* ]] || problems="${problems}; the refusal does not say: ${word}"
    done
    [ "${left}" = "runs: 0 run directories; comet.params: 0 []; Comet outputs: 0 []" ] \
        || problems="${problems}; left: ${left}"
    printf '%s' "${problems#; }"
}

# --self-test, part 2: refused_problems on fake pre-run transcripts.  The
# refused one is the probe's own output for 5d's project-e-acute, run on Linux
# with --force-windows (PHASE-16 unit 10f).
prerun_self_test() {
    local dir name want edit words problems=0 n=0 out
    dir="$(mktemp -d)"
    cat > "${dir}/source.txt" <<'PRERUN'
PROBE|pre-run 2026.03.0 project-e-acute none|outcome|REFUSED BEFORE COMET: prepare threw RunBlockedException, 1 problem(s), 0 by the Windows guard
PROBE|pre-run 2026.03.0 project-e-acute none|guards|windows-params=0 windows-pepxml=1 xml-characters=0
PROBE|pre-run 2026.03.0 project-e-acute none|guard|The project's runs folder D:\a\prot\u00E9omique run\project\runs holds '\u00E9' (U+00E9), which is not a plain English letter, digit or punctuation mark. On Windows, Comet cannot write its results correctly ... -- for example C:\CometData -- and move the project there.
PROBE|pre-run 2026.03.0 project-e-acute none|runs|0 run directories
PROBE|pre-run 2026.03.0 project-e-acute none|comet-params|0 []
PROBE|pre-run 2026.03.0 project-e-acute none|comet-outputs|0 []
PRERUN
    # name TAB verdict (empty: refused as wanted) TAB the sed program that makes it from the refused one TAB words the verdict must hold
    while IFS=$'\t' read -r name want edit words; do
        n=$((n + 1))
        sed "${edit}" "${dir}/source.txt" | sed 's/$/\r/' > "${dir}/${name}.txt"
        out="$(refused_problems "${dir}/${name}.txt" "pre-run 2026.03.0 project-e-acute none" \
            "windows-params=0 windows-pepxml=1 xml-characters=0" "The project's runs folder" "(U+00E9)" "C:\CometData")"
        if { [ "${want}" = refused ] && [ -z "${out}" ]; } || { [ "${want}" = wrong ] && [[ "${out}" == *"${words}"* ]]; }; then
            printf '  ok   %-22s %s\n' "${name}" "${out:-refused as wanted}"
        else
            printf '  BAD  %-22s want %s with "%s"; got: %s\n' "${name}" "${want}" "${words}" "${out:-refused as wanted}"
            problems=$((problems + 1))
        fi
    done <<'CASES'
refused	refused	s/^//	-
prepared	wrong	s/|outcome|.*/|outcome|PREPARED: run x recorded, not refused/	outcome: PREPARED
two-problems	wrong	s/1 problem(s)/2 problem(s)/	outcome: REFUSED BEFORE COMET: prepare threw RunBlockedException, 2 problem(s)
another-guard	wrong	s/windows-params=0 windows-pepxml=1/windows-params=1 windows-pepxml=0/	guards: windows-params=1 windows-pepxml=0 xml-characters=0
no-guards-line	wrong	/|guards|/d	guards: none
other-letter	wrong	s/(U+00E9)/(U+0142)/	the refusal does not say: (U+00E9)
no-example	wrong	s/C:\\CometData/C:\\proteomics/	the refusal does not say: C:\CometData
a-run-left	wrong	s/|runs|0 run/|runs|1 run/	left: runs: 1 run directories
comet-params-left	wrong	s/|comet-params|0 \[\]/|comet-params|1 [project\/runs\/x\/parameters\/comet.params]/	left: runs: 0 run directories; comet.params: 1
empty	wrong	d	outcome: none
CASES
    rm -rf -- "${dir}"
    if [ "${problems}" -eq 0 ]; then
        printf 'release-platform-checks.sh --self-test: PASSED -- %s pre-run transcripts graded as expected\n' "${n}"
    else
        printf 'release-platform-checks.sh --self-test: FAILED -- %s of %s pre-run transcript(s) not graded as expected\n' "${problems}" "${n}"
        exit 1
    fi
}

# Check 5d's cases since unit 10h, by the labels PreRunGuardProbe.java knows.
CASES_5D="ascii:none project-e-acute:none spectra-e-acute:none name-e-acute:none project-l-stroke:none spectra-l-stroke:none"

# grade_5d LOG -- check 5d's [PASS] and [FAIL] lines from PreRunGuardProbe's transcript: the
# control and the "é" folders PREPARED (unit 10h repairs Comet's pepXML), "ł" in either folder
# and "é" in a spectrum's name REFUSED by the Windows pepXML guard alone, nothing left behind.
grade_5d() {
    local log="$1" host name outcome c w1 w2 w3 problems
    host="$(sed -n "s/^PROBE|pre-run 2026.03.0|host|//p" "${log}" | tr -d '\r' | head -1)"
    case "${host}" in
        os.name=Windows*) ;;
        *) fail "5d the probe did not see Windows by the product's own os.name reading (${host:-no answer}), so it graded nothing"; return 0 ;;
    esac
    for name in ascii project-e-acute spectra-e-acute; do
        outcome="$(sed -n "s/^PROBE|pre-run 2026.03.0 ${name} none|outcome|//p" "${log}" | tr -d '\r' | head -1)"
        case "${outcome}" in
            PREPARED*) pass "5d ${name}: not refused -- ${outcome}" ;;
            *) fail "5d ${name}: ${outcome:-no answer} -- since unit 10h a letter the code page holds is prepared in the project's and the spectra's folders (run-comet repairs Comet's pepXML), or the probe cannot be read" ;;
        esac
    done
    for c in "project-l-stroke|(U+0142)|cannot represent|cannot move it" \
        "spectra-l-stroke|(U+0142)|cannot represent|C:\\CometData" \
        "name-e-acute|(U+00E9)|The name of spectrum file 1, prot|Rename the file"; do
        IFS='|' read -r name w1 w2 w3 <<EOF
${c}
EOF
        problems="$(refused_problems "${log}" "pre-run 2026.03.0 ${name} none" \
            "windows-params=0 windows-pepxml=1 xml-characters=0" "${w1}" "${w2}" "${w3}")"
        if [ -z "${problems}" ]; then
            pass "5d ${name}: refused before Comet started by the Windows pepXML guard alone, naming ${w1}; runs: 0, comet.params: 0, Comet outputs: 0"
        else
            fail "5d ${name}: ${problems} -- the refusal must come from the pre-run check's Windows pepXML guard alone, name ${w1}, and leave nothing that could start Comet"
        fi
    done
}

# --self-test, part 3: check 5d's whole grade.  The green transcript is unit 10h's verdicts as
# the probe prints them; "run-15" is release run 15's (unit 10f: every "é" refused), red now.
grade_5d_self_test() {
    local dir name want edit out fails problems=0 n=0
    dir="$(mktemp -d)"
    cat > "${dir}/source.txt" <<'PRERUN'
PROBE|pre-run 2026.03.0|host|os.name=Windows Server 2025 sun.jnu.encoding=Cp1252
PROBE|pre-run 2026.03.0 ascii none|outcome|PREPARED: run probe recorded, not refused
PROBE|pre-run 2026.03.0 project-e-acute none|outcome|PREPARED: run probe recorded, not refused
PROBE|pre-run 2026.03.0 spectra-e-acute none|outcome|PREPARED: run probe recorded, not refused
PROBE|pre-run 2026.03.0 project-l-stroke none|outcome|REFUSED BEFORE COMET: prepare threw RunBlockedException, 1 problem(s), 0 by the Windows guard
PROBE|pre-run 2026.03.0 project-l-stroke none|guards|windows-params=0 windows-pepxml=1 xml-characters=0
PROBE|pre-run 2026.03.0 project-l-stroke none|guard|The project's runs folder D:\a\\u0142\u00F3d\u017A\project\runs holds '\u0142' (U+0142) and '\u017A' (U+017A), which this Windows system's code page (windows-1252) cannot represent. Windows hands Comet a damaged path ... CometGUI keeps its project in this folder and cannot move it: a search can run ...
PROBE|pre-run 2026.03.0 project-l-stroke none|runs|0 run directories
PROBE|pre-run 2026.03.0 project-l-stroke none|comet-params|0 []
PROBE|pre-run 2026.03.0 project-l-stroke none|comet-outputs|0 []
PROBE|pre-run 2026.03.0 spectra-l-stroke none|outcome|REFUSED BEFORE COMET: prepare threw RunBlockedException, 1 problem(s), 0 by the Windows guard
PROBE|pre-run 2026.03.0 spectra-l-stroke none|guards|windows-params=0 windows-pepxml=1 xml-characters=0
PROBE|pre-run 2026.03.0 spectra-l-stroke none|guard|The folder D:\a\spectres \u0142 of spectrum file 1 holds '\u0142' (U+0142), which this Windows system's code page (windows-1252) cannot represent. ... -- for example C:\CometData -- move the spectrum files there and choose them again.
PROBE|pre-run 2026.03.0 spectra-l-stroke none|runs|0 run directories
PROBE|pre-run 2026.03.0 spectra-l-stroke none|comet-params|0 []
PROBE|pre-run 2026.03.0 spectra-l-stroke none|comet-outputs|0 []
PROBE|pre-run 2026.03.0 name-e-acute none|outcome|REFUSED BEFORE COMET: prepare threw RunBlockedException, 1 problem(s), 0 by the Windows guard
PROBE|pre-run 2026.03.0 name-e-acute none|guards|windows-params=0 windows-pepxml=1 xml-characters=0
PROBE|pre-run 2026.03.0 name-e-acute none|guard|The name of spectrum file 1, prot\u00E9ome.mzML (in D:\a\spectra), holds '\u00E9' (U+00E9), which is not a plain English letter, digit or punctuation mark. ... Rename the file using only plain English letters, digits and ordinary punctuation, and choose it again.
PROBE|pre-run 2026.03.0 name-e-acute none|runs|0 run directories
PROBE|pre-run 2026.03.0 name-e-acute none|comet-params|0 []
PROBE|pre-run 2026.03.0 name-e-acute none|comet-outputs|0 []
PRERUN
    # name TAB the number of [FAIL] lines wanted TAB the sed program that makes it from the green one
    while IFS=$'\t' read -r name want edit; do
        n=$((n + 1))
        sed "${edit}" "${dir}/source.txt" | sed 's/$/\r/' > "${dir}/${name}.txt"
        out="$(grade_5d "${dir}/${name}.txt")"
        fails="$(printf '%s\n' "${out}" | grep -c '^\[FAIL\]' || true)"
        if [ "${fails}" = "${want}" ] && { [ "${want}" != 0 ] || [ "$(printf '%s\n' "${out}" | grep -c '^\[PASS\]')" = 6 ]; }; then
            printf '  ok   %-22s %s [FAIL] line(s)\n' "${name}" "${fails}"
        else
            printf '  BAD  %-22s want %s [FAIL] line(s); got:\n%s\n' "${name}" "${want}" "${out}"
            problems=$((problems + 1))
        fi
    done <<'CASES'
green-10h	0	s/^//
run-15-e-refused	2	s/\(project-e-acute none|outcome|\).*/\1REFUSED BEFORE COMET: prepare threw RunBlockedException, 1 problem(s), 0 by the Windows guard/; s/\(spectra-e-acute none|outcome|\).*/\1REFUSED BEFORE COMET: prepare threw RunBlockedException, 1 problem(s), 0 by the Windows guard/
l-stroke-prepared	1	s/\(project-l-stroke none|outcome|\).*/\1PREPARED: run probe recorded, not refused/
old-runs-message	1	s/which this Windows system's code page (windows-1252) cannot represent. Windows hands Comet a damaged path ... CometGUI keeps its project in this folder and cannot move it/which is not a plain English letter ... and move the project there/
name-prepared	1	s/\(name-e-acute none|outcome|\).*/\1PREPARED: run probe recorded, not refused/
a-run-left	1	s/\(spectra-l-stroke none|runs|\)0 run/\11 run/
not-windows	1	s/os.name=Windows Server 2025/os.name=Linux/
empty	1	d
CASES
    rm -rf -- "${dir}"
    if [ "${problems}" -eq 0 ]; then
        printf 'release-platform-checks.sh --self-test: PASSED -- %s check-5d transcripts graded as expected\n' "${n}"
    else
        printf 'release-platform-checks.sh --self-test: FAILED -- %s of %s check-5d transcript(s) not graded as expected\n' "${problems}" "${n}"
        exit 1
    fi
}

# Check 10's cases, by the names PepXmlRepairRunProbe.java knows.
CASES_10="ascii home-e-acute home-and-spectra-e-acute"

# probe10 LOG CASE KEY -- one value of PepXmlRepairRunProbe's transcript.
probe10() { sed -n "s/^PROBE|run 2026.03.0 $2|$3|//p" "$1" | tr -d '\r' | head -1; }

# same_sha VALUE -- empty when VALUE is "present; sha256 X; files[] ROLE sha256 X" with one X.
same_sha() {
    local on recorded
    case "$1" in present\;\ sha256\ *) ;; *) printf 'not present (%s)' "${1:-no answer}"; return 0 ;; esac
    on="${1#present; sha256 }"; on="${on%%;*}"
    recorded="${1##* sha256 }"
    [ -n "${on}" ] && [ "${on}" = "${recorded}" ] || printf 'on disk %s, files[] %s' "${on:-none}" "${recorded:-none}"
}

# grade_10 LOG EXIT_STATUS -- check 10's [PASS] and [FAIL] lines.
grade_10() {
    local log="$1" status="$2" host jnu c problems value
    host="$(sed -n "s/^PROBE|run 2026.03.0|host|//p" "${log}" | tr -d '\r' | head -1)"
    case "${host}" in
        os.name=Windows*) ;;
        *) fail "10 the probe did not see Windows by the product's own os.name reading (${host:-no answer}), so it graded nothing"; return 0 ;;
    esac
    jnu="${host##*sun.jnu.encoding=}"
    for c in ${CASES_10}; do
        problems=""
        value="$(probe10 "${log}" "${c}" readiness)"
        [ "${value}" = "READY, 0 problem(s)" ] || problems="${problems}; readiness: ${value:-none}"
        value="$(probe10 "${log}" "${c}" outcome)"
        case "${value}" in "COMPLETED: every stage succeeded ("*) ;; *) problems="${problems}; outcome: ${value:-none}" ;; esac
        value="$(probe10 "${log}" "${c}" validated)"
        case "${value}" in spectrum-queries=[1-9]*) ;; *) problems="${problems}; validate-comet-outputs: ${value:-none}" ;; esac
        value="$(same_sha "$(probe10 "${log}" "${c}" copy)")"
        [ -z "${value}" ] || problems="${problems}; the copy: ${value}"
        if [ "${c}" = ascii ]; then
            value="$(probe10 "${log}" "${c}" repair)"
            [ "${value}" = "not needed: already UTF-8 throughout" ] || problems="${problems}; repair: ${value:-none}"
            value="$(probe10 "${log}" "${c}" original)"
            [ "${value}" = "absent; files[] pepxml-original none" ] || problems="${problems}; original: ${value:-none}"
        else
            value="$(probe10 "${log}" "${c}" repair)"
            [ "${value}" = repaired ] || problems="${problems}; repair: ${value:-none}"
            value="$(probe10 "${log}" "${c}" code-page)"
            [ "${value}" = "detail ${jnu}; setting ${jnu}; sun.jnu.encoding ${jnu}" ] || problems="${problems}; code page: ${value:-none}"
            value="$(same_sha "$(probe10 "${log}" "${c}" original)")"
            [ -z "${value}" ] || problems="${problems}; the original: ${value}"
            value="$(probe10 "${log}" "${c}" letter)"
            case "${value}" in *"(C3 A9): yes; original holds the code page's single byte: yes") ;; *) problems="${problems}; letter: ${value:-none}" ;; esac
        fi
        if [ -z "${problems}" ]; then
            if [ "${c}" = ascii ]; then
                pass "10 ${c}: a real search completed through the product's workflow engine; repair not needed, no original written or recorded; $(probe10 "${log}" "${c}" validated)"
            else
                pass "10 ${c}: a real search completed through the product's workflow engine from $(probe10 "${log}" "${c}" project); run-comet REPAIRED Comet's pepXML (code page ${jnu}, read at run time); original and copy present with the digests files[] records; the copy holds the letter as UTF-8; $(probe10 "${log}" "${c}" validated)"
            fi
        else
            fail "10 ${c}:${problems#;}"
        fi
    done
    [ "${status}" = 0 ] || fail "10 the probe exited ${status} (a case could not be run; above)"
}

# --self-test, part 4: check 10's grade.  The green transcript is the shape the probe prints for
# a completed repair; each other one is a way the repair can fail to be shown.
grade_10_self_test() {
    local dir name want edit status out fails problems=0 n=0 h1 h2
    dir="$(mktemp -d)"
    h1="1111111111111111111111111111111111111111111111111111111111111111"
    h2="2222222222222222222222222222222222222222222222222222222222222222"
    {
        printf 'PROBE|run 2026.03.0|host|os.name=Windows Server 2025 sun.jnu.encoding=Cp1252\n'
        for c in ${CASES_10}; do
            printf 'PROBE|run 2026.03.0 %s|project|D:\\a\\%s\\home\\AppData\\Roaming\\CometGUI\\projects\\default\\runs\n' "${c}" "${c}"
            printf 'PROBE|run 2026.03.0 %s|readiness|READY, 0 problem(s)\n' "${c}"
            printf 'PROBE|run 2026.03.0 %s|outcome|COMPLETED: every stage succeeded (6 of 6)\n' "${c}"
            if [ "${c}" = ascii ]; then
                printf 'PROBE|run 2026.03.0 %s|repair|not needed: already UTF-8 throughout\n' "${c}"
                printf 'PROBE|run 2026.03.0 %s|code-page|detail null; setting Cp1252; sun.jnu.encoding Cp1252\n' "${c}"
                printf 'PROBE|run 2026.03.0 %s|original|absent; files[] pepxml-original none\n' "${c}"
            else
                printf 'PROBE|run 2026.03.0 %s|repair|repaired\n' "${c}"
                printf 'PROBE|run 2026.03.0 %s|code-page|detail Cp1252; setting Cp1252; sun.jnu.encoding Cp1252\n' "${c}"
                printf 'PROBE|run 2026.03.0 %s|original|present; sha256 %s; files[] pepxml-original sha256 %s\n' "${c}" "${h2}" "${h2}"
                printf 'PROBE|run 2026.03.0 %s|letter|copy holds "\\u00E9" as UTF-8 (C3 A9): yes; original holds the code page'"'"'s single byte: yes\n' "${c}"
            fi
            printf 'PROBE|run 2026.03.0 %s|copy|present; sha256 %s; files[] pepxml sha256 %s\n' "${c}" "${h1}" "${h1}"
            printf 'PROBE|run 2026.03.0 %s|validated|spectrum-queries=728\n' "${c}"
        done
    } > "${dir}/source.txt"
    # name TAB exit TAB the number of [FAIL] lines wanted TAB the sed program
    while IFS=$'\t' read -r name status want edit; do
        n=$((n + 1))
        sed "${edit}" "${dir}/source.txt" | sed 's/$/\r/' > "${dir}/${name}.txt"
        out="$(grade_10 "${dir}/${name}.txt" "${status}")"
        fails="$(printf '%s\n' "${out}" | grep -c '^\[FAIL\]' || true)"
        if [ "${fails}" = "${want}" ] && { [ "${want}" != 0 ] || [ "$(printf '%s\n' "${out}" | grep -c '^\[PASS\]')" = 3 ]; }; then
            printf '  ok   %-26s %s [FAIL] line(s)\n' "${name}" "${fails}"
        else
            printf '  BAD  %-26s want %s [FAIL] line(s); got:\n%s\n' "${name}" "${want}" "${out}"
            problems=$((problems + 1))
        fi
    done <<'CASES'
green	0	0	s/^//
unrepaired-stops	0	1	/home-e-acute|/{s/|outcome|.*/|outcome|STOPPED: FAILED; 4 of 6 stages succeeded; {VALIDATE_COMET_OUTPUTS=the pepXML file x is not well-formed XML}/;s/|repair|.*/|repair|null/;s/|validated|.*/|validated|spectrum-queries=null/;}
refused-at-readiness	0	1	/home-and-spectra-e-acute|/{s/|readiness|.*/|readiness|BLOCKED, 1 problem(s)/;s/|outcome|.*/|outcome|REFUSED BEFORE COMET: 1 problem(s)/;}
not-needed-on-windows	0	1	/home-e-acute|/{s/|repair|.*/|repair|not needed: already UTF-8 throughout/;}
no-original	0	1	/home-e-acute|/{s/|original|.*/|original|absent; files[] pepxml-original none/;}
original-unrecorded	0	1	/home-e-acute|/{s/files\[\] pepxml-original sha256 2*/files[] pepxml-original sha256 null/;}
copy-digest-differs	0	1	/home-and-spectra-e-acute|/{s/files\[\] pepxml sha256 1*/files[] pepxml sha256 3333/;}
hard-coded-code-page	0	2	s/|code-page|detail Cp1252/|code-page|detail windows-1252/
letter-not-utf8	0	1	/home-e-acute|/{s/(C3 A9): yes/(C3 A9): no/;}
control-repaired	0	1	/ascii|/{s/|original|.*/|original|present; sha256 9; files[] pepxml-original sha256 9/;}
not-windows	0	1	s/os.name=Windows Server 2025/os.name=Linux/
exit-1	1	1	s/^//
empty	0	1	d
CASES
    rm -rf -- "${dir}"
    if [ "${problems}" -eq 0 ]; then
        printf 'release-platform-checks.sh --self-test: PASSED -- %s check-10 transcripts graded as expected\n' "${n}"
    else
        printf 'release-platform-checks.sh --self-test: FAILED -- %s of %s check-10 transcript(s) not graded as expected\n' "${problems}" "${n}"
        exit 1
    fi
}

# Check 11's case, by the name PepXmlRepairRunProbe.java knows.
CASE_11="rerun-home-e-acute"

# probe11 LOG KEY -- one value of check 11's transcript.
probe11() { sed -n "s/^PROBE|run 2026.03.0 ${CASE_11}|$2|//p" "$1" | tr -d '\r' | head -1; }

# grade_11 LOG EXIT_STATUS -- check 11's [PASS] or [FAIL] line, and a [FAIL] for a non-zero exit.
grade_11() {
    local log="$1" status="$2" host problems="" value f
    host="$(sed -n "s/^PROBE|run 2026.03.0|host|//p" "${log}" | tr -d '\r' | head -1)"
    case "${host}" in
        os.name=Windows*) ;;
        *) fail "11 the probe did not see Windows by the product's own os.name reading (${host:-no answer}), so it graded nothing"; return 0 ;;
    esac
    value="$(probe11 "${log}" readiness)"
    [ "${value}" = "READY, 0 problem(s)" ] || problems="${problems}; readiness: ${value:-none}"
    value="$(probe11 "${log}" first)"
    case "${value}" in "COMPLETED: every stage succeeded ("*) ;; *) problems="${problems}; the first attempt: ${value:-none}" ;; esac
    value="$(probe11 "${log}" first-repair)"
    [ "${value}" = repaired ] || problems="${problems}; the first attempt's repair: ${value:-none} (nothing was made read-only)"
    for f in original copy; do
        value="$(probe11 "${log}" "before ${f}")"
        case "${value}" in "DOS read-only yes; POSIX view absent; modified "?*) ;; *) problems="${problems}; the ${f} before the re-run: ${value:-none}" ;; esac
    done
    value="$(probe11 "${log}" bare-delete)"
    case "${value}" in "REFUSED: java.nio.file.AccessDeniedException (the file: DOS read-only yes; POSIX view absent)") ;; *) problems="${problems}; the control's bare delete of a read-only file: ${value:-none} (this check could not see the fix missing)" ;; esac
    value="$(probe11 "${log}" reuse)"
    case "${value} " in "REFUSED; run again:"*" run-comet "*) ;; *) problems="${problems}; the reuse check: ${value:-none}" ;; esac
    value="$(probe11 "${log}" rerun)"
    case "${value}" in "SUCCEEDED; "[1-9]*" succeeded, "*" reused, 0 otherwise of "*"; failures {}") ;; *) problems="${problems}; the re-run: ${value:-none}" ;; esac
    value="$(probe11 "${log}" rerun-step)"
    [ "${value}" = "attempt 2, succeeded" ] || problems="${problems}; run-comet's last stage.finished: ${value:-none}"
    value="$(probe11 "${log}" rerun-repair)"
    [ "${value}" = repaired ] || problems="${problems}; the re-run's repair: ${value:-none}"
    for f in original copy; do
        value="$(probe11 "${log}" "after ${f}")"
        case "${value}" in "DOS read-only yes; POSIX view absent; modified "?*"; replaced yes (was "?*")") ;; *) problems="${problems}; the ${f} after the re-run: ${value:-none}" ;; esac
    done
    if [ -z "${problems}" ]; then
        pass "11 ${CASE_11}: run-comet's original and copy carried the DOS read-only attribute the product set (no POSIX view); a bare delete of such a file was refused (AccessDeniedException); the application's retry ran run-comet again (attempt 2), which cleared the flag, replaced both files and repaired again; the attempt succeeded and left both read-only"
    else
        fail "11 ${CASE_11}:${problems#;}"
    fi
    [ "${status}" = 0 ] || fail "11 the probe exited ${status} (the case could not be run; above)"
}

# --self-test, part 5: check 11's grade.  The green transcript is the shape the probe prints when the
# re-run replaced the read-only files; each other one is a way it can fail to show that -- among
# them the transcript of the fix removed (deleteEarlierAttempt not clearing the flag): Windows'
# delete refuses the first attempt's read-only file, run-comet fails, nothing is replaced.
grade_11_self_test() {
    local dir name want edit status out fails problems=0 n=0 l
    dir="$(mktemp -d)"
    l="PROBE|run 2026.03.0 ${CASE_11}"
    {
        printf 'PROBE|run 2026.03.0|host|os.name=Windows Server 2025 sun.jnu.encoding=Cp1252\n'
        printf '%s|project|D:\\a\\x\\prot\\u00E9omique run\\home\\AppData\\Roaming\\CometGUI\\projects\\default\\runs\n' "${l}"
        printf '%s|readiness|READY, 0 problem(s)\n' "${l}"
        printf '%s|first|COMPLETED: every stage succeeded (8 of 8)\n' "${l}"
        printf '%s|first-repair|repaired\n' "${l}"
        printf '%s|before original|DOS read-only yes; POSIX view absent; modified 2026-12-06T10:00:01.1234567Z\n' "${l}"
        printf '%s|before copy|DOS read-only yes; POSIX view absent; modified 2026-12-06T10:00:01.2345678Z\n' "${l}"
        printf '%s|bare-delete|REFUSED: java.nio.file.AccessDeniedException (the file: DOS read-only yes; POSIX view absent)\n' "${l}"
        printf '%s|changed|D:\\a\\x\\k562_3.pin: one byte appended, so a recorded result no longer matches\n' "${l}"
        printf '%s|reuse|REFUSED; run again: run-comet validate-comet-outputs merge-pin finalise-provenance\n' "${l}"
        printf '%s|rerun|SUCCEEDED; 7 succeeded, 1 reused, 0 otherwise of 8; failures {}\n' "${l}"
        printf '%s|rerun-states|validate-configuration=SUCCEEDED resolve-comet=SUCCEEDED serialise-comet-params=SKIPPED hash-inputs=SUCCEEDED run-comet=SUCCEEDED validate-comet-outputs=SUCCEEDED merge-pin=SUCCEEDED finalise-provenance=SUCCEEDED\n' "${l}"
        printf '%s|rerun-step|attempt 2, succeeded\n' "${l}"
        printf '%s|rerun-repair|repaired\n' "${l}"
        printf '%s|after original|DOS read-only yes; POSIX view absent; modified 2026-12-06T10:00:05.1234567Z; replaced yes (was 2026-12-06T10:00:01.1234567Z)\n' "${l}"
        printf '%s|after copy|DOS read-only yes; POSIX view absent; modified 2026-12-06T10:00:05.2345678Z; replaced yes (was 2026-12-06T10:00:01.2345678Z)\n' "${l}"
    } > "${dir}/source.txt"
    # name TAB exit TAB the number of [FAIL] lines wanted TAB the sed program
    while IFS=$'\t' read -r name status want edit; do
        n=$((n + 1))
        sed "${edit}" "${dir}/source.txt" | sed 's/$/\r/' > "${dir}/${name}.txt"
        out="$(grade_11 "${dir}/${name}.txt" "${status}")"
        fails="$(printf '%s\n' "${out}" | grep -c '^\[FAIL\]' || true)"
        if [ "${fails}" = "${want}" ] && { [ "${want}" != 0 ] || [ "$(printf '%s\n' "${out}" | grep -c '^\[PASS\] 11 ')" = 1 ]; }; then
            printf '  ok   %-26s %s [FAIL] line(s)\n' "${name}" "${fails}"
        else
            printf '  BAD  %-26s want %s [FAIL] line(s); got:\n%s\n' "${name}" "${want}" "${out}"
            problems=$((problems + 1))
        fi
    done <<'CASES'
green	0	0	s/^//
fix-removed	0	1	s/|rerun|.*/|rerun|FAILED; 3 succeeded, 1 reused, 4 otherwise of 8; failures {RUN_COMET=D:\\a\\x\\k562_3.pep.xml}/;s/|rerun-step|.*/|rerun-step|attempt 2, failed/;s/|rerun-repair|.*/|rerun-repair|null/;s/modified 2026-12-06T10:00:05\.\([0-9]*\)Z; replaced yes/modified 2026-12-06T10:00:01.\1Z; replaced no/
not-read-only-before	0	1	s/|before copy|DOS read-only yes/|before copy|DOS read-only no/
posix-branch	0	1	s/|before original|DOS read-only yes; POSIX view absent/|before original|DOS read-only no; POSIX view present/
not-repaired-first	0	1	s/|first-repair|.*/|first-repair|not needed: already UTF-8 throughout/
bare-delete-allowed	0	1	s/|bare-delete|.*/|bare-delete|DELETED (the file: DOS read-only yes; POSIX view absent)/
reuse-accepted	0	1	s/|reuse|.*/|reuse|ACCEPTED; run again: none/;s/|rerun-step|.*/|rerun-step|attempt 1, succeeded/
run-comet-not-offered	0	1	s/|reuse|.*/|reuse|REFUSED; run again: merge-pin finalise-provenance/
run-comet-not-run-again	0	1	s/|rerun-step|.*/|rerun-step|attempt 1, succeeded/
not-repaired-again	0	1	s/|rerun-repair|.*/|rerun-repair|not needed: already UTF-8 throughout/
rerun-step-failed	0	1	s/|rerun|.*/|rerun|SUCCEEDED; 6 succeeded, 1 reused, 1 otherwise of 8; failures {}/
rerun-failure-recorded	0	1	s/|rerun|.*/|rerun|SUCCEEDED; 7 succeeded, 1 reused, 0 otherwise of 8; failures {MERGE_PIN=x}/
not-replaced	0	1	/|after original|/s/replaced yes/replaced no/
not-read-only-after	0	1	s/|after copy|DOS read-only yes/|after copy|DOS read-only no/
after-line-missing	0	1	/|after copy|/d
not-windows	0	1	s/os.name=Windows Server 2025/os.name=Linux/
exit-1	1	1	s/^//
empty	0	1	d
CASES
    rm -rf -- "${dir}"
    if [ "${problems}" -eq 0 ]; then
        printf 'release-platform-checks.sh --self-test: PASSED -- %s check-11 transcripts graded as expected\n' "${n}"
    else
        printf 'release-platform-checks.sh --self-test: FAILED -- %s of %s check-11 transcript(s) not graded as expected\n' "${problems}" "${n}"
        exit 1
    fi
}

case "${1:-}" in
    "") ;;
    --help|-h) usage; exit 0 ;;
    --self-test) lwd_self_test; prerun_self_test; grade_5d_self_test; grade_10_self_test; grade_11_self_test; exit 0 ;;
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

        printf -- '-- 5d. the product'"'"'s pre-run check prepares a project and spectra under "é", refuses "ł" and an accented spectrum name\n'
        exe="$(sed -n "s/^PROBE|comet 2026.03.0|file|//p" "${tools_log}" | tr -d '\r' | head -1)"
        if [ -z "${exe}" ]; then
            fail "5d no fetched Comet 2026.03.0 (5a)"
        else
            log="${WORK}/prerun-10h.txt"
            "${JAVA}" -cp "${CLASSPATH_5C}" "$(native "${SCRIPT_DIR}/platform-checks/PreRunGuardProbe.java")" \
                "${exe}" 2026.03.0 "$(native "${WORK}/prerun-10h")" "$(native "${SPECTRUM}")" "$(native "${FASTA}")" \
                ${CASES_5D} > "${log}" 2>&1 || :
            sed 's/^/  /' "${log}"
            grade_5d "${log}"
        fi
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
        grade_lwd "${lwd_log}" "${lwd_status}"
    fi

    printf '\n== 7. Windows: DIAGNOSTIC, graded nothing -- Percolator 3.07.1'"'"'s XML output as the product'"'"'s probe judges it (PHASE-16 unit 10e)\n'
    xml_log="${WORK}/percolator-xml.txt"
    perc="$(sed -n 's/^PROBE|percolator 3.07.1|file|//p' "${tools_log}" | tr -d '\r' | head -1)"
    if [ -z "${perc}" ]; then
        printf 'DIAGNOSTIC: 7 no fetched Percolator 3.07.1 (5a), so nothing was run\n'
    elif [ "${jars_status}" -ne 0 ] || ! grep -q 'BUILD SUCCESS' "${WORK}/probe-maven.log"; then
        printf 'DIAGNOSTIC: 7 Maven could not build the cometgui-tools jar the helper runs on, so nothing was run\n'
    else
        T7="$(date +%s)"
        xml_status=0
        "${JAVA}" -cp "${CLASSPATH_5B}" "$(native "${SCRIPT_DIR}/platform-checks/PercolatorXmlProbe.java")" \
            "${perc}" 3.07.1 "$(native "${WORK}/percolator-xml")" > "${xml_log}" 2>&1 || xml_status=$?
        sed 's/^/  DIAGNOSTIC /' "${xml_log}"
        verdicts=""
        for c in ascii exe-e-acute workspace-e-acute; do
            verdicts="${verdicts}; ${c}: $(sed -n "s/^PROBE|percolator-xml 3.07.1 ${c}|verdict|//p" "${xml_log}" | tr -d '\r' | head -1)"
        done
        printf 'DIAGNOSTIC: 7 Percolator 3.07.1 through the product'"'"'s probe%s (helper exit %s, %s s; graded nothing)\n' \
            "${verdicts}" "${xml_status}" "$(( $(date +%s) - T7 ))"
        repairs=""
        for c in ascii exe-e-acute workspace-e-acute; do
            for r in 2 3; do
                v="$(sed -n "s/^PROBE|percolator-xml 3.07.1 ${c}|run ${r}|repair|//p" "${xml_log}" | tr -d '\r' | head -1)"
                case "${v}" in
                    *"REPAIRED:"*) v="REPAIRED" ;; *"NOT NEEDED:"*) v="NOT NEEDED" ;; *"REFUSED:"*) v="REFUSED" ;; *) v="no verdict" ;;
                esac
                repairs="${repairs}; ${c} run ${r}: ${v}"
            done
        done
        printf 'DIAGNOSTIC: 7 the repair rule on each document%s (code page %s; graded nothing)\n' \
            "${repairs}" "$(sed -n 's/^PROBE|percolator-xml 3.07.1|java|sun.jnu.encoding=\([^ ]*\).*/\1/p' "${xml_log}" | tr -d '\r' | head -1)"
    fi

    printf '\n== 8. Windows: DIAGNOSTIC, graded nothing -- does Comet'"'"'s pepXML carry code-page bytes from an accented run folder (PHASE-16 unit 10e, condition 8)\n'
    pep_log="${WORK}/pepxml-run-folder.txt"
    pcomet="$(sed -n 's/^PROBE|comet 2026.03.0|file|//p' "${tools_log}" | tr -d '\r' | head -1)"
    if [ -z "${pcomet}" ]; then
        printf 'DIAGNOSTIC: 8 no fetched Comet 2026.03.0 (5a), so nothing was run\n'
    elif [ "${jars_status}" -ne 0 ] || ! grep -q 'BUILD SUCCESS' "${WORK}/probe-maven.log" || [ ! -s "${SPECTRUM}" ]; then
        printf 'DIAGNOSTIC: 8 the product jars or the fixture spectrum are missing (5b), so nothing was run\n'
    else
        T8="$(date +%s)"
        pep_status=0
        "${JAVA}" -cp "${CLASSPATH_5B}" "$(native "${SCRIPT_DIR}/platform-checks/PepXmlRunFolderProbe.java")" \
            "${pcomet}" 2026.03.0 "$(native "${WORK}/pepxml-run-folder")" "$(native "${SPECTRUM}")" "$(native "${FASTA}")" \
            > "${pep_log}" 2>&1 || pep_status=$?
        sed 's/^/  DIAGNOSTIC /' "${pep_log}"
        summary=""
        for c in ascii run-folder-e-acute tierb-shape; do
            l="pepxml-run-folder 2026.03.0 ${c}"
            summary="${summary}; ${c}: $(sed -n "s/^PROBE|${l}|non-ascii|//p" "${pep_log}" | tr -d '\r' | head -1 | cut -c1-60), $(sed -n "s/^PROBE|${l}|utf8|//p" "${pep_log}" | tr -d '\r' | head -1 | cut -c1-40), product reader $(sed -n "s/^PROBE|${l}|product-reader|\([A-Z]*\).*/\1/p" "${pep_log}" | tr -d '\r' | head -1)"
        done
        printf 'DIAGNOSTIC: 8 Comet 2026.03.0 pepXML by run folder%s (helper exit %s, %s s; graded nothing)\n' \
            "${summary}" "${pep_status}" "$(( $(date +%s) - T8 ))"
    fi
fi

printf '\n== 9. Every platform: a FASTA folder holding "&" is refused before Comet starts (PHASE-16 unit 10f)\n'
T9="$(date +%s)"
X9="${WORK}/xml-characters"
mkdir -p -- "${X9}/bin"
printf '#!/bin/sh\nexit 0\n' > "${X9}/bin/comet"
chmod +x "${X9}/bin/comet"
printf 'a stand-in spectrum file: the probe never starts Comet\n' > "${X9}/k562_3.mzML"
jars9_status=0
if [ ! -s "${WORK}/probe-maven.log" ]; then
    (cd -- "${ROOT}" && mvn -B -Dmaven.repo.local="$(native "${ROOT}/_build/m2repo")" \
        -Dspotless.check.skip=true -Dcheckstyle.skip=true -Dspotbugs.skip=true -Djacoco.skip=true \
        -pl cometgui-workflow -am -DskipTests \
        package dependency:copy-dependencies -DincludeScope=runtime) > "${WORK}/probe-maven.log" 2>&1 || jars9_status=$?
fi
CLASSPATH_9=""
SEP9=':'
[ "${PLATFORM}" = windows ] && SEP9=';'
for jar in "${ROOT}"/cometgui-workflow/target/cometgui-workflow-*.jar "${ROOT}"/cometgui-workflow/target/dependency/*.jar; do
    [ -f "${jar}" ] || continue
    case "${jar}" in *-sources.jar|*-javadoc.jar|*-tests.jar) continue ;; esac
    CLASSPATH_9="${CLASSPATH_9}${CLASSPATH_9:+${SEP9}}$(native "${jar}")"
done
if [ "${jars9_status}" -ne 0 ] || ! grep -q 'BUILD SUCCESS' "${WORK}/probe-maven.log"; then
    tail -30 "${WORK}/probe-maven.log"
    fail "9 Maven could not build the product jars the probe runs on (exit ${jars9_status}; ${WORK#"${ROOT}/"}/probe-maven.log)"
else
    log="${WORK}/prerun-xml-characters.txt"
    "${JAVA}" -cp "${CLASSPATH_9}" "$(native "${SCRIPT_DIR}/platform-checks/PreRunGuardProbe.java")" \
        "$(native "${X9}/bin/comet")" 2026.03.0 "$(native "${X9}/run")" "$(native "${X9}/k562_3.mzML")" \
        "$(native "${ROOT}/fixtures/human-k562-subset/uniprot-human-2026_02-k562-subset.fasta")" \
        ascii:none fasta-amp:none > "${log}" 2>&1 || :
    sed 's/^/  /' "${log}"
    control="$(sed -n "s/^PROBE|pre-run 2026.03.0 ascii none|outcome|//p" "${log}" | tr -d '\r')"
    case "${control}" in
        PREPARED*) pass "9 the ASCII control: not refused -- ${control}" ;;
        *) fail "9 the ASCII control: ${control:-no answer} -- a plain path must not be refused, or the probe cannot be read" ;;
    esac
    problems="$(refused_problems "${log}" "pre-run 2026.03.0 fasta-amp none" \
        "windows-params=0 windows-pepxml=0 xml-characters=1" "database_name" "'&' (U+0026)" "without the escaping XML needs")"
    if [ -z "${problems}" ]; then
        pass "9 fasta-amp on ${PLATFORM}: refused before Comet started by the XML character guard alone, naming U+0026; runs: 0, comet.params: 0, Comet outputs: 0"
    else
        fail "9 fasta-amp on ${PLATFORM}: ${problems} -- the refusal must come from the pre-run check's XML character guard alone, name U+0026, and leave nothing that could start Comet"
    fi
fi
printf '  check 9 took %s s\n' "$(( $(date +%s) - T9 ))"

printf '\n== 10. Windows: a real search completes from an accented home and spectra folder, Comet'"'"'s pepXML repaired (PHASE-16 unit 10h)\n'
if [ "${PLATFORM}" != windows ]; then
    printf '  not run on %s: there is no Windows Comet to run here and the repair is active only on Windows (the workflow module'"'"'s CometPepXmlRepairStageTest shows it never acts elsewhere)\n' "${PLATFORM}"
else
    pcomet="$(sed -n 's/^PROBE|comet 2026.03.0|file|//p' "${tools_log}" | tr -d '\r' | head -1)"
    if [ -z "${pcomet}" ]; then
        fail "10 no fetched Comet 2026.03.0 (5a)"
    elif [ "${jars_status}" -ne 0 ] || ! grep -q 'BUILD SUCCESS' "${WORK}/probe-maven.log" || [ ! -s "${SPECTRUM}" ]; then
        fail "10 the product jars or the fixture spectrum are missing (5b), so no search was run"
    else
        T10="$(date +%s)"
        log="${WORK}/repair-run.txt"
        run_status=0
        "${JAVA}" -cp "${CLASSPATH_5C}" "$(native "${SCRIPT_DIR}/platform-checks/PepXmlRepairRunProbe.java")" \
            "${pcomet}" 2026.03.0 "$(native "${WORK}/repair-run")" "$(native "${SPECTRUM}")" "$(native "${FASTA}")" \
            ${CASES_10} > "${log}" 2>&1 || run_status=$?
        sed 's/^/  /' "${log}"
        grade_10 "${log}" "${run_status}"
        printf '  check 10 took %s s\n' "$(( $(date +%s) - T10 ))"
    fi
fi

printf '\n== 11. Windows: a step run again over its own read-only outputs -- the DOS read-only attribute cleared before the delete (PHASE-16 unit 16m)\n'
if [ "${PLATFORM}" != windows ]; then
    printf '  not run on %s: here the product'"'"'s read-only flag is POSIX permissions, which never stop a delete, and the DOS read-only attribute this check exists for is Windows'"'"' (the workflow module'"'"'s CometPepXmlRepairStageTest runs check 11'"'"'s sequence under a stand-in for Windows'"'"' delete)\n' "${PLATFORM}"
else
    pcomet="$(sed -n 's/^PROBE|comet 2026.03.0|file|//p' "${tools_log}" | tr -d '\r' | head -1)"
    if [ -z "${pcomet}" ]; then
        fail "11 no fetched Comet 2026.03.0 (5a)"
    elif [ "${jars_status}" -ne 0 ] || ! grep -q 'BUILD SUCCESS' "${WORK}/probe-maven.log" || [ ! -s "${SPECTRUM}" ]; then
        fail "11 the product jars or the fixture spectrum are missing (5b), so no search was run"
    else
        T11="$(date +%s)"
        log="${WORK}/read-only-rerun.txt"
        run_status=0
        "${JAVA}" -cp "${CLASSPATH_5C}" "$(native "${SCRIPT_DIR}/platform-checks/PepXmlRepairRunProbe.java")" \
            "${pcomet}" 2026.03.0 "$(native "${WORK}/read-only-rerun")" "$(native "${SPECTRUM}")" "$(native "${FASTA}")" \
            "${CASE_11}" > "${log}" 2>&1 || run_status=$?
        sed 's/^/  /' "${log}"
        grade_11 "${log}" "${run_status}"
        printf '  check 11 took %s s\n' "$(( $(date +%s) - T11 ))"
    fi
fi

printf '\n'
if [ "${FAILED}" -eq 0 ]; then
    printf 'release-platform-checks.sh: PASSED on %s\n' "${PLATFORM}"
else
    printf 'release-platform-checks.sh: FAILED -- %s check(s) on %s (above)\n' "${FAILED}" "${PLATFORM}"
    exit 1
fi
