.. _dev-ux-06:

=====================================================
AC-UX-06 -- Keyboard-only and accessibility review
=====================================================

**What it is for.** Someone does the whole primary workflow **without a
mouse**, and checks that every control can be reached, seen and operated
from the keyboard, that problems are told in words and not only by colour,
and that a screen reader can tell a blind user what each control is. The
specification asks for "a keyboard-only accessibility review" (``AC-UX-06``),
and its design principles require that "keyboard navigation and visible
focus shall be tested".

**State:** not run. No reviewer, no session, no finding. The sign-off block
at the bottom is empty.

The automated tests already check part of this -- that every section can be
reached with keys alone, and that the primary controls have accessible
names (:doc:`../testing`). They cannot judge whether a person **can see**
where the focus is, or whether the order makes sense; that is this review.
A software agent's own keyboard walk (:doc:`agent_review`) is **not** this
review and does not count towards it.

.. contents:: On this page
   :depth: 1
   :local:

Protocol
========

Who takes part
   One **reviewer**, ideally with some accessibility experience. Better,
   also one participant who uses a **screen reader** or **only the
   keyboard** in daily life; for them, use the consent words and a
   participant code as for the usability tests.

How they are found
   **The owner decides.**

What is needed
   * A computer with CometGUI freshly installed (no tools, no runs) and the
     test data (:ref:`dev-ux-validation`, *What every session needs*).
   * **The mouse unplugged or put out of reach** (and the touchpad not
     used) for the whole of part 1.
   * For part 2, a screen reader. On **Windows**: Narrator (built in;
     Ctrl+Windows+Enter) or NVDA (free). On **macOS**: VoiceOver (built in;
     Command+F5). Whether Linux's Orca reads CometGUI has not been checked;
     do part 2 on Windows or macOS.
   * The checklist below, printed, and the recording template
     (:doc:`recording`).

How long
   **2 to 3 hours**: part 1 about 90 minutes, part 2 about 60.

The keys
--------

CometGUI uses the standard keys of its toolkit (JavaFX). Give this table to
the reviewer.

.. list-table::
   :header-rows: 1
   :widths: 30 70

   * - Key
     - Does
   * - Tab / Shift+Tab
     - Move to the next / previous control.
   * - Up / Down (or Left / Right)
     - In the navigation on the left: move to the previous / next section.
       In the **Level** choice of Comet Parameters (Essentials, Advanced,
       Expert): move between levels. In a list or table: move between rows.
   * - Space
     - Press the focused button; tick or untick a check box.
   * - Enter
     - Press the focused button where the button acts on Enter; apply a
       typed filter; choose the highlighted item of an open list.
   * - Alt+Down or F4
     - Open the focused drop-down list (then Up/Down and Enter).
   * - Escape
     - Close an open list or dialog without choosing.
   * - Ctrl+Tab
     - Leave a multi-line text box (in such a box, Tab types a tab
       character).

Task script
===========

Part 1 -- keyboard only (about 90 minutes)
------------------------------------------

Do the primary workflow exactly as in the cognitive walkthrough's action
sequence (:doc:`ux03_cognitive_walkthrough`, *Task script -- the action
sequence*, steps 1 to 26), **without the mouse**. File dialogs (choosing
spectrum files and the FASTA, exporting, saving) are the operating system's
own: operate them by keyboard too, and record any trouble as a finding
about CometGUI only if CometGUI caused it (for example, the dialog opens
behind the window).

At **every** step, go through checklist items K1 to K8 below; after the
workflow, do items K9 to K14.

Then, after your own pass and not before, look at ``AR-01`` on
:doc:`agent_review` -- 719 Tab stops on a fresh Essentials, Decoys the 715th --
a recorded, untriaged agent-review finding the owner placed in this session
(2026-12-05). It bears on K9; what you record is your own judgement.

Part 2 -- with a screen reader (about 60 minutes)
-------------------------------------------------

With the screen reader on (and the screen turned off or covered, if the
reviewer is sighted and willing), repeat steps 1 to 16 of the same
sequence, then do items S1 to S5.

The checklist
=============

Each item is a question for the reviewer to answer **yes or no**, and
every "no" is a finding. The item ids go in *Heuristic or rule* on the
finding record. The WCAG 2.2 success criterion each one corresponds to is in
brackets, for reference.

Keyboard (part 1)
-----------------

K1 -- Every control can be reached (2.1.1 Keyboard)
   Every button, field, check box, list, table and tab the step needs can be
   reached with Tab, Shift+Tab or the arrow keys.

K2 -- Every control can be operated (2.1.1)
   It can be used fully from the keyboard: pressed, typed in, opened and
   chosen from, ticked, scrolled, sorted, selected.

K3 -- No trap (2.1.2 No Keyboard Trap)
   You can always move on from where the focus is. Where a different key is
   needed (Ctrl+Tab in a multi-line text box), CometGUI tells you so on the
   screen.

K4 -- Sensible order (2.4.3 Focus Order)
   Tab moves through the controls in an order that follows the screen and
   the task.

K5 -- You can see the focus (2.4.7 Focus Visible)
   At every stop you can see which control has the focus, without
   searching.

K6 -- The focus is not hidden (2.4.11 Focus Not Obscured)
   The focused control is scrolled into view, not cut off at the edge of a
   panel or the window.

