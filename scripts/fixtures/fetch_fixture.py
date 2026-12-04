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
"""Make the test fixture directory: the two K562 spectra and the committed FASTA.

Phase 16 unit 5d (``phases/PHASE-16-release.rst``, *The CI fixture*, steps 7
and 8; ``DECISIONS.rst``, ``D-006`` and ``D-018``). One fixture, for local
testing and CI alike: the version matrix and its goldens, the determinism
suite, the performance suite's fixture part, the end-to-end tiers and the
acceptance check all read the directory this script makes.

What the directory holds, and nothing else of those kinds:

* ``20100614_Velos1_TaGe_SA_K562_3.mzML`` and ``..._4.mzML`` **as served** by
  the pinned ``crux-toolkit`` commit, fetched by
  ``scripts/feasibility/fetch_ephemeral_input.py --spectra-only``, whose pins
  (commit, SHA-256, size, MS2 count) are the only copy of them. They are never
  committed (``D-006``, amendment to part 1).
* ``uniprot-human-2026_02-k562-subset.fasta``: a copy of the committed FASTA
  under ``fixtures/human-k562-subset/``, held to the digest its accession list
  pins and checked as ``fixture-fasta.sh describe`` checks it.

**The CRLF defence.** Both files arrive with carriage returns added in transit
(``D-006``). The directory keeps the bytes as served: the fixture's digest -- the
one the reviewed goldens are keyed by -- is over them, and every reader (the
matrix's ``VersionMatrixPairs``, ``fixture_acceptance.py``, the tests'
``RealSearch``) searches its own copy with the carriage returns removed and
holds that copy to its own pin. This script checks both: each file as served
against the fetcher's pin, and the same bytes with the carriage returns removed
against the LF pin the acceptance check holds, so a runner on which the
repair would not give the searched bytes is refused here, before anything is
searched.

It never fetches the proteome. Downloads are serial; nothing here runs in
parallel, so it needs no fallback at four cores or fewer.

Usage::

    fetch-fixture.sh [--dest DIR]             # fetch what is missing, copy the FASTA, verify
    fetch-fixture.sh verify [--dest DIR]      # verify only; no network
    fetch-fixture.sh self-test [--dest DIR]   # each refusal red, a clean fetch green; offline

``DIR`` defaults to ``scratch/fixture-ci`` (gitignored) and may not be under
``fixtures/``. The self-test serves copies of the spectra in ``DIR`` (which must
already verify) through ``file://``, so it needs no network.

Exit status: 0 the directory is the fixture; 1 refused -- a checksum mismatch, a
missing file, an altered FASTA, an extra spectrum or FASTA, a download that
failed -- each naming the file; 2 misuse; 7 a self-test control did not behave as
required.
"""

from __future__ import annotations

import argparse
import contextlib
import hashlib
import importlib.util
import io
import shutil
import sys
import tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent
DEFAULT_DEST = ROOT / "scratch" / "fixture-ci"
FETCHER = ROOT / "scripts" / "feasibility" / "fetch_ephemeral_input.py"
SELF_TEST_WORK = ROOT / "_build" / "fetch-fixture-self-test"

EXIT_OK, EXIT_REFUSED, EXIT_MISUSE, EXIT_SELF_TEST = 0, 1, 2, 7


def _load(name: str, path: Path):
    spec = importlib.util.spec_from_file_location(name, path)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


FETCH = _load("fetch_ephemeral_input", FETCHER)
FASTA_TOOL = _load("fixture_fasta", HERE / "fixture_fasta.py")
ACCEPTANCE = _load("fixture_acceptance", HERE / "fixture_acceptance.py")

SPECTRA = [artefact for artefact in FETCH.ARTEFACTS if artefact.kind == "mzml"]
FASTA_NAME = FASTA_TOOL.FIXTURE_FASTA.name


class Refused(Exception):
    """The directory is not the fixture; the message names the file."""


def sha256_of(path: Path, strip_cr: bool = False) -> str:
    digest = hashlib.sha256()
    with open(path, "rb") as stream:
        for chunk in iter(lambda: stream.read(1 << 20), b""):
            digest.update(chunk.replace(b"\r", b"") if strip_cr else chunk)
    return digest.hexdigest()


