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

package org.cometgui.ui.viewmodel;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.cometgui.domain.tools.InstallHandle;
import org.cometgui.domain.tools.InstallPhase;
import org.cometgui.domain.tools.InstallProgress;
import org.cometgui.domain.tools.NoManagedBuild;
import org.cometgui.domain.tools.ToolInstallState;
import org.cometgui.domain.tools.ToolManager;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolRegistrationException;
import org.cometgui.ui.viewmodel.params.FileChooserPort;

/**
 * The Tool Manager: every tool build this machine may be shown, and the two actions a user has.
 *
 * <h2>The port's answer is the whole answer</h2>
 *
 * <p>{@link ToolManager#offers()} decides which builds exist, which are offered here and in what
 * order. This class maps that list to rows one for one -- it does not filter it, re-order it or
 * re-derive it. That is not fastidiousness: the ordering and the selection rules live in one place
 * on purpose, and the one time this project duplicated them it showed a 99 MB download twice and
 * labelled the second copy as running under Rosetta 2, which is a false statement about a Java
 * program.
 *
 * <h2>Why a row's key carries an ordinal</h2>
 *
 * <p><strong>Two offers can legitimately share a tool and a version.</strong> A release published
 * as a native and a translated build for one host is two offers, and a binary the user registers
 * may report a version the manifest also names, so a key built from the tool and the version alone
 * would name two rows with one string -- and {@code Scene.lookup} returns whichever node it reaches
 * first, which is how a test comes to assert against the wrong control. The key is therefore the
 * tool, the version with its dots written as underscores (a dot in an identifier is read as a style
 * class), and a 1-based ordinal within the offers that share both. No platform this project can
 * execute today produces a second ordinal, which is precisely why it is written down rather than
 * discovered on the first one that does.
 *
 * <h2>Nothing is read until someone asks</h2>
 *
 * <p>A new Tool Manager holds no rows: {@link #refresh()} is what reads the port, and it is called
 * by the composition root and by the view rather than by the constructor. {@code offers()} verifies
 * every installed entry against its recorded checksums, so "what is on screen" stays a thing
 * someone decided rather than a thing that happened while a window was being built.
 *
 * <h2>The two threads, and the seam between them</h2>
 *
 * <p>An install runs on its own thread and reports progress from it. This class takes the executor
 * that puts work back on the interface thread as a constructor argument -- an {@link Executor}, not
 * a toolkit call -- so the marshalling is the view's decision, this package stays testable with no
 * toolkit started, and a test can pass {@code Runnable::run} and get a deterministic sequence.
 *
 * <p>Everything else is called on the interface thread: {@link #refresh()}, {@link #install} and
 * {@link #cancel} all touch the observable row list, which is the toolkit's to read while it
 * paints.
 *
 * <p><strong>Reading the port is not done on the interface thread.</strong> {@link
 * ToolManager#offers()} checks that every installed build still starts on this host, which means
 * starting it -- for the Limelight converter, a second Java virtual machine running {@code java
 * -jar ... --version} -- so a refresh that read the port where it was called would stall the window
 * for as long as those processes take, every time the rows are read again. {@link #refresh()}
 * therefore reads the port on the {@code background} executor and applies the answer on the {@code
 * uiThread} one, and a refresh asked for while another is still reading supersedes it: only the
 * newest answer is applied, so an older read that happens to finish last cannot put a stale list
 * back on screen.
 *
 * <p><strong>What the executor is in the running application, and what it is in tests.</strong> The
 * composition root passes the toolkit's own "run this later on the interface thread" call, and an
 * install's reports arrive on one of the installer's own background threads -- named {@code
 * cometgui-install-N}. Without that hop this class would write a property and rebuild a list that a
 * live scene is watching, from another thread; the toolkit does not refuse that, it leaves it
 * undefined, which is a worse failure than an exception because nothing reports it. A caller
 * passing {@code Runnable::run} is therefore asking for reports to be applied on whatever thread
 * raised them. Every test in this package does exactly that, on purpose, because it makes the
 * sequences deterministic -- but it is a <em>test convention and not the production shape</em>,
 * which is why the hop is graded on its own, with a real background thread and a live scene, by
 * {@code org.cometgui.ui.controls.ProgressReachesTheInterfaceThreadTest}.
 */
public final class ToolManagerViewModel {

    /** The summary shown before {@link #refresh()} has read the port. */
    public static final String NOT_READ_YET = "The tool list has not been read yet.";

