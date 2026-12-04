#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-e2e-limelight.sh -- a release pipeline step (PHASE-16 unit 10a; a
# deliberate placeholder from PHASE-01 until then): the XML-capable full Limelight end-to-end: steps 26-27 of the canonical step's one run of the exact release archive (the converter installed on first use, its XML valid against the converter's XSD, the upload to the D-007 fake on loopback), graded by name from that run's report, not run twice.
#
# Real on Linux, where it runs in the pull-request job's Debian 12 container
# on a runner; on Windows and macOS (PHASE-16 unit 10c) it runs on the runner
# itself against the .msi or .dmg -- except no-XML, which exits 70 there.
# What it does, and why, is scripts/ci/release-e2e.sh's header
# (bash scripts/ci/release-e2e.sh --help).

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
exec bash "${SCRIPT_DIR}/release-e2e.sh" limelight "$@"
