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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.cometgui.domain.log.LogMessage;
import org.cometgui.domain.ports.ProcessListener;
import org.cometgui.domain.ports.ProcessRunner;
import org.cometgui.domain.ports.ToolCommand;
import org.cometgui.domain.project.ProjectId;
import org.cometgui.domain.project.ProjectLayout;
import org.cometgui.domain.run.RunId;
import org.cometgui.domain.secrets.SecretRedactor;
import org.cometgui.domain.tools.Rosetta2Requirement;
import org.cometgui.provenance.hashing.CachingHashService;
import org.cometgui.provenance.hashing.StreamingHashService;
import org.cometgui.provenance.manifest.ApplicationRecord;
import org.cometgui.tools.comet.CometPepXmlRepair;
import org.cometgui.tools.percolator.PoutCommandLineRepair;
import org.cometgui.tools.process.ProcessService;
import org.cometgui.tools.process.RunMessageSink;
import org.cometgui.tools.process.StartedProcess;
import org.cometgui.workflow.engine.EngineServices;
import org.cometgui.workflow.engine.ReuseRefusedException;
import org.cometgui.workflow.engine.RunHandle;
import org.cometgui.workflow.engine.RunResult;
import org.cometgui.workflow.engine.StepStateListener;
import org.cometgui.workflow.engine.StepTransition;
import org.cometgui.workflow.engine.WorkflowEngine;
import org.cometgui.workflow.storage.ProjectLock;
import org.cometgui.workflow.storage.ProjectStore;
import org.cometgui.workflow.storage.RunStore;

/**
 * A real project, wired as the application wires it: the real process service behind a counting
 * decorator, the one caching hasher shared by the workflow and the engine, a console sink that
 * keeps every line, and the engine. One per test class.
 */
final class RealProject implements AutoCloseable {

    /** How long any one real run may take before the test fails. A bound, never a delay. */
    static final Duration RUN_BOUND = Duration.ofMinutes(5);

    /** The processors the engine divides among invocations in these tests. */
    static final int CORES = 8;

    /** The cap on concurrent invocations in these tests (P8-6: at most 2). */
    static final int CAP = 2;

    /** How long {@link #close} waits for a tool it stopped to be gone. A bound, never a delay. */
    private static final Duration STOP_BOUND = Duration.ofSeconds(30);

    private final ProjectLayout project;

    private final ProjectLock lock;

    private final RunStore store;

    private final CachingHashService hashes;

    private final CountingRunner runner;

    private final LineSink sink;

    private final CometWorkflow workflow;

    private final WorkflowEngine engine;

    private RealProject(
            ProjectLayout project,
            ProjectLock lock,
            RunStore store,
            CachingHashService hashes,
            CountingRunner runner,
            LineSink sink,
            Clock engineClock,
            Rosetta2Requirement rosetta2,
            PoutCommandLineRepair repair,
            CometPepXmlRepair pepXmlRepair) {
        this.project = project;
        this.lock = lock;
        this.store = store;
        this.hashes = hashes;
        this.runner = runner;
        this.sink = sink;
        this.workflow =
                pepXmlRepair != null
                        ? new CometWorkflow(
                                hashes,
                                RealComet.BUILD,
                                PreRunChecks.onWindows(),
                                CometWorkflow.rosetta2NotChecked(),
                                repair != null ? repair : PoutCommandLineRepair.forThisJvm(),
                                pepXmlRepair)
                        : repair != null
                                ? new CometWorkflow(
                                        hashes,
                                        RealComet.BUILD,
                                        PreRunChecks.onWindows(),
                                        CometWorkflow.rosetta2NotChecked(),
                                        repair)
                                : rosetta2 == null
                                        ? new CometWorkflow(hashes, RealComet.BUILD)
                                        : new CometWorkflow(hashes, RealComet.BUILD, rosetta2);
        this.engine =
                new WorkflowEngine(
                        new EngineServices(
                                runner,
                                engineClock,
                                SecretRedactor.patternsOnly(),
                                sink,
                                hashes,
                                CORES,
                                CAP));
    }

