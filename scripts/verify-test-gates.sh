#!/usr/bin/env bash
#
# CometGUI -- prove the coverage, architecture and mutation gates can fail.
#
#   bash scripts/verify-test-gates.sh
#
# A gate that has never been seen to fail has not been shown to work
# (CONTRIBUTING.rst, "Gate conventions").  This script injects, one at a time,
# the defect each gate exists to catch, requires the narrowest command that
# should catch it to exit non-zero WITH THE EXPECTED DIAGNOSTIC, and then
# requires the same command to pass once the defect is removed.
#
# It is the sibling of scripts/verify-quality-gates.sh, which does the same job
# for unit 2's Spotless, Checkstyle and SpotBugs gates, and it deliberately
# follows that script's shape rather than inventing a second one.
#
# WHAT IT COVERS (phase 01 unit 3, gate items 3 and 4):
#
#   1  ArchUnit rejects a JavaFX import in cometgui-domain            gate item 3
#   2  ArchUnit rejects `new ProcessBuilder` outside the process
#      service (R-PROC-02)                                            gate item 3
#   3  The ArchUnit import census rejects a truncated class import,
#      which is the failure that would make every rule above pass
#      vacuously
#   4  The JaCoCo core gate rejects an untested class in a gated
#      package (90% line / 85% branch)                                gate item 4
#   5  The JaCoCo view-model gate rejects an untested view-model in
#      org.cometgui.ui.viewmodel (80% line)                           gate item 4
#   6  PIT rejects a test that runs the code and checks nothing about
#      it -- the weakness line coverage cannot see                    R-TEST-02
#   F  The sandbox without its copy of fixtures/: one real-binary test
#      class each in cometgui-params-comet and cometgui-tools, which read
#      the committed fixture FASTA from the sandbox's own root, red naming
#      the missing file with nothing skipped, and green with the copy put
#      back with every selected test run (Phase 16 unit 7a)
#   C  The census's picture: the whole sandbox built once from its
#      pristine sources, and scripts/build.sh's evidence census
#      accepting it -- the clean counterpart of controls 7 and 8 -- and
#      refusing to run over the working tree
#   7  scripts/build.sh's evidence census rejects a module whose coverage
#      was never measured -- the vacuous pass JaCoCo offers for free,
#      where the rule is never evaluated and `mvn verify` still exits 0
#      -- and, with the defect present and the module not rebuilt,
#      reports its old evidence STALE rather than reading it
#   8  ... and a class that quietly left the coverage sample; and, with
#      that defect present, a module that was never built, or whose
#      evidence predates its sources, is reported beside it, not
#      silently accepted
#   9  The core coverage gate holds cometgui-results and cometgui-workflow
#      at 90% line / 85% branch (D-017): each module put at about 0.875 of
#      its lines -- a ratio its old configuration accepted -- is red,
#      naming the module, the counter and the ratio; green with its switch
#      as it was before D-017; OFF in the evidence census with the switch
#      removed from its POM; and green once the class is gone   AC-TST-02
#   M  scripts/build.sh's mutation grading, as the owner decided it on
#      2026-11-05, over real PIT runs of cometgui-domain graded through
#      --gates-pit-root: a package below 80% inside a module above it is
#      red (D-015) while PIT's own module threshold passes; a package
#      whose only non-KILLED mutant is a real TIMED_OUT passes, and the
#      mutant is named (D-014); a targetClasses entry and a package with
#      code that yield no mutation are each red; a report older than the
#      POM is STALE; the clean module passes; the working tree is refused
#   S  The harness itself: a control whose defect was NOT injected is
#      reported as a harness failure, not as a pass
#
# ORDER.  0, F, 1, 2, 3, 4, 6, C, 9, 7, 8, then 5 and M, then S.  Control 5 runs
# after C because C's whole-sandbox build is what gives it a cometgui-ui
# jacoco.xml of this run's own to size from (Phase 15); control 9 straight
# after C for the same reason, and because it grades C's own jacoco.exec of
# the two modules (Phase 16 unit 6).
#
# WHERE IT WORKS.  Never in the working tree.  It builds a copy of the modules,
# POMs and rule sets under _build/test-gate-sandbox/ and damages that, so a
# half-injured file can never be committed by accident.  tools/ is symlinked in
# rather than copied, because the headless JavaFX tests need the project-local
# font stack and it is 30 MB.
#
# WHAT IT SWITCHES OFF, AND WHY THAT IS NOT A WEAKENING.  Every sandbox Maven
# run passes -Dspotless.check.skip -Dcheckstyle.skip -Dspotbugs.skip.  Those are
# unit 2's gates, they have their own harness, and two of the injected defects
# here (a class with no licence header, a deliberately misformatted one) would
# be rejected by them first -- the control would then "fail" for the wrong
# reason and prove nothing about coverage or architecture.  SpotBugs alone also
# costs about 45 s per module.  Nothing that this script is testing is skipped.
#
# EVERY NUMBER HERE IS DERIVED FROM THE TREE, NOT WRITTEN DOWN.  A control is
# only as strong as the defect it injects, and how big a defect has to be to
# move a ratio depends on how big the module is.  This script was first written
# against a cometgui-domain of ~35 covered lines and 22 mutations, and its
# injections were sized by hand for that: a class with a handful of uncovered
# lines, one weakened test class.  Phase 02 took the same module to 301 covered
# lines and 152 mutations and both injections stopped biting -- the module
# stayed near 0.97 line coverage and 89% mutation score WITH THE DEFECT PRESENT,
# so the gates correctly said nothing and this harness reported the GATES as
# broken when what had gone stale were its own INJECTIONS.  A control that has
# silently stopped injecting anything is worse than no control at all, so:
#
#   * injection sizes are computed each run from the module's own JaCoCo and PIT
#     reports (see "sizing from the module" below), never from a constant;
#   * expected diagnostics that carry a number -- a coverage ratio, a mutation
#     score, a class count -- are matched by SHAPE with assert_log_matches, so
#     that the assertion says what must be true rather than what happened to be
#     true on one day in August;
#   * a size that cannot be computed is a fatal harness error, never a guess.

set -Eeuo pipefail

# --------------------------------------------------------------- constants --
readonly SCRIPT_NAME="$(basename -- "${BASH_SOURCE[0]}")"
ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
readonly ROOT
readonly SANDBOX="${ROOT}/_build/test-gate-sandbox"
readonly M2REPO="${ROOT}/_build/m2repo"
readonly LOGS="${ROOT}/_build/test-gate-logs"
# Control 0's copy of the pristine sandbox's cometgui-domain PIT report; see
# pit_report_of.
readonly BASELINE_PIT_REPORT="${LOGS}/00-baseline-mutations.xml"

readonly DOMAIN_PKG="cometgui-domain/src/main/java/org/cometgui/domain/build"
readonly TOOLS_PKG="cometgui-tools/src/main/java/org/cometgui/tools/comet"
readonly VIEWMODEL_PKG="cometgui-ui/src/main/java/org/cometgui/ui/viewmodel"
# Control S's specimen for the "the file was not actually modified" guard, and
# nothing else: no control damages this file any more.  Control 6 used to
# weaken it, and stopped when weakening one small test class stopped moving the
# module's mutation score (see that control).
readonly DOMAIN_TEST="cometgui-domain/src/test/java/org/cometgui/domain/build/BuildIdentityTest.java"

# Control 5 APPENDS its uncovered view-model to a file the gated package already
# has, instead of adding a new one.  It would rather add one, and may not:
# org.cometgui.ui.viewmodel.ViewModelIndependenceTest asserts the exact list of
# source files in that package, so a new file makes THAT test -- a real gate,
# and not the one under test here -- fail first, before JaCoCo evaluates
# anything, and the control then proves nothing about coverage.  A second,
# package-private class appended to a file that test already knows about leaves
# the list and the existing class untouched and still puts an entirely
# uncovered class into the gated package, which is the defect this control
# exists to inject.  Do not "fix" this by excluding or weakening that test.
readonly VIEWMODEL_HOST="${VIEWMODEL_PKG}/NonNullProperty.java"

# Control 6's pair: a class whose every statement a test executes, and the test
# that executes it without checking anything it computed.
readonly MUTATION_CONTROL="${DOMAIN_PKG}/UnassertedControl.java"
readonly MUTATION_CONTROL_TEST="cometgui-domain/src/test/java/org/cometgui/domain/build/UnassertedControlTest.java"

# Control M's injections: each a NEW Java package under the org.cometgui.domain.*
# target, because D-015 grades packages.  The first scores 0% inside a module
# that stays above 80%; the second holds a mutant that never finishes.
readonly WEAK_PACKAGE_CONTROL="cometgui-domain/src/main/java/org/cometgui/domain/weakpackagecontrol/WeakPackageControl.java"
readonly WEAK_PACKAGE_CONTROL_TEST="cometgui-domain/src/test/java/org/cometgui/domain/weakpackagecontrol/WeakPackageControlTest.java"
readonly TIMED_OUT_CONTROL="cometgui-domain/src/main/java/org/cometgui/domain/timedoutcontrol/StepCounter.java"
readonly TIMED_OUT_CONTROL_TEST="cometgui-domain/src/test/java/org/cometgui/domain/timedoutcontrol/StepCounterTest.java"

# Control F's selection: one real-binary test class from each module whose
# tests read the committed fixture FASTA through their own FixtureFasta helper
# (cometgui-params-comet's and cometgui-tools'), about 2 s of tests together.
readonly FIXTURE_TESTS="MigratedFileRealBinaryTest,CometIndexRealBinaryTest"
# The three gates of unit 2 are off in the sandbox; see the header comment.
readonly -a QUIET=(
    "-Dspotless.check.skip=true"
    "-Dcheckstyle.skip=true"
    "-Dspotbugs.skip=true"
)

PASSED=0
FAILED=0
FAILURES=()

# ----------------------------------------------------------------- plumbing --
usage() {
    cat <<USAGE
${SCRIPT_NAME} -- prove the JaCoCo, ArchUnit and PIT gates fail on the defects
they exist to catch.

Usage:
  bash scripts/${SCRIPT_NAME} [-h|--help]
  bash scripts/${SCRIPT_NAME} --preflight   check every precondition below and
                                            stop, running no Maven at all
  bash scripts/${SCRIPT_NAME} --census-only run controls C, 9, 7, 8 and S alone:
                                            the evidence census in
                                            scripts/build.sh, for checking a
                                            change to it.  NOT the gate:
                                            verify-all-gates.sh runs the whole
                                            harness, and its floor fails a run
                                            this short
  bash scripts/${SCRIPT_NAME} --mutation-only run controls 0, M and S alone:
                                            the per-package mutation grading
                                            in scripts/build.sh, for checking
                                            a change to it.  NOT the gate,
                                            for the same reasons

It needs a populated ${M2REPO#"${ROOT}/"} and a built tree (run
bash scripts/build.sh first), the project-local toolchain in tools/, the
font stack in tools/fontstack-bookworm-20260829, and the gitignored inputs the
sandbox build's tests read and fail without: scratch/phase05/artefacts,
scratch/phase06/artefacts, scratch/fixture-ci (made by
bash scripts/fixtures/fetch-fixture.sh), scratch/phase10/large (held to the
SHA-256s LargeFixture.java pins), the 24 files of Phase 00's outputs the tests
read in scratch/scientific-path (made by
bash scripts/feasibility/run_scientific_path.sh) and the Limelight importer
JAR in scratch/limelight-upload-spike/artefacts (held to the SHA-256
FakeLimelightServerTest.java pins) -- and, on the host, gcc
(which must build the xkbcomp shim) and timeout on PATH, for the real-PDV
tests.  It writes only under _build/.
USAGE
}

die() {
    printf '\nFATAL: %s\n' "$*" >&2
    exit 1
}

banner() {
    printf '\n-------------------------------------------------------------------------------\n'
    printf ' CONTROL %s\n' "$*"
    printf -- '-------------------------------------------------------------------------------\n'
}

record_pass() {
    PASSED=$((PASSED + 1))
    printf '   PASS  %s\n' "$*"
}

record_fail() {
    FAILED=$((FAILED + 1))
    FAILURES+=("$*")
    printf '   FAIL  %s\n' "$*"
}

# Run Maven inside the sandbox.  The absolute -Dmaven.repo.local overrides the
# relative one in .mvn/maven.config, which would otherwise create a second,
# empty repository inside the sandbox.
run_mvn() {
    local log="$1"
    shift
    local rc=0
    ( cd "${SANDBOX}" && mvn -B -Dmaven.repo.local="${M2REPO}" "${QUIET[@]}" "$@" ) \
        >"${log}" 2>&1 || rc=$?
    return "${rc}"
}

# TWO WAYS TO STATE AN EXPECTED DIAGNOSTIC, AND WHEN TO USE WHICH.  A diagnostic
# with no number in it is asserted literally (fixed), because a literal cannot
# drift into matching something it was not meant to.  A diagnostic that carries a
# number -- a coverage ratio, a mutation score, a class count -- is asserted by
# SHAPE (regex), because the number depends on the size of the tree and an
# assertion pinned to today's value is an assertion that a later phase will
# delete rather than fix.  The shape still has to name the threshold, the element
# and the counter: "the gate failed somehow" is not an assertion.
log_has() {
    local log="$1" expected="$2" mode="$3"
    case "${mode}" in
        fixed) grep -qF -- "${expected}" "${log}" ;;
        regex) grep -qE -- "${expected}" "${log}" ;;
        *) die "HARNESS ERROR: unknown match mode '${mode}'" ;;
    esac
}

log_first_match() {
    local log="$1" expected="$2" mode="$3"
    case "${mode}" in
        fixed) grep -F -- "${expected}" "${log}" | head -1 ;;
        regex) grep -E -- "${expected}" "${log}" | head -1 ;;
    esac
}

# assert_fails <label> <expected diagnostic> <log> <maven args...>
# assert_fails_matching <label> <expected ERE> <log> <maven args...>
# The gate must exit non-zero AND say why.  A non-zero exit with some other
# message means something else broke, and is reported as a failure.
assert_fails() { graded_failure fixed "$@"; }
assert_fails_matching() { graded_failure regex "$@"; }

graded_failure() {
    local mode="$1" label="$2" expected="$3" log="$4"
    shift 4
    local rc=0
    run_mvn "${log}" "$@" || rc=$?
    if [ "${rc}" -eq 0 ]; then
        record_fail "${label}: the gate exited 0 with the defect present (log: ${log#"${ROOT}/"})"
        return
    fi
    if ! log_has "${log}" "${expected}" "${mode}"; then
        record_fail "${label}: failed, but without the expected diagnostic '${expected}' (log: ${log#"${ROOT}/"})"
        printf '         last error line: %s\n' "$(grep -m1 'ERROR' "${log}" | cut -c1-140)"
        return
    fi
    record_pass "${label}: rejected, exit ${rc}"
    printf '         %s\n' "$(log_first_match "${log}" "${expected}" "${mode}" | cut -c1-160)"
}

# assert_log_contains <label> <log> <expected>
# assert_log_matches  <label> <log> <expected ERE>
# Extra evidence from a log a control has already produced, so that one control
# can require several strings without paying for a second Maven run.
assert_log_contains() { graded_log fixed "$@"; }
assert_log_matches() { graded_log regex "$@"; }

