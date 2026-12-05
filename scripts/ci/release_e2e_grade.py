#!/usr/bin/env python3
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
"""Grade a release end-to-end step from the surefire XML its own run wrote.

PHASE-16 unit 10a.  ``scripts/ci/release-e2e.sh`` runs Tier B classes against
the release artefact and hands their surefire reports to this file, which is
the only thing that decides whether the step passed.  Maven's exit status is
not enough on its own: an end-to-end class run without ``-Dcometgui.e2e=true``
is reported by surefire as every test SKIPPED and by Maven as BUILD SUCCESS,
and a step whose steps were skipped after an assumption failed looks the same.

Usage::

    release_e2e_grade.py --root ROOT --reports DIR --since EPOCH \\
        [--whole FQCN]... [--named FQCN#method[,method...]]...
    release_e2e_grade.py --self-test

``--whole FQCN``: every ``@Test`` method the class's source declares
(``ROOT/cometgui-app/src/test/java/<FQCN as a path>.java``) must appear in its
report ``DIR/TEST-<FQCN>.xml`` exactly once and have passed -- not failed, not
errored, not skipped (a JUnit assumption is reported as skipped), not passed
only on a rerun (``flakyFailure``/``flakyError``, a retry).  A test the report
holds that the source does not declare is red too.  The count is the source's
``@Test`` lines, as ``scripts/verify-e2e-gates.sh`` counts them, and a class
with nested, parameterised, repeated or dynamic tests is refused (its ``@Test``
lines are not the number of tests that must run).

``--named FQCN#m1,m2``: each named method must be declared in the source, be
in the report and have passed; the class's other methods are not graded here.

Every report read must exist and be no older than EPOCH (seconds), so a
report an earlier run left cannot pass.  Zero tests is red.

Each failed or errored test's COMPLETE failure message, from the same report
(every sub-assertion of an ``assertAll``, every line), is printed under
``FAILURE MESSAGE``, up to 6000 characters a failure (a longer one is cut there,
and the cut is said; with no message, the report's stack trace stands in).
The release job keeps only each runner's release directory (packages,
SHA256SUMS, SBOM) as a run artefact, never these reports or logs, so the job
log is where a runner's red is read (PHASE-16 unit 10c round 2: release run
9's macOS red was cut at 300).
The one-line ``RED`` and ``GRADED RED`` summaries keep the message's first
line, cut at 300 characters.

Exit status: 0 graded green; 1 graded red (each reason printed); 2 misuse or
a source this file cannot count.
"""

from __future__ import annotations

import argparse
import io
import os
import re
import sys
import tempfile
import time
import xml.etree.ElementTree as ET
from pathlib import Path

MODULE_TESTS = Path("cometgui-app") / "src" / "test" / "java"
UNCOUNTABLE = re.compile(r"@(Nested|ParameterizedTest|RepeatedTest|TestFactory|TestTemplate)\b")
TEST_LINE = re.compile(r"^\s*@Test\s*$")
FULL_MESSAGE_LIMIT = 6000
METHOD = re.compile(r"^\s*(?:public\s+|protected\s+|private\s+)?(?:static\s+)?void\s+([A-Za-z_]\w*)\s*\(")


class Misuse(Exception):
    """A source or argument this file cannot grade from: exit 2."""


def declared_methods(root: Path, fqcn: str) -> list[str]:
    source = root / MODULE_TESTS / (fqcn.replace(".", "/") + ".java")
    if not source.is_file():
        raise Misuse(f"no test source {source} for {fqcn}")
    lines = source.read_text(encoding="utf-8").splitlines()
    if any(UNCOUNTABLE.search(line) for line in lines):
        raise Misuse(f"{source} has nested, parameterised, repeated or dynamic tests; its @Test lines "
                     "are not the number of tests that must run")
    names: list[str] = []
    for index, line in enumerate(lines):
        if not TEST_LINE.match(line):
            continue
        for following in lines[index + 1:index + 12]:
            found = METHOD.match(following)
            if found:
                names.append(found.group(1))
                break
        else:
            raise Misuse(f"{source}:{index + 1}: an @Test line with no method this file can read after it")
    if not names:
        raise Misuse(f"{source} declares no @Test method this file can count")
    if len(set(names)) != len(names):
        raise Misuse(f"{source} declares a test method name twice: {names}")
    return names


