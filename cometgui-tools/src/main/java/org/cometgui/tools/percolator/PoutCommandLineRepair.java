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

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import org.cometgui.domain.tools.HostOperatingSystem;
import org.cometgui.tools.process.WindowsCodePage;

/**
 * Repairs the one part of a Percolator {@code pout} document that Percolator 3.07.1 writes in the
 * Windows code page: the text of its {@code <command_line>} element. The owner's option B of
 * 2026-12-03 (Phase 16 unit 10e).
 *
 * <h2>What goes wrong</h2>
 *
 * <p>Percolator copies its own command line, {@code argv[0]} first, into {@code <command_line>} raw
 * (rel-3-07-01 {@code src/Caller.cpp} 98-105 builds it from {@code argv}; {@code
 * src/XMLInterface.cpp} 424 and 440 write it, with no escaping of any kind), in a document it
 * declares {@code encoding="UTF-8"}. On Windows its {@code argv} is the command line converted to
 * the system's ANSI code page, so any accented letter in a path it was given -- the managed
 * Percolator lives in {@code %APPDATA%\CometGUI}, under the user's own name -- reaches the file as
 * a code-page byte. Release run 13 (2026-12-03) showed it on the Windows runner: {@code
 * prot\xE9omique run}, the single byte {@code E9} of code page 1252, and {@link PoutDocument}
 * refusing the file ("Invalid byte 2 of 3-byte UTF-8 sequence", line 10). Without this repair the
 * capability probe does not observe XML output, and a real run loses Limelight.
 *
 * <h2>The rule, in order</h2>
 *
 * <ol>
 *   <li><strong>Windows only.</strong> Anywhere else the verdict is {@link NotNeeded} and nothing
 *       is inspected: {@link #judge(Path)} does not even read the file.
 *   <li><strong>Only when needed.</strong> A document that is strict UTF-8 throughout is {@link
 *       NotNeeded}; so is one that does not begin with the declaration Percolator writes, {@value
 *       #DECLARATION}, which is not the document this repair is for and is left to the reader.
 *   <li><strong>Only that element.</strong> The document must hold exactly one {@code
 *       <command_line>} start tag and exactly one end tag after it; otherwise {@link Refused}.
 *   <li><strong>Only when safe.</strong> Every byte before and after the element's text must decode
 *       as strict UTF-8 -- a decoder that reports, never one that substitutes -- otherwise {@link
 *       Refused}, naming the first bad byte.
 *   <li><strong>The code page, read, not assumed.</strong> The element's bytes are decoded with the
 *       code page this repair was given -- in the product {@link WindowsCodePage#ofThisJvm}, the
 *       same source as the narrow-command-line guard, which already refuses a letter the code page
 *       cannot hold. A code page this runtime cannot name, or a byte the code page does not define,
 *       is {@link Refused}: never a replacement character, never a guess.
 *   <li><strong>Nothing escaped or invented.</strong> The decoded text is written back as UTF-8
 *       between the same two tags; every other byte of the copy is the original's. The copy is then
 *       read by {@link PoutDocument}, the product's one pout reader, and must be well-formed, be
 *       Percolator output, and carry no DOCTYPE -- the checks the stage and the Limelight
 *       converter's input already get. If the element held a character Percolator did not escape,
 *       such as {@code &} in a folder name, the copy is not well-formed and is {@link Refused}.
 * </ol>
 *
 * <p>This class decides; it writes nothing. The workflow's {@code run-percolator} step keeps
 * Percolator's original beside the copy and records both; the capability probe judges the copy.
 */
public final class PoutCommandLineRepair {

    /** The element whose text is repaired, and the only one. */
    public static final String ELEMENT = "command_line";

    /** The first line Percolator writes, which declares the document UTF-8. */
    public static final String DECLARATION = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>";

    private static final byte[] DECLARATION_BYTES = DECLARATION.getBytes(StandardCharsets.US_ASCII);
    private static final byte[] START_TAG =
            ("<" + ELEMENT + ">").getBytes(StandardCharsets.US_ASCII);
    private static final byte[] END_TAG =
            ("</" + ELEMENT + ">").getBytes(StandardCharsets.US_ASCII);

    private final boolean windows;
    private final String codePage;

    private PoutCommandLineRepair(boolean windows, String codePage) {
        this.windows = windows;
        this.codePage = codePage;
    }

    /**
     * The rule for a given host and code page; what a test injects.
     *
     * @param operatingSystem the host's operating system
     * @param codePage the code page Windows converts a narrow command line to, as {@link
     *     WindowsCodePage#ofThisJvm} names it; {@code null} when it is not known
     * @return the rule
     * @throws NullPointerException if {@code operatingSystem} is {@code null}
     */
    public static PoutCommandLineRepair on(HostOperatingSystem operatingSystem, String codePage) {
        Objects.requireNonNull(operatingSystem, "operatingSystem");
        return new PoutCommandLineRepair(operatingSystem == HostOperatingSystem.WINDOWS, codePage);
    }

