#!/usr/bin/env python3
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 The CometGUI authors.
#
# This program is free software: you can redistribute it and/or modify it
# under the terms of the GNU General Public License, version 3, as published
# by the Free Software Foundation. It is distributed WITHOUT ANY WARRANTY;
# without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
# PARTICULAR PURPOSE. See the GNU General Public License for details.
#
# The full licence is the LICENSE file at the root of this repository. If it
# is missing, see <https://www.gnu.org/licenses/gpl-3.0.html>.
#
# SPDX-License-Identifier: GPL-3.0-only
"""Prove that nothing in the tree reads the whole proteome or the old fixture.

Phase 16 unit 5e (``phases/PHASE-16-release.rst``, *The CI fixture*: "after
step 7 nothing in the tree depends on the whole proteome"). One fixture, made
by ``scripts/fixtures/fetch-fixture.sh`` (``scratch/fixture-ci`` by default),
is what every test, script, gate and job reads. This check is red when any of
them reads, instead:

* ``UP000005640_9606.fasta``, the UniProt human reference proteome the
  committed FASTA was cut from, by name (rule ``PROTEOME``);
* a file cut from it, or an output of a search against it, by the digest that
  identifies it: the proteome's SHA-256 ``2329a517...``, its ``.gz``'s
  ``cf49a88c...``, its first 1,000 records' ``5005d961...`` and the old
  fixture's digest ``8b704dcb...``, by which the goldens of a search against it
  were keyed (rule ``DIGEST``);
* the old local fixture directory ``scratch/fixture`` -- written as a path, or
  joined from ``scratch`` and ``"fixture"`` (rule ``OLD-FIXTURE``).

**The one allowed exception** is ``fixture-fasta.sh verify --source``, the proof
that the committed FASTA can be rebuilt from its source. It is run by hand
(``fixtures/human-k562-subset/ATTRIBUTION.txt``) and named here, not pattern-
matched away: ``scripts/fixtures/fixture-fasta.sh`` and
``scripts/fixtures/fixture_fasta.py`` are exempt as the exception, and any
other file that runs either of them with ``--source`` is red (rule
``EXCEPTION-RUN``) -- a test, gate or job that ran the proof would depend on
the proteome.

**Reading, not mentioning: the rule.** A file is read *as code* unless it is in
one of the MENTIONS classes below, and in code only comments are mentions:

* in ``.java`` files, ``//`` and ``/* */`` comments (string literals are code);
* in shell, Python, YAML, TOML, properties and similar files, whole lines
  whose first character other than a blank is ``#``;
* in XML, ``<!-- -->`` comments.

Everything else in a file in scope -- a string literal, a command, a usage
text, a harness precondition, a ``die`` message, a docstring -- is code, and a
pattern in it is a reader. So a test helper that opens the proteome, a harness
that requires ``scratch/fixture`` and a script that pins a cut's digest are all
red, wherever in the tree they are added.

**The MENTIONS classes**, each named, each a file that records rather than
reads:

* documentation: every ``*.rst`` (``handoffs/``, ``phases/``, ``docs/``,
  ``DECISIONS.rst``, ``STATUS.rst``) and ``CLAUDE.md``;
* the committed FASTA's own derivation: ``fixtures/human-k562-subset/``'s
  ``ATTRIBUTION.txt`` and ``accessions.tsv``, and
  ``scripts/fixtures/fixture-acceptance.json``, which records the measured
  series of sizes against the source;
* dated records: the reviewed goldens and their review records under
  ``cometgui-app/src/test/resources/goldens/`` (their provenance text), and
  ``cometgui-results/.../real-k562/PROVENANCE.txt``;
* Phase 00's and the spikes' evidence: ``scripts/feasibility/`` (all but
  ``run_scientific_path.sh``, which is in scope) and ``scripts/spikes/``, which
  no test, gate or job runs -- and three rules below keep it so;
* this check itself, ``scripts/fixtures/no_proteome.py`` and
  ``scripts/fixtures/check-no-proteome.sh``;
* the printed text of a CI stub that exits 70 without doing anything: a
  ``--waits-for`` or ``--meanwhile`` argument line in a ``scripts/ci/`` step
  that hands over to ``stub-lib.sh``, and a quoted copy of such a line (the
  hardening harness injects into one). It reads nothing; unit 7 rewrites it.

**What keeps the exempt evidence unrun.** Three scripts in the exempt classes
read the proteome or the old fixture if run whole. In scope:

* a file whose code names ``fetch_ephemeral_input.py`` must also pass it
  ``--spectra-only`` (without it the fetcher fetches the proteome into
  ``scratch/fixture``) -- rule ``INDIRECT``;
* a file whose code names ``limelight_upload_spike.py`` must also pass it
  ``--only artefacts`` (its converter stage reads the proteome) -- ``INDIRECT``;
* no file's code may name ``pdv_mztab_spike.py`` (it reads ``scratch/fixture``)
  -- ``INDIRECT``;
* ``scripts/feasibility/comet.params`` names the proteome as its
  ``database_name``; ``run_scientific_path.sh``, its one user, must replace
  that line before Comet reads it -- rule ``COMET-PARAMS``.

**What it does not establish.** It reads the text of the tree, not what a
program does: a reader handed the proteome's path from outside the tree (an
environment variable set by hand), or a file cut from it under another name
whose digest is pinned nowhere, is not found. The files it reads are the
tracked ones and the untracked ones git does not ignore; ``scratch/`` and
``_build/`` are ignored and never read.

Usage::

    no_proteome.py [--root DIR]        # the tree; exit 0 green, 1 red
    no_proteome.py --self-test         # every planted reader red, the tree green

Exit status: 0 green; 1 a reader found (each named: file, line, rule, text);
2 misuse; 7 a self-test case misbehaved.
"""

