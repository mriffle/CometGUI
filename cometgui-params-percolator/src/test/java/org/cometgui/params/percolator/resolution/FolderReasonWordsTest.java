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

package org.cometgui.params.percolator.resolution;

import static org.cometgui.params.percolator.resolution.Offers.NINE_WITHOUT_XML;
import static org.cometgui.params.percolator.resolution.Offers.observed;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import org.cometgui.domain.tools.ToolCapability;
import org.cometgui.domain.tools.ToolInstallState;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.domain.tools.ToolVersion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tier 1's ruling of 2026-12-04 (10f's item 2) where the Percolator section says what Limelight
 * conversion can do, by unit 10g round 2's rule: a managed Percolator whose manifest claims {@code
 * XML_OUTPUT}, unconfirmed by its probe, in a folder holding {@code &} or {@code <} makes the
 * stage's explanation, and the selection reason when the stage is switched on, say the folder and
 * the character instead of only the missing capability; a managed build that claims no XML (3.09)
 * in the same folder, and a plain folder, keep today's words; a registered build says only what is
 * known. Values asserted whole.
 */
class FolderReasonWordsTest {

    /** The file-system root, so that no test names an absolute path of this machine. */
    private static final Path ROOT = Path.of("").toAbsolutePath().getRoot();

    private static final Set<DownstreamStage> LIMELIGHT =
            EnumSet.of(DownstreamStage.LIMELIGHT_CONVERSION);

    private static final String UNAVAILABLE =
            "Limelight conversion is unavailable: no Percolator that can be used on this computer"
                    + " has been observed to have XML_OUTPUT, and the Limelight converter reads the"
                    + " Percolator XML that XML_OUTPUT writes.";

    private static final String MANAGED_TAIL =
            ", which Percolator copies into its XML results file in a way that makes that file"
                    + " unreadable, so CometGUI cannot use it for Limelight. Searches still run;"
                    + " only the Limelight export is affected. That folder is where CometGUI keeps"
                    + " the tools it installs, inside your user account's application data folder,"
                    + " so its name follows from your home folder's name, and CometGUI has no"
                    + " setting to move it. To export to Limelight, register a Percolator kept in"
                    + " a folder whose path has no '&' or '<' (in the Percolator section), or use"
                    + " CometGUI from a user account whose home folder's name has neither.";

    private static final String REGISTERED_TAIL =
            ", and any Percolator that does write that file copies its own path into it in a way"
                    + " that makes the file unreadable. Searches still run; only the Limelight"
                    + " export is affected. To export to Limelight, register a Percolator that"
                    + " writes its XML results file, kept in a folder whose path has no '&' or"
                    + " '<', with a file name that has neither.";

    /**
     * An installed Percolator whose probe found the nine capabilities without XML.
     *
     * @param claimsXml whether the manifest claims XML_OUTPUT and XML_DECOY_OUTPUT for it, the
     *     probe not confirming them (3.07.1), or claims nothing (3.09)
     */
    private static ToolOffer installedAt(
            Path executable, String version, ToolOrigin origin, boolean claimsXml) {
        return new ToolOffer(
                ToolName.PERCOLATOR,
                ToolVersion.parse(version),
                origin,
                ToolInstallState.INSTALLED,
                observed(NINE_WITHOUT_XML),
                List.of(),
                Optional.empty(),
                Optional.of(executable),
                origin == ToolOrigin.MANAGED ? OptionalLong.of(2_798_963L) : OptionalLong.empty(),
                claimsXml
                        ? observed(
                                List.of(ToolCapability.XML_OUTPUT, ToolCapability.XML_DECOY_OUTPUT))
                        : List.of());
    }

    private static String explanation(PercolatorResolution resolution) {
        return resolution
                .availability(DownstreamStage.LIMELIGHT_CONVERSION)
                .explanation()
                .orElseThrow();
    }

    private static void sayNothing(ToolOffer offer, String newest) {
        PercolatorResolution resolution = PercolatorResolver.resolve(List.of(offer), LIMELIGHT);
        assertEquals(UNAVAILABLE, explanation(resolution));
        assertEquals(
                newest
                        + " is the newest Percolator that can be used on this computer. Limelight"
                        + " conversion is switched on but unavailable, because no Percolator here"
                        + " has been observed to have XML_OUTPUT.",
                resolution.selectionReason());
    }

    @Test
    @DisplayName(
            "a managed build claiming XML_OUTPUT, unconfirmed, in a folder holding '&' or '<': the"
                    + " explanation and the selection reason carry the folder words in place of"
                    + " the generic sentence")
    void folderSaid() {
        for (String character : List.of("&", "<")) {
            Path folder = ROOT.resolve("home/R" + character + "D/tools/bin");
            ToolOffer offer =
                    installedAt(folder.resolve("percolator"), "3.07.1", ToolOrigin.MANAGED, true);
            String words =
                    "Limelight export is unavailable with Percolator 3.07.1: the folder "
                            + folder
                            + " holds '"
                            + character
                            + "' (U+00"
                            + ("&".equals(character) ? "26" : "3C")
                            + ")"
                            + MANAGED_TAIL;
            PercolatorResolution resolution = PercolatorResolver.resolve(List.of(offer), LIMELIGHT);
            assertEquals(UNAVAILABLE + " " + words, explanation(resolution));
            assertEquals(
                    "Percolator 3.07.1 is the newest Percolator that can be used on this"
                            + " computer. Limelight conversion is switched on but unavailable. "
                            + words,
                    resolution.selectionReason());
        }
    }

    @Test
    @DisplayName(
            "a managed build that claims no XML (3.09) in a folder holding '&' or '<' keeps today's"
                    + " words: the folder is not why it writes none")
    void noXmlClaimedUnchanged() {
        for (String folder : List.of("home/R&D/tools/bin", "home/a<b/tools/bin")) {
            sayNothing(
                    installedAt(
                            ROOT.resolve(folder).resolve("percolator"),
                            "3.09",
                            ToolOrigin.MANAGED,
                            false),
                    "Percolator 3.09");
        }
    }

    @Test
    @DisplayName("a registered build in a folder holding '<': only what is known")
    void registeredSaysWhatIsKnown() {
        Path folder = ROOT.resolve("opt/a<b");
        ToolOffer offer =
                installedAt(folder.resolve("percolator"), "3.05", ToolOrigin.LOCAL, false);
        String words =
                "Limelight export is unavailable with Percolator 3.05: when CometGUI checked this"
                        + " Percolator, it did not see it write its XML results file. Its folder "
                        + folder
                        + " holds '<' (U+003C)"
                        + REGISTERED_TAIL;
        PercolatorResolution resolution = PercolatorResolver.resolve(List.of(offer), LIMELIGHT);
        assertEquals(UNAVAILABLE + " " + words, explanation(resolution));
        assertEquals(
                "Percolator 3.05 (registered local binary) is the newest Percolator that can be"
                        + " used on this computer. Limelight conversion is switched on but"
                        + " unavailable. "
                        + words,
                resolution.selectionReason());
    }

    @Test
    @DisplayName("a plain folder, and '>' or ''' in it, keep today's words")
    void plainUnchanged() {
        for (String folder : List.of("home/user/tools/bin", "home/o'b>c/bin")) {
            sayNothing(
                    installedAt(
                            ROOT.resolve(folder).resolve("percolator"),
                            "3.07.1",
                            ToolOrigin.MANAGED,
                            true),
                    "Percolator 3.07.1");
        }
    }
}