K7 -- After an install, where is the focus? (placed for this review; never judged by an agent)
   In **Tool Manager**, start an install with the keyboard (Tab to a row's
   **Install**, press Space) and wait until the row says it is installed.
   The project recorded, after a change in Phase 16 (unit 4c), that the
   focus then rests on that row's **state label** -- the line that says,
   for example, "CometGUI-managed: installed" -- and that the label shows
   **no focus ring**. Nobody has yet judged whether that is acceptable for
   a keyboard user; that is this item. Judge: can you tell where the focus
   is? Can you carry on to the next row's **Install** with Tab without
   losing your place? Is this acceptable? Record what you see, with a
   screenshot.

K8 -- Controls that become disabled while they have the focus (placed for this review; never judged by an agent)
   When you press a control and it then greys out (becomes disabled) while
   it still has the focus, the focus has to go somewhere. For each control
   below, press it from the keyboard and note **where the focus goes**,
   **whether you can see it**, and **whether you lost your place**:

   * the **Register your own ...** button that **Tool Manager** shows for a
     tool with no CometGUI-managed build for this computer, while the
     registration runs (if your computer shows such a row; register any
     executable you have, and note the outcome);
   * a Tool Manager row's **Install**, and its **Cancel** when an install
     ends;
   * **Run** and **Cancel** in the **Run** section, when a run starts and
     ends;
   * **Preview changes...** and the preset's apply button in **Comet
     Parameters**;
   * **Convert** and **Upload...** in **Limelight**, and **Open run in PDV**
     in **Visualisation**;
   * any other control you meet that greys out after being pressed.

K9 -- The long page (2.4.1 Bypass Blocks)
   In **Comet Parameters**, **Essentials**, count roughly how many Tab
   presses it takes to get from the top to **Decoys**, and say whether the
   faster ways (Shift+Tab from the navigation; **Find a parameter**, then
   Enter on a result) are discoverable and work.

K10 -- Problems in words (1.4.1 Use of Color; 3.3.1 Error Identification)
   Type ``abc`` into the precursor tolerance. The problem is said in words
   at the setting and in the validation summary at the top -- not only by a
   colour or an icon. Tab to the summary entry and press Enter: the focus
   goes to the setting (as the user guide says, :doc:`/comet_parameters`).

K11 -- Dialogs and lists (2.1.1; 2.4.3)
   Every dialog or review panel CometGUI opens (the preset comparison,
   import, save, reset, the migration review, the file dialogs) can be read
   and answered from the keyboard; Escape (or the panel's own cancel
   button) closes it without a change; afterwards the focus is back where
   you were.

K12 -- Tables (2.1.1)
   In **Results**, from the keyboard: move through the PSM table's rows,
   select one, sort by a column, show and hide a column, change page, and
   copy the selected rows. In the learned feature weights, sort by each
   column. After your own pass, see observation ``OB-01`` on :doc:`triage`
   (the two tables show their sort order differently).

K13 -- Larger text (1.4.4 Resize Text; 1.4.10 Reflow)
   Set the operating system's display scaling to 150% (Windows: Settings,
   Display, Scale; macOS: Displays, a "Larger Text" resolution), start
   CometGUI again, and repeat steps 5 to 16. Nothing is cut off so that it
   cannot be read or reached.

K14 -- Contrast (1.4.3 Contrast; 1.4.11 Non-text Contrast)
   Greyed-out (disabled) controls can be told from active ones; text, the
   focus ring and check-box ticks have enough contrast to read comfortably.
   (A contrast checker on a screenshot settles a doubtful case: 4.5 to 1
   for text, 3 to 1 for focus rings and control edges.)

Screen reader (part 2)
----------------------

S1 -- Names (4.1.2 Name, Role, Value)
   Every control is announced with a name that says what it does -- not
   "button" alone, and not an internal code.

S2 -- Roles and values (4.1.2)
   Check boxes say whether they are ticked; lists and drop-downs say the
   chosen item; fields say their value; disabled controls say so.

S3 -- Changes are announced (4.1.3 Status Messages)
   Install progress, the run's progress and its end, and validation
   problems are announced, or can be found without sight.

S4 -- Labels match (2.5.3 Label in Name)
   The announced name contains the words shown on the control.

S5 -- Results can be read
   The PSM table's cells and headers, and the learned feature weights, can
   be read row by row.

Recording
=========

Session and finding records as on :doc:`recording`. ``Heuristic or rule``
is the checklist item (``K1``..``K14``, ``S1``..``S5``). Attach a screenshot
for every K5, K6, K7 and K8 finding. For K7 and K8 record what was seen even
when the answer is "acceptable": these two were placed for a person's
judgement and the record of that judgement is part of the result.

A checklist table makes the review's completeness visible:

.. code-block:: text

   Item | Steps checked | Result (yes / no / not applicable) | Finding ids
   -----+---------------+------------------------------------+------------
    K1  |               |                                    |

Triage
======

Every finding goes into the triage route the owner chose (:doc:`triage`),
with activity ``AC-UX-06``.

Sign-off
========

To be filled in by the person who ran the activity. **Empty until then.**

.. code-block:: text

   AC-UX-06 -- Keyboard-only and accessibility review

   Reviewer (name or role); screen-reader participant (code), if any:
   Date; computer and operating system; screen reader and version:
   Part 1 complete without the mouse (yes/no):
   K7 (focus after an install) -- judgement:
   K8 (controls disabled while focused) -- judgement:
   Findings: number ____, all entered in the triage route (yes/no)
   Run by (name):
   Signed (name and date):