    /**
     * The manager this view-model shows, or {@code null} where this host has none.
     *
     * <p>Null rather than a do-nothing implementation. A {@link ToolManager} that answered with an
     * empty list would be a fiction the rest of the application could not tell from a machine on
     * which upstream publishes nothing, and this project has already decided once that a no-op
     * implementation of a seam is worse than an absent one.
     */
    private final ToolManager tools;

    /** Why there is no manager, present exactly when {@link #tools} is {@code null}. */
    private final String unavailableReason;

    /** How work gets back onto the interface thread from an install thread. */
    private final Executor uiThread;

    /**
     * Where the port is read and a local-binary registration runs, because both start processes and
     * can take seconds.
     */
    private final Executor background;

    /**
     * The newest refresh asked for. A read whose number is not this one when its answer reaches the
     * interface thread was superseded, and its answer is dropped. Atomic because {@link #refresh()}
     * may be asked for from whichever thread a caller's callback runs on.
     */
    private final AtomicLong refreshes = new AtomicLong();

    /** How the user picks the binary to register; {@code null} exactly when {@link #tools} is. */
    private final FileChooserPort chooser;

    /**
     * Where a failed install's reason is written down: the application's log, in the running
     * application. Given one line per failed install this view-model started.
     */
    private final Consumer<String> installLog;

    /**
     * The keys of rows whose install this view-model saw end {@link InstallPhase#FAILED} and whose
     * reason has not been written to {@link #installLog} yet. Read and written on the interface
     * thread only.
     */
    private final Set<String> failuresToLog = new HashSet<>();

    private final ObservableList<NoManagedBuildViewModel> noManagedBuild =
            FXCollections.observableArrayList();

    private final ObservableList<ToolRowViewModel> rows = FXCollections.observableArrayList();

    private final ReadOnlyStringWrapper summary =
            new ReadOnlyStringWrapper(this, "summary", NOT_READ_YET);

    /**
     * A Tool Manager over the port.
     *
     * @param tools the manager the application composed for this host
     * @param uiThread how a progress report gets back onto the interface thread; the composition
     *     root passes the toolkit's own "run this later on the interface thread" call, and a test
     *     passes {@code Runnable::run} for a deterministic sequence -- which applies reports on
     *     whatever thread raised them, so anything with a live scene in front of it must pass the
     *     real one
     * @param background where the port is read and a local-binary registration runs; both start
     *     processes, so it must not be the interface thread in production, and a test passes {@code
     *     Runnable::run}
     * @param chooser how the user picks a binary of their own to register
     * @throws NullPointerException if any argument is {@code null}
     */
    public ToolManagerViewModel(
            ToolManager tools, Executor uiThread, Executor background, FileChooserPort chooser) {
        this(tools, uiThread, background, chooser, line -> {});
    }

    /**
     * A Tool Manager over the port that writes each failed install's reason to a log.
     *
     * <p>A failed install is written down once, when the rows read after its terminal report show
     * it {@link ToolInstallState#FAILED}: the line names the build and carries {@link
     * ToolRowViewModel#failureText()} -- the step that failed and the cause's own words, through
     * the project's one redactor -- so the log and the row say the same thing. Only installs this
     * view-model started are written; a cancelled or finished one is not.
     *
     * @param tools the manager the application composed for this host
     * @param uiThread how a progress report gets back onto the interface thread
     * @param background where the port is read and a local-binary registration runs
     * @param chooser how the user picks a binary of their own to register
     * @param installLog where a failed install's reason is written, called on the interface thread;
     *     the composition root passes the console's message log
     * @throws NullPointerException if any argument is {@code null}
     */
    public ToolManagerViewModel(
            ToolManager tools,
            Executor uiThread,
            Executor background,
            FileChooserPort chooser,
            Consumer<String> installLog) {
        this.tools = Objects.requireNonNull(tools, "tools");
        this.unavailableReason = null;
        this.uiThread = Objects.requireNonNull(uiThread, "uiThread");
        this.background = Objects.requireNonNull(background, "background");
        this.chooser = Objects.requireNonNull(chooser, "chooser");
        this.installLog = Objects.requireNonNull(installLog, "installLog");
    }

    private ToolManagerViewModel(String unavailableReason, Executor uiThread) {
        this.tools = null;
        this.unavailableReason = Objects.requireNonNull(unavailableReason, "unavailableReason");
        if (unavailableReason.isBlank()) {
            throw new IllegalArgumentException(
                    "a Tool Manager that is not available on this host has to say why: a blank"
                            + " reason leaves the section empty with no explanation");
        }
        this.uiThread = Objects.requireNonNull(uiThread, "uiThread");
        this.background = uiThread;
        this.chooser = null;
        this.installLog = line -> {};
    }

