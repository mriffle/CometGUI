#!/usr/bin/env python3
"""Prove that the CI workflow files and the scripts they invoke cannot drift.

A workflow file is the one part of a build that nobody runs while developing.
It rots quietly: a script gets renamed, a step gets commented out "for now", a
`|| true` appears, and the pipeline stays green while checking less than it
did.  This is the check against that, and it is deliberately paranoid.

What it verifies
----------------
1. **Every ``run:`` names a script that exists and is executable.**  The command
   must be a single ``bash scripts/...`` invocation: no pipes, no ``&&``, no
   ``|| true``, no ``set +e``, no inline multi-line shell.  If a step cannot be
   expressed as one script, the logic belongs in a script.
2. **The pull-request pipeline covers the specification's required set.**  Each
   required item is a clause quoted verbatim from ``specification.rst``; the
   checker asserts the clause is STILL THERE (so an amended specification fails
   this check rather than silently diverging) and that a step implements it.
3. **No stub in the pull-request pipeline.**  A ``scripts/ci/stub-lib.sh`` step
   always exits 70, so one in the pull-request pipeline would make every pull
   request permanently red and teach everyone to ignore the pipeline.
4. **Every stage of ``scripts/build.sh`` is covered by the pull-request
   pipeline**, derived from the two files rather than from a list kept by hand:
   the stage ids come out of ``build.sh``'s STAGES array, and each workflow
   step's script is read to see which stage it runs.  Add a stage to the local
   gate without adding it to CI and this fails.
5. **No workflow can publish anything.**  No ``secrets.``, no ``GITHUB_TOKEN``
   (nor ``github.token``, the same token by another name), no ``gh release``,
   no ``id-token``, no write permission, no ``git push`` and no ``git remote``
   -- in ANY workflow file.  That scan used to be applied to ``release.yml``
   alone, which made "the release pipeline cannot publish" a property of one
   file while every other file was free to grow the same credential.  Since
   Phase 16 unit 16e every ``permissions:`` mapping, the workflow's and each
   job's, is also read: a value other than ``read`` or ``none`` is refused,
   whatever the scope (``packages: write`` passed the token scan).  Where
   CometGUI is published is not a decision a workflow may make by accident.
6. **Actions are pinned to a full 40-character commit SHA**, with no exception,
   for the same reason build plugins are pinned to a version -- and each
   workflow may use only the actions its own allowlist names.  Today that is
   ``actions/checkout`` everywhere and ``actions/upload-artifact`` in the two
   platform-verification workflows, ``windows-percolator.yml`` and
   ``macos-gatekeeper.yml``, and in ``release.yml`` (Phase 16 unit 16e; tier
   1's ruling ``p16b-owner-1205``, item 1), and nowhere else.  The upload is
   pinned to ONE commit, ``UPLOAD_PIN`` (v7.0.1), wherever it is used: another
   commit is another action.  In ``release.yml`` it is exactly one step,
   straight after ``release-checksums.sh``, keeping ``_build/release/`` and
   nothing else under a name that differs per runner, with
   ``if-no-files-found: error`` and no ``if:`` -- it runs only when every step
   above it passed, so a release directory whose checksums failed is never
   kept, and it changes no step's verdict.
7. **Windows and macOS matrix entries are present where the specification
   requires them**, and never in the pull-request pipeline.
8. **Every file in ``.github/workflows/`` is checked**, discovered by listing
   the directory rather than by matching a list of names: a workflow added
   later must not be the one file nobody checks.  The three the specification
   names must still be PRESENT and keep their clause tables; a file with no
   table is fine and still gets every generic check above; a file named in
   ``REQUIRED_CONTENT`` must additionally still do the thing it exists to do.
9. **``if:`` is an allowlist of one.**  ``if: always()``, on a step that uploads
   an artifact, and nowhere else.  An ``if`` on a check is a way to switch that
   check off without deleting it.  On an upload it is the opposite: it is what
   makes a FAILING job still hand back its evidence.
10. **The pull-request job runs in a Debian 12 container, as an unprivileged
    user** (PHASE-16 unit 7d round 2, tier 1's option A).  Its ``container:``
    image is ``docker.io/library/debian`` by a 64-hex ``@sha256:`` digest and
    nothing else -- never a tag, which moves -- and that line is the one place
    the digest is written.  The job's default shell runs every step as the
    user ``cometgui`` through ``runuser``, because as root the refusals of a
    file made unreadable or unwritable, which many tests expect, do not
    happen.  ``shell:`` is an allowlist too: only the two root steps that
    prepare the container (``container-packages.sh``, then a second checkout,
    then ``container-user.sh``, before any other ``run:`` step) may carry it,
    and only as ``bash``.
11. **PIT is the pull-request workflow's job ``mutation``, in parallel pieces**
    (PHASE-16 unit 7d round 3; the owner's answer of 2026-11-30: PIT is a
    required merge gate of its own, because in the gate job it does not fit
    the 90 minutes).  The job must exist, run in the same container by the
    same digest as the job ``gate`` -- written ONCE in the file, the second
    job naming it by alias -- as the same user, with the gate job's
    provisioning steps, step for step, and then one step,
    ``bash scripts/ci/mutation-piece.sh ${{ matrix.modules }}``.  Its pieces
    are its ``strategy.matrix.include`` entries, each ``modules`` and
    ``timeout`` (1 to 360 minutes, GitHub's limit for a hosted job), and that
    is the one place the split is written.  This check reads the pieces and
    the ``<targetClasses>`` of ``pom.xml`` -- never a copy -- and finds each
    module's target packages from its sources: a package is a directory under
    ``src/main/java`` holding at least one ``.java`` file other than
    ``package-info.java`` and ``module-info.java``, so an empty directory, or
    one with only a package comment, holds no package and cannot pass for one.
    It refuses a target package in no piece, a package in two pieces (its
    sources in modules of two different pieces, which would grade it in
    halves), a module named twice, a piece naming a module that does not
    switch the mutation gate on or holds no target package, a module that
    switches the gate on in no piece, and a ``<targetClasses>`` entry matching
    no package with sources.  ``${{`` may appear in a ``run:`` only as
    ``${{ matrix.KEY }}`` of that job's own matrix.

The YAML parser
---------------
PyYAML is NOT used, and must not be added: the project virtualenv is what Read
the Docs installs from ``docs/requirements.txt``, and a documentation
environment has no business growing a YAML parser so that a build script can
lint a workflow.  Instead this file contains a parser for the small, explicit
subset of YAML these workflows are written in:

    block mappings, block sequences, plain and quoted scalars, comments on
    their own line; and, since PHASE-16 unit 7d round 3, an anchor on a
    mapping's value (``key: &name`` before a block, or before a scalar) and an
    alias as a mapping's whole value (``key: *name``), which is what lets the
    pull-request workflow write its container digest once for two jobs.

and it REFUSES anything outside that subset -- flow collections (``[a, b]``,
``{a: b}``), an anchor or alias anywhere else (on a sequence item, inside a
scalar), an alias to an anchor not defined above it, an anchor defined twice,
merge keys (``<<``), tags, multi-line scalars (``|``, ``>``), tabs, and
trailing comments.  An alias is a copy of its anchor's node, as YAML's own
loaders give it.  That refusal is the honest part: the parser never
guesses.  If a workflow is ever written with a construct it does not
understand, this check fails loudly and someone either simplifies the workflow
or extends the parser deliberately.

As a second, independent guard against a parser that silently skips something,
the raw text is scanned for ``run:``, ``uses:`` and ``continue-on-error`` and
the counts are required to match what the parser produced.

The parser was cross-checked once, on 2026-08-29, against PyYAML 6.0.3 in a
THROWAWAY virtualenv under ``_build/`` (created, used and deleted; nothing was
added to ``.venv`` or to ``docs/requirements.txt``).  All three workflow files
that existed on that date parsed to structures identical to ``yaml.safe_load``'s,
with one documented difference: **this parser does not type scalars.**  ``timeout-minutes: 90`` is
the string ``"90"`` here and the integer ``90`` in PyYAML, and ``fail-fast:
false`` is ``"false"`` rather than ``False``.  Nothing in this file compares a
scalar to a number or a boolean, so that difference does not affect any check;
it is written down because a future check that did compare one would be wrong.

12. **The release workflow's shell scripts read the same under macOS's bash
    3.2** (PHASE-16 unit 10c round 3; release run 10 stopped on macOS with
    "unexpected EOF" in ``release-platform-checks.sh``).  ``bash32_compat.py``
    beside this file follows every ``run: bash scripts/...`` of
    ``release.yml`` through the scripts they start, and refuses a command
    substitution bash 3.2 ends somewhere else than bash 4 (a here-document,
    comment or case pattern inside ``$( )`` whose quotes or parentheses do
    not match) and a bash-4 construct (``declare -A``, ``mapfile``,
    ``${x,,}``, ...) outside the lines its ``EXEMPT`` table names as never
    run on macOS.  A static check: no bash 3.2 is needed to run it.

WHAT THIS DOES NOT VERIFY.  It is not a GitHub Actions schema validator: it
does not know whether ``runs-on: ubuntu-latest`` is a real runner label, that
``timeout-minutes`` accepts an integer, or that an expression like
``${{ matrix.os }}`` resolves.  Nor does it run them: GitHub has run them
(the release, nightly and pull-request runs read are listed in
handoffs/PHASE-16-worklog.rst, *Runner runs relied on*), and those runs, not
this script, show what the runners do.  It checks the correspondence
between the workflows, the scripts and the specification -- which is the part
that rots -- and says nothing about the rest.

Usage
-----
    python3 scripts/ci/check-workflows.py
    python3 scripts/ci/check-workflows.py --root DIR
    python3 scripts/ci/check-workflows.py --list-steps pull-request.yml
    python3 scripts/ci/check-workflows.py --self-test

``--list-steps`` prints one tab-separated ``job<TAB>runner<TAB>name<TAB>command``
row per step; ``scripts/ci/run-pipeline-locally.sh`` uses it to run the
workflows on this machine, so the transcript is produced from the workflow
files themselves rather than from a hand-written copy of them.

``--self-test`` copies the workflows and scripts under ``_build/`` (and, for
the PIT split, ``pom.xml`` and each module's POM and main sources), damages the
copy seventy-five ways and requires each damaged copy to be rejected and the
undamaged one accepted.  Nine damages are the original ones: renaming a script,
removing its executable bit, deleting a required step, adding
``continue-on-error``, adding ``|| true``, putting a stub in the pull-request
pipeline, adding a secret to the release pipeline, adding a ``git push``, and
writing a construct the parser refuses.  Ten more came with discovery and the
two allowlists: a workflow file no table knows about naming a script that does
not exist; ``actions/upload-artifact`` used where it is not allowlisted; that
action pinned to a tag rather than a SHA; an ``if:`` whose value is not
``always()``; an ``if: always()`` moved from the upload onto a ``run:`` step;
a secret added to the Windows workflow; and four ways of quietly making that
workflow pointless -- deleting its upload step, moving it off a Windows runner,
pointing it at a different script, and dropping the ``if: always()`` that makes
a failed run still return its transcript.  Four more apply those same four
damages to ``macos-gatekeeper.yml``, which can answer PHASE-05 gate item 9 and
has never run.  Six more came with the pull-request job's container: the image
named by a tag alone, the ``container:`` key removed, the job's default shell
removed (every step would run as root), ``shell: bash`` added to a build step,
the root packages step removed, and the second checkout (the one that makes
``.git``) removed.  Nine more came with the PIT job (PHASE-16 unit 7d round
3): a piece removed; a module named in two pieces; a target package's sources
put in a module of another piece; a piece naming a module that is not a
target; the PIT job removed; its container removed; its build user removed;
the container digest written a second time instead of by alias; and a piece
removed, its module's switch turned off, while empty directories, one holding
only ``package-info.java``, stand for its packages in another piece's module.
Six more came with Maven's download retry on 429 and 503 (unit 7d round 4,
``.mvn/maven.config``): the setting removed; widened to retry 500 as well;
its per-wait cap removed (no bound); its count raised to 20; (a seventh, at
the orchestrator's sign-off) its interval shrunk to 1 s, too short to outlast
Central's 429; Maven switched to
the wagon transport, which would not read it; and a script overriding it.  Six
more came with the bash 3.2 check (unit 10c round 3): release run 10's own
here-document with an apostrophe put back inside ``$( )``; round 2's case
statement put back inside ``$( )``; a comment holding a quote inside ``$( )``;
``declare -A`` in a script the release job runs; a new script, started by
one, using ``mapfile``; and an exemption left excusing nothing.  The two
release-order damages and the Debian image's digest written twice make three
more.  Since Phase 16 unit 16e (tier 1's ruling ``p16b-owner-1205``, item 1:
the release job keeps what it builds) the case that put the upload in
``release.yml`` became two that put it in ``nightly.yml`` and in
``pull-request.yml``, where it is still refused, and seventeen more hold the
release job's one upload and its credential-free state: the upload at a tag,
at a branch and at another full commit; removed; made twice; widened to
``_build/``; its ``if-no-files-found`` dropped; given ``if: always()``; given
one name for all three runners; moved before the checksums; ``GITHUB_TOKEN``,
``github.token``, ``packages: write`` on the job and ``contents: write`` put
in ``release.yml``; the dependency scan removed and moved before the SBOM;
and the MSI table listing removed.  Since Phase 16 unit 16f the licence notices check removed
from ``release.yml`` makes seventy-three.  Since Phase 16 unit 16l (the owner's answer of
2026-12-06: the release artefacts are kept for 7 days) the upload's ``retention-days: 7``
dropped and set to 90 make seventy-five in all.  Since Phase 16 unit 16b each case is also
graded on its own words: the problem it must print for the defect it injects
is required in what the check said, so a damaged copy red for another reason
(a parse error, a missing file, another rule) is a HARNESS FAILURE, not a case
that bit; a case with no words of its own, and words no case uses, fail the
self-test; and two controls on that grader -- a case whose defect was not
injected and a red graded against another case's words -- must each be
reported as a HARNESS FAILURE.  The working tree is never touched.

Exit status
-----------
0  the workflows, the scripts and the specification agree
1  they do not; every problem is printed
2  misuse or a broken environment
3  a workflow file could not be parsed within the supported subset
4  --self-test only: a damaged copy was ACCEPTED, so this check is not
   falsifiable and must not be trusted
"""

from __future__ import annotations

import argparse
import contextlib
import copy
import io
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path
import importlib.util


def _bash32_compat():
    """scripts/ci/bash32_compat.py, loaded from beside this file (whatever sys.path holds)."""
    sys.dont_write_bytecode = True
    spec = importlib.util.spec_from_file_location(
        "bash32_compat", Path(__file__).resolve().parent / "bash32_compat.py")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


BASH32 = _bash32_compat()

EXIT_OK, EXIT_PROBLEMS, EXIT_MISUSE, EXIT_PARSE, EXIT_UNFALSIFIABLE = 0, 1, 2, 3, 4

# The three workflows the specification describes.  Each MUST be present -- a
# deleted pull-request.yml is a failure, not an empty check -- and each keeps
# its own specification-clause table below, keyed by file name.
REQUIRED_WORKFLOWS = ("pull-request.yml", "nightly.yml", "release.yml")

WORKFLOW_SUFFIXES = (".yml", ".yaml")


def discover_workflows(workflow_dir: Path) -> list[str]:
    """Every workflow file in the directory, the three named ones first.

    Checking a FIXED LIST of names is the hole this closes: a fourth workflow
    file was checked by nothing at all, so it could name a script that does not
    exist, use an unpinned action or carry `continue-on-error` and this gate
    would stay green.  Everything found here gets every generic check; only the
    clause tables are keyed by name, and a file without one is fine.
    """
    found = sorted(
        path.name for path in workflow_dir.iterdir()
        if path.is_file() and path.suffix in WORKFLOW_SUFFIXES
    )
    known = [name for name in REQUIRED_WORKFLOWS if name in found]
    return known + [name for name in found if name not in REQUIRED_WORKFLOWS]


class ParseError(Exception):
    pass


# ==========================================================================
# A strict, refusing parser for the YAML subset these workflows use
# ==========================================================================

