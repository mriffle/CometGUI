"""bash32_compat -- the release job's shell scripts against macOS's /bin/bash 3.2.

macOS's own ``/bin/bash`` is GNU bash 3.2.57, and the release workflow's macOS
job runs every step with it (``shell: /bin/bash --noprofile --norc -e -o
pipefail {0}``, and ``bash`` on its PATH is the same 3.2).  Release run 10
(2026-12-03) stopped on macOS at its first script::

    scripts/ci/release-platform-checks.sh: line 562: unexpected EOF while
    looking for matching `''

because a here-document inside ``$( )`` held an apostrophe: bash 3.2 scans a
command substitution's text as code to find its closing parenthesis, here-
document bodies and comments included.  The same scan takes a ``case``
pattern's ``)`` as the end of the substitution -- an error that ``bash -n``
does not see, because the substitution is parsed only when it runs.

This module is a STATIC check that needs nothing optional (no bash 3.2 on the
host); scripts/ci/check-workflows.py runs it, so the ``workflows`` gate holds
it.  It is not a bash parser: it finds the constructs named in ``RULES`` in the
scripts the release workflow runs, followed through what they start.

Which scripts: every ``run: bash scripts/...sh`` step of
.github/workflows/release.yml (one matrix job: Linux, Windows AND macOS), and,
transitively, every tracked ``.sh`` such a script names through
``${SCRIPT_DIR}``/``${HERE}``/``${DIR}`` (its own directory) or
``${ROOT}``/``${PROJECT_ROOT}`` (the repository), or as ``bash``/``source``/
``.`` ``scripts/...sh``.  The three ``$( )`` rules hold in every one of them
with no exception.  The bash-4 constructs hold in every one of them except
where ``EXEMPT`` names the file, the rule, a piece of the line and why that
line never runs on macOS; an exemption that matches nothing is itself a
problem, so the table cannot outlive what it excuses.

Usage::

    python3 scripts/ci/bash32_compat.py [--root DIR]   # prints the scripts and any problem

Exit status: 0 none, 1 problems.
"""

from __future__ import annotations

import argparse
import re
import subprocess
import sys
from pathlib import Path

RELEASE_WORKFLOW = ".github/workflows/release.yml"

COMSUB_RULE = ("a $( ) that bash 3.2 reads differently: it finds the end of a command "
               "substitution by matching quotes and parentheses alone, here-document bodies, "
               "comments and case patterns included, and here that ends {where}")
COMSUB_HINTS = {
    "heredoc": "write the here-document to a file first",
    "case": "put the case statement in a function, or write each pattern as (pattern)",
    "comment": "take the comment out of the substitution",
}

# (rule, pattern, what it is).  Matched on the code only: single-quoted text,
# comments and here-document bodies are blanked first.
BASH4 = [
    ("assoc-or-nameref", re.compile(r"(?<![\w-])(?:declare|local|typeset|readonly)\s+-[A-Za-z]*[AnNgluc]"),
     "declare/local -A (associative array), -n (nameref), -g, -l, -u or -c: bash 4"),
    ("mapfile", re.compile(r"(?<![\w-])(?:mapfile|readarray|coproc)\b"), "mapfile/readarray/coproc: bash 4"),
    ("case-modification", re.compile(r"\$\{[#!]?[A-Za-z_][A-Za-z0-9_]*(?:\[[^]]*\])?(?:\^\^?|,,?)"),
     "${var^^} / ${var,,} case modification: bash 4"),
    ("transformation", re.compile(r"\$\{[A-Za-z_][A-Za-z0-9_]*(?:\[[^]]*\])?@[QEPAaKkUuL]\}"),
     "${var@Q} transformation: bash 4.4"),
    ("pipe-stderr", re.compile(r"\|&"), "|& (pipe standard error): bash 4"),
    ("append-both", re.compile(r"&>>"), "&>> (append both streams): bash 4"),
    ("test-v", re.compile(r"(?:\[\[|\[|\btest)\s+-v\s"), "[[ -v name ]]: bash 4.2"),
    ("wait-n", re.compile(r"\bwait\s+-n\b"), "wait -n: bash 4.3"),
    ("shopt-4", re.compile(r"\bshopt\s+-[su]\s+[^;\n]*\b(?:globstar|lastpipe|autocd|checkjobs|direxpand|"
                           r"dirspell|globasciiranges|inherit_errexit|localvar_inherit|"
                           r"assoc_expand_once)\b"), "a bash-4 shopt option"),
    ("brace-step", re.compile(r"\{-?[0-9A-Za-z]+\.\.-?[0-9A-Za-z]+\.\.-?[0-9]+\}"),
     "{a..b..step} brace expansion: bash 4"),
    ("brace-zero-pad", re.compile(r"\{0[0-9]+\.\.[0-9]+\}"), "{01..10} zero-padded brace expansion: bash 4"),
    ("negative-index", re.compile(r"\$\{[A-Za-z_][A-Za-z0-9_]*\[\s*-[0-9]"),
     "${array[-1]} negative subscript: bash 4.3"),
    ("negative-length", re.compile(r"\$\{[A-Za-z_][A-Za-z0-9_]*:[^-=?+}:][^}:]*:\s*-[0-9]"),
     "${var:offset:-n} negative length: bash 4.2"),
    ("named-fd", re.compile(r"(?<![$\w])\{[A-Za-z_][A-Za-z0-9_]*\}(?:<>|>>|<|>)&?"), "{fd}> named file descriptor: bash 4.1"),
    ("bash4-variable", re.compile(r"\$\{?(?:BASHPID|EPOCHSECONDS|EPOCHREALTIME|BASH_ARGV0|SRANDOM)\b"),
     "a variable bash 3.2 does not set"),
    ("case-fallthrough", re.compile(r";;&|(?<![;&]);&"), ";& / ;;& in case: bash 4"),
    ("read-4", re.compile(r"\bread\b[^;\n|&]*\s-[A-Za-z]*[Ni]\b"), "read -N / read -i: bash 4"),
    ("printf-time", re.compile(r"\bprintf\b[^;\n]*%\([^)]*\)T"), "printf %(...)T: bash 4.2"),
]
BASH4_NAMES = {rule for rule, _, _ in BASH4}

