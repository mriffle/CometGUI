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

package org.cometgui.ui.controls.results;

import static org.cometgui.ui.controls.AccessibleControls.named;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import org.cometgui.ui.controls.UiIds;
import org.cometgui.ui.controls.params.Texts;
import org.cometgui.ui.viewmodel.results.WeightsColumn;
import org.cometgui.ui.viewmodel.results.WeightsRowView;
import org.cometgui.ui.viewmodel.results.WeightsSort;
import org.cometgui.ui.viewmodel.results.WeightsViewModel;

/**
 * The learned feature weights view ({@code R-PERC-08}, {@code R-PERC-09}, design decision P10-8):
 * its specified title, the description of what the values are and are not, and a sortable table --
 * the source of truth -- with one column per cross-validation split the file holds.
 *
 * <p>Each heading is a button that sorts through {@link WeightsViewModel#sortBy} or {@link
 * WeightsViewModel#sortBySplit}, which sort on the summary's numbers; the {@link TableView} itself
 * never sorts, because it would sort the text shown.
 *
 * <h2>Every heading is whole in the 1280 by 800 window</h2>
 *
 * <p>Nine columns share about 1,050 pixels of table at the window's initial size. With fixed widths
 * of 90 and 120 pixels and the theme's bold 14-pixel headings, every heading but "Feature" and
 * "Rank" was cut to "Spli...", "Mean si..." and so on, and the three split columns could not be
 * told apart (agent review defect AR-07, Phase 16). Widening the columns cannot fix it: the
 * headings on one line need about 1,230 pixels unsorted, and more with ", descending". So each
 * heading wraps onto a second line inside a width set for its column, its theme padding narrowed
 * from 12 pixels a side to {@value #HEADING_SIDE_PADDING}, and the sort order is shown as an arrow
 * after the name ({@value #ASCENDING_MARK} ascending, {@value #DESCENDING_MARK} descending) rather
 * than in words, which no column here has room for; the words are in each heading's accessible
 * help, as before, and its accessible name is the whole name. A heading's height is set from its
 * own font to two lines, because a table column header sizes itself to its graphic's one-line
 * height and would otherwise cut the second line off. {@code ResultsWeightsUiTest} reads every
 * heading's rendered text in the real window.
 *
 * <p><strong>No chart is drawn.</strong> The specification makes the bar chart optional and the
 * table the accessibility and export source of truth. A chart would need each mean absolute weight
 * as a number, and the view-model gives the view text only, as it must: reading the numbers back
 * out of their text here would be number parsing in a view. So the chart is not built.
 */
public final class WeightsPane extends VBox {

    /** What follows a heading's name while the table is sorted ascending by its column. */
    public static final String ASCENDING_MARK = " \u25B2";

    /** What follows a heading's name while the table is sorted descending by its column. */
    public static final String DESCENDING_MARK = " \u25BC";

    /** A heading's left and right padding, in pixels; the theme's is 12. */
    static final double HEADING_SIDE_PADDING = 4;

    /** A heading's top and bottom padding, in pixels. */
    static final double HEADING_END_PADDING = 4;

    /** The lines a heading is given room for: a two-word name on two, its arrow after it. */
    static final int HEADING_LINES = 2;

    /** The feature column's width: its longest cell, "m0 (bias term, not ranked)", whole. */
    static final double FEATURE_WIDTH = 220;

    /*
     * THE COLUMNS' WIDTHS.  Each holds its heading's longest word with the arrow after it, on a
     * line of its own if need be -- "Split 1" over the arrow, "deviation" and the arrow on one
     * line -- in the theme's bold 14-pixel font, with the header's 15 pixels of padding and border
     * around the heading's own 8.  Together, with the feature column, they take 1,040 of the
     * table's 1,068 pixels at 1280 by 800, leaving room for the vertical scroll bar.  Measured,
     * not derived: ResultsWeightsUiTest sorts by every column each way and reads every heading.
     */

    /** A split column's width. */
    static final double SPLIT_WIDTH = 90;

    /** "Mean signed"'s width. */
    static final double MEAN_SIGNED_WIDTH = 100;

    /** "Mean absolute"'s width. */
    static final double MEAN_ABSOLUTE_WIDTH = 110;

