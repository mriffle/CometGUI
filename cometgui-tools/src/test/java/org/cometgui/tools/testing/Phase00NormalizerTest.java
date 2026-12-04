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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HashSet;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;

/**
 * The self-test of {@link Phase00Normalizer} (the owner's condition 3, 2026-11-29): five changes
 * that must turn a pin red, and two that must leave it green, each made by this test's own string
 * edits to the real files of Phase 00's outputs -- a pepXML file, its {@code comet.params}, the
 * Percolator XML and the Limelight XML, whose base64 {@code comet.params} the edits reach as well.
 *
 * <p>Reads {@code scratch/scientific-path} (gitignored, {@code D-006}); it fails rather than skips
 * without it. Nothing is written.
 */
class Phase00NormalizerTest {

    private static final String PEPXML =
            "scratch/scientific-path/comet/20100614_Velos1_TaGe_SA_K562_3.pep.xml";
    private static final String PARAMS = "scratch/scientific-path/comet/comet.params";
    private static final String POUT =
            "scratch/scientific-path/percolator-3.07.1/percolator.pout.xml";
    private static final String LIMELIGHT = "scratch/scientific-path/limelight/limelight.xml";

    private static final Pattern BASE64_PARAMS =
            Pattern.compile("(file_name=\"comet\\.params\"[^>]*>\\s*<file_content>)([^<]*)(<)");

    /** This checkout: where the files are read from. */
    private static String root;

    /**
     * The checkout the Phase 00 outputs were made in, whose root their paths carry: this checkout,
     * or the one its scratch/ links into (a gate sandbox's). Every edit and every normalization of
     * the files' text is against this root, as {@link Phase00Normalizer#pinDigest} is.
     */
    private static String made;

    private static String pepXml;
    private static String params;
    private static String pout;
    private static String limelight;

    @BeforeAll
    static void read() throws IOException {
        root = UpstreamArtefacts.repositoryRoot().toString();
        made = Phase00Normalizer.madeIn(Path.of(root)).toString();
        pepXml = text(PEPXML);
        params = text(PARAMS);
        pout = text(POUT);
        limelight = text(LIMELIGHT);
    }

    @Test
    @DisplayName(
            "red: one residue of one peptide changed, in pepXML, Percolator XML and Limelight XML")
    void aOneResidueChangeIsRed() {
        assertAll(
                red(
                        "pepXML",
                        pepXml,
                        s -> once(s, "(<search_hit [^>]*? peptide=\")(\\w)", this::residue)),
                red(
                        "Percolator XML",
                        pout,
                        s -> once(s, "(<peptide_seq [^>]*?seq=\")(\\w)", this::residue)),
                red(
                        "Limelight XML",
                        limelight,
                        s -> once(s, "(<reported_peptide [^>]*?sequence=\")(\\w)", this::residue)));
    }

    @Test
    @DisplayName("red: one digit of one score changed, in pepXML, Percolator XML and Limelight XML")
    void aOneDigitScoreChangeIsRed() {
        assertAll(
                red(
                        "pepXML xcorr",
                        pepXml,
                        s ->
                                once(
                                        s,
                                        "(<search_score name=\"xcorr\" value=\"\\d\\.)(\\d)",
                                        this::digit)),
                red(
                        "Percolator svm_score",
                        pout,
                        s -> once(s, "(<svm_score>-?\\d\\.)(\\d)", this::digit)),
                red(
                        "Limelight annotation",
                        limelight,
                        s ->
                                once(
                                        s,
                                        "(<filterable_psm_annotation [^>]*?value=\"-?\\d\\.)(\\d)",
                                        this::digit)));
    }

    @Test
    @DisplayName(
            "red: the FASTA's file name changed after the checkout root, and inside the base64"
                    + " comet.params")
    void aChangedFastaNameIsRed() {
        UnaryOperator<String> rename = s -> s.replace("k562-subset.fasta", "k562-subsat.fasta");
        assertAll(
                red("pepXML local_path and database_name", pepXml, rename),
                red("comet.params database_name", params, rename),
                red(
                        "Limelight fasta_filename",
                        limelight,
                        s -> once(s, "(fasta_filename=\"uniprot)(-)", c -> "_")),
                red("Limelight's base64 comet.params", limelight, s -> inBase64(s, rename)));
    }

