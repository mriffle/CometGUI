#!/usr/bin/env bash
#
# CometGUI -- the INNER-LOOP check.  Runs only what the current change can
# actually break.
#
#   bash scripts/dev-verify.sh                  what changed vs HEAD
#   bash scripts/dev-verify.sh --since main     what changed vs a ref
#   bash scripts/dev-verify.sh --mutation       ... and PIT over the changed classes
#   bash scripts/dev-verify.sh --help
#
# THIS IS NOT A GATE.  It exists because `scripts/build.sh` takes ~23 minutes,
# roughly 17 of them PIT, and running all of it after every edit spends wall
# clock re-proving code nobody touched.  It selects; selection is exactly how a
# check stops being reached, and a check that is never reached is as inert as
# one that can never go red.  So:
#
#   * a unit is signed off by its module(s)' `verify`, the
#     `scripts/verify-all-gates.sh --only NAME` controls whose harnesses read
#     what it changed (this script names them; scripts/dev-verify-gates.py),
#     and `scripts/ci/docs-build.sh` if documentation changed -- never by this
#     script.  `scripts/build.sh` and the whole of `verify-all-gates.sh` run
#     in full once per phase, at its exit gate, and once at a release, by the
#     main orchestrator or the maintainer (CONTRIBUTING.rst).
#   * every run ends with what it did NOT run, named.
#   * selecting nothing is a FAILURE here, not a pass.  A selective runner that
#     runs zero tests and exits 0 is this project's signature defect with a new
#     coat of paint, so this script proves that tests actually executed during
#     THIS run rather than reading the exit code.
#
# It changes no POM and no gate script.  The PIT knobs it uses -- targetClasses,
# failWhenNoMutations, reportsDirectory, threads -- are command-line properties
# of pitest-maven 1.30.0, so the committed configuration is untouched and the
# gate run is unaffected.  (It used PIT's history flags until Phase 15;
# pitest 1.30.0 refuses them unless a history plugin is installed, and none
# is.  See --mutation.)

set -Eeuo pipefail

readonly SCRIPT_NAME="$(basename -- "${BASH_SOURCE[0]}")"
ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
readonly ROOT
readonly M2REPO="${ROOT}/_build/m2repo"
readonly WORKDIR="${ROOT}/_build/dev-verify"

SINCE=""
FORCED_MODULES=()
RUN_MUTATION=0
PIT_THREADS=""
MVN_GOAL="test"
FORCE=0
DRY_RUN=0

die() { printf '\nFATAL: %s\n' "$*" >&2; exit 1; }
note() { printf '   %s\n' "$*"; }
banner() {
    printf '\n---------------------------------------------------------------\n'
    printf ' %s\n' "$*"
    printf -- '---------------------------------------------------------------\n'
}

usage() {
    cat <<USAGE
${SCRIPT_NAME} -- run only what the current change can break.

  --since <ref>     compare against <ref> (default: the working tree vs HEAD)
  --module <name>   force a module into the set (repeatable); skips detection
  --mutation        also run PIT over the production classes this change
                    touched (and the class a changed test is named after) in
                    each affected mutation-gated module, and print
                    scripts/build.sh's per-package grading of that run
  --threads <n>     PIT threads (default: half the cores, capped at 32)
  --verify          run 'verify' instead of 'test' (adds failsafe and JaCoCo
                    checks for the selected modules)
  --dry-run         print the selection and what would be skipped, run nothing
                    (works while another build is live, which is when you most
                    need to know what this would do)
  --force           run even while another Maven build is in progress
  -h, --help        this message

NOT a gate.  A unit is signed off by its module(s)' verify, the
verify-all-gates.sh --only controls whose harnesses read what it changed (this
script names them) and scripts/ci/docs-build.sh if documentation changed.
scripts/build.sh and the whole of scripts/verify-all-gates.sh run in full once
per phase, at its exit gate, and once at a release, by the main orchestrator
or the maintainer (CONTRIBUTING.rst) -- not for every change.
USAGE
}

