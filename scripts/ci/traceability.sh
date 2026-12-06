#!/usr/bin/env bash
#
# traceability.sh -- the CometGUI traceability gate (R-DOC-03).
#
# R-DOC-03 requires a report mapping R-/AC- identifiers to phases and to test
# names, built by documentation CI, where an identifier with no implementing
# phase -- or an AC- with no test and no human-sign-off mark -- is a build
# failure. `scripts/ci/docs-build.sh` enforces that during the Sphinx build,
# through the builder-inited hook in docs/conf.py. This script is the same
# check without Sphinx: cheap enough to run on every pull request and on every
# edit to docs/traceability-map.toml. The gate itself takes no arguments.
#
# It does three things, and verifies the result of each rather than trusting an
# exit code:
#
#   1. `python -m traceability --check` -- validates the map, writes nothing.
#      Verified by parsing the counts it prints and requiring them to be
#      non-zero and self-consistent.
#   2. `python -m unittest` over the generator's own suite. Verified by
#      requiring "OK" and a non-zero test count in the output -- a suite that
#      collected nothing also exits 0.
#   3. A real generation into _build/traceability/, never into docs/. Verified
#      by counting the rendered R- and AC- rows and requiring them to equal the
#      counts step 1 reported.
#   G. R-TEST-07's review rule (Phase 15 unit 6): scripts/matrix/check_goldens.py
#      -- every golden under cometgui-app/src/test/resources/goldens/ must have
#      its current SHA-256 in the review record beside it, with a date, a
#      reviewer and a written explanation that is not a placeholder. It lives
#      here because it is the same kind of rule as the rest of this gate -- a
#      recorded expectation must trace to a reviewed reason -- and this gate
#      already runs on every pull request, needs no network, and takes under a
#      second for it. Verified by requiring its "goldens: OK -- N" with N > 0.
#   D. Gate item 3's tolerance (Phase 15 unit 7): scripts/matrix/determinism.py
#      check-doc -- the "Determinism" section of docs/developer/testing.rst and
#      scripts/matrix/determinism-data.json must state the same per-artefact
#      tolerance (the same artefacts, rules and removed fields, and the same
#      N): a tolerance in the data and not the document, or the reverse, is
#      red. The same kind of rule again -- an expectation must trace to a
#      written reason -- and it needs no network and no Maven. Verified by
#      requiring its "determinism: OK -- N artefact(s)" with N > 0.
#   P. Gate item 4's thresholds (Phase 15 unit 8): scripts/perf/performance.py
#      check-doc -- the baseline table in the "Performance" section of
#      docs/developer/testing.rst must be exactly the one the data renders, and
#      the data must keep its rules (every graded measurement has a threshold
#      per profile, with a written rationale and the injection that showed it
#      red; none looser than its ceiling; no baseline median beyond it).
#      Verified by requiring its "performance: OK -- N threshold(s)" with N > 0.
#
# The documentation tree is never written to from here; the generated page is
# produced by the documentation build itself.
#
# Usage:
#   bash scripts/ci/traceability.sh
#   bash scripts/ci/traceability.sh --self-test   # the gate, then prove it can fail
#   bash scripts/ci/traceability.sh --help
#
# --self-test also runs check_goldens.py --self-test: a golden changed without
# a new review record, a placeholder or empty explanation, a future date, a
# missing review file, a stale record, an unjustified tolerance, a golden under
# the wrong tool-pair key and a stray file, each red on a temporary copy, and
# the committed tree green.
#
# --self-test also runs determinism.py --self-test: the document check red on
# a field, an artefact, a rule or N present on one side only, and the
# comparison itself red on unnamed differences, tied rows reordered where no
# thread count varied, a control that changed nothing, a variation that never
# reached the tool, a file no artefact names and a planned run never made.
#
# --self-test also runs performance.py --self-test: the grading red on each
# threshold exceeded, a failed check and a missing record, never green with no
# runner profile or with the fixture refused, the data refused for each broken
# rule, and the document check red on a changed threshold.
#
# --self-test adds step 4: fifteen cases on copies of the project under
# _build/traceability/negative/. Thirteen defects, each of which must be caught
# with its own diagnostic -- a rule no phase delivers, a rule two phases
# deliver, an AC- with no test reference (PHASE-01 exit gate item 5), a named
# test that does not exist, both directions of a human-sign-off mismatch, an
# identifier the specification does not define or that the map leaves out, and
# (Phase 16 unit 16g) an "unmet" entry with an empty note, with none, or
# against a phase that has not started (not run, until unit 16l), and an
# evidence kind the map does not know, and (Phase 16 unit 16l, tier 1's ruling
# p16b-owner-1206, item 2) a "planned" entry against a phase the board records
# PARTIAL.
# Two more show an "unmet" criterion is never counted as met: one whose only
# evidence is unmet, and one with tests beside its unmet entry, each reported
# unmet by its status, its row and the summary, not automated. It then shows the
# real strict Sphinx build failing on the third of those and passing once it is
# removed, because R-DOC-03 makes an incomplete map a *documentation build*
# failure, not merely a script failure. The working tree is never touched.
#
# Exit status:
#   0  the map validates, the suite passes, and the report renders completely
#   1  the map did not validate -- every problem is printed
#   2  harness misuse or a broken environment (no usable Python, no sources)
#   3  a step exited 0 but produced no or incomplete output
#   4  the generator's unit test suite failed, or --self-test found the gate
#      unfalsifiable: an injected defect that the check did not catch
#   5  R-TEST-07: a golden is not covered by a reviewed explanation
#   6  gate item 3: the document and the data state different determinism
#      tolerances
#   7  gate item 4: the document and the data state different performance
#      thresholds or baseline, or the data breaks one of its rules
#
# Needs no network access.

