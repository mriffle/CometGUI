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

package org.cometgui.app.e2e.oracle;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.cometgui.domain.secrets.SecretRedactor;
import org.cometgui.provenance.events.ProvenanceEvent;
import org.cometgui.provenance.events.ProvenanceEventLogReader;
import org.cometgui.provenance.events.ProvenanceEventType;
import org.cometgui.workflow.steps.RepeatedRows;

/**
 * The PIN rows a merge must leave out ({@code R-CMT-06}, specification revision 22), found by the
 * test's own code from the per-file PINs -- never by the product's merge -- and what the run
 * recorded it left out, so a check can hold one to the other.
 *
 * <p>A row repeats an earlier row of the same per-file PIN when its {@code ScanNr}, its charge (the
 * second-last field of its {@code SpecId}, {@code <base>_<scan>_<charge>_<rank>}), its label and
 * its peptide between the dots that set off the flanking residues are the earlier row's.
 */
public final class PinRepeats {

    /**
     * One row a merge must leave out.
     *
     * @param psmId its {@code SpecId}
     * @param keptPsmId the {@code SpecId} of the earlier row it repeats
     * @param decoy whether it is labelled {@code -1}
     */
    public record Repeat(String psmId, String keptPsmId, boolean decoy) {

        /**
         * How a check names it.
         *
         * @return {@code "<SpecId> repeats <SpecId>"}
         */
        public String named() {
            return psmId + " repeats " + keptPsmId;
        }
    }

    private PinRepeats() {}

    /**
     * The repeats in some per-file PINs, in file and row order.
     *
     * @param pins the per-file PINs
     * @return each row a merge must leave out
     * @throws IOException if a file cannot be read
     */
    public static List<Repeat> in(List<Path> pins) throws IOException {
        List<Repeat> repeats = new ArrayList<>();
        for (Path pin : pins) {
            List<String> lines = Files.readAllLines(pin, StandardCharsets.ISO_8859_1);
            int peptide = List.of(lines.get(0).split("\t", -1)).indexOf("Peptide");
            Map<String, String> first = new HashMap<>();
            for (String line : lines.subList(1, lines.size())) {
                if (line.isBlank()) {
                    continue;
                }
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
                    repeats.add(new Repeat(fields[0], earlier, "-1".equals(fields[1])));
                }
            }
        }
        return repeats;
    }

    /**
     * Names the repeats.
     *
     * @param repeats the repeats
     * @return each one's {@link Repeat#named()}, in order
     */
    public static List<String> named(List<Repeat> repeats) {
        return repeats.stream().map(Repeat::named).toList();
    }

    /**
     * The same peptide at more than one charge for one scan of one file: outside the ruling of
     * 2026-11-26, which a check reports and never handles.
     *
     * @param pins the per-file PINs
     * @return {@code "<file> scan <scan> <peptide>"} for each; empty when there is none
     * @throws IOException if a file cannot be read
     */
    public static List<String> atTwoCharges(List<Path> pins) throws IOException {
        List<String> found = new ArrayList<>();
        for (Path pin : pins) {
            List<String> lines = Files.readAllLines(pin, StandardCharsets.ISO_8859_1);
            int peptide = List.of(lines.get(0).split("\t", -1)).indexOf("Peptide");
            Map<String, String> charges = new HashMap<>();
            for (String line : lines.subList(1, lines.size())) {
                if (line.isBlank()) {
                    continue;
                }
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

    /**
     * The rows a run's last {@code merge-pin} recorded it left out, read from its event log.
     *
     * @param run the run's directory
     * @return {@code "<SpecId> repeats <SpecId>"} for each, in the order recorded
     * @throws IOException if the log cannot be read
     * @throws AssertionError if the log records no merge-pin that finished, or no count
     */
    public static List<String> recorded(Path run) throws IOException {
        Map<String, String> merge = null;
        for (ProvenanceEvent event :
                ProvenanceEventLogReader.recover(
                                run.resolve("provenance/events.log"), SecretRedactor.patternsOnly())
                        .events()) {
            if (event.type() == ProvenanceEventType.STAGE_FINISHED
                    && "merge-pin".equals(event.payload().get(ProvenanceEvent.STAGE_KEY))
                    && "succeeded".equals(event.payload().get("state"))) {
                merge = event.payload();
            }
        }
        if (merge == null || !merge.containsKey(RepeatedRows.DROPPED_ROWS)) {
            throw new AssertionError(run + " records no merge-pin that left out a counted set");
        }
        List<String> recorded = new ArrayList<>();
        int count = Integer.parseInt(merge.get(RepeatedRows.DROPPED_ROWS));
        for (int index = 1; index <= count; index++) {
            String prefix =
                    RepeatedRows.DROPPED_PREFIX + String.format(Locale.ROOT, "%03d", index) + ".";
            recorded.add(
                    merge.get(prefix + RepeatedRows.PSM_ID)
                            + " repeats "
                            + merge.get(prefix + RepeatedRows.KEPT_PSM_ID));
        }
        return recorded;
    }

    private static String middle(String peptide) {
        return peptide.substring(peptide.indexOf('.') + 1, peptide.lastIndexOf('.'));
    }
}
