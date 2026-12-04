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

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tier 1's ruling of 2026-12-04 (10f's item 2) in words, and unit 10g round 2's rule for when they
 * are said: a managed Percolator whose manifest claims {@code XML_OUTPUT}, unconfirmed by its
 * probe, in a folder holding {@code &} or {@code <} is told the folder is why Limelight export is
 * unavailable -- the folder, the character and its U+ code; a managed build that claims no XML
 * (3.09, 4.x) is told nothing, wherever it is; a registered build is told only what is known; a
 * build whose probe observed {@code XML_OUTPUT}, {@code "}, {@code >}, {@code '} and a plain path
 * say nothing.
 */
class PercolatorXmlFolderTest {

    private static final String MANAGED_TAIL =
            ", which Percolator copies into its XML results file in a way that makes that file"
                    + " unreadable, so CometGUI cannot use it for Limelight. Searches still run;"
                    + " only the Limelight export is affected. That folder is where CometGUI keeps"
                    + " the tools it installs, inside your user account's application data folder,"
                    + " so its name follows from your home folder's name, and CometGUI has no"
                    + " setting to move it. To export to Limelight, register a Percolator kept in"
                    + " a folder whose path has no '&' or '<' (in the Percolator section), or use"
                    + " CometGUI from a user account whose home folder's name has neither.";

    private static final String REGISTERED_HEAD =
            "Limelight export is unavailable with Percolator 3.05: when CometGUI checked this"
                    + " Percolator, it did not see it write its XML results file. Its ";

    private static final String REGISTERED_TAIL =
            ", and any Percolator that does write that file copies its own path into it in a way"
                    + " that makes the file unreadable. Searches still run; only the Limelight"
                    + " export is affected. To export to Limelight, register a Percolator that"
                    + " writes its XML results file, kept in a folder whose path has no '&' or"
                    + " '<', with a file name that has neither.";

    /** The file-system root, so that no test names an absolute path of this machine. */
    private static final Path ROOT = Path.of("").toAbsolutePath().getRoot();

    private static String at(String relative) {
        return ROOT.resolve(relative).toString();
    }

    private static DeclaredCapability declared(ToolCapability capability, CapabilityEvidence how) {
        return new DeclaredCapability(capability, how, "a test's");
    }

    /**
     * An installed Percolator, as the Tool Manager builds one.
     *
     * @param tool the tool, Percolator but for one test
     * @param origin managed or registered
     * @param relative the executable, under the file-system root
     * @param capabilities what its probe found
     * @param unconfirmed the manifest's claims the probe did not find
     */
    private static ToolOffer installed(
            ToolName tool,
            String version,
            ToolOrigin origin,
            String relative,
            List<DeclaredCapability> capabilities,
            List<DeclaredCapability> unconfirmed) {
        return new ToolOffer(
                tool,
                ToolVersion.parse(version),
                origin,
                ToolInstallState.INSTALLED,
                capabilities,
                List.of(),
                Optional.empty(),
                Optional.of(ROOT.resolve(relative)),
                origin == ToolOrigin.MANAGED ? OptionalLong.of(1000) : OptionalLong.empty(),
                unconfirmed);
    }

    /** What the probe of Percolator 3.07.1 found with its XML unreadable: PSM tables, no XML. */
    private static final List<DeclaredCapability> NO_XML =
            List.of(
                    declared(
                            ToolCapability.PSM_TSV_OUTPUT,
                            CapabilityEvidence.OBSERVED_BY_EXECUTION));

    /** 3.07.1's manifest claims, both unconfirmed: the probe could not read its XML. */
    private static final List<DeclaredCapability> XML_CLAIMED =
            List.of(
                    declared(ToolCapability.XML_OUTPUT, CapabilityEvidence.OBSERVED_BY_EXECUTION),
                    declared(
                            ToolCapability.XML_DECOY_OUTPUT,
                            CapabilityEvidence.OBSERVED_BY_EXECUTION));

    /** A managed 3.07.1 whose XML claims the probe did not confirm. */
    private static Optional<String> claimed(String relative) {
        return PercolatorXmlFolder.limelightUnavailable(
                installed(
                        ToolName.PERCOLATOR,
                        "3.07.1",
                        ToolOrigin.MANAGED,
                        relative,
                        NO_XML,
                        XML_CLAIMED));
    }

    /** A managed 3.09: its manifest claims no XML, so there is no unconfirmed claim. */
    private static Optional<String> noXmlClaimed(String relative) {
        return PercolatorXmlFolder.limelightUnavailable(
                installed(
                        ToolName.PERCOLATOR,
                        "3.09",
                        ToolOrigin.MANAGED,
                        relative,
                        NO_XML,
                        List.of()));
    }

    /** A registered 3.05 whose probe found what it is given. */
    private static Optional<String> registered(
            String relative, List<DeclaredCapability> capabilities) {
        return PercolatorXmlFolder.limelightUnavailable(
                installed(
                        ToolName.PERCOLATOR,
                        "3.05",
                        ToolOrigin.LOCAL,
                        relative,
                        capabilities,
                        List.of()));
    }

    @Test
    @DisplayName(
            "a managed build claiming XML_OUTPUT, unconfirmed, in a folder holding '&' or '<': the"
                    + " folder is the reason -- the folder, the character, its code, and why")
    void managedClaimingXml() {
        assertEquals(
                Optional.of(
                        "Limelight export is unavailable with Percolator 3.07.1: the folder "
                                + at("home/R&D/.local/share/cometgui/tools/percolator/3.07.1/bin")
                                + " holds '&' (U+0026)"
                                + MANAGED_TAIL),
                claimed("home/R&D/.local/share/cometgui/tools/percolator/3.07.1/bin/percolator"));
        assertEquals(
                Optional.of(
                        "Limelight export is unavailable with Percolator 3.07.1: the folder "
                                + at("home/a<b/tools/bin")
                                + " holds '<' (U+003C)"
                                + MANAGED_TAIL),
                claimed("home/a<b/tools/bin/percolator"));
        assertEquals(
                Optional.of(
                        "Limelight export is unavailable with Percolator 3.07.1: the folder "
                                + at("home/x<y&z<&/bin")
                                + " holds '<' (U+003C) and '&' (U+0026)"
                                + MANAGED_TAIL),
                claimed("home/x<y&z<&/bin/percolator"));
        assertEquals(
                Optional.of(
                        "Limelight export is unavailable with Percolator 3.07.1: its file name"
                                + " perc&olator (in "
                                + at("home/user/bin")
                                + ") holds '&' (U+0026)"
                                + MANAGED_TAIL),
                claimed("home/user/bin/perc&olator"));
    }

    @Test
    @DisplayName(
            "a managed build whose manifest claims no XML (3.09, 4.x) says nothing, in any folder:"
                    + " the folder is not why it writes none")
    void managedClaimingNoXml() {
        for (String path :
                List.of(
                        "home/R&D/.local/share/cometgui/tools/percolator/3.09/bin/percolator",
                        "home/a<b/tools/bin/percolator",
                        "home/user/bin/perc&olator",
                        "home/user/bin/percolator")) {
            assertEquals(Optional.empty(), noXmlClaimed(path), path);
        }
        assertEquals(
                Optional.empty(),
                PercolatorXmlFolder.limelightUnavailable(
                        installed(
                                ToolName.PERCOLATOR,
                                "3.07.1",
                                ToolOrigin.MANAGED,
                                "home/R&D/bin/percolator",
                                NO_XML,
                                List.of(
                                        declared(
                                                ToolCapability.XML_DECOY_OUTPUT,
                                                CapabilityEvidence.OBSERVED_BY_EXECUTION)))),
                "an unconfirmed claim of another capability is not a claim of XML_OUTPUT");
    }

    @Test
    @DisplayName(
            "a registered build not seen writing XML: only what is known -- not seen writing it,"
                    + " and its folder or file name holds the character")
    void registeredSaysWhatIsKnown() {
        assertEquals(
                Optional.of(
                        REGISTERED_HEAD
                                + "folder "
                                + at("opt/R&D/bin")
                                + " holds '&' (U+0026)"
                                + REGISTERED_TAIL),
                registered("opt/R&D/bin/percolator", NO_XML));
        assertEquals(
                Optional.of(
                        REGISTERED_HEAD
                                + "folder "
                                + at("opt/a<b")
                                + " holds '<' (U+003C)"
                                + REGISTERED_TAIL),
                registered("opt/a<b/percolator", List.of()));
        assertEquals(
                Optional.of(
                        REGISTERED_HEAD
                                + "file name perc&olator (in "
                                + at("opt/tools")
                                + ") holds '&' (U+0026)"
                                + REGISTERED_TAIL),
                registered("opt/tools/perc&olator", NO_XML));
        List<DeclaredCapability> notObserved = new ArrayList<>(NO_XML);
        notObserved.add(declared(ToolCapability.XML_OUTPUT, CapabilityEvidence.UNVERIFIED));
        assertEquals(
                registered("opt/a<b/percolator", List.of()),
                registered("opt/a<b/percolator", notObserved),
                "an XML_OUTPUT nobody observed is not seen");
        assertEquals(
                registered("opt/a<b/percolator", List.of()),
                registered(
                        "opt/a<b/percolator",
                        List.of(
                                declared(
                                        ToolCapability.XML_DECOY_OUTPUT,
                                        CapabilityEvidence.OBSERVED_BY_EXECUTION))),
                "another observed capability is not XML_OUTPUT");
    }

    @Test
    @DisplayName("a build whose probe observed XML_OUTPUT says nothing, wherever it is")
    void observedSaysNothing() {
        assertEquals(
                Optional.empty(),
                registered(
                        "opt/R&D/bin/percolator",
                        List.of(
                                declared(
                                        ToolCapability.XML_OUTPUT,
                                        CapabilityEvidence.OBSERVED_BY_EXECUTION))));
    }

    @Test
    @DisplayName("'\"', '>', ''' and a plain path say nothing, managed or registered")
    void harmless() {
        for (String path :
                List.of(
                        "home/a\"b/percolator",
                        "home/a>b/perc>olator",
                        "home/o'brien/percolator",
                        "home/user/percolator")) {
            assertEquals(Optional.empty(), claimed(path), path);
            assertEquals(Optional.empty(), registered(path, NO_XML), path);
        }
    }

    @Test
    @DisplayName("another tool, and a build with no installed path, say nothing")
    void notAnInstalledPercolator() {
        assertEquals(
                Optional.empty(),
                PercolatorXmlFolder.limelightUnavailable(
                        installed(
                                ToolName.COMET,
                                "2026.03.0",
                                ToolOrigin.LOCAL,
                                "opt/R&D/comet",
                                List.of(),
                                List.of())));
        assertEquals(
                Optional.empty(),
                PercolatorXmlFolder.limelightUnavailable(
                        new ToolOffer(
                                ToolName.PERCOLATOR,
                                ToolVersion.parse("3.05"),
                                ToolOrigin.LOCAL,
                                ToolInstallState.NOT_INSTALLED,
                                List.of(),
                                List.of(),
                                Optional.empty(),
                                Optional.empty(),
                                OptionalLong.empty())));
    }

    @Test
    @DisplayName("the words alone: a plain path has none")
    void wordsOfAPlainPath() {
        for (ToolOrigin origin : ToolOrigin.values()) {
            assertEquals(
                    Optional.empty(),
                    PercolatorXmlFolder.words(
                            "Percolator 3.07.1", ROOT.resolve("home/user/percolator"), origin));
        }
    }
}
