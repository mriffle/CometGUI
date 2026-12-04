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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.cometgui.app.e2e.scenario.Screen;
import org.cometgui.app.e2e.support.EndToEnd;
import org.cometgui.app.e2e.support.FreshHome;
import org.cometgui.app.e2e.support.RunnerLocale;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.io.TempDir;

/**
 * The launcher's locale in Tier B: the harness's own locale control (Phase 14 unit 7; design
 * decision P14-9), and the Linux launcher's repair of it (Phase 16 unit 8), each through the
 * installed archive, each launched exactly as the Tier B scenarios launch it except that its
 * environment names no locale at all -- no {@code LC_ALL}, {@code LC_CTYPE} or {@code LANG}, this
 * build host's own state.
 *
 * <p><strong>The control, through jpackage's native launcher</strong> ({@link
 * InstalledCometGui#nativeLauncher()}, which the installed {@code bin/CometGUI} execs): started
 * directly, it starts the JVM in whatever locale it is given, as the whole installed launcher did
 * before Phase 16. The assertion every Tier B launch makes, {@link RunnerLocale#assertUtf8()} over
 * what the <em>launched process</em> reports through its bridge, must then fail loudly, naming the
 * encoding. A harness whose locale check could not go red here would let a runner with no UTF-8
 * locale lose the non-ASCII coverage without a word.
 *
 * <p><strong>The repair, through the installed launcher</strong> ({@code bin/CometGUI}, {@code
 * packaging/linux/CometGUI.sh}): with the same environment, the launched process reports a UTF-8
 * {@code sun.jnu.encoding} and {@code LC_CTYPE=C.UTF-8}, which the launcher set and nothing else
 * did; it reads its {@code XDG_DATA_HOME} -- under a home whose name has a space and an accented
 * letter -- unharmed; and the product's own path handling then uses it: the Tool Manager installs
 * Comet into the application data directory under that home, and the installed executable is there
 * on disk. Measured on 2026-10-23, before the repair: the launched JVM saw the accented letter as
 * two U+FFFD characters, so {@code PlatformFileSystemAccess} could not represent {@code
 * XDG_DATA_HOME}, ignored it without a word, and fell back to {@code user.home} -- the account's
 * home from the password database, not {@code HOME} -- where the install then wrote the tool cache.
 * So that neither launch can write into the real account's home, each is given {@code -Duser.home}
 * naming a directory of the test's own, which the repaired launch must leave empty; the Tier B
 * scenarios are not.
 *
 * <p>Reads outside the module: as {@link TierBApplication}, minus the {@code D-006} fixture.
 */
