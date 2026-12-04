#!/usr/bin/env bash
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# container-user.sh -- make the unprivileged user the pull-request job's build
# and test steps run as, inside its Debian 12 container, and give it the
# checkout (PHASE-16 unit 7d round 2; tier 1's option A).
#
# Why: a job container runs its steps as root, and as root the refusals that
# many tests make happen do not happen -- a file made unreadable or
# unwritable is still read and written.  The tests were written on this
# project's Debian 12 host, as an ordinary user, and run that way here too.
#
# As root, inside a GitHub Actions job container only (GITHUB_ACTIONS is
# true and /.dockerenv exists), after the checkout:
#   * the user "cometgui" is made with the uid and gid that own the runner's
#     temporary directory (the hosted runner's own account, which also owns
#     the files the runner writes for each step), home /home/cometgui;
#   * the checkout, which actions/checkout wrote as root, is given to it
#     (chown -R; nothing is made world-writable);
#   * the user is proved to be what the tests need: runuser gives that uid,
#     it can write the checkout, and it can NOT read a file of its own made
#     mode 000.
# Every step after this one runs as that user, through pull-request.yml's job
# default shell (runuser -u cometgui -- bash ...), which
# scripts/ci/check-workflows.py requires.
#
# Run as anyone else -- a developer, or run-pipeline-locally.sh -- it makes
# nothing: it checks that it is not root, that the checkout is its own, and
# that a mode-000 file is refused to it, which is the same proof.
#
# Exit status: 0 the user is ready (or, not root, already is one); 1 a check
# was refused; 2 misuse, or root outside the job's container.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
BUILD_USER=cometgui
BUILD_HOME=/home/cometgui

refuse() { printf 'REFUSED: %s\n' "$*" >&2; exit 1; }
misuse() { printf 'container-user: %s\n' "$*" >&2; exit 2; }

# A file of the caller's own, mode 000, must not be readable: the refusal the
# tests rely on.  Root reads it; an ordinary user does not.
PROBE='f="$(mktemp)"; chmod 000 "$f"; if cat -- "$f" >/dev/null 2>&1; then rm -f "$f"; exit 1; fi; rm -f "$f"'

if [ "$(id -u)" -ne 0 ]; then
    owner="$(stat -c %u -- "${ROOT}")"
    [ "${owner}" = "$(id -u)" ] || refuse "the checkout ${ROOT} is owned by uid ${owner}, not by this user ($(id -u))"
    bash -c "${PROBE}" || refuse "this user can read a mode-000 file of its own"
    echo "container-user: not root: already an unprivileged user ($(id -un), uid $(id -u), home ${HOME:-unset}); nothing made"
    exit 0
fi

[ "${GITHUB_ACTIONS:-}" = true ] && [ -f /.dockerenv ] \
    || misuse "root outside a GitHub Actions job container; this script makes no user on a host"
WORKSPACE="${GITHUB_WORKSPACE:?GITHUB_WORKSPACE is not set}"
[ "$(cd -- "${WORKSPACE}" && pwd -P)" = "$(cd -- "${ROOT}" && pwd -P)" ] \
    || refuse "this script is at ${ROOT}, not in the job's checkout ${WORKSPACE}"
[ -d "${ROOT}/.git" ] || refuse "the checkout has no .git (actions/checkout ran before git was installed?)"
OWNED="${RUNNER_TEMP:?RUNNER_TEMP is not set}"
uid="$(stat -c %u -- "${OWNED}")"
gid="$(stat -c %g -- "${OWNED}")"
[ "${uid}" -ne 0 ] || refuse "${OWNED} is owned by root; there is no runner account to match"

group="$(getent group "${gid}" | cut -d: -f1 || true)"
if [ -z "${group}" ]; then
    groupadd -g "${gid}" "${BUILD_USER}"
    group="${BUILD_USER}"
fi
if getent passwd "${BUILD_USER}" >/dev/null; then
    [ "$(id -u "${BUILD_USER}")" = "${uid}" ] || refuse "${BUILD_USER} exists with uid $(id -u "${BUILD_USER}"), not ${uid}"
else
    taken="$(getent passwd "${uid}" | cut -d: -f1 || true)"
    [ -z "${taken}" ] || refuse "uid ${uid} already belongs to ${taken} in the image"
    useradd -m -d "${BUILD_HOME}" -s /bin/bash -u "${uid}" -g "${gid}" "${BUILD_USER}"
fi
chown -R "${uid}:${gid}" -- "${WORKSPACE}"

[ "$(runuser -u "${BUILD_USER}" -- id -u)" = "${uid}" ] || refuse "runuser -u ${BUILD_USER} does not give uid ${uid}"
runuser -u "${BUILD_USER}" -- test -w "${WORKSPACE}" || refuse "${BUILD_USER} cannot write ${WORKSPACE}"
runuser -u "${BUILD_USER}" -- bash -c "${PROBE}" || refuse "${BUILD_USER} can read a mode-000 file of its own"
echo "container-user: ${BUILD_USER} uid ${uid} gid ${gid} (${group}), home ${BUILD_HOME}; owns ${WORKSPACE}; a mode-000 file is refused to it"
echo "container-user: every later step runs as ${BUILD_USER} (the job's default shell)"
