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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.cometgui.domain.ports.FileHashes;
import org.cometgui.domain.run.RunLayout;
import org.cometgui.domain.secrets.SecretRedactor;
import org.cometgui.provenance.events.ProvenanceEventLog;
import org.cometgui.provenance.events.ProvenanceEventType;
import org.cometgui.tools.comet.PinMergeRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * {@link RepeatedRows} without a search: what a converter is told from a run's recorded merge --
 * before revision 22, with nothing left out, with copies, and with a record that cannot be used --
 * the words a row left out is said in, and the copies an earlier attempt left being cleared.
 */
class RepeatedRowsTest {

    private static final SecretRedactor REDACTOR = SecretRedactor.patternsOnly();

    @TempDir private Path root;

    private RunLayout run;

    @BeforeEach
    void layout() throws IOException {
        run = new RunLayout(root.resolve("project/runs/20261126T120000Z-run-0001"));
        for (Path directory : run.directories()) {
            Files.createDirectories(directory);
        }
    }

    private void merge(String state, Map<String, String> details) throws IOException {
        Map<String, String> payload = new LinkedHashMap<>(details);
        payload.put("stage", "merge-pin");
        payload.put("state", state);
        payload.put("attempt", "1");
        try (ProvenanceEventLog log = ProvenanceEventLog.openAppend(run.eventLogFile(), REDACTOR)) {
            log.append(ProvenanceEventType.STAGE_FINISHED, payload);
        }
    }

    private Map<String, String> copies(int dropped, int copies) {
        Map<String, String> details = new LinkedHashMap<>();
        details.put(RepeatedRows.DROPPED_ROWS, Integer.toString(dropped));
        details.put(RepeatedRows.COPY_DIRECTORY, RepeatedRows.directory(run).toString());
        details.put(RepeatedRows.COPIES, Integer.toString(copies));
        for (int index = 1; index <= copies; index++) {
            String prefix = RepeatedRows.COPY_PREFIX + "0" + index + ".";
            details.put(
                    prefix + RepeatedRows.COPY_FILE,
                    RepeatedRows.directory(run).resolve("k" + index + ".pep.xml").toString());
            details.put(prefix + RepeatedRows.COPY_MD5, "a".repeat(32));
            details.put(prefix + RepeatedRows.COPY_SHA256, Integer.toString(index).repeat(64));
        }
        return details;
    }

    @Test
    @DisplayName(
            "no event log, no merge, a merge recorded before revision 22, a merge that left out"
                    + " nothing: the converter reads Comet's own directory")
    void cometsOwnDirectory() throws IOException {
        assertEquals(Optional.empty(), RepeatedRows.forConverter(run, REDACTOR));
        try (ProvenanceEventLog log = ProvenanceEventLog.openAppend(run.eventLogFile(), REDACTOR)) {
            log.append(
                    ProvenanceEventType.STAGE_FINISHED,
                    Map.of("stage", "run-comet", "state", "succeeded"));
        }
        assertEquals(Optional.empty(), RepeatedRows.forConverter(run, REDACTOR));
        merge("succeeded", Map.of("merge.total-rows", "6472"));
        assertEquals(Optional.empty(), RepeatedRows.forConverter(run, REDACTOR));
        merge("succeeded", Map.of(RepeatedRows.DROPPED_ROWS, "0"));
        assertEquals(Optional.empty(), RepeatedRows.forConverter(run, REDACTOR));
    }

    @Test
    @DisplayName(
            "a merge that left out rows names its copies; a later attempt that reused the step"
                    + " (skipped) does not hide them; a later merge replaces them")
    void theCopies() throws IOException {
        merge("succeeded", copies(3, 2));
        merge("skipped", Map.of());
        RepeatedRows.ForConverter found = RepeatedRows.forConverter(run, REDACTOR).orElseThrow();
        assertEquals(RepeatedRows.directory(run), found.directory());
        assertEquals(3, found.droppedRows());
        assertEquals(
                Map.of(
                        "k1.pep.xml", new FileHashes("a".repeat(32), "1".repeat(64)),
                        "k2.pep.xml", new FileHashes("a".repeat(32), "2".repeat(64))),
                found.files());
        merge("succeeded", Map.of(RepeatedRows.DROPPED_ROWS, "0"));
        assertEquals(Optional.empty(), RepeatedRows.forConverter(run, REDACTOR));
    }