graded_log() {
    local mode="$1" label="$2" log="$3" expected="$4"
    if log_has "${log}" "${expected}" "${mode}"; then
        record_pass "${label}"
        printf '         %s\n' "$(log_first_match "${log}" "${expected}" "${mode}" | cut -c1-160)"
    else
        record_fail "${label}: nothing in ${log#"${ROOT}/"} matches '${expected}'"
    fi
}

# assert_pit_killed_everything <label> <log>
# The baseline mutation run must have mutated something and killed all of it.
# BOTH halves matter and neither is a constant: a run that generated no
# mutations is the vacuous pass PIT offers when its target classes match
# nothing, and an UNEXPECTED survivor on the clean tree would mean the baseline
# has drifted, which would make every dirty run below meaningless.  The count
# itself is read out of the log (22 when this harness was written, 152 after
# phase 02).
#
# AMENDED 2026-09-03, and read this before touching it.  This assertion used to
# demand killed == generated.  That was correct until 2026-09-02 and is not any
# more: cometgui-domain now contains ONE genuine equivalent mutant that no test
# can kill -- ToolVersion.compareTo:214, ConditionalsBoundaryMutator, where
# 'index < width' -> 'index <= width' compares componentAt(width) as 0 against
# 0.  Phase 05 unit 1's author argued it in a comment and declined the rewrite
# that would kill it, and tier 1 agrees: chasing an equivalent mutant with a
# test is how a suite acquires assertions that cannot fail.
#
# The old assertion's own justification -- "the clean tree does not meet the
# gate" -- became FALSE at that moment: R-TEST-02's gate is 80% and the module
# sits at 99.7%.  So the control was failing on a correct tree, and a control
# that fails on correct code is broken rather than strict.
#
# WHAT REPLACED IT IS STRICTER, NOT LOOSER.  The survivor set must equal a
# HAND-TYPED list exactly.  A new survivor fails.  A survivor that moves class
# or line fails.  And a listed survivor that is now KILLED also fails, which is
# what stops this list becoming a drawer that quietly absorbs regressions: it
# must be edited deliberately, by a person, with a reason.  Adding an entry here
# to make a build pass is a weakening and is forbidden; the only honest reason
# to add one is a NEW equivalent mutant argued in the production code first.
assert_pit_killed_everything() {
    local label="$1" log="$2" summary generated killed percent
    summary="$(pit_summary "${log}")"
    if [ -z "${summary}" ]; then
        record_fail "${label}: no '>> Generated N mutations Killed K (P%)' line in ${log#"${ROOT}/"}; PIT did not report a mutation summary at all"
        return
    fi
    read -r generated killed percent <<<"${summary}"
    if [ "${generated}" -lt 1 ]; then
        record_fail "${label}: PIT generated 0 mutations, so the 80% gate was evaluated over nothing"
        return
    fi
    # The hand-typed expected survivor set for the baseline module.  One entry.
    # See the amendment note above before changing it.
    local expected_survivors="org.cometgui.domain.tools.ToolVersion:214:ConditionalsBoundaryMutator"

    local report observed
    report="$(pit_report_of cometgui-domain)"
    observed="$(python3 - "${report}" <<'PYTHON'
import re, sys
x = open(sys.argv[1], encoding="utf-8").read()
out = []
for m in re.finditer(r"<mutation[^>]*status=['\"]SURVIVED['\"][^>]*>(.*?)</mutation>", x, re.S):
    body = m.group(1)
    cls = re.search(r"<mutatedClass>(.*?)</mutatedClass>", body)
    line = re.search(r"<lineNumber>(\d+)</lineNumber>", body)
    mut = re.search(r"<mutator>(.*?)</mutator>", body)
    if cls and line and mut:
        out.append("%s:%s:%s" % (cls.group(1), line.group(1), mut.group(1).rsplit(".", 1)[-1]))
print("\n".join(sorted(set(out))))
PYTHON
)"
    local expected_sorted
    expected_sorted="$(printf '%s\n' "${expected_survivors}" | tr ' ' '\n' | grep -v '^$' | sort -u)"

    if [ "${observed}" != "${expected_sorted}" ]; then
        record_fail "${label}: the clean tree's survivor set is not the hand-typed one. expected [$(printf '%s' "${expected_sorted}" | tr '\n' ' ')] observed [$(printf '%s' "${observed}" | tr '\n' ' ')] -- a new survivor, a moved one, or a listed one that is now killed. Do not add an entry to make this pass; see the note above ${label}."
        return
    fi
    record_pass "${label}: ${generated} mutations, ${killed} killed (${percent}%), survivor set exactly the hand-typed $(printf '%s' "${expected_sorted}" | tr '\n' ' ')"
}

# assert_pit_survivors_were_covered <label> <log>
# The survivors this control injects must be COVERED code that no test checks,
# not code no test runs: that is the whole claim of control 6, and it is what
# makes the mutation gate worth having on top of the coverage gate.  PIT reports
# it directly -- "Mutations with no coverage 0" -- and 0 is the only acceptable
# value, so this one really is a constant and not a measurement.
assert_pit_survivors_were_covered() {
    local label="$1" log="$2" uncovered
    uncovered="$(sed -n 's/.*>> Mutations with no coverage \([0-9][0-9]*\)\..*/\1/p' "${log}" | tail -1)"
    if [ -z "${uncovered}" ]; then
        record_fail "${label}: no '>> Mutations with no coverage N' line in ${log#"${ROOT}/"}"
        return
    fi
    if [ "${uncovered}" -ne 0 ]; then
        record_fail "${label}: ${uncovered} mutation(s) had no coverage, so the coverage gate would have caught this defect too and the control proves nothing about mutation testing"
        return
    fi
    record_pass "${label}: every mutation was executed by a passing test (0 with no coverage)"
    printf '         %s\n' "$(grep -F -- '>> Mutations with no coverage' "${log}" | head -1 | cut -c1-160)"
}

# assert_passes <label> <log> <maven args...>
assert_passes() {
    local label="$1" log="$2"
    shift 2
    local rc=0
    run_mvn "${log}" "$@" || rc=$?
    if [ "${rc}" -ne 0 ]; then
        record_fail "${label}: the gate still fails after the defect was removed (log: ${log#"${ROOT}/"})"
        printf '         %s\n' "$(grep -m3 '^\[ERROR\]' "${log}" | head -3 | cut -c1-140)"
        return
    fi
    record_pass "${label}: exit 0"
}

# THE EVIDENCE CENSUS, REACHED WITHOUT REBUILDING THE WORLD.
#
# Some defects are invisible to any single Maven goal and are caught only by
# the evidence census in the gates stage of scripts/build.sh.  Until 2026-11-05
# controls 7 and 8 proved it by running the whole of `bash scripts/build.sh
# --offline` in the sandbox, twice: a full clean verify of every module with
# every test, then PIT over the reactor, about two hours each, to reach one
# check.  Now control C builds the sandbox ONCE, from its pristine sources, and
# each control rebuilds only cometgui-domain, the module it damages (it already
# did), and then runs the census alone over the sandbox with
#
#   bash scripts/build.sh --gates-census-root _build/test-gate-sandbox
#
# which is the working tree's own scripts/build.sh executing the very function
# its gates stage executes in a real build (gates_evidence_census), not a copy.
# What --gates-census-root adds in front of it, and only there, is the currency
# check a sandbox needs and a real build gets for free from `clean verify`: a
# module with main sources and no compiled classes is NO EVIDENCE rather than
# inert, and evidence older than the sources beside it is STALE.  Controls 7
# and 8 show those bite too, with the defect present.
#
# The diagnostics are regular expressions because the census counts classes.
census_run() {
    local log="$1" rc=0
    bash "${ROOT}/scripts/build.sh" --gates-census-root "${SANDBOX}" >"${log}" 2>&1 || rc=$?
    return "${rc}"
}

# assert_census_fails <label> <expected diagnostic, an ERE> <log>
assert_census_fails() {
    local label="$1" expected="$2" log="$3" rc=0
    census_run "${log}" || rc=$?
    if [ "${rc}" -eq 0 ]; then
        record_fail "${label}: scripts/build.sh's evidence census exited 0 with the defect present (log: ${log#"${ROOT}/"})"
        return
    fi
    if ! grep -qE -- "${expected}" "${log}"; then
        record_fail "${label}: failed, but without the expected diagnostic '${expected}' (log: ${log#"${ROOT}/"})"
        return
    fi
    record_pass "${label}: rejected, exit ${rc}"
    printf '         %s\n' "$(grep -E -- "${expected}" "${log}" | head -1 | cut -c1-160)"
}

# assert_census_passes <label> <log>
assert_census_passes() {
    local label="$1" log="$2" rc=0
    census_run "${log}" || rc=$?
    if [ "${rc}" -ne 0 ] || ! grep -qF -- "OK: the gates stage's evidence census passed over" "${log}"; then
        record_fail "${label}: the census did not accept the sandbox (exit ${rc}; log: ${log#"${ROOT}/"})"
        printf '         %s\n' "$(grep -E -- '^   [A-Z]{5}|^FATAL' "${log}" | head -3 | cut -c1-140)"
        return
    fi
    record_pass "${label}: exit 0"
}

# assert_census_counted <label> <log> <n> -- the census failed for exactly n
# reasons.  A control whose census is also red for a reason nobody injected
# proves less than it claims: the expected line could be the only one that
# happened to match.
assert_census_counted() {
    assert_log_matches "$1" "$2" "^FATAL: $3 test-gate evidence check\\(s\\) failed\\.\$"
}

# THE MUTATION GRADING, REACHED WITHOUT RUNNING PIT OVER THE REACTOR.
#
# scripts/build.sh grades PIT per critical package (D-015) with TIMED_OUT
# counted as detected and named (D-014), and fails a critical package with no
# mutations.  PIT over the whole reactor takes well over an hour, so the
# controls below run PIT over cometgui-domain alone and grade the sandbox's
# report with the working tree's own scripts/build.sh:
#
#   bash scripts/build.sh --gates-pit-root _build/test-gate-sandbox \
#       --gates-pit-modules cometgui-domain
#
# which executes the very function its gates stage runs after PIT in a real
# build (gates_mutation_grading), not a copy, after a currency check a sandbox
# needs: a report older than its module's sources or the parent POM is STALE.
grading_run() {
    local log="$1" rc=0
    bash "${ROOT}/scripts/build.sh" --gates-pit-root "${SANDBOX}" \
        --gates-pit-modules cometgui-domain >"${log}" 2>&1 || rc=$?
    return "${rc}"
}

# assert_grading_fails <label> <expected diagnostic, an ERE> <log>
assert_grading_fails() {
    local label="$1" expected="$2" log="$3" rc=0
    grading_run "${log}" || rc=$?
    if [ "${rc}" -eq 0 ]; then
        record_fail "${label}: scripts/build.sh's mutation grading exited 0 with the defect present (log: ${log#"${ROOT}/"})"
        return
    fi
    if ! grep -qE -- "${expected}" "${log}"; then
        record_fail "${label}: failed, but without the expected diagnostic '${expected}' (log: ${log#"${ROOT}/"})"
        printf '         %s\n' "$(grep -E -- '^   [A-Z]{5}|^FATAL' "${log}" | head -3 | cut -c1-140)"
        return
    fi
    record_pass "${label}: rejected, exit ${rc}"
    printf '         %s\n' "$(grep -E -- "${expected}" "${log}" | head -1 | cut -c1-160)"
}

# assert_grading_passes <label> <log>
assert_grading_passes() {
    local label="$1" log="$2" rc=0
    grading_run "${log}" || rc=$?
    if [ "${rc}" -ne 0 ] || ! grep -qF -- "OK: the gates stage's mutation grading passed over" "${log}"; then
        record_fail "${label}: the mutation grading did not accept the sandbox (exit ${rc}; log: ${log#"${ROOT}/"})"
        printf '         %s\n' "$(grep -E -- '^   [A-Z]{5}|^FATAL' "${log}" | head -3 | cut -c1-140)"
        return
    fi
    record_pass "${label}: exit 0"
}

# assert_grading_counted <label> <log> <n> -- the grading failed for exactly n
# reasons, so the expected line cannot be the only one that happened to match.
assert_grading_counted() {
    assert_log_matches "$1" "$2" "^FATAL: $3 mutation-gate check\\(s\\) failed\\.\$"
}

# pit_detected_total <mutations.xml> -- "<detected> <total>", detected being
# KILLED + TIMED_OUT, as PIT's own threshold and (D-014) build.sh count it.
pit_detected_total() {
    local xml="$1"
    [ -s "${xml}" ] || die "HARNESS ERROR: no PIT report at ${xml#"${ROOT}/"} to size against."
    python3 - "${xml}" <<'PYTHON'
import sys
import xml.etree.ElementTree as ET

mutations = ET.parse(sys.argv[1]).getroot().findall("mutation")
if not mutations:
    raise SystemExit("no <mutation> elements in %s; nothing to size against" % sys.argv[1])
detected = sum(1 for m in mutations if m.get("status") in ("KILLED", "TIMED_OUT"))
print(detected, len(mutations))
PYTHON
}

# Harness falsifiability: a control whose defect was never written to disk must
# be a harness failure, not a silent pass.
assert_injected() {
    local label="$1" file="$2"
    if [ ! -e "${SANDBOX}/${file}" ]; then
        die "HARNESS ERROR (${label}): ${file} was not created in the sandbox. The control would have tested nothing."
    fi
    printf '   injected %s (%s bytes)\n' "${file}" "$(stat -Lc %s "${SANDBOX}/${file}")"
}

# The same, for a defect injected by editing an existing file rather than by
# adding one: the file must exist AND must differ from the pristine copy.
assert_modified() {
    local label="$1" file="$2"
    [ -e "${SANDBOX}/${file}" ] \
        || die "HARNESS ERROR (${label}): ${file} is missing from the sandbox."
    if cmp -s "${SANDBOX}/${file}" "${ROOT}/${file}"; then
        die "HARNESS ERROR (${label}): ${file} is byte-identical to the working tree copy. The defect was not injected and the control would have tested nothing."
    fi
    printf '   injected %s (differs from the working tree copy)\n' "${file}"
}

assert_removed() {
    local label="$1" file="$2"
    if [ -e "${SANDBOX}/${file}" ]; then
        die "HARNESS ERROR (${label}): ${file} still exists after removal. The clean re-run would not be clean."
    fi
}

restore_from_tree() {
    local file="$1"
    cp "${ROOT}/${file}" "${SANDBOX}/${file}"
    cmp -s "${SANDBOX}/${file}" "${ROOT}/${file}" \
        || die "HARNESS ERROR: could not restore ${file} in the sandbox."
}

