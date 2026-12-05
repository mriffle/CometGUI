.. _dev-ux-recording:

===================================
Recording template and severity
===================================

All six activities write their findings the same way, so that one triage
table (:doc:`triage`) can hold them all. Copy the templates below into a
plain-text file, a spreadsheet or a paper form -- whichever is easiest in the
room -- and type them into the triage route afterwards.

.. contents:: On this page
   :depth: 1
   :local:

The session record
==================

One per session (one per evaluator for ``AC-UX-02``).

.. code-block:: text

   Activity:            AC-UX-0_
   Session code:        UX0_-S_          (for example UX04-S2)
   Date:
   Run by:              (the facilitator's or reviewer's name or role)
   Participant code:    P_               (never a name; "none" for 02 and 03)
   Participant profile: (role and experience in words, e.g. "postdoc,
                         5 years of DDA proteomics, uses Comet through
                         another pipeline" -- nothing that identifies them)
   CometGUI version:    (from the package file name, e.g. 1.0.0)
   Package SHA-256:
   Computer:            (operating system and version; screen size)
   Data used:           (the project's test data, or "participant's own")
   Started / ended:
   Tasks attempted:     (numbers from the task script)
   Recorded?:           (no / screen / audio -- and where it is kept)
   Notes on the session itself (interruptions, network trouble, ...):

The finding record
==================

One per problem seen. **Write what happened, not what should be done** --
the fix is decided at triage.

.. code-block:: text

   Finding id:          UX0_-S_-F__      (for example UX04-S2-F07)
   Activity:            AC-UX-0_
   Task / step:         (the number in the task script or checklist)
   Participant code:    P_  (or "evaluator E2", or "walkthrough team")
   Where in CometGUI:   (section and control, in the words on the screen)
   What was seen:       (what the person did, said or could not do;
                         quote their words where useful)
   What they expected:
   How it ended:        (succeeded alone / succeeded with a hint /
                         gave up / facilitator stepped in)
   Severity:            0-4 (scale below)
   Heuristic or rule:   (for 02: the heuristic number; for 06: the
                         checklist item; otherwise leave blank)
   Seen by others?:     (other participants or evaluators who hit it)
   Evidence:            (screenshot file name, recording time, or "notes")

The severity scale
==================

Nielsen's five-point severity rating, in plain words. Give the severity for
the problem as a whole, thinking of how often people will meet it, how badly
it stops them, and whether it happens again every time.

.. list-table::
   :header-rows: 1
   :widths: 10 22 68

   * - Rating
     - Name
     - Means
   * - 0
     - Not a problem
     - On reflection, not a usability problem at all. Record it anyway if
       someone raised it, so it is not raised again.
   * - 1
     - Cosmetic
     - Noticed, but it did not slow anyone down. Fix if there is time.
   * - 2
     - Minor
     - Slowed someone down or confused them briefly; they got past it alone.
   * - 3
     - Major
     - Someone needed help, made a mistake that mattered, or nearly gave up.
       Should be fixed before release.
   * - 4
     - Catastrophe
     - Someone could not finish an essential task, or could have got a wrong
       scientific result without knowing it. Must be fixed before release.

A problem that could produce a **wrong result without the user knowing** --
for example a setting that is not what it appears to be -- is a 4 however
rarely it happens.

Task outcome codes
==================

For the usability tests (``AC-UX-04`` and ``-05``), record each task's
outcome with one of these, and its time from "please start" to the outcome.

``S``
   Succeeded without help.
``H``
   Succeeded after a hint from the facilitator (write the hint down).
``F``
   Failed: gave up, or the facilitator stopped the task.
``W``
   Believed they had succeeded, but had not (for example, ran the search
   without the setting they were asked to change). Always also a finding.