while [ $# -gt 0 ]; do
    case "$1" in
        --since)   SINCE="${2:-}"; [ -n "${SINCE}" ] || die "--since needs a ref"; shift 2 ;;
        --module)  FORCED_MODULES+=("${2:-}"); [ -n "${2:-}" ] || die "--module needs a name"; shift 2 ;;
        --mutation) RUN_MUTATION=1; shift ;;
        --threads) PIT_THREADS="${2:-}"; shift 2 ;;
        --verify)  MVN_GOAL="verify"; shift ;;
        --dry-run) DRY_RUN=1; shift ;;
        --force)   FORCE=1; shift ;;
        -h|--help) usage; exit 0 ;;
        *) die "unknown option '$1' (try --help)" ;;
    esac
done

# ------------------------------------------------- do not collide with a build
# This project has paid for concurrent work in the same tree more than once.
# A second Maven writing the same target/ directories does not usually fail --
# it produces a number nobody can trust, which is worse.
#
# Two things this guard got wrong when it was first written, both found by
# running it rather than by reading it:
#   * `build\.sh` also matches `docs-build.sh`, so the docs gate looked like a
#     build. The pattern is anchored on the path now.
#   * it matched the shell that invoked it, and any stale shell whose command
#     line merely MENTIONS the script. Own PID and every ancestor are excluded.
build_in_flight() {
    local -a ancestry=()
    local p="$$" ppid
    while [ -n "${p}" ] && [ "${p}" -gt 1 ] 2>/dev/null; do
        ancestry+=("${p}")
        ppid="$(awk '{print $4}' "/proc/${p}/stat" 2>/dev/null || true)"
        [ -n "${ppid}" ] || break
        p="${ppid}"
    done

    # Match on what is EXECUTING, argument by argument -- never on a substring
    # of the whole command line. A shell that once ran `grep ... scripts/build.sh`
    # keeps that text in its own argv and looked like a running build; so did
    # anything mentioning docs-build.sh. Both were false positives found by
    # running this, and a guard that cries wolf is a guard someone switches off.
    local d pid arg matched
    for d in /proc/[0-9]*; do
        pid="${d#/proc/}"
        [ "${pid}" = "$$" ] && continue
        matched=0
        for a in "${ancestry[@]}"; do [ "${pid}" = "${a}" ] && matched=-1; done
        [ "${matched}" -eq -1 ] && continue
        [ -r "${d}/cmdline" ] || continue
        while IFS= read -r -d '' arg; do
            case "${arg}" in
                org.codehaus.plexus.classworlds.launcher.Launcher) matched=1; break ;;
                */scripts/build.sh|scripts/build.sh)               matched=1; break ;;
                # The gate harnesses run Maven inside sandboxes under _build/
                # and share _build/m2repo. This guard missed them on
                # 2026-09-18: it called the tree quiet at 01:26:08 while
                # verify-all-gates.sh still had 173 seconds to run, and a
                # timing was taken across the overlap and had to be thrown
                # away. A suite that builds is a build.
                */scripts/verify-all-gates.sh|scripts/verify-all-gates.sh) matched=1; break ;;
                */scripts/verify-*-gates.sh|scripts/verify-*-gates.sh)     matched=1; break ;;
            esac
        done < "${d}/cmdline" 2>/dev/null
        [ "${matched}" -eq 1 ] || continue
        printf '%s %s\n' "${pid}" "$(tr '\0' ' ' < "${d}/cmdline" 2>/dev/null)"
    done
}

