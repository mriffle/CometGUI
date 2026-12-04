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

package org.cometgui.domain.tools;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Says plainly, never silently, that Limelight export is unavailable with a Percolator whose path
 * holds a character measured to break the XML Percolator writes: {@code &} or {@code <}.
 *
 * <h2>Why</h2>
 *
 * <p>Percolator 3.07.1 copies its whole command line, its own path first, into the text of its XML
 * output's {@code <command_line>} without the escaping XML needs (Phase 16 unit 10f's measurement,
 * {@code docs/developer/e2e_harness.rst}, "Which characters in a path break the XML Comet and
 * Percolator write"; {@code "}, {@code >} and {@code '} were read). So the capability probe's own
 * XML document is unreadable, the probe never observes {@code XML_OUTPUT}, the product never asks
 * that build for XML, and Limelight export is lost. For a managed build the folder is the managed
 * tools folder inside the user's application data folder, so a home folder whose name holds {@code
 * &} meets this on every run; a registered build in such a folder meets it by the same route (its
 * registration probes it the same way). Tier 1's ruling of 2026-12-04 (10f's item 2): at tool
 * readiness and before the Percolator stage, say so, naming the folder and the character. Nothing
 * is refused, repaired or moved, and the probe is not changed.
 *
 * <p>{@link #BREAKING} is the one copy of the characters measured to break text Percolator writes;
 * the pre-run check's refusal of them in the runs folder ({@code XmlPathCharacterGuard}) reads it
 * from here.
 */
public final class PercolatorXmlFolder {

    /** What breaks a path Percolator writes unescaped as an element's text, measured. */
    public static final String BREAKING = "&<";

    private PercolatorXmlFolder() {}

    /**
     * The same, for an installed Percolator offer -- what the Tool Manager and the Percolator
     * section show.
     *
     * @param offer the offer
     * @return the sentences; empty for another tool, a build with no installed path, or a path that
     *     holds neither character
     */
    public static Optional<String> limelightUnavailable(ToolOffer offer) {
        if (offer.tool() != ToolName.PERCOLATOR || offer.installedPath().isEmpty()) {
            return Optional.empty();
        }
        return limelightUnavailable(
                "Percolator " + offer.version().text(),
                offer.installedPath().get(),
                offer.origin());
    }

    /**
     * Why Limelight export is unavailable with this Percolator, when its path holds {@code &} or
     * {@code <}.
     *
     * @param subject how the build is named, for example {@code "Percolator 3.07.1"}
     * @param executable the build's executable, absolute
     * @param origin whether CometGUI installed it or the user registered it
     * @return the sentences, plain and whole; empty when the path holds neither character
     */
    public static Optional<String> limelightUnavailable(
            String subject, Path executable, ToolOrigin origin) {
        Objects.requireNonNull(subject, "subject");
        Objects.requireNonNull(origin, "origin");
        Path absolute = executable.toAbsolutePath();
        String folder = String.valueOf(absolute.getParent());
        String name = String.valueOf(absolute.getFileName());
        Set<String> inFolder = found(folder);
        Set<String> inName = found(name);
        String where;
        Set<String> found;
        if (!inFolder.isEmpty()) {
            where = "the folder " + folder + " holds ";
            found = inFolder;
        } else if (!inName.isEmpty()) {
            where = "its file name " + name + " (in " + folder + ") holds ";
            found = inName;
        } else {
            return Optional.empty();
        }
        String remedy =
                origin == ToolOrigin.MANAGED
                        ? " That folder is where CometGUI keeps the tools it installs, inside your"
                                + " user account's application data folder, so its name follows"
                                + " from your home folder's name, and CometGUI has no setting to"
                                + " move it. To export to Limelight, register a Percolator kept in"
                                + " a folder whose path has no '&' or '<' (in the Percolator"
                                + " section), or use CometGUI from a user account whose home"
                                + " folder's name has neither."
                        : " To export to Limelight, move this Percolator to a folder whose path"
                                + " has no '&' or '<', with a file name that has neither, and"
                                + " register it again.";
        return Optional.of(
                "Limelight export is unavailable with "
                        + subject
                        + ": "
                        + where
                        + listed(found)
                        + ", which Percolator copies into its XML results file in a way that"
                        + " makes that file unreadable, so CometGUI cannot use it for Limelight."
                        + " Searches still run; only the Limelight export is affected."
                        + remedy);
    }

    /**
     * The characters of a text among {@link #BREAKING}, each once, in order of first appearance.
     *
     * @param text the text
     * @return the characters found; empty when none is
     */
    static Set<String> found(String text) {
        Set<String> found = new LinkedHashSet<>();
        text.codePoints()
                .filter(codePoint -> BREAKING.indexOf(codePoint) >= 0)
                .forEach(codePoint -> found.add(new String(Character.toChars(codePoint))));
        return found;
    }

    /** "'&' (U+0026)", or "'&' (U+0026) and '<' (U+003C)". */
    private static String listed(Set<String> characters) {
        List<String> each = new ArrayList<>();
        for (String character : characters) {
            each.add(
                    "'"
                            + character
                            + "' (U+"
                            + String.format(Locale.ROOT, "%04X", character.codePointAt(0))
                            + ")");
        }
        return String.join(" and ", each);
    }
}
