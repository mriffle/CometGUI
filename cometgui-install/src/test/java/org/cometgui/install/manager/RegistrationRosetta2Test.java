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

package org.cometgui.install.manager;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicInteger;
import org.cometgui.domain.tools.HostPlatform;
import org.cometgui.domain.tools.Rosetta2Detector;
import org.cometgui.domain.tools.Rosetta2Status;
import org.cometgui.domain.tools.ToolInstallState;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.domain.tools.ToolRegistrationException;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.install.probe.HostRuntimeVersions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * {@code D-004} at registration: on a Mac with Apple silicon, a local binary that is a thin x86-64
 * Mach-O file is checked for Rosetta 2 before its registration probe runs it.
 *
 * <p>Without a PRESENT answer the registration is refused in {@code Rosetta2Requirement}'s words
 * and the registrar -- the probe that would run the file -- is never called. PRESENT registers it
 * exactly as before the check existed. Off Apple silicon, and for an arm64 file on it, the check is
 * never consulted. The path is shared by every tool that registers, so Comet is graded as well as
 * Percolator. The registrar here is a counting stand-in: what is graded is whether it is reached,
 * not what a real probe makes of the bytes.
 */
class RegistrationRosetta2Test {

    private static final HostPlatform APPLE_SILICON = HostPlatform.fromId("macos-aarch64");

    /**
     * {@code MH_MAGIC_64} and {@code CPU_TYPE_X86_64}, little-endian, as the 3.07.1 file begins.
     */
    private static final byte[] X86_64 = {
        (byte) 0xcf, (byte) 0xfa, (byte) 0xed, (byte) 0xfe, 0x07, 0x00, 0x00, 0x01
    };

    /** {@code MH_MAGIC_64} and {@code CPU_TYPE_ARM64}. */
    private static final byte[] ARM64 = {
        (byte) 0xcf, (byte) 0xfa, (byte) 0xed, (byte) 0xfe, 0x0c, 0x00, 0x00, 0x01
    };

    private static final String RUNS_UNDER_ROSETTA_2 =
            " is built for Intel (x86-64) Macs, so on this Mac with Apple silicon it runs only"
                    + " under Apple's Rosetta 2, and ";

    private static final String HOW_TO_INSTALL =
            " To install Rosetta 2, open Terminal and run: softwareupdate --install-rosetta (it"
                    + " may ask you to agree to Apple's licence and for your password).";

    @TempDir private Path temporary;

    /** Answers as told and counts how often it was asked. */
    private static final class Counting implements Rosetta2Detector {

        private final Rosetta2Status answer;
        private final AtomicInteger asked = new AtomicInteger();

        Counting(Rosetta2Status answer) {
            this.answer = answer;
        }

        @Override
        public Rosetta2Status detect() {
            asked.incrementAndGet();
            return answer;
        }
    }

    /** Stands in for a tool's registration probe: counts the files it was handed. */
    private static final class CountingRegistrar implements LocalBinaryRegistrar {

        private final ToolName tool;
        private final AtomicInteger probed = new AtomicInteger();

        CountingRegistrar(ToolName tool) {
            this.tool = tool;
        }

        @Override
        public ToolOffer register(Path executable) {
            probed.incrementAndGet();
            return new ToolOffer(
                    tool,
                    ToolVersion.parse(tool == ToolName.COMET ? "2026.01.1" : "3.07.1"),
                    ToolOrigin.LOCAL,
                    ToolInstallState.INSTALLED,
                    List.of(),
                    List.of(),
                    Optional.empty(),
                    Optional.of(executable),
                    OptionalLong.empty());
        }
    }

    private final CountingRegistrar percolator = new CountingRegistrar(ToolName.PERCOLATOR);

    private final CountingRegistrar comet = new CountingRegistrar(ToolName.COMET);

    private ManagedToolManager manager(HostPlatform host, Rosetta2Detector detector)
            throws IOException {
        return ToolManagerHarness.at(temporary.resolve("cache"))
                .platform(host)
                .on(HostRuntimeVersions.unknown())
                .rosetta2(detector)
                .registeringAll(Map.of(ToolName.PERCOLATOR, percolator, ToolName.COMET, comet))
                .build()
                .manager();
    }

    private Path file(String name, byte[] header) throws IOException {
        return Files.write(temporary.resolve(name), header);
    }

    @Test
    @DisplayName("ABSENT: refused in the words, before the file is run, and no row is kept")
    void absentIsRefusedWithTheWords() throws IOException {
        Counting absent = new Counting(Rosetta2Status.ABSENT);
        ManagedToolManager manager = manager(APPLE_SILICON, absent);
        Path binary = file("percolator", X86_64);

        ToolRegistrationException refused =
                assertThrows(
                        ToolRegistrationException.class,
                        () -> manager.registerLocalBinary(ToolName.PERCOLATOR, binary));

        assertAll(
                () ->
                        assertEquals(
                                "The file at "
                                        + binary
                                        + RUNS_UNDER_ROSETTA_2
                                        + "Rosetta 2 is not installed."
                                        + HOW_TO_INSTALL,
                                refused.getMessage()),
                () -> assertEquals(0, percolator.probed.get(), "the file was never run"),
                () -> assertEquals(1, absent.asked.get()));
        assertEquals(
                List.of(),
                manager.offers().stream()
                        .filter(offer -> offer.origin() == ToolOrigin.LOCAL)
                        .toList());
    }