if [ "${FORCE}" -eq 0 ] && [ "${DRY_RUN}" -eq 0 ]; then
    IN_FLIGHT="$(build_in_flight)"
    if [ -n "${IN_FLIGHT}" ]; then
        printf '\n' >&2
        printf 'REFUSING TO RUN: another Maven build is in progress in this tree.\n' >&2
        printf 'Two builds sharing target/ produce a figure nobody can trust, which is\n' >&2
        printf 'worse than a slow one. In flight right now:\n\n' >&2
        printf '%s\n' "${IN_FLIGHT}" | cut -c1-140 | sed 's/^/    /' >&2
        printf '\nWait for it, or --force if you know it is unrelated.\n' >&2
        exit 2
    fi
fi

[ -f "${ROOT}/tools/env.sh" ] || die "tools/env.sh is missing; run scripts/build.sh once to bootstrap the toolchain."
# shellcheck source=/dev/null
. "${ROOT}/tools/env.sh"
command -v mvn >/dev/null 2>&1 || die "no mvn on PATH after sourcing tools/env.sh"

mkdir -p -- "${WORKDIR}"
GATE_COUNT="$(bash "${ROOT}/scripts/verify-all-gates.sh" --harnesses | grep -c .)" \
    || die "scripts/verify-all-gates.sh --harnesses listed no control"

# --------------------------------------------------------- what changed, then
banner "What changed"

changed_files() {
    if [ -n "${SINCE}" ]; then
        git -C "${ROOT}" diff --name-only "${SINCE}...HEAD"
        git -C "${ROOT}" diff --name-only "${SINCE}"
    else
        git -C "${ROOT}" diff --name-only HEAD
        git -C "${ROOT}" ls-files --others --exclude-standard
    fi
}

mapfile -t CHANGED < <(changed_files | sed '/^$/d' | sort -u)

if [ "${#CHANGED[@]}" -eq 0 ] && [ "${#FORCED_MODULES[@]}" -eq 0 ]; then
    note "nothing changed against ${SINCE:-HEAD}, and no --module was forced."
    note "Nothing to run. This is not a pass: there was no change to grade."
    exit 0
fi

printf '   %s file(s) changed against %s:\n' "${#CHANGED[@]}" "${SINCE:-HEAD (working tree)}"
printf '     %s\n' "${CHANGED[@]:0:40}"
[ "${#CHANGED[@]}" -gt 40 ] && printf '     ... and %s more\n' "$(( ${#CHANGED[@]} - 40 ))"

# --------------------------------------------------------------- classify them
declare -a JAVA_MODULES=() DOC_FILES=() CI_SCRIPTS=() SHELL_SCRIPTS=() OTHER=() GATED=()
POM_ROOT_CHANGED=0

