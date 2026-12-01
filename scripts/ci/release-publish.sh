#!/usr/bin/env bash
#
# release-publish.sh -- DELIBERATE STUB installed by PHASE-01, and the guard
# that keeps the release workflow from publishing; its words made true by
# PHASE-16 unit 9 (P16-5: steps with no infrastructure).
#
# WHERE CometGUI IS PUBLISHED IS DECIDED (D-008, 2026-08-30; DECISIONS.rst):
# the repository's remote, kept in one place and not repeated here.  WHETHER
# and WHEN a release is published is not: creating a release is the owner's
# act, Phase 16 is forbidden to create one, and the release workflow holds no
# credential, names no remote and has only read permission
# (scripts/ci/check-workflows.py refuses a secret, a git push, a write
# permission or a publishing command in it).  So this step publishes nothing
# and says so by exiting 70 -- never 0 -- as the workflow's last step: it is
# reached only when every step before it has passed, and even then it
# refuses.
#
# What it would need to become real: the owner's decision to publish a
# release; a token with permission to create one, given to the workflow as a
# secret, which the workflow check would then have to admit deliberately; and
# the release's artefacts, SHA256SUMS and SBOM from the three runners
# gathered into one release.
#
# Exits 70 (never 0) via scripts/ci/stub-lib.sh.  Making it exit 0 to turn a
# pipeline green is a gate weakening and a rejection at sign-off.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
exec bash "${SCRIPT_DIR}/stub-lib.sh" \
    --script "release-publish.sh" \
    --phase  "PHASE-16" \
    --owns   "publish the release, only if every preceding gate passed" \
    --spec   "specification.rst, Release pipeline; DECISIONS.rst D-008 (where: decided 2026-08-30)" \
    --waits-for "the owner's decision to publish a release; this workflow holds no credential and has read permission only, and creating a release is forbidden in Phase 16 (P16-5)" \
    --ci-needs "a token able to create a release, given as a secret the workflow check deliberately admits, and the three runners' artefacts, SHA256SUMS and SBOM gathered into one release" \
    --completed-by "the owner decides to publish and the workflow is given the means; until then this guard refuses"
