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

package org.cometgui.tools.percolator;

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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Locale;
import org.cometgui.domain.tools.HostOperatingSystem;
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
 * {@link PoutCommandLineRepair}: the owner's option B of 2026-12-03 (Phase 16 unit 10e), over
 * release run 13's real bytes.
 *
 * <p><strong>The fixture.</strong> {@code fixtures/pout-command-line/run13-targets.pout.xml} and
 * {@code run13-decoys.pout.xml} (digests in that directory's {@code SHA256SUMS}): the text of each
 * {@code <command_line>} element is release run 13's, byte for byte -- the Windows job's check 7,
 * case {@code exe-e-acute}, log lines 602 ({@code -X}) and 620 ({@code -X -Z}), with the single
 * byte {@code E9} of {@code prot\xE9omique run} at offset 558, line 10, column 92, as lines 601 and
 * 619 printed it -- and every other byte is the same Percolator version's own document over the
 * probe's own 64 + 64 fixture, written by this host's Linux 3.07.1. {@code
 * scratch/p16/u10e/r2/build_run13_fixture.py} built both and checked the 49 bytes run 13 printed
 * around offset 558 against them.
 */
class PoutCommandLineRepairTest {

    private static final String TARGETS = "run13-targets.pout.xml";
    private static final String DECOYS = "run13-decoys.pout.xml";

    /** Run 13's working directory on the Windows runner. */
    private static final String CHECKS =
            "D:\\a\\CometGUI\\CometGUI\\_build\\release-platform-checks\\percolator-xml\\";

    /** Run 13's probe workspace for the case {@code exe-e-acute}. */
    private static final String WORKSPACE =
            CHECKS + "ws-ascii\\cometgui-percolator-probe-692088397434056919\\";

    /** Run 13's element text, as log line 602 printed it, its byte E9 decoded from 1252. */
    private static final String RUN13_TARGETS_COMMAND_LINE =
            CHECKS
                    + "prot\u00E9omique run\\b9d9bbe82bc4a68d__percolator.exe -X "
                    + WORKSPACE
                    + "targets.pout.xml --no-analytics "
                    + WORKSPACE
                    + "probe.pin";

    private static final PoutCommandLineRepair WINDOWS_1252 =
            PoutCommandLineRepair.on(HostOperatingSystem.WINDOWS, "Cp1252");

    private static final Path FILE = Path.of("outputs", "percolator", "pout.xml");

    private static byte[] fixture(String name) throws IOException {
        try (InputStream in =
                PoutCommandLineRepairTest.class.getResourceAsStream(
                        "/fixtures/pout-command-line/" + name)) {
            assertNotNull(in, name);
            return in.readAllBytes();
        }
    }

    private static int indexOf(byte[] bytes, String ascii) {
        byte[] pattern = ascii.getBytes(StandardCharsets.US_ASCII);
        for (int at = 0; at <= bytes.length - pattern.length; at++) {
            if (Arrays.equals(bytes, at, at + pattern.length, pattern, 0, pattern.length)) {
                return at;
            }
        }
        return -1;
    }

    /** The document with its element's text replaced by these bytes. */
    private static byte[] withElement(byte[] document, byte[] text) {
        int start = indexOf(document, "<command_line>") + "<command_line>".length();
        int end = indexOf(document, "</command_line>");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(document, 0, start);
        out.writeBytes(text);
        out.write(document, end, document.length - end);
        return out.toByteArray();
    }

    private static byte[] concat(byte[]... parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] part : parts) {
            out.writeBytes(part);
        }
        return out.toByteArray();
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    private static String sha256(byte[] bytes) throws NoSuchAlgorithmException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    private static PoutCommandLineRepair.Refused refused(PoutCommandLineRepair.Verdict verdict) {
        PoutCommandLineRepair.Refused refused =
                assertInstanceOf(PoutCommandLineRepair.Refused.class, verdict, verdict::toString);
        assertTrue(
                refused.reason().startsWith("CometGUI cannot use the Percolator XML file " + FILE),
                refused.reason());
        assertTrue(
                refused.reason()
                        .endsWith(
                                ". The file is left exactly as Percolator wrote it and no repaired"
                                        + " copy was written."),
                refused.reason());
        return refused;
    }

    @Test
    @DisplayName("the fixture is the one the builder made and run 13 printed")
    void theFixtureIsRun13s() throws IOException {
        byte[] targets = fixture(TARGETS);
        byte[] decoys = fixture(DECOYS);
        assertAll(
                () ->
                        assertEquals(
                                "deb4edca6439fc3ed0bd77a09a14ef54cfaf60dcc0f5ff24dcbf862d3c1bfa4c",
                                sha256(targets)),
                () ->
                        assertEquals(
                                "9c0e434da96b47c0797a45abc5e5a01696db94361f12b9df113b6b57403e930e",
                                sha256(decoys)),
                () -> assertEquals((byte) 0xE9, targets[558]),
                () -> assertEquals((byte) 0xE9, decoys[558]),
                () ->
                        assertEquals(
                                "ecks\\percolator-xml\\prot",
                                new String(targets, 534, 24, StandardCharsets.US_ASCII)),
                () ->
                        assertThrows(
                                IOException.class,
                                () -> PoutDocument.read(targets, FILE),
                                "run 13's document is unreadable as written"));
    }

    @Test
    @DisplayName(
            "run 13's targets document on Windows 1252: repaired, the element reads protéomique,"
                    + " every other byte identical, the copy read by the product's reader")
    void run13TargetsAreRepaired() throws IOException {
        byte[] original = fixture(TARGETS);
        PoutCommandLineRepair.Repaired repaired =
                assertInstanceOf(
                        PoutCommandLineRepair.Repaired.class, WINDOWS_1252.judge(FILE, original));
        byte[] copy = repaired.copy();
        int textStart = indexOf(original, "<command_line>") + "<command_line>".length();
        int originalEnd = indexOf(original, "</command_line>");
        int copyEnd = indexOf(copy, "</command_line>");
        byte[] element = RUN13_TARGETS_COMMAND_LINE.getBytes(StandardCharsets.UTF_8);
        assertAll(
                () -> assertEquals(RUN13_TARGETS_COMMAND_LINE, repaired.commandLine()),
                () -> assertEquals("Cp1252", repaired.codePage()),
                () -> assertEquals("windows-1252", repaired.charset()),
                () -> assertEquals(textStart, repaired.offset()),
                () -> assertEquals(485, repaired.offset()),
                () ->
                        assertArrayEquals(
                                Arrays.copyOfRange(original, 0, textStart),
                                Arrays.copyOfRange(copy, 0, textStart),
                                "every byte before the element's text"),
                () ->
                        assertArrayEquals(
                                Arrays.copyOfRange(original, originalEnd, original.length),
                                Arrays.copyOfRange(copy, copyEnd, copy.length),
                                "every byte from the end tag on"),
                () ->
                        assertArrayEquals(
                                element,
                                Arrays.copyOfRange(copy, textStart, copyEnd),
                                "the element's text, in UTF-8"),
                () -> assertEquals(original.length + 1, copy.length, "é is two bytes in UTF-8"),
                () -> assertEquals((byte) 0xC3, copy[558]),
                () -> assertEquals((byte) 0xA9, copy[559]),
                () -> assertTrue(repaired.document().isPercolatorOutput()),
                () -> assertEquals(64, repaired.document().psmCount()),
                () -> assertEquals(64, PoutDocument.read(copy, FILE).psmCount()),
                () -> assertFalse(repaired.document().hasDoctype()));
    }

    @Test
    @DisplayName("run 13's -Z document on Windows 1252: repaired, 128 PSMs with both decoy values")
    void run13DecoysAreRepaired() throws IOException {
        byte[] original = fixture(DECOYS);
        PoutCommandLineRepair.Repaired repaired =
                assertInstanceOf(
                        PoutCommandLineRepair.Repaired.class, WINDOWS_1252.judge(FILE, original));
        byte[] copy = repaired.copy();
        int textStart = repaired.offset();
        int originalEnd = indexOf(original, "</command_line>");
        int copyEnd = indexOf(copy, "</command_line>");
        assertAll(
                () ->
                        assertTrue(
                                repaired.commandLine()
                                        .contains("\\prot\u00E9omique run\\b9d9bbe82bc4a68d__"),
                                repaired.commandLine()),
                () -> assertTrue(repaired.commandLine().contains(" -Z --no-analytics ")),
                () ->
                        assertArrayEquals(
                                Arrays.copyOfRange(original, 0, textStart),
                                Arrays.copyOfRange(copy, 0, textStart)),
                () ->
                        assertArrayEquals(
                                Arrays.copyOfRange(original, originalEnd, original.length),
                                Arrays.copyOfRange(copy, copyEnd, copy.length)),
                () -> assertEquals(128, repaired.document().psmCount()),
                () -> assertTrue(repaired.document().hasBothDecoyValues()));
    }

    @Test
    @DisplayName("a document in a file is read and judged like its bytes")
    void aFileIsJudged(@TempDir Path directory) throws IOException {
        Path file = Files.write(directory.resolve("pout.xml"), fixture(TARGETS));
        PoutCommandLineRepair.Repaired repaired =
                assertInstanceOf(PoutCommandLineRepair.Repaired.class, WINDOWS_1252.judge(file));
        assertEquals(RUN13_TARGETS_COMMAND_LINE, repaired.commandLine());
    }

    @Test
    @DisplayName("an ASCII document is not repaired: NOT NEEDED, already UTF-8")
    void asciiIsNotNeeded() throws IOException {
        byte[] ascii = withElement(fixture(TARGETS), ascii("C:\\proteomique run\\percolator.exe"));
        assertSame(PoutCommandLineRepair.NotNeeded.ALREADY_UTF8, WINDOWS_1252.judge(FILE, ascii));
    }

    @Test
    @DisplayName("an element already in valid UTF-8 is not repaired: NOT NEEDED")
    void validUtf8IsNotNeeded() throws IOException {
        byte[] utf8 =
                withElement(
                        fixture(TARGETS),
                        "C:\\prot\u00E9omique run\\percolator.exe"
                                .getBytes(StandardCharsets.UTF_8));
        assertSame(PoutCommandLineRepair.NotNeeded.ALREADY_UTF8, WINDOWS_1252.judge(FILE, utf8));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(
            value = HostOperatingSystem.class,
            names = {"LINUX", "MACOS"})
    @DisplayName("never off Windows: run 13's document is left alone and the read fails as before")
    void neverOffWindows(HostOperatingSystem host, @TempDir Path directory) throws IOException {
        PoutCommandLineRepair rule = PoutCommandLineRepair.on(host, "Cp1252");
        byte[] original = fixture(TARGETS);
        Path absent = directory.resolve("never-written.pout.xml");
        Path written = Files.write(directory.resolve("pout.xml"), original);
        assertAll(
                () -> assertFalse(rule.active()),
                () ->
                        assertSame(
                                PoutCommandLineRepair.NotNeeded.OFF_WINDOWS,
                                rule.judge(FILE, original)),
                () ->
                        assertSame(
                                PoutCommandLineRepair.NotNeeded.OFF_WINDOWS,
                                rule.judge(absent),
                                "off Windows the file is not even read"),
                () -> assertSame(PoutCommandLineRepair.NotNeeded.OFF_WINDOWS, rule.judge(written)),
                () -> assertThrows(IOException.class, () -> PoutDocument.read(written)));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource({"Cp1252, \u00B3", "Cp1250, \u0142", "Cp1251, \u0456"})
    @DisplayName("the code page decides the letter: 0xB3 is ³ in 1252, ł in 1250 and і in 1251")
    void theCodePageDecidesTheLetter(String codePage, String letter) throws IOException {
        byte[] document =
                withElement(
                        fixture(TARGETS),
                        concat(ascii("C:\\x"), new byte[] {(byte) 0xB3}, ascii("y")));
        PoutCommandLineRepair.Repaired repaired =
                assertInstanceOf(
                        PoutCommandLineRepair.Repaired.class,
                        PoutCommandLineRepair.on(HostOperatingSystem.WINDOWS, codePage)
                                .judge(FILE, document));
        assertEquals("C:\\x" + letter + "y", repaired.commandLine());
        assertEquals(codePage, repaired.codePage());
    }

    @Test
    @DisplayName("0xE9 is é in 1252 and й in 1251: the same bytes, a different repair")
    void theSameRun13BytesInAnotherCodePage() throws IOException {
        PoutCommandLineRepair.Repaired cyrillic =
                assertInstanceOf(
                        PoutCommandLineRepair.Repaired.class,
                        PoutCommandLineRepair.on(HostOperatingSystem.WINDOWS, "Cp1251")
                                .judge(FILE, fixture(TARGETS)));
        assertTrue(cyrillic.commandLine().contains("prot\u0439omique run"), cyrillic.commandLine());
        assertEquals("windows-1251", cyrillic.charset());
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"Cp1252", "Cp1250"})
    @DisplayName("a byte the code page does not define (0x81) is refused, never replaced")
    void anUndefinedByteIsRefused(String codePage) throws IOException {
        byte[] document =
                withElement(fixture(TARGETS), concat(ascii("C:\\x"), new byte[] {(byte) 0x81}));
        PoutCommandLineRepair.Refused refused =
                refused(
                        PoutCommandLineRepair.on(HostOperatingSystem.WINDOWS, codePage)
                                .judge(FILE, document));
        assertTrue(
                refused.reason()
                        .contains(
                                "holds bytes that this Windows system's code page ("
                                        + codePage
                                        + ", windows-125"),
                refused.reason());
        assertTrue(refused.reason().contains("does not define"), refused.reason());
    }

    @Test
    @DisplayName("an invalid byte outside the element is refused, naming the file and the byte")
    void anInvalidByteOutsideIsRefused() throws IOException {
        byte[] original = fixture(TARGETS);
        int other = indexOf(original, "<other_command_line>") + "<other_command_line>".length();
        byte[] document =
                concat(
                        Arrays.copyOfRange(original, 0, other),
                        new byte[] {(byte) 0xE9},
                        Arrays.copyOfRange(original, other, original.length));
        PoutCommandLineRepair.Refused refused = refused(WINDOWS_1252.judge(FILE, document));
        assertTrue(
                refused.reason()
                        .contains(
                                ": byte 0xE9 at offset "
                                        + other
                                        + ", outside its <command_line> element, is not UTF-8"),
                refused.reason());
    }

    @Test
    @DisplayName("an invalid byte before the element is refused at its own offset")
    void anInvalidByteBeforeIsRefused() throws IOException {
        byte[] original = fixture(TARGETS);
        int at = indexOf(original, "<process_info>");
        byte[] document = original.clone();
        document[at - 1] = (byte) 0xFF;
        PoutCommandLineRepair.Refused refused = refused(WINDOWS_1252.judge(FILE, document));
        assertTrue(
                refused.reason().contains("byte 0xFF at offset " + (at - 1) + ", outside"),
                refused.reason());
    }

    @Test
    @DisplayName(
            "a document cut inside a UTF-8 sequence after the element is refused at its last byte")
    void aCutSequenceIsRefused() throws IOException {
        byte[] original = withElement(fixture(TARGETS), ascii("C:\\x"));
        byte[] document = concat(original, new byte[] {(byte) 0xC3});
        PoutCommandLineRepair.Refused refused = refused(WINDOWS_1252.judge(FILE, document));
        assertTrue(
                refused.reason().contains("byte 0xC3 at offset " + original.length + ", outside"),
                refused.reason());
    }

    @Test
    @DisplayName("the element fine, a byte outside it invalid: refused, not passed on")
    void onlyTheOutsideIsInvalid() throws IOException {
        byte[] original = withElement(fixture(TARGETS), ascii("C:\\x"));
        byte[] document = original.clone();
        document[document.length - 2] = (byte) 0xE9;
        refused(WINDOWS_1252.judge(FILE, document));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(
            delimiter = '|',
            value = {
                "no element|<p></p>|0 <command_line> start tag(s) and 0 end tag(s)",
                "two start tags|<command_line>a<command_line>b</command_line>|2 <command_line>"
                        + " start tag(s) and 1 end tag(s)",
                "two end tags|<command_line>a</command_line>b</command_line>|1 <command_line>"
                        + " start tag(s) and 2 end tag(s)",
                "two elements|<command_line>a</command_line><command_line>b</command_line>|2"
                        + " <command_line> start tag(s) and 2 end tag(s)"
            })
    @DisplayName("not exactly one element in a document that is not UTF-8: refused, never guessed")
    void notExactlyOneElement(String name, String body, String expected) {
        byte[] document =
                concat(
                        ascii(PoutCommandLineRepair.DECLARATION + "\n"),
                        ascii(body),
                        new byte[] {(byte) 0xE9});
        PoutCommandLineRepair.Refused refused = refused(WINDOWS_1252.judge(FILE, document));
        assertTrue(refused.reason().contains("it holds " + expected + " where"), refused.reason());
    }

    @Test
    @DisplayName("an empty element in a document not UTF-8 elsewhere: refused for the outside byte")
    void anEmptyElement() throws IOException {
        byte[] document = withElement(fixture(TARGETS), new byte[0]);
        document[document.length - 2] = (byte) 0xE9;
        PoutCommandLineRepair.Refused refused = refused(WINDOWS_1252.judge(FILE, document));
        assertTrue(
                refused.reason()
                        .contains("byte 0xE9 at offset " + (document.length - 2) + ", outside"),
                refused.reason());
    }

    @Test
    @DisplayName("an end tag before the start tag is refused")
    void anEndTagFirst() {
        byte[] document =
                concat(
                        ascii(PoutCommandLineRepair.DECLARATION + "\n<r></command_line>"),
                        new byte[] {(byte) 0xE9},
                        ascii("<command_line></r>"));
        PoutCommandLineRepair.Refused refused = refused(WINDOWS_1252.judge(FILE, document));
        assertTrue(
                refused.reason()
                        .contains("its </command_line> end tag comes before its <command_line>"),
                refused.reason());
    }

    @Test
    @DisplayName("an element whose end tag ends the file is found, then judged on what it says")
    void anEndTagAtTheVeryEnd() {
        byte[] document =
                concat(
                        ascii(PoutCommandLineRepair.DECLARATION + "\n<command_line>"),
                        new byte[] {(byte) 0xE9},
                        ascii("</command_line>"));
        PoutCommandLineRepair.Refused refused = refused(WINDOWS_1252.judge(FILE, document));
        assertTrue(
                refused.reason()
                        .contains(
                                "it is not Percolator output: its root element is command_line in"
                                        + " namespace "),
                refused.reason());
        assertFalse(refused.reason().contains("DOCTYPE"), refused.reason());
    }

    @Test
    @DisplayName("a document that does not declare UTF-8 as Percolator does is left to the reader")
    void notDeclaredUtf8() throws IOException {
        byte[] original = fixture(TARGETS);
        byte[] undeclared =
                Arrays.copyOfRange(
                        original, PoutCommandLineRepair.DECLARATION.length(), original.length);
        assertAll(
                () ->
                        assertSame(
                                PoutCommandLineRepair.NotNeeded.NOT_DECLARED_UTF8,
                                WINDOWS_1252.judge(FILE, undeclared)),
                () ->
                        assertSame(
                                PoutCommandLineRepair.NotNeeded.NOT_DECLARED_UTF8,
                                WINDOWS_1252.judge(FILE, new byte[] {(byte) 0xE9}),
                                "shorter than the declaration"));
    }

    @Test
    @DisplayName("an & Percolator did not escape: the copy is not well-formed and is refused")
    void anUnescapedAmpersandIsRefused() throws IOException {
        byte[] document =
                withElement(
                        fixture(TARGETS),
                        concat(ascii("C:\\R&D\\prot"), new byte[] {(byte) 0xE9}, ascii("omique")));
        PoutCommandLineRepair.Refused refused = refused(WINDOWS_1252.judge(FILE, document));
        assertTrue(
                refused.reason()
                        .contains(
                                "with its <command_line> element decoded from Cp1252 it is"
                                        + " still not a document the product can read (the file"
                                        + " Percolator wrote at "
                                        + FILE
                                        + " is not well-formed XML: "),
                refused.reason());
        assertTrue(refused.reason().contains("such as & in a folder name"), refused.reason());
    }

    @Test
    @DisplayName("a copy that is not Percolator output is refused")
    void notPercolatorOutputIsRefused() throws IOException {
        byte[] original = fixture(TARGETS);
        String text = new String(original, StandardCharsets.ISO_8859_1);
        byte[] document =
                text.replace("percolator_out/15", "percolator_out/14")
                        .getBytes(StandardCharsets.ISO_8859_1);
        PoutCommandLineRepair.Refused refused = refused(WINDOWS_1252.judge(FILE, document));
        assertTrue(
                refused.reason()
                        .contains(
                                "it is not Percolator output: its root element is"
                                        + " percolator_output in namespace"
                                        + " http://per-colator.com/percolator_out/14"),
                refused.reason());
    }

    @Test
    @DisplayName("a copy with a DOCTYPE, which the converter's reader refuses, is refused")
    void aDoctypeIsRefused() throws IOException {
        byte[] original = fixture(TARGETS);
        int root = indexOf(original, "<percolator_output");
        byte[] document =
                concat(
                        Arrays.copyOfRange(original, 0, root),
                        ascii("<!DOCTYPE percolator_output>\n"),
                        Arrays.copyOfRange(original, root, original.length));
        PoutCommandLineRepair.Refused refused = refused(WINDOWS_1252.judge(FILE, document));
        assertTrue(
                refused.reason()
                        .contains(
                                "its root element is percolator_output in namespace"
                                        + " http://per-colator.com/percolator_out/15, and it carries"
                                        + " a DOCTYPE"),
                refused.reason());
    }

    @ParameterizedTest(name = "[{0}]")
    @ValueSource(strings = {"", " ", "x-no-such-code-page"})
    @DisplayName("a code page that cannot be named is refused")
    void anUnknownCodePageIsRefused(String codePage) throws IOException {
        PoutCommandLineRepair.Refused refused =
                refused(
                        PoutCommandLineRepair.on(HostOperatingSystem.WINDOWS, codePage)
                                .judge(FILE, fixture(TARGETS)));
        assertTrue(
                refused.reason()
                        .contains(
                                "which could not be determined (sun.jnu.encoding is \""
                                        + codePage
                                        + "\")"),
                refused.reason());
    }

    @Test
    @DisplayName("an unset code page is refused and says so")
    void anUnsetCodePageIsRefused() throws IOException {
        PoutCommandLineRepair rule = PoutCommandLineRepair.on(HostOperatingSystem.WINDOWS, null);
        PoutCommandLineRepair.Refused refused = refused(rule.judge(FILE, fixture(TARGETS)));
        assertTrue(refused.reason().contains("(sun.jnu.encoding is unset)"), refused.reason());
        assertEquals("unknown", rule.codePage());
    }

    @Test
    @DisplayName("what the rule says about itself")
    void itsOwnFacts() {
        assertAll(
                () -> assertTrue(WINDOWS_1252.active()),
                () -> assertEquals("Cp1252", WINDOWS_1252.codePage()),
                () ->
                        assertEquals(
                                "Cp1250",
                                PoutCommandLineRepair.on(HostOperatingSystem.WINDOWS, " Cp1250 ")
                                        .codePage()),
                () ->
                        assertEquals(
                                "unknown",
                                PoutCommandLineRepair.on(HostOperatingSystem.WINDOWS, "  ")
                                        .codePage()),
                () -> assertEquals("command_line", PoutCommandLineRepair.ELEMENT),
                () ->
                        assertEquals(
                                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>",
                                PoutCommandLineRepair.DECLARATION),
                () ->
                        assertThrows(
                                NullPointerException.class,
                                () ->
                                        PoutCommandLineRepair.on(
                                                Nulls.of(HostOperatingSystem.class), "Cp1252")),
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
                                () -> WINDOWS_1252.judge(FILE, Nulls.of(byte[].class))));
    }

    @Test
    @DisplayName("this JVM's rule: Windows when os.name says so, the code page the guard reads")
    void forThisJvm() {
        PoutCommandLineRepair rule = PoutCommandLineRepair.forThisJvm();
        boolean windows =
                System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows");
        String codePage = WindowsCodePage.ofThisJvm();
        assertEquals(windows, rule.active());
        assertEquals(
                codePage == null || codePage.isBlank() ? "unknown" : codePage.strip(),
                rule.codePage());
    }
}
