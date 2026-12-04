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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.cometgui.domain.testing.Nulls;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * {@code D-004}'s rule: when the Rosetta 2 detector is consulted, what each answer means, and the
 * words the user reads.
 */
class Rosetta2RequirementTest {

    private static final HostPlatform APPLE_SILICON = HostPlatform.fromId("macos-aarch64");

    /** A detector that answers as told and counts how often it was asked. */
    static final class CountingDetector implements Rosetta2Detector {

        private final Rosetta2Status answer;
        private final AtomicInteger asked = new AtomicInteger();

        CountingDetector(Rosetta2Status answer) {
            this.answer = answer;
        }

        @Override
        public Rosetta2Status detect() {
            asked.incrementAndGet();
            return answer;
        }

        int asked() {
            return asked.get();
        }
    }

    @TempDir private Path directory;

    private Path executable(byte[] header) throws IOException {
        return Files.write(Files.createTempFile(directory, "percolator", ""), header);
    }

    @Nested
    @DisplayName("for a manifest row's executability")
    class ByExecutability {

        @ParameterizedTest(name = "[{index}] {0}")
        @EnumSource(
                value = ArtefactExecutability.class,
                names = {"NATIVE", "INCOMPATIBLE"})
        @DisplayName("nothing that does not run under Rosetta 2 consults the detector")
        void notTranslatedIsNeverChecked(ArtefactExecutability executability) {
            CountingDetector absent = new CountingDetector(Rosetta2Status.ABSENT);
            Rosetta2Requirement rule = new Rosetta2Requirement(APPLE_SILICON, absent);

            assertEquals(Optional.empty(), rule.unmetFor(executability));
            assertEquals(0, absent.asked());
        }

        @Test
        @DisplayName("PRESENT: a translated build may run, exactly as before the check existed")
        void presentIsNoRefusal() {
            CountingDetector present = new CountingDetector(Rosetta2Status.PRESENT);
            Rosetta2Requirement rule = new Rosetta2Requirement(APPLE_SILICON, present);

            assertEquals(
                    Optional.empty(), rule.unmetFor(ArtefactExecutability.TRANSLATED_ROSETTA_2));
            assertEquals(1, present.asked());
        }

        @ParameterizedTest(name = "[{index}] {0}")
        @EnumSource(
                value = Rosetta2Status.class,
                names = {"ABSENT", "UNDETERMINED"})
        @DisplayName("ABSENT and COULD NOT TELL are both unmet, and each is said as itself")
        void notPresentIsUnmet(Rosetta2Status answer) {
            CountingDetector detector = new CountingDetector(answer);
            Rosetta2Requirement rule = new Rosetta2Requirement(APPLE_SILICON, detector);

            assertEquals(
                    Optional.of(answer), rule.unmetFor(ArtefactExecutability.TRANSLATED_ROSETTA_2));
            assertEquals(1, detector.asked());
        }

        @Test
        @DisplayName("the answer is never kept: each question asks again")
        void everyQuestionAsksAgain() {
            CountingDetector present = new CountingDetector(Rosetta2Status.PRESENT);
            Rosetta2Requirement rule = new Rosetta2Requirement(APPLE_SILICON, present);
            rule.unmetFor(ArtefactExecutability.TRANSLATED_ROSETTA_2);
            rule.unmetFor(ArtefactExecutability.TRANSLATED_ROSETTA_2);

            assertEquals(2, present.asked());
        }

        @Test
        @DisplayName(
                "NOT_CHECKED, the detector for a composition without a real one, is never PRESENT")
        void notCheckedIsUndetermined() {
            Rosetta2Requirement rule =
                    new Rosetta2Requirement(APPLE_SILICON, Rosetta2Detector.NOT_CHECKED);

            assertEquals(
                    Optional.of(Rosetta2Status.UNDETERMINED),
                    rule.unmetFor(ArtefactExecutability.TRANSLATED_ROSETTA_2));
        }

