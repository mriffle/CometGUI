=====================================================
PHASE-16 brief -- tier 1 to the phase orchestrator
=====================================================

:Phase: 16 -- Documentation and Release Qualification
:Tier: 2 -- phase orchestrator (one fresh agent, one phase)
:Dispatched by: Main orchestrator, session 12
:Date: 2026-11-12
:Depends on: Phase 15, signed off PARTIAL on 2026-11-07 (performance runner,
   platform). The owner paused the project after it and resumed it on
   2026-11-12: *"Proceed with phase 16"*. On the same day the owner decided
   ``D-016``, ``D-017``, ``D-018``, ``D-019`` and the CI half of ``D-006``,
   amended ``D-006`` part 1, and added two pieces of work to this phase. **No
   ``D-`` item is open.** ``D-009`` is provisional and stays as it is.
:Runs alongside: **nothing.** You are the only phase live in this tree.

.. note::

   Written and owned by tier 1. Do not edit it. Everything you produce goes in
   ``handoffs/PHASE-16-worklog.rst`` and ``handoffs/PHASE-16-handoff.rst``,
   which are yours. You do not edit ``STATUS.rst``, ``DECISIONS.rst``,
   ``phases/``, ``specification.rst`` or ``CLAUDE.md``. If one of them is
   wrong or needs amending, say so in your handoff and tier 1 does it.

.. _p16b-builds:

Build economy -- the owner's standing rule, read before anything else
=====================================================================

The owner has said it three times (2026-09-17, 2026-09-18, 2026-10-01):
*running the whole build/test suite takes a very long time and slows
development; do not do it as routine.* At the Phase 15 sign-off
``scripts/build.sh`` took 144 minutes and ``scripts/verify-all-gates.sh`` 95
(four controls at once on this 64-core host; serial on 4 cores or fewer).
**Keep it from growing.**

#. **Neither you nor any unit agent runs** ``scripts/build.sh`` **or**
   ``scripts/verify-all-gates.sh`` **in full.** No opening baseline: tier 1 ran
   both at ``9c35e46``, and only a scan repair and documentation have landed
   since. Tier 1 runs them once more, at **this** phase's exit gate.
#. **The inner loop is** ``bash scripts/dev-verify.sh`` -- it maps the diff to
   the modules it can break (``--dry-run`` shows the selection; ``--mutation``
   adds PIT over the changed classes). It is never a gate.
#. **Unit sign-off** is: read the diff, run the affected module's tests with
   ``verify`` (not ``test``), targeted PIT where gated Java changed, your own
   production-code injections, and ``scripts/ci/docs-build.sh`` if ``.rst``
   changed. Nothing wider -- **but not narrower either**: run ``bash
   scripts/verify-all-gates.sh --only NAME`` for every gate whose harness reads
   what the unit changed (read ``--help`` and ``--list``). Several ``--only``
   names run side by side; ``--jobs 1`` is serial.
#. **``--only tests`` takes about 90 minutes**, and any change to
   ``scripts/build.sh``'s gates stage, the POMs' coverage or PIT settings, or
   the evidence census makes it relevant. ``D-016`` and ``D-017`` both do. Run
   it once for the unit that lands them, detached (``setsid nohup ... &``),
   with a loop that waits for its exit line.
#. **Never end your turn while your own check or your own agent is still
   running.** Nothing will wake you; three orchestrators have stalled for
   exactly this reason. Wait in the foreground or in a poll loop.
#. Pass this section **verbatim** to every unit agent. They do not see this
   brief otherwise.

Read first, in this order
=========================

Read them properly, not by grep.

#. ``ONBOARDING.rst`` -- all of it.
#. ``CONTRIBUTING.rst`` and ``docs/developer/testing.rst``.
#. ``phases/PHASE-16-release.rst`` -- your scope, the launcher warning at its
   head, *The CI fixture*, *The Thermo RAW fixture*, and the **nine** exit-gate
   items. That gate is the standard; you may not weaken any part.
#. ``specification.rst`` (revision 24) -- every ``R-DOC`` rule, ``R-SEC-01``,
   ``R-TEST-02``, ``R-TEST-07``, the Definition of Done, the platform tiers,
   and ``AC-DOC-01``, ``AC-DOC-02``, ``AC-REL-01``..``03``,
   ``AC-UX-01``..``06``, ``AC-TST-02``, ``AC-TST-07``, ``AC-TST-10``,
   ``AC-TST-11``.
#. ``DECISIONS.rst`` -- ``D-001``, ``D-006`` **in full, including its
   amendment and the RAW plan**, ``D-008``, ``D-009``, ``D-011``, ``D-016``,
   ``D-017``, ``D-018`` and ``D-019``.
#. ``STATUS.rst`` -- the header, *Risks currently live*, *Platform divergence,
   in two tiers*, and ``status-p15-signed`` with its residue list.
#. ``handoffs/PHASE-15-handoff.rst`` and ``handoffs/PHASE-14-handoff.rst``
   (the matrix, the goldens and their review records, the nightly jobs, the
   packaged end-to-end harness). ``docs/feasibility/small-thermo-raw-files.rst``
   for the RAW candidates and how they were measured.

What this phase is, plainly
===========================

Everything between a working application and a release someone else can
install, trust and cite: the documentation, the release artefacts and their
checksums, the licence audit, CI that runs on real data, and the preparation
of the checks only a person can make. It is the last phase. Much of its gate
cannot be met by an agent, and your job includes saying exactly which parts
those are.

Obligations
===========

#. **The CI fixture** (``phases/PHASE-16-release.rst``, *The CI fixture*; gate
   item 8). Do it early: the trimmed FASTA changes the fixture's digest, so
   every golden, the performance baseline and any test pinning a count moves
   with it, and later units build on the result. Follow the eight steps in
   order. The floors for the acceptance check are your proposal from what you
   measure; record them as a design decision and tier 1 confirms them at
   sign-off. The trimmed FASTA is committed with UniProt's attribution
   (``D-018``); **the K562 mzML files are never committed.** The scripts and
   stub messages that still say ``D-006`` is open are corrected as you wire
   each job.
#. **The Thermo RAW fixture** (*The Thermo RAW fixture*; gate item 9). The
   first step is a trial on a Windows runner, and it comes before any of the
   rest is built. The file is ``ph050213_18.raw`` (``D-019``), the fallback
   ``ph280213_36.raw``; no other file without the owner. It is fetched by
   checksum from PRIDE and never committed. **ThermoRawFileParser does not
   enter the repository, the build or any CI job.** If no candidate reads on
   Windows, take the job out of the nightly, record ``AC-TST-11`` as not met
   and say so; never a step that exits 0 having tested nothing.
#. **``D-016``, option B.** Add the command-builder and stage-invalidation
   classes of ``org.cometgui.workflow.*`` to PIT's targets, graded per package
   as ``D-014`` and ``D-015`` require. **Measure the added wall clock first**
   and record it. If it adds more than about fifteen minutes to the build on
   this host, stop that unit and escalate to tier 1 with the figure before
   adopting it. A package that falls below 80% gets tests, never an exclusion.
#. **``D-017``, option A.** ``cometgui-workflow`` and ``cometgui-results`` are
   held to 90% lines and 85% branches. Raise the two thresholds and show the
   raised gate red on a deliberate defect.
#. **GitHub-hosted runners have 2 or 4 cores** (owner, 2026-11-05). Every CI
   job must fit that; every concurrency setting falls back to its serial value
   at 4 cores or fewer.
#. **Runner evidence, and the one kind of push you may make.** Gate items 3,
   8 and 9, ``AC-TST-07`` and the RAW trial need Windows and macOS runners,
   which only GitHub has. **You, the orchestrator -- not a unit agent -- may
   push branches named** ``phase16/...`` **to** ``origin`` to run workflows
   there, and read the results through the GitHub API with the credential git
   already uses. Never ``main``, never a tag, never a force-push, never a
   deleted remote branch, never a pull request, issue or release. Never print
   or store the credential. Nothing with a real secret or a spectrum file goes
   into a pushed branch. Record every pushed branch and every run you rely on
   (URL, commit, conclusion) in the work log; tier 1 re-reads them.
#. **Release artefacts for every tier-1 platform**, with checksums and an
   SBOM, built by the release workflow on that platform's runner, and the
   packaged end-to-end run on each (``AC-TST-07``). A fresh hosted runner is
   honest evidence for the automated half of gate item 3; say what it does
   and does not show against the Definition of Done. Signing and notarisation:
   there is no infrastructure, so record them as not done and what they would
   need. The launcher's UTF-8 locale and ``--enable-native-access`` are in the
   phase document's opening warning; prove the locale repair with a non-ASCII
   path through the packaged launcher, not with a system property.
#. **The documentation**: the complete user and developer trees, platform
   support and troubleshooting stated plainly, the generated parameter
   reference, ``docs/developer/releasing.rst`` and the release checklist. The
   repository has a ``.readthedocs.yaml``; whether a Read the Docs project is
   connected is not in your hands. Prove the same tree builds the way that
   configuration says, and record the hosted build as unverified unless you
   can see it. Create no account anywhere.
#. **Traceability** (gate item 2). Six criteria carry a "planned, phase 15"
   entry for their unmet halves (``AC-TST-01``, ``-02``, ``-03``, ``-10``,
   ``-11``, ``AC-RES-10``); re-home each to what actually proves it or record
   it as unmet. Do not mark a criterion tested that is not.
#. **The licence audit** (``AC-REL-03``, a human sign-off). Compile it
   completely -- every bundled and transitive component, every managed tool,
   and every data file the repository or its tests hold or fetch, with source,
   licence and attribution -- and leave the sign-off line empty.
#. **The six UX-validation activities** (``AC-UX-01``..``06``) are done by
   people. Prepare each so a person can run it without you: the protocol, the
   task script, the checklist, the recording template, and where findings are
   triaged. You may run an agent's own heuristic and keyboard review to find
   defects, labelled as that. **Never write a finding, a participant or a
   sign-off that did not happen.**
#. **Phase 15's residue** (``status-p15-signed``): the eight product defects
   and the one test defect listed there. Fix each with a test that proves the
   value; a defect you decide not to fix is recorded with its reason.
#. **``D-009``**: the copyright line stays exactly as it is. Do not name a
   holder.

Standing rules
==============

* **Serial is the default** (owner, 2026-08-31). Parallel units need a recorded
  argument that collision is *impossible*. None will exist here.
* **Sign-off means you saw it go red for a reason you chose.** Inject into
  **production** code, prove the edit landed (the old anchor is gone, not just
  a marker found), restore and verify with ``sha256sum -c``. **Count the tests
  that ran** before believing a red or a green. Use a private scratch
  directory per agent.
* **A test proves the value, not that nothing threw.**
* **Audit the population, not only the number**: every class in
  ``target/classes`` appears in the coverage and mutation reports.
* **A golden is regenerated because its input changed, with its review record
  (``R-TEST-07``), never to turn a red run green.**
* **No test reaches a real Limelight server or any network host but the
  tools' pinned upstream releases and the fixture's pinned sources.**
* ``D-001`` attribution applies as before.
* Never weaken a gate, checksum, validation rule or threshold; never add to
  the pinned survivor set. Raise floors, never lower one. A new harness for
  this phase's gate, registered additively in ``scripts/verify-all-gates.sh``,
  is approved. **Keep it lean** and say what it costs.
* **On a red check, fix the root cause and continue** (owner, 2026-10-01);
  record it and report it.
* Nothing is installed on the host. Downloads are untrusted data: each in its
  own directory under ``scratch/``, scripts elsewhere.
* Commit with an explicit pathspec, never ``git add -A``.
* All documentation is reStructuredText and passes ``scripts/ci/docs-build.sh``.
* Escalate upward only. Never contact the owner or answer a ``D-`` item.
* **If your own context runs short**, stop at a unit boundary, bring the work
  log up to date, write the handoff and report. A successor picks it up.

Not yours
=========

Choosing or changing a fixture file; committing spectrum data; naming a
copyright holder; signing off anything marked for a person; creating accounts
or releases; pushing ``main``; new product features beyond the residue list.

Report back
===========

When the phase ends -- finished, stalled or stopped -- write
``handoffs/PHASE-16-handoff.rst`` for a successor who cannot ask you
questions, and report to tier 1: commits; each of the nine gate items with its
evidence (met, partial with the residue named, or unverifiable and why); every
runner run relied on; the trimmed FASTA's size, record count and measured
floors; the cost of ``D-016``; the RAW trial's outcome; what waits on a
person, item by item, with the material you prepared for them; the injections
you used; and anything escalated. Report only when finished or genuinely
blocked; the owner wants no interim pauses. Short and factual; every claim is
re-run, not read.

