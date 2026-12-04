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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * Where a Tier B run works ({@link TierBPlatform#workDirectory}, {@link
 * TierBPlatform#temporaryRoot}; Phase 16 unit 10c round 2): the macOS branch's path logic, run here
 * with a directory reached through a symbolic link as macOS's {@code /var/folders} is reached
 * through {@code /var -> /private/var}. Release run 9 put the macOS work there and its launch step
 * went red.
 */
@EnabledOnOs(
        value = {OS.LINUX, OS.MAC},
        disabledReason = "a symbolic link needs no privilege here; on Windows it does")
class TierBPlatformTest {

    @TempDir private Path scratch;

    /** A real directory and a link to the directory holding it, as {@code /var/folders/x}. */
    private Path[] linkedAndReal() throws IOException {
        Path base = scratch.toRealPath();
        Path real = Files.createDirectories(base.resolve("private").resolve("var").resolve("x"));
        Path link = Files.createSymbolicLink(base.resolve("var"), real.getParent());
        return new Path[] {link.resolve("x"), real};
    }

    @Test
    @DisplayName("on macOS a work directory reached through a link is refused, naming both paths")
    void macosRefusesALinkedWorkDirectory() throws IOException {
        Path[] paths = linkedAndReal();
        AssertionError refused =
                assertThrows(
                        AssertionError.class,
                        () -> TierBPlatform.MACOS.workDirectory(paths[0]),
                        "a home under " + paths[0] + " has a second name, " + paths[1]);
        assertAll(
                () -> assertTrue(refused.getMessage().contains(paths[0] + " is " + paths[1])),
                () -> assertTrue(refused.getMessage().contains("RUNNER_TEMP")));
    }

    @Test
    @DisplayName("on macOS a work directory that is its own real path is that path")
    void macosAcceptsARealWorkDirectory() throws IOException {
        Path real = linkedAndReal()[1];
        assertEquals(real, TierBPlatform.MACOS.workDirectory(real));
    }

    @Test
    @DisplayName("on Linux and Windows the work directory is the real path, through a link or not")
    void elsewhereTheRealPath() throws IOException {
        Path[] paths = linkedAndReal();
        assertAll(
                () -> assertEquals(paths[1], TierBPlatform.LINUX.workDirectory(paths[0])),
                () -> assertEquals(paths[1], TierBPlatform.LINUX.workDirectory(paths[1])),
                () -> assertEquals(paths[1], TierBPlatform.WINDOWS.workDirectory(paths[0])));
    }

    @Test
    @DisplayName("the temporary root is RUNNER_TEMP on macOS only, and only when it is a directory")
    void temporaryRoot() throws IOException {
        Path real = linkedAndReal()[1];
        Map<String, String> runner = Map.of("RUNNER_TEMP", real.toString());
        Path file = Files.writeString(scratch.resolve("a-file"), "x");
        assertAll(
                () -> assertEquals(Optional.of(real), TierBPlatform.MACOS.temporaryRoot(runner)),
                () -> assertEquals(Optional.empty(), TierBPlatform.MACOS.temporaryRoot(Map.of())),
                () ->
                        assertEquals(
                                Optional.empty(),
                                TierBPlatform.MACOS.temporaryRoot(
                                        Map.of("RUNNER_TEMP", file.toString()))),
                () ->
                        assertEquals(
                                Optional.empty(),
                                TierBPlatform.MACOS.temporaryRoot(
                                        Map.of("RUNNER_TEMP", real.resolve("absent").toString()))),
                () -> assertEquals(Optional.empty(), TierBPlatform.LINUX.temporaryRoot(runner)),
                () -> assertEquals(Optional.empty(), TierBPlatform.WINDOWS.temporaryRoot(runner)));
    }
}
