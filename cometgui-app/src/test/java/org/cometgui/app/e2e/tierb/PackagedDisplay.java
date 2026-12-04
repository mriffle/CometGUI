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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.cometgui.app.testing.ProjectXvfb;
import org.cometgui.app.testing.RealSearch;

/**
 * The display a packaged CometGUI is shown on, and the environment its installed launcher needs on
 * this host.
 *
 * <p><strong>Linux</strong> -- exactly what {@code scripts/package/smoke-installed.sh} documents
 * and passes:
 *
 * <pre>
 *   PATH=/usr/bin:/bin        LC_ALL=C.UTF-8        no JAVA_HOME
 *   HOME=&lt;fresh home&gt;      XDG_DATA_HOME=$HOME/.local/share
 *   DISPLAY                   the project Xvfb ({@link ProjectXvfb}, through the process service)
 *   LD_LIBRARY_PATH           the project X11 closure and the font stack's libraries
 *   FONTCONFIG_PATH           the font stack's etc/fonts
 *   FONTCONFIG_FILE           a fonts.conf written here: the stack's own plus an explicit
 *                             &lt;dir&gt; for its fonts, which that file otherwise finds
 *                             through XDG_DATA_HOME -- the fresh home now; without it JavaFX
 *                             finds no fonts and the application's start fails (unit 5)
 * </pre>
 *
 * <p>The library and font variables stand in for a desktop's system libraries, which this host does
 * not have; a user's machine needs none of them.
 *
 * <p><strong>Windows and macOS</strong> (Phase 16 unit 10c): the hosted runner's own desktop -- its
 * interactive session on Windows, its window server on macOS, on which the release smokes saw the
 * installed application's window and closed it (W5, W7; M5, M8). Nothing is started. The
 * environment is the smokes' own (W1, M1), with the fresh home in the variables each platform's JDK
 * and the product read for it:
 *
 * <pre>
 *   Windows  SystemRoot, SystemDrive, WINDIR, TEMP, TMP, USERNAME, COMPUTERNAME,
 *            NUMBER_OF_PROCESSORS, PROCESSOR_ARCHITECTURE from the runner;
 *            PATH=%SystemRoot%\System32;%SystemRoot% (no java), no JAVA_HOME;
 *            APPDATA=&lt;home&gt;\AppData\Roaming (the product's data directory's parent),
 *            LOCALAPPDATA=&lt;home&gt;\AppData\Local, USERPROFILE=&lt;home&gt;
 *   macOS    PATH=/usr/bin:/bin:/usr/sbin:/sbin, no JAVA_HOME, no locale variable;
 *            HOME and CFFIXED_USER_HOME=&lt;home&gt; (macOS's JDK takes user.home from
 *            CFFIXED_USER_HOME, not HOME -- smoke-installed-macos.py, release run 2)
 * </pre>
 */
public final class PackagedDisplay implements AutoCloseable {

    /** The macOS launcher's PATH. */
    static final List<String> MACOS_PATH = List.of("/usr/bin", "/bin", "/usr/sbin", "/sbin");

    private final TierBPlatform platform;

    private final ProjectXvfb xvfb;

    private final Path fontsConf;

    private PackagedDisplay(TierBPlatform platform, ProjectXvfb xvfb, Path fontsConf) {
        this.platform = platform;
        this.xvfb = xvfb;
        this.fontsConf = fontsConf;
    }

    /**
     * On Linux, starts the project Xvfb and writes the fonts configuration; on Windows and macOS,
     * the runner's own desktop, which needs nothing started.
     *
     * @param work a directory for the display's files
     * @return the display
     * @throws IOException if a file cannot be written or Xvfb cannot be started
     */
    public static PackagedDisplay start(Path work) throws IOException {
        TierBPlatform platform = TierBPlatform.current();
        if (platform != TierBPlatform.LINUX) {
            return new PackagedDisplay(platform, null, null);
        }
        Path directory = Files.createDirectories(work);
        Path fonts = RealSearch.repositoryRoot().resolve(ProjectXvfb.FONT_ROOT);
        Path conf = directory.resolve("fonts.conf");
        Files.writeString(
                conf,
                "<?xml version=\"1.0\"?>\n"
                        + "<!DOCTYPE fontconfig SYSTEM \"urn:fontconfig:fonts.dtd\">\n"
                        + "<fontconfig>\n"
                        + "  <include>"
                        + fonts.resolve("etc/fonts/fonts.conf")
                        + "</include>\n"
                        + "  <dir>"
                        + fonts.resolve("usr/share/fonts")
                        + "</dir>\n"
                        + "</fontconfig>\n",
                StandardCharsets.UTF_8);
        return new PackagedDisplay(platform, ProjectXvfb.start(directory.resolve("xvfb")), conf);
    }

