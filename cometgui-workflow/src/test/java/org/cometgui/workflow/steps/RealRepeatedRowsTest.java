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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.cometgui.domain.log.LogMessage;
import org.cometgui.domain.log.MessageSeverity;
import org.cometgui.domain.run.AttemptOutcome;
import org.cometgui.domain.run.IndexMode;
import org.cometgui.domain.run.RunIdentity;
import org.cometgui.domain.run.RunLayout;
import org.cometgui.domain.tools.ToolCapability;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.params.comet.model.DecoySource;
import org.cometgui.params.percolator.PercolatorSettings;
import org.cometgui.params.percolator.resolution.DownstreamStage;
import org.cometgui.params.percolator.resolution.PercolatorResolver;
import org.cometgui.provenance.events.ProvenanceEvent;
import org.cometgui.provenance.events.ProvenanceEventType;
import org.cometgui.workflow.engine.ReuseRefusedException;
import org.cometgui.workflow.engine.RunRequest;
import org.cometgui.workflow.engine.RunResult;
import org.cometgui.workflow.engine.StepStateListener;
import org.cometgui.workflow.limelight.LimelightConversions;
import org.cometgui.workflow.limelight.LimelightReadiness;
import org.cometgui.workflow.limelight.LimelightRefusal;
import org.cometgui.workflow.state.EngineStep;
import org.cometgui.workflow.storage.LimelightSettingsStore;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * {@code R-CMT-06}, specification revision 22 (the owner's ruling on Phase 14's {@code E5}),
 * against REAL runs: both pinned Comet releases search the two K562 files and {@link
 * IdentifiedOnlyCut} -- identified proteins only, NOT FOR RATES; it holds {@code P38159} and {@code
 * Q96E39} -- at Comet's default of five results per spectrum, Percolator 3.07.1 rescores with
 * Limelight conversion enabled, and the REAL converter v2.8.1 converts the run, then a Percolator
 * rerun of it.
 *
 * <p>On this input Comet lists {@code GGHM[15.9949]DDGGYSMNFNMSSSR} twice for scan 11483 of {@code
 * K562_3} at charge 2: PIN ranks 1 (XCorr 0.248) and 3 (XCorr 0.239), with the oxidation on residue
 * 11 at rank 2 between them. Measured by tier 1 and again here, from both releases, it is the only
 * repeat on this input. These tests hold the product to exactly that drop: if Comet stops producing
 * the repeat, they say so. Everything is counted here, independently: the repeats from the per-file
 * PINs by {@link RepeatedPinRows}, the files' digests by this test, the Limelight XML's Comet
 * scores by this test's own StAX reader.
 */
@EnabledOnOs(
        value = OS.LINUX,
        disabledReason =
                "only the linux/x86-64 Comet and Percolator binaries have ever been executed in"
                        + " this project")
class RealRepeatedRowsTest {

    /** The row left out, and the row it repeats. */
    private static final String REPEAT = "k562_3_11483_2_3 repeats k562_3_11483_2_1";

    /** The words the run says, for that row. */
    private static final String IN_WORDS =
            "Comet listed the same peptide, GGHM[15.9949]DDGGYSMNFNMSSSR, twice for one spectrum"
                    + " -- scan 11483 at charge 2 in k562_3.mzML -- with two different scores."
                    + " CometGUI kept the first listing (rank 1) and left the second (rank 3) out"
                    + " before Percolator, so the spectrum is scored once for that peptide. Comet's"
                    + " own files are unchanged.";

    @TempDir private static Path scratch;

    private static final Map<String, Outcome> OUTCOMES = new TreeMap<>();

    private static final List<RealProject> PROJECTS = new ArrayList<>();

    /** What one release's runs left. */
    private record Outcome(
            RealProject project,
            PreparedRun prepared,
            RunResult result,
            Map<Path, String> cometRecorded,
            Conversion limelight,
            List<String> refusedWithoutCopy,
            List<String> refusedAlteredCopy,
            RunResult rerun,
            RunLayout rerunLayout,
            Conversion rerunLimelight,
            long seconds) {}

