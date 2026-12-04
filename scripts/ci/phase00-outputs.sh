#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# phase00-outputs.sh -- make Phase 00's outputs, and the other local inputs
# the Maven suites read (the artefact mirror, the Percolator payloads, Percolator
# 3.09 with its committed launcher, Comet 2024.01.0, the Limelight importer
# jar), on a runner, before the suites (PHASE-16 unit 7c round 2, unit 7d).  A
# runner has no scratch/; the tests of those inputs fail rather than skip
# without it.
#
# There is no second implementation: this runs
# scripts/fixtures/make-phase00-outputs.sh, which a developer runs the same way
# in a clone at any path.  It fetches only pinned inputs, each by SHA-256, and
# makes each directory only if it is absent, so in a tree that already has
# them (a developer's, or the working tree run-pipeline-locally.sh links in)
# it checks what it can and writes nothing.
#
# Exit status: whatever make-phase00-outputs.sh exits -- 0 only if every input
# was pinned and every step held.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
cd -- "${PROJECT_ROOT}"
exec bash scripts/fixtures/make-phase00-outputs.sh "$@"
