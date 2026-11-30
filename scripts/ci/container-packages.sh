#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 The CometGUI authors.
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# container-packages.sh -- give the pull-request job's Debian 12 container the
# packages this project's Debian 12 host has and the image lacks (PHASE-16
# unit 7d round 2; tier 1's option A).  It runs as root, once, before the
# build user exists; every later step runs unprivileged (container-user.sh).
#
# The list is scripts/ci/debian-12-container.tsv: every package by name,
# exact version and SHA-256, and the one snapshot.debian.org timestamp
# (its @snapshot row) they all come from.  apt reads only that snapshot --
# bookworm, bookworm-updates and bookworm-security, main -- with its
# signature and hash checks on: the InRelease files are checked against the
# image's own debian-archive-keyring, and only the Valid-Until date is not
# enforced, because a snapshot's Release files are past it by design (no
# --allow-unauthenticated, no trusted=yes).  apt's own transport settings
# are left as Debian ships them.  The packages are first DOWNLOADED ONLY;
# each downloaded .deb is held to its row (package, version, SHA-256), and a
# missing, extra or different one is refused before anything is installed.
# They are then installed from those checked files alone (--no-download),
# and the installed set is required to be exactly the image's plus the list.
#
# As root it runs only inside a GitHub Actions job container (GITHUB_ACTIONS
# is true and /.dockerenv exists): it refuses to install anything on a host.
# Run as anyone else -- a developer, or run-pipeline-locally.sh -- it
# installs nothing: it checks the list and says how this host's own packages
# compare with it.
#
# Exit status: 0 installed and checked (root, in the container), or the list
# checked (otherwise); 1 a check was refused (the message says which); 2
# misuse, or root outside the job's container.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
LIST="${ROOT}/scripts/ci/debian-12-container.tsv"
SOURCES=/etc/apt/sources.list.d/cometgui-snapshot.list

refuse() { printf 'REFUSED: %s\n' "$*" >&2; exit 1; }
misuse() { printf 'container-packages: %s\n' "$*" >&2; exit 2; }

[ -f "${LIST}" ] || misuse "no ${LIST#"${ROOT}/"}"