KEY_RE = re.compile(r"^([A-Za-z_][A-Za-z0-9_.\-]*)\s*:(?:\s+(.*))?$")
FORBIDDEN_SCALAR_STARTS = "|>&*!{["


def _scalar(raw: str, lineno: int):
    value = raw.strip()
    if not value:
        return None
    if value[0] in FORBIDDEN_SCALAR_STARTS:
        raise ParseError(
            f"line {lineno}: value starts with {value[0]!r}. Flow collections, anchors, "
            f"aliases, tags and multi-line scalars are outside the subset this parser "
            f"accepts, and it will not guess. Rewrite the workflow, or extend the parser."
        )
    if value[0] == '"' and value.endswith('"') and len(value) >= 2:
        return value[1:-1].replace('\\"', '"')
    if value[0] == "'" and value.endswith("'") and len(value) >= 2:
        return value[1:-1].replace("''", "'")
    if " #" in value:
        raise ParseError(
            f"line {lineno}: {value!r} looks like it has a trailing comment. Real YAML "
            f"would strip it and this parser would not, so the two would disagree about "
            f"the value. Put the comment on its own line."
        )
    return value


def _logical_lines(text: str) -> list[tuple[int, int, str, bool]]:
    """(lineno, indent, content, is_sequence_item). Sequence items are expanded
    so that `- key: value` becomes a marker plus a line indented two further."""
    out: list[tuple[int, int, str, bool]] = []
    for lineno, raw in enumerate(text.splitlines(), start=1):
        if "\t" in raw:
            raise ParseError(f"line {lineno}: a tab. YAML forbids tabs for indentation.")
        stripped = raw.strip()
        if not stripped or stripped.startswith("#"):
            continue
        if stripped == "---":
            continue
        indent = len(raw) - len(raw.lstrip(" "))
        if stripped.startswith("- ") or stripped == "-":
            out.append((lineno, indent, "", True))
            rest = stripped[2:] if stripped.startswith("- ") else ""
            if rest.strip():
                out.append((lineno, indent + 2, rest.strip(), False))
        else:
            out.append((lineno, indent, stripped, False))
    return out


ANCHOR_RE = re.compile(r"^&([A-Za-z0-9_-]+)(?:\s+(.*))?$")
ALIAS_RE = re.compile(r"^\*([A-Za-z0-9_-]+)$")


class _Parser:
    def __init__(self, lines):
        self.lines = lines
        self.i = 0
        self.anchors = {}

    def at(self):
        return self.lines[self.i] if self.i < len(self.lines) else None

    def parse(self, indent):
        node = self.at()
        if node is None:
            return None
        lineno, node_indent, content, is_seq = node
        if node_indent != indent:
            raise ParseError(f"line {lineno}: indent {node_indent}, expected {indent}")
        return self.sequence(indent) if is_seq else self.mapping(indent)

    def sequence(self, indent):
        items = []
        while True:
            node = self.at()
            if node is None or node[1] != indent or not node[3]:
                break
            self.i += 1
            nxt = self.at()
            if nxt is None or nxt[1] <= indent:
                items.append(None)
                continue
            # A plain scalar item -- `- main`, `- ubuntu-latest`. Everything
            # else at a deeper indent is a nested block.
            if not nxt[3] and not KEY_RE.match(nxt[2]):
                items.append(_scalar(nxt[2], nxt[0]))
                self.i += 1
                continue
            items.append(self.parse(nxt[1]))
        return items

    def mapping(self, indent):
        result = {}
        while True:
            node = self.at()
            if node is None or node[1] != indent or node[3]:
                break
            lineno, _, content, _ = node
            match = KEY_RE.match(content)
            if not match:
                raise ParseError(
                    f"line {lineno}: {content!r} is neither `key: value` nor `key:`; this "
                    f"parser accepts only block mappings and block sequences."
                )
            key, inline = match.group(1), match.group(2)
            self.i += 1
            anchor = None
            if inline is not None and inline.strip():
                value = inline.strip()
                if value.startswith("#"):
                    raise ParseError(f"line {lineno}: a trailing comment on {key!r}")
                alias = ALIAS_RE.match(value)
                if value.startswith("*"):
                    if not alias:
                        raise ParseError(f"line {lineno}: {value!r} is not an alias this parser accepts "
                                         f"(`*name`, alone, as a mapping's value).")
                    if alias.group(1) not in self.anchors:
                        raise ParseError(f"line {lineno}: alias *{alias.group(1)} names no anchor "
                                         f"defined above it.")
                    result[key] = copy.deepcopy(self.anchors[alias.group(1)])
                    continue
                if value.startswith("&"):
                    anchored = ANCHOR_RE.match(value)
                    if not anchored:
                        raise ParseError(f"line {lineno}: {value!r} is not an anchor this parser accepts "
                                         f"(`&name` before a block or a scalar).")
                    anchor = anchored.group(1)
                    if anchor in self.anchors:
                        raise ParseError(f"line {lineno}: anchor &{anchor} is defined twice.")
                    if anchored.group(2) is not None and anchored.group(2).strip():
                        result[key] = self.anchors[anchor] = _scalar(anchored.group(2), lineno)
                        continue
                else:
                    result[key] = _scalar(inline, lineno)
                    continue
            nxt = self.at()
            if nxt is not None and nxt[1] > indent:
                result[key] = self.parse(nxt[1])
            elif anchor is not None:
                raise ParseError(f"line {lineno}: anchor &{anchor} is on nothing.")
            else:
                result[key] = None
            if anchor is not None:
                self.anchors[anchor] = copy.deepcopy(result[key])
        return result


def parse_yaml_subset(text: str):
    lines = _logical_lines(text)
    if not lines:
        raise ParseError("the file has no content")
    parser = _Parser(lines)
    value = parser.parse(lines[0][1])
    if parser.i != len(lines):
        lineno = parser.lines[parser.i][0]
        raise ParseError(f"line {lineno}: trailing content the parser could not attach to anything")
    return value


# ==========================================================================
# The project's own facts, read from the files rather than restated
# ==========================================================================

def normalise(text: str) -> str:
    return re.sub(r"\s+", " ", text.replace("``", "")).strip()


def build_sh_stages(root: Path) -> tuple[list[str], dict[str, set[str]]]:
    """(stage ids in order, {stage id: set of scripts/ci/*.sh it invokes})."""
    build_sh = root / "scripts" / "build.sh"
    if not build_sh.is_file():
        raise SystemExit(f"check-workflows: no {build_sh}")
    text = build_sh.read_text(encoding="utf-8")
    block = re.search(r"readonly STAGES=\((.*?)\n\)", text, re.S)
    if not block:
        raise SystemExit("check-workflows: could not find the STAGES array in scripts/build.sh")
    ids = re.findall(r'^\s*"([a-z]+):', block.group(1), re.M)
    invokes: dict[str, set[str]] = {}
    for stage in ids:
        body = re.search(rf"^stage_{stage}\(\)\s*\{{(.*?)^\}}", text, re.S | re.M)
        invokes[stage] = set(re.findall(r"scripts/ci/([A-Za-z0-9_-]+\.sh)", body.group(1) if body else ""))
    return ids, invokes


# Each entry: (clause quoted verbatim from specification.rst, script that
# implements it, why).  The clause text is CHECKED against the specification on
# every run, so an amendment to the specification breaks this table instead of
# silently outdating it.
PR_REQUIRED = [
    ("Compile on the supported JDK", "maven-verify.sh",
     "the compiler runs inside mvn verify on the pinned Liberica JDK"),
    ("formatting and style check", "maven-verify.sh",
     "Spotless and Checkstyle are bound to validate"),
    ("static analysis", "maven-verify.sh",
     "SpotBugs is bound to verify"),
    ("fast JUnit tests", "maven-verify.sh",
     "Surefire runs the unit tests inside mvn verify"),
    ("JaCoCo coverage gate", "test-gates.sh",
     "the JaCoCo check executions run in mvn verify; this step proves they measured something"),
    ("ArchUnit tests", "test-gates.sh",
     "the ArchUnit rules are tests in cometgui-archtests; this step proves the import was not empty"),
    ("PIT mutation tests for critical packages", "mutation-piece.sh",
     "PIT is deliberately not part of mvn verify; the job mutation runs it, one piece per matrix entry"),
    ("small real-tool integration tests on Linux", "integration-tests.sh",
     "there are none yet, and the step says so and asserts it"),
    ("Sphinx documentation build with warnings as errors", "docs-build.sh",
     "R-DOC-05's exact command line, plus the project documents outside docs/"),
    ("traceability report generation", "traceability.sh",
     "R-DOC-03"),
    ("dependency and security scanning", "dependency-scan.sh",
     "OSV, with a canary so an unreachable or lying endpoint fails"),
    ("SBOM generation validation", "sbom.sh",
     "CycloneDX, validated against the POMs rather than by exit code"),
]

# Steps the specification's sentence does not name but the pipeline cannot work
# without.  Named here so that removing one is a deliberate act.
PR_ALSO_REQUIRED = [
    ("toolchain.sh", "the pinned JDK and Maven, project-locally, instead of a setup-java action"),
    ("fontstack.sh", "PHASE-00: a Scene with any Control dies with 'fontFactory is null' without it"),
    ("python-env.sh", "the virtualenv the documentation gate needs"),
    ("artefacts.sh", "exit code 0 proves nothing; this checks the jars and test reports exist"),
    ("format-evidence.sh", "proves Spotless, Checkstyle and SpotBugs inspected the code rather than nothing"),
    ("phase00-outputs.sh", "Phase 00's outputs, which a runner lacks; without them the tests that "
                           "read them fail (PHASE-16 unit 7c)"),
    ("x11stack.sh", "the project-local X11 stack (Debian 12, the committed closure manifest's 139 "
                    "pinned packages) the display tests start Xvfb from; without it they fail "
                    "(PHASE-16 unit 7d)"),
    ("container-packages.sh", "the Debian 12 container's packages (the compiler, git, curl, Python 3 and "
                              "what they depend on), each by version and SHA-256 from snapshot.debian.org "
                              "(PHASE-16 unit 7d round 2)"),
    ("container-user.sh", "the unprivileged user every build and test step runs as; as root, the "
                          "tests that expect a refused read or write fail (PHASE-16 unit 7d round 2)"),
    ("check-workflows.sh", "this check itself, so the workflows are verified by the pipeline they define"),
    ("flakiness-check.sh", "the specification's flakiness policy (PHASE-15 gate item 6): no retry, no "
                           "unregistered quarantine, no release-critical test quarantined"),
]

NIGHTLY_REQUIRED = [
    ("the broader Comet and Percolator version matrix", "nightly-version-matrix.sh"),
    ("a larger real dataset", "nightly-large-dataset.sh"),
    ("determinism comparisons", "nightly-determinism.sh"),
    ("performance metrics", "nightly-performance.sh"),
    ("the headless and native GUI test suites", "nightly-gui-tests.sh"),
    ("the Windows RAW search test", "nightly-windows-raw.sh"),
    ("a documentation link check", "nightly-linkcheck.sh"),
    ("verification that every managed tool URL and checksum in the manifest is still reachable and unchanged",
     "nightly-manifest-verify.sh"),
]

RELEASE_REQUIRED = [
    ("build the native packaged application with its bundled runtime", "release-package.sh"),
    ("compute release checksums", "release-checksums.sh"),
    ("run the clean-home packaged smoke test", "release-smoke.sh"),
    ("run Tier B canonical E2E on that exact artefact", "release-e2e-canonical.sh"),
    ("run the XML-capable full Limelight E2E", "release-e2e-limelight.sh"),
    ("run the no-XML compatibility E2E", "release-e2e-noxml.sh"),
    ("verify the tool download manifest", "nightly-manifest-verify.sh"),
    ("verify the strict documentation build", "docs-build.sh"),
    ("generate and publish the SBOM", "sbom.sh"),
    ("verify that no test bridge is present", "release-no-test-bridge.sh"),
    ("sign and notarise where infrastructure permits", "release-sign-notarise.sh"),
    ("publish only if every gate passes", "release-publish.sh"),
]

# Release steps the specification does not name, each with why it is there
# (PHASE-16 unit 9).
RELEASE_ALSO_REQUIRED = [
    ("toolchain.sh", "the pinned JDK (and on Windows WiX) for this runner, instead of a setup-java action"),
    ("python-env.sh", "the virtualenv the documentation build and the release scripts' Python need"),
    ("release-platform-checks.sh", "the product's replacing writes on this runner's file system and the "
                                   "pinned JDK's sun.jnu.encoding, measured on every runner"),
    ("dependency-scan.sh", "AC-REL-01 graded on the release itself: the SBOM the packages ship with, "
                           "queried against OSV with its canary (tier 1's ruling p16b-owner-1205, item 1)"),
    ("release-msi-tables.sh", "the built MSI's Binary and File tables printed on the Windows runner, "
                              "evidence for the owner's WiX (MS-RL) decision (docs/developer/licence_audit.rst)"),
    ("release-notices.sh", "every package carries LICENSE and the third-party notices, read from the built "
                           "package (tier 1's ruling p16b-owner-1205b, item 3: a release check fails when a "
                           "package lacks them)"),
]

# The release job's order (PHASE-16 unit 9, approved by the orchestrator
# 2026-12-01): the checks that need no package before the package, so that a
# runner with no package (macOS today) still reaches them; the end-to-end steps
# after everything that is not end-to-end; signing after them; publish last.
# The job stops at its first red step, so publish then runs only when every
# other step has passed.  Phase 16 unit 16e: the upload (a `uses:` step, so not
# in this list; release_upload_problems() places it) straight after the
# checksums, so the release directory is kept as soon as it is verified; then
# the dependency scan, over _build/sbom/cometgui-sbom.json as release-package.sh
# last generated it -- the release directory's CometGUI-<version>-sbom.cdx.json
# is a copy release-package.sh checks byte for byte, so the document scanned
# and the document shipped are the same bytes.  The licence notices check
# (Phase 16 unit 16f) beside the bridge check: both open the built package and
# grade what is in it.  The MSI's table listing
# (Windows only; the other runners say why not) after every check that is not
# end-to-end: it is evidence, and a listing that cannot read the MSI then
# costs no other check's evidence but the end-to-end steps'.
RELEASE_ORDER = [
    "toolchain.sh", "python-env.sh", "release-platform-checks.sh",
    "nightly-manifest-verify.sh", "docs-build.sh", "sbom.sh",
    "release-package.sh", "release-checksums.sh", "dependency-scan.sh",
    "release-smoke.sh", "release-no-test-bridge.sh", "release-notices.sh", "release-msi-tables.sh",
    "release-e2e-canonical.sh", "release-e2e-limelight.sh", "release-e2e-noxml.sh",
    "release-sign-notarise.sh", "release-publish.sh",
]

FORBIDDEN_IN_RUN = [
    ("|| true", "swallows a failure"),
    ("|| :", "swallows a failure"),
    ("; true", "swallows a failure"),
    ("set +e", "disables failure propagation"),
    ("git push", "a workflow that can push can publish, and what CometGUI publishes "
                 "is not a decision a workflow may make on its own (D-008)"),
    ("git remote", "same: the remote is configured by a person, not by a job"),
    ("|", "a pipeline hides the exit status of everything but the last command"),
    ("&&", "chained commands belong in a script"),
    (">", "redirection belongs in a script"),
]

# Tokens no workflow file may contain, comment lines excluded.  Applied to
# release.yml alone until 2026-08-30, which made "the release pipeline cannot
# publish" a property of one file: any other workflow could be handed the same
# credential and this gate would not have looked.  All three pre-existing
# workflows were checked against the widened scan before it was widened, and
# all three passed unchanged.
FORBIDDEN_TOKENS = [
    ("secrets.", "a workflow with a credential can publish, and where CometGUI is "
                 "published is a decision for a person (D-008), not for a job"),
    ("GITHUB_TOKEN", "same"),
    ("github.token", "same: the job's GITHUB_TOKEN by another name"),
    ("gh release", "same"),
    ("permissions: write", "same"),
    ("contents: write", "same"),
    ("id-token", "same"),
]

CHECKOUT_ACTION = "actions/checkout"
UPLOAD_ACTION = "actions/upload-artifact"

