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
 * Parsers for the Percolator PSM, peptide and weights outputs, including the missing-value and NaN
 * q-value policy and malformed-file handling.
 *
 * <p>The one home of Percolator output parsing (phase 09, design decision P9-3): {@link
 * org.cometgui.results.parser.ResultTableReader} for the target and decoy PSM and peptide tables,
 * {@link org.cometgui.results.parser.WeightsReader} for the learned weights. Phase 10's store,
 * tables and weights view build on these rather than on a second set. The pout XML document is not
 * read here; {@code org.cometgui.tools.percolator.PoutDocument} is its one reader.
 */
package org.cometgui.results.parser;
