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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.cometgui.domain.run.AttemptOutcome;
import org.cometgui.domain.run.IndexMode;
import org.cometgui.domain.run.OutputBase;
import org.cometgui.domain.run.RunLayout;
import org.cometgui.domain.secrets.SecretRedactor;
import org.cometgui.domain.tools.HostOperatingSystem;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.params.comet.model.DecoySource;
import org.cometgui.params.percolator.PercolatorSettings;
import org.cometgui.params.percolator.resolution.DownstreamStage;
import org.cometgui.provenance.manifest.FileDirection;
import org.cometgui.provenance.manifest.FileRecord;
import org.cometgui.provenance.manifest.ProvenanceManifest;
import org.cometgui.tools.comet.CometOutputException;
import org.cometgui.tools.comet.CometPepXmlRepair;
import org.cometgui.tools.comet.CometPepXmlValidator;
import org.cometgui.tools.comet.PepXmlQuery;
import org.cometgui.tools.comet.PepXmlSearchHit;
import org.cometgui.tools.comet.PepXmlSearchHitReader;
import org.cometgui.tools.comet.PepXmlSearchSummary;
import org.cometgui.tools.comet.PepXmlVisitor;
import org.cometgui.tools.limelight.PepXmlSet;
import org.cometgui.tools.percolator.SyntheticPin;
import org.cometgui.workflow.engine.DeclaredFile;
import org.cometgui.workflow.engine.ReuseCheck;
import org.cometgui.workflow.engine.ReuseRefusedException;
import org.cometgui.workflow.engine.RunRequest;
import org.cometgui.workflow.engine.RunResult;
import org.cometgui.workflow.engine.StepAction;
import org.cometgui.workflow.engine.StepStateListener;
import org.cometgui.workflow.limelight.LimelightConversions;
import org.cometgui.workflow.pdv.PdvMzTabs;
import org.cometgui.workflow.state.EngineStep;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * {@code run-comet} on a Windows host in code page 1252 (Phase 16 unit 10h, the owner's answer of
 * 2026-12-04), with a stand-in Comet that writes its pepXML as Comet 2026.03.0 does on Windows --
 * the declaration {@code encoding="UTF-8"}, and the run folder's and the spectrum's paths in {@code
 * msms_pipeline_analysis/@summary_xml}, {@code msms_run_summary/@base_name} and {@code
 * search_summary/@base_name} in code page 1252 ({@code iconv}), as release run 14 measured -- from
 * a project and spectra under {@code protéomique run}. The rule is injected ({@code
 * CometPepXmlRepair.on(WINDOWS, "Cp1252")}); the pre-run checks, the process service and the file
 * system are this POSIX host's, so this is the stage's own behaviour on Windows bytes, not a
 * Windows run (release-platform-checks.sh check 10 is that).
 */
@EnabledOnOs(
        value = {OS.LINUX, OS.MAC},
        disabledReason = "the stand-in Comet is a POSIX shell script")
class CometPepXmlRepairStageTest {

    private static final CometPepXmlRepair WINDOWS_1252 =
            CometPepXmlRepair.on(HostOperatingSystem.WINDOWS, "Cp1252");

    private static final String ACCENTED = "prot\u00E9omique run";

    private static final String STAGE = RunLayout.cometStageId(1);

    private static final String ALL_THREE =
            "msms_pipeline_analysis/@summary_xml msms_run_summary/@base_name"
                    + " search_summary/@base_name";

    /**
     * The stand-in Comet. {@code extra} is put in its pepXML's printf format after the search
     * summary: {@code \351} there is the byte E9 outside the path attributes.
     */
    private static Path windowsComet(Path file, String extra) throws IOException {
        return windowsComet(file, extra, false);
    }