# `uses:` must be OWNER/REPO@<40 hex>.  The SHA half of this has NO exception:
# a tag is mutable and an action runs arbitrary code inside the job, which is
# the same argument that pins every build plugin to a version.
ACTION_PINNED_RE = re.compile(
    r"^([A-Za-z0-9][A-Za-z0-9._-]*/[A-Za-z0-9][A-Za-z0-9._-]*)@([0-9a-f]{40})$")

# Which actions a given workflow may use AT ALL, before pinning is considered.
# The default is checkout and nothing else; a file gets more only by being
# named here.  The two platform-verification jobs run on a machine this
# project cannot otherwise reach and exist to hand back a transcript, which is
# what the upload is for.  release.yml was deliberately absent until tier 1's
# ruling of 2026-12-05 (p16b-owner-1205, item 1; Phase 16 unit 16e): the
# release job keeps what it builds -- each runner's packages, SHA256SUMS and
# SBOM -- as run artefacts.  An artefact upload holds no credential and
# publishes nothing: the run's artefacts are visible only on its run page, and
# putting them on a public release page stays the owner's act.  "No secret, no
# token, no write permission, no push" still holds there (FORBIDDEN_TOKENS,
# check_permissions), and release_upload_problems() keeps that one upload to
# exactly what the ruling names.
DEFAULT_ALLOWED_ACTIONS = (CHECKOUT_ACTION,)
ALLOWED_ACTIONS = {
    "windows-percolator.yml": (CHECKOUT_ACTION, UPLOAD_ACTION),
    "macos-gatekeeper.yml": (CHECKOUT_ACTION, UPLOAD_ACTION),
    "release.yml": (CHECKOUT_ACTION, UPLOAD_ACTION),
}

# actions/upload-artifact v7.0.1: the commit that tag resolved to on
# 2026-08-30, the one commit every workflow uses it at.  A second commit,
# even a full SHA, is another action, read by nobody.
UPLOAD_PIN = "043fb46d1a93c77aae656e7c1c64a875d1fc6a0a"

# The release job's one upload (tier 1's ruling p16b-owner-1205, item 1): this
# runner's release directory -- its packages, SHA256SUMS and SBOM, which
# scripts/ci/release-package.sh makes and release-checksums.sh verifies to
# hold nothing else -- under a name that differs per runner, straight after
# the checksums step.  Kept for 7 days (the owner's answer of 2026-12-06,
# p16b-owner-1206; PHASE-16 unit 16l): retention-days is "7" exactly.  The
# parser does not type scalars, so `retention-days: 7` and `retention-days:
# "7"` are the same string here -- and the same to the action, which receives
# every `with:` value as a string -- and both are accepted; any other value,
# or none (the repository's default, up to 90 days), is refused.
RELEASE_WORKFLOW = "release.yml"
RELEASE_UPLOAD_PATH = "_build/release/"
RELEASE_UPLOAD_RETENTION_DAYS = "7"
RELEASE_UPLOAD_WITH = ("name", "path", "retention-days", "if-no-files-found")
RELEASE_UPLOAD_NAME_KEY = "${{ matrix.os }}"
RELEASE_UPLOAD_AFTER = "scripts/ci/release-checksums.sh"

# A permissions value no workflow and no job may give (check_permissions).
PERMISSION_VALUES_ALLOWED = ("read", "none")

# Step keys, and the one condition any step may carry.  `if` was not permitted
# at all until 2026-08-30; it is permitted now with exactly one value, on
# exactly one kind of step (see the check for why).
STEP_KEYS = ("name", "run", "uses", "with", "env", "working-directory", "if", "shell")
ALLOWED_IF = "always()"

# The pull-request job's container and its user (PHASE-16 unit 7d round 2,
# tier 1's option A).  The image by digest only: a tag moves, so a job pinned
# to one is not the job that was measured.  The default shell runs every step
# as the unprivileged build user; the two root steps that prepare the
# container are the only steps that may override it, and only with bash.
PR_WORKFLOW = "pull-request.yml"
PR_IMAGE_RE = re.compile(r"^docker\.io/library/debian@sha256:[0-9a-f]{64}$")
PR_BUILD_SHELL = "runuser -u cometgui -- bash --noprofile --norc -eo pipefail {0}"
PR_ROOT_SHELL = "bash"
PR_ROOT_PACKAGES = "scripts/ci/container-packages.sh"
PR_ROOT_USER = "scripts/ci/container-user.sh"

# The PIT mutation gate, its own job of parallel pieces (PHASE-16 unit 7d
# round 3; the owner's answer of 2026-11-30).  The split is the job's
# strategy.matrix.include and nothing else; the targets are pom.xml's.
PR_GATE_JOB = "gate"
PIT_JOB = "mutation"
PIT_SCRIPT = "scripts/ci/mutation-piece.sh"
PIT_RUN = "bash scripts/ci/mutation-piece.sh ${{ matrix.modules }}"
PIT_JOB_NAME = "PIT mutation gate -- ${{ matrix.modules }}"
PIT_TIMEOUT = "${{ matrix.timeout }}"
PIT_PIECE_KEYS = ("modules", "timeout")
PIT_TIMEOUT_MAX = 360          # GitHub's limit for one job on a hosted runner
PR_IMAGE_PREFIX = "docker.io/library/debian@sha256:"
MATRIX_EXPR_RE = re.compile(r"\$\{\{\s*matrix\.([A-Za-z0-9_-]+)\s*\}\}")

# Workflows the specification does not describe clause by clause still must not
# be able to become no-ops.  A file named here must exist and must still do the
# thing it exists to do; a workflow file NOT named here is fine and simply gets
# the generic checks.
REQUIRED_CONTENT = {
    "windows-percolator.yml": {
        "runner": "windows",
        "script": "scripts/ci/windows-percolator-verify.sh",
        "uploads": True,
        "permissions": {"contents": "read"},
        "why": "PHASE-00 gate item 8: no Windows binary in this project has ever been "
               "executed, and this workflow is the only thing that can put the checklist "
               "in docs/feasibility/windows-artefact.rst on a Windows machine.",
    },
    "macos-gatekeeper.yml": {
        "runner": "macos",
        "script": "scripts/ci/macos-gatekeeper-verify.sh",
        "uploads": True,
        "permissions": {"contents": "read"},
        "why": "PHASE-05 gate item 9: no macOS binary in this project has ever been "
               "executed, R-PLAT-04's quarantine removal has never met a real "
               "com.apple.quarantine attribute, and this workflow is the only thing that "
               "can put that question on a Mac.",
    },
}


def is_upload(uses) -> bool:
    """True for a step that uses the artifact-upload action, pinned or not."""
    return uses is not None and str(uses).split("@")[0] == UPLOAD_ACTION


def permission_problems(name: str, document) -> list[str]:
    """Every permissions: mapping in a workflow -- its own and each job's --
    may give read or none and nothing else.  The token scan caught
    `contents: write` and `permissions: write`, but not `packages: write` or
    `actions: write` on a job, each of which would hand the job's token a way
    to publish."""
    problems = []
    places = [(name, (document or {}).get("permissions"))]
    for job_id, job in ((document or {}).get("jobs") or {}).items():
        if isinstance(job, dict) and "permissions" in job:
            places.append((f"{name}/{job_id}", job.get("permissions")))
    for where, permissions in places:
        if permissions is None:
            continue
        if isinstance(permissions, dict):
            for scope, value in permissions.items():
                if str(value).strip() not in PERMISSION_VALUES_ALLOWED:
                    problems.append(
                        f"{where}: permissions gives {scope}: {value} -- a workflow or job may give "
                        f"{' or '.join(PERMISSION_VALUES_ALLOWED)} and nothing else; a write "
                        f"permission lets the job's token publish (D-008; the owner's answer of "
                        f"2026-12-02: no credential in any workflow)")
        else:
            problems.append(
                f"{where}: permissions is {permissions!r}, not a mapping of scopes to read or none; "
                f"a write permission lets the job's token publish")
    return problems


def release_upload_problems(rows) -> list[str]:
    """The release job keeps what it builds (tier 1's ruling of 2026-12-05,
    p16b-owner-1205, item 1): exactly one upload step, straight after
    release-checksums.sh, keeping _build/release/ -- this runner's packages,
    SHA256SUMS and SBOM, which release-package.sh and release-checksums.sh
    make hold nothing else -- under a name that differs per runner, with
    retention-days: 7 (the owner's answer of 2026-12-06, p16b-owner-1206),
    if-no-files-found: error, and no `if:`.  With no condition it runs only
    when every step above it passed, so a release directory whose checksums
    failed is never kept as if it were a release; it changes no step's
    verdict, and the steps after it still decide the job."""
    problems = []
    uploads = [i for i, row in enumerate(rows) if is_upload(row[4])]
    if len(uploads) != 1:
        return [f"{RELEASE_WORKFLOW}: {len(uploads)} step(s) use {UPLOAD_ACTION}; exactly one keeps "
                f"this runner's packages, SHA256SUMS and SBOM as run artefacts, straight after "
                f"{RELEASE_UPLOAD_AFTER} (tier 1's ruling p16b-owner-1205, item 1)"]
    i = uploads[0]
    job, _runner, step_name, _run, _uses, step = rows[i]
    where = f"{RELEASE_WORKFLOW}/{job}/{step_name}"
    if "if" in step:
        problems.append(
            f"{where}: the release upload carries if: {step['if']!r}. It carries no condition: "
            f"it then runs only when every step above it passed, so a release directory whose "
            f"checksums failed is never kept as if it were a release")
    given = step.get("with") if isinstance(step.get("with"), dict) else {}
    if sorted(given) != sorted(RELEASE_UPLOAD_WITH):
        problems.append(
            f"{where}: with: sets {sorted(given)}, not exactly {sorted(RELEASE_UPLOAD_WITH)} -- "
            f"the release upload keeps what the ruling names and is not tuned in passing")
    path = str(given.get("path") or "").strip()
    if path != RELEASE_UPLOAD_PATH:
        problems.append(
            f"{where}: keeps {path!r}, not {RELEASE_UPLOAD_PATH!r}. The release upload keeps the "
            f"release directory alone -- the packages, SHA256SUMS and SBOM -- never a log, a home "
            f"folder or anything that could hold a secret or a spectrum file")
    retention = given.get("retention-days")
    if str(retention or "").strip() != RELEASE_UPLOAD_RETENTION_DAYS:
        problems.append(
            f"{where}: retention-days is {retention!r}, not {RELEASE_UPLOAD_RETENTION_DAYS!r}. "
            f"The release artefacts are kept for 7 days (the owner's answer of 2026-12-06, "
            f"p16b-owner-1206), and docs/developer/releasing.rst tells the owner so")
    if str(given.get("if-no-files-found") or "").strip() != "error":
        problems.append(
            f"{where}: if-no-files-found is {given.get('if-no-files-found')!r}, not 'error'. An "
            f"empty artefact would look like a kept release to anyone reading the run later")
    if RELEASE_UPLOAD_NAME_KEY not in str(given.get("name") or ""):
        problems.append(
            f"{where}: the artefact's name {given.get('name')!r} does not carry "
            f"{RELEASE_UPLOAD_NAME_KEY}: the three runners would upload under one name, and only "
            f"one runner's release would be kept")
    before = rows[i - 1] if i > 0 and rows[i - 1][0] == job else None
    before_run = str(before[3] or "").split() if before else []
    if len(before_run) < 2 or before_run[:2] != ["bash", RELEASE_UPLOAD_AFTER]:
        problems.append(
            f"{where}: follows {(before[2] if before else None)!r}; it comes straight after the step "
            f"that runs {RELEASE_UPLOAD_AFTER}, so what it keeps is the release directory those "
            f"checksums were just written and verified over")
    return problems


# ==========================================================================
# The check
# ==========================================================================

def collect_steps(document, path: Path):
    """[(job, runs_on, step name, run command or None, uses or None)]"""
    jobs = document.get("jobs")
    if not isinstance(jobs, dict) or not jobs:
        raise ParseError(f"{path.name}: no jobs")
    rows = []
    for job_id, job in jobs.items():
        if not isinstance(job, dict):
            raise ParseError(f"{path.name}: job {job_id} is not a mapping")
        runs_on = job.get("runs-on")
        matrix = ((job.get("strategy") or {}).get("matrix") or {}) if isinstance(job.get("strategy"), dict) else {}
        runners = matrix.get("os") if isinstance(matrix.get("os"), list) else None
        label = ", ".join(runners) if runners else str(runs_on)
        steps = job.get("steps")
        if not isinstance(steps, list) or not steps:
            raise ParseError(f"{path.name}: job {job_id} has no steps")
        for step in steps:
            if not isinstance(step, dict):
                raise ParseError(f"{path.name}: job {job_id} has a step that is not a mapping")
            rows.append((job_id, label, step.get("name"), step.get("run"), step.get("uses"), step))
    return rows


# --- Maven's download retry on 429 and 503 (PHASE-16 unit 7d round 4) -------
# Tier 1's ruling of 2026-12-01 on Maven Central's "429 Too Many Requests":
# Maven's own HTTP transport retries a download on HTTP 429 and 503 ONLY,
# honours Retry-After, stops after a small fixed number of attempts with a
# bounded total wait, and is set ONCE, in .mvn/maven.config, so that this host,
# every harness sandbox and every runner job use the same setting.  It is a
# download retry, never a test retry (flakiness_check.py holds that side).
# This keeps the setting where it is and as narrow as it is: removed, widened
# to another status code, unbounded, given more attempts, overridden by a
# script or a workflow, or bypassed by switching Maven to another transport,
# each is red.  scripts/ci/maven-retry-proof.py shows the setting itself
# working against a local stub.
RETRY_PREFIX = "aether.connector.http.retryHandler."
RETRY_KEYS = ("serviceUnavailable", "count", "interval", "intervalMax")
RETRY_CODES = {"429", "503"}
RETRY_MAX_COUNT = 5
#: The bound on the total wait for one request: count x intervalMax, in ms.
RETRY_MAX_TOTAL_MS = 300_000
#: The floor on the same wait when the server sends no Retry-After: the sum of
#: min(n x interval, intervalMax) over the count, in ms.  Twice the 30.4 s of
#: 429 that Maven's defaults (5, 10, 15 s) lost to on runner run 46536764436;
#: a setting that waits less retries without outlasting what Central was seen
#: to do, which is the setting removed in all but name (the thirteenth
#: orchestrator's sign-off of unit 7d round 4: an interval of 1 s passed here
#: while maven-retry-proof.py's 45-second case went red).
RETRY_MIN_SPAN_MS = 60_000
#: The two scripts that name the properties for a reason: this check, and the
#: proof that removes them from a sandbox's copy to show the defaults.
RETRY_NAMERS = ("scripts/ci/check-workflows.py", "scripts/ci/maven-retry-proof.py")


