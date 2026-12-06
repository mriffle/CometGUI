"""Falsifiability harness: prove this gate can actually fail.

CONTRIBUTING.rst, *Gate conventions*: "A gate that has never been seen to fail
has not been shown to work. So a quality gate ships with a demonstration of its
own failure: inject the defect the gate exists to catch, show the narrowest
command that should catch it exiting non-zero with the expected diagnostic,
then show it passing once the defect is removed. Injure a copy, never the real
file. Make the harness itself falsifiable too: a control whose defect was not
actually injected must be reported as a harness failure, not a pass."

Every case below does exactly that, in a copy of the project under ``_build/``:

  1. copy the inputs and check that the copy validates clean (the control);
  2. inject one defect and check that the file really changed;
  3. run the same check and require the *specific* problem, not merely a
     non-zero exit;
  4. restore the copy and require it to validate clean again.

Since PHASE-16 unit 16g the "unmet" kind has cases of both shapes. Four are
injections as above (an unmet entry with an empty note, with none, against a
phase that has not started -- not run, until unit 16l -- and an evidence kind
the map does not know). Since unit 16l (tier 1's ruling p16b-owner-1206,
item 2) a fifth is a planned entry against a phase the board records
PARTIAL, which the old rule (PASSED only) accepted. The map then holds no
planned entry at all, so no case borrows one: a case that needs a criterion
takes one with a check. Two are
*tally* cases (``TALLY_CASES``): a defect in the map is not what they guard
against, the generator counting an unmet criterion as met is. Each injects a
legitimate unmet entry into a copy, requires the copy still to validate, and
then requires the criterion to be reported as not met -- by ``status_of``, in
the counts, in its row and in the summary row of the rendered page --
reporting its own words where it is not. The control is the same as above: the
untouched copy, graded the same way, must show the criterion as met.

Run it through ``bash scripts/ci/traceability.sh --self-test``.
"""

from __future__ import annotations

import argparse
import re
import shutil
import sys
from pathlib import Path

from . import check
from .checks import (
    AC_NO_EVIDENCE,
    EVIDENCE_INVALID,
    HUMAN_SET_MISMATCH,
    MAP_MISSING_ID,
    MAP_UNKNOWN_ID,
    PLAN_PHASE_RUN,
    R_MULTI_OWNER,
    R_UNOWNED,
    STATUS_AUTOMATED,
    STATUS_UNMET,
    TEST_MISSING,
    UNMET_PHASE_NOT_STARTED,
    counts,
    phase_has_run,
    phase_has_started,
    status_of,
)
from .model import SourceError
from .report import render
from .sources import load_project

# What a copy needs to be a checkable project. Deliberately not the whole tree:
# _build/, .venv/, tools/ and target/ are large and irrelevant here.
#
# scripts/ IS COPIED WHOLE, not scripts/ci plus scripts/traceability. The map's
# ``file =`` entries name automated checks anywhere under scripts/, and the
# CHECK-MISSING rule resolves them against the copy: a copy that omits one
# reports the real map as broken and the harness then -- correctly -- refuses to
# grade any case. That is exactly what happened when AC-TST-02..04 were pointed
# at scripts/verify-test-gates.sh, which is not under scripts/ci.
#
# manifests/ is copied because docs/conf.py generates the tool platform matrix
# from manifests/tools.json (PHASE-05 unit 11) and fails the build without it;
# a copy that omits it never reaches the defect this harness injects.
#
# The Comet parameter metadata directory is copied because docs/conf.py generates
# reference/comet_parameters_generated.rst from it (PHASE-06 unit 7, R-DOC-04)
# and fails the build without it -- the same trap as manifests/ above. The rule
# (PHASE-03 handoff): the sandbox carries what the build reads as input. The
# generator's other inputs are already here: manifests/tools.json, and the real
# comet -q fixtures under cometgui-params-comet/src/test, copied with every
# module's tests below.
_COPY_FILES = ("specification.rst", "STATUS.rst", "DECISIONS.rst")
_COPY_TREES = (
    "phases",
    "docs",
    "scripts",
    "manifests",
    "cometgui-params-comet/src/main/resources/org/cometgui/params/comet/schema",
)
_IGNORE = shutil.ignore_patterns("_build", "__pycache__", "*.pyc")


