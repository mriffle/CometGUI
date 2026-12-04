#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-package.sh -- the release pipeline's first step: build the native
# packaged application with its bundled runtime, produce this platform's
# installer or archive, and put it with the SBOM in the release directory
# (PHASE-16 unit 8; it was a PHASE-01 stub until then).
#
#   bash scripts/ci/release-package.sh
#   bash scripts/ci/release-package.sh --help
#
# There is no second implementation of either half:
#   1. scripts/package/build-app-image.sh --online (Maven may fetch what a
#      fresh runner's _build/m2repo lacks) builds the reactor, the jlinked
#      runtime, the jpackage image and (Linux) its tar.gz with its .sha256, and
#      checks every one of them (see its header);
#   2. scripts/ci/sbom.sh generates the CycloneDX SBOM of the reactor and
#      validates its content against the POMs (scripts/ci/sbom_verify.py).
# This script then makes the release directory, afresh:
#
#   _build/release/<platform>/
#       CometGUI-<version>-linux-x86_64.tar.gz      Linux: the archive
#       CometGUI-<version>-linux-x86_64.tar.gz.sha256  and its own checksum,
#                                                   which install-archive.sh
#                                                   reads
#       CometGUI-<version>.dmg / .msi               macOS / Windows: what
#                                                   jpackage made
#       CometGUI-<version>-sbom.cdx.json            the SBOM, both formats
#       CometGUI-<version>-sbom.cdx.xml
#
# and requires every file in it to be byte-identical to what the two steps
# produced.  scripts/ci/release-checksums.sh writes SHA256SUMS over exactly
# these files; scripts/ci/release-smoke.sh installs the archive from here, so
# the smoke test runs on the artefact this step made, never a fresh build.
#
# PLATFORMS (PHASE-16 unit 9).  Linux x86-64: the archive, as above.
# Windows x64: the one .msi jpackage made with the pinned WiX, which
# build-app-image.sh checks is an MSI; release-smoke.sh installs it.  macOS
# (PHASE-16 unit 9 round 2): the one .dmg jpackage made, which
# build-app-image.sh checks is a disk image; release-smoke.sh installs the
# application from it.
#
# THE VERSION (tier 1's condition 2, 2026-12-01: every platform and every
# artefact name carries the same number).  The version is the build
# identity's, set once in pom.xml.  A release's version is three numbers and
# nothing else (no -SNAPSHOT or other suffix), because jpackage's .msi and .dmg
# carry only the numbers: with a suffix the archive's name and the
# installers' names would differ.  Anything else is refused here.
#
# Exit status: 0 the release directory holds the artefact(s) and the SBOM, as
# produced; 1 a step failed or produced something other than this expects
# (named); 2 misuse.

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"

usage() { sed -n '7,46p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
die() { printf 'release-package.sh: FAILED: %s\n' "$*" >&2; exit 1; }
case "${1:-}" in
    "") ;;
    --help|-h) usage; exit 0 ;;
    *) printf 'release-package.sh: unknown argument %s\n' "$1" >&2; usage >&2; exit 2 ;;
esac

case "$(uname -s)" in
    Linux) PLATFORM=linux ;;
    Darwin) PLATFORM=macos ;;
    MINGW*|MSYS*|CYGWIN*) PLATFORM=windows ;;
    *) die "unrecognised host $(uname -s)" ;;
esac
PACKAGE="${ROOT}/_build/package/${PLATFORM}"
SBOM_DIR="${ROOT}/_build/sbom"
OUT="${ROOT}/_build/release/${PLATFORM}"
now() { date +%s; }

sha256_of() {
    if command -v sha256sum > /dev/null 2>&1; then
        sha256sum -- "$1" | cut -d' ' -f1
    else
        shasum -a 256 -- "$1" | cut -d' ' -f1
    fi
}

rm -rf -- "${OUT}"
T0="$(now)"
printf '== 1. scripts/package/build-app-image.sh --online\n'
build_status=0
bash "${ROOT}/scripts/package/build-app-image.sh" --online || build_status=$?
[ "${build_status}" -eq 0 ] || die "scripts/package/build-app-image.sh failed, exit ${build_status} (above)"
T1="$(now)"
printf '\n== 2. scripts/ci/sbom.sh\n'
bash "${SCRIPT_DIR}/sbom.sh" || die "scripts/ci/sbom.sh failed (above)"
T2="$(now)"

