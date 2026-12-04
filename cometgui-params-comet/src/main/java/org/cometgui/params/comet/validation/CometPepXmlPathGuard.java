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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * On Windows, refuses a search whose project runs folder, spectrum file folder or spectrum file
 * name holds anything but plain English letters, digits and ordinary punctuation (U+0000 to
 * U+007F): the paths Comet writes into its result file, the pepXML.
 *
 * <h2>Why</h2>
 *
 * <p>Comet {@code v2026.03.0}'s {@code CometWritePepXML.cpp} (lines 81-127, 148, 150, 190), with
 * {@code resolve_fullpaths} at its default of 1 -- the product never sets it -- writes three paths
 * it resolves through the C runtime's narrow {@code _fullpath} on Windows:
 *
 * <ul>
 *   <li>{@code msms_pipeline_analysis/@summary_xml} and {@code search_summary/@base_name}: the
 *       output base, which is Comet's working directory -- the run's {@code outputs/comet}, inside
 *       the project's runs folder -- joined with the {@code -N} name;
 *   <li>{@code msms_run_summary/@base_name}: the spectrum file's own path without its extension,
 *       its folder and its name.
 * </ul>
 *
 * <p>So on Windows those paths arrive in the system's code page, under the file's own {@code
 * encoding="UTF-8"}. Release run 14 (2026-12-04, {@code scripts/ci/release-platform-checks.sh}
 * check 8) measured it with Comet 2026.03.0: from a runs folder under {@code protéomique run} the
 * byte {@code E9} stood in {@code summary_xml} and {@code search_summary/@base_name}, and with the
 * spectra there too in {@code msms_run_summary/@base_name}; the product's own pepXML validator and
 * the JDK's XML parser each refused the file, so the search stopped after Comet. "é" is in code
 * page 1252, so, as for {@link CometParamsPathGuard}, the line drawn is plain ASCII, never "what
 * the code page can hold".
 *
 * <p>The owner's answer of 2026-12-04 is to refuse such a search clearly before Comet starts, for
 * this release; the user can always keep the project and the spectra in a plain folder. A repair of
 * Comet's file, like Percolator's {@code PoutCommandLineRepair}, or relative paths, are for a later
 * release. The limitation is recorded in the user documentation's known limitations.
 *
 * <h2>Which paths</h2>
 *
 * <ul>
 *   <li>The project's runs folder, as an absolute path (Comet's {@code _fullpath} resolves its
 *       working directory, which the product gives it absolute). The rest of Comet's working
 *       directory is the run directory's name -- a timestamp in ASCII digits and the run's id, both
 *       ASCII by construction ({@code RunLayout.directoryName}, {@code RunId}) -- and {@code
 *       outputs/comet}, so the runs folder is the only part of it that can hold another letter.
 *   <li>Each spectrum file's folder, as an absolute path: one refusal per folder, naming every
 *       spectrum file in it.
 *   <li>Each spectrum file's own name: it is written in {@code msms_run_summary/@base_name}, and
 *       the {@code -N} name written in the other two is derived from it ({@code OutputBaseNames}).
 * </ul>
 *
 * <p>The FASTA and Comet's other files are {@link CometParamsPathGuard}'s. On Linux and macOS
 * nothing is refused: their Comet writes the bytes of a UTF-8 path, and its pepXML is read.
 *
 * <h2>Where</h2>
 *
 * <p>Called by the workflow's pre-run check ({@code PreRunChecks}), which Run readiness, the run's
 * preparation and every attempt's {@code validate-configuration} step share, so the search is
 * refused before a run directory exists. Whether the host is Windows is the pre-run check's own
 * {@code os.name} fact, passed in.
 */
public final class CometPepXmlPathGuard {

    /** The folder the refusals offer as an example of a plain path (the owner's own example). */
    public static final String EXAMPLE_FOLDER = "C:\\CometData";

    private CometPepXmlPathGuard() {}

