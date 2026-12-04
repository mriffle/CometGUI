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
import java.nio.file.DirectoryStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.cometgui.app.testing.RealSearch;
import org.cometgui.domain.ports.ToolCommand;
import org.cometgui.tools.api.ToolRunOutcome;
import org.cometgui.tools.api.ToolRunner;
import org.cometgui.tools.process.ProcessService;

/**
 * The packaged artefact, installed the way a user installs it, outside the repository, and run
 * through the process service. On each platform ({@link TierBPlatform}, Phase 16 unit 10c):
 *
 * <ul>
 *   <li><strong>Linux</strong> (Phase 14 design decision P14-10): {@code
 *       scripts/package/install-archive.sh} checks the {@code .tar.gz} against its SHA-256 file,
 *       extracts it into a fresh directory and makes the tree read-only -- so anything that writes
 *       into its own install directory fails loudly;
 *   <li><strong>Windows</strong>: the {@code .msi}, installed per machine and silently by {@code
 *       msiexec /i ... /qn INSTALLDIR=<install>\CometGUI} and removed by {@code msiexec /x},
 *       exactly as {@code scripts/package/smoke-installed-windows.py} does (W0, W11). The runner
 *       runs elevated, so the per-machine ACLs that would keep a user out do not apply; the install
 *       tree's snapshot ({@code TierBApplication}) is what shows the application wrote nothing
 *       there;
 *   <li><strong>macOS</strong>: the {@code .dmg} attached read-only by {@code hdiutil}, its {@code
 *       CometGUI.app} copied out with {@code ditto} (as a user drags it to a folder of
 *       applications) and the image detached, exactly as {@code
 *       scripts/package/smoke-installed-macos.py} does (M0); removed by deleting the bundle, as a
 *       {@code .dmg} application has no uninstaller (M12).
 * </ul>
 */
public final class InstalledCometGui {

    /** Where {@code scripts/package/build-app-image.sh} writes the Linux archive, from the root. */
    static final String BUILT = "_build/package/linux";

    private static final String INSTALL_SCRIPT = "scripts/package/install-archive.sh";

    private static final Duration SCRIPT_BOUND = Duration.ofMinutes(5);

    /** {@code msiexec}, {@code hdiutil} and {@code ditto}: the smokes' own bound, 900 s. */
    private static final Duration INSTALLER_BOUND = Duration.ofMinutes(15);

    private final TierBPlatform platform;

    private final Path artefact;

    private final Path installDirectory;

    private InstalledCometGui(TierBPlatform platform, Path artefact, Path installDirectory) {
        this.platform = platform;
        this.artefact = artefact;
        this.installDirectory = installDirectory;
    }

    /**
     * The artefact {@code build-app-image.sh} (through {@code release-package.sh} off Linux) built
     * for this platform, which is the artefact Tier B tests.
     *
     * @return the one {@code CometGUI-*-linux-x86_64.tar.gz}, {@code CometGUI-*.msi} or {@code
     *     CometGUI-*.dmg} in its {@link TierBPlatform#builtDirectory()}
     * @throws IOException if the directory cannot be listed
     * @throws AssertionError if there is not exactly one, naming the command that builds it
     */
    public static Path builtArchive() throws IOException {
        TierBPlatform platform = TierBPlatform.current();
        Path built = RealSearch.repositoryRoot().resolve(platform.builtDirectory());
        List<Path> archives = new ArrayList<>();
        if (Files.isDirectory(built)) {
            try (DirectoryStream<Path> listed =
                    Files.newDirectoryStream(built, platform.artefactGlob())) {
                listed.forEach(archives::add);
            }
        }
        if (archives.size() != 1) {
            throw new AssertionError(
                    "Tier B tests the packaged "
                            + (platform == TierBPlatform.LINUX ? "archive" : "installer")
                            + ", and "
                            + built
                            + " holds "
                            + archives.size()
                            + " of them ("
                            + archives
                            + "). Build it with: bash "
                            + (platform == TierBPlatform.LINUX
                                    ? "scripts/package/build-app-image.sh"
                                    : "scripts/ci/release-package.sh"));
        }
        return archives.get(0);
    }