import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]

# ------------------------------------------------------------------ patterns --

PROTEOME = re.compile(r"UP000005640")
DIGESTS = {
    "2329a517": "the whole proteome's SHA-256",
    "cf49a88c": "the whole proteome's .gz SHA-256",
    "5005d961": "the SHA-256 of the proteome's first 1,000 records",
    "8b704dcb": "the old fixture's digest (scratch/fixture's spectra and the proteome)",
}
DIGEST = re.compile(r"(?<![0-9a-fA-F])(" + "|".join(DIGESTS) + r")", re.IGNORECASE)
# scratch/fixture as a path, but not scratch/fixture-ci, scratch/fixtures, ...
# Quotes and braces may break the path in a shell word: "${ROOT}/scratch"/fixture,
# ${SCRATCH}/fixture, 'scratch'/'fixture'.
OLD_PATH = re.compile(r"scratch[\"'}]*[/\\]+[\"'{]*fixture(?![\w.-])", re.IGNORECASE)
# scratch joined to "fixture": "scratch", "fixture" / SCRATCH, "fixture" /
# resolve("scratch").resolve("fixture") / Path("scratch") / "fixture"
OLD_JOIN = re.compile(r"scratch[^\n]{0,40}?[\"']fixture[\"']", re.IGNORECASE)
EXCEPTION_RUN = re.compile(r"(fixture-fasta\.sh|fixture_fasta\.py)[^\n]*--source")

EXCEPTION_FILES = (
    "scripts/fixtures/fixture-fasta.sh",
    "scripts/fixtures/fixture_fasta.py",
)
SELF_FILES = (
    "scripts/fixtures/no_proteome.py",
    "scripts/fixtures/check-no-proteome.sh",
)
DERIVATION_FILES = (
    "fixtures/human-k562-subset/ATTRIBUTION.txt",
    "fixtures/human-k562-subset/accessions.tsv",
    "scripts/fixtures/fixture-acceptance.json",
)
DATED_FILES = ("cometgui-results/src/test/resources/org/cometgui/results/real-k562/PROVENANCE.txt",)
DATED_PREFIXES = ("cometgui-app/src/test/resources/goldens/",)
EVIDENCE_PREFIXES = ("scripts/feasibility/", "scripts/spikes/")
EVIDENCE_IN_SCOPE = ("scripts/feasibility/run_scientific_path.sh",)

# The exempt scripts that would read the proteome or the old fixture if run
# whole, and what a file naming one in code must also say.
INDIRECT = (
    ("fetch_ephemeral_input.py", "--spectra-only"),
    ("limelight_upload_spike.py", "--only artefacts"),
    ("pdv_mztab_spike.py", None),
)
COMET_PARAMS_USER = "scripts/feasibility/run_scientific_path.sh"
COMET_PARAMS_REPLACED = re.compile(r"""s\|\^database_name = \.\*\|database_name = \$\{FASTA\}\|""")

STUB_LINE = re.compile(r'^\s*--(waits-for|meanwhile) "')
STUB_COPY = re.compile(r'^\s*"\s*--(waits-for|meanwhile) \\"')