# (file, rule, a piece of the offending line, why that line never runs on macOS).
EXEMPT = [
    ("scripts/build.sh", "mapfile", "mapfile -t reports",
     "stage_artefacts; the release job runs build.sh only as --only toolchain and --only python "
     "(scripts/ci/toolchain.sh, scripts/ci/python-env.sh)"),
    ("scripts/ci/integration-tests.sh", "mapfile", "mapfile -t src_roots",
     "build.sh's integration stage; the release job runs build.sh only as --only toolchain and "
     "--only python"),
    ("scripts/ci/integration-tests.sh", "mapfile", "mapfile -t FOUND",
     "build.sh's integration stage; the release job runs build.sh only as --only toolchain and "
     "--only python"),
    ("scripts/ci/container-packages.sh", "assoc-or-nameref", "declare -A VERSION=() SHA=()",
     "runs only as root in the Linux release job's Debian 12 container"),
    ("scripts/ci/container-packages.sh", "assoc-or-nameref", "declare -A seen=()",
     "runs only as root in the Linux release job's Debian 12 container"),
    ("scripts/e2e/build-bridge.sh", "assoc-or-nameref", "declare -A wanted=",
     "release-no-test-bridge.sh starts it only from its --self-test, which refuses any host but "
     "Linux; Tier B builds its bridge in Java (BridgeJar)"),
    ("scripts/package/smoke-installed.sh", "case-modification", "${class,,}.jar\" -C",
     "the Linux archive's smoke (release-smoke.sh step 5 runs only on Linux), in its --self-test"),
    ("scripts/package/smoke-installed.sh", "case-modification", "app.classpath=\\$APPDIR/${class,,}.jar",
     "the Linux archive's smoke (release-smoke.sh step 5 runs only on Linux), in its --self-test"),
]

_REFERENCE = re.compile(
    r"\$\{?(SCRIPT_DIR|HERE|DIR|ROOT|PROJECT_ROOT)\}?/([\w./-]+\.sh)\b"
    r"|(?:^|[\s;(&|])(?:bash|source|\.)\s+\"?(scripts/[\w./-]+\.sh)\b")
_OWN_DIRECTORY = {"SCRIPT_DIR", "HERE", "DIR"}
_WORD_BREAK = " \t\n;|&(){}"


def tracked_scripts(root: Path) -> set[str]:
    """The tracked ``.sh`` files, or every one on disk when this is not a git work tree."""
    try:
        out = subprocess.run(["git", "-C", str(root), "ls-files", "*.sh"], check=True,
                             capture_output=True, text=True).stdout
        tracked = {line for line in out.splitlines() if line}
        if tracked:
            return tracked
    except (OSError, subprocess.CalledProcessError):
        pass
    return {p.relative_to(root).as_posix() for p in root.rglob("*.sh")
            if not ({"_build", "target", ".git", "tools", "scratch"} & set(p.relative_to(root).parts))}


