.. _dev-ux-03:

=====================================================
AC-UX-03 -- Cognitive walkthrough
=====================================================

**What it is for.** A small team steps through the primary workflow one
action at a time, imagining a particular first-time user, and asks at every
step whether that user would know what to do, find it, and understand what
happened. It finds the places a new user gets lost without needing a
participant. The specification asks for "a cognitive walkthrough of the
primary workflow" (``AC-UX-03``).

**State:** not run. No team, no session, no finding. The sign-off block at
the bottom is empty.

.. contents:: On this page
   :depth: 1
   :local:

Protocol
========

Who takes part
   **Two to four reviewers together**, around one screen. One drives the
   keyboard and mouse, one records, the others question. At least one should
   be a proteomics scientist; none should have built CometGUI. If
   ``AC-UX-01`` has been run, its interviewer is a good member.

How they are found
   **The owner decides.**

What is needed
   * One computer with CometGUI freshly installed (no tools, no runs), the
     project's test data, and an internet connection
     (:ref:`dev-ux-validation`, *What every session needs*), ideally on a
     projector or large screen.
   * This page, printed: the user description, the action sequence, and the
     four questions.
   * The recording template (:doc:`recording`).

How long
   **2 to 3 hours.** Take a break half way (after step 12).

What reviewers are told
   They are not participants; no consent words are needed. The rule for the
   session: **answer the four questions as the imagined user, not as
   yourself.** It is tempting to say "well, I'd know"; the point is whether
   *they* would.

The imagined user
=================

Read this aloud before starting. (It is the specification's *Routine
proteomics user*.)

    *A postdoc in a proteomics lab. Has searched data-dependent spectra
    before, with a pipeline someone else set up, and knows what a FASTA,
    a precursor tolerance, a variable modification, a decoy and a 1% FDR
    are. Has heard of Comet and Percolator but never configured either.
    Has just installed CometGUI on their own computer and wants to search
    two mzML files from an Orbitrap Velos against a human FASTA (which
    contains no decoys), look at the results, and keep a record of what
    was done. Has not read the manual.*

The four questions
==================

At **every** action below, the team answers each question **yes or no**,
and says why (Wharton, Rieman, Lewis and Polson, 1994):

Q1 -- Will the user try to do this?
   Does the user, at this point, know this action is needed for their goal?
Q2 -- Will the user notice the control is there?
   Is the button, field or section visible and recognisable at this moment?
Q3 -- Will the user connect the control with what they want?
   Would its words make the user think "that's it"?
Q4 -- Will the user see that it worked?
   After the action, does CometGUI show progress or a result the user will
   understand as success (or as a clear failure)?

Every "no" is a finding. Record it (:doc:`recording`) with the step number
and the question number in *Heuristic or rule* (``Q1`` to ``Q4``).

Task script -- the action sequence
==================================

This is the **correct** sequence for the primary workflow (the
specification's *Definition of Done* and the user guide's
:doc:`/getting_started`), written from what CometGUI shows today. The driver
performs each step exactly as written, after the team has answered Q1 to Q3
for it, then the team answers Q4.

If CometGUI does not match a step as written -- a label differs, a control
is missing -- record that as a finding too, and continue as best you can.

**Install the tools**

1. CometGUI opens on the **Run** section. Read what it says about why
   **Run** is greyed out.
2. Press **Tool Manager** in the navigation on the left.
3. In the Comet row marked newest (Comet 2026.03.0), press **Install**. Wait
   for the row to say it is installed.
4. In the **Percolator 3.07.1** row, press **Install**. Wait as before.

**Choose the inputs**

5. Press **Comet Parameters**. The **Essentials** level is shown.
6. Under **Inputs**, press **Add spectrum files...** and choose the two
   mzML files.
7. Beside **Sequence database (FASTA)**, press **Choose...** and choose the
   FASTA.

**Configure the search**

8. Under **Search preset**, open **Search/acquisition preset**, choose the
   preset the team agrees fits the data (the three offered are
   **Low-res precursor, low-res fragments**, **High-res precursor, low-res
   fragments** and **High-res precursor, high-res fragments**; record which
   was chosen), and press **Preview changes...**. Read the comparison, then
   apply it.
9. Under **Precursor**, check the precursor tolerance and its units.
10. Under **Digestion**, check that the enzyme is trypsin.
11. Under **Variable modifications**, check that methionine oxidation is
    there.
12. Under **Decoys**, change the decoy source so that **Comet makes the
    decoys** (the FASTA has none). *(Break here.)*

**Choose Percolator and run**

13. Press **Percolator**. Look at which Percolator version will be used and
    why. Switch on **Limelight conversion** (needed for step 22).
14. Press **Run**. Read the check. When it says the search can run, press
    **Run**.
15. Watch the stage stepper and the **Console** until the run ends.

**Look at the results**

16. Press **Results**. Find how many PSMs and peptides pass at 1%.
17. Change the **PSM** q-value filter to 0.05 and check that the peptide
    filter did **not** change.
18. Find the **learned feature weights** and say which feature Percolator
    weighted most.
19. Export the PSM table to a file.

**Look at a spectrum**

20. Select one PSM in the table. Press **Visualisation**. Press **Open run
    in PDV** (CometGUI installs PDV first if needed), then **Draw the
    selected PSM's spectrum**.

**Limelight**

21. Press **Limelight**. Read whether this run can be converted.
22. Press **Convert**. (Do **not** upload unless the owner has arranged a
    Limelight server for this; the upload form may be looked at and
    discussed without sending.)

**Provenance**

23. Press **Provenance**. Find the Comet version and its SHA-256, the exact
    Comet command, and the ``comet.params`` the run used.
24. Copy the SHA-256 of one spectrum file.
25. Press **Open file location** and look at the run's folder.

**Come back later**

26. Close CometGUI. Open it again. Find the run just made, in **Results**
    and in **Provenance**.

The checklist
=============

Before signing off, the recorder ticks:

* [ ] the imagined user was read aloud and kept to;
* [ ] Q1 to Q4 were answered, yes or no with a reason, at all 26 steps (or
  a step was recorded as impossible, with why);
* [ ] every "no", and every place the product did not match the script, is a
  finding record with its step and question;
* [ ] the team agreed a severity for each (:doc:`recording`).

Recording
=========

Use :doc:`recording`; ``Participant code`` is ``walkthrough team``. It is
helpful also to keep a one-line-per-step table, which shows the session
was complete even where every answer was yes:

.. code-block:: text

   Step | Q1 | Q2 | Q3 | Q4 | Finding ids | Note
   -----+----+----+----+----+-------------+------
     1  |    |    |    |    |             |

Triage
======

Every finding goes into the triage route the owner chose (:doc:`triage`),
with activity ``AC-UX-03``.

Sign-off
========

To be filled in by the person who ran the activity. **Empty until then.**

.. code-block:: text

   AC-UX-03 -- Cognitive walkthrough of the primary workflow

   Team (names or roles):
   Date:
   Steps completed ____ of 26; steps impossible, and why:
   Findings: number ____, all entered in the triage route (yes/no)
   Run by (name):
   Signed (name and date):