    /**
     * The display name, such as {@code :3}.
     *
     * @return the display
     * @throws IllegalStateException off Linux, where there is no X display
     */
    public String display() {
        return linuxXvfb().display();
    }

    /**
     * The directories of the launcher's {@code PATH}, in order.
     *
     * @return {@code /usr/bin}, {@code /bin} on Linux; {@code System32} and {@code SystemRoot} on
     *     Windows; {@link #MACOS_PATH} on macOS
     */
    public List<String> launchPath() {
        return switch (platform) {
            case LINUX -> List.of("/usr/bin", "/bin");
            case WINDOWS -> {
                String root = InstalledCometGui.windowsEnvironment().get("SystemRoot");
                yield List.of(Path.of(root, "System32").toString(), root);
            }
            case MACOS -> MACOS_PATH;
        };
    }

    /**
     * The installed launcher's environment, for a fresh home.
     *
     * @param home the user's home: {@code HOME} on Linux, with {@code XDG_DATA_HOME} inside it;
     *     {@code USERPROFILE} on Windows, with {@code APPDATA} inside it; {@code HOME} and {@code
     *     CFFIXED_USER_HOME} on macOS
     * @return the variables, in the order above
     */
    public Map<String, String> launchEnvironment(Path home) {
        Objects.requireNonNull(home, "home");
        Map<String, String> environment = new LinkedHashMap<>();
        String path = String.join(platform.pathSeparator(), launchPath());
        switch (platform) {
            case LINUX -> {
                Map<String, String> client = linuxXvfb().clientEnvironment();
                environment.put("PATH", path);
                environment.put("LC_ALL", "C.UTF-8");
                environment.put("HOME", home.toString());
                environment.put(
                        "XDG_DATA_HOME", home.resolve(".local").resolve("share").toString());
                environment.put("DISPLAY", xvfb.display());
                environment.put("LD_LIBRARY_PATH", client.get("LD_LIBRARY_PATH"));
                environment.put("FONTCONFIG_PATH", client.get("FONTCONFIG_PATH"));
                environment.put("FONTCONFIG_FILE", fontsConf.toString());
            }
            case WINDOWS -> {
                Map<String, String> runner = InstalledCometGui.windowsEnvironment();
                for (String variable :
                        List.of(
                                "SystemRoot",
                                "SystemDrive",
                                "WINDIR",
                                "TEMP",
                                "TMP",
                                "USERNAME",
                                "COMPUTERNAME",
                                "NUMBER_OF_PROCESSORS",
                                "PROCESSOR_ARCHITECTURE")) {
                    String value = runner.get(variable);
                    if (value != null) {
                        environment.put(variable, value);
                    }
                }
                environment.put("PATH", path);
                environment.put("APPDATA", home.resolve("AppData").resolve("Roaming").toString());
                environment.put(
                        "LOCALAPPDATA", home.resolve("AppData").resolve("Local").toString());
                environment.put("USERPROFILE", home.toString());
            }
            case MACOS -> {
                environment.put("PATH", path);
                environment.put("HOME", home.toString());
                environment.put("CFFIXED_USER_HOME", home.toString());
            }
        }
        return environment;
    }

    /**
     * What {@code scripts/package/x11_windows.py} needs to talk to this display: {@code DISPLAY}
     * and the X11 closure's libraries (Linux only).
     *
     * @return the variables
     * @throws IllegalStateException off Linux
     */
    public Map<String, String> helperEnvironment() {
        ProjectXvfb x = linuxXvfb();
        Map<String, String> environment = new LinkedHashMap<>();
        environment.put("PATH", "/usr/bin:/bin");
        environment.put("DISPLAY", x.display());
        environment.put("LD_LIBRARY_PATH", x.clientEnvironment().get("LD_LIBRARY_PATH"));
        return environment;
    }

    private ProjectXvfb linuxXvfb() {
        if (xvfb == null) {
            throw new IllegalStateException(
                    "there is no X display on " + platform + "; the runner's desktop is used");
        }
        return xvfb;
    }

    /** Stops the Xvfb, where there is one. */
    @Override
    public void close() {
        if (xvfb != null) {
            xvfb.close();
        }
    }
}
