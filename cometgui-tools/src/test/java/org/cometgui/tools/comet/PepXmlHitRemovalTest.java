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

package org.cometgui.tools.comet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.cometgui.tools.testing.K562Run;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * {@link PepXmlHitRemoval} on Comet 2026.02.2's real pepXML of K562_3 from Phase 00's script,
 * searched against the committed fixture FASTA ({@link K562Run#pepXml()}), where scan 11483 at
 * charge 2 lists {@code GGHMDDGGYSMNFNMSSSR} oxidised at residue 15, then 11 (both XCorr 0.2480),
 * then 4 (XCorr 0.2390) -- the third hit stands in for a repeat; and on copies of it damaged here
 * to lay a hit out otherwise.
 */
class PepXmlHitRemovalTest {

    private static final String OXIDISED_4 = "R.GGHM[15.9949]DDGGYSMNFNMSSSR.G";

    private static final PepXmlHitKey THIRD = new PepXmlHitKey(11483, 2, 3);

    @TempDir private Path directory;

    private Path source;

    private String text;

    @BeforeEach
    void source() throws IOException {
        source = K562Run.pepXml();
        text = Files.readString(source, StandardCharsets.ISO_8859_1);
    }

    private static PepXmlHitRemoval.Removal removal(PepXmlHitKey key, String peptide) {
        return new PepXmlHitRemoval.Removal(key, peptide, "k562_3_11483_2_" + key.position());
    }

    /** The text of the query for scan 11483, and the bounds of its n-th hit's lines. */
    private int[] hitLines(String in, int position) {
        int hit = in.indexOf("start_scan=\"11483\"");
        for (int count = 0; count < position; count++) {
            hit = in.indexOf("<search_hit ", hit + 1);
        }
        int start = in.lastIndexOf('\n', hit) + 1;
        int close = in.indexOf("</search_hit>", hit);
        return new int[] {start, hit, close, in.indexOf('\n', close) + 1};
    }

    private static String sha256(Path file) throws IOException {
        try {
            return HexFormat.of()
                    .formatHex(
                            MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }

    private List<String> listing() throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return files.map(file -> String.valueOf(file.getFileName())).sorted().toList();
        }
    }

    @Test
    @DisplayName(
            "the third hit of scan 11483 cut out, line for line, and nothing else; the source only"
                    + " read")
    void theRepeatIsCutOut() throws IOException {
        Path copy = directory.resolve("k562_3.pep.xml");
        String before = sha256(source);
        PepXmlHitRemoval.Copy made =
                PepXmlHitRemoval.write(source, copy, List.of(removal(THIRD, OXIDISED_4)));
        int[] lines = hitLines(text, 3);
        assertTrue(text.substring(lines[1], lines[2]).contains("value=\"0.2390\""));
        assertEquals(
                text.substring(0, lines[0]) + text.substring(lines[3]),
                Files.readString(copy, StandardCharsets.ISO_8859_1));
        assertEquals(new PepXmlHitRemoval.Copy(source, copy, 3631, 1), made);
        assertEquals(before, sha256(source), "the source is unchanged");
        assertEquals(List.of("k562_3.pep.xml"), listing(), "no temporary file is left");
    }

    @Test
    @DisplayName("with nothing to remove the copy is the source, byte for byte")
    void nothingRemoved() throws IOException {
        Path copy = directory.resolve("k562_3.pep.xml");
        PepXmlHitRemoval.Copy made = PepXmlHitRemoval.write(source, copy, List.of());
        assertEquals(sha256(source), sha256(copy));
        assertEquals(0, made.removed());
        assertEquals(3631, made.sourceHits());
    }

    @Test
    @DisplayName(
            "a row whose peptide is not the hit's -- the oxidation on residue 4 named for the"
                    + " position-11 hit -- refuses the copy: the files do not correspond")
    void aHitThatIsNotTheRow() {
        CometOutputException refused =
                assertThrows(
                        CometOutputException.class,
                        () ->
                                PepXmlHitRemoval.write(
                                        source,
                                        directory.resolve("c.pep.xml"),
                                        List.of(
                                                removal(
                                                        new PepXmlHitKey(11483, 2, 2),
                                                        OXIDISED_4))));
        assertEquals(
                "the PIN row k562_3_11483_2_2 ("
                        + OXIDISED_4
                        + ") names the hit 2 of scan 11483, charge 2 of the pepXML file "
                        + source
                        + ", but that hit is GGHMDDGGYSMNFNMSSSR with variable modifications at"
                        + " [11] where the row has GGHMDDGGYSMNFNMSSSR with them at [4]; the files"
                        + " do not correspond, so no copy is made",
                refused.getMessage());
        assertThrows(
                CometOutputException.class,
                () ->
                        PepXmlHitRemoval.write(
                                source,
                                directory.resolve("d.pep.xml"),
                                List.of(removal(THIRD, "R.GGHMDDGGYSMNFNMSSSK.G"))));
    }

    @Test
    @DisplayName("a hit the file does not hold refuses the copy, naming it and its row")
    void aHitThatIsNotThere() throws IOException {
        CometOutputException refused =
                assertThrows(
                        CometOutputException.class,
                        () ->
                                PepXmlHitRemoval.write(
                                        source,
                                        directory.resolve("c.pep.xml"),
                                        List.of(
                                                removal(THIRD, OXIDISED_4),
                                                removal(
                                                        new PepXmlHitKey(11483, 2, 9),
                                                        OXIDISED_4))));
        assertEquals(
                "the pepXML file "
                        + source
                        + " holds no hit 9 of scan 11483, charge 2, which the PIN row"
                        + " k562_3_11483_2_9 names, so its copy cannot leave it out",
                refused.getMessage());
        assertEquals(List.of(), listing(), "no copy and no temporary file");
        assertThrows(
                CometOutputException.class,
                () ->
                        PepXmlHitRemoval.write(
                                source,
                                directory.resolve("e.pep.xml"),
                                List.of(removal(new PepXmlHitKey(11483, 3, 1), OXIDISED_4))));
    }

    @Test
    @DisplayName("never over an existing file or the source itself, and never the same hit twice")
    void refusals() throws IOException {
        Path taken = Files.writeString(directory.resolve("taken.pep.xml"), "x");
        assertThrows(
                FileAlreadyExistsException.class,
                () -> PepXmlHitRemoval.write(source, taken, List.of()));
        assertEquals("x", Files.readString(taken));
        assertThrows(
                IllegalArgumentException.class,
                () -> PepXmlHitRemoval.write(source, source, List.of()));
        assertEquals(
                "the hit hit 3 of scan 11483, charge 2 is given twice",
                assertThrows(
                                IllegalArgumentException.class,
                                () ->
                                        PepXmlHitRemoval.write(
                                                source,
                                                directory.resolve("c.pep.xml"),
                                                List.of(
                                                        removal(THIRD, OXIDISED_4),
                                                        removal(THIRD, OXIDISED_4))))
                        .getMessage());
    }

    /** Writes a damaged copy of the source and tries to cut the third hit of 11483 out of it. */
    private String refusedOn(String damaged) throws IOException {
        Path input =
                Files.writeString(
                        directory.resolve("in.pep.xml"), damaged, StandardCharsets.ISO_8859_1);
        Path copy = directory.resolve("out.pep.xml");
        CometOutputException refused =
                assertThrows(
                        CometOutputException.class,
                        () ->
                                PepXmlHitRemoval.write(
                                        input, copy, List.of(removal(THIRD, OXIDISED_4))));
        assertFalse(Files.exists(copy));
        assertEquals(List.of("in.pep.xml"), listing(), "no temporary file is left");
        Files.delete(input);
        return refused.getMessage();
    }

    @Test
    @DisplayName(
            "a hit laid out otherwise than Comet writes it is never cut out of a copy: more on"
                    + " its lines, never closed, its query closing first, another query opening"
                    + " inside it")
    void layouts() throws IOException {
        int[] third = hitLines(text, 3);
        String more = text.substring(0, third[0]) + "<!-- x -->" + text.substring(third[0]);
        assertTrue(
                refusedOn(more)
                        .endsWith("(its line holds more than it), so it is not cut out of a copy"));
        String after =
                text.substring(0, third[2] + "</search_hit>".length())
                        + "<!-- y -->"
                        + text.substring(third[2] + "</search_hit>".length());
        assertTrue(refusedOn(after).contains("(its closing line holds more)"));
        String unclosed = text.substring(0, third[2]);
        assertTrue(refusedOn(unclosed).contains("(it never closes)"));
        String closesFirst = text.substring(0, third[2]) + text.substring(third[3]);
        assertTrue(
                refusedOn(closesFirst).contains("(its spectrum_query closes first)"),
                "the hit's closing line taken away");
        String opensInside =
                text.substring(0, third[2])
                        + " <spectrum_query start_scan=\"1\" assumed_charge=\"1\">\n"
                        + text.substring(third[2]);
        assertTrue(refusedOn(opensInside).contains("(a spectrum_query opens inside it)"));
    }

    @Test
    @DisplayName(
            "a spectrum_query without its scan or charge on its start line, and a search_hit"
                    + " outside any query, are refused")
    void structure() throws IOException {
        String split = text.replaceFirst(" start_scan=\"", "\n start_scan=\"");
        assertTrue(
                refusedOn(split)
                        .contains("opens a spectrum_query without start_scan on the same line"));
        String charge = text.replaceFirst(" assumed_charge=\"", "\n assumed_charge=\"");
        assertTrue(refusedOn(charge).contains("without assumed_charge on the same line"));
        int summary = text.indexOf("<msms_run_summary ");
        int line = text.indexOf('\n', summary) + 1;
        String outside =
                text.substring(0, line) + "<search_hit hit_rank=\"1\">\n" + text.substring(line);
        assertTrue(refusedOn(outside).contains("opens a search_hit outside a spectrum_query"));
    }

    @Test
    @DisplayName("what a PIN peptide marks: its residues and the positions of its modifications")
    void pinPeptides() {
        assertEquals(
                new PepXmlHitRemoval.PinPeptide("GGHMDDGGYSMNFNMSSSR", Set.of(4)),
                PepXmlHitRemoval.PinPeptide.of(OXIDISED_4));
        assertEquals(
                new PepXmlHitRemoval.PinPeptide("PEPTIDEK", Set.of(1, 8)),
                PepXmlHitRemoval.PinPeptide.of("K.n[42.0106]P[1.0]EPTIDEK[8.0142]c[0.98].-"));
        assertEquals(
                new PepXmlHitRemoval.PinPeptide("PEP", Set.of()),
                PepXmlHitRemoval.PinPeptide.of("-.PEP.-"));
        assertEquals(
                new PepXmlHitRemoval.PinPeptide("PE", Set.of()),
                PepXmlHitRemoval.PinPeptide.of("K.PE[1.0.R"));
    }

    @Test
    @DisplayName(
            "two hits of two scans removed at once: each cut out, the copy counted, and the"
                    + " plural in a refusal")
    void twoScans() throws IOException {
        Path copy = directory.resolve("k562_3.pep.xml");
        PepXmlHitKey other = new PepXmlHitKey(11485, 2, 1);
        PepXmlHitRemoval.Copy made =
                PepXmlHitRemoval.write(
                        source,
                        copy,
                        List.of(removal(THIRD, OXIDISED_4), removal(other, "K.VESTIEGK.R")));
        assertEquals(new PepXmlHitRemoval.Copy(source, copy, 3631, 2), made);
        String written = Files.readString(copy, StandardCharsets.ISO_8859_1);
        assertEquals(3629, written.split("<search_hit ", -1).length - 1);
        assertFalse(written.contains("peptide=\"VESTIEGK\""));
        CometOutputException refused =
                assertThrows(
                        CometOutputException.class,
                        () ->
                                PepXmlHitRemoval.prove(
                                        source,
                                        source,
                                        copy,
                                        java.util.Map.of(
                                                THIRD,
                                                removal(THIRD, OXIDISED_4),
                                                other,
                                                removal(other, "K.VESTIEGK.R"))));
        assertTrue(
                refused.getMessage()
                        .startsWith(
                                "the copy of the pepXML "
                                        + source
                                        + " without 2 hits does not read back as the source"
                                        + " without them: it holds 3631 hits where 3629 were"
                                        + " kept"),
                refused.getMessage());
    }

    /** The proof of a copy that differs from the source by one replacement in its text. */
    private String proofOf(String from, String to) throws IOException {
        assertTrue(text.contains(from), from);
        Path damaged =
                Files.writeString(
                        directory.resolve("damaged.pep.xml"),
                        text.replaceFirst(java.util.regex.Pattern.quote(from), to),
                        StandardCharsets.ISO_8859_1);
        try {
            PepXmlHitRemoval.prove(source, damaged, damaged, java.util.Map.of());
            return "proved";
        } catch (CometOutputException refused) {
            return refused.getMessage();
        } finally {
            Files.delete(damaged);
        }
    }

    @Test
    @DisplayName(
            "the read-back sees every attribute: the source proves itself, and a copy that"
                    + " differs in its search summary, a query or a kept hit's score -- with as"
                    + " many hits -- is refused")
    void theProofReadsEverything() throws IOException {
        assertEquals(3631, PepXmlHitRemoval.prove(source, source, source, java.util.Map.of()));
        assertEquals("proved", proofOf("start_scan=\"11483\"", "start_scan=\"11483\""));
        int[] first = hitLines(text, 1);
        String hit = text.substring(first[1], first[2]);
        String xcorr = hit.substring(hit.indexOf("<search_score name=\"xcorr\""));
        xcorr = xcorr.substring(0, xcorr.indexOf('>') + 1);
        for (String[] damage :
                new String[][] {
                    {"search_engine_version=\"", "search_engine_version=\"x"},
                    {
                        "start_scan=\"11483\" end_scan=\"11483\"",
                        "start_scan=\"11483\" end_scan=\"11484\""
                    },
                    {xcorr, xcorr.replace("0.2480", "0.2481")}
                }) {
            assertTrue(
                    proofOf(damage[0], damage[1]).contains("does not read back as the source"),
                    damage[1]);
        }
        CometOutputException unfound =
                assertThrows(
                        CometOutputException.class,
                        () ->
                                PepXmlHitRemoval.prove(
                                        source,
                                        source,
                                        source,
                                        java.util.Map.of(
                                                new PepXmlHitKey(1, 1, 1),
                                                removal(new PepXmlHitKey(1, 1, 1), OXIDISED_4))));
        assertEquals(
                "the pepXML file "
                        + source
                        + " read as pepXML holds 0 of the 1 hits to remove, where its lines held"
                        + " them all; no copy is made",
                unfound.getMessage());
    }

    @Test
    @DisplayName("a refusal names the line, counted from 1; a query of scan 0 is a query")
    void lineNumbersAndScanZero() throws IOException {
        int summary = text.indexOf("<msms_run_summary ");
        int line = text.indexOf('\n', summary) + 1;
        long number = text.substring(0, line).chars().filter(c -> c == '\n').count() + 1;
        String outside =
                text.substring(0, line) + "<search_hit hit_rank=\"1\">\n" + text.substring(line);
        assertEquals(
                "the pepXML file "
                        + directory.resolve("in.pep.xml")
                        + " line "
                        + number
                        + " opens a search_hit outside a spectrum_query",
                refusedOn(outside));
        String zero = text.replace("start_scan=\"11483\"", "start_scan=\"0\"");
        Path input =
                Files.writeString(
                        directory.resolve("zero.pep.xml"), zero, StandardCharsets.ISO_8859_1);
        PepXmlHitRemoval.Copy made =
                PepXmlHitRemoval.write(
                        input,
                        directory.resolve("zero-copy.pep.xml"),
                        List.of(removal(new PepXmlHitKey(0, 2, 3), OXIDISED_4)));
        assertEquals(1, made.removed());
    }

    @Test
    @DisplayName(
            "the edges of a PIN peptide: A and Z, a mark before any residue, a C-terminal mark,"
                    + " a bracket ending in a letter, a mark after another sign")
    void pinPeptideEdges() {
        assertEquals(
                new PepXmlHitRemoval.PinPeptide("AZ", Set.of(2)),
                PepXmlHitRemoval.PinPeptide.of("K.AZ[1.0].R"));
        assertEquals(
                new PepXmlHitRemoval.PinPeptide("PEP", Set.of()),
                PepXmlHitRemoval.PinPeptide.of("K.[42.0]PEP.R"));
        assertEquals(
                new PepXmlHitRemoval.PinPeptide("PEP", Set.of()),
                PepXmlHitRemoval.PinPeptide.of("K.PEPc[1.0].R"));
        assertEquals(
                new PepXmlHitRemoval.PinPeptide("PEPK", Set.of(2)),
                PepXmlHitRemoval.PinPeptide.of("K.PE[1.0E]PK.R"));
        assertEquals(
                new PepXmlHitRemoval.PinPeptide("PEP", Set.of(2)),
                PepXmlHitRemoval.PinPeptide.of("K.PE-[1.0]P.R"));
    }
}