    /**
     * The rule for this JVM: Windows when its {@code os.name} says so -- the test the product's
     * pre-run checks and the narrow-command-line guard make -- and the code page from {@link
     * WindowsCodePage#ofThisJvm}.
     *
     * @return the rule
     */
    public static PoutCommandLineRepair forThisJvm() {
        return new PoutCommandLineRepair(
                System.getProperty("os.name", "")
                        .strip()
                        .toLowerCase(Locale.ROOT)
                        .startsWith("windows"),
                WindowsCodePage.ofThisJvm());
    }

    /**
     * Whether this rule can ever repair anything: on Windows only.
     *
     * @return {@code true} on Windows
     */
    public boolean active() {
        return windows;
    }

    /**
     * The code page this rule decodes with, as it was given.
     *
     * @return the name, or {@code "unknown"} when none was given
     */
    public String codePage() {
        return codePage == null || codePage.isBlank() ? "unknown" : codePage.strip();
    }

    /**
     * Judges the document in a file; off Windows without reading it.
     *
     * @param file the document Percolator wrote
     * @return the verdict
     * @throws IOException if the file cannot be read
     * @throws NullPointerException if {@code file} is {@code null}
     */
    public Verdict judge(Path file) throws IOException {
        Objects.requireNonNull(file, "file");
        if (!windows) {
            return NotNeeded.OFF_WINDOWS;
        }
        return judge(file, Files.readAllBytes(file));
    }

