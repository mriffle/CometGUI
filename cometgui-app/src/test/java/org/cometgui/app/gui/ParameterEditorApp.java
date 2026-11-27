/*
 * CometGUI -- Comet to Percolator proteomics search workflow with provenance.
 * Copyright (C) 2026 The CometGUI authors.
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
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeoutException;
import java.util.function.UnaryOperator;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.ListCell;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.cometgui.app.bootstrap.CometGuiApplication;
import org.cometgui.app.config.ApplicationServices;
import org.cometgui.app.config.RunWiring;
import org.cometgui.app.testing.RealSearch;
import org.cometgui.app.testing.ScriptedChooser;
import org.cometgui.app.uidriver.FxUiDriver;
import org.cometgui.app.uidriver.RunningApplication;
import org.cometgui.domain.build.BuildIdentity;
import org.cometgui.domain.log.BoundedMessageLog;
import org.cometgui.domain.ports.EnvironmentReader;
import org.cometgui.domain.ports.FileSystemAccess;
import org.cometgui.domain.ports.ProcessRunner;
import org.testfx.api.FxToolkit;

/**
 * The real application with the parameter editor's two test seams filled -- a scripted file chooser
 * and a build this test names -- and the few driving steps the parameter-editor GUI tests share.
 * Every identifier these steps are given is a hand-typed literal in the calling test (P7-5: a GUI
 * test never calls {@code UiIds}).
 *
 * <p>The application is the real one, started through its real {@code start} method by TestFX's
 * toolkit, exactly as {@code ConsoleFloodUiTest} starts it; only the constructor's seams differ.
 */
final class ParameterEditorApp {

    /** The navigation entry of the Comet Parameters section. */
    static final String NAV_COMET_PARAMETERS = "nav-comet-parameters";

    /** The navigation entry of the Run section. */
    static final String NAV_RUN = "nav-run";

    private final ScriptedChooser chooser;

    private final RunningApplication application;

    /** The application object JavaFX would call {@code stop()} on. */
    private final javafx.application.Application instance;

    private ParameterEditorApp(
            ScriptedChooser chooser,
            RunningApplication application,
            javafx.application.Application instance) {
        this.chooser = chooser;
        this.application = application;
        this.instance = instance;
    }

    /**
     * Starts the application with a scripted chooser, a named build, and a file system in which the
     * given paths exist as readable files (every other question goes to the real one).
     *
     * <p><strong>Never over this machine's application-data directory.</strong> The Tool Manager
     * and the default project are the application's own, composed over {@link
     * #unusedApplicationData()}: a path of this test JVM's own that does not exist. A test started
     * here is about the parameter editor of a fresh application, so nothing is installed and --
     * since an application with nothing installed creates nothing -- the directory is never made.
     * Until Phase 16 this composed them over the machine's directory, which under this module's
     * test configuration is {@code $XDG_DATA_HOME/cometgui} inside the font stack under {@code
     * tools/}: whatever was installed there became part of every test started here.
     *
     * @param build the build a saved file's header names
     * @param present the paths to report as readable files
     * @return the running application
     */
    static ParameterEditorApp launch(BuildIdentity build, Path... present) {
        ApplicationServices isolated = servicesOver(unusedApplicationData());
        return launch(
                build,
                isolated.processRunner().orElse(null),
                new BoundedMessageLog(),
                RunWiring.Setup.forThisApplication(isolated),
                present);
    }

    /**
     * An application-data directory no application has ever used: a new name under this module's
     * build directory, not created.
     *
     * @return the path, absolute; nothing is there
     */
    static Path unusedApplicationData() {
        return Path.of("target", "gui-test-application-data", UUID.randomUUID().toString())
                .toAbsolutePath();
    }

    /**
     * This host's composition root with one difference: the application-data directory is the one
     * given, not this machine's.
     *
     * @param applicationData the application-data directory, absolute; it need not exist
     * @return the services
     */
    static ApplicationServices servicesOver(Path applicationData) {
        if (!applicationData.isAbsolute()) {
            throw new IllegalArgumentException(
                    "the application-data directory must be absolute: " + applicationData);
        }
        ApplicationServices real = ApplicationServices.forThisHost();
        return new ApplicationServices(
                real.clock(),
                real.environment(),
                new DataDirectory(real.fileSystem(), applicationData),
                real.runIds(),
                real.glibcVersions(),
                real.processRunner().orElse(null),
                null,
                null);
    }