for f in "${CHANGED[@]:-}"; do
    case "${f}" in
        pom.xml)
            POM_ROOT_CHANGED=1 ;;
        cometgui-*/*)
            m="${f%%/*}"
            case "${f}" in
                *.java|*/pom.xml|*/src/*) JAVA_MODULES+=("${m}") ;;
                *) OTHER+=("${f}") ;;
            esac ;;
        *.rst|docs/*|phases/*|handoffs/*)
            DOC_FILES+=("${f}") ;;
        scripts/ci/*)
            CI_SCRIPTS+=("${f}") ;;
        scripts/*.sh|scripts/*/*.sh)
            SHELL_SCRIPTS+=("${f}") ;;
        *)
            OTHER+=("${f}") ;;
    esac
    # Every file outside a module and the documentation is mapped to the
    # controls whose harnesses read it, from verify-all-gates.sh's own
    # registry (scripts/dev-verify-gates.py; Phase 16 unit 16b).  Until then
    # every changed scripts/*.sh was sent to the PHASE-02 shell control.
    case "${f}" in
        pom.xml|cometgui-*/*|*.rst|docs/*|phases/*|handoffs/*) ;;
        *) GATED+=("${f}") ;;
    esac
done

for m in "${FORCED_MODULES[@]:-}"; do
    [ -d "${ROOT}/${m}" ] || die "--module ${m}: no such module directory"
    JAVA_MODULES+=("${m}")
done

mapfile -t JAVA_MODULES < <(printf '%s\n' "${JAVA_MODULES[@]:-}" | sed '/^$/d' | sort -u)

# --------------------------------------------------------------- route non-Java
banner "What that means"

RAN_SOMETHING=0
declare -a NOT_RUN=()

if [ "${#DOC_FILES[@]}" -gt 0 ]; then
    note "${#DOC_FILES[@]} documentation file(s) -> the strict Sphinx gate can go red for this."
fi
if [ "${#CI_SCRIPTS[@]}" -gt 0 ]; then
    note "${#CI_SCRIPTS[@]} CI script(s) changed. Run that script's own --self-test:"
    printf '     %s\n' "${CI_SCRIPTS[@]}"
    NOT_RUN+=("the CI scripts' own self-tests -- this script does not guess their flags")
fi
if [ "${#SHELL_SCRIPTS[@]}" -gt 0 ]; then
    note "${#SHELL_SCRIPTS[@]} shell script(s) changed; the controls that grade them are below."
fi
if [ "${#GATED[@]}" -gt 0 ]; then
    GATE_MAP="$(python3 "${ROOT}/scripts/dev-verify-gates.py" "${GATED[@]}")" \
        || die "scripts/dev-verify-gates.py could not map the changed files; refusing to guess."
    declare -A WANT_CONTROL=()
    note "The verify-all-gates.sh controls whose harnesses read the changed files"
    note "(from its registry: scripts/dev-verify-gates.py):"
    while IFS=$'\t' read -r gfile gcontrols gwhy; do
        [ "${gcontrols}" != "-" ] || gcontrols=""
        printf '     %-52s -> %s  (%s)\n' "${gfile}" "${gcontrols:-no control}" "${gwhy}"
        IFS=',' read -r -a gnames <<< "${gcontrols}"
        for g in "${gnames[@]}"; do [ -n "${g}" ] && WANT_CONTROL["${g}"]=1; done
    done <<< "${GATE_MAP}"
    if [ "${#WANT_CONTROL[@]}" -gt 0 ]; then
        GATE_ONLY="$(printf '%s\n' "${!WANT_CONTROL[@]}" | sort | paste -sd, -)"
        NOT_RUN+=("bash scripts/verify-all-gates.sh --only ${GATE_ONLY}")
    fi
    NOT_RUN+=("any control that reaches a changed file only through another script -- not seen")
fi
if [ "${#OTHER[@]}" -gt 0 ]; then
    note "${#OTHER[@]} file(s) this script does not classify; it makes no claim about them:"
    printf '     %s\n' "${OTHER[@]:0:10}"
    NOT_RUN+=("anything implied by the unclassified files above")
fi

if [ "${POM_ROOT_CHANGED}" -eq 1 ]; then
    note "THE ROOT pom.xml CHANGED. Every module inherits it, so the blast radius"
    note "is the whole reactor and selective testing cannot be justified."
    note "Run: bash scripts/build.sh"
    exit 3
fi

# Documentation-only change: run the gate that can actually go red, not Maven.
if [ "${#JAVA_MODULES[@]}" -eq 0 ]; then
    if [ "${#DOC_FILES[@]}" -gt 0 ]; then
        banner "Documentation gate (no Java changed, so no Maven)"
        if [ "${DRY_RUN}" -eq 1 ]; then
            note "WOULD RUN: bash scripts/ci/docs-build.sh"
        else
            bash "${ROOT}/scripts/ci/docs-build.sh"
            RAN_SOMETHING=1
        fi
        NOT_RUN+=("the Maven build -- no Java or module POM changed")
    else
        note "No Java and no documentation changed. Nothing here to run."
        NOT_RUN+=("the Maven build and the documentation gate -- neither is implicated")
    fi
else
    # ------------------------------------------------------------ the Maven run
    banner "Maven: the closed set of modules this change can break"
    printf '   changed:  %s\n' "${JAVA_MODULES[*]}"
    REACTOR="$(python3 "${ROOT}/scripts/dev-verify-closure.py" "${JAVA_MODULES[@]}")"
    [ -n "${REACTOR}" ] || die "could not compute the module closure; refusing to guess."
    REACTOR_COUNT="$(printf '%s' "${REACTOR}" | tr ',' '\n' | grep -c .)"
    ALL_COUNT="$(ls -d "${ROOT}"/cometgui-*/ 2>/dev/null | wc -l)"
    printf '   closure:  %s of %s module(s): %s\n' "${REACTOR_COUNT}" "${ALL_COUNT}" "${REACTOR}"
    if [ "${REACTOR_COUNT}" -ge "${ALL_COUNT}" ]; then
        printf '   NOTE:     that is the WHOLE reactor. cometgui-app and cometgui-archtests\n'
        printf '             depend on every module, so almost any change reaches them.\n'
        printf '             Module scoping saves nothing here.\n'
    fi
    printf '   goal:     %s, with no `clean` -- unchanged sources are not recompiled\n' "${MVN_GOAL}"

    if [ "${DRY_RUN}" -eq 1 ]; then
        note "WOULD RUN: mvn -B -o -pl ${REACTOR} ${MVN_GOAL}"
        [ "${RUN_MUTATION}" -eq 1 ] && note "WOULD RUN: PIT over the changed classes of the mutation-gated subset"
        NOT_RUN+=("everything -- this was a --dry-run")
        banner "What this run did NOT do"
        NOT_RUN+=("Spotless, Checkstyle, SpotBugs, ArchUnit and JaCoCo")
        NOT_RUN+=("the evidence census and JaCoCo's population audit (scripts/build.sh)")
        NOT_RUN+=("the rest of scripts/verify-all-gates.sh -- ${GATE_COUNT} controls in all")
        printf '   %s\n' "${NOT_RUN[@]}"
        printf '\n   %s is not a gate and this was not a sign-off.\n\n' "${SCRIPT_NAME}"
        exit 0
    fi

    STARTED_AT="$(date +%s)"
    # Marker file: mtime comparisons below are against this, not against the
    # clock, so a filesystem with coarse timestamps cannot fake freshness.
    touch -- "${WORKDIR}/.run-started"

    set +e
    mvn -B -o -Dmaven.repo.local="${M2REPO}" \
        -pl "${REACTOR}" \
        "${MVN_GOAL}" 2>&1 | tee "${WORKDIR}/maven.log"
    MVN_STATUS="${PIPESTATUS[0]}"
    set -e

    # ---- exit code 0 proves nothing: prove tests RAN, and ran in THIS run ----
    banner "Did anything actually run?"
    fresh_reports=0 fresh_tests=0 fresh_failures=0
    while IFS= read -r report; do
        fresh_reports=$(( fresh_reports + 1 ))
        # Surefire writes tests/errors/skipped/failures IN THAT ORDER. An
        # earlier sed here assumed tests/failures/errors, matched nothing, and
        # reported "0 tests" for a run of thousands -- which would have tripped
        # the zero-tests-is-red branch on every healthy run. Match by name.
        counts="$(grep -o 'tests="[0-9]*"\|failures="[0-9]*"\|errors="[0-9]*"' "${report}" \
            | head -3 | sed 's/[^0-9]//g' | tr '\n' ' ')"
        set -- ${counts}
        [ "$#" -eq 3 ] || continue
        fresh_tests=$(( fresh_tests + $1 ))
        fresh_failures=$(( fresh_failures + $2 + $3 ))
    done < <(find "${ROOT}" -path "${ROOT}/_build" -prune -o \
                  -path '*/target/surefire-reports/TEST-*.xml' -newer "${WORKDIR}/.run-started" -print 2>/dev/null)

    printf '   %s surefire report(s) written during this run, %s test(s), %s failure(s)/error(s)\n' \
        "${fresh_reports}" "${fresh_tests}" "${fresh_failures}"

    if [ "${MVN_STATUS}" -ne 0 ]; then
        printf '\n   Maven exited %s. Full log: %s\n' "${MVN_STATUS}" "${WORKDIR}/maven.log"
        exit "${MVN_STATUS}"
    fi
    if [ "${fresh_tests}" -eq 0 ]; then
        printf '\n'
        printf 'FAILED: Maven exited 0 having run ZERO tests in this run.\n' >&2
        printf 'A selective runner that selects nothing and reports success is exactly the\n' >&2
        printf 'defect this project keeps finding. Treat this as red: check the module\n' >&2
        printf 'selection above, then fall back to scripts/build.sh.\n' >&2
        exit 4
    fi
    RAN_SOMETHING=1
    printf '   elapsed: %ss\n' "$(( $(date +%s) - STARTED_AT ))"

    # ------------------------------------------------------------ optional PIT
    # PIT OVER THE CLASSES THIS CHANGE TOUCHED, not over whole modules.
    #
    # Until Phase 15 this ran PIT per module with -DhistoryInputFile and
    # -DhistoryOutputFile, for incremental analysis.  pitest 1.30.0 no longer
    # implements history itself: it hands it to a history plugin, and with none
    # installed every run dies with "History has been enabled but no history
    # plugin has been installed/activated" (pitest-entry's
    # ErroringHistoryFactory).  pitest ships no such plugin, and adding one
    # from elsewhere is a dependency and a POM change this inner loop has no
    # business making.  So the flag now does what every brief since Phase 06
    # told agents to do by hand: PIT over the changed production classes (and
    # the class a changed test is named after), with -DtargetClasses, in a
    # reactor built with -am (never -pl alone: siblings would resolve from
    # _build/m2repo, which holds whatever was last installed).  Upstream
    # modules match none of the classes and write nothing; the report goes to
    # _build/dev-verify/, so the working tree's own target/pit-reports is not
    # overwritten with a partial run.
    if [ "${RUN_MUTATION}" -eq 1 ]; then
        banner "PIT over the changed classes of the affected mutation-gated modules"
        mapfile -t TARGET_GLOBS < <(sed -n '/<targetClasses>/,/<\/targetClasses>/p' "${ROOT}/pom.xml" \
            | grep -o '<param>[^<]*</param>' | sed 's|</\?param>||g')
        [ "${#TARGET_GLOBS[@]}" -gt 0 ] \
            || die "could not read <targetClasses> out of pom.xml; refusing to guess which classes are critical."
        declare -a PIT_MODULES=()
        for m in "${JAVA_MODULES[@]}"; do
            # The switch is read from the POM, never from a list kept here: the
            # list this script once kept had missed three modules.
            if grep -q '<cometgui.mutation.skip>false</cometgui.mutation.skip>' "${ROOT}/${m}/pom.xml"; then
                PIT_MODULES+=("${m}")
            else
                note "${m}: its POM does not switch the mutation gate on; PIT is not run there."
            fi
        done

        if [ "${#PIT_MODULES[@]}" -eq 0 ]; then
            note "none of the changed modules is mutation-gated; PIT not run."
            NOT_RUN+=("PIT -- no changed module switches the mutation gate on")
        else
            if [ -z "${PIT_THREADS}" ]; then
                cores="$(nproc 2>/dev/null || echo 4)"
                PIT_THREADS=$(( cores / 2 )); [ "${PIT_THREADS}" -gt 32 ] && PIT_THREADS=32
                [ "${PIT_THREADS}" -lt 1 ] && PIT_THREADS=1
            fi
            # A tree the grading in scripts/build.sh can read (--gates-pit-root
            # accepts a directory under _build/): links to the sources, POMs and
            # compiled classes, and the targeted run's own report.
            PIT_ROOT="${WORKDIR}/pit-root"
            rm -rf -- "${PIT_ROOT}"
            mkdir -p -- "${PIT_ROOT}"
            ln -s "${ROOT}/pom.xml" "${PIT_ROOT}/pom.xml"
            for d in "${ROOT}"/cometgui-*/; do
                mod="$(basename -- "${d}")"
                mkdir -p -- "${PIT_ROOT}/${mod}/target"
                ln -s "${ROOT}/${mod}/pom.xml" "${PIT_ROOT}/${mod}/pom.xml"
                [ -d "${ROOT}/${mod}/src" ] && ln -s "${ROOT}/${mod}/src" "${PIT_ROOT}/${mod}/src"
                [ -d "${ROOT}/${mod}/target/classes" ] && ln -s "${ROOT}/${mod}/target/classes" "${PIT_ROOT}/${mod}/target/classes"
            done
            PIT_RED=0
            for m in "${PIT_MODULES[@]}"; do
                # The production classes this change touched in ${m}, under a
                # critical target: a changed main source is its class; a changed
                # test FooTest/FooTests/FooIT is Foo, where Foo exists.
                mapfile -t CHANGED_CLASSES < <(python3 -I - "${ROOT}" "${m}" "${TARGET_GLOBS[@]}" -- "${CHANGED[@]:-}" <<'PYTHON'
import os
import re
import sys

root, module = sys.argv[1], sys.argv[2]
split = sys.argv.index("--")
globs = [re.compile("^" + "".join(".*" if c == "*" else re.escape(c) for c in g) + "$")
         for g in sys.argv[3:split]]
found = set()
for path in sys.argv[split + 1:]:
    if not path.startswith(module + "/") or not path.endswith(".java"):
        continue
    for tree, is_test in (("/src/main/java/", False), ("/src/test/java/", True)):
        if tree not in path:
            continue
        rel = path.split(tree, 1)[1][: -len(".java")]
        if is_test:
            rel = re.sub(r"(Tests?|IT)$", "", rel)
            if not os.path.isfile(os.path.join(root, module, "src/main/java", rel + ".java")):
                continue
        elif not os.path.isfile(os.path.join(root, path)):
            continue
        name = rel.replace("/", ".")
        if name.endswith("package-info"):
            continue
        if any(rx.match(name) for rx in globs):
            found.add(name)
for name in sorted(found):
    print(name)
PYTHON
)
                if [ "${#CHANGED_CLASSES[@]}" -eq 0 ]; then
                    note "${m}: no changed class under a critical target (and no test named after one); PIT not run there."
                    NOT_RUN+=("PIT in ${m} -- nothing this change touched there is under <targetClasses>")
                    continue
                fi
                filter=""
                for c in "${CHANGED_CLASSES[@]}"; do
                    filter="${filter:+${filter},}${c},${c}\$*"
                done
                report_dir="${PIT_ROOT}/${m}/target/pit-reports"
                printf '\n   %s  (threads=%s) -- %s class(es):\n' "${m}" "${PIT_THREADS}" "${#CHANGED_CLASSES[@]}"
                printf '     %s\n' "${CHANGED_CLASSES[@]}"
                pit_rc=0
                mvn -B -o -Dmaven.repo.local="${M2REPO}" -pl "${m}" -am \
                    -Dcometgui.pit.threads="${PIT_THREADS}" \
                    -DtargetClasses="${filter}" -DfailWhenNoMutations=false \
                    -DreportsDirectory="${report_dir}" \
                    test-compile org.pitest:pitest-maven:mutationCoverage \
                    > "${WORKDIR}/pit-${m}.log" 2>&1 || pit_rc=$?
                xml="${report_dir}/mutations.xml"
                if [ ! -f "${xml}" ] || [ "$(grep -c '<mutation ' "${xml}" || true)" -eq 0 ]; then
                    [ "${pit_rc}" -eq 0 ] || sed -n '/ERROR/p' "${WORKDIR}/pit-${m}.log" | head -20
                    die "PIT generated no mutation of the changed classes in ${m} (exit ${pit_rc}). That is not a pass: nothing was graded. Full log: ${WORKDIR}/pit-${m}.log"
                fi
                # The grading, by scripts/build.sh's own code, of what ran:
                # per package and with TIMED_OUT named, over these classes only.
                bash "${ROOT}/scripts/build.sh" --gates-pit-root "${PIT_ROOT}" --gates-pit-modules "${m}" \
                    > "${WORKDIR}/pit-${m}-grading.log" 2>&1 || true
                printf '     graded by scripts/build.sh over THESE CLASSES ONLY -- not the package'"'"'s score, not the gate:\n'
                sed -n '/^-- PIT: every critical package graded on its own/,/^-- PIT: no mutations is a failure/p' \
                    "${WORKDIR}/pit-${m}-grading.log" | sed '$d' | sed 's/^/  /'
                if [ "${pit_rc}" -ne 0 ]; then
                    sed -n '/ERROR/p' "${WORKDIR}/pit-${m}.log" | head -20
                    printf '     PIT exited %s in %s (its own 80%% threshold over these classes, or a test failure). Full log: %s\n' \
                        "${pit_rc}" "${m}" "${WORKDIR}/pit-${m}.log"
                    PIT_RED=1
                fi
            done
            NOT_RUN+=("PIT in every module except: ${PIT_MODULES[*]}")
            NOT_RUN+=("PIT over any class this change did not touch -- the gate in scripts/build.sh
       runs PIT over every critical package and grades each one whole")
        fi
    else
        NOT_RUN+=("PIT entirely (no --mutation). Measured 2026-11-05: PIT over the reactor
       takes about 100 minutes at 16 threads.")
    fi
fi

# ------------------------------------------------------------------- the truth
banner "What this run did NOT do"
# What Maven checked depends on the goal: Spotless and Checkstyle are bound to
# validate and SpotBugs and JaCoCo's coverage checks to verify (pom.xml), so
# --verify runs all four over the selected modules and the default goal only
# the first two.  Until Phase 16 unit 16b this said none of them had run,
# whatever the goal.
if [ "${#JAVA_MODULES[@]}" -eq 0 ]; then
    NOT_RUN+=("Spotless, Checkstyle, SpotBugs, ArchUnit and JaCoCo -- no Maven run")
else
    NOT_RUN+=("Spotless, Checkstyle, SpotBugs and JaCoCo's checks in every module outside the closure")
    [ "${MVN_GOAL}" = "verify" ] \
        || NOT_RUN+=("SpotBugs and JaCoCo's coverage checks (bound to verify; --verify runs them)")
    case ",${REACTOR:-}," in
        *,cometgui-archtests,*) ;;
        *) NOT_RUN+=("ArchUnit's layering rules (cometgui-archtests is not in the closure)") ;;
    esac
fi
NOT_RUN+=("the evidence census and JaCoCo's population audit -- scripts/build.sh's, the shape re-running a gate cannot catch")
NOT_RUN+=("the real-tool integration tests, the SBOM and the dependency scan")
NOT_RUN+=("the rest of scripts/verify-all-gates.sh -- ${GATE_COUNT} controls in all")
printf '   %s\n' "${NOT_RUN[@]}"

printf '\n'
printf '   %s is not a gate and this was not a sign-off.\n' "${SCRIPT_NAME}"
printf '   A unit is signed off by its module(s)'"'"' verify, the --only controls\n'
printf '   named above and scripts/ci/docs-build.sh if documentation changed;\n'
printf '   scripts/build.sh and the whole of scripts/verify-all-gates.sh run once\n'
printf '   per phase, at its exit gate, and at a release (CONTRIBUTING.rst).\n\n'

if [ "${PIT_RED:-0}" -ne 0 ]; then
    printf '   PIT went red above (see its log). Exit 5.\n\n'
    exit 5
fi
[ "${RAN_SOMETHING}" -eq 1 ] || exit 0
