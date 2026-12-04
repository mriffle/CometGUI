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

import static org.cometgui.workflow.engine.EngineAssertions.RUN_BOUND;
import static org.cometgui.workflow.engine.EngineAssertions.awaitResult;
import static org.cometgui.workflow.engine.EngineAssertions.finishedEvent;
import static org.cometgui.workflow.engine.EngineAssertions.intactEvents;
import static org.cometgui.workflow.engine.EngineAssertions.stageEvents;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.cometgui.domain.run.AttemptOutcome;
import org.cometgui.domain.run.RunAttempt;
import org.cometgui.provenance.events.ProvenanceEvent;
import org.cometgui.provenance.manifest.FileRecord;
import org.cometgui.provenance.manifest.ManifestReader;
import org.cometgui.provenance.manifest.ProvenanceManifest;
import org.cometgui.provenance.manifest.ProvenanceStatus;
import org.cometgui.provenance.manifest.ToolRecord;
import org.cometgui.workflow.state.EngineStep;
import org.cometgui.workflow.state.RerunPreview;
import org.cometgui.workflow.state.RunState;
import org.cometgui.workflow.state.StepState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * A step whose validation or work throws an {@link Error} -- an {@code AssertionError}, a {@code
 * NoClassDefFoundError} -- fails that step and ends the run, exactly as one that throws a {@code
 * RuntimeException} does, and the Error is reported rather than lost (Phase 16, unit 6b).
 *
 * <p>Before the repair the Error left the step's worker thread before the step was concluded: the
 * step stayed {@code RUNNING}, the run never finished and every wait on it timed out. So each test
 * here waits for the run's end within {@link EngineAssertions#RUN_BOUND} -- a failure bound, not a
 * wait -- and then asserts what the run ended as, the step's record and the event log; a run that
 * does not end fails the test at that bound with the steps' states in the message.
 *
 * <p>The engine rethrows the Error once the step is concluded, so it reaches the worker thread's
 * uncaught-exception handler with its stack trace. The tests install a default handler that records
 * what reaches it, and require the Error to arrive there -- the very instance thrown, on an engine
 * worker thread -- and nothing else to.
 */
class StepErrorTest {

    private static final String WHY = "the step broke its own invariant";

    @TempDir private Path tmp;

    /** Everything that reached the default uncaught-exception handler, by identity. */
    private final Map<Throwable, CompletableFuture<String>> escaped = new ConcurrentHashMap<>();

    /** Everything a test threw, which alone may reach the handler. */
    private final Set<Throwable> thrownHere = ConcurrentHashMap.newKeySet();

    private Thread.UncaughtExceptionHandler previous;

    @BeforeEach
    void recordWhatLeavesAWorkerThread() {
        previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(
                (thread, thrown) -> arrival(thrown).complete(thread.getName()));
    }

    @AfterEach
    void nothingButAnErrorThrownHereLeftAWorker() {
        Thread.setDefaultUncaughtExceptionHandler(previous);
        for (Throwable arrived : escaped.keySet()) {
            assertTrue(
                    thrownHere.contains(arrived) && arrived instanceof Error,
                    () -> "the uncaught-exception handler received " + arrived);
        }
    }

