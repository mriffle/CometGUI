#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# make-phase00-outputs.sh -- make Phase 00's outputs, and the other local
# inputs the Maven suites read, from pinned inputs only (PHASE-16 unit 7c
# round 2; unit 7d added everything after scratch/phase10/large below).  For
# a runner, which has no scratch/, and for a developer's clone at any path.
# Everything it fetches is held to a SHA-256 before use and a mismatch is
# refused; it fetches nothing that is not pinned.
#
# What it makes, each ONLY IF ABSENT -- it never overwrites, so a directory a
# developer already has, and a working tree a gate harness has linked in, are
# left exactly as they are (delete one to have it made again).  A file that is
# present is checked against its pin where it has one, and a mismatch refused.
#
#   scratch/fixture-ci/          the two K562 spectra and the FASTA copy, by
#                                scripts/fixtures/fetch-fixture.sh (present:
#                                "fetch-fixture.sh verify", offline)
#   scratch/upstream/comet.linux.exe
#                                Comet 2026.02.2, URL and SHA-256 from
#                                manifests/tools.json
#   scratch/percolator/3.07.1-linux-x86_64/
#   scratch/windows/linuxcontrol/noxml/
#                                Percolator 3.07.1 and its noxml build, the
#                                upstream .deb packages
#   scratch/percolator/3.09/     Percolator 3.09.0: the committed launcher
#                                scripts/fixtures/run-percolator-3.09.sh (its
#                                bytes pinned), the upstream .rpm extracted to
#                                linux-x86_64-from-rpm/ and CentOS 8.5's Boost
#                                1.66 filesystem and system rpms to deps/
#   scratch/phase05/artefacts/   the artefact mirror: every artefact and
#                                companion manifests/tools.json records, named
#                                <releaseTag>__<file name in the URL>, each by
#                                the manifest's SHA-256
#   scratch/phase05/extract/     perc-3.07.1/ and perc-3.06.5/: the portable
#                                zips' member, by the manifest's memberSha256;
#                                deb-3.09/: Percolator 3.09's upstream .deb,
#                                extracted by scripts/feasibility/extract_deb.py
#                                and its usr/bin/percolator held to a pin
#   scratch/phase05/stublib/libboost_filesystem.so.1.83.0
#                                the stub library RealBinaryProbeTest puts on
#                                LD_LIBRARY_PATH, built from the committed
#                                scripts/fixtures/libboost-filesystem-stub.c by
#                                the command that made this host's copy
#                                (gcc -shared -fPIC, Debian 12's gcc 12.2.0);
#                                source and library held to their pins
#   scratch/phase06/artefacts/   Comet 2024.01.0, the schema-migration binary
#   scratch/limelight-upload-spike/artefacts/
#                                limelightSubmitImport.jar v8.3.1, the real
#                                Limelight importer FakeLimelightServerTest runs
#   scratch/phase10/large/       the large synthetic results fixture, written
#                                by scripts/fixtures/large-results-fixture.py
#                                (generated, nothing fetched)
#   scratch/scientific-path/     Phase 00's outputs, by
#                                scripts/feasibility/run_scientific_path.sh
#                                --skip-fetch
#
# Where each pin is recorded, and the script refuses to run if one is no
# longer written there, so the two cannot drift apart: the Percolator and
# Boost packages and the 3.09 .deb's extracted binary in
# docs/feasibility/percolator-artefacts.rst (the noxml package's, in
# manifests/tools.json); Comet 2024.01.0 in
# docs/developer/comet_parameter_schema.rst; the importer jar in
# docs/developer/limelight_upload_spike.rst; the stub library and its source
# in docs/developer/test_fixtures.rst; every mirror file in
# manifests/tools.json itself.  The tools go to the paths the scripts and the
# tests look for by default, because Percolator writes its own path into the
# XML files the tests pin (docs/developer/test_fixtures.rst, "The fourteen
# normalized pins").
#
# Order: every pin is resolved, every file already present is checked and
# every download is fetched and checked (into the cache) BEFORE anything is
# written under scratch/, so a refused pin leaves scratch/ as it was.
#
# Usage:
#   bash scripts/fixtures/make-phase00-outputs.sh [--cache DIR]
#   DIR (default _build/phase00-downloads) keeps the downloaded packages; a
#   cached file is used only if its SHA-256 is the pinned one.
#
# Exit status: 0 everything is present and every check held; 1 a download or
# a checksum was refused, or a step failed (the message says which); 2 misuse
# or a missing prerequisite.
set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
CACHE="${ROOT}/_build/phase00-downloads"
while [ $# -gt 0 ]; do
    case "$1" in
        --cache) [ $# -ge 2 ] || { echo "usage: $0 [--cache DIR]" >&2; exit 2; }; CACHE="$2"; shift 2 ;;
        -h|--help) sed -n '7,85p' -- "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; exit 0 ;;
        *) echo "usage: $0 [--cache DIR]" >&2; exit 2 ;;
    esac
