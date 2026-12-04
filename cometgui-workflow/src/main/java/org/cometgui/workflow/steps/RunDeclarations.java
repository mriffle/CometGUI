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

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.cometgui.domain.run.OutputBase;
import org.cometgui.domain.run.RunLayout;
import org.cometgui.domain.run.SpectrumInput;
import org.cometgui.params.comet.model.DecoySource;
import org.cometgui.tools.comet.CometPepXmlRepair;
import org.cometgui.workflow.engine.DeclaredFile;
import org.cometgui.workflow.engine.StepDeclaration;

/**
 * Every file each Comet step reads and writes, and the invocations it makes, derived from the run's
 * identity alone (design decision P8-12): the declarations the engine hashes into provenance and
 * re-hashes before it reuses a step.
 *
 * <p>Pure: nothing here touches the disk. A step's declaration is fixed before the step runs, so it
 * is computed from what the run recorded, never from what the step finds.
 *
 * <h2>Roles</h2>
 *
 * <p>The {@code role} of each provenance file record: {@value #SPECTRUM}, {@value #FASTA}, {@value
 * #INDEX} (an index Comet searches, cached or chosen), {@value #PARAMS}, {@value #PEP_XML}, {@value
 * #DECOY_PEP_XML}, {@value #PIN} and {@value #MERGED_PIN}; on Windows, when {@code run-comet}
 * repaired a pepXML's path attributes (Phase 16 unit 10h), {@value #PEP_XML_ORIGINAL} and {@value
 * #DECOY_PEP_XML_ORIGINAL} for Comet's own files, kept beside the copies the other roles name.
 */
final class RunDeclarations {

    /** A spectrum file. */
    static final String SPECTRUM = "spectrum";

    /** The FASTA. */
    static final String FASTA = "fasta";

    /** A Comet index. */
    static final String INDEX = "comet-index";

    /** The archived canonical parameter file. */
    static final String PARAMS = "comet-params";

    /** One input's pepXML. */
    static final String PEP_XML = "pepxml";

    /** One input's separate decoy pepXML ({@code decoy_search = 2}). */
    static final String DECOY_PEP_XML = "decoy-pepxml";

    /** Comet's own pepXML of one input, kept when {@code run-comet} repaired it (Windows). */
    static final String PEP_XML_ORIGINAL = "pepxml-original";

    /** Comet's own separate decoy pepXML of one input, kept when it was repaired (Windows). */
    static final String DECOY_PEP_XML_ORIGINAL = "decoy-pepxml-original";

    /**
     * What Comet's original pepXML is renamed to, after the base: {@code
     * <base>.pep.comet-original.xml}. It does not end in {@code .pep.xml}, so no reader and no
     * listing of pepXML files can take it for one, and no other input's output can carry its name.
     */
    static final String PEP_XML_ORIGINAL_SUFFIX = ".pep.comet-original.xml";

    /** What Comet's original separate decoy pepXML is renamed to, after the base. */
    static final String DECOY_PEP_XML_ORIGINAL_SUFFIX = ".decoy.pep.comet-original.xml";

    /** One input's PIN. */
    static final String PIN = "pin";

    /** The merged PIN. */
    static final String MERGED_PIN = "merged-pin";

    /** The stage identifier of the index build's one invocation. */
    static final String INDEX_INVOCATION = "comet-index";

    /** The suffix of the decoy pepXML Comet writes with {@code decoy_search = 2}. */
    static final String DECOY_PEP_XML_SUFFIX = ".decoy.pep.xml";

    private RunDeclarations() {}

    /** The role of the recorded database: an index searched as it is, or a FASTA. */
    static String databaseRole(CometRun run) {
        return PreRunChecks.isIndex(run.database()) ? INDEX : FASTA;
    }

    /** The separate decoy pepXML of one input. */
    static Path decoyPepXml(RunLayout layout, String base) {
        return layout.cometOutputDirectory().resolve(base + DECOY_PEP_XML_SUFFIX);
    }

