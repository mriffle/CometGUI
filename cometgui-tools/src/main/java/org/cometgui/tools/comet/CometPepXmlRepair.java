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

import java.io.ByteArrayInputStream;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.cometgui.domain.tools.HostOperatingSystem;
import org.cometgui.tools.process.WindowsCodePage;

/**
 * Repairs the three attributes of a Comet pepXML file that Comet writes in the Windows code page:
 * the paths of the run folder and of the spectrum file. The owner's answer of 2026-12-04 (Phase 16
 * unit 10h), mirroring Percolator's {@code PoutCommandLineRepair}.
 *
 * <h2>What goes wrong</h2>
 *
 * <p>Comet 2026.03.0 and 2026.02.2 ({@code CometSearch/CometWritePepXML.cpp} 81-127, 148, 150, 190)
 * resolve two paths through the C runtime's narrow {@code _fullpath} and write them, in a document
 * they declare {@code encoding="UTF-8"}: the output base -- Comet's working directory, the run's
 * {@code outputs/comet}, joined with the {@code -N} name -- in {@code
 * msms_pipeline_analysis/@summary_xml} and {@code search_summary/@base_name}, and the spectrum
 * file's path without its extension in {@code msms_run_summary/@base_name} ({@link #ATTRIBUTES}).
 * On Windows those bytes are in the system's ANSI code page. CometGUI keeps its project in {@code
 * %APPDATA%\CometGUI}, under the user's own name, so an accented account name puts a code-page byte
 * there: release run 14 (2026-12-04) measured {@code prot\xE9omique run} -- the single byte {@code
 * E9} of code page 1252 -- at exactly those attributes, and {@link CometPepXmlValidator} refused
 * the file. Measured on Linux with the same bytes (docs/developer/e2e_harness.rst, "What an
 * accented folder puts in a run's files on Windows"), no other attribute and no other file of the
 * run carries them from the runs folder or a spectra folder; a spectrum file's own name reaches the
 * PIN as well, and is refused before Comet starts instead.
 *
 * <h2>The rule, in order</h2>
 *
 * <ol>
 *   <li><strong>Windows only.</strong> Anywhere else the verdict is {@link NotNeeded} and nothing
 *       is inspected: {@link #judge(Path)} does not even read the file.
 *   <li><strong>Only when needed.</strong> A document that is strict UTF-8 throughout is {@link
 *       NotNeeded}; so is one that does not begin with the declaration Comet writes, {@value
 *       #DECLARATION}, which is not the document this repair is for and is left to the validator.
 *   <li><strong>Only those attributes.</strong> Each of the three elements must have exactly one
 *       start tag, carrying its attribute inside it; otherwise {@link Refused}.
 *   <li><strong>Only when safe.</strong> Every byte outside the three attributes' values must
 *       decode as strict UTF-8 -- a decoder that reports, never one that substitutes -- otherwise
 *       {@link Refused}, naming the first bad byte.
 *   <li><strong>The code page, read, not assumed.</strong> The values are decoded with the code
 *       page this repair was given -- in the product {@link WindowsCodePage#ofThisJvm}, the source
 *       Percolator's repair and the narrow-command-line guard share. A code page this runtime
 *       cannot name, or a byte the code page does not define, is {@link Refused}: never a
 *       replacement character, never a guess.
 *   <li><strong>Nothing escaped or invented.</strong> Each decoded value is written back as UTF-8
 *       between the same quotes; every other byte of the copy is the original's. The copy must then
 *       be read to its end by the same hardened parser {@link CometPepXmlValidator} uses, carry no
 *       DOCTYPE and be a pepXML document. A value holding a character Comet did not escape, such as
 *       {@code &} from Comet 2026.02.2, leaves the copy unreadable and is {@link Refused}. The
 *       validator itself is unchanged: {@code validate-comet-outputs} applies it to the copy.
 * </ol>
 *
 * <p>This class decides; it writes nothing. The workflow's {@code run-comet} step keeps Comet's
 * original beside the copy and records both.
 */
public final class CometPepXmlRepair {

    /** The first line Comet writes, which declares the document UTF-8. */
    public static final String DECLARATION = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>";

