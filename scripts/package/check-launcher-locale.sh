#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# check-launcher-locale.sh -- test the Linux launcher's locale decision
# (packaging/linux/CometGUI.sh, installed as CometGUI/bin/CometGUI) against
# the JVM it is there for (PHASE-16 unit 8).
#
#   bash scripts/package/check-launcher-locale.sh LAUNCHER JAVA
#   bash scripts/package/check-launcher-locale.sh --self-test
#   bash scripts/package/check-launcher-locale.sh --help
#
# LAUNCHER is the launcher script to test (an image's bin/CometGUI, or
# packaging/linux/CometGUI.sh); JAVA is the java whose sun.jnu.encoding
# decides (an image's lib/runtime/bin/java).  The launcher is copied into a
# directory of this script's own as bin/CometGUI, beside a lib/CometGUI that
# stands in for jpackage's native launcher: it runs JAVA, which reports its
# sun.jnu.encoding, and prints the locale variables and the arguments it was
# given.  So every row below is graded on what the JVM itself reports in the
# environment the launcher made -- not on what the launcher meant to do.
#
# THE ROWS (each prints [PASS] or [FAIL] with a diagnostic; exit 1 if any
# failed):
#   L1  no locale variable at all             -> UTF-8, by LC_CTYPE alone
#   L2  LANG=C                                -> UTF-8, by LC_CTYPE; LANG kept
#   L3  LANG=POSIX                            -> as L2
#   L4  LC_ALL=POSIX                          -> UTF-8, by LC_ALL
#   L5  LC_ALL=C                              -> as L4
#   L6  LANG=C LC_CTYPE=POSIX                 -> UTF-8, LC_CTYPE replaced
#   L7  LANG=zz_ZZ.UTF-8 (not on this machine; the C library then falls back
#       to "C" for every category, so LC_CTYPE alone cannot work) -> UTF-8, by
#       LC_ALL
#   L8  LANG=C.UTF-8                          -> UTF-8, environment unchanged
#   L9  LC_ALL=C.UTF-8 LANG=C                 -> UTF-8, environment unchanged
#   L10 arguments with a space, an accented letter and a dollar sign reach
#       the native launcher byte for byte
#   L11 started through a symbolic link from another directory           -> UTF-8
#   L12 no "locale" program on PATH, no locale variable -> UTF-8, by LC_ALL
#   L13 no "locale" program on PATH, LANG=C.UTF-8 -> environment unchanged
#   L14 a machine with no UTF-8 locale at all (a "locale" that never says
#       UTF-8) -> the native launcher still starts, and the launcher said so
#       once on standard error
#   L15 lib/CometGUI missing -> exit 127, naming it
# and every row but L14 and L15: the launcher printed nothing.
#
# --self-test runs the rows over damaged copies of packaging/linux/CometGUI.sh
# and requires each damage to be caught by the rows that exist to catch it,
# then the undamaged file to pass them all, with the project runtime's java
# (the JDK of tools/env.sh).

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
SOURCE="${ROOT}/packaging/linux/CometGUI.sh"