    @BeforeAll
    static void searchConvertAndRerun()
            throws IOException,
                    InterruptedException,
                    RunBlockedException,
                    ReuseRefusedException,
                    RerunRefusedException {
        Path root = scratch.toRealPath();
        Path inputs = Files.createDirectories(root.resolve("inputs"));
        List<Path> spectra = RealComet.spectra(inputs);
        Path fasta = IdentifiedOnlyCut.cut(inputs.resolve("identified-only-cut.fasta"));
        Path percolator = RealPercolator.stage3071(root.resolve("bin/percolator-3.07.1"));
        Set<ToolCapability> probed = RealPercolator.probe("3.07.1", percolator);
        ToolOffer offer =
                RealPercolator.offer(
                        "3.07.1",
                        ToolOrigin.MANAGED,
                        percolator,
                        probed,
                        RealPercolator.ADVISORIES_3071);
        Set<DownstreamStage> limelight = EnumSet.of(DownstreamStage.LIMELIGHT_CONVERSION);
        PercolatorChoice choice =
                new PercolatorChoice(
                        new PercolatorSelection(offer, percolator, RealComet.sha256(percolator)),
                        PercolatorSettings.defaults(),
                        limelight,
                        PercolatorResolver.resolve(List.of(offer), limelight));
        Path jar = RealLimelightConversionTest.stageConverter(root);
        for (String release : List.of(RealComet.OLDER, RealComet.NEWER)) {
            long started = System.nanoTime();
            Path comet = RealComet.stageComet(release, root.resolve("bin/comet-" + release));
            RealProject project = RealProject.create(root.resolve("project-" + release));
            PROJECTS.add(project);
            PreparedRun prepared =
                    project.prepare(
                            new SearchRequest(
                                            RealComet.model(
                                                    release,
                                                    fasta,
                                                    DecoySource.COMET_INTERNAL_CONCATENATED,
                                                    4),
                                            spectra,
                                            RealComet.selection(release, comet),
                                            IndexMode.NONE)
                                    .withPercolator(choice));
            RunResult result =
                    project.engine()
                            .start(
                                    new RunRequest(
                                            project.store(),
                                            project.lock(),
                                            prepared.layout(),
                                            prepared.plan(),
                                            prepared.inputs(),
                                            Set.of(),
                                            prepared.actions(),
                                            RealProject.application(),
                                            prepared.settings()),
                                    StepStateListener.NONE)
                            .await(RealProject.RUN_BOUND)
                            .orElseThrow();
            RunLayout layout = prepared.layout();
            RunIdentity identity = project.store().read(layout).identity();
            LimelightConversions conversions =
                    RealLimelightConversionTest.conversions(project, jar);
            // Before anything is converted: the copy gone, then altered, each refused by name.
            Path copy = RepeatedRows.directory(layout).resolve("k562_3.pep.xml");
            Path aside = root.resolve("aside-" + release + ".pep.xml");
            List<String> withoutCopy = List.of();
            List<String> alteredCopy = List.of();
            if (Files.isRegularFile(copy)) {
                Files.move(copy, aside);
                withoutCopy = refusals(conversions, layout, identity);
                Files.copy(aside, copy);
                Files.writeString(
                        copy, " ", StandardCharsets.ISO_8859_1, StandardOpenOption.APPEND);
                alteredCopy = refusals(conversions, layout, identity);
                Files.move(aside, copy, StandardCopyOption.REPLACE_EXISTING);
            }
            Conversion converted = convert(conversions, layout, identity);
            // A Percolator rerun of the run, with another seed: it reuses the merge, and so the
            // merge's copy.
            PercolatorRerun rerun = new PercolatorRerun(project.hashes());
            DerivedRun derived =
                    rerun.prepare(
                            project.store(),
                            project.lock(),
                            layout,
                            new PercolatorChoice(
                                    choice.selection(),
                                    PercolatorSettings.defaults().withRandomSeed(7),
                                    choice.enabledStages(),
                                    choice.resolution()),
                            RealProject.application());
            RunResult rerunResult =
                    rerun.start(project.engine(), derived, StepStateListener.NONE)
                            .await(RealProject.RUN_BOUND)
                            .orElseThrow();
            RunIdentity derivedIdentity = project.store().read(derived.layout()).identity();
            Conversion rerunConverted = convert(conversions, derived.layout(), derivedIdentity);
            OUTCOMES.put(
                    release,
                    new Outcome(
                            project,
                            prepared,
                            result,
                            cometRecorded(layout),
                            converted,
                            withoutCopy,
                            alteredCopy,
                            rerunResult,
                            derived.layout(),
                            rerunConverted,
                            (System.nanoTime() - started) / 1_000_000_000L));
        }
    }