    /**
     * A Tool Manager for a host the application could not compose one for.
     *
     * <p>The reason comes from the composition root, which is the only part of the application that
     * knows whether the platform is one the product supports, whether the artefact manifest could
     * be read, and whether this runtime can start the second virtual machine a JAR's identity probe
     * needs. The section then says that sentence instead of listing nothing and explaining nothing.
     *
     * @param reason what to tell the user, in a sentence
     * @param uiThread how work gets back onto the interface thread
     * @return the view-model, which holds no rows and offers no action
     * @throws NullPointerException if either argument is {@code null}
     * @throws IllegalArgumentException if {@code reason} is blank
     */
    public static ToolManagerViewModel unavailable(String reason, Executor uiThread) {
        return new ToolManagerViewModel(reason, uiThread);
    }

    /**
     * Whether this host has a Tool Manager at all.
     *
     * @return {@code true} when the application composed one
     */
    public boolean isAvailable() {
        return tools != null;
    }

    /**
     * Why this host has no Tool Manager.
     *
     * @return the reason, or empty when there is one
     */
    public Optional<String> unavailableReason() {
        return Optional.ofNullable(unavailableReason);
    }

    /**
     * The rows, in the order the port offered them.
     *
     * <p><strong>A caller that listens to this list must keep the returned wrapper.</strong> A new
     * unmodifiable view is built on each call and it observes the list behind it <em>weakly</em>,
     * so a listener registered on a wrapper nobody kept stops firing at the next garbage collection
     * -- intermittently, and only under memory pressure, which is the worst way to find a bug.
     * {@code StageStepper} learnt this from {@code stageStates()} and holds its wrapper in a field;
     * {@code ToolManagerPane} does the same. The wrapper is built per call rather than held here
     * because a field handed straight out is a composition root publishing its own mutable state,
     * which is what SpotBugs reports as {@code EI_EXPOSE_REP}.
     *
     * @return an unmodifiable observable view of the rows, empty until {@link #refresh()} has run
     */
    public ObservableList<ToolRowViewModel> rows() {
        return FXCollections.unmodifiableObservableList(rows);
    }

    /**
     * The tools of which no managed build exists for this computer, each said plainly, in the
     * port's order ({@code D-011}).
     *
     * <p>The same caution as {@link #rows()}: a caller that listens must keep the returned wrapper.
     *
     * @return an unmodifiable observable view, empty until {@link #refresh()} has run and empty on
     *     every host where every tool has a managed build
     */
    public ObservableList<NoManagedBuildViewModel> noManagedBuild() {
        return FXCollections.unmodifiableObservableList(noManagedBuild);
    }

    /**
     * What the list below the heading holds, in one line.
     *
     * @return the read-only property, never holding {@code null}
     */
    public ReadOnlyStringProperty summaryProperty() {
        return summary.getReadOnlyProperty();
    }

    /**
     * The summary's current value.
     *
     * @return the summary line
     */
    public String summary() {
        return summary.get();
    }

    /**
     * Reads the port and puts the rows in step with it.
     *
     * <p>Returns at once. The port is read on the background executor -- reading it starts each
     * installed tool to check that it still runs here, which must never happen on the interface
     * thread -- and the answer is applied on the interface thread. Only the newest refresh's answer
     * is applied; an older one still reading when a newer one is asked for is dropped when it
     * arrives.
     *
     * <p>A row whose key is still offered keeps its identity, its running install and its last
     * progress report; only the offer it shows is replaced. That is what lets a view watch one row
     * rather than be rebuilt every time a state moves, and it is why an install started from a row
     * can still be cancelled from that row after the state has changed to installing.
     *
     * <p>If the port cannot be read, the rows are left as they were and the summary says why.
     */
    public void refresh() {
        if (tools == null) {
            rows.clear();
            noManagedBuild.clear();
            summary.set(unavailableReason);
            return;
        }
        long mine = refreshes.incrementAndGet();
        background.execute(
                () -> {
                    List<ToolOffer> offers;
                    List<NoManagedBuild> missing;
                    try {
                        offers = tools.offers();
                        missing = tools.noManagedBuild();
                    } catch (RuntimeException failed) {
                        String said = "The tool list could not be read: " + failed;
                        uiThread.execute(() -> unreadable(mine, said));
                        return;
                    }
                    List<ToolOffer> read = offers;
                    List<NoManagedBuild> gaps = missing;
                    uiThread.execute(() -> apply(mine, read, gaps));
                });
    }

