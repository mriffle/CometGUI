#!/usr/bin/env bash
#
# CometGUI -- the one documented build command.
#
#   bash scripts/build.sh              build and test everything
#   bash scripts/build.sh --help       usage
#
# A clean checkout of this repository plus this script must produce a built,
# tested project using only project-local tools.  Nothing is installed on the
# host: no apt, no sudo, no host-level pip.  The JDK and Maven live under
# tools/, Python tooling lives in .venv/, and the Maven local repository is
# forced to _build/m2repo so that ~/.m2 is never written to.
#
# ADDING A STAGE:
#   1. write a `stage_<id>` function;
#   2. add one "<id>:<one-line description>" entry to STAGES, in order.
# That is the whole contract.  Stages run in order, each is banner-delimited,
# and the summary at the end reports every one of them.  Do not bolt extra work
# onto an existing stage: a stage that fails must say which check failed.

set -Eeuo pipefail

# --------------------------------------------------------------- constants --
readonly SCRIPT_NAME="$(basename -- "${BASH_SOURCE[0]}")"
ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
readonly ROOT

# Pinned by scripts/feasibility/install-toolchain.sh and by phase 00's
# toolchain manifest.  The build asserts these exact versions rather than
# trusting whatever happens to be on PATH.
readonly EXPECTED_MAVEN_VERSION="3.9.16"
readonly EXPECTED_JAVA_VERSION="25.0.4.1"

readonly M2REPO="${ROOT}/_build/m2repo"
readonly VENV="${ROOT}/.venv"

# Modules that must produce a jar.  cometgui-archtests is deliberately absent:
# it has test sources only and its jar is skipped (see its POM).
readonly PRODUCT_MODULES=(
    cometgui-domain
    cometgui-provenance
    cometgui-process
    cometgui-tools
    cometgui-install
    cometgui-params-comet
    cometgui-params-percolator
    cometgui-results
    cometgui-workflow
    cometgui-ui
    cometgui-app
)

# The ordered stage list.  "<id>:<description>".
readonly STAGES=(
    "toolchain:Project-local JDK and Maven"
    "fontstack:Project-local font stack for the headless JavaFX tests"
    "python:Project virtualenv for the documentation toolchain"
    "build:Maven clean verify -- compile, unit tests, package"
    "artefacts:Verify the build produced what it claims to have produced"
    "format:Evidence that Spotless, Checkstyle and SpotBugs inspected the code"
    "gates:JaCoCo coverage, ArchUnit and PIT mutation gates"
    "integration:Real-tool integration tests on Linux"
    "docs:Strict Sphinx build and the traceability report"
    "supplychain:SBOM generation and dependency vulnerability scan"
    "workflows:CI workflow definitions match the scripts they invoke; the flakiness policy"
)

# ----------------------------------------------------------------- plumbing --
MVN_OFFLINE=""
ONLY=""
CENSUS_ROOT=""
GATES_CENSUS_ROOT=""
GATES_PIT_ROOT=""
GATES_PIT_MODULES=""
GATES_WITHOUT_PIT=0
PIT_PIECE=""
# "" in every grading but a PIT piece's, where it is "piece" (--pit-piece).
PIT_MODE=""
# The tree whose target/ directories the gates stage's evidence census reads.
# ROOT in every real build; only --gates-census-root changes it.
EVIDENCE_ROOT="${ROOT}"
STAGE_RESULTS=()

