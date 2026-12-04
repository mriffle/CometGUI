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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import org.cometgui.domain.testing.Nulls;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Tests for {@link ToolOffer}.
 *
 * <p>An offer is what the Tool Manager renders, so the assertions here are about what it refuses to
 * represent: a capability belonging to another tool, the same capability answered twice, an
 * advisory identifier a test could not tell apart, and an installed tool the application cannot
 * point at.
 *
 * <p><strong>Every rejection is graded over every install state.</strong> None of these rules
 * depends on the state -- a capability of the wrong tool is wrong whether the tool is installed,
 * failed or unavailable here -- so pinning the state at one constant would leave the state axis
 * untested, which is exactly the shape that let a blank-note rule be switched off for a single enum
 * constant in {@link DeclaredCapability} and still pass 108 tests. The one rule that <em>does</em>
 * depend on the state is the installed-path requirement, and it is graded on both sides of that
 * dependency.
 */
class ToolOfferTest {

    private static final ToolVersion PERCOLATOR_3_07_1 = ToolVersion.parse("3.07.1");

    private static final DeclaredCapability XML_OBSERVED =
            new DeclaredCapability(
                    ToolCapability.XML_OUTPUT,
                    CapabilityEvidence.OBSERVED_BY_EXECUTION,
                    "executed on linux-x86-64 by phase 00 and phase 05");

    private static final DeclaredCapability XML_DECOY_OBSERVED =
            new DeclaredCapability(
                    ToolCapability.XML_DECOY_OUTPUT,
                    CapabilityEvidence.OBSERVED_BY_EXECUTION,
                    "executed on linux-x86-64 by phase 05 with -X -Z");

    private static final ToolAdvisory PEP_REGRESSOR =
            new ToolAdvisory(
                    "percolator.pep-regressor-changed-in-3-08",
                    "3.07.1 predates 3.08's change of default PEP regressor to I-splines.");

    /**
     * The download size a MANAGED offer must carry in a given state: present in every state but the
     * one where this host has no artefact to fetch. Hand-typed, not derived from the rule under
     * test.
     */
    private static OptionalLong sizeFor(ToolInstallState state) {
        return state == ToolInstallState.UNAVAILABLE_ON_THIS_PLATFORM
                ? OptionalLong.empty()
                : OptionalLong.of(946303L);
    }

    /** An installed path has to be present when the state is INSTALLED, so states differ here. */
    private static Optional<Path> pathFor(ToolInstallState state) {
        return state == ToolInstallState.INSTALLED
                ? Optional.of(Path.of("cometgui-tools", "percolator").toAbsolutePath())
                : Optional.empty();
    }

    /** The reason a FAILED offer must carry and any other must not. Hand-typed. */
    private static final String REASON =
            "install step 1, DOWNLOAD_TO_TEMPORARY_FILE, failed: the pinned artefact is no longer"
                    + " available upstream";

    /** A failure reason is required exactly when the state is FAILED, so states differ here. */
    private static Optional<String> reasonFor(ToolInstallState state) {
        return state == ToolInstallState.FAILED ? Optional.of(REASON) : Optional.empty();
    }

    private static ToolOffer offer(
            ToolInstallState state,
            List<DeclaredCapability> capabilities,
            List<ToolAdvisory> advisories,
            Optional<Path> installedPath) {
        return new ToolOffer(
                ToolName.PERCOLATOR,
                PERCOLATOR_3_07_1,
                ToolOrigin.MANAGED,
                state,
                capabilities,
                advisories,
                Optional.empty(),
                installedPath,
                sizeFor(state),
                List.of(),
                Optional.empty(),
                Optional.empty(),
                reasonFor(state));
    }

    @Nested
    @DisplayName("what an offer carries")
    class Contents {

        @Test
        @DisplayName("an installed Percolator keeps everything the Tool Manager renders")
        void anInstalledOfferKeepsItsParts() {
            Path installed =
                    Path.of("cometgui-tools", "percolator", "3.07.1", "percolator")
                            .toAbsolutePath();

            ToolOffer offer =
                    new ToolOffer(
                            ToolName.PERCOLATOR,
                            PERCOLATOR_3_07_1,
                            ToolOrigin.MANAGED,
                            ToolInstallState.INSTALLED,
                            List.of(XML_OBSERVED, XML_DECOY_OBSERVED),
                            List.of(PEP_REGRESSOR),
                            Optional.empty(),
                            Optional.of(installed),
                            OptionalLong.of(946303L));

            assertAll(
                    () -> assertEquals(ToolName.PERCOLATOR, offer.tool()),
                    () -> assertEquals("3.07.1", offer.version().text()),
                    () -> assertEquals(ToolOrigin.MANAGED, offer.origin()),
                    () -> assertEquals(ToolInstallState.INSTALLED, offer.state()),
                    () ->
                            assertEquals(
                                    List.of(XML_OBSERVED, XML_DECOY_OBSERVED),
                                    offer.capabilities()),
                    () -> assertEquals(List.of(PEP_REGRESSOR), offer.advisories()),
                    () -> assertEquals(Optional.empty(), offer.loaderDiagnostic()),
                    () -> assertEquals(Optional.of(installed), offer.installedPath()));
        }