    @AfterAll
    static void cleanUp() throws IOException {
        for (RealProject project : PROJECTS) {
            project.close();
        }
    }

    /** A conversion's file, or why it was not made: kept, so each test says what it needs. */
    private record Conversion(Optional<Path> file, String failure) {

        Path required() {
            return file.orElseThrow(() -> new AssertionError("the conversion failed: " + failure));
        }
    }

    private static Conversion convert(
            LimelightConversions conversions, RunLayout layout, RunIdentity identity) {
        try {
            return new Conversion(
                    Optional.of(
                            conversions
                                    .convert(
                                            layout,
                                            identity,
                                            LimelightSettingsStore.read(layout),
                                            Optional.empty())
                                    .output()
                                    .file()),
                    "");
        } catch (IOException | RuntimeException failed) {
            return new Conversion(Optional.empty(), String.valueOf(failed));
        }
    }

    private static List<String> refusals(
            LimelightConversions conversions, RunLayout layout, RunIdentity identity)
            throws IOException {
        LimelightReadiness readiness =
                conversions.check(
                        layout, identity, LimelightSettingsStore.read(layout), Optional.empty());
        return readiness.refusals().stream().map(LimelightRefusal::message).toList();
    }

    /** What run-comet recorded for each Comet output it wrote, before merge-pin ran. */
    private static Map<Path, String> cometRecorded(RunLayout layout) throws IOException {
        Map<Path, String> recorded = new LinkedHashMap<>();
        for (ProvenanceEvent event : RunEvidence.events(layout)) {
            Map<String, String> payload = event.payload();
            if (event.type() == ProvenanceEventType.FILE_HASHED
                    && EngineStep.RUN_COMET.id().equals(payload.get(ProvenanceEvent.STAGE_KEY))
                    && "output".equals(payload.get("direction"))) {
                recorded.put(
                        Path.of(payload.get(ProvenanceEvent.FILE_PATH_KEY)),
                        payload.get(ProvenanceEvent.FILE_SHA256_KEY));
            }
        }
        return recorded;
    }

    private static Outcome outcome(String release) {
        Outcome outcome = OUTCOMES.get(release);
        assertEquals(
                AttemptOutcome.SUCCEEDED,
                outcome.result().outcome(),
                () -> outcome.result().failures().toString());
        return outcome;
    }

    private static List<Path> perFilePins(RunLayout layout) {
        return List.of(layout.pinFile("k562_3"), layout.pinFile("k562_4"));
    }

    private static List<String> dataLines(Path pin) throws IOException {
        List<String> lines = Files.readAllLines(pin, StandardCharsets.ISO_8859_1);
        return lines.subList(1, lines.size());
    }