    /**
     * Creates a project directory, its {@code project.json} and {@code runs/}, and locks it.
     *
     * @param root the project directory, which must not hold a project yet
     * @return the project
     */
    static RealProject create(Path root) throws IOException {
        return create(root, Clock.systemUTC());
    }

    /**
     * A new project whose engine reads the time from the given clock -- a {@link SealTrigger}, to
     * act on a run between its last step and its seal.
     *
     * @param root the project's directory, which must not yet be a project
     * @param engineClock the engine's clock
     * @return the project, locked
     * @throws IOException if it cannot be created
     */
    static RealProject create(Path root, Clock engineClock) throws IOException {
        return create(root, engineClock, null);
    }

    /**
     * A new project whose workflow makes {@code D-004}'s Rosetta 2 check with the given rule, as
     * the application composes it.
     *
     * @param root the project's directory, which must not yet be a project
     * @param rosetta2 the rule
     * @return the project, locked
     * @throws IOException if it cannot be created
     */
    static RealProject create(Path root, Rosetta2Requirement rosetta2) throws IOException {
        return create(
                root, Clock.systemUTC(), java.util.Objects.requireNonNull(rosetta2), null, null);
    }

    /**
     * Creates a project whose workflow applies this pout XML repair: a Windows host in a given code
     * page, on this POSIX host (Phase 16 unit 10e). Everything else is this host's.
     *
     * @param root the project directory, which must not hold a project yet
     * @param repair the rule run-percolator applies
     * @return the project
     */
    static RealProject create(Path root, PoutCommandLineRepair repair) throws IOException {
        return create(
                root, Clock.systemUTC(), null, java.util.Objects.requireNonNull(repair), null);
    }

    /**
     * Creates a project whose workflow applies this pepXML repair: a Windows host in a given code
     * page, on this POSIX host (Phase 16 unit 10h). Everything else is this host's.
     *
     * @param root the project directory, which must not hold a project yet
     * @param pepXmlRepair the rule run-comet applies
     * @return the project
     */
    static RealProject create(Path root, CometPepXmlRepair pepXmlRepair) throws IOException {
        return create(
                root,
                Clock.systemUTC(),
                null,
                null,
                java.util.Objects.requireNonNull(pepXmlRepair));
    }

    private static RealProject create(Path root, Clock engineClock, Rosetta2Requirement rosetta2)
            throws IOException {
        return create(root, engineClock, rosetta2, null, null);
    }

    private static RealProject create(
            Path root,
            Clock engineClock,
            Rosetta2Requirement rosetta2,
            PoutCommandLineRepair repair,
            CometPepXmlRepair pepXmlRepair)
            throws IOException {
        Clock clock = Clock.systemUTC();
        ProjectLayout project = new ProjectLayout(root);
        new ProjectStore(clock).create(project, new ProjectId("project-real"));
        ProjectLock lock = ProjectLock.acquire(project, clock);
        AtomicInteger next = new AtomicInteger();
        RunStore store =
                new RunStore(
                        project,
                        clock,
                        () ->
                                new RunId(
                                        String.format(
                                                Locale.ROOT, "run-%04d", next.incrementAndGet())));
        return new RealProject(
                project,
                lock,
                store,
                new CachingHashService(new StreamingHashService()),
                new CountingRunner(new ProcessService(clock)),
                new LineSink(),
                engineClock,
                rosetta2,
                repair,
                pepXmlRepair);
    }