    /** Where Comet's original pepXML of one input is kept when {@code run-comet} repaired it. */
    static Path pepXmlOriginal(RunLayout layout, String base) {
        return layout.cometOutputDirectory().resolve(base + PEP_XML_ORIGINAL_SUFFIX);
    }

    /** Where Comet's original separate decoy pepXML of one input is kept when it was repaired. */
    static Path decoyPepXmlOriginal(RunLayout layout, String base) {
        return layout.cometOutputDirectory().resolve(base + DECOY_PEP_XML_ORIGINAL_SUFFIX);
    }

    /** Whether Comet writes a separate decoy pepXML per input. */
    static boolean separateDecoys(CometRun run) {
        return run.decoySource() == DecoySource.COMET_INTERNAL_SEPARATE;
    }

    /** {@code serialise-comet-params}: the archived parameter file, written before the run. */
    static StepDeclaration serialise(CometRun run) {
        return new StepDeclaration(
                List.of(DeclaredFile.output(PARAMS, run.layout().cometParamsFile())), List.of());
    }

    /** {@code hash-inputs}: every spectrum file and the database. */
    static StepDeclaration hashInputs(CometRun run) {
        List<DeclaredFile> files = new ArrayList<>();
        for (SpectrumInput spectrum : run.identity().spectra()) {
            files.add(DeclaredFile.input(SPECTRUM, spectrum.file().path()));
        }
        files.add(DeclaredFile.input(databaseRole(run), run.database()));
        return new StepDeclaration(files, List.of());
    }

    /**
     * {@code build-comet-index}: reads the archived parameters and the FASTA, writes the cached
     * index, and invokes Comet once when the index is to be built.
     */
    static StepDeclaration buildIndex(CometRun run) {
        IndexCacheEntry entry =
                run.cacheEntry()
                        .orElseThrow(
                                () ->
                                        new IllegalStateException(
                                                "a run without an index mode has no index step"));
        return new StepDeclaration(
                List.of(
                        DeclaredFile.input(PARAMS, run.layout().cometParamsFile()),
                        DeclaredFile.input(FASTA, run.database()),
                        DeclaredFile.output(INDEX, entry.indexFile())),
                run.buildIndex() ? List.of(INDEX_INVOCATION) : List.of());
    }

    /**
     * {@code run-comet}: reads every spectrum file, what Comet searches and the archived
     * parameters; writes each input's pepXML and PIN (and decoy pepXML); one invocation per input.
     * On Windows only, each pepXML's original is also declared, as an optional output: it is
     * written exactly when the step repaired that pepXML (Phase 16 unit 10h).
     */
    static StepDeclaration runComet(CometRun run) {
        List<DeclaredFile> files = new ArrayList<>();
        for (SpectrumInput spectrum : run.identity().spectra()) {
            files.add(DeclaredFile.input(SPECTRUM, spectrum.file().path()));
        }
        files.add(
                DeclaredFile.input(
                        run.cacheEntry().isPresent() ? INDEX : databaseRole(run), run.searched()));
        files.add(DeclaredFile.input(PARAMS, run.layout().cometParamsFile()));
        List<String> invocations = new ArrayList<>();
        for (OutputBase output : run.outputs()) {
            files.addAll(outputsOf(run, output.base(), true));
            if (run.pepXmlRepair().active()) {
                files.add(
                        DeclaredFile.optionalOutput(
                                PEP_XML_ORIGINAL, pepXmlOriginal(run.layout(), output.base())));
                if (separateDecoys(run)) {
                    files.add(
                            DeclaredFile.optionalOutput(
                                    DECOY_PEP_XML_ORIGINAL,
                                    decoyPepXmlOriginal(run.layout(), output.base())));
                }
            }
            invocations.add(output.stageId());
        }
        return new StepDeclaration(files, invocations);
    }

