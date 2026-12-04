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

import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.UnsupportedCharsetException;
import java.util.Optional;

/**
 * The one place the product reads the Windows code page a narrow command line is converted to.
 *
 * <p>On Windows a program that reads its command line through the C runtime's {@code main(int,
 * char**)} receives it converted to the system's ANSI code page ({@link NarrowCommandLineGuard}
 * says how, and what release run 2 measured). Two rules depend on which code page that is, and they
 * must never disagree about it: {@link NarrowCommandLineGuard}, which refuses to start a tool whose
 * command line the code page cannot hold, and {@code
 * org.cometgui.tools.percolator.PoutCommandLineRepair}, which decodes the bytes Percolator 3.07.1
 * copied from that same command line into its XML document (release run 13). Both read it here.
 *
 * <p>The value is the JVM's {@code sun.jnu.encoding}, which the JDK derives on Windows from {@code
 * GetACP()} -- release run 2 reported {@code Cp1252} beside a measured {@code GetACP()} of 1252,
 * and release run 13 {@code Cp1252} again. It is read at run time, never assumed. A system set to
 * UTF-8 (code page 65001) reports {@code UTF-8}.
 */
public final class WindowsCodePage {

    /** The JVM property holding the ANSI code page on Windows. */
    public static final String PROPERTY = "sun.jnu.encoding";

    private WindowsCodePage() {}

    /**
     * This JVM's ANSI code page, as the JVM names it.
     *
     * @return the value of {@value #PROPERTY}, or {@code null} if it is unset
     */
    public static String ofThisJvm() {
        return System.getProperty(PROPERTY);
    }

    /**
     * The charset a code page's name stands for, if this runtime has one by that name.
     *
     * @param name the code page's name, as {@link #ofThisJvm} gives it; possibly {@code null}
     * @return the charset, or empty when the name is {@code null}, blank or unknown to this runtime
     */
    public static Optional<Charset> charset(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Charset.forName(name.strip()));
        } catch (IllegalCharsetNameException | UnsupportedCharsetException unknown) {
            return Optional.empty();
        }
    }
}
