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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.animation.AnimationTimer;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.event.EventTarget;
import javafx.scene.Scene;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxToolkit;

/**
 * The robot driver's click is event-ordered (Phase 16 unit 16k, ruling 1 of tier 1's {@code
 * p16b-owner-1206}): after posting a click, {@link RobotFxUiDriver#clickOn} waits until the scene
 * has received that click's release -- at most {@link RobotFxUiDriver#CLICK_RELEASE_BOUND} -- and
 * only then takes its barrier; when the bound runs out the click fails, naming the release never
 * received, and is not made again.
 *
 * <p><strong>The window server, stood in for.</strong> Under Monocle the robot queues its press and
 * release on the application thread ahead of the barrier, so nothing here is late on its own. What
 * macOS's window server does -- deliver the release to the application after the barrier has
 * already run -- is stood in for by an event filter on the <em>window</em>, which sees a mouse
 * event before the scene does: it takes the release out of the dispatch, and either never lets it
 * reach the scene, or hands it on later, by firing a copy at the same target {@link
 * #LATE_BY_PULSES} pulses of the toolkit's own pulse timer afterwards. That lateness is the
 * model's, not a wait: nothing in this class waits on it, and the driver's wait is on the release
 * reaching the scene.
 *
 * <p><strong>What would make each test red.</strong> With the driver's wait taken out (the
 * injection the unit records), {@link #aLateReleaseIsWaitedFor} reads the toggle unselected, as
 * release runs 14 and 15 read {@code #nav-tool-manager}; and with no bound, or a retry, {@link
 * #aReleaseNeverReceivedFailsWithinTheBound} would hang or see a second press.
 */
class ClickReleaseUiTest {

    private static final String TOGGLE = "release-probe";

    /**
     * How many pulses late the stand-in hands the release on: about half a second at the toolkit's
     * sixty pulses a second -- many times what the driver takes to read a selection after its
     * barrier, and a tenth of the driver's bound.
     */
    private static final int LATE_BY_PULSES = 30;

    /**
     * The margin over the bound the never-received click may take to fail: the evidence it reads
     * after the bound, one task on the application thread.
     */
    private static final Duration MARGIN = Duration.ofSeconds(2);

    private static Stage stage;

    private static ToggleButton toggle;

    private RobotFxUiDriver driver;

    private EventHandler<MouseEvent> standIn;

    @BeforeAll
    static void showAToggle() throws TimeoutException {
        stage = FxToolkit.registerPrimaryStage();
        FxToolkit.setupStage(
                shown -> {
                    toggle = new ToggleButton("Probe");
                    toggle.setId(TOGGLE);
                    shown.setScene(new Scene(new VBox(toggle), 300, 200));
                });
        FxToolkit.showStage();
    }

    @BeforeEach
    void aFreshDriverOverAnUnselectedToggle() {
        driver = new RobotFxUiDriver(RunningApplication.showing(stage));
        driver.onFxThread(() -> toggle.setSelected(false));
    }

    @AfterEach
    void takeTheStandInAway() {
        if (standIn != null) {
            EventHandler<MouseEvent> filter = standIn;
            driver.onFxThread(() -> stage.removeEventFilter(MouseEvent.MOUSE_RELEASED, filter));
            standIn = null;
        }
    }

    @Test
    @DisplayName(
            "a click whose release reaches the scene at once selects the toggle, and the evidence"
                    + " says when its release was received")
    void aReleaseReceivedAtOnce() {
        driver.clickOn(TOGGLE);
        String evidence = driver.clickEvidence(TOGGLE);
        assertAll(
                evidence,
                () -> assertTrue(driver.isSelected(TOGGLE), "the click selected the toggle"),
                () ->
                        assertTrue(
                                evidence.matches(
                                        ".*; mouse presses received 1 \\(last on .*\\), releases 1"
                                                + " \\(last on .*\\); the last click's release"
                                                + " received [0-9]+\\.[0-9] ms after it was"
                                                + " posted$"),
                                "one press, one release, and when the release came"));
    }

