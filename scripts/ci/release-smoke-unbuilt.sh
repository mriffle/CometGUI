#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 The CometGUI authors.
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-smoke-unbuilt.sh PLATFORM -- what scripts/ci/release-smoke.sh does
# on macOS and Windows until those platforms have a smoke test: exit 70
# through scripts/ci/stub-lib.sh, naming what is missing (PHASE-16 unit 8).
#
# release-smoke.sh is real on Linux, so the reference to stub-lib.sh lives
# here and not in it: scripts/ci/run-pipeline-locally.sh classifies a step by
# whether its own script names stub-lib.sh, and on Linux the step must exit 0.
# On a macOS or Windows runner the step exits 70, never 0.
#
# PLATFORM is macos or windows; anything else is misuse (exit 2).

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"

case "${1:-}" in
    macos) shown="macOS"; image="the .dmg release-package.sh made, mounted and its CometGUI.app copied out" ;;
    windows) shown="Windows"; image="the .msi release-package.sh made, installed per user" ;;
    *) printf 'release-smoke-unbuilt.sh: PLATFORM must be macos or windows, got %s\n' "${1:-nothing}" >&2; exit 2 ;;
esac

exec bash "${SCRIPT_DIR}/stub-lib.sh" \
    --script "release-smoke.sh (${shown})" \
    --phase  "PHASE-16" \
    --installed-by "PHASE-16" \
    --owns   "run the clean-home packaged smoke test against the exact installer output of this release on ${shown}" \
    --spec   "specification.rst, Release pipeline" \
    --waits-for "a ${shown} form of scripts/package/smoke-installed.sh: it reads an X11 display and Linux's /proc, so it cannot run on ${shown}; PHASE-16 units 9 and 10 (the release workflow and the packaged end-to-end steps on the ${shown} runner)" \
    --ci-needs "${image}, started with no JDK on PATH and a fresh home whose name has an accented letter; its window seen, its stop clean, nothing written into the installation" \
    --meanwhile "on Linux, this same step: scripts/ci/release-checksums.sh --verify, then scripts/package/install-archive.sh and scripts/package/smoke-installed.sh (S1-S14) on the release archive"
