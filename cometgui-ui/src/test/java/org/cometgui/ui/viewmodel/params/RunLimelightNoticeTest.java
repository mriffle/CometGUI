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

package org.cometgui.ui.viewmodel.params;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.ui.testing.LimelightFolderWords;
import org.cometgui.ui.testing.ToolOffers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tier 1's ruling of 2026-12-04 (10f's item 2) at Run readiness, by unit 10g round 2's rule: the
 * run's Percolator half adds, after the preview, why the run will have no Limelight export -- for a
 * managed build claiming {@code XML_OUTPUT}, unconfirmed, in a folder holding {@code &} or {@code
 * <}, the folder as the reason; for a registered build, only what is known; for a managed build
 * that claims no XML (3.09) in the same folder, or a plain folder, nothing -- and blocks nothing.
 */
class RunLimelightNoticeTest {

    /** The file-system root, so that no test names an absolute path of this machine. */
    private static final Path ROOT = Path.of("").toAbsolutePath().getRoot();

    private static PercolatorRequest half(ToolOffer build) {
        return new PercolatorRequest(
                Optional.of(build),
                true,
                Optional.empty(),
                Optional.empty(),
                List.of("a reason the test gives so that the half need not be whole"),
                false);
    }

    private static String notice(ToolOffer build) {
        return RunViewModel.limelightNotice(half(build));
    }

    @Test
    @DisplayName(
            "a managed build claiming XML in a folder holding '&' or '<' says the folder after a"
                    + " blank line; a 3.09 there, and a plain folder, say nothing")
    void managed() {
        for (char character : new char[] {'&', '<'}) {
            Path folder = ROOT.resolve("home/R" + character + "D/tools/bin");
            Path executable = folder.resolve("percolator");
            assertEquals(
                    "\n\n" + LimelightFolderWords.managed("3.07.1", folder, character),
                    notice(ToolOffers.managedPercolatorWithoutXml(executable, "3.07.1", true)));
            assertEquals(
                    "", notice(ToolOffers.managedPercolatorWithoutXml(executable, "3.09", false)));
        }
        assertEquals(
                "",
                notice(
                        ToolOffers.managedPercolatorWithoutXml(
                                ROOT.resolve("home/user/tools/bin/percolator"), "3.07.1", true)));
    }

    @Test
    @DisplayName(
            "a registered build: '&' and '<' say what is known after a blank line; '>', ''' and a"
                    + " plain folder say nothing")
    void registered() {
        for (char character : new char[] {'&', '<'}) {
            Path folder = ROOT.resolve("home/R" + character + "D/bin");
            assertEquals(
                    "\n\n" + LimelightFolderWords.registered("3.05", folder, character),
                    notice(ToolOffers.localPercolator(folder.resolve("percolator"))));
        }
        for (String folder : List.of("home/a>b/bin", "home/o'b/bin", "home/user/bin")) {
            assertEquals(
                    "",
                    notice(ToolOffers.localPercolator(ROOT.resolve(folder).resolve("percolator"))));
        }
        assertEquals("", RunViewModel.limelightNotice(PercolatorRequest.blocked(List.of("none"))));
    }
}