    @Test
    @DisplayName(
            "a release the stand-in window server hands on half a second late is waited for: the"
                    + " toggle is selected when read at once, after one press and one release")
    void aLateReleaseIsWaitedFor() {
        AtomicInteger held = new AtomicInteger();
        AtomicInteger handedOn = new AtomicInteger();
        standIn =
                release -> {
                    if (held.get() == handedOn.get()) {
                        held.incrementAndGet();
                        release.consume();
                        handOnLater(release.getTarget(), release, handedOn);
                    }
                };
        EventHandler<MouseEvent> filter = standIn;
        driver.onFxThread(() -> stage.addEventFilter(MouseEvent.MOUSE_RELEASED, filter));

        driver.clickOn(TOGGLE);
        boolean selected = driver.isSelected(TOGGLE);
        String evidence = driver.clickEvidence(TOGGLE);
        assertAll(
                evidence,
                () -> assertEquals(1, held.get(), "the stand-in held the click's one release"),
                () -> assertEquals(1, handedOn.get(), "and handed it on before the read"),
                () -> assertTrue(selected, "the toggle, read at once after the click"),
                () ->
                        assertTrue(
                                evidence.contains("mouse presses received 1 (")
                                        && evidence.contains("), releases 1 ("),
                                "one press and one release: the click was made once"));
    }

    @Test
    @DisplayName(
            "a release that never reaches the scene fails the click within the bound, naming the"
                    + " release, with the evidence, and the click is not made again")
    void aReleaseNeverReceivedFailsWithinTheBound() {
        AtomicInteger swallowed = new AtomicInteger();
        standIn =
                release -> {
                    swallowed.incrementAndGet();
                    release.consume();
                };
        EventHandler<MouseEvent> filter = standIn;
        driver.onFxThread(() -> stage.addEventFilter(MouseEvent.MOUSE_RELEASED, filter));

        long started = System.nanoTime();
        AssertionError failed = assertThrows(AssertionError.class, () -> driver.clickOn(TOGGLE));
        Duration took = Duration.ofNanos(System.nanoTime() - started);
        String message = failed.getMessage();
        assertAll(
                message,
                () ->
                        assertTrue(
                                message.startsWith(
                                        "the release of the click on #"
                                                + TOGGLE
                                                + " was not received by the scene within 5 s"
                                                + " [read after the failure: window focused "),
                                "names the release never received, then the evidence"),
                () ->
                        assertTrue(
                                message.matches(
                                        "(?s).*; mouse presses received 1 \\(last on [^()]* at"
                                                + " [-0-9.,]+\\), releases 0 \\(last none\\);"
                                                + " the last click's release not received\\]$"),
                                "one press, no release reached the scene"),
                () -> assertEquals(1, swallowed.get(), "one release was posted: no second click"),
                () ->
                        assertTrue(
                                took.compareTo(RobotFxUiDriver.CLICK_RELEASE_BOUND) >= 0,
                                "it waited the bound before failing: " + took),
                () ->
                        assertTrue(
                                took.compareTo(RobotFxUiDriver.CLICK_RELEASE_BOUND.plus(MARGIN))
                                        < 0,
                                "and failed within the bound and a margin of "
                                        + MARGIN
                                        + ": "
                                        + took),
                () -> assertFalse(driver.isSelected(TOGGLE), "the toggle was not selected"));
        assertEquals(
                Duration.ofSeconds(5), RobotFxUiDriver.CLICK_RELEASE_BOUND, "the ruling's 5 s");
    }

    /**
     * Fires a copy of the held release at its own target {@link #LATE_BY_PULSES} pulses from now,
     * on the application thread, and counts it as handed on once fired -- so that the stand-in's
     * filter, which the copy passes through on its way to the scene, lets it by.
     */
    private static void handOnLater(
            EventTarget target, MouseEvent release, AtomicInteger handedOn) {
        MouseEvent copy = release.copyFor(target, target);
        new AnimationTimer() {
            private int pulses;

            @Override
            public void handle(long now) {
                if (++pulses >= LATE_BY_PULSES) {
                    stop();
                    Event.fireEvent(target, copy);
                    handedOn.incrementAndGet();
                }
            }
        }.start();
    }
}
