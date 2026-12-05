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

package org.cometgui.workflow.steps;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.cometgui.domain.run.AttemptOutcome;
import org.cometgui.domain.run.IndexMode;
import org.cometgui.domain.tools.HostOperatingSystem;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.params.comet.model.DecoySource;
import org.cometgui.params.comet.model.ValueOrigin;
import org.cometgui.params.percolator.PercolatorSettings;
import org.cometgui.params.percolator.resolution.DownstreamStage;
import org.cometgui.provenance.manifest.FileDirection;
import org.cometgui.provenance.manifest.FileRecord;
import org.cometgui.provenance.manifest.ProvenanceManifest;
import org.cometgui.provenance.manifest.ProvenanceStatus;
import org.cometgui.tools.percolator.PoutCommandLineRepair;
import org.cometgui.tools.percolator.SyntheticPin;
import org.cometgui.workflow.engine.DeclaredFile;
import org.cometgui.workflow.engine.ReuseRefusedException;
import org.cometgui.workflow.engine.RunRequest;
import org.cometgui.workflow.engine.RunResult;
import org.cometgui.workflow.engine.StepAction;
import org.cometgui.workflow.engine.StepContext;
import org.cometgui.workflow.engine.StepDeclaration;
import org.cometgui.workflow.engine.StepStateListener;
import org.cometgui.workflow.state.EngineStep;
import org.cometgui.workflow.state.StepState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * {@code run-percolator} on a Windows host in code page 1252, with a stand-in Percolator that
 * writes release run 13's pout XML (Phase 16 unit 10e, the owner's option B of 2026-12-03): the
 * original kept byte for byte under a name that says so, the repaired copy where every reader
 * looks, both recorded with their digests, and the converter's input the copy. The repair rule is
 * injected ({@code PoutCommandLineRepair.on(WINDOWS, "Cp1252")}); everything else -- the pre-run
 * checks, the process service, the file system -- is this POSIX host's, so this is the stage's own
 * behaviour on Windows bytes, not a Windows run. The fixture is {@code cometgui-tools}' (its test
 * class says how it was made from run 13's log), read from that module's directory.
 */
@EnabledOnOs(
        value = {OS.LINUX, OS.MAC},
        disabledReason = "the stand-in Percolator is a POSIX shell script")
class PercolatorXmlRepairStageTest {

    private static final Path RUN13 =
            Path.of("..", "cometgui-tools", "src", "test", "resources", "fixtures")
                    .resolve("pout-command-line")
                    .resolve("run13-targets.pout.xml");

    private static final PoutCommandLineRepair WINDOWS_1252 =
            PoutCommandLineRepair.on(HostOperatingSystem.WINDOWS, "Cp1252");

    private static final String PREFIX = SyntheticPin.DECOY_PROTEIN_PREFIX;

    /** Does nothing and declares nothing: stands in for a Comet step. */
    private record Nothing() implements StepAction {

        @Override
        public StepDeclaration declaration() {
            return StepDeclaration.NOTHING;
        }

        @Override
        public void execute(StepContext context) {}
    }

    /** Stands in for {@code merge-pin}: writes the merged PIN, declared as its output. */
    private record WriteMergedPin(Path merged, String text) implements StepAction {

        @Override
        public StepDeclaration declaration() {
            return new StepDeclaration(
                    List.of(DeclaredFile.output(RunDeclarations.MERGED_PIN, merged)), List.of());
        }

        @Override
        public void execute(StepContext context) throws IOException {
            Files.writeString(merged, text, StandardCharsets.US_ASCII);
        }
    }

    private record Ran(PreparedRun prepared, RunResult result, Path out) {}

