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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.cometgui.tools.testing.Nulls;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * How the converter names each file from the directory it runs in (Phase 16 unit 4e): the run's
 * files relative to the run, a rerun's source run's files as {@code ../<run>/...} only when that
 * name reaches them, everything else absolute.
 */
class LimelightWorkingDirectoryTest {

    @Test
    @DisplayName(
            "a run's files are named relative to the run's directory; the FASTA outside it keeps"
                    + " its absolute path")
    void theRunsFilesAreRelative(@TempDir Path directory) throws IOException {
        Path run = Files.createDirectories(directory.resolve("project/runs/r2"));
        Path fasta = directory.resolve("data/db.fasta");
        LimelightWorkingDirectory where = LimelightWorkingDirectory.ofRun(run, List.of());

        assertAll(
                () -> assertEquals(run, where.directory()),
                () ->
                        assertEquals(
                                "parameters/comet.params",
                                where.argument(run.resolve("parameters/comet.params"))),
                () -> assertEquals("outputs/comet", where.argument(run.resolve("outputs/comet"))),
                () ->
                        assertEquals(
                                "outputs/limelight/limelight-1.xml.partial",
                                where.argument(
                                        run.resolve("outputs/limelight/limelight-1.xml.partial"))),
                () -> assertEquals(".", where.argument(run), "the run's directory itself"),
                () -> assertEquals(fasta.toString(), where.argument(fasta)),
                () ->
                        assertEquals(
                                run.resolveSibling("r1").resolve("outputs/comet").toString(),
                                where.argument(run.resolveSibling("r1").resolve("outputs/comet")),
                                "another run, not named as beside this one, stays absolute"),
                () ->
                        assertEquals(
                                run.resolveSibling("r22").resolve("x").toString(),
                                where.argument(run.resolveSibling("r22").resolve("x")),
                                "a directory whose name begins with the run's is not under it"));
    }

    @Test
    @DisplayName(
            "a rerun's source run, beside it, is named ../<run>/... -- and a directory under the"
                    + " run named beside it changes nothing")
    void theSourceRunBesideIt(@TempDir Path directory) throws IOException {
        Path source = Files.createDirectories(directory.resolve("project/runs/r1"));
        Path run = Files.createDirectories(directory.resolve("project/runs/r2"));
        Path inside = Files.createDirectories(run.resolve("inputs"));
        LimelightWorkingDirectory where =
                LimelightWorkingDirectory.ofRun(run, List.of(source, inside));

        assertAll(
                () ->
                        assertEquals(
                                "../r1/inputs/pepxml",
                                where.argument(source.resolve("inputs/pepxml"))),
                () -> assertEquals("../r1", where.argument(source)),
                () ->
                        assertEquals(
                                "outputs/percolator/pout.xml",
                                where.argument(run.resolve("outputs/percolator/pout.xml"))),
                () -> assertEquals("inputs/x", where.argument(inside.resolve("x"))));
    }

    @Test
    @EnabledOnOs(
            value = {OS.LINUX, OS.MAC},
            disabledReason = "a symbolic link needs no privilege here")
    @DisplayName(
            "a run beside it that its relative name does not reach on disk -- the run's directory"
                    + " is a symbolic link, so .. leads to another r1 -- keeps its absolute path")
    void aSourceRunNotReachedKeepsItsAbsolutePath(@TempDir Path directory) throws IOException {
        Path source = Files.createDirectories(directory.resolve("project/runs/r1"));
        Path elsewhere = Files.createDirectories(directory.resolve("elsewhere/r2"));
        Files.createDirectories(directory.resolve("elsewhere/r1/outputs/comet"));
        Path run = Files.createSymbolicLink(directory.resolve("project/runs/r2"), elsewhere);
        LimelightWorkingDirectory where = LimelightWorkingDirectory.ofRun(run, List.of(source));
        Path pepXml = source.resolve("outputs/comet");

        assertAll(
                () ->
                        assertEquals(
                                pepXml.toString(),
                                where.argument(pepXml),
                                "../r1 from the run would be elsewhere/r1, another directory"),
                () ->
                        assertEquals(
                                "outputs/comet",
                                where.argument(run.resolve("outputs/comet")),
                                "the run's own files are still named relative to it"));
    }

    @Test
    @DisplayName("a source run that does not exist keeps its absolute path")
    void aMissingSourceRun(@TempDir Path directory) throws IOException {
        Path run = Files.createDirectories(directory.resolve("project/runs/r2"));
        Path missing = directory.resolve("project/runs/r1");
        LimelightWorkingDirectory where = LimelightWorkingDirectory.ofRun(run, List.of(missing));

        assertEquals(
                missing.resolve("outputs/comet").toString(),
                where.argument(missing.resolve("outputs/comet")));
    }