printf '\n== 3. the release directory %s\n' "${OUT#"${ROOT}/"}"
[ -s "${PACKAGE}/version.txt" ] || die "build-app-image.sh wrote no ${PACKAGE}/version.txt"
VERSION="$(tr -d '\r\n' < "${PACKAGE}/version.txt")"
case "${VERSION}" in ''|*/*|*' '*) die "the version '${VERSION}' in ${PACKAGE}/version.txt cannot name a file" ;; esac
[[ "${VERSION}" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] \
    || die "the version '${VERSION}' is not a release version (three numbers, no suffix): the .msi and .dmg carry only the numbers, so the artefacts would not all carry the same one. It is set once, in pom.xml."
echo "version ${VERSION}: every artefact below carries it"
mkdir -p -- "${OUT}"

shopt -s nullglob
if [ "${PLATFORM}" = linux ]; then
    artefacts=("${PACKAGE}"/CometGUI-"${VERSION}"-linux-*.tar.gz)
    [ "${#artefacts[@]}" -eq 1 ] || die "expected one CometGUI-${VERSION}-linux-*.tar.gz in ${PACKAGE}, found ${#artefacts[@]}"
    [ -s "${artefacts[0]}.sha256" ] || die "no ${artefacts[0]}.sha256 beside the archive"
    (cd -- "${PACKAGE}" && sha256sum -c --quiet -- "$(basename -- "${artefacts[0]}").sha256") \
        || die "${artefacts[0]} does not match the checksum build-app-image.sh wrote for it"
    copies=("${artefacts[0]}" "${artefacts[0]}.sha256")
else
    # Windows: the one .msi; macOS: the one .dmg (build-app-image.sh has
    # checked it is one).
    suffix=msi
    [ "${PLATFORM}" = macos ] && suffix=dmg
    artefacts=("${PACKAGE}/image/CometGUI-${VERSION}.${suffix}")
    [ -s "${artefacts[0]}" ] || die "expected CometGUI-${VERSION}.${suffix} in ${PACKAGE}/image; it holds: $(ls -A "${PACKAGE}/image" | paste -sd' ' -)"
    [ "$(ls -A "${PACKAGE}/image" | grep -vc '\.sha256$')" -eq 1 ] \
        || die "jpackage left more than the .${suffix} in ${PACKAGE}/image: $(ls -A "${PACKAGE}/image" | paste -sd' ' -)"
    copies=("${artefacts[0]}")
fi
shopt -u nullglob
for f in "${copies[@]}"; do
    cp -- "${f}" "${OUT}/"
done
cp -- "${SBOM_DIR}/cometgui-sbom.json" "${OUT}/CometGUI-${VERSION}-sbom.cdx.json"
cp -- "${SBOM_DIR}/cometgui-sbom.xml" "${OUT}/CometGUI-${VERSION}-sbom.cdx.xml"

# Every file here is byte-identical to what its step produced, and nothing
# else is here.
expected=()
for f in "${copies[@]}"; do expected+=("$(basename -- "${f}")=$(sha256_of "${f}")"); done
expected+=("CometGUI-${VERSION}-sbom.cdx.json=$(sha256_of "${SBOM_DIR}/cometgui-sbom.json")")
expected+=("CometGUI-${VERSION}-sbom.cdx.xml=$(sha256_of "${SBOM_DIR}/cometgui-sbom.xml")")
present="$(cd -- "${OUT}" && ls -A | LC_ALL=C sort)"
wanted="$(printf '%s\n' "${expected[@]%%=*}" | LC_ALL=C sort)"
[ "${present}" = "${wanted}" ] || die "the release directory holds [$(printf '%s' "${present}" | paste -sd' ' -)], expected [$(printf '%s' "${wanted}" | paste -sd' ' -)]"
for pair in "${expected[@]}"; do
    name="${pair%%=*}"
    [ "$(sha256_of "${OUT}/${name}")" = "${pair#*=}" ] || die "${OUT}/${name} differs from what its step produced"
done
T3="$(now)"

(cd -- "${OUT}" && ls -l)
printf '\nrelease-package.sh: seconds: build-app-image %s, sbom %s, release directory %s\n' \
    "$((T1 - T0))" "$((T2 - T1))" "$((T3 - T2))"
printf 'release-package.sh: PASSED -- %s file(s) in %s\n' "${#expected[@]}" "${OUT#"${ROOT}/"}"
