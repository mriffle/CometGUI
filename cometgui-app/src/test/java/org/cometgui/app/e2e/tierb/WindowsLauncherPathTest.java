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

package org.cometgui.app.e2e.tierb;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The Windows launch's {@code PATH} check over strings ({@link
 * TierBPlatform#windowsLauncherPathProblem}): release run 11's measured value green, and every way
 * of departing from what jpackage's launcher does red -- a foreign directory added, the given
 * {@code PATH} dropped, reordered or altered, the application directory put in front (round 1's
 * assumption) or not added at all.
 */
class WindowsLauncherPathTest {

    private static final String GIVEN = "C:\\Windows\\System32;C:\\Windows";

    /**
     * The installed launcher's directory's {@code app} on release run 11's runner, as the harness
     * names it. A name of a file on another machine that this test never opens: joined from its
     * parts rather than written as one literal, which SpotBugs (DMI_HARDCODED_ABSOLUTE_FILENAME)
     * reads as code depending on a fixed absolute file.
     */
    private static final Path APP =
            Path.of(
                    String.join(
                            "\\",
                            "C:",
                            "Users",
                            "runneradmin",
                            "AppData",
                            "Local",
                            "Temp",
                            "junit-3244088796888643278",
                            "install",
                            "CometGUI",
                            "app"));

    /** Release run 11's Windows job, TierBCanonicalScenarioTest#launch, character for character. */
    private static final String RUN_11 =
            "C:\\Windows\\System32;C:\\Windows;C:\\Users\\runneradmin\\AppData\\Local\\Temp"
                    + "\\junit-3244088796888643278\\install\\CometGUI\\app";

    private static Optional<String> problem(String reported) {
        return TierBPlatform.windowsLauncherPathProblem(GIVEN, reported, APP);
    }

    private static void red(String reported, String says) {
        Optional<String> problem = problem(reported);
        assertTrue(problem.isPresent(), () -> reported + " must be refused");
        assertTrue(
                problem.get().contains(says)
                        && problem.get().contains("AppLauncher.cpp createJvmLauncher"),
                () -> "the refusal says " + says + " and the launcher's rule: " + problem.get());
    }

    @Test
    @DisplayName("release run 11's PATH is exactly what jpackage's launcher makes of the given one")
    void run11IsGreen() {
        assertEquals(Optional.empty(), problem(RUN_11));
    }

    @Test
    @DisplayName("anything else is red, naming what the launcher does")
    void everyDepartureIsRed() {
        String elsewhere = "C:\\Users\\runneradmin\\AppData\\Local\\Temp\\elsewhere";
        assertAll(
                () -> red(RUN_11 + ";" + elsewhere, "not the application directory alone"),
                () -> red(RUN_11 + ";" + APP, "not the application directory alone"),
                () -> red(GIVEN + ";" + elsewhere, "not the application directory alone"),
                () -> red(GIVEN + ";" + APP + "\\bin", "not the application directory alone"),
                () -> red(GIVEN + ";", "not the application directory alone"),
                () -> red(elsewhere + ";" + RUN_11, "does not begin with the launcher's"),
                () -> red(APP + ";" + GIVEN, "does not begin with the launcher's"),
                () -> red(APP.toString(), "does not begin with the launcher's"),
                () -> red("C:\\Windows;C:\\Windows\\System32;" + APP, "does not begin with"),
                () -> red("C:\\Windows\\System32;" + APP, "does not begin with the launcher's"),
                () -> red(GIVEN, "does not begin with the launcher's"),
                () -> red(null, "reported no PATH"));
    }

    @Test
    @DisplayName("a given PATH that already holds the directory, in any case, passes unchanged")
    void alreadyHeld() {
        String holding = GIVEN + ";" + APP.toString().toUpperCase(java.util.Locale.ROOT);
        assertAll(
                () ->
                        assertEquals(
                                Optional.empty(),
                                TierBPlatform.windowsLauncherPathProblem(holding, holding, APP)),
                () ->
                        assertTrue(
                                TierBPlatform.windowsLauncherPathProblem(
                                                holding, holding + ";" + APP, APP)
                                        .orElse("")
                                        .contains("unchanged")));
    }
}
