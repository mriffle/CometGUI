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
"""Model, independently, verify-results-gates.sh controls 7a-7c on a weights file.

Written by Phase 16 unit 5c (2026-11-27), which used it to take the strings
those controls expect again from the weights of the outputs made against the
committed fixture FASTA, after it first gave the old strings from the old
file; committed by unit 5e for ``docs/developer/test_fixtures.rst`` (*Gate
harnesses*). A double-precision model of ``WeightsSummary``'s documented
order of operations over the normalised rows; Python's ``repr`` of a float is
Java 19's ``Double.toString`` (the shortest string that reads back).

Usage::

    python3 -I scripts/fixtures/counters/weights_injections.py scratch/scientific-path/percolator-3.07.1/weights.txt

Reads only the file named; writes nothing.
"""
import math, sys
data = [l.rstrip("\r\n") for l in open(sys.argv[1], encoding="utf-8") if not l.startswith("#")]
groups = [data[i:i + 3] for i in range(0, len(data), 3)]
names = groups[0][0].split("\t")
norm = [[float(v) for v in g[1].split("\t")] for g in groups]
n = len(groups)
feat = [j for j, nm in enumerate(names) if nm != "m0"]
def col(j): return [s[j] for s in norm]
def mabs(j):
    a = 0.0
    for v in col(j): a += abs(v)
    return a / n
def signed(j):
    a = 0.0
    for v in col(j): a += v
    return a / n
def sd(j, div):
    m = signed(j); q = 0.0
    for v in col(j): d = v - m; q += d * d
    return math.sqrt(q / div)
L = names.index("lnrSp")
print(f"7a: lnrSp sd ==> expected: <{sd(L, n)!r}> but was: <{sd(L, n - 1)!r}>")
print(f"7b: lnrSp mean |w| ==> expected: <{mabs(L)!r}> but was: <{signed(L)!r}>")
ranks = {names[j]: 1 + sum(1 for o in feat if signed(o) > signed(j)) for j in feat}
print(f"7b: lnrSp rank ==> expected: <{1 + sum(1 for o in feat if mabs(o) > mabs(L))}> but was: <{ranks['lnrSp']}>")
for j in feat:
    r = 1 + sum(1 for o in feat if mabs(o) > mabs(j))
    r2 = 1 + sum(1 for o in feat if mabs(o) > mabs(j) or (o < j and mabs(o) == mabs(j)))
    if r != r2: print(f"7c: {names[j]} rank ==> expected: <{r}> but was: <{r2}>")
