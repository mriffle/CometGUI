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

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import org.cometgui.domain.ports.HashService;
import org.cometgui.domain.ports.ProcessRunner;
import org.cometgui.domain.tools.HostPlatform;
import org.cometgui.domain.tools.Rosetta2Detector;
import org.cometgui.domain.tools.ToolCapability;
import org.cometgui.domain.tools.ToolManager;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.install.archive.ArtefactExtractor;
import org.cometgui.install.cache.ArtefactInstaller;
import org.cometgui.install.cache.PlatformFixups;
import org.cometgui.install.cache.ToolCache;
import org.cometgui.install.download.ArtefactFetcher;
import org.cometgui.install.download.HttpDownloader;
import org.cometgui.install.manager.LocalBinaryRegistrar;
import org.cometgui.install.manager.ManagedToolManager;
import org.cometgui.install.probe.CapabilityProber;
import org.cometgui.install.probe.HostRuntimeVersions;
import org.cometgui.install.probe.LoadabilityProbe;
import org.cometgui.install.probe.LoaderOutputClassifier;
import org.cometgui.install.probe.ManifestAlternatives;
import org.cometgui.install.probe.ProbeGatedOffers;
import org.cometgui.install.probe.Rosetta2Probe;
import org.cometgui.install.probe.StagedToolProbe;
import org.cometgui.install.probe.VersionBanner;
import org.cometgui.install.registry.ArtefactManifest;
import org.cometgui.install.registry.ArtefactManifestReader;
import org.cometgui.install.verify.ArtefactVerifier;
import org.cometgui.install.verify.VerifiedDownloader;
import org.cometgui.provenance.hashing.StreamingHashService;
import org.cometgui.tools.api.JavaToolIdentities;
import org.cometgui.tools.api.ToolRunner;
import org.cometgui.tools.comet.CometCapabilityProbe;
import org.cometgui.tools.comet.CometCompanionGates;
import org.cometgui.tools.percolator.LocalPercolatorRegistration;
import org.cometgui.tools.percolator.PercolatorCapabilityProbe;

/**
 * Where the two halves of the installer are joined.
 *
 * <p>{@code cometgui-install} declares the probe seams and {@code cometgui-tools} implements them,
 * and <strong>neither module depends on the other</strong> -- deliberately, so that the tool
 * adapters can be written without an installer and the installer without a tool. This module is the
 * only one that sees both, so the seams are satisfied here, by method references, which is the
 * route phase 05 unit 7 proved in {@code StagedJavaToolProbeTest}.
 *
 * <p>Everything here is composition and nothing here is logic. The one decision it takes is which
 * adapter answers for which tool, and that decision is written down where it is made.
 */
public final class ToolManagerWiring {

    /**
     * How long any single probe invocation may take before it is called stalled.
     *
     * <p>Two minutes, which is what unit 7's end-to-end probe of the real artefacts uses: a
     * Percolator capability probe runs the binary over a 64-plus-64-row synthetic PIN and a JVM
     * launch for the Limelight converter starts a second virtual machine.
     */
    public static final Duration PROBE_TIMEOUT = Duration.ofSeconds(120);

    /**
     * How long {@code D-004}'s Rosetta 2 check may take before it is cancelled and reported as not
     * confirmed. The check is one short process ({@code /usr/bin/arch -x86_64 /usr/bin/true}) that
     * normally ends well inside a second; the bound is generous because the first x86-64 program a
     * Mac runs after Rosetta 2 is installed is translated before it starts.
     */
    public static final Duration ROSETTA_2_TIMEOUT = Duration.ofSeconds(30);

    private ToolManagerWiring() {
        throw new AssertionError("ToolManagerWiring is a composition helper and is never built");
    }

    /**
     * The capability stage, routed to the adapter that knows how to exercise each tool.
     *
     * <p>PDV and the Limelight converter answer with an empty set, and that is the complete answer
     * rather than a missing one: <strong>no constant of {@link ToolCapability} belongs to either
     * tool</strong>, so there is nothing about them a capability probe could observe. That is not
     * the case {@code R-TOOL-08} warns about -- a probe that failed and returned an empty set,
     * which would be positive evidence of absence drawn from no evidence at all -- because nothing
     * failed and nothing was skipped. If a capability is ever declared for one of them, this arm
     * has to grow an adapter, and {@code ToolManagerWiringTest} fails until it does.
     *
     * @param runner how one probe invocation is run and collected
     * @return the prober
     * @throws NullPointerException if {@code runner} is {@code null}
     */
    public static CapabilityProber capabilityProber(ToolRunner runner) {
        Objects.requireNonNull(runner, "runner");
        CometCapabilityProbe comet =
                new CometCapabilityProbe(runner, List.of(CometCompanionGates.thermoRawWindows()));
        PercolatorCapabilityProbe percolator = new PercolatorCapabilityProbe(runner);
        return (tool, version, platform, executable) ->
                switch (tool) {
                    case COMET -> comet.probe(tool, version, platform, executable);
                    case PERCOLATOR -> percolator.probe(tool, version, platform, executable);
                    case PDV, LIMELIGHT_CONVERTER -> Set.of();
                };
    }

