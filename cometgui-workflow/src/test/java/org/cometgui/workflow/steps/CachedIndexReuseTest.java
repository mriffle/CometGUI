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

package org.cometgui.workflow.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.cometgui.domain.run.AttemptOutcome;
import org.cometgui.domain.run.IndexMode;
import org.cometgui.params.comet.model.DecoySource;
import org.cometgui.workflow.engine.ReuseRefusedException;
import org.cometgui.workflow.engine.RunResult;
import org.cometgui.workflow.state.EngineStep;
import org.cometgui.workflow.state.StepState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * {@code build-comet-index} reusing a cached index, without a real Comet: the entry is re-hashed
 * against its marker before it is searched, and an index whose SHA-256 or whose size disagrees with
 * the marker is refused, naming both, with Comet never started. {@link RealIndexCacheTest} shows
 * the same against an index the real Comet 2026.03.0 built; this class runs in every build.
 *
 * <p>The cached index is Comet 2026.03.0's real fragment-ion header ({@link IndexHeaders#v5}),
 * enough for the pre-run check and the index step's judgement, which read nothing after it. The
 * marker is written as {@link IndexCacheEntry} writes it. The two refusals are separate on purpose:
 * a changed byte keeps the size and changes the digest, a marker with another size keeps the
 * digest, so each half of the comparison is shown on its own. The control is the same entry
 * untouched, which the index step reuses.
 *
 * <p>POSIX only: the stand-in Comet is a shell script.
 */
@EnabledOnOs(
        value = {OS.LINUX, OS.MAC},
        disabledReason = "the stand-in Comet is a POSIX shell script")
class CachedIndexReuseTest {

    /** A project whose index cache holds a complete entry for the fake search's key. */
    private record Cached(FakeSearch search, RealProject project, Path index, String sha256)
            implements AutoCloseable {

        long size() throws IOException {
            return Files.size(index);
        }

        PreparedRun prepare() throws IOException, RunBlockedException {
            return project.prepare(
                    search.request(
                            DecoySource.COMET_INTERNAL_CONCATENATED, IndexMode.FRAGMENT_ION));
        }

        @Override
        public void close() throws IOException {
            project.close();
        }
    }

    private static Cached cached(Path directory) throws IOException, RunBlockedException {
        FakeSearch search = FakeSearch.create(directory);
        ToolWarningsRunTest.exitZero(search.executable());
        RealProject project = RealProject.create(search.project());
        PreparedRun probe =
                project.prepare(
                        search.request(
                                DecoySource.COMET_INTERNAL_CONCATENATED, IndexMode.FRAGMENT_ION));
        assertTrue(probe.buildsIndex(), "the cache starts empty");
        Path index = probe.indexFile().orElseThrow();
        IndexHeaders.write(index, IndexHeaders.v5(search.fasta().toString()));
        String sha256 = RealComet.sha256(index);
        marker(index, sha256, Files.size(index));
        return new Cached(search, project, index, sha256);
    }

    /** Writes the entry's marker as {@link IndexCacheEntry} does, recording these values. */
    private static void marker(Path index, String sha256, long size) throws IOException {
        Files.writeString(
                index.resolveSibling(IndexCacheEntry.MARKER_FILE_NAME),
                new IndexCacheEntry.Completion(sha256, size).text(),
                StandardCharsets.UTF_8);
    }

    /** Runs a run prepared to reuse the entry; it must fail in the index step, Comet not run. */
    private static String failsInTheIndexStep(Cached cached, PreparedRun prepared)
            throws IOException, InterruptedException, ReuseRefusedException {
        RunResult result = cached.project().run(prepared);
        assertEquals(AttemptOutcome.FAILED, result.outcome(), () -> result.failures().toString());
        assertEquals(StepState.FAILED, result.states().get(EngineStep.BUILD_COMET_INDEX));
        assertEquals(StepState.NOT_STARTED, result.states().get(EngineStep.RUN_COMET));
        assertEquals(
                0,
                cached.project().runner().launchesOf(cached.search().executable()).size(),
                "Comet is never started");
        return result.failures().get(EngineStep.BUILD_COMET_INDEX);
    }

    private static String refusal(Path index, String now, long size, String recorded, long was) {
        return "the cached index "
                + index
                + " has SHA-256 "
                + now
                + " ("
                + size
                + " bytes), but its cache entry records "
                + recorded
                + " ("
                + was
                + " bytes); it changed after it was built and is not searched";
    }

    @Test
    @DisplayName("control: an untouched complete entry is reused, and the search goes on to Comet")
    void anUntouchedEntryIsReused(@TempDir Path directory)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        try (Cached cached = cached(directory)) {
            PreparedRun prepared = cached.prepare();
            assertFalse(prepared.buildsIndex(), "a complete entry is reused, not rebuilt");
            RunResult result = cached.project().run(prepared);
            assertEquals(
                    StepState.SUCCEEDED,
                    result.states().get(EngineStep.BUILD_COMET_INDEX),
                    () -> result.failures().toString());
            assertEquals(
                    2,
                    cached.project().runner().launchesOf(cached.search().executable()).size(),
                    "one search per spectrum file, against the reused index");
        }
    }

    @Test
    @DisplayName("a cached index with the wrong checksum (same size) is refused before Comet runs")
    void theWrongChecksumIsRefused(@TempDir Path directory)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        try (Cached cached = cached(directory)) {
            PreparedRun prepared = cached.prepare();
            assertFalse(prepared.buildsIndex());
            long size = cached.size();
            byte[] bytes = Files.readAllBytes(cached.index());
            bytes[bytes.length - 2] ^= 0x20;
            Files.write(cached.index(), bytes, StandardOpenOption.TRUNCATE_EXISTING);
            assertEquals(size, cached.size(), "the size is unchanged");
            String now = RealComet.sha256(cached.index());
            assertFalse(now.equals(cached.sha256()), "the digest changed");
            assertEquals(
                    refusal(cached.index(), now, size, cached.sha256(), size),
                    failsInTheIndexStep(cached, prepared));
        }
    }

    @Test
    @DisplayName("a cached index with the wrong size (same checksum) is refused before Comet runs")
    void theWrongSizeIsRefused(@TempDir Path directory)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        try (Cached cached = cached(directory)) {
            long size = cached.size();
            marker(cached.index(), cached.sha256(), size + 1);
            PreparedRun prepared = cached.prepare();
            assertFalse(prepared.buildsIndex(), "the entry still reads as complete");
            assertEquals(cached.sha256(), RealComet.sha256(cached.index()), "the digest agrees");
            assertEquals(
                    refusal(cached.index(), cached.sha256(), size, cached.sha256(), size + 1),
                    failsInTheIndexStep(cached, prepared));
        }
    }
}