set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"

SCRIPTS_DIR="${PROJECT_ROOT}/scripts"
PACKAGE_DIR="${SCRIPTS_DIR}/traceability"
OUT_DIR="${PROJECT_ROOT}/_build/traceability"
CHECK_LOG="${OUT_DIR}/check.log"
TESTS_LOG="${OUT_DIR}/unittest.log"
RENDER_LOG="${OUT_DIR}/render.log"
RENDERED="${OUT_DIR}/traceability.rst"

die() { printf 'traceability.sh: %s\n' "$1" >&2; exit "${2:-2}"; }

usage() { sed -n '3,67p' -- "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }

SELF_TEST=0
case "${1:-}" in
    "")            ;;
    --self-test)   SELF_TEST=1 ;;
    -h|--help)     usage; exit 0 ;;
    *)             die "unknown argument: $1 (try --help)" ;;
esac
[ "$#" -le 1 ] || die "too many arguments (try --help)"

[ -d "${PACKAGE_DIR}" ] || die "no generator at ${PACKAGE_DIR}"
[ -f "${PROJECT_ROOT}/docs/traceability-map.toml" ] \
    || die "no mapping file at ${PROJECT_ROOT}/docs/traceability-map.toml"

# The generator is standard library only, so either interpreter works. The
# project virtualenv is preferred because it is the one every other gate uses;
# python3 is a legitimate fallback precisely because there is no dependency to
# install. tomllib requires 3.11.
PYTHON=""
for candidate in "${PROJECT_ROOT}/.venv/bin/python" "$(command -v python3 || true)"; do
    [ -n "${candidate}" ] && [ -x "${candidate}" ] || continue
    if "${candidate}" -c 'import sys,tomllib; sys.exit(0 if sys.version_info >= (3,11) else 1)' \
        >/dev/null 2>&1; then
        PYTHON="${candidate}"
        break
    fi
done
[ -n "${PYTHON}" ] || die "no Python 3.11+ with tomllib (tried .venv/bin/python and python3)"

