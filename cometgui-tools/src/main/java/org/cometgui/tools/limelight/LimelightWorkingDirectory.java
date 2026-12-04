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

package org.cometgui.tools.limelight;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * The directory the Limelight converter runs in, and how each file it is given is named from there.
 *
 * <p><strong>Why it matters.</strong> The pinned converter v2.8.1 writes its own argument array,
 * verbatim and joined by single spaces, into the Limelight XML's {@code <conversion_program
 * arguments="...">}. That file is what a scientist uploads, and a Limelight server keeps the
 * attribute and shows it with the search's details. Given absolute paths, it carries the
 * scientist's own directory names -- often their account name -- to the server, as the PSM
 * identifiers did until Phase 16 unit 3b. Measured in Phase 16 unit 4e: the converter resolves a
 * relative {@code -c}, {@code -p}, {@code -d}, {@code -f} and {@code -o} against its working
 * directory (each, given relative from the run's directory, converts; from the JAR's directory each
 * fails naming the path it looked for), and the file it writes so differs from the one written with
 * absolute paths in that attribute and the conversion date alone.
 *
 * <p><strong>The rule.</strong> A run's conversion runs in the run's directory and names every file
 * under it relative to there: {@code parameters/comet.params}, {@code outputs/percolator/pout.xml},
 * {@code outputs/comet}. A Percolator rerun's conversion reads the pepXML of the run it was derived
 * from, beside it in the project, and names that run's files {@code ../<that run>/...} -- but only
 * once that name has been shown to reach the same directory: the operating system resolves {@code
 * ..} from where the process really is, so through a run directory that is a symbolic link it would
 * lead elsewhere (measured: a relative path that is right on paper and wrong on disk is refused by
 * the converter as missing). Everything else -- the FASTA, the scientist's own file wherever they
 * keep it, or an output they named outside the run -- is given as its absolute path, as before, and
 * so is any path that holds {@code .} or {@code ..} itself, whose meaning on paper and on disk
 * could differ.
 *
 * <p>A relative name that would begin with {@code -} is given as {@code ./<name>}, so the converter
 * cannot take it for an option. The conversion's record keeps the argument array exactly as the
 * converter was given it, its working directory, and every input's absolute path ({@code R-PROV},
 * <em>Tool provenance</em>).
 */
public final class LimelightWorkingDirectory {

    private final Path directory;
    private final List<Path> within;

    private LimelightWorkingDirectory(Path directory, List<Path> within) {
        this.directory = directory;
        this.within = List.copyOf(within);
    }

    /**
     * A run's directory: the files under it, and under each directory beside it that is reached
     * from it as written, are named relative to it.
     *
     * @param run the run's directory, absolute, where the converter runs
     * @param beside the directories of other runs whose files the conversion reads (a rerun's
     *     source run), each absolute
     * @return the working directory
     * @throws IOException if {@code run} is not a directory
     * @throws NullPointerException if an argument or an element is {@code null}
     * @throws IllegalArgumentException if a path is relative
     */
    public static LimelightWorkingDirectory ofRun(Path run, Collection<Path> beside)
            throws IOException {
        absolute(run, "run");
        Objects.requireNonNull(beside, "beside");
        if (!Files.isDirectory(run)) {
            throw new IOException(
                    "the Limelight converter cannot run in " + run + ", which is not a directory");
        }
        List<Path> within = new ArrayList<>();
        if (plain(run)) {
            within.add(run);
            for (Path other : beside) {
                absolute(other, "beside");
                if (plain(other) && !other.startsWith(run) && reaches(run, other)) {
                    within.add(other);
                }
            }
        }
        return new LimelightWorkingDirectory(run, within);
    }

    /**
     * Where the converter runs.
     *
     * @return the directory, absolute
     */
    public Path directory() {
        return directory;
    }

    /**
     * How one file is named on the converter's command line.
     *
     * @param file the file, absolute
     * @return its name relative to {@link #directory()} when it is under the run (or a run beside
     *     it that is reached as written), otherwise its absolute path
     * @throws NullPointerException if {@code file} is {@code null}
     * @throws IllegalArgumentException if {@code file} is relative
     */
    public String argument(Path file) {
        absolute(file, "file");
        if (plain(file)) {
            for (Path root : within) {
                if (file.startsWith(root)) {
                    return relative(directory.relativize(file));
                }
            }
        }
        return file.toString();
    }

    private String relative(Path name) {
        String text = name.toString();
        if (text.isEmpty()) {
            return ".";
        }
        if (text.startsWith("-")) {
            return "." + directory.getFileSystem().getSeparator() + text;
        }
        return text;
    }

    /** Whether the directory beside the run is the one its relative name reaches from the run. */
    private static boolean reaches(Path run, Path other) {
        try {
            return Files.isSameFile(run.resolve(run.relativize(other)), other);
        } catch (IOException | IllegalArgumentException unreachable) {
            return false;
        }
    }

    /**
     * A path with no {@code .} or {@code ..} in it, whose meaning is the same on paper and disk.
     */
    private static boolean plain(Path path) {
        return path.normalize().equals(path);
    }

    private static void absolute(Path path, String what) {
        Objects.requireNonNull(path, what);
        if (!path.isAbsolute()) {
            throw new IllegalArgumentException(
                    what + " must be an absolute path, but was: " + path);
        }
    }
}