    @Test
    @DisplayName(
            "red: a path that differs after the checkout root, and inside the base64 comet.params")
    void aPathDifferingOutsideTheRootIsRed() {
        UnaryOperator<String> moved =
                s ->
                        s.replace(
                                made + "/scratch/scientific-path/",
                                made + "/scratch/scientific-pathX/");
        UnaryOperator<String> movedFasta =
                s ->
                        s.replace(
                                made + "/fixtures/human-k562-subset/",
                                made + "/fixtures/human-k562-subsetX/");
        assertAll(
                red("pepXML base_name and summary_xml", pepXml, moved),
                red("comet.params database_name", params, movedFasta),
                red("Percolator command_line", pout, moved),
                red("Limelight arguments", limelight, moved),
                red("Limelight's base64 comet.params", limelight, s -> inBase64(s, movedFasta)));
    }

    @Test
    @DisplayName("red: a date-shaped string in a field the normalizer does not name")
    void aDateInAnUnnamedFieldIsRed() {
        assertAll(
                differ(
                        "pepXML search_summary/@date (only msms_pipeline_analysis/@date is named)",
                        pepXml,
                        d -> s -> once(s, "(<search_summary)()", c -> " date=\"" + d + "\"")),
                differ(
                        "pepXML msms_run_summary/@msManufacturer",
                        pepXml,
                        d ->
                                s ->
                                        once(
                                                s,
                                                "(<msms_run_summary [^>]*?msManufacturer=\")"
                                                        + "(UNKNOWN)",
                                                c -> d)),
                differ(
                        "Limelight conversion_program/@version (only @conversion_date is named)",
                        limelight,
                        d ->
                                s ->
                                        once(
                                                s,
                                                "(<conversion_program [^>]*?version=\")"
                                                        + "(v2\\.8\\.1)",
                                                c -> d)),
                differ("a comment line in comet.params", params, d -> s -> "# " + d + "\n" + s));
    }

    @Test
    @DisplayName("green: the same files with another date of the run")
    void anotherDateIsGreen() {
        assertAll(
                green(
                        "pepXML msms_pipeline_analysis/@date",
                        pepXml,
                        made,
                        s ->
                                once(
                                        s,
                                        "(<msms_pipeline_analysis [^>]*?date=\")([^\"]+)",
                                        c -> "2031-02-03T04:05:06")),
                green(
                        "Limelight conversion_program/@conversion_date",
                        limelight,
                        made,
                        s ->
                                once(
                                        s,
                                        "(<conversion_program [^>]*?conversion_date=\")([^\"]+)",
                                        c -> "2031-02-03T04:05:06.007Z")));
    }

    @Test
    @DisplayName(
            "green: the same files made in another checkout root, base64 comet.params included")
    void anotherCheckoutRootIsGreen() {
        String other = "/home/runner/work/CometGUI/CometGUI-elsewhere";
        UnaryOperator<String> rooted = s -> s.replace(made + "/", other + "/");
        UnaryOperator<String> everywhere = s -> rooted.apply(inBase64(s, rooted));
        assertAll(
                green("pepXML", pepXml, other, rooted),
                green("comet.params", params, other, rooted),
                green("Percolator XML", pout, other, rooted),
                green("Limelight XML", limelight, other, everywhere));
    }

    @Test
    @DisplayName(
            "the fourteen files, and nothing else, are normalized; any other file's pin is exact")
    void theFourteenAndNothingElse() throws IOException {
        Path base = Path.of(root);
        String table = "scratch/scientific-path/percolator-3.07.1/psms.target.txt";
        assertAll(
                () -> assertEquals(14, new HashSet<>(Phase00Normalizer.NORMALIZED).size()),
                () -> assertTrue(Phase00Normalizer.isNormalized(LIMELIGHT)),
                () -> assertTrue(!Phase00Normalizer.isNormalized(table)),
                () ->
                        assertEquals(
                                UpstreamArtefacts.sha256(base.resolve(table)),
                                Phase00Normalizer.pinDigest(base, table)),
                () ->
                        assertNotEquals(
                                UpstreamArtefacts.sha256(base.resolve(LIMELIGHT)),
                                Phase00Normalizer.pinDigest(base, LIMELIGHT)),
                () ->
                        assertEquals(
                                Files.size(base.resolve(table)),
                                Phase00Normalizer.pinLength(base, table)),
                () ->
                        assertEquals(
                                Phase00Normalizer.normalize(
                                                Files.readAllBytes(base.resolve(LIMELIGHT)), made)
                                        .length,
                                Phase00Normalizer.pinLength(base, LIMELIGHT)));
    }

