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

package org.cometgui.ui.viewmodel;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.cometgui.domain.tools.CapabilityEvidence;
import org.cometgui.domain.tools.ToolCapability;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.ui.testing.Nulls;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Agent review defect AR-05 (Phase 16): the Tool Manager names every tool as the user guide does
 * and says every capability and every kind of evidence in plain words.
 *
 * <p>Every expected phrase is typed out here, one per constant, and every constant the domain
 * defines is read from the domain: a capability or evidence added there without words here fails
 * {@link #everyConstantHasTheseWords()}, and one added to {@link ToolWords} with words nobody typed
 * out here fails the same test.
 */
class ToolWordsTest {

    /** The user guide's names: {@code docs/tool_manager.rst}'s first sentence. */
    private static final Map<ToolName, String> TOOLS = new EnumMap<>(ToolName.class);

    private static final Map<ToolCapability, String> CAPABILITIES =
            new EnumMap<>(ToolCapability.class);

    private static final Map<CapabilityEvidence, String> EVIDENCE =
            new EnumMap<>(CapabilityEvidence.class);

    static {
        TOOLS.put(ToolName.COMET, "Comet");
        TOOLS.put(ToolName.PERCOLATOR, "Percolator");
        TOOLS.put(ToolName.PDV, "PDV");
        TOOLS.put(ToolName.LIMELIGHT_CONVERTER, "Limelight converter");

        CAPABILITIES.put(ToolCapability.XML_OUTPUT, "writes Percolator XML");
        CAPABILITIES.put(ToolCapability.XML_DECOY_OUTPUT, "writes decoys into Percolator XML");
        CAPABILITIES.put(ToolCapability.PSM_TSV_OUTPUT, "writes a table of PSM results");
        CAPABILITIES.put(ToolCapability.PEPTIDE_TSV_OUTPUT, "writes a table of peptide results");
        CAPABILITIES.put(ToolCapability.DECOY_OUTPUT, "writes decoy results");
        CAPABILITIES.put(ToolCapability.WEIGHTS_OUTPUT, "writes its learned feature weights");
        CAPABILITIES.put(ToolCapability.THREAD_OPTION, "can use several threads");
        CAPABILITIES.put(ToolCapability.SEED_OPTION, "takes a random seed");
        CAPABILITIES.put(ToolCapability.TEST_FDR_OPTION, "takes a test FDR threshold");
        CAPABILITIES.put(ToolCapability.TRAIN_FDR_OPTION, "takes a training FDR threshold");
        CAPABILITIES.put(
                ToolCapability.MAX_ITERATIONS_OPTION, "takes a limit on training iterations");
        CAPABILITIES.put(ToolCapability.NO_ANALYTICS_OPTION, "can be told not to send usage data");
        CAPABILITIES.put(ToolCapability.PEPXML_OUTPUT, "writes pepXML");
        CAPABILITIES.put(ToolCapability.PIN_OUTPUT, "writes the PIN file Percolator reads");
        CAPABILITIES.put(ToolCapability.COMPLETE_PARAMS_QUERY, "lists all of its parameters");
        CAPABILITIES.put(ToolCapability.THERMO_RAW_WINDOWS, "reads Thermo RAW files on Windows");
        CAPABILITIES.put(ToolCapability.FRAGMENT_ION_INDEX, "can search with a fragment ion index");
        CAPABILITIES.put(ToolCapability.PEPTIDE_INDEX, "can search with a peptide index");
        CAPABILITIES.put(ToolCapability.SCAN_RANGE, "can search a range of scans");
        CAPABILITIES.put(ToolCapability.OUTPUT_BASENAME, "can name its output files");

        EVIDENCE.put(CapabilityEvidence.OBSERVED_BY_EXECUTION, "observed by running it");
        EVIDENCE.put(
                CapabilityEvidence.INFERRED_FROM_ARTEFACT_BYTES,
                "inferred from the downloaded file without running it");
        EVIDENCE.put(CapabilityEvidence.UNVERIFIED, "claimed but not checked");
    }

    @Test
    @DisplayName(
            "every tool, capability and evidence the domain defines has these words, typed out"
                    + " here -- a constant without words is red")
    void everyConstantHasTheseWords() {
        List<String> wrong = new ArrayList<>();
        for (ToolName tool : ToolName.values()) {
            check(tool + "", TOOLS.get(tool), ToolWords.tool(tool), wrong);
        }
        for (ToolCapability capability : ToolCapability.values()) {
            check(
                    capability.id(),
                    CAPABILITIES.get(capability),
                    ToolWords.capability(capability),
                    wrong);
        }
        for (CapabilityEvidence evidence : CapabilityEvidence.values()) {
            check(evidence.id(), EVIDENCE.get(evidence), ToolWords.evidence(evidence), wrong);
        }
        assertEquals(List.of(), wrong);
    }

    @Test
    @DisplayName(
            "no capability's or evidence's words are its code, two of them alike, or hold a comma"
                    + " or a parenthesis the row's list is punctuated with")
    void theWordsArePlainDistinctAndListable() {
        List<String> wrong = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (ToolCapability capability : ToolCapability.values()) {
            plain(capability.id(), ToolWords.capability(capability), seen, wrong);
        }
        for (CapabilityEvidence evidence : CapabilityEvidence.values()) {
            plain(evidence.id(), ToolWords.evidence(evidence), seen, wrong);
        }
        assertEquals(List.of(), wrong);
    }

    @Test
    @DisplayName(
            "only evidence obtained by running the build is worded as seen; no evidence is"
                    + " worded as verified, confirmed, proven or tested")
    void onlyObservedEvidenceSaysObserved() {
        List<String> wrong = new ArrayList<>();
        for (CapabilityEvidence evidence : CapabilityEvidence.values()) {
            String words = ToolWords.evidence(evidence).toLowerCase(Locale.ROOT);
            if (words.contains("observed") != evidence.isObserved()) {
                wrong.add(evidence.id() + ": " + words);
            }
            for (String claim : List.of("verified", "confirmed", "proven", "tested")) {
                if (words.contains(claim)) {
                    wrong.add(evidence.id() + " says " + claim);
                }
            }
        }
        assertEquals(List.of(), wrong);
    }

    @Test
    @DisplayName("a null tool, capability or evidence is refused")
    void nullsAreRefused() {
        assertAll(
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () -> ToolWords.tool(Nulls.of(ToolName.class))),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () -> ToolWords.capability(Nulls.of(ToolCapability.class))),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () -> ToolWords.evidence(Nulls.of(CapabilityEvidence.class))));
    }

    private static void check(String code, String typed, String said, List<String> wrong) {
        if (typed == null) {
            wrong.add(code + " has no words typed out in this test; the product says: " + said);
        } else if (!typed.equals(said)) {
            wrong.add(code + ": expected \"" + typed + "\" but the product says \"" + said + "\"");
        }
    }

    private static void plain(String code, String words, Set<String> seen, List<String> wrong) {
        if (words.isBlank()
                || words.contains(code)
                || words.contains("_")
                || words.contains(",")
                || words.contains("(")
                || words.contains(")")
                || !seen.add(words)) {
            wrong.add(code + ": \"" + words + "\"");
        }
    }
}
