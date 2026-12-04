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

package org.cometgui.ui.view;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import org.cometgui.ui.viewmodel.SectionId;

/**
 * What each empty section is waiting for, and which phase brings it.
 *
 * <p>Phase 02 builds the frame and deliberately puts no scientific behaviour in it. An empty pane
 * with a heading and nothing else is indistinguishable from a broken one, so each pane says in
 * plain text which phase fills it. The phase numbers are read from {@code phases/index.rst}; they
 * are not guesses, and a phase that renumbers has to change them here.
 *
 * <p>Package-private: this is the shell's own copy for the shell's own panes, not an interface
 * anything else should build on.
 */
final class SectionArrivals {

    /** The note shown on each section's pane, by section. */
    private static final Map<SectionId, String> NOTES = notes();

    private SectionArrivals() {}

    /**
     * The note one section's pane shows.
     *
     * @param section the section
     * @return the note, never blank
     * @throws NullPointerException if {@code section} is {@code null}
     * @throws IllegalStateException if no note has been written for the section, which can only
     *     happen if a constant was added to {@link SectionId} without one -- and which is loud here
     *     rather than an empty label in the running application
     */
    static String noteFor(SectionId section) {
        Objects.requireNonNull(section, "section");
        String note = NOTES.get(section);
        if (note == null) {
            throw new IllegalStateException(
                    "no arrival note has been written for the section: " + section.id());
        }
        return note;
    }

    /**
     * The notes, written once.
     *
     * @return an immutable map holding a note for every section
     */
    private static Map<SectionId, String> notes() {
        Map<SectionId, String> notes = new EnumMap<>(SectionId.class);
        notes.put(
                SectionId.RUN,
                "This section is live: phase 08 (Workflow Engine and Comet Adapter) put the"
                        + " workflow engine behind it, and phase 09 added Percolator. Run searches"
                        + " the spectrum files chosen in Comet Parameters with the installed Comet"
                        + " of the selected release, once per file, merges the PIN files and"
                        + " rescores them with the Percolator chosen in the Percolator section;"
                        + " Cancel stops it; the stage stepper follows the run; and before a rerun"
                        + " the preview below says which steps execute again. Every reason Run is"
                        + " disabled is stated in words: the parameters' (phase 07) and the"
                        + " engine's, the Percolator section's among them. A run's results are"
                        + " shown in the Results section (phase 10). Not yet live: index modes are"
                        + " not offered here.");
        notes.put(
                SectionId.COMET_PARAMETERS,
                "This section is being filled by phase 07 (Comet Parameter Editor UI), on the"
                        + " parameter model phase 06 built: the release, the Essentials and"
                        + " Advanced levels and the validation summary below are live; the Expert"
                        + " level and the search preset choice are still to come.");
        notes.put(
                SectionId.PERCOLATOR,
                "This section is live: phase 09 (Percolator Adapter and Version Capabilities)"
                        + " filled it. Which Percolator the next run uses and why, what it can do,"
                        + " the Limelight-conversion switch that decides whether it must write"
                        + " Percolator XML, local-binary registration, the result filters, the"
                        + " Advanced settings, and the rerun of Percolator alone from the last run"
                        + " are below. The same two filters are in the Results section, where they"
                        + " change the tables shown (phase 10). The Limelight converter itself"
                        + " is in the Limelight section (phase 12).");
        notes.put(
                SectionId.RESULTS,
                "This section is live: phase 10 (Results Model and UI) filled it. A run's PSMs and"
                        + " peptides are shown a page at a time under the q-value filters -- the"
                        + " same two the Percolator section shows, changing only what is displayed"
                        + " and exported and never rerunning a tool -- with the counts, the rows"
                        + " with an unknown q-value as their own category, sorting, a text filter,"
                        + " column choice, copy and export, and below them the learned feature"
                        + " weights.");
        notes.put(
                SectionId.VISUALISATION,
                "This section is live: phase 11 (PDV Integration and mzTab Export) filled it."
                        + " PDV's state, its install on first use -- through the Tool"
                        + " Manager, with its progress and a Cancel control, never holding up a"
                        + " search -- and drawing the annotated spectrum of the PSM selected in the"
                        + " Results section with PDV, each launch recorded in the run's provenance"
                        + " event log with PDV's version and checksum; and Open run in PDV, a PDV"
                        + " window that shows each PSM selected in the Results section, closed when"
                        + " another run is chosen there and when CometGUI exits.");
        notes.put(
                SectionId.LIMELIGHT,
                "This section is live: phase 12 (Limelight Conversion and Upload) filled it."
                        + " For the run chosen in the Results section, whether it can be"
                        + " converted -- said before anything can be attempted, with the"
                        + " compatible Percolator rerun or local-binary registration offered when"
                        + " its Percolator wrote no XML -- the converter's install on first use,"
                        + " the Limelight q-value cutoff (its own value, never a display filter),"
                        + " the output path, decoy import, the independent-decoy prefix,"
                        + " open-modification mode, the resolved FASTA and pepXML directory, and"
                        + " the conversion with its live log and its validated result; and the"
                        + " upload of a converted file to a Limelight server's project -- the"
                        + " server, the project and the file shown, with the file's size and"
                        + " SHA-256, before anything is sent, and sent only when you press Send,"
                        + " with the submit key never shown or written -- with its live log and"
                        + " the server's tracking id.");
        notes.put(
                SectionId.PROVENANCE,
                "This section is live: phase 13 (Provenance UI and Reports) filled it. Every run"
                        + " of the project is listed -- completed, failed, cancelled, running,"
                        + " interrupted, and one whose records cannot be read -- and for the run"
                        + " chosen: its summary; the tools with their versions, paths and"
                        + " checksums; every input and output file with both checksums, partial"
                        + " files marked in words; the exact Comet parameter file, the Percolator"
                        + " settings and each parameter's origin, release default and preset"
                        + " value; the timeline of commands and events; the archived logs; and"
                        + " every warning, grouped by where it came from. Copy MD5, Copy SHA-256"
                        + " and Copy command put the recorded value on the clipboard; Open file"
                        + " location shows a file in this computer's file manager; Export writes"
                        + " the record as JSON or as the RST report, never over an existing file"
                        + " without asking; and Verify against disk hashes every listed file"
                        + " again. A run without a sealed record says so, and is shown from what"
                        + " its run directory still holds.");
        notes.put(
                SectionId.CONSOLE,
                "This section arrives in phase 03 (Process Service): the messages a running tool"
                        + " emits. The console below is already live and its message log is"
                        + " empty until something writes to it.");
        notes.put(
                SectionId.TOOL_MANAGER,
                "This section is live: phase 05 (Tool Registry and Installer) filled it. Every"
                        + " tool build this machine can have is listed below -- including the ones"
                        + " upstream does not publish for this platform and the ones this host"
                        + " cannot run, because a build that is absent is a fact a user needs"
                        + " rather than a row to hide.");
        return Map.copyOf(notes);
    }
}
