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

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;

/**
 * One row of the Tool Manager: a tool build, what is known about it, and what the user may do with
 * it.
 *
 * <p>This is the whole vocabulary the Tool Manager renders, which is why it lives in the domain and
 * not in the installer. The architecture rules restrict {@code org.cometgui.ui..} to the domain and
 * the application APIs and name neither {@code org.cometgui.install..} nor {@code
 * org.cometgui.tools..}, so a view cannot see an installer type at all. Everything a scientist is
 * shown about a tool is expressible here, or it is not shown.
 *
 * <p>{@code R-PERC-01} governs what may be built into one: the application must not present a
 * version and platform combination as a one-click install unless a verified artefact exists and its
 * probe has passed. An offer therefore carries its {@link ToolInstallState} and, when it cannot run
 * here, the {@link LoaderDiagnostic} that says why -- so the Tool Manager can show an unavailable
 * build honestly instead of omitting it and leaving the user to wonder.
 *
 * <p><strong>The download size is here because a scientist is shown it.</strong> PDV is a 103 407
 * 417-byte download and the Tool Manager has to be able to say so before asking anyone to start one
 * -- and, under this record's own rule that everything a scientist is shown about a tool is
 * expressible here, a size that is not a component is a size that is not shown.
 *
 * <p><strong>It is the whole transfer, not one file.</strong> An install fetches the artefact and
 * every companion the manifest names with it -- Percolator 3.07.1 on Linux is a 946 303-byte
 * archive <em>and</em> the 1 852 660-byte {@code .deb} the two XSDs come out of, so the number is 2
 * 798 963 -- because the question a user asks before pressing Install is how many bytes are about
 * to move, and a figure three times smaller than the transfer it describes is a value that
 * misstates what it reports. It is <em>not</em> the size of the installed files: an archive is
 * unpacked and a payload is taken out of a package, so what lands on disk is a different number
 * that this record does not carry.
 *
 * <p>It is absent in exactly the two cases where this host would fetch nothing: a {@link
 * ToolOrigin#LOCAL} binary, which was already on the machine, and a build that is {@link
 * ToolInstallState#UNAVAILABLE_ON_THIS_PLATFORM}, for which no artefact exists here.
 *
 * <p>Capabilities arrive as {@link DeclaredCapability} rather than bare constants, so the interface
 * can distinguish what was observed by execution from what was inferred from artefact bytes.
 * Nothing in this record lets a capability be attached to a tool it does not belong to: the
 * constructor rejects that outright.
 *
 * <p><strong>A claim the probe did not confirm is kept, beside the capabilities and apart from
 * them.</strong> {@code R-TOOL-07} makes the probe the authority on an installed build -- so a
 * capability the manifest claims and the install's probe did not find is <em>not</em> among the
 * capabilities -- and it also requires the disagreement to be recorded as a warning in provenance.
 * A disagreement nobody can see cannot be recorded, so the manifest's claim travels on as an {@link
 * #unconfirmedClaims() unconfirmed claim}. It is one-directional on purpose: a capability the probe
 * found and the manifest does not list is the manifest being silent, not the two disagreeing --
 * Percolator's manifest rows list only the two XML capabilities, and its probe establishes a dozen.
 *
 * @param tool which tool
 * @param version which version of it, as upstream names the release
 * @param origin whether CometGUI installed it or the user pointed at it
 * @param state what can be done with it on this machine
 * @param capabilities what it can do, each with the evidence behind the claim; in the order the
 *     manifest or the probe produced them, with no capability named twice
 * @param advisories the caveats to show at selection time and record in provenance ({@code
 *     R-PERC-11}), in the order they should be shown, with no identifier used twice
 * @param loaderDiagnostic why the build will not run here, when it will not; absent otherwise
 * @param installedPath where the executable or JAR is, absolute; required when the state is {@link
 *     ToolInstallState#INSTALLED} and otherwise absent
 * @param downloadSizeBytes how many bytes this host fetches to install the build: the artefact and
 *     every companion the manifest names with it, added up, and not the size of the installed
 *     files; present exactly when this host has an artefact to fetch, and positive when it is
 *     present
 * @param unconfirmedClaims the manifest's capability claims that the probe of this installed build
 *     did not find ({@code R-TOOL-07}), each with the evidence the manifest gave for it, in
 *     manifest order; never a capability among {@code capabilities}, and empty unless the build is
 *     {@link ToolInstallState#INSTALLED}, because only an installed build has been probed
 * @param artefactIdentity the upstream artefact a {@link ToolOrigin#MANAGED} build that is {@link
 *     ToolInstallState#INSTALLED} was installed from, as the completion marker of its install
 *     records it -- what provenance records as the tool's artefact identity; absent for every other
 *     offer, and in particular for a {@link ToolOrigin#LOCAL} binary, which CometGUI did not
 *     install and therefore cannot attribute
 * @param releaseTag the upstream release tag a {@link ToolOrigin#MANAGED} build that is {@link
 *     ToolInstallState#INSTALLED} was installed from, as its completion marker records it; absent
 *     for every other offer, a {@link ToolOrigin#LOCAL} binary included, whose tag CometGUI does
 *     not know
 * @param failureReason why the last install attempt of this build did not succeed: the install step
 *     that failed and the cause's own words, already passed through {@code
 *     org.cometgui.domain.secrets.SecretRedactor}; present exactly when the state is {@link
 *     ToolInstallState#FAILED}, and never blank
 */