    /**
     * The three-stage probe, with the two seams {@code cometgui-tools} implements bound in.
     *
     * @param manifest the shipped artefact manifest, for the alternatives a refusal names
     * @param host the machine in front of the user
     * @param versions what that machine's runtimes were established to be
     * @param processes the process seam
     * @return the probe
     * @throws IOException if this runtime cannot start a second virtual machine, which is what
     *     identifying a JAR needs
     * @throws NullPointerException if any argument is {@code null}
     */
    public static StagedToolProbe probe(
            ArtefactManifest manifest,
            HostPlatform host,
            HostRuntimeVersions versions,
            ProcessRunner processes)
            throws IOException {
        Objects.requireNonNull(manifest, "manifest");
        ToolRunner runner = new ToolRunner(processes, PROBE_TIMEOUT);
        return new StagedToolProbe(
                new LoadabilityProbe(
                        processes, new LoaderOutputClassifier(host, versions), host, PROBE_TIMEOUT),
                versions,
                VersionBanner.observedOnThisProject(),
                capabilityProber(runner),
                new ManifestAlternatives(manifest, host, versions)::forArtefact,
                Map.of(),
                JavaToolIdentities.usingThisApplicationsRuntime(runner)::identify);
    }

    /**
     * The whole Tool Manager runtime, over one cache root.
     *
     * @param host the machine in front of the user
     * @param versions what that machine's runtimes were established to be
     * @param cacheRoot where installed tools live; in production the application data directory
     * @param processes the process seam
     * @param clock the clock seam, read once per install for the completion marker
     * @param installThreads where an install runs, usually {@link #installThreads()}
     * @return the manager, behind the port the user interface sees
     * @throws IOException if the manifest cannot be read or a probe seam cannot be built
     * @throws NullPointerException if any argument is {@code null}
     */
    public static ToolManager toolManager(
            HostPlatform host,
            HostRuntimeVersions versions,
            Path cacheRoot,
            ProcessRunner processes,
            Clock clock,
            Executor installThreads)
            throws IOException {
        return toolManager(
                host, versions, cacheRoot, processes, clock, installThreads, new HttpDownloader());
    }

    /**
     * The whole Tool Manager runtime, over one cache root and one artefact fetcher.
     *
     * <p><strong>Why the fetcher is a parameter.</strong> {@link ArtefactInstaller} has taken it as
     * a constructor argument since unit 5, because {@code org.cometgui.install.download} is where
     * the transfer lives and {@code org.cometgui.install.cache} is where the decision to keep the
     * bytes lives. This method is simply the same seam, one level up, and the six-argument overload
     * above -- the one the application calls -- passes the real {@link HttpDownloader} through it.
     * There is no second composition and no branch that only a test reaches: the two entry points
     * run the same lines with a different transport.
     *
     * <p>What that buys is the one thing the phase's first gate item asks for. The end-to-end
     * install has to move the bytes upstream really publishes, and {@code ArtefactValues} requires
     * every manifest URL to be {@code https} while a test server on a loopback literal is not --
     * correctly, on both counts. Rewriting the source at this seam leaves the manifest, the
     * SHA-256, the extraction, the atomic move, the marker and the probe exactly as they are in
     * production, and swaps only where the socket points.
     *
     * @param host the machine in front of the user
     * @param versions what that machine's runtimes were established to be
     * @param cacheRoot where installed tools live; in production the application data directory
     * @param processes the process seam
     * @param clock the clock seam, read once per install for the completion marker
     * @param installThreads where an install runs, usually {@link #installThreads()}
     * @param fetcher how one artefact's bytes are moved onto disk
     * @return the manager, behind the port the user interface sees
     * @throws IOException if the manifest cannot be read or a probe seam cannot be built
     * @throws NullPointerException if any argument is {@code null}
     */
    public static ToolManager toolManager(
            HostPlatform host,
            HostRuntimeVersions versions,
            Path cacheRoot,
            ProcessRunner processes,
            Clock clock,
            Executor installThreads,
            ArtefactFetcher fetcher)
            throws IOException {
        Objects.requireNonNull(fetcher, "fetcher");
        ArtefactManifest manifest = ArtefactManifestReader.readFromClasspath();
        HashService hashes = new StreamingHashService();
        ToolCache cache = new ToolCache(cacheRoot, hashes);
        StagedToolProbe probe = probe(manifest, host, versions, processes);
        ArtefactInstaller installer =
                new ArtefactInstaller(
                        cache,
                        new VerifiedDownloader(fetcher, new ArtefactVerifier(hashes))::fetch,
                        new ArtefactExtractor(),
                        new PlatformFixups(host.operatingSystem(), processes),
                        probe,
                        hashes,
                        clock);
        /*
         * The offered-set gate asks "does this installed build still start here", and the binary it
         * would run is the one in the tool directory the cache names -- so the directory comes from
         * the cache and not from the caller.  ManagedToolManager asks this only about a build whose
         * entry it has just verified, which is what makes the question answerable at all.
         */
        ProbeGatedOffers.LoadabilityCheck loadability =
                record -> probe.loadabilityOf(record, cache.toolDirectory(record));
        return new ManagedToolManager(
                manifest,
                host,
                versions,
                installer,
                loadability,
                rosetta2(processes),
                localRegistrars(processes, hashes, host),
                installThreads);
    }

