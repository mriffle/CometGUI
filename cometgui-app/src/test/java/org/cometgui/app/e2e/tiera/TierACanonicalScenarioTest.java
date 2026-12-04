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

package org.cometgui.app.e2e.tiera;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;
import org.cometgui.app.bootstrap.CometGuiApplication;
import org.cometgui.app.config.ApplicationServices;
import org.cometgui.app.config.PdvDisplay;
import org.cometgui.app.config.RunWiring;
import org.cometgui.app.e2e.scenario.CanonicalScenario;
import org.cometgui.app.e2e.support.EndToEnd;
import org.cometgui.app.e2e.support.FreshHome;
import org.cometgui.app.testing.ProjectXvfb;
import org.cometgui.app.testing.RealSearch;
import org.cometgui.app.testing.ScriptedChooser;
import org.cometgui.tools.limelight.fake.FakeLimelightServer;
import org.cometgui.tools.limelight.fake.LoopbackGuard;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * The canonical end-to-end scenario in Tier A, steps 1 to 30 (Phase 14 units 2 and 3): the
 * assembled application, in-process, from a brand-new home and an empty tool cache, driven as a
 * scientist drives it -- through the search, PDV, the Limelight conversion and upload, provenance,
 * and a close and relaunch -- with what it claims proved by the scenario's own oracles. The steps
 * are {@link CanonicalScenario}'s, tier-neutral; this class is Tier A's composition and nothing
 * else.
 *
 * <h2>The composition (design decision P14-4)</h2>
 *
 * <p>Built by {@link TierAApplication}, which every Tier A scenario shares: the real {@link
 * CometGuiApplication}, over a production {@link ApplicationServices} -- {@link
 * FreshHome#services(Map)}, in which only the environment the application reads is the test's: the
 * fresh home, and {@code DISPLAY} naming the project-local Xvfb ({@link ProjectXvfb}) -- and the
 * production build identity. The file-chooser factory is a {@link ScriptedChooser}. The run setup
 * is {@link RunWiring.Setup#forThisApplication}'s own Tool Manager and project, with one
 * difference, stated here because it is a third test-supplied seam where P14-4 names two: the
 * source of PDV's display environment. It is the product's own {@link PdvDisplay#fromHost} over the
 * application's environment -- so the product finds {@code DISPLAY} through the {@code
 * EnvironmentReader} port, which step 25 asserts -- plus the project-local X11 and font closures'
 * library and fontconfig locations. A real Linux desktop has {@code libX11.so.6} in its system
 * library directories; this build host has no X11 library at all, and the JVM PDV runs on cannot
 * load {@code libawt_xawt.so} without them (measured: {@code UnsatisfiedLinkError ... libX11.so.6:
 * cannot open shared object file}). {@link PdvDisplay#fromHost} passes only {@code DISPLAY} and
 * {@code XAUTHORITY}, so without this seam PDV cannot draw on this host. The Tool Manager, the
 * installer, the process service and the workflow are the product's own; the installer fetches
 * Comet and Percolator through the Tool Manager, and PDV and the Limelight converter on first use,
 * from the URLs the shipped manifest pins, on GitHub. No tool is staged or mirrored, no loopback
 * artefact server is used, and no product class is replaced.
 *
 * <h2>The network</h2>
 *
 * <p>The module's {@link LoopbackGuard} sends every non-loopback connection of this JVM to a
 * sinkhole and fails a test that reached one. This class lets through, while it runs, exactly the
 * hosts the tools' pinned release URLs are served from -- {@code github.com} and the {@code
 * githubusercontent.com} storage hosts its release downloads redirect to -- exactly as {@code
 * UpstreamInstallUiTest} does, and puts the guard back afterwards. Any other host, a Limelight
 * server among them, still lands in the sinkhole and fails the test. Step 27 uploads to the {@code
 * D-007} fake, {@link FakeLimelightServer}, on loopback, with a test key made for the run; the fake
 * reads the Limelight schema from the converter JAR step 26 installed in the fresh home.
 *
 * <h2>Files read outside this module</h2>
 *
 * <p>{@code manifests/tools.json} (the scenario's own reader), and through {@link RealSearch} the
 * test fixture under {@code scratch/fixture-ci} that {@code scripts/fixtures/fetch-fixture.sh}
 * makes ({@code D-006}): both K562 mzML files (checksum verified as served, then LF-repaired and
 * verified again) and the copy of the committed FASTA (held to the digest its accession list pins).
 * It is the one fixture, local and CI alike; a missing or changed file fails the test, nothing
 * skips. For the display, {@link ProjectXvfb}'s: {@code tools/x11-bookworm-20260829/}, {@code
 * tools/fontstack-bookworm-20260829/} and {@code
 * scripts/feasibility/gui-spike/xkbcomp-path-shim.c}, compiled with the host's {@code gcc}.
 * Network: the pinned GitHub release URLs, and loopback.
 *
 * <h2>How to run it</h2>
 *
 * <pre>{@code
 * LC_ALL=C.UTF-8 mvn -B -o -pl cometgui-app -am test -Dtest=TierACanonicalScenarioTest \
 *     -Dsurefire.failIfNoSpecifiedTests=false -Dcometgui.e2e=true
 * }</pre>
 *
 * <p>The steps are ordered and each builds on the last; once one fails, the rest are skipped with
 * that step named, rather than failing on the state it left. The installs (P14-5) come straight
 * after the application is ready, and the same application then configures and runs the search,
 * draws, converts, uploads and shows the provenance: the only relaunch is step 29's, through the
 * application's own {@code stop()} and a new composition root from the same home (P14-4).
 */
@EndToEnd
@EnabledOnOs(
        value = OS.LINUX,
        disabledReason =
                "the reference platform: only the linux/x86-64 Comet and Percolator have been"
                        + " executed in this project")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TierACanonicalScenarioTest {

    /** The project the controlled Limelight endpoint holds. */
    private static final int LIMELIGHT_PROJECT = 7;

    /** The test key the endpoint accepts: a recognisable prefix and 48 characters made per run. */
    private static final String KEY = seed();

    @TempDir private static Path parent;

    private static TierAApplication tierA;

    private static FakeLimelightServer fake;

    private static CanonicalScenario scenario;

    private static String failedStep;

    @BeforeAll
    static void prepare() throws IOException {
        tierA = TierAApplication.prepare(parent);
        scenario =
                new CanonicalScenario(
                        tierA.layout(), tierA.chooserScript(), new ProcessServiceOracle());
    }

    private static String seed() {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder seed = new StringBuilder("CGE2E-");
        for (int index = 0; index < 48; index++) {
            seed.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }
        return seed.toString();
    }

    @AfterAll
    static void stop() throws TimeoutException, IOException {
        try {
            if (fake != null) {
                fake.close();
            }
        } finally {
            if (tierA != null) {
                tierA.close();
            }
            if (scenario != null) {
                for (String observed : scenario.observations()) {
                    System.out.println("[canonical tier A] " + observed);
                }
            }
        }
    }

    /** One step of the scenario, which every later step builds on. */
    @FunctionalInterface
    private interface Step {
        void run() throws IOException, InterruptedException, TimeoutException;
    }

    private static void step(String name, Step step)
            throws IOException, InterruptedException, TimeoutException {
        assumeTrue(
                failedStep == null, () -> "not run: an earlier step failed (" + failedStep + ")");
        try {
            step.run();
        } catch (Exception | Error failed) {
            failedStep = name;
            throw failed;
        }
    }

    @Test
    @Order(1)
    @DisplayName("steps 1-2: a brand-new home and application data directory, no tool present")
    void freshHome() throws IOException, InterruptedException, TimeoutException {
        step("1-2", scenario::freshHomeHoldsNoTool);
    }

    @Test
    @Order(2)
    @DisplayName("steps 3-4: the assembled application starts and reaches its ready state")
    void launch() throws IOException, InterruptedException, TimeoutException {
        step(
                "3-4",
                () -> {
                    start();
                    scenario.applicationIsReady();
                });
    }

    /**
     * Starts the real application over a new production composition root for the fresh home and
     * attaches the scenario to it. Step 29's relaunch calls it again (P14-4: a new {@code
     * CometGuiApplication} over a new composition root, built from the same home, in the same JVM).
     */
    private static void start() throws TimeoutException {
        scenario.attach(tierA.start());
    }

    @Test
    @Order(3)
    @DisplayName(
            "steps 14-15: Comet and Percolator installed from the empty cache through the Tool"
                    + " Manager (P14-5): downloaded, checksum-verified, probed; the Run section"
                    + " learns of them and the default project appears, with no run")
    void install() throws IOException, InterruptedException, TimeoutException {
        step("14-15", scenario::installCometAndPercolatorFromTheToolManager);
    }

    @Test
    @Order(4)
    @DisplayName(
            "steps 5-7: the default project, no run in it yet; two spectrum files and the FASTA"
                    + " through the controls")
    void inputs() throws IOException, InterruptedException, TimeoutException {
        step("5-7", scenario::chooseSpectraAndDatabase);
    }

    @Test
    @Order(5)
    @DisplayName("step 8: the default Comet, 2026.03.0")
    void defaultComet() throws IOException, InterruptedException, TimeoutException {
        step("8", scenario::defaultCometIsSelected);
    }

    @Test
    @Order(6)
    @DisplayName("step 9: the default XML-capable Percolator, resolved from the shipped manifest")
    void defaultPercolator() throws IOException, InterruptedException, TimeoutException {
        step("9", scenario::defaultXmlCapablePercolatorIsSelected);
    }

    @Test
    @Order(7)
    @DisplayName(
            "steps 10-12: a precursor and a variable modification changed; the summary says so")
    void parameters() throws IOException, InterruptedException, TimeoutException {
        step("10-12", scenario::changeParameters);
    }

    @Test
    @Order(8)
    @DisplayName("step 13: both q filters show 0.01")
    void defaultFilters() throws IOException, InterruptedException, TimeoutException {
        step("13", scenario::bothFiltersAreOnePercent);
    }

    @Test
    @Order(9)
    @DisplayName("steps 14, 16: Run, waiting on observable workflow state; the run succeeds")
    void run() throws IOException, InterruptedException, TimeoutException {
        step("14,16", scenario::run);
    }

    @Test
    @Order(10)
    @DisplayName("step 17: comet.params holds exactly the GUI-selected values, outputs forced on")
    void cometParams() throws IOException, InterruptedException, TimeoutException {
        step("17", scenario::cometParamsHoldExactlyTheChosenValues);
    }

    @Test
    @Order(11)
    @DisplayName(
            "step 18: one Comet per file, distinct -N, nothing beside the inputs, outputs parse")
    void cometOutputs() throws IOException, InterruptedException, TimeoutException {
        step("18", scenario::cometRanOncePerFileAndWroteNothingBesideTheInputs);
    }

    @Test
    @Order(12)
    @DisplayName(
            "step 19: the merged PIN has one header and the summed rows of its sources, less the"
                    + " repeats it recorded and this test finds")
    void mergedPin() throws IOException, InterruptedException, TimeoutException {
        step("19", scenario::mergedPinHasOneHeaderAndEveryRow);
    }

    @Test
    @Order(13)
    @DisplayName("step 20: Percolator exited 0; PSM, peptide, weights and XML artefacts parse")
    void percolatorArtefacts() throws IOException, InterruptedException, TimeoutException {
        step("20", scenario::percolatorRanAndItsArtefactsParse);
    }

    @Test
    @Order(14)
    @DisplayName("step 21: PSM and peptide counts at q <= 0.01 equal the raw files' own counts")
    void countsAtOnePercent() throws IOException, InterruptedException, TimeoutException {
        step("21", scenario::countsAtOnePercentMatchTheRawFiles);
    }

    @Test
    @Order(15)
    @DisplayName("step 22: the PSM filter at 0.005 changes only the PSM count, to the raw count")
    void psmFilter() throws IOException, InterruptedException, TimeoutException {
        step("22", scenario::psmFilterAtHalfAPercentChangesOnlyThePsms);
    }

    @Test
    @Order(16)
    @DisplayName("step 23: the peptide filter at 0.02 gives the raw file's peptide count")
    void peptideFilter() throws IOException, InterruptedException, TimeoutException {
        step("23", scenario::peptideFilterAtTwoPercent);
    }

    @Test
    @Order(17)
    @DisplayName("steps 21-23: a cutoff equal to a q-value in the file passes (<=, never <)")
    void inclusiveCutoff() throws IOException, InterruptedException, TimeoutException {
        step("21-23 boundary", scenario::aCutoffEqualToAQValuePasses);
    }

    @Test
    @Order(18)
    @DisplayName("step 24: the learned feature weights and their ranking equal the artefact's")
    void learnedWeights() throws IOException, InterruptedException, TimeoutException {
        step("24", scenario::learnedWeightsMatchTheArtefact);
    }

    @Test
    @Order(19)
    @DisplayName(
            "step 25: PDV, absent before, installs on first use and draws the figure of a PSM"
                    + " the test chose from the raw table")
    void pdv() throws IOException, InterruptedException, TimeoutException {
        step(
                "25",
                () -> {
                    scenario.pdvDrawsAKnownPsm();
                    List<Map<String, String>> chosen = tierA.productDisplay();
                    assertTrue(
                            !chosen.isEmpty()
                                    && chosen.stream()
                                            .allMatch(
                                                    each ->
                                                            each.equals(
                                                                    Map.of(
                                                                            PdvDisplay.DISPLAY,
                                                                            tierA.display()))),
                            () ->
                                    "the product read DISPLAY from the fresh home's environment: "
                                            + chosen);
                });
    }

    @Test
    @Order(20)
    @DisplayName(
            "step 26: the real converter, absent before, installs on first use and converts; the"
                    + " XML is valid against the JAR's schema and holds the raw table's PSMs")
    void limelightConversion() throws IOException, InterruptedException, TimeoutException {
        step("26", scenario::limelightConverts);
    }

    @Test
    @Order(21)
    @DisplayName(
            "step 27: the upload to the loopback fake (D-007) with a test key; the fake received"
                    + " exactly the converted file, valid, and the screen shows its tracking id")
    void upload() throws IOException, InterruptedException, TimeoutException {
        step(
                "27",
                () -> {
                    fake =
                            FakeLimelightServer.start(
                                    KEY, LIMELIGHT_PROJECT, scenario.installedConverter());
                    scenario.uploadsToTheEndpoint(
                            new FakeLimelightEndpoint(fake, LIMELIGHT_PROJECT, KEY));
                });
    }

    @Test
    @Order(22)
    @DisplayName(
            "step 28: provenance recomputed from disk -- every declared file's MD5 and SHA-256,"
                    + " every tool binary and JAR, versions, argument arrays -- shown as recorded,"
                    + " and the key in no file")
    void provenance() throws IOException, InterruptedException, TimeoutException {
        step("28", scenario::provenanceHoldsAgainstTheDisk);
    }

    @Test
    @Order(23)
    @DisplayName(
            "steps 29-30: closed through its own stop(), relaunched over a new composition root"
                    + " from the same home; the project, run, results, filters, tools and"
                    + " provenance are coherent")
    void relaunch() throws IOException, InterruptedException, TimeoutException {
        step(
                "29-30",
                () -> {
                    scenario.recordWhatIsShownBeforeTheClose();
                    tierA.stopApplication();
                    start();
                    scenario.theRelaunchedApplicationIsCoherent();
                });
    }
}
