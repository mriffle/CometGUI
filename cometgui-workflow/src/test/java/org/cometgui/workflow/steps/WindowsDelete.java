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
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Windows' delete, as {@link Files#deleteIfExists} meets it there, on this POSIX host (Phase 16
 * unit 16d): a file whose read-only flag is set is refused with {@link AccessDeniedException} --
 * Win32 {@code DeleteFile} fails with {@code ERROR_ACCESS_DENIED} on a read-only file, and the
 * JDK's Windows provider calls it as it is -- and any other file is deleted. The flag is the one
 * {@link PercolatorSteps#makeReadOnly} sets on this host: no write permission at all. It records
 * every refusal, so a test can say what was refused.
 */
final class WindowsDelete implements PercolatorSteps.Deletion {

    private static final Set<PosixFilePermission> WRITE =
            EnumSet.of(
                    PosixFilePermission.OWNER_WRITE,
                    PosixFilePermission.GROUP_WRITE,
                    PosixFilePermission.OTHERS_WRITE);

    private final List<Path> refused = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void deleteIfExists(Path file) throws IOException {
        if (Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)
                && Collections.disjoint(
                        Files.getPosixFilePermissions(file, LinkOption.NOFOLLOW_LINKS), WRITE)) {
            refused.add(file);
            throw new AccessDeniedException(
                    file.toString(), null, "read-only: Windows' DeleteFile refuses it");
        }
        Files.deleteIfExists(file);
    }

    /**
     * The files refused so far.
     *
     * @return them, in order
     */
    List<Path> refused() {
        return List.copyOf(refused);
    }
}