class HarnessError(Exception):
    """The harness could not do its job -- never reported as a pass."""


# ---------------------------------------------------------------------------
# Copying
# ---------------------------------------------------------------------------


def copy_project(root, destination):
    """Copy just enough of ``root`` into ``destination`` to run the checker."""
    root, destination = Path(root), Path(destination)
    if destination.exists():
        shutil.rmtree(destination)
    destination.mkdir(parents=True)
    for name in _COPY_FILES:
        shutil.copy2(root / name, destination / name)
    for name in _COPY_TREES:
        source = root / name
        target = destination / name
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copytree(source, target, ignore=_IGNORE)
    for module in sorted(root.glob("cometgui-*")):
        tests = module / "src" / "test"
        if tests.is_dir():
            shutil.copytree(tests, destination / module.name / "src" / "test",
                            ignore=_IGNORE)
    return destination


# ---------------------------------------------------------------------------
# Injections. Each returns a one-line description of what it changed.
# ---------------------------------------------------------------------------


def _edit(path, transform):
    path = Path(path)
    before = path.read_text(encoding="utf-8")
    after, description = transform(before)
    if after == before:
        raise HarnessError(f"injection changed nothing in {path}")
    path.write_text(after, encoding="utf-8")
    return description


def _phase_file(root, wanted_field="Delivers"):
    """The first phase document whose field starts with a plain (non-range) id."""
    for path in sorted((root / "phases").glob("PHASE-*.rst")):
        for line in path.read_text(encoding="utf-8").split("\n"):
            if line.startswith(f":{wanted_field}:"):
                first = line.split(":", 2)[2].split(",")[0].strip()
                if re.fullmatch(r"R-[A-Z]+-\d+", first):
                    return path, first
    raise HarnessError("no phase document with a plain R- identifier in :Delivers:")


def inject_rule_unowned(root):
    path, identifier = _phase_file(root)

    def transform(text):
        line = next(l for l in text.split("\n") if l.startswith(":Delivers:"))
        rest = line.split(":", 2)[2].strip()
        remainder = rest[len(identifier):].lstrip(", ").strip()
        replacement = f":Delivers: {remainder}" if remainder else ":Delivers: nothing"
        return text.replace(line, replacement, 1), (
            f"removed {identifier} from {path.name}'s :Delivers: field"
        )

    return _edit(path, transform), identifier


def inject_rule_two_owners(root):
    owner_path, identifier = _phase_file(root)
    others = [
        p for p in sorted((root / "phases").glob("PHASE-*.rst")) if p != owner_path
    ]
    if not others:
        raise HarnessError("only one phase document; cannot create a second owner")
    victim = others[-1]

    def transform(text):
        line = next(l for l in text.split("\n") if l.startswith(":Delivers:"))
        return text.replace(line, f"{line}, {identifier}", 1), (
            f"added {identifier} to {victim.name}'s :Delivers: field, so two "
            "phases now own it"
        )

    return _edit(victim, transform), identifier


def _map(root):
    return root / "docs" / "traceability-map.toml"


def _first_criterion(root, kind):
    """The first criterion in the map whose evidence includes ``kind``."""
    text = _map(root).read_text(encoding="utf-8")
    for match in re.finditer(r'\[\[ac\."([A-Z-]+-\d+)"\.evidence\]\]\n(.*?)(?=\n\[|\Z)',
                             text, re.S):
        if f'kind = "{kind}"' in match.group(2):
            return match.group(1)
    raise HarnessError(f"no criterion in the map carries {kind!r} evidence")


def _strip_criterion(text, identifier):
    pattern = re.compile(
        r'\[\[ac\."%s"\.evidence\]\]\n.*?(?=\n\[|\Z)' % re.escape(identifier), re.S
    )
    stripped, count = pattern.subn("", text)
    if not count:
        raise HarnessError(f"{identifier} has no evidence blocks in the map")
    return re.sub(r"\n{3,}", "\n\n", stripped)