mkdir -p -- "${OUT_DIR}"
rm -f -- "${CHECK_LOG}" "${TESTS_LOG}" "${RENDER_LOG}" "${RENDERED}"

export PYTHONPATH="${SCRIPTS_DIR}${PYTHONPATH:+:${PYTHONPATH}}"
export PYTHONDONTWRITEBYTECODE=1
cd -- "${PROJECT_ROOT}"

printf 'traceability.sh: interpreter %s (%s)\n' \
    "${PYTHON}" "$("${PYTHON}" -c 'import platform; print(platform.python_version())')"
printf 'traceability.sh: project root %s\n\n' "${PROJECT_ROOT}"

# run_tee LOGFILE COMMAND...  -- runs COMMAND, tees combined output to LOGFILE,
# and returns COMMAND's own exit status. Not the pipeline's: `cmd | tee` exits
# with tee's status, so a naive `cmd | tee || fail` reports a failing generator
# as a pass. That is exactly the "exit code 0 proves nothing" trap, one level
# down. Every call site puts this in a condition context, which is what keeps
# `set -e` from killing the script on an expected failure.
run_tee() {
    local log="$1"; shift
    local status
    "$@" 2>&1 | tee -- "${log}"
    status="${PIPESTATUS[0]}"
    return "${status}"
}

# ---------------------------------------------------------------------------
# 1. Validate the map. Writes nothing.
# ---------------------------------------------------------------------------

printf '=== 1/3  python -m traceability --check ===\n'
check_status=0
run_tee "${CHECK_LOG}" "${PYTHON}" -m traceability --check --root "${PROJECT_ROOT}" \
    || check_status=$?
if [ "${check_status}" -ne 0 ]; then
    printf '\ntraceability.sh: FAILED -- the traceability map did not validate.\n' >&2
    printf 'traceability.sh: R-DOC-03 makes this a documentation build failure too;\n' >&2
    printf 'traceability.sh: fix docs/traceability-map.toml or the phase document it\n' >&2
    printf 'traceability.sh: disagrees with. Full output at %s\n' "${CHECK_LOG}" >&2
    if [ "${check_status}" -eq 2 ]; then
        exit 2
    fi
    exit 1
fi

grep -q 'map is complete -- no problems found' -- "${CHECK_LOG}" \
    || die "--check exited 0 without reporting a complete map; see ${CHECK_LOG}" 3

RULES="$(sed -n 's/^traceability: \([0-9]\{1,\}\) R- rules.*/\1/p' -- "${CHECK_LOG}" | head -n 1)"
CRITERIA="$(sed -n 's/^traceability: [0-9]\{1,\} R- rules, \([0-9]\{1,\}\) AC- criteria.*/\1/p' \
    -- "${CHECK_LOG}" | head -n 1)"
[ -n "${RULES}" ] && [ "${RULES}" -gt 0 ] \
    || die "--check reported no R- rules; a report over an empty specification is not a pass" 3
[ -n "${CRITERIA}" ] && [ "${CRITERIA}" -gt 0 ] \
    || die "--check reported no AC- criteria; refusing to call that a pass" 3

# ---------------------------------------------------------------------------
# 2. The generator's own unit tests.
# ---------------------------------------------------------------------------

printf '\n=== 2/3  python -m unittest (the generator'\''s own suite) ===\n'
tests_status=0
run_tee "${TESTS_LOG}" "${PYTHON}" -m unittest discover \
    --start-directory "${PACKAGE_DIR}/tests" \
    --top-level-directory "${SCRIPTS_DIR}" \
    --verbose || tests_status=$?
if [ "${tests_status}" -ne 0 ]; then
    printf '\ntraceability.sh: FAILED -- the traceability generator'\''s unit tests did not pass.\n' >&2
    printf 'traceability.sh: full output at %s\n' "${TESTS_LOG}" >&2
    exit 4
