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

package org.cometgui.app.matrix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.cometgui.app.config.ApplicationServices;
import org.cometgui.app.config.ProjectSession;
import org.cometgui.app.config.RunWiring;
import org.cometgui.app.config.SessionEngine;
import org.cometgui.app.matrix.MatrixSupport.Row;
import org.cometgui.app.matrix.VersionMatrixPairs.Fixture;
import org.cometgui.domain.build.BuildIdentity;
import org.cometgui.domain.log.BoundedMessageLog;
import org.cometgui.domain.run.RunLayout;
import org.cometgui.domain.tools.DeclaredCapability;
import org.cometgui.domain.tools.ToolCapability;
import org.cometgui.domain.tools.ToolInstallState;
import org.cometgui.domain.tools.ToolManager;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.provenance.manifest.FileDirection;
import org.cometgui.provenance.manifest.FileRecord;
import org.cometgui.provenance.manifest.ManifestReader;
import org.cometgui.provenance.manifest.ProvenanceManifest;
import org.cometgui.tools.comet.CometCompanionGates;
import org.cometgui.tools.process.ProcessService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;

/**
 * The Windows Thermo RAW smoke test through the product ({@code AC-TST-11}; PHASE-16, <em>The
 * Thermo RAW fixture</em>, step 2; Phase 16 unit 11): on a Windows runner, every Comet the product
 * offers there installed with its Thermo companions by the product's own Tool Manager, its probe
 * advertising {@code THERMO_RAW_WINDOWS}, and the product's whole Comet -> Percolator workflow run
 * on {@code D-019}'s Thermo RAW file itself, held to a reviewed golden taken from a runner ({@code
 * R-TEST-07}).
 *
 * <h2>What it runs, and with what</h2>
 *
 * <ul>
 *   <li>The fixture is one named directory ({@value MatrixSupport#FIXTURE}) holding exactly one
 *       {@code *.raw} and one {@code *.fasta}: {@code ph050213_18.raw} of PRIDE {@code PXD002914},
 *       fetched by size and SHA-256 and never committed, and a copy of the committed WH8102
 *       proteome. {@code scripts/ci/windows_raw_smoke.py fetch} makes it and refuses any other
 *       bytes; its digest (the matrix's rule, {@link VersionMatrixPairs#fixture}) keys the golden.
 *   <li>The product's whole Tool Manager over an empty cache ({@link MatrixSupport#toolManager})
 *       installs every managed Comet offered on this host -- each with {@code CometWrapper.dll} and
 *       the two {@code ThermoFisher.CommonCore} libraries, from their pinned upstream URLs -- and
 *       Percolator {@value #PERCOLATOR}, the XML-capable release the Windows trial trained with.
 *   <li>Each Comet's run is the version matrix's pair run ({@link VersionMatrixPairs#pair}: the
 *       product's run port, the release's own defaults with the FASTA, decoys, four Comet threads,
 *       Percolator's default settings and fixed seed) with {@code D-019}'s seven ion-trap values
 *       applied as a scientist would set them, read from {@value #PARAMETERS}. Every exact
 *       invariant the matrix asserts is asserted here too.
 *   <li>For RAW in particular: the probe advertises {@code THERMO_RAW_WINDOWS} and the three
 *       companions stand beside {@code comet.exe}; provenance records the RAW file as an input at
 *       the digest found here; Comet's pepXML holds at least one {@code spectrum_query}; and the
 *       whole run is made a second time, which must give every golden value again.
 * </ul>
 *
 * <p>Each run's rows are written under {@value MatrixSupport#REPORT}{@code /rows/} whether they
 * passed or not, and graded by {@code scripts/ci/windows_raw_smoke.py grade}, which compares the
 * first run of each Comet with its reviewed golden and is red when there is none.
 *
 * <p><strong>Windows only.</strong> Comet reads Thermo RAW only on Windows; on any other host this
 * class FAILS, saying so, and never passes having searched nothing. Opt-in like the matrix's
 * classes (P15-5): not named {@code *Test}, disabled unless {@value MatrixSupport#ENABLE}{@code
 * =true}; {@code scripts/ci/nightly-windows-raw.sh} runs it on the nightly Windows job.
 */
@EnabledIfSystemProperty(
        named = MatrixSupport.ENABLE,
        matches = "true",
        disabledReason =
                "Windows Thermo RAW smoke test (Phase 16 unit 11): opt-in, run by"
                        + " scripts/ci/nightly-windows-raw.sh on a Windows runner with"
                        + " -Dcometgui.matrix=true; it installs every offered Comet from its"
                        + " upstream URL")
