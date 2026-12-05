#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-notices.sh -- verify, by opening the BUILT PACKAGE, that it carries
# CometGUI's LICENSE and the third-party notices (PHASE-16 unit 16f; tier 1's
# ruling of 2026-12-05, p16b-owner-1205b, item 3: "A release check fails when
# a package lacks them").
#
#   bash scripts/ci/release-notices.sh             this runner's package in
#                                                  _build/release/<platform>/
#   bash scripts/ci/release-notices.sh ARTEFACT    a Linux .tar.gz, or a Linux
#                                                  application image directory
#   bash scripts/ci/release-notices.sh --self-test damaged small packages, each
#                                                  refused; clean ones accepted
#   bash scripts/ci/release-notices.sh --help
#
# WHAT THE PACKAGES CARRY.  scripts/package/build-app-image.sh stages the
# repository's LICENSE and packaging/THIRD-PARTY-NOTICES.txt into jpackage's
# --input beside the JARs, so on every platform they are in the application
# folder: Linux CometGUI/lib/app/, Windows app\ in the install folder, macOS
# CometGUI.app/Contents/app/.
#
# HOW EACH PACKAGE IS OPENED (no package is installed for this check), after
# release-checksums.sh --verify, so that the package read is the one
# SHA256SUMS vouches for:
#   * Linux: the .tar.gz in _build/release/linux/, read in place;
#   * Windows: the .msi in _build/release/windows/, unpacked by an
#     administrative install (msiexec /a, which extracts and registers
#     nothing), the folder holding CometGUI.exe read with the Windows layout --
#     as release-no-test-bridge.sh does;
#   * macOS: the .dmg in _build/release/macos/, attached read-only (hdiutil
#     attach -readonly -nobrowse), CometGUI.app/Contents read with the macOS
#     layout, then detached -- as release-no-test-bridge.sh does.
# scripts/ci/release_notices.py then reads the files.
#
# WHAT FAILS IT, naming the package and the file: LICENSE absent, or not
# byte-identical (SHA-256) to the repository's, or the repository's not the
# canonical GPL-3.0 that scripts/verify-license.sh pins; the notices file
# absent, empty, not byte-identical to packaging/THIRD-PARTY-NOTICES.txt, or
# lacking any required component's entry (CometGUI, AtlantaFX 2.1.0, Java
# runtime, jpackage launcher, Comet parameter text: each its heading, its
# Licence: line, its landmarks, and AtlantaFX's and Comet's licence texts by
# the SHA-256 of their upstream text); the runtime's legal/java.base/LICENSE,
# to which the notices point, absent; and any spectrum or K562 file in the
# package or in a JAR of its application folder.  It prints what it read and
# counts it; a package with no file is exit 2, never a pass.
#
# Exit status: 0 the package carries both, checked; 1 a check failed (named);
# 2 misuse, or nothing read.

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
CHECKER="${SCRIPT_DIR}/release_notices.py"
WORK_ROOT="${ROOT}/_build/release-notices"

usage() { sed -n '7,52p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
die() { printf 'release-notices.sh: %s\n' "$1" >&2; exit "${2:-2}"; }
export PYTHONDONTWRITEBYTECODE=1

case "$(uname -s)" in
    Linux) PLATFORM=linux ;;
    Darwin) PLATFORM=macos ;;
    MINGW*|MSYS*|CYGWIN*) PLATFORM=windows ;;
    *) die "unrecognised host $(uname -s)" ;;
esac

PYTHON=""
for candidate in "${ROOT}/.venv/bin/python" "$(command -v python3 || true)"; do
    [ -n "${candidate}" ] && [ -x "${candidate}" ] && { PYTHON="${candidate}"; break; }
done
[ -n "${PYTHON}" ] || die "no Python 3"
[ -f "${CHECKER}" ] || die "scripts/ci/release_notices.py is missing"

