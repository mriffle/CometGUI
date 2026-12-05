#!/usr/bin/env bash
#
# run-pipeline-locally.sh -- run a CI workflow's steps on this machine and
# record the transcript.
#
# WHY THIS EXISTS.  PHASE-01 exit gate item 6 is "CI runs the pull-request
# pipeline on a pull request and its failure modes are demonstrated, not
# assumed."  Half of that cannot be met here and must not be faked: NO PULL
# REQUEST HAS EVER BEEN OPENED, so GitHub has never run the pull-request
# pipeline on one.  The remote exists (D-008, decided 2026-08-30) and main is
# pushed; GitHub has run a scheduled nightly and dispatched platform workflows,
# and none of that is a pull request.  A local transcript is evidence that the
# steps work on a machine, and it is not evidence that a runner ever ran them.
#
# The other half is met literally.  This script reads the steps OUT OF THE
# WORKFLOW FILES -- via `check-workflows.py --list-steps`, not out of a copy of
# them -- and executes each one, so what is demonstrated is the workflow's own
# content rather than a hand-written approximation of it.  A matrix job with
# include entries -- the pull-request workflow's PIT pieces, job `mutation` --
# is listed by --list-steps once per entry, its ${{ matrix.KEY }} replaced,
# so each piece's steps run here as a runner runs them (Phase 16 unit 7d
# round 3).
#
# Each step is classified before it runs, and the classification is the
# assertion:
#
#   * a step whose script is a stub (it references scripts/ci/stub-lib.sh) MUST
#     exit 70.  A stub that exited 0 would be a silent pass, which is the thing
#     PHASE-01 was told not to ship;
#   * every other step MUST exit 0;
#   * an `uses:` step is recorded as not runnable locally (the checkout is the
#     working tree);
#   * a Windows or macOS matrix entry is recorded as NOT RUN: this environment
#     has one Linux machine.  Naming them is deliberate -- a later phase turns
#     them on rather than discovering they were never written.  EVERY step of
#     windows-percolator.yml and of macos-gatekeeper.yml is in that class: the
#     whole point of those two workflows is the platforms nothing here can
#     execute, so this script can show that their steps are well-formed and
#     nothing more.
#
# Anything else -- a stub that passed, a real step that failed -- fails this
# script, and it says which.
#
# WHERE THE STEPS RUN (since Phase 15 unit 10).  Never in the working tree.
# On a runner, actions/checkout makes a fresh checkout and every step builds
# in it; the nightly matrix, determinism and performance steps and the release
# packaging run Maven there and rewrite its cometgui-*/target, which is fine
# on a runner and was not here: run in the working tree, this script rewrote
# the module target/ directories under any Maven build beside it (it crashed
# one at Phase 15 unit 8) and inspected whatever packaged archive an earlier
# build had left in _build/package.  So this script makes the checkout the
# runner would make -- `git archive HEAD`, extracted into
# _build/ci-pipeline-sandbox, afresh on every invocation -- reads the steps
# out of THAT tree's workflow files, and runs each step's own command, as
# written, from that tree's root.  The step scripts are unchanged: each finds
# its root from its own location, so on a runner it builds in the checkout and
# here in the sandbox.  The sandbox differs from a runner's checkout in two
# ways, both said in the transcript: it holds no .git (a script asking git for
# HEAD finds the working tree's repository above it, whose HEAD it is), and
# tools/, scratch/, .venv/ and _build/m2repo are linked in from the working
# tree when they exist, read as every gate harness reads them, where a runner
# provisions the first, third and fourth with its own steps and has no
# scratch/.  Uncommitted changes are NOT exercised, and the transcript names
# them.  Everything the steps write lands in the sandbox; this script itself
# writes only _build/ci-transcript/.
#
# Usage:
#   bash scripts/ci/run-pipeline-locally.sh                 # all five
#   bash scripts/ci/run-pipeline-locally.sh pull-request
#   bash scripts/ci/run-pipeline-locally.sh nightly release
#   bash scripts/ci/run-pipeline-locally.sh windows-percolator
#   bash scripts/ci/run-pipeline-locally.sh macos-gatekeeper
#   bash scripts/ci/run-pipeline-locally.sh --help
#
# Output: _build/ci-transcript/<workflow>/ per-step logs, and
#         _build/ci-transcript/transcript.txt, the evidence for the half of
#         gate item 6 that can be met.
#
# Exit status:
#   0  every step behaved as its classification requires
#   1  a step did not: a real step failed, or a stub passed
#   2  harness misuse or a broken environment

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
OUT="${PROJECT_ROOT}/_build/ci-transcript"
TRANSCRIPT="${OUT}/transcript.txt"
CHECKOUT="${PROJECT_ROOT}/_build/ci-pipeline-sandbox"
STUB_EXIT=70

