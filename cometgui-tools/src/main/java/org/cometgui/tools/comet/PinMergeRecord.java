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

package org.cometgui.tools.comet;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.cometgui.domain.ports.FileHashes;

/**
 * What a PIN merge did, for the provenance record ({@code R-CMT-06}: "recording the merge (inputs,
 * row counts, output hash)", and since specification revision 22 "the number of rows dropped and,
 * for each, its spectrum file, scan, charge and peptide").
 *
 * @param inputs each merged file with its data-row count, in merge order
 * @param dropped every row left out because it repeats an earlier row of its file ({@link
 *     PinMerger}), in the order the rows were read; empty when nothing repeats
 * @param totalRows the merged file's data rows, counted from the file after it was written; the
 *     merge has checked that this is the sum of the inputs' less the rows dropped ({@link
 *     PinMergeRowCountException})
 * @param output the merged file
 * @param hashes the merged file's MD5 and SHA-256, computed after it was closed and in place
 */
public record PinMergeRecord(
        List<Input> inputs, List<Dropped> dropped, long totalRows, Path output, FileHashes hashes) {

    /**
     * One merged file.
     *
     * @param file the PIN file
     * @param rows its data rows, as read; every one of them is in the merged file except those
     *     {@link PinMergeRecord#dropped()} names for this file
     */
    public record Input(Path file, long rows) {

        /**
         * Validates the entry.
         *
         * @throws NullPointerException if {@code file} is {@code null}
         * @throws IllegalArgumentException if {@code rows} is negative
         */
        public Input {
            Objects.requireNonNull(file, "file");
            if (rows < 0) {
                throw new IllegalArgumentException("a row count cannot be negative: " + rows);
            }
        }
    }

    /**
     * One row the merge left out: it repeats an earlier row of the same per-file PIN and label in
     * its scan, charge and modified peptide ({@link #modifiedPeptide()}), so it is the same
     * candidate listed a second time for one spectrum. The earlier row, the one kept, is named too.
     *
     * @param file the per-file PIN the row is in
     * @param line the row's line in that file, the header being line 1
     * @param psmId the row's {@code SpecId}, {@code <base>_<scan>_<charge>_<rank>}
     * @param decoy whether the row is labelled a decoy ({@code -1})
     * @param scan its {@code ScanNr}
     * @param charge the charge its {@code SpecId} names
     * @param rank the rank its {@code SpecId} names: the row's 1-based position among its spectrum
     *     query's hits in Comet's pepXML
     * @param peptide its {@code Peptide}, as Comet wrote it, flanking residues included
     * @param keptPsmId the {@code SpecId} of the earlier row it repeats, which is kept
     * @param keptRank that row's rank
     */
    public record Dropped(
            Path file,
            long line,
            String psmId,
            boolean decoy,
            long scan,
            int charge,
            int rank,
            String peptide,
            String keptPsmId,
            int keptRank) {

        /**
         * Validates the entry.
         *
         * @throws NullPointerException if a component is {@code null}
         * @throws IllegalArgumentException if a number is out of range, or the row names itself as
         *     the row it repeats
         */
        public Dropped {
            Objects.requireNonNull(file, "file");
            Objects.requireNonNull(psmId, "psmId");
            Objects.requireNonNull(peptide, "peptide");
            Objects.requireNonNull(keptPsmId, "keptPsmId");
            if (line < 2
                    || scan < 0
                    || charge < 0
                    || rank < 1
                    || keptRank < 1
                    || psmId.equals(keptPsmId)) {
                throw new IllegalArgumentException(
                        "a dropped row is a data row (line 2 on) with a scan and charge of at"
                                + " least 0 and a rank of at least 1, repeating another row of its"
                                + " spectrum: line "
                                + line
                                + ", scan "
                                + scan
                                + ", charge "
                                + charge
                                + ", rank "
                                + rank
                                + " ("
                                + psmId
                                + ") repeating rank "
                                + keptRank
                                + " ("
                                + keptPsmId
                                + ")");
            }
        }

        /**
         * What the merge compared: the peptide with every modification and its position, without
         * the flanking residues -- {@code GGHM[15.9949]DDGGYSMNFNMSSSR} for {@code
         * R.GGHM[15.9949]DDGGYSMNFNMSSSR.G}.
         *
         * @return the modified peptide
         */
        public String modifiedPeptide() {
            return PinMerger.withoutFlanks(peptide);
        }
    }

    /**
     * Validates the record: at least one input, every dropped row in one of them, and a total that
     * is the inputs' sum less the rows dropped.
     *
     * @throws NullPointerException if a component or an entry is {@code null}
     * @throws IllegalArgumentException if there is no input, a dropped row names a file that is not
     *     an input, or the total is not the sum less the rows dropped
     */
    public PinMergeRecord {
        inputs = List.copyOf(inputs);
        dropped = List.copyOf(dropped);
        Objects.requireNonNull(output, "output");
        Objects.requireNonNull(hashes, "hashes");
        if (inputs.isEmpty()) {
            throw new IllegalArgumentException("a merge has at least one input");
        }
        long sum = 0;
        Set<Path> files = new HashSet<>();
        for (Input input : inputs) {
            sum += input.rows();
            files.add(input.file());
        }
        for (Dropped row : dropped) {
            if (!files.contains(row.file())) {
                throw new IllegalArgumentException(
                        "a dropped row of "
                                + row.file()
                                + ", which is not one of the merged files");
            }
        }
        if (sum - dropped.size() != totalRows) {
            throw new IllegalArgumentException(
                    "a merge of "
                            + sum
                            + " input rows"
                            + (dropped.isEmpty() ? "" : " less " + dropped.size() + " dropped")
                            + " cannot hold "
                            + totalRows);
        }
    }

    /**
     * Each merged file with its data-row count.
     *
     * @return the inputs, in merge order, immutable
     */
    @Override
    public List<Input> inputs() {
        return List.copyOf(inputs);
    }

    /**
     * The rows left out, in the order they were read.
     *
     * @return the rows, immutable; empty when nothing repeats
     */
    @Override
    public List<Dropped> dropped() {
        return List.copyOf(dropped);
    }
}
