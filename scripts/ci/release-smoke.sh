#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-smoke.sh -- the release pipeline's clean-home packaged smoke test,
# run against the exact artefact scripts/ci/release-package.sh put in the
# release directory (PHASE-16 unit 8; a stub from PHASE-01, re-worded by
# PHASE-14 unit 9, until then).
#
#   bash scripts/ci/release-smoke.sh
#   bash scripts/ci/release-smoke.sh --self-test
#   bash scripts/ci/release-smoke.sh --help
#
# On Linux:
#   1. scripts/ci/release-checksums.sh --verify: the release directory,
#      _build/release/linux/, matches the SHA256SUMS written beside it -- an
#      artefact altered after its checksum is refused here, before anything is
#      installed;
#   2. the project-local X11 closure and font stack the smoke test's display
#      needs are provisioned where they are absent (scripts/ci/x11stack.sh and
#      scripts/ci/fontstack.sh, the runner's own provisioning, which check and
#      write nothing when they are present);
#   3. the pinned Limelight converter JAR the smoke test runs (S4) is taken
#      from scratch/phase05/artefacts/ when it is there with the SHA-256
#      manifests/tools.json pins, and otherwise downloaded from the URL
#      manifests/tools.json names into _build/release-smoke/ and refused
#      unless it has that SHA-256;
#   4. the archive in the release directory -- the one release-package.sh made
#      and SHA256SUMS vouches for, never a fresh build -- is installed by
#      scripts/package/install-archive.sh into a new directory outside the
#      checkout, read-only, as a user installs it;
#   5. scripts/package/smoke-installed.sh runs on that installation: S1-S11,
#      the packaging traps; S12-S14, the launcher starting the JVM in a
#      UTF-8 locale from an environment that names none; and S15, a java on
#      PATH and JAVA_HOME ignored;
#   6. the installation is removed.
#
# WHERE THE LINUX SMOKE RUNS (PHASE-16 unit 9 round 2; tier 1's ruling
# "Linux release qualification", 2026-12-01).  On a GitHub Actions runner
# (GITHUB_ACTIONS=true, not already in a container) steps 1-6 run inside the
# pull-request job's Debian 12 container: the image is read from
# .github/workflows/pull-request.yml, the one place its digest is written
# (check-workflows.py requires that), and started with docker run with the
# checkout and the runner's temporary directory at their own paths.  In it, as
# root, scripts/ci/container-packages.sh installs the image's pinned packages
# from snapshot.debian.org and scripts/ci/container-user.sh makes the
# unprivileged user cometgui with the runner account's uid, exactly as the
# pull-request job does; this script then runs again as that user
# (runuser), and that run is steps 1-6.  The X server and Mesa are the
# project-local X11 closure (scripts/ci/x11stack.sh: Debian 12 packages by
# SHA-256 from snapshot.debian.org), as in the pull-request job.
#   Why: release run 1 (2026-12-01) ran the smoke on the bare ubuntu-latest
# runner and five checks were red for the runner's sake, not the product's:
# S1, because that image has a java at /usr/bin/java (S7 showed the process
# ran the installed runtime regardless); S9 and S12-S14, because the
# runner's own Mesa drivers made the X server offer GLX that the project's
# Debian 12 client libraries could not use ("Error in glXCreateNewContext,
# remote GLX is likely disabled").  In the container neither is there; no
# check is loosened, and S15 now launches the application with a java on
# PATH and JAVA_HOME on purpose.  Anywhere else (a developer's machine,
# run-pipeline-locally.sh) steps 1-6 run on the host, as they always did.
#
# On Windows (PHASE-16 unit 9) steps 1 and 3 are the same; then
# scripts/package/smoke-installed-windows.py installs the release .msi with
# msiexec into a new directory outside the checkout, starts the installed
# CometGUI.exe with no Java on its PATH and a home whose name is not ASCII,
# and checks W0-W11 (its header), uninstalling it at the end.  smoke-
# installed.sh itself reads an X11 display and Linux's /proc and cannot run
# there.
#
# On macOS (PHASE-16 unit 9 round 2) steps 1 and 3 are the same; then
# scripts/package/smoke-installed-macos.py attaches the release .dmg, copies
# CometGUI.app out of it into a new directory outside the checkout, starts its
# launcher with a decoy java on PATH and JAVA_HOME, no locale variable, and an
# accented home and launch directory, and checks M0-M12 and L5-L11 (its
# header), removing it at the end.
#
# Both read the packaged launcher's JVM's properties with jcmd, the JDK's
# diagnostic command tool, from the project-local JDK (tools/env.sh).
#
# GIT BASH'S ARGUMENT CONVERSION (PHASE-16 unit 9 round 3).  On Windows this
# script runs in Git Bash, which rewrites any argument that looks like a POSIX
# path when it hands it to a native Windows program: under a mount it becomes
# the Windows path ("/d/a/x" -> "D:/a/x"), and anywhere else it is put under
# Git's own directory.  Release run 2 (2026-12-01) stopped at step 3 for it:
# the URL suffix "/v2.8.1/cometPercolator2LimelightXML.jar" reached Python as
# "C:/Program Files/Git/v2.8.1/cometPercolator2LimelightXML.jar" and matched
# no pin.  So every native program this script starts with an argument is
# started by native(): conversion off (MSYS_NO_PATHCONV=1 for Git for
# Windows, MSYS2_ARG_CONV_EXCL='*' for MSYS2), and each path converted on
# purpose by native_path (cygpath -w on Windows, unchanged elsewhere).  What
# a native program prints back as a path is turned into this shell's form by
# shell_path.  --self-test runs step 3 as Windows does on this host, with
# stand-ins for uname and cygpath and a Python that applies Git Bash's
# conversion unless it is turned off, and requires: the pin found with
# conversion off; release run 2's form of the command (conversion on)
# refused with release run 2's own message, word for word.
#
# Exit status: 0 every check passed on the release artefact; 1 a check
# failed (named); 2 misuse or a broken environment.

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
CONVERTER_URL_SUFFIX="/v2.8.1/cometPercolator2LimelightXML.jar"
LOCAL_CONVERTER="${ROOT}/scratch/phase05/artefacts/v2.8.1__cometPercolator2LimelightXML.jar"
X11_DIR="${ROOT}/tools/x11-bookworm-20260829"
FONT_DIR="${ROOT}/tools/fontstack-bookworm-20260829"