fi

# unittest exits 0 for an empty suite as happily as for a passing one.
RAN="$(sed -n 's/^Ran \([0-9]\{1,\}\) tests\{0,1\} in .*/\1/p' -- "${TESTS_LOG}" | tail -n 1)"
[ -n "${RAN}" ] && [ "${RAN}" -gt 0 ] \
    || die "the unit test run collected no tests; an empty suite exits 0 too" 3
grep -qx 'OK' -- "${TESTS_LOG}" \
    || die "the unit test run did not end in OK; see ${TESTS_LOG}" 3

# ---------------------------------------------------------------------------
# 3. Render the report for real, outside the documentation tree, and count it.
# ---------------------------------------------------------------------------

printf '\n=== 3/3  render the report into %s ===\n' "${OUT_DIR}"
render_status=0
run_tee "${RENDER_LOG}" "${PYTHON}" -m traceability --root "${PROJECT_ROOT}" \
    --out "${RENDERED}" || render_status=$?
[ "${render_status}" -eq 0 ] || die "the generator failed while rendering; see ${RENDER_LOG}" 1

[ -s "${RENDERED}" ] || die "the generator exited 0 but wrote no report to ${RENDERED}" 3

RENDERED_RULES="$(grep -c '^   \* - ``R-' -- "${RENDERED}" || true)"
RENDERED_CRITERIA="$(grep -c '^   \* - ``AC-' -- "${RENDERED}" || true)"
[ "${RENDERED_RULES}" -eq "${RULES}" ] \
    || die "the report has ${RENDERED_RULES} R- row(s) but the specification defines ${RULES}" 3
[ "${RENDERED_CRITERIA}" -eq "${CRITERIA}" ] \
    || die "the report has ${RENDERED_CRITERIA} AC- row(s) but the specification defines ${CRITERIA}" 3
for marker in '.. _dev-traceability:' 'Requirement rules' 'Acceptance criteria' \
              'This page is generated'; do
    grep -qF -- "${marker}" "${RENDERED}" \
        || die "the rendered report is missing the section marker '${marker}'" 3
done

# ---------------------------------------------------------------------------
# G. R-TEST-07: every golden covered by a reviewed explanation.
# ---------------------------------------------------------------------------

GOLDENS_LOG="${OUT_DIR}/goldens.log"
printf '\n=== G  R-TEST-07: python scripts/matrix/check_goldens.py ===\n'
goldens_status=0
run_tee "${GOLDENS_LOG}" "${PYTHON}" -B "${SCRIPTS_DIR}/matrix/check_goldens.py" || goldens_status=$?
if [ "${goldens_status}" -ne 0 ]; then
    printf '\ntraceability.sh: FAILED -- a golden is not covered by a reviewed explanation\n' >&2
    printf 'traceability.sh: (R-TEST-07). Add a record to the REVIEW.json beside it; see\n' >&2
    printf 'traceability.sh: docs/developer/testing.rst, "Version matrix". Log: %s\n' "${GOLDENS_LOG}" >&2
    exit 5
fi
GOLDENS="$(sed -n 's/^goldens: OK -- \([0-9]\{1,\}\) golden file(s).*/\1/p' -- "${GOLDENS_LOG}" | head -n 1)"
[ -n "${GOLDENS}" ] && [ "${GOLDENS}" -gt 0 ] \
    || die "check_goldens.py exited 0 without reporting any golden checked; see ${GOLDENS_LOG}" 3

if [ "${SELF_TEST}" -eq 1 ]; then
    printf '\n=== G  R-TEST-07: check_goldens.py --self-test ===\n'
    gst_status=0
    run_tee "${OUT_DIR}/goldens-selftest.log" "${PYTHON}" -B "${SCRIPTS_DIR}/matrix/check_goldens.py" \
        --self-test || gst_status=$?
    [ "${gst_status}" -eq 0 ] || { printf '\ntraceability.sh: SELF-TEST FAILED -- R-TEST-07 check\n' >&2; exit 4; }
    grep -q '^goldens: self-test OK -- ' -- "${OUT_DIR}/goldens-selftest.log" \
        || die "the goldens self-test exited 0 without reporting OK" 3
