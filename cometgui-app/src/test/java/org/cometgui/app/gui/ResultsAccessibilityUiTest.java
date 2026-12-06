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
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Control;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import org.cometgui.app.config.RunWiring;
import org.cometgui.app.testing.InstalledComet;
import org.cometgui.app.testing.ResultRuns;
import org.cometgui.app.uidriver.FxUiDriver;
import org.cometgui.app.uidriver.TestFxUiDriver;
import org.cometgui.domain.build.BuildIdentity;
import org.cometgui.domain.log.BoundedMessageLog;
import org.cometgui.domain.project.ProjectLayout;
import org.cometgui.domain.run.RunLayout;
import org.cometgui.results.filtering.store.TableKind;
import org.cometgui.ui.controls.AccessibleControls;
import org.cometgui.workflow.steps.RunResultFiles;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.io.TempDir;

/**
 * The Results section's controls, with a run open ({@code R-RES-01}..{@code R-RES-04}, the
 * specification's <em>Accessibility</em> principle, {@code R-TEST-04}):
 *
 * <ul>
 *   <li>every control the section creates carries a stable identifier and an accessible name of its
 *       own -- not the fallback a skin-built control gets -- including the headings the tables
 *       build only once a run with weights is open;
 *   <li>the filter fields, the category, the text filter, the table and the export actions are
 *       reached with Tab alone;
 *   <li>the run's two spectrum files are shown by name in the source-file column, which cannot be
 *       hidden; another column can;
 *   <li>a heading sorts through the store (the whole table's order, not the page's), a selection is
 *       held by row and follows its row across a sort and a category change, and Copy copies it.
 * </ul>
 *
 * <p>The run is constructed ({@link ResultRuns}) with two spectrum files, {@code sample_A.mzML} and
 * {@code sample_B.mzML}, and a target PSM table written here whose {@code PSMId}s begin with the
 * run's own Comet output bases as absolute paths -- {@code <run>/outputs/comet/sample_A} -- as
 * those of a run made before Phase 16 unit 3b do (a run made since holds the bare base, which the
 * end-to-end scenario shows by name). Such a run is still shown by its spectrum files' names:
 *
 * <pre>
 *   PSMId           score  q-value  at 0.01
 *   sample_A_100_2_1  1.5   0.001    passes
 *   sample_B_200_3_1  0.5   0.002    passes
 *   sample_A_300_2_1  2.5   0.005    passes
 *   sample_B_400_2_1 -0.3   0.008    passes
 *   sample_A_500_4_1  0.9   NaN      unknown
 *   sample_B_600_2_1  0.1   0.5      fails
 * </pre>
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ResultsAccessibilityUiTest {

    private static final BuildIdentity BUILD =
            BuildIdentity.of("0.0.0-guitest", "unknown", Instant.parse("2026-10-09T00:00:00Z"));

    private static final String RUN = "run-accessibility";

    /** Every identifier the Results section must carry with a run with weights open. */
    private static final List<String> RESULTS_IDS =
            List.of(
                    "results-pane",
                    "results-readiness",
                    "results-run",
                    "results-refresh",
                    "results-table-choice",
                    "results-psm-filter",
                    "results-peptide-filter",
                    "results-filters-status",
                    "results-view-state",
                    "results-count-total",
                    "results-count-passing",
                    "results-count-failing",
                    "results-count-unknown",
                    "results-counts",
                    "results-category",
                    "results-text-filter",
                    "results-first-page",
                    "results-previous-page",
                    "results-next-page",
                    "results-last-page",
                    "results-page",
                    "results-table-status",
                    "results-table",
                    "results-sort-psm-id",
                    "results-sort-source-file",
                    "results-sort-scan",
                    "results-sort-charge",
                    "results-sort-peptide",
                    "results-sort-proteins",
                    "results-sort-score",
                    "results-sort-q-value",
                    "results-sort-pep",
                    "results-column-psm-id",
                    "results-column-source-file",
                    "results-column-scan",
                    "results-column-charge",
                    "results-column-peptide",
                    "results-column-proteins",
                    "results-column-score",
                    "results-column-q-value",
                    "results-column-pep",
                    "results-column-status",
                    "results-selection",
                    "results-copy",
                    "results-copy-status",
                    "results-export-table",
                    "results-export-weights",
                    "results-export-status",
                    "weights-title",
                    "weights-description",
                    "weights-status",
                    "weights-table",
                    "weights-sort-feature",
                    "weights-sort-split-1",
                    "weights-sort-split-2",
                    "weights-sort-split-3",
                    "weights-sort-mean-signed",
                    "weights-sort-mean-absolute",
                    "weights-sort-standard-deviation",
                    "weights-sort-sign-consistency",
                    "weights-sort-rank");

    @TempDir private static Path scratch;

    private static ParameterEditorApp app;

    private static FxUiDriver driver;

    private static List<Throwable> listenerFailures;

    @BeforeAll
    static void launch() throws IOException {
        Path root = scratch.toRealPath();
        ProjectLayout project = ResultRuns.project(root.resolve("project"));
        Path psms = root.resolve("in/psms.tsv");
        RunLayout run =
                ResultRuns.run(
                        project,
                        RUN,
                        Instant.parse("2026-10-09T08:00:00Z"),
                        List.of(
                                root.resolve("data/sample_A.mzML"),
                                root.resolve("data/sample_B.mzML")),
                        Map.of(),
                        Optional.of(
                                ResultRuns.fixture(
                                        ResultRuns.WEIGHTS_3071, root.resolve("in/weights.txt"))));
        String comet = run.cometOutputDirectory().toString();
        Files.createDirectories(root.resolve("in"));
        Files.writeString(
                psms,
                "PSMId\tscore\tq-value\tposterior_error_prob\tpeptide\tproteinIds\n"
                        + comet
                        + "/sample_A_100_2_1\t1.5\t0.001\t0.01\tK.AAAK.R\tsp|P1|A\n"
                        + comet
                        + "/sample_B_200_3_1\t0.5\t0.002\t0.02\tK.CCCK.R\tsp|P2|B\n"
                        + comet
                        + "/sample_A_300_2_1\t2.5\t0.005\t0.001\tK.DDDK.R\tsp|P3|C\n"
                        + comet
                        + "/sample_B_400_2_1\t-0.3\t0.008\t0.3\tK.EEEK.R\tsp|P4|D\n"
                        + comet
                        + "/sample_A_500_4_1\t0.9\tNaN\t0.4\tK.FFFK.R\tsp|P5|E\n"
                        + comet
                        + "/sample_B_600_2_1\t0.1\t0.5\t0.9\tK.GGGK.R\tsp|P6|F\n",
                StandardCharsets.UTF_8);
        Path target = RunResultFiles.table(run, TableKind.TARGET_PSMS);
        Files.createDirectories(RunResultFiles.percolatorOutputDirectory(run));
        Files.copy(psms, target);
        app =
                ParameterEditorApp.launch(
                        BUILD,
                        null,
                        new BoundedMessageLog(),
                        new RunWiring.Setup(InstalledComet::nothing, root.resolve("project")));
        driver = new TestFxUiDriver(app.application());
        listenerFailures = ResultsSection.recordListenerFailures(driver);
        driver.clickOn("nav-results");
        ResultsSection.awaitOpened(driver, RUN, ResultsSection.OPEN_BOUND);
        ResultsSection.settle(driver, ResultsSection.QUERY_BOUND);
        RunSection.awaitText(
                driver,
                "weights-status",
                text -> text.startsWith("3 cross-validation splits"),
                ResultsSection.QUERY_BOUND);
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
            "every Results control is there by its identifier, with an accessible name of its own")
    void everyControlHasItsOwnName() {
        List<Control> controls = ParameterEditorApp.controlsUnder(driver, "results-pane");
        Set<String> seen = new LinkedHashSet<>();
        List<String> unnamed = new ArrayList<>();
        for (Control control : controls) {
            String id = driver.callOnFxThread(control::getId);
            String name = driver.callOnFxThread(control::getAccessibleText);
            if (name == null || name.isBlank()) {
                unnamed.add(
                        (id == null ? "" : "#" + id) + " " + control.getClass().getSimpleName());
            }
            if (id == null || AccessibleNameEnumerationUiTest.SKIN_IDENTIFIERS.contains(id)) {
                continue;
            }
            seen.add(id);
            if (driver.callOnFxThread(() -> AccessibleControls.hasGeneratedName(control))) {
                unnamed.add("#" + id + " has only the generated name \"" + name + "\"");
            }
        }
        List<String> missing = new ArrayList<>(RESULTS_IDS);
        missing.removeAll(seen);
        assertAll(
                () -> assertEquals(List.of(), unnamed, "controls with no name of their own"),
                () -> assertEquals(List.of(), missing, "identifiers the walk did not find"),
                () ->
                        assertEquals(
                                "Learned feature weights (Percolator SVM)",
                                driver.textOf("weights-title")),
                () ->
                        assertEquals(
                                "Sort the table by q-value",
                                driver.accessibleTextOf("results-sort-q-value")),
                () ->
                        assertEquals(
                                "Show the Source file column",
                                driver.accessibleTextOf("results-column-source-file")));
    }

    @Test
    @Order(2)
    @DisplayName("the filters, category, text filter, table and exports are reached with Tab alone")
    void keyboardReachesTheControls() {
        driver.clickOn("nav-results");
        driver.clickOn("results-psm-filter");
        assertEquals("results-psm-filter", driver.focusedNodeId());
        List<String> reached = new ArrayList<>();
        for (int press = 0; press < 80; press++) {
            driver.tab();
            reached.add(driver.focusedNodeId());
        }
        for (String wanted :
                List.of(
                        "results-peptide-filter",
                        "results-category",
                        "results-text-filter",
                        "results-table",
                        "results-copy",
                        "results-export-table",
                        "results-export-weights",
                        "weights-table")) {
            assertTrue(reached.contains(wanted), () -> wanted + " was not reached: " + reached);
        }
        assertTrue(
                reached.indexOf("results-peptide-filter") < reached.indexOf("results-table"),
                () -> "the filters come before the table: " + reached);
    }

    @Test
    @Order(3)
    @DisplayName(
            "two spectrum files are shown by name; the source-file column cannot be hidden, PEP"
                    + " can")
    void theSourceFileColumn() {
        driver.clickOn("nav-results");
        CheckBox source = (CheckBox) driver.node("results-column-source-file");
        assertAll(
                () ->
                        assertEquals(
                                List.of(
                                        "sample_A.mzML",
                                        "sample_B.mzML",
                                        "sample_A.mzML",
                                        "sample_B.mzML"),
                                ResultsSection.column(driver, 1)),
                () ->
                        assertEquals(
                                List.of("100", "200", "300", "400"),
                                ResultsSection.column(driver, 2)),
                () -> assertTrue(driver.callOnFxThread(source::isSelected)),
                () -> assertTrue(driver.callOnFxThread(source::isDisabled)),
                () ->
                        assertEquals(
                                "This column cannot be hidden: the run has several spectrum files.",
                                driver.callOnFxThread(source::getAccessibleHelp)));
        driver.clickOn("results-column-pep");
        TableView<?> table = (TableView<?>) driver.node("results-table");
        assertFalse(
                driver.callOnFxThread(() -> table.getColumns().get(8).isVisible()),
                "the PEP column is hidden");
        driver.clickOn("results-column-pep");
        assertTrue(driver.callOnFxThread(() -> table.getColumns().get(8).isVisible()));
    }

    @Test
    @Order(4)
    @DisplayName(
            "a heading sorts through the store; a selected row is held by key across a sort and a"
                    + " category change; Copy copies it")
    void sortSelectionAndCopy() {
        driver.clickOn("nav-results");
        ResultsSection.selectRow(driver, 2);
        assertEquals(
                "1 row is selected: row 3 of 4, on page 1.", driver.textOf("results-selection"));

        driver.clickOn("results-sort-score");
        ResultsSection.settle(driver, ResultsSection.QUERY_BOUND);
        assertAll(
                "sorted by score, ascending",
                () -> assertEquals("Score, ascending", driver.textOf("results-sort-score")),
                () ->
                        assertEquals(
                                List.of("-0.3", "0.5", "1.5", "2.5"),
                                ResultsSection.column(driver, 6)),
                () -> assertEquals(List.of(3), ResultsSection.selectedIndices(driver)),
                () ->
                        assertEquals(
                                "1 row is selected: row 4 of 4, on page 1.",
                                driver.textOf("results-selection")));

        ParameterEditorApp.choose(driver, "results-category", "All rows");
        ResultsSection.settle(driver, ResultsSection.QUERY_BOUND);
        assertAll(
                "every row, still by score",
                () ->
                        assertEquals(
                                List.of("-0.3", "0.1", "0.5", "0.9", "1.5", "2.5"),
                                ResultsSection.column(driver, 6)),
                () -> assertEquals(List.of(5), ResultsSection.selectedIndices(driver)));

        driver.clickOn("results-copy");
        assertEquals(
                "Copied 1 row with 9 columns as tab-separated text.",
                driver.textOf("results-copy-status"));
        ParameterEditorApp.choose(driver, "results-category", "Passing rows");
        ResultsSection.settle(driver, ResultsSection.QUERY_BOUND);
        driver.clickOn("results-sort-score");
        ResultsSection.settle(driver, ResultsSection.QUERY_BOUND);
        driver.clickOn("results-sort-score");
        ResultsSection.settle(driver, ResultsSection.QUERY_BOUND);
        assertEquals("Score", driver.textOf("results-sort-score"), "back to file order");
        ResultsSection.assertNoListenerFailed(listenerFailures);
    }

    /**
     * Agent review defect AR-03 (owner, 2026-12-05: fix before release): after a run, at 1280 by
     * 800, Tab stop 19 of the Results section, the PSM table's PEP heading, lay outside the table's
     * visible width -- only the edge of its focus ring showed. The table, not the section, scrolls
     * sideways, and the toolkit does not move it when a heading takes the focus.
     *
     * <p>Every heading is reached by Tab, as a user would, from the text filter. Each one up to
     * q-value is already in view, and reaching it moves neither the table sideways nor the section
     * up or down; Tab from q-value reaches PEP, which is then wholly inside the table's visible
     * width, the section's viewport and the window; Shift+Tab back to q-value, still in view, moves
     * nothing either.
     */
    @Test
    @Order(5)
    @DisplayName(
            "AR-03: at 1280 by 800, Tab from the q-value heading to the PEP heading brings PEP into"
                    + " view; a heading already in view moves nothing")
    void focusOnTheLastHeadingIsBroughtIntoView() {
        driver.clickOn("nav-results");
        assertEquals(
                List.of(1280.0, 800.0),
                driver.callOnFxThread(
                        () -> {
                            var scene = driver.node("results-pane").getScene();
                            return List.of(scene.getWidth(), scene.getHeight());
                        }),
                "the window the agent review saw: CometGuiApplication's initial size");
        driver.clickOn("results-text-filter");
        assertEquals("results-text-filter", driver.focusedNodeId());
        List<String> walk = new ArrayList<>();
        for (int press = 0;
                press < 30 && !"results-sort-psm-id".equals(driver.focusedNodeId());
                press++) {
            driver.tab();
            walk.add(driver.focusedNodeId());
        }
        assertEquals(
                "results-sort-psm-id",
                driver.focusedNodeId(),
                () -> "Tab never reached the first heading: " + walk);
        double sectionAt = sectionScroll();
        List<String> moved = new ArrayList<>();
        for (String heading :
                List.of(
                        "results-sort-psm-id",
                        "results-sort-source-file",
                        "results-sort-scan",
                        "results-sort-charge",
                        "results-sort-peptide",
                        "results-sort-proteins",
                        "results-sort-score",
                        "results-sort-q-value")) {
            if (!heading.equals(driver.focusedNodeId())) {
                driver.tab();
            }
            assertEquals(heading, driver.focusedNodeId(), "the headings in column order");
            String where = whereIs(heading, "results-table");
            if (!where.isEmpty()) {
                moved.add(heading + " is out of view: " + where);
            }
            if (Double.compare(tableScroll("results-table"), 0.0) != 0
                    || Double.compare(sectionScroll(), sectionAt) != 0) {
                moved.add(
                        heading
                                + " moved the view: table at "
                                + tableScroll("results-table")
                                + ", section at "
                                + sectionScroll()
                                + " (was "
                                + sectionAt
                                + ")");
            }
        }
        assertEquals(List.of(), moved, "the headings already in view, reached by Tab");

        driver.tab();
        assertEquals("results-sort-pep", driver.focusedNodeId(), "Tab stop 19 of the review");
        assertAll(
                "the PEP heading, reached by Tab from q-value",
                () ->
                        assertEquals(
                                "",
                                whereIs("results-sort-pep", "results-table"),
                                "the PEP heading lies wholly in view"),
                () ->
                        assertTrue(
                                tableScroll("results-table") > 0.0,
                                "the table moved sideways to show it"));

        double tableAt = tableScroll("results-table");
        double sectionNow = sectionScroll();
        driver.shiftTab();
        assertAll(
                "back to q-value, still in view",
                () -> assertEquals("results-sort-q-value", driver.focusedNodeId()),
                () -> assertEquals("", whereIs("results-sort-q-value", "results-table")),
                () -> assertEquals(tableAt, tableScroll("results-table"), "no sideways jump"),
                () -> assertEquals(sectionNow, sectionScroll(), "no jump up or down"));
        ResultsSection.assertNoListenerFailed(listenerFailures);
    }

    /**
     * The same defect in the section's other table: the learned feature weights' headings fit the
     * 1280-wide window (unit 16i), but not a narrower one. With the window 1000 pixels wide, Tab
     * from the weights table to its first heading and on to the last reaches each, and each lies
     * wholly in view once it has the focus.
     */
    @Test
    @Order(6)
    @DisplayName(
            "AR-03: in a window 1000 pixels wide, every weights heading reached by Tab is brought"
                    + " into view")
    void focusOnAWeightsHeadingIsBroughtIntoView() {
        driver.clickOn("nav-results");
        resize(1000.0);
        try {
            driver.clickOn("weights-table");
            List<String> walk = new ArrayList<>();
            for (int press = 0;
                    press < 30 && !"weights-sort-feature".equals(driver.focusedNodeId());
                    press++) {
                driver.tab();
                walk.add(driver.focusedNodeId());
            }
            assertEquals(
                    "weights-sort-feature",
                    driver.focusedNodeId(),
                    () -> "Tab never reached the first weights heading: " + walk);
            List<String> headings =
                    List.of(
                            "weights-sort-feature",
                            "weights-sort-split-1",
                            "weights-sort-split-2",
                            "weights-sort-split-3",
                            "weights-sort-mean-signed",
                            "weights-sort-mean-absolute",
                            "weights-sort-standard-deviation",
                            "weights-sort-sign-consistency",
                            "weights-sort-rank");
            List<String> hidden = new ArrayList<>();
            for (String heading : headings) {
                if (!heading.equals(driver.focusedNodeId())) {
                    driver.tab();
                }
                assertEquals(heading, driver.focusedNodeId(), "the headings in column order");
                String where = whereIs(heading, "weights-table");
                if (!where.isEmpty()) {
                    hidden.add(heading + ": " + where);
                }
            }
            assertAll(
                    () ->
                            assertEquals(
                                    List.of(),
                                    hidden,
                                    "weights headings out of view when they had the focus"),
                    () ->
                            assertTrue(
                                    tableScroll("weights-table") > 0.0,
                                    "the narrower window does hide a heading: the table moved"));
        } finally {
            resize(1280.0);
        }
        ResultsSection.assertNoListenerFailed(listenerFailures);
    }

    /**
     * Where a heading lies, measured here rather than asked of the product: its bounds after a
     * layout, against the table's visible width (inside its insets, less its vertical scroll bar
     * when that shows), the Results section's viewport and the window.
     *
     * @return empty when it lies wholly inside all three; otherwise what it crosses
     */
    private static String whereIs(String id, String tableId) {
        Node heading = driver.node(id);
        Node table = driver.node(tableId);
        Node pane = driver.node("results-pane");
        return driver.callOnFxThread(
                () -> {
                    Scene scene = heading.getScene();
                    scene.getRoot().applyCss();
                    scene.getRoot().layout();
                    Bounds shown = heading.localToScene(heading.getLayoutBounds());
                    Bounds area = table.localToScene(table.getLayoutBounds());
                    Insets insets = ((Region) table).getInsets();
                    double bar = 0;
                    for (Node node : table.lookupAll(".scroll-bar")) {
                        if (node instanceof ScrollBar scroll
                                && scroll.getOrientation() == Orientation.VERTICAL
                                && scroll.isVisible()) {
                            bar = scroll.getWidth();
                        }
                    }
                    Bounds viewport =
                            pane.lookup(".viewport")
                                    .localToScene(pane.lookup(".viewport").getLayoutBounds());
                    List<String> crossed = new ArrayList<>();
                    if (shown.getMinX() < area.getMinX() + insets.getLeft() - 0.5
                            || shown.getMaxX() > area.getMaxX() - insets.getRight() - bar + 0.5) {
                        crossed.add(
                                "x "
                                        + shown.getMinX()
                                        + ".."
                                        + shown.getMaxX()
                                        + " outside the table's visible "
                                        + (area.getMinX() + insets.getLeft())
                                        + ".."
                                        + (area.getMaxX() - insets.getRight() - bar));
                    }
                    if (shown.getMinX() < viewport.getMinX() - 0.5
                            || shown.getMaxX() > viewport.getMaxX() + 0.5
                            || shown.getMinY() < viewport.getMinY() - 0.5
                            || shown.getMaxY() > viewport.getMaxY() + 0.5) {
                        crossed.add("outside the section's viewport " + viewport);
                    }
                    if (shown.getMinX() < 0
                            || shown.getMinY() < 0
                            || shown.getMaxX() > scene.getWidth()
                            || shown.getMaxY() > scene.getHeight()) {
                        crossed.add("outside the window");
                    }
                    return String.join("; ", crossed);
                });
    }

    /** How far a table has been moved sideways: its horizontal scroll bar's value. */
    private static double tableScroll(String tableId) {
        Node table = driver.node(tableId);
        return driver.callOnFxThread(
                () -> {
                    for (Node node : table.lookupAll(".scroll-bar")) {
                        if (node instanceof ScrollBar scroll
                                && scroll.getOrientation() == Orientation.HORIZONTAL) {
                            return scroll.getValue();
                        }
                    }
                    throw new AssertionError(tableId + " has no horizontal scroll bar");
                });
    }

    /** How far the Results section has been scrolled down. */
    private static double sectionScroll() {
        ScrollPane pane = (ScrollPane) driver.node("results-pane");
        return driver.callOnFxThread(pane::getVvalue);
    }

    /** Sets the window's width, keeping its height, and lays the scene out again. */
    private static void resize(double width) {
        Node pane = driver.node("results-pane");
        driver.onFxThread(
                () -> {
                    Stage stage = (Stage) pane.getScene().getWindow();
                    stage.setWidth(width + stage.getWidth() - pane.getScene().getWidth());
                    pane.getScene().getRoot().applyCss();
                    pane.getScene().getRoot().layout();
                });
        assertEquals(
                width,
                driver.callOnFxThread(() -> pane.getScene().getWidth()),
                "the window's content width");
    }
}