# ------------------------------------------------------------- the sandbox --
build_sandbox() {
    rm -rf "${SANDBOX}"
    mkdir -p "${SANDBOX}"

    cp "${ROOT}/pom.xml" "${SANDBOX}/pom.xml"
    cp -r "${ROOT}/.mvn" "${SANDBOX}/.mvn"
    cp -r "${ROOT}/config" "${SANDBOX}/config"
    # The headless JavaFX tests resolve the font stack through
    # maven.multiModuleProjectDirectory, which is the sandbox root here.  A
    # symlink, not a copy: tools/ holds a JDK, Maven and 30 MB of fonts.
    ln -s "${ROOT}/tools" "${SANDBOX}/tools"

    # The sandbox build reads scripts/ as input (cometgui-app's ProjectXvfb
    # compiles scripts/feasibility/gui-spike/xkbcomp-path-shim.c, its real-run
    # helpers read scripts/), and the local repository.  scripts/ is copied,
    # not symlinked, so that nothing a test does there can reach the working
    # tree; the virtualenv and the repository are symlinks because they are
    # large and are only read.  Controls 7 and 8 used to run scripts/build.sh
    # in here; they now run the working tree's scripts/build.sh over this
    # directory with --gates-census-root (see census_run).
    cp -r "${ROOT}/scripts" "${SANDBOX}/scripts"
    ln -s "${ROOT}/.venv" "${SANDBOX}/.venv"
    mkdir -p "${SANDBOX}/_build"
    ln -s "${M2REPO}" "${SANDBOX}/_build/m2repo"

    # The real-artefact mirror, symlinked for the same reason as tools/ and
    # .venv/: large (146 MB) and only ever read.  Phase 05's extraction and
    # install suites read the bytes upstream actually publishes out of
    # scratch/phase05/artefacts, and they FAIL rather than skip when it is
    # absent -- deliberately, because "an extraction suite that stops reading
    # the real containers stops proving anything".  Without this, 13 tests fail
    # in every sandbox build and controls 7 and 8 die in the build stage before
    # the census they exist to prove ever runs.
    ln -s "${ROOT}/scratch" "${SANDBOX}/scratch"

    # PROJECT DOCUMENTS THE TESTS READ AS INPUT.
    #
    # specification.rst is here because a test may legitimately assert against
    # the requirement it implements rather than against a hand-typed copy of it:
    # Phase 03's SpecificationScenarioCoverageTest reads the eleven
    # fake-executable scenario phrases back out of this file, so the list cannot
    # silently drift from the requirement.  That is a good shape and this
    # harness must not punish it.  Without this line the test found no
    # specification in the sandbox, failed there, and its failure drowned the
    # expected diagnostics of controls 5 and 7 -- one root cause reported as
    # three.
    #
    # THE RULE, so the next case is a decision rather than a rediscovery: the
    # sandbox carries files the build reads as INPUT, and project documents that
    # tests assert against are inputs.  It does NOT carry records (handoffs/,
    # worklogs) or generated output (docs/_build, the traceability report),
    # because a test asserting against those would be asserting against its own
    # history.  Phase 04's provenance report and Phase 15's traceability work
    # are the next two that will want a document here; add them the same way,
    # with the reason, rather than widening this to a blanket copy of the
    # repository -- the sandbox is deliberately minimal so that what a control
    # damages is exactly what it means to damage.
    cp "${ROOT}/specification.rst" "${SANDBOX}/specification.rst"

    # By the same rule, one developer page: cometgui-params-comet's
    # ValidationCorpusTest.everyCaseIsDocumented (COMET-2026-03 unit 4) asserts
    # that docs/developer/comet_parameter_schema.rst has a corpus-table row for
    # every case of the validation corpus.  Without the page every sandbox
    # build died in that test, and controls 5, 7, 8 and H went red for that
    # reason rather than their own (found on the package's final --only tests
    # run, 2026-10-04).  The page alone, not docs/: nothing else there is read
    # by a test.
    mkdir -p "${SANDBOX}/docs/developer"
    cp "${ROOT}/docs/developer/comet_parameter_schema.rst" \
        "${SANDBOX}/docs/developer/comet_parameter_schema.rst"

    # manifests/ is here for the same reason and by the same rule: the build
    # reads it as INPUT.  Phase 05's cometgui-install ships manifests/tools.json
    # as a resource resolved through ${maven.multiModuleProjectDirectory}, so
    # without this directory 26 tests fail in every sandbox build with
    # "InvalidArtefactManifest ... missing from the classpath at /tools.json".
    #
    # That is not a hypothetical.  It broke controls 7 and 8 for three days:
    # both damage a POM and require scripts/build.sh to reject it AT THE CENSUS
    # STAGE with the census's own diagnostic, and instead the build died three
    # stages earlier on the missing manifest.  The controls still went red, so
    # nothing looked wrong -- but they were red for the wrong reason, which
    # means the thing they exist to prove was not being proved at all.  The
    # per-class census was landed on 2026-09-02 "with a control proving it
    # bites"; the census does bite in a real build, and it was the PROOF that
    # was broken.  A control that fails for the wrong reason is worth no more
    # than one that passes for the wrong reason.
    cp -r "${ROOT}/manifests" "${SANDBOX}/manifests"

    # fixtures/ is here by the same rule: the build reads it as INPUT.  Since
    # Phase 16 unit 5a the real-binary tests of cometgui-tools and
    # cometgui-params-comet search a cut of the committed fixture FASTA,
    # fixtures/human-k562-subset/, hold the file to the digest its accession
    # list pins, and fail rather than skip without it -- so without this
    # directory every sandbox build would die in those tests, and the controls
    # that need a build would be red for that reason rather than their own.
    # Copied, not symlinked: it is 2.6 MB, and nothing a test does there may
    # reach the working tree.
    cp -r "${ROOT}/fixtures" "${SANDBOX}/fixtures"
    cmp -s "${ROOT}/fixtures/human-k562-subset/accessions.tsv" \
        "${SANDBOX}/fixtures/human-k562-subset/accessions.tsv" \
        || die "HARNESS ERROR: fixtures/ was not copied into the sandbox."

    local module
    for module in "${ROOT}"/cometgui-*/; do
        module="$(basename -- "${module}")"
        mkdir -p "${SANDBOX}/${module}"
        cp "${ROOT}/${module}/pom.xml" "${SANDBOX}/${module}/pom.xml"
        [ -d "${ROOT}/${module}/src" ] && cp -r "${ROOT}/${module}/src" "${SANDBOX}/${module}/src"
    done

    # Only the modules: the sandbox also holds a copy of scripts/, which brings
    # the Phase 00 feasibility spike sources with it.
    local copied original
    copied="$(find "${SANDBOX}"/cometgui-*/src -name '*.java' -type f | wc -l)"
    original="$(find "${ROOT}"/cometgui-*/src -name '*.java' -type f | wc -l)"
    [ "${copied}" -eq "${original}" ] \
        || die "sandbox has ${copied} java files but the working tree has ${original}; the copy is wrong."
    echo "Sandbox: ${SANDBOX#"${ROOT}/"} (${copied} java files copied from the working tree)"
}

# A class carrying the project licence header, so that only the gate under test
# can reject it.
write_class() {
    local path="$1" body="$2"
    mkdir -p "$(dirname -- "${SANDBOX}/${path}")"
    {
        cat "${ROOT}/config/license/java-header.txt"
        printf '%s\n' "${body}"
    } >"${SANDBOX}/${path}"
}

# The same, for a class whose SIZE is computed rather than written out: the body
# arrives on standard input and the package declaration is written here, so that
# a generator can stay a plain sequence of printfs.
write_generated_class() {
    local path="$1" package="$2"
    mkdir -p "$(dirname -- "${SANDBOX}/${path}")"
    {
        cat "${ROOT}/config/license/java-header.txt"
        printf 'package %s;\n\n' "${package}"
        cat
    } >"${SANDBOX}/${path}"
}

# ------------------------------------------------- sizing from the module --
#
# WHY THE SIZES ARE MEASURED AND NOT WRITTEN DOWN, in one paragraph, because
# this is the part of the harness that rotted: to push a bundle of C covered
# lines below a 0.90 ratio the injection needs more than C/9 uncovered lines,
# and C is whatever the module happens to be today.  Twelve uncovered lines were
# plenty against a 35-line module and are noise against a 301-line one.  So each
# control asks the module how big it is -- out of the JaCoCo XML and the PIT XML
# the build itself produced -- and then generates an injection that is a
# MULTIPLE of the smallest one that could work.  The multiple is deliberate
# headroom: the report a size is read from may be one build behind the sources
# in the sandbox, and an injection that is merely large enough is an injection
# that will be one line too small the next time somebody adds a test.

# jacoco_report_of <module> -- the sandbox's own JaCoCo XML for a module, the
# one a control earlier in this run produced: control 0's for cometgui-domain
# (control 4), control C's whole-sandbox build's for cometgui-ui (control 5,
# which runs after C for exactly this reason).
#
# THE SANDBOX'S, AND NEVER THE WORKING TREE'S, for the reason pit_report_of
# gives: the working tree's report is whatever its last build left, and a
# control sized from evidence that is not this run's measurement of these
# sources is a control that can silently stop injecting enough.  Until Phase
# 15 control 5 sized from the working tree's cometgui-ui report, because no
# earlier control measured the UI module.  A missing report stops the harness:
# a guessed size is exactly the silent under-injection that brought this
# script here.
jacoco_report_of() {
    local module="$1" candidate="${SANDBOX}/$1/target/site/jacoco/jacoco.xml"
    [ -s "${candidate}" ] \
        || die "HARNESS ERROR: no JaCoCo report for ${module} in the sandbox (${candidate#"${ROOT}/"}). The working tree's is not read: it is whatever the last build there left."
    printf '%s\n' "${candidate}"
}

# jacoco_covered_lines <module> [<package, in VM form>] -- covered LINE count
# for the bundle (no second argument, i.e. the counters JaCoCo puts at the end
# of the document) or for one package element.  The package form is what the
# view-model rule needs: that rule is PACKAGE-scoped, so sizing it from the
# bundle would size it against the whole UI module and inject far too little.
jacoco_covered_lines() {
    local module="$1" package="${2:-}" xml
    xml="$(jacoco_report_of "${module}")"
    python3 - "${xml}" "${package}" <<'PYTHON'
import sys
import xml.etree.ElementTree as ET

path, package = sys.argv[1], sys.argv[2]
root = ET.parse(path).getroot()
if package:
    matches = [p for p in root.findall("package") if p.get("name") == package]
    if not matches:
        raise SystemExit("no package %r in %s" % (package, path))
    node, what = matches[0], "package " + package
else:
    # Direct children of <report> are the bundle totals.
    node, what = root, "the bundle"
counters = [c for c in node.findall("counter") if c.get("type") == "LINE"]
if not counters:
    raise SystemExit("no LINE counter for %s in %s" % (what, path))
covered = int(counters[0].get("covered"))
if covered <= 0:
    raise SystemExit("%s covers %d lines in %s; nothing to size against" % (what, covered, path))
print(covered)
PYTHON
}

# pit_report_of <module> -- the sandbox's own PIT report for a module.
#
# THE SANDBOX'S, AND NEVER THE WORKING TREE'S.  This used to fall back to
# <module>/target/pit-reports/mutations.xml in the working tree, which is
# whatever the last PIT run there left -- and that need not be a whole-module
# run.  On 2026-11-05 it was a targeted run over two classes from the E12
# repair (63 mutations against the module's 716): control 6, which runs after
# controls 4 and 5 have cleaned the sandbox's report away, sized its injection
# from that, injected a quarter of what the module needed, and the gate
# correctly accepted a 95% score.  A control sized from evidence that is not
# the module's is a control that silently stops injecting enough.
pit_report_of() {
    local module="$1" candidate="${SANDBOX}/$1/target/pit-reports/mutations.xml"
    [ -s "${candidate}" ] \
        || die "HARNESS ERROR: no PIT report for ${module} in the sandbox (${candidate#"${ROOT}/"}). The working tree's is not read: it is whatever the last PIT run there left."
    printf '%s\n' "${candidate}"
}

# pit_mutation_total <mutations.xml> -- how many mutations a report holds.
# Control 6 passes the copy control 0 keeps of the pristine sandbox's report
# (BASELINE_PIT_REPORT), which is this run's own measurement of the module.
pit_mutation_total() {
    local xml="$1"
    [ -s "${xml}" ] || die "HARNESS ERROR: no PIT report at ${xml#"${ROOT}/"} to size against."
    python3 - "${xml}" <<'PYTHON'
import sys
import xml.etree.ElementTree as ET

path = sys.argv[1]
total = len(ET.parse(path).getroot().findall("mutation"))
if total <= 0:
    raise SystemExit("no <mutation> elements in %s; nothing to size against" % path)
print(total)
PYTHON
}

# pit_summary <log> -- "generated killed percent" from PIT's own summary line,
# or nothing if the run printed none.
pit_summary() {
    sed -n 's/.*>> Generated \([0-9][0-9]*\) mutations Killed \([0-9][0-9]*\) (\([0-9][0-9]*\)%).*/\1 \2 \3/p' \
        "$1" | tail -1
}

# lines_to_break_ratio <covered> <numerator> <denominator>
# How many uncovered lines to inject so that a rule requiring
# numerator/denominator covered lines is violated.  C/(C+U) < n/d as soon as
# U > C*(d-n)/n, so the smallest injection that could work is
# C*(d-n)/n + 1; this returns twice that -- and never fewer than 24 lines, so
# that the control still injects something visible into a module that is small
# today.
lines_to_break_ratio() {
    local covered="$1" numerator="$2" denominator="$3" smallest doubled
    smallest=$(( covered * (denominator - numerator) / numerator + 1 ))
    doubled=$(( smallest * 2 ))
    [ "${doubled}" -lt 24 ] && doubled=24
    printf '%d\n' "${doubled}"
}

# ratio_injection <covered> <total> <target per mille>
# How many uncovered lines to add so that a bundle of <covered> covered lines
# out of <total> falls to about <target>/1000 -- not merely below a threshold,
# but to a chosen point between two of them, which is what control 9 needs: a
# module the old configuration accepted and the raised one refuses.  Rounded
# up, so the ratio lands at or just under the target.
ratio_injection() {
    local covered="$1" total="$2" target="$3" lines
    lines=$(( (covered * 1000 + target - 1) / target - total ))
    [ "${lines}" -gt 0 ] || die "HARNESS ERROR: a bundle at ${covered}/${total} is already at or below ${target}/1000; there is nothing to inject."
    printf '%d\n' "${lines}"
}

# mutations_to_break_score <killed> <threshold percent>
# The same arithmetic for the mutation gate.  With every existing mutation
# killed, a score of K/(K+S) falls below t% as soon as S > K*(100-t)/t, so the
# smallest useful injection is K*(100-t)/t + 1 surviving mutations; this returns
# twice that.  The generated class yields at least one mutation per statement
# (see uncovered_class_source), so statements are a safe lower bound for
# survivors.
mutations_to_break_score() {
    local killed="$1" threshold="$2" smallest doubled
    smallest=$(( killed * (100 - threshold) / threshold + 1 ))
    doubled=$(( smallest * 2 ))
    [ "${doubled}" -lt 24 ] && doubled=24
    printf '%d\n' "${doubled}"
}