fi

# ---------------------------------------------------------------------------
# D. Gate item 3: the determinism tolerance, the same in the document and data.
# ---------------------------------------------------------------------------

DETERMINISM_LOG="${OUT_DIR}/determinism-doc.log"
printf '\n=== D  gate item 3: python scripts/matrix/determinism.py check-doc ===\n'
determinism_status=0
run_tee "${DETERMINISM_LOG}" "${PYTHON}" -B "${SCRIPTS_DIR}/matrix/determinism.py" check-doc \
    || determinism_status=$?
if [ "${determinism_status}" -ne 0 ]; then
    printf '\ntraceability.sh: FAILED -- the determinism tolerance in docs/developer/testing.rst\n' >&2
    printf 'traceability.sh: ("Determinism") and in scripts/matrix/determinism-data.json differ.\n' >&2
    printf 'traceability.sh: Log: %s\n' "${DETERMINISM_LOG}" >&2
    exit 6
fi
TOLERANCES="$(sed -n 's/^determinism: OK -- .* for \([0-9]\{1,\}\) artefact(s).*/\1/p' -- "${DETERMINISM_LOG}" | head -n 1)"
[ -n "${TOLERANCES}" ] && [ "${TOLERANCES}" -gt 0 ] \
    || die "determinism.py check-doc exited 0 without reporting any artefact checked; see ${DETERMINISM_LOG}" 3

if [ "${SELF_TEST}" -eq 1 ]; then
    printf '\n=== D  gate item 3: determinism.py --self-test ===\n'
    dst_status=0
    run_tee "${OUT_DIR}/determinism-selftest.log" "${PYTHON}" -B "${SCRIPTS_DIR}/matrix/determinism.py" \
        --self-test || dst_status=$?
    [ "${dst_status}" -eq 0 ] || { printf '\ntraceability.sh: SELF-TEST FAILED -- determinism check\n' >&2; exit 4; }
    grep -q '^determinism: self-test OK -- ' -- "${OUT_DIR}/determinism-selftest.log" \
        || die "the determinism self-test exited 0 without reporting OK" 3
fi

# ---------------------------------------------------------------------------
# P. Gate item 4: the performance thresholds, the same in the document and data.
# ---------------------------------------------------------------------------

PERFORMANCE_LOG="${OUT_DIR}/performance-doc.log"
printf '\n=== P  gate item 4: python scripts/perf/performance.py check-doc ===\n'
performance_status=0
run_tee "${PERFORMANCE_LOG}" "${PYTHON}" -B "${SCRIPTS_DIR}/perf/performance.py" check-doc \
    || performance_status=$?
if [ "${performance_status}" -ne 0 ]; then
    printf '\ntraceability.sh: FAILED -- the performance baseline in docs/developer/testing.rst\n' >&2
    printf 'traceability.sh: ("Performance") and scripts/perf/performance-data.json differ, or the data\n' >&2
    printf 'traceability.sh: breaks a rule. Log: %s\n' "${PERFORMANCE_LOG}" >&2
    exit 7
fi
THRESHOLDS="$(sed -n 's/^performance: OK -- the document states the data.s \([0-9]\{1,\}\) threshold(s).*/\1/p' -- "${PERFORMANCE_LOG}" | head -n 1)"
[ -n "${THRESHOLDS}" ] && [ "${THRESHOLDS}" -gt 0 ] \
    || die "performance.py check-doc exited 0 without reporting any threshold checked; see ${PERFORMANCE_LOG}" 3

