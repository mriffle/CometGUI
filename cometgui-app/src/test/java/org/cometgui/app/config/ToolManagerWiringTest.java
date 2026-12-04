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

package org.cometgui.app.config;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.cometgui.app.testing.ArtefactMirror;
import org.cometgui.app.testing.FakeEnvironment;
import org.cometgui.domain.platform.GlibcVersion;
import org.cometgui.domain.ports.EnvironmentReader;
import org.cometgui.domain.ports.ProcessListener;
import org.cometgui.domain.ports.ProcessRunner;
import org.cometgui.domain.ports.RunningProcess;
import org.cometgui.domain.ports.ToolCommand;
import org.cometgui.domain.tools.DeclaredCapability;
import org.cometgui.domain.tools.HostArchitecture;
import org.cometgui.domain.tools.HostOperatingSystem;
import org.cometgui.domain.tools.HostPlatform;
import org.cometgui.domain.tools.NoManagedBuild;
import org.cometgui.domain.tools.ToolCapability;
import org.cometgui.domain.tools.ToolManager;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.domain.tools.ToolRegistrationException;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.install.probe.CapabilityProber;
import org.cometgui.install.probe.HostRuntimeVersions;
import org.cometgui.provenance.hashing.StreamingHashService;
import org.cometgui.tools.api.ToolRunner;
import org.cometgui.tools.process.ProcessService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * The join between the installer's seams and the tool adapters, exercised in the one module that
 * sees both.
 *
 * <p>{@code cometgui-install} names {@code CapabilityProber} and {@code JavaArtefactIdentity} and
 * cannot see an implementation of either; {@code cometgui-tools} implements their shape and cannot
 * name them. Unit 7 proved that route for the probe in {@code StagedJavaToolProbeTest}; this proves
 * it for the whole Tool Manager, including the local-binary registrar the port's third method
 * needs.
 */
class ToolManagerWiringTest {

    private static final HostPlatform LINUX =
            new HostPlatform(HostOperatingSystem.LINUX, HostArchitecture.X86_64);

    private static final HostRuntimeVersions DEBIAN_12 =
            new HostRuntimeVersions(
                    Optional.of(GlibcVersion.parse("2.36")),
                    Optional.of(GlibcVersion.parse("3.4.30")));

    @TempDir private Path temporary;

    /** Records what a probe tried to run and refuses to run it, which is all these tests need. */
    private static final class RecordingRunner implements ProcessRunner {

        private final List<List<String>> commands = new ArrayList<>();

        @Override
        public RunningProcess start(ToolCommand command, ProcessListener listener)
                throws IOException {
            commands.add(command.argv());
            throw new IOException("this test does not run tools; it records what was asked for");
        }

        synchronized List<List<String>> commands() {
            return List.copyOf(commands);
        }
    }

    @Test
    @DisplayName(
            "no capability belongs to PDV or the converter, so an empty set is the whole answer")
    void noCapabilityBelongsToTheJarTools() throws IOException {
        CapabilityProber prober =
                ToolManagerWiring.capabilityProber(
                        new ToolRunner(new RecordingRunner(), ToolManagerWiring.PROBE_TIMEOUT));
        Path jar = temporary.resolve("anything.jar");

        assertAll(
                () ->
                        assertEquals(
                                List.of(),
                                List.of(ToolCapability.values()).stream()
                                        .filter(ToolManagerWiringTest::belongsToAJarTool)
                                        .toList(),
                                "if a capability is ever declared for one of these, the wiring"
                                        + " needs an adapter for it and this assertion says so"),
                () ->
                        assertEquals(
                                Set.of(),
                                prober.probe(ToolName.PDV, ToolVersion.parse("2.7.0"), LINUX, jar)),
                () ->
                        assertEquals(
                                Set.of(),
                                prober.probe(
                                        ToolName.LIMELIGHT_CONVERTER,
                                        ToolVersion.parse("2.8.1"),
                                        LINUX,
                                        jar)));
    }