    /**
     * Puts one read of the port on screen, on the interface thread, unless a newer read was asked
     * for after it.
     *
     * @param answered the number of the refresh that read it
     * @param offers what the port offered
     * @param missing the tools with no managed build here
     */
    private void apply(long answered, List<ToolOffer> offers, List<NoManagedBuild> missing) {
        if (answered != refreshes.get()) {
            return;
        }
        refreshNoManagedBuild(missing);
        Map<String, ToolRowViewModel> existing = new LinkedHashMap<>();
        for (ToolRowViewModel row : rows) {
            existing.put(row.key(), row);
        }
        Map<String, Integer> seen = new LinkedHashMap<>();
        List<ToolRowViewModel> next = new ArrayList<>();
        for (ToolOffer offer : offers) {
            String key = keyFor(offer, seen);
            ToolRowViewModel row = existing.get(key);
            if (row == null) {
                row = new ToolRowViewModel(key, offer);
            } else {
                row.update(offer);
            }
            logFailure(row);
            next.add(row);
        }
        rows.setAll(next);
        summary.set(summaryFor(next.size()));
    }

    /**
     * Says the port could not be read, on the interface thread, unless a newer read was asked for.
     *
     * @param answered the number of the refresh that failed
     * @param said the sentence to show
     */
    private void unreadable(long answered, String said) {
        if (answered != refreshes.get()) {
            return;
        }
        summary.set(said);
    }

    /**
     * Starts installing the build a row is showing.
     *
     * <p>Returns as soon as the install is under way, which is the port's own promise. The rows are
     * read again at once (off the interface thread, as every {@link #refresh()} is), because the
     * manager reports the build as installing from the moment this call returns, and again when the
     * install reaches a terminal phase -- and at no point in between, because reading the rows
     * verifies every installed entry against its recorded checksums and doing that once per
     * transferred chunk would freeze the interface it is supposed to be updating.
     *
     * @param row the row to install
     * @throws NullPointerException if {@code row} is {@code null}
     * @throws IllegalStateException if this host has no Tool Manager
     * @throws IllegalArgumentException if {@code row} is not one of this view-model's rows, or if
     *     the port names no installable offer for it
     */
    public void install(ToolRowViewModel row) {
        Objects.requireNonNull(row, "row");
        requireAvailable();
        requireOwnRow(row);
        ToolOffer offer = row.offer();
        InstallHandle handle =
                tools.install(
                        offer.tool(),
                        offer.version(),
                        progress -> uiThread.execute(() -> onProgress(row, progress)));
        row.installStarted(handle);
        refresh();
    }

    /**
     * Registers a binary of the user's own for a tool with no managed build here: asks the chooser
     * for the file (on this thread, as a modal chooser is), then registers it through the port on
     * the background executor and reads the rows again on the interface thread.
     *
     * @param gap the tool's entry in {@link #noManagedBuild()}
     * @return {@code true} if a registration started; {@code false} if none can (the product does
     *     not register this tool, or one is already running) or no file was chosen
     * @throws NullPointerException if {@code gap} is {@code null}
     * @throws IllegalStateException if this host has no Tool Manager
     * @throws IllegalArgumentException if {@code gap} is not one of this view-model's entries
     */
    public boolean register(NoManagedBuildViewModel gap) {
        Objects.requireNonNull(gap, "gap");
        requireAvailable();
        requireOwnGap(gap);
        if (!gap.canRegister()) {
            return false;
        }
        Optional<Path> chosen = chooser.chooseFile(gap.chooserText());
        if (chosen.isEmpty()) {
            gap.said("No file was chosen, so nothing was registered.");
            return false;
        }
        Path executable = chosen.get().toAbsolutePath();
        ToolName tool = gap.tool();
        String name = NoManagedBuildViewModel.toolWords(tool);
        gap.started(
                "Registering "
                        + executable
                        + ": CometGUI is running it to read its version and check what it can do.");
        background.execute(
                () -> {
                    String outcome;
                    try {
                        ToolOffer offer = tools.registerLocalBinary(tool, executable);
                        outcome =
                                "Registered "
                                        + name
                                        + " "
                                        + offer.version().text()
                                        + " from "
                                        + executable
                                        + ". It is listed below as your own binary.";
                    } catch (ToolRegistrationException refused) {
                        outcome = name + " was not registered: " + refused.getMessage();
                    } catch (RuntimeException failed) {
                        outcome = name + " could not be registered: " + failed;
                    }
                    String said = outcome;
                    uiThread.execute(
                            () -> {
                                gap.finished(said);
                                refresh();
                            });
                });
        return true;
    }

