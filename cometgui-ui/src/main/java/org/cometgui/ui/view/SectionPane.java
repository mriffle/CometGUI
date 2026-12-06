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

package org.cometgui.ui.view;

import static org.cometgui.ui.controls.AccessibleControls.named;

import java.util.Objects;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.cometgui.ui.controls.UiIds;
import org.cometgui.ui.viewmodel.SectionId;

/**
 * One navigation section's pane: a heading and the section's own description, then what the section
 * holds.
 *
 * <p>Nine of these exist, one per {@link SectionId}. Every one is given its content by the shell:
 * {@link SectionId#RUN} hosts the stage stepper and the Run control, {@link
 * SectionId#COMET_PARAMETERS} the parameter editor, {@link SectionId#PERCOLATOR} the Percolator
 * section, {@link SectionId#RESULTS} the Results section, {@link SectionId#VISUALISATION} the
 * Visualisation section, {@link SectionId#LIMELIGHT} the Limelight section, {@link
 * SectionId#PROVENANCE} the Provenance section, {@link SectionId#CONSOLE} the console and {@link
 * SectionId#TOOL_MANAGER} the tool list. All arrive through {@link #addContent(Node)} rather than
 * through a subclass, because a section pane differs from another only in what it holds, and nine
 * near-identical classes would be nine places for the heading and the description to drift apart.
 *
 * <p>The heading and the description are the section's own {@link SectionId#title()} and {@link
 * SectionId#description()}: what the section holds, after the specification's information
 * architecture, read from the model rather than retyped into a view.
 *
 * <p><strong>No development note.</strong> Until Phase 16 each pane also carried a note naming the
 * project phase that built it ("This section is live: phase 08 ..."), one of them false; a user has
 * no use for the project's history, so the pane shows only the heading, the description and the
 * section's content (agent review AR-04, the owner's answer of 2026-12-05).
 */
public final class SectionPane extends VBox {

    private final SectionId section;

    /**
     * The pane for one section.
     *
     * @param section the section this pane shows
     * @throws NullPointerException if {@code section} is {@code null}
     */
    public SectionPane(SectionId section) {
        this.section = Objects.requireNonNull(section, "section");
        setId(UiIds.sectionPane(section));
        setSpacing(8);
        setPadding(new Insets(12));

        Label heading = new Label(section.title());
        heading.setId(UiIds.sectionHeading(section));
        named(heading, section.title() + " section");

        Label description = new Label(section.description());
        description.setId(UiIds.sectionDescription(section));
        description.setWrapText(true);
        named(description, section.description());

        getChildren().addAll(heading, description);
    }

    /**
     * The section this pane shows.
     *
     * @return the section, never {@code null}
     */
    public SectionId section() {
        return section;
    }

    /**
     * Appends content below the description.
     *
     * @param content the node to add
     * @throws NullPointerException if {@code content} is {@code null}
     */
    public void addContent(Node content) {
        getChildren().add(Objects.requireNonNull(content, "content"));
    }
}