class WindowsRawSmoke {

    /** The only host this test can pass on. */
    static final String WINDOWS = "windows-x86-64";

    /**
     * The Percolator release every run trains with: XML-capable, observed on Windows (unit 10e),
     * the release Phase 16 unit 1's trial used. {@code scripts/ci/windows_raw_smoke.py} names the
     * same release to derive the rows it requires; a disagreement leaves a row missing, which is
     * red.
     */
    static final String PERCOLATOR = "3.07.1";

    /** {@code D-019}'s seven ion-trap values, committed beside the fixture's FASTA. */
    static final String PARAMETERS = "fixtures/synechococcus-wh8102/ion-trap-search.params";

    /** How many values {@value #PARAMETERS} must set: {@code D-019} names seven. */
    static final int D019_VALUES = 7;

    private static final BuildIdentity BUILD =
            BuildIdentity.of(
                    "0.0.0-windows-raw-smoke", "unknown", Instant.parse("2026-12-04T00:00:00Z"));

    private static final String INSTALLED = "every tool is installed by the Windows RAW smoke test";

    @TempDir private static Path temporary;

    @AfterAll
    static void restore() {
        MatrixSupport.restoreGuard();
    }

    @Test
    @DisplayName(
            "every Comet offered on Windows reads D-019's Thermo RAW file through the product's"
                    + " whole workflow, twice, with the same golden values")
    void everyCometReadsTheRawFile() throws IOException, InterruptedException {
        String host = MatrixSupport.host().id();
        assertEquals(
                WINDOWS,
                host,
                "REFUSED: Comet reads Thermo RAW files only on Windows, and this host is "
                        + host
                        + ". Nothing was searched, so this is not a pass.");
        String named = System.getProperty(MatrixSupport.FIXTURE, "");
        assertFalse(
                named.isBlank(),
                "REFUSED: the Windows RAW smoke test needs its one named input, a directory of one"
                        + " *.raw and one *.fasta (scripts/ci/windows_raw_smoke.py fetch). None was"
                        + " named, so nothing was searched and this is not a pass.");
        Fixture fixture = fixture(Path.of(named));
        Map<String, String> edits = parameters(MatrixSupport.root().resolve(PARAMETERS));

        MatrixSupport.openGuardForUpstream();
        Clock clock = Clock.systemUTC();
        ProcessService processes = new ProcessService(clock);
        ToolManager manager = MatrixSupport.toolManager(temporary.resolve("cache"), processes);
        List<ToolOffer> comets = new ArrayList<>();
        for (ToolOffer offer : manager.offers()) {
            if (offer.tool() == ToolName.COMET
                    && offer.origin() == ToolOrigin.MANAGED
                    && offer.state() != ToolInstallState.UNAVAILABLE_ON_THIS_PLATFORM) {
                comets.add(MatrixSupport.install(manager, offer.tool(), offer.version()));
            }
        }
        assertFalse(comets.isEmpty(), "no Comet is offered here");
        ToolOffer percolator =
                MatrixSupport.install(manager, ToolName.PERCOLATOR, ToolVersion.parse(PERCOLATOR));
        List<ToolOffer> percolators = List.of(percolator);

        ApplicationServices services = VersionMatrixPairs.services(clock, processes);
        Tools tools = new Tools(clock, services, manager, percolators);
        Path report = MatrixSupport.report();
        List<String> failed = new ArrayList<>();
        for (ToolOffer comet : comets) {
            String c = comet.version().text();
            String id = "raw:comet-" + c + ":percolator-" + PERCOLATOR + ":" + host;
            Row first = Row.start(id);
            Row repeat = Row.start(id + ":repeat");
            Path home = report.resolve("runs").resolve("comet-" + c);
            Map<String, Object> firstMetrics =
                    run(first, true, home.resolve("first"), tools, fixture, comet, edits);
            Map<String, Object> repeatMetrics =
                    run(repeat, false, home.resolve("repeat"), tools, fixture, comet, edits);
            repeat.check(
                    "the second run gave every golden value of the first (same inputs,"
                            + " parameters, threads and seed)",
                    () -> {
                        assertFalse(firstMetrics.isEmpty(), "the first run recorded nothing");
                        assertEquals(firstMetrics, repeatMetrics);
                    });
            for (Row row : List.of(first, repeat)) {
                try {
                    row.finish();
                } catch (AssertionError red) {
                    failed.add(red.getMessage());
                }
            }
        }
        assertEquals(List.of(), failed, "runs that failed");
    }