# --- the list, checked whoever runs this ------------------------------------
SNAPSHOT="$(awk -F'\t' '$1 == "@snapshot" { print $2 }' "${LIST}")"
[ "$(awk -F'\t' '$1 == "@snapshot"' "${LIST}" | wc -l)" -eq 1 ] || refuse "the list must have exactly one @snapshot row"
[[ "${SNAPSHOT}" =~ ^[0-9]{8}T[0-9]{6}Z$ ]] || refuse "the @snapshot row's timestamp '${SNAPSHOT}' is not YYYYMMDDTHHMMSSZ"
declare -A VERSION=() SHA=()
declare -a NAMES=() SPECS=()
while IFS=$'\t' read -r name version sha size pool why; do
    case "${name}" in ''|'#'*|'@snapshot') continue ;; esac
    [[ "${name}" =~ ^[a-z0-9][a-z0-9+.-]+$ ]] || refuse "bad package name '${name}'"
    [ -n "${version}" ] || refuse "${name}: no version"
    [[ "${sha}" =~ ^[0-9a-f]{64}$ ]] || refuse "${name}: the SHA-256 '${sha}' is not 64 hex digits"
    [[ "${size}" =~ ^[0-9]+$ ]] || refuse "${name}: the size '${size}' is not a number"
    [[ "${pool}" == pool/* ]] || refuse "${name}: the pool path '${pool}' does not start pool/"
    [ -n "${why}" ] || refuse "${name}: no reason given"
    [ -z "${VERSION[${name}]:-}" ] || refuse "${name} is listed twice"
    VERSION["${name}"]="${version}"
    SHA["${name}"]="${sha}"
    NAMES+=("${name}")
    SPECS+=("${name}=${version}")
done < "${LIST}"
[ "${#NAMES[@]}" -gt 0 ] || refuse "the list names no package"
echo "container-packages: ${#NAMES[@]} packages, snapshot.debian.org ${SNAPSHOT} ($(basename -- "${LIST}"))"

# --- not root: install nothing ----------------------------------------------
if [ "$(id -u)" -ne 0 ]; then
    echo "container-packages: not root, so not the pull-request job's container: nothing is installed"
    if command -v dpkg-query >/dev/null 2>&1; then
        same=0
        declare -a differ=()
        for name in "${NAMES[@]}"; do
            have="$(dpkg-query -W -f='${Version}' "${name}" 2>/dev/null || true)"
            if [ "${have}" = "${VERSION[${name}]}" ]; then same=$((same + 1)); else differ+=("${name} ${have:-absent}"); fi
        done
        echo "container-packages: this host has ${same} of the ${#NAMES[@]} at the listed version"
        for line in "${differ[@]}"; do echo "    differs here: ${line}"; done
    else
        echo "container-packages: this host has no dpkg-query; its packages are not compared"
    fi
    exit 0
fi

# --- root: only inside the job's container ----------------------------------
[ "${GITHUB_ACTIONS:-}" = true ] && [ -f /.dockerenv ] \
    || misuse "root outside a GitHub Actions job container; this script installs nothing on a host"
grep -q '^12\.' /etc/debian_version 2>/dev/null \
    || refuse "this is not Debian 12 (/etc/debian_version: $(cat /etc/debian_version 2>/dev/null || echo absent))"
echo "container-packages: Debian $(cat /etc/debian_version), $(dpkg-query -W -f='${Package} ${Version}' libc6)"

t0=$(date +%s)
before="$(dpkg-query -W -f='${Package}\n' | sort)"
rm -f -- /etc/apt/sources.list
rm -f -- /etc/apt/sources.list.d/*
{
    echo "# Written by scripts/ci/container-packages.sh: snapshot.debian.org at ${SNAPSHOT} only."
    echo "deb [check-valid-until=no] http://snapshot.debian.org/archive/debian/${SNAPSHOT}/ bookworm main"
    echo "deb [check-valid-until=no] http://snapshot.debian.org/archive/debian/${SNAPSHOT}/ bookworm-updates main"
    echo "deb [check-valid-until=no] http://snapshot.debian.org/archive/debian-security/${SNAPSHOT}/ bookworm-security main"
} > "${SOURCES}"
export DEBIAN_FRONTEND=noninteractive
apt-get -q update || refuse "apt-get update from snapshot.debian.org ${SNAPSHOT} failed"
echo "container-packages: the snapshot's indexes read, signatures checked ($(( $(date +%s) - t0 )) s)"

t0=$(date +%s)
CACHE=/var/cache/apt/archives
rm -f -- "${CACHE}"/*.deb
apt-get -q -y --no-install-recommends --download-only install "${SPECS[@]}" \
    || refuse "apt-get could not download the listed packages from the snapshot"
declare -A SEEN=()
shopt -s nullglob
for deb in "${CACHE}"/*.deb; do
    name="$(dpkg-deb -f "${deb}" Package)"
    version="$(dpkg-deb -f "${deb}" Version)"
    [ -n "${VERSION[${name}]:-}" ] \
        || refuse "apt downloaded ${name} ${version}, which the list does not name (a dependency the list lacks)"
    [ "${version}" = "${VERSION[${name}]}" ] \
        || refuse "apt downloaded ${name} ${version}; the list pins ${VERSION[${name}]}"
    got="$(sha256sum -- "${deb}" | cut -d' ' -f1)"
    [ "${got}" = "${SHA[${name}]}" ] \
        || refuse "${name} ${version} ($(basename -- "${deb}")) has SHA-256 ${got}; the list pins ${SHA[${name}]}"
    SEEN["${name}"]=1
done
shopt -u nullglob
for name in "${NAMES[@]}"; do
    [ -n "${SEEN[${name}]:-}" ] || refuse "apt did not download ${name} ${VERSION[${name}]}"
done
echo "container-packages: ${#SEEN[@]} packages downloaded, each held to its version and SHA-256 ($(( $(date +%s) - t0 )) s)"

t0=$(date +%s)
apt-get -q -y --no-install-recommends --no-download install "${SPECS[@]}" \
    || refuse "apt-get could not install the checked packages"
after="$(dpkg-query -W -f='${Package}\n' | sort)"
added="$(comm -13 <(printf '%s\n' "${before}") <(printf '%s\n' "${after}"))"
listed="$(printf '%s\n' "${NAMES[@]}" | sort)"
[ "${added}" = "${listed}" ] || refuse "the installed set is not the image's plus the list: $(diff <(printf '%s\n' "${listed}") <(printf '%s\n' "${added}") | grep '^[<>]' | tr '\n' ' ')"
for name in "${NAMES[@]}"; do
    have="$(dpkg-query -W -f='${Version}' "${name}")"
    [ "${have}" = "${VERSION[${name}]}" ] || refuse "${name} is installed at ${have}, not ${VERSION[${name}]}"
done
echo "container-packages: ${#NAMES[@]} packages installed at their listed versions, nothing else ($(( $(date +%s) - t0 )) s)"
echo "container-packages: $(gcc --version | head -n 1); $(git --version); $(python3 --version); $(curl --version | head -n 1 | cut -d' ' -f1-2)"
