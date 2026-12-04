/*
 * CometGUI -- Comet to Percolator proteomics search workflow with provenance.
 * Copyright (C) 2026 The CometGUI authors.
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

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The Windows guard over the paths Comet writes into its pepXML: the runs folder, each spectrum
 * folder and each spectrum file's name, every refusal word for word, nothing refused off Windows or
 * for a plain path. No file is touched: the guard judges the paths' text, here Windows paths as
 * Comet would receive them.
 */
class CometPepXmlPathGuardTest {

    private static final String RUNS_TAIL =
            " On Windows, Comet cannot write its results correctly when the path of the folder it"
                    + " writes them to holds such a letter (one outside ASCII), so the search would"
                    + " fail after Comet. Choose a folder whose full path has only plain English"
                    + " letters, digits and ordinary punctuation -- for example C:\\CometData --"
                    + " and move the project there.";

    private static final String FOLDER_TAIL =
            " On Windows, Comet cannot write its results correctly when a spectrum file's folder"
                    + " holds such a letter (one outside ASCII), so the search would fail after"
                    + " Comet. Choose a folder whose full path has only plain English letters,"
                    + " digits and ordinary punctuation -- for example C:\\CometData -- move the"
                    + " spectrum files there and choose them again.";

    private static final String NAME_TAIL =
            " On Windows, Comet cannot write its results correctly when a spectrum file's name"
                    + " holds such a letter (one outside ASCII), so the search would fail after"
                    + " Comet. Rename the file using only plain English letters, digits and"
                    + " ordinary punctuation, and choose it again.";

    private static final String ONE =
            ", which is not a plain English letter, digit or punctuation mark.";

    private static final String SEVERAL =
            ", which are not plain English letters, digits or punctuation marks.";

    private static final String PLAIN_RUNS = "C:\\CometData\\project\\runs";

    private static final String ACCENTED = "C:\\Users\\Jos\u00e9\\prot\u00e9omique run";

    @Test
    @DisplayName("plain paths pass on Windows, U+007F included; off Windows nothing is judged")
    void plainPathsPass() {
        List<String> plain =
                List.of("C:\\CometData\\k562_3.mzML", "D:\\data \u007f~!&'\\k562_4.mzXML");
        assertEquals(List.of(), CometPepXmlPathGuard.refusals(PLAIN_RUNS, plain, true));
        List<String> accented =
                List.of(ACCENTED + "\\k562_3.mzML", "C:\\data\\\u0142\u00f3d\u017a.mzML");
        assertEquals(
                List.of(),
                CometPepXmlPathGuard.refusals(ACCENTED + "\\project\\runs", accented, false));
    }

    @Test
    @DisplayName("an accented runs folder is refused, naming its path and the letter")
    void runsFolder() {
        String runs = ACCENTED + "\\project\\runs";
        assertEquals(
                List.of(
                        "The project's runs folder C:\\Users\\Jos\u00e9\\prot\u00e9omique"
                                + " run\\project\\runs holds '\u00e9' (U+00E9)"
                                + ONE
                                + RUNS_TAIL),
                CometPepXmlPathGuard.refusals(runs, List.of("C:\\CometData\\k562_3.mzML"), true));
        assertEquals(
                List.of(
                        "The project's runs folder C:\\\u0142\u00f3d\u017a\\runs holds '\u0142'"
                                + " (U+0142), '\u00f3' (U+00F3) and '\u017a' (U+017A)"
                                + SEVERAL
                                + RUNS_TAIL),
                CometPepXmlPathGuard.refusals("C:\\\u0142\u00f3d\u017a\\runs", List.of(), true));
    }

    @Test
    @DisplayName(
            "an accented spectrum folder is refused once, naming every file in it; a plain"
                    + " folder beside it is not")
    void spectrumFolders() {
        String other = "C:\\\u0142\u00f3d\u017a";
        List<String> spectra =
                List.of(
                        ACCENTED + "\\a.mzML",
                        "C:\\plain\\b.mzML",
                        ACCENTED + "\\c.mzML",
                        other + "\\d.mzML");
        assertEquals(
                List.of(
                        "The folder "
                                + ACCENTED
                                + " of spectrum files 1 and 3 holds '\u00e9' (U+00E9)"
                                + ONE
                                + FOLDER_TAIL,
                        "The folder "
                                + other
                                + " of spectrum file 4 holds '\u0142' (U+0142), '\u00f3'"
                                + " (U+00F3) and '\u017a' (U+017A)"
                                + SEVERAL
                                + FOLDER_TAIL),
                CometPepXmlPathGuard.refusals(PLAIN_RUNS, spectra, true));
    }

    @Test
    @DisplayName(
            "an accented spectrum file name in a plain folder is refused, naming the file; either"
                    + " separator splits the name from its folder")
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
                CometPepXmlPathGuard.refusals(PLAIN_RUNS, spectra, true));
    }

    @Test
    @DisplayName("every refusal at once: the runs folder's, then the folders', then the names'")
    void order() {
        String folder = "C:\\\u00e9\\spectra";
        List<String> spectra = List.of(folder + "\\\u0142.mzML", "C:\\plain\\\u00e9.mgf");
        assertEquals(
                List.of(
                        "The project's runs folder C:\\\u00e9\\runs holds '\u00e9' (U+00E9)"
                                + ONE
                                + RUNS_TAIL,
                        "The folder "
                                + folder
                                + " of spectrum file 1 holds '\u00e9' (U+00E9)"
                                + ONE
                                + FOLDER_TAIL,
                        "The name of spectrum file 1, \u0142.mzML (in "
                                + folder
                                + "), holds '\u0142' (U+0142)"
                                + ONE
                                + NAME_TAIL,
                        "The name of spectrum file 2, \u00e9.mgf (in C:\\plain), holds '\u00e9'"
                                + " (U+00E9)"
                                + ONE
                                + NAME_TAIL),
                CometPepXmlPathGuard.refusals("C:\\\u00e9\\runs", spectra, true));
    }

    @Test
    @DisplayName("file numbers are listed with commas and a final \"and\"")
    void numbered() {
        assertEquals("1", CometPepXmlPathGuard.numbered(List.of(1)));
        assertEquals("1 and 2", CometPepXmlPathGuard.numbered(List.of(1, 2)));
        assertEquals("1, 3 and 7", CometPepXmlPathGuard.numbered(List.of(1, 3, 7)));
    }
}
