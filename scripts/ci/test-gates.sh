#!/usr/bin/env bash
#
# test-gates.sh -- the JaCoCo coverage gate and the ArchUnit rules, and the
# mutation checks that need every module compiled.
#
# The specification's "JaCoCo coverage gate" and "ArchUnit tests" items.  Both
# ran inside mvn verify and this stage proves they were not vacuous.
#
# PIT IS NOT RUN HERE (PHASE-16 unit 7d round 3).  The owner made it a check
# of its own on 2026-11-30: the pull-request workflow's job `mutation` runs it
# in parallel pieces, scripts/ci/mutation-piece.sh, each over its own modules,
# so that this job keeps its 90 minutes.  What a piece cannot check, because it
# compiles only its own modules, is checked here over all of them (build.sh
# --gates-without-pit: every targetClasses entry has compiled code in a module
# that switches the gate on, and every module with critical-package code
# switches it on).  A plain `bash scripts/build.sh` runs and grades the whole
# PIT in its gates stage, as before.
#
# There is no second implementation of this check: this script runs
# `scripts/build.sh --only gates --gates-without-pit`, which is the same stage
# function the one documented build command runs.  That is what stops the
# pull-request pipeline and the local gate from drifting into different things.
#
# Exit status: whatever scripts/build.sh exits -- 0 only if the stage passed.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
cd -- "${PROJECT_ROOT}"
exec bash scripts/build.sh --only gates --gates-without-pit "$@"