# uncovered_class_source <class name> <statements> [<modifiers>]
# A class of <statements> arithmetic statements, one per line, written to be
# boring on purpose:
#
#   * no branches, so it moves the LINE counter and leaves the BRANCH counter
#     alone -- the diagnostic under test is then unambiguously the line rule,
#     not the branch rule that happens to fail at the same time;
#   * no exceptions and constant operands, so that a PIT mutant cannot be killed
#     by a throw (`*` mutated to `/` must not divide by zero) rather than by an
#     assertion that does not exist;
#   * one arithmetic operator per statement, so PIT's MathMutator generates at
#     least one mutation per line and the size arithmetic above holds.
uncovered_class_source() {
    local name="$1" statements="$2" modifiers="${3:-public final}" i
    printf '/** Temporary class written by scripts/%s. Never committed. */\n' "${SCRIPT_NAME}"
    printf '%s class %s {\n\n' "${modifiers}" "${name}"
    printf '    private %s() {}\n\n' "${name}"
    printf '    /**\n'
    printf '     * %d statements that no test covers and no assertion checks.\n' "${statements}"
    printf '     *\n'
    printf '     * @param seed a number nobody tests\n'
    printf '     * @return a number nobody checks\n'
    printf '     */\n'
    printf '    static long uncounted(long seed) {\n'
    printf '        long value = seed;\n'
    for (( i = 1; i <= statements; i++ )); do
        case $(( i % 3 )) in
            0) printf '        value = value + %d;\n' "$(( i + 1 ))" ;;
            1) printf '        value = value - %d;\n' "$(( i + 3 ))" ;;
            2) printf '        value = value * %d;\n' "$(( (i % 7) + 2 ))" ;;
        esac
    done
    printf '        return value;\n'
    printf '    }\n'
    printf '}\n'
}

# sizing <lines...> -- the arithmetic behind an injection, printed into the log
# beside the control it belongs to, because a control whose size nobody can see
# is a control nobody can check.
sizing() {
    printf '   sizing   %s\n' "$@"
}

# ------------------------------------------------------------- the controls --

control_baseline() {
    banner "0  baseline: the undamaged sandbox passes all three gates"
    assert_passes "baseline architecture rules" "${LOGS}/00-baseline-arch.log" \
        -pl cometgui-archtests -am test \
        -Dtest='LayeringRulesTest,ClassImportCensusTest' \
        -Dsurefire.failIfNoSpecifiedTests=false
    assert_passes "baseline coverage gate (cometgui-domain, 90% line / 85% branch)" \
        "${LOGS}/00-baseline-coverage.log" -pl cometgui-domain verify
    assert_passes "baseline mutation gate (cometgui-domain, 80% score)" \
        "${LOGS}/00-baseline-mutation.log" \
        -pl cometgui-domain test-compile org.pitest:pitest-maven:mutationCoverage
    assert_pit_killed_everything \
        "the baseline mutation run really mutated something, and killed all of it" \
        "${LOGS}/00-baseline-mutation.log"
    # Kept for control 6, which sizes its injection from the pristine module:
    # by then controls 4 and 5 have cleaned the sandbox's own report away.
    # If PIT wrote none, the failure is already recorded above, and control 6
    # stops with a HARNESS ERROR rather than size itself from anything else.
    rm -f -- "${BASELINE_PIT_REPORT}"
    if [ -s "${SANDBOX}/cometgui-domain/target/pit-reports/mutations.xml" ]; then
        cp -- "${SANDBOX}/cometgui-domain/target/pit-reports/mutations.xml" "${BASELINE_PIT_REPORT}"
    fi
}

control_sandbox_without_fixtures() {
    banner "F  the sandbox without fixtures/: the tests that read the committed FASTA are red"
    # build_sandbox copies fixtures/ in, and its cmp proves the copy happened.
    # This proves the copy is what the sandbox's tests read, and that they fail
    # rather than skip without it -- which nobody had shown (tier 1,
    # 2026-11-26; Phase 16 unit 7a).  If a test found the working tree's
    # fixtures/ instead (a repository-root walk that climbed out of the
    # sandbox, a path written absolute) or skipped without it, every control
    # here would pass over a sandbox that no longer stands for the checkout.
    # The sandbox's own copy is moved aside, never the working tree's.  -fae,
    # so that a red cometgui-params-comet still lets cometgui-tools run (the
    # two do not depend on each other).  cometgui-tools' diagnostic names the
    # sandbox's own path.  Control C's `clean verify` removes what these runs
    # leave in the two modules' target/.
    local aside="${SANDBOX}/fixtures.aside-by-control-F"
    rm -rf -- "${aside}"
    mv -- "${SANDBOX}/fixtures" "${aside}"
    if [ -e "${SANDBOX}/fixtures" ] || [ ! -d "${aside}" ]; then
        die "HARNESS ERROR (F): fixtures/ is still in the sandbox. The control would have tested nothing."
    fi
    printf '   removed fixtures/ from the sandbox (kept aside as %s)\n' "${aside#"${SANDBOX}/"}"
    local -a selection=(
        -fae -pl cometgui-params-comet,cometgui-tools -am test
        "-Dtest=${FIXTURE_TESTS}" -Dsurefire.failIfNoSpecifiedTests=false
    )
    assert_fails "cometgui-tools' real-binary test is red without the sandbox's fixtures/, naming the sandbox's file" \
        "test-gate-sandbox/fixtures/human-k562-subset/accessions.tsv does not exist; it is a committed file" \
        "${LOGS}/F-without-fixtures.log" "${selection[@]}"
    assert_log_contains "cometgui-params-comet's real-binary test is red without it too, naming the file" \
        "${LOGS}/F-without-fixtures.log" \
        "fixtures/human-k562-subset/accessions.tsv does not exist; it is committed"
    assert_log_matches "CometIndexRealBinaryTest ran and failed; nothing skipped" "${LOGS}/F-without-fixtures.log" \
        'Tests run: [1-9][0-9]*, Failures: [0-9]+, Errors: [0-9]+, Skipped: 0, .*FAILURE.* in org\.cometgui\.tools\.comet\.CometIndexRealBinaryTest'
    assert_log_matches "MigratedFileRealBinaryTest ran and failed; nothing skipped" "${LOGS}/F-without-fixtures.log" \
        'Tests run: [1-9][0-9]*, Failures: [0-9]+, Errors: [0-9]+, Skipped: 0, .*FAILURE.* in org\.cometgui\.params\.comet\.migration\.MigratedFileRealBinaryTest'

    mv -- "${aside}" "${SANDBOX}/fixtures"
    diff -rq -- "${ROOT}/fixtures" "${SANDBOX}/fixtures" >/dev/null \
        || die "HARNESS ERROR (F): the sandbox's fixtures/ differs from the working tree's after it was put back."
    assert_passes "the same selection is green with fixtures/ back" \
        "${LOGS}/F-with-fixtures.log" "${selection[@]}"
    assert_log_matches "CometIndexRealBinaryTest ran, every test passed" "${LOGS}/F-with-fixtures.log" \
        'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: 0, .* in org\.cometgui\.tools\.comet\.CometIndexRealBinaryTest'
    assert_log_matches "MigratedFileRealBinaryTest ran, every test passed" "${LOGS}/F-with-fixtures.log" \
        'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: 0, .* in org\.cometgui\.params\.comet\.migration\.MigratedFileRealBinaryTest'
}

control_javafx_in_domain() {
    banner "1  layering: a JavaFX import in cometgui-domain (gate item 3)"
    write_class "${DOMAIN_PKG}/NegativeControl.java" 'package org.cometgui.domain.build;

import javafx.scene.control.Label;

/** Temporary class written by scripts/verify-test-gates.sh. Never committed. */
public final class NegativeControl {

    private NegativeControl() {}

    /**
     * @return a JavaFX control, which the domain has no business creating
     */
    public static Label aControlInTheDomain() {
        return new Label("the domain must not depend on JavaFX");
    }
}'
    assert_injected "javafx in domain" "${DOMAIN_PKG}/NegativeControl.java"

    assert_fails "ArchUnit rejects a JavaFX dependency in the domain" \
        "Architecture Violation" \
        "${LOGS}/01-javafx-dirty.log" \
        -pl cometgui-archtests -am test \
        -Dtest='LayeringRulesTest' -Dsurefire.failIfNoSpecifiedTests=false
    assert_log_contains "the violation names the offending class" \
        "${LOGS}/01-javafx-dirty.log" "NegativeControl"
    assert_log_contains "the violation names the rule that caught it" \
        "${LOGS}/01-javafx-dirty.log" "org.cometgui.domain.."

    rm -f "${SANDBOX}/${DOMAIN_PKG}/NegativeControl.java"
    assert_removed "javafx in domain" "${DOMAIN_PKG}/NegativeControl.java"
    assert_passes "ArchUnit accepts the tree once the import is gone" \
        "${LOGS}/01-javafx-clean.log" \
        -pl cometgui-archtests -am test \
        -Dtest='LayeringRulesTest' -Dsurefire.failIfNoSpecifiedTests=false
}

control_processbuilder_outside_process_service() {
    banner "2  R-PROC-02: new ProcessBuilder outside the process service (gate item 3)"
    # cometgui-tools is a tool adapter module: exactly the place a "just run the
    # binary here" shortcut would appear.
    write_class "${TOOLS_PKG}/NegativeControl.java" 'package org.cometgui.tools.comet;

import java.io.IOException;

/** Temporary class written by scripts/verify-test-gates.sh. Never committed. */
public final class NegativeControl {

    private NegativeControl() {}

    /**
     * @return the exit code of a process this class had no business starting
     * @throws IOException if the process cannot be started
     * @throws InterruptedException if the wait is interrupted
     */
    public static int runCometDirectly() throws IOException, InterruptedException {
        return new ProcessBuilder("comet", "-P/tmp/comet.params").start().waitFor();
    }
}'
    assert_injected "ProcessBuilder outside the process service" "${TOOLS_PKG}/NegativeControl.java"

    assert_fails "ArchUnit rejects process creation outside the process service" \
        "Architecture Violation" \
        "${LOGS}/02-processbuilder-dirty.log" \
        -pl cometgui-archtests -am test \
        -Dtest='LayeringRulesTest' -Dsurefire.failIfNoSpecifiedTests=false
    assert_log_contains "the violation names R-PROC-02" \
        "${LOGS}/02-processbuilder-dirty.log" "R-PROC-02"
    assert_log_contains "the violation names ProcessBuilder" \
        "${LOGS}/02-processbuilder-dirty.log" "ProcessBuilder"

    rm -f "${SANDBOX}/${TOOLS_PKG}/NegativeControl.java"
    assert_removed "ProcessBuilder outside the process service" "${TOOLS_PKG}/NegativeControl.java"
    assert_passes "ArchUnit accepts the tree once process creation is gone" \
        "${LOGS}/02-processbuilder-clean.log" \
        -pl cometgui-archtests -am test \
        -Dtest='LayeringRulesTest' -Dsurefire.failIfNoSpecifiedTests=false
}

control_truncated_import() {
    banner "3  the vacuous pass itself: an ArchUnit import that is not the whole product"
    # This is the failure mode the census exists for.  A rule set that imports
    # the wrong class path passes every rule while the violation sits in front
    # of it, and the rules themselves cannot tell: only a test that asserts what
    # came back can.
    #
    # 3a drops cometgui-app from cometgui-archtests' dependencies.  It has to be
    # that module: dropping, say, cometgui-results changes nothing, because
    # cometgui-ui depends on it and it arrives transitively.  Nothing depends on
    # cometgui-app, so dropping it really does remove its classes -- a detail
    # this control discovered the hard way, by failing.
    python3 - "${SANDBOX}/cometgui-archtests/pom.xml" <<'PYTHON'
import re
import sys

path = sys.argv[1]
with open(path, encoding="utf-8") as handle:
    text = handle.read()
block = re.search(
    r"\n    <dependency>\s*\n\s*<groupId>org\.cometgui</groupId>\s*\n"
    r"\s*<artifactId>cometgui-app</artifactId>\s*\n\s*<scope>test</scope>\s*\n\s*</dependency>",
    text,
)
if block is None:
    raise SystemExit("could not find the cometgui-app dependency to remove")
with open(path, "w", encoding="utf-8") as handle:
    handle.write(text[: block.start()] + text[block.end() :])
PYTHON
    assert_modified "truncated import" "cometgui-archtests/pom.xml"

    assert_fails "the census rejects an import that is missing a module" \
        "no classes were imported from org.cometgui.app" \
        "${LOGS}/03-census-dirty.log" \
        -pl cometgui-archtests -am test \
        -Dtest='LayeringRulesTest,ClassImportCensusTest' -Dsurefire.failIfNoSpecifiedTests=false
    assert_log_contains "the layering rules stayed green, which is exactly why the census exists" \
        "${LOGS}/03-census-dirty.log" "LayeringRulesTest"

    restore_from_tree "cometgui-archtests/pom.xml"
    assert_passes "the census accepts the restored dependency list" \
        "${LOGS}/03-census-clean.log" \
        -pl cometgui-archtests -am test \
        -Dtest='ClassImportCensusTest' -Dsurefire.failIfNoSpecifiedTests=false

    # 3b is the blunter version of the same defect: the importer pointed at a
    # package that does not exist.  Every noClasses() rule would pass; the size
    # assertion is what stops it.
    banner "3b the same failure, blunter: the importer pointed at the wrong package"
    sed -i 's|static final String ROOT_PACKAGE = "org.cometgui";|static final String ROOT_PACKAGE = "org.cometgui.nosuchproduct";|' \
        "${SANDBOX}/cometgui-archtests/src/test/java/org/cometgui/archtests/ProductClasses.java"
    assert_modified "wrong import package" \
        "cometgui-archtests/src/test/java/org/cometgui/archtests/ProductClasses.java"

    assert_fails "the census rejects an empty import" \
        "which is below the floor of 50" \
        "${LOGS}/03b-wrongpackage-dirty.log" \
        -pl cometgui-archtests -am test \
        -Dtest='ClassImportCensusTest' -Dsurefire.failIfNoSpecifiedTests=false
    assert_log_contains "the diagnostic says what an empty import would have meant" \
        "${LOGS}/03b-wrongpackage-dirty.log" "would pass vacuously"

    restore_from_tree "cometgui-archtests/src/test/java/org/cometgui/archtests/ProductClasses.java"
    assert_passes "the census accepts the correct import package" \
        "${LOGS}/03b-wrongpackage-clean.log" \
        -pl cometgui-archtests -am test \
        -Dtest='ClassImportCensusTest' -Dsurefire.failIfNoSpecifiedTests=false
}

control_untested_class_in_gated_package() {
    banner "4  coverage: an untested class in a gated package (gate item 4)"
    # SIZED FROM THE MODULE, not from a constant.  The rule this control has to
    # provoke is BUNDLE-scoped at 0.90 line, so the injection has to out-weigh
    # everything cometgui-domain covers: a class with a handful of uncovered
    # lines left a 301-line module at 0.97, where the gate is right to say
    # nothing.  How many lines that takes is asked of the module, every run.
    local covered statements
    covered="$(jacoco_covered_lines cometgui-domain)" \
        || die "HARNESS ERROR: control 4 could not size its injection from cometgui-domain (see above). An injection of guessed size proves nothing."
    statements="$(lines_to_break_ratio "${covered}" 9 10)"
    sizing "cometgui-domain covers ${covered} lines; C/(C+U) < 0.90 needs U > C/9 = $(( covered / 9 ))." \
           "${statements} uncovered statements are injected, taking the bundle to about $(( covered * 100 / (covered + statements) ))% -- below the 90% the rule requires."
    uncovered_class_source NegativeControl "${statements}" \
        | write_generated_class "${DOMAIN_PKG}/NegativeControl.java" org.cometgui.domain.build
    assert_injected "untested class" "${DOMAIN_PKG}/NegativeControl.java"

    assert_fails "the coverage gate rejects an untested class in cometgui-domain" \
        "Rule violated for bundle cometgui-domain" \
        "${LOGS}/04-coverage-dirty.log" -pl cometgui-domain verify
    assert_log_matches "the diagnostic names the counter, the ratio it measured and the specification's line threshold" \
        "${LOGS}/04-coverage-dirty.log" \
        'lines covered ratio is [0-9]+\.[0-9]+, but expected minimum is 0\.90'

    rm -f "${SANDBOX}/${DOMAIN_PKG}/NegativeControl.java"
    assert_removed "untested class" "${DOMAIN_PKG}/NegativeControl.java"
    assert_passes "the coverage gate accepts the tree once the class is gone" \
        "${LOGS}/04-coverage-clean.log" -pl cometgui-domain clean verify
}

