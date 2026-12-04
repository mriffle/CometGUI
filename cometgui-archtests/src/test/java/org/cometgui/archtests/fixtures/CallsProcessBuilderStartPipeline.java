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

package org.cometgui.archtests.fixtures;

import java.io.IOException;
import java.util.List;

/**
 * Starts a pipeline of processes through the static {@code ProcessBuilder.startPipeline}.
 *
 * <p>A third route to a running process, and the one most likely to be missed by a rule written
 * against the constructor alone: nothing here calls {@code new ProcessBuilder(...)}.
 */
public final class CallsProcessBuilderStartPipeline {

    private CallsProcessBuilderStartPipeline() {}

    /**
     * @param stages the pipeline stages, built elsewhere
     * @return the started processes this class has no business starting
     * @throws IOException if the pipeline cannot be started
     */
    static List<Process> shortcut(List<ProcessBuilder> stages) throws IOException {
        return ProcessBuilder.startPipeline(stages);
    }
}