    /**
     * Installs an artefact on this platform.
     *
     * @param archive the {@code .tar.gz} with its {@code .sha256} beside it, the {@code .msi} or
     *     the {@code .dmg}
     * @param installDirectory where to install: must not exist, outside the repository, with no
     *     whitespace in its path on Windows (it is {@code msiexec}'s {@code INSTALLDIR})
     * @return the installation
     * @throws IOException if the installer cannot be started
     * @throws AssertionError if the install failed, with the installer's output
     */
    public static InstalledCometGui install(Path archive, Path installDirectory)
            throws IOException {
        TierBPlatform platform = TierBPlatform.current();
        return switch (platform) {
            case LINUX -> installArchive(archive, installDirectory);
            case WINDOWS -> installMsi(archive, installDirectory);
            case MACOS -> installDmg(archive, installDirectory);
        };
    }

    private static InstalledCometGui installArchive(Path archive, Path installDirectory)
            throws IOException {
        ToolRunOutcome outcome =
                script(
                        List.of(
                                "/bin/bash",
                                RealSearch.repositoryRoot().resolve(INSTALL_SCRIPT).toString(),
                                archive.toString(),
                                installDirectory.toString()));
        InstalledCometGui installed =
                new InstalledCometGui(TierBPlatform.LINUX, archive, installDirectory.toRealPath());
        if (!outcome.exitedZero() || !Files.isExecutable(installed.launcher())) {
            throw new AssertionError(
                    INSTALL_SCRIPT + " did not install " + archive + ": " + outcome.joinedOutput());
        }
        return installed;
    }

    private static InstalledCometGui installMsi(Path msi, Path installDirectory)
            throws IOException {
        if (Files.exists(installDirectory)) {
            throw new IllegalArgumentException(installDirectory + " exists; it must be new");
        }
        LaunchedCometGui.requireNoWhitespace(installDirectory, "the MSI's INSTALLDIR");
        Files.createDirectories(installDirectory);
        Path log = installDirectory.resolveSibling("msiexec-install.log");
        ToolRunOutcome outcome =
                installer(
                        List.of(
                                windowsTool("msiexec.exe"),
                                "/i",
                                msi.toString(),
                                "/qn",
                                "/norestart",
                                "INSTALLDIR=" + installDirectory.toRealPath().resolve("CometGUI"),
                                "/l*v",
                                log.toString()),
                        windowsEnvironment());
        InstalledCometGui installed =
                new InstalledCometGui(TierBPlatform.WINDOWS, msi, installDirectory.toRealPath());
        if (!outcome.exitedZero()
                || !Files.isRegularFile(installed.launcher())
                || !Files.isRegularFile(installed.runtimeJava())) {
            throw new AssertionError(
                    "msiexec /i did not install "
                            + msi
                            + " into "
                            + installed.applicationDirectory()
                            + " (exit "
                            + outcome.exitCode()
                            + "; its log is "
                            + log
                            + "): "
                            + outcome.joinedOutput());
        }
        return installed;
    }

    private static InstalledCometGui installDmg(Path dmg, Path installDirectory)
            throws IOException {
        if (Files.exists(installDirectory)) {
            throw new IllegalArgumentException(installDirectory + " exists; it must be new");
        }
        Files.createDirectories(installDirectory);
        Path mount = Files.createDirectories(installDirectory.resolveSibling("dmg-mount"));
        Map<String, String> environment = Map.of("PATH", "/usr/bin:/bin:/usr/sbin:/sbin");
        ToolRunOutcome attached =
                installer(
                        List.of(
                                "/usr/bin/hdiutil",
                                "attach",
                                "-readonly",
                                "-nobrowse",
                                "-noautoopen",
                                "-mountpoint",
                                mount.toString(),
                                dmg.toString()),
                        environment);
        if (!attached.exitedZero()) {
            throw new AssertionError(
                    "hdiutil attach " + dmg + " failed: " + attached.joinedOutput());
        }
        ToolRunOutcome copied;
        try {
            copied =
                    installer(
                            List.of(
                                    "/usr/bin/ditto",
                                    mount.resolve("CometGUI.app").toString(),
                                    installDirectory.resolve("CometGUI.app").toString()),
                            environment);
        } finally {
            ToolRunOutcome detached =
                    installer(List.of("/usr/bin/hdiutil", "detach", mount.toString()), environment);
            if (!detached.exitedZero()) {
                throw new AssertionError(
                        "hdiutil detach " + mount + " failed: " + detached.joinedOutput());
            }
        }
        InstalledCometGui installed =
                new InstalledCometGui(TierBPlatform.MACOS, dmg, installDirectory.toRealPath());
        if (!copied.exitedZero() || !Files.isExecutable(installed.launcher())) {
            throw new AssertionError(
                    "ditto did not copy CometGUI.app out of "
                            + dmg
                            + " into "
                            + installDirectory
                            + ": "
                            + copied.joinedOutput());
        }
        return installed;
    }

