#!/usr/bin/env python3
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
"""What each offered Windows native tool binary declares about its code page.

PHASE-16 unit 10a, for ``scripts/ci/release-platform-checks.sh`` check 5a.
CometGUI writes ``comet.params`` as UTF-8, and its ``database_name`` is the
FASTA's absolute path.  A Windows program reads a narrow (byte) file name in
the ANSI code page -- unless its application manifest (the ``RT_MANIFEST``
resource) declares ``<activeCodePage>UTF-8</activeCodePage>``, in which case
the narrow API is UTF-8 for that process.  This file reads that resource, and
the file-opening and command-line functions the binary imports, from every
Windows Comet and Percolator artefact ``manifests/tools.json`` offers.

Usage::

    windows_tool_probe.py --manifest manifests/tools.json --cache DIR

Each artefact is downloaded from the URL the manifest pins and refused unless
its SHA-256 is the pinned one (a ZIP's member also by ``memberSha256``); a file
already in DIR with the pinned digest is used as it is.  Nothing unpinned is
read.  A ZIP's member, once it matches its pin, is also kept in DIR as
``<memberSha256 prefix>__<member>``, so that check 7 (PHASE-16 unit 10e) can
run the Percolator it names.  Printed per binary, one ``PROBE|`` line per
fact::

    PROBE|<tool> <version>|sha256|<the binary's SHA-256>
    PROBE|<tool> <version>|file|<where the bare executable is kept in DIR>
    PROBE|<tool> <version>|rt_manifest|absent  (or: present, <n> bytes)
    PROBE|<tool> <version>|activeCodePage|<value, or none>
    PROBE|<tool> <version>|imports|<the imported functions of interest>

and the manifest's text itself, indented.  MEASURED, not graded: the exit
status is 0 when every artefact was fetched at its pin and read as a PE
image, 1 when one could not be (named), 2 on misuse.
"""

from __future__ import annotations

import argparse
import hashlib
import io
import json
import re
import struct
import sys
import urllib.request
import zipfile
from pathlib import Path

TOOLS = ("comet", "percolator")
RT_MANIFEST = 24
INTERESTING = re.compile(
    r"fopen|Fiopen|fsopen|CreateFile[AW]|CommandLine[AW]|getmainargs|wgetmainargs|"
    r"configure_(narrow|wide)_argv|__p___w?argv|setlocale|_setmbcp|GetACP|GetOEMCP|"
    r"MultiByteToWideChar|SetFileApisTo|_wopen|_open$|_sopen", re.I)


class PeError(Exception):
    """The bytes are not a PE image this file can read."""


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def fetch(url: str, pinned: str, cache: Path) -> bytes:
    target = cache / f"{pinned[:16]}__{url.rsplit('/', 1)[1]}"
    if target.is_file() and sha256(target.read_bytes()) == pinned:
        return target.read_bytes()
    with urllib.request.urlopen(url, timeout=300) as response:
        data = response.read()
    got = sha256(data)
    if got != pinned:
        raise PeError(f"{url} has SHA-256 {got}; manifests/tools.json pins {pinned}")
    target.write_bytes(data)
    return data


class Pe:
    def __init__(self, data: bytes) -> None:
        if data[:2] != b"MZ":
            raise PeError("no MZ header")
        (lfanew,) = struct.unpack_from("<I", data, 0x3C)
        if data[lfanew:lfanew + 4] != b"PE\0\0":
            raise PeError("no PE signature")
        coff = lfanew + 4
        _, sections, _, _, _, optional_size, _ = struct.unpack_from("<HHIIIHH", data, coff)
        optional = coff + 20
        (magic,) = struct.unpack_from("<H", data, optional)
        if magic == 0x20B:
            self.wide, directories = True, optional + 112
        elif magic == 0x10B:
            self.wide, directories = False, optional + 96
        else:
            raise PeError(f"unknown optional header magic {magic:#x}")
        self.data = data
        self.directory = [struct.unpack_from("<II", data, directories + 8 * i) for i in range(16)]
        table = optional + optional_size
        self.sections = []
        for i in range(sections):
            entry = table + 40 * i
            virtual_size, virtual_address, raw_size, raw_pointer = struct.unpack_from("<IIII", data, entry + 8)
            self.sections.append((virtual_address, max(virtual_size, raw_size), raw_pointer))

    def offset(self, rva: int) -> int:
        for address, size, raw in self.sections:
            if address <= rva < address + size:
                return raw + (rva - address)
        raise PeError(f"RVA {rva:#x} is in no section")

    def cstring(self, rva: int) -> str:
        at = self.offset(rva)
        end = self.data.index(b"\0", at)
        return self.data[at:end].decode("latin-1")

    def manifests(self) -> list[bytes]:
        rva, size = self.directory[2]
        if not rva or not size:
            return []
        base = self.offset(rva)

        def entries(directory: int) -> list[tuple[int, int]]:
            named, ids = struct.unpack_from("<HH", self.data, directory + 12)
            out = []
            for i in range(named + ids):
                name, target = struct.unpack_from("<II", self.data, directory + 16 + 8 * i)
                out.append((name, target))
            return out

        found = []
        for type_id, type_target in entries(base):
            if type_id != RT_MANIFEST or not type_target & 0x80000000:
                continue
            for _, name_target in entries(base + (type_target & 0x7FFFFFFF)):
                languages = entries(base + (name_target & 0x7FFFFFFF)) if name_target & 0x80000000 else []
                for _, leaf in languages:
                    data_rva, data_size = struct.unpack_from("<II", self.data, base + (leaf & 0x7FFFFFFF))
                    at = self.offset(data_rva)
                    found.append(self.data[at:at + data_size])
        return found

    def imports(self) -> list[str]:
        rva, size = self.directory[1]
        if not rva or not size:
            return []
        names = []
        at = self.offset(rva)
        width, flag = (8, 1 << 63) if self.wide else (4, 1 << 31)
        while True:
            lookup, _, _, name_rva, first = struct.unpack_from("<IIIII", self.data, at)
            if not lookup and not name_rva and not first:
                break
            dll = self.cstring(name_rva)
            thunk = self.offset(lookup or first)
            while True:
                (value,) = struct.unpack_from("<Q" if self.wide else "<I", self.data, thunk)
                if not value:
                    break
                if not value & flag:
                    names.append(f"{dll}!{self.cstring((value & 0x7FFFFFFF) + 2)}")
                thunk += width
            at += 20
        return names