    /**
     * Starts the application as {@link #launch(BuildIdentity, Path...)} does, with the Run
     * section's seams chosen by the test: the process runner the engine launches through, the
     * console's log, and where the Tool Manager and the project come from.
     *
     * @param build the build a saved file's header names
     * @param processes the process runner; {@code null} for none
     * @param log the console's log
     * @param runSetup the Tool Manager and the project directory
     * @param present the paths to report as readable files
     * @return the running application
     */
    static ParameterEditorApp launch(
            BuildIdentity build,
            ProcessRunner processes,
            BoundedMessageLog log,
            RunWiring.Setup runSetup,
            Path... present) {
        return launch(build, processes, log, runSetup, UnaryOperator.identity(), present);
    }

    /**
     * Starts the application as {@link #launch(BuildIdentity, ProcessRunner, BoundedMessageLog,
     * RunWiring.Setup, Path...)} does, with the environment it reads chosen by the test: the real
     * one, passed through {@code environment}.
     *
     * @param build the build a saved file's header names
     * @param processes the process runner; {@code null} for none
     * @param log the console's log
     * @param runSetup the Tool Manager and the project directory
     * @param environment what the application sees of the real environment
     * @param present the paths to report as readable files
     * @return the running application
     */
    static ParameterEditorApp launch(
            BuildIdentity build,
            ProcessRunner processes,
            BoundedMessageLog log,
            RunWiring.Setup runSetup,
            UnaryOperator<EnvironmentReader> environment,
            Path... present) {
        ScriptedChooser chooser = new ScriptedChooser();
        ApplicationServices real = ApplicationServices.forThisHost();
        ApplicationServices services =
                new ApplicationServices(
                        real.clock(),
                        environment.apply(real.environment()),
                        new PresentFiles(real.fileSystem(), Set.of(present)),
                        real.runIds(),
                        real.glibcVersions(),
                        processes,
                        null,
                        null);
        try {
            Stage primary = FxToolkit.registerPrimaryStage();
            javafx.application.Application started =
                    FxToolkit.setupApplication(
                            () ->
                                    new CometGuiApplication(
                                            services,
                                            log,
                                            () -> build,
                                            owner -> chooser,
                                            runSetup));
            return new ParameterEditorApp(chooser, RunningApplication.showing(primary), started);
        } catch (TimeoutException timedOut) {
            return fail("the application did not start", timedOut);
        }
    }

    /**
     * Starts the application as its own {@code main} composes it -- the real Tool Manager over its
     * own tool cache, the real default project -- with one difference: the application-data
     * directory is the one the test names, not this machine's.
     *
     * <p>{@code CometGuiLauncher.main} reads the machine's application-data directory, which under
     * this module's test configuration is {@code $XDG_DATA_HOME/cometgui}. Whatever is installed or
     * kept there is then part of the test, and an application that finds a Comet there creates and
     * locks its default project in it. A test that is about a fresh application starts it here,
     * over a directory of its own.
     *
     * @param build the build the application names
     * @param applicationData the application-data directory, absolute; it need not exist
     * @return the running application
     */
    static ParameterEditorApp launchOver(BuildIdentity build, Path applicationData) {
        ApplicationServices services = servicesOver(applicationData);
        ScriptedChooser chooser = new ScriptedChooser();
        try {
            Stage primary = FxToolkit.registerPrimaryStage();
            javafx.application.Application started =
                    FxToolkit.setupApplication(
                            () ->
                                    new CometGuiApplication(
                                            services,
                                            new BoundedMessageLog(),
                                            () -> build,
                                            owner -> chooser,
                                            RunWiring.Setup.forThisApplication(services)));
            return new ParameterEditorApp(chooser, RunningApplication.showing(primary), started);
        } catch (TimeoutException timedOut) {
            return fail("the application did not start", timedOut);
        }
    }

    /**
     * The chooser the application asks; a test scripts it before the click that asks.
     *
     * @return the chooser
     */
    ScriptedChooser chooser() {
        return chooser;
    }

