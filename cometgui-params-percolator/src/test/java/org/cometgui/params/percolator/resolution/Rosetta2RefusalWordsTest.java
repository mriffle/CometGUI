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

package org.cometgui.params.percolator.resolution;

import static org.cometgui.params.percolator.resolution.Offers.inferred;
import static org.cometgui.params.percolator.resolution.Offers.local309;
import static org.cometgui.params.percolator.resolution.Offers.managed;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import org.cometgui.domain.tools.LoaderDiagnostic;
import org.cometgui.domain.tools.ProbeFailureKind;
import org.cometgui.domain.tools.Rosetta2Requirement;
import org.cometgui.domain.tools.Rosetta2Status;
import org.cometgui.domain.tools.ToolCapability;
import org.cometgui.domain.tools.ToolInstallState;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.domain.tools.ToolVersion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * {@code D-004} in the Percolator section: a build the Tool Manager refused for want of Rosetta 2
 * is said to need Rosetta 2, with Apple's command to install it, where the section explains why
 * Limelight conversion is unavailable -- never only "this computer does not meet its host
 * requirements".
 *
 * <p>The Mac with Apple silicon as the Tool Manager offers it there: 3.07.1 is the macOS x86-64
 * build, refused with {@link Rosetta2Requirement#diagnostic}'s refusal, and 3.09 is the native
 * build, which writes no XML. The words are asserted literally.
 */
@DisplayName("a build refused for want of Rosetta 2, in the Percolator section's words")
class Rosetta2RefusalWordsTest {

    private static final Set<DownstreamStage> LIMELIGHT =
            Set.of(DownstreamStage.LIMELIGHT_CONVERSION);

    private static final String UNAVAILABLE =
            "Limelight conversion is unavailable: no Percolator that can be used on this computer"
                    + " has been observed to have XML_OUTPUT, and the Limelight converter reads"
                    + " the Percolator XML that XML_OUTPUT writes.";

    private static final String RUNS_UNDER_ROSETTA_2 =
            " Percolator 3.07.1 declares XML_OUTPUT but cannot be used here: Percolator 3.07.1 is"
                    + " built for Intel (x86-64) Macs, so on this Mac with Apple silicon it runs"
                    + " only under Apple's Rosetta 2, and ";

    private static final String HOW_TO_INSTALL =
            " To install Rosetta 2, open Terminal and run: softwareupdate --install-rosetta (it"
                    + " may ask you to agree to Apple's licence and for your password).";

    /** 3.07.1 for macOS x86-64 on Apple silicon, refused with this diagnostic. */
    private static ToolOffer refused3071(LoaderDiagnostic diagnostic) {
        return new ToolOffer(
                ToolName.PERCOLATOR,
                ToolVersion.parse("3.07.1"),
                ToolOrigin.MANAGED,
                ToolInstallState.HOST_REQUIREMENTS_NOT_MET,
                inferred(List.of(ToolCapability.XML_OUTPUT, ToolCapability.XML_DECOY_OUTPUT)),
                List.of(),
                Optional.of(diagnostic),
                Optional.empty(),
                OptionalLong.of(2_798_963L));
    }

    private static ToolOffer native309() {
        return managed("3.09", ToolInstallState.INSTALLED, List.of(), List.of());
    }

    private static String limelightExplanation(ToolOffer refused) {
        return PercolatorResolver.resolve(List.of(native309(), refused), LIMELIGHT)
                .availability(DownstreamStage.LIMELIGHT_CONVERSION)
                .explanation()
                .orElseThrow();
    }

    @Test
    @DisplayName("Rosetta 2 not installed: Apple silicon, Rosetta 2, and Apple's command")
    void absent() {
        ToolOffer refused =
                refused3071(
                        Rosetta2Requirement.diagnostic(
                                "percolator", Rosetta2Status.ABSENT, List.of("Percolator 3.09")));

        assertEquals(
                UNAVAILABLE + RUNS_UNDER_ROSETTA_2 + "Rosetta 2 is not installed." + HOW_TO_INSTALL,
                limelightExplanation(refused));
    }

    @Test
    @DisplayName("could not tell: what could not be checked, and still how to install")
    void couldNotTell() {
        ToolOffer refused =
                refused3071(
                        Rosetta2Requirement.diagnostic(
                                "percolator", Rosetta2Status.UNDETERMINED, List.of()));

        assertEquals(
                UNAVAILABLE
                        + RUNS_UNDER_ROSETTA_2
                        + "CometGUI could not confirm that Rosetta 2 is installed: its check,"
                        + " running /usr/bin/arch -x86_64 /usr/bin/true, gave no clear answer."
                        + HOW_TO_INSTALL,
                limelightExplanation(refused));
    }

    @Test
    @DisplayName("the register-local action the section shows carries the same words")
    void compatibilityActionCarriesTheWords() {
        ToolOffer refused =
                refused3071(
                        Rosetta2Requirement.diagnostic(
                                "percolator", Rosetta2Status.ABSENT, List.of()));

        CompatibilityAction action =
                CompatibilityAction.forStage(
                        List.of(native309(), refused, local309()),
                        DownstreamStage.LIMELIGHT_CONVERSION);

        assertEquals(
                "No Percolator that can be used on this computer has been observed to have"
                        + " XML_OUTPUT, so CometGUI offers no Percolator rerun for Limelight. "
                        + UNAVAILABLE
                        + RUNS_UNDER_ROSETTA_2
                        + "Rosetta 2 is not installed."
                        + HOW_TO_INSTALL
                        + " "
                        + StageRemedy.REGISTER_LOCAL_BINARY.text(),
                action.explanation());
    }

    @Test
    @DisplayName("any other refusal keeps its own words")
    void otherRefusalUnchanged() {
        ToolOffer refused =
                refused3071(
                        new LoaderDiagnostic(
                                ProbeFailureKind.MISSING_SYMBOL_VERSION,
                                "libc.so.6",
                                Optional.of("GLIBC_2.34"),
                                Optional.of("GLIBC_2.28"),
                                List.of()));

        assertEquals(
                UNAVAILABLE
                        + " Percolator 3.07.1 declares XML_OUTPUT but cannot be used here: this"
                        + " computer does not meet its host requirements.",
                limelightExplanation(refused));
    }
}