control_untested_viewmodel() {
    banner "5  coverage: an untested view-model in org.cometgui.ui.viewmodel (gate item 4)"
    # The view-model rule is scoped to a PACKAGE rather than to the whole UI
    # module, because the specification gives the JavaFX rendering glue no
    # numeric target.  Two consequences, and this control has been wrong about
    # both at some point in its life:
    #
    #   * it must be sized from THAT PACKAGE's counters, not the bundle's.  The
    #     UI module covers several times what the view-model package does, so an
    #     injection sized from the bundle would be far larger than it needs to
    #     be, and one sized from the core rule's 0.90 would be too small for
    #     this rule's 0.80;
    #   * the diagnostic asserted below names the package, with the colon that
    #     ends the element name, so that a violation reported for some other
    #     package cannot be mistaken for this rule biting.
    #
    # An element pattern that matched nothing would make the rule permanently
    # inert without anyone noticing, and this control is what stops that: it
    # already caught the pattern once, when it was written with slashes.
    #
    # WHY IT APPENDS INSTEAD OF ADDING A FILE: see VIEWMODEL_HOST above.
    local covered statements
    covered="$(jacoco_covered_lines cometgui-ui org/cometgui/ui/viewmodel)" \
        || die "HARNESS ERROR: control 5 could not size its injection from org.cometgui.ui.viewmodel (see above). An injection of guessed size proves nothing."
    statements="$(lines_to_break_ratio "${covered}" 8 10)"
    sizing "org.cometgui.ui.viewmodel covers ${covered} lines; C/(C+U) < 0.80 needs U > C/4 = $(( covered / 4 ))." \
           "${statements} uncovered statements are injected, taking the package to about $(( covered * 100 / (covered + statements) ))% -- below the 80% the rule requires."
    {
        printf '\n'
        uncovered_class_source UntestedViewModel "${statements}" final
    } >>"${SANDBOX}/${VIEWMODEL_HOST}"
    assert_modified "untested view-model class" "${VIEWMODEL_HOST}"

    assert_fails "the view-model coverage gate rejects an untested view-model class" \
        "Rule violated for package org.cometgui.ui.viewmodel:" \
        "${LOGS}/05-viewmodel-dirty.log" -pl cometgui-ui -am verify
    assert_log_matches "the diagnostic names the package, the ratio it measured and the specification's view-model threshold" \
        "${LOGS}/05-viewmodel-dirty.log" \
        'Rule violated for package org\.cometgui\.ui\.viewmodel: lines covered ratio is [0-9]+\.[0-9]+, but expected minimum is 0\.80'

    restore_from_tree "${VIEWMODEL_HOST}"
    assert_passes "the view-model coverage gate accepts the tree once the class is gone" \
        "${LOGS}/05-viewmodel-clean.log" -pl cometgui-ui -am clean verify
}

control_unasserted_test() {
    banner "6  mutation: a test that runs the code and checks nothing about it (R-TEST-02)"
    # The defect is exactly what CONTRIBUTING.rst forbids -- a test that asserts
    # that nothing threw -- and it passes.  It also EXECUTES every line of the
    # class it exercises, so line coverage does not move: that is the whole
    # claim of this control, and two assertions below prove it rather than
    # asserting it in a comment.  PIT reports "Mutations with no coverage 0",
    # meaning every survivor was run by a passing test, and the coverage gate is
    # then run over the very same defect and required to ACCEPT it.  What is
    # left is a weakness only the mutation score can see, which is why R-TEST-02
    # exists on top of the coverage gate.
    #
    # WHY IT IS NO LONGER A WEAKENED BuildIdentityTest.  It was, and one
    # weakened test class was enough when the module generated 22 mutations.  It
    # now generates 152, so weakening one small class leaves about 89% -- above
    # the threshold, no rejection, and a control that injected nothing.
    # Weakening enough of the real suite to move a score computed over the whole
    # module would mean hand-picking a set of test classes to gut, and that
    # choice would go stale again with the next phase.  A generated class of
    # measured size cannot: it is re-sized from PIT's own report every run.
    local mutations statements
    mutations="$(pit_mutation_total "${BASELINE_PIT_REPORT}")" \
        || die "HARNESS ERROR: control 6 could not size its injection from cometgui-domain's PIT report (see above). An injection of guessed size proves nothing."
    statements="$(mutations_to_break_score "${mutations}" 80)"
    sizing "cometgui-domain generates ${mutations} mutations and kills all of them; K/(K+S) < 80% needs S > K/4 = $(( mutations / 4 )) survivors." \
           "A class of ${statements} mutable statements is injected, with a test that checks none of them: a score of about $(( mutations * 100 / (mutations + statements) ))%, below the threshold of 80."
    uncovered_class_source UnassertedControl "${statements}" \
        | write_generated_class "${MUTATION_CONTROL}" org.cometgui.domain.build
    write_class "${MUTATION_CONTROL_TEST}" 'package org.cometgui.domain.build;

import org.junit.jupiter.api.Test;

/** Temporary test written by scripts/verify-test-gates.sh. Never committed. */
class UnassertedControlTest {

    /**
     * Runs every statement of {@link UnassertedControl} and checks nothing that it computed.
     *
     * <p>This is the injected defect. It passes, and it executes every line of the class, so
     * the line and branch counters stay where they were and the coverage gate has nothing to
     * say. Every mutation of the arithmetic it runs therefore survives, and the mutation score
     * is the only thing that can tell.
     */
    @Test
    void runsTheCodeAndAssertsNothingAboutIt() {
        UnassertedControl.uncounted(1L);
        UnassertedControl.uncounted(-7L);
    }
}'
    assert_injected "the unasserted class" "${MUTATION_CONTROL}"
    assert_injected "the test that runs it and checks nothing" "${MUTATION_CONTROL_TEST}"

    assert_fails_matching "the mutation gate rejects a suite that kills too few mutations" \
        'Mutation score of [0-9]+ is below threshold of 80' \
        "${LOGS}/06-mutation-dirty.log" \
        -pl cometgui-domain clean test-compile org.pitest:pitest-maven:mutationCoverage
    assert_pit_survivors_were_covered \
        "the survivors were executed by a passing test, so they are not merely untested code" \
        "${LOGS}/06-mutation-dirty.log"
    assert_passes "the coverage gate accepts the very same defect, which is why R-TEST-02 exists" \
        "${LOGS}/06-mutation-coverage-blind.log" -pl cometgui-domain verify

    rm -f "${SANDBOX}/${MUTATION_CONTROL}" "${SANDBOX}/${MUTATION_CONTROL_TEST}"
    assert_removed "the unasserted class" "${MUTATION_CONTROL}"
    assert_removed "the test that runs it and checks nothing" "${MUTATION_CONTROL_TEST}"
    assert_passes "the mutation gate accepts the real test suite" \
        "${LOGS}/06-mutation-clean.log" \
        -pl cometgui-domain clean test-compile org.pitest:pitest-maven:mutationCoverage
}

control_census_picture() {
    banner "C  the census's picture: the whole sandbox, built once, from its pristine sources"
    # Controls 7 and 8 damage cometgui-domain and grade the evidence census in
    # scripts/build.sh, which reads EVERY module's target/.  For that verdict to
    # mean what it would mean in a real build, the other eleven modules must
    # carry exactly the evidence a real build would give them: compiled from
    # these sources, tested, measured, in this run.  Not the working tree's
    # target/ -- that is whatever the last build left, and it can be older
    # than the sources (it was, on 2026-11-05: five modules' jacoco.xml
    # predated the E12 repair's sources).  Not the sandbox as the controls
    # above left it either: they compiled injected classes into it and did not
    # clean.  So, once: every control above has restored what it damaged; prove
    # that, then build and test the whole sandbox, and require the census to
    # accept it.  That green census is the clean counterpart of 7 and 8.
    local module
    for module in "${ROOT}"/cometgui-*/; do
        module="$(basename -- "${module}")"
        cmp -s "${ROOT}/${module}/pom.xml" "${SANDBOX}/${module}/pom.xml" \
            || die "HARNESS ERROR: ${module}/pom.xml in the sandbox differs from the working tree before control C; a control above did not restore it."
        if [ -d "${ROOT}/${module}/src" ]; then
            diff -r -q "${ROOT}/${module}/src" "${SANDBOX}/${module}/src" >/dev/null \
                || die "HARNESS ERROR: ${module}/src in the sandbox differs from the working tree before control C; a control above did not restore it."
        fi
    done
    cmp -s "${ROOT}/pom.xml" "${SANDBOX}/pom.xml" \
        || die "HARNESS ERROR: the parent pom.xml in the sandbox differs from the working tree before control C."
    printf '   every module'"'"'s sources and POM in the sandbox are byte-identical to the working tree\n'

    assert_passes "the whole sandbox builds and tests green, once, from its pristine sources" \
        "${LOGS}/C-picture-verify.log" clean verify

    # How much real testing the picture rests on, from the reports themselves.
    local reports=0 tests=0 file count
    while IFS= read -r file; do
        reports=$((reports + 1))
        count="$(sed -n 's/.*<testsuite [^>]*tests="\([0-9]*\)".*/\1/p' "${file}" | head -1)"
        tests=$((tests + ${count:-0}))
    done < <(find "${SANDBOX}"/cometgui-*/target/surefire-reports -name 'TEST-*.xml' -type f 2>/dev/null)
    sizing "the picture's build ran ${tests} test(s) in ${reports} surefire report(s) across the reactor"
    if [ "${tests}" -gt 0 ]; then
        record_pass "the picture was built by running the tests: ${tests} in ${reports} report(s)"
    else
        record_fail "the picture's build reported no tests at all; its evidence measures nothing"
    fi

    assert_census_passes "scripts/build.sh's evidence census accepts the honestly built sandbox" \
        "${LOGS}/C-picture-census.log"
    assert_log_matches "and it graded cometgui-domain's population rather than skipping it" \
        "${LOGS}/C-picture-census.log" \
        '^   ok       cometgui-domain +[1-9][0-9]* compiled class\(es\), all [1-9][0-9]* in the sample$'

    # The shortcut is not a way round a real build: over the working tree it
    # refuses, whatever is in target/ there -- run from the repository and
    # from somewhere else, because the refusal must not depend on the working
    # directory.
    local rc=0 rc2 elsewhere
    bash "${ROOT}/scripts/build.sh" --gates-census-root "${ROOT}" >"${LOGS}/C-refuses-working-tree.log" 2>&1 || rc=$?
    rc2=0
    elsewhere="$(mktemp -d)"
    ( cd -- "${elsewhere}" && bash "${ROOT}/scripts/build.sh" --gates-census-root "${ROOT}" ) \
        >"${LOGS}/C-refuses-working-tree-elsewhere.log" 2>&1 || rc2=$?
    rmdir -- "${elsewhere}"
    if [ "${rc}" -ne 0 ] && grep -qF -- '--gates-census-root refuses the repository itself' "${LOGS}/C-refuses-working-tree.log" \
        && [ "${rc2}" -ne 0 ] && grep -qF -- '--gates-census-root refuses the repository itself' "${LOGS}/C-refuses-working-tree-elsewhere.log"; then
        record_pass "--gates-census-root refuses the working tree, run from it (exit ${rc}) and from ${elsewhere} (exit ${rc2})"
    else
        record_fail "--gates-census-root did not refuse the working tree from both directories (exit ${rc} from the repository, ${rc2} from elsewhere; logs: ${LOGS#"${ROOT}/"}/C-refuses-working-tree*.log)"
    fi
}

# assert_core_check_said <label> <log> <module> <expected words>
# What the coverage-check-core execution printed for ONE module, between its
# own "--- jacoco...:check (coverage-check-core) @ <module> ---" line and the
# next plugin's.  A plain search of the log is not enough: every module the
# -am reactor builds runs the same execution and prints the same words.
assert_core_check_said() {
    local label="$1" log="$2" module="$3" expected="$4" said
    said="$(awk -v header="(coverage-check-core) @ ${module} ---" '
        index($0, header) { inside = 1; next }
        inside && / --- / { exit }
        inside { print }' "${log}")"
    if printf '%s\n' "${said}" | grep -qF -- "${expected}"; then
        record_pass "${label}"
        printf '         %s\n' "$(printf '%s\n' "${said}" | grep -F -- "${expected}" | head -1 | cut -c1-160)"
    else
        record_fail "${label}: ${module}'s coverage-check-core did not say '${expected}' in ${log#"${ROOT}/"}"
    fi
}

control_core_logic_modules() {
    banner "9  coverage: cometgui-results and cometgui-workflow held to 90% line / 85% branch as core domain logic (D-017)"
    # D-017 (2026-11-12): the owner made both modules core domain logic, so the
    # BUNDLE rule control 4 proves on cometgui-domain is switched on in their
    # POMs.  Before that the rule was skipped there and any ratio passed.  This
    # control puts each module BETWEEN the old configuration and the new one:
    # an untested class sized from the module's own jacoco.xml (control C's,
    # this run's measurement of these sources) takes its line ratio to about
    # 0.875 -- under the 0.90 the raised rule requires and above the branch
    # bar, so the line counter alone is what fails -- and then requires
    #
    #   * the build to fail, naming the module, the counter and the ratio;
    #   * the same tree to pass with the module's switch put back as it was
    #     before D-017 (-Dcometgui.coverage.core.skip=true), so it is the
    #     raised bar, and nothing else, that refuses it;
    #   * the clean tree to pass once the class is gone.
    #
    # THE MEASUREMENT IS CONTROL C'S, NOT A NEW ONE.  Each run is `verify
    # -DskipTests` with -am (never -pl alone: siblings would resolve from the
    # stale jars in _build/m2repo): JaCoCo's report and check executions run
    # over C's jacoco.exec, written by the module's real test run, and over the
    # classes as they are now, so the injected class -- which no test reaches
    # whether the suite runs or not -- is in the population and uncovered.
    # Re-running the workflow module's suite (about 8 minutes) to re-measure
    # what C measured would prove nothing more.  A missing jacoco.exec cannot
    # turn this into a pass: JaCoCo then skips the check, and the red the
    # control requires does not appear.
    local module package path covered total lines
    for module in cometgui-results cometgui-workflow; do
        case "${module}" in
            cometgui-results) package=org.cometgui.results.d017control ;;
            cometgui-workflow) package=org.cometgui.workflow.d017control ;;
        esac
        path="${module}/src/main/java/$(printf '%s' "${package}" | tr '.' '/')/CoreLogicControl.java"
        read -r covered total <<<"$(python3 - "$(jacoco_report_of "${module}")" <<'PYTHON'
import sys
import xml.etree.ElementTree as ET

root = ET.parse(sys.argv[1]).getroot()
line = [c for c in root.findall("counter") if c.get("type") == "LINE"]
if not line:
    raise SystemExit("no bundle LINE counter in %s" % sys.argv[1])