        @Test
        @DisplayName("a detector answering null is a defect, not a silent pass")
        void nullAnswerIsRefused() {
            Rosetta2Requirement rule = new Rosetta2Requirement(APPLE_SILICON, () -> null);

            assertThrows(
                    NullPointerException.class,
                    () -> rule.unmetFor(ArtefactExecutability.TRANSLATED_ROSETTA_2));
        }
    }

    @Nested
    @DisplayName("for the executable the run's stage is about to start")
    class ByExecutable {

        @ParameterizedTest(name = "[{index}] {0}")
        @ValueSource(strings = {"linux-x86-64", "linux-aarch64", "windows-x86-64", "macos-x86-64"})
        @DisplayName("off Apple silicon the file is not read and the detector is not consulted")
        void offAppleSiliconNothingIsAsked(String host) throws IOException {
            CountingDetector absent = new CountingDetector(Rosetta2Status.ABSENT);
            Rosetta2Requirement rule = new Rosetta2Requirement(HostPlatform.fromId(host), absent);

            assertAll(
                    () ->
                            assertEquals(
                                    Optional.empty(),
                                    rule.unmetForExecutable(
                                            executable(MachOExecutableTest.X86_64))),
                    // a path that is not there: reading it would throw
                    () ->
                            assertEquals(
                                    Optional.empty(),
                                    rule.unmetForExecutable(directory.resolve("not-there"))));
            assertEquals(0, absent.asked());
        }

        @Test
        @DisplayName("on Apple silicon a native arm64 executable does not consult the detector")
        void nativeOnAppleSiliconIsNotChecked() throws IOException {
            CountingDetector absent = new CountingDetector(Rosetta2Status.ABSENT);
            Rosetta2Requirement rule = new Rosetta2Requirement(APPLE_SILICON, absent);

            assertEquals(
                    Optional.empty(),
                    rule.unmetForExecutable(executable(MachOExecutableTest.ARM64)));
            assertEquals(
                    Optional.empty(),
                    rule.unmetForExecutable(
                            executable(new byte[] {0x7f, 'E', 'L', 'F', 2, 1, 1, 0})));
            assertEquals(0, absent.asked());
        }

        @ParameterizedTest(name = "[{index}] {0}")
        @EnumSource(Rosetta2Status.class)
        @DisplayName("on Apple silicon an x86-64 executable is checked, and each answer is kept")
        void translatedOnAppleSiliconIsChecked(Rosetta2Status answer) throws IOException {
            CountingDetector detector = new CountingDetector(answer);
            Rosetta2Requirement rule = new Rosetta2Requirement(APPLE_SILICON, detector);

            assertEquals(
                    answer == Rosetta2Status.PRESENT ? Optional.empty() : Optional.of(answer),
                    rule.unmetForExecutable(executable(MachOExecutableTest.X86_64)));
            assertEquals(1, detector.asked());
        }

        @Test
        @DisplayName("on Apple silicon an executable that cannot be read is an IOException")
        void unreadableOnAppleSiliconThrows() {
            Rosetta2Requirement rule =
                    new Rosetta2Requirement(APPLE_SILICON, Rosetta2Detector.NOT_CHECKED);

            assertThrows(
                    IOException.class, () -> rule.unmetForExecutable(directory.resolve("gone")));
        }

        @Test
        @DisplayName("os.name and os.arch decide Apple silicon as HostPlatform reads them")
        void jvmPropertiesDecideTheHost() throws IOException {
            Path x86 = executable(MachOExecutableTest.X86_64);
            assertEquals(
                    Optional.of(Rosetta2Status.UNDETERMINED),
                    Rosetta2Requirement.forJvmProperties(
                                    "Mac OS X", "aarch64", Rosetta2Detector.NOT_CHECKED)
                            .unmetForExecutable(x86));
            for (String[] other :
                    new String[][] {
                        {"Mac OS X", "x86_64"}, {"Linux", "aarch64"}, {"Plan 9", "aarch64"}
                    }) {
                assertEquals(
                        Optional.empty(),
                        Rosetta2Requirement.forJvmProperties(
                                        other[0], other[1], Rosetta2Detector.NOT_CHECKED)
                                .unmetForExecutable(x86),
                        other[0] + " " + other[1]);
            }
        }
    }

