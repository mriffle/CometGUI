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

import static org.cometgui.params.comet.validation.Models.validate;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.params.comet.model.CometParameters;
import org.cometgui.params.comet.model.ValueOrigin;
import org.cometgui.params.comet.schema.ParameterCategory;
import org.cometgui.params.comet.value.EnzymeDefinition;
import org.cometgui.params.comet.value.EnzymeDefinition.Sense;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Phase 16 unit 10g's measurement made a rule: {@code &}, {@code <} and {@code "} in exactly the
 * values Comet was measured to write into its pepXML unescaped are errors, with the parameter, the
 * character and its U+ code named; {@code >} and {@code '}, and every value Comet does not write,
 * are not. Values are CONSTRUCTED edits of the real {@code -q} models of both offered releases.
 */
class XmlValueCharacterRuleTest {

    private static final List<ToolVersion> RELEASES =
            List.of(ToolVersion.parse("2026.03.0"), ToolVersion.parse("2026.02.2"));

    private static final String INTO =
            " Comet writes it into its results file (the pepXML) without the escaping XML needs,"
                    + " so the results could not be read and the search would fail after Comet.";

    private static final List<String> BREAKING = List.of("&", "<", "\"");

    private static final List<String> HARMLESS = List.of(">", "'");

    private static String code(String character) {
        return String.format("U+%04X", character.codePointAt(0));
    }

    /** The errors the model draws; the real models draw none, so each one is this rule's. */
    private static List<Finding> errors(CometParameters model) {
        return validate(model).errors();
    }

    private static CometParameters row(CometParameters model, EnzymeDefinition row) {
        return model.withEnzymeTable(model.enzymeTable().without(row.number()).with(row));
    }

    private static CometParameters set(CometParameters model, String name, String text) {
        return model.withText(name, text, ValueOrigin.USER);
    }

    @Test
    @DisplayName("the real models of both releases draw no error at all: the controls")
    void controls() {
        for (ToolVersion release : RELEASES) {
            assertEquals(List.of(), errors(Models.enforced(release)), release::text);
        }
    }

    @Test
    @DisplayName(
            "'&', '<' and '\"' in decoy_prefix or pinfile_protein_delimiter are each an error at"
                    + " the parameter, naming the value, the character and its U+ code")
    void textsRefused() {
        for (ToolVersion release : RELEASES) {
            for (String name : XmlValueCharacterRule.TEXTS) {
                for (String character : BREAKING) {
                    String value = "DE" + character + "COY_";
                    List<Finding> errors = errors(set(Models.enforced(release), name, value));
                    assertEquals(1, errors.size(), errors::toString);
                    Finding error = errors.get(0);
                    Models.assertAttached(
                            error,
                            Rule.TEXT_BREAKS_PEPXML,
                            Models.enforced(release)
                                    .entry(name)
                                    .orElseThrow()
                                    .definition()
                                    .category(),
                            name);
                    assertEquals(
                            name
                                    + " = "
                                    + value
                                    + " holds '"
                                    + character
                                    + "' ("
                                    + code(character)
                                    + "), a character XML gives a meaning of its own."
                                    + INTO
                                    + " Remove it from the value, or use another character.",
                            error.message());
                }
            }
        }
    }

    @Test
    @DisplayName("several breaking characters are one error listing each once, in order")
    void several() {
        List<Finding> errors =
                errors(set(Models.enforced(RELEASES.get(0)), "decoy_prefix", "D\"E&C<O&Y_"));
        assertEquals(1, errors.size(), errors::toString);
        assertEquals(
                "decoy_prefix = D\"E&C<O&Y_ holds '\"' (U+0022), '&' (U+0026) and '<' (U+003C),"
                        + " characters XML gives a meaning of their own."
                        + INTO
                        + " Remove them from the value, or use another character.",
                errors.get(0).message());
    }

    @Test
    @DisplayName("'>' and ''' in either text, and a plain text, draw nothing")
    void textsHarmless() {
        for (ToolVersion release : RELEASES) {
            for (String name : XmlValueCharacterRule.TEXTS) {
                for (String character : HARMLESS) {
                    assertEquals(
                            List.of(),
                            validate(set(Models.enforced(release), name, "DE" + character + "C"))
                                    .findings(),
                            name + " " + character);
                }
                assertEquals(
                        List.of(),
                        validate(set(Models.enforced(release), name, "REV_")).findings(),
                        name);
            }
        }
    }

    @Test
    @DisplayName(
            "in the row both enzyme numbers select, the name and both residue texts are each an"
                    + " error, attached to both numbers")
    void selectedRowRefused() {
        for (ToolVersion release : RELEASES) {
            CometParameters model = Models.enforced(release);
            for (String character : BREAKING) {
                String name = "Tryp" + character + "sin";
                assertRow(
                        errors(
                                row(
                                        model,
                                        new EnzymeDefinition(
                                                1, name, Sense.AFTER_RESIDUE, "KR", "P"))),
                        "enzyme row 1, selected by search_enzyme_number and sample_enzyme_number:"
                                + " its name "
                                + name,
                        character,
                        "name",
                        "search_enzyme_number",
                        "sample_enzyme_number");
                assertRow(
                        errors(
                                row(
                                        model,
                                        new EnzymeDefinition(
                                                1,
                                                "Trypsin",
                                                Sense.AFTER_RESIDUE,
                                                "KR" + character,
                                                "P"))),
                        "enzyme row 1, selected by search_enzyme_number and sample_enzyme_number:"
                                + " its cut residues KR"
                                + character,
                        character,
                        "cut residues",
                        "search_enzyme_number",
                        "sample_enzyme_number");
                assertRow(
                        errors(
                                row(
                                        model,
                                        new EnzymeDefinition(
                                                1,
                                                "Trypsin",
                                                Sense.AFTER_RESIDUE,
                                                "KR",
                                                "P" + character))),
                        "enzyme row 1, selected by search_enzyme_number and sample_enzyme_number:"
                                + " its no-cut residues P"
                                + character,
                        character,
                        "no-cut residues",
                        "search_enzyme_number",
                        "sample_enzyme_number");
            }
        }
    }

    private static void assertRow(
            List<Finding> errors,
            String start,
            String character,
            String what,
            String... parameters) {
        assertEquals(1, errors.size(), errors::toString);
        Finding error = errors.get(0);
        assertEquals(Rule.ENZYME_ROW_BREAKS_PEPXML, error.rule());
        assertEquals(List.of(parameters), error.parameters());
        assertEquals(Optional.of(ParameterCategory.DIGESTION_ENZYMES), error.category());
        assertEquals(
                start
                        + " holds '"
                        + character
                        + "' ("
                        + code(character)
                        + "), a character XML gives a meaning of its own."
                        + INTO
                        + " Remove it from the row's "
                        + what
                        + " in the [COMET_ENZYME_INFO] table, or use another character.",
                error.message());
    }

    @Test
    @DisplayName(
            "a row only the search enzyme selects is judged by its name alone; one only the sample"
                    + " enzyme selects by its name and residues")
    void searchOrSampleOnly() {
        CometParameters model = Models.enforced(RELEASES.get(0));
        EnzymeDefinition odd = new EnzymeDefinition(2, "T&P", Sense.AFTER_RESIDUE, "K<R", "\"");
        CometParameters search = set(row(model, odd), "search_enzyme_number", "2");
        List<Finding> searchErrors = errors(search);
        assertEquals(1, searchErrors.size(), searchErrors::toString);
        assertEquals(List.of("search_enzyme_number"), searchErrors.get(0).parameters());
        assertEquals(
                true,
                searchErrors
                        .get(0)
                        .message()
                        .startsWith(
                                "enzyme row 2, selected by search_enzyme_number: its name T&P holds"
                                        + " '&' (U+0026)"),
                searchErrors::toString);
        CometParameters sample = set(row(model, odd), "sample_enzyme_number", "2");
        List<Finding> sampleErrors = errors(sample);
        assertEquals(3, sampleErrors.size(), sampleErrors::toString);
        for (Finding error : sampleErrors) {
            assertEquals(List.of("sample_enzyme_number"), error.parameters());
        }
        assertEquals(
                List.of(
                        "enzyme row 2, selected by sample_enzyme_number: its name T&P holds '&'",
                        "enzyme row 2, selected by sample_enzyme_number: its cut residues K<R holds"
                                + " '<'",
                        "enzyme row 2, selected by sample_enzyme_number: its no-cut residues \""
                                + " holds '\"'"),
                sampleErrors.stream()
                        .map(error -> error.message().substring(0, error.message().indexOf(" (U+")))
                        .toList());
    }

    @Test
    @DisplayName(
            "a row selected only by search_enzyme2_number, or by no number, draws no error: Comet"
                    + " writes it nowhere; nor do '>' and ''' in the selected row")
    void notWrittenOrHarmless() {
        for (ToolVersion release : RELEASES) {
            CometParameters model = Models.enforced(release);
            EnzymeDefinition odd = new EnzymeDefinition(2, "T&P", Sense.AFTER_RESIDUE, "K<R", "\"");
            assertEquals(List.of(), errors(row(model, odd)), "unreferenced");
            assertEquals(
                    List.of(),
                    errors(set(row(model, odd), "search_enzyme2_number", "2")),
                    "search_enzyme2_number");
            for (String character : HARMLESS) {
                assertEquals(
                        List.of(),
                        errors(
                                row(
                                        model,
                                        new EnzymeDefinition(
                                                1,
                                                "Tryp" + character + "sin",
                                                Sense.AFTER_RESIDUE,
                                                "KR" + character,
                                                "P" + character))),
                        character);
            }
        }
    }
}
