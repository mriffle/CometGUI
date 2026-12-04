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

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A copy of a Comet pepXML with some of its search hits removed: the hits of the PIN rows a merge
 * dropped as repeats ({@link PinMerger}, specification revision 22, {@code R-CMT-06}), so that a
 * converter which reads Comet's pepXML for the PSMs Percolator scored finds each one once, with the
 * scores of the row Percolator scored.
 *
 * <h2>Which hit a PIN row is</h2>
 *
 * <p>A PIN row's {@code SpecId} is {@code <base>_<scan>_<charge>_<rank>}, and its hit is the {@code
 * rank}-th {@code search_hit}, in document order, of the {@code spectrum_query} with that {@code
 * start_scan} and {@code assumed_charge} ({@link PepXmlHitKey}) -- the join {@link PepXmlHitIndex}
 * makes. It is not the hit whose {@code hit_rank} is {@code rank}: Comet's pepXML ranks tie (scan
 * 11483 of the K562_3 fixture lists {@code hit_rank} 1, 1 and 2 where its PIN rows are ranks 1, 2
 * and 3). Measured on the fixture's two files with both pinned Comet releases: every PIN row's hit
 * so found has the row's residues and XCorr, and every query holds exactly as many hits as the PIN
 * has rows for it. Each hit removed here is checked against its row all the same: the same
 * residues, and its variable modifications at the residues the row's peptide marks; anything else
 * refuses the copy.
 *
 * <h2>What the copy is</h2>
 *
 * <p>The source's bytes, line for line, without the lines of each removed {@code search_hit}
 * element -- from the line that opens it to the line that closes it. Nothing else changes: no
 * attribute, no {@code hit_rank}, no line ending, so every hit kept is exactly as Comet wrote it.
 * Comet writes each {@code spectrum_query} start tag on one line and each {@code search_hit} on
 * lines of its own; a removed hit laid out otherwise refuses the copy rather than cutting into a
 * neighbour.
 *
 * <h2>Proved before it is kept</h2>
 *
 * <p>The copy is written beside its final name and read back with {@link PepXmlSearchHitReader},
 * the validator's reader, as is the source: the copy's queries and hits, in order, must be the
 * source's without the removed hits (each hit compared on every attribute it carries except its
 * position), and every removed hit must have been found. Only then is it moved to its name. The
 * source is only read.
 */
public final class PepXmlHitRemoval {

    /** A {@code spectrum_query} start tag's scan. */
    private static final Pattern START_SCAN = Pattern.compile("\\sstart_scan=\"([0-9]{1,18})\"");

    /** ... and its charge. */
    private static final Pattern ASSUMED_CHARGE =
            Pattern.compile("\\sassumed_charge=\"([0-9]{1,9})\"");

    private static final String QUERY_OPEN = "<spectrum_query ";

    private static final String QUERY_CLOSE = "</spectrum_query>";

    private static final String HIT_OPEN = "<search_hit ";

    private static final String HIT_CLOSE = "</search_hit>";

    /** What {@link InputStream#read()} returns at the end of the stream. */
    private static final int END = -1;

    /**
     * One hit to remove.
     *
     * @param key the hit: its query's scan and charge, and its position among the query's hits
     * @param peptide the PIN row's {@code Peptide}, as Comet wrote it, which the hit must match
     * @param psmId the PIN row's {@code SpecId}, for a message
     */
    public record Removal(PepXmlHitKey key, String peptide, String psmId) {

        /**
         * Validates the entry.
         *
         * @throws NullPointerException if a component is {@code null}
         */
        public Removal {
            Objects.requireNonNull(key, "key");
            Objects.requireNonNull(peptide, "peptide");
            Objects.requireNonNull(psmId, "psmId");
        }
    }

    /**
     * What a copy holds.
     *
     * @param source the pepXML it was made from
     * @param copy the copy
     * @param sourceHits the source's search hits
     * @param removed the hits removed
     */
    public record Copy(Path source, Path copy, long sourceHits, int removed) {

        /**
         * Validates the record.
         *
         * @throws NullPointerException if a path is {@code null}
         */
        public Copy {
            Objects.requireNonNull(source, "source");
            Objects.requireNonNull(copy, "copy");
        }
    }

    private PepXmlHitRemoval() {}

