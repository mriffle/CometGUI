.. _dev-ux-validation:

=========================================
UX validation: the six activities, ready
=========================================

Before CometGUI is released, **people** have to try it and say what is hard
to use. The specification names six such activities (*UX validation
activities*; ``AC-UX-01`` to ``AC-UX-06``). Each needs a real person to take
part and a real person to run it, so no automated test and no software agent
can complete one. They are owner-scheduled human sign-offs.

This part of the guide is everything needed to run them **without asking a
developer**. Each activity has its own page with the same six parts:

#. **the protocol** -- who takes part, how they are found, what they need,
   how long it takes, and what they are told;
#. **the task script** -- what the participant is asked to do, step by step,
   written from what CometGUI does today;
#. **the checklist** -- what the person running the session looks for;
#. **the recording template** -- how to write down what was seen;
#. **where findings go** -- the triage route (:doc:`triage`);
#. **the sign-off block** -- left empty for the person who ran it.

.. important::

   **State on 2026-12-05: none of the six activities has been run.** No
   participant has been recruited, no session has taken place, and every
   sign-off block on these pages is empty. These pages were prepared by a
   software agent in Phase 16, unit 15. Nothing on them is a finding.

   Separately, that agent ran **its own** keyboard and heuristic review to find
   defects early (:doc:`agent_review`). That review is *an agent review, not a
   UX activity; it does not satisfy any AC-UX criterion*, and the defects it
   found are filed in :doc:`triage` marked that way.

.. toctree::
   :maxdepth: 1
   :caption: The six activities

   ux01_task_analysis
   ux02_heuristic_evaluation
   ux03_cognitive_walkthrough
   ux04_usability_routine
   ux05_usability_advanced
   ux06_keyboard_accessibility
   recording
   triage
   agent_review

.. contents:: On this page
   :depth: 1
   :local:

The six, at a glance
====================

.. list-table::
   :header-rows: 1
   :widths: 12 30 30 14 14

   * - Criterion
     - Activity
     - Who takes part
     - About how long
     - Page
   * - ``AC-UX-01``
     - Domain and task analysis: how an experienced Comet user works today,
       and whether CometGUI fits that work
     - One (or more) experienced Comet users; one interviewer
     - 90 minutes
     - :doc:`ux01_task_analysis`
   * - ``AC-UX-02``
     - Heuristic evaluation: CometGUI inspected against ten named usability
       rules, and every problem triaged
     - Two or three evaluators who did not build CometGUI; no participant
     - 2 hours each, plus 1 hour together
     - :doc:`ux02_heuristic_evaluation`
   * - ``AC-UX-03``
     - Cognitive walkthrough of the primary workflow, step by step
     - Two to four reviewers together, one acting as recorder
     - 2 to 3 hours
     - :doc:`ux03_cognitive_walkthrough`
   * - ``AC-UX-04``
     - Usability test with a routine proteomics user
     - One (better, three to five) routine proteomics users who have not
       worked on CometGUI; one facilitator
     - 75 minutes a session
     - :doc:`ux04_usability_routine`
   * - ``AC-UX-05``
     - Usability test with an advanced Comet user, using their own or
       imported parameters
     - One (better, two or three) advanced Comet users; one facilitator
     - 90 minutes a session
     - :doc:`ux05_usability_advanced`
   * - ``AC-UX-06``
     - Keyboard-only and accessibility review
     - One reviewer (better, also one screen-reader user)
     - 2 to 3 hours
     - :doc:`ux06_keyboard_accessibility`

A sensible order is 01, then 02 and 03 (which need no participant), then 04
and 05, then 06 on the build that will be released. Each page says what the
activity needs from the ones before it; none strictly depends on another.

What the owner decides
======================

These are the owner's choices, not a developer's or an agent's. Each page
repeats the ones that concern it.

* **Who takes part, and how they are found** -- colleagues, collaborators,
  a mailing list. The pages say what kind of person is needed, never who.
* **Who runs each session.** Someone who did not build CometGUI is better:
  people who know the design explain it without meaning to.
* **Where findings are triaged** -- the table in this repository
  (:doc:`triage`) or the project's issue tracker. If the issue tracker is
  chosen, **the owner (or someone the owner names) creates the issues**; the
  agent that prepared these pages filed none, on GitHub or anywhere else.
* **Which build is tested.** All six should use the same release candidate,
  named in each record by its version and the SHA-256 of the package.
* **Whether sessions are recorded** (screen or audio), and how recordings
  are kept and deleted. The pages work with notes alone.

What every session needs
========================

A computer
----------