    /**
     * {@code D-004}'s Rosetta 2 check, over the product's process service: the one detector the
     * Tool Manager and the run's Percolator stage both ask. It is consulted only on Apple silicon
     * and only for a build that runs under Rosetta 2 ({@link
     * org.cometgui.domain.tools.Rosetta2Requirement}).
     *
     * @param processes the process seam
     * @return the detector
     * @throws NullPointerException if {@code processes} is {@code null}
     */
    public static Rosetta2Detector rosetta2(ProcessRunner processes) {
        return new Rosetta2Probe(processes, ROSETTA_2_TIMEOUT);
    }

    /**
     * The tools a binary already on the machine can be registered for.
     *
     * <p>Percolator and Comet. Percolator because the specification's <em>Percolator installation
     * modes</em> makes it the documented remedy wherever no managed XML-capable build exists for a
     * platform; Comet because {@code D-011} (decided 2026-10-08) makes it the remedy where no
     * managed Comet exists at all -- upstream has never published an x86-64 macOS Comet, so an
     * Intel Mac registers one the user built. PDV and the converter are installed from the
     * manifest, where their checksums are pinned, and {@link ManagedToolManager} refuses a tool it
     * has no registrar for rather than pretending to probe one.
     *
     * @param processes the process seam
     * @param hashes the one hashing service
     * @param host the machine the binary would run on
     * @return the registrars, by tool
     */
    public static Map<ToolName, LocalBinaryRegistrar> localRegistrars(
            ProcessRunner processes, HashService hashes, HostPlatform host) {
        ToolRunner runner = new ToolRunner(processes, PROBE_TIMEOUT);
        LocalPercolatorRegistration percolator =
                new LocalPercolatorRegistration(
                        runner, new PercolatorCapabilityProbe(runner), hashes, host);
        LocalCometRegistration comet = new LocalCometRegistration(runner, hashes, host);
        return Map.of(
                ToolName.PERCOLATOR,
                executable -> percolator.register(executable).offer(),
                ToolName.COMET,
                comet::register);
    }