def inject_criterion_without_evidence(root):
    identifier = _first_criterion(root, "check")

    def transform(text):
        stripped = _strip_criterion(text, identifier)
        stripped = stripped.rstrip("\n") + (
            f'\n\n[ac."{identifier}"]\nevidence = []\n'
        )
        return stripped, (
            f"emptied the evidence list for {identifier} -- the criterion is "
            "still mapped, but names no test and no human sign-off"
        )

    return _edit(_map(root), transform), identifier


def inject_missing_test(root):
    identifier = _first_criterion(root, "check")
    ghost = "org.cometgui.docs.TraceabilityReportTest"

    def transform(text):
        return text.rstrip("\n") + (
            f'\n\n[[ac."{identifier}".evidence]]\nkind = "test"\n'
            f'class = "{ghost}"\nmethod = "reportIsComplete"\n'
        ), (
            f"gave {identifier} a test entry naming {ghost}, which was never written"
        )

    return _edit(_map(root), transform), identifier


def inject_human_mark_missing(root):
    """Drop the human evidence from a criterion the specification marks |human|."""
    identifier = _first_criterion(root, "human")

    def transform(text):
        pattern = re.compile(
            r'\[\[ac\."%s"\.evidence\]\]\nkind = "human"\n.*?(?=\n\[|\Z)'
            % re.escape(identifier),
            re.S,
        )
        stripped, count = pattern.subn("", text)
        if not count:
            raise HarnessError(f"no human evidence block for {identifier}")
        return re.sub(r"\n{3,}", "\n\n", stripped), (
            f"removed the human-sign-off evidence for {identifier}, which "
            "specification.rst marks |human|"
        )

    return _edit(_map(root), transform), identifier


def inject_human_mark_invented(root):
    """Claim human sign-off for a criterion the specification does not mark."""
    identifier = _first_criterion(root, "check")

    def transform(text):
        return text.rstrip("\n") + (
            f'\n\n[[ac."{identifier}".evidence]]\nkind = "human"\n'
            'reference = "somebody will look at it eventually"\n'
            'record = "DECISIONS.rst"\n'
        ), (
            f"claimed human sign-off for {identifier}, which specification.rst "
            "does not mark |human|"
        )

    return _edit(_map(root), transform), identifier


def inject_unknown_identifier(root):
    ghost = "AC-GHOST-01"

    def transform(text):
        return text.rstrip("\n") + (
            f'\n\n[[ac."{ghost}".evidence]]\nkind = "planned"\nphase = "16"\n'
        ), f"added {ghost}, which specification.rst does not define"

    return _edit(_map(root), transform), ghost


def inject_omitted_identifier(root):
    identifier = _first_criterion(root, "check")

    def transform(text):
        return _strip_criterion(text, identifier), (
            f"deleted {identifier} from the map entirely, although "
            "specification.rst defines it"
        )

    return _edit(_map(root), transform), identifier


# -- "unmet" (PHASE-16 unit 16g) --------------------------------------------


def _unmet_block(root):
    """The first unmet evidence block in the map: (identifier, block text)."""
    text = _map(root).read_text(encoding="utf-8")
    match = re.search(
        r'\[\[ac\."([A-Z-]+-\d+)"\.evidence\]\]\nkind = "unmet"\n.*?(?=\n\[|\Z)', text, re.S
    )
    if match is None:
        raise HarnessError("no criterion in the map carries 'unmet' evidence")
    return match.group(1), match.group(0)


def _replace_unmet_note(root, new_note_line, what):
    identifier, block = _unmet_block(root)

    def transform(text):
        changed, count = re.subn(r'(?m)^note = ".*"$', new_note_line, block, count=1)
        if not count:
            raise HarnessError(f"{identifier}'s unmet entry has no note line")
        changed = changed.rstrip("\n") if not new_note_line else changed
        return text.replace(block, changed, 1), f"{what} on {identifier}'s unmet entry"

    return _edit(_map(root), transform), identifier


