#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# fetch-fixture.sh -- make the test fixture directory (PHASE-16, "The CI
# fixture", steps 7 and 8; Phase 16 unit 5d): the two K562 mzML files fetched
# by SHA-256 from the pinned crux-toolkit commit, kept as served, and a copy of
# the committed FASTA beside them.  A thin wrapper: it finds a Python 3 and
# hands over to scripts/fixtures/fetch_fixture.py, whose header says what the
# directory holds and why the spectra stay as served (the CRLF defence).
#
# Usage:
#   bash scripts/fixtures/fetch-fixture.sh [--dest DIR]            # fetch, copy, verify
#   bash scripts/fixtures/fetch-fixture.sh verify [--dest DIR]     # verify only, no network
#   bash scripts/fixtures/fetch-fixture.sh self-test [--dest DIR]  # every refusal red; offline
#
# DIR defaults to scratch/fixture-ci (gitignored) and is never under fixtures/.
# Then: COMETGUI_MATRIX_FIXTURE=scratch/fixture-ci bash scripts/matrix/run-matrix.sh
#
# Exit status: 0 the directory is the fixture; 1 refused, naming the file (a
# checksum mismatch, a missing file, an altered FASTA, an extra *.mzML or
# *.fasta, a failed download); 2 misuse; 7 a self-test control misbehaved.
set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
case "${1:-}" in
    -h|--help) sed -n '7,25p' -- "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; exit 0 ;;
esac
PYTHON=""
for candidate in "${ROOT}/.venv/bin/python" "$(command -v python3 || true)"; do
    if [ -n "${candidate}" ] && [ -x "${candidate}" ] \
        && "${candidate}" -c 'import sys; sys.exit(sys.version_info < (3, 9))' 2>/dev/null; then
        PYTHON="${candidate}"
        break
    fi
done
[ -n "${PYTHON}" ] || { printf 'fetch-fixture.sh: no Python 3.9 or newer\n' >&2; exit 2; }
exec "${PYTHON}" -B "${SCRIPT_DIR}/fetch_fixture.py" "$@"
