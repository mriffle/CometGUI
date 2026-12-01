#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 The CometGUI authors.
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-checksums.sh -- compute the release checksums for every file
# scripts/ci/release-package.sh put in the release directory, write them
# beside the files, and verify them (PHASE-16 unit 8; it was a PHASE-01 stub
# until then).
#
#   bash scripts/ci/release-checksums.sh             write SHA256SUMS, verify it
#   bash scripts/ci/release-checksums.sh --verify    verify only (later steps)
#   bash scripts/ci/release-checksums.sh --self-test
#   bash scripts/ci/release-checksums.sh --help
#
# The release directory is _build/release/<platform>/ (linux, macos or
# windows, from uname).  Writing:
#   1. it must hold at least one artefact (CometGUI-*.tar.gz, .dmg, .pkg,
#      .msi, .exe or .deb) and the SBOM in both formats
#      (CometGUI-*-sbom.cdx.json and .xml); otherwise release-package.sh has
#      not run, and this says so;
#   2. each artefact must still be the file scripts/package/build-app-image.sh
#      made: its SHA-256 equals the one build-app-image.sh wrote beside it in
#      _build/package/<platform>/ -- an artefact altered between the two steps
#      is refused here;
#   3. the SBOM copies are validated again, by scripts/ci/sbom_verify.py
#      against the POMs, so the SBOM the checksums vouch for is one that
#      passed;
#   4. SHA256SUMS is written: one "<sha256>  <name>" line per file in the
#      directory, every file but itself, sorted by name -- the format
#      "sha256sum -c" and "shasum -a 256 -c" read;
#   5. then verified, as --verify does.
# Verifying (--verify, and step 5): every line of SHA256SUMS matches its file,
# and the directory holds exactly the files SHA256SUMS names (a file added
# after the checksums were written is as wrong as one missing).
# scripts/ci/release-smoke.sh verifies before it installs anything, so an
# artefact altered after its checksum is refused before it is used.
#
# --self-test builds a small release directory of its own (never the real
# one), writes its SHA256SUMS with the same function, and requires the
# verification to refuse each damage -- one byte of the artefact changed, the
# artefact removed, a file added, a line of SHA256SUMS removed, SHA256SUMS
# emptied, SHA256SUMS missing -- naming it, and to accept the undamaged copy.
#
# Exit status: 0 written and verified (or verified); 1 a check failed (named);
# 2 misuse or no release directory.

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
SUMS=SHA256SUMS

usage() { sed -n '7,47p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
die() { printf 'release-checksums.sh: FAILED: %s\n' "$*" >&2; exit 1; }

case "$(uname -s)" in
    Linux) PLATFORM=linux ;;
    Darwin) PLATFORM=macos ;;
    MINGW*|MSYS*|CYGWIN*) PLATFORM=windows ;;
    *) printf 'release-checksums.sh: unrecognised host %s\n' "$(uname -s)" >&2; exit 2 ;;
esac
OUT="${ROOT}/_build/release/${PLATFORM}"
PACKAGE="${ROOT}/_build/package/${PLATFORM}"
# macOS has no application to checksum yet (scripts/ci/release-macos-unbuilt.sh
# says why); the step exits 70 there, never 0.  --self-test and --help run
# anywhere.
if [ "${PLATFORM}" = macos ] && [ "$#" -eq 0 ]; then
    exec bash "${SCRIPT_DIR}/release-macos-unbuilt.sh" checksums
fi

sha256_of() {
    if command -v sha256sum > /dev/null 2>&1; then
        sha256sum -- "$1" | cut -d' ' -f1
    else
        shasum -a 256 -- "$1" | cut -d' ' -f1
    fi
}

# write_sums DIR -- SHA256SUMS over every other file in DIR, sorted by name.
write_sums() {
    local dir="$1" name tmp
    rm -f -- "${dir}/${SUMS}"
    # Written outside DIR first: a file being written in DIR would be listed.
    tmp="$(mktemp "${TMPDIR:-/tmp}/cometgui-sha256sums.XXXXXX")"
    (
        cd -- "${dir}"
        for name in $(ls -A | LC_ALL=C sort); do
            [ "${name}" != "${SUMS}" ] || continue
            [ -f "${name}" ] || { printf 'release-checksums.sh: %s/%s is not a regular file\n' "${dir}" "${name}" >&2; exit 1; }
            printf '%s  %s\n' "$(sha256_of "${name}")" "${name}"
        done
    ) > "${tmp}" || { rm -f -- "${tmp}"; return 1; }
    mv -- "${tmp}" "${dir}/${SUMS}"
    chmod 0644 "${dir}/${SUMS}"
}

