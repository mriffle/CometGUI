#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# venv-bin-junction.sh -- on Windows, make the project virtualenv's programs
# reachable by the names every script here uses, .venv/bin/<program>, and
# prove that they run (PHASE-16 unit 9 round 2).
#
#   bash scripts/ci/venv-bin-junction.sh VENV          (scripts/build.sh's
#                                                      python stage calls it)
#   bash scripts/ci/venv-bin-junction.sh --self-test
#   bash scripts/ci/venv-bin-junction.sh --help
#
# WHY.  A Windows virtualenv keeps its programs in Scripts\, not bin/, and
# every script in this repository names .venv/bin/python, .venv/bin/pip and
# .venv/bin/sphinx-build.  So on Windows VENV\bin is made a directory junction
# to VENV\Scripts (mklink /J needs no privilege), and Git Bash finds
# <program>.exe for <program> through it.  On any other host this does
# nothing: the virtualenv already has bin/.
#
# THE DEFECT IT REPAIRS (release run 1, 2026-12-01, the Windows job's venv
# step): the junction was made with  cmd //c mklink /J WINBIN WINSCRIPTS  and
# cmd answered "Parameter format not correct - "D:\a\...\.venv\bin"".  Git
# Bash rewrites an argument that begins with "/" as if it were a POSIX path
# (MSYS argument conversion): "//c" was written to survive that and became
# "/c", but "/J" was not and became "J:/", so mklink was given "J:/" and two
# paths instead of the switch /J and two paths.  The cause is the conversion,
# so it is turned off for this one command -- MSYS_NO_PATHCONV=1 (Git for
# Windows) and MSYS2_ARG_CONV_EXCL='*' (MSYS2) -- and cmd is given /c, mklink,
# /J and the two Windows paths (cygpath -w) exactly as written here.
#
# THE PROOF, on the runner: after the junction is made (or found), VENV/bin/
# python and VENV/bin/pip are RUN by those names and must print their
# versions; scripts/build.sh's python stage then runs VENV/bin/sphinx-build
# --version by the name docs-build.sh uses.  Any of them failing fails the
# step.  Nothing is skipped on Windows.
#
# --self-test runs the Windows path on this host with stand-ins for uname,
# cygpath and cmd that record exactly what cmd was given and in which
# environment, and requires: cmd received the four arguments /c mklink /J
# and the two Windows paths, with path conversion off; the programs ran
# through bin; and the two ways release run 1's command could go wrong are
# each refused (a stand-in cmd that, like the runner's, sees a rewritten
# "J:/"; a junction whose python does not run).
#
# Exit status: 0 done (or nothing to do) and the programs ran; 1 refused
# (named); 2 misuse.

set -Eeuo pipefail

usage() { sed -n '7,48p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
die() { printf 'venv-bin-junction.sh: FAILED: %s\n' "$*" >&2; exit 1; }

junction() {
    local venv="$1" tool
    case "$(uname -s)" in
        MINGW*|MSYS*|CYGWIN*) ;;
        *) echo "venv-bin-junction.sh: not Windows; ${venv}/bin is the virtualenv's own"; return 0 ;;
    esac
    [ -d "${venv}/Scripts" ] || die "the Windows virtualenv ${venv} has no Scripts directory"
    if [ -e "${venv}/bin" ]; then
        echo "venv-bin-junction.sh: ${venv}/bin exists"
    else
        local link target
        link="$(cygpath -w "${venv}/bin")"
        target="$(cygpath -w "${venv}/Scripts")"
        echo "venv-bin-junction.sh: cmd /c mklink /J ${link} ${target}"
        MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL='*' cmd /c mklink /J "${link}" "${target}" \
            || die "could not make the junction ${link} -> ${target} (cmd's own message is above)"
    fi
    for tool in python pip; do
        "${venv}/bin/${tool}" --version \
            || die "${venv}/bin/${tool} does not run through the junction; every later step names it so"
    done
    echo "venv-bin-junction.sh: ${venv}/bin/python and ${venv}/bin/pip run"
}

self_test() {
    local st
    st="$(mktemp -d "${TMPDIR:-/tmp}/venv-bin-junction-selftest.XXXXXX")"
    # shellcheck disable=SC2064
    trap "rm -rf -- '${st}'" RETURN
    mkdir -p -- "${st}/fake"
    printf '#!/usr/bin/env bash\necho MINGW64_NT-10.0-20348\n' > "${st}/fake/uname"
    # cygpath -w PATH -> D:\<path with backslashes>, as on the runner.
    printf '#!/usr/bin/env bash\n[ "$1" = -w ] || exit 2\nprintf "D:%%s\\n" "$(printf %%s "$2" | tr / "\\\\\\\\")"\n' > "${st}/fake/cygpath"
    # cmd: record what it was given and whether conversion was off; then do
    # what mklink /J does (a link VENV/bin -> Scripts) only if it was given
    # exactly /c mklink /J LINK TARGET.  MODE=rewrite plays the runner's Git
    # Bash with conversion ON: "/J" arrives as "J:/".
    cat > "${st}/fake/cmd" <<'CMD'
#!/usr/bin/env bash
args=("$@")
# MODE=rewrite: Git Bash's argument conversion, as the runner applied it
# unless it is turned off -- "//c" becomes "/c", and "/J" (a slash and one
# letter, read as a drive) becomes "J:/".
if [ "${MODE:-}" = rewrite ] && [ "${MSYS_NO_PATHCONV:-}" != 1 ]; then
    for i in "${!args[@]}"; do
        case "${args[$i]}" in
            //*) args[$i]="${args[$i]#/}" ;;
            /[A-Za-z]) args[$i]="${args[$i]#/}:/" ;;
        esac
    done
