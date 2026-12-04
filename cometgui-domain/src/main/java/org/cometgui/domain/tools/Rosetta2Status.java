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

package org.cometgui.domain.tools;

import java.util.List;
import java.util.Objects;

/**
 * Whether Rosetta 2 is installed on this Mac, as the documented check answered it ({@code D-004}).
 *
 * <h2>Three answers, not two</h2>
 *
 * <p>{@code D-004} says the application shall "verify Rosetta 2 is present before the stage runs".
 * A check that could not be made has verified nothing, so it is neither of the two answers a check
 * that ran can give: {@link #UNDETERMINED} is its own value, and nothing in the product treats it
 * as {@link #PRESENT} (Phase 16 design decision P16-33). Its words say what could not be checked
 * and still say how to install Rosetta 2 ({@link Rosetta2Requirement}).
 *
 * <h2>The check, and where it is documented</h2>
 *
 * <p>The product runs {@link #CHECK_COMMAND}: Apple's {@code arch} running the {@code x86_64}
 * architecture of Apple's own universal {@code /usr/bin/true}. {@code arch(1)} documents running "a
 * selected architecture of a universal binary", selected by "prefix[ing] the architecture with a
 * hyphen", and that when it cannot be run "no architecture is run, and an error results". On Apple
 * silicon the {@code x86_64} slice runs only through Rosetta 2, so:
 *
 * <ul>
 *   <li><strong>exit 0</strong> -- {@code true} ran as x86-64 code: Rosetta 2 is {@link #PRESENT}.
 *       Seen on the hosted macOS arm64 release runner, which has Rosetta 2.
 *   <li><strong>a non-zero exit naming {@value #BAD_CPU_TYPE}</strong> -- the kernel refused the
 *       x86-64 code: Rosetta 2 is {@link #ABSENT}. The words are {@code strerror(EBADARCH)}, error
 *       86 in {@code intro(2)}: "Bad CPU type in executable. The executable in question does not
 *       support the current CPU." <strong>Never seen by this project</strong>: no Mac without
 *       Rosetta 2 has run it (a hosted runner cannot remove Rosetta 2), so this answer is taken
 *       from Apple's documentation, not from an observation.
 *   <li><strong>anything else</strong> -- another non-zero exit, other words, a command that would
 *       not start or did not finish: {@link #UNDETERMINED}. The last two are decided by the adapter
 *       that runs the command, which never reaches {@link #fromCheck}.
 * </ul>
 */
public enum Rosetta2Status {

    /** The check ran x86-64 code: Rosetta 2 is installed. */
    PRESENT,

    /** The check was refused as a bad CPU type: Rosetta 2 is not installed. */
    ABSENT,

    /**
     * The check gave no answer this product recognises, could not be started, or did not finish:
     * COULD NOT TELL. Never treated as {@link #PRESENT}.
     */
    UNDETERMINED;

    /**
     * The command the check runs, {@code argv} whole: Apple's {@code arch} and Apple's {@code
     * true}, both by absolute path, so nothing on the user's {@code PATH} is consulted.
     */
    public static final List<String> CHECK_COMMAND =
            List.of("/usr/bin/arch", "-x86_64", "/usr/bin/true");

    /** {@code strerror(EBADARCH)}: what the system says when Rosetta 2 is not there to run it. */
    public static final String BAD_CPU_TYPE = "Bad CPU type in executable";

    /**
     * Reads the answer of a check that ran to completion.
     *
     * @param exitCode what {@link #CHECK_COMMAND} exited with
     * @param output everything it printed, both streams, in any order
     * @return {@link #PRESENT} for exit 0; {@link #ABSENT} for a non-zero exit with a line naming
     *     {@value #BAD_CPU_TYPE}; {@link #UNDETERMINED} otherwise
     * @throws NullPointerException if {@code output} or a line of it is {@code null}
     */
    public static Rosetta2Status fromCheck(int exitCode, List<String> output) {
        Objects.requireNonNull(output, "output");
        if (exitCode == 0) {
            return PRESENT;
        }
        for (String line : output) {
            if (line.contains(BAD_CPU_TYPE)) {
                return ABSENT;
            }
        }
        return UNDETERMINED;
    }
}
