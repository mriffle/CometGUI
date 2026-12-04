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

package org.cometgui.tools.limelight;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.cometgui.domain.ports.FileHashes;
import org.cometgui.domain.ports.HashService;
import org.cometgui.tools.testing.Phase00Normalizer;
import org.cometgui.tools.testing.UpstreamArtefacts;

/**
 * Small Percolator XML documents written by hand, the real inputs from the gitignored mirror
 * checked by SHA-256, and a hashing service of the test's own.
 *
 * <p>{@code D-006}: every real input is read in place under {@code scratch/}; anything a test
 * derives from one goes under a {@code @TempDir}. A missing or changed input fails the test, naming
 * the file and how to refill it; nothing skips.
 */
final class LimelightFixtures {

    /** The mirror's file name for the pinned converter. */
    static final String CONVERTER_FILE = "v2.8.1__cometPercolator2LimelightXML.jar";

    /** Its SHA-256, hand-typed from the manifest. */
    static final String CONVERTER_SHA256 =
            "843573396ce0654a0ac81582b378c496923e49dde71f40d750d890947774ece1";

    /** The schema entry's SHA-256, hand-typed from Phase 00's record. */
    static final String SCHEMA_SHA256 =
            "e8c1b92098db3b4364f06101b1def43675cd956ddf8758de25b692e3f698d242";

    static final String COMET_PARAMS = "scratch/scientific-path/comet/comet.params";
    static final String COMET_PARAMS_SHA256 =
            "f5dc6ff8cfc6729f5e096005907ea6929af016247f2aa560f1c6131ab264a6a3";

    static final String COMET_DIRECTORY = "scratch/scientific-path/comet";

    static final String POUT = "scratch/scientific-path/percolator-3.07.1/percolator.pout.xml";
    static final String POUT_SHA256 =
            "1a4ce9d19b5fbc00e3c07645372f1088a338554857f5cd5040582be5f6e9bda4";

    static final String FASTA =
            "fixtures/human-k562-subset/uniprot-human-2026_02-k562-subset.fasta";
    static final String FASTA_SHA256 =
            "bd252b62568d88881e0d13bcdfaa6b9db96666af0ba08fc51863fcd7bdec1b34";

    static final String PEPXML_3 = "20100614_Velos1_TaGe_SA_K562_3.pep.xml";
    static final String PEPXML_3_SHA256 =
            "95aab182ae12021ec8a9c4ee57fbfa851e4d7051f11c862476a963c204b2075e";
    static final String PEPXML_4 = "20100614_Velos1_TaGe_SA_K562_4.pep.xml";
    static final String PEPXML_4_SHA256 =
            "d8b11bfeed294abf34989f8d7a28dae4a9259187a9007b724443d7cc212096ea";

    /** Phase 00's real conversion of the same inputs. */
    static final String LIMELIGHT_XML = "scratch/scientific-path/limelight/limelight.xml";

    static final String LIMELIGHT_XML_SHA256 =
            "0a4ab9c2133a5bd303e116fd640052990f195909a2129dd34981203a97d3a4f0";

    /**
     * The known-good file's normalized byte length: the size of its {@link Phase00Normalizer}
     * normalized bytes, so the checkout root's length is left out with the root. Its exact size is
     * that plus the root's length wherever the root occurs; where the product reports a size, the
     * test compares it with the file's exact size ({@link #sizeOf}).
     */
    static final long LIMELIGHT_XML_NORMALIZED_BYTES = 11_239_213L;

    static final String CORRUPT_BOGUS = "scratch/scientific-path/corrupt/bogus-element.xml";
    static final String CORRUPT_BOGUS_SHA256 =
            "679aa522df628d9e698a28c9f9e0ee3aa9f309bf3d8b0495eb5efbac06e36aed";
    static final String CORRUPT_ATTRIBUTE = "scratch/scientific-path/corrupt/missing-attribute.xml";
    static final String CORRUPT_ATTRIBUTE_SHA256 =
            "811fad4c9f2a67749acb3da2ef58d9347532aa93327f0fe1246a9af7cfe3d7f5";
    static final String CORRUPT_TRUNCATED = "scratch/scientific-path/corrupt/truncated.xml";
    static final String CORRUPT_TRUNCATED_SHA256 =
            "fae8c59288ff3a0246015a718ea278bcdaccb37e33ee44c6d1d10f12e298fdd0";

    /** Percolator 3.07.1 with -X -Z over Comet's internal decoys. */
    static final String WITH_Z = "scratch/scientific-path/decoy-chain/withZ.pout.xml";

    static final String WITH_Z_SHA256 =
            "6831e18505babd9ba932d345abe03fe042943c76b2a3d7164533a5ec76fac41b";