HASH_COMMENT_SUFFIXES = (
    ".sh", ".py", ".yml", ".yaml", ".toml", ".properties", ".cfg", ".config",
    ".params", ".gitattributes", ".gitignore", ".args",
)
XML_SUFFIXES = (".xml", ".xsd", ".pom")


def mention_class(path):
    """The MENTIONS class a file is exempt as, or None if it is in scope."""
    if path.endswith(".rst") or path == "CLAUDE.md":
        return "documentation"
    if path in EXCEPTION_FILES:
        return "the one exception (fixture-fasta.sh verify --source)"
    if path in SELF_FILES:
        return "this check"
    if path in DERIVATION_FILES:
        return "the committed FASTA's own derivation"
    if path in DATED_FILES or path.startswith(DATED_PREFIXES):
        return "a dated record"
    if path.startswith(EVIDENCE_PREFIXES) and path not in EVIDENCE_IN_SCOPE:
        return "Phase 00's and the spikes' evidence, run by nothing in scope"
    return None


# ------------------------------------------------------------ comment strip --


JAVA_TOKEN = re.compile(
    r'"""[\s\S]*?"""'  # a text block: code
    r'|"(?:\\.|[^"\\\n])*"'  # a string literal: code
    r"|'(?:\\.|[^'\\\n])*'"  # a character literal: code
    r"|//[^\n]*"  # a line comment: a mention
    r"|/\*[\s\S]*?\*/"  # a block or Javadoc comment: a mention
)


def strip_java(text):
    """Blank every Java comment, keeping line breaks and string literals."""

    def keep(match):
        token = match.group(0)
        if token.startswith("//"):
            return ""
        if token.startswith("/*"):
            return "\n" * token.count("\n")
        return token

    return JAVA_TOKEN.sub(keep, text)


def strip_xml(text):
    return re.sub(r"<!--.*?-->", lambda m: "\n" * m.group(0).count("\n"), text, flags=re.S)


def code_lines(path, text):
    """The file's code, line by line, with its comments blanked."""
    if path.endswith(".java"):
        text = strip_java(text)
    elif path.endswith(XML_SUFFIXES):
        text = strip_xml(text)
    lines = text.split("\n")
    if path.endswith(HASH_COMMENT_SUFFIXES) or Path(path).name in ("Makefile", "Dockerfile"):
        lines = ["" if line.lstrip().startswith("#") else line for line in lines]
    return lines


# -------------------------------------------------------------------- scan --


# Every rule needs one of these in the raw text, so a file holding none of them
# is read no further (sound, and most of the check's speed).
PREFILTER = re.compile(
    r"UP000005640|fixture|" + "|".join(DIGESTS) + "|" + "|".join(re.escape(s) for s, _ in INDIRECT),
    re.IGNORECASE,
)
_SCANNED = {}


def scan_file(path, text):
    """Every reader in one in-scope file: (path, line number, rule, text)."""
    cached = _SCANNED.get(path)
    if cached is not None and cached[0] is text:  # the self-test's unchanged files
        return cached[1]
    found = _scan_file(path, text) if PREFILTER.search(text) else []
    _SCANNED[path] = (text, found)
    return found


def _scan_file(path, text):
    found = []
    lines = code_lines(path, text)
    stub = path.startswith("scripts/ci/") and "stub-lib.sh" in text
    for number, line in enumerate(lines, 1):
        if (stub and STUB_LINE.match(line)) or STUB_COPY.match(line):
            continue
        for rule, pattern in (
            ("PROTEOME", PROTEOME),
            ("DIGEST", DIGEST),
            ("OLD-FIXTURE", OLD_PATH),
            ("OLD-FIXTURE", OLD_JOIN),
            ("EXCEPTION-RUN", EXCEPTION_RUN),
        ):
            if pattern.search(line):
                found.append((path, number, rule, line.strip()))
                break
    code = "\n".join(lines)
    for script, required in INDIRECT:
        if script in code and (required is None or required not in code):
            number = next(k for k, line in enumerate(lines, 1) if script in line)
            need = f" without {required}" if required else ""
            found.append((path, number, "INDIRECT", f"runs {script}{need}: {lines[number - 1].strip()}"))
    return found


def tree_files(root):
    listed = subprocess.run(
        ["git", "-C", str(root), "ls-files", "-z", "--cached", "--others", "--exclude-standard"],
        check=True,
        capture_output=True,
    ).stdout.decode("utf-8", "surrogateescape")
    files = {}
    for name in sorted(set(filter(None, listed.split("\0")))):
        full = root / name
        if not full.is_file():
            continue
        data = full.read_bytes()
        if b"\0" in data[:8192]:
            continue
        files[name] = data.decode("utf-8", "replace")
    return files