    /**
     * Writes a copy of a pepXML without the given hits, and proves it.
     *
     * @param source Comet's pepXML; only read
     * @param copy the copy to write; must not exist, and its directory must
     * @param removals the hits to remove, none twice; may be empty, which copies every hit
     * @return what the copy holds
     * @throws FileAlreadyExistsException if something is at {@code copy}
     * @throws CometOutputException if the source is not a pepXML this project reads, a hit to
     *     remove is not in it, is laid out otherwise than Comet writes it, or does not match its
     *     PIN row, or the copy does not read back as the source without those hits; no copy is left
     * @throws IOException if a file cannot be read or written
     * @throws IllegalArgumentException if a hit is given twice, or the copy is the source
     */
    public static Copy write(Path source, Path copy, List<Removal> removals) throws IOException {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(copy, "copy");
        Map<PepXmlHitKey, Removal> removing = new LinkedHashMap<>();
        for (Removal removal : List.copyOf(removals)) {
            if (removing.put(removal.key(), removal) != null) {
                throw new IllegalArgumentException(
                        "the hit " + describe(removal.key()) + " is given twice");
            }
        }
        if (source.toAbsolutePath().normalize().equals(copy.toAbsolutePath().normalize())) {
            throw new IllegalArgumentException("a pepXML is never written over itself: " + source);
        }
        if (Files.exists(copy, LinkOption.NOFOLLOW_LINKS)) {
            throw new FileAlreadyExistsException(
                    copy.toString(), null, "the pepXML copy is written once");
        }
        Path parent = Objects.requireNonNull(copy.toAbsolutePath().getParent(), "copy directory");
        Path temporary =
                Files.createTempFile(parent, String.valueOf(copy.getFileName()) + ".", ".part");
        try {
            filter(source, temporary, removing);
            long kept = prove(source, temporary, copy, removing);
            Files.move(temporary, copy);
            return new Copy(source, copy, kept + removing.size(), removing.size());
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    /**
     * Proves that a written copy reads back as the source without the removed hits: every query and
     * every other hit, in order, alike on every attribute but the hit's position; every removed hit
     * found in the source and matching its PIN row.
     *
     * @param source Comet's pepXML
     * @param written the copy as written
     * @param copy the name it is written for, for a message
     * @param removing the hits removed
     * @return how many hits the copy holds
     * @throws CometOutputException if it does not, naming why
     */
    static long prove(Path source, Path written, Path copy, Map<PepXmlHitKey, Removal> removing)
            throws CometOutputException {
        Proof kept = new Proof(source, removing);
        PepXmlSearchHitReader.read(source, kept);
        kept.requireEveryRemovalFound();
        Proof read = new Proof(written, Map.of());
        PepXmlSearchHitReader.read(written, read);
        if (!kept.digest().equals(read.digest()) || kept.kept != read.kept) {
            throw new CometOutputException(
                    copy,
                    "the copy of the pepXML "
                            + source
                            + " without "
                            + removing.size()
                            + (removing.size() == 1 ? " hit" : " hits")
                            + " does not read back as the source without them: it holds "
                            + read.kept
                            + " hits where "
                            + kept.kept
                            + " were kept, or a kept hit differs. No copy was kept",
                    null);
        }
        return kept.kept;
    }

    /** Copies the source line for line, leaving out the lines of each removed hit. */
    private static void filter(Path source, Path target, Map<PepXmlHitKey, Removal> removing)
            throws IOException {
        Set<PepXmlHitKey> left = new LinkedHashSet<>(removing.keySet());
        try (InputStream in = new BufferedInputStream(Files.newInputStream(source), 65536);
                OutputStream out = new BufferedOutputStream(Files.newOutputStream(target), 65536)) {
            ByteArrayOutputStream line = new ByteArrayOutputStream(512);
            long lineNumber = 0;
            long scan = -1;
            int charge = -1;
            int position = 0;
            PepXmlHitKey skipping = null;
            while (readLine(in, line)) {
                lineNumber++;
                String text = line.toString(StandardCharsets.ISO_8859_1);
                if (text.contains(QUERY_OPEN)) {
                    if (skipping != null) {
                        throw layout(
                                source, lineNumber, skipping, "a spectrum_query opens inside it");
                    }
                    scan = number(START_SCAN, text, source, lineNumber);
                    charge = (int) number(ASSUMED_CHARGE, text, source, lineNumber);
                    position = 0;
                } else if (text.contains(QUERY_CLOSE)) {
                    if (skipping != null) {
                        throw layout(
                                source, lineNumber, skipping, "its spectrum_query closes first");
                    }
                    scan = -1;
                }
                if (skipping == null && text.contains(HIT_OPEN)) {
                    if (scan < 0) {
                        throw new CometOutputException(
                                source,
                                "the pepXML file "
                                        + source
                                        + " line "
                                        + lineNumber
                                        + " opens a search_hit outside a spectrum_query",
                                null);
                    }
                    position++;
                    PepXmlHitKey key = new PepXmlHitKey(scan, charge, position);
                    if (removing.containsKey(key)) {
                        String trimmed = text.strip();
                        if (!trimmed.startsWith(HIT_OPEN)) {
                            throw layout(source, lineNumber, key, "its line holds more than it");
                        }
                        left.remove(key);
                        if (trimmed.endsWith(HIT_CLOSE)) {
                            continue;
                        }
                        skipping = key;
                        continue;
                    }
                }
                if (skipping != null) {
                    if (text.contains(HIT_CLOSE)) {
                        if (!text.strip().equals(HIT_CLOSE)) {
                            throw layout(
                                    source, lineNumber, skipping, "its closing line holds more");
                        }
                        skipping = null;
                    }
                    continue;
                }
                line.writeTo(out);
            }
            if (skipping != null) {
                throw layout(source, lineNumber, skipping, "it never closes");
            }
        }
        if (!left.isEmpty()) {
            PepXmlHitKey missing = left.iterator().next();
            throw new CometOutputException(
                    source,
                    "the pepXML file "
                            + source
                            + " holds no "
                            + describe(missing)
                            + ", which the PIN row "
                            + removing.get(missing).psmId()
                            + " names, so its copy cannot leave it out",
                    null);
        }
    }

    /** Reads one line with its terminator; {@code false} at the end of the stream. */
    private static boolean readLine(InputStream in, ByteArrayOutputStream line) throws IOException {
        line.reset();
        int read = in.read();
        while (read != END) {
            line.write(read);
            if (read == '\n') {
                return true;
            }
            read = in.read();
        }
        return line.size() > 0;
    }

    private static long number(Pattern attribute, String text, Path source, long lineNumber)
            throws CometOutputException {
        Matcher found = attribute.matcher(text);
        if (!found.find()) {
            throw new CometOutputException(
                    source,
                    "the pepXML file "
                            + source
                            + " line "
                            + lineNumber
                            + " opens a spectrum_query without "
                            + attribute.pattern().substring(2, attribute.pattern().indexOf('='))
                            + " on the same line, as Comet writes it",
                    null);
        }
        return Long.parseLong(found.group(1));
    }

    private static CometOutputException layout(
            Path source, long lineNumber, PepXmlHitKey key, String what) {
        return new CometOutputException(
                source,
                "the pepXML file "
                        + source
                        + " line "
                        + lineNumber
                        + ": the "
                        + describe(key)
                        + " is not laid out as Comet writes it ("
                        + what
                        + "), so it is not cut out of a copy",
                null);
    }

    private static String describe(PepXmlHitKey key) {
        return "hit "
                + key.position()
                + " of scan "
                + key.startScan()
                + ", charge "
                + key.assumedCharge();
    }

    /**
     * The residues of a PIN {@code Peptide} and the residue positions its variable modifications
     * mark: {@code R.GGHM[15.9949]DDGGYSMNFNMSSSR.G} is {@code GGHMDDGGYSMNFNMSSSR} with position
     * 4. A terminal modification ({@code n[...]}, {@code c[...]}) marks no residue.
     */
    record PinPeptide(String residues, Set<Integer> modified) {

        static PinPeptide of(String peptide) {
            String middle = PinMerger.withoutFlanks(peptide);
            StringBuilder residues = new StringBuilder();
            Set<Integer> modified = new TreeSet<>();
            boolean terminal = false;
            int index = 0;
            while (index < middle.length()) {
                char next = middle.charAt(index);
                if (next == '[') {
                    int close = middle.indexOf(']', index);
                    if (close < 0) {
                        break;
                    }
                    if (!terminal && residues.length() > 0) {
                        modified.add(residues.length());
                    }
                    terminal = false;
                    index = close + 1;
                    continue;
                }
                if (next >= 'A' && next <= 'Z') {
                    residues.append(next);
                    terminal = false;
                } else {
                    terminal = next == 'n' || next == 'c';
                }
                index++;
            }
            return new PinPeptide(residues.toString(), Set.copyOf(modified));
        }

        static PinPeptide of(PepXmlSearchHit hit) {
            Set<Integer> modified = new TreeSet<>();
            hit.modificationInfo()
                    .ifPresent(
                            info -> {
                                for (PepXmlResidueModification residue : info.residues()) {
                                    if (residue.variableDelta().isPresent()) {
                                        modified.add(residue.position());
                                    }
                                }
                            });
            return new PinPeptide(hit.peptide(), Set.copyOf(modified));
        }
    }

    /**
     * Reads one file: a digest of every query and of every hit it keeps, each hit without its
     * position; and the hits it was asked to remove, checked against their PIN rows.
     */
    private static final class Proof implements PepXmlVisitor<CometOutputException> {

        private final Path file;

        private final Map<PepXmlHitKey, Removal> removing;

        private final List<PepXmlHitKey> found = new ArrayList<>();

        private final MessageDigest digest;

        private long kept;

        Proof(Path file, Map<PepXmlHitKey, Removal> removing) {
            this.file = file;
            this.removing = removing;
            try {
                this.digest = MessageDigest.getInstance("SHA-256");
            } catch (NoSuchAlgorithmException absent) {
                throw new IllegalStateException("every Java runtime provides SHA-256", absent);
            }
        }

        @Override
        public void searchSummary(PepXmlSearchSummary summary) {
            // Everything but the file it was read from, which differs by design.
            update(
                    String.join(
                            "\n",
                            summary.input(),
                            summary.outputBase(),
                            summary.searchEngineVersion(),
                            summary.aminoAcidModifications().toString(),
                            summary.terminalModifications().toString()));
        }

        @Override
        public void spectrumQuery(PepXmlQuery query, List<PepXmlSearchHit> hits)
                throws CometOutputException {
            update(query.toString());
            for (PepXmlSearchHit hit : hits) {
                PepXmlHitKey key =
                        new PepXmlHitKey(query.startScan(), query.assumedCharge(), hit.position());
                Removal removal = removing.get(key);
                if (removal != null) {
                    requireMatch(removal, hit);
                    found.add(key);
                    continue;
                }
                kept++;
                update(
                        new PepXmlSearchHit(
                                        1,
                                        hit.hitRank(),
                                        hit.peptide(),
                                        hit.peptidePrevAa(),
                                        hit.peptideNextAa(),
                                        hit.protein(),
                                        hit.alternativeProteins(),
                                        hit.numTotProteins(),
                                        hit.calcNeutralPepMass(),
                                        hit.massDiff(),
                                        hit.searchScores(),
                                        hit.modificationInfo())
                                .toString());
            }
        }

        private void requireMatch(Removal removal, PepXmlSearchHit hit)
                throws CometOutputException {
            PinPeptide row = PinPeptide.of(removal.peptide());
            PinPeptide candidate = PinPeptide.of(hit);
            if (!row.equals(candidate)) {
                throw new CometOutputException(
                        file,
                        "the PIN row "
                                + removal.psmId()
                                + " ("
                                + removal.peptide()
                                + ") names the "
                                + describe(removal.key())
                                + " of the pepXML file "
                                + file
                                + ", but that hit is "
                                + hit.peptide()
                                + " with variable modifications at "
                                + candidate.modified()
                                + " where the row has "
                                + row.residues()
                                + " with them at "
                                + row.modified()
                                + "; the files do not correspond, so no copy is made",
                        null);
            }
        }

        void requireEveryRemovalFound() throws CometOutputException {
            if (found.size() != removing.size()) {
                throw new CometOutputException(
                        file,
                        "the pepXML file "
                                + file
                                + " read as pepXML holds "
                                + found.size()
                                + " of the "
                                + removing.size()
                                + " hits to remove, where its lines held them all; no copy is"
                                + " made",
                        null);
            }
        }

        private void update(String text) {
            // Each text is a record's whole rendering, its own brackets marking where it ends.
            digest.update(text.getBytes(StandardCharsets.UTF_8));
        }

        String digest() {
            return HexFormat.of().formatHex(digest.digest());
        }
    }
}
