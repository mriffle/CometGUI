==============
Project Status
==============

:Project: CometGUI -- Comet + Percolator desktop workflow
:Updated: 2026-12-08
:Updated by: Main orchestrator, session 13 (2026-12-08: the owner set aside
   ``D-011`` option D -- an Intel Mac Comet from upstream is unlikely; option
   A stands. 2026-12-07: **Phase 16
   signed off PARTIAL** after units 16j to 16m, release run 17 and
   pull-request run 10, and tier 1's build 11/11 and gates 27/27.
   2026-12-06: units 16d
   to 16i accepted by tier 2; the owner set the release artefacts' keeping
   to 7 days; tier 1 ruled on six escalations; a twenty-sixth orchestrator
   dispatched. 2026-12-05: units 14b,
   15, 16a, 16b and 16c accepted by tier 2; the owner chose to fix six of
   the seven agent-review UX defects; tier 1 ruled on the traceability
   map, the licence notices and the link check; a twenty-fifth
   orchestrator dispatched. Earlier: units 10h,
   13 and 14a accepted by tier 2; release run 16 re-read by tier 1; the
   owner kept the refusal of accented spectrum file names on Windows;
   tier 1 ruled on the release artefacts and the docs author; a
   twenty-fourth orchestrator dispatched. 2026-12-04: unit 12
   accepted; the owner chose to repair Comet's pepXML on Windows, after
   tier 1 corrected what it had told the owner; a twenty-third
   orchestrator dispatched. Earlier: units 11
   and 10g accepted; a twenty-second orchestrator dispatched for units 12
   to 16. Earlier: unit 10f
   accepted; unit 11's runner evidence in; tier 1 ruled on 10f's items; a
   twenty-first orchestrator dispatched. Earlier: unit 10e
   accepted; the owner chose a clear refusal for accented run and spectra
   folders on Windows; tier 1 ruled the same for '&' in paths; a twentieth
   orchestrator dispatched. 2026-12-03, last: unit 10d
   accepted; the owner chose to repair Percolator's command-line line on
   Windows; a nineteenth orchestrator dispatched. Earlier: unit 10c
   closed PARTIAL; two product findings became units 10d and 10e; an
   eighteenth orchestrator dispatched. Earlier: units 10a and 10b
   accepted; tier 1 set a limit for unit 10c; a seventeenth orchestrator
   dispatched. 2026-12-02, last: units 9 and
   9b accepted; the owner chose a clear refusal for accented FASTA folders
   on Windows; a sixteenth orchestrator dispatched. Earlier: unit 9's rounds
   done, not yet signed off; the owner chose to wait and retry on GitHub's
   rate limit, with no credential; a fifteenth orchestrator dispatched.
   2026-12-01, last: 7d accepted;
   unit 9 paused after release run 1; the owner chose 1.0.0 as the first
   release's number; a fourteenth orchestrator dispatched. Earlier the same
   day: unit 8 accepted;
   7d round 3 done but not accepted; tier 1 ruled on Maven Central's 429;
   a thirteenth orchestrator dispatched. 2026-11-30, last: the owner
   moved PIT to a separate required check; a twelfth orchestrator
   dispatched. Before that: 7d
   stopped on two Debian-12-bound tests; tier 1 ruled on a pinned Debian 12
   container; an eleventh orchestrator dispatched. Earlier: unit 7 accepted;
   unit 7d added for the pull-request pipeline; a tenth orchestrator
   dispatched. 2026-11-29, last: 7c stopped;
   the owner chose normalized pins, leaving out only date and folder; the
   ninth orchestrator resumed. Before: 7a and
   7b accepted; ``D-016`` decided, option C for this release; a ninth
   orchestrator dispatched, first job 7c. Earlier: unit 6b
   accepted; an eighth orchestrator dispatched, first job unit 6 round 2.
   Earlier 2026-11-29: unit 6 PARTIAL;
   the owner chose to re-measure ``D-016`` with the fast tests; unit 6b
   confirmed. 2026-11-28, later: unit 5
   accepted in full; a seventh orchestrator dispatched, first job unit 6.
   Earlier 2026-11-28: 5c and most of
   5d accepted; the owner allowed ``percolator-fixture`` to be retaken by
   the procedure; a sixth orchestrator dispatched. 2026-11-27, later: the fourth
   orchestrator accepted units 4f and 4g and stopped at a unit boundary;
   tier 1 ruled on what it left open and dispatched a **fifth**
   orchestrator, first job unit 5c. Earlier: **the owner
   answered the open questions** -- the FASTA path stays and is documented,
   Percolator 4.00 not adopted for this release, ``D-009`` decided; unit 4f
   ruled, specification revision 24. Earlier that day: the third
   orchestrator stopped at a unit boundary with 4d, 5a's second half, 4e
   and 5b accepted; specification revision 23; two questions put to the
   owner; a fourth orchestrator dispatched. 2026-11-26, phase still
   paused: **the owner ruled on E5** -- CometGUI drops a repeated PSM row at
   the PIN merge, keeping the first; specification revision 22,
   ``R-CMT-06``; unit 4d added to the Phase 16 brief; tier 1 ruled that
   5a's cut stands on conditions; **the owner resumed Phase 16** and a third
   phase orchestrator was dispatched. Before that, session 12 (**``D-016``, ``D-017`` and
   ``D-006``'s CI fixture decided; a trimmed-FASTA step added to Phase 16;
   ``D-018`` decided; Thermo RAW files found and ``D-019`` decided; **Phase
   16 dispatched, paused by the owner after its second unit, and resumed
   the same day; ``D-020`` raised and decided, option A**; 2026-11-13: a
   second pause ordered, to take effect after unit 5a, and a server restart
   expected; 2026-11-14: **Phase 16 PAUSED after unit 5a, which is
   PARTIAL** -- a fresh session starts at :ref:`status-p16-pickup`))
:Current phase: **Phase 16 (documentation and release qualification),
   SIGNED OFF PARTIAL by tier 1 on 2026-12-07** at ``58af1caf``
   (:ref:`status-p16-signed`): build 11/11, gates 27/27, release run 17 and
   pull-request run 10 re-read. The remaining items are the owner's own:
   UX sessions, real installs, the licence audit sign-off, ``D-001``'s
   confirmation, Read the Docs, required checks, publishing
   and signing. No orchestrator is running. History follows. **RESUMED by
   the owner 2026-11-26** (*"Rule on the cut, then
   resume Phase 16"*) after a pause from 2026-11-14, after unit 5a. The
   third orchestrator accepted units 4d (the repeated-row drop), the second
   half of 5a, 4e (the converter runs in the run's directory) and 5b (the
   cancel tests on the committed FASTA), and stopped on 2026-11-27, its
   context short. A fourth orchestrator accepted units 4f (provenance of a
   failed step, revision 24) and 4g (Percolator 4.00 not adopted) and
   stopped the same day. A fifth accepted 5c and most of 5d, and stopped on
   a threshold question, which the owner answered on 2026-11-28. A sixth accepted
   the rest of unit 5 on 2026-11-28 and stopped for context. A seventh did
   unit 6 (PARTIAL: ``D-017`` done) and unit 6b (an ``Error`` thrown by
   a step), and stopped for context. An eighth did 6 round 2
   (``D-016`` left out for this release, the owner's choice of 2026-11-29),
   7a and 7b, and stopped for context. A ninth finished unit 7 (7c
   round 2, on the owner's ruling of 2026-11-29) and stopped for context.
   A tenth provisioned the pull-request pipeline on a runner (unit 7d, not
   yet green) and stopped for context. An eleventh put the job in a pinned
   Debian 12 container, where everything is green but PIT does not fit in
   90 minutes, and stopped for context. A twelfth made PIT a separate check
   of nine pieces (7d round 3, green on a runner but not yet accepted) and
   finished unit 8, then stopped for context. A thirteenth accepted unit 7d
   (round 4: the pull-request pipeline, all ten jobs green on a runner),
   began unit 9 (release qualification on three runners) and stopped for
   context. The owner chose 1.0.0 as the first release's number on
   2026-12-01, because macOS will not package a version starting with 0.
   A fourteenth finished unit 9's rounds (installers built and smoke-tested
   on all three runners) but did not sign it off, and stopped for context.
   A fifteenth accepted unit 9 and 9b (GitHub's rate limit waited out
   once), committed unit 10a without signing it off, and stopped for
   context. A sixteenth accepted units 10a and 10b (the Windows refusal
   of accented folder names for Comet's files) and stopped for context
   with unit 10c (the packaged end-to-end runs on Windows and macOS) in
   progress. A seventeenth closed unit 10c as PARTIAL at tier 1's limit
   and stopped for context. An eighteenth accepted unit 10d (``D-004``'s
   Rosetta 2 check), found unit 10e's cause, and stopped for a product
   decision, which the owner made on 2026-12-03. A nineteenth accepted
   unit 10e (the repair of Percolator's XML on Windows), measured the same
   fault in Comet's file, and stopped for a product decision, which the
   owner made on 2026-12-04. A twentieth accepted unit 10f (the two
   refusals), brought unit 11 (the Windows RAW search) to green on a runner
   without signing it off, and stopped for context. A twenty-first
   accepted units 11 and 10g and stopped for context. A twenty-second
   accepted unit 12 (the user documentation) and stopped on a product
   problem, which the owner decided on 2026-12-04. A twenty-third accepted
   units 10h (repairing Comet's pepXML on Windows), 13 and 14a and stopped
   for context; the owner kept the refusal of accented spectrum file names
   on Windows (2026-12-05, :ref:`p16b-owner-1205`). A twenty-fourth accepted
   units 14b, 15, 16a, 16b and 16c and stopped for context; the owner chose
   to fix six of seven agent-review UX defects (:ref:`p16b-owner-1205b`).
   A twenty-fifth accepted units 16d to 16i (the release job keeps what
   it builds; licence notices in every package; the traceability ``unmet``
   kind; four of the six UX fixes) and stopped for context.
   A twenty-sixth accepted 16j to 16m (the last two UX fixes and tier
   1's rulings of 2026-12-06, :ref:`p16b-owner-1206`) and prepared the
   exit gate (release run 17, pull-request run 10). Tier 1 signed the
   phase off PARTIAL on 2026-12-07.
   The owner answered every open question on 2026-11-27 (the FASTA path
   stays and is documented; Percolator 4.00 not adopted for this release;
   ``D-009`` decided). A fresh session that finds no agent running starts at
   :ref:`status-p16-pickup`, which tells it how to pick the phase up. Units 1, 2, 3, 3b, 4 and 4c are accepted by the
   phase orchestrators. **Unit 5a is PARTIAL**: the real-binary tests of the
   tools and Comet-parameter modules now search a cut of the committed
   FASTA and that half is signed off by tier 2; the workflow and application
   half was not started, because on that cut the Limelight converter refuses
   the run (Phase 14's finding E5). **E5 is settled by the owner
   (2026-11-26)**: the product drops the repeated row before Percolator, as
   the new unit 4d, which goes first when the phase resumes
   (:ref:`p16b-e5-ruling`). Tier 1 ruled the same day that 5a's
   identified-only cut stands, for tests that pin counts and never for a
   rate. 5b to 5e and 6 to 16 have not started.
   No exit-gate item is met and the phase is not signed off; tier 1 has
   checked none of this session's units itself. **No ``D-`` item is open**
   (``D-020`` decided, option A, 2026-11-12). ``main`` is pushed with all of
   this. The phase may push branches named ``phase16/...`` for runner
   evidence, and nothing else; one exists, ``phase16/raw-trial-1``.
:Overall: Sixteen phases are signed off -- 02, 06 and 07 PASSED; 00, 01, 03,
   04, 05, 08, 09, 10, 11, 12, 13, 14 and 15 PARTIAL -- plus the Comet
   2026.03.0 intake (PARTIAL, ``D-011``). The repository, build and every
   quality gate exist and have each been seen to fail on a deliberate defect.
   **Build economy is a standing owner rule**: the full ``scripts/build.sh``
   plus ``scripts/verify-all-gates.sh`` (about 4 h at Phase 15 -- build 144
   min, the 24 controls 95 min four at a time) runs once per phase, at the
   exit gate, by tier 1. **``D-017`` option A is implemented** (Phase 16
   unit 6, ``9d0fb50``: workflow and results held to 90/85). **``D-016`` is
   left out for this release** (the owner, 2026-11-29: both measured
   configurations cost five to seven times the bound), so ``R-TEST-02`` is
   met only in part. Also Phase 16 work, and wired into CI in unit 7b, is ``D-006``'s CI fixture, decided the same day: **the
   two K562 mzML files of the local fixture, as they are** (*"yes, use the
   K562 pair as the CI fixture"*), **with a FASTA trimmed to suit them
   rather than the whole proteome** -- a step the owner added to Phase 16
   (``phases/PHASE-16-release.rst``, *The CI fixture*; new exit gate item
   8). The trimmed FASTA changes the fixture's digest, so every golden is
   regenerated once, with its review record. The owner also amended
   ``D-006`` part 1 that day: small test files may be kept in the repository
   where no licence is violated. So the trimmed FASTA is committed
   (``D-018``, option A); the K562 mzML files stay fetched by checksum,
   their redistribution terms never having been established. **The Thermo
   RAW search the owner asked for found suitable files**: nine under 10 MB
   on PRIDE, the best giving 906 PSMs and 787 peptides at 1% FDR after
   conversion to mzML on this host. Phase 16 is amended to add a RAW fixture
   to CI (*The Thermo RAW fixture*; exit gate item 9), starting with a trial
   on a Windows runner, because nothing yet shows Comet on Windows reads
   these files. The owner chose the file: ``ph050213_18.raw`` (``D-019``,
   option A), and had the search report kept
   (``docs/feasibility/small-thermo-raw-files.rst``). No ``D-`` item is
   open. ``D-009`` was decided on 2026-11-27 (Michael Riffle and the
   University of Washington). ``D-011`` option D was set aside by the owner
   on 2026-12-08; option A stands.
   The nightly stays red until the fixture is wired into its jobs
   (:ref:`status-p15-signed`).

This file is the **only** authoritative record of where the project is. Update
it at every gate, every decision and every milestone. If it disagrees with
anything else, fix it here first.

.. _status-p16-pickup:

Picking up Phase 16 in a fresh session (written 2026-11-14)
===========================================================

**2026-12-07: Phase 16 is signed off PARTIAL** (:ref:`status-p16-signed`).
No agent work is pending and no orchestrator is running. What remains is
the owner's list in that section. A fresh session waits for the owner.

**Read this before anything below it.** It is written for a main
orchestrator who starts with nothing but the repository. The general
procedure is ``ONBOARDING.rst``, *If a phase is already in progress when
your session starts*; the owner's standing instructions are its *Working
with the owner*. This section holds what is particular to now.

**2026-11-26: the owner resumed the phase** and a third orchestrator was
dispatched (change log, 2026-11-26). If you are a fresh session and no agent
is running, the phase is not paused: follow ``ONBOARDING.rst``, *If a phase
is already in progress when your session starts*, check the tree as below,
and resume with one fresh orchestrator from the brief's *For any later
orchestrator* and *Tier 1's rulings -- 2026-11-26*, telling the owner what
you found. What follows was written for the pause and is kept as its record.

What was true when this was written
-----------------------------------

2026-11-14. **The pause the owner ordered has taken effect.** The second
phase orchestrator stopped after unit 5a and wrote its pause handoff
(``handoffs/PHASE-16-handoff.rst``, commit ``df568b0``); tier 1 recorded the
pause here and pushed ``main``. The tree was clean, nothing was running, no
injection marker existed, and the only phase branch on the remote was
``phase16/raw-trial-1``. Nobody had run ``scripts/build.sh`` or the full
``scripts/verify-all-gates.sh`` in this phase.

* **Accepted by the phase orchestrators** (tier 2; tier 1 has not signed the
  phase off): unit 1, the Windows RAW trial; 2, the trimmed FASTA; 3 and 4,
  Phase 15's residue; 3b, PSM identifiers without the run's path; 4c, a lost
  Install press.
* **PARTIAL: unit 5a.** *Landed and signed off by tier 2* (``e88e440`` to
  ``581a659``): the real-binary tests of ``cometgui-tools`` and
  ``cometgui-params-comet`` search a cut of the committed FASTA -- its first
  500 records marked ``identified``, 392,463 bytes, SHA-256
  ``c12a0261...088e`` -- with the pinned counts retaken from both Comet
  releases. *Not started:* the 16 workflow and 10 application test classes
  behind ``RealComet.subset`` and ``RealSearch.subset``, which still search
  the whole proteome's first 1,000 records and pass. The agent's unapplied
  edits for them are on disk, not in git:
  ``scratch/p16/u5a/patches/``.
* **Not started:** 5b to 5e (the cancelling tests; Phase 00's search
  outputs; the goldens and the named fixture; the remainder), 6 (``D-016``,
  ``D-017``), 7 (the fixture in CI), 8 to 10 (launcher, packaging, three
  runners), 11 (the RAW smoke test through the product), 12 to 16 (the
  documentation, the licence audit, the UX preparation, traceability). The
  work log has each unit's acceptance conditions.
* **Tier 1 itself has verified only this much:** the trimmed FASTA's
  acceptance check and self-test (run 2026-11-12, floors confirmed), and
  that runner run ``43150059739`` completed successfully. It has **not**
  re-read that run's counts, read any unit's diff, or run a full build.
  Everything said above of units 3 to 5a is the phase orchestrator's report.

What tier 1 owes before the phase can go on
-------------------------------------------

The orchestrator put these to tier 1 with the pause. **Items 1 and 2 are
settled (2026-11-26) and written into the brief; the rest are for tier 1 at
the phase's sign-off, or placed in units, as each says.**

1. **SETTLED 2026-11-26 by the owner** -- *"Have CometGUI only take the
   first instance of the exact same peptide and mods"*, *"Before
   Percolator"*; no issue is to be filed upstream. Tier 1 found first that
   the duplicate is in **Comet's own pepXML** (scan 11483 of ``K562_3``: the
   same peptide, oxidation at the same position, XCorr 0.248 and 0.239), not
   the converter's or Percolator's making, and that the converter accepts
   one peptide with the modification at different positions. Written as
   specification revision 22 (``R-CMT-06``) and as unit 4d, first on
   resuming, in ``handoffs/PHASE-16-BRIEF.rst`` (:ref:`p16b-e5-ruling`). The
   tests that convert stay at five results per spectrum. What follows is
   the question as it stood:

   **How the tests that convert to Limelight XML stand on the committed
   FASTA.** With Comet's default of five results per spectrum, any FASTA
   that holds ``P38159`` or ``Q96E39`` (records 1,313 and 2,548 of the
   committed file) makes Comet report one peptide twice at scan 11483 of
   ``K562_3``, and the Limelight converter v2.8.1 stops ("Got more than one
   entry ... for the same scan to the same reported peptide"). That is
   Phase 14's open finding E5 (:ref:`status-p14-signed`), which the old test input
   avoided by chance. Three workflow tests convert five-result runs
   (``RealLimelightConversionTest``, ``RealLimelightCompatibleRerunTest``,
   ``RealIdentifiersTest.theEarlierRunIsStillConverted``); the
   application's Limelight tests use the same input. The ways through the
   orchestrator named: one result per spectrum in the tests that convert; a
   cut that leaves the two proteins out; settling E5 in the product. **The
   third is a question of what the product should do, and E5 is recorded as
   "either the specification or the program changes": put it to the owner
   plainly before ruling** -- a user who searches a human proteome with
   Comet's defaults and converts for Limelight will meet this refusal. A
   cut chosen to avoid the two proteins hides the defect again; if it is
   used, a test must hold the refusal in view.
2. **SETTLED 2026-11-26 by tier 1: the cut stands, for tests that prove
   files, records and pinned counts, and never for a claim about a rate**,
   which needs the whole committed FASTA; the helper says so, the page's
   warning is replaced by the ruling in the unit that finishes 5a
   (``handoffs/PHASE-16-BRIEF.rst``, *5a's cut stands, on conditions*). The
   question as it stood: it holds identified proteins only, which
   is the over-filtering the fixture's acceptance check exists to catch.
   Tier 2 accepted it for adapter tests, which pin counts and claim nothing
   about error rates. Rule on it, and on what the page
   ``docs/developer/test_fixtures.rst`` must say of it.
3. **Read** ``0b18c18``: unit 3b repaired the determinism grader's tie key in
   ``scripts/matrix/determinism.py`` (``P16-10``). It is reported stricter
   than before, but it changes a check tier 1 signed off in Phase 15.
4. **This file's Phase 15 residue list** (:ref:`status-p15-signed`) still
   shows as open the items units 3, 3b, 4 and 4c fixed, and its line on
   ``KeyboardOnlyNavigationUiTest`` was a prediction that does not occur.
   Correct it when the fixes are checked at sign-off, not before.
5. **Place two things in a unit:** the Limelight XML's ``conversion_program
   arguments`` attribute still carries absolute paths (in no residue list);
   and nobody has shown the ``tests`` control red when its sandbox lacks the
   ``fixtures/`` copy.
6. **For a person, at unit 15:** after 4c's fix the keyboard focus rests on
   a Tool Manager row's state label, which shows no focus ring.
7. ``D-020``'s documentation duty is undischarged:
   ``docs/developer/test_fixtures.rst`` still says the warning is put to
   tier 1. It is placed in units 5d, 5e and 12.

If the session that reads this is not the one that wrote it
-----------------------------------------------------------

Run these, from the repository root, before believing anything above::

    git status --short
    git log --oneline origin/main..HEAD
    git log --oneline -15
    ps -eo pid,etime,args | grep -E 'mvn|verify-all|build\.sh|dev-verify' | grep -v grep
    ls _build/p16-orch/INJECTION-IN-PROGRESS.txt _build/p16u*/INJECTION-IN-PROGRESS.txt
    git worktree list

then read the head of ``handoffs/PHASE-16-handoff.rst`` and the unit table
of ``handoffs/PHASE-16-worklog.rst``.

The expected answer is: a clean tree, nothing ahead of ``origin/main``,
nothing running, no marker file. If so, nothing is owed to the phase until
the owner resumes it. If there are uncommitted changes or a marker, someone
worked after this was written: follow ``ONBOARDING.rst`` -- restore a named
injection, leave everything else in place, and find out what it was before
going on.

In every case: **tell the owner, in plain words, what you found, and do not
resume until the owner says to.** The homework above may be done while the
phase is paused; dispatching may not.

How to resume when the owner says so
------------------------------------

Dispatch **one** fresh phase orchestrator, as a background general-purpose
agent, with a short message that points at ``handoffs/PHASE-16-BRIEF.rst``
and tells it that the sections *Resume*, *For any later orchestrator* and
*Tier 1's rulings -- 2026-11-26* are addressed to it. The brief is the whole of its instructions. The
message repeats only what has gone wrong before:

* the build economy, passed verbatim to every unit agent;
* one unit agent at a time;
* never end its turn while its own agent or check is running; a foreground
  command is moved to the background after about three minutes;
* it alone may push, and only branches named ``phase16/...``; never
  ``main``; the credential is never printed or stored;
* it does not edit ``STATUS.rst``, ``DECISIONS.rst``, ``phases/``,
  ``ONBOARDING.rst``, ``CLAUDE.md`` or the brief, answers no ``D-`` item,
  names no copyright holder, fabricates no UX finding, weakens no gate;
* explicit pathspecs, and the commit trailer the session requires;
* what you found in the tree, exactly;
* your ruling on item 2 above, which you have also written into the brief
  (item 1, E5, is already there). Its first job is **unit 4d**, the
  repeated-row repair (:ref:`p16b-e5-ruling`); then the second half of
  unit 5a.

Then record the resume here and in the change log, run the documentation
build, commit, and push ``main``.

What the resume depends on that is not in git
---------------------------------------------

All of it is on this machine's disk under ignored directories and should
survive a restart; check that it did.

* ``tools/`` and ``.venv`` -- the toolchain (``. tools/env.sh``).
* ``_build/m2repo`` -- Maven's repository; the phase's checks run offline.
* ``scratch/fixture-ci/`` -- the one test fixture since unit 5d: the two
  K562 mzML files, made by ``scripts/fixtures/fetch-fixture.sh`` and
  refetched by checksum if lost (``D-006``). Every test reads it, and the
  committed FASTA, ``fixtures/``.
* ``scratch/fixture/`` -- the whole proteome (``UP000005640``) and an older
  copy of the same two mzML files. Since unit 5e nothing reads it except
  ``fixture-fasta.sh verify --source``, which proves the committed FASTA can
  be rebuilt from the proteome; the ``proteome`` control refuses any other
  reader. Its mzML files are unused. (``DECISIONS.rst``'s ``D-006`` table
  names the proteome as the decision first made; the owner's amendment of
  2026-11-12, recorded beneath it, replaced it with the committed FASTA.)
* ``scratch/phase05/artefacts``, ``scratch/phase06/artefacts``,
  ``scratch/percolator/3.09``, ``scratch/scientific-path``,
  ``scratch/limelight-upload-spike/artefacts`` -- as the Phase 14 and 15
  handoffs list them.
* **Pushing** uses a credential the session's environment supplies to git;
  no credential is stored in the repository or its configuration. If a
  fresh session cannot push, say so to the owner; do not look for one.
  ``gh`` is not installed. The repository is public, so a runner run's
  status can be read from ``api.github.com`` without a credential.
* One stale ``git worktree`` entry points into a temporary directory of an
  old session (``windows-percolator-verification``, marked prunable). It is
  harmless; leave it unless it is in the way.

What tier 1 owes when the phase reports finished
------------------------------------------------

Read the diffs. Run ``scripts/build.sh`` and ``scripts/verify-all-gates.sh``
once, detached, watching for the first failure. Make your own injections
into production code. Re-read every runner run the phase relies on, from
GitHub and not from the work log. Grade each of the nine gate items in
``phases/PHASE-16-release.rst``. The expected grade is PARTIAL, because the
items below are not an agent's to complete.

What only the owner can do, and has been told
---------------------------------------------

* The six UX-validation activities (``AC-UX-01``..``06``), with real
  participants. The phase prepares the materials.
* A person's install on a real Mac and a real Windows machine.
* The licence audit's sign-off (``AC-REL-03``), once it is compiled.
* Connecting the repository to a Read the Docs project.
* Marking the PIT check(s) as required in GitHub's branch protection for
  ``main`` (the owner's answer of 2026-11-30). The phase writes the exact
  steps in ``docs/developer/``.
* ``D-009``: **answered 2026-11-27** -- Michael Riffle and the University of
  Washington. The headers change in Phase 16's licence-audit unit.
* ``D-011`` option D: set aside by the owner on 2026-12-08 (*"Intel Mac
  version probably isn't going to happen"*); option A stands.

**The owner has given no instruction about what follows Phase 16's
sign-off.** Ask; do not assume a release.

Where we are
============

Phase 00 ran and was signed off **PARTIAL** on 2026-08-29. The scientific path
is proven end to end, the toolchain is installed and packaging works, and the
upstream facts were re-verified live -- one of them changed *during* the phase.
The residue is small and precisely named (see :ref:`status-p00`).

On 2026-08-29 the owner then took the two decisions Phase 00 had costed and
left open, and both change what later phases build. **``D-002`` option C:** the
product installs Percolator from the portable ``noxml`` archives, so Phase 05
never writes the NSIS or ``xar``/cpio payload extractors -- the most fragile
code the installer was going to contain is now unwritten rather than written.
**``D-008``, second half:** managed tool binaries are downloaded from upstream
by pinned URL and SHA-256, never redistributed. Specification revision 7 and
``phases/PHASE-05-tool-registry.rst`` carry the consequences.

**Phase 01 ran and was signed off ``PARTIAL`` on 2026-08-29** (see
:ref:`status-p01`). Eight work units, each signed off by the phase orchestrator
after it re-ran the checks itself. Five of six gate items pass on the main
orchestrator's own re-run; item 6's "on a pull request" half is unmet because
there is no remote, exactly as the owner directed before the phase started.

What the project now has that it did not: a twelve-module Maven build that a
clean clone takes from nothing to green with one command, the full GPLv3
``LICENSE``, a Sphinx tree that fails on a broken cross-reference, ArchUnit
layering rules, JaCoCo and PIT gates at the specification's own thresholds, a
traceability report that fails the documentation build, three CI pipelines, an
SBOM and a dependency scanner with a working canary. **Every one of those gates
has been seen to fail on a deliberate defect**, most of them injected by the
main orchestrator rather than by the phase.

What exists
-----------

.. list-table::
   :header-rows: 1
   :widths: 30 14 56

   * - Artefact
     - State
     - Notes
   * - ``specification.rst``
     - Revision 12
     - Revision 12 (2026-10-04) makes Comet 2026.03.0 the default
       (``D-010``). Revision 11 is the file's own header as of 2026-09-17; this row said
       revision 9 until then. Revision 9 records ``D-003`` (three managed
       Percolator versions,
       ``R-PERC-12``); revision 8 recorded ``D-005`` (drive PDV through a
       generated mzTab, ``R-PDV-02``..``R-PDV-05``, ``AC-VIS-04``/``05``);
       revision 7 acted on the ``noxml`` discovery. Passes
       ``sphinx-build -n -W``.
   * - ``ONBOARDING.rst``
     - Complete
     - Read-first document for any orchestrating agent.
   * - ``phases/`` (00-16)
     - Complete
     - Scope, deliverables and exit gate per phase. 00 and 01 signed off
       PARTIAL, 05 re-scoped by ``D-002`` option C.
   * - ``DECISIONS.rst``
     - 0 open, 8 decided, 2 partial/provisional
     - ``D-001``, ``D-002`` (including option C), ``D-004`` and ``D-008``
       (all three parts), ``D-003``, ``D-005``, ``D-007`` and ``D-010``
       (Comet 2026.03.0 is the default, 2026-10-04) decided;
       ``D-009`` provisional and ``D-006`` partly decided. **No ``D-`` item is
       open.**
   * - ``handoffs/``
     - Phase 00 present
     - ``PHASE-00-worklog.rst`` (10 units, each with a sign-off entry) and
       ``PHASE-00-handoff.rst``.
   * - ``docs/feasibility/``
     - 10 documents
     - The phase's evidence. Builds clean under ``sphinx-build -n -W``
       (13 HTML pages) via ``scripts/feasibility/check-docs.sh``.
   * - ``scripts/feasibility/``
     - Re-runnable
     - Every claim above is reproducible from these scripts; the main
       orchestrator re-ran them at sign-off rather than reading the reports.
   * - ``tools/``
     - Installed, gitignored
     - Liberica JDK 25.0.4.1+1, Maven 3.9.16, OpenJFX Monocle 21.0.2, plus an
       X11 and font stack. Provenance (URL, SHA-256, licence) is recorded in
       the committed ``docs/feasibility/toolchain.rst``; rebuild with
       ``scripts/feasibility/install-toolchain.sh``.
   * - Product code
     - Skeleton only
     - Twelve Maven modules matching the specification's package structure,
       61 Java files, 54 tests. The only real logic is ``BuildIdentity`` and
       two headless JavaFX probes -- deliberately, so the coverage, mutation
       and architecture gates measure something rather than an empty reactor.
       Nine of twelve modules hold only ``package-info.java``; the build
       prints them as ``inert`` rather than letting an unevaluated rule read
       as a passing one.
   * - ``scripts/`` (product)
     - Re-runnable
     - ``build.sh`` (11 stages, the one documented command),
       ``verify-all-gates.sh`` (10 controls, 176 graded checks) and five gate
       harnesses. ``verify-all-gates.sh`` belongs in the nightly pipeline:
       it exists because a gate that is never run stopped working during
       this very phase.

Phase board
===========

.. list-table::
   :header-rows: 1
   :widths: 8 40 16 36

   * - Phase
     - Title
     - Status
     - Gate evidence
   * - 00
     - Feasibility, legal and upstream verification
     - PARTIAL
     - Signed off 2026-08-29. 9 of 10 gate items PASS on the main
       orchestrator's own re-run. **Item 8's contradiction is resolved
       (2026-09-17)**: the wording was amended on the owner's ruling and the
       grading code now follows it, so the item rests on the 2026-09-02
       Windows observations plus its documented-blocking-reason branch rather
       than on an unsatisfiable clause. Promoting the phase to PASSED is a
       sign-off action -- it needs all ten items re-run -- and has not been
       taken. See :ref:`status-p00` and
       :ref:`status-p00-item8-contradiction`.
   * - 01
     - Repository, build and quality skeleton
     - PARTIAL
     - Signed off 2026-08-29. Items 1-5 PASS on the main orchestrator's own
       re-run and its own defect injections; item 6 is half met -- no remote
       exists, so no pipeline has run on a pull request. See
       :ref:`status-p01`.
   * - 02
     - Application shell and navigation
     - PASSED
     - Signed off 2026-08-31. All five items PASS on the main orchestrator's
       own re-run and its own defect injections; item 2 only after the
       identifier-pinning repair sign-off required. See :ref:`status-p02`.
   * - 03
     - Process service
     - PARTIAL
     - Signed off 2026-09-01. **All six gate items PASS on the main
       orchestrator's own re-run and its own defect injections**, none of them
       the phase's negative controls. PARTIAL, not PASSED, because gate item 2
       carries no platform qualifier and descendant termination has never
       executed on Windows or macOS. See :ref:`status-p03`.
   * - 04
     - Hashing and provenance core
     - PARTIAL
     - Signed off 2026-09-02. **All seven gate items PASS on the main
       orchestrator's own re-run and its own seven defect injections**, none of
       them the phase's negative controls; item 6 only after a returned rework
       that closed a third blind spot in the secret corpus
       (:ref:`status-p04-occurrence`). PARTIAL, not PASSED, because gate items
       3, 4 and 5 rest on Windows branches that have never executed anywhere.
       See :ref:`status-p04`. *Historically: paused by the owner on 2026-08-31,
       part-built, to stop two phases sharing one tree.* Units **1-8 signed off** on the orchestrator's own
       injections; units **9 and 10 LANDED BUT NOT SIGNED OFF** -- committed
       green, but their diffs were not read, their gates not re-run and nothing
       injected into them, which the phase stated plainly rather than letting
       them read as done; units **11-13 not started**. Gate items 1-5 met on
       POSIX with evidence; item 6 partial (unit 11 missing); item 7 met for
       hashing and redaction but unverified module-wide. Resumes with a fresh
       orchestrator **after Phase 03 completes**, from
       ``handoffs/PHASE-04-handoff.rst`` (823 lines) and
       ``PHASE-04-worklog.rst`` (1060 lines). **Every headline number was taken
       from a tree another phase was changing and must be re-taken from a quiet
       one.** Expected grade on resumption is **PARTIAL**, not PASSED
       (:ref:`status-platform-divergence`).
   * - 05
     - Tool registry and installer
     - PARTIAL
     - **Signed off PARTIAL 2026-10-01** (:ref:`status-p05-signed`): items 1-8
       met, item 9 (macOS Gatekeeper acceptance) not met. *This row read
       "stopped, unsigned" until 2026-10-04; the history below predates the
       sign-off.* Comet 2026.03.0 is added to its manifest by the intake
       work package (:ref:`status-comet-2603`).
       **Stopped 2026-09-18 by owner instruction, mid-unit-12**
       (:ref:`status-p05-stopped-again`). Units 8, 9, 10, 13 and 11 accepted by
       the phase orchestrator -- three after rework -- and the inherited
       cancel-mid-download defect reproduced and fixed. **Unit 12 unfinished**;
       its 640-line draft is preserved at tag ``phase05-unit12-unfinished``,
       off ``main``, unread and unrun. **Tier 1 verified none of units 8-13 and
       never re-ran the gate**, so nothing here is signed off. Expected grade
       when someone does: PARTIAL, on gate item 9.
       *Restarted 2026-09-17* with a third fresh phase orchestrator briefed by
       ``handoffs/PHASE-05-RESUMPTION-BRIEF.rst`` (:ref:`status-p05-resumed`).
       Units 1-7 signed off; units 8, 9, 10, 13, 11, 12 remain, serially in
       that order. Expected grade is still PARTIAL: gate item 9 is macOS-only.
       *Originally dispatched 2026-09-02* -- the first phase to reach the
       network, the owner having approved that access -- and **stopped after
       unit 7 on 2026-09-03** by owner instruction
       (:ref:`status-p05-stopped`). Dependencies 01, 03 and 04 are all signed
       off and no decision blocks it.
   * - 06
     - Comet parameter model
     - PASSED
     - **Signed off 2026-10-02** on tier 1's full exit-gate run
       (:ref:`status-p06-signed`), for Comet 2026.02.2. Extended to 2026.03.0
       by the intake work package (:ref:`status-comet-2603`), which tier 1
       signs off separately; the grade above stands for what was gated.
   * - 06+
     - Comet 2026.03.0 intake (amends 05 and 06)
     - PARTIAL
     - **Signed off 2026-10-05** at ``fab1165`` on tier 1's full run (build
       11/11, gates 13/13) and three injections of its own
       (:ref:`status-comet-2603-signed`). Items 2-8 met; item 1 partial --
       upstream has no Intel macOS Comet (``D-011``).
   * - 07
     - Comet parameter editor UI
     - PASSED
     - **Signed off 2026-10-06** at ``cce00b9`` on tier 1's full run (build
       11/11, gates 14/14 including the new ``paramui``, 84 controls) and
       three injections of its own (:ref:`status-p07-signed`).
   * - 08
     - Workflow engine and Comet adapter
     - PARTIAL
     - **Signed off 2026-10-07** at ``796bac6``: build 11/11, gates 15/15
       (new ``workflow``, 110 controls), three tier-1 injections
       (:ref:`status-p08-signed`). PARTIAL on platform alone: items 1, 2 and 7
       have run only on Linux/POSIX.
   * - 09
     - Percolator adapter and version capabilities
     - PARTIAL
     - **Signed off 2026-10-08** at ``6bc3d98``: build 11/11, gates 16/16 (new
       ``percolator``, 94 controls), three tier-1 injections
       (:ref:`status-p09-signed`). PARTIAL: Linux only, and item 9's export
       half waits for Phase 10.
   * - 10
     - Results model and UI
     - PARTIAL
     - **Signed off 2026-10-10** at ``8f424d0``: build 11/11, gates 17/17 (new
       ``results``, 100 controls), three tier-1 injections
       (:ref:`status-p10-signed`). PARTIAL on platform alone.
   * - 11
     - PDV integration
     - PARTIAL
     - **Signed off 2026-10-11** at ``2770967``: build 11/11, gates 18/18 (new
       ``pdv``, 107 controls; ``pipeline`` after a citation-link repair),
       three tier-1 injections (:ref:`status-p11-signed`). PARTIAL on
       platform alone.
   * - 12
     - Limelight conversion and upload
     - PARTIAL
     - **Signed off 2026-10-13** at ``3d6723a``: build 11/11, gates 19/19 (new
       ``limelight``, 130 controls), three tier-1 injections
       (:ref:`status-p12-signed`). PARTIAL on platform.
   * - 13
     - Provenance UI and reports
     - PARTIAL
     - **Signed off 2026-10-17** at ``0a289a3``: build 11/11, gates 20/20 (new
       ``provenanceui``, 96 controls), three tier-1 injections
       (:ref:`status-p13-signed`). PARTIAL on platform. Then **paused by the
       owner**.
   * - 14
     - GUI automation and packaged end-to-end harness
     - PARTIAL
     - **Signed off 2026-10-25** at ``df3d3ce``: build 11/11, gates 21/21 (new
       ``e2e``, 50 controls), three tier-1 injections
       (:ref:`status-p14-signed`). PARTIAL on platform. Then **paused by the
       owner**.
   * - 15
     - Version matrix, performance and hardening
     - PARTIAL
     - **Signed off 2026-11-07** at ``9c35e46`` plus a tier-1 repair: build
       11/11, gates 24/24 (new ``hardening``, ``manifest``, ``flakiness``),
       matrix GREEN on Linux, four tier-1 injections (:ref:`status-p15-signed`).
       PARTIAL on the performance runner and platform. Then **paused by the
       owner**.
   * - 16
     - Documentation and release qualification
     - PARTIAL
     - **Signed off 2026-12-07** at ``58af1caf``: build 11/11, gates 27/27
       (new ``notices``), two tier-1 injections, release run 17's
       artefacts downloaded and verified (:ref:`status-p16-signed`).
       Items 8 and 9 met, 5 met as a decision; 1, 2, 4 and 7 PARTIAL; 3
       and 6 NOT MET (the owner's). The remaining work is the owner's.
       Earlier: dispatched 2026-11-12 (``handoffs/PHASE-16-BRIEF.rst``). Nine gate
       items: the phase document's seven, plus the CI fixture (8) and the
       Thermo RAW fixture (9), both added by the owner that day. Expected
       grade PARTIAL: six UX activities, the licence audit's sign-off,
       ``D-009`` and a person's clean-machine run are not an agent's to
       complete. Paused by the owner 2026-11-12 after unit 2 of 16, at
       ``0659194``, and **resumed by the owner the same day** with a second
       orchestrator. No gate item met yet. ``D-020`` decided (A) the same
       day; nothing is held back. **2026-11-13:** units 1, 2, 3, 3b, 4 and
       4c accepted by tier 2; a pause ordered to take effect after 5a.
       **2026-11-26: RESUMED by the owner**; a third orchestrator
       dispatched, first job unit 4d. **2026-11-27:** 4d, 5a's second half,
       4e and 5b accepted by tier 2; a fourth orchestrator dispatched, first
       job 4f; the owner's questions answered; 4f and 4g accepted; a fifth
       orchestrator dispatched, first job 5c. **2026-11-28:** 5c and 5d (bar
       task 4) accepted; the owner ruled on task 4's threshold; a sixth
       orchestrator dispatched. **2026-11-14: PAUSED after unit 5a**,
       at ``df568b0``. 5a is PARTIAL
       (tools and Comet-parameter tests moved to a cut of the committed
       FASTA; workflow and application tests not, pending tier 1's ruling
       on Phase 14's E5 -- **E5 ruled by the owner 2026-11-26**, unit 4d
       added, :ref:`p16b-e5-ruling`); 5b to 5e and 6 to 16 not started; no gate item
       met (:ref:`status-p16-pickup`).

Status values are ``NOT STARTED``, ``IN PROGRESS``, ``PARTIAL`` (with the
residue named), ``BLOCKED`` (with the decision or dependency named), or
``PASSED`` (with the date and the evidence the orchestrator verified).


.. _status-p00:

Phase 00 sign-off (2026-08-29)
==============================

:Outcome: **PARTIAL**
:Signed off by: Main orchestrator, by re-running every gate item itself
:Phase records: ``handoffs/PHASE-00-worklog.rst``, ``handoffs/PHASE-00-handoff.rst``

The phase orchestrator reported PARTIAL. The main orchestrator re-ran all ten
items rather than accepting that report; the table below records what the
re-run actually printed.

.. list-table:: Gate items, as re-run at sign-off
   :header-rows: 1
   :widths: 5 13 82

   * - #
     - Result
     - What was run, and what it printed

   * - 1
     - PASS
     - ``.venv/bin/python scripts/feasibility/verify_upstream_facts.py
       --refresh`` -> ``CHANGED=1, CONFIRMED=17, UNVERIFIED=4``. The four
       unverified rows are artefact rows, covered by items 6-9. The one
       ``CHANGED`` row is CasanovoGUI's licence -- the script detecting a real
       drift, which is it working. Four differences from the specification are
       listed and are now recorded in specification revision 5.

   * - 2
     - PASS
     - ``bash scripts/feasibility/run_scientific_path.sh`` -> exit 0, and the
       output was checked rather than the exit code: a 12 797 113-byte
       Limelight XML with 3897 ``<psm>`` and 2985 ``<reported_peptide>``
       elements. The main orchestrator validated it with its **own**
       ``javax.xml.validation`` program (``warnings=0 errors=0 fatals=0,
       VERDICT: VALID``) and proved that validator falsifiable: a truncated
       copy gives ``fatals=1`` and a copy with one bogus attribute gives
       ``cvc-complex-type.3.2.2 ... 'bogusAttr' is not allowed``.

   * - 3
     - PASS
     - Same run, stage 11. Percolator 3.09 produced 3898-line PSM, 2986-line
       peptide and 12-line weights files, and ``find ... -name '*.xml' | wc
       -l`` -> ``0``. Its ``--help`` carries no XML flag at all.

   * - 4
     - PASS
     - ``env -i PATH=/usr/bin:/bin HOME=/tmp
       _build/jpackage-spike/dest/ToolchainProbe/bin/ToolchainProbe`` ->
       ``java.version = 25.0.4.1``, ``self contained = true``, ``javafx
       modules = all present``, ``PROBE RESULT = PASS`` with no JDK on PATH.

   * - 5
     - PASS
     - ``bash scripts/feasibility/javafx-smoke.sh`` -> 7/7 stages. TestFX
       4.0.18 works headless. Two stages are deliberate negative controls and
       both failed as required, so the harness is falsifiable rather than
       merely green.

   * - 6
     - PASS
     - ``sed -n '44,84p' docs/feasibility/percolator-artefacts.rst`` -> a
       per-platform table giving artefact, container, extraction-without-admin
       and host requirement. Linux and macOS cells say "Verified here"; the
       Windows cell says "Not established" in both columns.

   * - 7
     - PASS
     - ``python3 scripts/feasibility/enumerate_percolator_releases.py`` ->
       ``latest compatible = 3.7.1 (rel-3-07-01)`` under both a strict and an
       optimistic rule. Because that script reads a cache by default, the main
       orchestrator additionally queried the GitHub API directly at sign-off
       and confirmed the inputs live.

   * - 8
     - PASS -- second branch only
     - ``bash scripts/feasibility/windows-artefact.sh`` -> the NSIS payload
       extracts with no elevation, yielding a PE32+ x86-64 ``percolator.exe``
       importing 92 ``xercesc_3_1`` symbols plus both XSDs. **The binary was
       not executed on Windows, and no Windows runner exists here.** The gate
       item's second branch requires the blocking reason to be documented and
       the manifest not to claim the capability: both hold. The manifest value
       is ``xml_capability: unverified-on-windows`` and a grep of every
       committed document for *verified*, *confirmed*, *proven* or *tested*
       near a Windows XML claim returns nothing. New finding: both NSIS
       installers request ``requireAdministrator``, so extraction -- not
       installation -- is the only admin-free route.

   * - 9
     - PASS
     - ``extract_deb.py``, ``extract_pkg.py`` and the NSIS extractor were each
       run by the main orchestrator into a fresh directory. Each yielded its
       platform's binary plus ``percolator_in.xsd`` and
       ``percolator_out.xsd``. The freshly extracted Linux binary was then run
       (``-X`` -> 200 ``<psm>`` elements, exit 0). The NSIS extractor is
       cross-checked: its ``percolator.exe`` is byte-identical to the copy
       taken from the portable ZIP by unrelated code. Only the Linux binary
       was executed.

   * - 10
     - PASS
     - ``handoffs/PHASE-00-handoff.rst`` carries a written, evidenced
       recommendation for ``D-001`` and confirms ``D-002``'s outcome from
       recomputed data while escalating evidence that contradicts its stated
       rationale. Its ``D-001`` evidence was overtaken during sign-off -- see
       below.

Why PARTIAL rather than PASSED
------------------------------

#. **The Windows binary has never been executed, anywhere.** Gate item 8's
   first branch is unmet. This is honest inference, not a verified fact, and
   the manifest says so.
#. **No macOS execution.** The ``.pkg`` payload was extracted and inspected;
   Rosetta 2 (``D-004``) is untested because there is no Mac here.
#. **The ``noxml`` finding is recorded but not acted on.** Acting on it
   re-scopes Phase 05 and is ``D-002`` option C -- an owner decision.

What the main orchestrator caught that the phase did not
--------------------------------------------------------

**``Noble-Lab/CasanovoGUI`` published GPL-3.0 at 2026-08-29T01:56:35Z, while
Phase 00 was running.** The work unit checked before that commit and correctly
recorded ``license = null``; the sign-off re-check about an hour later found
the licence present, verified three ways (repository API, licence API blob sha
``f288702d...``, and the commit list). Both observations were right when made.
This is precisely the drift the phase exists to catch, and it is the reason
sign-off re-runs checks instead of reading reports. ``D-001`` is rewritten
accordingly.

.. _status-p01:

Phase 01 sign-off (2026-08-29)
==============================

:Outcome: **PARTIAL**
:Signed off by: Main orchestrator, by re-running every gate item itself
:Phase records: ``handoffs/PHASE-01-worklog.rst``, ``handoffs/PHASE-01-handoff.rst``

The phase orchestrator reported PARTIAL. The main orchestrator re-ran all six
items rather than accepting that report, and **injected its own defects rather
than re-running the phase's negative controls** -- a harness that only fails on
the defect its author chose proves less than one that fails on a defect it has
never seen. The table records what the re-run actually printed.

.. list-table:: Gate items, as re-run at sign-off
   :header-rows: 1
   :widths: 5 13 82

   * - #
     - Result
     - What was run, and what it printed

   * - 1
     - PASS
     - ``git clone /workspace`` into a scratch directory -- verified to contain
       **no** ``tools/`` and **no** ``.venv`` -- then ``bash scripts/build.sh``:
       ``11/11 stages OK in 151 seconds. BUILD OK``, ``6 report file(s):
       tests=54 failures=0 errors=0 skipped=0``. It bootstrapped its own JDK,
       Maven and font stack under its own ``tools/``. ``~/.m2`` did not exist
       before and does not exist after. This also independently disproves any
       missing-source worry from the ``.gitignore`` trap below: a clone that
       builds cannot be missing files.

   * - 2
     - PASS
     - ``bash scripts/ci/docs-build.sh`` -> ``PASSED``, two strict builds.
       Falsified with my own defect: appending
       ``:ref:`a-label-the-main-orchestrator-invented-that-does-not-exist``` to
       ``docs/installation.rst`` gives exit 1, ``WARNING: undefined label``,
       ``warnings treated as errors``; restoring the file returns it to
       ``PASSED``.

   * - 3
     - PASS
     - My own violation -- a ``javafx.beans.property.SimpleStringProperty``
       field in ``org.cometgui.domain`` -- produced ``Architecture Violation
       ... was violated (3 times)`` naming the field, the constructor, the
       method and the line, and quoting the specification rationale in the rule
       text. Deleting it returns ``Tests run: 13, Failures: 0``. I then
       attacked the rule's own weak point: removing ``cometgui-app`` from the
       archtests dependencies left **the layering rules passing 8/8 while
       checking nothing**, and ``ClassImportCensusTest`` failed with *"no
       classes were imported from org.cometgui.app; that module is missing from
       the archtests class path and its rules check nothing"*. The vacuous pass
       is defended, and the defence works.

   * - 4
     - PASS
     - My own untested branchy class in ``org.cometgui.domain.build`` ->
       ``Rule violated for bundle cometgui-domain: lines covered ratio is 0.61,
       but expected minimum is 0.90``, and PIT fell to a mutation score of 5.
       Thresholds were checked against the specification rather than assumed:
       ``0.90`` line / ``0.85`` branch core, ``0.80`` line view-model,
       ``mutationThreshold 80``, and ``failWhenNoMutations`` left at its
       default -- none weakened. On a clean tree ``bash
       scripts/verify-test-gates.sh`` exits 0 with every control PASS,
       including two that check the harness itself refuses to grade a control
       whose defect never reached the sandbox.

   * - 5
     - PASS
     - Three defects of my own, each caught with its own diagnostic code:
       removing ``AC-DOC-02``'s evidence entirely -> ``[MAP-MISSING-ID]``;
       pointing it at a JUnit class that does not exist ->
       ``[TEST-MISSING]``; removing ``R-DOC-05`` from Phase 01's
       ``:Delivers:`` -> ``[R-UNOWNED] R-DOC-05: no implementing phase``. Each
       also fails the **documentation build**, which is what ``R-DOC-03``
       actually requires: ``sphinx.errors.ExtensionError: traceability: the
       traceability report is not complete``. ``bash
       scripts/ci/traceability.sh --self-test`` exits 0 over 8 injected
       defects and 48 unit tests.

   * - 6
     - **PARTIAL -- second half only**
     - ``bash scripts/ci/run-pipeline-locally.sh`` -> ``42 step(s) across 3
       workflow(s); 37 executed on this machine; 0 unexpected``, exit 0, and it
       prints its own limitation: ``Still unmet: 'on a pull request'. No remote
       exists (D-008)``. ``git remote -v`` is empty; none was created. Stub
       steps exit **70** naming their owning phase, so a later pipeline cannot
       read as green while doing nothing. I confirmed the checker parses the
       workflow files rather than a hardcoded list by adding a step naming a
       script that does not exist: ``check-workflows: FAILED ... names
       scripts/ci/this-script-does-not-exist.sh, which does not exist``.
       **GitHub has never executed these files, and cannot until ``D-008``
       says where CometGUI is published.**

Also verified at sign-off, beyond the gate
-------------------------------------------

* **The ``LICENSE`` is the real thing.** 674 lines, 35 149 bytes, sha256
  ``3972dc9744f6...``, and ``diff`` against the canonical
  ``https://www.gnu.org/licenses/gpl-3.0.txt`` reports **no differences**. The
  byte count also matches CasanovoGUI's own ``LICENSE`` blob. ``D-001``'s first
  obligation is met exactly, with no paraphrase.
* **The dependency scanner gives a real answer.** Its canary -- a known
  vulnerable ``log4j-core 2.14.1`` sent with every batch -- came back with 7
  advisories, so the endpoint demonstrably can find a vulnerability when there
  is one. A scanner that reports "no vulnerabilities" because it is broken is
  the failure mode, and it is defended.
* **The SBOM describes the real project**: 26 purls, XML and JSON agreeing,
  every build plugin carrying an exact pinned version.
* **The PIT target list covers every package the specification names as
  critical logic** -- q-value filters, command builders, capability rules,
  checksum and provenance code, stage invalidation -- not merely the packages
  that have code today.

What the main orchestrator caught that the phase did not
--------------------------------------------------------

**Handoff surprise 6 is wrong.** It states that "a JavaFX layering violation in
the domain does not even compile in this build", concluding the ArchUnit rule is
a second line of defence. It is not: ``javafx.scene.control.Label`` -- the very
class the handoff names -- compiles cleanly in ``cometgui-domain`` (``mvn
compile`` exit 0), because the Liberica Full JDK carries JavaFX in the JDK
itself. My ``SimpleStringProperty`` injection compiled too, and ArchUnit is what
caught both. The rule is the **first** line of defence and is genuinely
load-bearing. Left uncorrected, this would have told a later phase that the rule
is hard to exercise, which is the opposite of true.

Why PARTIAL rather than PASSED
------------------------------

One reason only: **no pipeline has ever run on a pull request, because there is
no git remote.** Everything else in the gate passes. This is the same blocker
that held Phase 00's item 8 open.

*Resolved the next day.* ``D-008`` was decided on 2026-08-30 and the remote
exists. This sign-off stands as recorded -- the item was genuinely unmet when
it was signed -- but it is now closable by running the pipeline on a pull
request, with no further decision needed.

What the phase found in its own work, and reported
---------------------------------------------------

Recorded because it is the behaviour this structure depends on. The phase
orchestrator discovered that **its own integration commit** (``f71ceb4``) broke
the traceability self-test: the self-test's sandbox copied ``scripts/ci`` and
``scripts/traceability`` but not ``scripts/``, so once ``AC-TST-02..04`` pointed
at ``scripts/verify-test-gates.sh`` the harness exited 4 -- and **nothing in the
build ran the self-test, so gate item 5's falsifiability silently stopped being
demonstrable while every other check stayed green.** It reported this rather
than quietly repairing it. I confirmed the repair (``_COPY_TREES`` now copies
``scripts`` whole) and that ``--self-test`` exits 0 today. The lesson is
generalised in ``scripts/verify-all-gates.sh``, which belongs in the nightly
pipeline: *a gate that is never run stops working without anyone noticing.*

Two other traps worth carrying forward: ``.gitignore``'s unanchored ``tools/``
also matched ``org/cometgui/tools/`` and silently dropped eight source files
from ``git add`` (now ``/tools/``); and **Spotless cannot check licence headers
on ``package-info.java`` at all** -- 53 files, 87% of the tree -- so Checkstyle
carries that obligation and ``mvn spotless:apply`` will not add a header to a
new ``package-info.java``.

.. _status-residue-01:

Phase 00 item 8 and Phase 01 item 6 -- preparation signed off (2026-08-30)
==========================================================================

:Outcome: **PREPARED, NEITHER ITEM CLOSED**
:Signed off by: Main orchestrator, session 03, by re-running the work itself
   and injecting its own defects
:Phase records: ``handoffs/PHASE-00-01-residue-worklog.rst``,
   ``handoffs/PHASE-00-01-residue-handoff.rst``
:Branch: ``windows-percolator-verification``, 13 commits, based on ``82609f0``

Both items were held open only by the absence of a remote. A remote exists, but
**this session has no push credential** -- no ``gh``, no token, no SSH key, no
credential helper; ``git push`` fails with ``could not read Username``. So the
work was prepared and verified locally and **neither gate item is closed**.
Closing them needs the owner to push and GitHub to execute something.

What is now true: the harness exists, is falsifiable, and refuses to report a
pass it has not earned. What is still not true: no Windows binary has been
executed, and GitHub has run no workflow in this repository at all -- the
Actions API reported ``total_count = 0`` on 2026-08-30.

.. list-table:: What the main orchestrator ran at sign-off
   :header-rows: 1
   :widths: 30 70

   * - Check
     - What was run, and what it printed

   * - The harness cannot go green while doing nothing
     - **My own defect, not one its author chose.** This project's recurring
       trap is a tool that exits 0 having done nothing, so I forced the Windows
       branch and replaced every Percolator launch with a process that exits 0,
       prints nothing and writes nothing, leaving download and extraction
       genuinely working. Verdict ``INCONCLUSIVE``, exit 2 -- never ``PASS``.
       The discriminating step reasoned correctly: *"the diagnostic is absent,
       but so is the 'Percolator version' banner in the 0 bytes captured. There
       is no positive proof the binary started, so the absence establishes
       nothing."* That is the dangerous false positive in this checklist --
       reading a missing ``XML_SUPPORT was off`` as proof of capability -- and
       it is closed.

   * - The workflow gate discovers files rather than listing names
     - I added a workflow the gate had never seen, carrying two defects of my
       own. It reported ``5 workflow file(s) discovered`` and failed both:
       ``uses 'actions/checkout@v5', which is not OWNER/REPO pinned to a full
       40-character commit SHA`` and ``names scripts/ci/mo-not-a-real-script.sh,
       which does not exist``. Removing my file returned ``PASSED`` with ``4
       workflow file(s) discovered``. It also refused my YAML flow-collection
       syntax rather than guessing at it.

   * - The path-traversal finding is real, and the fix generalises
     - Five traversal cases of my own -- none in the author's table -- all
       contained: two-space ``..``, dot-space-dot, a lowercase ``nul`` device,
       a space-dot-space shadow, and a plain four-level climb. Against the old
       extractor I confirmed the escape was genuine: its filter matched only
       exact ``".."``, so ``.. `` passed through, and Win32 strips the trailing
       space. The case that matters most here is ``percolator.exe `` resolving
       to ``percolator.exe`` -- silently replacing the very file whose SHA-256
       the checklist pins.

   * - One PIN generator, not two that can drift
     - ``windows-artefact.sh`` and the Windows driver both call
       ``make_synthetic_pin.py``. Generated twice: byte-identical, 32 466 bytes,
       sha256 ``6643ede4...``, matching the value pinned in both files.

   * - The aggregate gates still hold
     - ``bash scripts/build.sh`` -> ``11/11 stages OK in 88 seconds. BUILD OK``.
       ``bash scripts/verify-all-gates.sh`` -> ``9 control(s) passed, 0 failed,
       in 302 seconds``, ``Every gate was seen to reject its defect and accept
       the clean tree.`` ``run-pipeline-locally.sh`` -> ``45 step(s) across 4
       workflow(s); 37 executed on this machine; 0 unexpected``.

   * - Nothing was weakened to make this pass
     - ``docs/feasibility/windows-artefact.rst`` still carries
       ``xml_capability: unverified-on-windows``, still carries the sentence
       "The binary was not executed on Windows." (4 occurrences), and its
       central warning is unchanged. Its edits move in the honest direction:
       the claim that the extractor "runs on Windows unchanged" is **removed**
       and replaced with "it has still never been executed on Windows".
       ``run-pipeline-locally.sh`` still prints ``Still unmet: 'on a pull
       request'`` rather than quietly claiming item 6.

Gate item 8 amended, and strictly strengthened
-----------------------------------------------

Phase 00's work unit escalated ``E1``: gate item 8's own test, "``-X``
present", is satisfied by the ``noxml`` build it is meant to exclude -- both
twins accept ``-X`` and both write a ``percolator_out`` XML, executed on Linux
and reproduced on 2026-08-30. A gate an excluded build passes is not a gate.
Two further problems: an *absent* diagnostic proves nothing when the binary may
never have started, and ``D-002`` option C means the item interrogated an
artefact the product no longer ships.

The item now requires the binary to be **observed to start** (its own version
banner, not an exit code), requires ``--xml-in`` **not** to answer ``Compiler
flag XML_SUPPORT was off``, and requires the same observations of the portable
``noxml`` binary the product actually installs. **Every original requirement is
retained and each addition narrows what may count as a pass**; the
blocking-reason branch is untouched, and remains the branch the item rests on.

``E2`` is closed as an escalation -- the owner went further than it recommended
when taking ``D-002`` option C. One half of it survives as work, is cheap, and
is recorded below.

What the owner must do, and what nobody can yet know
-----------------------------------------------------

The push sequence is in :ref:`status-next-action`. Until a runner executes it,
these stay unknown: whether ``percolator.exe`` starts on Windows at all, its
real ``--help`` text, whether ``-X`` writes XML there, and whether ``--xml-in``
prints the diagnostic. Never answerable by this job at all: standard
(non-administrator) users, consumer Windows 10/11, Windows on ARM, and macOS.

A red Windows job is not automatically a defect. The driver exits 0 for PASS,
1 for a NEGATIVE finding about the binary, 2 for INCONCLUSIVE and 3 for a
harness failure, and the transcript names the value it observed in every case.

.. _status-p02:

Phase 02 sign-off (2026-08-31)
==============================

:Outcome: **PASSED**
:Signed off by: Main orchestrator, session 03, by re-running every gate item
   itself and injecting defects the phase had never seen
:Phase records: ``handoffs/PHASE-02-worklog.rst`` (twelve units),
   ``handoffs/PHASE-02-handoff.rst``

The phase orchestrator reported ``PASSED`` over eleven work units. The main
orchestrator re-ran all five gate items rather than accepting that report, and
**injected its own defects rather than re-running the phase's negative
controls**. Four items held. The fifth exposed a real gap, which was repaired
as a twelfth unit and then re-verified here; that gap is the most useful thing
this phase produced and is recorded in full below.

.. list-table:: Gate items, as re-run at sign-off
   :header-rows: 1
   :widths: 5 10 85

   * - #
     - Result
     - The defect I injected, and what it printed

   * - 1
     - PASS
     - Made the arrow keys **skip** the Percolator section while leaving the
       mouse untouched -- a section genuinely unreachable by keyboard, which is
       the half of this item most likely to rot.
       ``everySectionIsReachableByKeyboardAlone`` failed on **both** drivers:
       ``#section-percolator showing, with percolator chosen ==> expected:
       <true> but was: <false>``. An earlier injection of mine --
       ``setFocusTraversable(false)`` -- correctly did **not** fail, because
       JavaFX honours an explicit ``requestFocus()`` regardless; that was my
       error, not a hole.

   * - 2
     - PASS
     - **after repair.** See :ref:`status-p02-identifier-gap`. As first delivered this
       item passed while proving less than it appeared to.

   * - 3
     - PASS
     - JavaFX as a **method-body local only** -- no field, no parameter, no
       return type -- in ``org.cometgui.domain.log.LogMessage``. It compiled
       (``mvn compile`` exit 0), confirming again that the Liberica Full JDK
       carries JavaFX and **ArchUnit is the only defence**. ArchUnit failed
       naming both call sites and their line numbers, and quoting the
       specification rationale in the rule text.

   * - 4
     - PASS
     - Added a real, visible ``Button`` to the header with a stable id and no
       accessible name: ``1 of 92 controls have none: Button with id
       #mo-unnamed-button under #shell-header``. The count moved 91 -> 92, so
       the enumeration is dynamic and catches **additions** rather than
       checking a fixed list.

   * - 5
     - PASS
     - The best of them. I retained every discarded message in a side list, so
       ``size()`` and ``discardedCount()`` stayed **exactly correct** -- a
       count-only test passes this defect. It failed on **retained heap**:
       ``retained heap grew by 222050704 bytes across 1000000 appends, which is
       over the documented bound of 33554432 bytes``. The gate measures memory,
       which is what the item actually requires.

.. _status-p02-identifier-gap:

What sign-off caught that the phase did not
--------------------------------------------

**The stable identifiers were not pinned, and the whole build went green while
one changed.** I renamed a section's identifier in *production* code --
``UiIds.sectionPane`` returning ``section-results-pane`` instead of
``section-results`` for ``RESULTS`` alone, a valid, stable, non-null id -- and
observed: ``SectionNavigationUiTest`` 4/0, ``KeyboardOnlyNavigationUiTest``
4/0, ``UiIdsTest`` 5/0, and ``bash scripts/build.sh`` -> ``11/11 stages OK.
BUILD OK``.

Two causes, both present. The GUI tests computed their expected identifier by
calling ``UiIds.sectionPane(section)`` -- **the same helper the production code
calls** -- so the assertion was self-referential and could not fail. And
``UiIdsTest`` pinned literal strings only as a *sample*: two of the ten
sections, neither of them ``RESULTS``.

This matters because Phase 02 delivers ``R-TEST-04``, whose entire content is
that identifiers are **stable**. A self-consistent test proves the control
exists and that navigation works; it proves nothing about stability, which is
precisely what Phase 07 and the Phase 14 GUI suite will depend on. Gate item 2
*as literally worded* passed, so this was returned as a repair unit rather than
a rejection.

**The repair** (unit 12) pins all 119 identifiers as hand-typed literals in a
new ``StableIdentifierPinTest``, with every derived form spelled out in full
rather than composed. ``git show --numstat`` is ``9/0``, ``688/0``, ``10/0`` --
**zero deleted lines**, so nothing was removed to accommodate it, and
``assertEquals(UiIds.`` appears **0** times, so the helper never sits on the
expected side.

**Re-verified with my own injections, not the phase's.** A derived form nobody
had tested -- the description suffix ``-description`` -> ``-desc`` -- failed
naming ``R-TEST-04`` and the phases that depend on it. More important, the
structural claim: I added a **new** enum constant ``MO_DIAGNOSTICS`` to
``SectionId`` and it failed with *"SECTION_PANE pins no identifier for:
MO_DIAGNOSTICS. A pinning table a new constant can bypass rebuilds the hole
this class exists to close."* The hole cannot be silently reopened one section
later.

The general lesson, which is why this is recorded at length: **an assertion
whose expected value is computed by the code under test cannot fail.** It
survived a phase of unit sign-offs -- including the phase orchestrator's own,
which were otherwise rigorous -- because everything it touched was green. It
took an injection into production code to find. This is the second such
finding in this project after Phase 01's vacuous ArchUnit pass, and the pattern
is the same: a check that has never been seen to go red is not yet a check.

``D-001`` and ``D-009``, verified independently
------------------------------------------------

* **The derivation records are truthful.** ``AtlantaFxThemes`` and
  ``ConsolePane`` each name their upstream file and commit
  ``480b3013e7f8fb51a2b8c58681043821e3e7f865``, which matches the actual
  ``HEAD`` of the CasanovoGUI clone.
* **The header configuration is extended, never relaxed.**
  ``checkstyle-derived.xml`` is a strict **superset** of ``checkstyle.xml`` --
  no module dropped, one ``Regexp`` module added to require the per-file
  derivation record -- and ``scripts/build.sh`` proves the ordinary and derived
  file sets are exhaustive and disjoint over every ``.java`` file on disk.
* **The collective attribution is correct, and I checked the fact it rests
  on.** Of the 83 Java files in the upstream tree, **none** carries a copyright
  notice, so there was no per-file notice to drop.
* **``D-009``'s placeholder is intact.** Every file reads ``Copyright (C) 2026
  The CometGUI authors.`` The only other copyright line in the tree is
  ``Copyright (C) the CasanovoGUI authors.`` in the four derived files, which
  is the attribution ``D-001`` requires rather than a substitution.

Residue carried forward
------------------------

Small, named, and none of it blocking.

* **The ``Settings`` section: owner assigned 2026-08-31, content deliberately
  left empty.** See :ref:`status-settings-decision`.
* ``UiIdsTest.noTwoIdentifiersCollide`` asserts a floor of 80 against a real
  surface of 119, and its ``allIdentifiers()`` walks ``displayOrder()`` rather
  than ``values()``. The new pin test covers the surface, so this is hardening,
  not a hole.
* ``consoleSeverityFilter`` derives from ``MessageSeverity.name()``, so
  renaming a **domain** enum renames a UI identifier. Now pinned, so it fails
  loudly instead of drifting.
* **Where the shared ``BoundedMessageLog`` lives** once the process service
  writes to the log the UI reads. Phase 02 deliberately did not decide this;
  Phase 03 inherits it.

.. _status-session-04:

Session 04 (2026-08-31): the checkout moved, and GitHub ran something at last
=============================================================================

Three things happened before any phase work, and all three are evidence rather
than housekeeping.

**1. The checkout moved off ``/workspace`` and the toolchain was stranded.**
``tools/env.sh`` had baked in ``/workspace/tools/...`` at install time, so
``mvn`` reported only ``The JAVA_HOME environment variable is not defined
correctly`` and nothing else. The virtualenv was broken the same way: 22
console scripts carried ``#!/workspace/.venv/bin/python3``, ``sphinx-build``
among them, which is the binary ``scripts/ci/docs-build.sh`` invokes by
absolute path -- so the documentation gate could not have run either.

The part worth carrying forward is **why nothing caught it**:
``scripts/build.sh`` re-bootstraps the toolchain only when ``tools/env.sh`` is
**missing**, never when it is merely **wrong**. A stale generated file is
therefore indistinguishable from a healthy one to every script that depends on
it. The generator now emits an ``env.sh`` that keeps the pinned directory names
but resolves the path to them at source time from the file's own location;
verified by generating it, copying it elsewhere and sourcing it there, where
``JAVA_HOME`` followed the file instead of staying behind. ``ONBOARDING.rst``
no longer asserts a fixed working directory, because that claim is exactly what
went stale.

**2. Both refs are pushed, and the token has ``workflow`` scope.** This session
is the first of four to hold a GitHub credential. ``main`` was pushed at
``e97d863`` -- deliberately as an explicit SHA rather than the branch tip, since
two phase orchestrators were committing to the same tree at the time -- and
``windows-percolator-verification`` was pushed and created. **The
``workflow``-scope warning recorded for session 03 did not materialise**: the
branch carries four files under ``.github/workflows/`` and the push was
accepted. Note that a ``git push --dry-run`` would NOT have proved this, since
that rejection is served by the remote only once the pack is actually sent.

**3. GitHub has now executed a workflow -- one -- and it failed by design.**
The Actions API had reported ``total_count = 0`` on 2026-08-30. It now reports
**1**: the ``nightly`` workflow, ``schedule`` event, head ``9115b1c`` on
``main``, 2026-08-31T09:21:27Z, conclusion **failure**. The failure is the
designed one and was confirmed from the runner's own log rather than inferred::

    NOT IMPLEMENTED -- nightly-version-matrix.sh
    This CI step is a deliberate stub installed by PHASE-01.
      owned by    PHASE-15
    ##[error]Process completed with exit code 70.

What that run proves, and it is not nothing: **the project-local toolchain
strategy works on a real GitHub runner.** ``scripts/ci/toolchain.sh``,
``fontstack.sh`` and ``python-env.sh`` all succeeded there -- a project-local
JDK, Maven, font stack and virtualenv provisioned on a machine nobody
configured, with no ``setup-java``. Every previous statement about those
scripts was a local one.

What it does **not** prove: Phase 01 item 6 needs the four workflows to run
**on a pull request**, and a scheduled nightly is not that. Phase 00 item 8
needs ``windows-percolator.yml``, which triggers only on ``pull_request``
(``workflow_dispatch`` is declared but GitHub offers the button only for a file
already on the default branch). **Both items still need the pull request to be
opened**, which is the one action this session was asked to stop short of.

.. _status-nightly-masking:

A new finding: the nightly's real step never runs on a real runner
------------------------------------------------------------------

.. note::

   **Fixed 2026-10-01 by tier 1, on the owner's instruction.** ``nightly.yml``
   now runs one job per check: a "real checks" job (provisioning, then the
   link check) and one job per stub, so no stub can skip anything. The run as
   a whole stays red until Phase 15 replaces the stubs -- the honest state; no
   step may be allowed to fail. Locally: link check ``PASSED -- 24 external
   link(s) resolved``; ``check-workflows`` 23 damaged copies rejected; every
   nightly step classified as expected by ``run-pipeline-locally.sh``.
   **Confirmed on GitHub**, run 36942251154 at ``51d8db1``: "real checks"
   job green, its log reading ``nightly-linkcheck.sh: PASSED -- 24 external
   link(s) resolved, none broken`` -- the link check's first execution on a
   runner. Every stub job, and the Windows RAW job (its first execution
   anywhere), failed with ``exit code 70`` naming PHASE-15, as designed.
   **Owner's decision, 2026-10-01:** leave the scheduled nightly as it is --
   red, with a daily failure email, until Phase 15 replaces the stubs. Do not
   pause the schedule or split the stubs out to make it green.

``nightly.yml`` runs its steps in one job, in order, and GitHub aborts a job at
the first failing step. The order is four Phase-15 stubs (version matrix, large
dataset, determinism, performance), then a Phase-15 GUI stub, then
**Documentation link check** -- ``scripts/ci/nightly-linkcheck.sh``, which is
**a real step**, and which the file's own header calls out as one of only two
real steps it has. The first stub exits 70 at step 6, so the link check at step
11 is reported ``skipped`` and **has never executed and will not execute until
Phase 15 replaces the stubs above it.**

``scripts/ci/run-pipeline-locally.sh`` cannot see this, and that is the
instructive part: it runs each step **independently** and grades it against its
own classification, so it correctly reports the link check green while the real
runner never reaches it. The local harness is not wrong; it models a different
execution semantics than the thing it stands in for. This is the same family as
the two findings above it -- a check that is never *reached* is as inert as a
check that is never *red* -- and it was invisible until a real runner ran.

**Not fixed here, deliberately.** ``.github/workflows/nightly.yml`` is modified
on ``windows-percolator-verification``, which is now pushed and awaiting a pull
request; fixing it on ``main`` as well would produce a conflict on merge and fix
it twice. It belongs with Phase 01's residue, whoever lands it.

.. _status-one-phase-at-a-time:

Owner's decision, 2026-08-31: phases run one at a time
-------------------------------------------------------

**The owner ruled that once Phases 03 and 04 finish, only one phase runs at a
time.** Those two were allowed to complete concurrently; nothing after them
overlaps. ``ONBOARDING.rst`` and ``phases/index.rst`` are amended -- the tier-1
permission to run two orchestrators on disjoint files is withdrawn, and the
ordering notes now describe independence for *sequencing* only.

The evidence for it came from this very session, and the third item is the
argument. The first two are hazards with cheap workarounds
(:ref:`status-concurrent-maven`); the third is not fixable by briefing:

**Both live phases independently built a secret-redaction rule set.** Phase 03
wrote ``SecretNames`` and ``SecretValues`` in ``cometgui-process``; Phase 04
wrote ``SecretRedactor`` and ``SecretRegistry`` in ``cometgui-provenance``.
Those modules are **siblings** -- each depends on ``cometgui-domain``, neither
on the other -- so neither could *use* the other's implementation. The two
keyword lists diverged by one entry: Phase 03's carried ``signature`` and Phase
04's did not, so a value named ``...signature...`` would have been redacted in
the process log and **not** in the provenance record. Phase 04 confirmed the gap
was real -- ``REQUEST_SIGNATURE`` matched nothing in its twelve keywords. That is
the silent, security-relevant drift ``R-SEC-03`` exists to prevent, and two rule
sets falsify Phase 04's own gate wording, "driven by **one** rule set".

.. note::

   **Two corrections to this entry, both recorded because the first draft was
   unfair to Phase 03.**

   *One keyword, not two.* This entry first claimed the lists differed by
   ``signature`` **and** ``limelightkey``. Wrong: Phase 03's
   ``BUILT_IN_KEYWORDS`` holds thirteen entries and ``limelightkey`` appears
   only in a Javadoc example at ``SecretNames.java:145`` illustrating that
   caller-added names are normalised. The error came from grepping quoted
   strings out of a whole file, Javadoc included -- the same class of mistake
   this project keeps cataloguing, a measurement that did not measure what it
   claimed to. ``limelightkey`` was added to the merged set anyway, on tier 1's
   Phase 12 reasoning rather than Phase 03's.

   *Phase 03 saw it, and said so.* This entry first said neither orchestrator
   could see the other's work and that neither report was wrong "and neither
   could have been". Phase 03 could and did: it named its class
   ``ProcessRedactor`` rather than ``SecretRedactor`` **deliberately**, recorded
   that ``org.cometgui.provenance.redaction.SecretRedactor`` already existed and
   that ``cometgui-process`` depends on ``cometgui-domain`` alone so it could not
   use it, predicted the import collision a future workflow engine would hit
   holding both at once, and wrote that "merging the two -- most plausibly by
   moving the shared rules into ``cometgui-domain`` -- is an architectural
   decision, and it belongs to whoever owns both phases." That is the correct
   escalation and it names the exact resolution tier 1 then issued.

   **What actually failed was the escalation PATH, not the analysis.** The
   finding reached tier 1 as a Javadoc comment in a source file rather than as a
   message, so it was found by reading the working tree and could as easily have
   been missed. The rule that follows: **a cross-phase architectural finding is
   escalated upward as a report, not left as a comment in the code that
   contains it.** The one-at-a-time rule still stands -- serial phases would have
   made the second implementation unnecessary rather than merely well-labelled --
   but it stands on the cost of the duplication, not on any claim that the
   phases were blind to it.

**The general lesson: file-level disjointness is not design-level
disjointness.** Two agents can respect every path boundary and still build the
same thing twice, and no briefing about paths can prevent it, because neither
party can see that it is duplicating anything. If two phases look
parallelisable, that is a prompt to look for a shared abstraction between them,
not a licence to overlap them.

**The resolution, directed by tier 1 while both phases were still live:** the
shared rule set moves to ``cometgui-domain``, the only module both siblings
depend on. Phase 04 owns the move, because it owns the rule set and its tests
are far deeper -- a PEM private-key block rule, registry ordering pinned by
test, a seeded secret corpus, and short-carrier coverage added after a
length-conditioned leak got through. Phase 03 keeps ``ProcessRedactor``, whose
two insights are process-specific and must survive: redacting each argv element
**before** ``ToolCommand.displayString()`` escapes it (escaping turns a ``"``
inside a token into ``\"``, so a literal post-escape search misses it and the
secret prints in full), and returning the argument **by reference** when the
registry is empty so a 500 MB flood pays nothing for a feature no tool in the
workflow uses. The merged keyword list must be the considered **union**; a
rejection of ``signature`` or ``limelightkey`` must be argued in the worklog,
not made by omission.

**Landed 2026-08-31** at ``b0e7122``, in ``org.cometgui.domain.secrets``, and
verified by tier 1 rather than accepted on report: the package exists, the merged
list is fourteen keywords, and ``cometgui-domain`` moved from 152 mutations
across five packages to 204 across six, with the new package contributing
exactly the 52 that ``org.cometgui.provenance.redaction`` contributed before the
move -- so the suite followed the code rather than quietly ceasing to measure it.
One divergence survived the merge and was caught on inspection: the two classes
disagree on the marker string (``[REDACTED]`` against ``***REDACTED***``), which
would have printed one string in the console log and another in the provenance
record for the same secret. Phase 03 was directed to resolve it to a single
constant asserted by a test.

.. _status-concurrent-maven:

Running two phase orchestrators concurrently: one real hazard, and it was mine
------------------------------------------------------------------------------

Phases 03 and 04 ran concurrently on disjoint paths, which the ordering notes
permit. The file-level separation held. **Maven did not**, and the cause was the
dispatch, not the phases.

``scripts/build.sh`` line 217 runs ``mvn -B -Dmaven.repo.local=_build/m2repo
clean verify`` **at the repository root, in the working tree** -- and the
briefing for *both* orchestrators told each to run ``bash scripts/build.sh``
before writing code, on the strength of Phase 02's handoff advice. Two root
``clean verify`` runs at once means one deletes ``target/`` under the other
mid-build, and the error names the victim's own code rather than the collision.

Three things follow for any future session that runs phases in parallel:

#. **Do not tell two concurrent orchestrators to run ``scripts/build.sh``.**
   Have the second use ``mvn -o -pl <module> -am`` instead, or serialise the two
   opening builds explicitly. ``build.sh`` is written as the one documented
   command for a *single* worker in a *quiet* tree.
#. **``_build/m2repo`` is shared** by both phases and by the gate harnesses, so
   concurrent Maven writes there are a hazard even when the modules are
   disjoint. A ``flock`` around Maven invocations is the cheap fix, and Phase 04
   adopted one **in its own agents' command lines only**. *Corrected 2026-09-02:*
   nothing under ``scripts/`` has ever taken a lock -- ``build.sh`` runs
   ``mvn clean verify`` at the repository root unprotected -- so a reader of
   this paragraph would have concluded that builds here are serialised when they
   are not. Four collisions across three sessions say otherwise. The lock lands
   in ``build.sh`` with a control proving it serialises; see
   :ref:`status-lock-absent`.
#. **The gate harnesses are not the hazard.**
   ``verify-quality-gates.sh``, ``verify-test-gates.sh`` and
   ``verify-shell-gates.sh`` each declare "WHERE IT WORKS. Never in the working
   tree." and each extracts ``git archive HEAD`` into a sandbox under ``_build/``
   and builds the copy. None of them can remove a ``target/`` in the working
   tree. This was checked rather than assumed, because a phase orchestrator had
   attributed a collision to the baseline run; the baseline ran 17:27:37 to
   17:39:34 with zero failures and its result stands.

A shared-gate trap the same pair surfaced
------------------------------------------

``config/spotbugs/exclude.xml`` excludes ``NP_NULL_PARAM_DEREF``,
``NP_NULL_PARAM_DEREF_NONVIRTUAL`` and ``NP_NONNULL_PARAM_VIOLATION`` -- but
**not** ``NP_NULL_PARAM_DEREF_ALL_TARGETS_DANGEROUS``. So any *instance* method
calling ``Objects.requireNonNull(arg, "name")``, together with the test proving
it rejects null, fails ``mvn verify``. That shape is everywhere in this codebase.

**The standing idiom is to fix it in test code**, with a helper that launders the
null through a method SpotBugs cannot see through (``deliberateNull()``), and
**not** to add the detector to the exclusion file. Phase 04 met this first,
refused the exclusion on the grounds that it would weaken a shared gate to make
its own code pass, and reported the decision rather than asking; tier 1 endorsed
it and made it binding on Phase 03 so the tree carries one convention.

.. _status-injection-must-land:

A sixth shape: the defect stopped working, not the assertion
-------------------------------------------------------------

Phase 04's unit 5 found the most useful harness lesson of the session, and it
applies to every falsifiability claim this project makes.

Two agents wrote their injection script to ``inject.py`` in the **same shared
scratchpad directory**. Two of unit 5's injections then executed the other
agent's script, changed nothing, and the test suite went green -- so the honest
report was *"I injected the defect and the tests still passed"*. That sentence is
**indistinguishable from "the gate is weak"** unless the edit is proven to have
landed. It was caught only because two defects that had previously *failed*
suddenly passed, which is the one signature that cannot be explained away.

This is the family's sixth shape and the first where the thing that quietly
stopped working was the **defect** rather than the **assertion**:

#. a rule that evaluates nothing (Phase 01);
#. an expected value computed by the code under test (Phase 02);
#. a property proved through a seam production need not use (Phase 04 unit 1);
#. an assertion too coarse to see a partial failure (Phase 04 unit 3);
#. an input set too narrow to see it (Phase 04 unit 3, again);
#. **an injection that never landed** (Phase 04 unit 5).

**The rule, now standing for every tier including tier 1.** An injection is
evidence only if the edited file is confirmed to have changed:

* assert the anchor text occurs **exactly once** before writing. Several classes
  here match a naive replace in more than one place, or in a **Javadoc example**
  rather than in code -- and a Javadoc-only hit changes no behaviour, so it
  produces a false "the gate is weak" verdict;
* print a marker and ``grep`` it back out of the target file before running
  anything;
* restore from a per-injection backup and verify with ``sha256sum -c``, not by
  eye and not by ``git diff`` alone;
* use a **per-agent scratchpad subdirectory**. Sibling subagents share one
  scratchpad root, so unique paths are not optional. The main orchestrator's own
  injection plan survived this only by having an unusual filename, which is luck
  rather than method;
* if a defect that previously failed suddenly passes, suspect the injection
  before suspecting the gate.

.. _status-class-census-gap:

A seventh shape, and a gap in the gate harness that lets it through
--------------------------------------------------------------------

The main orchestrator hypothesised that a coverage figure taken from a moving
tree could err **high** as well as low, because a class whose test does not
compile is often absent from the report altogether -- and an absent class does
not drag an average down, it leaves the sample. Phase 04 built the check and it
found a live instance **on the first run**::

    compiled classes (excluding package-info and inner): 37
    classes in jacoco.xml:                               36
    COMPILED BUT ABSENT FROM JACOCO:
      org.cometgui.provenance.manifest.ManifestReader

``ManifestReader`` was compiled and carrying **79 NO_COVERAGE mutations** while
the build reported *"All coverage checks have been met"*. The statement was true
of the sample and false of the code.

**Why this is the worst of the seven shapes, specifically for sign-off.** Every
earlier shape produced a check that *could not fail*. This one produces a **real
measurement over an incomplete population**. Re-running the gate -- which is what
a sign-off does -- reproduces the same clean figure, so it cannot be caught by
verification at all. Only auditing that the sample was **whole** catches it.

*The exclusion did not persist.* Checked at tier 1 rather than assumed: no
``ManifestReader`` entry in any ``pom.xml``, no exclusion in
``cometgui-provenance/pom.xml``, and both the class and its test present. It was
transient mid-flight scoping, not a gate weakened to make something pass.

**The harness gap, and the ruling.** ``scripts/build.sh`` already fails a
*module* that compiles real classes and produces no ``jacoco.xml``; that check
exists and works. It does **not** check the per-*class* case, which is the one
that bites when a single test is excluded or fails to compile. The two failure
modes are one line apart in the same stage and only one is covered.

#. **The check** belongs in ``scripts/build.sh``'s gates stage, beside the
   module-level check it completes, so it protects every build.
#. **A control proving it bites** belongs in ``scripts/verify-test-gates.sh``.
   Adding the check without a falsification control would repeat the Phase 01
   mistake this project was founded on.

**Owner and moment: tier 1, after Phases 03 and 04 land and before Phase 05 is
dispatched.** Not the phase that found it -- ``scripts/`` is shared and the tree
was still moving. Phase 04 hands over its fifteen-line census verbatim, with the
invocation and the output above, so the replacement is built from a script that
has actually caught something.

.. _status-platform-divergence:

Platform divergence, in two tiers -- and the grading rule it settles
---------------------------------------------------------------------

Asked to name every place its code takes a different path on a platform that has
never executed it, Phase 04 returned **five** rather than the three tier 1 had
identified, and sorted them into two tiers. The sorting is the useful part:
collapsing them would overstate the residue as much as omitting them would
understate it.

**The grading rule these establish**, and it applies to every remaining phase:

* *"We could not run this code on that platform"* is a **testing gap**. It does
  not cap a grade. Phase 02 passed in this Linux-only environment on exactly
  that basis -- its gate items had no platform-divergent path.
* *"There is **different code** on that platform and it has never run"* is
  **unverified behaviour**, and it does cap a grade.

**Tier A -- the divergent branch IS executed here, by a faithful stand-in.**
Not unexecuted code, and therefore not residue.

* *The hash cache's attribute source.* ``FileFingerprint.of`` asks whether the
  file system publishes the ``unix`` view; without it ``fileKey`` and ``ctime``
  are null, ``tamperEvident()`` is false, and the cache stores nothing. That
  branch runs here through a **zip file system**, and the stand-in was measured
  rather than assumed. Confirmed independently at tier 1::

      default FS views = [owner, dos, basic, posix, user, unix]  fileKey = (dev=33,ino=...)
      zipfs FS views   = [zip, basic]                            fileKey = null

  So the Windows-*shaped* algorithm is exercised and mutation-tested. What
  remains unverified is that Windows is the case it stands for.
* *Directory fsync*, exercised by substituting a ``Durability`` that throws. The
  Windows question is sharper than "does it work": opening a directory channel
  and **silently succeeding without forcing anything** has identical observable
  behaviour to failing, and the opposite durability guarantee.

**Tier B -- never executed in any form. This is the residue that caps the
grade.**

* **``ATOMIC_MOVE`` under contention, and this is the one that matters.** Gate
  item 5 is proved by a concurrent reader observing only whole documents, and
  that proof is POSIX-only. On Windows a rename over a file another process
  holds open can fail with ``AccessDeniedException`` -- and the Provenance UI of
  Phase 13, a virus scanner and a sync client are all exactly such processes.
  **If Windows cannot replace an open file the repair is a retry policy or a
  different finalisation strategy: a design change, not a test.** Routed into
  ``phases/PHASE-13-provenance-ui.rst`` so the viewer is not built first and
  discovered second.
* *Absolute-path validation.* ``Path.isAbsolute()`` is false for ``/var/...`` on
  Windows, so records valid here are rejected there. This is the actual reason
  behind the twenty ``@DisabledOnOs(WINDOWS)`` tests, and the repair is a second
  pinned document with Windows paths -- never a relaxation of the rule.
* *``Path.toRealPath()`` as the cache key*, which on Windows also folds case and
  8.3 short names.

**What was deliberately kept off the list**, which is as much a judgement as
what went on it: line endings, number formatting, digests, redaction, and JSON
and RST generation all run identical code everywhere, with locale-sensitive
paths pinned under Turkish, German and Thai-digit locales. Those are testing
gaps at worst, and admitting them would dilute the document.

.. _status-hash-cache-windows:

The hash cache is deliberately inert on Windows
------------------------------------------------

Phase 04 unit 5 keys the input-hash cache on a **fifth** attribute beyond
``R-PROV-02``'s four: the POSIX inode change time ``unix:ctime``. That is a
strengthening -- strictly more invalidation, never less -- and it is what makes
gate item 3's same-size, same-mtime, same-inode mutation **detected** rather than
merely survived, because user space cannot forge ``ctime``.

The consequence, which is a real product behaviour and not an implementation
detail: **on Windows neither file identity nor ``ctime`` is available, so the
cache stores nothing at all.** The design caches nothing rather than caching
something it cannot validate, which is the phase document's "if in doubt,
rehash" implemented literally, and it is the right call for a correctness
mechanism.

**For the owner and for Phase 15.** Every run therefore rehashes every input on
one of the three tier-1 platforms. For a multi-gigabyte mzML that is a
measurable cost, and it is the kind of thing a performance phase should meet as
a documented decision rather than as a surprise. It also compounds the standing
risk that no Windows binary in this project has ever been executed
(:ref:`status-session-04`), so the behaviour is currently reasoned rather than
observed.

Baseline gate run
-----------------

``bash scripts/verify-all-gates.sh`` at the start of the session, after the
toolchain repair: **10 controls passed, 0 failed, 718 seconds (11m58s)**, with
176 graded checks -- license 5, workflows 9, docs 1, traceability 8, sbom 8,
depscan 16, pipeline 24, quality 42, shell 30, tests 33. "Every gate was seen to
reject its defect and accept the clean tree." That is also the strongest
evidence the relocation repair is complete: the whole Maven, headless-JavaFX and
Sphinx stack runs at the new path.

.. _status-settings-decision:

The ``Settings`` section: owner assigned, content deliberately empty
====================================================================

Tier 1 owed a decision here before Phase 07, and the answer turned out to be a
scope *reduction* rather than the content list the question implied.

**What the specification actually says.** One sentence, at
``specification.rst`` line 1185: "Tool Manager and application Settings **may**
be secondary navigation or dialogs." That is permissive, not a requirement, and
it names no content. Searching the whole specification for anything required to
be user-configurable returns **one** hit -- ``AC-LL-05``, "the Limelight q
cutoff is separately configurable and defaults to 0.01" -- and that control
belongs to the Limelight and Results surfaces, not to an application-level
preferences pane. There is no required preference for the tool install root, the
cache or application-data directory, a proxy, a theme, or update checking; none
of those appears in the specification at all.

**The decision.**

#. **Phase 07 owns the ``Settings`` section**, as the next phase that builds UI
   and the deadline this question carried.
#. **Its default outcome is REMOVAL from navigation, not invention.** Phase 02
   built it honestly as an empty pane that says it is empty, pinned by a test.
   If, by Phase 07, no phase has produced an application-level, run-independent
   preference, Phase 07 removes the section rather than shipping a permanently
   empty one.
#. **An item may enter Settings only if it cites an ``R-`` rule or ``AC-``
   criterion requiring it to be configurable.** Today none does. This is the
   guard that keeps the section from becoming a junk drawer of invented
   preferences, which is the failure mode a nav section with no specified
   content invites.
#. **No second preferences mechanism.** If a later phase does earn a preference,
   it adds a group to this section; it does not build its own store.

**Why not simply fill it.** Inventing preferences would be an agent adding
unspecified product scope, which this project forbids -- the specification is
the authority on *what* to build, and disagreement is resolved by a recorded
amendment, never by a silent divergence. Two candidates were considered and
both were rejected on inspection: ``R-CMT-05``'s "configured limit derived from
the thread setting and available cores" is derived from a Comet parameter and
the host, not from a user preference; and ``R-PROC-03``'s "documented retention
policy" is documented, not configurable, and Phase 02 already implemented it as
a constant.

**For the owner.** If CometGUI *should* have a real Settings surface, that is a
specification amendment (revision 11) rather than something an agent may decide,
and it should be raised before Phase 07 rather than after. This entry records
the deliberate emptiness so that a later reader does not mistake it for an
oversight and quietly fill it.

.. _status-p03:

Phase 03 sign-off (2026-09-01)
==============================

:Outcome: **PARTIAL**
:Signed off by: Main orchestrator, session 04, by re-running every gate item
   itself and injecting six defects the phase had never tried
:Phase records: ``handoffs/PHASE-03-worklog.rst`` (8 units, 29 commits),
   ``handoffs/PHASE-03-handoff.rst``

The phase orchestrator reported eight signed-off units and recommended
``PARTIAL``. The main orchestrator re-ran all six gate items rather than
accepting that report, and **injected its own defects rather than re-running the
phase's negative controls**. All six held.

.. list-table:: Gate items, as re-run at sign-off
   :header-rows: 1
   :widths: 5 8 87

   * - #
     - Result
     - The defect I injected, and what it printed

   * - 1
     - PASS
     - Drifted **one hand-typed scenario phrase** away from the specification's
       wording -- ``stdout/stderr interleaving`` to ``stdout and stderr
       interleaving`` -- leaving all eleven entries present, which the phase's
       own control (renaming a covering *method*) would not have caught. Two
       assertions failed independently, and the one that matters read
       ``specification.rst`` **from disk** and quoted the section back: *"these
       phrases are not in the specification's own list any more, so the map has
       drifted from the requirement it implements."*

   * - 2
     - PASS
     - **The opposite half of the phase's own control.** The phase emptied the
       descendant snapshot, which leaves the *child* alive. I deleted
       ``ordered.add(root)`` from ``ProcessTree.terminationOrder`` so
       descendants die and the **parent** survives. ``the parent (pid 1514001)
       was still alive 60s after the cancellation; isAlive() is true``. The test
       asserts both halves and names which process survived.

   * - 3
     - PASS
     - Made the log writer withhold the **last** line from disk while every
       in-memory counter stayed exactly correct -- a tail truncation, where the
       phase's control corrupted an interior ordinal. Heap growth was
       4 852 904 bytes against a 33 554 432 bound, so the *bounded heap* claim
       passed while the *complete log* claim failed on its own assertion:
       ``the file is a whole log: header first, footer last``. The three claims
       really are separable, as the test's own comment promises.

   * - 4
     - PASS
     - Unicode-normalised every argv element to **NFD** inside
       ``ProcessService`` -- invisible in a rendered diff, and distinct from the
       phase's encoding-environment control. ``expected: <... prot?ines ...> but
       was: <... prote?ines ...>``, the ``é`` decomposed. The assertion notes it
       compares *"the values the operating system actually delivered rather than
       the ones this test hoped for"*.

   * - 5
     - PASS
     - Used ``Runtime.getRuntime().exec(...)`` in ``cometgui-install`` rather
       than the phase's ``new ProcessBuilder``, exercising the rule's
       ``orShould`` clause that its own control never touched.
       ``Method <org.cometgui.install.MoRuntimeExecProbe.run()> calls method
       <java.lang.Runtime.exec([Ljava.lang.String;)>``.

   * - 6
     - PASS
     - A fixed sleep expressed as ``java.util.concurrent.TimeUnit.MILLISECONDS
       .sleep(50)`` inside a private helper, in a **different** test file from
       the phase's control -- testing whether the scan greps only the literal
       ``Thread.sleep``. It does not: ``StageLogFileTest.java:138: a pause
       through any receiver``. The scan also carries a hand-typed floor for the
       number of files it must read, so a scan that read nothing fails.

Why PARTIAL rather than PASSED
------------------------------

Gate item 2 carries **no platform qualifier**, and descendant termination is the
most platform-divergent thing in this project -- exit codes 143/137,
terminate-versus-kill, reparenting, and ``Process.destroy()`` closing pipes are
not the same on Windows or macOS, and none of it has ever executed there. By the
rule established for Phase 04 (:ref:`status-platform-divergence`), *"we could not
run this code there"* is a testing gap that does not cap a grade, but *"there is
different code there and it has never run"* is unverified behaviour and does.
Item 4 by contrast **is** explicitly scoped to "the reference platform", so it
caps nothing -- whoever wrote the gate scoped deliberately where they meant to.
The phase's handoff carries nine divergence entries written as what a Windows or
macOS twin must prove.

What the phase found that is worth more than the phase
-------------------------------------------------------

**The classic snapshot-after-destroy bug passed all 128 tests.**
``Process.destroy()`` only *queues* a SIGTERM, so a snapshot taken on the next
line still sees the child -- a test that passed only because a race is always
won on an idle machine, and that would have failed later on a loaded one. The
phase's adversarial unit 2b found it and closed it by asserting the order where
it is a fact rather than a race.

**Two harness findings it reported against itself**, neither of which it had to
disclose: an injection of its own that reached the source but not the compiled
class and reported green -- the eighth catalogued shape, and the reason every
tier-1 injection in this sign-off confirmed the ``.class`` hash moved -- and a
regression it caused in ``verify-test-gates.sh``, whose sandbox carried no
project documents. It diagnosed the harness rather than weakening its own test,
and escalated the shared-file edit instead of making it. Tier 1 then added
``specification.rst`` to ``build_sandbox`` in ``scripts/verify-test-gates.sh``
and recorded the general rule there: the sandbox carries what the build reads as
**input**, and a project document a test asserts against is an input; it does not
carry records or generated output. Phase 04's provenance report and Phase 15's
traceability work are the next two that will need a line there.

The aggregate suite, re-run by tier 1 on a quiet tree
-----------------------------------------------------

``bash scripts/verify-all-gates.sh`` -- **10 controls passed, 0 failed, in 1835
seconds (30m35s)**, with the ``tests`` control at **33 graded assertions**: the
floor recorded at the session-04 baseline **held**, so no control was silently
dropped or short-circuited. "Every gate was seen to reject its defect and accept
the clean tree."

*An earlier run of this suite reported ``pipeline`` FAILED, and it was the main
orchestrator's own doing rather than a regression.* Foreground
``scripts/ci/docs-build.sh`` runs -- checking edits to this very file -- raced the
suite's strict-Sphinx step over the shared ``docs/_build/html`` directory, so the
published HTML was missing when that step read it. Diagnosed by reading the step
log rather than the summary, then falsified by re-running the control in
isolation: ``1 control(s) passed, 0 failed, in 21 seconds``. Recorded because it
is the same shared-resource collision this session spent the day eliminating in
others, committed a third time by the tier enforcing it, and because "a gate
failed" is exactly the finding one is most tempted to accept without asking
which resource was shared.

Residue carried forward
------------------------

* **Descendant termination is unverified off Linux**, as above. Phase 15 owns
  the platform matrix.
* **The gate suite now costs ~29 minutes, up from 12**, because the 500 MB flood
  is paid twice. Nothing was weakened to achieve it; it is a configuration
  decision for the owner, and it is a real cost on every future sign-off.
* ``BoundedMessageLog`` did **not** move and the process service never sees one:
  it takes a ``RunMessageSink`` (append-only, one method) and a caller wires
  ``log::append``. The question Phase 02 left open is answered without
  publishing shared mutable state.

.. _status-session-05:

Session 05 (2026-09-01): ``main`` is published, and push protection bit on a decoy
==================================================================================

**``main`` is on the remote at** ``9abfe1b``. Ninety-one commits -- the whole of
Phase 03's sign-off, Phase 04's paused state and every session record -- had
existed only on this machine. They no longer do. Nothing was force-pushed and no
history was rewritten.

.. _status-push-protection:

The first external gate this project ever met, and it rejected the push
------------------------------------------------------------------------

The push was refused, and not by the ``workflow``-scope trap
(:ref:`status-next-action`) that every previous session had been warned about.
**GitHub push protection scanned the commits and found a credential**::

    —— GitLab Access Token ——
    - commit: fea6bd6  .../manifest/ProvenanceManifestTest.java:51
    - commit: fea6bd6  .../manifest/ToStringSecrecyTest.java:60
    - commit: 5b10a58  .../manifest/ToStringSecrecyTest.java:60
    - commit: 8f00cae  .../events/ProvenanceEventLogTest.java:190
    - commit: 8f00cae  .../events/ProvenanceEventTest.java:137

The string is ``glpat-Z1x9QeR7sVbN3mK0pLtY``, a hand-typed fixture from Phase
04's seeded-secret corpus whose own Javadoc says it is "shaped like a real
access token so that a substring search cannot match it by accident". It is
fabricated. It was written to be convincing, and it convinced a scanner.

**Why the obvious repair does not work, which is the part worth carrying
forward.** Editing the fixture cannot unblock the push: protection scans every
commit in the range rather than the tip, and the string is already in three
commits of unpushed history. The only mechanical removal is rewriting all
ninety-one commits -- and **every sign-off entry in both work logs, both
handoffs and this file names the commit it signed off by hash**. Rewriting
would have destroyed the project's evidence chain to hide a decoy. It was
refused on that ground, not on the published-history rule, since these commits
were not yet published. The owner allowlisted the detection as a false
positive, which is the correct disposition for a fabricated value, and the push
then succeeded unchanged.

**What the rest of the corpus shows, and it is a convention worth adopting.**
The same scan over the working tree finds three other provider-shaped fixtures
and only the GitLab one was rejected:

* ``AKIAIOSFODNN7EXAMPLE`` is **AWS's own published documentation example**,
  which scanners allowlist by design. Whoever chose it chose correctly.
* ``ghp_S3cr3tT0k3nExampleValue0123456789ab`` survives only by luck: GitHub's
  detector for its own tokens validates a checksum in the final characters, and
  this fixture fails it. A differently-typed fake would have been rejected.
* ``glpat-`` has no checksum in its detector, only a prefix and a length, so any
  plausible-looking fake matches.

The property a redaction corpus actually needs is **distinctiveness against an
accidental substring match**, not provider authenticity -- so adopting each
provider's published example value costs the corpus nothing it needs. Phase 04
has been asked to record that judgement in its handoff rather than to change
the fixtures, because changing them now would alter signed-off units without
unblocking anything.

**Two later phases inherit this.** Phase 12 will hold a **real** Limelight
credential, where the same scanner is a protection rather than an obstacle and
must not be routinely bypassed; and Phase 16 publishes the repository, where a
fork or a mirror re-push meets the same rejection because the string stays in
history. Neither is a defect today. Both are cheaper to know now than to
discover at release.

Baseline gate run
-----------------

``bash scripts/verify-all-gates.sh`` at the start of the session, on a quiet
tree: **10 controls passed, 0 failed, in 1702 seconds (28m22s)**, with the
``tests`` control at **33 graded assertions** -- the floor recorded at the
session-04 baseline held, so no control was silently dropped or
short-circuited.

Phase 04 dispatched
-------------------

One fresh phase orchestrator, briefed by
``handoffs/PHASE-04-RESUMPTION-BRIEF.rst`` and told **up front that its expected
grade is PARTIAL**, so that it documents for the evidence rather than writing
toward a verdict. It is the only phase live in the tree. Its first instruction
is to re-measure rather than to resume, and its second is that signing off units
9 and 10 -- landed, never read, never re-run, never injected into -- is the
first real work of the resumption.

Tier 1 holds two things away from it: ``scripts/build.sh`` and
``scripts/verify-test-gates.sh``, where the per-class population census lands
after this phase (:ref:`status-class-census-gap`), and pushing, which is not a
phase agent's to do. ``handoffs/BRIEF-TEMPLATE.rst`` still told phase agents
"there is no git remote and none may be created"; that has been untrue since
2026-08-30 and is corrected.

.. _status-p04:

Phase 04 sign-off (2026-09-02)
==============================

:Outcome: **PARTIAL**
:Signed off by: Main orchestrator, session 05, by re-running all seven gate
   items itself and injecting seven defects of its own -- none of them the
   phase's controls
:Phase records: ``handoffs/PHASE-04-worklog.rst``, ``handoffs/PHASE-04-handoff.rst``
:Head: ``87acc84``

The phase resumed from its paused state, re-measured on a quiet tree before
resuming any work, signed off units 9 and 10 properly, and built units 11, 12
and 13. Tier 1 then re-ran every gate item rather than accepting that report,
and **injected its own defects rather than re-running the phase's negative
controls**. Six held on the first pass; one did not, was returned as rework,
and now holds.

.. list-table:: Gate items, as re-run at sign-off
   :header-rows: 1
   :widths: 5 8 87

   * - #
     - Result
     - The defect I injected, and what it printed

   * - 1
     - PASS
     - Corrupted **only the zero-byte vector**, by digesting a single ``0`` byte
       when the stream yielded nothing -- so all thirteen non-empty vectors
       stayed exact and the phase's own control, which digests one byte less,
       cannot express it at all on an empty file. ``MD5 ==> expected:
       <d41d8cd98f00b204e9800998ecf8427e> but was:
       <93b885adfe0da089cdf634904fd59f71>``, caught independently in two test
       groups.

   * - 2
     - PASS
     - An extra full read of the file before the real one -- **correct digests,
       heap growth 273 896 bytes against a 4 194 304 bound**, and only "one
       pass" false. Distinct from the phase's heap control, which keeps every
       chunk. Six assertions failed, the first being ``open() calls ==>
       expected: <1> but was: <2>``, and the permanent in-suite negative control
       printed its expected ``heapGrowth=33570920`` alongside.

   * - 3
     - PASS
     - Left ``unix:ctime`` **present but frozen** to ``Instant.EPOCH``, so
       ``tamperEvident()`` stays true and the cache still serves -- the subtle
       form, where the fifth attribute exists but cannot witness anything. The
       phase's control instead made identity absent. ``both calls reached the
       hasher ==> expected: <2> but was: <1>``: a stale hash served for a
       mutated file.

   * - 4
     - PASS
     - Silently dropped the **good event following a defect**, so recovery still
       reports the defect and still returns a usable-looking history one record
       short -- a partial loss rather than the phase's clean-read control.
       ``expected: <[1, 2, 3, 4]> but was: <[1, 2, 3]>``. The test asserts
       recovered sequence numbers, not merely that something was recovered.

   * - 5
     - PASS
     - Kept ``ATOMIC_MOVE`` **and** ``REPLACE_EXISTING`` -- so every structural
       check of the call still passed, and ``FileSystemDurabilityTest`` stayed
       green 5/5 -- but emptied the target first, opening a zero-byte window.
       ``the reader saw a document of 0 bytes, which is neither of the two
       written``, observed 842 times. Proof by observation is the load-bearing
       part, exactly as the phase claimed.

   * - 6
     - PASS **after rework**
     - Two injections. The first found a real gap and was returned; see
       :ref:`status-p04-occurrence`. The second leaked the argv **in the RST
       report only**, leaving the JSON and the event log clean, to test whether
       the sweep really reads all three artefacts: ``provenance.rst=[0, 3, 5, 6,
       7, 8]`` against ``[0, 5, 6, 7, 8]`` for the other two. The sweep reports
       per artefact and per secret, which is the resolution needed to see it.

   * - 7
     - PASS
     - Read from ``mutations.xml`` rather than the console: ``cometgui-
       provenance`` **774 mutations, 771 KILLED, 3 TIMED_OUT, 0 SURVIVED, 0
       NO_COVERAGE**; the ``hashing`` package **70/70**; ``cometgui-domain``
       **204/204** with ``secrets`` **52/52**. The gate item names hashing and
       redaction specifically, and both are clean, as is the module as a whole.

.. _status-p04-occurrence:

What sign-off caught that the phase did not: occurrence count
--------------------------------------------------------------

Changing one word in the shared rule set -- ``KNOWN_TOKEN_SHAPES.matcher(...)
.replaceAll(...)`` to ``.replaceFirst(...)`` -- left **83 ``cometgui-domain``
tests and 22 provenance secrecy tests green, including the new whole-directory
artefact sweep**, while a token appearing twice in one string had its second
occurrence written out in clear. Proved by running the compiled redactor
directly rather than argued::

    TWICE -> used token [REDACTED] then retried with ghp_S3cr3t...0123456789ab
    SECOND OCCURRENCE SURVIVES: true

and, after restoring, ``[REDACTED]`` twice with ``SECOND OCCURRENCE SURVIVES:
false``. **The production code was correct**; what was missing was that no
carrier in the corpus contained its secret more than once.

This is catalogued shape 5 -- an input set too narrow to see the defect -- and
it is worth recording because of *where* it landed. ``SeededSecretCorpusTest``
documents two blind spots and argues explicitly that **carrier length is part of
this corpus's coverage, not an accident of how the examples were written**.
Occurrence *count* is the same kind of property, reasoned about in the same
file, and missed. It does not overturn gate item 6 -- the artefacts the sweep
generates genuinely carry no secret, because each is seeded once -- but it was
not acceptable residue with Phase 12 due to hold a real Limelight credential.

**The repair is more instructive than the finding, and this is the part to
carry forward.** The obvious fix -- add a two-occurrence carrier to the existing
tests -- **would have shipped a check that cannot fail.** ``redactText`` runs
the literal registry pass *first*, and ``SecretRegistry.redactIn`` uses
``String.replace``, which clears every occurrence; so through the fully loaded
corpus that pass silently repairs a broken pattern rule before the rule is ever
reached. The phase measured this before writing anything, and landed the new
carriers under ``patternsOnly()`` instead. Tier 1 confirmed both halves
independently: the ordering and the ``String.replace`` in the source, and the
defect going red on re-injection::

    SeededSecretCorpusTest.patternsAloneCoverWhatTheyClaim:600
      a pattern rule stopped covering its carrier: [corpus secret #9 survived
      the short token shape twice carrier with the pattern rules alone]
      ==> expected: <true> but was: <false>

A corollary the phase reported against its own earlier work, and which is worth
more than the fix: ``shortCarriersComeOutAsWritten`` proves less than it
appears to, for the same masking reason. The repeated carriers are built by
duplicating the short ones, so blind spots 2 and 3 cannot drift apart.

Two harness errors of my own, both instructive
-----------------------------------------------

Recorded because each produced a **misleading exit code in a different
direction**, and because the project's own documents warned about both.

* ``-Dtest=CachingHashServiceTest+FileFingerprintTest`` -- a ``+`` where
  surefire wants a ``,`` -- matched nothing, ran **zero tests**, and **exited
  0** with an injected defect live in the tree. Indistinguishable from "the gate
  is weak" except that the log carries no ``Tests run:`` line at all.
* Correcting the separator without ``-Dsurefire.failIfNoSpecifiedTests=false``
  then failed **upstream**: ``cometgui-domain`` matched no test, aborted, and
  ``cometgui-provenance`` was ``SKIPPED``. A red build that never ran the gate.

Both were caught by the standing protocol rather than by luck: confirm the
compiled ``.class`` hash moved, and read *why* a build is red or green rather
than *that* it is.

The numbers, from a quiet tree
-------------------------------

Taken by tier 1 after ``mvn -pl cometgui-domain install``, on a tree with no
agent in flight.

.. list-table::
   :header-rows: 1
   :widths: 40 60

   * - Measure
     - Value

   * - Tests
     - ``cometgui-provenance`` **669**, 0 failures, 2 skipped;
       ``cometgui-domain`` **362**, 0 failures

   * - Coverage, read from ``jacoco.xml``
     - **100.00% line (1827/1827) and 100.00% branch (623/623)** in
       ``cometgui-provenance``; 100.00%/100.00% in ``cometgui-domain``

   * - Mutation, read from ``mutations.xml``
     - provenance **774: 771 KILLED, 3 TIMED_OUT, 0 SURVIVED, 0 NO_COVERAGE**;
       domain **204/204**

   * - Class-population census
     - ``cometgui-provenance`` **37 compiled / 37 in jacoco.xml**;
       ``cometgui-domain`` **25 / 25**. ``ManifestReader`` is back in the
       sample. The seven classes PIT never mutated were **audited rather than
       skimmed**: an enum of constants, three interfaces, one functional
       interface, an exception with only a constructor, a constants holder, and
       one record whose validation delegates to ``ManifestChecks``. None is a
       class whose test failed to compile.

   * - Aggregate suite
     - ``bash scripts/verify-all-gates.sh`` -- **11 controls passed, 0 failed,
       in 1962 seconds (32m42s)**. Every pre-existing floor held (license 5,
       workflows 9, docs 1, traceability 8, sbom 8, depscan 16, pipeline 24,
       quality 42, shell 30, tests 33) and the new ``provenance`` control grades
       **24**. No floor was lowered.

   * - The generated report, under the strict docs gate
     - ``sphinx-build -n -W`` over
       ``cometgui-provenance/target/provenance-report-sample`` -- ``build
       succeeded``, and because exit 0 proves nothing: 25 422 bytes of HTML, 108
       rendered literals, **0** docutils ``problematic``/``system-message``
       spans, **0** stray double-backticks. Tier 1's own grep for every seeded
       secret over the generated directory returns nothing.

Nothing was weakened, checked rather than assumed
--------------------------------------------------

``git diff`` over ``pom.xml``, every module ``pom.xml``, ``config/`` and
``.mvn/`` across the whole phase is **empty**. Thresholds stand at 0.90 line,
0.85 branch, 0.80 class and mutation 80. No surefire exclusion was added; the
only ``<excludes>`` in the tree remain Phase 02's Spotless and Checkstyle
derived-file sets. **Zero unconditional** ``@Disabled`` in either module. The
rework touched no production code. No phase commit touched ``STATUS.rst``,
``DECISIONS.rst``, ``phases/``, ``scripts/build.sh`` or
``scripts/verify-test-gates.sh``.

The writer/reader separation unit 9 identified as load-bearing **survives**:
``ManifestReaderTest`` names ``ManifestWriter`` five times and calls it never --
twice for the ``FILE_NAME`` constant, which it pins to the literal
``provenance.json``, and three times in prose. No fixture in the reader's tests
is generated by the writer.

Why PARTIAL rather than PASSED
------------------------------

By the rule at :ref:`status-platform-divergence`: *"we could not run this code
there"* is a testing gap and does not cap a grade, but *"there is different code
there and it has never run"* is unverified behaviour and does. Gate items 3, 4
and 5 each rest on a branch that behaves differently on Windows and has never
executed anywhere:

* **``ATOMIC_MOVE`` under contention**, and it remains the one that matters.
  Item 5's proof -- a concurrent reader observing only whole documents -- is
  POSIX-only. On Windows a rename over a file another process holds open can
  fail with ``AccessDeniedException``. Already routed to
  ``phases/PHASE-13-provenance-ui.rst``, which must settle it **before**
  building a viewer that holds ``provenance.json`` open.
* **The hash cache is inert on Windows** (:ref:`status-hash-cache-windows`), so
  item 3 grades a different algorithm there. The Windows-shaped branch *is*
  exercised here through a zip file system, which is why this is the weaker of
  the two, but the stand-in is not the case itself.
* **Absolute-path validation and ``toRealPath``**, which are why twenty tests
  carry ``@DisabledOnOs(WINDOWS)``. The repair is a second pinned document with
  Windows paths, never a relaxation of the rule.

Items 1, 2, 6 and 7 are platform-neutral and clean. Phase 15 owns the platform
matrix.

Residue carried forward
------------------------

* **Windows behaviour for gate items 3, 4 and 5**, as above.
* **The per-class census is closed** (:ref:`status-census-closed`), on every
  build and with a control that proves it bites.
* **The sandbox line the phase escalated was NOT added, and the escalation was
  half a change.** ``ProvenanceFormatDocumentationTest`` does not read
  ``docs/reference/provenance_format.rst`` from disk: it holds a **hand-typed**
  copy of the member list, transcribed from that page. Copying the page into
  ``build_sandbox`` therefore changes nothing on its own -- the sandbox would
  carry a file no test opens, against its own documented rule that it holds only
  what the build reads as input. Making the drift check mechanical is a *test*
  change plus that line, and it is phase work rather than tier-1 infrastructure.
  **Owner: Phase 13**, the next phase to touch the provenance format. The
  phase's other finding stands and is worth keeping: a cross-directory
  ``.. include::`` is not an alternative, because ``docs-build.sh --self-test``
  copies only ``docs/``.
* **``build.sh --only gates`` grades undated evidence**
  (:ref:`status-only-gates-staleness`), and the dangerous direction is a stale
  *pass*. Not fixed; recorded with its repair named.
* **The artefact sweep's corpus still seeds each secret once**, so an
  occurrence-count defect in the *writers* would not be seen there. The domain
  corpus now covers the rule set, which is where that defect class lives; the
  phase judged a second copy of the property not worth the duplication and tier
  1 agrees, but it is recorded rather than forgotten.
* **``ExecutionRecord.status`` documents three values and enforces none**
  (Phase 08), and the event log's file name is pinned by no constant (Phase 13).
* The specification's "safely rendered command for display" has no member in the
  format; adding one is a schema v2 change and an owner-visible decision, not an
  agent's.

.. _status-census-closed:

The per-class census is closed, and closing it found two more defects
=====================================================================

Tier 1's debt from :ref:`status-class-census-gap`, discharged 2026-09-02, after
Phases 03 and 04 landed and before Phase 05 was dispatched -- the owner and
moment recorded when the gap was found.

**The check.** ``scripts/build.sh``'s gates stage now compares, per module, the
classes actually compiled into ``target/classes`` against the classes present in
``jacoco.xml``, and **fails the build** on any class that compiled and did not
reach the coverage sample. It sits directly beside the module-level check it
completes -- that check catches a module with no report at all, this one catches
the per-class case, and the two are one line apart in the same failure. On a
quiet tree, through the documented command::

    -- JaCoCo: every compiled class reached the coverage sample
       ok       cometgui-domain              25 compiled class(es), all 25 in the sample
       ok       cometgui-provenance          37 compiled class(es), all 37 in the sample
       ok       cometgui-process             15 compiled class(es), all 15 in the sample
       ok       cometgui-workflow            3 compiled class(es), all 3 in the sample
       ok       cometgui-ui                  13 compiled class(es), all 13 in the sample
       ok       cometgui-app                 8 compiled class(es), all 8 in the sample

The companion list -- compiled classes carrying no PIT mutations -- is printed
as a **prompt for a person and is deliberately not an assertion**, because an
interface, a constant enum, an exception with only a constructor or a
branchless record legitimately yields none. A rule there would fail honest code
and would be weakened within a week.

**The control, which is not optional.** ``scripts/verify-test-gates.sh``
control 8 injects the quiet form the project forbids by name -- a JaCoCo
``<excludes>`` added to shrink a report -- and requires two things in sequence:
that ``mvn verify`` **still exits 0 and still prints "All coverage checks have
been met"**, which is the green build the shortcut buys; and that the documented
build command then rejects it, naming the class. ``bash
scripts/verify-test-gates.sh`` now grades **37 assertions, 0 failed**, and the
floor in ``scripts/verify-all-gates.sh`` is raised 33 to 37 so the four new ones
cannot be silently removed.

.. _status-control-wrong-reason:

The control passed for the wrong reason first, and that is the ninth instance
-----------------------------------------------------------------------------

Written as a plain substring search for the class name, control 8's fourth
assertion passed against this line::

    [INFO] Running org.cometgui.domain.secrets.SecretRegistryTest

which surefire prints on **every** build. The assertion would have held with the
census naming nothing at all. It is the project's signature defect -- an
assertion too coarse to see what it claims to see -- committed by tier 1 inside
**the control whose only purpose is to prove a check can fail**, and it was
caught by reading the evidence line printed under the ``PASS`` rather than the
``PASS``. The assertion is now anchored to the census's own indented output
line, verified to match it and not to match the decoy. **A control needs its own
evidence read as carefully as the gate it controls.**

.. _status-only-gates-staleness:

A real gap this work exposed: ``--only gates`` reads evidence it never dates
-----------------------------------------------------------------------------

``scripts/build.sh --only gates`` deliberately **reads** what the main build
already produced -- surefire reports, ``jacoco.xml``, the ArchUnit results --
rather than re-running it. That is sound and documented. What it does not do is
check that what it reads describes the tree in front of it.

Observed live: a ``--only gates`` run on a clean tree reported
``LayeringRulesTest: tests=8 failures=1``, quoting a ``Runtime.exec`` violation
in ``org.cometgui.install.MoRuntimeExecProbe``. That class was **tier 1's own
injection during the Phase 03 sign-off**, reverted correctly sixteen hours
earlier; it is absent from the source tree and from history. The surefire XML on
disk was dated ``2026-09-01 19:08:49`` and had simply never been regenerated.
The full documented command is unaffected -- it runs ``mvn clean verify`` first
-- which is exactly why this had never been seen.

**The harmless direction is the one that showed up; the dangerous one is the
reverse.** A stale report can equally be *green*: if the last recorded run
passed and the code has broken since, ``--only gates`` prints ``ok``. That is a
real measurement, correctly read, describing a tree that no longer exists --
the same family as :ref:`status-class-census-gap`, and it survives a re-run for
the same reason. **Not fixed here**, because it is a second change to a shared
script and this entry is the record that it is known rather than a decision to
live with it. The repair is a freshness assertion: refuse to grade a report
older than the newest class file in the module it describes. It belongs with
whoever next edits ``build.sh``, and before ``--only gates`` is ever used to
sign anything off.

Tier 1 collided with itself, for the third time in this project
----------------------------------------------------------------

Recorded because the pattern is now three-for-three: **every concurrency
collision in this project has been committed by the tier enforcing the rule
against it.** Tier 1 started ``verify-test-gates.sh`` while a ``build.sh --only
gates`` run was still going -- ten minutes of overlap, two Maven-driven
harnesses in one tree sharing ``_build/m2repo``. It produced a transient
``MISSING  cometgui-install: 1 class(es) with code but no jacoco.xml`` that was
gone when the tree was quiet, and cost a re-run to disprove.

A second, smaller self-inflicted trap in the same hour: the chained "wait until
the other harness exits" loop used ``pgrep -f "scripts/verify-test-gates.sh"``
from a command whose **own command line contained that string**, so it matched
itself and would have waited forever. The project's standing warning about
``pkill -f`` matching your own shell has a patient twin.

What it costs, because it is not free
--------------------------------------

``bash scripts/verify-all-gates.sh`` now takes **2985 seconds (49m45s)**, up
from 1962 (32m42s) before this work and from 718 at the session-04 baseline. The
``tests`` control alone went 1370s to 2397s: control 8 runs a full ``mvn
verify`` **and** a full ``scripts/build.sh`` inside the sandbox, because
proving this particular defect requires demonstrating that the ordinary build
stays green before showing the census reject it. Nothing was weakened or
buffered to reduce it, and the two halves are not separable without losing the
point of the control.

That is now the third increase in this suite's cost recorded here, and it is a
standing budget question for the owner rather than an engineering one: it is
paid on every phase sign-off from here to Phase 16.

Final state, at the point Phase 05 is dispatched
-------------------------------------------------

``bash scripts/verify-all-gates.sh``: **11 controls passed, 0 failed**, with
every floor met or exceeded -- license 5, workflows 9, docs 1, traceability 8,
sbom 8, depscan 16, pipeline 24, quality 42, shell 30, **tests 37** and
provenance 24. "Every gate was seen to reject its defect and accept the clean
tree."

The build, at the point Phase 05 is dispatched
-----------------------------------------------

``bash scripts/build.sh`` on a quiet tree: **11/11 stages OK in 927 seconds,
BUILD OK**, ``106 report file(s): tests=1756 failures=0 errors=0 skipped=2``,
census clean in all six modules, and ArchUnit ``8 architecture rule(s) checked,
0 failures`` once the stale report was regenerated.

.. _status-p05-xsd:

Phase 05: where Windows gets the Percolator XSD companions (tier 1, 2026-09-02)
================================================================================

Phase 05 escalated this at decomposition, correctly, as engineering rather than
a ``D-`` item. ``R-TOOL-02`` requires both Percolator XSDs beside the binary.
``specification.rst`` names the ``noxml`` ``.deb`` for Linux and the ``.pkg``
for macOS and is **silent on Windows**, because ``D-002`` option C deleted NSIS
extraction and the NSIS installer is the only Windows artefact that carries
them.

**Decision: Windows fetches the two schemas from the Linux** ``noxml`` ``.deb``.
It redistributes nothing, reverses no owner decision, executes no installer and
changes no platform promise; it fills a silence rather than contradicting the
specification's text, so it needs no revision. Cost is one additional ~1.8 MB
download on a Windows install.

**What makes it safe, verified at tier 1 rather than accepted.** The two files
are byte-identical across artefact kinds *and* versions -- ``sha256`` prefixes
``21204c89…`` (``percolator_out.xsd``) and ``fa50a550…``
(``percolator_in.xsd``) from the 3.06.5 ``.deb``, the 3.07.1 ``.deb`` and the
3.07.1 ``.pkg``. The file Windows would have obtained from the NSIS installer
is the same file it obtains from the ``.deb``.

**And the stakes are lower than the requirement makes them sound.** Checked
directly: the shipped ``percolator_out.xsd`` declares ``majorVersion`` as
``use="required" fixed="2"`` while the 3.07.1 binary writes ``3``, so **the
schema cannot validate that binary's own output unmodified** -- the standing
risk recorded in *Risks currently live*. The XSDs are a provenance and
validation asset, not a runtime prerequisite: Phase 00 proved by execution that
XML output works without them.

**The documentation obligation this creates.** Downloading a Debian package on
a Windows machine is odd enough that a later reader will take it for a mistake
and "clean it up". Phase 05 records in the registry and in
``docs/developer/tool_registry.rst`` why it is done and that the schemas are
platform-independent.

.. _status-p05-upstream-facts:

Three upstream facts Phase 05 established by execution
=======================================================

All three verified independently at tier 1 from the fetched artefacts, because
two of them shape design rather than documentation.

* **A genuine upstream release contains a path-traversal entry.**
  ``rel-3-06-05/percolator-noxml-osx-portable.zip`` has exactly one member and
  it is named ``../my_build/percolator-noxml/src/percolator``. A correct
  ``R-SEC-05`` guard rejects that archive, and the obvious repair -- take the
  basename -- is precisely the weakening this project forbids. Phase 05's
  design resolves it without touching the guard: for ``ZIP`` artefacts **the
  manifest names the member and the destination, and the archive's own path
  never places a file.** That is strictly stronger than sanitising a path, and
  it gives gate item 3 a real upstream artefact rather than a synthetic
  fixture. The traversal guard stays and must still be exercised.
* **Percolator 3.09's Windows artefact is a bare ``percolator.exe``**, 640512
  bytes, not an archive. Any code assuming "Percolator implies ZIP" is wrong.
* **3.09 has no Linux row at all** -- no portable archive; its ``.deb`` needs
  ``GLIBC_2.38`` *and* ``libboost_filesystem.so.1.83.0``, which it does not
  ship. Absent is the honest manifest entry, exactly as ``D-003`` anticipated.

**Two probe assumptions that would otherwise have been re-invented**, both
found by executing rather than reading: on the too-small-fixture failure the
output file **exists and is zero bytes**, so "the file exists" is not a
sufficient probe condition; and Percolator's ``--help`` arrives on **stderr**,
so a probe reading stdout alone sees an empty string. Both are pinned by tests
rather than left in a work log.

**The ``--help`` probe is now disproved by measurement, not by argument.** The
portable ``noxml`` binary and the ``noxml`` ``.deb`` binary print
**byte-identical** help, 17928 characters each, both listing ``--xmloutput``
and ``--decoy-xml-output``. A text probe discriminates nothing.

.. _status-classhash-linenumbers:

Injection protocol, sharpened: a class hash moves on a comment (2026-09-02)
===========================================================================

Phase 05's unit 3 agent reported a figure it could not reconcile rather than
letting it pass: the same baseline class and the same one-line defect produced
injected class hashes of ``210d3e9a…`` for the phase orchestrator and
``a4a570b1…`` for the agent. It named the delta and guessed a different compile
invocation. The instinct was right and the cause was not.

**Measured at tier 1**, on two classes differing by nothing but one comment
line::

    A: 38282631c7a148e6a4ccee8cbaace25b
    B: c3d05ea60179187520be8139ba94f46e   <- one comment line added
    identical with -g:none? YES

``javac`` records a **LineNumberTable** in debug info, so inserting a comment
shifts every line below it and changes the compiled bytes. Stripping debug info
makes the two byte-identical, which proves the difference is line-number
metadata rather than behaviour. ``-Djacoco.skip=true`` is a red herring: JaCoCo
instruments at runtime through a javaagent and does not rewrite
``target/classes``.

**The rule, refined rather than replaced:**

* **"The compiled class hash MOVED" remains mandatory.** It is what proves an
  edit reached the bytecode, and it is the only defence against the eighth
  catalogued shape -- an injection that reaches the source and not the class.
  Nothing about that changes.
* **"Two agents' injected class hashes differ" is NOT evidence of different
  defects.** Line numbers alone move it, so a mismatch between two tiers'
  figures is usually formatting and must not be chased as a discrepancy.
* **The cross-agent comparison is the injected SOURCE hash, or the observed
  failure text** -- the first when two injections must provably be the same
  defect, the second when only the falsified property matters.

*Recorded also for how it surfaced.* The agent reported an unexplained number
instead of dropping it, which is the behaviour this three-tier structure depends
on and the one failure mode none of these gates can catch. It cost one message
to resolve and would have cost a phase to discover late.

.. _status-tenth-shape:

The tenth shape: a hole no coverage or mutation gate can reach (2026-09-02)
===========================================================================

Found by Phase 05's unit 1 agent, confirmed by the phase orchestrator on its own
re-run, and recorded here because it is the first shape in this catalogue that
**the project's strongest automated gates are structurally unable to find**.

**The hole.** A validation rule was missing a conjunct -- it should have refused
a record whose note was blank *and* whose evidence value was not
``UNVERIFIED``, and it tested only the first half. It sat under **100% line,
100% branch and 99.7% mutation coverage** and none of the three could have
found it.

**Why mutation testing is blind to it, which is the general point.** PIT mutates
**the expression that is there**. No mutation operator *adds* a conjunct, so no
mutant of the written rule ever produces ``note.isBlank() && evidence !=
UNVERIFIED``. The evidence that the gate was blind rather than merely quiet is
that the score was **368/369 before and after the repair** -- the number did not
move, because there was never a mutant to kill.

**Where this sits among the other nine.** Shapes 1-6 and 8 are checks that
cannot fail. Shape 7 -- a real measurement over an incomplete population -- is a
check answering the wrong question, and shape 9 is a check answering a question
about the wrong *time*. This one is different again: **the measurement is
correct, complete, current, and about code that was never written.** A gate can
only grade what exists.

**The defence, and it is not another gate.** Grade every rejection over the
axes the rule does *not* depend on, and inject by hand. The repair changed **ten
test classes and no production source**, which is the right shape when the
finding is that the rule was correct and the tests were thin. The orchestrator
then verified the audit was real rather than a patch of the one known defect, by
injecting a **second, unannounced** defect -- ``InstallProgress`` accepting a
negative byte count when the phase is ``FAILED`` or ``CANCELLED`` -- and
watching the newly added phase-axis test catch it too.

**The standing rule this makes explicit for every remaining phase:** a coverage
or mutation figure is evidence about the code that exists. It says nothing about
a condition nobody wrote. Only an adversarial reading of the *requirement*
against the *rule* finds those, which is why tier-by-tier injection is not
redundant with the gates and cannot be replaced by them.

*Related, from the same phase and the same day:* the orchestrator's own
injection into unit 3 -- progress on a **resumed** transfer reported from the
resume point rather than the absolute position, so the bar runs backwards on the
99 MB PDV download the phase document singles out -- **survived 338 tests**,
including 59 downloader tests. It was the twin of a hole the unit had already
found and closed in itself: cancellation had been graded over its axes, progress
over none. Sent back and closed, with the failure text
``expected: <1500000> but was: <16229>``.

.. _status-lock-absent:

The lock nothing takes, and the ruling on it (2026-09-02)
==========================================================

Phase 05 escalated that ``_build/cometgui-maven.lock`` existed while
``grep -rn "flock" scripts/`` returned nothing. Checked at tier 1 and it is
worse than the file: the file is gone (it survives only in a build archive) but
**this document told readers a lock was adopted**, while ``build.sh`` line 217
runs ``mvn clean verify`` at the repository root unprotected. Phase 04 did adopt
one -- in its agents' command lines, which vanished with those agents.

So the protection was **documented, believed and absent**: this project's
signature defect relocated into its own record. Four collisions across three
sessions prove it, and every one was committed by the tier enforcing the rule.

**Ruling, in two parts.** The false sentence is corrected now, because it is the
active harm. ``build.sh`` takes a real ``flock`` **at Phase 05 sign-off, with a
control proving it serialises** -- not mid-phase, because changing the build
under a live phase is the hazard itself, and a lock never seen to block is
exactly what we are complaining about. ``flock`` releases on process death, so
there is no stale-lock hazard.

*A fourth and fifth instance, both tier 1's, recorded because the shape is now
unmistakable.* A "wait until the other harness exits" loop used ``pgrep -f`` with
a pattern its **own command line contained**, so it matched itself and would have
waited forever; and a "is the tree busy" check did the same, reporting BUSY for
hours when only the harness's own shell wrappers matched. The project's warning
about ``pkill -f`` matching your own shell has both an impatient and a patient
twin. **A process check must exclude the checker.**

.. _status-windows-first-execution:

The first Windows execution in this project's history (2026-09-02)
===================================================================

Pull request #1 ran two workflows. **A ``windows-latest`` runner executed
Percolator**, which no machine in this project had ever done: every non-Linux
capability claim until today was inference from byte markers read on Linux.

**Two binaries were exercised and they must never be conflated.**

.. list-table::
   :header-rows: 1
   :widths: 22 39 39

   * - Observation
     - **A** -- NSIS installer payload (XML build), not shipped
     - **B** -- portable ``noxml`` build, **the artefact the product installs**

   * - sha256 / bytes
     - ``044f3957…4691e`` / 804 864
     - ``b9d9bbe8…5f059f`` / 707 072

   * - Started?
     - **No.** Exit ``3221225781`` (``0xC0000135``,
       ``STATUS_DLL_NOT_FOUND``), three invocations, 0 bytes captured each
       time. The loader failed before any application code ran.
     - **Yes.** ``Percolator version 3.07.1, Build Date Jun 20 2024 13:21:08``,
       in all three invocations.

   * - Wrote XML?
     - Nothing; the output file does not exist.
     - **exit 0, 148 272 bytes, 200 ``<psm>`` and 200 ``<peptide>``** parsed
       with an XML parser, against a 200-target/200-decoy PIN. The Linux twin
       produced 200/200 from the same input.

   * - ``--xml-in``
     - Diagnostic absent -- and **correctly refused as INCONCLUSIVE**, because
       the banner was absent from the same capture. Absence proves nothing
       without positive proof the binary started.
     - ``ERROR: Compiler flag XML_SUPPORT was off``, exit 1: a **positive
       observation of a negative capability**, and confirmation that the
       functional probe's discriminator works on Windows.

**Why the job is red, and why that is right.** The verdict is ``INCONCLUSIVE``
(exit 2), not ``NEGATIVE`` (exit 1) and not ``HARNESS FAILURE`` (exit 3). The
driver's exit taxonomy earned its keep: it declined to report "not XML-capable"
about a binary that never started, which is precisely the wrong-cause failure
this project keeps warning phases about.

**What is now observed, and the phrasing is load-bearing.** Percolator 3.07.1's
portable Windows binary is *observed to start and to write Percolator XML on a
GitHub ``windows-latest`` runner (Windows Server 2025, x86-64, administrator,
Visual-Studio-equipped image) on 2026-09-02*. Not *verified*, not *confirmed*,
not "runs on Windows" unqualified.

**What remains unverified, and one caveat is sharper than the transcript's
own.** The zip carries no Visual C++ runtime and the runner's image ships
VC++ 2022, so **the runner supplied it**. The transcript says this "cannot
settle" the question; the sharper reading is that it settles it *negatively* --
a clean end-user machine is still untested, and Phase 05's in-scope VC++ line is
**not** discharged. Also untested: standard-user (the runner was administrator),
consumer Windows 10/11 (this was Windows Server 2025), Windows on ARM, and
macOS entirely. One run, one image version.

**A committed document was disproved by the run**, and the correction is at
``docs/feasibility/windows-artefact.rst``: the payload's own
``xerces-c_3_1.dll`` imports 60 functions from ``MSVCR100.dll`` (Visual C++
2010), which the payload does not ship. The original analysis parsed one file's
imports rather than the transitive closure. **The artefact the product ships is
unaffected** -- its closure carries no xerces -- and the ``noxml`` NSIS
installer's payload is byte-identical to the portable zip's with a
self-contained closure.

.. _status-p01-item6:

Phase 01 item 6: the first half is met, on evidence
----------------------------------------------------

``pull-request.yml`` ran **on a pull request** -- run ``33644055679``, event
``pull_request``, PR #1, conclusion **success**, 1139 s, all 15 steps green,
``146 report file(s): tests=2682 failures=0 errors=0 skipped=1``.

The two **zero-second** steps were audited rather than assumed, because a
zero-second step is where a silent skip hides. Both can go red: the real-tool
integration step asserts that **no** integration test exists yet and fails the
moment one appears (*"PASSED (nothing to run, and that is asserted rather than
assumed)"*), and the dependency scan ran a live canary that found 7 advisories
for a known-vulnerable log4j coordinate. No pull-request step is a stub; the
stubs live in ``nightly.yml`` and exit 70 by design.

The item's second half -- "its failure modes are demonstrated, not assumed" --
is supplied by ``verify-quality-gates.sh`` and ``verify-test-gates.sh``, not by
this green run, and is unchanged.

.. _status-p00-item8-contradiction:

Phase 00 item 8 contradicted itself -- **RESOLVED 2026-09-17**
---------------------------------------------------------------

:Status: **CLOSED.** The owner answered on 2026-09-02 and again on 2026-09-17:
   *"Your suggestion sounds fine."* The proposal below was adopted verbatim.
:Amended in: ``phases/PHASE-00-feasibility.rst`` item 8, commit ``ffbf143``
   (2026-09-02)
:Graded by: ``scripts/ci/windows_percolator_verify.py`` (2026-09-17)

**This file was wrong for fifteen days, and that is the finding worth keeping.**
The wording was amended on 2026-09-02 -- the phase document and
``handoffs/SESSION-05-main-orchestrator.rst`` both record it as owner-approved,
and commit ``ffbf143`` carries it -- but the section below was left standing as
an open escalation. The authoritative file was the stale one, so a reader of
``STATUS.rst`` alone would have gone on believing a decision was owed that had
already been taken. **When a document's own rule is "if it disagrees with
anything else, fix it here first", the failure mode is not that it lags; it is
that it lags while claiming precedence.**

**What was actually still broken on 2026-09-17, and it was not the prose.**
The amendment never reached the code that grades the check.
``windows_percolator_verify.py`` decided its exit status entirely from the
seven-step checklist, which exercises the **NSIS installer payload** -- the
XML-capable build that ``D-002`` option C removed from the product. Section 8,
which exercises the binary CometGUI actually installs, explicitly *did not
gate*. So on 2026-09-02 the shipped binary behaved perfectly and the job still
went red, and it would have gone red on **every future pull request**, for a
reason no change to this project could fix, about a binary it does not ship.
That is the same defect this project keeps finding, in its other polarity: **a
check that cannot go green is read exactly as often as one that cannot go
red.**

**The change, which is a net strengthening.** Three conditions on the shipped
``noxml`` binary now gate the job where one did before: it must be observed to
**start** (its own banner, not an exit code), it must write **usable Percolator
XML**, and ``--xml-in`` must print the **XML_SUPPORT diagnostic** -- the
positive control proving the detector works on that host, which until now
reached only step 5's downgrade and the assertion table. Exactly one thing
stopped gating, and it is item 8's own second branch -- *"or the blocking
reason is documented precisely and the manifest does not claim it"*: the XML
build **never started**. Verified rather than asserted before relying on it:
the reason is documented at ``docs/feasibility/windows-artefact.rst`` lines
432-443 (``0xC0000135``; ``xerces-c_3_1.dll`` imports 60 functions from an
``MSVCR100.dll`` the payload does not ship), and ``manifests/tools.json``
does not carry the XML build at all. A **NEGATIVE** from the checklist -- the
XML build running and contradicting an inference -- still fails the job, and so
does any other inconclusive cause, **a timeout included**.

**Proved falsifiable rather than argued.** The new policy is two pure functions
so the self-test can drive every branch without a Windows machine; ``--self-test``
went from 34 cases to **49, 0 failed**. Then it was damaged twice, on this
machine: letting the blocked branch rescue anything failed **G3, G4, G5** and
exited 6, and accepting a timeout as the documented reason failed **G12** and
exited 6. The clean tree exits 0. ``--check-only`` still runs the whole driver
end to end here -- every pinned checksum matched upstream on 2026-09-17.

**What this does NOT claim.** No Windows job was re-run today; the re-grade is
from the 2026-09-02 observations already recorded above, not from fresh
execution. The next pull request runs it. One run on one hosted image that
supplies a Visual C++ runtime the ZIP does not carry still leaves the clean
end-user machine, the standard-user account and macOS untested, and Phase 05's
VC++ line is **not** discharged.

The historical escalation follows, unedited, because the proposal it makes is
the wording now in force.

**This was an escalation to the owner, not a decision.** Item 8 requires the
binary's ``--xml-in`` to **not** answer ``Compiler flag XML_SUPPORT was off``,
and then, since ``D-002`` option C, requires "the same observations" of the
portable ``noxml`` build. But the ``noxml`` build is *defined* by printing
exactly that diagnostic -- item 8's own amendment note says so: *"only
``--xml-in`` -- which the ``noxml`` build refuses by name -- separates the
twins."*

Read literally, **the artefact the product ships can never satisfy item 8**, no
matter how well it behaves; it behaved exactly as the model predicts and a
strict reading still scores it a failure. That is a drafting fault introduced by
the amendment, not a shortfall in the work.

Rewording a gate so that something passes is the one move this project forbids
outright, so it is not done here on tier 1's own authority. The proposal, for
the owner: clause (iii) applies to the **XML** build only; for the ``noxml``
build the required observation is that it **does** print the diagnostic, which
is the positive control the phase already treats it as. Nothing that was proven
becomes unproven; an unsatisfiable clause becomes a satisfiable one that tests
the same fact.

The item's opening verb, "**confirmed** on a Windows runner", also uses a word
the project forbids elsewhere about Windows binaries.

.. _status-p05-findings:

Four findings from Phase 05 that outlive it
============================================

* **A redundant "correct" final value masks every wrong value before it.** The
  downloader ended each transfer by re-reporting the final byte count. Harmless
  and redundant -- and it meant a loop reporting wrong numbers throughout still
  ended on the right one, so any check of the end state passed. That is exactly
  why an injected resumed-progress defect survived 338 tests while
  ``lastByteCount()`` stayed correct. Removed rather than argued equivalent.
  **Phase 08's stage progress and Phase 13's provenance viewer are in its
  path.**
* **A fixture contains what the rule needs; real data contains what the world
  has.** Asserting an ordering rule against the *shipped* manifest rather than a
  fixture surfaced a defect nobody injected: PDV's 99 MB zip and the converter
  JAR offered **twice** on Apple silicon, the second labelled
  ``TRANSLATED_ROSETTA_2`` -- a false statement about a Java program.
* **The eleventh shape: a diagnostic that lies about the value it rejected.**
  The guard fires correctly, its arithmetic is mutation-killed, every
  behavioural test passes -- and the message reads ``400 kept plus 600 received
  is -200``, because the assertion stopped at the opening words. It generalises
  to the ``R-PLAT-03`` loader diagnostic, ``R-PERC-10``'s explanation and every
  provenance field a reviewer reads a year later.
* **Five security protections, none of them held in place.** All five XXE
  hardening calls on the parser that reads an attacker-controlled ``.pkg``
  table of contents could each be deleted with the whole suite green. Two were
  *unprovable as written* because they restate JDK defaults. The repair was a
  shape change, not more tests -- ``harden()`` now forces the safe state over a
  caller-supplied factory set to every unsafe value -- after which each of the
  five fails on its own. **A protection that cannot be observed to matter is
  indistinguishable from one that is absent.**

*And a third form of the same green-for-nothing trap:*
``mvn -Dtest='package.*'`` matches zero tests and **exits 0**. Three agents have
now been caught by a ``-Dtest`` expression that selected nothing -- a wrong
separator, a glob, and a missing ``surefire.`` prefix. **Read the ``Tests run:``
line, never the exit code.**

.. _status-injection-from-outside:

The strongest finding of Phase 05: where a useful injection comes from
=======================================================================

Phase 05's orchestrator injected a defect into every unit it signed off, and
reported the pattern rather than only the results:

  **Every injection chosen from inside its own acceptance conditions bit
  immediately. All three that survived came from outside them.**

The surviving three were found by asking a different question. Not *"is this
rule tested?"* — which an acceptance list already answers — but **"what silent
behaviour does this code have that no condition names?"** That is how a
resumed-transfer progress defect survived 338 tests, how a blank-note rejection
survived 108, and how five XXE protections turned out to be individually
deletable with the whole suite green.

**Why this matters beyond one phase.** An acceptance condition is a statement of
what the author already thought of. An injection drawn from that list tests the
implementation against the author's own imagination, and it will nearly always
fail loudly, which feels like rigour and is not. The defects that survive are
the ones nobody wrote a condition for — and the sign-off tier exists precisely
because it can read the *requirement* against the *code* rather than against the
author's list.

This is the practical companion to :ref:`status-tenth-shape`, which established
that coverage and mutation scores are silent about a condition nobody wrote.
Together they say the same thing from two directions: **the gates grade what
exists; a human adversary must supply what does not.**

*Recorded also because of how it was surfaced.* The phase reported the pattern
against itself, unprompted, while handing over — including that the one gate it
widened which found nothing did so because that unit had already pointed PIT at
its own package before being asked. A phase that reports the shape of its own
blind spots is worth more than one that reports a higher score.

.. _status-suite-was-red:

The gate suite was red for three days, and my own control was the reason
=========================================================================

Phase 05's successor orchestrator re-took ``verify-all-gates.sh`` as its first
act and found **10 controls passed, 1 failed** -- not the 11/0 on record. The
recorded figure was taken at ``96e7da4``, before Phase 05's units landed, and
nobody had re-run it since. Two independent faults, and the second is tier 1's.

**Fault 1 -- an assertion that had become false about correct code.**
``assert_pit_killed_everything`` demanded ``killed == generated`` on the clean
tree. Since 2026-09-02 ``cometgui-domain`` contains one **genuine equivalent
mutant** -- ``ToolVersion.compareTo:214``, ``ConditionalsBoundaryMutator``,
where ``index < width`` becomes ``index <= width`` and compares
``componentAt(width)`` as 0 against 0. Phase 05 unit 1's author argued it in the
code and declined the rewrite that would kill it; tier 1 agrees, because
chasing an equivalent mutant with a test is how a suite acquires assertions
that cannot fail. The assertion's own justification -- *"the clean tree does not
meet the gate"* -- was false: the gate is 80% and the module sits at 99.7%.
**A control that fails on correct code is broken, not strict.**

Replaced by something **stricter**: the survivor set must equal a hand-typed
list *exactly*. A new survivor fails; a survivor that moves class or line
fails; and **a listed survivor that is now killed also fails**, which is what
stops the list becoming a drawer that absorbs regressions. Adding an entry to
make a build pass is forbidden in the note above it.

.. _status-red-for-the-wrong-reason:

**Fault 2 -- my census control was failing for the wrong reason, and that is
why nobody noticed.** On 2026-09-02 the per-class census was landed here "with
a control proving it bites". Controls 7 and 8 damage a POM and require
``build.sh`` to reject it **at the census stage, with the census's own
diagnostic**. Instead the build died three stages earlier, twice over: the
sandbox carried no ``manifests/`` (Phase 05 ships ``manifests/tools.json`` as a
resource) and no ``scratch/phase05/artefacts`` (Phase 05's extraction suites
read the real upstream bytes and **fail rather than skip** without them --
deliberately, since "an extraction suite that stops reading the real containers
stops proving anything"). Thirteen tests failed in every sandbox build.

**The controls still went red, so nothing looked wrong.** That is the whole
lesson: **a control that fails for the wrong reason is worth no more than one
that passes for the wrong reason**, and it is harder to see, because red reads
as working. Tier 1 verified the pass on 2026-09-02 and never asked why the
failure was a failure -- the exact distinction it had spent the week demanding
of every tier below it.

Both repaired by carrying the two inputs into the sandbox, under the rule that
was already written there: *the sandbox carries what the build reads as input*.
A precondition now names an absent mirror directly rather than letting it
present as thirteen test failures. Re-run at tier 1: ``37 assertion(s) passed,
0 failed``, with control 8 quoting ``ABSENT   cometgui-domain: compiled, but
missing from jacoco.xml`` and naming ``org.cometgui.domain.secrets.SecretRegistry``
on the census's own line.

*Two smaller findings from the same report, both about believing a signal.* A
liveness check must exclude **defunct** processes as well as the checker: this
host carries 705 zombies, 345 of them named ``java``, so ``pgrep java`` matches
hundreds of processes that exited hours ago. And a background wrapper's
completion notification reports **the wrapper's** exit code, not the wrapped
command's -- the successor's notification said "exit code 0" while the suite
exited 1, and reading only the notification would have reported a green suite.

.. _status-restore-protocol:

The restore protocol has a hole, found by an agent falling into it
==================================================================

The injection protocol says: *restore with* ``git checkout --`` *and confirm
clean -- do not trust your own backup, since running an inject script twice
overwrites it with the injected version.* Phase 05's unit 6 agent followed that
and lost work, then reported it rather than quietly redoing it.

**The hole:** ``git checkout --`` restores the file to **HEAD**, so it is only
safe when everything you want to keep is already committed. The agent was
injecting into a fix that was still **uncommitted**, so the restore discarded
the defect *and the repair together*. It re-applied the fix and re-ran
everything.

**The protocol, corrected, and the order is the whole content:**

#. **Commit the work first.** An injection is a test of committed code; if the
   subject is uncommitted, commit it before injecting.
#. Snapshot the file separately, then inject.
#. Restore **from the snapshot**, not from ``HEAD``, when the working tree
   holds anything the commit does not.
#. Confirm the tree is clean *and* that the marker greps back out at zero.

Both halves of the original warning still stand -- an inject script run twice
overwrites its own backup, and ``git checkout --`` remains the right restore
for a committed subject. What was missing is that the two failure modes have
**opposite** remedies, so the rule cannot be stated as one instruction.

.. _status-wrong-key:

A recurring defect class: a rule keyed on the wrong attribute of the right idea
===============================================================================

Named by Phase 05's unit 6 agent, and hit three times in one module.

* Dedupe keyed on the version **text** rather than the version.
* A tool offered twice on Apple silicon, the second labelled ``TRANSLATED_ROSETTA_2``
  -- a false statement about a Java program.
* The ``R-PLAT-03`` alternatives list keyed on **version** where it meant
  **row**. Comet 2026.02.2 ships two rows on ``macos-aarch64`` -- the native
  build and the x86-64 build ``D-004`` says runs under Rosetta 2 -- so a failing
  native build **filtered out its own sibling** and told the user
  ``Alternatives: none known`` while a working managed build sat in the manifest.

**Why it hides.** The wrong key is always a *plausible* key: version, platform
and URL are each correct for some question. Every existing test passed all three
times, because no fixture varied the one axis where two rows share the chosen
attribute -- which is why both repairs were graded **against the shipped
manifest** rather than a fixture.

**The discipline.** Record in the code which key was chosen *and which were
rejected and why*. Here URL is the key; version is wrong because one version can
be two rows; platform is wrong in the other direction, because one platform
legitimately carries several versions and keying on it would delete every
alternative there is. One exception was left deliberately -- ``StagedToolProbe``
compares versions because it asks "is this the release the manifest pinned?" --
and was flagged upward rather than converted silently.

Phases 08 to 13 are full of the same shape: matching a PSM to a spectrum, a
provenance record to a run, a result row to a filter.

.. _status-red-symmetry:

A red result can be the harness's fault as easily as a green one can be a lie
=============================================================================

Phase 05's successor orchestrator injected a locale defect, the build went red,
and the red was **its own Checkstyle violation** -- a marker comment pushed a
line past 100 characters. Had it read that red as a result, it would have sent
an agent back for something it had not done.

Its own diagnosis is the useful part: *"I have been applying that rule to green
results and had not been applying it symmetrically."* This project has spent
weeks on green results that mean nothing. The mirror case is rarer and costs
someone else's time rather than your own -- a false accusation against a tier
that did its job. **Read why a build is red with the same suspicion you read why
it is green.**

A near-miss of the same family, caught before it did harm: a ``git diff A..B``
over a range that also spanned tier 1's commits made an agent look as though it
had edited files outside its lane. ``git show --stat <commit>`` answers "what
did this change"; a range answers a different question.

.. _status-document-commit-rule:

"Do not write what the build reads" was too blunt, and I broke it twice more
============================================================================

Tier 1 recorded that rule on 2026-09-02 after a phase agent caught it committing
``STATUS.rst`` inside a build window. It then did the same thing twice more, the
second time committing **specification.rst revision 11** about two minutes after
the Phase 05 orchestrator dispatched a live agent. The orchestrator caught it
and, instead of worrying, **checked**: five test files read ``specification.rst``
-- ``SpecificationScenarioCoverageTest``, ``ProvenanceFormatDocumentationTest``,
``FxUiDriver``, ``AccessibleNameEnumerationUiTest`` and a package doc -- and none
keys on the amended section. Confirmed independently at tier 1: the only
``R-PERC-02`` references in source are Javadoc, and the scenario test keys on
*"Component tests with fake executables"*, untouched. **No hazard
materialised.**

**The orchestrator's refinement is better than my rule and replaces it:**

  *A document-only commit into a live tree is cheap to make and cheap to check,
  and the check is the part that keeps getting skipped.*

So the rule is no longer "never write what the build reads" -- which is
unworkable, since ``STATUS.rst`` is the project's live record and holding every
entry until a phase ends is how findings get lost. It is:

#. Prefer a quiet tree.
#. If you commit a document into a live one, **identify what reads it and
   confirm the change cannot reach those assertions** -- by grep, before the
   next build, not after a red one.
#. If a build then goes red somewhere unrelated, **the document commit is the
   first hypothesis, not the agent.** That is :ref:`status-red-symmetry` applied
   to one's own change, and it is the half most easily skipped, because
   suspecting an agent is cheaper than suspecting yourself.

**Recorded three times over because the repetition is the finding.** An
absolute prohibition that is inconvenient enough gets quietly discarded rather
than followed; a cheap check attached to the inconvenient act survives. This
project has now produced the same lesson about locks, about process checks and
about document commits.

.. _status-parallel-locale:

A forward risk: six test classes mutate global JVM state
=========================================================

Phase 05 unit 7 surfaced this rather than changing anything, and it is recorded
because the phase that would be bitten by it is not the phase that wrote it.

Six test classes now call ``Locale.setDefault`` -- five in ``cometgui-provenance``
from Phase 04, and ``SyntheticPinTest.LocaleIndependence`` from Phase 05. They
are **safe today**: no module enables parallel execution and JUnit is sequential
by default, so no two of them can interleave.

**They stop being safe the moment anyone turns parallel execution on**, which is
a natural thing to reach for when the gate suite costs ~50 minutes and is
growing. Two tests setting a different default locale at once would produce a
failure that looks like a locale bug in production code and is not, and it would
be intermittent -- the worst shape to debug. Whoever enables parallelism must
add ``@ResourceLock(Resources.LOCALE)`` to all six in the same change, and
``Locale.setDefault`` is worth grepping for at that moment rather than trusting
this list to still be complete.

Phase 15 owns performance and is the likely place; Phase 14 may reach for it
first.

.. _status-p05-stopped:

Phase 05 stopped after unit 7 (2026-09-03), by owner instruction
================================================================

**Units 1-7 signed off. Nothing landed-but-unsigned.** Every one was signed off
by an orchestrator that read the diff, re-ran the build itself and injected a
defect the unit had not tried; five of the seven were sent back at least once.
``handoffs/PHASE-05-handoff.rst`` is rewritten for a successor.

Gate items **3 and 4 met**; **2 and 8 partial**, proved at the installer and
awaiting the UI; **1, 5, 6, 7** need units 8-10; **9** needs the macOS attempt
(unit 13, authored but not run). Two orchestrators ran the phase; the first
handed over after unit 5 on the owner's instruction, with context spend rather
than context occupancy the trigger.

.. _status-cancel-inside-a-step:

A live defect in signed-off code, found on the way out
------------------------------------------------------

**Reported, not verified.** Unit 8's agent -- whose work was cancelled and
preserved under tag ``phase05-unit8-cancelled`` -- found that **cancelling an
install mid-download reports ``FAILED``, not ``CANCELLED``**, reproduced three
times against the real PDV artefact at 4 MB::

    expected: <CANCELLED> but was: <FAILED>

Nothing translates ``DownloadCancelledException`` into
``InstallCancelledException``, so it exits through ``catch (IOException)``, and
``InstallHandle.cancel()``'s own Javadoc forbids exactly that.

**Why unit 5's sign-off did not catch it, and why the sign-off still stands.**
``FakeFetcher`` ignores cancellation, so cancellation was graded **only at step
boundaries** and never *inside* a transfer. Unit 5's eight-step interruption
proof is sound; the axis it never varied is **where within a step the cancel
lands**. That is this phase's signature hole for the fourth time -- *a rule
graded at one point on an axis it does not depend on* -- and the fourth time it
was found by someone other than the unit that wrote it.

It lands on the 99 MB PDV transfer that unit 10 owns and would have walked into.
**Reproducing it is the first action in the handoff**, before unit 8 is planned.

*Two process notes from the stop.* The unit 8 agent reverted its own ~5000-line
commit and **preserved it under a tag** rather than leaving it to the reflog, on
its own initiative. And its ``git reset --hard`` would have discarded the
orchestrator's uncommitted handoff draft had the two overlapped by minutes:
**an agent reverting its own work and an orchestrator writing a document are not
obviously in conflict, and ``reset --hard`` does not respect the distinction.**

.. _status-negative-search-is-a-signal:

The failure to find anything is the signal
-------------------------------------------

The successor orchestrator's closing observation, and the sharpest statement of
the method this project has produced. In unit 6 it burned **five** injection
candidates drawn from the unit's own acceptance list, **every one already
graded**, before it stopped and asked the different question -- *what silent
behaviour does this code have that no acceptance condition names?* -- which
then found a defect that had survived 944 tests.

  **That failure to find anything was the signal, not the waste.**

An acceptance list that answers every attack is not evidence of strength; it is
evidence that you are attacking along the axes the author already considered.
The moment several candidates come back already-covered is the moment to change
the question, not to conclude the unit is sound. See
:ref:`status-injection-from-outside`.

Open decisions
==============

**No decision is open.** ``D-001``..``D-005``, ``D-007`` and ``D-008`` are
closed in full; ``D-006`` and ``D-009`` are answered with a named, deliberate
deferral each. ``D-009`` is answered **provisionally** -- the wording stands, the
underlying question does not -- and ``D-006`` is **partly** answered: the data
is not redistributed and the local fixture is chosen, but the CI fixture set is
deliberately deferred. **No ``D-`` item has
ever been answered by an agent**, and none may be.

On 2026-08-29 the owner answered ``D-002`` **option C**, the ``D-008``
**tool-distribution** half, and directed that **Phase 01 run without a remote
and accept PARTIAL**. On 2026-08-30 the owner answered the last of ``D-008``:
**CometGUI is published at** ``https://github.com/mriffle/CometGUI.git``.

.. list-table::
   :header-rows: 1
   :widths: 12 46 42

   * - ID
     - Question
     - Blocks
   * - ``D-001``
     - **DECIDED**: derive from CasanovoGUI and release CometGUI under
       **GPL-3.0**. The copyleft commitment is accepted; ``R-SEC-01``'s
       no-copying constraint is lifted.
     - --
   * - ``D-002``
     - **DECIDED, including option C**: no source builds; 3.07.1; and the
       binary comes from the **portable ``noxml`` archive** on every tier-1
       platform, because the pout-XML writer is in every 3.05-3.08 artefact.
       Phase 05 does not implement NSIS or ``xar``/cpio payload extraction.
     - --
   * - ``D-003``
     - **DECIDED (2026-08-30)**: carry three -- **3.07.1** (default for
       Limelight runs), **3.09** (current, no Limelight) and **3.06.5**
       (reach; ``GLIBC_2.14``, the lowest floor in the release history). The
       set is an intent, not a per-platform promise: ``R-PERC-01``'s
       artefact-plus-probe test decides what each machine is actually offered,
       and 3.09 on Linux may end up unoffered.
     - --
   * - ``D-004``
     - **DECIDED**: Percolator runs under Rosetta 2 on Apple silicon.
     - --
   * - ``D-005``
     - **DECIDED (2026-08-30)**: drive PDV properly, as CasanovoGUI does.
       PDV's control server takes only mzTab, and Comet + Percolator does not
       produce it, so **Phase 11 builds an mzTab exporter** governed by a
       fidelity gate (``R-PDV-03``). No PDV fork and no upstream dependency.
     - --
   * - ``D-006``
     - **PARTLY DECIDED (2026-08-30)**: CometGUI redistributes no spectrum or
       FASTA data, which removes the licence risk in every candidate -- Phase
       00 found it lay in vendoring, never in use. The local fixture is the
       Crux K562 smoke-test pair plus the UniProt human proteome, fetched by
       checksum into gitignored ``scratch/``. **Still open: the trimmed-down
       DDA mzML set for CI**, which the owner deferred.
     - 14 (CI fixture only)
   * - ``D-007``
     - **DECIDED (2026-08-30)**: a local fake endpoint is the default and every
       run uses it, so the suite works offline and never depends on a third
       party being up. It validates uploads against the converter's **real**
       XSD, extracted from inside the JAR. A nightly sandbox slot is wired but
       has no endpoint named; it skips with a stated reason rather than passing
       silently. No test ever touches production.
     - --
   * - ``D-008``
     - **DECIDED, all three parts.** GPL-3.0; tool binaries downloaded from
       upstream by pinned URL and SHA-256, never redistributed; and published
       at ``https://github.com/mriffle/CometGUI.git`` (2026-08-30), which may
       move before release but will always be a GitHub repository the owner
       controls.
     - --
   * - ``D-009``
     - **PROVISIONAL (2026-08-30)**: the line stays ``Copyright (C) 2026 The
       CometGUI authors.`` on every source file. The institutional question --
       whether the University of Washington has a claim on work done there --
       is deferred, not answered. Phase 16 must put it back to the owner
       before release, while changing it is still cheap.
     - 16, before release only

Risks currently live
====================

#. **A scientist with a non-ASCII character in a directory name cannot run this
   product, and the obvious fix does not work.** Found by Phase 04 unit 7 on
   2026-08-31 and reproduced independently by the main orchestrator before being
   routed. **Linux: repaired 2026-11-30** (Phase 16 unit 8, ``55e7458``): the
   launcher ``packaging/linux/CometGUI.sh`` exports a UTF-8 locale before the
   JVM starts. That is proved through the installed launcher run from an
   accented folder (smoke checks S12-S14, ``TierBLocaleControlTest``), and
   shown red with the export removed. **macOS and Windows are still open**,
   for Phase 16 units 9 and 10, which need runners.

   Where no ``LANG``/``LC_ALL`` is exported, the JDK reports::

       file.encoding    = UTF-8
       native.encoding  = ANSI_X3.4-1968
       sun.jnu.encoding = ANSI_X3.4-1968

   ``sun.jnu.encoding`` is what the JDK uses to turn a Java string into a
   filesystem path, so::

       Path.of("/data/protéomique/x.mzML")
         -> java.nio.file.InvalidPathException: Malformed input or input
            contains unmappable characters: /data/prot?omique/x.mzML

   and the identical call under ``LANG=C.UTF-8`` returns the path unharmed. This
   happens **before any CometGUI code runs**, so no downstream handling recovers
   it. It sits squarely in the Definition of Done -- "a scientist on a clean
   supported computer ... chooses real spectra and a FASTA" -- and non-ASCII
   paths are named explicitly in the specification's own fake-executable list
   ("paths containing spaces and Unicode"). Phase 03's gate item 4 requires them
   to work.

   .. warning::

      **The obvious remedy is inert, and it fails silently.** Adding
      ``-Dsun.jnu.encoding=UTF-8 -Dfile.encoding=UTF-8`` to the ``jpackage``
      java-options **does not work**. Measured::

          java -Dsun.jnu.encoding=UTF-8 -Dfile.encoding=UTF-8 ...
            sun.jnu.encoding = ANSI_X3.4-1968     <- flag ignored
            PATH FAILED      = InvalidPathException

      The JVM resolves ``sun.jnu.encoding`` from the process environment
      **before** system properties are applied, so the flag is accepted without
      error and changes nothing. ``-Dfile.encoding=UTF-8`` appears to work only
      because it was already UTF-8, which makes the pair look half-effective.
      Adopting it would produce a clean build, a green gate and a product that
      still cannot open an accented path -- **a remedy that cannot work,
      accepted because nothing goes red.** That is this project's signature
      defect relocated from a test into a fix.

   **What actually works, verified:** the process environment, set *before* the
   JVM starts -- ``LC_ALL=C.UTF-8`` or ``LANG=C.UTF-8``. The requirement is
   therefore "the launcher starts the JVM in a UTF-8 locale", which is a
   **launcher and packaging** problem and cannot be expressed through
   ``--java-options``.

   **Owners.** Phase 16 owns the packaged launcher and should carry this beside
   the ``--enable-native-access=ALL-UNNAMED`` item Phase 02 left it. Phase 14
   owns proving it: a CI runner that does not export a UTF-8 locale silently
   skips the coverage a user's machine needs, so the harness must assert the
   locale rather than inherit it. Phase 04 handled it honestly in-phase -- one
   path test aborts with a diagnostic naming the encoding rather than pretending
   to pass, which is the single skipped test in that module.



#. **Percolator 3.07.1 is the product's default, installed from the portable
   ``noxml`` archive** -- resolved 2026-08-29 (``D-002``, including option C).
   The owner ruled out source builds and required published binaries on all
   three tier-1 platforms; 3.07.1 (``rel-3-07-01``, 2024-06-20) is the newest
   release meeting both. What changed on 2026-08-29 is *which artefact*: the
   pout-XML writer is present in every published 3.05-3.08 build, both twins,
   all three platforms, so the product takes the portable zip and Phase 05
   never writes the NSIS or ``xar``/cpio extractors. Residual risk is now two
   named, bounded engineering items rather than a strategy question: **no
   portable archive ships the XSD companions** (fetch them from the matching
   ``noxml`` ``.deb`` or ``.pkg``), and **the Windows portable zip is the bare
   ``percolator.exe``** and needs a Visual C++ runtime the NSIS installer ships
   and the zip does not. The accepted trade is unchanged: 3.07.1 predates
   3.08's I-spline PEP default and the PEP-greater-than-1.0 fix, carried as
   advisories (``R-PERC-11``).

#. **A capability probe that greps ``--help`` is invalid, and this is not
   optional.** The XML and ``noxml`` twins print identical help text, both
   listing ``-X`` and ``-Z``. ``R-PERC-02`` needs a **functional** probe: run
   the binary over a synthetic PIN of at least 64 target and 64 decoy rows and
   inspect the file it writes. A smaller fixture makes a fully capable binary
   abort on "median decoy score <= score at 1% FDR" and produces a false
   negative. ``scripts/feasibility/probe_xml_capability.py`` is wrong for
   exactly this reason -- it reports "NOT XML-capable" for a binary whose XML
   the Limelight converter consumed -- and must not be copied into the product.

#. **Licensing is settled and is no longer a risk.** CasanovoGUI published
   GPL-3.0 mid-phase; the owner decided on 2026-08-29 that CometGUI is
   **GPL-3.0** and derives from it. Apache-2.0 dependencies (Comet,
   Percolator, the Limelight converter) are compatible in that direction, and
   the bundled Liberica JRE is GPLv2 **with the Classpath Exception**, which
   permits the combination. What remains is compliance work, not choice:
   the ``LICENSE`` file (Phase 01), derivation notices (Phase 02),
   ``docs/citations.rst`` attribution, and a source-availability mechanism
   (Phase 16, dependent on the open publication half of ``D-008``). One cheap
   follow-up: ask the CasanovoGUI authors to confirm the grant covers the
   repository's existing history, since it carries a merged outside
   contribution.
#. **Upstream drift.** PDV moved 2.6.0 -> 2.7.0 between the first and second
   drafts of the specification on the same day. Phase 00 re-verifies
   everything; phase 15 adds the CI job that catches it thereafter.
#. **Percolator's own XSD rejects Percolator's own output.** The shipped
   ``percolator_out.xsd`` fixes ``majorVersion`` at ``2``; the 3.07.1 binary
   writes ``3``. Verified at sign-off -- validating correct output against the
   shipped schema produces ``cvc-complex-type.3.1``. ``R-TOOL-02`` installs
   those XSDs, so any phase that validates against them will fail on good
   data.

#. **No Windows or macOS execution is possible in this environment.** Every
   non-Linux capability verdict in the project is currently inference from
   byte markers. This is the single largest gap in the evidence base and it
   will persist until either a remote enables Windows CI (``D-008``) or a
   person runs the 15-minute checklist in
   ``docs/feasibility/windows-artefact.rst``.

#. **Toolchain installed project-locally.** No longer a risk: Liberica JDK
   25.0.4.1+1, Maven 3.9.16 and OpenJFX Monocle live under ``tools/`` with
   checksum-pinned provenance in ``docs/feasibility/toolchain.rst``. Nothing
   was installed on the host. Two carried findings: **``jpackage`` strips the
   runtime's ``bin/java``** (verified -- the app image has no ``bin``
   directory at all), which matters because CometGUI must launch the Limelight
   converter JAR; and the pinned JDK ships no Monocle and this host has no
   fonts, so a ``Scene`` with any control dies on ``fontFactory is null``
   unless both are supplied.

.. _status-p05-resumed:

Phase 05 resumed at unit 8 (2026-09-17), by owner instruction
=============================================================

The owner restarted the phase on 2026-09-17: *"restart Phase 05 at unit 8"*.
It had been stopped after unit 7 on 2026-09-03 by instruction, not by a
problem, and nothing had moved in the fourteen days since
(:ref:`status-p05-stopped`).

**One phase orchestrator, freshly spawned, and it is the only phase live in
this tree.** That is the owner's rule of 2026-08-31
(:ref:`status-one-phase-at-a-time`) and nothing about a resumption relaxes it.
It is the third orchestrator this phase has had; the second wrote
``handoffs/PHASE-05-handoff.rst`` for exactly this moment and is not available
to answer questions.

Briefed by ``handoffs/PHASE-05-RESUMPTION-BRIEF.rst``, which is tier 1's and
not the phase's to edit. What tier 1 put in it beyond the read order:

* **The starting sequence is the handoff's own**, not a new one: decide the
  ``phase05-unit8-cancelled`` tag (read it, do not build on it); **reproduce
  the cancellation defect before planning unit 8**
  (:ref:`status-cancel-inside-a-step`) -- it is reported, not verified, by
  anyone including tier 1, and a failure to reproduce is itself a finding;
  then take a baseline with ``scripts/build.sh`` and
  ``scripts/verify-all-gates.sh``.
* **Units run 8, 9, 10, 13, 11, 12, serially**, in the predecessor's order and
  under its numbering. No positive argument exists that any two cannot
  collide, so none is offered.
* **Four standing tier-1 directions**, restated so they are not re-opened: the
  ``ToolOffer`` download-size gap is fixed in unit 8; the cancellation defect
  is fixed or explicitly routed in unit 8, graded *inside* a transfer and not
  only at step boundaries; additive registration of unit 12's
  ``scripts/verify-install-gates.sh`` in ``verify-all-gates.sh`` is approved,
  never lowering a floor; and **nothing is added to the pinned survivor set in
  ``scripts/verify-test-gates.sh`` to make a build pass.**
* **Unit 13 stops at tier 1's edge.** The macOS runner is reached by tier 1
  pushing and dispatching, as it was for Windows; the orchestrator authors the
  unit, proves what it can locally and escalates. Its negative control is
  mandatory, and a control that does not bite is reported as "this check
  cannot go red", never as a pass.
* **The owner's build-economy rule of 2026-09-17** is carried in: the baseline
  is taken once, and a documentation-only or CI-script-only change is verified
  by the check that can go red for it rather than by a 23-minute full build.
  Project rule 6 is satisfied by verifying what changed, not by re-running
  everything.

**Expected grade remains ``PARTIAL``**, and the orchestrator was told so before
it planned anything. Gate item 9 needs macOS and no macOS binary has ever been
executed anywhere in this project.

Nothing Java-side moved while the phase was stopped, which is worth recording
because it is what makes the handoff's figures still describable as this tree:
the last commit touching any ``.java`` file or POM is ``9e38f3b``, and the four
commits after it changed ``STATUS.rst``, ``phases/PHASE-00-feasibility.rst``,
``.github/workflows/windows-percolator.yml`` and two CI scripts. That is a
reason to expect the baseline to reproduce, **not** a reason to skip taking it.

.. _status-pit-threads:

PIT's thread count, and a gate whose reading depends on the weather (2026-09-18)
================================================================================

The owner, twice in two days: *"I do not want to re-run the whole build to test
when we don't need to"* (2026-09-17) and *"We are wasting way too much time
waiting for tests to run. Can we be more granular about this and only run
relevant tests to changes?"* (2026-09-18). Treat build wall clock as a standing
constraint.

**Where the time actually goes, measured on a quiet tree by the Phase 05
orchestrator's own baseline at** ``9167ab5``:

.. list-table::
   :header-rows: 1
   :widths: 40 20 40

   * - What
     - Wall clock
     - Note
   * - ``scripts/build.sh``, all 11 stages
     - 1427 s
     - 3532 tests, 0 failures
   * - -- of which the ``gates`` stage
     - **1056 s**
     - **74% of the build**, almost all of it PIT
   * - ``scripts/verify-all-gates.sh``, 11 controls
     - 3875 s
     - -- of which the ``tests`` control alone is 3271 s
   * - **A full sign-off**
     - **~88 min**
     - Not the ~23 min this file implied before today

So "run fewer tests" was the smaller lever. PIT was configured with
``<threads>4</threads>`` on a **64-core** machine.

What changed
------------

``cometgui.pit.threads`` is now a property. **Its committed default is 4**, so a
CI runner with 2-4 cores behaves exactly as before; ``scripts/build.sh``
computes half the cores, capped at 16 and **floored at 4**, so the computed
value can only ever help. Measured, on a quiet tree, one run each:

* threads=4: ``gates`` **1056 s** (the baseline)
* threads=16: **647 s** -- a **39% cut**, about 7 minutes off every build
* threads=32: **623 s** -- within noise of 16, so the cap is 16. The extra
  concurrency bought nothing and only raised contention.

**This is a wall-clock knob and nothing else, and that was checked rather than
asserted.** Every mutation's class, method, line, mutator, index and status was
compared before and after across all six mutation-gated modules: at threads=16,
**five of six were byte-identical over 2720 mutations**.

.. _status-mutation-drift:

The finding underneath it: the gate is scored on a number that drifts
---------------------------------------------------------------------

The sixth module was not identical, and chasing that is what produced the part
worth keeping.

``scripts/build.sh`` scores the 80% gate on ``status='KILLED'`` **alone**::

    killed="$(grep -c "status='KILLED'" "${pit_xml}" || true)"
    ...
    if [ "${score_x10}" -lt 800 ]; then   # fails the stage

**PIT itself counts** ``TIMED_OUT`` **as detected.** So a mutant that sits on
the KILLED/TIMED_OUT boundary moves the *gated* number in the failing direction
whenever the machine is busier, while PIT's own verdict on it does not change.

A handful of mutants in ``cometgui-process`` and ``cometgui-install`` sit
exactly there, and were seen to move:

* ``RunningStage.isAlive:99`` -- ``KILLED`` <-> ``TIMED_OUT``
* ``StageRunner.startStage:198`` -- ``TIMED_OUT`` <-> ``KILLED``
* ``StreamPump.run:96`` -- ``SURVIVED`` <-> ``KILLED``
* ``cometgui-install`` -- 1294 vs 1295 killed, which is the **fourth**
  observation of a drift the phase had already recorded three times

**It is not caused by the thread count, and a first pass wrongly concluded that
it was.** A single-module run at threads=4 reproduced the baseline byte for
byte, which looked like proof; a full reactor run with ``cometgui-process``
pinned back to 4 threads drifted anyway, **and took ``cometgui-install`` with
it**. The single-module control was too clean an environment to show the
effect. Concurrency raises the frequency; it is not the cause. A pin written on
the strength of the wrong conclusion was removed rather than left in with a
rationale that had been falsified.

**Nothing is at risk today** -- the tightest margin is ``cometgui-process`` at
90.2% against an 80% floor -- but this is a gate whose reading depends on load,
and it will bite when a module is near the floor. **Whether ``build.sh`` should
count ``TIMED_OUT`` as detected, the way PIT does, is a gate-semantics decision
and is deliberately NOT taken here.** It is recorded so it is decided rather
than discovered.

One concrete test gap fell out of it: ``StreamPump.run:96`` is
``while (read >= 0)``, and the surviving mutant makes it ``while (read > 0)``.
Those differ **only when** ``read()`` **returns 0** -- an
``InputStreamReader`` decoding a multi-byte character split across a read
boundary. ``StreamPumpTest`` has eleven tests and none forces that, so the
mutant is killed by accident of stream chunking or not at all. That belongs to
whoever owns ``cometgui-process``.

``scripts/dev-verify.sh``: the inner loop
-----------------------------------------

New, additive, and **not a gate**. It maps the current diff to the Maven modules
it can break, runs those with their dependencies and dependents and no
``clean``, and routes a documentation-only change to the Sphinx gate without
starting Maven at all. ``--mutation`` adds incremental PIT using a history file
under ``_build/``.

Selection is precisely how a check stops being *reached*, so it is built against
that: it prints what it did **not** run, refuses to be selective when the root
``pom.xml`` changed (exit 3), and treats a Maven run that exits 0 having
executed **zero** tests as RED (exit 4). Freshness is judged against a marker
file touched at the start of the run, not against the clock.

Two false positives in its collision guard were found **by running it** and
fixed: ``build\.sh`` also matches ``docs-build.sh``, and matching whole command
lines matched stale shells that merely *mentioned* the path. A third gap was
found the hard way -- it called the tree quiet at 01:26:08 while
``verify-all-gates.sh`` still had 173 seconds to run, and a timing taken across
that overlap had to be thrown away. It now scans argv token by token, excludes
its own ancestry, and treats the gate harnesses as builds, because a suite that
builds is a build.

**The boundary does not move.** A unit is signed off, and a phase gate graded,
by ``scripts/build.sh`` and ``scripts/verify-all-gates.sh`` run in full on a
quiet tree. What changes is that nobody pays 88 minutes after every edit.

.. _status-p05-stopped-again:

Phase 05 stopped a second time (2026-09-18), mid-unit-12, by owner instruction
==============================================================================

The owner stopped the phase on 2026-09-18, first asking that it finish unit 12
and then revising that to stopping immediately. Both agents were stopped
cleanly: the phase orchestrator, which was waiting for unit 12's commit, and
the unit 12 agent, whose last words were *"I have every injection reconnoitred
and biting. Now I'll write the harness."*

**What the phase achieved between 02:53 and 13:50.** Five units accepted --
8 (``7bab20d``, one round), 9 (``1f35c25``, two rounds), 10 (``437ba32``),
13 (``ca33d0d``) and 11 (``9a33bb4``) -- each signed off by an orchestrator
that read the diff, re-ran the build and injected a defect the unit had not
tried. The cancel-mid-download defect inherited from the first stop was
**reproduced** (``68f182d``) **and fixed inside unit 8**. Unit 13 was accepted
explicitly as *authored and never run*, with **gate item 9 recorded NOT MET**
rather than allowing an unrun check to read as a pass.

**What is NOT true, and must not be allowed to drift into being true.** Tier 1
**has verified none of units 8 through 13**, and **has not re-run the phase exit
gate**. The phase was stopped before it reported, so the sign-off that normally
follows never happened. The gate table in
``handoffs/PHASE-05-handoff.rst`` is the phase's own record, faithfully
transcribed by tier 1 and **not a tier-1 verification**. Phase 05 is therefore
**INCOMPLETE and UNSIGNED**, not PARTIAL -- PARTIAL is a grade, and no grade has
been awarded.

**Unit 12's draft is preserved off** ``main``. 640 lines of
``scripts/verify-install-gates.sh``, at tag ``phase05-unit12-unfinished``,
unread and unrun, following the precedent set for the cancelled unit 8 so that
unsigned work does not accumulate in the tree.

Three tier-1 debts carry forward, none of them the phase's to pay: the **macOS
runner** for gate item 9, the **~88-minute phase sign-off**, and the
**``TIMED_OUT`` counting decision** (:ref:`status-mutation-drift`).

Handoffs written at tier 1 because the phase could not write its own:
``handoffs/PHASE-05-handoff.rst`` (rewritten for a successor) and
``handoffs/SESSION-08-main-orchestrator.rst``.

.. _status-comet-2603:

Comet 2026.03.0 becomes the default (2026-10-04)
================================================

Asked whether to start Phase 07, the owner replied: *"Yes, let's support the
latest version of comet."* Recorded as ``D-010``; specification revision 12
makes 2026.03.0 the default verified version and keeps 2026.02.2 in the
release matrix (tier 1's reading -- the owner can overrule the second half).

**Why it is not a version bump.** Tier 1 read the upstream release
(2026-10-01) before planning. It adds ``^``/``$`` protein-terminus residue
codes to ``variable_modNN``; rejects position fields 2026.02.2 accepted; makes
AScorePro with ``variable_mod10``..``15`` an error; changes
``index_search_type`` (``-p`` stops writing it, ``-q`` writes ``-1``);
fixes the reading of ``add_U_selenocysteine``; errors on undefined enzyme
numbers; and moves ``.idx`` to format v5. Each lands in Phase 06's model,
which Phase 07's editor is built on -- the modification editor must offer
``^``/``$`` only where the selected version accepts them.

**Ordering.** One orchestrator at a time: the intake work package first, then
Phase 07. Its gate (eight items, ``handoffs/COMET-2026-03-BRIEF.rst``) asks for
the registry entry from bytes downloaded and hashed, real ``-q``/``-p``
fixtures, a per-version drift test, round trip, **version-scoped validation
agreed with the real binary case by case**, migration from 2026.02.2 and
2024.01.0 accepted by the binary, the reference, and mutation evidence. Tier 1
runs the full build and gates once, at its exit.

Housekeeping done in the same session: the phase board's 05 and 06 rows, stale
since their sign-offs, now carry their grades; the specification's missing
revision-11 history row was added.

.. _status-p16-signed:

Phase 16: documentation and release qualification (signed off 2026-12-07)
=========================================================================

**PARTIAL.** Brief ``handoffs/PHASE-16-BRIEF.rst``; handoff
``handoffs/PHASE-16-handoff.rst``; work log ``handoffs/PHASE-16-worklog.rst``.
Twenty-six phase orchestrators, units 1 to 16m, from ``c54ba43``'s successor
to ``9945d0bc`` (product), and tier 1's page corrections at ``58af1caf``. The
engineering work is finished. What remains is the owner's (below). Version
1.0.0.

**Exit gate** (tier 1's grades; the evidence is in the work log, *The exit
gate -- proposed grades*, re-checked by tier 1 as stated):

#. Documentation build, link check, Read the Docs -- **PARTIAL.** The
   strict build passes with 0 warnings and the link check passes honestly
   (no link skipped; 429 and 503 never a pass). No Read the Docs project
   is connected, so the hosted build is unseen (the owner's).
#. Traceability -- **PARTIAL.** 100 ``R-`` rules all implemented by a
   phase. 80 ``AC-``: 61 automated, 8 human sign-offs to come
   (``AC-REL-02``, ``-03``, ``AC-UX-01..06``), **11 unmet**
   (``AC-TST-01``, ``-03``, ``-05``, ``-07``, ``-10``, ``AC-RES-10``,
   ``AC-INS-02``, ``-07``, ``-09``, ``AC-DOC-01``, ``-02``), each with its
   note on what is missing. ``AC-TST-10``'s nightly half is among the
   unmet.
#. A clean machine per tier-1 platform -- **NOT MET** (the owner's real
   installs). The automated half is PARTIAL. Release run 17: Linux Tier B
   45 passed, 0 red. Windows and macOS pass ``freshHome`` and ``launch``
   and stop at the "two installs" wait (unit 10c's named remainder).
#. Checksums, SBOM, licence audit -- **PARTIAL.** Release run 17 kept all
   three packages with ``SHA256SUMS`` and the SBOM (7 days, expiring
   2026-12-13 ~23:53 UTC). **Tier 1 downloaded all three and every file
   verified with** ``sha256sum -c``. The Linux tarball carries
   ``LICENSE`` and ``THIRD-PARTY-NOTICES.txt`` (checked by tier 1), the
   others on the runner. The OSV scan passed on all three. Not yet
   published, and the audit is unsigned (the owner's).
#. ``D-001`` -- **MET as a decision** (GPL-3.0, 2026-08-29). The owner
   confirms it before any public redistribution (``AC-REL-02``).
#. Six UX activities -- **NOT MET** (the owner's). All six are prepared,
   none run. An agent review, labelled as such, found AR-01..AR-07.
   AR-02..AR-07 are fixed. AR-01 and OB-01 are recorded for the owner's
   sessions.
#. No quarantine; every release gate passes -- **PARTIAL.** The quarantine
   register is empty. Pull-request run 10 succeeded in all ten jobs
   (10,923 tests, 0 failures; 47 PIT packages, 0 below 80%). Release run
   17 is at its expected ends: Linux at sign/notarise (exit 70 by design;
   no signing infrastructure), Windows and macOS at the "two installs"
   wait.
#. The CI fixture -- **MET.**
#. The Windows RAW smoke test -- **MET** (``AC-TST-11``: nightly
   47292791191 green against reviewed goldens, 47292794543 red on a
   planted defect).

**Tier 1's run at** ``58af1caf`` (the product at ``9945d0bc``, which
release run 17 and pull-request run 10 tested, plus records and three
corrected sentences):

* ``scripts/build.sh``: **11/11 stages OK in 9352 s**. The reactor took
  52 min. PIT graded 47 packages, 47 at or above 80%, 0 below.
* ``verify-all-gates.sh``: **27 of 27 controls passed, 0 failed, in 104
  min**. ``notices`` (17) is new. Floors: ``workflows`` 75 (floor 73),
  ``traceability`` 15, ``hardening`` 39, ``pipeline`` 41,
  ``provenanceui`` 100, ``e2e`` 53, ``manifest`` 43, ``tests`` 87.
* The whole run took 02:10 to 06:31 UTC on 2026-12-07.

**Tier 1's own checks:**

* Release run 17 (``47718563739``) and pull-request run 10
  (``47718564357``) were re-read from each job's log. The branches differ
  from ``9945d0bc`` only by their trigger lines.
* ``release_notices.py``: the LICENSE comparison was disabled. Red: the
  self-test case "(ii) LICENSE altered by one byte" was MISSED (1 of 20
  not graded as expected). Restored, ``sha256sum -c`` OK.
* ``CometPepXmlRepair``: the strict decoder was set to REPLACE instead of
  REPORT. Red: ``CometPepXmlRepairTest`` failed 19 of 26. Restored,
  ``sha256sum -c`` OK.
* The three release artefacts were downloaded and verified, as above.

**Rulings on the twenty-sixth orchestrator's escalations:**

* ``unmet`` is allowed against a phase in progress. It never counts as
  met.
* The stale "never run" sentences about the DOS read-only branch were
  corrected by tier 1 (``58af1caf``).
* Carried as follow-ups, not changed:

  * the link check's retry count for 429/503 is uncapped while each wait
    is under 600 s (the 600 s limit bounds the whole run);
  * an anchor on a page Sphinx cannot decode passes;
  * ``e2e`` control P does not require check 5d's and check 10's
    self-test lines;
  * some codes and ids are still shown beyond those ruling 5 named.


**What only the owner can do** (the work log's list, with exactly what to
do):

#. The six UX sessions, with AR-01 and OB-01.
#. Real installs on clean Mac and Windows computers.
#. The licence audit's decisions and sign-off (``licence_audit.rst``; the
   WiX/MS-RL question with the MSI's Binary table).
#. Confirm ``D-001`` before any public redistribution.
#. Connect Read the Docs and read its first build.
#. Mark the CI checks required on ``main``.
#. Publish the release artefacts within 7 days of a release run
   (``releasing.rst``).
#. Signing and notarisation, if wanted.

.. _status-p15-signed:

Phase 15: version matrix, performance and hardening (signed off 2026-11-07)
===========================================================================

**PARTIAL.** Brief ``handoffs/PHASE-15-BRIEF.rst``; handoff
``handoffs/PHASE-15-handoff.rst``; work log ``handoffs/PHASE-15-worklog.rst``.
Twelve units, ``c54ba43`` to ``9c35e46``, and one tier-1 repair. ``D-014``
and ``D-015`` are implemented. Then **paused by the owner**.

**Exit gate.**

#. Version matrix -- **met on Linux.** 11 combinations RUN-PASSED, 0
   RUN-FAILED, 14 UNAVAILABLE (Intel macOS Comet, ``D-011``; Linux 3.09 as a
   managed install, ``D-003``), 36 UNVERIFIED (every macOS, Windows and
   aarch64 row; Thermo RAW).
#. Mutation -- **met.** 47 critical packages, each at or above 80% with
   ``TIMED_OUT`` counted and named; lowest ``tools.pdv.derived`` 89.7%. No
   forbidden survivor. ``org.cometgui.workflow.*`` is not a target (``D-016``).
#. Determinism -- **met on Linux.** Repeats and thread-count variations
   agree; each field allowed to differ is tied to a Comet or Percolator
   source line; no numeric tolerance.
#. Performance -- **PARTIAL.** 16 thresholds, each seen red, and this host's
   baseline. There is no dedicated performance runner, so that half is
   unverifiable; a runner with no baseline exits 4, never green.
#. Manifest job -- **met.** Downloads every pinned artefact and member and
   reads each tool's releases list.
#. Flakiness policy -- **met** after the tier-1 repair below. Quarantine
   register empty.

**Tier 1's run at** ``9c35e46``: ``scripts/build.sh`` 11/11 in 8635 s;
``verify-all-gates.sh`` (4 jobs) **24 of 24 in 95 min** (``hardening`` 35,
``manifest`` 30 and ``flakiness`` 40 new; ``tests`` 68 in 5535 s); version
matrix with ``COMETGUI_MATRIX_FIXTURE=scratch/fixture`` GREEN, as above.
Whole run about 4 h.

**Tier 1's own checks:**

* ``ToolOffer``: a ``FAILED`` offer allowed with no reason. Red:
  ``ToolOfferTest.requiredWhenFailed``. Restored, ``sha256sum -c`` OK.
* ``ZipArchiveReader``: the extra-field bounds check removed. Red:
  ``ArchiveEdgeCasesTest.aZip64SizeFieldThatOverrunsItsExtraField``.
  Restored, ``sha256sum -c`` OK.
* Manifest verifier, over a copy of ``tools.json`` with three checksums
  changed by one hex digit (a record sharing its URL with four others, a
  companion member, an archive member): all three named, ``UPSTREAM CHANGED
  -- 3 changed``, exit 1.
* Flakiness check, nine violations in exported copies: an unregistered
  ``@Disabled``, a rerun count in ``.mvn/maven.config`` and an ignored
  failure were red. **Four shapes passed:** ``mvn test || mvn test``;
  ``bash scripts/build.sh || bash scripts/build.sh``; ``if mvn test; then
  break; fi`` on one line inside a loop; ``mvn test && exit 0`` inside a
  loop.

**The tier-1 repair** (commit after ``9c35e46``). The harness-retry scan now
catches all four, and ``scripts/build.sh`` and ``dev-verify.sh`` count as
test runners. The clean tree stays green; no message that only names
``mvn`` after ``||`` is flagged. Four self-test cases were added, each red
on the old scan. Floor 40 to 44. Rerun: ``flakiness`` 44 in 42 s, ``docs``,
``shell``, ``hardening`` and ``build.sh --only workflows`` green.

**Decisions.** Tier 1 confirms P15-1 (a critical package is the Java package
of each mutated class) and P15-4 (goldens hold derived results from the local
fixture, keyed by its digest). Raised for the owner: ``D-016`` (mutation-test
the workflow module?) and ``D-017`` (are workflow and results core domain
logic?). ``D-006``'s CI fixture is still open. *Since, 2026-11-12:* the owner
decided ``D-016`` (option B), ``D-017`` (option A) and ``D-006``'s CI half
(the K562 pair, as it is); all three are to be implemented in Phase 16.

**Nightly.** The Phase 15 stubs are replaced. The real-data half of four jobs
(large dataset, determinism, performance, Windows RAW) still exits 70, now
naming ``D-006``; the nightly stays red until a CI fixture exists.

**Residue, for Phase 16** (product changes unless marked):

* The product does not check the merged-PIN row count.
* PSM identifiers carry the absolute run path.
* Keyboard navigation in the Results run chooser opens every run it passes.
* Retained GUI heap grows about 0.6 MiB per run opened.
* The probe's message for a non-zero exit omits the status, so a failed
  install's reason does too; the reason is also lost on restart.
* ``CometCapabilityProbe`` leaves workspaces in ``/tmp`` under PIT.
* ``SecretToolCredentialStore`` does not cancel ``secret-tool`` when
  interrupted.
* ``ZipArchiveReader`` throws an unchecked exception on an extra-field
  length past the directory.
* Test: ``KeyboardOnlyNavigationUiTest`` fails on a machine with Comet in
  the application-data folder.
* Six acceptance criteria keep a "planned, phase 15" entry for their unmet
  halves (AC-TST-01, -02, -03, -10, -11, AC-RES-10); Phase 16 re-homes them.
* Platform: nothing ran on macOS or Windows.

.. _status-fix-build-time:

Between Phases 14 and 15: the gate run's wall clock (signed off 2026-11-05)
===========================================================================

One tier-1 fix agent, brief ``handoffs/FIX-BUILD-TIME-BRIEF.rst``, work log
``handoffs/FIX-BUILD-TIME-worklog.rst``. Owner, 2026-11-05: *"Do the first
two fixes now, before Phase 15. Those changes are fine for this system, but
remember on GitHub CI we only have 2 or 4 cores."*

**What changed.**

* **Fix 1, the** ``tests`` **harness.** Controls 7 and 8 no longer run the
  whole ``scripts/build.sh`` twice in their sandbox. ``build.sh``'s gates
  stage is split, statement for statement, into its evidence census and its
  PIT half. A new option, ``--gates-census-root DIR``, runs only the census
  over a sandbox. It refuses the repository (by resolved path, from any
  directory), any directory inside it outside ``_build/``, and every other
  option. In that mode only, unbuilt modules are ``NO EVIDENCE`` and evidence
  older than its sources is ``STALE``. A new control C builds the sandbox
  once from sources proved identical to the tree. Floor 37 to 49. Control 6
  now sizes from the sandbox's own PIT baseline, not the working tree's
  (which the E12 repair's partial PIT run had left at 63 of 716 mutations).
* **Fix 2,** ``verify-all-gates.sh`` **runs controls side by side.** The job
  count is ``nproc``-based: **1, serial, at 4 cores or fewer**, otherwise one
  per 8 cores, capped at 4. ``--jobs N`` or ``COMETGUI_GATE_JOBS`` overrides
  it. Grading, floors, summary order and exit code are a serial run's. A
  control that is killed, or whose worker records no exit status, FAILS.
  ``docs``/``traceability``/``pipeline`` and ``sbom``/``depscan``/``pipeline``
  never overlap (they write the same files). ``_build/m2repo``, ``tools/``,
  ``scratch/`` and ``.venv/`` are fingerprinted before and after, and a
  change fails the run.

**Diff read: nothing weakened.** No POM, product code, floor (one raised),
threshold, timeout or survivor changed. Real ``build.sh`` with no options is
byte-identical in output to ``783444e`` (the agent's stub-``mvn`` comparison;
tier 1's real run below). Tier 1 sent back one finding: the self-refusal
compared with the current directory, not the repository (``c9d037c``).

**Tier 1's own checks:**

* The census's ``STALE`` check disabled: the census over the left-behind
  sandbox stopped reporting two stale modules and graded old evidence
  instead. Restored, ``sha256sum -c`` OK.
* ``taskset -c 0-3 ... --only shell``: header ``jobs 1 -- SERIAL``, 30
  controls, PASS.
* ``--jobs 2 --only quality --only provenance`` with the ``provenance``
  harness killed (``SIGKILL``) 45 s in: ``FAIL provenance: exited 137``,
  ``quality`` 42 PASS, run exit 1, shared resources unchanged.

**Tier 1's run at** ``c9d037c``:

* ``scripts/build.sh``: 11/11 in 9353 s.
* ``verify-all-gates.sh``, computed 4 jobs on 64 cores: **20 of 21 in 91
  min** (``tests`` 49 in 5454 s, against 321 min before), all at or above
  their floors.
* **The red:** ``e2e``, 41 of 50. Its clean runs passed. Its three dirty
  runs failed because the Tier A install of Percolator 3.07.1 reported
  ``Failed`` after the whole 946 303-byte download, between 09:05 and 09:07.
  The agent did not reproduce it in 28 concurrent installs (with JFR
  recording every exception), and found no shared cause. The upstream file
  still matches its pinned SHA-256. The unproved inference is a transient
  upstream failure. No fix was made; a guessed lock would be no fix.
* Rerun by tier 1: ``--jobs 3 --only e2e,limelight,provenanceui``, all
  green -- ``e2e`` 50, ``limelight`` 130, ``provenanceui`` 96, shared
  resources unchanged. **21 of 21.**

**Residue, for Phase 15:**

* A failed tool install records no reason (``ManagedToolManager`` discards
  the exception), which is why the red above cannot be named. Product
  change; not in this brief.
* ``PercolatorCapabilityProbeTest.theWorkspaceIsCleanedUp`` counts every
  ``cometgui-percolator-probe-*`` directory in the shared ``/tmp``, so a
  concurrent probe can move it; 21 such directories are left in ``/tmp`` by
  a build. Test change.
* ``tests`` control 5 still sizes from the working tree's ``cometgui-ui``
  ``jacoco.xml``.
* No CI workflow calls ``verify-all-gates.sh`` yet; called with no options on
  a 2- or 4-core runner it runs serially.

.. _status-fix-p14-p15:

Between Phases 14 and 15: E12, a run without its record is not a success (signed off 2026-10-30)
=================================================================================================

One tier-1 fix agent, brief ``handoffs/FIX-P14-P15-BRIEF.rst``, work log
``handoffs/FIX-P14-P15-worklog.rst``. Owner: *"fix the E12 bug"*.

**What changed.** ``RunExecution.finish`` is the only code that seals a run.
It now writes the seal first and decides the outcome after it. That covers
three paths: the ordinary run and its retry, the Percolator rerun, and the
Limelight section's rerun. Limelight's conversion does not seal, so it needed
no change.

If ``provenance.json`` or ``provenance.rst`` cannot be written:

* The run ends ``FAILED``, a cancelled run included. If ``provenance.json``
  was written but ``provenance.rst`` was not, ``provenance.json`` is
  rewritten as failed.
* The reason names the record and the system error. It is recorded in the
  result, in ``run.json`` and in the event's message, as far as the disk
  allows.
* Every tool output stays on disk with its recorded digest.
* The interface says "The run failed: <reason>", and the stepper, Results and
  Provenance all show the run as failed.
* If ``run.json`` cannot be written either, a reopened project lists the run
  as interrupted, never as completed.

``run.json`` gains schema version 3, a per-attempt ``reason``. It is written
only when an attempt has a reason; every other run is byte-identical to
before. Specification revision 21 writes all of this into ``R-PROV-05`` and
the workflow state model.

**Diff read: nothing weakened.**

* One existing test asserted SUCCEEDED for exactly this case. It was replaced
  by two that assert FAILED.
* Two view-model tests that pinned the old wording were updated.
* Three "newer version refused" tests moved from version 3 to 4, because 3 is
  now readable.
* ``scripts/e2e/failure-paths.toml`` gained eight test IDs and lost none.
* No POM, floor, PIT setting or harness changed.
* One Phase 14 test, ``RealAwkwardPathRunTest#longPaths``, no longer depends
  on JUnit's random directory name. Its assertion is unchanged.

**Tests:**

* ``SealFailureRunTest`` (3): the real Comet + Percolator 3.07.1 run and the
  real rerun, plus the case where ``run.json`` is unwritable too.
* ``FileSizeLimitRunTest#theRecordRefusedForWantOfRoom``: ``RLIMIT_FSIZE``
  lowered at the seal.
* ``SealFailureUiTest`` (3, GUI).
* ``EngineEdgeTest`` +2 and ``SealFailureWordsTest`` (5).
* Module totals: domain 1230, workflow 1038, ui 1286, app 583; 0 failures.
* The agent's PIT run on the changed classes: 115 of 115 killed on
  ``RunExecution`` after its last fixes.

**Tier 1's run**, at ``35f5b2e`` on a quiet tree: ``docs``, ``traceability``,
``quality`` 42, ``shell`` 30, ``provenance`` 24, ``workflow`` 110,
``percolator`` 109, ``results`` 100, ``limelight`` 130, ``provenanceui`` 96 and
``e2e`` 50. **11 of 11**, in 2 h 42 min. The full build and the ``tests``
harness wait for Phase 15's exit gate, by the owner's build-economy rule.

**Tier 1's own injections**, none of them the agent's, each restored and
verified with ``sha256sum -c``:

* ``run.json``'s writer dropping the reason: ``RunJsonTest`` red, 2 failures
  and 5 errors of 1038.
* ``provenance.json`` not rewritten as failed when only the report fails:
  ``EngineEdgeTest.anUnwritableReportFailsTheRunAndTheRecordSaysSo`` red,
  ``expected: <FAILED> but was: <COMPLETED>``.
* The reason left out of the event log's ``run.finished``: 4 of 1038 red, all
  three ``SealFailureRunTest`` real runs among them.
* The run's outcome text not saying "failed":
  ``RunViewModelTest.provenanceFailureStated`` red, and in the launched
  application ``SealFailureUiTest.theRunSectionSaysFailed`` red.

**Accepted by tier 1:**

* A cancelled run whose seal fails ends ``FAILED``.
* A report failure fails the run too.
* The order of writes is seal, then ``run.json``, then event.

**Residue:**

* Under the file-size limit the event log is already larger than the limit,
  so its last events cannot be written. The result and ``run.json`` still
  state the reason.
* The reopened run's summary word is E14's ("running"), still open.

.. _status-p14-signed:

Phase 14 signed off PARTIAL (2026-10-25)
========================================

Ten units (1, 2, 2b, 3, 4-7, 8a, 8b, 9, 10) were all accepted by the phase
orchestrator. It stalled once, waiting on a report that could not arrive, and
was resumed by tier 1 from its commits. Record:
``handoffs/PHASE-14-worklog.rst`` and ``handoffs/PHASE-14-handoff.rst``.

**What exists.** An end-to-end tier under
``cometgui-app/src/test/java/org/cometgui/app/e2e/``:

* **Tier A** drives the real application in-process.
* **Tier B** drives the installed archive in another process, through a
  loopback-only test bridge attached with ``JAVA_TOOL_OPTIONS``.

Both run the canonical scenario on the ``D-006`` local fixture: tools
installed from an empty cache, a real Comet + Percolator search, filtering, a
spectrum, conversion and upload to the ``D-007`` fake, provenance checked
against the disk with the test's own digests, and a relaunch. They also run
the no-XML scenario. The test computes its own counts and digests from the
raw files.

The supporting pieces:

* a failure-path map with a checker that re-reads the specification;
* a no-fixed-sleep check over bytecode and source;
* ``scripts/package/build-app-image.sh``, ``install-archive.sh`` and
  ``smoke-installed.sh``;
* ``release-no-test-bridge.sh``, now a real release step;
* a new harness, ``scripts/verify-e2e-gates.sh`` (``e2e``, 50 controls, floor
  50, about 21 minutes).

**Gate items** (proved on Linux x86-64):

* 1, Tier A: 23 of 23.
* 2, Tier B: 24 of 24, read-only, no Java on ``PATH``, UTF-8 asserted in the
  launched process. Step 25 is partial because PDV cannot draw on this host,
  which has no system libX11 (E6).
* 3, the no-XML scenario: 15 of 15 and 16 of 16. "Comet was not rerun" is
  proved from the disk.
* 4, failure paths: all 25 mapped to passing tests. Disk-full is simulated
  with a file-size limit, and long paths are tested on Linux only.
* 5, the three injections: all red.
* 6, no fixed sleeps: met.
* 7, the bridge-absence check: met. It rejects all ten bridge-included
  variants.

**Product repairs made here:**

* E3: the listener that tells the sections about an install was held only
  weakly, so it went silent after a garbage collection.
* E4: the converter's identity probe ran with an empty environment and could
  not open its JAR under a non-ASCII home.

**One POM change:** ``cometgui-workflow``'s surefire sets a UTF-8 locale, as
``cometgui-process`` already did. The test still asserts the encoding and
fails without it.

**Tier 1's exit-gate run**, at ``df3d3ce`` on a quiet tree:

* ``scripts/build.sh``: 11/11 in 8505 s.
* The other twenty controls, in 190 minutes, all at or above their floors:

  - ``e2e`` 50 (new)
  - ``provenanceui`` 96
  - ``limelight`` 130
  - ``pdv`` 107
  - ``results`` 100
  - ``percolator`` 109
  - ``workflow`` 110
  - ``paramui`` 87
  - ``params`` 109
  - ``install`` 95
  - ``provenance`` 24
  - ``shell`` 30
  - ``quality`` 42
  - ``pipeline`` 25

* ``--only tests``: 37 assertions in 19 242 s.

**21 of 21**, in 10 h 52 min. The orchestrator's own first ``tests`` run had
failed once, on a GUI test that clicked Install while the Tool Manager was
re-reading its rows. It was repaired in ``52ebab1`` by waiting for the control
to be shown and enabled. That is a test change, with no assertion relaxed.

**Diff read: nothing weakened.**

* ``verify-all-gates.sh`` changed additively (``e2e``).
* No floor, threshold, PIT setting or survivor changed.
* ``FxUiDriver``'s methods moved, unchanged, into a new supertype,
  ``RemotableUiDriver``.
* The traceability map lost only ``planned`` entries now answered by tests.
* The five CI stubs still exit 70 and now say what each waits for.

**Tier 1's own injections**, none of them among the harness's, each restored
and verified with ``sha256sum -c``:

* E4 undone (the identity probe given an empty environment):
  ``LimelightConverterIdentityTest.theCommand`` red, ``expected:
  <{LANG=C.UTF-8}> but was: <{}>``.
* E3 undone (the row listener registered on an unheld view):
  ``InstallReachesTheSectionsUiTest.anInstallAfterACollectionReachesRunAndPercolator``
  red.
* The relaunched application restoring the peptide filter from the PSM
  field of ``view-state.json``: Tier A's real run, ``relaunch`` red on its
  own oracle, ``the peptide filter ==> expected: <0.02> but was: <0.005>``,
  with the peptide counts wrong. The other 22 steps stayed green.

**Grade: PARTIAL**, on platform. All seven items are met on Linux x86-64,
with nothing packaged or run on macOS or Windows. Item 2's drawing step is
not provable on this host.

**Accepted by tier 1:**

* P14-1: the phase document's ``src/test/e2e/`` is read as the e2e package
  tree.
* P14-4: Tier A relaunches in-process; Tier B does a real process restart.
* P14-11: the bridge is attached to the unmodified image through
  ``JAVA_TOOL_OPTIONS``, which ``release-no-test-bridge.sh`` guards.

**For the owner** (no ``D-`` item is open):

* **E12 (serious).** A run is recorded SUCCEEDED with no provenance record
  when finalisation cannot write it. Tier 1 recommends a between-phase repair
  before Phase 15.
* **Specification versus product.** In each case either the specification or
  the program changes:

  - E1: Run does not install missing tools; the Tool Manager does.
  - E2: there is no project chooser; the product uses its default project.
  - E5: Comet's default of five results per spectrum is refused by the
    Limelight converter. *Ruled by the owner 2026-11-26: the product drops
    the repeated row, which is Comet's, before Percolator (specification
    revision 22,* ``R-CMT-06``; :ref:`status-p16-pickup`, *item 1).*

* **Smaller product defects:**

  - E7: a failed start leaves an invisible process.
  - E8: an unrepresentable ``XDG_DATA_HOME`` is dropped silently. This goes
    with Phase 16's launcher repair.
  - E9: install failures never say why.
  - E10: Comet's real 511-byte path limit is not what the pre-run check
    enforces.
  - E11: the stepper shows Percolator "Running" after a Comet failure.
  - E13: a stale-lock takeover is never shown.
  - E14 and E15: interrupted runs are labelled "running" and cannot be
    retried.

* **Owners to settle.**

  - The five stubs waiting on ``D-006``'s CI fixture and Phase 16's
    packaging: ``release-e2e-canonical``, ``release-e2e-limelight``,
    ``release-e2e-noxml``, ``release-smoke`` and ``nightly-gui-tests``.
    They are kept with PHASE-14.
  - ``AC-INS-01`` and ``AC-TST-05``, still "planned, Phase 14": macOS and
    Windows, and an item-by-item audit of the GUI list. The learned-weights
    chart that list names does not exist.

* **The ``D-007`` nightly sandbox** is wired and red while unconfigured. The
  upload key has no route into CI, because workflows may not reference
  ``secrets.``.

**Residue carried forward:**

* Tier B's runtime-module list is checked only by Tier B.
* The orchestrator signed units off on ``mvn test`` rather than ``verify``,
  which missed nine SpotBugs findings in test code. They were repaired, and
  later sign-offs ran ``verify``.

.. _status-p13-signed:

Phase 13 signed off PARTIAL (2026-10-17)
========================================

Eight units (1, 2, 3, 3b, 4, 5, 6, 7), all accepted by the phase orchestrator;
five sent back once when one of its own injections stayed green, and each
returned with the test that catches it. The orchestrator was stopped midway by
an API usage limit on 2026-10-14 and resumed on 2026-10-16 without loss.
Record: ``handoffs/PHASE-13-worklog.rst`` and ``handoffs/PHASE-13-handoff.rst``.

**What exists.** A Provenance section that opens any run -- finished, failed
or cancelled -- and shows its summary, tools (version, path, both digests,
capabilities, artefact identity, release tag), every input and output with
both digests and a fresh comparison against the file on disk, one command per
process (one Comet command per spectrum file), parameters with their origin
and the presets applied, the timeline, logs and warnings, with partial outputs
marked. Copy MD5, SHA-256 or command; open a file's folder; export JSON or
RST, both rendered from the one loaded model. New warnings in the record: a
capability the manifest claims and the probe did not find, and Comet's known
advisories. New harness ``scripts/verify-provenance-ui-gates.sh``
(``provenanceui``, 96 controls, floor 96, about 21 minutes).

**The Windows question** (design decision P13-1, accepted). The viewer reads
``provenance.json`` whole and closes it before parsing, holding no watcher or
handle (proved here through ``/proc/self/fd``). Phase 04's
``AtomicDocumentWriter`` now retries a rename refused with
``AccessDeniedException`` or a bare ``FileSystemException`` -- 10 attempts,
2130 ms in all -- and nothing else; every attempt renames the same complete
file, so a reader still sees only a whole document, and the worst case is a
clean failure to write, never a torn file. The same code runs on every
platform and is tested here; **which exceptions Windows raises, and whether
its holders let go within the bound, remain unverified.** Specification
revision 20 writes this into ``R-PROV-05``.

**Gate items, proved on real runs** (Comet 2026.03.0, Percolator 3.07.1 and
the converter installed by the product into an empty cache;
``RealProvenanceGateTest`` computes its own digests and reads both exports
with its own readers): 1 -- 28 files and 6 logs recomputed from disk match,
and every file under ``outputs/`` is listed; 2 -- every tool matches the tool
cache's install records and an independent hash; 3 -- one Comet command per
spectrum file, the displayed command equal to the argument array, Copy read
back from the clipboard; 4 -- a real failed run (Comet exit 134 on a damaged
spectrum file) and a real cancelled run both open with partial outputs marked
(a run killed before sealing was proved on a hand-built directory only); 5 --
every JSON fact asserted in its place in the RST; 6 -- five seeded secrets, the
Limelight key among them, in no file under the project and neither export, in
six encodings.

**Tier 1's exit-gate run**, at ``0a289a3`` on a quiet tree:
``scripts/build.sh`` 11/11 in 7794 s; the other nineteen controls in 223
minutes -- ``provenanceui`` 96, ``limelight`` 130, ``pdv`` 107, ``results``
100, ``percolator`` 109, ``workflow`` 110, ``paramui`` 87, ``params`` 109,
``install`` 95, ``provenance`` 24, ``shell`` 30, ``quality`` 42,
``pipeline`` 24 (3900 s, its link check slow); ``--only tests`` 37 assertions
in 18 530 s. **20 of 20**, about 11 hours in all.

**Nothing weakened:** no test assertion removed, no test disabled, no
assumption added, no POM, PIT configuration, module edge or schema changed;
the traceability map lost only ``planned`` entries now answered by tests;
``verify-all-gates.sh`` changed additively; the accessible-name floor rose
from 174 to 209.

**Tier 1's own injections**, upstream modules installed fresh, tests counted,
each restored and verified with ``sha256sum -c``, none of them among the
harness's own:

* a file missing from disk reported as matching the record -- **2 of 1010**
  workflow tests failed, in ``DiskVerificationTest``;
* a parameter set by a preset recorded as set by the user -- **9 of 1010**
  failed, among them ``RealCometRunTest.originsAndPresetInTheRecord`` on the
  real Comet run;
* the rename retried on every file-system error, including those waiting
  cannot fix -- **7 of 709** provenance tests failed,
  ``AtomicDocumentWriterRetryTest.nonRetryableIsAttemptedOnce`` in each case.

**Grade: PARTIAL**, on platform: all six items met on Linux x86-64; nothing
ran on macOS or Windows, and the Windows rename behaviour above is reasoned,
not observed.

**Settled by tier 1:** design decisions P13-1 (above), P13-4 as amended
(parameter names travel in settings values, since 39 Comet names hold
upper-case letters settings keys cannot), P13-9 (a manifest/probe
disagreement is a claimed capability the probe did not find, one direction
only) and P13-10 (the real-run gate tests live in ``cometgui-app``) accepted.

**For the owner** (no ``D-`` item; nothing blocks):

* **A secret typed as a Comet parameter value** goes verbatim into the
  archived ``comet.params``, because ``AC-PRV-04`` requires that archive to be
  the exact file Comet ran, which ``R-SEC-03`` would otherwise forbid. Tier 1
  recommends keeping the exact archive; the user page says so.
* The build-time question, which now also covers ``workflow.provenance`` as a
  PIT target.

**Residue carried forward:** the Limelight server's wrong-key refusal quotes
the key's first two characters, which reach the upload log and ``events.log``
-- redact that one message (Phase 12's P12-20 passes the server's words
through); surefire writes nested test classes' reports under the outer
class's name, so older harnesses that select several nested classes of one
class may grade an overwritten report (``CompatibilityActionTest`` is one) --
to be audited; ``pdv`` control 5b failed once on observer timing and passed on
rerun and in this run; Replace is offered after any refused export, though
pressing it writes nothing; the run list does not refresh after a Limelight
compatible rerun.

.. _status-fix-p12-p13:

Between Phases 12 and 13: the Tool Manager's thread, the ``tests`` preflight (signed off 2026-10-13)
=====================================================================================================

One tier-1 fix agent, brief ``handoffs/FIX-P12-P13-BRIEF.rst``:

* ``ToolManagerViewModel.refresh()`` starts tool processes -- each installed
  tool's version check, now including ``java -jar`` for the Limelight
  converter -- on the JavaFX application thread, so the window can stall on
  every refresh. They move off it, with a test that fails if a process is
  started there.
* ``scripts/verify-test-gates.sh``'s preflight refuses to start without the
  host ``gcc`` and ``/usr/bin/timeout`` (the real-PDV tests need both) and the
  pinned importer JAR under ``scratch/limelight-upload-spike/artefacts``.

**Signed off by tier 1 on 2026-10-13 at** ``a50ce58``. Work log:
``handoffs/FIX-P12-P13-worklog.rst``.

* **What changed.** ``refresh()`` reads the port on the background executor
  and applies the answer on the interface thread; a row keeps its identity and
  any running install, an older read that finishes last is dropped, and a read
  that fails leaves the rows and says why. The ``ToolManager`` port's javadoc,
  which had promised ``offers()`` was safe on the JavaFX thread, was corrected.
  The preflight now refuses, naming what is missing, without ``timeout`` or
  ``gcc`` on ``PATH``, when ``gcc`` cannot build the xkbcomp shim, or when the
  importer JAR is missing or differs from the SHA-256 pinned in
  ``FakeLimelightServerTest.java``. ``PATH`` rather than ``/usr/bin/timeout``,
  because that is how the tests find it.
* **Diff read.** No POM, floor, PIT setting, survivor or harness changed.
  Four tests were adjusted to the asynchronous refresh with their assertions
  unchanged; one (``ProgressReachesTheInterfaceThreadTest``) was strengthened
  because it had gone blind to ``install`` control 4's defect after the fix.
* **Gates, re-run by tier 1:** ``--preflight`` passes; ``docs`` 1,
  ``traceability`` 8, ``quality`` 42, ``shell`` 30, ``install`` 95 and
  ``paramui`` 87 -- 6/6 PASS in 53m29s. ``paramui`` because it grades
  ``AccessibleNameEnumerationUiTest``, which now waits for the tool list.
* **Tier-1 injection:** the read put back on the calling thread. cometgui-ui:
  7 of 787 failed (all six ``ToolManagerRefreshThreadTest`` and one
  ``NoManagedBuildViewModelTest``); cometgui-app's
  ``ToolManagerRefreshThreadUiTest`` failed naming the converter's ``java
  -jar ... --version`` started on the JavaFX application thread, 2 of 3
  launches. Restored, ``sha256sum -c`` OK, clean module reinstalled. The agent's
  own three injections and targeted PIT (60 of 63 killed, every mutant in new
  code) are in its work log.
* Also corrected by tier 1: ``docs/developer/results_model.rst`` said
  ``--preflight`` ran only the large-fixture checks.
* **Not run:** ``build.sh`` and ``--only tests``, by the brief; both run at
  Phase 13's exit gate.

.. _status-p12-signed:

Phase 12 signed off PARTIAL (2026-10-13)
========================================

Nine units, all accepted by the phase orchestrator; one sent back once (it had
added a second Percolator XML reader), and one repair of the orchestrator's
own. Record: ``handoffs/PHASE-12-worklog.rst`` and
``handoffs/PHASE-12-handoff.rst``.

**What exists.** The pinned Limelight converter, run through the one process
service and judged by its output alone -- it exits 0 with no arguments --
against the XSD read from its own JAR, with the PSM count compared and the
checksums recorded in ``events.log``. A Limelight section that says, before
any attempt, when the run's Percolator wrote no XML and offers Phase 09's
compatible rerun (Comet is never rerun) or, where no managed build exists,
local registration. Upload through CometGUI's own client of Limelight's
submit-import protocol, so the key is never on a command line: the
destination shown first, nothing sent until Send, plain http refused except
to this computer, the key in the OS keychain or held for the session. Tests
talk only to a local fake that validates uploads against the converter's
schema, behind a JVM-wide guard that keeps them on loopback. New harness
``scripts/verify-limelight-gates.sh`` (``limelight``, 130 controls, floor
130).

**Tier 1's exit-gate run**, at ``3d6723a`` on a quiet tree, every
prerequisite present: ``scripts/build.sh`` 11/11 in 8090 s; the other
eighteen controls in 152 minutes, ``limelight`` 130, ``pdv`` 107,
``results`` 100, ``percolator`` 109, ``workflow`` 110, ``paramui`` 87,
``params`` 109, ``install`` 95, ``pipeline`` 24; ``--only tests`` 37
assertions in 18 716 s. **19 of 19**, about 10 hours in all.

**Nothing weakened:** no test deleted or disabled, no assumption added, no
POM or PIT configuration changed; the two assertions removed were count
updates (event types 10 to 16); ``verify-all-gates.sh`` changed additively.

**Tier 1's own injections**, upstream modules installed fresh, tests counted,
each restored and verified with ``sha256sum -c``:

* plain http allowed to any host -- **1 of 1122** tools tests failed,
  ``LimelightServerTest.plainHttpOnlyToLoopback``;
* the Limelight XML's PSM count capped at 101 -- **4 of 1122** failed, among
  them ``LimelightConverterRealTest.aRealConversion`` on the real converter;
* the configuration-time decoy-import check skipped -- **1 of 917** workflow
  tests failed, ``LimelightConversionsTest.gate8DecoyImportAgainstANoDecoyRun``.

**Grade: PARTIAL**, on platform: all eight items met on Linux; nothing ran on
macOS or Windows, and the Linux keychain path was tested against a stand-in
for ``secret-tool``.

**Settled by tier 1:** design decisions P12-5 (conversion and upload are
user-started and recorded in ``events.log``), P12-14 (our own upload client),
P12-18 (the converter reads a copy of the Percolator XML with the run's
directory removed from its PSM ids, both files hashed), P12-19 (http only to
this computer) and P12-20 accepted. **Specification revision 19** records
the submit key's limits (no import log, project by identifier), that the
rerun refuses rather than rerunning Comet, provenance in ``events.log``, and
session-only keys where there is no keychain.

**Found, and fixed next** (:ref:`status-fix-p12-p13`): the Tool Manager
starts processes on the interface thread on every refresh -- older than this
phase, made worse by it; and the ``tests`` preflight does not check for the
host ``gcc``, ``/usr/bin/timeout`` or the pinned importer JAR.

**Residue carried forward:** ``org.cometgui.workflow.limelight`` (and
``workflow.pdv``) are not PIT targets -- part of the owner's build-time
question; an upload cannot be cancelled once sent; the rerun takes the
Percolator section's current settings, as no reader for a run's archived
settings exists yet; the opt-in ``UpstreamInstallUiTest`` (123 MB from
GitHub) should run in the nightly; two injections stayed green on redundant
second layers (a decoy recount, the upload log's own redaction).

.. _status-p11-signed:

Phase 11 signed off PARTIAL (2026-10-11)
========================================

Nine units, all accepted by the phase orchestrator, with one repair of its
own (a stale "arrives in phase 11" note). Record:
``handoffs/PHASE-11-worklog.rst`` and ``handoffs/PHASE-11-handoff.rst``.

**What exists.** PDV 2.7.0 installed on first use through the Tool Manager,
cancellable and never holding up a search; the selected PSM's annotated
spectrum drawn with PDV's command-line figure mode and judged by parsing the
PNG; a live PDV window (``denovo-gui`` on an ephemeral loopback port) that
follows the Results selection; every launch recorded as ``pdv.launched`` in
the run's ``events.log`` -- JAR SHA-256 and manifest version -- before the
process starts, with an architecture rule forbidding any other launch path.
At its centre, an mzTab exporter that transcribes Percolator's and Comet's
values and refuses, naming the PSM, anything it cannot represent, proved by
an independent fidelity suite with its own readers. The controller and the
``denovo-gui`` command derive from ``Noble-Lab/CasanovoGUI``, recorded per
``D-001``. New harness ``scripts/verify-pdv-gates.sh`` (``pdv``, 107
controls, floor 107).

**Tier 1's exit-gate run**, at ``2770967`` on a quiet tree, every prerequisite
present and the large fixture regenerated: ``scripts/build.sh`` 11/11 in
7187 s; ``--only tests`` 37 assertions in 16 073 s; the other sixteen controls
in 142 minutes, ``pdv`` 107, ``results`` 100, ``percolator`` 109,
``workflow`` 110, ``paramui`` 87, ``params`` 109, ``install`` 95.
**``pipeline`` went red** on one thing: the nightly link check found the PDV
paper's DOI broken -- the publisher answers every automated request with 403,
though the DOI is correct (checked against Crossref). Tier 1 kept the DOI as
citation text and linked the free PubMed Central copy, which the check
reads; nothing exempted. Re-run: ``pipeline`` (0 broken), ``docs``,
``traceability`` **passed. 18 of 18.**

**Nothing weakened:** no test deleted or disabled, no assumption added, no
floor lowered, no PIT configuration changed; one POM gained a dependency
(``cometgui-tools`` on ``cometgui-results``, so that the exporter reads
Percolator tables through the one reader); ``verify-all-gates.sh`` changed
additively.

**Tier 1's own injections**, upstream modules installed fresh, tests counted,
each restored and verified with ``sha256sum -c``:

* the mzTab's flanking residues swapped -- **8 of 970** tools tests failed,
  among them all three independent fidelity suites;
* charge written one too high, only above 3+ -- **5 of 970** failed, e.g.
  ``K562FidelityTest.charge`` ("6670 compared, 305 failed") and the real-PDV
  observer test;
* the launch record dropping its last argument while keeping the count --
  **7 of 786** workflow tests failed, e.g.
  ``PdvLaunchesTest.theRecordPrecedesTheStart``.

**Grade: PARTIAL**, on platform alone; all eight items met on Linux.

**Settled by tier 1:**

* **P11-12 accepted.** PDV selects only the first mzTab row for any one
  ``spectra_ref``, so its MGF holds one exact copy of the producing spectrum
  per PSM row. The cost, about 1.8 GB of MGF per million PSMs, is recorded.
* **P11-16 accepted.** PDV's API cannot report what it shows, so item 5's
  "displayed spectrum changes" is proved by running PDV's unmodified code in
  the test JVM and reading what it drew; the production window is proved
  through the API's answers. Recorded as a limit of the evidence.
* **Specification revision 18** brings the PDV text into line: mzXML is
  refused before launch; the live window reads a generated mzTab and MGF;
  the controls live in the Visualisation section; launch provenance is in
  ``events.log``.

**Residue carried forward:** ``org.cometgui.workflow.pdv`` and
``ui.viewmodel.visualisation`` are not PIT targets (joins the owner's
build-time question); the ``tests`` preflight does not check for the host
``gcc`` and ``/usr/bin/timeout`` that the real-PDV tests need;
``EngineStep.LAUNCH_PDV`` is declared and unused; ``database`` fields are
null in the mzTab; the bind-race relaunch is proved against a fake only; the
derived controller's timing code is 69 % KILLED-only (the owner's
``TIMED_OUT`` question); this container keeps ``<defunct>`` Xvfb processes
because its PID 1 does not reap them.

.. _status-fix-p10-p11:

Between Phases 10 and 11: ``D-011`` A, the preset review, a preflight (2026-10-10)
====================================================================================

One tier-1 fix agent, four commits:

* ``c96722c`` -- ``D-011`` option A. The false 2026.02.2 macOS x86-64 Comet row
  is removed (the agent re-read all four macOS files: Mach-O ``cffaedfe``, CPU
  type ``0x0100000C``, arm64). Local Comet registration did not exist -- only
  Percolator's -- so it was built (``LocalCometRegistration``, through the
  existing banner check and probe, never claiming Thermo RAW), with
  ``ToolManager.noManagedBuild()`` explaining any tool the manifest has no
  runnable row for here, driven by the missing rows alone. Apple silicon is
  unchanged in effect; Linux aarch64 now also says why it has no managed
  Percolator.
* ``bf1a5b6`` -- the owner's preset review: Phospho carries Comet's documented
  H3PO4 neutral loss (``79.966331 STY 0 3 -1 0 0 97.976896``); one Acetyl per
  release (``n`` form for 2026.02.2, ``^`` for 2026.03.0). Before dropping the
  ``n`` form from 2026.03.0 the agent ran the real 2026.03.0 binary with each:
  3637 hits both, 61 acetylated both, pepXML differing only in date, base name
  and the echoed parameter.
* ``8b330f1`` -- ``scripts/verify-test-gates.sh`` refuses to start without
  Phase 10's large fixture (its pinned SHA-256s, read from the one place they
  live) or the K562 Percolator 3.07.1 outputs; each new refusal shown on a
  symlinked copy.
* ``d15da09`` -- ``paramui`` control 2a's expected failure text updated for the
  new Phospho tuple; the control still requires its injection to fail.

**Tier 1's sign-off:** diff read -- no POM, no floor, no test removed; install
control 16 now proves "native build first" on a synthetic sibling row instead
of the removed false one, still graded on its injection. ``--only docs
traceability install params paramui`` **5 of 5 passed**. Tier 1's own
injection -- Phospho's neutral loss back to 0.0 -- failed 2 of 2117
``cometgui-params-comet`` tests (``ModificationPresetsTest.theBundledPresets``);
restored and verified. **Specification revision 17** amends the macOS x86-64
row. ``D-011`` option D -- asking UWPR/Comet for an Intel build -- is the
owner's.

.. _status-p10-signed:

Phase 10 signed off PARTIAL (2026-10-10)
========================================

Twelve units -- 1-11 and ``D-013``, which tier 1 added mid-phase on the
owner's decision -- all accepted by the phase orchestrator, with three repairs
of its own where an injection first stayed green. Record:
``handoffs/PHASE-10-worklog.rst`` and ``handoffs/PHASE-10-handoff.rst``.

**What exists.** The results model and screen, built on Phase 09's parsers and
filters (extended, not copied): a store that switches to disk-backed paging,
PSM and peptide tables with independent inclusive 1% q-value filters and a
source-file column, missing q-values as their own category, exports with a
sidecar recording run ID, cutoffs and before/after counts, and the learned
weights view; a generated 1,000,000-row performance fixture (checksums pinned).
``D-013``: ``--no-analytics`` on every Percolator run. New harness
``scripts/verify-results-gates.sh`` (``results``, 100 controls); ``percolator``
floor 94 to 109.

**Tier 1's exit-gate run**, at ``8f424d0`` on a quiet tree, the large fixture
regenerated first and checked against its pinned SHA-256: ``scripts/build.sh``
11/11 in 6114 s; ``--only tests`` 37 assertions in 14096 s; the other sixteen
controls passed (``results`` 100, ``percolator`` 109, ``workflow`` 110,
``paramui`` 87, ``params`` 109, ``install`` 95, ``pipeline`` 24). **17 of 17.**

**Nothing weakened:** no test deleted or disabled; the assertions removed were
count updates for the new capability (11 probe runs to 12, probe generation 2
to 3); one POM dependency added so export reuses the one JSON and provenance
writer; floors only rose.

**Tier 1's own injections**, tests counted, restored and verified:

* the 0.01 cutoff made exclusive -- **326 of 1310** results tests failed, e.g.
  ``QValueFilterTest.tally``;
* missing q-values classified as failing -- **275 of 1310** failed;
* ``--no-analytics`` never passed -- **16 of 592** tools tests failed, e.g.
  ``PercolatorCommandRealBinaryTest.percolator3071WithXml`` on the real binary.

**Grade: PARTIAL**, on platform alone; all eight items met on Linux.

**Settled by tier 1:** the export's filter values are recorded in its sidecar
and as an ``export.written`` provenance event in ``events.log`` --
``provenance.json`` is the run's sealed record and is not rewritten; accepted
as meeting ``R-RES-01``. Percolator ``--help`` launches send no analytics
(read from source).

**Raised with the owner -- build time.** The full exit-gate run is now about 8
hours: ``build.sh`` 102 minutes, of which PIT is 71; ``--only tests`` 235,
because its controls rebuild the reactor repeatedly. The phase escalated that
cutting it needs a POM-level choice, which only the owner may approve.

**Residue carried forward:** ``org.cometgui.results.export.*`` is not in PIT's
targets (part of the build-time decision); the large fixture and
``scratch/scientific-path/percolator-3.07.1`` are prerequisites the ``tests``
preflight does not check; new fixtures lack ``.gitattributes`` rules; the
optional weights chart was not built.

.. _status-p09-signed:

Phase 09 signed off PARTIAL (2026-10-08)
========================================

Nine units, all accepted by the phase orchestrator, plus four of its own
repairs; it ran without stalling. Record: ``handoffs/PHASE-09-worklog.rst``
and ``handoffs/PHASE-09-handoff.rst``.

**What exists.** Percolator, chosen by probed capability: the probe extended to
every Percolator capability; latest-compatible resolution (newest XML-capable
build with Limelight enabled, newest overall without), re-evaluated when the
stage is toggled, with the skipped version and missing capability named on
screen and in provenance; command construction that emits only observed
options (3.07.1 gets ``-X`` only when Limelight is on; 3.09 never does); a
pre-launch PIN check that refuses zero decoys; output parsers and display
q-value filters (in ``org.cometgui.results``, for Phase 10 to build on); the
Percolator workflow steps and provenance; the compatible-version rerun as a
derived run; the Percolator UI section. New harness
``scripts/verify-percolator-gates.sh`` (``percolator``, 94 controls), floor 94.

**Tier 1's exit-gate run**, at ``6bc3d98`` on a quiet tree, in three jobs:
``scripts/build.sh`` 11/11 stages in 3162 s; ``--only tests`` (run detached:
it now outlasts a two-hour job) 37 assertions in 7395 s; the other fifteen
controls passed (``percolator`` 94 in 628 s, ``workflow`` 110, ``paramui`` 87,
``params`` 109, ``install`` 95, ``pipeline`` 24). **16 of 16.**

**Nothing weakened:** no test deleted or disabled; floors only added or
raised. Two POMs gained only their own module's ``cometgui.mutation.skip=false``
-- switching mutation testing **on** for the two new modules, the documented
mechanism ``build.sh`` requires; accepted as strengthening.

**Tier 1's own injections**, modules installed fresh first, tests counted,
each restored and verified with ``sha256sum -c``, clean modules reinstalled
afterwards:

* a PIN with zero decoy rows let through to Percolator -- 9 failures, e.g.
  ``CometAdapterRealBinaryTest.realPinWithoutDecoys`` and
  ``CometPinValidatorBeforePercolatorTest.zeroDecoysFirst``;
* unobserved capability claims counted by the resolver -- 6 failures, e.g.
  ``PercolatorResolverTest.onlyObserved`` (and the module's coverage check
  refused the build);
* the probe claiming ``XML_OUTPUT`` for every build -- 19 failures, e.g.
  ``PercolatorCapabilityProbeTest.oneRejectedOptionLosesExactlyItsCapability``.

**Grade: PARTIAL.** Items 1-8 met on Linux; item 9 met for parsing, filtering,
provenance and rerun, its export half waits for Phase 10, which re-proves it.
Every item has run only on Linux.

**Specification revision 16** adopts one stream-tagged ``logs/percolator.log``.

**Raised for the owner:** ``D-013`` -- Percolator posts usage analytics to
Google by default, confirmed by tier 1 in the binaries; recommendation: always
pass ``--no-analytics``.

**Residue carried forward:**

* ``.gitattributes`` has no rule for the SHA-256-pinned fixtures, so a Windows
  checkout with line-ending conversion would fail their checks (Phase 15).
* PIT ``TIMED_OUT`` mutants in ``cometgui-workflow`` became KILLED when PIT ran
  only the fast tests: evidence for the owner's ``TIMED_OUT`` question.
* A Mac before 3.07.1 is installed shows Limelight unavailable; the stdout
  weights fallback; no duplicate guard on the rerun action.
* ``tests`` now takes about 123 minutes.

.. _status-d012-signed:

``D-012`` repair signed off (2026-10-07)
========================================

The owner directed: *"Make the spectral library change."* One tier-1 fix
agent, two commits: ``12c4814`` (a new configuration and Reset start with
``spectral_library_name`` empty, origin *CometGUI default*) and ``d6d23a9``
(tier 1's follow-up: a file that does not declare the parameter gets the same
empty value, because the agent showed Comet reads an absent line exactly as an
empty one; a migration lists it as a visible ``ADDED`` entry). The bundled
``comet -q`` files and every Comet fixture are untouched; three migrated
fixtures (product output) were re-pinned, each differing in the library line
alone and each searched by the real 2026.03.0 binary.

**Evidence by execution**, both real binaries: Comet's placeholder exits 1
(``Error (5) - cannot read spectral library file``); empty, and the line
absent, exit 0 with 728 spectra and 3637 hits, identical pepXML. Comet's source
agrees (an empty name disables spectral-library search).

**Tier 1's sign-off:** diff read (no POM, no test deleted or disabled, one
floor raised 55 to 71, real Comet files untouched, all seven fixture
``SHA256SUMS`` verify); ``--only docs traceability params paramui workflow``
**5 of 5 passed** (2779 s); tier 1's own injection -- the single starting-value
read point switched off -- **17 of 2116** ``cometgui-params-comet`` tests
failed, e.g. ``CometParamsParserTest.realDefaultsFile``: expected
``COMETGUI_DEFAULT`` but was ``COMET_DEFAULT``; restored and verified. The full
build and gate run happens at Phase 09's exit and covers this repair too.

**Specification revision 15** records the departure and the new value origin.

.. _status-p08-signed:

Phase 08 signed off PARTIAL (2026-10-07)
========================================

Ten units (1-9 and 7b, added mid-phase), all accepted by the phase
orchestrator; unit 3 sent back once, unit 7 needed one fixture repair. Record:
``handoffs/PHASE-08-worklog.rst`` and ``handoffs/PHASE-08-handoff.rst``.

**What exists.** A real Comet search: the declared step graph and derived run
state; one Comet invocation per spectrum file with its own ``-N`` into the run
directory, bounded in concurrency; pepXML and PIN validation and the PIN merge;
the decoy blocks before Comet starts; the rerun preview; cancellation through
the process service; prerequisite re-hashing; immutable run storage with
versioned ``run.json`` and a project lock; the index step, building into the
project cache, and the index-compatibility check tier 1 assigned (a v4 index is
refused for 2026.03.0 and accepted for 2026.02.2). The editor's Run control is
now real. New harness ``scripts/verify-workflow-gates.sh`` (``workflow``, 110
controls, two version-blind), floor 110; ``paramui`` floor 84 to 87.

**Tier 1's exit-gate run**, at ``796bac6`` on a quiet tree, in three jobs
because the whole no longer fits one two-hour background job:
``scripts/build.sh`` 11/11 stages in 2388 s; ``--only tests`` 37 assertions in
5679 s; the other fourteen controls passed in 5457 s (``pipeline`` 24 steps,
``paramui`` 87, ``workflow`` 110, ``params`` 109, ``install`` 95). **15 of 15.**

**Nothing weakened, checked rather than assumed:** no POM changed; no test
deleted or disabled; ``verify-all-gates.sh`` changed additively and its floors
only rose.

**Tier 1's own injections**, over ``cometgui-tools`` and
``cometgui-workflow`` (1030-1040 tests), modules installed fresh first and
tests counted, each restored and verified with ``sha256sum -c``:

* ``-N`` dropped from the Comet argument array -- 25 failures, including
  ``CometAdapterRealBinaryTest`` (real binary) and
  ``CometSearchCommandsTest.overrideCommands``;
* the PIN merge's feature-column check bypassed -- 7 failures, e.g.
  ``CometAdapterRealBinaryTest.renamedRealColumn`` and ``swappedRealColumns``;
* the FASTA decoy census discarded -- 8 failures, e.g.
  ``PreRunChecksTest.aGoodSearchIsNotBlocked``: expected the census
  ``records=2, decoyRecords=0`` but was ``Optional.empty``.

**Grade: PARTIAL**, on platform alone, as for Phases 03-05: gate items 1
(read-only input), 2 (nothing written outside the run directory) and 7
(descendants terminated) carry no platform qualifier and have run only on
Linux/POSIX. Every item is met there.

**Specification revision 14** adopts the Comet log layout as built: one
stream-tagged ``logs/comet-<nn>.log`` per invocation instead of separate
stdout/stderr files per spectrum (escalation P8-3).

**For the owner -- a product default (escalation 3):** Comet's own default
parameter file, in both releases, names a spectral library that does not
exist (``spectral_library_name = /some/path/speclib.file``), and Comet fails a
run that names a missing library. CometGUI starts from Comet's defaults, so
**every new search is blocked** until the scientist clears that field (unit 7b
blocks it before Comet starts, rather than letting Comet fail). The field's
help text is also wrong for 2026.03.0. Recommendation: CometGUI's starting
configuration leaves it empty, recorded as a deliberate difference from Comet's
default, with the help text corrected.

**Residue carried forward:**

* Add ``org.cometgui.workflow.*`` to the POM's PIT targets; under
  ``build.sh``'s killed-only scoring the engine reads about 82% because of
  timeouts -- part of the owner's ``TIMED_OUT`` question.
* A 2026.02.2 fragment-ion index built with internal decoys searches to zero
  decoy rows; the PIN check catches it, but only after the search (Phase 09
  must not take it as input).
* Phase 02's ``KeyboardOnlyNavigationUiTest`` fails on a machine with Comet
  installed in the application-data folder: a test-isolation defect, tier 1's
  to route.
* Phase 07's ``VariableModificationEditorUiTest`` failed once and passed on
  rerun under ``paramui``: a suspected flaky test.
* ``workflow`` grades cancellation on a fake tool; the real-binary cancel test
  exists but is not a harness control.
* No retry after an application restart; index mode is not offered in the
  interface.
* ``tests`` now takes 95 minutes (66 at Phase 07).

.. _status-p07-signed:

Phase 07 signed off PASSED (2026-10-06)
=======================================

Ten serial units, all accepted by the phase orchestrator; units 3, 6 and 7
each sent back once. The orchestrator did not stall this time. Record:
``handoffs/PHASE-07-worklog.rst`` and ``handoffs/PHASE-07-handoff.rst``.

**What exists.** The Comet parameter editor in ``cometgui-ui``: Essentials,
Advanced and Expert modes; the fifteen-slot variable-modification editor with
release-scoped residue and terminus choices; enzyme, static-modification,
tolerance and range controls; parameter search; presets with a reviewable diff
and subset apply; reset at three levels; workflow-locked outputs with their
reason; the migration review, whose unresolved ``NEEDS_ATTENTION`` entries
block Run; validation at the field, in the summary and by keyboard. The
``Settings`` section is removed from navigation, as decided. New harness
``scripts/verify-param-ui-gates.sh`` (``paramui``, 84 controls, four of them
version-blind), registered with floor 84. Additions to
``cometgui-params-comet`` only; a new ArchUnit rule keeps parsing out of the
UI.

**Tier 1's exit-gate run**, at ``cce00b9`` on a quiet tree:
``scripts/build.sh`` 11/11 stages in 1688 s (UI 508 tests, app 176, 0
failures); ``scripts/verify-all-gates.sh`` 14 of 14 controls passed -- 11 in
the first run, which tier 1's own background job then outlived (a 2-hour cap,
not a failure), and ``install`` (95), ``params`` (109) and ``paramui`` (84,
1698 s) in a second run on the same tree. ``tests`` took 4096 s.

**Nothing weakened, checked rather than assumed:** the only POM change filters
one named resource; ``verify-all-gates.sh`` changed only additively; no test
was disabled or deleted; the assertions removed all belonged to the
``Settings`` section the phase was told to remove.

**Tier 1's own injections**, over the UI and application suites, each landed
(old anchor gone), restored and verified with ``sha256sum -c``:

* the modification editor offers ``^``/``$`` in every release -- 6 failures,
  e.g. ``VariableModsViewModelTest.releaseSwitchWithAChangedReport``;
* the migration review never has an unresolved entry -- 13 failures, e.g.
  ``ParameterSessionTest.editsKeepTheReview``;
* parameter errors never block Run -- 13 failures, e.g.
  ``FieldViewModelTest.distanceBelowMinusTwo``: expected ``true`` but was
  ``false``.

Tier 1's instrument failed once first: the local Maven repository held a stale
``cometgui-params-comet``, the UI did not compile, and zero tests ran. Caught
because the script counts tests rather than trusting the exit code; repaired
by installing the upstream modules before re-running. Shape 6 again, in tier
1's hands.

**Grade: PASSED.** All eight items met. Honest limits the gate does not ask
for: native file dialogs never open under the headless toolkit; only Linux has
run. Items 5 and 6 are met in their present form: no downstream stage can be
disabled until Phases 11/12 exist, so the outputs are always locked; and Run is
also always disabled by "engine not built" until Phase 08, so the gate proves
the *parameter* reasons block it (the third injection above shows that is
tested independently).

**Residue and questions carried forward:**

* **For the owner (a scientist's call):** the common-modification presets'
  non-mass fields -- maximum count 3, Phospho with **no** neutral loss, both
  Acetyl forms on 2026.03.0 -- were chosen by the agent from Comet
  documentation examples. Worth a look before users rely on them.
* The Essentials expected file used by gate item 1 holds a Linux path; Phase
  15's cross-platform run must parameterise it.
* Presets apply from Essentials only; no user presets exist yet.
* The handoff's "ui 822" test count comes from a differently filtered command;
  the canonical build runs 508 UI tests. A reporting discrepancy, not a defect.
* ``paramui`` adds about 28 minutes to every full gate run.

.. _status-comet-2603-signed:

Comet 2026.03.0 intake signed off PARTIAL (2026-10-05)
======================================================

Six serial units, all accepted by the work-package orchestrator; unit 4 sent
back once (its ``--only params`` claim was green, the orchestrator's run showed
control 9 at 75.7% from PIT timeouts -- a real-binary corpus test re-ran 86
Comet searches per mutant; reworked at the root, gate unchanged). The
orchestrator stalled once mid-unit-2, having ended its turn while waiting on a
check that was no longer running; tier 1 found it idle and resumed it. Record:
``handoffs/COMET-2026-03-worklog.rst`` and ``-handoff.rst``.

**What exists.** Comet 2026.03.0 is the default release in
``manifests/tools.json`` (linux x86-64 and aarch64, macOS arm64, Windows
x86-64), 2026.02.2 still offered; real ``-q``/``-p`` fixtures pinned by
SHA-256; per-release parameter overrides, residue alphabet (``^``/``$`` from
2026.03.0 only), rule severities, AScorePro and ``index_search_type`` rules;
a 42-case validation corpus agreed with both real binaries; migration to
2026.03.0 with a report (``CONVERTED``/``NOTED``/``NEEDS_ATTENTION``) whose
migrated files the real binary accepts; harness floors raised -- ``install``
88 to 95, ``params`` 68 to 109.

**Tier 1's exit-gate run**, at ``fab1165`` on a quiet tree:
``scripts/build.sh`` 11/11 stages in 984 s; ``scripts/verify-all-gates.sh``
**13 of 13 controls passed** in 5500 s (``tests`` 37 assertions in 2745 s,
``install`` 95, ``params`` 109). Nothing red.

**Nothing weakened, checked rather than assumed:** no POM changed; every floor
in ``verify-all-gates.sh`` rose; ``verify-test-gates.sh`` gained only a copied
document and two precondition checks (the orchestrator's repair ``af5c45b``,
for a test that reads ``docs/developer/comet_parameter_schema.rst``).

**Tier 1's own injections**, into ``cometgui-params-comet`` over its 1914
tests, each landed once, restored and verified with ``sha256sum -c``:

* ``ResidueAlphabet.accepts`` admits ``^``/``$`` in every release -- 290
  failures, e.g. ``VariableModCodecAlphabetTest.versionScoped``: expected
  ``ValueSyntaxException``, nothing thrown;
* AScorePro's last supported slot raised from 9 to 15 -- 25 failures, e.g.
  ``MigrationTo202603Test.ascoreProIsNotHidden``: expected
  ``[variable_mods.ascorepro_slot_unsupported]`` but was ``[]``;
* ``ValueMigration.matchesValue`` never matches -- 16 failures and 1 error,
  e.g. ``ValueMigrationConversionTest.throughMigration``: expected ``NOTED``
  but was ``CARRIED``.

Also re-checked independently: every Comet fixture ``SHA256SUMS`` verifies;
tier 1 downloaded ``comet.linux.exe`` 2026.03.0 itself -- ``ad93b4cf…``,
7 077 008 bytes, matching the manifest -- and it prints ``Comet version
"2026.03 rev. 0 (fa08489)"``; and read the first bytes of all four upstream
macOS Comet files: every one is Mach-O arm64 (CPU type ``0x0100000C``).

**Grade: PARTIAL.** Items 2-8 met. Item 1 -- a row "for every platform the
manifest already covers" -- cannot be met for macOS x86-64: upstream has never
published an Intel macOS Comet, and the existing 2026.02.2 row so labelled
points at the arm64 file. That is ``D-011``, raised for the owner. The macOS
and Windows rows are, as for every phase so far, never executed.

**Specification revision 13** records what execution established:
``R-PARAM-01``'s counts for 2026.03.0 (118 ``-q``, 95 ``-p``), new
``R-PARAM-13`` (release-scoped modification syntax and rules, ``.idx`` v5,
reviewable migration with blocking ``NEEDS_ATTENTION``), and the macOS
correction. ``R-PARAM-13`` is delivered by Phase 06 as extended, with Phase 07
contributing.

**Residue carried forward:**

* ``D-011`` (Intel macOS) -- the owner's.
* ``R-TOOL-02`` names ``CometWrapper.dll`` as a required Windows companion,
  but ``comet.win64.exe`` references neither wrapper; kept required, which can
  only withhold Thermo RAW, never claim it falsely. A specification question
  for Phase 15.
* The 2026.02.2 Windows row declares no Visual C++ runtime, though its binary
  imports the same four DLLs the 2026.03.0 row declares.
* A migrated ``NEEDS_ATTENTION`` slot holds the slot's default -- for
  ``variable_mod01`` an *active* methionine oxidation -- so it must block a run
  until reviewed; written into Phase 07's brief and ``R-PARAM-13``.
* A distance below -2 migrates to -1; one exclusive-modification edge case
  differs (7265 vs 7263 result lines). Recorded, accepted.
* The "selected index is compatible" check still has no owner; 2026.03.0 reads
  only ``Comet index database v5``.

.. _status-p06-signed:

Phase 06 signed off (2026-10-02)
================================

Dispatched 2026-10-01 with ``handoffs/PHASE-06-BRIEF.rst``; the owner asked
tier 1 to pause once it was green. Eight serial units, all accepted by the
phase orchestrator, one sent back once (unit 4: the parser discarded imported
comments, ``R-PARAM-05``). Every unit was signed off with module-scoped PIT and
at least two production-code injections of the orchestrator's own; the 50-minute
``tests`` control was deferred to tier 1 on the owner's build-economy rule.
Record: ``handoffs/PHASE-06-handoff.rst`` and ``handoffs/PHASE-06-worklog.rst``.

**What exists.** ``org.cometgui.params.comet``: real ``comet -q``/``-p``
fixtures for 2026.02.2 (and a 2024.01.0 fixture for migration), pinned by
SHA-256; the schema and curated metadata for all 118 parameters with a drift
test; typed values for all fifteen variable-modification slots and the enzyme
table; parser, canonical ``Locale.ROOT`` writer and value-origin tracking;
per-field and cross-field validation; presets as deltas, diffs and schema
migration; the generated ``reference/comet_parameters_generated.rst``; and
``scripts/verify-param-gates.sh`` (68 controls, about 4.5 minutes), registered
in ``scripts/verify-all-gates.sh`` with floor 68.

**Tier 1's exit-gate run**, at ``8ffe626`` on a quiet tree:
``scripts/build.sh`` 11/11 stages in 1375 s; ``scripts/verify-all-gates.sh``
11 of 13 controls passed in 4940 s, ``params`` 68 controls in 267 s. Two red,
both fixed rather than waived:

* ``pipeline`` -- the nightly link check reported 57 links "broken", all
  GitHub source citations by line that Phase 06 added (25 "Anchor not found",
  20 504s, 12 429s). GitHub draws line anchors with JavaScript, so the builder
  can never see them. Fixed at ``110229d``: anchors are not checked for
  ``github.com/*/blob/*`` and the URL still is, with fewer workers and a 600 s
  rate-limit wait. Proved on a probe (a real cited line passes; a misspelled
  file and a bogus tag each fail 404). Full check: 198 links resolved, none
  broken, 1039 s. The other 23 pipeline steps had classified as expected in the
  failing run.
* ``tests`` -- control 5 failed because
  ``ProgressReachesTheInterfaceThreadTest.aTerminalReportRebuildsTheRowListOnTheInterfaceThread``
  (Phase 05 unit 9) timed out inside the sandbox build; seen once before by a
  Phase 06 unit agent. Root cause, found by a tier-1 fix agent: the **test**
  listened on a ``rows()`` view it did not keep, and JavaFX's unmodifiable view
  observes its source only weakly, so a garbage collection between registering
  and the report dropped the listener. Memory pressure, not CPU load, triggered
  it (old test failed 12/30 with a 1 MB young generation; fixed test passed
  100/100 there and 30/30 under 64 busy processes). Fixed at ``230a24d``, tests
  only; a sibling test had the same latent shape and was fixed too. Production
  was correct throughout: ``ToolManagerPane`` and ``StageStepper`` hold their
  views in fields, as ``rows()``'s javadoc requires. Two production injections
  still turn the test red. The ``tests`` control was then re-run alone:
  ``PASS tests``, 37 assertions passed, 0 failed, 2949 s.

**Tier 1's own injections**, into ``cometgui-params-comet`` over its 976
tests, each landed, restored and verified with ``sha256sum -c``:

* duplicate parameter declarations accepted silently -- 3 failures, e.g.
  ``CometParamsParserTest ... a parse with an error must produce no model``;
* duplicate enzyme numbers accepted by the parser -- caught by
  ``CometParamsParserTest.duplicateEnzymeNumber`` through a second safeguard
  (the enzyme table refuses the duplicate itself);
* the writer emits the terminus code in the terminal-distance field -- 263
  failures, e.g. ``expected: <15.9949 M 0 3 -1 0 0> but was: <15.9949 M 0 3 0 0
  0>``.

Tier 1 also re-read the three surviving mutants the phase argued equivalent
(``ParamsLineReader:137`` x2, ``VariableModRules:178``) against the code and
agrees: none is reachable.

**Grade: PASSED.** All nine exit-gate items met on the phase's evidence and
tier 1's re-run. One honest limit, which the gate does not ask for: only Linux
x86-64 Comet output has been captured.

**Residue and escalations carried forward:**

* ``scripts/build.sh``'s mutation gate is **module-wide**: with the validation
  tests gutted, validation fell to 37.5% while the module stayed at 88.7%, so
  ``build.sh`` passes; only ``verify-param-gates.sh``'s per-package grade
  catches it. How ``build.sh`` scores is the owner's decision, alongside the
  ``TIMED_OUT`` question (:ref:`status-mutation-drift`).
* **Comet 2026.03.0** was released upstream on 2026-10-01 and is not in the
  release matrix.
* The specification's "selected index and search options are compatible"
  validation needs the filesystem (the database's ``.idx``) and **no phase owns
  it**.
* ``scripts/verify-test-gates.sh``'s precondition checks
  ``scratch/phase05/artefacts`` but not ``scratch/phase06/artefacts``, which
  the sandbox build now also needs.
* ``phases/PHASE-06-comet-param-model.rst`` says ``-p`` misses "eleven other
  parameters"; the real number is twelve (the specification is right).
* Design note: ``cometgui-params-comet`` now depends on ``cometgui-provenance``
  so the project keeps one JSON reader (``docs/developer/architecture.rst``).
* The nightly link check now takes about 17 minutes, because it waits out
  GitHub's rate limits.

.. _status-p05-signed:

Phase 05 signed off PARTIAL (2026-10-01)
========================================

The owner resumed the phase at unit 12 on 2026-10-01 and instructed tier 1,
once everything was green, to commit, push and dispatch the next phase; and,
mid-run, *not to stop on a red gate but to fix it*.

**Units.** Fourteen, all accepted by the phase orchestrator. Unit 12
(``scripts/verify-install-gates.sh``, ``534c5b6``) assembled the phase's
injections into a harness of 83 controls; the 640-line draft at tag
``phase05-unit12-unfinished`` (actually 1292 lines) was read and not used.
**Unit 14 was added by the owner** after tier 1's macOS run (below).

**The first macOS execution in the project's history.** Tier 1 pushed ``main``
and dispatched ``macos-gatekeeper.yml``: run 36918810975 at ``49423fb``. Two
findings. (1) The Gatekeeper negative control **did not bite** -- a binary
carrying ``com.apple.quarantine`` ran on the hosted runner -- so the verdict
was ``INCONCLUSIVE -- THIS CHECK CANNOT GO RED ON THIS MACHINE``, as designed.
(2) **``PlatformFixups`` never saw the attribute**: ``/usr/bin/xattr`` read it
before and after the product's fix-up, which reported nothing cleared. Root
cause (unit 14, from OpenJDK sources): the macOS
``UserDefinedFileAttributeView`` prefixes every name with ``user.``, so Java
can neither see nor delete ``com.apple.quarantine``. The class comment had
asserted the opposite and the only test ran on Linux -- shape 3 of the
signature defect. Unit 14 (``f097997``) clears it with ``/usr/bin/xattr``
through the process service, fails the install on any file it cannot clear,
and adds an attribute verdict to the macOS script that **can** go red on a
hosted runner. Run 36930720796 at ``b2cb40b`` (branch
``phase05-unit14-quarantine``): attribute present before
(``0081;6abed46e;CometGUI-gate-item-9;…``), ``No such xattr:
com.apple.quarantine`` after, product reports ``bin/comet`` cleared --
``ATTRIBUTE CLEARED``. Tier 1 read both transcripts itself.

**Tier 1's exit-gate run**, at ``d0e4f20`` on a quiet tree:
``scripts/build.sh`` 11/11 stages in 1207 s; ``scripts/verify-all-gates.sh``
11 of 12 controls passed in 3873 s, ``install`` at 88 controls in 241 s,
``tests`` 2977 s. **``traceability`` was red**: unit 11 made ``docs/conf.py``
read ``manifests/tools.json``, and the traceability self-test's sandbox copy
omitted ``manifests/``, so the strict build crashed before reaching the
injected defect. Nobody had run ``--only traceability`` after unit 11. Fixed at
``33f6873`` (copy ``manifests/``; no rule or floor changed); re-run alone:
``PASS traceability: 8 injected defects caught``, strict build fails on the
defect and passes without it.

**Tier 1's own injections**, into ``ExtractionGuard`` (gate item 3, whose
traversal/symlink/bomb attacks have tests but no harness control), each run
over the 279 archive tests, restored and verified with ``sha256sum -c``:

* write-through-symlink check disabled -- 5 failures, e.g. ``AttackMatrixTest
  writeThroughSafeSymlink ZIP expected <WRITE_THROUGH_SYMLINK> but was
  <EXPECTED_FILE_MISSING>``;
* expansion-ratio limit loosened 1000x -- 6 failures in
  ``DecompressionBombTest`` (all four archive kinds plus the floor test);
* ``..`` traversal check neutered -- 19 failures.

Tier 1's own instrument failed twice first -- Spotless, then Checkstyle,
rejected the marker comment so no test ran and stale reports read green. Caught
because the script printed the Maven exit code and the report counts; fixed by
deleting reports before each run. Shape 6, in tier 1's hands.

**Grade: PARTIAL.** Items 1-8 met. Item 9 -- a freshly installed tool runs on
macOS without a Gatekeeper refusal -- **NOT MET**: a hosted runner does not
refuse a quarantined binary, so it cannot show acceptance either. Its
precondition (the attribute is cleared) is now proved on a real Mac.

**Residue carried forward:**

* ``scripts/dev-verify.sh --mutation`` is **broken**: pitest-maven 1.30.0
  removed built-in incremental history (``History has been enabled but no
  history plugin has been installed/activated``). Tier 1's to repair; Phase
  06's brief uses class-targeted PIT instead.
* Gate item 3's attack tests have **no harness control** in
  ``verify-install-gates.sh``; tier 1's injections above show the tests bite.
* The work log's claim that unit 10's ``[DOWNLOADING, FAILED]`` assertion
  closes the ``ArtefactVerifier`` neutering is wrong (unit 12 reproduced it);
  ``VerificationResult`` re-states the rule, so the product is safe.
* ``docs/developer/testing.rst`` is stale about the aggregate's controls.
* The ``TIMED_OUT`` mutation-counting decision remains the owner's
  (:ref:`status-mutation-drift`).
* The nightly's step ordering (:ref:`status-nightly-masking`).

.. _status-next-action:

Next action
===========

.. warning::

   **Item 1 below is DONE and is retained only as history.** Pull request #1
   was opened and merged on 2026-09-02; it ran ``pull-request.yml`` green on a
   real pull request and put Percolator on a ``windows-latest`` runner for the
   first time (:ref:`status-windows-first-execution`,
   :ref:`status-p01-item6`). Phase 00 item 8's residual contradiction was
   resolved on 2026-09-17 (:ref:`status-p00-item8-contradiction`). Nothing
   below asking for a pull request to be opened is still owed.

   **Superseded 2026-10-01:** Phase 05 is signed off PARTIAL and Phase 06 is
   dispatched (:ref:`status-p05-signed`). The list below is history.

   **What was next, as of 2026-09-17:**

   #. **Phase 05 is stopped and UNSIGNED** (:ref:`status-p05-stopped-again`).
      Nothing is running. Whoever picks it up owes, in this order: **unit 12**
      (unfinished, draft at tag ``phase05-unit12-unfinished``), the **macOS
      runner** for gate item 9, and then the **phase sign-off** -- nine items
      re-run by tier 1 with its own defect injections, roughly 88 minutes of
      machine time. Start from ``handoffs/PHASE-05-handoff.rst``.
   #. **The nightly has failed every night since 2026-08-31** and its first
      failing stub skips every later step, so the documentation link check and
      the tool-manifest verification have still never executed on a runner.
      The fix recorded in :ref:`status-nightly-masking` as "lands when that
      branch merges" **did not land** -- the merge changed only comments in
      ``nightly.yml``, and the step ordering is unchanged. It belongs to
      whoever lands Phase 01's residue.
   #. **Promoting Phase 00 to PASSED** is now possible but not done: it is a
      sign-off action needing all ten gate items re-run, not a bookkeeping
      edit.

Two things were ready when this section was written, and they were independent
of each other.

**1. Close the two gate items that now need only a pull request.** *Done:
superseded by pull request #1, merged 2026-09-02.* Superseded in
part on 2026-08-31: the push has happened (:ref:`status-session-04`). ``main``
is pushed -- **at** ``9abfe1b`` **as of 2026-09-01**, session 05 having
published the remaining ninety-one commits (:ref:`status-session-05`) -- and
``windows-percolator-verification`` exists on the remote, so neither item is
waiting on a credential any more. **Both are now waiting on the pull request
being opened**, because that is the trigger both depend on. GitHub has executed exactly one workflow -- a scheduled nightly that
failed on a Phase-15 stub, by design -- and no pull-request workflow has run:

* **Phase 00 item 8** -- a ``windows-latest`` runner executes the checklist in
  ``docs/feasibility/windows-artefact.rst``, which is the first time any Windows
  binary in this project will have been run rather than inferred from byte
  markers. The workflow and its driver exist on branch
  ``windows-percolator-verification`` and are proved falsifiable
  (:ref:`status-residue-01`). Until it passes, every non-Linux capability claim
  stays inference and the manifest must keep saying so.
* **Phase 01 item 6** -- the pull-request pipeline runs on a real pull request.
  *Corrected 2026-09-02: this previously said "the four workflow files", which
  no pull request can ever satisfy.* Only two of the four declare
  ``pull_request``: ``pull-request.yml`` and ``windows-percolator.yml``.
  ``nightly.yml`` is ``schedule`` plus ``workflow_dispatch`` and ``release.yml``
  is ``workflow_dispatch`` only, so the item as written was unsatisfiable.
  They exist and every step is proven locally -- 45 steps across 4 workflows,
  37 executed on this machine -- but GitHub has executed nothing in this
  repository at all: the Actions API reported ``total_count = 0`` runs on
  2026-08-30.

Both are re-verified on every change thereafter, which is why a runner was worth
more than one person spending fifteen minutes.

*Superseded on 2026-09-01: what these two items wait on has narrowed again.*
Merging ``windows-percolator-verification`` into ``main`` rather than opening a
pull request would close **Phase 00 item 8** -- both workflows also declare
``workflow_dispatch``, and GitHub offers that button once the file is on the
default branch, which satisfies "confirmed on a Windows runner". It would
**not** close **Phase 01 item 6**, whose wording is "CI runs the pull-request
pipeline *on a pull request*": merging fires no ``pull_request`` event. The
route is the owner's to choose and is recorded here so the consequence is not
rediscovered. Note also that the merge is the push that first carries
``.github/workflows/`` to ``main``, so it is the one that tests ``workflow``
scope -- a clean ``git push --dry-run`` says nothing about that.

**2. Finish Phase 04, then close the per-class census debt before Phase 05.**
Phase 04 resumed on 2026-09-01 (:ref:`status-session-05`) and is the only phase
live in the tree. When it is signed off, tier 1 owns the two-part census work in
``scripts/build.sh`` and ``scripts/verify-test-gates.sh``
(:ref:`status-class-census-gap`) -- the check *and* a control proving it bites.
Phase 05 is dispatched after that, not before.

Three obligations now carry forward to every remaining phase:

* **``D-001``'s attribution duty**, and the machinery Phase 02 built for it. Any
  file derived from ``Noble-Lab/CasanovoGUI`` retains its copyright notices and
  records the derivation, and the derived file set is held to a **superset** of
  the ordinary Checkstyle rules. Never relax the header configuration or exclude
  a derived file from it to make one pass.
* **The copyright placeholder stays a placeholder.** Every Java file reads
  ``Copyright (C) 2026 The CometGUI authors.`` No agent substitutes a name;
  that is ``D-009``.
* **An assertion whose expected value is computed by the code under test cannot
  fail.** Phase 02's identifier gap (:ref:`status-p02-identifier-gap`) is the second
  instance of this shape in the project. Prove a check by making it go red.

**Pending on the branch, not on ``main``.** ``scripts/verify-all-gates.sh``
still prints that item 6 "needs a git remote, which ``D-008`` withholds", which
has been untrue since 2026-08-30. The correction is committed on
``windows-percolator-verification``, which is now **pushed** and lands when that
branch merges; it is recorded here so it is not fixed twice or mistaken for a
live blocker. The nightly step-ordering finding in
:ref:`status-nightly-masking` belongs to the same branch for the same reason.

For the owner
--------------

**Superseded 2026-08-31. The push is done; what is waiting is one button.**
Session 04 was the first to hold a working GitHub credential, and it had
``workflow`` scope, so the branch carrying four ``.github/workflows/`` files was
accepted. Session 04 was asked to push and then stop, and did. **Session 05
then published ``main`` in full**, at ``9abfe1b``: the push was refused once, by
GitHub push protection rather than by the scope trap below, and the owner
allowlisted the fabricated fixture that triggered it
(:ref:`status-push-protection`). ``windows-percolator-verification`` is
unchanged on the remote at ``38c066c``.

**What remains is to open the pull request** -- the trigger both outstanding
gate items depend on, and the only step nobody has taken::

    https://github.com/mriffle/CometGUI/compare/main...windows-percolator-verification?expand=1

Opening it runs ``windows-percolator.yml`` (Phase 00 item 8 -- the first time a
Windows binary in this project is executed rather than inferred from byte
markers) and ``pull-request.yml`` (Phase 01 item 6's unmet half). Expect the
Windows job to be able to say **no**: its driver exits 1 for a negative finding,
2 for inconclusive and 3 for a harness failure, and the transcript upload
carries ``if: always()`` precisely so a failing verification still returns
evidence. A red result there is a result, not a setback.

Runs appear at ``https://github.com/mriffle/CometGUI/actions``, which is no
longer empty: one scheduled nightly has run and failed on a Phase-15 stub, as
designed (:ref:`status-session-04`).

*Historical, retained so the sequence is auditable:* this section previously
asked the owner to run ``git push origin 82609f0:main`` from ``/workspace``.
Both halves are now stale -- ``82609f0`` is already an ancestor of
``origin/main``, and the checkout is no longer at ``/workspace``. Session 04
performed the pushes.

.. warning::

   **Resolved on 2026-08-31: the push succeeded and this trap did not fire.**
   Retained because the diagnosis cost session 02 several exchanges and the next
   token may differ. Note also that ``git push --dry-run`` does **not** test
   for it: the rejection is served by the remote only once the pack is actually
   sent, so a clean dry run says nothing about ``workflow`` scope.

   **The second push is the one that fails if the token lacks ``workflow``
   scope.** The whole deliverable lives under ``.github/workflows/``, and a
   Personal Access Token cannot create or update anything there without it. The
   rejection names the file and nothing else -- not the token, not the account,
   not the fix -- which is what sent session 02 chasing git identity for several
   exchanges. Remedy: a classic PAT needs the ``workflow`` box ticked; a
   fine-grained token needs *Repository permissions -> Workflows: Read and
   write*. SSH keys and ``gh`` credentials are unaffected, and
   ``git push origin 82609f0:main`` is unaffected -- no commit in it touches
   ``.github/``.

Nothing else is waiting. Every ``D-`` item is answered; two carry a deliberate
deferral, each with a named owner and moment:

* ``D-006``'s CI half -- the trimmed-down DDA mzML set -- belongs before Phase
  14. The local fixture is settled and does not substitute for it.
* ``D-009`` -- the copyright line stays as written, but whether an institution
  has a claim is deferred, not closed, and Phase 16 must raise it again before
  release while changing it is still cheap.

*Answered so far:* ``D-001`` (GPL-3.0, derived from CasanovoGUI, PDV treated as
GPL-3.0); ``D-002`` including option C (portable ``noxml`` archives; Phase 05
re-scoped); ``D-004`` (Rosetta 2); and ``D-008`` in full (GPL-3.0; tools
downloaded not redistributed; published at
``https://github.com/mriffle/CometGUI.git``).

Change log
==========

.. list-table::
   :header-rows: 1
   :widths: 14 20 66

   * - Date
     - Phase
     - Entry
   * - 2026-12-08
     - --
     - The owner set aside ``D-011`` option D (*"Intel Mac version probably
       isn't going to happen"*). Option A stands: an Intel Mac gets no
       managed Comet, the Tool Manager says why and offers to register a
       Comet the user built. Removed from the owner's list; no product or
       specification change.
   * - 2026-12-07
     - 16
     - **Phase 16 signed off PARTIAL by tier 1.** The twenty-sixth
       orchestrator accepted 16j to 16m:

       * the last two UX fixes;
       * the macOS click ordered on its own event;
       * release artefacts kept 7 days;
       * ``planned`` refused for finished phases;
       * a 503 counted red;
       * a Windows check that re-runs a step over its read-only files.

       Release run 17 and pull-request run 10 reached their expected ends
       on the first try. Tier 1:

       * re-read both runs;
       * downloaded and verified all three installers;
       * corrected three stale sentences;
       * ran ``scripts/build.sh`` (11/11) and ``verify-all-gates.sh``
         (27/27);
       * planted two faults of its own, each caught and restored.

       Grades: items 8 and 9 met, 5 met as a decision; 1, 2, 4 and 7
       PARTIAL; 3 and 6 NOT MET (the owner's). See
       :ref:`status-p16-signed`.
   * - 2026-12-06
     - 16
     - **Units 16d to 16i accepted by tier 2.** 16d: a Windows defect
       fixed (re-running a step failed on its own read-only outputs).
       16e: the release job keeps its packages, checksums and SBOM, and
       scans dependencies. 16f: every package carries ``LICENSE`` and
       third-party notices, checked. 16g: the Retry-After bound and the
       ``unmet`` kind. 16h, 16i: development notes gone from the screens,
       the placeholder FASTA path no longer shown as a value, plain tool
       names, whole column headings.

       **The owner's answer:** release artefacts are kept 7 days.
       **Tier 1's rulings:** the macOS click waits for its own event,
       bounded and never a retry; ``planned`` refused against a finished
       phase; a 503 is red; the Windows read-only fix proved on a Windows
       runner; three more product sentences made true. See
       :ref:`p16b-owner-1206`. Tier 1 pushed ``main``. A twenty-sixth
       orchestrator dispatched.
   * - 2026-12-05
     - 16
     - **Units 14b, 15, 16a, 16b and 16c accepted by tier 2.** 14b: the
       licence audit prepared, the owner's sign-off left empty. 15: the
       material for the six UX activities, none run, and an agent review
       (labelled as such) that found seven defects. 16a: the link check
       green honestly within its 600 s limit. 16b, 16c: tightened checks;
       traceability at 61 automated, 9 partial, 2 planned, 8 human.

       **The owner's answer:** fix six of the seven review defects before
       release: development notes shown to users, the placeholder FASTA
       path beside "No problems.", tool names, truncated headers, a hidden
       focus, and the Expert box's Tab. The 719 Tab stops go to the
       owner's keyboard session. **Tier 1's rulings:** an honest ``unmet``
       kind in the traceability map; every package carries its licence
       notices; Sphinx's Retry-After wait bounded. ``AC-INS-01`` stays
       mapped to the hosted-runner checks. See :ref:`p16b-owner-1205b`.
       Tier 1 pushed ``main``. A twenty-fifth orchestrator dispatched.
   * - 2026-12-05
     - 16
     - **Units 10h, 13 and 14a accepted by tier 2.** Unit 10h: on Windows,
       CometGUI repairs the folder paths in a copy of Comet's results file
       and keeps Comet's original beside it. A real search now completes
       from an accented Windows account folder and an accented spectra
       folder (release run 16, check 10, re-read by tier 1). Unit 13: the
       release checklist, release notes for 1.0.0, the security page.
       Unit 14a: every source file names Michael Riffle and the University
       of Washington (``D-009``).

       **The owner's answer:** an accented spectrum *file name* stays
       refused on Windows. The name also reaches Percolator's files,
       which are not repaired, and the user can rename the file. **Tier
       1's rulings:** the release workflow keeps its packages, checksums
       and SBOM as run artefacts and runs the dependency scan, with no
       credential; publishing them is the owner's. The documentation's
       author line matches ``D-009``. See :ref:`p16b-owner-1205`. Tier 1
       pushed ``main`` at ``335e7f9c``. A twenty-fourth orchestrator
       dispatched.
   * - 2026-12-04
     - 16
     - **Unit 12 accepted by tier 2: the user documentation.** A new
       known-limitations page; the troubleshooting, installation, getting
       started, FAQ, workflow and command-example pages written from
       stubs; platform support, Percolator, provenance, Limelight, Tool
       Manager and Comet parameters brought up to date. Its link check
       resolved every link.

       **A correction.** When the owner chose to refuse accented project
       folders on Windows (unit 10f), tier 1 had said the user could
       choose a plain folder. For the project folder that was wrong:
       CometGUI keeps it inside the Windows account's own folder with no
       way to choose another, so a user whose account name has an accent
       could run no search at all. Tier 1 told the owner. **The owner's
       answer: repair Comet's results file on Windows, as Percolator's
       is**, keeping Comet's original beside the copy; the refusal for
       project and spectra folders is lifted for letters the code page
       holds. See :ref:`p16b-owner-1204d`. Tier 1 pushed ``main`` at
       ``7d2e73f``. A twenty-third orchestrator dispatched.
   * - 2026-12-04
     - 16
     - **Units 11 and 10g accepted by tier 2.** Unit 11: a real Thermo RAW
       file searched through CometGUI on a Windows runner matches the two
       reviewed reference results, and a planted defect is caught, so
       AC-TST-11 is tested. Unit 10g: when the folder holding Percolator
       contains "&" or "<", CometGUI now says plainly that Limelight export
       is unavailable and why (a notice, never silent); and "&", "<" and
       '"' are refused, on every platform, in the Comet parameter values
       measured to reach its XML unescaped (``decoy_prefix``,
       ``pinfile_protein_delimiter``, the selected enzyme rows). Tier 1
       re-read the nightly runs and pushed ``main`` at ``e934604``. See
       :ref:`p16b-answers-1204c`. A twenty-second orchestrator dispatched
       for units 12 to 16.
   * - 2026-12-04
     - 16
     - **Unit 10f accepted by tier 2.** On Windows, CometGUI refuses a run
       whose project folder, spectra folder or spectrum file name has a
       non-English letter, before Comet starts, suggesting a folder such
       as ``C:\CometData``. On every platform it refuses "&", "<" and, in
       attributes, '"' in exactly the paths a tool writes unescaped into
       XML -- measured first; "&gt;" and "'" break nothing and are allowed.
       Release run 15 (47269064170) showed every case refused before Comet
       on Windows.

       **Unit 11 (the Windows Thermo RAW search through the product) is
       green on a runner, not yet signed off:** run 47292791191 matched
       both reviewed goldens (Comet 2026.02.2: 901 PSMs, 755 peptides;
       2026.03.0: 936 and 807), and a planted defect (47292794543) was red
       on 32 mismatches.

       Tier 1 ruled on 10f's items (see :ref:`p16b-answers-1204b`): a home
       folder with "&" must give a plain message, never a silent loss of
       Limelight; Comet parameter values that would break its XML are
       refused too (unit 10g); the macOS click failure, now seen twice, is
       diagnosed in unit 16 without a retry to hide it. Tier 1 re-read the
       runs and pushed ``main`` at ``f4ff26c``. A twenty-first orchestrator
       dispatched.
   * - 2026-12-04
     - 16
     - **Unit 10e accepted by tier 2.** On Windows, CometGUI keeps
       Percolator's XML file unchanged as ``pout.percolator-original.xml``
       and writes ``pout.xml`` with only the command-line entry re-encoded
       from the code page read at run time; the converter reads the copy,
       and provenance records both files, the element and the code page.
       Release run 14 (47241354719): every accented document repaired, and
       the Windows scenario now gets past the Percolator check from
       "protéomique run". Tier 1 re-read the run and pushed ``main`` at
       ``75d041f``.

       **Comet has the same fault on Windows**: it writes the run and
       spectra folders' paths into its pepXML in the old encoding, and the
       run stops right after Comet. **The owner's answer: refuse clearly**,
       before the run, naming the folder and suggesting a plain one such as
       ``C:\CometData``. **Tier 1's ruling:** a folder name with "&" breaks
       Percolator's XML on every platform; after measuring which characters
       break which file, CometGUI refuses exactly those, plainly. See
       :ref:`p16b-owner-1204`. A twentieth orchestrator dispatched.
   * - 2026-12-03
     - 16
     - **Unit 10d accepted by tier 2: ``D-004``'s Rosetta 2 check is in
       the product.** On Apple silicon, before an x86-64 Percolator runs,
       CometGUI checks that Rosetta 2 is installed. Without it the stage
       does not start, and the user is told why and given
       ``softwareupdate --install-rosetta``. "Could not tell" is never
       treated as present. Release run 13 (47158208267) shows the check
       answering "present" on a macOS runner; the absent case cannot be
       shown on a hosted runner.

       **Unit 10e's cause, found on a Windows runner:** Percolator 3.07.1
       does write XML on Windows, but it copies its own command line into
       the file in the old Windows encoding. Any accented letter in a path
       makes the file unreadable, and Limelight is lost; the tables stay
       correct. Because CometGUI's tools live in the user's profile
       folder, every run by a user whose Windows account name has an
       accent is affected. **The owner's answer: repair that one line**,
       keeping Percolator's original file unchanged beside the repaired
       copy, both recorded. See :ref:`p16b-owner-1203`. Tier 1 re-read
       run 13 and pushed ``main`` at ``a173b81``. A nineteenth
       orchestrator dispatched.
   * - 2026-12-03
     - 16
     - **Unit 10c closed PARTIAL, so unit 10 is PARTIAL: AC-TST-07 is met
       on Linux only.** Release runs 11 (47044604396) and 12
       (47070252643): on Windows the installed app now launches under the
       test bridge and installs Comet, then stops at step 15; on macOS it
       launches and installs Comet and Percolator, then stops waiting on
       the Run section. Faults fixed on the way, each shown red first: two
       shell constructs macOS's bash 3.2 cannot read (now held by a static
       check), and the test bridge asking Windows' file system for
       permissions it does not have. No product code changed. Tier 1
       accepted the grade and its named remainders, re-read both runs and
       pushed ``main`` at ``74e44da``.

       **Two product findings, now units 10d and 10e** (see
       :ref:`p16b-answers-1203b`):

       * ``D-004``, decided 2026-08-29, says CometGUI must detect Apple
         silicon, check that Rosetta 2 is installed and explain it before
         Percolator runs. The product does not; without Rosetta the user
         gets a generic error. A defect; unit 10d fixes it.
       * On a Windows runner, CometGUI's check did not see Percolator
         3.07.1's XML output, which Limelight needs. Unit 10e finds the
         cause first; if the Windows Percolator really lacks it, that
         comes back to tier 1.

       An eighteenth orchestrator dispatched.
   * - 2026-12-03
     - 16
     - **Units 10a and 10b accepted by tier 2.** 10a: Linux's three
       release end-to-end tests on the exact installed artefact, and the
       release grader's self-test now under a gate (a broken grader turns
       control P red). 10b: the owner's option A of 2026-12-02 -- on
       Windows, CometGUI refuses a non-English letter in any of five Comet
       file paths before Comet starts, naming the file and telling the
       user to move it; release run 8 (46978526937) showed every case
       refused before Comet ran.

       **Unit 10c in progress, not accepted:** release runs 9
       (47011389807) and 10 (47026005631) did not get past the first test
       step on Windows (the installed app never answered the test bridge
       within 3 minutes) or macOS (a release script that macOS's older
       shell cannot read). Tier 1 set a limit: one more round and at most
       two more release runs; if Windows or macOS still stop at the first
       step, 10c is graded PARTIAL with the remainder named. Tier 1
       accepted three named remainders, each graded PARTIAL. See
       :ref:`p16b-answers-1203`. Tier 1 re-read runs 8 to 10 and pushed
       ``main`` at ``6ffc51b``. A seventeenth orchestrator dispatched.
   * - 2026-12-02
     - 16
     - **Units 9 and 9b accepted by tier 2.** Release run 6 (46796853883):
       on Linux, Windows and macOS the installer is built, checksummed,
       installed and smoke-tested, ending at Tier B as designed; Linux
       passed all 15 smoke checks in the Debian 12 container. On macOS
       9b's rate-limit wait fired once (199 s) and the listings were then
       read. Release run 7 (46819694076): Linux's three release end-to-end
       tests passed on the exact artefact. Unit 10a is committed, not yet
       signed off. Tier 1 re-read both runs and pushed ``main`` at
       ``53d5289``.

       **Measured on Windows:** Comet cannot open a FASTA whose folder name
       has any non-English letter, even "é", because Comet reads its
       parameter file in the Windows code page. **The owner's answer: for
       this release CometGUI refuses clearly**, before starting Comet,
       naming the file and telling the user to move it to a folder with
       plain letters. Documented for users and listed as a known
       limitation for a later release. See :ref:`p16b-owner-1202b`. A
       sixteenth orchestrator dispatched.
   * - 2026-12-02
     - 16
     - **Unit 9's rounds done, not yet signed off** (release runs
       46720987942, 46754435268 and 46783062008). The installers are built
       and smoke-tested on all three runners, each reaching Tier B, which is
       unit 10's step. Linux reached it at round 2's commit but not at the
       final one (below).

       * **The product version is 1.0.0** (from 0.1.0-SNAPSHOT; ``59fd599``,
         ``9908c6b``), the owner's answer of 2026-12-01. It is written once,
         in ``pom.xml``; maven-enforcer holds the 12 module POMs equal;
         ``docs/conf.py`` and three gate harnesses read it from ``pom.xml``;
         ``manifests/tools.json``'s ``minimumCometGuiVersion`` is 1.0.0 in
         26 records. The artefacts are ``CometGUI-1.0.0-linux-x86_64.tar.gz``,
         ``CometGUI-1.0.0.msi`` and ``CometGUI-1.0.0.dmg``. A 0.x version is
         refused before jpackage on every platform.
       * The Linux smoke runs in the pinned Debian 12 container. A new check,
         S15, shows the installed app ignores a decoy Java on PATH and in
         ``JAVA_HOME``.
       * **A known limitation on Windows:** when a file or folder name, or
         the Windows account name, has a letter the system's code page
         cannot hold (for example "ł" on an English Windows), CometGUI
         refuses to start Comet, Percolator, the converter or PDV on it,
         and names the file and the letters, rather than letting the tool
         open a damaged name (``f3928aa``). Accepted by tier 1; to be
         documented for users. The ``comet.params`` route is measured in
         unit 10.

       **GitHub's rate limit:** release runs 3 and 4 stopped on Linux at
       ``manifest-verify``, which correctly refused to pass when GitHub's
       API answered 403 (the unauthenticated limit, on the runner's shared
       address). **The owner's answer: wait until the limit resets (at most
       60 minutes, once) and ask again, with no credential.** See
       :ref:`p16b-owner-1202`. A fifteenth orchestrator dispatched.
   * - 2026-12-01
     - 16
     - **Unit 7d accepted by tier 2 (round 4).** The two flaky workflow
       tests had one cause in a test fixture: a launch read before it was
       recorded, and a run never cancelled, whose threads a later test
       found. Fixed; 23 reds in 100 loaded runs before, 0 after. Maven
       Central's 429 is met by a download retry on 429 and 503 only, at
       most 180 s per download, held by ``check-workflows.py`` (floor 45).
       Run 46590636892: all ten jobs green, gate job 44 min 21 s against
       90, 10,590 tests, the slowest PIT piece 1 h 39 min. Tier 1 re-read
       the run from GitHub and pushed ``main`` at ``8055d3e``.

       **Unit 9 paused after release run 1** (run 46637435093): macOS stops
       at the package step as designed, Linux's smoke test is red (a
       system java on PATH; no GLX), Windows is red at the venv step.

       **The owner's answer: the first release is 1.0.0 on every
       platform**, because macOS's ``jpackage`` refuses a version starting
       with 0. Tier 1 ruled on Linux release qualification (find each red
       check's cause first; a system java on PATH is a real user's machine;
       the pinned Debian 12 container is allowed for the display). See
       :ref:`p16b-owner-1201`. A fourteenth orchestrator dispatched.

       **For the owner, when convenient:** mark the ten checks required on
       ``main``, as ``docs/developer/testing.rst``, *Making the mutation
       gate required*, describes.
   * - 2026-12-01
     - 16
     - **Unit 8 accepted by tier 2.** The Linux launcher starts the JVM in a
       UTF-8 locale, which repairs risk item 1 on Linux. The release
       packaging, checksum and smoke scripts now do real work. **Unit 7d
       round 3 is done but not accepted.**

       * PIT is now a separate check of nine parallel pieces, one per
         module. ``check-workflows.py`` refuses a split that drops or
         doubles a package.
       * On a runner the gate job was green in 49 to 55 minutes, inside its
         90. All nine pieces were green over the 47 target packages; the
         slowest took 2 h 3 min. The planted red was red.

       Two things keep it from acceptance. Two ``cometgui-workflow`` tests
       were flaky on one runner run, and Maven Central refused a first
       download with "429 Too Many Requests" for the third time. **Tier 1
       ruled on the 429**: a bounded download retry, in Maven's own
       transport, on 429 and 503 only (brief, *Tier 1's rulings --
       2026-12-01*). The flaky tests are fixed at the root, never retried.
       The owner's steps for marking the ten checks required are in
       ``testing.rst``. ``main`` pushed at ``b0b5902``. The twelfth
       orchestrator stopped for context. A thirteenth dispatched; first job
       7d round 4.
   * - 2026-11-30
     - 16
     - **Unit 7d round 2 stopped on the 90-minute timeout; the owner
       ruled.** In a Debian 12 container pinned by digest, with packages
       from ``snapshot.debian.org``, the whole Maven build is green on a
       runner (run 46357607355: 10,590 tests, 0 failures), and a one-byte
       wrong pin is red (run 46357608779). But PIT does not fit beside it:
       set-up 3 min, Maven 42 min, PIT still running after 45 min. **The
       owner, 2026-11-30: PIT becomes a separate check that a change must
       pass before merging**, split into parallel pieces. That is the
       specification's own wording ("per PR or on a required merge gate"),
       so the specification is unchanged (brief, *The owner's answer --
       2026-11-30*). Marking the check as required in GitHub's branch
       protection is the owner's action, and the steps will be written
       for them. ``main`` pushed at ``df5c049``. The eleventh orchestrator
       stopped for context. A twelfth dispatched.
   * - 2026-11-30
     - 16
     - **Unit 7d stopped; tier 1 ruled.** The pull-request job's inputs are
       now provisioned on a runner by pin, with the Percolator 3.09
       launcher committed and the X11 stack built from pinned packages.
       ``cometgui-tools`` is green on the runner (run 46349149312). The
       job is red in ``cometgui-install`` on 2 of 1090 tests, both tied
       to a Debian 12 host: an uncommitted stub library, and a test that
       expects Percolator 3.09 not to load, while ``ubuntu-latest`` is now
       Ubuntu 26.04. **Tier 1 ruled:** run the job in a Debian 12 container
       pinned by digest, commit ``stub.c``, and fetch the X11 packages from
       ``snapshot.debian.org``. No test is changed or excluded (brief,
       *Tier 1's rulings -- 2026-11-30, for the eleventh orchestrator*).
       The 90-minute timeout is still unmeasured. ``main`` pushed at
       ``a9646df``. The tenth orchestrator stopped for context. An eleventh
       dispatched; first job 7d round 2, with unit 8 allowed meanwhile.
   * - 2026-11-30
     - 16
     - **Unit 7 accepted in full by tier 2** (7c round 2 at ``25916b3``).
       The 14 dated, path-bearing Phase 00 outputs are pinned by a digest
       that leaves out only the run date and the checkout root, and the
       pull-request job rebuilds them. **The one measuring run of the
       pull-request pipeline** (run 46330660173, ``phase16/pr-pipeline-1``)
       was the first on GitHub since 2026-09-02. Its Phase 00 step was
       green in 84 s. But the reactor stopped at ``cometgui-tools``,
       because inputs only this host has were missing: four mirrored
       artefacts, the extracted Percolator 3.09, its hand-made wrapper,
       the Limelight import jar, and the X11 stack. So 5 of 13 modules ran
       and none of the gates. **Tier 1 added unit 7d**, which provisions
       those inputs on the runner by pin and measures the job against its
       90-minute timeout without raising it (brief, *Tier 1's rulings --
       2026-11-30*). ``main`` pushed at ``e0c54e9``. The ninth orchestrator
       stopped for context. A tenth orchestrator dispatched; first job 7d.
   * - 2026-11-29
     - 16
     - **Unit 7c stopped; the owner ruled on how its files are pinned.**
       Rebuilding Phase 00's outputs on a runner takes about 83 s, and the
       science comes out the same. But 14 pinned files hold the run's date
       or this checkout's absolute path, so 22 of the 34 classes fail on
       any runner or in any clone at another path. **The owner,
       2026-11-29: pin them by a digest that leaves out only the run date
       and the checkout's folder**, every other byte exact, and self-test
       the normalizer red on a one-residue change (brief, *The owner's
       answer and tier 1's rulings -- 2026-11-29, unit 7c*). 7c's two
       documentation commits accepted. Tier 1 allowed one measuring run of
       the pull-request pipeline, which has not run on GitHub since
       2026-09-02, after 7c round 2. ``main`` pushed at ``20e385e``. The
       ninth orchestrator resumed, by message.
   * - 2026-11-29
     - 16
     - **Units 7a and 7b accepted by tier 2; the owner decided ``D-016``:
       option C for this release.**

       * 7a (``2d20c8f``): the tests harness's preflight now requires all
         24 of Phase 00's outputs that the tests read. A new control proves
         the tests fail, not skip, without ``fixtures/``.
       * 7b (``a4386e3``): the nightly large-dataset, determinism,
         performance and acceptance jobs fetch the fixture by checksum.
         They were green on a hosted runner: run 46249984063, branch
         ``phase16/fixture-ci-1``.
       * Unit 6 round 2 stopped on its hard stop. With the fast tests only,
         PIT still added about 80 minutes, and it left the cached Comet
         index's checksum check untested. **The owner chose to leave it
         out for this release**, so ``R-TEST-02`` is met only in part and
         revisited after the release (``DECISIONS.rst``, ``D-016``).

       Tier 1 corrected ``D-006``'s status text and placed three
       tightenings in unit 16 (brief, *The owner's answer and tier 1's
       rulings -- 2026-11-29, for the ninth orchestrator*). The eighth
       orchestrator stopped for context; ``main`` pushed at ``f76ba6d``.
       A ninth orchestrator dispatched; first job unit 7c.
   * - 2026-11-29
     - 16
     - **Unit 6b accepted by tier 2 at ``b13f890``.** A step that throws an
       ``Error`` now ends the run as failed instead of leaving it
       "running" forever. The step is concluded as for an exception, with
       its outputs ``partial`` under ``R-PROV-01`` revision 24, and the
       ``Error`` is then rethrown to the worker's handler, so it is not
       lost. ``StepErrorTest`` has 5 tests, all red on the old code. The
       seventh orchestrator's injection turned them 5 of 5 red. It stopped
       at a unit boundary, its context long; ``main`` pushed at
       ``71fbe1e``. ``D-016``'s re-measure (unit 6 round 2) is briefed and
       not yet dispatched. An eighth orchestrator dispatched; first job
       unit 6 round 2.
   * - 2026-11-29
     - 16
     - **Unit 6 PARTIAL; the owner answered on ``D-016``'s cost.**
       ``D-017`` A is implemented at ``9d0fb50``: ``cometgui-workflow`` and
       ``cometgui-results`` are held to 90% lines and 85% branches.
       ``AC-TST-02`` is met for the two modules. The seventh orchestrator
       showed the branch half red by its own injection. ``D-016`` B measured
       about 105 minutes added per build (520 of 523 mutants detected),
       against a bound of about fifteen. **The owner, 2026-11-29:
       re-measure with only the tests that start no real program**, and
       adopt only within the bound and at 80% or more per package; otherwise
       it comes back to the owner (``DECISIONS.rst``, ``D-016``; brief, *The
       owner's answer and tier 1's rulings -- 2026-11-29*). Tier 1
       confirmed unit 6b: a step that throws an ``Error`` hangs the run,
       and it is fixed as its own unit. ``main`` pushed at ``bbd7b0f``. The
       seventh orchestrator resumed, by message.
   * - 2026-11-28
     - 16
     - **Unit 5 accepted in full by tier 2.**

       * 5d round 2 (``0542f49``) retook ``percolator-fixture`` at 5.0 s
         under the owner's ruling (median 2.518 s, slowest 2.584 s; the
         rule's 5.036 s rounded down) and tightened ``gui-heap-peak`` from
         16 to 9.7 MiB. Both were shown red by injection.
       * 5e (``37e78e8``): nothing reads the old fixture or the whole
         proteome, and a new ``proteome`` control holds that. The sixth
         orchestrator found the control let a quoted shell path through,
         and repaired it.

       The sixth orchestrator stopped at a unit boundary, its context long;
       ``main`` pushed at ``c7fd599``. **Tier 1's rulings** on its three
       points, none the owner's:

       * ``startup-first-window`` stays at 7000 ms. The rule would give
         7062.9 ms, but its input did not change and it passes, so nothing
         is retaken and nothing is loosened.
       * STATUS's fixture paragraph is corrected. ``DECISIONS.rst``
         already records the owner's amendment beneath ``D-006``.
       * The ``pipeline`` control's 24 to 37 minutes, mostly the link check
         waiting on GitHub's rate limit, goes to unit 16. It may use the
         environment's credential for GitHub requests, never printed or
         stored, but it may not skip or shorten the check.

       A seventh orchestrator dispatched; first job unit 6.
   * - 2026-11-28
     - 16
     - **Unit 5c accepted; unit 5d accepted except task 4; the owner ruled on
       task 4.** 5c (at ``da3022c``) remade Phase 00's outputs against the
       committed FASTA (1,117 of 3,903 PSMs, 666 peptides at 1%; no
       repeated row met). 5d tasks 1-3, 5 and 6 (at ``7153130``): one
       fixture made by ``fetch-fixture.sh``, and the four pair goldens
       retaken with review records. Task 4 stopped because on the new input
       the recorded procedure would raise ``percolator-fixture`` from 4.5 s
       to 5.0 s. **The owner ruled 2026-11-28: retake it by the procedure**
       (brief, *The owner's answer -- 2026-11-28*), with a rationale naming
       the new input and a recorded red. The fifth orchestrator stopped on
       the question; ``main`` pushed at ``4ca8009``. A sixth orchestrator
       dispatched; first job 5d's task 4.
   * - 2026-11-27
     - 16
     - **Units 4f and 4g accepted by tier 2; a fifth orchestrator
       dispatched.** 4f (accepted at ``5166549``) makes a failed step's
       records follow ``R-PROV-01`` revision 24, with an order-forcing
       engine test; 4g (accepted at ``3c67704``) records Percolator 4.00 and
       4.00.01 as deliberately not adopted, so ``pipeline`` is green, and
       closes a gap in the manifest self-test. The fourth orchestrator
       stopped at a unit boundary, its context short; ``main`` pushed at
       ``78644db``. Tier 1 ruled on its open points (brief, *Tier 1's
       answers -- 2026-11-27, for the fifth orchestrator*): ``D-009`` goes
       in unit 14, the licence audit (tier 1's "13" was a slip); the
       not-adopted list's "Empty is the correct state" is reworded to match
       its contents; the redundant placeholder-reason rule stays;
       ``provenanceui`` control 4a is widened to bite on ``failedRun`` in
       both orders, since CI runs serially and never overlaps. None were
       the owner's. A fifth orchestrator dispatched; first job unit 5c.
   * - 2026-11-27
     - --
     - **The owner answered three questions.** The FASTA's absolute path in
       the Limelight upload stays, and the user guide says so (unit 4e's
       O1). Percolator 4.00 and 4.00.01 are not adopted for this release,
       recorded in the manifest's not-adopted list with the reason.
       **``D-009`` decided:** Michael Riffle and the University of Washington
       are the copyright holders; the headers change in the licence-audit
       unit (14; "13" was a slip, corrected the same day). All three written into the brief (*The owner's answers --
       2026-11-27*) and relayed to the phase orchestrator.
   * - 2026-11-27
     - 16
     - **Unit 4f stopped for a ruling; tier 1 ruled option A.** The fourth
       orchestrator found ``RealProvenanceGateTest.failedRun`` red on fewer
       than eight cores because it reads ``partial`` per invocation while
       the product marks every output of a failed step partial. Tier 1 ruled
       per step (specification revision 24, ``R-PROV-01``: the file record
       does not depend on order or concurrency, ``R-CMT-05``; each
       invocation's status stays recorded); conditions in the brief, *Tier
       1's ruling on unit 4f*. 5c waits for 4f; its feasibility script
       applies ``R-CMT-06``'s drop if it meets the repeated row. ``main``
       pushed with the orchestrator's two records.
   * - 2026-11-27
     - 16
     - **Third orchestrator stopped at a unit boundary, its context short.**
       Accepted by tier 2 (tier 1 has read none of the diffs yet): 4d
       (``R-CMT-06``'s drop; sign-off ``5dc438c``), 5a's second half
       (``5c520b6``), 4e (the Limelight XML names the run's files
       relatively; ``2f96cc8``), 5b (the cancel tests search the committed
       FASTA made to last by settings; ``cancel-comet`` retaken at 130 ms;
       ``6c3bb90``). Tier 1 found the tree clean, nothing running, no
       injection marker, 35 commits unpushed, and pushed ``main``. Tier 1
       confirmed seven escalations (the brief, *Tier 1's answers --
       2026-11-27*); specification revision 23 adds the label to
       ``R-CMT-06``'s repeat key. Tier 1 confirmed from Percolator's own
       change log that 4.00 has no XML output. **Put to the owner:** the
       FASTA's absolute path reaching the Limelight server (in ``-f`` and in
       the embedded ``comet.params``), and whether Percolator 4.00 is adopted
       for runs without Limelight; the ``pipeline`` control is red until the
       second is answered. A fourth orchestrator dispatched; first job unit
       4f (``RealProvenanceGateTest.failedRun`` red on two cores). Tier 1
       owes at sign-off: ``5aacc37``'s review records, ``244a984`` and
       ``ba19ddf``.
   * - 2026-11-26
     - 16
     - **Resumed by the owner** (*"Rule on the cut, then resume Phase 16"*).
       Tier 1 ruled that 5a's cut -- the committed FASTA's first 500
       ``identified`` records -- stands for tests that prove files, records
       and pinned counts, and never for a claim about a rate, which needs the
       whole committed FASTA (the brief, *5a's cut stands, on conditions*).
       Tree clean at dispatch, nothing running, no injection marker, the
       only phase branch ``phase16/raw-trial-1``; 5a's unapplied patch still
       at ``scratch/p16/u5a/patches/``. One third phase orchestrator
       dispatched in the background; first job unit 4d, then 5a's second
       half.
   * - 2026-11-26
     - 16
     - **The owner ruled on E5; the phase stays paused.** Tier 1 showed the
       owner that the repeated row is Comet's: its own pepXML lists one
       candidate twice for scan 11483 of ``K562_3``, the oxidation at the
       same position, at XCorr 0.248 and 0.239 (and scan 10245 of
       ``K562_4`` likewise), each matching 1 of 36 fragment ions; the
       converter's source (v2.8.1) refuses only such an exact repeat, not
       another modification position. Owner: *"Have CometGUI only take the
       first instance of the exact same peptide and mods"*, *"Before
       Percolator"*, and no issue filed upstream. Specification revision 22
       amends ``R-CMT-06``; unit 4d is added to the brief, first on
       resuming (:ref:`p16b-e5-ruling`). Records only: no agent dispatched,
       no build.
   * - 2026-11-14
     - 16
     - **Paused by the owner after unit 5a; 5a is PARTIAL.** The second
       phase orchestrator stopped as ordered and wrote its pause handoff
       (``df568b0``); tree clean, nothing running, nothing pushed by it, no
       full build run. Accepted by tier 2 in this session: units 3, 3b, 4
       and 4c (Phase 15's residue; PSM identifiers without the run's path;
       a lost Install press). **5a:** the real-binary tests of
       ``cometgui-tools`` and ``cometgui-params-comet`` search a cut of the
       committed FASTA (its first 500 ``identified`` records); tier 2
       recomputed the cut's digest, saw three injections red, a reactor
       ``verify`` green and fifteen of sixteen controls green, the
       sixteenth (``hardening``) green when rerun alone. The workflow and
       application tests were **not** moved: on that cut the Limelight
       converter refuses a five-result run, because the committed FASTA
       holds two proteins (``P38159``, ``Q96E39``) for which Comet reports
       one peptide twice at one scan -- Phase 14's open finding E5, which
       the old input avoided by chance. Which way through is tier 1's
       ruling, and what the product should do about E5 is to be put to the
       owner. **Tier 1 checked none of this**: a pause is not a sign-off.
       What tier 1 owes before the phase goes on is listed in
       :ref:`status-p16-pickup`.
   * - 2026-11-13
     - 16
     - **A second pause ordered, and the records made fit for a fresh
       session.** The owner: *"When 5a finishes, I want a pause"*, then:
       *"I'm likely to restart this server, so phase 16 will need to be able
       to be picked up by a fresh session."* Relayed to the orchestrator:
       finish and sign off 5a, write a pause handoff, start nothing else;
       and, against a restart before that, checkpoint the work log, keep a
       true block at the head of the handoff, and mark any injection in
       progress with a file under ``_build/``. **State at 23:50 UTC:** units
       1, 2, 3, 3b, 4 and 4c accepted by tier 2 (3b: PSM identifiers no
       longer carry the run's path; 4c: a lost Install press, fixed in the
       product); unit 5 split into 5a to 5e (``P16-8``); 5a has four commits
       and is under verification, not accepted. Earlier that day an API
       login failure on the host ended the orchestrator and its unit agent
       mid-unit-3b; tier 1 resumed it by message once the owner had logged
       in, and it finished 3b. **Written for the fresh session:**
       :ref:`status-p16-pickup` above; ``ONBOARDING.rst``, *If a phase is
       already in progress when your session starts* and *Working with the
       owner*; the brief's *For any later orchestrator*. ``main`` pushed,
       which publishes 5a's commits before their sign-off; this entry is
       the mark that they are not accepted.
   * - 2026-11-12
     - 16
     - **``D-020`` decided, option A.** The owner: *"re: D-020: yes, it is
       acceptable."* Percolator's too-few-negatives warning on the trimmed
       FASTA's one-result-per-spectrum runs is accepted; the committed FASTA
       and its floors stand; the check keeps reporting the warning. Relayed
       to the phase orchestrator, which may now run units 5, 7 and the rest
       of 10 in the work log's order.
   * - 2026-11-12
     - 16
     - **Phase 16 resumed by the owner** (*"Resume phase 16"*). Before
       dispatching, tier 1 settled what the pause left with it. **The
       floors are confirmed**: on its own copy of the K562 pair and the
       committed FASTA, ``check-fixture.sh --offline --require-committed``
       was green (60 criteria, the counts the work log records) and
       ``--self-test`` red on the identified proteins alone, on
       ``psms-above-1pct`` with five results per spectrum and on nothing
       else. They stand on Linux x86-64 only; a red on another platform's
       runner comes to tier 1 and no floor moves to meet it. **``D-020``
       raised, OPEN**: Percolator's "too few negative samples" warning on
       one-result-per-spectrum runs against every trimmed FASTA measured;
       recommendation A (accept and record); the fixture-dependent units
       wait for the owner. **Unit 5's split is bounded by four rulings** in
       the brief's *Resume* section: nothing depends on the whole proteome
       afterwards; the first-1,000-record tests draw on the committed FASTA;
       the cancelling tests get a long search from settings, never a sleep;
       Phase 00's search outputs are made again once, and the tests that
       cannot run on a runner are named. **Corrected from the phase's
       measurements**: ``D-006`` and ``D-018`` (the 2026_02 proteome can
       still be fetched; what over-filtering actually does), ``D-019`` (the
       Windows trial; 906 / 787 is one Comet release's figure), the phase
       document, ``ONBOARDING.rst`` and ``CLAUDE.md`` (specification
       revision 21, ``D-001``..``D-020``), and the note on the RAW search
       report. A second orchestrator dispatched; ``main`` pushed first.
   * - 2026-11-12
     - 16
     - **Phase 16 paused by the owner** (*"I want to pause phase 16 after it
       finishes its current unit's work. I will continue it later."*). The
       phase orchestrator finished and accepted unit 2, wrote the pause
       record ``handoffs/PHASE-16-handoff.rst`` and stopped at ``0659194``;
       units 3 to 16 not started. **Unit 1:** Comet for Windows reads
       ``ph050213_18.raw`` directly on a GitHub Windows runner (run
       ``43150059739`` on ``phase16/raw-trial-1``, which tier 1 re-read:
       completed, success) -- 873 PSMs / 761 peptides at 1% with Comet
       2026.02.2 and 894 / 767 with 2026.03.0, as the phase reports them.
       **Unit 2:** the trimmed FASTA is committed,
       ``fixtures/human-k562-subset/``, 3,698 records (698 identified plus
       3,000 background), 2,539,164 bytes; its acceptance check is green on
       it and red on the identified proteins alone. Nothing reads it yet.
       Tier 1 checked only that the tree is clean, nothing is running, the
       run's status and the FASTA's digest and record count; **no sign-off,
       no full build, no tier-1 injection**. Open for tier 1 at the resume:
       the proposed floors, Percolator's "too few negative samples" warning,
       the split of unit 5, and the corrections the phase escalated to
       ``DECISIONS.rst`` and the phase document.
   * - 2026-11-12
     - 16
     - Owner resumed (*"Proceed with phase 16"*). ``main`` pushed at
       ``feefd33``. **Phase 16 dispatched** (``handoffs/PHASE-16-BRIEF.rst``):
       one orchestrator, serial units, no full build until the exit gate. It
       may push ``phase16/...`` branches for runner evidence only.
   * - 2026-11-12
     - 16
     - Owner decided ``D-016`` (option B: mutation-test the workflow
       module's command builders and stage invalidation only, cost measured
       first) and ``D-017`` (option A: workflow and results are core domain
       logic, 90/85), and first kept ``D-006``'s CI fixture open. Later the
       same day, having asked about trimming a set with
       ``mriffle/miller-mzml-filterer`` and been shown that the local files
       are already an excerpt, the owner **decided ``D-006``'s CI half: the
       K562 pair, as it is**, and then directed that the FASTA be trimmed to
       suit them rather than the whole proteome. **Phase 16 amended**: *The
       CI fixture* added to its scope, a deliverable and exit gate item 8.
       ``D-018`` raised (where the trimmed FASTA is kept) and **decided,
       option A**, by the owner's amendment to ``D-006`` part 1: small test
       files may be kept in the repository where no licence is violated.
       The K562 mzML files do not meet that condition and stay fetched.
       **A Thermo RAW search was dispatched** at the owner's suggestion, one
       agent, under ``scratch/raw-scout/`` only; its outcome decides whether
       Phase 16 gains a RAW fixture or the RAW job is shelved. **The search
       finished the same day and found nine suitable files** in ``PXD002914``
       and ``PXD000211`` (licence *EBI terms of use*, so fetched, not
       committed). Tier 1 re-derived the best file's size, checksum, licence
       and counts and they agree. **Phase 16 amended again**: *The Thermo
       RAW fixture* and exit gate item 9. ``D-019`` raised (which file) and
       **decided, option A**: ``ph050213_18.raw``. The search report is kept
       at the owner's request as
       ``docs/feasibility/small-thermo-raw-files.rst``. No ``D-`` item is
       open. Nothing is implemented; all of it goes into the Phase 16 brief.
       **Phase 16 is still paused**: no brief written, no phase dispatched,
       no build run.
   * - 2026-10-30
     - 14+
     - **E12 repair signed off** at ``35f5b2e`` (11/11 affected gates, four
       tier-1 injections). Specification revision 21. ``main`` pushed;
       **paused by the owner** before Phase 15. See :ref:`status-fix-p14-p15`.
   * - 2026-10-29
     - 14+, 15
     - Owner resumed (*"fix the E12 bug and then proceed to phase 15"*).
       **E12 repair dispatched** (``handoffs/FIX-P14-P15-BRIEF.rst``).
   * - 2026-10-25
     - 14
     - **Phase 14 signed off PARTIAL** at ``df3d3ce`` (build 11/11, gates
       21/21, three tier-1 injections). ``main`` pushed; **paused by the
       owner** before Phase 15. See :ref:`status-p14-signed`.
   * - 2026-10-22
     - 14
     - Owner resumed (*"Resume"*). **Phase 14 dispatched**, on the local
       fixture; ``D-006``'s CI-fixture half remains open.
   * - 2026-10-17
     - 13
     - **Phase 13 signed off PARTIAL** at ``0a289a3`` (build 11/11, gates
       20/20, three tier-1 injections). Specification revision 20. ``main``
       pushed; **paused by the owner** before Phase 14. See
       :ref:`status-p13-signed`.
   * - 2026-10-13
     - 12+, 13
     - Between-phase repair signed off (the Tool Manager reads its tools off
       the interface thread; the ``tests`` preflight checks ``gcc``,
       ``timeout`` and the importer JAR; 6/6 affected gates, a tier-1
       injection). ``main`` pushed; **Phase 13 dispatched**. See
       :ref:`status-fix-p12-p13`.
   * - 2026-10-13
     - 12
     - **Phase 12 signed off PARTIAL** at ``3d6723a`` (build 11/11, gates
       19/19, three tier-1 injections). Specification revision 19. ``main``
       pushed; a between-phase repair dispatched before Phase 13. See
       :ref:`status-p12-signed`.
   * - 2026-10-11
     - 11, 12
     - **Phase 11 signed off PARTIAL** at ``2770967`` (build 11/11, gates
       18/18 after a citation-link repair, three tier-1 injections).
       Specification revision 18. ``main`` pushed; **Phase 12 dispatched**.
       See :ref:`status-p11-signed`.
   * - 2026-10-10
     - 10+, 11
     - Between-phase repair signed off (``D-011`` A, the owner's preset review,
       a ``tests`` preflight; 5/5 affected gates, a tier-1 injection).
       Specification revision 17. ``main`` pushed; **Phase 11 dispatched**.
       See :ref:`status-fix-p10-p11`.
   * - 2026-10-10
     - 10
     - **Phase 10 signed off PARTIAL** at ``8f424d0`` (build 11/11, gates
       17/17, three tier-1 injections). ``D-011`` (A + D) and ``D-013`` (A,
       implemented) recorded as decided. ``main`` pushed. See
       :ref:`status-p10-signed`.
   * - 2026-10-08
     - 09, 10
     - **Phase 09 signed off PARTIAL** at ``6bc3d98`` (build 11/11, gates
       16/16, three tier-1 injections). Specification revision 16; ``D-013``
       raised. ``main`` pushed; **Phase 10 dispatched** on the owner's
       standing instruction. See :ref:`status-p09-signed`.
   * - 2026-10-07
     - 08+, 09
     - ``D-012`` decided and its repair signed off (5/5 affected gates, a
       tier-1 injection); specification revision 15; **Phase 09 dispatched**.
       See :ref:`status-d012-signed`.
   * - 2026-10-07
     - 08
     - **Phase 08 signed off PARTIAL** at ``796bac6`` (build 11/11, gates 15/15
       in three jobs, three tier-1 injections; platform residue only).
       Specification revision 14. Committed, not pushed. See
       :ref:`status-p08-signed`.
   * - 2026-10-06
     - 08
     - ``main`` pushed at ``6bb9ce6``; **Phase 08 dispatched** on the owner's
       instruction. The "selected index is compatible" validation, unowned
       since Phase 06, assigned to it.
   * - 2026-10-06
     - 07
     - **Phase 07 signed off PASSED** at ``cce00b9`` (build 11/11, gates 14/14,
       three tier-1 injections). Committed, not pushed. See
       :ref:`status-p07-signed`.
   * - 2026-10-05
     - 06+, 07
     - **Comet 2026.03.0 intake signed off PARTIAL** (build 11/11, gates
       13/13, three tier-1 injections; item 1 partial on ``D-011``).
       Specification revision 13; ``D-011`` raised. **Phase 07 dispatched.**
       See :ref:`status-comet-2603-signed`.
   * - 2026-10-04
     - 06+
     - **``D-010`` decided by the owner: Comet 2026.03.0 becomes the default
       verified version**; specification revision 12; the Comet 2026.03.0
       intake work package dispatched ahead of Phase 07. See
       :ref:`status-comet-2603`.
   * - 2026-09-18
     - 05
     - **Phase 05 stopped a second time by owner instruction, mid-unit-12, and
       is INCOMPLETE and UNSIGNED.** Units 8, 9, 10, 13 and 11 accepted by the
       phase orchestrator, three of them after rework; the inherited
       cancel-mid-download defect reproduced and fixed in unit 8; unit 13
       accepted as authored-and-never-run with gate item 9 recorded NOT MET.
       Unit 12's 640-line draft preserved at tag
       ``phase05-unit12-unfinished``, off ``main``, unread and unrun. **Tier 1
       verified none of units 8-13 and never re-ran the exit gate**, so the
       phase has no grade -- not PARTIAL, none. Handoffs written at tier 1
       because the phase was stopped before it could write its own.
       See :ref:`status-p05-stopped-again`.
   * - 2026-09-18
     - --
     - **PIT's thread count raised, and a gate found to be scored on a number
       that drifts.** ``gates`` 1056s -> 647s, a 39% cut, after the owner said
       twice in two days that build wall clock was too high. Verified as wall
       clock only by comparing every mutation's status before and after: five
       of six modules byte-identical over 2720 mutations. The sixth exposed
       that ``build.sh`` scores the 80% gate on ``KILLED`` alone while PIT
       counts ``TIMED_OUT`` as detected, so the gated number moves with machine
       load; **that counting question is deliberately left undecided.** Also
       added ``scripts/dev-verify.sh``, the inner loop, which is not a gate.
       A first diagnosis blamed the thread count on the strength of a control
       run in isolation, and was wrong. See :ref:`status-pit-threads`.
   * - 2026-09-17
     - 05
     - **Phase 05 restarted at unit 8 on the owner's instruction**, fourteen
       days after it was stopped after unit 7 -- by instruction, not by a
       problem. A third fresh phase orchestrator was spawned, the only phase
       live in this tree, and briefed by
       ``handoffs/PHASE-05-RESUMPTION-BRIEF.rst``: the predecessor's own
       starting sequence (decide the ``phase05-unit8-cancelled`` tag,
       **reproduce the cancellation defect before planning unit 8**, then take
       a baseline), units 8, 9, 10, 13, 11, 12 serially, four standing tier-1
       directions restated so they are not re-opened, unit 13 stopping at tier
       1's edge because the macOS runner is tier 1's to reach, and the owner's
       build-economy rule of the same day. Expected grade stated up front as
       **PARTIAL**: gate item 9 needs macOS and no macOS binary has ever been
       executed anywhere in this project. Recorded because it is easy to lose:
       **no ``.java`` file or POM changed while the phase was stopped**, so the
       handoff's figures still describe this tree -- which is a reason to
       expect the baseline to reproduce, not a reason to skip it.
       See :ref:`status-p05-resumed`.
   * - 2026-09-17
     - 00
     - **Phase 00 item 8's contradiction resolved, in the gate text and in the
       code that grades it.** The owner confirmed the 2026-09-02 proposal --
       clause (iii) applies to the XML build; the ``noxml`` build must print
       the diagnostic -- and directed that it not impede progress. Two things
       were found in the doing. First, **this file had carried the escalation
       as open for fifteen days** while ``phases/PHASE-00-feasibility.rst``
       and the session-05 record both carried it as answered at ``ffbf143``:
       the authoritative document was the stale one. Second, and the part that
       mattered, **the amendment had never reached
       ``scripts/ci/windows_percolator_verify.py``**, whose exit status was
       decided entirely by the seven-step checklist over the **unshipped**
       XML-capable build, with the shipped ``noxml`` binary explicitly not
       gating. That job would have been red on every future pull request for a
       reason no change could fix, about a binary the product does not ship.
       The shipped binary now gates on three conditions where one gated
       before (start, usable XML, the XML_SUPPORT positive control); the one
       case that stopped gating is item 8's own documented-blocking-reason
       branch, the XML build never *starting*, with both of that branch's
       preconditions verified rather than assumed. A checklist NEGATIVE, and
       every other inconclusive cause including a timeout, still fail the job.
       Self-test 34 -> **49 cases, 0 failed**, then damaged twice on this
       machine to prove the new pass branch can go red (G3/G4/G5 and G12, exit
       6 each). No Windows job was re-run: the re-grade is from the 2026-09-02
       observations, and the next pull request executes it.
       See :ref:`status-p00-item8-contradiction`.
   * - 2026-08-30
     - --
     - **``D-003`` decided, and with it every open decision is answered.**
       Three managed Percolator versions: **3.07.1** (the computed default for
       a Limelight-enabled run), **3.09** (current, for runs needing no
       Limelight) and **3.06.5** (reach -- its portable Linux build needs only
       ``GLIBC_2.14``, the lowest floor in the release history, so it runs on
       older institutional machines 3.07.1's ``GLIBC_2.34`` excludes).
       Recorded as an *intent*, not a per-platform promise: ``R-PERC-01``
       already forbids offering any pair without a verified artefact and a
       passed runtime probe, and Phase 00's evidence says **3.09 on Linux may
       end up unoffered** -- no portable archive is published, the ``.deb``
       needs ``GLIBC_2.38`` and the ``.rpm`` needs Boost libraries it does not
       ship. Absent is honest; a fabricated manifest entry is not. The matrix
       is populated from the functional probe and never from artefact names,
       because Phase 00 proved the names lie. Specification revision 9 adds
       ``R-PERC-12``; Phases 05, 09 and 15 are no longer blocked by any
       decision.
   * - 2026-08-30
     - --
     - **``D-005`` decided: CometGUI drives PDV properly, via a generated
       mzTab.** Inspecting ``Noble-Lab/CasanovoGUI`` settled it. That project
       drives PDV in production from ``PdvLauncher`` and ``PdvController`` --
       ephemeral loopback port, ``/ready`` polling, debounced
       ``/select?ref=<spectra_ref>`` -- but **every launch is** ``denovo-gui
       --mztab``, and its launcher has no pepXML or mzID path at all. The
       control server is real and proven; mzTab is the only door into it.
       Casanovo emits mzTab natively, Comet + Percolator does not, so the owner
       chose to **generate the mzTab**: *"If you need to make a mzTab converter
       for comet+percolator results, do it ... It is essential this is accurate
       and true to the original results."* This beats both routes revision 7
       offered -- **no PDV fork** to maintain, and **no upstream contribution
       on the critical path** -- and lets Phase 11 reuse CasanovoGUI's
       launcher and controller under ``D-001``. Specification revision 8 adds
       ``R-PDV-02``..``R-PDV-05`` and ``AC-VIS-04``/``05``, with fidelity as a
       falsifiable gate: values transcribed rather than recomputed, missing
       fields left explicitly null rather than defaulted, modifications
       compared as parsed values, and export failing loudly on anything it
       cannot represent. The named landmine is ``spectra_ref``: PDV numbers
       spectra by 1-based file position while pepXML carries the instrument
       scan number, so the test must use a file where the two **differ**.
   * - 2026-08-30
     - --
     - **``D-007`` decided: a local fake endpoint, and no test ever touches
       production.** The owner accepted the recommendation. Every run uses a
       local fake, so the suite works offline and never depends on a third
       party being up. What makes it credible rather than a stub is a Phase 00
       finding: the Limelight converter's XSD (65 905 bytes) lives **inside
       the distributed JAR** with no standalone copy, so the fake extracts that
       schema at build time and validates uploads against the **real** one --
       a fake that accepted anything would test nothing. A nightly sandbox slot
       is wired but has no endpoint named; it skips with a stated reason rather
       than passing silently, so supplying a URL later is configuration, not
       authorship. Two cautions Phase 12 inherits, both verified by execution:
       the converter's **exit status is unusable** (it exits 0 with no
       arguments and on unrecognised options), so success is judged from the
       output file; and Percolator's own XSD rejects Percolator's own output,
       which is the general warning that a schema must be proven to accept
       known-good output before it is used as a gate.
   * - 2026-08-30
     - --
     - **``D-006`` partly decided: no data redistribution, and a local fixture
       chosen.** The owner ruled out redistributing spectrum or FASTA data,
       which dissolves the licence question the decision turned on -- Phase 00
       had found the risk in every candidate lay in **vendoring**, never in
       use. The owner then delegated the local-testing fixture and explicitly
       deferred the CI set: *"eventually ... a trimmed down DDA set of mzML
       files ... but I don't want to decide that now."* Chosen under that
       delegation, and recorded rather than left implicit: the two Crux K562
       smoke-test mzML files (pinned by commit) plus the UniProt human
       reference proteome, **fetched by checksum into gitignored** ``scratch/``
       **and never committed** -- the moment one is committed this becomes a
       redistribution decision again. It is the strongest search of the six
       candidates, and the one Phase 00 already drove end to end to a 12.8 MB
       schema-valid Limelight XML. Conditions carried forward: the UniProt URL
       is not immutable, so a checksum mismatch must fail loudly; and these
       very files arrive CRLF-corrupted, on which Comet exits 249, so the
       ``<fileChecksum>`` guard is mandatory for any phase ingesting indexed
       mzML. **The CI fixture half of ``D-006`` stays open** and belongs before
       Phase 14.
   * - 2026-08-30
     - --
     - **History pushed, and ``D-009`` answered provisionally.** All 64 commits
       are on ``https://github.com/mriffle/CometGUI.git`` at ``9115b1c``. The
       push initially failed on a token scope, not on identity: a Personal
       Access Token may not create files under ``.github/workflows/`` without
       the ``workflow`` scope, and Phase 01 added three. Recorded because it
       will recur whenever the workflow files change and the message names
       identity nowhere. **``D-009``:** the owner directed *"for now, just say
       The CometGUI authors"*, so the copyright line is unchanged on all 61
       Java files -- but the institutional question behind it is deferred
       rather than settled, and Phase 16 owns raising it again before release.
       Noted for the record: the published history carries 57 commits authored
       by ``CometGUI spec <claude@ogdb.com>``, the coding harness's injected
       git identity, and 7 by ``Michael Riffle <mriffle@uw.edu>``. Rewriting
       that is now excluded by ``D-008``'s no-rewrite constraint; 37 of the
       commits carry a ``Co-Authored-By: Claude`` trailer.
   * - 2026-08-30
     - --
     - **``D-008`` decided in full: CometGUI is published at**
       ``https://github.com/mriffle/CometGUI.git``. The owner created the
       repository and recorded two qualifications -- it may move before
       release, and it will always be a GitHub repository under the owner's
       control. Two consequences bind every later phase: **the URL is kept in
       one place** rather than scattered through scripts and configuration, so
       a move costs an edit and not a day; and **history is never force-pushed
       or rewritten**, because it is now published. The prohibition on creating
       a remote is lifted, and the rule was corrected in ``CLAUDE.md``,
       ``ONBOARDING.rst`` and ``CONTRIBUTING.rst``, which all stated it
       absolutely. This unblocks the two gate items it had been holding open --
       phase 00 item 8 (no Windows binary has ever been executed anywhere in
       this project) and phase 01 item 6 (no pipeline has ever run on a pull
       request) -- and Read the Docs, which is ``AC-DOC-01``'s second clause.
       Closing them is now phase work, not a decision.
   * - 2026-08-29
     - 01
     - **Phase 01 run and signed off PARTIAL.** Three tiers as designed: one
       phase orchestrator, eight work units, each unit signed off by the tier
       above after re-running its checks. The main orchestrator re-ran all six
       gate items and **injected its own defects rather than re-running the
       phase's negative controls**; items 1-5 PASS, item 6 is half met because
       no git remote exists. Delivered: a twelve-module Maven build a clean
       clone takes to ``11/11 stages OK`` with one command; the full unmodified
       GPLv3 ``LICENSE`` (verified byte-identical to the FSF text); a strict
       Sphinx tree; ArchUnit layering rules with a class census that defeats
       the vacuous pass; JaCoCo and PIT at the specification's own thresholds;
       a traceability report that fails the documentation build; three CI
       pipelines whose stubs exit 70 rather than passing silently; an SBOM; and
       a dependency scanner with a working canary. Caught at sign-off: handoff
       surprise 6 is wrong -- a JavaFX violation in the domain **does** compile,
       so ArchUnit is the first line of defence, not the second. Reported by
       the phase against itself: its own integration commit silently disabled
       the traceability self-test, which nothing in the build ran --
       ``scripts/verify-all-gates.sh`` now exists so it cannot recur, and
       belongs in the nightly pipeline. ``D-009`` raised: no legal entity is
       named on the copyright line, and no agent may choose one.
   * - 2026-08-29
     - 01
     - **Session 02 opened. Two owner decisions taken, then Phase 01
       dispatched.** ``D-002`` **option C**: the product installs Percolator
       from the portable ``noxml`` archives on all three tier-1 platforms,
       because Phase 00 proved the pout-XML writer is present in every
       published 3.05-3.08 artefact and that ``XML_SUPPORT`` gates only the
       pin-XML reader the product never uses. Phase 05 therefore does **not**
       implement ``NSIS_PAYLOAD`` or ``.pkg`` extraction for the binary -- the
       most fragile code the installer was going to contain is unwritten rather
       than written. Two costs replace it and are recorded rather than left to
       be discovered: no portable archive ships the XSD companions, which must
       come from the matching ``noxml`` ``.deb`` or ``.pkg``; and the Windows
       portable zip is the bare ``percolator.exe``, needing a Visual C++
       runtime the NSIS installer ships and the zip does not, whose absence
       must be reported as a loader failure and never as "not XML-capable".
       ``D-008`` **second half**: managed tool binaries are **downloaded from
       upstream by pinned URL and SHA-256, never redistributed**, which keeps
       Apache-2.0 s4 obligations off the release artefacts and makes
       ``R-TEST-08``'s manifest job load-bearing. The owner also directed that
       **Phase 01 run without a remote and accept ``PARTIAL``** on gate item 6.
       Specification amended to revision 7; ``DECISIONS.rst``,
       ``phases/index.rst`` and ``phases/PHASE-05-tool-registry.rst`` updated.
       Phase 01 dispatched to a fresh phase orchestrator.
   * - 2026-08-28
     - --
     - Specification received (revision 1) and committed as the baseline.
   * - 2026-08-28
     - --
     - Deep review completed. Upstream facts verified against live sources;
       Percolator artefact finding recorded; specification revised to revision
       2 and converted to valid RST.
   * - 2026-08-28
     - --
     - Phases 00-16 defined with exit gates; ``ONBOARDING.rst``,
       ``STATUS.rst`` and ``DECISIONS.rst`` created. Project not yet started.
   * - 2026-08-29
     - --
     - Owner ruled out building Percolator from source and required published
       binaries on macOS, Windows and Linux. Verified that **3.07.1**
       (``rel-3-07-01``) is the newest release meeting that with XML: Linux
       build executed here, macOS payload extracted, Windows inferred and
       flagged for Phase 00. ``D-002`` and ``D-004`` decided; ``D-003``
       narrowed. Specification revision 4.
   * - 2026-08-29
     - --
     - Orchestration model made explicit: three tiers (main orchestrator ->
       phase orchestrator -> phase agent), each signing off the tier below by
       running the checks itself. Added ``handoffs/WORKLOG-TEMPLATE.rst``.
   * - 2026-08-29
     - --
     - **Owner decided the licensing question.** ``D-001`` DECIDED: derive from
       CasanovoGUI and release CometGUI under **GPL-3.0**, accepting the
       copyleft commitment; ``R-SEC-01``'s no-copying constraint is lifted and
       Phase 02 may reuse CasanovoGUI source with derivation notices. ``D-008``
       part decided: the licence is GPL-3.0, unblocking Phase 01's ``LICENSE``
       file; **where CometGUI is published, and whether tool binaries are
       redistributed, remain open -- there is still no remote and none may be
       created.** The owner also directed that **PDV be treated as GPL-3.0**,
       resolving its upstream ``LICENSE``/``pom.xml`` contradiction
       conservatively for now; Phase 16 must still get the real answer from
       upstream. Compatibility consequence recorded: Apache-2.0 (Comet,
       Percolator, Limelight converter) is one-way compatible into GPL-3.0, and
       the bundled Liberica JRE is GPLv2 **with the Classpath Exception**, so
       the dependency set raises no conflict. Specification amended to revision
       6.
   * - 2026-08-29
     - 00
     - **Phase 00 run and signed off PARTIAL.** Three tiers used as designed:
       one phase orchestrator, ten work units, each unit signed off by the tier
       above. The main orchestrator re-ran all ten gate items itself; 9 PASS,
       item 8 passes only on its second branch because no Windows runner
       exists. Proven by execution: the full Comet -> Percolator -> Limelight
       path (12.8 MB schema-valid Limelight XML, validated with an independent
       validator shown to be falsifiable), Percolator 3.09 rescoring with zero
       XML, a launchable ``jpackage`` bundle with no JDK on PATH, and TestFX
       headless with working negative controls. Discovered by execution: the
       ``noxml`` builds emit pout XML, which invalidates the help-text
       capability probe and may remove the need for installer payload
       extraction. Caught at sign-off: CasanovoGUI published GPL-3.0
       mid-phase, reframing ``D-001``. Specification amended to revision 5;
       ``D-001``, ``D-002``, ``D-003``, ``D-005``, ``D-006``, ``D-007`` and
       ``D-008`` updated with evidence and costed options. No ``D-`` item was
       answered by an agent.
   * - 2026-08-29
     - --
     - Owner directed that the product use the **latest compatible**
       Percolator rather than a pinned 3.08. Verified that this resolves to
       3.08.1 (``rel-3-08-01``), which has no published binary on any platform;
       that XML is an opt-in compile flag removed in 3.09; that the Limelight
       converter has no non-XML path; and that Bioconda cannot supply an
       XML-capable build. Specification revision 3 replaces pinned defaults
       with computed resolution (``R-PERC-02``, ``R-PERC-10``) and records the
       converter's verified interface (``R-LL-05``). ``D-002``'s recommendation
       changes to building from source.
