/*
 * CometGUI -- Comet to Percolator proteomics search workflow with provenance.
 * Copyright (C) 2026 The CometGUI authors.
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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.cometgui.domain.log.LogMessage;
import org.cometgui.domain.run.AttemptOutcome;
import org.cometgui.domain.run.IndexMode;
import org.cometgui.domain.tools.PercolatorXmlFolder;
import org.cometgui.domain.tools.ToolCapability;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.params.comet.model.DecoySource;
import org.cometgui.params.comet.model.ValueOrigin;
import org.cometgui.params.percolator.PercolatorSettings;
import org.cometgui.params.percolator.resolution.DownstreamStage;
import org.cometgui.provenance.events.ProvenanceEvent;
import org.cometgui.provenance.events.ProvenanceEventType;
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tier 1's ruling of 2026-12-04 (10f's item 2) before the Percolator stage: a Percolator whose path
 * holds {@code &} or {@code <} runs -- the search is not refused -- and the run says, as a warning
 * of {@code resolve-percolator} in its event log and on the console, that it goes ahead without
 * Limelight export and why; with Limelight switched on, the record of the pout XML the Limelight
 * section reads carries the same reason. {@code >}, {@code "} and {@code '} and a plain folder say
 * nothing.
 */
class LimelightFolderNoticeTest {

    @TempDir private Path directory;

    private int searches;

    private record Nothing() implements StepAction {

        @Override
        public StepDeclaration declaration() {
            return StepDeclaration.NOTHING;
        }

        @Override
        public void execute(StepContext context) {}
    }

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

    private record Outcome(
            RunResult result,
            List<String> warnings,
            List<String> console,
            Map<String, String> settings,
            int launches,
            Path percolator) {}

    /** A search whose stand-in Percolator lives in {@code folder}, run to the end. */
    private Outcome search(String folder, Set<DownstreamStage> stages)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        FakeSearch search =
                FakeSearch.create(
                        Files.createDirectories(directory.resolve("search-" + ++searches)));
        Path percolator =
                FakePercolator.write(
                        search.root().resolve(folder).resolve("percolator"),
                        FakePercolator.Behaviour.normal());
        Set<ToolCapability> withoutXml = EnumSet.copyOf(FakePercolator.EVERY);
        withoutXml.remove(ToolCapability.XML_OUTPUT);
        withoutXml.remove(ToolCapability.XML_DECOY_OUTPUT);
        ToolOffer offer =
                FakePercolator.offer(
                        percolator, "3.07.1", ToolOrigin.MANAGED, withoutXml, List.of());
        PercolatorChoice choice =
                FakePercolator.choice(offer, List.of(offer), stages, PercolatorSettings.defaults());
        SearchRequest request =
                new SearchRequest(
                        search.model(DecoySource.COMET_INTERNAL_CONCATENATED)
                                .withText(
                                        "decoy_prefix",
                                        SyntheticPin.DECOY_PROTEIN_PREFIX,
                                        ValueOrigin.USER),
                        search.spectra(),
                        search.selection(),
                        IndexMode.NONE,
                        Optional.of(choice));
        try (RealProject project = RealProject.create(search.project())) {
            PreparedRun prepared = project.prepare(request);
            Map<EngineStep, StepAction> actions = new EnumMap<>(prepared.actions());
            actions.put(EngineStep.RUN_COMET, new Nothing());
            actions.put(EngineStep.VALIDATE_COMET_OUTPUTS, new Nothing());
            actions.put(
                    EngineStep.MERGE_PIN,
                    new WriteMergedPin(
                            prepared.layout().mergedPinFile(),
                            SyntheticPin.of(64, SyntheticPin.PROBE_SEED)));
            RunResult result =
                    project.engine()
                            .start(
                                    new RunRequest(
                                            project.store(),
                                            project.lock(),
                                            prepared.layout(),
                                            prepared.plan(),
                                            prepared.inputs(),
                                            Set.of(),
                                            actions,
                                            RealProject.application(),
                                            prepared.settings()),
                                    StepStateListener.NONE)
                            .await(RealProject.RUN_BOUND)
                            .orElseThrow();
            List<String> warnings = new ArrayList<>();
            for (ProvenanceEvent event : RunEvidence.events(prepared.layout())) {
                if (event.type() == ProvenanceEventType.WARNING_RAISED) {
                    warnings.add(
                            event.payload().get(ProvenanceEvent.STAGE_KEY)
                                    + ": "
                                    + event.payload().get(ProvenanceEvent.MESSAGE_KEY));
                }
            }
            List<String> console =
                    project.sink().messages().stream().map(LogMessage::text).toList();
            return new Outcome(
                    result,
                    warnings,
                    console,
                    prepared.settings(),
                    project.runner().launchesOf(percolator).size(),
                    percolator);
        }
    }

    private static String notice(Path percolator) {
        return PercolatorXmlFolder.limelightUnavailable(
                        "Percolator 3.07.1", percolator, ToolOrigin.MANAGED)
                .orElseThrow();
    }

    @Test
    @DisplayName(
            "'&' and '<' in Percolator's folder: the run succeeds, Percolator runs, and"
                    + " resolve-percolator says why there is no Limelight export -- event log and"
                    + " console; with Limelight on, the pout XML record says it too")
    void saidBeforeTheStage()
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        for (String folder : List.of("tools&home/bin", "tools<home/bin")) {
            for (Set<DownstreamStage> stages :
                    List.of(
                            Set.<DownstreamStage>of(),
                            Set.of(DownstreamStage.LIMELIGHT_CONVERSION))) {
                Outcome outcome = search(folder, stages);
                String notice = notice(outcome.percolator());
                assertTrue(notice.contains("the folder " + outcome.percolator().getParent()));
                assertAll(
                        () -> assertEquals(AttemptOutcome.SUCCEEDED, outcome.result().outcome()),
                        () -> assertEquals(1, outcome.launches()),
                        () ->
                                assertEquals(
                                        List.of("resolve-percolator: " + notice),
                                        outcome.warnings()),
                        () ->
                                assertEquals(
                                        1,
                                        outcome.console().stream().filter(notice::equals).count()));
                String pout = outcome.settings().get(PercolatorProvenance.POUT_XML);
                if (stages.isEmpty()) {
                    assertTrue(!pout.contains(notice), pout);
                } else {
                    assertTrue(pout.startsWith("not requested: "), pout);
                    assertTrue(pout.endsWith("; " + notice), pout);
                }
            }
        }
    }

    @Test
    @DisplayName("'>', '\"', ''' and a plain folder: the run says nothing about Limelight")
    void notSaidOtherwise()
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        for (String folder :
                List.of("tools>home/bin", "tools\"home/bin", "tools'home/bin", "bin")) {
            Outcome outcome = search(folder, Set.of(DownstreamStage.LIMELIGHT_CONVERSION));
            assertAll(
                    () -> assertEquals(AttemptOutcome.SUCCEEDED, outcome.result().outcome()),
                    () -> assertEquals(List.of(), outcome.warnings(), folder),
                    () ->
                            assertTrue(
                                    !outcome.settings()
                                            .get(PercolatorProvenance.POUT_XML)
                                            .contains("Limelight export is unavailable"),
                                    folder));
        }
    }
}
