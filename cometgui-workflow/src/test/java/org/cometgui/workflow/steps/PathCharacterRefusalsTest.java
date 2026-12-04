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

package org.cometgui.workflow.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.cometgui.domain.project.ProjectId;
import org.cometgui.domain.project.ProjectLayout;
import org.cometgui.domain.run.IndexMode;
import org.cometgui.domain.run.RunId;
import org.cometgui.domain.tools.HostOperatingSystem;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.params.comet.model.CometParameters;
import org.cometgui.params.comet.model.DecoySource;
import org.cometgui.params.comet.model.ValueOrigin;
import org.cometgui.params.percolator.PercolatorSettings;
import org.cometgui.params.percolator.resolution.DownstreamStage;
import org.cometgui.provenance.hashing.CachingHashService;
import org.cometgui.tools.comet.CometPepXmlRepair;
import org.cometgui.tools.percolator.PoutCommandLineRepair;
import org.cometgui.workflow.storage.ProjectLock;
import org.cometgui.workflow.storage.ProjectStore;
import org.cometgui.workflow.storage.RunStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Phase 16 unit 10f through the workflow's own pre-run path: on Windows, a project runs folder, a
 * spectrum folder or a spectrum file name outside ASCII is refused ({@code CometPepXmlPathGuard});
 * on every platform, the characters measured to break Comet's or Percolator's XML are refused in
 * the paths measured to carry them ({@code XmlPathCharacterGuard}) -- by Run readiness and by
 * {@code prepare}, which then creates no run directory, so no {@code comet.params} is written and
 * no Comet output can exist. The module's tests run under {@code LANG=C.UTF-8} ({@code
 * cometgui-workflow/pom.xml}), so the accented folders here are real.
 */
class PathCharacterRefusalsTest {

    private static final String NOT_PLAIN =
            ", which is not a plain English letter, digit or punctuation mark.";

    /** The Windows code page these tests give the pre-run check: unit 10h reads it at run time. */
    private static final String CODE_PAGE = "Cp1252";

    private static final String IN_1252 =
            ", which this Windows system's code page (windows-1252) cannot represent.";

    private static final String RUNS_TAIL =
            " Windows hands Comet a damaged path when the folder it writes its results to holds"
                    + " such a letter, so Comet could not run. CometGUI keeps its project in this"
                    + " folder and cannot move it: a search can run from a Windows account whose"
                    + " folder name uses only letters this code page holds, or once Windows's"
                    + " language for non-Unicode programs is set to one whose code page holds the"
                    + " letter.";

    private static final String FOLDER_TAIL =
            " Windows hands Comet a damaged path when a spectrum file's folder holds such a letter,"
                    + " so Comet could not read the spectra. Choose a folder whose full path has"
                    + " only letters this code page holds -- for example C:\\CometData -- move the"
                    + " spectrum files there and choose them again.";

    private static final String NAME_TAIL =
            " On Windows, Comet cannot write its results correctly when a spectrum file's name"
                    + " holds such a letter (one outside ASCII), so the search would fail after"
                    + " Comet. Rename the file using only plain English letters, digits and"
                    + " ordinary punctuation, and choose it again.";

    private static final String XML_ONE = ", a character XML gives a meaning of its own.";

    private static final String INTO_PEPXML =
            " Comet writes it into its results file (the pepXML) without the escaping XML needs,"
                    + " so the results could not be read and the search would fail after Comet.";

    private static final String PERCOLATOR =
            " Percolator writes it into its XML output without the escaping XML needs, so that"
                    + " output, which the Limelight conversion reads, could not be read.";

    @TempDir private Path directory;

    private FakeSearch fake;

    private CachingHashService hashes;

    @BeforeEach
    void setUp() throws IOException {
        fake = FakeSearch.create(directory);
        hashes = FakeSearch.hashes();
    }

    /** A project, created, under {@code parent}. */
    private ProjectLayout project(Path parent) throws IOException {
        Files.createDirectories(parent);
        ProjectLayout project = new ProjectLayout(parent.resolve("project"));
        new ProjectStore(Clock.systemUTC()).create(project, new ProjectId("paths"));
        return project;
    }

