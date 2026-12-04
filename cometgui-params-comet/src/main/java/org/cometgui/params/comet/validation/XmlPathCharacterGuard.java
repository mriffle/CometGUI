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

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.cometgui.domain.tools.PercolatorXmlFolder;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.params.comet.model.CometParameters;
import org.cometgui.params.comet.model.ParameterEntry;
import org.cometgui.params.comet.model.ParameterValue;
import org.cometgui.params.comet.schema.ValidatorId;

/**
 * On every platform, refuses the characters measured to break the XML Comet and Percolator write a
 * path into without escaping it, in exactly the paths measured to be written so: {@code &} and
 * {@code <} wherever such a path is written, and {@code "} where it is written inside an
 * attribute's quotes.
 *
 * <h2>Why</h2>
 *
 * <p>Tier 1's ruling of 2026-12-04: a character in a path that makes a tool's XML unreadable to the
 * product or to the Limelight converter is refused, plainly, before that tool starts -- but only a
 * character measured to break it, in a path measured to carry it. The measurement (Phase 16 unit
 * 10f, {@code docs/developer/e2e_harness.rst}, "Which characters in a path break the XML Comet and
 * Percolator write") put each of {@code & < > " '} in a folder name and in a spectrum file's name,
 * ran Comet 2026.03.0 and 2026.02.2 and Percolator 3.07.1 as the product runs them, and read every
 * document with the product's readers, the JDK's parser and the pinned converter itself; every
 * reader agreed in every case. {@code >} and {@code '} broke nothing and are never refused.
 *
 * <h2>Which paths</h2>
 *
 * <p>Comet, before every search ({@link #cometRefusals}), {@code &}, {@code <} and {@code "}:
 *
 * <ul>
 *   <li>each spectrum file's own name: Comet writes the {@code -N} name derived from it in every
 *       {@code spectrum_query/@spectrum} unescaped, both releases;
 *   <li>every parameter the release metadata gives the validator {@code path} that is set -- {@code
 *       database_name} among them, or, in an index mode, the index Comet is given with {@code -D}
 *       in its place: Comet echoes every parameter's value into a {@code <parameter value>}
 *       unescaped ({@code CometWritePepXML.cpp} line 303, v2026.03.0; measured with {@code
 *       database_name} by {@code comet.params} and by {@code -D}, and {@code peff_obo});
 *   <li>with a Comet release before 2026.03.0 only, the project's runs folder and each spectrum
 *       file's folder: 2026.02.2 writes them in {@code summary_xml}, {@code search_summary} and
 *       {@code msms_run_summary} unescaped, while 2026.03.0 escapes them (its lines 126-133).
 * </ul>
 *
 * <p>Percolator, only when its command will write XML ({@link #percolatorRefusals}), {@code &} and
 * {@code <}: it copies its whole command line into the text of {@code <command_line>} unescaped, so
 * the project's runs folder (every file of the run lies under it) and Percolator's own path. A
 * spectrum file name, which Percolator writes in {@code psm_id} attributes, is not judged again
 * there: Comet's refusal stops it first for a search, and a rerun's PSMs come from a search whose
 * pepXML was read. With Percolator in a folder holding {@code &} or {@code <} the product's own
 * capability probe does not observe {@code XML_OUTPUT}, so for the managed tools folder that check
 * is not where a user meets it: {@link PercolatorXmlFolder} says it instead, at tool readiness and
 * before the stage (for a managed build only when its manifest claims {@code XML_OUTPUT}), and
 * holds the one copy of {@link #IN_TEXT}'s characters.
 *
 * <h2>Where</h2>
 *
 * <p>Called by the workflow's pre-run check ({@code PreRunChecks}), which Run readiness, the run's
 * preparation and every attempt's {@code validate-configuration} step share, and by its Percolator
 * half, which a compatible-version rerun shares too; a refusal is one of the check's problems, so
 * the run is refused before a run directory exists.
 */
public final class XmlPathCharacterGuard {

    /** What breaks a path written unescaped inside an attribute's double quotes. */
    static final String IN_ATTRIBUTE = "&<\"";

    /** What breaks a path written unescaped as an element's text. */
    static final String IN_TEXT = PercolatorXmlFolder.BREAKING;

    /** The first Comet release measured to escape the paths in its pepXML's header. */
    static final ToolVersion ESCAPES_HEADER_PATHS = ToolVersion.parse("2026.03.0");

    /** The parameter naming the database. */
    static final String DATABASE = "database_name";

    static final String INTO_PEPXML =
            " writes it into its results file (the pepXML) without the escaping XML needs, so the"
                    + " results could not be read and the search would fail after Comet.";

    private static final String PERCOLATOR =
            " Percolator writes it into its XML output without the escaping XML needs, so that"
                    + " output, which the Limelight conversion reads, could not be read.";

    private XmlPathCharacterGuard() {}

