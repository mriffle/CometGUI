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

package org.cometgui.install.probe;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.cometgui.domain.ports.ProcessListener;
import org.cometgui.domain.ports.ProcessRunner;
import org.cometgui.domain.ports.RunningProcess;
import org.cometgui.domain.ports.ToolCommand;
import org.cometgui.domain.tools.Rosetta2Detector;
import org.cometgui.domain.tools.Rosetta2Status;

/**
 * The real {@link Rosetta2Detector}: asks this Mac whether Rosetta 2 is installed by running {@link
 * Rosetta2Status#CHECK_COMMAND} ({@code D-004}).
 *
 * <p>Apple's {@code arch} runs the {@code x86_64} slice of Apple's universal {@code /usr/bin/true};
 * on Apple silicon only Rosetta 2 can run it. {@link Rosetta2Status#fromCheck} reads the answer and
 * cites the documentation. This class adds the two answers that come from the process rather than
 * from what it printed, and both are {@link Rosetta2Status#UNDETERMINED}, never {@link
 * Rosetta2Status#PRESENT}:
 *
 * <ul>
 *   <li>the command could not be started -- no {@code /usr/bin/arch}, a sandbox that refuses it;
 *   <li>it did not finish within the timeout, in which case it is cancelled.
 * </ul>
 *
 * <p>It runs through the process service like every other process in the product ({@code
 * R-PROC-02}), with a constructed, empty environment -- both paths are absolute -- in {@code
 * /usr/bin}. It is cheap: one short-lived process, which the macOS arm64 release runner finishes
 * well inside a second. It is never run off Apple silicon, because {@link
 * org.cometgui.domain.tools.Rosetta2Requirement} does not ask it there.
 */
public final class Rosetta2Probe implements Rosetta2Detector {

    /** Where the check runs: the directory of Apple's {@code arch} itself, {@code /usr/bin}. */
    static final Path WORKING_DIRECTORY =
            Objects.requireNonNull(Path.of(Rosetta2Status.CHECK_COMMAND.get(0)).getParent());

    private final ProcessRunner processes;

    private final Duration timeout;

    /**
     * Creates the detector.
     *
     * @param processes the process service
     * @param timeout how long the check may take before it is cancelled and reported as {@link
     *     Rosetta2Status#UNDETERMINED}; must be positive
     * @throws NullPointerException if either argument is {@code null}
     * @throws IllegalArgumentException if {@code timeout} is not positive
     */
    public Rosetta2Probe(ProcessRunner processes, Duration timeout) {
        this.processes = Objects.requireNonNull(processes, "processes");
        this.timeout = Objects.requireNonNull(timeout, "timeout");
        if (timeout.isNegative() || timeout.isZero()) {
            throw new IllegalArgumentException("timeout must be positive, but was: " + timeout);
        }
    }

    @Override
    public Rosetta2Status detect() {
        Collector collector = new Collector();
        RunningProcess process;
        try {
            process =
                    processes.start(
                            new ToolCommand(
                                    Rosetta2Status.CHECK_COMMAND, WORKING_DIRECTORY, Map.of()),
                            collector);
        } catch (IOException notStarted) {
            return Rosetta2Status.UNDETERMINED;
        }
        if (!collector.awaitExit(timeout)) {
            process.requestCancellation();
            return Rosetta2Status.UNDETERMINED;
        }
        return Rosetta2Status.fromCheck(collector.exitCode(), collector.lines());
    }

    /** Collects both streams, in arrival order, and the exit code. */
    private static final class Collector implements ProcessListener {

        private final List<String> lines = Collections.synchronizedList(new ArrayList<>());
        private final AtomicInteger exitCode = new AtomicInteger();
        private final CountDownLatch finished = new CountDownLatch(1);

        @Override
        public void onStandardOutput(String line) {
            lines.add(line);
        }

        @Override
        public void onStandardError(String line) {
            lines.add(line);
        }

        @Override
        public void onExit(int code) {
            exitCode.set(code);
            finished.countDown();
        }

        boolean awaitExit(Duration limit) {
            try {
                return finished.await(limit.toMillis(), TimeUnit.MILLISECONDS);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        List<String> lines() {
            synchronized (lines) {
                return List.copyOf(lines);
            }
        }

        int exitCode() {
            return exitCode.get();
        }
    }
}