usage() {
    cat <<USAGE
${SCRIPT_NAME} -- build and test CometGUI with project-local tools only.

Usage:
  bash scripts/build.sh [options]

Options:
  --offline        Pass -o to Maven and require .venv to exist already.  Only
                   works once a previous online run has populated
                   _build/m2repo; it resolves nothing from the network.
  --census-root DIR
                   Run ONLY the format stage's file-set census, against DIR
                   instead of the repository root, and exit.  DIR is a copy of
                   the tree (a sandbox), so modules with no target/ are skipped
                   rather than reported missing.  This exists so that
                   scripts/verify-quality-gates.sh can prove the census fails on
                   a damaged tree without damaging the working tree, and so that
                   there is exactly one implementation of the census.
  --gates-census-root DIR
                   Run ONLY the gates stage's evidence census -- the JaCoCo,
                   class-population and ArchUnit checks it makes before PIT --
                   against DIR's target/ directories, and exit.  Nothing is
                   built and PIT is not run, so this is never a build: it
                   refuses the repository itself, refuses every other option,
                   and never prints BUILD OK.  DIR must be a sandbox some other
                   command has already built; every product module with main
                   sources must have compiled classes there, and evidence older
                   than the sources beside it is reported STALE, so a sandbox
                   built incompletely or before a change cannot pass.  This
                   exists so that scripts/verify-test-gates.sh can prove the
                   census bites without running the whole build to reach it.
  --gates-pit-root DIR
                   Run ONLY the gates stage's mutation grading -- every
                   critical package on its own at >= 80% with TIMED_OUT
                   counted as detected and named (D-014, D-015), no mutations
                   a failure, the report and switch checks -- over the PIT
                   reports already in DIR's target/ directories, and exit.
                   PIT is not run and nothing is built.  The same refusals as
                   --gates-census-root: never the repository itself, never a
                   directory inside it outside _build/, no other option except
                   the one below, never BUILD OK.  A report older than its
                   module's sources or POM, or the parent POM, is STALE.  This
                   exists so that scripts/verify-test-gates.sh grades a
                   sandbox with the code a real build grades with.
  --gates-pit-modules M[,M]
                   Only with --gates-pit-root: grade these modules' reports and
                   no others.  A sandbox whose PIT ran over one module has no
                   report for the rest; without this every module that
                   switches the gate on must have one, as in a real build.
  --gates-without-pit
                   Only with --only gates: the pull-request GATE job's gates
                   stage.  The evidence census as always, then the mutation
                   checks that need every module compiled -- each
                   <targetClasses> entry has compiled code in a module that
                   switches the gate on, and every module holding
                   critical-package code switches it on -- but NOT PIT, which
                   the pull-request workflow runs as its own required checks,
                   one per piece (--pit-piece; PHASE-16 unit 7d round 3, the
                   owner's answer of 2026-11-30).  A plain
                   bash scripts/build.sh never takes this: it runs and grades
                   the whole PIT in its gates stage, as always.
  --pit-piece M[,M]
                   Run PIT over these product modules ALONE and grade them,
                   then exit: one piece of the pull-request workflow's PIT job.
                   Each must switch the mutation gate on.  The modules and
                   what they depend on are built and installed (tests and all)
                   into a repository of this run's own, _build/pit-piece-repo,
                   in front of ${M2REPO#"${ROOT}/"}, which is only read; then PIT
                   runs with -pl over the piece's modules only, by the POM's
                   targets, mutators, threshold and threads rule, and the
                   grading is this script's own -- every critical package the
                   piece compiles on its own at >= 80%, TIMED_OUT counted as
                   detected and named (D-014, D-015), MISSING, VACUOUS, EMPTY
                   and NO MUTATIONS failures -- and a report written by this
                   run in any module outside the piece is a failure.  Only
                   --offline may go with it.  Never BUILD OK.
  --only ID[,ID]   Run only the named stages, in the order listed below.  This
                   exists so that the CI step scripts in scripts/ci/ can invoke
                   THIS script rather than reimplementing a stage: the local
                   gate and the pull-request pipeline then cannot drift into
                   running different commands.  An unknown ID is a fatal error.
                   Stages are not independent -- "gates" reads what "build"
                   wrote -- so a selection that skips a producer only makes
                   sense inside one CI job on one checkout, which is how the
                   workflows use it.
  -h, --help       Show this message and exit.

Stages (in order):
$(for s in "${STAGES[@]}"; do printf '  %-12s %s\n' "${s%%:*}" "${s#*:}"; done)

What it guarantees:
  * Nothing is installed on the host.  tools/ holds the pinned JDK
    (Liberica ${EXPECTED_JAVA_VERSION}, which bundles JavaFX) and Maven
    ${EXPECTED_MAVEN_VERSION}; .venv/ holds the pinned Python tooling from
    requirements-dev.txt.  Both are bootstrapped if missing.
  * The Maven local repository is ${M2REPO#"${ROOT}/"}, never ~/.m2.
  * The final stage checks that the expected jars and test reports exist and
    are correct.  Exit code 0 is not evidence on its own.
USAGE
}

# Fingerprint of ~/.m2 so the last stage can prove this run did not write to it.
m2_state() {
    if [ -e "${HOME}/.m2" ]; then
        # GNU stat, else BSD stat (a macOS release runner, PHASE-16 unit 9).
        printf 'exists, mtime %s' "$(stat -c %Y "${HOME}/.m2" 2>/dev/null || stat -f %m "${HOME}/.m2")"
    else
        printf 'absent'
    fi
}

die() {
    printf '\nFATAL: %s\n' "$*" >&2
    exit 1
}

banner() {
    printf '\n===============================================================================\n'
    printf ' STAGE %d/%d  %-12s %s\n' "$1" "$2" "$3" "$4"
    printf '===============================================================================\n'
}

# ------------------------------------------------------------------ stages --

stage_toolchain() {
    if [ ! -f "${ROOT}/tools/env.sh" ]; then
        echo "tools/env.sh is missing; bootstrapping the toolchain into tools/ ..."
        bash "${ROOT}/scripts/feasibility/install-toolchain.sh"
    else
        echo "tools/env.sh present; not re-installing."
    fi
    [ -f "${ROOT}/tools/env.sh" ] || die "tools/env.sh still missing after bootstrap."

    # shellcheck disable=SC1091
    . "${ROOT}/tools/env.sh"

    command -v mvn >/dev/null || die "mvn is not on PATH after sourcing tools/env.sh."
    command -v java >/dev/null || die "java is not on PATH after sourcing tools/env.sh."

    echo
    mvn -v
    echo

    local mvn_version java_version
    mvn_version="$(mvn -v | awk '/^Apache Maven /{print $3}')"
    java_version="$(mvn -v | sed -n 's/^Java version: \([^,]*\),.*/\1/p')"

    [ "${mvn_version}" = "${EXPECTED_MAVEN_VERSION}" ] \
        || die "expected Apache Maven ${EXPECTED_MAVEN_VERSION}, got '${mvn_version}'."
    [ "${java_version}" = "${EXPECTED_JAVA_VERSION}" ] \
        || die "expected Java ${EXPECTED_JAVA_VERSION}, got '${java_version}'."

    # JavaFX must come from the JDK image, not from a Maven artefact.
    "${JAVA_HOME}/bin/java" --list-modules | grep -q '^javafx.controls@' \
        || die "the JDK at ${JAVA_HOME} does not bundle javafx.controls; the Full JDK is required."

    echo "OK: Maven ${mvn_version}, Java ${java_version}, JavaFX bundled in the JDK image."
}

stage_fontstack() {
    # The headless JavaFX test in cometgui-ui builds a real Scene, and the first
    # Node in a Scene initialises CSS, which calls Font.getDefault().  With no
    # freetype, no fontconfig and no font files that call fails with
    # "fontFactory is null" and the test dies before its first assertion.  This
    # host has none of them and nothing may be installed on it, so the stack is
    # fetched from the Debian archive by pinned SHA-256 and extracted into
    # tools/ (gitignored) -- see scripts/fetch-fontstack.sh, which is idempotent
    # and verifies rather than refetches when the files are already there.
    if [ -n "${MVN_OFFLINE}" ]; then
        echo "--offline: verifying the existing font stack rather than fetching."
        bash "${ROOT}/scripts/fetch-fontstack.sh" --verify
    else
        bash "${ROOT}/scripts/fetch-fontstack.sh"
    fi
}

stage_python() {
    if [ ! -d "${VENV}" ]; then
        [ -z "${MVN_OFFLINE}" ] || die ".venv is missing and --offline forbids creating it."
        echo ".venv is missing; creating it from requirements-dev.txt ..."
        local python=""
        python="$(host_python3)" || die "python3 is not available."
        "${python}" -m venv "${VENV}"
        venv_bin_on_windows
        "${VENV}/bin/pip" install --disable-pip-version-check --quiet \
            -r "${ROOT}/requirements-dev.txt"
    else
        echo ".venv present; not reinstalling (delete it to rebuild from requirements-dev.txt)."
    fi

    [ -x "${VENV}/bin/sphinx-build" ] \
        || die "${VENV}/bin/sphinx-build is missing; delete .venv and re-run to rebuild it."
    echo
    "${VENV}/bin/sphinx-build" --version
    echo "OK: documentation toolchain available in .venv (nothing installed on the host)."
}

# The host's Python 3, by running it: on a Windows runner's Git Bash python3
# is often absent while python is there, and either may be a Microsoft Store
# stub that exists and does not run (PHASE-16 unit 9; as
# scripts/ci/windows-percolator-verify.sh found).
host_python3() {
    local candidate
    for candidate in python3 python; do
        if command -v "${candidate}" > /dev/null 2>&1 \
            && "${candidate}" -c 'import sys; sys.exit(0 if sys.version_info >= (3, 9) else 1)' > /dev/null 2>&1; then
            command -v "${candidate}"
            return 0
        fi
    done
    return 1
}

# A Windows virtualenv keeps its programs in Scripts\, not bin/, and every
# script here names .venv/bin/<program>.  On Windows, .venv/bin is made a
# directory junction to .venv/Scripts (no privilege needed), so the same names
# reach the same programs; Git Bash finds <program>.exe for <program>.
venv_bin_on_windows() {
    case "$(uname -s)" in
        MINGW*|MSYS*|CYGWIN*) ;;
        *) return 0 ;;
    esac
    [ -d "${VENV}/Scripts" ] || die "the Windows virtualenv has no Scripts directory"
    [ -e "${VENV}/bin" ] || cmd //c mklink /J "$(cygpath -w "${VENV}/bin")" "$(cygpath -w "${VENV}/Scripts")" \
        || die "could not make the junction .venv\\bin -> .venv\\Scripts"
    [ -x "${VENV}/bin/python" ] || die ".venv/bin/python does not run through the junction"
}

stage_build() {
    # -B batch mode: no ANSI progress spam in logs.  The local repository is
    # forced here as well as in .mvn/maven.config, because this script must be
    # correct even if that file is ever lost.
    echo "+ mvn -B ${MVN_OFFLINE} -Dmaven.repo.local=${M2REPO} clean verify"
    echo
    mvn -B ${MVN_OFFLINE} -Dmaven.repo.local="${M2REPO}" clean verify
}

stage_artefacts() {
    local failures=0 module jar count

    echo "-- jars"
    for module in "${PRODUCT_MODULES[@]}"; do
        jar="$(find "${ROOT}/${module}/target" -maxdepth 1 -name '*.jar' -type f 2>/dev/null | head -1 || true)"
        if [ -z "${jar}" ]; then
            echo "   MISSING  ${module}/target/*.jar"
            failures=$((failures + 1))
            continue
        fi
        count="$("${JAVA_HOME}/bin/jar" --list --file "${jar}" | grep -c '\.class$' || true)"
        if [ "${count}" -eq 0 ]; then
            echo "   EMPTY    ${jar#"${ROOT}/"} (no class files)"
            failures=$((failures + 1))
        else
            printf '   ok       %-56s %s classes\n' "${jar#"${ROOT}/"}" "${count}"
        fi
    done

    echo "-- the one class with behaviour must really be in the domain jar"
    jar="$(find "${ROOT}/cometgui-domain/target" -maxdepth 1 -name '*.jar' -type f 2>/dev/null | head -1 || true)"
    if [ -n "${jar}" ] && "${JAVA_HOME}/bin/jar" --list --file "${jar}" \
            | grep -qx 'org/cometgui/domain/build/BuildIdentity.class'; then
        echo "   ok       org/cometgui/domain/build/BuildIdentity.class"
    else
        echo "   MISSING  org/cometgui/domain/build/BuildIdentity.class"
        failures=$((failures + 1))
    fi

    echo "-- surefire reports"
    local reports total=0 fails=0 errors=0 skipped=0 file tests
    # Only this reactor's modules.  A whole-tree find also picks up the
    # Phase 00 feasibility spikes under _build/, one of which is a deliberate
    # failing negative test, and would report it as a product test failure.
    local -a report_dirs=()
    local dir
    for module in "${PRODUCT_MODULES[@]}" cometgui-archtests; do
        dir="${ROOT}/${module}/target/surefire-reports"
        if [ -d "${dir}" ]; then
            report_dirs+=("${dir}")
        fi
    done
    reports=()
    if [ "${#report_dirs[@]}" -gt 0 ]; then
        mapfile -t reports < <(find "${report_dirs[@]}" -name 'TEST-*.xml' -type f | sort)
    fi
    [ "${#reports[@]}" -gt 0 ] || { echo "   NO TEST REPORTS AT ALL"; failures=$((failures + 1)); }
    for file in "${reports[@]:-}"; do
        [ -n "${file}" ] || continue
        tests=$(sed -n 's/.*<testsuite [^>]*tests="\([0-9]*\)".*/\1/p' "${file}" | head -1)
        total=$((total + ${tests:-0}))
        fails=$((fails + $(sed -n 's/.*<testsuite [^>]*failures="\([0-9]*\)".*/\1/p' "${file}" | head -1)))
        errors=$((errors + $(sed -n 's/.*<testsuite [^>]*errors="\([0-9]*\)".*/\1/p' "${file}" | head -1)))
        skipped=$((skipped + $(sed -n 's/.*<testsuite [^>]*skipped="\([0-9]*\)".*/\1/p' "${file}" | head -1)))
    done
    printf '   %d report file(s): tests=%d failures=%d errors=%d skipped=%d\n' \
        "${#reports[@]}" "${total}" "${fails}" "${errors}" "${skipped}"
    [ "${total}" -gt 0 ] || { echo "   ZERO TESTS RAN"; failures=$((failures + 1)); }
    [ "${fails}" -eq 0 ] || { echo "   TEST FAILURES REPORTED"; failures=$((failures + 1)); }
    [ "${errors}" -eq 0 ] || { echo "   TEST ERRORS REPORTED"; failures=$((failures + 1)); }

    echo "-- this build must not have written to ~/.m2"
    local m2_after
    m2_after="$(m2_state)"
    if [ "${m2_after}" != "${M2_STATE_BEFORE}" ]; then
        echo "   CHANGED  ${HOME}/.m2 went from '${M2_STATE_BEFORE}' to '${m2_after}'."
        echo "            Something in this build resolved outside _build/m2repo."
        failures=$((failures + 1))
    else
        echo "   ok       ${HOME}/.m2: ${m2_after} (unchanged since this run started)"
    fi

    [ "${failures}" -eq 0 ] || die "${failures} artefact check(s) failed. Exit code 0 would have lied."
    echo "OK: every expected artefact exists and every test report is clean."
}


# Every .java file under a module's main and test source roots.  This is the
# denominator for "did the analyser really look at everything?".
count_java_sources() {
    local module="$1" total=0 root
    for root in "${ROOT}/${module}/src/main/java" "${ROOT}/${module}/src/test/java"; do
        [ -d "${root}" ] || continue
        total=$(( total + $(find "${root}" -name '*.java' -type f | wc -l) ))
    done
    printf '%s' "${total}"
}

# Every compiled class under a module's main and test output directories.
# Written as a loop rather than `find dirA dirB | grep -q .`: with pipefail, a
# find over a directory that does not exist returns non-zero even when the other
# directory matched, which silently reported eight modules as having no classes
# and skipped their SpotBugs evidence check entirely.
count_class_files() {
    local module="$1" total=0 dir
    for dir in "${ROOT}/${module}/target/classes" "${ROOT}/${module}/target/test-classes"; do
        [ -d "${dir}" ] || continue
        total=$(( total + $(find "${dir}" -name '*.class' -type f | wc -l) ))
    done
    printf '%s' "${total}"
}

# Count occurrences (not lines) of a fixed string in a file.  Zero matches is a
# legitimate answer here (no violations), so the non-zero grep exit that
# pipefail would otherwise turn into a script abort is absorbed.
count_occurrences() {
    local count
    count="$(grep -o -- "$2" "$1" 2>/dev/null | wc -l)" || count=0
    printf '%s' "${count}"
}

# ------------------------------------------------------- the file census --
#
# PHASE 02 SPLIT EACH OF SPOTLESS AND CHECKSTYLE INTO TWO FILE SETS.  A file is
# DERIVED if and only if its path contains a `/derived/` segment: it is reused
# from Noble-Lab/CasanovoGUI, it keeps upstream's notices (D-001 obligation 2,
# R-SEC-01), and it therefore carries a different licence header from every
# other file.  The ordinary Spotless and Checkstyle executions exclude those
# paths; a second execution of each covers exactly them, with its own header
# and, for Checkstyle, its own rule set.
#
# EXCLUDING A FILE FROM A GATE IS ONLY LEGITIMATE WHILE SOMETHING ELSE COVERS
# IT, so the census below proves, on every build, that:
#
#   1. the two sets together are EXACTLY the .java files on disk.  This is the
#      hole that matters: a file excluded from set 1 whose path set 2's include
#      pattern does not match would be checked by nothing at all, and the build
#      would stay green and say so;
#   2. the two sets are DISJOINT.  A file in both would be graded against two
#      different licence headers and could pass neither, but the failure must be
#      loud and named rather than mysterious;
#   3. config/checkstyle/checkstyle-derived.xml remains a SUPERSET of
#      config/checkstyle/checkstyle.xml.  Two rule sets that must stay in step
#      drift, and a derived file held to a shorter list of rules than every
#      other file is a weakened gate however green the build is.
#
# The check lives here, not only in scripts/verify-quality-gates.sh, because it
# is free, needs no Maven run, and catches drift on the build that introduces it
# rather than on the next full negative-control run.  verify-quality-gates.sh
# proves it fails, by calling this script with --census-root against a sandbox
# it has damaged.

# The files one Spotless index certifies, as module-relative paths.  Line 1 is
# the formatter's state hash; every line after it is "<path> <ISO timestamp>".
# A missing index is an empty set here; whether that is allowed is the caller's
# judgement, not this function's.
spotless_index_files() {
    [ -f "$1" ] || return 0
    tail -n +2 -- "$1" | sed 's/[[:space:]][^[:space:]]*$//'
}

# The files one Checkstyle result names, as module-relative paths.
checkstyle_result_files() {
    local result="$1" module_dir="$2"
    [ -f "${result}" ] || return 0
    grep -o '<file name="[^"]*"' -- "${result}" \
        | sed 's/^<file name="//; s/"$//' \
        | sed "s|^${module_dir}/||"
}

# Every .java file under a module's source roots, as module-relative paths.
java_sources_of() {
    local root="$1" module="$2" dir
    for dir in src/main/java src/test/java; do
        [ -d "${root}/${module}/${dir}" ] || continue
        ( cd "${root}/${module}" && find "${dir}" -name '*.java' -type f )
    done
}

# The module names one Checkstyle rule set contains, sorted and deduplicated.
checkstyle_modules_of() {
    grep -o '<module name="[A-Za-z]*"' -- "$1" | sed 's/.*name="//; s/"//' | sort -u
}

# Compare one tool's two file sets for one module against what is on disk.
# Prints its verdict; returns the number of failures found.
census_sets() {
    local tool="$1" module="$2" disk="$3" ordinary="$4" derived="$5" union="$6"
    local failures=0 n_disk n_ord n_der overlap unchecked phantom
    n_disk="$(wc -l < "${disk}")"
    n_ord="$(wc -l < "${ordinary}")"
    n_der="$(wc -l < "${derived}")"
    sort -u "${ordinary}" "${derived}" >"${union}"

    overlap="$(comm -12 "${ordinary}" "${derived}" | tr '\n' ' ')"
    if [ -n "${overlap% }" ]; then
        echo "   OVERLAP  ${module}: ${tool} put the same file in BOTH file sets: ${overlap}"
        echo "            One file cannot satisfy two different licence headers.  The exclusion"
        echo "            in one set and the include pattern in the other have stopped agreeing."
        failures=$((failures + 1))
    fi

    unchecked="$(comm -23 "${disk}" "${union}" | tr '\n' ' ')"
    if [ -n "${unchecked% }" ]; then
        echo "   UNCHECKED ${module}: ${tool} inspected NEITHER file set for: ${unchecked}"
        echo "            A file excluded from the ordinary set whose path the derived set's"
        echo "            include pattern does not match is checked by nothing at all, and the"
        echo "            build stays green.  That is the hole this census exists to close."
        failures=$((failures + 1))
    fi

    phantom="$(comm -13 "${disk}" "${union}" | tr '\n' ' ')"
    if [ -n "${phantom% }" ]; then
        echo "   PHANTOM  ${module}: ${tool} reported file(s) that are not on disk: ${phantom}"
        echo "            Stale output from an earlier tree; the evidence is not this build's."
        failures=$((failures + 1))
    fi

    if [ $(( n_ord + n_der )) -ne "${n_disk}" ]; then
        printf '   MISMATCH %s: %d .java source(s) on disk, %d ordinary + %d derived = %d seen by %s\n' \
            "${module}" "${n_disk}" "${n_ord}" "${n_der}" "$(( n_ord + n_der ))" "${tool}"
        failures=$((failures + 1))
    fi

    if [ "${failures}" -eq 0 ]; then
        printf '   ok       %-28s %-10s %2d ordinary + %2d derived = %2d file(s) on disk\n' \
            "${module}" "${tool}" "${n_ord}" "${n_der}" "${n_disk}"
    fi
    return "${failures}"
}

# The whole census.  <root> is the tree to inspect and <strict> is 1 for the
# real build (every module must have produced evidence) and 0 for a sandbox,
# where only the modules that were actually built have a target/.
# Sets CENSUS_SPOTLESS_TOTAL and CENSUS_CHECKSTYLE_TOTAL; returns the failure
# count rather than dying, so the caller decides what a failure means.
CENSUS_SPOTLESS_TOTAL=0
CENSUS_CHECKSTYLE_TOTAL=0
format_census() {
    local root="$1" strict="$2"
    local failures=0 rc module tmp dropped errors main_cfg derived_cfg
    CENSUS_SPOTLESS_TOTAL=0
    CENSUS_CHECKSTYLE_TOTAL=0
    tmp="$(mktemp -d)"

    echo "-- Checkstyle rule sets: checkstyle-derived.xml must stay a superset of checkstyle.xml"
    main_cfg="${root}/config/checkstyle/checkstyle.xml"
    derived_cfg="${root}/config/checkstyle/checkstyle-derived.xml"
    if [ ! -f "${main_cfg}" ] || [ ! -f "${derived_cfg}" ]; then
        echo "   MISSING  config/checkstyle/checkstyle.xml or checkstyle-derived.xml under ${root}"
        failures=$((failures + 1))
    else
        checkstyle_modules_of "${main_cfg}" >"${tmp}/cs-ordinary"
        checkstyle_modules_of "${derived_cfg}" >"${tmp}/cs-derived"
        dropped="$(comm -23 "${tmp}/cs-ordinary" "${tmp}/cs-derived" | tr '\n' ' ')"
        if [ -n "${dropped% }" ]; then
            echo "   DRIFT    checkstyle-derived.xml no longer contains: ${dropped}"
            echo "            Derived files would be held to a SHORTER list of rules than every"
            echo "            other file in the repository.  Put the module back; removing one to"
            echo "            make a derived file pass is a weakening of a gate."
            failures=$((failures + 1))
        else
            printf '   ok       %d module(s) in checkstyle.xml, every one present in checkstyle-derived.xml (%d there)\n' \
                "$(wc -l < "${tmp}/cs-ordinary")" "$(wc -l < "${tmp}/cs-derived")"
        fi
    fi

    echo "-- Spotless: target/spotless-index plus target/spotless-index-derived, exhaustive and disjoint"
    for module in "${PRODUCT_MODULES[@]}" cometgui-archtests; do
        [ -d "${root}/${module}" ] || continue
        if [ "${strict}" -eq 0 ] && [ ! -f "${root}/${module}/target/spotless-index" ]; then
            printf '   skip     %-28s not built in this tree\n' "${module}"
            continue
        fi
        if [ ! -f "${root}/${module}/target/spotless-index" ]; then
            echo "   MISSING  ${module}/target/spotless-index (did spotless:check run?)"
            failures=$((failures + 1))
            continue
        fi
        java_sources_of "${root}" "${module}" | sort >"${tmp}/disk"
        spotless_index_files "${root}/${module}/target/spotless-index" | sort >"${tmp}/ord"
        spotless_index_files "${root}/${module}/target/spotless-index-derived" | sort >"${tmp}/der"
        rc=0
        census_sets "Spotless" "${module}" "${tmp}/disk" "${tmp}/ord" "${tmp}/der" "${tmp}/union" || rc=$?
        failures=$((failures + rc))
        [ "${rc}" -ne 0 ] || CENSUS_SPOTLESS_TOTAL=$(( CENSUS_SPOTLESS_TOTAL + $(wc -l < "${tmp}/union") ))
    done

    echo "-- Checkstyle: target/checkstyle-result.xml plus target/checkstyle-result-derived.xml"
    for module in "${PRODUCT_MODULES[@]}" cometgui-archtests; do
        [ -d "${root}/${module}" ] || continue
        if [ "${strict}" -eq 0 ] && [ ! -f "${root}/${module}/target/checkstyle-result.xml" ]; then
            printf '   skip     %-28s not built in this tree\n' "${module}"
            continue
        fi
        if [ ! -f "${root}/${module}/target/checkstyle-result.xml" ]; then
            echo "   MISSING  ${module}/target/checkstyle-result.xml (did checkstyle:check run?)"
            failures=$((failures + 1))
            continue
        fi
        java_sources_of "${root}" "${module}" | sort >"${tmp}/disk"
        checkstyle_result_files "${root}/${module}/target/checkstyle-result.xml" \
            "${root}/${module}" | sort >"${tmp}/ord"
        checkstyle_result_files "${root}/${module}/target/checkstyle-result-derived.xml" \
            "${root}/${module}" | sort >"${tmp}/der"
        rc=0
        census_sets "Checkstyle" "${module}" "${tmp}/disk" "${tmp}/ord" "${tmp}/der" "${tmp}/union" || rc=$?
        failures=$((failures + rc))
        # A violation recorded in a result file of a build that passed means the
        # plugin reported it and nothing acted on it.
        errors=$(( $(count_occurrences "${root}/${module}/target/checkstyle-result.xml" '<error ') \
                 + $(count_occurrences "${root}/${module}/target/checkstyle-result-derived.xml" '<error ') ))
        if [ "${errors}" -ne 0 ]; then
            echo "   VIOLATIONS ${module}: ${errors} Checkstyle error(s) in a build that passed"
            failures=$((failures + 1))
            rc=1
        fi
        [ "${rc}" -ne 0 ] || CENSUS_CHECKSTYLE_TOTAL=$(( CENSUS_CHECKSTYLE_TOTAL + $(wc -l < "${tmp}/union") ))
    done

    rm -rf "${tmp}"
    return "${failures}"
}

stage_format() {
    # Spotless, Checkstyle and SpotBugs all run inside `mvn verify`, which the
    # build stage above already ran: Spotless and Checkstyle bound to validate,
    # SpotBugs to verify (see the parent POM).  This stage deliberately does NOT
    # re-run them.  It reads what they left behind in each module's target/ and
    # checks they really inspected this tree, because a static-analysis plugin
    # that is silently misconfigured exits 0 having analysed nothing, and the
    # build would be just as green.
    local failures=0 module expected
    local xml compiled
    local classes missing bugs
    local total_spotless=0 total_checkstyle=0 total_classes=0

    # google-java-format reads jdk.compiler internals.  Without these exports
    # Spotless forces the packages open itself through sun.misc.Unsafe, which is
    # terminally deprecated and will be removed; the build would still pass
    # today and break on a later JDK for a reason nobody would connect to the
    # formatter.  .mvn/jvm.config holds nothing else and cannot hold a comment:
    # Maven 3.9 splits it on whitespace and hands every token to the JVM, so a
    # "#" line becomes an unloadable main class.
    echo "-- .mvn/jvm.config exports the jdk.compiler packages google-java-format needs"
    local pkg missing_exports=0
    for pkg in api file parser tree util; do
        if ! grep -q -- "--add-exports jdk.compiler/com.sun.tools.javac.${pkg}=ALL-UNNAMED" \
                "${ROOT}/.mvn/jvm.config" 2>/dev/null; then
            echo "   MISSING  add-exports for com.sun.tools.javac.${pkg}"
            missing_exports=$((missing_exports + 1))
        fi
    done
    if [ "${missing_exports}" -eq 0 ]; then
        echo "   ok       all five exports present"
    else
        failures=$((failures + missing_exports))
    fi

    local census_failures=0
    format_census "${ROOT}" 1 || census_failures=$?
    failures=$(( failures + census_failures ))
    total_spotless="${CENSUS_SPOTLESS_TOTAL}"
    total_checkstyle="${CENSUS_CHECKSTYLE_TOTAL}"

    echo "-- SpotBugs: target/spotbugsXml.xml reports how many classes it read"
    for module in "${PRODUCT_MODULES[@]}" cometgui-archtests; do
        # A module that compiles to no class file at all gives SpotBugs nothing
        # to do; that is reported, not silently counted as a pass.
        compiled="$(count_class_files "${module}")"
        if [ "${compiled}" -eq 0 ]; then
            printf '   skip     %-28s no compiled classes to analyse\n' "${module}"
            continue
        fi
        xml="${ROOT}/${module}/target/spotbugsXml.xml"
        if [ ! -f "${xml}" ]; then
            echo "   MISSING  ${module}/target/spotbugsXml.xml, but the module has classes"
            failures=$((failures + 1))
            continue
        fi
        classes="$(sed -n "s/.*total_classes='\([0-9]*\)'.*/\1/p" "${xml}" | head -1)"
        missing="$(sed -n "s/.*missingClasses='\([0-9]*\)'.*/\1/p" "${xml}" | head -1)"
        errors="$(sed -n "s/.*<Errors[^>]*errors='\([0-9]*\)'.*/\1/p" "${xml}" | head -1)"
        bugs="$(count_occurrences "${xml}" '<BugInstance ')"
        if [ -z "${classes}" ] || [ "${classes}" -eq 0 ]; then
            echo "   VACUOUS  ${module}: SpotBugs analysed 0 classes. Java ${EXPECTED_JAVA_VERSION}"
            echo "            emits class file major version 69; an analyser that cannot read it"
            echo "            reports nothing and exits 0.  Do NOT lower maven.compiler.release."
            failures=$((failures + 1))
        elif [ "${missing:-0}" -ne 0 ] || [ "${errors:-0}" -ne 0 ]; then
            echo "   ERRORS   ${module}: missingClasses=${missing} errors=${errors} in the SpotBugs run"
            failures=$((failures + 1))
        elif [ "${bugs}" -ne 0 ]; then
            echo "   BUGS     ${module}: ${bugs} SpotBugs finding(s) in a build that passed"
            failures=$((failures + 1))
        else
            printf '   ok       %-28s %2d class(es) analysed, 0 findings\n' "${module}" "${classes}"
            total_classes=$((total_classes + classes))
        fi
    done

    [ "${total_spotless}" -gt 0 ] || { echo "   SPOTLESS FORMATTED NOTHING"; failures=$((failures + 1)); }
    [ "${total_checkstyle}" -gt 0 ] || { echo "   CHECKSTYLE CHECKED NOTHING"; failures=$((failures + 1)); }
    [ "${total_classes}" -gt 0 ] || { echo "   SPOTBUGS ANALYSED NOTHING"; failures=$((failures + 1)); }

    [ "${failures}" -eq 0 ] || die "${failures} quality-gate evidence check(s) failed."
    printf 'OK: Spotless %d file(s), Checkstyle %d file(s), SpotBugs %d class(es).\n' \
        "${total_spotless}" "${total_checkstyle}" "${total_classes}"
    echo "    The gates themselves are proved to fail on the defects they catch by"
    echo "    bash scripts/verify-quality-gates.sh (run separately: it rebuilds a"
    echo "    deliberately damaged copy of the tree under _build/)."
}

# The report-level counters of a JaCoCo XML report are the last <counter/>
# element of each type in the document, after the last </package>.  Taking the
# last match is exact rather than a heuristic, and it avoids parsing XML in
# bash.  Prints "<covered> <missed>", or nothing if the counter is absent --
# which is the normal case for a module whose only classes are package-info,
# since those carry no lines and no branches at all.
jacoco_counter() {
    local file="$1" type="$2" match
    match="$(grep -o "<counter type=\"${type}\" missed=\"[0-9]*\" covered=\"[0-9]*\"/>" \
        "${file}" 2>/dev/null | tail -1)" || true
    [ -n "${match}" ] || return 0
    printf '%s %s\n' \
        "$(printf '%s' "${match}" | sed 's/.*covered="\([0-9]*\)".*/\1/')" \
        "$(printf '%s' "${match}" | sed 's/.*missed="\([0-9]*\)".*/\1/')"
}