    @ParameterizedTest(name = "Comet {0}")
    @ValueSource(strings = {RealComet.OLDER, RealComet.NEWER})
    @DisplayName(
            "the merge leaves out exactly the one repeat, the rank-3 row of scan 11483, records it"
                    + " with the count, and keeps every other row; found again here from the"
                    + " per-file PINs")
    void exactlyTheRepeatIsLeftOut(String release) throws IOException {
        Outcome outcome = outcome(release);
        RunLayout layout = outcome.prepared().layout();
        List<Path> pins = perFilePins(layout);
        assertEquals(
                List.of(),
                RepeatedPinRows.atTwoCharges(pins),
                "one peptide at two charges for one scan: outside the ruling, STOP and report");
        assertEquals(List.of(REPEAT), RepeatedPinRows.in(pins), "the repeats, counted here");
        Map<String, String> merge = RunEvidence.finished(layout, EngineStep.MERGE_PIN);
        String row = RepeatedRows.DROPPED_PREFIX + "001.";
        long read = dataLines(pins.get(0)).size() + (long) dataLines(pins.get(1)).size();
        List<String> merged = dataLines(layout.mergedPinFile());
        assertAll(
                () -> assertEquals("1", merge.get(RepeatedRows.DROPPED_ROWS)),
                () -> assertEquals(pins.get(0).toString(), merge.get(row + RepeatedRows.FILE)),
                () ->
                        assertEquals(
                                scratch.toRealPath().resolve("inputs/k562_3.mzML").toString(),
                                merge.get(row + RepeatedRows.SPECTRUM_FILE)),
                () -> assertEquals("11483", merge.get(row + RepeatedRows.SCAN)),
                () -> assertEquals("2", merge.get(row + RepeatedRows.CHARGE)),
                () ->
                        assertEquals(
                                "R.GGHM[15.9949]DDGGYSMNFNMSSSR.G",
                                merge.get(row + RepeatedRows.PEPTIDE)),
                () -> assertEquals("k562_3_11483_2_3", merge.get(row + RepeatedRows.PSM_ID)),
                () -> assertEquals("3", merge.get(row + RepeatedRows.RANK)),
                () -> assertEquals("target", merge.get(row + RepeatedRows.LABEL)),
                () -> assertEquals("k562_3_11483_2_1", merge.get(row + RepeatedRows.KEPT_PSM_ID)),
                () -> assertEquals("1", merge.get(row + RepeatedRows.KEPT_RANK)),
                () -> assertFalse(merge.containsKey(RepeatedRows.DROPPED_PREFIX + "002.scan")),
                () -> assertEquals(Long.toString(read - 1), merge.get("merge.total-rows")),
                () -> assertEquals(read - 1, merged.size(), "the merged PIN's rows, counted"));
        List<String> ids = merged.stream().map(line -> line.split("\t", 2)[0]).toList();
        assertAll(
                () -> assertFalse(ids.contains("k562_3_11483_2_3"), "the repeat is left out"),
                () -> assertTrue(ids.contains("k562_3_11483_2_1"), "the first listing is kept"),
                () ->
                        assertTrue(
                                ids.contains("k562_3_11483_2_2"),
                                "the same residues oxidised elsewhere are kept"));
        List<String> expected = new ArrayList<>(dataLines(pins.get(0)));
        expected.addAll(dataLines(pins.get(1)));
        expected.removeIf(line -> line.startsWith("k562_3_11483_2_3\t"));
        assertEquals(expected, merged, "every other row, byte for byte, in order");
    }

    @ParameterizedTest(name = "Comet {0}")
    @ValueSource(strings = {RealComet.OLDER, RealComet.NEWER})
    @DisplayName(
            "Comet's own PIN and pepXML files are byte-identical to what run-comet recorded, after"
                    + " the merge, the copies and two conversions")
    void cometsOwnFilesAreLeftAsWritten(String release) throws IOException {
        Outcome outcome = outcome(release);
        RunLayout layout = outcome.prepared().layout();
        List<Path> files =
                List.of(
                        layout.pinFile("k562_3"),
                        layout.pepXmlFile("k562_3"),
                        layout.pinFile("k562_4"),
                        layout.pepXmlFile("k562_4"));
        assertEquals(Set.copyOf(files), outcome.cometRecorded().keySet(), "run-comet's outputs");
        for (Path file : files) {
            assertEquals(
                    outcome.cometRecorded().get(file),
                    RealComet.sha256(file),
                    file + " changed after run-comet recorded it");
        }
    }

