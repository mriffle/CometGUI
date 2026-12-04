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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The one normalizer for the pins of Phase 00's fourteen dated or path-bearing outputs (the owner,
 * 2026-11-29, Phase 16 unit 7c: "pin those files by a digest that leaves out only the run date and
 * the checkout's folder"). Every pin of those files goes through {@link #pinDigest}; every other
 * file keeps its exact SHA-256.
 *
 * <p>It touches exactly two things, named field by field in {@code
 * docs/developer/test_fixtures.rst} ("The fourteen normalized pins"):
 *
 * <ul>
 *   <li>the run's date and time, in pepXML's {@code msms_pipeline_analysis/@date} and Limelight
 *       XML's {@code conversion_program/@conversion_date}, each replaced by {@link #DATE_TOKEN}
 *       only when it has the shape of an ISO date and time;
 *   <li>the absolute path of the checkout root the outputs were made in ({@link #madeIn}), wherever
 *       it is followed by {@code /}, replaced by {@link #ROOT_TOKEN}. Only that prefix is replaced:
 *       the rest of the path (the FASTA's name, a spectrum file's) stays, and is compared.
 * </ul>
 *
 * Inside the Limelight XML, the base64 {@code comet.params} of {@code
 * configuration_file[@file_name="comet.params"]/file_content} is decoded, normalized the same way
 * and encoded again before the digest is taken. Bytes are read as ISO-8859-1, so every byte the two
 * rules do not touch is hashed exactly as it is on disk.
 *
 * <p>This file uses the JDK only, on purpose: {@code cometgui-workflow} and {@code cometgui-app}
 * compile this one source at test time (as {@code PdvMzTabsFidelityTest} compiles the fidelity
 * suite), so there is no second copy of it anywhere. Its self-test is {@code
 * Phase00NormalizerTest}.
 */
public final class Phase00Normalizer {

    /** What the checkout root's absolute path becomes. */
    public static final String ROOT_TOKEN = "@CHECKOUT_ROOT@";

    /** What the run's date and time become. */
    public static final String DATE_TOKEN = "@RUN_DATE@";

    /**
     * The fourteen files pinned by normalized digest, relative to the checkout root -- and nothing
     * else.
     */
    public static final List<String> NORMALIZED =
            List.of(
                    "scratch/scientific-path/comet/20100614_Velos1_TaGe_SA_K562_3.pep.xml",
                    "scratch/scientific-path/comet/20100614_Velos1_TaGe_SA_K562_4.pep.xml",
                    "scratch/scientific-path/comet/comet.params",
                    "scratch/scientific-path/comet/percolator.pout.xml",
                    "scratch/scientific-path/corrupt/bogus-element.xml",
                    "scratch/scientific-path/corrupt/missing-attribute.xml",
                    "scratch/scientific-path/corrupt/truncated.xml",
                    "scratch/scientific-path/decoy-chain/comet/"
                            + "20100614_Velos1_TaGe_SA_K562_3.pep.xml",
                    "scratch/scientific-path/decoy-chain/comet/"
                            + "20100614_Velos1_TaGe_SA_K562_4.pep.xml",
                    "scratch/scientific-path/decoy-chain/comet/comet.params",
                    "scratch/scientific-path/decoy-chain/concat.pout.xml",
                    "scratch/scientific-path/decoy-chain/withZ.pout.xml",
                    "scratch/scientific-path/limelight/limelight.xml",
                    "scratch/scientific-path/percolator-3.07.1/percolator.pout.xml");

    private static final String ISO_DATE_TIME = "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}";

    /** Comet's time of the search, on pepXML's root element. */
    private static final Pattern PEPXML_DATE =
            Pattern.compile(
                    "(<msms_pipeline_analysis\\b[^>]*?\\sdate=\")(" + ISO_DATE_TIME + ")(\")");

    /** The converter's time of the conversion. */
    private static final Pattern CONVERSION_DATE =
            Pattern.compile(
                    "(<conversion_program\\b[^>]*?\\sconversion_date=\")("
                            + ISO_DATE_TIME
                            + "(?:\\.\\d{1,9})?Z?)(\")");

    /** The base64 parameter file the converter embeds. */
    private static final Pattern COMET_PARAMS_CONTENT =
            Pattern.compile(
                    "(<configuration_file\\b[^>]*?\\sfile_name=\"comet\\.params\"[^>]*>\\s*"
                            + "<file_content>)([A-Za-z0-9+/=]*)(</file_content>)");

    private Phase00Normalizer() {}

    /**
     * Whether a file is one of the fourteen pinned by normalized digest.
     *
     * @param relative its path relative to the checkout root, with {@code /} separators
     * @return true for exactly the fourteen of {@link #NORMALIZED}
     */
    public static boolean isNormalized(String relative) {
        return NORMALIZED.contains(relative);
    }

    /**
     * The digest a pin of this file holds: the normalized SHA-256 for the fourteen, the exact
     * SHA-256 for every other file.
     *
     * @param checkoutRoot the checkout root the file was made in and is read from
     * @param relative the file's path relative to it
     * @return the lower-case hex digest
     * @throws IOException if the file cannot be read
     */
    public static String pinDigest(Path checkoutRoot, String relative) throws IOException {
        Path file = checkoutRoot.resolve(relative);
        return isNormalized(relative)
                ? normalizedSha256(file, madeIn(checkoutRoot))
                : sha256(Files.readAllBytes(file));
    }

    /**
     * The byte length a pin of this file's size holds: the length of the normalized bytes for the
     * fourteen (the one of {@link #pinDigest}, so the checkout root's length is left out with the
     * root), the exact size for every other file.
     *
     * @param checkoutRoot the checkout root the file was made in and is read from
     * @param relative the file's path relative to it
     * @return the length in bytes
     * @throws IOException if the file cannot be read
     */
    public static long pinLength(Path checkoutRoot, String relative) throws IOException {
        Path file = checkoutRoot.resolve(relative);
        return isNormalized(relative)
                ? normalize(Files.readAllBytes(file), madeIn(checkoutRoot).toString()).length
                : Files.size(file);
    }

    /**
     * The checkout root Phase 00's outputs were made in, which is the one their paths name: this
     * checkout's own, or -- where its {@code scratch} is a symbolic link to another checkout's, as
     * the gate harnesses' sandboxes and {@code run-pipeline-locally.sh} link it -- that checkout's,
     * as the link names it.
     *
     * @param checkoutRoot the checkout the tests run in
     * @return the root to replace by {@link #ROOT_TOKEN}
     * @throws IOException if the link cannot be read
     */
    public static Path madeIn(Path checkoutRoot) throws IOException {
        Path scratch = checkoutRoot.resolve("scratch");
        if (!Files.isSymbolicLink(scratch)) {
            return checkoutRoot;
        }
        Path target = Files.readSymbolicLink(scratch);
        Path linked = target.isAbsolute() ? target : checkoutRoot.resolve(target).normalize();
        Path parent = linked.getParent();
        if (parent == null) {
            throw new IOException(scratch + " links to " + target + ", which has no parent");
        }
        return parent;
    }

    /**
     * How a failing pin describes the digest it compared.
     *
     * @param relative the file's path relative to the checkout root
     * @return "SHA-256", or what the normalized one leaves out
     */
    public static String digestName(String relative) {
        return isNormalized(relative)
                ? "normalized SHA-256 (the run's date and the checkout root left out;"
                        + " docs/developer/test_fixtures.rst, \"The fourteen normalized pins\")"
                : "SHA-256";
    }

    /**
     * The normalized SHA-256 of one file.
     *
     * @param file the file
     * @param checkoutRoot the checkout root to replace by {@link #ROOT_TOKEN}
     * @return the lower-case hex digest of {@link #normalize}d bytes
     * @throws IOException if the file cannot be read
     */
    public static String normalizedSha256(Path file, Path checkoutRoot) throws IOException {
        return sha256(normalize(Files.readAllBytes(file), checkoutRoot.toString()));
    }

    /**
     * The two rules, applied to one file's bytes.
     *
     * @param content the bytes as on disk
     * @param checkoutRoot the checkout root's absolute path
     * @return the bytes with the run's date and the checkout root replaced, nothing else changed
     */
    public static byte[] normalize(byte[] content, String checkoutRoot) {
        String root =
                checkoutRoot.endsWith("/")
                        ? checkoutRoot.substring(0, checkoutRoot.length() - 1)
                        : checkoutRoot;
        if (!root.startsWith("/") || root.length() < 2) {
            throw new IllegalArgumentException(
                    "the checkout root must be an absolute path other than /: " + checkoutRoot);
        }
        String text = new String(content, StandardCharsets.ISO_8859_1);
        text =
                replaceGroup(
                        COMET_PARAMS_CONTENT,
                        text,
                        encoded -> {
                            byte[] decoded;
                            try {
                                decoded = Base64.getDecoder().decode(encoded);
                            } catch (IllegalArgumentException notBase64) {
                                return encoded;
                            }
                            return Base64.getEncoder().encodeToString(normalize(decoded, root));
                        });
        text = replaceGroup(PEPXML_DATE, text, date -> DATE_TOKEN);
        text = replaceGroup(CONVERSION_DATE, text, date -> DATE_TOKEN);
        String latin1Root =
                new String(root.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1);
        text = text.replace(latin1Root + "/", ROOT_TOKEN + "/");
        return text.getBytes(StandardCharsets.ISO_8859_1);
    }

    /** Replaces group 2 of every match, keeping groups 1 and 3 as they are. */
    private static String replaceGroup(Pattern pattern, String text, UnaryOperator<String> value) {
        Matcher matcher = pattern.matcher(text);
        StringBuilder out = new StringBuilder(text.length());
        while (matcher.find()) {
            matcher.appendReplacement(
                    out,
                    Matcher.quoteReplacement(
                            matcher.group(1) + value.apply(matcher.group(2)) + matcher.group(3)));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    /**
     * The exact SHA-256 of some bytes.
     *
     * @param bytes the bytes
     * @return the lower-case hex digest
     */
    public static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }
}