covered, missed = int(line[0].get("covered")), int(line[0].get("missed"))
if covered <= 0:
    raise SystemExit("the bundle covers no lines in %s" % sys.argv[1])
print(covered, covered + missed)
PYTHON
)" || die "HARNESS ERROR: control 9 could not size its injection from ${module}'s jacoco.xml (see above). An injection of guessed size proves nothing."
        [ -n "${total}" ] || die "HARNESS ERROR: control 9 read no LINE counter for ${module}."
        [ $(( covered * 100 )) -ge $(( 90 * total )) ] \
            || die "HARNESS ERROR: ${module} covers ${covered} of ${total} lines, below 90% before anything is injected; control C should already have failed."
        lines="$(ratio_injection "${covered}" "${total}" 875)"
        sizing "${module} covers ${covered} of ${total} lines ($(( covered * 1000 / total ))/1000)." \
               "${lines} uncovered statements are injected, taking it to about $(( covered * 1000 / (total + lines) ))/1000: under the raised 0.90, and a ratio the module's old configuration (no rule) accepted."
        uncovered_class_source CoreLogicControl "${lines}" | write_generated_class "${path}" "${package}"
        assert_injected "an untested class in ${module}" "${path}"

        assert_fails_matching "the raised gate rejects ${module} at about 0.875 of its lines" \
            "Rule violated for bundle ${module}: lines covered ratio is 0\\.8[5-9][0-9]*, but expected minimum is 0\\.90" \
            "${LOGS}/09-${module}-dirty.log" -pl "${module}" -am verify -DskipTests
        assert_passes "the same tree passes with ${module}'s switch as it was before D-017" \
            "${LOGS}/09-${module}-old-switch.log" -pl "${module}" -am verify -DskipTests -Dcometgui.coverage.core.skip=true
        assert_core_check_said "because the rule is skipped there, as it was before D-017" \
            "${LOGS}/09-${module}-old-switch.log" "${module}" "Skipping JaCoCo execution because property jacoco.skip is set."

        rm -rf -- "${SANDBOX}/$(dirname -- "${path}")" \
            "${SANDBOX}/${module}/target/classes/$(printf '%s' "${package}" | tr '.' '/')"
        assert_removed "an untested class in ${module}" "${path}"

        # The switch itself: with it gone from the module's POM, the rule is
        # skipped and every build passes, so the evidence census must say so
        # (COVERAGE_GATED_PREFIXES in scripts/build.sh).  Before the clean run
        # below, which rebuilds the module's evidence after the POM is
        # restored, so no later control finds it STALE.
        python3 - "${SANDBOX}/${module}/pom.xml" <<'PYTHON'
import sys

path = sys.argv[1]
with open(path, encoding="utf-8") as handle:
    text = handle.read()
switch = "    <cometgui.coverage.core.skip>false</cometgui.coverage.core.skip>\n"
if text.count(switch) != 1:
    raise SystemExit("%s does not switch the core coverage gate on exactly once" % path)
with open(path, "w", encoding="utf-8") as handle:
    handle.write(text.replace(switch, "", 1))
PYTHON
        assert_modified "${module}'s core coverage switch removed" "${module}/pom.xml"
        assert_census_fails "scripts/build.sh's evidence census rejects ${module} with its core coverage switch removed" \
            "^   OFF      ${module} compiles org/cometgui/" \
            "${LOGS}/09-${module}-switch-off-census.log"
        restore_from_tree "${module}/pom.xml"

        assert_passes "${module} passes the raised gate once the class is gone" \
            "${LOGS}/09-${module}-clean.log" -pl "${module}" -am verify -DskipTests
        assert_core_check_said "and it was the raised rule that ran there over ${module}, not a skip" \
            "${LOGS}/09-${module}-clean.log" "${module}" "All coverage checks have been met."
    done
}

control_unmeasured_coverage() {
    banner "7  the vacuous pass JaCoCo offers for free: a module with no execution data"
    # This is the failure the brief calls the main risk of this unit, and it is
    # not hypothetical: switch the coverage agent off and jacoco:check reports
    # "Skipping JaCoCo execution due to missing execution data file", exits 0,
    # and the 90% / 85% rule is never evaluated at all.  No Maven goal can catch
    # that, because from Maven's point of view nothing went wrong.  The evidence
    # check in scripts/build.sh is what catches it, and this control is what
    # proves that check works.
    python3 - "${SANDBOX}/cometgui-domain/pom.xml" <<'PYTHON'
import sys

path = sys.argv[1]
with open(path, encoding="utf-8") as handle:
    text = handle.read()
marker = "  <properties>\n"
if marker not in text:
    raise SystemExit("could not find the properties block in cometgui-domain/pom.xml")
text = text.replace(marker, marker + "    <jacoco.skip>true</jacoco.skip>\n", 1)
with open(path, "w", encoding="utf-8") as handle:
    handle.write(text)
PYTHON
    assert_modified "unmeasured coverage" "cometgui-domain/pom.xml"

    # The shortcut must not read old evidence and pass.  The defect is in the
    # POM and the module has NOT been rebuilt: its target/ still holds control
    # C's clean jacoco.xml, which the census would read as "ok".  It must say
    # STALE instead -- the defect present and the evidence old is red.
    assert_census_fails "with the defect present and cometgui-domain not rebuilt, its old evidence is STALE, not read" \
        '^   STALE    cometgui-domain: cometgui-domain/pom\.xml is newer than$' \
        "${LOGS}/07-unmeasured-stale-census.log"

    assert_passes "mvn verify still exits 0 with no coverage data at all (the vacuous pass)" \
        "${LOGS}/07-unmeasured-verify.log" -pl cometgui-domain clean verify
    assert_log_contains "the 90% / 85% rule was never evaluated" \
        "${LOGS}/07-unmeasured-verify.log" \
        "Skipping JaCoCo execution due to missing execution data file"

    # The count in that diagnostic is the number of classes the module compiles,
    # which grows with the module; what must be true is that it named THIS
    # module, counted at least one class, and said no report existed for them.
    assert_census_fails "scripts/build.sh's evidence census rejects unmeasured coverage" \
        'MISSING  cometgui-domain: [1-9][0-9]* class\(es\) with code but no jacoco\.xml' \
        "${LOGS}/07-unmeasured-census.log"
    assert_census_counted "and for that reason alone: one evidence check failed" \
        "${LOGS}/07-unmeasured-census.log" 1

    restore_from_tree "cometgui-domain/pom.xml"
    # The clean counterpart of this control is control C's green census over
    # the same sandbox, and acceptance condition 1 itself: `bash
    # scripts/build.sh` in the working tree, which exits 0 (well over an hour
    # at Phase 14; it is not repeated here).
}

control_class_left_the_coverage_sample() {
    banner "8  the population, not the score: a class that quietly left the coverage sample"
    # THE ONE DEFECT SHAPE RE-RUNNING A GATE CANNOT CATCH.  Every other control
    # here injects something that makes a check go red.  This one injects
    # something that makes a check go GREEN over less code than it claims: a
    # class that compiles, is never scored, and is therefore absent from the
    # report rather than scored low.  An absent class does not drag an average
    # down -- it leaves the sample.  Re-running the gate reproduces the same
    # clean figure, so verification cannot find it; only auditing that the
    # sample was whole can.
    #
    # Found live on 2026-08-31: cometgui-provenance compiled 37 classes and
    # jacoco.xml held 36.  ManifestReader was carrying 79 NO_COVERAGE mutations
    # while the build reported "All coverage checks have been met".
    #
    # The injection is the quiet form the project forbids by name -- an
    # <excludes> added to make a report smaller.  Note what must happen: `mvn
    # verify` must still PASS, because the excluded class is fully covered and
    # removing it changes no ratio.  That is the whole point.  The census in
    # scripts/build.sh is the only thing standing between that green build and a
    # meaningless coverage figure.
    python3 - "${SANDBOX}/cometgui-domain/pom.xml" <<'PYTHON'
import sys

path = sys.argv[1]
with open(path, encoding="utf-8") as handle:
    text = handle.read()
marker = "  </properties>\n"
if marker not in text:
    raise SystemExit("could not find the end of the properties block in cometgui-domain/pom.xml")
injected = marker + """
  <build>
    <plugins>
      <plugin>
        <groupId>org.jacoco</groupId>
        <artifactId>jacoco-maven-plugin</artifactId>
        <executions>
          <execution>
            <id>coverage-report</id>
            <configuration>
              <excludes>
                <exclude>**/secrets/SecretRegistry.class</exclude>
              </excludes>
            </configuration>
          </execution>
        </executions>
      </plugin>
    </plugins>
  </build>
"""
text = text.replace(marker, injected, 1)
with open(path, "w", encoding="utf-8") as handle:
    handle.write(text)
PYTHON
    assert_modified "a class excluded from the coverage report" "cometgui-domain/pom.xml"

    # First half: the build the exclusion was written to fool really is fooled.
    # If this ever stops passing, the control is no longer testing what it says.
    assert_passes "mvn verify still exits 0 with the class gone from the report" \
        "${LOGS}/08-left-sample-verify.log" -pl cometgui-domain clean verify
    assert_log_contains "and the coverage rule still reports itself satisfied" \
        "${LOGS}/08-left-sample-verify.log" \
        "All coverage checks have been met"

    # Second half: the census names the class, by name, and fails the build.
    assert_census_fails "scripts/build.sh's evidence census rejects the incomplete population" \
        'ABSENT   cometgui-domain: compiled, but missing from jacoco\.xml' \
        "${LOGS}/08-left-sample-census.log"
    # ANCHORED, and the anchors are the point.  A plain substring search for the
    # class name passes on "[INFO] Running org.cometgui.domain.secrets.
    # SecretRegistryTest", which surefire prints on every build -- so the
    # assertion would hold even if the census named nothing at all.  It did
    # exactly that when this control was first written.  The census prints the
    # absent class indented on a line of its own, so match that and nothing
    # else: leading whitespace, the exact name, end of line.
    assert_log_matches "and it names the class that left the sample, on the census's own line" \
        "${LOGS}/08-left-sample-census.log" \
        '^ +org\.cometgui\.domain\.secrets\.SecretRegistry$'
    assert_census_counted "and for that reason alone: one evidence check failed" \
        "${LOGS}/08-left-sample-census.log" 1

    # The shortcut must not let missing or old evidence ELSEWHERE pass, or hide
    # the defect.  With the defect still in place: first a module that was
    # never built (its target/ moved aside -- the census alone would call it
    # inert), then one whose evidence predates a source beside it.  Each must be
    # reported, and the domain's defect with it.
    local other="cometgui-results" other_source
    mv -- "${SANDBOX}/${other}/target" "${SANDBOX}/${other}/target.aside"
    [ ! -e "${SANDBOX}/${other}/target" ] \
        || die "HARNESS ERROR: ${other}/target is still in the sandbox; the control would test nothing."
    assert_census_fails "a module with sources and no build is NO EVIDENCE, not inert" \
        "^   NO EVIDENCE ${other}: main sources but no compiled classes under target/;\$" \
        "${LOGS}/08-never-built-census.log"
    assert_log_matches "and the domain's defect is still reported beside it" \
        "${LOGS}/08-never-built-census.log" '^ +org\.cometgui\.domain\.secrets\.SecretRegistry$'
    mv -- "${SANDBOX}/${other}/target.aside" "${SANDBOX}/${other}/target"

    other_source="$(find "${SANDBOX}/${other}/src/main/java" -name '*.java' -type f | LC_ALL=C sort | head -1)"
    [ -n "${other_source}" ] || die "HARNESS ERROR: ${other} has no main source to make newer than its evidence."
    touch -- "${other_source}"
    [ "${other_source}" -nt "${SANDBOX}/${other}/target/site/jacoco/jacoco.xml" ] \
        || die "HARNESS ERROR: ${other_source#"${SANDBOX}/"} is not newer than its module's jacoco.xml; the control would test nothing."
    printf '   touched  %s (now newer than %s/target/site/jacoco/jacoco.xml)\n' "${other_source#"${SANDBOX}/"}" "${other}"
    assert_census_fails "a module whose evidence predates its sources is STALE, not read" \
        "^   STALE    ${other}: ${other_source#"${SANDBOX}/"} is newer than\$" \
        "${LOGS}/08-old-evidence-census.log"
    assert_log_matches "and the domain's defect is still reported beside it" \
        "${LOGS}/08-old-evidence-census.log" '^ +org\.cometgui\.domain\.secrets\.SecretRegistry$'

    restore_from_tree "cometgui-domain/pom.xml"
}

