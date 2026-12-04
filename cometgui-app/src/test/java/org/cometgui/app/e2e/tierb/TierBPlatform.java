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
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The platform a Tier B run installs and drives the packaged artefact on (Phase 16 unit 10c): the
 * one fact every Tier B class branches on, read once from {@code os.name}.
 *
 * <ul>
 *   <li>{@link #LINUX}: the reference platform -- the {@code .tar.gz} archive, installed by {@code
 *       scripts/package/install-archive.sh}, shown on the project Xvfb;
 *   <li>{@link #WINDOWS}: the {@code .msi}, installed by {@code msiexec} as {@code
 *       scripts/package/smoke-installed-windows.py} installs it (W0), shown on the runner's own
 *       desktop;
 *   <li>{@link #MACOS}: the {@code .dmg}, its {@code CometGUI.app} copied out with {@code ditto} as
 *       {@code scripts/package/smoke-installed-macos.py} does (M0), shown on the runner's own
 *       window server.
 * </ul>
 */
public enum TierBPlatform {
    /** Linux x86-64. */
    LINUX("_build/package/linux", "CometGUI-*-linux-x86_64.tar.gz"),

    /** Windows x64. */
    WINDOWS("_build/package/windows/image", "CometGUI-*.msi"),

    /** macOS (Apple silicon on the hosted runner). */
    MACOS("_build/package/macos/image", "CometGUI-*.dmg");

    private final String directory;

    private final String artefactGlob;

    TierBPlatform(String directory, String artefactGlob) {
        this.directory = directory;
        this.artefactGlob = artefactGlob;
    }

    /**
     * The platform this JVM runs on.
     *
     * @return it
     * @throws IllegalStateException on an operating system with no packaged artefact
     */
    public static TierBPlatform current() {
        return of(System.getProperty("os.name", ""));
    }

    /**
     * The platform an {@code os.name} names.
     *
     * @param osName the property's value
     * @return the platform
     * @throws IllegalStateException if it names none of the three
     */
    static TierBPlatform of(String osName) {
        String name = osName.toLowerCase(Locale.ROOT);
        if (name.startsWith("linux")) {
            return LINUX;
        }
        if (name.startsWith("windows")) {
            return WINDOWS;
        }
        if (name.startsWith("mac") || name.contains("darwin")) {
            return MACOS;
        }
        throw new IllegalStateException(
                "no packaged CometGUI is built for os.name=" + osName + "; Tier B cannot run here");
    }

    /**
     * Where {@code scripts/package/build-app-image.sh} leaves this platform's artefact, from the
     * repository root ({@code scripts/ci/release-package.sh} copies it from there into the release
     * directory).
     *
     * @return {@code _build/package/linux}, {@code _build/package/windows/image} or {@code
     *     _build/package/macos/image}
     */
    public String builtDirectory() {
        return directory;
    }

    /**
     * The artefact's file name pattern in {@link #builtDirectory()}.
     *
     * @return a glob for {@link java.nio.file.Files#newDirectoryStream(Path, String)}
     */
    public String artefactGlob() {
        return artefactGlob;
    }

    /**
     * The separator of a {@code PATH} list here.
     *
     * @return {@code ;} on Windows, {@code :} elsewhere
     */
    public String pathSeparator() {
        return this == WINDOWS ? ";" : ":";
    }

    /**
     * Whether a path the launched application reported names the expected file: by string on Linux
     * (as Tier B always compared there), and as paths elsewhere, which on Windows compares without
     * regard to case as the file system does.
     *
     * @param expected the path the harness computed
     * @param reported what the application reported, or {@code null}
     * @return whether they name the same path
     */
    public boolean samePath(Path expected, String reported) {
        if (reported == null) {
            return false;
        }
        if (this == LINUX) {
            return expected.toString().equals(reported);
        }
        return expected.equals(expected.getFileSystem().getPath(reported));
    }

    /**
     * What is wrong with the {@code PATH} a JVM started by jpackage's Windows launcher reports,
     * given the {@code PATH} the launcher was started with -- or empty when it is exactly what the
     * launcher makes of it.
     *
     * <p>The launcher's rule, from OpenJDK 25's jpackage sources (tag {@code jdk-25.0.4+1}, the
     * runtime the product bundles). {@code WinLauncher.cpp}, {@code launchApp}: the application
     * directory is the launcher's own directory's {@code app} ({@code appDirPath =
     * FileUtils::mkpath() << appImageRoot << _T("app")}, {@code appImageRoot} the directory of the
     * launcher's module path), and the library variable is {@code PATH} ({@code
     * .setLibEnvVariableName(_T("PATH"))}). {@code AppLauncher.cpp}, {@code createJvmLauncher}:
     * {@code if (!libEnvVariableContainsAppDir()) (*jvm).addEnvVariable(libEnvVarName,
     * SysInfo::getEnvVariable(std::nothrow, libEnvVarName) + FileUtils::pathSeparator +
     * appDirPath);} -- the given value, a {@code ;}, and the application directory, appended,
     * nothing removed or reordered; {@code libEnvVariableContainsAppDir} splits {@code PATH} on
     * {@code ;} and looks for {@code appDirPath} as a whole entry, both lowered to lower case. The
     * restarted child ({@code needRestartLauncher}, which restarts exactly when that entry is
     * missing) inherits the new {@code PATH}, finds the entry, and adds nothing more. Release run
     * 11 (2026-12-03) measured exactly this: for the given {@code C:\Windows\System32;C:\Windows},
     * the given value, {@code ;} and {@code
     * C:\Users\runneradmin\AppData\Local\Temp\junit-...\install\CometGUI\app}.
     *
     * <p>Whether the given value already holds the directory is decided as the launcher decides it,
     * by text without regard to case; the appended entry is compared with the expected directory as
     * a path ({@link #samePath}, which on Windows ignores case as the file system does), because
     * the launcher spells it from its own module path, not from the harness's.
     *
     * @param given the {@code PATH} the launcher was started with
     * @param reported the {@code PATH} the launched JVM reported, or {@code null}
     * @param applicationDirectory the installed launcher's directory's {@code app}
     * @return what is wrong, naming both values and the rule; empty when nothing is
     */
    static Optional<String> windowsLauncherPathProblem(
            String given, String reported, Path applicationDirectory) {
        String rule =
                "; jpackage's Windows launcher passes on the PATH it was given unchanged and, when"
                        + " no entry of it is its application directory "
                        + applicationDirectory
                        + ", appends ';' and that directory (OpenJDK 25 AppLauncher.cpp"
                        + " createJvmLauncher), so the launched JVM's PATH must be "
                        + given
                        + ";"
                        + applicationDirectory;
        if (reported == null) {
            return Optional.of("the launched JVM reported no PATH" + rule);
        }
        String wanted = applicationDirectory.toString().toLowerCase(Locale.ROOT);
        boolean holdsIt = false;
        for (String entry : given.split(";", -1)) {
            holdsIt |= entry.toLowerCase(Locale.ROOT).equals(wanted);
        }
        if (holdsIt) {
            return reported.equals(given)
                    ? Optional.empty()
                    : Optional.of(
                            "PATH="
                                    + reported
                                    + " is not the launcher's "
                                    + given
                                    + ", which already holds "
                                    + applicationDirectory
                                    + ", unchanged");
        }
        String prefix = given + ";";
        if (!reported.startsWith(prefix)) {
            return Optional.of(
                    "PATH=" + reported + " does not begin with the launcher's " + given + rule);
        }
        String added = reported.substring(prefix.length());
        if (added.contains(";") || !namesDirectory(applicationDirectory, added)) {
            return Optional.of(
                    "PATH="
                            + reported
                            + ": after the launcher's "
                            + given
                            + " comes "
                            + added
                            + ", not the application directory alone"
                            + rule);
        }
        return Optional.empty();
    }

    /** Whether one {@code PATH} entry names a directory, as Windows compares paths. */
    private static boolean namesDirectory(Path directory, String entry) {
        try {
            return WINDOWS.samePath(directory, entry);
        } catch (InvalidPathException notAPath) {
            return false;
        }
    }

    /**
     * Where a Tier B run's own temporary directory is made: on macOS the runner's {@code
     * RUNNER_TEMP} when it names a directory, as the macOS smoke test's work directory is ({@code
     * scripts/ci/release-smoke.sh}); elsewhere, and on macOS without it, the JVM's {@code
     * java.io.tmpdir}. macOS's own temporary directory ({@code /var/folders/...}) is reached
     * through the {@code /var -> /private/var} link, and {@link #workDirectory} refuses a work
     * directory reached through a link there.
     *
     * @param environment the environment to read {@code RUNNER_TEMP} from
     * @return the directory to make the temporary directory in, or empty for {@code java.io.tmpdir}
     */
    public Optional<Path> temporaryRoot(Map<String, String> environment) {
        if (this != MACOS) {
            return Optional.empty();
        }
        String runnerTemp = environment.get("RUNNER_TEMP");
        if (runnerTemp == null || runnerTemp.isEmpty() || !Files.isDirectory(Path.of(runnerTemp))) {
            return Optional.empty();
        }
        return Optional.of(Path.of(runnerTemp));
    }

    /**
     * The directory a Tier B run works in, from the test's own temporary directory: its real path,
     * which is what the launched JVM reports of every directory under it ({@code user.dir}, {@code
     * java.home}). On macOS the path must also BE its real path, reached through no link: the fresh
     * home is under it, and a home under a link can be named two ways there -- {@code user.home}
     * comes from {@code NSHomeDirectory()} (the JDK's {@code java_props_macosx.c}), and
     * Foundation's path standardizing drops an initial {@code /private}, so {@code
     * /private/var/folders/...} may be reported as {@code /var/folders/...}, while {@code getcwd}
     * and the JVM's own {@code java.home} give the real {@code /private/var/folders/...}. Every
     * path the application derives from its home (its data directory, the tools it installs, the
     * runs it writes) would then reach the scenario under the other name (release run 9,
     * 2026-12-03: the launch step red on macOS, the work under {@code /var/folders}). A user's own
     * home ({@code /Users/<name>}) has one name; so must the fresh home.
     *
     * @param parent the test's temporary directory
     * @return its real path
     * @throws IOException if it cannot be resolved
     * @throws AssertionError on macOS when the path is not its real path
     */
    public Path workDirectory(Path parent) throws IOException {
        Path work = parent.toRealPath();
        if (this == MACOS && !work.equals(parent.toAbsolutePath().normalize())) {
            throw new AssertionError(
                    "on macOS the Tier B work directory must be reached through no link, or the"
                            + " fresh home under it has two names (user.home from NSHomeDirectory"
                            + " drops an initial /private; the file system does not): "
                            + parent
                            + " is "
                            + work
                            + "; set RUNNER_TEMP to a directory that is its own real path");
        }
        return work;
    }
}