done
cd -- "${ROOT}"
[ -f tools/env.sh ] || { echo "PREREQUISITE MISSING: tools/env.sh (bash scripts/ci/toolchain.sh)" >&2; exit 2; }
# shellcheck source=/dev/null
. tools/env.sh
PY="${ROOT}/.venv/bin/python"
[ -x "${PY}" ] || PY="$(command -v python3 || true)"
[ -n "${PY}" ] || { echo "PREREQUISITE MISSING: no Python 3" >&2; exit 2; }
for tool in curl ar tar sha256sum; do
    command -v "${tool}" >/dev/null || { echo "PREREQUISITE MISSING: ${tool}" >&2; exit 2; }
done
mkdir -p -- "${CACHE}"
CACHE="$(cd -- "${CACHE}" && pwd)"
S="${ROOT}/scratch"
ARTEFACTS_RST="${ROOT}/docs/feasibility/percolator-artefacts.rst"
STAGE="$(mktemp -d "${CACHE}/stage.XXXXXX")"
trap 'rm -rf -- "${STAGE}"' EXIT

say()     { printf '%s\n' "$*"; }
refuse()  { printf 'REFUSED: %s\n' "$*" >&2; exit 1; }
elapsed() { local t0="$1"; say "   ($(( $(date +%s) - t0 )) s)"; }
sha_of()  { sha256sum -- "$1" | cut -d' ' -f1; }
rel()     { printf '%s\n' "${1#"${ROOT}/"}"; }

# fetch URL SHA256 -> prints the path of a cached copy holding exactly those bytes.
# The cache name carries the digest: three pinned files are all "comet.linux.exe".
fetch() {
    local url="$1" sha="$2" file
    file="${CACHE}/${sha:0:16}__$(basename -- "${url}")"
    if [ -f "${file}" ] && [ "$(sha_of "${file}")" = "${sha}" ]; then
        printf '%s\n' "${file}"; return 0
    fi
    rm -f -- "${file}" "${file}.part"
    curl -fsSL -o "${file}.part" -- "${url}" || { rm -f -- "${file}.part"; refuse "download failed: ${url}"; }
    local got; got="$(sha_of "${file}.part")"
    [ "${got}" = "${sha}" ] || { rm -f -- "${file}.part"; refuse "${url} has SHA-256 ${got}, pinned ${sha}"; }
    mv -- "${file}.part" "${file}"
    printf '%s\n' "${file}"
}