    /**
     * The pepXML repair's settings: on Windows, the rule in a sentence, the code page read at run
     * time, the attributes and where an original is kept; otherwise none, so that nothing a run
     * records off Windows changes. They are fixed when the run is prepared, like every {@code
     * comet.*} key; whether a repair was then made is what {@code files[]} says -- a {@value
     * #PEP_XML_ORIGINAL} output exists exactly when it was, with both files' digests.
     *
     * @param run the run
     * @return the settings, possibly empty
     */
    static Map<String, String> pepXmlRepairSettings(CometRun run) {
        if (!run.pepXmlRepair().active()) {
            return Map.of();
        }
        String codePage = run.pepXmlRepair().codePage();
        List<String> attributes = new ArrayList<>();
        for (CometPepXmlRepair.Attribute attribute : CometPepXmlRepair.ATTRIBUTES) {
            attributes.add(attribute.toString());
        }
        Path directory = run.layout().cometOutputDirectory();
        String named = directory + directory.getFileSystem().getSeparator() + "<base>";
        String original = named + PEP_XML_ORIGINAL_SUFFIX;
        String copy = named + RunLayout.PEP_XML_SUFFIX;
        Map<String, String> settings = new TreeMap<>();
        settings.put(CometWorkflow.PEPXML_REPAIR_CODE_PAGE_SETTING, codePage);
        settings.put(CometWorkflow.PEPXML_REPAIR_ATTRIBUTES_SETTING, String.join(" ", attributes));
        settings.put(CometWorkflow.PEPXML_REPAIR_ORIGINAL_SETTING, original);
        settings.put(
                CometWorkflow.PEPXML_REPAIR_SETTING,
                "on Windows, Comet writes the paths in "
                        + String.join(", ", attributes)
                        + " of its pepXML in this system's code page ("
                        + codePage
                        + ") although the file says it is UTF-8; when it does, run-comet keeps"
                        + " Comet's file byte for byte as "
                        + original
                        + " ("
                        + PEP_XML_ORIGINAL
                        + "; a separate decoy pepXML as <base>"
                        + DECOY_PEP_XML_ORIGINAL_SUFFIX
                        + ", "
                        + DECOY_PEP_XML_ORIGINAL
                        + ") and writes "
                        + copy
                        + " ("
                        + PEP_XML
                        + ") with those attributes alone decoded from "
                        + codePage
                        + " and written as UTF-8, every other byte unchanged; every reader of the"
                        + " pepXML -- validate-comet-outputs, the results, the PDV mzTab and the"
                        + " Limelight converter -- reads "
                        + copy
                        + ". files[] records a "
                        + PEP_XML_ORIGINAL
                        + " output, with its digests beside the copy's, exactly when the repair was"
                        + " made; without one, "
                        + copy
                        + " is Comet's own file, unchanged");
        return settings;
    }

    /** {@code validate-comet-outputs}: reads every output Comet wrote. */
    static StepDeclaration validateOutputs(CometRun run) {
        List<DeclaredFile> files = new ArrayList<>();
        for (OutputBase output : run.outputs()) {
            files.addAll(outputsOf(run, output.base(), false));
        }
        return new StepDeclaration(files, List.of());
    }

    /** {@code merge-pin}: reads every PIN, writes the merged PIN. */
    static StepDeclaration mergePin(CometRun run) {
        List<DeclaredFile> files = new ArrayList<>();
        for (OutputBase output : run.outputs()) {
            files.add(DeclaredFile.input(PIN, run.layout().pinFile(output.base())));
        }
        files.add(DeclaredFile.output(MERGED_PIN, run.layout().mergedPinFile()));
        return new StepDeclaration(files, List.of());
    }

    /** One input's Comet outputs, as written ({@code written}) or as read. */
    private static List<DeclaredFile> outputsOf(CometRun run, String base, boolean written) {
        RunLayout layout = run.layout();
        List<DeclaredFile> files = new ArrayList<>();
        files.add(file(written, PEP_XML, layout.pepXmlFile(base)));
        files.add(file(written, PIN, layout.pinFile(base)));
        if (separateDecoys(run)) {
            files.add(file(written, DECOY_PEP_XML, decoyPepXml(layout, base)));
        }
        return files;
    }

    private static DeclaredFile file(boolean written, String role, Path path) {
        return written ? DeclaredFile.output(role, path) : DeclaredFile.input(role, path);
    }
}
