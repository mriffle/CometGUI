#!/usr/bin/env bash
#
# nightly-windows-raw.sh -- DELIBERATE STUB installed by PHASE-01, kept by
# PHASE-15 because what it waits for is a runner and a fixture, not work.
#
# Needs the RAW smoke test through the product, on a Windows runner (Phase 16
# unit 11, not built yet).  The RAW fixture is decided (D-019, option A:
# ph050213_18.raw, fetched by checksum from PRIDE and never committed, its
# project stating EBI terms of use), and Phase 16 unit 1 showed both Comet
# releases reading it with bare tools on a Windows runner
# (scripts/spikes/windows-raw-trial/); the step through the product, against a
# reviewed golden taken from a runner, is what is missing.  This environment
# has no Windows machine.  It says so through stub-lib.sh --waits-for, which
# the hardening harness's census (scripts/verify-hardening-gates.sh, control
# K) requires of every PHASE-15 stub.
#
# Exits 70 (never 0) via scripts/ci/stub-lib.sh, naming PHASE-15 as the owner.
# Replacing this file with the real check is PHASE-15's work; making it exit 0
# to turn a pipeline green is a gate weakening and a rejection at sign-off.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
exec bash "${SCRIPT_DIR}/stub-lib.sh" \
    --script "nightly-windows-raw.sh" \
    --phase  "PHASE-15" \
    --owns   "run the Windows Thermo RAW search smoke test on a Windows runner" \
    --spec   "specification.rst, Nightly pipeline; AC-TST-11 (\"healthy when that feature ships\")" \
    --waits-for "the smoke test through the product on a Windows runner (Phase 16 unit 11): the product probing Comet's THERMO_RAW_WINDOWS -- Comet reads Thermo RAW only on Windows, with CometWrapper.dll and the ThermoFisher.* companions beside it -- and searching D-019's ph050213_18.raw against a reviewed golden taken from a runner; only unit 1's bare-tools trial has run there, and there is no Windows machine in this environment" \
    --ci-needs "nightly.yml's windows job (windows-latest) with the offered Windows Comet installed by the Tool Manager, ph050213_18.raw fetched by checksum from PRIDE (D-019; never committed), and the WH8102 FASTA committed under fixtures/synechococcus-wh8102/" \
    --meanwhile "nothing runs it: the version matrix records feature:thermo-raw:<comet>:windows-x86-64 as UNVERIFIED with this reason (bash scripts/matrix/run-matrix.sh)"