def inject_unmet_note_empty(root):
    return _replace_unmet_note(root, 'note = "  "', "emptied the note")


def inject_unmet_note_missing(root):
    return _replace_unmet_note(root, "", "deleted the note")


def _board_row(number):
    return re.compile(r"(?m)^(   \* - %s\n     - [^\n]*\n     - )([^\n]*)$" % re.escape(number))


def inject_unmet_phase_not_started(root):
    """Record, on the copy's phase board, the phase of the map's first unmet
    entry as NOT STARTED: an unmet entry against a phase that has not started.

    Every phase on the real board has started (since unit 16l, unmet is
    accepted against one IN PROGRESS), so no unmet entry in the real map can
    be pointed at a phase that has not; the board's row is what changes.
    """
    identifier, block = _unmet_block(root)
    number = re.search(r'(?m)^phase = "(\d+)"$', block).group(1)
    status_path = root / "STATUS.rst"

    def transform(text):
        changed, count = _board_row(number).subn(r"\1NOT STARTED", text, count=1)
        if not count:
            raise HarnessError(f"no row for phase {number} on the copy's phase board")
        return changed, (
            f"recorded phase {number}, which {identifier}'s unmet entry names, as "
            "NOT STARTED on the copy's phase board"
        )

    description = _edit(status_path, transform)
    project, _invalid = load_project(root)
    if phase_has_started(project, number):
        raise HarnessError(
            f"the copy's board still records phase {number} as started: "
            f"{project.phase_status.get(number)!r}"
        )
    return description, identifier


def inject_planned_phase_run(root):
    """A planned entry against a phase the board records PARTIAL (unit 16l).

    The rule refused only PASSED until tier 1's ruling p16b-owner-1206, item 2;
    PARTIAL is the case the old rule let through, so it is the one injected.
    """
    project, _invalid = load_project(root)
    for criterion in project.criteria:
        for phase in project.phases:
            status = project.phase_status.get(phase.number, "").upper()
            if criterion.identifier in phase.proves and status.startswith("PARTIAL"):
                identifier, number = criterion.identifier, phase.number
                break
        else:
            continue
        break
    else:
        raise HarnessError("no criterion is claimed by a phase the board records PARTIAL")

    def transform(text):
        return text.rstrip("\n") + (
            f'\n\n[[ac."{identifier}".evidence]]\nkind = "planned"\nphase = "{number}"\n'
        ), (
            f"added a planned entry for phase {number} "
            f"({project.phase_status[number]!r}) to {identifier}"
        )

    return _edit(_map(root), transform), identifier


def inject_unknown_kind(root):
    identifier, block = _unmet_block(root)

    def transform(text):
        return text.replace(block, block.replace('kind = "unmet"', 'kind = "unmett"', 1), 1), (
            f"misspelt {identifier}'s evidence kind as 'unmett'"
        )

    return _edit(_map(root), transform), identifier


# ---------------------------------------------------------------------------
# The cases
# ---------------------------------------------------------------------------