    @Test
    @DisplayName("Comet and Percolator each reach their own adapter, and neither refuses the tool")
    void eachNativeToolReachesItsOwnAdapter() {
        RecordingRunner runner = new RecordingRunner();
        CapabilityProber prober =
                ToolManagerWiring.capabilityProber(
                        new ToolRunner(runner, ToolManagerWiring.PROBE_TIMEOUT));
        Path comet = temporary.resolve("comet");
        Path percolator = temporary.resolve("percolator");

        assertThrows(
                IOException.class,
                () -> prober.probe(ToolName.COMET, ToolVersion.parse("2026.02.2"), LINUX, comet),
                "the Comet adapter tried to run the binary and this test's runner refuses to");
        List<List<String>> afterComet = runner.commands();
        assertThrows(
                IOException.class,
                () ->
                        prober.probe(
                                ToolName.PERCOLATOR,
                                ToolVersion.parse("3.07.1"),
                                LINUX,
                                percolator));
        List<List<String>> afterBoth = runner.commands();

        assertAll(
                () ->
                        assertEquals(
                                List.of(comet.toString(), "-p"),
                                afterComet.get(0),
                                "the Comet adapter asks for the default parameter file, which the"
                                        + " Percolator adapter never would"),
                () ->
                        assertTrue(
                                afterBoth.get(afterComet.size()).contains("--no-analytics"),
                                () ->
                                        "the Percolator adapter's first run is its own probe's"
                                                + " --no-analytics run over a synthetic PIN: "
                                                + afterBoth.get(afterComet.size())),
                () ->
                        assertEquals(
                                percolator.toString(),
                                afterBoth.get(afterComet.size()).get(0),
                                "and it runs the binary it was given"));
    }

    @Test
    @EnabledOnOs(OS.LINUX)
    @DisplayName("registerLocalBinary reaches unit 7's registrar through the port")
    void registerLocalBinaryReachesThePercolatorAdapter() throws IOException {
        Path notPercolator = temporary.resolve("not-percolator");
        Files.writeString(notPercolator, "#!/bin/sh\nexit 0\n");
        Files.setPosixFilePermissions(notPercolator, PosixFilePermissions.fromString("rwxr-xr-x"));
        ToolManager manager = managerOverRealProcesses();

        ToolRegistrationException refused =
                assertThrows(
                        ToolRegistrationException.class,
                        () -> manager.registerLocalBinary(ToolName.PERCOLATOR, notPercolator));

        assertTrue(
                refused.getMessage()
                        .startsWith("The file at " + notPercolator + " is not Percolator:"),
                () ->
                        "the message is unit 7's own, which is the evidence that the port reached"
                                + " the adapter in the other module: "
                                + refused.getMessage());
    }

    @Test
    @EnabledOnOs(OS.LINUX)
    @DisplayName("the composed manager offers this host's rows from the shipped manifest")
    void theComposedManagerOffersThisHostsRows() throws IOException {
        ToolManager manager = managerOverRealProcesses();

        List<ToolOffer> offers = manager.offers();

        assertEquals(
                List.of(
                        "comet 2026.03.0 NOT_INSTALLED",
                        "comet 2026.02.2 NOT_INSTALLED",
                        "percolator 3.09 UNAVAILABLE_ON_THIS_PLATFORM",
                        "percolator 3.07.1 NOT_INSTALLED",
                        "percolator 3.06.5 NOT_INSTALLED",
                        "pdv 2.7.0 NOT_INSTALLED",
                        "limelight-converter 2.8.1 NOT_INSTALLED"),
                described(offers),
                "the whole runtime, composed as the application composes it, over an empty cache");
    }

    /**
     * A composition root whose application data directory is this test's temporary one.
     *
     * <p>{@code XDG_DATA_HOME} rather than {@code user.home}, because that is the branch a Linux
     * host takes and it keeps the test off the real home directory of whoever runs it.
     *
     * @return the services
     */
    private ApplicationServices servicesOverATemporaryHome() {
        return servicesOver(
                FakeEnvironment.linux64()
                        .withVariable(
                                PlatformFileSystemAccess.XDG_DATA_HOME_VARIABLE,
                                temporary.resolve("data").toString()));
    }

    private static ApplicationServices servicesOver(FakeEnvironment environment) {
        Clock clock = Clock.systemUTC();
        return new ApplicationServices(
                clock,
                environment,
                new PlatformFileSystemAccess(environment),
                new ClockRunIdSource(clock),
                () -> Optional.of(GlibcVersion.parse("2.36")),
                new ProcessService(clock),
                null,
                null);
    }

    private static List<String> described(List<ToolOffer> offers) {
        return offers.stream()
                .map(
                        offer ->
                                offer.tool().id()
                                        + " "
                                        + offer.version().text()
                                        + " "
                                        + offer.state())
                .toList();
    }