    @Test
    @DisplayName("COULD NOT TELL: refused, saying what could not be checked and how to install")
    void couldNotTellIsRefusedWithItsWords() throws IOException {
        Counting undetermined = new Counting(Rosetta2Status.UNDETERMINED);
        ManagedToolManager manager = manager(APPLE_SILICON, undetermined);
        Path binary = file("percolator", X86_64);

        ToolRegistrationException refused =
                assertThrows(
                        ToolRegistrationException.class,
                        () -> manager.registerLocalBinary(ToolName.PERCOLATOR, binary));

        assertAll(
                () ->
                        assertEquals(
                                "The file at "
                                        + binary
                                        + RUNS_UNDER_ROSETTA_2
                                        + "CometGUI could not confirm that Rosetta 2 is"
                                        + " installed: its check, running /usr/bin/arch -x86_64"
                                        + " /usr/bin/true, gave no clear answer."
                                        + HOW_TO_INSTALL,
                                refused.getMessage()),
                () -> assertEquals(0, percolator.probed.get(), "the file was never run"),
                () -> assertEquals(1, undetermined.asked.get()));
    }

    @Test
    @DisplayName("the path is every tool's: an x86-64 Comet without Rosetta 2 is refused too")
    void cometSharesThePath() throws IOException {
        Counting absent = new Counting(Rosetta2Status.ABSENT);
        ManagedToolManager manager = manager(APPLE_SILICON, absent);
        Path binary = file("comet.exe", X86_64);

        ToolRegistrationException refused =
                assertThrows(
                        ToolRegistrationException.class,
                        () -> manager.registerLocalBinary(ToolName.COMET, binary));

        assertAll(
                () ->
                        assertEquals(
                                "The file at "
                                        + binary
                                        + RUNS_UNDER_ROSETTA_2
                                        + "Rosetta 2 is not installed."
                                        + HOW_TO_INSTALL,
                                refused.getMessage()),
                () -> assertEquals(0, comet.probed.get()),
                () -> assertEquals(1, absent.asked.get()));
    }

    @Test
    @DisplayName("PRESENT: registered exactly as before, once checked")
    void presentRegistersAsToday() throws IOException, ToolRegistrationException {
        Counting present = new Counting(Rosetta2Status.PRESENT);
        ManagedToolManager manager = manager(APPLE_SILICON, present);
        Path binary = file("percolator", X86_64);

        ToolOffer registered = manager.registerLocalBinary(ToolName.PERCOLATOR, binary);

        assertAll(
                () -> assertEquals(Optional.of(binary), registered.installedPath()),
                () -> assertEquals(1, percolator.probed.get()),
                () -> assertEquals(1, present.asked.get()));
    }

    @Test
    @DisplayName("on Apple silicon an arm64 file is registered without asking")
    void nativeFileIsNotChecked() throws IOException, ToolRegistrationException {
        Counting absent = new Counting(Rosetta2Status.ABSENT);
        ManagedToolManager manager = manager(APPLE_SILICON, absent);

        ToolOffer registered =
                manager.registerLocalBinary(ToolName.PERCOLATOR, file("percolator", ARM64));

        assertAll(
                () -> assertSame(ToolOrigin.LOCAL, registered.origin()),
                () -> assertEquals(1, percolator.probed.get()),
                () -> assertEquals(0, absent.asked.get()));
    }

    @Test
    @DisplayName("on Apple silicon a file that cannot be read is left to the registrar's words")
    void unreadableFileIsTheRegistrars() throws IOException, ToolRegistrationException {
        Counting absent = new Counting(Rosetta2Status.ABSENT);
        ManagedToolManager manager = manager(APPLE_SILICON, absent);

        manager.registerLocalBinary(ToolName.PERCOLATOR, temporary.resolve("not-there"));

        assertAll(
                () -> assertEquals(1, percolator.probed.get()),
                () -> assertEquals(0, absent.asked.get()));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = {"linux-x86-64", "linux-aarch64", "windows-x86-64", "macos-x86-64"})
    @DisplayName("off Apple silicon an x86-64 Mach-O file is registered without asking")
    void offAppleSiliconNothingIsAsked(String host) throws IOException, ToolRegistrationException {
        Counting absent = new Counting(Rosetta2Status.ABSENT);
        ManagedToolManager manager = manager(HostPlatform.fromId(host), absent);

        manager.registerLocalBinary(ToolName.PERCOLATOR, file("percolator", X86_64));
        manager.registerLocalBinary(ToolName.COMET, file("comet.exe", X86_64));

        assertAll(
                () -> assertEquals(1, percolator.probed.get()),
                () -> assertEquals(1, comet.probed.get()),
                () -> assertEquals(0, absent.asked.get()));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @EnumSource(Rosetta2Status.class)
    @DisplayName("each answer is asked afresh at every registration, never kept")
    void askedEveryTime(Rosetta2Status answer) throws IOException {
        Counting detector = new Counting(answer);
        ManagedToolManager manager = manager(APPLE_SILICON, detector);
        Path binary = file("percolator", X86_64);

        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                manager.registerLocalBinary(ToolName.PERCOLATOR, binary);
            } catch (ToolRegistrationException refused) {
                assertNotEquals(
                        Rosetta2Status.PRESENT,
                        answer,
                        "only a non-PRESENT answer refuses: " + refused.getMessage());
            }
        }

        assertAll(
                () -> assertEquals(2, detector.asked.get()),
                () ->
                        assertEquals(
                                answer == Rosetta2Status.PRESENT ? 2 : 0, percolator.probed.get()));
    }
}
