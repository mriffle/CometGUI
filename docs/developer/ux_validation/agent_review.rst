.. _dev-ux-agent-review:

==========================================================
Agent review (not a UX activity)
==========================================================

.. important::

   **Agent review, not a UX activity; does not satisfy any AC-UX
   criterion.** Everything on this page was done by a software agent
   (Phase 16, unit 15, 2026-12-05) driving CometGUI through the project's
   test harness. No person used CometGUI for it, no participant took part,
   and nothing here is a finding of ``AC-UX-01`` to ``AC-UX-06``. It exists
   to catch defects early. Evaluators of ``AC-UX-02`` and ``AC-UX-06``
   should do their own pass **before** reading it.

.. contents:: On this page
   :depth: 1
   :local:

What the agent did
==================

*Agent review, not a UX activity; does not satisfy any AC-UX criterion.*

* **Where:** the assembled application in-process, as the end-to-end
  harness's Tier A runs it (:doc:`../e2e_harness`): a brand-new home whose
  path holds a space and a non-ASCII letter, the real Tool Manager
  downloading Comet 2026.03.0 and Percolator 3.07.1 from their publishers,
  the project's test data, Linux x86-64, a headless 1280 by 800 window
  (Monocle, :doc:`../testing`, *The headless JavaFX recipe*). The file
  dialogs were answered by the harness's scripted chooser, so the operating
  system's own dialogs were not exercised.
* **Keyboard only:** every action entered as a key press on whatever had the
  focus (Tab, Shift+Tab, arrows, Space, Enter, Ctrl+Tab) -- the tools were
  installed, the inputs chosen, the decoy source set, and the search run
  without a click. The harness read the scene only to know when a wanted
  control had the focus, and to log each stop.
* **Recorded at every Tab stop:** the focus owner's identifier, type,
  accessible text, visible text, its toolkit's focus-visible flag, and
  whether it lay inside the window and every enclosing scroll area; a
  cropped screenshot of the stop; a full screenshot of each section. After
  every section's full Tab cycle, it listed the interactive controls that
  were not tab stops or were not visited.
* **Heuristics:** the section screenshots of the Run, Comet Parameters
  (Essentials), Results (after a run) and Tool Manager (after the installs)
  were inspected against Nielsen's ten heuristics as named on
  :doc:`ux02_heuristic_evaluation`. Other sections' screens were not
  inspected for heuristics.
* **Evidence** (not committed; ``_build/`` is not tracked) is under
  ``_build/p16u15/`` of the working tree the agent used: ``review/walk.log``
  and ``review/stops.tsv`` (1,029 rows), ``review/unreached.tsv``,
  ``review/shots/`` (356 images), ``review/levels.log`` and
  ``levels-run1.log``; the two harness classes are in
  ``scratch/p16/u15/harness/``, also not tracked. They were copied into
  ``cometgui-app``'s test tree only for their own runs and removed
  afterwards; nothing of them is committed.

What it found working
=====================

*Agent review, not a UX activity; does not satisfy any AC-UX criterion.*
Stated so that the defects below are read in proportion.

* Every section was reached, and the whole primary workflow up to a
  successful run ("The run succeeded") was done, by keyboard alone.
* Every one of the 1,029 recorded focus owners had a non-empty accessible name
  or visible text, and the toolkit reported the focus as visible at each;
  only one stop lay outside its scroll area (defect AR-03).
* The navigation and the Comet Parameters **Level** choice are single tab
  stops moved with the arrow keys, and both worked.
* **Find a parameter** then Enter on a result moved the focus to the setting
  (``decoy_search``, on the Advanced level).

The defects it observed
=======================

*Agent review, not a UX activity; does not satisfy any AC-UX criterion.*
Each is filed in :doc:`triage` as "agent review". Severities are the agent's
own, on the scale of :doc:`recording`, and are for triage to revise. No
product code was changed.

AR-01 -- Essentials has 719 tab stops; Decoys is the 715th
   On a fresh Comet Parameters, Essentials level, a full Tab cycle from the
   navigation took **720** presses (719 distinct stops); **614** of them
   are in the Variable modifications editor (its nine slots, each with its
   residue, terminus and part controls). **Decoys** -- which a FASTA
   without decoys must change -- is reached at Tab press **715**, or with
   **5** Shift+Tab presses from the navigation. (H7; WCAG 2.4.1.) Severity
   2. Evidence: ``review/walk.log``, "fresh-comet-parameters: cycle closed
   after 720 Tab presses, 719 distinct stops"; ``review/stops.tsv`` rows
   labelled ``fresh-comet-parameters``.