control_mutation_grading() {
    banner "M  the mutation gate as the owner decided it: per package (D-015), TIMED_OUT detected (D-014)"
    # PIT's own mutationThreshold, and scripts/build.sh until Phase 15, graded
    # a MODULE.  D-015 (2026-11-05): every critical package on its own, >= 80%,
    # and a critical package with no mutations is a failure.  D-014: a
    # TIMED_OUT mutant is detected, and named.  Each part below injects the
    # defect only that rule can see, runs real PIT over cometgui-domain in the
    # sandbox -- no mutations.xml here is constructed or edited by hand -- and
    # grades the report with scripts/build.sh's own grading (grading_run).
    # Every PIT run below is ALSO required to pass PIT's own module-wide
    # threshold, which is what proves the per-package rule is the only thing
    # that sees the defect.
    local pit_args=(-pl cometgui-domain clean test-compile org.pitest:pitest-maven:mutationCoverage)

    # ---- M1: a package below 80% inside a module above it ------------------
    # SIZED FROM THE PRISTINE MODULE (control 0's report), like control 6: the
    # injected package must score 0% while the module stays comfortably above
    # 80%, so the survivors it adds must stay well under what would pull the
    # module down.  With D detected of T, the module stays at or above 80% for
    # up to D*100/80 - T survivors; half of that is injected.
    local detected total room survivors statements
    read -r detected total <<<"$(pit_detected_total "${BASELINE_PIT_REPORT}")" \
        || die "HARNESS ERROR: control M could not size its injection from cometgui-domain's PIT report (see above). An injection of guessed size proves nothing."
    [ -n "${total}" ] || die "HARNESS ERROR: control M read no mutation count from ${BASELINE_PIT_REPORT#"${ROOT}/"}."
    room=$(( detected * 100 / 80 - total ))
    [ "${room}" -ge 12 ] \
        || die "HARNESS ERROR: cometgui-domain detects ${detected} of ${total} mutations, which leaves room for only ${room} survivors before the MODULE falls below 80%; a weak package cannot be hidden inside it, so this control cannot be built here."
    survivors=$(( room / 2 ))
    statements=$(( survivors - 1 ))
    sizing "cometgui-domain detects ${detected} of ${total} mutations; the module stays at or above 80% for up to ${room} more survivors." \
           "A new package of ${statements} mutable statements (${survivors} mutations, every one surviving) is injected: the package at 0%, the module at about $(( detected * 100 / (total + survivors) ))%."
    uncovered_class_source WeakPackageControl "${statements}" \
        | write_generated_class "${WEAK_PACKAGE_CONTROL}" org.cometgui.domain.weakpackagecontrol
    write_class "${WEAK_PACKAGE_CONTROL_TEST}" 'package org.cometgui.domain.weakpackagecontrol;

import org.junit.jupiter.api.Test;

/** Temporary test written by scripts/verify-test-gates.sh. Never committed. */
class WeakPackageControlTest {

    /** Runs every statement of {@link WeakPackageControl} and checks nothing it computed. */
    @Test
    void runsTheCodeAndAssertsNothingAboutIt() {
        WeakPackageControl.uncounted(3L);
    }
}'
    assert_injected "a weak package" "${WEAK_PACKAGE_CONTROL}"
    assert_injected "the weak package's test" "${WEAK_PACKAGE_CONTROL_TEST}"

    assert_passes "PIT's own module-wide threshold accepts a module hiding a package at 0%" \
        "${LOGS}/M1-weak-package-pit.log" "${pit_args[@]}"
    assert_grading_fails "scripts/build.sh's per-package grading rejects it, naming the package" \
        '^   BELOW    org\.cometgui\.domain\.weakpackagecontrol +0/[1-9][0-9]* +0\.0% ' \
        "${LOGS}/M1-weak-package-grading.log"
    assert_grading_counted "and for that reason alone: one mutation-gate check failed" \
        "${LOGS}/M1-weak-package-grading.log" 1
    assert_log_matches "while the module-wide figure, printed beside it, is above 80% and grades nothing" \
        "${LOGS}/M1-weak-package-grading.log" \
        '^   module   cometgui-domain +[0-9]+/[0-9]+ +detected = +(8[0-9]|9[0-9]|100)\.[0-9]% .*not graded$'
    rm -rf -- "${SANDBOX}/$(dirname -- "${WEAK_PACKAGE_CONTROL}")" "${SANDBOX}/$(dirname -- "${WEAK_PACKAGE_CONTROL_TEST}")"
    assert_removed "a weak package" "${WEAK_PACKAGE_CONTROL}"
    assert_removed "the weak package's test" "${WEAK_PACKAGE_CONTROL_TEST}"

    # ---- M2: a TIMED_OUT mutant is detected, and named ---------------------
    # A REAL timeout, not an edited report.  StepCounter.stepsTo walks a long
    # from 0 up to its target.  PIT's math mutant of "position + 1" walks it
    # DOWN instead, so the loop runs for 2^64 steps: PIT stops it at its time
    # limit and reports TIMED_OUT.  The test kills each of the other three
    # mutants (the negated condition, "steps - 1", "return 0").  So the package
    # holds 3 KILLED and 1 TIMED_OUT: 75% read as KILLED alone -- below the
    # threshold, which is how build.sh read it before D-014 -- and 100% read
    # as PIT and the owner read it.
    write_class "${TIMED_OUT_CONTROL}" 'package org.cometgui.domain.timedoutcontrol;

/** Temporary class written by scripts/verify-test-gates.sh. Never committed. */
public final class StepCounter {

    private StepCounter() {}

    /**
     * Counts the steps from zero to a target, one at a time.
     *
     * @param target a positive number of steps
     * @return how many steps it took
     */
    public static long stepsTo(long target) {
        long position = 0;
        long steps = 0;
        while (position != target) {
            position = position + 1;
            steps = steps + 1;
        }
        return steps;
    }
}'
    write_class "${TIMED_OUT_CONTROL_TEST}" 'package org.cometgui.domain.timedoutcontrol;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Temporary test written by scripts/verify-test-gates.sh. Never committed. */
class StepCounterTest {

    @Test
    void countsEveryStep() {
        assertEquals(3L, StepCounter.stepsTo(3L));
    }
}'
    assert_injected "a class whose mutant never finishes" "${TIMED_OUT_CONTROL}"
    assert_injected "its test" "${TIMED_OUT_CONTROL_TEST}"

    assert_passes "PIT runs the module with a mutant that never finishes" \
        "${LOGS}/M2-timed-out-pit.log" "${pit_args[@]}"
    assert_grading_passes "scripts/build.sh's grading accepts a package whose only non-KILLED mutant TIMED_OUT" \
        "${LOGS}/M2-timed-out-grading.log"
    assert_log_matches "and names that mutant as TIMED_OUT: class, method, line, mutator" \
        "${LOGS}/M2-timed-out-grading.log" \
        '^   TIMED_OUT org\.cometgui\.domain\.timedoutcontrol\.StepCounter\.stepsTo line [0-9]+ MathMutator$'
    # The package must be one that KILLED alone would fail: otherwise "it
    # passed" proves nothing about how TIMED_OUT was read.
    local line killed timed_out_count all
    line="$(grep -E '^   PASS     org\.cometgui\.domain\.timedoutcontrol ' "${LOGS}/M2-timed-out-grading.log" | head -1 || true)"
    if [[ "${line}" =~ \ ([0-9]+)/([0-9]+)\ +[0-9.]+%\ +([0-9]+)\ /\ ([0-9]+)\ / ]]; then
        all="${BASH_REMATCH[2]}"
        killed="${BASH_REMATCH[3]}"
        timed_out_count="${BASH_REMATCH[4]}"
        if [ "${BASH_REMATCH[1]}" -eq "${all}" ] && [ "${timed_out_count}" -ge 1 ] \
            && [ $(( killed * 100 )) -lt $(( 80 * all )) ]; then
            record_pass "the package PASSES at ${BASH_REMATCH[1]}/${all} only because its ${timed_out_count} TIMED_OUT mutant(s) count: KILLED alone is ${killed}/${all}, below 80%"
            printf '         %s\n' "$(printf '%s' "${line}" | cut -c1-160)"
        else
            record_fail "the timed-out package's numbers do not make the point: ${line} (all mutants detected, at least one TIMED_OUT, and KILLED alone below 80% are all required)"
        fi
    else
        record_fail "no PASS line for org.cometgui.domain.timedoutcontrol in ${LOGS#"${ROOT}/"}/M2-timed-out-grading.log"
    fi
    rm -rf -- "${SANDBOX}/$(dirname -- "${TIMED_OUT_CONTROL}")" "${SANDBOX}/$(dirname -- "${TIMED_OUT_CONTROL_TEST}")"
    assert_removed "a class whose mutant never finishes" "${TIMED_OUT_CONTROL}"
    assert_removed "its test" "${TIMED_OUT_CONTROL_TEST}"

    # ---- M3: a targetClasses entry that yields no mutation anywhere ---------
    # The other level of "no mutations is a failure": an entry in the parent
    # POM's targetClasses that matches nothing.  Graded first WITHOUT re-running
    # PIT: the report now predates the parent POM, and must be STALE rather
    # than read.
    python3 - "${SANDBOX}/pom.xml" <<'PYTHON'
import sys

path = sys.argv[1]
with open(path, encoding="utf-8") as handle:
    text = handle.read()
anchor = "<param>org.cometgui.domain.*</param>\n"
if text.count(anchor) != 1:
    raise SystemExit("the parent pom.xml does not hold exactly one org.cometgui.domain.* target")
text = text.replace(anchor, anchor + "              <param>org.cometgui.domain.nosuchcontrolpackage.*</param>\n", 1)
with open(path, "w", encoding="utf-8") as handle:
    handle.write(text)
PYTHON
    assert_modified "a target that matches nothing" "pom.xml"
    assert_grading_fails "with the parent POM changed and PIT not re-run, the report is STALE, not read" \
        '^   STALE    cometgui-domain: pom\.xml is newer than$' \
        "${LOGS}/M3-empty-target-stale-grading.log"
    assert_passes "PIT's own module-wide threshold accepts a target entry that matches nothing" \
        "${LOGS}/M3-empty-target-pit.log" "${pit_args[@]}"
    assert_grading_fails "scripts/build.sh's grading rejects a targetClasses entry with no mutation anywhere" \
        '^   EMPTY    org\.cometgui\.domain\.nosuchcontrolpackage\.\*: a targetClasses entry with no mutation anywhere' \
        "${LOGS}/M3-empty-target-grading.log"
    assert_grading_counted "and for that reason alone: one mutation-gate check failed" \
        "${LOGS}/M3-empty-target-grading.log" 1
    restore_from_tree "pom.xml"

    # ---- M4: a critical package with code and no mutations -----------------
    # The quiet form: the package is excluded from PIT in the module's POM.
    # Its tests still run and pass, PIT's module threshold is met over what is
    # left, and before D-015 nothing said a critical package had left the
    # sample -- the mutation-testing twin of control 8.
    python3 - "${SANDBOX}/cometgui-domain/pom.xml" <<'PYTHON'
import sys

path = sys.argv[1]
with open(path, encoding="utf-8") as handle:
    text = handle.read()
marker = "  </properties>\n"
if marker not in text or "<build>" in text:
    raise SystemExit("cometgui-domain/pom.xml is not shaped as control M expects (one properties block, no build block)")
injected = marker + """
  <build>
    <plugins>
      <plugin>
        <groupId>org.pitest</groupId>
        <artifactId>pitest-maven</artifactId>
        <configuration>
          <excludedClasses>
            <param>org.cometgui.domain.secrets.*</param>
          </excludedClasses>
        </configuration>
      </plugin>
    </plugins>
  </build>
"""
with open(path, "w", encoding="utf-8") as handle:
    handle.write(text.replace(marker, injected, 1))
PYTHON
    assert_modified "a critical package excluded from PIT" "cometgui-domain/pom.xml"
    assert_passes "PIT's own module-wide threshold accepts a module with a critical package excluded" \
        "${LOGS}/M4-no-mutations-pit.log" "${pit_args[@]}"
    assert_grading_fails "scripts/build.sh's grading rejects a critical package with code and no mutations" \
        '^   NO MUTATIONS org\.cometgui\.domain\.secrets \(cometgui-domain\): [1-9][0-9]* class\(es\) with code' \
        "${LOGS}/M4-no-mutations-grading.log"
    assert_grading_counted "and for that reason alone: one mutation-gate check failed" \
        "${LOGS}/M4-no-mutations-grading.log" 1
    restore_from_tree "cometgui-domain/pom.xml"

    # ---- the clean counterpart of all four ---------------------------------
    assert_passes "PIT over the restored module" "${LOGS}/M-clean-pit.log" "${pit_args[@]}"
    assert_grading_passes "scripts/build.sh's grading accepts the pristine module" "${LOGS}/M-clean-grading.log"
    assert_log_matches "and graded every one of its packages, each at or above 80%" \
        "${LOGS}/M-clean-grading.log" '^   ([1-9][0-9]*) package\(s\) graded, \1 at or above 80%, 0 below$'

    # And it is no way round a real build: over the working tree it refuses,
    # from the repository and from elsewhere.
    local rc=0 rc2=0 elsewhere
    bash "${ROOT}/scripts/build.sh" --gates-pit-root "${ROOT}" >"${LOGS}/M-refuses-working-tree.log" 2>&1 || rc=$?
    elsewhere="$(mktemp -d)"
    ( cd -- "${elsewhere}" && bash "${ROOT}/scripts/build.sh" --gates-pit-root "${ROOT}" ) \
        >"${LOGS}/M-refuses-working-tree-elsewhere.log" 2>&1 || rc2=$?
    rmdir -- "${elsewhere}"
    if [ "${rc}" -ne 0 ] && grep -qF -- '--gates-pit-root refuses the repository itself' "${LOGS}/M-refuses-working-tree.log" \
        && [ "${rc2}" -ne 0 ] && grep -qF -- '--gates-pit-root refuses the repository itself' "${LOGS}/M-refuses-working-tree-elsewhere.log"; then
        record_pass "--gates-pit-root refuses the working tree, run from it (exit ${rc}) and from ${elsewhere} (exit ${rc2})"
    else
        record_fail "--gates-pit-root did not refuse the working tree from both directories (exit ${rc} from the repository, ${rc2} from elsewhere; logs: ${LOGS#"${ROOT}/"}/M-refuses-working-tree*.log)"
    fi
}

control_harness_self_test() {
    banner "S  the harness itself: an un-injected control must be a harness failure"
    # Every control above calls assert_injected or assert_modified before it
    # grades anything.  This proves those calls are not decoration: with the
    # defect deliberately not written, the harness must abort rather than run a
    # Maven command that would pass and be recorded as a control passing.
    rm -f "${SANDBOX}/${DOMAIN_PKG}/NegativeControl.java"
    local out rc=0
    out="$(assert_injected "deliberately un-injected" "${DOMAIN_PKG}/NegativeControl.java" 2>&1)" \
        || rc=$?
    if [ "${rc}" -ne 0 ] && printf '%s' "${out}" | grep -q 'HARNESS ERROR'; then
        record_pass "the harness refuses to grade a control whose defect never reached the sandbox"
        printf '         %s\n' "$(printf '%s' "${out}" | grep 'HARNESS ERROR' | cut -c1-160)"
    else
        record_fail "the harness accepted a control with no injected defect (exit ${rc}): ${out}"
    fi

    # The same for a defect injected by editing rather than by adding: an
    # unchanged file must be rejected as well as a missing one.
    rc=0
    out="$(assert_modified "deliberately unmodified" "${DOMAIN_TEST}" 2>&1)" || rc=$?
    if [ "${rc}" -ne 0 ] && printf '%s' "${out}" | grep -q 'HARNESS ERROR'; then
        record_pass "the harness refuses to grade an edit control whose file is unchanged"
        printf '         %s\n' "$(printf '%s' "${out}" | grep 'HARNESS ERROR' | cut -c1-160)"
    else
        record_fail "the harness accepted an unmodified edit control (exit ${rc}): ${out}"
    fi
}

