#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 The CometGUI authors.
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-macos-unbuilt.sh STEP -- what a release step that needs the macOS
# application does on a macOS runner while there is none: exit 70 through
# scripts/ci/stub-lib.sh, naming why (PHASE-16 unit 9; it replaces unit 8's
# release-smoke-unbuilt.sh).
#
# WHY THERE IS NO macOS APPLICATION.  jpackage's own macOS bundler refuses an
# app-version whose first number is 0 -- "The first number in an app-version
# cannot be zero or negative" (CFBundleVersion.of, called for every macOS
# application it makes; read from the pinned macOS JDK's jdk.jpackage module)
# -- and CometGUI's version is 0.1.0.  scripts/package/build-app-image.sh
# shows that refusal on the macOS runner and exits 3;
# scripts/ci/release-package.sh then comes here.  Which version a release
# carries is the release-version decision escalated to tier 1 on 2026-12-01;
# nothing in the build changes it, and no stand-in version is given to
# jpackage (that would patch a release artefact).
#
# The release steps that are real on Linux and Windows reference this file,
# not stub-lib.sh, for the reason unit 8 gave: scripts/ci/run-pipeline-
# locally.sh classifies a step by whether its own script names stub-lib.sh,
# and on Linux these steps must exit 0.  On a macOS runner they exit 70, never
# 0.
#
# STEP is one of package, checksums, smoke, no-test-bridge; anything else is
# misuse (exit 2).

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"

RULE="jpackage on macOS refuses an app-version whose first number is 0 (\"The first number in an app-version cannot be zero or negative\"); CometGUI's version is 0.1.0; this waits on the release-version decision escalated to tier 1 (2026-12-01)"

case "${1:-}" in
    package)
        name="release-package.sh (macOS)"
        owns="build the macOS application with its bundled runtime and its .dmg, by jpackage"
        meanwhile="scripts/package/build-app-image.sh ran jpackage on this runner and saw it refuse the version (above)" ;;
    checksums)
        name="release-checksums.sh (macOS)"
        owns="write and verify SHA256SUMS over the macOS release directory"
        meanwhile="the release directory is empty: release-package.sh made no .dmg" ;;
    smoke)
        name="release-smoke.sh (macOS)"
        owns="install the exact .dmg of this release outside the checkout and run the clean-home smoke test through its launcher, with an accented home"
        meanwhile="the pinned JDK's own sun.jnu.encoding under LANG unset, C and POSIX with an accented path is shown by scripts/ci/release-platform-checks.sh -- the JDK's behaviour, not the packaged launcher's" ;;
    no-test-bridge)
        name="release-no-test-bridge.sh (macOS)"
        owns="inspect the macOS application for test machinery"
        meanwhile="there is no macOS application to inspect" ;;
    *)
        printf 'release-macos-unbuilt.sh: STEP must be package, checksums, smoke or no-test-bridge, got %s\n' "${1:-nothing}" >&2
        exit 2 ;;
esac

exec bash "${SCRIPT_DIR}/stub-lib.sh" \
    --script "${name}" \
    --phase  "PHASE-16" \
    --installed-by "PHASE-16" \
    --owns   "${owns}" \
    --spec   "specification.rst, Supported Platforms (macOS arm64: .dmg/.pkg via jpackage) and Release pipeline" \
    --waits-for "${RULE}" \
    --meanwhile "${meanwhile}"
