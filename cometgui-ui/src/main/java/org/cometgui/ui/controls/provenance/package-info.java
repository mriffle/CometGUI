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

/**
 * The Provenance section's pane (phase 13, work unit 5): {@link
 * org.cometgui.ui.controls.provenance.ProvenancePane}, over {@code
 * org.cometgui.ui.viewmodel.provenance.ProvenanceViewModel}. Every control only calls the
 * view-model; nothing is read, parsed, hashed, written or launched from here. The pane puts what a
 * copy returned on the system clipboard, which only the interface can reach.
 */
package org.cometgui.ui.controls.provenance;