    @Test
    void anErrorFromAStepsWorkFailsTheStepAndTheRunAndIsReported()
            throws IOException,
                    InterruptedException,
                    ReuseRefusedException,
                    ExecutionException,
                    TimeoutException {
        AssertionError error = new AssertionError(WHY);
        Ended ended = run(tmp, Scenario.WORK, error);

        String said = "merge-pin failed with an unexpected error: java.lang.AssertionError: " + WHY;
        assertEquals(AttemptOutcome.FAILED, ended.result().outcome());
        assertEquals(RunState.FAILED, ended.result().runState());
        assertEquals(StepState.FAILED, ended.result().states().get(EngineStep.MERGE_PIN));
        assertEquals(
                StepState.NOT_STARTED, ended.result().states().get(EngineStep.FINALISE_PROVENANCE));
        assertEquals(0, ended.executions().get(EngineStep.FINALISE_PROVENANCE));
        assertEquals(Map.of(EngineStep.MERGE_PIN, said), ended.result().failures());
        assertEquals(
                List.of(
                        StepState.NOT_STARTED,
                        StepState.READY,
                        StepState.RUNNING,
                        StepState.FAILED),
                ended.paths().get(EngineStep.MERGE_PIN));
        assertEquals(List.of(), ended.paths().get(EngineStep.FINALISE_PROVENANCE));

        assertEquals(said, ended.messages().get("merge-pin"), "the event log says so");
        assertEquals(
                List.of("stage.started ready", "stage.started running", "stage.finished failed"),
                ended.stageEvents().get("merge-pin"));
        assertEquals(List.of(), ended.stageEvents().get("finalise-provenance"));
        assertEquals("failed", ended.runFinished().get(ProvenanceEvent.STATUS_KEY));

        assertEquals(ProvenanceStatus.FAILED, ended.manifestStatus());
        List<String> mergedPin =
                ended.files().stream()
                        .filter(file -> file.startsWith("output merged-pin "))
                        .toList();
        assertEquals(1, mergedPin.size(), () -> "one merged PIN record: " + ended.files());
        assertTrue(
                mergedPin.get(0).endsWith(" partial"),
                () -> "the merged PIN the failed step wrote is recorded partial: " + mergedPin);
        assertEquals("FAILED " + Optional.empty(), ended.attempt());
        assertFalse(ended.succeededSteps().contains("merge-pin"));

        assertTrue(
                ended.workerThread().orElseThrow().startsWith("cometgui-step-"),
                () -> "the Error reached the handler of " + ended.workerThread());
    }

    @Test
    void anErrorFromAStepsValidationFailsTheStepAndTheRunBeforeItsWork()
            throws IOException,
                    InterruptedException,
                    ReuseRefusedException,
                    ExecutionException,
                    TimeoutException {
        NoClassDefFoundError error = new NoClassDefFoundError("org/cometgui/params/Missing");
        Ended ended = run(tmp, Scenario.VALIDATION, error);

        String said =
                "validate-configuration failed with an unexpected error:"
                        + " java.lang.NoClassDefFoundError: org/cometgui/params/Missing";
        assertEquals(AttemptOutcome.FAILED, ended.result().outcome());
        assertEquals(RunState.FAILED, ended.result().runState());
        assertEquals(Map.of(EngineStep.VALIDATE_CONFIGURATION, said), ended.result().failures());
        assertEquals(
                List.of(StepState.NOT_STARTED, StepState.VALIDATING, StepState.FAILED),
                ended.paths().get(EngineStep.VALIDATE_CONFIGURATION));
        assertEquals(1, ended.validations().get(EngineStep.VALIDATE_CONFIGURATION));
        for (EngineStep step : EngineFixture.PLAN.steps()) {
            assertEquals(0, ended.executions().get(step), step.id() + " never did its work");
            if (step != EngineStep.VALIDATE_CONFIGURATION) {
                assertEquals(StepState.NOT_STARTED, ended.result().states().get(step), step.id());
            }
        }
        assertEquals(said, ended.messages().get("validate-configuration"));
        assertEquals(
                List.of("stage.started validating", "stage.finished failed"),
                ended.stageEvents().get("validate-configuration"));
        assertEquals("failed", ended.runFinished().get(ProvenanceEvent.STATUS_KEY));
        assertEquals(ProvenanceStatus.FAILED, ended.manifestStatus());
        assertEquals("FAILED " + Optional.empty(), ended.attempt());
        assertEquals(Set.of(), ended.succeededSteps());
        assertTrue(ended.workerThread().orElseThrow().startsWith("cometgui-step-"));
    }

