#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# nightly-performance-fixture.sh -- the performance suite's fixture part:
# Comet's execution time (informational) and Percolator's over the test
# fixture, and Cancel during a real Comet search, through the product's run
# port (PHASE-15 exit gate item 4; Phase 15 unit 8; made real on the fixture
# by Phase 16 unit 7b, PHASE-16 exit gate item 8).
#
# What it runs, in the job's own checkout:
#   1. bash scripts/perf/run-performance.sh --self-test -- the grading over
#      constructed measurements, no Maven, no network;
#   2. bash scripts/fixtures/fetch-fixture.sh --dest _build/ci-fixture -- the
#      two K562 mzML files by SHA-256 from the pinned crux-toolkit commit, kept
#      as served and held, with their carriage returns removed, to the LF pins
#      every reader searches (the CRLF defence, D-006), and a copy of the
#      committed FASTA held to its pinned digest; any mismatch is refused,
#      exit 1, before anything is measured.  Never the whole proteome; nothing
#      fetched is committed or uploaded;
#   3. bash scripts/perf/run-performance.sh --part fixture --fixture
#      _build/ci-fixture -- comet-fixture, percolator-fixture and cancel-comet
#      measured and graded against THIS RUNNER'S PROFILE in
#      scripts/perf/performance-data.json.  COMETGUI_MATRIX_FIXTURE is not read.
#
# RED ON GITHUB-HOSTED RUNNERS, BY DESIGN, as the no-spectra job is: no
# profile is recorded for a shared 2-4 core runner, so after measuring and
# reporting every value the step exits 4, "no baseline for this runner
# profile" -- never a pass on thresholds measured elsewhere.  It turns green
# only on a runner whose profile has been recorded from a full run there
# (docs/developer/testing.rst, "Performance"); nobody invents one.
#
# COMETGUI_PERFORMANCE_QUICK=1 (set by scripts/ci/run-pipeline-locally.sh,
# never by a runner) passes --quick: fewer repeats, the same sizes and
# thresholds.
#
# Concurrency (the same on every runner; nothing here chooses by core count):
# serial throughout -- one test JVM at a time (forkCount 1, reuseForks false;
# no -T), one measurement after another.  The searches are measured as a
# user gets them: comet-fixture and percolator-fixture with the product's
# default parameters (Comet num_threads 0, "every core": 2 on a 2-core runner,
# 4 on a 4-core one; Percolator its own default, 3), cancel-comet with one
# Comet thread (PerformanceFixture); nothing else of this job runs beside them.
#
# Network: the pinned crux-toolkit commit (the spectra), the Comet and
# Percolator artefacts' pinned upstream URLs, and Maven's repository.
# Report: _build/performance/performance-report.{txt,json}.
# Exit status: 0 green on a recorded profile; 1 red (a refused fixture or a
# threshold missed); 2 misuse; 3 the fixture part refused; 4 no baseline for
# this runner profile; 7 the grading self-test failed.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"

[ "$#" -eq 0 ] || { printf 'nightly-performance-fixture.sh: takes no arguments\n' >&2; exit 2; }

declare -a MODE=()
case "${COMETGUI_PERFORMANCE_QUICK:-}" in
    "") ;;
    1) MODE=(--quick) ;;
    *) printf 'nightly-performance-fixture.sh: COMETGUI_PERFORMANCE_QUICK is 1 or unset, not %s\n' "${COMETGUI_PERFORMANCE_QUICK}" >&2; exit 2 ;;
esac

FIXTURE="${ROOT}/_build/ci-fixture"
bash "${ROOT}/scripts/perf/run-performance.sh" --self-test
bash "${ROOT}/scripts/fixtures/fetch-fixture.sh" --dest "${FIXTURE}"
exec bash "${ROOT}/scripts/perf/run-performance.sh" --part fixture --fixture "${FIXTURE}" "${MODE[@]}"
