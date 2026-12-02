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

package org.cometgui.tools.process;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.UnsupportedCharsetException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.cometgui.domain.ports.ToolCommand;

/**
 * On Windows, refuses to start a tool whose command line would reach it damaged.
 *
 * <h2>Why</h2>
 *
 * <p>Java hands Windows the command line in UTF-16, but a program that reads it through the C
 * runtime's {@code main(int, char**)} -- Comet and Percolator do -- receives it converted to the
 * system's ANSI code page, and so does the JDK's own {@code java.exe}: its launcher takes {@code
 * GetCommandLineW()} and converts it with {@code WideCharToMultiByte(CP_ACP, ...)} before parsing
 * it (OpenJDK {@code src/java.base/share/native/launcher/main.c}), so the converter and PDV, which
 * the product starts with the bundled runtime's {@code java.exe}, are no different. A character the
 * code page cannot hold does not survive. Release run 2 (2026-12-01) measured it on the Windows
 * runner ({@code scripts/ci/release-platform-checks.sh}, check 4): code page 1252, and the argument
 * {@code łódź} read back through {@code GetCommandLineA()} as {@code lódz} -- {@code ł} and {@code
 * ź} replaced by their "best fit" {@code l} and {@code z}, while {@code protéomique} survived. The
 * JDK launcher's conversion puts {@code ?} instead. Either way the tool is given a different name,
 * which may be another existing folder: it can open a different file or write where nobody looks.
 * So before the start, every argument -- the program's own path included, which the tool also
 * receives narrowed -- must be one the code page can encode; otherwise the start fails with an
 * {@link IOException} naming the argument, the characters, the code page and what the user can do,
 * which every caller already records as a tool that could not be started. Never a silent start on a
 * damaged name.
 *
 * <h2>Which programs</h2>
 *
 * <p>Every program the product starts on Windows except those in {@link
 * #WIDE_COMMAND_LINE_PROGRAMS}: {@code explorer.exe}, which the product starts to show a file in
 * its folder and which reads its command line as UTF-16. An unknown program is treated as narrow,
 * so the cost of a wrong guess is a refusal that says why, never a damaged name.
 *
 * <h2>The code page</h2>
 *
 * <p>Read at run time from the JVM's {@code sun.jnu.encoding}, which the JDK derives on Windows
 * from {@code GetACP()} -- the code page the conversions above use -- and which release run 2
 * reported as {@code Cp1252} beside a measured {@code GetACP()} of 1252. Never assumed. A system
 * set to UTF-8 (code page 65001) reports {@code UTF-8}, which encodes everything, and nothing is
 * refused. A code page this runtime cannot name is treated as holding ASCII only.
 *
 * <p>On Linux and macOS nothing is checked: their programs receive the bytes the JVM wrote.
 *
 * <p>Only the command line is checked. A path Comet reads from {@code comet.params} (written as
 * UTF-8, read by Comet in the code page; release run 7 measured {@code database_name} in a folder
 * named with "é" or "ł" failing) is guarded before the run, not here: the workflow's pre-run check
 * refuses, on Windows, any character outside ASCII in {@code database_name} and every other {@code
 * path} parameter ({@code org.cometgui.params.comet.validation.CometParamsPathGuard}). A path a
 * tool reads from an environment variable is not checked.
 */
final class NarrowCommandLineGuard {

    /** The JVM property holding the ANSI code page on Windows. */
    static final String CODE_PAGE_PROPERTY = "sun.jnu.encoding";

    /** The programs, by file name in lower case, known to read their command line as UTF-16. */
    static final Set<String> WIDE_COMMAND_LINE_PROGRAMS = Set.of("explorer.exe");

    private final boolean windows;
    private final String codePage;

    /**
     * A guard for the host the JVM reports.
     *
     * @param osName the {@code os.name} property, or {@code null} if unset
     * @param codePage the {@code sun.jnu.encoding} property, or {@code null} if unset
     */
    NarrowCommandLineGuard(String osName, String codePage) {
        this.windows =
                osName != null && osName.strip().toLowerCase(Locale.ROOT).startsWith("windows");
        this.codePage = codePage;
    }