    /** "Standard deviation"'s width. */
    static final double STANDARD_DEVIATION_WIDTH = 124;

    /** "Sign consistency"'s width. */
    static final double SIGN_CONSISTENCY_WIDTH = 136;

    /** The rank column's width. */
    static final double RANK_WIDTH = 80;

    private final WeightsViewModel weights;

    private final TableView<WeightsRowView> table = new TableView<>();

    private final ObservableList<WeightsRowView> shown = FXCollections.observableArrayList();

    /** The fixed columns' heading buttons, by column; the split headings are rebuilt. */
    private final Map<WeightsColumn, Button> headings = new LinkedHashMap<>();

    private final List<Button> splitHeadings = new ArrayList<>();

    private final TableColumn<WeightsRowView, String> feature;

    private final List<TableColumn<WeightsRowView, String>> statistics = new ArrayList<>();

    /**
     * The view.
     *
     * @param weights the learned feature weights view-model
     */
    public WeightsPane(WeightsViewModel weights) {
        this.weights = Objects.requireNonNull(weights, "weights");
        setSpacing(6);

        Label title = new Label(WeightsViewModel.TITLE);
        title.setId(UiIds.WEIGHTS_TITLE);
        named(title, WeightsViewModel.TITLE);
        Label description = new Label(WeightsViewModel.DESCRIPTION);
        description.setId(UiIds.WEIGHTS_DESCRIPTION);
        description.setWrapText(true);
        named(description, WeightsViewModel.DESCRIPTION);
        Label status =
                Texts.label(
                        UiIds.WEIGHTS_STATUS,
                        weights.statusProperty().get(),
                        "the learned feature weights shown");
        weights.statusProperty().addListener((observable, before, after) -> status.setText(after));

        table.setId(UiIds.WEIGHTS_TABLE);
        named(table, WeightsViewModel.TITLE + ": one row per feature");
        table.setItems(shown);
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        table.setPrefHeight(320);
        table.setPlaceholder(new Label(WeightsViewModel.NO_WEIGHTS));

        feature =
                column(
                        WeightsColumn.FEATURE,
                        "Feature",
                        FEATURE_WIDTH,
                        row ->
                                row.note().isEmpty()
                                        ? row.feature()
                                        : row.feature() + " (" + row.note() + ")");
        statistics.add(
                column(
                        WeightsColumn.MEAN_SIGNED,
                        "Mean signed",
                        MEAN_SIGNED_WIDTH,
                        WeightsRowView::meanSigned));
        statistics.add(
                column(
                        WeightsColumn.MEAN_ABSOLUTE,
                        "Mean absolute",
                        MEAN_ABSOLUTE_WIDTH,
                        WeightsRowView::meanAbsolute));
        statistics.add(
                column(
                        WeightsColumn.STANDARD_DEVIATION,
                        "Standard deviation",
                        STANDARD_DEVIATION_WIDTH,
                        WeightsRowView::standardDeviation));
        statistics.add(
                column(
                        WeightsColumn.SIGN_CONSISTENCY,
                        "Sign consistency",
                        SIGN_CONSISTENCY_WIDTH,
                        WeightsRowView::signConsistency));
        statistics.add(column(WeightsColumn.RANK, "Rank", RANK_WIDTH, WeightsRowView::rank));

        weights.splitHeadingsProperty()
                .addListener((observable, before, after) -> showColumns(after));
        weights.rowsProperty().addListener((observable, before, after) -> shown.setAll(after));
        weights.sortProperty().addListener((observable, before, after) -> showSort(after));
        showColumns(weights.splitHeadingsProperty().get());
        shown.setAll(weights.rowsProperty().get());
        showSort(weights.sortProperty().get());

        getChildren().addAll(title, description, status, table);
    }

    private TableColumn<WeightsRowView, String> column(
            WeightsColumn sortedBy,
            String label,
            double width,
            Function<WeightsRowView, String> cell) {
        TableColumn<WeightsRowView, String> column = new TableColumn<>();
        column.setSortable(false);
        column.setReorderable(false);
        column.setPrefWidth(width);
        column.setCellValueFactory(
                value -> new ReadOnlyStringWrapper(cell.apply(value.getValue())));
        Button heading = heading(label);
        heading.setId(UiIds.weightsSort(sortedBy));
        named(heading, "Sort the learned feature weights by " + label);
        heading.setOnAction(event -> weights.sortBy(sortedBy));
        column.setGraphic(heading);
        HeadingInView.follow(table, column, heading);
        headings.put(sortedBy, heading);
        return column;
    }