def outcomes(reports: Path, fqcn: str, since: float, problems: list[str],
             failures: list[tuple[str, str]] | None = None) -> dict[str, list[str]] | None:
    """method -> outcomes (one per testcase of that name) from the class's own report.

    Each failed or errored testcase also adds (FQCN#method, its complete failure text) to FAILURES.
    """
    report = reports / f"TEST-{fqcn}.xml"
    if not report.is_file():
        problems.append(f"{fqcn}: no surefire report {report}: the class did not run")
        return None
    if report.stat().st_mtime < since - 1:
        problems.append(f"{fqcn}: {report} is older than this step: an earlier run wrote it")
        return None
    root = ET.parse(report).getroot()
    suites = [root] if root.tag == "testsuite" else root.findall("testsuite")
    found: dict[str, list[str]] = {}
    for suite in suites:
        for case in suite.findall("testcase"):
            if case.get("classname", fqcn) != fqcn:
                continue
            name = case.get("name", "")
            if case.find("failure") is not None or case.find("error") is not None:
                outcome = "FAILED"
                detail = case.find("failure") if case.find("failure") is not None else case.find("error")
                message = (detail.get("message") or "").strip().splitlines()
                outcome += f" ({message[0][:300]})" if message else ""
                if failures is not None:
                    failures.append((f"{fqcn.rsplit('.', 1)[1]}#{name}", failure_text(detail)))
            elif case.find("skipped") is not None:
                message = (case.find("skipped").get("message") or "").strip().splitlines()
                outcome = "SKIPPED" + (f" ({message[0][:300]})" if message else "")
            elif case.find("flakyFailure") is not None or case.find("flakyError") is not None:
                outcome = "RERUN (passed only on a retry)"
            else:
                outcome = "passed"
            found.setdefault(name, []).append(outcome)
    return found


def failure_text(detail: ET.Element) -> str:
    """A failure or error element's complete text: its type and whole message, or, with no message,
    the stack trace surefire wrote; cut at FULL_MESSAGE_LIMIT characters, the cut said."""
    kind = detail.get("type") or detail.tag
    message = (detail.get("message") or "").strip()
    text = message if message else (detail.text or "").strip()
    source = "message" if message else ("stack trace (no message)" if text else "nothing: no message, no trace")
    head = f"{detail.tag}, {kind}, {len(text)} characters of {source}"
    if len(text) > FULL_MESSAGE_LIMIT:
        head += f"; CUT at the first {FULL_MESSAGE_LIMIT}, {len(text) - FULL_MESSAGE_LIMIT} not shown"
        text = text[:FULL_MESSAGE_LIMIT]
    return head + "\n" + text


