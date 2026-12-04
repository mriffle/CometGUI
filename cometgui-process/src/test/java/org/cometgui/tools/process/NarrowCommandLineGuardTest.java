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

package org.cometgui.tools.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.cometgui.domain.ports.ToolCommand;
import org.cometgui.tools.process.fakes.FakeTools;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The Windows narrow-command-line guard (PHASE-16 unit 9 round 3): on Windows a tool started with
 * an argument its code page cannot hold is refused before the start, naming the argument;
 * elsewhere, and for what the code page can hold, nothing is refused. Every host here is a string,
 * so this runs on Linux.
 */
class NarrowCommandLineGuardTest {

    /** Release run 2's measured Windows: Windows Server, ANSI code page 1252. */
    private static final NarrowCommandLineGuard WINDOWS_1252 =
            new NarrowCommandLineGuard("Windows Server 2025", "Cp1252");

    private static final Path WORK = Path.of("work").toAbsolutePath();

    private static ToolCommand command(String... argv) {
        return new ToolCommand(List.of(argv), WORK, Map.of());
    }

    private static String refusal(NarrowCommandLineGuard guard, ToolCommand command) {
        return assertThrows(IOException.class, () -> guard.check(command)).getMessage();
    }

    @Nested
    @DisplayName("on Windows with code page 1252")
    class Windows1252 {

        @Test
        @DisplayName("release run 2's lost argument is refused, with the whole message")
        void theMeasuredLossIsRefused() {
            String message =
                    refusal(
                            WINDOWS_1252,
                            command(
                                    "C:\\cache\\comet.exe",
                                    "-PC:\\run\\comet.params",
                                    "C:\\data\\protéomique łódź\\a.mzML"));

            assertEquals(
                    "CometGUI did not start comet.exe: argument 2 of its command line,"
                            + " \"C:\\data\\protéomique łódź\\a.mzML\", holds 'ł' (U+0142),"
                            + " 'ź' (U+017A), which this Windows system's code page (Cp1252)"
                            + " cannot represent. Windows would give comet.exe a different name in"
                            + " its place, so it could fail to find the file or use the wrong one."
                            + " Use folders and file names whose characters this system's code"
                            + " page can hold -- for example, move the files to a folder whose"
                            + " name has none of the characters above -- and start it again.",
                    message);
        }

        @Test
        @DisplayName("what code page 1252 holds passes: é, ó and the rest of protéomique")
        void latinOnePasses() throws IOException {
            WINDOWS_1252.check(
                    command("C:\\cache\\percolator.exe", "C:\\data\\protéomique ódé\\a.pin"));
            assertTrue(WINDOWS_1252.active());
        }

        @Test
        @DisplayName("the program's own path is an argument too: argument 0")
        void theProgramPathIsChecked() {
            String message = refusal(WINDOWS_1252, command("C:\\łódź\\comet.exe", "x"));

            assertTrue(
                    message.startsWith("CometGUI did not start comet.exe: argument 0 "), message);
        }

        @Test
        @DisplayName("the first argument that does not survive is the one named")
        void theFirstIsNamed() {
            String message = refusal(WINDOWS_1252, command("java.exe", "ok", "ł1", "ź2"));

            assertTrue(message.contains("argument 2 of its command line, \"ł1\""), message);
        }

        @Test
        @DisplayName("each lost character is named once, a supplementary one by its code point")
        void eachCharacterOnce() {
            String message =
                    refusal(WINDOWS_1252, command("java.exe", "ł-ł-\uD83D\uDE00-\uD83D\uDE00"));

            assertTrue(
                    message.contains("holds 'ł' (U+0142), '\uD83D\uDE00' (U+1F600), which"),
                    message);
        }

        @Test
        @DisplayName("java.exe is narrow too: the converter and PDV are refused like Comet")
        void javaIsNarrow() {
            String message =
                    refusal(
                            WINDOWS_1252,
                            command("C:\\CometGUI\\runtime\\bin\\java.exe", "-jar", "c.jar", "ł"));

            assertTrue(message.startsWith("CometGUI did not start java.exe: argument 3 "), message);
        }

