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

package org.cometgui.domain.tools;

/**
 * Asks this Mac whether Rosetta 2 is installed ({@code D-004}).
 *
 * <p>The port. The one real implementation, {@code org.cometgui.install.probe.Rosetta2Probe}, runs
 * {@link Rosetta2Status#CHECK_COMMAND} through the product's process service; tests use fakes. It
 * is never asked directly: {@link Rosetta2Requirement} decides whether it is asked at all, which is
 * only on Apple silicon and only for something that runs under Rosetta 2.
 */
@FunctionalInterface
public interface Rosetta2Detector {

    /**
     * The detector for a composition that was given no real one: it checks nothing and answers
     * {@link Rosetta2Status#UNDETERMINED}, so a translated build is refused rather than assumed to
     * run. It is never {@link Rosetta2Status#PRESENT}.
     */
    Rosetta2Detector NOT_CHECKED = () -> Rosetta2Status.UNDETERMINED;

    /**
     * Checks, now. Each call checks again: Rosetta 2 can be installed while the application runs.
     *
     * <p>Never throws for a check that could not be made; that is {@link
     * Rosetta2Status#UNDETERMINED}.
     *
     * @return the answer, never {@code null}
     */
    Rosetta2Status detect();
}
