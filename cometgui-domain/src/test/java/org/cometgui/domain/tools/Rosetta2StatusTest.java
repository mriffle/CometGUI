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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The answer of the documented Rosetta 2 check, read from its exit and its words.
 *
 * <p>The ABSENT text is {@code arch}'s report of {@code posix_spawn} failing with {@code EBADARCH},
 * whose words are {@code intro(2)}'s error 86. This project has never seen it on a Mac -- no hosted
 * runner can remove Rosetta 2 -- so the line below is built from Apple's documented error text and
 * the shape {@code arch} prints its errors in, not copied from an observation. Exit 0 is what the
 * macOS arm64 release runner gives.
 */
class Rosetta2StatusTest {

    /**
     * {@code arch: posix_spawnp: /usr/bin/true: Bad CPU type in executable} (documented, unseen).
     */
    private static final String BAD_CPU_LINE =
            "arch: posix_spawnp: /usr/bin/true: Bad CPU type in executable";

    @Test
    @DisplayName("the check is Apple's arch running the x86_64 slice of Apple's true, by path")
    void theCommandIsPinned() {
        assertEquals(
                List.of("/usr/bin/arch", "-x86_64", "/usr/bin/true"), Rosetta2Status.CHECK_COMMAND);
        assertEquals("Bad CPU type in executable", Rosetta2Status.BAD_CPU_TYPE);
    }

    @Test
    @DisplayName("exit 0 is PRESENT, whatever was printed")
    void exitZeroIsPresent() {
        assertEquals(Rosetta2Status.PRESENT, Rosetta2Status.fromCheck(0, List.of()));
        assertEquals(Rosetta2Status.PRESENT, Rosetta2Status.fromCheck(0, List.of(BAD_CPU_LINE)));
    }

    @Test
    @DisplayName("a non-zero exit naming a bad CPU type is ABSENT, on any line")
    void badCpuTypeIsAbsent() {
        assertEquals(Rosetta2Status.ABSENT, Rosetta2Status.fromCheck(1, List.of(BAD_CPU_LINE)));
        assertEquals(
                Rosetta2Status.ABSENT,
                Rosetta2Status.fromCheck(86, List.of("something else first", BAD_CPU_LINE)));
    }

    @Test
    @DisplayName("any other non-zero exit is UNDETERMINED, never PRESENT")
    void anythingElseIsUndetermined() {
        assertEquals(Rosetta2Status.UNDETERMINED, Rosetta2Status.fromCheck(1, List.of()));
        assertEquals(
                Rosetta2Status.UNDETERMINED,
                Rosetta2Status.fromCheck(
                        1,
                        List.of("arch: posix_spawnp: /usr/bin/true: No such file or directory")));
        assertEquals(
                Rosetta2Status.UNDETERMINED,
                Rosetta2Status.fromCheck(-1, List.of("bad cpu type in executable")));
    }

    @Test
    @DisplayName("a missing output list is refused, not read as no output")
    void nullOutputIsRefused() {
        assertThrows(NullPointerException.class, () -> Rosetta2Status.fromCheck(1, null));
    }
}