    /**
     * The running application.
     *
     * @return the application
     */
    RunningApplication application() {
        return application;
    }

    /** Ends the application. */
    void stop() {
        application.stop();
    }

    /**
     * Ends the application the way JavaFX does when its last window closes: {@code
     * Application.stop()} on the application thread, through TestFX's own clean-up.
     *
     * @throws TimeoutException if the application thread does not answer in time
     */
    void stopApplication() throws TimeoutException {
        FxToolkit.cleanupApplication(instance);
    }

    /**
     * Shows the Comet Parameters section with a click on its navigation entry.
     *
     * @param driver the driver
     */
    static void openEditor(FxUiDriver driver) {
        driver.clickOn(NAV_COMET_PARAMETERS);
        driver.onFxThread(
                () -> {
                    Parent root = driver.node("shell-root").getScene().getRoot();
                    root.applyCss();
                    root.layout();
                });
    }

    /**
     * Types a value into a text control and presses Enter, which commits it.
     *
     * @param driver the driver
     * @param id the text control
     * @param text the value
     */
    static void enter(FxUiDriver driver, String id, String text) {
        driver.typeInto(id, text);
        driver.press(KeyCode.ENTER);
    }

    /**
     * Enters {@link RealSearch#LASTING} in the Essentials view, as a user would: the precursor
     * window 3 amu either side and semi-specific digestion. The Essentials view must be showing.
     * What reaches Comet is held to {@link RealSearch#LASTING} by {@link RealSearch#assertLasting}.
     *
     * @param driver the driver
     */
    static void enterLasting(FxUiDriver driver) {
        enter(
                driver,
                "ess-peptide_mass_tolerance_lower",
                RealSearch.LASTING.get("peptide_mass_tolerance_lower"));
        enter(
                driver,
                "ess-peptide_mass_tolerance_upper",
                RealSearch.LASTING.get("peptide_mass_tolerance_upper"));
        choose(driver, "ess-peptide_mass_units", "amu (daltons)");
        choose(driver, "ess-num_enzyme_termini", "Semi-specific: at least one terminus");
    }

    /**
     * What a combo box shows for its value, through its own converter.
     *
     * @param driver the driver
     * @param id the combo box
     * @return the shown text, empty when nothing is chosen
     */
    static String comboText(FxUiDriver driver, String id) {
        ComboBox<?> box = combo(driver, id);
        return driver.callOnFxThread(() -> shown(box, box.getValue()));
    }

    /**
     * What a combo box offers, through its own converter, in order.
     *
     * @param driver the driver
     * @param id the combo box
     * @return the offered texts
     */
    static List<String> comboItems(FxUiDriver driver, String id) {
        ComboBox<?> box = combo(driver, id);
        return driver.callOnFxThread(
                () -> {
                    List<String> items = new ArrayList<>();
                    for (Object item : box.getItems()) {
                        items.add(shown(box, item));
                    }
                    return items;
                });
    }

    /**
     * Chooses an item of a combo box the way a user does with the keyboard: a click opens it, the
     * arrow keys move to the item, and Enter closes it.
     *
     * @param driver the driver
     * @param id the combo box
     * @param item the item's text, as the combo box shows it
     */
    static void choose(FxUiDriver driver, String id, String item) {
        List<String> items = comboItems(driver, id);
        int target = items.indexOf(item);
        assertTrue(target >= 0, () -> "#" + id + " offers no \"" + item + "\"; it offers " + items);
        driver.clickOn(id);
        for (int i = 0; i <= items.size() && !item.equals(comboText(driver, id)); i++) {
            int current = items.indexOf(comboText(driver, id));
            driver.press(current < target ? KeyCode.DOWN : KeyCode.UP);
        }
        driver.press(KeyCode.ENTER);
        assertEquals(
                item, comboText(driver, id), () -> "#" + id + " after choosing \"" + item + "\"");
    }

    /**
     * Shows an Advanced category's parameters, with a click on its switch if it is hidden.
     *
     * @param driver the driver
     * @param toggleId the category's switch
     */
    static void showCategory(FxUiDriver driver, String toggleId) {
        ToggleButton toggle = (ToggleButton) driver.node(toggleId);
        if (!driver.callOnFxThread(toggle::isSelected)) {
            driver.clickOn(toggleId);
        }
        assertTrue(driver.callOnFxThread(toggle::isSelected), "#" + toggleId + " is shown");
    }

