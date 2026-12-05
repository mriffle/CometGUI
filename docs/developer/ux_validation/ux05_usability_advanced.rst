.. _dev-ux-05:

=====================================================
AC-UX-05 -- Usability test, advanced Comet user
=====================================================

**What it is for.** Watch an advanced Comet user bring their own
parameters into CometGUI and change the less common settings. The question
is whether CometGUI gives an expert the whole of Comet, exactly, without
getting in the way. The specification asks for "a usability test with an
advanced Comet user using imported or custom parameters" (``AC-UX-05``).

**State:** not run. No participant, no session, no finding. The sign-off
block at the bottom is empty.

.. contents:: On this page
   :depth: 1
   :local:

Protocol
========

Who takes part
   At least **one**, better two or three, **advanced Comet users** -- the
   specification's *Advanced search-method developer*: someone who
   deliberately changes fragmentation, enzyme, modification, spectral
   processing, decoy or output settings, and edits ``comet.params`` by hand.
   They must **not** have worked on CometGUI.

How they are found
   **The owner decides.** Screen with: *Have you edited a comet.params file
   by hand for your own searches?* (must be "often"); *Have you used
   CometGUI before?* (must be no).

Who runs it
   A facilitator and, if possible, a note-taker, as for ``AC-UX-04``. The
   facilitator should know Comet's parameters well enough to follow what
   the participant does.

What is needed
   * A computer with CometGUI installed. To save time, Comet and Percolator
     may be installed beforehand in **Tool Manager** (this session is not
     about installing).
   * **The participant's own** ``comet.params`` -- ask them to bring one
     they have really used, with their own spectra and FASTA if they agree.
     If they cannot, the facilitator makes one beforehand: in CometGUI's
     **Comet Parameters**, press **Save parameter file...**, then change five
     or six values in the saved file with a text editor (for example the
     tolerances, the enzyme, a variable modification and
     ``num_output_lines``), and add one line Comet does not know, such as
     ``my_lab_note = 1``.
   * The test data (:ref:`dev-ux-validation`, *The test data*) if the
     participant brings no spectra.
   * A plain text editor on the computer, so the participant can open saved
     files.
   * The task cards below, and the recording template (:doc:`recording`).

How long
   About **90 minutes**: 10 introduction, 65 tasks, 15 questions.

What the participant is told
   The generic words on :ref:`dev-ux-validation` (*What participants are
   told*), and: *"You know Comet better than most. We want to know whether
   this program lets you do everything you do with comet.params -- and
   whether you would trust what it writes."*

When to help
   As for ``AC-UX-04``: after 3 minutes stuck, or when asked; the smallest
   hint; write it down; outcome ``H``.

Task script
===========

Task 1 -- bring your parameters in
   *"Load your own comet.params into CometGUI."*

   Facilitator: the control is **Import parameter file...** in **Comet
   Parameters**. Note how they read what CometGUI reports about the file:
   values it takes, parameters it does not know, any release migration it
   offers, and the choice to import nothing. A participant who does not
   know whether their file was taken as it is, is a finding.

Task 2 -- what differs from the defaults
   *"Show me only the settings in this configuration that differ from
   Comet's own defaults."*

   Facilitator: the **Modified only** filter of **Find a parameter**.

Task 3 -- a setting by Comet's name
   *"Change* ``minimum_peaks`` *to 15 and* ``remove_precursor_peak`` *to
   remove the precursor and its charge-reduced forms."* (Say the names; let
   them find the settings.)

   Facilitator: note whether they search by Comet's name, browse the
   **Advanced** categories, or use **Expert**, and whether the words shown
   for ``remove_precursor_peak``'s options are clear to them.

Task 4 -- a modification of your own
   *"Add phosphorylation of S, T and Y (79.966331) as a variable
   modification, with the neutral loss of phosphoric acid (97.976896), at
   most 3 per peptide."*

   Facilitator: the **Variable modifications** editor in **Essentials**.
   Ask them afterwards to show you the exact ``variable_modNN`` line
   CometGUI will write, and whether it is what they would have typed.