.. _p16b-resume:

Resume -- 2026-11-12, for the second orchestrator
=================================================

The owner paused this phase after its second unit and has resumed it:
*"Resume phase 16"*. You are a fresh orchestrator and the only agent live in
the tree. Everything above still binds you, except where this section says
otherwise. It is written and owned by tier 1.

**Read, after the list above:** ``handoffs/PHASE-16-handoff.rst`` (the pause
record) and ``handoffs/PHASE-16-worklog.rst`` in full, then
``docs/developer/test_fixtures.rst``. The work log is now yours: continue
it, keep its sixteen unit numbers, and keep your predecessor's design
decisions ``P16-1`` to ``P16-7`` unless you record why one changes. At the
end you replace the pause handoff with the phase-end handoff the brief asks
for; what the pause record says about units 1 and 2 goes into it.

**Units 1 and 2 are accepted** by your predecessor. You do not redo them.
Tier 1 re-reads both at the phase's sign-off.

**One thing above is no longer true:** a ``D-`` item is open. ``D-020``
(``DECISIONS.rst``) -- read it.

Tier 1's answers to what was escalated
--------------------------------------

#. **The floors are confirmed** as proposed, in
   ``scripts/fixtures/fixture-acceptance.json``. Tier 1 ran the acceptance
   check and its self-test itself on its own copy of the fixture and saw
   what the work log records. Three conditions:

   * No floor moves, and the committed FASTA does not change, without tier
     1. A floor is never set from the run it is judging.
   * They were measured on Linux x86-64 only. If the check is red on a
     runner of another platform, that is a finding: record the counts and
     bring them to tier 1. Do not adjust anything to make it green.
   * Only one criterion catches over-filtering, by a margin of 93 PSMs.
     Keep the self-test (red on the identified proteins alone) in whatever
     runs the check in CI, so that margin is watched.

#. **Percolator's warning is** ``D-020``, **open, and the owner has been
   asked.** The owner's answer comes to you from tier 1 as a message. Until
   it does:

   * Do not start any unit, or part of one, that regenerates a golden, a
     pinned digest or a pinned count from the trimmed FASTA, or that wires
     that fixture into a CI job. That is unit 5 in all its parts, unit 7,
     and the fixture-dependent part of unit 10.
   * Run what does not depend on it, in this order unless you record a
     reason: 3, 4, 6, then 8 and 9, 11, and 12 to 16 as far as each can go
     without the fixture.
   * If you reach the point where nothing else can proceed and no answer
     has come, bring the work log up to date and end your turn saying
     exactly that. Do not guess the answer and do not proceed on the
     recommendation.
   * Whatever the answer, the acceptance check goes on printing the warning
     wherever Percolator gives it.

#. **Unit 5 is split, by you, before any of it is dispatched.** Four
   rulings bound the split:

   * **Nothing in the tree depends on the whole proteome when unit 5 is
     done** -- no test, script, gate or job reads it, a file cut from it, or
     an output of a search against it. The one exception is
     ``fixture-fasta.sh verify --source``, the proof that the committed
     FASTA can be rebuilt. The phase document now says this.
   * **The tests that search the proteome's first 1,000 records** take their
     input from the committed FASTA instead. Whether they search all of it
     or a cut of it is yours to decide, by measured test time, and recorded.
     The committed index headers and every count pinned from that search
     are taken again from the real binaries, never edited by hand to match.
   * **The tests that cancel a search** must still catch Comet while it is
     really searching. Give them a search that lasts long enough from the
     same spectra and the committed FASTA, by search settings. Never a
     sleep, never a stand-in for a binary where the real one was used, never
     the whole proteome. Each is shown red with cancellation broken in
     production code. The ``cancel-comet`` performance threshold is taken
     again by the recorded procedure, not loosened by hand. If no settings
     give a window that holds on a two-core runner, stop and bring tier 1
     the timings.
   * **Phase 00's search outputs** (``scratch/scientific-path``) are made
     again by the same script against the committed FASTA, once, in a part
     of their own, and the digests and counts the tests pin are taken from
     the new files. This is a change of input, recorded as one; the counts
     are checked against the product's own readers and an independent count,
     as the present ones were. **Say, by count and by name, which tests do
     not run on a runner because those outputs are not there.** Making them
     run on a runner is not required by gate item 8; hiding that they do not
     is forbidden. If a nightly job that names ``D-006`` needs them, the job
     makes them.

   Each part is its own unit with its own agent and sign-off, serial as
   always. Measure the test-time cost of each part and record it: the build
   must not grow (*Build economy*).

#. **Documents found wrong.** Tier 1 has corrected the ones it owns:
   ``DECISIONS.rst`` (``D-006``, ``D-018``, ``D-019``), the phase document,
   ``ONBOARDING.rst``, ``CLAUDE.md`` and the note at the head of
   ``docs/feasibility/small-thermo-raw-files.rst``. The rest are phase work;
   place each in a unit and record where:

   * the manifest's Windows row for Comet 2026.02.2, whose
     ``requiredHostLibraries`` is empty although the binary imports the same
     Visual C++ runtime libraries as 2026.03.0's -- with the unit that
     handles install and tools (4), from the binary's own import table, with
     a test;
   * ``docs/developer/testing.rst`` calling the matrix pair runs "Limelight
     enabled" -- unit 16;
   * ``CONTRIBUTING.rst``: the single-page documentation check it offers
     refuses pages outside ``docs/feasibility``; and *Before you report a
     unit done* asks for a green ``scripts/build.sh``, which contradicts the
     owner's build economy -- reword it to what a unit actually runs and to
     who runs the full build and when (unit 13);
   * ``scripts/dev-verify.sh`` pointing a changed shell script at the wrong
     gate -- fix it where you next touch the script, with a test of the
     mapping.

Practical notes from your predecessor
-------------------------------------

* A foreground command here is moved to the background after about three
  minutes. Wait in calls shorter than that, or on a detached command that
  writes an exit file. **Never end your turn while your own agent or your
  own check is running.**
* A gate run's log goes under ``_build/``, never ``scratch/``: the run
  fingerprints ``scratch/`` and fails itself.
* ``scratch/p16/tier1/`` is tier 1's. Leave it alone.

Pushing
-------

Unchanged: you alone, branches named ``phase16/...`` only. ``main`` is
pushed by tier 1, and was before you started. One branch exists already,
``phase16/raw-trial-1``; number yours on from it.

The owner may pause again
-------------------------

If tier 1 relays a pause, finish the unit in progress, sign it off, commit,
write a pause handoff as your predecessor did, push nothing more, and
report.

.. _p16b-later:

For any later orchestrator -- written 2026-11-13
================================================

The owner may pause this phase, and the server it runs on may be restarted,
at any time. If you are the third orchestrator or a later one, this section
is addressed to you. Everything above still binds you, including the
*Resume* section, which was written for your predecessor and whose rulings
(the floors, the four rulings on unit 5, the documents placed in units, the
practical notes, the pushing rule) are unchanged. ``D-020`` is decided: the
detour it describes no longer applies, and the order is the work log's.

#. **Read** the brief's *Read first* list, then
   ``handoffs/PHASE-16-worklog.rst`` in full, the head of
   ``handoffs/PHASE-16-handoff.rst``, and ``docs/developer/test_fixtures.rst``.
   The work log is yours: continue it, keep its unit numbers (1, 2, 3, 3b, 4,
   4c, 5a to 5e, 6 to 16, and any added since) and its design decisions
   unless you record why one changes.
#. **Units your predecessors accepted stay accepted.** You do not redo them.
#. **A unit that was in progress when the last session ended is not
   accepted**, however complete its commits look. It is your first job.
   Establish what exists: its commits against its acceptance conditions, any
   uncommitted change in the tree (tier 1 will have told you what it found
   and left), any ``INJECTION-IN-PROGRESS.txt`` under ``_build/``, and any
   check logs and exit files your predecessor left under ``_build/p16-orch/``
   and ``_build/p16u<N>/`` -- a log without its exit file is a run that was
   killed, not a result. Then finish the unit with one fresh agent told
   exactly what exists and what remains, and sign it off in the normal way,
   running the checks yourself.
#. **Keep the state durable as you go**, because you may be ended the same
   way:

   * commit the work log whenever what you know changes materially, not only
     at unit boundaries;
   * keep a short dated block at the head of
     ``handoffs/PHASE-16-handoff.rst`` that is true now: units accepted, the
     unit in progress and its state, the first thing a successor should do;
   * before altering a tracked file for an injection, write
     ``_build/p16-orch/INJECTION-IN-PROGRESS.txt`` naming the file, the
     SHA-256 of its original and what you changed; delete it when the file is
     restored and verified. Unit agents do the same under
     ``_build/p16u<N>/``;
   * every unit brief you give holds nothing the work log does not.

#. **If tier 1 relays a pause**: finish the unit in progress, sign it off,
   commit, write the pause handoff, push nothing more, and report.

.. _p16b-e5-ruling:

Tier 1's rulings -- 2026-11-26
==============================

This section is addressed to whichever orchestrator resumes the phase. It
answers the first two of the questions your predecessor put to tier 1 with
the pause (``STATUS.rst``, :ref:`status-p16-pickup`, items 1 and 2). The
rest are tier 1's at the phase's sign-off, or already placed in units, as
that list says; items 5 to 7 are yours to place or keep placed.
Of those, three are yours, to place in units and record where:

* the Limelight XML's ``conversion_program arguments`` attribute still
  carries absolute paths (in no residue list) -- with unit 4d, which
  touches the conversion, or a unit you name;
* nobody has shown the ``tests`` control red when its sandbox lacks the
  ``fixtures/`` copy -- with the unit that wires the fixture (7) unless
  you record a reason;
* after 4c's fix the keyboard focus rests on a Tool Manager row's state
  label, which shows no focus ring -- for the person at unit 15, never
  judged by an agent.

E5 is settled by the owner
--------------------------

**The owner's ruling, 2026-11-26:** *"Have CometGUI only take the first
instance of the exact same peptide and mods"*, and, asked where:
*"Before Percolator"*. The specification is amended to match (revision 22,
``R-CMT-06``). Read that requirement; it is the acceptance condition, and
what follows explains it.

**What tier 1 established before putting it to the owner** (from the
measurement runs unit 5a left under ``scratch/p16/u5a/measure/``):

* The duplicate is **Comet's**, not Percolator's or the converter's. Comet's
  own pepXML for scan 11483 of ``K562_3`` (2026.03.0, first 2,500 records)
  lists ``GGHM[147]DDGGYSMNFNMSSSR`` with the oxidation at position 4 twice,
  at XCorr 0.2480 (rank 1) and 0.2390 (rank 2), with the same calculated mass
  and mass difference; the position-11 form is also at rank 1. The peptide's
  third methionine (position 15) never appears oxidised. Both Comet releases
  do it, and so does scan 10245 of ``K562_4`` (``MM[15.9949]ASFQRSNSHDK``,
  charge 3). Each is a junk match: 1 of 36 fragment ions.
* In the whole committed FASTA's merged PIN, these are the only two such rows
  in 6,631, and **no** spectrum holds one modified peptide at two charges.
* The converter (v2.8.1 source) groups Percolator's PSMs by Percolator's
  peptide identifier, which carries the modification positions, and refuses
  a second PSM for one scan within one peptide
  (``PercolatorResultsReader.java``, line 131). Different positions are
  different peptides and are accepted. Its pepXML reader keys hits by
  reported peptide and scan and **silently keeps the last**
  (``CometPepXMLResultsParser.java``, line 124) -- which is why revision 22
  gives the conversion a derived pepXML copy: without it, the kept PSM would
  carry Percolator's scores of the first row and Comet's scores of the
  dropped one.
* The owner chose not to report this upstream. Do not file issues with Comet,
  Percolator or the converter.

Unit 4d -- drop repeated PSM rows at the PIN merge (new; do it first)
---------------------------------------------------------------------

Add **unit 4d** to the work log. It is a product repair and it comes
**before the rest of 5a**, because 5a's workflow and application half needs
it. Its acceptance conditions:

#. The PIN merge in the workflow module implements revision 22's
   ``R-CMT-06``: a row is dropped when an earlier row has the same spectrum
   file, scan, charge and modified peptide (sequence with every modification
   and its position; flanking residues ignored); the first is kept. Find the
   merge code yourself; do not add a second merge.