def fixture_digest(directory: Path) -> str:
    """The digest the goldens are keyed by, computed as ``matrix.py`` and the JUnit class do."""
    files = sorted((path for path in directory.iterdir()
                    if path.is_file() and path.name.endswith((".mzML", ".fasta"))),
                   key=lambda path: path.name.encode("utf-8"))
    lines = "".join(f"{sha256_of(path)}  {path.name}\n" for path in files)
    return hashlib.sha256(lines.encode("utf-8")).hexdigest()


def check_destination(dest: Path) -> None:
    fixtures = (ROOT / "fixtures").resolve()
    resolved = dest.resolve()
    if resolved == fixtures or fixtures in resolved.parents:
        raise Refused(f"{dest}: the fixture directory may not be under {fixtures} -- the spectra are "
                      "never committed (D-006); choose a gitignored directory such as scratch/fixture-ci")


def verify(dest: Path) -> list:
    """Every problem with ``dest`` as the fixture, each naming its file; empty when it is one."""
    problems = []
    if not dest.is_dir():
        return [f"{dest}: no such directory"]
    expected = {artefact.name for artefact in SPECTRA} | {FASTA_NAME}
    for path in sorted(dest.iterdir()):
        if path.name.endswith((".mzML", ".fasta")) and path.name not in expected:
            problems.append(f"{path}: not a fixture file, and the matrix reads every *.mzML and *.fasta "
                            "here -- remove it")
    for artefact in SPECTRA:
        path = dest / artefact.name
        if not path.is_file():
            problems.append(f"{path}: missing")
            continue
        served = sha256_of(path)
        if served != artefact.sha256:
            problems.append(f"{path}: SHA-256 {served}, and the pinned commit serves {artefact.sha256}")
            continue
        pinned = ACCEPTANCE.SPECTRA.get(artefact.name)
        if pinned is None or pinned[0] != artefact.sha256:
            problems.append(f"{path}: the acceptance check pins {pinned and pinned[0]} as served, "
                            f"and the fetcher {artefact.sha256}")
            continue
        repaired = sha256_of(path, strip_cr=True)
        if repaired != pinned[1]:
            problems.append(f"{path}: with its carriage returns removed SHA-256 {repaired}, and the LF "
                            f"copy every reader searches is pinned as {pinned[1]}")
    fasta = dest / FASTA_NAME
    if not fasta.is_file():
        problems.append(f"{fasta}: missing")
    else:
        kept, meta = FASTA_TOOL.read_list(FASTA_TOOL.FIXTURE_ACCESSIONS)
        actual = sha256_of(fasta)
        if actual != meta["subset-sha256"]:
            problems.append(f"{fasta}: SHA-256 {actual}, and the committed accession list pins "
                            f"{meta['subset-sha256']} -- not the committed fixture FASTA")
        else:
            _, described = FASTA_TOOL.describe(fasta, FASTA_TOOL.FIXTURE_ACCESSIONS)
            problems.extend(f"{fasta}: {problem}" for problem in described)
    return problems


def report(dest: Path, problems: list) -> int:
    if problems:
        for problem in problems:
            print(f"fetch-fixture: REFUSED -- {problem}", file=sys.stderr)
        return EXIT_REFUSED
    print(f"fetch-fixture: OK -- {dest} is the fixture: "
          + ", ".join(artefact.name for artefact in SPECTRA)
          + f" as served (and as pinned with their carriage returns removed), and {FASTA_NAME}, "
          "the committed FASTA")
    print(f"fetch-fixture: fixture digest {fixture_digest(dest)}")
    return EXIT_OK