    /**
     * Asks the install a row started to stop.
     *
     * @param row the row whose install should stop
     * @throws NullPointerException if {@code row} is {@code null}
     * @throws IllegalArgumentException if {@code row} is not one of this view-model's rows
     */
    public void cancel(ToolRowViewModel row) {
        Objects.requireNonNull(row, "row");
        requireOwnRow(row);
        row.cancelInstall();
    }

    /**
     * What a list of this many builds is described as.
     *
     * @param builds how many rows there are, zero or more
     * @return the sentence
     * @throws IllegalArgumentException if {@code builds} is negative, naming the value
     */
    public static String summaryFor(int builds) {
        if (builds < 0) {
            throw new IllegalArgumentException(
                    "a tool build count cannot be negative, but was: " + builds);
        }
        if (builds == 0) {
            return "No tool builds on this host.";
        }
        if (builds == 1) {
            return "1 tool build on this host.";
        }
        return builds + " tool builds on this host.";
    }

    /**
     * The key for one offer, given how many offers of the same release have already been seen.
     *
     * @param offer the offer to key
     * @param seen how many rows each tool-and-version has produced so far, updated here
     * @return the key
     */
    private static String keyFor(ToolOffer offer, Map<String, Integer> seen) {
        String release = offer.tool().id() + "-" + offer.version().text().replace('.', '_');
        int ordinal = seen.merge(release, 1, Integer::sum);
        return release + "-" + ordinal;
    }

    private void requireAvailable() {
        if (tools == null) {
            throw new IllegalStateException(
                    "this host has no Tool Manager, so nothing can be installed from it: "
                            + unavailableReason);
        }
    }

    /*
     * An entry for a tool still missing keeps its identity and its status, so a refusal stays on
     * screen after the refresh that follows it; the port's order is kept.
     */
    private void refreshNoManagedBuild(List<NoManagedBuild> missing) {
        Map<ToolName, NoManagedBuildViewModel> existing = new LinkedHashMap<>();
        for (NoManagedBuildViewModel gap : noManagedBuild) {
            existing.put(gap.tool(), gap);
        }
        List<NoManagedBuildViewModel> next = new ArrayList<>();
        for (NoManagedBuild fact : missing) {
            NoManagedBuildViewModel gap = existing.get(fact.tool());
            if (gap == null || !gap.fact().equals(fact)) {
                gap = new NoManagedBuildViewModel(fact);
            }
            next.add(gap);
        }
        noManagedBuild.setAll(next);
    }

    private void requireOwnGap(NoManagedBuildViewModel gap) {
        for (NoManagedBuildViewModel own : noManagedBuild) {
            if (own == gap) {
                return;
            }
        }
        throw new IllegalArgumentException(
                "this Tool Manager is not showing " + gap + ", so it cannot act on it");
    }

    private void requireOwnRow(ToolRowViewModel row) {
        for (ToolRowViewModel own : rows) {
            if (own == row) {
                return;
            }
        }
        throw new IllegalArgumentException(
                "this Tool Manager is not showing the row " + row + ", so it cannot act on it");
    }

    /**
     * Shows one progress report, already on the interface thread.
     *
     * @param row the row the install belongs to
     * @param report where the install has got to
     */
    private void onProgress(ToolRowViewModel row, InstallProgress report) {
        row.reportProgress(report);
        if (report.phase().isTerminal()) {
            row.installFinished();
            if (report.phase() == InstallPhase.FAILED) {
                failuresToLog.add(row.key());
            } else {
                failuresToLog.remove(row.key());
            }
            refresh();
        }
    }

    /*
     * ONE LINE PER FAILED INSTALL, WRITTEN WHEN THE ROW CAN SAY WHY.  The terminal report says only
     * FAILED; the reason is on the offer, and the offer is read by the refresh the report starts.
     * So the report marks the row and the first read that shows it FAILED writes the line -- from
     * the row's own failureText(), so the console and the window cannot word one failure two ways,
     * and both have been through the redactor.  Keyed on the install's report rather than on the
     * state changing, because a second attempt that fails for the same reason is a second failure
     * and the log should say so twice.
     */
    private void logFailure(ToolRowViewModel row) {
        Optional<String> why = row.failureText();
        if (why.isPresent() && failuresToLog.remove(row.key())) {
            installLog.accept(
                    "The install of " + row.nameText() + " did not succeed. " + why.get());
        }
    }
}
