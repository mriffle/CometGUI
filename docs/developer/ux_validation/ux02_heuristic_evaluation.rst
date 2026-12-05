.. _dev-ux-02:

=====================================================
AC-UX-02 -- Heuristic evaluation
=====================================================

**What it is for.** A few evaluators inspect every screen of CometGUI
against a fixed list of usability rules ("heuristics") and write down every
place a rule is broken. No participant is needed. The specification asks for
"a heuristic evaluation against standard usability heuristics", complete and
with its defects triaged (``AC-UX-02``).

**State:** not run. No evaluator, no session, no finding. The sign-off block
at the bottom is empty. (A software agent's own heuristic pass, which does
**not** count as this activity, is on :doc:`agent_review`; evaluators should
**not** read it before their own pass, so that it does not steer them.)

.. contents:: On this page
   :depth: 1
   :local:

Protocol
========

Who takes part
   **Two or three evaluators**, each working alone first. They should not
   have built CometGUI. Ideally one knows usability work, and one is a
   proteomics scientist who knows what Comet and Percolator do (one person
   can be both). Three evaluators find noticeably more than one.

How they are found
   **The owner decides.**

What is needed
   * Each evaluator: a computer with CometGUI installed, the project's test
     data, and an internet connection for the first tool installs
     (:ref:`dev-ux-validation`, *What every session needs*).
   * The heuristics and the screen list below, and the recording template
     (:doc:`recording`).
   * A way to take screenshots.

How long
   About **2 hours per evaluator** alone, then **1 hour together** to merge.

What evaluators are told
   They are not participants; no consent words are needed. Ask them to
   judge what they **see**, not what they know the software is meant to do,
   and to record a problem even when unsure whether it is one (severity 0
   exists for that).

The heuristics
==============

**Nielsen's ten usability heuristics** (Jakob Nielsen, 1994; wording as
revised by the Nielsen Norman Group). Each line gives, in brackets, the
CometGUI design principle from the specification (*Design principles*) that
it checks.

.. list-table::
   :header-rows: 1
   :widths: 6 30 64

   * - #
     - Heuristic
     - Ask, on every screen
   * - H1
     - Visibility of system status
     - Can I always tell what CometGUI is doing -- downloading, checking,
       searching, converting -- and how far it has got? (*Visibility of
       system state*)
   * - H2
     - Match between system and the real world
     - Are things named as a proteomics scientist names them? Are units
       shown? Are Comet's numeric codes translated into words? (*Recognition
       rather than recall*, *Inline help*)
   * - H3
     - User control and freedom
     - Can I undo, reset, cancel, or go back without losing work? Does a
       preset show what it will change before it changes it? (*User control
       and reversibility*)
   * - H4
     - Consistency and standards
     - Do similar settings use similar controls? Do buttons with the same
       word do the same thing everywhere? Does it behave like other programs
       on this computer? (*Consistency*)
   * - H5
     - Error prevention
     - Am I stopped *before* a run from choosing a combination that cannot
       work, or only told after it fails? (*Error prevention*, *Version
       transparency*)
   * - H6
     - Recognition rather than recall
     - Can I see the choices, defaults and valid ranges, or must I remember
       them from Comet's documentation? (*Recognition rather than recall*)
   * - H7
     - Flexibility and efficiency of use
     - Is the common path short for a routine search? Can an expert reach
       every setting, and go straight to one? (*Progressive disclosure*)
   * - H8
     - Aesthetic and minimalist design
     - Does each screen show what matters for the task first, without
       burying it among rarely needed detail? (*Progressive disclosure*)
   * - H9
     - Help users recognise, diagnose and recover from errors
     - When something is wrong, does the message say what, where and what
       to do, in plain words -- and point at the setting or file
       concerned? Is it in words, not only colour? (*Error prevention*,
       *Accessibility*)
   * - H10
     - Help and documentation
     - Is help there when needed, at the setting, and does it explain the
       scientific meaning rather than repeat the name? (*Inline help*)

Task script
===========

Each evaluator, alone, goes through CometGUI twice.

**Pass 1 -- a tour (about 20 minutes).** Do a complete search the way
:doc:`/getting_started` describes, with the test data: install Comet and
Percolator 3.07.1 in **Tool Manager**; in **Comet Parameters** add the two
spectrum files and choose the FASTA; set **Decoys** so that Comet makes
decoys (the test FASTA has none); look at **Search preset**; press **Run** in
**Run**; then open **Results**, **Visualisation**, **Limelight**,
**Provenance** and **Console**. Do not record yet; get the feel of it.