    private static boolean belongsToAJarTool(ToolCapability capability) {
        return capability.tool() == ToolName.PDV
                || capability.tool() == ToolName.LIMELIGHT_CONVERTER;
    }

    private ToolManager managerOverRealProcesses() throws IOException {
        return ToolManagerWiring.toolManager(
                LINUX,
                DEBIAN_12,
                temporary.resolve("cache"),
                new ProcessService(Clock.systemUTC()),
                Clock.systemUTC(),
                Runnable::run);
    }

    @Test
    @EnabledOnOs(OS.LINUX)
    @DisplayName("the application composes a Tool Manager from the services it already holds")
    void theApplicationComposesAToolManager() throws ToolManagerUnavailableException {
        ApplicationServices services = servicesOverATemporaryHome();

        ToolManager manager =
                ToolManagerWiring.forThisApplication(services, ToolManagerWiring.installThreads());

        assertAll(
                () ->
                        assertEquals(
                                List.of(
                                        "comet 2026.03.0 NOT_INSTALLED",
                                        "comet 2026.02.2 NOT_INSTALLED",
                                        "percolator 3.09 UNAVAILABLE_ON_THIS_PLATFORM",
                                        "percolator 3.07.1 NOT_INSTALLED",
                                        "percolator 3.06.5 NOT_INSTALLED",
                                        "pdv 2.7.0 NOT_INSTALLED",
                                        "limelight-converter 2.8.1 NOT_INSTALLED"),
                                described(manager.offers()),
                                "the route the running application takes, over the shipped"
                                        + " manifest and this test's own data directory"),
                () ->
                        assertTrue(
                                manager.toString()
                                        .endsWith(
                                                ", "
                                                        + services.fileSystem()
                                                                .applicationDataDirectory()
                                                        + "]"),
                                () ->
                                        "the cache root must be the application data directory the"
                                                + " composition root computes, not a location this"
                                                + " wiring invented: "
                                                + manager),
                () ->
                        assertFalse(
                                Files.exists(services.fileSystem().applicationDataDirectory()),
                                "composing a Tool Manager and reading its offers must create no"
                                        + " directory; an install creates what it needs"));
    }

    private ToolManager managerOverRealProcessesOn(HostPlatform host) throws IOException {
        return ToolManagerWiring.toolManager(
                host,
                DEBIAN_12,
                temporary.resolve("cache-" + host.id()),
                new ProcessService(Clock.systemUTC()),
                Clock.systemUTC(),
                Runnable::run);
    }

    private static List<String> cometRows(List<ToolOffer> offers) {
        List<String> rows = new ArrayList<>();
        for (ToolOffer offer : offers) {
            if (offer.tool() == ToolName.COMET) {
                rows.add(offer.version().text() + " " + offer.origin() + " " + offer.state());
            }
        }
        return rows;
    }

