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

package org.cometgui.app.uidriver;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import javafx.event.EventTarget;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.robot.Robot;

/**
 * The {@link FxUiDriver} on {@code javafx.scene.robot.Robot} alone: the fallback, kept working
 * rather than kept in reserve.
 *
 * <p>docs/feasibility/gui-automation-spike.rst names this mechanism as the project's fallback and
 * proves it rather than proposing it -- {@code ToolkitFallbackTest} moved the pointer with {@code
 * localToScreen}, clicked, and typed for real under Monocle Headless, with {@code javap} showing
 * zero TestFX references on its code path. The reasoning there applies here: "TestFX 4.0.18 dates
 * from February 2024 and its Monocle shim from the same month; the next JavaFX that breaks it will
 * break it in CI, on a Friday."
 *
 * <p><strong>There is no TestFX on this class's code path.</strong> It imports {@code
 * javafx.scene.robot.Robot}, finds nodes with {@code Scene.lookup} and computes a pointer target
 * from the node's own screen bounds. If TestFX stopped working tomorrow, {@code
 * SectionNavigationUiTest} and {@code KeyboardOnlyNavigationUiTest} would still have a passing
 * parameter, and the phase's first two exit-gate items would still have evidence.
 *
 * <p><strong>Everything happens on the application thread.</strong> {@code Robot} may only be used
 * there. The synthetic events it posts are then processed by the same thread, so each input method
 * ends with a barrier and an assertion on the next line sees the result -- no sleep, no retry.
 */
public final class RobotFxUiDriver extends AbstractFxUiDriver {

    private final Robot robot;

    /**
     * The mouse presses and releases the scene has received, for {@link #clickEvidence} only: how
     * many, and the last of each. Written and read on the application thread alone.
     */
    private final MouseRecord mouse = new MouseRecord();

    /**
     * A driver over a running application, with a robot created on the application thread.
     *
     * <p>It also puts one event filter on the scene that records the mouse presses and releases
     * reaching it, for {@link #clickEvidence} (Phase 16 unit 16d). The filter only reads: it
     * consumes nothing, and no assertion reads what it records.
     *
     * @param application the application to drive
     * @throws NullPointerException if {@code application} is {@code null}
     */
    public RobotFxUiDriver(RunningApplication application) {
        super(Objects.requireNonNull(application, "application"));
        this.robot = callOnFxThread(Robot::new);
        onFxThread(
                () -> {
                    application.scene().addEventFilter(MouseEvent.MOUSE_PRESSED, mouse::pressed);
                    application.scene().addEventFilter(MouseEvent.MOUSE_RELEASED, mouse::released);
                });
    }

    /** What {@link #mouse} holds. Touched on the application thread alone. */
    private static final class MouseRecord {

        private int presses;

        private int releases;

        private String lastPress = "none";

        private String lastRelease = "none";

        void pressed(MouseEvent event) {
            presses++;
            lastPress = describe(event);
        }

        void released(MouseEvent event) {
            releases++;
            lastRelease = describe(event);
        }

        private static String describe(MouseEvent event) {
            EventTarget target = event.getTarget();
            String on =
                    target instanceof Node node && node.getId() != null
                            ? "#" + node.getId()
                            : target.getClass().getSimpleName();
            return String.format(
                    Locale.ROOT, "on %s at %.1f,%.1f", on, event.getScreenX(), event.getScreenY());
        }

        @Override
        public String toString() {
            return "mouse presses received "
                    + presses
                    + " (last "
                    + lastPress
                    + "), releases "
                    + releases
                    + " (last "
                    + lastRelease
                    + ")";
        }
    }

    @Override
    String pointer() {
        Point2D at = robot.getMousePosition();
        return String.format(Locale.ROOT, "%.1f,%.1f", at.getX(), at.getY());
    }

    @Override
    String mouseEvents() {
        return mouse.toString();
    }

    @Override
    Node lookup(String id) {
        return application().scene().lookup("#" + id);
    }

    @Override
    public void clickOn(String id) {
        Node target = node(id);
        onFxThread(
                () -> {
                    reveal(target);
                    Point2D centre = centreOf(target);
                    robot.mouseMove(centre);
                    robot.mouseClick(MouseButton.PRIMARY);
                });
        barrier();
    }

    @Override
    public void press(KeyCode code) {
        onFxThread(() -> robot.keyType(code));
        barrier();
    }

    @Override
    public void type(String text) {
        List<KeyStroke> strokes = new ArrayList<>();
        for (char character : text.toCharArray()) {
            strokes.add(strokeFor(character));
        }
        for (KeyStroke stroke : strokes) {
            onFxThread(
                    () -> {
                        if (stroke.shift()) {
                            robot.keyPress(KeyCode.SHIFT);
                        }
                        robot.keyType(stroke.code());
                        if (stroke.shift()) {
                            robot.keyRelease(KeyCode.SHIFT);
                        }
                    });
        }
        barrier();
    }

    @Override
    public void pressWith(KeyCode modifier, KeyCode code) {
        onFxThread(
                () -> {
                    robot.keyPress(modifier);
                    robot.keyType(code);
                    robot.keyRelease(modifier);
                });
        barrier();
    }

    @Override
    public void tab() {
        press(KeyCode.TAB);
    }

    @Override
    public void shiftTab() {
        onFxThread(
                () -> {
                    robot.keyPress(KeyCode.SHIFT);
                    robot.keyType(KeyCode.TAB);
                    robot.keyRelease(KeyCode.SHIFT);
                });
        barrier();
    }

    @Override
    public String toString() {
        return "JavaFX robot (javafx.scene.robot.Robot, no TestFX)";
    }
}
