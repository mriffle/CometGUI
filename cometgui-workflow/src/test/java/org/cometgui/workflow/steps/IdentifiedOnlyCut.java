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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The cut of the committed fixture FASTA ({@code D-006}, {@code D-018}; {@code
 * docs/developer/test_fixtures.rst}) this module's real-binary tests search, through {@link
 * RealComet#subset} or directly: <strong>the first {@value #RECORDS} records the accession list
 * marks {@value #KEPT_AS} -- identified proteins only, NOT FOR RATES.</strong>
 *
 * <p>Tier 1's ruling of 2026-11-26: a search of this cut may prove files, records, parsing, command
 * lines, parameters and counts pinned as regression values; never a rate of identification, a
 * q-value calibration, a comparison with the acceptance floors or a golden a user reads. A search
 * of identified proteins alone is the over-filtered search the fixture's acceptance check exists to
 * refuse. It is used here because it is the cut unit 5a measured and the tools and parameter
 * modules search, and because it holds {@code P38159} and {@code Q96E39}, whose peptide Comet lists
 * twice for scan 11483 of {@code K562_3} with five results per spectrum (Phase 14's {@code E5}), so
 * the tests that convert at five results exercise the merge's leaving that row out.
 *
 * <p>The same few lines as {@code cometgui-tools}' {@code FixtureFasta} (test classes are not
 * published, design decision P8-1): the committed file is held to the SHA-256, size and record
 * count {@value #ACCESSIONS} pins in its header, and the cut to {@link #CUT_SHA256}, typed once in
 * this module.
 */
final class IdentifiedOnlyCut {

    /** The committed fixture FASTA, relative to the repository root. */
    static final String FASTA =
            "fixtures/human-k562-subset/uniprot-human-2026_02-k562-subset.fasta";

    /** The accession list whose header pins the FASTA, relative to the repository root. */
    static final String ACCESSIONS = "fixtures/human-k562-subset/accessions.tsv";

    /** What the accession list calls the records the cut is taken from. */
    static final String KEPT_AS = "identified";

    /** How many records so marked, from the first, the real-binary tests search. */
    static final int RECORDS = 500;

    /** The SHA-256 of the cut: 392,463 bytes, the first record {@code sp|P22626|ROA2_HUMAN}. */
    static final String CUT_SHA256 =
            "c12a0261c8ae410cbaf7d5060e23a53c7d9a6d7f628d28422f102a09d978088e";

    private IdentifiedOnlyCut() {}

    private static List<String> listLines() throws IOException {
        Path list = RealComet.repositoryRoot().resolve(ACCESSIONS);
        assertTrue(Files.isRegularFile(list), list + " does not exist; it is a committed file");
        return Files.readAllLines(list, StandardCharsets.US_ASCII);
    }

    /**
     * The values the accession list's header records, by name.
     *
     * @return the header's {@code # name<TAB>value} lines
     * @throws IOException if the list cannot be read
     */
    static Map<String, String> pins() throws IOException {
        Map<String, String> pins = new LinkedHashMap<>();
        for (String line : listLines()) {
            if (line.startsWith("#")) {
                String[] fields = line.substring(1).strip().split("\t", -1);
                if (fields.length == 2) {
                    pins.put(fields[0], fields[1]);
                }
            }
        }
        return pins;
    }

    /**
     * The committed fixture FASTA, held to the digest, the size and the record count its accession
     * list pins.
     *
     * @return the file in the checkout
     * @throws IOException if a file cannot be read
     */
    static Path committed() throws IOException {
        Path fasta = RealComet.repositoryRoot().resolve(FASTA);
        assertTrue(Files.isRegularFile(fasta), fasta + " does not exist; it is a committed file");
        Map<String, String> pins = pins();
        byte[] bytes = Files.readAllBytes(fasta);
        assertEquals(
                pins.get("subset-sha256"),
                sha256(bytes),
                FASTA + " is not the file " + ACCESSIONS + " pins (subset-sha256)");
        assertEquals(pins.get("subset-bytes"), Integer.toString(bytes.length), "subset-bytes");
        assertEquals(
                pins.get("subset-records"),
                Integer.toString(records(bytes).size()),
                "subset-records");
        return fasta;
    }

    /**
     * The cut, written to a file and held to {@link #CUT_SHA256}.
     *
     * @param destination where the cut goes; its directory must exist
     * @return the destination
     * @throws IOException if a file cannot be read or written
     */
    static Path cut(Path destination) throws IOException {
        Set<String> wanted = new HashSet<>();
        for (String line : listLines()) {
            String[] fields = line.split("\t", -1);
            if (!line.startsWith("#") && fields.length == 2 && KEPT_AS.equals(fields[1])) {
                wanted.add(fields[0]);
            }
        }
        StringBuilder cut = new StringBuilder();
        int taken = 0;
        for (String record : records(Files.readAllBytes(committed()))) {
            String[] bars = record.split("\\|", 3);
            assertEquals(3, bars.length, "a header without an accession between bars: " + record);
            if (taken < RECORDS && wanted.contains(bars[1])) {
                cut.append(record);
                taken++;
            }
        }
        assertEquals(RECORDS, taken, "records of " + FASTA + " marked " + KEPT_AS);
        byte[] bytes = cut.toString().getBytes(StandardCharsets.ISO_8859_1);
        assertEquals(
                CUT_SHA256,
                sha256(bytes),
                "the first " + RECORDS + " records of " + FASTA + " marked " + KEPT_AS);
        return Files.write(destination, bytes);
    }

    /** A FASTA's records, each from its header line through the line before the next header. */
    private static List<String> records(byte[] fasta) {
        String text = new String(fasta, StandardCharsets.ISO_8859_1);
        List<String> records = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int next = text.indexOf("\n>", start);
            int end = next < 0 ? text.length() : next + 1;
            records.add(text.substring(start, end));
            start = end;
        }
        return records;
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError("every Java runtime provides SHA-256", impossible);
        }
    }
}
