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
"""Join Percolator's target PSMs to the pepXML hits they came from, independently.

Written by Phase 16 unit 5c (2026-11-27) and committed by unit 5e for
``docs/developer/test_fixtures.rst`` ("The counts, old and new": the ties
where ``hit_rank`` is not the position, and the hits whose protein set
differs, per spectrum file). Plain text and regular expressions; no product
code.

Usage::

    python3 -I scripts/fixtures/counters/join.py scratch/scientific-path

Reads only the directory named; writes nothing.
"""
import sys, re
root = sys.argv[1]
for b in ["20100614_Velos1_TaGe_SA_K562_3", "20100614_Velos1_TaGe_SA_K562_4"]:
    t = open(f"{root}/comet/{b}.pep.xml", encoding="latin-1").read()
    idx = {}
    for q in re.findall(r"<spectrum_query .*?</spectrum_query>", t, re.S):
        scan = int(re.search(r'start_scan="(\d+)"', q).group(1)); ch = int(re.search(r'assumed_charge="(\d+)"', q).group(1))
        for pos, h in enumerate(re.split(r"(?=<search_hit )", q)[1:], 1):
            rank = int(re.search(r'hit_rank="(\d+)"', h).group(1))
            prots = [re.search(r' protein="([^"]+)"', h).group(1)] + re.findall(r'<alternative_protein protein="([^"]+)"', h)
            idx[(scan, ch, pos)] = (rank, prots)
    tied = dropped = n = 0
    for l in list(open(f"{root}/percolator-3.07.1/psms.target.txt"))[1:]:
        f = l.rstrip("\n").split("\t")
        m = re.match(re.escape(b) + r"_(\d+)_(\d+)_(\d+)$", f[0])
        if not m: continue
        n += 1
        rank, prots = idx[tuple(int(x) for x in m.groups())]
        if rank != int(m.group(3)): tied += 1
        if set(f[5:]) != set(prots): dropped += 1
    print(b, "targets", n, "tied", tied, "protein-set differs", dropped)
