/*
 * CometGUI -- Comet to Percolator proteomics search workflow with provenance.
 * Copyright (C) 2026 The CometGUI authors.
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

import java.nio.file.Path;
import java.util.Locale;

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
}
