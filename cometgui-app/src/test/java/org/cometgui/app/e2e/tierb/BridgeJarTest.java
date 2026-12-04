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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import org.cometgui.app.e2e.bridge.BridgeAgent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * The bridge jar Tier B builds in Java off Linux ({@link BridgeJar#buildInJava}, Phase 16 unit 10c)
 * is the jar {@code scripts/e2e/build-bridge.sh} builds: the same classes, byte for byte, and the
 * same agent manifest. Run on Linux, where both builders run; Windows and macOS use the Java one
 * only, so this is what holds it to the script's rules.
 */
@EnabledOnOs(
        value = OS.LINUX,
        disabledReason =
                "build-bridge.sh is GNU bash 4 and coreutils; the comparison runs where both run")
class BridgeJarTest {

    @TempDir private Path work;

    @Test
    @DisplayName("the Java-built bridge jar holds exactly the script's classes and agent manifest")
    void theJavaBuildIsTheScriptBuild() throws IOException {
        Path script = BridgeJar.buildWithScript(work.resolve("script").resolve("bridge.jar"));
        Path inJava =
                BridgeJar.buildInJava(
                        work.resolve("java").resolve("bridge.jar"),
                        BridgeJar.locationOf(BridgeAgent.class),
                        BridgeJar.junitJars());
        try (JarFile fromScript = new JarFile(script.toFile());
                JarFile fromJava = new JarFile(inJava.toFile())) {
            List<String> scriptClasses = classes(fromScript);
            List<String> javaClasses = classes(fromJava);
            Attributes scriptMain = fromScript.getManifest().getMainAttributes();
            Attributes javaMain = fromJava.getManifest().getMainAttributes();
            assertAll(
                    "the two bridge jars",
                    () -> assertTrue(scriptClasses.size() > 50, "the script's jar has the classes"),
                    () -> assertEquals(scriptClasses, javaClasses, "the same class entries"),
                    () -> {
                        for (String name : scriptClasses) {
                            assertTrue(
                                    Arrays.equals(
                                            fromScript
                                                    .getInputStream(fromScript.getEntry(name))
                                                    .readAllBytes(),
                                            fromJava.getInputStream(fromJava.getEntry(name))
                                                    .readAllBytes()),
                                    name + ": the same bytes");
                        }
                    },
                    () ->
                            assertEquals(
                                    BridgeAgent.class.getName(),
                                    javaMain.getValue("Premain-Class"),
                                    "Premain-Class"),
                    () -> {
                        for (String attribute :
                                List.of(
                                        "Premain-Class",
                                        "Can-Redefine-Classes",
                                        "Can-Retransform-Classes",
                                        "Implementation-Title")) {
                            assertEquals(
                                    scriptMain.getValue(attribute),
                                    javaMain.getValue(attribute),
                                    attribute);
                        }
                    });
        }
    }

    private static List<String> classes(JarFile jar) {
        return Collections.list(jar.entries()).stream()
                .map(JarEntry::getName)
                .filter(name -> name.endsWith(".class"))
                .sorted()
                .toList();
    }
}
