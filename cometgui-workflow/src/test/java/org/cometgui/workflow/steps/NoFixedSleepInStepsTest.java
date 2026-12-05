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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * No step and no step test waits a fixed time: a real run is waited on through its handle with a
 * bound that fails, and a running Comet through the line it prints (the engine's rule, applied to
 * this package).
 *
 * <p>What it reads is what was compiled (Phase 16 unit 16b). It once read the sources under the
 * JVM's working directory, so a run of compiled classes from another place -- a snapshot, a
 * sandbox, an IDE's own directory -- judged whatever sources lay there: another tree's, or a live
 * edit made while it ran. It now finds the module from this class's own compiled location ({@code
 * target/test-classes}), walks the package and its subpackages under that module's {@code src}, and
 * requires the sources it read to be exactly the top-level classes compiled into {@code
 * target/classes} and {@code target/test-classes} for the package: a compiled class it read no
 * source for, a source with no compiled class, or no source at all, fails.
 */
class NoFixedSleepInStepsTest {

    static final Pattern SLEEP = Pattern.compile("Thread\\s*\\.\\s*sleep\\s*\\(|\\.sleep\\s*\\(");

    private static final String PACKAGE = "org/cometgui/workflow/steps";

    @Test
    @DisplayName("the scan sees a sleep when there is one")
    void theScanSeesASleep() {
        assertTrue(SLEEP.matcher("        Thread.sleep(100);").find());
        assertTrue(SLEEP.matcher("TimeUnit.SECONDS.sleep(1);").find());
    }

    @Test
    @DisplayName("no source of the steps package or its tests sleeps")
    void noStepSourceSleeps() throws IOException, URISyntaxException {
        Path module = moduleOfThisClass();
        List<Path> sources = new ArrayList<>();
        Set<String> read = new TreeSet<>();
        Set<String> compiled = new TreeSet<>();
        for (String[] pair :
                List.of(
                        new String[] {"src/main/java", "target/classes"},
                        new String[] {"src/test/java", "target/test-classes"})) {
            for (Path source : under(module.resolve(pair[0]).resolve(PACKAGE), ".java")) {
                sources.add(source);
                read.add(pair[1] + " " + name(module.resolve(pair[0]).resolve(PACKAGE), source));
            }
            for (Path type : under(module.resolve(pair[1]).resolve(PACKAGE), ".class")) {
                String name = name(module.resolve(pair[1]).resolve(PACKAGE), type);
                if (!name.contains("$")) {
                    compiled.add(pair[1] + " " + name);
                }
            }
        }
        assertTrue(sources.size() >= 30, () -> "too few sources scanned: " + sources);
        assertEquals(
                compiled,
                read,
                "the sources read under "
                        + module
                        + " are not the top-level classes compiled for the package"
                        + " (left: compiled, right: read)");
        List<String> offenders = new ArrayList<>();
        for (Path source : sources) {
            if (source.endsWith("NoFixedSleepInStepsTest.java")) {
                continue;
            }
            List<String> lines = Files.readAllLines(source, StandardCharsets.UTF_8);
            for (int index = 0; index < lines.size(); index++) {
                if (SLEEP.matcher(lines.get(index)).find()) {
                    offenders.add(source + ":" + (index + 1));
                }
            }
        }
        assertEquals(List.of(), offenders);
    }

    /** The module whose {@code target/test-classes} this class was loaded from; nowhere else. */
    private static Path moduleOfThisClass() throws URISyntaxException {
        Path location =
                Path.of(
                        NoFixedSleepInStepsTest.class
                                .getProtectionDomain()
                                .getCodeSource()
                                .getLocation()
                                .toURI());
        assertTrue(
                location.endsWith(Path.of("target", "test-classes")),
                () ->
                        "this test reads the sources of the classes it was compiled with, and finds"
                                + " them from target/test-classes; it was loaded from "
                                + location);
        Path target = location.getParent();
        Path module = target == null ? null : target.getParent();
        if (module == null) {
            throw new AssertionError("no module directory above " + location);
        }
        return module;
    }

    /** Every regular file under {@code root}, at any depth, whose name ends in {@code suffix}. */
    private static List<Path> under(Path root, String suffix) throws IOException {
        assertTrue(Files.isDirectory(root), () -> root + " is not a directory");
        try (Stream<Path> files = Files.walk(root)) {
            return files.filter(Files::isRegularFile)
                    .filter(file -> file.toString().endsWith(suffix))
                    .sorted()
                    .toList();
        }
    }

    /** The path below the package, without its suffix: {@code sub/Name} for sub/Name.java. */
    private static String name(Path root, Path file) {
        String relative = root.relativize(file).toString().replace('\\', '/');
        return relative.substring(0, relative.lastIndexOf('.'));
    }
}