def fetch(dest: Path, spectra_base: str | None = None) -> int:
    check_destination(dest)
    dest.mkdir(parents=True, exist_ok=True)
    fasta = dest / FASTA_NAME
    if fasta.exists() and sha256_of(fasta) != sha256_of(FASTA_TOOL.FIXTURE_FASTA):
        raise Refused(f"{fasta}: present and not the committed FASTA's bytes; it is not replaced "
                      "silently -- remove it and run again")
    argv = ["--spectra-only", "--dest", str(dest)]
    if spectra_base is not None:
        argv += ["--spectra-base", spectra_base]
    status = FETCH.main(argv)
    if status != 0:
        problems = [f"{dest / artefact.name}: not fetched and verified -- "
                    "fetch_ephemeral_input.py exited " f"{status}; its lines above name the cause"
                    for artefact in SPECTRA if not (dest / artefact.name).is_file()
                    or sha256_of(dest / artefact.name) != artefact.sha256]
        return report(dest, problems or [f"{dest}: fetch_ephemeral_input.py exited {status}"])
    if not fasta.exists():
        shutil.copyfile(FASTA_TOOL.FIXTURE_FASTA, fasta)
        print(f"fetch-fixture: copied {FASTA_TOOL.FIXTURE_FASTA} to {fasta}")
    return report(dest, verify(dest))


# ===========================================================================
# Self-test
# ===========================================================================


def _run(function, *args) -> tuple:
    out, err = io.StringIO(), io.StringIO()
    with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
        try:
            status = function(*args)
        except Refused as refused:
            print(f"fetch-fixture: REFUSED -- {refused}", file=sys.stderr)
            status = EXIT_REFUSED
    return status, out.getvalue() + err.getvalue()


def _flip_one_byte(path: Path) -> None:
    data = bytearray(path.read_bytes())
    middle = len(data) // 2
    data[middle] = ord("Z") if data[middle] != ord("Z") else ord("Y")
    path.write_bytes(bytes(data))