    /**
     * The stand-in Comet; with {@code repeated}, scan 7 at charge 2 also has two search hits of one
     * peptide, and the PIN two rows for them, Comet's {@code SpecId}s {@code k562_3_7_2_1} and
     * {@code k562_3_7_2_2}: a repeat the merge leaves out, so that it writes the converter's copy
     * of the pepXML without the second hit (unit 4d, {@code RepeatedRows}).
     */
    private static Path windowsComet(Path file, String extra, boolean repeated) throws IOException {
        String hit =
                "   <search_hit hit_rank=\"%d\" peptide=\"PEPTIDEK\""
                        + " peptide_prev_aa=\"K\" peptide_next_aa=\"R\""
                        + " protein=\"sp|P00007|TEST\" num_tot_proteins=\"1\""
                        + " calc_neutral_pep_mass=\"1000.4\" massdiff=\"0.1\">\\n"
                        + "   </search_hit>\\n";
        String scan7 =
                repeated
                        ? " <spectrum_query spectrum=\"k562_3.00007.00007.2\""
                                + " start_scan=\"7\" end_scan=\"7\""
                                + " precursor_neutral_mass=\"1000.5\""
                                + " assumed_charge=\"2\" index=\"2\">\\n"
                                + "  <search_result>\\n"
                                + String.format(java.util.Locale.ROOT, hit, 1)
                                + String.format(java.util.Locale.ROOT, hit, 2)
                                + "  </search_result>\\n"
                                + " </spectrum_query>\\n"
                        : "";
        List<String> lines = new ArrayList<>();
        lines.add("#!/bin/sh");
        lines.add("base=''; input=''; params=''");
        lines.add("for argument in \"$@\"; do");
        lines.add("  case \"$argument\" in");
        lines.add("    -N*) base=\"${argument#-N}\" ;;");
        lines.add("    -P*) params=\"${argument#-P}\" ;;");
        lines.add("    -*) : ;;");
        lines.add("    *) input=\"$argument\" ;;");
        lines.add("  esac");
        lines.add("done");
        lines.add("[ -n \"$base\" ] && [ -n \"$input\" ] || exit 9");
        lines.add("named=\"$(pwd -P)/$base\"");
        lines.add("stem=\"${input%.*}\"");
        lines.add("extension=\".${input##*.}\"");
        lines.add("cp1252() { printf '%s' \"$1\" | iconv -f UTF-8 -t CP1252; }");
        lines.add("{");
        lines.add(
                "printf '<?xml version=\"1.0\" encoding=\"UTF-8\"?>\\n <msms_pipeline_analysis"
                        + " date=\"2026-12-04T00:00:00\""
                        + " xmlns=\"http://regis-web.systemsbiology.net/pepXML\" summary_xml=\"'");
        lines.add("cp1252 \"$named.pep.xml\"");
        lines.add("printf '\">\\n <msms_run_summary base_name=\"'");
        lines.add("cp1252 \"$stem\"");
        lines.add("printf '\" raw_data=\"%s\">\\n <search_summary base_name=\"' \"$extension\"");
        lines.add("cp1252 \"$named\"");
        lines.add(
                "printf '\" search_engine=\"Comet\" search_engine_version=\"2026.03 rev. 0"
                        + " (fa08489)\">\\n </search_summary>\\n"
                        + extra
                        + " <spectrum_query spectrum=\"%s.00001.00001.2\" start_scan=\"1\""
                        + " end_scan=\"1\" precursor_neutral_mass=\"1000.5\" assumed_charge=\"2\""
                        + " index=\"1\"/>\\n"
                        + scan7
                        + " </msms_run_summary>\\n</msms_pipeline_analysis>\\n' \"$base\"");
        lines.add("} > \"$base.pep.xml\"");
        lines.add(
                "if grep -q '^decoy_search = 2' \"$params\"; then cp \"$base.pep.xml\""
                        + " \"$base.decoy.pep.xml\"; fi");
        lines.add(
                "while IFS= read -r line; do printf '%s\\n' \"$line\"; done > \"$base.pin\""
                        + " <<'PIN'");
        lines.addAll(SyntheticPin.forCapabilityProbe().lines().toList());
        if (repeated) {
            for (int rank = 1; rank <= 2; rank++) {
                lines.add(
                        "k562_3_7_2_"
                                + rank
                                + "\t1\t7\t1000.5\t1000.4\t2.0000\t1.4000\t0.0000\tK.PEPTIDEK.R"
                                + "\tsp|P00007|TEST");
            }
        }
        lines.add("PIN");
        lines.add("exit 0");
        Files.write(file, lines, StandardCharsets.UTF_8);
        return file;
    }

    private record Ran(PreparedRun prepared, RunResult result, Path comet) {}