# Percentage to one decimal place, without bc (which this host does not have).
percent_of() {
    local covered="$1" total="$2"
    [ "${total}" -gt 0 ] || { printf 'n/a'; return 0; }
    printf '%d.%d%%' $(( covered * 100 / total )) $(( covered * 1000 / total % 10 ))
}

# Class files a module actually compiled, excluding package-info: a package-info
# class has no methods, no lines and no branches, so a module that has only
# those has nothing for a coverage or mutation gate to measure.  Prints paths
# relative to target/classes.
real_classes_of() {
    local module="$1" dir="${EVIDENCE_ROOT}/$1/target/classes"
    [ -d "${dir}" ] || return 0
    ( cd "${dir}" && find . -name '*.class' -type f ! -name 'package-info.class' \
        | sed 's|^\./||' | sort )
}

# Top-level classes a module compiled, fully qualified.  Inner classes are
# dropped on both sides of the census below, because JaCoCo and PIT each report
# them under their own names and comparing them would make the check fire on a
# naming artefact rather than on a missing class.  Sorted AFTER the path is
# turned into a dotted name: '/' and '.' do not sort alike, so sorting the paths
# would hand comm two differently ordered lists and invent differences.
compiled_class_names_of() {
    real_classes_of "$1" | grep -v '[$]' | sed 's|[.]class$||; s|/|.|g' | LC_ALL=C sort
}