def release_scripts(root: Path) -> list[str]:
    """The scripts the release workflow runs, followed through what they start."""
    workflow = root / RELEASE_WORKFLOW
    if not workflow.is_file():
        return []
    known = tracked_scripts(root)
    start = re.findall(r"^\s*run:\s*bash\s+(scripts/[\w./-]+\.sh)\s*$",
                       workflow.read_text(encoding="utf-8"), re.MULTILINE)
    seen: set[str] = set()
    todo = list(dict.fromkeys(start))
    while todo:
        script = todo.pop(0)
        if script in seen or not (root / script).is_file():
            continue
        seen.add(script)
        for line in (root / script).read_text(encoding="utf-8", errors="replace").splitlines():
            if line.lstrip().startswith("#"):
                continue
            for match in _REFERENCE.finditer(line):
                variable, path, plain = match.groups()
                if plain:
                    named = plain
                elif variable in _OWN_DIRECTORY:
                    named = (Path(script).parent / path).as_posix()
                else:
                    named = path
                parts: list[str] = []
                for part in named.split("/"):
                    if part == "..":
                        if parts:
                            parts.pop()
                    elif part not in ("", "."):
                        parts.append(part)
                named = "/".join(parts)
                if named in known and named not in seen:
                    todo.append(named)
    return sorted(seen)


def bash32_end(text: str, i: int, mode: str = "comsub") -> int | None:
    """Where bash 3.2 ends what starts at ``i`` (just after ``$(``, ``"``, ``${`` or a backquote):
    quotes, backslashes and parentheses alone, as its parse_matched_pair reads them; ``None`` at
    the end of the text ("unexpected EOF")."""
    n = len(text)
    depth = 1
    while i < n:
        c = text[i]
        if c == "\\":
            i += 2
            continue
        if mode == "dq":
            if c == '"':
                return i
            if text.startswith("$(", i) or text.startswith("${", i):
                end = bash32_end(text, i + 2, "comsub" if text[i + 1] == "(" else "brace")
                if end is None:
                    return None
                i = end + 1
                continue
            if c == "`":
                end = bash32_end(text, i + 1, "backtick")
                if end is None:
                    return None
                i = end + 1
                continue
            i += 1
            continue
        if mode == "backtick" and c == "`":
            return i
        if mode == "brace" and c == "}":
            return i
        if c == "'":
            end = text.find("'", i + 1)
            if end < 0:
                return None
            i = end + 1
            continue
        if c == '"':
            end = bash32_end(text, i + 1, "dq")
            if end is None:
                return None
            i = end + 1
            continue
        if mode == "comsub":
            if c == "`":
                end = bash32_end(text, i + 1, "backtick")
                if end is None:
                    return None
                i = end + 1
                continue
            if c == "(":
                depth += 1
            elif c == ")":
                depth -= 1
                if depth == 0:
                    return i
        i += 1
    return None


