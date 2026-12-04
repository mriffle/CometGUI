#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# mutation-piece.sh -- one piece of the PIT mutation gate: PIT over the named
# product modules alone, graded per package.
#
#   bash scripts/ci/mutation-piece.sh cometgui-results
#   bash scripts/ci/mutation-piece.sh cometgui-process,cometgui-domain
#
# The specification's "PIT mutation tests for critical packages (per PR or on
# a required merge gate, depending on runtime)".  On 2026-11-30 the owner made
# it a required merge gate of its own (PHASE-16 unit 7d round 3): the
# pull-request workflow's job `mutation` runs this script once per piece of
# its strategy.matrix, in parallel, each piece a check of its own.
# scripts/ci/check-workflows.py reads the pieces and pom.xml's targetClasses
# and refuses a split that leaves a target package out or puts one in two
# pieces.
#
# There is no second implementation of PIT or of its grading: this script runs
# `scripts/build.sh --pit-piece MODULES`, whose grading is the gates stage's
# own -- every critical package at >= 80% on its own, TIMED_OUT counted as
# detected and named (D-014, D-015), no mutations a failure -- and whose PIT
# run is the gates stage's goal, POM and threads rule, over these modules only.
#
# Exit status: whatever scripts/build.sh exits -- 0 only if the piece passed;
# 2 if it is not given exactly one module list.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
cd -- "${PROJECT_ROOT}"
[ "$#" -eq 1 ] && [ -n "$1" ] \
    || { echo "usage: bash scripts/ci/mutation-piece.sh MODULE[,MODULE]" >&2; exit 2; }
exec bash scripts/build.sh --pit-piece "$1"