# The classes a module's JaCoCo report actually scored, fully qualified.
jacoco_class_names_of() {
    local xml="$1"
    [ -f "${xml}" ] || return 0
    grep -o '<class name="[^"]*"' "${xml}" 2>/dev/null \
        | sed 's/.*name="//; s/"$//; s|/|.|g' | grep -v '[$]' | LC_ALL=C sort -u
}

# The classes PIT mutated, fully qualified, with inner classes folded into the
# outer class they belong to.
pit_class_names_of() {
    local xml="$1"
    [ -f "${xml}" ] || return 0
    grep -o '<mutatedClass>[^<]*</mutatedClass>' "${xml}" 2>/dev/null \
        | sed 's|</\?mutatedClass>||g; s/[$].*//' | LC_ALL=C sort -u
}

# True when a module's POM opts into one of the gate switches.
module_opts_in() {
    local module="$1" property="$2"
    grep -qF "<${property}>false</${property}>" "${EVIDENCE_ROOT}/${module}/pom.xml" 2>/dev/null
}

# The package prefixes the coverage gate covers, from the specification's
# sentence "core domain, parameter and provenance logic" -- and, since the
# owner's D-017 (2026-11-12, option A), the workflow engine and the results
# model, which are core domain logic held to the same 90% line / 85% branch.
# They are named here and not derived from the POMs on purpose: this check
# exists to catch a POM whose switch was turned off, so it must not read its
# answer from the POMs.
readonly COVERAGE_GATED_PREFIXES=(
    org/cometgui/domain
    org/cometgui/params
    org/cometgui/provenance
    org/cometgui/results
    org/cometgui/workflow
)

stage_gates() {
    # Everything the main build already ran is READ here, not re-run: JaCoCo's
    # agent, report and two check executions are bound into `mvn verify`, and
    # the ArchUnit rules are ordinary tests in cometgui-archtests.  What this
    # stage adds is the evidence that they were not vacuous -- JaCoCo passes a
    # module with no execution data, ArchUnit passes every rule when its import
    # comes back empty, and both exit 0 while proving nothing.  PIT is the one
    # gate that is genuinely run here, because it is deliberately not part of
    # `mvn verify`.
    local failures=0 module class_file prefix hit

    gates_evidence_census
    if [ "${GATES_WITHOUT_PIT}" -eq 1 ]; then
        gates_mutation_reactor
    else
        stage_gates_pit
    fi
}

# The evidence half of stage_gates: everything the gates stage READS, before it
# runs PIT.  It is a function of its own for one reason: so that
# --gates-census-root can run exactly this code -- not a copy of it -- against a
# sandbox, which is how scripts/verify-test-gates.sh proves that the census
# rejects a module with no jacoco.xml and a class missing from one without
# rebuilding the whole reactor twice to get here.  It reads every module under
# EVIDENCE_ROOT, which is ROOT in every real build, and adds what it finds wrong
# to the caller's `failures` (bash's dynamic scope: the caller declares it).
gates_evidence_census() {
    local module

    echo "-- JaCoCo: what was measured, per module"
    local xml covered missed line_pair branch_pair gated real_count measured=0
    for module in "${PRODUCT_MODULES[@]}"; do
        real_count="$(real_classes_of "${module}" | wc -l)"
        xml="${EVIDENCE_ROOT}/${module}/target/site/jacoco/jacoco.xml"
        gated="no gate"
        module_opts_in "${module}" "cometgui.coverage.core.skip" \
            && gated="core >=90% line >=85% branch"
        module_opts_in "${module}" "cometgui.coverage.viewmodel.skip" \
            && gated="view-model >=80% line"

        if [ ! -f "${xml}" ]; then
            if [ "${real_count}" -eq 0 ]; then
                printf '   inert    %-28s no classes with code yet   [%s]\n' "${module}" "${gated}"
            else
                echo "   MISSING  ${module}: ${real_count} class(es) with code but no jacoco.xml;"
                echo "            the coverage agent did not run, so nothing was measured."
                failures=$((failures + 1))
            fi
            continue
        fi

        line_pair="$(jacoco_counter "${xml}" LINE)"
        branch_pair="$(jacoco_counter "${xml}" BRANCH)"
        if [ -z "${line_pair}" ]; then
            printf '   inert    %-28s report has no LINE counter [%s]\n' "${module}" "${gated}"
            continue
        fi
        covered="${line_pair% *}"
        missed="${line_pair#* }"
        local lines=$(( covered + missed ))
        printf '   ok       %-28s line %s (%s/%s)' \
            "${module}" "$(percent_of "${covered}" "${lines}")" "${covered}" "${lines}"
        if [ -n "${branch_pair}" ]; then
            local branch_covered="${branch_pair% *}"
            local branch_missed="${branch_pair#* }"
            local branches=$(( branch_covered + branch_missed ))
            printf '  branch %s (%s/%s)' \
                "$(percent_of "${branch_covered}" "${branches}")" \
                "${branch_covered}" "${branches}"
        fi
        printf '  [%s]\n' "${gated}"
        measured=$(( measured + lines ))
    done
    [ "${measured}" -gt 0 ] \
        || { echo "   JACOCO MEASURED NO LINES AT ALL IN ANY MODULE"; failures=$((failures + 1)); }

    echo "-- JaCoCo: every compiled class reached the coverage sample"
    # THE POPULATION, NOT THE SCORE.  A coverage rule reports "All coverage
    # checks have been met" over whatever is in its sample.  A class whose test
    # does not compile, or which one command line quietly scoped out, is often
    # absent from the report altogether -- and an absent class does not drag an
    # average down, it silently leaves the sample.  The result is a real
    # measurement over an incomplete population: the only defect shape this
    # project has found that RE-RUNNING THE GATE CANNOT CATCH, because re-running
    # reproduces the same clean figure.  Only auditing that the sample was whole
    # catches it.
    #
    # Not hypothetical.  On 2026-08-31, in a tree where five units were landing
    # at once, cometgui-provenance compiled 37 classes and jacoco.xml held 36:
    # ManifestReader was carrying 79 NO_COVERAGE mutations while the build
    # reported that every coverage check had been met.  The statement was true
    # of the sample and false of the code.
    #
    # The module-level case above -- classes compiled, no jacoco.xml at all --
    # was already checked.  This is the per-CLASS case, one line further down the
    # same failure, and it is the one that bites when a single test is excluded.
    local absent census_total
    for module in "${PRODUCT_MODULES[@]}"; do
        xml="${EVIDENCE_ROOT}/${module}/target/site/jacoco/jacoco.xml"
        [ -f "${xml}" ] || continue
        census_total="$(compiled_class_names_of "${module}" | wc -l)"
        [ "${census_total}" -gt 0 ] || continue
        absent="$(comm -23 \
            <(compiled_class_names_of "${module}") \
            <(jacoco_class_names_of "${xml}"))"
        if [ -n "${absent}" ]; then
            echo "   ABSENT   ${module}: compiled, but missing from jacoco.xml:"
            printf '%s\n' "${absent}" | sed 's/^/              /'
            echo "            This module's coverage figure is a real measurement"
            echo "            over an incomplete population. Do not read it."
            failures=$((failures + 1))
        else
            printf '   ok       %-28s %s compiled class(es), all %s in the sample\n' \
                "${module}" "${census_total}" "${census_total}"
        fi
    done

    echo "-- PIT: compiled classes carrying no mutations (a prompt, never a failure)"
    # DELIBERATELY NOT AN ASSERTION.  An interface, an enum of constants, an
    # exception with only a constructor or a record with no branches legitimately
    # yields no mutations, so a rule here would fail honest code and would be
    # weakened within a week.  It is printed for a person to judge instead.
    local pit_xml unmutated
    for module in "${PRODUCT_MODULES[@]}"; do
        pit_xml="${EVIDENCE_ROOT}/${module}/target/pit-reports/mutations.xml"
        [ -f "${pit_xml}" ] || continue
        unmutated="$(comm -23 \
            <(compiled_class_names_of "${module}") \
            <(pit_class_names_of "${pit_xml}"))"
        if [ -n "${unmutated}" ]; then
            printf '   note     %-28s no PIT mutations; judge, do not assume:\n' "${module}"
            printf '%s\n' "${unmutated}" | sed 's/^/              /'
        fi
    done

    echo "-- JaCoCo: a module holding gated code must have its gate switched on"
    local class_file prefix hit coverage_drift=0
    for module in "${PRODUCT_MODULES[@]}"; do
        module_opts_in "${module}" "cometgui.coverage.core.skip" && continue
        hit=""
        while IFS= read -r class_file; do
            [ -n "${class_file}" ] || continue
            for prefix in "${COVERAGE_GATED_PREFIXES[@]}"; do
                case "${class_file}" in
                    "${prefix}"/*) hit="${class_file}" ;;
                esac
            done
        done < <(real_classes_of "${module}")
        if [ -n "${hit}" ]; then
            echo "   OFF      ${module} compiles ${hit}, which the specification gates at"
            echo "            90% line / 85% branch, but its POM does not set"
            echo "            <cometgui.coverage.core.skip>false</cometgui.coverage.core.skip>."
            coverage_drift=$((coverage_drift + 1))
        fi
    done
    failures=$(( failures + coverage_drift ))
    if [ "${coverage_drift}" -eq 0 ]; then
        echo "   ok       every module with gated code has its coverage gate on"
    fi

    echo "-- ArchUnit: the class import the rules were actually checked against"
    local census="${EVIDENCE_ROOT}/cometgui-archtests/target/archunit-import.txt"
    if [ ! -f "${census}" ]; then
        echo "   MISSING  cometgui-archtests/target/archunit-import.txt."
        echo "            ClassImportCensusTest did not run, so no rule in that module is"
        echo "            known to have had anything to check."
        failures=$((failures + 1))
    else
        local imported empty_modules=0 name count
        imported="$(sed -n 's/^imported-classes \([0-9]*\)$/\1/p' "${census}")"
        if [ -z "${imported}" ] || [ "${imported}" -eq 0 ]; then
            echo "   VACUOUS  ArchUnit imported ${imported:-no} classes. Every noClasses() rule in"
            echo "            cometgui-archtests passes when the import is empty."
            failures=$((failures + 1))
        else
            printf '   ok       %d classes imported from org.cometgui\n' "${imported}"
        fi
        while read -r name count; do
            case "${name}" in
                imported-classes|"") continue ;;
            esac
            if [ "${count}" -eq 0 ]; then
                echo "   EMPTY    no classes imported from ${name}; that module is missing from"
                echo "            the cometgui-archtests class path and its rules check nothing."
                empty_modules=$((empty_modules + 1))
            else
                printf '            %-34s %3d class(es)\n' "${name}" "${count}"
            fi
        done < "${census}"
        failures=$(( failures + empty_modules ))
    fi

    local arch_report="${EVIDENCE_ROOT}/cometgui-archtests/target/surefire-reports/TEST-org.cometgui.archtests.LayeringRulesTest.xml"
    if [ -f "${arch_report}" ]; then
        local arch_tests arch_fail arch_err
        arch_tests="$(sed -n 's/.*<testsuite [^>]*tests="\([0-9]*\)".*/\1/p' "${arch_report}" | head -1)"
        arch_fail="$(sed -n 's/.*<testsuite [^>]*failures="\([0-9]*\)".*/\1/p' "${arch_report}" | head -1)"
        arch_err="$(sed -n 's/.*<testsuite [^>]*errors="\([0-9]*\)".*/\1/p' "${arch_report}" | head -1)"
        if [ "${arch_tests:-0}" -lt 1 ] || [ "${arch_fail:-1}" -ne 0 ] || [ "${arch_err:-1}" -ne 0 ]; then
            echo "   BAD      LayeringRulesTest: tests=${arch_tests} failures=${arch_fail} errors=${arch_err}"
            failures=$((failures + 1))
        else
            printf '   ok       %d architecture rule(s) checked, 0 failures\n' "${arch_tests}"
        fi
    else
        echo "   MISSING  no surefire report for LayeringRulesTest; the rules did not run."
        failures=$((failures + 1))
    fi
}

