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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.cometgui.domain.run.AttemptOutcome;
import org.cometgui.domain.run.IndexMode;
import org.cometgui.domain.run.RunLayout;
import org.cometgui.params.comet.model.DecoySource;
import org.cometgui.workflow.engine.ReuseRefusedException;
import org.cometgui.workflow.engine.RunRequest;
import org.cometgui.workflow.engine.RunResult;
import org.cometgui.workflow.engine.StepStateListener;
import org.cometgui.workflow.state.EngineStep;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * {@code R-CMT-06}, revision 22, with {@code decoy_search = 2}: Comet writes a decoy pepXML beside
 * each target pepXML, and a PIN row's hit is in the file its label names. A REAL Comet 2026.03.0
 * search of {@link IdentifiedOnlyCut} (identified proteins only, NOT FOR RATES) at five results per
 * spectrum, through the merge: the rows left out, found again here by label, and the merge's copies
 * -- one of each of the four pepXML -- each without exactly the hits of its own rows left out,
 * those without any byte for byte.
 */
@EnabledOnOs(
        value = OS.LINUX,
        disabledReason =
                "only the linux/x86-64 Comet binary has ever been executed in this project")
class RealSeparateDecoyRepeatsTest {

    private static final Pattern SPEC_ID = Pattern.compile("^(k562_[34])_[0-9]+_[0-9]+_[0-9]+$");

    @Test
    @DisplayName(
            "separate decoys: each row left out is cut from the pepXML its label names, and only"
                    + " there")
    void eachRepeatFromItsOwnFile(@TempDir Path scratch)
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        Path root = scratch.toRealPath();
        Path comet = RealComet.stageComet(RealComet.NEWER, root.resolve("bin/comet"));
        Path inputs = Files.createDirectories(root.resolve("inputs"));
        List<Path> spectra = RealComet.spectra(inputs);
        Path fasta = IdentifiedOnlyCut.cut(inputs.resolve("identified-only-cut.fasta"));
        try (RealProject project = RealProject.create(root.resolve("project"))) {
            PreparedRun prepared =
                    project.prepare(
                            new SearchRequest(
                                    RealComet.model(
                                            RealComet.NEWER,
                                            fasta,
                                            DecoySource.COMET_INTERNAL_SEPARATE,
                                            4),
                                    spectra,
                                    RealComet.selection(RealComet.NEWER, comet),
                                    IndexMode.NONE));
            RunResult result =
                    project.engine()
                            .start(
                                    new RunRequest(
                                            project.store(),
                                            project.lock(),
                                            prepared.layout(),
                                            prepared.plan(),
                                            prepared.inputs(),
                                            Set.of(),
                                            prepared.actions(),
                                            RealProject.application(),
                                            prepared.settings()),
                                    StepStateListener.NONE)
                            .await(RealProject.RUN_BOUND)
                            .orElseThrow();
            assertEquals(AttemptOutcome.SUCCEEDED, result.outcome(), result.failures()::toString);
            RunLayout layout = prepared.layout();
            List<Path> pins = List.of(layout.pinFile("k562_3"), layout.pinFile("k562_4"));
            assertEquals(List.of(), RepeatedPinRows.atTwoCharges(pins), "outside the ruling");
            List<String> repeats = RepeatedPinRows.in(pins);
            assertFalse(repeats.isEmpty(), "Comet repeats a row of this search: " + repeats);
            assertEquals(repeats, RunEvidence.recordedRepeats(layout));
            // Which file each repeat's hit is in, by its label, read here from its PIN row.
            Map<String, Integer> expected = new TreeMap<>();
            for (String base : List.of("k562_3", "k562_4")) {
                expected.put(base + ".pep.xml", 0);
                expected.put(base + ".decoy.pep.xml", 0);
            }
            for (String repeat : repeats) {
                String id = repeat.substring(0, repeat.indexOf(' '));
                Matcher base = SPEC_ID.matcher(id);
                assertTrue(base.matches(), id);
                String label = null;
                for (String line :
                        Files.readAllLines(
                                layout.pinFile(base.group(1)), StandardCharsets.ISO_8859_1)) {
                    if (line.startsWith(id + "\t")) {
                        label = line.split("\t", 3)[1];
                    }
                }
                expected.merge(
                        base.group(1) + ("-1".equals(label) ? ".decoy.pep.xml" : ".pep.xml"),
                        1,
                        Integer::sum);
            }
            Path directory = RepeatedRows.directory(layout);
            Map<String, Integer> removed = new TreeMap<>();
            try (Stream<Path> copies = Files.list(directory)) {
                for (Path copy : copies.toList()) {
                    Path source = layout.cometOutputDirectory().resolve(copy.getFileName());
                    int cut = hits(source) - hits(copy);
                    removed.put(String.valueOf(copy.getFileName()), cut);
                    if (cut == 0) {
                        assertEquals(RealComet.sha256(source), RealComet.sha256(copy), copy + "");
                    }
                }
            }
            assertEquals(expected, removed, "hits cut from each copy, against the PIN's labels");
            Map<String, String> merge = RunEvidence.finished(layout, EngineStep.MERGE_PIN);
            assertEquals("4", merge.get(RepeatedRows.COPIES));
            List<String> recorded = new ArrayList<>();
            for (int index = 1; index <= 4; index++) {
                String prefix = RepeatedRows.COPY_PREFIX + "0" + index + ".";
                recorded.add(
                        Path.of(merge.get(prefix + RepeatedRows.COPY_FILE)).getFileName()
                                + " "
                                + merge.get(prefix + RepeatedRows.COPY_REMOVED));
            }
            assertEquals(
                    List.of(
                            "k562_3.pep.xml " + expected.get("k562_3.pep.xml"),
                            "k562_3.decoy.pep.xml " + expected.get("k562_3.decoy.pep.xml"),
                            "k562_4.pep.xml " + expected.get("k562_4.pep.xml"),
                            "k562_4.decoy.pep.xml " + expected.get("k562_4.decoy.pep.xml")),
                    recorded);
        }
    }

    private static int hits(Path pepXml) throws IOException {
        String text = Files.readString(pepXml, StandardCharsets.ISO_8859_1);
        int count = 0;
        for (int at = text.indexOf("<search_hit ");
                at >= 0;
                at = text.indexOf("<search_hit ", at + 1)) {
            count++;
        }
        return count;
    }
}
