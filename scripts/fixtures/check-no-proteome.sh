#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# check-no-proteome.sh -- prove that no test, script, gate or job reads the
# whole proteome (UP000005640_9606.fasta), a file cut from it, an output of a
# search against it or the old fixture directory scratch/fixture (PHASE-16,
# "The CI fixture": after step 7 nothing depends on the whole proteome; Phase
# 16 unit 5e).  Its one allowed exception, named, is fixture-fasta.sh verify
# --source, the proof that the committed FASTA can be rebuilt by hand.  A thin
# wrapper: scripts/fixtures/no_proteome.py's header states the rule that tells
# reading from mentioning, every exempt class and what the check cannot see.
#
# Usage:
#   bash scripts/fixtures/check-no-proteome.sh               # the tree; about 2 s
#   bash scripts/fixtures/check-no-proteome.sh --self-test   # every planted reader red
#   bash scripts/fixtures/check-no-proteome.sh --help
#
# Reads the tracked files and the untracked ones git does not ignore; writes
# nothing; needs no network.  It is the verify-all-gates.sh control "proteome".
#
# Exit status: 0 green; 1 a reader found (file, line, rule and text printed);
# 2 misuse; 7 a self-test case misbehaved.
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
[ -n "${PYTHON}" ] || { printf 'check-no-proteome.sh: no Python 3.9 or newer\n' >&2; exit 2; }
exec "${PYTHON}" -I -B "${SCRIPT_DIR}/no_proteome.py" "$@"
