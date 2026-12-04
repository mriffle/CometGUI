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

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.cometgui.domain.tools.ArtefactExecutability;
import org.cometgui.domain.tools.HostPlatform;
import org.cometgui.domain.tools.LoaderDiagnostic;
import org.cometgui.domain.tools.ProbeFailureKind;
import org.cometgui.domain.tools.Rosetta2Requirement;
import org.cometgui.domain.tools.Rosetta2Status;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.install.registry.ArtefactManifest;
import org.cometgui.install.registry.ArtefactRecord;
import org.cometgui.install.registry.ArtefactSelection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * {@code D-004} at the offered-set gate: on Apple silicon the shipped manifest's x86-64 macOS
 * Percolators are offered only once Rosetta 2 is confirmed installed, and the refusal says how to
 * install it -- checked before the binary is run, which is what the loadability check would do.
 */
class ProbeGatedOffersRosetta2Test {

    private static final HostPlatform APPLE_SILICON = HostPlatform.fromId("macos-aarch64");

    private static final java.util.Set<ProbeFailureKind> ROSETTA_2_KINDS =
            java.util.EnumSet.of(
                    ProbeFailureKind.ROSETTA_2_ABSENT, ProbeFailureKind.ROSETTA_2_UNCONFIRMED);

    /** Counts the binaries the gate would run. */
    private static final class CountingLoadability implements ProbeGatedOffers.LoadabilityCheck {

        private final List<String> ran = new ArrayList<>();

        @Override
        public Optional<LoaderDiagnostic> refusalFor(ArtefactRecord record) {
            ran.add(record.describe());
            return Optional.empty();
        }
    }

    private static ProbeGatedOffers gate(
            ArtefactManifest manifest,
            HostPlatform host,
            Rosetta2Status answer,
            AtomicInteger asked) {
        HostRuntimeVersions versions = HostRuntimeVersions.unknown();
        return new ProbeGatedOffers(
                versions,
                new LoaderOutputClassifier(host, versions),
                new ManifestAlternatives(manifest, host, versions)::forArtefact,
                new Rosetta2Requirement(
                        host,
                        () -> {
                            asked.incrementAndGet();
                            return answer;
                        }));
    }

    private static List<String> describe(List<ArtefactRecord> records) {
        return records.stream().map(ArtefactRecord::describe).toList();
    }

    @Test
    @DisplayName("the shipped manifest's Apple silicon Percolators: 3.09 native, two translated")
    void theShippedRowsAreWhatTheseTestsAssume() throws IOException {
        List<String> rows = new ArrayList<>();
        for (ArtefactSelection selection :
                ProbeRecords.shipped().select(APPLE_SILICON, ToolName.PERCOLATOR)) {
            rows.add(selection.artefact().describe() + " " + selection.executability());
        }
        assertEquals(
                List.of(
                        "percolator 3.06.5 macos-x86-64 TRANSLATED_ROSETTA_2",
                        "percolator 3.07.1 macos-x86-64 TRANSLATED_ROSETTA_2",
                        "percolator 3.09 macos-aarch64 NATIVE"),
                rows.stream().sorted().toList());
    }

    @Test
    @DisplayName("PRESENT: every Percolator is offered and run, exactly as before the check")
    void presentOffersAsToday() throws IOException {
        ArtefactManifest manifest = ProbeRecords.shipped();
        AtomicInteger asked = new AtomicInteger();
        CountingLoadability loadability = new CountingLoadability();

        ProbeGatedOffers.Decision decision =
                gate(manifest, APPLE_SILICON, Rosetta2Status.PRESENT, asked)
                        .decide(manifest.select(APPLE_SILICON, ToolName.PERCOLATOR), loadability);

        assertAll(
                () -> assertEquals(List.of(), decision.refused()),
                () -> assertEquals(3, decision.offered().size()),
                () -> assertEquals(3, loadability.ran.size(), "each binary is still run"),
                () -> assertEquals(2, asked.get(), "asked once per translated build, and only"));
    }