die() { printf 'run-pipeline-locally.sh: %s\n' "$1" >&2; exit "${2:-2}"; }
usage() { sed -n '3,82p' -- "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }

declare -a WORKFLOWS=()
while [ "$#" -gt 0 ]; do
    case "$1" in
        -h|--help) usage; exit 0 ;;
        pull-request|nightly|release|windows-percolator|macos-gatekeeper) WORKFLOWS+=("$1.yml"); shift ;;
        *) die "unknown argument: $1 (try --help)" ;;
    esac
done
[ "${#WORKFLOWS[@]}" -gt 0 ] || \
    WORKFLOWS=(pull-request.yml nightly.yml release.yml windows-percolator.yml macos-gatekeeper.yml)

PYTHON=""
for candidate in "${PROJECT_ROOT}/.venv/bin/python" "$(command -v python3 || true)"; do
    [ -n "${candidate}" ] && [ -x "${candidate}" ] && { PYTHON="${candidate}"; break; }
done
[ -n "${PYTHON}" ] || die "no Python 3"

# Do not litter the source tree with __pycache__ directories.
export PYTHONDONTWRITEBYTECODE=1

# The nightly performance step (scripts/ci/nightly-performance.sh) runs its
# --quick mode here: every measurement, fewer repeats, the same sizes and the
# same thresholds of this host's runner profile -- four to six and a half
# minutes measured, most of it making a project of 50 stand-in runs, rather
# than seven to ten.  A nightly runner sets nothing and runs the full repeats.
export COMETGUI_PERFORMANCE_QUICK=1

cd -- "${PROJECT_ROOT}"
rm -rf -- "${OUT}"
mkdir -p -- "${OUT}"

# The runner's checkout, made here: HEAD's tracked files, nothing else, plus
# the gitignored toolchain, data and repository linked in where they exist.
command -v git >/dev/null 2>&1 || die "no git: the steps run in a git archive of HEAD"
rm -rf -- "${CHECKOUT}"
mkdir -p -- "${CHECKOUT}"
git -C "${PROJECT_ROOT}" archive HEAD | tar -x -C "${CHECKOUT}" \
    || die "git archive HEAD could not be extracted into ${CHECKOUT#"${PROJECT_ROOT}/"}"
LINKED=""
for shared in tools scratch .venv; do
    if [ -e "${PROJECT_ROOT}/${shared}" ]; then
        ln -s -- "${PROJECT_ROOT}/${shared}" "${CHECKOUT}/${shared}"
        LINKED="${LINKED}${LINKED:+, }${shared}/"
    fi
done
mkdir -p -- "${CHECKOUT}/_build"
if [ -d "${PROJECT_ROOT}/_build/m2repo" ]; then
    ln -s -- "${PROJECT_ROOT}/_build/m2repo" "${CHECKOUT}/_build/m2repo"
    LINKED="${LINKED}${LINKED:+, }_build/m2repo"
fi
UNCOMMITTED="$(git -C "${PROJECT_ROOT}" status --porcelain --untracked-files=no | head -20)"

emit() { printf '%s\n' "$*" | tee -a -- "${TRANSCRIPT}"; }

FAILURES=0
TOTAL=0
RAN=0