    /** Percolator 3.07.1 with -X -Z over a concatenated target+decoy FASTA search. */
    static final String CONCAT = "scratch/scientific-path/decoy-chain/concat.pout.xml";

    static final String CONCAT_SHA256 =
            "f776189ede50f9683ddd82b084e3ef9f771f60416e4374a8aa558a4458cd8353";

    static final String CONCAT_DIRECTORY = "scratch/scientific-path/decoy-chain/comet";
    static final String CONCAT_COMET_PARAMS =
            "scratch/scientific-path/decoy-chain/comet/comet.params";
    static final String CONCAT_COMET_PARAMS_SHA256 =
            "605f88250f889220da457e21cdc062247e11cb4d2a362f578090d32d815fa6a8";
    static final String CONCAT_PEPXML_3_SHA256 =
            "4b2a3b2e0d461b04b31f1c4401f23d1230c0e54cdfbdc2ef43222d5acb860176";
    static final String CONCAT_PEPXML_4_SHA256 =
            "7aca89b62b5a2610dc51de8eece562723a330948fc3ce617ce34216347192e57";
    static final String CONCAT_FASTA =
            "scratch/scientific-path/decoy-chain/concat_target_decoy.fasta";
    static final String CONCAT_FASTA_SHA256 =
            "7ad7f9d026ee31c02a950a6248eb4e6bc51a70763ee7f4d886b9d15b9d76b01a";

    private static final String REGENERATE =
            "regenerate it with bash scripts/feasibility/run_scientific_path.sh (Phase 00)";

    private LimelightFixtures() {}

    /**
     * One real input, held to its SHA-256 -- for Phase 00's fourteen dated, path-bearing files, the
     * normalized one {@link Phase00Normalizer} takes (the run's date and the checkout root left
     * out); for every other file, the exact one.
     *
     * @param relative the path under the repository root
     * @param sha256 its pinned SHA-256
     * @return the absolute path
     * @throws IOException if it cannot be hashed
     */
    static Path real(String relative, String sha256) throws IOException {
        Path file = UpstreamArtefacts.repositoryRoot().resolve(relative);
        if (!Files.isRegularFile(file)) {
            throw new AssertionError(
                    file
                            + " does not exist. It is a local, gitignored input (D-006); "
                            + REGENERATE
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
                            + ", not the pinned "
                            + sha256
                            + "; "
                            + REGENERATE);
        }
        return file;
    }

    /**
     * The exact SHA-256 of one real input, once it has passed its pin: what the product records and
     * compares, where the pin of one of Phase 00's fourteen dated files is normalized.
     *
     * @param relative the path under the repository root
     * @param sha256 its pin, as {@link #real}
     * @return the file's exact SHA-256
     * @throws IOException if it cannot be hashed
     */
    static String exactOf(String relative, String sha256) throws IOException {
        return digest(real(relative, sha256), "SHA-256");
    }

    /**
     * The exact size of one real input, once its pin and its pinned normalized length have held:
     * what the product reports and compares.
     *
     * @param relative the path under the repository root
     * @param sha256 its pin, as {@link #real}
     * @param normalizedBytes its pinned length, as {@link Phase00Normalizer#pinLength}
     * @return the file's exact size in bytes
     * @throws IOException if it cannot be read
     */
    static long sizeOf(String relative, String sha256, long normalizedBytes) throws IOException {
        Path file = real(relative, sha256);
        long actual = Phase00Normalizer.pinLength(UpstreamArtefacts.repositoryRoot(), relative);
        if (actual != normalizedBytes) {
            throw new AssertionError(
                    file
                            + " is "
                            + actual
                            + " bytes once normalized, not the pinned "
                            + normalizedBytes
                            + "; "
                            + REGENERATE);
        }
        return Files.size(file);
    }

    /**
     * A real directory under the repository root.
     *
     * @param relative the path
     * @return the absolute path
     */
    static Path realDirectory(String relative) {
        Path directory = UpstreamArtefacts.repositoryRoot().resolve(relative);
        if (!Files.isDirectory(directory)) {
            throw new AssertionError(directory + " does not exist; " + REGENERATE);
        }
        return directory;
    }

    /**
     * The pinned converter JAR, copied into a directory and checked.
     *
     * @param directory where to put it
     * @return the copy
     * @throws IOException if it cannot be copied
     */
    static Path converterJar(Path directory) throws IOException {
        Files.createDirectories(directory);
        Path jar = directory.resolve("cometPercolator2LimelightXML.jar");
        Files.copy(
                UpstreamArtefacts.artefact(CONVERTER_FILE),
                jar,
                StandardCopyOption.REPLACE_EXISTING);
        String actual = UpstreamArtefacts.sha256(jar);
        if (!CONVERTER_SHA256.equals(actual)) {
            throw new AssertionError(
                    "the staged converter has SHA-256 "
                            + actual
                            + ", not the pinned "
                            + CONVERTER_SHA256);
        }
        return jar;
    }

