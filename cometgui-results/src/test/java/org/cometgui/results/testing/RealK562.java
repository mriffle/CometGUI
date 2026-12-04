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

package org.cometgui.results.testing;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Phase 00's real Comet + Percolator search of the {@code D-006} K562 fixture (two Crux K562 mzML
 * files against the committed FASTA {@code fixtures/human-k562-subset}, searched again on
 * 2026-11-27; until then against the whole UniProt human proteome), Percolator 3.07.1 and 3.09
 * output, in the gitignored {@code scratch/scientific-path/percolator-3.07.1/} and {@code
 * percolator-3.09/}. {@code D-006}: CometGUI does not redistribute spectrum or FASTA data, so this
 * K562-derived output is never committed; the resource {@code
 * org/cometgui/results/real-k562/PROVENANCE.txt} records its provenance, digests and counts, and
 * not the data.
 *
 * <p>Every file is held to its SHA-256 pinned here (measured 2026-11-27, on the search of the
 * committed FASTA) before a path is returned; a missing or different file fails the test, naming
 * how it was made. Nothing skips.
 *
 * <p>The expected counts were taken with {@code mawk 1.3.4} on 2026-11-27, once per file and
 * cutoff, and typed in here -- none comes from Java:
 *
 * <pre>{@code
 * LC_ALL=C awk -F'\t' -v c="$c" 'NR>1 { t++; q=$3;
 *   if (q !~ /^[+-]?([0-9]+(\.[0-9]*)?|\.[0-9]+)([eE][+-]?[0-9]+)?$/ || q+0 < 0 || q+0 > 1) u++;
 *   else if (q+0 <= c+0) p++; else f++ }
 *   END { printf "%d %d %d %d\n", t, p, f, u }' "$file"
 * }</pre>
 *
 * <p>It prints total, passing, failing and unknown. The regular expression is there because {@code
 * awk}'s {@code $3+0} turns {@code nan}, {@code inf} and {@code 0,005} into numbers; over the
 * constructed {@code psms-unknown-q.tsv} a bare {@code $3+0<=0.01} counts 10 passing rows where
 * there are 5. None of the eight K562 tables has a non-numeric, empty or out-of-range q-value
 * (unknown is 0 throughout), none writes a q-value in exponent form, and none holds a q-value of
 * exactly 0, 0.005, 0.01, 0.05 or 1, so the boundary itself is exercised by the large fixture and
 * the checked-in tables, not here.
 */
public final class RealK562 {

    /** Where Phase 00's run wrote its output, relative to the repository root. */
    public static final String DIRECTORY = "scratch/scientific-path";

    /** The cutoffs the {@code awk} counts were taken at. */
    public static final List<String> CUTOFFS = List.of("0", "0.005", "0.01", "0.05", "1");

    private static final String REMAKE =
            "It is Phase 00's real K562 Comet + Percolator search (D-006: never committed),"
                    + " written by bash scripts/feasibility/run_scientific_path.sh as"
                    + " docs/feasibility/scientific-path.rst describes; a re-run need not"
                    + " reproduce these exact bytes, so re-pin and re-count with the awk command"
                    + " in org/cometgui/results/real-k562/PROVENANCE.txt if it is ever remade.";

    private RealK562() {}