def grade(root: Path, reports: Path, since: float, whole: list[str], named: list[str]) -> int:
    problems: list[str] = []
    failures: list[tuple[str, str]] = []
    graded = 0
    for fqcn in whole:
        declared = declared_methods(root, fqcn)
        found = outcomes(reports, fqcn, since, problems, failures)
        if found is None:
            continue
        reported = sum(len(v) for v in found.values())
        passed = 0
        for method in declared:
            got = found.get(method, [])
            if len(got) == 1 and got[0] == "passed":
                passed += 1
                print(f"  passed   {fqcn.rsplit('.', 1)[1]}#{method}")
            else:
                shown = ", ".join(got) if got else "ABSENT from the report"
                print(f"  RED      {fqcn.rsplit('.', 1)[1]}#{method}: {shown}")
                problems.append(f"{fqcn}#{method}: {shown}")
        for extra in sorted(set(found) - set(declared)):
            problems.append(f"{fqcn}: the report holds {extra}, which the source does not declare")
        skipped = sum(1 for v in found.values() for o in v if o.startswith("SKIPPED"))
        failed = sum(1 for v in found.values() for o in v if o.startswith("FAILED"))
        print(f"  {fqcn}: {passed} of its {len(declared)} @Test methods RAN and passed "
              f"(this run's surefire XML: {reported} reported, {skipped} skipped, {failed} failed)")
        graded += passed
    for spec in named:
        if "#" not in spec:
            raise Misuse(f"--named wants FQCN#method[,method...], got {spec!r}")
        fqcn, methods = spec.split("#", 1)
        wanted = [m for m in methods.split(",") if m]
        if not wanted:
            raise Misuse(f"--named {spec!r} names no method")
        declared = declared_methods(root, fqcn)
        unknown = [m for m in wanted if m not in declared]
        if unknown:
            raise Misuse(f"--named {spec!r}: {unknown} not declared as @Test methods in {fqcn}")
        theirs: list[tuple[str, str]] = []
        found = outcomes(reports, fqcn, since, problems, theirs)
        if found is None:
            continue
        # Only the named methods are graded, so only theirs are printed in full.
        failures.extend(f for f in theirs if f[0].split("#", 1)[1] in wanted)
        for method in wanted:
            got = found.get(method, [])
            if len(got) == 1 and got[0] == "passed":
                graded += 1
                print(f"  passed   {fqcn.rsplit('.', 1)[1]}#{method}")
            else:
                shown = ", ".join(got) if got else "ABSENT from the report"
                print(f"  RED      {fqcn.rsplit('.', 1)[1]}#{method}: {shown}")
                problems.append(f"{fqcn}#{method}: {shown}")
    if graded == 0 and not problems:
        problems.append("zero tests ran and passed: a run that tested nothing proves nothing")
    for test, text in failures:
        head, _, body = text.partition("\n")
        print(f"FAILURE MESSAGE {test} ({head}):")
        for line in body.splitlines() or [""]:
            print(f"  | {line}")
    for problem in problems:
        print(f"GRADED RED: {problem}")
    if problems:
        return 1
    print(f"GRADED GREEN: {graded} test method(s) ran and passed, counted from this run's surefire XML")
    return 0


# --- self-test ----------------------------------------------------------------

SOURCE = """package org.example;
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ScenarioTest {
    @Test
    @Order(1)
    @DisplayName("step 1")
    void first() throws IOException {
    }

    @Test
    @Order(2)
    void second() {
    }
}
"""


# An assertAll's message as surefire writes it: a first line over 300 characters, then each
# sub-assertion on its own line -- the shape release run 9's macOS red had, cut at 300.
ASSERT_ALL = ("what the launched packaged JVM reports about itself: {" + ", ".join(
    f"key{i}=/private/var/folders/q2/T/junit-1/value-{i}" for i in range(12)) + "} (2 failures)\n"
    "\torg.opentest4j.AssertionFailedError: java.home is /private/var/folders/q2/T/junit-1/install\n"
    "\torg.opentest4j.AssertionFailedError: SUB-ASSERTION-TWO ==> expected: </private/var/h> but was: </var/h>")
LONG = "a long message " + "x" * 7000 + " PAST-THE-LIMIT"
TRACE = "java.lang.IllegalStateException\n\tat org.example.ScenarioTest.first(ScenarioTest.java:7) TRACE-LINE"


