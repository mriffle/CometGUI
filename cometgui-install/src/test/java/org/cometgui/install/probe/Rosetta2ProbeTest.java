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

package org.cometgui.install.probe;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.cometgui.domain.ports.ProcessRunner;
import org.cometgui.domain.ports.ToolCommand;
import org.cometgui.domain.tools.Rosetta2Status;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The real Rosetta 2 detector over a scripted process runner: the command it runs, and each of the
 * three answers from the exits and words the documented check gives.
 *
 * <p>Exit 0 is what the macOS arm64 release runner gives (it has Rosetta 2). The ABSENT words are
 * Apple's documented {@code EBADARCH} text in the shape {@code arch} prints errors -- never seen by
 * this project, which has no Mac without Rosetta 2. A start failure and a hang cannot be made on
 * demand by a real binary, which is why this is a scripted runner.
 */
class Rosetta2ProbeTest {

    private static final Duration SHORT = Duration.ofMillis(200);

    @Test
    @DisplayName("it runs Apple's arch on Apple's true, by absolute path, with nothing inherited")
    void theCommandIsTheDocumentedOne() {
        List<ToolCommand> started = new ArrayList<>();
        ProcessRunner recording =
                (command, listener) -> {
                    started.add(command);
                    return FakeRunner.emitting(List.of(), List.of(), 0).start(command, listener);
                };

        assertEquals(Rosetta2Status.PRESENT, new Rosetta2Probe(recording, SHORT).detect());
        assertEquals(
                List.of(
                        new ToolCommand(
                                List.of("/usr/bin/arch", "-x86_64", "/usr/bin/true"),
                                Rosetta2Probe.WORKING_DIRECTORY,
                                Map.of())),
                started);
        assertEquals("bin", String.valueOf(Rosetta2Probe.WORKING_DIRECTORY.getFileName()));
    }

    @Test
    @DisplayName("exit 0: PRESENT")
    void exitZeroIsPresent() {
        assertEquals(
                Rosetta2Status.PRESENT,
                new Rosetta2Probe(FakeRunner.emitting(List.of(), List.of(), 0), SHORT).detect());
    }

    @Test
    @DisplayName("a bad CPU type on standard error, exit 1: ABSENT")
    void badCpuTypeIsAbsent() {
        assertEquals(
                Rosetta2Status.ABSENT,
                new Rosetta2Probe(
                                FakeRunner.emitting(
                                        List.of(
                                                "arch: posix_spawnp: /usr/bin/true: Bad CPU type"
                                                        + " in executable"),
                                        List.of(),
                                        1),
                                SHORT)
                        .detect());
    }

    @Test
    @DisplayName("the same words on standard output are read too")
    void standardOutputIsRead() {
        assertEquals(
                Rosetta2Status.ABSENT,
                new Rosetta2Probe(
                                FakeRunner.emitting(
                                        List.of(), List.of("Bad CPU type in executable"), 1),
                                SHORT)
                        .detect());
    }

    @Test
    @DisplayName("another failure, exit 1: COULD NOT TELL")
    void otherFailureIsUndetermined() {
        assertEquals(
                Rosetta2Status.UNDETERMINED,
                new Rosetta2Probe(
                                FakeRunner.emitting(
                                        List.of(
                                                "arch: posix_spawnp: /usr/bin/true: Operation not"
                                                        + " permitted"),
                                        List.of(),
                                        1),
                                SHORT)
                        .detect());
    }

    @Test
    @DisplayName("a command that would not start: COULD NOT TELL")
    void notStartedIsUndetermined() {
        assertEquals(
                Rosetta2Status.UNDETERMINED,
                new Rosetta2Probe(
                                FakeRunner.failingWith(
                                        new IOException(
                                                "Cannot run program \"/usr/bin/arch\": error=2, No"
                                                        + " such file or directory")),
                                SHORT)
                        .detect());
    }

    @Test
    @DisplayName("a command that never finishes: cancelled, and COULD NOT TELL")
    void aHangIsCancelledAndUndetermined() {
        FakeRunner.NeverEnding hanging = new FakeRunner.NeverEnding(false, false);

        Rosetta2Status answer = new Rosetta2Probe(hanging, SHORT).detect();

        assertAll(
                () -> assertEquals(Rosetta2Status.UNDETERMINED, answer),
                () -> assertTrue(hanging.wasCancelled(), "the check was cancelled"));
    }

    @Test
    @DisplayName("an interrupted wait: COULD NOT TELL, and the interrupt is kept")
    void anInterruptIsUndetermined() {
        FakeRunner.NeverEnding interrupting = new FakeRunner.NeverEnding(false, true);
        try {
            assertEquals(
                    Rosetta2Status.UNDETERMINED,
                    new Rosetta2Probe(interrupting, Duration.ofMinutes(5)).detect());
            assertTrue(Thread.currentThread().isInterrupted(), "the interrupt is restored");
        } finally {
            Thread.interrupted();
        }
        assertFalse(Thread.currentThread().isInterrupted());
    }

    @Test
    @DisplayName("a missing runner or timeout, and a timeout that is not positive, are refused")
    void badArgumentsAreRefused() {
        ProcessRunner runner = FakeRunner.emitting(List.of(), List.of(), 0);
        assertAll(
                () ->
                        assertThrows(
                                NullPointerException.class, () -> new Rosetta2Probe(null, SHORT)),
                () ->
                        assertThrows(
                                NullPointerException.class, () -> new Rosetta2Probe(runner, null)),
                () ->
                        assertThrows(
                                IllegalArgumentException.class,
                                () -> new Rosetta2Probe(runner, Duration.ZERO)),
                () ->
                        assertThrows(
                                IllegalArgumentException.class,
                                () -> new Rosetta2Probe(runner, Duration.ofMillis(-1))));
    }
}
