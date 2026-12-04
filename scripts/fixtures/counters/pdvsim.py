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
"""Model, independently, the first failure line of verify-pdv-gates.sh controls 6a-7c.

Written by Phase 16 unit 5c (2026-11-27), which used it to take the
diagnostics those controls expect again from the outputs made against the
committed fixture FASTA, after it first gave every old string from the old
files; committed by unit 5e for ``docs/developer/test_fixtures.rst`` (*Gate
harnesses*). mzTab rows: the target table then the decoy table, in
Percolator's order; ms_run 1 is ``_3`` and 2 is ``_4``; MGF entries per run in
mzTab order, ``CHARGE`` the row's charge; references 0-based.

Usage::

    python3 -I scripts/fixtures/counters/pdvsim.py scratch/scientific-path scratch/fixture-ci

The second directory is the test fixture directory (its two spectrum files);
reads only the two directories; writes nothing.
"""
import re, sys
sp, fx = sys.argv[1], sys.argv[2]
B = "20100614_Velos1_TaGe_SA_K562_"
rows = []
for t, f in ((0, "psms.target.txt"), (1, "psms.decoy.txt")):
    for line in open(f"{sp}/percolator-3.07.1/{f}"):
        if line.startswith("PSMId"): continue
        c = line.rstrip("\n").split("\t")
        m = re.match(B + r"([34])_(\d+)_(\d+)_(\d+)$", c[0])
        rows.append(dict(id=c[0], decoy=t, f=m.group(1), scan=int(m.group(2)), z=m.group(3), score=c[1], q=c[2], pep=c[3]))
pos = {}
for f in "34":
    for m in re.finditer(r'<spectrum index="(\d+)" id="controllerType=0 controllerNumber=1 scan=(\d+)"', open(f"{fx}/{B}{f}.mzML").read()):
        pos[(f, int(m.group(2)))] = int(m.group(1)) + 1  # 1-based file position
run = {"3": 1, "4": 2}
entries = {"3": [], "4": []}
for r in rows:
    r["index"] = len(entries[r["f"]]); entries[r["f"]].append(r)
name = lambda r: ("decoy" if r["decoy"] else "target") + " PSM " + r["id"]
print("rows", len(rows), "per run", {k: len(v) for k, v in entries.items()})
r0 = rows[0]
print("6a:", f'{name(r0)}: search_engine_score[1] is "{r0["q"]}", the source\'s score is "{r0["score"]}"')
print("6b:", f'{name(r0)}: search_engine_score[3] is "{r0["q"]}", the source\'s posterior_error_prob is "{r0["pep"]}"')
def first(refof, label):
    seen, lines = {}, []
    for r in rows:
        ref = refof(r)
        if ref in seen:
            lines.append(f"{name(r)}: spectra_ref {ref} is also {seen[ref]}'s")
        else:
            seen[ref] = name(r)
        k = int(ref.split("=")[1]); f = r["f"]; ents = entries[f]
        if k >= len(ents):
            lines.append(f"{name(r)}: spectra_ref {ref} is beyond ms_run-{run[f]}.mgf's {len(ents)} entries"); continue
        e = ents[k]
        if e["z"] != r["z"]:
            lines.append(f"{name(r)}: {ref} (entry {k}) states CHARGE={e['z']}+, the PSM's assumed_charge is {r['z']}")
        if (e["f"], e["scan"]) != (f, r["scan"]):
            lines.append(f"{name(r)}: {ref} (entry {k}) TITLE differs")
    print(label, "failure lines", len(lines))
    for l in lines[:20]:
        if "TITLE" not in l: print("  ", l)
first(lambda r: f"ms_run[{run[r['f']]}]:index={r['scan']}", "7a")
first(lambda r: f"ms_run[{run[r['f']]}]:index={pos[(r['f'], r['scan'])]}", "7b")
fe = {}
first(lambda r: f"ms_run[{run[r['f']]}]:index={fe.setdefault((r['f'], r['scan']), r['index'])}", "7c")
