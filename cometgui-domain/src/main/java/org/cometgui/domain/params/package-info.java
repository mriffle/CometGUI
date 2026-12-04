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
 * Parameter values shared by the Comet and Percolator parameter models: typed scalars, tolerance
 * pairs and the value objects the editors bind to.
 *
 * <p>Filled by phase 06 (Comet parameter model).
 *
 * <p>Phase 08 adds the file-system facts the one validator judges a search against before Comet
 * starts ({@link org.cometgui.domain.params.PreRunFacts}): the FASTA's decoy census ({@code
 * R-DEC-02}) and an existing index's self-description ({@code R-CMT-07}). They are pure values; the
 * readers that take them from files are in {@code org.cometgui.tools.comet}.
 */
package org.cometgui.domain.params;