        @Test
        @DisplayName("an offer that will not run here carries the diagnostic that says why")
        void anUnrunnableOfferCarriesItsDiagnostic() {
            LoaderDiagnostic diagnostic =
                    new LoaderDiagnostic(
                            ProbeFailureKind.MISSING_SYMBOL_VERSION,
                            "libc.so.6",
                            Optional.of("GLIBC_2.38"),
                            Optional.of("GLIBC_2.36"),
                            List.of("install Percolator 3.07.1, which needs only GLIBC_2.34"));

            ToolOffer offer =
                    new ToolOffer(
                            ToolName.PERCOLATOR,
                            ToolVersion.parse("3.09"),
                            ToolOrigin.MANAGED,
                            ToolInstallState.HOST_REQUIREMENTS_NOT_MET,
                            List.of(),
                            List.of(),
                            Optional.of(diagnostic),
                            Optional.empty(),
                            OptionalLong.of(640512L));

            assertAll(
                    () -> assertEquals(ToolInstallState.HOST_REQUIREMENTS_NOT_MET, offer.state()),
                    () ->
                            assertEquals(
                                    "This build cannot run on this host: libc.so.6 on this host"
                                            + " does not provide a symbol version this build"
                                            + " needs."
                                            + " Required: GLIBC_2.38."
                                            + " Available on this host: GLIBC_2.36."
                                            + " Alternatives: install Percolator 3.07.1, which"
                                            + " needs only GLIBC_2.34.",
                                    offer.loaderDiagnostic().orElseThrow().message()));
        }

        @ParameterizedTest(name = "[{index}] {0}")
        @EnumSource(ToolOrigin.class)
        @DisplayName("a local binary is an offer like any other, with no artefact behind it")
        void anyOriginIsAnOffer(ToolOrigin origin) {
            ToolOffer offer =
                    new ToolOffer(
                            ToolName.PERCOLATOR,
                            PERCOLATOR_3_07_1,
                            origin,
                            ToolInstallState.INSTALLED,
                            List.of(),
                            List.of(),
                            Optional.empty(),
                            Optional.of(Path.of("local-bin", "percolator").toAbsolutePath()),
                            origin == ToolOrigin.MANAGED
                                    ? OptionalLong.of(946303L)
                                    : OptionalLong.empty());

            assertAll(
                    () -> assertEquals(origin, offer.origin()),
                    () -> assertEquals(List.of(), offer.capabilities()));
        }

        @ParameterizedTest(name = "[{index}] {0}")
        @EnumSource(
                value = ToolInstallState.class,
                names = {
                    "NOT_INSTALLED",
                    "INSTALLING",
                    "FAILED",
                    "UNAVAILABLE_ON_THIS_PLATFORM",
                    "HOST_REQUIREMENTS_NOT_MET"
                })
        @DisplayName("a state other than INSTALLED needs no installed path")
        void otherStatesNeedNoPath(ToolInstallState state) {
            assertEquals(
                    Optional.empty(),
                    offer(state, List.of(), List.of(), Optional.empty()).installedPath());
        }
    }

    @Nested
    @DisplayName("what an offer refuses to represent")
    class Rejections {

        @ParameterizedTest(name = "[{index}] state={0}")
        @EnumSource(ToolInstallState.class)
        @DisplayName("a capability of another tool is rejected in every state, for every mismatch")
        void aCapabilityOfAnotherToolIsRejected(ToolInstallState state) {
            List<Executable> assertions = new ArrayList<>();
            for (ToolCapability capability : ToolCapability.values()) {
                for (ToolName tool : ToolName.values()) {
                    if (tool == capability.tool()) {
                        continue;
                    }
                    DeclaredCapability declared =
                            new DeclaredCapability(
                                    capability,
                                    CapabilityEvidence.UNVERIFIED,
                                    "declared for the wrong tool on purpose");
                    assertions.add(
                            () ->
                                    assertEquals(
                                            capability.id()
                                                    + " is a capability of "
                                                    + capability.tool().id()
                                                    + " and cannot be declared for "
                                                    + tool.id(),
                                            assertThrows(
                                                            IllegalArgumentException.class,
                                                            () ->
                                                                    new ToolOffer(
                                                                            tool,
                                                                            PERCOLATOR_3_07_1,
                                                                            ToolOrigin.MANAGED,
                                                                            state,
                                                                            List.of(declared),
                                                                            List.of(),
                                                                            Optional.empty(),
                                                                            pathFor(state),
                                                                            sizeFor(state)))
                                                    .getMessage(),
                                            capability.id() + " on " + tool.id() + " in " + state));
                }
            }

            assertAll(assertions);
        }

        @ParameterizedTest(name = "[{index}] state={0}")
        @EnumSource(ToolInstallState.class)
        @DisplayName("the same capability declared twice is rejected in every state, naming it")
        void aDuplicateCapabilityIsRejected(ToolInstallState state) {
            DeclaredCapability xmlInferred =
                    new DeclaredCapability(
                            ToolCapability.XML_OUTPUT,
                            CapabilityEvidence.INFERRED_FROM_ARTEFACT_BYTES,
                            "writer literal found in the macOS portable zip");
            DeclaredCapability pinObserved =
                    new DeclaredCapability(
                            ToolCapability.PIN_OUTPUT,
                            CapabilityEvidence.OBSERVED_BY_EXECUTION,
                            "executed on linux-x86-64 by phase 00");
            DeclaredCapability pinUnverified =
                    new DeclaredCapability(
                            ToolCapability.PIN_OUTPUT,
                            CapabilityEvidence.UNVERIFIED,
                            "not probed on this platform");

            assertAll(
                    () ->
                            assertEquals(
                                    "capabilities names XML_OUTPUT more than once, so the offer"
                                            + " claims two answers for one question",
                                    assertThrows(
                                                    IllegalArgumentException.class,
                                                    () ->
                                                            offer(
                                                                    state,
                                                                    List.of(
                                                                            XML_OBSERVED,
                                                                            xmlInferred),
                                                                    List.of(),
                                                                    pathFor(state)))
                                            .getMessage(),
                                    "percolator in " + state),
                    () ->
                            assertEquals(
                                    "capabilities names PIN_OUTPUT more than once, so the offer"
                                            + " claims two answers for one question",
                                    assertThrows(
                                                    IllegalArgumentException.class,
                                                    () ->
                                                            new ToolOffer(
                                                                    ToolName.COMET,
                                                                    ToolVersion.parse("2026.02.2"),
                                                                    ToolOrigin.MANAGED,
                                                                    state,
                                                                    List.of(
                                                                            pinObserved,
                                                                            pinUnverified),
                                                                    List.of(),
                                                                    Optional.empty(),
                                                                    pathFor(state),
                                                                    sizeFor(state)))
                                            .getMessage(),
                                    "comet in " + state));
        }

