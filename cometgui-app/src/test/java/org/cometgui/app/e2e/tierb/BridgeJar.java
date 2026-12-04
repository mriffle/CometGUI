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

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.stream.Stream;
import org.cometgui.app.e2e.bridge.BridgeAgent;
import org.cometgui.app.testing.RealSearch;
import org.cometgui.domain.ports.ToolCommand;
import org.cometgui.tools.api.ToolRunOutcome;
import org.cometgui.tools.api.ToolRunner;
import org.cometgui.tools.process.ProcessService;
import org.junit.jupiter.api.Assertions;

/**
 * The bridge's agent jar, built from the test classes this JVM is running by {@code
 * scripts/e2e/build-bridge.sh} -- so a Tier B run always attaches the bridge it was compiled with,
 * never a stale copy.
 *
 * <p>The three JUnit jars the driver's assertions need are found from the classes this JVM loaded
 * them from, not from {@code java.class.path}, which surefire may have reduced to one manifest-only
 * jar. The script runs through the process service, like every process here.
 *
 * <p><strong>Off Linux</strong> (Phase 16 unit 10c) the script cannot run: it is GNU bash 4 and GNU
 * coreutils ({@code declare -A}, {@code stat -c}, a {@code :}-separated class path), and macOS's
 * {@code /bin/bash} is 3.2. There {@link #build(Path)} makes the same jar in Java ({@link
 * #buildInJava(Path, Path, List)}) by the script's own rules -- the same two packages without their
 * test classes, the same three JUnit jars' classes without {@code META-INF} or {@code module-info},
 * the same manifest -- and checks it the same way. {@code BridgeJarTest} holds the two to the same
 * entries and manifest on Linux, where both run.
 */
public final class BridgeJar {

    /** The script, relative to the repository root. */
    static final String SCRIPT = "scripts/e2e/build-bridge.sh";

    private BridgeJar() {}

    /**
     * Builds the jar.
     *
     * @param jar where to write it: absolute, with no whitespace in the path ({@code
     *     JAVA_TOOL_OPTIONS} is split on whitespace)
     * @return the jar
     * @throws IOException if the script cannot be started
     * @throws AssertionError if the script failed or wrote nothing, with its output
     */
    public static Path build(Path jar) throws IOException {
        LaunchedCometGui.requireNoWhitespace(jar, "the bridge jar");
        if (TierBPlatform.current() != TierBPlatform.LINUX) {
            return buildInJava(jar, locationOf(BridgeAgent.class), junitJars());
        }
        return buildWithScript(jar);
    }

    /**
     * The three jars the driver's assertions need, from the classes this JVM loaded.
     *
     * @return junit-jupiter-api, opentest4j and apiguardian-api, in that order
     */
    static List<Path> junitJars() {
        return List.of(
                locationOf(Assertions.class),
                locationOf(named("org.opentest4j.AssertionFailedError")),
                locationOf(named("org.apiguardian.api.API")));
    }

    /**
     * Builds the jar with {@code scripts/e2e/build-bridge.sh} (Linux).
     *
     * @param jar where to write it
     * @return the jar
     * @throws IOException if the script cannot be started
     * @throws AssertionError if the script failed or wrote nothing, with its output
     */
    static Path buildWithScript(Path jar) throws IOException {
        LaunchedCometGui.requireNoWhitespace(jar, "the bridge jar");
        Path root = RealSearch.repositoryRoot();
        String classPath =
                String.join(File.pathSeparator, junitJars().stream().map(Path::toString).toList());
        Path directory = jar.getParent();
        if (directory == null) {
            throw new IllegalArgumentException("the bridge jar needs a directory: " + jar);
        }
        Files.createDirectories(directory);
        ToolRunOutcome outcome =
                new ToolRunner(new ProcessService(Clock.systemUTC()), Duration.ofMinutes(5))
                        .run(
                                new ToolCommand(
                                        List.of(
                                                "/bin/bash",
                                                root.resolve(SCRIPT).toString(),
                                                "--classes",
                                                locationOf(BridgeAgent.class).toString(),
                                                "--class-path",
                                                classPath,
                                                "--out",
                                                jar.toString()),
                                        root,
                                        Map.of("PATH", "/usr/bin:/bin")));
        if (!outcome.exitedZero()
                || !Files.isRegularFile(jar)
                || outcome.standardOutput().stream()
                        .noneMatch(line -> line.startsWith("build-bridge.sh: PASSED"))) {
            throw new AssertionError(
                    SCRIPT + " did not build " + jar + ": " + outcome.joinedOutput());
        }
        return jar;
    }

    /** The packages whose classes the agent carries, from the test classes. */
    static final List<String> PACKAGES =
            List.of("org/cometgui/app/e2e/bridge", "org/cometgui/app/uidriver");

    /** Entries the script requires in the jar. */
    static final List<String> REQUIRED =
            List.of(
                    "org/cometgui/app/e2e/bridge/BridgeAgent.class",
                    "org/cometgui/app/e2e/bridge/BridgeServer.class",
                    "org/cometgui/app/e2e/bridge/BridgeDialogs.class",
                    "org/cometgui/app/e2e/bridge/DialogsTransformer.class",
                    "org/cometgui/app/uidriver/RobotFxUiDriver.class",
                    "org/cometgui/app/uidriver/RunningApplication.class",
                    "org/cometgui/app/uidriver/Await.class",
                    "org/junit/jupiter/api/Assertions.class",
                    "org/opentest4j/AssertionFailedError.class");

