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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.cometgui.domain.build.BuildIdentity;
import org.cometgui.domain.project.ProjectId;
import org.cometgui.domain.project.ProjectLayout;
import org.cometgui.domain.run.IndexMode;
import org.cometgui.domain.run.RunId;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.params.comet.model.CometParameters;
import org.cometgui.params.comet.model.DecoySource;
import org.cometgui.params.comet.model.ValueOrigin;
import org.cometgui.params.comet.parser.ReleaseDefaults;
import org.cometgui.params.comet.schema.MetadataLoader;
import org.cometgui.provenance.hashing.CachingHashService;
import org.cometgui.provenance.hashing.StreamingHashService;
import org.cometgui.provenance.manifest.ApplicationRecord;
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
 * The product's own pre-run path with the FASTA in a folder whose name holds a given letter
 * (PHASE-16 unit 10b; {@code release-platform-checks.sh} check 5c). Run with the single-file source
 * launcher and the product's module jars on the class path:
 *
 * <pre>
 *   java -cp JARS PreRunGuardProbe.java COMET RELEASE WORK SPECTRUM FASTA [--force-windows]
 *       [--force-code-page NAME] CASE...
 * </pre>
 *
 * <p>A CASE is {@code LABEL:MODE}, MODE an index mode's wire name ({@code none}, {@code
 * fragment-ion}, {@code peptide}). LABEL {@code ascii}, {@code e-acute} or {@code l-stroke}: the
 * FASTA is copied into {@code WORK/RELEASE/LABEL-MODE/fasta-X/}, X being {@code ascii}, "é" or "ł"
 * (unit 10b, check 5c). Unit 10f added (checks 5d and 9), each with the FASTA in {@code
 * fasta-ascii}: {@code project-e-acute}, the project under {@code protéomique run}; {@code
 * spectra-e-acute}, the spectrum copied into {@code spectres é}; {@code name-e-acute}, the spectrum
 * copied as {@code protéome.mzML} into a plain folder; and {@code fasta-amp}, the FASTA in {@code
 * fasta-&}. Unit 10h added (check 5d, now that an accented runs folder and spectra folder are
 * repaired, not refused): {@code project-l-stroke}, the project under {@code łódź}, and {@code
 * spectra-l-stroke}, the spectrum in {@code spectres ł} -- letters outside code page 1252, still
 * refused. Every letter is named here, not on the command line, because the Java launcher on
 * Windows reads its own arguments in the ANSI code page. Everything else is the product's, through its public entry
 * points, as the user interface calls them for a run: a project made by {@link ProjectStore} and
 * locked by {@link ProjectLock}, a {@link SearchRequest} of the release's starting parameters with
 * {@code database_name} the FASTA's absolute path (as {@code CometParamsProbe} sets them), the
 * fetched Comet selected at its own SHA-256, and {@link CometWorkflow#check} (Run readiness) then
 * {@link CometWorkflow#prepare} -- the check every run passes before anything is written or
 * started. Whether the host is Windows is the product's own decision ({@code os.name}, read when
 * the {@link CometWorkflow} is made); {@code --force-windows} sets {@code os.name} to {@code Windows
 * 11} first, as {@code PreRunChecksTest} does, so that the path can be shown on Linux before a
 * runner run. Comet is never started by this probe.
 *
 * <p>Prints {@code PROBE|LABEL|key|value} lines, every character outside ASCII shown as {@code
 * \}{@code uXXXX} so that the transcript is the same bytes in any console code page: the host; the
 * database and spectrum paths; Run readiness's verdict and each problem; the outcome -- REFUSED
 * (prepare threw {@link RunBlockedException}) or PREPARED (a run was recorded) -- with how many of
 * its problems each path guard made ({@code guards}: 10b's Windows guard, 10f's Windows pepXML
 * guard and 10f's XML character guard, told apart by their own words) and each such refusal; and
 * what exists afterwards: the project's run directories, every {@code
 * comet.params} and every Comet output ({@code .pep.xml}, {@code .pin}) under the case's
 * directory. Measures; grades nothing. Exit 0 unless the probe itself could not run a case.
 */
public final class PreRunGuardProbe {

    /** What every refusal by the Windows guard holds, and nothing else the pre-run check says. */
    static final String GUARD_PHRASE = "On Windows, Comet cannot open a file whose folder";

    /** What every refusal by unit 10f's Windows pepXML guard holds. */
    static final String PEPXML_PHRASE = "On Windows, Comet cannot write its results correctly";

    /**
     * What every refusal of a letter outside the code page by that guard holds, since unit 10h
     * (the runs folder and a spectra folder; a spectrum name's keeps {@link #PEPXML_PHRASE}).
     */
    static final String CODE_PAGE_PHRASE = "Windows hands Comet a damaged path";

    /** What every refusal by unit 10f's XML character guard holds. */
    static final String XML_PHRASE = "without the escaping XML needs";

    private PreRunGuardProbe() {}

    public static void main(String[] args) throws Exception {
        if (args.length < 6) {
            System.err.println(
                    "usage: PreRunGuardProbe COMET RELEASE WORK SPECTRUM FASTA [--force-windows]"
                            + " CASE...");
            System.exit(2);
        }
        Path comet = Path.of(args[0]).toAbsolutePath();
        String release = args[1];
        Path work = Path.of(args[2]).toAbsolutePath().resolve(release);
        Path served = Path.of(args[3]).toAbsolutePath();
        Path fasta = Path.of(args[4]).toAbsolutePath();
        int first = 5;
        if ("--force-windows".equals(args[first])) {
            System.setProperty("os.name", "Windows 11");
            first++;
        }
        if ("--force-code-page".equals(args[first])) {
            // Unit 10h: the product reads the code page from sun.jnu.encoding when the workflow
            // is made; this sets the value it reads (not the JVM's own file-name encoding), so
            // that a Windows code page's verdicts can be shown on Linux before a release run.
            System.setProperty("sun.jnu.encoding", args[first + 1]);
            first += 2;
        }
        Files.createDirectories(work);
        // The fixture's spectra are kept as served, with carriage returns added in transit; every
        // reader searches its own copy with them removed (as CometParamsProbe does).
        Path spectrum = work.resolve("k562_3.mzML");
        byte[] raw = Files.readAllBytes(served);
        ByteArrayOutputStream repaired = new ByteArrayOutputStream(raw.length);
        for (byte value : raw) {
            if (value != '\r') {
                repaired.write(value);
            }
        }
        Files.write(spectrum, repaired.toByteArray());
        CachingHashService hashes = new CachingHashService(new StreamingHashService());
        // Made after --force-windows: the workflow reads os.name when it is made, as at start-up.
        CometWorkflow workflow =
                new CometWorkflow(hashes, BuildIdentity.of("1.0.0", "unknown", Instant.now()));
        CometSelection selection =
                new CometSelection(
                        comet, ToolVersion.parse(release), sha256(comet), false, Optional.empty());
        System.out.println(
                "PROBE|pre-run "
                        + release
                        + "|host|os.name="
                        + System.getProperty("os.name")
                        + (first > 5 ? " (forced by " + String.join(" ", List.of(args).subList(5, first)) + ")" : "")
                        + " sun.jnu.encoding="
                        + System.getProperty("sun.jnu.encoding"));
        int broken = 0;
        for (int index = first; index < args.length; index++) {
            String[] parts = args[index].split(":", 2);
            String letters =
                    switch (parts[0]) {
                        case "ascii",
                                        "project-e-acute",
                                        "spectra-e-acute",
                                        "name-e-acute",
                                        "project-l-stroke",
                                        "spectra-l-stroke" ->
                                "ascii";
                        case "e-acute" -> "é";
                        case "l-stroke" -> "ł";
                        case "fasta-amp" -> "&";
                        default -> throw new IllegalArgumentException("unknown case " + args[index]);
                    };
            IndexMode mode = IndexMode.fromWireName(parts[1]);
            String label = "pre-run " + release + " " + parts[0] + " " + mode.wireName();
            try {
                runCase(
                        label,
                        parts[0],
                        letters,
                        mode,
                        work.resolve(parts[0] + "-" + mode.wireName()),
                        spectrum,
                        fasta,
                        selection,
                        workflow);
            } catch (RuntimeException | IOException failure) {
                System.out.println("PROBE|" + label + "|probe-error|" + plain(failure.toString()));
                broken++;
            }
        }
        System.exit(broken == 0 ? 0 : 1);
    }

    private static void runCase(
            String label,
            String kind,
            String letters,
            IndexMode mode,
            Path caseDirectory,
            Path spectrum,
            Path fasta,
            CometSelection selection,
            CometWorkflow workflow)
            throws IOException {
        Path folder = caseDirectory.resolve("fasta-" + letters);
        Files.createDirectories(folder);
        Path database = folder.resolve("k562-subset.fasta");
        Files.copy(fasta, database, StandardCopyOption.REPLACE_EXISTING);
        Path projectParent =
                switch (kind) {
                    case "project-e-acute" -> caseDirectory.resolve("protéomique run");
                    case "project-l-stroke" -> caseDirectory.resolve("łódź");
                    default -> caseDirectory;
                };
        Files.createDirectories(projectParent);
        ProjectLayout project = new ProjectLayout(projectParent.resolve("project"));
        if (kind.startsWith("spectra-") || kind.equals("name-e-acute")) {
            Path copy =
                    switch (kind) {
                        case "spectra-e-acute" ->
                                caseDirectory.resolve("spectres é").resolve("k562_3.mzML");
                        case "spectra-l-stroke" ->
                                caseDirectory.resolve("spectres ł").resolve("k562_3.mzML");
                        default -> caseDirectory.resolve("spectra").resolve("protéome.mzML");
                    };
            Files.createDirectories(copy.getParent());
            spectrum = Files.copy(spectrum, copy, StandardCopyOption.REPLACE_EXISTING);
        }
        new ProjectStore(Clock.systemUTC()).create(project, new ProjectId("pre-run-probe"));
        CometParameters model =
                ReleaseDefaults.load(MetadataLoader.loadBundled(), selection.release())
                        .withText("database_name", database.toString(), ValueOrigin.USER)
                        .withDecoySource(DecoySource.COMET_INTERNAL_CONCATENATED, ValueOrigin.USER)
                        .withWorkflowEnforcedOutputs();
        SearchRequest request = new SearchRequest(model, List.of(spectrum), selection, mode);
        System.out.println("PROBE|" + label + "|database|" + plain(database.toString()));
        System.out.println("PROBE|" + label + "|spectrum|" + plain(spectrum.toString()));

        PreRunReport readiness = workflow.check(project, request);
        System.out.println(
                "PROBE|"
                        + label
                        + "|readiness|"
                        + (readiness.blocked() ? "BLOCKED" : "READY")
                        + ", "
                        + readiness.problems().size()
                        + " problem(s), validation errors: "
                        + readiness.validation().hasErrors());
        for (String problem : readiness.problems()) {
            System.out.println("PROBE|" + label + "|problem|" + plain(problem));
        }

        try (ProjectLock lock = ProjectLock.acquire(project, Clock.systemUTC())) {
            RunStore store = new RunStore(project, Clock.systemUTC(), () -> new RunId("probe"));
            try {
                PreparedRun prepared =
                        workflow.prepare(
                                store,
                                lock,
                                request,
                                ApplicationRecord.capture("1.0.0", "pre-run-probe"));
                System.out.println(
                        "PROBE|"
                                + label
                                + "|outcome|PREPARED: run "
                                + prepared.layout().root().getFileName()
                                + " recorded, not refused");
            } catch (RunBlockedException refused) {
                List<String> problems = refused.report().problems();
                List<String> guard =
                        problems.stream().filter(problem -> problem.contains(GUARD_PHRASE)).toList();
                List<String> pepXml =
                        problems.stream()
                                .filter(
                                        problem ->
                                                problem.contains(PEPXML_PHRASE)
                                                        || problem.contains(CODE_PAGE_PHRASE))
                                .toList();
                List<String> xml =
                        problems.stream().filter(problem -> problem.contains(XML_PHRASE)).toList();
                System.out.println(
                        "PROBE|"
                                + label
                                + "|outcome|REFUSED BEFORE COMET: prepare threw"
                                + " RunBlockedException, "
                                + refused.report().problems().size()
                                + " problem(s), "
                                + guard.size()
                                + " by the Windows guard");
                System.out.println(
                        "PROBE|"
                                + label
                                + "|guards|windows-params="
                                + guard.size()
                                + " windows-pepxml="
                                + pepXml.size()
                                + " xml-characters="
                                + xml.size());
                for (List<String> each : List.of(guard, pepXml, xml)) {
                    for (String problem : each) {
                        System.out.println("PROBE|" + label + "|guard|" + plain(problem));
                    }
                }
            }
        }

        long runs;
        try (Stream<Path> entries = Files.list(project.runsDirectory())) {
            runs = entries.filter(Files::isDirectory).count();
        }
        List<String> params;
        List<String> outputs;
        try (Stream<Path> files = Files.walk(caseDirectory)) {
            List<Path> all = files.filter(Files::isRegularFile).toList();
            params =
                    all.stream()
                            .filter(f -> f.getFileName().toString().equals("comet.params"))
                            .map(f -> plain(caseDirectory.relativize(f).toString()))
                            .toList();
            outputs =
                    all.stream()
                            .filter(
                                    f -> {
                                        String name = f.getFileName().toString();
                                        return name.endsWith(".pep.xml") || name.endsWith(".pin");
                                    })
                            .map(f -> plain(caseDirectory.relativize(f).toString()))
                            .toList();
        }
        System.out.println("PROBE|" + label + "|runs|" + runs + " run directories");
        System.out.println("PROBE|" + label + "|comet-params|" + params.size() + " " + params);
        System.out.println("PROBE|" + label + "|comet-outputs|" + outputs.size() + " " + outputs);
    }

    private static String sha256(Path file) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = Files.newInputStream(file)) {
            byte[] buffer = new byte[1 << 16];
            int read;
            while ((read = in.read(buffer)) > 0) {
                digest.update(buffer, 0, read);
            }
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    /** The text with every character outside ASCII as {@code \}{@code uXXXX}. */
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
