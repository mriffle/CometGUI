#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 The CometGUI authors.
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# make-phase00-outputs.sh -- make Phase 00's outputs, and the few other local
# inputs the tests that read them need, from pinned inputs only (PHASE-16
# unit 7c round 2).  For a runner, which has no scratch/, and for a developer's
# clone at any path.  Everything it fetches is held to a SHA-256 before use and
# a mismatch is refused; it fetches nothing that is not pinned.
#
# What it makes, each ONLY IF ABSENT -- it never overwrites, so a directory a
# developer already has, and a working tree a gate harness has linked in, are
# left exactly as they are (delete one to have it made again):
#
#   scratch/fixture-ci/          the two K562 spectra and the FASTA copy, by
#                                scripts/fixtures/fetch-fixture.sh (present:
#                                "fetch-fixture.sh verify", offline)
#   scratch/upstream/comet.linux.exe
#                                Comet 2026.02.2, URL and SHA-256 from
#                                manifests/tools.json (present: its SHA-256 is
#                                checked, and a mismatch refused)
#   scratch/percolator/3.07.1-linux-x86_64/
#   scratch/windows/linuxcontrol/noxml/
#                                Percolator 3.07.1 and its noxml build, the
#                                upstream .deb packages
#   scratch/phase00-tools/percolator-3.09/
#                                Percolator 3.09.0's upstream .rpm with CentOS
#                                8.5's Boost 1.66 filesystem and system rpms,
#                                and a launcher; used through PERC_309 only
#                                when the hand-made launcher
#                                scratch/percolator/3.09/run-percolator-3.09.sh
#                                is absent, which this script never creates
#   scratch/phase05/artefacts/   the two mirror files the tests of Phase 00's
#                                outputs read -- converter v2.8.1's JAR and
#                                PDV 2.7.0's zip -- URL and SHA-256 from
#                                manifests/tools.json
#   scratch/phase10/large/       the large synthetic results fixture, written
#                                by scripts/fixtures/large-results-fixture.py
#                                (generated, nothing fetched)
#   scratch/scientific-path/     Phase 00's outputs, by
#                                scripts/feasibility/run_scientific_path.sh
#                                --skip-fetch
#
# The Percolator and Boost package digests are those recorded in
# docs/feasibility/percolator-artefacts.rst (the noxml package's, in
# manifests/tools.json); the script refuses to run if one is no longer written
# there, so the two cannot drift apart.  The tools go to
# the paths the script and the tests look for by default, because Percolator
# writes its own path into the XML files the tests pin
# (docs/developer/test_fixtures.rst, "The fourteen normalized pins").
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
        -h|--help) sed -n '7,58p' -- "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; exit 0 ;;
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

say()     { printf '%s\n' "$*"; }
refuse()  { printf 'REFUSED: %s\n' "$*" >&2; exit 1; }
elapsed() { local t0="$1"; say "   ($(( $(date +%s) - t0 )) s)"; }
sha_of()  { sha256sum -- "$1" | cut -d' ' -f1; }