    /**
     * Judges a document's bytes.
     *
     * @param file the file the bytes are, named in a refusal
     * @param document the bytes Percolator wrote
     * @return the verdict
     * @throws NullPointerException if an argument is {@code null}
     */
    public Verdict judge(Path file, byte[] document) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(document, "document");
        if (!windows) {
            return NotNeeded.OFF_WINDOWS;
        }
        if (firstInvalidUtf8(document, 0, document.length) < 0) {
            return NotNeeded.ALREADY_UTF8;
        }
        if (!startsWith(document, DECLARATION_BYTES)) {
            return NotNeeded.NOT_DECLARED_UTF8;
        }
        int starts = count(document, START_TAG);
        int ends = count(document, END_TAG);
        if (starts != 1 || ends != 1) {
            return refused(
                    file,
                    "it is not UTF-8 throughout, although it says it is, and it holds "
                            + starts
                            + " <"
                            + ELEMENT
                            + "> start tag(s) and "
                            + ends
                            + " end tag(s) where the repair needs exactly one of each, so the part"
                            + " written in the Windows code page cannot be told from the rest");
        }
        int textStart = indexOf(document, START_TAG, 0) + START_TAG.length;
        int textEnd = indexOf(document, END_TAG, 0);
        if (textEnd < textStart) {
            return refused(
                    file,
                    "its </" + ELEMENT + "> end tag comes before its <" + ELEMENT + "> start tag");
        }
        int before = firstInvalidUtf8(document, 0, textStart);
        int after = firstInvalidUtf8(document, textEnd, document.length);
        int outside = before != -1 ? before : after;
        if (outside != -1) {
            return refused(
                    file,
                    "byte "
                            + hex(document[outside])
                            + " at offset "
                            + outside
                            + ", outside its <"
                            + ELEMENT
                            + "> element, is not UTF-8, which only that element may be repaired"
                            + " from");
        }
        Optional<Charset> charset = WindowsCodePage.charset(codePage);
        if (charset.isEmpty()) {
            return refused(
                    file,
                    "its <"
                            + ELEMENT
                            + "> element is written in this Windows system's code page, which could"
                            + " not be determined ("
                            + WindowsCodePage.PROPERTY
                            + " is "
                            + (codePage == null ? "unset" : "\"" + codePage + "\"")
                            + ")");
        }
        byte[] original = Arrays.copyOfRange(document, textStart, textEnd);
        String text;
        try {
            text = strict(charset.get()).decode(ByteBuffer.wrap(original)).toString();
        } catch (CharacterCodingException undefined) {
            return refused(
                    file,
                    "its <"
                            + ELEMENT
                            + "> element holds bytes that this Windows system's code page ("
                            + codePage()
                            + ", "
                            + charset.get().name()
                            + ") does not define, so what Percolator was given cannot be known");
        }
        byte[] utf8 = text.getBytes(StandardCharsets.UTF_8);
        byte[] copy = new byte[textStart + utf8.length + document.length - textEnd];
        System.arraycopy(document, 0, copy, 0, textStart);
        System.arraycopy(utf8, 0, copy, textStart, utf8.length);
        System.arraycopy(
                document, textEnd, copy, textStart + utf8.length, document.length - textEnd);
        PoutDocument read;
        try {
            read = PoutDocument.read(copy, file);
        } catch (IOException notWellFormed) {
            return refused(
                    file,
                    "with its <"
                            + ELEMENT
                            + "> element decoded from "
                            + codePage()
                            + " it is still not a document the product can read ("
                            + notWellFormed.getMessage()
                            + "); Percolator copies its command line without escaping, so a"
                            + " character such as & in a folder name is enough");
        }
        if (!read.isPercolatorOutput() || read.hasDoctype()) {
            return refused(
                    file,
                    "with its <"
                            + ELEMENT
                            + "> element decoded from "
                            + codePage()
                            + " it is not Percolator output: its root element is "
                            + read.rootElement()
                            + " in namespace "
                            + read.namespace()
                            + (read.hasDoctype() ? ", and it carries a DOCTYPE" : ""));
        }
        return new Repaired(copy, read, codePage(), charset.get().name(), text, textStart);
    }

    private static Refused refused(Path file, String why) {
        return new Refused(
                "CometGUI cannot use the Percolator XML file "
                        + file
                        + ": "
                        + why
                        + ". The file is left exactly as Percolator wrote it and no repaired copy"
                        + " was written.");
    }

    private static CharsetDecoder strict(Charset charset) {
        return charset.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
    }

    /** The offset of the first byte of a range that strict UTF-8 refuses, or -1 if none. */
    private static int firstInvalidUtf8(byte[] bytes, int from, int to) {
        CharsetDecoder decoder = strict(StandardCharsets.UTF_8);
        ByteBuffer input = ByteBuffer.wrap(bytes, from, to - from);
        CharBuffer output = CharBuffer.allocate(bytes.length);
        return decoder.decode(input, output, true).isError() ? input.position() : -1;
    }

    private static boolean startsWith(byte[] bytes, byte[] prefix) {
        return Arrays.equals(
                bytes, 0, Math.min(bytes.length, prefix.length), prefix, 0, prefix.length);
    }

    private static int count(byte[] bytes, byte[] pattern) {
        int found = 0;
        for (int at = indexOf(bytes, pattern, 0); at != -1; at = indexOf(bytes, pattern, at + 1)) {
            found++;
        }
        return found;
    }

    private static int indexOf(byte[] bytes, byte[] pattern, int from) {
        for (int at = from; at <= bytes.length - pattern.length; at++) {
            if (Arrays.equals(bytes, at, at + pattern.length, pattern, 0, pattern.length)) {
                return at;
            }
        }
        return -1;
    }

    private static String hex(byte value) {
        return String.format(Locale.ROOT, "0x%02X", value & 0xFF);
    }

    /** What the rule decided about one document. */
    public sealed interface Verdict permits NotNeeded, Repaired, Refused {}

    /**
     * Nothing to repair: the original is used exactly as Percolator wrote it, and no copy is
     * written.
     *
     * @param why which of the three reasons, in a few words
     */
    public record NotNeeded(String why) implements Verdict {

        /** Off Windows; nothing was inspected. */
        public static final NotNeeded OFF_WINDOWS =
                new NotNeeded("not Windows, so nothing was inspected");

        /** The document is strict UTF-8 throughout. */
        public static final NotNeeded ALREADY_UTF8 = new NotNeeded("already UTF-8 throughout");

        /** The document does not declare UTF-8 as Percolator does. */
        public static final NotNeeded NOT_DECLARED_UTF8 =
                new NotNeeded(
                        "does not begin with " + DECLARATION + ", so it is left to the reader");
    }

    /**
     * The document, repaired: its {@code <command_line>} text decoded from the code page and
     * written back as UTF-8, every other byte the original's.
     *
     * @param copy the repaired document's bytes
     * @param document the copy as {@link PoutDocument} read it
     * @param codePage the code page, as it was given
     * @param charset the charset that name stands for
     * @param commandLine the element's text, decoded
     * @param offset where the element's text begins, the same in the original and the copy
     */
    public record Repaired(
            byte[] copy,
            PoutDocument document,
            String codePage,
            String charset,
            String commandLine,
            int offset)
            implements Verdict {

        /**
         * Validates and copies.
         *
         * @throws NullPointerException if a component is {@code null}
         */
        public Repaired {
            copy = Objects.requireNonNull(copy, "copy").clone();
            Objects.requireNonNull(document, "document");
            Objects.requireNonNull(codePage, "codePage");
            Objects.requireNonNull(charset, "charset");
            Objects.requireNonNull(commandLine, "commandLine");
        }

        /**
         * The repaired document's bytes.
         *
         * @return a copy of them
         */
        @Override
        public byte[] copy() {
            return copy.clone();
        }
    }

    /**
     * No repair, and the document cannot be used: the plain reason, naming the file.
     *
     * @param reason the sentence
     */
    public record Refused(String reason) implements Verdict {}
}
