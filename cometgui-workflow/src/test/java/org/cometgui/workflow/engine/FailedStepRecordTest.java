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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.cometgui.domain.run.AttemptOutcome;
import org.cometgui.provenance.manifest.FileRecord;
import org.cometgui.provenance.manifest.ManifestReader;
import org.cometgui.provenance.manifest.ProvenanceManifest;
import org.cometgui.provenance.manifest.ToolRecord;
import org.cometgui.workflow.state.EngineStep;
import org.cometgui.workflow.state.StepState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * {@code partial} is a property of the step, not of the file ({@code R-PROV-01}, specification
 * revision 24): when {@code run-comet} fails, every output it declared and left is recorded {@code
 * partial} -- the whole files an invocation that exited 0 wrote among them -- and the file record
 * is the same whichever order the invocations ran in ({@code R-CMT-05}). Each invocation's own
 * status and exit stay in its tool record, which is where the two orders differ.
 *
 * <p>The same two invocations run twice, in an order each run <em>forces</em>, not one it hopes
 * for:
 *
 * <ul>
 *   <li><strong>Serial.</strong> Four cores and four threads per invocation give a bound of one
 *       ({@link ConcurrencyBound}: {@code 4 / 4}) -- the arithmetic that runs a real two-file
 *       search one file at a time on a host of fewer than eight cores. {@code comet-01} writes both
 *       its files and exits 0; only then does {@code comet-02} start, write both its files and exit
 *       134.
 *   <li><strong>Overlapping.</strong> Eight cores give a bound of two. {@code comet-01} writes the
 *       same two files, records its pid and blocks; {@code comet-02} waits for that pid record,
 *       writes its two files and exits 134, so it fails while {@code comet-01} is provably still
 *       running, and the engine stops {@code comet-01} (exit 143). Nothing here waits a fixed time:
 *       {@code comet-01} cannot finish by itself (the fake's watchdog would end it with 71, which
 *       the assertions refuse).
 * </ul>
 *
 * <p>Every file has the same bytes in both runs, so the two records' file lists -- direction, role,
 * path within the fixture, size, both digests and status -- must be equal element for element; the
 * modification time, which no order can make equal, is left out.
 */
class FailedStepRecordTest {

    private static final int THREADS = 4;

    private static final int SERIAL_CORES = 4;

    private static final int OVERLAPPING_CORES = 8;

    @TempDir private Path tmp;

    @Test
    void aFailedStepRecordsTheSameFilesInEitherOrderWhileItsInvocationsDiffer()
            throws IOException, InterruptedException, ReuseRefusedException {
        assertEquals(1, ConcurrencyBound.of(2, SERIAL_CORES, THREADS, EngineFixture.CAP));
        assertEquals(2, ConcurrencyBound.of(2, OVERLAPPING_CORES, THREADS, EngineFixture.CAP));

        Ended serial = run(Files.createDirectories(tmp.resolve("serial")), false);
        Ended overlapping = run(Files.createDirectories(tmp.resolve("overlapping")), true);

        assertEquals(
                List.of("comet-01 completed 0", "comet-02 failed 134"),
                serial.invocations(),
                "serial: comet-01 finished whole before comet-02 started");
        assertEquals(
                List.of("comet-01 cancelled 143", "comet-02 failed 134"),
                overlapping.invocations(),
                "overlapping: comet-01 was stopped when comet-02 failed; 71 would be the fake's"
                        + " watchdog, not the engine");
        assertNotEquals(serial.invocations(), overlapping.invocations());

        ToolRecord first = serial.manifest().tools().get(0);
        ToolRecord second = serial.manifest().tools().get(1);
        assertFalse(
                second.execution().start().isBefore(first.execution().end()),
                () ->
                        "serial: comet-02 started at "
                                + second.execution().start()
                                + ", before comet-01 ended at "
                                + first.execution().end());
        ToolRecord held = overlapping.manifest().tools().get(0);
        ToolRecord failing = overlapping.manifest().tools().get(1);
        assertTrue(
                held.execution().start().isBefore(failing.execution().end()),
                "overlapping: comet-01 was running when comet-02 failed");

        assertEquals(
                serial.files(),
                overlapping.files(),
                "the file record, with sizes and digests, does not depend on the order");
        List<String> expected =
                List.of(
                        "output comet-params run:parameters/comet.params completed",
                        "input spectrum root:in/k562_1.mzML completed",
                        "input spectrum root:in/k562_2.mzML completed",
                        "input fasta root:in/db.fasta completed",
                        "input comet-params run:parameters/comet.params completed",
                        "output pepxml run:outputs/comet/k562_1.pep.xml partial",
                        "output pin run:outputs/comet/k562_1.pin partial",
                        "output pepxml run:outputs/comet/k562_2.pep.xml partial",
                        "output pin run:outputs/comet/k562_2.pin partial");
        assertEquals(expected, serial.statuses(), "serial: every output of run-comet partial");
        assertEquals(
                expected, overlapping.statuses(), "overlapping: every output of run-comet partial");
        assertEquals(
                serial.failure(),
                overlapping.failure(),
                "the step failed for the same reason in both orders");
    }

