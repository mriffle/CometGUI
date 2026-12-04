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

package org.cometgui.app.e2e.scenario;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import org.cometgui.app.e2e.scenario.ShippedManifest.Artefact;
import org.cometgui.app.e2e.scenario.ShippedManifest.Claim;
import org.cometgui.app.testing.RealSearch;
import org.cometgui.domain.tools.ArtefactExecutability;
import org.cometgui.domain.tools.CapabilityEvidence;
import org.cometgui.domain.tools.DeclaredCapability;
import org.cometgui.domain.tools.HostPlatform;
import org.cometgui.domain.tools.ToolCapability;
import org.cometgui.domain.tools.ToolInstallState;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.install.registry.ArtefactManifest;
import org.cometgui.install.registry.ArtefactManifestReader;
import org.cometgui.install.registry.ArtefactRecord;
import org.cometgui.install.registry.ArtefactSelection;
import org.cometgui.params.percolator.resolution.DownstreamStage;
import org.cometgui.params.percolator.resolution.PercolatorResolver;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The canonical scenario's expectation of the default Percolator, held to the product's own code on
 * every platform the manifest names (PHASE-16 unit 10c round 3b).
 *
 * <p>Release run 11 (2026-12-03) went red on macOS at step 15 with "no Percolator record for
 * macos/aarch64 claims XML_OUTPUT": the scenario looked only at records for the host's own
 * platform, while the product offers a macOS x86-64 build on Apple silicon, under Rosetta 2 ({@code
 * D-004}; the specification's platform table). The scenario now asks the product's {@link
 * ArtefactExecutability} which records the host runs; this test holds what it derives -- the build
 * it installs, the newer builds the product passes over, and the sentence step 9 reads -- to the
 * product's {@link ArtefactManifest#select} and {@link PercolatorResolver#resolve} over the shipped
 * manifest, so the two cannot drift apart.
 */
class PercolatorDefaultRuleTest {

    private static final List<String> PLATFORMS =
            List.of(
                    "linux/x86-64",
                    "linux/aarch64",
                    "macos/x86-64",
                    "macos/aarch64",
                    "windows/x86-64");

    private static ShippedManifest scenario;

    private static ArtefactManifest product;

    @BeforeAll
    static void read() throws IOException {
        Path file = RealSearch.repositoryRoot().resolve("manifests/tools.json");
        scenario = ShippedManifest.read(file);
        product = ArtefactManifestReader.readFrom(file);
    }

    private static HostPlatform host(String platform) {
        return HostPlatform.fromId(platform.replace('/', '-'));
    }

    /** What the product offers of Percolator on a host, in its offer order. */
    private static List<ArtefactSelection> offered(String platform) {
        return product.select(host(platform), ToolName.PERCOLATOR);
    }

    /** The product's newest offered build whose record claims XML_OUTPUT, if any. */
    private static Optional<ArtefactSelection> productDefault(String platform) {
        return offered(platform).stream()
                .filter(
                        selection ->
                                selection.artefact().capabilities().stream()
                                        .anyMatch(
                                                declared ->
                                                        declared.capability()
                                                                == ToolCapability.XML_OUTPUT))
                .findFirst();
    }

    @Test
    @DisplayName("the build the scenario installs is the product's newest XML-claiming offer")
    void theInstalledBuildIsTheProducts() {
        List<org.junit.jupiter.api.function.Executable> checks = new ArrayList<>();
        for (String platform : PLATFORMS) {
            Optional<ArtefactSelection> wanted = productDefault(platform);
            checks.add(
                    () -> {
                        if (wanted.isEmpty()) {
                            assertThrows(
                                    AssertionError.class,
                                    () -> scenario.newestXmlCapablePercolator(platform),
                                    platform + ": the product offers no XML-claiming Percolator");
                            return;
                        }
                        Artefact chosen = scenario.newestXmlCapablePercolator(platform);
                        ArtefactRecord record = wanted.get().artefact();
                        assertEquals(
                                record.version().text()
                                        + " "
                                        + record.platform().id()
                                        + " "
                                        + record.url()
                                        + " "
                                        + wanted.get().executability(),
                                chosen.version()
                                        + " "
                                        + chosen.os()
                                        + "-"
                                        + chosen.arch()
                                        + " "
                                        + chosen.url()
                                        + " "
                                        + ShippedManifest.executability(platform, chosen),
                                platform);
                    });
        }
        assertAll(checks);
    }

    @Test
    @DisplayName("on Apple silicon it is 3.07.1's x86-64 build under Rosetta 2; elsewhere native")
    void whatEachPlatformInstalls() {
        assertAll(
                () -> assertEquals("3.07.1 linux-x86-64 NATIVE", described("linux/x86-64")),
                () -> assertEquals("3.07.1 macos-x86-64 NATIVE", described("macos/x86-64")),
                () ->
                        assertEquals(
                                "3.07.1 macos-x86-64 TRANSLATED_ROSETTA_2",
                                described("macos/aarch64")),
                () -> assertEquals("3.07.1 windows-x86-64 NATIVE", described("windows/x86-64")),
                () ->
                        assertEquals(
                                List.of(), scenario.newerPercolatorsThan("3.07.1", "linux/x86-64")),
                () ->
                        assertEquals(
                                List.of("3.09"),
                                scenario.newerPercolatorsThan("3.07.1", "macos/aarch64")),
                () ->
                        assertEquals(
                                List.of("3.09"),
                                scenario.newerPercolatorsThan("3.07.1", "windows/x86-64")));
    }

    private static String described(String platform) {
        Artefact chosen = scenario.newestXmlCapablePercolator(platform);
        return chosen.version()
                + " "
                + chosen.os()
                + "-"
                + chosen.arch()
                + " "
                + ShippedManifest.executability(platform, chosen);
    }

    @Test
    @DisplayName(
            "of two XML-claiming records of one version, the native one, as the product orders")
    void nativeBeforeTranslated() {
        Artefact translated = percolator("3.07.1", "macos", "x86-64", "translated");
        Artefact nativeBuild = percolator("3.07.1", "macos", "aarch64", "native");
        Artefact older = percolator("3.06.5", "macos", "aarch64", "older");
        assertAll(
                () ->
                        assertEquals(
                                "native",
                                new ShippedManifest(List.of(translated, nativeBuild, older))
                                        .newestXmlCapablePercolator("macos/aarch64")
                                        .url()),
                () ->
                        assertEquals(
                                "native",
                                new ShippedManifest(List.of(nativeBuild, translated, older))
                                        .newestXmlCapablePercolator("macos/aarch64")
                                        .url()));
    }

    private static Artefact percolator(String version, String os, String arch, String url) {
        return new Artefact(
                "percolator",
                version,
                os,
                arch,
                "ZIP",
                url,
                1L,
                "",
                "",
                List.of(),
                List.of(new Claim(ShippedManifest.XML_OUTPUT, "inferred-from-artefact-bytes")));
    }

    @Test
    @DisplayName("step 9's reason is the product resolver's, over the shipped manifest's offers")
    void stepNineReadsWhatTheResolverSays() {
        List<org.junit.jupiter.api.function.Executable> checks = new ArrayList<>();
        for (String platform : PLATFORMS) {
            Optional<ArtefactSelection> wanted = productDefault(platform);
            if (wanted.isEmpty()) {
                continue;
            }
            ArtefactRecord installed = wanted.get().artefact();
            List<ToolOffer> offers = new ArrayList<>();
            for (ArtefactSelection selection : offered(platform)) {
                offers.add(offer(selection.artefact(), selection.artefact().equals(installed)));
            }
            String version = installed.version().text();
            checks.add(
                    () ->
                            assertEquals(
                                    PercolatorResolver.resolve(
                                                    offers,
                                                    EnumSet.of(
                                                            DownstreamStage.LIMELIGHT_CONVERSION))
                                            .selectionReason(),
                                    CanonicalScenario.percolatorReason(
                                            version,
                                            scenario.newerPercolatorsThan(version, platform)),
                                    platform));
        }
        assertAll(checks);
    }

    /**
     * The Tool Manager's offer of a record once step 15 is done: the installed build with every
     * capability its record claims observed by execution (what step 15 asserts), every other one
     * not installed with its record's own claims.
     */
    private static ToolOffer offer(ArtefactRecord record, boolean installed) {
        List<DeclaredCapability> capabilities = new ArrayList<>();
        for (DeclaredCapability declared : record.capabilities()) {
            capabilities.add(
                    installed
                            ? new DeclaredCapability(
                                    declared.capability(),
                                    CapabilityEvidence.OBSERVED_BY_EXECUTION,
                                    "observed by step 15's probe")
                            : declared);
        }
        return new ToolOffer(
                ToolName.PERCOLATOR,
                record.version(),
                ToolOrigin.MANAGED,
                installed ? ToolInstallState.INSTALLED : ToolInstallState.NOT_INSTALLED,
                capabilities,
                List.of(),
                Optional.empty(),
                installed
                        ? Optional.of(
                                RealSearch.repositoryRoot()
                                        .toAbsolutePath()
                                        .resolve("percolator-installed"))
                        : Optional.empty(),
                OptionalLong.of(record.sizeBytes()),
                List.of(),
                Optional.empty(),
                Optional.empty());
    }
}