# The PIT half of stage_gates, which runs PIT over the tree the build stage
# produced and then grades it, and the stage's verdict.  Never reached from
# --gates-census-root or --gates-pit-root.  Like the census above, it adds to
# the caller's `failures`.
stage_gates_pit() {
    echo "-- PIT: mutation testing over the critical packages (R-TEST-02, >= 80% in each; D-014, D-015)"
    # Not part of `mvn verify` on purpose (see the pitest block in pom.xml), so
    # it is run here, against the classes the build stage already produced.  The
    # test-compile prefix is needed rather than the bare goal: a goal-only
    # invocation cannot resolve reactor dependencies to their target/classes and
    # fails on the first module that has a sibling dependency.
    # PIT is the largest single cost in this script.  Scale it to the machine:
    # half the cores, capped at 16, FLOORED AT 4 so this can never be slower
    # than the committed default on a small CI runner.  Wall clock only -- the
    # mutants, the survivors and the 80% threshold are unaffected.
    local pit_threads
    pit_threads="$(pit_threads_rule)"
    echo "+ mvn -B ${MVN_OFFLINE} -Dmaven.repo.local=${M2REPO} -Dcometgui.pit.threads=${pit_threads} test-compile org.pitest:pitest-maven:mutationCoverage"
    mvn -B ${MVN_OFFLINE} -Dmaven.repo.local="${M2REPO}" \
        -Dcometgui.pit.threads="${pit_threads}" \
        test-compile org.pitest:pitest-maven:mutationCoverage > "${ROOT}/_build/pitest.log" 2>&1 \
        || { sed -n '/ERROR/p' "${ROOT}/_build/pitest.log" | head -20; \
             die "PIT failed. Full log: _build/pitest.log"; }
    echo "   full PIT output: _build/pitest.log"

    gates_mutation_grading

    [ "${failures}" -eq 0 ] || die "${failures} test-gate evidence check(s) failed."
    echo "OK: coverage measured and gated, architecture rules checked against a real import,"
    echo "    every critical package at or above the R-TEST-02 mutation threshold."
    echo "    The gates themselves are proved to fail on the defects they catch by"
    echo "    bash scripts/verify-test-gates.sh (run separately: it builds a"
    echo "    deliberately damaged copy of the tree under _build/)."
}

# pit_threads_rule -- prints the PIT thread count after a line saying how it
# was reached: half the cores, capped at 16, floored at 4.  One rule for the
# whole PIT of a build and for a pull-request PIT piece (--pit-piece).  The
# explanation goes to stderr so that $(...) captures the number alone.
pit_threads_rule() {
    local pit_cores pit_threads
    pit_cores="$(nproc 2>/dev/null || echo 4)"
    pit_threads=$(( pit_cores / 2 ))
    [ "${pit_threads}" -gt 16 ] && pit_threads=16
    [ "${pit_threads}" -lt 4 ] && pit_threads=4
    echo "   PIT threads: ${pit_threads} (${pit_cores} cores; floor 4, cap 16)" >&2
    printf '%s\n' "${pit_threads}"
}

# The modules the mutation grading reads.  Empty means every product module,
# which is what every real build grades; only --gates-pit-modules, which is
# accepted only beside --gates-pit-root, narrows it, because a sandbox whose
# PIT ran over one module has no reports for the others.
PIT_SCOPE=()

# THE MUTATION GRADING (R-TEST-02, as the owner decided it on 2026-11-05).
#
#   D-014  A TIMED_OUT mutant counts as detected, as PIT itself counts it: the
#          tests noticed it by never finishing.  Grading KILLED alone made the
#          gate read machine load, in the failing direction.  Every TIMED_OUT
#          mutant is printed by name, so a hang that is really a broken test
#          stays visible.  SURVIVED, NO_COVERAGE and every other status count
#          against the score.
#   D-015  Every critical package is graded ON ITS OWN at 80% or more.  A
#          critical package is the Java package of a class PIT mutated (inner
#          classes folded into their outer class), for every class under a
#          <targetClasses> entry of the parent POM.  Grading per module let
#          cometgui-params-comet's validation package sit at 37.5% inside a
#          module at 88.7%, and the build pass.  The module-wide figure is
#          printed, and grades nothing.
#          A critical package with no mutations at all is a FAILURE, at two
#          levels: a <targetClasses> entry that yields no mutation anywhere,
#          and a Java package under one that compiles classes with code
#          (real_classes_of) but carries no mutation.  "Nothing to score" is
#          not a score.
#
# Reads EVIDENCE_ROOT (ROOT in every real build) and adds to the caller's
# `failures`.  Reachable without running PIT through --gates-pit-root, so that
# scripts/verify-test-gates.sh grades a sandbox with exactly this code.
gates_mutation_grading() {
    local -a scope=() graded=()
    local module pit_xml total ran=0 class_file prefix hit
    if [ "${#PIT_SCOPE[@]}" -gt 0 ]; then
        scope=("${PIT_SCOPE[@]}")
    else
        scope=("${PRODUCT_MODULES[@]}")
    fi

    echo "-- PIT: every module that switches the mutation gate on produced a real report"
    for module in "${scope[@]}"; do
        pit_xml="${EVIDENCE_ROOT}/${module}/target/pit-reports/mutations.xml"
        if ! module_opts_in "${module}" "cometgui.mutation.skip"; then
            if [ -f "${pit_xml}" ]; then
                echo "   UNEXPECTED ${module} produced a PIT report but its POM does not switch"
                echo "            the mutation gate on; one of the two is wrong."
                failures=$((failures + 1))
            fi
            continue
        fi
        if [ ! -f "${pit_xml}" ]; then
            echo "   MISSING  ${module} switches the mutation gate on but produced no"
            echo "            target/pit-reports/mutations.xml. PIT did not run there."
            failures=$((failures + 1))
            continue
        fi
        total="$(grep -c '<mutation ' "${pit_xml}" || true)"
        if [ "${total}" -eq 0 ]; then
            echo "   VACUOUS  ${module}: PIT generated 0 mutations and still exited 0."
            echo "            A mutation score over an empty run is not a score."
            failures=$((failures + 1))
            continue
        fi
        printf '   ok       %-28s %d mutation(s) in target/pit-reports/mutations.xml\n' "${module}" "${total}"
        graded+=("${module}")
        ran=$((ran + 1))
    done
    [ "${ran}" -gt 0 ] \
        || { echo "   NO MODULE RAN A MUTATION ANALYSIS AT ALL"; failures=$((failures + 1)); }
    if [ "${PIT_MODE}" = "piece" ]; then
        printf '   scope    %s only (--pit-piece); the other pieces grade the other modules\n' "${PIT_SCOPE[*]}"
    elif [ "${#PIT_SCOPE[@]}" -gt 0 ]; then
        printf '   scope    %s only (--gates-pit-modules); no other module is graded here\n' "${PIT_SCOPE[*]}"
    fi

    # The target packages are read out of the parent POM rather than repeated
    # here, so that extending the list in the POM extends both checks below.
    local -a target_globs=() mutation_prefixes=()
    while IFS= read -r prefix; do
        [ -n "${prefix}" ] || continue
        target_globs+=("${prefix}")
        mutation_prefixes+=("$(printf '%s' "${prefix%.\*}" | tr '.' '/')")
    done < <(sed -n '/<targetClasses>/,/<\/targetClasses>/p' "${EVIDENCE_ROOT}/pom.xml" \
        | grep -o '<param>[^<]*</param>' | sed 's|</\?param>||g')
    [ "${#mutation_prefixes[@]}" -gt 0 ] \
        || die "could not read <targetClasses> out of pom.xml; the mutation checks would pass vacuously."

    if [ "${ran}" -gt 0 ]; then
        local work grade_out grade_rc=0 counted
        work="$(mktemp -d)"
        {
            if [ "${PIT_MODE}" = "piece" ]; then printf 'mode\tpiece\n'
            elif [ "${#PIT_SCOPE[@]}" -gt 0 ]; then printf 'mode\tscoped\n'; else printf 'mode\tfull\n'; fi
            for prefix in "${target_globs[@]}"; do printf 'target\t%s\n' "${prefix}"; done
            for module in "${graded[@]}"; do
                printf 'report\t%s\t%s\n' "${module}" "${EVIDENCE_ROOT}/${module}/target/pit-reports/mutations.xml"
            done
            for module in "${PRODUCT_MODULES[@]}"; do
                real_classes_of "${module}" >"${work}/${module}.classes"
                printf 'classes\t%s\t%s\n' "${module}" "${work}/${module}.classes"
            done
        } >"${work}/manifest"
        grade_out="$(pit_package_grading "${work}/manifest")" || grade_rc=$?
        rm -rf -- "${work}"
        counted="$(printf '%s\n' "${grade_out}" | sed -n 's/^#failures \([0-9][0-9]*\)$/\1/p' | tail -1)"
        if [ "${grade_rc}" -ne 0 ] || [ -z "${counted}" ]; then
            printf '%s\n' "${grade_out}" | grep -v '^#failures ' || true
            die "the per-package mutation grading did not complete (exit ${grade_rc}); a grading that did not finish has graded nothing."
        fi
        printf '%s\n' "${grade_out}" | grep -v '^#failures ' || true
        failures=$(( failures + counted ))
    fi

    if [ "${PIT_MODE}" = "piece" ]; then
        echo "-- PIT: a module holding critical-package code must have its gate switched on"
        echo "   not checked by a piece, which compiles only its own modules and what they depend"
        echo "   on: the pull-request gate job checks it over every module (--gates-without-pit)"
        return 0
    fi
    gates_mutation_switches "${mutation_prefixes[@]}"
}

