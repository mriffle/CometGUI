.. _dev-ux-triage:

=====================
Triage of UX findings
=====================

The specification says issues found in the UX activities "shall be tracked
like software defects". This page is where that happens, unless the owner
chooses the issue tracker instead.

.. contents:: On this page
   :depth: 1
   :local:

Which route -- the owner decides
================================

Either:

**A. This page.** Findings are added as rows of the tables below by whoever
ran the session (or a developer working from their records), in a commit,
and the documentation build checks the page. Good for a small number of
findings and for keeping the record next to the code.

**B. The project's issue tracker** (its GitHub repository). One issue per merged finding, titled with its finding id,
labelled ``ux`` and with the activity's criterion (``AC-UX-04``, ...), and
linked from a one-line row here. **The owner, or someone the owner names,
creates the issues.** The agent that prepared these pages filed none, on
GitHub or anywhere else.

Until the owner chooses, use A.

How a finding is triaged
========================

Soon after each session (the owner sets how soon), the owner or someone the
owner names, with one developer, reads each new finding and gives it:

#. a **decision** -- *fix before release*, *fix later*, *will not fix* (with
   the reason in one sentence), or *not a problem* (severity 0);
#. a **severity** confirmed or changed from the recorder's (:doc:`recording`);
#. **who** does it, if it is to be fixed;
#. once fixed, the **commit** or release that fixed it, and who checked the
   fix with the original step of the task script.

A severity 4 or 3 finding is *fix before release* unless the owner records
why not. The criterion ``AC-UX-02`` explicitly needs every heuristic
evaluation finding to carry a decision; the others need it too before the
activity is signed off.

Findings from the six activities
================================

**None yet.** No activity has been run (2026-12-05). Add rows here; never
add a row for a session that did not happen.

.. list-table::
   :header-rows: 1
   :widths: 12 9 8 31 6 14 20

   * - Finding id
     - Activity
     - Step
     - What was seen (short)
     - Sev.
     - Decision
     - Owner / fixed in
   * - *(none)*
     -
     -
     -
     -
     -
     -

Agent review defects (not from a UX activity)
=============================================

**Agent review, not a UX activity; does not satisfy any AC-UX criterion.**
These came from the software agent's own keyboard and heuristic review
(:doc:`agent_review`, which has the full text and evidence of each). They
are product defects to triage like any other, but they are **not** findings
of any of the six activities and count towards none of them. Triage is the
owner's: on 2026-12-05 the owner decided to fix AR-02 to AR-07 before release
and to leave AR-01 to the ``AC-UX-06`` keyboard session. A row's decision is
entered by the unit that carries it out, so a row still empty has not been
dealt with yet.

.. list-table::
   :header-rows: 1
   :widths: 9 13 40 8 14 16

   * - Id
     - Source
     - What was observed (short)
     - Sev. (agent's)
     - Decision
     - Owner / fixed in
   * - AR-01
     - agent review
     - Comet Parameters, Essentials: 719 tab stops (614 in Variable
       modifications); Decoys reached at Tab 715.
     - 2
     - Not triaged: recorded for the owner's AC-UX-06 keyboard session
       (owner, 2026-12-05)
     - :doc:`ux06_keyboard_accessibility`
   * - AR-02
     - agent review
     - Expert draft: Tab types a tab character and keeps the focus; Ctrl+Tab
       leaves; nothing on screen says so.
     - 2
     - Fix before release (owner, 2026-12-05)
     - Phase 16 unit 16j, ``09a751c0``
   * - AR-03
     - agent review
     - Results: focus on the PSM table's "PEP" sort control is outside its
       scroll area at 1280 by 800.
     - 2
     - Fix before release (owner, 2026-12-05)
     - Phase 16 unit 16j, ``dbdc1c58``
   * - AR-04
     - agent review
     - Development notes naming project phases shown in every section; the
       Comet Parameters one says Expert and presets are "still to come".
     - 2
     - Fix before release (owner, 2026-12-05)
     - Phase 16 unit 16h, ``f4b350d3``
   * - AR-05
     - agent review
     - Tool Manager shows internal tool identifiers ("pdv 2.7.0",
       "limelight-converter 2.8.1") and raw capability codes.
     - 1
     - Fix before release (owner, 2026-12-05)
     - Phase 16 unit 16i, ``a1ad2d9b``
   * - AR-06
     - agent review
     - FASTA field shows Comet's placeholder ``/some/path/db.fasta`` with
       "No problems." above "Database file: Not found".
     - 2
     - Fix before release (owner, 2026-12-05)
     - Phase 16 unit 16h, ``0525e157``
   * - AR-07
     - agent review
     - Learned-feature-weights column headers truncated ("Spli...",
       "Standar...") at 1280 by 800.
     - 1
     - Fix before release (owner, 2026-12-05)
     - Phase 16 unit 16i, ``adc1b4c6``

.. _dev-ux-triage-observations:

Observations for the owner's UX sessions
========================================

**Not findings, and not triaged.** An observation is something noticed while
the product was being changed, recorded here so that the person who runs the
named session looks at it after their own pass. No decision has been made on
any row and no product change was made for it; a session that confirms one
records its own finding in the first table.

.. list-table::
   :header-rows: 1
   :widths: 9 20 41 14 16

   * - Id
     - Source
     - What was observed (short)
     - Decision
     - Session
   * - OB-01
     - Placed by tier 1's ruling of 2026-12-06 (``p16b-owner-1206``, item
       6), from Phase 16 unit 16i
     - Results: the PSM table's column headings say their sort order in words
       ("Score, ascending", "Score, descending"), while the learned feature
       weights table, since unit 16i, shows an arrow after the name
       ("Mean absolute ▼"). The two tables of one section say the same thing
       two ways.
     - Not triaged: recorded for the owner's UX sessions, no change made
     - :doc:`ux06_keyboard_accessibility` (K12)
