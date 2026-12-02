#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 The CometGUI authors.
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-e2e.sh -- the release pipeline's three end-to-end steps, run against
# the exact artefact this job built and checksummed (PHASE-16 unit 10a).  The
# workflow calls them through release-e2e-canonical.sh, release-e2e-limelight.sh
# and release-e2e-noxml.sh, each one line that names its step here.
#
#   bash scripts/ci/release-e2e.sh canonical|limelight|noxml
#   bash scripts/ci/release-e2e.sh --help
#
# ON LINUX (the reference platform; the Tier B classes are @EnabledOnOs(LINUX)
# and drive the Linux archive):
#
#   canonical  1. scripts/ci/release-checksums.sh --verify: _build/release/linux
#                 matches its SHA256SUMS; nothing is run from an artefact that
#                 does not;
#              2. THE EXACT ARTEFACT.  Tier B installs the one archive in
#                 _build/package/linux (InstalledCometGui, with its .sha256);
#                 it must be byte for byte the release archive SHA256SUMS
#                 vouches for (cmp), so the archive tested is the archive
#                 released;
#              3. the display (scripts/ci/x11stack.sh, scripts/ci/fontstack.sh:
#                 Debian 12 packages by SHA-256 from snapshot.debian.org) and the
#                 inputs (scripts/fixtures/make-phase00-outputs.sh: the test
#                 fixture by checksum, Percolator 3.09 from its pinned upstream
#                 packages, the pinned artefact mirror) -- each made only where
#                 absent, from pinned sources only;
#              4. one Maven run, LC_ALL=C.UTF-8, -Dcometgui.e2e=true, of
#                 TierBCanonicalScenarioTest (all thirty steps of the canonical
#                 scenario, in 24 test methods) and TierBLocaleControlTest (the
#                 launched process's locale, and the harness failing loudly on a
#                 non-UTF-8 one);
#              5. graded by scripts/ci/release_e2e_grade.py from the surefire XML
#                 this run wrote: every @Test method each class's source
#                 declares ran once and passed -- zero tests, a skip, an
#                 assumption, a failure or a retry is red;
#              6. the release directory verified again and the archive compared
#                 again: the run did not change what is released;
#              7. the reports, the Maven log and record.txt (the archive's name
#                 and SHA-256, the run's start, each status) kept under
#                 _build/release-e2e/canonical/.
#   limelight  The Limelight half of the canonical scenario is steps 26-27 --
#              the real converter installed on first use and run on the
#              installed runtime, its XML valid against the converter's XSD and
#              holding the raw table's PSMs (limelightConversion), and the upload
#              to the D-007 fake on loopback, with the final submit (upload).
#              They are two of the canonical class's ordered methods: steps 28-30
#              build on them, and running them alone would mean running steps
#              1-25 again first.  So this step does NOT run the scenario twice.
#              It verifies the release directory, requires the canonical step's
#              record to name this very archive by SHA-256 and its kept reports
#              to match the digests recorded with them, and grades those two
#              methods by name from that one run's report: each ran once and
#              passed.  The canonical step has already required all 24; this
#              step is red on its own if either Limelight method did not pass.
#   noxml      Steps 1-3, 6 and 7 as canonical; step 4 runs
#              TierBNoXmlScenarioTest (Percolator 3.09 registered as a local
#              binary, the Limelight explanation, the compatible rerun installing
#              3.07.1, "Comet was not rerun" proved from disk), graded whole and
#              cometNotRerun by name.
#
# WHERE IT RUNS ON A RUNNER.  As release-smoke.sh does: on GitHub Actions
# (GITHUB_ACTIONS=true, not already in a container) the canonical and no-XML
# steps run in the pull-request job's Debian 12 container, read by digest from
# .github/workflows/pull-request.yml, started with docker run, the checkout and
# the runner's temporary directory at their own paths; as root,
# scripts/ci/container-packages.sh and scripts/ci/container-user.sh; then this
# script again as the unprivileged user cometgui.  The Limelight step reads a
# report and runs nothing of the product, so it runs on the runner itself.
# Anywhere else (a developer's machine, run-pipeline-locally.sh) every step
# runs on the host.
#
# ON WINDOWS AND MACOS each step exits 70 and says so: the Tier B classes
# drive the Linux archive only, and Windows and macOS Tier B is PHASE-16 unit
# 10b.  Never 0 there: a step that exits 0 having tested nothing is the one
# failure mode this project's pipelines exist to rule out.  This file does not
# use the project's stub helper, because on Linux it is a real step, and
# run-pipeline-locally.sh and the hardening census classify a step script by
# whether it names that helper.
#
# Exit status: 0 graded green; 1 a check failed (named); 2 misuse or a broken
# environment; 70 Windows or macOS (unit 10b).

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
X11_DIR="${ROOT}/tools/x11-bookworm-20260829"
FONT_DIR="${ROOT}/tools/fontstack-bookworm-20260829"
OUT="${ROOT}/_build/release/linux"
PKG="${ROOT}/_build/package/linux"
EVIDENCE="${ROOT}/_build/release-e2e"
TIERB="org.cometgui.app.e2e.tierb"
NOT_YET=70