CASES = (
    (
        "rule-with-no-owning-phase",
        "an R- rule that no phase :Delivers:",
        inject_rule_unowned,
        R_UNOWNED,
        "no implementing phase",
    ),
    (
        "rule-owned-by-two-phases",
        "an R- rule two phases claim to own (R-DOC-01 allows one)",
        inject_rule_two_owners,
        R_MULTI_OWNER,
        "R-DOC-01 allows exactly one owner",
    ),
    (
        "criterion-with-no-test-reference",
        "PHASE-01 exit gate item 5: an AC- given no test reference",
        inject_criterion_without_evidence,
        AC_NO_EVIDENCE,
        "no test reference and no human-sign-off mark",
    ),
    (
        "named-test-does-not-exist",
        "a map entry naming a test that was never written",
        inject_missing_test,
        TEST_MISSING,
        "does not exist under cometgui-*/src/test/java",
    ),
    (
        "human-mark-dropped",
        "a |human| criterion the map no longer marks for sign-off",
        inject_human_mark_missing,
        HUMAN_SET_MISMATCH,
        "offers no human-sign-off evidence",
    ),
    (
        "human-mark-invented",
        "human sign-off claimed for a criterion the specification does not mark",
        inject_human_mark_invented,
        HUMAN_SET_MISMATCH,
        "does not mark it |human|",
    ),
    (
        "map-names-unknown-identifier",
        "an identifier in the map that the specification does not define",
        inject_unknown_identifier,
        MAP_UNKNOWN_ID,
        "not defined in specification.rst",
    ),
    (
        "map-omits-defined-identifier",
        "a criterion the specification defines and the map leaves out",
        inject_omitted_identifier,
        MAP_MISSING_ID,
        "absent from traceability-map.toml",
    ),
    (
        "unmet-with-empty-note",
        "an unmet entry whose note, the statement of what is missing, is blank",
        inject_unmet_note_empty,
        EVIDENCE_INVALID,
        "(kind 'unmet') has an empty or non-string required value",
    ),
    (
        "unmet-with-no-note",
        "an unmet entry that does not say what is missing",
        inject_unmet_note_missing,
        EVIDENCE_INVALID,
        "(kind 'unmet') is missing 'note'",
    ),
    (
        "unmet-before-its-phase-started",
        "an unmet entry against a phase that has not started (that is what planned is for)",
        inject_unmet_phase_not_started,
        UNMET_PHASE_NOT_STARTED,
        "A criterion whose phase has not started is planned, not unmet",
    ),
    (
        "planned-after-its-phase-ran",
        "a planned entry against a phase the board records PARTIAL (tier 1's ruling "
        "p16b-owner-1206, item 2: refused, as PASSED is)",
        inject_planned_phase_run,
        PLAN_PHASE_RUN,
        "cannot still be waiting for a phase that has run its exit gate (PASSED or PARTIAL)",
    ),
    (
        "evidence-of-unknown-kind",
        "an evidence kind the map does not know (unmet misspelt)",
        inject_unknown_kind,
        EVIDENCE_INVALID,
        "has kind 'unmett'; expected one of",
    ),
)


# -- Tally cases: an unmet criterion is never counted as met -----------------


def _met_criterion_with_run_phase(project):
    """A criterion reported automated, claimed by a phase that has run."""
    for criterion in project.criteria:
        evidence = project.mapping.get(criterion.identifier, [])
        if status_of(evidence) != STATUS_AUTOMATED:
            continue
        for phase in project.phases:
            if criterion.identifier in phase.proves and phase_has_run(project, phase.number):
                return criterion.identifier, phase.number
    raise HarnessError("no automated criterion is claimed by a phase that has run")


def _unmet_entry(identifier, number):
    return (
        f'\n\n[[ac."{identifier}".evidence]]\nkind = "unmet"\nphase = "{number}"\n'
        'note = "self-test: nothing proves this in this release"\n'
    )


def inject_unmet_only(root):
    project, _invalid = load_project(root)
    identifier, number = _met_criterion_with_run_phase(project)

    def transform(text):
        return _strip_criterion(text, identifier).rstrip("\n") + _unmet_entry(identifier, number), (
            f"replaced every evidence entry of {identifier} by one unmet entry for "
            f"phase {number}"
        )

    return _edit(_map(root), transform), identifier


def inject_unmet_beside_tests(root):
    project, _invalid = load_project(root)
    identifier, number = _met_criterion_with_run_phase(project)

    def transform(text):
        return text.rstrip("\n") + _unmet_entry(identifier, number), (
            f"added an unmet entry for phase {number} to {identifier}, beside its "
            "tests and checks"
        )

    return _edit(_map(root), transform), identifier


TALLY_CASES = (
    (
        "unmet-only-counted-as-met",
        "a criterion whose only evidence is unmet, which must be reported not met",
        inject_unmet_only,
    ),
    (
        "unmet-beside-tests-counted-as-met",
        "a criterion with tests and an unmet entry, which must be reported not met",
        inject_unmet_beside_tests,
    ),
)


