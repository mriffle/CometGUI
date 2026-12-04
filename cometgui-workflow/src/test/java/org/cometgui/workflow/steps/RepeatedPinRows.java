/*
 * CometGUI -- Comet to Percolator proteomics search workflow with provenance.
 * Copyright (C) 2026 Michael Riffle and the University of Washington
 *
 * This program is free software: you can redistribute it and/or modify it
 * under the terms of the GNU General Public License, version 3, as published
 * by the Free Software Foundation. It is distributed WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 * PARTICULAR PURPOSE. See the GNU General Public License for details.
 *
 * The full licence is the LICENSE file at the root of this repository. If it
 * is missing, see <https://www.gnu.org/licenses/gpl-3.0.html>.
 *
 * SPDX-License-Identifier: GPL-3.0-only
 */

package org.cometgui.workflow.steps;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The PIN rows a merge must leave out, found here from the per-file PINs by this test's own code --
 * not the product's merge -- so that a test can hold the merge's record to it ({@code R-CMT-06},
 * specification revision 22): a row whose file, {@code ScanNr}, charge (from its {@code SpecId},
 * {@code <base>_<scan>_<charge>_<rank>}), label and peptide between the flanking residues' dots
 * repeat an earlier row's. Each is named {@code <SpecId> repeats <SpecId>}.
 */
final class RepeatedPinRows {

    private RepeatedPinRows() {}

    /**
     * The repeats in some per-file PINs, in file and row order.
     *
     * @param pins the per-file PINs
     * @return {@code "<SpecId> repeats <SpecId>"} for each row a merge must leave out
     * @throws IOException if a file cannot be read
     */
    static List<String> in(List<Path> pins) throws IOException {
        List<String> repeats = new ArrayList<>();
        for (Path pin : pins) {
            List<String> lines = Files.readAllLines(pin, StandardCharsets.ISO_8859_1);
            int peptide = List.of(lines.get(0).split("\t", -1)).indexOf("Peptide");
            Map<String, String> first = new HashMap<>();
            for (String line : lines.subList(1, lines.size())) {
                String[] fields = line.split("\t", -1);
                String[] id = fields[0].split("_");
                String key =
                        fields[1]
                                + " "
                                + fields[2]
                                + " "
                                + id[id.length - 2]
                                + " "
                                + middle(fields[peptide]);
                String earlier = first.putIfAbsent(key, fields[0]);
                if (earlier != null) {
                    repeats.add(fields[0] + " repeats " + earlier);
                }
            }
        }
        return repeats;
    }

    /**
     * The same peptide at more than one charge for one scan of one file: outside the ruling of
     * 2026-11-26, which a test must report, never handle.
     *
     * @param pins the per-file PINs
     * @return {@code "<file> scan <scan> <peptide>"} for each, empty when there is none
     * @throws IOException if a file cannot be read
     */
    static List<String> atTwoCharges(List<Path> pins) throws IOException {
        List<String> found = new ArrayList<>();
        for (Path pin : pins) {
            List<String> lines = Files.readAllLines(pin, StandardCharsets.ISO_8859_1);
            int peptide = List.of(lines.get(0).split("\t", -1)).indexOf("Peptide");
            Map<String, String> charges = new HashMap<>();
            for (String line : lines.subList(1, lines.size())) {
                String[] fields = line.split("\t", -1);
                String[] id = fields[0].split("_");
                String key = fields[1] + " " + fields[2] + " " + middle(fields[peptide]);
                String charge = id[id.length - 2];
                String earlier = charges.putIfAbsent(key, charge);
                if (earlier != null && !earlier.equals(charge)) {
                    found.add(pin.getFileName() + " scan " + key);
                }
            }
        }
        return found;
    }

    /** The peptide between the dots that set off the flanking residues. */
    private static String middle(String peptide) {
        return peptide.substring(peptide.indexOf('.') + 1, peptide.lastIndexOf('.'));
    }
}
