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

package org.cometgui.ui.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.cometgui.domain.log.MessageSeverity;
import org.cometgui.ui.viewmodel.SectionId;
import org.cometgui.workflow.state.WorkflowStage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The stable identifiers: their exact spelling, and the property the whole scheme rests on -- that
 * no two controls get the same one.
 *
 * <p>A duplicate identifier does not fail: {@code Scene.lookup} returns whichever node it reaches
 * first, so a test would quietly assert against the wrong control. That is the failure this class
 * exists to make impossible, and it is why the identifiers are derived from the model's own
 * identifiers rather than typed out.
 *
 * <p><strong>What this class does not prove, and where that is proved instead.</strong> Every
 * assertion here is over a value {@link UiIds} <em>generates</em>, and the literals below are a
 * sample: two sections of ten, one stage of eight, one stage filter, one severity. A rename of any
 * identifier outside that sample passes this class, which is what happened when one was injected at
 * sign-off. {@code StableIdentifierPinTest} in this package pins every identifier as a hand-typed
 * literal and fails on a rename, on an unpinned addition and on a collision among the pinned
 * literals. The two are complementary and neither may be deleted: this one covers the null
 * contract, the shape of the identifiers and collisions among the generated values; that one covers
 * their exact spelling, exhaustively.
 */
class UiIdsTest {

    @Test
    @DisplayName("section identifiers are built from SectionId.id()")
    void sectionIdentifiersComeFromTheModel() {
        assertEquals("section-comet-parameters", UiIds.sectionPane(SectionId.COMET_PARAMETERS));
        assertEquals(
                "section-comet-parameters-heading",
                UiIds.sectionHeading(SectionId.COMET_PARAMETERS));
        assertEquals(
                "section-comet-parameters-description",
                UiIds.sectionDescription(SectionId.COMET_PARAMETERS));
        assertEquals(
                "section-comet-parameters-note", UiIds.sectionNote(SectionId.COMET_PARAMETERS));
        assertEquals("nav-comet-parameters", UiIds.navigationEntry(SectionId.COMET_PARAMETERS));
        assertEquals("section-visualisation", UiIds.sectionPane(SectionId.VISUALISATION));
    }

    @Test
    @DisplayName("stepper identifiers are built from WorkflowStage.id()")
    void stepperIdentifiersComeFromTheModel() {
        assertEquals("stage-limelight-xml", UiIds.stepperStage(WorkflowStage.LIMELIGHT_XML));
        assertEquals(
                "stage-limelight-xml-name", UiIds.stepperStageName(WorkflowStage.LIMELIGHT_XML));
        assertEquals(
                "stage-limelight-xml-state", UiIds.stepperStageState(WorkflowStage.LIMELIGHT_XML));
        assertEquals(
                "stage-arrow-results-limelight-xml",
                UiIds.stepperArrow(WorkflowStage.RESULTS, WorkflowStage.LIMELIGHT_XML));
        assertEquals("stage-branch-pdv", UiIds.stepperBranch(WorkflowStage.PDV));
        assertEquals("stage-branch-pdv-from", UiIds.stepperBranchOrigin(WorkflowStage.PDV));
    }

    @Test
    @DisplayName("console filter identifiers are built from the stage and the severity")
    void consoleFilterIdentifiersComeFromTheModel() {
        assertEquals(
                "console-stage-filter-percolator",
                UiIds.consoleStageFilter(WorkflowStage.PERCOLATOR));
        assertEquals(
                "console-severity-filter-stderr",
                UiIds.consoleSeverityFilter(MessageSeverity.STDERR));
        assertEquals("console-stage-filter-all", UiIds.CONSOLE_STAGE_FILTER_ALL);
    }

    @Test
    @DisplayName("a tool row key is lower-case words joined by single hyphens or underscores")
    void toolRowKeyShape() {
        assertEquals("tool-row-comet-2026_02_2-1", UiIds.toolRow("comet-2026_02_2-1"));
        assertEquals("tool-row-percolator-3_07_1-1", UiIds.toolRow("percolator-3_07_1-1"));
        assertEquals("tool-row-a", UiIds.toolRow("a"));
        assertEquals("tool-row-0", UiIds.toolRow("0"));
        assertEquals("tool-row-z9", UiIds.toolRow("z9"));
        assertEquals("tool-row-9_z", UiIds.toolRow("9_z"));
        for (String bad :
                List.of(
                        "",
                        "comet-2026.02.2-1",
                        "-comet",
                        "comet-",
                        "comet_",
                        "comet--1",
                        "comet-_1",
                        "Comet-1",
                        "comet 1",
                        "comet/1",
                        "comet:1",
                        "comet{1",
                        "com\u00e9t")) {
            IllegalArgumentException refused =
                    assertThrows(IllegalArgumentException.class, () -> UiIds.toolRow(bad), bad);
            assertEquals(
                    "not a usable tool row key: \""
                            + bad
                            + "\" (expected lower-case words joined by single hyphens or"
                            + " underscores, such as percolator-3_07_1-1; a dot would be read as a"
                            + " style class by Scene.lookup and the control would never be found)",
                    refused.getMessage());
        }
    }

    @Test
    @DisplayName("no two identifiers collide")
    void noTwoIdentifiersCollide() {
        Set<String> seen = new HashSet<>();
        List<String> all = allIdentifiers();
        for (String id : all) {
            assertTrue(seen.add(id), "duplicate stable identifier: " + id);
            assertTrue(
                    id.equals(id.toLowerCase(Locale.ROOT)) && !id.contains(" "),
                    "identifiers are lower case and unspaced: " + id);
        }
        assertEquals(
                all.size(), seen.size(), "every identifier the interface sets must be distinct");
        assertTrue(
                all.size() >= 80, "the scheme covers every control, not a handful: " + all.size());
    }

