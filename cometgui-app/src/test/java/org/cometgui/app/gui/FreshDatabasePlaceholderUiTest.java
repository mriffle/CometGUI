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

package org.cometgui.app.gui;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import org.cometgui.app.config.RunWiring;
import org.cometgui.app.testing.InstalledComet;
import org.cometgui.app.testing.RealSearch.LaunchRecorder;
import org.cometgui.app.testing.TestPercolators;
import org.cometgui.app.uidriver.FxUiDriver;
import org.cometgui.app.uidriver.TestFxUiDriver;
import org.cometgui.domain.build.BuildIdentity;
import org.cometgui.domain.log.BoundedMessageLog;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.tools.process.ProcessService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.io.TempDir;

/**
 * Comet's placeholder database in a fresh parameter set (agent review AR-06, the owner's answer of
 * 2026-12-05), in the launched application, and what Run then does.
 *
 * <p>{@code comet -q} writes {@code database_name = /some/path/db.fasta}, a placeholder that names
 * no file, and a new configuration starts with it. Until Phase 16 unit 16h the Essentials Inputs
 * showed that path in the Sequence database (FASTA) box, "Value from: Comet 2026.03.0 default", "No
 * problems." and "Database file: Not found: /some/path/db.fasta", under "Validation: No errors or
 * warnings." -- which invites a routine user to believe the database is set.
 *
 * <ol>
 *   <li>A fresh parameter set: the box is empty with "No file chosen", the field says what is
 *       missing as an error, and the summary counts it.
 *   <li>Run, with that fresh set and nothing chosen: the Run control is disabled with the workflow
 *       engine's reasons in words -- no spectrum file, and the placeholder database that does not
 *       exist -- and pressing it starts nothing: no process is launched and no run is created. The
 *       parameters' half says that the run is refused until a database is chosen, never that the
 *       parameters do not block it (tier 1's ruling of 2026-12-06, p16b-owner-1206 item 5, Phase 16
 *       unit 16j); and the fresh set can still be saved.
 *   <li>Spectrum files chosen and Comet's decoys switched on, the database still the placeholder:
 *       the database is the one reason left, and Run is still refused before anything starts.
 *   <li>A FASTA chosen: the field says "No problems.", the summary "No errors or warnings.", the
 *       parameters' half "The parameters do not block a run." again, and Run is enabled.
 *   <li>The Run section's description says what the section shows (the same ruling), and each thing
 *       it names is there, with its value: the stages and their states, Run and Cancel, the
 *       parameters' and the engine's halves, the outcome and the rerun preview.
 * </ol>
 *
 * <p>The tools are stand-ins that are never run: a Comet registered for 2026.03.0 and a Percolator
 * offered as an installed managed build ({@link TestPercolators}). Every launch goes through a
 * {@link LaunchRecorder}, so "nothing started" is a value. Every expected text is typed out.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FreshDatabasePlaceholderUiTest {

    private static final BuildIdentity BUILD =
            BuildIdentity.of("0.0.0-guitest", "unknown", Instant.parse("2026-12-05T00:00:00Z"));

    private static final String NOT_CHOSEN =
            "No database chosen. Choose the FASTA file to search; a search cannot start without"
                    + " one.";

    private static final String PLACEHOLDER_REFUSED =
            "the database /some/path/db.fasta (database_name) does not exist or cannot be read";

    /** The parameters' half of Run while no database is chosen. */
    private static final String REFUSED_UNTIL_CHOSEN =
            "The run is refused until a database is chosen.";

    /** The Run section's description: what the section shows. */
    private static final String RUN_SHOWS =
            "The workflow's stages and the state of each, the Run and Cancel buttons, whether the"
                    + " parameters and the workflow engine let a run start, the outcome of the last"
                    + " run, and the rerun preview.";

    @TempDir private static Path scratch;

    private static ParameterEditorApp app;

    private static FxUiDriver driver;

    private static LaunchRecorder launches;

    private static Path first;

    private static Path second;

    private static Path fasta;

    private static Path project;

    private static Path saved;

    @BeforeAll
    static void launch() throws IOException {
        Path root = scratch.toRealPath();
        Path bin = Files.createDirectories(root.resolve("bin"));
        Path comet =
                Files.writeString(
                        bin.resolve("comet"), "#!/bin/sh\nexit 0\n", StandardCharsets.US_ASCII);
        Files.setPosixFilePermissions(comet, PosixFilePermissions.fromString("rwx------"));
        Path percolator =
                Files.writeString(
                        bin.resolve("percolator"),
                        "#!/bin/sh\nexit 0\n",
                        StandardCharsets.US_ASCII);
        Files.setPosixFilePermissions(percolator, PosixFilePermissions.fromString("rwx------"));
        ToolOffer offer =
                TestPercolators.installed(
                        "3.07.1", ToolOrigin.MANAGED, percolator, TestPercolators.ALL, List.of());
        Path inputs = Files.createDirectories(root.resolve("inputs"));
        first = Files.writeString(inputs.resolve("a.mzML"), "spectra a", StandardCharsets.US_ASCII);
        second =
                Files.writeString(inputs.resolve("b.mzML"), "spectra b", StandardCharsets.US_ASCII);
        fasta =
                Files.writeString(
                        inputs.resolve("targets.fasta"),
                        ">sp|P00001|ONE first\nPEPTIDEK\n>sp|P00002|TWO second\nSAMPLERK\n",
                        StandardCharsets.US_ASCII);
        project = root.resolve("project");
        saved = Files.createDirectories(root.resolve("saved")).resolve("comet.params");
        launches = new LaunchRecorder(new ProcessService(Clock.systemUTC()));
        app =
                ParameterEditorApp.launch(
                        BUILD,
                        launches,
                        new BoundedMessageLog(),
                        new RunWiring.Setup(
                                () -> InstalledComet.at("2026.03.0", comet).with(offer), project));
        driver = new TestFxUiDriver(app.application());
    }

    @AfterAll
    static void stop() {
        if (app != null) {
            app.stop();
        }
    }

    @Test
    @Order(1)
    @DisplayName(
            "a fresh parameter set: the FASTA box is empty with \"No file chosen\", the field"
                    + " states the missing database as an error, and the summary counts it")
    void theFreshSetShowsNoDatabaseChosen() {
        ParameterEditorApp.openEditor(driver);
        driver.clickOn("param-mode-essentials");
        assertAll(
                "a fresh parameter set, Essentials, Inputs",
                () -> assertEquals("", driver.textOf("ess-database_name"), "no path in the box"),
                () ->
                        assertEquals(
                                "No file chosen",
                                driver.callOnFxThread(
                                        () ->
                                                ((TextField) driver.node("ess-database_name"))
                                                        .getPromptText())),
                () ->
                        assertEquals(
                                "Value from: nothing chosen yet (Comet 2026.03.0's own value is a"
                                        + " placeholder that names no file)",
                                driver.textOf("ess-database_name-origin")),
                () ->
                        assertEquals(
                                "Error: " + NOT_CHOSEN, driver.textOf("ess-database_name-state")),
                () ->
                        assertEquals(
                                "Database file: No file chosen",
                                driver.textOf("ess-database-status")),
                () ->
                        assertEquals(
                                "Validation: 1 error and 0 warnings.",
                                driver.textOf("param-summary-headline")),
                () ->
                        assertEquals(
                                "Error -- Sequence database (FASTA) (database_name), Database and"
                                        + " PEFF: "
                                        + NOT_CHOSEN,
                                driver.textOf("param-summary-entry-0")),
                () ->
                        assertTrue(
                                driver.callOnFxThread(
                                                () ->
                                                        driver.node("ess-database_name")
                                                                .getAccessibleHelp())
                                        .contains("Path: none; Choose... opens a file chooser."),
                                "a screen reader hears no path either"));
    }

    @Test
    @Order(2)
    @DisplayName(
            "Run with that fresh set and nothing chosen: refused before anything starts, the"
                    + " placeholder database named among the reasons")
    void runRefusesTheFreshSet() {
        driver.clickOn("nav-run");
        assertEquals(
                "The workflow engine cannot start this search:\n"
                        + "there is no spectrum file to search\n"
                        + PLACEHOLDER_REFUSED,
                RunSection.awaitEngineAnswer(driver));
        assertTrue(RunSection.isDisabled(driver, "run-start"), "Run is disabled");
        driver.clickOn("run-start");
        assertAll(
                "pressing the disabled Run starts nothing",
                () ->
                        assertEquals(
                                REFUSED_UNTIL_CHOSEN,
                                driver.textOf("run-parameters"),
                                "the workflow engine's pre-run check refuses the placeholder;"
                                        + " the parameters' half says the run is refused until a"
                                        + " database is chosen"),
                () ->
                        assertFalse(
                                driver.textOf("run-parameters").contains("do not block"),
                                "never that the parameters do not block a refused run"),
                () ->
                        assertEquals(
                                "No run has started in this session.",
                                driver.textOf("run-outcome")),
                () -> assertEquals("Not started", driver.textOf("stage-comet-state")),
                () -> assertEquals(List.of(), launches.launches(), "nothing was launched"),
                () -> assertEquals(List.of(), runs(), "and no run was created"));

        // Saving is not stopped: the parameter file may be meant for another computer.
        ParameterEditorApp.openEditor(driver);
        assertFalse(RunSection.isDisabled(driver, "param-save"), "Save is enabled");
        app.chooser().saveTo(saved);
        driver.clickOn("param-save");
        String status = driver.textOf("param-save-status");
        assertAll(
                "the fresh set saved",
                () ->
                        assertTrue(
                                status.startsWith("Saved " + saved + " ("),
                                () -> "the save status names the file written: " + status),
                () ->
                        assertTrue(
                                Files.readAllLines(saved, StandardCharsets.UTF_8)
                                        .contains("database_name = /some/path/db.fasta"),
                                "with Comet's placeholder, as a comet.params file holds it"));
    }

    @Test
    @Order(3)
    @DisplayName(
            "spectrum files chosen and decoys on, the database still the placeholder: it is the one"
                    + " reason left, and Run is still refused")
    void thePlaceholderAloneRefusesTheRun() {
        app.chooser().spectra(first, second);
        ParameterEditorApp.openEditor(driver);
        driver.clickOn("param-mode-essentials");
        driver.clickOn("ess-spectra-add");
        ParameterEditorApp.choose(
                driver,
                "ess-decoy_search",
                "Concatenated: targets and decoys compete, one result per spectrum");
        assertEquals("Error: " + NOT_CHOSEN, driver.textOf("ess-database_name-state"));
        driver.clickOn("nav-run");
        assertEquals(
                "The workflow engine cannot start this search:\n" + PLACEHOLDER_REFUSED,
                RunSection.awaitEngineAnswer(driver));
        assertTrue(RunSection.isDisabled(driver, "run-start"), "Run is disabled");
        assertEquals(REFUSED_UNTIL_CHOSEN, driver.textOf("run-parameters"));
        driver.clickOn("run-start");
        assertAll(
                "pressing the disabled Run starts nothing",
                () ->
                        assertEquals(
                                "No run has started in this session.",
                                driver.textOf("run-outcome")),
                () -> assertEquals(List.of(), launches.launches(), "nothing was launched"),
                () -> assertEquals(List.of(), runs(), "and no run was created"));
    }

    @Test
    @Order(4)
    @DisplayName("a FASTA chosen: no problems, no errors or warnings, and Run is enabled")
    void choosingTheFastaClearsItAll() {
        ParameterEditorApp.openEditor(driver);
        driver.clickOn("param-mode-essentials");
        app.chooser().database(fasta);
        driver.clickOn("ess-database_name-choose");
        assertAll(
                "the database chosen",
                () -> assertEquals(fasta.toString(), driver.textOf("ess-database_name")),
                () ->
                        assertEquals(
                                "Value from: Set by you",
                                driver.textOf("ess-database_name-origin")),
                () -> assertEquals("No problems.", driver.textOf("ess-database_name-state")),
                () ->
                        assertEquals(
                                "Database file: Found and readable: " + fasta,
                                driver.textOf("ess-database-status")),
                () ->
                        assertEquals(
                                "Validation: No errors or warnings.",
                                driver.textOf("param-summary-headline")));
        driver.clickOn("nav-run");
        assertEquals(
                "The workflow engine can run this search.", RunSection.awaitEngineAnswer(driver));
        assertFalse(RunSection.isDisabled(driver, "run-start"), "Run is enabled");
        assertEquals(
                "The parameters do not block a run.",
                driver.textOf("run-parameters"),
                "with a database chosen the parameters' half says so again");
        assertEquals(List.of(), launches.launches(), "and still nothing was launched");
    }

    @Test
    @Order(5)
    @DisplayName(
            "the Run section's description says what the section shows, and each thing it names is"
                    + " there with its value")
    void theRunSectionShowsWhatItsDescriptionSays() {
        driver.clickOn("nav-run");
        assertEquals(
                "The workflow engine can run this search.", RunSection.awaitEngineAnswer(driver));
        Node section = driver.node("section-run");
        List<String> stages =
                List.of(
                        "inputs:Inputs",
                        "validate:Validate",
                        "comet:Comet",
                        "percolator:Percolator",
                        "results:Results",
                        "pdv:PDV",
                        "limelight-xml:Limelight XML",
                        "limelight-upload:Limelight Upload");
        List<String> shownStages = new ArrayList<>();
        for (String stage : stages) {
            String id = "stage-" + stage.substring(0, stage.indexOf(':'));
            shownStages.add(
                    stage.substring(stage.indexOf(':') + 1)
                            + " "
                            + driver.textOf(id + "-name")
                            + " / "
                            + driver.textOf(id + "-state"));
        }
        assertAll(
                "the Run section",
                () -> assertEquals(RUN_SHOWS, driver.textOf("section-run-description")),
                () -> assertEquals(RUN_SHOWS, driver.accessibleTextOf("section-run-description")),
                // "the workflow's stages and the state of each"
                () ->
                        assertEquals(
                                List.of(
                                        "Inputs Inputs / Not started",
                                        "Validate Validate / Not started",
                                        "Comet Comet / Not started",
                                        "Percolator Percolator / Not started",
                                        "Results Results / Not started",
                                        "PDV PDV / Not started",
                                        "Limelight XML Limelight XML / Not started",
                                        "Limelight Upload Limelight Upload / Not started"),
                                shownStages),
                () ->
                        assertEquals(
                                "Run state: Not started", driver.textOf("stage-stepper-run-state")),
                // "the Run and Cancel buttons"
                () -> assertEquals("Run", driver.textOf("run-start")),
                () -> assertEquals("Cancel", driver.textOf("run-cancel")),
                () -> assertFalse(RunSection.isDisabled(driver, "run-start"), "Run can start"),
                () -> assertTrue(RunSection.isDisabled(driver, "run-cancel"), "nothing to cancel"),
                // "whether the parameters and the workflow engine let a run start"
                () ->
                        assertEquals(
                                "The parameters do not block a run.",
                                driver.textOf("run-parameters")),
                () ->
                        assertEquals(
                                "The workflow engine can run this search.",
                                driver.textOf("run-engine")),
                // "the outcome of the last run"
                () ->
                        assertEquals(
                                "No run has started in this session.",
                                driver.textOf("run-outcome")),
                // "and the rerun preview"
                () ->
                        assertEquals(
                                "No earlier run in this session: Run starts a new run, and every"
                                        + " step executes.",
                                driver.textOf("run-preview")),
                () ->
                        assertEquals(
                                List.of(),
                                Stream.of(
                                                "stage-stepper",
                                                "run-start",
                                                "run-cancel",
                                                "run-parameters",
                                                "run-engine",
                                                "run-outcome",
                                                "run-preview")
                                        .filter(
                                                id ->
                                                        !driver.isVisible(id)
                                                                || !driver.callOnFxThread(
                                                                        () ->
                                                                                isInside(
                                                                                        driver.node(
                                                                                                id),
                                                                                        section)))
                                        .toList(),
                                "each is shown, inside the Run section"));
    }

    private static boolean isInside(Node node, Node section) {
        for (Node at = node; at != null; at = at.getParent()) {
            if (at == section) {
                return true;
            }
        }
        return false;
    }

    private static List<String> runs() {
        Path directory = project.resolve("runs");
        if (!Files.isDirectory(directory)) {
            return List.of();
        }
        try (Stream<Path> runs = Files.list(directory)) {
            return runs.map(path -> String.valueOf(path.getFileName())).sorted().toList();
        } catch (IOException unreadable) {
            throw new AssertionError("the project's runs directory cannot be listed", unreadable);
        }
    }
}