    /** The fixture's spectrum file {@code index} copied to {@code folder/name}. */
    private Path spectrum(int index, Path folder, String name) throws IOException {
        Files.createDirectories(folder);
        return Files.copy(fake.spectra().get(index), folder.resolve(name));
    }

    private CometParameters model() {
        return fake.model(DecoySource.COMET_INTERNAL_CONCATENATED);
    }

    private List<String> problems(
            boolean windows, ProjectLayout project, CometParameters model, List<Path> spectra)
            throws IOException {
        return FakeSearch.checks(hashes, windows, CODE_PAGE)
                .check(project, model, spectra, fake.selection(), IndexMode.NONE)
                .report()
                .problems();
    }

    /** The workflow, on Windows in code page 1252 (both repairs and the guard read it). */
    private CometWorkflow workflow(boolean windows) {
        return new CometWorkflow(
                hashes,
                RealComet.BUILD,
                windows,
                CometWorkflow.rosetta2NotChecked(),
                PoutCommandLineRepair.on(
                        windows ? HostOperatingSystem.WINDOWS : HostOperatingSystem.LINUX,
                        CODE_PAGE),
                CometPepXmlRepair.on(
                        windows ? HostOperatingSystem.WINDOWS : HostOperatingSystem.LINUX,
                        CODE_PAGE));
    }

    /**
     * Asserts that Run readiness and {@code prepare} both refuse with exactly {@code expected}
     * among their problems, and that no run directory -- so no comet.params, no Comet output --
     * exists afterwards.
     */
    private void refusedBeforeARun(
            boolean windows, ProjectLayout project, SearchRequest request, List<String> expected)
            throws IOException {
        CometWorkflow workflow = workflow(windows);
        PreRunReport readiness = workflow.check(project, request);
        for (String refusal : expected) {
            assertTrue(readiness.problems().contains(refusal), readiness::message);
        }
        try (ProjectLock lock = ProjectLock.acquire(project, Clock.systemUTC())) {
            RunStore store = new RunStore(project, Clock.systemUTC(), () -> new RunId("refused"));
            RunBlockedException blocked =
                    assertThrows(
                            RunBlockedException.class,
                            () ->
                                    workflow.prepare(
                                            store, lock, request, RealProject.application()));
            assertEquals(readiness.problems(), blocked.report().problems());
        }
        try (Stream<Path> runs = Files.list(project.runsDirectory())) {
            assertEquals(List.of(), runs.toList(), "no run directory");
        }
        try (Stream<Path> everything = Files.walk(project.root())) {
            assertEquals(
                    List.of(),
                    everything
                            .map(path -> String.valueOf(path.getFileName()))
                            .filter(
                                    name ->
                                            name.equals("comet.params")
                                                    || name.endsWith(".pep.xml")
                                                    || name.endsWith(".pin"))
                            .toList(),
                    "no comet.params and no Comet output anywhere in the project");
        }
    }

    @Test
    @DisplayName(
            "on Windows a runs folder and a spectrum folder are refused only for a letter the"
                    + " code page cannot represent (unit 10h lifted the rest), an accented spectrum"
                    + " name still, after every other problem; off Windows the same search is not")
    void windowsRefusesAccentedPaths() throws IOException {
        ProjectLayout project = project(fake.root().resolve("prot\u00e9omique \u0142"));
        Path folder = fake.root().resolve("spectres \u0142\u00e9");
        List<Path> spectra =
                List.of(
                        spectrum(0, folder, "k562_3.mzML"),
                        spectrum(1, fake.root().resolve("donn\u00e9es"), "prot\u00e9ome.mzML"));
        List<String> elsewhere = problems(false, project, model(), spectra);
        assertFalse(
                elsewhere.stream().anyMatch(problem -> problem.contains("code page")),
                elsewhere::toString);
        List<String> expected = new ArrayList<>(elsewhere);
        expected.add(
                "The project's runs folder "
                        + project.runsDirectory().toAbsolutePath()
                        + " holds '\u0142' (U+0142)"
                        + IN_1252
                        + RUNS_TAIL);
        expected.add(
                "The folder "
                        + folder.toAbsolutePath()
                        + " of spectrum file 1 holds '\u0142' (U+0142)"
                        + IN_1252
                        + FOLDER_TAIL);
        expected.add(
                "The name of spectrum file 2, prot\u00e9ome.mzML (in "
                        + fake.root().resolve("donn\u00e9es").toAbsolutePath()
                        + "), holds '\u00e9' (U+00E9)"
                        + NOT_PLAIN
                        + NAME_TAIL);
        assertEquals(expected, problems(true, project, model(), spectra));
    }