    @Test
    @EnabledOnOs(OS.LINUX)
    @DisplayName(
            "D-011: an Intel Mac is offered no Comet install, is told so, and can register its own"
                    + " Comet")
    void anIntelMacIsOfferedRegistrationInsteadOfAComet()
            throws IOException, ToolRegistrationException {
        HostPlatform intelMac =
                new HostPlatform(HostOperatingSystem.MACOS, HostArchitecture.X86_64);
        ToolManager manager = managerOverRealProcessesOn(intelMac);
        /*
         * The real Linux Comet 2026.03.0 stands in for "a Comet the user built": registration
         * runs the file it is given, so what it proves is the path -- identity, probe, LOCAL row
         * -- and not that this binary would run on a Mac, which nothing on this host can show.
         */
        Path ownComet =
                Files.copy(
                        ArtefactMirror.artefact("v2026.03.0__comet.linux.exe"),
                        temporary.resolve("my-comet"));
        Files.setPosixFilePermissions(ownComet, PosixFilePermissions.fromString("rwxr-xr-x"));

        List<String> before = cometRows(manager.offers());
        IllegalArgumentException noInstall =
                assertThrows(
                        IllegalArgumentException.class,
                        () ->
                                manager.install(
                                        ToolName.COMET,
                                        ToolVersion.parse("2026.03.0"),
                                        progress -> {}));
        ToolOffer registered = manager.registerLocalBinary(ToolName.COMET, ownComet);

        assertAll(
                () ->
                        assertEquals(
                                List.of(new NoManagedBuild(ToolName.COMET, intelMac, true)),
                                manager.noManagedBuild(),
                                "the one tool with no managed build here is Comet, and a local"
                                        + " Comet can be registered"),
                () ->
                        assertEquals(
                                List.of(
                                        "2026.03.0 MANAGED UNAVAILABLE_ON_THIS_PLATFORM",
                                        "2026.02.2 MANAGED UNAVAILABLE_ON_THIS_PLATFORM"),
                                before,
                                "no install that cannot work is offered"),
                () ->
                        assertTrue(
                                noInstall
                                        .getMessage()
                                        .startsWith(
                                                "no offer names comet 2026.03.0"
                                                        + " on macos-x86-64: the manifest"
                                                        + " publishes no artefact"),
                                noInstall::getMessage),
                () -> assertEquals(ToolOrigin.LOCAL, registered.origin()),
                () -> assertEquals(ToolVersion.parse("2026.03.0"), registered.version()),
                () -> assertEquals(Optional.of(ownComet), registered.installedPath()),
                () ->
                        assertEquals(
                                Set.of(
                                        ToolCapability.PEPXML_OUTPUT,
                                        ToolCapability.PIN_OUTPUT,
                                        ToolCapability.COMPLETE_PARAMS_QUERY),
                                registered.capabilities().stream()
                                        .map(DeclaredCapability::capability)
                                        .collect(Collectors.toSet()),
                                "probed by running the file, and never Thermo RAW, which a local"
                                        + " binary has no manifest row to claim"),
                () ->
                        assertEquals(
                                List.of(
                                        "2026.03.0 MANAGED UNAVAILABLE_ON_THIS_PLATFORM",
                                        "2026.02.2 MANAGED UNAVAILABLE_ON_THIS_PLATFORM",
                                        "2026.03.0 LOCAL INSTALLED"),
                                cometRows(manager.offers()),
                                "and the registered Comet is then a row a run can use"));
    }

    @Test
    @DisplayName(
            "D-011: Apple silicon, Linux and Windows are unchanged -- every Comet release is"
                    + " installable and nothing is reported missing")
    void otherHostsStillHaveAManagedComet() throws IOException {
        List<HostPlatform> hosts =
                List.of(
                        LINUX,
                        new HostPlatform(HostOperatingSystem.MACOS, HostArchitecture.AARCH64),
                        new HostPlatform(HostOperatingSystem.WINDOWS, HostArchitecture.X86_64));
        List<String> seen = new ArrayList<>();
        for (HostPlatform host : hosts) {
            ToolManager manager = managerOverRealProcessesOn(host);
            seen.add(
                    host.id() + " " + cometRows(manager.offers()) + " " + manager.noManagedBuild());
        }

        assertEquals(
                List.of(
                        "linux-x86-64 [2026.03.0 MANAGED NOT_INSTALLED,"
                                + " 2026.02.2 MANAGED NOT_INSTALLED] []",
                        "macos-aarch64 [2026.03.0 MANAGED NOT_INSTALLED,"
                                + " 2026.02.2 MANAGED NOT_INSTALLED] []",
                        "windows-x86-64 [2026.03.0 MANAGED NOT_INSTALLED,"
                                + " 2026.02.2 MANAGED NOT_INSTALLED] []"),
                seen);
    }

    @Test
    @EnabledOnOs(OS.LINUX)
    @DisplayName("a file that is not Comet is refused as Comet, in the registrar's own words")
    void registerLocalBinaryRefusesAFileThatIsNotComet() throws IOException {
        Path notComet = temporary.resolve("not-comet");
        Files.writeString(notComet, "#!/bin/sh\necho hello\nexit 0\n");
        Files.setPosixFilePermissions(notComet, PosixFilePermissions.fromString("rwxr-xr-x"));
        ToolManager manager =
                managerOverRealProcessesOn(
                        new HostPlatform(HostOperatingSystem.MACOS, HostArchitecture.X86_64));

        ToolRegistrationException refused =
                assertThrows(
                        ToolRegistrationException.class,
                        () -> manager.registerLocalBinary(ToolName.COMET, notComet));

        assertAll(
                () ->
                        assertEquals(
                                "The file at "
                                        + notComet
                                        + " is not Comet: it printed no \"Comet version\" line in"
                                        + " answer to -h. It exited 0 saying: hello",
                                refused.getMessage()),
                () ->
                        assertEquals(
                                List.of(
                                        "2026.03.0 MANAGED UNAVAILABLE_ON_THIS_PLATFORM",
                                        "2026.02.2 MANAGED UNAVAILABLE_ON_THIS_PLATFORM"),
                                cometRows(manager.offers()),
                                "and a refused file is not a row"));
    }