    /**
     * The refusals before Comet: each set {@code path} parameter's in the model's order (the index
     * in {@code database_name}'s place when one is searched), then, before 2026.03.0, the runs
     * folder's and each spectrum folder's, then each spectrum file name's.
     *
     * @param model the parameters
     * @param searchedIndex the index Comet is given with {@code -D} in an index mode, or empty
     * @param runsDirectory the project's runs folder
     * @param spectra the spectrum files, in order
     * @return each refusal, plain and actionable; empty when nothing is refused
     */
    public static List<String> cometRefusals(
            CometParameters model,
            Optional<Path> searchedIndex,
            Path runsDirectory,
            List<Path> spectra) {
        List<String> refusals = new ArrayList<>();
        for (ParameterEntry entry : model.entries()) {
            if (!entry.definition().validators().contains(ValidatorId.PATH)) {
                continue;
            }
            String path = ((ParameterValue.Text) entry.value()).text();
            String what = entry.name() + " (" + entry.definition().displayName() + ") = " + path;
            String action = " Rename the folder or the file so that its path does not hold ";
            String end = ", and choose it again.";
            if (DATABASE.equals(entry.name()) && searchedIndex.isPresent()) {
                path = searchedIndex.get().toAbsolutePath().toString();
                what = "The index Comet would search, " + path + ",";
                action =
                        " The index is kept in the project's folder and named after the FASTA."
                                + " CometGUI cannot move the project, so if its folder holds it, a"
                                + " search without an index mode, which gives Comet the FASTA"
                                + " itself, still works; if the FASTA's name holds it, rename the"
                                + " FASTA without ";
                end = " and choose it again.";
            }
            Set<String> found = found(path, IN_ATTRIBUTE);
            if (!found.isEmpty()) {
                refusals.add(
                        what + held(found) + " Comet" + INTO_PEPXML + action + them(found) + end);
            }
        }
        boolean header = model.version().compareTo(ESCAPES_HEADER_PATHS) < 0;
        if (header) {
            String runs = runsDirectory.toAbsolutePath().toString();
            Set<String> found = found(runs, IN_ATTRIBUTE);
            if (!found.isEmpty()) {
                refusals.add(
                        "The project's runs folder "
                                + runs
                                + held(found)
                                + " Comet "
                                + model.version().text()
                                + INTO_PEPXML
                                + " CometGUI keeps its project in this folder and cannot move it;"
                                + " Comet "
                                + ESCAPES_HEADER_PATHS.text()
                                + " and later escape this folder's path, so choose one of them"
                                + " for this search.");
            }
        }
        Map<String, List<Integer>> folders = new LinkedHashMap<>();
        List<String> names = new ArrayList<>();
        for (int index = 0; index < spectra.size(); index++) {
            Path spectrum = spectra.get(index).toAbsolutePath();
            String folder = String.valueOf(spectrum.getParent());
            folders.computeIfAbsent(folder, key -> new ArrayList<>()).add(index + 1);
            String name = String.valueOf(spectrum.getFileName());
            Set<String> found = found(name, IN_ATTRIBUTE);
            if (!found.isEmpty()) {
                names.add(
                        "The name of spectrum file "
                                + (index + 1)
                                + ", "
                                + name
                                + " (in "
                                + folder
                                + "),"
                                + held(found)
                                + " Comet"
                                + INTO_PEPXML
                                + " Rename the file without "
                                + them(found)
                                + " and choose it again.");
            }
        }
        if (header) {
            for (Map.Entry<String, List<Integer>> folder : folders.entrySet()) {
                Set<String> found = found(folder.getKey(), IN_ATTRIBUTE);
                if (!found.isEmpty()) {
                    refusals.add(
                            "The folder "
                                    + folder.getKey()
                                    + " of spectrum "
                                    + (folder.getValue().size() == 1 ? "file " : "files ")
                                    + CometPepXmlPathGuard.numbered(folder.getValue())
                                    + held(found)
                                    + " Comet "
                                    + model.version().text()
                                    + INTO_PEPXML
                                    + " Move the spectrum files to a folder whose path does not"
                                    + " hold "
                                    + them(found)
                                    + ", and choose them again.");
                }
            }
        }
        refusals.addAll(names);
        return refusals;
    }

    /**
     * The refusals before a Percolator that will write XML: the runs folder's, then the
     * executable's. The caller asks only when the run's Percolator command writes XML.
     *
     * @param runsDirectory the project's runs folder
     * @param executable the Percolator executable
     * @return each refusal, plain and actionable; empty when nothing is refused
     */
    public static List<String> percolatorRefusals(Path runsDirectory, Path executable) {
        List<String> refusals = new ArrayList<>();
        String runs = runsDirectory.toAbsolutePath().toString();
        Set<String> inRuns = found(runs, IN_TEXT);
        if (!inRuns.isEmpty()) {
            refusals.add(
                    "The project's runs folder "
                            + runs
                            + held(inRuns)
                            + PERCOLATOR
                            + " CometGUI keeps its project in this folder and cannot move it, so"
                            + " a Limelight export cannot be made from it; the search and"
                            + " Percolator's results can, with the Limelight export turned"
                            + " off.");
        }
        String exe = executable.toAbsolutePath().toString();
        Set<String> inExe = found(exe, IN_TEXT);
        if (!inExe.isEmpty()) {
            refusals.add(
                    "The Percolator executable "
                            + exe
                            + held(inExe)
                            + PERCOLATOR
                            + " Choose a Percolator whose path does not hold "
                            + them(inExe)
                            + ".");
        }
        return refusals;
    }

    /**
     * The characters of a path among those given, each once, in order of first appearance.
     *
     * @param path the path
     * @param breaking the characters that break where the path is written
     * @return the characters found; empty when none is
     */
    static Set<String> found(String path, String breaking) {
        Set<String> found = new LinkedHashSet<>();
        path.codePoints()
                .filter(codePoint -> breaking.indexOf(codePoint) >= 0)
                .forEach(codePoint -> found.add(new String(Character.toChars(codePoint))));
        return found;
    }

    /** "it" for one character, "them" for several. */
    private static String them(Set<String> characters) {
        return characters.size() == 1 ? "it" : "them";
    }

    /** " holds '&' (U+0026), a character XML gives a meaning of its own." */
    static String held(Set<String> characters) {
        return " holds "
                + CometParamsPathGuard.listed(characters)
                + (characters.size() == 1
                        ? ", a character XML gives a meaning of its own."
                        : ", characters XML gives a meaning of their own.");
    }
}