        @Test
        @DisplayName("explorer.exe reads UTF-16 and is never refused, whatever its case or folder")
        void explorerIsWide() throws IOException {
            WINDOWS_1252.check(command("explorer.exe", "/select,C:\\łódź\\a.txt"));
            WINDOWS_1252.check(command("C:\\Windows\\EXPLORER.EXE", "/select,C:\\łódź\\a.txt"));
            WINDOWS_1252.check(command("C:/Windows/Explorer.exe", "/select,C:\\łódź\\a.txt"));
        }

        @Test
        @DisplayName("a program merely named like explorer is still narrow")
        void onlyExplorerItself() {
            refusal(WINDOWS_1252, command("C:\\tools\\notexplorer.exe", "ł"));
            refusal(WINDOWS_1252, command("C:\\explorer.exe\\comet.exe", "ł"));
        }
    }

    @Nested
    @DisplayName("the code page is the platform's, never assumed")
    class CodePages {

        @Test
        @DisplayName("a system set to UTF-8 (code page 65001) refuses nothing")
        void utf8RefusesNothing() throws IOException {
            new NarrowCommandLineGuard("Windows 11", "UTF-8")
                    .check(command("comet.exe", "C:\\protéomique łódź\\東京.mzML"));
        }

        @Test
        @DisplayName("a Japanese system (MS932) holds 東京 and not ł")
        void japanese() throws IOException {
            // MS932 is in the JDK's jdk.charsets module; without it this test fails, loudly.
            assertTrue(Charset.isSupported("MS932"), "this JDK has no MS932");
            NarrowCommandLineGuard guard = new NarrowCommandLineGuard("Windows 11", "MS932");

            guard.check(command("comet.exe", "C:\\東京\\a.mzML"));
            String message = refusal(guard, command("comet.exe", "C:\\łódź\\a.mzML"));

            assertTrue(message.contains("code page (MS932) cannot represent"), message);
        }

        @Test
        @DisplayName("an unset code page: ASCII passes, anything else is refused as unknown")
        void unsetCodePage() throws IOException {
            NarrowCommandLineGuard guard = new NarrowCommandLineGuard("Windows 10", null);

            guard.check(command("comet.exe", "C:\\data\\a b\\x.mzML"));
            String message = refusal(guard, command("comet.exe", "é"));

            assertTrue(
                    message.contains(
                            "holds 'é' (U+00E9), which this Windows system's code page, which could"
                                    + " not be determined (sun.jnu.encoding is unset), so only"
                                    + " ASCII is known to survive, cannot represent."),
                    message);
        }

        @Test
        @DisplayName("a code page this runtime cannot name is treated as ASCII only, and quoted")
        void unknownCodePages() {
            for (String name : List.of("x-no-such-code-page", "not a name!", " ")) {
                String message =
                        refusal(new NarrowCommandLineGuard("Windows 10", name), command("a", "é"));
                assertTrue(message.contains("(sun.jnu.encoding is \"" + name + "\")"), message);
            }
        }

        @Test
        @DisplayName("encoder: a known name gives its encoder, an unknown or blank one none")
        void encoders() {
            assertEquals(
                    Charset.forName("windows-1252"),
                    NarrowCommandLineGuard.encoder(" Cp1252 ").charset());
            assertNull(NarrowCommandLineGuard.encoder(null));
            assertNull(NarrowCommandLineGuard.encoder(""));
            assertNull(NarrowCommandLineGuard.encoder("x-no-such-code-page"));
            assertNull(NarrowCommandLineGuard.encoder("not a name!"));
        }

        @Test
        @DisplayName("unencodable: ASCII-only when there is no encoder; 0x7F survives, 0x80 not")
        void asciiBoundary() {
            assertEquals(Set.of(), NarrowCommandLineGuard.unencodable("\u007F~ a", null));
            assertEquals(Set.of("\u0080"), NarrowCommandLineGuard.unencodable("a\u0080", null));
            assertEquals(
                    List.of("ł", "ź"),
                    List.copyOf(
                            NarrowCommandLineGuard.unencodable(
                                    "łódź ł", StandardCharsets.ISO_8859_1.newEncoder())));
        }
    }