def download_retry_problems(root: Path) -> list[str]:
    problems = []
    config = root / ".mvn" / "maven.config"
    if not config.is_file():
        return [".mvn/maven.config is missing: Maven's download retry on 429 and 503 is set there, "
                "once, for every mvn run"]
    found: dict[str, list[str]] = {}
    for raw in config.read_text(encoding="utf-8").splitlines():
        line = raw.strip()
        if not line or line.startswith("#"):
            continue
        for token in line.split():
            match = re.fullmatch(r"-D" + re.escape(RETRY_PREFIX) + r"([\w.]+)=(\S*)", token)
            if match:
                found.setdefault(match.group(1), []).append(match.group(2))
            elif "maven.resolver.transport" in token:
                problems.append(f".mvn/maven.config: {token} -- the download retry is set for Maven's "
                                "own HTTP transport; another transport would not read it")
    for key in RETRY_KEYS:
        if key not in found:
            problems.append(f".mvn/maven.config: no -D{RETRY_PREFIX}{key} -- Maven's download retry "
                            "on 429 and 503 is not set (tier 1's ruling of 2026-12-01)")
    for key, values in found.items():
        if key not in RETRY_KEYS:
            problems.append(f".mvn/maven.config: -D{RETRY_PREFIX}{key} -- only {', '.join(RETRY_KEYS)} "
                            "are set; anything else changes what is retried")
        elif len(values) > 1:
            problems.append(f".mvn/maven.config: -D{RETRY_PREFIX}{key} is set {len(values)} times; the "
                            "last would silently win")
    codes = found.get("serviceUnavailable", [""])[-1]
    if "serviceUnavailable" in found and set(codes.split(",")) != RETRY_CODES:
        problems.append(f".mvn/maven.config: the download retry answers {codes!r}; it retries HTTP 429 "
                        "and 503 only -- every other status fails at once")
    try:
        count = int(found.get("count", ["0"])[-1])
        interval = int(found.get("interval", ["0"])[-1])
        cap = int(found.get("intervalMax", ["0"])[-1])
    except ValueError:
        problems.append(".mvn/maven.config: a download retry count or interval is not a whole number")
    else:
        if "count" in found and not 1 <= count <= RETRY_MAX_COUNT:
            problems.append(f".mvn/maven.config: the download retry makes {count} attempt(s) more; a "
                            f"small fixed number is 1 to {RETRY_MAX_COUNT}")
        if "interval" in found and interval <= 0:
            problems.append(".mvn/maven.config: the download retry's interval is not positive")
        if "intervalMax" in found and (cap <= 0 or count * cap > RETRY_MAX_TOTAL_MS):
            problems.append(f".mvn/maven.config: the download retry may wait {count} x {cap} ms; the "
                            f"bound is {RETRY_MAX_TOTAL_MS // 1000} s in all")
        span = sum(min(n * interval, cap) for n in range(1, count + 1))
        if all(key in found for key in ("count", "interval", "intervalMax")) and \
                interval > 0 and cap > 0 and span < RETRY_MIN_SPAN_MS:
            problems.append(f".mvn/maven.config: with no Retry-After the download retry waits {span} ms "
                            f"in all; it must outlast at least {RETRY_MIN_SPAN_MS // 1000} s of 429 "
                            "(twice the 30 s Maven Central refused for on a runner)")
    for item in (".github", "scripts"):
        base = root / item
        if not base.is_dir():
            continue
        for path in sorted(base.rglob("*")):
            relative = path.relative_to(root).as_posix()
            if not path.is_file() or relative in RETRY_NAMERS or "__pycache__" in path.parts:
                continue
            data = path.read_bytes()
            if b"\0" in data:
                continue  # a binary file sets nothing
            text = data.decode("utf-8", errors="replace")
            for number, line in enumerate(text.splitlines(), 1):
                if RETRY_PREFIX in line or "maven.resolver.transport" in line:
                    problems.append(f"{relative}:{number}: sets Maven's download retry or transport "
                                    "itself; it is set once, in .mvn/maven.config")
    return problems


def check(root: Path, verbose: bool = True) -> int:
    problems: list[str] = []
    workflow_dir = root / ".github" / "workflows"
    spec = root / "specification.rst"
    spec_text = normalise(spec.read_text(encoding="utf-8")) if spec.is_file() else ""
    if not spec_text:
        problems.append("specification.rst is missing or empty; the required-step tables cannot be checked")

    def say(*args):
        if verbose:
            print(*args)

    if not workflow_dir.is_dir():
        print(f"check-workflows: no {workflow_dir}", file=sys.stderr)
        return EXIT_MISUSE
    discovered = discover_workflows(workflow_dir)

    # Discovery must not turn "the pipeline was deleted" into "there is nothing
    # to check", so presence is still required by name: the three the
    # specification describes, and any workflow with a required-content table.
    for name in REQUIRED_WORKFLOWS:
        if name not in discovered:
            problems.append(f"{name}: missing from .github/workflows/. The specification "
                            f"describes this pipeline; deleting the file is not a way to "
                            f"stop checking it.")
    for name, want in REQUIRED_CONTENT.items():
        if name not in discovered:
            problems.append(f"{name}: missing from .github/workflows/. {want['why']}")

    say(f"check-workflows: {len(discovered)} workflow file(s) discovered in "
        f".github/workflows/: {', '.join(discovered)}")

    documents, all_steps, texts = {}, {}, {}
    for name in discovered:
        path = workflow_dir / name
        text = texts[name] = path.read_text(encoding="utf-8")
        try:
            documents[name] = parse_yaml_subset(text)
            all_steps[name] = collect_steps(documents[name], path)
        except ParseError as exc:
            print(f"check-workflows: {name}: {exc}", file=sys.stderr)
            return EXIT_PARSE

        # Independent guard: the parser must not have skipped anything.
        # A literal space, not \s: \s also matches the newline, which would
        # count the `run:` of the `defaults:` block as a step and make these
        # counts disagree for a reason that has nothing to do with drift.
        raw_runs = len(re.findall(r"^[ ]+run: ", text, re.M))
        raw_uses = len(re.findall(r"^[ ]+uses: ", text, re.M))
        parsed_runs = sum(1 for r in all_steps[name] if r[3] is not None)
        parsed_uses = sum(1 for r in all_steps[name] if r[4] is not None)
        if (raw_runs, raw_uses) != (parsed_runs, parsed_uses):
            problems.append(
                f"{name}: the parser found {parsed_runs} run: and {parsed_uses} uses: keys but the "
                f"raw text has {raw_runs} and {raw_uses}. Something was skipped; this check is blind."
            )
        if "continue-on-error" in text:
            problems.append(f"{name}: contains continue-on-error. A check that cannot fail the "
                            f"pipeline is not a check.")
        say(f"check-workflows: {name}: {len(all_steps[name])} step(s), "
            f"{parsed_runs} run + {parsed_uses} uses (raw text agrees)")

    if not documents:
        for problem in problems:
            print(f"  * {problem}", file=sys.stderr)
        return EXIT_PROBLEMS

    # --- every run: is a single, existing, executable script ---------------
    scripts_used: dict[str, set[str]] = {name: set() for name in documents}
    for name, rows in all_steps.items():
        for job, _runner, step_name, run, uses, step in rows:
            if not step_name:
                problems.append(f"{name}/{job}: a step has no name")
            for key in step:
                if key not in STEP_KEYS:
                    problems.append(f"{name}/{job}/{step_name}: unexpected step key {key!r}")

            # An `if` on a check is a way to switch that check off without
            # deleting it, so there is exactly one permitted value and exactly
            # one kind of step that may carry it.  On an upload it does the
            # opposite of switching a check off: it makes a FAILING job still
            # hand back its evidence.
            if "if" in step:
                condition = "" if step["if"] is None else str(step["if"]).strip()
                if condition != ALLOWED_IF:
                    problems.append(
                        f"{name}/{job}/{step_name}: if is {condition!r}. The only condition any step "
                        f"may carry is {ALLOWED_IF!r}; anything else is a way to stop a check being "
                        f"able to fail the job without deleting the step."
                    )
                elif not is_upload(uses):
                    problems.append(
                        f"{name}/{job}/{step_name}: {ALLOWED_IF!r} is permitted only on a step that "
                        f"uses {UPLOAD_ACTION}, where it makes a failing job still upload its "
                        f"evidence. Here it would only make a check unable to fail the job."
                    )

            # `shell:` would let a step run as root in the pull-request
            # container, or in another shell anywhere, so it is an allowlist:
            # the two root preparation steps of the pull-request job, `bash`.
            if "shell" in step:
                parts_ = str(run or "").split()
                root_step = (name == PR_WORKFLOW and len(parts_) >= 2 and parts_[0] == "bash"
                             and parts_[1] in (PR_ROOT_PACKAGES, PR_ROOT_USER))
                if not root_step or str(step["shell"]).strip() != PR_ROOT_SHELL:
                    problems.append(
                        f"{name}/{job}/{step_name}: shell is {step['shell']!r}. Only the pull-request "
                        f"job's two root preparation steps ({PR_ROOT_PACKAGES}, {PR_ROOT_USER}) may "
                        f"override the job's shell, and only with {PR_ROOT_SHELL!r}; any other "
                        f"override runs a build or test step as root."
                    )

            if uses is not None:
                pinned = ACTION_PINNED_RE.match(str(uses))
                if not pinned:
                    problems.append(
                        f"{name}/{job}/{step_name}: uses {uses!r}, which is not OWNER/REPO pinned to "
                        f"a full 40-character commit SHA. A tag is mutable and an action runs "
                        f"arbitrary code inside the job; there is no exception to this."
                    )
                else:
                    allowed = ALLOWED_ACTIONS.get(name, DEFAULT_ALLOWED_ACTIONS)
                    if pinned.group(1) not in allowed:
                        problems.append(
                            f"{name}/{job}/{step_name}: uses {pinned.group(1)}, which is not in this "
                            f"workflow's allowlist {list(allowed)}. Every action is a third party "
                            f"with a shell in the job; a workflow gets one only by being named in "
                            f"ALLOWED_ACTIONS, deliberately."
                        )
                    elif pinned.group(1) == UPLOAD_ACTION and pinned.group(2) != UPLOAD_PIN:
                        problems.append(
                            f"{name}/{job}/{step_name}: uses {UPLOAD_ACTION} at commit "
                            f"{pinned.group(2)}, not {UPLOAD_PIN} (v7.0.1), the one commit every "
                            f"workflow uses it at. Another commit is another action, read by nobody."
                        )
                continue
            if run is None:
                problems.append(f"{name}/{job}/{step_name}: neither run: nor uses:")
                continue
            command = str(run).strip()
            if "${{" in command:
                job_doc = (documents[name].get("jobs") or {}).get(job) or {}
                keys = matrix_keys(job_doc)
                stripped = MATRIX_EXPR_RE.sub("", command)
                used = MATRIX_EXPR_RE.findall(command)
                if "${{" in stripped or not used or any(k not in keys for k in used):
                    problems.append(
                        f"{name}/{job}/{step_name}: run contains an expression other than "
                        f"${{{{ matrix.KEY }}}} of this job's own matrix ({sorted(keys)}); a run "
                        f"takes nothing from an event, a secret or another job")
                command = MATRIX_EXPR_RE.sub("MATRIX", command)
            if "\n" in command:
                problems.append(f"{name}/{job}/{step_name}: multi-line run block; put the logic in a script")
                continue
            for token, why in FORBIDDEN_IN_RUN:
                if token in command:
                    problems.append(f"{name}/{job}/{step_name}: run contains {token!r} -- {why}")
            parts = command.split()
            if len(parts) < 2 or parts[0] != "bash" or not parts[1].startswith("scripts/"):
                problems.append(
                    f"{name}/{job}/{step_name}: run is {command!r}; every step must be a single "
                    f"`bash scripts/...` invocation a person can run locally"
                )
                continue
            script = parts[1]
            target = root / script
            if not target.is_file():
                problems.append(f"{name}/{job}/{step_name}: names {script}, which does not exist")
                continue
            if not os.access(target, os.X_OK):
                problems.append(f"{name}/{job}/{step_name}: {script} is not executable")
            scripts_used[name].add(script)

    # --- required steps, cross-checked against specification.rst -----------
    def require(workflow: str, table, label: str):
        for row in table:
            clause, script = row[0], row[1]
            if spec_text and normalise(clause).lower() not in spec_text.lower():
                problems.append(
                    f"{label}: specification.rst no longer contains the clause "
                    f"{clause!r}. The specification was amended; this table and the workflow "
                    f"must be brought back into line deliberately."
                )
            if f"scripts/ci/{script}" not in scripts_used.get(workflow, set()):
                problems.append(
                    f"{label}: the specification requires {clause!r} but no step in {workflow} "
                    f"runs scripts/ci/{script}"
                )

    require("pull-request.yml", PR_REQUIRED, "pull-request pipeline")
    require("nightly.yml", NIGHTLY_REQUIRED, "nightly pipeline")
    require("release.yml", RELEASE_REQUIRED, "release pipeline")

    for script, why in PR_ALSO_REQUIRED:
        if f"scripts/ci/{script}" not in scripts_used.get("pull-request.yml", set()):
            problems.append(f"pull-request pipeline: no step runs scripts/ci/{script} ({why})")

    for script, why in RELEASE_ALSO_REQUIRED:
        if f"scripts/ci/{script}" not in scripts_used.get("release.yml", set()):
            problems.append(f"release pipeline: no step runs scripts/ci/{script} ({why})")
    release_runs = []
    for row in all_steps.get("release.yml", []):
        match = re.search(r"scripts/ci/([A-Za-z0-9_.-]+\.sh)", str(row[3] or ""))
        if match:
            release_runs.append(match.group(1))
    if release_runs != RELEASE_ORDER:
        problems.append(
            f"release pipeline: the steps run {release_runs}; the order is {RELEASE_ORDER} -- "
            f"no package before the checks that need none, publish last (PHASE-16 unit 9)")

    # --- the pull-request job: Debian 12 by digest, steps as the build user --
    if PR_WORKFLOW in documents:
        for job_id, job in (documents[PR_WORKFLOW].get("jobs") or {}).items():
            where = f"{PR_WORKFLOW}/{job_id}"
            container = job.get("container")
            image = container.get("image") if isinstance(container, dict) else None
            if image is None:
                problems.append(
                    f"{where}: no container: with an image. The build and test steps run in a "
                    f"Debian 12 container pinned by digest (tier 1, 2026-11-30); on the hosted "
                    f"runner's own image the real-binary tests meet another host's loader."
                )
            elif not PR_IMAGE_RE.match(str(image).strip()):
                problems.append(
                    f"{where}: the container image is {image!r}, not docker.io/library/debian@sha256: "
                    f"and a 64-hex digest. A tag moves; a job pinned to one is not the job that "
                    f"was measured."
                )
            shell = ((job.get("defaults") or {}).get("run") or {}).get("shell") \
                if isinstance(job.get("defaults"), dict) else None
            if shell is None or str(shell).strip() != PR_BUILD_SHELL:
                problems.append(
                    f"{where}: the job's default shell is {shell!r}, not {PR_BUILD_SHELL!r}. A "
                    f"job container runs its steps as root, and as root the refusals of a file "
                    f"made unreadable or unwritable, which the tests expect, do not happen."
                )
            sequence = []
            for step in job.get("steps") or []:
                if not isinstance(step, dict):
                    continue
                if step.get("uses") is not None:
                    sequence.append("checkout" if str(step["uses"]).split("@")[0] == CHECKOUT_ACTION
                                    else "uses")
                elif step.get("run") is not None:
                    parts_ = str(step["run"]).split()
                    sequence.append(parts_[1] if len(parts_) >= 2 else "run")
            first_runs = [s for s in sequence if s not in ("checkout", "uses")][:2]
            ok_order = (first_runs == [PR_ROOT_PACKAGES, PR_ROOT_USER]
                        and sequence.index(PR_ROOT_PACKAGES) > 0
                        and "checkout" in sequence[:sequence.index(PR_ROOT_PACKAGES)]
                        and "checkout" in sequence[sequence.index(PR_ROOT_PACKAGES) + 1:
                                                   sequence.index(PR_ROOT_USER)])
            if image is not None and PR_IMAGE_RE.match(str(image).strip()) and ok_order \
                    and str(shell).strip() == PR_BUILD_SHELL:
                say(f"check-workflows: {where}: in {image}; root only for {PR_ROOT_PACKAGES} and "
                    f"{PR_ROOT_USER}, every other step through `{PR_BUILD_SHELL}`")
            if not ok_order:
                problems.append(
                    f"{where}: the steps must begin checkout, {PR_ROOT_PACKAGES}, checkout, "
                    f"{PR_ROOT_USER} -- the packages (git among them) before the checkout that "
                    f"makes .git, and the build user before any build or test step; they are "
                    f"{sequence[:5]}"
                )

    # --- the PIT mutation gate: its own job, its pieces, the split ----------
    if PR_WORKFLOW in documents:
        problems.extend(check_pit_job(root, documents[PR_WORKFLOW], texts[PR_WORKFLOW], say))

    # --- a workflow with no clause table still cannot become a no-op -------
    for name, want in REQUIRED_CONTENT.items():
        if name not in documents:
            continue                       # already reported as missing above
        before = len(problems)
        rows = all_steps.get(name, [])
        runners = {str(row[1]) for row in rows}
        if not any(want["runner"] in runner for runner in runners):
            problems.append(
                f"{name}: no job runs on a {want['runner']} runner; the runners are "
                f"{sorted(runners)}. {want['why']}"
            )
        if want["script"] not in scripts_used.get(name, set()):
            problems.append(
                f"{name}: no step runs {want['script']}. {want['why']}"
            )
        uploads = [row for row in rows if is_upload(row[4])]
        if want["uploads"] and not uploads:
            problems.append(
                f"{name}: no step uploads an artifact. A verification whose transcript never "
                f"leaves the runner is not evidence of anything."
            )
        for row in uploads:
            condition = row[5].get("if")
            if condition is None or str(condition).strip() != ALLOWED_IF:
                problems.append(
                    f"{name}/{row[0]}/{row[2]}: the upload step's condition is {condition!r}, not "
                    f"{ALLOWED_IF!r}. Without it, a FAILING run is the one run whose transcript is "
                    f"never uploaded -- which is exactly the evidence a negative result needs."
                )
        permissions = (documents.get(name) or {}).get("permissions")
        if permissions != want["permissions"]:
            problems.append(
                f"{name}: permissions is {permissions!r}, expected {want['permissions']!r}"
            )
        if len(problems) == before:
            say(f"check-workflows: {name}: runs on {sorted(runners)}, runs {want['script']}, "
                f"uploads its transcript with `if: {ALLOWED_IF}`, permissions {permissions!r}")

    # --- stubs are for nightly and release only ----------------------------
    def is_stub(script: str) -> bool:
        path = root / script
        return path.is_file() and "stub-lib.sh" in path.read_text(encoding="utf-8")

    for script in sorted(scripts_used.get("pull-request.yml", set())):
        if is_stub(script):
            problems.append(
                f"pull-request pipeline: {script} is a stub (it exits 70 always). A stub in the "
                f"pull-request pipeline makes every pull request red for a reason nobody can fix."
            )

    # --- every build.sh stage is covered by the pull-request pipeline ------
    stage_ids, stage_scripts = build_sh_stages(root)
    covered: set[str] = set()
    for script in scripts_used.get("pull-request.yml", set()):
        path = root / script
        text = path.read_text(encoding="utf-8") if path.is_file() else ""
        for match in re.finditer(r"--only\s+([a-z,]+)", text):
            covered.update(match.group(1).split(","))
        for stage, invoked in stage_scripts.items():
            if Path(script).name in invoked:
                covered.add(stage)
    missing_stages = [stage for stage in stage_ids if stage not in covered]
    if missing_stages:
        problems.append(
            f"pull-request pipeline: scripts/build.sh has stage(s) {missing_stages} that no step "
            f"runs. The local gate and CI would then be checking different things."
        )
    say(f"check-workflows: scripts/build.sh has {len(stage_ids)} stage(s); the pull-request "
        f"pipeline covers {sorted(covered & set(stage_ids))}")

    # --- no workflow at all may be able to publish -------------------------
    # Comment lines are excluded so that a file may still EXPLAIN why it holds
    # no credential.  The scan is applied to every discovered workflow: a rule
    # that only release.yml has no secret says nothing about the file next to
    # it, which could be handed the same one.
    for name in sorted(documents):
        body = "\n".join(line for line in texts[name].splitlines()
                         if not line.lstrip().startswith("#"))
        for token, why in FORBIDDEN_TOKENS:
            if token in body:
                problems.append(f"{name}: contains {token!r} -- {why}")
        problems.extend(permission_problems(name, documents[name]))
    if "release.yml" in documents:
        permissions = (documents.get("release.yml") or {}).get("permissions")
        if permissions != {"contents": "read"}:
            problems.append(f"release.yml: permissions is {permissions!r}, expected {{contents: read}}")
        release_upload = release_upload_problems(all_steps.get("release.yml", []))
        problems.extend(release_upload)
        if not release_upload:
            say(f"check-workflows: release.yml keeps {RELEASE_UPLOAD_PATH} (packages, SHA256SUMS, SBOM) "
                f"in one upload per runner, straight after {RELEASE_UPLOAD_AFTER}, pinned to {UPLOAD_PIN[:12]}, "
                f"retention-days: {RELEASE_UPLOAD_RETENTION_DAYS}, if-no-files-found: error, no if:")
    say(f"check-workflows: {len(documents)} workflow(s) scanned for a credential, a token, a write "
        f"permission or a publish command -- none carries one; every permissions: gives read or none")

    # --- the non-Linux runners are named where the specification wants them
    nightly_runners = {row[1] for row in all_steps.get("nightly.yml", [])}
    release_runners = {row[1] for row in all_steps.get("release.yml", [])}
    if not any("windows" in r for r in nightly_runners):
        problems.append("nightly.yml: the specification requires the Windows RAW search test; "
                        "no job runs on a Windows runner")
    if not all(any(o in r for r in release_runners) for o in ("ubuntu", "windows", "macos")):
        problems.append("release.yml: the specification says 'for each tier-1 platform'; the matrix "
                        f"is {sorted(release_runners)}")
    pr_runners = {row[1] for row in all_steps.get("pull-request.yml", [])}
    if any(("windows" in r or "macos" in r) for r in pr_runners):
        problems.append("pull-request.yml: the specification scopes the pull-request integration "
                        "tests to Linux; a non-Linux runner here has never been verified")
    say(f"check-workflows: runners -- pull-request {sorted(pr_runners)}, "
        f"nightly {sorted(nightly_runners)}, release {sorted(release_runners)}")

    # --- the Debian 12 image's digest is written in pull-request.yml alone ---
    # The release job's Linux smoke runs in the same container (PHASE-16
    # unit 9 round 2); release-smoke.sh reads the image from pull-request.yml.
    # No other workflow and no script may write a second copy, which could
    # drift from the first and qualify a release in another image.
    digest_re = re.compile(re.escape(PR_IMAGE_PREFIX) + r"[0-9a-f]{64}")
    elsewhere = []
    for path in sorted((root / ".github" / "workflows").glob("*.yml")) + sorted((root / "scripts").rglob("*.sh")):
        if path.name == PR_WORKFLOW:
            continue
        if digest_re.search(path.read_text(encoding="utf-8", errors="replace")):
            elsewhere.append(str(path.relative_to(root)))
    if elsewhere:
        problems.append(
            f"the Debian 12 image's digest is written outside {PR_WORKFLOW}, in {', '.join(elsewhere)}: "
            f"it is written once, in the job {PR_GATE_JOB}'s container:, and everything else reads it there "
            f"(release-smoke.sh does)")
    smoke = root / "scripts" / "ci" / "release-smoke.sh"
    if smoke.is_file() and PR_WORKFLOW not in smoke.read_text(encoding="utf-8", errors="replace"):
        problems.append(
            f"scripts/ci/release-smoke.sh does not read the Debian 12 image from {PR_WORKFLOW}: the release "
            f"job's Linux smoke runs in the pull-request job's container (PHASE-16 unit 9 round 2)")

    retry_problems = download_retry_problems(root)
    problems += retry_problems
    if not retry_problems:
        say("check-workflows: .mvn/maven.config sets Maven's download retry on HTTP 429 and 503 "
            "only, bounded, and nothing overrides it")

    bash32_scripts, bash32_problems = BASH32.problems(root)
    problems += bash32_problems
    if not bash32_problems:
        say(f"check-workflows: the {len(bash32_scripts)} shell scripts the release workflow runs read "
            "the same under macOS's bash 3.2: no $( ) it ends elsewhere, no bash-4 construct but "
            f"the {len(BASH32.EXEMPT)} lines named as never run on macOS")

    if problems:
        print("\ncheck-workflows: FAILED", file=sys.stderr)
        for problem in problems:
            print(f"  * {problem}", file=sys.stderr)
        return EXIT_PROBLEMS

    say("\ncheck-workflows: PASSED -- every step names a script that exists and is executable, "
        "every clause\ncheck-workflows: the specification requires has a step, and every "
        "scripts/build.sh stage is covered.")
    return EXIT_OK


