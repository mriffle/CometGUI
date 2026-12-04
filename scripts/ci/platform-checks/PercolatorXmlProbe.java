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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.cometgui.domain.ports.ProcessListener;
import org.cometgui.domain.ports.ProcessRunner;
import org.cometgui.domain.ports.RunningProcess;
import org.cometgui.domain.ports.ToolCommand;
import org.cometgui.domain.tools.HostPlatform;
import org.cometgui.domain.tools.ToolCapability;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.tools.api.ToolRunOutcome;
import org.cometgui.tools.api.ToolRunner;
import org.cometgui.tools.percolator.PercolatorCapabilityProbe;
import org.cometgui.tools.percolator.PercolatorOption;
import org.cometgui.tools.percolator.PoutCommandLineRepair;
import org.cometgui.tools.percolator.PoutDocument;
import org.cometgui.tools.percolator.SyntheticPin;
import org.cometgui.tools.process.ProcessService;
import org.cometgui.tools.process.WindowsCodePage;

/**
 * DIAGNOSTIC, grades nothing: why the product's Percolator probe does or does not observe XML
 * output from one binary (PHASE-16 unit 10e; {@code release-platform-checks.sh} check 7). Run with
 * the single-file source launcher and the product's module jars on the class path:
 *
 * <pre>
 *   java -cp JARS PercolatorXmlProbe.java PERCOLATOR VERSION WORK
 * </pre>
 *
 * <p>PERCOLATOR is the executable, fetched and verified at its pin (check 5a). It is copied into
 * {@code WORK/exe-ascii/} and into {@code WORK/protéomique run/} -- named here, not on the
 * command line, because the Java launcher on Windows reads its own arguments in the ANSI code page
 * -- and the product's own {@link PercolatorCapabilityProbe}, unchanged, at its own fixture size
 * and through the product's own {@link ProcessService} and {@link ToolRunner} (the 120 s timeout
 * of {@code ToolManagerWiring.PROBE_TIMEOUT}), probes it three times:
 *
 * <ul>
 *   <li>{@code ascii}: the executable in {@code exe-ascii}, the probe's workspace in {@code
 *       WORK/ws-ascii} -- the control;
 *   <li>{@code exe-e-acute}: the executable in {@code protéomique run}, the workspace in
 *       {@code ws-ascii} -- the shape of release run 12's Tier B scenario, whose managed
 *       Percolator lived under a home of that name while the probe's workspace was the runner's
 *       ASCII temporary directory;
 *   <li>{@code workspace-e-acute}: the executable in {@code exe-ascii}, the workspace in {@code
 *       WORK/ws-é} -- the PIN and the XML file's own path hold the letter instead.
 * </ul>
 *
 * <p>The probe's runs are watched, not re-made: a {@link ProcessRunner} between the probe's {@link
 * ToolRunner} and the {@link ProcessService} prints each command the probe gave and how it ended,
 * and, for the two XML runs ({@code -X}, {@code -X -Z}), the moment the process has exited and
 * before the probe moves on: the argument array, the exit code, the last lines of standard output
 * and standard error, and the document the run named -- absent, its size, {@link PoutDocument}'s
 * own reading (the parse exception's text, the root, the namespace, the PSM count, the decoy
 * values) and the probe's rule applied to it, the bytes around its first non-ASCII byte, and the
 * {@code <command_line>} element as written, every non-ASCII byte shown as {@code \xNN}; and
 * (unit 10e round 2, after the owner chose to repair that element on Windows) the verdict of the
 * product's {@code PoutCommandLineRepair} on the document -- the rule the probe itself now applies
 * first -- with the code page read from {@code sun.jnu.encoding} as the product reads it, the
 * original's SHA-256 and, when repaired, the copy's SHA-256 and the probe's rule applied to the
 * copy. Then the
 * capabilities the product's probe returned. Before the cases, the binary's own {@code -h}: its
 * exit code, its version banner and its lines naming the two XML options.
 *
 * <p>Every line is {@code PROBE|percolator-xml ...|key|value}, ASCII only (a non-ASCII character
 * is printed as a backslash, u and four hex digits). Exit 0 unless the helper itself could not
 * run a case.
 */
public final class PercolatorXmlProbe {

    /** {@code ToolManagerWiring.PROBE_TIMEOUT}: the product's probe timeout. */
    private static final Duration PROBE_TIMEOUT = Duration.ofSeconds(120);

    /** How many lines of standard error's end are printed (two of standard output's). */
    private static final int TAIL = 6;

    /** How many bytes either side of the first non-ASCII byte are printed. */
    private static final int AROUND = 24;