    @Test
    @DisplayName(
            "LIFTED on Windows: a project under \"prot\u00e9omique run\" with its spectra in"
                    + " \"donn\u00e9es\" is prepared -- a run directory and comet.params, nothing"
                    + " refused")
    void windowsPreparesWhatTheCodePageHolds() throws IOException, RunBlockedException {
        ProjectLayout accented = project(fake.root().resolve("prot\u00e9omique run"));
        List<Path> spectra =
                List.of(spectrum(0, fake.root().resolve("donn\u00e9es"), "k562_3.mzML"));
        SearchRequest request =
                new SearchRequest(model(), spectra, fake.selection(), IndexMode.NONE);
        CometWorkflow workflow = workflow(true);
        assertEquals(List.of(), workflow.check(accented, request).problems());
        try (ProjectLock lock = ProjectLock.acquire(accented, Clock.systemUTC())) {
            RunStore store = new RunStore(accented, Clock.systemUTC(), () -> new RunId("lifted"));
            PreparedRun prepared =
                    workflow.prepare(store, lock, request, RealProject.application());
            assertTrue(Files.isRegularFile(prepared.layout().cometParamsFile()));
            assertEquals(
                    "Cp1252",
                    prepared.settings().get(CometWorkflow.PEPXML_REPAIR_CODE_PAGE_SETTING));
        }
    }

    @Test
    @DisplayName(
            "on Windows Run readiness and prepare both refuse a project folder, and a plain"
                    + " project's spectrum folder, holding a letter the code page cannot represent:"
                    + " no run directory, no comet.params, no Comet output")
    void windowsRefusalCreatesNoRun() throws IOException {
        ProjectLayout accented = project(fake.root().resolve("prot\u00e9omique \u0142"));
        refusedBeforeARun(
                true,
                accented,
                fake.request(DecoySource.COMET_INTERNAL_CONCATENATED, IndexMode.NONE),
                List.of(
                        "The project's runs folder "
                                + accented.runsDirectory().toAbsolutePath()
                                + " holds '\u0142' (U+0142)"
                                + IN_1252
                                + RUNS_TAIL));
        ProjectLayout plain = project(fake.root().resolve("plain-project"));
        Path folder = fake.root().resolve("donn\u0142es");
        List<Path> spectra = List.of(spectrum(0, folder, "k562_3.mzML"));
        refusedBeforeARun(
                true,
                plain,
                new SearchRequest(model(), spectra, fake.selection(), IndexMode.NONE),
                List.of(
                        "The folder "
                                + folder.toAbsolutePath()
                                + " of spectrum file 1 holds '\u0142' (U+0142)"
                                + IN_1252
                                + FOLDER_TAIL));
        assertEquals(
                List.of(),
                new CometWorkflow(hashes, RealComet.BUILD, false)
                        .check(
                                accented,
                                new SearchRequest(
                                        model(), spectra, fake.selection(), IndexMode.NONE))
                        .problems(),
                "off Windows both are searched");
    }