    @ParameterizedTest(name = "Comet {0}")
    @ValueSource(strings = {RealComet.OLDER, RealComet.NEWER})
    @DisplayName(
            "the copy for the converter is in the run directory: K562_3's pepXML without exactly"
                    + " the third hit of scan 11483, K562_4's byte for byte, each recorded with"
                    + " its checksums")
    void theCopyLeavesOutTheRepeatAlone(String release) throws IOException {
        Outcome outcome = outcome(release);
        RunLayout layout = outcome.prepared().layout();
        Path directory = layout.root().resolve("inputs/pepxml");
        List<String> listed;
        try (Stream<Path> files = Files.list(directory)) {
            listed = files.map(file -> String.valueOf(file.getFileName())).sorted().toList();
        }
        assertEquals(List.of("k562_3.pep.xml", "k562_4.pep.xml"), listed);
        String comet3 = Files.readString(layout.pepXmlFile("k562_3"), StandardCharsets.ISO_8859_1);
        String expected3 = withoutThirdHitOf11483(comet3);
        assertAll(
                () ->
                        assertEquals(
                                expected3,
                                Files.readString(
                                        directory.resolve("k562_3.pep.xml"),
                                        StandardCharsets.ISO_8859_1)),
                () ->
                        assertEquals(
                                RealComet.sha256(layout.pepXmlFile("k562_4")),
                                RealComet.sha256(directory.resolve("k562_4.pep.xml"))));
        Map<String, String> merge = RunEvidence.finished(layout, EngineStep.MERGE_PIN);
        assertEquals(directory.toString(), merge.get(RepeatedRows.COPY_DIRECTORY));
        assertEquals("2", merge.get(RepeatedRows.COPIES));
        for (int index = 1; index <= 2; index++) {
            String prefix = RepeatedRows.COPY_PREFIX + "0" + index + ".";
            String base = "k562_" + (index + 2);
            Path copy = directory.resolve(base + ".pep.xml");
            assertEquals(copy.toString(), merge.get(prefix + RepeatedRows.COPY_FILE));
            assertEquals(RealComet.sha256(copy), merge.get(prefix + RepeatedRows.COPY_SHA256));
            assertEquals(
                    layout.pepXmlFile(base).toString(),
                    merge.get(prefix + RepeatedRows.COPY_SOURCE));
            assertEquals(
                    RealComet.sha256(layout.pepXmlFile(base)),
                    merge.get(prefix + RepeatedRows.COPY_SOURCE_SHA256));
            assertEquals(index == 1 ? "1" : "0", merge.get(prefix + RepeatedRows.COPY_REMOVED));
        }
    }

    /**
     * Comet's text without the lines of the third search_hit of the query for scan 11483 at charge
     * 2, cut here by text.
     */
    private static String withoutThirdHitOf11483(String pepXml) {
        int query = pepXml.indexOf("start_scan=\"11483\"");
        assertTrue(query > 0, "the pepXML holds scan 11483");
        assertTrue(
                pepXml.substring(query, pepXml.indexOf('>', query))
                        .contains("assumed_charge=\"2\""));
        int hit = query;
        for (int count = 0; count < 3; count++) {
            hit = pepXml.indexOf("<search_hit ", hit + 1);
        }
        int start = pepXml.lastIndexOf('\n', hit) + 1;
        int close = pepXml.indexOf("</search_hit>", hit);
        int end = pepXml.indexOf('\n', close) + 1;
        assertTrue(
                pepXml.substring(hit, close)
                        .contains("<search_score name=\"xcorr\" value=\"0.2390\"/>"));
        return pepXml.substring(0, start) + pepXml.substring(end);
    }

    @ParameterizedTest(name = "Comet {0}")
    @ValueSource(strings = {RealComet.OLDER, RealComet.NEWER})
    @DisplayName(
            "the run says it in plain words: a warning of merge-pin in the event log, and the"
                    + " same sentence on the console")
    void theRunSaysItInPlainWords(String release) throws IOException {
        Outcome outcome = outcome(release);
        List<String> warnings = new ArrayList<>();
        for (ProvenanceEvent event : RunEvidence.events(outcome.prepared().layout())) {
            if (event.type() == ProvenanceEventType.WARNING_RAISED) {
                warnings.add(
                        event.payload().get(ProvenanceEvent.STAGE_KEY)
                                + ": "
                                + event.payload().get(ProvenanceEvent.MESSAGE_KEY));
            }
        }
        assertEquals(List.of("merge-pin: " + IN_WORDS), warnings);
        List<LogMessage> console = outcome.project().sink().messages();
        assertEquals(
                1,
                console.stream()
                        .filter(
                                line ->
                                        line.text().equals(IN_WORDS)
                                                && line.severity() == MessageSeverity.WARNING
                                                && line.stage()
                                                        .map(tag -> tag.id().equals("merge-pin"))
                                                        .orElse(false))
                        .count(),
                "the console's warning");
    }