def _summary_count(page, label):
    match = re.search(r"^   \* - %s\n     - (\d+)$" % re.escape(label), page, re.M)
    return int(match.group(1)) if match else None


def _row_status(page, identifier):
    match = re.search(
        r"^   \* - ``%s``\n     - .*\n     - (.*)$" % re.escape(identifier), page, re.M
    )
    return match.group(1) if match else None


UNMET_ROW = f"Criteria recorded as not met in this release ({STATUS_UNMET})"
AUTOMATED_ROW = f"Criteria whose evidence is automated and complete today ({STATUS_AUTOMATED})"


def _grade_tally(root, identifier):
    """What the generator reports for ``identifier``: a list of findings."""
    project, problems = check(root)
    if problems:
        raise HarnessError(
            "the copy did not validate:\n" + "\n".join(f"    {p}" for p in problems)
        )
    page = render(project)
    tally = counts(project)
    unmet = sorted(
        c.identifier for c in project.criteria
        if status_of(project.mapping.get(c.identifier, [])) == STATUS_UNMET
    )
    return {
        "status": status_of(project.mapping[identifier]),
        "row": _row_status(page, identifier),
        "tally_unmet": tally[STATUS_UNMET],
        "tally_automated": tally[STATUS_AUTOMATED],
        "summary_unmet": _summary_count(page, UNMET_ROW),
        "summary_automated": _summary_count(page, AUTOMATED_ROW),
        "rows_unmet": sum(1 for c in project.criteria
                          if _row_status(page, c.identifier) == STATUS_UNMET),
        "unmet": unmet,
    }


def run_tally_case(root, work, name, description, injector):
    copy = copy_project(root, Path(work) / name)
    print(f"\n--- case: {name} ---")
    print(f"    defect      {description}")
    print(f"    copy        {copy}")

    project, _invalid = load_project(copy)
    identifier, _number = _met_criterion_with_run_phase(project)
    before = _grade_tally(copy, identifier)
    if before["status"] != STATUS_AUTOMATED or before["row"] != STATUS_AUTOMATED:
        raise HarnessError(
            f"case {name}: control: {identifier} is not reported automated in the "
            f"untouched copy (status {before['status']!r}, row {before['row']!r})"
        )
    print(f"    control     the untouched copy reports {identifier} automated; "
          f"{before['tally_unmet']} criteria unmet")

    changed, injected = injector(copy)
    if injected != identifier:
        raise HarnessError(f"case {name}: injected {injected}, graded {identifier}")
    print(f"    injected    {changed}")

    after = _grade_tally(copy, identifier)
    wrong = []
    if after["status"] != STATUS_UNMET:
        wrong.append(f"status_of reports {identifier} as {after['status']!r}, not 'unmet'")
    if after["row"] != STATUS_UNMET:
        wrong.append(f"its row in the report shows {after['row']!r}, not 'unmet'")
    if after["tally_unmet"] != before["tally_unmet"] + 1:
        wrong.append(f"the unmet tally is {after['tally_unmet']}, not "
                     f"{before['tally_unmet'] + 1}")
    if after["tally_automated"] != before["tally_automated"] - 1:
        wrong.append(f"the automated tally is {after['tally_automated']}, not "
                     f"{before['tally_automated'] - 1}: it still counts {identifier} as met")
    if after["summary_unmet"] != after["rows_unmet"] or after["summary_unmet"] != len(after["unmet"]):
        wrong.append(f"the summary's unmet row says {after['summary_unmet']}, but "
                     f"{after['rows_unmet']} row(s) show unmet and {len(after['unmet'])} "
                     "criteria carry unmet evidence")
    if after["summary_automated"] != after["tally_automated"]:
        wrong.append(f"the summary's automated row says {after['summary_automated']}, "
                     f"not {after['tally_automated']}")
    if wrong:
        raise HarnessError(
            f"case {name}: AN UNMET CRITERION WAS COUNTED AS MET.\n"
            + "\n".join(f"    {line}" for line in wrong)
        )
    print(f"    reported    {identifier} unmet: status, row and summary "
          f"({after['summary_unmet']} unmet, {after['summary_automated']} automated)")

    copy_project(root, copy)
    restored = _grade_tally(copy, identifier)
    if restored["status"] != STATUS_AUTOMATED:
        raise HarnessError(f"case {name}: the restored copy does not report {identifier} automated")
    print("    restored    the same copy reports it automated again")
    return copy


