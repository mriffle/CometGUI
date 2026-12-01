#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 The CometGUI authors.
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-smoke.sh -- the release pipeline's clean-home packaged smoke test,
# run against the exact artefact scripts/ci/release-package.sh put in the
# release directory (PHASE-16 unit 8; a stub from PHASE-01, re-worded by
# PHASE-14 unit 9, until then).
#
#   bash scripts/ci/release-smoke.sh
#   bash scripts/ci/release-smoke.sh --help
#
# On Linux:
#   1. scripts/ci/release-checksums.sh --verify: the release directory,
#      _build/release/linux/, matches the SHA256SUMS written beside it -- an
#      artefact altered after its checksum is refused here, before anything is
#      installed;
#   2. the project-local X11 closure and font stack the smoke test's display
#      needs are provisioned where they are absent (scripts/ci/x11stack.sh and
#      scripts/ci/fontstack.sh, the runner's own provisioning, which check and
#      write nothing when they are present);
#   3. the pinned Limelight converter JAR the smoke test runs (S4) is taken
#      from scratch/phase05/artefacts/ when it is there with the SHA-256
#      manifests/tools.json pins, and otherwise downloaded from the URL
#      manifests/tools.json names into _build/release-smoke/ and refused
#      unless it has that SHA-256;
#   4. the archive in the release directory -- the one release-package.sh made
#      and SHA256SUMS vouches for, never a fresh build -- is installed by
#      scripts/package/install-archive.sh into a new directory outside the
#      checkout, read-only, as a user installs it;
#   5. scripts/package/smoke-installed.sh runs on that installation: S1-S11,
#      the packaging traps, and S12-S14, the launcher starting the JVM in a
#      UTF-8 locale from an environment that names none;
#   6. the installation is removed.
#
# On Windows (PHASE-16 unit 9) steps 1 and 3 are the same; then
# scripts/package/smoke-installed-windows.py installs the release .msi with
# msiexec into a new directory outside the checkout, starts the installed
# CometGUI.exe with no Java on its PATH and a home whose name is not ASCII,
# and checks W0-W11 (its header), uninstalling it at the end.  smoke-
# installed.sh itself reads an X11 display and Linux's /proc and cannot run
# there.
#
# On macOS there is no application (scripts/ci/release-macos-unbuilt.sh says
# why: jpackage refuses the 0.x version); the step exits 70 through it, never
# 0.
#
# Exit status: 0 every check passed on the release artefact; 1 a check
# failed (named); 2 misuse or a broken environment; 70 (macOS) no
# application.

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
CONVERTER_URL_SUFFIX="/v2.8.1/cometPercolator2LimelightXML.jar"
LOCAL_CONVERTER="${ROOT}/scratch/phase05/artefacts/v2.8.1__cometPercolator2LimelightXML.jar"
X11_DIR="${ROOT}/tools/x11-bookworm-20260829"
FONT_DIR="${ROOT}/tools/fontstack-bookworm-20260829"

usage() { sed -n '7,45p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
die() { printf 'release-smoke.sh: FAILED: %s\n' "$*" >&2; exit 1; }
case "${1:-}" in
    "") ;;
    --help|-h) usage; exit 0 ;;
    *) printf 'release-smoke.sh: unknown argument %s\n' "$1" >&2; usage >&2; exit 2 ;;
esac

case "$(uname -s)" in
    Linux) PLATFORM=linux ;;
    Darwin) exec bash "${SCRIPT_DIR}/release-macos-unbuilt.sh" smoke ;;
    MINGW*|MSYS*|CYGWIN*) PLATFORM=windows ;;
    *) printf 'release-smoke.sh: unrecognised host %s\n' "$(uname -s)" >&2; exit 2 ;;
esac

# Python 3: the project virtualenv's (the release job makes it first), else
# the host's python3.
PY="${ROOT}/.venv/bin/python"
[ -x "${PY}" ] || PY="$(command -v python3 || :)"
[ -n "${PY}" ] || { printf 'release-smoke.sh: no Python 3 (.venv/bin/python or python3)\n' >&2; exit 2; }

if [ "${PLATFORM}" = windows ]; then
    OUT="${ROOT}/_build/release/windows"
    WORK="${ROOT}/_build/release-smoke"
    T0="$(date +%s)"
    printf '== 1. the release directory matches its checksums\n'
    bash "${SCRIPT_DIR}/release-checksums.sh" --verify || die "the release directory does not match its SHA256SUMS; nothing was installed"
    shopt -s nullglob
    installers=("${OUT}"/CometGUI-*.msi)
    shopt -u nullglob
    [ "${#installers[@]}" -eq 1 ] || die "expected one CometGUI-*.msi in ${OUT}, found ${#installers[@]}"
    MSI="${installers[0]}"
    grep -q "  $(basename -- "${MSI}")\$" "${OUT}/SHA256SUMS" || die "SHA256SUMS does not name $(basename -- "${MSI}")"
else
OUT="${ROOT}/_build/release/linux"
WORK="${ROOT}/_build/release-smoke"
T0="$(date +%s)"

printf '== 1. the release directory matches its checksums\n'
bash "${SCRIPT_DIR}/release-checksums.sh" --verify || die "the release directory does not match its SHA256SUMS; nothing was installed"
shopt -s nullglob
archives=("${OUT}"/CometGUI-*-linux-x86_64.tar.gz)
shopt -u nullglob
[ "${#archives[@]}" -eq 1 ] || die "expected one CometGUI-*-linux-x86_64.tar.gz in ${OUT}, found ${#archives[@]}"
ARCHIVE="${archives[0]}"
grep -q "  $(basename -- "${ARCHIVE}")\$" "${OUT}/SHA256SUMS" || die "SHA256SUMS does not name $(basename -- "${ARCHIVE}")"

