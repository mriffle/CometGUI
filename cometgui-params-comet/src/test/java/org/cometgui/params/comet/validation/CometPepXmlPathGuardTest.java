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

import java.nio.charset.Charset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The Windows guard over the paths Comet writes into its pepXML: the runs folder and each spectrum
 * folder refused only for a letter the code page cannot represent (unit 10h: {@code run-comet}
 * repairs the rest), each spectrum file's name for any letter outside ASCII (it also reaches the
 * PIN), every refusal word for word, nothing refused off Windows or for a plain path. No file is
 * touched: the guard judges the paths' text, here Windows paths as Comet would receive them.
 *
 * <p>Unit 10f's tests asserted that "é" in the runs folder or a spectrum folder was refused on
 * Windows. The owner's answer of 2026-12-04 lifted exactly that (the pepXML is repaired, and "é" is
 * in code pages 1252 and 1250), so those tests now assert that it passes and that what the code
 * page cannot hold ("ł", "ź" under 1252) is still refused, with words that say why and, for the
 * runs folder, do not ask the user to move the project, which the product cannot do. The name's
 * tests are unit 10f's, unchanged.
 */
class CometPepXmlPathGuardTest {

    private static final Optional<Charset> CP1252 = Optional.of(Charset.forName("windows-1252"));

    private static final Optional<Charset> CP1250 = Optional.of(Charset.forName("windows-1250"));

    private static final String RUNS_TAIL =
            " Windows hands Comet a damaged path when the folder it writes its results to holds"
                    + " such a letter, so Comet could not run. CometGUI keeps its project in this"
                    + " folder and cannot move it: a search can run from a Windows account whose"
                    + " folder name uses only letters this code page holds, or once Windows's"
                    + " language for non-Unicode programs is set to one whose code page holds the"
                    + " letter.";

    private static final String FOLDER_TAIL =
            " Windows hands Comet a damaged path when a spectrum file's folder holds such a letter,"
                    + " so Comet could not read the spectra. Choose a folder whose full path has"
                    + " only letters this code page holds -- for example C:\\CometData -- move the"
                    + " spectrum files there and choose them again.";

    private static final String NAME_TAIL =
            " On Windows, Comet cannot write its results correctly when a spectrum file's name"
                    + " holds such a letter (one outside ASCII), so the search would fail after"
                    + " Comet. Rename the file using only plain English letters, digits and"
                    + " ordinary punctuation, and choose it again.";

    private static final String ONE =
            ", which is not a plain English letter, digit or punctuation mark.";

    private static final String IN_1252 =
            ", which this Windows system's code page (windows-1252) cannot represent.";

    private static final String PLAIN_RUNS = "C:\\CometData\\project\\runs";

    private static final String ACCENTED = "C:\\Users\\Jos\u00e9\\prot\u00e9omique run";

    private static final String POLISH = "C:\\\u0142\u00f3d\u017a";

    @Test
    @DisplayName("plain paths pass on Windows, U+007F included; off Windows nothing is judged")
    void plainPathsPass() {
        List<String> plain =
                List.of("C:\\CometData\\k562_3.mzML", "D:\\data \u007f~!&'\\k562_4.mzXML");
        assertEquals(List.of(), CometPepXmlPathGuard.refusals(PLAIN_RUNS, plain, true, CP1252));
        assertEquals(
                List.of(),
                CometPepXmlPathGuard.refusals(PLAIN_RUNS, plain, true, Optional.empty()));
        List<String> accented =
                List.of(POLISH + "\\k562_3.mzML", "C:\\data\\\u0142\u00f3d\u017a.mzML");
        assertEquals(
                List.of(),
                CometPepXmlPathGuard.refusals(POLISH + "\\runs", accented, false, CP1252));
    }

    @Test
    @DisplayName(
            "LIFTED: a runs folder and a spectrum folder whose letters the code page holds pass"
                    + " on Windows (unit 10f refused them)")
    void lettersTheCodePageHoldsPass() {
        List<String> spectra = List.of(ACCENTED + "\\k562_3.mzML", "C:\\d\u00e9j\u00e0\\b.mzML");
        assertEquals(
                List.of(),
                CometPepXmlPathGuard.refusals(ACCENTED + "\\project\\runs", spectra, true, CP1252));
        assertEquals(
                List.of(),
                CometPepXmlPathGuard.refusals(
                        POLISH + "\\runs", List.of(POLISH + "\\a.mzML"), true, CP1250));
    }