    /** What every run is made with. */
    private record Tools(
            Clock clock,
            ApplicationServices services,
            ToolManager manager,
            List<ToolOffer> percolators) {}

    /**
     * One run of one Comet in its own fresh project, which stays on disk -- a new run in a new run
     * directory, never the session's retry of its last one ({@link DeterminismPairs}) -- recorded
     * in {@code row}; returns its golden values.
     */
    private static Map<String, Object> run(
            Row row,
            boolean golden,
            Path home,
            Tools tools,
            Fixture fixture,
            ToolOffer comet,
            Map<String, String> edits)
            throws IOException {
        Path project = home.resolve("project");
        assertFalse(
                Files.exists(project), project + " exists: every run starts in a fresh project");
        Files.createDirectories(home);
        try (ProjectSession session =
                new ProjectSession(project, tools.clock(), tools.services().runIds())) {
            SessionEngine engine =
                    RunWiring.port(
                            tools.services(),
                            new BoundedMessageLog(),
                            Optional.of(tools.manager()),
                            INSTALLED,
                            session,
                            BUILD);
            return run(row, golden, engine, project, fixture, comet, tools.percolators(), edits);
        }
    }

    /** One run of one Comet through the session's run port. */
    private static Map<String, Object> run(
            Row row,
            boolean golden,
            SessionEngine engine,
            Path project,
            Fixture fixture,
            ToolOffer comet,
            List<ToolOffer> percolators,
            Map<String, String> edits)
            throws IOException {
        ToolOffer percolator = percolators.get(0);
        String c = comet.version().text();
        if (golden) {
            row.observe("goldenKey", "comet-" + c + "_percolator-" + PERCOLATOR);
        }
        row.observe("cometVersion", c);
        row.observe("percolatorVersion", percolator.version().text());
        row.observe("fixtureDigest", fixture.digest());
        row.observe("fixtureFiles", fixture.files());
        row.observe("rawSha256", MatrixSupport.sha256(fixture.spectra().get(0)));
        row.observe("cometEdits", new LinkedHashMap<>(edits));
        row.observe("cometCapabilities", MatrixSupport.capabilityIds(comet));
        Optional<Path> ran =
                VersionMatrixPairs.pair(
                        row, engine, project, fixture, comet, percolator, percolators, edits);
        // After the run: a check records its own verdict, but Row.check answers whether the row
        // has passed so far, and pair() stops at its first answer of false.
        row.check(
                "the product's probe advertises THERMO_RAW_WINDOWS for this Comet, and its three"
                        + " Thermo companions stand beside comet.exe",
                () -> thermoRawWindows(row, comet));
        if (ran.isEmpty()) {
            return Map.of();
        }
        Path run = ran.get();
        @SuppressWarnings("unchecked")
        Map<String, Object> metrics = (Map<String, Object>) row.observed("metrics");
        row.check(
                "the RAW file is the searched input: provenance records it as an input at the"
                        + " digest found here",
                () -> rawInProvenance(run, fixture.spectra().get(0)));
        row.check(
                "Comet searched spectra from the RAW file: its pepXML holds at least one"
                        + " spectrum_query",
                () -> {
                    long queries = spectrumQueries(run);
                    metrics.put("pepxml.spectrumQueries", queries);
                    assertTrue(
                            queries > 0,
                            "Comet's pepXML holds no spectrum_query: no spectrum was searched");
                });
        return new LinkedHashMap<>(metrics);
    }

    /** The companion gate as the installed build shows it. */
    private static void thermoRawWindows(Row row, ToolOffer comet) {
        List<String> unconfirmed =
                comet.unconfirmedClaims().stream()
                        .map(DeclaredCapability::capability)
                        .map(ToolCapability::id)
                        .sorted()
                        .toList();
        row.observe("cometUnconfirmedClaims", unconfirmed);
        Path executable = comet.installedPath().orElseThrow();
        List<String> beside = new ArrayList<>();
        for (String name : CometCompanionGates.thermoRawWindows().fileNames()) {
            if (Files.isRegularFile(executable.resolveSibling(name))) {
                beside.add(name);
            }
        }
        beside.sort(null);
        row.observe("thermoCompanionsBesideComet", beside);
        assertTrue(
                MatrixSupport.capabilityIds(comet).contains(ToolCapability.THERMO_RAW_WINDOWS.id()),
                () ->
                        "THERMO_RAW_WINDOWS is not advertised: "
                                + MatrixSupport.capabilityIds(comet));
        assertFalse(
                unconfirmed.contains(ToolCapability.THERMO_RAW_WINDOWS.id()),
                "the probe did not confirm THERMO_RAW_WINDOWS");
        assertEquals(
                CometCompanionGates.thermoRawWindows().fileNames().size(),
                beside.size(),
                () -> "the Thermo companions beside " + executable + ": " + beside);
    }