    @Test
    @DisplayName("a null argument is rejected rather than producing the identifier \"null\"")
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> UiIds.sectionPane(null));
        assertThrows(NullPointerException.class, () -> UiIds.navigationEntry(null));
        assertThrows(NullPointerException.class, () -> UiIds.stepperStage(null));
        assertThrows(NullPointerException.class, () -> UiIds.stepperArrow(WorkflowStage.PDV, null));
        assertThrows(NullPointerException.class, () -> UiIds.consoleStageFilter(null));
        assertThrows(NullPointerException.class, () -> UiIds.consoleSeverityFilter(null));
    }

    /** Every identifier the interface can set, constants and derived alike. */
    private static List<String> allIdentifiers() {
        List<String> all = new ArrayList<>();
        all.addAll(
                List.of(
                        UiIds.SHELL_ROOT,
                        UiIds.SHELL_HEADER,
                        UiIds.SHELL_TITLE,
                        UiIds.SHELL_SECTION_TITLE,
                        UiIds.HOST_BASELINE_BANNER,
                        UiIds.NAVIGATION,
                        UiIds.NAVIGATION_SEPARATOR,
                        UiIds.CONTENT,
                        UiIds.STAGE_STEPPER,
                        UiIds.STAGE_STEPPER_CORE,
                        UiIds.STAGE_STEPPER_BRANCHES,
                        UiIds.STAGE_STEPPER_RUN_STATE,
                        UiIds.CONSOLE_PANE,
                        UiIds.CONSOLE_TITLE,
                        UiIds.CONSOLE_OUTPUT,
                        UiIds.CONSOLE_SUMMARY,
                        UiIds.CONSOLE_FILTERS,
                        UiIds.CONSOLE_STAGE_FILTER,
                        UiIds.CONSOLE_STAGE_FILTER_ALL,
                        UiIds.CONSOLE_SEVERITY_FILTER,
                        UiIds.CONSOLE_CLEAR,
                        UiIds.CONSOLE_COPY));
        for (SectionId section : SectionId.displayOrder()) {
            all.add(UiIds.sectionPane(section));
            all.add(UiIds.sectionHeading(section));
            all.add(UiIds.sectionDescription(section));
            all.add(UiIds.sectionNote(section));
            all.add(UiIds.navigationEntry(section));
        }
        for (WorkflowStage stage : WorkflowStage.values()) {
            all.add(UiIds.stepperStage(stage));
            all.add(UiIds.stepperStageName(stage));
            all.add(UiIds.stepperStageState(stage));
            all.add(UiIds.consoleStageFilter(stage));
            for (WorkflowStage predecessor : stage.predecessors()) {
                all.add(UiIds.stepperArrow(predecessor, stage));
            }
        }
        for (List<WorkflowStage> branch : WorkflowStage.downstreamBranches()) {
            all.add(UiIds.stepperBranch(branch.get(0)));
            all.add(UiIds.stepperBranchOrigin(branch.get(0)));
        }
        for (MessageSeverity severity : MessageSeverity.values()) {
            all.add(UiIds.consoleSeverityFilter(severity));
        }
        return List.copyOf(all);
    }

    @Test
    @DisplayName("a parameter name that is not letters, digits and underscores is refused, quoted")
    void parameterNamesAreChecked() {
        for (String unusable :
                List.of("", "fragment.bin", "a b", "x-y", "[COMET_ENZYME_INFO]", "é")) {
            IllegalArgumentException refused =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> UiIds.parameterControl(UiIds.Surface.ADVANCED, unusable),
                            () -> "\"" + unusable + "\" must be refused");
            assertEquals(
                    "not a usable parameter name for an identifier: \""
                            + unusable
                            + "\" (expected letters, digits and underscores, as Comet spells a"
                            + " parameter)",
                    refused.getMessage());
        }
        assertEquals(
                "ess-Az09_",
                UiIds.parameterControl(UiIds.Surface.ESSENTIALS, "Az09_"),
                "every class of usable character, at both ends");
        assertEquals(
                "adv-aZ9_0z",
                UiIds.parameterControl(UiIds.Surface.ADVANCED, "aZ9_0z"),
                "the other ends of each range");
        assertThrows(
                NullPointerException.class, () -> UiIds.parameterControl(null, "decoy_prefix"));
        assertThrows(
                NullPointerException.class,
                () -> UiIds.parameterControl(UiIds.Surface.ESSENTIALS, null));
    }

    @Test
    @DisplayName("a residue is A to Z, and a position is not negative")
    void residuesAndPositionsAreChecked() {
        for (char outside : new char[] {'a', '@', '[', '^', '$'}) {
            IllegalArgumentException refused =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    UiIds.variableModResidue(
                                            UiIds.Surface.ESSENTIALS, "variable_mod01", outside));
            assertEquals("a residue letter is A to Z, not '" + outside + "'", refused.getMessage());
        }
        assertEquals(
                "ess-variable_mod01-residue-A",
                UiIds.variableModResidue(UiIds.Surface.ESSENTIALS, "variable_mod01", 'A'));
        assertEquals(
                "ess-variable_mod01-residue-Z",
                UiIds.variableModResidue(UiIds.Surface.ESSENTIALS, "variable_mod01", 'Z'));
        IllegalArgumentException negative =
                assertThrows(IllegalArgumentException.class, () -> UiIds.summaryEntry(-1));
        assertEquals("a position is 0 or more, not -1", negative.getMessage());
        assertThrows(IllegalArgumentException.class, () -> UiIds.spectrumRemove(-2));
        assertEquals("ess-spectrum-0", UiIds.spectrum(0));
    }
}
