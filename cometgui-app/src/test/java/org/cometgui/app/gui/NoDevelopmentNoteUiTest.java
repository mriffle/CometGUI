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

package org.cometgui.app.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Control;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.TitledPane;
import org.cometgui.app.uidriver.FxUiDriver;
import org.cometgui.app.uidriver.RunningApplication;
import org.cometgui.app.uidriver.TestFxUiDriver;
import org.cometgui.domain.build.BuildIdentity;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * No development note reaches a user (agent review AR-04, the owner's answer of 2026-12-05).
 *
 * <p>Until Phase 16 unit 16h every section's header carried a note naming the project phase that
 * built it -- "This section is live: phase 08 (Workflow Engine and Comet Adapter) ...", "This
 * section arrives in phase 03", and, false on the same screen, "the Expert level and the search
 * preset choice are still to come" -- and the Tool Manager's PDV advisory said "phase 16 obtains
 * the definitive answer". A user has no use for the project's history, and a note that is false is
 * worse than none.
 *
 * <p><strong>The assembled application, every section.</strong> The application is the real one
 * over an empty application-data directory of this test's own ({@link
 * ParameterEditorApp#launchOver}): its own Tool Manager over the shipped manifest, so the Tool
 * Manager's rows and their advisories are the ones a user sees on this platform. Each navigation
 * entry is clicked, and -- Comet Parameters showing one level at a time -- each of the editor's
 * three levels too; after each, the whole window is walked and every text a user can see or a
 * screen reader can hear is read: a label's or button's text, a text field's text and prompt, a
 * combo box's prompt, a tooltip, and every node's accessible text and help.
 *
 * <p><strong>Every platform's advisories.</strong> The window shows only this host's builds, so the
 * second test reads every advisory of the shipped {@code manifests/tools.json}, with a scan of its
 * own, and holds each to the same patterns: Percolator 3.09's, shown only on macOS and Windows,
 * named two project phases.
 *
 * <p>The patterns are a phase or unit number ("phase 08", "Phase 00", "unit 16h"), "still to come",
 * "arrives in", "not yet live", "phase 16 obtains" and "by owner direction".
 */
class NoDevelopmentNoteUiTest {

    private static final BuildIdentity BUILD =
            BuildIdentity.of("0.0.0-guitest", "unknown", Instant.parse("2026-12-05T00:00:00Z"));

    /** What a development note looks like. Each is matched without regard to case. */
    private static final List<Pattern> DEVELOPMENT_NOTE =
            List.of(
                    Pattern.compile("\\bphase\\s+\\d{2}\\b", Pattern.CASE_INSENSITIVE),
                    Pattern.compile("\\bunit\\s+\\d+[a-z]?\\b", Pattern.CASE_INSENSITIVE),
                    Pattern.compile("still to come", Pattern.CASE_INSENSITIVE),
                    Pattern.compile("\\barrives in\\b", Pattern.CASE_INSENSITIVE),
                    Pattern.compile("not yet live", Pattern.CASE_INSENSITIVE),
                    Pattern.compile("phase 16 obtains", Pattern.CASE_INSENSITIVE),
                    Pattern.compile("by owner direction", Pattern.CASE_INSENSITIVE));

    /** Every navigation entry, typed out, in display order. */
    private static final List<String> NAVIGATION =
            List.of(
                    "nav-run",
                    "nav-comet-parameters",
                    "nav-percolator",
                    "nav-results",
                    "nav-visualisation",
                    "nav-limelight",
                    "nav-provenance",
                    "nav-console",
                    "nav-tool-manager");

    /** The Comet parameter editor's levels, typed out. */
    private static final List<String> EDITOR_LEVELS =
            List.of("param-mode-essentials", "param-mode-advanced", "param-mode-expert");

    /** The start of PDV's licence advisory, which every platform's Tool Manager shows. */
    private static final String PDV_ADVISORY =
            "PDV's upstream LICENSE file says GPL-3.0 while its pom.xml says Apache-2.0.";

    /** One advisory's text in the manifest; only advisories carry a {@code "text"} member. */
    private static final Pattern ADVISORY_TEXT =
            Pattern.compile("\"text\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

    /** One text read from the window, and where. */
    private record Shown(String where, String text) {}

    @TempDir private static Path scratch;

    private static RunningApplication application;

    private static FxUiDriver driver;

    @BeforeAll
    static void launch() throws IOException {
        Path applicationData = scratch.toRealPath().resolve("application-data");
        application = ParameterEditorApp.launchOver(BUILD, applicationData).application();
        driver = new TestFxUiDriver(application);
        application.awaitToolListRead();
    }

    @AfterAll
    static void stop() {
        if (application != null) {
            application.stop();
        }
    }

    @Test
    @DisplayName(
            "no text a user sees or hears, in any section or editor level, names a project phase"
                    + " or a development state")
    void noSectionShowsADevelopmentNote() {
        List<String> found = new ArrayList<>();
        List<Shown> seen = new ArrayList<>();
        for (String entry : NAVIGATION) {
            driver.clickOn(entry);
            walk("after " + entry, found, seen);
            if ("nav-comet-parameters".equals(entry)) {
                for (String level : EDITOR_LEVELS) {
                    driver.clickOn(level);
                    walk("after " + entry + " and " + level, found, seen);
                }
                driver.clickOn("param-mode-essentials");
            }
        }
        assertTrue(
                seen.size() > 1000,
                () ->
                        "the walk read only "
                                + seen.size()
                                + " texts; a walk that reads nothing"
                                + " finds no note");
        assertTrue(
                seen.stream().anyMatch(shown -> shown.text().contains(PDV_ADVISORY)),
                "the walk reached the Tool Manager's advisories: PDV's licence advisory was read");
        assertTrue(
                seen.stream().anyMatch(shown -> shown.text().equals("Sequence database (FASTA)")),
                "the walk reached the Comet parameter editor's fields");
        assertEquals(List.of(), found, "texts naming a project phase or a development state");
    }

    @Test
    @DisplayName("no advisory of the shipped manifest, for any platform, names a project phase")
    void noAdvisoryOfAnyPlatformNamesAPhase() throws IOException {
        Path fromRoot = Path.of("manifests", "tools.json");
        Path file = Files.isRegularFile(fromRoot) ? fromRoot : Path.of("..").resolve(fromRoot);
        String manifest = Files.readString(file, StandardCharsets.UTF_8);
        Matcher advisories = ADVISORY_TEXT.matcher(manifest);
        List<String> texts = new ArrayList<>();
        while (advisories.find()) {
            texts.add(advisories.group(1));
        }
        assertEquals(
                27,
                texts.size(),
                "the manifest's 27 advisories, one per artefact record that carries each; a scan"
                        + " that reads none finds no note");
        List<String> found = new ArrayList<>();
        for (String text : texts) {
            for (Pattern note : DEVELOPMENT_NOTE) {
                if (note.matcher(text).find()) {
                    found.add("/" + note.pattern() + "/ in: " + text);
                }
            }
        }
        assertEquals(List.of(), found, "advisories naming a project phase or a development state");
    }

    /**
     * Reads every text of the window, on the JavaFX thread, and records each that looks like a
     * development note.
     */
    private static void walk(String when, List<String> found, List<Shown> seen) {
        List<Shown> texts =
                driver.callOnFxThread(
                        () -> {
                            List<Shown> read = new ArrayList<>();
                            Set<Node> visited = Collections.newSetFromMap(new IdentityHashMap<>());
                            read(driver.node("shell-root").getScene().getRoot(), visited, read);
                            return read;
                        });
        seen.addAll(texts);
        for (Shown shown : texts) {
            for (Pattern note : DEVELOPMENT_NOTE) {
                if (note.matcher(shown.text()).find()) {
                    found.add(
                            when
                                    + ", "
                                    + shown.where()
                                    + ": /"
                                    + note.pattern()
                                    + "/ in: "
                                    + shown.text());
                }
            }
        }
    }

    private static void read(Node node, Set<Node> visited, List<Shown> read) {
        if (node == null || !visited.add(node)) {
            return;
        }
        String where = "#" + node.getId() + " (" + node.getClass().getSimpleName() + ")";
        add(read, where, "accessible text", node.getAccessibleText());
        add(read, where, "accessible help", node.getAccessibleHelp());
        if (node instanceof Labeled labeled) {
            add(read, where, "text", labeled.getText());
        }
        if (node instanceof TextInputControl input) {
            add(read, where, "text", input.getText());
            add(read, where, "prompt", input.getPromptText());
        }
        if (node instanceof ComboBoxBase<?> box) {
            add(read, where, "prompt", box.getPromptText());
        }
        if (node instanceof Control control && control.getTooltip() != null) {
            add(read, where, "tooltip", control.getTooltip().getText());
        }
        if (node instanceof ScrollPane scroll) {
            read(scroll.getContent(), visited, read);
        }
        if (node instanceof TitledPane titled) {
            read(titled.getContent(), visited, read);
        }
        if (node instanceof TabPane tabs) {
            for (Tab tab : tabs.getTabs()) {
                add(read, where, "tab", tab.getText());
                read(tab.getContent(), visited, read);
            }
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                read(child, visited, read);
            }
        }
    }

    private static void add(List<Shown> read, String where, String what, String text) {
        if (text != null && !text.isBlank()) {
            read.add(new Shown(where + " " + what, text.strip()));
        }
    }
}
