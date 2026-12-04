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

package org.cometgui.params.percolator.resolution;

import static org.cometgui.params.percolator.resolution.Offers.NINE_WITHOUT_XML;
import static org.cometgui.params.percolator.resolution.Offers.observed;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import org.cometgui.domain.tools.PercolatorXmlFolder;
import org.cometgui.domain.tools.ToolInstallState;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.domain.tools.ToolVersion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tier 1's ruling of 2026-12-04 (10f's item 2) where the Percolator section says what Limelight
 * conversion can do: a Percolator whose path holds {@code &} or {@code <} -- its probe never
 * observed {@code XML_OUTPUT} -- makes the stage's explanation, and the selection reason when the
 * stage is switched on, say the folder and the character instead of only the missing capability.
 */
class FolderReasonWordsTest {

    /** The file-system root, so that no test names an absolute path of this machine. */
    private static final Path ROOT = Path.of("").toAbsolutePath().getRoot();

    private static final Set<DownstreamStage> LIMELIGHT =
            EnumSet.of(DownstreamStage.LIMELIGHT_CONVERSION);

    private static ToolOffer installedAt(Path executable) {
        return new ToolOffer(
                ToolName.PERCOLATOR,
                ToolVersion.parse("3.07.1"),
                ToolOrigin.MANAGED,
                ToolInstallState.INSTALLED,
                observed(NINE_WITHOUT_XML),
                List.of(),
                Optional.empty(),
                Optional.of(executable),
                OptionalLong.of(2_798_963L));
    }

    @Test
    @DisplayName(
            "'&' or '<' in the folder: the explanation and the selection reason carry the folder"
                    + " words, the generic sentence is not the reason")
    void folderSaid() {
        for (String folder : List.of("home/R&D/tools/bin", "home/a<b/tools/bin")) {
            ToolOffer offer = installedAt(ROOT.resolve(folder).resolve("percolator"));
            String words = PercolatorXmlFolder.limelightUnavailable(offer).orElseThrow();
            PercolatorResolution resolution = PercolatorResolver.resolve(List.of(offer), LIMELIGHT);
            String explanation =
                    resolution
                            .availability(DownstreamStage.LIMELIGHT_CONVERSION)
                            .explanation()
                            .orElseThrow();
            assertTrue(explanation.contains(" " + words), explanation);
            assertTrue(
                    resolution
                            .selectionReason()
                            .endsWith(
                                    " Limelight conversion is switched on but unavailable. "
                                            + words),
                    resolution::selectionReason);
            assertFalse(
                    resolution.selectionReason().contains("because no Percolator here"),
                    resolution::selectionReason);
        }
    }

    @Test
    @DisplayName("a plain folder, and '>' or ''' in it, keep today's words")
    void plainUnchanged() {
        for (String folder : List.of("home/user/tools/bin", "home/o'b>c/bin")) {
            ToolOffer offer = installedAt(ROOT.resolve(folder).resolve("percolator"));
            PercolatorResolution resolution = PercolatorResolver.resolve(List.of(offer), LIMELIGHT);
            assertFalse(
                    resolution
                            .availability(DownstreamStage.LIMELIGHT_CONVERSION)
                            .explanation()
                            .orElseThrow()
                            .contains("Limelight export is unavailable with"));
            assertTrue(
                    resolution
                            .selectionReason()
                            .endsWith(
                                    " Limelight conversion is switched on but unavailable, because"
                                            + " no Percolator here has been observed to have"
                                            + " XML_OUTPUT."),
                    resolution::selectionReason);
        }
    }
}
