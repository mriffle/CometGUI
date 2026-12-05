.. _dev-ux-01:

=====================================================
AC-UX-01 -- Domain and task analysis
=====================================================

**What it is for.** Before judging CometGUI's screens, find out how an
experienced Comet user actually does a search today -- which settings they
touch, in what order, what they check, what goes wrong -- and compare that
with what CometGUI offers. The specification asks for this with "at least one
experienced Comet user" (``AC-UX-01``).

**State:** not run. No participant, no session, no finding. The sign-off
block at the bottom is empty.

.. contents:: On this page
   :depth: 1
   :local:

Protocol
========

Who takes part
   At least one **experienced Comet user**: someone who has configured Comet
   by editing ``comet.params`` themselves for real projects, and ideally has
   run Percolator on Comet's output. Two or three participants with
   different instruments or labs are better. They should **not** have worked
   on CometGUI.

How they are found
   **The owner decides** (colleagues, collaborators, a Comet users' list).
   Nothing here names anyone.

Who runs it
   One interviewer, ideally with a second person taking notes. The
   interviewer need not be a programmer, but should know what Comet and
   Percolator do.

What is needed
   * A quiet room or a video call; the participant's own computer is useful
     if they can show their own files (part 2 below).
   * For part 3, a computer with CometGUI installed and the project's test
     data (:ref:`dev-ux-validation`, *What every session needs*).
   * The task inventory sheet below, printed or in a spreadsheet.

How long
   About 90 minutes: 10 introduction, 30 interview, 20 "show me", 25
   CometGUI walk-through, 5 close.

What the participant is told
   The generic words on :ref:`dev-ux-validation` (*What participants are
   told*), plus: *"Most of this is about how you work today, not about our
   software. There are no wrong answers."*

Task script
===========

Part 1 -- interview (about 30 minutes)
--------------------------------------

Ask, and let the participant talk; follow up on anything surprising.

#. What kinds of samples and instruments do you search with Comet? How
   often?
#. Walk me through the last search you set up, from raw files to the result
   you used. Which programs, in what order?
#. Where does your ``comet.params`` come from? Do you start from Comet's
   default, an old file, a colleague's file?
#. Which settings do you change almost every time? Which have you never
   touched? Which do you find confusing?
#. How do you set the precursor and fragment tolerances for a new
   instrument? Where do you look the numbers up?
#. How do you handle decoys -- a FASTA with decoys already in it, or Comet's
   own?
#. What do you do with Comet's output next (Percolator, another tool)? What
   settings do you use there?
#. How do you decide a result is good -- which numbers, at what FDR?
#. Has a search ever gone wrong in a way you only found out later? What was
   it?
#. How do you record what you did, so that you or someone else can repeat
   it? Has anyone ever asked you to?
#. Do you ever look at individual spectra? With what?
#. Do you send results anywhere (Limelight, a collaborator, a repository)?

Part 2 -- "show me" (about 20 minutes, if the participant can)
---------------------------------------------------------------

Ask the participant to show, on their own computer, a real ``comet.params``
they have used and the steps they take to run a search. Note every step,
every file they open, and every place they hesitate or check something.
Do not copy their files or data.

Part 3 -- CometGUI against their work (about 25 minutes)
--------------------------------------------------------

On the session computer, with CometGUI open (tools may already be installed
for this part, to save time), show each section in the navigation in turn --
**Run**, **Comet Parameters**, **Percolator**, **Results**,
**Visualisation**, **Limelight**, **Provenance**, **Console**, **Tool
Manager** -- in one or two sentences each, then ask:

#. Which of the things you told me about in part 1 can you find here? Show me
   where you would set them.
#. Open **Comet Parameters**. Look at **Essentials**. Is anything you
   change every time missing? Is anything here you would never change?
#. Press **Advanced settings**. Are these the categories you would expect?
#. Is there anything you do today that you could not do here?
#. Is there anything here you would not trust without checking? How would
   you check it?

The checklist
=============

Fill in the **task inventory** as the interview goes. One row per task the
participant does in real work.

.. code-block:: text

   Task inventory -- session UX01-S_ -- participant P_

   # | Task in the participant's words | How often | How important |
     | Done today with                 | (each search / weekly / rarely)
     | Where it is in CometGUI (section and control, or "not found")
     | Problems the participant mentioned
   --+---------------------------------+-----------+---------------+
   1 |                                 |           |               |

Then compare the inventory with the specification's list of primary user
tasks (*Primary user tasks*): choose spectra and a database; start from a
preset; set tolerances, digestion and modifications; configure decoys;
review advanced settings; choose a Percolator version; run; diagnose a
failure; filter by q-value; inspect learned weights; inspect a PSM in PDV;
convert and upload to Limelight; inspect and export provenance; reopen a
historical run. For each, tick one:

* the participant does this and CometGUI supports it;
* the participant does this and CometGUI does **not** support it, or hides
  it -- **a finding**;
* the participant never does this (note it; it may still be needed by
  others);
* the participant does something the list does not have -- **a finding**
  (severity by how often they do it).

Recording
=========

Use the session record and finding record on :doc:`recording`. For this
activity a "finding" is usually a **mismatch**: a task that is common in
the participant's work and missing, hidden or named differently in
CometGUI, or a setting CometGUI puts first that they never change. Write the
participant's own words for tasks and settings -- they are useful labels.

Keep the filled task inventory with the session record. It is the main
result of this activity, and ``AC-UX-03``'s walkthrough team should read it.

Triage
======

Every finding goes into the triage route the owner chose (:doc:`triage`),
with activity ``AC-UX-01``.

Sign-off
========

To be filled in by the person who ran the activity. **Empty until then.**

.. code-block:: text

   AC-UX-01 -- Domain and task analysis with an experienced Comet user

   Sessions run (codes and dates):
   Participants (codes only, with profile in words):
   Task inventories kept at:
   Findings: number recorded ____, all entered in the triage route (yes/no)
   Run by (name):
   Signed (name and date):