public record ToolOffer(
        ToolName tool,
        ToolVersion version,
        ToolOrigin origin,
        ToolInstallState state,
        List<DeclaredCapability> capabilities,
        List<ToolAdvisory> advisories,
        Optional<LoaderDiagnostic> loaderDiagnostic,
        Optional<Path> installedPath,
        OptionalLong downloadSizeBytes,
        List<DeclaredCapability> unconfirmedClaims,
        Optional<String> artefactIdentity,
        Optional<String> releaseTag,
        Optional<String> failureReason) {

    /**
     * Validates the offer and takes defensive, immutable copies of its three lists.
     *
     * @throws NullPointerException if any component is {@code null}
     * @throws IllegalArgumentException if a capability or an unconfirmed claim belongs to another
     *     tool, if a capability, an unconfirmed claim or an advisory identifier appears twice, if a
     *     capability is both offered and unconfirmed, if an offer that is not installed carries an
     *     unconfirmed claim, if a present installed path is relative, if an installed offer names
     *     no path, if an artefact identity or a release tag is blank or present on an offer that is
     *     not an installed managed build, or if a failed offer carries no failure reason, a blank
     *     one, or an offer in any other state carries one -- with a message naming the field and
     *     the rejected value
     */
    public ToolOffer {
        Objects.requireNonNull(tool, "tool");
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(state, "state");
        capabilities = checkedCapabilities(capabilities, tool);
        advisories = checkedAdvisories(advisories);
        Objects.requireNonNull(loaderDiagnostic, "loaderDiagnostic");
        Objects.requireNonNull(installedPath, "installedPath");
        Objects.requireNonNull(downloadSizeBytes, "downloadSizeBytes");
        checkInstalledPath(state, installedPath);
        checkDownloadSize(origin, state, downloadSizeBytes);
        unconfirmedClaims = checkedUnconfirmed(unconfirmedClaims, tool, state, capabilities);
        checkInstallFact(origin, state, artefactIdentity, "artefactIdentity");
        checkInstallFact(origin, state, releaseTag, "releaseTag");
        checkFailureReason(state, failureReason);
    }

    /**
     * An offer with no failure reason: every offer whose state is not {@link
     * ToolInstallState#FAILED}.
     *
     * @param tool which tool
     * @param version which version of it, as upstream names the release
     * @param origin whether CometGUI installed it or the user pointed at it
     * @param state what can be done with it on this machine
     * @param capabilities what it can do, each with the evidence behind the claim
     * @param advisories the caveats to show at selection time and record in provenance
     * @param loaderDiagnostic why the build will not run here, when it will not
     * @param installedPath where the executable or JAR is, absolute, when installed
     * @param downloadSizeBytes how many bytes this host fetches to install the build
     * @param unconfirmedClaims the manifest's claims the install's probe did not confirm
     * @param artefactIdentity the upstream artefact an installed managed build came from
     * @param releaseTag the upstream release tag an installed managed build came from
     * @throws NullPointerException if any component is {@code null}
     * @throws IllegalArgumentException as the canonical constructor, and in particular when the
     *     state is {@link ToolInstallState#FAILED}, which needs a reason
     */
    public ToolOffer(
            ToolName tool,
            ToolVersion version,
            ToolOrigin origin,
            ToolInstallState state,
            List<DeclaredCapability> capabilities,
            List<ToolAdvisory> advisories,
            Optional<LoaderDiagnostic> loaderDiagnostic,
            Optional<Path> installedPath,
            OptionalLong downloadSizeBytes,
            List<DeclaredCapability> unconfirmedClaims,
            Optional<String> artefactIdentity,
            Optional<String> releaseTag) {
        this(
                tool,
                version,
                origin,
                state,
                capabilities,
                advisories,
                loaderDiagnostic,
                installedPath,
                downloadSizeBytes,
                unconfirmedClaims,
                artefactIdentity,
                releaseTag,
                Optional.empty());
    }

    /**
     * An offer with no release tag recorded.
     *
     * @param tool which tool
     * @param version which version of it, as upstream names the release
     * @param origin whether CometGUI installed it or the user pointed at it
     * @param state what can be done with it on this machine
     * @param capabilities what it can do, each with the evidence behind the claim
     * @param advisories the caveats to show at selection time and record in provenance
     * @param loaderDiagnostic why the build will not run here, when it will not
     * @param installedPath where the executable or JAR is, absolute, when installed
     * @param downloadSizeBytes how many bytes this host fetches to install the build
     * @param unconfirmedClaims the manifest's claims the install's probe did not confirm
     * @param artefactIdentity the upstream artefact an installed managed build came from
     * @throws NullPointerException if any component is {@code null}
     * @throws IllegalArgumentException as the canonical constructor
     */
    public ToolOffer(
            ToolName tool,
            ToolVersion version,
            ToolOrigin origin,
            ToolInstallState state,
            List<DeclaredCapability> capabilities,
            List<ToolAdvisory> advisories,
            Optional<LoaderDiagnostic> loaderDiagnostic,
            Optional<Path> installedPath,
            OptionalLong downloadSizeBytes,
            List<DeclaredCapability> unconfirmedClaims,
            Optional<String> artefactIdentity) {
        this(
                tool,
                version,
                origin,
                state,
                capabilities,
                advisories,
                loaderDiagnostic,
                installedPath,
                downloadSizeBytes,
                unconfirmedClaims,
                artefactIdentity,
                Optional.empty());
    }

    /**
     * An offer with no artefact identity: every offer but an installed managed build's.
     *
     * @param tool which tool
     * @param version which version of it, as upstream names the release
     * @param origin whether CometGUI installed it or the user pointed at it
     * @param state what can be done with it on this machine
     * @param capabilities what it can do, each with the evidence behind the claim
     * @param advisories the caveats to show at selection time and record in provenance
     * @param loaderDiagnostic why the build will not run here, when it will not
     * @param installedPath where the executable or JAR is, absolute, when installed
     * @param downloadSizeBytes how many bytes this host fetches to install the build
     * @param unconfirmedClaims the manifest's claims the install's probe did not confirm
     * @throws NullPointerException if any component is {@code null}
     * @throws IllegalArgumentException as the canonical constructor
     */
    public ToolOffer(
            ToolName tool,
            ToolVersion version,
            ToolOrigin origin,
            ToolInstallState state,
            List<DeclaredCapability> capabilities,
            List<ToolAdvisory> advisories,
            Optional<LoaderDiagnostic> loaderDiagnostic,
            Optional<Path> installedPath,
            OptionalLong downloadSizeBytes,
            List<DeclaredCapability> unconfirmedClaims) {
        this(
                tool,
                version,
                origin,
                state,
                capabilities,
                advisories,
                loaderDiagnostic,
                installedPath,
                downloadSizeBytes,
                unconfirmedClaims,
                Optional.empty(),
                Optional.empty());
    }

    /**
     * An offer with no unconfirmed claim: every offer that has not been through an install's probe,
     * and every installed one whose probe found everything the manifest claims.
     *
     * @param tool which tool
     * @param version which version of it, as upstream names the release
     * @param origin whether CometGUI installed it or the user pointed at it
     * @param state what can be done with it on this machine
     * @param capabilities what it can do, each with the evidence behind the claim
     * @param advisories the caveats to show at selection time and record in provenance
     * @param loaderDiagnostic why the build will not run here, when it will not
     * @param installedPath where the executable or JAR is, absolute, when installed
     * @param downloadSizeBytes how many bytes this host fetches to install the build
     * @throws NullPointerException if any component is {@code null}
     * @throws IllegalArgumentException as the canonical constructor
     */
    public ToolOffer(
            ToolName tool,
            ToolVersion version,
            ToolOrigin origin,
            ToolInstallState state,
            List<DeclaredCapability> capabilities,
            List<ToolAdvisory> advisories,
            Optional<LoaderDiagnostic> loaderDiagnostic,
            Optional<Path> installedPath,
            OptionalLong downloadSizeBytes) {
        this(
                tool,
                version,
                origin,
                state,
                capabilities,
                advisories,
                loaderDiagnostic,
                installedPath,
                downloadSizeBytes,
                List.of());
    }

    /*
     * A FAILED INSTALL SAYS WHY, AND ONLY A FAILED INSTALL HAS A WHY.  FAILED used to be the whole
     * message, and at Phase 14's gate run a Percolator install ended FAILED after its full download
     * with nobody able to name the step that threw -- the reason existed on the install thread and
     * was discarded there.  Requiring the reason here makes "failed, cause unknown" a value this
     * record cannot hold, so no producer can drop it again without a test seeing the constructor
     * refuse.  The other direction keeps cancelled distinct from failed: a cancelled install
     * returns to NOT_INSTALLED, and a reason on it would be an error the user never had.
     */
    private static void checkFailureReason(ToolInstallState state, Optional<String> reason) {
        Objects.requireNonNull(reason, "failureReason");
        if (state == ToolInstallState.FAILED) {
            if (reason.isEmpty()) {
                throw new IllegalArgumentException(
                        "failureReason is required for an offer in state FAILED: a failed install"
                                + " that cannot say which step failed and why sends the reader"
                                + " looking in the wrong place");
            }
            if (reason.get().isBlank()) {
                throw new IllegalArgumentException(
                        "failureReason must not be blank, but was: \"" + reason.get() + "\"");
            }
        } else if (reason.isPresent()) {
            throw new IllegalArgumentException(
                    "failureReason must be absent for an offer in state "
                            + state
                            + ", because only a failed install has a reason to give, but was: "
                            + reason.get());
        }
    }

    /*
     * AN ARTEFACT IDENTITY, AND A RELEASE TAG, ARE FACTS ABOUT AN INSTALL.  Only a build CometGUI
     * installed came from an artefact CometGUI can name, and only an installed one has a completion
     * marker that says which artefact and which release that was -- so both exist exactly there.  A
     * LOCAL binary was already on the machine and provenance records it as unattributable (an
     * absent artefactIdentity and releaseTag), which an offer carrying either would contradict.
     */
    private static void checkInstallFact(
            ToolOrigin origin, ToolInstallState state, Optional<String> fact, String name) {
        Objects.requireNonNull(fact, name);
        if (fact.isEmpty()) {
            return;
        }
        if (fact.get().isBlank()) {
            throw new IllegalArgumentException(
                    name + " must not be blank when present, but was: \"" + fact.get() + "\"");
        }
        if (origin != ToolOrigin.MANAGED || state != ToolInstallState.INSTALLED) {
            throw new IllegalArgumentException(
                    name
                            + " must be absent for a "
                            + origin
                            + " offer in state "
                            + state
                            + ", because only an installed managed build came from an artefact"
                            + " CometGUI installed, but was: "
                            + fact.get());
        }
    }

    /*
     * AN UNCONFIRMED CLAIM IS A FACT ABOUT A PROBE, so it exists only where a probe ran -- an
     * installed build -- and it can never also be a capability: the probe won, and an offer that
     * listed the capability as both present and unconfirmed would say two things at once.
     */
    private static List<DeclaredCapability> checkedUnconfirmed(
            List<DeclaredCapability> unconfirmed,
            ToolName tool,
            ToolInstallState state,
            List<DeclaredCapability> capabilities) {
        List<DeclaredCapability> copy =
                new ArrayList<>(Objects.requireNonNull(unconfirmed, "unconfirmedClaims"));
        Set<ToolCapability> offered = EnumSet.noneOf(ToolCapability.class);
        for (DeclaredCapability declared : capabilities) {
            offered.add(declared.capability());
        }
        Set<ToolCapability> seen = EnumSet.noneOf(ToolCapability.class);
        for (int index = 0; index < copy.size(); index++) {
            DeclaredCapability claim = copy.get(index);
            if (claim == null) {
                throw new IllegalArgumentException(
                        "unconfirmedClaims[" + index + "] must not be null");
            }
            claim.capability().requireBelongsTo(tool);
            if (!seen.add(claim.capability())) {
                throw new IllegalArgumentException(
                        "unconfirmedClaims names " + claim.capability().id() + " more than once");
            }
            if (offered.contains(claim.capability())) {
                throw new IllegalArgumentException(
                        "unconfirmedClaims names "
                                + claim.capability().id()
                                + ", which capabilities also names: the probe either found it or"
                                + " did not");
            }
        }
        if (!copy.isEmpty() && state != ToolInstallState.INSTALLED) {
            throw new IllegalArgumentException(
                    "unconfirmedClaims must be empty for an offer in state "
                            + state
                            + ", because only an installed build has been probed, but names "
                            + copy.get(0).capability().id());
        }
        return List.copyOf(copy);
    }

    private static List<DeclaredCapability> checkedCapabilities(
            List<DeclaredCapability> capabilities, ToolName tool) {
        List<DeclaredCapability> copy =
                new ArrayList<>(Objects.requireNonNull(capabilities, "capabilities"));
        Set<ToolCapability> seen = EnumSet.noneOf(ToolCapability.class);
        for (int index = 0; index < copy.size(); index++) {
            DeclaredCapability declared = copy.get(index);
            if (declared == null) {
                throw new IllegalArgumentException("capabilities[" + index + "] must not be null");
            }
            declared.capability().requireBelongsTo(tool);
            if (!seen.add(declared.capability())) {
                throw new IllegalArgumentException(
                        "capabilities names "
                                + declared.capability().id()
                                + " more than once, so the offer claims two answers for one"
                                + " question");
            }
        }
        return List.copyOf(copy);
    }

    private static List<ToolAdvisory> checkedAdvisories(List<ToolAdvisory> advisories) {
        List<ToolAdvisory> copy = new ArrayList<>(Objects.requireNonNull(advisories, "advisories"));
        Set<String> seen = new LinkedHashSet<>();
        for (int index = 0; index < copy.size(); index++) {
            ToolAdvisory advisory = copy.get(index);
            if (advisory == null) {
                throw new IllegalArgumentException("advisories[" + index + "] must not be null");
            }
            if (!seen.add(advisory.id())) {
                throw new IllegalArgumentException(
                        "advisories names the id \"" + advisory.id() + "\" more than once");
            }
        }
        return List.copyOf(copy);
    }

    /*
     * WHETHER THERE IS A DOWNLOAD IS A QUESTION ABOUT THIS HOST, AND IT HAS EXACTLY TWO NEGATIVE
     * ANSWERS.  A LOCAL binary was already on the machine, so CometGUI will fetch nothing for it;
     * a build UNAVAILABLE_ON_THIS_PLATFORM has no artefact here to fetch.  Everywhere else an
     * artefact exists and the manifest row the offer was built from pins the length of every file
     * that would be fetched, so an absent size there is the Tool Manager unable to say how large a
     * download it is about to start -- which is the case this component was added for.
     *
     * The rule is keyed on the origin AND the state because neither alone answers it: a MANAGED
     * build can be one with no artefact here, and a LOCAL binary is in whatever state the
     * registrar put it in.  It is deliberately not keyed on the installed path: an installed
     * managed build was still downloaded, and its size is still what the Tool Manager shows for
     * it.
     */
    private static void checkDownloadSize(
            ToolOrigin origin, ToolInstallState state, OptionalLong downloadSizeBytes) {
        boolean thereIsAnArtefactToFetch =
                origin == ToolOrigin.MANAGED
                        && state != ToolInstallState.UNAVAILABLE_ON_THIS_PLATFORM;
        if (thereIsAnArtefactToFetch && downloadSizeBytes.isEmpty()) {
            throw new IllegalArgumentException(
                    "downloadSizeBytes is required for a "
                            + origin
                            + " offer in state "
                            + state
                            + ": the manifest pins the length of the artefact this host would"
                            + " fetch, and a Tool Manager that cannot say how large a download is"
                            + " cannot honestly ask a user to start one");
        }
        if (!thereIsAnArtefactToFetch && downloadSizeBytes.isPresent()) {
            throw new IllegalArgumentException(
                    "downloadSizeBytes must be absent for a "
                            + origin
                            + " offer in state "
                            + state
                            + ", because this host would fetch nothing for it, but was: "
                            + downloadSizeBytes.getAsLong());
        }
        if (downloadSizeBytes.isPresent() && downloadSizeBytes.getAsLong() <= 0) {
            throw new IllegalArgumentException(
                    "downloadSizeBytes must be positive, but was: "
                            + downloadSizeBytes.getAsLong());
        }
    }

    private static void checkInstalledPath(ToolInstallState state, Optional<Path> installedPath) {
        if (installedPath.isPresent()) {
            Path path = installedPath.get();
            if (!path.isAbsolute()) {
                throw new IllegalArgumentException(
                        "installedPath must be absolute, but was: " + path);
            }
        } else if (state == ToolInstallState.INSTALLED) {
            throw new IllegalArgumentException(
                    "installedPath is required when the state is INSTALLED: an installed tool the"
                            + " application cannot point at is not installed");
        }
    }

    /**
     * What this build can do, each claim with the evidence behind it.
     *
     * <p>Immutable, in the order it was given, and copied for the reason given on {@code
     * org.cometgui.domain.ports.ToolCommand#argv()}, which SpotBugs reports as {@code
     * EI_EXPOSE_REP}.
     *
     * @return the declared capabilities, immutable and possibly empty
     */
    public List<DeclaredCapability> capabilities() {
        return List.copyOf(capabilities);
    }

    /**
     * The caveats to show at selection time and record in provenance.
     *
     * <p>Immutable, in the order they should be shown, and copied for the same reason as {@link
     * #capabilities()}.
     *
     * @return the advisories, immutable and possibly empty
     */
    public List<ToolAdvisory> advisories() {
        return List.copyOf(advisories);
    }

    /**
     * The manifest's claims the probe of this installed build did not confirm ({@code R-TOOL-07}).
     *
     * <p>Immutable, in manifest order, and copied for the same reason as {@link #capabilities()}.
     *
     * @return the unconfirmed claims, immutable and usually empty
     */
    public List<DeclaredCapability> unconfirmedClaims() {
        return List.copyOf(unconfirmedClaims);
    }
}