case "${1:-}" in
    --help|-h) usage; exit 0 ;;
    --self-test)
        [ "$#" -eq 1 ] || die "--self-test takes no other argument"
        [ -f "${ROOT}/tools/env.sh" ] || die "tools/env.sh is missing; run scripts/feasibility/install-toolchain.sh"
        # shellcheck disable=SC1091
        . "${ROOT}/tools/env.sh"
        [ -s "${JAVA_HOME}/legal/java.base/LICENSE" ] || die "the project JDK has no legal/java.base/LICENSE" 1
        exec "${PYTHON}" -I "${CHECKER}" --root "${ROOT}" --self-test --jdk-legal "${JAVA_HOME}/legal/java.base/LICENSE" ;;
    -*) die "unknown option $1 (try --help)" ;;
    "") ;;
    *)
        [ "$#" -eq 1 ] || die "one artefact at a time"
        case "$1" in
            *.tar.gz|*.tgz) exec "${PYTHON}" -I "${CHECKER}" --root "${ROOT}" --archive "$1" ;;
        esac
        [ -d "$1" ] || die "no artefact at $1"
        image="$1"
        [ -d "${image}/CometGUI/lib/app" ] && image="${image}/CometGUI"
        exec "${PYTHON}" -I "${CHECKER}" --root "${ROOT}" --image "${image}" --layout linux ;;
esac

printf '== 1. the release directory matches SHA256SUMS (release-checksums.sh --verify)\n'
bash "${SCRIPT_DIR}/release-checksums.sh" --verify || die "release-checksums.sh --verify failed (above)" 1
OUT="${ROOT}/_build/release/${PLATFORM}"

case "${PLATFORM}" in
    linux)
        shopt -s nullglob
        archives=("${OUT}"/CometGUI-*-linux-x86_64.tar.gz)
        shopt -u nullglob
        [ "${#archives[@]}" -eq 1 ] || die "expected one CometGUI-*-linux-x86_64.tar.gz in _build/release/linux, found ${#archives[@]}" 1
        printf '== 2. %s, read in place\n' "$(basename -- "${archives[0]}")"
        status=0
        "${PYTHON}" -I "${CHECKER}" --root "${ROOT}" --archive "${archives[0]}" \
            --label "$(basename -- "${archives[0]}")" || status=$?
        exit "${status}" ;;
    macos)
        shopt -s nullglob
        images=("${OUT}"/CometGUI-*.dmg)
        shopt -u nullglob
        [ "${#images[@]}" -eq 1 ] || die "expected one CometGUI-*.dmg in _build/release/macos, found ${#images[@]}" 1
        mount_point="${WORK_ROOT}/dmg-mount"
        rm -rf -- "${mount_point}"
        mkdir -p -- "${mount_point}"
        printf '== 2. hdiutil attach -readonly -nobrowse %s\n' "$(basename -- "${images[0]}")"
        hdiutil attach -readonly -nobrowse -noautoopen -mountpoint "${mount_point}" "${images[0]}" \
            || die "hdiutil could not attach ${images[0]}" 1
        status=0
        if [ -d "${mount_point}/CometGUI.app/Contents" ]; then
            "${PYTHON}" -I "${CHECKER}" --root "${ROOT}" --image "${mount_point}/CometGUI.app/Contents" \
                --layout macos --label "$(basename -- "${images[0]}")" || status=$?
        else
            printf 'release-notices.sh: the disk image holds no CometGUI.app: %s\n' "$(ls -A "${mount_point}" | paste -sd' ' -)" >&2
            status=1
        fi
        hdiutil detach "${mount_point}" || { printf 'release-notices.sh: hdiutil could not detach %s\n' "${mount_point}" >&2; status=1; }
        exit "${status}" ;;
    windows)
        shopt -s nullglob
        installers=("${OUT}"/CometGUI-*.msi)
        shopt -u nullglob
        [ "${#installers[@]}" -eq 1 ] || die "expected one CometGUI-*.msi in _build/release/windows, found ${#installers[@]}" 1
        unpacked="${WORK_ROOT}/msi-admin"
        rm -rf -- "${unpacked}"
        mkdir -p -- "${unpacked}"
        printf '== 2. msiexec /a %s TARGETDIR=%s\n' "$(basename -- "${installers[0]}")" "${unpacked}"
        MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL='*' msiexec /a "$(cygpath -w -- "${installers[0]}")" /qn TARGETDIR="$(cygpath -w -- "${unpacked}")" \
            || die "msiexec /a could not unpack ${installers[0]}" 1
        launchers="$(find "${unpacked}" -name CometGUI.exe -type f)"
        [ "$(printf '%s\n' "${launchers}" | grep -c .)" -eq 1 ] \
            || die "expected one CometGUI.exe in the unpacked MSI, found: ${launchers:-none}" 1
        status=0
        "${PYTHON}" -I "${CHECKER}" --root "${ROOT}" --image "$(dirname -- "${launchers}")" \
            --layout windows --label "$(basename -- "${installers[0]}")" || status=$?
        rm -rf -- "${unpacked}"
        exit "${status}" ;;
esac