    /** The attributes repaired, and the only ones, in the order Comet writes them. */
    public static final List<Attribute> ATTRIBUTES =
            List.of(
                    new Attribute(CometPepXmlValidator.ROOT, "summary_xml"),
                    new Attribute(CometPepXmlValidator.RUN_SUMMARY, CometPepXmlValidator.BASE_NAME),
                    new Attribute(
                            CometPepXmlValidator.SEARCH_SUMMARY, CometPepXmlValidator.BASE_NAME));

    private static final byte[] DECLARATION_BYTES = DECLARATION.getBytes(StandardCharsets.US_ASCII);

    private final boolean windows;
    private final String codePage;

    private CometPepXmlRepair(boolean windows, String codePage) {
        this.windows = windows;
        this.codePage = codePage;
    }

    /**
     * The rule for a given host and code page; what a test injects.
     *
     * @param operatingSystem the host's operating system
     * @param codePage the code page Windows converts a narrow path to, as {@link
     *     WindowsCodePage#ofThisJvm} names it; {@code null} when it is not known
     * @return the rule
     * @throws NullPointerException if {@code operatingSystem} is {@code null}
     */
    public static CometPepXmlRepair on(HostOperatingSystem operatingSystem, String codePage) {
        Objects.requireNonNull(operatingSystem, "operatingSystem");
        return new CometPepXmlRepair(operatingSystem == HostOperatingSystem.WINDOWS, codePage);
    }