    @Test
    @DisplayName(
            "on every platform '&', '<' and '\"' in the FASTA's path and in a spectrum file's name"
                    + " are refused before a run exists; '>' and ''' are not")
    void xmlBreakingCharactersRefusedEverywhere() throws IOException {
        ProjectLayout project = project(fake.root().resolve("plain-project"));
        Path fasta = Files.createDirectories(fake.root().resolve("f&older")).resolve("db.fasta");
        Files.copy(fake.fasta(), fasta);
        CometParameters model =
                model().withText("database_name", fasta.toString(), ValueOrigin.USER);
        Path named = spectrum(0, fake.root().resolve("data"), "k562<3.mzML");
        List<String> expected =
                List.of(
                        "database_name (Sequence database (FASTA)) = "
                                + fasta
                                + " holds '&' (U+0026)"
                                + XML_ONE
                                + INTO_PEPXML
                                + " Rename the folder or the file so that its path does not hold"
                                + " it, and choose it again.",
                        "The name of spectrum file 1, k562<3.mzML (in "
                                + named.getParent()
                                + "), holds '<' (U+003C)"
                                + XML_ONE
                                + INTO_PEPXML
                                + " Rename the file without it and choose it again.");
        for (boolean windows : List.of(false, true)) {
            assertEquals(expected, problems(windows, project, model, List.of(named)));
            refusedBeforeARun(
                    windows,
                    project,
                    new SearchRequest(model, List.of(named), fake.selection(), IndexMode.NONE),
                    expected);
        }
        Path harmless = Files.createDirectories(fake.root().resolve("a>b's")).resolve("db.fasta");
        Files.copy(fake.fasta(), harmless);
        assertEquals(
                List.of(),
                problems(
                        false,
                        project,
                        model().withText("database_name", harmless.toString(), ValueOrigin.USER),
                        List.of(spectrum(1, fake.root().resolve("x>y'z"), "k562'>4.mzML"))));
    }

    @Test
    @DisplayName(
            "in an index mode the index Comet is given is judged, not the FASTA's folder: a"
                    + " project folder holding '&' is refused, a FASTA folder holding it is not")
    void indexModes() throws IOException {
        ProjectLayout odd = project(fake.root().resolve("p&roject"));
        ProjectLayout plain = project(fake.root().resolve("plain-project"));
        Path fasta = Files.createDirectories(fake.root().resolve("f&older")).resolve("db.fasta");
        Files.copy(fake.fasta(), fasta);
        CometParameters model =
                model().withText("database_name", fasta.toString(), ValueOrigin.USER);
        PreRunChecks checks = FakeSearch.checks(hashes, false);
        for (IndexMode mode : List.of(IndexMode.PEPTIDE, IndexMode.FRAGMENT_ION)) {
            PreRunChecks.Outcome outcome =
                    checks.check(plain, model(), fake.spectra(), fake.selection(), mode);
            assertEquals(List.of(), outcome.report().problems(), mode::wireName);
            PreRunChecks.Outcome refused =
                    checks.check(odd, model(), fake.spectra(), fake.selection(), mode);
            Path index = refused.cacheEntry().orElseThrow().indexFile().toAbsolutePath();
            assertEquals(
                    List.of(
                            "The index Comet would search, "
                                    + index
                                    + ", holds '&' (U+0026)"
                                    + XML_ONE
                                    + INTO_PEPXML
                                    + " The index is kept in the project's folder and named after"
                                    + " the FASTA. CometGUI cannot"
                                    + " move the project, so if its folder holds it, a search"
                                    + " without an index mode, which gives Comet the FASTA itself,"
                                    + " still works; if the FASTA's name holds it, rename the FASTA"
                                    + " without it and choose it again."),
                    refused.report().problems(),
                    mode::wireName);
            assertEquals(
                    List.of(),
                    checks.check(plain, model, fake.spectra(), fake.selection(), mode)
                            .report()
                            .problems(),
                    () -> mode.wireName() + ": the FASTA's folder is not in the pepXML");
        }
        assertEquals(1, problems(false, plain, model, fake.spectra()).size(), "but with none");
    }

