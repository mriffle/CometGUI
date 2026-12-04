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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * What a Tier B launch whose bridge never wrote its port file reports ({@link LaunchDiagnosis};
 * Phase 16 unit 10c round 3): every part the release runner's log needs, each from the files a
 * launch leaves, within the 6000 characters the release grader prints of a failure.
 */
class LaunchDiagnosisTest {

    @TempDir private Path scratch;

    private LaunchDiagnosis.Launch launch(boolean withDirectories) throws IOException {
        Path launchFiles = scratch.resolve("launch-1");
        Path home = scratch.resolve("home");
        Path cwd = launchFiles.resolve("cwd");
        Path bridge = scratch.resolve("bridge");
        Path jar = bridge.resolve("cometgui-e2e-bridge.jar");
        if (withDirectories) {
            Files.createDirectories(cwd);
            Files.createDirectories(home.resolve("data").resolve("logs"));
            Files.createDirectories(bridge);
            Files.write(jar, new byte[1234]);
            Files.writeString(home.resolve("data").resolve("settings.json"), "{}");
            Files.write(
                    home.resolve("data").resolve("logs").resolve("start.log"),
                    IntStream.rangeClosed(1, 50).mapToObj(n -> "start log line " + n).toList(),
                    StandardCharsets.UTF_8);
            Files.writeString(cwd.resolve("hs_err_pid4242.log"), "# A fatal error\n# here\n");
            Files.write(
                    launchFiles.resolve("stdout.txt"),
                    List.of("out one", "out two", "out three"),
                    StandardCharsets.UTF_8);
            Files.write(
                    launchFiles.resolve("stderr.txt"),
                    IntStream.rangeClosed(1, 200)
                            .mapToObj(n -> "err " + n + " " + "x".repeat(n == 200 ? 400 : 20))
                            .toList(),
                    StandardCharsets.UTF_8);
        }
        return new LaunchDiagnosis.Launch(
                launchFiles.resolve("CometGUI-launcher"),
                home,
                cwd,
                launchFiles.resolve("bridge.port"),
                jar,
                "-javaagent:" + jar + "=port-file=" + launchFiles.resolve("bridge.port"),
                launchFiles.resolve("stdout.txt"),
                launchFiles.resolve("stderr.txt"));
    }

    @Test
    @DisplayName(
            "a launch that wrote no port file is described: the process, what the bridge waited"
                    + " on, the tails of standard output and error, the logs and the fresh home")
    void everyPartIsThere() throws IOException {
        LaunchDiagnosis.Launch launch = launch(true);
        String text =
                LaunchDiagnosis.describe(
                        launch,
                        "alive",
                        List.of("pid 11, parent 10: /x/CometGUI", "pid 12, parent 11: /x/java"));
        String launchFiles = String.valueOf(launch.portFile().getParent());
        assertAll(
                () ->
                        assertTrue(
                                text.contains(
                                        "the launched process " + launch.executable() + ": alive"),
                                text),
                () ->
                        assertTrue(
                                text.contains(
                                        "alive now (pid, parent, command): 2\n"
                                                + "  | pid 11, parent 10: /x/CometGUI\n"
                                                + "  | pid 12, parent 11: /x/java\n"),
                                text),
                () ->
                        assertTrue(
                                text.contains(
                                        "the bridge waited on "
                                                + launch.portFile()
                                                + ": absent; its directory "
                                                + launchFiles
                                                + " exists, holding: cwd/, stderr.txt ("),
                                text),
                () ->
                        assertTrue(
                                text.contains(
                                        "JAVA_TOOL_OPTIONS passed: "
                                                + launch.javaToolOptions()
                                                + "\n"),
                                text),
                () ->
                        assertTrue(
                                text.contains(
                                        "the agent jar " + launch.bridgeJar() + ": 1234 bytes"),
                                text),
                () ->
                        assertTrue(
                                text.contains(
                                        "standard output ("
                                                + launch.standardOutput()
                                                + "): the last 3 of 3 line(s)\n"
                                                + "  | out one\n  | out two\n  | out three\n"),
                                text),
                () ->
                        assertTrue(
                                text.contains(
                                        "standard error ("
                                                + launch.standardError()
                                                + "): the last "),
                                text),
                () -> assertTrue(text.contains(" of 200 line(s)\n"), text),
                () ->
                        assertTrue(
                                text.contains(
                                        "  | err 200 "
                                                + "x".repeat(LaunchDiagnosis.LINE_CHARACTERS - 8)
                                                + " [... cut]\n"),
                                text),
                () -> assertTrue(text.contains("  | err 199 "), text),
                () ->
                        assertFalse(
                                text.contains("  | err 1 "),
                                "the head of standard error is past the budget"),
                () -> assertTrue(text.contains("CometGUI writes no log file at start-up"), text),
                () -> assertTrue(text.contains("directory: 2\n"), text),
                () ->
                        assertTrue(
                                text.contains(
                                        "* log ("
                                                + launch.home()
                                                        .resolve("data")
                                                        .resolve("logs")
                                                        .resolve("start.log")
                                                + "): the last "),
                                text),
                () -> assertTrue(text.contains("  | start log line 50\n"), text),
                () ->
                        assertTrue(
                                text.contains(
                                        "* log ("
                                                + launch.launchDirectory()
                                                        .resolve("hs_err_pid4242.log")
                                                + "): the last 2 of 2 line(s)\n"
                                                + "  | # A fatal error\n"),
                                text),
                () ->
                        assertTrue(
                                text.contains(
                                        "the fresh home "
                                                + launch.home()
                                                + " holds: data/, data/logs/,"
                                                + " data/logs/start.log ("),
                                text),
                () -> assertTrue(text.contains("data/settings.json (2 bytes)"), text),
                () -> assertTrue(text.length() <= 5600, () -> text.length() + " characters"));
    }

