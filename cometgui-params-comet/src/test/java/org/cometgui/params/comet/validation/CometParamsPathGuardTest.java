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

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.params.comet.model.CometParameters;
import org.cometgui.params.comet.model.ParameterValue;
import org.cometgui.params.comet.model.ValueOrigin;
import org.cometgui.params.comet.parser.ReleaseDefaults;
import org.cometgui.params.comet.schema.MetadataLoader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The Windows guard over the paths Comet reads from {@code comet.params}: which parameters it
 * judges in each offered release, every refusal word for word, and nothing refused off Windows or
 * for a plain path. No file is touched: the guard judges the text.
 */
class CometParamsPathGuardTest {

    /** The parameters with the validator {@code path} in both offered releases, in model order. */
    private static final List<String> PATH_PARAMETERS =
            List.of(
                    "database_name",
                    "peff_obo",
                    "compoundmods_file",
                    "spectral_library_name",
                    "protein_modslist_file");

    /** Each parameter's display name in the bundled metadata. */
    private static final Map<String, String> LABELS =
            Map.of(
                    "database_name", "Sequence database (FASTA)",
                    "peff_obo", "PEFF modification ontology (OBO) file",
                    "compoundmods_file", "Compound modification masses file",
                    "protein_modslist_file", "Protein-restricted modifications file",
                    "spectral_library_name", "Spectral library file");

    private static final String TAIL =
            ". On Windows, Comet cannot open a file whose folder or file name holds such a"
                    + " character (one outside ASCII), so the search would fail. Move the file to a"
                    + " folder whose full path has only plain English letters, digits and ordinary"
                    + " punctuation -- for example C:\\proteomics -- and choose it again.";

    private static List<CometParameters> offered() {
        List<CometParameters> models = new ArrayList<>();
        for (ToolVersion release : ReleaseDefaults.bundledReleases()) {
            models.add(ReleaseDefaults.load(MetadataLoader.loadBundled(), release));
        }
        return models;
    }

    /** Every guarded parameter set to a plain path of its own. */
    private static CometParameters plain(CometParameters model) {
        CometParameters plain = model;
        for (String name : PATH_PARAMETERS) {
            plain = plain.withText(name, "C:\\proteomics\\" + name + ".txt", ValueOrigin.USER);
        }
        return plain;
    }

    private static String refusalOf(String name, String path, String held, boolean one) {
        return name
                + " ("
                + LABELS.get(name)
                + ") = "
                + path
                + ": the file's full path holds "
                + held
                + (one
                        ? ", which is not a plain English letter, digit or punctuation mark"
                        : ", which are not plain English letters, digits or punctuation marks")
                + TAIL;
    }

    @Test
    @DisplayName(
            "the guarded set is every path parameter of the release's metadata: five in each"
                    + " offered release")
    void theGuardedParameters() {
        assertEquals(
                List.of(ToolVersion.parse("2026.03.0"), ToolVersion.parse("2026.02.2")),
                ReleaseDefaults.bundledReleases());
        for (CometParameters model : offered()) {
            assertEquals(
                    PATH_PARAMETERS, CometParamsPathGuard.guarded(model), model.version()::text);
            for (String name : PATH_PARAMETERS) {
                assertEquals(
                        LABELS.get(name),
                        model.definition(name).displayName(),
                        () -> name + " in " + model.version().text());
            }
        }
    }

    @Test
    @DisplayName("on Windows, a plain path in every guarded parameter passes")
    void plainPathsPass() {
        for (CometParameters model : offered()) {
            CometParameters plain = plain(model);
            assertEquals(List.of(), CometParamsPathGuard.refusals(plain, true));
            assertEquals(List.of(), CometParamsPathGuard.refusals(plain, false));
        }
    }

    @Test
    @DisplayName(
            "on Windows, 'é' and 'ł' are each refused in each guarded parameter, word for word;"
                    + " off Windows both are accepted")
    void eAcuteAndLStrokeAreRefusedInEachParameter() {
        Map<String, String> letters =
                Map.of("\u00e9", "'\u00e9' (U+00E9)", "\u0142", "'\u0142' (U+0142)");
        int refused = 0;
        for (CometParameters model : offered()) {
            for (String name : PATH_PARAMETERS) {
                for (Map.Entry<String, String> letter : letters.entrySet()) {
                    String path = "C:\\data\\fasta-" + letter.getKey() + "\\" + name + ".txt";
                    CometParameters one = plain(model).withText(name, path, ValueOrigin.USER);
                    assertEquals(
                            List.of(refusalOf(name, path, letter.getValue(), true)),
                            CometParamsPathGuard.refusals(one, true),
                            () -> name + " in " + model.version().text());
                    assertEquals(
                            List.of(),
                            CometParamsPathGuard.refusals(one, false),
                            () -> name + " off Windows in " + model.version().text());
                    refused++;
                }
            }
        }
        assertEquals(2 * PATH_PARAMETERS.size() * letters.size(), refused);
    }

