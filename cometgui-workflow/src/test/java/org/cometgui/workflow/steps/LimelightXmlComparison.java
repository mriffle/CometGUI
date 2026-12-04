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

package org.cometgui.workflow.steps;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

/**
 * Two Limelight XML files compared element by element, by this test tree's own StAX reader and
 * nothing of the product's (Phase 16 unit 4e): every element in document order, by its path, each
 * attribute by name and value, and each element's text.
 */
final class LimelightXmlComparison {

    private LimelightXmlComparison() {}

    /** One element as read: where it is, its attributes, its text. */
    private record Element(String path, Map<String, String> attributes, String text) {}

    /**
     * What differs between two files: {@code <path>@<attribute>} for an attribute whose value (or
     * presence) differs, {@code <path>#text} for differing text, and {@code element <n>: <path> |
     * <path>} where the elements themselves differ (after which nothing more is compared).
     *
     * @param one a file
     * @param other the other
     * @return the differences, in document order, each named once
     * @throws IOException if either cannot be read or is not well-formed
     */
    static Set<String> differences(Path one, Path other) throws IOException {
        List<Element> first = read(one);
        List<Element> second = read(other);
        Set<String> found = new LinkedHashSet<>();
        int common = Math.min(first.size(), second.size());
        for (int index = 0; index < common; index++) {
            Element a = first.get(index);
            Element b = second.get(index);
            if (!a.path().equals(b.path())) {
                found.add("element " + index + ": " + a.path() + " | " + b.path());
                return found;
            }
            Set<String> names = new TreeSet<>(a.attributes().keySet());
            names.addAll(b.attributes().keySet());
            for (String name : names) {
                if (!Objects.equals(a.attributes().get(name), b.attributes().get(name))) {
                    found.add(a.path() + "@" + name);
                }
            }
            if (!a.text().equals(b.text())) {
                found.add(a.path() + "#text");
            }
        }
        if (first.size() != second.size()) {
            found.add("element count: " + first.size() + " | " + second.size());
        }
        return found;
    }

    /**
     * The elements of a file, counted.
     *
     * @param file the file
     * @return how many elements it holds
     * @throws IOException if it cannot be read
     */
    static int elementCount(Path file) throws IOException {
        return read(file).size();
    }

    /**
     * One attribute of the one element of that name.
     *
     * @param file the file
     * @param element the element's local name, which must occur exactly once
     * @param attribute the attribute's local name
     * @return its value
     * @throws IOException if the file cannot be read
     * @throws IllegalStateException if the element is not there exactly once, or lacks it
     */
    static String attribute(Path file, String element, String attribute) throws IOException {
        List<String> values = new ArrayList<>();
        for (Element read : read(file)) {
            if (read.path().endsWith("/" + element)) {
                values.add(read.attributes().get(attribute));
            }
        }
        if (values.size() != 1 || values.get(0) == null) {
            throw new IllegalStateException(
                    file + " holds " + values + " for " + element + "@" + attribute);
        }
        return values.get(0);
    }

    private static List<Element> read(Path file) throws IOException {
        XMLInputFactory factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        factory.setProperty(XMLInputFactory.IS_COALESCING, true);
        List<Element> elements = new ArrayList<>();
        List<String> path = new ArrayList<>();
        List<StringBuilder> texts = new ArrayList<>();
        List<Integer> open = new ArrayList<>();
        try (InputStream in = Files.newInputStream(file)) {
            XMLStreamReader reader = factory.createXMLStreamReader(in);
            while (reader.hasNext()) {
                int event = reader.next();
                if (event == XMLStreamConstants.START_ELEMENT) {
                    path.add(reader.getLocalName());
                    Map<String, String> attributes = new TreeMap<>();
                    for (int index = 0; index < reader.getAttributeCount(); index++) {
                        attributes.put(
                                reader.getAttributeLocalName(index),
                                reader.getAttributeValue(index));
                    }
                    open.add(elements.size());
                    texts.add(new StringBuilder());
                    elements.add(new Element("/" + String.join("/", path), attributes, ""));
                } else if (event == XMLStreamConstants.CHARACTERS
                        || event == XMLStreamConstants.CDATA) {
                    if (!texts.isEmpty()) {
                        texts.get(texts.size() - 1).append(reader.getText());
                    }
                } else if (event == XMLStreamConstants.END_ELEMENT) {
                    int at = open.remove(open.size() - 1);
                    Element started = elements.get(at);
                    elements.set(
                            at,
                            new Element(
                                    started.path(),
                                    started.attributes(),
                                    texts.remove(texts.size() - 1).toString().strip()));
                    path.remove(path.size() - 1);
                }
            }
            reader.close();
        } catch (XMLStreamException malformed) {
            throw new IOException(file + " is not well-formed XML", malformed);
        }
        return elements;
    }
}
