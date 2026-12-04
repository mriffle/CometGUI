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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.cometgui.params.comet.model.CometParameters;
import org.cometgui.params.comet.model.ParameterEntry;
import org.cometgui.params.comet.model.ParameterValue;
import org.cometgui.params.comet.schema.ValidatorId;

/**
 * On Windows, refuses a file Comet would be told to open through {@code comet.params} whose full
 * path holds anything but plain English letters, digits and ordinary punctuation (U+0000 to
 * U+007F).
 *
 * <h2>Why</h2>
 *
 * <p>The product writes {@code comet.params} as UTF-8, and Comet on Windows reads it in the
 * system's code page and opens the files it names through the narrow file functions: none of the
 * Windows Comet and Percolator binaries the product offers opts into UTF-8. Release run 7
 * (2026-12-02, {@code scripts/ci/release-platform-checks.sh} check 5b) measured it: with the
 * committed FASTA copied into a folder named {@code fasta-é} -- a letter code page 1252 holds --
 * and into {@code fasta-ł} -- one it does not -- Comet 2026.03.0 and 2026.02.2 each stopped with
 * "Error (2) - cannot read FASTA sequence database file", while the same file in {@code
 * fasta-ascii} searched. So the line drawn is plain ASCII, not "what the code page can hold".
 *
 * <p>The owner's answer of 2026-12-02 (option A, for this release) is to refuse such a run clearly
 * before Comet starts rather than let it fail inside Comet; a later release may give Comet the path
 * another way, which needs the pepXML, the converter and PDV measured first. The limitation is
 * recorded in the user documentation's known limitations.
 *
 * <h2>Which parameters</h2>
 *
 * <p>Every parameter the model's release metadata gives the validator {@code path} -- {@code
 * database_name} among them -- read from the metadata as the workflow's pre-run check reads it,
 * never listed here: in the bundled metadata {@code database_name}, {@code peff_obo}, {@code
 * compoundmods_file}, {@code spectral_library_name} and {@code protein_modslist_file} for Comet
 * 2026.03.0 and 2026.02.2. The model's value is what is judged, so the guard holds whichever way
 * the database then reaches Comet ({@code comet.params} or {@code -D}). An empty value names no
 * file and holds nothing to refuse.
 *
 * <h2>Where</h2>
 *
 * <p>Called by the workflow's pre-run check ({@code PreRunChecks}), which Run readiness, the run's
 * preparation and every attempt's {@code validate-configuration} step share; a refusal is one of
 * the check's problems, so the run is refused before a run directory exists. Whether the host is
 * Windows is the pre-run check's own {@code os.name} fact, passed in. On Linux and macOS nothing is
 * refused: their Comet reads the bytes the product wrote.
 *
 * <p>The command line is guarded separately, by the process service's narrow-command-line guard
 * ({@code org.cometgui.tools.process.NarrowCommandLineGuard}). The paths Comet writes into its
 * pepXML -- the project's runs folder and each spectrum file's folder and name -- are guarded on
 * Windows by {@link CometPepXmlPathGuard}, and the characters that break that file's XML on every
 * platform by {@link XmlPathCharacterGuard} (Phase 16 unit 10f).
 */
public final class CometParamsPathGuard {

    /** The folder the refusal offers as an example of a plain path. */
    public static final String EXAMPLE_FOLDER = "C:\\proteomics";

    /** The last character a plain path may hold: U+007F, the end of ASCII. */
    static final int LAST_PLAIN = 0x7F;

    private CometParamsPathGuard() {}

    /**
     * The parameters the guard judges: every parameter of the model whose metadata gives it the
     * validator {@code path}, in the model's order.
     *
     * @param model the parameters
     * @return their names
     */
    public static List<String> guarded(CometParameters model) {
        List<String> names = new ArrayList<>();
        for (ParameterEntry entry : model.entries()) {
            if (entry.definition().validators().contains(ValidatorId.PATH)) {
                names.add(entry.name());
            }
        }
        return names;
    }

    /**
     * The refusals for a search: one per guarded parameter whose value holds a character outside
     * plain ASCII, in the model's order; none off Windows.
     *
     * @param model the parameters
     * @param windows whether Comet runs on Windows
     * @return each refusal, plain and actionable; empty when nothing is refused
     */
    public static List<String> refusals(CometParameters model, boolean windows) {
        List<String> refusals = new ArrayList<>();
        if (windows) {
            for (ParameterEntry entry : model.entries()) {
                if (!entry.definition().validators().contains(ValidatorId.PATH)) {
                    continue;
                }
                String path = ((ParameterValue.Text) entry.value()).text();
                Set<String> characters = notPlain(path);
                if (!characters.isEmpty()) {
                    refusals.add(
                            refusal(
                                    entry.name(),
                                    entry.definition().displayName(),
                                    path,
                                    characters));
                }
            }
        }
        return refusals;
    }

    /**
     * The characters of a path outside plain ASCII, each once, in order of first appearance.
     *
     * @param path the path
     * @return the characters; empty when the path is plain
     */
    static Set<String> notPlain(String path) {
        Set<String> found = new LinkedHashSet<>();
        path.codePoints()
                .filter(codePoint -> codePoint > LAST_PLAIN)
                .forEach(codePoint -> found.add(new String(Character.toChars(codePoint))));
        return found;
    }

    /**
     * The refusal for one parameter.
     *
     * @param name the parameter's name
     * @param label its display name
     * @param path its value
     * @param characters the characters outside plain ASCII, at least one
     * @return the message
     */
    static String refusal(String name, String label, String path, Set<String> characters) {
        boolean one = characters.size() == 1;
        return name
                + " ("
                + label
                + ") = "
                + path
                + ": the file's full path holds "
                + listed(characters)
                + (one
                        ? ", which is not a plain English letter, digit or punctuation mark"
                        : ", which are not plain English letters, digits or punctuation marks")
                + ". On Windows, Comet cannot open a file whose folder or file name holds such a"
                + " character (one outside ASCII), so the search would fail. Move the file to a"
                + " folder whose full path has only plain English letters, digits and ordinary"
                + " punctuation -- for example "
                + EXAMPLE_FOLDER
                + " -- and choose it again.";
    }

    /**
     * The characters as {@code 'é' (U+00E9)}, joined by commas and a final "and".
     *
     * @param characters the characters, at least one
     * @return the list
     */
    static String listed(Set<String> characters) {
        List<String> each = new ArrayList<>();
        for (String character : characters) {
            each.add(
                    "'"
                            + character
                            + "' (U+"
                            + String.format(Locale.ROOT, "%04X", character.codePointAt(0))
                            + ")");
        }
        int last = each.size() - 1;
        if (last == 0) {
            return each.get(0);
        }
        return String.join(", ", each.subList(0, last)) + " and " + each.get(last);
    }
}