# recorded SHA256 [FILE...] -> refuses unless one of FILE records it (default:
# docs/feasibility/percolator-artefacts.rst or manifests/tools.json)
recorded() {
    local sha="$1"; shift
    [ $# -gt 0 ] || set -- "${ARTEFACTS_RST}" "${ROOT}/manifests/tools.json"
    grep -q -- "${sha}" "$@" \
        || refuse "SHA-256 ${sha} is recorded in none of: $(for f in "$@"; do rel "${f}"; done | tr '\n' ' ')"
    printf '%s\n' "${sha}"
}

# present FILE SHA256 -> 0 if FILE exists and holds the pinned bytes, 1 if it is
# absent; refuses if it exists with other bytes (it is never overwritten)
present() {
    [ -e "$1" ] || return 1
    local got; got="$(sha_of "$1")"
    [ "${got}" = "$2" ] || refuse "$(rel "$1") is present with SHA-256 ${got}, not the pinned $2; it is not overwritten"
    return 0
}

# manifest TOOL TAG NAME -> "URL SHA256" of the linux artefact in manifests/tools.json
manifest() {
    "${PY}" -I - "${ROOT}/manifests/tools.json" "$1" "$2" "$3" <<'PY'
import json, sys
path, tool, tag, name = sys.argv[1:]
rows = {(a["url"], a["sha256"]) for a in json.load(open(path, encoding="utf-8"))["artefacts"]
        if a["tool"] == tool and a["releaseTag"] == tag and a["os"] == "linux"
        and a["url"].rsplit("/", 1)[-1] == name}
if len(rows) != 1:
    sys.exit(f"manifests/tools.json has {len(rows)} linux entries for {tool} {tag} {name}")
print(*rows.pop())
PY
}

# mirror_rows -> "NAME URL SHA256" for every artefact and companion the manifest
# records, NAME = <releaseTag>__<file name in the URL>, one line per distinct NAME
mirror_rows() {
    "${PY}" -I - "${ROOT}/manifests/tools.json" <<'PY'
import json, sys
rows = {}
for a in json.load(open(sys.argv[1], encoding="utf-8"))["artefacts"]:
    for entry in [a] + list(a.get("companions") or []):
        if "url" not in entry:
            continue
        name = a["releaseTag"] + "__" + entry["url"].rsplit("/", 1)[-1]
        row = (entry["url"], entry["sha256"])
        if rows.setdefault(name, row) != row:
            sys.exit(f"manifests/tools.json gives {name} two different URLs or digests")
for name in sorted(rows):
    print(name, *rows[name])
PY
}

# member_rows -> "VERSION NAME MEMBER MEMBER_SHA256" for the linux Percolator zips
member_rows() {
    "${PY}" -I - "${ROOT}/manifests/tools.json" <<'PY'
import json, sys
for a in json.load(open(sys.argv[1], encoding="utf-8"))["artefacts"]:
    if a["tool"] == "percolator" and a["os"] == "linux" and a["kind"] == "ZIP":
        print(a["version"], a["releaseTag"] + "__" + a["url"].rsplit("/", 1)[-1],
              a["member"], a["memberSha256"])
PY
}

# unzip_member ZIP MEMBER DEST -> the one member written to DEST, mode 0755
unzip_member() {
    "${PY}" -I - "$1" "$2" "$3" <<'PY'
import shutil, sys, zipfile
archive, member, dest = sys.argv[1:]
with zipfile.ZipFile(archive) as z, z.open(member) as src, open(dest, "xb") as out:
    shutil.copyfileobj(src, out)
PY
    chmod 0755 -- "$3"
}

# undeb DEB DEST -> the package's data, extracted under DEST
undeb() {
    local work; work="$(mktemp -d "${CACHE}/deb.XXXXXX")"
    ( cd -- "${work}" && ar x -- "$1" )
    rm -rf -- "$2.part"
    mkdir -p -- "$2.part"
    tar -xf "${work}"/data.tar.* -C "$2.part"
    rm -rf -- "${work}"
    mv -- "$2.part" "$2"
}

# place SOURCE DEST -> SOURCE moved (a directory) or copied (a file) to DEST,
# through DEST.part, so DEST never exists half-written
place() {
    mkdir -p -- "$(dirname -- "$2")"
    rm -rf -- "$2.part"
    if [ -d "$1" ]; then mv -- "$1" "$2.part"; else cp -p -- "$1" "$2.part"; fi
    mv -- "$2.part" "$2"
}

GH=https://github.com/percolator/percolator/releases/download
VAULT=https://vault.centos.org/8.5.2111/AppStream/x86_64/os/Packages
IMPORTER_URL=https://github.com/yeastrc/limelight-core/releases/download/v8.3.1/limelightSubmitImport.jar
MIGRATION_URL=https://github.com/UWPR/Comet/releases/download/v2024.01.0/comet.linux.exe

# --- 1. every pin, resolved before anything is fetched or written ----------
# Assignments, so that a refusal inside a substitution stops the script.
SHA_P371="$(recorded 68cd3a4b60845d1399cc84e2e1acaef7044d89c46161009939bcb97af90d48c7)"
SHA_NOXML="$(recorded ea630bbcf8db380169e2d691ea5c3f15ee1b5d81a3f54281fde2f3aa23612f9e)"
SHA_P309="$(recorded 45f083884853e5199e651e3a63c3d4d6b0c1629049342e46fd792a1fa5df4ba0)"
SHA_BFS="$(recorded 42d08264afce5902a7feb069b4c996dce4326085db882e43e58f6ad02e1928d0)"
SHA_BSY="$(recorded 1c3a384d37f1e1fc52ba78fb904ebba34a919e7057dc3eaba821814676feba52)"
SHA_D309="$(recorded 3488743548d607d468f5b1bdbc06e7d99d03af4f0bf00264a0a086e32d662cf1)"
SHA_D309_BIN="$(recorded 1f067b5d438a3a88be8a88f636844baea824e239fd2c5c053462ae56fd0e7c15)"
SHA_MIGRATION="$(recorded 2834f928594ae57a1fdc0f4a5591bfc0e2b5c91e3e9c33a5ab2e9f508a942379 \
    "${ROOT}/docs/developer/comet_parameter_schema.rst")"
SHA_IMPORTER="$(recorded 281d882ab6a2b0e12a0138dc19bfbae680069d569f7e070cf37e7dee7b03217b \
    "${ROOT}/docs/developer/limelight_upload_spike.rst")"
# The launcher's own digest, pinned by the tests that run it (RealPercolators,
# RealPercolator, PercolatorRealBinaryTest, the results module's PROVENANCE.txt).
SHA_WRAPPER=fe1b018a3afb0f97d6ff79e18264e282924f274d1ae7c71ff64d3825538f3e90
WRAPPER="${ROOT}/scripts/fixtures/run-percolator-3.09.sh"
[ "$(sha_of "${WRAPPER}")" = "${SHA_WRAPPER}" ] \
    || refuse "$(rel "${WRAPPER}") has SHA-256 $(sha_of "${WRAPPER}"), pinned ${SHA_WRAPPER}"
# The stub libboost_filesystem: its committed source (bytes unchanged from the
# scratch/phase05/stublib/stub.c it was built from) and the library this host
# built from it, which the same command rebuilds byte for byte.
STUB_SOURCE="${ROOT}/scripts/fixtures/libboost-filesystem-stub.c"
SHA_STUB_SOURCE="$(recorded d8ee0333b944c65bf7fecc5d651e2198c9ca339ce449c4bd61dcc3e737edc399 \
    "${ROOT}/docs/developer/test_fixtures.rst")"
SHA_STUB="$(recorded a5ca5f96e362d172fb60e48a4a764318950272e1b5e25bd244646d580633c858 \
    "${ROOT}/docs/developer/test_fixtures.rst")"
[ "$(sha_of "${STUB_SOURCE}")" = "${SHA_STUB_SOURCE}" ] \
    || refuse "$(rel "${STUB_SOURCE}") has SHA-256 $(sha_of "${STUB_SOURCE}"), pinned ${SHA_STUB_SOURCE}"
COMET_ROW="$(manifest comet v2026.02.2 comet.linux.exe)"
MIRROR_ROWS="$(mirror_rows)"
MEMBER_ROWS="$(member_rows)"
[ -n "${MIRROR_ROWS}" ] && [ -n "${MEMBER_ROWS}" ] || refuse "manifests/tools.json gave no mirror rows"

say "== make-phase00-outputs: in ${ROOT}"

# --- 2. what is present is checked; what is absent is fetched and checked ---
# Nothing below writes under scratch/: downloads go to the cache, extractions
# to ${STAGE}, and section 3 places them.
t0=$(date +%s)
read -r comet_url comet_sha <<< "${COMET_ROW}"
comet="${S}/upstream/comet.linux.exe"
present "${comet}" "${comet_sha}" || comet_got="$(fetch "${comet_url}" "${comet_sha}")"
p371="${S}/percolator/3.07.1-linux-x86_64"
[ -e "${p371}" ] || p371_got="$(fetch "${GH}/rel-3-07-01/percolator-v3-07-linux-amd64.deb" "${SHA_P371}")"
noxml="${S}/windows/linuxcontrol/noxml"
[ -e "${noxml}" ] || noxml_got="$(fetch "${GH}/rel-3-07-01/percolator-noxml-v3-07-linux-amd64.deb" "${SHA_NOXML}")"

p309="${S}/percolator/3.09"
if [ -e "${p309}" ]; then
    present "${p309}/run-percolator-3.09.sh" "${SHA_WRAPPER}" \
        || refuse "$(rel "${p309}") is present without run-percolator-3.09.sh; it is not overwritten"
else
    extract_rpm="${ROOT}/scripts/feasibility/extract_rpm.py"
    rpm309="$(fetch "${GH}/rel-3-09/percolator-v3-09-linux-x86_64.rpm" "${SHA_P309}")"
    rpmbfs="$(fetch "${VAULT}/boost-filesystem-1.66.0-10.el8.x86_64.rpm" "${SHA_BFS}")"
    rpmbsy="$(fetch "${VAULT}/boost-system-1.66.0-10.el8.x86_64.rpm" "${SHA_BSY}")"
    mkdir -p -- "${STAGE}/p309"
    "${PY}" -I "${extract_rpm}" --dest "${STAGE}/p309/linux-x86_64-from-rpm" "${rpm309}" >/dev/null
    "${PY}" -I "${extract_rpm}" --dest "${STAGE}/p309/deps" "${rpmbfs}" >/dev/null
    "${PY}" -I "${extract_rpm}" --dest "${STAGE}/p309/deps" "${rpmbsy}" >/dev/null
    cp -p -- "${WRAPPER}" "${STAGE}/p309/run-percolator-3.09.sh"
    present "${STAGE}/p309/run-percolator-3.09.sh" "${SHA_WRAPPER}"
fi

declare -a mirror_todo=()
while read -r name url sha; do
    dest="${S}/phase05/artefacts/${name}"
    if ! present "${dest}" "${sha}"; then
        got="$(fetch "${url}" "${sha}")"
        mirror_todo+=("${dest} ${got}")
    fi
done <<< "${MIRROR_ROWS}"

declare -a member_todo=()
while read -r version name member sha; do
    dest="${S}/phase05/extract/perc-${version}/percolator"
    if present "${dest}" "${sha}"; then say "-- extract: perc-${version} present, SHA-256 checked"; continue; fi
    zip="${S}/phase05/artefacts/${name}"
    if [ ! -e "${zip}" ]; then
        read -r _ zurl zsha <<< "$(awk -v n="${name}" '$1 == n' <<< "${MIRROR_ROWS}")"
        zip="$(fetch "${zurl}" "${zsha}")"
    fi
    out="${STAGE}/perc-${version}"
    unzip_member "${zip}" "${member}" "${out}"
    got="$(sha_of "${out}")"
    [ "${got}" = "${sha}" ] || refuse "the member ${member} of ${name} has SHA-256 ${got}, the manifest's memberSha256 is ${sha}"
    member_todo+=("${dest} ${out}")
done <<< "${MEMBER_ROWS}"

d309="${S}/phase05/extract/deb-3.09"
if [ -e "${d309}" ]; then
    present "${d309}/usr/bin/percolator" "${SHA_D309_BIN}" \
        || refuse "$(rel "${d309}") is present without usr/bin/percolator; it is not overwritten"
else
    deb309="$(fetch "${GH}/rel-3-09/percolator-v3-09-linux-amd64.deb" "${SHA_D309}")"
    # The same command that made this host's copy (identical tree, diff -r).
    "${PY}" -I "${ROOT}/scripts/feasibility/extract_deb.py" --dest "${STAGE}/deb-3.09" "${deb309}" >/dev/null
    got="$(sha_of "${STAGE}/deb-3.09/usr/bin/percolator")"
    [ "${got}" = "${SHA_D309_BIN}" ] \
        || refuse "usr/bin/percolator extracted from percolator-v3-09-linux-amd64.deb has SHA-256 ${got}, pinned ${SHA_D309_BIN}"
fi

stublib="${S}/phase05/stublib"
stub="${stublib}/libboost_filesystem.so.1.83.0"
if ! present "${stub}" "${SHA_STUB}"; then
    command -v gcc >/dev/null || { echo "PREREQUISITE MISSING: gcc, to build the stub library" >&2; exit 2; }
    # The command that made this host's copy, in a directory holding stub.c, as
    # this host's scratch/phase05/stublib does: the compiler records the source
    # file's name in the library, so it is compiled under that name.
    mkdir -p -- "${STAGE}/stublib"
    cp -- "${STUB_SOURCE}" "${STAGE}/stublib/stub.c"
    ( cd -- "${STAGE}/stublib" && gcc -shared -fPIC -o libboost_filesystem.so.1.83.0 stub.c ) \
        || refuse "gcc could not build the stub library from $(rel "${STUB_SOURCE}")"
    got="$(sha_of "${STAGE}/stublib/libboost_filesystem.so.1.83.0")"
    [ "${got}" = "${SHA_STUB}" ] \
        || refuse "the stub libboost_filesystem.so.1.83.0 built from $(rel "${STUB_SOURCE}") by $(gcc --version | head -n 1) has SHA-256 ${got}, pinned ${SHA_STUB}"
fi

migration="${S}/phase06/artefacts/v2024.01.0__comet.linux.exe"
present "${migration}" "${SHA_MIGRATION}" || migration_got="$(fetch "${MIGRATION_URL}" "${SHA_MIGRATION}")"
importer="${S}/limelight-upload-spike/artefacts/v8.3.1__limelightSubmitImport.jar"
present "${importer}" "${SHA_IMPORTER}" || importer_got="$(fetch "${IMPORTER_URL}" "${SHA_IMPORTER}")"
say "-- every pin resolved, every present file checked, every download checked"
elapsed "${t0}"

# --- 3. placed: only what was absent ---------------------------------------
t0=$(date +%s)
if [ -d "${S}/fixture-ci" ]; then
    say "-- scratch/fixture-ci present: verified, not fetched"
    bash scripts/fixtures/fetch-fixture.sh verify
else
    say "-- scratch/fixture-ci: fetched by checksum"
    bash scripts/fixtures/fetch-fixture.sh
fi
elapsed "${t0}"

t0=$(date +%s)
if [ -n "${comet_got:-}" ]; then
    mkdir -p -- "${S}/upstream"
    install -m 0755 -- "${comet_got}" "${comet}.part"
    mv -- "${comet}.part" "${comet}"
    say "-- Comet 2026.02.2 installed"
else
    say "-- Comet 2026.02.2 present, SHA-256 checked"
fi
if [ -n "${p371_got:-}" ]; then
    mkdir -p -- "$(dirname -- "${p371}")"
    undeb "${p371_got}" "${p371}"
    say "-- Percolator 3.07.1 extracted"
else
    say "-- Percolator 3.07.1 present"
fi
if [ -n "${noxml_got:-}" ]; then
    mkdir -p -- "$(dirname -- "${noxml}")"
    undeb "${noxml_got}" "${noxml}"
    say "-- Percolator 3.07.1 noxml extracted"
else
    say "-- Percolator 3.07.1 noxml present"
fi
if [ -d "${STAGE}/p309" ]; then
    place "${STAGE}/p309" "${p309}"
    say "-- Percolator 3.09.0 extracted to scratch/percolator/3.09 with the committed launcher"
else
    say "-- Percolator 3.09.0 present, launcher SHA-256 checked"
fi
elapsed "${t0}"

t0=$(date +%s)
placed=0
for entry in "${mirror_todo[@]}"; do
    read -r dest got <<< "${entry}"
    place "${got}" "${dest}"
    placed=$((placed + 1))
done
say "-- mirror: $(wc -l <<< "${MIRROR_ROWS}") manifest files, ${placed} fetched, the rest present and checked"
for entry in "${member_todo[@]}"; do
    read -r dest got <<< "${entry}"
    place "${got}" "${dest}"
    say "-- extract: $(rel "${dest}") taken out of its zip"
done
if [ -d "${STAGE}/deb-3.09" ]; then
    place "${STAGE}/deb-3.09" "${d309}"
    say "-- extract: scratch/phase05/extract/deb-3.09 extracted"
else
    say "-- extract: deb-3.09 present, its percolator's SHA-256 checked"
fi
if [ -d "${STAGE}/stublib" ]; then
    if [ -e "${stublib}" ]; then place "${STAGE}/stublib/libboost_filesystem.so.1.83.0" "${stub}"
    else place "${STAGE}/stublib" "${stublib}"; fi
    say "-- stub libboost_filesystem.so.1.83.0 built from $(rel "${STUB_SOURCE}"), SHA-256 checked"
else
    say "-- stub libboost_filesystem.so.1.83.0 present, SHA-256 checked"
fi
if [ -n "${migration_got:-}" ]; then place "${migration_got}" "${migration}"; say "-- Comet 2024.01.0 fetched"
else say "-- Comet 2024.01.0 present, SHA-256 checked"; fi
if [ -n "${importer_got:-}" ]; then place "${importer_got}" "${importer}"; say "-- limelightSubmitImport.jar v8.3.1 fetched"
else say "-- limelightSubmitImport.jar v8.3.1 present, SHA-256 checked"; fi
if [ -e "${S}/phase10/large" ]; then
    say "-- scratch/phase10/large present"
else
    "${PY}" -I scripts/fixtures/large-results-fixture.py >/dev/null
    say "-- scratch/phase10/large written"
fi
elapsed "${t0}"

t0=$(date +%s)
if [ -e "${S}/scientific-path" ]; then
    say "-- scratch/scientific-path present: not remade (the tests' pins judge it; delete it to remake)"
else
    say "-- scratch/scientific-path: run_scientific_path.sh --skip-fetch"
    log="${CACHE}/run_scientific_path.log"
    if ! bash scripts/feasibility/run_scientific_path.sh --skip-fetch > "${log}" 2>&1; then
        tail -n 20 -- "${log}" >&2
        refuse "run_scientific_path.sh failed; its log is ${log}"
    fi
    tail -n 1 -- "${log}"
fi
elapsed "${t0}"
say "== make-phase00-outputs: done"