    private void showColumns(List<String> splits) {
        splitHeadings.clear();
        List<TableColumn<WeightsRowView, String>> all = new ArrayList<>();
        all.add(feature);
        for (int index = 0; index < splits.size(); index++) {
            int split = index;
            String label = splits.get(index);
            TableColumn<WeightsRowView, String> column = new TableColumn<>();
            column.setSortable(false);
            column.setReorderable(false);
            column.setPrefWidth(SPLIT_WIDTH);
            column.setCellValueFactory(
                    value -> new ReadOnlyStringWrapper(value.getValue().splits().get(split)));
            Button heading = heading(label);
            heading.setId(UiIds.weightsSortSplit(split));
            named(heading, "Sort the learned feature weights by the weight of " + label);
            heading.setOnAction(event -> weights.sortBySplit(split));
            column.setGraphic(heading);
            HeadingInView.follow(table, column, heading);
            splitHeadings.add(heading);
            all.add(column);
        }
        all.addAll(statistics);
        table.getColumns().setAll(all);
        showSort(weights.sortProperty().get());
    }

    private void showSort(WeightsSort sort) {
        for (Map.Entry<WeightsColumn, Button> entry : headings.entrySet()) {
            mark(entry.getValue(), sort.column() == entry.getKey(), sort.descending());
        }
        for (int split = 0; split < splitHeadings.size(); split++) {
            mark(
                    splitHeadings.get(split),
                    sort.column() == WeightsColumn.SPLIT && sort.split() == split,
                    sort.descending());
        }
    }

    /**
     * A column heading: a button that wraps its name onto a second line, centred, with room for
     * that line.
     *
     * @param label the column's name, kept as the button's user data for {@link #mark}
     * @return the heading
     */
    private static Button heading(String label) {
        Button heading = new Button(label);
        heading.setUserData(label);
        heading.setWrapText(true);
        heading.setTextAlignment(TextAlignment.CENTER);
        heading.setPadding(
                new Insets(
                        HEADING_END_PADDING,
                        HEADING_SIDE_PADDING,
                        HEADING_END_PADDING,
                        HEADING_SIDE_PADDING));
        heading.fontProperty().addListener((property, before, font) -> giveRoom(heading, font));
        giveRoom(heading, heading.getFont());
        return heading;
    }

    /*
     * A TABLE COLUMN HEADER IS AS TALL AS ITS GRAPHIC ON ONE LINE.  TableColumnHeader asks its
     * label for prefHeight(-1), the label asks the heading for the same, and a wrapping button
     * asked for its height at no particular width answers for one line -- so a heading that
     * wraps is laid out one line tall and drawn with its second line replaced by "...".  Its
     * minimum height is therefore set to HEADING_LINES lines of its own font, plus its padding:
     * the header row is then that tall, and the second line is drawn.  A line is measured on a
     * Text in that font, rounded up to a whole pixel, and given one pixel more, because the
     * label draws each line snapped to whole pixels: in the bold 14-pixel font a Text line
     * measures 17 pixels and the label's line 18, and a heading given two lines of 17 drew one
     * line and "...".  Measured again whenever the theme's stylesheet gives the heading its font.
     */
    private static void giveRoom(Button heading, Font font) {
        Text line = new Text("X");
        line.setFont(font);
        double lineHeight = Math.ceil(line.getLayoutBounds().getHeight()) + 1;
        heading.setMinHeight(HEADING_LINES * lineHeight + 2 * HEADING_END_PADDING);
    }

    private static void mark(Button heading, boolean sorted, boolean descending) {
        String label = (String) heading.getUserData();
        String mark = !sorted ? "" : descending ? DESCENDING_MARK : ASCENDING_MARK;
        String order = !sorted ? "" : descending ? ", descending" : ", ascending";
        heading.setText(label + mark);
        heading.setAccessibleHelp(
                order.isEmpty()
                        ? "Not sorted by this column. Press to sort ascending."
                        : "Sorted by this column" + order + ". Press to change the order.");
    }
}
