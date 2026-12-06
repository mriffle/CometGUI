#!/usr/bin/env bash
#
# check-workflows.sh -- prove the CI definitions and the scripts they invoke
# cannot drift apart.
#
# The check itself is scripts/ci/check-workflows.py; this wrapper exists so
# that every CI step is a uniform `scripts/ci/*.sh` invocation, and so that the
# pull-request pipeline verifies its own definition.
#
# Usage:
#   bash scripts/ci/check-workflows.sh
#   bash scripts/ci/check-workflows.sh --self-test   # the gate, then prove it can fail
#   bash scripts/ci/check-workflows.sh --help
#
# --self-test copies .github/ and scripts/ under _build/, damages the copy
# seventy-five ways -- among them renaming a script the workflow names, using
# an action outside a workflow's allowlist, dropping, from each of the two
# platform-verification workflows, the `if: always()` that makes a FAILING run
# still upload its evidence, and naming the pull-request job's container image
# by a tag, or letting its build steps run as root, or dropping a target
# package from the PIT job's pieces or putting one in two, or removing or
# widening or shortening Maven's download retry on 429 and 503 in .mvn/maven.config, or
# putting back inside $( ) a here-document or case that macOS's bash 3.2 reads
# differently (scripts/ci/bash32_compat.py), or the release upload's retention-days: 7 dropped -- and
# requires every damaged copy to be rejected
# and the undamaged one accepted, each red with its own words.  The count is a
# floor, not a fixture: scripts/verify-all-gates.sh fails if it ever goes down.
#
# --self-test then runs scripts/dev-verify-gates.py --self-test (Phase 16 unit
# 16b): the inner loop's map from a changed script to the controls that grade
# it, read from verify-all-gates.sh's registry, checked over every
# scripts/verify-*-gates.sh on disk -- each to its own control -- with the old
# rule (every shell script to the shell control) required to be refused.  The
# same kind of drift this check exists for: the scripts and what names them.
#
# Needs no network access.
#
# Exit status: check-workflows.py's, unchanged --
#   0 they agree   1 they do not   2 misuse   3 unparseable workflow
#   4 --self-test only: a damaged copy was accepted, or the dev-verify
#     mapping's self-test failed

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"

die() { printf 'check-workflows.sh: %s\n' "$1" >&2; exit "${2:-2}"; }

case "${1:-}" in
    ""|--self-test) ;;
    -h|--help) sed -n '3,30p' -- "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; exit 0 ;;
    *) die "unknown argument: $1 (try --help)" ;;
esac

PYTHON=""
for candidate in "${PROJECT_ROOT}/.venv/bin/python" "$(command -v python3 || true)"; do
    [ -n "${candidate}" ] && [ -x "${candidate}" ] && { PYTHON="${candidate}"; break; }
done
[ -n "${PYTHON}" ] || die "no Python 3 (tried .venv/bin/python and python3)"

# Do not litter the source tree with __pycache__ directories.
export PYTHONDONTWRITEBYTECODE=1

if [ "${1:-}" != "--self-test" ]; then
    exec "${PYTHON}" "${SCRIPT_DIR}/check-workflows.py" --root "${PROJECT_ROOT}" "$@"
fi
status=0
"${PYTHON}" "${SCRIPT_DIR}/check-workflows.py" --root "${PROJECT_ROOT}" --self-test || status=$?
[ "${status}" -eq 0 ] || exit "${status}"
printf '\n=== scripts/dev-verify-gates.py --self-test ===\n'
"${PYTHON}" "${PROJECT_ROOT}/scripts/dev-verify-gates.py" --self-test || exit 4
