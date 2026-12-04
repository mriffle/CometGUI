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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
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
import org.cometgui.tools.comet.CometPepXmlValidator;
import org.cometgui.tools.comet.CometSearchCommands;
import org.cometgui.tools.comet.PepXmlSummary;
import org.cometgui.tools.process.ProcessService;

/**
 * DIAGNOSTIC, grades nothing: does Comet's pepXML carry Windows code-page bytes when only the RUN
 * FOLDER is accented (PHASE-16 unit 10e round 2, the owner's condition 8 of 2026-12-03;
 * {@code release-platform-checks.sh} check 8). Run with the single-file source launcher and the
 * product's module jars on the class path:
 *
 * <pre>
 *   java -cp JARS PepXmlRunFolderProbe.java COMET RELEASE WORK SPECTRUM FASTA
 * </pre>
 *
 * <p>Comet {@code v2026.03.0}'s {@code CometWritePepXML.cpp} (lines 81-127, 148, 150, 190) writes,
 * with {@code resolve_fullpaths} at its default of 1 -- the product does not set it --
 * {@code msms_pipeline_analysis/@summary_xml} and {@code search_summary/@base_name} from {@code
 * _fullpath} of the output base (the working directory, the run's {@code outputs/comet}, joined
 * with the {@code -N} name), and {@code msms_run_summary/@base_name} from {@code _fullpath} of the
 * spectrum file; {@code search_database/@local_path} is {@code database_name} as given, which unit
 * 10b keeps plain. {@code _fullpath} is the narrow C runtime call, so on Windows a folder name in
 * those paths arrives in the ANSI code page, under {@code encoding="UTF-8"}.
 *
 * <p>Three cases, each a real search started exactly as the product starts one: the release's
 * starting parameters with {@code database_name} the FASTA's absolute path, written by {@link
 * CanonicalParamsWriter} into a run directory laid out by {@link RunLayout}; the argument array,
 * working directory and environment by {@link CometSearchCommands#databaseFromParameterFile}
 * (the route of a run without an index); started by the product's {@link ProcessService} through
 * {@link ToolRunner}. The FASTA is always on a plain path.
 *
 * <ul>
 *   <li>{@code ascii}: the project in {@code WORK/RELEASE/ascii/project}, the spectrum beside it
 *       -- the control;
 *   <li>{@code run-folder-e-acute}: the project in {@code WORK/RELEASE/protéomique run/project},
 *       the spectrum on the plain path -- the run folder is the only accented thing;
 *   <li>{@code tierb-shape}: the project and the spectrum both under {@code protéomique run} --
 *       Tier B's fresh home, where everything but the FASTA lives.
 * </ul>
 *
 * <p>For each it prints the argument array, the outcome, every attribute or text holding a byte
 * outside ASCII (offset, line, the element and attribute it sits in, the bytes around it), whether
 * the document is strict UTF-8, whether the product's own pepXML reader -- {@link
 * CometPepXmlValidator}, which {@code validate-comet-outputs} applies to every search -- accepts
 * it, and whether the JDK's own XML parser reads it to the end. The Limelight converter is not run
 * here: it is a Java program reading a document that declares UTF-8, and a conforming XML parser
 * must refuse a byte sequence that is not UTF-8 in such a document, so the JDK parser's answer is
 * what it would meet. Every line is {@code PROBE|pepxml-run-folder ...|key|value}, ASCII only.
 * Exit 0 unless the helper itself could not run a case.
 */
public final class PepXmlRunFolderProbe {

    /** At most this many non-ASCII places are printed per case. */
    private static final int PLACES = 12;