#. **Kept, and shown kept by tests:** the same sequence with the
   modification elsewhere; the same modified peptide at another charge; the
   same modified peptide at another scan or in another file; a decoy row.
#. The merge's provenance event records the count dropped and, for each, the
   file, scan, charge and peptide; the run's log says it in plain words. A
   run that drops nothing records zero.
#. Comet's per-file PIN and pepXML files are byte-identical before and after
   the stage (a test compares hashes). The derived pepXML copy lives inside
   the run directory (``R-CMT-08``), its location is recorded in provenance,
   and the Limelight conversion is given it. A test shows that the Limelight
   XML's Comet scores for scan 11483 of ``K562_3`` are the kept row's
   (XCorr 0.248), not the dropped row's (0.239).
#. A real-binary test searches 5a's cut (``c12a0261...088e``; it holds
   ``P38159`` and ``Q96E39``) with Comet's default of five results, converts
   for Limelight, succeeds, and asserts exactly which rows were dropped. On
   that cut tier 1 found exactly one, from both Comet releases: ``K562_3``
   scan 11483, charge 2, the rank-3 row ``GGHM[15.9949]DDGGYSMNFNMSSSR``
   (``scratch/p16/u5a/measure/merged-IN500-*.pin``). The ``K562_4`` scan-10245
   duplicate needs a protein the cut does not hold, and does not occur. That is the "test that holds the
   defect in view": if Comet stops producing the duplicate, the test says so
   and is updated with a recorded reason.
#. Removing the drop -- an injection, recorded as the brief says -- turns
   these tests red, including the real-binary conversion. Show it.
#. **The workaround goes.** ``docs/developer/e2e_harness.rst`` step 10 sets
   ``num_output_lines = 1`` because of E5; the end-to-end scenario returns
   to Comet's default and the ``e2e`` control is run once on it (about 20
   minutes). ``docs/developer/test_fixtures.rst``'s "Second finding" and its
   ``top1`` paragraph are corrected: the cause is Comet, and the product
   now drops the row. The user documentation (unit 12) says, plainly, that
   CometGUI drops such repeated rows, why, and where the run records them.
#. A pinned count that changes because two rows are gone is retaken, with
   the old value, the new one and the reason in the work log. No count is
   loosened and no assertion becomes a range.
#. ``D-017`` applies: the workflow module is held to 90/85.
#. Out of the ruling, and not to be decided by you: the same modified
   peptide at two charges for one scan, which the converter would also
   refuse. It does not occur in the fixture. Do not handle it; if a unit meets
   it, stop and escalate.

No CometGUI release exists, so no project made before this change needs
migrating.

What this changes in 5a's second half
-------------------------------------

The workflow and application tests that convert to Limelight stay on
**five results per spectrum**. Do not switch them to one result, and do not
choose a cut that leaves ``P38159`` or ``Q96E39`` out; with 4d in place
neither is needed.

5a's cut stands, on conditions (tier 1, 2026-11-26)
---------------------------------------------------

Your predecessor asked whether 5a's cut may stand: the first 500 records of
the committed FASTA that ``accessions.tsv`` marks ``identified``
(``c12a0261...088e``). It holds only proteins these spectra identify, which
is the over-filtered search the fixture's acceptance check exists to refuse.
**Tier 1's ruling: it stands, for what it was chosen for, and only for
that.** The measurements behind the choice are in
``docs/developer/test_fixtures.rst`` (section *What has been moved, and what moving it found*), and
no simpler cut met the bound, the time and Percolator's stability together.

#. **What it may be used for:** tests that prove files, records, parsing,
   command lines, parameters, and counts pinned as regression values. The
   tests 5a moved are of this kind, and tier 2 accepted them as such.
#. **What it must never be used for:** any claim about a rate -- the number
   of identifications at an FDR as a measure of quality, the calibration of
   q-values, a comparison with the acceptance check's floors, or a golden
   whose figure a user or the scientific-path report reads. The proteins
   were chosen because these spectra identify them, so a count at 1% on
   this cut describes the choice, not the search (796 to 832 PSMs at 1%,
   against 162 for the committed file's first 500 records in order). A test
   that needs a rate searches the whole committed FASTA, which passed the
   acceptance check, and its time is measured and recorded.
#. **The workflow and application half of 5a may use the same cut on the
   same terms.** On it, scan 11483 of ``K562_3`` exercises unit 4d, which is
   welcome. Where one of those tests asserts a rate, rule 2 applies to it.
#. **The reader of a test must be able to see it.** The helper that serves
   the cut (``FixtureFasta`` and whatever 5a's second half adds) says in its
   name or its documentation comment that the cut is identified-only and not
   for rates.
#. **No figure from the cut is cited as how well CometGUI identifies**, in
   the user documentation (unit 12) or anywhere else.
#. **The page.** In the unit that finishes 5a, replace the warning under
   the page's *What has been moved, and what moving it found* -- which says tier 1 has not confirmed the
   cut -- with this ruling: what the cut is, rules 1 and 2 and why, and that
   tier 1 confirmed it on 2026-11-26. The cut is derived from the committed
   FASTA and pinned by digest; it changes neither the fixture nor its
   acceptance check.

Build economy, repeated because the owner has had to say it three times:
**no** ``scripts/build.sh`` **and no full** ``scripts/verify-all-gates.sh``
**in this unit**. Use ``scripts/dev-verify.sh``, one module's ``verify`` and
``verify-all-gates.sh --only NAME``.

.. _p16b-answers-1127:

Tier 1's answers -- 2026-11-27, for the fourth orchestrator
===========================================================

The third orchestrator stopped at a unit boundary on 2026-11-27, its context
short, with units 4d, the second half of 5a, 4e and 5b accepted and seven
items escalated (the work log, *Escalated by the third orchestrator*). The
section *For any later orchestrator* is addressed to you; so is this one.
Your first job is **unit 4f** (``P16-13``), as the work log places it.

#. **The repeat key holds the label** -- confirmed. Specification revision
   23 writes it into ``R-CMT-06``. Bring any page or test comment that
   quotes the old wording into line with the unit you next touch it in.
#. **A ``SpecId`` Comet did not write is never a repeat** -- confirmed. The
   product merges only PINs Comet wrote.
#. **The determinism artefact** ``comet-pepxml-for-converter`` -- kept as it
   is. Tier 1 reads ``244a984`` and ``ba19ddf`` at the phase's sign-off,
   with ``5aacc37``'s review records.
#. **The pepXML copies are recorded in** ``events.log`` **only** -- accepted
   for this phase: ``events.log`` is part of a run's provenance (revision
   19), and the conversion verifies the copies it reads. Do not extend
   ``provenance.json``'s file list for them.
#. **The over-filtering margin, 91 PSMs** -- noted; no floor moves. Keep the
   self-test in whatever runs the check in CI.
#. **The cancel tests' extra second, and 78 s of test time so far** --
   accepted. Keep measuring each unit's cost.
#. **Two questions are with the owner and are not yours to answer:**

   * *The FASTA's absolute path reaches the Limelight server* (unit 4e;
     ``-f`` and the embedded ``comet.params``). Change nothing about it
     until tier 1 relays the owner's answer.
   * *Percolator 4.00 and 4.00.01* (2026-11-19, -20) are not in the
     manifest. Tier 1 confirmed that 4.00 has no XML output (its change log:
     ``-Q`` "has written nothing since the XML output was removed"), so it
     can never feed the Limelight converter, like 3.09. Whether it is
     adopted for runs without Limelight, or recorded as not adopted for this
     release, is the owner's. Do not add it to ``manifests/tools.json`` or
     to the not-adopted list until tier 1 relays the answer. The
     ``pipeline`` control stays red on it until then; say so in every
     sign-off that lists the controls, and do not count it green.

   If you reach a unit that cannot proceed without one of these answers,
   bring the work log up to date and end your turn saying exactly that.

.. _p16b-answers-4f:

Tier 1's ruling on unit 4f -- 2026-11-27
========================================

**Option A: per step, as the product does.** Specification revision 24
writes it into ``R-PROV-01``: every output of a step that did not succeed is
marked ``partial``, including a whole file an exit-0 invocation wrote;
``partial`` means "not to be used as a result of this run", not "known to be
truncated"; each invocation's own status and exit stay in the tool
provenance. Why: the file record must not depend on core count or order
(``R-CMT-05``); Phase 08's ``P8-12``, the engine pages and the
release-critical ``RunFailurePathTest`` already hold this reading; a retry
reruns the whole step, so a per-invocation status would serve nothing; and
option B could record a file an earlier attempt left as a complete output.

Unit 4f's acceptance conditions:

#. ``RealProvenanceGateTest.failedRun`` derives what it expects from the
   step's outcome, not from the invocation record, and still asserts each
   invocation's own status and exit as recorded (``k562_3`` completed or
   cancelled by order, ``damaged`` failed). It is green under
   ``taskset -c 0-1``, ``0-3`` and unconfined -- five runs each, recorded.
#. An engine test with a fixed concurrency bound runs both orders (serial,
   and overlapping) and shows the file record identical in both while the
   invocation records differ.
#. ``testing.rst``'s gate-4 row, the ``ProvenanceStatus`` wording ("not
   whole") and any page that says otherwise are brought to revision 24's
   words. The user page on provenance says plainly what ``partial`` means.
#. An injection into production code -- ``RunExecution.conclude`` taking
   each file's status from an invocation -- turns the new engine test red.
   No production change is otherwise expected; if one is needed, say why.

**Unit 5c waits for 4f**, one unit at a time as always. One ruling for it in
advance: if Phase 00's feasibility script, rerun on the committed FASTA with
five results per spectrum, meets the row Comet repeats, the script applies
``R-CMT-06``'s drop (revision 23's key) before Percolator and records the
rows it dropped, as the product does. That is a change of the script,
recorded as one, not a reason to change its results setting.

.. _p16b-owner-1127:

The owner's answers -- 2026-11-27
=================================

Tier 1 put three questions to the owner on 2026-11-27. The answers bind you.

#. **The FASTA's absolute path in the Limelight upload: leave it, and
   document it** (option O1 of unit 4e). Change nothing in ``-f`` or in the
   ``comet.params`` the converter embeds. The user page on Limelight
   (unit 12) says plainly that the uploaded file shows where the FASTA was
   on the user's computer, in the conversion's arguments and in the Comet
   parameters it carries, so that anyone who can see the project on the
   server can see that path.
#. **Percolator 4.00 and 4.00.01: not adopted for this release.** Record
   both in the manifest's not-adopted list, through the mechanism the
   ``manifest`` control already honours, with a reason that is true and
   specific -- the owner's decision of 2026-11-27 to leave them out of this
   release; no XML output (4.00's change log), so never usable for
   Limelight; changed SVM training, so results differ from 3.09; to be
   revisited after the release -- and with the date. Then show the
   ``pipeline`` control green on it, and its refusal of a placeholder reason
   still red. Place this in the next unit that touches the manifest, or a
   unit of its own, and record where.
#. **``D-009`` is decided: the copyright holders are Michael Riffle and the
   University of Washington.** Read ``DECISIONS.rst``, ``D-009``, for the
   exact line and what it covers. The change is made in the licence-audit
   unit (14 in the work log's numbering; tier 1's "13" was a slip): every source file's header; every check or script that holds
   the header to the old wording, changed to the new wording and never
   loosened to accept either; every other place that names the holder.
   CasanovoGUI's notices are kept wherever a file derives from it.

.. _p16b-answers-1127b:

Tier 1's answers -- 2026-11-27, for the fifth orchestrator
==========================================================

The fourth orchestrator accepted units 4f and 4g and stopped at a unit
boundary on 2026-11-27, its context short. Tier 1 rules on what it left
open. None of it was the owner's to decide.

#. **``D-009`` goes in unit 14, the licence audit.** The fourth
   orchestrator read it right: in the work log, unit 13 is the developer
   tree and unit 14 is the licence audit. Tier 1's "unit 13" was a slip.
#. **The not-adopted list's comment and ``manifest_verify.py``'s docstring
   ("Empty is the correct state") are reworded** to match what is
   committed: an empty list is the aim; each entry records a release that
   was seen and deliberately left out, with a dated reason, and is
   revisited after the release. Change only the words. The rules stay as
   they are. Do it in the next unit that touches ``scripts/ci/``
   (unit 16 at the latest), and record where.
#. **The placeholder-reason list stays as it is.** It is redundant beside
   the 40-character rule, but redundancy is not a defect. Removing a rule
   from a verification is not a unit's call, and it is not worth one.
#. **Widen ``provenanceui`` control 4a so that it matches ``failedRun``'s
   words in both orders, serial and overlapping.** Today it bites on that
   test only when the two Comet searches overlap. CI runners have 2-4 cores
   and run serially by default, so on CI that half of the control never
   runs: one of the five shapes of a check that cannot go red. It still
   catches its defect through ``cancelledRun``, but a control should bite
   on its own target. Make the pattern stricter or broader so it matches
   both orders; never loosen it. Show it red under an injection in each
   order on two cores, then green restored. Do it in unit 16 with the gate
   scripts, or earlier if a unit already touches that control.
#. **Test time** (about 80 s added so far on a reactor of about 52
   minutes) is acceptable. Keep reporting it per unit.

