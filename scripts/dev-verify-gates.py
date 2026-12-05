#!/usr/bin/env python3
"""Map changed files to the scripts/verify-all-gates.sh controls that grade them.

    python3 scripts/dev-verify-gates.py FILE...      one line per file:
                                                     FILE<TAB>control,control<TAB>why
                                                     (controls "-" when none)
    python3 scripts/dev-verify-gates.py --self-test  the mapping over every gate script

scripts/dev-verify.sh prints what this says; it is not a gate.  Until Phase 16
unit 16b dev-verify.sh routed every changed ``scripts/*.sh`` to
``scripts/verify-shell-gates.sh`` -- the PHASE-02 application-shell control --
so a change to ``verify-workflow-gates.sh`` was told to run the shell control.
The mapping is now read from the registry itself (``verify-all-gates.sh
--harnesses``), never written by hand here:

* ``scripts/verify-all-gates.sh`` is the registry: every control;
* a control's own harness (``verify-workflow-gates.sh``, ``check-workflows.sh``,
  ...) maps to that control;
* any other file maps to each control whose harness names it -- by its path
  or its file name (a mention in a comment counts: over-inclusive, never
  silent).  A file no harness names maps to none, and dev-verify.sh says so:
  what a harness reaches only through another script is not seen.

--self-test enumerates every ``scripts/verify-*-gates.sh`` on disk and every
harness in the registry and requires: each gate script but the registry is
exactly one control's harness (a gate script no control runs is red); each
harness maps to its own control and no other; the registry maps to every control; a file no
harness names maps to none; and scripts/dev-verify.sh routes through this
script, names no control by hand, and does not tell a unit that its sign-off
is a full build.  It then grades dev-verify.sh's old rule (every shell script
to the shell control) with the same checks and requires them to refuse it.

Exit status: 0 mapped / self-test OK; 1 self-test FAILED; 2 misuse.
"""
from __future__ import annotations

import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
REGISTRY = "scripts/verify-all-gates.sh"
DEV_VERIFY = "scripts/dev-verify.sh"


def harnesses(root: Path = ROOT) -> dict[str, str]:
    """{control: harness path}, in the registry's own order, from verify-all-gates.sh."""
    out = subprocess.run(["bash", str(root / REGISTRY), "--harnesses"], cwd=root,
                         capture_output=True, text=True, check=True).stdout
    table = {}
    for line in out.splitlines():
        name, _, script = line.partition("\t")
        if not name or not script:
            raise SystemExit(f"dev-verify-gates: unreadable --harnesses line {line!r}")
        table[name] = script
    if not table:
        raise SystemExit("dev-verify-gates: verify-all-gates.sh --harnesses listed no control")
    return table


def names(text: str, path: str) -> bool:
    """Whether a harness's text names ``path``: its repository path or its file name, whole."""
    base = Path(path).name
    edge = r"[A-Za-z0-9_.-]"
    return path in text or re.search(rf"(?<!{edge}){re.escape(base)}(?!{edge})", text) is not None


def mapping(path: str, table: dict[str, str], texts: dict[str, str]) -> tuple[list[str], str]:
    """The controls that grade a change to ``path``, and why."""
    if path == REGISTRY:
        return list(table), "the registry of every control"
    own = [name for name, script in table.items() if script == path]
    if own:
        # A harness is graded by its own control.  Other harnesses name it only in passing (a
        # comment, a precedent), and sending a change to them too sends it to the wrong gate.
        return own, "its own control's harness"
    named = [name for name, script in table.items() if names(texts[name], path)]
    if named:
        return named, "named in the harness"
    return [], "no control's harness names it"


def read_texts(table: dict[str, str], root: Path = ROOT) -> dict[str, str]:
    return {name: (root / script).read_text(encoding="utf-8", errors="replace")
            for name, script in table.items()}