usage() { sed -n '7,46p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
die() { printf 'check-launcher-locale.sh: %s\n' "$*" >&2; exit 2; }

# ===========================================================================
# The rows.
# ===========================================================================
check() {
    local launcher="$1" java="$2"
    [ -f "${launcher}" ] || die "no launcher script at ${launcher}"
    [ -x "${java}" ] || die "no java at ${java}"
    local work
    work="$(mktemp -d "${TMPDIR:-/tmp}/cometgui-launcher-locale.XXXXXX")"
    # shellcheck disable=SC2064
    trap "rm -rf -- '${work}'" EXIT
    mkdir -p -- "${work}/app/bin" "${work}/app/lib" "${work}/elsewhere" "${work}/no-locale-path" "${work}/fake-locale-path"
    cp -- "${launcher}" "${work}/app/bin/CometGUI"
    chmod 0755 "${work}/app/bin/CometGUI"
    # The stand-in for jpackage's native launcher: what the JVM reports, then
    # the variables and the arguments.
    local sed
    sed="$(command -v sed)"
    cat > "${work}/app/lib/CometGUI" <<EOF
#!/bin/sh
jnu=\$("${java}" -XshowSettings:properties -version 2>&1 | "${sed}" -n 's/^ *sun\\.jnu\\.encoding = //p')
printf 'jnu=%s\n' "\$jnu"
printf 'LC_ALL=%s\n' "\${LC_ALL-<unset>}"
printf 'LC_CTYPE=%s\n' "\${LC_CTYPE-<unset>}"
printf 'LANG=%s\n' "\${LANG-<unset>}"
for a in "\$@"; do printf 'arg=[%s]\n' "\$a"; done
EOF
    chmod 0755 "${work}/app/lib/CometGUI"
    ln -s "${work}/app/bin/CometGUI" "${work}/elsewhere/cometgui"
    # A PATH with what the launcher needs but no locale program.
    ln -s "$(command -v readlink)" "${work}/no-locale-path/readlink"
    ln -s "$(command -v readlink)" "${work}/fake-locale-path/readlink"
    # A locale program on a machine with no UTF-8 locale at all.
    printf '#!/bin/sh\necho ANSI_X3.4-1968\n' > "${work}/fake-locale-path/locale"
    chmod 0755 "${work}/fake-locale-path/locale"

    local failures=0 total=0
    pass() { total=$((total + 1)); printf '[PASS] %s\n' "$*"; }
    fail() { total=$((total + 1)); failures=$((failures + 1)); printf '[FAIL] %s\n' "$*"; }

    # run ID PATH COMMAND [ENV...] -- start the launcher with exactly ENV and
    # PATH; the native's report in ${out}, standard error in ${err}, status in
    # ${status}.
    local out err status
    run() {
        local id="$1" path="$2" command="$3"
        shift 3
        status=0
        out="$(env -i PATH="${path}" "$@" "${command}" 2> "${work}/${id}.err")" || status=$?
        err="$(cat "${work}/${id}.err")"
    }
    field() { printf '%s\n' "${out}" | sed -n "s/^$1=//p"; }
    # expect ID DESCRIPTION LC_ALL LC_CTYPE LANG -- graded on the JVM's own
    # sun.jnu.encoding, the three variables the native was given, the status
    # and the launcher's silence.
    expect() {
        local id="$1" what="$2" want_all="$3" want_ctype="$4" want_lang="$5"
        local got="jnu=$(field jnu) LC_ALL=$(field LC_ALL) LC_CTYPE=$(field LC_CTYPE) LANG=$(field LANG)"
        local want="jnu=UTF-8 LC_ALL=${want_all} LC_CTYPE=${want_ctype} LANG=${want_lang}"
        if [ "${status}" -eq 0 ] && [ "${got}" = "${want}" ] && [ -z "${err}" ]; then
            pass "${id} ${what}: ${got}"
        else
            fail "${id} ${what}: got ${got}, status ${status}, standard error '${err}'; expected ${want}, status 0, nothing printed"
        fi
    }
    local std_path="/usr/bin:/bin" launcher_path="${work}/app/bin/CometGUI"

    run L1 "${std_path}" "${launcher_path}"
    expect L1 "no locale variable" "<unset>" "C.UTF-8" "<unset>"
    run L2 "${std_path}" "${launcher_path}" LANG=C
    expect L2 "LANG=C" "<unset>" "C.UTF-8" "C"
    run L3 "${std_path}" "${launcher_path}" LANG=POSIX
    expect L3 "LANG=POSIX" "<unset>" "C.UTF-8" "POSIX"
    run L4 "${std_path}" "${launcher_path}" LC_ALL=POSIX
    expect L4 "LC_ALL=POSIX" "C.UTF-8" "<unset>" "<unset>"
    run L5 "${std_path}" "${launcher_path}" LC_ALL=C
    expect L5 "LC_ALL=C" "C.UTF-8" "<unset>" "<unset>"
    run L6 "${std_path}" "${launcher_path}" LANG=C LC_CTYPE=POSIX
    expect L6 "LANG=C LC_CTYPE=POSIX" "<unset>" "C.UTF-8" "C"
    if env -i LANG=zz_ZZ.UTF-8 locale charmap 2>&1 | grep -q 'Cannot set'; then
        run L7 "${std_path}" "${launcher_path}" LANG=zz_ZZ.UTF-8
        expect L7 "LANG=zz_ZZ.UTF-8, a locale this machine does not have" "C.UTF-8" "<unset>" "zz_ZZ.UTF-8"
    else
        fail "L7 the precondition: 'locale charmap' under LANG=zz_ZZ.UTF-8 did not warn that it could not set the locale, so this row cannot show what it is for"
    fi
    run L8 "${std_path}" "${launcher_path}" LANG=C.UTF-8
    expect L8 "LANG=C.UTF-8, the user's own UTF-8 locale" "<unset>" "<unset>" "C.UTF-8"
    run L9 "${std_path}" "${launcher_path}" LC_ALL=C.UTF-8 LANG=C
    expect L9 "LC_ALL=C.UTF-8 LANG=C" "C.UTF-8" "<unset>" "C"

    status=0
    out="$(env -i PATH="${std_path}" "${launcher_path}" 'two words' 'protéomique' '$HOME' '' 2> "${work}/L10.err")" || status=$?
    local args
    args="$(printf '%s\n' "${out}" | sed -n 's/^arg=//p' | paste -sd'|' -)"
    if [ "${status}" -eq 0 ] && [ "${args}" = '[two words]|[protéomique]|[$HOME]|[]' ] && [ ! -s "${work}/L10.err" ]; then
        pass "L10 arguments byte for byte: ${args}"
    else
        fail "L10 arguments byte for byte: got ${args} (status ${status}); expected [two words]|[protéomique]|[\$HOME]|[]"
    fi

    run L11 "${std_path}" "${work}/elsewhere/cometgui"
    expect L11 "started through a symbolic link" "<unset>" "C.UTF-8" "<unset>"
    run L12 "${work}/no-locale-path" "${launcher_path}"
    expect L12 "no locale program, no locale variable" "C.UTF-8" "<unset>" "<unset>"
    run L13 "${work}/no-locale-path" "${launcher_path}" LANG=C.UTF-8
    expect L13 "no locale program, LANG=C.UTF-8" "<unset>" "<unset>" "C.UTF-8"

    run L14 "${work}/fake-locale-path" "${launcher_path}"
    if [ "${status}" -eq 0 ] && [ -n "$(field jnu)" ] && [ "$(printf '%s\n' "${err}" | grep -c 'no UTF-8 locale')" -eq 1 ]; then
        pass "L14 no UTF-8 locale on the machine: the native launcher started (jnu=$(field jnu)) and the launcher said: ${err}"
    else
        fail "L14 no UTF-8 locale on the machine: status ${status}, jnu=$(field jnu), standard error '${err}'; expected the native launcher to start and one warning naming 'no UTF-8 locale'"
    fi

    mv -- "${work}/app/lib/CometGUI" "${work}/app/lib/CometGUI.away"
    run L15 "${std_path}" "${launcher_path}"
    if [ "${status}" -eq 127 ] && printf '%s' "${err}" | grep -q "lib/CometGUI is missing"; then
        pass "L15 the native launcher missing: exit 127: ${err}"
    else
        fail "L15 the native launcher missing: status ${status}, standard error '${err}'; expected 127 naming lib/CometGUI"
    fi
    mv -- "${work}/app/lib/CometGUI.away" "${work}/app/lib/CometGUI"

    if [ "${failures}" -eq 0 ]; then
        echo "check-launcher-locale.sh: PASSED -- ${total} row(s) on ${launcher}"
        return 0
    fi
    echo "check-launcher-locale.sh: FAILED -- ${failures} of ${total} row(s) on ${launcher}"
    return 1
}

# ===========================================================================
# The self-test: damaged launchers, each caught by its rows.
# ===========================================================================
self_test() {
    # shellcheck disable=SC1091
    . "${ROOT}/tools/env.sh"
    local java="${JAVA_HOME}/bin/java"
    [ -f "${SOURCE}" ] || die "no ${SOURCE}"
    local st
    st="$(mktemp -d "${TMPDIR:-/tmp}/cometgui-launcher-locale-selftest.XXXXXX")"
    # shellcheck disable=SC2064
    trap "rm -rf -- '${st}'" EXIT
    local caught=0 missed=0 total=0 verdicts=()

    # variant NAME PYTHON_REPLACEMENT -- a copy of the launcher with one
    # replacement made, refused if the replacement changed nothing.
    variant() {
        local name="$1" old="$2" new="$3"
        python3 - "${SOURCE}" "${st}/${name}.sh" "${old}" "${new}" <<'PY' || die "variant ${name}: its anchor is not in ${SOURCE}"
import sys
source, target, old, new = sys.argv[1:5]
text = open(source, encoding="utf-8").read()
if text.count(old) != 1:
    sys.exit(1)
open(target, "w", encoding="utf-8").write(text.replace(old, new))
PY
    }
    # expect_rows NAME FILE ID... -- the rows must fail exactly where named
    # (and the run must fail); with no ID, every row must pass.
    expect_rows() {
        local name="$1" file="$2"
        shift 2
        total=$((total + 1))
        local status=0
        (check "${file}" "${java}") > "${st}/${name}.log" 2>&1 || status=$?
        sed 's/^/    /' "${st}/${name}.log" | grep -E '^\s+\[FAIL\]' || true
        local ok=1 id failed
        failed="$(sed -n 's/^\[FAIL\] \(L[0-9]*\) .*/\1/p' "${st}/${name}.log" | paste -sd' ' -)"
        if [ "$#" -eq 0 ]; then
            [ "${status}" -eq 0 ] && grep -q 'PASSED' "${st}/${name}.log" || ok=0
        else
            [ "${status}" -eq 1 ] || ok=0
            [ "${failed}" = "$*" ] || ok=0
        fi
        if [ "${ok}" -eq 1 ]; then
            caught=$((caught + 1))
            verdicts+=("OK      ${name}: $([ "$#" -eq 0 ] && echo 'every row passed' || echo "caught by ${failed}")")
        else
            missed=$((missed + 1))
            verdicts+=("MISSED  ${name}: failed rows '${failed}', expected '$*' (exit ${status}; ${st}/${name}.log)")
        fi
    }

    printf '\n######## the repair removed: the launcher as jpackage left it, a plain exec\n'
    # Everything after the native launcher's own check is the repair; without
    # it the file is a plain exec, which is what jpackage's launcher amounts to.
    cut_repair() {
        python3 - "${SOURCE}" "$1" "$2" <<'PY'
import sys
source, target, before_exec = sys.argv[1:4]
t = open(source, encoding="utf-8").read()
start = t.index("# utf8 TEXT")
end = t.index('exec "$native" "$@"')
open(target, "w", encoding="utf-8").write(t[:start] + before_exec + t[end:])
PY
    }
    cut_repair "${st}/no-repair.sh" ""
    expect_rows no-repair "${st}/no-repair.sh" L1 L2 L3 L4 L5 L6 L7 L11 L12 L14

    printf '\n######## the inert remedy: -Dsun.jnu.encoding=UTF-8 in the environment instead of a locale\n'
    cut_repair "${st}/inert.sh" $'JAVA_TOOL_OPTIONS=-Dsun.jnu.encoding=UTF-8\nexport JAVA_TOOL_OPTIONS\n'
    expect_rows inert "${st}/inert.sh" L1 L2 L3 L4 L5 L6 L7 L11 L12 L14

    printf '\n######## "locale charmap" believed when it also warned (its standard error dropped)\n'
    python3 - "${SOURCE}" "${st}/stderr-dropped.sh" <<'PY'
import sys
t = open(sys.argv[1], encoding="utf-8").read()
assert t.count("locale charmap 2>&1)") == 3
open(sys.argv[2], "w", encoding="utf-8").write(t.replace("locale charmap 2>&1)", "locale charmap 2>/dev/null)"))
PY
    expect_rows stderr-dropped "${st}/stderr-dropped.sh" L7

    printf '\n######## LC_ALL always set: the user'"'"'s language not kept\n'
    variant always-lc-all '        if [ -z "${LC_ALL-}" ]; then' '        if false; then'
    expect_rows always-lc-all "${st}/always-lc-all.sh" L1 L2 L3 L6 L11

    printf '\n######## a UTF-8 locale overridden anyway\n'
    variant overrides 'if ! utf8 "$(locale charmap 2>&1)"; then' 'if true; then'
    expect_rows overrides "${st}/overrides.sh" L8

    printf '\n######## the arguments re-split\n'
    variant resplit 'exec "$native" "$@"' 'exec "$native" $*'
    expect_rows resplit "${st}/resplit.sh" L10

    printf '\n######## the launcher found from $0 without resolving a link\n'
    variant no-readlink 'self=$(readlink -f -- "$0" 2>/dev/null) || self=' 'self='
    expect_rows no-readlink "${st}/no-readlink.sh" L11

    printf '\n######## no warning when no UTF-8 locale exists\n'
    variant silent '            echo "CometGUI: warning: this computer offers no UTF-8 locale' '            : "CometGUI: warning: this computer offers no UTF-8 locale'
    expect_rows silent "${st}/silent.sh" L14

    printf '\n######## the undamaged launcher\n'
    expect_rows undamaged "${SOURCE}"

    printf '\n== self-test verdicts\n'
    printf '  %s\n' "${verdicts[@]}"
    if [ "${missed}" -eq 0 ] && [ "${caught}" -eq "${total}" ]; then
        echo "check-launcher-locale.sh --self-test: PASSED -- $((total - 1)) damaged launcher(s) each caught by its rows, the undamaged one passed every row"
        return 0
    fi
    echo "check-launcher-locale.sh --self-test: FAILED -- ${missed} of ${total} variant(s) not graded as expected"
    return 1
}

case "${1:-}" in
    --help|-h) usage; exit 0 ;;
    --self-test) [ "$#" -eq 1 ] || die "--self-test takes no other argument"; self_test ;;
    "") usage >&2; exit 2 ;;
    *) [ "$#" -eq 2 ] || { usage >&2; exit 2; }; check "$1" "$2" ;;
esac