# gates_mutation_switches PREFIX... -- the OFF check: a module that compiles a
# class under a critical package prefix (org/cometgui/...) must switch the
# mutation gate on.  Over every product module, so it needs every module
# compiled: a full build's gates stage and the pull-request gate job make it, a
# PIT piece does not.  Adds to the caller's `failures`.
gates_mutation_switches() {
    local -a mutation_prefixes=("$@")
    local module class_file prefix hit
    echo "-- PIT: a module holding critical-package code must have its gate switched on"
    printf '   %d critical package prefix(es) read from pom.xml\n' "${#mutation_prefixes[@]}"
    local mutation_drift=0
    for module in "${PRODUCT_MODULES[@]}"; do
        module_opts_in "${module}" "cometgui.mutation.skip" && continue
        hit=""
        while IFS= read -r class_file; do
            [ -n "${class_file}" ] || continue
            for prefix in "${mutation_prefixes[@]}"; do
                case "${class_file}" in
                    "${prefix}"/*) hit="${class_file}" ;;
                esac
            done
        done < <(real_classes_of "${module}")
        if [ -n "${hit}" ]; then
            echo "   OFF      ${module} compiles ${hit}, which is inside a package R-TEST-02"
            echo "            calls critical, but its POM does not set"
            echo "            <cometgui.mutation.skip>false</cometgui.mutation.skip>."
            mutation_drift=$((mutation_drift + 1))
        fi
    done
    failures=$(( failures + mutation_drift ))
    if [ "${mutation_drift}" -eq 0 ]; then
        echo "   ok       every module with critical-package code has its mutation gate on"
    fi
}

# gates_mutation_reactor -- the gates stage's mutation half in the pull-request
# GATE job (--gates-without-pit), where PIT is not run: the pull-request
# workflow runs it as its own pieces (--pit-piece), each over its own modules.
# What a piece cannot see, because it compiles only its own modules and what
# they depend on, is checked here over every module, which the build stage has
# compiled: each <targetClasses> entry has compiled code in a module that
# switches the gate on (with the piece that module is in, which must mutate
# it, that is the full build's EMPTY check), and the OFF check.  Which module
# is in which piece, and that every target package is in exactly one, is
# check-workflows.py's, read from pull-request.yml and pom.xml.  Then the
# stage's verdict, as stage_gates_pit gives it in a full build.
gates_mutation_reactor() {
    echo "-- PIT: not run in this job.  The pull-request workflow's PIT pieces run it, each over"
    echo "   its own modules (bash scripts/build.sh --pit-piece M); a plain bash scripts/build.sh"
    echo "   runs and grades the whole of it here."
    local -a target_globs=() mutation_prefixes=()
    local prefix glob slash module class_file homes empty=0
    while IFS= read -r prefix; do
        [ -n "${prefix}" ] || continue
        target_globs+=("${prefix}")
        mutation_prefixes+=("$(printf '%s' "${prefix%.\*}" | tr '.' '/')")
    done < <(sed -n '/<targetClasses>/,/<\/targetClasses>/p' "${EVIDENCE_ROOT}/pom.xml" \
        | grep -o '<param>[^<]*</param>' | sed 's|</\?param>||g')
    [ "${#mutation_prefixes[@]}" -gt 0 ] \
        || die "could not read <targetClasses> out of pom.xml; the mutation checks would pass vacuously."
    echo "-- PIT: every targetClasses entry has compiled code in a module that switches the gate on"
    local i
    for i in "${!target_globs[@]}"; do
        glob="${target_globs[$i]}"
        slash="${mutation_prefixes[$i]}"
        homes=""
        for module in "${PRODUCT_MODULES[@]}"; do
            module_opts_in "${module}" "cometgui.mutation.skip" || continue
            while IFS= read -r class_file; do
                case "${class_file}" in
                    "${slash}"/*) homes="${homes}${homes:+, }${module}"; break ;;
                esac
            done < <(real_classes_of "${module}")
        done
        if [ -z "${homes}" ]; then
            echo "   EMPTY    ${glob}: no class with code is compiled under it in any module that"
            echo "            switches the gate on, so no PIT piece can mutate it. D-015: a critical"
            echo "            package with nothing to score has not passed."
            empty=$((empty + 1))
        else
            printf '   ok       %-36s compiled in %s\n' "${glob}" "${homes}"
        fi
    done
    failures=$(( failures + empty ))
    gates_mutation_switches "${mutation_prefixes[@]}"

    [ "${failures}" -eq 0 ] || die "${failures} test-gate evidence check(s) failed."
    echo "OK: coverage measured and gated, architecture rules checked against a real import,"
    echo "    every critical package compiled where a PIT piece mutates it. PIT itself is the"
    echo "    pull-request workflow's PIT pieces' (each a required check of its own)."
}

# pit_package_grading <manifest> -- the per-package grading itself, in Python
# because it parses XML, which this script otherwise refuses to do in bash.
# The manifest is tab-separated: "mode full|scoped", one "target <glob>" per
# <targetClasses> entry, one "report <module> <mutations.xml>" per graded
# module, one "classes <module> <file>" per product module (its real_classes_of
# list).  Prints the grading; its LAST line is "#failures N", which the caller
# requires -- a grader that crashed part way has not graded anything.
pit_package_grading() {
    python3 -I - "$1" <<'PYTHON'
import re
import sys
import xml.etree.ElementTree as ET
from collections import defaultdict

DETECTED = ("KILLED", "TIMED_OUT")  # D-014
THRESHOLD = 80                      # R-TEST-02, per package (D-015)

mode, targets, reports, class_lists = "full", [], [], []
with open(sys.argv[1], encoding="utf-8") as handle:
    for raw in handle:
        field = raw.rstrip("\n").split("\t")
        if field[0] == "mode":
            mode = field[1]
        elif field[0] == "target":
            targets.append(field[1])
        elif field[0] == "report":
            reports.append((field[1], field[2]))
        elif field[0] == "classes":
            class_lists.append((field[1], field[2]))


def glob_to_regex(glob):
    # PIT's own glob: '*' is any run of characters, dots included.
    return re.compile(
        "^" + "".join(".*" if c == "*" else "." if c == "?" else re.escape(c) for c in glob) + "$")


globs = [(glob, glob_to_regex(glob)) for glob in targets]


def package_of(name):
    outer = name.split("$", 1)[0]
    return outer.rsplit(".", 1)[0] if "." in outer else "(default package)"


def under_a_target(name):
    return any(rx.match(name) for _, rx in globs)


def percent(detected, total):
    tenths = detected * 1000 // total
    return "%d.%d%%" % (tenths // 10, tenths % 10)


failures = 0
packages = defaultdict(lambda: defaultdict(int))
modules = {}
undetected = defaultdict(list)
timed_out = []
target_hits = {glob: 0 for glob in targets}
for module, path in reports:
    counts = modules.setdefault(module, defaultdict(int))
    for mutation in ET.parse(path).getroot().iter("mutation"):
        status = mutation.get("status") or "(no status)"
        name = (mutation.findtext("mutatedClass") or "").strip()
        record = (name,
                  (mutation.findtext("mutatedMethod") or "?").strip(),
                  (mutation.findtext("lineNumber") or "?").strip(),
                  (mutation.findtext("mutator") or "?").strip().rsplit(".", 1)[-1])
        package = package_of(name)
        for bucket in (packages[package], counts):
            bucket[status] += 1
            bucket["all"] += 1
        for glob, rx in globs:
            if rx.match(name):
                target_hits[glob] += 1
        if status == "TIMED_OUT":
            timed_out.append(record)
        elif status not in DETECTED:
            undetected[package].append((status,) + record)

graded_modules = set(modules)
OTHER = lambda c: c["all"] - sum(c[s] for s in ("KILLED", "TIMED_OUT", "SURVIVED", "NO_COVERAGE"))

print("-- PIT: every critical package graded on its own, >= %d%% (D-015); TIMED_OUT counts as detected (D-014)" % THRESHOLD)
print("   %-8s %-46s %11s %7s   %s" % ("verdict", "package", "detected", "score",
                                       "killed / timed out / survived / no coverage / other"))
below = 0
for package in sorted(packages):
    c = packages[package]
    detected = sum(c[s] for s in DETECTED)
    passed = detected * 100 >= THRESHOLD * c["all"]
    verdict = "PASS" if passed else "BELOW"
    print("   %-8s %-46s %5d/%-5d %7s   %d / %d / %d / %d / %d" % (
        verdict, package, detected, c["all"], percent(detected, c["all"]),
        c["KILLED"], c["TIMED_OUT"], c["SURVIVED"], c["NO_COVERAGE"], OTHER(c)))
    if not passed:
        below += 1
        print("            %s is under the R-TEST-02 threshold of %d%%; its undetected mutants:"
              % (package, THRESHOLD))
        for status, name, method, line, mutator in sorted(undetected[package], key=lambda r: (r[1], int(r[3]) if r[3].isdigit() else 0, r[2], r[4], r[0])):
            print("              %-12s %s.%s line %s %s" % (status, name, method, line, mutator))
failures += below
print("   %d package(s) graded, %d at or above %d%%, %d below" % (
    len(packages), len(packages) - below, THRESHOLD, below))

print("-- PIT: TIMED_OUT mutants, counted as detected (D-014) and named, so a hang that is a broken test stays visible")
if timed_out:
    for name, method, line, mutator in sorted(timed_out, key=lambda r: (r[0], int(r[2]) if r[2].isdigit() else 0, r[1], r[3])):
        print("   TIMED_OUT %s.%s line %s %s" % (name, method, line, mutator))
else:
    print("   none")

print("-- PIT: no mutations is a failure (D-015), for a targetClasses entry and for a package with code")
# Every class with code under a target, by package and by module.
code = defaultdict(lambda: defaultdict(list))
compiled_anywhere = {glob: set() for glob in targets}
for module, listing in class_lists:
    with open(listing, encoding="utf-8") as handle:
        for rel in handle:
            rel = rel.strip()
            if not rel.endswith(".class"):
                continue
            name = rel[: -len(".class")].replace("/", ".")
            for glob, rx in globs:
                if rx.match(name):
                    compiled_anywhere[glob].add(module)
            if under_a_target(name):
                code[package_of(name)][module].append(name)
empty = 0
for glob in targets:
    if target_hits[glob]:
        continue
    homes = compiled_anywhere[glob]
    if mode == "scoped" and homes and not (homes & graded_modules):
        print("   outside  %s: no mutation here, and its classes are compiled only in %s, which this grading does not read"
              % (glob, ", ".join(sorted(homes))))
        continue
    if mode == "piece" and not (homes & graded_modules):
        print("   outside  %s: not this piece's -- %s; its own piece grades it, and the gate job checks it has compiled code"
              % (glob, ("compiled here only in %s, which this piece does not mutate" % ", ".join(sorted(homes)))
                 if homes else "no class of it is compiled in this piece"))
        continue
    where = ("compiled in %s" % ", ".join(sorted(homes))) if homes else "matching no compiled class at all"
    print("   EMPTY    %s: a targetClasses entry with no mutation anywhere this grading reads (%s)." % (glob, where))
    print("            A critical package with nothing to score has not passed; D-015 makes it a failure.")
    empty += 1
unmutated = 0
packages_with_code = 0
for package in sorted(code):
    homes = set(code[package]) & graded_modules
    if not homes:
        continue
    packages_with_code += 1
    if packages[package]["all"]:
        continue
    names = sorted(n for module in homes for n in code[package][module] if "$" not in n)
    inner = sum(1 for module in homes for n in code[package][module] if "$" in n)
    print("   NO MUTATIONS %s (%s): %d class(es) with code%s, and not one mutation."
          % (package, ", ".join(sorted(homes)), len(names), (" and %d inner" % inner) if inner else ""))
    for name in names:
        print("              %s" % name)
    print("            D-015: a critical package with no mutations at all is a failure, not a pass.")
    unmutated += 1
failures += empty + unmutated
if empty == 0 and unmutated == 0:
    print("   ok       %d targetClasses entr(ies) and %d package(s) with code read here, every one mutated"
          % (sum(1 for g in targets if target_hits[g]), packages_with_code))

print("-- PIT: module totals, printed for reading only -- D-015: the module-wide figure grades nothing")
for module, _ in reports:
    c = modules[module]
    detected = sum(c[s] for s in DETECTED)
    print("   module   %-28s %5d/%-5d detected = %7s (killed %d, timed out %d)   not graded" % (
        module, detected, c["all"], percent(detected, c["all"]), c["KILLED"], c["TIMED_OUT"]))

print("#failures %d" % failures)
PYTHON
}

# gates_pit_currency -- --gates-pit-root only, and before the grading.  A real
# build runs PIT straight before grading it, so its reports are current by
# construction.  A sandbox's are whatever its last PIT run left, so here, and
# only here, a report older than its module's sources or POM, or than the
# parent POM, is STALE: it predates the change and grades code that no longer
# exists.  Adds to the caller's `failures`.
gates_pit_currency() {
    local -a scope=()
    local module report newer
    if [ "${#PIT_SCOPE[@]}" -gt 0 ]; then
        scope=("${PIT_SCOPE[@]}")
    else
        scope=("${PRODUCT_MODULES[@]}")
    fi
    echo "-- PIT evidence: every report was written after the last change to what it grades"
    for module in "${scope[@]}"; do
        report="${EVIDENCE_ROOT}/${module}/target/pit-reports/mutations.xml"
        # Its absence is the grading's own MISSING (or nothing, for a module
        # with the gate off), below.
        [ -f "${report}" ] || continue
        newer="$(find -H "${EVIDENCE_ROOT}/${module}/src" "${EVIDENCE_ROOT}/${module}/pom.xml" \
            "${EVIDENCE_ROOT}/pom.xml" -type f -newer "${report}" -print 2>/dev/null | head -1 || true)"
        if [ -n "${newer}" ]; then
            echo "   STALE    ${module}: ${newer#"${EVIDENCE_ROOT}/"} is newer than"
            echo "            ${report#"${EVIDENCE_ROOT}/"}; the mutation report predates the change."
            failures=$((failures + 1))
        else
            printf '   ok       %-28s %s\n' "${module}" "${report#"${EVIDENCE_ROOT}/"}"
        fi
    done
}

# sandbox_evidence_root <option> <dir> <why the repository is refused> -- the
# one refusal both sandbox options share.  Sets EVIDENCE_ROOT to DIR, resolved.
# Compared with the repository itself, resolved, not with the working
# directory: the refusal must not depend on where this was run from.  A
# directory inside the repository is accepted only under _build/, where every
# sandbox lives.
sandbox_evidence_root() {
    local option="$1" dir="$2" why="$3" repository
    [ -d "${dir}" ] || die "${option}: no such directory: ${dir}"
    EVIDENCE_ROOT="$(cd -- "${dir}" && pwd -P)"
    repository="$(cd -- "${ROOT}" && pwd -P)"
    [ "${EVIDENCE_ROOT}" != "${repository}" ] \
        || die "${option} refuses the repository itself. ${why}"
    case "${EVIDENCE_ROOT}/" in
        "${repository}/_build/"?*) ;;
        "${repository}/"*)
            die "${option} refuses ${EVIDENCE_ROOT#"${repository}/"}: a directory inside the repository is accepted only under _build/, where sandboxes live." ;;
    esac
}

# gates_evidence_currency -- --gates-census-root only, and before the census.
# A real build reaches the census straight after `mvn clean verify`, so its
# evidence is complete and current by construction.  A sandbox census has no
# such guarantee: the census treats a module with no target/classes as inert,
# and reads whatever jacoco.xml is on disk.  So here, and only here, every
# module must have been compiled if it has main sources (NO EVIDENCE
# otherwise), and no source, module POM or parent POM may be newer than the
# evidence read for it (STALE otherwise) -- the module's jacoco.xml, or for a
# module with none its newest class file, or for cometgui-archtests its import
# census.  Adds to the caller's `failures`.
gates_evidence_currency() {
    local module reference newer main_sources
    echo "-- evidence: every module was built, and after its last change"
    for module in "${PRODUCT_MODULES[@]}" cometgui-archtests; do
        reference=""
        if [ "${module}" = cometgui-archtests ]; then
            reference="${EVIDENCE_ROOT}/${module}/target/archunit-import.txt"
            # Its absence is the census's own ArchUnit MISSING, below.
            [ -f "${reference}" ] || continue
        else
            main_sources="$(find -H "${EVIDENCE_ROOT}/${module}/src/main/java" -name '*.java' -type f 2>/dev/null | head -1 || true)"
            if [ -f "${EVIDENCE_ROOT}/${module}/target/site/jacoco/jacoco.xml" ]; then
                reference="${EVIDENCE_ROOT}/${module}/target/site/jacoco/jacoco.xml"
            elif [ -d "${EVIDENCE_ROOT}/${module}/target/classes" ]; then
                reference="$(find -H "${EVIDENCE_ROOT}/${module}/target/classes" -name '*.class' -type f -printf '%T@ %p\n' \
                    | sort -n | tail -1 | cut -d' ' -f2- || true)"
            fi
            if [ -z "${reference}" ]; then
                if [ -n "${main_sources}" ]; then
                    echo "   NO EVIDENCE ${module}: main sources but no compiled classes under target/;"
                    echo "            it was never built here, and the census would call it inert."
                    failures=$((failures + 1))
                fi
                continue
            fi
        fi
        newer="$(find -H "${EVIDENCE_ROOT}/${module}/src" "${EVIDENCE_ROOT}/${module}/pom.xml" \
            "${EVIDENCE_ROOT}/pom.xml" -type f -newer "${reference}" -print 2>/dev/null | head -1 || true)"
        if [ -n "${newer}" ]; then
            echo "   STALE    ${module}: ${newer#"${EVIDENCE_ROOT}/"} is newer than"
            echo "            ${reference#"${EVIDENCE_ROOT}/"}; the evidence predates the change."
            failures=$((failures + 1))
        else
            printf '   ok       %-28s %s\n' "${module}" "${reference#"${EVIDENCE_ROOT}/"}"
        fi
    done
}

# maven_test_failures LOG -- every failed or errored test's own block from a
# Maven log: surefire's "<<< FAILURE!" or "<<< ERROR!" line, the assertion
# message and the stack trace (with any thread dump a test put in its message),
# up to the next "[LEVEL]" line.  A PIT piece's Maven output goes to a file that
# dies with the runner's container, and its console used to get the ERROR lines
# alone, which carry no trace (PHASE-16 unit 7d round 4: run 46536764436's two
# reds left nothing to diagnose them by).  Prints nothing on a green build.
maven_test_failures() {
    awk '/<<< (FAILURE|ERROR)!$/ { on = 1; print; next }
         on && /^\[[A-Z]+\] / { on = 0 }
         on { print }' "$1"
}

# pit_piece -- --pit-piece M[,M]: one piece of the pull-request workflow's PIT
# job (PHASE-16 unit 7d round 3; the owner's answer of 2026-11-30 made PIT a
# check of its own, split into parallel pieces).  PIT runs in the piece's own
# modules and nowhere else.  A reactor with -am would run the goal in every
# module it builds, the piece's dependencies too, so the piece is built in two
# Maven runs instead:
#   1. the piece's modules and what they depend on, `install`ed -- compiled,
#      tested, packaged, as `mvn verify` does them -- into a local repository
#      of this run's own, _build/pit-piece-repo, made afresh; the shared
#      repository behind it (maven.repo.local.tail) is only read, so nothing is
#      installed there and no stale sibling jar there can be picked up ahead
#      of this run's;
#   2. PIT with -pl over the piece's modules ONLY, the same goal a full build
#      runs, its siblings resolved from step 1's jars of this same tree.
# Then the reports: each of the piece's modules must have one written by this
# run, and a report written by this run anywhere else is a failure; then the
# grading, gates_mutation_grading in piece mode.
pit_piece() {
    local -a wanted=()
    local module entry known seen list head started pit_threads
    IFS=',' read -r -a wanted <<< "${PIT_PIECE}"
    [ "${#wanted[@]}" -gt 0 ] || die "--pit-piece needs at least one module."
    seen=","
    for module in "${wanted[@]}"; do
        known=0
        for entry in "${PRODUCT_MODULES[@]}"; do
            [ "${entry}" = "${module}" ] && known=1
        done
        [ "${known}" -eq 1 ] || die "--pit-piece: no such product module '${module}'."
        module_opts_in "${module}" "cometgui.mutation.skip" \
            || die "--pit-piece: ${module} does not switch the mutation gate on, so no piece may name it."
        [[ "${seen}" != *",${module},"* ]] || die "--pit-piece: ${module} is named twice."
        seen="${seen}${module},"
    done
    PIT_SCOPE=("${wanted[@]}")
    PIT_MODE="piece"
    list="$(IFS=','; printf '%s' "${wanted[*]}")"
    if [ -f "${ROOT}/tools/env.sh" ]; then
        # shellcheck disable=SC1091
        . "${ROOT}/tools/env.sh"
    fi
    command -v mvn >/dev/null || die "mvn is not on PATH; run bash scripts/ci/toolchain.sh first."

    printf 'PIT piece %s: PIT over these modules alone, graded as a full build grades them.

' "${list}"
    head="${ROOT}/_build/pit-piece-repo"
    rm -rf -- "${head}"
    mkdir -p -- "${head}" "${M2REPO}"
    started="${ROOT}/_build/pit-piece.started"
    : > "${started}"
    # File times are compared with -nt, which a report written in the same
    # second as the marker could tie; a second's pause rules that out.
    sleep 1

    echo "-- PIT piece: the piece's modules and what they depend on, built into this run's own repository"
    echo "+ mvn -B ${MVN_OFFLINE} -Dmaven.repo.local=${head#"${ROOT}/"} -Dmaven.repo.local.tail=${M2REPO#"${ROOT}/"} -pl ${list} -am install"
    mvn -B ${MVN_OFFLINE} -Dmaven.repo.local="${head}" -Dmaven.repo.local.tail="${M2REPO}" \
        -pl "${list}" -am install > "${ROOT}/_build/pit-piece-install.log" 2>&1 \
        || { maven_test_failures "${ROOT}/_build/pit-piece-install.log"; \
             sed -n '/ERROR/p' "${ROOT}/_build/pit-piece-install.log" | head -20; \
             die "the piece's modules did not build. Full log: _build/pit-piece-install.log"; }
    sed -n '/Reactor Summary/,/BUILD SUCCESS/p' "${ROOT}/_build/pit-piece-install.log" | sed 's/^\[INFO\] /   /'

    echo "-- PIT: mutation testing over the piece's modules only (R-TEST-02, >= 80% in each package; D-014, D-015)"
    pit_threads="$(pit_threads_rule)"
    echo "+ mvn -B ${MVN_OFFLINE} -Dmaven.repo.local=${head#"${ROOT}/"} -Dmaven.repo.local.tail=${M2REPO#"${ROOT}/"} -Dcometgui.pit.threads=${pit_threads} -pl ${list} test-compile org.pitest:pitest-maven:mutationCoverage"
    mvn -B ${MVN_OFFLINE} -Dmaven.repo.local="${head}" -Dmaven.repo.local.tail="${M2REPO}" \
        -Dcometgui.pit.threads="${pit_threads}" \
        -pl "${list}" test-compile org.pitest:pitest-maven:mutationCoverage > "${ROOT}/_build/pitest.log" 2>&1 \
        || { sed -n '/ERROR/p' "${ROOT}/_build/pitest.log" | head -20; \
             die "PIT failed. Full log: _build/pitest.log"; }
    echo "   full PIT output: _build/pitest.log"

    local failures=0 report
    echo "-- PIT: this run wrote a report in each of the piece's modules and in no other"
    for module in "${PRODUCT_MODULES[@]}"; do
        report="${EVIDENCE_ROOT}/${module}/target/pit-reports/mutations.xml"
        if [[ "${seen}" == *",${module},"* ]]; then
            if [ -f "${report}" ] && [ ! "${report}" -nt "${started}" ]; then
                echo "   STALE    ${module}: ${report#"${EVIDENCE_ROOT}/"} was not written by this run."
                failures=$((failures + 1))
            elif [ -f "${report}" ]; then
                printf '   ok       %-28s written by this run\n' "${module}"
            fi
            # Its absence is the grading's own MISSING, below.
        elif [ -f "${report}" ] && [ "${report}" -nt "${started}" ]; then
            echo "   OUTSIDE  ${module}: this run wrote ${report#"${EVIDENCE_ROOT}/"}, but ${module} is"
            echo "            not in the piece. A piece runs PIT in its own modules only."
            failures=$((failures + 1))
        fi
    done

    gates_mutation_grading
    rm -f -- "${started}"

    [ "${failures}" -eq 0 ] || die "${failures} mutation-gate check(s) failed in PIT piece ${list}."
    printf '\nOK: PIT piece %s -- every critical package it compiles at or above the R-TEST-02\n' "${list}"
    printf '    threshold, its reports its own. The other pieces grade the other modules, and the\n'
    printf '    pull-request gate job the checks that need every module compiled.\n'
}

# The four stages below are thin on purpose.  Each one delegates to the same
# scripts/ci/<step>.sh that the pull-request workflow runs, so there is exactly
# one implementation of each check and `bash scripts/build.sh` runs the whole
# content of the pull-request pipeline locally.  See .github/workflows/ and
# scripts/ci/check-workflows.py, which enforces that correspondence.

stage_integration() {
    bash "${ROOT}/scripts/ci/integration-tests.sh"
}

stage_docs() {
    bash "${ROOT}/scripts/ci/docs-build.sh"
    bash "${ROOT}/scripts/ci/traceability.sh"
}

stage_supplychain() {
    bash "${ROOT}/scripts/ci/sbom.sh"
    bash "${ROOT}/scripts/ci/dependency-scan.sh"
}

stage_workflows() {
    bash "${ROOT}/scripts/ci/check-workflows.sh"
    # PHASE-15 exit gate item 6: no retry, no unregistered quarantine, no
    # release-critical test quarantined.  About 2 s; reads the tree only.
    bash "${ROOT}/scripts/ci/flakiness-check.sh"
}

# -------------------------------------------------------------------- main --
main() {
    while [ "$#" -gt 0 ]; do
        case "$1" in
            --offline) MVN_OFFLINE="-o"; shift ;;
            --only) ONLY="${2:-}"; [ -n "${ONLY}" ] || die "--only needs a stage id"; shift 2 ;;
            --census-root) CENSUS_ROOT="${2:-}"; [ -n "${CENSUS_ROOT}" ] || die "--census-root needs a directory"; shift 2 ;;
            --gates-census-root) GATES_CENSUS_ROOT="${2:-}"; [ -n "${GATES_CENSUS_ROOT}" ] || die "--gates-census-root needs a directory"; shift 2 ;;
            --gates-pit-root) GATES_PIT_ROOT="${2:-}"; [ -n "${GATES_PIT_ROOT}" ] || die "--gates-pit-root needs a directory"; shift 2 ;;
            --gates-pit-modules) GATES_PIT_MODULES="${2:-}"; [ -n "${GATES_PIT_MODULES}" ] || die "--gates-pit-modules needs a module list"; shift 2 ;;
            --gates-without-pit) GATES_WITHOUT_PIT=1; shift ;;
            --pit-piece) PIT_PIECE="${2:-}"; [ -n "${PIT_PIECE}" ] || die "--pit-piece needs a module list"; shift 2 ;;
            -h|--help) usage; exit 0 ;;
            *) usage >&2; die "unknown option: $1" ;;
        esac
    done

    cd -- "${ROOT}"

    [ -z "${GATES_PIT_MODULES}" ] || [ -n "${GATES_PIT_ROOT}" ] \
        || die "--gates-pit-modules is accepted only beside --gates-pit-root; a real build grades every module."
    if [ "${GATES_WITHOUT_PIT}" -eq 1 ]; then
        [[ ",${ONLY}," == *,gates,* ]] \
            || die "--gates-without-pit is accepted only with --only naming gates (the pull-request gate job); a plain build runs PIT in its gates stage."
        [ -z "${CENSUS_ROOT}${GATES_CENSUS_ROOT}${GATES_PIT_ROOT}${PIT_PIECE}" ] \
            || die "--gates-without-pit takes no sandbox option and no --pit-piece."
    fi

    # --pit-piece: one piece of the pull-request workflow's PIT job.  Only
    # --offline may go with it; it is never BUILD OK.
    if [ -n "${PIT_PIECE}" ]; then
        [ -z "${ONLY}${CENSUS_ROOT}${GATES_CENSUS_ROOT}${GATES_PIT_ROOT}${GATES_PIT_MODULES}" ] \
            || die "--pit-piece takes no other option but --offline; it is one piece of PIT, not a build."
        pit_piece
        exit 0
    fi

    # --census-root: the format stage's file-set census alone, against another
    # tree.  Nothing else runs, nothing is built, and nothing is written.
    if [ -n "${CENSUS_ROOT}" ]; then
        [ -d "${CENSUS_ROOT}" ] || die "--census-root: no such directory: ${CENSUS_ROOT}"
        printf 'Census of %s (a sandbox: modules with no target/ are skipped).\n\n' "${CENSUS_ROOT}"
        local census_failures=0
        format_census "${CENSUS_ROOT}" 0 || census_failures=$?
        [ "${census_failures}" -eq 0 ] \
            || die "${census_failures} file-set census check(s) failed in ${CENSUS_ROOT}."
        printf '\nOK: both Spotless file sets and both Checkstyle file sets are exhaustive and\n'
        printf '    disjoint, and checkstyle-derived.xml is a superset of checkstyle.xml.\n'
        exit 0
    fi

    # --gates-census-root: the gates stage's evidence census alone, against a
    # sandbox.  Nothing is built, PIT is not run, nothing is written.  It is
    # not a way to skip anything in a real build: it refuses the repository
    # itself and every other option, and it ends with its own verdict line,
    # never BUILD OK.
    if [ -n "${GATES_CENSUS_ROOT}" ]; then
        [ -z "${ONLY}${CENSUS_ROOT}${MVN_OFFLINE}${GATES_PIT_ROOT}${GATES_PIT_MODULES}" ] \
            || die "--gates-census-root takes no other option; it is a census of a sandbox, not a build."
        sandbox_evidence_root --gates-census-root "${GATES_CENSUS_ROOT}" \
            "Its evidence is graded by a real build, bash scripts/build.sh, which runs this census after clean verify and then runs PIT."
        printf 'Evidence census of %s (a sandbox: nothing is built here, and PIT is not run).\n\n' "${EVIDENCE_ROOT}"
        local failures=0
        gates_evidence_currency
        gates_evidence_census
        [ "${failures}" -eq 0 ] || die "${failures} test-gate evidence check(s) failed."
        printf '\nOK: the gates stage'"'"'s evidence census passed over %s.\n' "${EVIDENCE_ROOT}"
        printf '    A census of a sandbox, not a build: nothing was compiled or tested here.\n'
        exit 0
    fi

    # --gates-pit-root: the gates stage's mutation grading alone, over the PIT
    # reports a sandbox already holds.  PIT is not run, nothing is built,
    # nothing is written.  The same refusals as --gates-census-root, for the
    # same reason: it is not a way to skip anything in a real build.
    if [ -n "${GATES_PIT_ROOT}" ]; then
        [ -z "${ONLY}${CENSUS_ROOT}${MVN_OFFLINE}${GATES_CENSUS_ROOT}" ] \
            || die "--gates-pit-root takes no other option but --gates-pit-modules; it grades a sandbox's reports, it is not a build."
        sandbox_evidence_root --gates-pit-root "${GATES_PIT_ROOT}" \
            "Its PIT reports are graded by a real build, bash scripts/build.sh, which runs PIT in its gates stage and then this grading."
        if [ -n "${GATES_PIT_MODULES}" ]; then
            local wanted_module known entry
            IFS=',' read -r -a PIT_SCOPE <<< "${GATES_PIT_MODULES}"
            for wanted_module in "${PIT_SCOPE[@]}"; do
                known=0
                for entry in "${PRODUCT_MODULES[@]}"; do
                    [ "${entry}" = "${wanted_module}" ] && known=1
                done
                [ "${known}" -eq 1 ] || die "--gates-pit-modules: no such product module '${wanted_module}'."
            done
        fi
        printf 'Mutation grading of %s (a sandbox: PIT is not run here; its existing reports are graded).\n\n' "${EVIDENCE_ROOT}"
        local failures=0
        gates_pit_currency
        gates_mutation_grading
        [ "${failures}" -eq 0 ] || die "${failures} mutation-gate check(s) failed."
        printf '\nOK: the gates stage'"'"'s mutation grading passed over %s.\n' "${EVIDENCE_ROOT}"
        printf '    A grading of a sandbox'"'"'s reports, not a build: nothing was compiled, tested or mutated here.\n'
        exit 0
    fi

    # Select the stages to run, in STAGES order.  An id that names no stage is
    # fatal: a workflow step that quietly ran nothing because someone renamed a
    # stage is precisely the drift these scripts exist to prevent.
    local -a selected=()
    if [ -n "${ONLY}" ]; then
        local want found
        local -a wanted=()
        IFS=',' read -r -a wanted <<< "${ONLY}"
        for want in "${wanted[@]}"; do
            found=0
            for entry in "${STAGES[@]}"; do
                [ "${entry%%:*}" = "${want}" ] && found=1
            done
            [ "${found}" -eq 1 ] || die "--only: no such stage '${want}'. Stages: $(for _s in "${STAGES[@]}"; do printf '%s ' "${_s%%:*}"; done)"
        done
        for entry in "${STAGES[@]}"; do
            for want in "${wanted[@]}"; do
                [ "${entry%%:*}" = "${want}" ] && selected+=("${entry}")
            done
        done
    else
        selected=("${STAGES[@]}")
    fi

    # Every stage after `toolchain` needs the project-local JDK and Maven on
    # PATH.  A full run gets that from stage_toolchain; a --only run that does
    # not include it would otherwise inherit the host PATH, which has no JDK at
    # all, and fail with a confusing "mvn: not found".
    if [ -n "${ONLY}" ] && [[ ",${ONLY}," != *,toolchain,* ]] && [ -f "${ROOT}/tools/env.sh" ]; then
        # shellcheck disable=SC1091
        . "${ROOT}/tools/env.sh"
    fi

    M2_STATE_BEFORE="$(m2_state)"
    readonly M2_STATE_BEFORE

    local started total index id description stage_started elapsed
    started="$(date +%s)"
    total="${#selected[@]}"
    index=0

    for entry in "${selected[@]}"; do
        index=$((index + 1))
        id="${entry%%:*}"
        description="${entry#*:}"
        banner "${index}" "${total}" "${id}" "${description}"
        stage_started="$(date +%s)"
        "stage_${id}"
        elapsed=$(( $(date +%s) - stage_started ))
        STAGE_RESULTS+=("$(printf '  %-12s OK   %4ds  %s' "${id}" "${elapsed}" "${description}")")
    done

    printf '\n===============================================================================\n'
    printf ' SUMMARY\n'
    printf '===============================================================================\n'
    printf '%s\n' "${STAGE_RESULTS[@]}"
    printf '\n  %d/%d stages OK in %d seconds. Maven local repository: %s\n' \
        "${total}" "${total}" "$(( $(date +%s) - started ))" "${M2REPO#"${ROOT}/"}"
    printf '  BUILD OK\n\n'
}

trap 'printf "\n  BUILD FAILED in stage %s\n\n" "${id:-<none>}" >&2' ERR
main "$@"