    /**
     * The directory the artefact was installed into.
     *
     * @return the install directory
     */
    public Path installDirectory() {
        return installDirectory;
    }

    /**
     * The installed application image.
     *
     * @return {@code <install>/CometGUI} on Linux and Windows, {@code <install>/CometGUI.app} on
     *     macOS
     */
    public Path applicationDirectory() {
        return installDirectory.resolve(
                platform == TierBPlatform.MACOS ? "CometGUI.app" : "CometGUI");
    }

    /**
     * The installed launcher a user runs: on Linux, {@code packaging/linux/CometGUI.sh}, which
     * starts the JVM in a UTF-8 locale when the user's is not one and execs {@link
     * #nativeLauncher()} (Phase 16 unit 8); on Windows and macOS jpackage's own launcher, which is
     * also {@link #nativeLauncher()}.
     *
     * @return {@code bin/CometGUI}, {@code CometGUI.exe} or {@code Contents/MacOS/CometGUI}
     */
    public Path launcher() {
        return switch (platform) {
            case LINUX -> applicationDirectory().resolve("bin").resolve("CometGUI");
            case WINDOWS, MACOS -> nativeLauncher();
        };
    }

    /**
     * jpackage's native launcher: the executable the launched JVM runs in (on Windows, the one it
     * restarts itself as), and the path it reports as {@code jpackage.app-path}. On Linux, {@link
     * #launcher()} execs it in the same process; started directly it starts the JVM in whatever
     * locale it is given -- the launcher as it was before Phase 16 unit 8, which the locale control
     * uses.
     *
     * @return {@code lib/CometGUI}, {@code CometGUI.exe} or {@code Contents/MacOS/CometGUI}
     */
    public Path nativeLauncher() {
        Path image = applicationDirectory();
        return switch (platform) {
            case LINUX -> image.resolve("lib").resolve("CometGUI");
            case WINDOWS -> image.resolve("CometGUI.exe");
            case MACOS -> image.resolve("Contents").resolve("MacOS").resolve("CometGUI");
        };
    }

    /**
     * The installed bundled runtime, the launched JVM's {@code java.home}.
     *
     * @return {@code lib/runtime}, {@code runtime} or {@code Contents/runtime/Contents/Home}
     */
    public Path runtime() {
        Path image = applicationDirectory();
        return switch (platform) {
            case LINUX -> image.resolve("lib").resolve("runtime");
            case WINDOWS -> image.resolve("runtime");
            case MACOS ->
                    image.resolve("Contents")
                            .resolve("runtime")
                            .resolve("Contents")
                            .resolve("Home");
        };
    }

    /**
     * The directory the launched JVM's class path starts in.
     *
     * @return {@code lib/app}, {@code app} or {@code Contents/app}
     */
    public Path classPathDirectory() {
        Path image = applicationDirectory();
        return switch (platform) {
            case LINUX -> image.resolve("lib").resolve("app");
            case WINDOWS -> image.resolve("app");
            case MACOS -> image.resolve("Contents").resolve("app");
        };
    }

    /**
     * The installed runtime's {@code java}, from which the product starts the converter and PDV.
     *
     * @return {@code <runtime>/bin/java}, {@code java.exe} on Windows
     */
    public Path runtimeJava() {
        return runtime()
                .resolve("bin")
                .resolve(platform == TierBPlatform.WINDOWS ? "java.exe" : "java");
    }