usage() { sed -n '7,86p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
die() { printf 'release-e2e.sh: FAILED: %s\n' "$*" >&2; exit 1; }
misuse() { printf 'release-e2e.sh: %s\n' "$*" >&2; usage >&2; exit 2; }

STEP="${1:-}"
case "${STEP}" in
    --help|-h) usage; exit 0 ;;
    canonical|limelight|noxml) shift ;;
    *) misuse "name the step: canonical, limelight or noxml" ;;
esac
STAGE=host
case "${1:-}" in
    "") ;;
    --container-root) STAGE=container-root ;;
    --container-user) STAGE=container-user ;;
    *) misuse "unknown argument ${1}" ;;
esac

case "$(uname -s)" in
    Linux) PLATFORM=linux ;;
    Darwin) PLATFORM=macos ;;
    MINGW*|MSYS*|CYGWIN*) PLATFORM=windows ;;
    *) printf 'release-e2e.sh: unrecognised host %s\n' "$(uname -s)" >&2; exit 2 ;;
esac

if [ "${PLATFORM}" != linux ]; then
    printf '\n===============================================================================\n'
    printf ' NOT RUN ON %s -- release-e2e-%s.sh\n' "${PLATFORM}" "${STEP}"
    printf '===============================================================================\n'
    printf ' This step is real on Linux (PHASE-16 unit 10a): the Tier B classes run\n'
    printf ' against the exact release archive there.  They are @EnabledOnOs(LINUX) and\n'
    printf ' drive the Linux archive only, so on %s they would test nothing.\n' "${PLATFORM}"
    printf '   owned by    PHASE-16 unit 10b: Windows and macOS Tier B, as far as each goes\n'
    printf '   waits for   a Tier B harness for the %s artefact (the installer this job\n' "${PLATFORM}"
    printf '               built and smoke-tested) -- install, launch, bridge, display\n'
    printf ' It exits %d rather than 0 on purpose: a step that exits 0 having tested\n' "${NOT_YET}"
    printf ' nothing is indistinguishable from one that passed.\n'
    printf '===============================================================================\n\n'
    exit "${NOT_YET}"
fi

container_image() {
    local workflow="${ROOT}/.github/workflows/pull-request.yml" found
    found="$(sed -n 's/^[[:space:]]*image:[[:space:]]*\(docker\.io\/library\/debian@sha256:[0-9a-f]\{64\}\)[[:space:]]*$/\1/p' "${workflow}")"
    [ "$(printf '%s\n' "${found}" | grep -c .)" -eq 1 ] \
        || die "${workflow#"${ROOT}/"} must name the Debian 12 image by digest exactly once; found: ${found:-none}"
    printf '%s\n' "${found}"
}