    /**
     * The same run, once with a {@code RuntimeException} and once with an {@code Error} thrown at
     * the same point with the same message, leaves the same record: the step states and every
     * step's path through them, which steps did their work, each step's events in the event log
     * (file digests and statuses included), {@code run.finished}, {@code provenance.json}'s file
     * and tool records and run status, {@code run.json}'s attempt and the steps it records as
     * succeeded, and the rerun preview a retry would get. The only differences are the failure
     * message, which for the Error says it was unexpected and names it, and the Error reaching the
     * thread's handler.
     */
    @ParameterizedTest
    @EnumSource(Scenario.class)
    void anErrorLeavesTheRecordARuntimeExceptionLeaves(Scenario scenario)
            throws IOException,
                    InterruptedException,
                    ReuseRefusedException,
                    ExecutionException,
                    TimeoutException {
        IllegalStateException exception = new IllegalStateException(WHY);
        AssertionError error = new AssertionError(WHY);
        Ended asException =
                run(Files.createDirectories(tmp.resolve("exception")), scenario, exception);
        Ended asError = run(Files.createDirectories(tmp.resolve("error")), scenario, error);

        assertEquals(scenario.end(), asException.result().states().get(scenario.step()));
        assertEquals(scenario.runState(), asException.result().runState());
        assertEquals(asException.comparable(), asError.comparable());

        String id = scenario.step().id();
        assertEquals(Map.of(scenario.step(), WHY), asException.result().failures());
        assertEquals(
                Map.of(
                        scenario.step(),
                        id + " failed with an unexpected error: java.lang.AssertionError: " + WHY),
                asError.result().failures());
        assertEquals(WHY, asException.messages().get(id));
        assertEquals(asError.result().failures().get(scenario.step()), asError.messages().get(id));
        assertNotEquals(asException.messages(), asError.messages());

        assertEquals(Optional.empty(), asException.workerThread(), "an exception is handled");
        assertTrue(asError.workerThread().orElseThrow().startsWith("cometgui-step-"));
    }

    /** Where a test's throwable is thrown. */
    enum Scenario {
        /** {@code merge-pin} writes the merged PIN and then throws. */
        WORK(EngineStep.MERGE_PIN, StepState.FAILED, RunState.FAILED),
        /** {@code validate-configuration}'s validation throws, before any step's work. */
        VALIDATION(EngineStep.VALIDATE_CONFIGURATION, StepState.FAILED, RunState.FAILED),
        /** {@code merge-pin} is running when the run is cancelled, and then throws. */
        CANCELLED_WORK(EngineStep.MERGE_PIN, StepState.CANCELLED, RunState.CANCELLED);

        private final EngineStep step;

        private final StepState end;

        private final RunState runState;

        Scenario(EngineStep step, StepState end, RunState runState) {
            this.step = step;
            this.end = end;
            this.runState = runState;
        }

        EngineStep step() {
            return step;
        }

        StepState end() {
            return end;
        }

        RunState runState() {
            return runState;
        }
    }