usage() { sed -n '7,102p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
die() { printf 'release-smoke.sh: FAILED: %s\n' "$*" >&2; exit 1; }
STAGE=host
case "${1:-}" in
    "") ;;
    --help|-h) usage; exit 0 ;;
    --self-test) [ "$#" -eq 1 ] || { usage >&2; exit 2; }; STAGE=self-test ;;
    # Internal: the two stages inside the Debian 12 container (see above).
    --container-root) STAGE=container-root ;;
    --container-user) STAGE=container-user ;;
    # Internal: step 3 alone, printing the converter's path (--self-test runs
    # it in a copy of this script).
    --converter-only) STAGE=converter-only ;;
    *) printf 'release-smoke.sh: unknown argument %s\n' "$1" >&2; usage >&2; exit 2 ;;
esac

case "$(uname -s)" in
    Linux) PLATFORM=linux ;;
    Darwin) PLATFORM=macos ;;
    MINGW*|MSYS*|CYGWIN*) PLATFORM=windows ;;
    *) printf 'release-smoke.sh: unrecognised host %s\n' "$(uname -s)" >&2; exit 2 ;;
esac

# native PROGRAM ARGS... -- start a native program with Git Bash's argument
# conversion off (GIT BASH'S ARGUMENT CONVERSION, above); every path among
# ARGS is given as native_path made it.  Off Windows the two variables mean
# nothing to anyone.
native() { MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL='*' "$@"; }
# native_path PATH -- PATH as a native program reads it.
native_path() { if [ "${PLATFORM}" = windows ]; then cygpath -w -- "$1"; else printf '%s\n' "$1"; fi; }
# shell_path TEXT -- a path a native program printed, as this shell names it
# (a Windows Python ends its line with a carriage return; it is dropped).
shell_path() {
    local printed="${1%$'\r'}"
    if [ "${PLATFORM}" = windows ]; then cygpath -u -- "${printed}"; else printf '%s\n' "${printed}"; fi
}

