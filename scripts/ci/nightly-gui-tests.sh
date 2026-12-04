#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# nightly-gui-tests.sh -- DELIBERATE STUB, installed by PHASE-01, re-worded
# by PHASE-14 unit 9 and again by Phase 16 unit 7b to say exactly what it waits
# for now.
#
# The suites exist: the headless GUI tests run in every scripts/build.sh (and
# so in the pull-request pipeline's Maven verify), and PHASE-14 built the
# end-to-end tier -- Tier A in-process, Tier B against the installed packaged
# archive -- graded by scripts/verify-e2e-gates.sh on this machine.  Their data
# is no longer what stops them on a runner: the test fixture (D-006, decided
# 2026-11-12) is fetched on a runner by scripts/fixtures/fetch-fixture.sh, as
# the large-dataset, determinism-fixture, performance-fixture and
# fixture-acceptance jobs do since Phase 16 unit 7b.  Three things a runner
# does not have, read from the tests themselves:
#
#   * a display.  Both tiers draw real windows on a private Xvfb from the
#     project-local X11 closure, tools/x11-bookworm-20260829/root
#     (ProjectXvfb.X11_ROOT), with the font stack and an xkbcomp shim compiled
#     by the host's gcc.  Only Phase 00's feasibility script
#     (scripts/feasibility/javafx-headed-xvfb.sh) assembles that closure; no CI
#     step provisions it.
#   * a Percolator 3.09 binary.  Both no-XML scenarios register
#     scratch/percolator/3.09/run-percolator-3.09.sh (RealPercolators.WRAPPER_309),
#     the upstream .rpm's binary with two Boost libraries, staged by hand: there
#     is no Linux managed build of 3.09, and no runner has the directory.
#   * for Tier B, the packaged archive (scripts/package/build-app-image.sh,
#     which PHASE-16's release-package.sh runs since unit 8; nothing runs it in
#     the nightly).
#
# Exits 70 (never 0) via scripts/ci/stub-lib.sh.  Making it exit 0 to turn a
# pipeline green is a gate weakening and a rejection at sign-off.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
exec bash "${SCRIPT_DIR}/stub-lib.sh" \
    --script "nightly-gui-tests.sh" \
    --phase  "PHASE-14" \
    --installed-by "PHASE-01" \
    --owns   "run the headless and native GUI end-to-end suites (Tier A and Tier B) every night" \
    --spec   "specification.rst, Nightly pipeline" \
    --waits-for "a display on the runner: both tiers draw real windows on the project-local Xvfb closure (tools/x11-bookworm-20260829), which nothing provisions on a hosted runner yet" \
    --waits-for "a Percolator 3.09 binary on the runner for the no-XML scenarios: there is no Linux managed build of 3.09, and the one this machine registers is staged by hand under the gitignored scratch/percolator/3.09" \
    --waits-for "for Tier B, a packaged archive built on the runner (scripts/package/build-app-image.sh, which the release workflow's release-package.sh runs since PHASE-16 unit 8; no nightly step runs it)" \
    --ci-needs "the test fixture fetched by scripts/fixtures/fetch-fixture.sh (by checksum, with the CRLF defence), as the large-dataset job does; the X11 closure and font stack; network to the GitHub release hosts the tools' pinned URLs use; the D-007 fake on loopback" \
    --meanwhile "bash scripts/verify-e2e-gates.sh -- both tiers, both scenarios, the failure-path suite and gate item 5's injections, on the test fixture, on this machine"