    @Test
    @DisplayName("ABSENT: the two translated builds are refused unrun, in the words; 3.09 is not")
    void absentRefusesTheTranslatedBuilds() throws IOException {
        ArtefactManifest manifest = ProbeRecords.shipped();
        AtomicInteger asked = new AtomicInteger();
        CountingLoadability loadability = new CountingLoadability();

        ProbeGatedOffers.Decision decision =
                gate(manifest, APPLE_SILICON, Rosetta2Status.ABSENT, asked)
                        .decide(manifest.select(APPLE_SILICON, ToolName.PERCOLATOR), loadability);

        List<ProbeGatedOffers.Refusal> refused = decision.refused();
        assertAll(
                () ->
                        assertEquals(
                                List.of("percolator 3.09 macos-aarch64"),
                                describe(decision.offered())),
                () ->
                        assertEquals(
                                List.of("percolator 3.09 macos-aarch64"),
                                loadability.ran,
                                "a build refused for want of Rosetta 2 is never run"),
                () -> assertEquals(2, refused.size()),
                () ->
                        assertEquals(
                                ProbeFailureKind.ROSETTA_2_ABSENT,
                                refused.get(0).diagnostic().kind()),
                () ->
                        assertEquals(
                                "This build cannot run on this host: percolator is built for Intel"
                                        + " (x86-64) Macs, so on this Mac with Apple silicon it"
                                        + " runs only under Apple's Rosetta 2, and Rosetta 2 is not"
                                        + " installed. To install Rosetta 2, open Terminal and"
                                        + " run: softwareupdate --install-rosetta (it may ask you"
                                        + " to agree to Apple's licence and for your password)."
                                        + " Required: Rosetta 2. Available on this host: not"
                                        + " installed. Alternatives: "
                                        + String.join(
                                                "; ",
                                                new ManifestAlternatives(
                                                                manifest,
                                                                APPLE_SILICON,
                                                                HostRuntimeVersions.unknown())
                                                        .forArtefact(refused.get(0).artefact()))
                                        + ".",
                                refused.get(0).diagnostic().message()));
    }

    @Test
    @DisplayName("COULD NOT TELL: refused too, never taken as present, and it says so")
    void undeterminedRefusesWithItsOwnWords() throws IOException {
        ArtefactManifest manifest = ProbeRecords.shipped();
        AtomicInteger asked = new AtomicInteger();

        ProbeGatedOffers.Decision decision =
                gate(manifest, APPLE_SILICON, Rosetta2Status.UNDETERMINED, asked)
                        .decide(
                                manifest.select(APPLE_SILICON, ToolName.PERCOLATOR),
                                new CountingLoadability());

        LoaderDiagnostic diagnostic = decision.refused().get(0).diagnostic();
        assertAll(
                () -> assertEquals(2, decision.refused().size()),
                () -> assertEquals(ProbeFailureKind.ROSETTA_2_UNCONFIRMED, diagnostic.kind()),
                () -> assertEquals(Optional.of("not confirmed"), diagnostic.availableVersion()),
                () ->
                        assertEquals(
                                true,
                                diagnostic
                                        .message()
                                        .contains(
                                                Rosetta2Requirement.explanation(
                                                        "percolator",
                                                        Rosetta2Status.UNDETERMINED))));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = {"linux-x86-64", "linux-aarch64", "windows-x86-64", "macos-x86-64"})
    @DisplayName("off Apple silicon the check is never consulted, even when it would say ABSENT")
    void neverConsultedOffAppleSilicon(String platform) throws IOException {
        ArtefactManifest manifest = ProbeRecords.shipped();
        HostPlatform host = HostPlatform.fromId(platform);
        AtomicInteger asked = new AtomicInteger();
        List<ArtefactSelection> rows = new ArrayList<>();
        for (ToolName tool : ToolName.values()) {
            rows.addAll(manifest.select(host, tool));
        }

        ProbeGatedOffers.Decision decision =
                gate(manifest, host, Rosetta2Status.ABSENT, asked)
                        .decide(rows, new CountingLoadability());

        assertAll(
                () -> assertEquals(0, asked.get()),
                () ->
                        assertEquals(
                                List.of(),
                                decision.refused().stream()
                                        .map(refusal -> refusal.diagnostic().kind())
                                        .filter(ROSETTA_2_KINDS::contains)
                                        .toList()),
                () ->
                        assertEquals(
                                List.of(),
                                rows.stream()
                                        .filter(
                                                row ->
                                                        row.executability()
                                                                == ArtefactExecutability
                                                                        .TRANSLATED_ROSETTA_2)
                                        .toList(),
                                "no row is translated off Apple silicon"));
    }

    @Test
    @DisplayName("on Apple silicon a native build alone never consults the check")
    void nativeOnAppleSiliconIsNotChecked() throws IOException {
        ArtefactManifest manifest = ProbeRecords.shipped();
        AtomicInteger asked = new AtomicInteger();
        List<ArtefactSelection> nativeRows = new ArrayList<>();
        for (ToolName tool : ToolName.values()) {
            for (ArtefactSelection row : manifest.select(APPLE_SILICON, tool)) {
                if (row.executability() == ArtefactExecutability.NATIVE) {
                    nativeRows.add(row);
                }
            }
        }

        ProbeGatedOffers.Decision decision =
                gate(manifest, APPLE_SILICON, Rosetta2Status.ABSENT, asked)
                        .decide(nativeRows, new CountingLoadability());

        assertAll(
                () -> assertEquals(0, asked.get()),
                () -> assertEquals(nativeRows.size(), decision.offered().size()),
                () -> assertEquals(true, nativeRows.size() >= 3, "Comet, Percolator 3.09, PDV..."));
    }
}