        @ParameterizedTest(name = "[{index}] state={0}")
        @EnumSource(ToolInstallState.class)
        @DisplayName("an advisory identifier used twice is rejected in every state, quoting it")
        void aDuplicateAdvisoryIdIsRejected(ToolInstallState state) {
            ToolAdvisory sameIdOtherText =
                    new ToolAdvisory(
                            "percolator.pep-regressor-changed-in-3-08", "worded another way");

            IllegalArgumentException rejected =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    offer(
                                            state,
                                            List.of(),
                                            List.of(PEP_REGRESSOR, sameIdOtherText),
                                            pathFor(state)));

            assertEquals(
                    "advisories names the id \"percolator.pep-regressor-changed-in-3-08\" more"
                            + " than once",
                    rejected.getMessage());
        }

        @Test
        @DisplayName("an installed offer with no path is rejected")
        void anInstalledOfferWithoutAPathIsRejected() {
            IllegalArgumentException rejected =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    offer(
                                            ToolInstallState.INSTALLED,
                                            List.of(),
                                            List.of(),
                                            Optional.empty()));

            assertEquals(
                    "installedPath is required when the state is INSTALLED: an installed tool the"
                            + " application cannot point at is not installed",
                    rejected.getMessage());
        }

        @ParameterizedTest(name = "[{index}] state={0}")
        @EnumSource(ToolInstallState.class)
        @DisplayName("a relative installed path is rejected in every state, quoting it")
        void aRelativeInstalledPathIsRejected(ToolInstallState state) {
            /*
             * Graded over every state deliberately. The absoluteness rule applies whenever a path
             * is present and does NOT depend on the state -- only the "a path must be present"
             * half does, and that half is asserted separately above and in otherStatesNeedNoPath.
             */
            IllegalArgumentException rejected =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    offer(
                                            state,
                                            List.of(),
                                            List.of(),
                                            Optional.of(Path.of("tools/percolator"))));

            assertEquals(
                    "installedPath must be absolute, but was: tools/percolator",
                    rejected.getMessage());
        }

        @ParameterizedTest(name = "[{index}] state={0}")
        @EnumSource(ToolInstallState.class)
        @DisplayName("a null entry in either list is rejected in every state, naming its position")
        void aNullEntryIsRejected(ToolInstallState state) {
            assertAll(
                    () ->
                            assertEquals(
                                    "capabilities[1] must not be null",
                                    assertThrows(
                                                    IllegalArgumentException.class,
                                                    () ->
                                                            offer(
                                                                    state,
                                                                    Arrays.asList(
                                                                            XML_OBSERVED, null),
                                                                    List.of(),
                                                                    pathFor(state)))
                                            .getMessage(),
                                    state.name()),
                    () ->
                            assertEquals(
                                    "advisories[0] must not be null",
                                    assertThrows(
                                                    IllegalArgumentException.class,
                                                    () ->
                                                            offer(
                                                                    state,
                                                                    List.of(),
                                                                    Arrays.asList(
                                                                            null, PEP_REGRESSOR),
                                                                    pathFor(state)))
                                            .getMessage(),
                                    state.name()));
        }

        @ParameterizedTest(name = "[{index}] state={0}")
        @EnumSource(ToolInstallState.class)
        @DisplayName("a null part is rejected by name in every state")
        void nullPartsAreRejectedByName(ToolInstallState state) {
            List<DeclaredCapability> absentCapabilities = Nulls.of(List.class);
            List<ToolAdvisory> absentAdvisories = Nulls.of(List.class);
            Optional<LoaderDiagnostic> absentDiagnostic = Nulls.of(Optional.class);
            Optional<Path> absentPath = Nulls.of(Optional.class);

            assertAll(
                    () ->
                            assertEquals(
                                    "tool",
                                    assertThrows(
                                                    NullPointerException.class,
                                                    () ->
                                                            new ToolOffer(
                                                                    Nulls.of(ToolName.class),
                                                                    PERCOLATOR_3_07_1,
                                                                    ToolOrigin.MANAGED,
                                                                    state,
                                                                    List.of(),
                                                                    List.of(),
                                                                    Optional.empty(),
                                                                    pathFor(state),
                                                                    sizeFor(state)))
                                            .getMessage(),
                                    state.name()),
                    () ->
                            assertEquals(
                                    "version",
                                    assertThrows(
                                                    NullPointerException.class,
                                                    () ->
                                                            new ToolOffer(
                                                                    ToolName.PERCOLATOR,
                                                                    Nulls.of(ToolVersion.class),
                                                                    ToolOrigin.MANAGED,
                                                                    state,
                                                                    List.of(),
                                                                    List.of(),
                                                                    Optional.empty(),
                                                                    pathFor(state),
                                                                    sizeFor(state)))
                                            .getMessage(),
                                    state.name()),
                    () ->
                            assertEquals(
                                    "origin",
                                    assertThrows(
                                                    NullPointerException.class,
                                                    () ->
                                                            new ToolOffer(
                                                                    ToolName.PERCOLATOR,
                                                                    PERCOLATOR_3_07_1,
                                                                    Nulls.of(ToolOrigin.class),
                                                                    state,
                                                                    List.of(),
                                                                    List.of(),
                                                                    Optional.empty(),
                                                                    pathFor(state),
                                                                    sizeFor(state)))
                                            .getMessage(),
                                    state.name()),
                    () ->
                            assertEquals(
                                    "capabilities",
                                    assertThrows(
                                                    NullPointerException.class,
                                                    () ->
                                                            offer(
                                                                    state,
                                                                    absentCapabilities,
                                                                    List.of(),
                                                                    pathFor(state)))
                                            .getMessage(),
                                    state.name()),
                    () ->
                            assertEquals(
                                    "advisories",
                                    assertThrows(
                                                    NullPointerException.class,
                                                    () ->
                                                            offer(
                                                                    state,
                                                                    List.of(),
                                                                    absentAdvisories,
                                                                    pathFor(state)))
                                            .getMessage(),
                                    state.name()),
                    () ->
                            assertEquals(
                                    "loaderDiagnostic",
                                    assertThrows(
                                                    NullPointerException.class,
                                                    () ->
                                                            new ToolOffer(
                                                                    ToolName.PERCOLATOR,
                                                                    PERCOLATOR_3_07_1,
                                                                    ToolOrigin.MANAGED,
                                                                    state,
                                                                    List.of(),
                                                                    List.of(),
                                                                    absentDiagnostic,
                                                                    pathFor(state),
                                                                    sizeFor(state)))
                                            .getMessage(),
                                    state.name()),
                    () ->
                            assertEquals(
                                    "installedPath",
                                    assertThrows(
                                                    NullPointerException.class,
                                                    () ->
                                                            offer(
                                                                    state,
                                                                    List.of(),
                                                                    List.of(),
                                                                    absentPath))
                                            .getMessage(),
                                    state.name()));
        }

        @Test
        @DisplayName("a null state is rejected by name before the installed path is examined")
        void aNullStateIsRejectedByName() {
            assertEquals(
                    "state",
                    assertThrows(
                                    NullPointerException.class,
                                    () ->
                                            new ToolOffer(
                                                    ToolName.PERCOLATOR,
                                                    PERCOLATOR_3_07_1,
                                                    ToolOrigin.MANAGED,
                                                    Nulls.of(ToolInstallState.class),
                                                    List.of(),
                                                    List.of(),
                                                    Optional.empty(),
                                                    Optional.empty(),
                                                    OptionalLong.of(946303L)))
                            .getMessage());
        }
    }

    @Nested
    @DisplayName("the download size")
    class DownloadSize {

        /**
         * Builds an offer with the origin, the state and the size chosen independently, which is
         * what makes the grid a grid: the rule under test reads all three and no helper may decide
         * one of them on its behalf.
         */
        private ToolOffer build(
                ToolOrigin origin, ToolInstallState state, OptionalLong downloadSizeBytes) {
            return new ToolOffer(
                    ToolName.PERCOLATOR,
                    PERCOLATOR_3_07_1,
                    origin,
                    state,
                    List.of(),
                    List.of(),
                    Optional.empty(),
                    pathFor(state),
                    downloadSizeBytes,
                    List.of(),
                    Optional.empty(),
                    Optional.empty(),
                    reasonFor(state));
        }

        @ParameterizedTest(name = "[{index}] state={0}")
        @EnumSource(
                value = ToolInstallState.class,
                names = "UNAVAILABLE_ON_THIS_PLATFORM",
                mode = EnumSource.Mode.EXCLUDE)
        @DisplayName("a managed build with an artefact here carries its length, and must")
        void aManagedOfferCarriesTheLengthWhereverAnArtefactExists(ToolInstallState state) {
            ToolOffer offer = build(ToolOrigin.MANAGED, state, OptionalLong.of(103_407_417L));
            IllegalArgumentException rejected =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> build(ToolOrigin.MANAGED, state, OptionalLong.empty()));

            assertAll(
                    () -> assertEquals(OptionalLong.of(103_407_417L), offer.downloadSizeBytes()),
                    () -> assertEquals(103_407_417L, offer.downloadSizeBytes().getAsLong()),
                    () ->
                            assertEquals(
                                    "downloadSizeBytes is required for a MANAGED offer in state "
                                            + state
                                            + ": the manifest pins the length of the artefact this"
                                            + " host would fetch, and a Tool Manager that cannot"
                                            + " say how large a download is cannot honestly ask a"
                                            + " user to start one",
                                    rejected.getMessage()));
        }

        @Test
        @DisplayName("a build with no artefact for this platform carries no length, and must not")
        void aBuildUnavailableHereCarriesNoLength() {
            ToolInstallState unavailable = ToolInstallState.UNAVAILABLE_ON_THIS_PLATFORM;

            ToolOffer offer = build(ToolOrigin.MANAGED, unavailable, OptionalLong.empty());
            IllegalArgumentException rejected =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    build(
                                            ToolOrigin.MANAGED,
                                            unavailable,
                                            OptionalLong.of(640_512L)));

            assertAll(
                    () -> assertEquals(OptionalLong.empty(), offer.downloadSizeBytes()),
                    () ->
                            assertEquals(
                                    "downloadSizeBytes must be absent for a MANAGED offer in"
                                            + " state UNAVAILABLE_ON_THIS_PLATFORM, because this"
                                            + " host would fetch nothing for it, but was: 640512",
                                    rejected.getMessage()));
        }

        @ParameterizedTest(name = "[{index}] state={0}")
        @EnumSource(ToolInstallState.class)
        @DisplayName("a local binary carries no length in any state, because nothing was fetched")
        void aLocalBinaryCarriesNoLength(ToolInstallState state) {
            ToolOffer offer = build(ToolOrigin.LOCAL, state, OptionalLong.empty());
            IllegalArgumentException rejected =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> build(ToolOrigin.LOCAL, state, OptionalLong.of(946_303L)));

            assertAll(
                    () -> assertEquals(OptionalLong.empty(), offer.downloadSizeBytes()),
                    () ->
                            assertEquals(
                                    "downloadSizeBytes must be absent for a LOCAL offer in state "
                                            + state
                                            + ", because this host would fetch nothing for it, but"
                                            + " was: 946303",
                                    rejected.getMessage()));
        }

        @ParameterizedTest(name = "[{index}] state={0}")
        @EnumSource(
                value = ToolInstallState.class,
                names = "UNAVAILABLE_ON_THIS_PLATFORM",
                mode = EnumSource.Mode.EXCLUDE)
        @DisplayName("a length of zero or less is rejected in every state, quoting it")
        void anImpossibleLengthIsRejected(ToolInstallState state) {
            assertAll(
                    () ->
                            assertEquals(
                                    "downloadSizeBytes must be positive, but was: 0",
                                    assertThrows(
                                                    IllegalArgumentException.class,
                                                    () ->
                                                            build(
                                                                    ToolOrigin.MANAGED,
                                                                    state,
                                                                    OptionalLong.of(0L)))
                                            .getMessage(),
                                    state.name()),
                    () ->
                            assertEquals(
                                    "downloadSizeBytes must be positive, but was: -1",
                                    assertThrows(
                                                    IllegalArgumentException.class,
                                                    () ->
                                                            build(
                                                                    ToolOrigin.MANAGED,
                                                                    state,
                                                                    OptionalLong.of(-1L)))
                                            .getMessage(),
                                    state.name()),
                    () ->
                            assertEquals(
                                    1L,
                                    build(ToolOrigin.MANAGED, state, OptionalLong.of(1L))
                                            .downloadSizeBytes()
                                            .getAsLong(),
                                    "one byte is a length, and the boundary is at zero"));
        }

        @ParameterizedTest(name = "[{index}] state={0}")
        @EnumSource(ToolInstallState.class)
        @DisplayName("a null length is rejected by name in every state")
        void aNullLengthIsRejectedByName(ToolInstallState state) {
            OptionalLong absent = Nulls.of(OptionalLong.class);

            assertEquals(
                    "downloadSizeBytes",
                    assertThrows(
                                    NullPointerException.class,
                                    () -> build(ToolOrigin.MANAGED, state, absent))
                            .getMessage(),
                    state.name());
        }
    }

    @Nested
    @DisplayName("value semantics")
    class ValueSemantics {

        @Test
        @DisplayName("both lists are copies that cannot be modified")
        void listsAreCopied() {
            List<DeclaredCapability> capabilities = new ArrayList<>(List.of(XML_OBSERVED));
            List<ToolAdvisory> advisories = new ArrayList<>(List.of(PEP_REGRESSOR));

            ToolOffer built =
                    offer(
                            ToolInstallState.NOT_INSTALLED,
                            capabilities,
                            advisories,
                            Optional.empty());

            capabilities.add(XML_DECOY_OBSERVED);
            advisories.add(new ToolAdvisory("percolator.pep-above-one", "PEP may exceed 1.0."));

            assertAll(
                    () -> assertEquals(List.of(XML_OBSERVED), built.capabilities()),
                    () -> assertEquals(List.of(PEP_REGRESSOR), built.advisories()),
                    () ->
                            assertThrows(
                                    UnsupportedOperationException.class,
                                    () -> built.capabilities().add(XML_DECOY_OBSERVED)),
                    () ->
                            assertThrows(
                                    UnsupportedOperationException.class,
                                    () -> built.advisories().add(PEP_REGRESSOR)));
        }

        @Test
        @DisplayName("two offers built from the same parts are equal")
        void equality() {
            assertEquals(
                    offer(
                            ToolInstallState.NOT_INSTALLED,
                            List.of(XML_OBSERVED),
                            List.of(PEP_REGRESSOR),
                            Optional.empty()),
                    offer(
                            ToolInstallState.NOT_INSTALLED,
                            List.of(XML_OBSERVED),
                            List.of(PEP_REGRESSOR),
                            Optional.empty()));
        }
    }

    @Nested
    @DisplayName("the manifest claims the probe did not confirm (R-TOOL-07)")
    class UnconfirmedClaims {

        private ToolOffer installed(
                List<DeclaredCapability> capabilities, List<DeclaredCapability> unconfirmed) {
            return new ToolOffer(
                    ToolName.PERCOLATOR,
                    PERCOLATOR_3_07_1,
                    ToolOrigin.MANAGED,
                    ToolInstallState.INSTALLED,
                    capabilities,
                    List.of(PEP_REGRESSOR),
                    Optional.empty(),
                    pathFor(ToolInstallState.INSTALLED),
                    OptionalLong.of(946303L),
                    unconfirmed);
        }

        @Test
        @DisplayName("an installed offer keeps them, in order, apart from its capabilities")
        void kept() {
            List<DeclaredCapability> unconfirmed = new ArrayList<>(List.of(XML_DECOY_OBSERVED));
            ToolOffer offer = installed(List.of(XML_OBSERVED), unconfirmed);
            unconfirmed.add(XML_OBSERVED);
            assertAll(
                    () -> assertEquals(List.of(XML_DECOY_OBSERVED), offer.unconfirmedClaims()),
                    () -> assertEquals(List.of(XML_OBSERVED), offer.capabilities()),
                    () ->
                            assertThrows(
                                    UnsupportedOperationException.class,
                                    () -> offer.unconfirmedClaims().add(XML_OBSERVED)));
        }

        @ParameterizedTest
        @EnumSource(ToolInstallState.class)
        @DisplayName("the nine-part constructor carries none, in every state")
        void noneByDefault(ToolInstallState state) {
            assertEquals(
                    List.of(),
                    offer(state, List.of(XML_OBSERVED), List.of(), pathFor(state))
                            .unconfirmedClaims());
        }

        @Test
        @DisplayName("an offer with one is not equal to the same offer without")
        void partOfEquality() {
            assertAll(
                    () ->
                            assertEquals(
                                    installed(List.of(XML_OBSERVED), List.of(XML_DECOY_OBSERVED)),
                                    installed(List.of(XML_OBSERVED), List.of(XML_DECOY_OBSERVED))),
                    () ->
                            assertNotEquals(
                                    installed(List.of(XML_OBSERVED), List.of(XML_DECOY_OBSERVED)),
                                    installed(List.of(XML_OBSERVED), List.of())));
        }

        @Test
        @DisplayName("a claim that is also a capability is refused: the probe found it or not")
        void notAlsoACapability() {
            IllegalArgumentException refused =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    installed(
                                            List.of(XML_OBSERVED, XML_DECOY_OBSERVED),
                                            List.of(XML_DECOY_OBSERVED)));
            assertEquals(
                    "unconfirmedClaims names XML_DECOY_OUTPUT, which capabilities also names: the"
                            + " probe either found it or did not",
                    refused.getMessage());
        }

        @Test
        @DisplayName("the same claim twice is refused")
        void notTwice() {
            IllegalArgumentException refused =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    installed(
                                            List.of(),
                                            List.of(XML_DECOY_OBSERVED, XML_DECOY_OBSERVED)));
            assertEquals(
                    "unconfirmedClaims names XML_DECOY_OUTPUT more than once",
                    refused.getMessage());
        }

        @Test
        @DisplayName("a claim of another tool's capability is refused")
        void notAnotherTools() {
            DeclaredCapability comets =
                    new DeclaredCapability(
                            ToolCapability.PIN_OUTPUT,
                            CapabilityEvidence.OBSERVED_BY_EXECUTION,
                            "run on linux-x86-64 by phase 00");
            assertThrows(
                    IllegalArgumentException.class,
                    () -> installed(List.of(XML_OBSERVED), List.of(comets)));
        }

        @Test
        @DisplayName("a null claim is refused naming its index")
        void notNull() {
            List<DeclaredCapability> withNull = Arrays.asList(XML_DECOY_OBSERVED, null);
            IllegalArgumentException refused =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> installed(List.of(XML_OBSERVED), withNull));
            assertEquals("unconfirmedClaims[1] must not be null", refused.getMessage());
        }

        @ParameterizedTest
        @EnumSource(
                value = ToolInstallState.class,
                names = "INSTALLED",
                mode = EnumSource.Mode.EXCLUDE)
        @DisplayName("an offer that is not installed was never probed, so it carries none")
        void onlyWhenInstalled(ToolInstallState state) {
            IllegalArgumentException refused =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    new ToolOffer(
                                            ToolName.PERCOLATOR,
                                            PERCOLATOR_3_07_1,
                                            ToolOrigin.MANAGED,
                                            state,
                                            List.of(XML_OBSERVED),
                                            List.of(),
                                            Optional.empty(),
                                            pathFor(state),
                                            sizeFor(state),
                                            List.of(XML_DECOY_OBSERVED)));
            assertEquals(
                    "unconfirmedClaims must be empty for an offer in state "
                            + state
                            + ", because only an installed build has been probed, but names"
                            + " XML_DECOY_OUTPUT",
                    refused.getMessage());
        }

        @Test
        @DisplayName("a null list is refused naming the component")
        void nullList() {
            List<DeclaredCapability> absent = Nulls.of(List.class);
            NullPointerException refused =
                    assertThrows(
                            NullPointerException.class,
                            () -> installed(List.of(XML_OBSERVED), absent));
            assertEquals("unconfirmedClaims", refused.getMessage());
        }
    }

    @Nested
    @DisplayName("the artefact an installed managed build came from")
    class ArtefactIdentity {

        private static final String IDENTITY =
                "https://github.com/percolator/percolator/releases/download/rel-3-07-01/"
                        + "percolator-noxml-ubuntu-portable.zip sha256:"
                        + "4d0e94af851884ff8ab6a2223e73cf28ba3ced28f6af863d4a76d541009b9dd1";

        private ToolOffer with(
                ToolOrigin origin, ToolInstallState state, Optional<String> identity) {
            return new ToolOffer(
                    ToolName.PERCOLATOR,
                    PERCOLATOR_3_07_1,
                    origin,
                    state,
                    List.of(XML_OBSERVED),
                    List.of(),
                    Optional.empty(),
                    pathFor(state),
                    origin == ToolOrigin.MANAGED ? sizeFor(state) : OptionalLong.empty(),
                    List.of(),
                    identity,
                    Optional.empty(),
                    reasonFor(state));
        }

        @Test
        @DisplayName("an installed managed offer keeps it, and it is part of equality")
        void kept() {
            ToolOffer offer =
                    with(ToolOrigin.MANAGED, ToolInstallState.INSTALLED, Optional.of(IDENTITY));
            assertAll(
                    () -> assertEquals(Optional.of(IDENTITY), offer.artefactIdentity()),
                    () ->
                            assertEquals(
                                    offer,
                                    with(
                                            ToolOrigin.MANAGED,
                                            ToolInstallState.INSTALLED,
                                            Optional.of(IDENTITY))),
                    () ->
                            assertNotEquals(
                                    offer,
                                    with(
                                            ToolOrigin.MANAGED,
                                            ToolInstallState.INSTALLED,
                                            Optional.empty())));
        }

        @ParameterizedTest
        @EnumSource(
                value = ToolInstallState.class,
                names = "FAILED",
                mode = EnumSource.Mode.EXCLUDE)
        @DisplayName(
                "the nine- and ten-part constructors carry none, in every state they can build"
                        + " (FAILED needs a reason, which they cannot take)")
        void noneByDefault(ToolInstallState state) {
            assertAll(
                    () ->
                            assertEquals(
                                    Optional.empty(),
                                    offer(state, List.of(XML_OBSERVED), List.of(), pathFor(state))
                                            .artefactIdentity()),
                    () ->
                            assertEquals(
                                    Optional.empty(),
                                    new ToolOffer(
                                                    ToolName.PERCOLATOR,
                                                    PERCOLATOR_3_07_1,
                                                    ToolOrigin.MANAGED,
                                                    state,
                                                    List.of(XML_OBSERVED),
                                                    List.of(),
                                                    Optional.empty(),
                                                    pathFor(state),
                                                    sizeFor(state),
                                                    List.of())
                                            .artefactIdentity()));
        }

        @ParameterizedTest
        @EnumSource(
                value = ToolInstallState.class,
                names = "INSTALLED",
                mode = EnumSource.Mode.EXCLUDE)
        @DisplayName("a managed offer that is not installed has no install to name, so none")
        void onlyWhenInstalled(ToolInstallState state) {
            IllegalArgumentException refused =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> with(ToolOrigin.MANAGED, state, Optional.of(IDENTITY)));
            assertEquals(
                    "artefactIdentity must be absent for a MANAGED offer in state "
                            + state
                            + ", because only an installed managed build came from an artefact"
                            + " CometGUI installed, but was: "
                            + IDENTITY,
                    refused.getMessage());
        }

        @Test
        @DisplayName("a registered local binary cannot be attributed, so it carries none")
        void neverForALocalBinary() {
            IllegalArgumentException refused =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    with(
                                            ToolOrigin.LOCAL,
                                            ToolInstallState.INSTALLED,
                                            Optional.of(IDENTITY)));
            assertEquals(
                    "artefactIdentity must be absent for a LOCAL offer in state INSTALLED,"
                            + " because only an installed managed build came from an artefact"
                            + " CometGUI installed, but was: "
                            + IDENTITY,
                    refused.getMessage());
        }

        @Test
        @DisplayName("a blank identity is refused, quoted")
        void notBlank() {
            IllegalArgumentException refused =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    with(
                                            ToolOrigin.MANAGED,
                                            ToolInstallState.INSTALLED,
                                            Optional.of(" ")));
            assertEquals(
                    "artefactIdentity must not be blank when present, but was: \" \"",
                    refused.getMessage());
        }

        @Test
        @DisplayName("a null identity is refused naming the component")
        void nullIdentity() {
            Optional<String> absent = Nulls.of(Optional.class);
            NullPointerException refused =
                    assertThrows(
                            NullPointerException.class,
                            () -> with(ToolOrigin.MANAGED, ToolInstallState.INSTALLED, absent));
            assertEquals("artefactIdentity", refused.getMessage());
        }
    }

    @Nested
    @DisplayName("the release tag an installed managed build came from")
    class ReleaseTag {

        private ToolOffer with(ToolOrigin origin, ToolInstallState state, Optional<String> tag) {
            return new ToolOffer(
                    ToolName.PERCOLATOR,
                    PERCOLATOR_3_07_1,
                    origin,
                    state,
                    List.of(XML_OBSERVED),
                    List.of(),
                    Optional.empty(),
                    pathFor(state),
                    origin == ToolOrigin.MANAGED ? sizeFor(state) : OptionalLong.empty(),
                    List.of(),
                    Optional.empty(),
                    tag,
                    reasonFor(state));
        }

        @Test
        @DisplayName("an installed managed offer keeps it, and it is part of equality")
        void kept() {
            ToolOffer offer =
                    with(
                            ToolOrigin.MANAGED,
                            ToolInstallState.INSTALLED,
                            Optional.of("rel-3-07-01"));
            assertAll(
                    () -> assertEquals(Optional.of("rel-3-07-01"), offer.releaseTag()),
                    () ->
                            assertNotEquals(
                                    offer,
                                    with(
                                            ToolOrigin.MANAGED,
                                            ToolInstallState.INSTALLED,
                                            Optional.empty())));
        }

        @ParameterizedTest
        @EnumSource(ToolInstallState.class)
        @DisplayName("the shorter constructors carry none, in every state")
        void noneByDefault(ToolInstallState state) {
            assertEquals(
                    Optional.empty(),
                    offer(state, List.of(XML_OBSERVED), List.of(), pathFor(state)).releaseTag());
        }

        @ParameterizedTest
        @EnumSource(
                value = ToolInstallState.class,
                names = "INSTALLED",
                mode = EnumSource.Mode.EXCLUDE)
        @DisplayName("a managed offer that is not installed has no install to name, so none")
        void onlyWhenInstalled(ToolInstallState state) {
            IllegalArgumentException refused =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> with(ToolOrigin.MANAGED, state, Optional.of("rel-3-07-01")));
            assertEquals(
                    "releaseTag must be absent for a MANAGED offer in state "
                            + state
                            + ", because only an installed managed build came from an artefact"
                            + " CometGUI installed, but was: rel-3-07-01",
                    refused.getMessage());
        }

        @Test
        @DisplayName("a registered local binary's tag is not known, so it carries none")
        void neverForALocalBinary() {
            IllegalArgumentException refused =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    with(
                                            ToolOrigin.LOCAL,
                                            ToolInstallState.INSTALLED,
                                            Optional.of("rel-3-07-01")));
            assertEquals(
                    "releaseTag must be absent for a LOCAL offer in state INSTALLED, because only"
                            + " an installed managed build came from an artefact CometGUI"
                            + " installed, but was: rel-3-07-01",
                    refused.getMessage());
        }

        @Test
        @DisplayName("a blank tag is refused, quoted, and a null one by name")
        void notBlankNotNull() {
            IllegalArgumentException blank =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    with(
                                            ToolOrigin.MANAGED,
                                            ToolInstallState.INSTALLED,
                                            Optional.of(" ")));
            Optional<String> absent = Nulls.of(Optional.class);
            NullPointerException missing =
                    assertThrows(
                            NullPointerException.class,
                            () -> with(ToolOrigin.MANAGED, ToolInstallState.INSTALLED, absent));
            assertAll(
                    () ->
                            assertEquals(
                                    "releaseTag must not be blank when present, but was: \" \"",
                                    blank.getMessage()),
                    () -> assertEquals("releaseTag", missing.getMessage()));
        }
    }

    @Nested
    @DisplayName("why a failed install failed")
    class FailureReason {

        private ToolOffer with(ToolInstallState state, Optional<String> reason) {
            return new ToolOffer(
                    ToolName.PERCOLATOR,
                    PERCOLATOR_3_07_1,
                    ToolOrigin.MANAGED,
                    state,
                    List.of(XML_OBSERVED),
                    List.of(),
                    Optional.empty(),
                    pathFor(state),
                    sizeFor(state),
                    List.of(),
                    Optional.empty(),
                    Optional.empty(),
                    reason);
        }

        @Test
        @DisplayName("a failed offer keeps it word for word, and it is part of equality")
        void kept() {
            ToolOffer failed = with(ToolInstallState.FAILED, Optional.of(REASON));
            assertAll(
                    () -> assertEquals(Optional.of(REASON), failed.failureReason()),
                    () -> assertEquals(failed, with(ToolInstallState.FAILED, Optional.of(REASON))),
                    () ->
                            assertNotEquals(
                                    failed,
                                    with(ToolInstallState.FAILED, Optional.of(REASON + "."))));
        }

        @Test
        @DisplayName("a failed offer with no reason is refused, by the shorter constructors too")
        void requiredWhenFailed() {
            String expected =
                    "failureReason is required for an offer in state FAILED: a failed install that"
                            + " cannot say which step failed and why sends the reader looking in"
                            + " the wrong place";
            assertAll(
                    () ->
                            assertEquals(
                                    expected,
                                    assertThrows(
                                                    IllegalArgumentException.class,
                                                    () ->
                                                            with(
                                                                    ToolInstallState.FAILED,
                                                                    Optional.empty()))
                                            .getMessage()),
                    () ->
                            assertEquals(
                                    expected,
                                    assertThrows(
                                                    IllegalArgumentException.class,
                                                    () ->
                                                            new ToolOffer(
                                                                    ToolName.PERCOLATOR,
                                                                    PERCOLATOR_3_07_1,
                                                                    ToolOrigin.MANAGED,
                                                                    ToolInstallState.FAILED,
                                                                    List.of(),
                                                                    List.of(),
                                                                    Optional.empty(),
                                                                    Optional.empty(),
                                                                    OptionalLong.of(946303L)))
                                            .getMessage()));
        }

        @Test
        @DisplayName("a blank reason is refused, quoting it")
        void notBlank() {
            assertEquals(
                    "failureReason must not be blank, but was: \" \t\"",
                    assertThrows(
                                    IllegalArgumentException.class,
                                    () -> with(ToolInstallState.FAILED, Optional.of(" \t")))
                            .getMessage());
        }

        @ParameterizedTest(name = "[{index}] {0}")
        @EnumSource(
                value = ToolInstallState.class,
                names = "FAILED",
                mode = EnumSource.Mode.EXCLUDE)
        @DisplayName(
                "an offer in any other state has no reason to give, and carrying one is refused")
        void absentOtherwise(ToolInstallState state) {
            assertAll(
                    () ->
                            assertEquals(
                                    Optional.empty(),
                                    with(state, Optional.empty()).failureReason()),
                    () ->
                            assertEquals(
                                    "failureReason must be absent for an offer in state "
                                            + state
                                            + ", because only a failed install has a reason to"
                                            + " give, but was: "
                                            + REASON,
                                    assertThrows(
                                                    IllegalArgumentException.class,
                                                    () -> with(state, Optional.of(REASON)))
                                            .getMessage()));
        }

        @Test
        @DisplayName("a null is refused by name")
        void nullRefused() {
            Optional<String> absent = Nulls.of(Optional.class);
            assertEquals(
                    "failureReason",
                    assertThrows(
                                    NullPointerException.class,
                                    () -> with(ToolInstallState.FAILED, absent))
                            .getMessage());
        }
    }
}