.. _p16b-owner-1128:

The owner's answer -- 2026-11-28: the ``percolator-fixture`` threshold
======================================================================

The fifth orchestrator accepted unit 5c and unit 5d's tasks 1-3, 5 and 6.
It stopped on task 4, the performance baseline. On the new fixture,
Percolator's median time is 2.50 s, against 2.34 s on the old one the same
day. ``testing.rst``'s recorded procedure gives 5.0 s, but the threshold
is 4.5 s. Raising it loosens a threshold, so tier 1 put the question to the
owner.

**The owner's ruling, 2026-11-28: retake ``percolator-fixture`` by the
recorded procedure, at 5.0 s** (option A). Conditions:

#. Use the procedure exactly as ``testing.rst`` records it: twice the median
   and one and a half times the slowest sample, from a full run on the
   profile's host, through ``performance.py propose``. If that run gives a
   figure other than 5.0 s, use the procedure's figure and report it. Do not
   round toward looser.
#. The threshold's rationale says the rise comes from the new input (the
   committed fixture), not from the product, gives both medians with their
   dates, and says the owner approved the change on 2026-11-28.
#. Show it red under an injection (a delay in the Percolator step large
   enough to cross the new threshold), then green when restored.
#. It stays under its ``ceiling``, and the data's own validation checks
   that.
#. The same single retake tightens ``gui-heap-peak`` (16 MiB to about
   9.7 MiB, by the same procedure, with its noise check and a recorded red).
   ``cancel-comet`` is not retaken, because its input did not change.

This ruling covers only this threshold, for this cause. Any other threshold
that the procedure would loosen comes back to tier 1.

.. _p16b-answers-1128:

Tier 1's answers -- 2026-11-28, for the seventh orchestrator
============================================================

The sixth orchestrator accepted 5d round 2 and 5e, so unit 5 is accepted,
and it stopped at a unit boundary. Tier 1 rules on the three points it
raised. None of them was the owner's to decide.

#. **``startup-first-window`` stays at 7000 ms.** The rule over the
   2026-11-28 run gives 7062.9 ms. Its input did not change, and it
   passed, so it is not retaken. The owner's ruling of 2026-11-28 covers
   only ``percolator-fixture``. If the threshold later goes red on noise,
   bring it to tier 1, and do not raise it on your own authority.
#. **STATUS's fixture paragraph** is corrected by tier 1.
   ``DECISIONS.rst`` stays as it is: ``D-006``'s table records the
   decision first made, and the owner's amendment of 2026-11-12 is
   recorded beneath it.
#. **The ``pipeline`` control's run time** (24 to 37 minutes, mostly the
   documentation link check waiting out GitHub's rate limit) goes to
   unit 16. The check may send its GitHub requests with the credential
   the environment supplies, so that it gets the authenticated rate
   limit. Never print, log or store that credential. Without a credential
   it must behave as it does today. It may not skip links, shorten its
   list or treat a rate-limited answer as a pass. Show the check still red
   on a planted dead link.

Unit 6 is next, from ``scratch/p16/orch/briefs/u6.txt``. Its one
``--only tests`` run is also the proof of 5e's change to
``verify-test-gates.sh``'s preflight, so record it as that.

.. _p16b-owner-1129:

The owner's answer and tier 1's rulings -- 2026-11-29, for the seventh orchestrator
===================================================================================

**``D-016`` option B: re-measure with the fast tests** (the owner,
2026-11-29; recorded in ``DECISIONS.rst`` under ``D-016``). Unit 6
round 2 does it. Conditions:

#. Narrow PIT's test set by one named, recorded mechanism (a JUnit tag, or
   a test-class list kept in the POM and quoted in ``testing.rst``) to the
   tests that start no real external program (Comet, Percolator, the
   converter, PDV). Do not change the target classes, the mutators, the
   80% per-package threshold or ``D-014``'s handling of ``TIMED_OUT``.
   Do not remove the left-out tests from the normal build.
#. Measure the added wall clock on this host at the build's own PIT
   settings. Also measure it under ``taskset -c 0-3``; do not compute it.
   Both must be within the brief's bound (about fifteen minutes, line
   *If it adds more than about fifteen minutes*).
#. Grade each package on its own. Report every package's score beside its
   score with the full test set (520 of 523 in total), and name every
   surviving mutant with the reason it survives.
#. Show the gate red under an injection: a defect in a target class that
   only the fast tests can see, so the score falls below 80%. Then show it
   green restored.
#. If the time is over the bound, or any package is below 80%, commit
   nothing of PIT, stop, and report the figures. Tier 1 takes them back
   to the owner. Do not try a third configuration on your own authority.
#. Clean up the Percolator probe directories that timed-out mutants leave
   in ``/tmp``, and say how many there were. Better still, make PIT's
   working directory a project path under ``_build/`` so that none land in
   ``/tmp``.

**Unit 6b is confirmed** (work-log P16-14): a step that throws an ``Error``
must not leave the run "running" forever. Fix it so the run ends as failed,
with its provenance recording the step as failed under ``R-PROV-01``
revision 24. Add a test that forces an ``Error`` from a step and fails on
today's code. Do not catch ``Error`` in a way that swallows a JVM-fatal
condition silently: the run ends, the log says why, and the ``Error`` is
not lost. Do 6b as its own unit, before or after 6 round 2 as suits you,
and before unit 7.

**Units 7 to 16 do not wait for ``D-016``.** Go on in order after 6b and
6 round 2. If 6 round 2 stops on its condition 5, go on with 7 while the
owner decides.

**One ``--only tests`` run per unit stands.** For unit 6, the agent's run
(80 of 80) is accepted as its proof, read from its log. Unit 6 round 2
runs ``--only tests`` once more for its own change.

.. _p16b-owner-1129b:

The owner's answer and tier 1's rulings -- 2026-11-29, for the ninth orchestrator
=================================================================================

**``D-016``: option C for this release** (the owner, 2026-11-29; see
``DECISIONS.rst``). The workflow module's command builders and stage
invalidation are not added to PIT's targets. ``R-TEST-02`` is met only in
part. Unit 6 is therefore closed as PARTIAL for good: ``D-017`` is done,
and ``D-016`` is deliberately deferred. Commit nothing of PIT. Unit 12 or
unit 16, whichever touches ``testing.rst``'s mutation section, records
the deferral there in one plain paragraph, citing ``D-016`` and both
measurements. Change no PIT target, threshold or mutator.

Tier 1's rulings on the eighth orchestrator's points:

#. **The version matrix fixes Comet at 4 threads on every host.** That is
   accepted. It is a fixed tool setting that the goldens were taken under,
   not concurrency that grows with the host's cores, so the rule that
   parallelism falls back to serial at 4 cores or fewer does not apply.
   ``testing.rst`` says so in one sentence, in the unit that next touches
   the matrix, or in unit 16.
#. **``AC-TST-10``'s nightly half** is graded by tier 1 at the exit gate.
   Record the run, and nothing more.
#. **``D-006``'s status text** is corrected by tier 1 (2026-11-29).
#. **Unit 16 takes three tightenings.** None loosens anything.

   * The stub census stops accepting "D-006" as a reason, and a planted
     stub giving it is shown refused.
   * The Windows RAW stub names its real owner and phase, not PHASE-15.
   * A fast test is added for ``SearchSteps$BuildIndex.verifyReusable``:
     a cached index with the wrong checksum, and one with the wrong size,
     are each refused. Today only the real-binary tests cover it. Show
     each assertion red on an injection.

Unit 7c is next, from ``scratch/p16/orch/briefs/u7c.txt``. Then 8 to 16.

.. _p16b-owner-1129c:

The owner's answer and tier 1's rulings -- 2026-11-29, unit 7c
==============================================================

Unit 7c found that 14 pinned files of Phase 00's outputs hold the run's
date or this checkout's absolute path. So 22 of the 34 classes that read
them fail on any runner, and in any clone at another path.

**The owner, 2026-11-29: pin those files by a digest that leaves out only
the run date and the checkout's folder** (option A). Every other byte stays
exact. Conditions:

#. **There is one normalizer, in one place**, used by every pin of those
   files. It touches exactly two things, each named by field in
   ``docs/developer/test_fixtures.rst``:

   * the run's date and time, in the attributes and lines that carry it;
   * the absolute path of the checkout root, replaced by one fixed token.
     Only that prefix is replaced. A file name after it (the FASTA's, a
     spectrum file's) stays, and is compared.

   Inside the Limelight XML's base64 ``comet.params``, decode the text,
   apply the same normalizer, and compare.
#. **Every other file keeps its exact digest.** List the 14 files, and
   nothing else, as normalized.
#. **Self-test the normalizer.** These must each be red: a one-residue
   change, a one-digit score change, a changed FASTA file name, a path that
   differs outside the checkout root, and a date-shaped string in a field
   the normalizer does not name. These must be green: the same files with
   another date, and with another checkout root.
#. **Record it as a change of pins**, with a review record that gives each
   old digest, each new normalized digest, and why. Nothing is loosened
   beyond the two named things.
#. **Add one pull-request step** (about 83 s) that rebuilds Phase 00's
   outputs on the runner, so that the 34 classes run there. Show it green
   on a ``phase16/`` branch, and red with one planted change to a pinned
   file's science.
#. **Do not weaken the checksum verification of any tool, spectrum or
   FASTA.**

**Tier 1's rulings on the ninth orchestrator's other two questions:**

* **Run ``phase16/pr-pipeline-1``, once, after 7c round 2 lands,** so that
  one run measures the real pipeline with the fix in it. Use a trigger
  commit only, under P16-1. Report every suite's outcome, the job's time on
  a 4-core hosted runner against its 90-minute timeout, and each gitignored
  input it lacked (the Percolator 3.09 wrapper among them). Do not raise
  the timeout, and do not fetch an unpinned input, on your own authority.
  Bring what it finds to tier 1.
* **Units 8 to 16 go on**, one unit at a time as always: 7c round 2 first,
  now that it is unblocked, then 8 onward. The pull-request run may
  overlap a later unit, because it runs on GitHub and not in the tree.

.. _p16b-answers-1130:

Tier 1's rulings -- 2026-11-30, for the tenth orchestrator: unit 7d
===================================================================

Unit 7 is accepted, 7c round 2 included. The one measuring run of the
pull-request pipeline (run 46330660173, ``phase16/pr-pipeline-1``) showed
two things. The Phase 00 step works on a runner, in 84 s. But the reactor
stops at ``cometgui-tools`` on inputs that only this host has, so only five
of thirteen modules and none of the gates ran there. Gate item 7 needs the
whole pipeline. **Tier 1 adds unit 7d, the pull-request pipeline
provisioned on a runner, and puts it before unit 8.** None of this is the
owner's: it adds pins and provisioning, and loosens nothing.

#. **Fetch each missing input on the runner by pin, never unpinned.**

   * The four artefacts of the mirror ``scratch/phase05/artefacts`` are
     already in the manifest. Fetch them by their pins.
   * The extracted Percolator 3.09: extract it on the runner from the
     pinned ``.deb``, by the same commands that made this host's copy, and
     check the extracted binary against a pin.
   * ``limelightSubmitImport.jar`` v8.3.1: add a pin with its upstream URL
     and the SHA-256 of this host's copy, the way every other tool is
     pinned. The manifest's own verification must accept it.
#. **Commit ``run-percolator-3.09.sh``.** It is the project's own script,
   not redistributed data, and its digest is already pinned. Put it under
   ``scripts/`` (or wherever the pin's readers expect it) and keep the
   pin. If committing it changes its bytes, re-pin with a review record.
#. **Provision the X11 stack on the runner** that the PDV display tests
   need, from a pinned source. The host rule (nothing installed on this
   host) does not bind an ephemeral runner, but whatever the job installs
   must be named and versioned in the workflow.
#. **Do not run the reactor with ``--fail-at-end``, skip a module, or
   exclude a class to get past a failure.** Provide the inputs instead. If
   a later module needs an input that cannot be had from a pinned source,
   stop and bring it to tier 1, with each class that depends on it.
#. **Measure the job's time on a 4-core hosted runner against its
   90-minute timeout.** Do not raise the timeout. If the job does not fit,
   stop and bring tier 1 the figures, each step's time and what could be
   moved to the nightly jobs. Changing what the pull-request job runs is a
   question for the owner.
#. **Make it red first.** Show the provisioning red when a pin is wrong
   (one byte), then green. Show the full job green on a ``phase16/``
   branch, with every suite's outcome read from the job's log.
#. **This is a unit with a runner round trip.** Split it as you did unit 7
   if one agent's context cannot hold it, and record the split.

Then units 8 to 16 as before.

.. _p16b-answers-1130b:

Tier 1's rulings -- 2026-11-30, for the eleventh orchestrator: unit 7d round 2
==============================================================================

The tenth orchestrator stopped unit 7d on its stop rule. The provisioning
is green on a runner, and ``cometgui-tools`` is green there, but
``cometgui-install`` is red on 2 of 1090 tests. Both tests are tied to a
Debian 12 host. One needs a hand-built stub library from an uncommitted
``stub.c``. The other assumes Percolator 3.09's payload cannot load, which
holds on Debian 12 and not on ``ubuntu-latest``, now Ubuntu 26.04. None of
this is the owner's to decide: it changes where the job runs, and loosens
nothing.

**Ruling: option A.**

#. **Run the pull-request job's build and test steps in a Debian 12
   container, pinned by image digest, never by a moving tag.** Debian 12 is
   one of the Linux hosts the specification names for the tools (beside
   RHEL 9 and Ubuntu 22.04), and the host the real-binary tests were
   written against. ``R-PLAT-01``'s glibc check is unaffected. Record the digest in one place, and have
   ``check-workflows.py`` require it. No test's expected values change.
#. **Commit ``scratch/phase05/stublib/stub.c`` under ``scripts/fixtures/``**,
   with its bytes unchanged, and build the stub library in the provisioning
   step, with the commands that made this host's copy. Pin the built
   library's SHA-256 if the build is reproducible in the container. If it
   is not, pin the source and the compiler's package version, and say so.
#. **Fetch the X11 packages from ``snapshot.debian.org``** at a fixed
   timestamp, with the same pins, so that they do not vanish when Debian
   drops superseded versions. If the container makes some of the X11 stack
   available from the image's own pinned packages, the same rule applies:
   named, versioned, checked.
#. **Accepted, from the tenth orchestrator:**

   * The importer jar is pinned beside the Percolator and Boost packages,
     not in ``manifests/tools.json``, because that manifest lists the
     product's own tools.
   * P16-16: the runner red on a one-byte wrong pin gets its own branch,
     one planted-defect commit on top of the trigger commit.
   * The ``--preserve-status`` test fix in ``PdvControllerRealPdvTest``,
     subject to your own sign-off.
#. **Watch the two named risks**: ``LimelightUploadUiTest``'s secret sweep
   of the home directory, and ``FileSizeLimitRunTest``'s
   ``/usr/bin/prlimit``. If either goes red in the container, find the root
   cause. Do not exclude the test.
#. **Everything in my 2026-11-30 unit 7d ruling still holds**: no
   ``--fail-at-end``, no skipped module, no excluded class, the 90-minute
   timeout not raised, and the figures brought to tier 1 if it does not
   fit, with each step's time. Then make the full job green, record its
   time, and show a one-byte wrong pin red on a runner.
#. **Unit 8 may go ahead while 7d round 2 waits on a runner.** One unit
   agent in the tree at a time, as always. A runner run may overlap.

The tenth orchestrator's acceptance duties for 7d pass to you:

* your own ``--only pipeline``, ``hardening``, ``pdv`` and ``limelight``
  runs;
* the runner red on a wrong pin;
* one full green job, with its time against the 90 minutes.

.. _p16b-owner-1130:

The owner's answer -- 2026-11-30, for the twelfth orchestrator: PIT on GitHub
=============================================================================

Unit 7d round 2 put the pull-request job in a Debian 12 container pinned
by digest. The whole Maven build is green there (run 46357607355; 10,590
tests, 0 failures), and a one-byte wrong pin is red there (run
46357608779). But the job hit its 90-minute timeout inside PIT: set-up
3 min, Maven 42 min, and PIT still running after 45 min at 4 threads.

**The owner, 2026-11-30: PIT becomes a separate check that a change must
pass before it merges.** That is the specification's own wording (*PIT
mutation tests for critical packages (per PR or on a required merge gate,
depending on runtime)*), so the specification does not change.
Conditions:

#. **The pull-request job keeps everything else** and loses only PIT. It
   must fit in its 90 minutes, measured on a runner. The timeout is not
   raised.
#. **PIT runs as its own job or jobs**, triggered on ``pull_request`` and
   ``merge_group`` for ``main``, in the same pinned Debian 12 container,
   as the same ordinary user.

   * Split it into parallel pieces (a matrix by module or package group)
     so that a merge waits as little as is practical.
   * Each piece grades exactly as today: the same targets, the same
     mutators, at least 80% per package, ``TIMED_OUT`` as in ``D-014``,
     and no forbidden survivor.
   * **The pieces together must cover the whole present target list**,
     and ``check-workflows.py`` must refuse a split that drops or doubles
     a package. Show that refusal red.
#. **Each PIT piece's timeout is new, not a loosened one.** Set it from
   one measured runner run, by a rule you record (for example, twice the
   measured time), within GitHub's six-hour job limit. Record the
   measurements in ``testing.rst``.
#. **Show it red on a runner**: one planted mutant-surviving defect in one
   target package turns its piece red. Then show the full set green.
#. **Making the check required is the owner's action.** It is a GitHub
   branch-protection setting. Do not change repository settings. Write the
   exact steps for the owner in ``docs/developer/`` (which check names to
   mark required, and where), and report them to tier 1.
#. **Tier 1's own ruling: fetch the font stack from
   ``snapshot.debian.org``** at the same timestamp, with pins, like the
   X11 and container packages. That is a tightening.
#. **Unit 8 goes ahead meanwhile**, one unit agent in the tree at a time.

7d's acceptance then needs:

* one full green pull-request job, with its time against the 90 minutes;
* the PIT pieces green, with their times;
* the planted-defect red;
* your own ``--only`` runs for what changed.

.. _p16b-answers-1201:

Tier 1's rulings -- 2026-12-01, for the thirteenth orchestrator: unit 7d round 4
================================================================================

Unit 8 is accepted. Unit 7d round 3 is done but not accepted: PIT is a
separate check of nine pieces, green on a runner, with the gate job at 49
to 55 minutes. Two things remain. Tier 1 rules on both. Neither is the
owner's.

**Maven Central's "429 Too Many Requests": option A.** It happened three
times, always on the first artefact, in 2 of the last 20 jobs. Conditions:

#. Use Maven's own download transport. Retry only on HTTP 429 and 503,
   honour the server's ``Retry-After``, and stop after a small fixed number
   of attempts with a bounded total wait (a few minutes at most). Set it once,
   in ``.mvn/maven.config`` or the equivalent, so that this host and every
   runner use the same setting.
#. **It is a download retry, never a test retry.** No test, no Surefire or
   Failsafe ``rerunFailingTestsCount``, and no job-level re-run is added.
   The specification's *Do not hide instability with unconditional
   retries* is about tests. This retry is conditional on two named status
   codes, and it gives up.
#. Show it red: a 429 that never clears fails the build after the bound,
   with the status code in the log. A local stub server is enough. Show a
   single 429 followed by success going green.
#. ``check-workflows.py`` or a self-test holds the setting in place, so that
   removing it is red.

**The two flaky ``cometgui-workflow`` tests: find the root cause, as round
4's brief says.** A flaky test is a defect (the specification, *A flaky
test is a defect*). Fix the cause, in the test or the product. Do not
retry, quarantine or loosen. If the cause is a thread that an earlier test
left behind, fix the test that leaks it. Make the next red diagnosable
(stack traces and thread dumps in the log). Then run the module's tests
repeatedly on a runner-like core count (``taskset -c 0-3``) to show the
fix holds, and state how many repetitions.

**Then** push one ``phase16/pr-pipeline-9`` run with all ten jobs green at
the final timeouts. That, with your own ``--only`` runs, accepts 7d.
Unit 9 may run while 7d waits on a runner.

**For tier 1, not you:** relaying the owner's steps in ``testing.rst``
(*Making the mutation gate required*).

.. _p16b-owner-1201:

Tier 1's rulings and the owner's answer -- 2026-12-01, for the fourteenth orchestrator: 7d accepted; unit 9 round 2
===================================================================================================================

The thirteenth orchestrator accepted unit 7d (round 4, run 46590636892:
all ten jobs green, gate job 44 min 21 s against 90; tier 1 re-read the
run from GitHub). Unit 9 is paused after release run 1 (run 46637435093:
macOS exit 70 as designed, Linux smoke red, Windows venv red).

**The owner's answer: the first release is 1.0.0, on every platform.**
macOS ``jpackage`` refuses a version whose first number is 0. Conditions:

#. Set the version to ``1.0.0`` once, in the one place it is defined
   (the ``pom.xml`` version and whatever is derived from it). The
   specification's *A version number shall never appear in code as a
   default* still holds: no literal in code.
#. Every platform, every artefact name, the checksums, the SBOM, the
   manifest and the documentation carry the same number. No per-platform
   number.
#. Remove the macOS exit-70 refusal only by meeting it: the package step
   runs because the version is valid, not because the check is gone. If
   the refusal is a check worth keeping (a version starting with 0 on
   macOS), keep it as a check that is red on ``0.x`` and green on
   ``1.0.0``, with a self-test.
#. Record it in ``STATUS.rst``'s change log and the work log.

**Tier 1's ruling: "bounded total wait" read per download is accepted.**
At most 3 further requests and at most 180 s per download, as in
``.mvn/maven.config``, held by ``3378f85``. ``3378f85`` changes only the
static check and was not in run 46590636892; that is acceptable, because
its own ``--only workflows`` run is green. The next runner run carries it.

**Tier 1's ruling: Linux release qualification.** Find out first what each
of the 5 red smoke checks means, from the log, before choosing where it
runs.

#. **A system java on PATH is a real user's machine.** If any check is red
   because the packaged app, its launcher or the smoke script picks up the
   system java instead of the bundled runtime, that is a product defect.
   Fix it; do not remove java from PATH to make it pass.
#. **No GLX is the environment.** The smoke test may run in the pinned
   Debian 12 container that the pull-request pipeline uses (same digest),
   with an X server and Mesa from ``snapshot.debian.org`` by pin, as in
   7d. Debian 12 is one of the hosts the specification names. Running in
   the container is a tightening, not a weakening, so tier 2 may choose
   it. The checks themselves are not loosened.
#. If a check is red only because of the bare runner, say which and why.

**Windows ``.venv\bin`` junction:** a defect to fix at its cause. Do not
skip the venv step on Windows.

**For unit 14's licence audit:** the thirteenth orchestrator found that the
MSI may carry an MS-RL WiX DLL. Check it in unit 14.

**Two findings from the 7d agent go to unit 16's tightening list:**
``check-workflows.py``'s self-test grades each case on its exit code alone;
``NoFixedSleepInStepsTest`` reads the live source tree.

Then: unit 9 round 2 (one fresh agent; ``scratch/p16/orch/briefs/u9.txt``,
``_build/p16u9/REPORT.txt``, ``_build/p16-orch/rel1/``), push
``phase16/release-2``, read it, and continue with units 10 to 16 in the
work log's order.

.. _p16b-owner-1202:

The owner's answer and tier 1's rulings -- 2026-12-02, for the fifteenth orchestrator: GitHub's rate limit in the release job; unit 9's sign-off
================================================================================================================================================

The fourteenth orchestrator finished unit 9's rounds but did not sign it
off, and escalated one question: on ``ubuntu-latest``, ``manifest-verify``'s
four GitHub release listings answered HTTP 403 (the unauthenticated limit of
60 requests an hour, on the runner's shared address) in release runs 3
and 4. The step correctly refused to pass, so Linux has no package or smoke
evidence at unit 9's final commit.

**The owner's answer (2026-12-02): wait and try again. No credential.**
``check-workflows.py``'s rule 5 (no ``secrets.``, no ``GITHUB_TOKEN`` in any
workflow) is unchanged. Conditions:

#. **Only a rate-limit refusal waits.** Wait only on HTTP 403 or 429 whose
   headers show GitHub's limit is spent (``x-ratelimit-remaining: 0`` with
   ``x-ratelimit-reset``, or a ``Retry-After``). Any other 403, 404 or 5xx
   is red at once, as today.
#. **One wait, bounded.** Wait until the reset time GitHub gives, plus a
   few seconds, then ask again. At most one wait for the whole step, and
   never longer than 60 minutes. A reset further away than the bound is red
   at once, without waiting. A second refusal after the wait is red.
#. **It stays red when it should.** A refusal that never clears fails the
   step with the status code, the rate-limit headers (never a credential;
   there is none) and the words "COULD NOT VERIFY". Nothing is ever counted
   as verified that was not read.
#. **It is a request retry, never a test or job retry.** No job re-run, no
   ``continue-on-error``, no skip.
#. **The time limits stay.** The wait must fit inside the release job's
   existing ``timeout-minutes: 360`` with the rest of the job. If it does
   not, stop and bring it to tier 1; do not raise a timeout.
#. **One code path.** The same behaviour serves the nightly job, which runs
   the same script.
#. **Show it, with a local stub:** spent-then-reset goes green after one
   wait; spent twice is red; a plain 403 is red at once; a reset beyond the
   bound is red at once without waiting. Hold it in place with a self-test
   or ``check-workflows.py`` case, so that removing the wait, or making it
   unbounded, is red.
#. Then one release run with Linux green to Tier B, which is also unit 9's
   missing Linux evidence. State its purpose before pushing.

**Unit 9's sign-off** is the successor's first job, from the work log's
*Current state*, "Unit 9 state at my stop": read the diff, run
``cometgui-process`` verify and targeted PIT, make your own injection, and
run ``--only`` workflows, hardening, pipeline and e2e.

**Tier 1 accepts the Windows code-page guard** (``f3928aa``) as the
fourteenth orchestrator approved it: refusing with a plain message naming
the file and the letters is better than starting a tool on a damaged name.
It must be written in the user documentation as a known limitation, in
plain words, in unit 12 or wherever the Windows user page is placed.

**The ``comet.params`` route stays in unit 10:** measure it on a runner
first. If the measurement shows a choice of product behaviour (always pass
the database with ``-D``, or write the file in the Windows code page), bring
it to tier 1 with the evidence and a recommendation; do not choose alone.

Tier 1 has recorded the version change (0.1.0-SNAPSHOT to 1.0.0) in
``STATUS.rst``.

.. _p16b-owner-1202b:

The owner's answer -- 2026-12-02, for the sixteenth orchestrator: accented folder names for Comet's files on Windows; 10a's sign-off
====================================================================================================================================

The fifteenth orchestrator accepted units 9 and 9b, committed unit 10a
without signing it off, and escalated the ``comet.params`` route on
Windows (release run 7, 46819694076): Comet reads ``comet.params`` in the
Windows code page, so a FASTA in a folder whose name holds any non-ASCII
letter, even "é", cannot be opened, and the run fails with Comet's
"cannot read FASTA sequence database file". Tier 1 re-read release runs 6
(46796853883) and 7 from GitHub and pushed ``main`` at ``53d5289``.

**The owner's answer (2026-12-02): option A, refuse clearly, for this
release.** Conditions:

#. **On Windows only**, before starting Comet, CometGUI refuses any
   non-ASCII character in each of the four path parameters that reach Comet
   through ``comet.params`` (``database_name``, ``peff_obo``,
   ``compoundmods_file``, ``spectral_library_name``).
#. **The message is plain and actionable**, in the shape of unit 9's guard
   (``f3928aa``): it names the file and the offending letters, and tells
   the user to move the file to a folder whose full path has only plain
   (English) letters, giving an example such as ``C:\proteomics``.
#. **Nothing else changes:** how the database is delivered to Comet, the
   ``comet.params`` bytes and digest, the goldens and provenance stay as
   they are. Linux and macOS are untouched.
#. **It is proved:** a test red without the guard; the guard's own test
   that ASCII passes and "é" and "ł" are refused for each of the four
   parameters; a runner measurement on Windows that the refusal appears
   before Comet starts. Targeted PIT where gated Java changed.
#. **Documented for users** in unit 12, beside the code-page limitation,
   in plain words, with the workaround.
#. **Recorded as a known limitation for a later release**, in the
   documentation's known-limitations list, so that a later fix (for
   example a code-page or command-line route, which needs the pepXML,
   converter and PDV measured first) is not forgotten. Do not attempt
   option B or C in this phase.

**Order of work:** unit 10a's sign-off first, from the work log (the diff,
your own injection, ``--only`` workflows, flakiness, hardening, pipeline and
e2e; a fresh agent updates the "not yet run on a runner" wording with run
7's IDs -- do not resume the 10a agent). Your reruns also confirm that the
hung 9b agent's brief injection into ``manifest_verify.py`` reached none of
10a's gates. Then unit 10b with this guard, then units 11 to 16.

.. _p16b-answers-1203:

Tier 1's rulings -- 2026-12-03, for the seventeenth orchestrator: unit 10c's limit and remainders; 10b's fifth parameter
========================================================================================================================

The sixteenth orchestrator accepted units 10a (``6cad55c``) and 10b
(``4c53893``), and stopped with unit 10c (the packaged end-to-end runs on
Windows and macOS) in progress: release runs 9 (47011389807) and 10
(47026005631) did not get past the first test step there. Tier 1 re-read
release runs 8 to 10 from GitHub and pushed ``main`` at ``6ffc51b``. None of
the following is the owner's; tier 1 rules.

**10b's fifth parameter is confirmed.** ``protein_modslist_file`` reaches
Comet through ``comet.params`` exactly like the four the owner named, so
refusing it too follows the owner's answer of 2026-12-02. It is a
tightening.

**Unit 10c: a limit.** Round 3, with one fresh agent, then **at most two
more release runs** (11 and 12) for 10c. Round 3 must:

#. **Make ``release-platform-checks.sh`` parse and run under macOS's bash
   3.2.** That is a defect, not an environment matter: the release scripts
   run on macOS's own shell. Prove it on this host with a bash 3.2 if one
   can be obtained under ``tools/`` without installing anything on the
   host; otherwise by a static check for the bash-4 constructs used, plus
   the runner.
#. **Put ``release-platform-checks.sh --self-test`` under a gate** (the
   same gap 10a closed for the grader). Show the gate red with a broken
   self-test case.
#. **Make Windows' launch failure diagnosable before guessing at a fix.**
   The log of a run that times out at ``launch`` must show what the
   installed application did: its own log, its stdout and stderr, whether
   the process lived, and what the bridge waited on. The 3-minute wait is
   not raised.