    @ParameterizedTest(name = "Comet {0}")
    @ValueSource(strings = {RealComet.OLDER, RealComet.NEWER})
    @DisplayName(
            "the converter is given the copy, so the Limelight XML's Comet scores for scan 11483"
                    + " are the kept row's (XCorr 0.2480, hit rank 1), not the left-out row's"
                    + " (0.2390); a missing or altered copy is refused by name, never replaced"
                    + " by Comet's file")
    void theConverterReadsTheCopy(String release) throws IOException {
        Outcome outcome = outcome(release);
        RunLayout layout = outcome.prepared().layout();
        Path directory = layout.root().resolve("inputs/pepxml");
        assertScores(outcome.limelight().required());
        ProvenanceEvent converting = converting(layout);
        List<String> argv = RealLimelightConversionTest.argv(converting);
        assertTrue(
                RealLimelightConversionTest.adjacent(argv, "-d", "inputs/pepxml"),
                () -> "-d inputs/pepxml, the copy in " + directory + ", in " + argv);
        assertEquals(
                layout.root().toString(),
                converting.payload().get(LimelightConversions.WORKING_DIRECTORY));
        assertEquals(
                List.of(
                        "comet-params",
                        "percolator-xml",
                        "pepxml " + layout.pepXmlFile("k562_3"),
                        "pepxml-for-converter " + directory.resolve("k562_3.pep.xml"),
                        "pepxml " + layout.pepXmlFile("k562_4"),
                        "pepxml-for-converter " + directory.resolve("k562_4.pep.xml"),
                        "fasta"),
                inputs(converting));
        Path copy = directory.resolve("k562_3.pep.xml");
        assertTrue(
                outcome.refusedWithoutCopy().stream()
                        .anyMatch(
                                message ->
                                        message.contains(copy.toString())
                                                && message.contains("does not exist")),
                () -> "the missing copy is refused by name: " + outcome.refusedWithoutCopy());
        assertTrue(
                outcome.refusedAlteredCopy().stream()
                        .anyMatch(
                                message ->
                                        message.contains(copy.toString())
                                                && message.contains("has changed")),
                () -> "the altered copy is refused by name: " + outcome.refusedAlteredCopy());
    }

    @ParameterizedTest(name = "Comet {0}")
    @ValueSource(strings = {RealComet.OLDER, RealComet.NEWER})
    @DisplayName(
            "a Percolator rerun reuses the merge and its copy: it makes none of its own and its"
                    + " conversion reads the searched run's copy, with the kept row's scores")
    void theRerunReusesTheCopy(String release) throws IOException {
        Outcome outcome = outcome(release);
        assertEquals(
                AttemptOutcome.SUCCEEDED,
                outcome.rerun().outcome(),
                () -> outcome.rerun().failures().toString());
        Path directory = outcome.prepared().layout().root().resolve("inputs/pepxml");
        assertFalse(
                Files.exists(outcome.rerunLayout().root().resolve("inputs/pepxml")),
                "the rerun makes no copy of its own");
        ProvenanceEvent converting = converting(outcome.rerunLayout());
        String sourceCopy =
                "../" + outcome.prepared().layout().root().getFileName() + "/inputs/pepxml";
        assertTrue(
                RealLimelightConversionTest.adjacent(
                        RealLimelightConversionTest.argv(converting), "-d", sourceCopy),
                () ->
                        "the searched run's copy "
                                + directory
                                + ", named from the rerun's own directory: "
                                + RealLimelightConversionTest.argv(converting));
        assertEquals(
                outcome.rerunLayout().root().toString(),
                converting.payload().get(LimelightConversions.WORKING_DIRECTORY));
        assertEquals(
                "-c parameters/comet.params -p outputs/percolator/pout.xml -d "
                        + sourceCopy
                        + " -f "
                        + fasta(converting)
                        + " -o outputs/limelight/limelight-1.xml.partial -q 0.01",
                LimelightXmlComparison.attribute(
                        outcome.rerunLimelight().required(), "conversion_program", "arguments"),
                "Phase 16 unit 4e: the rerun's Limelight XML names no directory but the FASTA's");
        assertScores(outcome.rerunLimelight().required());
        System.out.println(
                "RealRepeatedRowsTest: Comet " + release + " took " + outcome.seconds() + " s");
    }

