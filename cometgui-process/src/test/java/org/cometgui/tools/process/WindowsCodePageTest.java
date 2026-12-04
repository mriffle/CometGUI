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

package org.cometgui.tools.process;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.nio.charset.Charset;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** {@link WindowsCodePage}: the one place the guard and Percolator's XML repair read it. */
class WindowsCodePageTest {

    @Test
    @DisplayName("the property is sun.jnu.encoding, and this JVM's value is read from it")
    void thisJvm() {
        assertAll(
                () -> assertEquals("sun.jnu.encoding", WindowsCodePage.PROPERTY),
                () ->
                        assertEquals(
                                System.getProperty("sun.jnu.encoding"),
                                WindowsCodePage.ofThisJvm()),
                () ->
                        assertSame(
                                WindowsCodePage.PROPERTY,
                                NarrowCommandLineGuard.CODE_PAGE_PROPERTY,
                                "the guard reads the same property"));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({"Cp1252, windows-1252", "' Cp1250 ', windows-1250", "UTF-8, UTF-8"})
    @DisplayName("a name this runtime knows stands for its charset")
    void aKnownName(String name, String charset) {
        assertEquals(Optional.of(Charset.forName(charset)), WindowsCodePage.charset(name));
    }

    @ParameterizedTest(name = "[{0}]")
    @ValueSource(strings = {"", "   ", "x-no-such-code-page", "not a name!"})
    @DisplayName("a blank, unknown or malformed name stands for nothing")
    void anUnknownName(String name) {
        assertEquals(Optional.empty(), WindowsCodePage.charset(name));
    }

    @Test
    @DisplayName("an unset name stands for nothing")
    void anUnsetName() {
        assertEquals(Optional.empty(), WindowsCodePage.charset(null));
    }
}