    /**
     * The guard for this JVM: its own {@code os.name} and {@code sun.jnu.encoding}, which are facts
     * about the process this guard runs in rather than a choice anyone makes.
     *
     * @return the guard
     */
    static NarrowCommandLineGuard ofThisJvm() {
        return new NarrowCommandLineGuard(
                System.getProperty("os.name"), System.getProperty(CODE_PAGE_PROPERTY));
    }

    /**
     * Whether this guard checks anything: on Windows only.
     *
     * @return {@code true} on Windows
     */
    boolean active() {
        return windows;
    }

    /**
     * Refuses a command a narrow command line would damage.
     *
     * @param command the command about to be started
     * @throws IOException naming the first argument that does not survive, its characters, the code
     *     page and what the user can do
     */
    void check(ToolCommand command) throws IOException {
        if (!windows) {
            return;
        }
        List<String> argv = command.argv();
        String program = fileName(argv.get(0));
        if (WIDE_COMMAND_LINE_PROGRAMS.contains(program.toLowerCase(Locale.ROOT))) {
            return;
        }
        CharsetEncoder encoder = encoder(codePage);
        for (int index = 0; index < argv.size(); index++) {
            String argument = argv.get(index);
            Set<String> lost = unencodable(argument, encoder);
            if (!lost.isEmpty()) {
                throw new IOException(refusal(program, index, argument, lost, encoder != null));
            }
        }
    }

    /**
     * The last element of a Windows or POSIX path: the program's file name.
     *
     * @param path the program as the command names it
     * @return its file name
     */
    static String fileName(String path) {
        int separator = Math.max(path.lastIndexOf('\\'), path.lastIndexOf('/'));
        return path.substring(separator + 1);
    }

    /**
     * An encoder for the code page, or {@code null} when this runtime cannot name it.
     *
     * @param name the charset name, possibly {@code null}
     * @return the encoder, or {@code null}
     */
    static CharsetEncoder encoder(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        try {
            return Charset.forName(name.strip()).newEncoder();
        } catch (IllegalCharsetNameException | UnsupportedCharsetException unknown) {
            return null;
        }
    }

    /**
     * The characters of an argument the code page cannot hold, each once, in order.
     *
     * @param argument the argument
     * @param encoder the code page's encoder, or {@code null} for ASCII only
     * @return the characters, empty when the argument survives
     */
    static Set<String> unencodable(String argument, CharsetEncoder encoder) {
        Set<String> lost = new LinkedHashSet<>();
        argument.codePoints()
                .forEach(
                        codePoint -> {
                            String character = new String(Character.toChars(codePoint));
                            boolean survives =
                                    encoder == null
                                            ? codePoint < 0x80
                                            : encoder.canEncode(character);
                            if (!survives) {
                                lost.add(character);
                            }
                        });
        return lost;
    }

    private String refusal(
            String program, int index, String argument, Set<String> lost, boolean known) {
        StringBuilder characters = new StringBuilder();
        for (String character : lost) {
            if (characters.length() > 0) {
                characters.append(", ");
            }
            characters
                    .append('\'')
                    .append(character)
                    .append("' (U+")
                    .append(String.format(Locale.ROOT, "%04X", character.codePointAt(0)))
                    .append(')');
        }
        String page =
                known
                        ? "this Windows system's code page (" + codePage.strip() + ")"
                        : "this Windows system's code page, which could not be determined ("
                                + CODE_PAGE_PROPERTY
                                + " is "
                                + (codePage == null ? "unset" : "\"" + codePage + "\"")
                                + "), so only ASCII is known to survive,";
        return "CometGUI did not start "
                + program
                + ": argument "
                + index
                + " of its command line, \""
                + argument
                + "\", holds "
                + characters
                + ", which "
                + page
                + " cannot represent. Windows would give "
                + program
                + " a different name in its place, so it could fail to find the file or use the"
                + " wrong one. Use folders and file names whose characters this system's code"
                + " page can hold -- for example, move the files to a folder whose name has none"
                + " of the characters above -- and start it again.";
    }
}
