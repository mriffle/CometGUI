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

package org.cometgui.workflow.testing;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/**
 * The pins of Phase 00's outputs, through the one normalizer: {@code cometgui-tools}' {@code
 * org.cometgui.tools.testing.Phase00Normalizer}, compiled from its single source file at test time
 * (as {@code PdvMzTabsFidelityTest} compiles the fidelity suite) and called as it is. This class
 * normalizes nothing itself, so there is no second normalizer; for the fourteen files that
 * normalizer names the digest leaves out only the run's date and the checkout root, and for every
 * other file it is the exact SHA-256.
 */
public final class Phase00Pins {

    /** The normalizer's one source file, relative to the checkout root. */
    static final String SOURCE =
            "cometgui-tools/src/test/java/org/cometgui/tools/testing/Phase00Normalizer.java";

    private static final String CLASS = "org.cometgui.tools.testing.Phase00Normalizer";

    private static Class<?> normalizer;

    private Phase00Pins() {}

    /**
     * The digest a pin of this file holds.
     *
     * @param checkoutRoot the checkout root
     * @param relative the file's path relative to it
     * @return the normalized SHA-256 for the fourteen, the exact SHA-256 for any other file
     * @throws IOException if the file cannot be read
     */
    public static String pinDigest(Path checkoutRoot, String relative) throws IOException {
        return (String)
                call(
                        checkoutRoot,
                        "pinDigest",
                        new Class<?>[] {Path.class, String.class},
                        checkoutRoot,
                        relative);
    }

    /**
     * How a failing pin names the digest it compared.
     *
     * @param checkoutRoot the checkout root
     * @param relative the file's path relative to it
     * @return "SHA-256", or what the normalized one leaves out
     * @throws IOException if the normalizer cannot be compiled
     */
    public static String digestName(Path checkoutRoot, String relative) throws IOException {
        return (String) call(checkoutRoot, "digestName", new Class<?>[] {String.class}, relative);
    }

    private static Object call(Path root, String name, Class<?>[] types, Object... arguments)
            throws IOException {
        try {
            return normalizer(root).getMethod(name, types).invoke(null, arguments);
        } catch (InvocationTargetException thrown) {
            if (thrown.getCause() instanceof IOException io) {
                throw io;
            }
            throw new AssertionError(thrown.getCause());
        } catch (ReflectiveOperationException impossible) {
            throw new AssertionError(impossible);
        }
    }

    private static synchronized Class<?> normalizer(Path root) throws IOException {
        if (normalizer == null) {
            Path source = root.resolve(SOURCE);
            if (!Files.isRegularFile(source)) {
                throw new AssertionError(source + " is the one normalizer, and is missing");
            }
            Path target = Files.createDirectories(Path.of("target").toAbsolutePath());
            Path classes = Files.createTempDirectory(target, "phase00-normalizer-");
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) {
                throw new AssertionError("the test JVM is not a JDK; it cannot compile " + source);
            }
            ByteArrayOutputStream errors = new ByteArrayOutputStream();
            int exit =
                    compiler.run(
                            null,
                            errors,
                            errors,
                            "-proc:none",
                            "-d",
                            classes.toString(),
                            source.toString());
            if (exit != 0) {
                throw new AssertionError(
                        "javac refused " + source + ": " + errors.toString(StandardCharsets.UTF_8));
            }
            URLClassLoader loader =
                    new URLClassLoader(
                            new URL[] {classes.toUri().toURL()},
                            Phase00Pins.class.getClassLoader());
            try {
                normalizer = loader.loadClass(CLASS);
            } catch (ClassNotFoundException impossible) {
                throw new AssertionError(impossible);
            }
        }
        return normalizer;
    }
}
