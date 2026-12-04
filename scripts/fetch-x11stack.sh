#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# fetch-x11stack.sh -- provision the project-local X11 stack (Xvfb, xkbcomp,
# xkb-data, GTK 3) that the display tests start their own Xvfb from
# (ProjectXvfb, in cometgui-tools and cometgui-app), into
# tools/x11-bookworm-20260829/root.  PHASE-16 unit 7d factored this out of
# scripts/feasibility/javafx-headed-xvfb.sh's stage H1, which now runs it, so
# there is one implementation of the provisioning, not two.
#
#   bash scripts/fetch-x11stack.sh [--cache DIR]
#
# The source: Debian 12 "bookworm", main, amd64 -- the 139 packages of the
# committed closure manifest scripts/feasibility/gui-spike/headed-x11-closure.tsv
# (fetched 2026-08-29 from https://deb.debian.org/debian/), each with its
# version, SHA-256 and pool path.  They are fetched from snapshot.debian.org,
# not deb.debian.org, so that they do not vanish when Debian drops a
# superseded version (PHASE-16 unit 7d round 2, tier 1's option A): each
# manifest URL's https://deb.debian.org/debian/ is replaced by
# https://snapshot.debian.org/archive/debian/<T>/, T being the one timestamp
# in the @snapshot row of scripts/ci/debian-12-container.tsv (the pull-request
# container's packages come from the same snapshot).  Every one of the 139 is
# in the archive at T with the pinned bytes.  Every package is
# downloaded into the cache (default _build/x11-downloads; a cached file is
# used only if its SHA-256 is the pinned one) and checked BEFORE anything is
# extracted, so a mismatch is refused with nothing written under tools/.
# Each is then extracted without root, by scripts/feasibility/extract_deb.py
# (no dpkg, no maintainer script), into a staging tree that is moved into
# place only when Xvfb, xkbcomp and libgtk-3 are all in it.
#
# Made ONLY IF ABSENT: if tools/x11-bookworm-20260829/root exists, its three
# key files are checked and nothing is fetched or written -- a developer's
# tree, and the tools/ a gate harness links in, are left as they are (delete
# the directory to have it made again).
#
# Exit status: 0 the stack is present; 1 a download or a checksum was refused,
# or an extraction failed (the message names the package); 2 misuse or a
# missing prerequisite.
set -Eeuo pipefail

ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
MANIFEST="${ROOT}/scripts/feasibility/gui-spike/headed-x11-closure.tsv"
EXTRACTOR="${ROOT}/scripts/feasibility/extract_deb.py"
X11_DIR="${ROOT}/tools/x11-bookworm-20260829"
X11_ROOT="${X11_DIR}/root"
CACHE="${ROOT}/_build/x11-downloads"
while [ $# -gt 0 ]; do
    case "$1" in
        --cache) [ $# -ge 2 ] || { echo "usage: $0 [--cache DIR]" >&2; exit 2; }; CACHE="$2"; shift 2 ;;
        -h|--help) sed -n '7,41p' -- "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; exit 0 ;;
        *) echo "usage: $0 [--cache DIR]" >&2; exit 2 ;;
    esac
done

refuse() { printf 'REFUSED: %s\n' "$*" >&2; exit 1; }
missing() { printf 'PREREQUISITE MISSING: %s\n' "$*" >&2; exit 2; }
sha_of() { sha256sum -- "$1" | cut -d' ' -f1; }
key_files() {
    [ -x "$1/usr/bin/Xvfb" ] && [ -x "$1/usr/bin/xkbcomp" ] \
        && [ -s "$1/usr/lib/x86_64-linux-gnu/libgtk-3.so.0" ]
}

[ -f "${MANIFEST}" ] || missing "the closure manifest ${MANIFEST}"
SNAPSHOT_LIST="${ROOT}/scripts/ci/debian-12-container.tsv"
[ -f "${SNAPSHOT_LIST}" ] || missing "the snapshot timestamp's list ${SNAPSHOT_LIST}"
SNAPSHOT="$(awk -F'\t' '$1 == "@snapshot" { print $2 }' "${SNAPSHOT_LIST}")"
[[ "${SNAPSHOT}" =~ ^[0-9]{8}T[0-9]{6}Z$ ]] \
    || refuse "no single YYYYMMDDTHHMMSSZ @snapshot row in scripts/ci/debian-12-container.tsv"
ORIGIN=https://deb.debian.org/debian/
SNAPSHOT_BASE="https://snapshot.debian.org/archive/debian/${SNAPSHOT}/"
PY="${ROOT}/.venv/bin/python"
[ -x "${PY}" ] || PY="$(command -v python3 || true)"
[ -n "${PY}" ] || missing "no Python 3"
for tool in curl sha256sum; do command -v "${tool}" >/dev/null || missing "${tool}"; done

if [ -e "${X11_ROOT}" ]; then
    key_files "${X11_ROOT}" \
        || refuse "tools/x11-bookworm-20260829/root is present but lacks Xvfb, xkbcomp or libgtk-3; it is not overwritten"
    echo "x11stack: tools/x11-bookworm-20260829/root present (Xvfb, xkbcomp, libgtk-3 checked); nothing fetched"
    exit 0
fi

t0=$(date +%s)
mkdir -p -- "${CACHE}"
CACHE="$(cd -- "${CACHE}" && pwd)"
declare -a debs=()
while IFS=$'\t' read -r name version url sha _; do
    case "${name}" in ''|'#'*) continue ;; esac
    case "${url}" in
        "${ORIGIN}"pool/*) ;;
        *) refuse "${name} ${version}: the manifest URL ${url} is not under ${ORIGIN}pool/" ;;
    esac
    from="${SNAPSHOT_BASE}${url#"${ORIGIN}"}"
    file="${CACHE}/$(basename -- "${url}")"
    if ! { [ -f "${file}" ] && [ "$(sha_of "${file}")" = "${sha}" ]; }; then
        rm -f -- "${file}" "${file}.part"
        curl -fsSL -o "${file}.part" -- "${from}" \
            || { rm -f -- "${file}.part"; refuse "download failed: ${name} ${version} from ${from}"; }
        got="$(sha_of "${file}.part")"
        [ "${got}" = "${sha}" ] \
            || { rm -f -- "${file}.part"; refuse "${name} ${version} (${from}) has SHA-256 ${got}, the closure manifest pins ${sha}"; }
        mv -- "${file}.part" "${file}"
    fi
    debs+=("${name}"$'\t'"${file}")
done < "${MANIFEST}"
[ "${#debs[@]}" -gt 0 ] || refuse "the closure manifest lists no package"
echo "x11stack: ${#debs[@]} packages fetched from snapshot.debian.org ${SNAPSHOT} and checked against $(basename -- "${MANIFEST}") ($(( $(date +%s) - t0 )) s)"

t0=$(date +%s)
stage="$(mktemp -d "${CACHE}/root.XXXXXX")"
chmod 0755 -- "${stage}"
trap 'rm -rf -- "${stage}"' EXIT
for entry in "${debs[@]}"; do
    "${PY}" -I "${EXTRACTOR}" --dest "${stage}" "${entry#*$'\t'}" >/dev/null \
        || refuse "extraction failed: ${entry%%$'\t'*}"
done
key_files "${stage}" || refuse "the extracted closure lacks Xvfb, xkbcomp or libgtk-3"
mkdir -p -- "${X11_DIR}"
mv -- "${stage}" "${X11_ROOT}"
trap - EXIT
echo "x11stack: ${#debs[@]} packages extracted into tools/x11-bookworm-20260829/root ($(( $(date +%s) - t0 )) s)"