    /**
     * The refusals for a search: the runs folder's first, then one per spectrum folder in the order
     * of its first spectrum file, then one per spectrum file name; none off Windows.
     *
     * <p>The paths are given as the absolute paths' text, the form Comet receives them in and the
     * only form a path holding such a letter has in a JVM whose file-name encoding cannot hold it.
     * A spectrum file's folder is the text before its last separator, {@code \} or {@code /}.
     *
     * @param runsDirectory the project's runs folder, absolute
     * @param spectra the spectrum files, absolute, in order
     * @param windows whether Comet runs on Windows
     * @return each refusal, plain and actionable; empty when nothing is refused
     */
    public static List<String> refusals(
            String runsDirectory, List<String> spectra, boolean windows) {
        List<String> refusals = new ArrayList<>();
        if (windows) {
            Set<String> held = CometParamsPathGuard.notPlain(runsDirectory);
            if (!held.isEmpty()) {
                refusals.add(runsFolderRefusal(runsDirectory, held));
            }
            Map<String, List<Integer>> folders = new LinkedHashMap<>();
            List<String> names = new ArrayList<>();
            for (int index = 0; index < spectra.size(); index++) {
                String spectrum = spectra.get(index);
                int separator = Math.max(spectrum.lastIndexOf('\\'), spectrum.lastIndexOf('/'));
                String folder = spectrum.substring(0, Math.max(separator, 0));
                String name = spectrum.substring(separator + 1);
                folders.computeIfAbsent(folder, key -> new ArrayList<>()).add(index + 1);
                Set<String> inName = CometParamsPathGuard.notPlain(name);
                if (!inName.isEmpty()) {
                    names.add(nameRefusal(index + 1, name, folder, inName));
                }
            }
            for (Map.Entry<String, List<Integer>> folder : folders.entrySet()) {
                Set<String> inFolder = CometParamsPathGuard.notPlain(folder.getKey());
                if (!inFolder.isEmpty()) {
                    refusals.add(
                            spectrumFolderRefusal(folder.getValue(), folder.getKey(), inFolder));
                }
            }
            refusals.addAll(names);
        }
        return refusals;
    }

    /**
     * The refusal of the runs folder.
     *
     * @param runs its absolute path
     * @param characters the characters outside plain ASCII, at least one
     * @return the message
     */
    static String runsFolderRefusal(String runs, Set<String> characters) {
        return "The project's runs folder "
                + runs
                + held(characters)
                + " On Windows, Comet cannot write its results correctly when the path of the"
                + " folder it writes them to holds such a letter (one outside ASCII), so the"
                + " search would fail after Comet. Choose a folder whose full path has only plain"
                + " English letters, digits and ordinary punctuation -- for example "
                + EXAMPLE_FOLDER
                + " -- and move the project there.";
    }

    /**
     * The refusal of one spectrum folder, naming every spectrum file in it.
     *
     * @param numbers the files' positions, from 1, at least one
     * @param folder the folder's absolute path
     * @param characters the characters outside plain ASCII, at least one
     * @return the message
     */
    static String spectrumFolderRefusal(
            List<Integer> numbers, String folder, Set<String> characters) {
        return "The folder "
                + folder
                + " of spectrum "
                + (numbers.size() == 1 ? "file " : "files ")
                + numbered(numbers)
                + held(characters)
                + " On Windows, Comet cannot write its results correctly when a spectrum file's"
                + " folder holds such a letter (one outside ASCII), so the search would fail after"
                + " Comet. Choose a folder whose full path has only plain English letters, digits"
                + " and ordinary punctuation -- for example "
                + EXAMPLE_FOLDER
                + " -- move the spectrum files there and choose them again.";
    }

    /**
     * The refusal of one spectrum file's name.
     *
     * @param number the file's position, from 1
     * @param name its name
     * @param folder its folder
     * @param characters the characters outside plain ASCII, at least one
     * @return the message
     */
    static String nameRefusal(int number, String name, String folder, Set<String> characters) {
        return "The name of spectrum file "
                + number
                + ", "
                + name
                + " (in "
                + folder
                + "),"
                + held(characters)
                + " On Windows, Comet cannot write its results correctly when a spectrum file's"
                + " name holds such a letter (one outside ASCII), so the search would fail after"
                + " Comet. Rename the file using only plain English letters, digits and ordinary"
                + " punctuation, and choose it again.";
    }

    /** " holds 'é' (U+00E9), which is not a plain English letter, digit or punctuation mark." */
    private static String held(Set<String> characters) {
        return " holds "
                + CometParamsPathGuard.listed(characters)
                + (characters.size() == 1
                        ? ", which is not a plain English letter, digit or punctuation mark."
                        : ", which are not plain English letters, digits or punctuation marks.");
    }

    /** 1; 1 and 2; 1, 2 and 3. */
    static String numbered(List<Integer> numbers) {
        List<String> each = new ArrayList<>();
        for (Integer number : numbers) {
            each.add(String.valueOf(number));
        }
        int last = each.size() - 1;
        if (last == 0) {
            return each.get(0);
        }
        return String.join(", ", each.subList(0, last)) + " and " + each.get(last);
    }
}