AR-02 -- Tab in the Expert draft types a tab and stays; nothing says Ctrl+Tab
   On the Expert level, Tab moves into the draft text box
   (``param-expert-draft``). Two further Tab presses left the focus there
   and **added two tab characters to the draft** (length 10,692 to
   10,694); Ctrl+Tab moved on to the apply button. Nothing on the screen
   tells a keyboard user that Ctrl+Tab is needed (no such text in the user
   interface's source). (H6; WCAG 2.1.2.) Severity 2. Evidence:
   ``review/levels.log``.

   Fixed in Phase 16 unit 16j (``09a751c0``); see :doc:`triage`.

AR-03 -- Focus on the PSM table's "PEP" sort control is off screen
   After a run, Results, at 1280 by 800: Tab stop 19 of the section,
   ``results-sort-pep``, lay outside its scroll area; the cropped
   screenshot shows only the edge of its focus ring beside the scroll bar.
   (H1; WCAG 2.4.11.) Severity 2. Evidence: ``review/stops.tsv``
   (``after-run-results``, stop 19, in view ``false``);
   ``review/shots/after-run-results-019.png``.

   Fixed in Phase 16 unit 16j (``dbdc1c58``); see :doc:`triage`.

AR-04 -- Development notes shown to users, one of them false
   Every section's header shows a development note naming project phases,
   for example Run: "This section is live: phase 08 (Workflow Engine and
   Comet Adapter) put the workflow engine behind it ... Not yet live: index
   modes are not offered here." Comet Parameters' note says "the Expert
   level and the search preset choice are still to come" -- both are
   there, on the same screen. Console's says "This section arrives in
   phase 03". A Tool Manager advisory on PDV reads "CometGUI treats PDV as
   GPL-3.0 by owner direction; phase 16 obtains the definitive answer."
   (H2, H8, H10.) Severity 2. Evidence: ``review/shots/000-00-start.png``,
   ``002-fresh-comet-parameters.png``, ``010-10-installed.png``; the texts
   are in ``cometgui-ui``'s ``SectionArrivals``.

   Fixed in Phase 16 unit 16h (``f4b350d3``); see :doc:`triage`.

AR-05 -- Tool Manager names tools by internal identifiers and codes
   Rows read "percolator 3.06.5", "pdv 2.7.0", "limelight-converter 2.8.1"
   where the user guide says Percolator, PDV and the Limelight converter;
   their accessible names read "Install comet 2026.03.0", "Install
   limelight-converter 2.8.1"; capabilities are shown as codes,
   "XML_OUTPUT (observed-by-execution), XML_DECOY_OUTPUT
   (observed-by-execution)". (H2, H4.) Severity 1. Evidence:
   ``review/shots/010-10-installed.png``; ``review/stops.tsv``
   (``fresh-tool-manager``).

   Fixed in Phase 16 unit 16i (``a1ad2d9b``); see :doc:`triage`.

AR-06 -- The FASTA field shows Comet's placeholder path with "No problems."
   A fresh Essentials shows **Sequence database (FASTA)** filled with
   ``/some/path/db.fasta`` ("Value from: Comet 2026.03.0 default"), then
   "No problems.", then "Database file: Not found: /some/path/db.fasta";
   the summary above says "Validation: No errors or warnings." A placeholder
   presented as a value, and "No problems." beside "Not found", invite a
   routine user to believe the database is set. (Whether **Run** would then
   refuse was not tested.) (H5, H9.) Severity 2. Evidence:
   ``review/shots/002-fresh-comet-parameters.png``.

   Fixed in Phase 16 unit 16h (``0525e157``); see :doc:`triage`.

AR-07 -- Learned-feature-weights headers truncated
   At 1280 by 800, the weights table's column headers read "Spli...",
   "Spli...", "Spli...", "Mean si...", "Mean a...", "Standar...",
   "Sign co..."; the three split columns cannot be told apart by sight.
   (Their accessible names are complete.) (H6, H8.) Severity 1. Evidence:
   ``review/shots/017-after-run-results.png``.

   Fixed in Phase 16 unit 16i (``adc1b4c6``); see :doc:`triage`.

Placed for a person, not judged here
====================================

*Agent review, not a UX activity; does not satisfy any AC-UX criterion.*
Two items are reserved for the person who runs ``AC-UX-06``
(:doc:`ux06_keyboard_accessibility`, items K7 and K8). The agent did **not**
judge them. Its harness logged, without judgement, where the focus was:

* after each of its two installs, on the installed row's state label
  (``tool-row-comet-2026_03_0-1-state``,
  ``tool-row-percolator-3_07_1-1-state``);
* after Space on **Run**, on the Run entry of the navigation
  (``nav-run``).

What it did not cover
=====================

PDV's own window; Limelight conversion and upload; the operating system's
file dialogs; any screen reader; visual judgement of focus rings; display
scaling; Windows and macOS; the migration review, import and save
dialogs; error states. All of these are in the six activities' scripts.
