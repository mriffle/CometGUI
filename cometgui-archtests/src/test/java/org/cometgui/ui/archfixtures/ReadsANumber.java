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

package org.cometgui.ui.archfixtures;

import java.math.BigDecimal;
import org.cometgui.params.comet.value.Numbers;

/** Reads a parameter's number itself instead of handing the text to the model. */
public final class ReadsANumber {

    private ReadsANumber() {}

    static BigDecimal tolerance(String text) {
        return Numbers.decimal("peptide_mass_tolerance_lower", "value", text);
    }
}