# pinned_converter -- step 3: print the path of the pinned Limelight
# converter JAR, taken from LOCAL_CONVERTER when it has the pinned SHA-256,
# else downloaded into WORK and refused unless it has it.
pinned_converter() {
    local printed
    printed="$(native "${PY}" - "$(native_path "${ROOT}/manifests/tools.json")" "${CONVERTER_URL_SUFFIX}" \
        "$(native_path "${LOCAL_CONVERTER}")" "$(native_path "${WORK}/cometPercolator2LimelightXML.jar")" <<'PY'
import hashlib, json, os, sys, urllib.request
manifest, suffix, local, target = sys.argv[1:5]
found = set()
def walk(node):
    if isinstance(node, dict):
        if str(node.get("url", "")).endswith(suffix) and "sha256" in node:
            found.add((node["url"], node["sha256"]))
        for value in node.values():
            walk(value)
    elif isinstance(node, list):
        for value in node:
            walk(value)
walk(json.load(open(manifest, encoding="utf-8")))
if len(found) != 1:
    sys.exit(f"manifests/tools.json names {len(found)} pins for a URL ending {suffix}; expected one")
url, pinned = found.pop()
def sha(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for block in iter(lambda: f.read(1 << 20), b""):
            h.update(block)
    return h.hexdigest()
if os.path.isfile(local) and sha(local) == pinned:
    print(f"using {local} (SHA-256 {pinned}, the pin)", file=sys.stderr)
    print(local)
    sys.exit(0)
print(f"downloading {url}", file=sys.stderr)
with urllib.request.urlopen(url, timeout=300) as response, open(target, "wb") as out:
    while True:
        block = response.read(1 << 20)
        if not block:
            break
        out.write(block)
got = sha(target)
if got != pinned:
    os.remove(target)
    sys.exit(f"{url} has SHA-256 {got}; manifests/tools.json pins {pinned}")
print(f"downloaded {url} (SHA-256 {got}, the pin)", file=sys.stderr)
print(target)
PY
)" || return 1
    shell_path "${printed}"
}