    @Test
    @DisplayName("a platform the product publishes nothing for is explained, naming both values")
    void anUnsupportedPlatformIsExplained() {
        ApplicationServices services =
                servicesOver(
                        new FakeEnvironment()
                                .withProperty(EnvironmentReader.OS_NAME_PROPERTY, "Plan 9")
                                .withProperty(EnvironmentReader.OS_ARCH_PROPERTY, "386")
                                .withProperty("user.home", "/home/tester"));

        ToolManagerUnavailableException refused =
                assertThrows(
                        ToolManagerUnavailableException.class,
                        () ->
                                ToolManagerWiring.forThisApplication(
                                        services, ToolManagerWiring.installThreads()));

        assertEquals(
                "CometGUI manages tool installations on 64-bit Linux, macOS and Windows, and this"
                        + " machine reports os.name=\"Plan 9\" os.arch=\"386\". Tools for it have"
                        + " to be installed by hand and registered as local binaries.",
                refused.getMessage());
    }

    @Test
    @DisplayName("a JVM that reports no os.name at all is explained rather than guessed at")
    void aJvmThatReportsNothingIsExplained() {
        ApplicationServices services =
                servicesOver(new FakeEnvironment().withProperty("user.home", "/home/tester"));

        ToolManagerUnavailableException refused =
                assertThrows(
                        ToolManagerUnavailableException.class,
                        () ->
                                ToolManagerWiring.forThisApplication(
                                        services, ToolManagerWiring.installThreads()));

        assertTrue(
                refused.getMessage().contains("os.name=\"\" os.arch=\"\""),
                () -> "the message must quote what was read, even when nothing was: " + refused);
    }

    @Test
    @DisplayName("a shell built with no process service still starts, and the section says why")
    void aCompositionRootWithNoProcessServiceIsExplained() {
        FakeEnvironment environment = FakeEnvironment.linux64();
        Clock clock = Clock.systemUTC();
        ApplicationServices withoutProcesses =
                new ApplicationServices(
                        clock,
                        environment,
                        new PlatformFileSystemAccess(environment),
                        new ClockRunIdSource(clock),
                        () -> Optional.of(GlibcVersion.parse("2.36")),
                        null,
                        null,
                        null);

        ToolManagerUnavailableException refused =
                assertThrows(
                        ToolManagerUnavailableException.class,
                        () ->
                                ToolManagerWiring.forThisApplication(
                                        withoutProcesses, ToolManagerWiring.installThreads()));

        assertEquals(
                "CometGUI cannot manage tool installations in this configuration: it was started"
                        + " without a process service, and R-TOOL-06 establishes what a tool can do"
                        + " by running it. The seam that is missing is"
                        + " org.cometgui.domain.ports.ProcessRunner.",
                refused.getMessage(),
                "an absent seam is a fact about this wiring, not a programming error: reporting it"
                        + " as one would stop the whole window appearing over one section");
    }

    @Test
    @DisplayName("forThisApplication rejects a null service set and a null executor")
    void forThisApplicationRejectsNulls() {
        assertAll(
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () ->
                                        ToolManagerWiring.forThisApplication(
                                                null, ToolManagerWiring.installThreads())),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () ->
                                        ToolManagerWiring.forThisApplication(
                                                servicesOverATemporaryHome(), null)));
    }

    @Test
    @DisplayName(
            "the local registrars are Percolator's and Comet's, and nothing else is offered one")
    void onlyPercolatorAndCometHaveALocalRegistrar() {
        assertEquals(
                Set.of(ToolName.PERCOLATOR, ToolName.COMET),
                ToolManagerWiring.localRegistrars(
                                new RecordingRunner(), new StreamingHashService(), LINUX)
                        .keySet(),
                "the specification offers a registered local binary for Percolator, D-011 offers"
                        + " one for Comet where no managed Comet exists, and PDV and the converter"
                        + " are installed from the manifest alone");
    }
}