    @Nested
    @DisplayName("the words")
    class Words {

        @Test
        @DisplayName("ABSENT says Apple silicon, Rosetta 2, not installed, and Apple's command")
        void absentWords() {
            assertEquals(
                    "Percolator 3.07.1 is built for Intel (x86-64) Macs, so on this Mac with Apple"
                            + " silicon it runs only under Apple's Rosetta 2, and Rosetta 2 is not"
                            + " installed. To install Rosetta 2, open Terminal and run:"
                            + " softwareupdate --install-rosetta (it may ask you to agree to"
                            + " Apple's licence and for your password).",
                    Rosetta2Requirement.explanation("Percolator 3.07.1", Rosetta2Status.ABSENT));
        }

        @Test
        @DisplayName("COULD NOT TELL says what could not be checked, and still how to install")
        void unconfirmedWords() {
            assertEquals(
                    "Percolator 3.07.1 is built for Intel (x86-64) Macs, so on this Mac with Apple"
                            + " silicon it runs only under Apple's Rosetta 2, and CometGUI could"
                            + " not confirm that Rosetta 2 is installed: its check, running"
                            + " /usr/bin/arch -x86_64 /usr/bin/true, gave no clear answer. To"
                            + " install Rosetta 2, open Terminal and run: softwareupdate"
                            + " --install-rosetta (it may ask you to agree to Apple's licence and"
                            + " for your password).",
                    Rosetta2Requirement.explanation(
                            "Percolator 3.07.1", Rosetta2Status.UNDETERMINED));
        }

        @Test
        @DisplayName("no word suggests sudo, and PRESENT has nothing to explain")
        void noSudoAndNothingForPresent() {
            for (Rosetta2Status unmet :
                    List.of(Rosetta2Status.ABSENT, Rosetta2Status.UNDETERMINED)) {
                assertFalse(Rosetta2Requirement.explanation("x", unmet).contains("sudo"));
            }
            assertThrows(
                    IllegalArgumentException.class,
                    () -> Rosetta2Requirement.explanation("x", Rosetta2Status.PRESENT));
            assertThrows(
                    IllegalArgumentException.class,
                    () -> Rosetta2Requirement.explanation(" ", Rosetta2Status.ABSENT));
            assertThrows(
                    NullPointerException.class,
                    () -> Rosetta2Requirement.explanation(null, Rosetta2Status.ABSENT));
            assertThrows(
                    NullPointerException.class, () -> Rosetta2Requirement.explanation("x", null));
        }

        @Test
        @DisplayName("the Tool Manager's diagnostic: its kind, Rosetta 2 required, and the words")
        void diagnostics() {
            LoaderDiagnostic absent =
                    Rosetta2Requirement.diagnostic(
                            "percolator", Rosetta2Status.ABSENT, List.of("Percolator 3.09"));
            LoaderDiagnostic unconfirmed =
                    Rosetta2Requirement.diagnostic(
                            "percolator", Rosetta2Status.UNDETERMINED, List.of());

            assertAll(
                    () -> assertEquals(ProbeFailureKind.ROSETTA_2_ABSENT, absent.kind()),
                    () -> assertEquals(ProbeFailureKind.ROSETTA_2_UNCONFIRMED, unconfirmed.kind()),
                    () ->
                            assertEquals(
                                    "This build cannot run on this host: "
                                            + Rosetta2Requirement.explanation(
                                                    "percolator", Rosetta2Status.ABSENT)
                                            + " Required: Rosetta 2. Available on this host: not"
                                            + " installed. Alternatives: Percolator 3.09.",
                                    absent.message()),
                    () ->
                            assertEquals(
                                    "This build cannot run on this host: "
                                            + Rosetta2Requirement.explanation(
                                                    "percolator", Rosetta2Status.UNDETERMINED)
                                            + " Required: Rosetta 2. Available on this host: not"
                                            + " confirmed. Alternatives: "
                                            + LoaderDiagnostic.NO_ALTERNATIVES
                                            + ".",
                                    unconfirmed.message()),
                    () ->
                            assertThrows(
                                    IllegalArgumentException.class,
                                    () ->
                                            Rosetta2Requirement.diagnostic(
                                                    "percolator",
                                                    Rosetta2Status.PRESENT,
                                                    List.of())),
                    () ->
                            assertThrows(
                                    NullPointerException.class,
                                    () -> Rosetta2Requirement.diagnostic("p", null, List.of())));
        }