def scan(files):
    """(readers, in-scope count, exempt counts by class)."""
    readers, in_scope, exempt = [], 0, {}
    for path in sorted(files):
        kind = mention_class(path)
        if kind is not None:
            exempt[kind] = exempt.get(kind, 0) + 1
            continue
        in_scope += 1
        readers.extend(scan_file(path, files[path]))
    user = files.get(COMET_PARAMS_USER)
    if user is not None and not COMET_PARAMS_REPLACED.search(user):
        readers.append(
            (COMET_PARAMS_USER, 0, "COMET-PARAMS",
             "no longer replaces scripts/feasibility/comet.params's database_name, which names the proteome")
        )
    return readers, in_scope, exempt


def report(readers, in_scope, exempt, out):
    if readers:
        for path, number, rule, line in readers:
            print(f"no-proteome: READER {rule} {path}:{number}: {line[:200]}", file=out)
        print(f"no-proteome: RED -- {len(readers)} reader(s) of the whole proteome or the old fixture "
              f"in {in_scope} file(s) read as code", file=out)
        return 1
    classes = "; ".join(f"{count} {kind}" for kind, count in sorted(exempt.items()))
    print(f"no-proteome: OK -- {in_scope} file(s) read as code, 0 readers; exempt as mentions: {classes}",
          file=out)
    return 0


# --------------------------------------------------------------- self-test --


def _append(files, path, text):
    changed = dict(files)
    changed[path] = changed.get(path, "") + text
    return changed


def _replace(files, path, old, new):
    changed = dict(files)
    if old not in changed.get(path, ""):
        return None
    changed[path] = changed[path].replace(old, new)
    return changed


def grade(files, rule, changed):
    """("ok", where) if the planted reader is red on its own rule; otherwise
    ("not-injected" | "wrong", why)."""
    if changed is None or changed == files:
        return "not-injected", "HARNESS FAILURE, the defect was not injected"
    readers, _, _ = scan(changed)
    hits = [r for r in readers if r[2] == rule]
    if hits:
        return "ok", f"{hits[0][0]}:{hits[0][1]}"
    return "wrong", f"expected red {rule}, got {sorted({r[2] for r in readers}) or 'green'}"