# self_test -- step 3 as Windows runs it, on this host (see GIT BASH'S
# ARGUMENT CONVERSION, above).
self_test() {
    local st real_python="" candidate
    for candidate in "${ROOT}/.venv/bin/python" "$(command -v python3 || :)"; do
        if [ -n "${candidate}" ] && "${candidate}" -c 'import sys' > /dev/null 2>&1; then real_python="${candidate}"; break; fi
    done
    [ -n "${real_python}" ] || { printf 'release-smoke.sh: no Python 3 that runs\n' >&2; exit 2; }
    st="$(mktemp -d "${TMPDIR:-/tmp}/release-smoke-selftest.XXXXXX")"
    # shellcheck disable=SC2064
    trap "rm -rf -- '${st}'" RETURN
    mkdir -p -- "${st}/fake" "${st}/root/scripts/ci" "${st}/root/manifests" "${st}/root/scratch/phase05/artefacts" "${st}/root/.venv/bin"
    cp -- "${BASH_SOURCE[0]}" "${st}/root/scripts/ci/release-smoke.sh"
    printf 'a stand-in for the converter JAR\n' > "${st}/root/scratch/phase05/artefacts/v2.8.1__cometPercolator2LimelightXML.jar"
    local pin
    pin="$("${real_python}" -c 'import hashlib,sys; print(hashlib.sha256(open(sys.argv[1],"rb").read()).hexdigest())' \
        "${st}/root/scratch/phase05/artefacts/v2.8.1__cometPercolator2LimelightXML.jar")"
    printf '{"tools": [{"url": "https://github.invalid/releases/download/v2.8.1/cometPercolator2LimelightXML.jar", "sha256": "%s"}]}\n' \
        "${pin}" > "${st}/root/manifests/tools.json"
    printf '#!/usr/bin/env bash\necho MINGW64_NT-10.0-20348\n' > "${st}/fake/uname"
    # cygpath -w|-u [--] PATH: the path unchanged -- on this host the native
    # form of a path IS its POSIX form, as "D:\a\x" is of "/d/a/x" there.
    printf '#!/usr/bin/env bash\ncase "$1" in -w|-u) shift ;; *) exit 2 ;; esac\n[ "$1" = -- ] && shift\nprintf "%%s\\n" "$1"\n' > "${st}/fake/cygpath"
    # The project virtualenv's python, as Git Bash hands arguments to it: unless
    # conversion is off, an argument beginning with one "/" is a POSIX path --
    # under a mount (a first component that exists here, as /c and /d exist
    # there) the same file; anywhere else under Git's own directory.  Then the
    # real Python, whose text output a Windows Python ends with CR LF.
    cat > "${st}/root/.venv/bin/python" <<'STANDIN'
#!/usr/bin/env bash
args=()
for a in "$@"; do
    if [ "${MSYS_NO_PATHCONV:-}" != 1 ] && [ "${MSYS2_ARG_CONV_EXCL:-}" != '*' ]; then
        case "${a}" in
            //*) a="${a#/}" ;;
            /*) first="${a#/}"; first="/${first%%/*}"; [ -d "${first}" ] || a="C:/Program Files/Git${a}" ;;
        esac
    fi
    args+=("${a}")
done
"${REAL_PYTHON}" "${args[@]}" | sed 's/$/\r/'
exit "${PIPESTATUS[0]}"
STANDIN
    chmod +x "${st}/fake/"* "${st}/root/.venv/bin/python"
    # Release run 2's form of step 3: the same command without native().
    sed 's|printed="$(native "${PY}" - |printed="$("${PY}" - |' "${st}/root/scripts/ci/release-smoke.sh" > "${st}/run2.sh"
    grep -q 'printed="$("${PY}" - ' "${st}/run2.sh" || { printf 'release-smoke.sh --self-test: could not make release run 2'"'"'s form\n' >&2; exit 2; }
    cp -- "${st}/run2.sh" "${st}/root/scripts/ci/release-smoke-run2.sh"
    local verdicts=() missed=0 rc out want_out="${st}/root/scratch/phase05/artefacts/v2.8.1__cometPercolator2LimelightXML.jar"
    local want_err="manifests/tools.json names 0 pins for a URL ending C:/Program Files/Git/v2.8.1/cometPercolator2LimelightXML.jar; expected one"
    rc=0
    out="$(PATH="${st}/fake:${PATH}" REAL_PYTHON="${real_python}" bash "${st}/root/scripts/ci/release-smoke.sh" --converter-only 2> "${st}/now.err")" || rc=$?
    if [ "${rc}" -eq 0 ] && [ "${out}" = "${want_out}" ]; then
        verdicts+=("OK      conversion off: the pin found; the path printed exactly (carriage return dropped)")
    else
        verdicts+=("MISSED  conversion off: exit ${rc}, printed $(printf '%q' "${out}"); $(tr '\n' '|' < "${st}/now.err")")
        missed=$((missed + 1))
    fi
    rc=0
    out="$(PATH="${st}/fake:${PATH}" REAL_PYTHON="${real_python}" bash "${st}/root/scripts/ci/release-smoke-run2.sh" --converter-only 2> "${st}/run2.err")" || rc=$?
    if [ "${rc}" -ne 0 ] && grep -qxF "${want_err}" "${st}/run2.err"; then
        verdicts+=("OK      release run 2's form: refused as on the runner: ${want_err}")
    else
        verdicts+=("MISSED  release run 2's form: exit ${rc}; the stand-in did not reproduce the runner's message: $(tr '\n' '|' < "${st}/run2.err")")
        missed=$((missed + 1))
    fi
    printf '  %s\n' "${verdicts[@]}"
    if [ "${missed}" -ne 0 ]; then
        echo "release-smoke.sh --self-test: FAILED -- ${missed} case(s) not graded as expected"
        return 1
    fi
    echo "release-smoke.sh --self-test: PASSED -- ${#verdicts[@]} cases (step 3 with conversion off finds the pin; release run 2's form refused with its own message)"
}

if [ "${STAGE}" = self-test ]; then
    self_test
    exit $?
fi

# The pull-request job's Debian 12 image, by digest, read from the one place
# it is written.
container_image() {
    local workflow="${ROOT}/.github/workflows/pull-request.yml" found
    found="$(sed -n 's/^[[:space:]]*image:[[:space:]]*\(docker\.io\/library\/debian@sha256:[0-9a-f]\{64\}\)[[:space:]]*$/\1/p' "${workflow}")"
    [ "$(printf '%s\n' "${found}" | grep -c .)" -eq 1 ] \
        || die "${workflow#"${ROOT}/"} must name the Debian 12 image by digest exactly once; found: ${found:-none}"
    printf '%s\n' "${found}"
}

if [ "${PLATFORM}" = linux ]; then
    case "${STAGE}" in
        host)
            if [ "${GITHUB_ACTIONS:-}" = true ] && [ ! -f /.dockerenv ]; then
                IMAGE="$(container_image)" || exit 1
                printf '== 0. into the pull-request job'"'"'s Debian 12 container: %s\n' "${IMAGE}"
                command -v docker > /dev/null 2>&1 || die "this runner has no docker; the Linux smoke runs in the Debian 12 container"
                docker version --format 'docker client {{.Client.Version}}, server {{.Server.Version}}' \
                    || die "docker cannot reach its daemon on this runner"
                [ -n "${RUNNER_TEMP:-}" ] && [ -d "${RUNNER_TEMP}" ] || die "RUNNER_TEMP is not a directory"
                status=0
                docker run --rm --init \
                    -v "${ROOT}:${ROOT}" -v "${RUNNER_TEMP}:${RUNNER_TEMP}" -w "${ROOT}" \
                    -e GITHUB_ACTIONS=true -e GITHUB_WORKSPACE="${ROOT}" -e RUNNER_TEMP="${RUNNER_TEMP}" \
                    "${IMAGE}" bash "${ROOT}/scripts/ci/release-smoke.sh" --container-root || status=$?
                [ "${status}" -eq 0 ] || die "the smoke test in the Debian 12 container failed (exit ${status}; above)"
                printf 'release-smoke.sh: PASSED -- in %s\n' "${IMAGE}"
                exit 0
            fi ;;
        container-root)
            [ -f /.dockerenv ] && [ "$(id -u)" -eq 0 ] \
                || die "--container-root is the first stage inside the Debian 12 container, as root"
            printf '== 0a. the image'"'"'s pinned packages (scripts/ci/container-packages.sh)\n'
            bash "${SCRIPT_DIR}/container-packages.sh" || die "scripts/ci/container-packages.sh failed (above)"
            printf '\n== 0b. the unprivileged user (scripts/ci/container-user.sh)\n'
            bash "${SCRIPT_DIR}/container-user.sh" || die "scripts/ci/container-user.sh failed (above)"
            printf '\n== 0c. %s as that user\n' "$(grep PRETTY_NAME /etc/os-release | cut -d'"' -f2)"
            exec runuser -u cometgui -- env -i HOME=/home/cometgui PATH=/usr/local/bin:/usr/bin:/bin \
                GITHUB_ACTIONS=true RUNNER_TEMP="${RUNNER_TEMP:-}" \
                bash "${ROOT}/scripts/ci/release-smoke.sh" --container-user ;;
        container-user)
            [ -f /.dockerenv ] && [ "$(id -u)" -ne 0 ] \
                || die "--container-user is the second stage inside the Debian 12 container, unprivileged"
            echo "in the Debian 12 container as $(id -un) (uid $(id -u)); java on PATH: $(command -v java || echo none)" ;;
    esac
fi

# Python 3: the project virtualenv's (the release job makes it first) if it
# runs -- in the container it does not, because its interpreter is the
# runner's -- else the host's python3.
PY=""
for candidate in "${ROOT}/.venv/bin/python" "$(command -v python3 || :)"; do
    if [ -n "${candidate}" ] && "${candidate}" -c 'import sys' > /dev/null 2>&1; then PY="${candidate}"; break; fi
done
[ -n "${PY}" ] || { printf 'release-smoke.sh: no Python 3 that runs (.venv/bin/python or python3)\n' >&2; exit 2; }

if [ "${STAGE}" = converter-only ]; then
    WORK="${ROOT}/_build/release-smoke"
    rm -rf -- "${WORK}"
    mkdir -p -- "${WORK}"
    pinned_converter
    exit $?
fi

if [ "${PLATFORM}" = windows ]; then
    OUT="${ROOT}/_build/release/windows"
    WORK="${ROOT}/_build/release-smoke"
    T0="$(date +%s)"
    printf '== 1. the release directory matches its checksums\n'
    bash "${SCRIPT_DIR}/release-checksums.sh" --verify || die "the release directory does not match its SHA256SUMS; nothing was installed"
    shopt -s nullglob
    installers=("${OUT}"/CometGUI-*.msi)
    shopt -u nullglob
    [ "${#installers[@]}" -eq 1 ] || die "expected one CometGUI-*.msi in ${OUT}, found ${#installers[@]}"
    MSI="${installers[0]}"
    grep -q "  $(basename -- "${MSI}")\$" "${OUT}/SHA256SUMS" || die "SHA256SUMS does not name $(basename -- "${MSI}")"
elif [ "${PLATFORM}" = macos ]; then
    OUT="${ROOT}/_build/release/macos"
    WORK="${ROOT}/_build/release-smoke"
    T0="$(date +%s)"
    printf '== 1. the release directory matches its checksums\n'
    bash "${SCRIPT_DIR}/release-checksums.sh" --verify || die "the release directory does not match its SHA256SUMS; nothing was installed"
    shopt -s nullglob
    images=("${OUT}"/CometGUI-*.dmg)
    shopt -u nullglob
    [ "${#images[@]}" -eq 1 ] || die "expected one CometGUI-*.dmg in ${OUT}, found ${#images[@]}"
    DMG="${images[0]}"
    grep -q "  $(basename -- "${DMG}")\$" "${OUT}/SHA256SUMS" || die "SHA256SUMS does not name $(basename -- "${DMG}")"
else
OUT="${ROOT}/_build/release/linux"
WORK="${ROOT}/_build/release-smoke"
T0="$(date +%s)"

printf '== 1. the release directory matches its checksums\n'
bash "${SCRIPT_DIR}/release-checksums.sh" --verify || die "the release directory does not match its SHA256SUMS; nothing was installed"
shopt -s nullglob
archives=("${OUT}"/CometGUI-*-linux-x86_64.tar.gz)
shopt -u nullglob
[ "${#archives[@]}" -eq 1 ] || die "expected one CometGUI-*-linux-x86_64.tar.gz in ${OUT}, found ${#archives[@]}"
ARCHIVE="${archives[0]}"
grep -q "  $(basename -- "${ARCHIVE}")\$" "${OUT}/SHA256SUMS" || die "SHA256SUMS does not name $(basename -- "${ARCHIVE}")"

printf '\n== 2. the display: the project-local X11 closure and font stack\n'
if [ -d "${X11_DIR}" ]; then echo "present: ${X11_DIR#"${ROOT}/"}"; else bash "${SCRIPT_DIR}/x11stack.sh" || die "scripts/ci/x11stack.sh failed"; fi
if [ -d "${FONT_DIR}" ]; then echo "present: ${FONT_DIR#"${ROOT}/"}"; else bash "${SCRIPT_DIR}/fontstack.sh" || die "scripts/ci/fontstack.sh failed"; fi
fi

printf '\n== 3. the pinned Limelight converter\n'
rm -rf -- "${WORK}"
mkdir -p -- "${WORK}"
CONVERTER="$(pinned_converter)" || die "the converter JAR could not be had at its pinned SHA-256 (above)"

if [ "${PLATFORM}" != linux ]; then
    # jcmd from the project-local JDK (the release job's first step put it in
    # tools/), to read the packaged launcher's JVM's properties from outside.
    # shellcheck disable=SC1091
    . "${ROOT}/tools/env.sh"
    JCMD="${JAVA_HOME}/bin/jcmd"
    [ "${PLATFORM}" = windows ] && JCMD="${JCMD}.exe"
    [ -f "${JCMD}" ] || die "no jcmd at ${JCMD} (scripts/feasibility/install-toolchain.sh installs the JDK)"
fi

if [ "${PLATFORM}" = macos ]; then
    printf '\n== 4. scripts/package/smoke-installed-macos.py on %s\n' "$(basename -- "${DMG}")"
    # Outside the checkout, in the runner's own temporary directory.
    SMOKE_WORK="${RUNNER_TEMP:-${TMPDIR:-/tmp}}/cometgui-release-smoke-$$"
    status=0
    "${PY}" "${ROOT}/scripts/package/smoke-installed-macos.py" --dmg "${DMG}" \
        --converter-jar "${CONVERTER}" --jcmd "${JCMD}" --work "${SMOKE_WORK}" || status=$?
    rm -rf -- "${SMOKE_WORK}" "${WORK}"
    [ "${status}" -eq 0 ] || die "the macOS smoke test failed on $(basename -- "${DMG}") (exit ${status}; above)"
    printf 'release-smoke.sh: PASSED -- the clean-home smoke test (M0-M12, L5-L11) on %s, the release artefact, in %s s\n' \
        "${DMG#"${ROOT}/"}" "$(( $(date +%s) - T0 ))"
    exit 0
fi

if [ "${PLATFORM}" = windows ]; then
    printf '\n== 4. scripts/package/smoke-installed-windows.py on %s\n' "$(basename -- "${MSI}")"
    # Outside the checkout, on the runner's own temporary drive.
    SMOKE_WORK="$(shell_path "${RUNNER_TEMP:-${TMPDIR:-/tmp}}")/cometgui-release-smoke-$$"
    status=0
    native "${PY}" "$(native_path "${ROOT}/scripts/package/smoke-installed-windows.py")" --msi "$(native_path "${MSI}")" \
        --converter-jar "$(native_path "${CONVERTER}")" --jcmd "$(native_path "${JCMD}")" \
        --work "$(native_path "${SMOKE_WORK}")" || status=$?
    rm -rf -- "${SMOKE_WORK}" "${WORK}"
    [ "${status}" -eq 0 ] || die "the Windows smoke test failed on $(basename -- "${MSI}") (exit ${status}; above)"
    printf 'release-smoke.sh: PASSED -- the clean-home smoke test (W0-W11, W6a) on %s, the release artefact, in %s s\n' \
        "${MSI#"${ROOT}/"}" "$(( $(date +%s) - T0 ))"
    exit 0
fi

printf '\n== 4. install %s, as a user does\n' "$(basename -- "${ARCHIVE}")"
INSTALL_PARENT="$(mktemp -d "${TMPDIR:-/tmp}/cometgui-release-smoke.XXXXXX")"
INSTALL="${INSTALL_PARENT}/install"
# shellcheck disable=SC2064
trap "bash '${ROOT}/scripts/package/install-archive.sh' --uninstall '${INSTALL}' > /dev/null 2>&1 || true; rm -rf -- '${INSTALL_PARENT}'" EXIT
bash "${ROOT}/scripts/package/install-archive.sh" "${ARCHIVE}" "${INSTALL}" || die "scripts/package/install-archive.sh could not install ${ARCHIVE}"

printf '\n== 5. scripts/package/smoke-installed.sh on that installation\n'
status=0
bash "${ROOT}/scripts/package/smoke-installed.sh" "${INSTALL}" --converter-jar "${CONVERTER}" || status=$?

printf '\n== 6. remove the installation\n'
bash "${ROOT}/scripts/package/install-archive.sh" --uninstall "${INSTALL}" || die "the installation at ${INSTALL} could not be removed"
rm -rf -- "${INSTALL_PARENT}" "${WORK}"
trap - EXIT

if [ "${status}" -ne 0 ]; then
    die "the smoke test failed on $(basename -- "${ARCHIVE}") (exit ${status}; above)"
fi
printf 'release-smoke.sh: PASSED -- the clean-home smoke test (S1-S15) on %s, the release artefact, in %s s\n' \
    "${ARCHIVE#"${ROOT}/"}" "$(( $(date +%s) - T0 ))"
