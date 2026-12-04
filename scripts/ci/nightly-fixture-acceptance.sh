#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# nightly-fixture-acceptance.sh -- the trimmed FASTA's acceptance check and its
# self-test, on a runner (PHASE-16 exit gate item 8: "the trimmed FASTA's
# acceptance check passes and has been seen to fail on an over-filtered
# FASTA"; "The CI fixture", step 5; Phase 16 unit 7b).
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
#   2. bash scripts/fixtures/check-fixture.sh _build/ci-fixture
#      --require-committed -- the K562 pair searched against the committed
#      FASTA through the product's workflow for every Comet and Percolator pair
#      offered here, in both configurations, every criterion graded against
#      its floor in scripts/fixtures/fixture-acceptance.json; refused, exit 3,
#      before anything is searched, if the FASTA or the checkout's committed
#      file is not the pinned bytes.  It must end VERDICT GREEN.
#   3. bash scripts/fixtures/check-fixture.sh --self-test _build/ci-fixture --
#      the 50 cases that search nothing, then the whole check on two FASTA
#      files cut from the fixture's: the OVER-FILTERED one (the identified
#      proteins alone) must be red on psms-above-1pct in the matrix
#      configuration for every pair and on nothing else, the background alone
#      red on psms-at-1pct and peptides-at-1pct.  Tier 1's condition on the
#      floors (handoffs/PHASE-16-BRIEF.rst): only one criterion catches
#      over-filtering, by a margin of about 90 PSMs, so whatever runs the check
#      in CI keeps this self-test, and that margin is watched every night.
#   Step 3 runs whatever step 2 gave, so a red check never hides whether the
#   self-test still holds; the step exits with step 2's status if it was not
#   0, else with step 3's.
#
# The floors were measured on Linux x86-64 on one host.  A red here is a
# finding about this runner, to be recorded with its counts and brought to
# tier 1; nothing -- no floor, no FASTA -- is adjusted to turn it green.
#
# Concurrency, the same on every runner: serial throughout.  The check's runs
# go one after another on any machine (it runs nothing concurrently), Maven
# runs one test JVM at a time (forkCount 1, reuseForks false; no -T), and
# Comet uses the version matrix's four threads in every run (two cores shared
# on a 2-core runner).
#
# Cost: on the 64-core reference host about 130 s for the check and 220 s for
# the self-test, plus the build and the tool downloads.
#
# Network: the pinned crux-toolkit commit (the spectra); the pinned upstream
# URLs of every offered Comet and Percolator and of the Limelight converter;
# Maven's repository.
# Reports: _build/fixture-acceptance/ (the check) and
# _build/fixture-acceptance-selftest/ (the self-test's controls).
# Exit status: 0 the check GREEN and the self-test OK; otherwise the first
# non-zero of: the fetch (1 refused), the check (1 red, 3 refused), the
# self-test (1 or 7 a control misbehaved); 2 misuse.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"

[ "$#" -eq 0 ] || { printf 'nightly-fixture-acceptance.sh: takes no arguments\n' >&2; exit 2; }

FIXTURE="${ROOT}/_build/ci-fixture"
bash "${ROOT}/scripts/fixtures/fetch-fixture.sh" --dest "${FIXTURE}"

check=0
bash "${ROOT}/scripts/fixtures/check-fixture.sh" "${FIXTURE}" --require-committed || check=$?
self_test=0
bash "${ROOT}/scripts/fixtures/check-fixture.sh" --self-test "${FIXTURE}" || self_test=$?

printf 'nightly-fixture-acceptance.sh: the check on the committed FASTA exited %d; its self-test exited %d\n' \
    "${check}" "${self_test}"
if [ "${check}" -ne 0 ]; then
    exit "${check}"
fi
exit "${self_test}"
