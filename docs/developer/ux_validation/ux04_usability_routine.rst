.. _dev-ux-04:

=====================================================
AC-UX-04 -- Usability test, routine proteomics user
=====================================================

**What it is for.** Watch a real routine proteomics user, who has never seen
CometGUI being built, try to do an ordinary search with it on their own,
thinking aloud. Where they hesitate, go wrong or give up is what needs
fixing. The specification asks for "at least one usability test with a
routine proteomics user who has not implemented the GUI" (``AC-UX-04``).

**State:** not run. No participant, no session, no finding. The sign-off
block at the bottom is empty.

.. contents:: On this page
   :depth: 1
   :local:

Protocol
========

Who takes part
   At least **one** routine proteomics user; **three to five** find most of
   the common problems. A *routine proteomics user* (the specification's
   user class) searches data-dependent spectra as part of their work, knows
   what tolerances, modifications, decoys and FDR are, and has not
   configured Comet in depth. They must **not** have worked on CometGUI, and
   should not have read its documentation beforehand.

How they are found
   **The owner decides.** Screen with three questions: *Do you search mass
   spectrometry data yourself?* (must be yes); *Have you edited a
   comet.params file by hand?* (better no or rarely; "often" suits
   ``AC-UX-05`` instead); *Have you used CometGUI before?* (must be no).

Who runs it
   One **facilitator** (talks to the participant, gives the tasks) and,
   if possible, one **note-taker**. Neither should help during a task
   except as the protocol says.

What is needed
   * A computer with CometGUI freshly installed: no tools, no runs
     (:ref:`dev-ux-validation`, *What every session needs*). The participant
     installs the tools themselves in task 1.
   * The test data folder, or the participant's own spectra and FASTA.
   * The task cards below, each printed on its own card or sheet.
   * The recording template (:doc:`recording`); a stopwatch or clock.

How long
   About **75 minutes**: 10 introduction, 50 tasks, 15 questions.

What the participant is told
   The generic words on :ref:`dev-ux-validation` (*What participants are
   told*), and: *"I will give you tasks on cards. Read each one aloud, then
   do it as you would at your own desk. Say when you think you are done. The
   user guide is not available today -- we want to see what the software
   alone tells you."*

When to help
   Only if the participant is stuck for **3 minutes**, asks to give up, or
   is about to do something that would spoil the next tasks. Then give the
   smallest hint that unblocks them, write it down, and mark the task
   ``H`` (:doc:`recording`, *Task outcome codes*). Never explain a design.

Task script
===========

Give the cards in order. Each card is in the words to give the participant;
the line after it is for the facilitator only.

Task 1 -- get ready
   *"You have just installed CometGUI. Get it ready to search spectra with
   Comet and rescore them with Percolator."*

   Facilitator: success = Comet and a Percolator installed in **Tool
   Manager**. Note whether they find Tool Manager without help and which
   versions they choose and why.

Task 2 -- choose your data
   *"Search the two spectrum files in the folder on the desktop against
   the FASTA file in the same folder."* (Point at the folder; do not name
   the controls.)

   Facilitator: success = both files listed under **Inputs** in **Comet
   Parameters**, and the FASTA set as the sequence database.

Task 3 -- set up the search
   *"These spectra are from an Orbitrap Velos. Set up the search as you
   normally would for this kind of data: precursor tolerance, fragment
   settings, trypsin, oxidised methionine, carbamidomethyl cysteine. The
   FASTA file has no decoys in it."*

   Facilitator: note whether they find and use **Search preset**, whether
   they understand the comparison before applying, and whether they set
   **Decoys** so that Comet makes decoys. A search without decoys cannot
   run; if they press Run before fixing it, watch whether CometGUI's
   message leads them to the fix.

Task 4 -- run it
   *"Start the search and tell me when it has finished."*

   Facilitator: success = a run ends with "The run succeeded". Note whether
   they understand the stage stepper and what they look at while waiting.

Task 5 -- how many?
   *"How many PSMs and how many peptides did the search find at 1% FDR?"*

   Facilitator: success = the two numbers read from **Results**. Write the
   numbers they give.

Task 6 -- loosen one filter
   *"Show the PSMs at 5% FDR instead. Peptides should stay at 1%."*

   Facilitator: success = PSM filter 0.05, peptide filter still 0.01. A
   participant who changes both, or changes the one in **Percolator** and
   expects a new search, is a finding.

Task 7 -- what mattered to Percolator
   *"Which of Percolator's features counted most in telling right from
   wrong matches in this search?"*

   Facilitator: success = the top-ranked feature in the learned feature
   weights. Note what they make of the explanation above the table.

Task 8 -- look at one spectrum
   *"Pick one PSM and look at its annotated spectrum."*

   Facilitator: success = PDV shows the spectrum (CometGUI installs PDV the
   first time; that download is about 100 MB). Note whether they find
   **Visualisation** and how they select the PSM.

Task 9 -- keep the results
   *"Save the PSM table somewhere so you can open it in a spreadsheet."*

   Facilitator: success = a file written by **Export this table**.

Task 10 -- what exactly was done
   *"A reviewer asks which version of Comet you used and the exact
   settings. Find them."*

   Facilitator: success = the Comet version and the ``comet.params`` (or the
   parameter list) found in **Provenance**.

Task 11 -- tomorrow
   *"It is tomorrow. Close CometGUI, open it again, and show me
   yesterday's results."*

   Facilitator: success = the run reopened in **Results**.

Questions afterwards (about 15 minutes)
---------------------------------------

#. What was the hardest part? What was easiest?
#. Was anything not where you expected it?
#. Was there a moment you were not sure whether something had worked?
#. Did any word or message not make sense?
#. Would you trust these results for a paper? What would you check first?
#. Optional: the **System Usability Scale** (SUS, Brooke 1996), ten
   standard statements each rated 1 to 5. Use the published wording exactly
   and record the score; one score on its own says little, but it can be
   compared across participants and releases.

The checklist
=============

The note-taker watches for these during every task:

* [ ] hesitations longer than about 10 seconds -- where, and what they were
  looking for;
* [ ] wrong clicks or wrong sections -- where they went first;
* [ ] words they read aloud and misunderstood;
* [ ] moments they asked "did it work?" or "is it doing anything?";
* [ ] messages CometGUI showed (copy the words);
* [ ] anything they believed was done that was not (outcome ``W``);
* [ ] anything they said they would do differently in their usual tools.

After all sessions, the facilitator ticks:

* [ ] every task has an outcome code and a time for every participant;
* [ ] every ``H``, ``F`` and ``W`` outcome has at least one finding record;
* [ ] every finding is in the triage route.

Recording
=========

Session and finding records as on :doc:`recording`. In addition, one task
table per session:

.. code-block:: text

   Session UX04-S_  Participant P_
   Task | Outcome (S/H/F/W) | Time (min:s) | Hint given | Finding ids
   -----+-------------------+--------------+------------+------------
     1  |                   |              |            |

Triage
======

Every finding goes into the triage route the owner chose (:doc:`triage`),
with activity ``AC-UX-04``.

Sign-off
========

To be filled in by the person who ran the activity. **Empty until then.**

.. code-block:: text

   AC-UX-04 -- Usability test with a routine proteomics user

   Sessions (codes and dates):
   Participants (codes only, with profile in words):
   Task outcomes summarised (per task: S / H / F / W counts):
   SUS scores, if used:
   Findings: number ____, all entered in the triage route (yes/no)
   Run by (name):
   Signed (name and date):