def _report(directory: Path, cases: list[tuple[str, str]]) -> None:
    suite = ET.Element("testsuite", name="org.example.ScenarioTest")
    for name, kind in cases:
        case = ET.SubElement(suite, "testcase", name=name, classname="org.example.ScenarioTest")
        if kind == "fail":
            ET.SubElement(case, "failure", message="expected: 1 but was: 2",
                          type="org.opentest4j.AssertionFailedError")
        elif kind == "assertall":
            ET.SubElement(case, "failure", message=ASSERT_ALL,
                          type="org.opentest4j.MultipleFailuresError").text = "MultipleFailuresError trace"
        elif kind == "long":
            ET.SubElement(case, "failure", message=LONG, type="org.opentest4j.AssertionFailedError")
        elif kind == "error-trace":
            ET.SubElement(case, "error", type="java.lang.IllegalStateException").text = TRACE
        elif kind == "skip":
            ET.SubElement(case, "skipped", message="Assumption failed: not run: an earlier step failed")
        elif kind == "flaky":
            ET.SubElement(case, "flakyFailure", message="first try")
        elif kind != "pass":
            raise ValueError(kind)
    # ElementTree writes a newline inside an attribute as &#10;, as surefire does.
    ET.ElementTree(suite).write(directory / "TEST-org.example.ScenarioTest.xml", encoding="utf-8",
                                xml_declaration=True)