    @Test
    @DisplayName("one refusal per offending parameter, in the model's order; off Windows none")
    void oneRefusalPerParameter() {
        CometParameters model =
                plain(offered().get(0))
                        .withText(
                                "spectral_library_name",
                                "/data/\u0142\u00f3d\u017a.lib",
                                ValueOrigin.USER)
                        .withText(
                                "database_name",
                                "/data/prot\u00e9omique/db.fasta",
                                ValueOrigin.USER);
        assertEquals(
                List.of(
                        refusalOf(
                                "database_name",
                                "/data/prot\u00e9omique/db.fasta",
                                "'\u00e9' (U+00E9)",
                                true),
                        refusalOf(
                                "spectral_library_name",
                                "/data/\u0142\u00f3d\u017a.lib",
                                "'\u0142' (U+0142), '\u00f3' (U+00F3) and '\u017a' (U+017A)",
                                false)),
                CometParamsPathGuard.refusals(model, true));
        assertEquals(List.of(), CometParamsPathGuard.refusals(model, false));
    }

    @Test
    @DisplayName("an empty optional parameter is not refused, and is still empty")
    void anEmptyOptionalParameterIsNotRefused() {
        for (CometParameters model : offered()) {
            CometParameters search =
                    model.withText("database_name", "C:\\proteomics\\db.fasta", ValueOrigin.USER);
            for (String name : PATH_PARAMETERS.subList(1, PATH_PARAMETERS.size())) {
                assertEquals(
                        "",
                        ((ParameterValue.Text) search.value(name)).text(),
                        () -> name + " starts empty in " + model.version().text());
            }
            assertEquals(List.of(), CometParamsPathGuard.refusals(search, true));
        }
    }

    @Test
    @DisplayName(
            "the line is U+007F: DEL passes, U+0080 is refused; a character is listed once, a"
                    + " supplementary one by its code point")
    void theLine() {
        assertEquals(new LinkedHashSet<>(), CometParamsPathGuard.notPlain("C:\\a b\u007f~!.fasta"));
        assertEquals(List.of("\u0080"), List.copyOf(CometParamsPathGuard.notPlain("/x\u0080")));
        assertEquals(
                List.of("\u00e9", "\u0142"),
                List.copyOf(CometParamsPathGuard.notPlain("/\u00e9\u0142\u00e9/\u0142")));
        assertEquals(
                "'\u00e9' (U+00E9) and '\u0142' (U+0142)",
                CometParamsPathGuard.listed(new LinkedHashSet<>(List.of("\u00e9", "\u0142"))));
        String face = new String(Character.toChars(0x1F600));
        assertEquals(List.of(face), List.copyOf(CometParamsPathGuard.notPlain("/a" + face)));
        assertEquals(
                "'" + face + "' (U+1F600)",
                CometParamsPathGuard.listed(new LinkedHashSet<>(List.of(face))));
    }

    @Test
    @DisplayName("the refusal for one 'ł', word for word")
    void theMessage() {
        CometParameters model =
                offered()
                        .get(0)
                        .withText(
                                "database_name",
                                "C:\\Users\\ana\\fasta-\u0142\\k562-subset.fasta",
                                ValueOrigin.USER);
        assertEquals(
                List.of(
                        "database_name (Sequence database (FASTA)) ="
                                + " C:\\Users\\ana\\fasta-\u0142\\k562-subset.fasta: the file's"
                                + " full path holds '\u0142' (U+0142), which is not a plain"
                                + " English letter, digit or punctuation mark. On Windows, Comet"
                                + " cannot open a file whose folder or file name holds such a"
                                + " character (one outside ASCII), so the search would fail. Move"
                                + " the file to a folder whose full path has only plain English"
                                + " letters, digits and ordinary punctuation -- for example"
                                + " C:\\proteomics -- and choose it again."),
                CometParamsPathGuard.refusals(model, true));
    }
}
