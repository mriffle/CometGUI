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
"""Count Phase 00's search outputs independently: plain text, no product code.

Written by Phase 16 unit 5c (2026-11-27) to check every count the tests pin
against the outputs ``run_scientific_path.sh`` made again against the
committed fixture FASTA, and committed by unit 5e so that
``docs/developer/test_fixtures.rst`` (*Phase 00's search outputs*, "The
counts, old and new") can point at it. It first gave every old value from the
old files. It reads ``awk`` over Percolator's tables at the cut-offs 0, 0.005,
0.01, 0.05 and 1 (total, passing, failing, unknown), each table's shape, the
weights file, the PIN rows by label, the pepXML elements, the Percolator XML
PSMs and decoys and the Limelight XML's elements and size.

Usage::

    python3 -I scripts/fixtures/counters/counts.py scratch/scientific-path

Reads only the directory named; writes nothing; needs ``awk``.
"""
import sys, os, re, subprocess, collections
root = sys.argv[1]
AWK = r'''NR>1 { t++; q=$3;
    if (q !~ /^[+-]?([0-9]+(\.[0-9]*)?|\.[0-9]+)([eE][+-]?[0-9]+)?$/ || q+0 < 0 || q+0 > 1) u++;
    else if (q+0 <= c+0) p++; else f++ }
    END { printf "%d %d %d %d\n", t, p, f, u }'''
CUT = ["0", "0.005", "0.01", "0.05", "1"]
def awk(f, c):
    return subprocess.run(["awk", "-F\t", "-v", "c=" + c, AWK, f], capture_output=True, text=True, env={"LC_ALL": "C"}).stdout.strip()
print("== awk counts (total passing failing unknown) at", CUT)
for d in ["percolator-3.07.1", "percolator-3.09", "percolator-noxml"]:
    for t in ["psms.target.txt", "psms.decoy.txt", "peptides.target.txt", "peptides.decoy.txt"]:
        f = os.path.join(root, d, t)
        print(d, t, " | ".join(awk(f, c) for c in CUT))
for t in ["withZ.psms.txt", "withZ.peptides.txt"]:
    f = os.path.join(root, "decoy-chain", t); print("decoy-chain", t, " | ".join(awk(f, c) for c in CUT))
print("== shape")
for d in ["percolator-3.07.1", "percolator-3.09"]:
    for t in ["psms.target.txt", "psms.decoy.txt", "peptides.target.txt", "peptides.decoy.txt"]:
        rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(root, d, t))]
        hdr = rows[0]; body = rows[1:]
        nf = collections.Counter(len(r) for r in body)
        qs = [r[2] for r in body]; qf = [float(x) for x in qs]
        expo = sum(1 for x in qs if re.search("[eE]", x)); eq = sum(1 for x in qf if x in (0, 0.005, 0.01, 0.05, 1))
        perc = sum(1 for r in body if re.search("[eE]", r[3]))
        print(d, t, "hdr", " ".join(hdr), "| fields", dict(sorted(nf.items())), "| 6:", nf[6], "7..16:", sum(v for k, v in nf.items() if 7 <= k <= 16), "other:", sum(v for k, v in nf.items() if k < 6 or k > 16),
              "| minq", min(qs, key=float), "maxq", max(qs, key=float), "| q exp", expo, "q==cut", eq, "| PEP exp rows", perc, "| q<0.01 strict", sum(1 for x in qf if x < 0.01))
    for t in ["psms.target.txt", "psms.decoy.txt"]:
        rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(root, d, t))][1:]
        per = collections.Counter(re.sub(r"_\d+_\d+_\d+$", "", r[0]) for r in rows)
        print(d, t, "per file", dict(sorted(per.items())))
print("== weights")
for d in ["percolator-3.07.1", "percolator-3.09"]:
    w = open(os.path.join(root, d, "weights.txt")).read().splitlines(); print(d, "lines", len(w))
print("== PIN")
for b in ["20100614_Velos1_TaGe_SA_K562_3", "20100614_Velos1_TaGe_SA_K562_4"]:
    rows = [l.split("\t") for l in open(os.path.join(root, "comet", b + ".pin"))][1:]
    c = collections.Counter(r[1] for r in rows); print(b, "rows", len(rows), "target", c["1"], "decoy", c["-1"])
print("== pepXML")
for sub in ["comet", "decoy-chain/comet"]:
    for b in ["20100614_Velos1_TaGe_SA_K562_3", "20100614_Velos1_TaGe_SA_K562_4"]:
        t = open(os.path.join(root, sub, b + ".pep.xml"), encoding="latin-1").read()
        print(sub, b, "spectrum_query", t.count("<spectrum_query "), "search_hit", t.count("<search_hit "), "mod_aminoacid_mass", t.count("<mod_aminoacid_mass "),
              "alternative_protein", t.count("<alternative_protein "), "modification_info", t.count("<modification_info"), "DECOY_ hits", len(re.findall(r'<search_hit [^>]*protein="DECOY_', t)))
print("== pout")
for f in ["percolator-3.07.1/percolator.pout.xml", "decoy-chain/withZ.pout.xml", "decoy-chain/concat.pout.xml", "decoy-chain/concat-noZ.pout.xml"]:
    t = open(os.path.join(root, f)).read()
    print(f, "psm", len(re.findall(r"<psm ", t)), "decoy psm", len(re.findall(r'<psm [^>]*p:decoy="true"', t)), "peptide", len(re.findall(r"<peptide ", t)), "decoy peptide", len(re.findall(r'<peptide [^>]*p:decoy="true"', t)))
print("== limelight")
for f in ["limelight/limelight.xml", "decoy-chain/ll-concat-decoys.xml"]:
    t = open(os.path.join(root, f)).read()
    print(f, "bytes", os.path.getsize(os.path.join(root, f)), "psm", len(re.findall(r"<psm ", t)), "decoy psm", len(re.findall(r'<psm [^>]*is_decoy="true"', t)), "reported_peptide", len(re.findall(r"<reported_peptide ", t)), "matched_protein", len(re.findall(r"<matched_protein ", t)))
