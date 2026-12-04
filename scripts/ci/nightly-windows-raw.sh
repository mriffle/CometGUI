#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# nightly-windows-raw.sh -- the Windows Thermo RAW smoke test through the
# product (specification, Nightly pipeline: "a Windows Thermo RAW smoke test
# where infrastructure permits"; AC-TST-11; PHASE-16, "The Thermo RAW
# fixture", step 2; Phase 16 unit 11).  It replaces the stub PHASE-01
# installed and PHASE-15 kept.  It runs on nightly.yml's Windows job only:
# Comet reads Thermo RAW files only on Windows, with CometWrapper.dll and the
# two ThermoFisher.CommonCore libraries beside it.
#
# What it runs, in the job's own checkout:
#   1. python scripts/ci/windows_raw_smoke.py fetch --dest _build/raw-smoke/fixture
#      -- ph050213_18.raw (D-019; PRIDE PXD002914, LTQ Velos, 9,961,477
#      bytes) fetched from PRIDE in one attempt and held to its size and
#      SHA-256, and a copy of the committed proteome
#      fixtures/synechococcus-wh8102/UP000001422_84588.fasta held to its pin.
#      Any other bytes, a failed download or an extra file is refused, exit 1,
#      before anything is searched.  The RAW file is never committed (its
#      project states EBI terms of use) and nothing is uploaded.
#   2. One Maven run of org.cometgui.app.matrix.WindowsRawSmoke (opt-in,
#      -Dcometgui.matrix=true): the product's Tool Manager installs, into an
#      empty cache and from their pinned upstream URLs, every Comet the product
#      offers on Windows with its three Thermo companions, and Percolator
#      3.07.1; each Comet's probe must advertise THERMO_RAW_WINDOWS; the
#      product's whole Comet -> Percolator workflow (its run port, its command
#      builders, its engine) searches the RAW file against the FASTA with
#      D-019's seven ion-trap values (fixtures/synechococcus-wh8102/
#      ion-trap-search.params), twice per Comet, every exact invariant of the
#      version matrix asserted.
#   3. python scripts/ci/windows_raw_smoke.py grade -- green only when every
#      Comet manifests/tools.json offers on windows-x86-64 has both its rows,
#      every check passed, the RAW file searched is D-019's, Comet searched at
#      least one spectrum, the second run equals the first, and the first
#      equals its reviewed golden exactly
#      (cometgui-app/src/test/resources/goldens/comet-<c>_percolator-3.07.1/
#      fixture-<digest>.windows-x86-64.json, R-TEST-07).  A Comet with no
#      reviewed golden is RED and its candidate is printed for review.
#
# What it does not show: a clean end-user Windows machine (the runner image
# has the Visual C++ runtime and .NET Comet needs), the packaged installer
# (Tier B in release.yml), any RAW file but D-019's, the GUI.  No RAW
# converter is used anywhere (PHASE-16, "No RAW converter enters the
# project").
#
# On any host but Windows it refuses, exit 3, and searches nothing: there is
# no non-Windows way to make this check, and a step that exits 0 having
# tested nothing is indistinguishable from one that passed.
#
# Concurrency, the same on every runner (serial at four cores or fewer by
# construction): one download; one Maven test JVM (no -T); the runs one after
# another; Comet num_threads 4 and Percolator's own default (3) inside each.
#
# Network: ftp.pride.ebi.ac.uk (the RAW file, by its pin), the manifest's
# download URLs and the GitHub storage hosts they redirect to, and Maven's
# repository.  Disk: about 150 MB under _build/raw-smoke/.
# Report: _build/raw-smoke/report/ (rows/*.json, maven.log, grade.txt).
# Exit status: 0 green; 1 red (each problem named); 2 misuse or a broken
# environment; 3 not a Windows host.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"

[ "$#" -eq 0 ] || { printf 'nightly-windows-raw.sh: takes no arguments\n' >&2; exit 2; }

case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) ;;
    *)
        printf 'nightly-windows-raw.sh: REFUSED -- this host is %s, not Windows.\n' "$(uname -s)" >&2
        printf '  Comet reads Thermo RAW files only on Windows; nothing was searched, and this\n' >&2
        printf '  is not a pass.  The check runs on nightly.yml'"'"'s Windows job.\n' >&2
        exit 3 ;;