def matrix_keys(job) -> set:
    """The keys every strategy.matrix.include entry of a job has (or the
    matrix's own keys, for a matrix without include)."""
    matrix = ((job.get("strategy") or {}).get("matrix") or {}) if isinstance(job, dict) \
        and isinstance(job.get("strategy"), dict) else {}
    if not isinstance(matrix, dict):
        return set()
    include = matrix.get("include")
    if isinstance(include, list) and include and all(isinstance(e, dict) for e in include):
        keys = set(include[0])
        for entry in include[1:]:
            keys &= set(entry)
        return keys
    return {k for k in matrix if k != "include"}


def matrix_entries(job) -> list:
    """[{key: value}] -- a job's matrix include entries, or [{}] for no matrix."""
    matrix = ((job.get("strategy") or {}).get("matrix") or {}) if isinstance(job, dict) \
        and isinstance(job.get("strategy"), dict) else {}
    include = matrix.get("include") if isinstance(matrix, dict) else None
    if isinstance(include, list) and include and all(isinstance(e, dict) for e in include):
        return [{k: str(v) for k, v in entry.items()} for entry in include]
    return [{}]


def pom_target_globs(root: Path) -> list[str]:
    """pom.xml's <targetClasses> params, read as scripts/build.sh reads them."""
    pom = root / "pom.xml"
    text = pom.read_text(encoding="utf-8") if pom.is_file() else ""
    block = re.search(r"<targetClasses>(.*?)</targetClasses>", text, re.S)
    return re.findall(r"<param>([^<]*)</param>", block.group(1)) if block else []


def pom_modules(root: Path) -> list[str]:
    pom = root / "pom.xml"
    text = pom.read_text(encoding="utf-8") if pom.is_file() else ""
    block = re.search(r"<modules>(.*?)</modules>", text, re.S)
    return re.findall(r"<module>([^<]*)</module>", block.group(1)) if block else []


def module_switches_pit_on(root: Path, module: str) -> bool:
    pom = root / module / "pom.xml"
    return pom.is_file() and \
        "<cometgui.mutation.skip>false</cometgui.mutation.skip>" in pom.read_text(encoding="utf-8")


def source_packages(root: Path, module: str) -> set[str]:
    """The Java packages a module's main sources hold: every directory under
    src/main/java with at least one .java file in it that is not
    package-info.java or module-info.java.  An empty directory, or one with
    only a package comment, holds no package -- a class with code is what
    PIT mutates and what the grading grades (D-015)."""
    base = root / module / "src" / "main" / "java"
    found = set()
    if not base.is_dir():
        return found
    for path in base.rglob("*.java"):
        if path.is_file() and path.name not in ("package-info.java", "module-info.java"):
            found.add(".".join(path.parent.relative_to(base).parts))
    return found


def pit_glob_regex(glob: str):
    # PIT's own glob, as scripts/build.sh's grading reads it: '*' is any run
    # of characters, dots included.
    return re.compile("^" + "".join(".*" if c == "*" else "." if c == "?" else re.escape(c)
                                    for c in glob) + "$")


def check_pit_job(root: Path, document, text: str, say) -> list[str]:
    """The job `mutation` and the split.  Returns problems."""
    problems: list[str] = []
    where = f"{PR_WORKFLOW}/{PIT_JOB}"
    jobs = document.get("jobs") or {}

    # The digest is written once: the second job names the first's container
    # by alias.  Comment lines are not the workflow.
    body = [line for line in text.splitlines() if not line.lstrip().startswith("#")]
    written = sum(line.count(PR_IMAGE_PREFIX) for line in body)
    if written != 1:
        problems.append(
            f"{PR_WORKFLOW}: the container digest ({PR_IMAGE_PREFIX}...) is written {written} times; "
            f"it is written once, in the job {PR_GATE_JOB}'s container:, and every other job names "
            f"that container by alias, so that no two jobs can be measured in different images.")

    job = jobs.get(PIT_JOB)
    if not isinstance(job, dict):
        problems.append(
            f"{where}: no job {PIT_JOB!r}. The specification's 'PIT mutation tests for critical "
            f"packages' is a required merge gate of its own (the owner, 2026-11-30): the job that "
            f"runs it is gone.")
        return problems
    gate = jobs.get(PR_GATE_JOB)
    if str(job.get("name")) != PIT_JOB_NAME:
        problems.append(f"{where}: name is {job.get('name')!r}, not {PIT_JOB_NAME!r}; each piece's "
                        f"check is named by it, and the owner's required checks are those names.")
    if str(job.get("timeout-minutes")) != PIT_TIMEOUT:
        problems.append(f"{where}: timeout-minutes is {job.get('timeout-minutes')!r}, not "
                        f"{PIT_TIMEOUT!r}: each piece's timeout is its own, beside the piece.")
    strategy = job.get("strategy") if isinstance(job.get("strategy"), dict) else {}
    if str(strategy.get("fail-fast")) != "false":
        problems.append(f"{where}: strategy.fail-fast is {strategy.get('fail-fast')!r}, not false; one "
                        f"red piece would cancel the others, and a cancelled piece grades nothing.")
    matrix = strategy.get("matrix") if isinstance(strategy.get("matrix"), dict) else {}
    include = matrix.get("include")
    if set(matrix) != {"include"} or not isinstance(include, list) or not include \
            or not all(isinstance(e, dict) for e in include):
        problems.append(f"{where}: strategy.matrix must be exactly `include:`, a block sequence of "
                        f"pieces ({', '.join(PIT_PIECE_KEYS)}); it is {matrix!r}.")
        include = []
    pieces: list[list[str]] = []
    for n, entry in enumerate(include, start=1):
        if set(entry) != set(PIT_PIECE_KEYS):
            problems.append(f"{where}: piece {n} has keys {sorted(entry)}, not {list(PIT_PIECE_KEYS)}.")
        timeout = str(entry.get("timeout"))
        if not timeout.isdigit() or not 1 <= int(timeout) <= PIT_TIMEOUT_MAX:
            problems.append(f"{where}: piece {n}'s timeout is {entry.get('timeout')!r}, not a whole "
                            f"number of minutes from 1 to {PIT_TIMEOUT_MAX} (GitHub's limit).")
        pieces.append([m.strip() for m in str(entry.get("modules") or "").split(",") if m.strip()])

    # The steps: the gate job's provisioning, step for step, then the piece.
    def shape(step):
        return (step.get("name"), step.get("uses"), step.get("run"), step.get("shell"))
    gate_steps = [s for s in (gate or {}).get("steps") or [] if isinstance(s, dict)]
    provisioning = []
    for step in gate_steps:
        if str(step.get("run") or "").split()[1:2] == ["scripts/ci/maven-verify.sh"]:
            break
        provisioning.append(shape(step))
    steps = [s for s in job.get("steps") or [] if isinstance(s, dict)]
    if [shape(s) for s in steps[:-1]] != provisioning or not provisioning:
        problems.append(f"{where}: its steps before the piece are not the gate job's provisioning "
                        f"steps (every step before maven-verify.sh), step for step. PIT runs the "
                        f"modules' own tests, which read what those steps provide.")
    if not steps or str(steps[-1].get("run")) != PIT_RUN:
        problems.append(f"{where}: its last step must be {PIT_RUN!r} and nothing after it.")
    for job_id, other in jobs.items():
        if job_id == PIT_JOB or not isinstance(other, dict):
            continue
        for step in other.get("steps") or []:
            if isinstance(step, dict) and PIT_SCRIPT in str(step.get("run") or ""):
                problems.append(f"{PR_WORKFLOW}/{job_id}: runs {PIT_SCRIPT}; only the job "
                                f"{PIT_JOB!r} does, one piece per matrix entry.")

    # The split, against pom.xml's targets and the modules' own sources.
    globs = pom_target_globs(root)
    if not globs:
        problems.append(f"{where}: no <targetClasses> could be read out of pom.xml, so the split "
                        f"cannot be checked against it; it would pass vacuously.")
        return problems
    regexes = [(g, pit_glob_regex(g)) for g in globs]
    modules = pom_modules(root)

    def is_target(package):
        return any(rx.match(package + ".C") for _, rx in regexes)

    held = {m: {p for p in source_packages(root, m) if is_target(p)} for m in modules}
    piece_of: dict[str, int] = {}
    for n, members in enumerate(pieces, start=1):
        if not members:
            problems.append(f"{where}: piece {n} names no module.")
        for module in members:
            if module in piece_of:
                problems.append(f"{where}: {module} is named twice (piece {piece_of[module]} and "
                                f"piece {n}); its packages would be graded twice, and the split "
                                f"would not be a split.")
                continue
            piece_of[module] = n
            if module not in modules:
                problems.append(f"{where}: piece {n} names {module!r}, which is not a module of "
                                f"pom.xml.")
            elif not module_switches_pit_on(root, module):
                problems.append(f"{where}: piece {n} names {module}, which does not switch the "
                                f"mutation gate on; it is not a target.")
            elif not held.get(module):
                problems.append(f"{where}: piece {n} names {module}, whose sources hold no package "
                                f"under any <targetClasses> entry; it is not a target.")
    for module in modules:
        if module_switches_pit_on(root, module) and module not in piece_of:
            problems.append(f"{where}: {module} switches the mutation gate on and is in no piece, "
                            f"so no job runs its PIT.")
    homes: dict[str, set[int]] = {}
    for module, packages in held.items():
        for package in packages:
            homes.setdefault(package, set())
            if module in piece_of:
                homes[package].add(piece_of[module])
    for package in sorted(homes):
        owners = sorted(homes[package])
        holders = sorted(m for m, packages in held.items() if package in packages)
        if not owners:
            problems.append(f"{where}: target package {package} (sources in {', '.join(holders)}) is "
                            f"in no piece, so no job mutates it.")
        elif len(owners) > 1:
            problems.append(f"{where}: target package {package} is in {len(owners)} pieces "
                            f"({', '.join(str(o) for o in owners)}; sources in {', '.join(holders)}); "
                            f"each piece would grade a part of it, which D-015's per-package grading "
                            f"does not allow.")
    for glob, rx in regexes:
        if not any(rx.match(package + ".C") for package in homes):
            problems.append(f"{where}: the <targetClasses> entry {glob} matches no package with "
                            f"sources in any module; no piece can mutate it.")
    if not problems:
        say(f"check-workflows: {where}: {len(pieces)} piece(s) over {len(piece_of)} module(s) cover the "
            f"{len(homes)} target package(s) of pom.xml's {len(globs)} <targetClasses> entries, each "
            f"exactly once; timeouts {', '.join(str(e.get('timeout')) for e in include)} min; the "
            f"digest written once")
    return problems