    /** A search with Limelight enabled, run up to Percolator with this pout XML written. */
    private static Ran run(Path directory, PoutCommandLineRepair repair, Path xml)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        FakeSearch search = FakeSearch.create(directory);
        Path percolator =
                FakePercolator.write(
                        search.root().resolve("bin/percolator"),
                        FakePercolator.Behaviour.normal().writingXmlFrom(xml));
        try (RealProject project = RealProject.create(search.project(), repair)) {
            ToolOffer offer =
                    FakePercolator.offer(
                            percolator,
                            "3.07.1",
                            ToolOrigin.MANAGED,
                            FakePercolator.EVERY,
                            List.of());
            PreparedRun prepared =
                    project.prepare(
                            new SearchRequest(
                                    search.model(DecoySource.COMET_INTERNAL_CONCATENATED)
                                            .withText("decoy_prefix", PREFIX, ValueOrigin.USER),
                                    search.spectra(),
                                    search.selection(),
                                    IndexMode.NONE,
                                    Optional.of(
                                            FakePercolator.choice(
                                                    offer,
                                                    List.of(offer),
                                                    EnumSet.of(
                                                            DownstreamStage.LIMELIGHT_CONVERSION),
                                                    PercolatorSettings.defaults()))));
            Map<EngineStep, StepAction> actions = new EnumMap<>(prepared.actions());
            actions.put(EngineStep.RUN_COMET, new Nothing());
            actions.put(EngineStep.VALIDATE_COMET_OUTPUTS, new Nothing());
            actions.put(
                    EngineStep.MERGE_PIN,
                    new WriteMergedPin(
                            prepared.layout().mergedPinFile(),
                            SyntheticPin.of(64, SyntheticPin.PROBE_SEED)));
            RunResult result =
                    project.engine()
                            .start(
                                    new RunRequest(
                                            project.store(),
                                            project.lock(),
                                            prepared.layout(),
                                            prepared.plan(),
                                            prepared.inputs(),
                                            java.util.Set.of(),
                                            actions,
                                            RealProject.application(),
                                            prepared.settings()),
                                    StepStateListener.NONE)
                            .await(RealProject.RUN_BOUND)
                            .orElseThrow();
            return new Ran(prepared, result, prepared.percolatorOutputDirectory().orElseThrow());
        }
    }

    private static Map<String, FileRecord> byRole(
            ProvenanceManifest manifest, FileDirection direction) {
        Map<String, FileRecord> files = new TreeMap<>();
        for (FileRecord file : manifest.files()) {
            if (file.direction() == direction && file.role().startsWith("percolator-pout")) {
                files.put(file.role(), file);
            }
        }
        return files;
    }

    @Test
    @DisplayName(
            "Windows 1252, run 13's bytes: the original kept as pout.percolator-original.xml, the"
                    + " repaired copy at pout.xml, both recorded with their digests, the element"
                    + " and the code page in the record, and the converter's input the copy")
    void run13sDocumentIsRepairedAndRecorded(@TempDir Path directory)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        byte[] percolatorWrote = Files.readAllBytes(RUN13);
        PoutCommandLineRepair.Repaired expected =
                (PoutCommandLineRepair.Repaired) WINDOWS_1252.judge(RUN13, percolatorWrote);
        Ran ran = run(directory, WINDOWS_1252, RUN13);
        assertEquals(
                AttemptOutcome.SUCCEEDED,
                ran.result().outcome(),
                () -> ran.result().failures().toString());
        Path out = ran.out();
        Path copy = out.resolve("pout.xml");
        Path original = out.resolve("pout.percolator-original.xml");
        ProvenanceManifest manifest = RunEvidence.manifest(ran.prepared().layout());
        Map<String, FileRecord> outputs = byRole(manifest, FileDirection.OUTPUT);
        Map<String, FileRecord> inputs = byRole(manifest, FileDirection.INPUT);
        Map<String, String> ranDetails =
                RunEvidence.finished(ran.prepared().layout(), EngineStep.RUN_PERCOLATOR);
        Map<String, String> parsed =
                RunEvidence.finished(ran.prepared().layout(), EngineStep.PARSE_PERCOLATOR);
        Map<String, String> settings = manifest.settings();
        assertAll(
                () ->
                        assertEquals(
                                List.of(
                                        "decoy-peptides.tsv",
                                        "decoy-psms.tsv",
                                        "peptides.tsv",
                                        "pout.percolator-original.xml",
                                        "pout.xml",
                                        "psms.tsv",
                                        "weights.txt"),
                                RunEvidence.listing(out)),
                () ->
                        assertArrayEquals(
                                percolatorWrote,
                                Files.readAllBytes(original),
                                "Percolator's original, byte for byte"),
                () -> assertArrayEquals(expected.copy(), Files.readAllBytes(copy), "the copy"),
                () ->
                        assertTrue(
                                Files.readString(copy, StandardCharsets.UTF_8)
                                        .contains("\\prot\u00E9omique run\\")),
                () ->
                        assertFalse(
                                Files.getPosixFilePermissions(original)
                                        .contains(PosixFilePermission.OWNER_WRITE),
                                "the original is read-only like every raw output"),
                () ->
                        assertFalse(
                                Files.getPosixFilePermissions(copy)
                                        .contains(PosixFilePermission.OWNER_WRITE)),
                () ->
                        assertEquals(
                                List.of("percolator-pout-xml", "percolator-pout-xml-original"),
                                List.copyOf(outputs.keySet())),
                () -> assertEquals(original, outputs.get("percolator-pout-xml-original").path()),
                () ->
                        assertEquals(
                                RealComet.sha256(original),
                                outputs.get("percolator-pout-xml-original").hashes().sha256()),
                () ->
                        assertEquals(
                                ProvenanceStatus.COMPLETED,
                                outputs.get("percolator-pout-xml-original").status()),
                () -> assertEquals(copy, outputs.get("percolator-pout-xml").path()),
                () ->
                        assertEquals(
                                RealComet.sha256(copy),
                                outputs.get("percolator-pout-xml").hashes().sha256()),
                () ->
                        assertEquals(
                                List.of("percolator-pout-xml"),
                                List.copyOf(inputs.keySet()),
                                "parse-percolator reads the copy, never the original"),
                () -> assertEquals(copy, inputs.get("percolator-pout-xml").path()),
                () ->
                        assertEquals(
                                copy,
                                RunResultFiles.percolatorXml(ran.prepared().layout()),
                                "the Limelight converter's input is the file at pout.xml"),
                () ->
                        assertEquals(
                                original,
                                RunResultFiles.percolatorXmlOriginal(ran.prepared().layout())),
                () -> assertEquals("percolator-pout-xml", RunResultFiles.POUT_XML_ROLE),
                () ->
                        assertEquals(
                                "percolator-pout-xml-original",
                                RunResultFiles.POUT_XML_ORIGINAL_ROLE),
                () -> RunEvidence.assertDetail(ranDetails, "pout.repair", "repaired"),
                () -> RunEvidence.assertDetail(ranDetails, "pout.repair.element", "command_line"),
                () -> RunEvidence.assertDetail(ranDetails, "pout.repair.code-page", "Cp1252"),
                () -> RunEvidence.assertDetail(ranDetails, "pout.repair.charset", "windows-1252"),
                () ->
                        RunEvidence.assertDetail(
                                ranDetails, "pout.repair.original", original.toString()),
                () ->
                        RunEvidence.assertDetail(
                                ranDetails,
                                "pout.repair.original-sha256",
                                RealComet.sha256(original)),
                () -> RunEvidence.assertDetail(ranDetails, "pout.repair.copy", copy.toString()),
                () ->
                        RunEvidence.assertDetail(
                                ranDetails, "pout.repair.copy-sha256", RealComet.sha256(copy)),
                () ->
                        RunEvidence.assertDetail(
                                ranDetails, "pout.repair.command-line", expected.commandLine()),
                () -> RunEvidence.assertDetail(ranDetails, "outputs.count", "6"),
                () -> RunEvidence.assertDetail(parsed, "pout.psms", "64"),
                () ->
                        assertEquals(
                                "Cp1252",
                                settings.get(PercolatorProvenance.POUT_XML_REPAIR_CODE_PAGE)),
                () ->
                        assertEquals(
                                "command_line",
                                settings.get(PercolatorProvenance.POUT_XML_REPAIR_ELEMENT)),
                () ->
                        assertEquals(
                                original.toString(),
                                settings.get(PercolatorProvenance.POUT_XML_REPAIR_ORIGINAL)),
                () ->
                        assertTrue(
                                settings.get(PercolatorProvenance.POUT_XML_REPAIR)
                                        .contains(
                                                "every reader of the pout XML, the Limelight"
                                                        + " converter included, reads "
                                                        + copy),
                                settings.get(PercolatorProvenance.POUT_XML_REPAIR)));
    }

    @Test
    @DisplayName(
            "Windows 1252, a document already UTF-8: NOT NEEDED, no copy written, no original"
                    + " recorded, pout.xml Percolator's own")
    void aUtf8DocumentIsLeftAlone(@TempDir Path directory)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        String text =
                Files.readString(RUN13, StandardCharsets.ISO_8859_1)
                        .replace("prot\u00E9omique", "proteomique");
        Path ascii =
                Files.writeString(
                        directory.resolve("ascii.pout.xml"), text, StandardCharsets.ISO_8859_1);
        Ran ran = run(Files.createDirectories(directory.resolve("search")), WINDOWS_1252, ascii);
        assertEquals(
                AttemptOutcome.SUCCEEDED,
                ran.result().outcome(),
                () -> ran.result().failures().toString());
        Path out = ran.out();
        ProvenanceManifest manifest = RunEvidence.manifest(ran.prepared().layout());
        Map<String, String> ranDetails =
                RunEvidence.finished(ran.prepared().layout(), EngineStep.RUN_PERCOLATOR);
        assertAll(
                () -> assertFalse(Files.exists(out.resolve("pout.percolator-original.xml"))),
                () ->
                        assertFalse(
                                RunEvidence.listing(out).contains("pout.percolator-original.xml")),
                () ->
                        assertArrayEquals(
                                Files.readAllBytes(ascii),
                                Files.readAllBytes(out.resolve("pout.xml"))),
                () ->
                        assertEquals(
                                List.of("percolator-pout-xml"),
                                List.copyOf(byRole(manifest, FileDirection.OUTPUT).keySet())),
                () ->
                        RunEvidence.assertDetail(
                                ranDetails, "pout.repair", "not needed: already UTF-8 throughout"),
                () ->
                        assertEquals(
                                "Cp1252",
                                manifest.settings()
                                        .get(PercolatorProvenance.POUT_XML_REPAIR_CODE_PAGE)));
    }

    @Test
    @DisplayName(
            "Windows 1252, an invalid byte outside the element: run-percolator fails plainly,"
                    + " naming the file; nothing is written")
    void anInvalidByteOutsideFailsPlainly(@TempDir Path directory)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        byte[] damaged = Files.readAllBytes(RUN13);
        damaged[damaged.length - 2] = (byte) 0xE9;
        Path xml = Files.write(directory.resolve("damaged.pout.xml"), damaged);
        Ran ran = run(Files.createDirectories(directory.resolve("search")), WINDOWS_1252, xml);
        Path copy = ran.out().resolve("pout.xml");
        String failure = ran.result().failures().get(EngineStep.RUN_PERCOLATOR);
        assertAll(
                () -> assertEquals(AttemptOutcome.FAILED, ran.result().outcome()),
                () ->
                        assertEquals(
                                StepState.FAILED,
                                ran.result().states().get(EngineStep.RUN_PERCOLATOR)),
                () ->
                        assertTrue(
                                failure.startsWith(
                                        "CometGUI cannot use the Percolator XML file "
                                                + copy
                                                + ": byte 0xE9"),
                                failure),
                () -> assertFalse(Files.exists(ran.out().resolve("pout.percolator-original.xml"))),
                () ->
                        assertArrayEquals(
                                damaged, Files.readAllBytes(copy), "left as Percolator wrote it"));
    }

    @Test
    @DisplayName(
            "never off Windows: run 13's bytes on Linux are left alone, nothing is recorded about a"
                    + " repair, and the pout reader fails on them as before")
    void neverOffWindows(@TempDir Path directory)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        Ran ran =
                run(
                        directory,
                        PoutCommandLineRepair.on(HostOperatingSystem.LINUX, "Cp1252"),
                        RUN13);
        ProvenanceManifest manifest = RunEvidence.manifest(ran.prepared().layout());
        Map<String, String> ranDetails =
                RunEvidence.finished(ran.prepared().layout(), EngineStep.RUN_PERCOLATOR);
        assertAll(
                () ->
                        assertEquals(
                                StepState.SUCCEEDED,
                                ran.result().states().get(EngineStep.RUN_PERCOLATOR)),
                () ->
                        assertEquals(
                                StepState.FAILED,
                                ran.result().states().get(EngineStep.PARSE_PERCOLATOR)),
                () ->
                        assertTrue(
                                ran.result()
                                        .failures()
                                        .get(EngineStep.PARSE_PERCOLATOR)
                                        .contains("is not well-formed XML"),
                                ran.result().failures().toString()),
                () ->
                        assertArrayEquals(
                                Files.readAllBytes(RUN13),
                                Files.readAllBytes(ran.out().resolve("pout.xml"))),
                () -> assertFalse(Files.exists(ran.out().resolve("pout.percolator-original.xml"))),
                () -> assertFalse(ranDetails.containsKey("pout.repair")),
                () ->
                        assertTrue(
                                manifest.settings().keySet().stream()
                                        .noneMatch(
                                                key ->
                                                        key.startsWith(
                                                                "percolator.pout-xml-repair")),
                                manifest.settings().keySet().toString()),
                () ->
                        assertFalse(
                                ran
                                        .prepared()
                                        .actions()
                                        .get(EngineStep.RUN_PERCOLATOR)
                                        .declaration()
                                        .files()
                                        .stream()
                                        .anyMatch(DeclaredFile::optional),
                                "the declaration is what it always was"));
    }

    /** One attempt of the run up to Percolator, with these actions and these steps forced. */
    private static RunResult attempt(
            RealProject project,
            PreparedRun prepared,
            Map<EngineStep, StepAction> actions,
            java.util.Set<EngineStep> forced)
            throws IOException, InterruptedException, ReuseRefusedException {
        return project.engine()
                .start(
                        new RunRequest(
                                project.store(),
                                project.lock(),
                                prepared.layout(),
                                prepared.plan(),
                                prepared.inputs(),
                                forced,
                                actions,
                                RealProject.application(),
                                prepared.settings()),
                        StepStateListener.NONE)
                .await(RealProject.RUN_BOUND)
                .orElseThrow();
    }

    @Test
    @DisplayName(
            "Windows 1252, run-percolator run again in a second attempt: the first attempt's"
                    + " read-only outputs and original are deleted under Windows' delete, which"
                    + " refuses a read-only file, and the repair is made again (Phase 16 unit 16d)")
    void aRetryDeletesTheReadOnlyOriginal(@TempDir Path directory)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        byte[] percolatorWrote = Files.readAllBytes(RUN13);
        PoutCommandLineRepair.Repaired expected =
                (PoutCommandLineRepair.Repaired) WINDOWS_1252.judge(RUN13, percolatorWrote);
        FakeSearch search = FakeSearch.create(directory);
        Path percolator =
                FakePercolator.write(
                        search.root().resolve("bin/percolator"),
                        FakePercolator.Behaviour.normal().writingXmlFrom(RUN13));
        WindowsDelete windows = new WindowsDelete();
        try (RealProject project = RealProject.create(search.project(), WINDOWS_1252)) {
            ToolOffer offer =
                    FakePercolator.offer(
                            percolator,
                            "3.07.1",
                            ToolOrigin.MANAGED,
                            FakePercolator.EVERY,
                            List.of());
            PreparedRun prepared =
                    project.prepare(
                            new SearchRequest(
                                    search.model(DecoySource.COMET_INTERNAL_CONCATENATED)
                                            .withText("decoy_prefix", PREFIX, ValueOrigin.USER),
                                    search.spectra(),
                                    search.selection(),
                                    IndexMode.NONE,
                                    Optional.of(
                                            FakePercolator.choice(
                                                    offer,
                                                    List.of(offer),
                                                    EnumSet.of(
                                                            DownstreamStage.LIMELIGHT_CONVERSION),
                                                    PercolatorSettings.defaults()))));
            Map<EngineStep, StepAction> actions = new EnumMap<>(prepared.actions());
            actions.put(EngineStep.RUN_COMET, new Nothing());
            actions.put(EngineStep.VALIDATE_COMET_OUTPUTS, new Nothing());
            actions.put(
                    EngineStep.MERGE_PIN,
                    new WriteMergedPin(
                            prepared.layout().mergedPinFile(),
                            SyntheticPin.of(64, SyntheticPin.PROBE_SEED)));
            actions.put(
                    EngineStep.RUN_PERCOLATOR,
                    ((PercolatorSteps.RunPercolator) actions.get(EngineStep.RUN_PERCOLATOR))
                            .deletingWith(windows));
            RunResult first = attempt(project, prepared, actions, java.util.Set.of());
            assertEquals(
                    AttemptOutcome.SUCCEEDED, first.outcome(), () -> first.failures().toString());
            Path out = prepared.percolatorOutputDirectory().orElseThrow();
            Path original = out.resolve("pout.percolator-original.xml");
            Path copy = out.resolve("pout.xml");
            assertAll(
                    "the first attempt left its files read-only, as every raw output is",
                    () -> assertTrue(Files.exists(original)),
                    () ->
                            assertFalse(
                                    Files.getPosixFilePermissions(original)
                                            .contains(PosixFilePermission.OWNER_WRITE)),
                    () ->
                            assertFalse(
                                    Files.getPosixFilePermissions(copy)
                                            .contains(PosixFilePermission.OWNER_WRITE)));

            RunResult second =
                    attempt(
                            project,
                            prepared,
                            actions,
                            java.util.Set.of(EngineStep.RUN_PERCOLATOR));
            Map<String, String> ranDetails =
                    RunEvidence.finished(prepared.layout(), EngineStep.RUN_PERCOLATOR);
            assertAll(
                    () ->
                            assertEquals(
                                    AttemptOutcome.SUCCEEDED,
                                    second.outcome(),
                                    () -> second.failures().toString()),
                    () -> assertEquals(List.of(), windows.refused(), "nothing refused"),
                    () ->
                            assertEquals(
                                    2,
                                    project.runner().launchesOf(percolator).size(),
                                    "Percolator ran again in the second attempt"),
                    () ->
                            assertArrayEquals(
                                    percolatorWrote,
                                    Files.readAllBytes(original),
                                    "the second attempt's original, byte for byte"),
                    () -> assertArrayEquals(expected.copy(), Files.readAllBytes(copy)),
                    () ->
                            assertFalse(
                                    Files.getPosixFilePermissions(original)
                                            .contains(PosixFilePermission.OWNER_WRITE),
                                    "read-only again"),
                    () ->
                            assertFalse(
                                    Files.getPosixFilePermissions(copy)
                                            .contains(PosixFilePermission.OWNER_WRITE)),
                    () -> RunEvidence.assertDetail(ranDetails, "pout.repair", "repaired"),
                    () ->
                            RunEvidence.assertDetail(
                                    ranDetails,
                                    "pout.repair.original-sha256",
                                    RealComet.sha256(original)));
        }
    }
}