case "${STAGE}" in
    host)
        if [ "${STEP}" != limelight ] && [ "${GITHUB_ACTIONS:-}" = true ] && [ ! -f /.dockerenv ]; then
            IMAGE="$(container_image)" || exit 1
            printf '== 0. into the pull-request job'"'"'s Debian 12 container: %s\n' "${IMAGE}"
            command -v docker > /dev/null 2>&1 || die "this runner has no docker; the Linux end-to-end steps run in the Debian 12 container"
            [ -n "${RUNNER_TEMP:-}" ] && [ -d "${RUNNER_TEMP}" ] || die "RUNNER_TEMP is not a directory"
            status=0
            docker run --rm --init \
                -v "${ROOT}:${ROOT}" -v "${RUNNER_TEMP}:${RUNNER_TEMP}" -w "${ROOT}" \
                -e GITHUB_ACTIONS=true -e GITHUB_WORKSPACE="${ROOT}" -e RUNNER_TEMP="${RUNNER_TEMP}" \
                "${IMAGE}" bash "${ROOT}/scripts/ci/release-e2e.sh" "${STEP}" --container-root || status=$?
            [ "${status}" -eq 0 ] || die "the ${STEP} end-to-end step in the Debian 12 container failed (exit ${status}; above)"
            printf 'release-e2e.sh: PASSED -- %s, in %s\n' "${STEP}" "${IMAGE}"
            exit 0
        fi ;;
    container-root)
        [ -f /.dockerenv ] && [ "$(id -u)" -eq 0 ] \
            || die "--container-root is the first stage inside the Debian 12 container, as root"
        printf '== 0a. the image'"'"'s pinned packages (scripts/ci/container-packages.sh)\n'
        bash "${SCRIPT_DIR}/container-packages.sh" > "${RUNNER_TEMP:-/tmp}/release-e2e-${STEP}-packages.log" 2>&1 \
            || { tail -40 "${RUNNER_TEMP:-/tmp}/release-e2e-${STEP}-packages.log"; die "scripts/ci/container-packages.sh failed (above)"; }
        tail -3 "${RUNNER_TEMP:-/tmp}/release-e2e-${STEP}-packages.log"
        printf '\n== 0b. the unprivileged user (scripts/ci/container-user.sh)\n'
        bash "${SCRIPT_DIR}/container-user.sh" || die "scripts/ci/container-user.sh failed (above)"
        printf '\n== 0c. %s as that user\n' "$(grep PRETTY_NAME /etc/os-release | cut -d'"' -f2)"
        exec runuser -u cometgui -- env -i HOME=/home/cometgui PATH=/usr/local/bin:/usr/bin:/bin \
            GITHUB_ACTIONS=true RUNNER_TEMP="${RUNNER_TEMP:-}" \
            bash "${ROOT}/scripts/ci/release-e2e.sh" "${STEP}" --container-user ;;
    container-user)
        [ -f /.dockerenv ] && [ "$(id -u)" -ne 0 ] \
            || die "--container-user is the second stage inside the Debian 12 container, unprivileged"
        echo "in the Debian 12 container as $(id -un) (uid $(id -u))" ;;
esac

PY=""
for candidate in "${ROOT}/.venv/bin/python" "$(command -v python3 || :)"; do
    if [ -n "${candidate}" ] && "${candidate}" -c 'import sys' > /dev/null 2>&1; then PY="${candidate}"; break; fi
done
[ -n "${PY}" ] || { printf 'release-e2e.sh: no Python 3 that runs (.venv/bin/python or python3)\n' >&2; exit 2; }
GRADE=("${PY}" -I "${SCRIPT_DIR}/release_e2e_grade.py" --root "${ROOT}")
T0="$(date +%s)"