def list_steps(root: Path, workflow: str) -> int:
    path = root / ".github" / "workflows" / workflow
    if not path.is_file():
        print(f"check-workflows: no {path}", file=sys.stderr)
        return EXIT_MISUSE
    try:
        rows = collect_steps(parse_yaml_subset(path.read_text(encoding="utf-8")), path)
    except ParseError as exc:
        print(f"check-workflows: {workflow}: {exc}", file=sys.stderr)
        return EXIT_PARSE
    document = parse_yaml_subset(path.read_text(encoding="utf-8"))
    jobs = document.get("jobs") or {}
    # A matrix job with include entries runs its whole step list once per
    # entry, with ${{ matrix.KEY }} replaced: so it is listed once per entry,
    # its job column naming the entry, and run-pipeline-locally.sh runs each.
    by_job: dict[str, list] = {}
    for row in rows:
        by_job.setdefault(row[0], []).append(row)
    for job_id, job_rows in by_job.items():
        entries = matrix_entries(jobs.get(job_id) or {})
        for entry in entries:
            label = job_id if not entry else f"{job_id} ({entry.get('modules') or ', '.join(entry.values())})"
            for job, runner, name, run, uses, _step in job_rows:
                kind = "run" if run is not None else "uses"
                value = run if run is not None else uses
                value = MATRIX_EXPR_RE.sub(lambda m: entry.get(m.group(1), m.group(0)), str(value))
                print(f"{label}\t{runner}\t{name}\t{kind}\t{value}")
    return EXIT_OK


# ==========================================================================
# --self-test
# ==========================================================================

