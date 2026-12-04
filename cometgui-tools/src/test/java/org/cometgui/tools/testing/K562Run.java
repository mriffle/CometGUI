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

package org.cometgui.tools.testing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The real K562 {@code _3} run the PDV tests read: the spectrum file Comet searched and the pepXML
 * Comet wrote from it, each held to its SHA-256 before use -- the pepXML files to the normalized
 * one {@link Phase00Normalizer} takes, which leaves out only the run's date and the checkout root.
 *
 * <p>{@code D-006}: these are local, gitignored inputs and nothing derived from them -- an MGF, a
 * figure -- is ever written outside a build directory or committed. A missing or changed input
 * fails the test with how to refill it; nothing skips.
 */
public final class K562Run {

    /** The as-fetched fixture mzML (CRLF line endings), relative to the repository root. */
    public static final String MZML = "scratch/fixture-ci/20100614_Velos1_TaGe_SA_K562_3.mzML";

    /** Its SHA-256, as {@link RealCometSearch} and the Phase 11 spike record it. */
    public static final String MZML_SHA256 =
            "cbd0c1b37fb990e6f44528278956306754145ff7318ec7f89fed3b4d3c9b0bc7";

    /** The as-fetched {@code _4} fixture mzML, the other file of the same search. */
    public static final String MZML_4 = "scratch/fixture-ci/20100614_Velos1_TaGe_SA_K562_4.mzML";

    /** Its SHA-256, as {@link RealCometSearch} records it. */
    public static final String MZML_4_SHA256 =
            "d30aa5af4b15e1c927616fce4dacfd68c6249e6cc2b7461913481c12d8408cfa";

    /** Comet 2026.02.2's pepXML for that file, from Phase 00's scientific path. */
    public static final String PEPXML =
            "scratch/scientific-path/comet/20100614_Velos1_TaGe_SA_K562_3.pep.xml";

    /**
     * Its normalized SHA-256: one of the fourteen files whose pin leaves out the run's date and the
     * checkout root ({@link Phase00Normalizer}).
     */
    public static final String PEPXML_SHA256 =
            "95aab182ae12021ec8a9c4ee57fbfa851e4d7051f11c862476a963c204b2075e";

    /** Comet 2026.02.2's pepXML for {@code _4}, from the same search. */
    public static final String PEPXML_4 =
            "scratch/scientific-path/comet/20100614_Velos1_TaGe_SA_K562_4.pep.xml";

    /** Its normalized SHA-256, as {@link #PEPXML_SHA256}. */
    public static final String PEPXML_4_SHA256 =
            "d8b11bfeed294abf34989f8d7a28dae4a9259187a9007b724443d7cc212096ea";

    /** Percolator 3.07.1's target PSMs over both pepXML files' PINs, from the same path. */
    public static final String PERCOLATOR_TARGET_PSMS =
            "scratch/scientific-path/percolator-3.07.1/psms.target.txt";

    /** Its SHA-256. */
    public static final String PERCOLATOR_TARGET_PSMS_SHA256 =
            "d0464c601abdd78101912fa94cc52fd17f1886b0a3a8677d0f228e8f75b28a21";

    /** Percolator 3.07.1's decoy PSMs, from the same run. */
    public static final String PERCOLATOR_DECOY_PSMS =
            "scratch/scientific-path/percolator-3.07.1/psms.decoy.txt";

    /** Its SHA-256. */
    public static final String PERCOLATOR_DECOY_PSMS_SHA256 =
            "fde20f4542326abde607aadb3f252089c9ef6c0ba4a97eb218c315bb4eded572";

    private static final String REGENERATE =
            "regenerate it with bash scripts/feasibility/run_scientific_path.sh";

    private K562Run() {}

    /**
     * The fixture mzML, verified.
     *
     * @return the file
     * @throws IOException if it cannot be read
     */
    public static Path mzml() throws IOException {
        return verified(
                MZML,
                MZML_SHA256,
                "make it with bash scripts/fixtures/fetch-fixture.sh, which fetches by checksum");
    }

    /**
     * The {@code _4} fixture mzML, verified.
     *
     * @return the file
     * @throws IOException if it cannot be read
     */
    public static Path mzml4() throws IOException {
        return verified(
                MZML_4,
                MZML_4_SHA256,
                "make it with bash scripts/fixtures/fetch-fixture.sh, which fetches by checksum");
    }

    /**
     * The pepXML, verified.
     *
     * @return the file
     * @throws IOException if it cannot be read
     */
    public static Path pepXml() throws IOException {
        return verified(PEPXML, PEPXML_SHA256, REGENERATE);
    }

    /**
     * The {@code _4} pepXML, verified.
     *
     * @return the file
     * @throws IOException if it cannot be read
     */
    public static Path pepXml4() throws IOException {
        return verified(PEPXML_4, PEPXML_4_SHA256, REGENERATE);
    }

    /**
     * Percolator's target PSMs, verified.
     *
     * @return the file
     * @throws IOException if it cannot be read
     */
    public static Path percolatorTargets() throws IOException {
        return verified(PERCOLATOR_TARGET_PSMS, PERCOLATOR_TARGET_PSMS_SHA256, REGENERATE);
    }

    /**
     * Percolator's decoy PSMs, verified.
     *
     * @return the file
     * @throws IOException if it cannot be read
     */
    public static Path percolatorDecoys() throws IOException {
        return verified(PERCOLATOR_DECOY_PSMS, PERCOLATOR_DECOY_PSMS_SHA256, REGENERATE);
    }

    private static Path verified(String relative, String sha256, String refill) throws IOException {
        Path file = UpstreamArtefacts.repositoryRoot().resolve(relative);
        if (!Files.isRegularFile(file)) {
            throw new AssertionError(
                    file
                            + " does not exist. It is a local, gitignored input (D-006); "
                            + refill
                            + ". This test fails rather than skips.");
        }
        String actual = Phase00Normalizer.pinDigest(UpstreamArtefacts.repositoryRoot(), relative);
        if (!sha256.equals(actual)) {
            throw new AssertionError(
                    file
                            + " has "
                            + Phase00Normalizer.digestName(relative)
                            + " "
                            + actual
                            + ", not the "
                            + sha256
                            + " this test pins; "
                            + refill);
        }
        return file;
    }
}