    /** One run of the two invocations, in the order {@code overlap} forces. */
    private Ended run(Path directory, boolean overlap)
            throws IOException, InterruptedException, ReuseRefusedException {
        List<Long> pids = new ArrayList<>();
        try (EngineFixture fixture = EngineFixture.create(directory, 2)) {
            Path records = Files.createDirectories(fixture.root().resolve("order"));
            String pepXml1 = fixture.pepXml(1).toString();
            String pin1 = fixture.pin(1).toString();
            Invocation whole =
                    overlap
                            ? fixture.fake(
                                    "comet-01",
                                    "write-then-hang",
                                    records.toString(),
                                    "h1",
                                    pepXml1,
                                    pin1)
                            : fixture.fake("comet-01", "succeed", pepXml1, pin1);
            Invocation failing =
                    fixture.fake(
                            "comet-02",
                            "fail-after",
                            records.toString(),
                            overlap ? "1" : "0",
                            "134",
                            fixture.pepXml(2).toString(),
                            fixture.pin(2).toString());
            Map<EngineStep, StepAction> actions = new EnumMap<>(fixture.standardActions());
            actions.put(
                    EngineStep.RUN_COMET,
                    FakeStep.doing(
                            fixture.cometDeclaration(),
                            context -> context.invokeAll(List.of(whole, failing), THREADS)));
            WorkflowEngine engine =
                    new WorkflowEngine(
                            fixture.services(
                                    overlap ? OVERLAPPING_CORES : SERIAL_CORES, EngineFixture.CAP));
            RunResult result;
            try {
                result =
                        awaitResult(
                                engine.start(fixture.request(actions), new RecordingListener()));
            } finally {
                Path pid = records.resolve("h1.pid");
                if (Files.exists(pid)) {
                    pids.add(Long.parseLong(Files.readString(pid, StandardCharsets.UTF_8)));
                }
            }
            String order = overlap ? "overlapping" : "serial";
            assertEquals(overlap ? 1 : 0, pids.size(), order + ": pid records");
            for (long alive : pids) {
                assertFalse(
                        ProcessHandle.of(alive).map(ProcessHandle::isAlive).orElse(false),
                        order + ": the stopped comet-01 " + alive + " is still alive");
            }
            assertEquals(AttemptOutcome.FAILED, result.outcome(), order);
            assertEquals(StepState.FAILED, result.states().get(EngineStep.RUN_COMET), order);
            assertEquals(
                    "invocation comet-02 exited with code 134; its log is "
                            + fixture.layout().cometLogFile(2),
                    result.failures().get(EngineStep.RUN_COMET),
                    order);
            for (int position = 1; position <= 2; position++) {
                assertEquals(
                        "complete k562_" + position + ".pep.xml\n",
                        Files.readString(fixture.pepXml(position), StandardCharsets.UTF_8),
                        order + ": the file on disk is whole");
            }
            ProvenanceManifest manifest =
                    ManifestReader.readFrom(fixture.layout().provenanceJsonFile());
            String failure =
                    result.failures()
                            .get(EngineStep.RUN_COMET)
                            .replace(fixture.layout().root().toString(), "<run>");
            return new Ended(manifest, fixture.root(), fixture.layout().root(), failure);
        } finally {
            for (long pid : pids) {
                ProcessHandle.of(pid).ifPresent(ProcessHandle::destroyForcibly);
            }
        }
    }

    /**
     * What one run recorded.
     *
     * @param manifest its provenance record, read back from {@code provenance.json}
     * @param root the fixture's root, against which input paths are compared
     * @param run the run directory, against which the run's own files are compared
     * @param failure the step's failure message, with the run directory replaced
     */
    private record Ended(ProvenanceManifest manifest, Path root, Path run, String failure) {

        List<String> invocations() {
            List<String> recorded = new ArrayList<>();
            for (ToolRecord tool : manifest.tools()) {
                recorded.add(
                        tool.stageId().orElse("?")
                                + " "
                                + tool.execution().status().wireName()
                                + " "
                                + tool.execution().exitCode());
            }
            return recorded;
        }

        List<String> statuses() {
            List<String> described = new ArrayList<>();
            for (FileRecord file : manifest.files()) {
                described.add(
                        file.direction().wireName()
                                + " "
                                + file.role()
                                + " "
                                + where(file.path())
                                + " "
                                + file.status().wireName());
            }
            return described;
        }

        List<String> files() {
            List<String> described = new ArrayList<>();
            for (FileRecord file : manifest.files()) {
                described.add(
                        file.direction().wireName()
                                + " "
                                + file.role()
                                + " "
                                + where(file.path())
                                + " "
                                + file.sizeBytes()
                                + " "
                                + file.hashes().md5()
                                + " "
                                + file.hashes().sha256()
                                + " "
                                + file.status().wireName());
            }
            return described;
        }

        private String where(Path path) {
            if (path.startsWith(run)) {
                return "run:" + run.relativize(path).toString().replace('\\', '/');
            }
            if (path.startsWith(root)) {
                return "root:" + root.relativize(path).toString().replace('\\', '/');
            }
            return path.toString();
        }
    }
}