Task 5 -- semi-specific digestion
   *"Make it a semi-tryptic search, with up to 3 missed cleavages."*

Task 6 -- edit the file directly
   *"Now change one setting the way you are used to: by editing the text of
   the parameter file inside CometGUI."*

   Facilitator: the **Expert** level, its draft and **Apply draft...**. Then
   ask them to type a parameter name with a spelling mistake and apply.
   Note how the mistake is reported.

Task 7 -- undo
   *"Put the fragment-ion settings back to Comet's defaults, but keep
   everything else."*

   Facilitator: **Reset category...** in **Advanced**, or the field
   **Reset** buttons.

Task 8 -- save and check
   *"Save this configuration as a comet.params file, open it in the text
   editor, and tell me whether it says what you expect."*

   Facilitator: **Save parameter file...**. Write down anything the
   participant finds missing, reordered or reworded in the saved file.

Task 9 -- the Percolator side
   *"Use a different Percolator version from the default, and look at what
   changes."* Then: *"Find Percolator's less common settings."*

   Facilitator: the **Percolator** section's version choice and its
   explanation, and **Advanced settings**. Note whether the participant
   understands why a version is not offered, if one is not.

Task 10 -- run and prove it
   *"Run the search. Then show me the exact Comet command and parameter
   file this run used, and check them against the file you saved."*

   Facilitator: **Run**, then **Provenance**. Success = they find the
   command and the run's ``comet.params`` and compare them.

Task 11 -- rescore without searching again
   *"Rescore this run with different Percolator settings, without running
   Comet again."*

   Facilitator: **Rerun Percolator from the last run** in the
   **Percolator** section, or the rerun preview in **Run** after changing
   only a Percolator setting.

Questions afterwards (about 15 minutes)
---------------------------------------

#. Is anything you set in ``comet.params`` impossible or awkward here?
#. Did CometGUI ever change a value you did not ask it to change? Did you
   notice at the time?
#. Would you trust the saved ``comet.params`` and the run's record to
   reproduce this search? Why, or why not?
#. Where was CometGUI slower than editing the file? Where faster?
#. Optional: the System Usability Scale, as for ``AC-UX-04``.

The checklist
=============

The note-taker watches for:

* [ ] any value that ends up different from what the participant set or
  imported, however small (formatting, units, rounding) -- always a
  finding, severity 4 if it changes the search;
* [ ] imported parameters CometGUI did not understand, and whether the
  participant noticed them;
* [ ] the route the participant took to each setting (search, Advanced,
  Expert), and how long it took;
* [ ] Comet names the participant used that **Find a parameter** did not
  find;
* [ ] messages CometGUI showed (copy the words);
* [ ] anything the participant believed was done that was not (outcome
  ``W``).

After all sessions, the facilitator ticks:

* [ ] every task has an outcome code and a time for every participant;
* [ ] the saved file from task 8 and the run's ``comet.params`` from task 10
  were compared, and every difference is a finding or explained;
* [ ] every finding is in the triage route.

Recording
=========

Session and finding records as on :doc:`recording`, and a task table as for
``AC-UX-04``. Keep the participant's imported file only if they agree, and
never in this repository.

Triage
======

Every finding goes into the triage route the owner chose (:doc:`triage`),
with activity ``AC-UX-05``.

Sign-off
========

To be filled in by the person who ran the activity. **Empty until then.**

.. code-block:: text

   AC-UX-05 -- Usability test with an advanced Comet user,
               imported or custom parameters

   Sessions (codes and dates):
   Participants (codes only, with profile in words):
   Parameters used (participant's own / facilitator-made):
   Task outcomes summarised (per task: S / H / F / W counts):
   Findings: number ____, all entered in the triage route (yes/no)
   Run by (name):
   Signed (name and date):