# verify_sums DIR -- 0 if SHA256SUMS matches DIR exactly; else 1, each
# problem printed on its own line.
verify_sums() {
    local dir="$1" problems=0 line want name got listed present
    if [ ! -s "${dir}/${SUMS}" ]; then
        printf '  %s/%s is missing or empty\n' "${dir}" "${SUMS}"
        return 1
    fi
    while IFS= read -r line; do
        want="${line%%  *}"
        name="${line#*  }"
        if ! printf '%s' "${want}" | grep -Eq '^[0-9a-f]{64}$' || [ "${name}" = "${line}" ] || [ -z "${name}" ]; then
            printf '  a line of %s is not "<sha256>  <name>": %s\n' "${SUMS}" "${line}"
            problems=$((problems + 1))
        elif [ ! -f "${dir}/${name}" ]; then
            printf '  %s names %s, which is not in %s\n' "${SUMS}" "${name}" "${dir}"
            problems=$((problems + 1))
        else
            got="$(sha256_of "${dir}/${name}")"
            if [ "${got}" != "${want}" ]; then
                printf '  %s: SHA-256 %s, but %s says %s -- the file changed after its checksum was written\n' \
                    "${name}" "${got}" "${SUMS}" "${want}"
                problems=$((problems + 1))
            fi
        fi
    done < "${dir}/${SUMS}"
    listed="$(sed 's/^[^ ]*  //' "${dir}/${SUMS}" | LC_ALL=C sort)"
    present="$(cd -- "${dir}" && ls -A | grep -vx "${SUMS}" | LC_ALL=C sort || true)"
    for name in $(LC_ALL=C comm -13 <(printf '%s\n' "${listed}") <(printf '%s\n' "${present}")); do
        printf '  %s is in %s but %s does not name it\n' "${name}" "${dir}" "${SUMS}"
        problems=$((problems + 1))
    done
    [ "${problems}" -eq 0 ]
}

verify_release() {
    [ -d "${OUT}" ] || { printf 'release-checksums.sh: no release directory %s; run scripts/ci/release-package.sh first\n' "${OUT}" >&2; exit 2; }
    local report status=0
    report="$(verify_sums "${OUT}")" || status=$?
    if [ "${status}" -ne 0 ]; then
        printf '%s\n' "${report}" >&2
        die "${OUT#"${ROOT}/"}/${SUMS} does not match the release directory (above)"
    fi
    printf 'release-checksums.sh: verified -- %s file(s) in %s match %s\n' \
        "$(grep -c . "${OUT}/${SUMS}")" "${OUT#"${ROOT}/"}" "${SUMS}"
}

write_release() {
    [ -d "${OUT}" ] || { printf 'release-checksums.sh: no release directory %s; run scripts/ci/release-package.sh first\n' "${OUT}" >&2; exit 2; }
    shopt -s nullglob
    local artefacts=() f
    for f in "${OUT}"/CometGUI-*.tar.gz "${OUT}"/CometGUI*.dmg "${OUT}"/CometGUI*.pkg "${OUT}"/CometGUI*.msi \
        "${OUT}"/CometGUI*.exe "${OUT}"/[Cc]omet[Gg][Uu][Ii]*.deb; do
        artefacts+=("${f}")
    done
    local json=("${OUT}"/CometGUI-*-sbom.cdx.json) xml=("${OUT}"/CometGUI-*-sbom.cdx.xml)
    shopt -u nullglob
    [ "${#artefacts[@]}" -ge 1 ] || die "${OUT#"${ROOT}/"} holds no artefact; scripts/ci/release-package.sh puts it there"
    [ "${#json[@]}" -eq 1 ] && [ "${#xml[@]}" -eq 1 ] \
        || die "${OUT#"${ROOT}/"} must hold one CometGUI-*-sbom.cdx.json and one .xml (found ${#json[@]} and ${#xml[@]})"

    printf '== 1. each artefact is the one scripts/package/build-app-image.sh made\n'
    local name built
    for f in "${artefacts[@]}"; do
        name="$(basename -- "${f}")"
        if [ "${PLATFORM}" = linux ]; then built="${PACKAGE}/${name}"; else built="${PACKAGE}/image/${name}"; fi
        [ -s "${built}.sha256" ] || die "no ${built}.sha256: build-app-image.sh wrote no checksum for ${name}"
        [ "$(sha256_of "${f}")" = "$(cut -d' ' -f1 < "${built}.sha256")" ] \
            || die "${name} in the release directory has SHA-256 $(sha256_of "${f}"), and build-app-image.sh wrote $(cut -d' ' -f1 < "${built}.sha256") for it: it changed after it was built"
        printf '  %s  %s\n' "$(sha256_of "${f}")" "${name}"
    done

    printf '== 2. the SBOM beside it is valid (scripts/ci/sbom_verify.py)\n'
    local python=""
    for f in "${ROOT}/.venv/bin/python" "$(command -v python3 || true)"; do
        [ -n "${f}" ] && [ -x "${f}" ] && { python="${f}"; break; }
    done
    [ -n "${python}" ] || die "no Python 3 to run sbom_verify.py"
    PYTHONDONTWRITEBYTECODE=1 "${python}" "${SCRIPT_DIR}/sbom_verify.py" --root "${ROOT}" --json "${json[0]}" --xml "${xml[0]}" \
        || die "the SBOM in the release directory does not pass sbom_verify.py (above)"

    printf '== 3. %s\n' "${SUMS}"
    write_sums "${OUT}" || die "could not write ${OUT}/${SUMS}"
    sed 's/^/  /' "${OUT}/${SUMS}"
    printf '== 4. verify\n'
    verify_release
    printf 'release-checksums.sh: PASSED -- %s written beside the artefacts and verified\n' "${OUT#"${ROOT}/"}/${SUMS}"
}

