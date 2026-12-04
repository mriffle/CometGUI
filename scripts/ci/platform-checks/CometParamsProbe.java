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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.cometgui.domain.build.BuildIdentity;
import org.cometgui.domain.ports.ToolCommand;
import org.cometgui.domain.project.ProjectLayout;
import org.cometgui.domain.run.OutputBase;
import org.cometgui.domain.run.RunId;
import org.cometgui.domain.run.RunLayout;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.params.comet.model.CometParameters;
import org.cometgui.params.comet.model.DecoySource;
import org.cometgui.params.comet.model.ValueOrigin;
import org.cometgui.params.comet.parser.ReleaseDefaults;
import org.cometgui.params.comet.schema.MetadataLoader;
import org.cometgui.params.comet.writer.CanonicalParamsWriter;
import org.cometgui.tools.api.ToolRunOutcome;
import org.cometgui.tools.api.ToolRunner;
import org.cometgui.tools.comet.CometSearchCommands;
import org.cometgui.tools.process.ProcessService;

/**
 * A real Comet search whose {@code comet.params} the product's own writer wrote, with the FASTA in a
 * folder whose name holds a given letter (PHASE-16 unit 10a; {@code release-platform-checks.sh}
 * check 5b). Run with the single-file source launcher and the product's module jars on the class
 * path:
 *
 * <pre>
 *   java -cp JARS CometParamsProbe.java COMET RELEASE WORK SPECTRUM FASTA [CASE...]
 * </pre>
 *
 * <p>A CASE is {@code LABEL:ROUTE}, LABEL one of {@code ascii}, {@code e-acute} and {@code
 * l-stroke}: the FASTA is copied into {@code WORK/RELEASE/LABEL-ROUTE/fasta-X/}, X being {@code
 * ascii}, "\u00e9" or "\u0142" -- named here, not on the command line, because the Java launcher
 * on Windows reads its own arguments in the ANSI code page. ROUTE is {@code file} (the database by {@code database_name},
 * {@code DatabaseDelivery.PARAMETER_FILE}, what a run without an index does) or {@code -D} (also on
 * the command line, {@code DatabaseDelivery.COMMAND_LINE}). Everything else is the product's: the
 * release's starting parameters with {@code database_name} the FASTA's absolute path, as {@code
 * RealComet.model} sets them; {@link CanonicalParamsWriter#bytes} (what {@code writeOnce} writes);
 * a run directory by {@link RunLayout}; the argument array, working directory and environment by
 * {@link CometSearchCommands}; started by the product's {@link ProcessService} (with its Windows
 * narrow-command-line guard) through {@link ToolRunner}. The run directory and the spectrum file
 * are on ASCII paths, so the FASTA's folder is the one thing that varies. SPECTRUM is a fixture
 * file as served; the search reads its copy with the carriage returns removed, as every reader of
 * the fixture does.
 *
 * <p>Prints {@code PROBE|LABEL|key|value} lines: the {@code database_name} line's bytes as written;
 * the outcome (SEARCHED with the pepXML's spectrum_query count, FAILED with the exit and Comet's
 * first error line, or NOT STARTED with the product's message); and the database path
 * Comet wrote into its pepXML, with every non-ASCII byte shown as {@code \xNN}. Measures; grades
 * nothing. Exit 0 unless the probe itself could not run a case.
 */
public final class CometParamsProbe {

    private CometParamsProbe() {}

    public static void main(String[] args) throws Exception {
        if (args.length < 6) {
            System.err.println("usage: CometParamsProbe COMET RELEASE WORK SPECTRUM FASTA CASE...");
            System.exit(2);
        }
        Path comet = Path.of(args[0]).toAbsolutePath();
        String release = args[1];
        Path work = Path.of(args[2]).toAbsolutePath().resolve(release);
        Path served = Path.of(args[3]).toAbsolutePath();
        // The fixture's spectra are kept as served, with carriage returns added in transit (the
        // CRLF defence, scripts/fixtures/fetch_fixture.py); every reader searches its own copy
        // with them removed, which fetch-fixture.sh has already held to its LF pin.
        Files.createDirectories(work);
        Path spectrum = work.resolve("k562_3.mzML");
        byte[] raw = Files.readAllBytes(served);
        java.io.ByteArrayOutputStream repaired = new java.io.ByteArrayOutputStream(raw.length);
        for (byte value : raw) {
            if (value != '\r') {
                repaired.write(value);
            }
        }
        Files.write(spectrum, repaired.toByteArray());
        Path fasta = Path.of(args[4]).toAbsolutePath();
        CanonicalParamsWriter writer =
                new CanonicalParamsWriter(BuildIdentity.of("1.0.0", "unknown", Instant.now()));
        ToolRunner runner = new ToolRunner(new ProcessService(Clock.systemUTC()), Duration.ofMinutes(10));
        System.out.println("PROBE|comet " + release + "|java|sun.jnu.encoding="
                + System.getProperty("sun.jnu.encoding") + " native.encoding="
                + System.getProperty("native.encoding") + " file.encoding="
                + System.getProperty("file.encoding"));
        int broken = 0;
        for (int index = 5; index < args.length; index++) {
            String[] parts = args[index].split(":", 2);
            String letters = switch (parts[0]) {
                case "ascii" -> "ascii";
                case "e-acute" -> "\u00e9";
                case "l-stroke" -> "\u0142";
                default -> throw new IllegalArgumentException("unknown case " + args[index]);
            };
            boolean commandLine = "-D".equals(parts[1]);
            String label = "comet " + release + " " + parts[0] + (commandLine ? " -D" : " file");
            try {
                runCase(label, letters, commandLine, comet, release,
                        work.resolve(parts[0] + (commandLine ? "-D" : "-file")), spectrum, fasta, writer, runner);
            } catch (RuntimeException | IOException failure) {
                System.out.println("PROBE|" + label + "|probe-error|" + failure);
                broken++;
            }
        }
        System.exit(broken == 0 ? 0 : 1);
    }

