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

package org.cometgui.ui.viewmodel.results;

import java.util.Objects;

/**
 * What {@link ResultTableViewModel#copy()} produced: the text for the clipboard and what it holds.
 *
 * @param text tab-separated text, a header line of the shown columns' headings and then one line
 *     per copied row, each line ended by {@code \n}; empty when nothing was copied
 * @param rowsCopied how many rows the text holds
 * @param message what was copied and what was not, in words
 */
public record CopyOutcome(String text, int rowsCopied, String message) {

    /**
     * An outcome.
     *
     * @throws NullPointerException if a reference is {@code null}
     */
    public CopyOutcome {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(message, "message");
    }
}