@EndToEnd
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TierBLocaleControlTest {

    /** How long the bridge, and then the window, may take to appear. */
    private static final Duration START = Duration.ofMinutes(3);

    /** The Comet the repaired launch installs. */
    private static final String COMET = "2026.03.0";

    /** The locale the launcher sets when the environment names none (L1). */
    private static final String REPAIRED_CTYPE = "C.UTF-8";

    private Path work;

    private Path bridgeJar;

    private InstalledCometGui installed;

    private PackagedDisplay display;

    private LaunchedCometGui launched;

    @BeforeAll
    void install(@TempDir Path scratch) throws IOException {
        work = scratch.toRealPath();
        bridgeJar = BridgeJar.build(work.resolve("bridge").resolve("cometgui-e2e-bridge.jar"));
        installed =
                InstalledCometGui.install(
                        InstalledCometGui.builtArchive(), work.resolve("install"));
        display = PackagedDisplay.start(work.resolve("display"));
    }

    @AfterAll
    void stopAndUninstall() throws IOException {
        try {
            stop();
            if (display != null) {
                display.close();
            }
        } finally {
            if (installed != null) {
                installed.uninstall();
            }
        }
    }

    @Test
    @Order(1)
    @DisplayName(
            "the control: jpackage's native launcher, started with no locale in its environment,"
                    + " gives a process with a non-UTF-8 sun.jnu.encoding, and the harness's"
                    + " assertion fails naming it")
    void theLocaleAssertionFailsLoudly() throws IOException {
        Path accountHome = Files.createDirectories(work.resolve("account-home-native"));
        launch("native", installed.nativeLauncher(), accountHome);
        launched.connect(START);
        Map<String, String> reported = launched.environment();
        RunnerLocale locale = launched.locale();
        AssertionError refused = assertThrows(AssertionError.class, locale::assertUtf8);
        System.out.println("[locale control] the assertion's message: " + refused.getMessage());
        String encoding = reported.get(RunnerLocale.SUN_JNU_ENCODING);
        try {
            assertAll(
                    "the launched process, with no locale: " + reported,
                    () -> assertFalse(reported.containsKey("LC_ALL"), "LC_ALL is unset"),
                    () -> assertFalse(reported.containsKey("LC_CTYPE"), "LC_CTYPE is unset"),
                    () -> assertFalse(reported.containsKey("LANG"), "LANG is unset"),
                    () ->
                            assertEquals(
                                    installed.runtime().toString(),
                                    reported.get("java.home"),
                                    "it is the installed runtime"),
                    () ->
                            assertEquals(
                                    installed.nativeLauncher().toString(),
                                    reported.get("jpackage.app-path"),
                                    "it is jpackage's native launcher"),
                    () -> assertFalse(locale.isUtf8(), "sun.jnu.encoding=" + encoding),
                    () ->
                            assertTrue(
                                    refused.getMessage()
                                            .startsWith(
                                                    "The end-to-end harness needs a UTF-8 runner,"
                                                            + " and the packaged CometGUI (pid "
                                                            + launched.endpoint().pid()
                                                            + ") has sun.jnu.encoding="
                                                            + encoding
                                                            + ", not UTF-8"),
                                    refused.getMessage()),
                    () ->
                            assertTrue(
                                    refused.getMessage()
                                            .contains("LC_ALL unset, LC_CTYPE unset, LANG unset"),
                                    refused.getMessage()));
        } finally {
            stop();
        }
    }

    @Test
    @Order(2)
    @DisplayName(
            "the repair: the installed launcher, started with no locale in its environment, gives"
                    + " a UTF-8 process that reads a non-ASCII XDG_DATA_HOME unharmed and installs"
                    + " a tool under it")
    void theInstalledLauncherStartsTheJvmInAUtf8Locale() throws IOException {
        Path accountHome = Files.createDirectories(work.resolve("account-home-installed"));
        FreshHome home = launch("installed", installed.launcher(), accountHome);
        assertEquals(LaunchedCometGui.WINDOW_TITLE, launched.attach(START));
        Map<String, String> reported = launched.environment();
        System.out.println("[locale repair] the launched process reports: " + reported);
        launched.locale().assertUtf8();
        assertAll(
                "the launched process, started through bin/CometGUI with no locale: " + reported,
                () -> assertFalse(reported.containsKey("LC_ALL"), "LC_ALL is still unset"),
                () ->
                        assertEquals(
                                REPAIRED_CTYPE,
                                reported.get("LC_CTYPE"),
                                "the launcher set LC_CTYPE, and only that"),
                () -> assertFalse(reported.containsKey("LANG"), "LANG is still unset"),
                () ->
                        assertEquals(
                                installed.nativeLauncher().toString(),
                                reported.get("jpackage.app-path"),
                                "bin/CometGUI exec'd jpackage's native launcher"),
                () ->
                        assertEquals(
                                home.dataHome().toString(),
                                reported.get("XDG_DATA_HOME"),
                                "XDG_DATA_HOME, with its accented letter, reached the JVM"
                                        + " unharmed"),
                () ->
                        assertEquals(
                                accountHome.toString(),
                                reported.get("user.home"),
                                "a fallback could only have written into the test's own"
                                        + " directory"));

        Screen screen = new Screen(launched.driver());
        screen.show("tool-manager");
        screen.await(
                "tool-manager-summary",
                "the Tool Manager to read its list",
                said -> !"The tool list has not been read yet.".equals(said),
                Duration.ofMinutes(2));
        String row = "tool-row-comet-" + COMET.replace('.', '_') + "-1";
        screen.ui().clickOn(row + "-install");
        String state =
                screen.await(
                        row + "-state",
                        "the Comet install to end",
                        said ->
                                said.equals("CometGUI-managed: installed")
                                        || said.contains("did not succeed"),
                        Duration.ofMinutes(5));
        String failure =
                screen.ui().exists(row + "-failure") ? screen.ui().textOf(row + "-failure") : "";
        String path = screen.ui().exists(row + "-path") ? screen.ui().textOf(row + "-path") : "";
        System.out.println("[locale repair] Install Comet " + COMET + ": " + state + "; " + path);
        String prefix = "Installed at: " + home.applicationDataDirectory() + "/";
        assertAll(
                "the product's own path handling, under " + home.applicationDataDirectory(),
                () ->
                        assertEquals(
                                "CometGUI-managed: installed",
                                state,
                                () -> "the row says why it failed: " + failure),
                () ->
                        assertTrue(
                                path.startsWith(prefix),
                                () -> "installed under the non-ASCII data directory: " + path),
                () ->
                        assertTrue(
                                path.startsWith(prefix)
                                        && Files.isExecutable(
                                                Path.of(path.substring("Installed at: ".length()))),
                                () -> "the installed executable is on disk at " + path),
                () ->
                        assertEquals(
                                List.of(),
                                contents(accountHome),
                                "nothing fell back to user.home"));
    }

    /**
     * Starts one launch with no locale in its environment, from a fresh home whose name has a space
     * and an accented letter.
     *
     * @param name the launch's own directory name
     * @param executable the installation's launcher or its native launcher
     * @param accountHome what {@code user.home} is to be
     * @return the fresh home
     */
    private FreshHome launch(String name, Path executable, Path accountHome) throws IOException {
        FreshHome home =
                FreshHome.create(
                        Files.createDirectories(work.resolve("homes-" + name)),
                        FreshHome.Naming.SPACE_AND_NON_ASCII);
        Path launch = work.resolve("launch-" + name);
        launched =
                LaunchedCometGui.start(
                        installed,
                        display,
                        home.home(),
                        launch.resolve("cwd"),
                        bridgeJar,
                        launch.resolve("bridge.port"),
                        List.of("-Duser.home=" + accountHome),
                        Set.of("LC_ALL"),
                        executable);
        return home;
    }

    private void stop() {
        if (launched != null) {
            LaunchedCometGui ending = launched;
            launched = null;
            ending.close();
            System.out.println("[locale control] the application printed: " + ending.output());
        }
    }

    private static List<String> contents(Path tree) throws IOException {
        try (Stream<Path> walk = Files.walk(tree)) {
            return walk.map(path -> tree.relativize(path).toString())
                    .filter(path -> !path.isEmpty())
                    .sorted()
                    .toList();
        }
    }
}
