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

package org.cometgui.app.e2e.tierb;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * What a Tier B launch did, written into the failure when its bridge never wrote its port file --
 * so that a release runner's log, which keeps nothing else (the release job uploads no report),
 * says what the installed application did (PHASE-16 unit 10c round 3; release run 10's Windows
 * launch waited three minutes and the log showed nothing of it).
 *
 * <p>It names: the launched process, alive or ended and with what status; the processes this test
 * JVM started that are alive (on Windows the launcher restarts itself, W6, and the JVM is that
 * child); what the bridge waited on -- the port file, its directory and what is in it, the {@code
 * JAVA_TOOL_OPTIONS} passed and the agent jar; the tail of the launched process's standard output
 * and standard error, which {@link LaunchedCometGui} writes to files beside the port file as they
 * arrive; and the application's own log. CometGUI writes no log file of its own at start-up (it has
 * no logging framework), so that part lists any {@code *.log} or JVM crash file ({@code
 * hs_err_pid*}, {@code replay_pid*}) under the fresh home and the launch directory, with its tail,
 * and the fresh home's files.
 *
 * <p>Bounded so that it fits the 6000 characters the release grader prints of a failure ({@code
 * release_e2e_grade.py}): each part has a character budget and says what it left out. No secret
 * exists in a launch; the environment is not printed beyond {@code JAVA_TOOL_OPTIONS}, which holds
 * two paths.
 */
final class LaunchDiagnosis {

    /** The longest a printed line may be. */
    static final int LINE_CHARACTERS = 240;

    /** Budgets, in characters, for each part that can grow. */
    static final int STDOUT_BUDGET = 800;

    static final int STDERR_BUDGET = 1500;

    static final int LOG_BUDGET = 700;

    static final int LISTING_BUDGET = 600;

    private static final int MAX_LOGS = 3;

    private static final int MAX_PROCESSES = 12;

    private static final int WALK_DEPTH = 8;

    /**
     * One launch, as {@link LaunchedCometGui#start} made it.
     *
     * @param executable the launcher started
     * @param home the fresh user home
     * @param launchDirectory the launched process's working directory
     * @param portFile where the bridge was told to write its port
     * @param bridgeJar the agent jar
     * @param javaToolOptions the {@code JAVA_TOOL_OPTIONS} passed
     * @param standardOutput the file the launched process's standard output is written to
     * @param standardError the file its standard error is written to
     */
    record Launch(
            Path executable,
            Path home,
            Path launchDirectory,
            Path portFile,
            Path bridgeJar,
            String javaToolOptions,
            Path standardOutput,
            Path standardError) {}

    private LaunchDiagnosis() {}

    /**
     * The diagnosis.
     *
     * @param launch the launch
     * @param state the launched process's state: {@code "alive"}, or {@code "ended, exit status N"}
     * @param processes {@link #processes()}, or what stands for it
     * @return the text, several lines, each part labelled
     */
    static String describe(Launch launch, String state, List<String> processes) {
        StringBuilder text = new StringBuilder();
        text.append("WHAT THE LAUNCH DID (Tier B; the bridge wrote no port file):\n");
        text.append("* the launched process ")
                .append(launch.executable())
                .append(": ")
                .append(state)
                .append('\n');
        text.append("* processes this test JVM started, alive now (pid, parent, command): ");
        if (processes.isEmpty()) {
            text.append("none\n");
        } else {
            text.append(processes.size()).append('\n');
            for (String process : processes) {
                text.append("  | ").append(cut(process)).append('\n');
            }
        }
        Path directory = launch.portFile().toAbsolutePath().getParent();
        text.append("* the bridge waited on ")
                .append(launch.portFile())
                .append(": ")
                .append(Files.isRegularFile(launch.portFile()) ? "present" : "absent")
                .append("; its directory ")
                .append(directory == null ? "(none)" : directory)
                .append(
                        directory != null && Files.isDirectory(directory)
                                ? " exists, holding: " + listing(directory, 1, LISTING_BUDGET)
                                : " DOES NOT EXIST")
                .append('\n');
        text.append("* JAVA_TOOL_OPTIONS passed: ")
                .append(launch.javaToolOptions())
                .append("\n* the agent jar ")
                .append(launch.bridgeJar())
                .append(": ")
                .append(size(launch.bridgeJar()))
                .append('\n');
        tail(text, "standard output", launch.standardOutput(), STDOUT_BUDGET);
        tail(text, "standard error", launch.standardError(), STDERR_BUDGET);
        text.append(
                "* the application's own log: CometGUI writes no log file at start-up (no logging"
                        + " framework); log and JVM crash files under the fresh home and the launch"
                        + " directory: ");
        List<Path> logs = new ArrayList<>(logs(launch.home()));
        logs.addAll(logs(launch.launchDirectory()));
        if (logs.isEmpty()) {
            text.append("none\n");
        } else {
            text.append(logs.size()).append('\n');
            for (Path log : logs.subList(0, Math.min(MAX_LOGS, logs.size()))) {
                tail(text, "log", log, LOG_BUDGET / Math.min(MAX_LOGS, logs.size()));
            }
        }
        text.append("* the fresh home ")
                .append(launch.home())
                .append(
                        Files.isDirectory(launch.home())
                                ? " holds: " + listing(launch.home(), WALK_DEPTH, LISTING_BUDGET)
                                : " DOES NOT EXIST")
                .append('\n');
        return text.toString();
    }

