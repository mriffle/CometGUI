#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-msi-tables.sh -- print the built MSI's Binary table names and its
# File table, on the Windows release runner (PHASE-16 unit 16e).
#
#   bash scripts/ci/release-msi-tables.sh
#   bash scripts/ci/release-msi-tables.sh --help
#
# WHY.  docs/developer/licence_audit.rst ("The Windows MSI and WiX (MS-RL)")
# EXPECTS, from jpackage's and WiX's sources, that the MSI's Binary table holds
# JpCaDll (OpenJDK), WixCA (wixca.dll) and WixUIWixca (uica.dll) (WiX, MS-RL)
# and six WiX bitmaps and icons -- and has NOT OBSERVED it.  This step prints
# what the MSI the release job built actually holds, in the Windows job's log.
# It is evidence for the owner's licence decision, not a test: it grades
# nothing about the MSI's contents.
#
# WHAT IT DOES.  On Windows: release-checksums.sh --verify first (the MSI read
# is the one SHA256SUMS vouches for), then scripts/ci/release-msi-tables.ps1
# through Windows PowerShell -- the WindowsInstaller.Installer COM object,
# OpenDatabase read-only, "SELECT `Name` FROM `Binary`" and "SELECT `File`,
# `FileName`, `FileSize` FROM `File`" -- with nothing installed and nothing
# downloaded.  The listing is printed and kept in _build/msi-tables/ (never in
# the release directory, which SHA256SUMS must match exactly).  It FAILS -- exit
# 1, naming why -- if the MSI cannot be found or opened, or either table reads
# no rows: it never exits 0 having listed nothing.
#
# On Linux and macOS it prints "not run on <platform>" and why, and exits 0:
# the release job runs every step on every runner, and a step with only one
# platform's work says so on the others, as release-platform-checks.sh's
# Windows-only checks do.  A workflow `if:` is not used: scripts/ci/
# check-workflows.py permits `if:` on nothing but a transcript upload.
#
# Exit status: 0 listed (or not Windows); 1 the MSI could not be read, or a
# table read no rows (named); 2 misuse.

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"

usage() { sed -n '7,38p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
die() { printf 'release-msi-tables.sh: FAILED: %s\n' "$*" >&2; exit 1; }
case "${1:-}" in
    "") ;;
    --help|-h) usage; exit 0 ;;
    *) printf 'release-msi-tables.sh: unknown argument %s\n' "$1" >&2; usage >&2; exit 2 ;;
esac

case "$(uname -s)" in
    Linux) PLATFORM=linux ;;
    Darwin) PLATFORM=macos ;;
    MINGW*|MSYS*|CYGWIN*) PLATFORM=windows ;;
    *) die "unrecognised host $(uname -s)" ;;
esac

if [ "${PLATFORM}" != windows ]; then
    printf 'release-msi-tables.sh: not run on %s: the MSI is the Windows package, built and read only on the Windows runner\n' "${PLATFORM}"
    exit 0
fi

OUT="${ROOT}/_build/release/windows"
HERE="${ROOT}/_build/msi-tables"
LISTING="${HERE}/listing.txt"

printf '== 1. the release directory matches SHA256SUMS (release-checksums.sh --verify)\n'
bash "${SCRIPT_DIR}/release-checksums.sh" --verify || die "release-checksums.sh --verify failed (above)"

shopt -s nullglob
msis=("${OUT}"/CometGUI-*.msi)
shopt -u nullglob
[ "${#msis[@]}" -eq 1 ] || die "expected one CometGUI-*.msi in ${OUT#"${ROOT}/"}, found ${#msis[@]}"
MSI="${msis[0]}"

printf '== 2. %s: the Binary table names and the File table (WindowsInstaller.Installer, read-only)\n' "${MSI#"${ROOT}/"}"
mkdir -p -- "${HERE}"
status=0
powershell.exe -NoProfile -NonInteractive -ExecutionPolicy Bypass \
    -File "$(cygpath -w -- "${SCRIPT_DIR}/release-msi-tables.ps1")" \
    -Msi "$(cygpath -w -- "${MSI}")" > "${LISTING}" 2>&1 || status=$?
tr -d '\r' < "${LISTING}"
[ "${status}" -eq 0 ] || die "release-msi-tables.ps1 exited ${status} (above): the MSI's tables were not listed"

binary_rows="$(tr -d '\r' < "${LISTING}" | sed -n 's/^Binary table: \([0-9][0-9]*\) row(s)$/\1/p')"
file_rows="$(tr -d '\r' < "${LISTING}" | sed -n 's/^File table: \([0-9][0-9]*\) row(s)$/\1/p')"
[ -n "${binary_rows}" ] && [ "${binary_rows}" -gt 0 ] \
    || die "the listing reports no Binary row (it says '${binary_rows:-nothing}')"
[ -n "${file_rows}" ] && [ "${file_rows}" -gt 0 ] \
    || die "the listing reports no File row (it says '${file_rows:-nothing}')"
printf 'release-msi-tables.sh: LISTED -- %s Binary row(s) and %s File row(s) of %s (kept in %s); evidence for the WiX question, graded nothing\n' \
    "${binary_rows}" "${file_rows}" "$(basename -- "${MSI}")" "${LISTING#"${ROOT}/"}"
