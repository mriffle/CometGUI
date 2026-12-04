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
 * Tier 1's ruling of 2026-12-04 (10f's item 2) before the Percolator stage, by unit 10g round 2's
 * rule: a managed Percolator whose manifest claims {@code XML_OUTPUT}, unconfirmed by its probe, in
 * a folder holding {@code &} or {@code <} runs -- the search is not refused -- and the run says, as
 * a warning of {@code resolve-percolator} in its event log and on the console, that it goes ahead
 * without Limelight export because of that folder; with Limelight switched on, the record of the
 * pout XML the Limelight section reads carries the same reason. A registered build there is told
 * only what is known. A managed build that claims no XML (3.09, 4.x) in the same folder, {@code >},
 * {@code "} and {@code '} and a plain folder say nothing. Values asserted whole.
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

    /** Which build the stand-in is offered as. */
    enum Build {
        /** A managed 3.07.1: its manifest claims XML_OUTPUT, and its probe did not confirm it. */
        CLAIMING_XML,
        /** A managed 3.09: its manifest claims no XML, so nothing is unconfirmed. */
        CLAIMING_NO_XML,
        /** A registered 3.05: nothing declares what it can do. */
        REGISTERED
    }

    /** What the probe of a build whose XML it could not read found: everything but the XML. */
    static Set<ToolCapability> withoutXml() {
        Set<ToolCapability> without = EnumSet.copyOf(FakePercolator.EVERY);
        without.remove(ToolCapability.XML_OUTPUT);
        without.remove(ToolCapability.XML_DECOY_OUTPUT);
        return without;
    }

    /** The offer of the stand-in at {@code percolator}, as {@code build}. */
    static ToolOffer offer(Path percolator, Build build) {
        return switch (build) {
            case CLAIMING_XML ->
                    FakePercolator.offer(
                            percolator,
                            "3.07.1",
                            ToolOrigin.MANAGED,
                            withoutXml(),
                            List.of(),
                            EnumSet.of(ToolCapability.XML_OUTPUT, ToolCapability.XML_DECOY_OUTPUT));
            case CLAIMING_NO_XML ->
                    FakePercolator.offer(
                            percolator, "3.09", ToolOrigin.MANAGED, withoutXml(), List.of());
            case REGISTERED ->
                    FakePercolator.offer(
                            percolator, "3.05", ToolOrigin.LOCAL, withoutXml(), List.of());
        };
    }

    /** "'&' (U+0026)" or "'<' (U+003C)", written out. */
    private static String named(char character) {
        return character == '&' ? "'&' (U+0026)" : "'<' (U+003C)";
    }

    /** A managed build's words, written out: the folder is the reason. */
    static String managedWords(String version, Path folder, char character) {
        return "Limelight export is unavailable with Percolator "
                + version
                + ": the folder "
                + folder
                + " holds "
                + named(character)
                + ", which Percolator copies into its XML results file in a way that makes that"
                + " file unreadable, so CometGUI cannot use it for Limelight. Searches still run;"
                + " only the Limelight export is affected. That folder is where CometGUI keeps the"
                + " tools it installs, inside your user account's application data folder, so its"
                + " name follows from your home folder's name, and CometGUI has no setting to move"
                + " it. To export to Limelight, register a Percolator kept in a folder whose path"
                + " has no '&' or '<' (in the Percolator section), or use CometGUI from a user"
                + " account whose home folder's name has neither.";
    }

    /** A registered build's words, written out: only what is known. */
    static String registeredWords(String version, Path folder, char character) {
        return "Limelight export is unavailable with Percolator "
                + version
                + ": when CometGUI checked this Percolator, it did not see it write its XML"
                + " results file. Its folder "
                + folder
                + " holds "
                + named(character)
                + ", and any Percolator that does write that file copies its own path into it in a"
                + " way that makes the file unreadable. Searches still run; only the Limelight"
                + " export is affected. To export to Limelight, register a Percolator that writes"
                + " its XML results file, kept in a folder whose path has no '&' or '<', with a"
                + " file name that has neither.";
    }

    /** A search whose stand-in Percolator, offered as {@code build}, lives in {@code folder}. */
    private Outcome search(String folder, Set<DownstreamStage> stages, Build build)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        FakeSearch search =
                FakeSearch.create(
                        Files.createDirectories(directory.resolve("search-" + ++searches)));
        Path percolator =
                FakePercolator.write(
                        search.root().resolve(folder).resolve("percolator"),
                        FakePercolator.Behaviour.normal());
        ToolOffer offer = offer(percolator, build);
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

    /** The run said {@code notice} once before the stage, and Percolator ran once. */
    private static void saidOnce(Outcome outcome, String notice) {
        assertAll(
                () -> assertEquals(AttemptOutcome.SUCCEEDED, outcome.result().outcome()),
                () -> assertEquals(1, outcome.launches()),
                () -> assertEquals(List.of("resolve-percolator: " + notice), outcome.warnings()),
                () -> assertEquals(1, outcome.console().stream().filter(notice::equals).count()));
    }

    @Test
    @DisplayName(
            "a managed build claiming XML_OUTPUT, unconfirmed, with '&' or '<' in its folder: the"
                    + " run succeeds, Percolator runs, and resolve-percolator says the folder is"
                    + " why there is no Limelight export -- event log and console; with Limelight"
                    + " on, the pout XML record says it too")
    void saidBeforeTheStage()
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        for (char character : new char[] {'&', '<'}) {
            String folder = "tools" + character + "home/bin";
            for (Set<DownstreamStage> stages :
                    List.of(
                            Set.<DownstreamStage>of(),
                            Set.of(DownstreamStage.LIMELIGHT_CONVERSION))) {
                Outcome outcome = search(folder, stages, Build.CLAIMING_XML);
                String notice = managedWords("3.07.1", outcome.percolator().getParent(), character);
                saidOnce(outcome, notice);
                String pout = outcome.settings().get(PercolatorProvenance.POUT_XML);
                if (stages.isEmpty()) {
                    assertEquals(
                            "not requested: no enabled downstream stage needs pout XML, so none is"
                                    + " written and none is expected",
                            pout);
                } else {
                    assertTrue(pout.startsWith("not requested: "), pout);
                    assertTrue(pout.endsWith("; " + notice), pout);
                }
            }
        }
    }

    @Test
    @DisplayName(
            "a registered build with '&' in its folder: the run says only what is known, and the"
                    + " pout XML record carries it with Limelight on")
    void registeredSaysWhatIsKnown()
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        Outcome outcome =
                search(
                        "tools&home/bin",
                        Set.of(DownstreamStage.LIMELIGHT_CONVERSION),
                        Build.REGISTERED);
        String notice = registeredWords("3.05", outcome.percolator().getParent(), '&');
        saidOnce(outcome, notice);
        assertTrue(
                outcome.settings().get(PercolatorProvenance.POUT_XML).endsWith("; " + notice),
                () -> outcome.settings().get(PercolatorProvenance.POUT_XML));
    }

    @Test
    @DisplayName(
            "a managed build that claims no XML (3.09) with '&' or '<' in its folder: the run says"
                    + " nothing about the folder, and its pout XML record is the plain folder's")
    void notSaidForABuildThatWritesNoXml()
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        Set<DownstreamStage> limelight = Set.of(DownstreamStage.LIMELIGHT_CONVERSION);
        String plain =
                search("bin", limelight, Build.CLAIMING_NO_XML)
                        .settings()
                        .get(PercolatorProvenance.POUT_XML);
        for (String folder : List.of("tools&home/bin", "tools<home/bin")) {
            Outcome outcome = search(folder, limelight, Build.CLAIMING_NO_XML);
            assertAll(
                    () -> assertEquals(AttemptOutcome.SUCCEEDED, outcome.result().outcome()),
                    () -> assertEquals(1, outcome.launches()),
                    () -> assertEquals(List.of(), outcome.warnings(), folder),
                    () ->
                            assertEquals(
                                    plain, outcome.settings().get(PercolatorProvenance.POUT_XML)));
        }
    }

    @Test
    @DisplayName(
            "'>', '\"', ''' and a plain folder: the run says nothing about Limelight, whatever the"
                    + " build")
    void notSaidOtherwise()
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        for (String folder :
                List.of("tools>home/bin", "tools\"home/bin", "tools'home/bin", "bin")) {
            for (Build build : List.of(Build.CLAIMING_XML, Build.REGISTERED)) {
                Outcome outcome =
                        search(folder, Set.of(DownstreamStage.LIMELIGHT_CONVERSION), build);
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
}