fi
{ printf '%s\n' "${args[@]}"; echo "MSYS_NO_PATHCONV=${MSYS_NO_PATHCONV:-}"; echo "MSYS2_ARG_CONV_EXCL=${MSYS2_ARG_CONV_EXCL:-}"; } > "${RECORD}"
if [ "${#args[@]}" -eq 5 ] && [ "${args[0]}" = /c ] && [ "${args[1]}" = mklink ] && [ "${args[2]}" = /J ]; then
    ln -s Scripts "${VENV_POSIX}/bin"
    exit 0
fi
echo "Parameter format not correct - \"${args[3]:-}\"." >&2
exit 1
CMD
    chmod +x "${st}/fake/"*
    local verdicts=() missed=0
    run_case() {
        # run_case NAME WANT(0|1) MODE PYTHON_RUNS(yes|no)
        local name="$1" want="$2" mode="$3" runs="$4" venv="${st}/$1/.venv" rc=0
        mkdir -p -- "${venv}/Scripts"
        if [ "${runs}" = yes ]; then
            printf '#!/usr/bin/env bash\necho "Python 3.12.10"\n' > "${venv}/Scripts/python"
        else
            printf '#!/usr/bin/env bash\nexit 9\n' > "${venv}/Scripts/python"
        fi
        printf '#!/usr/bin/env bash\necho "pip 25.0"\n' > "${venv}/Scripts/pip"
        chmod +x "${venv}/Scripts/"*
        PATH="${st}/fake:${PATH}" RECORD="${st}/${name}.record" VENV_POSIX="${venv}" MODE="${mode}" \
            bash "${BASH_SOURCE[0]}" "${venv}" > "${st}/${name}.log" 2>&1 || rc=$?
        local ok=1
        [ "$(( rc != 0 ))" -eq "${want}" ] || ok=0
        if [ "${want}" -eq 0 ]; then
            local expected
            expected="$(printf '%s\n' /c mklink /J "D:$(printf %s "${venv}/bin" | tr / '\\')" \
                "D:$(printf %s "${venv}/Scripts" | tr / '\\')" MSYS_NO_PATHCONV=1 'MSYS2_ARG_CONV_EXCL=*')"
            [ "$(cat "${st}/${name}.record" 2>/dev/null)" = "${expected}" ] || ok=0
            grep -q 'bin/python and .*bin/pip run' "${st}/${name}.log" || ok=0
        fi
        if [ "${ok}" -eq 1 ]; then
            verdicts+=("OK      ${name}: exit ${rc}")
        else
            verdicts+=("MISSED  ${name}: exit ${rc}, expected $([ "${want}" -eq 0 ] && echo success || echo refusal); log: $(tr '\n' '|' < "${st}/${name}.log")")
            missed=$((missed + 1))
        fi
    }
    run_case made 0 rewrite yes          # conversion off: cmd gets /J itself
    run_case python-broken 1 rewrite no  # the junction made, python does not run
    # Release run 1's command, kept here as data: with conversion on, "/J"
    # arrives as "J:/" and cmd refuses, which this script must report.
    local old="${st}/old.sh"
    sed 's|MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL=.\*. cmd /c mklink /J|cmd //c mklink /J|' "${BASH_SOURCE[0]}" > "${old}"
    grep -q 'cmd //c mklink /J' "${old}" || die "self-test: could not make release run 1's form of the command"
    mkdir -p -- "${st}/run1/.venv/Scripts"
    printf '#!/usr/bin/env bash\necho "Python 3.12.10"\n' > "${st}/run1/.venv/Scripts/python"
    printf '#!/usr/bin/env bash\necho "pip 25.0"\n' > "${st}/run1/.venv/Scripts/pip"
    chmod +x "${st}/run1/.venv/Scripts/"*
    local rc=0
    PATH="${st}/fake:${PATH}" RECORD="${st}/run1.record" VENV_POSIX="${st}/run1/.venv" MODE=rewrite \
        bash "${old}" "${st}/run1/.venv" > "${st}/run1.log" 2>&1 || rc=$?
    if [ "${rc}" -ne 0 ] && grep -q 'Parameter format not correct' "${st}/run1.log"; then
        verdicts+=("OK      release-run-1-form: refused, as on the runner: $(grep -m1 'Parameter format' "${st}/run1.log")")
    else
        verdicts+=("MISSED  release-run-1-form: exit ${rc}; the stand-in did not reproduce the runner's refusal")
        missed=$((missed + 1))
    fi
    printf '  %s\n' "${verdicts[@]}"
    [ "${missed}" -eq 0 ] || { echo "venv-bin-junction.sh --self-test: FAILED -- ${missed} case(s) not graded as expected"; return 1; }
    echo "venv-bin-junction.sh --self-test: PASSED -- ${#verdicts[@]} cases (the junction made with conversion off and the programs run; a python that does not run refused; release run 1's form refused as on the runner)"
}

case "${1:-}" in
    --help|-h) usage; exit 0 ;;
    --self-test) [ "$#" -eq 1 ] || { usage >&2; exit 2; }; self_test ;;
    ''|-*) usage >&2; exit 2 ;;
    *) [ "$#" -eq 1 ] || { usage >&2; exit 2; }; junction "$1" ;;
esac