    /** Runs the standard plan with {@code thrown} thrown where the scenario says. */
    private Ended run(Path directory, Scenario scenario, Throwable thrown)
            throws IOException,
                    InterruptedException,
                    ReuseRefusedException,
                    ExecutionException,
                    TimeoutException {
        thrownHere.add(thrown);
        try (EngineFixture fixture = EngineFixture.create(directory, 2)) {
            Map<EngineStep, StepAction> actions = new EnumMap<>(fixture.standardActions());
            // As many threads per invocation as the fixture has cores: a bound of one, so the two
            // Comet invocations run, and are logged, in the same order in every run.
            actions.put(
                    EngineStep.RUN_COMET,
                    FakeStep.doing(
                            fixture.cometDeclaration(),
                            fixture.succeedingComet(EngineFixture.CORES)));
            CountDownLatch release = new CountDownLatch(1);
            FakeStep.Body raise =
                    context -> {
                        if (thrown instanceof IllegalStateException exception) {
                            throw exception;
                        }
                        if (thrown instanceof Error error) {
                            throw error;
                        }
                        throw new AssertionError(
                                "not an IllegalStateException or an Error: " + thrown);
                    };
            FakeStep.Body writeThenThrow =
                    context -> {
                        fixture.writingMergedPin().run(context);
                        if (scenario == Scenario.CANCELLED_WORK) {
                            assertTrue(release.await(RUN_BOUND.toSeconds(), TimeUnit.SECONDS));
                        }
                        raise.run(context);
                    };
            switch (scenario) {
                case VALIDATION ->
                        actions.put(
                                EngineStep.VALIDATE_CONFIGURATION,
                                new FakeStep(StepDeclaration.NOTHING, true, raise, context -> {}));
                case WORK, CANCELLED_WORK ->
                        actions.put(
                                EngineStep.MERGE_PIN,
                                FakeStep.doing(fixture.mergeDeclaration(), writeThenThrow));
            }
            RecordingListener listener = new RecordingListener();
            RunHandle handle = fixture.engine().start(fixture.request(actions), listener);
            if (scenario == Scenario.CANCELLED_WORK) {
                listener.when(EngineStep.MERGE_PIN, StepState.RUNNING)
                        .get(RUN_BOUND.toSeconds(), TimeUnit.SECONDS);
                handle.cancel();
                listener.when(EngineStep.MERGE_PIN, StepState.CANCEL_REQUESTED)
                        .get(RUN_BOUND.toSeconds(), TimeUnit.SECONDS);
                release.countDown();
            }
            RunResult result = awaitResult(handle);
            Optional<String> workerThread =
                    thrown instanceof Error
                            ? Optional.of(reachedTheHandler(thrown))
                            : Optional.ofNullable(escaped.get(thrown)).map(CompletableFuture::join);

            Map<EngineStep, List<StepState>> paths = new EnumMap<>(EngineStep.class);
            Map<EngineStep, Integer> executions = new EnumMap<>(EngineStep.class);
            Map<EngineStep, Integer> validations = new EnumMap<>(EngineStep.class);
            for (EngineStep step : EngineFixture.PLAN.steps()) {
                paths.put(step, listener.path(step));
                FakeStep fake = (FakeStep) actions.get(step);
                executions.put(step, fake.executions());
                validations.put(step, fake.validations());
            }

            String run = fixture.layout().root().toString();
            String root = fixture.root().toString();
            List<ProvenanceEvent> events = intactEvents(fixture.layout().eventLogFile());
            Map<String, List<String>> stages = new TreeMap<>();
            Map<String, List<String>> byStep = new TreeMap<>();
            Map<String, String> messages = new TreeMap<>();
            for (EngineStep step : EngineFixture.PLAN.steps()) {
                stages.put(step.id(), stageEvents(events, step.id()));
                if (stages.get(step.id()).stream().anyMatch(e -> e.startsWith("stage.finished"))) {
                    String message =
                            finishedEvent(events, step.id())
                                    .payload()
                                    .get(ProvenanceEvent.MESSAGE_KEY);
                    if (message != null) {
                        messages.put(step.id(), message);
                    }
                }
            }
            Map<String, String> runFinished = Map.of();
            for (ProvenanceEvent event : events) {
                Map<String, String> payload = new TreeMap<>(event.payload());
                payload.remove(ProvenanceEvent.MESSAGE_KEY);
                payload.remove(ProvenanceEvent.RUN_ID_KEY);
                payload.replaceAll(
                        (key, value) -> value.replace(run, "<run>").replace(root, "<root>"));
                String owner =
                        payload.getOrDefault(
                                "step", payload.getOrDefault(ProvenanceEvent.STAGE_KEY, "run"));
                byStep.computeIfAbsent(owner, key -> new ArrayList<>())
                        .add(event.type().wireName() + " " + payload);
                if ("run.finished".equals(event.type().wireName())) {
                    runFinished = payload;
                }
            }

            ProvenanceManifest manifest =
                    ManifestReader.readFrom(fixture.layout().provenanceJsonFile());
            List<String> files = new ArrayList<>();
            for (FileRecord file : manifest.files()) {
                files.add(
                        file.direction().wireName()
                                + " "
                                + file.role()
                                + " "
                                + where(file.path(), fixture)
                                + " "
                                + file.sizeBytes()
                                + " "
                                + file.hashes().sha256()
                                + " "
                                + file.status().wireName());
            }
            List<String> tools = new ArrayList<>();
            for (ToolRecord tool : manifest.tools()) {
                tools.add(
                        tool.stageId().orElse("?")
                                + " "
                                + tool.execution().status().wireName()
                                + " "
                                + tool.execution().exitCode());
            }
            List<RunAttempt> attempts = fixture.store().read(fixture.layout()).attempts();
            assertEquals(1, attempts.size());
            RunAttempt attempt = attempts.get(0);

            RerunPreview retry =
                    fixture.engine()
                            .checkReuse(fixture.request(fixture.standardActions()))
                            .preview();
            Map<String, String> preview = new LinkedHashMap<>();
            preview.put("executed", retry.executed().toString());
            preview.put("reused", retry.reused().toString());
            preview.put("reExecuted", retry.reExecuted().toString());

            return new Ended(
                    result,
                    paths,
                    executions,
                    validations,
                    stages,
                    byStep,
                    messages,
                    runFinished,
                    manifest.run().status(),
                    files,
                    tools,
                    Files.exists(fixture.layout().provenanceRstFile()),
                    attempt.outcome() + " " + attempt.reason(),
                    attempt.succeededSteps().keySet(),
                    preview,
                    workerThread);
        }
    }

