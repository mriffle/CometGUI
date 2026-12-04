#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-e2e-noxml.sh -- a release pipeline step (PHASE-16 unit 10a; a
# deliberate placeholder from PHASE-01 until then): the no-XML compatibility end-to-end scenario (TierBNoXmlScenarioTest: Percolator 3.09 registered, the compatible rerun, Comet not rerun, proved from disk) against the exact release archive.
#
# Real on Linux, where it runs in the pull-request job's Debian 12 container
# on a runner; on Windows and macOS (PHASE-16 unit 10c) it runs on the runner
# itself against the .msi or .dmg -- except no-XML, which exits 70 there.
# What it does, and why, is scripts/ci/release-e2e.sh's header
# (bash scripts/ci/release-e2e.sh --help).

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
exec bash "${SCRIPT_DIR}/release-e2e.sh" noxml "$@"