#. **Linux's Maven Central 429** in run 10: confirm the release job's Maven
   reads ``.mvn/maven.config`` (7d's bounded retry). If it does and the 429
   outlasted the bound, it is an honest red; do not widen the bound.

If after run 12 Windows or macOS still does not get past ``launch``, **stop
10c there**: name what was reached on each platform and why it stopped,
grade it PARTIAL, and go on to unit 11. Do not spend a third round.

**10c's named remainders: accepted as named remainders, graded PARTIAL,
never counted as passes.**

* The no-XML scenario on Windows and macOS is not in this release (no
  pinned Percolator 3.09 off Linux); its step exits 70 there and says so.
* The locale control applies to Linux only.
* "ł" through the Windows interface rests on runner evidence only.

**The Windows pepXML encoding** (Comet writes a path containing "é" as
Windows-1252 bytes in a file declaring UTF-8): with 10b's refusal, a
non-ASCII path no longer reaches Comet from CometGUI, so the product is not
expected to meet it. If a scenario does meet it, stop and bring it to tier
1; do not change the scenario to avoid it.

**Carried to unit 16:** ``testing.rst``'s stale "48 graded checks" in the
e2e row (now 52); control P's growth to about 800 s; the nightly link
check's 1832 s. **To unit 12:** the user documentation and known-limitations
entry for the Windows refusal, now covering five parameters.

**For every orchestrator from now:** two unit agents (10b round 1, 10c
round 1) wrote their reports while their own gates were still running. Tell
every unit agent, in its brief, that a report written before its gates have
finished is not a report, and check the gates' exit lines yourself.

.. _p16b-answers-1203b:

Tier 1's rulings -- 2026-12-03, for the eighteenth orchestrator: 10c PARTIAL accepted; two product findings become units 10d and 10e
====================================================================================================================================

The seventeenth orchestrator closed unit 10c as PARTIAL at tier 1's limit
(final commit ``33980e9``; release runs 11, 47044604396, and 12,
47070252643, which tier 1 re-read from GitHub), briefed unit 11, and
stopped for context. Tier 1 pushed ``main`` at ``74e44da``.

**10c's PARTIAL grade and its named remainders are accepted.** AC-TST-07 is
met on Linux only. The remainders -- Windows red at step 15, macOS red at
the install step's wait, everything after them on both, and the three
remainders of :ref:`p16b-answers-1203` -- are graded PARTIAL, never passes.

**Finding 1: ``D-004``'s Rosetta 2 detection is not in the product. That
is a defect against a decided owner decision; fix it as unit 10d.**
``D-004`` (decided 2026-08-29): "The application shall detect Apple
silicon, verify Rosetta 2 is present before the stage runs, and explain the
requirement rather than failing with an exec-format error." Conditions:

#. Detect Apple silicon and Rosetta 2's presence by a documented, cheap
   means, before the Percolator stage starts (and wherever the product
   already checks a tool's readiness, so the user learns early).
#. Without Rosetta 2, the stage does not start. The user is told, plainly,
   that Percolator on Apple silicon needs Rosetta 2 and how to install it
   (Apple's ``softwareupdate --install-rosetta``). Never a generic error.
#. Proved by tests that inject both answers (present, absent) and a test
   red without the check; targeted PIT; the macOS runner shows the present
   path. The absent path cannot be shown on a hosted runner; say so.
#. Unit 12 carries the user words in ``platform_support.rst`` and
   ``limelight_integration.rst``.

**Finding 2: Percolator 3.07.1's XML output not observed by the product's
probe on Windows. Diagnose first, as unit 10e.** Earlier phases recorded
3.07.1's Windows build as XML-capable; Limelight working out of the box on
Windows depends on it. Conditions:

#. Find the cause from evidence before changing anything: the exact probe
   command, its output and exit code on the runner, and the same binary's
   own help or version text.
#. If the cause is in the product's probe, fix it with a test red on the
   old code. If the Windows binary really lacks XML output, **stop and
   bring it to tier 1** with the evidence: that contradicts recorded facts
   and may be the owner's.

**Runner runs for 10d and 10e together: at most two release runs.** State
each one's purpose before pushing. They may record how far the Windows and
macOS scenarios now get. A small harness fix there (for example, the macOS
expectation that two installs are enough, when the product's default
Percolator before Limelight is enabled is the managed 3.09) may ride along,
but 10c is closed: no round is spent on the scenarios for their own sake.

**Then unit 11** from ``scratch/p16/orch/briefs/u11.txt`` (P16-32), and
units 12 to 16 with their placements.

.. _p16b-owner-1203:

The owner's answer -- 2026-12-03, for the nineteenth orchestrator: Percolator's XML on Windows (unit 10e)
=========================================================================================================

The eighteenth orchestrator accepted unit 10d (``D-004``'s Rosetta 2
check) and found unit 10e's cause on a Windows runner (release run 13,
47158208267, which tier 1 re-read from GitHub): Percolator 3.07.1 copies
its own command line into its XML file in the Windows code page, under
``encoding="UTF-8"``, so any accented letter in a path Percolator is given
makes the file unreadable and Limelight is lost. Because the managed tools
live in ``%APPDATA%\CometGUI``, a user whose Windows account name has an
accent meets it on every run, with nothing to move. Tier 1 pushed ``main``
at ``a173b81``.

**The owner's answer (2026-12-03): option B, repair that line.** The owner
was told: CometGUI re-writes only that one command-line entry in the right
encoding; scores and results are not touched; Percolator's original file is
kept unchanged beside the repaired copy and both are recorded. Conditions:

#. **Windows only, and only that element.** The repair touches only the
   bytes of the ``<command_line>`` element's text in Percolator's XML
   document(s). Every other byte of the repaired copy is identical to the
   original.
#. **Only when needed.** If the element's bytes are already valid UTF-8,
   nothing is written and the original is used as it is. Off Windows the
   repair never runs.
#. **Only when safe.** Before repairing, the whole document outside that
   element must already decode as strict UTF-8. If it does not, no repair:
   fail plainly, naming the file, as option A would. After repairing, the
   copy must parse as XML strictly and pass whatever validation the
   converter's input already gets; otherwise fail plainly.
#. **The right code page, read, not assumed.** Decode the element's bytes
   with the code page Windows actually used for the process's command line
   (the system ANSI code page, read at run time), never a hard-coded
   Windows-1252. A letter outside that code page is already refused by
   unit 9's guard.
#. **Provenance and containment.** Both files stay inside the run
   directory (``R-CMT-08``). The original is kept byte for byte, under a
   name that says it is Percolator's original. The run's provenance
   records that the repair happened: which file, which element, which code
   page, and both digests. The converter reads the repaired copy, and the
   provenance says so. No input file is modified.
#. **The capability probe applies the same rule**, so that it observes
   XML capability correctly from an accented folder.
#. **Proved:** a fixture from run 13's real bytes (``E9`` in
   ``prot\xE9omique run``); a test red without the repair; ASCII and
   already-valid UTF-8 left byte-identical with no copy written; invalid
   bytes outside the element refused; at least two code pages; never
   applied off Windows. Targeted PIT. **Release run 14**, the last allowed
   for 10d and 10e: on Windows, the probe observes XML from an accented
   folder, and the scenario from "protéomique run" gets past step 15.
#. **Comet's pepXML.** Comet on Windows writes paths into its pepXML the
   same way (the fifteenth orchestrator's finding, release run 7). With
   unit 10b's refusal, Comet's file paths are plain, but the run folder
   may not be. **Measure** whether the pepXML that the converter or the
   product reads carries code-page bytes when the run folder is accented.
   If it does, **stop and bring it to tier 1** with the evidence. The
   owner's answer covers Percolator's file; do not extend the repair to
   another tool's file without a ruling.
#. **Documentation:** unit 12 explains the repair in the user and
   provenance documentation, plainly. A note for a later release: report
   the encoding to Percolator's maintainers is the owner's choice, never an
   agent's (no upstream issue is filed).

Then unit 11 (P16-32) and units 12 to 16.

.. _p16b-owner-1204:

The owner's answer and tier 1's ruling -- 2026-12-04, for the twentieth orchestrator: Comet's pepXML on Windows; '&' in paths (unit 10f)
========================================================================================================================================

The nineteenth orchestrator accepted unit 10e (``16a9acb``: Percolator's
``<command_line>`` repaired on Windows, the original kept) and measured
condition 8 of :ref:`p16b-owner-1203`: release run 14 (47241354719, which
tier 1 re-read from GitHub) shows Comet 2026.03.0 on Windows writing the
run folder's path (``summary_xml``, ``search_summary/@base_name``) and, from
an accented spectra folder, ``msms_run_summary/@base_name`` in the code page
under ``encoding="UTF-8"``. CometGUI's ``CometPepXmlValidator`` then refuses
the file and the run stops at ``validate-comet-outputs``. Tier 1 pushed
``main`` at ``75d041f``.

**The owner's answer (2026-12-04): refuse clearly, for this release.** The
user can avoid it, as with the FASTA folder (:ref:`p16b-owner-1202b`).
Unit 10f. Conditions:

#. **On Windows only**, before the run starts (and where the product
   already checks a run's readiness), CometGUI refuses a non-ASCII
   character in the run (project) folder's path and in each spectra file's
   folder path -- every path Comet writes into its pepXML.
#. **The message is plain and actionable**, in the shape of unit 10b's:
   it names the folder and the letters, and tells the user to choose a
   folder whose full path has only plain (English) letters, giving an
   example such as ``C:\CometData``.
#. **Nothing else changes:** Comet's output, ``resolve_fullpaths``, the
   goldens and pinned digests, and Linux and macOS stay as they are. The
   validator is not loosened.
#. **Proved:** tests red without the refusal; ASCII passes; "é" refused for
   the run folder and for a spectra folder; never applied off Windows;
   targeted PIT.
#. **Documented** in unit 12 beside the FASTA-folder refusal, with the
   workaround, and listed as a known limitation; a repair (like 10e's) or
   relative paths are noted for a later release.

**Tier 1's ruling: '&' (and '<') in paths, on every platform.** Percolator
writes paths into its XML without escaping, so a folder name holding "&"
makes its XML unreadable on every platform (the nineteenth orchestrator's
finding, pre-existing). The user can avoid it, so the owner's rule of
2026-12-02 and 2026-12-04 applies: refuse clearly. Conditions:

#. **Measure first**, on this host: which characters break which tool's
   XML that the product or converter reads -- Percolator's XML, and
   Comet's pepXML (does Comet escape "&" and "<"?).
#. Then, **on every platform**, before a stage whose XML the product or the
   converter will read, refuse exactly the characters measured to break it,
   in exactly the paths that tool writes, with a plain message naming the
   folder and the character. Refuse nothing that was not measured to
   break.
#. Proved by tests red without the refusal; targeted PIT. Documented in
   unit 12.

**Runner runs for 10f: at most one release run (15)**, purpose stated
before the push. It shows the Windows refusal of an accented run folder
before Comet starts, and records whether run 14's macOS ``#launch`` click
red recurs; if it does, diagnose it in unit 16 or bring it to tier 1.

**Then unit 11** (P16-32; update its brief first: Percolator 3.07.1's XML
is now observed on Windows), and units 12 to 16. Unit 12 also owes: the
10e repair explained to users and in the provenance documentation, both
new refusals, and the "&" finding.

.. _p16b-answers-1204b:

Tier 1's rulings -- 2026-12-04, for the twenty-first orchestrator: 10f's six items; the link check's 429s
=========================================================================================================

The twentieth orchestrator accepted unit 10f (``45b3d6b``; release run 15,
47269064170) and committed unit 11 with its runner evidence (Windows RAW
runs 47290809388 measuring, 47292791191 green, 47292794543 planted red),
but did not sign unit 11 off. Tier 1 re-read those runs from GitHub and
pushed ``main`` at ``f4ff26c``. None of the following is the owner's.

**10f's items:**

#. **The spectrum file's own name refused on Windows too: confirmed.**
   Comet writes it into the same pepXML attribute the same way, so the
   owner's answer of 2026-12-04 covers it.
#. **A home folder holding "&" or "<": never silent.** Today Percolator's
   XML is simply never detected, with no message. That is a silent
   failure, and not acceptable. At tool readiness and before the
   Percolator stage, when the managed tools folder's path holds a
   character measured to break Percolator's XML, CometGUI says plainly that
   Limelight export is unavailable because of that folder's name, naming
   the folder and the character. No repair is attempted in this release.
   Unit 12 documents it as a known limitation. Do it as unit 10g.
#. **Non-path parameter values: refuse them too, as unit 10g.** My ruling
   of 2026-12-04 was about paths; the same reasoning holds for any value
   Comet writes into its pepXML unescaped. Measure on this host which
   parameter values reach the pepXML and which characters break it there,
   then refuse exactly those, in exactly those values, plainly, at
   parameter validation. Tests red without it; targeted PIT. No runner run
   is needed (Comet's behaviour is the same on every platform); say so in
   the sign-off.
#. **Windows Tier B's project folder.** The product now refuses
   "protéomique run" as a project folder, by the owner's decision. The
   scenario's **project** folder moves to a plain-letter path, so the
   scenario tests what the product supports; the accented **home** stays,
   because the managed tools there exercise 10e's repair. The refusal
   itself is tested by check 5d. Unit 16; it rides on the exit-gate
   release run, not a run of its own.
#. **The macOS ``#launch`` click red recurred:** unit 16 diagnoses it from
   the run's own evidence. Do not add a retry or a wait to hide it. If the
   cause is the product, it is a defect; if it is the hosted runner, bring
   it to tier 1 with the evidence.
#. The correction of the RAW counts is noted.

**The documentation link check's 429s from github.com pages (unit 16).**
The ``pipeline`` gate was red on it in the twentieth orchestrator's run.
At the exit gate it must be green honestly. Conditions: no link skipped,
no list shortened, a 429 never counted as a pass, and the 600 s limit not
raised without tier 1's ruling. Honouring ``Retry-After`` within the
limit, asking each distinct URL once, and similar measures are allowed. If
it cannot be met inside the limit, bring tier 1 the measurements and
options.

**Order of work:** unit 11's local sign-off first (as the twentieth
orchestrator lists: the diff, ``--only hardening`` alone, ``--only
workflows,flakiness,traceability,docs``, ``cometgui-app`` verify, an
injection of your own; then the AC-TST-11 map edit). Then unit 10g. Then
units 12 to 16; the draft brief for unit 12 is at
``_build/p16-orch/briefs/u12.draft.txt``.

.. _p16b-answers-1204c:

Tier 1's notes -- 2026-12-04, for the twenty-second orchestrator: 11 and 10g accepted; units 12 to 16
=====================================================================================================

The twenty-first orchestrator accepted unit 11 (AC-TST-11 tested; nightly
runs 47292791191 green and 47292794543 planted red) and unit 10g, and
stopped for context with unit 12 next. Tier 1 re-read the three Windows RAW
nightly runs' final job outcomes from GitHub: large dataset, both
determinism jobs, fixture acceptance, version matrix and tool manifest
green in all three; GUI suites, Limelight sandbox and both performance jobs
red as designed (stubs and the no-profile red); "real checks" (the
documentation link check) red in 47290809388 and green in the other two --
which is unit 16's link-check item, and shows it is intermittent today.
Tier 1 pushed ``main`` at ``e934604``.

**Confirmed by tier 1:** 10g's refusal of the selected enzyme rows' name
and residues (measured to reach the pepXML unescaped, so inside the ruling
of :ref:`p16b-answers-1204b`); the notice for a user-registered Percolator,
in words that do not claim the folder as the cause; hardening control K's
new Kc and Kd (a tightening; hardening now has 37 controls).

**Units 12 to 16** follow, in the work log's order, with their placements
and every item carried to them in this brief's earlier sections. Unit 12's
brief is ``scratch/p16/orch/briefs/u12.txt``; check it against the
placements before dispatching.

.. _p16b-owner-1204d:

The owner's answer -- 2026-12-04, for the twenty-third orchestrator: repair Comet's pepXML on Windows (unit 10h)
================================================================================================================

The twenty-second orchestrator accepted unit 12 (the user documentation,
``63cc4a2``..``c04f19e``) and found that CometGUI keeps its one project in
``%APPDATA%\CometGUI\projects\default`` with no way to choose another
(``ProjectSession``). So unit 10f's refusal of a non-English runs folder
stops **every** search for a Windows user whose account name has such a
letter. Tier 1 had told the owner the user could avoid it; for the project
folder that was wrong, and tier 1 told the owner so. Tier 1 pushed ``main``
at ``7d2e73f``.

**The owner's answer (2026-12-04): repair Comet's file, as unit 10e does
for Percolator's.** Unit 10h. Conditions, mirroring :ref:`p16b-owner-1203`:

#. **Windows only, and only the path-bearing attributes** Comet writes in
   the code page (measured so far: ``summary_xml``,
   ``search_summary/@base_name``, ``msms_run_summary/@base_name``; measure
   for others and include exactly those). Every other byte of the copy is
   identical to Comet's original.
#. **Only when needed:** bytes already valid UTF-8 are left alone, and no
   copy is written. Never off Windows.
#. **Only when safe:** the document outside those attributes must already
   decode as strict UTF-8, or no repair and a plain failure naming the
   file. The copy must then parse strictly and pass
   ``CometPepXmlValidator`` **unloosened**.
#. **The code page read at run time,** through the one source 10e and the
   Windows guard share; never a hard-coded Windows-1252.
#. **Provenance and containment:** both files in the run directory
   (``R-CMT-08``); Comet's original kept byte for byte under a name that
   says so; provenance records the file, the attributes, the code page and
   both digests; every reader of the pepXML (the validator, the results
   reader, the Limelight converter, PDV) reads the copy, and provenance
   says so.
#. **Lift 10f's Windows refusal** for the project (runs) folder, spectra
   folders and spectrum names, for letters the code page holds. Letters
   outside it stay refused by unit 9's guard. Unit 10b's refusal (Comet's
   file paths, the FASTA among them) stays: Comet itself cannot open those.
   The '&'/'<'/'"' refusals stay.
#. **Tier 1's ruling for what still refuses unavoidably:** a home folder
   holding "&" or "<" (rare) still makes the project folder refused. That
   message must not ask the user to move the project. It says plainly what
   works, and ``known_limitations.rst`` lists it.
#. **Proved:** a fixture from the measured real bytes (release run 14,
   ``E9`` in the three attributes); a test red without the repair; ASCII
   byte-identical with no copy; invalid bytes elsewhere refused; at least
   two code pages; never off Windows; the readers shown reading the copy;
   targeted PIT. **One Windows release run:** a search from a project
   under an accented home and from an accented spectra folder passes
   ``validate-comet-outputs`` and completes.
#. **Documentation:** ``known_limitations.rst`` and the user pages drop the
   account-name limitation and explain the repair plainly, beside 10e's.

**This replaces item 4 of** :ref:`p16b-answers-1204b`: Windows Tier B's
project folder stays under "protéomique run", because the product now
supports it; it tests 10h's repair.

**Order of work:** unit 10h first, then 13, 14a, 14b, 15 and 16a to 16d
(P16-40), then the exit-gate preparation as the twenty-second
orchestrator's dispatch describes.

.. _p16b-owner-1205:

The owner's answer and tier 1's rulings -- 2026-12-05, for the twenty-fourth orchestrator
==========================================================================================

The twenty-third orchestrator accepted units 10h (Comet's pepXML repaired
on Windows), 13 (developer tree and release documents) and 14a (``D-009``'s
copyright line), and stopped for context at a unit boundary with 14b next.
Tier 1 re-read release run 16 (``47416184340``, ``88a4f05``) from each
job's log: Windows checks 5d (6 of 6) and 10 (3 of 3, Cp1252 read at run
time, both files with their digests) passed, and
``release-platform-checks.sh`` passed on Windows. The job's red is Tier B's
"two installs" wait on Windows and macOS (unit 10c's named remainder). The
Linux job's red is ``release-sign-notarise.sh`` exiting 70 on purpose (no
signing infrastructure; owner-only). Tier 1 ran ``docs-build.sh`` (0
warnings) and pushed ``main`` at ``335e7f9c``.

**The owner's answer (2026-12-05): accented spectrum file names stay
refused on Windows.** This replaces the "spectrum names" words of
condition 6 of :ref:`p16b-owner-1204d`. Measured (``e2e_harness.rst``,
unit 10h), such a name reaches the PIN's ``SpecId``, Percolator's tables
and its pout XML ``psm_id``. Those are not repaired. The user can avoid it
by renaming the file or a copy. The refusal's message names the file and
says to rename it, and ``known_limitations.rst`` lists it. Nothing is to
be built for it.

**Tier 1's rulings on the orchestrator's other two items:**

#. **The release workflow keeps what it builds, and scans dependencies
   (unit 16 or wherever the orchestrator places it, before the exit-gate
   release run).** ``release.yml`` keeps each runner's packages,
   ``SHA256SUMS`` and SBOM as run artefacts. It uses the same pinned
   ``actions/upload-artifact`` commit ``windows-percolator.yml`` already
   uses, and ``check-workflows.py`` must allow it there as it does there.
   No credential, no ``secrets.``, no ``GITHUB_TOKEN`` and no write
   permission (rule 5 and the owner's answer of 2026-12-02 stand). The
   release job also runs ``scripts/ci/dependency-scan.sh`` (OSV, public),
   so ``AC-REL-01`` is graded on the release itself. Proof: the exit-gate
   release run lists the artefacts, and a downloaded ``SHA256SUMS``
   verifies the downloaded packages. Publishing them on a public release
   page is the owner's act at release time (``D-001`` comes first) and
   goes on the owner-only list. ``releasing.rst`` says how. Gate item 4's
   "published" half is graded PARTIAL until the owner does it.
#. **``docs/conf.py``'s ``author``** becomes "Michael Riffle and the
   University of Washington", matching ``copyright`` and ``D-009``
   (unit 14b).

**Order of work:** unit 14b from ``scratch/p16/orch/briefs/u14b.txt``,
then 15 and 16a to 16d, then the exit-gate preparation as the
twenty-second orchestrator's dispatch describes (a final release run and
final pull-request pipeline run, proposed grades for the nine items, the
owner-only list). Then stop. ``scripts/build.sh`` and the full
``verify-all-gates.sh`` stay tier 1's, once, at the exit gate.

.. _p16b-owner-1205b:

The owner's answer and tier 1's rulings -- 2026-12-05, for the twenty-fifth orchestrator
=========================================================================================

The twenty-fourth orchestrator accepted units 14b (licence audit prepared,
owner's sign-off block empty), 15 (material for the six UX activities and
an agent review, AR-01..AR-07), 16a (the link check green honestly within
600 s), 16b and 16c. It stopped for context at a unit boundary with 16d
next and 16e (tier 1's release-workflow ruling of
:ref:`p16b-owner-1205`) after it. Tier 1 found the tree clean and nothing
running, removed the 16a hang guard ``_build/p16u16a/m1`` (no process
live), and pushed ``main``.

**The owner's answer (2026-12-05): fix six of the seven agent-review
defects before release.** These are AR-02 to AR-07 in
``docs/developer/ux_validation/agent_review.rst``:

* AR-04: no development note reaches a user. ``SectionArrivals``' phase
  texts and the PDV "phase 16 obtains" advisory go, and no false sentence
  stays.
* AR-06: Comet's placeholder ``/some/path/db.fasta`` is not shown as a
  value, and "No problems." never stands beside "Not found". Show whether
  **Run** then refuses.
* AR-05: Tool Manager shows the user guide's names, in the visible text and
  the accessible names, and plain words for capability codes.
* AR-07: the weights table's headers can be told apart at 1280 by 800.
* AR-03: focus on ``results-sort-pep`` is scrolled into view.
* AR-02: a keyboard user can leave the Expert draft. At minimum the screen
  says Ctrl+Tab. Tab typing a tab is acceptable only if the hint is shown.

**AR-01 (719 Tab stops) is not fixed now.** It goes to the owner's keyboard
session (``AC-UX-06``) as a recorded, untriaged finding, and
``triage.rst`` says so. Each fix is a small unit with its own tests, an
injection red and restored, and its GUI suite run. No GUI test is
quarantined or loosened. The agent review stays labelled as such and
satisfies no ``AC-UX`` criterion.

**Tier 1's rulings on the orchestrator's other items:**

#. **The traceability map gets an ``unmet`` kind.** The eight criteria
   held as "planned" against finished phases (``AC-TST-01``, ``-03``,
   ``-05``, ``-10``, ``AC-RES-10``, ``AC-INS-02``, ``-07``, ``-09``) are
   marked ``unmet``, each with its existing note on what is missing.
   ``traceability.sh`` tallies the kind and never counts it as met. This
   lands before the exit-gate release run. Gate item 2 is then graded on
   that honest map, so it is PARTIAL while any criterion is ``unmet``.
#. **``AC-INS-01`` stays mapped to the hosted-runner checks.** The
   criterion is that no separate Java is needed. The checks prove that
   directly, with every runner's own JDK kept out of the launch, and the
   map's notes already say a hosted runner is not a user's machine. The
   clean-machine half is gate item 3: the owner's real installs.
#. **Every package carries its licence notices.** This is compliance, not
   a choice. Each package carries:

   * the GPL-3.0 text (``LICENSE``);
   * a third-party notices file covering every component the package
     bundles, with the licence text each licence requires: AtlantaFX's MIT
     notice, the Java runtime's, and Comet's for the ``-q`` text CometGUI
     ships;
   * the K562 spectra's terms if any package carries them.

   A release check fails when a package lacks them. Plan it with
   ``licence_audit.rst``. The audit's sign-off and the WiX/MS-RL question
   stay the owner's.
#. **Sphinx's unbounded Retry-After wait is bounded.** ``linkcheck_once``
   or the wrapper refuses a Retry-After longer than the 600 s limit and
   reports that link red (never a pass). A self-test case proves it within
   the 60 s per-case bound. The 600 s limit is unchanged.
#. **The two hung unit agents** are recorded. Briefs keep the warning
   against ``rm`` on a path built from a variable, a glob or ``$(...)``.

**Order of work:**

1. Unit 16d (items A6 and A7 added).
2. Unit 16e (the release workflow, with items 3 and 4 above folded in or
   as their own small units).
3. The traceability ``unmet`` kind.
4. The six UX fixes.
5. The exit-gate preparation:

   * one final release run (the artefacts kept, a downloaded
     ``SHA256SUMS`` verifying the downloaded packages, the notices present
     in each package);
   * one final pull-request pipeline run;
   * proposed grades for the nine items;
   * the owner-only list.

Then stop. ``scripts/build.sh`` and the full ``verify-all-gates.sh`` stay
tier 1's, once, at the exit gate.

.. _p16b-owner-1206:

The owner's answer and tier 1's rulings -- 2026-12-06, for the twenty-sixth orchestrator
=========================================================================================

The twenty-fifth orchestrator accepted units 16d to 16i. It stopped for
context at a unit boundary, with unit 16j (AR-03, AR-02) briefed and not
dispatched, and the exit-gate preparation not started. Tier 1 found the
tree clean, nothing running and no injection in place, and pushed
``main``. These answer its six escalations (work log, *Blockers
escalated*, the twenty-fifth entry).

**The owner's answer (2026-12-06): the release artefacts are kept for 7
days.** ``release.yml``'s upload sets ``retention-days: 7``, and
``check-workflows.py`` holds it. ``releasing.rst`` tells the owner to
download within 7 days of a run, or to re-run the release workflow at the
publishing commit first.

**Tier 1's rulings:**

#. **The macOS** ``#launch`` **red: adopt the event-ordered click.** After
   its robot posts a click, ``clickOn`` waits until the scene has received
   that release. The wait is bounded at no more than 5 s, and when it runs
   out the step fails red, naming the event never received. This is
   ordering the harness's own input, not waiting on the product. It is
   never a retry of the click and never a longer wait for the product's
   response. It applies on every platform, and 16d's evidence capture
   stays. Proofs:

   * a test in which the event is never delivered goes red within the
     bound;
   * an injection that drops the wait is shown red on a stand-in for a
     late window server, or the agent says plainly why that cannot be
     shown on Linux.

   The final release run's macOS job is read for ``#launch``.
#. **The tightened** ``planned`` **rule is adopted.** ``planned`` is
   refused against a phase that is PARTIAL or PASSED. Before the final
   runs, the eleven phase-16 ``planned`` entries are each made honest:
   ``tested`` with their evidence, ``human`` with the owner's sign-off
   still to come, or ``unmet`` with what is missing. None is left
   ``planned``. Gate item 2 is graded on that map.
#. **A 503 is red in the link check** unless the bounded retry recovers
   it, as a 429 is. "Ignored" is never a pass. The 600 s limit is
   unchanged. If this makes the nightly link check red, the run is read
   and the host named. No link is removed or skipped to get green.
#. **The Windows branch of** ``PercolatorSteps.clearReadOnly`` **runs on
   Windows.** The release job's Windows platform checks gain a graded
   check: a step's outputs are made read-only on NTFS as the product makes
   them, the step is re-run through the product's code, and the check
   requires the re-run to succeed. It is shown red with the fix removed,
   in a test or the check's ``--self-test``.
#. **Product words made true (unit 16j or a small unit beside it):**

   * the Run section's description (``SectionId.RUN``) says only what the
     section shows. The specification lists those contents as recommended
     sections, so the specification is unchanged;
   * when the database is missing, Run's parameter half no longer says
     "The parameters do not block a run". It says the run is refused
     until a database is chosen. Save stays allowed;
   * the Percolator badge and the Provenance section's visible labels use
     the plain words AR-05 introduced. The provenance record keeps its
     codes.
#. **The PSM table's sort words against the weights table's arrows** go to
   the owner's UX sessions as a recorded observation, with no change.

**Order of work:**

1. Unit 16j (AR-03, AR-02) together with item 5.
2. Items 1, 2, 3 and 4, and the retention line, as small units.
3. The exit-gate preparation:

   * one final release run (the artefacts kept for 7 days, a downloaded
     ``SHA256SUMS`` verifying the downloaded packages, the notices in
     each package, the MSI table listing, the new Windows check, the
     macOS ``#launch`` step read);
   * one final pull-request pipeline run;
   * the nine items with proposed grades;
   * the owner-only list.

   Expect one repair round, because some of these release steps have
   never run.

Then stop. ``scripts/build.sh`` and the full ``verify-all-gates.sh`` stay
tier 1's, once, at the exit gate.