if [ "${SELF_TEST}" -eq 1 ]; then
    printf '\n=== P  gate item 4: performance.py --self-test ===\n'
    pst_status=0
    run_tee "${OUT_DIR}/performance-selftest.log" "${PYTHON}" -B "${SCRIPTS_DIR}/perf/performance.py" \
        --self-test || pst_status=$?
    [ "${pst_status}" -eq 0 ] || { printf '\ntraceability.sh: SELF-TEST FAILED -- performance check\n' >&2; exit 4; }
    grep -q '^performance: self-test OK -- ' -- "${OUT_DIR}/performance-selftest.log" \
        || die "the performance self-test exited 0 without reporting OK" 3
fi

# ---------------------------------------------------------------------------
# 4. --self-test -- prove the gate can fail (CONTRIBUTING.rst, gate conventions)
# ---------------------------------------------------------------------------

NEGATIVE_DIR="${OUT_DIR}/negative"
GATE_CASE="criterion-with-no-test-reference"

if [ "${SELF_TEST}" -eq 1 ]; then
    SPHINX_BUILD="${PROJECT_ROOT}/.venv/bin/sphinx-build"
    [ -x "${SPHINX_BUILD}" ] || die "--self-test needs ${SPHINX_BUILD}; create the
project virtualenv first (nothing may be installed on the host):
    python3 -m venv ${PROJECT_ROOT}/.venv
    ${PROJECT_ROOT}/.venv/bin/pip install -r ${PROJECT_ROOT}/docs/requirements.txt"

    printf '\n=== 4/5  injected defects: each must be caught, and only by itself ===\n'
    self_status=0
    run_tee "${OUT_DIR}/selftest.log" "${PYTHON}" -m traceability.selftest \
        --root "${PROJECT_ROOT}" --work "${NEGATIVE_DIR}" || self_status=$?
    if [ "${self_status}" -ne 0 ]; then
        printf '\ntraceability.sh: SELF-TEST FAILED -- see %s\n' "${OUT_DIR}/selftest.log" >&2
        exit 4
    fi
    grep -q '^selftest: OK' -- "${OUT_DIR}/selftest.log" \
        || die "the self-test exited 0 without reporting OK" 3

    # The same defect, through the real documentation build. R-DOC-03 says an
    # AC- with no test and no human-sign-off mark "is a documentation build
    # failure" -- so showing the script exiting non-zero is not enough.
    printf '\n=== 5/5  the same defect must fail the strict Sphinx build ===\n'
    CASE_DIR="${NEGATIVE_DIR}/${GATE_CASE}"
    NEG_LOG="${OUT_DIR}/sphinx-broken.log"
    POS_LOG="${OUT_DIR}/sphinx-clean.log"

    "${PYTHON}" -m traceability.selftest --root "${PROJECT_ROOT}" \
        --work "${NEGATIVE_DIR}" --case "${GATE_CASE}" --keep > /dev/null \
        || die "could not re-create the ${GATE_CASE} copy" 4
    # A fresh clone has no generated page either; remove the copied one so the
    # only thing that can fail this build is the map.
    rm -f -- "${CASE_DIR}/docs/developer/traceability.rst"
    rm -rf -- "${CASE_DIR}/docs/_build"

    printf 'traceability.sh: running the R-DOC-05 command line over the injured copy:\n'
    printf '    %s -n -W -b html %s/docs %s/docs/_build/html\n\n' \
        "${SPHINX_BUILD}" "${CASE_DIR}" "${CASE_DIR}"
    neg_status=0
    run_tee "${NEG_LOG}" "${SPHINX_BUILD}" -n -W -b html \
        "${CASE_DIR}/docs" "${CASE_DIR}/docs/_build/html" || neg_status=$?
    if [ "${neg_status}" -eq 0 ]; then
        printf '\ntraceability.sh: SELF-TEST FAILED -- an AC- with no test reference did\n' >&2
        printf 'traceability.sh: NOT fail the documentation build. R-DOC-03 is not enforced.\n' >&2
        exit 4
    fi
    for needed in 'AC-NO-EVIDENCE' 'no test reference and no human-sign-off mark'; do
        grep -qF -- "${needed}" "${NEG_LOG}" \
            || die "the build failed, but not on the injected defect (no '${needed}' in ${NEG_LOG})" 4
    done
    printf '\ntraceability.sh: the documentation build failed as required (exit %s):\n' "${neg_status}"
    grep -F -- 'no test reference and no human-sign-off mark' "${NEG_LOG}" | sed 's/^/    /'

    printf '\n--- removing the injection and rebuilding the same tree ---\n'
    "${PYTHON}" -m traceability.selftest --root "${PROJECT_ROOT}" \
        --work "${NEGATIVE_DIR}" --case "${GATE_CASE}" > /dev/null \
        || die "could not restore the ${GATE_CASE} copy" 4
    rm -f -- "${CASE_DIR}/docs/developer/traceability.rst"
    rm -rf -- "${CASE_DIR}/docs/_build"
    pos_status=0
    run_tee "${POS_LOG}" "${SPHINX_BUILD}" -n -W -b html \
        "${CASE_DIR}/docs" "${CASE_DIR}/docs/_build/html" || pos_status=$?
    [ "${pos_status}" -eq 0 ] \
        || die "the copy does not build clean once the defect is removed; see ${POS_LOG}" 1
    [ -s "${CASE_DIR}/docs/developer/traceability.rst" ] \
        || die "the clean build exited 0 but generated no traceability page" 3
    [ -s "${CASE_DIR}/docs/_build/html/developer/traceability.html" ] \
        || die "the clean build exited 0 but published no traceability HTML" 3
    printf '\ntraceability.sh: self-test OK -- the gate fails on every injected defect\n'
    printf 'traceability.sh: and the documentation build passes once they are removed.\n'