def _validate_clean(root, label):
    try:
        _project, problems = check(root)
    except SourceError as error:
        raise HarnessError(f"{label}: sources did not parse: {error}") from None
    if problems:
        raise HarnessError(
            f"{label}: expected a clean map, got:\n"
            + "\n".join(f"    {problem}" for problem in problems)
        )


def run_case(root, work, name, description, injector, code, fragment, keep=False):
    """Run one case. Returns the copy's path. Raises HarnessError on any doubt."""
    copy = copy_project(root, Path(work) / name)
    print(f"\n--- case: {name} ---")
    print(f"    defect      {description}")
    print(f"    copy        {copy}")

    _validate_clean(copy, f"case {name}: control before injection")
    print("    control     the untouched copy validates clean")

    changed, identifier = injector(copy)
    print(f"    injected    {changed}")

    _project, problems = check(copy)
    if not problems:
        raise HarnessError(
            f"case {name}: THE GATE DID NOT FAIL. The defect was injected and "
            "the check still passed, so this check cannot be trusted."
        )
    matching = [
        problem
        for problem in problems
        if problem.code == code
        and problem.identifier == identifier
        and fragment in problem.message
    ]
    if not matching:
        raise HarnessError(
            f"case {name}: the check failed, but not on the injected defect.\n"
            f"    expected [{code}] {identifier} containing {fragment!r}\n"
            "    got:\n"
            + "\n".join(f"      {problem}" for problem in problems)
        )
    print(f"    diagnostic  {matching[0]}")
    print(f"    ({len(problems)} problem(s) reported in total)")

    if not keep:
        copy_project(root, copy)
        _validate_clean(copy, f"case {name}: control after removing the injection")
        print("    restored    the same copy validates clean once the defect is removed")
    return copy


def main(argv=None):
    parser = argparse.ArgumentParser(
        prog="python -m traceability.selftest",
        description="Prove the traceability gate fails on each defect it exists to catch.",
    )
    parser.add_argument("--root", required=True, help="the project to copy from")
    parser.add_argument("--work", required=True, help="directory for the copies")
    parser.add_argument("--case", default=None, help="run only this case")
    parser.add_argument(
        "--keep",
        action="store_true",
        help="leave the injected copy in place (skips the restore step)",
    )
    args = parser.parse_args(argv)

    root = Path(args.root).resolve()
    work = Path(args.work).resolve()
    work.mkdir(parents=True, exist_ok=True)

    cases = CASES
    tally_cases = TALLY_CASES
    if args.case:
        cases = tuple(case for case in CASES if case[0] == args.case)
        tally_cases = tuple(case for case in TALLY_CASES if case[0] == args.case)
        if not cases and not tally_cases:
            print(f"selftest: no such case: {args.case}", file=sys.stderr)
            return 2
        if tally_cases and args.keep:
            print("selftest: --keep applies to the injection cases only", file=sys.stderr)
            return 2

    print(f"selftest: project {root}")
    print(f"selftest: copies   {work}")
    total = len(cases) + len(tally_cases)
    print(f"selftest: {total} case(s); the working tree is never touched")

    last = None
    try:
        for name, description, injector, code, fragment in cases:
            last = run_case(root, work, name, description, injector, code, fragment,
                            keep=args.keep)
        for name, description, injector in tally_cases:
            run_tally_case(root, work, name, description, injector)
    except HarnessError as error:
        print(f"\nselftest: HARNESS FAILURE -- {error}", file=sys.stderr)
        return 4

    print(f"\nselftest: OK -- {total} case(s); each defect was injected, "
          "caught with the expected diagnostic, and cleared on restore.")
    if args.keep and last is not None:
        print(f"selftest: injected copy left at {last}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