    /**
     * The rule for this JVM: Windows when its {@code os.name} says so -- the test the product's
     * pre-run checks make -- and the code page from {@link WindowsCodePage#ofThisJvm}.
     *
     * @return the rule
     */
    public static CometPepXmlRepair forThisJvm() {
        return new CometPepXmlRepair(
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
     * @param file the pepXML Comet wrote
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
     * @param document the bytes Comet wrote
     * @return the verdict
     * @throws NullPointerException if an argument is {@code null}
     */
    public Verdict judge(Path file, byte[] document) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(document, "document");
        if (!windows) {
            return NotNeeded.OFF_WINDOWS;
        }
        if (firstInvalidUtf8(document, 0, document.length) == -1) {
            return NotNeeded.ALREADY_UTF8;
        }
        if (!startsWith(document, DECLARATION_BYTES)) {
            return NotNeeded.NOT_DECLARED_UTF8;
        }
        int[][] values = new int[ATTRIBUTES.size()][];
        for (int index = 0; index < values.length; index++) {
            Attribute attribute = ATTRIBUTES.get(index);
            byte[] startTag = ascii("<" + attribute.element() + " ");
            int tags = count(document, startTag);
            if (tags != 1) {
                return refused(
                        file,
                        "it is not UTF-8 throughout, although it says it is, and it holds "
                                + tags
                                + " <"
                                + attribute.element()
                                + "> start tag(s) where the repair needs exactly one, so the paths"
                                + " written in the Windows code page cannot be told from the rest");
            }
            int tag = indexOf(document, startTag, 0, document.length);
            int tagEnd = Math.max(tag, indexOf(document, ascii(">"), tag, document.length));
            int name = indexOf(document, ascii(" " + attribute.name() + "=\""), tag, tagEnd);
            int start = name + attribute.name().length() + 3;
            int end = name == -1 ? -1 : indexOf(document, ascii("\""), start, tagEnd);
            if (end == -1) {
                return refused(
                        file,
                        "its <"
                                + attribute.element()
                                + "> start tag does not carry the "
                                + attribute
                                + " attribute where Comet writes it");
            }
            values[index] = new int[] {start, end, index};
        }
        // Comet writes them in this order; a document that does not is still cut at its values
        Arrays.sort(values, Comparator.comparingInt(value -> value[0]));
        int from = 0;
        for (int[] value : values) {
            int outside = firstInvalidUtf8(document, from, value[0]);
            if (outside != -1) {
                return outsideRefusal(file, document, outside);
            }
            from = value[1];
        }
        int last = firstInvalidUtf8(document, from, document.length);
        if (last != -1) {
            return outsideRefusal(file, document, last);
        }
        Optional<Charset> charset = WindowsCodePage.charset(codePage);
        if (charset.isEmpty()) {
            return refused(
                    file,
                    "its paths are written in this Windows system's code page, which could not be"
                            + " determined ("
                            + WindowsCodePage.PROPERTY
                            + " is "
                            + (codePage == null ? "unset" : "\"" + codePage + "\"")
                            + ")");
        }
        List<RepairedAttribute> repaired = new ArrayList<>();
        byte[][] decoded = new byte[values.length][];
        for (int index = 0; index < values.length; index++) {
            Attribute attribute = ATTRIBUTES.get(values[index][2]);
            byte[] original = Arrays.copyOfRange(document, values[index][0], values[index][1]);
            String text;
            try {
                text = strict(charset.get()).decode(ByteBuffer.wrap(original)).toString();
            } catch (CharacterCodingException undefined) {
                return refused(
                        file,
                        "its "
                                + attribute
                                + " attribute holds bytes that this Windows system's code page ("
                                + codePage()
                                + ", "
                                + charset.get().name()
                                + ") does not define, so the path Comet was given cannot be known");
            }
            decoded[index] = text.getBytes(StandardCharsets.UTF_8);
            if (!Arrays.equals(decoded[index], original)) {
                repaired.add(new RepairedAttribute(attribute, values[index][0], text));
            }
        }
        byte[] copy = splice(document, values, decoded);
        Optional<String> unreadable = unreadable(copy);
        if (unreadable.isPresent()) {
            return refused(
                    file,
                    "with its paths decoded from "
                            + codePage()
                            + " it is still not a pepXML document the product can read ("
                            + unreadable.get()
                            + "); Comet 2026.02.2 writes these paths without escaping, so a"
                            + " character such as & in a folder name is enough");
        }
        return new Repaired(copy, codePage(), charset.get().name(), repaired);
    }

    /** The document with each value's bytes replaced by its decoded UTF-8; nothing else moved. */
    private static byte[] splice(byte[] document, int[][] values, byte[][] decoded) {
        int length = document.length;
        for (int index = 0; index < values.length; index++) {
            length += decoded[index].length - (values[index][1] - values[index][0]);
        }
        byte[] copy = new byte[length];
        int from = 0;
        int to = 0;
        for (int index = 0; index < values.length; index++) {
            int before = values[index][0] - from;
            System.arraycopy(document, from, copy, to, before);
            to += before;
            System.arraycopy(decoded[index], 0, copy, to, decoded[index].length);
            to += decoded[index].length;
            from = values[index][1];
        }
        System.arraycopy(document, from, copy, to, document.length - from);
        return copy;
    }

    /**
     * Why the copy is not a pepXML document the validator's own parser reads to its end, or empty.
     */
    private static Optional<String> unreadable(byte[] copy) {
        XMLInputFactory factory = CometPepXmlValidator.harden(XMLInputFactory.newDefaultFactory());
        try {
            XMLStreamReader reader = factory.createXMLStreamReader(new ByteArrayInputStream(copy));
            String root = null;
            while (reader.hasNext()) {
                int event = reader.next();
                if (event == XMLStreamConstants.DTD) {
                    return Optional.of("it declares a DOCTYPE");
                }
                if (event == XMLStreamConstants.START_ELEMENT && root == null) {
                    root =
                            "{"
                                    + Objects.toString(reader.getNamespaceURI(), "")
                                    + "}"
                                    + reader.getLocalName();
                }
            }
            String wanted = "{" + CometPepXmlValidator.NAMESPACE + "}" + CometPepXmlValidator.ROOT;
            if (!wanted.equals(root)) {
                return Optional.of("its document element is " + root + ", not " + wanted);
            }
            return Optional.empty();
        } catch (XMLStreamException notWellFormed) {
            return Optional.of(notWellFormed.getMessage());
        }
    }

    private static Refused outsideRefusal(Path file, byte[] document, int offset) {
        return refused(
                file,
                "byte "
                        + hex(document[offset])
                        + " at offset "
                        + offset
                        + ", outside its path attributes ("
                        + ATTRIBUTES
                        + "), is not UTF-8, which only those attributes may be repaired from");
    }

    private static Refused refused(Path file, String why) {
        return new Refused(
                "CometGUI cannot use the pepXML file "
                        + file
                        + ": "
                        + why
                        + ". The file is left exactly as Comet wrote it and no repaired copy was"
                        + " written.");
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

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    private static boolean startsWith(byte[] bytes, byte[] prefix) {
        return Arrays.equals(
                bytes, 0, Math.min(bytes.length, prefix.length), prefix, 0, prefix.length);
    }

    private static int count(byte[] bytes, byte[] pattern) {
        int found = 0;
        for (int at = indexOf(bytes, pattern, 0, bytes.length);
                at != -1;
                at = indexOf(bytes, pattern, at + 1, bytes.length)) {
            found++;
        }
        return found;
    }

    /** Where the pattern first lies wholly within {@code [from, to)}, or -1. */
    private static int indexOf(byte[] bytes, byte[] pattern, int from, int to) {
        for (int at = from; at <= to - pattern.length; at++) {
            if (Arrays.equals(bytes, at, at + pattern.length, pattern, 0, pattern.length)) {
                return at;
            }
        }
        return -1;
    }

    private static String hex(byte value) {
        return String.format(Locale.ROOT, "0x%02X", value & 0xFF);
    }

    /**
     * One attribute the repair may decode.
     *
     * @param element the element's local name
     * @param name the attribute's name
     */
    public record Attribute(String element, String name) {

        /**
         * Validates.
         *
         * @throws NullPointerException if a component is {@code null}
         */
        public Attribute {
            Objects.requireNonNull(element, "element");
            Objects.requireNonNull(name, "name");
        }

        /**
         * The attribute as provenance and the messages name it.
         *
         * @return {@code element/@name}
         */
        @Override
        public String toString() {
            return element + "/@" + name;
        }
    }

    /**
     * One attribute whose value the repair changed.
     *
     * @param attribute which attribute
     * @param offset where its value begins in Comet's original
     * @param value the value, decoded
     */
    public record RepairedAttribute(Attribute attribute, int offset, String value) {

        /**
         * Validates.
         *
         * @throws NullPointerException if a component is {@code null}
         */
        public RepairedAttribute {
            Objects.requireNonNull(attribute, "attribute");
            Objects.requireNonNull(value, "value");
        }
    }

    /** What the rule decided about one document. */
    public sealed interface Verdict permits NotNeeded, Repaired, Refused {}

    /**
     * Nothing to repair: the original is used exactly as Comet wrote it, and no copy is written.
     *
     * @param why which of the three reasons, in a few words
     */
    public record NotNeeded(String why) implements Verdict {

        /** Off Windows; nothing was inspected. */
        public static final NotNeeded OFF_WINDOWS =
                new NotNeeded("not Windows, so nothing was inspected");

        /** The document is strict UTF-8 throughout. */
        public static final NotNeeded ALREADY_UTF8 = new NotNeeded("already UTF-8 throughout");

        /** The document does not declare UTF-8 as Comet does. */
        public static final NotNeeded NOT_DECLARED_UTF8 =
                new NotNeeded(
                        "does not begin with " + DECLARATION + ", so it is left to the validator");
    }

    /**
     * The document, repaired: its path attributes decoded from the code page and written back as
     * UTF-8, every other byte the original's.
     *
     * @param copy the repaired document's bytes
     * @param codePage the code page, as it was given
     * @param charset the charset that name stands for
     * @param attributes the attributes whose values changed, in the order they stand in the
     *     document
     */
    public record Repaired(
            byte[] copy, String codePage, String charset, List<RepairedAttribute> attributes)
            implements Verdict {

        /**
         * Validates and copies.
         *
         * @throws NullPointerException if a component is {@code null}
         */
        public Repaired {
            copy = Objects.requireNonNull(copy, "copy").clone();
            Objects.requireNonNull(codePage, "codePage");
            Objects.requireNonNull(charset, "charset");
            attributes = List.copyOf(attributes);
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

        /**
         * The changed attributes' names, as provenance records them.
         *
         * @return for example {@code msms_pipeline_analysis/@summary_xml search_summary/@base_name}
         */
        public String attributeNames() {
            List<String> names = new ArrayList<>();
            for (RepairedAttribute attribute : attributes) {
                names.add(attribute.attribute().toString());
            }
            return String.join(" ", names);
        }
    }

    /**
     * No repair, and the document cannot be used: the plain reason, naming the file.
     *
     * @param reason the sentence
     */
    public record Refused(String reason) implements Verdict {}
}
