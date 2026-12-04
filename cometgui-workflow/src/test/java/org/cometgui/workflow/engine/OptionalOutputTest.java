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

package org.cometgui.workflow.engine;

import static org.cometgui.workflow.engine.EngineAssertions.awaitResult;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import org.cometgui.domain.run.AttemptOutcome;
import org.cometgui.provenance.manifest.FileDirection;
import org.cometgui.provenance.manifest.FileRecord;
import org.cometgui.provenance.manifest.ManifestReader;
import org.cometgui.provenance.manifest.ProvenanceManifest;
import org.cometgui.workflow.state.EngineStep;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * An optional output ({@link DeclaredFile#optionalOutput}): declared beforehand, written only when
 * the step finds at run time that it must be -- the one such file is Percolator's original pout
 * XML, kept beside the repaired copy on Windows (Phase 16 unit 10e). Absent, it neither fails the
 * step nor is recorded; present, it is hashed and recorded; a retry that reuses the step verifies
 * and carries it when it was recorded, and refuses the reuse when it is on disk without a record.
 */
class OptionalOutputTest {

    private static final String ROLE = "optional-output";

    @TempDir private Path tmp;

    /** run-comet with one optional output, written when asked; merge-pin fails the first time. */
    private static final class Attempts {

        private final EngineFixture fixture;
        private final Path optional;
        private final Map<EngineStep, StepAction> actions;

        Attempts(EngineFixture fixture, boolean writeIt) {
            this.fixture = fixture;
            this.optional = fixture.layout().root().resolve("optional.txt");
            StepDeclaration base = fixture.cometDeclaration();
            List<DeclaredFile> files = new ArrayList<>(base.files());
            files.add(DeclaredFile.optionalOutput(ROLE, optional));
            FakeStep.Body comet = fixture.succeedingComet(1);
            AtomicBoolean firstMerge = new AtomicBoolean(true);
            FakeStep.Body merge = fixture.writingMergedPin();
            this.actions = new EnumMap<>(fixture.standardActions());
            actions.put(
                    EngineStep.RUN_COMET,
                    FakeStep.doing(
                            new StepDeclaration(files, base.invocationIds()),
                            context -> {
                                comet.run(context);
                                if (writeIt) {
                                    Files.writeString(optional, "kept\n", StandardCharsets.UTF_8);
                                }
                            }));
            actions.put(
                    EngineStep.MERGE_PIN,
                    FakeStep.doing(
                            fixture.mergeDeclaration(),
                            context -> {
                                if (firstMerge.getAndSet(false)) {
                                    throw new StepFailedException("the first merge fails");
                                }
                                merge.run(context);
                            }));
        }

        RunResult run()
                throws IOException,
                        InterruptedException,
                        ReuseRefusedException,
                        StepFailedException,
                        ExecutionException,
                        TimeoutException {
            return awaitResult(
                    fixture.engine().start(fixture.request(actions), new RecordingListener()));
        }

        ReuseCheck check() throws IOException {
            return fixture.engine().checkReuse(fixture.request(actions));
        }

        Optional<FileRecord> recorded() throws IOException {
            ProvenanceManifest manifest =
                    ManifestReader.readFrom(fixture.layout().provenanceJsonFile());
            return manifest.files().stream()
                    .filter(file -> file.role().equals(ROLE))
                    .filter(file -> file.direction() == FileDirection.OUTPUT)
                    .findFirst();
        }
    }

    @Test
    @DisplayName("an optional output may only be an output")
    void onlyAnOutput() {
        Path path = tmp.resolve("x").toAbsolutePath();
        assertThrows(
                IllegalArgumentException.class,
                () -> new DeclaredFile(FileDirection.INPUT, ROLE, path, true));
        assertTrue(DeclaredFile.optionalOutput(ROLE, path).optional());
        assertFalse(DeclaredFile.output(ROLE, path).optional());
        assertEquals(
                DeclaredFile.output(ROLE, path),
                new DeclaredFile(FileDirection.OUTPUT, ROLE, path));
    }

    @Test
    @DisplayName("not written: the step succeeds, nothing is recorded, and a retry reuses the step")
    void notWritten()
            throws IOException,
                    InterruptedException,
                    ReuseRefusedException,
                    StepFailedException,
                    ExecutionException,
                    TimeoutException {
        try (EngineFixture fixture = EngineFixture.create(tmp, 2)) {
            Attempts attempts = new Attempts(fixture, false);
            RunResult first = attempts.run();
            assertEquals(AttemptOutcome.FAILED, first.outcome());
            assertEquals(
                    List.of(EngineStep.MERGE_PIN),
                    List.copyOf(first.failures().keySet()),
                    "run-comet succeeded without its optional output");
            assertEquals(Optional.empty(), attempts.recorded());

            ReuseCheck check = attempts.check();
            assertTrue(check.accepted(), check::message);
            assertTrue(check.preview().reused().contains(EngineStep.RUN_COMET));
            assertEquals(AttemptOutcome.SUCCEEDED, attempts.run().outcome());
            assertEquals(Optional.empty(), attempts.recorded());
        }
    }

    @Test
    @DisplayName(
            "written: recorded with its role and digest, verified and carried by a retry that"
                    + " reuses the step")
    void written()
            throws IOException,
                    InterruptedException,
                    ReuseRefusedException,
                    StepFailedException,
                    ExecutionException,
                    TimeoutException {
        try (EngineFixture fixture = EngineFixture.create(tmp, 2)) {
            Attempts attempts = new Attempts(fixture, true);
            assertEquals(AttemptOutcome.FAILED, attempts.run().outcome());
            FileRecord first = attempts.recorded().orElseThrow();
            assertEquals(attempts.optional, first.path());
            assertEquals(64, first.hashes().sha256().length());

            ReuseCheck check = attempts.check();
            assertTrue(check.accepted(), check::message);
            assertTrue(check.preview().reused().contains(EngineStep.RUN_COMET));
            assertEquals(AttemptOutcome.SUCCEEDED, attempts.run().outcome());
            assertEquals(
                    first.hashes(),
                    attempts.recorded().orElseThrow().hashes(),
                    "the reused step's optional output is carried into the new record");
        }
    }

    @Test
    @DisplayName("written and then changed: the retry refuses to reuse the step")
    void writtenThenChanged()
            throws IOException,
                    InterruptedException,
                    ReuseRefusedException,
                    StepFailedException,
                    ExecutionException,
                    TimeoutException {
        try (EngineFixture fixture = EngineFixture.create(tmp, 2)) {
            Attempts attempts = new Attempts(fixture, true);
            assertEquals(AttemptOutcome.FAILED, attempts.run().outcome());
            Files.writeString(attempts.optional, "changed\n", StandardCharsets.UTF_8);

            ReuseCheck check = attempts.check();
            assertFalse(check.accepted());
            assertEquals(ReuseMismatch.Kind.CHANGED, check.mismatches().get(0).kind());
            assertEquals(attempts.optional.toString(), check.mismatches().get(0).subject());
        }
    }

    @Test
    @DisplayName("not recorded but on disk at the retry: the reuse is refused, never trusted")
    void onDiskWithoutARecord()
            throws IOException,
                    InterruptedException,
                    ReuseRefusedException,
                    StepFailedException,
                    ExecutionException,
                    TimeoutException {
        try (EngineFixture fixture = EngineFixture.create(tmp, 2)) {
            Attempts attempts = new Attempts(fixture, false);
            assertEquals(AttemptOutcome.FAILED, attempts.run().outcome());
            Files.writeString(attempts.optional, "stray\n", StandardCharsets.UTF_8);

            ReuseCheck check = attempts.check();
            assertFalse(check.accepted());
            assertEquals(ReuseMismatch.Kind.NOT_RECORDED, check.mismatches().get(0).kind());
        }
    }
}