    @Test
    @DisplayName(
            "a path holding . or .. is given exactly as it is: its meaning on paper and on disk"
                    + " could differ")
    void aPathThatIsNotPlain(@TempDir Path directory) throws IOException {
        Path run = Files.createDirectories(directory.resolve("project/runs/r2"));
        Path source = Files.createDirectories(directory.resolve("project/runs/r1"));
        Path upAndAway = run.resolve("../../../elsewhere/x.xml");
        Path dotted = run.resolve("./outputs/comet");
        LimelightWorkingDirectory where = LimelightWorkingDirectory.ofRun(run, List.of(source));
        LimelightWorkingDirectory throughDots =
                LimelightWorkingDirectory.ofRun(run.resolve("../r2"), List.of());
        LimelightWorkingDirectory besideThroughDots =
                LimelightWorkingDirectory.ofRun(run, List.of(run.resolve("../r1")));

        assertAll(
                () -> assertEquals(upAndAway.toString(), where.argument(upAndAway)),
                () -> assertEquals(dotted.toString(), where.argument(dotted)),
                () ->
                        assertEquals(
                                run.resolve("outputs/comet").toString(),
                                throughDots.argument(run.resolve("outputs/comet")),
                                "a run directory named through .. names nothing relative"),
                () ->
                        assertEquals(
                                source.resolve("outputs/comet").toString(),
                                besideThroughDots.argument(source.resolve("outputs/comet")),
                                "nor does a source run named through .."));
    }

    @Test
    @DisplayName("a relative name that would begin with - is given as ./<name>, never as an option")
    void aNameThatLooksLikeAnOption(@TempDir Path directory) throws IOException {
        Path run = Files.createDirectories(directory.resolve("run"));
        LimelightWorkingDirectory where = LimelightWorkingDirectory.ofRun(run, List.of());

        assertAll(
                () -> assertEquals("./-q.xml", where.argument(run.resolve("-q.xml"))),
                () -> assertEquals("x/-q.xml", where.argument(run.resolve("x/-q.xml"))));
    }

    @Test
    @DisplayName("relative paths, nulls and a run that is not a directory are refused")
    void refusals(@TempDir Path directory) throws IOException {
        Path run = Files.createDirectories(directory.resolve("run"));
        Path file = Files.writeString(directory.resolve("file"), "x");
        LimelightWorkingDirectory where = LimelightWorkingDirectory.ofRun(run, List.of());

        assertAll(
                () ->
                        assertEquals(
                                "run must be an absolute path, but was: run",
                                assertThrows(
                                                IllegalArgumentException.class,
                                                () ->
                                                        LimelightWorkingDirectory.ofRun(
                                                                Path.of("run"), List.of()))
                                        .getMessage()),
                () ->
                        assertEquals(
                                "beside must be an absolute path, but was: r1",
                                assertThrows(
                                                IllegalArgumentException.class,
                                                () ->
                                                        LimelightWorkingDirectory.ofRun(
                                                                run, List.of(Path.of("r1"))))
                                        .getMessage()),
                () ->
                        assertEquals(
                                "file must be an absolute path, but was: outputs/comet",
                                assertThrows(
                                                IllegalArgumentException.class,
                                                () -> where.argument(Path.of("outputs/comet")))
                                        .getMessage()),
                () ->
                        assertEquals(
                                "the Limelight converter cannot run in "
                                        + file
                                        + ", which is not a directory",
                                assertThrows(
                                                IOException.class,
                                                () ->
                                                        LimelightWorkingDirectory.ofRun(
                                                                file, List.of()))
                                        .getMessage()),
                () ->
                        assertEquals(
                                "run",
                                assertThrows(
                                                NullPointerException.class,
                                                () ->
                                                        LimelightWorkingDirectory.ofRun(
                                                                Nulls.of(Path.class), List.of()))
                                        .getMessage()),
                () ->
                        assertEquals(
                                "beside",
                                assertThrows(
                                                NullPointerException.class,
                                                () ->
                                                        LimelightWorkingDirectory.ofRun(
                                                                run, Nulls.of(List.class)))
                                        .getMessage()),
                () ->
                        assertEquals(
                                "file",
                                assertThrows(
                                                NullPointerException.class,
                                                () -> where.argument(Nulls.of(Path.class)))
                                        .getMessage()));
    }
}
