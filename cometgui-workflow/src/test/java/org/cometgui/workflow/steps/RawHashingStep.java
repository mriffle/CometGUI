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

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import org.cometgui.workflow.engine.StepAction;
import org.cometgui.workflow.engine.StepContext;
import org.cometgui.workflow.engine.StepDeclaration;
import org.cometgui.workflow.engine.StepFailedException;

/**
 * A step with every file of a directory -- the raw outputs -- hashed here, independently of the
 * engine, just before and just after it runs, so a test can prove the step changed no byte.
 *
 * @param step the step
 * @param directory the directory whose files are hashed
 * @param before each file's SHA-256 before the step, by name; filled when it runs
 * @param after the same, after it, even when it fails
 */
record RawHashingStep(
        StepAction step, Path directory, Map<String, String> before, Map<String, String> after)
        implements StepAction {

    @Override
    public StepDeclaration declaration() {
        return step.declaration();
    }

    @Override
    public void execute(StepContext context)
            throws StepFailedException, IOException, InterruptedException {
        for (String name : RunEvidence.listing(directory)) {
            before.put(name, RealComet.sha256(directory.resolve(name)));
        }
        try {
            step.execute(context);
        } finally {
            for (String name : RunEvidence.listing(directory)) {
                after.put(name, RealComet.sha256(directory.resolve(name)));
            }
        }
    }
}