    /** A search of one spectrum file from a project and spectra under {@code folder}. */
    private static Ran run(
            Path directory, String folder, CometPepXmlRepair rule, String extra, DecoySource decoys)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        FakeSearch fake = FakeSearch.create(Files.createDirectories(directory.resolve(folder)));
        windowsComet(fake.executable(), extra);
        try (RealProject project = RealProject.create(fake.project(), rule)) {
            PreparedRun prepared =
                    project.prepare(
                            new org.cometgui.workflow.steps.SearchRequest(
                                    fake.model(decoys),
                                    List.of(fake.spectra().get(0)),
                                    fake.selection(),
                                    IndexMode.NONE));
            RunResult result = project.run(prepared);
            return new Ran(prepared, result, prepared.layout().cometOutputDirectory());
        }
    }

    private static Map<String, FileRecord> outputs(ProvenanceManifest manifest) {
        Map<String, FileRecord> files = new TreeMap<>();
        for (FileRecord file : manifest.files()) {
            if (file.direction() == FileDirection.OUTPUT && file.role().contains("pepxml")) {
                files.put(file.role(), file);
            }
        }
        return files;
    }

    private static boolean writable(Path file) throws IOException {
        return Files.getPosixFilePermissions(file).contains(PosixFilePermission.OWNER_WRITE);
    }

    @Test
    @DisplayName(
            "Windows 1252, an accented project and spectra folder: the search completes; Comet's"
                    + " original kept as k562_3.pep.comet-original.xml, the repaired copy at"
                    + " k562_3.pep.xml, both read-only and recorded with their digests, the"
                    + " attributes and the code page in the record")
    void repairedAndRecorded(@TempDir Path directory)
            throws IOException,
                    InterruptedException,
                    RunBlockedException,
                    ReuseRefusedException,
                    CometOutputException {
        Ran ran =
                run(directory, ACCENTED, WINDOWS_1252, "", DecoySource.COMET_INTERNAL_CONCATENATED);
        assertEquals(
                AttemptOutcome.SUCCEEDED,
                ran.result().outcome(),
                () -> ran.result().failures().toString());
        Path copy = ran.comet().resolve("k562_3.pep.xml");
        Path original = ran.comet().resolve("k562_3.pep.comet-original.xml");
        byte[] cometWrote = Files.readAllBytes(original);
        CometPepXmlRepair.Repaired expected =
                (CometPepXmlRepair.Repaired) WINDOWS_1252.judge(original, cometWrote);
        RunLayout layout = ran.prepared().layout();
        ProvenanceManifest manifest = RunEvidence.manifest(layout);
        Map<String, FileRecord> outputs = outputs(manifest);
        Map<String, String> details = RunEvidence.finished(layout, EngineStep.RUN_COMET);
        Map<String, String> validated =
                RunEvidence.finished(layout, EngineStep.VALIDATE_COMET_OUTPUTS);
        Map<String, String> settings = manifest.settings();
        String detail = "outputs." + STAGE + ".pepxml.repair";
        assertAll(
                () ->
                        assertEquals(
                                List.of(
                                        "k562_3.pep.comet-original.xml",
                                        "k562_3.pep.xml",
                                        "k562_3.pin"),
                                RunEvidence.listing(ran.comet())),
                () ->
                        assertTrue(
                                new String(cometWrote, StandardCharsets.ISO_8859_1)
                                        .contains(ACCENTED),
                                "Comet's original holds the byte E9, as Windows Comet writes it"),
                () -> assertArrayEquals(expected.copy(), Files.readAllBytes(copy), "the copy"),
                () -> assertEquals(ALL_THREE, expected.attributeNames()),
                () ->
                        assertTrue(
                                Files.readString(copy, StandardCharsets.UTF_8)
                                        .contains("/" + ACCENTED + "/project/runs/")),
                () -> assertFalse(writable(original), "Comet's original is read-only"),
                () -> assertFalse(writable(copy), "the copy is read-only"),
                () ->
                        assertEquals(
                                List.of("pepxml", "pepxml-original"),
                                List.copyOf(outputs.keySet())),
                () -> assertEquals(copy, outputs.get("pepxml").path()),
                () -> assertEquals(RealComet.sha256(copy), outputs.get("pepxml").hashes().sha256()),
                () -> assertEquals(original, outputs.get("pepxml-original").path()),
                () ->
                        assertEquals(
                                RealComet.sha256(original),
                                outputs.get("pepxml-original").hashes().sha256()),
                () -> RunEvidence.assertDetail(details, detail, "repaired"),
                () -> RunEvidence.assertDetail(details, detail + ".attributes", ALL_THREE),
                () -> RunEvidence.assertDetail(details, detail + ".code-page", "Cp1252"),
                () -> RunEvidence.assertDetail(details, detail + ".charset", "windows-1252"),
                () -> RunEvidence.assertDetail(details, detail + ".original", original.toString()),
                () ->
                        RunEvidence.assertDetail(
                                details, detail + ".original-sha256", RealComet.sha256(original)),
                () -> RunEvidence.assertDetail(details, detail + ".copy", copy.toString()),
                () ->
                        RunEvidence.assertDetail(
                                details, detail + ".copy-sha256", RealComet.sha256(copy)),
                () ->
                        RunEvidence.assertDetail(
                                validated, "outputs." + STAGE + ".spectrum-queries", "1"),
                () ->
                        assertEquals(
                                "Cp1252",
                                settings.get(CometWorkflow.PEPXML_REPAIR_CODE_PAGE_SETTING)),
                () ->
                        assertEquals(
                                ALL_THREE,
                                settings.get(CometWorkflow.PEPXML_REPAIR_ATTRIBUTES_SETTING)),
                () ->
                        assertEquals(
                                ran.comet() + "/<base>.pep.comet-original.xml",
                                settings.get(CometWorkflow.PEPXML_REPAIR_ORIGINAL_SETTING)),
                () ->
                        assertTrue(
                                settings.get(CometWorkflow.PEPXML_REPAIR_SETTING)
                                        .contains(
                                                "every reader of the pepXML --"
                                                        + " validate-comet-outputs, the results,"
                                                        + " the PDV mzTab and the Limelight"
                                                        + " converter -- reads "
                                                        + ran.comet()
                                                        + "/<base>.pep.xml."),
                                settings::toString));
    }

    @Test
    @DisplayName(
            "every reader of the pepXML reads the copy: the validator, the results reader, the"
                    + " PDV mzTab route and the Limelight converter's names; the original's name is"
                    + " one no reader derives")
    void everyReaderReadsTheCopy(@TempDir Path directory)
            throws IOException,
                    InterruptedException,
                    RunBlockedException,
                    ReuseRefusedException,
                    CometOutputException {
        Ran ran =
                run(directory, ACCENTED, WINDOWS_1252, "", DecoySource.COMET_INTERNAL_CONCATENATED);
        assertEquals(AttemptOutcome.SUCCEEDED, ran.result().outcome());
        RunLayout layout = ran.prepared().layout();
        OutputBase input = ran.prepared().cometRun().outputs().get(0);
        Path copy = ran.comet().resolve("k562_3.pep.xml");
        List<String> runBases = new ArrayList<>();
        PepXmlSearchHitReader.read(
                layout.pepXmlFile(input.base()),
                new PepXmlVisitor<RuntimeException>() {
                    @Override
                    public void searchSummary(PepXmlSearchSummary summary) {
                        runBases.add(summary.toString());
                    }

                    @Override
                    public void spectrumQuery(PepXmlQuery query, List<PepXmlSearchHit> hits) {}
                });
        assertAll(
                () ->
                        assertEquals(
                                copy,
                                CometPepXmlValidator.validate(layout, input).file(),
                                "validate-comet-outputs"),
                () -> assertEquals(copy, layout.pepXmlFile(input.base()), "results and PDV"),
                () -> assertEquals(1, runBases.size(), "the results reader read the copy"),
                () ->
                        assertEquals(
                                copy,
                                Path.of(layout.cometOutputBase(input.base()) + ".pep.xml"),
                                "PDV's mzTab sources name the pepXML from the output base"),
                () ->
                        assertEquals(
                                ".decoy.pep.xml",
                                PdvMzTabs.DECOY_PEP_XML_SUFFIX,
                                "and the decoy pepXML by Comet's own suffix"),
                () ->
                        assertEquals(
                                copy,
                                ran.comet().resolve(PepXmlSet.expectedFileName("k562_3_1_2_1")),
                                "the converter opens <PSM id's file part>.pep.xml in -d"),
                () ->
                        assertFalse(
                                ("k562_3" + RunDeclarations.PEP_XML_ORIGINAL_SUFFIX)
                                        .endsWith(PepXmlSet.EXTENSION),
                                "no PSM id can make the converter open the original"));
    }

    @Test
    @DisplayName(
            "separate decoys (decoy_search = 2): both pepXML files repaired, both originals kept"
                    + " and recorded")
    void separateDecoys(@TempDir Path directory)
            throws IOException,
                    InterruptedException,
                    RunBlockedException,
                    ReuseRefusedException,
                    CometOutputException {
        Ran ran = run(directory, ACCENTED, WINDOWS_1252, "", DecoySource.COMET_INTERNAL_SEPARATE);
        assertEquals(
                AttemptOutcome.SUCCEEDED,
                ran.result().outcome(),
                () -> ran.result().failures().toString());
        Map<String, FileRecord> outputs = outputs(RunEvidence.manifest(ran.prepared().layout()));
        Map<String, String> details =
                RunEvidence.finished(ran.prepared().layout(), EngineStep.RUN_COMET);
        assertAll(
                () ->
                        assertEquals(
                                List.of(
                                        "k562_3.decoy.pep.comet-original.xml",
                                        "k562_3.decoy.pep.xml",
                                        "k562_3.pep.comet-original.xml",
                                        "k562_3.pep.xml",
                                        "k562_3.pin"),
                                RunEvidence.listing(ran.comet())),
                () ->
                        assertEquals(
                                List.of(
                                        "decoy-pepxml",
                                        "decoy-pepxml-original",
                                        "pepxml",
                                        "pepxml-original"),
                                List.copyOf(outputs.keySet())),
                () ->
                        RunEvidence.assertDetail(
                                details, "outputs." + STAGE + ".decoy-pepxml.repair", "repaired"),
                () ->
                        assertTrue(
                                Files.readString(
                                                ran.comet().resolve("k562_3.decoy.pep.xml"),
                                                StandardCharsets.UTF_8)
                                        .contains(ACCENTED)));
    }

    @Test
    @DisplayName(
            "a plain project on Windows: not needed -- no original written, nothing recorded for"
                    + " it, Comet's file as written")
    void plainIsNotNeeded(@TempDir Path directory)
            throws IOException,
                    InterruptedException,
                    RunBlockedException,
                    ReuseRefusedException,
                    CometOutputException {
        Ran ran =
                run(directory, "plain", WINDOWS_1252, "", DecoySource.COMET_INTERNAL_CONCATENATED);
        assertEquals(AttemptOutcome.SUCCEEDED, ran.result().outcome());
        Map<String, String> details =
                RunEvidence.finished(ran.prepared().layout(), EngineStep.RUN_COMET);
        assertAll(
                () ->
                        assertFalse(
                                Files.exists(ran.comet().resolve("k562_3.pep.comet-original.xml")),
                                "no original is written"),
                () ->
                        assertEquals(
                                List.of("k562_3.pep.xml", "k562_3.pin"),
                                RunEvidence.listing(ran.comet())),
                () ->
                        assertEquals(
                                List.of("pepxml"),
                                List.copyOf(
                                        outputs(RunEvidence.manifest(ran.prepared().layout()))
                                                .keySet())),
                () ->
                        assertTrue(
                                writable(ran.comet().resolve("k562_3.pep.xml")),
                                "Comet's own file, untouched"),
                () ->
                        RunEvidence.assertDetail(
                                details,
                                "outputs." + STAGE + ".pepxml.repair",
                                "not needed: already UTF-8 throughout"));
    }

    @Test
    @DisplayName(
            "an invalid byte outside the path attributes: run-comet fails plainly, naming the file;"
                    + " no original, no copy")
    void anInvalidByteOutsideFailsPlainly(@TempDir Path directory)
            throws IOException,
                    InterruptedException,
                    RunBlockedException,
                    ReuseRefusedException,
                    CometOutputException {
        Ran ran =
                run(
                        directory,
                        ACCENTED,
                        WINDOWS_1252,
                        " <parameter name=\"note\" value=\"\\351\"/>\\n",
                        DecoySource.COMET_INTERNAL_CONCATENATED);
        Path pepXml = ran.comet().resolve("k562_3.pep.xml");
        String failure = String.valueOf(ran.result().failures().get(EngineStep.RUN_COMET));
        assertAll(
                () -> assertEquals(AttemptOutcome.FAILED, ran.result().outcome()),
                () ->
                        assertTrue(
                                failure.contains(
                                        "CometGUI cannot use the pepXML file "
                                                + pepXml
                                                + ": byte"
                                                + " 0xE9 at offset "),
                                failure),
                () ->
                        assertTrue(
                                failure.contains(
                                        "The file is left exactly as Comet wrote it and no"
                                                + " repaired copy was written."),
                                failure),
                () ->
                        assertEquals(
                                List.of("k562_3.pep.xml", "k562_3.pin"),
                                RunEvidence.listing(ran.comet())));
    }

    @Test
    @DisplayName(
            "never off Windows: no optional declaration, no setting, no detail, and the same"
                    + " bytes fail validate-comet-outputs as before")
    void neverOffWindows(@TempDir Path directory)
            throws IOException,
                    InterruptedException,
                    RunBlockedException,
                    ReuseRefusedException,
                    CometOutputException {
        Ran ran =
                run(
                        directory,
                        ACCENTED,
                        CometPepXmlRepair.on(HostOperatingSystem.LINUX, "Cp1252"),
                        "",
                        DecoySource.COMET_INTERNAL_CONCATENATED);
        List<String> optional = new ArrayList<>();
        for (DeclaredFile file : RunDeclarations.runComet(ran.prepared().cometRun()).files()) {
            if (file.optional()) {
                optional.add(file.role());
            }
        }
        Map<String, String> details =
                RunEvidence.finished(ran.prepared().layout(), EngineStep.RUN_COMET);
        assertAll(
                () -> assertEquals(AttemptOutcome.FAILED, ran.result().outcome()),
                () ->
                        assertTrue(
                                String.valueOf(
                                                ran.result()
                                                        .failures()
                                                        .get(EngineStep.VALIDATE_COMET_OUTPUTS))
                                        .contains("is not well-formed XML"),
                                ran.result().failures()::toString),
                () -> assertEquals(List.of(), optional),
                () ->
                        assertFalse(
                                ran.prepared().settings().keySet().stream()
                                        .anyMatch(key -> key.startsWith("comet.pepxml-repair")),
                                ran.prepared().settings()::toString),
                () ->
                        assertFalse(
                                details.keySet().stream().anyMatch(key -> key.contains(".repair")),
                                details::toString),
                () ->
                        assertEquals(
                                List.of("k562_3.pep.xml", "k562_3.pin"),
                                RunEvidence.listing(ran.comet())));
    }

    /** An attempt's request for a prepared run, with these actions and these steps forced. */
    private static RunRequest request(
            RealProject project,
            PreparedRun prepared,
            Map<EngineStep, StepAction> actions,
            Set<EngineStep> forced) {
        return new RunRequest(
                project.store(),
                project.lock(),
                prepared.layout(),
                prepared.plan(),
                prepared.inputs(),
                forced,
                actions,
                RealProject.application(),
                prepared.settings());
    }

    /** One attempt of a prepared run, with these actions and these steps forced. */
    private static RunResult attempt(
            RealProject project,
            PreparedRun prepared,
            Map<EngineStep, StepAction> actions,
            Set<EngineStep> forced)
            throws IOException, InterruptedException, ReuseRefusedException {
        return project.engine()
                .start(request(project, prepared, actions, forced), StepStateListener.NONE)
                .await(RealProject.RUN_BOUND)
                .orElseThrow();
    }

    @Test
    @DisplayName(
            "Windows 1252, run-comet run again in a second attempt: the first attempt's read-only"
                    + " original and repaired copy are deleted under Windows' delete, which refuses"
                    + " a read-only file, and the repair is made again (Phase 16 unit 16d)")
    void aRetryDeletesTheReadOnlyOriginalAndCopy(@TempDir Path directory)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        FakeSearch fake = FakeSearch.create(Files.createDirectories(directory.resolve(ACCENTED)));
        windowsComet(fake.executable(), "");
        WindowsDelete windows = new WindowsDelete();
        try (RealProject project = RealProject.create(fake.project(), WINDOWS_1252)) {
            PreparedRun prepared =
                    project.prepare(
                            new org.cometgui.workflow.steps.SearchRequest(
                                    fake.model(DecoySource.COMET_INTERNAL_CONCATENATED),
                                    List.of(fake.spectra().get(0)),
                                    fake.selection(),
                                    IndexMode.NONE));
            Map<EngineStep, StepAction> actions = new EnumMap<>(prepared.actions());
            actions.put(
                    EngineStep.RUN_COMET,
                    ((SearchSteps.RunComet) actions.get(EngineStep.RUN_COMET))
                            .deletingWith(windows));
            RunResult first = attempt(project, prepared, actions, Set.of());
            assertEquals(
                    AttemptOutcome.SUCCEEDED, first.outcome(), () -> first.failures().toString());
            Path comet = prepared.layout().cometOutputDirectory();
            Path copy = comet.resolve("k562_3.pep.xml");
            Path original = comet.resolve("k562_3.pep.comet-original.xml");
            byte[] firstOriginal = Files.readAllBytes(original);
            byte[] firstCopy = Files.readAllBytes(copy);
            assertAll(
                    "the first attempt left both read-only",
                    () -> assertFalse(writable(original)),
                    () -> assertFalse(writable(copy)));

            RunResult second = attempt(project, prepared, actions, Set.of(EngineStep.RUN_COMET));
            Map<String, String> details =
                    RunEvidence.finished(prepared.layout(), EngineStep.RUN_COMET);
            String detail = "outputs." + STAGE + ".pepxml.repair";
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
                                    project.runner().launchesOf(fake.executable()).size(),
                                    "Comet ran again in the second attempt"),
                    () ->
                            assertEquals(
                                    List.of(
                                            "k562_3.pep.comet-original.xml",
                                            "k562_3.pep.xml",
                                            "k562_3.pin"),
                                    RunEvidence.listing(comet)),
                    () -> assertArrayEquals(firstOriginal, Files.readAllBytes(original)),
                    () -> assertArrayEquals(firstCopy, Files.readAllBytes(copy)),
                    () -> assertFalse(writable(original), "read-only again"),
                    () -> assertFalse(writable(copy), "read-only again"),
                    () -> RunEvidence.assertDetail(details, detail, "repaired"),
                    () ->
                            RunEvidence.assertDetail(
                                    details,
                                    detail + ".original-sha256",
                                    RealComet.sha256(original)));
        }
    }

    @Test
    @DisplayName(
            "Windows 1252, release-platform-checks.sh check 11's sequence under the stand-in: a"
                    + " recorded result changed, the reuse check refuses and offers run-comet, and"
                    + " the retry runs it again -- the first attempt's read-only original and copy"
                    + " deleted under Windows' delete, replaced, and read-only again (Phase 16 unit"
                    + " 16m)")
    void theReleaseChecksRetryReplacesTheReadOnlyFiles(@TempDir Path directory)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        FakeSearch fake = FakeSearch.create(Files.createDirectories(directory.resolve(ACCENTED)));
        windowsComet(fake.executable(), "");
        WindowsDelete windows = new WindowsDelete();
        try (RealProject project = RealProject.create(fake.project(), WINDOWS_1252)) {
            PreparedRun prepared =
                    project.prepare(
                            new org.cometgui.workflow.steps.SearchRequest(
                                    fake.model(DecoySource.COMET_INTERNAL_CONCATENATED),
                                    List.of(fake.spectra().get(0)),
                                    fake.selection(),
                                    IndexMode.NONE));
            Map<EngineStep, StepAction> actions = new EnumMap<>(prepared.actions());
            actions.put(
                    EngineStep.RUN_COMET,
                    ((SearchSteps.RunComet) actions.get(EngineStep.RUN_COMET))
                            .deletingWith(windows));
            RunResult first = attempt(project, prepared, actions, Set.of());
            assertEquals(
                    AttemptOutcome.SUCCEEDED, first.outcome(), () -> first.failures().toString());
            Path comet = prepared.layout().cometOutputDirectory();
            Path copy = comet.resolve("k562_3.pep.xml");
            Path original = comet.resolve("k562_3.pep.comet-original.xml");
            assertAll(
                    "the first attempt left both read-only",
                    () -> assertFalse(writable(original)),
                    () -> assertFalse(writable(copy)));
            // a mark on the first attempt's files that only a new file can lose: the owner may
            // set a read-only file's times, and its digests do not change
            FileTime marked = FileTime.from(Instant.parse("2001-02-03T04:05:06Z"));
            Files.setLastModifiedTime(original, marked);
            Files.setLastModifiedTime(copy, marked);

            Files.write(
                    prepared.layout().pinFile("k562_3"),
                    new byte[] {'\n'},
                    StandardOpenOption.APPEND);
            RunRequest retry = request(project, prepared, actions, Set.of());
            ReuseCheck own = project.engine().checkReuse(retry);
            assertAll(
                    "the reuse check, as the application's retry asks it",
                    () -> assertFalse(own.accepted(), own::message),
                    () ->
                            assertTrue(
                                    own.offeredForced().contains(EngineStep.RUN_COMET),
                                    () -> own.offeredForced().toString()));
            RunResult second =
                    project.engine()
                            .start(retry.withForced(own.offeredForced()), StepStateListener.NONE)
                            .await(RealProject.RUN_BOUND)
                            .orElseThrow();
            Map<String, String> details =
                    RunEvidence.finished(prepared.layout(), EngineStep.RUN_COMET);
            String detail = "outputs." + STAGE + ".pepxml.repair";
            assertAll(
                    () ->
                            assertEquals(
                                    AttemptOutcome.SUCCEEDED,
                                    second.outcome(),
                                    () -> second.failures().toString()),
                    () -> assertEquals(List.of(), windows.refused(), "nothing refused"),
                    () -> assertEquals("2", details.get("attempt"), details::toString),
                    () -> assertEquals("succeeded", details.get("state"), details::toString),
                    () ->
                            assertEquals(
                                    2,
                                    project.runner().launchesOf(fake.executable()).size(),
                                    "Comet ran again in the retry"),
                    () -> RunEvidence.assertDetail(details, detail, "repaired"),
                    () ->
                            assertNotEquals(
                                    marked,
                                    Files.getLastModifiedTime(original),
                                    "the original replaced"),
                    () ->
                            assertNotEquals(
                                    marked, Files.getLastModifiedTime(copy), "the copy replaced"),
                    () -> assertFalse(writable(original), "read-only again"),
                    () -> assertFalse(writable(copy), "read-only again"),
                    () ->
                            assertEquals(
                                    List.of(
                                            "k562_3.pep.comet-original.xml",
                                            "k562_3.pep.xml",
                                            "k562_3.pin"),
                                    RunEvidence.listing(comet)));
        }
    }

    @Test
    @DisplayName(
            "Windows 1252, a repaired run whose merge leaves a repeated row out: the converter's"
                    + " copy (unit 4d) is made from the repaired copy, never from"
                    + " k562_3.pep.comet-original.xml, and a derived rerun's converter is given the"
                    + " same (Phase 16 unit 16d)")
    void theConverterCopyAndADerivedRerunReadTheRepairedCopy(@TempDir Path directory)
            throws IOException,
                    InterruptedException,
                    RunBlockedException,
                    ReuseRefusedException,
                    RerunRefusedException {
        FakeSearch fake = FakeSearch.create(Files.createDirectories(directory.resolve(ACCENTED)));
        windowsComet(fake.executable(), "", true);
        try (RealProject project = RealProject.create(fake.project(), WINDOWS_1252)) {
            PreparedRun prepared =
                    project.prepare(
                            new org.cometgui.workflow.steps.SearchRequest(
                                    fake.model(DecoySource.COMET_INTERNAL_CONCATENATED),
                                    List.of(fake.spectra().get(0)),
                                    fake.selection(),
                                    IndexMode.NONE));
            RunResult result = project.run(prepared);
            assertEquals(
                    AttemptOutcome.SUCCEEDED, result.outcome(), () -> result.failures().toString());
            RunLayout layout = prepared.layout();
            Path copy = layout.cometOutputDirectory().resolve("k562_3.pep.xml");
            Path original = layout.cometOutputDirectory().resolve("k562_3.pep.comet-original.xml");
            Map<String, String> merged = RunEvidence.finished(layout, EngineStep.MERGE_PIN);
            String first = RepeatedRows.COPY_PREFIX + "01.";
            RepeatedRows.ForConverter forConverter =
                    RepeatedRows.forConverter(layout, SecretRedactor.patternsOnly()).orElseThrow();
            Path converterCopy = forConverter.directory().resolve("k562_3.pep.xml");
            String converterText =
                    StandardCharsets.UTF_8
                            .newDecoder()
                            .decode(java.nio.ByteBuffer.wrap(Files.readAllBytes(converterCopy)))
                            .toString();
            assertAll(
                    () -> RunEvidence.assertDetail(merged, RepeatedRows.DROPPED_ROWS, "1"),
                    () ->
                            RunEvidence.assertDetail(
                                    merged, first + RepeatedRows.COPY_SOURCE, copy.toString()),
                    () ->
                            RunEvidence.assertDetail(
                                    merged,
                                    first + RepeatedRows.COPY_SOURCE_SHA256,
                                    RealComet.sha256(copy)),
                    () ->
                            assertFalse(
                                    RealComet.sha256(original).equals(RealComet.sha256(copy)),
                                    "Comet's original and the copy differ"),
                    () -> assertEquals(Set.of("k562_3.pep.xml"), forConverter.files().keySet()),
                    () ->
                            assertTrue(
                                    converterText.contains("/" + ACCENTED + "/project/runs/"),
                                    "the converter's copy holds the repaired, UTF-8 path"),
                    () ->
                            assertEquals(
                                    1,
                                    converterText.split("<search_hit ", -1).length - 1,
                                    "the repeated hit is left out of the converter's copy"));

            Path percolator =
                    FakePercolator.write(
                            fake.root().resolve("bin/percolator"),
                            FakePercolator.Behaviour.normal());
            ToolOffer offer =
                    FakePercolator.offer(
                            percolator,
                            "3.07.1",
                            ToolOrigin.MANAGED,
                            FakePercolator.EVERY,
                            List.of());
            DerivedRun derived =
                    new PercolatorRerun(project.hashes())
                            .prepare(
                                    project.store(),
                                    project.lock(),
                                    layout,
                                    FakePercolator.choice(
                                            offer,
                                            List.of(offer),
                                            java.util.EnumSet.of(
                                                    DownstreamStage.LIMELIGHT_CONVERSION),
                                            PercolatorSettings.defaults()),
                                    RealProject.application());
            RunLayout searched =
                    LimelightConversions.searchedRun(derived.layout(), derived.identity());
            assertAll(
                    () -> assertEquals(layout.root(), searched.root()),
                    () ->
                            assertEquals(
                                    Optional.of(forConverter),
                                    RepeatedRows.forConverter(
                                            searched, SecretRedactor.patternsOnly()),
                                    "the derived run's converter is given the same copy"));
        }
    }
}
