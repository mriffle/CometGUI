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

package org.cometgui.ui.viewmodel;

import java.util.Objects;
import org.cometgui.domain.tools.CapabilityEvidence;
import org.cometgui.domain.tools.ToolCapability;
import org.cometgui.domain.tools.ToolName;

/**
 * The one place a tool, a capability or a capability's evidence is put into the words a person
 * reads or hears.
 *
 * <p>The domain's identifiers -- {@code limelight-converter}, {@code XML_DECOY_OUTPUT}, {@code
 * observed-by-execution} -- are stable keys for the manifest, the tool cache and the provenance
 * record, and they stay exactly that. A scientist reading the Tool Manager, or a screen reader
 * announcing one of its buttons, is given the names the user guide uses (Comet, Percolator, PDV,
 * the Limelight converter: {@code docs/tool_manager.rst}'s first sentence and the guide's {@code
 * percolator}, {@code pdv} and {@code limelight} pages) and a short phrase for each capability and
 * each kind of evidence. Agent review defect AR-05 (Phase 16) found the identifiers shown instead.
 *
 * <p>Each method is a switch with no default arm, so a tool, capability or evidence added to the
 * domain fails to compile here rather than reaching a person as a code; {@code ToolWordsTest} also
 * reads every constant the domain defines and requires words for it.
 *
 * <p>No phrase holds a comma or a parenthesis: a row lists its capabilities separated by commas,
 * each followed by its evidence in parentheses, and a phrase that held either would make that list
 * ambiguous. And no evidence phrase but the one for {@link
 * CapabilityEvidence#OBSERVED_BY_EXECUTION} claims anything was seen to work -- the rule {@link
 * CapabilityEvidence} states for every word this application says about a capability.
 */
public final class ToolWords {

    private ToolWords() {}

    /**
     * A tool's name as the user guide writes it.
     *
     * @param tool the tool
     * @return {@code "Comet"}, {@code "Percolator"}, {@code "PDV"} or {@code "Limelight converter"}
     * @throws NullPointerException if {@code tool} is {@code null}
     */
    public static String tool(ToolName tool) {
        Objects.requireNonNull(tool, "tool");
        return switch (tool) {
            case COMET -> "Comet";
            case PERCOLATOR -> "Percolator";
            case PDV -> "PDV";
            case LIMELIGHT_CONVERTER -> "Limelight converter";
        };
    }

    /**
     * What a capability lets the build do, in a short phrase that starts in lower case so that it
     * reads on after {@code "Capabilities: "}.
     *
     * @param capability the capability
     * @return for example {@code "writes decoys into Percolator XML"}
     * @throws NullPointerException if {@code capability} is {@code null}
     */
    public static String capability(ToolCapability capability) {
        Objects.requireNonNull(capability, "capability");
        return switch (capability) {
            case XML_OUTPUT -> "writes Percolator XML";
            case XML_DECOY_OUTPUT -> "writes decoys into Percolator XML";
            case PSM_TSV_OUTPUT -> "writes a table of PSM results";
            case PEPTIDE_TSV_OUTPUT -> "writes a table of peptide results";
            case DECOY_OUTPUT -> "writes decoy results";
            case WEIGHTS_OUTPUT -> "writes its learned feature weights";
            case THREAD_OPTION -> "can use several threads";
            case SEED_OPTION -> "takes a random seed";
            case TEST_FDR_OPTION -> "takes a test FDR threshold";
            case TRAIN_FDR_OPTION -> "takes a training FDR threshold";
            case MAX_ITERATIONS_OPTION -> "takes a limit on training iterations";
            case NO_ANALYTICS_OPTION -> "can be told not to send usage data";
            case PEPXML_OUTPUT -> "writes pepXML";
            case PIN_OUTPUT -> "writes the PIN file Percolator reads";
            case COMPLETE_PARAMS_QUERY -> "lists all of its parameters";
            case THERMO_RAW_WINDOWS -> "reads Thermo RAW files on Windows";
            case FRAGMENT_ION_INDEX -> "can search with a fragment ion index";
            case PEPTIDE_INDEX -> "can search with a peptide index";
            case SCAN_RANGE -> "can search a range of scans";
            case OUTPUT_BASENAME -> "can name its output files";
        };
    }

    /**
     * How a capability is known, in a short phrase read in parentheses after it.
     *
     * @param evidence the evidence
     * @return for example {@code "observed by running it"}
     * @throws NullPointerException if {@code evidence} is {@code null}
     */
    public static String evidence(CapabilityEvidence evidence) {
        Objects.requireNonNull(evidence, "evidence");
        return switch (evidence) {
            case OBSERVED_BY_EXECUTION -> "observed by running it";
            case INFERRED_FROM_ARTEFACT_BYTES ->
                    "inferred from the downloaded file without running it";
            case UNVERIFIED -> "claimed but not checked";
        };
    }
}
