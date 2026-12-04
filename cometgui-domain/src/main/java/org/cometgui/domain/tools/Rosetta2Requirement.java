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

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * {@code D-004}, as a rule: on Apple silicon, verify that Rosetta 2 is installed before anything
 * that runs under it is offered as ready or allowed to start, and explain the requirement in plain
 * words rather than fail with an exec-format error.
 *
 * <h2>When the check is made, and when it is not</h2>
 *
 * <p>The {@link Rosetta2Detector} is consulted for exactly one kind of thing: an artefact whose
 * {@link ArtefactExecutability} is {@link ArtefactExecutability#TRANSLATED_ROSETTA_2} -- a macOS
 * x86-64 build on a macOS arm64 host. On Linux, on Windows, on an Intel Mac and for a native build
 * on Apple silicon it is never consulted, and nothing changes there; {@code
 * Rosetta2RequirementTest} grades that with a counting detector.
 *
 * <p>Two places ask. The Tool Manager asks with the manifest row's executability ({@link
 * #unmetFor}); the run's Percolator stage, which knows only the selected executable, asks with the
 * file ({@link #unmetForExecutable}), whose own Mach-O header says what it was built for.
 *
 * <h2>Apple silicon is read from {@code os.name} and {@code os.arch}</h2>
 *
 * <p>As every other host fact in the product is ({@link HostPlatform#of}). A JVM running under
 * Rosetta 2 reports {@code x86_64}, and this class would then not call the host Apple silicon --
 * which is safe, because a JVM running under Rosetta 2 is itself proof that Rosetta 2 is installed,
 * and an x86-64 build is then the process's own architecture. The application's packaged runtime is
 * the arm64 JDK the macOS arm64 release job bundles, so it reports {@code aarch64}.
 *
 * <h2>The words</h2>
 *
 * <p>Held here, once, so that the Tool Manager's row, the Run section and the stage say the same
 * thing. The install command is Apple's ({@code softwareupdate --install-rosetta}, Apple support
 * article 102527, "If you need to install Rosetta on your Mac", which gives it without {@code
 * sudo}); {@code softwareupdate(8)} says the command asks for an administrator's password when it
 * needs one and offers {@code --agree-to-license} for its licence, so the words say it may ask for
 * both.
 */
public final class Rosetta2Requirement {

    /** The only host Rosetta 2 exists on: macOS on Apple silicon. */
    static final HostPlatform APPLE_SILICON =
            new HostPlatform(HostOperatingSystem.MACOS, HostArchitecture.AARCH64);

    /** How to install Rosetta 2, in Apple's command. */
    static final String HOW_TO_INSTALL =
            "To install Rosetta 2, open Terminal and run: softwareupdate --install-rosetta (it may"
                    + " ask you to agree to Apple's licence and for your password)";

    /** Why a build runs under Rosetta 2, with {@code %s} for what is being run. */
    private static final String RUNS_UNDER_ROSETTA_2 =
            "%s is built for Intel (x86-64) Macs, so on this Mac with Apple silicon it runs only"
                    + " under Apple's Rosetta 2";

    /** The sentence when Rosetta 2 is not installed, with {@code %s} for what is being run. */
    static final String ABSENT_SENTENCE =
            RUNS_UNDER_ROSETTA_2 + ", and Rosetta 2 is not installed. " + HOW_TO_INSTALL;

    /** The sentence when the check could not tell, with {@code %s} for what is being run. */
    static final String UNCONFIRMED_SENTENCE =
            RUNS_UNDER_ROSETTA_2
                    + ", and CometGUI could not confirm that Rosetta 2 is installed: its"
                    + " check, running "
                    + String.join(" ", Rosetta2Status.CHECK_COMMAND)
                    + ", gave no clear answer. "
                    + HOW_TO_INSTALL;

    /** What an {@code R-PLAT-03} diagnostic names as required. */
    static final String REQUIRED = "Rosetta 2";

    /** What it names as available when Rosetta 2 is not installed. */
    static final String NOT_INSTALLED = "not installed";

    /** What it names as available when the check could not tell. */
    static final String NOT_CONFIRMED = "not confirmed";

    private final boolean appleSilicon;

    private final Rosetta2Detector detector;

    /**
     * The rule for one host.
     *
     * @param host the machine in front of the user
     * @param detector asks the machine whether Rosetta 2 is installed
     * @throws NullPointerException if either argument is {@code null}
     */
    public Rosetta2Requirement(HostPlatform host, Rosetta2Detector detector) {
        this(APPLE_SILICON.equals(Objects.requireNonNull(host, "host")), detector);
    }

    private Rosetta2Requirement(boolean appleSilicon, Rosetta2Detector detector) {
        this.appleSilicon = appleSilicon;
        this.detector = Objects.requireNonNull(detector, "detector");
    }

    /**
     * The rule for the host two JVM properties describe, where the caller has no {@link
     * HostPlatform}: a pair the product does not recognise is not Apple silicon.
     *
     * @param osName the value of {@code os.name}
     * @param osArch the value of {@code os.arch}
     * @param detector asks the machine whether Rosetta 2 is installed
     * @return the rule
     * @throws NullPointerException if any argument is {@code null}
     */
    public static Rosetta2Requirement forJvmProperties(
            String osName, String osArch, Rosetta2Detector detector) {
        return new Rosetta2Requirement(
                HostPlatform.of(osName, osArch).filter(APPLE_SILICON::equals).isPresent(),
                detector);
    }

    /**
     * Whether an artefact with this executability may run here now, as far as Rosetta 2 goes.
     *
     * <p>The detector is consulted only for {@link ArtefactExecutability#TRANSLATED_ROSETTA_2}, and
     * then every time: the answer is never kept.
     *
     * @param executability how this host runs the artefact
     * @return empty when nothing here needs Rosetta 2 or Rosetta 2 is {@link
     *     Rosetta2Status#PRESENT}; otherwise {@link Rosetta2Status#ABSENT} or {@link
     *     Rosetta2Status#UNDETERMINED}
     * @throws NullPointerException if {@code executability} is {@code null}, or the detector
     *     answers {@code null}
     */
    public Optional<Rosetta2Status> unmetFor(ArtefactExecutability executability) {
        Objects.requireNonNull(executability, "executability");
        if (executability != ArtefactExecutability.TRANSLATED_ROSETTA_2) {
            return Optional.empty();
        }
        Rosetta2Status answer =
                Objects.requireNonNull(detector.detect(), "the Rosetta 2 detector answered null");
        return answer == Rosetta2Status.PRESENT ? Optional.empty() : Optional.of(answer);
    }

    /**
     * Whether an executable may start here now, as far as Rosetta 2 goes -- the run's question.
     *
     * <p>Off Apple silicon the file is not read and the detector is not consulted. On Apple silicon
     * the file's Mach-O header says what it was built for ({@code MachOExecutable}); a thin x86-64
     * file is {@link ArtefactExecutability#TRANSLATED_ROSETTA_2} and is checked, anything else is
     * not.
     *
     * @param executable the executable about to be run
     * @return as {@link #unmetFor}
     * @throws IOException if, on Apple silicon, the executable cannot be read
     * @throws NullPointerException if {@code executable} is {@code null}
     */
    public Optional<Rosetta2Status> unmetForExecutable(Path executable) throws IOException {
        Objects.requireNonNull(executable, "executable");
        if (!appleSilicon) {
            return Optional.empty();
        }
        Optional<HostPlatform> built = MachOExecutable.platformOf(executable);
        if (built.isEmpty()) {
            return Optional.empty();
        }
        return unmetFor(ArtefactExecutability.of(APPLE_SILICON, built.get()));
    }

    /**
     * The plain words for an unmet requirement: that the build runs under Rosetta 2 on Apple
     * silicon, that Rosetta 2 is not installed or could not be confirmed, and how to install it.
     *
     * @param subject what is being run, for example {@code Percolator 3.07.1}
     * @param unmet the answer that was not {@link Rosetta2Status#PRESENT}
     * @return the words, one or more sentences ending in a full stop
     * @throws NullPointerException if either argument is {@code null}
     * @throws IllegalArgumentException if {@code unmet} is {@link Rosetta2Status#PRESENT}, or
     *     {@code subject} is blank
     */
    public static String explanation(String subject, Rosetta2Status unmet) {
        return String.format(Locale.ROOT, sentenceFor(unmet), requireSubject(subject)) + ".";
    }

    /**
     * The plain words for a refusal this rule made, read back from the diagnostic it made: what a
     * screen that holds only the refused offer -- the Percolator section's account of a build that
     * cannot be used here -- says, in {@link #explanation}'s words rather than a second copy.
     *
     * @param subject what is being run, for example {@code Percolator 3.07.1}
     * @param diagnostic why a build will not run here
     * @return {@link #explanation} for {@link Rosetta2Status#ABSENT} when the diagnostic's kind is
     *     {@link ProbeFailureKind#ROSETTA_2_ABSENT}, for {@link Rosetta2Status#UNDETERMINED} when
     *     it is {@link ProbeFailureKind#ROSETTA_2_UNCONFIRMED}; empty for every other kind
     * @throws NullPointerException if either argument is {@code null}
     * @throws IllegalArgumentException if the kind is one of the two and {@code subject} is blank
     */
    public static Optional<String> explanationOf(String subject, LoaderDiagnostic diagnostic) {
        Objects.requireNonNull(subject, "subject");
        return switch (Objects.requireNonNull(diagnostic, "diagnostic").kind()) {
            case ROSETTA_2_ABSENT -> Optional.of(explanation(subject, Rosetta2Status.ABSENT));
            case ROSETTA_2_UNCONFIRMED ->
                    Optional.of(explanation(subject, Rosetta2Status.UNDETERMINED));
            default -> Optional.empty();
        };
    }

    /**
     * The {@code R-PLAT-03} diagnostic the Tool Manager shows for an unmet requirement: its kind is
     * {@link ProbeFailureKind#ROSETTA_2_ABSENT} or {@link ProbeFailureKind#ROSETTA_2_UNCONFIRMED},
     * it names Rosetta 2 as required and "not installed" or "not confirmed" as available, and its
     * sentence is {@link #explanation}'s.
     *
     * @param subject the executable, as the probe names it
     * @param unmet the answer that was not {@link Rosetta2Status#PRESENT}
     * @param alternatives what the user can do instead, in order
     * @return the diagnostic
     * @throws NullPointerException if any argument is {@code null}
     * @throws IllegalArgumentException if {@code unmet} is {@link Rosetta2Status#PRESENT}
     */
    public static LoaderDiagnostic diagnostic(
            String subject, Rosetta2Status unmet, List<String> alternatives) {
        Objects.requireNonNull(unmet, "unmet");
        requirePresentRefused(unmet);
        boolean absent = unmet == Rosetta2Status.ABSENT;
        return new LoaderDiagnostic(
                absent ? ProbeFailureKind.ROSETTA_2_ABSENT : ProbeFailureKind.ROSETTA_2_UNCONFIRMED,
                subject,
                Optional.of(REQUIRED),
                Optional.of(absent ? NOT_INSTALLED : NOT_CONFIRMED),
                alternatives);
    }

    private static String sentenceFor(Rosetta2Status unmet) {
        Objects.requireNonNull(unmet, "unmet");
        requirePresentRefused(unmet);
        return unmet == Rosetta2Status.ABSENT ? ABSENT_SENTENCE : UNCONFIRMED_SENTENCE;
    }

    private static void requirePresentRefused(Rosetta2Status unmet) {
        if (unmet == Rosetta2Status.PRESENT) {
            throw new IllegalArgumentException(
                    "Rosetta 2 is present, so there is no unmet requirement to explain");
        }
    }

    private static String requireSubject(String subject) {
        Objects.requireNonNull(subject, "subject");
        if (subject.isBlank()) {
            throw new IllegalArgumentException("subject must name what is being run");
        }
        return subject;
    }
}
