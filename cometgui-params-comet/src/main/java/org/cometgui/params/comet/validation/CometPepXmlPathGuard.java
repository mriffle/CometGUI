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

import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * On Windows, refuses a search whose project runs folder or spectrum file folder holds a letter the
 * system's code page cannot represent, and whose spectrum file name holds anything but plain
 * English letters, digits and ordinary punctuation (U+0000 to U+007F): the paths Comet writes into
 * its result file, the pepXML, and the name it also writes into its PIN.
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
 * encoding="UTF-8"} (release run 14, 2026-12-04). Unit 10f refused any letter outside ASCII there.
 * The owner's answer of 2026-12-04 for unit 10h replaced that refusal by a repair: on Windows,
 * {@code run-comet} decodes exactly those three attributes from the code page ({@code
 * CometPepXmlRepair}), because CometGUI keeps its one project under {@code %APPDATA%\CometGUI} and
 * a user whose account name has such a letter could not search at all. What still cannot work is
 * refused here:
 *
 * <ul>
 *   <li><strong>A letter the code page cannot represent</strong> in the runs folder or a spectrum
 *       file's folder. Windows hands Comet's narrow command line a damaged path in its place
 *       ({@code ?}), so Comet could not even open its files; the narrow-command-line guard of the
 *       process service would refuse the same arguments, but only when {@code run-comet} starts,
 *       after the run directory exists. The runs folder's refusal does not ask the user to move the
 *       project, which the product cannot do: it says what works.
 *   <li><strong>Any letter outside ASCII in a spectrum file's name.</strong> Comet derives the
 *       {@code -N} name from it and writes it into every {@code spectrum_query} and into every PIN
 *       row's {@code SpecId}, from which Percolator's tables and its pout XML take it (measured,
 *       docs/developer/e2e_harness.rst, "What an accented folder puts in a run's files on
 *       Windows"). Those files are not Comet's pepXML; the owner's answer covers that file only.
 * </ul>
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
 *   <li>Each spectrum file's own name.
 * </ul>
 *
 * <p>The FASTA and Comet's other files are {@link CometParamsPathGuard}'s. On Linux and macOS
 * nothing is refused: their Comet writes the bytes of a UTF-8 path, and its pepXML is read.
 *
 * <h2>Where</h2>
 *
 * <p>Called by the workflow's pre-run check ({@code PreRunChecks}), which Run readiness, the run's
 * preparation and every attempt's {@code validate-configuration} step share, so the search is
 * refused before a run directory exists. Whether the host is Windows and its code page are the
 * pre-run check's facts -- the code page from the one source Comet's and Percolator's repairs and
 * the narrow-command-line guard share -- passed in.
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
     * @param codePage the Windows code page Comet's narrow paths are in; empty when it could not be
     *     determined, when only ASCII is taken as safe
     * @return each refusal, plain and actionable; empty when nothing is refused
     */
    public static List<String> refusals(
            String runsDirectory,
            List<String> spectra,
            boolean windows,
            Optional<Charset> codePage) {
        List<String> refusals = new ArrayList<>();
        if (windows) {
            String page = codePage.map(Charset::name).orElse("unknown");
            Set<String> held = notRepresentable(runsDirectory, codePage);
            if (!held.isEmpty()) {
                refusals.add(runsFolderRefusal(runsDirectory, held, page));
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
                Set<String> inFolder = notRepresentable(folder.getKey(), codePage);
                if (!inFolder.isEmpty()) {
                    refusals.add(
                            spectrumFolderRefusal(
                                    folder.getValue(), folder.getKey(), inFolder, page));
                }
            }
            refusals.addAll(names);
        }
        return refusals;
    }

    /**
     * The characters of a path outside ASCII that the code page cannot represent: all of them when
     * the code page is not known.
     *
     * @param path the path's text
     * @param codePage the code page, if known
     * @return the characters, in the order of their first appearance
     */
    static Set<String> notRepresentable(String path, Optional<Charset> codePage) {
        Set<String> found = CometParamsPathGuard.notPlain(path);
        if (codePage.isPresent()) {
            CharsetEncoder encoder = codePage.get().newEncoder();
            found.removeIf(encoder::canEncode);
        }
        return found;
    }

    /**
     * The refusal of the runs folder. It does not ask the user to move the project: CometGUI keeps
     * its one project in its application data folder, under the user's own name, and cannot use
     * another.
     *
     * @param runs its absolute path
     * @param characters the characters the code page cannot represent, at least one
     * @param codePage the code page's name
     * @return the message
     */
    static String runsFolderRefusal(String runs, Set<String> characters, String codePage) {
        return "The project's runs folder "
                + runs
                + cannotRepresent(characters, codePage)
                + " Windows hands Comet a damaged path when the folder it writes its results to"
                + " holds such a letter, so Comet could not run. CometGUI keeps its project in this"
                + " folder and cannot move it: a search can run from a Windows account whose folder"
                + " name uses only letters this code page holds, or once Windows's language for"
                + " non-Unicode programs is set to one whose code page holds the letter.";
    }

    /**
     * The refusal of one spectrum folder, naming every spectrum file in it.
     *
     * @param numbers the files' positions, from 1, at least one
     * @param folder the folder's absolute path
     * @param characters the characters the code page cannot represent, at least one
     * @param codePage the code page's name
     * @return the message
     */
    static String spectrumFolderRefusal(
            List<Integer> numbers, String folder, Set<String> characters, String codePage) {
        return "The folder "
                + folder
                + " of spectrum "
                + (numbers.size() == 1 ? "file " : "files ")
                + numbered(numbers)
                + cannotRepresent(characters, codePage)
                + " Windows hands Comet a damaged path when a spectrum file's folder holds such a"
                + " letter, so Comet could not read the spectra. Choose a folder whose full path"
                + " has only letters this code page holds -- for example "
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

    /** " holds 'ł' (U+0142), which this Windows system's code page (windows-1252) cannot ..." */
    private static String cannotRepresent(Set<String> characters, String codePage) {
        return " holds "
                + CometParamsPathGuard.listed(characters)
                + ", which this Windows system's code page ("
                + codePage
                + ") cannot represent.";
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