    @Nested
    @DisplayName("only Windows is checked")
    class Hosts {

        @Test
        @DisplayName("Linux, macOS, Darwin and an unset os.name refuse nothing")
        void elsewhereNothing() throws IOException {
            for (String os : new String[] {"Linux", "Mac OS X", "Darwin", null}) {
                NarrowCommandLineGuard guard = new NarrowCommandLineGuard(os, "ANSI_X3.4-1968");
                guard.check(command("/opt/comet", "/data/protéomique łódź/a.mzML"));
                assertFalse(guard.active(), String.valueOf(os));
            }
        }

        @Test
        @DisplayName("os.name is read without regard to case or surrounding space")
        void windowsNames() {
            for (String os : List.of("Windows 11", " windows server 2022", "WINDOWS 10")) {
                assertTrue(new NarrowCommandLineGuard(os, "Cp1252").active(), os);
                refusal(new NarrowCommandLineGuard(os, "Cp1252"), command("comet.exe", "ł"));
            }
        }

        @Test
        @DisplayName("ofThisJvm reads this JVM's os.name")
        void thisJvm() {
            assertEquals(
                    System.getProperty("os.name").startsWith("Windows"),
                    NarrowCommandLineGuard.ofThisJvm().active());
        }

        @Test
        @DisplayName("fileName: the last element of a Windows or POSIX path")
        void fileNames() {
            assertEquals("b.exe", NarrowCommandLineGuard.fileName("C:\\a\\b.exe"));
            assertEquals("b.exe", NarrowCommandLineGuard.fileName("C:/a\\b.exe"));
            assertEquals("b.exe", NarrowCommandLineGuard.fileName("C:\\a/b.exe"));
            assertEquals("java", NarrowCommandLineGuard.fileName("/usr/bin/java"));
            assertEquals("java", NarrowCommandLineGuard.fileName("java"));
        }
    }

    @Nested
    @DisplayName("through the process service")
    class ThroughTheService {

        private ProcessService windowsService() {
            return new ProcessService(
                    Clock.systemUTC(), StandardCharsets.UTF_8, Duration.ofSeconds(5), WINDOWS_1252);
        }

        @Test
        @DisplayName("the start is refused with the guard's message and the tool never runs")
        void refusedBeforeTheStart(@TempDir Path tmp) {
            ToolCommand command =
                    FakeTools.command(tmp, "write-files", "ran.txt=yes", "łódź.txt=x");
            int index = command.argv().indexOf("łódź.txt=x");

            IOException refused =
                    assertThrows(
                            IOException.class,
                            () -> windowsService().start(command, new RecordingListener()));

            assertTrue(
                    refused.getMessage().contains("argument " + index + " of its command line"),
                    refused.getMessage());
            assertFalse(Files.exists(tmp.resolve("ran.txt")), "the tool ran");
        }

        @Test
        @DisplayName("startWithInput is guarded the same way")
        void standardInputToo(@TempDir Path tmp) {
            ToolCommand command =
                    FakeTools.command(tmp, "write-files", "ran.txt=yes", "łódź.txt=x");

            assertThrows(
                    IOException.class,
                    () ->
                            windowsService()
                                    .startWithInput(
                                            command, new byte[] {1}, new RecordingListener()));
            assertFalse(Files.exists(tmp.resolve("ran.txt")), "the tool ran");
        }

        @Test
        @DisplayName("a command the code page holds starts and runs as before")
        void holdableRuns(@TempDir Path tmp) throws IOException, InterruptedException {
            StartedProcess started =
                    windowsService()
                            .start(
                                    FakeTools.command(tmp, "exit-code", "0"),
                                    new RecordingListener());

            assertEquals(0, started.waitForExit());
        }
    }
}