def scan(text: str) -> tuple[list[tuple[int, str]], str]:
    """The command substitutions bash 3.2 reads differently, as (line, detail), and the code with
    single-quoted text, comments and here-document bodies blanked."""
    findings: list[tuple[int, str]] = []
    masked = list(text)
    n = len(text)
    stack: list[str] = ["top"]
    pending: list[tuple[str, bool]] = []
    # The outermost $( ) now open: [start just after "$(", its line, what is inside it].
    outer: list = []
    i = 0
    line = 1

    def blank(start: int, end: int) -> None:
        for k in range(start, min(end, n)):
            if masked[k] != "\n":
                masked[k] = " "

    def word_start(k: int) -> bool:
        return k == 0 or text[k - 1] in _WORD_BREAK

    def word_at(k: int, word: str) -> bool:
        end = k + len(word)
        return text.startswith(word, k) and word_start(k) and (end >= n or text[end] in _WORD_BREAK)

    def inside(kind: str) -> None:
        if outer:
            outer[2].add(kind)

    def open_comsub(at: int) -> None:
        if "comsub" not in stack:
            outer[:] = [at + 2, line, set()]
        stack.append("comsub")

    def close_comsub(at: int) -> None:
        stack.pop()
        if "comsub" not in stack and outer:
            start, opened, kinds = outer
            outer.clear()
            ends = bash32_end(text, start)
            if ends != at:
                where = ("nowhere: the script ends first ('unexpected EOF')" if ends is None
                         else f"early, at the ) of {text[max(start, ends - 30):ends + 1]!r} on "
                              f"line {text.count(chr(10), 0, ends) + 1}")
                hints = "; ".join(COMSUB_HINTS[k] for k in sorted(kinds)) or "match its quotes"
                findings.append((opened, COMSUB_RULE.format(where=where) + f" -- {hints}"))

    while i < n:
        c = text[i]
        top = stack[-1]
        if c == "\n":
            line += 1
            i += 1
            while pending:
                delimiter, strip = pending.pop(0)
                body_start = i
                while i < n:
                    end = text.find("\n", i)
                    end = n if end < 0 else end
                    current = text[i:end]
                    line += 1
                    i = end + 1 if end < n else n
                    if (current.lstrip("\t") if strip else current) == delimiter:
                        blank(body_start, end)
                        break
                else:
                    blank(body_start, n)
            continue
        if c == "\\":
            if i + 1 < n and text[i + 1] == "\n":
                line += 1
            i += 2
            continue
        if top == "dq":
            if c == '"':
                stack.pop()
                i += 1
            elif text.startswith("$((", i):
                stack.append("arith")
                i += 3
            elif text.startswith("$(", i):
                open_comsub(i)
                i += 2
            elif text.startswith("${", i):
                stack.append("brace")
                i += 2
            elif c == "`":
                stack.append("backtick")
                i += 1
            else:
                i += 1
            continue
        if c == "'":
            ansi = i > 0 and text[i - 1] == "$"
            k = i + 1
            while k < n and text[k] != "'":
                k += 2 if (ansi and text[k] == "\\") else 1
            line += text.count("\n", i, k)
            blank(i + 1, k)
            i = k + 1
            continue
        if c == '"':
            stack.append("dq")
            i += 1
            continue
        if top == "brace" and c == "}":
            stack.pop()
            i += 1
            continue
        if top == "arith" and text.startswith("))", i):
            stack.pop()
            i += 2
            continue
        if top == "backtick" and c == "`":
            stack.pop()
            i += 1
            continue
        if c == "#" and word_start(i) and top not in ("brace", "arith"):
            end = text.find("\n", i)
            end = n if end < 0 else end
            inside("comment")
            blank(i, end)
            i = end
            continue
        if text.startswith("$((", i):
            stack.append("arith")
            i += 3
            continue
        if text.startswith("$(", i):
            open_comsub(i)
            i += 2
            continue
        if text.startswith("${", i):
            stack.append("brace")
            i += 2
            continue
        if c == "`":
            stack.append("backtick")
            i += 1
            continue
        if top in ("brace", "arith"):
            i += 1
            continue
        if c == "(":
            stack.append("paren")
            i += 1
            continue
        if c == ")":
            if top == "comsub":
                close_comsub(i)
            elif top == "paren":
                stack.pop()
            i += 1
            continue
        if text.startswith("<<", i) and not text.startswith("<<<", i):
            k = i + 2
            strip = k < n and text[k] == "-"
            if strip:
                k += 1
            while k < n and text[k] in " \t":
                k += 1
            start = k
            while k < n and text[k] not in " \t\n;|&()<>":
                k += 1
            delimiter = re.sub(r"[\"'\\]", "", text[start:k])
            if delimiter:
                pending.append((delimiter, strip))
                inside("heredoc")
            i = k
            continue
        if word_at(i, "case"):
            inside("case")
            stack.append("case")
            i += 4
            continue
        if top == "case" and word_at(i, "esac"):
            stack.pop()
            i += 4
            continue
        i += 1
    if outer:
        findings.append((outer[1], COMSUB_RULE.format(where="nowhere: bash 4 does not close it either")))
    return findings, "".join(masked)


def problems(root: Path) -> tuple[list[str], list[str]]:
    """(the scripts checked, the problems found)."""
    scripts = release_scripts(root)
    found: list[str] = []
    if not scripts:
        found.append(f"{RELEASE_WORKFLOW}: no `run: bash scripts/...sh` step found to follow")
    used = [False] * len(EXEMPT)
    for script in scripts:
        text = (root / script).read_text(encoding="utf-8", errors="replace")
        comsub, code = scan(text)
        for number, detail in comsub:
            found.append(f"{script}:{number}: {detail}")
        lines = text.splitlines()
        for number, code_line in enumerate(code.splitlines(), 1):
            for rule, pattern, what in BASH4:
                if not pattern.search(code_line):
                    continue
                original = lines[number - 1] if number <= len(lines) else code_line
                excused = False
                for index, (path, exempt_rule, piece, _why) in enumerate(EXEMPT):
                    if path == script and exempt_rule == rule and piece in original:
                        used[index] = True
                        excused = True
                if not excused:
                    found.append(f"{script}:{number}: {original.strip()[:100]!r} -- {what}; macOS's "
                                 "/bin/bash is 3.2")
    for index, (path, rule, piece, why) in enumerate(EXEMPT):
        if not used[index]:
            found.append(f"bash32_compat.EXEMPT: {path} {rule} {piece!r} excuses nothing ({why}); "
                         "remove it")
    return scripts, found


def main(argv: list[str]) -> int:
    here = Path(__file__).resolve().parent
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--root", default=str(here.parent.parent))
    args = parser.parse_args(argv)
    scripts, found = problems(Path(args.root).resolve())
    print(f"bash32_compat: {len(scripts)} script(s) the release workflow runs: {' '.join(scripts)}")
    for problem in found:
        print(f"  * {problem}")
    print(f"bash32_compat: {'FAILED' if found else 'PASSED'} -- {len(found)} problem(s)")
    return 1 if found else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
