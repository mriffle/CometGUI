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

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

/**
 * Which processor a thin 64-bit Mach-O executable was built for, read from its own header.
 *
 * <p>The run's Percolator stage knows the selected executable and nothing about the manifest row it
 * came from, so on Apple silicon {@link Rosetta2Requirement#unmetForExecutable} asks the file
 * itself. The facts are Apple's {@code <mach-o/loader.h>}: a 64-bit Mach-O file begins with {@code
 * MH_MAGIC_64} ({@code 0xfeedfacf}) in the file's own, little-endian, byte order, followed by its
 * {@code cputype}: {@code CPU_TYPE_X86_64} ({@code 0x01000007}) or {@code CPU_TYPE_ARM64} ({@code
 * 0x0100000c}). The real Percolator 3.07.1 macOS binary the manifest pins begins {@code cf fa ed fe
 * 07 00 00 01} (read on this project's host, 2026-12-03).
 *
 * <p><strong>Only that.</strong> A universal ("fat") file, a 32-bit or big-endian Mach-O file, an
 * ELF or PE file and anything too short answer empty, and empty is never read as "runs under
 * Rosetta 2": a universal file with an arm64 slice runs natively, and this class makes no claim
 * about one it did not read.
 */
final class MachOExecutable {

    /** {@code MH_MAGIC_64}, as a little-endian file holds it. */
    private static final int MH_MAGIC_64 = 0xfeedfacf;

    /** {@code CPU_TYPE_X86_64}: {@code CPU_TYPE_X86 | CPU_ARCH_ABI64}. */
    private static final int CPU_TYPE_X86_64 = 0x01000007;

    /** {@code CPU_TYPE_ARM64}: {@code CPU_TYPE_ARM | CPU_ARCH_ABI64}. */
    private static final int CPU_TYPE_ARM64 = 0x0100000c;

    /** The magic number and the {@code cputype}, four bytes each. */
    private static final int HEADER_BYTES = 8;

    private MachOExecutable() {}

    /**
     * The macOS platform a thin 64-bit Mach-O executable was built for.
     *
     * @param file the file to read
     * @return {@code macos-x86-64} or {@code macos-aarch64}, or empty when the file is not a thin
     *     64-bit little-endian Mach-O file of either processor
     * @throws IOException if the file cannot be read
     * @throws NullPointerException if {@code file} is {@code null}
     */
    static Optional<HostPlatform> platformOf(Path file) throws IOException {
        Objects.requireNonNull(file, "file");
        byte[] header = new byte[HEADER_BYTES];
        int read;
        try (InputStream in = Files.newInputStream(file)) {
            read = in.readNBytes(header, 0, HEADER_BYTES);
        }
        if (read < HEADER_BYTES || littleEndian(header, 0) != MH_MAGIC_64) {
            return Optional.empty();
        }
        int cpuType = littleEndian(header, 4);
        if (cpuType == CPU_TYPE_X86_64) {
            return Optional.of(
                    new HostPlatform(HostOperatingSystem.MACOS, HostArchitecture.X86_64));
        }
        if (cpuType == CPU_TYPE_ARM64) {
            return Optional.of(
                    new HostPlatform(HostOperatingSystem.MACOS, HostArchitecture.AARCH64));
        }
        return Optional.empty();
    }

    private static int littleEndian(byte[] bytes, int offset) {
        return Byte.toUnsignedInt(bytes[offset])
                | Byte.toUnsignedInt(bytes[offset + 1]) << 8
                | Byte.toUnsignedInt(bytes[offset + 2]) << 16
                | Byte.toUnsignedInt(bytes[offset + 3]) << 24;
    }
}