    /**
     * The Tool Manager for the machine this application is running on.
     *
     * <h2>Why the application asks here rather than through a seam on {@link ApplicationServices}
     * </h2>
     *
     * <p>Unit 9 had two honest options and took this one, and the deciding fact is that
     * <strong>{@code org.cometgui.domain.ports.Downloader} is not the seam the installer
     * uses</strong>. An install resumes a partial transfer, is cancelled between chunks and reports
     * what it did; that is {@code org.cometgui.install.download.ArtefactFetcher}, which the {@code
     * Downloader} port cannot express. Wiring {@code HttpDownloader} into the composition root's
     * {@code downloader()} seam would publish something that looks like the installer's downloader
     * and is not one, which is a worse answer than leaving it absent and saying so. The hash
     * service is composed here for the same reason in the other direction: the cache, the verifier
     * and the installer must share <em>one</em> {@code HashService}, and this method is where that
     * one is made.
     *
     * <p>What the composition root does supply is everything it already holds -- the clock, the
     * environment the host platform is read from, the C and C++ runtime versions, the application
     * data directory and, from this unit onward, the process seam -- so there is still exactly one
     * process launcher in the running application.
     *
     * <h2>The cache root is the application data directory, and nothing creates it here</h2>
     *
     * <p>{@code ToolCache} said from the start that {@code cometgui-app}'s wiring decides the root
     * through {@link org.cometgui.domain.ports.FileSystemAccess#applicationDataDirectory()}, and
     * this is that wiring. No directory is created: reading the offered list only asks whether
     * directories exist, and an install creates what it needs under a root it lays out itself.
     * Inventing a location, or creating one at startup for a user who never opens the Tool Manager,
     * would both be worse.
     *
     * @param services the composition root
     * @param installThreads where an install runs, usually {@link #installThreads()}
     * @return the manager, behind the port the user interface sees
     * @throws ToolManagerUnavailableException if this platform is not one the product publishes
     *     for, or if the artefact manifest or a probe seam cannot be read -- with a message written
     *     for the person in front of the screen
     * @throws NullPointerException if either argument is {@code null}
     */
    public static ToolManager forThisApplication(
            ApplicationServices services, Executor installThreads)
            throws ToolManagerUnavailableException {
        Objects.requireNonNull(services, "services");
        Objects.requireNonNull(installThreads, "installThreads");
        HostPlatform host = hostOf(services);
        ProcessRunner processes = processRunnerOf(services);
        HostRuntimeVersions versions = HostRuntimeVersions.detect(services.glibcVersions());
        try {
            return toolManager(
                    host,
                    versions,
                    services.fileSystem().applicationDataDirectory(),
                    processes,
                    services.clock(),
                    installThreads);
        } catch (IOException unreadable) {
            throw new ToolManagerUnavailableException(
                    "CometGUI cannot manage tool installations on this machine: "
                            + unreadable.getMessage(),
                    unreadable);
        }
    }

    /**
     * The process seam every probe runs through.
     *
     * <p>A composition root built without one is a supported configuration -- {@link
     * ApplicationServices} models an absent seam as an absent seam, and a test that wants a shell
     * without a process service builds one -- so it is reported the same way a machine the product
     * publishes nothing for is, and <strong>not</strong> as an {@code IllegalStateException} that
     * would stop the application starting at all. A Tool Manager is one section of a window; it is
     * not a reason for the window not to appear.
     *
     * @param services the composition root
     * @return the process runner it holds
     * @throws ToolManagerUnavailableException if it holds none, naming the seam so that a developer
     *     reading the section can tell this from a machine limitation
     */
    private static ProcessRunner processRunnerOf(ApplicationServices services)
            throws ToolManagerUnavailableException {
        return services.processRunner()
                .orElseThrow(
                        () ->
                                new ToolManagerUnavailableException(
                                        "CometGUI cannot manage tool installations in this"
                                                + " configuration: it was started without a process"
                                                + " service, and R-TOOL-06 establishes what a"
                                                + " tool can do by running it. The seam that is"
                                                + " missing is"
                                                + " org.cometgui.domain.ports.ProcessRunner."));
    }

    /**
     * The platform this application is running on, as the artefact manifest spells it.
     *
     * @param services the composition root, whose environment seam is the only place {@code
     *     os.name} and {@code os.arch} are read
     * @return the platform
     * @throws ToolManagerUnavailableException if either property is unset, or if the pair is not
     *     one this product supports -- naming the values that were rejected, because "unsupported"
     *     with no value in it cannot be acted on
     */
    private static HostPlatform hostOf(ApplicationServices services)
            throws ToolManagerUnavailableException {
        String osName = services.environment().osName().orElse("");
        String osArch = services.environment().osArch().orElse("");
        return HostPlatform.of(osName, osArch)
                .orElseThrow(
                        () ->
                                new ToolManagerUnavailableException(
                                        "CometGUI manages tool installations on 64-bit Linux,"
                                                + " macOS and Windows, and this machine reports"
                                                + " os.name=\""
                                                + osName
                                                + "\" os.arch=\""
                                                + osArch
                                                + "\". Tools for it have to be installed by hand"
                                                + " and registered as local binaries."));
    }

    /**
     * Daemon threads for installs, one per install, named so that a thread dump says what they are.
     *
     * <p>Daemon deliberately: a download the user has walked away from must not keep the
     * application alive, and {@code R-TOOL-04} makes a half-finished install safe to abandon --
     * nothing in the cache reports itself installed until the completion marker is written last.
     *
     * @return the executor
     */
    public static Executor installThreads() {
        AtomicInteger sequence = new AtomicInteger();
        ThreadFactory factory =
                runnable -> {
                    Thread thread =
                            new Thread(runnable, "cometgui-install-" + sequence.incrementAndGet());
                    thread.setDaemon(true);
                    return thread;
                };
        return Executors.newCachedThreadPool(factory);
    }
}
