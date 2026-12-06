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
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.DosFileAttributeView;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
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
import org.cometgui.workflow.engine.ReuseCheck;
import org.cometgui.workflow.engine.ReuseRefusedException;
import org.cometgui.workflow.engine.RunRequest;
import org.cometgui.workflow.engine.RunResult;
import org.cometgui.workflow.engine.StepStateListener;
import org.cometgui.workflow.engine.WorkflowEngine;
import org.cometgui.workflow.state.EngineStep;
import org.cometgui.workflow.steps.CometSelection;
import org.cometgui.workflow.steps.CometWorkflow;
import org.cometgui.workflow.steps.PreRunReport;
import org.cometgui.workflow.steps.PreparedRun;
import org.cometgui.workflow.steps.RunBlockedException;
import org.cometgui.workflow.steps.RunResultFiles;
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
 *
 * <p>The CASE {@value #RERUN} ({@code release-platform-checks.sh} check 11; PHASE-16 unit 16m,
 * tier 1's ruling p16b-owner-1206, item 4) is {@code home-e-acute}'s search, then the same run
 * again as the application's retry starts it ({@code WorkflowRunPort.retry}): on Windows {@code
 * run-comet} repairs the pepXML and makes the original and the copy read-only -- {@code
 * PercolatorSteps.makeReadOnly}, which on NTFS (no POSIX view) sets the DOS read-only attribute.
 * The probe reads that attribute on both files ({@code before original}, {@code before copy}),
 * shows on a file of its own that the product's {@code RunResultFiles.makeReadOnly} followed by a
 * bare {@link Files#delete} is refused here ({@code bare-delete}: the delete {@code
 * PercolatorSteps.deleteEarlierAttempt} exists for, so this check can see the fix missing),
 * appends one byte to the run's {@code k562_3.pin} so that a recorded result no longer matches
 * ({@code changed}), asks the engine's reuse check ({@code reuse}: refused, and the steps it
 * offers to run again) and starts that attempt ({@code rerun}): {@code run-comet} runs again and
 * must first clear the flag and delete both read-only files ({@code
 * PercolatorSteps.clearReadOnly}'s DOS branch). Then {@code rerun-step} ({@code run-comet}'s last
 * {@code stage.finished}: its attempt and state), {@code rerun-repair}, and {@code after original}
 * and {@code after copy} (the DOS attribute again, the modification time, and whether it is later
 * than the first attempt's: the file was replaced).
 */
public final class PepXmlRepairRunProbe {

    /** The case that runs {@code home-e-acute}'s search again through the retry (check 11). */
    static final String RERUN = "rerun-home-e-acute";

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
                    case "home-e-acute", "home-and-spectra-e-acute", RERUN ->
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
            if (kind.equals(RERUN)) {
                rerun(label, caseDirectory, prepared, result, engine);
                return;
            }
        }
        System.out.println("PROBE|" + label + "|outcome|" + plain(outcome(result)));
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

    /**
     * Check 11: the run's {@code run-comet} again, through the retry, over the first attempt's
     * read-only original and copy. Called with the project's lock held.
     */
    private static void rerun(
            String label,
            Path caseDirectory,
            PreparedRun prepared,
            RunResult first,
            WorkflowEngine engine)
            throws IOException, InterruptedException {
        RunLayout layout = prepared.layout();
        String key = "outputs." + RunLayout.cometStageId(1) + ".pepxml.repair";
        System.out.println("PROBE|" + label + "|first|" + plain(outcome(first)));
        System.out.println(
                "PROBE|"
                        + label
                        + "|first-repair|"
                        + plain(String.valueOf(finished(layout, EngineStep.RUN_COMET).get(key))));
        Map<String, Path> files = new LinkedHashMap<>();
        files.put(
                "original",
                layout.cometOutputDirectory().resolve("k562_3.pep.comet-original.xml"));
        files.put("copy", layout.pepXmlFile("k562_3"));
        Map<String, FileTime> before = new TreeMap<>();
        for (Map.Entry<String, Path> file : files.entrySet()) {
            Path path = file.getValue();
            before.put(
                    file.getKey(),
                    Files.isRegularFile(path) ? Files.getLastModifiedTime(path) : null);
            System.out.println(
                    "PROBE|"
                            + label
                            + "|before "
                            + file.getKey()
                            + "|"
                            + readOnly(path)
                            + "; modified "
                            + before.get(file.getKey()));
        }
        System.out.println(
                "PROBE|"
                        + label
                        + "|bare-delete|"
                        + bareDelete(Files.createDirectories(caseDirectory.resolve("control"))));
        Path pin = layout.pinFile("k562_3");
        Files.write(pin, new byte[] {'\n'}, StandardOpenOption.APPEND);
        System.out.println(
                "PROBE|"
                        + label
                        + "|changed|"
                        + plain(pin.toString())
                        + ": one byte appended, so a recorded result no longer matches");
        ReuseCheck own = engine.checkReuse(prepared.request());
        StringBuilder offered = new StringBuilder();
        for (EngineStep step : own.offeredForced()) {
            offered.append(' ').append(step.id());
        }
        System.out.println(
                "PROBE|"
                        + label
                        + "|reuse|"
                        + (own.accepted() ? "ACCEPTED" : "REFUSED")
                        + "; run again:"
                        + (offered.length() == 0 ? " none" : offered));
        RunRequest again =
                own.accepted()
                        ? prepared.request()
                        : prepared.request().withForced(own.offeredForced());
        Optional<RunResult> second;
        try {
            second = engine.start(again, StepStateListener.NONE).await(Duration.ofMinutes(15));
        } catch (ReuseRefusedException refused) {
            System.out.println(
                    "PROBE|" + label + "|rerun|NOT STARTED: " + plain(refused.getMessage()));
            return;
        }
        System.out.println(
                "PROBE|"
                        + label
                        + "|rerun|"
                        + (second.isEmpty()
                                ? "NOT FINISHED within 15 minutes"
                                : plain(retried(second.get()))));
        if (second.isPresent()) {
            StringBuilder states = new StringBuilder();
            for (Map.Entry<EngineStep, ?> state : second.get().states().entrySet()) {
                states.append(states.length() == 0 ? "" : " ")
                        .append(state.getKey().id())
                        .append('=')
                        .append(state.getValue());
            }
            System.out.println("PROBE|" + label + "|rerun-states|" + states);
        }
        Map<String, String> details = finished(layout, EngineStep.RUN_COMET);
        System.out.println(
                "PROBE|"
                        + label
                        + "|rerun-step|attempt "
                        + details.get("attempt")
                        + ", "
                        + details.get("state"));
        System.out.println(
                "PROBE|" + label + "|rerun-repair|" + plain(String.valueOf(details.get(key))));
        for (Map.Entry<String, Path> file : files.entrySet()) {
            Path path = file.getValue();
            FileTime was = before.get(file.getKey());
            FileTime now = Files.isRegularFile(path) ? Files.getLastModifiedTime(path) : null;
            System.out.println(
                    "PROBE|"
                            + label
                            + "|after "
                            + file.getKey()
                            + "|"
                            + readOnly(path)
                            + "; modified "
                            + now
                            + "; replaced "
                            + (was != null && now != null && now.compareTo(was) > 0 ? "yes" : "no")
                            + " (was "
                            + was
                            + ")");
        }
    }

    /**
     * A retry's outcome: the attempt's, and how many steps ran and succeeded, were reused (the
     * engine's SKIPPED: their recorded results re-hashed and kept) or ended otherwise.
     */
    private static String retried(RunResult result) {
        long succeeded = 0;
        long reused = 0;
        for (Object state : result.states().values()) {
            String name = String.valueOf(state);
            if (name.equals("SUCCEEDED")) {
                succeeded++;
            } else if (name.equals("SKIPPED")) {
                reused++;
            }
        }
        return result.outcome()
                + "; "
                + succeeded
                + " succeeded, "
                + reused
                + " reused, "
                + (result.states().size() - succeeded - reused)
                + " otherwise of "
                + result.states().size()
                + "; failures "
                + result.failures();
    }

    /** An attempt's outcome, as check 10 prints it. */
    private static String outcome(RunResult result) {
        long succeeded =
                result.states().values().stream()
                        .filter(state -> state.name().equals("SUCCEEDED"))
                        .count();
        return succeeded == result.states().size() && result.failures().isEmpty()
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
    }

    /**
     * Whether a file carries the DOS read-only attribute, read through the DOS view, and whether
     * the file system offers a POSIX view (none on NTFS: the product's makeReadOnly then takes its
     * DOS branch).
     */
    private static String readOnly(Path file) {
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            return "absent";
        }
        String dos;
        DosFileAttributeView view =
                Files.getFileAttributeView(
                        file, DosFileAttributeView.class, LinkOption.NOFOLLOW_LINKS);
        if (view == null) {
            dos = "DOS view absent";
        } else {
            try {
                dos = "DOS read-only " + (view.readAttributes().isReadOnly() ? "yes" : "no");
            } catch (IOException unreadable) {
                dos = "DOS view unreadable (" + plain(unreadable.toString()) + ")";
            }
        }
        return dos
                + "; POSIX view "
                + (Files.getFileAttributeView(
                                        file,
                                        PosixFileAttributeView.class,
                                        LinkOption.NOFOLLOW_LINKS)
                                == null
                        ? "absent"
                        : "present");
    }

    /**
     * The control: a file of the probe's own made read-only by the product, then deleted as a step
     * would delete it WITHOUT clearing the flag first. On NTFS this is refused; afterwards the
     * flag is cleared here and the file removed, so nothing is left.
     */
    private static String bareDelete(Path directory) throws IOException {
        Path file = Files.writeString(directory.resolve("read-only-control.txt"), "control\n");
        RunResultFiles.makeReadOnly(file);
        String flag = readOnly(file);
        String verdict;
        try {
            Files.delete(file);
            verdict = "DELETED";
        } catch (AccessDeniedException refused) {
            verdict = "REFUSED: " + refused.getClass().getName();
        } catch (IOException other) {
            verdict = "FAILED otherwise: " + plain(other.toString());
        }
        if (Files.exists(file, LinkOption.NOFOLLOW_LINKS)) {
            DosFileAttributeView dos =
                    Files.getFileAttributeView(file, DosFileAttributeView.class);
            PosixFileAttributeView posix =
                    Files.getFileAttributeView(file, PosixFileAttributeView.class);
            if (posix != null) {
                Set<PosixFilePermission> permissions =
                        EnumSet.copyOf(posix.readAttributes().permissions());
                permissions.add(PosixFilePermission.OWNER_WRITE);
                posix.setPermissions(permissions);
            } else if (dos != null) {
                dos.setReadOnly(false);
            }
            Files.delete(file);
        }
        return verdict + " (the file: " + flag + ")";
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