def probe(manifest: Path, cache: Path) -> int:
    artefacts = json.loads(manifest.read_text(encoding="utf-8"))["artefacts"]
    chosen = [a for a in artefacts if a.get("os") == "windows" and a.get("tool") in TOOLS]
    if not chosen:
        print(f"PROBLEM {manifest} offers no Windows Comet or Percolator artefact")
        return 1
    cache.mkdir(parents=True, exist_ok=True)
    problems = 0
    for artefact in chosen:
        label = f"{artefact['tool']} {artefact['version']}"
        print(f"\n-- {label}: {artefact['url']}")
        try:
            data = fetch(artefact["url"], artefact["sha256"], cache)
            if artefact.get("kind") == "ZIP":
                with zipfile.ZipFile(io.BytesIO(data)) as archive:
                    members = [n for n in archive.namelist() if n.rsplit("/", 1)[-1] == artefact["member"]]
                    if len(members) != 1:
                        raise PeError(f"the ZIP holds {len(members)} members named {artefact['member']}")
                    data = archive.read(members[0])
                if sha256(data) != artefact["memberSha256"]:
                    raise PeError(f"member {artefact['member']} has SHA-256 {sha256(data)}; "
                                  f"the manifest pins {artefact['memberSha256']}")
            image = Pe(data)
            manifests = image.manifests()
            imports = image.imports()
        except (PeError, OSError, ValueError, struct.error, zipfile.BadZipFile) as failure:
            print(f"PROBE|{label}|error|{failure}")
            problems += 1
            continue
        print(f"PROBE|{label}|sha256|{sha256(data)} ({len(data)} bytes, PE32{'+' if image.wide else ''})")
        if artefact.get("kind") != "ZIP":
            print(f"PROBE|{label}|file|{cache / (artefact['sha256'][:16] + '__' + artefact['url'].rsplit('/', 1)[1])}")
        else:
            kept = cache / f"{artefact['memberSha256'][:16]}__{artefact['member']}"
            if not (kept.is_file() and sha256(kept.read_bytes()) == artefact["memberSha256"]):
                kept.write_bytes(data)
            print(f"PROBE|{label}|file|{kept}")
        if not manifests:
            print(f"PROBE|{label}|rt_manifest|absent (no RT_MANIFEST resource)")
        for text in manifests:
            print(f"PROBE|{label}|rt_manifest|present, {len(text)} bytes:")
            for line in text.decode("utf-8", "replace").lstrip("﻿").splitlines():
                if line.strip():
                    print(f"    | {line.rstrip()}")
        pages = [m.group(1).strip() for t in manifests
                 for m in re.finditer(rb"<(?:\w+:)?activeCodePage[^>]*>([^<]*)<", t)]
        print(f"PROBE|{label}|activeCodePage|{', '.join(p.decode('utf-8', 'replace') for p in pages) or 'none'}")
        shown = sorted({name for name in imports if INTERESTING.search(name.split('!', 1)[1])})
        print(f"PROBE|{label}|imports|{len(imports)} imported by name; of interest: {', '.join(shown) or 'none'}")
    return 1 if problems else 0


def main(argv: list[str]) -> int:
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    parser.add_argument("--manifest", required=True, type=Path)
    parser.add_argument("--cache", required=True, type=Path)
    args = parser.parse_args(argv)
    return probe(args.manifest, args.cache)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
