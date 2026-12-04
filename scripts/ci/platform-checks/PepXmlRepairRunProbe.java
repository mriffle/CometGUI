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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.cometgui.domain.build.BuildIdentity;
import org.cometgui.domain.project.ProjectId;
import org.cometgui.domain.project.ProjectLayout;
import org.cometgui.domain.run.IndexMode;
import org.cometgui.domain.run.RunId;
import org.cometgui.domain.run.RunLayout;
import org.cometgui.domain.secrets.SecretRedactor;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.params.comet.model.CometParameters;
import org.cometgui.params.comet.model.DecoySource;
import org.cometgui.params.comet.model.ValueOrigin;
import org.cometgui.params.comet.parser.ReleaseDefaults;
import org.cometgui.params.comet.schema.MetadataLoader;
import org.cometgui.provenance.events.ProvenanceEvent;
import org.cometgui.provenance.events.ProvenanceEventLogReader;
import org.cometgui.provenance.events.ProvenanceEventType;
import org.cometgui.provenance.hashing.CachingHashService;
import org.cometgui.provenance.hashing.StreamingHashService;
import org.cometgui.provenance.manifest.ApplicationRecord;
import org.cometgui.provenance.manifest.FileRecord;
import org.cometgui.provenance.manifest.ProvenanceManifest;
import org.cometgui.tools.process.ProcessService;
import org.cometgui.workflow.engine.EngineServices;
import org.cometgui.workflow.engine.ReuseRefusedException;
import org.cometgui.workflow.engine.RunResult;
import org.cometgui.workflow.engine.StepStateListener;
import org.cometgui.workflow.engine.WorkflowEngine;
import org.cometgui.workflow.state.EngineStep;
import org.cometgui.workflow.steps.CometSelection;
import org.cometgui.workflow.steps.CometWorkflow;
import org.cometgui.workflow.steps.PreRunReport;
import org.cometgui.workflow.steps.PreparedRun;
import org.cometgui.workflow.steps.RunBlockedException;
import org.cometgui.workflow.steps.SearchRequest;
import org.cometgui.workflow.storage.ProjectLock;
import org.cometgui.workflow.storage.ProjectStore;
import org.cometgui.workflow.storage.RunStore;

/**
 * A REAL search through the product's own workflow engine from an accented Windows home (PHASE-16
 * unit 10h; {@code release-platform-checks.sh} check 10): the owner's condition 8 of 2026-12-04, "a
 * search from a project under an accented home and from an accented spectra folder passes
 * validate-comet-outputs and completes". Run with the single-file source launcher and the
 * product's module jars on the class path:
 *
 * <pre>
 *   java -cp JARS PepXmlRepairRunProbe.java COMET RELEASE WORK SPECTRUM FASTA CASE...
 * </pre>
 *
 * <p>Each CASE makes a project where CometGUI keeps its one project on Windows -- {@code
 * <home>\AppData\Roaming\CometGUI\projects\default} ({@code ProjectSession}) -- with {@code
 * <home>} {@code WORK/CASE/home} for {@code ascii} (the control) and {@code WORK/CASE/protéomique
 * run/home} otherwise; the spectrum (the fixture's, carriage returns removed) in {@code
 * WORK/CASE/spectra} for {@code ascii} and {@code home-e-acute}, and in {@code <home>\spectres é}
 * for {@code home-and-spectra-e-acute}; the FASTA copied into {@code WORK/CASE/fasta-ascii} (unit
 * 10b refuses anything else there). The search is the release's starting parameters with that
 * FASTA, concatenated decoys, no index mode and no Percolator -- every stage a search without
 * Percolator runs. Then, exactly as the application does: {@link CometWorkflow#check}, {@link
 * CometWorkflow#prepare}, and {@link CometWorkflow#start} on a {@link WorkflowEngine} over the
 * product's {@link ProcessService}, awaited. The product decides everything -- that the host is
 * Windows ({@code os.name}), the code page ({@code sun.jnu.encoding}, read when the workflow is
 * made), whether to repair; the probe only reads what the run left: its stages' states, {@code
 * run-comet}'s repair details, the provenance record's settings and {@code files[]}, and the
 * files themselves.
 *
 * <p>Prints {@code PROBE|run RELEASE CASE|key|value} lines, every character outside ASCII as
 * {@code \\uXXXX} (the runner's console code page cannot show it): {@code host}, {@code project},
 * {@code spectrum}, {@code readiness}, {@code outcome} ({@code COMPLETED: every stage succeeded
 * (n of n)} or what stopped it), {@code repair} (the detail {@code run-comet} recorded), {@code
 * code-page} (the detail and the setting, beside {@code sun.jnu.encoding}), {@code original} and
 * {@code copy} (present or absent, SHA-256 on disk and as {@code files[]} records it), {@code
 * letter} (whether the copy holds "é" as UTF-8, C3 A9, and the original the code page's byte),
 * {@code validated} ({@code validate-comet-outputs}' spectrum-query count). Exit 0 when every case
 * could be run (whatever its outcome); 1 when the probe itself broke.
 */