**Pass 2 -- screen by screen (about 90 minutes).** Visit every screen and
state in the list below. On each, go through H1 to H10 and record every
problem on a finding record (:doc:`recording`), with the heuristic number
and a screenshot.

The screens and states to cover:

#. The window as it first opens, before anything is installed.
#. **Tool Manager**: the list of tools; an install in progress; an install
   finished; an install that fails (switch the network off and press
   **Install** on PDV, then switch it back on); a tool that cannot run on
   this computer, if the list shows one; **Register your own ...** where it
   is offered.
#. **Comet Parameters**, **Essentials**: every group (*Inputs*, *Search
   preset*, *Precursor*, *Fragment ions*, *Digestion*, *Static
   modifications*, *Variable modifications*, *Decoys*, *Execution*,
   *Outputs*).
#. A preset: choose one under **Search preset** and look at the comparison
   it shows before applying.
#. A wrong value: type ``abc`` into the precursor tolerance, then a
   negative missed-cleavage count; look at the message at the setting, the
   validation summary at the top, and the **Run** section.
#. **Advanced** level: open three categories; **Reset category...**.
#. **Expert** level: the raw editor; apply a change; type a line Comet does
   not know.
#. **Find a parameter**: search for ``semi-tryptic`` and ``decoy``; press a
   result.
#. **Import parameter file...** with a ``comet.params`` (any you have; the
   evaluator may also save one with **Save parameter file...** first, change
   a value in a text editor, and import it back).
#. **Percolator**: the version choice, its explanation, **Advanced
   settings**, **Limelight conversion**.
#. **Run**: before the run (the check), during it (the stage stepper,
   **Cancel**), after a cancelled run, after a finished run (the rerun
   preview).
#. **Results**: the summary, the PSM and peptide tables, the two q-value
   filters, the learned feature weights, export.
#. **Visualisation**: before PDV is installed, and with it (**Open run in
   PDV**, **Draw the selected PSM's spectrum**).
#. **Limelight**: with Percolator 3.07.1 and Limelight conversion on
   (**Convert**), and the upload form (**Upload...**). **Do not upload to a
   real Limelight server** unless the owner has arranged one for this.
#. **Provenance**: the run chooser, tool versions and checksums, commands,
   copying a checksum, **Open file location**.
#. **Console**: the stage filter, **Copy output**, **Clear console**.
#. Closing CometGUI during a run, and opening it again.

The merge meeting (about 1 hour)
--------------------------------

#. Put all evaluators' findings in one list (a spreadsheet is easiest).
#. Merge duplicates; keep every evaluator's id on the merged finding.
#. Each evaluator rates every merged finding's severity **alone** (0-4,
   :doc:`recording`); write down the mean of the ratings.
#. Enter every merged finding into the triage route (:doc:`triage`).

The checklist
=============

Before signing off, the facilitator ticks:

* [ ] at least two evaluators did pass 2 alone;
* [ ] every screen and state in the list above was visited by at least one
  evaluator (note any that could not be reached, and why);
* [ ] every finding names its heuristic and has a severity;
* [ ] duplicates were merged and the mean severity recorded;
* [ ] every merged finding is in the triage route **with a decision** (fix
  before release / fix later / will not fix, with the reason) -- this is the
  "triaged" the criterion asks for.

Recording
=========

Session and finding records as on :doc:`recording`; ``Participant code`` is
the evaluator's code (``E1``, ``E2``, ...), and ``Heuristic or rule`` is the
H-number.

Triage
======

Every merged finding goes into the triage route the owner chose
(:doc:`triage`), with activity ``AC-UX-02``. The criterion needs the
triage **decision** on every one, not only the list.

Sign-off
========

To be filled in by the person who ran the activity. **Empty until then.**

.. code-block:: text

   AC-UX-02 -- Heuristic evaluation, defects triaged

   Evaluators (codes, with background in words):
   Dates:
   Screens and states not covered, and why:
   Findings: merged total ____; severity 4 ____, 3 ____, 2 ____, 1 ____, 0 ____
   Every finding triaged with a decision (yes/no):
   Run by (name):
   Signed (name and date):
