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
#   bash scripts/ci/release-e2e.sh --self-test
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
# SELF-TEST (--self-test; PHASE-16 unit 10a round 2).  The checks this file
# makes before any Maven run, each seen to bite, on a stand-in tree in a
# temporary directory: a copy of this file, release-checksums.sh and
# release_e2e_grade.py; a small file as the release archive, its .sha256 and
# SHA256SUMS; a copy of it in _build/package/linux; empty display
# directories; and a make-phase00-outputs.sh that stops the run where the
# inputs would be made, so no Maven runs and nothing is downloaded (seconds).
# Each case runs the copy and requires its exit status AND its own words:
#   green: the Limelight step on a canonical record that names this archive;
#   green as far as step 3: canonical and no-XML with the package archive
#     identical to the release archive (they stop at the stand-in inputs);
#   red: the package archive one byte away from the release archive (its own
#     .sha256 made to agree), for canonical and for no-XML; the release
#     archive changed after SHA256SUMS; the Limelight step with no canonical
#     record, with a record naming another SHA-256, with a kept report
#     changed after its digest, and with step 27 (upload) skipped in it;
#   70: every step with uname answering as Windows (MINGW64) and as macOS
#     (Darwin), naming unit 10b.
# It never runs on the real tree and changes nothing the steps do.  Run by
# scripts/verify-e2e-gates.sh's control P, which matches its PASSED line.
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

