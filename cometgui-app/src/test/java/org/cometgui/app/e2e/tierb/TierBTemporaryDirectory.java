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

package org.cometgui.app.e2e.tierb;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.extension.AnnotatedElementContext;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.io.TempDirFactory;

/**
 * The {@code @TempDir} of a Tier B scenario class (Phase 16 unit 10c round 2): made where {@link
 * TierBPlatform#temporaryRoot} says -- on macOS the runner's {@code RUNNER_TEMP}, a directory that
 * is its own real path; elsewhere exactly where JUnit's standard factory makes it ({@code
 * java.io.tmpdir}, prefix {@code junit-}). JUnit deletes it after the class as it deletes its own.
 */
public final class TierBTemporaryDirectory implements TempDirFactory {

    /** JUnit's own prefix, kept. */
    private static final String PREFIX = "junit-";

    /** Made by JUnit. */
    public TierBTemporaryDirectory() {
        // JUnit instantiates the factory reflectively.
    }

    @Override
    public Path createTempDirectory(
            AnnotatedElementContext elementContext, ExtensionContext extensionContext)
            throws IOException {
        Optional<Path> root = TierBPlatform.current().temporaryRoot(System.getenv());
        return root.isPresent()
                ? Files.createTempDirectory(root.get(), PREFIX)
                : Files.createTempDirectory(PREFIX);
    }
}