    @Test
    @DisplayName(
            "a Percolator that will write XML is refused when the runs folder or its own path"
                    + " holds '&' or '<', on every platform, at readiness and prepare; one that"
                    + " will not write XML is not")
    void percolatorWritingXml() throws IOException {
        Path exe =
                FakePercolator.write(
                        fake.root().resolve("too<ls").resolve("percolator"),
                        FakePercolator.Behaviour.normal());
        ToolOffer offer =
                FakePercolator.offer(
                        exe, "3.07.1", ToolOrigin.MANAGED, FakePercolator.EVERY, List.of());
        Set<DownstreamStage> limelight = Set.of(DownstreamStage.LIMELIGHT_CONVERSION);
        PercolatorChoice xml =
                FakePercolator.choice(
                        offer, List.of(offer), limelight, PercolatorSettings.defaults());
        PercolatorChoice tables =
                FakePercolator.choice(
                        offer, List.of(offer), Set.of(), PercolatorSettings.defaults());
        ProjectLayout project = project(fake.root().resolve("r&uns"));
        List<String> expected =
                List.of(
                        "The project's runs folder "
                                + project.runsDirectory().toAbsolutePath()
                                + " holds '&' (U+0026)"
                                + XML_ONE
                                + PERCOLATOR
                                + " CometGUI keeps its project in this folder and cannot move it,"
                                + " so a"
                                + " Limelight export cannot be made from it; the search and"
                                + " Percolator's results can, with the Limelight export turned"
                                + " off.",
                        "The Percolator executable "
                                + exe.toAbsolutePath()
                                + " holds '<' (U+003C)"
                                + XML_ONE
                                + PERCOLATOR
                                + " Choose a Percolator whose path does not hold it.");
        assertEquals(
                expected,
                PreRunChecks.percolatorProblems(
                        hashes, project, xml, CometWorkflow.rosetta2NotChecked()));
        assertEquals(
                List.of(),
                PreRunChecks.percolatorProblems(
                        hashes, project, tables, CometWorkflow.rosetta2NotChecked()),
                "no XML asked for, nothing judged");
        for (boolean windows : List.of(false, true)) {
            refusedBeforeARun(
                    windows,
                    project,
                    fake.request(DecoySource.COMET_INTERNAL_CONCATENATED, IndexMode.NONE)
                            .withPercolator(xml),
                    expected);
            assertEquals(
                    List.of(),
                    new CometWorkflow(hashes, RealComet.BUILD, windows)
                            .check(
                                    project,
                                    fake.request(
                                                    DecoySource.COMET_INTERNAL_CONCATENATED,
                                                    IndexMode.NONE)
                                            .withPercolator(tables))
                            .problems());
        }
    }

    @Test
    @DisplayName(
            "a decoy prefix holding '&' is the validator's error in Run readiness and prepare, on"
                    + " every platform, before a run directory exists; '>' is not (unit 10g)")
    void parameterValueRefusedBeforeARun() throws IOException {
        ProjectLayout project = project(fake.root().resolve("value-project"));
        List<Path> spectra = List.of(spectrum(0, fake.root().resolve("value-data"), "k562_3.mzML"));
        CometParameters model = model().withText("decoy_prefix", "DE&COY_", ValueOrigin.USER);
        SearchRequest request = new SearchRequest(model, spectra, fake.selection(), IndexMode.NONE);
        String expected =
                "decoy_prefix = DE&COY_ holds '&' (U+0026)"
                        + XML_ONE
                        + INTO_PEPXML
                        + " Remove it from the value, or use another character.";
        for (boolean windows : List.of(false, true)) {
            CometWorkflow workflow = new CometWorkflow(hashes, RealComet.BUILD, windows);
            PreRunReport readiness = workflow.check(project, request);
            assertTrue(readiness.blocked(), readiness::message);
            assertEquals(List.of(), readiness.problems());
            assertEquals(
                    List.of(expected),
                    readiness.validation().errors().stream()
                            .map(org.cometgui.params.comet.validation.Finding::message)
                            .toList());
            try (ProjectLock lock = ProjectLock.acquire(project, Clock.systemUTC())) {
                RunStore store =
                        new RunStore(project, Clock.systemUTC(), () -> new RunId("refused"));
                RunBlockedException blocked =
                        assertThrows(
                                RunBlockedException.class,
                                () ->
                                        workflow.prepare(
                                                store, lock, request, RealProject.application()));
                assertEquals(
                        List.of(expected),
                        blocked.report().validation().errors().stream()
                                .map(org.cometgui.params.comet.validation.Finding::message)
                                .toList());
            }
            try (Stream<Path> runs = Files.list(project.runsDirectory())) {
                assertEquals(List.of(), runs.toList(), "no run directory");
            }
        }
        CometParameters harmless = model().withText("decoy_prefix", "DE>COY_", ValueOrigin.USER);
        assertFalse(
                new CometWorkflow(hashes, RealComet.BUILD, false)
                        .check(
                                project,
                                new SearchRequest(
                                        harmless, spectra, fake.selection(), IndexMode.NONE))
                        .blocked());
    }
}
