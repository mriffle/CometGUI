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

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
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
 *
 * <p><strong>A click is event-ordered</strong> (Phase 16 unit 16k, ruling 1 of tier 1's {@code
 * p16b-owner-1206}). Where the robot's input goes through a window server -- macOS -- the press and
 * release reach the application's event queue whenever that server delivers them, so the barrier
 * alone does not order them before the next read: release runs 14 and 15 read the navigation entry
 * unselected at Tier B's {@code #launch}. So {@link #clickOn}, after posting the click, waits until
 * the scene's own event filter has received the release that click produced, at most {@link
 * #CLICK_RELEASE_BOUND}, and only then takes the barrier. If the bound runs out the click fails,
 * naming the release never received, with the evidence of {@link #clickEvidence}. This orders the
 * harness's own input; it is never a second click and never a wait for the product's response to
 * the click. It applies on every platform: under Monocle the robot queues the release on the
 * application thread ahead of the barrier, so the wait ends as soon as that thread reaches it.
 */
public final class RobotFxUiDriver extends AbstractFxUiDriver {

    /**
     * The longest {@link #clickOn} waits for the scene to receive the release of the click it
     * posted: five seconds, the bound ruling 1 of {@code p16b-owner-1206} sets ("no more than 5
     * s"). It bounds the delivery of the harness's own input event, which takes milliseconds when
     * it happens at all; it is not a wait for anything the application does in response, and when
     * it runs out the click fails rather than being made again.
     */
    static final Duration CLICK_RELEASE_BOUND = Duration.ofSeconds(5);

    private final Robot robot;

    /**
     * The mouse presses and releases the scene has received: how many, and the last of each, for
     * {@link #clickEvidence}; and the release {@link #clickOn} is waiting for. Written and read on
     * the application thread alone, except the latch, which the clicking thread awaits.
     */
    private final MouseRecord mouse = new MouseRecord();

    /**
     * A driver over a running application, with a robot created on the application thread.
     *
     * <p>It also puts one event filter on the scene that records the mouse presses and releases
     * reaching it, for {@link #clickEvidence} (Phase 16 unit 16d) and for the release a click waits
     * for (unit 16k). The filter only reads: it consumes nothing.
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

        /** Counted down by the first release received after a click was posted; else null. */
        private CountDownLatch awaited;

        /** The release count when the click now awaited was posted. */
        private int releasesBeforeClick;

        /** When the click now awaited was posted, by {@link System#nanoTime}. */
        private long clickPosted;

        private String lastWait = "no click has waited for its release";

        /**
         * Called just before the robot posts a click: from now on the next release the scene
         * receives -- one more than it has received so far -- is that click's.
         *
         * @return the latch that release counts down
         */
        CountDownLatch expectRelease() {
            releasesBeforeClick = releases;
            clickPosted = System.nanoTime();
            awaited = new CountDownLatch(1);
            lastWait = "the last click's release not received";
            return awaited;
        }

        void pressed(MouseEvent event) {
            presses++;
            lastPress = describe(event);
        }

        void released(MouseEvent event) {
            releases++;
            lastRelease = describe(event);
            if (awaited != null && releases > releasesBeforeClick) {
                lastWait =
                        String.format(
                                Locale.ROOT,
                                "the last click's release received %.1f ms after it was posted",
                                (System.nanoTime() - clickPosted) / 1e6);
                awaited.countDown();
                awaited = null;
            }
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
                    + "); "
                    + lastWait;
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

    /**
     * Clicks the node: aims and posts the click on the application thread, waits until the scene
     * has received that click's release (at most {@link #CLICK_RELEASE_BOUND}), then takes the
     * barrier, so that a read on the next line sees what the click did.
     *
     * @throws AssertionError if the node does not exist or is not on screen, or if the scene did
     *     not receive the click's release within the bound -- the message names that release and
     *     carries {@link #clickEvidence}; the click is not made again
     */
    @Override
    public void clickOn(String id) {
        Node target = node(id);
        CountDownLatch released =
                callOnFxThread(
                        () -> {
                            reveal(target);
                            Point2D centre = centreOf(target);
                            robot.mouseMove(centre);
                            CountDownLatch release = mouse.expectRelease();
                            robot.mouseClick(MouseButton.PRIMARY);
                            return release;
                        });
        awaitRelease(id, released);
        barrier();
    }

    /**
     * Waits, at most {@link #CLICK_RELEASE_BOUND}, for the scene to receive the release of the
     * click on {@code id}; nothing is posted or clicked here.
     */
    private void awaitRelease(String id, CountDownLatch released) {
        boolean received;
        try {
            received = released.await(CLICK_RELEASE_BOUND.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "interrupted waiting for the release of the click on #" + id, interrupted);
        }
        if (!received) {
            throw new AssertionError(
                    "the release of the click on #"
                            + id
                            + " was not received by the scene within "
                            + CLICK_RELEASE_BOUND.toSeconds()
                            + " s [read after the failure: "
                            + clickEvidence(id)
                            + "]");
        }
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
