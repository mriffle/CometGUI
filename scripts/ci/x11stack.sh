#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# x11stack.sh -- provision the project-local X11 stack on a runner, before the
# Maven suites whose display tests start their own Xvfb from it (PHASE-16 unit
# 7d).  Without tools/x11-bookworm-20260829 those tests fail rather than skip.
#
# There is no second implementation: this runs scripts/fetch-x11stack.sh, which
# scripts/feasibility/javafx-headed-xvfb.sh also runs and a developer runs the
# same way.  Its source is Debian 12 "bookworm" (main, amd64): the 139
# packages of scripts/feasibility/gui-spike/headed-x11-closure.tsv (first
# fetched 2026-08-29 from deb.debian.org), each by its SHA-256, now from
# snapshot.debian.org at the @snapshot timestamp of
# scripts/ci/debian-12-container.tsv, extracted without root.  It makes
# the directory only if it is absent, so in a tree that already has it it
# checks and writes nothing.
#
# Exit status: whatever fetch-x11stack.sh exits -- 0 only if every package was
# pinned and every check held.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
cd -- "${PROJECT_ROOT}"
exec bash scripts/fetch-x11stack.sh "$@"