    /**
     * Opens a project that already exists and locks it -- taking over a stale lock if the process
     * that held it has died ({@link ProjectLock#recovered()}) -- with run identifiers {@code
     * <prefix>-0001}, {@code <prefix>-0002} and so on.
     *
     * @param root the project directory
     * @param runPrefix what this session's run identifiers begin with
     * @return the project
     */
    static RealProject open(Path root, String runPrefix) throws IOException {
        Clock clock = Clock.systemUTC();
        ProjectLayout project = new ProjectLayout(root);
        ProjectStore.read(project);
        ProjectLock lock = ProjectLock.acquire(project, clock);
        AtomicInteger next = new AtomicInteger();
        RunStore store =
                new RunStore(
                        project,
                        clock,
                        () ->
                                new RunId(
                                        String.format(
                                                Locale.ROOT,
                                                "%s-%04d",
                                                runPrefix,
                                                next.incrementAndGet())));
        return new RealProject(
                project,
                lock,
                store,
                new CachingHashService(new StreamingHashService()),
                new CountingRunner(new ProcessService(clock)),
                new LineSink(),
                clock,
                null,
                null,
                null);
    }

    ProjectLayout project() {
        return project;
    }

    ProjectLock lock() {
        return lock;
    }

    RunStore store() {
        return store;
    }

    CachingHashService hashes() {
        return hashes;
    }

    CountingRunner runner() {
        return runner;
    }

    LineSink sink() {
        return sink;
    }

    CometWorkflow workflow() {
        return workflow;
    }

    WorkflowEngine engine() {
        return engine;
    }

    static ApplicationRecord application() {
        return ApplicationRecord.capture("0.1.0-test", "real-comet-tests");
    }

    PreparedRun prepare(SearchRequest request) throws IOException, RunBlockedException {
        return workflow.prepare(store, lock, request, application());
    }

    /** Starts an attempt and waits, within {@link #RUN_BOUND}, for it to finish. */
    RunResult run(PreparedRun run, StepStateListener listener)
            throws IOException, ReuseRefusedException, InterruptedException {
        RunHandle handle = workflow.start(engine, run, listener);
        return handle.await(RUN_BOUND)
                .orElseThrow(
                        () -> {
                            handle.cancel();
                            return new AssertionError("the run did not finish within " + RUN_BOUND);
                        });
    }

    RunResult run(PreparedRun run) throws IOException, ReuseRefusedException, InterruptedException {
        return run(run, StepStateListener.NONE);
    }

    /** The run directories of the project, by name. */
    List<String> runDirectories() throws IOException {
        try (Stream<Path> listed = Files.list(project.runsDirectory())) {
            return listed.map(path -> String.valueOf(path.getFileName())).sorted().toList();
        }
    }

    /**
     * Releases the project's lock -- and first stops any tool this project launched that is still
     * running, then fails naming it. A test that fails before it ends its run (an assertion before
     * the cancel, say) must not leave the run going: the stand-in Percolator would keep its run's
     * engine threads alive for {@value StandInTools#CHILD_SECONDS} seconds, and a later test in the
     * same JVM that checks the engine's threads end with their run went red for it (unit 7d round
     * 4, run 46536764436). Stopped here, the leak is red in the test that made it, beside its own
     * first failure, and in no other.
     */
    @Override
    public void close() throws IOException {
        List<String> stillRunning = new ArrayList<>();
        try {
            for (Launch launch : runner.launches()) {
                ProcessHandle tool = ProcessHandle.of(launch.process().pid()).orElse(null);
                if (launch.process().isAlive() && tool != null) {
                    stillRunning.add(launch.command().argv().get(0) + " (pid " + tool.pid() + ")");
                    tool.descendants().forEach(ProcessHandle::destroyForcibly);
                    tool.destroyForcibly();
                    try {
                        tool.onExit().get(STOP_BOUND.toSeconds(), TimeUnit.SECONDS);
                    } catch (ExecutionException | TimeoutException notEnded) {
                        stillRunning.add("which did not end within " + STOP_BOUND);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        stillRunning.add("which was not waited for: interrupted");
                    }
                }
            }
        } finally {
            lock.close();
        }
        if (!stillRunning.isEmpty()) {
            throw new AssertionError(
                    "the project closed with a tool it launched still running, so its run had not"
                            + " ended; stopped: "
                            + stillRunning);
        }
    }

    /**
     * The real process service, with every launch recorded: what a test counts to prove that no
     * Comet process started, and holds to learn a running Comet's pid.
     */
    static final class CountingRunner implements ProcessRunner {