public final class PepXmlRepairRunProbe {

    private PepXmlRepairRunProbe() {}

    public static void main(String[] args) throws Exception {
        if (args.length < 6) {
            System.err.println(
                    "usage: PepXmlRepairRunProbe COMET RELEASE WORK SPECTRUM FASTA CASE...");
            System.exit(2);
        }
        Path comet = Path.of(args[0]).toAbsolutePath();
        String release = args[1];
        Path work = Path.of(args[2]).toAbsolutePath().resolve(release);
        Path served = Path.of(args[3]).toAbsolutePath();
        Path fasta = Path.of(args[4]).toAbsolutePath();
        Files.createDirectories(work);
        byte[] raw = Files.readAllBytes(served);
        ByteArrayOutputStream stripped = new ByteArrayOutputStream(raw.length);
        for (byte value : raw) {
            if (value != '\r') {
                stripped.write(value);
            }
        }
        CachingHashService hashes = new CachingHashService(new StreamingHashService());
        CometWorkflow workflow =
                new CometWorkflow(hashes, BuildIdentity.of("1.0.0", "unknown", Instant.now()));
        Clock clock = Clock.systemUTC();
        WorkflowEngine engine =
                new WorkflowEngine(
                        new EngineServices(
                                new ProcessService(clock),
                                clock,
                                SecretRedactor.patternsOnly(),
                                message -> {},
                                hashes,
                                Runtime.getRuntime().availableProcessors(),
                                1));
        CometSelection selection =
                new CometSelection(
                        comet, ToolVersion.parse(release), sha256(comet), false, Optional.empty());
        System.out.println(
                "PROBE|run "
                        + release
                        + "|host|os.name="
                        + System.getProperty("os.name")
                        + " sun.jnu.encoding="
                        + System.getProperty("sun.jnu.encoding"));
        int broken = 0;
        for (int index = 5; index < args.length; index++) {
            String kind = args[index];
            String label = "run " + release + " " + kind;
            try {
                runCase(label, kind, work.resolve(kind), stripped.toByteArray(), fasta, selection,
                        workflow, engine);
            } catch (RuntimeException | IOException | InterruptedException failure) {
                System.out.println("PROBE|" + label + "|probe-error|" + plain(failure.toString()));
                broken++;
            }
        }
        System.exit(broken == 0 ? 0 : 1);
    }