    private PepXmlRunFolderProbe() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 5) {
            System.err.println("usage: PepXmlRunFolderProbe COMET RELEASE WORK SPECTRUM FASTA");
            System.exit(2);
        }
        Path comet = Path.of(args[0]).toAbsolutePath();
        String release = args[1];
        Path work = Path.of(args[2]).toAbsolutePath().resolve(release);
        Path served = Path.of(args[3]).toAbsolutePath();
        Path fasta = Path.of(args[4]).toAbsolutePath();
        String tag = "pepxml-run-folder " + release;
        print(tag, "java", "sun.jnu.encoding=" + System.getProperty("sun.jnu.encoding")
                + " os.name=" + System.getProperty("os.name"));
        byte[] spectrum = withoutCarriageReturns(Files.readAllBytes(served));
        CanonicalParamsWriter writer =
                new CanonicalParamsWriter(BuildIdentity.of("1.0.0", "unknown", Instant.now()));
        ToolRunner runner =
                new ToolRunner(new ProcessService(Clock.systemUTC()), Duration.ofMinutes(10));
        Path plain = work.resolve("ascii");
        Path accented = work.resolve("protéomique run");
        int broken = 0;
        broken += runCase(tag + " ascii", comet, release, plain, plain, spectrum, fasta, writer, runner);
        broken += runCase(tag + " run-folder-e-acute", comet, release, accented, plain, spectrum,
                fasta, writer, runner);
        broken += runCase(tag + " tierb-shape", comet, release, accented.resolve("home"),
                accented.resolve("home"), spectrum, fasta, writer, runner);
        System.exit(broken == 0 ? 0 : 1);
    }

    private static int runCase(String label, Path comet, String release, Path projectParent,
            Path spectrumFolder, byte[] spectrumBytes, Path fasta, CanonicalParamsWriter writer,
            ToolRunner runner) {
        try {
            Files.createDirectories(spectrumFolder);
            Path spectrum = spectrumFolder.resolve("k562_3.mzML");
            Files.write(spectrum, spectrumBytes);
            RunLayout run = RunLayout.of(new ProjectLayout(projectParent.resolve("project")),
                    Instant.parse("2026-12-03T00:00:00Z"), new RunId("probe"));
            Files.createDirectories(run.parametersDirectory());
            Files.createDirectories(run.cometOutputDirectory());
            CometParameters model =
                    ReleaseDefaults.load(MetadataLoader.loadBundled(), ToolVersion.parse(release))
                            .withText("database_name", fasta.toString(), ValueOrigin.USER)
                            .withDecoySource(DecoySource.COMET_INTERNAL_CONCATENATED, ValueOrigin.USER)
                            .withWorkflowEnforcedOutputs();
            Files.write(run.cometParamsFile(), writer.bytes(model), StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE);
            CometSearchCommands commands = CometSearchCommands.databaseFromParameterFile(comet, run);
            OutputBase base = new OutputBase(1, spectrum, "k562_3");
            ToolCommand command = commands.command(base);
            print(label, "route", "argv=" + text(command.argv().toString()) + " cwd="
                    + text(command.workingDirectory().toString()));
            ToolRunOutcome outcome;
            try {
                outcome = runner.run(command);
            } catch (IOException refused) {
                print(label, "outcome", "NOT STARTED: " + text(refused.getMessage()));
                return 0;
            }
            Path pepXml = run.pepXmlFile("k562_3");
            String exit = outcome.exitCode().isPresent()
                    ? Integer.toString(outcome.exitCode().getAsInt()) : "none";
            if (!Files.isRegularFile(pepXml)) {
                print(label, "outcome", "exit " + exit + "; no pepXML at " + text(pepXml.toString()));
                return 0;
            }
            byte[] xml = Files.readAllBytes(pepXml);
            print(label, "outcome", "exit " + exit + "; pepXML " + xml.length + " bytes");
            places(label, xml);
            int invalid = firstInvalidUtf8(xml);
            print(label, "utf8", invalid < 0 ? "strict UTF-8 throughout"
                    : "NOT strict UTF-8: first bad byte at offset " + invalid);
            try {
                PepXmlSummary summary = CometPepXmlValidator.validate(run, base);
                print(label, "product-reader", "ACCEPTED by CometPepXmlValidator: "
                        + summary.spectrumQueries() + " spectrum_query elements");
            } catch (IOException refused) {
                print(label, "product-reader", "REFUSED by CometPepXmlValidator: "
                        + text(refused.getMessage()));
            }
            print(label, "xml-parser", parse(xml));
            return 0;
        } catch (IOException | RuntimeException failure) {
            print(label, "probe-error", text(failure.toString()));
            return 1;
        }
    }

    /** Every attribute or text holding a byte outside ASCII, once each, with where it is. */
    private static void places(String label, byte[] xml) {
        Map<String, String> found = new LinkedHashMap<>();
        int count = 0;
        for (int at = 0; at < xml.length; at++) {
            if ((xml[at] & 0x80) == 0) {
                continue;
            }
            count++;
            String where = where(xml, at);
            if (!found.containsKey(where) && found.size() < PLACES) {
                int line = 1;
                for (int i = 0; i < at; i++) {
                    if (xml[i] == '\n') {
                        line++;
                    }
                }
                found.put(where, "offset " + at + " (line " + line + "): "
                        + escape(xml, Math.max(0, at - 24), Math.min(xml.length, at + 24)));
            }
        }
        print(label, "non-ascii", count == 0 ? "none: every byte is ASCII"
                : count + " byte(s) outside ASCII in " + found.size() + " place(s)"
                        + (found.size() == PLACES ? " (the first " + PLACES + ")" : ""));
        for (Map.Entry<String, String> place : found.entrySet()) {
            print(label, "place", place.getKey() + " -- " + place.getValue());
        }
    }

    /** The element and attribute (or text) a byte sits in, read back from the byte. */
    private static String where(byte[] xml, int at) {
        int open = at;
        while (open > 0 && xml[open] != '<' && xml[open] != '>') {
            open--;
        }
        if (xml[open] == '>') {
            int start = open;
            while (start > 0 && xml[start] != '<') {
                start--;
            }
            return "text of <" + name(xml, start + 1) + ">";
        }
        String element = name(xml, open + 1);
        int quote = at;
        while (quote > open && xml[quote] != '"') {
            quote--;
        }
        int equals = quote - 1;
        int nameEnd = equals;
        int nameStart = nameEnd;
        while (nameStart > open && xml[nameStart - 1] != ' ' && xml[nameStart - 1] != '\n') {
            nameStart--;
        }
        String attribute = new String(xml, nameStart, Math.max(0, nameEnd - nameStart),
                StandardCharsets.ISO_8859_1);
        return element + "/@" + attribute;
    }

    private static String name(byte[] xml, int from) {
        int to = from;
        while (to < xml.length && xml[to] != ' ' && xml[to] != '>' && xml[to] != '\n'
                && xml[to] != '/') {
            to++;
        }
        return new String(xml, from, to - from, StandardCharsets.ISO_8859_1);
    }

    private static int firstInvalidUtf8(byte[] bytes) {
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        ByteBuffer input = ByteBuffer.wrap(bytes);
        return decoder.decode(input, CharBuffer.allocate(bytes.length), true).isError()
                ? input.position() : -1;
    }

    private static String parse(byte[] xml) {
        try {
            XMLInputFactory factory = XMLInputFactory.newDefaultFactory();
            factory.setProperty(XMLInputFactory.SUPPORT_DTD, Boolean.FALSE);
            XMLStreamReader reader = factory.createXMLStreamReader(new ByteArrayInputStream(xml));
            int events = 0;
            while (reader.hasNext()) {
                reader.next();
                events++;
            }
            return "the JDK's XML parser read it to the end (" + events + " events)";
        } catch (XMLStreamException notWellFormed) {
            return "the JDK's XML parser REFUSED it: " + text(notWellFormed.getMessage());
        }
    }

    private static byte[] withoutCarriageReturns(byte[] raw) {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(raw.length);
        for (byte value : raw) {
            if (value != '\r') {
                out.write(value);
            }
        }
        return out.toByteArray();
    }

    private static String escape(byte[] bytes, int from, int to) {
        StringBuilder out = new StringBuilder();
        for (int i = from; i < to; i++) {
            int value = bytes[i] & 0xff;
            if (value >= 0x20 && value < 0x7f) {
                out.append((char) value);
            } else {
                out.append(String.format("\\x%02X", value));
            }
        }
        return out.toString();
    }

    private static String text(String value) {
        StringBuilder out = new StringBuilder();
        value.codePoints().forEach(c -> {
            if (c >= 0x20 && c < 0x7f) {
                out.append((char) c);
            } else {
                out.append(String.format("\\u%04X", c));
            }
        });
        return out.toString();
    }

    private static void print(String label, String key, String value) {
        System.out.println("PROBE|" + label + "|" + key + "|" + value);
    }
}