    /** Waits, within the run bound, for the throwable to reach the uncaught-exception handler. */
    private String reachedTheHandler(Throwable thrown)
            throws InterruptedException, ExecutionException {
        try {
            return arrival(thrown).get(RUN_BOUND.toSeconds(), TimeUnit.SECONDS);
        } catch (TimeoutException never) {
            throw new AssertionError(
                    thrown
                            + " did not reach a worker thread's uncaught-exception handler within "
                            + RUN_BOUND
                            + ": the engine swallowed it",
                    never);
        }
    }

    private CompletableFuture<String> arrival(Throwable thrown) {
        return escaped.computeIfAbsent(thrown, key -> new CompletableFuture<>());
    }

    private static String where(Path path, EngineFixture fixture) {
        Path run = fixture.layout().root();
        if (path.startsWith(run)) {
            return "run:" + run.relativize(path).toString().replace('\\', '/');
        }
        return "root:" + fixture.root().relativize(path).toString().replace('\\', '/');
    }

    /**
     * What one run recorded.
     *
     * @param messages each step's {@code stage.finished} message, by step id
     * @param byStep every event, grouped by the step it belongs to ({@code run} for the run's own),
     *     in log order within a step, its payload without the message and run id and with the run
     *     directory and the fixture's root replaced: steps that run side by side interleave
     *     differently from run to run, a step's own events never do
     * @param workerThread the thread whose uncaught-exception handler received the throwable, if
     *     one did
     */
    private record Ended(
            RunResult result,
            Map<EngineStep, List<StepState>> paths,
            Map<EngineStep, Integer> executions,
            Map<EngineStep, Integer> validations,
            Map<String, List<String>> stageEvents,
            Map<String, List<String>> byStep,
            Map<String, String> messages,
            Map<String, String> runFinished,
            ProvenanceStatus manifestStatus,
            List<String> files,
            List<String> tools,
            boolean reportWritten,
            String attempt,
            Set<String> succeededSteps,
            Map<String, String> preview,
            Optional<String> workerThread) {

        /** Everything but the failure message and where the throwable went. */
        List<Object> comparable() {
            return List.of(
                    result.outcome(),
                    result.runState(),
                    result.states(),
                    result.failures().keySet(),
                    result.finalisationErrors(),
                    result.listenerFailures(),
                    result.provenanceFailure(),
                    paths,
                    executions,
                    validations,
                    byStep,
                    messages.keySet(),
                    runFinished,
                    manifestStatus,
                    files,
                    tools,
                    reportWritten,
                    attempt,
                    succeededSteps,
                    preview);
        }
    }
}
