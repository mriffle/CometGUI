/*
 * CometGUI -- Comet to Percolator proteomics search workflow with provenance.
 * Copyright (C) 2026 Michael Riffle and the University of Washington
 * SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
 */

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

/**
 * What the pinned JDK itself does on a release runner (PHASE-16 unit 9), run by
 * scripts/ci/release-platform-checks.sh with the toolchain's java in source-file mode. It is
 * not product code and is never packaged: it measures the JDK, so that what it finds is labelled
 * the JDK's behaviour and never the packaged launcher's.
 *
 * <p>Every line it prints that the script grades starts with {@code PROBE|}. Three modes:
 *
 * <ul>
 *   <li>{@code jnu PARENT}: the JVM's encodings, then whether it can form, create, write, read and
 *       list a directory whose name is {@link #ACCENTED} under PARENT. The non-ASCII name comes
 *       from this source (Unicode escapes), never from the environment, so the only thing tested
 *       is whether the JVM can form a non-ASCII path under the locale it was started in.
 *   <li>{@code move DIR}: what {@code Files.move} with {@code ATOMIC_MOVE}, with and without
 *       {@code REPLACE_EXISTING}, does to an existing target in DIR, and what the file store is.
 *   <li>{@code argv PYTHON}: Windows only. A native program built with a narrow {@code main}
 *       (Comet, Percolator) receives the command line the C runtime builds from {@code
 *       GetCommandLineA}, i.e. the UTF-16 command line converted to the ANSI code page. A child
 *       Python started by {@code ProcessBuilder}, as the product starts its tools, prints that
 *       narrow command line in hex; each argument is reported as surviving it or not.
 * </ul>
 */
public final class PlatformProbe {

    /** "protéomique łódź": é and ó are in Windows-1252, ł and ź are not. */
    static final String ACCENTED = "protéomique łódź";

    /** The arguments the argv mode passes: ASCII, Windows-1252 only, and beyond it. */
    static final List<String> ARGV = List.of("ascii-only", "protéomique", "łódź");

    private PlatformProbe() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("usage: PlatformProbe jnu PARENT | move DIR | argv PYTHON");
            System.exit(2);
        }
        switch (args[0]) {
            case "jnu" -> jnu(args[1]);
            case "move" -> move(Path.of(args[1]));
            case "argv" -> argv(args[1]);
            default -> {
                System.err.println("unknown mode " + args[0]);
                System.exit(2);
            }
        }
    }

    private static void line(String key, Object value) {
        System.out.println("PROBE|" + key + "|" + value);
    }

    private static void jnu(String parent) {
        line("sun.jnu.encoding", System.getProperty("sun.jnu.encoding"));
        line("native.encoding", System.getProperty("native.encoding"));
        line("file.encoding", System.getProperty("file.encoding"));
        line("java.home", System.getProperty("java.home"));
        try {
            Path directory = Path.of(parent).resolve(ACCENTED);
            Files.createDirectories(directory);
            Path file = directory.resolve("lu.txt");
            Files.writeString(file, ACCENTED, StandardCharsets.UTF_8);
            String back = Files.readString(file, StandardCharsets.UTF_8);
            List<String> names;
            try (Stream<Path> listed = Files.list(Path.of(parent))) {
                names = listed.map(p -> String.valueOf(p.getFileName())).toList();
            }
            boolean listedBack =
                    names.stream()
                            .anyMatch(
                                    n ->
                                            java.text.Normalizer.normalize(
                                                            n, java.text.Normalizer.Form.NFC)
                                                    .equals(ACCENTED));
            line(
                    "path",
                    back.equals(ACCENTED) && listedBack
                            ? "FORMED"
                            : "WRONG read=" + back.equals(ACCENTED) + " listed=" + names);
        } catch (RuntimeException | IOException failed) {
            line("path", "REFUSED " + failed.getClass().getName() + ": " + failed.getMessage());
        }
    }

    private static void move(Path dir) throws IOException {
        Files.createDirectories(dir);
        FileStore store = Files.getFileStore(dir);
        line("filestore", store.type() + " (" + store.name() + ")");
        for (boolean replace : new boolean[] {false, true}) {
            Path source = dir.resolve("source-" + replace + ".tmp");
            Path target = dir.resolve("target-" + replace);
            Files.writeString(target, "the old target");
            Files.writeString(source, "the new content");
            String outcome;
            try {
                if (replace) {
                    Files.move(
                            source,
                            target,
                            StandardCopyOption.ATOMIC_MOVE,
                            StandardCopyOption.REPLACE_EXISTING);
                } else {
                    Files.move(source, target, StandardCopyOption.ATOMIC_MOVE);
                }
                outcome =
                        Files.readString(target).equals("the new content") && !Files.exists(source)
                                ? "REPLACED"
                                : "OTHER target=" + Files.readString(target);
            } catch (IOException failed) {
                outcome = "THREW " + failed.getClass().getName() + ": " + failed.getMessage();
            }
            line(replace ? "move.atomic+replace" : "move.atomic", outcome);
        }
        // Measured, not graded: the same move while another handle holds the target open for
        // reading (a reader of a marker or record at the moment it is replaced).
        Path source = dir.resolve("source-open.tmp");
        Path target = dir.resolve("target-open");
        Files.writeString(target, "the old target");
        Files.writeString(source, "the new content");
        String outcome;
        try (InputStream held = Files.newInputStream(target)) {
            held.read();
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE);
            outcome = "REPLACED";
        } catch (IOException failed) {
            outcome = "THREW " + failed.getClass().getName() + ": " + failed.getMessage();
        }
        line("move.atomic.target-open", outcome);
    }

    private static void argv(String python) throws IOException, InterruptedException {
        Charset ansi = Charset.forName(System.getProperty("sun.jnu.encoding"));
        line("sun.jnu.encoding", ansi.name());
        List<String> command = new ArrayList<>();
        command.add(python);
        command.add("-c");
        command.add(
                "import ctypes, sys; k = ctypes.windll.kernel32; k.GetCommandLineA.restype ="
                        + " ctypes.c_char_p; k.GetACP.restype = ctypes.c_uint;"
                        + " sys.stdout.write('%d %s' % (k.GetACP(), k.GetCommandLineA().hex()))");
        command.addAll(ARGV);
        Process child = new ProcessBuilder(command).redirectErrorStream(true).start();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        child.getInputStream().transferTo(out);
        int exit = child.waitFor();
        String text = out.toString(StandardCharsets.US_ASCII).trim();
        line("argv.child-exit", exit);
        String[] parts = text.split(" ", 2);
        if (exit != 0 || parts.length != 2) {
            line("argv.child-output", text);
            return;
        }
        line("argv.acp", parts[0]);
        String narrow = new String(HexFormat.of().parseHex(parts[1]), ansi);
        line("argv.narrow-command-line.hex", parts[1]);
        for (int i = 0; i < ARGV.size(); i++) {
            String argument = ARGV.get(i);
            boolean encodable = ansi.newEncoder().canEncode(argument);
            line(
                    "argv." + i,
                    (narrow.contains(argument) ? "SURVIVES" : "LOST")
                            + " encodable-in-" + ansi.name() + "=" + encodable);
        }
    }
}