    @Test
    @DisplayName(
            "an ended launch with nothing on disk says so: the exit status, no port directory, no"
                    + " agent jar, no output files, no logs, no home")
    void nothingThereIsSaid() throws IOException {
        LaunchDiagnosis.Launch launch = launch(false);
        String text = LaunchDiagnosis.describe(launch, "ended, exit status 1", List.of());
        List<String> want =
                List.of(
                        ": ended, exit status 1\n",
                        "alive now (pid, parent, command): none\n",
                        "its directory " + launch.portFile().getParent() + " DOES NOT EXIST\n",
                        "the agent jar " + launch.bridgeJar() + ": DOES NOT EXIST\n",
                        "standard output (" + launch.standardOutput() + "): no such file\n",
                        "standard error (" + launch.standardError() + "): no such file\n",
                        "the launch directory: none\n",
                        "the fresh home " + launch.home() + " DOES NOT EXIST\n");
        assertTrue(
                want.stream().allMatch(text::contains),
                () ->
                        "missing: "
                                + want.stream()
                                        .filter(part -> !text.contains(part))
                                        .collect(Collectors.joining(" | "))
                                + "\n"
                                + text);
    }

    @Test
    @DisplayName("the processes listed are this JVM's live descendants, by pid, parent and command")
    void processesAreThisJvmsDescendants() throws IOException, InterruptedException {
        // A child that stays alive until its standard input closes.
        Path waits =
                Files.writeString(
                        scratch.resolve("Waits.java"),
                        "class Waits { public static void main(String[] a) throws Exception {"
                                + " System.out.println(\"up\"); System.out.flush();"
                                + " System.in.read(); } }");
        Process child =
                new ProcessBuilder(javaExecutable(), waits.toString())
                        .redirectErrorStream(true)
                        .start();
        try {
            assertTrue(
                    new String(child.getInputStream().readNBytes(2), StandardCharsets.UTF_8)
                            .equals("up"),
                    "the child started");
            assertTrue(child.isAlive(), "the child is alive while it is listed");
            List<String> listed = LaunchDiagnosis.processes();
            String want =
                    "pid "
                            + child.pid()
                            + ", parent "
                            + ProcessHandle.current().pid()
                            + ": "
                            + child.info().command().orElseThrow();
            assertTrue(listed.contains(want), () -> want + " not in " + listed);
        } finally {
            child.getOutputStream().close();
            child.waitFor();
        }
    }

    private static String javaExecutable() {
        return Path.of(System.getProperty("java.home"), "bin", "java").toString();
    }
}