    /** The five packages the jar's classes may come from. */
    private static final List<String> ALLOWED =
            List.of(
                    "org/cometgui/app/e2e/bridge/",
                    "org/cometgui/app/uidriver/",
                    "org/junit/jupiter/api/",
                    "org/opentest4j/",
                    "org/apiguardian/");

    /**
     * Builds the jar in Java, by {@code build-bridge.sh}'s rules.
     *
     * @param jar where to write it (replaced if present)
     * @param classes the compiled test classes holding the two packages
     * @param junit the three JUnit jars ({@link #junitJars()})
     * @return the jar
     * @throws IOException if a file cannot be read or written
     * @throws AssertionError if the jar would lack a required class, or carry a test class or a
     *     class from outside its five packages
     */
    static Path buildInJava(Path jar, Path classes, List<Path> junit) throws IOException {
        Path directory = jar.toAbsolutePath().getParent();
        if (directory == null) {
            throw new IllegalArgumentException("the bridge jar needs a directory: " + jar);
        }
        Files.createDirectories(directory);
        Map<String, byte[]> entries = new TreeMap<>();
        for (String pkg : PACKAGES) {
            Path from = classes.resolve(pkg);
            if (!Files.isDirectory(from)) {
                throw new AssertionError(classes + " holds no " + pkg);
            }
            try (Stream<Path> listed = Files.list(from)) {
                for (Path file : listed.sorted().toList()) {
                    String name = String.valueOf(file.getFileName());
                    if (!name.endsWith(".class") || !Files.isRegularFile(file)) {
                        continue;
                    }
                    String base = name.substring(0, name.length() - ".class".length());
                    int dollar = base.indexOf('$');
                    String top = dollar < 0 ? base : base.substring(0, dollar);
                    if (top.endsWith("Test") || "TestFxUiDriver".equals(top)) {
                        continue;
                    }
                    entries.put(pkg + "/" + name, Files.readAllBytes(file));
                }
            }
        }
        for (Path source : junit) {
            try (JarFile from = new JarFile(source.toFile())) {
                for (JarEntry entry : java.util.Collections.list(from.entries())) {
                    String name = entry.getName();
                    if (entry.isDirectory()
                            || name.startsWith("META-INF/")
                            || name.endsWith("module-info.class")) {
                        continue;
                    }
                    try (InputStream in = from.getInputStream(entry)) {
                        entries.put(name, in.readAllBytes());
                    }
                }
            }
        }
        List<String> problems = new ArrayList<>();
        for (String required : REQUIRED) {
            if (!entries.containsKey(required)) {
                problems.add("lacks " + required);
            }
        }
        for (String name : entries.keySet()) {
            if (!name.endsWith(".class")) {
                continue;
            }
            if (name.startsWith("org/testfx/")
                    || name.contains("TestFxUiDriver")
                    || name.matches("org/cometgui/.*Test(\\.class$|\\$.*)")) {
                problems.add("holds the test class " + name);
            }
            if (ALLOWED.stream().noneMatch(name::startsWith)) {
                problems.add("holds " + name + ", outside its five packages");
            }
        }
        if (!problems.isEmpty()) {
            throw new AssertionError("the bridge jar " + jar + " " + problems);
        }
        Manifest manifest = new Manifest();
        Attributes main = manifest.getMainAttributes();
        main.put(Attributes.Name.MANIFEST_VERSION, "1.0");
        main.putValue("Premain-Class", BridgeAgent.class.getName());
        main.putValue("Can-Redefine-Classes", "false");
        main.putValue("Can-Retransform-Classes", "false");
        main.putValue(
                "Implementation-Title",
                "CometGUI end-to-end test bridge -- TEST ONLY, never shipped (R-TEST-06)");
        Files.deleteIfExists(jar);
        try (OutputStream file = Files.newOutputStream(jar);
                JarOutputStream out = new JarOutputStream(file, manifest)) {
            java.util.Set<String> directories = new java.util.TreeSet<>();
            for (String name : entries.keySet()) {
                for (int slash = name.indexOf('/');
                        slash > 0;
                        slash = name.indexOf('/', slash + 1)) {
                    directories.add(name.substring(0, slash + 1));
                }
            }
            for (String name : directories) {
                out.putNextEntry(new JarEntry(name));
                out.closeEntry();
            }
            for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
                out.putNextEntry(new JarEntry(entry.getKey()));
                out.write(entry.getValue());
                out.closeEntry();
            }
        }
        return jar;
    }

    /**
     * A class JUnit's own jars bring, by name: this module declares JUnit, not its two transitive
     * jars, so they are found rather than imported.
     *
     * @param name the class's binary name
     * @return the class
     */
    private static Class<?> named(String name) {
        try {
            return Class.forName(name, false, BridgeJar.class.getClassLoader());
        } catch (ClassNotFoundException missing) {
            throw new AssertionError(
                    name + " is not on the test class path; the bridge jar needs its jar", missing);
        }
    }

    /**
     * Where a class was loaded from: a jar, or a classes directory.
     *
     * @param type the class
     * @return the jar or directory
     */
    static Path locationOf(Class<?> type) {
        try {
            return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (URISyntaxException impossible) {
            throw new IllegalStateException(type + " has no file location", impossible);
        }
    }
}
