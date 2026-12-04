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

package org.cometgui.ui.testing;

import java.nio.file.Path;

/**
 * The words {@code PercolatorXmlFolder} says (unit 10g), written out here as literals so the view
 * models' tests assert them whole without asking the production class what they are.
 */
public final class LimelightFolderWords {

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

    private LimelightFolderWords() {}

    /** "'&' (U+0026)" or "'<' (U+003C)". */
    private static String named(char character) {
        return switch (character) {
            case '&' -> "'&' (U+0026)";
            case '<' -> "'<' (U+003C)";
            default -> throw new IllegalArgumentException("not measured: " + character);
        };
    }

    /**
     * A managed build's words: the folder is the reason.
     *
     * @param version the release
     * @param folder the executable's folder
     * @param character the one character it holds
     * @return the sentences
     */
    public static String managed(String version, Path folder, char character) {
        return "Limelight export is unavailable with Percolator "
                + version
                + ": the folder "
                + folder
                + " holds "
                + named(character)
                + MANAGED_TAIL;
    }

    /**
     * A registered build's words: only what is known.
     *
     * @param version the release
     * @param folder the executable's folder
     * @param character the one character it holds
     * @return the sentences
     */
    public static String registered(String version, Path folder, char character) {
        return "Limelight export is unavailable with Percolator "
                + version
                + ": when CometGUI checked this Percolator, it did not see it write its XML"
                + " results file. Its folder "
                + folder
                + " holds "
                + named(character)
                + REGISTERED_TAIL;
    }
}
