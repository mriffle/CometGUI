#!/usr/bin/env python3
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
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
"""The Windows Thermo RAW smoke test's fetch and grade (AC-TST-11; Phase 16 unit 11).

``scripts/ci/nightly-windows-raw.sh`` runs, on the nightly Windows job:

1. ``fetch --dest DIR``: the RAW fixture directory. ``ph050213_18.raw``
   (``DECISIONS.rst``, ``D-019``; PRIDE ``PXD002914``) fetched from PRIDE in
   one attempt and held to its size and SHA-256 -- any other bytes are
   refused, never retried, never committed -- and a copy of the committed
   WH8102 proteome held to its pin. Nothing else may be in the directory. Its
   path must be plain ASCII with no ``&``, ``<`` or ``"``: the product refuses
   other characters in a spectrum folder on Windows (Phase 16 units 10b and
   10f), and a refusal is not what this test is for.
2. Maven, once: ``org.cometgui.app.matrix.WindowsRawSmoke`` (cometgui-app's
   test code), which installs every Comet the product offers on Windows with
   its Thermo companions through the product's Tool Manager, and runs the
   product's whole Comet -> Percolator workflow on the RAW file twice for each,
   writing one row per run under ``REPORT/rows/``.
3. ``grade --report REPORT --fixture DIR --maven-exit N``: GREEN only when,
   for every Comet ``manifests/tools.json`` offers on ``windows-x86-64`` (read
   here, independently of the product), both rows exist and every check in
   them passed; the row searched the pinned RAW file (its digest) in this
   fixture (its digest, recomputed here); Comet searched at least one spectrum;
   the first run equals its reviewed golden exactly
   (``cometgui-app/src/test/resources/goldens/comet-<c>_percolator-3.07.1/
   fixture-<digest>.windows-x86-64.json``, compared by the version matrix's own
   ``compare_golden``); the goldens obey R-TEST-07's review rule; and Maven
   exited 0. A Comet with no reviewed golden is RED, and its candidate golden
   is printed for a person to review -- never written into the tree.

``--self-test`` proves every red above, and the refusals of ``fetch``, on
synthetic rows and files in a temporary directory (offline; ``file://``).

Standard library only. Exit status: 0 green; 1 red (each problem printed);
2 misuse; 3 the fixture refused (fetch); 7 a self-test case misbehaved.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import shutil
import sys
import tempfile
import urllib.error
import urllib.request
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent
sys.path.insert(0, str(ROOT / "scripts" / "matrix"))
sys.path.insert(0, str(ROOT / "scripts"))

import check_goldens  # noqa: E402
import matrix  # noqa: E402  (compare_golden: the version matrix's own comparison)

EXIT_GREEN, EXIT_RED, EXIT_MISUSE, EXIT_REFUSED, EXIT_SELF_TEST = 0, 1, 2, 3, 7

PLATFORM = "windows-x86-64"

#: The Percolator every run trains with. WindowsRawSmoke.PERCOLATOR names the
#: same release; if the two ever disagree a required row is missing, which is red.
PERCOLATOR = "3.07.1"

#: D-019's file, as DECISIONS.rst records it. The fallback (ph280213_36.raw) is
#: D-019's too, used only if this one cannot be read on Windows; any other file
#: is a question for the owner.
RAW = {
    "name": "ph050213_18.raw",
    "url": "https://ftp.pride.ebi.ac.uk/pride/data/archive/2015/10/PXD002914/ph050213_18.raw",
    "bytes": 9961477,
    "sha256": "b5ebbb2e24dcbdbeeb44ddff690c102f7901a43c5d004edc501dadf9c9e01c6c",
}

#: The committed proteome (fixtures/synechococcus-wh8102/ATTRIBUTION.txt).
FASTA = {
    "path": ROOT / "fixtures" / "synechococcus-wh8102" / "UP000001422_84588.fasta",
    "bytes": 1080427,
    "sha256": "b4c8aaf48778566e87b0517af6f861bf0b93b33a3ebd95fd071bab9a6dd1750d",
}

MANIFEST = ROOT / "manifests" / "tools.json"
DOWNLOAD_SECONDS = 300
FORBIDDEN_IN_PATH = '&<"'


class Refused(Exception):
    """The fixture directory is not the fixture."""


def sha256_of(path: Path) -> str:
    digest = hashlib.sha256()
    with open(path, "rb") as stream:
        for block in iter(lambda: stream.read(1 << 20), b""):
            digest.update(block)
    return digest.hexdigest()


def fixture_digest(directory: Path) -> str:
    """The digest WindowsRawSmoke (and the version matrix) keys a golden by: the
    SHA-256 of the sorted lines "<sha256>  <name>" of the *.raw and *.fasta found."""
    files = sorted((p for p in Path(directory).iterdir()
                    if p.is_file() and p.suffix.lower() in (".raw", ".fasta")), key=lambda p: p.name)
    lines = "".join(f"{sha256_of(p)}  {p.name}\n" for p in files)
    return hashlib.sha256(lines.encode("utf-8")).hexdigest()


# ===========================================================================
# fetch
# ===========================================================================

def check_destination(dest: Path) -> None:
    text = str(dest.resolve())
    if not text.isascii() or any(c in text for c in FORBIDDEN_IN_PATH):
        raise Refused(f"{text}: the fixture directory's path must be plain ASCII with none of "
                      f"{FORBIDDEN_IN_PATH!r} -- the product refuses such a spectrum folder on Windows")
    if dest.resolve().is_relative_to((ROOT / "fixtures").resolve()):
        raise Refused(f"{text}: the RAW file is never put under fixtures/ (it is not committed, D-019)")


def download(url: str, dest: Path, want_bytes: int, want_sha: str) -> None:
    """One attempt; the body must have exactly the pinned size and SHA-256."""
    request = urllib.request.Request(url, headers={"User-Agent": "CometGUI-fixture-fetch"})
    try:
        with urllib.request.urlopen(request, timeout=DOWNLOAD_SECONDS) as response:
            body = response.read()
    except (urllib.error.URLError, OSError, ValueError) as error:
        raise Refused(f"{url}: the download failed ({type(error).__name__}: {error}); nothing "
                      "was searched") from None
    observed = hashlib.sha256(body).hexdigest()
    if len(body) != want_bytes or observed != want_sha:
        raise Refused(f"{url}: PIN MISMATCH -- {len(body)} bytes, SHA-256 {observed}; the pin is "
                      f"{want_bytes} bytes, SHA-256 {want_sha}. These are not D-019's bytes")
    temporary = dest.with_name(dest.name + ".part")
    temporary.write_bytes(body)
    temporary.replace(dest)


def fetch(dest: Path, raw: dict = RAW, fasta: dict = FASTA) -> str:
    """Make the fixture directory; returns its digest. Raises Refused."""
    dest = Path(dest)
    check_destination(dest)
    dest.mkdir(parents=True, exist_ok=True)
    target = dest / raw["name"]
    if target.is_file() and target.stat().st_size == raw["bytes"] and sha256_of(target) == raw["sha256"]:
        print(f"fetch: {raw['name']} already here, {raw['bytes']} bytes, SHA-256 {raw['sha256']} (the pin)")
    else:
        print(f"fetch: {raw['url']}")
        download(raw["url"], target, raw["bytes"], raw["sha256"])
        print(f"fetch: {raw['name']}: {raw['bytes']} bytes, SHA-256 {raw['sha256']} (the pin)")
    source = Path(fasta["path"])
    if not source.is_file() or source.stat().st_size != fasta["bytes"] or sha256_of(source) != fasta["sha256"]:
        raise Refused(f"{source}: the committed FASTA is not the pinned one ({fasta['bytes']} bytes, SHA-256 "
                      f"{fasta['sha256']}); a checkout that converts line endings would do this")
    copy = dest / source.name
    shutil.copyfile(source, copy)
    if sha256_of(copy) != fasta["sha256"]:
        raise Refused(f"{copy}: the copy of the FASTA does not hold its pin")
    print(f"fetch: {source.name}: {fasta['bytes']} bytes, SHA-256 {fasta['sha256']} (the pin)")
    extra = sorted(p.name for p in dest.iterdir() if p.name not in (raw["name"], source.name))
    if extra:
        raise Refused(f"{dest}: holds {extra} besides the fixture; the run reads exactly one *.raw and one "
                      "*.fasta")
    digest = fixture_digest(dest)
    print(f"fetch: fixture {dest} digest {digest}")
    return digest


# ===========================================================================
# grade
# ===========================================================================

def offered_comets(manifest: Path = MANIFEST) -> list:
    """Every Comet release manifests/tools.json carries for windows-x86-64, read as plain JSON."""
    document = json.loads(Path(manifest).read_text(encoding="utf-8"))
    return sorted(a["version"] for a in document["artefacts"]
                  if a["tool"] == "comet" and f"{a['os']}-{a['arch']}" == PLATFORM)


def row_id(comet: str) -> str:
    return f"raw:comet-{comet}:percolator-{PERCOLATOR}:{PLATFORM}"


def candidate_golden(row: dict) -> dict:
    observed = row["observed"]
    return {
        "key": observed["goldenKey"],
        "platform": PLATFORM,
        "fixtureDigest": observed["fixtureDigest"],
        "fixture": "DESCRIBE THE FIXTURE",
        "comparison": "exact",
        "why": "DESCRIBE WHY EXACT",
        "expected": observed.get("metrics", {}),
        "tolerances": {},
    }


def grade(report: Path, fixture: Path, maven_exit: int, comets: list, goldens: Path,
          raw_sha256: str = RAW["sha256"]) -> tuple:
    """(problems, lines): problems empty means green."""
    problems, lines, candidates = [], [], []
    rows_dir = Path(report) / "rows"
    rows = {}
    if rows_dir.is_dir():
        for path in sorted(rows_dir.glob("*.json")):
            row = json.loads(path.read_text(encoding="utf-8"))
            rows[row["id"]] = row
    if not comets:
        problems.append(f"manifests/tools.json offers no Comet on {PLATFORM}: there is nothing to search with")
    digest = fixture_digest(fixture) if Path(fixture).is_dir() else None
    if digest is None:
        problems.append(f"{fixture}: no fixture directory, so no digest to hold the rows to")
    expected_ids = set()
    for comet in comets:
        first_id, repeat_id = row_id(comet), row_id(comet) + ":repeat"
        expected_ids.update((first_id, repeat_id))
        for rid in (first_id, repeat_id):
            row = rows.get(rid)
            if row is None:
                problems.append(f"{rid}: no row -- the run for Comet {comet} never finished (see the Maven log)")
                continue
            observed = row.get("observed", {})
            failed = [f"{c['name']} -- {c.get('detail', '')}" for c in row.get("checks", []) if not c.get("passed")]
            for failure in failed:
                problems.append(f"{rid}: check failed: {failure}")
            if not row.get("checks"):
                problems.append(f"{rid}: ran no check")
            if observed.get("rawSha256") != raw_sha256:
                problems.append(f"{rid}: searched a RAW file with SHA-256 {observed.get('rawSha256')}, not "
                                f"D-019's {raw_sha256}")
            if digest is not None and observed.get("fixtureDigest") != digest:
                problems.append(f"{rid}: fixture digest {observed.get('fixtureDigest')} is not this fixture's "
                                f"{digest}")
            metrics = observed.get("metrics", {})
            queries = metrics.get("pepxml.spectrumQueries")
            if not isinstance(queries, int) or queries <= 0:
                problems.append(f"{rid}: Comet searched no spectrum (pepxml.spectrumQueries = {queries!r})")
            lines.append(f"{rid}: {'passed' if row.get('passed') and not failed else 'FAILED'}; "
                         f"capabilities {observed.get('cometCapabilities')}; companions "
                         f"{observed.get('thermoCompanionsBesideComet')}; run {observed.get('runSeconds')} s")
            for name in sorted(metrics):
                lines.append(f"    {name} = {metrics[name]}")
            if rid == first_id:
                golden = matrix.compare_golden(row, PLATFORM, goldens)
                problems.extend(f"{rid}: {problem}" for problem in golden)
                if golden and any("no reviewed golden" in p for p in golden) and observed.get("goldenKey"):
                    candidates.append(candidate_golden(row))
                elif not golden:
                    lines.append(f"    equal to its reviewed golden ({observed.get('goldenKey')}, {PLATFORM})")
    for rid in sorted(set(rows) - expected_ids):
        problems.append(f"{rid}: a row for a combination the manifest does not offer here")
    for problem in check_goldens.check(goldens):
        problems.append(f"golden review rule (R-TEST-07): {problem}")
    if maven_exit != 0 and not problems:
        problems.append(f"Maven exited {maven_exit} with every row green: see the Maven log")
    for golden in candidates:
        lines.append(f"CANDIDATE GOLDEN for review (R-TEST-07), never written into the tree: "
                     f"{golden['key']}/fixture-{golden['fixtureDigest']}.{PLATFORM}.json")
        lines.extend("    " + line for line in json.dumps(golden, indent=2).splitlines())
    return problems, lines


def command_grade(args) -> int:
    comets = offered_comets()
    problems, lines = grade(Path(args.report), Path(args.fixture), args.maven_exit, comets, matrix.GOLDENS)
    print(f"grade: Comet releases offered on {PLATFORM} by manifests/tools.json: {comets}; "
          f"Percolator {PERCOLATOR}")
    for line in lines:
        print(line)
    for problem in problems:
        print(f"RED  {problem}")
    verdict = "RED" if problems else "GREEN"
    summary = (f"windows-raw-smoke: {verdict} -- {len(comets)} Comet release(s), "
               f"{len(problems)} problem(s)")
    print(summary)
    (Path(args.report) / "grade.txt").write_text(
        "\n".join(lines + [f"RED  {p}" for p in problems] + [summary]) + "\n", encoding="utf-8")
    return EXIT_RED if problems else EXIT_GREEN


def command_fetch(args) -> int:
    try:
        fetch(Path(args.dest))
    except Refused as refused:
        print(f"fetch: REFUSED -- {refused}", file=sys.stderr)
        return EXIT_REFUSED
    return EXIT_GREEN


# ===========================================================================
# Self-test
# ===========================================================================

def self_test() -> int:
    work = Path(tempfile.mkdtemp(prefix="windows-raw-smoke-selftest-"))
    failures = []

    def case(name, ok):
        print(f"  {'ok  ' if ok else 'FAIL'} {name}")
        if not ok:
            failures.append(name)

    # -- fetch, through file:// --------------------------------------------------------------
    served = work / "served"
    served.mkdir()
    blob = bytes(range(256)) * 40
    (served / "stand-in.raw").write_bytes(blob)
    fasta_source = work / "stand-in.fasta"
    fasta_source.write_bytes(b">sp|P1|ONE\nPEPTIDEK\n")
    raw_pin = {"name": "stand-in.raw", "url": (served / "stand-in.raw").as_uri(), "bytes": len(blob),
               "sha256": hashlib.sha256(blob).hexdigest()}
    fasta_pin = {"path": fasta_source, "bytes": fasta_source.stat().st_size, "sha256": sha256_of(fasta_source)}

    def fetch_case(name, dest, raw=raw_pin, fasta=fasta_pin, expect=None):
        try:
            fetch(dest, raw, fasta)
            outcome = None
        except Refused as refused:
            outcome = str(refused)
        case(name, (outcome is None) if expect is None else (outcome is not None and expect in outcome))

    fetch_case("fetch: the pinned bytes, green", work / "fixture-ok")
    fetch_case("fetch: a wrong SHA-256 pin refused", work / "fixture-sha",
               raw=dict(raw_pin, sha256="0" * 64), expect="PIN MISMATCH")
    fetch_case("fetch: a wrong size refused", work / "fixture-size",
               raw=dict(raw_pin, bytes=len(blob) + 1), expect="PIN MISMATCH")
    fetch_case("fetch: a failed download refused, not retried", work / "fixture-gone",
               raw=dict(raw_pin, url=(served / "absent.raw").as_uri()), expect="download failed")
    fetch_case("fetch: an altered committed FASTA refused", work / "fixture-fasta",
               fasta=dict(fasta_pin, sha256="1" * 64), expect="not the pinned one")
    fetch_case("fetch: a non-ASCII directory refused", work / "fixture-é", expect="plain ASCII")
    fetch_case("fetch: a directory holding & refused", work / "fixture-a&b", expect="plain ASCII")
    extra = work / "fixture-extra"
    extra.mkdir()
    (extra / "other.raw").write_bytes(b"x")
    fetch_case("fetch: another file in the directory refused", extra, expect="besides the fixture")
    stale = work / "fixture-stale"
    stale.mkdir()
    (stale / "stand-in.raw").write_bytes(blob[:-1] + b"\x00")
    fetch_case("fetch: a stale copy fetched again and verified, green", stale)

    # -- grade -------------------------------------------------------------------------------
    fixture = work / "fixture-ok"
    digest = fixture_digest(fixture)
    metrics = {"pin.rows": 100, "psms.tsv.passingDefaultCutoff": 40, "pepxml.spectrumQueries": 90}

    def write_rows(report: Path, mutate=None, omit=None):
        rows = report / "rows"
        if rows.exists():
            shutil.rmtree(rows)
        rows.mkdir(parents=True)
        for comet in ("1.0", "2.0"):
            for repeat in (False, True):
                rid = row_id(comet) + (":repeat" if repeat else "")
                if rid == omit:
                    continue
                observed = {"cometVersion": comet, "fixtureDigest": digest,
                            "rawSha256": raw_pin["sha256"], "metrics": dict(metrics)}
                if not repeat:
                    observed["goldenKey"] = f"comet-{comet}_percolator-{PERCOLATOR}"
                row = {"id": rid, "passed": True, "checks": [{"name": "c", "passed": True}],
                       "observed": observed}
                if mutate:
                    mutate(rid, row)
                (rows / (rid.replace(":", "_") + ".json")).write_text(json.dumps(row), encoding="utf-8")

    goldens = work / "goldens"

    def write_golden(comet, expected):
        directory = goldens / f"comet-{comet}_percolator-{PERCOLATOR}"
        directory.mkdir(parents=True, exist_ok=True)
        name = f"fixture-{digest}.{PLATFORM}.json"
        golden = {"key": directory.name, "platform": PLATFORM, "fixtureDigest": digest,
                  "fixture": "the self-test's stand-in fixture, a synthetic file and FASTA",
                  "comparison": "exact", "why": "exact: the self-test's own values, written by the self-test here",
                  "expected": expected, "tolerances": {}}
        (directory / name).write_text(json.dumps(golden), encoding="utf-8")
        review = {"reviews": [{"file": name, "sha256": sha256_of(directory / name), "date": "2026-12-04",
                               "reviewer": "the self-test",
                               "explanation": "Synthetic golden written by windows_raw_smoke.py --self-test to "
                                              "prove that an equal row is green and an unequal row is red."}]}
        (directory / "REVIEW.json").write_text(json.dumps(review), encoding="utf-8")

    report = work / "report"

    def grade_case(name, expect, maven_exit=0, comets=("1.0", "2.0"), mutate=None, omit=None):
        write_rows(report, mutate, omit)
        problems, lines = grade(report, fixture, maven_exit, list(comets), goldens, raw_pin["sha256"])
        text = "\n".join(problems + lines)
        if expect is None:
            case(name, not problems)
            if problems:
                print("        " + "\n        ".join(problems))
        else:
            case(name, bool(problems) and expect in text)

    goldens.mkdir()
    grade_case("grade: no reviewed golden -> RED, the candidate printed", "CANDIDATE GOLDEN")
    write_golden("1.0", metrics)
    write_golden("2.0", metrics)
    grade_case("grade: every row equal to its reviewed golden -> GREEN", None)
    grade_case("grade: a count differing from the golden -> RED naming it",
               "'psms.tsv.passingDefaultCutoff' expected 40, observed 39",
               mutate=lambda rid, row: row["observed"]["metrics"].update({"psms.tsv.passingDefaultCutoff": 39}))
    grade_case("grade: zero spectra searched -> RED", "Comet searched no spectrum",
               mutate=lambda rid, row: row["observed"]["metrics"].update({"pepxml.spectrumQueries": 0}))
    grade_case("grade: a row missing -> RED", "no row", omit=row_id("2.0") + ":repeat")
    grade_case("grade: a failed check (the RAW file not read) -> RED naming it",
               "check failed: c -- the attempt: FAILED",
               mutate=lambda rid, row: row["checks"][0].update({"passed": False,
                                                                "detail": "the attempt: FAILED"}))
    grade_case("grade: another RAW file searched -> RED", "not D-019's",
               mutate=lambda rid, row: row["observed"].update({"rawSha256": "f" * 64}))
    grade_case("grade: another fixture's digest -> RED", "is not this fixture's",
               mutate=lambda rid, row: row["observed"].update({"fixtureDigest": "e" * 64}))
    grade_case("grade: a Comet the manifest offers with no run -> RED", "no row", comets=("1.0", "2.0", "3.0"))
    grade_case("grade: a row the manifest does not offer -> RED", "does not offer here", comets=("1.0",))
    grade_case("grade: no Comet offered -> RED", "offers no Comet", comets=())
    grade_case("grade: Maven red with green rows -> RED", "Maven exited 1", maven_exit=1)
    (goldens / f"comet-1.0_percolator-{PERCOLATOR}" / "REVIEW.json").write_text(
        json.dumps({"reviews": []}), encoding="utf-8")
    grade_case("grade: a golden with no review record -> RED", "golden review rule (R-TEST-07)")
    write_golden("1.0", metrics)
    grade_case("grade: control -- the same rows again, GREEN", None)

    shutil.rmtree(work, ignore_errors=True)
    if failures:
        print(f"windows-raw-smoke --self-test: FAILED -- {len(failures)} case(s): {failures}")
        return EXIT_SELF_TEST
    print("windows-raw-smoke --self-test: OK -- every red red, every green green")
    return EXIT_GREEN


def main(argv) -> int:
    parser = argparse.ArgumentParser(prog="windows_raw_smoke.py", description=__doc__.split("\n")[0])
    parser.add_argument("--self-test", action="store_true")
    sub = parser.add_subparsers(dest="command")
    fetch_parser = sub.add_parser("fetch")
    fetch_parser.add_argument("--dest", required=True)
    grade_parser = sub.add_parser("grade")
    grade_parser.add_argument("--report", required=True)
    grade_parser.add_argument("--fixture", required=True)
    grade_parser.add_argument("--maven-exit", type=int, required=True)
    args = parser.parse_args(argv)
    if args.self_test:
        return self_test()
    if args.command == "fetch":
        return command_fetch(args)
    if args.command == "grade":
        return command_grade(args)
    parser.print_usage(sys.stderr)
    return EXIT_MISUSE


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