def check(mapper, table: dict[str, str], gate_scripts: list[str], dev_verify: str) -> list[str]:
    """Every problem with ``mapper`` (path -> controls) over the gate scripts; none is green."""
    problems = []
    for script in gate_scripts:
        if script == REGISTRY:
            continue
        owners = [name for name, harness in table.items() if harness == script]
        if len(owners) != 1:
            problems.append(f"{script} is the harness of {len(owners)} control(s) {owners}, not exactly one")
            continue
        got = mapper(script)
        if got != owners:
            problems.append(f"{script} maps to {got}, not to its own control {owners}")
    for name, harness in table.items():
        got = mapper(harness)
        if got != [name]:
            problems.append(f"{harness}, {name}'s harness, maps to {got}, not to {[name]}")
    if mapper(REGISTRY) != list(table):
        problems.append(f"{REGISTRY} maps to {mapper(REGISTRY)}, not every control")
    stray = "scripts/no-harness-names-this-16b.sh"
    if mapper(stray):
        problems.append(f"{stray}, which no harness names, maps to {mapper(stray)}")
    if "dev-verify-gates.py" not in dev_verify:
        problems.append(f"{DEV_VERIFY} does not route changed files through scripts/dev-verify-gates.py")
    for script in gate_scripts:
        if script != REGISTRY and re.search(rf"\b{re.escape(script)}\b", dev_verify):
            problems.append(f"{DEV_VERIFY} names {script} by hand; the mapping is the registry's")
    if re.search(r"signed off[^\n]*\n?[^\n]*scripts/build\.sh", dev_verify) \
            or re.search(r"all [0-9]+ controls", dev_verify):
        problems.append(f"{DEV_VERIFY} says a unit is signed off by a full build, or counts the controls "
                        "by hand")
    return problems


def self_test() -> int:
    table = harnesses()
    texts = read_texts(table)
    gate_scripts = sorted(str(p.relative_to(ROOT)) for p in (ROOT / "scripts").glob("verify-*-gates.sh"))
    dev_verify = (ROOT / DEV_VERIFY).read_text(encoding="utf-8")
    print(f"dev-verify-gates --self-test: {len(table)} control(s) in the registry, "
          f"{len(gate_scripts)} scripts/verify-*-gates.sh on disk")
    results = []
    if len(gate_scripts) < 2 or REGISTRY not in gate_scripts:
        print("  FAIL the gate scripts were not found on disk -- nothing would be checked")
        return 1
    for script in gate_scripts + sorted(set(table.values()) - set(gate_scripts)):
        got, why = mapping(script, table, texts)
        print(f"  {script:<42} -> {','.join(got) or '(none)'}  ({why})")
    problems = check(lambda p: mapping(p, table, texts)[0], table, gate_scripts, dev_verify)
    for problem in problems:
        print(f"  FAIL {problem}")
    results.append(not problems)
    print(f"  {'ok  ' if not problems else 'FAIL'} the mapping: every gate script to its own control")

    # The old rule, graded by the same checks, must be refused (a check that cannot go red is
    # no check): every shell script to the shell control, every other file to none.
    def old_rule(path):
        if path == REGISTRY:
            return list(table)
        return ["shell"] if re.fullmatch(r"scripts/(?:[^/]+/)?[^/]+\.sh", path) \
            and not path.startswith("scripts/ci/") else []
    refused = check(old_rule, table, gate_scripts, dev_verify)
    bit = any("verify-workflow-gates.sh maps to ['shell']" in p for p in refused)
    results.append(bit)
    print(f"  {'ok  ' if bit else 'FAIL'} control: the old rule (every shell script to shell) refused"
          f"{'' if bit else ' -- it was NOT refused naming verify-workflow-gates.sh'}"
          f" ({len(refused)} problem(s))")
    if all(results):
        print(f"dev-verify-gates: self-test OK -- {len(gate_scripts)} gate script(s) and "
              f"{len(table)} harness(es) each mapped to its own control; the old rule refused")
        return 0
    print("dev-verify-gates: SELF-TEST FAILED")
    return 1


def main(argv: list[str]) -> int:
    if argv in (["-h"], ["--help"]):
        print(__doc__)
        return 0
    if argv == ["--self-test"]:
        return self_test()
    if not argv or any(a.startswith("-") for a in argv):
        print("usage: dev-verify-gates.py FILE... | --self-test", file=sys.stderr)
        return 2
    table = harnesses()
    texts = read_texts(table)
    for path in argv:
        got, why = mapping(path, table, texts)
        # "-" for none: bash's read collapses an empty field between two tabs.
        print(f"{path}\t{','.join(got) or '-'}\t{why}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