# fetch URL SHA256 -> prints the path of a cached copy holding exactly those bytes
fetch() {
    local url="$1" sha="$2" file
    file="${CACHE}/$(basename -- "${url}")"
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

# recorded SHA256 -> refuses unless docs/feasibility/percolator-artefacts.rst
# or manifests/tools.json records it
recorded() {
    grep -q -- "$1" "${ARTEFACTS_RST}" "${ROOT}/manifests/tools.json" \
        || refuse "SHA-256 $1 is recorded neither in docs/feasibility/percolator-artefacts.rst nor in manifests/tools.json"
    printf '%s\n' "$1"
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

GH=https://github.com/percolator/percolator/releases/download
VAULT=https://vault.centos.org/8.5.2111/AppStream/x86_64/os/Packages

# Assignments, so that a refusal inside a substitution stops the script.
SHA_P371="$(recorded 68cd3a4b60845d1399cc84e2e1acaef7044d89c46161009939bcb97af90d48c7)"
SHA_NOXML="$(recorded ea630bbcf8db380169e2d691ea5c3f15ee1b5d81a3f54281fde2f3aa23612f9e)"
SHA_P309="$(recorded 45f083884853e5199e651e3a63c3d4d6b0c1629049342e46fd792a1fa5df4ba0)"
SHA_BFS="$(recorded 42d08264afce5902a7feb069b4c996dce4326085db882e43e58f6ad02e1928d0)"
SHA_BSY="$(recorded 1c3a384d37f1e1fc52ba78fb904ebba34a919e7057dc3eaba821814676feba52)"
COMET_ROW="$(manifest comet v2026.02.2 comet.linux.exe)"
CONVERTER_ROW="$(manifest limelight-converter v2.8.1 cometPercolator2LimelightXML.jar)"
PDV_ROW="$(manifest pdv v2.7.0 PDV-2.7.0.zip)"

say "== make-phase00-outputs: in ${ROOT}"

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
read -r comet_url comet_sha <<< "${COMET_ROW}"
comet="${S}/upstream/comet.linux.exe"
if [ -e "${comet}" ]; then
    [ "$(sha_of "${comet}")" = "${comet_sha}" ] \
        || refuse "${comet} is present with SHA-256 $(sha_of "${comet}"), not the pinned ${comet_sha}; it is not overwritten"
    say "-- Comet 2026.02.2 present, SHA-256 checked"
else
    mkdir -p -- "${S}/upstream"
    got="$(fetch "${comet_url}" "${comet_sha}")"
    install -m 0755 -- "${got}" "${comet}"
    say "-- Comet 2026.02.2 installed"
fi
p371="${S}/percolator/3.07.1-linux-x86_64"
if [ -e "${p371}" ]; then
    say "-- Percolator 3.07.1 present"
else
    mkdir -p -- "$(dirname -- "${p371}")"
    got="$(fetch "${GH}/rel-3-07-01/percolator-v3-07-linux-amd64.deb" "${SHA_P371}")"
    undeb "${got}" "${p371}"
    say "-- Percolator 3.07.1 extracted"
fi
noxml="${S}/windows/linuxcontrol/noxml"
if [ -e "${noxml}" ]; then
    say "-- Percolator 3.07.1 noxml present"
else
    mkdir -p -- "$(dirname -- "${noxml}")"
    got="$(fetch "${GH}/rel-3-07-01/percolator-noxml-v3-07-linux-amd64.deb" "${SHA_NOXML}")"
    undeb "${got}" "${noxml}"
    say "-- Percolator 3.07.1 noxml extracted"
fi
if [ -e "${S}/percolator/3.09/run-percolator-3.09.sh" ]; then
    say "-- Percolator 3.09.0: the hand-made launcher is present and is used"
else
    p309="${S}/phase00-tools/percolator-3.09"
    if [ -e "${p309}" ]; then
        say "-- Percolator 3.09.0 present under scratch/phase00-tools"
    else
        extract="${ROOT}/scripts/feasibility/extract_rpm.py"
        rpm309="$(fetch "${GH}/rel-3-09/percolator-v3-09-linux-x86_64.rpm" "${SHA_P309}")"
        rpmbfs="$(fetch "${VAULT}/boost-filesystem-1.66.0-10.el8.x86_64.rpm" "${SHA_BFS}")"
        rpmbsy="$(fetch "${VAULT}/boost-system-1.66.0-10.el8.x86_64.rpm" "${SHA_BSY}")"
        rm -rf -- "${p309}.part"
        mkdir -p -- "${p309}.part"
        "${PY}" -I "${extract}" --dest "${p309}.part/from-rpm" "${rpm309}" >/dev/null
        "${PY}" -I "${extract}" --dest "${p309}.part/deps" "${rpmbfs}" >/dev/null
        "${PY}" -I "${extract}" --dest "${p309}.part/deps" "${rpmbsy}" >/dev/null
        cat > "${p309}.part/run-percolator-3.09.sh" <<'LAUNCHER'
#!/bin/sh
# Made by scripts/fixtures/make-phase00-outputs.sh: Percolator 3.09.0's upstream
# rpm with CentOS 8.5's Boost 1.66, extracted beside this launcher.
here=$(cd "$(dirname "$0")" && pwd)
LD_LIBRARY_PATH="$here/deps/usr/lib64${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}" \
  exec "$here/from-rpm/usr/bin/percolator" "$@"
LAUNCHER
        chmod 0755 "${p309}.part/run-percolator-3.09.sh"
        mv -- "${p309}.part" "${p309}"
        say "-- Percolator 3.09.0 extracted under scratch/phase00-tools"
    fi
    export PERC_309="${p309}/run-percolator-3.09.sh"
fi
elapsed "${t0}"

t0=$(date +%s)
mkdir -p -- "${S}/phase05/artefacts"
for entry in "v2.8.1 cometPercolator2LimelightXML.jar ${CONVERTER_ROW}" "v2.7.0 PDV-2.7.0.zip ${PDV_ROW}"; do
    read -r tag name url sha <<< "${entry}"
    dest="${S}/phase05/artefacts/${tag}__${name}"
    if [ -e "${dest}" ]; then
        [ "$(sha_of "${dest}")" = "${sha}" ] \
            || refuse "${dest} is present with SHA-256 $(sha_of "${dest}"), not the pinned ${sha}; it is not overwritten"
        say "-- mirror: ${tag}__${name} present, SHA-256 checked"
    else
        got="$(fetch "${url}" "${sha}")"
        cp -- "${got}" "${dest}.part"
        mv -- "${dest}.part" "${dest}"
        say "-- mirror: ${tag}__${name} fetched"
    fi
done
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
