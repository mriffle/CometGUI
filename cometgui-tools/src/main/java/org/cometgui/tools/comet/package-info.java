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
 * Comet adapter: per-spectrum-file invocation with distinct -N base names, output containment,
 * decoy validation and PIN merging.
 *
 * <p><strong>Phase 05 unit 7 landed the capability probe</strong>: {@code CometCapabilityProbe},
 * which makes the binary write its own default and complete parameter files and reads what it
 * declared, plus {@code R-TOOL-02}'s Thermo companion rule as a lookup over manifest data. The
 * search invocation itself is still phase 08's.
 *
 * <p><strong>Phase 08 unit 3 landed the pre-run readers</strong>: {@code FastaDecoyScanner}, which
 * streams a FASTA into its decoy census ({@code R-DEC-02}), and {@code CometIndexHeaderReader},
 * which reads an existing {@code .idx} file's self-description ({@code R-CMT-07}). Both return pure
 * values of {@code org.cometgui.domain.params}, which the one validator judges.
 *
 * <p><strong>Phase 08 unit 4 landed the search adapter</strong>: {@code CometSearchCommands}, one
 * command per spectrum file with {@code -N} into the run and never two inputs on one command line;
 * {@code CometIndexCommand}, the {@code -i}/{@code -j} build through a link inside the cache;
 * {@code CometPepXmlValidator} and {@code CometPinValidator}, the per-file output checks with
 * {@code R-DEC-04}'s decoy check; and {@code PinMerger}, the merge into {@code merged.pin}. All PIN
 * reading goes through the one parser, {@code PinReader}, whose rules {@code PinHeader} begins.
 *
 * <p><strong>Phase 11 unit 4 landed the pepXML search-hit reader</strong> the mzTab exporter reads
 * from: {@code PepXmlSearchHitReader}, which streams a Comet pepXML through the validator's
 * hardened factory to a {@code PepXmlVisitor} one spectrum query at a time, carrying every value as
 * the file's text and refusing, by file, line, query and hit, anything it cannot represent exactly;
 * and {@code PepXmlHitIndex}, the join Percolator's {@code PSMId} needs: scan, charge and the hit's
 * 1-based position, which is not its {@code hit_rank} (P11-13).
 *
 * <p><strong>Phase 16 unit 4d, specification revision 22</strong>: {@code PinMerger} leaves out a
 * row that repeats an earlier row of its file -- Comet listing one candidate twice for a spectrum
 * -- and lists it in {@code PinMergeRecord#dropped()}; {@code PepXmlHitRemoval} writes the copy of
 * a Comet pepXML without those rows' hits that the Limelight converter is given.
 */
package org.cometgui.tools.comet;
