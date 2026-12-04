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

package org.cometgui.ui.viewmodel.params;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.cometgui.domain.tools.PercolatorXmlFolder;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.ui.testing.ToolOffers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tier 1's ruling of 2026-12-04 (10f's item 2) at Run readiness: the run's Percolator half whose
 * build lives in a folder holding {@code &} or {@code <} adds, after the preview, why the run will
 * have no Limelight export -- and blocks nothing.
 */
class RunLimelightNoticeTest {

    /** The file-system root, so that no test names an absolute path of this machine. */
    private static final Path ROOT = Path.of("").toAbsolutePath().getRoot();

    private static PercolatorRequest half(Path executable) {
        return new PercolatorRequest(
                Optional.of(ToolOffers.localPercolator(executable)),
                true,
                Optional.empty(),
                Optional.empty(),
                List.of("a reason the test gives so that the half need not be whole"),
                false);
    }

    @Test
    @DisplayName("'&' and '<' are said after a blank line; '>', ''' and a plain folder say nothing")
    void notice() {
        for (String folder : List.of("home/R&D/bin", "home/a<b/bin")) {
            Path executable = ROOT.resolve(folder).resolve("percolator");
            assertEquals(
                    "\n\n"
                            + PercolatorXmlFolder.limelightUnavailable(
                                            "Percolator 3.05", executable, ToolOrigin.LOCAL)
                                    .orElseThrow(),
                    RunViewModel.limelightNotice(half(executable)));
        }
        for (String folder : List.of("home/a>b/bin", "home/o'b/bin", "home/user/bin")) {
            assertEquals(
                    "",
                    RunViewModel.limelightNotice(half(ROOT.resolve(folder).resolve("percolator"))));
        }
        assertEquals("", RunViewModel.limelightNotice(PercolatorRequest.blocked(List.of("none"))));
    }
}
