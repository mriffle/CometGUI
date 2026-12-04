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

package org.cometgui.params.comet.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.cometgui.params.comet.model.CometParameters;
import org.cometgui.params.comet.model.ParameterValue;
import org.cometgui.params.comet.value.EnzymeDefinition;

/**
 * Refuses, on every platform, the characters measured to break the pepXML in exactly the values
 * that are not paths and that Comet was measured to write into it without escaping them: {@code &},
 * {@code <} and {@code "} in {@code decoy_prefix} and {@code pinfile_protein_delimiter}, in the
 * name of the enzyme row {@code sample_enzyme_number} or {@code search_enzyme_number} names, and in
 * the cut and no-cut residues of the row {@code sample_enzyme_number} names.
 *
 * <h2>Why</h2>
 *
 * <p>Tier 1's ruling of 2026-12-04 (10f's item 3): the reasoning for paths holds for any value
 * Comet writes into its pepXML unescaped -- refuse exactly the characters measured to break it, in
 * exactly the values measured to carry them, at parameter validation. The measurement (Phase 16
 * unit 10g, {@code docs/developer/e2e_harness.rst}, "Which characters in a parameter value break
 * the pepXML") put each of {@code & < > " '} in a value of every kind the release metadata has and
 * in the enzyme table, searched with Comet 2026.03.0 and 2026.02.2 as the product runs them, and
 * read every document with the product's readers, the JDK's parser and the pinned converter; the
 * two releases and every reader agreed. Comet writes the two texts into {@code <parameter value>}
 * ({@code CometWritePepXML.cpp} line 303, v2026.03.0) and, through the PIN, Percolator copies them
 * into its {@code <protein_id>} text; it writes the sample enzyme's name and residues into {@code
 * sample_enzyme} and {@code specificity}, and the search enzyme's name into {@code
 * enzymatic_search_constraint} -- all unescaped. A row named only by {@code search_enzyme2_number},
 * or by no number, was not written at all, and {@code >} and {@code '} broke nothing: none of those
 * is refused. Every other value cannot hold the characters: the numbers and the modification
 * residues are refused by their own reader, and a choice by the {@code choice} validator. The
 * {@code path} parameters are {@link XmlPathCharacterGuard}'s, judged before a run, so one value
 * never draws two messages.
 *
 * <p>The characters are {@link XmlPathCharacterGuard#IN_ATTRIBUTE}, the one copy of what breaks a
 * value written inside an attribute's quotes.
 */
final class XmlValueCharacterRule {

    /** The free-text parameters Comet echoes into the pepXML, measured. */
    static final List<String> TEXTS = List.of("decoy_prefix", "pinfile_protein_delimiter");

    /** The enzyme number whose row's name and residues are written in {@code sample_enzyme}. */
    static final String SAMPLE = "sample_enzyme_number";

    /** The enzyme number whose row's name is written in {@code enzymatic_search_constraint}. */
    static final String SEARCH = "search_enzyme_number";

    private XmlValueCharacterRule() {}

    static void check(CometParameters model, Findings findings) {
        for (String name : TEXTS) {
            model.entry(name)
                    .ifPresent(
                            entry -> {
                                String text = ((ParameterValue.Text) entry.value()).text();
                                Set<String> found = found(text);
                                if (!found.isEmpty()) {
                                    findings.add(
                                            Rule.TEXT_BREAKS_PEPXML,
                                            name,
                                            name
                                                    + " = "
                                                    + text
                                                    + XmlPathCharacterGuard.held(found)
                                                    + " Comet"
                                                    + XmlPathCharacterGuard.INTO_PEPXML
                                                    + " Remove "
                                                    + them(found)
                                                    + " from the value, or use another character.");
                                }
                            });
        }
        Optional<Integer> sample = number(model, SAMPLE);
        Optional<Integer> search = number(model, SEARCH);
        for (EnzymeDefinition row : model.enzymeTable().rows()) {
            List<String> selectedBy = new ArrayList<>();
            if (search.isPresent() && search.get() == row.number()) {
                selectedBy.add(SEARCH);
            }
            boolean isSample = sample.isPresent() && sample.get() == row.number();
            if (isSample) {
                selectedBy.add(SAMPLE);
            }
            if (selectedBy.isEmpty()) {
                continue;
            }
            field(findings, row, selectedBy, "name", row.name());
            if (isSample) {
                field(findings, row, selectedBy, "cut residues", row.cutResidues());
                field(findings, row, selectedBy, "no-cut residues", row.noCutResidues());
            }
        }
    }

    private static void field(
            Findings findings,
            EnzymeDefinition row,
            List<String> selectedBy,
            String what,
            String text) {
        Set<String> found = found(text);
        if (found.isEmpty()) {
            return;
        }
        findings.add(
                Rule.ENZYME_ROW_BREAKS_PEPXML,
                selectedBy,
                "enzyme row "
                        + row.number()
                        + ", selected by "
                        + String.join(" and ", selectedBy)
                        + ": its "
                        + what
                        + " "
                        + text
                        + XmlPathCharacterGuard.held(found)
                        + " Comet"
                        + XmlPathCharacterGuard.INTO_PEPXML
                        + " Remove "
                        + them(found)
                        + " from the row's "
                        + what
                        + " in the [COMET_ENZYME_INFO] table, or use another character.");
    }

    private static Optional<Integer> number(CometParameters model, String name) {
        return model.entry(name).map(entry -> ((ParameterValue.Whole) entry.value()).value());
    }

    private static Set<String> found(String text) {
        return XmlPathCharacterGuard.found(text, XmlPathCharacterGuard.IN_ATTRIBUTE);
    }

    private static String them(Set<String> characters) {
        return characters.size() == 1 ? "it" : "them";
    }
}