    private static ProvenanceEvent converting(RunLayout layout) throws IOException {
        List<ProvenanceEvent> found = new ArrayList<>();
        for (ProvenanceEvent event : RunEvidence.events(layout)) {
            if (event.type().wireName().equals(LimelightConversions.CONVERTING)) {
                found.add(event);
            }
        }
        assertEquals(1, found.size(), "one conversion");
        return found.get(0);
    }

    /** The FASTA a conversion recorded it was given. */
    private static String fasta(ProvenanceEvent event) {
        Map<String, String> payload = event.payload();
        int count = Integer.parseInt(payload.get(LimelightConversions.INPUT_COUNT));
        for (int index = 1; index <= count; index++) {
            if ("fasta".equals(payload.get("input." + index + ".role"))) {
                return payload.get("input." + index + ".path");
            }
        }
        throw new AssertionError("no FASTA recorded: " + payload);
    }

    private static List<String> inputs(ProvenanceEvent event) {
        Map<String, String> payload = event.payload();
        List<String> inputs = new ArrayList<>();
        int count = Integer.parseInt(payload.get(LimelightConversions.INPUT_COUNT));
        for (int index = 1; index <= count; index++) {
            String role = payload.get("input." + index + ".role");
            inputs.add(
                    role.startsWith("pepxml")
                            ? role + " " + payload.get("input." + index + ".path")
                            : role);
        }
        return inputs;
    }

    /** The Comet XCorr and hit rank of K562_3's scan 11483 for each reported peptide. */
    private static void assertScores(Path limelight) throws IOException {
        Map<String, String> scores = scan11483(limelight);
        assertEquals(
                Map.of(
                        "GGHM[15.9949]DDGGYSMNFNMSSSR", "XCorr 0.2480, Hit Rank 1",
                        "GGHMDDGGYSM[15.9949]NFNMSSSR", "XCorr 0.2480, Hit Rank 1"),
                scores,
                "the Limelight XML's PSMs of scan 11483 of K562_3, with their Comet scores");
    }

    private static Map<String, String> scan11483(Path file) throws IOException {
        XMLInputFactory factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        Map<String, String> found = new TreeMap<>();
        try (InputStream in = Files.newInputStream(file)) {
            XMLStreamReader reader = factory.createXMLStreamReader(in);
            String peptide = null;
            boolean inPsm = false;
            String xcorr = null;
            String rank = null;
            while (reader.hasNext()) {
                int next = reader.next();
                if (next == XMLStreamConstants.START_ELEMENT) {
                    String name = reader.getLocalName();
                    if ("reported_peptide".equals(name)) {
                        peptide = reader.getAttributeValue(null, "reported_peptide_string");
                    } else if ("psm".equals(name)) {
                        inPsm =
                                "11483".equals(reader.getAttributeValue(null, "scan_number"))
                                        && "k562_3.mzML"
                                                .equals(
                                                        reader.getAttributeValue(
                                                                null, "scan_file_name"));
                        xcorr = null;
                        rank = null;
                    } else if (inPsm
                            && "filterable_psm_annotation".equals(name)
                            && "Comet".equals(reader.getAttributeValue(null, "search_program"))) {
                        String annotation = reader.getAttributeValue(null, "annotation_name");
                        if ("XCorr".equals(annotation)) {
                            xcorr = reader.getAttributeValue(null, "value");
                        } else if ("Hit Rank".equals(annotation)) {
                            rank = reader.getAttributeValue(null, "value");
                        }
                    }
                } else if (next == XMLStreamConstants.END_ELEMENT
                        && "psm".equals(reader.getLocalName())
                        && inPsm) {
                    String previous = found.put(peptide, "XCorr " + xcorr + ", Hit Rank " + rank);
                    assertEquals(null, previous, "two PSMs of scan 11483 for " + peptide);
                    inPsm = false;
                }
            }
            reader.close();
        } catch (XMLStreamException malformed) {
            throw new IOException(malformed);
        }
        return found;
    }
}