Any computer CometGUI supports (:doc:`/platform_support`): Linux x86-64,
Windows x64 or an Apple-silicon Mac. Use the participant's usual kind of
computer where possible. It needs:

* a screen of at least 1280 by 800, a keyboard and a mouse (for 06 the mouse
  is put away);
* an internet connection to GitHub, because CometGUI downloads Comet,
  Percolator, PDV and the Limelight converter from their publishers the first
  time (:doc:`/tool_manager`);
* free disk space: PDV alone is a download of about 100 MB; leave at
  least 1 GB free.

The installed package
---------------------

Install CometGUI from its release package as a user would
(:doc:`/installation`), and check the package's SHA-256 against the release's
``SHA256SUMS`` first. Write the version and the checksum in the record.

**Start every participant from a fresh CometGUI**, with no tool installed and
no earlier run, unless the task script says otherwise: on the session
computer, under a user account made for the sessions, delete CometGUI's
application data folder before each session --

* Windows: ``%APPDATA%\CometGUI``
* macOS: ``~/Library/Application Support/CometGUI``
* Linux: ``~/.local/share/cometgui`` (or under ``$XDG_DATA_HOME``)

-- and nothing else. (Where these folders are is on :doc:`/workflow`.) The
first install of the tools then takes a few minutes of download; that wait is
part of what a new user meets and is worth watching.

The test data
-------------

A participant who brings their **own** spectra and FASTA gives the most
realistic session; ask them to, if the owner agrees and the data may be used
for this. Otherwise use the project's own test data, which is what the
automated tests search:

.. list-table::
   :header-rows: 1
   :widths: 40 60

   * - File
     - Where it comes from
   * - ``uniprot-human-2026_02-k562-subset.fasta``
     - In the repository: ``fixtures/human-k562-subset/``. 3,698 human
       proteins from UniProt release 2026_02 (CC BY 4.0; ``ATTRIBUTION.txt``
       beside it). It holds **no decoys**: Comet must be told to make them
       (Essentials, *Decoys*).
   * - ``20100614_Velos1_TaGe_SA_K562_3.mzML`` and ``..._4.mzML``
     - **Not** in the repository (they are never committed). Human K562
       lysate, LTQ Orbitrap Velos, 728 and 610 MS2 spectra. A developer
       fetches them by checksum with ``bash scripts/fixtures/fetch-fixture.sh
       --dest <folder>`` (:doc:`../test_fixtures`).

The spectrum files arrive from their source with Windows line endings added
in transit. The automated tests always search a copy with those removed, and
the sessions should do the same, so that a session tests CometGUI and not the
download. On Linux or macOS, for each file::

    tr -d '\r' < 20100614_Velos1_TaGe_SA_K562_3.mzML > K562_3.mzML

Put the two prepared spectrum files and the FASTA in one folder whose path
has only plain letters, digits, hyphens and underscores -- for example
``C:\ux-session`` or ``~/ux-session`` -- and give the participant only that
folder. (Why the folder name matters: :doc:`/known_limitations`.)

With this data a complete search took under a minute on the project's
development computer; allow a few minutes on a laptop. Exact result numbers
are not part of any task.

What participants are told
--------------------------

Read this aloud at the start of every session with a participant (01, 04,
05, and 06 when someone other than the reviewer takes part). Change the words
to fit; keep the meaning.

    *Thank you for helping. We are testing the software, not you: if
    something is hard, that is the software's fault, and it is exactly what
    we need to find. Please think aloud -- say what you are looking for,
    what you expect, and what surprises you. I may not answer questions
    during a task, because I want to see what the software alone tells you;
    I will answer them afterwards. You can stop at any time without giving
    a reason. I will take notes. Your name will not be written in the
    notes: you will be "P1" or similar. [If recording: The session is
    recorded only if you agree; the recording is used only to check the
    notes and is deleted afterwards.] Is that all right?*

Ask for the participant's agreement in the way the owner's institution
requires, if it requires one. Never write the participant's name in a record
or in this repository: use a **participant code** (``P1``, ``P2``, ...), and
keep any list matching codes to names outside the repository, or not at all.

How to record and triage
========================

One recording template and one severity scale are shared by all six: see
:doc:`recording`. Findings are moved into the triage route chosen by the
owner: see :doc:`triage`.

When an activity is complete
============================

An activity is complete when its sessions have been run, every finding is in
the triage route with a decision, and the person who ran it has filled in the
sign-off block on its page (or in the record the owner keeps instead). The
traceability map then records the criterion as signed off; until then it
stays an open human sign-off (:doc:`../traceability`).