    /** One real Percolator table, its digest, its row count and its {@code awk} counts. */
    public enum Table {
        /** Percolator 3.07.1 target PSMs. */
        V3071_TARGET_PSMS(
                "percolator-3.07.1/psms.target.txt",
                "d0464c601abdd78101912fa94cc52fd17f1886b0a3a8677d0f228e8f75b28a21",
                3903,
                0,
                1113,
                1117,
                1203,
                3903),
        /** Percolator 3.07.1 decoy PSMs. */
        V3071_DECOY_PSMS(
                "percolator-3.07.1/psms.decoy.txt",
                "fde20f4542326abde607aadb3f252089c9ef6c0ba4a97eb218c315bb4eded572",
                2735,
                0,
                4,
                10,
                59,
                2735),
        /** Percolator 3.07.1 target peptides. */
        V3071_TARGET_PEPTIDES(
                "percolator-3.07.1/peptides.target.txt",
                "24ca4cc1ae0df7c952bc6edd60c9d7067ce8a39e002839e39f7776c108c37d55",
                2891,
                0,
                663,
                666,
                714,
                2891),
        /** Percolator 3.07.1 decoy peptides. */
        V3071_DECOY_PEPTIDES(
                "percolator-3.07.1/peptides.decoy.txt",
                "22b7ebaf70a74afdb0790bd7819bb3ea43e0c879c075fc6a70bd4f767a7a3c58",
                2237,
                0,
                2,
                5,
                35,
                2237),
        /** Percolator 3.09 target PSMs. */
        V309_TARGET_PSMS(
                "percolator-3.09/psms.target.txt",
                "4769a821cf96c95b4957644ce7d758e51d088bf715d38e4c55f3dc9b80436f8f",
                3903,
                0,
                1113,
                1117,
                1203,
                3903),
        /** Percolator 3.09 decoy PSMs. */
        V309_DECOY_PSMS(
                "percolator-3.09/psms.decoy.txt",
                "8c7c1c6613c04f51cba0c727cc6d422f492e7a1bc6d685a204891b857b664144",
                2735,
                0,
                4,
                10,
                59,
                2735),
        /** Percolator 3.09 target peptides. */
        V309_TARGET_PEPTIDES(
                "percolator-3.09/peptides.target.txt",
                "f689930ce6b5301bfe4e50ae7d0749f6810bf98b09cc0005797f203c885b7dc6",
                2891,
                0,
                663,
                666,
                714,
                2891),
        /** Percolator 3.09 decoy peptides. */
        V309_DECOY_PEPTIDES(
                "percolator-3.09/peptides.decoy.txt",
                "e500cf63a20bab7586a316230baa109ecd9e0c96d012db805be44a06727c0f1d",
                2237,
                0,
                2,
                5,
                35,
                2237);

        private final String relative;
        private final String sha256;
        private final long rows;
        private final long[] passing;

        Table(String relative, String sha256, long rows, long... passing) {
            this.relative = relative;
            this.sha256 = sha256;
            this.rows = rows;
            this.passing = passing.clone();
        }

        /**
         * The file, verified, in this repository's {@code scratch/scientific-path/}.
         *
         * @return its path
         * @throws org.opentest4j.AssertionFailedError if it is missing or not the pinned bytes
         */
        public Path path() {
            return pathUnder(ScratchFixtures.repositoryRoot().resolve(DIRECTORY));
        }

        /**
         * The file, verified, under another directory laid out the same way.
         *
         * @param directory the directory standing for {@code scratch/scientific-path}
         * @return its path
         * @throws org.opentest4j.AssertionFailedError if it is missing or not the pinned bytes
         */
        public Path pathUnder(Path directory) {
            return ScratchFixtures.verified(directory.resolve(relative), sha256, REMAKE);
        }

        /**
         * The file's path relative to {@code scratch/scientific-path}.
         *
         * @return for example {@code percolator-3.07.1/psms.target.txt}
         */
        public String relative() {
            return relative;
        }

        /**
         * The pinned SHA-256.
         *
         * @return the digest
         */
        public String sha256() {
            return sha256;
        }

        /**
         * The data rows, {@code wc -l} minus the header.
         *
         * @return the row count
         */
        public long rows() {
            return rows;
        }

        /**
         * The {@code awk} counts at every one of {@link #CUTOFFS}.
         *
         * @return counts by cutoff, in {@link #CUTOFFS}' order
         */
        public Map<String, IndependentCounts> awkCounts() {
            Map<String, IndependentCounts> counts = new LinkedHashMap<>();
            for (int i = 0; i < CUTOFFS.size(); i++) {
                counts.put(
                        CUTOFFS.get(i),
                        new IndependentCounts(rows, passing[i], rows - passing[i], 0));
            }
            return counts;
        }
    }

    /** One real Percolator weights file and its digest (3.07.1 and 3.09 wrote identical bytes). */
    public enum Weights {
        /** Percolator 3.07.1's {@code --weights} file: three splits. */
        V3071("percolator-3.07.1/weights.txt"),
        /** Percolator 3.09's: byte-identical to 3.07.1's. */
        V309("percolator-3.09/weights.txt");

        /** Both files' SHA-256. */
        public static final String SHA256 =
                "fbcde4f4f7d16ded7ce76580ff9f7aa42a17ace31d0d06f3c089c0e301761fab";

        private final String relative;

        Weights(String relative) {
            this.relative = relative;
        }

        /**
         * The file, verified, in this repository's {@code scratch/scientific-path/}.
         *
         * @return its path
         * @throws org.opentest4j.AssertionFailedError if it is missing or not the pinned bytes
         */
        public Path path() {
            return ScratchFixtures.verified(
                    ScratchFixtures.repositoryRoot().resolve(DIRECTORY).resolve(relative),
                    SHA256,
                    REMAKE);
        }
    }
}