    @Test
    @DisplayName(
            "a record that cannot be used is refused, naming why: the last merge failed, rows left"
                    + " out and no copy, a copy without its checksums")
    void unusable() throws IOException {
        merge("succeeded", copies(1, 1));
        merge("failed", Map.of(RepeatedRows.DROPPED_ROWS, "1"));
        assertTrue(
                assertThrows(
                                IllegalStateException.class,
                                () -> RepeatedRows.forConverter(run, REDACTOR))
                        .getMessage()
                        .contains("did not succeed"));
        merge("succeeded", Map.of(RepeatedRows.DROPPED_ROWS, "2"));
        assertEquals(
                "the merge recorded in "
                        + run.eventLogFile()
                        + " left out 2 repeated rows and records no copy of Comet's pepXML without"
                        + " them",
                assertThrows(
                                IllegalStateException.class,
                                () -> RepeatedRows.forConverter(run, REDACTOR))
                        .getMessage());
        Map<String, String> partial = copies(1, 1);
        partial.remove(RepeatedRows.COPY_PREFIX + "01." + RepeatedRows.COPY_SHA256);
        merge("succeeded", partial);
        assertTrue(
                assertThrows(
                                IllegalStateException.class,
                                () -> RepeatedRows.forConverter(run, REDACTOR))
                        .getMessage()
                        .endsWith("names pepXML copy 1 without its file and checksums"));
        Map<String, String> noDirectory = copies(1, 1);
        noDirectory.remove(RepeatedRows.COPY_DIRECTORY);
        merge("succeeded", noDirectory);
        assertThrows(IllegalStateException.class, () -> RepeatedRows.forConverter(run, REDACTOR));
        Map<String, String> noCount = copies(1, 1);
        noCount.remove(RepeatedRows.COPIES);
        merge("succeeded", noCount);
        assertThrows(IllegalStateException.class, () -> RepeatedRows.forConverter(run, REDACTOR));
        Map<String, String> noFile = copies(1, 1);
        noFile.remove(RepeatedRows.COPY_PREFIX + "01." + RepeatedRows.COPY_FILE);
        merge("succeeded", noFile);
        assertThrows(IllegalStateException.class, () -> RepeatedRows.forConverter(run, REDACTOR));
        Map<String, String> noMd5 = copies(1, 1);
        noMd5.remove(RepeatedRows.COPY_PREFIX + "01." + RepeatedRows.COPY_MD5);
        merge("succeeded", noMd5);
        assertThrows(IllegalStateException.class, () -> RepeatedRows.forConverter(run, REDACTOR));
    }

    @Test
    @DisplayName(
            "the words: the peptide, the scan, the charge, the file, the ranks kept and left out")
    void inWords() {
        Path pin = root.resolve("k562_4.pin");
        PinMergeRecord.Dropped decoy =
                new PinMergeRecord.Dropped(
                        pin,
                        9,
                        "k562_4_10165_4_2",
                        true,
                        10165,
                        4,
                        2,
                        "K.KMGPLSM[15.9949]AMHLTKIADAIEGMR.I",
                        "k562_4_10165_4_1",
                        1);
        assertEquals(
                "Comet listed the same decoy peptide, KMGPLSM[15.9949]AMHLTKIADAIEGMR, twice for"
                        + " one spectrum -- scan 10165 at charge 4 in k562_4.mzML -- with two"
                        + " different scores. CometGUI kept the first listing (rank 1) and left the"
                        + " second (rank 2) out before Percolator, so the spectrum is scored"
                        + " once for that peptide. Comet's own files are unchanged.",
                RepeatedRows.inWords(decoy, root.resolve("data/k562_4.mzML")));
    }

    @Test
    @DisplayName("the copies' directory is inputs/pepxml, and an earlier attempt's is cleared")
    void clearing() throws IOException {
        Path directory = RepeatedRows.directory(run);
        assertEquals(run.inputsDirectory().resolve("pepxml"), directory);
        RepeatedRows.clear(run);
        assertFalse(Files.exists(directory));
        Files.createDirectories(directory);
        Files.writeString(directory.resolve("k562_3.pep.xml"), "x");
        Files.writeString(directory.resolve("k562_4.pep.xml"), "y");
        RepeatedRows.clear(run);
        assertFalse(Files.exists(directory));
        Files.writeString(directory, "a file where the directory goes");
        RepeatedRows.clear(run);
        assertFalse(Files.exists(directory));
    }
}