# ----------------------------------------------------------- preconditions --
# Everything the run needs before it builds anything, checked here rather than
# discovered as test failures inside a sandbox build -- which is how a missing
# scratch input presented the first time, and cost a diagnosis.  Each failure
# is a FATAL naming the path and how to refill it.  --preflight runs this alone.
preflight() {
    [ -f "${ROOT}/tools/env.sh" ] || die "tools/env.sh is missing; run bash scripts/build.sh first."
    # shellcheck disable=SC1091
    . "${ROOT}/tools/env.sh"
    command -v mvn >/dev/null || die "mvn is not on PATH after sourcing tools/env.sh."
    [ -d "${M2REPO}" ] || die "${M2REPO#"${ROOT}/"} does not exist; run bash scripts/build.sh first."
    # Two HOST programs the real-PDV tests need (Phase 11): ProjectXvfb, in
    # cometgui-tools and cometgui-app, compiles the xkbcomp path shim with gcc
    # and caps the project-local Xvfb with timeout, finding both on PATH --
    # this PATH, the one the sandbox build inherits -- and the tests fail
    # rather than skip without them.  Nothing installs either: the project puts
    # nothing on the host, so a host without them is told so and stops here.
    # gcc is not merely looked for: the shim is compiled, as the tests compile
    # it, because a gcc that cannot link a shared object is as missing as none.
    command -v timeout >/dev/null \
        || die "no timeout on PATH (${PATH}). The real-PDV tests (ProjectXvfb in cometgui-tools) cap the project-local Xvfb with it and fail rather than skip without it, so the sandbox build would die before any control ran. It is GNU coreutils' /usr/bin/timeout on every supported Linux; the project installs nothing on the host, so put a PATH that includes it in front of this script, or have the host's administrator install coreutils."
    command -v gcc >/dev/null \
        || die "no gcc on PATH (${PATH}). The real-PDV tests (ProjectXvfb in cometgui-tools and cometgui-app) compile scripts/feasibility/gui-spike/xkbcomp-path-shim.c with it and fail rather than skip without it, so the sandbox build would die before any control ran. The project installs nothing on the host: put a PATH that includes the host's gcc in front of this script, or have the host's administrator install gcc (Debian: the gcc package)."
    local shim_dir="${ROOT}/_build/test-gate-preflight"
    mkdir -p -- "${shim_dir}"
    rm -f -- "${shim_dir}/xkbcomp-path-shim.so"
    gcc -shared -fPIC -O1 -o "${shim_dir}/xkbcomp-path-shim.so" \
        "${ROOT}/scripts/feasibility/gui-spike/xkbcomp-path-shim.c" >"${shim_dir}/gcc.log" 2>&1 \
        && [ -s "${shim_dir}/xkbcomp-path-shim.so" ] \
        || die "gcc ($(command -v gcc)) is on PATH but did not build the xkbcomp path shim the real-PDV tests compile (see ${shim_dir#"${ROOT}/"}/gcc.log), so those tests would fail inside the sandbox build. Repair the host's gcc and binutils; the project installs nothing on the host."
    # Checked here rather than discovered as 13 test failures inside a sandbox
    # build, which is how it presented the first time and cost a diagnosis.
    [ -d "${ROOT}/scratch/phase05/artefacts" ] \
        || die "scratch/phase05/artefacts does not exist. Phase 05's extraction and install suites read the real upstream bytes from there and fail rather than skip without them, so controls 7 and 8 would die in the build stage instead of proving the census. The mirror is gitignored; refill it by fetching each artefact from the URL in manifests/tools.json and verifying its SHA-256 before use."
    # The same for Phase 06's mirror: cometgui-params-comet's migration tests
    # (MigrationFixtureRealBinaryTest) run the real Comet 2024.01.0 binary from
    # scratch/phase06/artefacts, which is NOT in manifests/tools.json, and fail
    # rather than skip without it -- so the sandbox build would die there too.
    [ -d "${ROOT}/scratch/phase06/artefacts" ] \
        || die "scratch/phase06/artefacts does not exist. cometgui-params-comet's migration tests run the real Comet 2024.01.0 binary from there and fail rather than skip without it, so the sandbox build would die before any control ran. The mirror is gitignored; refill it as docs/developer/comet_parameter_schema.rst (The migration fixture: Comet 2024.01.0) describes, checking the SHA-256 pinned in MigrationFixtures.ROW."
    # And for the local spectra (D-006: never committed): the validation
    # corpus's real-binary test (ValidationCorpusRealBinaryTest, Comet 2026.03.0
    # intake unit 4) searches them with both Comet releases and fails rather
    # than skips without them.  Its database is a cut of the committed fixture
    # FASTA since Phase 16 unit 5a (fixtures/, copied into the sandbox), and
    # every real-binary test reads the two spectrum files from the test
    # fixture directory fetch-fixture.sh makes since unit 5e.  Nothing reads
    # the whole proteome.
    local spectrum
    for spectrum in 20100614_Velos1_TaGe_SA_K562_3.mzML 20100614_Velos1_TaGe_SA_K562_4.mzML; do
        [ -f "${ROOT}/scratch/fixture-ci/${spectrum}" ] \
            || die "scratch/fixture-ci/${spectrum} does not exist. cometgui-params-comet's validation-corpus test searches the Crux K562 mzML from the test fixture directory with the real Comet binaries, and the tools', the workflow's and the application's real-binary tests read both spectrum files from there, and they fail rather than skip without them, so the sandbox build would die before any control ran. The spectra are gitignored (D-006); make the directory with bash scripts/fixtures/fetch-fixture.sh, which fetches them by checksum (docs/developer/test_fixtures.rst, What the fixture is)."
    done
    # Phase 10's large results fixture (P10-2): LargeFixture and the results
    # suites in cometgui-results, cometgui-ui and cometgui-app read it and fail
    # rather than skip when it is missing or changed -- so the sandbox build
    # would die with a pile of results failures instead of grading anything.
    # Existence is not enough: a fixture regenerated with other arguments is
    # present and wrong, so each file is held to the SHA-256 pinned in
    # LargeFixture.java, read from there so the pin lives in one place.
    local large="scratch/phase10/large"
    local large_pins="cometgui-results/src/test/java/org/cometgui/results/testing/LargeFixture.java"
    local large_remake="Regenerate it from the repository root with python3 scripts/fixtures/large-results-fixture.py (about 15 s; the defaults reproduce the pinned bytes), as docs/developer/results_model.rst describes."
    [ -d "${ROOT}/${large}" ] \
        || die "${large} does not exist. Phase 10's results suites read the large synthetic results fixture from there and fail rather than skip without it, so the sandbox build would die before any control ran. ${large_remake}"
    [ -f "${ROOT}/${large_pins}" ] \
        || die "HARNESS ERROR: ${large_pins} is missing, so the large fixture's pinned SHA-256s cannot be read."
    local file constant pinned actual
    for file in psms.tsv:PSMS_SHA256 peptides.tsv:PEPTIDES_SHA256 manifest.json:MANIFEST_SHA256; do
        constant="${file#*:}"
        file="${file%%:*}"
        pinned="$(grep -A1 "static final String ${constant} =" "${ROOT}/${large_pins}" \
            | grep -oE '"[0-9a-f]{64}"' | tr -d '"' || true)"
        [ "${#pinned}" -eq 64 ] \
            || die "HARNESS ERROR: no 64-hex-digit ${constant} could be read from ${large_pins}; the pin moved or changed shape."
        [ -f "${ROOT}/${large}/${file}" ] \
            || die "${large}/${file} does not exist. Phase 10's results suites read it and fail rather than skip without it. ${large_remake}"
        actual="$(sha256sum -- "${ROOT}/${large}/${file}" | cut -d' ' -f1)"
        [ "${actual}" = "${pinned}" ] \
            || die "${large}/${file} has SHA-256 ${actual}, not the ${pinned} pinned as ${constant} in ${large_pins}. A fixture made with other arguments, or damaged, would fail the results suites inside the sandbox build. ${large_remake}"
    done
    # Phase 00's search outputs, made by scripts/feasibility/run_scientific_path.sh
    # and gitignored (derived from spectra, D-006).  EVERY file a test reads
    # there, by name, found from the tests themselves (Phase 16 unit 7a; until
    # then only percolator-3.07.1's five tables were checked, though the tests
    # read comet/, limelight/, corrupt/, decoy-chain/ and percolator-3.09/
    # too).  docs/developer/test_fixtures.rst lists the 34 classes that fail,
    # and none that skips, without them.  Existence only: each test holds its
    # file to its own pinned digest, and a remade directory matches the
    # tables' pins but not the XML files' (that page, "What is reproducible").
    # A test that starts reading another file there adds it here.
    local sp="scratch/scientific-path"
    local sp_remake="Make the directory again with bash scripts/feasibility/run_scientific_path.sh (Phase 00; see docs/feasibility/scientific-path.rst and docs/developer/test_fixtures.rst)."
    [ -d "${ROOT}/${sp}" ] \
        || die "${sp} does not exist. Phase 00's search outputs are read from there by 34 test classes in cometgui-tools, cometgui-results, cometgui-ui, cometgui-workflow and cometgui-app, which fail rather than skip without them, so the sandbox build would die before any control ran. ${sp_remake}"
    local -a sp_files=(
        comet/comet.params
        comet/20100614_Velos1_TaGe_SA_K562_3.pep.xml
        comet/20100614_Velos1_TaGe_SA_K562_4.pep.xml
        percolator-3.07.1/psms.target.txt
        percolator-3.07.1/psms.decoy.txt
        percolator-3.07.1/peptides.target.txt
        percolator-3.07.1/peptides.decoy.txt
        percolator-3.07.1/weights.txt
        percolator-3.07.1/percolator.pout.xml
        percolator-3.09/psms.target.txt
        percolator-3.09/psms.decoy.txt
        percolator-3.09/peptides.target.txt
        percolator-3.09/peptides.decoy.txt
        percolator-3.09/weights.txt
        limelight/limelight.xml
        corrupt/bogus-element.xml
        corrupt/missing-attribute.xml
        corrupt/truncated.xml
        decoy-chain/withZ.pout.xml
        decoy-chain/concat.pout.xml
        decoy-chain/concat_target_decoy.fasta
        decoy-chain/comet/comet.params
        decoy-chain/comet/20100614_Velos1_TaGe_SA_K562_3.pep.xml
        decoy-chain/comet/20100614_Velos1_TaGe_SA_K562_4.pep.xml
    )
    local readers
    for file in "${sp_files[@]}"; do
        case "${file}" in
            comet/*) readers="cometgui-tools' K562Run and LimelightFixtures (the PDV, pepXML and Limelight converter tests) and cometgui-workflow's PdvMzTabsFidelityTest read it" ;;
            percolator-3.07.1/percolator.pout.xml) readers="cometgui-tools' LimelightFixtures (the Limelight converter and judge tests) reads it" ;;
            percolator-3.07.1/*) readers="cometgui-results' RealK562, cometgui-ui's ResultsFixtures, cometgui-app's K562Outputs, cometgui-tools' K562Run and cometgui-workflow's PdvMzTabsFidelityTest read it" ;;
            percolator-3.09/*) readers="cometgui-results' RealK562 (the results and export suites) reads it" ;;
            limelight/*) readers="cometgui-tools' and cometgui-workflow's LimelightFixtures and cometgui-app's ProjectLimelightUploadPortTest read it" ;;
            corrupt/*) readers="cometgui-tools' LimelightFixtures (LimelightXmlJudgeTest) and cometgui-workflow's LimelightUploadsTest read it" ;;
            decoy-chain/*) readers="cometgui-tools' LimelightFixtures (the concatenated-decoy converter tests) reads it" ;;
            *) die "HARNESS ERROR: no reader is recorded for ${sp}/${file}." ;;
        esac
        [ -f "${ROOT}/${sp}/${file}" ] \
            || die "${sp}/${file} does not exist. ${readers}, and those tests fail rather than skip without it, so the sandbox build would die before any control ran. ${sp_remake}"
    done
    # The pinned Limelight importer JAR (Phase 12 unit 1): cometgui-tools'
    # FakeLimelightServerTest runs the REAL importer against the loopback fake
    # to prove the fake credible, and fails rather than skips without it.  Held
    # to the SHA-256 that test pins, read from there so the pin lives in one
    # place -- a different JAR is present and wrong.
    local importer="scratch/limelight-upload-spike/artefacts/v8.3.1__limelightSubmitImport.jar"
    local importer_pins="cometgui-tools/src/test/java/org/cometgui/tools/limelight/FakeLimelightServerTest.java"
    local importer_refill="Refill it with . tools/env.sh && python3 scripts/spikes/limelight_upload_spike.py --only artefacts, which fetches it once from the limelight-core v8.3.1 GitHub release and refuses a JAR whose SHA-256 differs from the pin, as docs/developer/limelight_upload_spike.rst describes."
    [ -f "${ROOT}/${importer_pins}" ] \
        || die "HARNESS ERROR: ${importer_pins} is missing, so the importer JAR's pinned SHA-256 cannot be read."
    pinned="$(grep -A1 "static final String IMPORTER_SHA256 =" "${ROOT}/${importer_pins}" \
        | grep -oE '"[0-9a-f]{64}"' | tr -d '"' || true)"
    [ "${#pinned}" -eq 64 ] \
        || die "HARNESS ERROR: no 64-hex-digit IMPORTER_SHA256 could be read from ${importer_pins}; the pin moved or changed shape."
    [ -f "${ROOT}/${importer}" ] \
        || die "${importer} does not exist. cometgui-tools' FakeLimelightServerTest runs the real Limelight importer from there and fails rather than skips without it, so the sandbox build would die before any control ran. ${importer_refill}"
    actual="$(sha256sum -- "${ROOT}/${importer}" | cut -d' ' -f1)"
    [ "${actual}" = "${pinned}" ] \
        || die "${importer} has SHA-256 ${actual}, not the ${pinned} pinned as IMPORTER_SHA256 in ${importer_pins}. A different or damaged JAR would fail FakeLimelightServerTest inside the sandbox build. Delete it, then: ${importer_refill}"
    bash "${ROOT}/scripts/fetch-fontstack.sh" --verify >/dev/null \
        || die "the font stack is missing; run bash scripts/fetch-fontstack.sh first."
}

# -------------------------------------------------------------------- main --
main() {
    PREFLIGHT_ONLY=0
    CENSUS_ONLY=0
    MUTATION_ONLY=0
    case "${1:-}" in
        -h|--help) usage; exit 0 ;;
        --preflight) PREFLIGHT_ONLY=1 ;;
        --census-only) CENSUS_ONLY=1 ;;
        --mutation-only) MUTATION_ONLY=1 ;;
        "") ;;
        *) usage >&2; die "unknown option: $1" ;;
    esac

    cd -- "${ROOT}"
    preflight
    if [ "${PREFLIGHT_ONLY}" -eq 1 ]; then
        printf '\nPREFLIGHT: every precondition holds; no control was run.\n'
        exit 0
    fi

    mkdir -p "${LOGS}"
    rm -f "${LOGS}"/*.log

    local started
    started="$(date +%s)"

    build_sandbox
    if [ "${CENSUS_ONLY}" -eq 1 ]; then
        printf '\n--census-only: controls C, 9, 7, 8 and S alone. This is NOT the gate.\n'
        control_census_picture
        control_core_logic_modules
        control_unmeasured_coverage
        control_class_left_the_coverage_sample
    elif [ "${MUTATION_ONLY}" -eq 1 ]; then
        # Control 0 runs PIT over the pristine domain (control M sizes from
        # it), and its architecture run compiles every module, which the
        # grading's no-mutation check reads; control C is not needed for that.
        printf '\n--mutation-only: controls 0, M and S alone. This is NOT the gate.\n'
        control_baseline
        control_mutation_grading
    else
        control_baseline
        control_sandbox_without_fixtures
        control_javafx_in_domain
        control_processbuilder_outside_process_service
        control_truncated_import
        control_untested_class_in_gated_package
        control_unasserted_test
        control_census_picture
        # Straight after C: control 9 grades C's own measurement of the two
        # modules D-017 made core domain logic (see that control).
        control_core_logic_modules
        control_unmeasured_coverage
        control_class_left_the_coverage_sample
        # After C, and only after it: control 5 sizes its injection from the
        # sandbox's own cometgui-ui jacoco.xml, which C's whole-sandbox build
        # is the first thing in this run to produce.  Never the working
        # tree's.  Its own `-pl cometgui-ui -am` builds were already paid for
        # before the reorder; no second whole-sandbox build was added.
        control_untested_viewmodel
        control_mutation_grading
    fi
    control_harness_self_test

    printf '\n===============================================================================\n'
    printf ' SUMMARY: %d assertion(s) passed, %d failed, in %d seconds\n' \
        "${PASSED}" "${FAILED}" "$(( $(date +%s) - started ))"
    printf ' Logs: %s\n' "${LOGS#"${ROOT}/"}"
    printf '===============================================================================\n'
    if [ "${FAILED}" -ne 0 ]; then
        printf '\n'
        printf '  %s\n' "${FAILURES[@]}"
        die "${FAILED} test-gate control(s) failed. A gate that cannot be seen to fail is not a gate."
    fi
    printf '\n  Every gate rejected its defect and accepted the clean tree.\n\n'
}

main "$@"