# the_archive -- verify the release directory; print the archive's name and SHA-256.
the_archive() {
    bash "${SCRIPT_DIR}/release-checksums.sh" --verify > "$1" 2>&1 \
        || { cat -- "$1"; die "the release directory does not match its SHA256SUMS; nothing was run"; }
    local archives
    shopt -s nullglob
    archives=("${OUT}"/CometGUI-*-linux-x86_64.tar.gz)
    shopt -u nullglob
    [ "${#archives[@]}" -eq 1 ] || die "expected one CometGUI-*-linux-x86_64.tar.gz in ${OUT#"${ROOT}/"}, found ${#archives[@]}"
    local name sum
    name="$(basename -- "${archives[0]}")"
    sum="$(sed -n "s/^\([0-9a-f]\{64\}\)  ${name//./\\.}\$/\1/p" "${OUT}/SHA256SUMS")"
    [ -n "${sum}" ] || die "SHA256SUMS does not name ${name}"
    printf '%s %s\n' "${name}" "${sum}"
}

# same_artefact NAME -- the archive Tier B installs is the release archive.
same_artefact() {
    local name="$1" found
    shopt -s nullglob
    found=("${PKG}"/CometGUI-*-linux-x86_64.tar.gz)
    shopt -u nullglob
    [ "${#found[@]}" -eq 1 ] && [ "$(basename -- "${found[0]}")" = "${name}" ] \
        || die "Tier B installs the one archive in ${PKG#"${ROOT}/"} (InstalledCometGui); it holds ${#found[@]} (${found[*]:-none}), not exactly ${name}"
    cmp -s -- "${PKG}/${name}" "${OUT}/${name}" \
        || die "${PKG#"${ROOT}/"}/${name} is not byte for byte the release archive ${OUT#"${ROOT}/"}/${name}: Tier B would test another artefact"
    (cd -- "${PKG}" && sha256sum -c --quiet -- "${name}.sha256") \
        || die "${PKG#"${ROOT}/"}/${name}.sha256 does not verify"
}

if [ "${STEP}" = limelight ]; then
    CANON="${EVIDENCE}/canonical"
    printf '== 1. the release directory matches its checksums\n'
    mkdir -p -- "${EVIDENCE}"
    ARCHIVE_INFO="$(the_archive "${EVIDENCE}/limelight-checksums.log")" || exit 1
read -r NAME SUM <<< "${ARCHIVE_INFO}"
    echo "release archive: ${NAME} (SHA-256 ${SUM})"
    printf '\n== 2. the canonical step'"'"'s run of this very archive\n'
    [ -s "${CANON}/record.txt" ] || die "no ${CANON#"${ROOT}/"}/record.txt: the canonical step did not run in this job, so there is no run of the scenario to grade steps 26-27 from"
    sed 's/^/  record: /' "${CANON}/record.txt"
    rec_sum="$(sed -n 's/^archive-sha256=//p' "${CANON}/record.txt")"
    rec_since="$(sed -n 's/^started-epoch=//p' "${CANON}/record.txt")"
    [ "${rec_sum}" = "${SUM}" ] || die "the canonical run tested an archive with SHA-256 ${rec_sum:-none}, not this release's ${SUM}"
    [ -n "${rec_since}" ] || die "${CANON#"${ROOT}/"}/record.txt names no start time"
    (cd -- "${CANON}" && sha256sum -c --quiet -- reports.sha256) \
        || die "the canonical step's kept reports no longer match the digests recorded with them"
    printf '\n== 3. steps 26-27 (limelightConversion, upload), by name, from that run'"'"'s surefire XML\n'
    status=0
    "${GRADE[@]}" --reports "${CANON}/reports" --since "${rec_since}" \
        --named "${TIERB}.TierBCanonicalScenarioTest#limelightConversion,upload" || status=$?
    [ "${status}" -eq 0 ] || die "steps 26-27 did not both run and pass on ${NAME} (above)"
    printf '\nrelease-e2e.sh: PASSED -- limelight: steps 26-27 of the canonical run of %s ran and passed (%s s)\n' \
        "${NAME}" "$(( $(date +%s) - T0 ))"
    exit 0
fi

if [ "${STEP}" = canonical ]; then
    CLASSES=("${TIERB}.TierBCanonicalScenarioTest" "${TIERB}.TierBLocaleControlTest")
    NAMED=()
else
    CLASSES=("${TIERB}.TierBNoXmlScenarioTest")
    NAMED=(--named "${TIERB}.TierBNoXmlScenarioTest#cometNotRerun")
fi
HERE="${EVIDENCE}/${STEP}"
rm -rf -- "${HERE}"
mkdir -p -- "${HERE}/reports"

printf '== 1. the release directory matches its checksums\n'
ARCHIVE_INFO="$(the_archive "${HERE}/checksums-before.log")" || exit 1
read -r NAME SUM <<< "${ARCHIVE_INFO}"
echo "release archive: ${NAME} (SHA-256 ${SUM})"

printf '\n== 2. the archive Tier B installs is that archive\n'
same_artefact "${NAME}"
echo "${PKG#"${ROOT}/"}/${NAME} is byte for byte ${OUT#"${ROOT}/"}/${NAME}, and its .sha256 verifies"

printf '\n== 3. the display and the inputs, from pinned sources where absent\n'
if [ -d "${X11_DIR}" ]; then echo "present: ${X11_DIR#"${ROOT}/"}"; else bash "${SCRIPT_DIR}/x11stack.sh" || die "scripts/ci/x11stack.sh failed"; fi
if [ -d "${FONT_DIR}" ]; then echo "present: ${FONT_DIR#"${ROOT}/"}"; else bash "${SCRIPT_DIR}/fontstack.sh" || die "scripts/ci/fontstack.sh failed"; fi
T_IN="$(date +%s)"
bash "${ROOT}/scripts/fixtures/make-phase00-outputs.sh" > "${HERE}/inputs.log" 2>&1 \
    || { tail -30 "${HERE}/inputs.log"; die "scripts/fixtures/make-phase00-outputs.sh failed (above)"; }
grep -E '^(== |-- |REFUSED)' "${HERE}/inputs.log" | sed 's/^/  /' | tail -20
echo "inputs: $(( $(date +%s) - T_IN )) s"

printf '\n== 4. Tier B: %s\n' "${CLASSES[*]##*.}"
# shellcheck disable=SC1091
. "${ROOT}/tools/env.sh"
selection="$(printf '%s,' "${CLASSES[@]##*.}")"
selection="${selection%,}"
rm -rf -- "${ROOT}/cometgui-app/target/surefire-reports"
STARTED="$(date +%s)"
mvn_status=0
(cd -- "${ROOT}" && LC_ALL=C.UTF-8 mvn -B -Dmaven.repo.local="${ROOT}/_build/m2repo" \
    -Dspotless.check.skip=true -Dcheckstyle.skip=true -Dspotbugs.skip=true -Djacoco.skip=true \
    -pl cometgui-app -am test -Dtest="${selection}" -Dsurefire.failIfNoSpecifiedTests=false \
    -Dcometgui.e2e=true) > "${HERE}/maven.log" 2>&1 || mvn_status=$?
grep -E 'Tests run:.*in org\.cometgui\.app\.e2e|BUILD (SUCCESS|FAILURE)|Total time' "${HERE}/maven.log" | sed 's/^/  maven: /'
echo "Maven exited ${mvn_status} after $(( $(date +%s) - STARTED )) s (log: ${HERE#"${ROOT}/"}/maven.log)"
for class in "${CLASSES[@]}"; do
    report="${ROOT}/cometgui-app/target/surefire-reports/TEST-${class}.xml"
    [ -f "${report}" ] && cp -p -- "${report}" "${HERE}/reports/"
done

printf '\n== 5. graded from this run'"'"'s surefire XML\n'
whole=()
for class in "${CLASSES[@]}"; do whole+=(--whole "${class}"); done
grade_status=0
"${GRADE[@]}" --reports "${HERE}/reports" --since "${STARTED}" "${whole[@]}" "${NAMED[@]}" || grade_status=$?

printf '\n== 6. the release is unchanged by the run\n'
ARCHIVE_INFO="$(the_archive "${HERE}/checksums-after.log")" || exit 1
read -r NAME_AFTER SUM_AFTER <<< "${ARCHIVE_INFO}"
[ "${NAME_AFTER} ${SUM_AFTER}" = "${NAME} ${SUM}" ] || die "the release archive changed during the run: ${NAME_AFTER} ${SUM_AFTER}"
same_artefact "${NAME}"
echo "the release directory still verifies and ${PKG#"${ROOT}/"}/${NAME} is still that archive"

(cd -- "${HERE}" && find reports -type f -name 'TEST-*.xml' -exec sha256sum -- {} + > reports.sha256)
{
    echo "step=${STEP}"
    echo "archive=${NAME}"
    echo "archive-sha256=${SUM}"
    echo "classes=${CLASSES[*]}"
    echo "started-epoch=${STARTED}"
    echo "maven-exit=${mvn_status}"
    echo "grade-exit=${grade_status}"
} > "${HERE}/record.txt"

if [ "${mvn_status}" -ne 0 ] || [ "${grade_status}" -ne 0 ]; then
    grep -E '^\[(ERROR|WARNING)\] (Tests run|Failures|  [A-Z]|Errors)' "${HERE}/maven.log" | head -20 | sed 's/^/  /' || :
    die "${STEP}: Maven exited ${mvn_status}, grading exited ${grade_status} (above; evidence in ${HERE#"${ROOT}/"})"
fi
printf '\nrelease-e2e.sh: PASSED -- %s on %s (SHA-256 %s): every test method ran and passed (%s s)\n' \
    "${STEP}" "${NAME}" "${SUM}" "$(( $(date +%s) - T0 ))"
