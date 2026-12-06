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

import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Brings a table's heading button into view when it takes the keyboard focus (agent review defect
 * AR-03, Phase 16).
 *
 * <p>Both tables of the Results section put a button in each column heading, so that a sort is
 * reached with Tab and announced like any other action. A table wider than its visible width
 * scrolls sideways on its own, inside the section; the section's scroll pane already scrolls a
 * control reached by Tab into view up and down, but it cannot scroll sideways (it fits its content
 * to its width), and the table does not move when the focus enters one of its headings. So, at 1280
 * by 800 after a run, Tab from the q-value heading reached the PEP heading beyond the table's right
 * edge, only the edge of its focus ring showing.
 *
 * <p>When a heading takes the focus and does not lie wholly inside the table's visible width --
 * inside its insets, less the vertical scroll bar when that shows -- the table is asked to scroll
 * to the heading's column ({@link TableView#scrollToColumn}). A heading already in view moves
 * nothing, so moving the focus along the headings does not make the table jump.
 */
final class HeadingInView {

    /** How far a heading may lie past the visible edge, in pixels, and still count as in view. */
    private static final double SLACK = 0.5;

    private HeadingInView() {}

    /**
     * Keeps one column's heading in view whenever it takes the focus.
     *
     * @param <S> the table's row type
     * @param table the table
     * @param column the column whose graphic the heading is
     * @param heading the heading button
     */
    static <S> void follow(TableView<S> table, TableColumn<S, ?> column, Node heading) {
        heading.focusedProperty()
                .addListener(
                        (observable, before, focused) -> {
                            if (focused && !whollyShown(table, heading)) {
                                table.scrollToColumn(column);
                            }
                        });
    }

    /**
     * Whether a heading lies wholly inside the table's visible width.
     *
     * @param table the table
     * @param heading one of its headings
     * @return {@code true} if no part of it is scrolled out of sight sideways
     */
    static boolean whollyShown(TableView<?> table, Node heading) {
        Bounds shown = heading.localToScene(heading.getLayoutBounds());
        Bounds area = table.localToScene(table.getLayoutBounds());
        Insets insets = table.getInsets();
        double left = area.getMinX() + insets.getLeft();
        double right = area.getMaxX() - insets.getRight() - verticalBarWidth(table);
        return shown.getMinX() >= left - SLACK && shown.getMaxX() <= right + SLACK;
    }

    private static double verticalBarWidth(TableView<?> table) {
        for (Node node : table.lookupAll(".scroll-bar")) {
            if (node instanceof ScrollBar bar
                    && bar.getOrientation() == Orientation.VERTICAL
                    && bar.isVisible()) {
                return bar.getWidth();
            }
        }
        return 0;
    }
}
