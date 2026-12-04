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
 * holds a character measured to break the XML Percolator writes ({@code &} or {@code <}) -- and
 * names the folder as the cause only where it is the cause.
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
 * <h2>When it is said (unit 10g round 2)</h2>
 *
 * <p>Only for an installed Percolator whose probe did not observe {@code XML_OUTPUT} and whose path
 * holds {@code &} or {@code <} -- and then:
 *
 * <ul>
 *   <li>a <strong>managed</strong> build only when the manifest claims {@code XML_OUTPUT} for it on
 *       this platform and the probe did not confirm it -- the offer's {@link
 *       ToolOffer#unconfirmedClaims() unconfirmed claims} hold it ({@code R-TOOL-07}). That build
 *       would write XML anywhere else, so the folder is the reason, and the words say so. A build
 *       whose manifest claims no XML ({@code 3.09}, {@code 4.x}) writes none in any folder: moving
 *       it would change nothing, so nothing is said, and the product's own words for a build
 *       without XML stand;
 *   <li>a <strong>registered</strong> build, which nothing declares the capabilities of: CometGUI
 *       does not know whether the folder is the reason, so the words say only what is known -- that
 *       it was not seen writing its XML results file, and that its folder (or file name) holds the
 *       character, which makes that file unreadable for any Percolator that does write it.
 * </ul>
 *
 * <p>{@link #limelightUnavailable(ToolOffer)} is that one rule, and every place that says it -- the
 * Tool Manager row, the Percolator section, Run readiness, the warning before the Percolator stage
 * and the provenance reason -- calls it. {@link #BREAKING} is the one copy of the characters
 * measured to break text Percolator writes; the pre-run check's refusal of them in the runs folder
 * ({@code XmlPathCharacterGuard}) reads it from here.
 */
public final class PercolatorXmlFolder {

    /** What breaks a path Percolator writes unescaped as an element's text, measured. */
    public static final String BREAKING = "&<";

    private PercolatorXmlFolder() {}

    /**
     * Why Limelight export is unavailable with an installed Percolator offer, when its path is a
     * reason or may be one -- what the Tool Manager, the Percolator section, Run readiness and the
     * run itself say.
     *
     * @param offer the offer
     * @return the sentences; empty for another tool, a build with no installed path, a build whose
     *     probe observed {@code XML_OUTPUT}, a managed build whose manifest does not claim {@code
     *     XML_OUTPUT} unconfirmed, or a path that holds neither character
     */
    public static Optional<String> limelightUnavailable(ToolOffer offer) {
        if (offer.tool() != ToolName.PERCOLATOR
                || offer.installedPath().isEmpty()
                || xmlObserved(offer)) {
            return Optional.empty();
        }
        if (offer.origin() == ToolOrigin.MANAGED && !xmlClaimedUnconfirmed(offer)) {
            return Optional.empty();
        }
        return words(
                "Percolator " + offer.version().text(),
                offer.installedPath().get(),
                offer.origin());
    }

    /** Whether the probe observed {@code XML_OUTPUT}: then the path is no reason at all. */
    private static boolean xmlObserved(ToolOffer offer) {
        for (DeclaredCapability capability : offer.capabilities()) {
            if (capability.capability() == ToolCapability.XML_OUTPUT && capability.isObserved()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether the manifest claims {@code XML_OUTPUT} for the build and the probe did not find it.
     */
    private static boolean xmlClaimedUnconfirmed(ToolOffer offer) {
        for (DeclaredCapability claim : offer.unconfirmedClaims()) {
            if (claim.capability() == ToolCapability.XML_OUTPUT) {
                return true;
            }
        }
        return false;
    }

    /**
     * The words, for a build {@link #limelightUnavailable(ToolOffer)} has already judged: for a
     * managed build the folder as the reason; for a registered one only what is known.
     *
     * @param subject how the build is named, for example {@code "Percolator 3.07.1"}
     * @param executable the build's executable, absolute
     * @param origin whether CometGUI installed it or the user registered it
     * @return the sentences, plain and whole; empty when the path holds neither character
     */
    static Optional<String> words(String subject, Path executable, ToolOrigin origin) {
        Objects.requireNonNull(subject, "subject");
        Objects.requireNonNull(origin, "origin");
        Path absolute = executable.toAbsolutePath();
        String folder = String.valueOf(absolute.getParent());
        String name = String.valueOf(absolute.getFileName());
        Set<String> inFolder = found(folder);
        Set<String> inName = found(name);
        String what;
        Set<String> found;
        if (!inFolder.isEmpty()) {
            what = "folder " + folder;
            found = inFolder;
        } else if (!inName.isEmpty()) {
            what = "file name " + name + " (in " + folder + ")";
            found = inName;
        } else {
            return Optional.empty();
        }
        if (origin == ToolOrigin.MANAGED) {
            return Optional.of(
                    "Limelight export is unavailable with "
                            + subject
                            + ": "
                            + (inFolder.isEmpty() ? "its " : "the ")
                            + what
                            + " holds "
                            + listed(found)
                            + ", which Percolator copies into its XML results file in a way that"
                            + " makes that file unreadable, so CometGUI cannot use it for"
                            + " Limelight. Searches still run; only the Limelight export is"
                            + " affected. That folder is where CometGUI keeps the tools it"
                            + " installs, inside your user account's application data folder, so"
                            + " its name follows from your home folder's name, and CometGUI has no"
                            + " setting to move it. To export to Limelight, register a Percolator"
                            + " kept in a folder whose path has no '&' or '<' (in the Percolator"
                            + " section), or use CometGUI from a user account whose home folder's"
                            + " name has neither.");
        }
        return Optional.of(
                "Limelight export is unavailable with "
                        + subject
                        + ": when CometGUI checked this Percolator, it did not see it write its"
                        + " XML results file. Its "
                        + what
                        + " holds "
                        + listed(found)
                        + ", and any Percolator that does write that file copies its own"
                        + " path into it in a way that makes the file unreadable. Searches still"
                        + " run; only the Limelight export is affected. To export to Limelight,"
                        + " register a Percolator that writes its XML results file, kept in a"
                        + " folder whose path has no '&' or '<', with a file name that has"
                        + " neither.");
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