fi

printf '\ntraceability.sh: PASSED.\n'
printf 'traceability.sh: %s R- rules, %s AC- criteria, all mapped and verified\n' \
    "${RULES}" "${CRITERIA}"
sed -n 's/^traceability: criteria by evidence -- /traceability.sh: criteria by evidence: /p' \
    -- "${CHECK_LOG}"
sed -n 's/^traceability: evidence names /traceability.sh: evidence names /p' -- "${CHECK_LOG}"
printf 'traceability.sh: unit tests    %s passed\n' "${RAN}"
printf 'traceability.sh: goldens       %s, each covered by a reviewed explanation (R-TEST-07)\n' "${GOLDENS}"
printf 'traceability.sh: determinism   %s artefact tolerances, the same in the document and the data\n' "${TOLERANCES}"
printf 'traceability.sh: performance   %s thresholds, the same in the document and the data\n' "${THRESHOLDS}"
printf 'traceability.sh: rendered      %s (%s R- rows, %s AC- rows)\n' \
    "${RENDERED}" "${RENDERED_RULES}" "${RENDERED_CRITERIA}"
printf 'traceability.sh: logs          %s, %s, %s\n' "${CHECK_LOG}" "${TESTS_LOG}" "${RENDER_LOG}"
if [ "${SELF_TEST}" -eq 1 ]; then
    printf 'traceability.sh: self-test    %s cases (13 injected defects, all caught; 2 unmet\n' \
        "$(sed -n 's/^selftest: OK -- \([0-9]\{1,\}\) case(s).*/\1/p' -- "${OUT_DIR}/selftest.log")"
    printf 'traceability.sh:              criteria reported not met); strict Sphinx\n'
    printf 'traceability.sh:              build fails on gate item 5 and passes without it\n'
    printf 'traceability.sh: copies       %s\n' "${NEGATIVE_DIR}"
fi
printf 'traceability.sh: the published page is generated by the documentation build\n'
printf 'traceability.sh: (docs/conf.py -> builder-inited), not by this script.\n'
exit 0