    /**
     * Every control at or under a node, after CSS and layout, depth first.
     *
     * @param driver the driver
     * @param id the node to walk from
     * @return the controls
     */
    static List<Control> controlsUnder(FxUiDriver driver, String id) {
        Node top = driver.node(id);
        return driver.callOnFxThread(
                () -> {
                    top.getScene().getRoot().applyCss();
                    top.getScene().getRoot().layout();
                    List<Control> found = new ArrayList<>();
                    collect(top, found);
                    return found;
                });
    }

    /**
     * Whether a node with an identifier exists anywhere in the scene, shown or not.
     *
     * @param driver the driver
     * @param id the identifier
     * @return {@code true} if the scene has it
     */
    static boolean exists(FxUiDriver driver, String id) {
        Node root = driver.node("shell-root");
        return driver.callOnFxThread(() -> root.lookup("#" + id) != null);
    }

    private static void collect(Node node, List<Control> found) {
        if (node instanceof Control control) {
            found.add(control);
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                collect(child, found);
            }
        }
    }

    private static ComboBox<?> combo(FxUiDriver driver, String id) {
        Node node = driver.node(id);
        if (!(node instanceof ComboBox<?> box)) {
            return fail("#" + id + " is a " + node.getClass().getName() + ", not a combo box");
        }
        return box;
    }

    /**
     * The text of every cell under a node that holds an item, in the order of the items: what a
     * combo box or a list really shows, read from its cells and not through its converter. Called
     * on the JavaFX application thread.
     *
     * @param within the closed combo box (its one cell), or an open list
     * @return the cells' texts
     */
    static List<String> cellTexts(Node within) {
        List<ListCell<?>> cells = new ArrayList<>();
        for (Node node : within.lookupAll(".list-cell")) {
            if (node instanceof ListCell<?> cell && !cell.isEmpty()) {
                cells.add(cell);
            }
        }
        cells.sort(Comparator.comparingInt(ListCell::getIndex));
        List<String> texts = new ArrayList<>();
        for (ListCell<?> cell : cells) {
            texts.add(cell.getText());
        }
        return texts;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static String shown(ComboBox box, Object item) {
        return item == null ? "" : box.getConverter().toString(item);
    }

    /** The real file system, with the application-data directory a test names. */
    private static final class DataDirectory implements FileSystemAccess {

        private final FileSystemAccess real;

        private final Path applicationData;

        DataDirectory(FileSystemAccess real, Path applicationData) {
            this.real = Objects.requireNonNull(real, "real");
            this.applicationData = Objects.requireNonNull(applicationData, "applicationData");
        }

        @Override
        public boolean exists(Path path) {
            return real.exists(path);
        }

        @Override
        public boolean isReadable(Path path) {
            return real.isReadable(path);
        }

        @Override
        public boolean isDirectory(Path path) {
            return real.isDirectory(path);
        }

        @Override
        public void createDirectories(Path path) throws IOException {
            real.createDirectories(path);
        }

        @Override
        public Path applicationDataDirectory() {
            return applicationData;
        }
    }

    /** The real file system, except that some paths exist as readable files. */
    private static final class PresentFiles implements FileSystemAccess {

        private final FileSystemAccess real;

        private final Set<Path> present;

        PresentFiles(FileSystemAccess real, Set<Path> present) {
            this.real = Objects.requireNonNull(real, "real");
            this.present = new HashSet<>(present);
        }

        @Override
        public boolean exists(Path path) {
            return present.contains(path) || real.exists(path);
        }

        @Override
        public boolean isReadable(Path path) {
            return present.contains(path) || real.isReadable(path);
        }

        @Override
        public boolean isDirectory(Path path) {
            return !present.contains(path) && real.isDirectory(path);
        }

        @Override
        public void createDirectories(Path path) throws IOException {
            real.createDirectories(path);
        }

        @Override
        public Path applicationDataDirectory() {
            return real.applicationDataDirectory();
        }
    }
}