    private static void runCase(
            String label,
            String kind,
            Path caseDirectory,
            byte[] spectrumBytes,
            Path fasta,
            CometSelection selection,
            CometWorkflow workflow,
            WorkflowEngine engine)
            throws IOException, InterruptedException {
        Path home =
                switch (kind) {
                    case "ascii" -> caseDirectory.resolve("home");
                    case "home-e-acute", "home-and-spectra-e-acute" ->
                            caseDirectory.resolve("protéomique run").resolve("home");
                    default -> throw new IllegalArgumentException("unknown case " + kind);
                };
        Path spectra =
                kind.equals("home-and-spectra-e-acute")
                        ? home.resolve("spectres é")
                        : caseDirectory.resolve("spectra");
        Path projectRoot =
                home.resolve("AppData")
                        .resolve("Roaming")
                        .resolve("CometGUI")
                        .resolve("projects")
                        .resolve("default");
        Files.createDirectories(spectra);
        Files.createDirectories(projectRoot.getParent());
        Path spectrum = Files.write(spectra.resolve("k562_3.mzML"), spectrumBytes);
        Path folder = Files.createDirectories(caseDirectory.resolve("fasta-ascii"));
        Path database =
                Files.copy(
                        fasta,
                        folder.resolve("k562-subset.fasta"),
                        StandardCopyOption.REPLACE_EXISTING);
        ProjectLayout project = new ProjectLayout(projectRoot);
        new ProjectStore(Clock.systemUTC()).create(project, new ProjectId("repair-run-probe"));
        CometParameters model =
                ReleaseDefaults.load(MetadataLoader.loadBundled(), selection.release())
                        .withText("database_name", database.toString(), ValueOrigin.USER)
                        .withDecoySource(DecoySource.COMET_INTERNAL_CONCATENATED, ValueOrigin.USER)
                        .withWorkflowEnforcedOutputs();
        SearchRequest request =
                new SearchRequest(model, List.of(spectrum), selection, IndexMode.NONE);
        System.out.println("PROBE|" + label + "|project|" + plain(project.runsDirectory().toString()));
        System.out.println("PROBE|" + label + "|spectrum|" + plain(spectrum.toString()));
        PreRunReport readiness = workflow.check(project, request);
        System.out.println(
                "PROBE|"
                        + label
                        + "|readiness|"
                        + (readiness.blocked() ? "BLOCKED" : "READY")
                        + ", "
                        + readiness.problems().size()
                        + " problem(s)");
        for (String problem : readiness.problems()) {
            System.out.println("PROBE|" + label + "|problem|" + plain(problem));
        }
        PreparedRun prepared;
        RunResult result;
        try (ProjectLock lock = ProjectLock.acquire(project, Clock.systemUTC())) {
            RunStore store = new RunStore(project, Clock.systemUTC(), () -> new RunId("probe"));
            try {
                prepared =
                        workflow.prepare(
                                store,
                                lock,
                                request,
                                ApplicationRecord.capture("1.0.0", "repair-run-probe"));
            } catch (RunBlockedException refused) {
                System.out.println(
                        "PROBE|"
                                + label
                                + "|outcome|REFUSED BEFORE COMET: "
                                + refused.report().problems().size()
                                + " problem(s)");
                return;
            }
            Optional<RunResult> finished;
            try {
                finished =
                        workflow.start(engine, prepared, StepStateListener.NONE)
                                .await(Duration.ofMinutes(15));
            } catch (ReuseRefusedException refused) {
                System.out.println(
                        "PROBE|" + label + "|outcome|NOT STARTED: " + plain(refused.getMessage()));
                return;
            }
            if (finished.isEmpty()) {
                System.out.println("PROBE|" + label + "|outcome|NOT FINISHED within 15 minutes");
                return;
            }
            result = finished.get();
        }
        long succeeded =
                result.states().values().stream()
                        .filter(state -> state.name().equals("SUCCEEDED"))
                        .count();
        String outcome =
                succeeded == result.states().size() && result.failures().isEmpty()
                        ? "COMPLETED: every stage succeeded ("
                                + succeeded
                                + " of "
                                + result.states().size()
                                + ")"
                        : "STOPPED: "
                                + result.outcome()
                                + "; "
                                + succeeded
                                + " of "
                                + result.states().size()
                                + " stages succeeded; "
                                + result.failures();
        System.out.println("PROBE|" + label + "|outcome|" + plain(outcome));
        RunLayout layout = prepared.layout();
        Map<String, String> details = finished(layout, EngineStep.RUN_COMET);
        Map<String, String> validated = finished(layout, EngineStep.VALIDATE_COMET_OUTPUTS);
        String key = "outputs." + RunLayout.cometStageId(1) + ".pepxml.repair";
        System.out.println(
                "PROBE|" + label + "|repair|" + plain(String.valueOf(details.get(key))));
        System.out.println(
                "PROBE|"
                        + label
                        + "|code-page|detail "
                        + details.get(key + ".code-page")
                        + "; setting "
                        + prepared.settings().get(CometWorkflow.PEPXML_REPAIR_CODE_PAGE_SETTING)
                        + "; sun.jnu.encoding "
                        + System.getProperty("sun.jnu.encoding"));
        Map<String, String> recorded = new TreeMap<>();
        if (Files.isRegularFile(layout.provenanceJsonFile())) {
            ProvenanceManifest manifest =
                    org.cometgui.provenance.manifest.ManifestReader.readFrom(
                            layout.provenanceJsonFile());
            for (FileRecord file : manifest.files()) {
                recorded.put(file.role() + " " + file.path(), file.hashes().sha256());
            }
        }
        Path copy = layout.pepXmlFile("k562_3");
        Path original = layout.cometOutputDirectory().resolve("k562_3.pep.comet-original.xml");
        for (Path file : List.of(original, copy)) {
            String role = file.equals(copy) ? "pepxml" : "pepxml-original";
            System.out.println(
                    "PROBE|"
                            + label
                            + "|"
                            + (file.equals(copy) ? "copy" : "original")
                            + "|"
                            + (Files.isRegularFile(file)
                                    ? "present; sha256 "
                                            + sha256(file)
                                            + "; files[] "
                                            + role
                                            + " sha256 "
                                            + recorded.get(role + " " + file)
                                    : "absent; files[] "
                                            + role
                                            + " "
                                            + (recorded.containsKey(role + " " + file)
                                                    ? "RECORDED"
                                                    : "none")));
        }
        if (Files.isRegularFile(copy)) {
            String copyText = new String(Files.readAllBytes(copy), StandardCharsets.ISO_8859_1);
            String utf8Letter = new String("é".getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1);
            String originalText =
                    Files.isRegularFile(original)
                            ? new String(Files.readAllBytes(original), StandardCharsets.ISO_8859_1)
                            : "";
            System.out.println(
                    "PROBE|"
                            + label
                            + "|letter|copy holds \"\\u00E9\" as UTF-8 (C3 A9): "
                            + (copyText.contains("prot" + utf8Letter + "omique run") ? "yes" : "no")
                            + "; original holds the code page's single byte: "
                            + (originalText.contains("prot\u00E9omique run") ? "yes" : "no"));
        }
        System.out.println(
                "PROBE|"
                        + label
                        + "|validated|spectrum-queries="
                        + validated.get("outputs." + RunLayout.cometStageId(1) + ".spectrum-queries"));
    }

    private static Map<String, String> finished(RunLayout layout, EngineStep step)
            throws IOException {
        Map<String, String> last = Map.of();
        for (ProvenanceEvent event :
                ProvenanceEventLogReader.recover(layout.eventLogFile()).events()) {
            if (event.type() == ProvenanceEventType.STAGE_FINISHED
                    && step.id().equals(event.payload().get(ProvenanceEvent.STAGE_KEY))) {
                last = event.payload();
            }
        }
        return last;
    }

    private static String sha256(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[1 << 16];
            int read;
            while ((read = in.read(buffer)) > 0) {
                digest.update(buffer, 0, read);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static String plain(String text) {
        StringBuilder out = new StringBuilder();
        text.codePoints()
                .forEach(
                        codePoint -> {
                            if (codePoint < 0x80) {
                                out.appendCodePoint(codePoint);
                            } else {
                                for (char unit : Character.toChars(codePoint)) {
                                    out.append(String.format("\\u%04X", (int) unit));
                                }
                            }
                        });
        return out.toString();
    }
}
