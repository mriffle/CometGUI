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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import org.cometgui.domain.tools.HostOperatingSystem;
import org.cometgui.tools.comet.CometPepXmlRepair.Attribute;
import org.cometgui.tools.comet.CometPepXmlRepair.NotNeeded;
import org.cometgui.tools.comet.CometPepXmlRepair.Refused;
import org.cometgui.tools.comet.CometPepXmlRepair.Repaired;
import org.cometgui.tools.comet.CometPepXmlRepair.RepairedAttribute;
import org.cometgui.tools.comet.CometPepXmlRepair.Verdict;
import org.cometgui.tools.process.WindowsCodePage;
import org.cometgui.tools.testing.Nulls;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * {@link CometPepXmlRepair}: the owner's answer of 2026-12-04 (Phase 16 unit 10h), over release run
 * 14's real bytes.
 *
 * <p><strong>The fixtures.</strong> {@code fixtures/pepxml-code-page/run14-run-folder.pep.xml} and
 * {@code run14-tierb-shape.pep.xml} (digests in that directory's {@code SHA256SUMS}): the three
 * path attributes are release run 14's, byte for byte -- the Windows job's check 8, log lines 699
 * and 709 (argv and working directory) and 702-703 and 712-714 (the places), the single byte {@code
 * E9} of {@code prot\xE9omique run} at offsets 387 and 889 (and 588 for the spectra folder),
 * exactly the offsets run 14 printed -- and every other byte is this host's Linux Comet 2026.03.0
 * output of the same spectrum file, cut to three spectrum queries, with Windows's CRLF line ends.
 * {@code scratch/p16/u10h/build_run14_fixture.py} built both and checked the offsets.
 */
class CometPepXmlRepairTest {

    private static final String RUN_FOLDER = "run14-run-folder.pep.xml";
    private static final String TIERB_SHAPE = "run14-tierb-shape.pep.xml";

    /** Run 14's check-8 folder on the Windows runner. */
    private static final String ROOT =
            "D:\\a\\CometGUI\\CometGUI\\_build\\release-platform-checks\\pepxml-run-folder\\"
                    + "2026.03.0\\";

    private static final String RUN = "runs\\20261203T000000Z-probe\\outputs\\comet\\k562_3";

    /** Run 14's output base for {@code run-folder-e-acute}, its byte E9 decoded from 1252. */
    private static final String RUN_FOLDER_BASE = ROOT + "prot\u00E9omique run\\project\\" + RUN;

    /** Run 14's output base for {@code tierb-shape}. */
    private static final String TIERB_BASE = ROOT + "prot\u00E9omique run\\home\\project\\" + RUN;

    private static final String TIERB_SPECTRUM = ROOT + "prot\u00E9omique run\\home\\k562_3";

    private static final CometPepXmlRepair WINDOWS_1252 =
            CometPepXmlRepair.on(HostOperatingSystem.WINDOWS, "Cp1252");

    private static final Path FILE = Path.of("outputs", "comet", "k562_3.pep.xml");

    private static final Attribute SUMMARY_XML =
            new Attribute("msms_pipeline_analysis", "summary_xml");
    private static final Attribute RUN_BASE = new Attribute("msms_run_summary", "base_name");
    private static final Attribute SEARCH_BASE = new Attribute("search_summary", "base_name");

    private static byte[] fixture(String name) throws IOException {
        try (InputStream in =
                CometPepXmlRepairTest.class.getResourceAsStream(
                        "/fixtures/pepxml-code-page/" + name)) {
            assertNotNull(in, name);
            return in.readAllBytes();
        }
    }

    /**
     * A path whose text is a Windows path holding "é", for the validator, which reads only the
     * spectrum's and the output base's text and compares it with the document's. This host's
     * surefire runs with an ASCII file-name encoding, in which {@code Path.of} cannot form such a
     * name (unit 10f found the same), so the path is a stand-in that answers {@code toString}
     * alone.
     */
    private static Path windowsPath(Path unused, String text) {
        return (Path)
                Proxy.newProxyInstance(
                        Path.class.getClassLoader(),
                        new Class<?>[] {Path.class},
                        (proxy, method, args) -> {
                            if ("toString".equals(method.getName())) {
                                return text;
                            }
                            throw new UnsupportedOperationException(method.getName());
                        });
    }

    private static String sha256(byte[] bytes) throws NoSuchAlgorithmException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    private static int indexOf(byte[] bytes, byte[] pattern, int from) {
        for (int at = from; at <= bytes.length - pattern.length; at++) {
            if (Arrays.equals(bytes, at, at + pattern.length, pattern, 0, pattern.length)) {
                return at;
            }
        }
        return -1;
    }

    private static byte[] latin1(String text) {
        return text.getBytes(StandardCharsets.ISO_8859_1);
    }

    /** The document with every occurrence of one byte sequence replaced by another. */
    private static byte[] replaced(byte[] document, byte[] from, byte[] to) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int at = 0;
        for (int found = indexOf(document, from, 0);
                found != -1;
                found = indexOf(document, from, at)) {
            out.write(document, at, found - at);
            out.writeBytes(to);
            at = found + from.length;
        }
        out.write(document, at, document.length - at);
        return out.toByteArray();
    }

    /** The document with one byte sequence's first occurrence replaced. */
    private static byte[] replacedOnce(byte[] document, String from, byte[] to) {
        int found = indexOf(document, latin1(from), 0);
        assertTrue(found != -1, from);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(document, 0, found);
        out.writeBytes(to);
        int after = found + latin1(from).length;
        out.write(document, after, document.length - after);
        return out.toByteArray();
    }

    /**
     * The document as the repair must make it, built independently of it: each attribute's value
     * found by its own quotes and re-encoded from ISO-8859-1 (which agrees with 1252 on E9) to
     * UTF-8; every other byte copied.
     */
    private static byte[] expectedCopy(byte[] document) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int from = 0;
        for (String opening :
                List.of(
                        "<msms_pipeline_analysis ",
                        "<msms_run_summary base_name=\"",
                        "<search_summary base_name=\"")) {
            int tag = indexOf(document, latin1(opening), 0);
            int start =
                    opening.endsWith("\"")
                            ? tag + opening.length()
                            : indexOf(document, latin1("summary_xml=\""), tag) + 13;
            int end = indexOf(document, latin1("\""), start);
            out.write(document, from, start - from);
            out.writeBytes(
                    new String(document, start, end - start, StandardCharsets.ISO_8859_1)
                            .getBytes(StandardCharsets.UTF_8));
            from = end;
        }
        out.write(document, from, document.length - from);
        return out.toByteArray();
    }

    /** A minimal pepXML document in ISO-8859-1, so that "é" is the byte E9. */
    private static byte[] minimal(String summaryXml, String runBase, String searchBase) {
        return latin1(
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                        + "<msms_pipeline_analysis xmlns=\""
                        + CometPepXmlValidator.NAMESPACE
                        + "\" summary_xml=\""
                        + summaryXml
                        + "\">\n"
                        + "<msms_run_summary base_name=\""
                        + runBase
                        + "\" raw_data=\".mzML\">\n"
                        + "<search_summary base_name=\""
                        + searchBase
                        + "\" search_id=\"1\"/>\n"
                        + "</msms_run_summary>\n"
                        + "</msms_pipeline_analysis>\n");
    }

    private static Repaired repaired(Verdict verdict) {
        return assertInstanceOf(Repaired.class, verdict, String.valueOf(verdict));
    }

    private static String refusal(Verdict verdict) {
        return assertInstanceOf(Refused.class, verdict, String.valueOf(verdict)).reason();
    }

    @Test
    @DisplayName("the fixtures are the bytes their SHA256SUMS records, E9 where run 14 printed it")
    void theFixturesAreRun14s() throws IOException, CometOutputException, NoSuchAlgorithmException {
        String sums =
                new String(fixture("SHA256SUMS"), StandardCharsets.US_ASCII).replace("\r", "");
        byte[] runFolder = fixture(RUN_FOLDER);
        byte[] tierb = fixture(TIERB_SHAPE);
        assertAll(
                () -> assertTrue(sums.contains(sha256(runFolder) + "  " + RUN_FOLDER), sums),
                () -> assertTrue(sums.contains(sha256(tierb) + "  " + TIERB_SHAPE), sums),
                () -> assertEquals((byte) 0xE9, runFolder[387]),
                () -> assertEquals((byte) 0xE9, runFolder[889]),
                () -> assertEquals((byte) 0xE9, tierb[387]),
                () -> assertEquals((byte) 0xE9, tierb[588]),
                () -> assertEquals((byte) 0xE9, tierb[909]));
    }

    @Test
    @DisplayName("run 14's run-folder document: the two attributes repaired, nothing else changed")
    void run14sRunFolderIsRepaired(@TempDir Path dir)
            throws IOException, CometOutputException, NoSuchAlgorithmException {
        byte[] original = fixture(RUN_FOLDER);
        Repaired repaired = repaired(WINDOWS_1252.judge(FILE, original));
        byte[] copy = repaired.copy();
        assertArrayEquals(expectedCopy(original), copy);
        assertEquals(original.length + 2, copy.length);
        assertArrayEquals(Arrays.copyOfRange(original, 0, 387), Arrays.copyOfRange(copy, 0, 387));
        assertEquals((byte) 0xC3, copy[387]);
        assertEquals((byte) 0xA9, copy[388]);
        assertEquals(
                List.of(
                        new RepairedAttribute(
                                SUMMARY_XML,
                                indexOf(original, latin1("summary_xml=\""), 0) + 13,
                                RUN_FOLDER_BASE + ".pep.xml"),
                        new RepairedAttribute(
                                SEARCH_BASE,
                                indexOf(original, latin1("<search_summary base_name=\""), 0) + 27,
                                RUN_FOLDER_BASE)),
                repaired.attributes());
        assertEquals(
                "msms_pipeline_analysis/@summary_xml search_summary/@base_name",
                repaired.attributeNames());
        assertEquals("Cp1252", repaired.codePage());
        assertEquals("windows-1252", repaired.charset());
        Path written = Files.write(dir.resolve("k562_3.pep.xml"), copy);
        PepXmlSummary summary =
                CometPepXmlValidator.validate(
                        written,
                        windowsPath(dir, ROOT + "ascii\\k562_3.mzML"),
                        windowsPath(dir, RUN_FOLDER_BASE));
        assertEquals(3, summary.spectrumQueries());
        assertEquals(RUN_FOLDER_BASE, summary.outputBase());
    }

    @Test
    @DisplayName("Tier B's shape: the spectra folder's attribute too, and the validator reads it")
    void run14sTierBShapeIsRepaired(@TempDir Path dir)
            throws IOException, CometOutputException, NoSuchAlgorithmException {
        byte[] original = fixture(TIERB_SHAPE);
        Repaired repaired = repaired(WINDOWS_1252.judge(FILE, original));
        assertArrayEquals(expectedCopy(original), repaired.copy());
        assertEquals(original.length + 3, repaired.copy().length);
        assertEquals(
                List.of(SUMMARY_XML, RUN_BASE, SEARCH_BASE),
                repaired.attributes().stream().map(RepairedAttribute::attribute).toList());
        assertEquals(TIERB_SPECTRUM, repaired.attributes().get(1).value());
        Path written = Files.write(dir.resolve("k562_3.pep.xml"), repaired.copy());
        PepXmlSummary summary =
                CometPepXmlValidator.validate(
                        written,
                        windowsPath(dir, TIERB_SPECTRUM + ".mzML"),
                        windowsPath(dir, TIERB_BASE));
        assertEquals(TIERB_SPECTRUM + ".mzML", summary.input());
        assertEquals(3, summary.spectrumQueries());
    }

    @Test
    @DisplayName("as Comet wrote it, the validator refuses run 14's document: the repair is needed")
    void theValidatorRefusesTheOriginal(@TempDir Path dir)
            throws IOException, CometOutputException, NoSuchAlgorithmException {
        Path written = Files.write(dir.resolve("k562_3.pep.xml"), fixture(TIERB_SHAPE));
        CometOutputException refused =
                assertThrows(
                        CometOutputException.class,
                        () ->
                                CometPepXmlValidator.validate(
                                        written,
                                        windowsPath(dir, TIERB_SPECTRUM + ".mzML"),
                                        windowsPath(dir, TIERB_BASE)));
        assertTrue(refused.getMessage().contains("is not well-formed XML"), refused.getMessage());
    }

    @Test
    @DisplayName("judge(Path) reads the file on Windows")
    void aFileIsRead(@TempDir Path dir)
            throws IOException, CometOutputException, NoSuchAlgorithmException {
        Path written = Files.write(dir.resolve("k562_3.pep.xml"), fixture(RUN_FOLDER));
        assertArrayEquals(
                expectedCopy(fixture(RUN_FOLDER)), repaired(WINDOWS_1252.judge(written)).copy());
    }

    @Test
    @DisplayName("ASCII and already-valid UTF-8 are not needed, and nothing is produced")
    void asciiAndUtf8AreNotNeeded()
            throws IOException, CometOutputException, NoSuchAlgorithmException {
        byte[] ascii = replaced(fixture(TIERB_SHAPE), new byte[] {(byte) 0xE9}, latin1("e"));
        byte[] utf8 =
                replaced(
                        fixture(TIERB_SHAPE),
                        new byte[] {(byte) 0xE9},
                        "\u00E9".getBytes(StandardCharsets.UTF_8));
        assertSame(NotNeeded.ALREADY_UTF8, WINDOWS_1252.judge(FILE, ascii));
        assertSame(NotNeeded.ALREADY_UTF8, WINDOWS_1252.judge(FILE, utf8));
        assertEquals("already UTF-8 throughout", NotNeeded.ALREADY_UTF8.why());
    }

    @Test
    @DisplayName("a document that does not declare UTF-8 as Comet does is left to the validator")
    void notDeclaredIsLeftAlone()
            throws IOException, CometOutputException, NoSuchAlgorithmException {
        byte[] other =
                replacedOnce(
                        fixture(RUN_FOLDER),
                        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>",
                        latin1("<?xml version=\"1.0\"?>"));
        assertSame(NotNeeded.NOT_DECLARED_UTF8, WINDOWS_1252.judge(FILE, other));
        assertSame(NotNeeded.NOT_DECLARED_UTF8, WINDOWS_1252.judge(FILE, new byte[] {(byte) 0xE9}));
        assertEquals(
                "does not begin with <?xml version=\"1.0\" encoding=\"UTF-8\"?>, so it is left to"
                        + " the validator",
                NotNeeded.NOT_DECLARED_UTF8.why());
    }

    @ParameterizedTest
    @EnumSource(
            value = HostOperatingSystem.class,
            names = {"LINUX", "MACOS"})
    @DisplayName("never off Windows: nothing inspected, the file not even read")
    void neverOffWindows(HostOperatingSystem os, @TempDir Path dir)
            throws IOException, CometOutputException, NoSuchAlgorithmException {
        CometPepXmlRepair rule = CometPepXmlRepair.on(os, "Cp1252");
        assertFalse(rule.active());
        assertSame(NotNeeded.OFF_WINDOWS, rule.judge(FILE, fixture(TIERB_SHAPE)));
        assertSame(NotNeeded.OFF_WINDOWS, rule.judge(dir.resolve("absent.pep.xml")));
        assertEquals("not Windows, so nothing was inspected", NotNeeded.OFF_WINDOWS.why());
        assertTrue(WINDOWS_1252.active());
        assertThrows(IOException.class, () -> WINDOWS_1252.judge(dir.resolve("absent.pep.xml")));
    }

    @Test
    @DisplayName("an invalid byte outside the attributes is refused, naming the file and the byte")
    void anInvalidByteOutsideIsRefused()
            throws IOException, CometOutputException, NoSuchAlgorithmException {
        byte[] original = fixture(RUN_FOLDER);
        byte[] inDate = original.clone();
        int date = indexOf(original, latin1("date=\"2"), 0) + 7;
        inDate[date] = (byte) 0xE9;
        byte[] between = replacedOnce(original, "Trypsin", latin1("Tryps\u00E9n"));
        byte[] after = replacedOnce(original, "\"expect\"", latin1("\"exp\u00E9ct\""));
        byte[] trailing = Arrays.copyOf(original, original.length + 1);
        trailing[original.length] = (byte) 0xFF;
        assertEquals(
                "CometGUI cannot use the pepXML file "
                        + FILE
                        + ": byte 0xE9 at offset "
                        + date
                        + ", outside its path attributes ([msms_pipeline_analysis/@summary_xml,"
                        + " msms_run_summary/@base_name, search_summary/@base_name]), is not UTF-8,"
                        + " which only those attributes may be repaired from. The file is left"
                        + " exactly as Comet wrote it and no repaired copy was written.",
                refusal(WINDOWS_1252.judge(FILE, inDate)));
        int trypsin = indexOf(original, latin1("Trypsin"), 0) + 5;
        assertTrue(
                refusal(WINDOWS_1252.judge(FILE, between))
                        .contains("byte 0xE9 at offset " + trypsin + ", outside"));
        assertTrue(refusal(WINDOWS_1252.judge(FILE, after)).contains("byte 0xE9 at offset "));
        assertTrue(
                refusal(WINDOWS_1252.judge(FILE, trailing))
                        .contains("byte 0xFF at offset " + original.length + ", outside"));
    }

    @ParameterizedTest
    @CsvSource({
        "Cp1252, B3, \u00B3",
        "Cp1250, B3, \u0142",
        "Cp1251, E9, \u0439",
        "Cp1252, E9, \u00E9"
    })
    @DisplayName("the code page decides the letter, asserted on the letter")
    void theCodePageDecidesTheLetter(String codePage, String hex, String letter) {
        byte[] document =
                minimal(
                        "C:\\Users\\x" + "\u00FF" + "y\\runs\\k.pep.xml",
                        "C:\\data\\k",
                        "C:\\Users\\x" + "\u00FF" + "y\\runs\\k");
        document = replaced(document, new byte[] {(byte) 0xFF}, HexFormat.of().parseHex(hex));
        Repaired repaired =
                repaired(
                        CometPepXmlRepair.on(HostOperatingSystem.WINDOWS, codePage)
                                .judge(FILE, document));
        assertEquals("C:\\Users\\x" + letter + "y\\runs\\k", repaired.attributes().get(1).value());
        assertEquals(
                "C:\\Users\\x" + letter + "y\\runs\\k.pep.xml",
                repaired.attributes().get(0).value());
        assertEquals(codePage, repaired.codePage());
        assertTrue(
                new String(repaired.copy(), StandardCharsets.UTF_8)
                        .contains("summary_xml=\"C:\\Users\\x" + letter + "y\\runs\\k.pep.xml\""));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Cp1252", "Cp1250"})
    @DisplayName("a byte the code page does not define is refused, never a replacement character")
    void anUndefinedByteIsRefused(String codePage) {
        byte[] document = minimal("C:\\a\u0081b\\k.pep.xml", "C:\\d\\k", "C:\\a\u00E9b\\k");
        String reason =
                refusal(
                        CometPepXmlRepair.on(HostOperatingSystem.WINDOWS, codePage)
                                .judge(FILE, document));
        assertTrue(
                reason.contains(
                        ": its msms_pipeline_analysis/@summary_xml attribute holds bytes that this"
                                + " Windows system's code page ("
                                + codePage
                                + ", windows-"
                                + codePage.substring(2)
                                + ") does not define, so the path Comet was given cannot be"
                                + " known."),
                reason);
    }

    @Test
    @DisplayName("a code page this runtime cannot name, or none, is refused")
    void anUnknownCodePageIsRefused() {
        byte[] document = minimal("C:\\a\u00E9b\\k.pep.xml", "C:\\d\\k", "C:\\a\u00E9b\\k");
        assertTrue(
                refusal(
                                CometPepXmlRepair.on(HostOperatingSystem.WINDOWS, "Cp99999")
                                        .judge(FILE, document))
                        .contains(
                                ": its paths are written in this Windows system's code page,"
                                        + " which could not be determined (sun.jnu.encoding is"
                                        + " \"Cp99999\")."));
        assertTrue(
                refusal(
                                CometPepXmlRepair.on(HostOperatingSystem.WINDOWS, null)
                                        .judge(FILE, document))
                        .contains("(sun.jnu.encoding is unset)."));
        assertTrue(
                refusal(
                                CometPepXmlRepair.on(HostOperatingSystem.WINDOWS, " ")
                                        .judge(FILE, document))
                        .contains("(sun.jnu.encoding is \" \")."));
    }

    @Test
    @DisplayName("not exactly one start tag of each element: refused")
    void notExactlyOneTag() {
        byte[] document = minimal("C:\\a\u00E9b\\k.pep.xml", "C:\\d\\k", "C:\\a\u00E9b\\k");
        byte[] two =
                replacedOnce(
                        document,
                        "</msms_run_summary>",
                        latin1("<search_summary base_name=\"x\"/></msms_run_summary>"));
        byte[] none = replacedOnce(document, "<msms_run_summary ", latin1("<msms_run_summaries "));
        assertEquals(
                "CometGUI cannot use the pepXML file "
                        + FILE
                        + ": it is not UTF-8 throughout, although it says it is, and it holds 2"
                        + " <search_summary> start tag(s) where the repair needs exactly one, so"
                        + " the paths written in the Windows code page cannot be told from the"
                        + " rest. The file is left exactly as Comet wrote it and no repaired copy"
                        + " was written.",
                refusal(WINDOWS_1252.judge(FILE, two)));
        assertTrue(
                refusal(WINDOWS_1252.judge(FILE, none))
                        .contains("it holds 0 <msms_run_summary> start tag(s)"));
    }

    @Test
    @DisplayName("an attribute missing from its start tag is refused, even if a later tag has it")
    void aMissingAttributeIsRefused() {
        byte[] document = minimal("C:\\a\u00E9b\\k.pep.xml", "C:\\d\\k", "C:\\a\u00E9b\\k");
        byte[] noSummaryXml = replacedOnce(document, " summary_xml=", latin1(" summary_xmi="));
        byte[] noRunBase =
                replacedOnce(
                        document, "<msms_run_summary base_name=", latin1("<msms_run_summary b="));
        byte[] unclosed = Arrays.copyOf(document, indexOf(document, latin1("C:\\d"), 0));
        assertEquals(
                "CometGUI cannot use the pepXML file "
                        + FILE
                        + ": its <msms_pipeline_analysis> start tag does not carry the"
                        + " msms_pipeline_analysis/@summary_xml attribute where Comet writes it."
                        + " The file is left exactly as Comet wrote it and no repaired copy was"
                        + " written.",
                refusal(WINDOWS_1252.judge(FILE, noSummaryXml)));
        assertTrue(
                refusal(WINDOWS_1252.judge(FILE, noRunBase))
                        .contains(
                                "its <msms_run_summary> start tag does not carry the"
                                        + " msms_run_summary/@base_name attribute"));
        assertTrue(
                refusal(WINDOWS_1252.judge(FILE, unclosed))
                        .contains("does not carry the msms_run_summary/@base_name attribute"));
    }

    @Test
    @DisplayName("attributes out of Comet's order are still cut at their own values")
    void outOfOrderIsCutAtItsValues() {
        byte[] document =
                latin1(
                        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<msms_pipeline_analysis"
                                + " xmlns=\""
                                + CometPepXmlValidator.NAMESPACE
                                + "\" summary_xml=\"C:\\a\u00E9\"><search_summary"
                                + " base_name=\"C:\\b\u00E9\"/><msms_run_summary"
                                + " base_name=\"C:\\c\u00E9\"></msms_run_summary>"
                                + "</msms_pipeline_analysis>");
        Repaired repaired = repaired(WINDOWS_1252.judge(FILE, document));
        assertEquals(
                List.of("C:\\a\u00E9", "C:\\b\u00E9", "C:\\c\u00E9"),
                repaired.attributes().stream().map(RepairedAttribute::value).toList());
        assertEquals(
                List.of(SUMMARY_XML, SEARCH_BASE, RUN_BASE),
                repaired.attributes().stream().map(RepairedAttribute::attribute).toList());
        assertEquals(
                new String(document, StandardCharsets.ISO_8859_1),
                new String(repaired.copy(), StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("a document ending at the last search_summary's '>' is found and then unreadable")
    void aDocumentEndingAtATag() {
        byte[] document = minimal("C:\\a\u00E9\\k.pep.xml", "C:\\d\\k", "C:\\a\u00E9\\k");
        byte[] cut =
                Arrays.copyOf(document, indexOf(document, latin1("search_id=\"1\"/>"), 0) + 15);
        assertEquals('>', cut[cut.length - 1]);
        String reason = refusal(WINDOWS_1252.judge(FILE, cut));
        assertTrue(
                reason.contains("it is still not a pepXML document the product can read"), reason);
    }

    @Test
    @DisplayName(
            "an unescaped & (Comet 2026.02.2) leaves the copy unreadable: refused, not escaped")
    void anUnescapedAmpersandIsRefused() {
        byte[] document = minimal("C:\\a&\u00E9\\k.pep.xml", "C:\\d\\k", "C:\\a&\u00E9\\k");
        String reason = refusal(WINDOWS_1252.judge(FILE, document));
        assertTrue(
                reason.contains(
                        ": with its paths decoded from Cp1252 it is still not a pepXML document"
                                + " the product can read ("),
                reason);
        assertTrue(
                reason.contains(
                        "); Comet 2026.02.2 writes these paths without escaping, so a character"
                                + " such as & in a folder name is enough."),
                reason);
    }

    @Test
    @DisplayName("a copy with a DOCTYPE, or not a pepXML document, is refused")
    void aDoctypeOrAnotherRootIsRefused() {
        byte[] document = minimal("C:\\a\u00E9\\k.pep.xml", "C:\\d\\k", "C:\\a\u00E9\\k");
        byte[] doctype =
                replacedOnce(
                        document,
                        "<msms_pipeline_analysis ",
                        latin1("<!DOCTYPE msms_pipeline_analysis>\n<msms_pipeline_analysis "));
        byte[] wrapped =
                replacedOnce(
                        replacedOnce(
                                document,
                                "<msms_pipeline_analysis ",
                                latin1("<x><msms_pipeline_analysis ")),
                        "</msms_pipeline_analysis>",
                        latin1("</msms_pipeline_analysis></x>"));
        byte[] otherNamespace =
                replacedOnce(document, CometPepXmlValidator.NAMESPACE, latin1("urn:other"));
        assertTrue(refusal(WINDOWS_1252.judge(FILE, doctype)).contains("(it declares a DOCTYPE)"));
        assertTrue(
                refusal(WINDOWS_1252.judge(FILE, wrapped))
                        .contains(
                                "(its document element is {}x, not {"
                                        + CometPepXmlValidator.NAMESPACE
                                        + "}msms_pipeline_analysis)"));
        assertTrue(
                refusal(WINDOWS_1252.judge(FILE, otherNamespace))
                        .contains("(its document element is {urn:other}msms_pipeline_analysis"));
    }

    @Test
    @DisplayName("an ASCII attribute stays as it was and is not listed as repaired")
    void onlyChangedAttributesAreListed() {
        byte[] document = minimal("C:\\a\\k.pep.xml", "C:\\sp\u00E9\\k", "C:\\a\\k");
        Repaired repaired = repaired(WINDOWS_1252.judge(FILE, document));
        assertEquals(
                List.of(
                        new RepairedAttribute(
                                RUN_BASE,
                                indexOf(document, latin1("<msms_run_summary base_name=\""), 0) + 29,
                                "C:\\sp\u00E9\\k")),
                repaired.attributes());
        assertEquals("msms_run_summary/@base_name", repaired.attributeNames());
        assertEquals(document.length + 1, repaired.copy().length);
    }

    @Test
    @DisplayName("the code page as given; the rule for this JVM reads it from the one source")
    void codePageAndThisJvm() {
        assertEquals(
                "Cp1252", CometPepXmlRepair.on(HostOperatingSystem.WINDOWS, " Cp1252 ").codePage());
        assertEquals("unknown", CometPepXmlRepair.on(HostOperatingSystem.WINDOWS, null).codePage());
        assertEquals("unknown", CometPepXmlRepair.on(HostOperatingSystem.WINDOWS, " ").codePage());
        CometPepXmlRepair here = CometPepXmlRepair.forThisJvm();
        String jvm = WindowsCodePage.ofThisJvm();
        assertEquals(jvm == null || jvm.isBlank() ? "unknown" : jvm.strip(), here.codePage());
        assertEquals(
                System.getProperty("os.name", "")
                        .toLowerCase(java.util.Locale.ROOT)
                        .startsWith("windows"),
                here.active());
    }

    @Test
    @DisplayName("the verdicts copy what they are given and refuse nulls")
    void recordsAndNulls() throws IOException, CometOutputException, NoSuchAlgorithmException {
        byte[] bytes = {1, 2};
        Repaired repaired = new Repaired(bytes, "Cp1252", "windows-1252", List.of());
        bytes[0] = 9;
        assertEquals(1, repaired.copy()[0]);
        repaired.copy()[1] = 9;
        assertEquals(2, repaired.copy()[1]);
        assertEquals("", repaired.attributeNames());
        assertEquals("search_summary/@base_name", SEARCH_BASE.toString());
        assertAll(
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () ->
                                        CometPepXmlRepair.on(
                                                Nulls.of(HostOperatingSystem.class), "x")),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () -> WINDOWS_1252.judge(Nulls.of(Path.class))),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () -> WINDOWS_1252.judge(Nulls.of(Path.class), new byte[0])),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () -> WINDOWS_1252.judge(FILE, Nulls.of(byte[].class))),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () ->
                                        CometPepXmlRepair.on(HostOperatingSystem.LINUX, "x")
                                                .judge(Nulls.of(Path.class))),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () -> new Repaired(Nulls.of(byte[].class), "a", "b", List.of())),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () -> new Repaired(bytes, Nulls.of(String.class), "b", List.of())),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () -> new Repaired(bytes, "a", Nulls.of(String.class), List.of())),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () -> new Attribute(Nulls.of(String.class), "n")),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () -> new Attribute("e", Nulls.of(String.class))),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () -> new RepairedAttribute(Nulls.of(Attribute.class), 0, "v")),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () ->
                                        new RepairedAttribute(
                                                SEARCH_BASE, 0, Nulls.of(String.class))));
    }
}