def self_test() -> int:
    first_line = ASSERT_ALL.splitlines()[0]
    # (label, report, --named methods, exit, lines the output must hold, texts it must not hold)
    cases = [
        ("every method ran and passed", [("first", "pass"), ("second", "pass")], [], 0, [], ["FAILURE MESSAGE"]),
        ("zero tests: an empty report", [], [], 1, [], []),
        ("a skipped step (an assumption)", [("first", "pass"), ("second", "skip")], [], 1, [], ["FAILURE MESSAGE"]),
        ("every test skipped (run without -Dcometgui.e2e=true)", [("first", "skip"), ("second", "skip")], [], 1,
         [], []),
        ("a failed step", [("first", "fail"), ("second", "pass")], [], 1,
         ["FAILURE MESSAGE ScenarioTest#first (failure, org.opentest4j.AssertionFailedError, 22 characters of "
          "message):", "  | expected: 1 but was: 2"], []),
        ("a method missing from the report", [("first", "pass")], [], 1, [], []),
        ("a method that passed only on a retry", [("first", "pass"), ("second", "flaky")], [], 1, [], []),
        ("a test the source does not declare", [("first", "pass"), ("second", "pass"), ("third", "pass")], [], 1,
         [], []),
        ("a method reported twice", [("first", "pass"), ("first", "pass"), ("second", "pass")], [], 1, [], []),
        ("--named: the named method passed, another failed", [("first", "fail"), ("second", "pass")], ["second"], 0,
         [], ["FAILURE MESSAGE"]),
        ("--named: the named method failed: its whole message printed, the other's not",
         [("first", "long"), ("second", "assertall")], ["second"], 1,
         [f"FAILURE MESSAGE ScenarioTest#second (failure, org.opentest4j.MultipleFailuresError, "
          f"{len(ASSERT_ALL)} characters of message):",
          "  | \torg.opentest4j.AssertionFailedError: SUB-ASSERTION-TWO ==> expected: </private/var/h> but was: "
          "</var/h>"], ["ScenarioTest#first", "PAST-THE-LIMIT"]),
        ("--named: the named method skipped", [("first", "fail"), ("second", "skip")], ["second"], 1, [], []),
        ("a stale report", "stale", [], 1, [], []),
        ("no report at all", None, [], 1, [], []),
        ("an assertAll: every sub-assertion printed in full, the summary still cut at 300",
         [("first", "assertall"), ("second", "skip")], [], 1,
         [f"FAILURE MESSAGE ScenarioTest#first (failure, org.opentest4j.MultipleFailuresError, {len(ASSERT_ALL)} "
          "characters of message):",
          f"  | {first_line}",
          "  | \torg.opentest4j.AssertionFailedError: java.home is /private/var/folders/q2/T/junit-1/install",
          "  | \torg.opentest4j.AssertionFailedError: SUB-ASSERTION-TWO ==> expected: </private/var/h> but was: "
          "</var/h>",
          f"GRADED RED: org.example.ScenarioTest#first: FAILED ({first_line[:300]})"], []),
        ("a message over 6000 characters: cut there, the cut said",
         [("first", "long"), ("second", "pass")], [], 1,
         [f"FAILURE MESSAGE ScenarioTest#first (failure, org.opentest4j.AssertionFailedError, {len(LONG)} "
          f"characters of message; CUT at the first 6000, {len(LONG) - 6000} not shown):",
          f"  | {LONG[:6000]}"], ["PAST-THE-LIMIT"]),
        ("an error with no message: its stack trace printed",
         [("first", "error-trace"), ("second", "pass")], [], 1,
         ["FAILURE MESSAGE ScenarioTest#first (error, java.lang.IllegalStateException, "
          f"{len(TRACE)} characters of stack trace (no message)):",
          "  | \tat org.example.ScenarioTest.first(ScenarioTest.java:7) TRACE-LINE"], []),
    ]
    missed = 0
    with tempfile.TemporaryDirectory() as work:
        root = Path(work) / "root"
        source = root / MODULE_TESTS / "org/example/ScenarioTest.java"
        source.parent.mkdir(parents=True)
        source.write_text(SOURCE, encoding="utf-8")
        for index, (label, report, named, want, must, must_not) in enumerate(cases):
            reports = Path(work) / f"r{index}"
            reports.mkdir()
            since = time.time()
            if report == "stale":
                _report(reports, [("first", "pass"), ("second", "pass")])
                old = since - 3600
                os.utime(reports / "TEST-org.example.ScenarioTest.xml", (old, old))
            elif report is not None:
                _report(reports, report)
            captured = io.StringIO()
            saved, sys.stdout = sys.stdout, captured
            try:
                if named:
                    got = grade(root, reports, since, [], ["org.example.ScenarioTest#" + ",".join(named)])
                else:
                    got = grade(root, reports, since, ["org.example.ScenarioTest"], [])
            finally:
                sys.stdout = saved
            lines = captured.getvalue().splitlines()
            absent = [line for line in must if line not in lines]
            present = [text for text in must_not if text in captured.getvalue()]
            ok = got == want and not absent and not present
            missed += 0 if ok else 1
            why = "".join(f"; the output lacks the line {line[:160]!r}" for line in absent)
            why += "".join(f"; the output holds {text!r}" for text in present)
            print(f"  {'OK    ' if ok else 'MISSED'} {label}: exit {got}, expected {want}{why}")
        try:
            (root / MODULE_TESTS / "org/example/NestedTest.java").write_text(
                "class NestedTest {\n    @Nested\n    class Inner {}\n    @Test\n    void a() {}\n}\n",
                encoding="utf-8")
            declared_methods(root, "org.example.NestedTest")
            print("  MISSED a class with @Nested tests was counted")
            missed += 1
        except Misuse:
            print("  OK     a class with @Nested tests is refused as uncountable")
    total = len(cases) + 1
    if missed:
        print(f"release_e2e_grade.py --self-test: FAILED -- {missed} of {total} case(s) not graded as expected")
        return 1
    print(f"release_e2e_grade.py --self-test: PASSED -- {total} cases (one green; zero tests, a skip, every "
          "test skipped, a failure, a missing method, a retry, an undeclared test, a duplicate, a stale "
          "report and no report red; --named graded alone, its failure printed alone; @Nested refused; each "
          "failure's complete message printed: an assertAll's every line, over 6000 characters cut and said, a stack trace "
          "for no message)")
    return 0


def main(argv: list[str]) -> int:
    if argv == ["--self-test"]:
        return self_test()
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    parser.add_argument("--root", required=True, type=Path)
    parser.add_argument("--reports", required=True, type=Path)
    parser.add_argument("--since", required=True, type=float)
    parser.add_argument("--whole", action="append", default=[])
    parser.add_argument("--named", action="append", default=[])
    args = parser.parse_args(argv)
    if not args.whole and not args.named:
        print("release_e2e_grade.py: name a class with --whole or --named", file=sys.stderr)
        return 2
    try:
        return grade(args.root, args.reports, args.since, args.whole, args.named)
    except Misuse as problem:
        print(f"release_e2e_grade.py: CANNOT GRADE: {problem}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