    @Test
    @DisplayName(
            "a checkout whose scratch/ links to this one's reads the same pins, and only this root"
                    + " is replaced")
    void aLinkedScratchIsNormalizedForTheCheckoutItWasMadeIn(@TempDir Path other)
            throws IOException {
        Path base = Path.of(root);
        // Linked to the scratch/ the outputs were made in: this checkout's own, or, when this
        // checkout's scratch/ is itself a link (a gate sandbox's), the one it links into.
        Path origin = Path.of(made);
        Files.createSymbolicLink(other.resolve("scratch"), origin.resolve("scratch"));
        assertAll(
                () -> assertNotEquals(other, Phase00Normalizer.madeIn(other)),
                () -> assertEquals(origin, Phase00Normalizer.madeIn(other)),
                () -> assertEquals(Phase00Normalizer.madeIn(base), Phase00Normalizer.madeIn(other)),
                () ->
                        assertEquals(
                                Phase00Normalizer.pinDigest(base, LIMELIGHT),
                                Phase00Normalizer.pinDigest(other, LIMELIGHT)),
                () ->
                        assertEquals(
                                Phase00Normalizer.pinLength(base, LIMELIGHT),
                                Phase00Normalizer.pinLength(other, LIMELIGHT)),
                () ->
                        assertNotEquals(
                                Phase00Normalizer.pinDigest(base, LIMELIGHT),
                                digest(limelight, other.toString()),
                                "normalized for the linking checkout's own root, the paths are"
                                        + " not replaced"));
    }

    // ---------------------------------------------------------------- helpers

    private static String text(String relative) throws IOException {
        Path file = UpstreamArtefacts.repositoryRoot().resolve(relative);
        if (!Files.isRegularFile(file)) {
            throw new AssertionError(
                    file
                            + " does not exist. It is a local, gitignored input (D-006);"
                            + " make it with bash scripts/fixtures/make-phase00-outputs.sh."
                            + " This test fails rather"
                            + " than skips.");
        }
        return new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1);
    }

    private static String digest(String text, String checkoutRoot) {
        return Phase00Normalizer.sha256(
                Phase00Normalizer.normalize(
                        text.getBytes(StandardCharsets.ISO_8859_1), checkoutRoot));
    }

    /** The edit changed the file, and its normalized digest with it. */
    private static Executable red(String what, String original, UnaryOperator<String> edit) {
        return () -> {
            String edited = edit.apply(original);
            assertNotEquals(original, edited, what + ": the edit changed nothing");
            assertNotEquals(digest(original, made), digest(edited, made), what + " must be red");
        };
    }

    /** Two dates put in the same unnamed field give two normalized digests. */
    private static Executable differ(
            String what,
            String original,
            java.util.function.Function<String, UnaryOperator<String>> put) {
        return () -> {
            String first = put.apply("2026-11-27T18:49:10").apply(original);
            String second = put.apply("2026-11-29T20:48:34").apply(original);
            assertNotEquals(first, second, what + ": the edit changed nothing");
            assertNotEquals(digest(first, made), digest(second, made), what + " must be red");
        };
    }

    /** The edit changed the file's bytes but not its normalized digest. */
    private static Executable green(
            String what, String original, String editedRoot, UnaryOperator<String> edit) {
        return () -> {
            String edited = edit.apply(original);
            assertNotEquals(original, edited, what + ": the edit changed nothing");
            assertEquals(
                    digest(original, made), digest(edited, editedRoot), what + " must be green");
        };
    }

    /** Replaces group 2 of the first match of {@code regex}. */
    private static String once(String text, String regex, UnaryOperator<String> value) {
        Matcher matcher = Pattern.compile(regex).matcher(text);
        assertTrue(matcher.find(), "no match for " + regex);
        return text.substring(0, matcher.start(2))
                + value.apply(matcher.group(2))
                + text.substring(matcher.end(2));
    }

    /** The Limelight XML with its base64 comet.params decoded, edited and encoded again. */
    private static String inBase64(String text, UnaryOperator<String> edit) {
        return once(
                text,
                BASE64_PARAMS.pattern(),
                encoded ->
                        Base64.getEncoder()
                                .encodeToString(
                                        edit.apply(
                                                        new String(
                                                                Base64.getDecoder().decode(encoded),
                                                                StandardCharsets.ISO_8859_1))
                                                .getBytes(StandardCharsets.ISO_8859_1)));
    }

    private String residue(String letter) {
        return "A".equals(letter) ? "G" : "A";
    }

    private String digit(String digit) {
        return "7".equals(digit) ? "3" : "7";
    }
}