    @Test
    @DisplayName(
            "a runs folder holding letters the code page cannot represent is refused, naming only"
                    + " those, without asking the user to move the project")
    void runsFolder() {
        assertEquals(
                List.of(
                        "The project's runs folder C:\\\u0142\u00f3d\u017a\\runs holds '\u0142'"
                                + " (U+0142) and '\u017a' (U+017A)"
                                + IN_1252
                                + RUNS_TAIL),
                CometPepXmlPathGuard.refusals(POLISH + "\\runs", List.of(), true, CP1252));
        assertEquals(
                List.of(
                        "The project's runs folder C:\\Users\\Jos\u00e9\\prot\u00e9omique"
                                + " run\\project\\runs holds '\u00e9' (U+00E9), which this"
                                + " Windows system's code page (unknown) cannot represent."
                                + RUNS_TAIL),
                CometPepXmlPathGuard.refusals(
                        ACCENTED + "\\project\\runs",
                        List.of("C:\\CometData\\k562_3.mzML"),
                        true,
                        Optional.empty()));
    }

    @Test
    @DisplayName(
            "a spectrum folder holding a letter the code page cannot represent is refused once,"
                    + " naming every file in it; a folder whose letters it holds is not")
    void spectrumFolders() {
        List<String> spectra =
                List.of(
                        POLISH + "\\a.mzML",
                        ACCENTED + "\\b.mzML",
                        POLISH + "\\c.mzML",
                        "C:\\\u0151\\d.mzML");
        assertEquals(
                List.of(
                        "The folder "
                                + POLISH
                                + " of spectrum files 1 and 3 holds '\u0142' (U+0142) and"
                                + " '\u017a' (U+017A)"
                                + IN_1252
                                + FOLDER_TAIL,
                        "The folder C:\\\u0151 of spectrum file 4 holds '\u0151' (U+0151)"
                                + IN_1252
                                + FOLDER_TAIL),
                CometPepXmlPathGuard.refusals(PLAIN_RUNS, spectra, true, CP1252));
    }

    @Test
    @DisplayName(
            "an accented spectrum file name is still refused, whatever the code page holds (it"
                    + " reaches the PIN); either separator splits the name from its folder")
    void spectrumName() {
        List<String> spectra =
                List.of(
                        "C:\\data\\k562_3.mzML",
                        "C:\\data\\prot\u00e9ome.mzML",
                        "C:/data/\u0142.mgf",
                        "\u00e9.mzML");
        assertEquals(
                List.of(
                        "The name of spectrum file 2, prot\u00e9ome.mzML (in C:\\data), holds"
                                + " '\u00e9' (U+00E9)"
                                + ONE
                                + NAME_TAIL,
                        "The name of spectrum file 3, \u0142.mgf (in C:/data), holds '\u0142'"
                                + " (U+0142)"
                                + ONE
                                + NAME_TAIL,
                        "The name of spectrum file 4, \u00e9.mzML (in ), holds '\u00e9' (U+00E9)"
                                + ONE
                                + NAME_TAIL),
                CometPepXmlPathGuard.refusals(PLAIN_RUNS, spectra, true, CP1252));
    }

    @Test
    @DisplayName("every refusal at once: the runs folder's, then the folders', then the names'")
    void order() {
        String folder = "C:\\\u0142\\spectra";
        List<String> spectra = List.of(folder + "\\\u0142.mzML", "C:\\\u00e9\\\u00e9.mgf");
        assertEquals(
                List.of(
                        "The project's runs folder C:\\\u0142\\runs holds '\u0142' (U+0142)"
                                + IN_1252
                                + RUNS_TAIL,
                        "The folder "
                                + folder
                                + " of spectrum file 1 holds '\u0142' (U+0142)"
                                + IN_1252
                                + FOLDER_TAIL,
                        "The name of spectrum file 1, \u0142.mzML (in "
                                + folder
                                + "), holds '\u0142' (U+0142)"
                                + ONE
                                + NAME_TAIL,
                        "The name of spectrum file 2, \u00e9.mgf (in C:\\\u00e9), holds '\u00e9'"
                                + " (U+00E9)"
                                + ONE
                                + NAME_TAIL),
                CometPepXmlPathGuard.refusals("C:\\\u0142\\runs", spectra, true, CP1252));
    }

    @Test
    @DisplayName(
            "what the code page cannot represent, in order; everything outside ASCII if unknown")
    void notRepresentable() {
        assertEquals(
                List.of("\u0142", "\u017a"),
                List.copyOf(
                        CometPepXmlPathGuard.notRepresentable(
                                "\u0142\u00f3d\u017a\u0142", CP1252)));
        assertEquals(
                List.of(),
                List.copyOf(CometPepXmlPathGuard.notRepresentable("\u0142\u00f3d\u017a", CP1250)));
        assertEquals(
                List.of("\u0142", "\u00f3", "\u017a"),
                List.copyOf(
                        CometPepXmlPathGuard.notRepresentable(
                                "\u0142\u00f3d\u017a", Optional.empty())));
    }

    @Test
    @DisplayName("file numbers are listed with commas and a final \"and\"")
    void numbered() {
        assertEquals("1", CometPepXmlPathGuard.numbered(List.of(1)));
        assertEquals("1 and 2", CometPepXmlPathGuard.numbered(List.of(1, 2)));
        assertEquals("1, 3 and 7", CometPepXmlPathGuard.numbered(List.of(1, 3, 7)));
    }
}