        private final ProcessService delegate;

        private final List<Launch> launches = new ArrayList<>();

        CountingRunner(ProcessService delegate) {
            this.delegate = delegate;
        }

        /**
         * Starts the tool and records the launch <strong>before any of its output is delivered
         * </strong>. A test that waits for a line the tool prints and then reads {@link
         * #launchesOf} must find the launch there; without the latch the line could arrive first
         * (unit 7d round 4: the stand-in Percolator prints its pid at once, and on a 4-core runner
         * {@code PercolatorCancellationTest} read an empty list -- "Multiple Failures (2
         * failures)").
         */
        @Override
        public StartedProcess start(ToolCommand command, ProcessListener listener)
                throws IOException {
            CountDownLatch recorded = new CountDownLatch(1);
            try {
                StartedProcess started =
                        delegate.start(command, new AfterRecording(listener, recorded));
                synchronized (launches) {
                    launches.add(new Launch(command, started));
                }
                return started;
            } finally {
                recorded.countDown();
            }
        }

        List<Launch> launches() {
            synchronized (launches) {
                return List.copyOf(launches);
            }
        }

        /** The launches of one executable. */
        List<Launch> launchesOf(Path executable) {
            List<Launch> of = new ArrayList<>();
            for (Launch launch : launches()) {
                if (launch.command().argv().get(0).equals(executable.toString())) {
                    of.add(launch);
                }
            }
            return of;
        }
    }

    /** Hands a tool's output on only once its launch has been recorded (or failed to start). */
    private record AfterRecording(ProcessListener listener, CountDownLatch recorded)
            implements ProcessListener {

        @Override
        public void onStandardOutput(String line) {
            awaitRecorded();
            listener.onStandardOutput(line);
        }

        @Override
        public void onStandardError(String line) {
            awaitRecorded();
            listener.onStandardError(line);
        }

        @Override
        public void onExit(int exitCode) {
            awaitRecorded();
            listener.onExit(exitCode);
        }

        private void awaitRecorded() {
            boolean interrupted = false;
            while (true) {
                try {
                    recorded.await();
                    break;
                } catch (InterruptedException again) {
                    interrupted = true;
                }
            }
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * One recorded launch.
     *
     * @param command what was launched
     * @param process the started process
     */
    record Launch(ToolCommand command, StartedProcess process) {}

    /** The console stand-in: keeps every line and completes futures when a wanted line arrives. */
    static final class LineSink implements RunMessageSink {

        private final Object lock = new Object();

        private final List<LogMessage> messages = new ArrayList<>();

        private final List<Waiter> waiters = new ArrayList<>();

        @Override
        public void append(LogMessage message) {
            synchronized (lock) {
                messages.add(message);
                for (Waiter waiter : waiters) {
                    if (waiter.wanted().test(message.text())) {
                        waiter.seen().complete(message.text());
                    }
                }
            }
        }

        /** Every line received so far, in order. */
        List<LogMessage> messages() {
            synchronized (lock) {
                return List.copyOf(messages);
            }
        }

        /** A future completed by the first line, already received or not, matching a predicate. */
        CompletableFuture<String> when(Predicate<String> wanted) {
            CompletableFuture<String> seen = new CompletableFuture<>();
            synchronized (lock) {
                for (LogMessage message : messages) {
                    if (wanted.test(message.text())) {
                        seen.complete(message.text());
                    }
                }
                waiters.add(new Waiter(wanted, seen));
            }
            return seen;
        }

        private record Waiter(Predicate<String> wanted, CompletableFuture<String> seen) {}
    }

    /** Keeps every transition, in order. */
    static final class Transitions implements StepStateListener {

        private final List<StepTransition> seen = new ArrayList<>();

        @Override
        public void onTransition(StepTransition transition) {
            synchronized (seen) {
                seen.add(transition);
            }
        }

        List<StepTransition> all() {
            synchronized (seen) {
                return List.copyOf(seen);
            }
        }
    }
}