    /**
     * The processes this JVM started, directly or not, that are alive: pid, parent pid and command.
     *
     * @return one line each, at most a dozen
     */
    static List<String> processes() {
        try (Stream<ProcessHandle> descendants = ProcessHandle.current().descendants()) {
            return descendants
                    .filter(ProcessHandle::isAlive)
                    .limit(MAX_PROCESSES)
                    .map(
                            process ->
                                    "pid "
                                            + process.pid()
                                            + ", parent "
                                            + process.parent()
                                                    .map(parent -> Long.toString(parent.pid()))
                                                    .orElse("?")
                                            + ": "
                                            + process.info().command().orElse("(command unknown)"))
                    .toList();
        }
    }

    private static void tail(StringBuilder text, String what, Path file, int budget) {
        text.append("* ").append(what).append(" (").append(file).append("): ");
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException | UncheckedIOException unreadable) {
            text.append(Files.exists(file) ? "unreadable: " + unreadable : "no such file")
                    .append('\n');
            return;
        }
        int from = lines.size();
        int used = 0;
        while (from > 0 && used + cut(lines.get(from - 1)).length() + 5 <= budget) {
            from--;
            used += cut(lines.get(from)).length() + 5;
        }
        text.append(
                        lines.isEmpty()
                                ? "empty"
                                : "the last "
                                        + (lines.size() - from)
                                        + " of "
                                        + lines.size()
                                        + " line(s)")
                .append('\n');
        for (String line : lines.subList(from, lines.size())) {
            text.append("  | ").append(cut(line)).append('\n');
        }
    }

    private static List<Path> logs(Path directory) {
        if (!Files.isDirectory(directory)) {
            return List.of();
        }
        try (Stream<Path> walked = Files.walk(directory, WALK_DEPTH)) {
            return walked.filter(Files::isRegularFile)
                    .filter(
                            path -> {
                                String name = String.valueOf(path.getFileName());
                                return name.endsWith(".log")
                                        || name.startsWith("hs_err_pid")
                                        || name.startsWith("replay_pid");
                            })
                    .sorted()
                    .toList();
        } catch (IOException | UncheckedIOException unreadable) {
            return List.of();
        }
    }

    private static String listing(Path directory, int depth, int budget) {
        List<String> entries;
        try (Stream<Path> walked = Files.walk(directory, depth)) {
            entries =
                    walked.filter(path -> !path.equals(directory))
                            .sorted()
                            .map(
                                    path ->
                                            directory.relativize(path)
                                                    + (Files.isDirectory(path)
                                                            ? "/"
                                                            : " (" + size(path) + ")"))
                            .toList();
        } catch (IOException | UncheckedIOException unreadable) {
            return "(unreadable: " + unreadable + ")";
        }
        if (entries.isEmpty()) {
            return "nothing";
        }
        StringBuilder shown = new StringBuilder();
        int count = 0;
        for (String entry : entries) {
            if (shown.length() + entry.length() + 2 > budget) {
                break;
            }
            shown.append(count == 0 ? "" : ", ").append(entry);
            count++;
        }
        if (count < entries.size()) {
            shown.append(" ... and ").append(entries.size() - count).append(" more");
        }
        return shown.toString();
    }

    private static String size(Path file) {
        try {
            return Files.size(file) + " bytes";
        } catch (IOException missing) {
            return "DOES NOT EXIST";
        }
    }

    private static String cut(String line) {
        return line.length() <= LINE_CHARACTERS
                ? line
                : line.substring(0, LINE_CHARACTERS) + " [... cut]";
    }
}