printf '\n== 2. the display: the project-local X11 closure and font stack\n'
if [ -d "${X11_DIR}" ]; then echo "present: ${X11_DIR#"${ROOT}/"}"; else bash "${SCRIPT_DIR}/x11stack.sh" || die "scripts/ci/x11stack.sh failed"; fi
if [ -d "${FONT_DIR}" ]; then echo "present: ${FONT_DIR#"${ROOT}/"}"; else bash "${SCRIPT_DIR}/fontstack.sh" || die "scripts/ci/fontstack.sh failed"; fi
fi

printf '\n== 3. the pinned Limelight converter\n'
rm -rf -- "${WORK}"
mkdir -p -- "${WORK}"
CONVERTER="$("${PY}" - "${ROOT}/manifests/tools.json" "${CONVERTER_URL_SUFFIX}" "${LOCAL_CONVERTER}" "${WORK}/cometPercolator2LimelightXML.jar" <<'PY'
import hashlib, json, os, sys, urllib.request
manifest, suffix, local, target = sys.argv[1:5]
found = set()
def walk(node):
    if isinstance(node, dict):
        if str(node.get("url", "")).endswith(suffix) and "sha256" in node:
            found.add((node["url"], node["sha256"]))
        for value in node.values():
            walk(value)
    elif isinstance(node, list):
        for value in node:
            walk(value)
walk(json.load(open(manifest, encoding="utf-8")))
if len(found) != 1:
    sys.exit(f"manifests/tools.json names {len(found)} pins for a URL ending {suffix}; expected one")
url, pinned = found.pop()
def sha(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for block in iter(lambda: f.read(1 << 20), b""):
            h.update(block)
    return h.hexdigest()
if os.path.isfile(local) and sha(local) == pinned:
    print(f"using {local} (SHA-256 {pinned}, the pin)", file=sys.stderr)
    print(local)
    sys.exit(0)
print(f"downloading {url}", file=sys.stderr)
with urllib.request.urlopen(url, timeout=300) as response, open(target, "wb") as out:
    while True:
        block = response.read(1 << 20)
        if not block:
            break
        out.write(block)
got = sha(target)
if got != pinned:
    os.remove(target)
    sys.exit(f"{url} has SHA-256 {got}; manifests/tools.json pins {pinned}")
print(f"downloaded {url} (SHA-256 {got}, the pin)", file=sys.stderr)
print(target)
PY
)" || die "the converter JAR could not be had at its pinned SHA-256 (above)"

if [ "${PLATFORM}" = windows ]; then
    printf '\n== 4. scripts/package/smoke-installed-windows.py on %s\n' "$(basename -- "${MSI}")"
    # Outside the checkout, on the runner's own temporary drive.
    SMOKE_WORK="$(cygpath -u -- "${RUNNER_TEMP:-${TMPDIR:-/tmp}}")/cometgui-release-smoke-$$"
    status=0
    "${PY}" "${ROOT}/scripts/package/smoke-installed-windows.py" --msi "$(cygpath -w -- "${MSI}")" \
        --converter-jar "$(cygpath -w -- "${CONVERTER}")" --work "$(cygpath -w -- "${SMOKE_WORK}")" || status=$?
    rm -rf -- "${SMOKE_WORK}" "${WORK}"
    [ "${status}" -eq 0 ] || die "the Windows smoke test failed on $(basename -- "${MSI}") (exit ${status}; above)"
    printf 'release-smoke.sh: PASSED -- the clean-home smoke test (W0-W11) on %s, the release artefact, in %s s\n' \
        "${MSI#"${ROOT}/"}" "$(( $(date +%s) - T0 ))"
    exit 0
fi

printf '\n== 4. install %s, as a user does\n' "$(basename -- "${ARCHIVE}")"
INSTALL_PARENT="$(mktemp -d "${TMPDIR:-/tmp}/cometgui-release-smoke.XXXXXX")"
INSTALL="${INSTALL_PARENT}/install"
# shellcheck disable=SC2064
trap "bash '${ROOT}/scripts/package/install-archive.sh' --uninstall '${INSTALL}' > /dev/null 2>&1 || true; rm -rf -- '${INSTALL_PARENT}'" EXIT
bash "${ROOT}/scripts/package/install-archive.sh" "${ARCHIVE}" "${INSTALL}" || die "scripts/package/install-archive.sh could not install ${ARCHIVE}"

printf '\n== 5. scripts/package/smoke-installed.sh on that installation\n'
status=0
bash "${ROOT}/scripts/package/smoke-installed.sh" "${INSTALL}" --converter-jar "${CONVERTER}" || status=$?

printf '\n== 6. remove the installation\n'
bash "${ROOT}/scripts/package/install-archive.sh" --uninstall "${INSTALL}" || die "the installation at ${INSTALL} could not be removed"
rm -rf -- "${INSTALL_PARENT}" "${WORK}"
trap - EXIT

if [ "${status}" -ne 0 ]; then
    die "the smoke test failed on $(basename -- "${ARCHIVE}") (exit ${status}; above)"
fi
printf 'release-smoke.sh: PASSED -- the clean-home smoke test (S1-S14) on %s, the release artefact, in %s s\n' \
    "${ARCHIVE#"${ROOT}/"}" "$(( $(date +%s) - T0 ))"