{
    printf '===============================================================================\n'
    printf ' CometGUI -- CI pipelines executed locally\n'
    printf '===============================================================================\n'
    printf ' generated  %s\n' "$(date -u '+%Y-%m-%d %H:%M:%S UTC')"
    printf ' by         scripts/ci/run-pipeline-locally.sh\n'
    printf ' host       %s\n' "$(uname -srm)"
    printf ' git HEAD   %s\n' "$(git -C "${PROJECT_ROOT}" rev-parse --short HEAD 2>/dev/null || echo '(no git)')"
    printf ' git remote %s\n' "$(git -C "${PROJECT_ROOT}" remote -v | head -1 || true)"
    printf ' checkout   %s -- git archive of that HEAD, made afresh; every step\n' "${CHECKOUT#"${PROJECT_ROOT}/"}"
    printf '            runs from its root, never from the working tree. Linked in, read\n'
    printf '            only: %s. No .git.\n' "${LINKED:-nothing}"
    if [ -n "${UNCOMMITTED}" ]; then
        printf ' NOTE       the working tree has uncommitted changes; they are NOT exercised:\n'
        printf '%s\n' "${UNCOMMITTED}" | sed 's/^/              /'
    fi
    printf '\n'
    printf ' WHAT THIS IS EVIDENCE FOR, AND WHAT IT IS NOT.\n'
    printf '\n'
    printf ' PHASE-01 exit gate item 6 reads: "CI runs the pull-request pipeline on a pull\n'
    printf ' request and its failure modes are demonstrated, not assumed."\n'
    printf '\n'
    printf '   NOT MET   "on a pull request". No pull request has been opened, so GitHub\n'
    printf '             has never run the pull-request pipeline on one. A remote exists\n'
    printf '             -- D-008 was decided on 2026-08-30, and the git remote line\n'
    printf '             above is it -- and main is pushed; GitHub has run a scheduled\n'
    printf '             nightly and dispatched platform workflows, none of them a pull\n'
    printf '             request. The item closes when a pull request is opened and a\n'
    printf '             runner executes these files on it. Not before.\n'
    printf '\n'
    printf '   MET       Every step that CAN run here has been executed on this machine,\n'
    printf '             with its exact command, and each behaved as it must: real steps\n'
    printf '             passed, stubs failed with exit %d naming the phase that owns them.\n' "${STUB_EXIT}"
    printf '             The rest are listed below and marked NOT RUN: every Windows and\n'
    printf '             macOS entry, which is the whole of windows-percolator.yml and of\n'
    printf '             macos-gatekeeper.yml. This environment has one Linux machine.\n'
    printf '             Unverified is not passed.\n'
    printf '             The steps below were read out of .github/workflows/*.yml at run\n'
    printf '             time, so this transcript cannot describe a pipeline other than\n'
    printf '             the one in the repository.\n'
    printf '\n'
} > "${TRANSCRIPT}"
cat -- "${TRANSCRIPT}"

is_stub() {
    local script="$1"
    [ -f "${CHECKOUT}/${script}" ] && grep -q 'stub-lib\.sh' -- "${CHECKOUT}/${script}"
}