esac
# native PATH -- the path as a Windows program (Python, Maven's JVM) reads it.
native() { cygpath -m -- "$1"; }

PYTHON=""
for candidate in "${ROOT}/.venv/bin/python" "$(command -v python3 || true)" "$(command -v python || true)"; do
    if [ -n "${candidate}" ] && "${candidate}" -c 'import sys; sys.exit(sys.version_info < (3, 9))' 2>/dev/null; then
        PYTHON="${candidate}"
        break
    fi
done
[ -n "${PYTHON}" ] || { printf 'nightly-windows-raw.sh: no Python 3.9 or newer\n' >&2; exit 2; }

OUT="${ROOT}/_build/raw-smoke"
FIXTURE="${OUT}/fixture"
REPORT="${OUT}/report"
rm -rf -- "${REPORT}"
mkdir -p -- "${REPORT}"

printf '\n== 1. The RAW fixture (D-019), by its pin\n'
fetch_status=0
"${PYTHON}" -B "${SCRIPT_DIR}/windows_raw_smoke.py" fetch --dest "$(native "${FIXTURE}")" || fetch_status=$?
if [ "${fetch_status}" -ne 0 ]; then
    printf 'nightly-windows-raw.sh: RED -- the fixture was refused (exit %d); nothing was searched\n' "${fetch_status}" >&2
    exit 1
fi

printf '\n== 2. WindowsRawSmoke through the product\n'
if [ ! -f "${ROOT}/tools/env.sh" ]; then
    bash "${ROOT}/scripts/ci/toolchain.sh" || { printf 'nightly-windows-raw.sh: the project toolchain could not be provisioned\n' >&2; exit 2; }
fi
# shellcheck disable=SC1091
. "${ROOT}/tools/env.sh"
command -v mvn > /dev/null 2>&1 || { printf 'nightly-windows-raw.sh: no mvn after sourcing tools/env.sh\n' >&2; exit 2; }
STARTED="$(date +%s)"
mvn_status=0
# No locale variable: Windows's JVM takes the ANSI code page whatever it is
# given (release-e2e.sh, W6a), and the fixture's paths are plain ASCII.
(cd -- "${ROOT}" && mvn -B -Dmaven.repo.local="$(native "${ROOT}/_build/m2repo")" \
    -Dspotless.check.skip=true -Dcheckstyle.skip=true -Dspotbugs.skip=true -Djacoco.skip=true \
    -pl cometgui-app -am test -Dtest=WindowsRawSmoke -Dsurefire.failIfNoSpecifiedTests=false \
    -Dcometgui.matrix=true -Dcometgui.matrix.report="$(native "${REPORT}")" \
    -Dcometgui.matrix.fixture="$(native "${FIXTURE}")") > "${REPORT}/maven.log" 2>&1 || mvn_status=$?
grep -E 'Tests run:.*WindowsRawSmoke|BUILD (SUCCESS|FAILURE)|Total time' "${REPORT}/maven.log" | sed 's/^/  maven: /' || true
printf 'Maven exited %d after %d s (log: %s)\n' "${mvn_status}" "$(( $(date +%s) - STARTED ))" "${REPORT#"${ROOT}/"}/maven.log"
if [ "${mvn_status}" -ne 0 ]; then
    printf '  the last 60 lines of the Maven log:\n'
    tail -n 60 "${REPORT}/maven.log" | sed 's/^/  | /'
fi

printf '\n== 3. The grade, against the reviewed goldens\n'
grade_status=0
"${PYTHON}" -B "${SCRIPT_DIR}/windows_raw_smoke.py" grade --report "$(native "${REPORT}")" \
    --fixture "$(native "${FIXTURE}")" --maven-exit "${mvn_status}" || grade_status=$?
if [ "${grade_status}" -ne 0 ]; then
    printf 'nightly-windows-raw.sh: RED -- Maven exited %d, the grade exited %d (above)\n' "${mvn_status}" "${grade_status}" >&2
    exit 1
fi
printf 'nightly-windows-raw.sh: GREEN -- every offered Windows Comet read the RAW file through the product, equal to its reviewed golden\n'