    private static void runCase(String label, String letters, boolean commandLine, Path comet,
            String release, Path caseDirectory, Path spectrum, Path fasta,
            CanonicalParamsWriter writer, ToolRunner runner) throws IOException {
        Path folder = caseDirectory.resolve("fasta-" + letters);
        Files.createDirectories(folder);
        Path database = folder.resolve("k562-subset.fasta");
        Files.copy(fasta, database, StandardCopyOption.REPLACE_EXISTING);
        RunLayout run = RunLayout.of(new ProjectLayout(caseDirectory.resolve("project")),
                Instant.parse("2026-12-02T00:00:00Z"), new RunId("probe"));
        Files.createDirectories(run.parametersDirectory());
        Files.createDirectories(run.cometOutputDirectory());
        CometParameters model = ReleaseDefaults.load(MetadataLoader.loadBundled(), ToolVersion.parse(release))
                .withText("database_name", database.toString(), ValueOrigin.USER)
                .withDecoySource(DecoySource.COMET_INTERNAL_CONCATENATED, ValueOrigin.USER)
                .withWorkflowEnforcedOutputs();
        byte[] bytes = writer.bytes(model);
        Files.write(run.cometParamsFile(), bytes, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        String text = new String(bytes, StandardCharsets.UTF_8);
        for (String line : text.split("\n")) {
            if (line.startsWith("database_name")) {
                System.out.println("PROBE|" + label + "|written|" + escaped(line.getBytes(StandardCharsets.UTF_8))
                        + " (UTF-8, by CanonicalParamsWriter)");
            }
        }
        CometSearchCommands commands = commandLine
                ? CometSearchCommands.databaseOverride(comet, run, database)
                : CometSearchCommands.databaseFromParameterFile(comet, run);
        ToolCommand command = commands.command(new OutputBase(1, spectrum, "k562_3"));
        System.out.println("PROBE|" + label + "|route|" + commands.delivery() + " argv=" + command.argv());
        long started = System.nanoTime();
        ToolRunOutcome outcome;
        try {
            outcome = runner.run(command);
        } catch (IOException refused) {
            System.out.println("PROBE|" + label + "|outcome|NOT STARTED (the guard refused it, or the start failed): " + refused.getMessage());
            return;
        }
        long seconds = (System.nanoTime() - started) / 1_000_000_000L;
        Path pepXml = run.cometOutputDirectory().resolve("k562_3.pep.xml");
        int queries = 0;
        String recorded = "no pepXML";
        if (Files.isRegularFile(pepXml)) {
            byte[] xml = Files.readAllBytes(pepXml);
            String latin = new String(xml, StandardCharsets.ISO_8859_1);
            queries = latin.split("<spectrum_query ", -1).length - 1;
            int at = latin.indexOf("local_path=\"");
            if (at >= 0) {
                int from = at + "local_path=\"".length();
                int to = latin.indexOf('"', from);
                byte[] path = latin.substring(from, to).getBytes(StandardCharsets.ISO_8859_1);
                recorded = escaped(path) + " -- " + compare(path, database.toString());
            }
        }
        String exit = outcome.exitCode().isPresent() ? Integer.toString(outcome.exitCode().getAsInt()) : "none";
        if (outcome.exitedZero() && queries > 0) {
            System.out.println("PROBE|" + label + "|outcome|SEARCHED: exit 0, " + queries
                    + " spectrum_query elements in the pepXML (" + seconds + " s)");
        } else {
            List<String> lines = outcome.errorFirst();
            String first = lines.stream().filter(l -> !l.isBlank()).filter(
                    l -> l.toLowerCase(java.util.Locale.ROOT).contains("error")
                            || l.toLowerCase(java.util.Locale.ROOT).contains("cannot")
                            || l.toLowerCase(java.util.Locale.ROOT).contains("not"))
                    .findFirst().orElse(lines.isEmpty() ? "no output" : lines.get(0));
            System.out.println("PROBE|" + label + "|outcome|FAILED: exit " + exit + (outcome.timedOut() ? " (timed out)" : "")
                    + ", " + queries + " spectrum_query elements; Comet said: " + escaped(first.getBytes(StandardCharsets.UTF_8)));
            for (String line : lines.subList(Math.max(0, lines.size() - 8), lines.size())) {
                System.out.println("    | " + escaped(line.getBytes(StandardCharsets.UTF_8)));
            }
        }
        System.out.println("PROBE|" + label + "|pepxml-database|" + recorded);
    }

    private static String compare(byte[] recorded, String truePath) {
        String asUtf8 = new String(recorded, StandardCharsets.UTF_8);
        if (asUtf8.equals(truePath)) {
            return "the true path, as UTF-8";
        }
        if (new String(recorded, java.nio.charset.Charset.forName("windows-1252")).equals(truePath)) {
            return "the true path, in Windows-1252";
        }
        return "NOT the true path in UTF-8 or Windows-1252 (true: "
                + escaped(truePath.getBytes(StandardCharsets.UTF_8)) + " in UTF-8)";
    }

    private static String escaped(byte[] bytes) {
        StringBuilder out = new StringBuilder();
        for (byte b : bytes) {
            int value = b & 0xff;
            if (value >= 0x20 && value < 0x7f) {
                out.append((char) value);
            } else {
                out.append(String.format("\\x%02X", value));
            }
        }
        return out.toString();
    }
}