    /** One PSM of a hand-written Percolator XML document. */
    record Psm(String id, String decoy) {
        static Psm target(String id) {
            return new Psm(id, null);
        }
    }

    /**
     * Writes a small Percolator XML document in the shape 3.07.1 writes: every PSM in {@code psms},
     * and one peptide referencing all of them through {@code psm_ids}.
     *
     * @param file where to write it
     * @param psms the PSMs
     * @return the file
     * @throws IOException if it cannot be written
     */
    static Path pout(Path file, List<Psm> psms) throws IOException {
        StringBuilder xml =
                new StringBuilder(
                        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                                + "<percolator_output\n"
                                + "xmlns=\"http://per-colator.com/percolator_out/15\"\n"
                                + "xmlns:p=\"http://per-colator.com/percolator_out/15\"\n"
                                + "p:majorVersion=\"3\" p:minorVersion=\"07\">\n"
                                + "  <process_info><command_line>percolator</command_line>"
                                + "</process_info>\n  <psms>\n");
        for (Psm psm : psms) {
            xml.append("    <psm p:psm_id=\"").append(psm.id()).append('"');
            if (psm.decoy() != null) {
                xml.append(" p:decoy=\"").append(psm.decoy()).append('"');
            }
            xml.append(">\n      <svm_score>1.0</svm_score>\n      <q_value>0.001</q_value>\n")
                    .append("      <peptide_seq n=\"K\" c=\"R\" seq=\"PEPTIDE\"/>\n")
                    .append("    </psm>\n");
        }
        xml.append("  </psms>\n  <peptides>\n    <peptide p:peptide_id=\"K.PEPTIDE.R\">\n")
                .append("      <psm_ids>\n");
        for (Psm psm : psms) {
            xml.append("        <psm_id>").append(psm.id()).append("</psm_id>\n");
        }
        xml.append("      </psm_ids>\n    </peptide>\n  </peptides>\n</percolator_output>\n");
        return Files.writeString(file, xml, StandardCharsets.UTF_8);
    }

    /**
     * A hashing service of the test's own, sharing no code with the product's.
     *
     * @return the service
     */
    static HashService hashes() {
        return file -> new FileHashes(digest(file, "MD5"), digest(file, "SHA-256"));
    }

    static String digest(Path file, String algorithm) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            byte[] buffer = new byte[65536];
            try (InputStream in = Files.newInputStream(file)) {
                int read;
                while ((read = in.read(buffer)) >= 0) {
                    digest.update(buffer, 0, read);
                }
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }

    /**
     * A small, self-consistent run in a directory: a Percolator XML with two target PSMs from one
     * pepXML whose name has underscores and digits in it, that pepXML, and the recorded checksums.
     */
    record SmallRun(Path pout, Path pepXmlDirectory, Map<String, String> recorded) {

        static SmallRun in(Path directory) throws IOException {
            return in(
                    directory, List.of(Psm.target("run_10_7_1_2_1"), Psm.target("run_10_7_2_3_1")));
        }

        static SmallRun in(Path directory, List<Psm> psms) throws IOException {
            Path comet = Files.createDirectories(directory.resolve("comet"));
            Path pout =
                    LimelightFixtures.pout(
                            Files.createDirectories(directory.resolve("percolator"))
                                    .resolve("percolator.pout.xml"),
                            psms);
            Map<String, String> recorded = new LinkedHashMap<>();
            for (Psm psm : psms) {
                String name = PepXmlSet.expectedFileName(psm.id());
                Path pepXml = comet.resolve(name);
                if (!Files.exists(pepXml)) {
                    Files.writeString(
                            pepXml,
                            "<msms_pipeline_analysis>" + name + "</msms_pipeline_analysis>\n");
                }
                recorded.put(name, digest(pepXml, "SHA-256"));
            }
            return new SmallRun(pout, comet, recorded);
        }

        PercolatorXmlPsms read() throws IOException {
            return PercolatorXmlPsms.read(pout);
        }

        PepXmlSet verified() throws IOException {
            return PepXmlSet.verify(read(), pepXmlDirectory, recorded, hashes());
        }

        LimelightConversionRequest request(Path output, LimelightQValueCutoff cutoff)
                throws IOException {
            PercolatorXmlPsms read = read();
            return new LimelightConversionRequest(
                    pepXmlDirectory.resolveSibling("comet.params"),
                    read,
                    PepXmlSet.verify(read, pepXmlDirectory, recorded, hashes()),
                    pepXmlDirectory.resolveSibling("db.fasta"),
                    output,
                    cutoff,
                    false,
                    Optional.empty(),
                    false,
                    false);
        }
    }
}
