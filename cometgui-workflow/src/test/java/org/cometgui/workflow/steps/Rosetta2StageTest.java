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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.cometgui.domain.run.AttemptOutcome;
import org.cometgui.domain.run.IndexMode;
import org.cometgui.domain.tools.HostPlatform;
import org.cometgui.domain.tools.Rosetta2Detector;
import org.cometgui.domain.tools.Rosetta2Requirement;
import org.cometgui.domain.tools.Rosetta2Status;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.params.comet.model.DecoySource;
import org.cometgui.params.comet.model.ValueOrigin;
import org.cometgui.params.percolator.PercolatorSettings;
import org.cometgui.tools.percolator.SyntheticPin;
import org.cometgui.workflow.engine.DeclaredFile;
import org.cometgui.workflow.engine.ReuseRefusedException;
import org.cometgui.workflow.engine.RunRequest;
import org.cometgui.workflow.engine.RunResult;
import org.cometgui.workflow.engine.StepAction;
import org.cometgui.workflow.engine.StepContext;
import org.cometgui.workflow.engine.StepDeclaration;
import org.cometgui.workflow.engine.StepStateListener;
import org.cometgui.workflow.state.EngineStep;
import org.cometgui.workflow.state.StepState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * {@code D-004} before the Percolator stage: on Apple silicon an x86-64 Percolator does not start
 * without a confirmed Rosetta 2, and the run says why in the words the Tool Manager uses.
 *
 * <p>The Percolator is {@link FakePercolator}'s shell script with the real Percolator 3.07.1 macOS
 * binary's first eight bytes ({@code cf fa ed fe 07 00 00 01}) put on a line of their own in front
 * of it: the Mach-O header {@link Rosetta2Requirement} reads says x86-64, and on Linux the JVM's
 * launcher, given a file the kernel will not execute, runs it through {@code /bin/sh}, which
 * reports the first line as a command not found and then runs the script. So the same file is a
 * translated build to the check and a working stand-in to the engine. Linux only for that reason:
 * on a Mac the kernel would try to run the header.
 *
 * <p>The Rosetta 2 answers are injected, in order; the host is chosen per test. A run asks three
 * times: the pre-run check ({@code prepare}, and the Run section's readiness), the run's own {@code
 * validate-configuration}, which repeats that check, and {@code resolve-percolator}, immediately
 * before {@code run-percolator}.
 */
@EnabledOnOs(
        value = OS.LINUX,
        disabledReason =
                "the stand-in is a shell script behind a Mach-O header, which only Linux runs"
                        + " through /bin/sh")
class Rosetta2StageTest {

    private static final HostPlatform APPLE_SILICON = HostPlatform.fromId("macos-aarch64");

    private static final byte[] X86_64_HEADER = {
        (byte) 0xcf, (byte) 0xfa, (byte) 0xed, (byte) 0xfe, 0x07, 0x00, 0x00, 0x01
    };

    private static final byte[] ARM64_HEADER = {
        (byte) 0xcf, (byte) 0xfa, (byte) 0xed, (byte) 0xfe, 0x0c, 0x00, 0x00, 0x01
    };

    /** Answers from a script, in order, and counts the questions. */
    private static final class Scripted implements Rosetta2Detector {

        private final Deque<Rosetta2Status> answers;
        private final AtomicInteger asked = new AtomicInteger();

        Scripted(Rosetta2Status... answers) {
            this.answers = new ArrayDeque<>(List.of(answers));
        }

        @Override
        public Rosetta2Status detect() {
            asked.incrementAndGet();
            Rosetta2Status next = answers.pollFirst();
            if (next == null) {
                throw new AssertionError("the Rosetta 2 check was asked more often than scripted");
            }
            return next;
        }
    }

    /** Stands in for a Comet step. */
    private record Nothing() implements StepAction {

        @Override
        public StepDeclaration declaration() {
            return StepDeclaration.NOTHING;
        }

        @Override
        public void execute(StepContext context) {}
    }

    /** Stands in for {@code merge-pin}. */
    private record WriteMergedPin(Path merged, String text) implements StepAction {

        @Override
        public StepDeclaration declaration() {
            return new StepDeclaration(
                    List.of(DeclaredFile.output(RunDeclarations.MERGED_PIN, merged)), List.of());
        }

        @Override
        public void execute(StepContext context) throws IOException {
            Files.writeString(merged, text, StandardCharsets.US_ASCII);
        }
    }

    @TempDir private Path directory;

    private FakeSearch search;

    private Path percolator;

    private Path staged(byte[] header) throws IOException {
        search = FakeSearch.create(directory);
        percolator =
                FakePercolator.write(
                        search.root().resolve("bin/percolator"), FakePercolator.Behaviour.normal());
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bytes.write(header);
        bytes.write('\n');
        bytes.write(Files.readAllBytes(percolator));
        Files.write(percolator, bytes.toByteArray());
        return percolator;
    }

    private SearchRequest request() throws IOException {
        ToolOffer offer =
                FakePercolator.offer(
                        percolator, "3.07.1", ToolOrigin.MANAGED, FakePercolator.EVERY, List.of());
        PercolatorChoice choice =
                FakePercolator.choice(
                        offer, List.of(offer), Set.of(), PercolatorSettings.defaults());
        return new SearchRequest(
                search.model(DecoySource.COMET_INTERNAL_CONCATENATED)
                        .withText(
                                "decoy_prefix",
                                SyntheticPin.DECOY_PROTEIN_PREFIX,
                                ValueOrigin.USER),
                search.spectra(),
                search.selection(),
                IndexMode.NONE,
                Optional.of(choice));
    }

    private static RunResult run(RealProject project, PreparedRun prepared)
            throws IOException, InterruptedException, ReuseRefusedException {
        Map<EngineStep, StepAction> actions = new EnumMap<>(prepared.actions());
        actions.put(EngineStep.RUN_COMET, new Nothing());
        actions.put(EngineStep.VALIDATE_COMET_OUTPUTS, new Nothing());
        actions.put(
                EngineStep.MERGE_PIN,
                new WriteMergedPin(
                        prepared.layout().mergedPinFile(),
                        SyntheticPin.of(64, SyntheticPin.PROBE_SEED)));
        RunRequest request =
                new RunRequest(
                        project.store(),
                        project.lock(),
                        prepared.layout(),
                        prepared.plan(),
                        prepared.inputs(),
                        Set.of(),
                        actions,
                        RealProject.application(),
                        prepared.settings());
        return project.engine()
                .start(request, StepStateListener.NONE)
                .await(RealProject.RUN_BOUND)
                .orElseThrow();
    }

    private RealProject project(HostPlatform host, Rosetta2Detector detector) throws IOException {
        return RealProject.create(search.project(), new Rosetta2Requirement(host, detector));
    }

    @Test
    @DisplayName("PRESENT on Apple silicon: the stage starts and the run succeeds, as today")
    void presentRunsAsToday()
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        staged(X86_64_HEADER);
        Scripted present =
                new Scripted(
                        Rosetta2Status.PRESENT, Rosetta2Status.PRESENT, Rosetta2Status.PRESENT);
        try (RealProject project = project(APPLE_SILICON, present)) {
            PreparedRun prepared = project.prepare(request());
            RunResult result = run(project, prepared);

            assertAll(
                    () -> assertEquals(AttemptOutcome.SUCCEEDED, result.outcome()),
                    () ->
                            assertEquals(
                                    StepState.SUCCEEDED,
                                    result.states().get(EngineStep.RESOLVE_PERCOLATOR)),
                    () -> assertEquals(1, project.runner().launchesOf(percolator).size()),
                    () ->
                            assertEquals(
                                    3,
                                    present.asked.get(),
                                    "asked at the pre-run check, again when the run's"
                                            + " validate-configuration step repeats it, and again"
                                            + " immediately before the stage"));
        }
    }

    @Test
    @DisplayName("ABSENT on Apple silicon: the run does not start, and says why in the words")
    void absentBlocksTheRun() throws IOException {
        staged(X86_64_HEADER);
        try (RealProject project = project(APPLE_SILICON, new Scripted(Rosetta2Status.ABSENT))) {
            RunBlockedException blocked =
                    assertThrows(RunBlockedException.class, () -> project.prepare(request()));

            assertAll(
                    () ->
                            assertEquals(
                                    "the run cannot start:\n- the Percolator stage cannot start:"
                                            + " Percolator 3.07.1 is built for Intel (x86-64) Macs,"
                                            + " so on this Mac with Apple silicon it runs only"
                                            + " under Apple's Rosetta 2, and Rosetta 2 is not"
                                            + " installed."
                                            + " To install Rosetta 2, open Terminal and run:"
                                            + " softwareupdate --install-rosetta (it may ask you to"
                                            + " agree to Apple's licence and for your password).",
                                    blocked.getMessage()),
                    () -> assertEquals(List.of(), project.runner().launches()),
                    () -> assertEquals(List.of(), project.runDirectories()));
        }
    }

    @Test
    @DisplayName("COULD NOT TELL on Apple silicon: the run does not start, and says so")
    void undeterminedBlocksTheRun() throws IOException {
        staged(X86_64_HEADER);
        try (RealProject project =
                project(APPLE_SILICON, new Scripted(Rosetta2Status.UNDETERMINED))) {
            RunBlockedException blocked =
                    assertThrows(RunBlockedException.class, () -> project.prepare(request()));

            assertEquals(
                    "the run cannot start:\n- the Percolator stage cannot start: "
                            + Rosetta2Requirement.explanation(
                                    "Percolator 3.07.1", Rosetta2Status.UNDETERMINED),
                    blocked.getMessage());
        }
    }

    @Test
    @DisplayName("the Run section's readiness carries the same words")
    void readinessCarriesTheWords() throws IOException {
        staged(X86_64_HEADER);
        try (RealProject project = project(APPLE_SILICON, new Scripted(Rosetta2Status.ABSENT))) {
            PreRunReport report = project.workflow().check(project.project(), request());

            assertAll(
                    () -> assertTrue(report.blocked()),
                    () ->
                            assertTrue(
                                    report.problems()
                                            .contains(
                                                    "the Percolator stage cannot start: "
                                                            + Rosetta2Requirement.explanation(
                                                                    "Percolator 3.07.1",
                                                                    Rosetta2Status.ABSENT)),
                                    report.problems()::toString));
        }
    }

    @Test
    @DisplayName(
            "Rosetta 2 gone between the pre-run check and the stage: resolve-percolator refuses,"
                    + " and Percolator is never launched")
    void theStageChecksAgain()
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        staged(X86_64_HEADER);
        Scripted removed =
                new Scripted(Rosetta2Status.PRESENT, Rosetta2Status.PRESENT, Rosetta2Status.ABSENT);
        try (RealProject project = project(APPLE_SILICON, removed)) {
            PreparedRun prepared = project.prepare(request());
            RunResult result = run(project, prepared);

            assertAll(
                    () -> assertEquals(AttemptOutcome.FAILED, result.outcome()),
                    () ->
                            assertEquals(
                                    StepState.FAILED,
                                    result.states().get(EngineStep.RESOLVE_PERCOLATOR)),
                    () ->
                            assertEquals(
                                    "the Percolator stage cannot start: "
                                            + Rosetta2Requirement.explanation(
                                                    "Percolator 3.07.1", Rosetta2Status.ABSENT),
                                    result.failures().get(EngineStep.RESOLVE_PERCOLATOR)),
                    () ->
                            assertEquals(
                                    StepState.NOT_STARTED,
                                    result.states().get(EngineStep.RUN_PERCOLATOR)),
                    () -> assertEquals(List.of(), project.runner().launchesOf(percolator)));
        }
    }

    @Test
    @DisplayName("COULD NOT TELL at the stage: refused the same way, with its own words")
    void theStageRefusesUndetermined()
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        staged(X86_64_HEADER);
        Scripted unsure =
                new Scripted(
                        Rosetta2Status.PRESENT,
                        Rosetta2Status.PRESENT,
                        Rosetta2Status.UNDETERMINED);
        try (RealProject project = project(APPLE_SILICON, unsure)) {
            RunResult result = run(project, project.prepare(request()));

            assertAll(
                    () ->
                            assertEquals(
                                    "the Percolator stage cannot start: "
                                            + Rosetta2Requirement.explanation(
                                                    "Percolator 3.07.1",
                                                    Rosetta2Status.UNDETERMINED),
                                    result.failures().get(EngineStep.RESOLVE_PERCOLATOR)),
                    () -> assertEquals(List.of(), project.runner().launchesOf(percolator)));
        }
    }

    @Test
    @DisplayName(
            "the compatible rerun's check, shared with the search's: ABSENT refused in the words,"
                    + " PRESENT not")
    void theRerunCheckIsTheSame() throws IOException {
        staged(X86_64_HEADER);
        try (RealProject project = project(APPLE_SILICON, new Scripted())) {
            PercolatorChoice choice = request().percolator().orElseThrow();

            assertAll(
                    () ->
                            assertEquals(
                                    List.of(
                                            "the Percolator stage cannot start: "
                                                    + Rosetta2Requirement.explanation(
                                                            "Percolator 3.07.1",
                                                            Rosetta2Status.ABSENT)),
                                    PreRunChecks.percolatorProblems(
                                            project.hashes(),
                                            project.project(),
                                            choice,
                                            new Rosetta2Requirement(
                                                    APPLE_SILICON,
                                                    new Scripted(Rosetta2Status.ABSENT)))),
                    () ->
                            assertEquals(
                                    List.of(),
                                    PreRunChecks.percolatorProblems(
                                            project.hashes(),
                                            project.project(),
                                            choice,
                                            new Rosetta2Requirement(
                                                    APPLE_SILICON,
                                                    new Scripted(Rosetta2Status.PRESENT)))));
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = {"linux-x86-64", "linux-aarch64", "windows-x86-64", "macos-x86-64"})
    @DisplayName("off Apple silicon the check is never asked, and the run succeeds")
    void neverAskedOffAppleSilicon(String host)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        staged(X86_64_HEADER);
        Scripted never = new Scripted();
        try (RealProject project = project(HostPlatform.fromId(host), never)) {
            RunResult result = run(project, project.prepare(request()));

            assertAll(
                    () -> assertEquals(AttemptOutcome.SUCCEEDED, result.outcome()),
                    () -> assertEquals(0, never.asked.get()));
        }
    }

    @Test
    @DisplayName("on Apple silicon a native arm64 Percolator is never asked about, and runs")
    void nativeOnAppleSiliconIsNotAsked()
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        staged(ARM64_HEADER);
        Scripted never = new Scripted();
        try (RealProject project = project(APPLE_SILICON, never)) {
            RunResult result = run(project, project.prepare(request()));

            assertAll(
                    () -> assertEquals(AttemptOutcome.SUCCEEDED, result.outcome()),
                    () -> assertEquals(0, never.asked.get()));
        }
    }
}
