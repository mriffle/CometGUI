#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# nightly-large-dataset.sh -- the version matrix's fixture half: the whole
# Comet -> Percolator workflow for every (Comet, Percolator) pair the product
# offers on this host, over the test fixture, against the reviewed goldens
# for that fixture's digest (PHASE-15 exit gate item 1, R-TEST-07, AC-TST-10;
# Phase 15 unit 6; made real on the fixture by Phase 16 unit 7b, PHASE-16 exit
# gate item 8).
#
# What it runs, in the job's own checkout:
#   1. bash scripts/fixtures/fetch-fixture.sh --dest _build/ci-fixture -- the
#      two K562 mzML files fetched by SHA-256 from the pinned crux-toolkit
#      commit and kept as served, and a copy of the committed FASTA
#      (fixtures/human-k562-subset) beside them; each spectrum file is held to
#      its pin as served AND, with its carriage returns removed, to the LF pin
#      every reader searches (the CRLF defence, D-006); the FASTA to the
#      digest its accession list pins.  Any mismatch, missing file or extra
#      *.mzML/*.fasta is refused, exit 1, before anything is searched.  It
#      never fetches the whole proteome.  The directory is under _build/,
#      which is gitignored; nothing fetched is committed or uploaded.
#   2. bash scripts/matrix/run-matrix.sh --part pairs --fixture _build/ci-fixture
#      -- every pair installed from its pinned upstream URL by the product's
#      Tool Manager and run through the product's workflow; each RUN-PASSED
#      only against its reviewed golden for the fixture's digest
#      (cometgui-app/src/test/resources/goldens/, each with its review record).
#      The fixture is always the one step 1 made: COMETGUI_MATRIX_FIXTURE is
#      not read, so this job cannot be pointed at any other directory.
#
# Concurrency, the same on every runner (serial at four cores or fewer by
# construction, because nothing here chooses by core count): the fetch is
# serial; Maven runs one test JVM at a time (surefire's default forkCount of
# 1, reuseForks false; no -T); the pairs run one after another.  Inside each
# run Comet's num_threads is fixed at 4 by VersionMatrixPairs, so the search's
# configuration is the same on every host -- on a 2-core runner those four
# threads share two cores, on a 4-core runner one each; Percolator gets no
# --num-threads, so it uses its own default (3) on any runner.
#
# A red against a golden is a finding, never a reason to regenerate the
# golden (R-TEST-07): matrix.py names the row and what differed.
#
# Network: the pinned crux-toolkit commit on raw.githubusercontent.com (the
# spectra), the manifest's download URLs and the GitHub storage hosts they
# redirect to, and Maven's repository for the build's dependencies.
# Report: _build/version-matrix/matrix-report.{json,txt}.
# Exit status: 0 every pair RUN-PASSED against its reviewed golden; 1 red (a
# refused fixture, a RUN-FAILED row or a derivation problem, each named);
# 2 misuse or a broken environment; 3 the pair part refused.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"

[ "$#" -eq 0 ] || { printf 'nightly-large-dataset.sh: takes no arguments\n' >&2; exit 2; }

FIXTURE="${ROOT}/_build/ci-fixture"
bash "${ROOT}/scripts/fixtures/fetch-fixture.sh" --dest "${FIXTURE}"
exec bash "${ROOT}/scripts/matrix/run-matrix.sh" --part pairs --fixture "${FIXTURE}"