def self_test(source: Path) -> int:
    source_problems = verify(source)
    if source_problems:
        print(f"fetch-fixture self-test: the source {source} does not verify, so nothing can be shown:",
              file=sys.stderr)
        for problem in source_problems:
            print(f"  {problem}", file=sys.stderr)
        return EXIT_REFUSED
    shutil.rmtree(SELF_TEST_WORK, ignore_errors=True)
    SELF_TEST_WORK.mkdir(parents=True)
    work = Path(tempfile.mkdtemp(dir=SELF_TEST_WORK))
    k3, k4 = (artefact.name for artefact in SPECTRA)
    failures = []

    def mirror(name: str, alter=None, leave_out=None) -> str:
        directory = work / f"mirror-{name}"
        directory.mkdir()
        for artefact in SPECTRA:
            if artefact.name != leave_out:
                shutil.copyfile(source / artefact.name, directory / artefact.name)
        if alter is not None:
            _flip_one_byte(directory / alter)
        return directory.as_uri() + "/"

    def case(name: str, expect_ok: bool, status: int, output: str, *needles: str) -> None:
        missing = [needle for needle in needles if needle not in output]
        good = (status == EXIT_OK) == expect_ok and (expect_ok or status == EXIT_REFUSED) and not missing
        word = "ok  " if good else "FAIL"
        print(f"  {word} {name}: exit {status}" + (f"; missing from its words: {missing}" if missing else ""))
        if not good:
            failures.append(name)
            print("       " + "\n       ".join(output.strip().splitlines()[-6:]))

    # 1. A clean fetch through the real download path, from an unaltered mirror.
    clean = work / "clean"
    status, output = _run(fetch, clean, mirror("clean"))
    case("a clean fetch is the fixture", True, status, output, "fetch-fixture: OK", "fixture digest")
    clean_digest = fixture_digest(clean) if status == EXIT_OK else None
    if clean_digest is not None and clean_digest != fixture_digest(source):
        failures.append("digest")
        print(f"  FAIL the clean fetch's digest {clean_digest} is not the source's {fixture_digest(source)}")

    # 2. A download whose bytes are not the pin: refused, named, and deleted.
    altered = work / "altered-download"
    status, output = _run(fetch, altered, mirror("altered", alter=k4))
    case("a spectrum served with one byte changed is refused", False, status, output,
         f"{k4}: sha256 mismatch", str(altered / k4))
    if (altered / k4).exists():
        failures.append("altered download left behind")
        print(f"  FAIL {altered / k4} was left behind after its checksum failed")

    # 3. A download that does not arrive: refused, named.
    absent = work / "absent-download"
    status, output = _run(fetch, absent, mirror("absent", leave_out=k3))
    case("a spectrum the source does not serve is refused", False, status, output,
         f"{k3}: download failed", str(absent / k3))

    def copy_of_clean(name: str) -> Path:
        directory = work / name
        shutil.copytree(clean, directory)
        return directory

    # 4-6. A directory that is not the fixture, verified without the network.
    if clean_digest is not None:
        missing = copy_of_clean("missing-spectrum")
        (missing / k3).unlink()
        status, output = _run(lambda: report(missing, verify(missing)))
        case("a missing spectrum is refused", False, status, output, f"{missing / k3}: missing")

        corrupt = copy_of_clean("corrupt-spectrum")
        _flip_one_byte(corrupt / k4)
        status, output = _run(lambda: report(corrupt, verify(corrupt)))
        case("a spectrum changed in place is refused", False, status, output,
             f"{corrupt / k4}: SHA-256", "the pinned commit serves")

        nofasta = copy_of_clean("missing-fasta")
        (nofasta / FASTA_NAME).unlink()
        status, output = _run(lambda: report(nofasta, verify(nofasta)))
        case("a missing FASTA is refused", False, status, output, f"{nofasta / FASTA_NAME}: missing")

        edited = copy_of_clean("altered-fasta")
        text = (edited / FASTA_NAME).read_bytes()
        cut = text.index(b"\n", text.index(b">")) + 1
        (edited / FASTA_NAME).write_bytes(text[:cut] + (b"W" if text[cut:cut + 1] != b"W" else b"A")
                                          + text[cut + 1:])
        status, output = _run(lambda: report(edited, verify(edited)))
        case("a FASTA with one residue changed is refused", False, status, output,
             f"{edited / FASTA_NAME}: SHA-256", "not the committed fixture FASTA")
        status, output = _run(fetch, edited, mirror("for-altered-fasta"))
        case("a fetch into a directory with an altered FASTA refuses to replace it", False, status, output,
             f"{edited / FASTA_NAME}: present and not the committed FASTA's bytes")

        extra = copy_of_clean("extra-fasta")
        shutil.copyfile(clean / FASTA_NAME, extra / "second.fasta")
        status, output = _run(lambda: report(extra, verify(extra)))
        case("a second FASTA beside the fixture is refused", False, status, output,
             f"{extra / 'second.fasta'}: not a fixture file")

        lf = copy_of_clean("lf-repaired-in-place")
        (lf / k3).write_bytes((lf / k3).read_bytes().replace(b"\r", b""))
        status, output = _run(lambda: report(lf, verify(lf)))
        case("a spectrum already LF-repaired is refused (the digest is over the bytes as served)",
             False, status, output, f"{lf / k3}: SHA-256")

    # 7. Never under fixtures/.
    status, output = _run(fetch, ROOT / "fixtures" / "fetch-fixture-self-test")
    case("a destination under fixtures/ is refused", False, status, output, "may not be under")

    shutil.rmtree(SELF_TEST_WORK, ignore_errors=True)
    if failures:
        print(f"fetch-fixture self-test: FAILED -- {len(failures)} control(s) did not behave: {failures}")
        return EXIT_SELF_TEST
    print("fetch-fixture self-test OK -- every refusal red and named, the clean fetch green "
          f"(digest {clean_digest})")
    return EXIT_OK


def main(argv) -> int:
    parser = argparse.ArgumentParser(prog="fetch-fixture.sh", description=__doc__.split("\n\n", 1)[0])
    parser.add_argument("command", nargs="?", default="fetch", choices=("fetch", "verify", "self-test"))
    parser.add_argument("--dest", default=str(DEFAULT_DEST),
                        help=f"the fixture directory (default {DEFAULT_DEST.relative_to(ROOT)})")
    args = parser.parse_args(argv)
    dest = Path(args.dest)
    try:
        if args.command == "verify":
            check_destination(dest)
            return report(dest, verify(dest))
        if args.command == "self-test":
            return self_test(dest)
        return fetch(dest)
    except Refused as refused:
        print(f"fetch-fixture: REFUSED -- {refused}", file=sys.stderr)
        return EXIT_REFUSED


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
