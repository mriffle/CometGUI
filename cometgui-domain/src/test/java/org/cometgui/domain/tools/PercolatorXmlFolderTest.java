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

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tier 1's ruling of 2026-12-04 (10f's item 2) in words: a Percolator whose path holds {@code &} or
 * {@code <} is said, plainly and with the folder, the character and its U+ code, to leave Limelight
 * export unavailable; {@code "}, {@code >}, {@code '} and a plain path say nothing.
 */
class PercolatorXmlFolderTest {

    private static final String MIDDLE =
            ", which Percolator copies into its XML results file in a way that makes that file"
                    + " unreadable, so CometGUI cannot use it for Limelight. Searches still run;"
                    + " only the Limelight export is affected.";

    private static final String MANAGED =
            " That folder is where CometGUI keeps the tools it installs, inside your user account's"
                    + " application data folder, so its name follows from your home folder's"
                    + " name, and CometGUI has no setting to move it. To export to Limelight,"
                    + " register a Percolator kept in a folder whose path has no '&' or '<' (in"
                    + " the Percolator section), or use CometGUI from a user account whose home"
                    + " folder's name has neither.";

    private static final String LOCAL =
            " To export to Limelight, move this Percolator to a folder whose path has no '&' or"
                    + " '<', with a file name that has neither, and register it again.";

    /** The file-system root, so that no test names an absolute path of this machine. */
    private static final Path ROOT = Path.of("").toAbsolutePath().getRoot();

    private static String at(String relative) {
        return ROOT.resolve(relative).toString();
    }

    private static Optional<String> said(String relative, ToolOrigin origin) {
        return PercolatorXmlFolder.limelightUnavailable(
                "Percolator 3.07.1", ROOT.resolve(relative), origin);
    }

    @Test
    @DisplayName("'&' in the managed tools folder: the folder, the character, its code, and why")
    void managedAmpersand() {
        assertEquals(
                Optional.of(
                        "Limelight export is unavailable with Percolator 3.07.1: the folder"
                                + " "
                                + at("home/R&D/.local/share/cometgui/tools/percolator/3.07.1/bin")
                                + " holds '&' (U+0026)"
                                + MIDDLE
                                + MANAGED),
                said(
                        "home/R&D/.local/share/cometgui/tools/percolator/3.07.1/bin/percolator",
                        ToolOrigin.MANAGED));
    }

    @Test
    @DisplayName("'<' and both characters, each once, in order of first appearance")
    void lessThanAndBoth() {
        assertEquals(
                Optional.of(
                        "Limelight export is unavailable with Percolator 3.07.1: the folder"
                                + " "
                                + at("opt/a<b")
                                + " holds '<' (U+003C)"
                                + MIDDLE
                                + LOCAL),
                said("opt/a<b/percolator", ToolOrigin.LOCAL));
        assertEquals(
                Optional.of(
                        "Limelight export is unavailable with Percolator 3.07.1: the folder"
                                + " "
                                + at("opt/x<y&z<&/bin")
                                + " holds '<' (U+003C) and '&' (U+0026)"
                                + MIDDLE
                                + LOCAL),
                said("opt/x<y&z<&/bin/percolator", ToolOrigin.LOCAL));
    }

    @Test
    @DisplayName("a registered binary whose own file name holds '&' is said by its name and folder")
    void fileName() {
        assertEquals(
                Optional.of(
                        "Limelight export is unavailable with Percolator 3.07.1: its file name"
                                + " perc&olator (in "
                                + at("opt/tools")
                                + ") holds '&' (U+0026)"
                                + MIDDLE
                                + LOCAL),
                said("opt/tools/perc&olator", ToolOrigin.LOCAL));
    }

    @Test
    @DisplayName("'\"', '>', ''' and a plain path say nothing")
    void harmless() {
        for (String path :
                List.of(
                        "home/a\"b/percolator",
                        "home/a>b/perc>olator",
                        "home/o'brien/percolator",
                        "home/user/percolator")) {
            for (ToolOrigin origin : ToolOrigin.values()) {
                assertEquals(Optional.empty(), said(path, origin), path);
            }
        }
    }

    private static ToolOffer offer(ToolName tool, Optional<Path> installed) {
        return new ToolOffer(
                tool,
                ToolVersion.parse("3.07.1"),
                ToolOrigin.MANAGED,
                installed.isPresent() ? ToolInstallState.INSTALLED : ToolInstallState.NOT_INSTALLED,
                List.of(),
                List.of(),
                Optional.empty(),
                installed,
                OptionalLong.of(1000));
    }

    @Test
    @DisplayName(
            "an installed Percolator offer is judged by its installed path; another tool, or a"
                    + " build with no path, is not")
    void offers() {
        Path odd = ROOT.resolve("home/R&D/tools/percolator");
        assertEquals(
                said("home/R&D/tools/percolator", ToolOrigin.MANAGED),
                PercolatorXmlFolder.limelightUnavailable(
                        offer(ToolName.PERCOLATOR, Optional.of(odd))));
        assertEquals(
                Optional.empty(),
                PercolatorXmlFolder.limelightUnavailable(offer(ToolName.COMET, Optional.of(odd))));
        assertEquals(
                Optional.empty(),
                PercolatorXmlFolder.limelightUnavailable(
                        offer(ToolName.PERCOLATOR, Optional.empty())));
    }
}