usage() { sed -n '7,108p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
die() { printf 'release-e2e.sh: FAILED: %s\n' "$*" >&2; exit 1; }
misuse() { printf 'release-e2e.sh: %s\n' "$*" >&2; usage >&2; exit 2; }

# ---------------------------------------------------------------- self-test --

ST_NAME="CometGUI-1.0.0-linux-x86_64.tar.gz"
ST_STOP="release-e2e.sh --self-test: the stand-in make-phase00-outputs.sh stops the run here"
ST_TIERB_SOURCE="cometgui-app/src/test/java/org/cometgui/app/e2e/tierb/TierBCanonicalScenarioTest.java"

# st_tree DIR -- a stand-in checkout whose release and package archive agree.
st_tree() {
    local t="$1"
    mkdir -p -- "${t}/scripts/ci" "${t}/scripts/fixtures" "${t}/_build/release/linux" "${t}/_build/package/linux" \
        "${t}/tools/x11-bookworm-20260829" "${t}/tools/fontstack-bookworm-20260829" "$(dirname -- "${t}/${ST_TIERB_SOURCE}")"
    cp -- "${SCRIPT_DIR}/release-e2e.sh" "${SCRIPT_DIR}/release-checksums.sh" "${SCRIPT_DIR}/release_e2e_grade.py" \
        "${t}/scripts/ci/"
    printf '#!/usr/bin/env bash\necho "%s"\nexit 3\n' "${ST_STOP}" > "${t}/scripts/fixtures/make-phase00-outputs.sh"
    printf 'a stand-in release archive for release-e2e.sh --self-test\n' > "${t}/_build/release/linux/${ST_NAME}"
    (cd -- "${t}/_build/release/linux" && sha256sum -- "${ST_NAME}" > "${ST_NAME}.sha256" \
        && sha256sum -- "${ST_NAME}" "${ST_NAME}.sha256" > SHA256SUMS)
    cp -p -- "${t}/_build/release/linux/${ST_NAME}" "${t}/_build/release/linux/${ST_NAME}.sha256" \
        "${t}/_build/package/linux/"
    printf '%s\n' 'package org.cometgui.app.e2e.tierb;' '' 'class TierBCanonicalScenarioTest {' \
        '    @Test' '    void pdv() {' '    }' '' '    @Test' '    void limelightConversion() {' '    }' '' \
        '    @Test' '    void upload() {' '    }' '}' > "${t}/${ST_TIERB_SOURCE}"
}

# st_record DIR SHA256 UPLOAD -- the canonical step's record and kept report,
# as the canonical step leaves them; UPLOAD is "pass" or "skip".
st_record() {
    local t="$1" sum="$2" upload="$3" c="$1/_build/release-e2e/canonical" since class
    class="org.cometgui.app.e2e.tierb.TierBCanonicalScenarioTest"
    mkdir -p -- "${c}/reports"
    since="$(date +%s)"
    {
        printf '<?xml version="1.0" encoding="UTF-8"?>\n<testsuite name="%s" tests="3">\n' "${class}"
        printf '  <testcase name="pdv" classname="%s"/>\n' "${class}"
        printf '  <testcase name="limelightConversion" classname="%s"/>\n' "${class}"
        if [ "${upload}" = skip ]; then
            printf '  <testcase name="upload" classname="%s"><skipped message="Assumption failed"/></testcase>\n' "${class}"
        else
            printf '  <testcase name="upload" classname="%s"/>\n' "${class}"
        fi
        printf '</testsuite>\n'
    } > "${c}/reports/TEST-${class}.xml"
    (cd -- "${c}" && find reports -type f -name 'TEST-*.xml' -exec sha256sum -- {} + > reports.sha256)
    printf 'step=canonical\narchive=%s\narchive-sha256=%s\nclasses=%s\nstarted-epoch=%s\nmaven-exit=0\ngrade-exit=0\n' \
        "${ST_NAME}" "${sum}" "${class}" "${since}" > "${c}/record.txt"
}

# st_case LABEL TREE STEP UNAME WANT_EXIT WORDS [ABSENT_WORDS] -- run the
# tree's copy; the case holds when the exit status is WANT_EXIT, the output
# holds WORDS and, if given, does not hold ABSENT_WORDS.  UNAME "-" is the
# host's own; otherwise a uname answering it is first on PATH.
ST_CASES=0
ST_MISSED=0
st_case() {
    local label="$1" t="$2" step="$3" uname="$4" want="$5" words="$6" absent="${7:-}" got=0 path="${PATH}"
    if [ "${uname}" != "-" ]; then
        mkdir -p -- "${t}/fake-bin"
        printf '#!/bin/sh\necho %s\n' "${uname}" > "${t}/fake-bin/uname"
        chmod +x -- "${t}/fake-bin/uname"
        path="${t}/fake-bin:${PATH}"
    fi
    env -u GITHUB_ACTIONS -u RUNNER_TEMP PATH="${path}" bash "${t}/scripts/ci/release-e2e.sh" "${step}" \
        > "${t}.out" 2>&1 || got=$?
    ST_CASES=$((ST_CASES + 1))
    if [ "${got}" -eq "${want}" ] && grep -qF -- "${words}" "${t}.out" \
        && { [ -z "${absent}" ] || ! grep -qF -- "${absent}" "${t}.out"; }; then
        printf '  OK     %s: exit %s, "%s"\n' "${label}" "${got}" "${words}"
    else
        ST_MISSED=$((ST_MISSED + 1))
        printf '  MISSED %s: exit %s (expected %s and "%s"%s); it printed:\n' "${label}" "${got}" "${want}" \
            "${words}" "${absent:+, without \"${absent}\"}"
        tail -6 -- "${t}.out" | sed 's/^/           | /'
    fi
}

self_test() {
    local work n=0 t sum other
    command -v sha256sum > /dev/null 2>&1 || { echo "release-e2e.sh --self-test: no sha256sum" >&2; return 2; }
    command -v python3 > /dev/null 2>&1 || { echo "release-e2e.sh --self-test: no python3 for the grader" >&2; return 2; }
    work="$(mktemp -d "${TMPDIR:-/tmp}/release-e2e-self-test.XXXXXX")" \
        || { echo "release-e2e.sh --self-test: no temporary directory" >&2; return 2; }
    # shellcheck disable=SC2064
    trap "rm -rf -- '${work}'" EXIT
    fresh() { n=$((n + 1)); t="${work}/t${n}"; st_tree "${t}"; sum="$(sha256sum -- "${t}/_build/release/linux/${ST_NAME}" | cut -d' ' -f1)"; }

    echo "release-e2e.sh --self-test: stand-in trees under ${work}"
    fresh; st_record "${t}" "${sum}" pass
    st_case "limelight: the canonical record names this archive and steps 26-27 passed" "${t}" limelight - 0 \
        "release-e2e.sh: PASSED -- limelight: steps 26-27 of the canonical run of ${ST_NAME} ran and passed"
    local step
    for step in canonical noxml; do
        fresh
        st_case "${step}: the package archive is the release archive (runs on to the inputs)" "${t}" "${step}" - 1 \
            "_build/package/linux/${ST_NAME} is byte for byte _build/release/linux/${ST_NAME}, and its .sha256 verifies"
        grep -qF -- "${ST_STOP}" "${t}.out" || { ST_MISSED=$((ST_MISSED + 1)); echo "  MISSED ${step}: did not reach step 3 (the inputs)"; }
        fresh
        printf 'X' | dd of="${t}/_build/package/linux/${ST_NAME}" bs=1 seek=10 conv=notrunc status=none
        (cd -- "${t}/_build/package/linux" && sha256sum -- "${ST_NAME}" > "${ST_NAME}.sha256")
        st_case "${step}: the package archive one byte away from the release archive" "${t}" "${step}" - 1 \
            "is not byte for byte the release archive _build/release/linux/${ST_NAME}: Tier B would test another artefact" \
            "${ST_STOP}"
    done
    fresh
    printf 'X' | dd of="${t}/_build/release/linux/${ST_NAME}" bs=1 seek=10 conv=notrunc status=none
    st_case "canonical: the release archive changed after SHA256SUMS" "${t}" canonical - 1 \
        "the release directory does not match its SHA256SUMS; nothing was run" "${ST_STOP}"
    fresh
    st_case "limelight: no canonical record" "${t}" limelight - 1 \
        "the canonical step did not run in this job"
    fresh; other="$(printf 'another archive' | sha256sum | cut -d' ' -f1)"; st_record "${t}" "${other}" pass
    st_case "limelight: the canonical record names another SHA-256" "${t}" limelight - 1 \
        "the canonical run tested an archive with SHA-256 ${other}, not this release's ${sum}"
    fresh; st_record "${t}" "${sum}" pass
    sed -i 's/name="pdv"/name="pdv" time="1"/' "${t}/_build/release-e2e/canonical/reports/"TEST-*.xml
    st_case "limelight: a kept report changed after its digest was recorded" "${t}" limelight - 1 \
        "the canonical step's kept reports no longer match the digests recorded with them"
    fresh; st_record "${t}" "${sum}" skip
    st_case "limelight: step 27 (upload) skipped in the canonical run" "${t}" limelight - 1 \
        "steps 26-27 did not both run and pass on ${ST_NAME}"
    local host platform
    for host in MINGW64_NT-10.0-20348:windows Darwin:macos; do
        platform="${host#*:}"
        for step in canonical limelight noxml; do
            fresh
            st_case "${step} on ${platform}" "${t}" "${step}" "${host%%:*}" 70 \
                "NOT RUN ON ${platform} -- release-e2e-${step}.sh" "${ST_STOP}"
            grep -qF -- "PHASE-16 unit 10b" "${t}.out" \
                || { ST_MISSED=$((ST_MISSED + 1)); echo "  MISSED ${step} on ${platform}: unit 10b not named"; }
        done
    done
    if [ "${ST_MISSED}" -ne 0 ]; then
        echo "release-e2e.sh --self-test: FAILED -- ${ST_MISSED} of ${ST_CASES} case(s) not as expected"
        return 1
    fi
    echo "release-e2e.sh --self-test: PASSED -- ${ST_CASES} cases (the Limelight step green on a record of this archive; canonical and no-XML on to the inputs with the package archive identical; red on the package archive one byte away, the release archive changed after SHA256SUMS, no canonical record, a record of another SHA-256, a kept report changed, step 27 skipped; 70 naming unit 10b on Windows and macOS)"
    return 0
}

STEP="${1:-}"
case "${STEP}" in
    --help|-h) usage; exit 0 ;;
    --self-test) [ "$#" -eq 1 ] || misuse "--self-test takes no other argument"; self_test; exit $? ;;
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