def self_test(root: Path) -> int:
    work = root / "_build" / "workflow-selftest"
    if work.exists():
        shutil.rmtree(work)
    tree = work / "tree"
    tree.mkdir(parents=True)
    for item in (".github", "scripts"):
        shutil.copytree(root / item, tree / item, symlinks=True)
    # Maven's download retry on 429 and 503 is set in .mvn/maven.config.
    shutil.copytree(root / ".mvn", tree / ".mvn", symlinks=True)
    shutil.copy2(root / "specification.rst", tree / "specification.rst")
    # What the PIT split is checked against: pom.xml's targets, and each
    # module's POM (its mutation switch) and main sources (its packages).
    shutil.copy2(root / "pom.xml", tree / "pom.xml")
    for module in pom_modules(root):
        (tree / module).mkdir()
        if (root / module / "pom.xml").is_file():
            shutil.copy2(root / module / "pom.xml", tree / module / "pom.xml")
        if (root / module / "src" / "main" / "java").is_dir():
            shutil.copytree(root / module / "src" / "main" / "java", tree / module / "src" / "main" / "java")

    print(f"=== check-workflows --self-test: damaged copies under {tree} ===")
    print("The working tree is never touched.\n")

    pr = tree / ".github" / "workflows" / "pull-request.yml"
    rel = tree / ".github" / "workflows" / "release.yml"
    wp = tree / ".github" / "workflows" / "windows-percolator.yml"
    mg = tree / ".github" / "workflows" / "macos-gatekeeper.yml"
    ni = tree / ".github" / "workflows" / "nightly.yml"
    unknown = tree / ".github" / "workflows" / "an-unknown-workflow.yml"
    pristine_pr = pr.read_text(encoding="utf-8")
    pristine_ni = ni.read_text(encoding="utf-8")
    pristine_rel = rel.read_text(encoding="utf-8")
    pristine_wp = wp.read_text(encoding="utf-8")
    pristine_mg = mg.read_text(encoding="utf-8")

    results = []

    # Each case's OWN words (Phase 16 unit 16b): what the check must say about the defect that
    # case injects, each string required in what it printed.  A case graded on its exit code
    # alone passes when the damaged copy is red for any reason at all -- a parse error, a
    # missing file, another rule -- so a rule that stopped biting could hide behind an
    # unrelated red.  A case with no words here, and words no case used, fail the self-test.
    words = {
        "renamed script": ("names scripts/ci/traceability.sh, which does not exist",),
        "script not executable": ("scripts/ci/traceability.sh is not executable",),
        "required step deleted": ("requires 'dependency and security scanning' but no step in "
                                  "pull-request.yml runs scripts/ci/dependency-scan.sh",),
        "continue-on-error added": ("pull-request.yml: contains continue-on-error",),
        "|| true added to a run": ("SBOM generation and validation: run contains '|| true'",),
        "stub put in the PR pipeline": ("is a stub (it exits 70 always). A stub in the pull-request "
                                        "pipeline",),
        "secret added to release.yml": ("release.yml: contains 'secrets.'",),
        "git push added to release.yml": ("Publish, only if every gate above passed: run contains "
                                          "'git push'",),
        "release: publish before signing": ("'release-e2e-noxml.sh', 'release-publish.sh', "
                                            "'release-sign-notarise.sh']; the order is",),
        "container digest written in release.yml": ("the Debian 12 image's digest is written outside "
                                                    "pull-request.yml, in .github/workflows/release.yml",),
        "release: package before platform checks": ("['toolchain.sh', 'python-env.sh', 'release-package.sh', "
                                                    "'nightly-manifest-verify.sh'",),
        "YAML outside the parser's subset": ("pull-request.yml: line ", "value starts with '|'"),
        "unknown workflow, absent script": ("an-unknown-workflow.yml/extra/Run a script that does not "
                                            "exist: names scripts/ci/no-such-script-at-all.sh, which "
                                            "does not exist",),
        # Since Phase 16 unit 16e release.yml may use the upload (tier 1's ruling p16b-owner-1205,
        # item 1), so the case that used it there now uses it where it is still not allowlisted.
        "upload-artifact used in nightly.yml": ("nightly.yml/linux/Upload a log: uses "
                                                "actions/upload-artifact, which is not in this "
                                                "workflow's allowlist",),
        "upload-artifact used in pull-request.yml": ("pull-request.yml/gate/Upload a log: uses "
                                                     "actions/upload-artifact, which is not in this "
                                                     "workflow's allowlist",),
        "release upload pinned to a tag": ("release.yml/qualify/Keep this runner's packages, SHA256SUMS "
                                           "and SBOM as run artefacts: uses 'actions/upload-artifact@v7', "
                                           "which is not OWNER/REPO pinned to a full 40-character commit SHA",),
        "release upload pinned to a branch": ("release.yml/qualify/Keep this runner's packages, SHA256SUMS "
                                              "and SBOM as run artefacts: uses "
                                              "'actions/upload-artifact@main', which is not OWNER/REPO "
                                              "pinned to a full 40-character commit SHA",),
        "release upload at another commit": ("release.yml/qualify/Keep this runner's packages, SHA256SUMS "
                                             "and SBOM as run artefacts: uses actions/upload-artifact at "
                                             "commit ea165f8d65b6e75b540449e92b4886f43607fa02, not "
                                             "043fb46d1a93c77aae656e7c1c64a875d1fc6a0a",),
        "release upload removed": ("release.yml: 0 step(s) use actions/upload-artifact; exactly one keeps",),
        "release upload made a second time": ("release.yml: 2 step(s) use actions/upload-artifact; exactly "
                                              "one keeps",),
        "release upload keeps _build/": ("as run artefacts: keeps '_build/', not '_build/release/'",),
        "release upload: if-no-files-found dropped": ("as run artefacts: with: sets ['name', 'path', "
                                                      "'retention-days'], not exactly",
                                                      "as run artefacts: if-no-files-found is None, not "
                                                      "'error'"),
        "release upload: retention-days dropped": ("as run artefacts: with: sets ['if-no-files-found', "
                                                   "'name', 'path'], not exactly",
                                                   "as run artefacts: retention-days is None, not '7'"),
        "release upload: retention-days 90": ("as run artefacts: retention-days is '90', not '7'",),
        "release upload: if: always() added": ("as run artefacts: the release upload carries if: 'always()'",),
        "release upload: one name for all runners": ("as run artefacts: the artefact's name 'cometgui-release' "
                                                     "does not carry ${{ matrix.os }}",),
        "release upload moved before the checksums": ("as run artefacts: follows 'Build the native packaged "
                                                      "application with its bundled runtime'; it comes "
                                                      "straight after the step that runs "
                                                      "scripts/ci/release-checksums.sh",),
        "GITHUB_TOKEN added to release.yml": ("release.yml: contains 'GITHUB_TOKEN'",),
        "github.token added to release.yml": ("release.yml: contains 'github.token'",),
        "write permission on the release job": ("release.yml/qualify: permissions gives packages: write",),
        "contents: write in release.yml": ("release.yml: contains 'contents: write'",
                                           "release.yml: permissions gives contents: write"),
        "dependency scan removed from release.yml": ("release pipeline: no step runs "
                                                     "scripts/ci/dependency-scan.sh (AC-REL-01 graded on "
                                                     "the release itself",),
        "release: dependency scan before the SBOM": ("['toolchain.sh', 'python-env.sh', "
                                                     "'release-platform-checks.sh', "
                                                     "'nightly-manifest-verify.sh', 'docs-build.sh', "
                                                     "'dependency-scan.sh', 'release-package.sh', "
                                                     "'release-checksums.sh', 'sbom.sh'",),
        "MSI table listing removed from release.yml": ("release pipeline: no step runs "
                                                       "scripts/ci/release-msi-tables.sh",),
        "licence notices check removed from release.yml": ("release pipeline: no step runs "
                                                           "scripts/ci/release-notices.sh (every package "
                                                           "carries LICENSE",),
        "upload action pinned to a tag": ("uses 'actions/upload-artifact@v7', which is not OWNER/REPO "
                                          "pinned to a full 40-character commit SHA",),
        "if: with a value other than always()": ("if is 'false'. The only condition any step may carry "
                                                 "is 'always()'",),
        "if: always() moved onto a run step": ("Windows Percolator checklist "
                                               "(docs/feasibility/windows-artefact.rst): 'always()' is "
                                               "permitted only on a step that uses "
                                               "actions/upload-artifact",),
        "secret added to the Windows workflow": ("windows-percolator.yml: contains 'secrets.'",),
        "transcript upload step deleted": ("windows-percolator.yml: no step uploads an artifact",),
        "if: always() dropped from the upload": ("windows-percolator.yml/verify/Upload the transcript, "
                                                 "whether the checklist passed or failed: the upload "
                                                 "step's condition is None, not 'always()'",),
        "Windows job moved to ubuntu-latest": ("windows-percolator.yml: no job runs on a windows runner",),
        "verification step points elsewhere": ("windows-percolator.yml: no step runs "
                                               "scripts/ci/windows-percolator-verify.sh",),
        "macOS transcript upload step deleted": ("macos-gatekeeper.yml: no step uploads an artifact",),
        "if: always() dropped from the macOS upload": ("macos-gatekeeper.yml/verify/Upload the "
                                                       "transcript, whether the check passed or "
                                                       "failed: the upload step's condition is None, "
                                                       "not 'always()'",),
        "macOS job moved to ubuntu-latest": ("macos-gatekeeper.yml: no job runs on a macos runner",),
        "macOS verification step points elsewhere": ("macos-gatekeeper.yml: no step runs "
                                                     "scripts/ci/macos-gatekeeper-verify.sh",),
        "PR container image by a tag alone": ("pull-request.yml/gate: the container image is 'debian:12', "
                                              "not docker.io/library/debian@sha256:",),
        "PR container removed": ("pull-request.yml/gate: no container: with an image",),
        "PR default shell removed (all root)": ("pull-request.yml/gate: the job's default shell is None",),
        "shell: bash on a build step (root)": ("Compile, format, static analysis, unit tests, coverage, "
                                               "ArchUnit: shell is 'bash'",),
        "PR root packages step removed": ("pull-request.yml/gate: the steps must begin checkout, "
                                          "scripts/ci/container-packages.sh, checkout",
                                          "pull-request.yml/mutation: its steps before the piece are not "
                                          "the gate job's provisioning steps"),
        "PR second checkout (.git) removed": ("pull-request.yml/gate: the steps must begin checkout, "
                                              "scripts/ci/container-packages.sh, checkout",
                                              "pull-request.yml/mutation: the steps must begin checkout"),
        "PIT piece removed (domain)": ("cometgui-domain switches the mutation gate on and is in no piece",),
        "PIT module named in two pieces": ("cometgui-domain is named twice (piece 1 and piece 2)",),
        "PIT target package in two pieces": ("target package org.cometgui.domain.build is in 2 pieces",),
        "PIT piece names a non-target module": ("piece 2 names cometgui-ui, which does not switch the "
                                                "mutation gate on",),
        "PIT job removed": ("pull-request.yml/mutation: no job 'mutation'",),
        "PIT job's container removed": ("pull-request.yml/mutation: no container: with an image",),
        "PIT job's build user removed (root)": ("pull-request.yml/mutation: the job's default shell is None",),
        "PIT container digest written twice": ("the container digest (docker.io/library/debian@sha256:...) "
                                               "is written 2 times",),
        "PIT piece removed, empty dirs elsewhere": ("target package org.cometgui.domain.build (sources in "
                                                    "cometgui-domain) is in no piece",),
        "download retry removed": ("no -Daether.connector.http.retryHandler.serviceUnavailable",),
        "download retry on 500 as well": ("the download retry answers '429,500,503'",),
        "download retry with no wait bound": ("no -Daether.connector.http.retryHandler.intervalMax",),
        "download retry count raised to 20": ("the download retry makes 20 attempt(s) more",),
        "download retry's interval shrunk to 1 s": ("with no Retry-After the download retry waits 6000 ms "
                                                    "in all",),
        "Maven switched to the wagon transport": ("-Dmaven.resolver.transport=wagon -- the download retry",),
        "download retry overridden by a script": ("scripts/ci/maven-verify.sh:",
                                                  "sets Maven's download retry or transport itself"),
        "bash 3.2: run 10's here-doc in $( )": ("scripts/ci/release-platform-checks.sh:",
                                                "a $( ) that bash 3.2 reads differently"),
        "bash 3.2: round 2's case in $( )": ("scripts/ci/release-platform-checks.sh:",
                                             "a $( ) that bash 3.2 reads differently"),
        "bash 3.2: a quoted comment in $( )": ("scripts/ci/release-checksums.sh:",
                                               "a $( ) that bash 3.2 reads differently"),
        "bash 3.2: declare -A in a release script": ("scripts/ci/release-e2e.sh:",
                                                     "'declare -A seen=()' -- declare/local -A"),
        "bash 3.2: mapfile in a script it starts": ("scripts/ci/a-new-helper.sh:2: 'mapfile -t lines < "
                                                    "/dev/null'",),
        "bash 3.2: an exemption excusing nothing": ("bash32_compat.EXEMPT: scripts/build.sh mapfile "
                                                    "'mapfile -t reports' excuses nothing",),
    }
    graded_labels = []

    def run_check():
        """The check over the damaged copy, and every word it wrote to stderr (its problems)."""
        said = io.StringIO()
        with contextlib.redirect_stderr(said):
            code = check(tree, verbose=False)
        return code, said.getvalue()

    def grade(label, code, said, expected, own):
        """None when the case bit with its own words, else why not -- a HARNESS FAILURE."""
        if code != expected:
            if code == EXIT_OK:
                return "HARNESS FAILURE -- the check PASSED with the defect present"
            return f"HARNESS FAILURE -- exit {code}, not the {expected} this defect means"
        if not own:
            return "HARNESS FAILURE -- this case has no words of its own to require"
        missing = [w for w in own if w not in said]
        if missing:
            lines = [line.strip() for line in said.splitlines() if line.strip()
                     and line.strip() != "check-workflows: FAILED"]
            first = next((line for line in lines if line.startswith("*")), lines[0] if lines else "nothing")
            return (f"HARNESS FAILURE -- red for another reason: '{missing[0]}' is not in what the "
                    f"check said (first: {first[:160]})")
        return None

    def case(label, damage, undo, expected):
        damage()
        try:
            code, said = run_check()
        finally:
            undo()
        graded_labels.append(label)
        why = grade(label, code, said, expected, words.get(label, ()))
        ok = why is None
        results.append(ok)
        print(f"  {'ok  ' if ok else 'FAIL'} {label:<38} exit {code} (expected {expected})"
              f"{'' if ok else '  ' + why}")

    def restore():
        pr.write_text(pristine_pr, encoding="utf-8")
        rel.write_text(pristine_rel, encoding="utf-8")
        wp.write_text(pristine_wp, encoding="utf-8")
        mg.write_text(pristine_mg, encoding="utf-8")
        ni.write_text(pristine_ni, encoding="utf-8")
        if unknown.exists():
            unknown.unlink()

    target = tree / "scripts" / "ci" / "traceability.sh"
    case("renamed script",
         lambda: target.rename(target.with_name("traceability-RENAMED.sh")),
         lambda: target.with_name("traceability-RENAMED.sh").rename(target),
         EXIT_PROBLEMS)

    case("script not executable",
         lambda: target.chmod(0o644),
         lambda: target.chmod(0o755),
         EXIT_PROBLEMS)

    case("required step deleted",
         lambda: pr.write_text(
             pristine_pr.replace(
                 "      - name: Dependency and security scanning (OSV)\n"
                 "        run: bash scripts/ci/dependency-scan.sh\n", ""),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("continue-on-error added",
         lambda: pr.write_text(
             pristine_pr.replace("        run: bash scripts/ci/test-gates.sh",
                                 "        continue-on-error: true\n        run: bash scripts/ci/test-gates.sh"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("|| true added to a run",
         lambda: pr.write_text(
             pristine_pr.replace("run: bash scripts/ci/sbom.sh",
                                 "run: bash scripts/ci/sbom.sh || true"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    # The specimen must BE a stub, or this case proves nothing: nightly-determinism.sh
    # was the specimen until Phase 15 unit 7 made it real, and nightly-windows-raw.sh
    # until Phase 16 unit 11 made it real (the Windows Thermo RAW smoke test).
    # nightly-gui-tests.sh stays a stub while no runner provides a display, and the
    # precondition below turns this self-test red, saying so, the day it does not.
    specimen = "nightly-gui-tests.sh"
    specimen_is_stub = "stub-lib.sh" in (tree / "scripts" / "ci" / specimen).read_text(encoding="utf-8")
    print(f"  {'ok  ' if specimen_is_stub else 'FAIL'} {'the stub specimen is a stub':<38} "
          f"scripts/ci/{specimen} {'references' if specimen_is_stub else 'NO LONGER references'} stub-lib.sh")
    case("stub put in the PR pipeline",
         lambda: pr.write_text(
             pristine_pr.replace("run: bash scripts/ci/integration-tests.sh",
                                 f"run: bash scripts/ci/{specimen}"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("secret added to release.yml",
         lambda: rel.write_text(
             pristine_rel.replace("      - name: Compute release checksums",
                                  "      - name: Compute release checksums\n"
                                  "        env:\n"
                                  "          TOKEN: ${{ secrets.PUBLISH_TOKEN }}"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("git push added to release.yml",
         lambda: rel.write_text(
             pristine_rel.replace("run: bash scripts/ci/release-publish.sh",
                                  "run: git push origin main"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("release: publish before signing",
         lambda: rel.write_text(
             pristine_rel.replace("run: bash scripts/ci/release-sign-notarise.sh", "run: bash scripts/ci/SWAP.sh")
             .replace("run: bash scripts/ci/release-publish.sh", "run: bash scripts/ci/release-sign-notarise.sh")
             .replace("run: bash scripts/ci/SWAP.sh", "run: bash scripts/ci/release-publish.sh"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    image_line = next(line for line in pristine_pr.splitlines()
                      if line.strip().startswith("image: docker.io/library/debian@sha256:"))
    case("container digest written in release.yml",
         lambda: rel.write_text(pristine_rel + "\n# the smoke's image:" + image_line.strip() + "\n", encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("release: package before platform checks",
         lambda: rel.write_text(
             pristine_rel.replace("run: bash scripts/ci/release-platform-checks.sh", "run: bash scripts/ci/SWAP.sh")
             .replace("run: bash scripts/ci/release-package.sh", "run: bash scripts/ci/release-platform-checks.sh")
             .replace("run: bash scripts/ci/SWAP.sh", "run: bash scripts/ci/release-package.sh"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("YAML outside the parser's subset",
         lambda: pr.write_text(
             pristine_pr.replace("        run: bash scripts/ci/sbom.sh",
                                 "        run: |\n          bash scripts/ci/sbom.sh\n          echo done"),
             encoding="utf-8"),
         restore, EXIT_PARSE)

    # ------------------------------------------------------------------
    # Discovery.  Before .github/workflows/ was listed rather than named, a
    # file like this one was read by nothing: every check below it could be
    # broken and this gate stayed green.
    # ------------------------------------------------------------------
    unknown_yaml = (
        "# A workflow no table in check-workflows.py knows about.\n"
        "name: an-unknown-workflow\n"
        "\n"
        "on:\n"
        "  workflow_dispatch:\n"
        "\n"
        "permissions:\n"
        "  contents: read\n"
        "\n"
        "jobs:\n"
        "  extra:\n"
        "    name: Extra\n"
        "    runs-on: ubuntu-latest\n"
        "    timeout-minutes: 10\n"
        "    steps:\n"
        "      - name: Run a script that does not exist\n"
        "        run: bash scripts/ci/no-such-script-at-all.sh\n"
    )
    case("unknown workflow, absent script",
         lambda: unknown.write_text(unknown_yaml, encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    # ------------------------------------------------------------------
    # The per-file action allowlist, and pinning with no exception.
    # ------------------------------------------------------------------
    # Until Phase 16 unit 16e the case here was "upload-artifact used in release.yml".  Tier 1's
    # ruling of 2026-12-05 (p16b-owner-1205, item 1) admitted that one upload, so the allowlist is
    # shown biting where the upload is still refused -- the nightly and the pull-request workflow
    # -- at the very commit release.yml may use, so only the allowlist can make them red.
    stray_upload = ("      - name: Upload a log\n"
                    "        uses: actions/upload-artifact@" + UPLOAD_PIN + "\n"
                    "        with:\n"
                    "          name: a-log\n"
                    "          path: _build/\n"
                    "          if-no-files-found: error\n"
                    "\n")
    case("upload-artifact used in nightly.yml",
         lambda: ni.write_text(
             pristine_ni.replace("      - name: Documentation link check\n",
                                 stray_upload + "      - name: Documentation link check\n", 1),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("upload-artifact used in pull-request.yml",
         lambda: pr.write_text(
             pristine_pr.replace("      - name: Dependency and security scanning (OSV)\n",
                                 stray_upload + "      - name: Dependency and security scanning (OSV)\n", 1),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("upload action pinned to a tag",
         lambda: wp.write_text(
             pristine_wp.replace(
                 "uses: actions/upload-artifact@043fb46d1a93c77aae656e7c1c64a875d1fc6a0a",
                 "uses: actions/upload-artifact@v7"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    # ------------------------------------------------------------------
    # The release job keeps what it builds (Phase 16 unit 16e; tier 1's ruling
    # p16b-owner-1205, item 1) -- and only that, only there, only at the one
    # pinned commit, with no credential.
    # ------------------------------------------------------------------
    release_upload = ("      - name: Keep this runner's packages, SHA256SUMS and SBOM as run artefacts\n"
                      "        uses: actions/upload-artifact@" + UPLOAD_PIN + "\n"
                      "        with:\n"
                      "          name: cometgui-release-${{ matrix.os }}\n"
                      "          path: _build/release/\n"
                      "          retention-days: 7\n"
                      "          if-no-files-found: error\n")
    release_upload_ok = release_upload in pristine_rel
    print(f"  {'ok  ' if release_upload_ok else 'FAIL'} {'the release upload is there to damage':<38} "
          f"{'found in release.yml' if release_upload_ok else 'NOT FOUND in release.yml as written here'}")
    pinned_line = "uses: actions/upload-artifact@" + UPLOAD_PIN

    def damaged_release(old, new, count=1):
        return lambda: rel.write_text(pristine_rel.replace(old, new, count), encoding="utf-8")

    case("release upload pinned to a tag",
         damaged_release(pinned_line, "uses: actions/upload-artifact@v7"),
         restore, EXIT_PROBLEMS)
    case("release upload pinned to a branch",
         damaged_release(pinned_line, "uses: actions/upload-artifact@main"),
         restore, EXIT_PROBLEMS)
    # A full-length 40-hex commit that is not the pin: pinned, and still another action.
    case("release upload at another commit",
         damaged_release(pinned_line, "uses: actions/upload-artifact@ea165f8d65b6e75b540449e92b4886f43607fa02"),
         restore, EXIT_PROBLEMS)
    case("release upload removed",
         damaged_release(release_upload, ""),
         restore, EXIT_PROBLEMS)
    case("release upload made a second time",
         damaged_release(release_upload, release_upload + "\n" + release_upload.replace(
             "Keep this runner's", "Keep again this runner's")),
         restore, EXIT_PROBLEMS)
    case("release upload keeps _build/",
         damaged_release("          path: _build/release/\n", "          path: _build/\n"),
         restore, EXIT_PROBLEMS)
    case("release upload: if-no-files-found dropped",
         damaged_release("          if-no-files-found: error\n\n      - name: Dependency", "\n      - name: Dependency"),
         restore, EXIT_PROBLEMS)
    case("release upload: retention-days dropped",
         damaged_release("          retention-days: 7\n", ""),
         restore, EXIT_PROBLEMS)
    case("release upload: retention-days 90",
         damaged_release("          retention-days: 7\n", "          retention-days: 90\n"),
         restore, EXIT_PROBLEMS)
    case("release upload: if: always() added",
         damaged_release(pinned_line + "\n", pinned_line + "\n        if: always()\n"),
         restore, EXIT_PROBLEMS)
    case("release upload: one name for all runners",
         damaged_release("name: cometgui-release-${{ matrix.os }}", "name: cometgui-release"),
         restore, EXIT_PROBLEMS)

    def upload_before_checksums():
        moved = pristine_rel.replace(release_upload + "\n", "", 1).replace(
            "      - name: Compute release checksums\n",
            release_upload + "\n      - name: Compute release checksums\n", 1)
        rel.write_text(moved, encoding="utf-8")
    case("release upload moved before the checksums", upload_before_checksums, restore, EXIT_PROBLEMS)

    case("GITHUB_TOKEN added to release.yml",
         damaged_release("        run: bash scripts/ci/dependency-scan.sh\n",
                         "        env:\n          GH_TOKEN: ${{ env.GITHUB_TOKEN }}\n"
                         "        run: bash scripts/ci/dependency-scan.sh\n"),
         restore, EXIT_PROBLEMS)
    case("github.token added to release.yml",
         damaged_release("        run: bash scripts/ci/dependency-scan.sh\n",
                         "        env:\n          GH_TOKEN: ${{ github.token }}\n"
                         "        run: bash scripts/ci/dependency-scan.sh\n"),
         restore, EXIT_PROBLEMS)
    case("write permission on the release job",
         damaged_release("    runs-on: ${{ matrix.os }}\n",
                         "    runs-on: ${{ matrix.os }}\n    permissions:\n      packages: write\n"),
         restore, EXIT_PROBLEMS)
    case("contents: write in release.yml",
         damaged_release("permissions:\n  contents: read\n", "permissions:\n  contents: write\n"),
         restore, EXIT_PROBLEMS)
    case("dependency scan removed from release.yml",
         damaged_release("      - name: Dependency and security scanning (OSV) of the SBOM the packages ship with\n"
                         "        run: bash scripts/ci/dependency-scan.sh\n\n", ""),
         restore, EXIT_PROBLEMS)

    def scan_before_sbom():
        rel.write_text(pristine_rel.replace("run: bash scripts/ci/sbom.sh", "run: bash scripts/ci/SWAP.sh")
                       .replace("run: bash scripts/ci/dependency-scan.sh", "run: bash scripts/ci/sbom.sh")
                       .replace("run: bash scripts/ci/SWAP.sh", "run: bash scripts/ci/dependency-scan.sh"),
                       encoding="utf-8")
    case("release: dependency scan before the SBOM", scan_before_sbom, restore, EXIT_PROBLEMS)
    case("MSI table listing removed from release.yml",
         damaged_release("        run: bash scripts/ci/release-msi-tables.sh\n",
                         "        run: bash scripts/ci/docs-build.sh\n"),
         restore, EXIT_PROBLEMS)
    case("licence notices check removed from release.yml",
         damaged_release("      - name: Verify that the package carries LICENSE and the third-party notices\n"
                         "        run: bash scripts/ci/release-notices.sh\n\n", ""),
         restore, EXIT_PROBLEMS)

    # ------------------------------------------------------------------
    # The `if:` allowlist: one value, one kind of step.
    # ------------------------------------------------------------------
    case("if: with a value other than always()",
         lambda: wp.write_text(
             pristine_wp.replace("        if: always()", "        if: false"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("if: always() moved onto a run step",
         lambda: wp.write_text(
             pristine_wp.replace("        if: always()\n", "").replace(
                 "        run: bash scripts/ci/windows-percolator-verify.sh",
                 "        if: always()\n"
                 "        run: bash scripts/ci/windows-percolator-verify.sh"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    # ------------------------------------------------------------------
    # The publish scan, now applied to every workflow rather than to
    # release.yml alone.
    # ------------------------------------------------------------------
    case("secret added to the Windows workflow",
         lambda: wp.write_text(
             pristine_wp.replace(
                 "        run: bash scripts/ci/windows-percolator-verify.sh",
                 "        env:\n"
                 "          TOKEN: ${{ secrets.PUBLISH_TOKEN }}\n"
                 "        run: bash scripts/ci/windows-percolator-verify.sh"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    # ------------------------------------------------------------------
    # Four ways to leave the Windows workflow in place while making it
    # prove nothing.  REQUIRED_CONTENT exists for exactly these.
    # ------------------------------------------------------------------
    case("transcript upload step deleted",
         lambda: wp.write_text(
             pristine_wp[:pristine_wp.index(
                 "      - name: Upload the transcript")].rstrip() + "\n",
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("if: always() dropped from the upload",
         lambda: wp.write_text(
             pristine_wp.replace("        if: always()\n", ""),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("Windows job moved to ubuntu-latest",
         lambda: wp.write_text(
             pristine_wp.replace("runs-on: windows-latest", "runs-on: ubuntu-latest"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("verification step points elsewhere",
         lambda: wp.write_text(
             pristine_wp.replace("run: bash scripts/ci/windows-percolator-verify.sh",
                                 "run: bash scripts/ci/docs-build.sh"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    # ------------------------------------------------------------------
    # The same four ways of leaving a platform-verification workflow in
    # place while making it prove nothing, applied to the macOS one.  It is
    # the only thing in this repository that can answer PHASE-05 gate item
    # 9, and it has never run, so a defect in it would be invisible for as
    # long as it takes someone to open a pull request.
    # ------------------------------------------------------------------
    case("macOS transcript upload step deleted",
         lambda: mg.write_text(
             pristine_mg[:pristine_mg.index(
                 "      - name: Upload the transcript")].rstrip() + "\n",
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("if: always() dropped from the macOS upload",
         lambda: mg.write_text(
             pristine_mg.replace("        if: always()\n", ""),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("macOS job moved to ubuntu-latest",
         lambda: mg.write_text(
             pristine_mg.replace("runs-on: macos-latest", "runs-on: ubuntu-latest"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("macOS verification step points elsewhere",
         lambda: mg.write_text(
             pristine_mg.replace("run: bash scripts/ci/macos-gatekeeper-verify.sh",
                                 "run: bash scripts/ci/docs-build.sh"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    # ------------------------------------------------------------------
    # The pull-request job's Debian 12 container and its build user
    # (PHASE-16 unit 7d round 2).  Six ways to keep the steps and lose what
    # the container is for: the image by a moving tag, no container at all,
    # every step as root (the default shell gone, or one build step's shell
    # overridden), the packages step gone, and the checkout that makes .git
    # gone.
    # ------------------------------------------------------------------
    image_line = next(line for line in pristine_pr.splitlines()
                      if line.strip().startswith("image: docker.io/library/debian@sha256:"))
    case("PR container image by a tag alone",
         lambda: pr.write_text(pristine_pr.replace(image_line, "      image: debian:12"), encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    # The gate job's container and default shell are anchored and the job
    # mutation names them by alias, so removing one from the gate job writes
    # it out literally in the job mutation: only the gate job loses it.
    gate_container = "    container: &debian-12-container\n" + image_line + "\n"
    gate_defaults = "    defaults: &build-user\n      run:\n        shell: " + PR_BUILD_SHELL + "\n"
    case("PR container removed",
         lambda: pr.write_text(pristine_pr.replace(gate_container, "")
                               .replace("    container: *debian-12-container\n",
                                        "    container:\n" + image_line + "\n"),
                               encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("PR default shell removed (all root)",
         lambda: pr.write_text(
             pristine_pr.replace(gate_defaults, "")
             .replace("    defaults: *build-user\n",
                      "    defaults:\n      run:\n        shell: " + PR_BUILD_SHELL + "\n"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("shell: bash on a build step (root)",
         lambda: pr.write_text(
             pristine_pr.replace("        run: bash scripts/ci/maven-verify.sh",
                                 "        shell: bash\n        run: bash scripts/ci/maven-verify.sh"),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("PR root packages step removed",
         lambda: pr.write_text(
             pristine_pr.replace("        shell: bash\n        run: bash " + PR_ROOT_PACKAGES + "\n", "", 1)
             .replace("      - name: Debian 12 container -- the build's packages, pinned, from "
                      "snapshot.debian.org (as root)\n", "", 1),
             encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    second_checkout = ("      - name: Check out the repository again, as a git repository\n"
                       "        uses: actions/checkout@")
    case("PR second checkout (.git) removed",
         lambda: pr.write_text(
             re.sub(re.escape(second_checkout) + r"[0-9a-f]{40}\n", "", pristine_pr), encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    # ------------------------------------------------------------------
    # The PIT mutation gate's job and its split (PHASE-16 unit 7d round 3).
    def piece(module):
        return (f"          # {module}: not yet measured on a runner; 360 for the measuring run.\n"
                f"          - modules: {module}\n            timeout: 360\n")
    domain_piece = re.search(r"(?m)^          # cometgui-domain:.*\n          - modules: cometgui-domain\n"
                             r"            timeout: [0-9]+\n", pristine_pr)
    domain_piece = domain_piece.group(0) if domain_piece else piece("cometgui-domain")
    case("PIT piece removed (domain)",
         lambda: pr.write_text(pristine_pr.replace(domain_piece, ""), encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("PIT module named in two pieces",
         lambda: pr.write_text(pristine_pr.replace("          - modules: cometgui-provenance\n",
                                                   "          - modules: cometgui-provenance,cometgui-domain\n"),
                               encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    # A class of one of cometgui-domain's own packages, put in cometgui-process.
    split_package = sorted(source_packages(tree, "cometgui-domain"))[0]
    split_file = (tree / "cometgui-process" / "src" / "main" / "java"
                  / Path(*split_package.split(".")) / "Split.java")
    split_made = []

    def put_split():
        for parent in reversed(split_file.parents):
            if not parent.exists():
                parent.mkdir()
                split_made.append(parent)
        split_file.write_text(f"package {split_package};\n\nfinal class Split {{}}\n", encoding="utf-8")

    def take_split():
        split_file.unlink()
        for made in reversed(split_made):
            made.rmdir()
        split_made.clear()
    case("PIT target package in two pieces",
         put_split, take_split, EXIT_PROBLEMS)

    case("PIT piece names a non-target module",
         lambda: pr.write_text(pristine_pr.replace(domain_piece, domain_piece + piece("cometgui-ui")),
                               encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    mutation_job = pristine_pr[pristine_pr.find("\n  " + PIT_JOB + ":\n"):]
    case("PIT job removed",
         lambda: pr.write_text(pristine_pr.replace(mutation_job, "\n"), encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("PIT job's container removed",
         lambda: pr.write_text(pristine_pr.replace("    container: *debian-12-container\n", ""),
                               encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("PIT job's build user removed (root)",
         lambda: pr.write_text(pristine_pr.replace("    defaults: *build-user\n", ""), encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    case("PIT container digest written twice",
         lambda: pr.write_text(pristine_pr.replace("    container: *debian-12-container\n",
                                                   "    container:\n" + image_line + "\n"),
                               encoding="utf-8"),
         restore, EXIT_PROBLEMS)

    # An empty directory, and one with only a package comment, are not a
    # package: with the domain piece gone (and the domain module's switch
    # turned off, so that only its packages can say it is missing),
    # directories for every domain package in another piece's module must not
    # make them look covered.
    domain_java = tree / "cometgui-domain" / "src" / "main" / "java"
    decoys = [tree / "cometgui-process" / "src" / "main" / "java" / d.relative_to(domain_java)
              for d in sorted({f.parent for f in domain_java.rglob("*.java")})]
    decoys_made = []

    domain_pom = tree / "cometgui-domain" / "pom.xml"
    pristine_domain_pom = domain_pom.read_text(encoding="utf-8")

    def put_decoys():
        pr.write_text(pristine_pr.replace(domain_piece, ""), encoding="utf-8")
        domain_pom.write_text(pristine_domain_pom.replace(
            "<cometgui.mutation.skip>false</cometgui.mutation.skip>",
            "<cometgui.mutation.skip>true</cometgui.mutation.skip>"), encoding="utf-8")
        for n, decoy in enumerate(decoys):
            for parent in reversed([decoy] + list(decoy.parents)):
                if not parent.exists():
                    parent.mkdir()
                    decoys_made.append(parent)
            if n == 0:
                (decoy / "package-info.java").write_text("package org.cometgui.domain;\n", encoding="utf-8")

    def take_decoys():
        restore()
        domain_pom.write_text(pristine_domain_pom, encoding="utf-8")
        (decoys[0] / "package-info.java").unlink()
        for made in reversed(decoys_made):
            made.rmdir()
        decoys_made.clear()
    case("PIT piece removed, empty dirs elsewhere",
         put_decoys, take_decoys, EXIT_PROBLEMS)

    # Maven's download retry on 429 and 503 (unit 7d round 4): removed, widened
    # to another status code, unbounded, given many more attempts, switched to
    # another transport, and overridden by a script, each red.
    mvn_config = tree / ".mvn" / "maven.config"
    pristine_config = mvn_config.read_text(encoding="utf-8")
    retry_lines = [line for line in pristine_config.splitlines(keepends=True)
                   if line.startswith("-D" + RETRY_PREFIX)]

    def put_config(text):
        return lambda: mvn_config.write_text(text, encoding="utf-8")

    def take_config():
        mvn_config.write_text(pristine_config, encoding="utf-8")

    case("download retry removed",
         put_config("".join(line for line in pristine_config.splitlines(keepends=True)
                            if line not in retry_lines)),
         take_config, EXIT_PROBLEMS)
    case("download retry on 500 as well",
         put_config(pristine_config.replace("serviceUnavailable=429,503",
                                            "serviceUnavailable=429,500,503")),
         take_config, EXIT_PROBLEMS)
    case("download retry with no wait bound",
         put_config("".join(line for line in pristine_config.splitlines(keepends=True)
                            if "retryHandler.intervalMax=" not in line)),
         take_config, EXIT_PROBLEMS)
    case("download retry count raised to 20",
         put_config(re.sub(r"retryHandler\.count=\d+", "retryHandler.count=20", pristine_config)),
         take_config, EXIT_PROBLEMS)
    case("download retry's interval shrunk to 1 s",
         put_config(re.sub(r"retryHandler\.interval=\d+", "retryHandler.interval=1000", pristine_config)),
         take_config, EXIT_PROBLEMS)
    case("Maven switched to the wagon transport",
         put_config(pristine_config + "-Dmaven.resolver.transport=wagon\n"),
         take_config, EXIT_PROBLEMS)
    verify_script = tree / "scripts" / "ci" / "maven-verify.sh"
    pristine_verify = verify_script.read_text(encoding="utf-8")
    case("download retry overridden by a script",
         lambda: verify_script.write_text(
             pristine_verify + "export MAVEN_ARGS=-D" + RETRY_PREFIX + "count=50\n", encoding="utf-8"),
         lambda: verify_script.write_text(pristine_verify, encoding="utf-8"), EXIT_PROBLEMS)
    # Not a damaged copy, so not counted as one: a precondition, like the stub
    # specimen's, without which "download retry removed" removed nothing.
    retry_damage_ok = len(retry_lines) == len(RETRY_KEYS)
    print(f"  {'ok  ' if retry_damage_ok else 'FAIL'} {'the retry lines were found to damage':<38} "
          f"{len(retry_lines)} of {len(RETRY_KEYS)}")

    # macOS's bash 3.2 (unit 10c round 3): release run 10's here-document and
    # round 2's case put back inside $( ), a comment with a quote there,
    # declare -A, a new script using mapfile, and an exemption excusing nothing.
    edited = {}

    def edit(relative, old_text, new_text):
        def damage():
            path = tree / relative
            text = path.read_text(encoding="utf-8")
            edited.setdefault(path, text)
            if old_text not in text:
                raise SystemExit(f"check-workflows --self-test: {relative} no longer holds "
                                 f"{old_text!r} to damage")
            path.write_text(text.replace(old_text, new_text, 1), encoding="utf-8")
        return damage

    def unedit():
        for path, text in edited.items():
            path.write_text(text, encoding="utf-8")
        edited.clear()
        helper = tree / "scripts" / "ci" / "a-new-helper.sh"
        if helper.exists():
            helper.unlink()

    platform_checks = "scripts/ci/release-platform-checks.sh"
    case("bash 3.2: run 10's here-doc in $( )",
         lambda: (edit(platform_checks, """    cat > "${dir}/green.txt" <<'TRANSCRIPT'\n""",
                       """    green="$(cat <<'TRANSCRIPT'\n""")(),
                  edit(platform_checks, """TRANSCRIPT\n    green="$(cat "${dir}/green.txt")"\n""",
                       """TRANSCRIPT\n)"\n""")()),
         unedit, EXIT_PROBLEMS)
    case("bash 3.2: round 2's case in $( )",
         edit(platform_checks, """| names_not_in "${known}")\"""",
              """| while read -r name; do case " ${known} " in *" ${name} "*) ;; *) printf ' %s' "${name}" ;; esac; done)\""""),
         unedit, EXIT_PROBLEMS)
    case("bash 3.2: a quoted comment in $( )",
         edit("scripts/ci/release-checksums.sh", "set -Eeuo pipefail\n",
              "set -Eeuo pipefail\nwhere=\"$(pwd # the runner's\n)\"\n"),
         unedit, EXIT_PROBLEMS)
    case("bash 3.2: declare -A in a release script",
         edit("scripts/ci/release-e2e.sh", "set -Eeuo pipefail\n",
              "set -Eeuo pipefail\ndeclare -A seen=()\n"),
         unedit, EXIT_PROBLEMS)

    def a_new_helper():
        (tree / "scripts" / "ci" / "a-new-helper.sh").write_text(
            "#!/usr/bin/env bash\nmapfile -t lines < /dev/null\n", encoding="utf-8")
        edit("scripts/ci/release-package.sh", "set -Eeuo pipefail\n",
             "set -Eeuo pipefail\nbash \"${SCRIPT_DIR}/a-new-helper.sh\"\n")()
    case("bash 3.2: mapfile in a script it starts", a_new_helper, unedit, EXIT_PROBLEMS)
    case("bash 3.2: an exemption excusing nothing",
         edit("scripts/build.sh", "mapfile -t reports", "reports+=( ) # was mapfile, reports"),
         unedit, EXIT_PROBLEMS)

    # Controls on the grader itself (Phase 16 unit 16b): a case whose defect was not injected,
    # and a red graded against another case's words, must each be a HARNESS FAILURE -- never
    # a case that bit.
    def grader_control(label, damage, undo, own, must):
        damage()
        try:
            code, said = run_check()
        finally:
            undo()
        why = grade(label, code, said, EXIT_PROBLEMS, own) or ""
        ok = "HARNESS FAILURE" in why and must in why
        results.append(ok)
        print(f"  {'ok  ' if ok else 'FAIL'} {label:<38} {why[:110] if why else 'GRADED AS A CASE THAT BIT'}")

    grader_control("grader: a defect not injected", lambda: None, lambda: None,
                   words["continue-on-error added"], "PASSED with the defect present")
    grader_control("grader: a red with another's words",
                   lambda: pr.write_text(
                       pristine_pr.replace("        run: bash scripts/ci/test-gates.sh",
                                           "        continue-on-error: true\n"
                                           "        run: bash scripts/ci/test-gates.sh"),
                       encoding="utf-8"),
                   restore, words["script not executable"], "red for another reason")
    unworded = [label for label in graded_labels if label not in words]
    unused = [label for label in words if label not in graded_labels]
    words_ok = not unworded and not unused and len(set(graded_labels)) == len(graded_labels)
    results.append(words_ok)
    print(f"  {'ok  ' if words_ok else 'FAIL'} {'every case has its own words':<38} "
          f"{len(graded_labels)} case(s), {len(words)} set(s) of words"
          f"{'' if words_ok else f'; no words: {unworded}; words no case used: {unused}'}")

    control = check(tree, verbose=False)
    control_ok = control == EXIT_OK
    results.append(control_ok)
    print(f"  {'ok  ' if control_ok else 'FAIL'} {'control-undamaged-copy':<38} exit {control} (expected 0)")

    if all(results) and specimen_is_stub and retry_damage_ok and release_upload_ok:
        print(f"\ncheck-workflows: self-test OK -- {len(graded_labels)} damaged copies rejected, "
              f"each with its own words, the undamaged one accepted, and the grader's 2 controls "
              f"reported as HARNESS FAILURES.")
        return EXIT_OK
    print("\ncheck-workflows: SELF-TEST FAILED -- a damaged copy was accepted or red without its "
          "own words (a HARNESS FAILURE), the undamaged one was rejected, the stub specimen is no "
          "longer a stub, or the download retry's lines were not found to damage.", file=sys.stderr)
    return EXIT_UNFALSIFIABLE


def main(argv: list[str]) -> int:
    here = Path(__file__).resolve().parent
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--root", default=str(here.parent.parent))
    parser.add_argument("--list-steps", default=None, metavar="WORKFLOW")
    parser.add_argument("--self-test", action="store_true")
    args = parser.parse_args(argv)
    root = Path(args.root).resolve()
    if args.list_steps:
        return list_steps(root, args.list_steps)
    if args.self_test:
        return self_test(root)
    return check(root)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