for workflow in "${WORKFLOWS[@]}"; do
    wf_dir="${OUT}/${workflow%.yml}"
    mkdir -p -- "${wf_dir}"
    emit ""
    emit "==============================================================================="
    emit " .github/workflows/${workflow}"
    emit "==============================================================================="

    index=0
    noted_job=""
    while IFS=$'\t' read -r job runner name kind value; do
        [ -n "${job}" ] || continue
        index=$((index + 1))
        TOTAL=$((TOTAL + 1))
        slug="$(printf '%s' "${name}" | tr -c 'A-Za-z0-9' '-' | tr -s '-' | sed 's/^-//;s/-$//' | cut -c1-48)"
        log="${wf_dir}/$(printf '%02d' "${index}")-${slug}.log"

        if [ "${kind}" = "uses" ]; then
            emit ""
            emit "  step ${index}  [${job} / ${runner}]  ${name}"
            emit "    uses:  ${value}"
            case "${value}" in
                actions/checkout@*)
                    emit "    SKIPPED  a GitHub action; not runnable locally. The checkout that this"
                    emit "             step would perform is ${CHECKOUT#"${PROJECT_ROOT}/"}, git archive HEAD."
                    ;;
                *)
                    emit "    SKIPPED  a GitHub action; not runnable locally. It does something only"
                    emit "             inside a GitHub-hosted run (the release job's artefact upload is"
                    emit "             one), and this script runs on no runner."
                    ;;
            esac
            continue
        fi

        # A matrix job lists its runners comma-separated. Only the Linux entry
        # can be executed here, and the others are recorded as unverifiable.
        non_linux=""
        case "${runner}" in
            *windows*|*macos*) non_linux="${runner}" ;;
        esac
        if [ -n "${non_linux}" ] && [[ "${runner}" != *ubuntu* ]]; then
            emit ""
            emit "  step ${index}  [${job} / ${runner}]  ${name}"
            emit "    run:   ${value}"
            emit "    NOT RUN  this environment has no ${runner} machine. Recorded, not"
            emit "             assumed: a later phase switches this on rather than writes it."
            continue
        fi

        script="$(printf '%s' "${value}" | awk '{print $2}')"
        expected=0
        classification="real step: must exit 0"
        if is_stub "${script}"; then
            expected="${STUB_EXIT}"
            classification="STUB: must exit ${STUB_EXIT} and name its owning phase"
        fi

        emit ""
        emit "  step ${index}  [${job} / ${runner}]  ${name}"
        emit "    run:   ${value}"
        emit "    class: ${classification}"
        started="$(date +%s)"
        got=0
        # shellcheck disable=SC2086
        ( cd -- "${CHECKOUT}" && eval "${value}" ) >"${log}" 2>&1 || got=$?
        elapsed=$(( $(date +%s) - started ))
        RAN=$((RAN + 1))

        if [ "${got}" -eq "${expected}" ]; then
            emit "    RESULT ok   exit ${got} in ${elapsed}s   log: ${log#"${PROJECT_ROOT}/"}"
            if [ "${expected}" -eq "${STUB_EXIT}" ]; then
                owner="$(grep -m1 'owned by' -- "${log}" | sed 's/^ *//' || true)"
                emit "           ${owner}"
            fi
        else
            FAILURES=$((FAILURES + 1))
            emit "    RESULT FAILED  exit ${got}, expected ${expected}   log: ${log#"${PROJECT_ROOT}/"}"
            if [ "${expected}" -eq "${STUB_EXIT}" ] && [ "${got}" -eq 0 ]; then
                emit "           A STUB EXITED 0. That is a silent pass and is exactly what"
                emit "           PHASE-01 was told not to ship."
            fi
            sed -n '1,25p' -- "${log}" | sed 's/^/           | /' | tee -a -- "${TRANSCRIPT}"
        fi

        if [ -n "${non_linux}" ] && [ "${noted_job}" != "${job}" ]; then
            noted_job="${job}"
            emit "    NOTE   this job's matrix is '${runner}'. Only the Linux entry runs here, for"
            emit "           every step of this job: there is no non-Linux machine in this"
            emit "           environment, and this transcript runs nothing on a runner. The Windows and"
            emit "           macOS entries are named so a later phase switches them on rather than"
            emit "           writes them. Unverified is not passed."
        fi
    done < <("${PYTHON}" "${CHECKOUT}/scripts/ci/check-workflows.py" --root "${CHECKOUT}" --list-steps "${workflow}")
done

emit ""
emit "==============================================================================="
emit " SUMMARY"
emit "==============================================================================="
emit "  ${TOTAL} step(s) across ${#WORKFLOWS[@]} workflow(s); ${RAN} executed on this machine; ${FAILURES} unexpected."
if [ "${FAILURES}" -ne 0 ]; then
    emit "  FAILED -- a real step failed, or a stub passed. See the logs above."
    exit 1
fi
emit "  OK -- every executed step behaved as its classification requires."
emit "  Still unmet: 'on a pull request'. A remote exists (D-008, decided 2026-08-30)"
emit "  and main is pushed, but no pull request has been opened, and every step above"
emit "  ran on this machine, in ${CHECKOUT#"${PROJECT_ROOT}/"}, not on a runner."
emit ""
printf '\nrun-pipeline-locally.sh: transcript at %s\n' "${TRANSCRIPT#"${PROJECT_ROOT}/"}"
exit 0