def self_test(root):
    files = tree_files(root)
    base, in_scope, exempt = scan(files)
    failures = []
    if base:
        for reader in base:
            print(f"no-proteome: self-test: the tree is not green: {reader}")
        return 7
    print(f"  ok   T  the tree: green over {in_scope} file(s) read as code")
    helper = "cometgui-tools/src/test/java/org/cometgui/tools/testing/PlantedReader.java"
    cases = [
        ("1  a test helper opening the proteome", "PROTEOME",
         _append(files, helper, 'class PlantedReader {\n    static final java.nio.file.Path P =\n'
                 '            java.nio.file.Path.of("fixtures/source/UP000005640_9606.fasta");\n}\n')),
        ("2  a test helper resolving scratch then \"fixture\"", "OLD-FIXTURE",
         _append(files, helper, 'class PlantedReader {\n    static final java.nio.file.Path P =\n'
                 '            ROOT.resolve("scratch").resolve("fixture").resolve("k562_3.mzML");\n}\n')),
        ("3  a gate harness requiring scratch/fixture", "OLD-FIXTURE",
         _append(files, "scripts/verify-workflow-gates.sh",
                 '[ -d "${ROOT}/scratch/fixture" ] || die "scratch/fixture is missing" 3\n')),
        ("4  a script reading a file cut from the proteome, by its digest", "DIGEST",
         _append(files, "scripts/matrix/run-matrix.sh",
                 'echo "5005d961  ${WORK}/subset.fasta" | sha256sum -c -\n')),
        ("5  a script joining SCRATCH and \"fixture\" (Python)", "OLD-FIXTURE",
         _append(files, "scripts/perf/performance.py",
                 'FASTA = os.path.join(SCRATCH, "fixture", "proteome.fasta")\n')),
        ("6  a job running the exception, fixture-fasta.sh verify --source", "EXCEPTION-RUN",
         _append(files, ".github/workflows/nightly.yml",
                 "      - run: bash scripts/fixtures/fixture-fasta.sh verify --source ${SOURCE}\n")),
        ("7  a harness running fetch_ephemeral_input.py without --spectra-only", "INDIRECT",
         _append(files, "scripts/verify-e2e-gates.sh",
                 'python3 "${ROOT}/scripts/feasibility/fetch_ephemeral_input.py" --dest "${WORK}"\n')),
        ("8  a test running the Limelight spike's converter stage", "INDIRECT",
         _append(files, helper, 'class PlantedReader {\n    static final String RUN =\n'
                 '            "python3 scripts/spikes/limelight_upload_spike.py --only converter";\n}\n')),
        ("9  run_scientific_path.sh no longer replacing comet.params's database_name", "COMET-PARAMS",
         _replace(files, COMET_PARAMS_USER, 's|^database_name = .*|database_name = ${FASTA}|',
                  's|^num_threads = .*|num_threads = 4|')),
        ("10 a Maven POM handing a test the old fixture", "OLD-FIXTURE",
         _append(files, "cometgui-app/pom.xml",
                 "<!-- a comment is a mention -->\n<value>${project.basedir}/../scratch/fixture</value>\n")),
        ("11 a reader dressed as a stub's text outside a stub", "OLD-FIXTURE",
         _append(files, "scripts/verify-limelight-gates.sh",
                 '    --meanwhile "x" ; cp scratch/fixture/k562_3.mzML "${WORK}"\n')),
        ("12 a harness whose path to scratch/fixture is broken by a quote", "OLD-FIXTURE",
         _append(files, "scripts/verify-pdv-gates.sh",
                 'FX="${ROOT}/scratch"/fixture; ls "${FX}" >/dev/null\n')),
    ]
    greens = [
        ("G1 a Java comment naming scratch/fixture (a mention)",
         _append(files, helper, "/** Once read {@code scratch/fixture/UP000005640_9606.fasta}. */\n"
                 "class PlantedReader {}\n")),
        ("G2 a shell comment naming the proteome (a mention)",
         _append(files, "scripts/verify-workflow-gates.sh", "# UP000005640_9606.fasta is read by nothing\n")),
        ("G3 a page naming the old fixture (documentation)",
         _append(files, "docs/developer/testing.rst", "\nThe old ``scratch/fixture`` is read by nothing.\n")),
        ("G4 the fixture directory scratch/fixture-ci (not the old one)",
         _append(files, "scripts/verify-workflow-gates.sh", '[ -d "${ROOT}/scratch/fixture-ci" ] || die x 3\n')),
    ]
    for name, rule, changed in cases:
        verdict, detail = grade(files, rule, changed)
        if verdict == "ok":
            print(f"  ok   {name}: red {rule} ({detail})")
        else:
            failures.append(name)
            print(f"  FAIL {name}: {detail}")
    for name, changed in greens:
        readers, _, _ = scan(changed)
        if readers:
            failures.append(name)
            print(f"  FAIL {name}: expected green, got {readers[0]}")
        else:
            print(f"  ok   {name}: green")
    # Controls on the grader: a case whose defect is not injected, and a red
    # with another rule's words, must each be reported, never counted as caught.
    controls = [
        ("H1 a case whose defect was not injected", "not-injected", grade(files, "PROTEOME", dict(files))),
        ("H2 a red with another rule's words", "wrong", grade(files, "DIGEST", cases[2][2])),
    ]
    for name, expected, (verdict, detail) in controls:
        if verdict == expected:
            print(f"  ok   {name}: reported as a HARNESS FAILURE ({detail})")
        else:
            failures.append(name)
            print(f"  FAIL {name}: graded {verdict}, not reported")
    total = 1 + len(cases) + len(greens) + len(controls)
    if failures:
        print(f"no-proteome: self-test FAILED -- {len(failures)} of {total} case(s): {', '.join(failures)}")
        return 7
    print(f"no-proteome: self-test OK -- {total}/{total} cases (each planted reader red with its rule, "
          "each mention green, the tree green)")
    return 0


def main(argv):
    root = ROOT
    args = list(argv)
    if args[:1] in (["-h"], ["--help"]):
        print(__doc__)
        return 0
    if args[:1] == ["--self-test"]:
        return self_test(root) if len(args) == 1 else 2
    if args[:1] == ["--root"] and len(args) == 2:
        root = Path(args[1]).resolve()
    elif args:
        print("usage: no_proteome.py [--root DIR] | --self-test | --help", file=sys.stderr)
        return 2
    readers, in_scope, exempt = scan(tree_files(root))
    return report(readers, in_scope, exempt, sys.stdout)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
