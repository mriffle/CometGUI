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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.cometgui.domain.tools.HostPlatform;
import org.cometgui.domain.tools.LoaderDiagnostic;
import org.cometgui.domain.tools.ProbeFailureKind;
import org.cometgui.domain.tools.Rosetta2Detector;
import org.cometgui.domain.tools.Rosetta2Requirement;
import org.cometgui.domain.tools.Rosetta2Status;
import org.cometgui.domain.tools.ToolInstallState;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.install.probe.HostRuntimeVersions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * {@code D-004} at tool readiness: the Tool Manager's rows and its install on a Mac with Apple
 * silicon, with each of the Rosetta 2 check's three answers injected.
 *
 * <p>PRESENT leaves every row exactly as it was before the check existed. ABSENT and COULD NOT TELL
 * turn each x86-64 macOS Percolator into a row that cannot run here, carrying the words that say
 * how to install Rosetta 2, and refuse its install before anything is fetched. Percolator 3.09,
 * native on Apple silicon, is never affected, and off Apple silicon the check is never asked.
 */
class ManagedToolManagerRosetta2Test {

    private static final HostPlatform APPLE_SILICON = HostPlatform.fromId("macos-aarch64");

    private static final java.util.Set<ProbeFailureKind> ROSETTA_2_KINDS =
            java.util.EnumSet.of(
                    ProbeFailureKind.ROSETTA_2_ABSENT, ProbeFailureKind.ROSETTA_2_UNCONFIRMED);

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

    private ManagedToolManager manager(HostPlatform host, Rosetta2Detector detector)
            throws IOException {
        return ToolManagerHarness.at(temporary.resolve("cache"))
                .platform(host)
                .on(HostRuntimeVersions.unknown())
                .rosetta2(detector)
                .build()
                .manager();
    }

    private static ToolOffer percolator(List<ToolOffer> offers, String version) {
        return offers.stream()
                .filter(offer -> offer.tool() == ToolName.PERCOLATOR)
                .filter(offer -> offer.version().text().equals(version))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no Percolator " + version + " row"));
    }

    @Test
    @DisplayName("PRESENT: 3.07.1 and 3.06.5 are installable rows with no diagnostic, as before")
    void presentIsAsToday() throws IOException {
        Counting present = new Counting(Rosetta2Status.PRESENT);
        List<ToolOffer> offers = manager(APPLE_SILICON, present).offers();

        assertAll(
                () ->
                        assertEquals(
                                ToolInstallState.NOT_INSTALLED,
                                percolator(offers, "3.07.1").state()),
                () ->
                        assertEquals(
                                Optional.empty(), percolator(offers, "3.07.1").loaderDiagnostic()),
                () ->
                        assertEquals(
                                ToolInstallState.NOT_INSTALLED,
                                percolator(offers, "3.06.5").state()),
                () ->
                        assertEquals(
                                ToolInstallState.NOT_INSTALLED, percolator(offers, "3.09").state()),
                () -> assertEquals(2, present.asked.get(), "once per translated row, no more"));
    }

    @Test
    @DisplayName("ABSENT: each translated row cannot run here and says how to install Rosetta 2")
    void absentRowsSayWhy() throws IOException {
        List<ToolOffer> offers =
                manager(APPLE_SILICON, new Counting(Rosetta2Status.ABSENT)).offers();
        ToolOffer row = percolator(offers, "3.07.1");
        LoaderDiagnostic diagnostic = row.loaderDiagnostic().orElseThrow();

        assertAll(
                () -> assertEquals(ToolInstallState.HOST_REQUIREMENTS_NOT_MET, row.state()),
                () -> assertEquals(ProbeFailureKind.ROSETTA_2_ABSENT, diagnostic.kind()),
                () ->
                        assertTrue(
                                diagnostic
                                        .message()
                                        .startsWith(
                                                "This build cannot run on this host: "
                                                        + Rosetta2Requirement.explanation(
                                                                "percolator",
                                                                Rosetta2Status.ABSENT)),
                                diagnostic::message),
                () -> assertTrue(diagnostic.message().contains("Apple silicon")),
                () -> assertTrue(diagnostic.message().contains("softwareupdate --install-rosetta")),
                () ->
                        assertEquals(
                                ToolInstallState.HOST_REQUIREMENTS_NOT_MET,
                                percolator(offers, "3.06.5").state()),
                () ->
                        assertEquals(
                                ToolInstallState.NOT_INSTALLED,
                                percolator(offers, "3.09").state(),
                                "3.09 is native on Apple silicon and is not affected"));
    }

    @Test
    @DisplayName("COULD NOT TELL: the same rows cannot run here, with the words that say so")
    void undeterminedRowsSayWhy() throws IOException {
        List<ToolOffer> offers =
                manager(APPLE_SILICON, new Counting(Rosetta2Status.UNDETERMINED)).offers();
        ToolOffer row = percolator(offers, "3.07.1");

        assertAll(
                () -> assertEquals(ToolInstallState.HOST_REQUIREMENTS_NOT_MET, row.state()),
                () ->
                        assertEquals(
                                ProbeFailureKind.ROSETTA_2_UNCONFIRMED,
                                row.loaderDiagnostic().orElseThrow().kind()),
                () ->
                        assertTrue(
                                row.loaderDiagnostic()
                                        .orElseThrow()
                                        .message()
                                        .contains(
                                                "could not confirm that Rosetta 2 is installed")));
    }

    @Test
    @DisplayName("ABSENT: installing 3.07.1 is refused before anything is fetched, in the words")
    void absentInstallIsRefused() throws IOException {
        ManagedToolManager manager = manager(APPLE_SILICON, new Counting(Rosetta2Status.ABSENT));

        IllegalArgumentException refused =
                assertThrows(
                        IllegalArgumentException.class,
                        () ->
                                manager.install(
                                        ToolName.PERCOLATOR,
                                        ToolVersion.parse("3.07.1"),
                                        progress -> {
                                            throw new AssertionError(
                                                    "an install started: " + progress);
                                        }));

        assertTrue(
                refused.getMessage()
                        .contains(
                                Rosetta2Requirement.explanation(
                                        "percolator", Rosetta2Status.ABSENT)),
                refused::getMessage);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = {"linux-x86-64", "linux-aarch64", "windows-x86-64", "macos-x86-64"})
    @DisplayName("off Apple silicon the check is never asked, and no row carries its refusal")
    void neverAskedOffAppleSilicon(String platform) throws IOException {
        Counting absent = new Counting(Rosetta2Status.ABSENT);
        List<ToolOffer> offers = manager(HostPlatform.fromId(platform), absent).offers();

        assertAll(
                () -> assertEquals(0, absent.asked.get()),
                () ->
                        assertEquals(
                                List.of(),
                                offers.stream()
                                        .flatMap(offer -> offer.loaderDiagnostic().stream())
                                        .map(LoaderDiagnostic::kind)
                                        .filter(ROSETTA_2_KINDS::contains)
                                        .toList()));
    }
}