    /** The RAW file as provenance records it. */
    private static void rawInProvenance(Path run, Path raw) throws IOException {
        ProvenanceManifest manifest =
                ManifestReader.readFrom(new RunLayout(run).provenanceJsonFile());
        List<FileRecord> inputs =
                manifest.files().stream()
                        .filter(file -> file.direction() == FileDirection.INPUT)
                        .filter(file -> file.path().equals(raw))
                        .toList();
        assertEquals(1, inputs.size(), () -> "input records naming " + raw + ": " + inputs);
        assertEquals(
                MatrixSupport.sha256(raw),
                inputs.get(0).hashes().sha256(),
                "the RAW file's recorded SHA-256");
    }

    /** {@code spectrum_query} elements in the run's one pepXML, counted here. */
    static long spectrumQueries(Path run) throws IOException {
        List<Path> pepxml;
        try (Stream<Path> walked = Files.walk(run.resolve("outputs"))) {
            pepxml =
                    walked.filter(Files::isRegularFile)
                            .filter(
                                    path ->
                                            String.valueOf(path.getFileName())
                                                    .toLowerCase(Locale.ROOT)
                                                    .endsWith(".pep.xml"))
                            .toList();
        }
        assertEquals(1, pepxml.size(), () -> "one pepXML: " + pepxml);
        long queries = 0;
        try (BufferedReader reader =
                Files.newBufferedReader(pepxml.get(0), StandardCharsets.ISO_8859_1)) {
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                int at = line.indexOf("<spectrum_query ");
                while (at >= 0) {
                    queries++;
                    at = line.indexOf("<spectrum_query ", at + 1);
                }
            }
        }
        return queries;
    }

    /**
     * The named directory as the run sees it: exactly one {@code *.raw}, searched where it is, and
     * exactly one {@code *.fasta}, with the matrix's digest over both as found.
     */
    static Fixture fixture(Path directory) throws IOException {
        assertTrue(Files.isDirectory(directory), directory + " is not a directory");
        List<Path> raws = new ArrayList<>();
        List<Path> fastas = new ArrayList<>();
        try (Stream<Path> listed = Files.list(directory)) {
            for (Path file : listed.sorted().toList()) {
                String name = String.valueOf(file.getFileName()).toLowerCase(Locale.ROOT);
                if (!Files.isRegularFile(file)) {
                    continue;
                }
                if (name.endsWith(".raw")) {
                    raws.add(file.toAbsolutePath());
                } else if (name.endsWith(".fasta")) {
                    fastas.add(file.toAbsolutePath());
                }
            }
        }
        assertEquals(1, raws.size(), () -> directory + " must hold exactly one *.raw: " + raws);
        assertEquals(
                1, fastas.size(), () -> directory + " must hold exactly one *.fasta: " + fastas);
        List<Path> read = new ArrayList<>(raws);
        read.addAll(fastas);
        read.sort(
                (left, right) ->
                        String.valueOf(left.getFileName())
                                .compareTo(String.valueOf(right.getFileName())));
        StringBuilder lines = new StringBuilder();
        Map<String, Object> files = new LinkedHashMap<>();
        for (Path file : read) {
            String sha = MatrixSupport.sha256(file);
            lines.append(sha).append("  ").append(file.getFileName()).append('\n');
            files.put(String.valueOf(file.getFileName()), sha);
        }
        String digest = MatrixSupport.sha256Of(lines.toString().getBytes(StandardCharsets.UTF_8));
        return new Fixture(digest, List.copyOf(raws), fastas.get(0), files);
    }

    /**
     * {@code D-019}'s values from the committed parameter set: {@code name = value} lines, {@code
     * #} comments, in file order.
     */
    static Map<String, String> parameters(Path file) throws IOException {
        Map<String, String> values = new LinkedHashMap<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String text = line.split("#", 2)[0].strip();
            if (text.isEmpty()) {
                continue;
            }
            int equals = text.indexOf('=');
            assertTrue(equals > 0, () -> file + ": not a name = value line: " + line);
            String name = text.substring(0, equals).strip();
            assertFalse(values.containsKey(name), () -> file + ": " + name + " set twice");
            values.put(name, text.substring(equals + 1).strip());
        }
        assertEquals(D019_VALUES, values.size(), () -> file + " must set D-019's seven: " + values);
        return values;
    }
}
