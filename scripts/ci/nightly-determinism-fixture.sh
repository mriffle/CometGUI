#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# nightly-determinism-fixture.sh -- the determinism suite's fixture half: the
# whole Comet -> Percolator run through the product's run port over the test
# fixture, repeated with the same inputs, parameters and seed, then with
# Comet's and Percolator's thread counts varied, then the seed (the control),
# for every (Comet, Percolator) pair the product offers on this host, compared
# artefact by artefact with the documented tolerance (PHASE-15 exit gate item
# 3; Phase 15 unit 7; made real on the fixture by Phase 16 unit 7b, PHASE-16
# exit gate item 8).
#
# What it runs, in the job's own checkout:
#   1. bash scripts/fixtures/fetch-fixture.sh --dest _build/ci-fixture -- the
#      two K562 mzML files by SHA-256 from the pinned crux-toolkit commit, kept
#      as served and held, with their carriage returns removed, to the LF pins
#      every reader searches (the CRLF defence, D-006), and a copy of the
#      committed FASTA held to its pinned digest; any mismatch is refused,
#      exit 1, before anything is searched.  Never the whole proteome; the
#      directory is under the gitignored _build/ and nothing fetched is
#      committed or uploaded.
#   2. bash scripts/matrix/run-matrix.sh --part determinism --fixture
#      _build/ci-fixture -- both halves (the synthetic half is also the
#      determinism job's), every configuration scripts/matrix/determinism-data.json
#      lists, graded by scripts/matrix/determinism.py.  COMETGUI_MATRIX_FIXTURE
#      is not read: the fixture is always the one step 1 made.
#
# Concurrency (serial at four cores or fewer by construction: nothing here
# chooses by core count): the fetch is serial; Maven runs one test JVM at a
# time (forkCount 1, reuseForks false; no -T); the configurations run one
# after another.  The thread counts inside the runs ARE the suite's subject and
# are not core-dependent fallbacks: Comet num_threads 4 in the repeats and the
# control, 1 and 0 ("every core": 2 on a 2-core runner, 4 on a 4-core one) in
# its two variants; Percolator 3 in the repeats, 1 in its variant (8 only in
# the synthetic half).  On a 2-core runner four Comet threads share two cores.
#
# Network: the pinned crux-toolkit commit (the spectra), the manifest's
# download URLs and the GitHub storage hosts they redirect to, and Maven's
# repository.  Disk: about 300 MB for the runs' directories.
# Report: _build/determinism/.
# Exit status: 0 green; 1 red (a refused fixture or a DIFFERS, each named);
# 2 misuse or a data file refused; 3 the fixture part refused.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"

[ "$#" -eq 0 ] || { printf 'nightly-determinism-fixture.sh: takes no arguments\n' >&2; exit 2; }

FIXTURE="${ROOT}/_build/ci-fixture"
bash "${ROOT}/scripts/fixtures/fetch-fixture.sh" --dest "${FIXTURE}"
exec bash "${ROOT}/scripts/matrix/run-matrix.sh" --part determinism --fixture "${FIXTURE}"