    /**
     * Removes the installation: on Linux restoring write permission first, on Windows by {@code
     * msiexec /x} and then the empty directory it leaves, on macOS by deleting the bundle.
     *
     * @throws IOException if the uninstaller cannot be started or a file cannot be deleted
     * @throws AssertionError if it did not remove the tree
     */
    public void uninstall() throws IOException {
        switch (platform) {
            case LINUX -> uninstallArchive();
            case WINDOWS -> {
                Path log = installDirectory.resolveSibling("msiexec-uninstall.log");
                ToolRunOutcome outcome =
                        installer(
                                List.of(
                                        windowsTool("msiexec.exe"),
                                        "/x",
                                        artefact.toString(),
                                        "/qn",
                                        "/norestart",
                                        "/l*v",
                                        log.toString()),
                                windowsEnvironment());
                if (!outcome.exitedZero() || Files.exists(launcher())) {
                    throw new AssertionError(
                            "msiexec /x did not remove "
                                    + applicationDirectory()
                                    + " (exit "
                                    + outcome.exitCode()
                                    + "; its log is "
                                    + log
                                    + "): "
                                    + outcome.joinedOutput());
                }
                deleteTree(installDirectory);
            }
            case MACOS -> deleteTree(installDirectory);
        }
        if (Files.exists(installDirectory)) {
            throw new AssertionError(installDirectory + " is still there after the uninstall");
        }
    }

    private void uninstallArchive() throws IOException {
        ToolRunOutcome outcome =
                script(
                        List.of(
                                "/bin/bash",
                                RealSearch.repositoryRoot().resolve(INSTALL_SCRIPT).toString(),
                                "--uninstall",
                                installDirectory.toString()));
        if (!outcome.exitedZero() || Files.exists(installDirectory)) {
            throw new AssertionError(
                    INSTALL_SCRIPT
                            + " --uninstall did not remove "
                            + installDirectory
                            + ": "
                            + outcome.joinedOutput());
        }
    }

    private static void deleteTree(Path root) throws IOException {
        if (!Files.exists(root)) {
            return;
        }
        Files.walkFileTree(
                root,
                new SimpleFileVisitor<>() {
                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attributes)
                            throws IOException {
                        Files.delete(file);
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult postVisitDirectory(Path directory, IOException failed)
                            throws IOException {
                        if (failed != null) {
                            throw failed;
                        }
                        Files.delete(directory);
                        return FileVisitResult.CONTINUE;
                    }
                });
    }

    /** A program in Windows' own {@code System32}, by {@code SystemRoot}. */
    static String windowsTool(String name) {
        return Path.of(systemRoot(), "System32", name).toString();
    }

    private static String systemRoot() {
        String root = System.getenv("SystemRoot");
        return root == null || root.isBlank() ? "C:\\Windows" : root;
    }

    /**
     * What Windows' own programs ({@code msiexec}, {@code powershell}) need from this runner's
     * environment: the process service passes nothing it is not given ({@code R-PROC-04}).
     *
     * @return the variables, from this JVM's environment where it has them
     */
    static Map<String, String> windowsEnvironment() {
        Map<String, String> environment = new LinkedHashMap<>();
        String root = systemRoot();
        environment.put("SystemRoot", root);
        environment.put("WINDIR", root);
        environment.put(
                "PATH",
                Path.of(root, "System32")
                        + ";"
                        + root
                        + ";"
                        + Path.of(root, "System32", "WindowsPowerShell", "v1.0"));
        for (String variable :
                List.of(
                        "SystemDrive",
                        "TEMP",
                        "TMP",
                        "USERNAME",
                        "USERPROFILE",
                        "APPDATA",
                        "LOCALAPPDATA",
                        "ProgramData",
                        "ProgramFiles",
                        "COMPUTERNAME",
                        "NUMBER_OF_PROCESSORS",
                        "PROCESSOR_ARCHITECTURE",
                        "PSModulePath")) {
            String value = System.getenv(variable);
            if (value != null) {
                environment.put(variable, value);
            }
        }
        return environment;
    }

    private static ToolRunOutcome installer(List<String> argv, Map<String, String> environment)
            throws IOException {
        return new ToolRunner(new ProcessService(Clock.systemUTC()), INSTALLER_BOUND)
                .run(new ToolCommand(argv, RealSearch.repositoryRoot(), environment));
    }

    private static ToolRunOutcome script(List<String> argv) throws IOException {
        Objects.requireNonNull(argv, "argv");
        return new ToolRunner(new ProcessService(Clock.systemUTC()), SCRIPT_BOUND)
                .run(
                        new ToolCommand(
                                argv,
                                RealSearch.repositoryRoot(),
                                Map.of("PATH", "/usr/bin:/bin", "LC_ALL", "C.UTF-8")));
    }

    @Override
    public String toString() {
        return "CometGUI installed at " + installDirectory;
    }
}