self_test() {
    local st
    st="$(mktemp -d "${TMPDIR:-/tmp}/cometgui-release-checksums.XXXXXX")"
    # shellcheck disable=SC2064
    trap "rm -rf -- '${st}'" EXIT
    local good="${st}/good" caught=0 total=0 verdicts=()
    mkdir -p -- "${good}"
    printf 'an artefact, standing in for CometGUI-x-linux-x86_64.tar.gz\n' > "${good}/CometGUI-0.0.0-linux-x86_64.tar.gz"
    printf '{"bomFormat": "CycloneDX"}\n' > "${good}/CometGUI-0.0.0-sbom.cdx.json"
    printf '<bom/>\n' > "${good}/CometGUI-0.0.0-sbom.cdx.xml"
    write_sums "${good}"
    # case NAME EXPECTED_WORDS DAMAGE... -- a copy of the good directory,
    # damaged by the shell words given, must be refused with those words (or,
    # with no words, accepted).
    case_() {
        local name="$1" words="$2"
        shift 2
        total=$((total + 1))
        rm -rf -- "${st}/${name}"
        cp -a -- "${good}" "${st}/${name}"
        (cd -- "${st}/${name}" && eval "$*")
        local report status=0
        report="$(verify_sums "${st}/${name}")" || status=$?
        if { [ -z "${words}" ] && [ "${status}" -eq 0 ]; } \
            || { [ -n "${words}" ] && [ "${status}" -ne 0 ] && printf '%s' "${report}" | grep -q -- "${words}"; }; then
            caught=$((caught + 1))
            verdicts+=("OK      ${name}: $([ -z "${words}" ] && echo accepted || printf 'refused: %s' "$(printf '%s' "${report}" | sed 's/^ *//' | paste -sd'|' -)")")
        else
            verdicts+=("MISSED  ${name}: status ${status}, report '${report}', expected '${words:-acceptance}'")
        fi
    }
    case_ one-byte-changed "the file changed after its checksum was written" \
        "printf 'X' | dd of=CometGUI-0.0.0-linux-x86_64.tar.gz bs=1 seek=3 conv=notrunc status=none"
    case_ artefact-removed "names CometGUI-0.0.0-linux-x86_64.tar.gz, which is not in" \
        "rm CometGUI-0.0.0-linux-x86_64.tar.gz"
    case_ file-added "extra.bin is in .* but SHA256SUMS does not name it" \
        "printf 'x' > extra.bin"
    case_ line-removed "CometGUI-0.0.0-sbom.cdx.xml is in .* but SHA256SUMS does not name it" \
        "grep -v 'sbom.cdx.xml' SHA256SUMS > t.tmp; mv t.tmp SHA256SUMS"
    case_ sums-emptied "missing or empty" ": > SHA256SUMS"
    case_ sums-missing "missing or empty" "rm SHA256SUMS"
    case_ undamaged "" ":"
    printf '%s\n' "== self-test verdicts" "${verdicts[@]/#/  }"
    if [ "${caught}" -eq "${total}" ]; then
        echo "release-checksums.sh --self-test: PASSED -- $((total - 1)) damaged release directories refused, each naming its damage; the undamaged one accepted"
        return 0
    fi
    echo "release-checksums.sh --self-test: FAILED -- $((total - caught)) of ${total} case(s) not graded as expected"
    return 1
}

case "${1:-}" in
    "") [ "$#" -eq 0 ] || { usage >&2; exit 2; }; write_release ;;
    --verify) [ "$#" -eq 1 ] || { usage >&2; exit 2; }; verify_release ;;
    --self-test) [ "$#" -eq 1 ] || { usage >&2; exit 2; }; self_test ;;
    --help|-h) usage; exit 0 ;;
    *) printf 'release-checksums.sh: unknown argument %s\n' "$1" >&2; usage >&2; exit 2 ;;
esac