        @Test
        @DisplayName("a refusal's diagnostic reads back as the same words, and no other does")
        void explanationOfADiagnostic() {
            List<String> none = List.of();
            assertAll(
                    () ->
                            assertEquals(
                                    Optional.of(
                                            Rosetta2Requirement.explanation(
                                                    "Percolator 3.07.1", Rosetta2Status.ABSENT)),
                                    Rosetta2Requirement.explanationOf(
                                            "Percolator 3.07.1",
                                            Rosetta2Requirement.diagnostic(
                                                    "percolator", Rosetta2Status.ABSENT, none))),
                    () ->
                            assertEquals(
                                    Optional.of(
                                            Rosetta2Requirement.explanation(
                                                    "Percolator 3.07.1",
                                                    Rosetta2Status.UNDETERMINED)),
                                    Rosetta2Requirement.explanationOf(
                                            "Percolator 3.07.1",
                                            Rosetta2Requirement.diagnostic(
                                                    "percolator",
                                                    Rosetta2Status.UNDETERMINED,
                                                    none))));
            int others = 0;
            for (ProbeFailureKind kind : ProbeFailureKind.values()) {
                if (kind.stage() != ProbeStage.LOADABILITY
                        || kind == ProbeFailureKind.ROSETTA_2_ABSENT
                        || kind == ProbeFailureKind.ROSETTA_2_UNCONFIRMED) {
                    continue;
                }
                LoaderDiagnostic other =
                        new LoaderDiagnostic(
                                kind, "percolator", Optional.empty(), Optional.empty(), none);
                assertEquals(
                        Optional.empty(),
                        Rosetta2Requirement.explanationOf("Percolator 3.07.1", other),
                        kind.name());
                others++;
            }
            assertEquals(8, others, "every other loadability kind was asked");
            LoaderDiagnostic absent =
                    Rosetta2Requirement.diagnostic("percolator", Rosetta2Status.ABSENT, none);
            assertThrows(
                    IllegalArgumentException.class,
                    () -> Rosetta2Requirement.explanationOf(" ", absent));
            assertThrows(
                    NullPointerException.class,
                    () -> Rosetta2Requirement.explanationOf(null, absent));
            assertThrows(
                    NullPointerException.class, () -> Rosetta2Requirement.explanationOf("x", null));
        }

        @Test
        @DisplayName("the constructor refuses a missing host or detector")
        void nullsAreRefused() {
            assertThrows(
                    NullPointerException.class,
                    () -> new Rosetta2Requirement(null, Rosetta2Detector.NOT_CHECKED));
            assertThrows(
                    NullPointerException.class, () -> new Rosetta2Requirement(APPLE_SILICON, null));
            Rosetta2Requirement rule =
                    new Rosetta2Requirement(APPLE_SILICON, Rosetta2Detector.NOT_CHECKED);
            assertThrows(
                    NullPointerException.class,
                    () -> rule.unmetFor(Nulls.of(ArtefactExecutability.class)));
            assertThrows(
                    NullPointerException.class,
                    () -> rule.unmetForExecutable(Nulls.of(Path.class)));
            assertTrue(Rosetta2Requirement.APPLE_SILICON.equals(APPLE_SILICON));
        }
    }
}
