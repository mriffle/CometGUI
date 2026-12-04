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

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.params.comet.model.CometParameters;
import org.cometgui.params.comet.model.ValueOrigin;
import org.cometgui.params.comet.parser.ReleaseDefaults;
import org.cometgui.params.comet.schema.MetadataLoader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The guard over the characters measured to break the XML Comet and Percolator write a path into
 * (Phase 16 unit 10f): exactly {@code &}, {@code <} and {@code "} in Comet's unescaped paths,
 * exactly {@code &} and {@code <} in Percolator's, release by release as measured, every refusal
 * word for word, and {@code >} and {@code '} never refused. No file is touched; the paths are made
 * under the working directory so the expected text is the platform's own.
 */
class XmlPathCharacterGuardTest {

    private static final Path HERE = Path.of("").toAbsolutePath();

    private static final String INTO_PEPXML =
            " writes it into its results file (the pepXML) without the escaping XML needs, so the"
                    + " results could not be read and the search would fail after Comet.";

    private static final String PERCOLATOR =
            " Percolator writes it into its XML output without the escaping XML needs, so that"
                    + " output, which the Limelight conversion reads, could not be read.";

    private static final String ONE = ", a character XML gives a meaning of its own.";

    private static final String SEVERAL = ", characters XML gives a meaning of their own.";

    private static CometParameters release(String version) {
        return ReleaseDefaults.load(MetadataLoader.loadBundled(), ToolVersion.parse(version));
    }

    private static final CometParameters NEW = release("2026.03.0");

    private static final CometParameters OLD = release("2026.02.2");

    private static Path at(String... names) {
        Path path = HERE;
        for (String name : names) {
            path = path.resolve(name);
        }
        return path;
    }

    private static CometParameters withDatabase(CometParameters model, Path database) {
        return model.withText("database_name", database.toString(), ValueOrigin.USER);
    }

    private static String code(String character) {
        return String.format("U+%04X", character.codePointAt(0));
    }

    private static String databaseRefusal(String path, String character) {
        return "database_name (Sequence database (FASTA)) = "
                + path
                + " holds '"
                + character
                + "' ("
                + code(character)
                + ")"
                + ONE
                + " Comet"
                + INTO_PEPXML
                + " Rename the folder or the file so that its path does not hold it, and choose it"
                + " again.";
    }

    @Test
    @DisplayName(
            "plain paths, and '>' and ''' in every path, are never refused, on either release or"
                    + " by Percolator")
    void plainAndHarmlessPass() {
        Path odd = at("a>b's");
        for (CometParameters model : List.of(NEW, OLD)) {
            CometParameters searched =
                    withDatabase(model, odd.resolve("db>'.fasta"))
                            .withText(
                                    "peff_obo",
                                    odd.resolve("m'>.obo").toString(),
                                    ValueOrigin.USER);
            assertEquals(
                    List.of(),
                    XmlPathCharacterGuard.cometRefusals(
                            searched,
                            Optional.empty(),
                            odd.resolve("runs"),
                            List.of(odd.resolve("k>562'3.mzML"))),
                    model.version()::text);
            assertEquals(
                    List.of(),
                    XmlPathCharacterGuard.cometRefusals(
                            searched,
                            Optional.of(odd.resolve("db>'.fasta.idx")),
                            odd.resolve("runs"),
                            List.of()),
                    model.version()::text);
        }
        assertEquals(
                List.of(),
                XmlPathCharacterGuard.percolatorRefusals(
                        at("a>b's\"", "runs"), at("t>o'o\"ls", "percolator")));
    }

    @Test
    @DisplayName("'&', '<' and '\"' in the FASTA's path are refused on both releases")
    void database() {
        for (String character : List.of("&", "<", "\"")) {
            Path fasta = at("f" + character + "older", "db.fasta");
            for (CometParameters model : List.of(NEW, OLD)) {
                assertEquals(
                        List.of(databaseRefusal(fasta.toString(), character)),
                        XmlPathCharacterGuard.cometRefusals(
                                withDatabase(model, fasta),
                                Optional.empty(),
                                at("runs"),
                                List.of(at("k562_3.mzML"))),
                        () -> model.version().text() + " " + character);
            }
        }
    }

    @Test
    @DisplayName(
            "every set path parameter is judged, in model order, several characters named once"
                    + " each; an empty one is not")
    void everyPathParameter() {
        Path obo = at("a<b&c<", "mods.obo");
        Path fasta = at("x&y", "db.fasta");
        CometParameters model =
                withDatabase(NEW, fasta).withText("peff_obo", obo.toString(), ValueOrigin.USER);
        assertEquals(
                List.of(
                        databaseRefusal(fasta.toString(), "&"),
                        "peff_obo (PEFF modification ontology (OBO) file) = "
                                + obo
                                + " holds '<' (U+003C) and '&' (U+0026)"
                                + SEVERAL
                                + " Comet"
                                + INTO_PEPXML
                                + " Rename the folder or the file so that its path does not hold"
                                + " them, and choose it again."),
                XmlPathCharacterGuard.cometRefusals(
                        model, Optional.empty(), at("runs"), List.of()));
    }

    @Test
    @DisplayName(
            "in an index mode the index Comet is given is judged in the FASTA's place, and the"
                    + " FASTA's own folder is not")
    void index() {
        Path fasta = at("x&y", "db.fasta");
        Path index = at("pro<ject", "index-cache", "k", "db.fasta.idx");
        assertEquals(
                List.of(
                        "The index Comet would search, "
                                + index
                                + ", holds '<' (U+003C)"
                                + ONE
                                + " Comet"
                                + INTO_PEPXML
                                + " The index is kept in the project's folder and named after the"
                                + " FASTA. CometGUI cannot"
                                + " move the project, so if its folder holds it, a search"
                                + " without an index mode, which gives Comet the FASTA itself,"
                                + " still works; if the FASTA's name holds it, rename the FASTA"
                                + " without it and choose it again."),
                XmlPathCharacterGuard.cometRefusals(
                        withDatabase(NEW, fasta), Optional.of(index), at("runs"), List.of()));
        assertEquals(
                List.of(),
                XmlPathCharacterGuard.cometRefusals(
                        withDatabase(NEW, fasta),
                        Optional.of(at("plain", "db.fasta.idx")),
                        at("runs"),
                        List.of()));
    }

    @Test
    @DisplayName("'&', '<' and '\"' in a spectrum file's own name are refused on both releases")
    void spectrumName() {
        for (String character : List.of("&", "<", "\"")) {
            String name = "k562" + character + "3.mzML";
            Path folder = at("data");
            for (CometParameters model : List.of(NEW, OLD)) {
                assertEquals(
                        List.of(
                                "The name of spectrum file 2, "
                                        + name
                                        + " (in "
                                        + folder
                                        + "), holds '"
                                        + character
                                        + "' ("
                                        + code(character)
                                        + ")"
                                        + ONE
                                        + " Comet"
                                        + INTO_PEPXML
                                        + " Rename the file without it and choose it again."),
                        XmlPathCharacterGuard.cometRefusals(
                                model,
                                Optional.empty(),
                                at("runs"),
                                List.of(folder.resolve("k562_4.mzML"), folder.resolve(name))),
                        () -> model.version().text() + " " + character);
            }
        }
    }

    @Test
    @DisplayName(
            "the runs folder and the spectrum folders are judged for Comet 2026.02.2, which does"
                    + " not escape them, and not for 2026.03.0, which does")
    void headerPathsByRelease() {
        Path runs = at("r&\"uns");
        Path shared = at("s<p");
        List<Path> spectra =
                List.of(shared.resolve("a.mzML"), at("plain", "b.mzML"), shared.resolve("c.mzML"));
        assertEquals(
                List.of(),
                XmlPathCharacterGuard.cometRefusals(NEW, Optional.empty(), runs, spectra));
        assertEquals(
                List.of(
                        "The project's runs folder "
                                + runs
                                + " holds '&' (U+0026) and '\"' (U+0022)"
                                + SEVERAL
                                + " Comet 2026.02.2"
                                + INTO_PEPXML
                                + " CometGUI keeps its project in this folder and cannot move it;"
                                + " Comet"
                                + " 2026.03.0 and later escape this folder's path, so choose one of"
                                + " them for this search.",
                        "The folder "
                                + shared
                                + " of spectrum files 1 and 3 holds '<' (U+003C)"
                                + ONE
                                + " Comet 2026.02.2"
                                + INTO_PEPXML
                                + " Move the spectrum files to a folder whose path does not hold"
                                + " it, and choose them again."),
                XmlPathCharacterGuard.cometRefusals(OLD, Optional.empty(), runs, spectra));
        Path one = at("o&ne");
        assertEquals(
                List.of(
                        "The folder "
                                + one
                                + " of spectrum file 1 holds '&' (U+0026)"
                                + ONE
                                + " Comet 2026.02.2"
                                + INTO_PEPXML
                                + " Move the spectrum files to a folder whose path does not hold"
                                + " it, and choose them again.",
                        "The name of spectrum file 1, x&.mgf (in "
                                + one
                                + "), holds '&' (U+0026)"
                                + ONE
                                + " Comet"
                                + INTO_PEPXML
                                + " Rename the file without it and choose it again."),
                XmlPathCharacterGuard.cometRefusals(
                        OLD, Optional.empty(), at("runs"), List.of(one.resolve("x&.mgf"))));
    }

    @Test
    @DisplayName(
            "Percolator: '&' and '<' in the runs folder and in its own path are refused, '\"' is"
                    + " not")
    void percolator() {
        Path runs = at("p&r<o", "runs");
        Path exe = at("too<ls", "percolator");
        assertEquals(
                List.of(
                        "The project's runs folder "
                                + runs
                                + " holds '&' (U+0026) and '<' (U+003C)"
                                + SEVERAL
                                + PERCOLATOR
                                + " CometGUI keeps its project in this folder and cannot move it,"
                                + " so a"
                                + " Limelight export cannot be made from it; the search and"
                                + " Percolator's results can, with the Limelight export turned"
                                + " off.",
                        "The Percolator executable "
                                + exe
                                + " holds '<' (U+003C)"
                                + ONE
                                + PERCOLATOR
                                + " Choose a Percolator whose path does not hold it."),
                XmlPathCharacterGuard.percolatorRefusals(runs, exe));
        Path amp = at("&", "percolator");
        assertEquals(
                List.of(
                        "The Percolator executable "
                                + amp
                                + " holds '&' (U+0026)"
                                + ONE
                                + PERCOLATOR
                                + " Choose a Percolator whose path does not hold it."),
                XmlPathCharacterGuard.percolatorRefusals(at("q\"uote", "runs"), amp));
    }

    @Test
    @DisplayName("found: the given characters only, each once, in order of first appearance")
    void found() {
        assertEquals(
                List.of("\"", "<", "&"),
                List.copyOf(XmlPathCharacterGuard.found("a\"b<c&d<e\"'>", "&<\"")));
        assertEquals(Set.of(), XmlPathCharacterGuard.found("a\"b", "&<"));
    }
}