    /** The host, by the product's own reading of os.name and os.arch. */
    private static HostPlatform host;

    private PercolatorXmlProbe() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 3) {
            System.err.println("usage: PercolatorXmlProbe PERCOLATOR VERSION WORK");
            System.exit(2);
        }
        Path binary = Path.of(args[0]).toAbsolutePath();
        ToolVersion version = ToolVersion.parse(args[1]);
        Path work = Path.of(args[2]).toAbsolutePath();
        Files.createDirectories(work);
        String tag = "percolator-xml " + version.text();
        host = HostPlatform.of(System.getProperty("os.name"), System.getProperty("os.arch"))
                .orElseThrow();
        print(tag, "java", "sun.jnu.encoding=" + System.getProperty("sun.jnu.encoding")
                + " native.encoding=" + System.getProperty("native.encoding")
                + " file.encoding=" + System.getProperty("file.encoding")
                + " os.name=" + System.getProperty("os.name") + " host=" + host.id());
        byte[] bytes = Files.readAllBytes(binary);
        print(tag, "binary", text(binary.toString()) + " sha256 "
                + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))
                + " (" + bytes.length + " bytes)");
        ProcessService service = new ProcessService(Clock.systemUTC());
        Path asciiExe = place(binary, work.resolve("exe-ascii"));
        Path accentedExe = place(binary, work.resolve("protéomique run"));
        help(tag, new ToolRunner(service, PROBE_TIMEOUT), asciiExe, work);
        int broken = 0;
        broken += probe(tag + " ascii", service, version, host, asciiExe, work.resolve("ws-ascii"));
        broken += probe(tag + " exe-e-acute", service, version, host, accentedExe,
                work.resolve("ws-ascii"));
        broken += probe(tag + " workspace-e-acute", service, version, host, asciiExe,
                work.resolve("ws-é"));
        System.exit(broken == 0 ? 0 : 1);
    }

    private static Path place(Path binary, Path folder) throws IOException {
        Files.createDirectories(folder);
        Path copy = folder.resolve(binary.getFileName().toString());
        Files.copy(binary, copy, StandardCopyOption.REPLACE_EXISTING);
        copy.toFile().setExecutable(true);
        return copy;
    }

    /* (b): the binary's own help text and version banner, by the product's process service. */
    private static void help(String tag, ToolRunner runner, Path exe, Path work) {
        List<String> argv = List.of(exe.toString(), "-h");
        try {
            ToolRunOutcome outcome = runner.run(new ToolCommand(argv, work, Map.of()));
            print(tag, "help", "argv=" + text(argv.toString()) + " exit "
                    + (outcome.timedOut() ? "TIMED OUT" : outcome.exitCode().orElse(-1))
                    + "; " + outcome.standardOutput().size() + " stdout line(s), "
                    + outcome.standardError().size() + " stderr line(s)");
            List<String> all = outcome.errorFirst();
            for (int i = 0; i < Math.min(2, all.size()); i++) {
                print(tag, "help.banner", text(all.get(i)));
            }
            int shown = 0;
            for (String line : all) {
                if (shown < 8 && line.matches(".*(xmloutput|decoy-xml-output).*")) {
                    print(tag, "help.option", text(line.strip()));
                    shown++;
                }
            }
            if (shown == 0) {
                print(tag, "help.option", "no line names xmloutput or decoy-xml-output");
            }
        } catch (IOException failure) {
            print(tag, "help", "could not run: " + text(failure.toString()));
        }
    }

    /* (a) and (c): one probe by the product's class, its runs watched. */
    private static int probe(String label, ProcessService service, ToolVersion version,
            HostPlatform host, Path exe, Path parent) {
        try {
            Files.createDirectories(parent);
            print(label, "placement", "executable=" + text(exe.toString()) + " workspace-parent="
                    + text(parent.toString()) + " environment={} (the probe's ToolCommand)");
            Watcher watcher = new Watcher(label, service);
            PercolatorCapabilityProbe probe =
                    new PercolatorCapabilityProbe(new ToolRunner(watcher, PROBE_TIMEOUT),
                            SyntheticPin.PROBE_TARGET_ROWS, parent);
            Set<ToolCapability> observed = probe.probe(ToolName.PERCOLATOR, version, host, exe);
            Set<String> names = new TreeSet<>();
            observed.forEach(capability -> names.add(capability.name()));
            print(label, "capabilities", watcher.runs + " run(s); observed " + names);
            print(label, "verdict", "XML_OUTPUT "
                    + (observed.contains(ToolCapability.XML_OUTPUT) ? "observed" : "NOT observed")
                    + ", XML_DECOY_OUTPUT "
                    + (observed.contains(ToolCapability.XML_DECOY_OUTPUT) ? "observed"
                            : "NOT observed"));
            return 0;
        } catch (IOException | RuntimeException failure) {
            print(label, "probe-threw", text(failure.toString()));
            return 1;
        }
    }

    /** Sits between the probe's ToolRunner and the process service; changes nothing it passes. */
    private static final class Watcher implements ProcessRunner {

        private final String label;
        private final ProcessService delegate;
        private int runs;

        Watcher(String label, ProcessService delegate) {
            this.label = label;
            this.delegate = delegate;
        }

        @Override
        public RunningProcess start(ToolCommand command, ProcessListener listener)
                throws IOException {
            int run = ++runs;
            List<String> out = Collections.synchronizedList(new ArrayList<>());
            List<String> err = Collections.synchronizedList(new ArrayList<>());
            return delegate.start(command, new ProcessListener() {
                @Override
                public void onStandardOutput(String line) {
                    out.add(line);
                    listener.onStandardOutput(line);
                }

                @Override
                public void onStandardError(String line) {
                    err.add(line);
                    listener.onStandardError(line);
                }

                @Override
                public void onExit(int exitCode) {
                    try {
                        report(label, run, command, exitCode, out, err);
                    } catch (RuntimeException failure) {
                        print(label, "run " + run, "could not report: " + text(failure.toString()));
                    } finally {
                        listener.onExit(exitCode);
                    }
                }
            });
        }
    }

    private static void report(String label, int run, ToolCommand command, int exitCode,
            List<String> out, List<String> err) {
        List<String> argv = command.argv();
        int x = argv.indexOf(PercolatorOption.XML_OUTPUT.spelling());
        String key = "run " + run;
        List<String> options = argv.subList(1, argv.size() - 1);
        if (x < 0) {
            print(label, key, "options=" + text(options.toString()) + " exit " + exitCode + "; "
                    + out.size() + " stdout line(s)");
            return;
        }
        boolean decoys = argv.contains(PercolatorOption.XML_DECOY_OUTPUT.spelling());
        print(label, key + "|argv", text(argv.toString()));
        print(label, key + "|working-directory", text(command.workingDirectory().toString())
                + " environment=" + command.environment());
        print(label, key + "|exit", Integer.toString(exitCode));
        tail(label, key + "|stdout", out, 2);
        tail(label, key + "|stderr", err, TAIL);
        Path document = Path.of(argv.get(x + 1));
        int expected = SyntheticPin.PROBE_TARGET_ROWS * (decoys ? 2 : 1);
        String rule = "the probe's rule: the percolator_out namespace, " + expected
                + " psm elements" + (decoys ? ", both decoy values" : "");
        if (!Files.isRegularFile(document)) {
            print(label, key + "|document", "ABSENT: " + text(document.toString()) + "; " + rule
                    + ": REJECTED");
            return;
        }
        byte[] bytes;
        try {
            bytes = Files.readAllBytes(document);
        } catch (IOException failure) {
            print(label, key + "|document", "UNREADABLE: " + text(failure.toString()));
            return;
        }
        String size = bytes.length + " bytes";
        try {
            PoutDocument read = PoutDocument.read(document);
            boolean accepted = read.isPercolatorOutput() && read.psmCount() == expected
                    && (!decoys || read.hasBothDecoyValues());
            print(label, key + "|document", size + "; PARSED: root=" + read.rootElement()
                    + " namespace=" + read.namespace() + " psm elements=" + read.psmCount()
                    + " decoy values=" + read.psmDecoyValues() + "; " + rule + ": "
                    + (accepted ? "ACCEPTED" : "REJECTED"));
        } catch (IOException notRead) {
            print(label, key + "|document", size + "; NOT READ: " + text(notRead.getMessage())
                    + "; " + rule + ": REJECTED");
        }
        repair(label, key, document, bytes, expected, decoys);
        around(label, key, bytes);
        commandLine(label, key, bytes);
    }

    /*
     * PHASE-16 unit 10e round 2: the rule the probe and run-percolator apply first, with the code
     * page the product reads (WindowsCodePage.ofThisJvm, sun.jnu.encoding), and both digests.
     */
    private static void repair(String label, String key, Path document, byte[] bytes,
            int expected, boolean decoys) {
        String codePage = WindowsCodePage.ofThisJvm();
        PoutCommandLineRepair rule = PoutCommandLineRepair.on(host.operatingSystem(), codePage);
        String head = "code page " + text(String.valueOf(codePage))
                + " (sun.jnu.encoding, read now); original sha256 " + sha256(bytes) + " ("
                + bytes.length + " bytes); ";
        PoutCommandLineRepair.Verdict verdict = rule.judge(document, bytes);
        if (verdict instanceof PoutCommandLineRepair.Repaired repaired) {
            PoutDocument read = repaired.document();
            boolean accepted = read.isPercolatorOutput() && read.psmCount() == expected
                    && (!decoys || read.hasBothDecoyValues());
            print(label, key + "|repair", head + "REPAIRED: <" + PoutCommandLineRepair.ELEMENT
                    + "> decoded from " + text(repaired.codePage()) + " (" + repaired.charset()
                    + "); copy sha256 " + sha256(repaired.copy()) + " (" + repaired.copy().length
                    + " bytes); the copy PARSED: psm elements=" + read.psmCount()
                    + " decoy values=" + read.psmDecoyValues() + "; the probe's rule: "
                    + (accepted ? "ACCEPTED" : "REJECTED") + "; element now \""
                    + text(repaired.commandLine()) + "\"");
        } else if (verdict instanceof PoutCommandLineRepair.Refused refused) {
            print(label, key + "|repair", head + "REFUSED: " + text(refused.reason()));
        } else {
            print(label, key + "|repair", head + "NOT NEEDED: "
                    + text(((PoutCommandLineRepair.NotNeeded) verdict).why()));
        }
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static void tail(String label, String key, List<String> lines, int last) {
        List<String> copy;
        synchronized (lines) {
            copy = new ArrayList<>(lines);
        }
        print(label, key, copy.size() + " line(s)" + (copy.isEmpty() ? "" : "; the last "
                + Math.min(last, copy.size()) + ":"));
        for (String line : copy.subList(Math.max(0, copy.size() - last), copy.size())) {
            print(label, key, "  | " + text(line));
        }
    }

    /* The bytes around the first byte above 0x7F, with its offset, line and column. */
    private static void around(String label, String key, byte[] bytes) {
        int at = -1;
        for (int i = 0; i < bytes.length && at < 0; i++) {
            if ((bytes[i] & 0xFF) > 0x7F) {
                at = i;
            }
        }
        if (at < 0) {
            print(label, key + "|non-ascii", "none: every byte is ASCII");
            return;
        }
        int line = 1;
        int column = 1;
        for (int i = 0; i < at; i++) {
            if (bytes[i] == '\n') {
                line++;
                column = 1;
            } else {
                column++;
            }
        }
        int from = Math.max(0, at - AROUND);
        int to = Math.min(bytes.length, at + AROUND);
        StringBuilder hex = new StringBuilder();
        for (int i = from; i < to; i++) {
            hex.append(i == at ? "[" : "").append(String.format("%02X", bytes[i] & 0xFF))
                    .append(i == at ? "]" : "").append(i + 1 < to ? " " : "");
        }
        print(label, key + "|non-ascii", "first at byte offset " + at + " (line " + line
                + ", column " + column + "): " + hex + " = \"" + escape(bytes, from, to) + "\"");
    }

    /* The <command_line> element as written. */
    private static void commandLine(String label, String key, byte[] bytes) {
        String latin = new String(bytes, java.nio.charset.StandardCharsets.ISO_8859_1);
        int open = latin.indexOf("<command_line>");
        int close = open < 0 ? -1 : latin.indexOf("</command_line>", open);
        if (open < 0 || close < 0) {
            print(label, key + "|command_line", "no <command_line> element");
            return;
        }
        int end = Math.min(close + "</command_line>".length(), open + 700);
        print(label, key + "|command_line", escape(bytes, open, end)
                + (end < close ? " ...(cut)" : ""));
    }

    private static String escape(byte[] bytes, int from, int to) {
        StringBuilder shown = new StringBuilder();
        for (int i = from; i < to; i++) {
            int value = bytes[i] & 0xFF;
            if (value >= 0x20 && value < 0x7F) {
                shown.append((char) value);
            } else {
                shown.append(String.format("\\x%02X", value));
            }
        }
        return shown.toString();
    }

    /* A Java string, ASCII only: anything else as \\uXXXX. */
    private static String text(String value) {
        StringBuilder shown = new StringBuilder();
        for (char c : value.toCharArray()) {
            if (c >= 0x20 && c < 0x7F) {
                shown.append(c);
            } else {
                shown.append(String.format("\\u%04X", (int) c));
            }
        }
        return shown.toString();
    }

    private static void print(String label, String key, String value) {
        System.out.println("PROBE|" + label + "|" + key + "|" + value);
    }
}
