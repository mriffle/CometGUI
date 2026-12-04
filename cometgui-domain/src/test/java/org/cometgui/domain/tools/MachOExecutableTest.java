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

package org.cometgui.domain.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The Mach-O header read, over the bytes Apple's {@code <mach-o/loader.h>} defines.
 *
 * <p>The x86-64 header is the one the real Percolator 3.07.1 macOS binary begins with, read on this
 * project's host on 2026-12-03 ({@code od -t x1 -N 16}: {@code cf fa ed fe 07 00 00 01 03 00 00 00
 * 02 00 00 00}); the arm64 one differs only in its {@code cputype}.
 */
class MachOExecutableTest {

    /** The real Percolator 3.07.1 macOS binary's first sixteen bytes. */
    static final byte[] X86_64 = {
        (byte) 0xcf,
        (byte) 0xfa,
        (byte) 0xed,
        (byte) 0xfe,
        0x07,
        0x00,
        0x00,
        0x01,
        0x03,
        0x00,
        0x00,
        0x00,
        0x02,
        0x00,
        0x00,
        0x00
    };

    /** The same header with {@code CPU_TYPE_ARM64} and {@code CPU_SUBTYPE_ARM64_ALL}. */
    static final byte[] ARM64 = {
        (byte) 0xcf,
        (byte) 0xfa,
        (byte) 0xed,
        (byte) 0xfe,
        0x0c,
        0x00,
        0x00,
        0x01,
        0x00,
        0x00,
        0x00,
        0x00,
        0x02,
        0x00,
        0x00,
        0x00
    };

    @TempDir private Path directory;

    private Path file(byte[] bytes) throws IOException {
        return Files.write(Files.createTempFile(directory, "executable", ""), bytes);
    }

    @Test
    @DisplayName("the real 3.07.1 macOS Percolator's header is macos-x86-64")
    void x86HeaderIsMacosX86() throws IOException {
        assertEquals(
                Optional.of(HostPlatform.fromId("macos-x86-64")),
                MachOExecutable.platformOf(file(X86_64)));
    }

    @Test
    @DisplayName("an arm64 header is macos-aarch64")
    void armHeaderIsMacosAarch64() throws IOException {
        assertEquals(
                Optional.of(HostPlatform.fromId("macos-aarch64")),
                MachOExecutable.platformOf(file(ARM64)));
    }

    @Test
    @DisplayName("exactly the eight header bytes are enough")
    void eightBytesAreEnough() throws IOException {
        byte[] eight = new byte[8];
        System.arraycopy(X86_64, 0, eight, 0, 8);
        assertEquals(
                Optional.of(HostPlatform.fromId("macos-x86-64")),
                MachOExecutable.platformOf(file(eight)));
    }

    @Test
    @DisplayName("seven bytes, an ELF file, a universal file and another processor are not claimed")
    void anythingElseIsEmpty() throws IOException {
        byte[] seven = new byte[7];
        System.arraycopy(X86_64, 0, seven, 0, 7);
        byte[] elf = {0x7f, 'E', 'L', 'F', 2, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        byte[] universal = {
            (byte) 0xca, (byte) 0xfe, (byte) 0xba, (byte) 0xbe, 0x00, 0x00, 0x00, 0x02
        };
        byte[] powerPc = X86_64.clone();
        powerPc[4] = 0x12;
        byte[] wrongMagic = X86_64.clone();
        wrongMagic[3] = (byte) 0xff;
        byte[] highByte = X86_64.clone();
        highByte[7] = 0x02;
        for (byte[] bytes : new byte[][] {seven, elf, universal, powerPc, wrongMagic, highByte}) {
            assertEquals(Optional.empty(), MachOExecutable.platformOf(file(bytes)));
        }
        assertEquals(Optional.empty(), MachOExecutable.platformOf(file(new byte[0])));
    }

    @Test
    @DisplayName("every byte of the magic number is read")
    void everyMagicByteMatters() throws IOException {
        for (int index = 0; index < 4; index++) {
            byte[] damaged = X86_64.clone();
            damaged[index] = (byte) (damaged[index] ^ 0x01);
            assertEquals(
                    Optional.empty(), MachOExecutable.platformOf(file(damaged)), "byte " + index);
        }
        for (int index = 4; index < 8; index++) {
            byte[] damaged = ARM64.clone();
            damaged[index] = (byte) (damaged[index] ^ 0x40);
            assertEquals(
                    Optional.empty(), MachOExecutable.platformOf(file(damaged)), "byte " + index);
        }
    }

    @Test
    @DisplayName("a file that is not there is an IOException, not an answer")
    void aMissingFileThrows() {
        assertThrows(
                IOException.class, () -> MachOExecutable.platformOf(directory.resolve("absent")));
    }
}
