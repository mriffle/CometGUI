=====================================================================
PHASE-16 work log -- Documentation and Release Qualification
=====================================================================

:Phase: 16
:Phase orchestrator: tier-2 phase orchestrator, dispatched by tier 1 at
   ``d303e21`` (brief ``handoffs/PHASE-16-BRIEF.rst``)
:Started: 2026-11-12
:Paused: 2026-11-12, by the owner, after unit 2 (*"I want to pause phase 16
   after it finishes its current unit's work. I will continue it later."*,
   relayed by tier 1). Units 1 and 2 are accepted; units 3 to 16 have not
   started. ``handoffs/PHASE-16-handoff.rst`` is the pause handoff.
:Resumed: 2026-11-12, by the owner (*"Resume phase 16"*), with a second
   phase orchestrator dispatched by tier 1 at ``b76704a``. From unit 3 on
   this log is the second orchestrator's; see *Resume* below.
:Paused again: 2026-11-14, by the owner, after unit 5a (*"When 5a finishes,
   I want a pause."*, relayed by tier 1 on 2026-11-13). Units 1, 2, 3, 3b, 4
   and 4c are accepted; 5a is partial; nothing after it has started.
:Resumed again: 2026-11-26, by the owner (*"Rule on the cut, then resume
   Phase 16"*), with a third phase orchestrator dispatched by tier 1 at
   ``06f7f69``, after tier 1's rulings on E5 and on 5a's cut (the brief,
   *Tier 1's rulings -- 2026-11-26*). From unit 4d on this log is the third
   orchestrator's; see *Resume -- the third orchestrator* below.

Maintained by the phase orchestrator as the phase runs. One row per work unit.
A unit is not done until it carries a sign-off entry naming what was run and
what was observed -- "agent reported success" is not a sign-off.

.. contents:: Contents
   :depth: 1
   :local:

Starting state
==============

``git status`` clean at ``d303e21`` on ``main``, equal to ``origin/main``; no
other phase live; no Maven, Java or gate process running (``ps``). Host: 64
cores, load average 0.2. ``scratch/fixture`` holds both K562 mzML files and
the whole UniProt human proteome (13,731,881 bytes); ``scratch/phase05/artefacts``
holds every pinned artefact of the manifest, the Windows Comet executables and
their Thermo companions among them; ``scratch/raw-scout`` holds the RAW search
agent's working files. **No baseline build was taken**, by the owner's
build-economy rule: tier 1 ran both at ``9c35e46``.

Facts established before design
-------------------------------

* **No workflow has a** ``push`` **trigger.** ``pull-request.yml`` runs on
  ``pull_request``, ``merge_group`` and ``workflow_dispatch``; ``nightly.yml``
  on its schedule and ``workflow_dispatch``; ``release.yml`` on
  ``workflow_dispatch`` alone. The brief allows this phase a branch push and
  API reads, not a pull request and not a dispatch, so a pushed branch runs
  nothing as the workflows stand (decision P16-1).
* **Pushing and reading work.** ``git push --dry-run origin
  HEAD:refs/heads/phase16/probe`` was accepted (nothing was pushed); the
  Actions API answers with the credential git uses, job logs included (read:
  the nightly of 2026-11-11 at ``5efdc3b``, eleven jobs, seven red on their
  ``D-006`` and ``D-007`` stubs, four green).
* **The stubs that name** ``D-006``: ``nightly-large-dataset.sh``,
  ``nightly-determinism-fixture.sh``, ``nightly-performance-fixture.sh``,
  ``nightly-gui-tests.sh``, ``nightly-windows-raw.sh``,
  ``release-e2e-canonical.sh``, ``release-e2e-limelight.sh``,
  ``release-e2e-noxml.sh``; ``nightly-limelight-sandbox.sh`` names it for its
  input. **Stubs that wait on this phase's packaging**: ``release-package.sh``,
  ``release-checksums.sh``, ``release-smoke.sh``, ``release-sign-notarise.sh``,
  ``release-publish.sh``.
* **The user documentation is mostly headings.** ``faq``, ``workflow``,
  ``getting_started``, ``installation``, ``troubleshooting``,
  ``release_notes``, ``reference/command_examples`` and
  ``developer/releasing`` are between 19 and 27 lines each.
* **Nothing has ever built or run on a macOS or Windows runner** beyond the
  two single-purpose jobs of Phase 05 (Percolator 3.07.1 on Windows, the
  Gatekeeper check). ``scripts/ci/toolchain.sh`` and the ``jpackage`` argument
  files for both platforms have never executed there.

Resume -- the second orchestrator (2026-11-12)
==============================================

``git status`` clean at ``b76704a`` on ``main``, equal to ``origin/main``; no
Maven, Java or gate process in this container. **The host is shared and
busy:** load average 44 on 64 cores at the start, none of it from this tree,
so a timing-graded red is reproduced before it is believed or dismissed.
``scratch/fixture`` holds both K562 mzML files and the whole proteome.
``scratch/p16/orch/build-economy.txt`` was made again from the brief (the
old copy differed by one trailing blank line).

**What I read.** In full: the brief with its resume section,
``ONBOARDING.rst``, ``CONTRIBUTING.rst``, ``phases/PHASE-16-release.rst``,
the pause handoff, this log, ``handoffs/PHASE-15-handoff.rst``,
``DECISIONS.rst`` ``D-016`` to ``D-020``, ``STATUS.rst``'s header and
``status-p15-signed``. The longer documents (``docs/developer/testing.rst``,
``docs/developer/test_fixtures.rst``, the specification's rules, ``D-006``,
the Phase 14 handoff) are read section by section as each unit needs them,
and each unit agent is sent to the sections it needs.

**What binds the order now** (the brief's resume section): ``D-020`` is OPEN.
Units 5 (every part), 7 and the fixture-dependent part of 10 do not start
until tier 1 relays the owner's answer. The order is 3, 4, 6, then 8 and 9,
11, and 12 to 16 as far as each goes without the fixture. Unit 5 is split
before any of it is dispatched; the split is recorded here first.

**How a unit agent is briefed.** Each gets
``scratch/p16/orch/unit-standing.txt`` -- tier 1's *Build economy* section
verbatim between two rules, and the standing rules -- and its own brief,
``scratch/p16/orch/briefs/u<N>.txt``. Both are kept on disk for tier 1.

Resume -- the third orchestrator (2026-11-26)
=============================================

**What I found**, checked myself before anything else: ``git status``
clean at ``06f7f69`` on ``main``, equal to ``origin/main``, nothing ahead;
no Maven, Java, ``build.sh``, ``verify-all`` or ``dev-verify`` process; no
``INJECTION-IN-PROGRESS.txt`` under ``_build/``; load average 0.4 on 64
cores. Unit 5a's unapplied edits for the workflow and application half are
on disk only, ``scratch/p16/u5a/patches/workflow-app-seams-identified500.patch``
(``RealSearch``, the workflow's ``IndexHeaders`` and ``RealComet``) with its
log; its measurement runs are under ``scratch/p16/u5a/measure/``.

**What I read**, in full: the brief with all three addressed sections,
``ONBOARDING.rst`` (*Roles*, *Sign-off*, *Working with the owner* and the
phase-orchestrator sections), this log, the head of the handoff,
``specification.rst`` revision 22's ``R-CMT-06`` and ``R-CMT-08``, and of
``docs/developer/test_fixtures.rst`` the acceptance check and *What has been
moved, and what moving it found*; the rest of that page by section as each
unit needs it.

**Tier 1's rulings of 2026-11-26** (the brief, *Tier 1's rulings*):

* **E5 is settled by the owner:** *"Have CometGUI only take the first
  instance of the exact same peptide and mods"*, *"Before Percolator"*;
  specification revision 22, ``R-CMT-06``. It becomes **unit 4d**, done
  first, before the rest of 5a. Its ten acceptance conditions are tier 1's
  and are copied into its row below without change.
* **5a's cut stands, on conditions:** for tests that prove files, records,
  parsing, command lines, parameters and counts pinned as regression values;
  **never** for a rate (identifications at an FDR as a measure of quality,
  q-value calibration, a comparison with the acceptance floors, a golden a
  user or the scientific-path report reads), which searches the whole
  committed FASTA with its time recorded. The helpers that serve the cut say
  in their name or documentation comment that it is identified-only and not
  for rates. No figure from the cut is cited as how well CometGUI
  identifies. The unit that finishes 5a replaces the page's warning with the
  ruling. The workflow and application tests that convert stay on **five
  results per spectrum** and on a cut that holds ``P38159`` and ``Q96E39``.
* **Out of the ruling:** the same modified peptide at two charges for one
  scan. It does not occur in the fixture; a unit that meets it stops and it
  goes to tier 1.
* **The owner said not to report E5 upstream.** No issue is filed with
  Comet, Percolator or the converter.

**Where the three items tier 1 gave me are placed:**

* the Limelight XML's ``conversion_program arguments`` attribute carries
  absolute paths -- **unit 4e**, a unit of its own (decision P16-11);
* nobody has shown the ``tests`` control red when its sandbox lacks the
  ``fixtures/`` copy -- **unit 7**, which wires the fixture, as tier 1
  proposed;
* the keyboard focus resting on a Tool Manager row's state label with no
  focus ring -- **unit 15**, for the person, never judged by an agent (it
  was already in unit 15's notes).

P16-11 -- the Limelight XML's absolute paths are unit 4e, not part of 4d
   Unit 4d's ten conditions are tier 1's and already cross the merge, the
   conversion, the end-to-end scenario, the acceptance check and the matrix;
   one agent's context is the limit. What the converter should record for a
   file outside the run directory (the FASTA) is a design question with no
   rule behind it yet, and it must not be decided inside a unit whose
   acceptance is fixed. So it is **unit 4e**, briefed after 4d is accepted
   and after the second half of 5a, with its own sign-off (``limelight``,
   ``e2e``). It costs one more ``e2e`` run (about 20 minutes).

P16-12 -- a golden or pinned count moved by 4d's drop is retaken in 4d
   Revision 22 changes what the product gives Percolator wherever Comet
   repeats a row, and the present local fixture (the whole proteome) is such
   a search. The brief's condition 8 says a count that changes because rows
   are gone is retaken, with the old value, the new one and the reason. That
   includes the pair goldens if the matrix over the present fixture moves:
   they are regenerated by their recorded procedure with a review record
   explaining every difference by the rows dropped (``R-TEST-07``), and **only
   if every difference is so explained**; otherwise the unit stops. Unit 5d
   regenerates them again on the new fixture; leaving the matrix red until
   then is not allowed. Every check that held the merged PIN to the summed
   rows of its sources (``VersionMatrixPairs``, the Tier A and Tier B step
   19, ``fixture_acceptance.py``, ``RealAwkwardPathRunTest``, the workflow
   harness's control 3 where it holds that) is brought to revision 22 **strictly**: the merged
   rows equal the summed rows less the rows the run recorded as dropped,
   and the dropped set is found again independently from the per-file PINs
   and must equal the recorded one. No floor of the acceptance check moves.

P16-13 -- the two-core red in a failed run's record is unit 4f, next
   Found by unit 5b's agent and not caused by it (red at ``2f96cc8`` too).
   GitHub's runners have two to four cores, so a release-critical test
   that is red there is a defect now, not at the runner units. It is a
   unit of its own, before 5c, because it may be the engine's record and
   not the test.

P16-14 -- an ``Error`` thrown by a step is unit 6b (seventh orchestrator, 2026-11-29)
   Found by unit 6's agent and confirmed by reading ``RunExecution.java``:
   the engine catches no ``Error``, so a run whose step throws one never
   ends. It is a product defect in no residue list and outside ``D-016``
   and ``D-017``, so it is a unit of its own, after 6, before 7, because
   later units run the engine on runners. Tier 1 is asked to confirm it.

P16-15 -- unit 7 is split into 7a, 7b and 7c (eighth orchestrator, 2026-11-29, before dispatch)
   The seventh orchestrator's draft (kept as
   ``scratch/p16/orch/briefs/u7.2026-11-28.txt``) holds eight tasks and a
   runner round trip; agents in this phase have run out of context on
   less. Split by what each part touches and whether it needs a runner:
   **7a** -- the ``tests`` harness and two comments, local only: its
   preflight over every Phase 00 output the tests read (draft task 4),
   the control shown red without ``fixtures/`` (task 6, tier 1's
   placement of 2026-11-26), and tier 1's not-adopted wording (task 3,
   ruling of 2026-11-27: the first unit that touches ``scripts/ci/``),
   with one ``--only tests`` run for its harness change. **7b** -- the
   nightly jobs that named ``D-006`` made real on the fixture, the stale
   ``D-006`` words, ``no_proteome.py``'s stub exemption and the pages
   (tasks 1, 2, 7, 8), with the acceptance check and its self-test in CI
   (tier 1's floor conditions) and a runner run. **7c** -- the 34 classes
   that need Phase 00's outputs, made on the runner by the same script
   (task 5; tier 1's fourth ruling on unit 5), with a runner run. Serial,
   in that order: 7b reads 7a's preflight, 7c reads 7b's fetch wiring.
   Every tier-1 ruling each part rests on is copied verbatim into its
   brief with the file and section named (6b's lesson). Cost: two more
   sign-offs; one ``--only tests`` run in 7a.

P16-16 -- unit 7d is one agent with runner round trips, and its runner red is a branch of its own (tenth orchestrator, 2026-11-30, before dispatch)
   One fresh agent builds the provisioning, proves it in a scratch-less
   sandbox confined to four cores, and pauses for each runner run; I push
   and read every run (P16-1). If its context runs short, a fresh agent
   continues from its report, recorded as a round. Tier 1's condition 6
   (red on a one-byte wrong pin) is shown in the sandbox by the agent and
   **on a runner by me**, on a branch ``phase16/pr-pipeline-red-<n>``
   whose tip is the trigger commit plus **one** further commit that alters
   one byte of one pin, its whole diff recorded beside the run. That is
   the one amendment to P16-1's "one commit": a planted defect, never
   merged, which can only make the run red. The full-job green is a
   separate branch ``phase16/pr-pipeline-<n>`` with the trigger commit
   only.

**How 4d is briefed, beyond its row and P16-12** (``scratch/p16/orch/briefs/u4d.txt``):
the PIN's ranks and the pepXML's ``hit_rank`` differ (the dropped row is
PIN rank 3, the pepXML's 1 and 2 tie), so the row-to-hit correspondence is
established from the files and recorded. The derived pepXML copy: the drop
list it applies is the merge's recorded one; it is kept in the run
directory with its hashes in provenance; it holds what the converter needs
for every input file (the converter takes a directory); a run that dropped
nothing may give Comet's own directory, as now; a run made before the
change converts as before; the compatible rerun reuses it; a missing or
altered copy is never silently replaced by Comet's pepXML. The real-binary
test lives in ``cometgui-workflow``; a helper for 5a's cut there says it is
identified-only and not for rates; 5a's other workflow tests are not
moved by 4d. The matrix over the present fixture and the determinism suite
are run once after the change; ``check-fixture.sh`` and its two self-tests
green. Checks: red on the old code, the reactor through ``dev-verify.sh
--verify``, PIT over ``org.cometgui.tools.comet``, and ``--only`` workflow,
percolator, limelight, results, pdv, provenanceui, e2e, shell, paramui,
hardening, traceability, docs, flakiness, quality.

**How the second half of 5a is briefed** (``scratch/p16/orch/briefs/u5a2.txt``,
2026-11-26): the original 5a brief's rulings, scope and checks for the half
that remains (everything behind ``RealComet.subset`` and
``RealSearch.subset``, the workflow's ``IndexHeaders``,
``RealComet.decoySubset``'s line-start split, and the harness lists of
``percolator``, ``provenanceui`` and ``workflow``), with 5a's unapplied patch
as a starting point only; tier 1's conditions on the cut; five results per
spectrum in every test that converts, on a cut holding ``P38159`` and
``Q96E39``; the workflow's cut served by 4d's ``IdentifiedOnlyCut``; every
moved merge-count check kept in 4d's strict form; every rate-like assertion
listed with the rule it falls under; the page's warning replaced by tier 1's
ruling. Checks: the reactor through ``dev-verify.sh --verify``, ``--only``
workflow, percolator, provenanceui, limelight, pdv, results, shell, paramui,
e2e, hardening (alone), docs, traceability, flakiness, quality; the
``git grep`` census of what still names the proteome, by owning part.

**How 4e is briefed** (``scratch/p16/orch/briefs/u4e.txt``, 2026-11-27): the
finding as measured (every argument in ``conversion_program arguments`` is
an absolute path: ``-c``, ``-p``, ``-d``, ``-f``, ``-o``), and four things
established before any change -- what the converter writes there, whether
it resolves relative arguments against its working directory for every
option, which rule governs the attribute and what provenance must keep
(the full absolute argument array stays recorded), and the options for the
FASTA outside the run directory with their measured cost. Acceptance: no
absolute path for any file inside the run directory, a test reading the
real converter's XML exactly and red on the old code; **a choice for the
FASTA that changes what the product stores, copies or shows is not the
unit's** -- it records the options for tier 1; every conversion path still
works on real binaries; nothing else in the XML changes. Checks: the
reactor, PIT where gated, ``--only`` limelight, e2e, workflow, results, pdv,
provenanceui, shell, paramui, percolator, hardening (alone), docs,
traceability, flakiness, quality.

Current state -- a checkpoint kept true (last written 2026-12-06, twenty-sixth orchestrator)
============================================================================================

**The twenty-sixth orchestrator** was dispatched by tier 1 on 2026-12-06
at ``f48593a2`` (the brief, *The owner's answer and tier 1's rulings --
2026-12-06, for the twenty-sixth orchestrator*, label
``p16b-owner-1206``). What I found, checked myself (~13:15): ``git
status`` clean on ``main`` at ``f48593a2`` (= ``origin/main``); no Maven,
Java, Sphinx, ``build.sh`` or verify process; no
``INJECTION-IN-PROGRESS.txt`` under ``_build/p16-orch/``;
``/tmp/cometgui-*-probe-*`` 0.

**P16-48 -- placements of** ``p16b-owner-1206`` (recorded before any
dispatch). Serial, one agent at a time, in this order:

#. **16j** -- AR-03 and AR-02 from ``scratch/p16/orch/briefs/u16j.txt``
   as drafted, **plus ruling 5** (the three product sentences) as its
   Part C, so the GUI gates (nine section harnesses, ``--only e2e``
   alone) run once for all three: ``SectionId.RUN``'s description says
   only what the Run section shows (the specification unchanged); with
   the database missing, Run's parameter half says the run is refused
   until a database is chosen (Save stays allowed); the Percolator
   section's build badge and the Provenance section's visible labels use
   ``ToolWords``' plain words, the provenance record keeping its codes.
   Ruling 6 (the PSM table's sort words) is not a change: 16j records it
   in ``triage.rst`` as an observation for the owner's UX sessions, with
   no change to the product.
#. **16k -- ruling 1, the event-ordered click.** After the driver's robot
   posts a click, ``clickOn`` waits until the scene has received that
   release, bounded at no more than 5 s, red naming the event never
   received when the bound runs out; never a retry of the click, never a
   longer wait for the product's response; every platform; 16d's
   evidence capture kept. Proofs: a test where the event is never
   delivered goes red within the bound; an injection dropping the wait
   red on a stand-in for a late window server, or the agent says plainly
   why that cannot be shown on Linux. The final release run's macOS job
   is read for ``#launch``.
#. **16l -- rulings 2 and 3 and the retention line** (script and
   documentation changes, each with self-test cases): ``planned``
   refused against a phase the board records PARTIAL or PASSED, and the
   eleven phase-16 ``planned`` entries each made ``tested`` (with
   evidence), ``human`` (the owner's sign-off to come) or ``unmet`` (what
   is missing) -- none left ``planned``; a 503 red in the link check
   unless the bounded retry recovers it, the 600 s limit unchanged, no
   link removed or skipped; ``release.yml``'s upload ``retention-days:
   7``, held by ``check-workflows.py`` (self-test cases for a missing and
   a different value), and ``releasing.rst`` telling the owner to
   download within 7 days of a run or re-run the release workflow at the
   publishing commit first.
#. **16m -- ruling 4, ``clearReadOnly`` on NTFS.** The release job's
   Windows platform checks gain a graded check: a step's outputs made
   read-only on NTFS as the product makes them, the step re-run through
   the product's code, the re-run required to succeed; shown red with
   the fix removed, in a test or the check's ``--self-test``. Its first
   real execution is the exit-gate release run.
#. **The exit-gate preparation**: one final release run
   (``phase16/release-17``) and one final pull-request pipeline run at
   the final commit, purpose stated before each push, each read from its
   job logs; one repair round and one further release run allowed, then
   stop and report; the nine items graded; the owner-only list. Then
   stop.

**Unit 16j accepted** (2026-12-06 ~17:45, by me; *Unit 16j* under
*Sign-offs*): ``dbdc1c58`` .. ``66cbe3cb``.

**Unit 16k accepted** (2026-12-06 ~21:10, by me; *Unit 16k* under
*Sign-offs*): ``c241ccca`` .. ``64885bb0``. Its agent wrote its report
before its last (comment-only) commit; recorded there.

**Unit 16l accepted** (2026-12-06 ~22:10, by me; *Unit 16l* under
*Sign-offs*): ``d380776b`` .. ``ab9fc524``. One judgement put to tier 1
(``unmet`` accepted against a phase IN PROGRESS, as ruling 2 needs).

**Unit 16m accepted** (2026-12-06 ~23:50, by me; *Unit 16m* under
*Sign-offs*): ``e13b7509``.

**P16-49 -- the exit-gate runs** (recorded before any push). The final
commit is ``main``'s head after this record (units 16j to 16m and the
orchestrator's records; nothing else). Two branches, each that commit
plus one trigger commit adding a push trigger naming the branch and
nothing else (``_build/p16-orch/mktrigger.py``, ``push-trigger.sh``):
``phase16/release-17`` (``release.yml``) and ``phase16/pr-pipeline-10``
(``pull-request.yml``). **Purpose of release run 17:** the exit gate's
release evidence on three runners -- the artefacts kept for 7 days and
listed, a downloaded ``SHA256SUMS`` verifying the downloaded packages,
the notices step in each package, the OSV scan, the MSI table listing
(never yet run), check 11 on Windows (never yet run), the macOS Tier B
``#launch`` step with 16k's ordered click, each read from the job's
log. **Purpose of pull-request run 10:** the gate job and the nine PIT
pieces green at the final commit. One repair round and one further
release run allowed; beyond that, stop and report.

**The exit-gate preparation done** (2026-12-07 ~02:15, by me):
release run 17 (``47718563739``) every job at its expected end, first
time, no repair round needed; pull-request run 10 (``47718564357``) all
ten jobs success; the nine items graded and the owner-only list under
*Sign-offs*, *The exit gate -- proposed grades* and *What only the owner
can do*. **STOPPED as tier 1's dispatch requires**: nothing running, no
injection in place, no unit agent live; tier 1 runs ``scripts/build.sh``
and the full ``verify-all-gates.sh`` at the final commit.

Why 16k, 16l and 16m are separate units: 16k changes the test-side UI
driver (GUI gates), 16l only Python and shell harnesses and ``.rst``
(``workflows``, ``traceability``, ``docs`` gates), 16m the Windows
release checks (proved only on the runner). Each brief names
``handoffs/PHASE-16-BRIEF.rst`` and its sections by full title, copies
the ruling in verbatim, says a report written before its own gates
finish is not a report, and warns against ``rm`` on a variable, glob or
``$(...)`` path.

**The twenty-fifth orchestrator** was dispatched by tier 1 on 2026-12-05
at ``599a576c`` (the brief, *The owner's answer and tier 1's rulings --
2026-12-05, for the twenty-fifth orchestrator*, label
``p16b-owner-1205b``). What I found, checked myself: ``git status`` clean
on ``main`` at ``599a576c`` (= ``origin/main``); no Maven, Java, Sphinx,
``build.sh`` or verify process; no ``INJECTION-IN-PROGRESS.txt`` under
``_build/p16-orch/``; ``/tmp/cometgui-*-probe-*`` 0;
``unit-standing.txt`` holds the brief's *Build economy* section verbatim
(compared by program, 2199 characters).

**P16-47 -- placements of** ``p16b-owner-1205b`` (recorded before any
dispatch). Serial, one agent at a time, in this order:

#. **16d** from ``scratch/p16/orch/briefs/u16d.txt`` as my predecessor
   wrote it (A6, A7 added).
#. **16e** from ``u16e.txt`` (P16-44): the release workflow keeps its
   artefacts and runs the dependency scan.
#. **16f -- every package carries its licence notices**, a unit of its
   own (a packaging change plus a release check; it touches
   ``packaging/`` and the release scripts, not 16e's workflow lines):
   ``LICENSE``, a third-party notices file with the licence texts the
   bundled components require (AtlantaFX MIT, the Java runtime's,
   Comet's for the ``-q`` text), the K562 terms if any package carries
   them; a release check red when a package lacks them; planned with
   ``licence_audit.rst``. The audit's sign-off and the WiX/MS-RL
   question stay the owner's.
#. **16g -- two gate-harness honesty items**, both small script changes
   with self-test cases: (a) Sphinx's Retry-After wait bounded --
   ``linkcheck_once`` or the wrapper refuses a Retry-After longer than
   the 600 s limit and reports that link red, a self-test case proving it
   within the 60 s per-case bound, the 600 s limit unchanged; (b) the
   traceability map's ``unmet`` kind -- the eight criteria
   (``AC-TST-01``, ``-03``, ``-05``, ``-10``, ``AC-RES-10``,
   ``AC-INS-02``, ``-07``, ``-09``) marked ``unmet`` with their existing
   notes; ``traceability.sh`` tallies the kind and never counts it met.
   Both land before the exit-gate release run. ``AC-INS-01`` stays as
   mapped (tier 1).
#. **The six UX fixes, three units of two**, each fix its own commit,
   tests, injection red and restored, and its GUI suite (section
   harness and ``--only e2e``) run; no GUI test quarantined or loosened;
   the agent review stays labelled as such: **16h** AR-04 (no
   development note reaches a user) and AR-06 (Comet's placeholder FASTA
   path and "No problems." beside "Not found"); **16i** AR-05 (Tool
   Manager's names and capability words) and AR-07 (the weights table's
   headers at 1280 by 800); **16j** AR-03 (``results-sort-pep`` scrolled
   into view) and AR-02 (leaving the Expert draft by keyboard). AR-01
   goes to the owner's keyboard session, recorded untriaged;
   ``triage.rst`` says so (16j).
#. **The exit-gate preparation**: one final release run and one final
   pull-request pipeline run at the final commit, purpose stated, each
   read from its logs; the nine items graded; the owner-only list. Then
   stop: tier 1 runs ``scripts/build.sh`` and the full
   ``verify-all-gates.sh``.

**Unit 16d accepted** (2026-12-05 ~20:30, by me; *Unit 16d* under
*Sign-offs*): ``b55ed9a6`` .. ``0543c67e``. Part B's proposed bounded
wait and the never-run DOS branch are in *Blockers escalated*, the
twenty-fifth entry. 

**Unit 16e accepted** (2026-12-05 ~21:45, by me; *Unit 16e* under
*Sign-offs*): ``f7b69405`` .. ``1c1cd153``. Its stale-comment findings
placed in 16f, 16g, 16h (briefs amended before dispatch).

**Unit 16f accepted** (2026-12-05 ~23:10, by me; *Unit 16f* under
*Sign-offs*): ``b22c5dd9`` .. ``a9c7309a``.

**Unit 16g accepted** (2026-12-05 ~23:40, by me; *Unit 16g* under
*Sign-offs*): ``8ee1b98d`` .. ``7e0fcba3``. Two of its findings are in
*Blockers escalated*.

**Unit 16h accepted** (2026-12-06 ~03:10, by me; *Unit 16h* under
*Sign-offs*): ``f4b350d3`` .. ``6c8fe723``. The user guide's own
development notes added to 16i's brief.

**Unit 16i accepted** (2026-12-06 ~07:05, by me; *Unit 16i* under
*Sign-offs*): ``adc1b4c6`` .. ``686f5563``.

**STOPPED for context** (2026-12-06 ~07:10, the twenty-fifth
orchestrator), at a unit boundary, as tier 1's dispatch requires.
Nothing running; no injection in place; no unit agent live (none hung
this session); tree clean after this commit; **nothing pushed** (no
runner run this session). **Next, for a successor:** (1) unit 16j from
``scratch/p16/orch/briefs/u16j.txt`` (AR-03 and AR-02; ready, not
dispatched); (2) the exit-gate preparation: one final release run (it
must show 16e's three artefacts kept, a downloaded ``SHA256SUMS``
verifying the downloaded packages -- ``_build/p16-orch/ghart.py list
RUN`` and ``get ART OUT.zip`` list and download them; 16f's notices step
green on all three runners with the lines its sign-off quotes; the OSV
scan step; the MSI listing on Windows, never yet run) and one final
pull-request pipeline run, each at the final commit with its purpose
stated; then the nine items graded and the owner-only list. Two steps
have never executed anywhere -- the MSI listing (PowerShell) and the
notices check's Windows and macOS halves -- so the release run may need
one repair round. **For tier 1:** *Blockers escalated*, the
twenty-fifth entry.

Briefs for 16f onward are drafted under ``_build/p16-orch/briefs/`` while
another unit's gates read ``scratch/`` and copied into
``scratch/p16/orch/briefs/`` only when nothing is running. Every brief
names ``handoffs/PHASE-16-BRIEF.rst`` and its sections by full title,
says a report written before its own gates finish is not a report, and
warns against ``rm`` on a variable, glob or ``$(...)`` path.

**The twenty-fourth orchestrator** was dispatched by tier 1 on 2026-12-05
at ``29326dbb`` (the brief, *The owner's answer and tier 1's rulings --
2026-12-05, for the twenty-fourth orchestrator*, label
``p16b-owner-1205``). What I found, checked myself: ``git status`` clean
on ``main`` at ``29326dbb``; no Maven, Java, ``build.sh`` or verify
process; no ``INJECTION-IN-PROGRESS.txt`` under ``_build/p16-orch/``;
``/tmp/cometgui-*-probe-*`` 0; ``unit-standing.txt`` holds the brief's
*Build economy* section verbatim (compared by program) and the session's
two trailer lines.

**The owner's answer on accented spectrum file names** (refused on
Windows; nothing built): already true in the tree, checked by me --
``CometPepXmlPathGuard.java`` about lines 226-236 names the file and says
"Rename the file using only plain English letters ...", and
``docs/known_limitations.rst`` about lines 132-145 lists it with "Rename
the spectrum file". 16d's brief gains item A6: confirm a test asserts the
message's file name and "Rename" (add the assertion if none), and that no
user page says the names were lifted.

**P16-44 -- placements of** ``p16b-owner-1205`` (recorded before any
dispatch). (1) ``docs/conf.py``'s ``author`` goes to unit 14b as its item
6d (the ruling's words copied in; every reader of the string kept
consistent; recorded in the audit), and 14b's MSI item gains 6e: today no
MSI is kept; say whether a kept MSI from the exit-gate release run would
settle the WiX question and with which tool -- the owner's choice stays
the owner's. (2) **The release workflow's ruling is a unit of its own,
16e**, dispatched after 16d and before the exit-gate release run, because
it changes ``release.yml`` and ``check-workflows.py`` (whose self-test 16b
also changes) and its only proof is that run. Brief
``scratch/p16/orch/briefs/u16e.txt``, the ruling copied in verbatim:
one upload step per runner with ``windows-percolator.yml``'s pinned
``actions/upload-artifact`` commit, keeping exactly the packages,
``SHA256SUMS`` and SBOM, ``if-no-files-found: error``, the job's
conclusion unchanged by it; ``dependency-scan.sh`` as its own step after
the SBOM; ``check-workflows.py`` allowing the action in ``release.yml``
under the same pinned-commit rule, its self-test case "upload-artifact
used in release.yml" replaced, never just deleted, by cases that keep the
allowlist biting (another workflow, another ref, a credential or write
permission); ``releasing.rst`` telling the owner in plain words how to
download, verify and publish; the release section of ``testing.rst``;
``AC-REL-01``'s map entry naming the release step without claiming the
run before it exists. No runner run of its own: the exit-gate release run
proves it (artefacts listed, a downloaded ``SHA256SUMS`` verifying the
downloaded packages). (3) 16a's brief gains item 1b: explain the fall from
339 links (unit 10f's pipeline run) to 264 (unit 12's sign-off) from
measurements; links truly missing from the check are a stop. **Order:**
14b, 15, 16a, 16b, 16c, 16d, 16e, then the exit-gate preparation.

**Unit 14b accepted** (2026-12-05 ~01:15, by me; *Unit 14b* under
*Sign-offs*): ``44e29377`` .. ``f50a8e9c``. Its findings placed (16c
item 1c, 16e item 2b); the packages' missing licence notices are for
tier 1 and the owner.

**Unit 15 accepted** (2026-12-05 ~01:40, by me; *Unit 15* under
*Sign-offs*): ``bd02f581`` .. ``d1af78c6``. The agent review's seven
defects are for tier 1 and the owner; the Xvfb finding placed in 16b
(item 9).

**P16-45 -- unit 16a dispatched** (~01:33) from
``scratch/p16/orch/briefs/u16a.txt`` (item 1b added, P16-44). **Its agent
appears hung** (recorded 02:25): its transcript's last write was 01:34:35;
its pending call launches ``nightly-linkcheck.sh`` detached into
``_build/p16u16a/m1/`` (with ``rm -f`` of that directory's files
first), yet at 02:21 neither that directory nor any other file newer than
the brief exists in the tree (only ``scratch/p16/u16a/trace/sitecustomize.py``,
01:34). ``TaskStop`` refused me (the task is owned by the agent itself);
a message asking it to abandon the call is queued for its next tool round.
**Risk:** should that call run late, it writes ``_build/p16u16a/m1/`` and
``_build/linkcheck/`` (the link check's fixed output) -- any later
link-check result is checked against that before it is believed.

**The hung agent fenced** (02:30): a regular file now sits at
``_build/p16u16a/m1`` (its text says why), so the hung call's ``mkdir -p
_build/p16u16a/m1 && ...`` fails at its first step and launches nothing
(shown by running the same ``mkdir -p ... &&`` chain myself: "File
exists", the chain stops). A second message tells that agent to stop and
change nothing. **Unit 16a round 2** dispatched ~02:32 to a fresh agent
from ``scratch/p16/orch/briefs/u16a-2.txt`` (the same brief, its own
directories ``_build/p16u16a2/`` and ``scratch/p16/u16a2/``, told to
leave the first agent's alone and the guard in place).

**Unit 16a accepted** (2026-12-05 ~04:55, by me; *Unit 16a* under
*Sign-offs*): round 2, ``1a315bef`` .. ``9fe12c8d``. My injection
sharing a 429 made the self-test hang rather than fail -- 16b item 10
bounds each case and wires the self-test into a control.

**P16-46 -- unit 16b dispatched** (~04:56) from
``scratch/p16/orch/briefs/u16b.txt`` (items 9, a display server outliving
its test, and 10, the link check's self-test wired into a control and
bounded per case, added by me). **Its agent hung at 05:06**, like 16a's
first: its next command (multi-line; ``git show HEAD:$T > $T``, Maven,
``rm -rf $(dirname $P)``) never started -- its first step, a copy into
``_build/p16u16b/``, never happened -- and the transcript has not moved
since. Both hung commands held ``rm`` on a path built from a variable,
glob or ``$(...)``; I take that as the likely trigger (unproved) and
warn every later agent. **What it left:** items 1-3 committed
(``75e43e46``, ``17228ede``, ``90be4baf``; not signed off); item 4's work
uncommitted (``check-workflows.py`` +184, ``NoFixedSleepInStepsTest.java``
+78, copies ``_build/p16-orch/u16b-r1-*``); its injection, a planted
sleeping step class under
``cometgui-workflow/src/main/java/.../steps/planted16b/``, which I
**removed** (source and compiled class; the test file was never swapped,
``sha256sum -c`` against its record OK; its record renamed
``INJECTION-RESOLVED.txt`` with that note). A STOP message is queued for
it. **Fence:** if its command ever ran it would swap the test file for
its HEAD version for a few minutes and run Maven; once round 2 commits
that file the swap is a no-op, so round 2 commits it first. **16b round
2** dispatched to a fresh agent from ``scratch/p16/orch/briefs/u16b-2.txt``
(the state above, the warning, its own ``_build/p16u16b2/``).

**Unit 16b accepted** (2026-12-05 ~07:20, by me; *Unit 16b* under
*Sign-offs*): ``75e43e46`` .. ``3d5bd811``. Both hung agents woke at
~05:50 and stopped on my messages; 16b round 1's command then ran once
(05:48:51-05:49:10, a no-op swap of an already committed file and two
Maven test runs), which round 2 accounted for. 16a's guard file has done
its work (round 1 confirmed its launch stopped at ``mkdir``).

**STOPPED for context** (2026-12-05 ~10:10, the twenty-fourth
orchestrator), at a unit boundary, as tier 1's dispatch requires.
Nothing running; no injection in place; no unit agent live (both hung
agents stopped at ~05:50); tree clean after this commit; nothing pushed.
**Next, for a successor:** unit 16d from
``scratch/p16/orch/briefs/u16d.txt`` (A6, A7 added by me), then unit 16e
from ``scratch/p16/orch/briefs/u16e.txt`` (P16-44; 2b added), then the
exit-gate preparation (one final release run -- which must show 16e's
artefacts kept, a downloaded ``SHA256SUMS`` verifying the downloaded
packages, the dependency scan and the MSI listing -- and one final
pull-request pipeline run, each at the final commit with its purpose
stated; the nine items graded; the owner-only list). **Every brief now
warns agents off ``rm`` on variable, glob or ``$(...)`` paths** (the
likely trigger of today's two hangs). **For tier 1:** *Blockers
escalated*, the twenty-fourth entry (six items; the traceability map's
missing "unmet" kind first). The guard file ``_build/p16u16a/m1`` may
be deleted.

**The twenty-third orchestrator** was dispatched by tier 1 on 2026-12-04
at ``919d5a3`` (the brief, *The owner's answer -- 2026-12-04, for the
twenty-third orchestrator: repair Comet's pepXML on Windows (unit 10h)*,
label ``p16b-owner-1204d``, which replaces item 4 of
``p16b-answers-1204b``: Windows Tier B's project folder stays under
"protéomique run"). What I found, checked myself: ``git status`` clean on
``main`` at ``919d5a3``; no Maven, Java, ``build.sh`` or verify process;
no ``INJECTION-IN-PROGRESS.txt`` under ``_build/p16-orch/``;
``/tmp/cometgui-*-probe-*`` 0; ``unit-standing.txt`` holds the brief's
*Build economy* section verbatim (compared by program).

**P16-41 -- unit 10h** (recorded before dispatch). One fresh agent from
``scratch/p16/orch/briefs/u10h.txt`` (copy in ``_build/p16-orch/briefs/``)
with ``p16b-owner-1204d``'s nine conditions copied in verbatim (checked by
program). My design decisions: (a) measure first, on this host with
byte-named folders and files reproducing Windows' code-page bytes with the
real pinned Comets, which pepXML attributes carry the runs folder, a
spectra folder or a spectrum name, and every other file the product or
converter reads that carries them (``.pin`` SpecId, Percolator's
``psm_id`` and tab outputs, mzTab, Limelight XML) -- a path kind whose
chain reaches another such file keeps its refusal and comes to me, the
repair never extends beyond Comet's pepXML; (b) one rule class beside
``CometPepXmlValidator`` (PIT-gated), 10e's verdicts and order, the
validator unchanged; (c) in the Comet stage before
``validate-comet-outputs``, Comet's original renamed byte for byte, the
copy under Comet's name so every reader (validator, results reader,
mzTab/PDV, converter and 4d's derived copy, derived reruns, reuse) reads
it, the original an optional output, provenance as 10e's; (d) off
Windows nothing moves; (e) 10f's Windows refusal lifted for code-page
letters, a letter outside the code page shown refused by unit 9's guard
per path kind (else 10f's guard kept for exactly those letters); (f)
every refusal a runs folder holding "&" or "<" can trigger reworded so it
never asks to move the project; (g) check 5d rewritten to the new truth;
(h) a graded Windows check running a real search through
``CometWorkflow`` with the pinned Windows Comet from a runs folder under
an accented home and an accented spectra folder, passing only if the run
completes with the repair recorded. **One release run (16)** for the
unit, purpose stated before the push. Units 16d's Part C (move Tier B's
project folder) is withdrawn by ``p16b-owner-1204d``; 16d's brief is
amended before its dispatch.

**Unit 10h round 1 done** (report ``_build/p16u10h/REPORT.txt``, "STATE
PAUSED FOR A RUNNER RUN", written 20:11:40 after its last exit file
20:10:13): commits ``b67abaa`` .. ``402d568``. The stop rule of decision
(a) fired for spectrum file **names** (an accented name reaches the PIN's
``SpecId``, Percolator's tables and ``psm_id``): that refusal is kept on
Windows, not lifted -- for tier 1. Runs folder and spectra folders lifted
for letters the code page holds.

**Release run 16, purpose stated before the push** (the ONE run
``p16b-owner-1204d`` allows for 10h): ``phase16/release-16`` = the tree at
``402d568`` plus this work-log commit (nothing else but ``handoffs/``)
plus the one-line P16-1 trigger. Purpose: (a) **10h, graded** -- Windows
check 10: a real search through the product's ``CometWorkflow`` with the
pinned Windows Comet 2026.03.0 completes (every stage, including
``validate-comet-outputs``) from a runs folder under an accented home
(``...\protéomique run\home\AppData\Roaming\CometGUI\projects\default``)
and from an accented home with an accented spectra folder, ``run-comet``
REPAIRED with the code page read at run time, both files present with
the digests ``files[]`` records, the copy holding "é" as UTF-8; the ASCII
control completes with no original; (b) **10h, graded** -- check 5d
rewritten: "é" project and spectra folders PREPARED, "ł" in each refused
before Comet (on code page 1252), an "é" spectrum name refused; (c)
**recorded** -- Windows Tier B, its project still under "protéomique
run", now past Run readiness and still expected to stop at the "two
installs" wait (named remainder P16-35); macOS ``#launch`` (unit 16d's
diagnosis evidence). Expected otherwise: Linux and macOS outcomes as in
run 15, check 10 "not run on" each with its reason. If (a) or (b) is red
for a product reason, a fresh round fixes it locally; no run 17 without
tier 1.

**Release run 16 read** (47416184340, all three jobs completed by 20:34
UTC; logs ``_build/p16-orch/rel16/``): Windows check 10 3 of 3 and check
5d 6 of 6, "PASSED on windows"; Linux and macOS as expected; macOS Tier B
passed ``#launch`` this time (*Runner runs relied on*).

**Unit 10h accepted** (2026-12-04 ~21:20, by me; *Unit 10h* under
*Sign-offs*): ``b67abaa`` .. ``402d568``; my diff reading, module verify,
three injections red and restored, targeted PIT 100%, ``docs-build.sh``,
``--only docs,workflows,params,workflow,provenance,traceability`` and
``--only e2e`` green, release run 16 read from its logs. **For tier 1:**
an accented spectrum file **name** stays refused on Windows (decision
(a)'s stop rule; it reaches the PIN, Percolator's tables and ``psm_id``).
16d's brief amended (A1b, A2's 10h half, A5 the run number, run 16's
macOS evidence; Part C withdrawn).

**P16-42 -- unit 13** (recorded before dispatch): one fresh agent from
``scratch/p16/orch/briefs/u13.txt`` as drafted (P16-40), checked by me
against unit 13's placements (the row; ``CONTRIBUTING.rst``'s two items;
``.readthedocs.yaml``'s stale words; the generated reference in CI; the
hosted build unverified). A documentation unit: no production code. No
runner run.

**Unit 13 accepted** (2026-12-04 ~21:50, by me; *Unit 13* under
*Sign-offs*): ``e2b1248`` .. ``19c1621``. Its findings placed (16b item 8,
16c item 4b); two for tier 1 (``release.yml`` keeps no artefact; no
dependency scan in the release workflow).

**P16-43 -- unit 14a** (recorded before dispatch): one fresh agent from
``scratch/p16/orch/briefs/u14a.txt`` as drafted (P16-40): ``D-009``'s
exact line on every source file, every check holding it changed to the
new wording only and shown red on the old, historical records left. Its
one wide run is the whole reactor ``verify`` (every Java file's header
changes). No runner run.

**Unit 14a accepted** (2026-12-05 ~00:35, by me; *Unit 14a* under
*Sign-offs*): ``26687ec6`` .. ``39ac3081``. Its findings placed in 14b's
brief (item 6c).

**STOPPED for context** (2026-12-05 ~00:40, the twenty-third
orchestrator), at a unit boundary, as tier 1's dispatch requires. Nothing
running; no injection in place; tree clean after this commit; nothing
pushed but ``phase16/release-16``. **Next, for a successor:** unit 14b
from ``scratch/p16/orch/briefs/u14b.txt`` (brought up to date: 14a's item
6c), then 15, 16a, 16b, 16c, 16d (briefs amended: 16b item 8, 16c item
4b, 16d A1b/A2/A5, Part C withdrawn), then the exit-gate preparation (one
final release run and one final pull-request pipeline run at the final
commit, purpose stated; the nine items graded with evidence; the owner's
items). **For tier 1:** (1) an accented spectrum file name stays refused
on Windows (10h's stop rule); (2) ``release.yml`` keeps no artefact and
does not run the dependency scan (unit 13); (3) ``docs/conf.py``'s author
string (unit 14a).

**The twenty-second orchestrator** was dispatched by tier 1 on 2026-12-04
at ``3ffa29b`` (the brief, *Tier 1's notes -- 2026-12-04, for the
twenty-second orchestrator: 11 and 10g accepted; units 12 to 16*, label
``p16b-answers-1204c``). What I found, checked myself: ``git status``
clean on ``main`` at ``3ffa29b``; no Maven, Java, ``build.sh`` or verify
process; no ``INJECTION-IN-PROGRESS.txt`` under ``_build/p16-orch/``;
``unit-standing.txt`` holds the brief's *Build economy* section verbatim
(compared by program). Tier 1's dispatch adds to unit 16: control 4a in
both orders; the stricter performance self-test and caption; the link
check green honestly (``p16b-answers-1204b``); the stub-census,
RAW-stub-owner and ``verifyReusable`` tightenings; ``StepErrorTest``'s
traceability entry; the matrix's fixed thread count; ``check-workflows.py``'s
self-test grading each case on its exit code alone;
``NoFixedSleepInStepsTest`` reading the live source tree; ``testing.rst``'s
stale "48 graded checks" (now 53), control P's ~800 s and a doubled space
in control P's new PASS line; 10e's minor items (a retry deleting a
read-only original on Windows, a test for derived reruns' use of the
repair, somewhere to show a probe's refusal reason or a recorded reason
why not); the macOS ``#launch`` click red diagnosed; Windows Tier B's
project folder to a plain-letter path, riding on the exit-gate release
run. After unit 16: the exit gate prepared for tier 1 (one final release
run and one final pull-request pipeline run at the final commit, each
read from its logs; the nine items graded with evidence; the owner's
items listed).

**P16-39 -- unit 12** (recorded before dispatch). One fresh agent from
``scratch/p16/orch/briefs/u12.txt`` (copy in ``_build/p16-orch/briefs/``),
checked by me against *How the remaining units are briefed* (unit 12's
placements: the FASTA path in the Limelight upload, 4d's repeated rows,
no figure from 5a's cut, ``D-020`` for users, ``PreRunChecks``' "Comet
runs in the run directory", the bound on a run's paths, 3.09 "the
newest", ``docs/limelight.rst`` on what the upload carries, per-platform
Percolator/XML/Limelight, ``D-016``'s deferral only if the mutation
section is touched) and against tier 1's later rulings (10b, 10c, 10d,
10e, 10f, 10g items) -- every one present. My edits before dispatch: the
twenty-second notes section named by full path and title; the 511-byte
pointer corrected to unit 3b's sign-off. With ``unit-standing.txt``; the
rule that a report written before its gates finish is not a report, in
its head. A documentation unit: no production behaviour changes; javadoc
only where item F names it. **No runner run.**

**Unit 12 accepted** (2026-12-04 ~15:45, by me; *Unit 12* under
*Sign-offs*): sixteen documentation commits ``63cc4a2`` .. ``c04f19e``;
my diff reading, an injection red and restored, ``docs-build.sh`` and
``--only docs,traceability`` green. Its five remainders placed (16d:
``PreRunChecks``' messages; 16c: ``D-016``'s paragraph,
``CometSearchCommands``' javadoc; 14b: ``citations.rst``; 16b: the
manifest's stale evidence words).

**P16-40 -- units 13 to 16 drafted** (recorded before any dispatch).
Briefs in ``scratch/p16/orch/briefs/`` (copies in
``_build/p16-orch/briefs/``), each naming the brief's sections by full
path and title, each with the rule that a report written before its gates
finish is not a report: **13** (``u13.txt``: ``releasing.rst`` and the
release checklist, ``release_notes.rst``, ``developer/security.rst``, the
developer tree's walk, the generated reference in CI, the Read the Docs
build reproduced locally and the hosted build unverified,
``.readthedocs.yaml``'s stale "no remote" words, ``CONTRIBUTING.rst``'s
two items); **14 split** into **14a** (``u14a.txt``: ``D-009``'s line on
every source file, the checks holding it red on the old line, historical
records left) and **14b** (``u14b.txt``: the licence audit, the MSI's WiX
MS-RL question from release run 15's Windows log -- no MSI artefact is
kept by the release workflow (checked: run 47269064170 has 0 artifacts),
the GPL-3.0 source offer, the sign-off empty, ``citations.rst``); **15**
(``u15.txt``: the six activities prepared, an agent review labelled as
such, 4c's focus ring and the disabled-while-focused controls listed for
the person); **16 split** into **16a** (``u16a.txt``: the link check,
``p16b-answers-1204b`` copied in, measure first), **16b** (``u16b.txt``:
control 4a, the performance self-test and caption, the stub census, the
check-workflows self-test, ``NoFixedSleepInStepsTest``,
``dev-verify.sh``'s mapping, the not-adopted words, the manifest's
evidence words), **16c** (``u16c.txt``: traceability's planned entries
and ``StepErrorTest``, the lean control, ``verifyReusable``'s fast test,
``testing.rst``'s placed words, ``PerformanceFixture``'s and
``CometSearchCommands``' comments) and **16d** (``u16d.txt``: 10e's three
remainders, ``PreRunChecks``' messages, the macOS ``#launch`` red
diagnosed from ``_build/p16-orch/rel13``..``rel15`` logs, Windows Tier
B's project folder). Order: 13, 14a, 14b, 15, 16a, 16b, 16c, 16d, then
the exit-gate preparation.

**STOPPED for tier 1** (2026-12-04 ~15:55, the twenty-second
orchestrator). The unit 12 agent found that the project folder cannot be
chosen, so on Windows an account name with a non-English letter makes
10f's refusal stop every search (*Blockers escalated*, the twenty-second
orchestrator: options A/B/C, my recommendation B). Tier 1's dispatch: "If
something needs tier 1 or the owner, stop." Nothing running; no
injection in place; tree clean; nothing pushed by me. **Next, after the
answer:** whatever unit it makes, and units 13 to 16 from the drafted
briefs (13, 14a, 14b and 15 do not depend on the answer).


**The twenty-first orchestrator** was dispatched by tier 1 on 2026-12-04
at ``ee51a5c`` (the brief, *Tier 1's rulings -- 2026-12-04, for the
twenty-first orchestrator: 10f's six items; the link check's 429s*, label
``p16b-answers-1204b``). What I found, checked myself: ``git status``
clean on ``main`` at ``ee51a5c``; no Maven, Java, ``build.sh`` or verify
process; no ``INJECTION-IN-PROGRESS.txt``; ``unit-standing.txt`` holds the
brief's *Build economy* section verbatim (compared by program).

**Tier 1's rulings for me** (``p16b-answers-1204b``): 10f's spectrum-name
refusal confirmed; **unit 10g** = item 2 (a Percolator folder holding a
character measured to break its XML -- the managed tools folder -- said
plainly at tool readiness and before the Percolator stage, never silent,
no repair) and item 3 (Comet parameter values that reach the pepXML
unescaped: measure, then refuse exactly the breaking characters in
exactly those values at parameter validation; no runner run); unit 16:
Windows Tier B's project folder to a plain-letter path (the accented
home stays; rides on the exit-gate release run), the macOS ``#launch``
click red diagnosed from evidence (no retry or wait), and the
documentation link check green honestly (no link skipped, no list
shortened, no 429 counted a pass, the 600 s limit not raised without
tier 1). Order: unit 11's local sign-off, 10g, then 12 to 16.

**The three Windows RAW nightly runs' other jobs, read** (08:02 UTC, from
the API): in all three, large dataset, both determinism jobs, fixture
acceptance, version matrix and tool manifest **success**; GUI suites,
Limelight sandbox and both performance jobs **failure** (stubs and the
no-profile red, as designed); "real checks" (the documentation link
check) still in progress -- not relied on. Only the Windows job is relied
on for unit 11.

**Unit 11 sign-off, my checks** (logs ``_build/p16-orch/u11s/``):

* **Diff read** (``2280ea9``..``e5c4e39``): ``WindowsRawSmoke`` (opt-in,
  ``-Dcometgui.matrix=true``; every offered Windows Comet with its three
  companions, ``THERMO_RAW_WINDOWS`` required of the probe, the RAW
  digest recorded, twice per Comet in fresh projects, repeat equal to
  first); ``VersionMatrixPairs.pair`` shared with an ``edits`` map (the
  matrix passes ``Map.of()``, so its behaviour is unchanged) and returns
  the run directory; ``MatrixSupport.sha256Of``/``Row.observed``;
  ``windows_raw_smoke.py`` (fetch by size and SHA-256; grade: every
  offered Comet's two rows, every check passed, the RAW D-019's, the
  fixture digest, spectra > 0, the golden compared exactly with the
  matrix's own ``compare_golden``, R-TEST-07 records checked, Maven's
  exit); ``nightly-windows-raw.sh`` (exit 3 off Windows, "not a pass");
  ``nightly.yml`` (JDK/Maven and Python provisioned in the Windows job);
  ``check-workflows.py``'s stub specimen now ``nightly-gui-tests.sh``;
  ``flakiness_check.py``'s opt-in registry; hardening K requires the step
  REAL and Ka plants a PHASE-15 stub (its harness-failure guard now asks
  for any stub, not a PHASE-15 one, since none is left); the two goldens
  and REVIEW.json (each the runner's candidate block with only
  ``fixture`` and ``why`` written); ``ion-trap-search.params`` (D-019's
  seven values). The green run's tip ``75aefa2`` differs from
  ``434e514`` only by the trigger; the red run's ``21afd73`` from it only
  by the trigger's branch and ``theoretical_fragment_ions = 0``.
* **A gap closed by me** (``53f9a42``): ``windows_raw_smoke.py
  --self-test`` (24 cases) was run by no gate -- the shape tier 1 had
  closed for 10a's grader and 10c's platform checks. Hardening control K
  now runs it (Kc, green on its OK line) and plants a grade that never
  compares a row with its reviewed golden (Kd, the self-test must exit 7
  naming "a count differing from the golden"); ``testing.rst``'s K row
  says so.
* ``--only workflows,flakiness,traceability,docs`` (at ``ee51a5c``): "4
  control(s) passed, 0 failed, in 111 seconds".
* **My injection** (recorded in ``INJECTION-IN-PROGRESS.txt`` first):
  ``windows_raw_smoke.py`` ``grade()``'s golden comparison replaced by
  ``golden = []`` (anchor 1 before, 0 after) -- ``--self-test`` exit 7,
  "FAILED -- 2 case(s): ['grade: no reviewed golden -> RED, the candidate
  printed', 'grade: a count differing from the golden -> RED naming
  it']"; restored, ``sha256sum -c`` OK, record deleted, self-test OK
  again.
* **AC-TST-11 tested** (``25dcc1f``, round 2's edit file applied by me):
  the planned entry removed; the check's note names run 47292791191 (job
  144904980441, ``75aefa2``) green and 47292794543 red;
  ``testing.rst``'s Thermo RAW row and ``test_fixtures.rst`` say so.
  ``docs-build.sh`` PASSED; ``--only docs,traceability`` "PASS docs",
  "PASS traceability: 8 injected defects caught"; the generated report's
  tally 53 automated, 11 partial, 8 planned, 8 human sign-off.

* ``-pl cometgui-app -am verify`` (at ``53f9a42``; test code changed):
  BUILD SUCCESS, 49:07 min; domain 1290, provenance 709 (2 skipped),
  process 316, results 1312, tools 1237 (1 skipped), install 1130 (2
  skipped), params-comet 2144, params-percolator 72, workflow 1108, ui
  849, app 617 (91 skipped -- the opt-in classes); 0 failures, 0 errors.
* ``--only hardening --jobs 1``, alone (at ``becffde``): "PASS hardening:
  37 controls in 605s"; "PASS Kc the Windows RAW grade's self-test: green
  with its own words"; "PASS Kd a grade that never compares with the
  golden: rejected (exit 7) with its own words"; census "43 step
  script(s) in 5 workflow(s): 39 real, 4 stub(s), 0 of them PHASE-15's".
  Tree clean; no injection record; ``/tmp/cometgui-*-probe-*`` 0; no
  Maven process.
* **No production Java changed** in unit 11, so no PIT.

**Unit 11 accepted** (2026-12-04 ~09:05, by me): commits ``2280ea9``,
``383c88d``, ``79426c1``, ``fa23d55``, ``e5c4e39`` (the agent's), and
``53f9a42``, ``25dcc1f`` (mine). AC-TST-11 is tested: the Windows Thermo
RAW smoke test through the product, green on nightly run 47292791191 and
red on a planted defect (47292794543); gate item 9 met on a hosted
Windows runner, which is not a clean user machine (the job's own header
says what it does not show). Unit 11 owes nothing to later units but
the user words (unit 12 may cite it; nothing new for users).

**P16-38 -- unit 10g** (recorded before dispatch). One fresh agent from
``scratch/p16/orch/briefs/u10g.txt`` (copy in ``_build/p16-orch/briefs/``)
with ``unit-standing.txt``; ``p16b-answers-1204b`` verbatim at its end
(checked by program); items 2 and 3 only; the rule that a report written
before its gates finish is not a report, in its head. My design
decisions in it: (a) one rule, one place, PIT-gated; the character sets
are 10f's measured ones, never a second copy; (b) item 2 judges the
folder of the Percolator executable the product would use against "&"
and "<" (10f's measurement for that path), says it at tool readiness and
before the Percolator stage on every route (new run, derived rerun), in
readiness and the run log, and replaces any generic "cannot write XML"
reason with this one; not a refusal of the search, no repair, the probe
not loosened; a registered (user-supplied) Percolator in such a folder
covered by the same message if the code shows the same silent loss (for
tier 1); every platform; (c) item 3 measured first on this host with
both pinned Comets through 10f's harness -- which values reach the
pepXML (line 303's ``<parameter value>`` and anywhere else, e.g.
``decoy_prefix`` in protein attributes), which of ``& < " > '`` break
which reader and the converter, which values can hold them at all --
committed as a table before code; a surprise (a product-written value, an
offered release's default) is a stop; refused at parameter validation,
every platform, plainly, path parameters left to 10f's guard; (d)
nothing else changes. Gates: module verify, targeted PIT, docs, quality,
params, paramui, workflow, percolator, install if touched, traceability
if touched, e2e alone. **No runner run** (tier 1: the tools behave the
same on every platform).

**Unit 10g dispatched** (2026-12-04 ~09:10): one fresh agent from
``scratch/p16/orch/briefs/u10g.txt``; nothing else live in the tree.

**Unit 10g round 1 read** (2026-12-04 ~12:40; ``_build/p16u10g/REPORT.txt``,
STATE DONE, written 12:37:36 after its last exit file 12:36:50; I checked
the exit files myself first: ``verify.exit`` 0 (13 modules, BUILD
SUCCESS, 50 min); ``gates.exit`` 0 "11 control(s) passed, 0 failed, in
2767 seconds" (docs, quality, shell, params, paramui, workflow,
percolator, results, pdv, limelight, provenanceui); ``e2e.exit`` 0 "1
control(s) passed, 0 failed, in 1779 seconds", alone; ``pit.exit`` 0;
tree clean; no injection record; no Maven). Commits ``6bb9d99`` (item 3's
measurement, ``e2e_harness.rst`` ``dev-e2e-xml-value-characters``, before
code), ``af7f7ef`` (item 3: ``XmlValueCharacterRule`` in
``CometValidator``, ``& < "`` refused in ``decoy_prefix``,
``pinfile_protein_delimiter``, the selected enzyme rows' name and the
sample row's residues -- measured: both releases, every reader and the
converter agree; ``>`` and ``'`` read; numeric and choice values cannot
hold them), ``d8591e0``/``477b134`` (item 2: ``PercolatorXmlFolder`` in
cometgui-domain, ``& <``; said on the Tool Manager row, in the Percolator
section, the Run section, as ``resolve-percolator``'s warning before the
stage and in the ``-X`` not-emitted provenance reason; managed and
registered builds), ``94d618f``, ``9c4f63f``, ``31833be`` (SpotBugs test
fixes). Agent's reds on the old code and PIT 13/13, 78/78, 35/35. **For
tier 1** (agent's): the enzyme-table rows are refused too (values Comet
writes unescaped, not metadata parameters); a registered Percolator meets
the same silent loss and is covered.

**Not accepted: round 2 needed** (my reading of the diff).
``PercolatorXmlFolder.limelightUnavailable(offer)`` gives the folder
notice for ANY Percolator whose path holds ``&`` or ``<`` -- including
3.09 and 4.x, which write no XML anywhere (the manifest declares none).
On Linux, where the default managed Percolator is 3.09, a user whose
home holds ``&`` would be told on every run, and on 3.09's Tool Manager
row, that the folder is why Limelight is unavailable with 3.09: a wrong
cause. Round 2 (``scratch/p16/orch/briefs/u10g-2.txt``, one fresh agent):
the notice only for a managed build the manifest claims XML_OUTPUT for
and the probe did not confirm; for a registered build, only what is
known, without claiming the cause; nothing for a build without XML; one
rule for every place; red on round 1's code for the 3.09 case; and a test
of the compatible-version rerun route (round 1 tested only the new
search). Item 3 not reopened.

**Unit 10g round 2 read** (2026-12-04 ~14:26; ``_build/p16u10g/r2/REPORT.txt``,
STATE DONE; exit files checked first: ``verify.exit`` 0 (``-pl
domain,params-comet,params-percolator,workflow,ui -am verify``, BUILD
SUCCESS, 22:47 min; ``verify-1.exit`` 1 was a SpotBugs finding in a new
test, fixed in ``f5eadd7`` before the green run); ``gates.exit`` 0 "10
control(s) passed, 0 failed, in 2667 seconds" (docs, quality,
percolator, limelight, workflow, paramui, shell, results, pdv,
provenanceui); ``pit.exit`` 0; tree clean; no injection record; no
Maven). Commits ``4794250`` (one rule in
``PercolatorXmlFolder.limelightUnavailable(ToolOffer)``: nothing if the
probe observed XML_OUTPUT; a managed build only when its
``unconfirmedClaims`` hold XML_OUTPUT -- so never 3.09 or 4.x; a
registered build in words that say only what is known; every place
round 1 added calls it; ``PercolatorRerunTest.limelightFolderNoticeBeforeTheRerunsStage``
covers the rerun route), ``89b97ba`` (``e2e_harness.rst``), ``f5eadd7``
(test-only). Agent's red on round 1's condition: seven tests in six
classes, the rerun-route test among them. PIT ``PercolatorXmlFolder``
25/25, ``XmlPathCharacterGuard`` 30/30, ``ResolutionMessages`` 35/35.
``e2e`` not rerun by round 2 (only the notice's condition changed;
round 1's ``e2e`` was green at ``31833be``): I agree -- no end-to-end
scenario holds "&" or "<" in a path, so no scenario's behaviour moved.

**Unit 10g sign-off, my checks** (logs ``_build/p16-orch/u10gs/``):

* **Diff read** (``6bb9d99``..``f5eadd7``): item 3 --
  ``XmlValueCharacterRule`` (params-comet validation, a PIT target) called
  once from ``CometValidator``, the characters
  ``XmlPathCharacterGuard.IN_ATTRIBUTE`` (one copy), two ERROR rules
  (``text.breaks_pepxml``, ``enzyme_table.row_breaks_pepxml``); path
  parameters left to 10f's guard. Item 2 -- ``PercolatorXmlFolder``
  (domain, PIT target; ``BREAKING = "&<"``, which
  ``XmlPathCharacterGuard.IN_TEXT`` now reads: one copy), used by
  ``ToolRowViewModel.capabilitiesText``, ``ResolutionMessages.folderReason``,
  ``RunViewModel.limelightNotice``, ``PercolatorSteps.ResolvePercolator``
  (``context.warn``) and ``PercolatorProvenance.reason`` (the ``-X``
  not-emitted reason) through ``PreRunChecks.limelightFolderNotice``; a
  notice, never a refusal; no probe, reader or repair changed. The
  measurement record (``dev-e2e-xml-value-characters``) is committed
  before the refusal code.
* **My injections** (recorded in ``INJECTION-IN-PROGRESS.txt`` first;
  anchors 1 before, 0 after; one Maven run of the two classes with
  ``-Dmaven.test.failure.ignore``): (I1) ``PercolatorXmlFolder`` with
  the managed build's XML-claim condition made ``if (false)`` (round 1's
  rule) -- ``PercolatorXmlFolderTest`` 7 run, 1 failed
  (``managedClaimingNoXml:200``, ".../3.09/bin/percolator ==> expected:
  <Optional.empty> but was: <Optional[Limelight export is una..."); (I2)
  ``CometValidator`` without the ``XmlValueCharacterRule.check`` call --
  ``XmlValueCharacterRuleTest`` 7 run, 4 failed (``textsRefused:87``,
  ``several:120``, ``selectedRowRefused:158``, ``searchOrSampleOnly:243``,
  "expected: <1> but was: <0>"). Restored, ``sha256sum -c`` OK, record
  deleted, tree clean.
* **Targeted PIT** (mine): ``PercolatorXmlFolder`` 25 generated, 25
  killed; ``XmlValueCharacterRule`` 20 generated, 20 killed;
  ``/tmp/cometgui-*-probe-*`` 0 before and after.
* **Module verify** (mine, at ``f5eadd7``; ``-pl domain,params-comet,
  params-percolator,workflow,ui -am verify``): BUILD SUCCESS, 22:50 min;
  domain 1297, provenance 709 (2 skipped), process 316, results 1312,
  tools 1237 (1 skipped), params-comet 2151, params-percolator 76,
  workflow 1114, ui 854; 0 failures, 0 errors. (cometgui-app's code is
  unchanged by 10g; round 1's 13-module verify covered it.)
* **Gates not rerun by me**, with why: the agents' batches ran every
  harness that reads what 10g changed (round 1: docs, quality, shell,
  params, paramui, workflow, percolator, results, pdv, limelight,
  provenanceui, and e2e alone; round 2 the same less params, after its
  last change); ``hardening`` and ``install`` anchor on nothing 10g
  touched (no harness names its files); ``pipeline`` reads no Java and is
  red only on the link check's 429 (unit 16). **No runner run**: Comet's
  and Percolator's handling of these characters is the same on every
  platform (tier 1's item 3), and item 2's notice is platform-free code.
* **Conditions met** (``p16b-answers-1204b``): item 2 -- never silent: at
  tool readiness (Tool Manager row, Percolator section, Run section) and
  before the Percolator stage on both routes (new search, compatible
  rerun: warning and provenance reason), naming the folder and the
  character with its U+ code, Limelight export unavailable, no repair;
  item 3 -- measured first and committed; exactly ``& < "`` refused in
  exactly the values measured to reach the pepXML unescaped, at
  parameter validation, every platform; tests red without each; PIT.

**Unit 10g accepted** (2026-12-04 ~14:55, by me): commits ``6bb9d99``,
``af7f7ef``, ``d8591e0``, ``477b134``, ``94d618f``, ``9c4f63f``,
``31833be`` (round 1), ``4794250``, ``89b97ba``, ``f5eadd7`` (round 2).
**For tier 1:** (1) the enzyme-table rows that ``sample_enzyme_number``
and ``search_enzyme_number`` select are refused too -- not metadata
parameters, but values Comet writes unescaped into the pepXML (measured);
(2) a REGISTERED Percolator in such a folder met the same silent loss
and is now covered, in words that do not claim the folder as the cause
(nothing declares what a registered build can do); (3) round 1 would have
blamed the folder for 3.09/4.x, which write no XML -- caught at my
sign-off and fixed in round 2. **To unit 12:** the sentences in both
reports' "SENTENCES UNIT 12 MUST CARRY"; the unit 12 brief
(``scratch/p16/orch/briefs/u12.txt``, item A.4b) now carries them.

**STOPPED for context** (2026-12-04 ~14:55, the twenty-first
orchestrator, near 300k tokens). Accepted by me: units 11 and 10g.
Nothing running; no injection in place; tree clean; nothing pushed by me
(no runner run was needed). **A successor's first job:** unit 12 from
``scratch/p16/orch/briefs/u12.txt`` (copy in ``_build/p16-orch/briefs/``;
brought up to date by me: the brief's sections named by full path and
title, item A.4b for 10g) -- read it against the placements in *How the
remaining units are briefed* before dispatch; then 13 to 16 with their
placements and tier 1's list in ``p16b-answers-1204b`` (unit 16: the
link check's 429s honestly green, Windows Tier B's project folder moved
to a plain-letter path, the macOS ``#launch`` click red diagnosed). The
"real checks" job (documentation link check) of the three Windows RAW
nightly runs was still running at 08:02; read its outcome for unit 16's
link-check measurements.

**The twentieth orchestrator** was dispatched by tier 1 on 2026-12-04 at
``37f13c0`` (the brief, *The owner's answer and tier 1's ruling --
2026-12-04, for the twentieth orchestrator: Comet's pepXML on Windows;
'&' in paths (unit 10f)*, label ``p16b-owner-1204``). What I found,
checked myself: ``git status`` clean on ``main`` at ``37f13c0``; no
Maven, Java, ``build.sh`` or verify process; no
``INJECTION-IN-PROGRESS.txt`` under ``_build/p16-orch/``;
``unit-standing.txt`` holds the brief's *Build economy* section verbatim
(compared by program).

**The owner's answer and tier 1's ruling for me** (``p16b-owner-1204``):
**refuse clearly, for this release.** Part A: on Windows only, before the
run starts and at readiness, a non-ASCII character in the run (project)
folder's path and in each spectra file's folder path -- every path Comet
writes into its pepXML -- is refused with a plain message in 10b's shape
naming the folder and the letters, with an example such as
``C:\CometData``; nothing else changes (Comet's output,
``resolve_fullpaths``, goldens, digests, Linux and macOS); the validator
not loosened; tests red without it, ASCII passes, "é" refused for both,
never off Windows; targeted PIT; unit 12 documents it as a known
limitation, a repair or relative paths noted for a later release. Part B
(tier 1): on every platform, **measure first** which characters break
which tool's XML that the product or converter reads (Percolator's XML;
Comet's pepXML), then refuse exactly those characters in exactly the
paths that tool writes, before that stage, plainly; nothing unmeasured
refused; tests red without it; targeted PIT; unit 12 documents it. **At
most one release run (15)** for 10f, purpose stated before the push: the
Windows refusal of an accented run folder before Comet starts, and
whether run 14's macOS ``#launch`` click red recurs. Then unit 11
(P16-32; its brief updated first) and 12 to 16.

**P16-37 -- unit 10f** (recorded before dispatch). One fresh agent from
``scratch/p16/orch/briefs/u10f.txt`` (copy in ``_build/p16-orch/briefs/``)
with ``unit-standing.txt``; ``p16b-owner-1204`` verbatim at its end
(checked by program); the rule that a report written before its gates
finish is not a report, in its head. My design decisions in it: (a) both
parts' decision logic in PIT-gated pure class(es) (beside
``CometParamsPathGuard`` or in ``org.cometgui.tools.*``), called from
``PreRunChecks.check`` (readiness, preparation, ``validate-configuration``)
and from any route to the Percolator stage that bypasses it; no second
copy of a rule; (b) Part A judges the absolute path of the project's runs
directory as Comet sees it, and each spectrum file's folder; **the
spectrum file's own name** is judged too only if Comet's source shows the
``-N`` base or the name reaching the pepXML by the same narrow route
(condition 1's "every path Comet writes into its pepXML"), and then run
15 measures a spectrum named with "é" in an ASCII folder -- either way
named for tier 1; (c) Part A's line is ASCII, as 10b's (run 14's ``E9``
is a code-page byte); (d) the message in 10b's shape, one per offending
folder, plain words first; (e) Part B measured on this host before any
code, with the real binaries: the characters ``& < > " '`` in a folder
name used as the runs folder, a spectrum folder and the FASTA folder for
Comet (both offered releases), and as the run folder and Percolator's own
executable folder for Percolator 3.07.1 (the release that writes XML on
Linux); each document tried by the product's readers and the converter's;
one committed table decides what is refused; a surprise in the table
(a platform-specific break, a path the user cannot choose) is a stop; (f)
Part B refuses on every platform exactly the measured characters in
exactly the measured paths, Percolator's only when the run will have
Percolator write XML; a refusal in the managed tools folder is named for
tier 1 and unit 12; (g) nothing else changes, nothing loosened, and an
existing test, golden or scenario holding a character Part B would
refuse is a stop for that item. **Tier B on Windows** keeps its project
and spectra under "protéomique run" (FreshHome): its ``#run`` would now
be refused; it is not changed (``p16b-answers-1203``: no scenario changed
to avoid the encoding fault; 10c is closed and ``#install`` stops
earlier, a named remainder); the agent states from the code what it
would meet, for tier 1. **Run 15's checks:** check 5c extended (or 5d)
to drive the product's ``CometWorkflow.check``/``prepare`` on Windows
with an ASCII control, an "é" project folder, an "é" spectrum folder
(and an "é" spectrum name if (b) decides so), each refused with 0 run
directories, 0 ``comet.params``, 0 Comet outputs; a graded Part B case on
every platform if Part B refuses anything; check 8 kept. The agent's
round ends PAUSED FOR A RUNNER RUN; I push run 15 with its purpose stated
here first. Gates named in the brief; ``e2e`` alone, detached; I run
``pipeline`` and ``hardening`` at sign-off.

**Unit 10f round 1 dispatched** (2026-12-04): one fresh agent; nothing
else live in the tree.

**Unit 10f round 1 read** (2026-12-04 ~04:50;
``_build/p16u10f/REPORT.txt``, STATE PAUSED FOR A RUNNER RUN; before
reading it I checked its exit files myself: ``verify.exit`` 0 -- "BUILD
SUCCESS", 19:18 min; ``gates.exit`` 0 -- "12 control(s) passed, 0
failed, in 2757 seconds (45m57s)" (docs, quality, workflows, shell,
params, workflow, percolator, paramui, results, pdv, limelight,
provenanceui); ``e2e.exit`` 0 -- "1 control(s) passed, 0 failed, in 1765
seconds"; ``pit.exit`` 0; ``rpc-linux.exit`` 0; tree clean; no
injection record). Commits ``ae96393`` (the measurement, before any Part
B code: ``docs/developer/e2e_harness.rst``, label
``dev-e2e-xml-path-characters``), ``ca078d6``, ``924054a``,
``45b3d6b``. ``CometPepXmlPathGuard`` (Part A, Windows, above U+007F in
the runs folder, each spectrum folder and each spectrum file's name --
decision (b): Comet's source shows the name reaching the pepXML by the
same narrow route) and ``XmlPathCharacterGuard`` (Part B, every
platform), both in ``org.cometgui.params.comet.validation``, called from
``PreRunChecks.check`` and ``percolatorProblems`` (a search's readiness,
prepare and ``validate-configuration``; the compatible-version rerun; the
derived run's ``validate-configuration``). **The measurement** (real
pinned binaries on this host; every reader -- ``CometPepXmlValidator``,
``PepXmlSearchHitReader``, ``PoutDocument``, the JDK parser, the pinned
converter v2.8.1 itself -- agreed in every case): ``>`` and ``'`` break
nothing; ``&`` and ``<`` break every path a tool writes unescaped, ``"``
only inside an attribute; Comet 2026.03.0 escapes the runs and spectrum
folders in its header, 2026.02.2 does not; both leave the spectrum
file's name (``spectrum_query/@spectrum``) and every path parameter's
value (``<parameter value>``, the FASTA or the ``-D`` index, ``peff_obo``)
unescaped; Percolator 3.07.1 leaves its whole command line (the runs
folder, its own path) unescaped. So Part B refuses ``& < "`` in spectrum
names and set path parameters (and, before 2026.03.0, the runs and
spectrum folders) before every search, and ``& <`` in the runs folder and
Percolator's path only when the command writes XML. Release checks
``5d`` (Windows: ASCII control prepared; "é" in the project, a spectrum
folder and a spectrum name each refused with 0 runs, 0 ``comet.params``,
0 Comet outputs) and ``9`` (every platform: a FASTA folder holding ``&``
refused; ASCII control prepared). **For tier 1** (the agent's findings):
(1) Percolator in a folder holding ``&`` or ``<`` -- the managed tools
folder included, i.e. a home path holding them -- is already not
observed as XML-capable by the product's probe, so such a user gets "no
XML"/Limelight unavailable on every platform rather than this refusal;
(2) Comet echoes every parameter value unescaped, so a non-path value
holding ``& < "`` (``decoy_prefix``, say) would break the pepXML too --
outside the ruling (paths), not refused; (3) Windows Tier B's ``#run``
(project and spectra under "protéomique run") would now be refused at
readiness (two problems) and time out waiting for "The workflow engine
can run this search."; today ``#install`` stops earlier (10c's named
remainder); not changed. **A gap to close before sign-off:**
``verify-e2e-gates.sh`` grades only the check-6 ``--self-test`` line, not
the new "10 pre-run transcripts" line -- a self-test no gate requires
(the shape 10c round 3 closed for check 6).

**Release run 15, purpose stated before the push** (the ONLY run
``p16b-owner-1204`` allows for 10f): ``phase16/release-15`` = the tree at
``45b3d6b`` plus this work-log commit (unit 10f round 1; nothing else
but ``handoffs/``) plus the one-line P16-1 trigger, pushed by me.
Purpose: (a) **10f, graded** -- Windows check 5d: the product's own
``CometWorkflow.check``/``prepare`` refuses an accented project folder, an
accented spectrum folder and an accented spectrum name before Comet
starts (0 runs, 0 ``comet.params``, 0 Comet outputs) and prepares the
ASCII control; check 5c 8/8 as before; (b) **10f, graded** -- check 9 on
all three platforms: a FASTA folder holding ``&`` refused before Comet,
the ASCII control prepared (the agent's one uncertainty: on Windows the
check's stand-in ``comet`` file must be seen as executable); (c)
**recorded** -- whether run 14's macOS ``#launch`` click red ("a click on
#nav-tool-manager did not select it") recurs; if it does, it goes to
unit 16 or tier 1. Expected otherwise: Windows checks 7 and 8 as in run
14, Tier B red at the "two installs" wait (named remainder); Linux Tier B
26 graded green and step 16 exit 70; macOS platform checks and smoke
PASSED. If (a) or (b) is red for a product reason, a fresh round 2 fixes
it locally; there is no run 16 without tier 1. My local sign-off checks
run while the runner runs.

**Release run 15 pushed** (2026-12-04 ~04:46 UTC): ``phase16/release-15``
tip ``21cc493`` (``cb3c395`` plus the trigger commit, whose whole diff is
the five-line ``push`` trigger naming this branch, as run 14's), built
by ``_build/p16-orch/push-trigger.sh`` without touching the working tree:
https://github.com/mriffle/CometGUI/actions/runs/47269064170.

**Release run 15 read** (47269064170, all three jobs completed by 05:04
UTC; logs ``_build/p16-orch/rel15/``, read from each job's own log):

* **Windows** (job ``144826876996``): check 5c 8 of 8 as before; **check
  5d 4 of 4 (graded)** -- "[PASS] 5d the ASCII control: not refused --
  PREPARED"; "[PASS] 5d project-e-acute|spectra-e-acute|name-e-acute:
  refused before Comet started by the Windows pepXML guard alone, naming
  U+00E9; runs: 0, comet.params: 0, Comet outputs: 0"; **check 9 2 of 2
  (graded)** -- the ASCII control prepared, "fasta-amp on windows: refused
  before Comet started by the XML character guard alone, naming U+0026";
  the agent's uncertainty (the stand-in ``comet`` seen as executable) did
  not bite; checks 7 and 8 (DIAGNOSTIC) as in run 14 (REPAIRED for the
  four accented Percolator documents; Comet's pepXML from the accented
  run folder ``E9`` at offset 387, refused by ``CometPepXmlValidator``);
  "release-platform-checks.sh: PASSED on windows". Tier B ``#install``
  red at the "two installs" wait (named remainder); its last readiness
  text now holds both the 10f refusal of the runs folder under
  "protéomique run" and "Percolator 3.09 ... is not installed".
* **Linux** (job ``144826877100``): check 9 2 of 2, "PASSED on linux";
  Tier B "GRADED GREEN: 26 test method(s)", Limelight 2 and no-XML 17
  graded green; ended at step 16 (sign and notarise) exit 70, as run 14.
* **macOS** (job ``144826876779``): check 9 2 of 2, "PASSED on macos";
  smoke "PASSED -- M0-M12 ... L5-L11"; **Tier B red at ``#launch`` again**:
  "a click on #nav-tool-manager did not select it" (13 s; run 14 the
  same; run 13 passed it). Runner image ``macos-26-arm64`` 20261123 in
  runs 13 and 14, 20261130 in run 15, so the image is not what changed
  between 13 and 14. **It recurs: recorded for unit 16** (diagnose the
  click on the macOS runner; nothing in 10e or 10f touches the
  interface).

**Unit 10f signed off by me** (2026-12-04; logs ``_build/p16-orch/u10fs/``):

* **Diff read** (``ae96393``..``45b3d6b``): the two guards as described
  above, pure and PIT-gated, one ASCII rule shared with 10b
  (``CometParamsPathGuard.notPlain``/``listed``); ``PreRunChecks`` calls
  ``CometPepXmlPathGuard.refusals`` (Windows flag) and
  ``XmlPathCharacterGuard.cometRefusals`` in ``check``, and
  ``percolatorRefusals`` in ``percolatorProblems`` only when
  ``PercolatorCommand.writesXml()``; nothing in Comet's or Percolator's
  command lines, ``comet.params``, goldens, digests, provenance or the
  10e repair changed; the validator and readers untouched. The
  measurement record is committed (``e2e_harness.rst``,
  ``dev-e2e-xml-path-characters``) before the Part B code.
* **Module verify** (``-pl cometgui-params-comet,cometgui-workflow -am
  verify``): BUILD SUCCESS, 19:16 min; domain 1290, provenance 709 (2
  skipped), process 316, results 1312, tools 1237 (1 skipped),
  params-comet 2144, params-percolator 72, workflow 1108; 0 failures.
* **Targeted PIT** (mine) over ``CometPepXmlPathGuard``,
  ``XmlPathCharacterGuard`` and ``CometParamsPathGuard``: 69 generated,
  69 killed (21, 30, 18); ``/tmp/cometgui-*-probe-*`` 0 before and after.
* **My injections** (recorded in ``INJECTION-IN-PROGRESS.txt`` first; old
  anchors 0 after; one run of the four test classes with
  ``-Dmaven.test.failure.ignore``; restored; ``sha256sum -c`` OK; record
  deleted; classes recompiled): (I1) ``CometPepXmlPathGuard`` judging the
  runs folder as "" -- ``CometPepXmlPathGuardTest`` 6 run, 2 failed
  (``runsFolder``, ``order``), ``PathCharacterRefusalsTest``
  ``windowsRefusesAccentedPaths`` and ``windowsRefusalCreatesNoRun``
  ("nothing blocks the run ==> expected: <true> but was: <false>"); (I2)
  ``XmlPathCharacterGuard.IN_ATTRIBUTE`` without ``"`` --
  ``XmlPathCharacterGuardTest`` 8 run, 3 failed (``database``,
  ``spectrumName``, ``headerPathsByRelease``); (I3) ``PreRunChecks``
  judging Percolator's paths without XML (``writesXml() || true``) --
  ``PathCharacterRefusalsTest.percolatorWritingXml`` ("no XML asked for,
  nothing judged ==> expected: <[]> but was: <[The project's runs folder
  .../r&uns/...") and ``PercolatorRerunTest`` 26 run, 1 error (the rerun
  refused). The agent's red on the old ``PreRunChecks``: 31 run, 6 failed.
* **A gap closed by me** (``a9208e7``): ``verify-e2e-gates.sh`` control P
  graded only the check-6 ``--self-test`` line; it now requires the second
  line ("PASSED -- 10 pre-run transcripts graded as expected") too. Shown:
  ``release-platform-checks.sh --self-test`` with the pre-run half removed
  exits 0 and the old condition grades it green, the new condition red
  (the sandbox is a ``git archive HEAD``, so the injection was graded by
  the control's own condition on a copy, not by a committed defect);
  control P green restored in my ``e2e`` run below.
* **Gates** (mine, at ``a9208e7``): ``--only e2e,shell,pipeline --jobs 3``
  -- e2e 53 PASS (1778 s), shell 30 PASS (627 s), **pipeline FAIL**
  (3535 s) on one step only: the nightly documentation link check, "1
  broken link(s)": ``https://github.com/UWPR/Comet/blob/v2026.02.2/Comet.cpp``
  answered "429 Too Many Requests" past ``linkcheck_rate_limit_timeout``
  (600 s); 339 links checked, 233 working. Every other step of the local
  nightly and release pipelines OK, the release platform checks among
  them (exit 0, 27 s). 10f adds no link. Not rerun: GitHub's web rate
  limit is the root cause, and the link check's behaviour under it is
  unit 16's (its placement: the link check's run time; note that a
  credential helps api.github.com, not github.com's web pages). Recorded,
  not counted green. ``--only hardening`` alone: see below. The agent's
  12-control batch and its ``e2e`` alone were at ``45b3d6b``.
* ``--only hardening --jobs 1``, alone: "1 control(s) passed, 0 failed,
  in 597 seconds" (35 controls). Tree clean; no injection record;
  ``/tmp/cometgui-*-probe-*`` 0.
* **Conditions met.** Part A 1-4: on Windows only, before the run and at
  readiness, the runs folder, each spectrum folder and each spectrum
  name refused, plainly, ``C:\CometData``; nothing else changed;
  validator not loosened; red without it, ASCII passes, "é" refused for
  each, never off Windows; PIT; run 15 shows it on Windows (5d). Part B
  1-3: measured first, committed; exactly the measured characters in the
  measured paths refused on every platform before the stage; red without
  it; PIT; run 15 shows a case on each platform (9). Part A 5 and Part B
  3's words: unit 12.

**For tier 1 from 10f:** (1) the spectrum file's own NAME is judged
(decision (b); Comet's source and run 15's ``name-e-acute`` case); (2) a
Percolator in a folder holding ``&`` or ``<`` -- including the managed
tools folder, i.e. a home path holding them -- is not observed as
XML-capable by the product's probe, so such a user meets "no XML" and no
Limelight on every platform, not this refusal; (3) Comet echoes every
parameter value unescaped, so a non-path value holding ``& < "``
(``decoy_prefix``, say) would break its pepXML -- outside the ruling,
not refused; (4) Windows Tier B's run folder under "protéomique run" is
now refused at readiness (seen in run 15's ``#install`` text); the
scenario is not changed and ``#install`` stops first (10c's remainder);
(5) the macOS ``#launch`` click red recurred in run 15 -- unit 16; (6) the
link check's 429 from github.com web pages -- unit 16.

**Unit 11 dispatched** (2026-12-04 ~06:20): one fresh agent from
``scratch/p16/orch/briefs/u11.txt`` (P16-32; copy in
``_build/p16-orch/briefs/``), brought up to date by me first: Percolator
3.07.1's XML is now observed on Windows (unit 10e, run 14), and the 10b
and 10f refusals bind any Windows run it builds (RAW file, FASTA and
project on plain ASCII paths without ``& < "``). Nothing else live in
the tree.

**Unit 11 round 1 read** (2026-12-04 ~07:40;
``_build/p16u11/REPORT.txt``, STATE PAUSED FOR A RUNNER RUN, written at
07:37:06 after its last exit file, 07:36:17; I checked the exit files
myself: ``docs.exit`` 0 "docs-build.sh: PASSED."; ``gates4.exit`` 0 "4
control(s) passed, 0 failed, in 115 seconds" (docs, traceability,
workflows, flakiness); ``verify.exit`` 0 (``-pl cometgui-app -am
verify``, BUILD SUCCESS, 2989 s); ``hardening.exit`` 0 "1 control(s)
passed, 0 failed, in 612 seconds" (35; K: "39 real, 4 stub(s), 0 of them
PHASE-15's"); tree clean). Commits ``2280ea9``, ``383c88d``, ``79426c1``.
Design: one opt-in JUnit class ``org.cometgui.app.matrix.WindowsRawSmoke``
(``-Dcometgui.matrix=true``) run by ``scripts/ci/nightly-windows-raw.sh``
(now real; exit 3 off Windows, "not a pass") in ``nightly.yml``'s Windows
job: the product's Tool Manager installs every Comet offered on
windows-x86-64 (2026.02.2, 2026.03.0) with the three Thermo companions,
and Percolator 3.07.1; each Comet's probe must observe
``THERMO_RAW_WINDOWS``; the version matrix's own pair run on
``ph050213_18.raw`` (fetched once by size and SHA-256, never committed)
against the committed WH8102 FASTA with ``D-019``'s seven values
(``fixtures/synechococcus-wh8102/ion-trap-search.params``, new), the RAW
recorded in provenance at its digest, spectra > 0, and a repeat in a
fresh project equal on every golden value; ``scripts/ci/windows_raw_smoke.py``
grades it (no golden is RED with the candidate printed, never written;
``--self-test`` 24 cases). Stub censuses follow (control K requires the
script real; Ka plants a PHASE-15 stub). No production Java changed. No
ThermoRawFileParser anywhere.

**Nightly run, purpose stated before the push** (the first of unit 11's
runner runs; the measuring run): ``phase16/windows-raw-1`` = the tree at
``79426c1`` plus this work-log commit plus a three-line P16-1 ``push``
trigger in ``nightly.yml`` naming the branch, pushed by me. Purpose:
measure, on ``windows-latest``, the product's own install, probe and
workflow on the RAW file; expected the Windows job's RAW step RED, exit 1,
only for want of reviewed goldens ("no reviewed golden for
comet-<c>_percolator-3.07.1 ...", two "CANDIDATE GOLDEN" blocks), every
other check of each of the four runs passed, the RAW digest D-019's, the
first run equal to its repeat. The other nightly jobs run with known
outcomes and are not read for this unit. Any other red is a finding; if
the product cannot read the RAW file where unit 1's bare tools did, the
unit's stop rule applies.

**The measuring nightly run read** (``phase16/windows-raw-1``, tip
``fafd8f4`` = ``586843e`` plus the three-line trigger; run 47290809388;
Windows job ``144898485715``, 07:38-07:41 UTC; log
``_build/p16-orch/wraw1/``): exactly as designed. RAW fetched by pin
(9,961,477 bytes, ``b5ebbb2e...01c6c``); fixture digest ``08b968fb...3d4b``;
Maven "Tests run: 1, Failures: 0" (72 s; Maven 137 s); four rows
"passed", each with ``THERMO_RAW_WINDOWS`` observed and the three
companions; 3,531 spectrum queries each; **Comet 2026.02.2: 901 PSMs and
755 peptides at the default cutoff; 2026.03.0: 936 and 807**; every repeat
equal to its first run on every value (counts and identifier digests);
"windows-raw-smoke: RED -- 2 Comet release(s), 2 problem(s)", both "no
reviewed golden"; two candidate goldens printed. (Unit 1's bare tools,
other settings: 906 / 787.) The other nightly jobs were not read for
this unit. **Next: unit 11 round 2** (one fresh agent): commit the two
goldens from these candidates with their review records (R-TEST-07),
nothing else changed unless a defect is found; then my green run
(``phase16/windows-raw-2``) and the planted-defect run
(``phase16/windows-raw-red-1``, P16-16: one commit setting
``theoretical_fragment_ions = 0`` in ``ion-trap-search.params``), then my
sign-off.

**Unit 11 round 2 read** (2026-12-04 ~08:30; ``_build/p16u11/r2/REPORT.txt``,
STATE PAUSED FOR A RUNNER RUN; exit files checked: ``docs-build.exit`` 0,
``gates.exit`` 0 -- "3 control(s) passed, 0 failed" (docs,
traceability, proteome)). Commits ``fa23d55`` (the two goldens, extracted
by program from the measuring run's candidates, with REVIEW.json
records) and ``e5c4e39`` (words, the map note, ``.gitattributes``).
Local proofs: the grade GREEN on the saved runner rows with the goldens;
RED with the tracked golden's PSM count 901 -> 902 (recorded, restored)
and with an observed count 807 -> 806; ``--self-test`` 24 cases.

**Two nightly runs, purposes stated before the push:** (a)
``phase16/windows-raw-2`` = the tree at this commit plus the three-line
P16-1 trigger: the Windows job must end "windows-raw-smoke: GREEN -- 2
Comet release(s), 0 problem(s)" with no candidate block -- the green
proof against the reviewed goldens on a fresh runner; a golden red there
is a finding (cross-runner instability), never a reason to retake. (b)
``phase16/windows-raw-red-1`` = the same plus one planted-defect commit
(P16-16; ``_build/p16u11/r2/planted-defect-theoretical-fragment-ions-0.patch``:
``theoretical_fragment_ions = 0`` in ``ion-trap-search.params``): must
end RED with a golden mismatch for each Comet. Other nightly jobs not
read for this unit.

**The two nightly runs read** (logs ``_build/p16-orch/wraw2/`` and
``_build/p16-orch/wrawred1/``): (a) ``phase16/windows-raw-2`` (tip
``75aefa2``), run 47292791191, Windows job ``144904980441`` **success**:
RAW by pin; "equal to its reviewed golden" for both Comets;
"windows-raw-smoke: GREEN -- 2 Comet release(s), 0 problem(s)";
"nightly-windows-raw.sh: GREEN -- every offered Windows Comet read the
RAW file through the product, equal to its reviewed golden". (b)
``phase16/windows-raw-red-1`` (tip ``21afd73`` = trigger ``e439e80`` plus
the planted ``theoretical_fragment_ions = 0``), run 47292794543, Windows
job ``144904990358`` **failure** as designed: four rows still "passed",
then 16 golden reds per Comet (e.g. 2026.02.2 "psms.tsv.passingDefaultCutoff
expected 901, observed 855", "peptides ... expected 755, observed 716");
"windows-raw-smoke: RED -- 2 Comet release(s), 32 problem(s)". A
correction from round 2's agent: 906 / 787 is ``D-019``'s Linux search of
a converted mzML; unit 1's bare tools on the RAW file on Windows gave 873
/ 761 (2026.02.2) and 894 / 767 (2026.03.0).

**STOPPED for context** (2026-12-04 ~08:40, the twentieth orchestrator,
past 300k tokens). **Unit 11 is NOT yet accepted**: its runner evidence
is complete (measuring, green and planted-defect runs above), but my own
local sign-off is not done. **A successor's first job:** sign off unit 11
from ``2280ea9``..``e5c4e39``: read the diff (``WindowsRawSmoke``,
``MatrixSupport``, ``VersionMatrixPairs`` -- the matrix's behaviour
unchanged with ``Map.of()`` --, ``windows_raw_smoke.py``,
``nightly-windows-raw.sh``, ``nightly.yml``, the hardening census K/Ka
change, ``check-workflows.py``, ``flakiness_check.py``, the goldens and
REVIEW.json records, the words); run ``--only hardening`` alone and
``--only workflows,flakiness,traceability,docs``; ``-pl cometgui-app -am
verify`` (test code changed); a local injection of your own (e.g. the
grade's golden comparison); then apply round 2's
``_build/p16u11/r2/ac-tst-11-tested.edit.txt`` (AC-TST-11 tested, with
run 47292791191's IDs) with ``--only traceability`` and docs-build, by a
fresh agent or as your own small edit. Then unit 12 from the draft
``_build/p16-orch/briefs/u12.draft.txt`` (copy it to
``scratch/p16/orch/briefs/u12.txt``, check it against the placements
above, and add any 11 finding), then 13 to 16. Unit 16 also owes, from
me: the macOS ``#launch`` click red (recurred in run 15), and the link
check's GitHub web-page 429 (``pipeline`` red in my 10f batch). Nothing
running; no injection in place; tree clean. Pushed by me:
``phase16/release-15``, ``phase16/windows-raw-1``, ``phase16/windows-raw-2``,
``phase16/windows-raw-red-1``.

**The nineteenth orchestrator** was dispatched by tier 1 on 2026-12-03 at
``42a52d0`` (the brief, *The owner's answer -- 2026-12-03, for the
nineteenth orchestrator: Percolator's XML on Windows (unit 10e)*, label
``p16b-owner-1203``). What I found, checked myself: ``git status`` clean
on ``main`` at ``42a52d0``; no Maven, Java, ``build.sh`` or verify
process; no ``INJECTION-IN-PROGRESS.txt`` under ``_build/p16-orch/``;
``unit-standing.txt`` holds the brief's *Build economy* section verbatim
(compared by program).

**The owner's answer for me** (``p16b-owner-1203``): **option B, repair
that line.** On Windows only, CometGUI re-encodes only the bytes of the
``<command_line>`` element of Percolator's XML, only when they are not
already valid UTF-8 and only when the rest of the document is strict
UTF-8 and the copy then parses strictly; decoded with the system ANSI
code page read at run time, never a hard-coded 1252; Percolator's
original kept byte for byte in the run directory, both digests and the
repair in provenance, the converter reading the repaired copy; the
capability probe applies the same rule; proofs including run 13's real
bytes, two code pages, never off Windows, targeted PIT; **release run 14
the last for 10d/10e**; Comet's pepXML from an accented run folder
**measured** and brought to tier 1 if it carries code-page bytes that
the converter or product reads (no repair of another tool's file without
a ruling); unit 12 explains the repair. Then unit 11 (P16-32) and 12 to 16.

**P16-36 -- unit 10e round 2** (recorded before dispatch). One fresh
agent from ``scratch/p16/orch/briefs/u10e-2.txt`` (copy in
``_build/p16-orch/briefs/``) with ``unit-standing.txt``;
``p16b-owner-1203`` verbatim at its end (checked by program); round 1's
brief ``u10e.txt`` binds it (its *Never* and *Gates*); the rule that a
report written before its gates finish is not a report, in its head. My
design decisions in it: (a) one repair rule in one class, used by the
stage and the probe, with the platform and code page as inputs, answering
NOT NEEDED / REPAIRED / REFUSED; (b) only the ``<command_line>`` element's
text bytes, located exactly -- none or more than one such element in a
document that is not strict UTF-8 is REFUSED, never guessed; every other
byte proved identical by a test; (c) strict UTF-8 (a ``REPORT`` decoder)
outside the element before, the product's own strict reader and the
converter input's checks after; nothing escaped or invented; a byte
undefined in the code page REFUSED, never a replacement character; (d)
both files in the run directory, the original under a name saying so,
every reader on the repaired copy, the run's file list and
``provenance.json`` naming both with digests, element and code page; the
developer provenance documentation updated where fields change (user
words are unit 12's); (e) off Windows NOT NEEDED without inspection --
no golden, pinned digest or determinism artefact moves on Linux, or it
stops; (f) the probe judges through the same rule, otherwise exactly as
strict. **The code page comes from the same source as unit 9's
``NarrowCommandLineGuard``** (``sun.jnu.encoding``, which the JDK takes
from ``GetACP()``), so the guard and the repair cannot disagree.
Condition 8 is measured, not repaired: from Comet's source and runs 7, 12
and 13's logs, and by a labelled DIAGNOSTIC in
``release-platform-checks.sh`` for run 14 that runs the pinned Windows
Comet as the product does in a folder holding "é" and prints the
pepXML's non-ASCII bytes and whether the product's and converter's
readers accept it. **Check 7 stays a DIAGNOSTIC** (the platform checks
step runs before Tier B, so a red there would stop the job before the
scenario); **the graded proof is Tier B's step 15** under "protéomique
run", which fails unless every claimed capability is observed. The
agent's round ends PAUSED FOR A RUNNER RUN; I push run 14 with its
purpose stated here first.

**Unit 10e round 2 read** (2026-12-04 ~01:05; ``_build/p16u10e/r2/REPORT.txt``,
STATE PAUSED FOR A RUNNER RUN; before reading it I checked its exit files
myself: ``verify.exit`` 0 -- "BUILD SUCCESS", 50:03 min; ``gates.exit``
0 -- "17 control(s) passed, 0 failed, in 4359 seconds (72m39s)"
(percolator, hardening, workflows, pipeline, e2e, traceability, docs,
flakiness, shell, paramui, results, pdv, limelight, provenanceui,
workflow, install, provenance); ``pit-tools3.exit`` 0; tree clean; no
injection record; no Maven or Java process; ``/tmp/cometgui-*-probe-*``
0). Commits ``ac59790``, ``c732597``, ``ab42460``, ``865667b``,
``16a9acb``. ``PoutCommandLineRepair`` (cometgui-tools; NOT NEEDED /
REPAIRED / REFUSED), ``WindowsCodePage`` (cometgui-process, now the
guard's source too); Percolator's original renamed byte for byte to
``outputs/percolator/pout.percolator-original.xml`` (role
``percolator-pout-xml-original``, an optional output new to the engine)
and the copy written at ``pout.xml``, so every reader is on the copy;
provenance settings ``percolator.pout-xml-repair`` (+ ``.code-page``,
``.element``, ``.original``) on Windows, both files in ``files[]`` when
repaired, ``pout.repair.*`` stage details. Fixture: run 13's element
bytes (log lines 602, 620). Agent's reds: probe 77 run 4 failed; stage 4
run 3 failed; engine 5 run 2 and 1 failed. PIT tools 154/154, process
29/29. **Condition 8, from Comet's source:** ``resolve_fullpaths``
defaults on and the product never sets it, so ``summary_xml`` and
``search_summary/@base_name`` hold the run folder and
``msms_run_summary/@base_name`` the spectra folder; predicted on
Windows: code-page bytes there, and the product's strict
``CometPepXmlValidator`` (``validate-comet-outputs``, every search)
refuses -- run 14's new check 8 (DIAGNOSTIC) measures it, and Tier B's
``#run`` meets it (its run folder is under the accented home). Open from
the round: P16-36 f's "where the probe already records diagnostics" has
no referent in the product (no such place exists; the reason shows in
check 7 and as the stage's failure); a retry deleting a read-only
original on Windows is unverified (pre-existing for every artefact);
derived reruns share the code but have no test of their own; a folder
name holding "&" makes Percolator's XML unreadable on every platform
(Percolator escapes nothing; pre-existing) -- for unit 12.

**Release run 14, purpose stated before the push** (the LAST run
``p16b-owner-1203`` allows for 10d and 10e): ``phase16/release-14`` =
the tree at ``16a9acb`` plus this work-log commit (units 10e round 2;
nothing else but ``handoffs/``) plus the one-line P16-1 trigger, pushed
by me. Purpose: (a) **10e, graded** -- the Windows job's Tier B
``#install`` passes step 15 from "protéomique run": the product's probe
observes ``XML_OUTPUT`` and ``XML_DECOY_OUTPUT`` for Percolator 3.07.1
from the accented home (condition 7); (b) **10e, diagnostic** -- check 7
shows, for the two accented placements, Percolator's raw documents
REJECTED followed by "REPAIRED" with code page ``Cp1252`` read at run
time, both digests, and both capabilities observed; the ASCII placement
NOT NEEDED; (c) **condition 8, diagnostic** -- check 8 prints where
Comet 2026.03.0's pepXML carries non-ASCII bytes from an accented run
folder, whether it is strict UTF-8, and whether the product's validator
and the JDK parser accept it; Tier B's ``#run`` on Windows meets the same
question for real. Expected: Linux and macOS as in run 13 (Linux to its
step 16 end; macOS red at the "two installs" wait, a named remainder).
**If (a) fails there is no run 15**: I stop and bring it to tier 1.
**If (c) shows code-page bytes the product or converter reads**, I stop
and bring it to tier 1 (condition 8), whatever (a) shows. My local
sign-off checks (module verify, targeted PIT, my own injections,
``--only`` batch) run while the runner runs; nothing of mine writes
under ``scratch/`` after the push worktree is made and removed.

**Release run 14 pushed** (2026-12-04 00:59 UTC): ``phase16/release-14``
tip ``e4a0ca1`` (``b86bd52`` plus the trigger commit, whose whole diff is
the five-line ``push`` trigger naming this branch, as run 13's);
worktree removed after the push. GitHub had an Actions incident open from
01:00 ("delays starting about 2% of Actions runs"); the run was created
at 01:13: https://github.com/mriffle/CometGUI/actions/runs/47241354719.

**My injections for 10e** (``_build/p16-orch/u10es/``; each recorded in
``INJECTION-IN-PROGRESS.txt`` before, old anchor count 0 after, run with
``-Dmaven.test.failure.ignore``, restored, ``sha256sum -c`` OK, record
deleted): (1) ``PoutCommandLineRepair``: ``if (outside != -1)`` made
``== -2`` (the strict check outside the element gone):
``PoutCommandLineRepairTest`` 35 run, 4 failed (``anInvalidByteOutsideIsRefused``,
``anInvalidByteBeforeIsRefused``, ``aCutSequenceIsRefused``,
``anEmptyElement``); (2) its constructor's ``this.windows = windows``
made ``= true`` (the rule active off Windows): rule test 35 run 3 failed
("expected: <NotNeeded[why=not Windows, ...]> but was: <Repaired[...]>"),
``PercolatorCapabilityProbeTest`` 77 run 2 failed; (3c)
``PercolatorSteps.repairXml`` writing Percolator's original bytes at
``pout.xml`` instead of the copy: ``PercolatorXmlRepairStageTest`` 4 run,
1 failed ("Invalid byte 2 of 3-byte UTF-8 sequence.} ==> expected:
<SUCCEEDED> but was: <FAILED>"); (4b) the recorded
``pout.repair.original-sha256`` taken of the copy instead of the
original: 4 run, 1 failed on that detail; (5) ``WindowsCodePage.ofThisJvm``
returning a hard-coded ``"windows-1252"``: ``WindowsCodePageTest`` 9 run,
1 failed ("expected: <UTF-8> but was: <windows-1252>"). Attempts 3, 3b
and 4 stopped at Spotless/Checkstyle (an unused import), not at a test;
redone as 3c and 4b with Spotless skipped and the import kept in use.

**Release run 14 read** (47241354719, all three jobs completed by 01:32
UTC; logs ``_build/p16-orch/rel14/``, read from each job's own log):

* **Windows** (job ``144733291470``). Check 7 (DIAGNOSTIC): "the repair
  rule on each document; ascii run 2: NOT NEEDED; ascii run 3: NOT
  NEEDED; exe-e-acute run 2: REPAIRED; exe-e-acute run 3: REPAIRED;
  workspace-e-acute run 2: REPAIRED; workspace-e-acute run 3: REPAIRED";
  the product's probe from all three placements: "XML_OUTPUT observed,
  XML_DECOY_OUTPUT observed" (run 13: NOT observed from both accented
  placements). **Tier B (graded), from "protéomique run":** "installed
  percolator 3.07.1 (windows-x86-64, run NATIVE ...; the row's
  capabilities: XML_OUTPUT (observed-by-execution), XML_DECOY_OUTPUT
  (observed-by-execution), ..." -- **past step 15** (run 13 red there);
  ``#install`` then red at "waited PT10M for the Run section to learn of
  both installs (defect E3) ... Percolator 3.09, the default Percolator
  for the enabled downstream stages, is not installed" -- the "two
  installs are enough" harness expectation, the named remainder P16-35
  records for macOS and Windows; so ``#run`` and later did not run.
  **Check 8 (DIAGNOSTIC), condition 8 measured:** Comet 2026.03.0 run as
  the product runs it; ASCII run folder: strict UTF-8, the product's
  ``CometPepXmlValidator`` ACCEPTED 728 queries; run folder "prot\xE9omique
  run": two bytes ``E9`` at ``msms_pipeline_analysis/@summary_xml``
  (offset 387) and ``search_summary/@base_name`` (offset 889), "NOT
  strict UTF-8", "REFUSED by CometPepXmlValidator ... Invalid byte 2 of
  3-byte UTF-8 sequence", the JDK parser REFUSED; Tier B's shape (spectra
  also under the accented home): a third at ``msms_run_summary/@base_name``,
  REFUSED. "release-platform-checks.sh: PASSED on windows" (checks 7 and
  8 grade nothing).
* **Linux** (job ``144733290816``): platform checks PASSED; Tier B
  "GRADED GREEN: 26 test method(s) ran and passed"; Limelight and no-XML
  steps passed; ended at step 16 (sign and notarise) exit 70, as run 13.
  The repair is inactive off Windows.
* **macOS** (job ``144733291829``): platform checks and smoke PASSED; Tier
  B red **at ``#launch``**: "a click on #nav-tool-manager did not select
  it" (run 13 passed ``#launch`` and reached the "two installs" wait).
  Nothing in 10e touches the interface; GitHub had an Actions incident
  open throughout ("degraded performance"). Not re-run (run 14 was the
  last allowed); recorded as a finding: an intermittent click on the
  macOS runner, for unit 16 or tier 1.

**Unit 10e signed off by me** (2026-12-04): conditions 1 to 7 met --
the repair (Windows only, only the element, only when needed, only when
safe, the code page read at run time from the guard's own source, the
original kept and both digests recorded, the converter on the copy, the
probe on the same rule) proved by the agent's reds and my five
injections, PIT 154/154 and 29/29 (my runs; per class: repair 67,
probe 47, ``PoutDocument`` 40; guard 25, ``WindowsCodePage`` 4), my
module verify (``-pl cometgui-process,cometgui-tools,cometgui-workflow
-am verify``: BUILD SUCCESS, 19:19 min), my ``--only`` batch (below), and
run 14 on Windows. Condition 9 is unit 12's. **Condition 8 is measured
and is a stop** (*Blockers escalated*, the nineteenth orchestrator's
entry): an accented run folder or spectra folder makes Comet's pepXML
unreadable to the product on Windows, so the search fails at
``validate-comet-outputs``. As the brief instructs, nothing was repaired
in Comet's file.

**My ``--only`` batch for 10e** (at ``28f75dd``, the product as at
``16a9acb``; ``_build/p16-orch/u10es/gates.log``; after my module verify
and PIT finished, nothing else running): ``--only
percolator,workflow,provenance,install,hardening,workflows,e2e,pipeline,traceability,docs,limelight,provenanceui
--jobs 4``: "12 control(s) passed, 0 failed, in 3143 seconds (52m23s)"
(workflows 54, docs, traceability 8, pipeline 38, hardening 35,
provenance 24, install 95, workflow 110, percolator 109, limelight 130,
provenanceui 96, e2e 53); exit file "0 / 2026-12-04T02:26:27Z". Tree
clean; no injection record; ``/tmp/cometgui-*-probe-*`` 0.

**STOPPED for tier 1** (2026-12-04 ~02:45, the nineteenth orchestrator):
condition 8 of ``p16b-owner-1203`` -- Comet's pepXML from an accented
run or spectra folder on Windows is refused by the product, so the
search fails (*Blockers escalated*, the nineteenth orchestrator's entry;
options A/B/C, my recommendation A). The brief: "If it does, stop and
bring it to tier 1 with the evidence." **What a successor (or I,
resumed) does next:** with tier 1's answer, whatever unit it makes;
then unit 11 (P16-32, ``scratch/p16/orch/briefs/u11.txt`` -- bring its
"What release run 12 showed" paragraph up to date: 3.07.1's XML is now
observed on Windows), then 12 to 16 with their placements and these
additions: unit 12 explains the Percolator XML repair (user and
provenance pages: Windows only; ``pout.percolator-original.xml`` is
Percolator's file, ``pout.xml`` CometGUI's copy with one element
re-encoded; where provenance records it), that a folder name holding
"&" makes Percolator's XML unreadable on every platform (Percolator
escapes nothing; on Windows the repair refuses plainly), and whatever
tier 1 rules on the pepXML; unit 16 (or tier 1) takes the macOS
``#launch`` click red of run 14 if it recurs. No release run remains for
10d/10e. Nothing running; no injection in place; tree clean.
Pushed by me: ``phase16/release-14``.

**The eighteenth orchestrator** was dispatched by tier 1 on 2026-12-03 at
``97d99b4`` (the brief, *Tier 1's rulings -- 2026-12-03, for the
eighteenth orchestrator: 10c PARTIAL accepted; two product findings
become units 10d and 10e*, label ``p16b-answers-1203b``). What I found,
checked myself: ``git status`` clean on ``main`` at ``97d99b4``; no
Maven, Java, ``build.sh`` or verify process; no
``INJECTION-IN-PROGRESS.txt`` under ``_build/p16-orch/``;
``unit-standing.txt`` holds the brief's *Build economy* section verbatim
(compared by program).

**Tier 1's rulings for me** (``p16b-answers-1203b``): 10c's PARTIAL and
its remainders accepted. **Unit 10d** (new): ``D-004``'s Rosetta 2 check
-- detect Apple silicon and Rosetta 2 before the Percolator stage and at
tool readiness; without Rosetta the stage does not start and the user is
told plainly why and how (``softwareupdate --install-rosetta``); tests
with both answers injected, a test red without the check, targeted PIT;
the macOS runner shows the present path, the absent path stated as not
showable on a hosted runner; unit 12 carries the user words. **Unit 10e**
(new): Percolator 3.07.1's XML output not observed by the product's probe
on Windows -- diagnose from evidence first (the probe's exact command,
output and exit code on the runner; the binary's own help/version text);
a probe fault is fixed with a test red on the old code; a binary that
really lacks XML output is brought to tier 1. **At most two release runs
for 10d and 10e together**, purpose stated before each; a small harness
fix may ride along; no round on the scenarios for their own sake. Then
unit 11 (P16-32) and 12 to 16.

**P16-33 -- unit 10d** (recorded before dispatch). One fresh agent from
``scratch/p16/orch/briefs/u10d.txt`` (copy in ``_build/p16-orch/briefs/``)
with ``unit-standing.txt``; ``p16b-answers-1203b`` verbatim at its end
(checked by program); the rule that a report written before its gates
finish is not a report, in its head. My design decision in it: **the
Rosetta 2 check has three answers -- present, absent, could not tell --
and "could not tell" is never treated as present** (``D-004``: "verify
Rosetta 2 is present before the stage runs"); its words still say how to
install Rosetta 2. The check runs only on Apple silicon and only for a
``TRANSLATED_ROSETTA_2`` artefact, shown by a counting fake; a documented,
cheap, bounded means, its source cited; at tool readiness (the analogue of
the missing Windows runtime DLL) and before the stage; no new feature
beyond detect, refuse, explain. The macOS job's log is to show the
product's own check answering present. Optional, only if small: the
macOS/Windows "two installs are enough" expectation derived from the
product's rule, Linux unchanged. User pages are unit 12's.

**P16-34 -- unit 10e, and the two release runs** (recorded before
dispatch). One fresh agent from ``scratch/p16/orch/briefs/u10e.txt``
after 10d is signed off. Round 1 is diagnosis only: ranked hypotheses
from Percolator 3.07.1's source and this host's Linux binary in a
non-ASCII workspace; a labelled, ungraded diagnostic that makes release
run 13's Windows log show the probe's commands, exit codes, output and
each document's verdict reason, and the binary's help/version text; then
paused for the run. **Release run 13** = 10d's work plus 10e's
diagnostic (purpose stated here again before the push). Round 2 after
reading it: a probe fault fixed with a test red on the old code; a binary
without XML output, or a cause that would also break a real Windows run's
Percolator output (product behaviour), stopped and brought to tier 1.
**Release run 14** only for 10e's fix (and 10d's, if run 13 shows one is
needed). No third run.

**Unit 10d round 1 read** (2026-12-03 ~13:30; ``_build/p16u10d/REPORT.txt``,
STATE DONE; its gates' exit files present -- ``gates.exit`` "0 /
2026-12-03T13:27:27Z", 13 controls PASS in 3418 s; the reactor verify
exit 0, 49:50 min -- before I read it; tree clean, no Maven or Java
process, no injection record, ``/tmp/cometgui-*-probe-*`` 0): ``283f2be``
(domain: ``Rosetta2Status`` PRESENT/ABSENT/UNDETERMINED from
``/usr/bin/arch -x86_64 /usr/bin/true`` -- exit 0 present, "Bad CPU type
in executable" absent, anything else undetermined; ``Rosetta2Detector``
port; ``Rosetta2Requirement``, the rule and the one source of the words;
``MachOExecutable``; ``ProbeFailureKind`` ``ROSETTA_2_ABSENT`` and
``ROSETTA_2_UNCONFIRMED``), ``657a4fd`` (install: ``Rosetta2Probe``, 30 s
bound; ``ProbeGatedOffers`` refuses a translated row without PRESENT
before any download; workflow: ``PreRunChecks`` and
``resolve-percolator`` refuse the stage), ``d83322f`` (app wiring; Tier B
records the product's row on macOS as its PRESENT answer, graded on the
row's empty diagnostic; developer docs; ``AC-INS-08`` evidence).
Domain PIT 71/71. **My injections:** (1) ``Rosetta2Status.fromCheck``'s
last ``return UNDETERMINED;`` made ``return PRESENT;`` (old anchor count
0): ``Rosetta2StatusTest`` 5 run, 1 failed, "expected: <UNDETERMINED> but
was: <PRESENT>"; (2) ``Rosetta2Requirement.unmetFor``'s ``answer ==
Rosetta2Status.PRESENT ?`` made ``answer != Rosetta2Status.ABSENT ?``
(old anchor count 0): ``Rosetta2RequirementTest`` 23 run, 4 failed;
with ``-Dmaven.test.failure.ignore``, ``ManagedToolManagerRosetta2Test``
8 run 1 failed, ``ProbeGatedOffersRosetta2Test`` 9 run 1 error,
``Rosetta2StageTest`` 12 run 2 failed ("Expected ...RunBlockedException
to be thrown, but nothing was thrown"). Each restored, ``sha256sum -c``
OK, the record written before and deleted after. Logs
``_build/p16-orch/u10ds/``.

**P16-35 -- unit 10d round 2** (recorded before dispatch). Round 1's own
"left undone" holds two gaps against tier 1's conditions: the Percolator
section still says only "does not meet its host requirements" for a
Rosetta-refused build (a generic error), and a registered local x86-64
Percolator's registration probe is not gated (readiness without the
words). One fresh agent from ``scratch/p16/orch/briefs/u10d-2.txt``.
Named remainders, not done: a universal (fat) x86-64-only file at the
stage; the macOS/Windows "two installs are enough" Tier B expectation
(round 1 judged it not small; tier 1 allowed it only if small). My own
gate batch for 10d (module verify, PIT, ``--only`` incl. ``hardening``,
which round 1 did not run) follows round 2.

**Unit 10d round 2 read and 10d signed off locally** (2026-12-03 ~16:05;
details in *Sign-offs*, *Unit 10d*). Round 2 ``10295c0``, ``d4f44b2``;
its gates' exit files present before I read the report. My checks
green: three injections red and restored; my module verify, targeted PIT
(4 packages, 209/209) and ``--only hardening,percolator,traceability,docs``.
**Accepted locally at** ``d4f44b2``; the one condition left is the macOS
present path on a runner (release run 13). **Next:** unit 10e round 1
(P16-34).

**Unit 10e round 1 read** (2026-12-03 ~17:05; ``_build/p16u10e/REPORT.txt``,
STATE PAUSED FOR A RUNNER RUN; its gate exit file "0", "7 control(s)
passed, 0 failed, in 2834 seconds" -- workflows 54, docs, traceability,
flakiness 44, proteome, pipeline 38, e2e 53 -- present before I read
it): ``42260ef``, a DIAGNOSTIC only -- ``release-platform-checks.sh``
check 7, Windows only, grading nothing: ``PercolatorXmlProbe.java`` runs
the product's own ``PercolatorCapabilityProbe`` on the fetched 3.07.1
member in three placements (all ASCII, the control; the executable under
"protéomique run", Tier B's shape; the workspace under "ws-é") and prints
each XML run's argv, exit, output tail, document size, the parser's
verdict or exception, the bytes at the first non-ASCII byte and the
``<command_line>`` element, plus the binary's ``-h``. No product code
changed. **The leading hypothesis (H1), reproduced on this host with
Linux 3.07.1:** Percolator writes its own command line, ``argv[0]``
first, raw into ``<command_line>`` of a document declared UTF-8
(``Caller.cpp`` 98-105, ``XMLInterface.cpp`` 424/440 at ``rel-3-07-01``);
on Windows the narrow argv is in code page 1252, so the "é" of the managed
executable's path (``%APPDATA%`` under Tier B's home) is the single byte
0xE9, the document is not well-formed UTF-8 and the product's
``PoutDocument.read`` rejects it ("Invalid byte 2 of 3-byte UTF-8
sequence"); the tables pass because they do not carry that element --
run 12's pattern exactly. Locally: argv[0] ASCII or UTF-8 é parsed, byte
0xE9 rejected, CRLF ruled out. **If confirmed, the cause is not in the
probe**: any real Windows run whose Percolator path (the user's profile
name), PIN path or ``-X`` path holds a code-page letter would write a
document the product cannot read, and the probe would withhold
Limelight. That is the brief's round-2 stop: product behaviour, for tier
1. My check of the round: the shell diff read (every line labelled
DIAGNOSTIC; the exit status untouched; both no-binary and no-jar
branches print a line).

**Release run 13, purpose stated before the push** (the first of the two
runs ``p16b-answers-1203b`` allows for 10d and 10e): ``phase16/release-13``
= ``42260ef`` (10d's ``283f2be``..``d4f44b2`` and 10e's diagnostic; nothing
else but ``handoffs/``) plus the one-line P16-1 trigger, pushed by me.
Purpose: (a) **10d** -- the macOS job's Tier B ``install`` prints
"D-004 Rosetta 2 check: percolator 3.07.1 (macos-x86-64,
TRANSLATED_ROSETTA_2 on macos/aarch64) ... the product's Rosetta 2 check
answered PRESENT" with the row's diagnostic graded empty (the job is
still expected red later at the "two installs" wait -- a named
remainder); (b) **10e** -- the Windows job's check 7 shows, for each of
the three placements, the XML runs' exit codes, documents and the
parser's verdict, and the binary's own help text: H1 predicts the control
both observed and both é placements REJECTED at the 0xE9 byte. Linux
unchanged (end at step 16, exit 70). Expected: Windows red at step 15 as
in run 12 (nothing in the product changed for it). Whatever (b) shows,
round 2 of 10e follows its rule: a probe fault is fixed; a binary without
XML output, or H1 confirmed (it would break real runs), goes to tier 1.

**Release run 13 read, Linux and Windows** (47158208267; *Runner runs
relied on*): Linux at its expected end (step 16 exit 70). **Windows**:
check 7's DIAGNOSTIC confirms H1 exactly -- the same 3.07.1 binary through
the product's probe: all-ASCII placement, ``XML_OUTPUT`` and
``XML_DECOY_OUTPUT`` observed; executable under "protéomique run" and
workspace under "ws-é", both documents written (exit 0) and rejected at
the byte ``E9`` inside ``<command_line>``; Tier B red at its step 15 as in
run 12. **The Windows binary does write XML; the probe is right to reject
the documents; the cause would also break real Windows runs whose paths
hold an accented letter -- including every run of a user whose Windows
account name is accented, since the managed tools live in
``%APPDATA%\CometGUI``.** That is the brief's round-2 stop: escalated to
tier 1 (*Blockers escalated*, the eighteenth orchestrator's entry, with
options A/B/C and my recommendation A). **10e round 2 waits for the
answer; I have stopped.** macOS's job was still running (step 6, the
manifest's rate-limit wait) when this was written; its 10d line is
recorded below when read.

**Release run 13 read, macOS** (job 144438012553): platform checks, smoke
and no-test-bridge PASSED; Tier B ``install`` printed "D-004 Rosetta 2
check: percolator 3.07.1 (macos-x86-64, TRANSLATED_ROSETTA_2 on
macos/aarch64): the product's row reads "CometGUI-managed: not
installed", Install offered, diagnostic none -- the product's Rosetta 2
check answered PRESENT" (the row's empty diagnostic graded), then
installed and probed 3.07.1 under Rosetta 2 with ``XML_OUTPUT`` and
``XML_DECOY_OUTPUT`` observed; red, as expected, at the "two installs"
wait (Percolator 3.09 the default, not installed -- the named remainder);
21 skipped. **Unit 10d is accepted** (2026-12-03, at ``d4f44b2``): every
condition of finding 1 met, the absent path stated as not showable on a
hosted runner. One release run (14) remains for 10e.

**STOPPED for tier 1** (2026-12-03 ~18:10, the eighteenth orchestrator):
10e's cause needs a ruling on product behaviour (*Blockers escalated*,
the eighteenth orchestrator's entry; options A/B/C, my recommendation A).
Tier 1's instruction: "If something needs tier 1 or the owner, stop."
**What a successor (or I, resumed) does next:** with tier 1's answer,
10e round 2 (one fresh agent; round 1's brief ``u10e.txt`` binds it; the
answer copied verbatim), then release run 14 (the last for 10d/10e),
then unit 11 (P16-32, ``scratch/p16/orch/briefs/u11.txt``) and 12 to 16.
Unit 11 does not depend on the answer; tier 1 may tell me to run it
first. Nothing running; no injection in place; tree clean;
``/tmp/cometgui-*-probe-*`` 0. Pushed by me: ``phase16/release-13``.



**STOPPED at a clean point** (2026-12-03, the seventeenth orchestrator,
at a unit boundary, my context near the 300k mark the brief sets).
**Unit 10c is closed PARTIAL** at tier 1's limit (*Sign-offs*, *Unit
10c*; release run 12, 47070252643), so **unit 10 is PARTIAL**:
``AC-TST-07`` met on Linux only. My gate batch at ``33980e9`` green
(workflows 54, docs, traceability, flakiness 44, hardening 35, pipeline
38, e2e 53); two injections red and restored. **For tier 1** (findings,
not blockers): ``D-004``'s Rosetta 2 detection and explanation are absent
from the product; on a hosted Windows runner the product's probe did not
observe Percolator 3.07.1's XML capability, so Limelight out of the box
on Windows is not shown; 10c's named remainders (*Unit 10c*). **What a
successor does first:** unit 11 (P16-32 below), from
``scratch/p16/orch/briefs/u11.txt`` (copy in ``_build/p16-orch/briefs/``),
one fresh agent with ``unit-standing.txt``; then 12 to 16 with their
placements (*How the remaining units are briefed*) and these additions:
unit 12 also takes the Windows refusal's user words and
known-limitations entry for five parameters (``p16b-answers-1203``), the
Rosetta 2 words of ``platform_support.rst`` and
``limelight_integration.rst`` (*Unit 10c*), and per platform what Tier B
showed; unit 16 also takes ``testing.rst``'s "48 graded checks" (now 53),
control P's ~800 s, the nightly link check's 1832 s, and control P's
doubled space in its new PASS line (cosmetic). Nothing running; no
injection in place; ``/tmp/cometgui-*-probe-*`` 0. Pushed by me:
``phase16/release-11``, ``phase16/release-12``.

**P16-32 -- unit 11, the Windows RAW smoke test through the product**
(recorded before dispatch; brief written, not dispatched). One fresh
agent: a plan first (the smallest honest "through the product": the
product's own install or pin check of the Windows Comet with its Thermo
companions, its ``THERMO_RAW_WINDOWS`` probe, its workflow on
``ph050213_18.raw`` by checksum against the committed WH8102 FASTA with
``D-019``'s values), a golden taken from a runner with its review record
(two runner runs), reds shown (unread file, counts off, zero spectra; one
planted-defect runner run, P16-16), the stub and its censuses made true,
the words; a stop rule if the product cannot read the file where the bare
tools did. Release run 12 showed the product's Comet probe observing
``THERMO_RAW_WINDOWS`` on the runner.

**The seventeenth orchestrator** was dispatched by tier 1 on 2026-12-03 at
``b45a98b`` (the brief, *Tier 1's rulings -- 2026-12-03, for the
seventeenth orchestrator: unit 10c's limit and remainders; 10b's fifth
parameter*, label ``p16b-answers-1203``). What I found, checked myself:
``git status`` clean on ``main`` at ``b45a98b``; no Maven, Java,
``build.sh`` or verify process; no ``INJECTION-IN-PROGRESS.txt`` under
``_build/p16-orch/``; ``/tmp/cometgui-*-probe-*`` 0; load 0.3 on 64
cores; ``unit-standing.txt`` holds the brief's *Build economy* section
verbatim (compared by program).

**Tier 1's rulings for me** (``p16b-answers-1203``): 10b's fifth
parameter (``protein_modslist_file``) confirmed. Unit 10c: round 3 with
one fresh agent -- macOS bash 3.2 parse fixed and proved; the platform
checks' ``--self-test`` under a gate, shown red; Windows' ``launch``
failure made diagnosable (the app's own log, stdout/stderr, whether the
process lived, what the bridge waited on), the 3-minute wait not raised;
Linux's 429 checked against ``.mvn/maven.config``, the bound not widened.
Then **at most two more release runs (11 and 12)**; if Windows or macOS is
still not past ``launch`` after run 12, 10c stops PARTIAL with what each
platform reached named. 10c's three named remainders (no-XML off Linux,
the locale control Linux's only, "ł" through the Windows UI on runner
evidence only) are accepted as PARTIAL, never passes. A scenario meeting
the Windows pepXML encoding comes to tier 1. Carried to unit 16:
``testing.rst``'s "48 graded checks" (now 52), control P's ~800 s, the
nightly link check's 1832 s. To unit 12: the Windows refusal's user words
and known-limitations entry, five parameters.

**P16-29 -- unit 10c round 3** (recorded before dispatch). One fresh agent
from ``scratch/p16/orch/briefs/u10c-3.txt`` (copy in
``_build/p16-orch/briefs/``) with ``unit-standing.txt``; rounds 1 and 2's
briefs still bind it; ``p16b-answers-1203`` copied verbatim at its end
(checked by program); the rule that a report written before its own gates
finish is not a report, in its head. Work: (1) the bash 3.2 construct
found and fixed, every script the macOS job runs checked, a gate that
cannot pass silently for want of its tool, shown red; (2)
``release-platform-checks.sh --self-test`` registered additively in
control P, shown red; (3) a Tier B launch that times out prints the app's
log, stdout/stderr, process liveness and the bridge's wait, shown on this
host on an injected launch that never writes the port file, with ranked
hypotheses for Windows and what run 11 will show for each; (4) the 429
read against ``.mvn/maven.config`` (run 10's step failed 121 s after it
began, which matches 20+40+60 s). Then pause for release run 11. **How I
read "at most two more release runs"**: runs 11 and 12 are the only
pushes left for 10c; a fix between them is done by the round 3 agent
resumed if its context allows, else by one fresh agent from a short
brief, and is still within the limit, which counts runner runs.

**Unit 10c round 3 paused for a runner run** (2026-12-03;
``_build/p16u10c/r3/REPORT.txt``, STATE PAUSED FOR A RUNNER RUN; every
gate's exit file present and no Maven or Java process left when I read
it): ``8cf35ab`` (bash 3.2: a here-document holding an apostrophe inside
``$( )``, and a ``case`` pattern's ``)`` inside ``$( )`` -- both from
``72c055b``; a static ``scripts/ci/bash32_compat.py`` run by
``check-workflows.py`` as check 12, six damaged copies, floor 48 to 54),
``05270c1`` (control P runs ``release-platform-checks.sh --self-test``,
its line held whole; e2e floor 50 to 53), ``0e4edc5`` (``LaunchDiagnosis``:
a Tier B launch that writes no port file prints the process's state, its
descendants, the port directory, ``JAVA_TOOL_OPTIONS``, the agent jar,
stdout/stderr tails, any log or ``hs_err`` file; and the cause found by
reading: ``BridgeServer.writePortFile`` asked for ``posix:permissions``
on every file system, which NTFS refuses, so the bridge never started on
Windows -- now asked only where ``posix`` is a supported view, with a
test red on the old behaviour), ``2cf6355`` (words), ``36f86cc``
(SpotBugs on the new test code). Its gates: ``--only docs,workflows,
flakiness`` PASS (workflows 54), ``flakiness`` 44 at ``36f86cc``,
``--only e2e`` 53 PASS 1774 s at ``36f86cc``, the ``cometgui-app``
reactor verify BUILD SUCCESS 2959 s at ``36f86cc`` (app 610, 91 opt-in
skipped). The 429: ``.mvn/maven.config`` is read (check 1 runs Maven
from the root with no ``-f``); 121 s = the bound's 120 s plus requests
-- an honest red, nothing changed. **My quick checks before the push:**
``tools/bash-3.2.57/bin/bash -n`` exit 2 on ``72c055b``'s script ("line
562: unexpected EOF", run 10's words), exit 0 on ``HEAD``'s; its
``--self-test`` under bash 3.2 PASSED 12; ``BridgeServer``'s diff read.

**Release run 11, purpose stated before the push** (the first of the two
runs ``p16b-answers-1203`` allows): ``phase16/release-11`` = the commit
adding this paragraph plus the one-line P16-1 trigger. Purpose: macOS
parses ``release-platform-checks.sh`` and reaches Tier B on the .dmg
under ``RUNNER_TEMP`` past ``launch``; Windows' bridge comes up with the
port file written without POSIX attributes, so ``launch`` passes and the
canonical scenario runs on the .msi; any launch red prints the WHAT THE
LAUNCH DID block. Linux unchanged (a 429 beyond the bound would be the
same honest red). Expected end if the scenarios are green: every job's
step 16 (sign/notarise) exit 70, with no-XML exit 70 on Windows and macOS.
If either Windows or macOS is red at ``launch`` with nothing actionable
in the block, run 12 is not spent and 10c stops PARTIAL.

**Release run 11 read** (47044604396; *Runner runs relied on*): Linux at
its expected end (all three end-to-end steps PASSED); **macOS and Windows
both past the bridge**: macOS's ``launch`` passed, red at ``install`` on
the harness's lookup of an XML-capable Percolator for macos/aarch64
(the product runs the x86-64 3.07.1 under Rosetta 2 there, ``D-004``);
Windows' bridge came up, ``launch`` red on its PATH sub-assertion
(jpackage appends ``install\CometGUI\app``; the harness expected it in
front). Both are named, fixable causes in the harness, so **run 12 is
worth spending** (the rule I set before run 11).

**P16-30 -- unit 10c round 3b** (recorded before dispatch). The round 3
agent spent 364k tokens and is not resumed; one fresh agent from
``scratch/p16/orch/briefs/u10c-3b.txt`` (copy in ``_build/p16-orch/
briefs/``), rounds 1-3's briefs binding it, ``p16b-answers-1203``
verbatim at its end. Work: (1) Windows' PATH expectation made exact to
what jpackage's Windows launcher does, from its source and run 11's
measured value, red on a PATH with anything else in it; (2) macOS's
Percolator expectation derived from what the PRODUCT offers on
macOS/aarch64 (its own manifest alternatives and Rosetta handling, read
in ``cometgui-install`` / ``cometgui-domain``), never a hand-chosen
record; if the runner has no Rosetta 2 the scenario must say so plainly
and stop there red, never pass; (3) anything else run 11's log shows is
next on either platform, by reading the scenario's next steps for
Windows/macOS assumptions. Then pause for release run 12, the last for
10c.

**Unit 10c round 3b paused for a runner run** (2026-12-03;
``_build/p16u10c/r3b/REPORT.txt``, STATE PAUSED FOR A RUNNER RUN; every
gate's exit file present and no Maven or Java process left when I read
it): ``9023d69`` (Windows' launch PATH held to jpackage's rule from
OpenJDK 25's ``WinLauncher.cpp``/``AppLauncher.cpp``, read at tag
``jdk-25.0.4+1``: the given PATH unchanged, then ``;`` and
``<launcher dir>\app`` once -- ``WindowsLauncherPathTest`` red 3 of 3 on
round 1's rule; macOS' expected Percolator derived by calling the
product's ``ArtefactExecutability.of`` -- 3.07.1 macos-x86-64
``TRANSLATED_ROSETTA_2`` on macos/aarch64 -- and step 9's reason from the
product's ``PercolatorResolver``, since Windows and macOS have a managed
3.09 without XML and the product says "Using Percolator 3.07.1 rather
than 3.09 because ..." there; ``PercolatorDefaultRuleTest`` ties both to
the product over ``manifests/tools.json`` for all five platforms, red on
each old rule), ``cb04494`` (the scenario's observations printed in the
release step, ungraded), ``7619a83`` (SpotBugs). Gates: ``--only
docs,workflows,flakiness`` PASS (54, 1, 44); ``flakiness`` 44 at
``7619a83``; ``--only e2e`` 53 PASS 1769 s at ``7619a83`` (canonical 24 of
24 on Linux); ``cometgui-app`` reactor verify BUILD SUCCESS 2943 s at
``7619a83`` (app 617, 91 opt-in skipped). No production code changed.
**A product finding for tier 1** (not a blocker for the run):
``D-004`` requires the application to detect Apple silicon, verify
Rosetta 2 before the Percolator stage and explain it; no ``src/main``
code does -- on a Mac without Rosetta the x86-64 probe fails as
``EXECUTION_FAILED`` ("exited without starting, and its output matched no
loader failure this project recognises"), with no mention of Rosetta.

**Release run 12, purpose stated before the push** (the LAST runner run
for 10c, ``p16b-answers-1203``): ``phase16/release-12`` = the commit
adding this paragraph plus the one-line P16-1 trigger. Purpose: Windows
past ``launch`` (the PATH rule) into install and the canonical scenario
on the .msi as far as it goes; macOS past ``install`` with Percolator
3.07.1 x86-64 under Rosetta 2 if the runner has it (the log will say
which), and on; Linux unchanged. Whatever it shows, 10c is then graded:
each platform's reach named, the remainder PARTIAL. A Windows red from
Comet's Windows-1252 pepXML bytes goes to tier 1.

**Release run 12 read** (47070252643; *Runner runs relied on*): Linux at
its end; **Windows** past ``launch``, red at step 15 (Percolator 3.07.1's
XML capability not observed by the product's probe on the runner);
**macOS** past ``launch`` and both installs (Percolator under Rosetta 2,
XML observed), red at the install step's wait on the Run section (the
product's default Percolator there is the managed 3.09, not installed).
**Unit 10c stops here, PARTIAL** (``p16b-answers-1203``: no third
round). What each platform reached: Linux, the whole of Tier B (canonical
24 of 24, Limelight, no-XML) on the exact archive; Windows, the .msi
installed and launched with the bridge, the UTF-8/Cp1252 report, Comet
installed and probed; macOS, the .dmg installed and launched, Comet
native and Percolator under Rosetta 2 installed and probed. Named
remainders: Windows' Percolator XML probe (cause unknown; for tier 1);
macOS' (and Windows') Run-section default Percolator 3.09 before
Limelight is enabled (a harness expectation true only on Linux); the
canonical scenario's steps 16-30, Limelight and the locale class off
Linux; no-XML off Linux (not in this release); "ł" through the Windows
interface on runner evidence only. **Product findings for tier 1**:
``D-004``'s Rosetta 2 detection and explanation are not in the product
(round 3b); Windows' Percolator 3.07.1 XML capability not observed by
the product's probe on a hosted runner (run 12), so Limelight out of the
box on Windows is not shown.

**P16-31 -- unit 10c round 3c, the words** (recorded before dispatch). One
fresh agent, words only (no Java, no harness change): the traceability
map's ``AC-TST-07`` entries for Windows and macOS, ``e2e_harness.rst``
and ``testing.rst`` say what release runs 11 and 12 showed on each
platform, by run and job id, the remainder named and graded PARTIAL, with
the two product findings stated as findings. Brief
``scratch/p16/orch/briefs/u10c-3c.txt``. Then my sign-off batch.

**STOPPED at a clean point** (2026-12-03 ~03:45, the sixteenth
orchestrator, my context near its limit). **Accepted by me:** units 10a
(``6cad55c``) and 10b (``4c53893``). **Unit 10c is IN PROGRESS, NOT
ACCEPTED:** round 1 (``ff29762``..``7ab03d4``) and round 2
(``72c055b``, ``265d54d``, ``7d649cd``) committed; release runs 9 and 10
read (*Runner runs relied on*). What a successor does first, with one
fresh agent (10c round 3; round 2's brief ``scratch/p16/orch/briefs/u10c-2.txt``
and round 1's ``u10c.txt`` still bind it):

#. **macOS**: ``release-platform-checks.sh`` no longer parses in bash
   3.2 ("line 562: unexpected EOF while looking for matching" a quote, run
   10) -- round 2's check-6 grader; find the construct, fix it, and keep
   it from coming back (a parse check under a bash 3.2-compatible rule
   in a gate, or the code written so it cannot differ).
#. **Windows**: the installed MSI application never wrote the bridge's
   port file in 3 minutes (run 10, ``launch``); find why (the agent's
   ``JAVA_TOOL_OPTIONS`` and the launcher's self-restart (W6), the "é"
   home path in the agent argument, the port file's path, the bridge jar
   built in Java) -- by reading and, where possible, by a diagnostic the
   step prints; never by loosening.
#. **Not held by any gate** (my finding at this stop, like 10a's grader):
   ``release-platform-checks.sh --self-test`` (12 check-6 transcripts;
   my injection -- the probe's exit status ignored -- turned it red, 2 of
   12, restored ``sha256sum -c`` OK) is run by no control; register it
   additively (control P, or the ``workflows`` control) and show it red.
#. **Linux** was red in run 10 only on Maven Central's 429; rerun shows
   it.
#. Then release run 11, read it, and sign 10c off (my checks so far:
   two injections on round 1 and round 2, each red, restored; the
   agents' gates ``docs``, ``flakiness``, ``workflows``,
   ``traceability``, ``e2e`` 52 and the ``cometgui-app`` verify green;
   still owed by the orchestrator: ``pipeline`` and ``hardening``, my own
   ``e2e`` and ``--only`` runs, the diff read in full).

**For tier 1, from unit 10c so far** (not escalations that block): the
no-XML scenario on Windows and macOS is "not in this release" (no pinned
Percolator 3.09 off Linux) and the step exits 70 there saying so; the
locale control is Linux's; "ł" through the Windows UI is recorded from
runner evidence only (a Windows-only Tier B class is refused by the
flakiness policy). Each needs tier 1's acceptance at sign-off. Round 1
predicted a product finding not yet reached: Comet writes the "é" home's
path into its pepXML in Windows-1252 bytes inside a file declared UTF-8;
if the Windows scenario reaches step 18 or 26 and goes red there, that is
for tier 1 and the owner. Windows and macOS Tier B have now cost three
agents and two runner runs without reaching past ``launch``; tier 1 may
wish to bound it ("as far as each goes, the remainder named").

Nothing running; no injection in place; ``/tmp/cometgui-*-probe-*`` 0.
Pushed by me: ``phase16/release-8``, ``-9``, ``-10``.

**The sixteenth orchestrator** was dispatched by tier 1 on 2026-12-02 at
``e3463ae`` (the brief, *The owner's answer -- 2026-12-02, for the
sixteenth orchestrator: accented folder names for Comet's files on
Windows; 10a's sign-off*, label ``p16b-owner-1202b``). What I found,
checked myself: ``git status`` clean on ``main`` at ``e3463ae``, equal to
``origin/main``; no Maven, Java, ``build.sh`` or verify process; no
``INJECTION-IN-PROGRESS.txt`` under ``_build/``;
``/tmp/cometgui-*-probe-*`` 0; load 0.1 on 64 cores;
``scratch/p16/orch/build-economy.txt`` equal to the brief's section and
held verbatim in ``unit-standing.txt`` (compared by program).

**The owner's answer for me** (``p16b-owner-1202b``): option A for this
release -- on Windows only, before Comet starts, refuse any non-ASCII
character in ``database_name``, ``peff_obo``, ``compoundmods_file`` and
``spectral_library_name``, with a plain message in the shape of unit 9's
guard (``f3928aa``) naming the file and the letters and telling the user
to move it to a plain-letter folder (e.g. ``C:\proteomics``); no change to
delivery, ``comet.params`` bytes or digest, goldens or provenance; Linux
and macOS untouched; proved by a test red without the guard, the guard's
test (ASCII passes; "é" and "ł" refused for each of the four), a Windows
runner measurement that the refusal comes before Comet starts, targeted
PIT; documented for users in unit 12 beside the code-page limitation and
listed as a known limitation for a later release; options B and C not
attempted. Order: 10a's sign-off, then 10b with this guard, then 11 to 16.

**The hung 9b agent's leftovers deleted** after looking at each:
``_build/p16u9b/manifest_verify.py.orig`` (byte-equal to ``5aced3f``'s
file and to ``HEAD``'s, SHA-256 ``03aa4c48...``), ``orig.sha256`` (that
digest) and ``scratch/p16/u9b/peek.py`` (a throwaway self-test viewer),
with the then-empty ``scratch/p16/u9b/``. Its logs and late report under
``_build/p16u9b/`` are kept as evidence.

**Unit 10a sign-off, my checks so far** (logs ``_build/p16-orch/u10as/``).
Read the four commits' diff (``release-e2e.sh``, ``release_e2e_grade.py``,
the three one-line wrappers, check 5 with ``windows_tool_probe.py`` and
``CometParamsProbe.java``, the words, the flakiness registry naming
``release-e2e.sh``). **My production injection:** in a git-archive sandbox
of ``673941b`` (the working-tree file never altered; recorded in
``_build/p16-orch/INJECTION-IN-PROGRESS.txt``), ``WeightsSummary.rank``
counting features with a smaller mean absolute weight (``>`` to ``<``; the
old anchor gone, count 0); ``sbom.sh``, ``release-package.sh`` (104 s),
``release-checksums.sh``, then ``release-e2e-canonical.sh`` exit 1 in 51
s: ``learnedWeights`` FAILED "step 24: cells that differ from the weights
artefact ... rank '20', not '2' ...", 17 of 24 ran and passed, 6 skipped
after it, the locale class 2 of 2; ``release-e2e-limelight.sh`` exit 1
(``limelightConversion`` and ``upload`` SKIPPED). Restored, ``sha256sum
-c`` OK in the sandbox and on the tracked file; sandbox deleted.
**My second injection, a finding:** ``release_e2e_grade.py`` with a
skipped test counted as passed -- its ``--self-test`` red, 3 of 14 cases;
**but nothing runs that self-test** (``git grep``: no gate harness, no
workflow), so a grader broken that way would leave every gate green. Not
acceptable as it stands: unit 10a round 2 holds it in a gate.

**P16-25 -- unit 10a round 2** (recorded before dispatch). One fresh agent
(round 1's is spent and not resumed, as tier 1 said) from
``scratch/p16/orch/briefs/u10a-2.txt`` (copy in ``_build/p16-orch/briefs/``)
with ``unit-standing.txt``; tier 1's *Order of work* paragraph of
``p16b-owner-1202b`` copied verbatim (checked by program). Work: (A) the
words with release run 7's ids, per-step runner times and what it does
and does not show, and check 5's measured outcome in the developer pages;
(B) the grader's self-test registered additively in the ``e2e`` harness
(control P runs ``smoke-installed.sh --self-test`` the same way), shown
red by the agent's own injection with ``--only`` of that control, and
round 1's hand-shown ``release-e2e.sh`` cases held in a cheap self-test
if possible, else named for unit 16. No Java, no product behaviour. Report
``_build/p16u10a/r2/REPORT.txt``. After it, I run the gate batch once:
``workflows``, ``flakiness``, ``docs``, ``traceability``, then
``hardening`` alone, then ``pipeline`` and ``e2e`` with ``--jobs 1``.

**Unit 10a ACCEPTED** (2026-12-02 ~20:00; *Sign-offs*, *Unit 10a*): round
2 done (``be6213a``, ``6cad55c``), my gate batch at ``6cad55c`` all green
(``workflows``, ``docs``, ``traceability``, ``flakiness``, ``hardening``
35, ``pipeline`` 38 steps, ``e2e`` 52 controls).

**P16-26 -- the rest of unit 10 split again** (recorded before dispatch).
What the fifteenth orchestrator called 10b becomes two units: **10b** --
the owner's option A guard (``p16b-owner-1202b`` conditions 1 to 4 and
6), with its Windows runner measurement as a new check 5c driving the
product's own pre-run path; **10c** -- Windows and macOS Tier B as far as
each goes, the Windows launcher's locale through the application itself,
and 4e's leftovers (``LimelightWorkingDirectory`` on Windows: the
separator in relative names, a relative name across drives). Why: the
guard is small, has its own acceptance conditions from the owner and
needs its own runner run; Tier B on two more platforms is the larger
and less certain piece, and one agent cannot hold both (units 9 and 10a
each took two or more). **The guard covers a fifth parameter**, my
decision within option A (which tier 1's earlier ruling left to me):
``protein_modslist_file`` reaches Comet through ``comet.params`` exactly
as the four named do -- the product's ``PreRunChecks`` reads the set of
path parameters from the release metadata (the PATH validator), and
records that a missing ``protein_modslist_file`` stops Comet with exit 1
-- so the guard reads the same metadata set plus ``database_name``,
never a hand list. The escalation listed four because it missed it. For
tier 1 to confirm at sign-off. Brief ``scratch/p16/orch/briefs/u10b.txt``
(copy in ``_build/p16-orch/briefs/``), with ``p16b-owner-1202b`` copied
verbatim (checked by program). The guard's decision logic goes in a
PIT-gated package (``org.cometgui.workflow.*`` is not a target, ``D-016``
C), called from the pre-run check.

**Unit 10b paused for a runner run** (2026-12-02 ~21:50;
``_build/p16u10b/REPORT.txt``, STATE PAUSED FOR A RUNNER RUN): commits
``f0aa254`` (``CometParamsPathGuard`` in ``org.cometgui.params.comet.validation``,
PIT-gated; one call in ``PreRunChecks.check``), ``82258ba``, ``d49c029``
(check 5c, ``PreRunGuardProbe.java``), ``0b1bbb6`` (developer words).
The agent wrote its report while its own ``--only e2e`` was still running
(a breach of the standing text); I waited for it: PASS, 52 controls,
1772 s, at ``0b1bbb6``. **Release run 8, purpose stated before the
push**: ``phase16/release-8`` = the commit adding this paragraph plus the
one-line P16-1 trigger. Purpose: unit 10b's condition 4 -- on the Windows
runner check 5c drives the product's own pre-run path
(``CometWorkflow.check``/``prepare``) and must print the guard's refusal
for "é" and "ł" (Comet 2026.03.0 and 2026.02.2; index modes none,
peptide, fragment-ion), with no run directory, no ``comet.params`` and no
Comet output, and the ASCII control prepared; 5a and 5b as run 7.
Expected end of every job as run 7: Linux through the three release
end-to-end steps to step 16, exit 70; Windows and macOS at step 13, exit
70.

**Release run 8 read** (46978526937): every job at its expected end;
Windows check 5c 8 PASS (*Runner runs relied on*). **Unit 10b round 2**
(words after run 8, ``4c53893``) done. **Unit 10b ACCEPTED** (2026-12-03
~00:00; *Sign-offs*, *Unit 10b*).

**P16-27 -- unit 10c** (recorded before dispatch). One fresh agent from
``scratch/p16/orch/briefs/u10c.txt`` (copy in ``_build/p16-orch/briefs/``)
with ``unit-standing.txt``; unit 10's row and the brief's obligation 7
quoted verbatim. Order: an inventory and plan first (what Windows and
macOS Tier B need against what a hosted runner offers); the largest
honest step on each, one harness made platform-general rather than
copies, a part graded as that part; the Windows locale through the
installed application with a code-page letter in a path the product
supports there (not a Comet path parameter, which 10b refuses); 4e's
leftovers as a Windows test run on the runner; the release steps'
"unit 10b" label made true. A stop rule per platform: if Tier B cannot
run honestly on a hosted runner, stop that platform at the measurement
and name what blocks it. Pause for my runner run. Report
``_build/p16u10c/REPORT.txt``.

**Unit 10c paused for a runner run** (2026-12-03 ~01:20;
``_build/p16u10c/REPORT.txt``, STATE PAUSED FOR A RUNNER RUN): commits
``ff29762`` (Tier B harness platform-general: the .msi and .dmg
installed, launched with the bridge, closed as a user does),
``f6e599d`` (``release-e2e.sh`` canonical and Limelight real on Windows
and macOS; no-XML exit 70 there, "not in this release" -- no pinned
Percolator 3.09 off Linux -- for tier 1), ``ae816eb`` (check 6, 4e's
leftovers on the Windows runner's two drives), ``3ebe2c0``, ``0b51acb``,
``14db6bd``, ``7ab03d4``. Its gates: ``workflows`` 48, ``docs`` 1,
``traceability`` 8, ``flakiness`` 44, ``e2e`` 52 PASS (1783 s); the
``cometgui-app`` reactor verify BUILD SUCCESS (app 602 tests, 91 opt-in
skipped). The agent again wrote its report while its own e2e and verify
were running (its context was spent at 394k); I waited for both.
The agent predicts the Windows canonical step may go red where Comet
writes the "é" home's path into the pepXML in Windows-1252 bytes
(step 18 or 26) -- a product finding if so. **Release run 9, purpose
stated before the push**: ``phase16/release-9`` = the commit adding this
paragraph plus the one-line P16-1 trigger. Purpose: the first Windows and
macOS Tier B runs (the canonical scenario on the exact .msi and .dmg,
then Limelight graded from it; no-XML exit 70 there), check 6 on
Windows, Linux unchanged. Expected end: Linux step 16 exit 70; Windows
and macOS step 15 (no-XML) exit 70 if the canonical scenario passes,
else red at a named scenario step.

**Release run 9 read** (47011389807; *Runner runs relied on*): Linux
green; Windows red at check 6 on its own grader's count (seven cases all
OK, six required); macOS red at Tier B's ``launch`` with the failing
sub-assertion cut off by the grader's 300-character message. **P16-28 --
unit 10c round 2** (recorded before dispatch): one fresh agent (round 1's
is spent at 394k) from ``scratch/p16/orch/briefs/u10c-2.txt`` (copy in
``_build/p16-orch/briefs/``), binding round 1's brief in full: check 6
graded by case name; the macOS ``launch`` cause found and fixed at its
cause without loosening; a red release end-to-end step prints each failed
test's whole message, since the release job keeps no report; then pause
for release run 10. Round 1's report has an unfilled gate section; its
gates, read by me from its logs: ``workflows`` 48, ``docs`` 1,
``traceability`` 8, ``flakiness`` 44, ``e2e`` 52 PASS; ``cometgui-app``
reactor verify BUILD SUCCESS. My injection on round 1: ``release-e2e.sh``'s
no-XML step exiting 0 on Windows/macOS -- its ``--self-test`` red ("MISSED
noxml on windows: exit 0 (expected 70 ...)"); restored, ``sha256sum -c``
OK.

**Unit 10c round 2 paused for a runner run** (2026-12-03;
``_build/p16u10c/r2/REPORT.txt``): ``72c055b`` (check 6 graded by case
name against seven; its ``--self-test`` on 12 transcripts), ``265d54d``
(macOS Tier B works under ``RUNNER_TEMP``, one name; a work directory
reached through a link refused on macOS; ``TierBPlatformTest``),
``7d649cd`` (each failed test's whole message in the job log; grader
self-test 18). Its gates, all finished before its report: ``docs`` 1,
``flakiness`` 44, ``e2e`` 52 PASS; ``cometgui-app`` verify BUILD SUCCESS
(606, 91 opt-in skipped). **Release run 10, purpose stated before the
push**: ``phase16/release-10`` = the commit adding this paragraph plus
the one-line P16-1 trigger. Purpose: Windows through check 6 (7 of 7)
into its first Tier B on the .msi; macOS past ``launch``; Linux
unchanged. A red in the Windows scenario at step 18 or 26 from Comet's
Windows-1252 pepXML bytes under the "é" home would be a product finding
for tier 1.


**The fifteenth orchestrator** was dispatched by tier 1 on 2026-12-02 at
``4498be1`` (the brief, *The owner's answer and tier 1's rulings --
2026-12-02, for the fifteenth orchestrator: GitHub's rate limit in the
release job; unit 9's sign-off*, label ``p16b-owner-1202``). What I found,
checked myself: ``git status`` clean on ``main`` at ``4498be1``, equal to
``origin/main``; no Maven, Java, ``build.sh`` or verify process; no
``INJECTION-IN-PROGRESS.txt``; ``/tmp/cometgui-*-probe-*`` 0;
``scratch/p16/orch/build-economy.txt`` equal to the brief's section
(compared by program).

**The owner's answer for me** (``p16b-owner-1202``): GitHub's API limit in
``manifest-verify`` is waited out -- only a 403/429 whose headers show the
limit spent; one wait per step, at most 60 minutes, a reset further away
red at once; a second refusal red with the status, the rate-limit headers
and "COULD NOT VERIFY"; never a test or job retry, no
``continue-on-error``; ``timeout-minutes`` unchanged; one code path for
the nightly and the release job; four stub proofs held in place; no
credential (``check-workflows.py`` rule 5 unchanged). Then one release run
with Linux green to Tier B, which is unit 9's missing Linux evidence.

**Unit 9 sign-off, my checks so far** (2026-12-02, logs under
``_build/p16-orch/u9s/``): read the diff ``653a811..b73e0f2`` (rounds 1 to
3; production Java: ``NarrowCommandLineGuard`` and its one call in
``ProcessService.launch``; the POM version and the enforcer execution;
``build-app-image.sh``'s 0.x refusal; ``smoke-installed.sh`` S15 and its
self-test variants; ``release.yml``'s order). ``mvn -o -pl cometgui-process
-am verify``: BUILD SUCCESS, domain 1239 and process 307 tests, 0
failures, the enforcer's ``enforce-one-version`` executed and passed.
Targeted PIT over ``NarrowCommandLineGuard`` and ``ProcessService``: 54
generated, 52 killed, 2 ``TIMED_OUT`` (``ProcessService`` lines 241
``closeStandardInput`` and 284 ``completion.start()``, both older than
unit 9 by ``git blame``), 0 survived, 0 no coverage -- the agent's figures
reproduced. My injections, each recorded in
``_build/p16-orch/INJECTION-IN-PROGRESS.txt`` and restored with
``sha256sum -c`` OK: (1) the guard's loop started at argument 1, so the
program path went unchecked -- ``NarrowCommandLineGuardTest`` 21 run, 1
failure, ``theProgramPathIsChecked`` "Expected java.io.IOException to be
thrown, but nothing was thrown"; (2) ``cometgui-results/pom.xml`` naming
its parent ``0.1.0-SNAPSHOT`` (which ``_build/m2repo`` holds) --
``mvn -o validate`` exit 1, ``ReactorModuleConvergence`` naming
``cometgui-results:jar:0.1.0-SNAPSHOT``; restored, exit 0; (3)
``build-app-image.sh``'s ``app_version_refused`` accepting a first number
0 -- the script's own grading died "the app-version check graded 0.1.0
accepted, expected refused: the check itself is broken" (a first
``--skip-maven`` attempt died earlier on a stale staged jar, not on the
injection, and is not counted). Still to do: the ``--only`` gates
(``workflows``, ``hardening``, ``pipeline``, ``e2e``, with 9b's
``manifest``, ``docs``, ``flakiness``), run once at unit 9b's final
commit so that one batch covers both; ``docs-build.sh``; Linux's release
job green to Tier B.

**P16-23 -- unit 9b, the rate-limit wait** (recorded before dispatch). One
fresh agent from ``scratch/p16/orch/briefs/u9b.txt`` (copy in
``_build/p16-orch/briefs/``), with ``scratch/p16/orch/unit-standing.txt``
(the build-economy section verbatim) and tier 1's section
``p16b-owner-1202`` copied in verbatim (checked by program). Conditions 1
to 7 of that section are its acceptance conditions; the one exception to
the standing text's "never add a retry" is the single bounded request
wait those conditions define. The agent does not run ``--only pipeline``;
I run it once at sign-off with unit 9's gates. Report
``_build/p16u9b/REPORT.txt``. Why a unit of its own and not unit 9 round
4: it is new behaviour under a new ruling, with its own acceptance
conditions; unit 9 is signed off separately on its own diff.

**Unit 9b round 2 done** (``_build/p16u9b/r2/REPORT.txt``, STATE DONE);
my checks are in *Sign-offs*, *Unit 9b*. My gate batch at ``2340531``
(``workflows``, ``docs``, ``flakiness``, ``manifest``, ``traceability``;
then ``hardening`` alone; then ``pipeline`` and ``e2e``, each ``--jobs 1``)
is running detached, ``_build/p16-orch/u9s/gates.sh``, progress in
``gates.progress``.

**Release run 5, purpose stated before the push** (2026-12-02):
``phase16/release-5`` = this commit plus a P16-1 trigger commit (a push
trigger naming the branch in ``release.yml``, nothing else;
``_build/p16-orch/trigger-rel5.patch``). Purpose: (1) unit 9's missing
Linux evidence -- package, checksums, the smoke S1-S15 in the Debian 12
container and no-test-bridge at unit 9's final code; (2) unit 9b on a real
runner -- if GitHub rate-limits the runner, the log shows one wait and the
listings read after it (or a red with the headers); if not, the step is
green as before and the wait is not exercised there; (3) Windows and macOS
again to Tier B at the same commit. Expected end of every job: step 13,
Tier B, exit 70 (unit 10's stub). One run; a second only if this one is
red for a reason found and fixed.

**STOPPED at a clean point** (2026-12-02 ~06:10, the fifteenth
orchestrator, my context past 290k). Release run 7 (46819694076) read:
every job at its expected end; Linux's three release end-to-end steps
PASSED on the exact artefact in the Debian 12 container; Windows check 5
measured. **Escalated** (*Blockers escalated*, the fifteenth
orchestrator): the ``comet.params`` route on Windows, options A/B/C, A
recommended. **Unit 10a is NOT ACCEPTED**: its agent is spent (356k) and
paused; a successor (a) signs off 10a by its own checks -- read the diff
``c0bd255^..1e0177c`` restricted to unit 10a's four commits (``97a3185``,
``e48db4a``, ``2b77cf9``, ``1e0177c``), its own production or pipeline
injection (e.g. ``release_e2e_grade.py`` counting a skipped method as
passed; ``release-e2e.sh`` skipping the ``cmp`` against SHA256SUMS),
``docs-build.sh``, ``--only`` ``workflows``, ``flakiness``, ``hardening``,
``pipeline`` and ``e2e`` (the agent's runs were green; mine are owed);
and (b) has a fresh agent (10a round 2) finish the words with run 7's
ids and measured step times ("not yet run on a runner" in
``testing.rst``, ``e2e_harness.rst``, the AC-TST-07/08 map notes) -- no
runner run needed for that. Then 10b (Windows/macOS Tier B as far as each
goes, the Windows launcher's locale through the application, 4e's
leftovers, and tier 1's answer on the route), then 11 to 16. Nothing
running, no injection in place, ``/tmp/cometgui-*-probe-*`` 0. Pushed by
me: ``phase16/release-5``, ``-6``, ``-7``. Unit 9b round 1's stale agent
finished at 05:07 (its injections restored, ``sha256sum -c`` OK; the 10a
agent showed no control of its batch read the working-tree file then);
its leftovers ``_build/p16u9b/manifest_verify.py.orig``, ``orig.sha256``
and ``scratch/p16/u9b/peek.py`` are untracked litter, safe to delete.

**Unit 10a paused for a runner run** (2026-12-02 ~05:50;
``_build/p16u10a/REPORT.txt``, STATE PAUSED FOR A RUNNER RUN; the agent
spent 356k tokens and is not resumed): commits ``97a3185``, ``e48db4a``,
``2b77cf9``, ``1e0177c``. Part B: ``scripts/ci/release-e2e.sh`` behind the
three step wrappers (the exact archive by ``cmp`` against SHA256SUMS; the
Debian 12 container on a runner; one Maven run per class set; graded by
``release_e2e_grade.py`` from that run's surefire XML; the Limelight step
grades steps 26-27 from the canonical run instead of running it twice;
Windows and macOS exit 70 naming 10b); red in a sandbox on three planted
production defects. Part A: Windows check 5 (5a each Windows tool's
``RT_MANIFEST`` and imports -- measured on this host from the pinned
bytes: no ``activeCodePage`` in any of the five, narrow ``fopen`` and
argv; 5b real Comet searches with "é", "ł" and ASCII database paths by
the file route and by ``-D``, through the product's own classes, only the
ASCII control graded). Its gates at ``2b77cf9``/``1e0177c``: workflows,
docs, traceability, pipeline (38 steps, 2314 s), e2e (50), flakiness (red
once on its opt-in registry naming the old stub, repaired in ``1e0177c``
to name ``release-e2e.sh``; then 44 PASS), hardening (35) PASS. **Not yet
signed off by me.** The stale 9b round-1 agent's injection window (05:07
UTC) touched no control of this batch (the agent's reading, from its
sandboxes' archive times; to be checked at sign-off by my own reruns).

**Release run 7, purpose stated before the push**: ``phase16/release-7``
= the commit adding this paragraph plus the one-line P16-1 trigger.
Purpose: (1) unit 10a part B -- Linux green through the three release
end-to-end steps in the Debian 12 container on the exact artefact,
expected end step 16 "Sign and notarise", exit 70; (2) part A -- the
Windows job's check 5 lines (5a, 5b) verbatim, the measurement tier 1
asked for; Windows and macOS expected to end at step 13, exit 70 naming
unit 10b; (3) the runner time of each new step.

**Units 9 and 9b ACCEPTED** (2026-12-02 ~04:00; *Sign-offs*, *Unit 9*
and *Unit 9b*): every gate of my batch green, release run 6 green to Tier
B on all three runners, and 9b's wait seen to fire on the macOS runner.

**P16-24 -- unit 10 split; unit 10a** (recorded before dispatch). Unit 10
is split in two: **10a** -- part A, the ``comet.params`` route measured on
the Windows runner (each Windows tool's ``RT_MANIFEST``; a real Comet
search with the database path holding "é", "ł" and ASCII, written by the
product's own writer; ``-D`` for comparison), measured and brought back
with options and a recommendation, no product change (tier 1's ruling:
(b) and (c) are tier 1's; (a) mine, on evidence, in 10b); part B, Linux's
three release end-to-end steps made real on the exact artefact in the
Debian 12 container with the fixture fetched, Windows and macOS still
exit 70 naming 10b; the agent pauses for my runner run. **10b** --
Windows and macOS Tier B as far as each goes, the Windows launcher's
locale through the application itself, and part A's outcome. Brief
``scratch/p16/orch/briefs/u10a.txt`` (copy in ``_build/p16-orch/briefs/``),
with the standing text and tier 1's ``comet.params`` paragraph quoted
verbatim. Why split: one agent cannot hold three platforms' Tier B and a
runner round trip (unit 9 took three agents for less).

**Release run 5 red by my error** (46796310608, ``phase16/release-5`` =
``d30dd7b`` + trigger ``fd67b02``): all three jobs red at step 7, the strict
documentation build, on a title underline too short in this work log (my
*Unit 9b* sign-off heading) -- the local ``docs`` control caught the same
line minutes later. Step 6 green on all three; Linux not rate-limited
("VERIFIED -- all 63 record(s) and member(s)"). Fixed in ``33f494b``.
Lesson, kept from here: ``docs-build.sh`` before every push. **Release
run 6, purpose as run 5's**, at the commit adding this paragraph,
``docs-build.sh`` green on it first.

**Unit 9b round 1 hung** (2026-12-02): the agent committed ``5aced3f``
(parts A and B: the one bounded wait, measured on the response's ``Date``
header, ``RATE_LIMIT_MAX_WAIT`` 3600 s, margin 5 s; ten self-test cases
graded on the waits asked of the injected sleep) at 01:39 UTC, then sat in
one tool call that never ran (its transcript unchanged for 45 minutes, no
process, the tree clean); it could not be stopped from here. **Round 2**:
one fresh agent from ``scratch/p16/orch/briefs/u9b-2.txt`` (binds
``u9b.txt`` in full), logs and report under ``_build/p16u9b/r2/``, told to
stop at once if round 1's pending command ever writes
``_build/p16u9b/INJECTION-IN-PROGRESS.txt`` or ``orig.sha256``.

**The fourteenth orchestrator** was dispatched by tier 1 on 2026-12-01 at
``b6cc1fb`` (the brief, *Tier 1's rulings and the owner's answer --
2026-12-01, for the fourteenth orchestrator: 7d accepted; unit 9 round 2*,
label ``p16b-owner-1201``). What I found, checked myself: ``git status``
clean on ``main`` at ``b6cc1fb``, equal to ``origin/main``; no Maven,
Java, ``build.sh`` or verify process; no ``INJECTION-IN-PROGRESS.txt``
under ``_build/``; ``/tmp/cometgui-*-probe-*`` 0; load average 0.5 on 64
cores; on ``origin`` the branches ``phase16/raw-trial-1``,
``phase16/fixture-ci-1``, ``phase16/pr-pipeline-1`` to ``-9``,
``phase16/pr-pipeline-red-1`` and ``-2``, ``phase16/release-1``.

**The owner's answer and tier 1's rulings for me** (``p16b-owner-1201``):
the first release is **1.0.0** on every platform, set once where the
version is defined, no literal in code, every artefact, checksum, SBOM,
manifest and page carrying the same number, the macOS refusal met and
not removed (kept as a check red on ``0.x`` with a self-test if worth
keeping), recorded in ``STATUS.rst``'s change log (tier 1's) and here;
the Maven retry's bound read per download accepted (``3378f85``); the
Linux smoke's five red checks understood first -- a system java on PATH
is a real user's machine, so the product picking it up is a defect, and
no GLX is the environment, so the smoke may run in the pinned Debian 12
container with an X server and Mesa from ``snapshot.debian.org`` by pin;
the Windows ``.venv\bin`` junction fixed at its cause, the venv step
never skipped; unit 14 checks whether the MSI carries an MS-RL WiX DLL;
unit 16 takes two more tightenings (``check-workflows.py``'s self-test
grading each case on its exit code alone; ``NoFixedSleepInStepsTest``
reading the live source tree).

**P16-21 -- unit 9 round 2** (recorded before dispatch). One fresh agent
(round 1's context is spent; it is not resumed) from
``scratch/p16/orch/briefs/u9-2.txt`` (copy in ``_build/p16-orch/briefs/``):
the round-2 part (A, version 1.0.0; B, the Linux smoke's five checks
understood, then the container; C, the Windows junction at its cause; D,
round 1's open items after run 2), with tier 1's section
``p16b-owner-1201`` and round 1's whole brief (which carries obligations
5 to 7 and the build-economy section) copied in verbatim, all three
checked by program. Report ``_build/p16u9/r2/REPORT.txt``; round 1's
``_build/p16u9/REPORT.txt`` kept. Two instructions of mine for tier 1 to
read: the POM version becomes ``1.0.0`` as condition 1 says, and if
anything in the tree needs a ``-SNAPSHOT`` form the agent stops and asks
me rather than choosing; ``manifests/tools.json``'s
``minimumCometGuiVersion`` (``0.1.0`` in seven rows) is brought to the
same number under condition 2 unless the agent finds a reason, which
comes to me. Runner runs: the agent pauses; I push ``phase16/release-2``
with its purpose stated; at most two more release runs in this unit.

**Unit 9 round 2's work** (2026-12-01; ``_build/p16u9/r2/REPORT.txt``):
commits ``59fd599`` (the version 1.0.0, written once in ``pom.xml``;
maven-enforcer's ``reactorModuleConvergence`` holds the 12 module POMs'
parent version equal, shown red; ``docs/conf.py`` and three gate
harnesses read the version from ``pom.xml``; ``minimumCometGuiVersion``
0.1.0 to 1.0.0 in 26 records; a 0.x app-version refused before jpackage
on every platform, with a self-test) and ``7558cd5`` (the Linux smoke in
the pull-request job's Debian 12 container, its image read from
``pull-request.yml``, ``check-workflows.py`` refusing a second copy of
the digest, floor 47 to 48; S15, a decoy JDK on PATH and as
``JAVA_HOME`` that the installed app must ignore; the Windows junction's
cause, Git Bash turning ``/J`` into ``J:/``, repaired in
``scripts/ci/venv-bin-junction.sh`` with a self-test reproducing run 1's
message; macOS packaging, checksums, smoke ``smoke-installed-macos.py``
and no-test-bridge made real). The agent's reading of run 1: S1 is a
precondition on the launch environment (S7 showed the bundled runtime
ran), red only on the bare runner; S9, S12-S14 red only on the bare
runner (its own Mesa drivers beside the project's Debian 12 Xvfb). No
``-SNAPSHOT`` question arose. Its gate runs at ``7558cd5``:
``workflows`` (48), ``docs``, ``sbom``, ``depscan``, ``manifest``,
``flakiness``, ``proteome``, ``hardening`` (35) PASS; ``pipeline`` PASS
(38 steps, 2699 s, serial); ``e2e``, then ``params``, ``paramui``,
``workflow``, ``install`` still running at the push.

**Pushed** ``phase16/release-2`` (``7558cd5`` plus trigger ``393fa57``, a
push trigger naming this branch in ``release.yml``, nothing else; made
with a temporary index, the working tree untouched while the agent's
gates ran) at 18:58 UTC, run 46720987942, after the ``pipeline`` control
(which runs the release job's steps in a sandbox) passed. Purpose: the
release job on three runners at 1.0.0 -- macOS packaging, checksums,
smoke (the locale through the packaged launcher) and no-test-bridge for
the first time; Linux's smoke in the Debian 12 container with S15;
Windows past the venv junction to its first platform checks (NTFS moves,
the narrow-argv probe), MSI, smoke and no-test-bridge. Each job is
expected to end at the Tier B end-to-end step, exit 70 (unit 10's).

**Round 2 finished** (21:10; ``_build/p16u9/r2/REPORT.txt``, STATE DONE):
two more commits, ``9908c6b`` (the one-version enforcer rule in the
parent's own execution, so ``-pl MODULE`` alone is not refused) and
``77e7809`` (the ``e2e`` control P requires S1-S15; its first run was
red only on the old "S1-S14" summary). The agent's further runs:
``e2e`` PASS 50 (1765 s), ``install`` 95, ``params`` 109, ``paramui``
87, ``workflow`` 110 PASS (serial); ``cometgui-install`` verify 1091
tests 0 failures, ``cometgui-app`` verify 601 tests 0 failures (91
opt-in skipped). ``hardening`` and ``pipeline`` ran before ``9908c6b``;
I rerun them at sign-off.

**P16-22 -- unit 9 round 3** (recorded before dispatch). One fresh agent
from ``scratch/p16/orch/briefs/u9-3.txt`` (copy in
``_build/p16-orch/briefs/``), which binds ``u9-2.txt`` in full (and so
tier 1's ``p16b-owner-1201`` and the build-economy section, verbatim).
Its work, from release run 2: (E) the Windows smoke's converter URL
turned into ``C:/Program Files/Git/v2.8.1/...`` by Git Bash's argument
conversion, and every other slash-led argument on that path; (F) macOS
M7/L7 -- ``user.home`` is the account's home, not the accented ``HOME``
the smoke set (my reading: the JDK reads it from the password database
on macOS), to be confirmed and the check corrected without weakening
the ``sun.jnu.encoding`` and accented ``user.dir`` proof, a product
dependence on ``HOME`` brought to me; (G) **round 2's proposal D1
approved by me**: on Windows only, the product refuses, loudly and as a
recorded failure, to start a narrow-argv native tool (Comet,
Percolator) with an argument the active ANSI code page cannot encode,
the code page read at run time and injectable for a Linux unit test,
red on today's code, targeted PIT; the same damage through a file
(``comet.params``' ``database_name``) examined and brought to me before
the guard widens; the residue for tier 1 and the paragraph for unit 12
written in the report. Reason for approving: the round 1 brief already
asks for a repair or a named residue; a silent wrong path is a defect,
and a refusal is the honest fix within reach -- the residue (such a user
cannot run the tools there) goes to tier 1. (H) the stale words with
run 2's evidence. Then ``phase16/release-3``, meant as the unit's last.

**Round 3's work** (``_build/p16u9/r3/REPORT.txt``, STATE DONE): commits
``d8598b7`` (E: ``release-smoke.sh`` starts native programs with Git
Bash's conversion off and converts each path itself; ``--self-test``
reproduces run 2's message; ``msiexec /a`` hardened the same way),
``aee461e`` (F: confirmed from the JDK and CoreFoundation source that
macOS's ``user.home`` is ``NSHomeDirectory()``, not ``$HOME``; the smoke
also sets ``CFFIXED_USER_HOME``; M7/L7 keep the locale proof, new
M7a/L7a still require the accented home), ``f3928aa`` (G:
``NarrowCommandLineGuard`` in ``cometgui-process`` ``ProcessService.launch``:
on Windows only, a start is refused with an ``IOException`` naming the
argument, the characters and the code page when the code page (read from
``sun.jnu.encoding``) cannot encode an argument; ``java.exe`` guarded too,
because OpenJDK's launcher narrows its command line -- **Q1, confirmed by
me**; ``explorer.exe`` exempt; 21 tests, 2 red with the guard's call
removed; targeted PIT ``org.cometgui.tools.process`` 54/54, 2 named
``TIMED_OUT`` in pre-existing lines, 0 survived), ``9ad5da6`` (H: the
stale words with run 2's evidence), ``b73e0f2`` (the Windows smoke reads
the JVM in the child process jpackage's launcher restarts itself as --
proven by run 4 -- with diagnosis printed on a red; the guard test's MS932
case asserted, not assumed). **Q2, placed by me in unit 10**: Comet reads
``comet.params`` (written as UTF-8) with a narrow ``fopen``, so on Windows
any non-ASCII character in the FASTA's path (even "é") may reach Comet
damaged; unit 10 measures it first (each Windows tool's ``RT_MANIFEST``
for an ``activeCodePage``, and a real search with an "é" in the FASTA's
path on the runner), then decides on evidence; options (b) always ``-D``
and (c) ANSI params are tier 1's. The residue and the paragraph for
unit 12 are in the round 3 report. The agent's gate runs at ``9ad5da6``:
``workflows``, ``docs``, ``traceability``, ``quality``, ``install``,
``params``, ``workflow``, ``pipeline`` (38 steps), ``e2e`` (50),
``percolator``, ``results``, ``pdv``, ``limelight``, ``shell``,
``provenance``, ``paramui``, ``provenanceui`` PASS; ``hardening`` red only
on control 6a (the test's unregistered ``assumeTrue``, found by me,
fixed in ``b73e0f2``); after ``b73e0f2`` ``hardening`` (35),
``flakiness`` (44), ``workflows``, ``docs``, ``traceability`` PASS;
reactor verify of the 13 modules that start ``ProcessService`` green
(``cometgui-process`` 307 tests).

**Unit 9 state at my stop: every round done, NOT ACCEPTED.** Runner
evidence: Windows and macOS green to their expected end (Tier B, exit 70)
in run 4 at ``b73e0f2``; Linux green to Tier B in run 2 at ``7558cd5``
only -- runs 3 and 4 were red at step 6, before packaging, on GitHub API
403s in ``manifest-verify`` (escalated, *Blockers escalated*, the
fourteenth orchestrator). **My sign-off is not done**: a successor must
read the diff ``fcadab1..b73e0f2`` (unit 9's commits only: ``59fd599``,
``7558cd5``, ``9908c6b``, ``77e7809``, ``d8598b7``, ``aee461e``,
``f3928aa``, ``9ad5da6``, ``b73e0f2``), run ``cometgui-process`` verify
and targeted PIT, make its own injections (the guard's call in
``ProcessService.launch``; the enforcer's ``reactorModuleConvergence``;
S15's decoy check in ``smoke-installed.sh``; the 0.x refusal in
``build-app-image.sh``), ``docs-build.sh``, and ``--only`` at least
``workflows``, ``hardening``, ``pipeline`` and ``e2e`` (serial) at the
final commit, and read Linux's release job green to Tier B once tier 1
has ruled on the 403s.

**STOPPED at a clean point** (2026-12-02 ~01:15, my context past 300k):
nothing running, nothing uncommitted, no injection in place,
``/tmp/cometgui-*-probe-*`` 0. Pushed by me: ``phase16/release-2``,
``-3``, ``-4``.


**The thirteenth orchestrator** was dispatched by tier 1 on 2026-12-01 at
``0b009a4`` (the brief, *Tier 1's rulings -- 2026-12-01, for the
thirteenth orchestrator: unit 7d round 4*). What I found, checked myself:
``git status`` clean on ``main`` at ``0b009a4``, equal to
``origin/main``; no Maven, Java, ``build.sh`` or verify process; no
``INJECTION-IN-PROGRESS.txt`` under ``_build/``;
``/tmp/cometgui-*-probe-*`` empty; load average 0.3 on 64 cores; on
``origin`` the branches ``phase16/raw-trial-1``, ``phase16/fixture-ci-1``,
``phase16/pr-pipeline-1`` to ``-8`` and ``phase16/pr-pipeline-red-1`` and
``-2``. ``scratch/p16/orch/build-economy.txt`` equals the brief's *Build
economy* section (compared by program).

**Tier 1's ruling for me** (2026-12-01): Maven Central's 429 by option A
-- Maven's own download transport retries on 429 and 503 only, honours
``Retry-After``, stops after a small fixed number of attempts with a
bounded total wait, set once (``.mvn/maven.config`` or the equivalent)
for this host and every runner; never a test retry (no
``rerunFailingTestsCount``, no job re-run); shown red on a 429 that never
clears and green on a single 429, with a local stub; held in place by
``check-workflows.py`` or a self-test. The two flaky
``cometgui-workflow`` tests fixed at their cause (no retry, quarantine or
loosening; the leaking test fixed if a leaked thread is the cause), the
next red made diagnosable, the fix shown over stated repetitions under
``taskset -c 0-3``. Then one ``phase16/pr-pipeline-9`` run with all ten
jobs green at the final timeouts and my own ``--only`` runs accept 7d.
Unit 9 may run while 7d waits on a runner.

**P16-19 -- unit 7d round 4** (recorded before dispatch). One fresh agent
from ``scratch/p16/orch/briefs/u7d-4.txt`` (copy in
``_build/p16-orch/briefs/``; the twelfth's text before my amendment kept
as ``u7d-4.round3-orch.txt`` there), amended by me with part E (the 429,
under tier 1's four conditions) and tier 1's 2026-12-01 section, the
owner's 2026-11-30 section and the build-economy section copied in
verbatim (all three checked by program). My readings in part E, for the
agent to confirm, not trust: the pinned Maven 3.9.16 carries
maven-resolver 1.9.27 with the HttpClient transport, which may already
retry 429/503 by default -- so the setting must be shown to add something
over the defaults on the stub, and whether run 46518512248's "Could not
find ... (absent)" is a cached 429 is to be found out; the stub is local
(127.0.0.1) and Maven is pointed at it in a sandbox, never through the
real repository list or ``_build/m2repo``; ``check-workflows.py`` may
change additively for the check, its ``workflows`` floor raised, never
lowered. No unit 9 agent runs while the 7d agent works: unit 9 starts
only when the 7d agent has reported and a runner run is in flight.

**7d round 4 reported** (2026-12-01 06:20; ``_build/p16u7d4/REPORT.txt``):
commits ``65ece3f``, ``43e6ecc``, ``5bf72ea``, ``81a2a48``; it asked
whether to run ``--only tests`` -- I run it myself, as part of my
acceptance runs. **Pushed** ``phase16/pr-pipeline-9`` (``81a2a48`` plus
trigger ``198b251``) at 06:27 UTC, run 46590636892; purpose: the gate
job and all nine PIT pieces green at the final timeouts after round 4.
**My repair at sign-off** (``3378f85``): an injected retry interval of
1 s passed ``check-workflows.sh`` while the stub proof's 45-second case
went red on it; the check now requires 60 s of waiting in all with no
``Retry-After`` (a seventh retry case; the ``workflows`` floor 44 to 45).
Not in the pushed run; it touches only the static check, which I run
myself at ``3378f85``.

**Accepted by me: unit 7d** (round 4 and the whole unit; *Unit 7d, round
4*): run 46590636892 all ten jobs green at the final timeouts (gate 44 min
21 s against 90), my two injections, the stub proof 11 of 11, the
module's ``verify``, and ``--only tests`` (87), ``pipeline``,
``workflow``, ``hardening``, ``quality``, ``workflows`` (45) and
``flakiness`` all PASS at ``3378f85``. **Next: unit 9** from
``_build/p16-orch/briefs/u9.txt`` (drafted by me; copied to
``scratch/p16/orch/briefs/u9.txt`` at dispatch).

**P16-20 -- unit 9, the release workflow on three runners** (recorded
before dispatch). One fresh agent from ``scratch/p16/orch/briefs/u9.txt``
(copy in ``_build/p16-orch/briefs/``; the brief's obligations 5 to 7 and
the build-economy section copied in verbatim, checked by program). It
holds the row, P16-5 (each step with no infrastructure exits 70 naming
what it needs; ``release-publish.sh``'s false "NO GIT REMOTE (D-008,
open)" comment corrected), the placements for 9 (the two bare
``ATOMIC_MOVE`` writes and unit 4's replace-on-write examined on NTFS
and APFS; 4e's separator and cross-drive relative name, with 10), unit
8's notes (a ``.deb``/``.rpm`` only from this app-image; the release
steps never run on a runner), and tier 1's dispatch: **the macOS and
Windows launcher locale**, proved through the packaged launcher with a
non-ASCII path on the runner, never by ``-Dsun.jnu.encoding``. Runner
rounds as P16-16 to P16-18: the agent pauses at a clean point, I push
``phase16/release-1`` onward (a trigger commit adding a push trigger to
``release.yml``) and save the job logs under ``_build/p16-orch/rel<N>/``;
at most about three release runs (macOS minutes are dear), each with its
purpose stated before the push. The three end-to-end steps still exit 70
(unit 10's), so a release run is red at the first of them; the agent may
propose to me a step order that runs every platform-independent check
before them, publish last, nothing skipped.

**Unit 9's first questions, and my answers** (2026-12-01, before any
runner run; ``_build/p16u9/REPORT.txt``). (1) **jpackage refuses version
0.1.0 on macOS**: "The first number in an app-version cannot be zero or
negative", for every macOS package type, no option overriding it (the
agent read it in the pinned macOS JDK's jpackage). Options: A, the
product version 1.0.0 or above (the release number: **not ours -- for
tier 1 or the owner**, and it moves texts and a golden quoting
``0.1.0-SNAPSHOT``); B, a stand-in version for jpackage, the bundle
rewritten afterwards and the ``.dmg`` made by ``hdiutil`` -- **rejected**:
it patches a release artefact and departs from the specification's
packaging by jpackage; **C, chosen**: macOS packaging exits 70 naming
the rule until A is decided, the macOS job still showing the toolchain,
the file-system tests and the platform-independent steps. A goes to
tier 1 (*Blockers escalated*). (2) **The release job's order**, approved:
checkout, toolchain, venv, package, checksums, smoke; the new
``ATOMIC_MOVE`` and replace-on-write tests graded from their surefire
reports; manifest, docs, SBOM, no-test-bridge; the three end-to-end
steps; sign and notarise; publish last. Nothing skipped, no
``continue-on-error`` or ``if:``. (3) Accepted, to be shown on the
runner: Linux on the bare ``ubuntu-latest`` runner (a clean machine of
another distribution than the build); WiX fetched by a pinned SHA-256
into ``tools/``; a JDK pin per platform.

**Unit 9 paused for release run 1** (2026-12-01 11:31;
``_build/p16u9/REPORT.txt``): commits ``98c434e`` (the release workflow
on three runners) and ``92e6e12`` (Windows Python output as UTF-8). **One
change to the approved order, confirmed by me**: the steps needing no
package (toolchain, venv, the new platform checks, manifest, docs, SBOM)
run before packaging, so that macOS reaches them past jpackage's version
refusal; then package, checksums, smoke, no-test-bridge, the three
end-to-end steps, sign, publish last; ``check-workflows.py`` holds the
order (the ``workflows`` floor 45 to 47). The agent's own checks:
``--only workflows``, ``docs``, ``hardening``, and ``e2e,pipeline``
serially PASS (side by side both were red on GitHub throttling this host:
"HTTP status 618", 503, a 429 on the link check);
``cometgui-install`` verify 1091 tests, 0 failures. **Pushed**
``phase16/release-1`` (``92e6e12`` plus trigger ``7a9a5fe``, a push
trigger in ``release.yml``, nothing else) at 11:32 UTC, run 46637435093.
Purpose: the first release run on Linux, Windows and macOS -- each
platform's toolchain, platform checks (``ToolCache``'s moves on ext4,
NTFS and APFS; the JDK's ``sun.jnu.encoding``; Windows' narrow argv),
packaging (macOS: the refusal, exit 70), checksums, the smoke through
the installed package, and P16-5's refusals. The unit agent's context
is above 400k tokens: the next round goes to a fresh agent.

**Release run 1 read** (run 46637435093, logs ``_build/p16-orch/rel1/``,
read by me from the three jobs' own logs): all three jobs red, each at a
different step. **macOS** (``142607534362``) red **as designed**: steps 3
to 8 success (toolchain, venv, the platform checks, manifest, docs,
SBOM), then the package step ran jpackage, saw it refuse 0.1.0 and exited
**70** naming the escalated version decision. **Linux**
(``142607533640``): toolchain, platform checks, package and checksums
success; **the smoke red**, 5 checks -- S1 (``PATH=/usr/bin:/bin`` finds
the runner's ``/usr/bin/java``), S9 and S12-S14 (the launcher printed
"Error in glXCreateNewContext, remote GLX is likely disabled" on the bare
``ubuntu-latest`` runner). **Windows** (``142607534122``): red at the venv
step, "FATAL: could not make the junction .venv\bin -> .venv\Scripts"
(``Parameter format not correct``); nothing after it ran. For the next
round of unit 9, a fresh agent: the Windows junction, and whether the
Linux smoke's two findings are the runner's (a system java on PATH, no
GLX) or the smoke's assumptions -- and whether Linux release
qualification should then run in the pinned Debian 12 container after
all (my approval of the bare runner was conditional on the runner
showing it).

**STOPPED at a clean point** (2026-12-01 11:45), on my own context (well
past 250k tokens): unit 9 is **IN PROGRESS, paused** after release run 1;
nothing running, nothing uncommitted, no injection in place,
``/tmp/cometgui-*-probe-*`` 0. The unit 9 agent is idle and holds
nothing in the tree (its context is spent; do not resume it). **A
successor's first job:** unit 9's next round with one fresh agent, from
``scratch/p16/orch/briefs/u9.txt`` plus ``_build/p16u9/REPORT.txt`` (the
agent's own record of run 1's design and checks), the answers above
(macOS option C, the confirmed order, the three accepted decisions) and
run 1's logs in ``_build/p16-orch/rel1/``; then ``phase16/release-2``.
Pushed by me: ``phase16/pr-pipeline-9``, ``phase16/release-1``.


**The twelfth orchestrator** was dispatched by tier 1 on 2026-11-30 at
``a3150b9`` (the brief, *The owner's answer -- 2026-11-30, for the twelfth
orchestrator: PIT on GitHub*). What I found, checked myself: ``git status``
clean on ``main`` at ``a3150b9``, equal to ``origin/main``; no Maven, Java,
``build.sh`` or verify process; no ``INJECTION-IN-PROGRESS.txt`` under
``_build/``; ``/tmp/cometgui-*-probe-*`` empty; load average 0.1 on 64
cores; on ``origin`` the branches ``phase16/raw-trial-1``,
``phase16/fixture-ci-1``, ``phase16/pr-pipeline-1`` to ``-5`` and
``phase16/pr-pipeline-red-1``.

**The owner's answer for me** (2026-11-30): PIT becomes its own check a
change must pass before it merges -- its own job or jobs on
``pull_request`` and ``merge_group``, in the same pinned container as the
same user, split into parallel pieces that each grade exactly as today
and together cover the whole target list (``check-workflows.py`` refusing
a split that drops or doubles a package, shown red); each piece's timeout
new, from one measured run by a recorded rule, within six hours; a
planted surviving-mutant defect red on a runner, then the full set green;
the owner's steps to mark the check required written in
``docs/developer/`` (no repository setting changed by us); the
pull-request job keeps everything else within its 90 minutes, not
raised. Tier 1's own ruling: the font stack from ``snapshot.debian.org``
at the same timestamp, pinned. Unit 8 goes ahead while 7d waits on
runners, one unit agent in the tree.

**P16-18 -- unit 7d round 3, and unit 8 beside its runner waits**
(recorded before dispatch). One fresh agent from
``scratch/p16/orch/briefs/u7d-3.txt`` (copy in ``_build/p16-orch/briefs/``;
the owner's section and the build-economy section copied in verbatim,
checked by program), rounds as P16-16 and P16-17: the measuring run on
``phase16/pr-pipeline-6`` (each piece at ``timeout-minutes: 360``, a new
timeout, GitHub's limit), then the final timeouts green on
``phase16/pr-pipeline-7`` and the planted red on
``phase16/pr-pipeline-red-2``. My readings for it, **for tier 1 to read**:
start from one piece per PIT module (nine modules switch the gate on);
the timeout rule I proposed is ``ceil(2 x measured job minutes)``, capped
at 360, and a piece measured over 180 minutes is a stop, not a cap; every
whole-reactor grading check (``MISSING``/``VACUOUS``/``UNEXPECTED``,
``OFF``, ``EMPTY``) must still be made by some job, named; a local
``scripts/build.sh`` still runs and grades the whole PIT as today; the
known trap that GitHub reports a **skipped** job as passing to branch
protection, so a summary job is not the only required check unless shown
red on a runner when a piece is red -- the simplest honest answer is to
require every piece's own check, names taken from the run's check-runs.
Splitting the gates stage changes ``build.sh``'s gates stage, so
``--only tests`` is relevant (the agent asks me first). **Unit 8 runs
only while the 7d agent is paused at a clean point** and a runner run is
in flight, as P16-17.

**7d round 3, first pause** (2026-11-30 19:20): ``bd13a85`` (the font
stack from the snapshot) and ``eacb761`` (PIT as the job ``mutation``,
nine pieces, one per switched-on module, ``build.sh --pit-piece``; the
gate job's ``test-gates.sh`` runs ``--only gates --gates-without-pit``);
``phase16/pr-pipeline-6`` pushed (run 46494894019). The agent's
``--only tests`` at ``eacb761`` went **red in control C** (956 s; 41 PASS,
2 FAIL; control M not reached): ``Phase00NormalizerTest`` 4 of 9 fail
when ``scratch/`` is a symbolic link, as in the tests control's sandbox
-- the test takes the root from ``UpstreamArtefacts.repositoryRoot()``
where it means the checkout the outputs were made in
(``Phase00Normalizer.madeIn``). A test-only defect from 7c round 2,
unseen because no ``--only tests`` ran after it. Checked by me against
the code. **Placed in 7d round 3 as item R3-T** (fix at its cause, test
code only, red on the old test in a linked sandbox, then ``--only tests``
again), because 7d needs that control green.

**Accepted by me: unit 8** (``55e7458``, ``1af4e22``, ``fffeed4``;
*Unit 8*). **7d round 3 not accepted** (``bd13a85``, ``eacb761``,
``2f39d4b``, ``3d7d7a7``; *Unit 7d, round 3*): on the runner the gate job
is green in 49-55 minutes against 90, all nine PIT pieces green (run
46494894019), the planted surviving-mutant red seen (run 46518515613);
but run 46536764436 showed two cometgui-workflow tests flaky on 4 cores
and Maven Central's 429 for the third time. My own ``--only`` runs at
``fffeed4`` are done and green (``tests`` 87, ``e2e`` 50, ``pipeline``
on its rerun, ``hardening``, and the seven small gates).

**STOPPED at a unit boundary** (2026-12-01 03:45), on tier 1's
instruction (my context above every predecessor's stopping point):
nothing running, nothing uncommitted, no injection in place,
``/tmp/cometgui-*-probe-*`` 0. The 7d round-3 agent is idle and holds
nothing in the tree. **A successor's first job:** tier 1's ruling on the
429 (*Blockers escalated*, the twelfth orchestrator); then **7d round 4**
from ``scratch/p16/orch/briefs/u7d-4.txt`` (written, both verbatim
sections checked by program; amend it by tier 1's ruling on the 429),
then one runner run (``phase16/pr-pipeline-9``) with the gate job and all
nine pieces green at the final timeouts, then 7d's acceptance; unit 9
may run while 7d waits on a runner. Pushed by me:
``phase16/pr-pipeline-6``, ``-7``, ``-8`` and ``phase16/pr-pipeline-red-2``.

**The eleventh orchestrator** was dispatched by tier 1 on 2026-11-30 at
``39bea51`` (the brief, *Tier 1's rulings -- 2026-11-30, for the eleventh
orchestrator: unit 7d round 2*). What I found, checked myself: ``git
status`` clean on ``main`` at ``39bea51``, equal to ``origin/main``; no
Maven, Java, ``build.sh`` or verify process; no ``INJECTION-IN-PROGRESS.txt``
under ``_build/``; ``/tmp/cometgui-*-probe-*`` empty; load average 0.1 on
64 cores; on ``origin`` the branches ``phase16/raw-trial-1``,
``phase16/fixture-ci-1`` and ``phase16/pr-pipeline-1`` to ``-4``.
``unit-standing.txt`` and ``briefs/u8.txt`` hold the brief's *Build
economy* section verbatim (compared by program).

**Tier 1's ruling for me: option A** -- the pull-request job's build and
test steps in a Debian 12 container pinned by image digest, the digest in
one place and required by ``check-workflows.py``; ``stub.c`` committed
under ``scripts/fixtures/`` with its bytes unchanged and the stub built in
provisioning (its ``.so`` pinned if the build is reproducible, else the
source and the compiler's package version); the X11 packages from
``snapshot.debian.org`` at a fixed timestamp with the same pins, and
anything the image supplies named, versioned and checked; no test's
expected value changed or test excluded; ``LimelightUploadUiTest``'s
home-directory sweep and ``FileSizeLimitRunTest``'s ``prlimit`` watched;
the round-1 ruling still binding (no ``--fail-at-end``, skipped module or
excluded class; the 90-minute timeout not raised; figures to tier 1 if it
does not fit). Accepted from the tenth orchestrator: the importer jar
pinned beside the Percolator and Boost packages, not in ``tools.json``;
P16-16's red branch; the ``--preserve-status`` fix, subject to my
sign-off. The tenth orchestrator's acceptance duties are mine: my own
``--only pipeline``, ``hardening``, ``pdv`` and ``limelight``, the runner
red on a one-byte wrong pin, one full green job with its time. Unit 8
may go ahead while 7d waits on a runner, one unit agent in the tree.

**P16-17 -- unit 7d round 2, and unit 8 beside its runner waits**
(recorded before dispatch). One fresh agent from
``scratch/p16/orch/briefs/u7d-2.txt`` (copy in ``_build/p16-orch/briefs/``;
both tier 1 sections and the build-economy section copied in verbatim,
checked by program), rounds as P16-16, its green branches
``phase16/pr-pipeline-5`` onward and the red ``phase16/pr-pipeline-red-1``.
Risks I put to it to prove or refute, none a licence to change a test:
a job container runs as **root**, and at least 18 test files expect a
permission refusal root does not get, so the build and test steps run as
an unprivileged user, required by ``check-workflows.py``; the X11
closure left out what *this host's* full system has, which the minimal
image may lack, so the container's prerequisites are found from the
image's own package list and installed by name and exact version from
the snapshot, apt's checks on; the font stack has the X11 stack's
vanishing risk and is recorded for tier 1, not changed. **Unit 8 runs
only while the 7d agent is paused at a clean point** (its round
committed, nothing of it running) and a runner run is in flight; the 7d
agent resumes only when unit 8's agent has reported and ended. My own
acceptance ``--only`` runs are made on a quiet tree with no unit agent
working.

**7d round 2 dispatched** (2026-11-30 04:28) and paused for its runner run
at ``e2fd73e`` (05:07). Pushed by me at 05:08 (*Runner runs relied on*):
``phase16/pr-pipeline-5`` (the trigger only) and ``phase16/pr-pipeline-red-1``
(the trigger and one byte of ``gcc-12``'s pin). **The red run** is red as
planted, at the packages step, nothing installed. **The container run**:
every provisioning step green, the whole reactor **green in the container**
(10,590 tests, 0 failures; ``HostCxxRuntimeTest``, ``RealBinaryProbeTest``,
``FileSizeLimitRunTest`` and ``LimelightUploadUiTest`` among them), then
**cancelled at the 90-minute timeout inside PIT** (45 min 7 s to PIT, PIT
unfinished after 44 min 53 s). **7d STOPPED** (2026-11-30 06:50) on the
ruling's stop rule -- the job does not fit -- checked by me (*Unit 7d,
round 2*); my own acceptance runs are done (``--only pipeline``, ``pdv``,
``limelight``, ``hardening``, the small gates, ``docs-build.sh``, my
injection, the runner red). **The question is with tier 1** (*Blockers
escalated*, the eleventh orchestrator): what the pull-request job runs is
the owner's -- options A (PIT to the nightly; my recommendation), B, C --
and whether unit 8 goes on meanwhile (my recommendation: yes). **I
stopped here, by my instructions**: nothing running, nothing uncommitted,
no injection in place, ``/tmp/cometgui-*-probe-*`` empty; the 7d agent is
idle and holds nothing in the tree. **A successor's first job:** on tier
1's answer, 7d's next round by it (a fresh agent from
``_build/p16u7d2/REPORT.txt``, ``briefs/u7d-2.txt`` and the answer), whose
acceptance needs one full green job; or unit 8 from ``briefs/u8.txt``
(update its "Depends on" line first) if tier 1 says 8 goes on.

**The tenth orchestrator** was dispatched by tier 1 on 2026-11-30 at
``1a10764`` (the brief, *Tier 1's rulings -- 2026-11-30, for the tenth
orchestrator: unit 7d*). What I found, checked myself: ``git status`` clean
on ``main`` at ``1a10764``, equal to ``origin/main``; no Maven, Java,
``build.sh`` or verify process; no ``INJECTION-IN-PROGRESS.txt`` under
``_build/``; ``/tmp/cometgui-*-probe-*`` empty; load average 0.2 on 64
cores; on ``origin`` the branches ``phase16/raw-trial-1``,
``phase16/fixture-ci-1`` and ``phase16/pr-pipeline-1``.

**Tier 1's ruling for me:** unit 7d (the pull-request pipeline provisioned
on a runner) before unit 8, on seven conditions -- every missing input
fetched by pin (the four mirror artefacts by their manifest pins; 3.09
extracted from the pinned ``.deb`` by the same commands, the binary checked
against a pin; ``limelightSubmitImport.jar`` v8.3.1 pinned with its
upstream URL and this host's SHA-256); ``run-percolator-3.09.sh``
committed, its pin kept (re-pinned with a review record only if its bytes
change); the X11 stack from a named, versioned source; no
``--fail-at-end``, skipped module or excluded class; the job measured on a
4-core hosted runner against its 90-minute timeout, never raised; red on a
one-byte wrong pin, then green, the full job green on a ``phase16/``
branch with every suite's outcome from the log; split if one agent cannot
hold it. A later module needing an input no pinned source gives, or a job
that does not fit, stops the unit and goes to tier 1 with the figures.

**7d dispatched** (2026-11-30) from ``scratch/p16/orch/briefs/u7d.txt``
(copy in ``_build/p16-orch/briefs/``; tier 1's section and the
build-economy section copied in verbatim, checked by program), one fresh
agent, P16-16. My reading for it, **for tier 1 to read**: the importer
jar is not put in ``manifests/tools.json``, which the product ships and
reads with an enum-typed ``tool`` field; it is pinned (URL, size,
SHA-256) in a committed record the provisioner refuses to run without,
as the Percolator and Boost packages are, and checked by the manifest
verification only if that can be done additively.

**7d, first runner round** (2026-11-30): the agent's provisioning
(``ea9e1aa``, ``43ea35c``, ``81ccca0``) green on the runner (runs
46345438261 and 46345784710, *Runner runs relied on*); the reactor then
red at ``cometgui-tools`` on one test (uutils' ``timeout``, fixed in the
test's wrapper at ``5913560``). Found by the agent, **for tier 1, not
fixed**: ``cometgui-install``'s ``RealBinaryProbeTest`` reads a stub
``libboost_filesystem.so.1.83.0`` built by hand from an uncommitted
``scratch/phase05/stublib/stub.c`` -- **no pinned source** -- and
asserts this Debian 12 host's loader text (``GLIBCXX_3.4.30``, a
``GLIBC_2.38`` line), which the runner will not give. The next run will
show what ``cometgui-install`` does on the runner.

**Run 46349149312** (``phase16/pr-pipeline-4``, at ``5913560``): the
provisioning green, ``cometgui-tools`` green on the runner, then
``cometgui-install`` red on two tests -- the stub, and
``HostCxxRuntimeTest``'s upper bound, which is this Debian 12 host's
(``ubuntu-latest`` is now Ubuntu 26.04). **7d STOPPED on its stop rule**
(2026-11-30 05:00), checked by me (*Unit 7d -- stopped*); the question is
with tier 1 (*Blockers escalated*, the tenth orchestrator), with my
recommendation (a Debian 12 container pinned by digest, stub.c committed)
and whether unit 8 goes on meanwhile. **I stopped here, by my
instructions**: nothing running, nothing uncommitted, no injection in
place, ``/tmp/cometgui-*-probe-*`` empty; the agent has ended. Pushed by
me: ``phase16/pr-pipeline-2``, ``-3``, ``-4`` (trigger commits only).
**A successor's first job:** on tier 1's answer, 7d's next round by it --
a fresh agent from ``_build/p16u7d/REPORT.txt`` and ``briefs/u7d.txt``,
with the answer copied in -- or unit 8 from ``briefs/u8.txt`` if tier 1
says 8 goes on while 7d waits.

**The ninth orchestrator** was dispatched by tier 1 on 2026-11-29 at
``58e430a`` (the brief, *The owner's answer and tier 1's rulings --
2026-11-29, for the ninth orchestrator*). What I found, checked myself:
``git status`` clean on ``main`` at ``58e430a``, equal to ``origin/main``;
no Maven, Java, ``build.sh`` or verify process; no
``INJECTION-IN-PROGRESS.txt`` under ``_build/``; ``/tmp/cometgui-*-probe-*``
empty; load average 0.2 on 64 cores; ``unit-standing.txt`` and
``briefs/u7c.txt`` hold the brief's *Build economy* section verbatim
(compared by program). The older "real checks" job of run 46249984063
(``141305808432``) **completed, success**, 09:58-10:20 UTC (read from the
API; added to *Runner runs relied on*).

**Tier 1's rulings for me, and where each lands:** ``D-016`` is decided,
option C for this release -- unit 6 is closed PARTIAL for good, nothing of
PIT is committed, and the deferral is recorded in ``testing.rst``'s
mutation section, one plain paragraph citing ``D-016`` and both
measurements, by **unit 12** if it touches that section, else **unit 16**.
Comet's fixed four threads in the matrix: one sentence in ``testing.rst``,
in the unit that next touches the matrix, else **unit 16**.
``AC-TST-10``'s nightly half is tier 1's at the exit gate (the run is
recorded, nothing more). **Unit 16** takes three tightenings: the stub
census refuses "D-006" as a reason (a planted stub shown refused); the
Windows RAW stub names its real owner and phase; a fast test for
``SearchSteps$BuildIndex.verifyReusable`` (wrong checksum, wrong size, each
refused; each assertion red on an injection).

**7c dispatched** from ``scratch/p16/orch/briefs/u7c.txt`` (copy in
``_build/p16-orch/briefs/``), brought up to date by me: ``D-016`` decided,
the real-checks job's conclusion.

**7c STOPPED on its stop rule** (2026-11-29 14:20): Phase 00's outputs
can be made on a runner by checksum in about 83 s, but 22 of the 34
classes pin the SHA-256 of 14 files that carry the run's date or this
checkout's absolute path, so no runner (and no other clone) can pass them
while those pins stand. Two documentation commits accepted (``416434b``,
``af1adc3``); nothing wired into any workflow; nothing pushed. Checked by
me (*Unit 7c*). **The question is with tier 1** (*Blockers escalated*, the
ninth orchestrator). **I stopped here, by my instructions**: nothing
running, nothing uncommitted, no injection in place,
``/tmp/cometgui-*-probe-*`` empty. Unit 8's brief is drafted
(``scratch/p16/orch/briefs/u8.txt``, the build-economy section verbatim,
checked by program); it does not depend on 7c's answer. **A successor's
first job:** on tier 1's answer, either 7c round 2 by that answer, or unit
8 if tier 1 says 8 to 16 go on while 7c waits.

**Tier 1 answered** (``bc2af11``; the brief, *The owner's answer and tier
1's rulings -- 2026-11-29, unit 7c*): the owner chose **A** (the 14 files
pinned by a digest that leaves out only the run's date and the checkout
root; one normalizer; seven self-test cases; a review record; one
pull-request step, green on a ``phase16/`` branch and red on a planted
change; no tool, spectrum or FASTA checksum weakened).
``phase16/pr-pipeline-1`` runs **once, after 7c round 2 lands**, trigger
commit only; every suite's outcome, the 4-core time against the 90-minute
timeout and every gitignored input lacked go to tier 1; no timeout raised,
nothing unpinned fetched. Units 8 to 16 go on after 7c round 2. **7c round
2 dispatched** from ``scratch/p16/orch/briefs/u7c-2.txt`` (the section
copied in verbatim, checked by program; condition 5's runner green is the
``pr-pipeline-1`` run, pushed by me).

**7c round 2, first pause** (2026-11-29): ``fb90599`` committed (the
normalizer ``Phase00Normalizer``, its self-test, the 14 pins, the step);
35 of 35 classes green here, 32 of 35 in a scratch-less sandbox. Two
questions, answered by me: **(1)** two size pins of ``limelight.xml``
(``11_239_398L``, ``LimelightXmlJudgeTest`` and
``LimelightUploadClientTest``) carry the checkout root's length -- **my
reading of the owner's answer**: they are a pin of one of the 14 files, so
the constant becomes the normalized file's byte length (same normalizer),
and where the product reports a size the test asserts it equals the actual
file's; both in the review record, each shown red. **For tier 1 to read.**
**(2)** ``FakeLimelightServerTest`` needs the upload-spike importer jar
(gitignored): not fetched, by tier 1's ruling; the pull-request run
measures it.

**Accepted by me: 7c round 2** (``25916b3``; *Unit 7c, round 2*): the 14
pins normalised by one helper, the size pins by my reading, the
pull-request step. The agent went silent after its last check (22:54) and
wrote no final report; I ran the remaining checks myself. **Unit 7 is
accepted.** **Next:** push ``phase16/pr-pipeline-1`` (trigger commit only,
P16-1) and read it for tier 1; meanwhile unit 8 from
``scratch/p16/orch/briefs/u8.txt``.

**The pull-request run read** (run 46330660173; *Runner runs relied on*;
*Blockers escalated*, the ninth orchestrator, second list): the Phase 00
step green on the runner in 84 s, and the 14 normalised pins hold there
(12 of the 17 ``cometgui-tools`` classes of the 34 green; the other five
for other inputs); the reactor stops at ``cometgui-tools`` on 13 classes
that lack other gitignored inputs, so workflow, ui, app, the gates and PIT
never ran and the 90-minute question is unanswered. **STOPPED at a unit
boundary** (2026-11-30 01:10), my own context long after units 7c and 7c
round 2 and this run: nothing of mine running, nothing uncommitted, no
injection in place, ``/tmp/cometgui-*-probe-*`` empty, the push worktree
removed (the branch stays on ``origin``). The 7c round 2 agent is idle
and could not be stopped from here; it holds nothing in the tree. **A
successor's first job:** tier 1's answer on the run's findings if it
bears on unit 8; else **unit 8** from ``scratch/p16/orch/briefs/u8.txt``
(drafted 2026-11-29, the build-economy section verbatim, the placements
of *Placements for units 8 to 16*; read it against unit 8's row first),
then 9 to 16.

**The eighth orchestrator** was dispatched by tier 1 on 2026-11-29 at
``3b8a994``. What I found, checked myself: ``git status`` clean on
``main`` at ``3b8a994``; no Maven, Java, ``build.sh`` or verify process;
no ``INJECTION-IN-PROGRESS.txt`` under ``_build/``;
``/tmp/cometgui-*-probe-*`` empty; load average 0.5 on 64 cores;
``unit-standing.txt``, ``briefs/u6-2.txt`` and ``briefs/u7.txt`` still
hold the brief's *Build economy* section verbatim (compared by program).
Tier 1's instruction: 6 round 2 first; on its condition 5, commit nothing
of PIT, record the figures and go on with 7 (tier 1 takes them to the
owner); no third configuration. Then 7 (its brief brought up to date
first), 8 to 16, each placement carried into its unit's brief, and every
brief naming ``handoffs/PHASE-16-BRIEF.rst`` and the section it cites by
full title, or copying its conditions in (6b's lesson).

**6 round 2 dispatched** (2026-11-29, about 03:30) from
``scratch/p16/orch/briefs/u6-2.txt`` (copy in ``_build/p16-orch/briefs/``),
brought up to date by me: tier 1's six conditions copied in verbatim from
the brief's section *The owner's answer and tier 1's rulings --
2026-11-29, for the seventh orchestrator*; the build's own thread rule
stated (``nproc``/2, cap 16, floor 4: 16 threads here, 4 under
``taskset -c 0-3``); if the 16-thread run is already over the bound the
agent stops and reports, with no computed figure for the taskset case.

**Unit 7 split into 7a, 7b, 7c** (P16-15) before dispatch; the three
briefs are in ``scratch/p16/orch/briefs/`` (copies in
``_build/p16-orch/briefs/``), the 2026-11-28 draft kept as
``u7.2026-11-28.txt``.

**6 round 2 STOPPED on condition 5** (2026-11-29 05:35): about 80
minutes added at 16 threads (1 h 38 min 40 s against 18 min 41 s); every
package at or above 80%, but the fast set leaves the cached index's
checksum check uncovered. Nothing committed. Checked by me (*Unit 6,
round 2*); the figures are with tier 1 (*Blockers escalated*, the eighth
orchestrator). **Next: 7a**, from ``scratch/p16/orch/briefs/u7a.txt``.

**Accepted by me: 7a** (``2d20c8f``, with my floor commit ``3e8e1a7``:
the ``tests`` floor 80 to 87; *Unit 7a*). Tier 1's not-adopted wording and
its ``fixtures/`` placement are done there. **Next: 7b**, from
``scratch/p16/orch/briefs/u7b.txt``.

**7b dispatched**; one runner run pushed by me, ``phase16/fixture-ci-1``
(*Runner runs relied on*). **Accepted by me: 7b** (``a4386e3``; *Unit
7b*): the three fixture jobs and the acceptance job real and green on a
hosted runner, performance red by design, every stub's words true.

**STOPPED at a unit boundary** (2026-11-29 10:30), my own context long
after three units (6 round 2, 7a, 7b): nothing of mine running, nothing
uncommitted, no injection in place, ``/tmp/cometgui-*-probe-*`` empty.
One remote job is still running and is not this phase's evidence: the
older "real checks" job of run 46249984063 (``141305808432``); a
successor may read its conclusion and add it to the row. **A successor's
first job: unit 7c** from ``scratch/p16/orch/briefs/u7c.txt`` (brought up
to date by me with 7a's and 7b's facts; it holds the build-economy
section verbatim and tier 1's ruling on Phase 00's outputs verbatim), then
8 to 16, each with its placements (this log's *How the remaining units are
briefed*, and the "For tier 1" and "Placed" lists of 6 round 2, 7a, 7b).
``D-016`` is with the owner (*Blockers escalated*, the eighth
orchestrator); nothing waits on it.


**The seventh orchestrator** was dispatched by tier 1 on 2026-11-28 at
``d7f9e3b`` (the brief, *Tier 1's answers -- 2026-11-28, for the seventh
orchestrator*). What I found, checked myself: ``git status`` clean on
``main`` at ``d7f9e3b``, equal to ``origin/main``; no Maven, Java,
``build.sh`` or verify process; no ``INJECTION-IN-PROGRESS.txt`` under
``_build/``; load average 0.2 on 64 cores; ``scratch/fixture-ci`` and
``scratch/scientific-path`` present; ``unit-standing.txt`` and
``briefs/u6.txt`` still hold the brief's *Build economy* section verbatim
(compared by program).

**Tier 1's rulings for me, and where each lands:**
``startup-first-window`` stays at 7000 ms (a red on noise goes to tier 1;
never raised here); STATUS's fixture paragraph is tier 1's; **the**
``pipeline`` **control's link-check run time is unit 16's** -- it may send
its GitHub requests with the credential the environment supplies (never
printed, logged or stored), behaves as today without one, skips no link,
shortens no list, never counts a rate-limited answer as a pass, and is shown
red on a planted dead link. Unit 6's one ``--only tests`` run is recorded
as the proof of 5e's preflight change.

**Unit 6 dispatched** (2026-11-28 19:45) from
``scratch/p16/orch/briefs/u6.txt``, one fresh agent. **Unit 6 PARTIAL**
(2026-11-29): ``D-017`` accepted by me at ``9d0fb50`` (with ``03ef29d``);
``D-016`` option B measured at about 105 minutes added to the build, seven
times the bound, so nothing of it is committed and it is with tier 1
(*Blockers escalated*, the seventh orchestrator). A defect found on the
way, a step's ``Error`` hanging the run, is placed as **unit 6b**
(P16-14), for tier 1 to confirm. Unit 7's brief is drafted
(``scratch/p16/orch/briefs/u7.txt``; it carries every placement for unit
7 named in this log).

**Tier 1's answers, 2026-11-29** (the brief's last section; ``main`` at
``aa4158f``): (1) the owner chose **B1** -- unit 6 round 2 re-measures
``D-016`` with PIT's tests narrowed, by one named, recorded mechanism, to
those that start no real external program; targets, mutators, the 80%
per-package rule and ``D-014`` unchanged; the left-out tests stay in the
build; the time measured at the build's settings **and** under ``taskset
-c 0-3``; each package's score beside its full-test score, every survivor
named; the gate shown red by an injection only the fast tests see; over
the bound or any package below 80%: nothing of PIT committed, stop and
report, no third configuration; the probe litter kept out of ``/tmp`` or
cleaned and counted. (2) **Unit 6b confirmed**: the run ends failed, the
step recorded failed under ``R-PROV-01`` rev. 24, the log says why, the
``Error`` not lost, a test red on today's code; before unit 7. (3) Go on:
6b, 6 round 2, then 7 to 16; if 6 round 2 stops on its condition 5, go on
with 7. The agent's one ``--only tests`` run is accepted as unit 6's
proof; 6 round 2 runs it once for its own change.

**Order:** 6b first (it changes the engine, whose tests round 2's PIT
runs), then 6 round 2. **6b dispatched** 2026-11-29 from
``scratch/p16/orch/briefs/u6b.txt``.

**Accepted by me: 6b** (``b13f890``; *Unit 6b*). **6 round 2 is briefed,
not dispatched**, in ``scratch/p16/orch/briefs/u6-2.txt`` (copy in
``_build/p16-orch/briefs/``): tier 1's six conditions, the hard stop
(nothing of PIT committed over the bound or below 80%; no third
configuration), round 1's findings, and, if adopted, one ``--only tests``
run. If it stops on its condition 5, unit 7 goes on (tier 1).

**STOPPED at a unit boundary** (2026-11-29 03:40), my own context long
after units 6 and 6b: nothing running, nothing uncommitted, no injection
in place, nothing pushed, ``/tmp/cometgui-*-probe-*`` empty. **A
successor's first job:** dispatch **6 round 2** from
``scratch/p16/orch/briefs/u6-2.txt`` (read it against tier 1's six
conditions in the brief's last section first; it holds the build-economy
section verbatim), sign it off, then 7 from ``scratch/p16/orch/briefs/u7.txt``
(bring it up to date: it predates 6b and round 2), 8 to 16. If round 2
stops on its condition 5, report it to tier 1 and go on with 7.

**Earlier -- STOPPED on that question** (2026-11-29 00:35): nothing running,
nothing uncommitted, no injection in place, nothing pushed, the 88
Percolator probe directories the PIT run left in ``/tmp`` counted and
removed. **A successor's first job:** on tier 1's answer to ``D-016``,
either the measurement it asks for (option B1, a unit of its own) or
nothing; then 6b if confirmed, then 7 from its brief (read it against
unit 7's row first), 8 to 16.


**The sixth orchestrator** was dispatched by tier 1 on 2026-11-28 at
``eb0ab34`` (the brief, *The owner's answer -- 2026-11-28*). What I found,
checked myself: ``git status`` clean on ``main`` at ``eb0ab34``; no Maven,
Java, ``build.sh`` or verify process; no ``INJECTION-IN-PROGRESS.txt``
under ``_build/``; load average 0.7 on 64 cores; ``unit-standing.txt``
still holds the brief's *Build economy* section verbatim (compared by
program).

**The owner's ruling of 2026-11-28** (relayed by tier 1): retake
``percolator-fixture`` by the recorded procedure, at 5.0 s (option A), on
five conditions -- the procedure exactly (twice the median and 1.5 times
the slowest, from a full run, through ``propose``; another figure is used
and reported; never rounded toward looser); a rationale naming the new
input, both medians with their dates and the owner's approval of
2026-11-28; red under a Percolator-step delay, green restored; under its
ceiling, checked by the data's validation; ``gui-heap-peak`` tightened in
the same retake (16 to about 9.7 MiB, with its noise check and a recorded
red); ``cancel-comet`` not retaken. Any other threshold the procedure
would loosen goes back to tier 1.

**How 5d round 2 is briefed** (``scratch/p16/orch/briefs/u5d-2.txt``, copy
in ``_build/p16-orch/briefs/``): task 4 only, with the five conditions
verbatim. One fresh full run at the starting commit over
``scratch/fixture-ci``; every row PASS or INFO against the present data or
the unit stops. ``propose`` on it; the exact rule figure computed beside
it and the recorded value **rounded down** to one decimal, because
``propose`` rounds to nearest. Baseline rows retaken for
``percolator-fixture``, ``comet-fixture`` and ``gui-heap-peak`` only, each
with a ``retaken`` block in ``cancel-comet``'s form; every other row,
threshold and baseline unchanged, and a table for tier 1 of what
``propose`` gives for each against its present threshold. The
``gui-heap-peak`` noise check with 32 of 64 cores busy (unit 5b's
co-tenant script), raised to clear the loaded slowest by a quarter only
if needed and never to 16 MiB; three quick runs green (the ``pipeline``
control grades it in quick mode); its recorded red by an injection whose
retained heap lies **between** the new threshold and 16 MiB, so the
tightening is shown to bite. No production, ``performance.py`` or harness
change committed. Words: the performance section of ``testing.rst`` only
(the table from the data, a retake paragraph like 5b's, the
``gui-heap-peak`` sentence made true, the fixture directory named in *How
to run it* and *What it does not cover* -- so 5e need not touch those
two), and ``test_fixtures.rst``'s ``performance-data.json`` row. Checks:
the suite's ``--self-test`` and ``--check-doc``, ``docs-build.sh``,
``--only traceability,docs``, ``--only pipeline``, and ``--only
hardening`` alone on a quiet tree.

**Accepted by me: 5d round 2** (``0542f49``), so **unit 5d is accepted**
(*Unit 5d, round 2*). **Next: 5e**, brief drafted at
``scratch/p16/orch/briefs/u5e.txt`` (copy in ``_build/p16-orch/briefs/``),
carrying the placements of *Unit 5c*, *Unit 5d* and *Unit 5d, round 2*:
every reader of ``scratch/fixture`` moved to the fixture directory and the
whole old directory moved aside for the proof; a committed check, red on
planted references; ``verify-test-gates.sh``'s precondition moved and
checked with ``--preflight`` only -- the one ``--only tests`` run is unit
6's and covers it; the words of ``testing.rst``, the seven pages and
``decoys.rst``, the three production comments, the independent counters,
``test_fixtures.rst``'s closing section, and ``cancel-comet``'s stale
"every other row" words. Part A (the move and the proof) before part B
(the words), a commit after each task.

**Accepted by me: 5e** (``37e78e8``, with one repair of mine to its check),
so **unit 5 is accepted** (*Unit 5e*). Tier 1 should read: the
``startup-first-window`` figure (*Unit 5d, round 2*) and the two notes for
it under *Unit 5e*.

**STOPPED at a unit boundary** (2026-11-28 19:40), my own context being
long after two units: nothing running, nothing uncommitted, no injection in
place, ``scratch/fixture`` back in place, nothing pushed. **A successor's
first job: unit 6** (``D-016`` B, ``D-017`` A), brief brought up to date at
``scratch/p16/orch/briefs/u6.txt`` (copy in ``_build/p16-orch/briefs/``;
the 2026-11-12 draft kept as ``u6.2026-11-12.txt``): read it against unit
6's row and this log's *Unit 5e* first. Its one ``--only tests`` run also
proves 5e's preflight change. Then 7 (which takes tier 1's not-adopted
wording, ``verify-test-gates.sh``'s preflight over Phase 00's outputs, the
runner tools for the feasibility script, the ``tests`` control red without
``fixtures/``, and the stub exemption of the ``proteome`` check), 8 to 16.

**The fifth orchestrator** was dispatched by tier 1 on 2026-11-27 at
``c212a63`` (the brief, *Tier 1's answers -- 2026-11-27, for the fifth
orchestrator*). What I found, checked myself: ``git status`` clean on
``main`` at ``c212a63``; no Maven, Java, ``build.sh``, ``verify-all`` or
``dev-verify`` process; no ``INJECTION-IN-PROGRESS.txt`` under ``_build/``;
``scratch/scientific-path/`` present, ``scratch/scientific-path.whole-proteome/``
not yet made; load average 0.2 on 64 cores. ``unit-standing.txt`` still
holds the brief's *Build economy* section verbatim (compared by program).

**Tier 1's rulings for me, and where each lands:**

* ``D-009`` -- **unit 14**, the licence audit (as already placed).
* The not-adopted list's comment and ``manifest_verify.py``'s docstring
  ("Empty is the correct state") reworded to what is committed, words only
  -- **the first unit that touches** ``scripts/ci/``, **unit 16 at the
  latest**. 5c's brief tells its agent to report before touching
  ``scripts/ci/``; I record here which unit takes it when it lands.
* The placeholder-reason list stays as it is.
* ``provenanceui`` control 4a widened to match ``failedRun``'s words in
  both orders, shown red under an injection in each order on two cores and
  green restored -- **unit 16**, unless an earlier unit touches that
  control.
* Test time, about 80 s so far, accepted; reported per unit.

**5c's brief** (``scratch/p16/orch/briefs/u5c.txt``, copy in
``_build/p16-orch/briefs/``) brought up to date on dispatch: 4g accepted,
the ``pipeline`` control green, specification revision 24, the two
placements above.

**Accepted by me:** **5c** (``da3022c``, two rounds; see *Unit 5c*). The
old whole-proteome outputs are removed.

**5d PARTIAL** (2026-11-28): tasks 1, 2, 3, 5, 6 accepted at ``7153130``
(the one fixture ``scratch/fixture-ci`` from ``scripts/fixtures/fetch-fixture.sh``,
digest ``1d530d5b...``; the four pair goldens retaken with review records;
the tiers and suites read it). **Task 4, the performance baseline, is with
tier 1**: the recorded rule would loosen ``percolator-fixture`` from 4.5 s
to 5.0 s (*Blockers escalated*, the fifth orchestrator). Nothing of it is
committed and nothing is red.

**STOPPED** (2026-11-28 03:00), on that question, at a unit boundary:
nothing running, nothing uncommitted, no injection in place, nothing
pushed. **A successor's first job**: on tier 1's ruling, dispatch 5d
round 2 (task 4 only, by the ruling; then ``--only hardening`` alone and
the performance suite's own checks) and sign it off; then 5e (its brief
must carry the placements in *Unit 5c* and *Unit 5d*), 6, 7 (which takes
tier 1's not-adopted wording as the first unit touching ``scripts/ci/``)
to 16.

The fourth orchestrator's checkpoint, kept as history:


**The fourth orchestrator** was dispatched by tier 1 on 2026-11-27 at
``ee5d3cc`` (the brief, *Tier 1's answers -- 2026-11-27*). What I found,
checked myself: ``git status`` clean on ``main`` at ``ee5d3cc``; no Maven,
Java, ``build.sh``, ``verify-all`` or ``dev-verify`` process; no
``INJECTION-IN-PROGRESS.txt`` under ``_build/``; the only ``phase16/``
branch on ``origin`` is ``phase16/raw-trial-1`` (``25abc52``). Tier 1's
answers of 2026-11-27 are recorded under *Blockers escalated*. **The
owner answered all three open questions the same day** (the FASTA's path
stays and unit 12 documents it; Percolator 4.00 not adopted, unit 4g;
``D-009`` decided, unit 14); see the end of *Blockers escalated*.

**Accepted:** units 1, 2, 3, 3b, 4, 4c, 4d (``ba19ddf``), 5a (``6d1b2b5``),
4e (``d4a8053``), 5b (``23d858b``), **4f** (``5166549``), **4g**
(``3c67704``).

**STOPPED at a unit boundary** (2026-11-27 18:40): the fourth
orchestrator's own context ran short. Nothing running, nothing uncommitted,
no injection in place.

**Not started, in order:** 5c (brief brought up to date on 2026-11-27,
``_build/p16-orch/briefs/u5c.txt``; the 2026-11-13 draft kept beside it as
``u5c.2026-11-13.txt``), 5d, 5e, 6, 7, 8 to 16. Tier 1 ruled 5c's open point in advance: if the
feasibility script meets Comet's repeated row at five results, the script
applies ``R-CMT-06``'s drop (revision 23's key) before Percolator and
records the rows dropped, as a recorded change of the script; its results
setting does not change. The 5c brief says so (amended 2026-11-27; a copy
is also at ``scratch/p16/orch/briefs/u5c.txt``).

**Pushed by this phase:** one branch, ``phase16/raw-trial-1``, by the first
orchestrator. Nothing since. No runner run is in flight.

**If you are a fresh session:** check ``git status`` and every
``INJECTION-IN-PROGRESS.txt`` under ``_build/`` first; then dispatch **5c**
from ``scratch/p16/orch/briefs/u5c.txt`` (one fresh agent; read the brief
against 5c's row, P16-8 and tier 1's ruling on the script first), sign it
off as its brief says, and remove ``scratch/scientific-path.whole-proteome/``
only after acceptance; then 5d, 5e, 6 to 16. The ``pipeline`` control is
green since 4g and is counted again.

How the remaining units are briefed (what the briefs hold beyond the rows)
--------------------------------------------------------------------------

Every unit agent is given ``scratch/p16/orch/unit-standing.txt`` and one
brief. Those files are on disk, not in git; if they are gone, this is their
substance.

*The standing text:* tier 1's *Build economy* section verbatim; one agent,
one unit, no sub-agents; scratch under ``scratch/p16/u<N>/``, logs under
``_build/p16u<N>/``, nothing written under ``scratch/`` while a gate run is
live; long commands detached with an exit file and never a turn ended while
one runs; never ``-rf`` on a reactor; the end-to-end classes are opt-in, so
a change to the interface, the engine or what a run writes is checked with
``--only e2e`` and every section harness whatever the scripts name; a fix
ships with a test seen red on the old production code, restored with
``sha256sum -c``; no golden, pinned digest or count moves unless the brief
names it; nothing weakened, skipped, retried or quarantined; no push;
explicit pathspecs and the two trailer lines; a clean tree at the report.
**Added 2026-11-14 (tier 1's instruction):** before altering a
tracked file for an injection an agent writes
``_build/p16u<N>/INJECTION-IN-PROGRESS.txt`` (file, SHA-256 of the original,
one line on the change) and deletes it once the file is restored and
verified; and it commits at every milestone so a restart costs minutes.

*Lessons that go into every brief from here:* harness controls anchor on
exact production lines, so a refactor that strands one is repaired in the
agent's own code where possible (unit 4c) and never by lowering a floor; a
timing-graded red is reproduced before it is believed or dismissed; the
host's load is stated with every timing.

*5b (the cancel tests):* drafted, ``scratch/p16/orch/briefs/u5b.txt``;
brought up to date by the third orchestrator on 2026-11-27 (after 4d, 5a
and 4e: the cancelled searches may use the whole committed FASTA or 5a's
cut, whichever the measured window needs; the two harnesses' requirement of
the proteome, kept for these runs, goes with ``proteome()``). Beyond
the split's row: the window is measured from the moment the test's trigger
is observable to Comet's own exit when not cancelled, five runs or more per
candidate, unconfined and under ``taskset -c 0-1``; each test must fail,
not pass, if Comet had already finished when the cancel arrived; each moved
test green ten times running and five times on two cores; ``proteome()``
itself goes when its last user does; the ``hardening`` control that injects
"no polite stop" must still go red.

*5c (Phase 00's outputs):* drafted, ``_build/p16-orch/briefs/u5c.txt``.
Beyond the row: the old outputs are renamed once to
``scratch/scientific-path.whole-proteome/`` and kept until the unit is
accepted; the script changes only as far as its input requires and each
change is listed; one table of every count with the product reader's figure
and an independent count; the tests that do not run without the directory
are found by running the modules with it moved aside; ``--only tests`` is
not run again here unless a value it quotes moved.

*5d (the fixture, goldens, baseline):* not drafted. Beyond the row:
``docs/developer/test_fixtures.rst`` still says ``D-020`` is put to tier 1
and is corrected here (the owner accepted the warning, option A); the
``gui-heap-peak`` threshold's rationale still cites the creep unit 3 fixed
and is retaken with the baseline; the review record of each new golden
explains every difference from the old one.

*5e (the words and the proof):* not drafted. Beyond the row:
``testing.rst`` states the ``D-020`` warning plainly; the dated 2026-11-06
digests in its prose are of the earlier compared form (unit 3b's note).

*6 (D-016 B, D-017 A):* drafted, ``scratch/p16/orch/briefs/u6.txt``. Beyond
the row: the class list (every command builder and every stage-invalidation
class under ``org.cometgui.workflow``, with near misses and why) is checked
against ``R-TEST-02`` and not narrowed to make the cost come out; the PIT
wall clock is measured before any POM is committed, on this host and as a
2- or 4-core runner would see it, and above about fifteen minutes nothing
of ``D-016`` is committed; every undetected mutant in the new packages is
audited by name into ``testing.rst``; ``/tmp/cometgui-*-probe-*`` is counted
before and after the PIT run; a step that throws an ``Error`` was seen once
to leave the engine waiting until ``await`` timed out (unit 3b) and is
looked at here; the one ``--only tests`` run, detached.

*7 to 16:* as their rows state, with these additions found so far -- unit 9
examines the two bare ``ATOMIC_MOVE`` writes (``ToolCache.writeMarker``,
``LimelightConverter``) and unit 4's replace-on-write on the Windows and
macOS runners; unit 12 corrects ``PreRunChecks``' "Comet runs in the run
directory", states the ``D-020`` warning for users, and what bounds a
run's paths now that ``-N`` is bare; unit 13 rewords ``CONTRIBUTING.rst``
(the single-page check, *Before you report a unit done*); unit 15's
keyboard checklist names the focus that rests on a row's state label with
no ring after an install (unit 4c) and audits controls disabled while
focused; unit 16 fixes ``dev-verify.sh`` (a changed gate script mapped to
``verify-shell-gates.sh``; its closing text under ``--verify``) with a test
of the mapping, and ``testing.rst``'s "Limelight enabled".

*For tier 1, so far:* ``STATUS.rst``'s Phase 15 residue line on
``KeyboardOnlyNavigationUiTest`` was a prediction, not what happens; the
Limelight XML's ``conversion_program arguments`` carries absolute paths; the
specification has no ``R-INS`` rule though documents cite one; the
determinism grader's tie key was repaired (P16-10, ``0b18c18``). **From
unit 4d:** the label is part of the repeat key, which ``R-CMT-06``'s words
do not name; a non-Comet ``SpecId`` is never a repeat; the determinism data
gained the artefact ``comet-pepxml-for-converter`` (``244a984``,
``ba19ddf``); the pepXML copies are recorded in ``events.log`` and not in
``provenance.json``'s file list; the over-filtering margin is now 91 PSMs
(was 93), no floor moved. **From unit 4e:** the FASTA's absolute path
stays in ``conversion_program arguments`` (``-f``) and, whatever ``-f``
holds, in the ``comet.params`` the converter embeds in the uploaded file;
the measured options are in *Unit 4e*. **From unit 5b:** upstream
Percolator published ``rel-4-00`` and ``rel-4-00-01`` (2026-11-19, -20), not
in ``manifests/tools.json``, so the ``pipeline`` control's manifest
verification is red until they are adopted or recorded as not adopted --
a choice about what the product offers; the cancel tests grew by 1 s
(the ruling's settings cost one GUI entry); ``cancel-comet``'s threshold
tightened 500 to 130 ms by the recorded procedure. **The phase's test time
so far:** about +45 s (4d), +8 s (5a), +24 s (4e), +1 s (5b) on a reactor
of about 52 minutes.

*Placements for units 8 to 16, compiled in one place by the ninth
orchestrator (2026-11-29)* from the rows, the "Carried", "Placed" and
"For unit N" notes of the sign-offs below, and tier 1's rulings. Each
unit's brief carries its line; nothing here is new work.

* **8** -- the row only (UTF-8 locale and ``--enable-native-access`` in
  every platform's launcher, proved on Linux with a non-ASCII path through
  the installed launcher, never by ``-Dsun.jnu.encoding``; the three
  release scripts real; the SBOM).
* **9** -- the row; P16-5 (signing, notarisation, publishing: what each
  does instead, never exit 0 having done nothing); the two bare
  ``ATOMIC_MOVE`` writes (``ToolCache.writeMarker``,
  ``LimelightConverter``) and unit 4's replace-on-write, examined on the
  Windows and macOS runners; 4e's platform separator and a relative name
  across Windows drives (with 10).
* **10** -- the row; 4e's Windows/macOS path cases (with 9).
* **11** -- the row; if the Windows RAW job becomes real here, its stub's
  owner line goes with it (else unit 16's tightening).
* **12** -- the row; the FASTA's absolute path in the Limelight upload,
  stated plainly (the owner's O1); repeated PSM rows dropped, why, where
  recorded (4d); no figure from 5a's cut cited as how well CometGUI
  identifies; the ``D-020`` warning for users; ``PreRunChecks``' "Comet
  runs in the run directory" (it runs in ``outputs/comet``); what bounds a
  run's paths now that ``-N`` is bare (only ``-P`` meets Comet's 511-byte
  limit); ``docs/percolator.rst`` calling 3.09 "the newest" (the newest
  offered; 4.00 and 4.00.01 exist upstream and are not offered);
  ``docs/limelight.rst`` on what the uploaded file carries; per platform,
  which Percolator versions are managed, which write XML, where Limelight
  works out of the box; ``D-016``'s deferral in ``testing.rst``'s mutation
  section only if the unit touches that section (else 16).
* **13** -- the row; ``CONTRIBUTING.rst``'s single-page documentation check
  (refuses pages outside ``docs/feasibility``) and *Before you report a
  unit done* (reworded to what a unit runs, and who runs the full build
  and when).
* **14** -- the row; ``D-009``: every source header, every check holding
  the old wording changed to the new (never loosened to accept either),
  every other place naming the holder; CasanovoGUI's notices kept.
* **15** -- the row; the keyboard checklist names the focus left on a Tool
  Manager row's state label with no ring after an install (4c), and
  audits controls disabled while focused (``NoManagedBuildView``'s
  Register button); never judged by an agent.
* **16** -- the row; ``provenanceui`` control 4a matching ``failedRun`` in
  both orders, red under an injection in each order on two cores;
  ``performance.py``'s self-test ceiling case naming ``percolator-fixture``
  and the table caption naming retaken rows; the ``pipeline`` link check's
  run time (the environment's credential, never printed; behaviour
  unchanged without one; red on a planted dead link); the stub census
  refusing "D-006" as a reason; the Windows RAW stub's owner and phase (if
  11 did not); a fast test for ``SearchSteps$BuildIndex.verifyReusable``
  (wrong checksum, wrong size; each red on an injection); the traceability
  entry for ``StepErrorTest``; one sentence on the matrix's fixed four
  Comet threads; ``dev-verify.sh``'s wrong-gate mapping for a changed gate
  script and its closing text under ``--verify``, with a test;
  ``testing.rst``'s "Limelight enabled"; ``D-016``'s deferral paragraph
  (if 12 did not); ``PerformanceFixture.java``'s javadoc "may be the whole
  proteome" (a test comment).

Design decisions (orchestrator's, recorded before dispatch)
===========================================================

P16-1 -- how a pushed branch runs a workflow
   A branch ``phase16/<purpose>-<n>`` is made by the orchestrator in a
   ``git worktree`` under ``scratch/p16-push/``, never in the working tree
   the units build in. Its tip is a commit of ``main``'s line plus **one**
   commit, never merged, that adds a ``push`` trigger naming that branch to
   the workflow under test (and, for a trial, the trial's own workflow file).
   The trigger commit's whole diff is recorded here beside each run. ``main``'s
   triggers do not change, so nothing this phase pushes makes ``main`` start
   running workflows on every push. Each branch stays on ``origin``; none is
   deleted or force-pushed. Evidence from such a run is evidence about the
   commit under the trigger commit, and is recorded with both hashes.
P16-2 -- the RAW trial is bare tools, and comes first
   Unit 1 runs Comet for Windows and Percolator directly on a Windows runner,
   with no CometGUI code, because the question is whether Comet opens the
   file at all. Its script is committed under ``scripts/spikes/``; the
   workflow that calls it exists only on the pushed branch. The product-level
   smoke test (unit 11) is built only if the trial reads the file.
P16-3 -- the order
   The RAW trial first (the brief). Then the trimmed FASTA, which touches no
   product code. Then Phase 15's residue, **before** the goldens are
   regenerated, so they are regenerated once over the product as it will
   ship. Then the single fixture and its goldens; then ``D-016`` and
   ``D-017`` with the one ``--only tests`` run, which then also covers the
   residue's changes to gated code. Then CI wiring, packaging and the
   runners, which test the product as it then stands. Documentation, the
   licence audit, the UX preparation and traceability come last because they
   describe what the earlier units produced.
P16-4 -- the fixture's floors
   Proposed by unit 2 from its own measurements, recorded here at its
   sign-off, confirmed by tier 1 (the brief). A floor is a count the check
   must reach; it is never set from a run that was already failing.
P16-5 -- steps with no infrastructure
   Signing, notarisation and publishing have none, and the brief forbids
   creating a release. No such step may exit 0 having done nothing. What
   each does instead is decided at unit 9 and recorded there for tier 1.
P16-6 -- serial, and one scratch directory per agent
   Units run one at a time. Each agent works under ``scratch/p16/u<N>/`` and
   the orchestrator under ``scratch/p16/orch/``. A remote runner job in
   flight is not an agent in the tree; the orchestrator may wait on one while
   the next unit runs, and records it.

P16-7 -- where committed fixture data lives
   Under ``fixtures/<name>/`` at the repository root: the FASTA, a plain-text
   attribution file beside it naming UniProt, CC BY 4.0, the proteome
   identifier and the release, and nothing else. Spectrum files are never
   there. Each is also entered in ``docs/citations.rst`` and the licence
   audit. A fetch script assembles a working fixture directory (fetched
   spectra plus a copy of the committed FASTA) outside ``fixtures/``.
   *Amended before unit 2 was dispatched:* a trimmed FASTA also has the list
   of accessions it was made from beside it, because the phase document
   requires that list to be committed and it is what pins the file's digest.

``D-020`` decided, and the order (2026-11-12)
---------------------------------------------

Tier 1's message, received while unit 3 ran: the owner decided ``D-020``,
option A -- *"re: D-020: yes, it is acceptable."* I checked the record
before acting on it: tier 1's commit ``f369f6e`` changes only
``DECISIONS.rst``, ``STATUS.rst``, the phase document and
``phases/index.rst``, and ``D-020`` reads DECIDED. No ``D-`` item is open.

* The order is P16-3's again: 3, 4, 3b, 5a to 5e, 6, 7, then 8 to 16. The
  detour in the brief's resume section applied only while ``D-020`` was
  open.
* The committed FASTA and its floors stand. The acceptance check prints
  Percolator's warning wherever Percolator gives it and does not grade it.
* **A documentation duty comes with the decision:** the pages that describe
  the fixture say plainly that its one-result-per-spectrum runs carry the
  warning, why, and that the owner accepted it under ``D-020``.
  ``docs/developer/test_fixtures.rst`` (which still says the question is put
  to tier 1) is corrected in **unit 5d**, the unit that next touches it;
  ``docs/developer/testing.rst`` in **unit 5e**; the user-facing statement
  in **unit 12**.

P16-9 -- PSM identifiers are their own unit, and the determinism tolerance gets stricter
   Unit 3's item B was stopped at its hard stop and is dispatched as **unit
   3b**, after unit 4 and before 5a, so that the goldens are regenerated
   once over the product as it will ship (P16-3's reason). The fix removes
   the run directory from every identifier, so the seven tolerated fields
   "the run's own directory" in ``scripts/matrix/determinism-data.json``
   stop being true. They are **removed**, with the same rows of the table in
   ``testing.rst``: the tolerance gets stricter, which is the allowed
   direction. Nothing is added to it. No golden moves (identifier digests
   are taken without the directory); if one would, the unit stops.

P16-10 -- the determinism grader's tie key is repaired, not worked around
   Decided at unit 3b's sign-off, on reading the diff. With bare
   identifiers ``determinism.py`` could, for the first time, read a scan out
   of an identifier, and for a ``<peptide>`` it read the wrong one. The key
   now takes a peptide's scan from the PSM among its own that carries its
   score and mass. Two rows of different scans are no longer a tie, which is
   stricter than what was graded and is the rule ``testing.rst`` states.
   Nothing was added to the tolerance. Tier 1 should read it: it touches a
   check signed off in Phase 15.

The split of unit 5 (recorded 2026-11-12, before any part is dispatched)
------------------------------------------------------------------------

Decision **P16-8**. Unit 5 is five units, 5a to 5e, each with its own fresh
agent and its own sign-off, serial. (Drafted while ``D-020`` was open; the
owner decided it before any part was dispatched.) The split follows the inventory in
``docs/developer/test_fixtures.rst`` (*What the change of FASTA touches*) and
is bounded by the four rulings in the brief's resume section. Each part
measures the test time it adds or removes, module by module, against the
same tests at its starting commit; the build must not grow.

.. list-table::
   :header-rows: 1
   :widths: 6 50 44

   * - Part
     - What it moves
     - Acceptance, beyond the standing rules
   * - 5a
     - **The seams, and the tests that search the proteome's first 1,000
       records.** ``RealSearch``, ``RealCometSearch``, ``RealComet``,
       ``CometIndexRealBinaryTest``, ``CometAdapterRealBinaryTest``,
       ``LimelightFixtures``' FASTA, the validation corpus
       (``corpus.json``, ``ValidationCorpusRealBinaryTest``,
       ``MigratedFileRealBinaryTest``), the committed index headers under
       ``fixtures/comet-index`` with ``IndexHeaders`` and
       ``IndexDescriptions``, and every test behind ``subset()``. The gate
       harnesses that name the three fixture files for these tests
       (``param``, ``percolator``, ``provenanceui``, ``workflow``).
     - The input is the committed FASTA, read from ``fixtures/``; whether a
       test searches all 3,698 records or a cut is decided by measured test
       time and recorded. Index headers and every pinned count are taken
       again **from the real binaries** (both Comet releases), never typed
       to match; the 42 validation verdicts are run again. Nothing behind
       ``subset()`` reads ``UP000005640_9606.fasta`` afterwards.
   * - 5b
     - **The tests that cancel a search.** ``RealCancellationTest``,
       ``RealCancelUiTest``, ``ProvenanceSectionUiTest``,
       ``RealProvenanceGateTest``'s cancelled run, and the ``cancel-comet``
       performance measurement.
     - A search that lasts long enough from the same spectra and the
       committed FASTA, **by search settings**; never a sleep, a stand-in
       binary or the whole proteome. The window is measured at 2 cores
       (``taskset -c 0-1``) and at this host's count, several times, and
       recorded; **if no settings hold a window on two cores, the part stops
       and the timings go to tier 1.** Each test is shown red with
       cancellation broken in production code. The ``cancel-comet``
       threshold is taken again by the recorded procedure
       (``testing.rst``), not edited.
   * - 5c
     - **Phase 00's search outputs.** ``scripts/feasibility/run_scientific_path.sh``
       run once against the committed FASTA; the digests and counts in
       ``K562Run``, both ``LimelightFixtures``, ``PdvMzTabsFidelityTest``,
       ``RealK562``/``RealK562Test``, ``ResultsFixtures``, ``K562Outputs``,
       ``ProjectLimelightUploadPortTest``, ``PROVENANCE.txt`` and
       ``WEIGHTS-SUMMARY.txt`` taken from the new files; the gate harnesses
       ``pdv``, ``limelight``, ``results`` and ``tests`` where they quote
       them.
     - Recorded as a change of input. Every pinned count is checked against
       the product's own readers **and** an independent count, as the
       present ones were. **The tests that do not run on a runner because
       these outputs are not there are listed by count and by name**, in
       ``test_fixtures.rst``; nothing hides that. The old outputs are kept
       aside until the part is accepted, then removed, so nothing can still
       be reading them.
   * - 5d
     - **One fixture, its fetch, and what is graded against it.** One fetch
       script (spectra by checksum from the pinned commit, CRLF defence,
       the committed FASTA copied beside them); the Tier A and Tier B
       applications and ``verify-e2e-gates.sh``; the four pair goldens
       regenerated once, each with its review record; ``matrix-data.json``'s
       advisories checked; the performance baseline and the
       ``percolator-fixture`` threshold by the recorded procedure; the
       matrix and determinism suites' refusal messages.
     - ``fixture-fasta.sh describe`` and the acceptance check (with its
       self-test) green on the directory the fetch script makes. Matrix,
       determinism and the end-to-end tiers green on it. A golden is
       regenerated because its input changed and for no other reason; each
       difference from the old golden is explained in its review record.
       Percolator's warning is printed wherever Percolator gives it,
       whatever ``D-020``'s answer.
   * - 5e
     - **The words, and the proof that nothing is left.** ``testing.rst``,
       the seven developer pages and ``docs/decoys.rst`` that quote the old
       fixture; ``traceability-map.toml``'s commands; and a committed check
       that no test, script, gate or job reads the whole proteome, a file
       cut from it or an output of a search against it.
     - The check is red on a planted reference and green on the tree, and
       its one allowed exception is ``fixture-fasta.sh verify --source``.
       ``scratch/fixture/UP000005640_9606.fasta`` is moved aside and the
       affected modules' ``verify`` and the affected ``--only`` gates still
       pass.

**Order:** 5a, 5b, 5c, 5d, 5e. 5a first because every later part reads
through its seams; 5d after 5c so that the goldens are regenerated once, over
tests that already stand on the committed FASTA; 5e last because it proves
the other four.

Work units
==========

.. list-table::
   :header-rows: 1
   :widths: 5 45 20 30

   * - #
     - Unit and acceptance conditions
     - Rules and gate items
     - Sign-off
   * - 1
     - **RAW trial on a Windows runner.** Comet for Windows with its Thermo
       companions reads ``ph050213_18.raw`` directly (fetched by checksum from
       PRIDE), against the WH8102 proteome with ``D-019``'s seven values;
       Percolator 3.07.1 trains; PSMs and peptides at q < 0.01 printed and
       compared with 906 / 787. Fallback ``ph280213_36.raw`` only if the
       first cannot be read. No ThermoRawFileParser. A failed read is red.
     - Gate 9 step 1; ``AC-TST-11``; ``D-019``
     - **Accepted 2026-11-12.** Both Comet releases read the file on a
       Windows runner; see *Unit 1* below.
   * - 2
     - **The trimmed FASTA.** The list of what the change touches; the source
       FASTA by checksum with its UniProt release; a committed selection
       script and accession list; identified proteins plus a background
       chosen by a recorded deterministic rule and sized by measurement; the
       FASTA committed with UniProt's attribution; an acceptance check
       through the product's workflow for every offered Comet/Percolator
       pair, with proposed floors, **red on an identified-proteins-only
       FASTA**.
     - Gate 8; *The CI fixture* steps 1-6; ``D-006``, ``D-018``
     - **Accepted 2026-11-12** after one fix round; see *Unit 2* below. The
       floors are a proposal for tier 1.
   * - 3
     - **Residue A, results and workflow.** The merged-PIN row count checked
       by the product; PSM identifiers without the absolute run path; the
       Results run chooser not opening every run it passes; the retained
       heap per opened run traced and fixed or recorded with its cause;
       ``KeyboardOnlyNavigationUiTest`` isolated from an installed Comet.
       Each with a test that proves the value and is red on the old code.
     - Brief obligation 12; ``status-p15-signed``
     - **Accepted 2026-11-12** at ``8446134``: four of five items; the PSM
       identifiers are carried to unit 3b. See *Unit 3* below.
   * - 3b
     - **PSM identifiers without the absolute run path** (unit 3's item B,
       P16-9). No path in a PIN's SpecId, a Percolator PSMId or an export,
       for runs made from now on; runs made before still open and work;
       every consumer proved on real binaries; the determinism tolerance's
       seven "run's own directory" fields removed; the matrix green against
       the unchanged goldens.
     - Brief obligation 12; ``R-CMT-03``, ``R-CMT-04``, ``R-PROC-04``
     - **Accepted 2026-11-13** at ``0b18c18``. See *Unit 3b* below.
   * - 4c
     - **An Install that is pressed and never starts.** One ``e2e`` run in
       five was red in ``NetworkUnavailableUiTest.theNetworkBack`` (found at
       unit 3b's sign-off). Reproduced on purpose; the mechanism named;
       fixed at its cause -- the product if a user's press can be lost, the
       test's wait if not; never a retry, a longer bound or a quarantine;
       the class green 30 times running and 15 times on two cores.
     - Gate 7; the flakiness policy; ``R-TOOL-04``
     - **Accepted 2026-11-13** at ``60970a1``. See *Unit 4c* below.
   * - 4d
     - **Drop repeated PSM rows at the PIN merge** (added 2026-11-26 by
       tier 1; the owner's ruling on E5). Tier 1's conditions, copied:
       (1) the existing PIN merge implements revision 22's ``R-CMT-06``: a
       row is dropped when an earlier row has the same spectrum file, scan,
       charge and modified peptide (sequence with every modification and
       its position; flanking residues ignored); the first is kept; no
       second merge. (2) Kept, and shown kept by tests: the same sequence
       with the modification elsewhere; the same modified peptide at
       another charge, at another scan or in another file; a decoy row.
       (3) The merge's provenance event records the count dropped and, for
       each, the file, scan, charge and peptide; the run's log says it in
       plain words; a run that drops nothing records zero. (4) Comet's
       per-file PIN and pepXML files byte-identical before and after the
       stage (a test compares hashes); the derived pepXML copy inside the
       run directory (``R-CMT-08``), its location in provenance, given to
       the Limelight conversion; a test shows the Limelight XML's Comet
       scores for scan 11483 of ``K562_3`` are the kept row's (XCorr 0.248),
       not the dropped row's (0.239). (5) A real-binary test searches 5a's
       cut (``c12a0261...088e``) with Comet's default of five results,
       converts, succeeds, and asserts exactly which rows were dropped: on
       that cut, from both Comet releases, ``K562_3`` scan 11483, charge 2,
       the rank-3 row ``GGHM[15.9949]DDGGYSMNFNMSSSR``. (6) Removing the
       drop -- an injection -- turns these tests red, the real-binary
       conversion included. (7) The workaround goes: the end-to-end scenario
       returns to Comet's default and ``e2e`` is run once on it;
       ``test_fixtures.rst``'s "Second finding" and its ``top1`` paragraph
       corrected (the cause is Comet; the product now drops the row); the
       user documentation's statement is unit 12's. (8) A pinned count that
       changes because rows are gone is retaken, old and new value and
       reason recorded; nothing loosened, no assertion made a range.
       (9) ``D-017``: the workflow module held to 90/85. (10) The same
       modified peptide at two charges for one scan is not handled; met,
       it stops the unit.
     - ``R-CMT-06`` (rev. 22), ``R-CMT-08``; ``D-017``; P16-12
     - **Accepted 2026-11-26** at ``ba19ddf``. See *Unit 4d* below; two
       choices for tier 1 (the label in the key; a non-Comet ``SpecId``).
   * - 4e
     - **The Limelight XML's** ``conversion_program arguments`` **hold
       absolute paths** (found at unit 3, in no residue list; placed here
       by P16-11). What the converter records for each file it is given,
       for a new run; what a run directory's absolute path in it exposes;
       fixed for the files inside the run directory, and for the FASTA as
       the unit's measured options allow, with a test that reads the XML;
       a run made before still converts. Signed off with ``limelight`` and
       ``e2e``.
     - Tier 1's ruling of 2026-11-26 (placement)
     - **Accepted 2026-11-27** at ``d4a8053`` for the files inside the run
       directory; the FASTA left absolute, its options for tier 1. See
       *Unit 4e* below.
   * - 4f
     - **A failed run's record on two cores** (found at unit 5b; P16-13).
       ``RealProvenanceGateTest$FailedAndCancelled.failedRun`` is red under
       ``taskset -c 0-1`` (and at ``2f96cc8``): with four threads on two
       cores the two Comet invocations run one after the other, ``k562_3``
       completes, the damaged file fails, and the record marks ``k562_3``'s
       completed outputs partial. Reproduced on purpose; the rule read
       (``R-PROC-03``, ``R-PROV`` on a failed stage's outputs); fixed at its
       cause -- the product if the record is wrong, the test if its rule is
       -- with a test red on the old code; never a retry or a confinement
       taken away; the class green 10 times unconfined and 5 times on two
       cores. **If the requirement does not say which, the unit stops and it
       goes to tier 1.**
     - ``R-PROC-03``, ``R-PROV-*``; the flakiness policy; runners have 2 to
       4 cores
     - **Accepted 2026-11-27** at ``5166549``, after tier 1's ruling
       (option A, specification revision 24's ``R-PROV-01``); round 1
       stopped under its stop rule. See *Unit 4f* below. (The row's
       ``R-PROC-03`` should read ``R-PROV-01``, ``R-CMT-05``.)
   * - 4g
     - **Percolator 4.00 and 4.00.01 recorded as not adopted** (the owner's
       answer of 2026-11-27, the brief, *The owner's answers*; placed here
       by the fourth orchestrator as a unit of its own, because the
       ``pipeline`` control is red on it in every sign-off until it is
       done and no earlier unit touches the manifest). Both releases in
       ``manifests/tools.json``'s not-adopted list through the mechanism
       the ``manifest`` control already honours, with the true, specific
       reason and the date the brief gives; ``pipeline`` shown green on it
       and its refusal of a placeholder reason still red.
     - ``R-TEST-08``; the owner's answer of 2026-11-27
     - **Accepted 2026-11-27** at ``3c67704``. See *Unit 4g* below.
   * - 4
     - **Residue B, install and tools.** The probe's message for a non-zero
       exit carries the status; a failed install's reason survives a restart;
       ``CometCapabilityProbe`` leaves no workspace behind;
       ``SecretToolCredentialStore`` cancels ``secret-tool`` when interrupted;
       ``ZipArchiveReader`` reports an extra-field length past the directory
       as its checked failure. Each with a test red on the old code. **Added
       at the resume:** the manifest's Windows row for Comet 2026.02.2
       (``requiredHostLibraries`` from the binary's import table, with a
       test). **Carried from unit 3:** the two GUI tests that still launch
       through ``main``; the Provenance section's run selector; the
       chooser's untested abandon cases.
     - Brief obligation 12; ``status-p15-signed``
     - **Accepted 2026-11-13** at ``a502515``, after a second round. See
       *Unit 4* below.
   * - 5
     - **One fixture.** Local testing and CI read the K562 pair with the
       committed trimmed FASTA; one fetch script (checksum, CRLF defence);
       every golden regenerated once with its review record; the performance
       baseline and every test that pinned a count from the old fixture
       moved; the matrix, determinism and end-to-end tiers green on it.
     - Gate 8; step 7; ``R-TEST-07``
     - **Split into 5a to 5e** (P16-8, *The split of unit 5*). **5a:
       PARTIAL, 2026-11-14** -- the tools and params-comet half landed and
       is signed off at ``581a659``; the workflow and application half is
       not dispatched (*Unit 5a* below). 5b to 5e not started. Paused by
       the owner here; resumed 2026-11-26. **5a accepted 2026-11-27** at
       ``6d1b2b5``: the second half (workflow and application) on 5a's cut
       at five results per spectrum, after 4d; see *Unit 5a, second half*
       below. **5b accepted 2026-11-27** at ``23d858b`` (*Unit 5b* below).
       **5c accepted 2026-11-27** at ``da3022c``, two rounds (*Unit 5c*
       below). **5d PARTIAL, 2026-11-28**: tasks 1-3, 5, 6 accepted at
       ``7153130``; task 4 (the performance baseline) with tier 1 (*Unit
       5d* below). **5d accepted 2026-11-28** at ``0542f49``: round 2, task
       4 by the owner's ruling (*Unit 5d, round 2* below). **5e accepted
       2026-11-28** at ``37e78e8`` (*Unit 5e* below). **Unit 5 is
       accepted.**
   * - 6
     - ``D-016`` **option B and** ``D-017`` **option A.** The added PIT wall
       clock measured before adoption (stop above about fifteen minutes);
       command-builder and stage-invalidation classes targeted and graded per
       package at 80%; workflow and results held to 90/85, the raised gate
       shown red; ``--only tests`` once.
     - ``R-TEST-02``; ``AC-TST-02``, ``AC-TST-03``
     - **PARTIAL 2026-11-28.** ``D-017`` accepted at ``9d0fb50`` (with
       ``03ef29d``); ``D-016`` measured at about 105 minutes added, at its
       hard stop, with tier 1. See *Unit 6* below. **Round 2, 2026-11-29**: the fast
       tests only, about 80 minutes added, every package at or above 80%
       but the cached-index checksum check left uncovered; stopped on
       condition 5, nothing committed, with tier 1. See *Unit 6, round 2*.
   * - 6b
     - **A step that throws an** ``Error`` **hangs the run** (found at
       unit 6; P16-14). ``RunExecution.work`` catches no ``Error``, so the
       step stays RUNNING and the run never ends. An ``Error`` from a
       step's ``validate`` or ``execute`` fails that step and ends the run
       as a failure, recorded as any failure is; a test red on the old
       code; the ``workflow``, ``provenanceui`` and ``e2e`` controls.
     - ``R-PROC-*``, ``R-PROV-01``; found by unit 6
     - **Accepted 2026-11-29** at ``b13f890``. See *Unit 6b* below.
   * - 7
     - **The fixture in CI.** The nightly jobs that named ``D-006`` fetch the
       spectra by checksum on the runner and run against the reviewed
       goldens; serial at four cores or fewer; no job fetches the whole
       proteome; stale ``D-006`` wording corrected. Run on a hosted runner
       from a pushed branch. **Placed here 2026-11-26:** the ``tests``
       control shown red when its sandbox lacks the ``fixtures/`` copy.
     - Gate 8; step 8; ``AC-TST-10``
     - **Split into 7a, 7b, 7c** (P16-15, 2026-11-29). 7a: the ``tests``
       harness's preflight and ``fixtures/`` control, the not-adopted
       words. 7b: the nightly jobs on the fixture, the ``D-006`` words,
       the stub exemption. 7c: the 34 classes on a runner. **7a accepted
       2026-11-29** at ``2d20c8f`` (*Unit 7a*). **7b accepted
       2026-11-29** at ``a4386e3`` (*Unit 7b*). **7c stopped on its stop
       rule 2026-11-29** (documentation commits ``416434b``, ``af1adc3``
       accepted; the 22 classes' pins with tier 1; *Unit 7c*). **7c round 2
       accepted 2026-11-30** at ``25916b3`` (*Unit 7c, round 2*). **Unit 7
       is accepted.**
   * - 7d
     - **The pull-request pipeline provisioned on a runner** (added
       2026-11-30 by tier 1, from run 46330660173). Every gitignored input
       the job's suites and gates read fetched on the runner by pin (or the
       pin added: the importer jar, the extracted 3.09 binary); the 3.09
       wrapper committed; the X11 stack from a named, versioned source; no
       ``--fail-at-end``, skipped module or excluded class; the job timed
       on a 4-core hosted runner against its 90-minute timeout, never
       raised; red on a one-byte wrong pin, then the full job green on a
       ``phase16/`` branch, every suite's outcome read from its log.
     - Gate 7; the brief, *Tier 1's rulings -- 2026-11-30, for the tenth
       orchestrator: unit 7d*
     - **Stopped 2026-11-30** on its stop rule at ``5913560`` (four
       commits, read and checked; not accepted): the provisioning green on
       the runner and ``cometgui-tools`` green there; ``cometgui-install``
       red on a stub with no pinned source and a test tied to this host's
       loader. With tier 1 (*Blockers escalated*, the tenth orchestrator).
       See *Unit 7d -- ... stopped* below. **Round 2** (tier 1's option A,
       P16-17): the job in a Debian 12 container, ``f803484``, ``7b90daf``,
       ``e2fd73e``; on the runner the whole reactor green in the container
       and the one-byte red seen; **stopped 2026-11-30 on condition 5**:
       the job does not fit in 90 minutes, PIT alone does not (*Unit 7d,
       round 2* below; *Blockers escalated*, the eleventh orchestrator).
       **Round 3** (the owner's answer of 2026-11-30, P16-18): ``bd13a85``,
       ``eacb761``, ``2f39d4b`` (R3-T), ``3d7d7a7``; the gate job green on
       the runner in 49-55 min, all nine PIT pieces green, the planted red
       seen; **not accepted**: the last full run showed two flaky
       cometgui-workflow tests and Maven Central 429s (*Unit 7d, round 3*
       below). **Round 4** (tier 1's rulings of 2026-12-01, P16-19):
       ``65ece3f``, ``43e6ecc``, ``5bf72ea``, ``81a2a48``, my repair
       ``3378f85``; run 46590636892 all ten jobs green at the final
       timeouts. **Accepted 2026-12-01; unit 7d is accepted** (*Unit 7d,
       round 4* below).
   * - 8
     - **The launcher and the release scripts.** The packaged launcher starts
       the JVM in a UTF-8 locale on every platform's launcher and with
       ``--enable-native-access``; proved on Linux with a non-ASCII path
       through the installed launcher; ``release-package.sh``,
       ``release-checksums.sh`` and ``release-smoke.sh`` real; the SBOM
       beside the artefacts.
     - Gate 3, 4; ``AC-REL-01``; the phase document's warning
     - **Accepted 2026-12-01** at ``55e7458``, ``1af4e22``, ``fffeed4``
       (*Unit 8* below): Linux only, by design; macOS and Windows are
       units 9 and 10's.
   * - 9
     - **The release workflow on three runners.** Toolchain, packaging,
       checksums, SBOM and the smoke test on Linux, Windows and macOS
       runners; signing and publishing as P16-5 decides. Pushed and read by
       the orchestrator.
     - Gate 3, 4, 7; ``AC-INS-01``
     - **Accepted 2026-12-02** by the fifteenth orchestrator at ``b73e0f2``
       (rounds 1-3: ``98c434e`` .. ``b73e0f2``), with unit 9b; release run
       6 (46796853883) green to Tier B on all three runners. See *Unit 9*
       below.
   * - 9b
     - **GitHub's API rate limit waited out once in** ``manifest-verify``
       (the owner's answer of 2026-12-02): only a spent limit waits; one
       wait per run, at most 60 minutes; red with the status and the
       rate-limit headers otherwise; no credential, no timeout raised.
     - Gate 3, 7; ``R-TEST-08``; brief ``p16b-owner-1202``
     - **Accepted 2026-12-02** at ``e6d6f83`` with the floor repair
       ``2340531``; the wait fired once on the macOS runner in run 6 and
       verified after it. See *Unit 9b* below.
   * - 10
     - **Packaged end-to-end on each runner.** The three release end-to-end
       steps real, on the exact artefact, with the fixture fetched; Linux
       first, then Windows and macOS as far as each goes, the remainder named.
     - Gate 3; ``AC-TST-07``, ``AC-TST-08``
     - **10a accepted 2026-12-02** by the sixteenth orchestrator at
       ``6cad55c`` (Linux real, release run 7); **10b accepted
       2026-12-03** at ``4c53893`` (the Windows guard,
       ``p16b-owner-1202b``; release run 8); **10c PARTIAL 2026-12-03** at
       ``33980e9`` (Windows and macOS Tier B as far as each went in
       release run 12, the remainder named; ``p16b-answers-1203``). Unit
       10 is PARTIAL: ``AC-TST-07`` met on Linux only.
   * - 10d
     - **``D-004``'s Rosetta 2 check** (tier 1, ``p16b-answers-1203b``,
       finding 1): Apple silicon and Rosetta 2 detected by documented cheap
       means before the Percolator stage and at tool readiness; without
       Rosetta the stage does not start and the user is told plainly why
       and how to install it; both answers injected in tests, a test red
       without the check, targeted PIT; the macOS runner shows the present
       path; the absent path stated as not showable on a hosted runner.
     - ``D-004``; gate 3; ``AC-TST-07``
     - **accepted 2026-12-03** at ``d4f44b2`` (rounds 1-2, P16-33, P16-35; release run 13 showed the macOS present path)
   * - 10e
     - **Percolator 3.07.1's XML output not observed on Windows**
       (``p16b-answers-1203b``, finding 2): the cause found from runner
       evidence first; a probe fault fixed with a test red on the old code;
       a binary without XML output brought to tier 1.
     - ``R-TOOL-08``; gate 3; ``AC-TST-07``
     - **accepted 2026-12-04** at ``16a9acb`` (round 1 diagnosis ``42260ef``; owner's option B, round 2 ``ac59790``..``16a9acb``, P16-36; release run 14 showed the repair on Windows); condition 8 measured and **escalated** (Comet's pepXML)
   * - 10f
     - **Comet's pepXML on Windows; '&' in paths** (``p16b-owner-1204``):
       Part A -- on Windows, a non-ASCII character in the project's runs
       folder or a spectrum file's folder refused before the run starts
       and at readiness, plainly, nothing else changed; Part B -- on every
       platform, the characters measured to break a tool's XML that the
       product or converter reads, refused in exactly the paths that tool
       writes, before that stage; tests red without each; targeted PIT;
       release run 15.
     - ``R-CMT-08``; gate 3; ``AC-TST-07``
     - **accepted 2026-12-04** at ``45b3d6b`` (round 1, P16-37; ``a9208e7`` mine, control P's second self-test line; release run 15, 47269064170, showed 5d and 9 green)
   * - 10h
     - **Comet's pepXML repaired on Windows** (``p16b-owner-1204d``, the
       owner's answer of 2026-12-04): only the measured path-bearing
       attributes, only when needed and safe, the code page read at run
       time from the shared source, Comet's original kept, provenance and
       every reader on the copy; 10f's Windows refusal lifted for
       code-page letters; the unavoidable "&" home message reworded;
       proofs as 10e's; one Windows release run (16) in which a search
       from an accented home and spectra folder completes.
     - ``R-CMT-08``; gate 3; ``AC-TST-07``
     - **accepted 2026-12-04** at ``402d568`` (round 1, P16-41; release run 16, 47416184340, showed check 10 3/3 and 5d 6/6); spectrum names stay refused (stop rule) -- for tier 1
   * - 11
     - **The Windows RAW smoke test through the product**, with a reviewed
       golden taken from a runner and the organism's FASTA committed; or the
       job taken out of the nightly and ``AC-TST-11`` recorded not met.
     - Gate 9; ``AC-TST-11``
     - rounds 1-2 done (``2280ea9``..``e5c4e39``); runner runs 47290809388, 47292791191 (green), 47292794543 (planted red); **local sign-off pending**
   * - 12
     - **The user documentation tree**, complete, with platform support and
       troubleshooting stating per platform which Percolator versions are
       managed, which write XML, and where Limelight works out of the box.
       **From 4d (tier 1):** it says plainly that CometGUI drops a PSM row
       Comet repeats, why, and where the run records it; no figure from 5a's
       cut is cited as how well CometGUI identifies.
     - ``R-DOC-06``; gate 1
     - accepted 2026-12-04 (twenty-second orchestrator); see *Unit 12*
   * - 13
     - **The developer tree and the release documents.** ``releasing.rst``
       and the release checklist; the generated parameter reference built in
       CI; the Read the Docs configuration built as it says; the link check.
     - ``R-DOC-04``, ``R-DOC-05``; ``AC-DOC-01``; gate 1
     - **accepted 2026-12-04** at ``19c1621`` (P16-42, twenty-third orchestrator; the link check is 16a's)
   * - 14
     - **The licence audit**, every bundled and transitive component, managed
       tool and data file with source, licence and attribution; the source
       offer GPL-3.0 requires; the sign-off line empty.
     - ``AC-REL-03``; gate 4, 5; ``R-SEC-01``
     - split (P16-40): **14a** (``D-009``'s line) **accepted 2026-12-05** at ``39ac3081`` (P16-43); **14b** (the audit) **accepted 2026-12-05** at ``f50a8e9c`` (P16-44, twenty-fourth orchestrator; the sign-off line empty -- the owner's)
   * - 15
     - **The six UX activities prepared**: protocol, task script, checklist,
       recording template and triage route for each; an agent's own heuristic
       and keyboard review, labelled as that, with its defects filed.
     - ``AC-UX-01``..``06``; gate 6
     - **accepted 2026-12-05** at ``d1af78c6`` (twenty-fourth orchestrator; prepared, none run -- the six activities are people's)
   * - 16
     - **Traceability and the phase's gate harness.** The six "planned,
       phase 15" entries and Phase 14's two re-homed or recorded unmet; a
       lean control for this phase's gate registered additively;
       ``testing.rst`` brought up to date.
     - ``R-DOC-01``..``03``; ``AC-DOC-02``; gate 2, 7
     - split (P16-40) into 16a..16d, and 16e (P16-44): **16a accepted 2026-12-05** at ``9fe12c8d`` (twenty-fourth orchestrator); **16b accepted 2026-12-05** at ``3d5bd811``; **16c accepted 2026-12-05** at ``1eda2c46``; **16d accepted 2026-12-05** at ``0543c67e`` (twenty-fifth orchestrator); **16e accepted 2026-12-05** at ``1c1cd153``; **16f accepted 2026-12-05** at ``a9c7309a``; **16g accepted 2026-12-05** at ``7e0fcba3``; **16h accepted 2026-12-06** at ``6c8fe723``; **16i accepted 2026-12-06** at ``686f5563``; **16j accepted 2026-12-06** at ``66cbe3cb`` (twenty-sixth orchestrator; ruling 5 of ``p16b-owner-1206`` with it); **16k accepted 2026-12-06** at ``64885bb0`` (ruling 1); **16l accepted 2026-12-06** at ``ab9fc524`` (rulings 2, 3, retention); **16m accepted 2026-12-06** at ``e13b7509`` (ruling 4); the exit-gate preparation next (P16-49); 16f (licence notices), 16g (Retry-After bound; traceability ``unmet``), 16h..16j (UX fixes AR-02..AR-07) placed by P16-47

Sign-offs
=========

Written as each unit lands.

Unit 1 -- the RAW trial (accepted 2026-11-12)
---------------------------------------------

Agent commits ``5980502`` (the WH8102 proteome under
``fixtures/synechococcus-wh8102/`` with ``ATTRIBUTION.txt``, a ``fixtures/**
-text`` rule in ``.gitattributes``, a UniProt entry in ``docs/citations.rst``)
and ``6dae9f5`` (``scripts/spikes/windows-raw-trial/``: ``trial.py``,
``run.sh``, ``workflow.yml`` as a template outside ``.github/workflows/``).

**What I ran and saw.**

* The diff, both commits; ``trial.py``'s verdict function read in full: READ
  is decided from a PIN of at least 1,000 rows with targets and decoys in a
  directory created empty, never from an exit code.
* The FASTA: ``sha256sum`` ``b4c8aaf4...1750d``, 1,080,427 bytes, 2,513
  records, no CR byte, ``cmp`` equal to the scout's copy, ``git check-attr``
  ``text: unset``.
* ``run.sh --check-only`` in my own directory: exit 0, 11 downloads, every
  size and SHA-256 equal to its pin (both Comet releases with their three
  Thermo companions, the Percolator 3.07.1 archive, both RAW files).
* ``scripts/ci/check-workflows.sh``: PASSED, five workflows, unchanged.
  ``scripts/ci/docs-build.sh``: PASSED (58 and 95 pages).
* **Injection A**, into ``manifests/tools.json``: the pinned SHA-256 of Comet
  2026.03.0's ``comet.win64.exe`` changed in its first hex digit (anchor gone,
  ``sha256sum -c`` FAILED). ``--check-only``: exit 3, ``PIN MISMATCH for Comet
  2026.03.0: comet.win64.exe -- HARD STOP``. **Injection B**, into
  ``trial.py``: the RAW file's pin changed in its last digit. Exit 3, ``PIN
  MISMATCH for RAW file (primary, D-019): ph050213_18.raw``. Both restored,
  ``sha256sum -c`` OK, tree clean.

**The trial itself**, run ``43150059739`` (see *Runner runs relied on*):
green in 59 s on ``Windows-2025Server-10.0.26100``.

.. list-table::
   :header-rows: 1
   :widths: 16 12 16 14 14 28

   * - Comet
     - Read
     - PIN rows (target / decoy)
     - PSMs, q < 0.01
     - Peptides, q < 0.01
     - Against the Linux mzML search with the same release
   * - 2026.02.2
     - READ
     - 17,655 (9,674 / 7,981)
     - 873
     - 761
     - 906 / 787 (``D-019``): -33 / -26
   * - 2026.03.0
     - READ
     - 17,655 (9,674 / 7,981)
     - 894
     - 767
     - 920 / 797 (the agent's measurement): -26 / -30

Comet exited 0 and printed nothing about an empty scan or a charge. It loaded
3,531 spectra against 3,624 from the converted mzML: reading the RAW file
itself it searched 239 scans as 1+ and 1,646 as 2+ and 3+ (162 and 1,731 from
the mzML), so the two paths assign charge differently and the counts differ by
about 3%. The fallback file was not needed and was not searched. Five
assemblies ``ThermoFisher.CommonCore.RawFileReader.dll`` references are
neither beside Comet nor in the GAC (``OpenMcdf``, ``OpenMcdf.Extensions``,
``System.IO.FileSystem.AccessControl``, ``System.Security.AccessControl``,
``System.Security.Principal.Windows``); the read succeeded without them.

**Consequence.** Gate item 9's first step is done: Comet on Windows opens
``ph050213_18.raw``. Unit 11 builds the product-level test, and its golden is
taken from a runner, not from ``D-019``'s figures.

**Reported by the agent, for tier 1** (documents neither of us may edit):
``D-019``'s 906 / 787 is Comet 2026.02.2's figure and 2026.03.0 gives 920 /
797 from the same mzML; the search report says every scan was searched as 2+
and 3+ where 162 were searched as 1+; the manifest's Windows row for Comet
2026.02.2 has an empty ``requiredHostLibraries`` although its binary imports
the same four Visual C++ runtime libraries as 2026.03.0's; ``CONTRIBUTING.rst``
still asks a unit agent for a green ``scripts/build.sh``; ``ONBOARDING.rst``
still says specification revision 10 and ``D-001``..``D-008``.

Unit 2 -- the trimmed FASTA (accepted 2026-11-12, after one fix round)
----------------------------------------------------------------------

Agent commits ``d2b57e2`` (the FASTA, ``accessions.tsv``, ``ATTRIBUTION.txt``
under ``fixtures/human-k562-subset/``; ``scripts/fixtures/fixture_fasta.py``
and ``fixture-fasta.sh``), ``d8d985a`` (the acceptance check:
``scripts/fixtures/check-fixture.sh``, ``fixture_acceptance.py``,
``fixture-acceptance.json``; the opt-in ``FixtureAcceptancePairs`` and a
``runOnce`` overload in ``VersionMatrixPairs``, both test code),
``41411c4`` and ``18b7a26`` (``docs/developer/test_fixtures.rst``, the UniProt
entry in ``docs/citations.rst``), and ``13f7b07`` (the fix round). No product
code changed. Nothing reads the new FASTA yet: switching over is unit 5.

**The file.** ``fixtures/human-k562-subset/uniprot-human-2026_02-k562-subset.fasta``:
3,698 records (698 identified, 3,000 background), 2,539,164 bytes, SHA-256
``bd252b62568d88881e0d13bcdfaa6b9db96666af0ba08fc51863fcd7bdec1b34``. Source:
``UP000005640_9606.fasta``, 20,652 records, 13,731,881 bytes, SHA-256
``2329a517bec9bd7269f9ce3b9252d8b959ae98bc41405a945c2d6134b284d5a0``, UniProt
release 2026_02 (the agent matched the bytes to EMBL-EBI's QfO copy of that
release; I did not repeat the 2.36 GB download). *Identified*: named by
Percolator for a target PSM or a target peptide with q <= 0.01 in any of eight
runs against the whole proteome (four pairs, five results and one result per
spectrum). *Background*: the other records ranked by the SHA-256 of the
accession, the first 3,000. The fixture digest with the K562 pair is
``1d530d5bc575bb240eb25c0b1d03622f28295cc8173904467264602908194f26``.

**What I ran and saw.**

* The diff. The ``VersionMatrixPairs`` change is a ``runOnce`` overload taking
  extra Comet parameters; the old signature calls it with none.
* ``fixture-fasta.sh describe``: OK, 3,698 records, the digest above.
  ``fixture-fasta.sh verify --source scratch/fixture/UP000005640_9606.fasta``:
  OK, byte for byte. ``sha256sum`` of both files as stated; no CR byte;
  ``git check-attr`` ``text: unset``.
* ``check-fixture.sh DIR --offline --require-committed`` on my own copy of the
  K562 pair and the committed FASTA: exit 0 in 131 s, ``SUMMARY ok 60 RED 0``,
  ``VERDICT GREEN``; the counts equal the agent's (for Comet 2026.03.0 with
  Percolator 3.07.1, five results: 1,103 PSMs and 654 peptides at 1%, 2,744
  decoy PSMs, 2,784 PSMs above 1%).
* ``check-fixture.sh --self-test DIR --offline``: exit 0. The identified
  proteins alone (698 records, 563,574 bytes), searched by 8 of 8 runs, **RED
  on** ``psms-above-1pct [matrix]`` for every pair (2,605, 2,585, 2,600 and
  2,580 against a floor of 2,691) and on no other criterion. The background
  alone: red on ``psms-at-1pct`` and ``peptides-at-1pct`` (0) in both
  configurations.
* The version matrix over the present fixture and goldens
  (``COMETGUI_MATRIX_FIXTURE=scratch/fixture``): RUN-PASSED 11, RUN-FAILED 0,
  UNAVAILABLE 14, UNVERIFIED 36, GREEN, as at the Phase 15 sign-off -- the
  ``runOnce`` change altered nothing.
* **Injection A**, into ``PinMerger`` (production, ``cometgui-tools``): the
  first row of every file after the first dropped (old anchor gone,
  ``sha256sum -c`` FAILED). The acceptance check: exit 1, ``ok 52 RED 8``,
  ``VERDICT RED -- percolator-wrote-results [matrix]; [top1]``, "the merged
  PIN holds (6630, 3886, 2744) rows/targets/decoys and the per-file PINs
  (6631, 3887, 2744)". Restored, ``sha256sum -c`` OK.
* **Injection B**, into the committed FASTA: one record (``P62318``) removed.
  ``fixture-fasta.sh describe``: FAILED, "2538931 bytes, and the list records
  2539164". **But** ``check-fixture.sh --require-committed`` **on that altered
  file said "the committed fixture FASTA", GREEN, exit 0** -- see *Rejections
  and rework*. After the fix round, the same injection: REFUSED in 0 s, exit
  3, "does not match its pin: its SHA-256 is 1940fe82..., and
  fixtures/human-k562-subset/accessions.tsv pins bd252b62...". With the
  checkout restored and the altered file as the candidate: REFUSED, exit 3,
  "is not the committed fixture FASTA". Restored, ``sha256sum -c`` OK.
* ``check-fixture.sh --self-test-grading``: OK, 32 graded cases, 4 refusals, 8
  cases of the committed FASTA's identity.
* ``mvn -o -B -pl cometgui-app -am verify -DskipTests`` at ``13f7b07``: BUILD
  SUCCESS, twelve modules (Spotless, Checkstyle, SpotBugs over test code
  included). The agent's full ``-pl cometgui-app -am verify`` after its last
  Java change: BUILD SUCCESS in 46 min, the app module 576 tests, 0 failures,
  91 skipped (its log, ``_build/p16u2/app-verify2.log``; I read the result
  and did not repeat the 46 minutes, the ordinary test classes being
  unchanged).
* ``scripts/ci/flakiness-check.sh``: OK, register empty.
  ``scripts/verify-all-gates.sh --only hardening,docs,traceability,flakiness``
  at ``13f7b07``: 4 passed, 0 failed, 609 s.

**The floors, proposed (P16-4); tier 1 confirms.** In
``scripts/fixtures/fixture-acceptance.json``. Each is 95% of the smallest of
the four pairs' counts against the whole proteome, except the two small counts
of the one-result run, which are two thirds. Counts are in the order Comet
2026.02.2 with Percolator 3.06.5 and 3.07.1, then Comet 2026.03.0 with the
same two.

.. list-table::
   :header-rows: 1
   :widths: 9 19 8 22 22 20

   * - Run
     - Criterion
     - Floor
     - Whole proteome
     - Committed file
     - Identified only
   * - five results
     - PSMs at 1%
     - 957
     - 1008, 1036, 1013, 1053
     - 1099, 1101, 1092, 1103
     - 1149, 1129, 1144, 1124
   * - five results
     - peptides at 1%
     - 562
     - 599, 602, 592, 598
     - 648, 653, 646, 654
     - 668, 672, 670, 658
   * - five results
     - decoy PSMs
     - 2644
     - 2784
     - 2744
     - 2812
   * - five results
     - **PSMs above 1%**
     - **2691**
     - 2878, 2850, 2873, 2833
     - 2788, 2786, 2795, 2784
     - **2580, 2600, 2585, 2605**
   * - one result
     - PSMs at 1%
     - 998
     - 1051, 1059, 1065, 1075
     - 1087, 1090, 1092, 1087
     - 1119, 1124, 1119, 1124
   * - one result
     - peptides at 1%
     - 589
     - 621, 620, 623, 623
     - 640, 637, 644, 640
     - 653, 660, 654, 661
   * - one result
     - decoy PSMs
     - 80
     - 120
     - 97
     - 90
   * - one result
     - PSMs above 1%
     - 93
     - 164, 156, 150, 140
     - 149, 146, 144, 149
     - 118, 113, 118, 113

Only "PSMs above 1%" with five results catches over-filtering; the committed
file clears it by 93 PSMs and the identified proteins alone miss it by 86 to
111. The check passes from a background of 1,000 records (1.2 MB); 3,000 was
chosen for margin. All of it is measured on Linux x86-64 only.

Unit 3 -- Residue A: results and workflow (accepted 2026-11-12; item B carried to unit 3b)
------------------------------------------------------------------------------------------

One fresh agent, one round. Agent commits ``02fb2b9`` (A), ``5973c9e`` and
``8446134`` (C), ``bac5531`` (E), ``585c86c``, ``01624db`` and ``f5bd984``
(D), ``326e6e5`` (the workflow harness's control 3b). Tier 1's ``f369f6e``
(``D-020`` decided) landed between them and touches only tier 1's files.

**What was built** (the diff, read in full for production code and the
harness; 16 files, +1741 -45).

* **A, the merged PIN's rows** (``R-CMT-06``). ``PinMerger`` reads back the
  file it wrote through ``PinReader``, counts its data rows and compares
  them with the rows read; a difference is the new checked
  ``PinMergeRowCountException`` stating both counts, no merged file is left,
  and ``merge-pin`` fails in those words (``SearchSteps.MergePin``). The
  record's total is the written file's count. A test seam,
  ``PinMerger.Output``, lets a test put a lossy stream before the disk.
* **C, the Results run chooser.** ``ResultsPane``: an arrow on the closed
  chooser opens its list and changes nothing; arrows in the list open no
  run; Enter, Space or a click on a run opens that one; Escape puts the
  chooser back on the open run.
* **D, the retained heap: a leak, traced and fixed.** Each discarded column
  header stayed reachable from the pane's long-lived heading button through
  the old ``LabelSkin``'s listener on the button's layout bounds (the
  agent's heap-dump trace: 1,260 of 1,280 live headers on that one path
  after 150 opens). ``ResultsPane.headingMoved`` disposes the skin of the
  label a heading leaves.
* **E, the test defect.** ``KeyboardOnlyNavigationUiTest`` starts the
  application over its own empty data directory
  (``ParameterEditorApp.launchOver``) and asserts nothing is listed as
  installed and nothing was created there.
* ``scripts/verify-workflow-gates.sh`` control 3b (a header written for
  every input): the product's own read-back now refuses that file, so the
  control is graded on the merge's words and on gates 1 and 3 both red. The
  same defect is injected; the control count is unchanged.

**Not built: item B (PSM identifiers).** The agent investigated it, measured
a fix with both Comet releases (working directory ``<run>/outputs/comet``
and ``-N<base>``; the PIN is byte-identical but for the directory), and
stopped at its brief's hard stop: seven tolerated fields of
``scripts/matrix/determinism-data.json`` ("the run's own directory") would
stop being true. No golden and no pinned count moves. Its record is
``scratch/p16/u3/item-B-investigation.txt``. Carried to **unit 3b**
(decision P16-9).

**What I ran and saw**, at ``8446134``.

* ``bash scripts/dev-verify.sh --since 91efc6d --verify`` (the whole
  reactor, which is what four changed modules close over): BUILD SUCCESS in
  63 min; tests run / skipped per module -- domain 1238 / 0, provenance 709
  / 2, process 286 / 0, results 1312 / 0, tools 1140 / 1, install 1071 / 2,
  params-comet 2123 / 0, params-percolator 68 / 0, workflow 1039 / 0, ui 843
  / 0, app 584 / 91 (the opt-in suites), archtests 40 / 0; 0 failures, 0
  errors. The five new or changed classes ran: ``PinMergerTest`` 17,
  ``RealMergeRowLossTest`` 1, ``KeyboardOnlyNavigationUiTest`` 4,
  ``ResultsRunChooserUiTest`` 7, ``ResultsHeapOverOpenedRunsUiTest`` 1.
* **Injection A**, into ``PinMerger`` (production): the comparison
  ``written != read`` made ``written > read``, so a lost row is tolerated
  (anchor gone, ``sha256sum -c`` FAILED). ``PinMergerTest``: 17 run, **2
  red** (``theOnlyRowLost``, ``aRowLostOnTheWayToTheDisk``; the doubled-row
  case stays green, as it should). ``RealMergeRowLossTest``: 1 run, **1
  red**, "expected: <... was not written completely: 6472 data rows were
  read ...> but was: <a merge of 6472 input rows cannot hold 6471>" -- the
  record's own constructor still refuses the sum, a second guard the agent
  did not mention. Restored, ``sha256sum -c`` OK.
* **Injection C**, into ``ResultsPane``: the value listener's
  ``if (!run.isShowing())`` made unconditional, so every arrow in the open
  list opens a run. ``ResultsRunChooserUiTest``: 7 run, **6 red**, e.g.
  "two runs up from run-a ==> expected: <run-c> but was: <run-d>".
  Restored, OK.
* **Injection D**, into ``ResultsPane``: ``discarded.setSkin(null)``
  deleted. ``ResultsHeapOverOpenedRunsUiTest``: 1 run, **1 red**, "live
  column headers 173 then 776; live heap 163499624 then 175174000 bytes,
  over 120 runs opened". Restored, OK.
* **E** is a change to a test, so there is no production injection. I read
  the diff and the agent's four logs (``_build/p16u3/e-*.log``): with a
  Comet installed in a redirected copy of the folder, the old test passed 4
  of 4 twice; the new assertion on the old launch was red ("expected: <[]>
  but was: <[CometGUI-managed: installed]>"); the new test passed 4 of 4.
  **So the failure Phase 15 recorded does not occur**, and what was fixed is
  the isolation. I did not repeat the redirected install.
* ``bash scripts/verify-all-gates.sh --only
  workflow,results,shell,docs,traceability,flakiness,quality`` (four at a
  time): **7 passed, 0 failed, 1023 s** -- workflow 110, results 100, shell
  30, quality 42, flakiness 44, traceability 8, docs 1, each at its floor;
  ``_build/m2repo``, ``tools``, ``scratch`` and ``.venv`` unchanged. These
  are the three harnesses that name a file the unit changed, and the four
  that read tests, scripts and pages in general.
* The version matrix over the present fixture
  (``COMETGUI_MATRIX_FIXTURE=scratch/fixture bash scripts/matrix/run-matrix.sh
  --offline``): RUN-PASSED 11, RUN-FAILED 0, UNAVAILABLE 14, UNVERIFIED 36,
  GREEN against the committed goldens -- the merge's read-back changed no
  result.
* Not repeated: the agent's PIT run over ``org.cometgui.tools.comet``
  (38 of 38 killed, its log ``_build/p16u3/pit.log``); unit 6's ``--only
  tests`` grades that package again. ``SearchSteps`` and ``ResultsPane`` are
  outside PIT's targets.

**Cost.** About 45 s more in the reactor ``verify`` (the agent's figure; in
my run the four new classes took 6.9, 13.9, 15.8 and 13.1 s). No gate's
count or floor changed.

**Carried, and where.**

* Item B: unit 3b.
* ``SectionNavigationUiTest`` and ``AccessibleNameEnumerationUiTest`` still
  launch through ``main`` and read the machine's application-data folder;
  the Provenance section's own run selector was not examined; "a click
  elsewhere or focus leaving the chooser abandons the walk" is claimed by
  ``ResultsPane``'s comment and tested by nothing. All three: unit 4, items
  G and H.
* The ``gui-heap-peak`` threshold's rationale in
  ``scripts/perf/performance-data.json`` still cites the creep. It is pinned
  data; it is retaken with the baseline in unit 5d.
* ``scripts/dev-verify.sh`` told this unit that its change to
  ``verify-workflow-gates.sh`` maps to ``verify-shell-gates.sh`` -- the
  wrong-gate mapping tier 1 listed. Unit 16 touches the script; fixed there
  with a test of the mapping.
* For tier 1: ``STATUS.rst``'s residue line "``KeyboardOnlyNavigationUiTest``
  fails on a machine with Comet in the application-data folder" was a
  prediction and is not what happens (the test passed there; it was
  unisolated). The Limelight XML's ``conversion_program arguments``
  attribute carries the run's absolute paths whatever is done about PSM
  identifiers; nothing in the residue list covers it.

Unit 4 -- Residue B: install and tools (accepted 2026-11-13, after a second round)
-----------------------------------------------------------------------------------

Two fresh agents. The first (commits ``6d72280`` .. ``9995ceb``, eleven)
finished items A to G and the second half of H and ran short of context; the
second (``ba86345`` .. ``a502515``, five) finished H, repaired the ``e2e``
control that unit 3 had broken, and closed two loose ends. Briefs:
``scratch/p16/orch/briefs/u4.txt`` and ``u4r.txt``.

**What was built** (production diff read in full, both rounds).

* **A.** ``StagedToolProbe`` ends every refusal made after the binary ran
  with its exit status ("It exited with status N."), so a failed install's
  recorded reason carries it. The two capability probes already said it; a
  test now pins that with a redacted token.
* **B.** ``ToolCache`` keeps a failed install's redacted reason at
  ``<root>/cache/failures/<key>.txt``; ``ManagedToolManager`` writes it on
  failure, removes it when the next attempt starts, and reads it back
  (redacting again) when it has no attempt of its own. Installed outranks
  it. Round 2: the write is ``ATOMIC_MOVE, REPLACE_EXISTING``, as the
  product's other atomic writes are.
* **C.** ``CometCapabilityProbe`` takes its workspace parent; every tools
  test passes its own and requires it empty afterwards.
* **D.** ``SecretToolCredentialStore``: an interrupted wait cancels
  ``secret-tool`` through the process service, restores the interrupt and
  throws its checked failure.
* **E.** ``ZipArchiveReader`` refuses a name length or an extra-field length
  that runs past the central directory, each as ``MALFORMED_ARCHIVE``.
* **F.** ``manifests/tools.json``: the Windows row of Comet 2026.02.2 lists
  the four Visual C++ runtime libraries its import table names and carries
  the 2026.03.0 row's advisory. ``WindowsCometImportTableTest`` holds every
  Windows Comet row to its mirrored binary's import table and fails, not
  skips, without the binary.
* **G.** ``SectionNavigationUiTest``, ``AccessibleNameEnumerationUiTest``,
  the twelve classes that used ``ParameterEditorApp.launch`` and
  ``ConsoleFloodUiTest`` no longer read the machine's application-data
  folder. Still through ``main``, because they test it:
  ``CometGuiApplicationStartupTest`` and the opt-in
  ``PerformanceStartupChild``. Round 2 removed the now uncalled
  ``RunningApplication.launchedByMain``.
* **H.** The Provenance section's run selector did read every run passed
  (the new ``ProvenanceRunSelectorUiTest``: 9 of 10 red on the old pane).
  Unit 3's logic moved to ``org.cometgui.ui.controls.CommittedChoice`` and
  both panes are built over it. ``ResultsRunChooserUiTest`` gained the two
  abandon cases and a case holding the driver to what the cells show.
* **The** ``e2e`` **repair.** ``ResultsPane`` no longer has a cell factory:
  the mouse press on a run is seen by a filter on the pop-up's list. The
  driver, the scenario and the harness are untouched.

**What I ran and saw**, at ``a502515``.

* ``bash scripts/dev-verify.sh --since 4907634 --verify``: BUILD SUCCESS in
  47 min 37 s; domain 1238, provenance 709, process 286, results 1312, tools
  1143, install 1090, params-comet 2123, params-percolator 68, workflow
  1039, ui 843, app 601 (91 opt-in skipped), archtests 40; 0 failures, 0
  errors.
* **My injections**, each into production code, anchor gone and
  ``sha256sum -c`` FAILED while in, restored and OK:

  .. list-table::
     :header-rows: 1
     :widths: 8 46 46

     * - Item
       - Injection
       - Red
     * - A
       - ``StagedToolProbe.exitedWith`` returns the empty string
       - ``StagedToolProbeTest`` 14 run, 4 failed
     * - B
       - ``ManagedToolManager`` never forgets an earlier failure when a new
         attempt starts
       - ``FailedInstallReasonAfterRestartTest`` 7 run, 2 failed (a later
         attempt that is cancelled; one that succeeds)
     * - C
       - ``CometCapabilityProbe`` does not delete its workspace
       - ``CometCapabilityProbeTest`` 20 run, 16 failed
     * - D
       - ``SecretToolCredentialStore`` does not restore the interrupt
       - ``SecretToolCredentialStoreTest`` 15 run, 2 failed
     * - E
       - ``ZipArchiveReader``'s extra-field bound off by one; its name
         bound off by 65,536
       - ``ArchiveEdgeCasesTest`` 38 run, 1 failed, each time
     * - F
       - one library deleted from the 2026.02.2 row of ``tools.json``
       - ``WindowsCometImportTableTest`` 1 run, 1 failed;
         ``ShippedManifestTest`` 20 run, 1 failed
     * - H
       - ``CommittedChoice`` does not put the chooser back when its list
         closes without a choice
       - ``ResultsRunChooserUiTest`` 10 run, 8 failed;
         ``ProvenanceRunSelectorUiTest`` 10 run, 9 failed

  My first injection for B did not compile and proved nothing; it was made
  again. G is a change to tests; I read it and did not inject.
* ``bash scripts/verify-all-gates.sh --only
  e2e,results,shell,provenanceui,pdv,limelight,install,manifest,hardening,paramui,flakiness,quality,traceability,docs``
  (four at a time): **14 passed, 0 failed, 3000 s** -- e2e 50, results 100,
  shell 30, provenanceui 96, pdv 107, limelight 130, install 95, manifest
  30, hardening 35, paramui 87, flakiness 44, quality 42, traceability 8,
  docs 1, each at its floor; the four shared directories unchanged.
* The version matrix over the present fixture, after the manifest's change:
  RUN-PASSED 11, RUN-FAILED 0, UNAVAILABLE 14, UNVERIFIED 36, GREEN.
* Not repeated: the agents' PIT runs (``install.archive`` 98.5%,
  ``install.cache`` 99.6%, ``install.manager`` 100%, ``install.probe``
  100%, ``tools.comet`` 99.5%, ``tools.credentials`` 100%; ``ToolCache`` 49
  of 49 after round 2). Unit 6's ``--only tests`` grades every package again.

**Cost.** 27 tests and about 5 s (round 1); ``ProvenanceRunSelectorUiTest``,
about 13 s and one forked JVM (round 2). No gate's count or floor changed.

**Unverified.** Item B's replace-on-write on Windows and macOS: Linux
replaces the target of a rename with or without ``REPLACE_EXISTING``, so the
new test is not red on the old line here. It goes to the runner units (9,
10).

**Carried, and where.**

* Two other bare ``ATOMIC_MOVE`` onto a file (``ToolCache.writeMarker``,
  ``LimelightConverter`` about line 172) were not examined: unit 9, with the
  Windows runner, where the difference can be seen.
* Workflow and app tests still let both probes make their workspaces in
  ``/tmp`` (they are removed unless the JVM is killed). Unit 6 counts
  ``/tmp/cometgui-*-probe-*`` before and after its PIT run over workflow
  classes and fixes it there if any is left.
* ``dev-verify.sh``'s closing text says Spotless, Checkstyle and SpotBugs
  were not run even with ``--verify``, where they are: unit 16, with the
  wrong-gate mapping.
* For tier 1: ``STATUS.rst``'s Phase 15 residue list still names these items
  as open; ``handoffs/PHASE-14-worklog.rst`` line 82 names the removed
  ``launchedByMain`` (history, left); the specification has no ``R-INS``
  rule although documents cite one.

Unit 3b -- PSM identifiers without the absolute run path (accepted 2026-11-13)
------------------------------------------------------------------------------

One fresh agent, one round. Commits ``631e0fe`` (the readers), ``68b74d7``
(the command, its tests, the harness's controls 1a, 1b and 2, the stand-in
Comets) and ``0b18c18`` (the tolerance, the grader, the pages); 49 files,
+1817 -307. Brief ``scratch/p16/orch/briefs/u3b.txt``.

**What was built.** ``CometSearchCommands`` gives Comet ``-N<base>`` and
runs it in ``<run>/outputs/comet``; ``R-CMT-03``, ``R-CMT-04`` and
``R-PROC-04`` hold as written (``-N`` still names a path inside the run
directory, the working directory is explicit and inside it), so no
amendment is asked for. Every identifier of a new run -- a PIN's SpecId,
Percolator's PSMId and ``psm_id``, an exported table -- is
``<base>_<scan>_<charge>_<rank>``. ``RunLayout.psmIdBases`` gives the readers
both the bare base and the absolute one, so **a run made before the change
still opens, maps to its source files, shows in PDV and converts**;
``PoutForConverter``'s copy is still made for such a run and not for a new
one.

**The determinism tolerance** (P16-9). The seven "run's own directory"
fields are gone from ``scripts/matrix/determinism-data.json`` and from the
table in ``testing.rst``; nothing was added to either.

**A grader defect came out with it, and the agent repaired the grader**
(decision **P16-10**, mine, on reading the diff). With bare identifiers the
suite went red on one tied pair of peptides in ``pout.xml``.
``determinism.py``'s ``pout_key`` takes a scan from an element's first
identifier to decide whether two rows are a tie; while every identifier
began with a path it never found one, so a tie was judged on scores and
mass alone, and once it could find one it took, for a ``<peptide>``, the
scan of whichever PSM came first in the text. The repair takes a peptide's
scan from the PSM among its own that carries its score and mass. That is
**stricter** than what was graded before -- two rows of different scans are
no longer a tie -- and it is the rule the page already states. Five new
self-test cases; with no scan in the key, two of them come back "only tie
order" where they must be DIFFERS. I accept it: it is a repair to a check
that could not see what it claimed to compare, in the allowed direction,
and nothing was tolerated to make a run green. **Tier 1 should read this
one** (``git show 0b18c18 -- scripts/matrix/determinism.py``).

**What I ran and saw**, at ``0b18c18``.

* ``bash scripts/dev-verify.sh --since b31a49b --verify``: BUILD SUCCESS in
  47 min 39 s; domain 1239, provenance 709, process 286, results 1312, tools
  1151, install 1090, params-comet 2123, params-percolator 68, workflow
  1051, ui 843, app 601 (91 opt-in skipped), archtests 40; 0 failures, 0
  errors.
* **Injection I**, into ``RunLayout.psmIdBases`` (production): only the bare
  base returned, so an earlier run's identifiers are not recognised (anchor
  gone, ``sha256sum -c`` FAILED). Red in four modules: ``RunLayoutTest`` 1
  of 19, ``PdvMzTabsTest`` 9 of 12, ``PsmFiguresTest`` 8 of 11,
  ``PdvMzTabsFidelityTest`` 1 of 2, ``RealIdentifiersTest`` 1 of 7,
  ``ProjectResultsPortTest`` 3 of 10, ``ResultsAccessibilityUiTest`` 1 of 4.
  Restored, OK.
* **Injection II**, into ``CometSearchCommands``: Comet run in the run's
  root again with the bare ``-N``, so its files land in the wrong place.
  ``CometSearchCommandsTest`` 3 of 12, ``RealCometRunTest`` 7 of 7,
  ``RealIdentifiersTest`` 7 of 7 red. Restored, OK.
* **Injection G**, into ``scripts/matrix/determinism.py``: the tie key's
  scan made empty, which is what the grader effectively had before.
  ``determinism.py --self-test``: exit 7, 2 of 28 FAILED -- "two peptides
  ... of different scans, swapped ... -> DIFFERS -- only tie order" and the
  same for two PSMs. Restored, OK; 28 of 28 again.
* ``bash scripts/verify-all-gates.sh --only
  workflow,percolator,results,pdv,limelight,provenanceui,e2e,shell,paramui,hardening,traceability,docs,flakiness,quality``:
  **13 passed, 1 FAILED, 3138 s** -- workflow 110, percolator 109, results
  100, pdv 107, limelight 130, provenanceui 96, shell 30, paramui 87,
  hardening 35, quality 42, flakiness 44, traceability 8, docs 1, each at
  its floor; **e2e 48 of 50**. The red is not this unit's code: in control
  4's failure-path suite ``NetworkUnavailableUiTest.theNetworkBack`` waited
  two minutes for Percolator's row to say installed and it said "not
  installed" throughout, as if the Install control was pressed and no
  attempt began; Comet's install, one line earlier in the same test, had
  worked. The test's network is a loopback server. **Rerun by me,**
  ``--only e2e``: **50 of 50 in 1348 s.** The same control was 50 of 50 at
  ``a502515`` (the agent's run and mine) and at ``0b18c18`` in the agent's
  run. One red in five runs: an intermittent failure in a release-critical
  test, which the flakiness policy calls a defect. It is not waved through
  and not blamed on the unit: **unit 4c** (below) reproduces and fixes it
  before 5a starts. The red run's logs are kept in
  ``_build/p16-orch/u3b/e2e-red.log`` and ``e2e-gate-logs-red/``.
* The version matrix over the present fixture: RUN-PASSED 11, RUN-FAILED 0,
  UNAVAILABLE 14, UNVERIFIED 36, GREEN against the unchanged goldens. The
  determinism suite (``--part determinism``): exit 0, GREEN, "every repeat
  and variation agrees within the documented tolerance; every control
  differs".
* Not repeated: the agent's PIT figures (``domain.run`` 77 of 77,
  ``results.parser`` 43 of 43, ``tools.comet`` 45 of 45, ``tools.pdv`` 256
  of 264, no survivor); unit 6's ``--only tests`` grades them again.

**Cost.** ``RealIdentifiersTest`` about 32 s; ``PdvMzTabsFidelityTest``
about 3 s more.

**Carried, and where.**

* The Limelight XML's ``conversion_program arguments`` still holds absolute
  paths: for tier 1, as recorded under unit 3.
* ``PreRunChecks`` still says "Comet runs in the run directory" (it runs in
  ``outputs/comet`` inside it): unit 12, with the user pages.
* The agent saw, once, from its own test helper, a step that throws an
  ``Error`` leave the engine waiting until ``await`` timed out (318 s). Not
  investigated. Unit 6 looks at it, since it adds mutation testing over the
  engine's neighbours and a mutant that throws an ``Error`` would hang the
  same way.
* Comet's 511-byte limit no longer bounds a run's output base, only
  ``-P``: the Phase 14 unit 8a finding is partly out of date; unit 12's
  troubleshooting page states what is true now.

Unit 4c -- an Install that is pressed and never starts (accepted 2026-11-13)
-----------------------------------------------------------------------------

One fresh agent, one round. Commits ``e3a9246`` (the fix, its test, the user
page), ``4d0d629`` (the flakiness record in ``testing.rst``) and ``60970a1``
(the fix restructured so the ``install`` harness's anchor line is byte for
byte as before -- the agent's first form stranded control 5's anchor, the
harness said so with exit 4, and the agent changed its own code, not the
harness). Brief ``scratch/p16/orch/briefs/u4c.txt``.

**The cause is in the product.** When an install ends, the row disables the
action that holds the keyboard focus (Cancel). At the next pulse JavaFX moves
the focus to the next control in traversal order -- another build's Install
-- and the rows' scroll pane scrolls it into view, so every row moves. A
press aimed in that one frame lands on a label. The test pressed
Percolator's Install just after Comet's row said "installed"; a user who has
scrolled to a second build while the first downloads loses the press the
same way. The agent's evidence: 0 red in 60 runs of the class at 60 Hz, 4 in
240 of an instrumented copy, and **4 in 5 of the unchanged class with the
pulse slowed to 4 Hz**, each with the gate's own two messages; a trace
showing text, aim, the focus move, the button 466 px lower, a press on a
label and no action. Rows are not rebuilt, the view model refuses nothing,
and unit 4's failure record is not involved.

**The fix.** ``ToolManagerPane``: before a row disables an action that owns
the focus, the focus is moved inside the row (to the row's other action if
it can be taken, otherwise to the state label), which scrolls nothing. No
test, driver, harness, bound or gate was changed.

**What I ran and saw**, at ``60970a1``.

* The diff (57 lines of production code).
* **My injection**, into ``ToolManagerPane``: the call ``handTheFocusOn()``
  deleted (anchor gone, ``sha256sum -c`` FAILED).
  ``ToolManagerRowFocusTest``: 6 run, **5 red**. Restored, OK.
* ``bash scripts/dev-verify.sh --since cb593b6 --verify``: BUILD SUCCESS in
  50 min 18 s; domain 1239, provenance 709, process 286, results 1312, tools
  1151, install 1090, params-comet 2123, params-percolator 68, workflow
  1051, ui 849, app 601 (91 opt-in skipped), archtests 40; 0 failures.
* ``bash scripts/verify-all-gates.sh --only
  e2e,install,shell,paramui,results,pdv,limelight,provenanceui,workflow,percolator,flakiness,quality,traceability,docs``,
  beside that verify: **14 passed, 0 failed, 3044 s** -- e2e 50, install 95,
  shell 30, paramui 87, results 100, pdv 107, limelight 130, provenanceui
  96, workflow 110, percolator 109, flakiness 44, quality 42, traceability
  8, docs 1; the four shared directories unchanged.
* Not repeated: the agent's loops after the fix (the class 30 times running
  unconfined and 15 times on two cores at ``60970a1``, 0 red; 5 of 5 green
  at 4 Hz, where the old code was 4 of 5 red). ``e2e`` has now been 50 of 50
  in my last two runs.

**What this does not show.** The gate's own red cannot be replayed; the
identification rests on the identical message, the traces and the forced
runs. If ``NetworkUnavailableUiTest`` goes red again in these words, the
cause was not, or not only, this.

**Cost.** ``ToolManagerRowFocusTest``, 6 tests, about 2.3 s.

**Carried, and where.**

* After an install ends the keyboard focus is on that row's state label,
  which shows no focus ring; before, it jumped to another build's Install.
  Whether a focus with no visible indicator is acceptable is a UX finding
  for a person: it goes into unit 15's keyboard checklist as a named item,
  and to tier 1.
* ``NoManagedBuildView``'s Register button (``D-011``) is disabled while it
  holds the focus -- the same shape, not fixed; other controls disabled
  while focused inside a scroll pane were not audited. Unit 15's heuristic
  and keyboard review audits them and files what it finds.
* A row that gains its installed path still moves the rows below it by 18
  px in one frame; a press in that frame could still miss. Recorded, not
  fixed.

Unit 4d -- drop repeated PSM rows at the PIN merge (accepted 2026-11-26)
------------------------------------------------------------------------

One fresh agent, one round. Commits ``3026035`` .. ``ba19ddf`` (eleven);
brief ``scratch/p16/orch/briefs/u4d.txt``; the agent's report kept at
``_build/p16u4d/REPORT.txt``. 43 files, +4,300 lines, most of them tests.
The goldens' commit ``5aacc37`` was made with a directory pathspec; it holds
exactly the eight golden files and was not rewritten.

**What was built** (production diff read in full).

* ``PinMerger`` (``cometgui-tools``) leaves out a row that repeats an
  earlier row **of the same per-file PIN** in ``Label``, ``ScanNr``, the
  charge its ``SpecId`` names and the ``Peptide`` between the flanking
  residues; the first is kept. ``PinMergeRecord.dropped()`` lists each with
  the row it repeats. The read-back now holds the written file to the rows
  kept, and kept plus dropped to the rows read. No second merge.
* ``SearchSteps.MergePin`` calls the new ``RepeatedRows``
  (``cometgui-workflow``): the ``merge-pin`` ``stage.finished`` event
  carries ``merge.dropped-rows`` (``0`` when none) and, per row, file,
  spectrum file, scan, charge, peptide, ``SpecId``, rank, label and the kept
  row; one ``warning.raised`` event and one console warning per row (the new
  ``StepContext.warn``), in the words: *"Comet listed the same peptide,
  GGHM[15.9949]DDGGYSMNFNMSSSR, twice for one spectrum -- scan 11483 at
  charge 2 in k562_3.mzML -- with two different scores. CometGUI kept the
  first listing (rank 1) and left the second (rank 3) out before
  Percolator, so the spectrum is scored once for that peptide. Comet's own
  files are unchanged."*
* **The derived pepXML.** Only when a row is left out: ``<run>/inputs/pepxml/``
  holds a copy of every Comet pepXML (decoy files too with ``decoy_search =
  2``), each without the ``search_hit`` lines of its left-out rows
  (``PepXmlHitRemoval``). A PIN row of rank *r* is the *r*-th hit in
  document order of the query with its scan and charge, **not** the hit
  whose ``hit_rank`` is *r* (Comet's ranks tie 1, 1, 2 at scan 11483); the
  agent measured the join on every row of two real runs. Each removed hit is
  checked against its row and each copy read back before it is kept; Comet's
  source is re-hashed before and after. Directory, files and hashes are in
  the merge event.
* ``LimelightConversions`` gives the converter ``inputs/pepxml`` when the
  merge recorded drops, each copy verified against its recorded hash; a
  missing or altered copy, or an unusable record, is refused by name and
  Comet's file is never given instead. No drops, or a run made before
  revision 22, gives ``outputs/comet`` as before. The compatible rerun reads
  the searched run's record and copy. The conversion records Comet's file as
  ``pepxml`` and the copy as ``pepxml-for-converter``.

**Two choices not in the ruling's words, which I accept and put to tier 1.**

#. **The label is part of the key.** ``R-CMT-06`` names file, scan, charge and
   modified peptide. With ``decoy_search = 2`` one spectrum's target and
   decoy rows can share ``SpecId`` and residues (``K562_3`` scan 11442,
   ``IEIEIK``, on 5a's cut with 2026.03.0); the letter of the rule would drop
   that decoy. They are two candidates from two databases, not one listed
   twice, and tier 1's condition 2 lists "a decoy row" among the rows kept.
   A decoy that repeats a decoy is dropped. With concatenated decoys
   (``decoy_search = 1``, the product's fixture runs) nothing measured
   changes. **Tier 1 may want ``R-CMT-06``'s wording to name the label.**
#. **A** ``SpecId`` **that does not end** ``_<scan>_<charge>_<rank>`` **is never
   a repeat.** Only PINs Comet did not write (the stand-in tools' synthetic
   PIN) lack it; the real-binary tests go red if Comet ever stops writing it.

**What else moved, and how it stays strict** (P16-12). Every check that held
the merged PIN to the summed rows now requires the summed rows less the
repeats, **found again by its own code** (``RepeatedPinRows`` in two test
trees, the app's ``PinRepeats``, ``fixture_acceptance.py``'s ``pin_repeats``),
**and** that set equal to the run's record: ``VersionMatrixPairs``, Tier A and
B step 19, ``RealAwkwardPathRunTest``, ``RealMergeRowLossTest``,
``RealCometRunTest`` gate 3, ``RealRunUiTest``, ``CometAdapterRealBinaryTest``,
``RealIdentifiersTest``, ``RealPercolatorRunTest`` gate 5 and the acceptance
check, which gained six grading cases (32 to 38). Each also asserts no
peptide at two charges for one scan (condition 10; none seen anywhere). No
floor of ``fixture-acceptance.json`` moved; its ``top1`` text now says E5 is
history and the configuration stays. The determinism data gained one
artefact, ``comet-pepxml-for-converter`` (the copies), compared as text with
the three fields ``comet-pepxml`` already tolerates under names of their own
-- an addition that makes the suite compare more, nothing tolerated more;
tier 1 should read it (``244a984``, ``ba19ddf``). The end-to-end scenario is
back on Comet's default of five results.

**Pinned values retaken** (old, new, why; each with an independent count):

.. list-table::
   :header-rows: 1
   :widths: 34 30 36

   * - Where
     - Old to new
     - Rows left out
   * - ``CometAdapterRealBinaryTest`` (5a's cut)
     - merged 6,449 to 6,448
     - ``K562_3`` 11483 charge 2 rank 3
   * - ``PercolatorCommandRealBinaryTest``
     - PSMs 3,520 to 3,519
     - the same
   * - ``RealIdentifiersTest`` (2026.02.2, proteome's first 1,000)
     - merged 6,472 to 6,469
     - three decoy repeats
   * - ``RealPercolatorRunTest`` gate 5 (2026.02.2, fragment index) and
       ``verify-percolator-gates.sh`` control 5's expected words
     - target rows 198 to 197
     - one target repeat
   * - pair goldens, Comet 2026.02.2 (both Percolators)
     - PIN 6,670 to 6,667 (targets 3,886 to 3,884, decoys 2,784 to 2,783)
     - 11483, 10245, and decoy 10165 of ``K562_4``
   * - pair goldens, Comet 2026.03.0 (both Percolators)
     - PIN 6,670 to 6,668 (targets 3,886 to 3,884)
     - 11483 and 10245
   * - pair golden, 2026.03.0 with Percolator 3.07.1, also
     - PSMs at 1% 1,053 to 1,054; peptides at 1% 598 to 599; both selected
       digests
     - Percolator retrained on two fewer rows; the three PSMs and three
       peptides that cross the line are named in the review record

Each golden's ``REVIEW.json`` names its rows and the reproduction: the
pinned Percolator, with the product's arguments, on a merged PIN written
before the change gives the old golden exactly, and on that PIN with exactly
those rows deleted gives every new value exactly. The Percolator-only
goldens are unchanged.

**What I ran and saw**, at ``ba19ddf``.

* The production diff, and the tests that carry conditions 2, 4 and 5.
* **My injections**, each into production code with
  ``_build/p16-orch/INJECTION-IN-PROGRESS.txt`` written first, the anchor
  gone and ``sha256sum -c`` FAILED while in, restored and OK:

  .. list-table::
     :header-rows: 1
     :widths: 8 50 42

     * - #
       - Injection
       - Red
     * - J1
       - ``PinMerger``: the charge taken out of the repeat key
       - ``PinMergerTest`` 27 run, 1 failed (``notRepeatsAreKept``: the
         charge-3 row dropped)
     * - J2
       - ``PinMerger.withoutFlanks`` also strips every modification
       - ``PinMergerTest`` and ``CometAdapterRealBinaryTest``, 39 run, 3
         failed; the real-binary one: "the merge's record against the repeats
         found here ==> expected: <[k562_3_11483_2_3 repeats
         k562_3_11483_2_1]> but was: <[k562_3_11189_2_4 ..."
     * - J3
       - ``RepeatedRows``: the copy removes the **kept** row's hit (its rank)
         instead of the dropped row's -- the same peptide, so the hit check
         passes
       - ``RealRepeatedRowsTest`` and ``RepeatedRowsTest``, 17 run, 6 failed,
         on both releases: the Limelight XML's scores for scan 11483 are not
         "XCorr 0.2480, Hit Rank 1"
     * - J4
       - ``fixture_acceptance.py``: the recorded drop list never compared
         with the one it finds
       - ``check-fixture.sh --self-test-grading`` exit 7, 2 controls FAILED
         (a merged PIN keeping the repeat recorded as none; a recorded list
         that differs)

  J3 shows a limit worth knowing: the product's own check of a removed hit
  compares residues and modification positions, so removing the wrong one of
  two identical candidates is caught by the tests' score assertion, not by
  the product.
* ``bash scripts/dev-verify.sh --since c19132e --verify --mutation`` (the
  whole reactor): BUILD SUCCESS; domain 1239, provenance 709, process 286,
  results 1312, tools 1173, install 1090, params-comet 2123,
  params-percolator 68, workflow 1071, ui 849, app 601 (91 opt-in skipped),
  archtests 40; 0 failures. PIT over the changed classes of
  ``org.cometgui.tools.comet``: 217 of 218 detected (211 killed, 6 timed
  out), 99.5%; the one survivor is the pre-existing
  ``PepXmlSearchHitReader$Walk`` line 728 boundary. The agent's JaCoCo
  figures, workflow 97.34% lines and 94.51% branches (``D-017``'s 90/85),
  were not re-measured.
* ``bash scripts/verify-all-gates.sh --only
  workflow,percolator,limelight,results,pdv,provenanceui,e2e,shell,paramui,traceability,docs,flakiness,quality``,
  beside that verify: **13 passed, 0 failed, 3027 s** -- workflow 110,
  percolator 109, limelight 130, results 100, pdv 107, provenanceui 96, e2e
  50 (now at five results), shell 30, paramui 87, traceability 8 (the
  goldens' review records among them), docs 1, flakiness 44, quality 42,
  each at its floor; the four shared directories unchanged.
* ``--only hardening`` alone on a quiet tree: **35 of 35, 600 s**.
* The version matrix over the present fixture: RUN-PASSED 11, RUN-FAILED 0,
  UNAVAILABLE 14, UNVERIFIED 36, GREEN against the retaken goldens. The
  determinism suite (``--part determinism``), run after the field rename:
  GREEN, ``comet-pepxml-for-converter`` compared.
* ``check-fixture.sh`` on my own copy of the K562 pair and the committed
  FASTA (``--offline --require-committed``): exit 0, ``ok 60 RED 0``,
  GREEN; every five-result run left out the same 2 rows (6,631 to 6,629),
  found by the check and recorded by the run. ``--self-test``: exit 0, the
  identified proteins alone RED on ``psms-above-1pct [matrix]`` (2,579
  against 2,691). **For tier 1:** the committed file's smallest
  ``psms-above-1pct`` is now 2,782 (2,792, 2,793, 2,782, 2,786), so the
  margin tier 1 asked to be watched is **91**, down from 93; no floor moved.

**Cost.** ``RealRepeatedRowsTest`` about 38 s, ``RealSeparateDecoyRepeatsTest``
about 5 s, ``PepXmlHitRemovalTest`` about 3 s, the rest under 2 s; the
opt-in end-to-end tiers now search at five results.

**Carried, and where.**

* The two choices above, and the determinism artefact: for tier 1.
* The copies are recorded in ``events.log`` only, not in ``provenance.json``'s
  file list (the engine's declarations are fixed before a step runs), so the
  Provenance section's disk check does not re-verify them; the conversion
  does. For tier 1, as a limit; no requirement is broken.
* ``e2e_harness.rst``'s "Numbers from the Tier A run" are labelled as the
  one-result history and not retaken: unit 5d, which moves that fixture.
* The user pages' statement: unit 12.

Unit 5a -- the seams, first half (PARTIAL, 2026-11-14)
------------------------------------------------------

One fresh agent, one round, stopped by itself on a finding. Commits
``e88e440`` (``cometgui-tools``), ``6a2f7fc`` (``cometgui-params-comet``,
one value in ``cometgui-domain``, ``verify-param-gates.sh``), ``1984599``
(``verify-test-gates.sh``'s sandbox carries ``fixtures/``) and ``581a659``
(``docs/developer/test_fixtures.rst`` and three lines in two other pages);
29 files, +776 -275, **no production code**. Brief
``scratch/p16/orch/briefs/u5a.txt``; the agent's report is kept at
``_build/p16u5a/report-draft.txt``.

**What landed.** The real-binary tests of ``cometgui-tools`` (7 classes:
``CometIndexRealBinaryTest``, ``CometAdapterRealBinaryTest``,
``CometIndexHeaderReaderTest``, ``PepXmlSearchHitReaderRealBinaryTest``,
``RealCometFidelityTest``, ``PercolatorCommandRealBinaryTest``,
``IndependenceGuardTest``) and of ``cometgui-params-comet`` (6:
``ValidationCorpusRealBinaryTest``, ``MigratedFileRealBinaryTest``,
``IndexCompatibilityRealBinaryTest``, ``ValidationCorpusTest``,
``IndexCompatibilityRulesTest``, ``FastaDecoyRulesTest``), and
``PreRunFactValuesTest``'s one typed value, read the committed FASTA from
``fixtures/`` through a ``FixtureFasta`` helper in each module, which takes
the file's digest, size and record count from ``accessions.tsv``'s header
and types only the cut's digest.

**The cut** (ruling 2, decided by measurement): the first 500 records
marked ``identified`` in ``accessions.tsv``, in the file's order -- 392,463
bytes, SHA-256 ``c12a0261c8ae...088e``. The agent's table of alternatives is
in ``test_fixtures.rst`` (``dev-test-fixtures-moved``): no "first N records"
cut met the tests' bounds, their time and a steady Percolator together.
**I accept it for these two modules** -- their tests check that the adapters
read what the tools wrote -- **and record that it is a cut of identified
proteins alone**, for tier 1.

**The pinned values taken again** (the agent's table, from both real
binaries; each of its scripts first reproduced the old value on the old
input): the target-decoy FASTA's digest and census (2,000 / 1,000 decoys to
1,000 / 500; first decoy ``DECOY_sp|P22626|ROA2_HUMAN``); ``NumPeptides``
129,327 to 89,848 and 81,849 to 55,319; the six header files and both
``SHA256SUMS``; K562_3's PIN 3,554 / 1,807 / 1,747 to 3,543 / 1,942 / 1,601
rows / targets / decoys, K562_4's 2,918 / 1,478 / 1,440 to 2,906 / 1,578 /
1,328, merged 6,472 / 3,285 / 3,187 to 6,449 / 3,520 / 2,929; Percolator's
peptides 2,482 / 2,399 to 2,461 / 2,217; the index search's rows; the
decoy messages' "500 of 1000 records". The 42 validation verdicts were run
again on both releases and none changed. **No bound was changed.** The
spectrum-query counts (728, 607) did not move.

**Also fixed by the agent:** the test helper that builds a target-decoy
FASTA split records at every ``>``, and the committed file holds one in a
description (``DNA dC->dU-editing enzyme``); the tools and params-comet
copies split at line starts. The workflow's copy (``RealComet.decoySubset``)
is in the half not landed.

**What did not land, and why**: everything behind ``RealComet.subset`` and
``RealSearch.subset`` (16 workflow classes, the workflow's ``IndexHeaders``,
10 application classes; the harness lists of ``percolator``,
``provenanceui`` and ``workflow``). On the cut the Limelight converter
refuses the run: any FASTA holding ``P38159`` or ``Q96E39`` makes Comet
report one peptide twice at scan 11483 of K562_3 with five results per
spectrum, and converter v2.8.1 stops. That is Phase 14's open finding E5,
reached by the tests. The agent did not weaken the tests to pass it and did
not cut around the proteins; I did not dispatch the second half, because
the choice among "one result per spectrum in the tests that convert", "a
cut without the two proteins" and "settle E5 in the product" is not this
tier's. **Escalated to tier 1 with the pause handoff.**

**What I ran and saw**, at ``581a659`` (``HEAD`` then ``02850ae``, which adds
records only).

* The diff's shape and the two helpers; **the cut recomputed
  independently** (the committed FASTA's records in order, kept where the
  accession is marked ``identified``, the first 500): 392,463 bytes,
  SHA-256 ``c12a0261c8ae410cbaf7d5060e23a53c7d9a6d7f628d28422f102a09d978088e``,
  equal to the pinned one.
* **Three injections into production code the moved tests exercise**, each
  with ``_build/p16-orch/INJECTION-IN-PROGRESS.txt`` written first, anchor
  gone and ``sha256sum -c`` FAILED while in, restored and OK:

  * ``PinReader`` counts each decoy row twice:
    ``CometAdapterRealBinaryTest`` 12 run, 3 red;
    ``PercolatorCommandRealBinaryTest`` 6 run, 1 red ("expected: <84> but
    was: <168>").
  * ``CometIndexHeaderReader`` reports one peptide too many:
    ``CometIndexHeaderReaderTest`` 55 run, 7 red;
    ``CometIndexRealBinaryTest`` 14 run, 6 red.
  * ``FastaDecoyRule`` states one decoy entry too many:
    ``FastaDecoyRulesTest`` 11 run, 3 red ("... already holds 500 entries
    ... (500 of 1000 records ...").

* ``bash scripts/dev-verify.sh --since aa83b65 --verify``: BUILD SUCCESS in
  52 min 36 s; domain 1239, provenance 709, process 286, results 1312, tools
  1151, install 1090, params-comet 2123, params-percolator 68, workflow
  1051, ui 849, app 601 (91 opt-in skipped), archtests 40; 0 failures.
* ``bash scripts/verify-all-gates.sh --only
  params,tests,workflow,percolator,provenanceui,pdv,limelight,results,shell,paramui,e2e,hardening,docs,traceability,flakiness,quality``:
  **15 passed, 1 FAILED, 5891 s** -- tests 68 (5764 s), params 109, workflow
  110, percolator 109, provenanceui 96, pdv 107, limelight 130, results
  100, shell 30, paramui 87, e2e 50, quality 42, flakiness 44, traceability
  8, docs 1, each at its floor; the four shared directories unchanged.
  **The red was mine:** ``hardening``, 34 of 35, its control C -- "the
  working tree's cometgui-*/target changed" -- because I ran the reactor
  ``verify`` beside the gate run. **Rerun alone on a quiet tree:
  hardening 35 of 35 in 599 s.** A reactor ``verify`` is not run beside
  ``hardening`` again; the standing text now says so.
* Not run by me: PIT (no production Java changed). Not shown by anyone: the
  ``tests`` control red without the ``fixtures/`` copy in its sandbox (a
  second 96-minute run; the repair is four lines of ``cp`` and the control
  is green with it).

**Cost.** The moved classes got no slower by the agent's measurement (tools
65.9 to 61.3 s; params-comet 15.3 to 12.2 s). Mine: the reactor took 52 min
36 s beside a gate run, against 47 to 50 min for the three units before.

**Carried to the resume.**

* The second half of 5a, after tier 1's ruling.
* Percolator 3.07.1 with one result per spectrum is slower and unsteady on
  any input that identifies anything (2.5 to 3.5 s on the cut with one run
  of 13.0 s; the agent's figures). It bears on whatever is ruled for the
  Limelight tests and on 5b's windows.
* ``LimelightFixtures.FASTA`` is left for 5c, with the outputs it is given
  to the converter beside.
* The dated inventory in ``test_fixtures.rst`` and one dated sentence in
  ``comet_parameter_schema.rst`` still name the old cut's digest: 5e.

Unit 5a, second half -- the workflow and application seams (accepted 2026-11-27; 5a accepted)
---------------------------------------------------------------------------------------------

One fresh agent, one round. Commits ``6f41396`` (workflow), ``d10d47c``
(application), ``d3d2a13`` (a diagnostic line labelled), ``4a2a955`` (the
``percolator``, ``provenanceui`` and ``workflow`` harnesses) and ``6d1b2b5``
(``docs/developer/test_fixtures.rst``); 25 files, +545 -240, **no production
code**. Brief ``scratch/p16/orch/briefs/u5a2.txt``; the agent's report at
``_build/p16u5a2/REPORT.txt``.

**What landed.** Everything behind ``RealComet.subset`` (17 workflow
classes, the workflow's ``IndexHeaders``, ``RealComet.decoySubset`` with the
line-start split) and ``RealSearch.subset`` (10 application classes) searches
5a's cut, at five results per spectrum; the workflow's cut is 4d's
``IdentifiedOnlyCut``, the application's its one copy in ``RealSearch``, and
both helpers' documentation says *identified proteins only, NOT FOR RATES*.
``subset()`` no longer reads the whole proteome anywhere; ``proteome()`` and
its users are untouched (5b). The page's warning is replaced by tier 1's
ruling of 2026-11-26 (what the cut is, what it may and must never be used
for, why), and *Not moved* names the parts that own the rest.

**The pinned values taken again** (the agent's table; both Comet releases
run directly, each independent script first reproducing the old value on
the old input): per-file PIN rows 3,554 / 2,918 to 3,543 / 2,906; merged
6,472 to 3,543 + 2,906 - 1 = 6,448 (the one repeat, ``k562_3_11483_2_3``,
found by the tests' own code and equal to the run's record); merged targets
/ decoys 3,285 / 3,187 to 3,519 / 2,929; Percolator's peptides 2,482 / 2,399
to 2,461 / 2,217; the index searches' rows; ``separateDecoys`` 3,492 to
3,478; the decoy messages' "500 of 1000"; the target-decoy FASTA's digest
``1030b29d...``. The harnesses' expected words follow (control 1a 3,519,
control 5 903, control 3b line 3,544). No bound was changed; the spectrum
queries (728, 607) did not move; no peptide at two charges for one scan.

**Rate-like assertions** (tier 1's rule 2), the agent's list, read by me:
the finalise-results and Results-section checks compare the product's
counts with an independent count of the same file at a cut-off, which is
counting, and pin nothing; the q cut-offs and ``--testFDR`` are parameter
values; the pinned counts are regression values. None needs a rate, so
none was moved to the whole committed FASTA. No figure from the cut is
cited as how well CometGUI identifies.

**Worth knowing** (the agent's findings, checked against the diff):
``RealAwkwardPathRunTest`` still held merged to summed and passed only
because the old input repeated nothing; it now subtracts the repeats.
``RealPercolatorRunTest`` gate 5 (2026.02.2's index search without decoys)
repeats nothing on the cut, so the drop is no longer exercised in an index
search (it is in five other tests). Two retaken values cannot go red: the
line-start split (``Q6NTF7`` is not in the cut) and ``IndexHeaders``'
peptide count and protein name (no test reads them).

**What I ran and saw**, at ``6d1b2b5`` (``HEAD`` then ``eaead9c``, which
adds a checkpoint only).

* The diff: the two helpers in full, the harness changes, the page.
* **Three injections into production code the moved tests exercise**, each
  with ``_build/p16-orch/INJECTION-IN-PROGRESS.txt`` written first, the
  anchor gone and ``sha256sum -c`` FAILED while in, restored and OK:

  * K1, ``FastaDecoyRule`` states one record too many in its double-decoy
    finding, and K2, ``CometPinValidator`` one target row too few in its
    no-decoy refusal (in together; independent messages):
    ``RealDecoyBlockTest`` 3 run, 2 red; ``RealPercolatorRunTest`` 12 run, 1
    red -- "expected: <Percolator was not started: the PIN file ... holds
    903 target rows and no decoy row ...".
  * K3, ``ResultTableReader`` skips the first data row:
    ``RealRunUiTest`` 6 run, 1 red -- "the counts at the default 0.01 ==>
    expected: <[3519, 802, 2717, 0]> but was: <[3518, 801, 2717, 0]>".

* ``bash scripts/dev-verify.sh --since 5dc438c --verify`` (the whole
  reactor): BUILD SUCCESS in 51 min 33 s; domain 1239, provenance 709,
  process 286, results 1312, tools 1173, install 1090, params-comet 2123,
  params-percolator 68, workflow 1071, ui 849, app 601 (91 opt-in skipped),
  archtests 40; 0 failures.
* ``bash scripts/verify-all-gates.sh --only
  workflow,percolator,provenanceui,limelight,pdv,results,shell,paramui,e2e,docs,traceability,flakiness,quality``,
  beside that verify: **13 passed, 0 failed, 3042 s** -- workflow 110,
  percolator 109, provenanceui 96, limelight 130, pdv 107, results 100, shell
  30, paramui 87, e2e 50, docs 1, traceability 8, flakiness 44, quality 42,
  each at its floor; the four shared directories unchanged.
* ``--only hardening`` alone on a quiet tree: **35 of 35, 589 s**.
* Not run by me: PIT (no production Java changed).

**Cost** (the agent's, two runs each in a ``git archive`` copy, nothing else
running): workflow's 17 classes 254.8 to 258.3 s (+1.4%), the application's
10 classes 393.0 to 397.6 s (+1.2%) -- Percolator is slower on the cut and a
converting run now writes the merge's copies. The build grows by about 8 s.
Within the ruling that fixes the cut nothing removes it; recorded on the page.

**Carried, and where.**

* ``verify-limelight-gates.sh`` and ``verify-pdv-gates.sh`` still require the
  proteome for their Phase 00-output tests: 5c.
* The dated digest in ``comet_parameter_schema.rst`` and the dated inventory
  in ``test_fixtures.rst``; ``CometIndexCommandTest``'s invented path that
  names the proteome's file: 5e (its census must allow or rename it).

Unit 4e -- the Limelight XML's absolute paths (accepted 2026-11-27)
-------------------------------------------------------------------

One fresh agent, one round. Commits ``4b1244f`` (tools), ``f733a19``
(workflow), ``ae30c9e`` (``limelight_integration.rst``,
``provenance_format.rst``), ``f31ae72``, ``59d8435`` and ``d4a8053`` (tests);
21 files. Brief ``scratch/p16/orch/briefs/u4e.txt``; report
``_build/p16u4e/REPORT.txt``.

**What the agent measured first** (the pinned converter v2.8.1 on Phase
00's K562 files laid out as a run): the attribute is the converter's
argument array verbatim, joined by spaces; the converter resolves a
relative ``-c``, ``-p``, ``-d``, ``-o`` and ``-f`` against its working
directory; a file written from relative arguments differs from one written
from absolute arguments in the ``conversion_program`` line alone. No rule
names the attribute; ``R-PROV`` asks for the exact argument array and the
working directory. A Limelight server keeps the attribute and shows it to
the project's users.

**What was built.** ``LimelightWorkingDirectory`` (``cometgui-tools``): the
converter runs in the run's directory and every file under it is named
relative to it (``parameters/comet.params``, ``outputs/percolator/pout.xml``,
``inputs/pepxml`` or ``outputs/comet``, ``outputs/limelight/...``); a
Percolator rerun names its source run ``../<that run>/...`` only after
``Files.isSameFile`` shows that name reaches the directory physically (a
run directory reached through a symbolic link falls back to absolute
paths); a path with ``.`` or ``..`` stays as given; a name beginning ``-``
becomes ``./<name>``; anything outside the run, **the FASTA among them**,
stays absolute. ``JavaRuntime.jarCommand`` gained a working-directory
form; the old one-argument forms are unchanged. Provenance records the
argument array exactly as given, the run's absolute working directory, and
every input by its absolute path.

**The FASTA is unchanged, and why** (the brief: a choice that changes what
the product stores, copies or shows is tier 1's). The only option that
changes the argument string alone -- a path relative to the run -- is not
safe: through a symbolically linked run directory the operating system
resolves ``..`` from the physical directory, and the converter refused the
file as missing (or could read another). The others (a link, a hard link
or a copy inside the run; a bare name with one of those) change what a run
stores. **And a finding for tier 1:** whatever ``-f`` holds, the uploaded
file still carries the FASTA's absolute path, because the converter embeds
``comet.params`` (Base64, ``<configuration_file>``) and its
``database_name`` is that path (the product requires it absolute);
limelight-core keeps the file and offers it for download. The agent's
table of options O1 to O7 with their measured costs is in its report.

**What I ran and saw**, at ``d4a8053``.

* The production diff (``LimelightWorkingDirectory`` in full, the command,
  ``JavaRuntime``, the conversion's call).
* **Two injections into production code**, each with
  ``_build/p16-orch/INJECTION-IN-PROGRESS.txt`` written first, the anchor
  gone and ``sha256sum -c`` FAILED while in, restored and OK:

  * L1, ``LimelightWorkingDirectory.argument`` relativises every plain
    file, the FASTA outside the run among them:
    ``LimelightWorkingDirectoryTest`` 7 run, 4 red (e.g. "expected:
    <.../runs/r1/outputs/comet> but was: <../r1/outputs/comet>").
  * L3, ``LimelightConverterCommand`` gives ``-p`` as its absolute path
    again: ``RealLimelightConversionTest`` (the real converter) 4 run, 2
    red (``gate1ARealConversion``, ``theArgumentsNameTheRunsFilesRelativeToTheRun``,
    6 failures in the second).

* ``bash scripts/dev-verify.sh --since 5c520b6 --verify --mutation`` (the
  whole reactor): BUILD SUCCESS in 51 min 58 s; domain 1239, provenance 709,
  process 286, results 1312, tools 1185, install 1090, params-comet 2123,
  params-percolator 68, workflow 1073, ui 849, app 601 (91 opt-in skipped),
  archtests 40; 0 failures. PIT over the changed classes:
  ``org.cometgui.tools.api`` 17 of 17, ``org.cometgui.tools.limelight`` 79
  of 79.
* ``bash scripts/verify-all-gates.sh --only
  workflow,percolator,limelight,results,pdv,provenanceui,e2e,shell,paramui,traceability,docs,flakiness,quality``,
  beside that verify: **13 passed, 0 failed, 3041 s** -- workflow 110,
  percolator 109, limelight 130, results 100, pdv 107, provenanceui 96, e2e
  50, shell 30, paramui 87, traceability 8, docs 1, flakiness 44, quality
  42, each at its floor; the shared directories unchanged.
* ``--only hardening`` alone on a quiet tree: **35 of 35, 594 s**.

**Cost.** About 24 s per reactor run (``RealLimelightConversionTest`` 18.5
to 28.8 s, ``LimelightConverterRealTest`` 27.7 to 41.3 s).

**Carried, and where.**

* For tier 1: the FASTA's absolute path in ``-f`` and, whatever ``-f``
  holds, in the embedded ``comet.params``; the options measured.
* ``docs/limelight.rst`` says nothing about what the uploaded file carries:
  unit 12.
* Windows and macOS (the platform separator; a relative name across
  Windows drives falls back to absolute, untested): units 9 and 10.

Unit 5b -- the tests that cancel a search (accepted 2026-11-27)
---------------------------------------------------------------

One fresh agent, one round. Commits ``d19e941``, ``25cf716``, ``3244f48``,
``6eb6174``, ``9fe7c35``, ``11554ef`` and ``23d858b``; **no production code**.
Brief ``scratch/p16/orch/briefs/u5b.txt``; report ``_build/p16u5b/REPORT.txt``.

**What landed.** ``RealCancellationTest``, ``RealCancelUiTest`` and the
cancelled runs of ``ProvenanceSectionUiTest`` and ``RealProvenanceGateTest``
search the **whole committed FASTA** (held to ``accessions.tsv``'s pins), one
thread, made to last by **one setting**, ``search_enzyme_number = 0`` (no
enzyme rule): code-built searches set it on the model, the two GUI tests
choose it in the Essentials view, and every test holds the ``comet.params``
Comet was given to it. ``RealComet.proteome()`` is gone;
``RealSearch.proteome()`` stays for the Tier A and B applications (5d). The
``provenanceui`` harness no longer requires the proteome. ``cancel-comet``
searches the fixture's first spectrum file against the committed FASTA,
cancels on Comet's "Load spectra:" line (before, one second into the
process, before spectra were loaded) and now also requires the ``run-comet``
step to end CANCELLED -- without that check the old measurement stayed green
when Comet had already finished (the agent's LATE injection). ``RealCancelUiTest``
now also requires Comet's exit status to be non-zero: its stepper shows
"Cancelled" even when Comet finished.

**The window** (Comet 2026.03.0 run directly, one thread, from "Load
spectra:" to Comet's own exit, five runs unconfined and five under
``taskset -c 0-1``): the whole proteome 30.3 to 30.5 s before; the chosen
setting 29.07 to 29.25 s unconfined and 29.05 to 29.71 s on two cores. The
tests deliver the cancel 0 to 11 ms (code-built) and 281 to 347 ms (GUI)
after the trigger, so the shortest window is 84 times the slowest delivery.
At one thread the confinement changes nothing.

**The** ``cancel-comet`` **threshold**, taken again by the recorded procedure
(two full runs of the suite, the rule over the slower): **500 to 130 ms**,
tighter; only that row's baseline was retaken, with a ``retaken`` record
(date, commit, load, why).

**Rule 6 is not met, and I accept it.** The four classes take 92.6 s against
91.6 s (+1.0 s, four runs each): each GUI test makes one more Essentials
choice, and the ruling requires the search to last *by settings*, which in
a GUI test is an entry. The only one-entry alternative measured
(semi-specific) gives a 12.4 s window and costs the same entry. Recorded
for tier 1 with the phase's other test-time growth.

**What I ran and saw**, at ``23d858b``.

* The diff's shape and the two helpers; the threshold row against its rule.
* **Injection M1, into production code** (``StepContext.requestCancellation``
  marks the step cancelled and asks no running invocation to stop; the
  injection file written first, the anchor gone, ``sha256sum -c`` FAILED
  while in, restored and OK): ``RealCancellationTest`` 1 run, 1 red
  ("expected: <CANCELLED> but was: <SUCCEEDED>"); then the application's
  three classes: ``RealProvenanceGateTest.cancelledRun`` (4 failures),
  ``ProvenanceSectionUiTest.aCancelledRun`` (4 failures) and
  ``RealCancelUiTest`` ("Comet's exit status: stopped by the cancellation
  ... expected: not equal but was: <0>"), all red. (A first attempt at this
  injection did not apply; I stopped the test run it had started before it
  reported anything, and made the injection again by line.)
* ``run-performance.sh --check-doc``: OK; ``--self-test``: OK, 35 cases;
  ``--part fixture --only cancel-comet`` on my own fixture copy: PASS, five
  samples, median 45.8 ms (38.9 to 56.3) against 130 ms.
* ``bash scripts/dev-verify.sh --since 2f96cc8 --verify`` (the whole
  reactor): BUILD SUCCESS in 51 min 56 s; domain 1239, provenance 709,
  process 286, results 1312, tools 1185, install 1090, params-comet 2123,
  params-percolator 68, workflow 1073, ui 849, app 601 (91 opt-in skipped),
  archtests 40; 0 failures.
* ``bash scripts/verify-all-gates.sh --only
  workflow,percolator,provenanceui,limelight,pdv,results,shell,paramui,e2e,docs,traceability,flakiness,quality``,
  beside that verify: **13 passed, 0 failed, 3023 s** -- workflow 110,
  percolator 109, provenanceui 96, limelight 130, pdv 107, results 100, shell
  30, paramui 87, e2e 50, docs 1, traceability 8 (with the performance
  data's self-test), flakiness 44, quality 42, each at its floor; the shared
  directories unchanged. I did not run ``pipeline`` (its one red is the
  upstream release below, which the agent saw and I confirmed at the
  source).
* ``--only hardening`` alone on a quiet tree: **35 of 35, 596 s** (its
  "no polite stop" control still red on its defect).

**Found, and where it goes.**

* ``RealProvenanceGateTest$FailedAndCancelled.failedRun`` **is red on two
  CPUs**, at ``2f96cc8`` too (the agent's runs under ``taskset -c 0-1``): with
  four threads on two cores the engine runs the two Comet invocations one
  after the other, ``k562_3`` completes, the damaged file fails, and the
  record marks ``k562_3``'s completed outputs partial. A two-core runner
  would see it. **Unit 4f** (P16-13).
* **Upstream Percolator published** ``rel-4-00`` **(2026-11-19) and**
  ``rel-4-00-01`` **(2026-11-20)**, which ``manifests/tools.json`` does not
  record, so the ``pipeline`` control's real manifest verification is red
  (``R-TEST-08`` (c), as designed). I confirmed the two releases on the
  GitHub API. Adopting them, or recording them as not adopted with a reason,
  is a choice about what the product offers: **for tier 1**. Until then the
  ``pipeline`` control is red for a reason outside the tree.
* ``run-performance.sh --help`` still says "D-006's CI fixture is OPEN":
  unit 7, with the other stale ``D-006`` wording.

Unit 4f -- a failed run's record on two cores (accepted 2026-11-27, after tier 1's ruling)
------------------------------------------------------------------------------------------

One fresh agent, one round, about 14 minutes. Brief
``scratch/p16/orch/briefs/u4f.txt``; report ``_build/p16u4f/REPORT.txt``,
evidence under ``_build/p16u4f/runs/``. **Nothing committed; no production,
test or page changed.** The agent stopped under the brief's stop rule: the
specification does not say which of two readings is right, and the choice
is about what the product records and shows. **For tier 1.**

**What it measured** (``RealProvenanceGateTest``, every class, 17 tests;
64 CPUs, load 0.1 to 3.0): under ``taskset -c 0-1`` red 5 of 5 (one
failure, ``failedRun``, three assertions); under ``taskset -c 0-3`` red; under
``taskset -c 0-7`` and unconfined green (5 of 5 unconfined). With fewer than
eight cores ``ConcurrencyBound`` (``max(1, min(2, cores/4, 4))`` at four
threads) runs the two Comet invocations one after the other: ``k562_3``
completes with exit 0, then the damaged file fails with 134. With eight or
more both start, the damaged file fails at 0.18 s and ``k562_3`` is stopped
(exit 143). **In both orders the record marks all four outputs partial**,
and the view and the warnings say the same; only the invocation records
differ, and the test derives its expectation from them. Every 2- to 4-core
runner is therefore always red.

**The mechanism**, read by me: ``RunExecution`` records every existing
declared output ``PARTIAL`` when the *step* did not succeed
(``cometgui-workflow/.../engine/RunExecution.java``, the ``status`` choice
after ``recordSucceeded``); nothing links a declared file to the invocation
that wrote it.

**Why the rules do not decide it.** ``R-PROV-01`` ("Partial files from
failed or cancelled stages ... shall be marked partial") does not say
whether a whole file written by an invocation that exited 0 is one when its
stage failed; the Comet stage is the whole stage (``R-CMT-05``); *Cancellation
and recovery* marks outputs partial for cancelling only; ``R-CMT-05``'s
"concurrency shall not change ... the recorded provenance" leans to the
stage reading without settling it. The project holds **both** readings:
*per stage* (what the product does) -- Phase 08's P8-12 ("``partial`` when
the stage did not finish"), ``workflow_engine.rst``, ``docs/provenance.rst``,
``WorkflowEngineRunTest.anOutputMissingDespiteExitZeroFailsTheStepAndItsOtherOutputsArePartial``,
``RunFailurePathTest.cometExitsZeroWithoutAPin`` (release-critical: two
exit-0 pepXMLs "partial because its step failed"); *per invocation* (what the
test expects) -- ``failedRun``, ``testing.rst``'s gate-4 row ("exactly the
outputs of the stages that did not complete"), and the ``ProvenanceStatus``
documentation ("partial: the artefact exists but is not whole"). Applied to
the runs those workflow tests make, the gate test's rule contradicts them.

**The retry path** is the same in both readings (the agent's reading of
``ReuseValidator`` and ``recordSucceeded``): a failed Comet step records no
success, so a retry searches every file again; a file marked complete from
a failed stage cannot be reused wrongly. A hazard of the per-invocation
reading: an invocation that never started in the failing attempt can leave
an earlier attempt's file on disk, which must not be recorded as this
attempt's complete output.

**The options, for tier 1** (the agent's, which I checked against the code
and the documents):

* **A. Per stage, as the product is.** ``failedRun``'s rule becomes "every
  output of a Comet step that did not succeed is partial, whatever its
  invocation's status", keeping its invocation-status and exit assertions;
  an engine test of both orders with a fixed core count; ``testing.rst``'s
  gate-4 row and the ``ProvenanceStatus`` wording brought into line. No
  production change; no run made before is affected. Small.
* **B. Per invocation.** Each declared output linked to its invocation; an
  output partial unless its invocation completed *in this attempt*; the two
  workflow tests, the run-outcome wording, the user and provenance pages
  changed. Medium, with every section harness, ``e2e`` and ``hardening``.

The agent recommends A. I make no choice: the brief's stop rule, and tier
1's instruction not to proceed on a recommendation.

**What I ran and saw myself:** the class once under ``taskset -c 0-1``
(``_build/p16-orch/u4f/orch-2cpu``): 17 run, 1 failure, ``failedRun``,
"partial in the record: [k562_3 completed, damaged failed] ==> expected:
<[output pepxml damaged.pep.xml, output pin damaged.pin]> but was:
<[output pepxml k562_3.pep.xml, output pin k562_3.pin, ...]>". I read the
status choice in ``RunExecution``, P8-12 in ``handoffs/PHASE-08-worklog.rst``,
``RunFailurePathTest``'s "partial because its step failed" and
``testing.rst``'s gate-4 row: each says what the report says. ``git status``
clean; no ``INJECTION-IN-PROGRESS.txt``.

**Other tests whose record could depend on overlap** (each run once by the
agent under ``taskset -c 0-1``): ``ProvenanceSectionUiTest`` 5 of 5 green
(its failed run is one thread, so two files overlap even on two cores, and
it asserts only the damaged file); ``RealRunUiTest`` 6 of 6 (accepts either
invocation as the one named); the workflow engine tests use a fixed core
count, 18 of 18. Only ``failedRun`` is red on two cores.

**A correction to this log:** the 4f row and 5b's finding cite
``R-PROC-03``, which is bounded log capture. The rules in question are
``R-PROV-01``, ``R-CMT-05`` and *Cancellation and recovery*.

**Round 2 and round 3 -- accepted at** ``5166549``. Tier 1 ruled
**option A** (specification revision 24, ``R-PROV-01``: every output of a
step that did not succeed is ``partial``; each invocation's own status and
exit stay in the tool record), with four conditions (the brief, *Tier 1's
ruling on unit 4f*). Two fresh agents, one after the other. Round 2
(``e403a9e``, ``3428a4e``, ``32f5bd4``, ``bd9231e``;
``_build/p16u4f/REPORT-2.txt``): ``failedRun`` takes its expectation from
``run-comet``'s state and still asserts each invocation's own status and
exit; ``FailedStepRecordTest`` (``cometgui-workflow``) forces both orders at
a fixed bound (cores 4 and 8 at four threads; the overlapping order made by
the fake's ``write-then-hang`` and a pid handshake, no sleep) and holds the
file records identical while the invocation records differ;
``testing.rst``'s gate-4 row, ``docs/provenance.rst`` (a plain *What
partial means*), ``provenance_format.rst``, ``workflow_engine.rst`` and the
``ProvenanceStatus``/``FileRecord`` javadoc brought to revision 24. It
stopped on one production string; round 3 (``c46c7b5``, ``5166549``;
``REPORT-3.txt``) changed the Provenance section's explanation of a partial
file from "incomplete: the stage that wrote it did not complete" to **"not
to be used as a result: the step that wrote it did not succeed"** (my
wording, from ``R-PROV-01``'s sentence, under condition 3), with its two
pinning tests and two pages. **No other production change**; javadoc only
in ``cometgui-provenance``. Test time added: about 1 to 2 s
(``FailedStepRecordTest``).

The agents' runs: ``RealProvenanceGateTest`` 17 of 17 green five times
each under ``taskset -c 0-1``, ``0-3`` and unconfined (the serial order seen
confined, the overlapping one unconfined; all four outputs partial in all
15); their own injection ("stem") red in the engine test and, on two
cores, in ``failedRun``.

**What I ran and saw myself.**

* The diff of all four round-2 commits and both round-3 commits; nothing
  outside the scope; no gate, threshold or floor touched.
* **Injection O1, production** (``RunExecution``: a failed step's output is
  ``PARTIAL`` only if the file is empty -- the "partial means not whole"
  reading; injection file first, the anchor gone, ``sha256sum -c`` FAILED
  while in, restored OK): ``FailedStepRecordTest`` 1 run, 1 red ("serial:
  every output of run-comet partial ==> expected ... k562_1.pep.xml
  partial"); ``RealProvenanceGateTest`` under ``taskset -c 0-1`` 17 run, 2
  red -- ``failedRun`` ("partial in the record: [k562_3 completed, damaged
  failed]; run-comet FAILED ==> expected: <[all four]> but was: <[output
  pin damaged.pin]>") and ``cancelledRun``.
* **Injection O2, production** (``ProvenanceTexts``: "did not complete" for
  "did not succeed"): ``ProvenancePaneTest``, ``ProvenanceViewModelTest``
  34 run, 2 red (``everyControlIsNamed``, ``everyPart``). Restored OK.
* After both restores, ``FailedStepRecordTest`` and ``RealProvenanceGateTest``
  under ``taskset -c 0-1`` twice: 18 run, 0 failed, each time.
* ``bash scripts/dev-verify.sh --since 3daf136 --verify`` (the whole
  reactor) at ``f1cfb4d``: BUILD SUCCESS in 51 min 45 s; domain 1239,
  provenance 709, process 286, results 1312, tools 1185, install 1090,
  params-comet 2123, params-percolator 68, workflow 1074, ui 849, app 601
  (91 opt-in skipped), archtests 40; 0 failures.
* Beside it, ``--jobs 4 --only`` e2e, shell, paramui, results, pdv,
  limelight, provenanceui, workflow, percolator, docs, traceability,
  flakiness, quality: **13 passed, 0 failed, 3057 s** (provenanceui 96, e2e
  50, each at its floor). ``hardening`` not run: its harness injects into
  files this unit did not change (checked by grep). ``pipeline`` not run;
  it was red on Percolator 4.00 (unit 4g).
* ``scripts/ci/docs-build.sh`` green after my last log change.

**Noted, not changed:** the ``provenanceui`` control 4a's pattern matches
``failedRun``'s words only when the invocations overlap; it still bites
through ``cancelledRun`` (round 2's run of its defect: both red).

Unit 4g -- Percolator 4.00 and 4.00.01 recorded as not adopted (accepted 2026-11-27)
-------------------------------------------------------------------------------------

One fresh agent, one round. Commits ``33cf0f7``, ``625845a``, ``3c67704``;
brief ``scratch/p16/orch/briefs/u4g.txt``; report ``_build/p16u4g/REPORT.txt``.
No Java, POM, ``manifests/tools.json`` or ``manifest_verify.py`` change.

**What landed.** Two entries in ``scripts/ci/manifest/not-adopted.json``
(``percolator/percolator`` ``rel-4-00`` and ``rel-4-00-01``, dated
2026-11-27), each reason carrying the owner's four facts, checked by the
agent at their sources on GitHub's API: the owner's decision; no XML output
(``src/ChangeLog`` at ``rel-4-00``, line 26: "-Q/--pepxml-output has
written nothing since the XML output was removed"), so never the Limelight
converter; changed SVM training (the ``rel-4-00`` release notes: "default
results differ slightly from 3.09"); to be revisited after the release.
**A self-test gap closed:** the manifest self-test stayed green with the
40-character reason rule removed (every placeholder is also shorter than
40), so two boundary cases were added (39 characters refused, 40 honoured)
and the ``manifest`` control's floor raised **30 to 32** (a raise, recorded
in its floor history). The placeholder set is an equivalent mutant (made
redundant by the length rule); left, as the verification's rules are not
the unit's. ``testing.rst`` records the two entries and 32 cases. The
list's comment and the verifier's docstring keep "Empty is the correct
state" -- they state the aim, not the content; left as they are.

**What I ran and saw myself** (at ``3c67704``):

* The diff: the two entries, the two self-test cases, the floor and its
  history, the page. Nothing else.
* ``nightly-manifest-verify.sh`` on the committed list, real manifest,
  network: exit 0, both releases "seen, deliberately not adopted", then
  "VERIFIED -- all 63 record(s) and member(s) match upstream". On a copy
  with the first entry's reason ``TBD``: exit 2, "the reason 'TBD' is
  missing, a placeholder or shorter than 40 characters".
* **Injection, production script** (``manifest_verify.py``: the length rule
  off by one, ``< MIN_REASON_CHARS - 1``; injection file first, ``sha256sum
  -c`` FAILED while in, restored OK): the self-test exit 7, "FAIL  a
  not-adopted entry whose reason is 39 characters ... expected exit 2, got
  0", 1 of 32. Restored: 32 of 32.
* ``--jobs 4 --only`` pipeline, manifest, docs, traceability, flakiness,
  quality, workflows: **7 passed, 0 failed, 1799 s** (pipeline 31 steps in
  1685 s, manifest 32). Then ``--only hardening`` alone: 35 of 35, 600 s.

**The** ``pipeline`` **control is green from here on.** Lines earlier in this
log that say it is red on Percolator 4.00 are history.

**For unit 12** (the agent's note): ``docs/percolator.rst`` calls 3.09 "the
newest"; it should say the newest CometGUI offers, and that 4.00 and 4.00.1
exist upstream and are not offered in this release.

Unit 5c -- Phase 00's search outputs made again against the committed FASTA (accepted 2026-11-27)
----------------------------------------------------------------------------------------------------

Two fresh agents, one after the other. **Round 1** (18:44-19:12) stopped
with its context short at a clean point: ``06ac58a`` (the script and the
fetcher), ``15c13fb`` (tools pins, six tests red), ``029c929`` (results,
``PROVENANCE.txt``, ``WEIGHTS-SUMMARY.txt``), ``f7ff2b4`` (the page),
``3079e8d`` (ui), ``30a0019`` (workflow, app); report
``_build/p16u5c/REPORT.txt``. **Round 2** (19:13-21:30, brief
``scratch/p16/orch/briefs/u5c-2.txt``) finished it: ``8b59c3a`` (the six
tests' successors), ``4b598cb`` (the pdv and results harnesses),
``5cdd6b7`` and ``588530e`` (the words), ``a32a7ae`` (the page),
``0a9409a`` (two pins its gate run found), ``da3022c`` (the list of tests
that need the outputs); report ``_build/p16u5c/REPORT-2.txt``. Nothing
rejected. No production Java changed.

**What landed.** ``run_scientific_path.sh`` searches the committed FASTA
(``bd252b62...``, 3,698 records), held to the accession list by
``fixture-fasta.sh describe --fasta``; any other FASTA refused (exit 2)
unless ``--any-fasta``; the spectra checked by SHA-256 even with
``--skip-fetch``; each tool's version banner checked; step 1 fetches the
spectra only (``fetch_ephemeral_input.py --spectra-only``: UniProt's
``current_release`` no longer serves the pinned proteome). Tool versions,
``comet.params`` (only ``database_name`` replaced, as before;
``num_output_lines = 5``) and steps unchanged. The outputs were made again
once (exit 0): 6,638 PIN rows (3,903 target, 2,735 decoy); 1,117 of 3,903
PSMs and 666 of 2,891 peptides at 1%. **No** ``R-CMT-06`` **repeat** in
either PIN by revision 23's key, and none at two charges, so tier 1's drop
ruling did not apply and the script drops nothing (its header says so, and
that converter v2.8.1 would refuse a run with one). No too-few-negatives
warning at five results. Every pinned digest and count in the five modules
and in the ``pdv`` and ``results`` harnesses taken from the new files, each
count by the product's reader and an independent count (the page's table).
The old outputs renamed once to ``scratch/scientific-path.whole-proteome/``
(18:49:08Z) and kept until now. **34 test classes fail, and none skips,
without** ``scratch/scientific-path`` (tools 17, results 7, ui 2, workflow
4, app 4), listed with their counts in ``test_fixtures.rst``; on a runner
``maven-verify.sh`` would meet all 34. A remade directory matches the
tables' digests, not the XML files' (dates and paths).

**Successors** (the agent's choices, by each original's rule):
``UnrepresentableTest`` and ``PdvControllerRealPdvTest``'s ``OTHER`` read
only ``K562_3``'s files: ``_3 11800_3_1``; ``PdvMzTabExporterRealTest`` and
pdv controls 6a, 6b, 7a: the first row of ``psms.target.txt``,
``_4 10162_3_1``. **Two the agent put to me, confirmed:**
``PdvControllerRealPdvTest``'s shared spectrum (no rule written beyond the
properties it exercises; the first ``_3`` spectrum with five target PSMs,
ranks 1 and 2 unmodified and one other rank carrying exactly one oxidised
M: ``11707 z3``) -- confirmed, because those properties are what the
constants test and the old choice satisfied the same rule; and the added
``_4`` decoy row in ``PdvMzTabRealPdvTest`` (the first and last decoy rows
are now both ``_3``'s) -- confirmed, a sample added and none removed.
``LimelightUploadLeakTest``'s bound (more than 12,000,000 bytes, under the
old 12,797,113-byte file) became "more than the file's own size", which
is stronger.

**What I ran and saw myself** (at ``da3022c``; host load 1.5-7 on 64
cores):

* The diff: the script and fetcher in full; the harness diffs in full
  (``verify-pdv-gates.sh`` 6a-6e, 7a-7c, 8a, 8b, 5b; ``verify-results-gates.sh``
  7a, 7b -- 7a's two values are in the ratio sqrt(3/2), the sample and the
  population SD over three splits, as the control intends); the test diffs
  of the upload, leak, export-table and limelight-port tests and
  ``CanonicalScenario`` (a comment). No assertion removed or made a range.
* ``sha256sum -c`` of all 95 new outputs against
  ``_build/p16u5c/new.SHA256SUMS``: OK. My own counts (awk): 3,903 target
  PSMs, 1,117 at q <= 0.01; 2,891 peptides, 666; 2,735 decoy PSMs, 10; the
  first row ``_4 10162_3_1`` (2.63919, 0.000835527, 1.20337e-07). My own
  repeat count (Python, revision 23's key, flanks stripped): 3,631 and
  3,007 rows, 0 repeats, 0 at two charges.
* **The refusal:** the committed FASTA with one residue changed (one byte),
  ``FASTA=`` that copy, ``--skip-fetch``: ``describe: FAILED ...``,
  ``REFUSED``, exit 2.
* ``verify-test-gates.sh`` quotes none of the moved values (``git grep``
  of the old counts and scores: nothing), so ``--only tests`` was not run.
* **Injections, production code** (``_build/p16-orch/INJECTION-IN-PROGRESS.txt``
  first; ``sha256sum -c`` FAILED while in, OK restored):
  ``PercolatorXmlPsms.psmIds()`` dropping the last id -- 
  ``PercolatorXmlPsmsTest`` 5 of 12 red, "expected: <3903> but was:
  <3902>", "<6638> ... <6637>", "<6630> ... <6629>"; ``WeightsSummary``'s
  mean absolute weight scaled by 1.001 -- ``WeightsSummaryIndependentTest``
  7 of 7 red (``lnrSp mean |w| ==> expected: <0.3606666666666667> but
  was: <0.3610273333333333>``). (``WeightsExportTest``, 10, stayed green under the
  second: it does not export the mean.)
* ``--only pdv,limelight,results,workflow`` (four at once): **4 passed, 0
  failed, 1183 s** -- pdv 107 controls, limelight 130, results 100,
  workflow 110 (the agent's counts).
* ``dev-verify.sh --verify --since a0afc6e`` (the whole reactor):
  exit 0, BUILD SUCCESS, 49:05 min; from the Surefire reports (tests,
  failed, skipped): domain 1213/0/0, provenance 708/0/2, process 285/0/0,
  results 1311/0/0, tools 1185/0/1, install 1090/0/2, params-comet
  2118/0/0, params-percolator 68/0/0, workflow 1071/0/0, ui 843/0/0, app
  601/0/91 (the opt-in end-to-end classes), archtests 40/0/0.

The agent's own runs also covered shell, paramui, percolator, provenanceui
and e2e (50) after the last change they read; I did not repeat them (the
only change they read since is a comment in ``CanonicalScenario``).
**Test time:** about 20-30 s removed (the Limelight classes read a 12%
smaller XML); none added.

**Placed by me:**

* the three production comments still quoting Phase 00's old counts
  (``ResultStores.java:46``, ``LimelightQValueCutoff.java:37``,
  ``PercolatorXmlPsms.java:47-49``) -- **unit 5e**, the words;
* ``test_fixtures.rst`` cites the independent counters under
  ``scratch/p16/u5c/bin/``, which is not in the repository -- **unit 5e**
  commits them where the page can point (or describes each so it can be
  redone), with whatever the ``quality`` control asks of a committed
  script;
* ``verify-test-gates.sh``'s preflight checks only
  ``scratch/scientific-path/percolator-3.07.1`` though the tests read
  ``comet/``, ``limelight/``, ``corrupt/`` and ``percolator-3.09`` too --
  **unit 7**, with the tools a runner needs to run the script (already
  placed there);
* the pdv, limelight and e2e harnesses still requiring
  ``scratch/fixture/UP000005640_9606.fasta`` -- **unit 5e**'s no-proteome
  proof, as its row already says.

**Accepted 2026-11-27 at** ``da3022c``. ``scratch/scientific-path.whole-proteome/``
removed by me after acceptance (22:45), so nothing can still read it.

Unit 5d -- one fixture, its fetch, and what is graded against it (PARTIAL, 2026-11-28)
--------------------------------------------------------------------------------------

One fresh agent, one round, brief ``scratch/p16/orch/briefs/u5d.txt``;
report ``_build/p16u5d/REPORT.txt``. Commits ``829d762`` (the fetch
script), ``7e370c5`` (the tiers, ``verify-e2e-gates.sh``, the suites'
refusal messages), ``e0d8325`` (three messages wrapped), ``fd42159`` (the
four pair goldens and their review records), ``7153130`` (the page and
``traceability-map.toml``). **Tasks 1, 2, 3, 5 and 6 are accepted at**
``7153130``. **Task 4 -- the performance baseline and the fixture's
thresholds -- is stopped and with tier 1** (*Blockers escalated*, the fifth
orchestrator): nothing of it is committed; ``performance-data.json`` is as
it was, and every measurement passes against it today.

**What landed.** ``scripts/fixtures/fetch-fixture.sh`` (with
``fetch_fixture.py``; ``fetch``, ``verify``, ``self-test``) makes the one
fixture directory, ``scratch/fixture-ci`` by default and never under
``fixtures/``: the two K562 mzML files fetched by SHA-256 from the pinned
crux-toolkit commit through ``fetch_ephemeral_input.py --spectra-only``
(its pins stay the only copy), kept as served (the fixture digest and
every reader's pin are over the served bytes; each reader makes its own LF
copy), and the committed FASTA copied beside them and held to the
accession list. Fixture digest ``1d530d5b...4f26``, as the inventory
predicted. The Tier A and Tier B applications, ``verify-e2e-gates.sh``
(its control 5p's expected diagnostic now names the trimmed FASTA, its
meaning kept), the matrix, the determinism suite and the performance runs
read it; their refusal messages name the fetch script, not "D-006 is
open". **The four pair goldens** were taken once over the new fixture and
the old ones removed in the same commit; each review record explains every
difference by the change of FASTA (4,293-4,294 rows gone: candidates whose
proteins left, 8 targets listed again as decoys, one I/L twin; 4,255 new:
those 9 and candidates moved into the freed places; 2,374 common rows with
identical XCorr) and unit 4d's drop (two target repeats dropped by both
Comets); a control run over the old fixture at the same commit gave the
old goldens exactly. PSMs at 1% rose (e.g. 03.0/3.07.1 1,054 to 1,093);
merged PIN rows 6,629. The synthetic-PIN goldens did not move. The matrix
advisories still hold. ``test_fixtures.rst`` says ``D-020`` was decided
(option A) and why the warning appears. P16-12's strict merge check
unchanged and green in every pair run.

**What I ran and saw myself** (at ``7153130``; load 2-3 on 64 cores):

* The diff: the goldens' and records' diffs, the harness, the suites'
  messages, the fetch script's interface and its self-test cases.
* **My own fetch** into ``_build/p16-orch/5d/fx`` from the network (two
  downloads, 11,098,328 and 9,416,326 bytes, 0.6-0.7 s each): exit 0,
  fixture digest ``1d530d5b...4f26``; both mzML files byte-identical to
  ``scratch/fixture-ci``'s; the FASTA identical to the committed one.
  ``fetch-fixture.sh self-test`` on it: exit 0, 12 cases ok.
* ``check_goldens.py``: "OK -- 7 golden file(s), every one covered by a
  reviewed explanation".
* **Injection, production code** (``PinMerger``: the repeat drop disabled,
  ``if (repeat.isPresent() && repeat.get() == null)``; recorded in
  ``INJECTION-IN-PROGRESS.txt`` first; ``sha256sum -c`` FAILED while in,
  OK restored): ``run-matrix.sh --part pairs`` over my fixture **RED**,
  RUN-FAILED 4 of 4 pairs, "the merged PIN holds exactly the rows of the
  per-file PINs less the repeats the run recorded, found again here ...
  expected: <[20100614_Velos1_TaGe_SA_K562_3_11483_2_3 repeats ...". Restored:
  ``--part all`` **GREEN**, RUN-PASSED 11, RUN-FAILED 0.
* ``--only e2e,traceability,docs``: e2e **50 controls** passed (1257 s;
  its 5p log names ``uniprot-human-2026_02-k562-subset.fasta``),
  traceability passed (the review rule over the new goldens); docs failed
  on **my own** work-log edit (a heading underline one short), fixed, and
  ``docs-build.sh`` green after it.
* ``dev-verify.sh --verify --since 8629ae7`` alone (the whole reactor):
  exit 0, 48:49 min; Surefire (tests, failed, skipped): domain 1213/0/0,
  provenance 708/0/2, process 285/0/0, results 1311/0/0, tools 1185/0/1,
  install 1090/0/2, params-comet 2118/0/0, params-percolator 68/0/0,
  workflow 1071/0/0, ui 843/0/0, app 614/0/91, archtests 40/0/0.
* ``--only hardening`` alone: the first run went red on control C because
  **I** edited the handoff while it ran ("the working tree changed during
  the run"); rerun untouched: **35 of 35 controls**, 594 s, load 1.9-2.8.

The agent's own batch also covered flakiness, quality, workflow, results,
percolator, pdv, limelight, provenanceui and pipeline (12 of 12) at
``7153130``; I did not repeat them. The matrix is faster on the trimmed
FASTA (pair runs 7-10 s from 13-15 s; determinism 231 s from 360 s; e2e
1257-1283 s from 1348 s); no reactor test moved.

**Placed by me, from this unit:**

* ``testing.rst``'s stale text (the run commands with
  ``COMETGUI_MATRIX_FIXTURE=scratch/fixture``; "a D-006 CI fixture adds
  goldens beside the local fixture's"; "D-006's CI fixture is open") --
  **unit 5e**;
* ``testing.rst`` says old review records stay as history, while
  ``check_goldens.py`` refuses a record naming a removed golden (the agent
  followed the checker; the old records are in git at ``5aacc37``) --
  **unit 5e** brings the words to the checker; tier 1 should read it;
* the GUI tests' ``RealSearch.spectra`` still reads ``scratch/fixture``'s
  (identical) mzML files -- **unit 5e**, with the no-proteome proof;
* the ``scripts/ci`` stubs and ``nightly.yml`` that still say ``D-006`` is
  open -- **unit 7**, which wires the fixture into CI and is the first unit
  to touch ``scripts/ci/``, so **tier 1's not-adopted wording lands in
  unit 7** too;
* task 4 -- after tier 1's ruling, a fresh agent (unit 5d, round 2).

Unit 5d, round 2 -- task 4, the performance retake (accepted 2026-11-28; 5d accepted)
-------------------------------------------------------------------------------------

One fresh agent, brief ``scratch/p16/orch/briefs/u5d-2.txt`` (the owner's
ruling of 2026-11-28 and its five conditions verbatim); report
``_build/p16u5d2/REPORT.txt``. Commits ``62860fb`` (``percolator-fixture``),
``20922c2`` (``gui-heap-peak``; ``comet-fixture``'s row), ``0542f49`` (the
words). No production, ``performance.py``, harness or ``scripts/ci/``
change. Nothing rejected.

**What landed.** One full run at ``ea5f82d`` over ``scratch/fixture-ci``
(2026-11-28 13:28 UTC, 531 s, load mean 3.3, max 10.3; every row PASS or
INFO against the data as it stood), ``propose`` over it. **percolator-fixture:
4.5 to 5.0 s** -- median 2.518 s, slowest 2.584 s, the rule's exact figure
5.036 s, recorded rounded down; the rationale names the new input (the
merged PIN of a search against the committed trimmed FASTA, fixture
``1d530d5b...``), both medians with their dates (2.50 and 2.52 s new and
2.34 s old, all at ``fd42159`` on 2026-11-27; 2.52 s on 2026-11-28; 2.14 s
of 2026-11-06), that no product code changed between them (``git diff
--name-only fd42159 ea5f82d``: documents only), and the owner's approval of
2026-11-28; ceiling 30 s. **gui-heap-peak: 16 to 9.7 MiB** -- median 4.853,
slowest 5.353, exact 9.706; noise check with 32 busy loops (load mean 25.9,
container busy 33.8): 3.71 to 5.89 MiB, a quarter above the slowest is 7.36,
under the figure, so no raise; three quick runs on the quiet host 3.91,
4.03, 3.95 MiB. Rows ``percolator-fixture``, ``comet-fixture`` (2.434 s,
informational) and ``gui-heap-peak`` carry a ``retaken`` block in
``cancel-comet``'s form; the agent's reds: a 4 s park after Percolator
exits, 6.53 s (N=2); a 4 MiB array kept per open disk table, 12.0 MiB (N=2),
which the old 16 MiB would have passed; each green restored.
``testing.rst``'s performance section and ``test_fixtures.rst``'s row
updated.

**What I ran and saw myself** (at ``0542f49``; load 0.5-3 on 64 cores):

* The diff, and a program over the data against ``ea5f82d``: ``schema``,
  ``about``, ``parameters``, ``measurements`` (ceilings, repeats), the
  profile's ``match`` and description unchanged; **exactly two thresholds
  changed** (``gui-heap-peak`` 16 to 9.7, ``percolator-fixture`` 4.5 to
  5.0) and exactly three baseline rows; the baseline's top-level record
  unchanged. The rule figures recomputed by me from the stored baseline rows:
  max(5.036, 3.876) and max(9.706, 8.03), so 5.0 and 9.7 round down.
* **My own injections, production code** (recorded in
  ``_build/p16-orch/INJECTION-IN-PROGRESS.txt`` first; ``sha256sum -c``
  FAILED while in, OK restored): a 3 s ``Thread.sleep`` after Percolator's
  ``context.invoke`` in ``PercolatorSteps.RunPercolator`` and a 5 MiB array
  kept alive by every ``DiskResultStore``. ``--quick --only
  percolator-fixture,gui-heap-peak`` over the fixture: **RED**, "median
  5.60 s over N=2 is over its threshold 5.00 s", "median 14.0 MiB over N=2
  is over its threshold 9.70 MiB" (13.6-14.3, under the old 16). (My first
  attempt went red for the wrong reason, "no record": Spotless refused my
  one-line ``try``; reformatted and rerun -- not counted.) Restored:
  **GREEN**, 2.56 s and 3.91 MiB.
* ``run-performance.sh --self-test``: 35 cases OK; ``--check-doc``: OK, 16
  thresholds, 1 profile.
* ``--only traceability,docs,pipeline``: **3 passed, 0 failed, 1430 s**;
  the pipeline's 31 steps ``RESULT ok``, its quick performance step
  ``gui-heap-peak`` 3.92 MiB against 9.70.
* ``--only hardening`` alone, nothing touched while it ran: **35 of 35
  controls**, 600 s.

**Test time:** none added (data and words only). The ``pipeline`` control
took 37 min in the agent's run, most of it the link check sleeping on
GitHub's rate limit; 24 min in mine.

**Placed by me, from this unit:**

* ``cancel-comet``'s ``retaken.why`` in the data ("every other row is the
  2026-11-06 baseline") and ``testing.rst``'s cancel-comet paragraph ("only
  this row's baseline was taken again"), true when written, stale now --
  **unit 5e** (words only, no value);
* ``performance.py``'s self-test ceiling case mutates only the first graded
  row, so no case names ``percolator-fixture`` (the agent checked the rule
  on it directly: 30 accepted, 30.1 refused), and the table caption
  ``doc_table`` renders names only the profile's 2026-11-06 baseline though
  four rows are retaken -- **unit 16**, with the gate scripts (a stricter
  self-test, a caption that names retaken rows; nothing loosened);
* **for tier 1, not changed:** by the same rule ``startup-first-window``
  would give 7062.9 ms against its 7000 ms (median 3531 ms, slowest
  3748 ms). It was not retaken -- its input did not change -- and it passed;
  the ruling says such a threshold comes back to tier 1, so it is reported,
  not touched.

**Accepted 2026-11-28 at** ``0542f49``. **Unit 5d is accepted.**

Unit 5e -- the words, and the proof that nothing is left (accepted 2026-11-28; unit 5 accepted)
-------------------------------------------------------------------------------------------------

One fresh agent, one round, brief ``scratch/p16/orch/briefs/u5e.txt``;
report ``_build/p16u5e/REPORT.txt``. Commits ``5f98fb1`` (every reader of
the old fixture moved), ``5c62133`` (the check and its control),
``4dd8826`` (three production comments), ``699ded9`` (``testing.rst``;
``cancel-comet``'s ``retaken.why``, words only), ``f012d54`` (the seven
pages and ``decoys.rst``), ``769a9db`` (the counters; ``test_fixtures.rst``);
one repair of mine, ``37e78e8`` (below). Nothing rejected.

**What landed.** Census at ``306c588``: 160 hits in 61 files, classified
READS or MENTIONS (``_build/p16u5e/census-before.txt``); after, no READS
(``census-after.txt``). Every reader moved to ``scratch/fixture-ci``:
``RealSearch`` (``spectra()`` delegates to 5d's ``fixtureSpectra``),
``CometAdapterRealBinaryTest``, ``K562Run``, ``RealCometSearch``,
``RealComet``, ``PdvMzTabsFidelityTest``, ``corpus.json``; the harness
lists and preconditions of limelight, pdv, percolator, provenance-ui
(control 4a untouched), param, test and workflow -- moved, not removed, each
naming the missing file and ``fetch-fixture.sh``; ``run_scientific_path.sh``'s
default. Same bytes (the spectra's SHA-256 identical in both directories);
no golden, digest or count moved; no assertion line changed in any Java
file. **The check**: ``scripts/fixtures/check-no-proteome.sh`` /
``no_proteome.py``, registered additively as the ``verify-all-gates.sh``
control ``proteome`` (PHASE-16 item 8, in part; about 2 s): every text file
read as code but named MENTIONS classes; red on the proteome's name, four
digests, the old fixture as a path or joined, the exception run anywhere,
and indirect readers; its ``--self-test`` plants readers and includes the
real tree, which must be green; red on ``306c588`` (51 readers). Words:
``testing.rst`` (the fixture directory, ``D-020`` stated, the review-record
rule as ``check_goldens.py`` applies it, dated digests marked), the seven
pages and ``decoys.rst`` (its "1807 target rows" retaken as 1942 from
``RealStepTest``'s run, named), the comments, the counters committed under
``scripts/fixtures/counters/`` (each rerun; one figure 2 ulp from Java's,
said on the page), ``test_fixtures.rst``'s closing section. ``verify-test-gates.sh``'s
preflight now requires the two spectrum files in ``scratch/fixture-ci``;
only ``--preflight`` was run -- **unit 6's** ``--only tests`` **run is its
proof**.

**What I ran and saw myself** (load 1.3-64 on 64 cores; the 64 a burst
during the gate run):

* The diff: the gate registration (additive; its floor), the
  ``test``/``workflow`` preconditions, the check's rules and self-test
  cases; no ``assert`` line changed in 22 Java files (93 + / 105 -).
* **My injections against the check** (recorded first; ``sha256sum -c``
  OK restored): ``Path.of("scratch/" + "fixture", ...)`` and
  ``Path.of("scratch", "fixture", ...)`` in ``RealComet`` -- RED
  ``OLD-FIXTURE``; a pdv-harness line ``D=scratch/fixture; [ -f
  "$D/UP000005640_9606.fasta" ]`` -- RED ``PROTEOME``;
  ``FX="${ROOT}/scratch"/fixture; ls "$FX"`` -- **GREEN: the check let a
  real reader through.** **Repaired by me** (``37e78e8``): ``OLD_PATH``
  allows quotes and braces inside the path (``scratch["'}]*[/\\]+["'{]*fixture``,
  still not ``fixture-ci``); a twelfth planted reader in the self-test
  (that shape, in the pdv harness); the control's floor 18 to 19 and
  ``testing.rst``'s count. After it: the tree green (2159 files, 0
  readers), the self-test 19/19, and my same injection RED ``OLD-FIXTURE``
  at ``verify-pdv-gates.sh:200``.
* With ``scratch/fixture`` moved aside (``scratch/fixture.aside-orch``,
  17:40Z to 19:29:31Z) and ``scratch/fixture-ci`` present:
  ``dev-verify.sh --verify --since 306c588``, the whole reactor: rc 0,
  BUILD SUCCESS, 2911 s; Surefire (tests/failed/skipped) domain 1213/0/0,
  provenance 708/0/2, process 285/0/0, results 1311/0/0, tools 1185/0/1,
  install 1090/0/2, params-comet 2118/0/0, params-percolator 68/0/0,
  workflow 1071/0/0, ui 843/0/0, app 614/0/91, archtests 40/0/0 -- equal to
  5d's in every module.
* ``--only proteome,flakiness,docs,traceability,quality,shell,params,paramui,workflow,percolator,results,pdv,limelight,provenanceui,e2e``:
  **15 passed, 0 failed, 2966 s** (proteome 19, flakiness 44, docs 1,
  traceability 8, quality 42, shell 30, params 109, paramui 87, workflow
  110, percolator 109, results 100, pdv 107, limelight 130, provenanceui
  96, e2e 50).
* ``--only hardening`` alone, nothing touched: **35 of 35**, 603 s.
* ``verify-test-gates.sh --preflight``: "every precondition holds".
* ``scratch/fixture`` renamed back after the last run; tree clean; no
  injection file.

**Test time:** none added (same counts, same bytes); the ``proteome``
control adds about 2 s to ``verify-all-gates.sh``.

**Placed by me, from this unit:**

* the check exempts a CI stub's printed ``--waits-for``/``--meanwhile``
  text by its shape, and ``verify-hardening-gates.sh:751`` copies that
  text -- **unit 7**, which rewrites the stubs: drop the exemption when the
  stubs no longer say ``D-006`` is open or name ``scratch/fixture``;
* ``verify-test-gates.sh``'s changed precondition -- proved by **unit 6**'s
  one ``--only tests`` run (its brief says so);
* **for tier 1:** ``STATUS.rst`` and ``DECISIONS.rst`` still describe the
  local fixture as the whole proteome (``UP000005640``); ``scratch/fixture``
  itself is now read by nothing but ``fixture-fasta.sh verify --source``
  (the proteome); its two mzML files are unused.

**Accepted 2026-11-28 at** ``37e78e8``. **Unit 5 (5a to 5e) is accepted.**

Unit 6 -- ``D-017`` A accepted; ``D-016`` B at its hard stop (PARTIAL, 2026-11-28)
-------------------------------------------------------------------------------------

One fresh agent, one round, brief ``scratch/p16/orch/briefs/u6.txt`` (copy
in ``_build/p16-orch/briefs/``); report ``_build/p16u6/REPORT.txt``.
Commits ``03ef29d`` (a tools test) and ``9d0fb50`` (``D-017``). Nothing
of ``D-016`` is committed. Nothing rejected.

**D-017, option A -- what landed.** Before, neither module had a
threshold: ``coverage-check-core`` was skipped in both
(``cometgui.coverage.core.skip`` defaults to true); measured at
``0147829``: workflow lines 7008/7199 (97.35%), branches 2118/2241
(94.51%); results lines 1875/1911 (98.12%), branches 746/782 (95.40%).
Both modules now set the switch to ``false``, so the parent's one
``coverage-check-core`` rule (bundle, 0.90 line, 0.85 branch) applies; no
number copied. ``build.sh``'s ``COVERAGE_GATED_PREFIXES`` gains
``org/cometgui/results`` and ``org/cometgui/workflow``, so the evidence
census reports OFF if either switch goes. ``verify-test-gates.sh`` gains
control 9 (12 assertions): per module, an untested class sized from
control C's own ``jacoco.xml`` to about 0.875 of the lines must fail
naming the bundle, the counter and the ratio; the same tree must pass with
the old switch (skip printed in that module's own section); the census
must say OFF with the switch removed; the clean tree must pass with "All
coverage checks have been met." in that module's section. The ``tests``
floor goes 68 to 80. ``testing.rst`` says so. No test was needed: both
modules were above the bar. Population: every compiled class in
``jacoco.xml`` (workflow 235/235, results 81/81).

**The tools test** (``03ef29d``): ``PepXmlSearchHitReaderRealFileTest.handChecked``
(unit 5c's pins) compared Comet's recorded paths with the sandbox's
``scratch/``, a symbolic link to the working tree's, so control C would
have been red (1185 run, 1 failure, in the agent's sandbox). The
expectation follows ``scratch/`` to its real path; in the working tree the
asserted strings are byte-identical. I read the diff: no value changed,
only how the expected root is found.

**D-016, option B -- the hard stop.** The agent's class list (19 classes:
7 command builders, 12 stage-invalidation classes besides
``workflow.state.*``, with near misses and why) is in its report. I checked
it against ``R-TEST-02``: it names the command builders and the
stage-invalidation rules the requirement lists, and leaves out the engine's
plumbing, launchers and records; nothing was narrowed for cost. **The
measurement, before any POM was touched:** PIT over exactly those classes,
``-pl cometgui-workflow -am``, 16 threads (``build.sh``'s figure here),
rc 0, **6750 s**: coverage analysis 7 min 31 s, mutation analysis **1 h 44
min 52 s** (``_build/p16u6/pit16.log``, ``pit16.exit``; I read the log's
own totals). Added to the build on this host: **about 105 minutes**, seven
times the bound. Serial (a 4-thread runner): computed from sampled minion
counts, at least about 2 h 40 min; not measured. The cost is mutants that
time out under the real-binary tests (106 minions killed for time: steps
85, engine 16). Scores had it been graded: 520 of 523 detected (engine
41/41, limelight 137/140, pdv 39/39, steps 303/303); the three undetected
are ``LimelightConversions`` (two NO_COVERAGE, one SURVIVED, looks
equivalent). By the brief, nothing of ``D-016`` is adopted and it goes to
tier 1 (*Blockers escalated*, the seventh orchestrator).

**What I ran and saw myself** (load 1-12 on 64 cores):

* The diff of both commits: the two POM switches, the census prefixes,
  control 9 (sizing from C's report, the four assertions per module, the
  POM switch removed and restored in the sandbox only), the floor and its
  history comment, ``testing.rst``. No threshold, exclusion or rule
  loosened; ``scripts/ci/`` untouched.
* **My own injection, on the counter control 9 does not drive**
  (recorded first; ``sha256sum -c`` OK restored): a ``static final
  boolean`` in ``results.parser.QValue`` of 125 always-false ``||``
  conditions, spotless-formatted -- every line covered, half the new
  branches missed. ``mvn -o -B -pl cometgui-results -am verify``: 1312
  tests, 0 failures, then **BUILD FAILURE**: "Rule violated for bundle
  cometgui-results: branches covered ratio is 0.84, but expected minimum
  is 0.85" (``_build/p16-orch/s6-inj.log``). So the raised gate bites on
  branches too, not only on the line ratio control 9 drives.
* **Unit 5e's preflight, the red half** the agent did not show: with
  ``scratch/fixture-ci/..._K562_4.mzML`` moved aside,
  ``verify-test-gates.sh --preflight`` exit 1, "FATAL:
  scratch/fixture-ci/20100614_Velos1_TaGe_SA_K562_4.mzML does not exist"
  with the reason and the fetch script; restored (``sha256sum -c`` OK),
  exit 0, "every precondition holds".
* ``mvn -o -B -pl cometgui-results,cometgui-workflow -am verify`` on the
  clean tree: rc 0, BUILD SUCCESS, 1111 s; Surefire domain 1239/0/0,
  provenance 709/0/2, process 286/0/0, results 1312/0/0, tools 1185/0/1,
  params-comet 2123/0/0, params-percolator 68/0/0, workflow 1074/0/0 --
  equal to the agent's; ``coverage-check-core`` in both modules "All
  coverage checks have been met." (65 and 219 classes analysed).
* **The one** ``--only tests`` **run** is the agent's, as tier 1's ruling
  frames it (``_build/p16u6/gates.log``, ``gates.exit`` rc 0, 5670 s, run
  with docs, flakiness, quality and hardening after ``9d0fb50``). I read
  the run's own output, not the report: "80 assertion(s) passed, 0
  failed, in 5620 seconds"; control C "10533 [tests] in 671 report(s)";
  control 9's twelve PASS lines with the two ratios (0.87) and the two OFF
  census lines; hardening 35, quality 42, flakiness 44, docs 1. It is
  also **the proof of unit 5e's preflight change**: the preflight passed
  with both spectrum files present and control C's real-binary tests read
  them through the sandbox's ``scratch`` link. I did not run ``--only
  tests`` a second time (build economy; nothing it reads changed after
  that run).
* ``--only hardening`` alone on a quiet tree: **35 controls, PASS**, 595 s;
  then ``--only quality,flakiness,docs,traceability``: 4 passed, 0 failed
  (quality 42, flakiness 44, docs 1, traceability 8), 142 s.
* ``/tmp/cometgui-percolator-probe-*``: 0 before the agent's PIT run, 88
  after, all created during it (PIT kills timed-out minions mid-probe);
  none from the reactor verify. Removed by me after counting. A PIT run
  over the workflow tests brings the leak back; recorded for whoever
  implements ``D-016``.

**Test time:** none added to the reactor; control 9 adds about 47 s to
``--only tests``; nothing added to ``build.sh``'s gates stage.

**Found, and placed by me:**

* **A step that throws an** ``Error`` **hangs the run** (unit 3b's note,
  confirmed by reading): ``RunExecution.work`` (``RunExecution.java:266``)
  catches ``StepFailedException``, ``IOException`` and
  ``RuntimeException``; an ``Error`` from a step's ``validate`` or
  ``execute`` escapes the pool worker, ``conclude()`` never runs, the step
  stays RUNNING and the run never ends. A product defect in no residue
  list -- **unit 6b**, a unit of its own (P16-14), for tier 1 to confirm.
* ``testing.rst`` still says, truly, that the workflow engine and steps
  are not mutation-tested; it changes with whatever ``D-016`` becomes.

**For tier 1 to record:** ``D-017`` implemented at ``9d0fb50``
(``AC-TST-02`` for the two modules); ``D-016`` measured at about 105 min
on this host.

**PARTIAL 2026-11-28:** ``D-017`` **accepted at** ``9d0fb50`` (with
``03ef29d``); ``D-016`` **waits for tier 1**.

Unit 6b -- a step that throws an ``Error`` ends the run (accepted 2026-11-29)
------------------------------------------------------------------------------

One fresh agent, one round, brief ``scratch/p16/orch/briefs/u6b.txt``
(copy in ``_build/p16-orch/briefs/``); report ``_build/p16u6b/REPORT.txt``.
Commits ``5c08f8c`` (the fix and ``StepErrorTest``), ``7a5e4d5`` (the
engine and provenance pages), ``b13f890`` (the test's helper, SpotBugs
clean, no exclusion). Nothing rejected.

**What landed.** ``RunExecution.work`` catches ``Error`` by name (not
``Throwable``): the message becomes "<step> failed with an unexpected
error: <type>: <message>", ``conclude()`` runs exactly as for a
``RuntimeException`` (files hashed, outputs ``partial`` under
``R-PROV-01`` rev. 24, the step ``FAILED`` -- or ``CANCELLED`` if the run
was cancelling -- nothing downstream, the attempt finalised), and then
the ``Error`` is **rethrown** to the worker's uncaught-exception handler,
so a JVM-fatal condition is reported where the JVM reports it and is not
lost. Its stated limit: if ``conclude()`` itself fails under the same
condition, that failure reaches the handler and the run may still not
finish. ``StepErrorTest`` (5 tests, every wait bounded at 120 s): an
``AssertionError`` from execute, a ``NoClassDefFoundError`` from validate
(the step's path, counts, failures map, ``events.log``, ``run.finished``,
``provenance.json`` status and the ``partial`` output, ``run.json``, the
same ``Error`` instance at the handler on a ``cometgui-step-`` thread),
and a comparison over WORK, VALIDATION and CANCELLED_WORK of an
``IllegalStateException`` and an ``AssertionError`` thrown at the same
point: every record equal but the message and the handler. Pages:
``workflow_engine.rst`` (an attempt, step 3), ``docs/provenance.rst`` (the
step-failure row).

**The agent's reds:** the old ``RunExecution`` -- 5 run, 5 failed, each
"the run did not finish within PT2M" with the step stuck RUNNING,
CANCEL_REQUESTED or VALIDATING; the rethrow removed -- red, "did not reach
a worker thread's uncaught-exception handler ... the engine swallowed it".

**What I ran and saw myself** (load 1-15 on 64 cores):

* The diff: about 8 production lines and their javadoc; the catch is
  ``Error`` alone, the rethrow follows ``conclude()``; the test's waits are
  bounded and it asserts end states, not the absence of an exception; the
  two pages. Nothing else changed; no gate, POM or harness touched.
* **My injection** (recorded first; ``sha256sum -c`` OK restored): the
  message stops naming the error (``": " + error`` dropped). ``mvn -o -B
  -pl cometgui-workflow -am test -Dtest=StepErrorTest``: **5 run, 5
  failed**, each on the failures map ("expected: <{MERGE_PIN=merge-pin
  failed with an unexpected error: java.lang.AssertionError: the step
  broke its own invariant}> but was ...").
* ``--only workflow,provenanceui,e2e,quality``: **4 passed, 0 failed**,
  1299 s (workflow 110, provenanceui 96, e2e 50, quality 42 -- quality
  because a new Java file's header and format are its to check). The
  agent also ran every section harness; I did not repeat those.
* ``mvn -o -B -pl cometgui-workflow -am verify``: rc 0, 1116 s; workflow
  1079/0/0 (``StepErrorTest`` among them), upstream modules as before;
  ``coverage-check-core`` "All coverage checks have been met." for
  ``cometgui-workflow``.

**Test time:** about 4-6 s (``StepErrorTest``); 10 minutes only on broken
code, where each test runs to its bound.

**Placed by me:** a traceability-map entry for ``StepErrorTest`` --
**unit 16**, with traceability. The run window names the step twice in
this message, as for the engine's other failure messages -- left as it is
(a wording, not a defect).

**Accepted 2026-11-29 at** ``b13f890``.

Unit 6, round 2 -- ``D-016`` B with the fast tests: stopped on condition 5 (2026-11-29)
---------------------------------------------------------------------------------------

One fresh agent, one round, brief ``scratch/p16/orch/briefs/u6-2.txt``
(copy in ``_build/p16-orch/briefs/``), tier 1's six conditions copied in
verbatim; report ``_build/p16u6r2/REPORT.txt``. **No commit**: nothing of
PIT is adopted, by condition 5. Nothing rejected.

**The fast set, found by measurement.** A census of every
``cometgui-workflow`` test, one JVM per class, JFR recording
``jdk.ProcessStart``: 1079 tests, 0 failures. Real Comet, Percolator and
the converter are started only by classes that stage a pinned artefact
(``RealComet.stageComet``, ``RealPercolator.stage3071``, ``wrapper309``,
``probe``); no workflow test starts a real PDV; every other process is a
stand-in. Left out of PIT: 19 classes, all in ``workflow.steps`` -- the 18
``Real*Test`` classes and ``SealFailureRunTest`` (82 tests, 336 s of 537 s
of test time). Kept: 88 classes. The measurement used
``-DexcludedTestClasses`` on the command line; the committed mechanism (a
``real-tool`` tag with a guard in the staging helpers) was designed, not
built.

**The measurement** (16 threads, ``build.sh``'s rule on 64 cores; minions'
``java.io.tmpdir`` under ``_build/p16u6r2/``): rc 0, 5925 s; PIT's own
totals: coverage 6 min 3 s, mutation analysis 1 h 32 min 36 s, **total 1 h
38 min 40 s**; 765 mutations, 739 detected, 1082 tests run. Load about 2,
then 18-20 in the 16-way phase. The build's workflow PIT today
(``workflow.state`` only, every test) took 18 min 41 s in the last full
build's log (``_build/pitest.log``, 2026-11-07, lines 1911-1925). **Added:
about 80 minutes** (round 1: about 105). The ``taskset -c 0-3`` run was not
started, by the brief (the 16-thread run already over the bound); no figure
is given for it. 84 mutants timed out (steps 72, engine 11, pdv 1; round 1
106): the stand-in and child-JVM tests still run a whole workflow per
mutant.

**Grades, per package (TIMED_OUT detected):** engine 41/41 (100%),
limelight 135/140 (96.4%; round 1 97.9%), pdv 39/39, steps 282/303 (93.1%;
round 1 100%), state 242/242. Every package at or above 80%; the time alone
is the stop. **A forbidden kind is uncovered by the fast set:** 21 steps
mutants are NO_COVERAGE, 18 of them in ``SearchSteps$BuildIndex``, among
them "removed call to ``verifyReusable``" (line 104) and the negated
conditionals at line 154 -- the SHA-256 and size check of a cached Comet
index, ``R-TEST-02``'s "disable checksum verification". Only the real-binary
tests reach it (round 1 detected all 21). So the fast set, as measured,
could not be adopted even within the time. Limelight's five undetected:
``failed:690`` and ``refused:1493`` NO_COVERAGE under any set;
``pepXmls:1274`` and ``withoutRepeats:933`` survive, equivalent;
``run:551`` (``Map::clear`` removed) survives, a provenance-record mutant,
not a forbidden kind, not obviously equivalent (round 1: TIMED_OUT).

**What I checked myself** (load 0.5-4): the agent's command
(``measure.sh``) and its exclusion list (19 classes, each with ``$*``);
``pit16.exit`` (rc 0, 5925 s) and PIT's own totals in ``pit16.log``; the
per-package counts recomputed by me from ``mutations.xml`` (dated 05:31,
this run) -- identical to the table above; the three ``BuildIndex``
NO_COVERAGE mutants at lines 104 and 154 by name, and the code at
``SearchSteps.java`` 150-156 (the rehash and size comparison); the
baseline in ``_build/pitest.log``. ``git status`` empty; no Maven or Java
process; ``/tmp/cometgui-*-probe-*`` 0 before and after (the tmpdir
setting worked); 84 ``junit-*`` directories in the minions' tmpdir,
counted and removed by me. I moved the run's ``pit-reports`` out of
``cometgui-workflow/target/`` to ``_build/p16u6r2/pit-reports-pit16`` so no
later grading reads it.

**Stopped on condition 5.** Nothing of ``D-016`` is in the tree;
``testing.rst`` still says, truly, that the engine and steps are not
mutation-tested. The figures are with tier 1 (*Blockers escalated*, the
eighth orchestrator). By tier 1's instruction unit 7 goes on.

Unit 7a -- the tests harness: Phase 00's outputs, ``fixtures/``, the not-adopted words (accepted 2026-11-29)
------------------------------------------------------------------------------------------------------------

One fresh agent, one round, brief ``scratch/p16/orch/briefs/u7a.txt``
(copy in ``_build/p16-orch/briefs/``); report ``_build/p16u7a/REPORT.txt``.
Commits ``3f4787d`` (tier 1's not-adopted wording), ``84535e5`` (the
preflight), ``2d20c8f`` (control F); mine ``3e8e1a7`` (the floor). Nothing
rejected.

**What landed.** (1) ``not-adopted.json``'s comment, ``manifest_verify.py``'s
docstring and the same sentence in ``testing.rst``: "an empty list is the
aim; each entry records a release that was seen and deliberately left out,
with a dated reason, and is revisited after the release" -- words only,
every rule as it was; tier 1's ruling of 2026-11-27 is **done here**. (2)
``verify-test-gates.sh --preflight`` requires all 24 files of
``scratch/scientific-path`` the tests read (found from the tests: ``comet/``,
``percolator-3.07.1/``, ``percolator-3.09/``, ``limelight/``, ``corrupt/``,
``decoy-chain/``), each FATAL naming the file, its readers and
``run_scientific_path.sh``; before, 19 of the 24 could be missing with the
preflight green (the agent's 31 sandbox cases, old harness against new).
(3) **Control F** (7 assertions, about 8 s in the run): the sandbox's own
``fixtures/`` moved aside; ``MigratedFileRealBinaryTest`` and
``CometIndexRealBinaryTest`` must fail, nothing skipped, naming the missing
``accessions.tsv`` (the tools' message with the sandbox's path); put back,
checked with ``diff -r``; the same selection green with every test run.
Tier 1's placement of 2026-11-26 (the ``tests`` control red without
``fixtures/``) is **done here**. ``testing.rst`` and ``test_fixtures.rst``
say so.

**What I ran and saw myself** (load under 1 on 64 cores):

* The diff of the three commits: words only in ``scripts/ci/``; the
  preflight list and its readers; control F's red and green halves with
  ``Skipped: 0`` in both; the pages. No production Java, POM, golden,
  pin or threshold changed.
* **My injection, a defect the agent did not use** (recorded first;
  ``sha256sum -c`` OK restored): ``cometgui-tools``' ``FixtureFasta``
  line 89, ``assertTrue`` made ``Assumptions.assumeTrue`` -- a missing
  accession list skips the class instead of failing it. Through the
  agent's driver (the harness's own functions on a real sandbox built from
  the working tree): **5 passed, 2 failed** -- "failed, but without the
  expected diagnostic" and "CometIndexRealBinaryTest ran and failed;
  nothing skipped: nothing ... matches". Restored: **7 passed, 0 failed**,
  24 s.
* **The preflight, on the working tree** (the agent's cases were in a
  sandbox): ``decoy-chain/concat.pout.xml`` moved aside (recorded first),
  ``--preflight`` exit 1, "FATAL: scratch/scientific-path/decoy-chain/concat.pout.xml
  does not exist. cometgui-tools' LimelightFixtures ... reads it";
  restored (``sha256sum -c`` OK), exit 0, "every precondition holds".
* The agent's one ``--only tests`` run, read from its own log
  (``_build/p16u7a/gates2.log``, ``gates2.exit`` rc 0, at ``2d20c8f``):
  "PASS tests: 87 assertions in 5611s", control F 7 of 7 in situ
  (``F-in-run.txt``); "PASS pipeline: 31 steps executed and classified in
  2293s" in the same invocation; ``gates3.log`` "PASS hardening: 35
  controls in 598s", alone. I did not repeat them (build economy; nothing
  they read changed after them but my floor).
* **The floor, raised by me** (the harness grew; a floor left behind lets a
  later removal pass): ``verify-all-gates.sh``'s ``tests`` floor 80 to
  **87**, its history line, and control F added to the ``tests``
  description ``--list`` prints. No harness parses the floors (grep);
  ``bash -n`` clean; ``--list`` shows the new text; ``--only quality``: 42
  controls, PASS, 142 s. The new floor is next graded at tier 1's full
  run, against the 87 this unit's run reported.
* ``/tmp/cometgui-*-probe-*``: 0.

**Test time:** control F about 8 s in ``--only tests``; the preflight well
under a second; nothing in the reactor.

**Found by the agent, not in scope:** the results, pdv and limelight section
harnesses check their own ``scratch/scientific-path`` inputs (not examined);
``test_fixtures.rst``'s paragraph on the 34 classes on a runner is 7c's.

**Accepted 2026-11-29 at** ``2d20c8f`` (with my floor commit).

Unit 7b -- the nightly jobs that named ``D-006`` run on the fixture (accepted 2026-11-29)
-----------------------------------------------------------------------------------------

One fresh agent, one round with one runner pause, brief
``scratch/p16/orch/briefs/u7b.txt`` (copy in ``_build/p16-orch/briefs/``);
report ``_build/p16u7b/REPORT.txt``. Commits ``71bdc28`` (scripts,
``nightly.yml``, ``no_proteome.py``, hardening K/Ka, the ``pipeline`` floor
31 to 37), ``1b99621`` (pages), ``a4386e3`` (the runner evidence, dated).
Nothing rejected.

**What landed.** ``nightly-large-dataset.sh``, ``nightly-determinism-fixture.sh``
and ``nightly-performance-fixture.sh`` are real: each fetches the fixture
with ``fetch-fixture.sh --dest _build/ci-fixture`` (by checksum, the CRLF
defence, the committed FASTA beside the spectra, never the proteome,
nothing uploaded) and hands it to its suite by ``--fixture``. A new job and
step, ``fixture-acceptance`` / ``nightly-fixture-acceptance.sh``, runs the
acceptance check ``--require-committed`` and then its self-test whatever
the check gave (the check's failure wins, else the self-test's) -- tier
1's condition that the self-test runs wherever the check runs in CI. Every
remaining stub (GUI suites, the three release end-to-end steps, Windows
RAW, the Limelight sandbox) says what it waits for now and still exits 70;
no line in ``scripts/ci`` or ``.github`` says ``D-006`` is open.
``no_proteome.py``'s stub exemption is gone (self-test case 11 now plants
the old fixture in a stub's text; 19 cases, floor unchanged); hardening K/Ka
retargeted at ``nightly-windows-raw.sh``, the census rule unchanged.

**Threads.** Nothing chooses by core count; Maven runs one test JVM at a
time. The matrix fixes Comet at 4 threads on every host
(``VersionMatrixPairs``, the configuration the goldens were taken under).
**My judgement:** that is a tool's own fixed thread count, not concurrency
that grows with cores, so the owner's 4-core rule does not ask it to fall
back; it ran green on a 4-CPU runner and here under ``taskset -c 0-1``.
Recorded for tier 1.

**The runner run** (*Runner runs relied on*): every job of this unit as
predicted -- large-dataset 4 pairs RUN-PASSED, each "equal to its reviewed
golden"; determinism-fixture GREEN; fixture-acceptance ok 60, RED 0,
``psms-above-1pct [matrix]`` 2782-2793 against the floor 2691 (the same as
this host; the runner is also Linux x86-64), self-test OK with the
over-filtered FASTA red at 2579-2608; performance-fixture exit 4, "NO
BASELINE FOR THIS RUNNER PROFILE ... This is not a pass" (by design); the
three stubs exit 70 with their new words. No red against a golden or a
floor.

**What I ran and saw myself** (load under 2 on 64 cores):

* The diff: ``nightly.yml`` (no secret, no upload; fetch by checksum), the
  four steps (``nightly-large-dataset.sh`` is three lines of work;
  the acceptance step's exit logic), ``no_proteome.py``, hardening K/Ka,
  the floor and its history line, the pages (``a4386e3`` words the
  evidence as one run on one hosted Linux runner, nothing more).
* **The runner run, read by me** from the API and the saved job logs
  (``_build/p16-orch/s7b/job-*.log``): the verdict lines above, by job id.
* **My injection, a defect the agent did not use** (recorded first;
  ``sha256sum -c`` OK restored): ``nightly-large-dataset.sh`` handing
  ``run-matrix.sh`` an empty directory instead of the fetched fixture (a
  fetch that wrote elsewhere). Run as the step: **exit 1**, "RUN-PASSED 0
  RUN-FAILED 4", "VERDICT RED". It cannot pass having searched nothing.
* ``--only proteome,workflows,manifest`` after ``a4386e3``: 19, 23, 32,
  PASS. ``docs-build.sh`` rc 0. The agent's logs read by me:
  ``gates1.log`` (at ``1b99621``) workflows 23, docs 1, traceability 8,
  manifest 32, flakiness 44, proteome 19, pipeline **37 steps** in 2955 s,
  quality 42, all PASS; ``gates2.log`` hardening 35, PASS, alone. Nothing
  under ``scripts/ci`` changed after ``1b99621``, so the pipeline control
  was not repeated.
* ``/tmp/cometgui-*-probe-*``: 0. The push worktree removed; the branch
  stays on ``origin``.

**Test time:** about 670 s added to the ``pipeline`` control (the link
check was 1712 s of its 2955 s); nothing in the reactor or ``--only
tests``. On a runner, the four jobs run side by side as separate jobs.

**For tier 1:** ``DECISIONS.rst`` ``D-006`` still says the fixture is not
wired into any CI job (stale since this run); ``AC-TST-10``'s nightly half
has now run once on one hosted runner -- whether that is "met" is tier
1's (its map note still says not met); the Windows RAW stub's owner reads
PHASE-15 though its real form is unit 11's; the stub census still accepts
"D-006" as a reason, though no stub gives it (not tightened; tier 1's);
Comet's fixed four threads (above); ``PerformanceFixture.java``'s javadoc
still says the fixture's FASTA "may be the whole proteome" (a test
comment; whoever next touches the file).

**Accepted 2026-11-29 at** ``a4386e3``.

Unit 7c -- the 34 classes on a runner: stopped on its stop rule (2026-11-29)
----------------------------------------------------------------------------

One fresh agent, one round, brief ``scratch/p16/orch/briefs/u7c.txt``
(copy in ``_build/p16-orch/briefs/``); report ``_build/p16u7c/REPORT.txt``.
Commits ``416434b`` and ``af1adc3``: ``docs/developer/test_fixtures.rst``
only ("What is reproducible" corrected -- ``comet.params`` is not
byte-identical across checkouts; a new paragraph *On a runner*, label
``dev-test-fixtures-runner``). No Java, POM, ``scripts/ci``, ``.github``,
harness, manifest, golden, pin, floor or threshold changed. Nothing
rejected.

**What was found.** (1) Only two steps of the pull-request job ``gate`` run
the 34 classes: ``maven-verify.sh`` (every module's Surefire suite) and
``test-gates.sh`` (PIT; ``targetTests`` is every test class). The nightly
"real checks" job runs only the toolchain, font stack, virtualenv and the
link check, so its green in run 46249984063 is no evidence for these
classes; ``release.yml`` runs no Maven suite; the GUI-suites job is a stub.
``run-pipeline-locally.sh`` links the working tree's ``scratch/`` into its
sandbox, so a local pipeline run cannot show the failure. (2) **Making the
directory works and is cheap**: in a ``git archive`` with no ``scratch/``,
under ``taskset -c 0-3``, every tool fetched by SHA-256 from its pinned
upstream release (a provisioner prototype, not committed, under
``scratch/p16/u7c/``; red with one pin character altered, writing nothing),
``run_scientific_path.sh --skip-fetch`` green in 61-63 s; about 83 s in all
with the fixture, the two mirror files and the large results fixture. (3)
**But 22 of the 34 cannot pass against a remade directory**: 14 pinned
files carry the run's date (pepXML ``date=``, the converter's
``conversion_date``) or this checkout's absolute path (``comet.params``'
``database_name``, Percolator XML, the base64 ``comet.params`` inside the
Limelight XML). Passing 12: the results 7, ui 2 and the three app
``Results*UiTest``. Failing 22: tools 17, workflow 4, app 1 (named in the
report and on the page), every failure a digest mismatch. The pins hold
only for a directory made at this host's path on 2026-11-27 -- a
portability defect for any clone, not only CI. (4) Other gitignored inputs
a runner lacks (the artefact mirror, ``scratch/phase06``,
``scratch/phase10/large``, ``scratch/limelight-upload-spike``,
``scratch/fixture-ci``, ``scratch/percolator/3.09`` whose wrapper's digest
is pinned though it is in no repository file); not measured. (5) The
pull-request pipeline has not run on GitHub since 2026-09-02; whether it
fits its 90-minute timeout on a 4-core runner is unmeasured.

**What I ran and saw myself** (load under 1 on 64 cores):

* The diff of both commits: words only, one page; the paragraph says what
  was measured and claims nothing more.
* ``nightly.yml``'s ``linux`` job: four steps, toolchain, font stack,
  virtualenv, link check -- as the agent says. ``pull-request.yml``:
  ``maven-verify.sh`` then ``test-gates.sh`` among its steps.
* The cause, on this host's own outputs: ``comet/*.pep.xml`` carry
  ``date="2026-11-27T18:49:10"`` and ``/mnt/10TBdrive/...`` paths;
  ``comet/comet.params`` line 5 ``database_name = /mnt/10TBdrive/...``.
  The SHA-256 of ``comet/20100614_Velos1_TaGe_SA_K562_3.pep.xml`` is pinned
  in ``K562Run.java``, ``LimelightFixtures.java`` and
  ``PdvMzTabsFidelityTest.java`` (grep of its digest).
* The agent's sandbox run: ``t3.log`` "SUMMARY pass 12 of 34";
  ``r34-rsb-classes.txt`` 22 FAIL; the failure lines are ``expected:
  <digest>`` assertion failures. The sandbox itself was removed by the
  agent, so I read the logs, not the reports.
* ``docs-build.sh`` rc 0 at ``af1adc3`` (``_build/p16-orch/docs-7c.log``).
  The agent's ``--only docs,proteome,traceability`` (3 PASS, 105 s) read
  from ``gates2.log``; nothing they read changed after it. No injection of
  mine: no production code, CI step or harness changed.
* ``git status`` empty; no Maven or Java process; no injection file;
  ``/tmp/cometgui-*-probe-*`` 0.

**Not pushed:** the agent's optional confirmation run
(``_build/p16u7c/trigger.patch``, branch ``phase16/scientific-path-1``)
would add spike scripts in the trigger commit, beyond P16-1's one trigger
commit, and the stop does not depend on it. Held for tier 1.

**Stopped 2026-11-29**: the two documentation commits accepted; the unit's
own task (the 34 classes run on a runner) is not done and waits on tier 1.

Unit 7c, round 2 -- the 14 pins normalised; Phase 00's outputs in the pull-request job (accepted 2026-11-30)
------------------------------------------------------------------------------------------------------------

One fresh agent, one round with one pause for my answers, brief
``scratch/p16/orch/briefs/u7c-2.txt`` (tier 1's section *The owner's
answer and tier 1's rulings -- 2026-11-29, unit 7c* copied in verbatim;
copy in ``_build/p16-orch/briefs/``); its notes ``_build/p16u7c2/`` (the
last ``REPORT.txt`` is the first pause's; the agent went silent after its
last check at 22:54 and wrote no final report, so this entry and my own
checks are the record). Commits ``fb90599``, ``3ff7cb8``, ``25916b3``.
Nothing rejected.

**What landed.** ``Phase00Normalizer`` (``cometgui-tools`` test helpers),
the one normalizer: every pin of the 14 files goes through
``pinDigest``/``pinLength``; ``NORMALIZED`` lists the 14 and nothing else
(any other path gets its exact SHA-256). It touches two things only: an
ISO date-time in pepXML ``msms_pipeline_analysis/@date`` and Limelight
``conversion_program/@conversion_date`` (to ``@RUN_DATE@``), and the
checkout root followed by ``/`` (to ``@CHECKOUT_ROOT@``), also inside the
Limelight XML's base64 ``comet.params`` (decoded, normalised, re-encoded).
The root is the checkout's own, or -- ``25916b3`` -- the parent of
``scratch/``'s target when ``scratch`` is a symbolic link, because the gate
sandboxes link the working tree's ``scratch/`` and the files then name the
root they were made in; a named root, never "any path". The workflow and
app modules reach the same source through a ``Phase00Pins`` loader that
compiles it at test time (no POM change). Self-test
``Phase00NormalizerTest``, 9 named tests: the five red cases of condition
3, the two green ones, the list, and the linked-scratch root. The review
record is in ``test_fixtures.rst`` (*The fourteen normalized pins*): each
old exact digest, new normalised digest, why. **The two size pins of**
``limelight.xml`` (``LimelightXmlJudgeTest``, ``LimelightUploadClientTest``;
``11_239_398``) follow my reading of the owner's answer (*Current state*,
first pause): the pinned constant is the normalised length
``11_239_213``, and the size the product reports must equal the actual
file's; both in the review record. The step: ``scripts/fixtures/make-phase00-outputs.sh``
(only pinned inputs by SHA-256 -- Comet, converter, PDV from the manifest;
the Percolator packages and two CentOS Boost packages by digests it refuses
unless ``percolator-artefacts.rst`` or the manifest records them; the
spectra through ``fetch-fixture.sh``; then ``run_scientific_path.sh
--skip-fetch``; makes only what is absent, never overwrites) behind
``scripts/ci/phase00-outputs.sh``, a ``pull-request.yml`` step before
``maven-verify.sh``, required by ``check-workflows.py``. No tool, spectrum
or FASTA checksum changed; ``--preflight`` unchanged (24 files).

**The agent's evidence, read by me from its logs.** The step: 84-85 s in a
scratch-less ``git archive`` under ``taskset -c 0-3`` (rc 0); 1 s and
nothing written on this tree; red, writing nothing, with Comet's pin
altered by one character. The 34 classes and the self-test: 35 of 35 on
this host's directory (2026-11-27), 1223 tests; in the scratch-less
sandbox at ``3ff7cb8`` (``sb4-34.mvn.log``) 34 of 35 -- only
``FakeLimelightServerTest`` (2 tests) red, for the upload-spike importer
jar the sandbox lacks, not fetched by tier 1's ruling. A planted residue
change (W to G) in the sandbox: 16 classes red, every new failure naming
the normalised digest. Size pins: (a) one byte of science added, the
judge's normalised-length check red; (b) the product's size off by one,
3 of 37 red; restored. Normaliser injection (blank every digit): 2 of 8
red. Module verify ``-pl cometgui-tools,cometgui-workflow,cometgui-app -am
verify`` at ``3ff7cb8``: BUILD SUCCESS, 2938 s; ``cometgui-tools -am
verify`` at ``25916b3``: BUILD SUCCESS, 605 s, 0 failures. ``--only
quality,limelight,pdv,flakiness`` at ``25916b3``: 4 PASS (42, 130, 107,
44); before ``25916b3`` limelight and pdv were red at baseline (the linked
``scratch/``), which is what ``25916b3`` repairs.

**What I ran and saw myself** (load under 4 on 64 cores):

* The diff: the normaliser (read whole), its loaders, the size helper
  ``LimelightFixtures.sizeOf``, the step script's ``fetch`` and
  ``recorded`` functions and its callers, ``pull-request.yml`` and
  ``check-workflows.py``. No production Java, POM, golden, other pin,
  floor or threshold changed.
* **My injection, a defect the agent did not use** (recorded first;
  ``sha256sum -c`` OK restored): a too-broad normaliser that also wipes
  every absolute directory path. ``Phase00NormalizerTest``: 9 run, **1
  failed** -- ``aPathDifferingOutsideTheRootIsRed``, 5 of 5 sub-assertions;
  restored, 9 of 9 green.
* **The step cannot be dropped quietly:** ``check-workflows.py --root`` on
  a ``git archive`` of ``HEAD``: rc 0; with the step removed from
  ``pull-request.yml``: rc 1, "no step runs scripts/ci/phase00-outputs.sh".
* ``--only workflows,docs,traceability,proteome,manifest``: 5 PASS (23, 1,
  8, 32, 19), 105 s. ``--only pipeline``: PASS, 37 steps, 1750 s.
  ``--only hardening`` alone: PASS, 35 controls, 597 s. (A first hardening run
  was refused by its own shared-resource check because I wrote a
  ``git archive`` under ``scratch/`` during it -- my error, not the unit's;
  its 35 controls had passed.)
* ``git status`` empty; no injection file; ``/tmp/cometgui-*-probe-*`` 0.

**Test time:** the self-test about 10 s; each workflow and app JVM that
pins one of the files compiles the normaliser once, about 1 s; on a
runner the step adds about 85 s before ``maven-verify.sh``.

**Placed by me:** ``verify-test-gates.sh``'s preflight comment ("a remade
directory matches the tables' pins but not the XML files'") is stale --
**unit 16**, with the gate scripts. The upload-spike importer jar, the
artefact mirror's other files, ``scratch/phase06``,
``scratch/phase10/large``, ``scratch/percolator/3.09``'s wrapper -- the
``phase16/pr-pipeline-1`` run measures them, for tier 1.

**For tier 1:** my reading of the owner's answer for the two size pins;
``25916b3``'s linked-scratch root (a named root, shown by the self-test);
condition 5's runner green is the ``pr-pipeline-1`` run below.

**After acceptance** the agent resumed, started a second ``--only
pipeline`` run, and on my instruction killed it (no result) and ended. Its
final ``REPORT.txt`` agrees with the entry above and adds: no third size
pin of these files in any tracked file (searched in every spelling); the
new self-test ``aLinkedScratchIsNormalizedForTheCheckoutItWasMadeIn`` red
on the code before ``25916b3`` (9 run, 1 failed). No commit after
``25916b3``.

**Accepted 2026-11-30 at** ``25916b3``.

Unit 7d -- the pull-request pipeline provisioned on a runner: stopped on its stop rule (2026-11-30)
---------------------------------------------------------------------------------------------------

One fresh agent, three rounds (P16-16), brief ``scratch/p16/orch/briefs/u7d.txt``
(copy in ``_build/p16-orch/briefs/``); report ``_build/p16u7d/REPORT.txt``
(sections 1-10). Commits ``ea9e1aa``, ``43ea35c``, ``81ccca0``, ``5913560``.
Nothing rejected. **Not accepted: stopped** on tier 1's condition 4 (an
input with no pinned source) with two tests tied to this host, for tier 1
(*Blockers escalated*, the tenth orchestrator).

**What landed.** One provisioner, ``scripts/fixtures/make-phase00-outputs.sh``
(behind ``scripts/ci/phase00-outputs.sh``), now in three passes -- every pin
resolved against its record first, every present file checked and every
download and extraction checked in a cache or staging directory, then only
what was absent placed, through ``.part`` and ``mv``. It adds: the whole
artefact mirror (28 files, every artefact and companion of
``manifests/tools.json`` by its pin); the Percolator 3.07.1 and 3.06.5
binaries out of their zips (the manifest's ``memberSha256``); the 3.09
``.deb`` payload, its binary held to a new pin ``1f067b5d...`` (taken from
this host's extraction, recorded in ``percolator-artefacts.rst`` beside the
``.deb``'s); ``scratch/percolator/3.09`` with the **committed launcher**
``scripts/fixtures/run-percolator-3.09.sh`` (bytes unchanged,
``fe1b018a...``; the four pins stand) and the rpm payload and Boost
libraries; Comet 2024.01.0 (refused unless ``comet_parameter_schema.rst``
records its digest); ``limelightSubmitImport.jar`` v8.3.1, by its upstream
URL, size and SHA-256 as ``limelight_upload_spike.rst`` records them --
**not** in ``manifests/tools.json`` (my reading, for tier 1), and not in
``manifest_verify.py``, which could not hold it additively (its every
repository is tied to a newest-release rule). The cache names carry the
digest (``43ea35c``: three pinned files are all ``comet.linux.exe``). A new
step ``scripts/ci/x11stack.sh`` -> ``scripts/fetch-x11stack.sh`` (factored
out of ``javafx-headed-xvfb.sh``, which now calls it): the 139 packages of
the committed closure manifest from ``deb.debian.org`` (Debian 12, main,
amd64), each checked by SHA-256 before anything is extracted, no retry;
named and versioned in ``pull-request.yml``'s own words; required by
``check-workflows.py``. ``5913560``: ``PdvControllerRealPdvTest``'s timeout
wrapper given ``--preserve-status`` -- the runner's ``timeout`` is uutils'
(Ubuntu 26.04), which answers 124 for its own SIGTERM where GNU's passes
PDV's 143; the expectation (143) and the cap are unchanged. Words in
``test_fixtures.rst`` (*On a runner*), ``e2e_harness.rst``.

**The agent's evidence, read by me from its logs.** Sandbox (``git archive``,
no ``scratch/``, ``taskset -c 0-3``): x11 33 s, inputs 91 s; every file it
made equal to this host's (``diff -r``, ``cmp``); ``cometgui-tools -am
verify`` BUILD SUCCESS, 1194 tests; the 113 other classes reading the new
inputs, 824 tests, one failure (the stub, below). Five reds, one byte of
each pin kind (manifest, 3.09 binary, jar, an X11 package, the launcher):
each rc 1, naming the input, nothing written. Round 2: the runner's red
reproduced on the old test under uutils' ``timeout`` (3 run, 1 failed,
124), green on ``5913560``. Gates: ``workflows,docs,traceability,proteome,
quality,flakiness`` 6 PASS; ``limelight`` 130, ``pdv`` 107 (and 107 again
after ``5913560``); ``hardening`` alone 35; ``pipeline`` 37 steps, 2160 s.

**What I ran and saw myself** (load under 4 on 64 cores):

* The diff: the workflow and ``check-workflows.py`` changes, ``x11stack.sh``,
  the provisioner's ``fetch``, ``recorded``, ``present``, ``place`` and its
  pin block, the test fix. No production Java, POM, golden, count, floor,
  threshold or timeout changed. ``sha256sum`` of the committed launcher:
  ``fe1b018a...``. ``--preserve-status`` cannot hide a hang: the shutdown
  bounds (20-30 s) are far under the 300 s cap, so a PDV that does not end
  still fails ``exited()``.
* **My own red, a case the agent did not use**: a sandbox at ``5913560``
  with one present file corrupted (``scratch/phase06/artefacts/v2024.01.0__comet.linux.exe``,
  one byte): rc 1, "is present with SHA-256 3ac64f93..., not the pinned
  2834f928...; it is not overwritten", nothing else written under
  ``scratch/``. Sandbox removed.
* **Three runner runs** (*Runner runs relied on*), read from the jobs' own
  logs: 46345438261 (provisioning green; Maven Central 429);
  46345784710 (provisioning green; ``cometgui-tools`` red on one test, the
  uutils ``timeout``); **46349149312 at ``5913560``**: steps 1-7 green (x11
  17 s, inputs 93 s), ``cometgui-tools`` **SUCCESS** 4:54 -- all 13 classes
  red in run 46330660173 now green on the runner -- then
  ``cometgui-install`` FAILURE after 44 s, 1090 tests, 2 failures:
  ``RealBinaryProbeTest.theRealSymbolVersionFailure`` (the stub, absent)
  and ``HostCxxRuntimeTest.whatIsReadIsInsideTheBracket`` ("refused naming
  GLIBCXX_3.4.32 ... but this class read 3.4.35").
* ``docs-build.sh`` and ``--only workflows,docs,traceability,proteome`` at
  the tree's head: ``docs-build.sh`` rc 0; 4 PASS (workflows 23, docs 1, traceability 8, proteome 19), about 110 s (``_build/p16-orch/gates-7d.log``).
* ``git status`` (only my work log); no Maven or Java process of mine; no
  injection file; ``/tmp/cometgui-*-probe-*`` 0.

**Owed at acceptance** (after tier 1's answer and the remaining rounds): my
own ``--only pipeline``, ``hardening``, ``pdv`` and ``limelight`` after the
last change, the one-byte red on a runner (P16-16), the full job green on a
``phase16/`` branch with every suite's outcome, and the job's time against
its 90 minutes.

Unit 7d, round 2 -- the job in a Debian 12 container: stopped, the job does not fit in 90 minutes (2026-11-30)
--------------------------------------------------------------------------------------------------------------

One fresh agent (P16-17), brief ``scratch/p16/orch/briefs/u7d-2.txt`` (copy
in ``_build/p16-orch/briefs/``); report ``_build/p16u7d2/REPORT.txt``.
Commits ``f803484``, ``7b90daf``, ``e2fd73e``. Nothing rejected. **Not
accepted: stopped** on tier 1's condition 5 of the round-1 ruling, which
round 2's condition 6 keeps: the job does not fit in its 90 minutes. The
container works; PIT does not fit (*Blockers escalated*, the eleventh
orchestrator).

**What landed.** The whole pull-request job runs in
``docker.io/library/debian@sha256:bcaa875e...a82e`` (the linux/amd64
manifest of ``bookworm`` = 12.15 on 2026-11-30, built 2026-11-23, glibc
2.36-9+deb12u14, libstdc++6 12.2.0-14+deb12u1 -- this host's versions),
written once, in ``pull-request.yml``. Step order: a checkout without
``.git`` (the image has no git); ``scripts/ci/container-packages.sh`` as
root -- 93 packages (gcc, git, curl and certificates, python3-venv, procps
and their closure, found from the image's own package list against this
host's), each by name, exact version and SHA-256 from
``scripts/ci/debian-12-container.tsv``, from ``snapshot.debian.org`` at
``20261029T200000Z``, apt's signature and hash checks on, every ``.deb``
held to its row before anything is installed and the installed set
required to be exactly the image's plus the 93; a second checkout, now a
git repository; ``scripts/ci/container-user.sh`` as root -- user
``cometgui`` with the runner account's uid, given the checkout, proved
unable to read a mode-000 file of its own; every later step through the
job's default shell ``runuser -u cometgui -- bash ...``. The 139 X11
packages from the same snapshot, the same pins (``fetch-x11stack.sh``).
``stub.c`` committed as ``scripts/fixtures/libboost-filesystem-stub.c``,
bytes unchanged (``d8ee0333...``); the provisioner builds the stub with
``gcc -shared -fPIC`` (found by reproduction; no record of the original
commands exists) and holds it to this host's ``a5ca5f96...``, the build
being reproducible. ``check-workflows.py``: the image by a 64-hex digest,
the default shell, ``shell: bash`` only on the two root steps, the step
order, both new scripts required; six new self-test cases, the
``workflows`` floor 23 to 29. Words in ``test_fixtures.rst``,
``e2e_harness.rst``, ``testing.rst``. No production Java, POM, test,
golden, count, floor (but the raised ``workflows`` floor), threshold or
timeout changed.

**What I ran and saw myself:**

* The diff: the workflow, both root scripts, the package list's head and
  reader, ``fetch-x11stack.sh``, the provisioner's stub block,
  ``check-workflows.py``'s image check, the floor. ``sha256sum``: both
  ``stub.c`` copies ``d8ee0333...``; the ``.so`` ``a5ca5f96...``; my own
  build of the committed source with this host's gcc gives the same.
* **My injection** (a sandbox ``git archive`` of ``a7f4e60``, recorded in
  ``_build/p16-orch/INJECTION-IN-PROGRESS.txt``): ``check-workflows.py``'s
  image check disabled (``elif False and not PR_IMAGE_RE...``; the old
  line gone). ``check-workflows.sh --self-test``: rc 4, 30 ok and one
  ``FAIL PR container image by a tag alone exit 0 (expected 1)``.
  Restored, ``sha256sum -c`` OK: rc 0, 31 ok, "29 damaged copies
  rejected, the undamaged one accepted". Sandbox and record removed.
* **The runner red on a one-byte wrong pin** (P16-16), run 46357608779:
  red at the packages step as root in the container on ``gcc-12``'s pin,
  nothing installed (*Runner runs relied on*).
* **The container run**, 46357607355, read from the job's own log:
  provisioning green; the reactor **BUILD SUCCESS** in the container --
  parent 12 s, domain 32 s (1239 tests), provenance 48 s (709), process
  1:00 (286), results 1:32 (1312), tools 3:55 (1194), install 1:04 (1090),
  params-comet 1:09 (2123), params-percolator 10 s (68), workflow 5:08
  (1079), ui 3:09 (849), app 22:52 (601, 91 skipped: the opt-in end-to-end,
  upstream and sandbox classes), architecture 15 s (40); 0 failures, 0
  errors. The two Debian-12-bound tests green there:
  ``HostCxxRuntimeTest`` 16 of 16, ``RealBinaryProbeTest`` 11 of 11.
  **The two watched risks**: ``FileSizeLimitRunTest`` 2 of 2;
  ``LimelightUploadUiTest`` 4 of 4 in 53 s, its walk of ``/home/cometgui``
  193 directories and 47 files, none newer than the cut-off.
  ``PdvControllerRealPdvTest`` 3 of 3 (the container's ``timeout`` is
  GNU's; the round-1 fix, ``--preserve-status``, is accepted by me: it
  keeps PDV's own status under either ``timeout`` and cannot hide a hang,
  the cap being unchanged). Then PIT unfinished at the timeout.
* At ``a7f4e60`` (``e2fd73e``'s code): ``--only pipeline,pdv,limelight``
  side by side, 3 PASS (37 steps, 107 and 130 controls), 2181 s wall;
  ``--only hardening`` alone on a quiet tree, PASS, 35 controls, 598 s;
  ``docs-build.sh`` rc 0; ``--only workflows,docs,traceability,proteome,
  flakiness,quality``, 6 PASS (29, 1, 8, 19, 44, 42), 172 s.
* ``git status`` clean but my work log; no Maven or Java process of mine;
  no injection file; ``/tmp/cometgui-*-probe-*`` 0.

**Owed at acceptance**, after tier 1's answer: one full green job with its
time against 90 minutes, and my own ``--only`` runs again for whatever the
next change touches. The one-byte runner red and the ``--only pipeline``,
``hardening``, ``pdv`` and ``limelight`` runs at ``e2fd73e`` are done.

Unit 7d, round 3 -- PIT as its own required check, in nine pieces: not accepted, two flaky tests and Maven Central's 429 (2026-12-01)
-------------------------------------------------------------------------------------------------------------------------------------

One fresh agent (P16-18), brief ``scratch/p16/orch/briefs/u7d-3.txt``
(copy in ``_build/p16-orch/briefs/``); report ``_build/p16u7d3/REPORT.txt``.
Commits ``bd13a85`` (the font stack from ``snapshot.debian.org``),
``eacb761`` (PIT as the job ``mutation``), ``2f39d4b`` (R3-T),
``3d7d7a7`` (the timeouts, the figures, the owner's steps). Nothing
rejected. **Not accepted**: the owner's condition "the PIT pieces green,
with their times" is met only across runs, and the last full run
(46536764436) found two flaky tests and a third Maven Central 429.

**What landed.** The gate job keeps every step; its gates step runs
``build.sh --only gates --gates-without-pit`` (coverage, the class audit,
ArchUnit, every target entry compiled in a switched-on module, the
``OFF`` check). A second job ``mutation`` (check names ``PIT mutation
gate -- cometgui-<module>``), a matrix of nine pieces, one per module
that switches the gate on, ``fail-fast: false``, the same container by a
YAML alias of the one digest line, the same user, the gate job's nine
provisioning steps, then ``mutation-piece.sh M`` -> ``build.sh
--pit-piece M``: ``-pl M -am install`` into a fresh
``_build/pit-piece-repo`` (``_build/m2repo`` only read, as Maven's
chained tail), then PIT ``-pl M`` by the POM's targets, mutators,
threshold and threads rule, graded by the same function in a "piece"
mode (``STALE``/``OUTSIDE`` added; ``OFF`` left to the gate job). A
plain ``scripts/build.sh`` still runs and grades the whole PIT.
``check-workflows.py`` reads the split and ``pom.xml``'s targets and
refuses a dropped or doubled package (nine new self-test cases, 38
damaged copies; the ``workflows`` floor 29 to 38). Each piece's timeout
by ``ceil(2 x measured seconds / 60)`` from run 46494894019, at most
360: domain 10, provenance 17, process 31, tools 247, install 34,
params-comet 35, params-percolator 9, results 86, workflow 172; the gate
job stays 90. ``testing.rst``: the figures, the rule, and the owner's
steps to make the ten checks required (*Making the mutation gate
required*). R3-T: ``Phase00NormalizerTest`` normalises against the
checkout the outputs were made in (``Phase00Normalizer.madeIn``), a
test-only defect from 7c round 2 that the ``tests`` control's
linked-``scratch/`` sandbox exposed (4 of 9 red there before, 9 of 9
after).

**What I ran and saw myself:**

* The diff of ``build.sh`` (the two new options, the piece mode, the
  reactor check), the workflow and the round-2 timeouts; no POM,
  production Java, threshold, mutator or target changed.
* **My injection**: ``check-workflows.py``'s "package in two pieces"
  refusal disabled (``len(owners) > 1`` to ``> 99``; recorded in
  ``_build/p16-orch/INJECTION-IN-PROGRESS.txt``):
  ``check-workflows.sh --self-test`` rc 4, exactly one ``FAIL PIT target
  package in two pieces exit 0 (expected 1)``, 39 ok. Restored,
  ``sha256sum -c`` OK, rc 0, "38 damaged copies rejected, the undamaged
  one accepted".
* **Runner runs**, read from the jobs' own logs (*Runner runs relied
  on*): 46494894019 -- the gate job green in 54 min 45 s, every step
  reached for the first time; all nine pieces green at 360 (the slowest
  tools 2:03:22), PASS lines summing to the 47 target packages, 0
  ``BELOW``; check-run names read from api.github.com. 46518512248 (final
  timeouts) -- the gate job green in 49 min 17 s, eight pieces green, the
  workflow piece red at Central before PIT. 46518515613 -- **red as
  planted**, params-percolator ``BELOW ... validation 11/15 73.3%``, the
  four survivors named, everything else green (gate 54 min 4 s; workflow
  piece 1:47:23, within 172). 46536764436 -- the gate job red on Central's
  429; the workflow piece red on two flaky tests (below); eight green.
* At ``fffeed4`` (7d round 3 and unit 8 together), quiet tree:
  ``docs-build.sh`` rc 0; ``--only
  workflows,docs,traceability,proteome,quality,flakiness,sbom`` 7 PASS (38,
  1, 8, 19, 42, 44, 8); ``--only hardening`` alone PASS, 35 controls, 606
  s; ``--only tests,pipeline,e2e`` side by side: **tests PASS, 87
  assertions, 5794 s**; **e2e PASS, 50 controls, 1646 s**; shared
  resources unchanged; **pipeline FAIL** on one nightly matrix row,
  ``offer:percolator:3.07.1:linux-x86-64`` -- "unexpected HTTP status 618
  from https://github.com/percolator/percolator/releases/download/rel-3-07-01/..."
  (GitHub's release download; logs ``_build/p16-orch/acc12/pipeline-run1.log``,
  ``matrix-run1.log``); **rerun alone: PASS**, 37 steps, 51 across
  nightly and release, 0 unexpected, matrix RUN-FAILED 0, 2859 s. A
  first run of that batch was stopped by me and restarted: I had written
  a brief under ``scratch/`` while it ran, which its shared-resource
  fingerprint would rightly have refused.
* The agent's ``--only tests`` at ``2f39d4b`` (``_build/p16u7d3/tests-control-2.log``):
  PASS, 87, control M reached.
* ``git status`` clean but my work log; no Maven or Java process; no
  injection file; ``/tmp/cometgui-*-probe-*`` 1 found after the stopped
  batch and removed, 0 after.

**Why not accepted, and round 4.** Run 46536764436, the same commit as
the green runs: (1) the workflow piece's install step red in two
cometgui-workflow tests, 1079 run, 2 failures --
``EngineLifecycleTest.theEnginesThreadsAreDaemonsAndEndWithTheRun:124``
"cometgui-run-events-1 outlived its run" (30.07 s) and
``PercolatorCancellationTest.cancelWhilePercolatorRuns:119`` "Multiple
Failures (2 failures)" (0.047 s); no stack trace in the log. Green in six
earlier runner executions of the module, so flaky on 4 cores; a defect to
fix at its cause (owner, 2026-10-01). The first test gathers every
engine thread in the JVM, so a thread left by an earlier test would fail
it. (2) The gate job red on Maven Central's "429 Too Many Requests" for
``org.junit:junit-bom:pom:5.14.4``, the first artefact resolved; the
third such refusal (runs 46345438261, 46518512248 -- there "Could not
find" -- and 46536764436). Two of the last 20 jobs. **Round 4's brief**
is ``scratch/p16/orch/briefs/u7d-4.txt`` (copy in
``_build/p16-orch/briefs/``; the owner's section and build economy
verbatim, checked by program): the two flaky tests fixed at their cause,
a runner red made diagnosable; it **excludes** the 429, which is
tier 1's to rule on (*Blockers escalated*, the twelfth orchestrator).
**Owed at acceptance:** the round-4 fix signed off; one run with the
gate job and all nine pieces green at the final timeouts; my own
``--only`` runs for what round 4 changes.

Unit 7d, round 4 -- the 429 retry and the two flaky tests at their cause (accepted 2026-12-01; 7d accepted)
-----------------------------------------------------------------------------------------------------------

One fresh agent (P16-19), brief ``scratch/p16/orch/briefs/u7d-4.txt``
(copy in ``_build/p16-orch/briefs/``), amended by me with part E and tier
1's 2026-12-01 section verbatim; report ``_build/p16u7d4/REPORT.txt``.
Commits ``65ece3f`` (the retry, its proof and check; the piece's failed
build prints each failed test's trace), ``43e6ecc`` (the fix, in the test
fixture), ``5bf72ea`` (one 30 s deadline for all engine threads),
``81a2a48`` (``testing.rst``); mine ``3378f85`` (the repair below).
Nothing rejected. No production Java changed.

**The causes** (the agent's, checked by me against the code and its
logs). ``PercolatorCancellationTest``'s "Multiple Failures (2 failures)":
``RealProject.CountingRunner`` recorded a launch only after the process
service returned, while the stand-in Percolator prints its pid at once, so
the test could read an empty launch list -- ``assertEquals(1, 0)`` and
``get(0)`` out of bounds, exactly two. ``EngineLifecycleTest``'s
"cometgui-run-events-1 outlived its run" follows from it: the failed test
never cancelled its run, whose stand-in lives 300 s, and the lifecycle
test, later in the same surefire JVM, checks every engine thread. Fixed in
the fixture: output is handed on only after the launch is recorded (a
latch, no wait, no bound changed); ``RealProject.close()`` stops a tool
still running and fails naming it, so a leak is red in the test that made
it; the lifecycle test still checks every engine thread within 30 s and
its red names each thread, whether an earlier test left it, and its
stack. Repetitions (agent's, one JVM each in surefire's order, disjoint
4-core ``taskset`` sets): the pair under load **23 of 100 red before, 0
of 100 after**; the whole module quiet 24 runs before and 24 after, 0 red
(1079 tests each). **The retry**: ``.mvn/maven.config`` sets Maven's own
transport (resolver 1.9.27, HttpClient) to retry 429 and 503 only,
``Retry-After`` honoured up to 60 s, otherwise 20/40/60 s, at most 3 more
requests: worst case 180 s of waiting **per request** -- my reading of
tier 1's "bounded total wait", recorded for tier 1. The defaults (5/10/15
s) were spent on the runner: run 46536764436's request and its 429 were
30.4 s apart. Run 46518512248's "Could not find" was a fresh 404 1.3 s
after Maven started, which no 429/503 policy covers, by design.

**What I ran and saw myself:**

* The diff: ``.mvn/maven.config``, ``RealProject``, ``EngineLifecycleTest``,
  ``build.sh``'s ``maven_test_failures`` (``--pit-piece`` only; nothing on
  green), ``check-workflows.py``'s ``download_retry_problems``,
  ``maven-retry-proof.py``, the floors; ``PercolatorCancellationTest``'s
  assertions unchanged (its stand-in predates this round); no
  ``rerunFailingTestsCount``, loop, skip or quarantine.
* **My injection 1** (``.mvn/maven.config``, recorded): the interval line
  deleted -- ``check-workflows.sh`` rc 1 naming it; then **interval 20000
  to 1000 -- ``check-workflows.sh`` rc 0 (a gap)** while
  ``maven-retry-proof.py --only 429-for-45s-then-ok`` went red (4 requests
  at 0, 1, 3, 6 s). Restored, ``sha256sum -c`` OK. **My repair**
  ``3378f85``: the check requires the wait with no ``Retry-After`` to total
  at least 60 s (twice the 30.4 s seen; the setting waits 120 s); a seventh
  retry case in its self-test, red for its own message (one occurrence of
  "must outlast at least 60 s", none on the real tree); the ``workflows``
  floor 44 to 45; ``testing.rst`` to match.
* **My injection 2** (production, recorded):
  ``RunExecution.cancel()`` no longer calls ``requestCancellation()``;
  ``taskset -c 0-3`` surefire of ``PercolatorCancellationTest`` then
  ``EngineLifecycleTest``: the cancel test **red** in 61.7 s with the
  suppressed "the project closed with a tool it launched still running ...
  stopped: [.../bin/percolator (pid N)]", and the lifecycle test after it
  5 of 5 green -- the leak contained in the test that made it. Restored,
  ``sha256sum -c`` OK; the stand-in's pid gone.
* ``maven-retry-proof.py`` in full at ``3378f85``: **11 of 11** as stated
  (never-clearing 429 red after 4 requests, "status code: 429, reason
  phrase: Too Many Requests" in Maven's log; never-clearing 503 red at 0,
  20, 60, 120 s; ``Retry-After: 3600``, 404 and 500 one request each; one
  429 then green; 45 s of 429 green at 0, 20, 60 s; the same with the
  setting removed red at 0, 5, 15, 30 s).
* ``mvn -o -B -pl cometgui-workflow -am verify`` at ``3378f85``: BUILD
  SUCCESS, 8010 tests (workflow 1079), 0 failures, 3 skipped, coverage
  checks met.
* **Runner run 46590636892** (``phase16/pr-pipeline-9``, ``81a2a48``),
  read from the ten jobs' own logs (``_build/p16-orch/prp9/``): **all ten
  green at the final timeouts.** Gate job 44 min 21 s against 90 (Maven
  40:37, 10,590 tests, 0 failures; ``PercolatorCancellationTest`` and
  ``EngineLifecycleTest`` green; every step through the flakiness policy
  success). Pieces: params-percolator 5:06 (9), domain 5:27 (10),
  provenance 8:42 (17), params-comet 14:21 (35), install 15:21 (34),
  process 17:30 (31), results 43:07 (86), workflow 1:27:50 (172; its
  install of the module, tests included, BUILD SUCCESS), tools 1:39:00
  (247); PASS lines 7+7+8+6+1+1+4+9+4 = **47 packages**, 0 ``BELOW``,
  each "OK: PIT piece".
* At ``3378f85``, quiet tree: ``--only tests,pipeline,workflow``:
  **tests PASS 87, 5778 s**; pipeline PASS 37 steps, 2903 s; workflow PASS
  110, 513 s; ``.venv`` and the shared resources unchanged.
  ``--only hardening,quality,workflows,flakiness``: hardening PASS 35, 609
  s; quality PASS 42; **workflows PASS 45**; flakiness PASS 44.
  ``docs-build.sh`` rc 0. ``e2e`` not run: no engine, interface or
  packaging behaviour changed, ``build.sh``'s change is in
  ``--pit-piece`` only, and the retry is inert offline.
* ``git status`` clean; no Maven or Java process; no injection file;
  ``/tmp/cometgui-*-probe-*`` 0.

**7d is accepted**: the owner's four conditions (one full green gate job
with its time, 44 min 21 s against 90; the PIT pieces green with their
times; the planted red, run 46518515613; my own ``--only`` runs) and
tier 1's 2026-12-01 conditions. **For tier 1:** my repair ``3378f85``
touches only the static check and is not in run 46590636892 (its gate
job ran ``check-workflows.sh`` at ``81a2a48``); my reading of "bounded
total wait" as per request; from the agent, ``check-workflows.py``'s
self-test grades each case by exit code alone (a case red for another
reason would pass), and ``NoFixedSleepInStepsTest`` reads the live source
tree.

Unit 8 -- the launcher and the release scripts (accepted 2026-12-01)
--------------------------------------------------------------------

One fresh agent, brief ``scratch/p16/orch/briefs/u8.txt`` (brought up to
date by me: its dependence on 7d, 7d's files not its own, the brief's
obligation 7 quoted); report ``_build/p16u8/REPORT.txt``. Commits
``55e7458``, ``1af4e22``, ``fffeed4``. Nothing rejected.

**What landed.** Linux: ``packaging/linux/CometGUI.sh``, installed as
``bin/CometGUI`` (jpackage's native launcher moved to ``lib/CometGUI``):
a user's working UTF-8 locale is left alone; otherwise ``LC_CTYPE`` is
set to a UTF-8 locale (``LC_ALL`` only when it must), a warning if none
exists, then ``exec`` with the arguments unchanged. A locale counts as
UTF-8 only when ``locale charmap`` says so with no warning (the agent
found the per-category fallback that fools a simpler test).
``scripts/package/check-launcher-locale.sh`` (15 rows graded on the
JVM's own ``sun.jnu.encoding``; self-test of 8 damaged launchers), run on
every image build; smoke checks S12-S14 through the installed launcher
with no locale, ``LANG=C`` and ``LC_ALL=POSIX`` from an accented
directory; ``TierBLocaleControlTest`` installs Comet into an accented
home through the installed launcher. ``--enable-native-access``
unchanged and still required. ``release-package.sh`` (archive, its
``.sha256``, the SBOM beside it, in ``_build/release/linux/``),
``release-checksums.sh`` (``SHA256SUMS``, ``--verify``, self-test),
``release-smoke.sh`` (verifies, installs that exact archive, S1-S14; exit
70 through ``release-smoke-unbuilt.sh`` on macOS and Windows). macOS and
Windows launchers unchanged, with what only a runner can show named for
units 9 and 10. The ``e2e`` harness now requires S1-S14 (was S1-S11), a
tightening.

**What I ran and saw myself:**

* The diff: the launcher script, the e2e harness and release.yml changes,
  the stub for the unbuilt smoke; no production Java or POM changed; the
  Java changes are opt-in end-to-end test classes; new files carry
  today's header unchanged (``D-009`` is unit 14's).
* **My injection**: ``export LC_CTYPE`` deleted from
  ``packaging/linux/CometGUI.sh`` (recorded; the line gone, count 0):
  ``check-launcher-locale.sh`` against the pinned JDK's java, rc 1, "4 of
  15 row(s)" -- L1, L2, L3 and L11 ``jnu=ANSI_X3.4-1968``. Restored,
  ``sha256sum -c`` OK, rc 0, 15 of 15 PASS.
* The same ``--only`` runs as 7d round 3 above, at ``fffeed4``: ``e2e``
  PASS 50 (its Tier B and smoke S1-S14 included), ``pipeline`` PASS on
  the rerun, ``hardening``, ``workflows``, ``sbom``, ``docs``,
  ``traceability``, ``quality`` PASS; ``docs-build.sh`` rc 0;
  ``mvn -o -B -pl cometgui-app -am verify -DskipTests`` BUILD SUCCESS, 4 min 13 s (Spotless clean, Checkstyle, SpotBugs 0). The
  whole cometgui-app test suite was not rerun: no production code or
  POM changed, and the changed classes are the opt-in end-to-end ones
  the ``e2e`` control runs.

**For later units** (from the agent, checked against the tree): a
``.deb`` or ``.rpm`` must be built from this app-image or the locale
launcher is lost (9); the release steps have never run on a runner (9);
the ``release-e2e-*.sh`` stubs still say ``release-package.sh`` is a stub
(10); ``releasing.rst`` still says it does not exist (13); STATUS's risk
item 1 and the phase document's warning should record Linux as repaired
(tier 1); a JVM started some other way in a non-UTF-8 locale still
ignores an accented ``XDG_DATA_HOME``.

Unit 9 -- the release workflow on three runners (accepted 2026-12-02, fifteenth orchestrator)
---------------------------------------------------------------------------------------------

Rounds 1-3 by three agents (P16-20, P16-21, P16-22; reports
``_build/p16u9/REPORT.txt``, ``r2/REPORT.txt``, ``r3/REPORT.txt``); the
fourteenth orchestrator approved D1 (the Windows guard) and Q1, and stopped
before signing off. **Signed off by me**, every check run myself:

* **Diff read**, ``653a811..b73e0f2`` (unit 9's commits ``98c434e``,
  ``92e6e12``, ``59fd599``, ``7558cd5``, ``9908c6b``, ``77e7809``,
  ``d8598b7``, ``aee461e``, ``f3928aa``, ``9ad5da6``, ``b73e0f2``): the
  version 1.0.0 written once in ``pom.xml`` with the enforcer's
  ``reactorModuleConvergence`` in the parent's own execution; the 0.x
  refusal before jpackage with its graded self-cases; the WiX pin; the
  Windows junction's cause; ``release.yml``'s order (platform checks,
  manifest, docs, SBOM before packaging; signing and publish last, exit
  70); the Linux smoke in the Debian 12 container by the pull-request
  job's digest; S15; ``NarrowCommandLineGuard`` and its one call in
  ``ProcessService.launch``. Nothing weakened: no gate, pin, timeout or
  threshold loosened; ``check-workflows.py`` additive (floor 47 to 48).
* ``mvn -o -pl cometgui-process -am verify``: BUILD SUCCESS, 1239 + 307
  tests, 0 failures; ``enforce-one-version`` executed and passed.
* **Targeted PIT** (``NarrowCommandLineGuard``, ``ProcessService``): 54
  generated, 52 killed, 2 ``TIMED_OUT`` on pre-existing lines (241, 284;
  ``git blame`` 2026-10-11 and 2026-08-31), 0 survived, 0 no coverage.
* **My injections**, each recorded in
  ``_build/p16-orch/INJECTION-IN-PROGRESS.txt``, restored, ``sha256sum
  -c`` OK: the guard's loop from argument 1 (``theProgramPathIsChecked``
  red, 21 run, 1 failure); a module naming parent ``0.1.0-SNAPSHOT``
  (``mvn validate`` red, ``ReactorModuleConvergence``); the 0.x check
  accepting 0 (``build-app-image.sh`` died "the app-version check graded
  0.1.0 accepted ... the check itself is broken"). S15's decoy check is
  held by ``smoke-installed.sh --self-test``'s two variants
  (``java-from-path``, ``java-home``), which the ``e2e`` control runs.
* ``docs-build.sh`` green (after fixing my own work-log underline).
* **Gates at** ``2340531`` (``_build/p16-orch/u9s/``): ``workflows`` 48,
  ``traceability`` 8, ``manifest`` 43, ``flakiness`` 44 PASS; ``docs`` red
  once on my work-log underline, then PASS at ``33f494b``; ``hardening``
  35 controls PASS (598 s, alone); ``pipeline`` 38 steps PASS (2076 s,
  ``--jobs 1``; the real manifest verification exit 0 in both jobs);
  ``e2e`` 50 controls PASS (1765 s, ``--jobs 1``). ``/tmp/cometgui-*-probe-*``
  0.
* **Runner evidence**, release run 6 (46796853883, ``16ffc1b`` + trigger
  ``7ac26d9``; *Runner runs relied on*): Linux, Windows and macOS each
  green through package, checksums, SBOM, smoke and no-test-bridge to
  their expected end, Tier B exit 70. Linux: S1-S15 PASSED in the Debian
  12 container; the archive ``CometGUI-1.0.0-linux-x86_64.tar.gz``.

**What it does not show** (obligation 7): a hosted runner is a fresh
machine with the image's own software, so this is evidence for the
automated half of gate item 3 on each platform -- install, first start,
locale, clean stop, uninstall -- not for the Definition of Done workflow
(units 10, 10b), nor for a real user's Mac or Windows install (the
owner's), nor for signing or notarisation (none; the step exits 70
naming what it would need, P16-5). **Residue** (tier 1's, recorded by it
2026-12-02): the Windows code-page limitation, written for users in unit
12; the ``comet.params`` route measured in unit 10.

Unit 9b -- GitHub's API rate limit waited out once in ``manifest-verify`` (accepted 2026-12-02, with unit 9 after release run 6)
--------------------------------------------------------------------------------------------------------------------------------

Under the owner's answer of 2026-12-02 (brief, ``p16b-owner-1202``). Round
1 (``5aced3f``) wrote the production change and ten stub cases, then hung
in a tool call that never ran; round 2 (``ad02071``, ``4534e17``,
``ebfadf3``, ``e6d6f83``) reviewed it without a production change, added a
``Retry-After``-as-date case and a runaway-wait guard in the self-test's
fake sleep (red on the old self-test: a hang killed by ``timeout`` at 40 s),
made five injections (wait removed; bound check removed; bound 3700 s;
once-per-run removed; ``Date`` header ignored), each red, and wrote the
words and the timeout arithmetic (at most 66 min 49 s of the release job's
360 with the wait at its bound; the nightly job about 61 of 360).

**My checks.** Read ``5aced3f`` and the round 2 diff: the wait sits in
``fetch`` (every download and listing passes through it); only a 403/429
with ``x-ratelimit-remaining: 0`` and a numeric reset, or a parseable
``Retry-After``, is a ``RateLimited``; the bound (3600 s, margin 5 s
included) is checked before any sleep; ``rate_limit_wait_spent`` is
``init=False`` on the run's one ``Endpoints``; the wait is GitHub's reset
less the response's ``Date``; only six named headers are printed; no
workflow, timeout, rule 5, ``ATTEMPTS`` or ``RETRY_DELAYS`` changed. My
injection into ``manifest_verify.py`` (any ``x-ratelimit-remaining``
counted as spent): self-test exit 7, "FAIL a 403 whose rate-limit headers
are not spent (remaining 5)"; restored, ``sha256sum -c`` OK. **Sign-off
repair (mine, ``2340531``):** the ``manifest`` control's floor raised 32 to
43, the cases the self-test now grades (round 2 left it, the brief having
allowed only words in that file); shown red at 44 ("graded 43 cases, fewer
than the recorded floor of 44") and green at 43; ``testing.rst``'s
sentence on the floor updated. Round 2's real run from this host: VERIFIED,
63 records and members, 4 listings, not rate-limited (the wait did not
fire). The gates and the runner run are recorded with unit 9's sign-off.

Unit 10a -- Linux's three release end-to-end steps real; the ``comet.params`` route measured on Windows (accepted 2026-12-02, sixteenth orchestrator)
-----------------------------------------------------------------------------------------------------------------------------------------------------

Round 1 (P16-24; ``97a3185``, ``e48db4a``, ``2b77cf9``, ``1e0177c``;
report ``_build/p16u10a/REPORT.txt``) and round 2 (P16-25; ``be6213a``
the words after release run 7, ``6cad55c`` the release end-to-end steps'
self-tests held by the ``e2e`` harness's control P; report
``_build/p16u10a/r2/REPORT.txt``). **Signed off by me**, every check run
myself (logs ``_build/p16-orch/u10as/``):

* **Diff read**, both rounds: ``release-e2e.sh`` (the release directory
  verified, the archive Tier B installs ``cmp``-identical to the one
  ``SHA256SUMS`` names, one Maven run, graded from that run's surefire XML,
  re-verified after; the Limelight step grades steps 26-27 by name from
  the canonical run's kept, digested reports; exit 70 naming unit 10b off
  Linux), ``release_e2e_grade.py``, the three one-line wrappers, Windows
  check 5, the flakiness registry naming ``release-e2e.sh``, round 2's
  ``--self-test`` branch (a stand-in tree, no Maven) and control P's two
  new checks (exit 0 and the whole PASSED line, count included). No Java
  changed; nothing weakened; no golden, pin, floor or timeout moved.
* **My production injection** (sandbox of ``673941b``):
  ``WeightsSummary.rank`` reversed -- the canonical step exit 1,
  ``learnedWeights`` FAILED on the ranks, 17 of 24 ran and passed; the
  Limelight step exit 1. Restored, ``sha256sum -c`` OK.
* **My grader injections** (copies): a skip counted as passed -- the
  self-test 3 of 14 red; the stale-report check removed -- 1 of 14 red
  ("MISSED a stale report"). Round 1 left that self-test held by no gate
  (my finding); round 2 holds it in control P, and showed P red through
  the harness on a skip counted as passed (11 passed, 2 failed) and on
  ``release-e2e.sh`` skipping the ``cmp`` (12 passed, 1 failed).
* ``docs-build.sh`` green (round 2, and the ``docs`` control below).
* **Gates at** ``6cad55c`` (``gates.progress``): ``workflows`` 48,
  ``docs`` 1, ``traceability`` 8, ``flakiness`` 44 PASS (108 s together);
  ``hardening`` 35 PASS (599 s, alone); ``pipeline`` 38 steps PASS (3228
  s, ``--jobs 1``; the three release end-to-end steps real and green in
  the sandbox: canonical 78 s, Limelight 0 s, no-XML 54 s; the time grew
  from 2314 s mostly in the nightly link check, 1832 s -- unit 16's item);
  ``e2e`` 52 controls PASS (1757 s, ``--jobs 1``; 50 before, the two new
  self-tests among them). These reruns at a clean ``HEAD`` also settle
  tier 1's question: the hung 9b agent's injection into
  ``manifest_verify.py`` reached none of 10a's gates.
  ``/tmp/cometgui-*-probe-*`` 0, ``/tmp/release-e2e-self-test.*`` 0.
* **Runner evidence**, release run 7 (46819694076; *Runner runs relied
  on*): Linux's three release end-to-end steps PASSED in the Debian 12
  container on the exact archive (3 min 19 s, 0 s, 1 min 18 s); Windows
  and macOS exit 70 naming unit 10b; check 5 measured. Round 2's words
  state it.

**What it does not show** (obligation 7): Tier B on a fresh hosted Linux
runner in Debian 12, not on a desktop with a real display (step 25's PDV
figure stays unproved, E6), and not Windows or macOS Tier B (unit 10c,
P16-26). **For unit 16:** ``testing.rst``'s e2e gate row still quotes 48
graded checks (now 52); control P takes about 800 s on this host (296-326
s earlier), almost all ``smoke-installed.sh --self-test``; the app-image
archive is not byte-reproducible run to run (three P builds differed in
size) -- not a defect of 10a, whose ``cmp`` is within one job.

Unit 10b -- on Windows, a Comet file in a folder with a non-plain letter is refused before Comet starts (accepted 2026-12-03, sixteenth orchestrator)
-----------------------------------------------------------------------------------------------------------------------------------------------------

Under the owner's answer of 2026-12-02 (brief, ``p16b-owner-1202b``,
option A) and P16-26. Round 1 (``f0aa254``, ``82258ba``, ``d49c029``,
``0b1bbb6``; ``_build/p16u10b/REPORT.txt``) and round 2, words after the
runner run (``4c53893``; ``_build/p16u10b/r2/REPORT.txt``). **Signed off
by me** (logs ``_build/p16-orch/u10bs/``):

* **Diff read.** ``CometParamsPathGuard`` (``org.cometgui.params.comet.validation``,
  PIT-gated): on Windows only, every code point above U+007F in
  ``database_name`` and each parameter the release metadata gives the
  PATH validator -- for both offered releases ``database_name``,
  ``peff_obo``, ``compoundmods_file``, ``spectral_library_name``,
  ``protein_modslist_file`` -- one refusal per parameter naming the
  parameter, its display name, the path, each character with its U+ code,
  and ``C:\proteomics``; one call in ``PreRunChecks.check``, so readiness
  shows it and ``prepare`` throws ``RunBlockedException`` before a run
  directory exists, in every index mode. Delivery, ``comet.params``
  bytes, goldens and provenance unchanged; Linux and macOS refuse
  nothing. Check 5c drives ``CometWorkflow.check``/``prepare`` through
  ``PreRunGuardProbe.java``.
* **My injection**: ``LAST_PLAIN`` 0x7F to 0xFF (Latin-1 passes) in the
  working tree, recorded in ``INJECTION-IN-PROGRESS.txt``:
  ``CometParamsPathGuardTest`` 7 run, 3 failures (``theLine``,
  ``oneRefusalPerParameter``, ``eAcuteAndLStrokeAreRefusedInEachParameter``:
  "expected ... holds 'é' (U+00E9) ... but was: <[]>"). Restored,
  ``sha256sum -c`` OK. The agent's red on the old code (the call
  removed): ``PreRunChecksTest`` 15 run, 2 failures.
* **Targeted PIT** over ``CometParamsPathGuard``: 18 generated, 18
  killed. ``/tmp/cometgui-*-probe-*`` 0 before and after.
* ``mvn -o -pl cometgui-params-comet,cometgui-workflow -am verify``: BUILD
  SUCCESS (1150 s); domain 1239, provenance 709 (2 skipped), process 307,
  results 1312, tools 1194 (1 skipped), params-comet 2130,
  params-percolator 68, workflow 1081; 0 failures; coverage checks met.
* **Gates** (batch from ``cbafcb0``; later steps at ``8aa316d``, which
  adds only ``handoffs/``): ``params`` 109, ``workflow`` 110, ``quality``
  42, ``docs`` 1 PASS (568 s, ``--jobs 4``); ``hardening`` 35 PASS (593
  s, alone); ``pipeline`` 38 steps PASS (2650 s); ``e2e`` 52 PASS (1758
  s). After round 2: ``--only docs`` PASS. The agent also ran the
  ``percolator``, ``results``, ``pdv``, ``limelight``, ``provenanceui``,
  ``shell`` and ``paramui`` controls green at ``0b1bbb6`` (not rerun by
  me: none reads the guard beyond the workflow module, whose control I
  ran).
* **Runner evidence**, release run 8 (46978526937; *Runner runs relied
  on*): Windows check 5c, 8 of 8 -- the ASCII control prepared on both
  releases; "é" and "ł" refused before Comet with no index mode on both
  releases, and on 2026.03.0 also "é" with the peptide index and "ł" with
  the fragment-ion index (six refusals); 0 run directories, 0
  ``comet.params``, 0 Comet outputs each. (My row for run 8 reads as if
  every mode ran on both releases; the six cases above are what the log
  holds -- round 2's agent caught it.)

**Process note:** round 1's agent wrote its report while its own
``--only e2e`` was still running; I waited for that run (PASS 52) before
relying on it. **Carried:** user pages and the known-limitations entry
(conditions 5 and 6) to unit 12, with ``failure-paths.toml`` scenario 20
(Unicode paths, Linux only) named there; the release end-to-end steps'
"unit 10b" exit-70 label to unit 10c; a Windows Tier B or RAW scenario
must keep its FASTA on an ASCII path (10c, 11). **For tier 1:** the guard
covers ``protein_modslist_file`` too (P16-26).

Unit 10c -- Windows and macOS Tier B as far as each goes (PARTIAL, 2026-12-03, seventeenth orchestrator)
---------------------------------------------------------------------------------------------------------

Rounds 1 (``ff29762``..``7ab03d4``), 2 (``72c055b``, ``265d54d``,
``7d649cd``), 3 (``8cf35ab``, ``05270c1``, ``0e4edc5``, ``2cf6355``,
``36f86cc``), 3b (``9023d69``, ``cb04494``, ``7619a83``) and 3c, the words
(``33980e9``). Release runs 9 to 12 (*Runner runs relied on*). Stopped at
tier 1's limit (``p16b-answers-1203``: at most runs 11 and 12) and graded
**PARTIAL**: neither Windows nor macOS passed the canonical scenario.

**What each platform reached (release run 12, 47070252643).** Linux: the
whole of Tier B on the exact archive (canonical 24 of 24, Limelight,
no-XML). Windows: the .msi installed, launched with the test bridge,
``launch`` passed (Cp1252 report, jpackage's PATH rule), Comet 2026.03.0
installed and probed with ``THERMO_RAW_WINDOWS`` observed; red at step 15,
Percolator 3.07.1's ``XML_OUTPUT``/``XML_DECOY_OUTPUT`` not observed by
the product's probe (cause unknown). macOS arm64: the .dmg installed,
launched, Comet native and Percolator 3.07.1 under Rosetta 2 installed and
probed with XML observed; red at the install step's wait on the Run
section (the product's default Percolator there before Limelight is
enabled is the managed 3.09, not installed; a harness expectation true
only on Linux). **Named remainders, PARTIAL, never passes:** those two
reds and everything after them on Windows and macOS (the rest of the
canonical scenario, Limelight, the locale class); no-XML off Linux (not in
this release); the locale control Linux's only; "ł" through the Windows
interface on runner evidence only.

**Found and fixed on the way (each with a test red on the old code):**
the check-6 grader's count (round 2); macOS's ``/var`` link (round 2);
bash 3.2's parse and run-time failures in ``release-platform-checks.sh``,
and a static bash-3.2 check in ``check-workflows.py`` (round 3); the
platform checks' ``--self-test`` put under control P (round 3); a Tier B
launch that times out now says what the launch did (round 3); the
bridge's port file asked NTFS for POSIX permissions, so the bridge never
started on Windows (round 3); jpackage's Windows PATH rule (round 3b); the
expected Percolator on Apple silicon and step 9's reason derived from the
product's own rules (round 3b). No production (``src/main``) code changed
in 10c. Linux's 429 in run 10: ``.mvn/maven.config`` is read; 121 s = the
bound; an honest red, nothing changed.

**What I ran and saw.**

* Each round's report read against its gates' exit files; every gate an
  agent started had finished before its report (rounds 3, 3b, 3c).
* The diff: round 3's shell, gate and ``check-workflows`` changes read in
  full; ``BridgeServer``'s port-file change and ``LaunchedCometGui``'s
  timeout path (the ``AssertionError`` is rethrown with the diagnosis,
  never swallowed); rounds 1-2's ``release.yml`` comment,
  ``desktop_windows.py``, the traceability note; the whole 10c diff of
  ``cometgui-app`` and ``scripts`` scanned for assumptions, ``@Disabled``,
  swallowed catches, ``|| true``, retries and widened timeouts -- none
  found but the 15-minute installer bound of round 1, a new bound, not a
  raised one. Not every line of rounds 1-2's 2,375 was read; tier 1 may
  wish to.
* ``tools/bash-3.2.57/bin/bash -n``: exit 2 on ``72c055b``'s
  ``release-platform-checks.sh`` with run 10's words, exit 0 on the fixed
  script; its ``--self-test`` under bash 3.2 PASSED 12.
* **My injection 1 (pipeline):** ``bash32_compat.py``'s ``close_comsub``,
  ``if ends != at:`` made ``if ends is not None and ends != at:`` (an
  unterminated ``$( )``, run 10's EOF, no longer flagged; old anchor
  count 0). ``check-workflows.sh --self-test`` exit 4: "FAIL bash 3.2: run
  10's here-doc in $( ) exit 0 (expected 1)" and the quoted-comment case;
  the other 52 as expected. Restored, ``sha256sum -c`` OK.
* **My injection 2 (production):** ``ArtefactExecutability.of``'s Rosetta
  branch made ``isRosettaEligible(host, host)`` (no x86-64 record offered
  on Apple silicon; old anchor count 0). ``mvn -o -B -pl cometgui-app -am
  test -Dtest=PercolatorDefaultRuleTest``: 4 run, 1 failed,
  ``whatEachPlatformInstalls``: "no Percolator record that macos/aarch64
  can run, natively or under Rosetta 2, claims XML_OUTPUT". Restored,
  ``sha256sum -c`` OK, the class recompiled (``javap`` shows the original
  call). The record ``_build/p16-orch/INJECTION-IN-PROGRESS.txt`` written
  before each and deleted after.
* **My gate batch at** ``33980e9`` (logs ``_build/p16-orch/u10cs/``):
  ``--only workflows,docs,traceability,flakiness`` exit 0 (54 damaged
  copies, 1, 8, 44); ``--only hardening`` alone exit 0, 35 controls in
  603 s; ``--only pipeline,e2e --jobs 1`` exit 0: "PASS pipeline: 38
  steps executed and classified in 3006s", "PASS e2e: 53 controls in
  1772s". The agents' ``cometgui-app`` reactor verify BUILD SUCCESS at
  ``7619a83`` (617 tests, 91 opt-in skipped), read from its log; no Java
  changed after it.
* Clean-up: ``/tmp/cometgui-*-probe-*`` 0; no Maven or Java process; tree
  clean. ``tools/bash-3.2.57`` (gitignored, built by round 3 from GNU's
  tarball by pinned SHA-256) stays as a tool.

**For tier 1:** the two product findings (``D-004``'s Rosetta 2
detection and explanation absent from the product; Windows' Percolator
3.07.1 XML capability not observed by the product's probe on a hosted
runner, so Limelight out of the box on Windows is not shown); the three
remainders of ``p16b-answers-1203`` plus the two harness/platform reds
above; ``AC-TST-07`` stays partial in the map. **Carried to unit 12:**
``docs/platform_support.rst`` and ``docs/developer/limelight_integration.rst``
(line ~739) still call Percolator under Rosetta 2 "unverified"/"untested";
run 12 installed and probed it with XML observed on a hosted Apple-silicon
runner but ran no search with it -- say exactly that.

Unit 10d -- ``D-004``'s Rosetta 2 check (accepted 2026-12-03, eighteenth orchestrator; release run 13 showed the macOS present path)
------------------------------------------------------------------------------------------------------------------------------------

Round 1 (``283f2be``, ``657a4fd``, ``d83322f``) and round 2 (``10295c0``,
``d4f44b2``). Tier 1's conditions (``p16b-answers-1203b``, finding 1):

#. **Detection, documented and cheap, before the stage and at
   readiness.** ``Rosetta2Status`` reads ``/usr/bin/arch -x86_64
   /usr/bin/true`` (arch(1); intro(2) error 86, "Bad CPU type in
   executable"): exit 0 present, that text absent, anything else --
   including no start and the 30 s bound -- could not tell, never present
   (P16-33). ``Rosetta2Requirement`` decides when to ask (only a
   ``TRANSLATED_ROSETTA_2`` manifest row, or a thin x86-64 Mach-O at the
   stage or at registration, on macOS aarch64) and holds the only copy of
   the words. Consulted at: the offered set and install
   (``ProbeGatedOffers``, refused before any download), the Tool Manager
   row, the Percolator section's stage-unavailable text
   (``ResolutionMessages``), local registration of Percolator or Comet
   (``ManagedToolManager.registerLocalBinary``, before the file is run),
   the Run section's pre-run check and ``resolve-percolator`` immediately
   before ``run-percolator``. Apple silicon from ``os.name``/``os.arch``
   (a translated JVM would itself prove Rosetta 2 present).
#. **Without Rosetta 2 the stage does not start; plain words.** "Percolator
   3.07.1 is built for Intel (x86-64) Macs, so on this Mac with Apple
   silicon it runs only under Apple's Rosetta 2, and Rosetta 2 is not
   installed. To install Rosetta 2, open Terminal and run: softwareupdate
   --install-rosetta (it may ask you to agree to Apple's licence and for
   your password)." Could not tell: "... and CometGUI could not confirm
   that Rosetta 2 is installed: its check, running /usr/bin/arch -x86_64
   /usr/bin/true, gave no clear answer. To install ...".
#. **Tests with both answers injected and red without the check**: the
   agents' reds (readiness 17 run 5 failed 2 errors; stage 12 run 7
   failed; ``resolve-percolator`` alone 12 run 3 failed; section words 4
   run 3 failed; registration 13 run 7 failed); zero consults on Linux,
   Windows, macOS x86-64 and for native builds (counting fakes). Targeted
   PIT 100%.
#. **The macOS runner's present path**: Tier B's ``install`` records the
   product's row for 3.07.1 macos-x86-64 and grades its empty diagnostic
   -- to be read in release run 13. The absent path cannot be shown on a
   hosted runner (said in ``AC-INS-08``'s note and
   ``docs/developer/tool_registry.rst``).
   **Shown in release run 13** (47158208267, macOS job 144438012553):
   "... the product's Rosetta 2 check answered PRESENT", the row's
   diagnostic graded empty; 3.07.1 then installed and probed under Rosetta
   2 with XML observed.

**What I ran and saw.**

* Both reports read only after their gates' exit files: round 1
  "13 control(s) passed ... in 3418 seconds", reactor verify exit 0;
  round 2 "13 control(s) passed ... in 3415 seconds", reactor verify exit
  0 (49:51).
* The production diff read (domain, install, workflow, params-percolator,
  app wiring) and the Tier B observation (it quotes the product's row;
  the harness runs no check of its own). One swallowed ``IOException`` in
  ``refuseWithoutRosetta2`` is deliberate: an unreadable file goes to the
  registrar, whose own words report it.
* **Injection 1 (production):** ``Rosetta2Status.fromCheck``'s last
  ``return UNDETERMINED;`` made ``return PRESENT;`` (anchor count 0):
  ``Rosetta2StatusTest`` 5 run, 1 failed, "expected: <UNDETERMINED> but
  was: <PRESENT>".
* **Injection 2 (production):** ``Rosetta2Requirement.unmetFor``'s
  ``answer == Rosetta2Status.PRESENT ?`` made ``answer !=
  Rosetta2Status.ABSENT ?`` (anchor count 0): domain 23 run 4 failed;
  with failures ignored, ``ManagedToolManagerRosetta2Test`` 8 run 1
  failed, ``ProbeGatedOffersRosetta2Test`` 9 run 1 error,
  ``Rosetta2StageTest`` 12 run 2 failed ("Expected
  ...RunBlockedException to be thrown, but nothing was thrown").
* **Injection 3 (production):** ``Rosetta2Requirement.explanationOf``
  gave the absent words for ``ROSETTA_2_UNCONFIRMED`` (anchor count 0;
  run with ``-Dspotless.check.skip`` for the injected file only):
  ``Rosetta2RequirementTest`` 24 run 1 failed, ``Rosetta2RefusalWordsTest``
  4 run 1 failed (``couldNotTell``: the could-not-tell words expected,
  "Rosetta 2 is not installed" given). Each injection recorded in
  ``_build/p16-orch/INJECTION-IN-PROGRESS.txt`` before, restored,
  ``sha256sum -c`` OK, record deleted.
* **My module verify** ``mvn -o -B -pl cometgui-domain,cometgui-install,
  cometgui-params-percolator,cometgui-workflow -am verify`` at
  ``d4f44b2``: BUILD SUCCESS 20:20 min; domain 1290, provenance 709 (2
  skipped), process 307, results 1312, tools 1194 (1), install 1130 (2),
  params-comet 2130, params-percolator 72, workflow 1093; 0 failures.
* **My targeted PIT** over every gated class 10d changed or added
  (domain ``Rosetta2Status``, ``Rosetta2Requirement``, ``MachOExecutable``,
  ``LoaderDiagnostic``, ``ProbeFailureKind``, ``ArtefactExecutability``;
  ``ResolutionMessages``; ``Rosetta2Probe``, ``ProbeGatedOffers``,
  ``ManagedToolManager``), graded by ``build.sh --gates-pit-root``:
  ``org.cometgui.domain.tools`` 71/71, ``install.manager`` 80/80,
  ``install.probe`` 27/27, ``params.percolator.resolution`` 31/31, all
  PASS; the grader's other lines EMPTY (untargeted packages).
* **My gates** ``--only hardening,percolator,traceability,docs``: "4
  control(s) passed, 0 failed, in 838 seconds" (hardening 35 in 613 s,
  which neither agent ran; percolator 109; traceability 8; docs 1).
* Clean-up: tree clean; no Maven or Java process;
  ``/tmp/cometgui-*-probe-*`` 0. Logs ``_build/p16-orch/u10ds/``.

**Named remainders:** a universal (fat) x86-64-only file is not read as
translated at the stage or at registration (readiness of managed builds
uses the manifest row); the macOS/Windows "two installs are enough" Tier B
expectation (not small; not done). A local x86-64 Comet on Apple silicon
is now also refused at registration without Rosetta 2 (it could not run
anyway). **For unit 12:** ``docs/platform_support.rst`` (~113),
``docs/percolator.rst`` (~166, ~187), ``docs/developer/limelight_integration.rst``
(~738), ``docs/tool_manager.rst`` (~105, ~336, ~355, ~384),
``docs/troubleshooting.rst`` (a Rosetta 2 entry),
``docs/developer/version_capabilities.rst`` (~551).

Unit 10e -- Percolator's ``<command_line>`` repaired on Windows (accepted 2026-12-04, nineteenth orchestrator; release run 14; condition 8 escalated)
-----------------------------------------------------------------------------------------------------------------------------------------------------------

*Round 1* (``42260ef``, the eighteenth orchestrator): a labelled
diagnostic; release run 13 confirmed the cause (*Current state*, the
eighteenth block). *The owner's answer* (``p16b-owner-1203``): option B,
on nine conditions. *Round 2* (P16-36; ``ac59790``, ``c732597``,
``ab42460``, ``865667b``, ``16a9acb``; report
``_build/p16u10e/r2/REPORT.txt``).

*What I ran and saw myself* (logs ``_build/p16-orch/u10es/``): the
agent's exit files before its report (reactor verify 0, 50:03 min; 17
controls PASS in 4359 s; PIT 0); the diff of the stage, the engine
(``DeclaredFile.optionalOutput``, ``RunExecution``, ``ReuseValidator``)
and the rule read; five production injections, each red and restored
(*Current state*, "My injections for 10e"); module verify ``-pl
cometgui-process,cometgui-tools,cometgui-workflow -am verify`` BUILD
SUCCESS 19:19 min; targeted PIT tools 154 generated 154 killed (151
killed, 3 timed out; repair 67, probe 47, ``PoutDocument`` 40), process
29/29 (guard 25, ``WindowsCodePage`` 4); ``docs-build.sh`` PASSED; the
twelve-control ``--only`` batch green (*Current state*); release run 14
read from each job's own log.

*Per condition:* (1) Windows only, only the element -- rule tests on run
13's bytes compare prefix and suffix byte for byte; my injection 2 (rule
active off Windows) red. (2) Only when needed -- ASCII and UTF-8
documents NOT NEEDED with no copy written (asserted absent). (3) Only
when safe -- strict UTF-8 outside the element; my injection 1 red on
four tests; after the repair the product's strict reader and the
converter input's checks (Percolator output, no DOCTYPE). (4) The code
page read at run time from ``WindowsCodePage`` (``sun.jnu.encoding``),
now the guard's source too; my injection 5 (hard-coded 1252) red; 1250,
1251 and 1252 asserted on the decoded letter. (5) Both files in the run
directory; ``pout.percolator-original.xml`` byte for byte, ``pout.xml``
the copy every reader uses; provenance settings, ``files[]`` and stage
details with both digests; my injections 3c (converter fed the original)
and 4b (wrong digest recorded) red. (6) The probe on the same rule; the
agent's red on the old probe; run 14: observed from both accented
placements. (7) Run 14 on Windows: check 7 REPAIRED for all four accented
documents, Tier B's ``#install`` past step 15 with 3.07.1's
``XML_OUTPUT`` observed by execution from "protéomique run"; targeted
PIT 100%. (8) **Measured, and a stop**: Comet's pepXML from an accented
run folder carries code-page bytes and the product's validator refuses
it -- escalated, nothing repaired. (9) The user and provenance words are
unit 12's.

*Named remainders, not passes:* Windows Tier B now red at the "two
installs" wait (P16-35's named remainder, now met on Windows too), so
``#run`` and later steps did not run there; macOS red at ``#launch`` in
run 14 (a click not taken; run 13 passed it) -- unrelated to this unit,
not re-run; a retry deleting a read-only original on Windows unverified;
derived reruns share the code without a test of their own; the probe has
no product place for a refused document's reason (P16-36 f's "where the
probe already records diagnostics" had no referent) -- the reason shows
in a real run's failure and in check 7.

Unit 12 -- the user documentation tree (accepted 2026-12-04, twenty-second orchestrator; a product finding escalated)
---------------------------------------------------------------------------------------------------------------------

One fresh agent from ``scratch/p16/orch/briefs/u12.txt`` (P16-39), with
one clarification sent by me before it reached item G: the user stubs
(``installation``, ``troubleshooting``, ``getting_started``, ``faq``,
``workflow``, ``reference/command_examples``) are its; ``release_notes``
and ``developer/security`` are unit 13's. One round. Report
``_build/p16u12/REPORT.txt`` (STATE DONE, written 15:40:29 after its last
exit file 15:39:53).

**The agent's commits** (``63cc4a2`` .. ``c04f19e``, sixteen, one page or
pair each): ``known_limitations.rst`` (new, in the toctree),
``platform_support.rst`` (twice), ``troubleshooting.rst``,
``percolator.rst``, ``provenance.rst``, ``limelight.rst``,
``tool_manager.rst``, ``developer/limelight_integration.rst`` and
``developer/version_capabilities.rst`` (Rosetta 2 words),
``getting_started.rst``, ``workflow.rst``, ``installation.rst``,
``reference/command_examples.rst``, ``faq.rst``, ``index.rst``,
``comet_parameters.rst``. Documentation only: 16 files, +1649/-125, no
Java, test, golden, map or gate file.

**My checks** (logs ``_build/p16-orch/u12s/``):

* Exit files first: ``gates.exit`` 0 ("2 control(s) passed, 0 failed, in
  113 seconds"), ``linkcheck.exit`` 0 ("PASSED -- 264 external link(s)
  resolved, none broken", about 22 minutes, github.com's 429s waited out
  by Sphinx). Tree clean; no injection record.
* **Diff read** (stat in full; read by me: ``platform_support.rst``'s
  *What has been seen on each platform* -- every claim names its run and
  says hosted, not a user's machine; Windows and macOS "whole workflow
  through the window not yet run" (10c PARTIAL); non-English names
  tested on Linux only -- and ``known_limitations.rst``'s Windows entries
  and the 10g notice, quoted word for word against
  ``PercolatorXmlFolder``'s managed-build message). **No external link
  removed** (no ``-`` line holding ``http``) and none added. The fall from
  339 links (unit 10f's pipeline run) to 264 is not this unit's: it
  removed none -- for unit 16a to explain with its measurements.
* **My injection** (recorded in ``INJECTION-IN-PROGRESS.txt`` first):
  ``known_limitations.rst``'s ``:ref:`percolator-windows-xml-repair```
  renamed to an undefined label (anchor 1 before, the injected text 1
  after) -- ``docs-build.sh`` exit 1, "known_limitations.rst:145: WARNING:
  undefined label: 'percolator-windows-xml-repair-injected'"; restored by
  ``git checkout``, ``sha256sum -c`` OK, record deleted.
* ``docs-build.sh`` (mine): exit 0. ``--only docs,traceability`` (mine,
  at ``c04f19e``): "2 control(s) passed, 0 failed, in 112 seconds".
  ``/tmp/cometgui-*-probe-*`` 0; no Maven process.
* No production Java changed: no module verify, no PIT.

**Unit 12 accepted** (2026-12-04 ~15:45, by me): commits ``63cc4a2``,
``5d38a6e``, ``3444133``, ``79483bf``, ``f691868``, ``56eeeed``,
``e838bec``, ``3d18365``, ``9cce231``, ``35d8a04``, ``ee805e8``,
``6c46af6``, ``03aa37a``, ``6e47115``, ``07ed61d``, ``c04f19e``. Gate item
1's user half written; the link check is unit 16a's.

**Not done by the unit, placed by me** (each now in the draft brief named):

* ``PreRunChecks``' "Comet runs in the run directory" is not a javadoc but
  two user-visible messages (``PreRunChecks.java`` 562-563 and 617-618,
  asserted by ``PreRunChecksTest`` 238/244 and
  ``PathParameterChecksTest`` 168) -- a production text change: **unit
  16d**.
* ``D-016``'s deferral paragraph in ``testing.rst``: **unit 16c** (12 did
  not touch the mutation section).
* ``citations.rst`` still partial (Comet, Percolator, the Java runtime;
  no committed record of their citations): **unit 14b**, with the
  licence audit's sources.
* ``manifests/tools.json``'s evidence notes for Percolator 3.07.1/3.06.5
  on macOS and Windows ("never run anywhere") overtaken by release runs
  13 and 14; they feed the generated platform table: **unit 16b** (data
  words only, through the manifest control).
* ``CometSearchCommands``' class javadoc "Windows and macOS have not been
  run": **unit 16c**.

**Escalated to tier 1** (*Blockers escalated*, the twenty-second
orchestrator): the agent's product finding -- the project (runs) folder
is always ``<application data>/projects/default`` and the user cannot
choose another (checked by me: ``ProjectSession.defaultDirectory``,
``RunWiring.Setup.forThisApplication``; the class javadoc: "offers no way
to choose one"), so on Windows an account name with a non-English letter
makes 10f's guard refuse **every** search, with a message asking the user
to move the project, which the product cannot do.

Unit 10h -- Comet's pepXML repaired on Windows (accepted 2026-12-04, twenty-third orchestrator; release run 16; spectrum names stay refused -- for tier 1)
-----------------------------------------------------------------------------------------------------------------------------------------------------------

One fresh agent from ``scratch/p16/orch/briefs/u10h.txt`` (P16-41), with
the owner's nine conditions (``p16b-owner-1204d``) copied in verbatim. One
round. The agent ended its turn once while its own reactor verify ran; I
resumed it by message (it then finished every gate before reporting).
Report ``_build/p16u10h/REPORT.txt`` ("STATE PAUSED FOR A RUNNER RUN",
written 20:11:40, after its last exit file 20:10:13). Commits
``b67abaa`` (measurement record and run 14's real-bytes fixtures, before
any product code), ``3c5be38``, ``a603a96``, ``2ef2c4c``, ``8144c88``,
``dc21682``, ``5e865a3``, ``7660b30``, ``402d568``.

*The agent's exit lines, checked by me before reading the report:*
reactor ``verify`` exit 0 ("BUILD SUCCESS", 49:44 min; attempt 1 red on
SpotBugs in its own test, fixed in ``402d568``, which only touched tests);
the 16-control batch (docs, quality, workflows, shell, params, workflow,
percolator, paramui, results, pdv, limelight, provenanceui, traceability,
flakiness, pipeline, provenance) exit 0, "16 control(s) passed, 0 failed,
in 3485 seconds"; ``--only hardening`` alone exit 0 (606 s); ``--only e2e
--jobs 1`` alone exit 0 (1781 s); the whole release script on Linux exit
0; all after ``402d568``.

*The measurement* (decision a; pinned Linux Comets 2026.03.0 and 2026.02.2
started with byte-``E9`` folder and file names, which reproduce Windows'
bytes): an accented **runs folder** reaches only
``msms_pipeline_analysis/@summary_xml`` and ``search_summary/@base_name``;
an accented **spectra folder** only ``msms_run_summary/@base_name``; the
PIN, Percolator's tables and weights, and the Limelight XML stay ASCII;
Percolator's XML only in ``<command_line>``, which 10e repairs; the
converter reads the decoded copy (exit 0) and not the original (exit 1).
``decoy_search = 2``'s separate decoy pepXML carries the same three
attributes and is repaired too. **An accented spectrum file name** also
reaches every ``spectrum_query/@spectrum``, the PIN's ``SpecId``,
Percolator's ``PSMId`` and the pout XML's ``psm_id``: **the stop rule
fired; that refusal is kept on Windows**, nothing was extended -- for tier
1 (the owner's condition 6 named spectrum names; the measured chain
reaches files the owner's answer does not cover).

*What I ran and saw myself* (logs ``_build/p16-orch/u10hs/``):

* **Diff read** (``f4c99ce``..``402d568``, 31 files): ``CometPepXmlRepair``
  (``cometgui-tools``; not Windows -> NOT NEEDED without reading; strict
  UTF-8 -> NOT NEEDED; exactly one start tag per element with its
  attribute, else REFUSED; outside the three values strict UTF-8 by a
  ``REPORT`` decoder, else REFUSED naming byte and offset; code page from
  ``WindowsCodePage``; undefined byte REFUSED; the copy must be read to
  its end by the validator's own hardened StAX); ``SearchSteps.RunComet``
  renames Comet's file to ``<base>.pep.comet-original.xml`` (a name no
  ``.pep.xml`` reader can take), writes the copy under Comet's name, both
  read-only, a REFUSED verdict fails the step plainly; the originals are
  ``DeclaredFile.optionalOutput`` on Windows only; settings
  ``comet.pepxml-repair*`` and ``run-comet`` details with both digests;
  ``CometPepXmlValidator`` unchanged (no diff); ``CometPepXmlPathGuard``
  now refuses in the runs and spectra folders only letters the run-time
  code page cannot encode (all non-ASCII when the code page is unknown)
  and still any non-ASCII spectrum name; ``PreRunChecks`` gets the code
  page from the same value the repair uses; ``XmlPathCharacterGuard``'s
  three runs-folder ("&"/"<") messages no longer ask the user to move the
  project and say what works (Comet 2026.03.0; a search without an index
  mode; the search without the Limelight export); check 5d rewritten, new
  graded check 10 (``PepXmlRepairRunProbe``: the product's own
  ``CometWorkflow`` check/prepare/run with the pinned Comet; on Linux and
  macOS it says why it is not run). The pre-delete in ``run-comet`` now
  clears a read-only flag before deleting an earlier attempt's file
  (Windows retry; only the POSIX path has run -- carried to 16d A1).
* **Module verify** (``-pl cometgui-tools,cometgui-params-comet,cometgui-workflow
  -am verify``): BUILD SUCCESS, 19:25 min; domain 1297, provenance 709
  (2 skipped), process 316, results 1312, tools 1263 (1 skipped),
  params-comet 2153, params-percolator 76, workflow 1121; 0 failures, 0
  errors.
* **My injections** (each recorded in ``INJECTION-IN-PROGRESS.txt`` first,
  the anchor shown gone, restored by ``git checkout``, ``sha256sum -c``
  OK, record deleted):

  * **A** -- ``CometPepXmlRepair``: the code page hard-coded to
    windows-1252 instead of read (condition 4). ``CometPepXmlRepairTest``:
    26 run, 4 failures (``theCodePageDecidesTheLetter`` [2] and [3],
    ``anUndefinedByteIsRefused`` [2], ``anUnknownCodePageIsRefused``).
  * **B** -- ``SearchSteps.repairPepXml``: the repaired copy written
    beside Comet's file instead of in its place, so every reader gets
    Comet's original (condition 5). ``CometPepXmlRepairStageTest``: 6
    run, 3 failures (``everyReaderReadsTheCopy``, ``repairedAndRecorded``,
    ``separateDecoys``: "expected: <SUCCEEDED> but was: <FAILED>").
  * **C** -- ``CometPepXmlPathGuard.notRepresentable``: every non-ASCII
    letter let through when a code page is known (condition 6's
    "letters outside it stay refused"). ``CometPepXmlPathGuardTest``: 8
    run, 4 failures (``runsFolder``, ``spectrumFolders``, ``order``,
    ``notRepresentable``).

* **Targeted PIT** (mine): ``CometPepXmlRepair`` and its inner classes
  "Generated 87 mutations Killed 87 (100%)", lines 138/138 (the agent's
  run, before its last rewrite of the rule, reported 90/90); the two
  params-comet guards "Generated 54 mutations Killed 54 (100%)", lines
  132/134 (private constructors). ``cometgui-workflow`` is not
  mutation-tested (``D-016`` C). ``/tmp/cometgui-*-probe-*`` 0 before and
  after.
* ``docs-build.sh`` exit 0. ``--only docs,workflows,params,workflow,provenance,traceability``:
  "6 control(s) passed, 0 failed, in 605 seconds". ``--only e2e --jobs 1``
  alone: "1 control(s) passed, 0 failed, in 1777 seconds (29m37s)."
* **Release run 16** read from each job's own log (*Runner runs relied
  on*): Windows check 10 **3 of 3** -- the ASCII control completed with no
  original; "home-e-acute" (runs folder under ``...\protéomique
  run\home\AppData\Roaming\CometGUI\projects\default``) and
  "home-and-spectra-e-acute" (spectra in ``...\spectres é``) each
  "COMPLETED: every stage succeeded (8 of 8)", REPAIRED with code page
  ``Cp1252`` read at run time (detail, setting and ``sun.jnu.encoding``
  equal), original and copy present with the digests ``files[]`` records,
  the copy holding ``C3 A9``, 728 spectrum queries validated; check 5d
  **6 of 6** ("é" project and spectra folders PREPARED; "ł" in each and
  an "é" spectrum name refused before Comet, 0 runs, 0 ``comet.params``,
  0 outputs); "release-platform-checks.sh: PASSED on windows". Windows
  Tier B (project still under "protéomique run"): its readiness text now
  holds only "Percolator 3.09 ... is not installed" -- the 10f refusal of
  the runs folder is gone -- and it stops at the "two installs" wait, the
  named remainder (P16-35).

*Ruling on the readers without a test of their own* (the agent asked):
unit 4d's converter copy (``RepeatedRows.forConverter`` reads
``layout.pepXmlFile(base)``), a derived Percolator rerun and reuse read
Comet's file **by its name**, which the copy now holds; injection B shows
that a copy written anywhere else is caught. Accepted for this unit; a
derived-rerun test on a repaired run is added to unit 16d's A2 beside
10e's.

**Unit 10h accepted** (2026-12-04, by me), with one item for tier 1:
**an accented spectrum file name stays refused on Windows** (the stop
rule; evidence ``docs/developer/e2e_harness.rst``, label
``dev-e2e-pepxml-code-page-measured``, and ``_build/p16u10h/measure.txt``).
The user can rename a spectrum file, so it is avoidable, and the refusal
says so. Carried: 16d A1 (read-only originals on a Windows retry), 16d A2
(derived rerun on a repaired run), the run number "release run 16" into
``known_limitations.rst``/``platform_support.rst`` (16d), and the macOS
``#launch`` click **passed** in run 16 (red at the "two installs" wait
instead) -- evidence for 16d's diagnosis.

Unit 13 -- the developer tree and the release documents (accepted 2026-12-04, twenty-third orchestrator)
---------------------------------------------------------------------------------------------------------

One fresh agent from ``scratch/p16/orch/briefs/u13.txt`` (P16-42). One
round. Report ``_build/p16u13/REPORT.txt`` ("STATE DONE", written 21:39:46,
after its last exit file 21:38:59). Commits ``e2b1248`` (release notes:
"First release (1.0.0)", version from ``pom.xml``, date left to the
maintainer), ``79f4954`` (``developer/security.rst``), ``a9e6e79``
(``developer/releasing.rst``: the workflow step by step and its expected
end, artefacts/checksums/SBOM, signing/notarisation/publishing not done
and what each needs, the gates before publishing, the owner's items, a
14-step checklist; "No release of CometGUI has been made"), ``cc33d75``
(``.readthedocs.yaml`` comments only), ``a4aefdc`` (``CONTRIBUTING.rst``:
what a unit runs; the full build and gates once per phase exit gate and
per release; ``docs-build.sh`` the check for any page), ``4e89bd6``
(where CI builds and checks the generated parameter reference),
``4414f75``, ``583ff2c`` (dated notes), ``19c1621`` (the AC-DOC-01
planned note's words; kind and phase unchanged).

*My checks* (logs ``_build/p16-orch/u13s/``): the agent's exit lines
first (``gates.exit`` "rc=0", "PASS docs", "PASS traceability"); diff
read (11 files, +742/-76; no Java, POM or script; ``.readthedocs.yaml``
and the map changed in comment/note words only, checked line by line; no
external link added or removed; release notes' tool table checked against
``manifests/tools.json`` -- 3.09 on Windows and Apple-silicon macOS only,
as ``platform_support.rst`` says; ``releasing.rst`` claims no release and
no person's item done). **My injection** (record first):
``release_notes.rst``'s ``:doc:`known_limitations``` pointed at a missing
page -- ``docs-build.sh`` exit 1, "release_notes.rst:100: WARNING: unknown
document: 'known_limitations_injected'"; restored, ``sha256sum -c`` OK,
record deleted. ``docs-build.sh`` (mine) exit 0; ``--only
docs,traceability`` "2 control(s) passed, 0 failed, in 112 seconds". No
Java: no verify, no PIT.

**Unit 13 accepted** (2026-12-04 ~21:50, by me). The Read the Docs build as
configured passed locally from a fresh clone (Python 3.11 venv with exactly
``docs/requirements.txt``); the hosted build is unverified (the owner's
step). **Placed:** ``dev-verify.sh --help``'s full-build words and
``check-docs.sh``'s "accepts any path" comment -> 16b item 8;
``testing.rst``'s stale header note -> 16c item 4b. **For tier 1 and the
exit gate:** ``release.yml`` keeps no artefact (only the checkout action is
allowed there), so the packages, ``SHA256SUMS`` and SBOM vanish with the
runner -- gate item 4's "published checksums" needs an owner decision on
publishing; the release workflow does not run the dependency scan
(AC-REL-01), only the pull-request gate job does.

Unit 14a -- ``D-009``'s copyright line on every source file (accepted 2026-12-05, twenty-third orchestrator)
------------------------------------------------------------------------------------------------------------

One fresh agent from ``scratch/p16/orch/briefs/u14a.txt`` (P16-43). One
round. Report ``_build/p16u14a/REPORT.txt`` ("STATE DONE", written
00:24:52, after its last exit file 00:24:25). Commits ``26687ec6`` (1,969
Java headers), ``5b3afac8`` (the two templates in ``config/license/`` and
``ViewModelIndependenceTest``, which now requires the new line as a whole
header line), ``5500fa8e`` (65 script headers), ``39ac3081``
(``packaging/jpackage/common.args`` ``--vendor`` and ``--copyright``,
``docs/conf.py``'s ``copyright``, ``CONTRIBUTING.rst``,
``docs/developer/architecture.rst``). 2,041 files, one line for one line,
by ``scratch/p16/u14a/apply_d009.py``. The 7 CasanovoGUI-derived files
changed at the CometGUI line only. Historical records left: ``DECISIONS.rst``,
``STATUS.rst``, 7 under ``handoffs/``.

*The agent's exit lines, checked by me first:* reactor ``verify`` exit 0
("BUILD SUCCESS", 50:25 min, 10,888 tests, 0 failures); ``--only
quality,license,docs`` "3 control(s) passed, 0 failed, in 144 seconds";
``--only tests`` "1 control(s) passed, 0 failed, in 5856 seconds" (it
copies the header template into the files it plants); its old-line
proof red (``vmi-old.exit`` 1: "ConsoleViewModel.java is missing the
D-009 copyright line") and green on the new; Spotless and Checkstyle
refusing a planted old line in a sandbox (10 of 10).

*My checks* (logs ``_build/p16-orch/u14as/``): **diff read** by its
distinct lines -- 1,968 ``-`` / ``+`` pairs of the Java header line, 65
of the script line, 4 where text follows on the same line (``... of
Washington.  GPL-3.0-or-later.``, the Limelight spike files), the
packaging and ``conf.py`` values; every new line is ``DECISIONS.rst``
line 974's words exactly. ``git grep`` outside the historical records
finds the old holder only as ``author = "The CometGUI project"`` (Sphinx
author string, ``docs/conf.py``, ``docs-build.sh``'s copy, a provenance
test's citation) -- not the copyright setting; left, for tier 1. **My
injection** (record first): the old line put back in
``cometgui-domain``'s ``BuildIdentity.java`` -- ``spotless:check`` BUILD
FAILURE showing ``-... The CometGUI authors.`` against ``+... Michael
Riffle and the University of Washington``; restored, ``sha256sum -c``
OK, record deleted; the same check green after. ``docs-build.sh`` exit 0;
``--only quality,license,docs`` "3 control(s) passed, 0 failed, in 143
seconds". No behaviour change: no PIT. The packaging change reaches the
artefacts only on the next release run (the exit-gate run).

**Unit 14a accepted** (2026-12-05 ~00:35, by me). Placed in 14b's brief
(item 6c): the counts for the audit; the 4 spike files saying
"GPL-3.0-or-later" (the project is GPL-3.0-only, ``D-001``); 8 Java files
under ``scripts/feasibility/`` and ``scripts/spikes/pdv_mztab_spike/``
with no header; ``conf.py``'s author string.

Unit 14b -- the licence audit, compiled; the sign-off line empty (accepted 2026-12-05, twenty-fourth orchestrator)
------------------------------------------------------------------------------------------------------------------

One fresh agent from ``scratch/p16/orch/briefs/u14b.txt`` (P16-44: items
6d, the author, and 6e, the MSI, added by me). Commits ``44e29377``
(``docs/developer/licence_audit.rst`` new, in the developer toctree;
``docs/conf.py``'s ``author`` = "Michael Riffle and the University of
Washington"; ``docs/citations.rst`` gains Comet, Percolator, AtlantaFX
and the Java runtime; ``releasing.rst`` two pointers to the audit and its
source offer) and ``f50a8e9c`` (UNKNOWNs held to what was read).
Documentation only: 5 files, +1228/-12; no production code, script, map
or golden.

**What the audit holds** (report ``_build/p16u14b/REPORT.txt``): Maven
components from ``mvn dependency:list`` and the SBOM (``sbom.sh`` PASSED,
31 components), never by hand -- shipped are 11 CometGUI JARs
(GPL-3.0-only), AtlantaFX 2.1.0 (MIT) and the jlinked Liberica
25.0.4.1+1 runtime with JavaFX (GPL-2.0 with the Classpath Exception);
the four managed tools, 26 manifest records, downloaded by the Tool
Manager and never bundled; build- and test-only tools; data files
(UniProt FASTAs CC-BY-4.0, attribution checked; K562 mzML and the RAW
file fetched, never committed). Five UNKNOWNs, each with what was tried
(the unused failsafe plugin's POM; the pull-request container's 93
Debian packages; a symlinked and 67 free-text copyright files in the X11
and font stacks; two CentOS Boost RPMs; the K562 spectra's terms). The
WiX question laid out: the MSI is expected from jpackage's and WiX's
sources to carry ``wixca.dll``, ``uica.dll`` and six WiX bitmaps (MS-RL)
-- **not observed**; four options for the owner, none chosen. Citations
read from each project's own page (2026-12-05), the Java runtime's
"no published citation" stated, not invented. The sign-off block (name,
date, decision, the WiX question, conditions) empty.

**My checks** (logs ``_build/p16-orch/``):

* Exit lines first: ``_build/p16u14b/gates.exit`` 0, "3 control(s)
  passed, 0 failed, in 432 seconds" (docs, traceability, install -- the
  harnesses that read ``docs/conf.py``); tree clean; no injection record.
* Diff read: ``conf.py`` (the author line only; ``copyright`` already
  D-009's), ``index.rst``, ``releasing.rst``'s two pointers, the sign-off
  block (every cell empty), the citations' new entries (spot-checked
  against the downloads the agent kept under ``scratch/p16/u14b/dl/``,
  one directory each).
* **My injection** (recorded in ``INJECTION-IN-PROGRESS.txt`` first):
  the label ``dev-licence-audit-source-offer`` renamed (anchor 1 before,
  0 after) -- ``docs-build.sh`` exit 1, "undefined label:
  'dev-licence-audit-source-offer'" from the audit page and from
  ``releasing.rst``; restored by ``git checkout``, ``sha256sum -c`` OK,
  record deleted.
* After restoring: ``docs-build.sh`` exit 0; ``--only docs`` "1
  control(s) passed, 0 failed, in 94 seconds".
* ``/tmp/cometgui-*-probe-*`` 0.

**Placed** (P16-44): AC-REL-03's map entry naming ``DECISIONS.rst`` as
the audit's record -- 16c item 1c (point at the page as prepared, never
signed); the MSI's Binary and File tables printed by the Windows release
job, evidence only, failing plainly on no rows -- 16e item 2b. **Left,
with reason:** the three throwaway Sphinx configurations
(``docs-build.sh``'s self-test, ``check-docs.sh``,
``ProvenanceReportWriterTest``) keep their own author lines -- never
published, and the ruling names ``docs/conf.py`` only; the unused
failsafe plugin declaration (no effect on what ships). **For tier 1 and
the owner** (the audit's *What the owner must do*): no package carries
CometGUI's ``LICENSE``, AtlantaFX's MIT notice or a notice for Comet's
``-q`` text (GPL-3.0 section 4) -- nothing in ``packaging/`` provides for
one, so nothing was built; the WiX question; the K562 spectra's terms
and the committed identifications derived from them; Thermo's
RawFileReader terms for the DLLs the Tool Manager fetches with Comet; the
source offer at the first release.

**Unit 14b accepted** (2026-12-05 ~01:15, by me).

Unit 15 -- the six UX activities, prepared for people to run (accepted 2026-12-05, twenty-fourth orchestrator)
--------------------------------------------------------------------------------------------------------------

One fresh agent from ``scratch/p16/orch/briefs/u15.txt`` (as drafted,
P16-40). Commits ``bd02f581`` (``docs/developer/ux_validation/``: an
overview, the recording template with a 0-4 severity scale, the triage
page -- a table in the repository until the owner chooses, the owner
creating any issues -- one page per activity ``ux01`` .. ``ux06`` with
protocol, task script, checklist, recording and triage sections and an
empty sign-off block, and the agent review page; one toctree line) and
``d1af78c6`` (``AC-UX-01``..``06`` stay human entries; each note names
its page and says "NOT RUN and not signed off ... Preparing it completes
nothing"). Documentation and the map only: 12 files, +2011/-6.

**The agent's own review** (labelled "agent review, not a UX activity;
does not satisfy any AC-UX criterion" on the page and in the triage
table): the application driven by keyboard alone under the existing
Tier A harness (throwaway review code in the test tree while it ran,
removed with its classes and reports) through install, inputs, decoys
and a search to "The run succeeded". Seven defects, AR-01 .. AR-07, each
with its evidence under ``_build/p16u15/`` and its decision empty: 719
Tab stops on Essentials, Decoys the 715th; Tab in the Expert draft types
a tab with nothing saying Ctrl+Tab leaves; at 1280x800 the focused "PEP"
sort control outside its scroll area; development notes naming phases on
every section, the Comet Parameters one false ("still to come",
``SectionArrivals.java`` line 87); internal tool names and raw capability
codes in the Tool Manager; the FASTA field showing Comet's placeholder
path with "No problems." above "Database file: Not found"; the learned
weights' column headers cut off. The 4c focus item (K7) and controls
disabled while focused (K8) are on ``ux06``'s checklist, "never judged by
an agent"; the review logged only where the focus was, as facts.

**My checks** (logs ``_build/p16-orch/``):

* Exit lines first: ``_build/p16u15/gates.exit`` 0, "2 control(s)
  passed, 0 failed, in 119 seconds" (docs, traceability);
  ``walk.exit`` 0; tree clean; no injection record; no Xvfb or Java
  process alive; ``/tmp/cometgui-*-probe-*`` 0.
* Diff read: the map's six notes (kind still ``human``, nothing marked
  done); the triage table's rows labelled agent review, no participant or
  session anywhere; AR-01's "719 distinct stops" found in
  ``_build/p16u15/walk.log`` line 444; AR-04's words found in
  ``SectionArrivals.java``.
* **My injection** (recorded first): ``ux06_keyboard_accessibility``
  removed from ``ux_validation/index.rst``'s toctree (1 line before, 0
  after) -- ``docs-build.sh`` exit 1, "document isn't included in any
  toctree"; restored by ``git checkout``, ``sha256sum -c`` OK, record
  deleted.
* After restoring: ``docs-build.sh`` exit 0; ``--only
  docs,traceability`` "2 control(s) passed, 0 failed, in 121 seconds".

**Placed:** three Xvfb processes from the Tier A harness alive after the
agent's runs (parent pid 1) -- 16b item 9, to establish whether the
harness leaks and fix it at its cause if it does. **Not placed, for
tier 1 and the owner:** AR-01 .. AR-07 are product defects from an agent
review; fixing them is beyond the residue list (*Not yours*: "new product
features beyond the residue list"), and their triage is the owner's
(gate item 6). AR-04 (a false sentence shown to users) and AR-06 (a
field reporting "No problems." beside "Not found") are the two I would
ask the owner about first.

**Unit 15 accepted** (2026-12-05 ~01:40, by me).

Unit 16a -- the documentation link check, green honestly (accepted 2026-12-05, twenty-fourth orchestrator)
----------------------------------------------------------------------------------------------------------

Round 1's agent hung before any change (P16-45; fenced by
``_build/p16u16a/m1``). Round 2, one fresh agent from
``scratch/p16/orch/briefs/u16a-2.txt``: commits ``1a315bef`` (the
measurements, committed before any change) .. ``b6eb9ef4``,
``80d70b3a``, ``d5c9a569``, ``9fe12c8d``. Four files: the new Sphinx
extension ``scripts/linkcheck_once.py``, loaded from ``docs/conf.py``'s
``setup()`` only where the file exists and acting only under the
linkcheck builder; ``scripts/ci/nightly-linkcheck.sh`` (requires the
extension's one summary line and that it answered every link needing
the network, else exit 3; a ``--self-test`` of 5 cases against a
loopback server); ``docs/developer/testing.rst``.

**What was wrong** (measured on this host at ``37e9a524``, red, 1411 s):
Sphinx 9.0.4 keys links by full URI, anchor included, while
``conf.py`` ignores the anchors of github.com ``blob`` pages -- so each
``#L`` variant sent the same request; one page was asked 42 times, and
github.com answered 41 of 194 requests with 429, none carrying
Retry-After. Sphinx's wait doubles from 60 s per 429 per host, one wait
capped at 600 s; the next 429 after a capped wait is "broken".
**The change:** a request identical to one already answered (URL less an
anchor Sphinx does not check, same auth and headers) is sent once and
its final answer reported for every link sharing it, each in its own
row; a 429 is never shared, cached or passed; checked anchors stay in
the key. No link skipped or ignored, no list shortened, 600 s and the 4
workers unchanged, no credential (no ``api.github.com`` link exists).
**339 vs 264 explained:** 339 was the report's row count, 264 its
fetched tally (233 working + 30 redirected + 1 broken); the 75 between
are in-page ``#`` links, never fetched. No link was lost; today 368 rows,
268 fetched (unit 14b added 4).

**The agent's proofs** (``_build/p16u16a2/REPORT.txt``): the same 368
URIs before and after; green 253 s and 194 s, and 138 s inside the
pipeline control (github.com requests 194 -> 58-59, 4-6 429s per run,
each cleared in 116-236 s); red on a planted 404 in a tree copy; red
after 1501 s on a loopback page answering 429 for ever under the real
600 s; two injections into the extension red in the self-test.

**My checks** (logs ``_build/p16-orch/``):

* Exit files first: ``m1`` 1 (1411 s, before), ``m2``/``m3`` 0, ``dead``
  1, ``nc600`` 1 (1501 s), ``hardening`` 0 (611 s), ``g1`` 0 (docs,
  traceability, install, params, 522 s), ``pipeline`` 0 (1551 s). Tree
  clean; no injection record; the guard file in place.
* Diff read: ``conf.py`` (the comment and the guarded ``setup_extension``),
  ``linkcheck_once.py`` in full (the key mirrors ``_check_uri``'s anchor
  rules; results stored only when not ``RATE_LIMITED``; start-up failure
  if Sphinx's internals differ). ``scripts/`` holds no module that would
  shadow a standard one on ``sys.path``.
* **My injection 1** (recorded first): the ``RATE_LIMITED`` exclusion
  removed, so a 429 is cached and shared. The self-test did **not** go
  red: it ran over 33 minutes in its "clears" case (the cached 429 is
  re-queued with no new wait -- a busy loop) and I stopped it. Not a
  green, but a self-test that hangs on its defect cannot go red in time:
  **placed in 16b** (item 10: each case bounded, over-bound a FAIL, that
  very injection shown red within the bound). Restored, ``sha256sum -c``
  OK.
* **My injection 2** (recorded first): checked anchors dropped from the
  key -- ``--self-test`` exit 1 in seconds, "once-each FAIL ...
  /anchored.html 1 (want 2)", "self-test FAILED -- 1 case(s)"; restored,
  ``sha256sum -c`` OK, record deleted. Green after: "self-test PASSED --
  5 case(s)".
* After restoring: ``docs-build.sh`` exit 0; ``--only docs`` "1
  control(s) passed, 0 failed, in 98 seconds"; ``--only pipeline``
  alone "1 control(s) passed, 0 failed, in 1559 seconds", its link-check
  step "PASSED -- 268 external link(s) resolved, none broken (368 in the
  report; 100 unchecked ...)" -- a fourth green on this host.
* ``/tmp/cometgui-*-probe-*`` 0.

**For tier 1:** Sphinx honours a Retry-After with no cap, so a host that
always sent one would hold the check until the job's timeout rather than
go red at 600 s (github.com sends none today; bounding it means patching
Sphinx's ``limit_rate``). The 429s are fewer, not gone: only the nightly
on GitHub's runners will show whether the check is steady there.
**Placed:** the self-test wired into a control and bounded per case --
16b item 10.

**Unit 16a accepted** (2026-12-05 ~04:55, by me).

Unit 16b -- the gate harnesses' tightenings (accepted 2026-12-05, twenty-fourth orchestrator)
---------------------------------------------------------------------------------------------

Round 1 (P16-46) committed items 1-3 and hung; round 2, from
``scratch/p16/orch/briefs/u16b-2.txt``, re-showed 1-3 and did 4-10.
Commits ``75e43e46`` (1, provenanceui 4a requires failedRun's and
cancelledRun's own words, failedRun in both orders), ``17228ede`` (2,
``performance.py``'s self-test 35 -> 70 cases, every graded row's
ceiling; the caption names retaken rows), ``90be4baf`` (3, the census
refuses "D-006"; the RAW stub half moot -- ``nightly-windows-raw.sh`` is
real since unit 11), ``a7f10c78`` and ``3d5bd811`` (4,
``NoFixedSleepInStepsTest`` finds its module from its own compiled
location, walks the package recursively, requires the sources read to
equal the compiled top-level classes; two SpotBugs NP fixed), ``22aff74d``
(4, ``check-workflows.py``'s self-test grades each case on its own words
too, with two grader controls), ``b1ece783`` (5 and 8a, ``dev-verify.sh``
maps from ``verify-all-gates.sh --harnesses`` through the new
``scripts/dev-verify-gates.py``, its self-test run by the workflows
control; the texts per ``CONTRIBUTING.rst``), ``a1556462`` (8b, a comment),
``32973724`` (7, seven Percolator notes true to release runs 13 and 14),
``853d9ffd`` (10, each link-check self-test case bounded at 60 s, Sphinx
killed past it; run by the docs control). Item 6 was already done at
``3f4787d8`` (unit 7a). Item 9: no Xvfb leak through the harness
(``TierANoXmlScenarioTest`` twice: 0 before, 1 during, 0 after); unit 15's
orphans most likely its throwaway review code.

**My checks** (logs ``_build/p16-orch/s16b/``):

* Exit files first (``_build/p16u16b2/``): the batch of five controls 0,
  ``docs-build`` 0, ``provenanceui`` 0 (1283 s), ``hardening`` 0 (598 s),
  the module verify 0 (1189 s; its earlier red was SpotBugs, fixed); the
  reds ``i10-red`` 1 (62 s) and ``i10-docs-control-red`` 1. Tree clean; no
  injection record. Round 1's late command (05:48:51-05:49:10) overlapped
  only round 2's first module verify, which round 2 stopped and re-ran.
* Diff read: ``check-workflows.py``'s words table and grader, the
  mapping in ``dev-verify-gates.py``, ``NoFixedSleepInStepsTest``'s new
  reading, ``nightly-linkcheck.sh``'s bound.
* **My injection** (recorded first): ``dev-verify-gates.py``'s
  ``mapping()`` also sends a harness to every other control naming it
  (anchor 1 before, 0 after) -- ``--self-test`` exit 1, "FAIL
  scripts/verify-install-gates.sh maps to ['install', 'params',
  'workflow'], not to its own control ['install']" and two more;
  restored, ``sha256sum -c`` OK, record deleted; green after
  "dev-verify-gates: self-test OK -- 16 gate script(s) and 25
  harness(es) each mapped to its own control; the old rule refused".
  (16a's 429-sharing injection, re-run by round 2 against the new bound:
  red in 62 s, no process left.)
* ``mvn -o -B -pl cometgui-workflow -am verify``: BUILD SUCCESS,
  ``NoFixedSleepInStepsTest`` 2 run 0 failed, "BugInstance size is 0".
* ``--only workflows,traceability,manifest,docs,flakiness,provenanceui``:
  "6 control(s) passed, 0 failed, in 1276 seconds" (workflows 54,
  docs 1, traceability 8, manifest 43, flakiness 44, provenanceui 100);
  then ``--only hardening`` alone: "PASS  hardening: 39 controls in
  599s".
* ``/tmp/cometgui-*-probe-*`` 0.

**Placed:** 20 Comet notes in ``manifests/tools.json`` still saying no
Comet binary for that platform was ever run, and
``ShippedManifestTest``'s javadoc -- 16c item 7. **Not run by me:**
``--only pipeline`` (it reads ``check-workflows.py --list-steps`` and runs
the network link check); it runs again at 16e's sign-off, which changes
``check-workflows.py`` again.

**Unit 16b accepted** (2026-12-05 ~07:20, by me).

Unit 16c -- traceability, testing.rst, and one fast test (accepted 2026-12-05, twenty-fourth orchestrator)
----------------------------------------------------------------------------------------------------------

One fresh agent from ``scratch/p16/orch/briefs/u16c.txt`` (items 1c and 7
added by me). Commits ``5617e713`` (3, ``CachedIndexReuseTest``: a cached
index with the wrong checksum, and one with the wrong size, each refused;
no real binary; ~2 s), ``98e7f688`` (5), ``73904749`` (6), ``ea621a31`` and
``1eda2c46`` (7, 14 Windows and macOS Comet notes in
``manifests/tools.json`` true to the runs, words only;
``ShippedManifestTest``'s javadoc, and its macOS test's display name and
failure message -- words, the assertion unchanged), ``ec279a5e`` (1 and
1c, the map), ``21c7b2f0`` (2, a new lean control ``checksums`` 16:4,
``release-checksums.sh --self-test``, about 1 s; 26 controls now),
``1a94fc3b`` (4 and 4b, ``testing.rst``; control P's doubled space).

**Traceability** (``traceability.sh``): before "53 automated, 11
partial, 8 planned, 8 human sign-off"; after "61 automated, 9 partial, 2
planned, 8 human sign-off". Re-homed: ``AC-TST-02`` (control 9, ``D-017``);
``AC-INS-03``..``06``, ``-08``, ``-10`` to Phase 05's own named test
methods and install controls 7 and 16 (chosen by name, method and Phase
05's gate table; the agent did not re-read every test body);
``AC-INS-01`` to the Windows and macOS release smoke checks, the note
saying a hosted runner is not a clean user machine -- **a judgement for
tier 1**, who may prefer it unmet. ``StepErrorTest``'s three methods under
``AC-PRV-06``. ``AC-REL-03``'s human entry points at the audit page,
"PREPARED, not signed". **Stopped by its own rule:** the map has no
"unmet" kind, so eight criteria with unmet halves keep "planned" entries
against finished phases, each note stating the unmet half --
``AC-TST-01`` and ``-03`` (``D-016`` option C), ``AC-TST-05`` (the
item-by-item audit; no weights chart), ``AC-TST-10`` (the nightly half,
for tier 1), ``AC-RES-10`` (no dedicated runner), ``AC-INS-02`` (E1, Run
does not install tools), ``AC-INS-07`` (R-TOOL-09's rerun half cited by
no test), ``AC-INS-09`` (Gatekeeper). **For tier 1:** add an "unmet"
kind to ``scripts/traceability``, or rule otherwise; gate item 2 cannot
be graded met while these stand.

**My checks** (logs ``_build/p16-orch/s16c/``):

* Exit lines first (quoted in ``_build/p16u16c/REPORT.txt``, logs read):
  docs-build PASSED; five controls and ``install,params`` green;
  ``--only e2e`` alone 53 of 53; the three-module reactor verify BUILD
  SUCCESS. Tree clean; no injection record.
* Diff read: the map's re-homed entries (``AC-INS-03``'s three test
  methods and notes read), the new control's registration, the e2e
  harness's one-line change.
* **My injection** (recorded first): ``AC-INS-03``'s method renamed in
  the map (1 match before) -- ``traceability.sh`` exit 1,
  "[TEST-MISSING] AC-INS-03: names the test method ...Injected";
  restored, ``sha256sum -c`` OK, record deleted; green after, the same
  tally.
* ``mvn -o -B -pl cometgui-workflow -am verify``: BUILD SUCCESS,
  ``CachedIndexReuseTest`` 3 run 0 failed, "BugInstance size is 0".
* ``--only docs,traceability,checksums,workflows,manifest,install,params``:
  "7 control(s) passed, 0 failed, in 539 seconds"; ``--only e2e`` alone:
  "1 control(s) passed, 0 failed, in 1772 seconds"; ``--only hardening``
  alone: "PASS  hardening: 39 controls in 604s".
* Litter: two ``/tmp/cometgui-manifest-*`` directories from 02:29 (not
  probes; before this unit) removed by literal path; ``/tmp/cometgui-*``
  0 now.

**Placed:** 24 test classes' stale skip reasons and
``PercolatorCommands.java``'s "Windows and macOS have not been run" --
16d item A7 (words only).

**Unit 16c accepted** (2026-12-05 ~10:05, by me).

The outage (2026-11-13)
-----------------------

Between about 09:50 and 17:58 this orchestrator was stopped by an
authentication failure on the host, relayed by tier 1 on resuming it. Unit
3b's agent had already finished and reported (its last commit, ``0b18c18``,
is its finished state: verified above, not assumed). What the outage
interrupted was my own gate run for unit 3b, which ran on detached and
ended at 10:16 with the result above. On resuming I checked: the tree
clean at ``0b18c18``; no Maven, gate or tool process alive; every file I
had injected into equal to ``HEAD`` (``git status`` empty). Nothing was
lost.

Unit 16d -- 10e's and 10h's remainders, words made true, the macOS #launch red diagnosed (accepted 2026-12-05, twenty-fifth orchestrator)
-----------------------------------------------------------------------------------------------------------------------------------------

Dispatched ~17:36 from ``scratch/p16/orch/briefs/u16d.txt`` (P16-47);
one agent, no hang. Commits ``b55ed9a6`` (A4), ``81d24d8a`` (A5),
``0b60584f`` (A7), ``8a0df0fd`` (A1, A1b, A2), ``32c123e5`` (A3),
``7b7026d9`` (Part B, evidence only), ``0543c67e`` (Checkstyle).

**What it did.** A1: a real defect -- ``run-percolator``'s pre-delete of
an earlier attempt's read-only outputs would fail on Windows (NIO's
delete calls ``DeleteFile``, which refuses a read-only file);
``PercolatorSteps.deleteEarlierAttempt`` clears the flag through the view
that set it, then deletes, behind a ``Deletion`` seam a test stands
Windows' refusal in (``WindowsDelete``). A1b: ``run-comet`` (10h) uses
the same helper. A2: derived reruns shown to use the 10e repair and the
10h repaired copy (and ``RepeatedRows.forConverter``). A3: not built,
argued in ``version_capabilities.rst`` (more than a few lines). A4, A5,
A6 (assertions already strict; red shown), A7 (24 stale skip reasons to
0, conditions unchanged; six more stale claims corrected). Part B: the
logs cannot decide (runs 11-13 and 16 pass, 14-15 red; same images on
both sides; nothing in the tree between them); on failure the click
step's message now carries evidence read after the verdict (focus,
bounds, pointer, presses received) -- no wait, retry or reclick. Its
proposal (a bounded wait for the posted release) is a wait: tier 1's.

**Exit lines, checked by me before reading the report**
(``_build/p16u16d/``): reactor ``verify`` at ``0543c67e`` BUILD SUCCESS
(0 failures); ``--only`` thirteen-control batch "13 control(s) passed, 0
failed, in 2847 seconds" (started at ``7b7026d9``; the later commit only
renames a parameter); ``--only e2e`` alone "1 control(s) passed ... 1780
seconds"; ``--only hardening`` alone "... 606 seconds"; ``--only
workflow,percolator`` after the last commit "2 control(s) passed ... 837
seconds"; ``docs-build.sh`` PASSED twice. Its reds on old code: 5 run 1
failed (A1), 8 run 5 failed (A2), 19 run 1 failed (B).

**My own checks.** Diff read (the seven production files; the driver
change is test-side and passive -- two scene event filters that consume
nothing). **My injection** (``_build/p16-orch/u16d/``): at the call site in
``SearchSteps.RunComet``, ``deletion.deleteIfExists(file.path())``
replacing ``PercolatorSteps.deleteEarlierAttempt`` (the helper left
intact, unlike the agent's) -- ``CometPepXmlRepairStageTest``: "Tests run:
8, Failures: 1", ``aRetryDeletesTheReadOnlyOriginalAndCopy`` "{RUN_COMET=
.../k562_3.pep.xml: read-only: Windows' DeleteFile refuses it} ==>
expected: <SUCCEEDED> but was: <FAILED>"; restored, ``sha256sum -c`` OK,
record resolved. Module ``mvn -o -B -pl cometgui-workflow -am verify``:
BUILD SUCCESS, 19:53 min (domain 1297, provenance 709 / 2 skipped,
process 316, results 1312, tools 1263 / 1 skipped, params-comet 2153,
params-percolator 76, workflow 1128; 0 failures). ``--only workflow``:
"1 control(s) passed, 0 failed, in 505 seconds". No PIT (workflow is not
mutation-graded under ``D-016`` C; the other modules' changes are
comments). Tree clean; ``/tmp/cometgui-*-probe-*`` 0.

**Named remainders.** The DOS branch of ``clearReadOnly`` (like
``makeReadOnly``'s) has never run: Linux only. Part B's cause stays
undecided until the next macOS red prints its evidence (the exit-gate
release run may or may not show one). A3 recorded, not built.

Unit 16e -- the release workflow keeps what it builds, and scans dependencies (accepted 2026-12-05, twenty-fifth orchestrator)
------------------------------------------------------------------------------------------------------------------------------

Dispatched ~20:25 from ``scratch/p16/orch/briefs/u16e.txt`` (P16-44,
P16-47); one agent, no hang. Commits ``f7b69405`` (``release.yml``,
``check-workflows.py`` 54 to 72 self-test cases, the floor raised to 72,
``release-msi-tables.sh`` and ``.ps1``), ``3db0f962`` (``releasing.rst``
with *How the owner publishes a release, by hand*, ``testing.rst``,
``licence_audit.rst``, ``e2e_harness.rst``, AC-REL-01's note),
``1c1cd153`` (the MSI listing after the no-test-bridge step).

**What it did.** One upload step per runner straight after the checksums,
``actions/upload-artifact@043fb46d...`` (the pin the platform workflows
use), ``name: cometgui-release-${{ matrix.os }}``, ``path:
_build/release/``, ``if-no-files-found: error``, no ``if:`` (so an
unverified directory is never kept, and no verdict changes). The OSV scan
as its own step after it. On Windows, the built MSI's Binary and File
tables printed read-only through ``WindowsInstaller.Installer`` (the
script says "not run" elsewhere), red if it reads no rows -- **never yet
executed** (no Windows host); its first run is the exit-gate release run.
``check-workflows.py`` tighter than before: the one upload pin in every
workflow, the release upload's keys, path, name and placement fixed,
every ``permissions:`` read or none, ``github.token`` refused; the old
self-test case replaced by cases (a) upload in ``nightly.yml`` and
``pull-request.yml``, (b) tag, branch, other commit, (c) tokens and write
permissions, and ten more.

**Exit lines, checked by me before reading the report**
(``_build/p16u16e/``): ``--only hardening`` alone at ``1c1cd153``
"1 control(s) passed ... 609 seconds" (39 controls; census K lists both
new steps as REAL); ``--only workflows,docs,traceability,pipeline`` "4
control(s) passed, 0 failed, in 1612 seconds" (finished 21:26, after the
last commit at 20:49; the pipeline ran the scan, "dependency-scan:
PASSED -- 20 coordinate(s) scanned against OSV"); ``docs-build.sh``
PASSED before each ``.rst`` commit.

**My own checks.** Diff read (``release.yml`` whole; the ``.ps1`` and
``.sh`` line by line: read-only ``OpenDatabase(path, 0)``, ``Fetch`` to
``$null``, counts re-read by the shell, ``cygpath`` paths). **My
injection** (``_build/p16-orch/u16e/``): ``if-no-files-found: error``
deleted from ``release.yml`` -- ``check-workflows.sh`` exit 1, "with:
sets ['name', 'path'], not exactly ['if-no-files-found', 'name', 'path']"
and "if-no-files-found is None, not 'error'"; restored, ``sha256sum -c``
OK, clean exit 0. ``--only workflows,traceability,docs``: "3 control(s)
passed, 0 failed, in 125 seconds" (workflows 72 in 36 s). No Java
changed. Tree clean.

**Named remainders.** The MSI listing has never run. Stale comments
placed: ``release-e2e.sh`` and ``release_e2e_grade.py`` ("uploads
nothing") in 16h; ``check-workflows.py``'s "does not verify" note in 16g;
``run-pipeline-locally.sh`` in 16f (whose gates now include ``--only
pipeline``, since it adds a release step). **For tier 1:** the repository
is public (checked through the API: ``visibility public``), so a run
artefact can be downloaded by anyone signed in to GitHub for its
retention (90 days by default) -- *Blockers escalated*, twenty-fifth
entry.

Unit 16f -- every package carries its licence notices (accepted 2026-12-05, twenty-fifth orchestrator)
------------------------------------------------------------------------------------------------------

Dispatched ~21:32 from ``scratch/p16/orch/briefs/u16f.txt`` (P16-47);
one agent, no hang. Commits ``b22c5dd9`` (``packaging/THIRD-PARTY-NOTICES.txt``,
staging in ``build-app-image.sh``, ``release-notices.sh`` and
``release_notices.py``, the ``release.yml`` step after the no-test-bridge
check, ``check-workflows.py`` order, ``.gitattributes``) and ``a9c7309a``
(the ``notices`` control, a 73rd workflows case, the audit, releasing and
testing pages, ``run-pipeline-locally.sh``'s stale comment).

**What it did.** ``LICENSE`` and a notices file (five entries: CometGUI,
AtlantaFX 2.1.0 with its MIT text quoted whole, the runtime pointing at
its own ``legal/``, the jpackage launcher, Comet's Apache-2.0 text; each
quoted block's SHA-256 the audit's) staged beside the JARs, so jpackage
puts them in the application folder on every platform (Linux
``lib/app/``, measured; Windows ``app\``, macOS ``Contents/app/``, from
the pinned JDK's layout, not yet observed). **A defect found and fixed:**
``LICENSE`` had no ``.gitattributes`` rule, so the Windows runner's
``core.autocrlf`` would have shipped it CRLF; now ``-text``. The source-
offer sentence left out (the URL lives only in the remote); the WiX parts
and an installer licence page left to the owner. No package carries K562
data (measured: 219 files, 1708 JAR entries); the check enforces it. The
check opens the built package (tar in place, ``msiexec /a``, ``hdiutil
attach -readonly``) after verifying ``SHA256SUMS``. New control
``notices`` (17 damaged packages, floor 17, about 1 s): additive, lean.

**Exit lines, checked by me before reading the report**
(``_build/p16u16f/``), all after ``a9c7309a``: six-control batch "6
control(s) passed, 0 failed, in 161 seconds"; ``--only hardening`` alone
"... 604 seconds" (census: ``release-notices.sh`` REAL); ``--only
pipeline`` "... 1502 seconds" (41 executed, 0 unexpected; the notices
step passed on the sandbox's own archive); ``--only e2e`` "... 1777
seconds" (53 controls).

**My own checks.** Diff read (staging, ``.gitattributes``, the checker's
structure). **My injection** (``_build/p16-orch/u16f/``): the checker's
package-level spectrum/K562 test made ``if False`` -- ``--only notices``
FAIL, "1 of 20 case(s) not graded as expected", the case "a K562 file in
the package"; restored, ``sha256sum -c`` OK. ``--only
notices,license,workflows,checksums``: "4 control(s) passed, 0 failed,
in 37 seconds". ``release-notices.sh`` on the built Linux archive:
PASSED (219 files, 1708 JAR entries). No Java changed. Tree clean.

**Named remainders.** Windows and macOS halves never run: the exit-gate
release run proves them (a red there stops the MSI listing after it).

Unit 16g -- the Retry-After bound; the traceability unmet kind (accepted 2026-12-05, twenty-fifth orchestrator)
---------------------------------------------------------------------------------------------------------------

Dispatched ~23:00 from ``scratch/p16/orch/briefs/u16g.txt`` (P16-47);
one agent, no hang. Commits ``8ee1b98d`` (Part A), ``87a35e39`` (Part B;
its message says 15 new unit tests, the true number is 14, 48 to 62),
``7e0fcba3`` (Part C, ``check-workflows.py``'s docstring only).

**What it did.** A: confirmed in the installed Sphinx 9.0.4 that
``limit_rate`` honours a Retry-After (seconds or HTTP-date) with no cap;
``linkcheck_once.py`` now wraps ``limit_rate`` and reports a 429 whose
asked wait exceeds ``linkcheck_rate_limit_timeout`` (600 s, unchanged)
BROKEN at once, its row naming the header and the wait; two self-test
cases (an hour as seconds, as a date), 7 cases in about 4 s. B: kind
``unmet`` (requires ``phase`` and ``note``; refused against an unknown
phase, a phase whose ``:Proves:`` does not claim it, or one the board
does not record PASSED or PARTIAL; outranks every other kind; its own
summary row); the eight moved; the tally now 61 automated, 3 partial, 0
planned against finished phases, 8 human sign-off, 8 unmet; eleven
``planned`` entries remain, all phase 16 (AC-TST-07, AC-DOC-01, -02,
AC-REL-02, -03, AC-UX-01..06). Self-test 8 to 14 cases.

**Exit lines, checked by me before reading the report**
(``_build/p16u16g/``): ``--only workflows,docs,traceability`` "3
control(s) passed, 0 failed, in 130 seconds" after the last commit;
``nightly-linkcheck.sh --self-test`` 7 cases PASSED; the live link check
once (the wrapper sits on every live 429): exit 0, 268 links, 9 429s, 0
refused.

**My own checks.** Diff read (the ``limit_rate`` wrapper; the unmet
rules). **My injection** (``_build/p16-orch/u16g/``): ``checks.py`` line
302, the unmet entry's phase-has-run test made ``if False`` --
``traceability.sh --self-test`` exit 4, unit test
``test_unmet_against_a_phase_that_has_not_run_fails`` FAIL; restored,
``sha256sum -c`` OK. (A first attempt aimed at the wrong line changed
nothing -- the file's digest was unchanged -- and its green was not
counted.) ``--only traceability,docs,workflows``: "3 control(s) passed,
0 failed, in 129 seconds". Tree clean.

Unit 16h -- UX fixes AR-04 and AR-06; AR-01 recorded (accepted 2026-12-06, twenty-fifth orchestrator)
-----------------------------------------------------------------------------------------------------

Dispatched ~23:31 from ``scratch/p16/orch/briefs/u16h.txt`` (P16-47);
one agent, no hang. Commits ``f4b350d3`` (AR-04), ``0525e157`` (AR-06),
``904d7eaf`` (two stale comments), ``ed247ac6`` (triage, agent review,
ux06), ``620e38e9`` (three GUI tests asserting the old text), ``6c8fe723``
(a refused edit of the database box shown as typed).

**What it did.** AR-04: ``SectionArrivals`` and its note label removed
from every section (each pane keeps the specification's one-sentence
description); the PDV advisory in ``manifests/tools.json`` now says the
governing licence is not settled and CometGUI treats PDV as GPL-3.0 (no
phase, no claimed answer); Percolator 3.09's advisory names no phase; the
pinned identifier count 611 to 602 (the nine note ids). Test
``NoDevelopmentNoteUiTest`` walks the nine sections, three editor levels
and all 27 advisories. AR-06 (presentation only; model, writer, written
``comet.params`` and goldens unchanged): a fresh set shows an empty box
"No file chosen", "Error: No database chosen ...", the summary "1 error";
**Run on a fresh set is refused before any tool starts** ("the database
/some/path/db.fasta (database_name) does not exist or cannot be read";
already so on the old code) -- ``FreshDatabasePlaceholderUiTest``. AR-01:
triage "Not triaged: recorded for the owner's AC-UX-06 keyboard session
(owner, 2026-12-05)", ux06 points the evaluator to it. Reds on old code: 2
of 2 (AR-04), 2 of 4 (AR-06).

**Exit lines, checked by me before reading the report**
(``_build/p16u16h/``), all at ``6c8fe723``: ``-pl
cometgui-ui,cometgui-app,cometgui-archtests -am verify`` BUILD SUCCESS
(ui 855, app 625 / 91 opt-in skipped, 0 failures); thirteen-control batch
(shell, paramui, results, pdv, limelight, provenanceui, workflow,
percolator, install, params, manifest, docs, tests -- ``tests`` because
``manifests/tools.json`` changed) "13 control(s) passed, 0 failed, in
6248 seconds"; ``--only hardening`` "... 614 seconds"; ``--only e2e``
alone "... 1778 seconds".

**My own checks.** Diff read (``SpectrumInputsViewModel``,
``FieldViewModel``'s file problem, the manifest's advisory words).
**My injection** (``_build/p16-orch/u16h/``): ``holdsPlaceholder()`` made
to return false -- ``SpectrumInputsTest`` "Tests run: 12, Failures: 5",
e.g. "expected: <No file chosen> but was: <Not found:
/some/path/db.fasta>"; restored, ``sha256sum -c`` OK. ``-pl cometgui-ui
-am verify`` BUILD SUCCESS, 22:57 min (ui 855, 0 failures). ``--only
shell`` "1 control(s) passed, 0 failed, in 630 seconds". Tree clean;
``/tmp/cometgui-*-probe-*`` 0.

**Placed or escalated.** The user guide's own development notes and
false sentences (``comet_parameters.rst`` "still to come", "Written for
Phase NN" notes) go to 16i (brief amended before dispatch). For tier 1:
``SectionId.RUN``'s description is the specification's text and lists
what the Run section does not show; a missing database counts as an
error in the editor while Run's parameter half says it does not block
(the engine half refuses; Save still allowed) -- a product choice left
as it was.

Unit 16i -- UX fixes AR-05 and AR-07; the user guide's development notes (accepted 2026-12-06, twenty-fifth orchestrator)
-------------------------------------------------------------------------------------------------------------------------

Dispatched ~03:07 from ``scratch/p16/orch/briefs/u16i.txt`` (P16-47, the
user-guide sweep added after 16h); one agent, no hang. Commits
``adc1b4c6`` (AR-07), ``a1ad2d9b`` (AR-05), ``4aa08f91`` (the sweep, 13
pages), ``03964066`` (triage and agent review lines), ``01f6a8bb`` (a
view-model census gap found by its first module verify), ``686f5563``
(the e2e scenario's step 24 asserting the new heading text, found by its
first ``--only e2e``).

**What it did.** AR-07: the weights table's headings wrap to two lines,
narrower padding, per-column widths, sort order as an arrow (the words
kept in accessible help); ``ResultsWeightsUiTest`` checks every heading's
rendered text whole and distinct at 1280 by 800 in 19 sort states (red
on old code, all 19). AR-05: ``ToolWords``, one mapping from tool,
capability and evidence to the user guide's names and plain phrases;
visible text and accessible names in the Tool Manager use it; ids,
manifest, cache and provenance unchanged; ``ToolWordsTest`` reads every
domain constant (a new code without words is red). Sweep of ``docs/`` and
``docs/reference/`` (not ``docs/developer/``): phase, unit and "to come"
notes 0 on every page after; five false sentences corrected against the
code.

**Exit lines, checked by me before reading the report**
(``_build/p16u16i/``): ``-pl cometgui-ui,cometgui-app,cometgui-archtests
-am verify`` #2 at ``01f6a8bb`` BUILD SUCCESS (#1 red, fixed); nine
section harnesses at ``01f6a8bb`` "9 control(s) passed, 0 failed, in 2641
seconds"; ``--only e2e`` #1 red (the opt-in scenario's old text), #2 at
``686f5563`` "1 control(s) passed, 0 failed, in 1778 seconds"; ``--only
docs`` "... 110 seconds"; ``--only flakiness,quality,traceability`` at
``686f5563`` "3 control(s) passed ... 143 seconds". The last commit
touches only the opt-in scenario class, which ``e2e`` #2 ran.

**My own checks.** Diff read (``ToolWords``, the heading layout). **My
injection** (``_build/p16-orch/u16i/``): ``ToolWords`` line 78,
``XML_OUTPUT`` worded as the code itself -- ``ToolWordsTest`` "Tests run:
4, Failures: 2" ("XML_OUTPUT: expected \"writes Percolator XML\" but the
product says \"XML_OUTPUT\""), ``ToolRowViewModelTest`` 22 run, 1 failed;
restored, ``sha256sum -c`` OK. ``-pl cometgui-ui -am verify`` BUILD
SUCCESS, 23:04 min (ui 861, 0 failures). ``--only results,docs`` "2
control(s) passed, 0 failed, in 690 seconds". Tree clean;
``/tmp/cometgui-*-probe-*`` 0.

**For tier 1 (not ordered, not changed).** Codes and ids still shown
outside the Tool Manager: the Percolator section's build badge
("Capabilities observed by running it: XML_OUTPUT, ...",
``PercolatorViewModel``), the Provenance section's "the SHA-256 of comet
2026.03.0's executable", and two domain sentences shown verbatim in a
Tool Manager row only when a build cannot run or an install failed. The
PSM table's headings still say ", ascending" while the weights table
shows arrows. ``ToolWords`` can word them all if wanted.

Unit 16j -- UX fixes AR-03 and AR-02; three product sentences made true (accepted 2026-12-06, twenty-sixth orchestrator)
------------------------------------------------------------------------------------------------------------------------

Dispatched ~13:20 from ``scratch/p16/orch/briefs/u16j.txt`` (P16-47,
Part C added by P16-48); one agent, no hang. Commits ``dbdc1c58``
(AR-03), ``09a751c0`` (AR-02), ``d2bd785c`` (the Run description and
the database sentence), ``0a026309`` (Percolator badge and Provenance
labels in ``ToolWords``' words), ``ab3710d7`` (user guide, triage,
agent review, ux06), ``99792a83`` and ``a93a198b`` (SpotBugs in two
tests, found by its module verify), ``66cbe3cb`` (the e2e scenario's
step 28 by the guide's names, found by its first ``--only e2e``).

**What it did.** AR-03: the cause is the PSM table's own sideways
scroll (the section's scroll pane already follows Tab vertically and is
fit-to-width); ``HeadingInView`` scrolls the table to a focused heading
not wholly in its visible width, on both Results tables. AR-02: a label
above the draft (``param-expert-draft-keys``, pinned ids 602 to 603)
and the draft's accessible help: "In the draft, Tab types a tab
character. To leave it, press Ctrl+Tab for the next control or
Ctrl+Shift+Tab for the previous one."; Tab still types a tab (legal
between enzyme-row columns). Ruling 5: ``SectionId.RUN`` now "The
workflow's stages and the state of each, the Run and Cancel buttons,
whether the parameters and the workflow engine let a run start, the
outcome of the last run, and the rerun preview." (specification
unchanged; a test walks the shown section); with no database the
parameters' half says "The run is refused until a database is chosen."
(named but unreadable: "... until the database chosen is a file that
exists and can be read."), Save of a fresh set still allowed (tested);
the Percolator badge, registration and setting lines and the Provenance
labels in ``ToolWords``' words, the record, exports and manifest keeping
their codes. Ruling 6: ``triage.rst`` gains *Observations for the
owner's UX sessions*, OB-01 (the PSM headings' words against the
weights table's arrows), untriaged; ux06 K12 points to it. The paramui
gate's control 6b now expects the new sentence (its injection anchor
unchanged, still red). Reds on old code: ui 87 run / 15 failed, app 35
run / 17 failed; six injections of its own, each red and restored.

**Exit lines, checked by me before reading the report**
(``_build/p16u16j/``): ``-pl cometgui-ui,cometgui-app,cometgui-archtests
-am verify`` #3 at ``a93a198b`` BUILD SUCCESS (50:47 min; ui 865, app
630 / 91 opt-in skipped, 0 failures; #1 and #2 red on SpotBugs, fixed);
eight section harnesses at ``99792a83`` "8 control(s) passed, 0
failed, in 2610 seconds"; ``--only e2e`` #1 red (step 28's old names),
#2 alone at ``66cbe3cb`` "1 control(s) passed, 0 failed, in 1770
seconds" (53 controls); ``--only flakiness,quality,traceability`` at
``66cbe3cb`` "3 control(s) passed ... 144 seconds"; ``docs-build.sh``
PASSED before the ``.rst`` commit.

**My own checks.** Diff read (``RunControl``, ``RunReadinessViewModel``'s
database sentence, ``HeadingInView``, the paramui gate's 6b change: its
expected text only, the injection unchanged). **My injection**
(``_build/p16-orch/u16j/``): ``RunReadinessViewModel.databaseSentence``,
``.orElse(DATABASE_NOT_READABLE)`` made ``.orElse("")`` (a path the
agent's own injections did not take) -- ``RunControlTest`` "Tests run:
3, Failures: 1", ``theDatabaseIsSaidInTheParametersHalf`` "named, but
not found ==> expected: <The run is refused until the database chosen is
a file that exists and can be read.> but was: <The parameters do not
block a run.>"; restored, ``sha256sum -c`` OK, record removed. ``mvn -o
-B -pl cometgui-ui -am verify`` at ``66cbe3cb``: BUILD SUCCESS, 23:30
min (ui 865, 0 failures). ``--only results,provenanceui`` at
``66cbe3cb``: "2 control(s) passed, 0 failed, in 1301 seconds". No PIT
(``org.cometgui.ui`` is not a mutation target). Tree clean;
``/tmp/cometgui-*-probe-*`` 0.

**Named remainders (not in ruling 5's words; left).** Codes still shown
in the Percolator section's resolver reasons ("lacks XML_OUTPUT, which
Limelight conversion needs", graded by the percolator gate's control 4)
and its Limelight status line; the Provenance section shows an
invocation's own id (``comet-01``, its log's name), commands, paths and
event payloads as recorded; the two Tool Manager domain sentences;
Ctrl+Tab proved on Linux only.

Unit 16k -- ruling 1: the event-ordered click (accepted 2026-12-06, twenty-sixth orchestrator)
----------------------------------------------------------------------------------------------

Dispatched ~17:46 from ``scratch/p16/orch/briefs/u16k.txt`` (P16-48);
one agent, no hang. Commits ``c241ccca`` (driver and tests),
``a4217dab`` (``e2e_harness.rst``, ``architecture.rst``), ``2b14131e``
(the no-fixed-sleep class count, 153 to 171, measured), ``64885bb0``
(comments and one sentence of prose: under Monocle the release is queued
on the application thread, not delivered while posting).

**What it did.** Test code only. ``RobotFxUiDriver.clickOn`` arms a
``CountDownLatch`` in 16d's mouse record on the FX thread just before
posting the click; the scene's filter (consuming nothing) counts it down
on the first release after posting; the clicking thread waits at most
``CLICK_RELEASE_BOUND`` = 5 s, then takes its barrier as before. On
timeout: "the release of the click on #ID was not received by the scene
within 5 s [read after the failure: <16d's evidence>]". No second click,
no other wait changed; every platform. 16d's evidence now ends with how
long the release took. Only ``RobotFxUiDriver`` waits: it is Tier A's
driver, the driver inside the packaged app behind Tier B's bridge, and
the GUI tests' robot; ``BridgedUiDriver`` forwards to it;
``TestFxUiDriver`` runs only under Monocle and TestFX already waits for
its events. ``ClickReleaseUiTest`` (3 tests, ~6.5 s): a release consumed
by a window filter fails within 5 s to 7 s with one release posted; a
stand-in late window server (the window filter holds the release and
fires a copy 30 pulses later) is waited for; an ordinary click. Its own
injection (the wait removed): 3 run, 2 failed, "the toggle, read at once
after the click ==> expected: <true> but was: <false>" -- the macOS
``#launch`` red's shape. The stand-in's lateness is an ``AnimationTimer``
(a model of latency, not a wait any thread sleeps on; said in the
guide).

**Exit lines, checked by me before reading the report**
(``_build/p16u16k/``): ``-pl cometgui-app -am verify`` at ``a4217dab``
BUILD SUCCESS (50:41 min; app 633 / 91 opt-in skipped, ui 865, 0
failures); twelve controls (eight section harnesses, install,
flakiness, quality, docs) at ``2b14131e`` "12 control(s) passed, 0
failed, in 2706 seconds"; ``--only hardening`` alone "... 607 seconds";
``--only e2e`` alone "1 control(s) passed, 0 failed, in 1776 seconds".

**An irregularity, recorded.** The agent wrote ``REPORT.txt`` ("STATE
DONE", tree clean) at 20:13 and then went on editing: at 20:14 its
correction of the Javadoc was in the working tree while my own injection
run compiled (the edit was comment-only, so my result stands); it
committed ``64885bb0`` at ~20:15 and stopped on my message. No gate
re-ran for that commit (comments and prose; the two ``.java`` files keep
their line counts); I re-ran the module verify and ``--only docs`` after
it.

**My own checks.** Diff read (``clickOn``, the latch armed on the FX
thread before ``mouseClick``, counted down only on a release after
posting; ``awaitRelease``'s bound and message). **My injection**
(``_build/p16-orch/u16k/``): ``expectRelease`` made to count its own
latch down at once (the wait a no-op by another route than the
agent's) -- ``ClickReleaseUiTest`` "Tests run: 3, Failures: 2",
``aLateReleaseIsWaitedFor`` "the toggle, read at once after the click
==> expected: <true> but was: <false>",
``aReleaseNeverReceivedFailsWithinTheBound`` "Expected
java.lang.AssertionError to be thrown"; restored, ``sha256sum -c`` OK.
``mvn -o -B -pl cometgui-app -am verify`` at ``64885bb0``: BUILD
SUCCESS, 50:33 min (app 633 / 91 opt-in skipped, 0 failures). ``--only
docs`` at ``64885bb0``: "1 control(s) passed, 0 failed, in 110 seconds".
No PIT (test code only). Tree clean; ``/tmp/cometgui-*-probe-*`` 0.

**Named remainder.** Whether the macOS ``#launch`` red was ordering is
shown only by the final release run's macOS job: read
``TierBCanonicalScenarioTest#launch`` in the step *Tier B canonical
end-to-end on that exact artefact*; if red, its message says whether the
release never arrived in 5 s or arrived and the entry was still not
selected.

Unit 16l -- rulings 2 and 3, and the retention line (accepted 2026-12-06, twenty-sixth orchestrator)
----------------------------------------------------------------------------------------------------

Dispatched ~21:08 from ``scratch/p16/orch/briefs/u16l.txt`` (P16-48);
one agent, no hang. Commits ``d380776b`` (retention), ``08cc61d6`` (the
``planned`` rule and the eleven entries), ``fc53fd2b`` (503s),
``ab9fc524`` (``testing.rst`` records the live link check).

**What it did.** A: ``release.yml``'s upload ``retention-days: 7``;
``check-workflows.py`` requires exactly the four ``with:`` keys and the
value 7 (cases "retention-days dropped" and "retention-days 90"; floor
73 to 75); ``releasing.rst`` in three places (the artefacts section, the
publishing steps, the checklist): download within 7 days of the run, or
re-run the release workflow at the publishing commit first. B:
``planned`` refused against PASSED or PARTIAL (``PLAN-PHASE-RUN``); unit
tests 62 to 68 (4 red on the old rule), self-test 14 to 15 cases (the
new one "THE GATE DID NOT FAIL" on the old rule). The eleven:
``AC-REL-02``, ``AC-REL-03``, ``AC-UX-01`` .. ``06`` human (sign-off to
come, each note saying what the person does and where the material is);
``AC-TST-07`` (Tier B passed only on Linux), ``AC-DOC-01`` (no Read the
Docs build seen) and ``AC-DOC-02`` (not every criterion tested or human)
unmet against phase 16; none made tested. Map: 61 automated, 0 partial,
0 planned, 8 human, 11 unmet. **A judgement, accepted by me and put to
tier 1:** to write "unmet" against phase 16 as ruling 2 orders, the
``unmet`` kind (16g) is now accepted against a phase IN PROGRESS as well
as one run; still refused against NOT STARTED or a phase not on the
board. Unmet never counts as met, so it can add no pass. C: a link Sphinx
reports ignored for a 503 goes through the 429's own bounded wait with
the 503's Retry-After (over 600 s: broken at once; within: asked again;
no further wait: broken naming the 503); the shell grader also grades any
row still "ignored" as broken; self-test 7 to 10 cases (clears, never
clears, an hour), red with the branch removed and with the old grader.
Live link check once at ``fc53fd2b``: exit 0, 268 links, no 503, five
429s waited out.

**Exit lines, checked by me before reading the report**
(``_build/p16u16l/``), all at ``ab9fc524``: ``--only
workflows,traceability,docs`` "3 control(s) passed, 0 failed, in 133
seconds" (workflows 75, traceability 15); ``docs-build.sh`` PASSED;
``nightly-linkcheck.sh --self-test`` "10 case(s)" PASSED;
``traceability.sh --self-test`` "15 case(s)" OK; ``check-workflows.sh
--self-test`` "75 damaged copies rejected"; the live check "PASSED --
268 external link(s) resolved, none broken".

**My own checks.** Diff read (``_check_planned`` and ``_check_unmet``'s
phase tests, the ``with:`` keys and value check, ``release.yml``'s one
added line ``retention-days: 7``). **My injection**
(``_build/p16-orch/u16l/``): ``check-workflows.py`` line 825, the
retention value test made ``if False and ...`` -- ``check-workflows.sh
--self-test`` exit 4, "FAIL release upload: retention-days 90 exit 0
(expected 1) HARNESS FAILURE -- the check PASSED with the defect present"
(and the "dropped" case red for another reason); restored, ``sha256sum
-c`` OK. ``--only workflows,traceability,docs,pipeline`` at
``ab9fc524``: "4 control(s) passed, 0 failed, in 1824 seconds"
(pipeline 41 steps in 1691 s, its link-check step through the changed
wrapper). No Java changed. Tree clean.

**For tier 1.** (1) The ``unmet``-against-IN-PROGRESS acceptance above.
(2) A 429 or 503 answered for ever with a Retry-After within 600 s is
retried with no cap on the count (Sphinx's ``limit_rate``); only the
job's timeout ends it -- predates this unit. (3) Sphinx reports a checked
anchor on a page it cannot decode as "ignored", and that link passes; not
a 503, recorded in ``testing.rst``, left.

Unit 16m -- ruling 4: ``clearReadOnly`` on NTFS, a graded Windows check (accepted 2026-12-06, twenty-sixth orchestrator)
------------------------------------------------------------------------------------------------------------------------

Dispatched ~22:07 from ``scratch/p16/orch/briefs/u16m.txt`` (P16-48);
one agent, no hang. One commit, ``e13b7509`` (no production code).

**What it did.** ``release-platform-checks.sh`` check 11 (Windows only;
"not run on <os>" elsewhere): ``PepXmlRepairRunProbe`` gains case
``rerun-home-e-acute`` -- check 10's accented-home search through
``CometWorkflow``, so the product repairs the pepXML and makes the
original and the copy read-only itself; the probe reads the DOS
attribute (and that no POSIX view exists); a control file made read-only
by the product's ``RunResultFiles.makeReadOnly`` must refuse a bare
``Files.delete`` with ``AccessDeniedException`` (so the check can see
the fix missing); then the application's own retry path
(``checkReuse``, ``withForced(offeredForced)``, ``start``, after one
byte appended to the PIN) must run ``run-comet`` again ("attempt 2,
succeeded"), replace both files and leave them read-only. ``grade_11``
requires every line; ``--self-test`` part 5 grades 18 transcripts (one
green, 17 red, one the fix-removed shape). A Java test of the same
sequence under the ``WindowsDelete`` stand-in
(``CometPepXmlRepairStageTest#theReleaseChecksRetryReplacesTheReadOnlyFiles``)
is red with ``clearReadOnly`` removed from ``deleteEarlierAttempt``
(14 run, 3 failed). The e2e harness's control P requires the new
self-test line. On Linux the probe ran with the pinned Comet (exit 0,
9 s; the retry path SUCCEEDED, attempt 2); nothing has run on NTFS --
the exit-gate release run is its first.

**Exit lines, checked by me before reading the report**
(``_build/p16u16m/``), all at ``e13b7509``: ``-pl cometgui-workflow
-am verify`` BUILD SUCCESS (19:32 min; workflow 1129, 0 failures);
``--only workflows,docs,traceability,workflow`` "4 control(s) passed, 0
failed, in 512 seconds"; ``--only e2e`` alone "1 control(s) passed, 0
failed, in 1774 seconds"; ``--only hardening`` alone "... 608 seconds";
``release-platform-checks.sh`` "PASSED on linux" and ``--self-test``
"18 check-11 transcripts graded as expected"; ``docs-build.sh`` exit 0.

**My own checks.** Diff read (``grade_11``, the probe's case and its
control). **My injection** (``_build/p16-orch/u16m/``):
``grade_11``'s bare-delete requirement made a no-op -- ``--self-test``
exit 1, "BAD bare-delete-allowed want 1 [FAIL] line(s)", "FAILED -- 1
of 18 check-11 transcript(s) not graded as expected"; restored,
``sha256sum -c`` OK.
``mvn -o -B -pl cometgui-workflow -am verify`` at ``e13b7509``: BUILD
SUCCESS, 19:37 min (workflow 1129, 0 failures). ``--only workflow``:
"1 control(s) passed, 0 failed, in 510 seconds". No PIT (no production
Java). Tree clean; ``/tmp/cometgui-*-probe-*`` 0.

**Named remainders.** Nothing has run on NTFS: the exit-gate release
run's Windows job is read for check 11. Found by the agent, not changed:
``docs/reference/project_format.rst`` (about line 217) and
``docs/developer/workflow_engine.rst`` (about line 1256) say
``makeReadOnly``'s DOS branch has never run; it ran in release run 16's
check 10 (the repair makes both files read-only), only its effect was
never observed -- to be corrected once the release run has observed it;
control P does not require the check-5d and check-10 self-test lines;
``verify-all-gates.sh``'s e2e description names only the check-6
self-test.

The exit gate -- proposed grades (twenty-sixth orchestrator, 2026-12-07)
------------------------------------------------------------------------

Proposed by me for tier 1, each from evidence I read or ran myself; tier
1 re-runs them and runs ``scripts/build.sh`` and the full
``scripts/verify-all-gates.sh`` once at the final commit. Final commit
of the units: ``9945d0bc`` (release run 17, pull-request run 10).

#. **Documentation build, link check, Read the Docs -- PARTIAL.**
   ``docs-build.sh`` passes with 0 warnings (run by me before every
   commit this session, last at ``the commit recording these grades``); the live link check passed
   at ``fc53fd2b`` (unit 16l: 268 links, none broken, no 503) and inside
   ``--only pipeline`` at ``ab9fc524`` (my run); Read the Docs: no project
   is connected that anyone has seen build, so the hosted half is
   unverified -- the owner's (connect it, read its first build).
#. **Traceability -- PARTIAL.** ``traceability.sh`` PASSED: 100 ``R-``
   rules all implemented by a phase; 80 ``AC-``: 61 automated, 0
   partial, 0 planned, 8 human sign-off (still to come), **11 unmet**
   (``AC-TST-01``, ``-03``, ``-05``, ``-10``, ``AC-RES-10``,
   ``AC-INS-02``, ``-07``, ``-09``; and phase 16's ``AC-TST-07``,
   ``AC-DOC-01``, ``AC-DOC-02``). Not met while any criterion is unmet or
   a human sign-off is outstanding.
#. **A clean machine per tier-1 platform -- NOT MET (owner's), automated
   half PARTIAL.** Release run 17: Linux Tier B canonical, Limelight and
   no-XML passed on the packaged artefact (45 passed, 0 red); Windows and
   macOS Tier B pass ``freshHome`` and ``launch`` (macOS's ``#launch``
   with 16k's ordered click) and stop at the "two installs" wait (unit
   10c's named remainder: on those platforms the manifest's managed
   Percolator 3.09 is the default before Limelight is enabled). A hosted
   runner is not a user's clean machine; the real installs are the
   owner's.
#. **Checksums, SBOM, licence audit -- PARTIAL.** Release run 17 built
   all three packages with ``SHA256SUMS`` and an SBOM (CycloneDX JSON and
   XML), verified on each runner, kept as run artefacts for 7 days
   (``expires_at`` 2026-12-13 ~23:53-23:57 UTC), downloaded by me and
   every file verified with ``sha256sum -c``; the OSV scan passed on all
   three (canary OK); every package carries ``LICENSE`` and
   ``THIRD-PARTY-NOTICES.txt`` (checked on the runner; the Linux tarball
   also by me). Not yet *published* (the owner's act, within 7 days of a
   run, or after re-running the workflow at the publishing commit); the
   licence audit (``licence_audit.rst``) is compiled and its sign-off
   line empty -- the owner's, with its decisions (the WiX/MS-RL question:
   the MSI's Binary table, listed for the first time in run 17, holds
   ``WixCA``, ``WixUIWixca``, ``JpCaDll`` and six WixUI bitmaps and
   icons).
#. **``D-001`` resolved and recorded -- MET as a decision; the owner's
   confirmation before redistribution outstanding.** ``D-001`` is
   DECIDED 2026-08-29 (GPL-3.0); ``AC-REL-02`` is mapped human, the
   owner confirming it before any public redistribution (releasing.rst,
   checklist step 2).
#. **Six UX activities -- NOT MET (owner's).** All six prepared (unit
   15), none run; AR-02 to AR-07 fixed (16h-16j); AR-01 and observation
   OB-01 recorded untriaged for the owner's sessions. The agent review
   satisfies no ``AC-UX`` criterion.
#. **No release-critical test quarantined; every release gate passes --
   PARTIAL.** ``scripts/ci/quarantine.toml`` holds no entry (``schema = 1``
   only). Pull-request run 10 at ``9945d0bc``: the gate job ``146300549353`` success in 54 min (12 modules, 10,923 tests, 0 failures; SBOM, OSV scan, workflows and the flakiness check "no release-critical test quarantined" passed), PIT pieces domain, provenance, process, params-comet, params-percolator, install, results and workflow success; tools success (2 h 15 min, within its 247-minute timeout); **all ten jobs success**, 47 packages graded, 0 below 80%. Release run 17: every
   job at its expected end -- Linux at sign/notarise (exit 70 by design:
   no signing infrastructure), Windows and macOS at Tier B's "two
   installs" wait (10c's remainder), so the release pipeline is not
   wholly green. ``scripts/build.sh`` and the full
   ``verify-all-gates.sh`` are tier 1's, at this commit.
#. **The CI fixture -- MET** (units 2, 5a-5e, 7a-7d; tier 1 confirmed the
   floors in ``scripts/fixtures/fixture-acceptance.json``): the trimmed
   FASTA (3,698 records, 2,539,164 bytes) committed with UniProt's
   attribution; the nightly jobs that named ``D-006`` search the K562
   pair against it on a runner and pass against reviewed goldens
   (nightly run 46249984063); the acceptance check passes and its
   self-test is red on the identified proteins alone (an over-filtered
   FASTA); no job fetches the whole proteome (5e's proof).
#. **The Windows RAW smoke test -- MET** (unit 11, ``AC-TST-11``
   tested): ``ph050213_18.raw`` searched through the product on a
   Windows runner, green against reviewed goldens (nightly run
   47292791191) and red on a planted defect (47292794543, 32
   mismatches).

What only the owner can do -- the list, with exactly what to do
---------------------------------------------------------------

#. **The six UX sessions** (gate item 6; ``AC-UX-01`` .. ``06``): run
   each from its page under ``docs/developer/ux_validation/``
   (``ux01_task_analysis`` .. ``ux06_keyboard_accessibility``) with the
   people each names, record it with ``recording.rst``, and triage the
   findings in ``triage.rst``. Bring to the keyboard session (ux06) the
   recorded AR-01 (719 Tab stops) and to the session that reads the PSM
   table observation OB-01 (the PSM headings say ", ascending" in words
   while the weights table shows arrows); both are untriaged.
#. **Real installs on clean Mac and Windows computers** (gate item 3):
   install only CometGUI from the release run's ``.dmg`` / ``.msi`` and
   complete the Definition of Done workflow (``releasing.rst``, *What
   only a person can do*). The hosted runners cover only the automated
   half, and on Windows and macOS stop at the "two installs" wait.
#. **The licence audit's sign-off and its decisions** (gate item 4;
   ``AC-REL-03``): answer the questions in ``licence_audit.rst``, *What
   the owner must do* (among them the WiX/MS-RL question, now with the
   MSI's Binary table from release run 17), and sign it.
#. **Confirm** ``D-001`` before any public redistribution (gate item 5;
   ``AC-REL-02``).
#. **Connect Read the Docs** to the repository, build, and read its
   first build's log (gate item 1; ``AC-DOC-01``); create no account on
   the project's behalf.
#. ``D-011`` **option D**: ask UWPR/Comet for an x86-64 macOS Comet
   asset (the owner said "I'll handle D").
#. **Mark the CI checks required** on ``main`` (the pull-request
   pipeline's ``gate`` job and every ``mutation`` piece) in the
   repository's settings.
#. **Publish the release artefacts** (``releasing.rst``, *How the owner
   publishes a release, by hand*): download the three
   ``cometgui-release-*`` artefacts **within 7 days of the run** (release
   run 17's expire 2026-12-13 ~23:53 UTC) -- or re-run the release
   workflow at the publishing commit first -- check each against its
   ``SHA256SUMS``, then create the tag and the GitHub release with the
   source offer, after ``D-001``.
#. **Signing and notarisation, if wanted**: obtain the Apple Developer ID
   certificate and notarisation credentials and a Windows code-signing
   certificate, and add the signing step deliberately; otherwise release
   unsigned, as the user pages already say (``releasing.rst``,
   *Signing, notarisation and publishing: not done*).

Runner runs relied on
=====================

Every pushed branch and every run, with its URL, commits and conclusion.

.. list-table::
   :header-rows: 1
   :widths: 22 22 56

   * - Branch
     - Commits
     - Run and conclusion
   * - ``phase16/raw-trial-1``
     - ``6dae9f5`` plus trigger commit ``25abc52`` (adds
       ``.github/workflows/phase16-raw-trial.yml``, a copy of
       ``scripts/spikes/windows-raw-trial/workflow.yml``, 63 lines, nothing
       else)
     - https://github.com/mriffle/CometGUI/actions/runs/43150059739 --
       ``phase16-raw-trial``, job ``130956861567``, **success**, 2026-11-12
       03:43-03:44 UTC. The ``RAW-TRIAL|`` lines of its log are the result.
   * - ``phase16/fixture-ci-1``
     - ``1b99621`` plus trigger commit ``5ff8332`` (adds ``push:
       branches: [phase16/fixture-ci-1]`` to ``.github/workflows/nightly.yml``,
       3 lines, nothing else), pushed by the eighth orchestrator 2026-11-29
     - https://github.com/mriffle/CometGUI/actions/runs/46249984063 --
       ``nightly``, runner Xeon Platinum 8573C, 4 CPUs. Unit 7b's jobs:
       large-dataset ``141305808611`` **success** (4 pairs RUN-PASSED);
       determinism-fixture ``141305808547`` **success**; fixture-acceptance
       ``141305808523`` **success** (ok 60, RED 0; self-test OK);
       performance-fixture ``141305808482`` failure, exit 4, NO BASELINE (by
       design). Stubs exit 70: GUI suites ``141305808593``, Windows RAW
       ``141305808572``, Limelight sandbox ``141305808545``. Older jobs:
       tool manifest, determinism, version matrix success; performance
       ``141305808524`` failure (NO BASELINE, as before); real checks
       ``141305808432`` still running at 10:25 UTC (not this unit's);
       **completed, success**, 09:58:26-10:20:50 UTC (read by the ninth
       orchestrator from the API).
   * - ``phase16/pr-pipeline-1``
     - ``8ac0e55`` plus trigger commit ``273a25d`` (adds ``push: branches:
       [phase16/pr-pipeline-1]`` to ``.github/workflows/pull-request.yml``,
       5 lines with a comment, nothing else), pushed by the ninth
       orchestrator 2026-11-30 00:44 UTC (tier 1's ruling, the brief's
       section *... unit 7c*: once, after 7c round 2)
     - https://github.com/mriffle/CometGUI/actions/runs/46330660173 --
       ``pull-request``, job ``141559469807`` "Pull-request gate",
       **failure**, 00:44:06-00:52:04 UTC (8 min; the 90-minute timeout not
       reached). Steps 1-6 success, among them *Phase 00's outputs* in 84 s
       (00:44:32-00:45:56). Step 7 ``maven-verify.sh`` failure: domain,
       provenance, process, results green (1239, 709, 286, 1312 tests);
       tools red (1159 run, 30 failures, 8 errors, 1 skipped) and every
       later module SKIPPED by the reactor; steps 8-17 skipped. Log saved
       at ``_build/p16-orch/prp1/job-141559469807.log``.
   * - ``phase16/pr-pipeline-2``
     - ``81ccca0`` (unit 7d) plus trigger commit ``466efe4`` (the same
       5-line push trigger, naming this branch, nothing else), pushed by
       the tenth orchestrator 2026-11-30 03:11 UTC; built without a
       worktree, from a private index (``_build/p16-orch/push-trigger.sh``)
     - https://github.com/mriffle/CometGUI/actions/runs/46345438261 --
       job ``141606517057``, **failure**, 03:11-03:13 UTC. The X11 step
       green (139 packages fetched and checked 10 s, extracted 9 s); the
       inputs step green (67 s); ``maven-verify.sh`` failed in 1 min on
       Maven Central's "429 Too Many Requests" for
       ``org.junit:junit-bom:pom:5.14.4`` -- the service, not the
       project. Log ``_build/p16-orch/prp2/``.
   * - ``phase16/pr-pipeline-3``
     - ``81ccca0`` plus trigger commit ``2f43e7a`` (the same trigger,
       naming this branch), pushed 2026-11-30 03:14 UTC: the same commit
       again after the 429
     - https://github.com/mriffle/CometGUI/actions/runs/46345784710 --
       job ``141607622101``, **failure**, 03:14-03:23 UTC. Steps 1-7
       green; reactor: parent 13 s, domain 32 s, provenance 48 s, process
       57 s, results 1:27, **tools FAILURE** 3:22 (1194 tests, 1 failure,
       1 skipped) -- the 13 classes red in run 46330660173 green but one
       test, ``PdvControllerRealPdvTest.shutdownEndsPdv``, PDV's exit
       143 expected, 124 seen; later modules SKIPPED. The runner's
       ``timeout`` is uutils' (Ubuntu 26.04), which answers 124 for its
       own SIGTERM (unit 7d's finding, fixed in the test's wrapper,
       ``5913560``). Log ``_build/p16-orch/prp3/``.
   * - ``phase16/pr-pipeline-4``
     - ``5913560`` (unit 7d's fix) plus trigger commit ``d4e2b79`` (the
       same trigger, naming this branch), pushed 2026-11-30 03:46 UTC
     - https://github.com/mriffle/CometGUI/actions/runs/46349149312 --
       job ``141618378349``, **failure**, 03:46-03:59 UTC, runner image
       ubuntu-26.04, 4 CPUs. Steps 1-7 green (x11 17 s, inputs 93 s;
       ``maven-verify.sh`` from 03:48:42); reactor: parent 11 s, domain
       41 s, provenance 59 s, process 1:05, results 1:47, **tools SUCCESS
       4:54**, install FAILURE 44 s (1090 tests, 2 failures:
       ``RealBinaryProbeTest.theRealSymbolVersionFailure``, the stub;
       ``HostCxxRuntimeTest.whatIsReadIsInsideTheBracket``, GLIBCXX 3.4.35
       read against this host's bound 3.4.32); later modules SKIPPED. Log
       ``_build/p16-orch/prp4/``.

   * - ``phase16/pr-pipeline-5``
     - ``e2fd73e`` (unit 7d round 2: the job in a Debian 12 container) plus
       trigger commit ``41a22e5`` (the same push trigger, naming this
       branch, nothing else), pushed by the eleventh orchestrator
       2026-11-30 05:08 UTC. Purpose: the first run in the container --
       every suite's outcome and the job's time against 90 minutes
     - https://github.com/mriffle/CometGUI/actions/runs/46357607355 --
       job ``141645253277``, **cancelled at the 90-minute timeout**,
       05:08:36-06:38:42 UTC, inside PIT. Steps 1-14 green: the image
       pulled by digest; packages 32 s (93 installed, each held to its
       pin); build user ``cometgui`` uid 1001, a mode-000 file refused to
       it; toolchain 11 s, fonts 2 s, venv 7 s, X11 40 s, inputs 83 s;
       ``maven-verify.sh`` **BUILD SUCCESS** in 41 min 53 s, every module,
       10,590 tests, 0 failures, 0 errors, 96 skipped (the opt-in
       classes); artefacts 6 s, format evidence 1 s. Step 15
       ``test-gates.sh``: coverage, the class audit and ArchUnit green in
       about 1 s, then PIT at 4 threads from 05:53:43, unfinished when
       cancelled (44 min 53 s). Steps 16-22 not reached. Log
       ``_build/p16-orch/prp5/``.
   * - ``phase16/pr-pipeline-red-1``
     - ``e2fd73e`` plus trigger commit ``2bf8a2a`` (the push trigger naming
       this branch) plus planted defect ``95987e7`` (P16-16): one byte of
       one pin, ``gcc-12``'s SHA-256 in ``scripts/ci/debian-12-container.tsv``
       ``...360e49d`` to ``...360e490``, nothing else. Purpose: the runner
       red on a one-byte wrong pin, on the root path in the container the
       agent could not run here
     - https://github.com/mriffle/CometGUI/actions/runs/46357608779 --
       job ``141645257481``, **failure** as planted, 05:08:37-05:09:08 UTC:
       the image pulled by digest, then step 4 (packages, as root) exit 1,
       "REFUSED: gcc-12 12.2.0-14+deb12u1 (gcc-12_12.2.0-14+deb12u1_amd64.deb)
       has SHA-256 ...360e49d; the list pins ...360e490" -- after apt's
       download-only pass (signed index checked), **before anything was
       installed** (no "Unpacking" or "Setting up" line); every later step
       skipped. Log ``_build/p16-orch/prr1/``.

   * - ``phase16/pr-pipeline-6``
     - ``eacb761`` (unit 7d round 3: PIT as its own job of nine pieces;
       the font stack from the snapshot, ``bd13a85``) plus trigger commit
       ``d442e53`` (the push trigger naming this branch, nothing else),
       pushed by the twelfth orchestrator 2026-11-30 19:24 UTC. Purpose:
       the measuring run -- the gate job's time against 90 minutes with
       every step reached; each PIT piece's time at ``timeout-minutes:
       360``; the check names from the run's check-runs
     - https://github.com/mriffle/CometGUI/actions/runs/46494894019 --
       **gate job** ``142117027373`` "Pull-request gate" **success**,
       19:24:41-20:19:26 UTC, **54 min 45 s against 90** (log
       ``_build/p16-orch/prp6/``): packages 31 s, toolchain 11 s, fonts
       (snapshot) 2 s, venv 7 s, X11 23 s, inputs 101 s;
       ``maven-verify.sh`` 50 min 46 s, BUILD SUCCESS, every module, 10,590
       tests, 0 failures, 0 errors (application 26:11, workflow 6:35,
       tools 5:06, ui 4:08); artefacts, format evidence, the gates step
       without PIT (coverage per module, the class audit, ArchUnit 1285
       classes and 9 rules) about 11 s; integration tests (none, asserted),
       strict docs 35 s, traceability (48 unit tests), SBOM, OSV (20
       coordinates), the workflow check and flakiness all **PASSED** --
       the first run in which every step of the job ran. **PIT pieces**
       (each from 19:24:40/41): params-percolator success 4 min 8 s, domain
       success 4 min 54 s, provenance success 8 min 6 s, process success
       15 min 27 s, install success 16 min 49 s, params-comet success 17 min
       23 s, results success 42 min 58 s, workflow success 1 h 25 min 38 s,
       **tools success 2 h 3 min 22 s** (the slowest; the merge waits for
       it). Every piece at 4 threads on 4 cores; each ends "OK: PIT piece
       ..."; PASS lines 7+8+4+6+1+9+7+1+4 = **47 packages**, the whole
       target list, 0 ``BELOW`` (read by me from the nine jobs' own logs,
       ``_build/p16-orch/prp6/``). Check-run names on ``d442e53`` (from
       api.github.com): ``Pull-request gate`` and ``PIT mutation gate --
       cometgui-<module>`` for the nine modules, all success

   * - ``phase16/pr-pipeline-7``
     - ``3d7d7a7`` (7d round 3: R3-T ``2f39d4b``; each piece's timeout by
       ``ceil(2 x seconds / 60)`` from run 46494894019; the figures and the
       owner's steps in ``testing.rst``) plus trigger commit ``3b2a68d``
       (the push trigger naming this branch, nothing else), pushed by the
       twelfth orchestrator 2026-11-30 21:36 UTC. Purpose: the full set
       green at the final timeouts
     - https://github.com/mriffle/CometGUI/actions/runs/46518512248 --
       gate job ``142200579435`` **success**, 21:36:31-22:25:48 UTC, **49 min
       17 s** against 90. Pieces at their final timeouts, all success but
       one: params-percolator 4:03 (timeout 9), domain 5:58 (10), provenance
       7:01 (17), process 12:20 (31), params-comet 13:42 (35), install 15:05
       (34), results 33:45 (86), tools 1:22:08 (247). **workflow
       ``142200579978`` failure after 2 min 34 s, before PIT**: the piece's
       install step could not resolve ``org.junit:junit-bom:pom:5.14.4``
       from Maven Central ("Could not find artifact ... (absent)") -- the
       same first artefact that drew Central's 429 in run 46345438261; no
       project input; the other 19 jobs of this run and the next resolved
       it. An outside service's failure, not the pipeline's; recorded for
       tier 1 as a risk of a ten-job required gate. Log
       ``_build/p16-orch/prp7/``
   * - ``phase16/pr-pipeline-red-2``
     - ``3d7d7a7`` plus trigger commit ``740fd29`` plus planted defect
       ``add6887`` (P16-16): four lines in
       ``cometgui-params-percolator``'s ``validation/FdrValues.checked``, a
       covered computation whose result decides nothing, so its mutants
       survive (``_build/p16u7d3/red.patch``), nothing else. Purpose: one
       planted surviving-mutant defect turns its piece red
       (``org.cometgui.params.percolator.validation`` below 80%)
     - https://github.com/mriffle/CometGUI/actions/runs/46518515613 --
       **red as planted**: piece params-percolator ``142200593155``
       **failure**, 3 min 30 s -- "BELOW org.cometgui.params.percolator.validation
       11/15 73.3%", four SURVIVED mutants named (``FdrValues.checked`` lines
       57-58, three MathMutator, one ConditionalsBoundaryMutator), "FATAL: 1
       mutation-gate check(s) failed in PIT piece
       cometgui-params-percolator"; its other three packages PASS at 100%.
       Every other job green: the gate job 54 min 4 s (the build, tests and
       JaCoCo do not see the plant), domain 4:43, provenance 7:04, process
       11:10, install 13:55, params-comet 16:56, results 35:51, tools
       1:36:39, **workflow 1:47:23** (timeout 172). Log
       ``_build/p16-orch/prr2/``
   * - ``phase16/pr-pipeline-8``
     - ``3d7d7a7`` plus trigger commit ``a8103b1`` (the push trigger naming
       this branch, nothing else), pushed by the twelfth orchestrator
       2026-11-30 23:30 UTC. Purpose: the full set green at the final
       timeouts in one run, after run 46518512248's workflow piece failed
       at Maven Central before PIT
     - https://github.com/mriffle/CometGUI/actions/runs/46536764436 --
       **two jobs red, neither on the planted kind**: the gate job
       ``142264636946`` failure after 3 min 23 s at ``maven-verify.sh``'s
       first resolution -- Maven Central answered ``org.junit:junit-bom:pom:5.14.4``
       with "status code: 429, reason phrase: Too Many Requests" (the third
       Central refusal of that same first artefact: runs 46345438261 and
       46518512248 before; run 46518512248's text read "Could not find");
       the workflow piece ``142264637279`` failure after 15 min 12 s in its
       install step, **two cometgui-workflow tests red on the runner**
       (1079 run, 2 failures): ``EngineLifecycleTest.theEnginesThreadsAreDaemonsAndEndWithTheRun:124``
       "cometgui-run-events-1 outlived its run ==> expected: <false> but
       was: <true>" (30.07 s) and
       ``PercolatorCancellationTest.cancelWhilePercolatorRuns:119`` "Multiple
       Failures (2 failures)" (0.047 s); stack traces not in the log. Both
       tests passed in every earlier runner execution of the module (gate
       jobs of runs 46357607355, 46494894019, 46518512248, 46518515613; the
       workflow piece of runs 46494894019 and 46518515613): **flaky on a
       4-core runner**, to be fixed at the cause. The other eight pieces
       green: domain 5:58, params-percolator 4:48, provenance 8:14, process
       14:35, install 15:08, params-comet 17:15, results 35:28, tools
       1:25:27. Logs ``_build/p16-orch/prp8/``
   * - ``phase16/pr-pipeline-9``
     - ``81a2a48`` (7d round 4: the 429/503 download retry, the two flaky
       tests fixed in the fixture, the piece's failed-test traces) plus
       trigger commit ``198b251`` (the push trigger naming this branch,
       nothing else), pushed by the thirteenth orchestrator 2026-12-01
       06:27 UTC. Purpose: the gate job and all nine PIT pieces green at
       the final timeouts in one run
     - https://github.com/mriffle/CometGUI/actions/runs/46590636892 --
       **all ten jobs success**: gate ``142447335172`` 44 min 21 s against
       90 (10,590 tests, 0 failures); params-percolator 5:06, domain 5:27,
       provenance 8:42, params-comet 14:21, install 15:21, process 17:30,
       results 43:07, workflow 1:27:50, tools 1:39:00, each within its
       timeout; 47 packages PASS, 0 ``BELOW``. Logs ``_build/p16-orch/prp9/``
   * - ``phase16/release-1``
     - ``92e6e12`` (unit 9: the release workflow on three runners) plus
       trigger commit ``7a9a5fe`` (a push trigger naming this branch in
       ``release.yml``, nothing else), pushed by the thirteenth
       orchestrator 2026-12-01 11:32 UTC. Purpose: the first release run
       on Linux, Windows and macOS
     - https://github.com/mriffle/CometGUI/actions/runs/46637435093 --
       **three jobs red**: macOS ``142607534362`` exit 70 at the package
       step as designed (jpackage refuses 0.1.0; steps 3-8 success);
       Linux ``142607533640`` the smoke red (S1 a system java on PATH;
       S9, S12-S14 "Error in glXCreateNewContext"); Windows
       ``142607534122`` red at the venv step (the ``.venv\bin``
       junction). Logs ``_build/p16-orch/rel1/``
   * - ``phase16/release-2``
     - ``7558cd5`` (unit 9 round 2: the version 1.0.0, the Linux smoke in
       the Debian 12 container with S15, the Windows junction, macOS made
       real) plus trigger commit ``393fa57`` (a push trigger naming this
       branch in ``release.yml``, nothing else), pushed by the fourteenth
       orchestrator 2026-12-01 18:58 UTC. Purpose: the release job on three
       runners at 1.0.0, each expected to end at the Tier B step (exit 70)
     - https://github.com/mriffle/CometGUI/actions/runs/46720987942 --
       **Linux** ``142906043585`` green to its expected end: steps 3-12
       success (package ``CometGUI-1.0.0-linux-x86_64.tar.gz``, checksums,
       the smoke S1-S15 PASSED in the Debian 12 container by its digest, S9
       "only the expected no-GLX lines", S15 the decoy JDK ignored;
       no-test-bridge PASSED), then Tier B exit 70 (unit 10's stub).
       **Windows** ``142906044150``: the junction made (``cmd /c mklink /J``,
       python and pip run through it), platform checks PASSED on NTFS (C:
       and D:, both moves replaced), ``sun.jnu.encoding`` Cp1252, the
       narrow argv **measured: ANSI code page 1252, "łódź" LOST** (RESIDUE
       line); docs, SBOM, MSI (WiX 3.14.1.8722), checksums success; the
       smoke red at its step 3 before any install: the converter's URL
       became ``C:/Program Files/Git/v2.8.1/...`` (Git Bash's argument
       conversion; a script defect). **macOS** ``142906044291``: platform
       checks, docs, SBOM, package (``CometGUI-1.0.0.dmg``) and checksums
       success; the smoke M0-M6, M8-M12, L5, L6, L8-L11 PASS (the window, the
       installed launcher and libjvm, the decoy JDK never ran, exit 0 on
       quit, nothing written outside the accented home), **M7 and L7 red**:
       ``sun.jnu.encoding=UTF-8`` and ``user.dir`` the accented path, but
       ``user.home='/Users/runner'``, not the accented ``HOME`` the smoke
       set. Logs ``_build/p16-orch/rel2/``
   * - ``phase16/release-3``
     - ``9ad5da6`` (unit 9 round 3: the Windows smoke's arguments
       unconverted, macOS M7a/L7a by ``CFFIXED_USER_HOME``, the Windows
       narrow command-line guard, the stale words) plus trigger commit
       ``d810234`` (a push trigger naming this branch in ``release.yml``,
       nothing else), pushed by the fourteenth orchestrator 2026-12-01
       21:56 UTC while the agent's gate queue ran (the tree untouched; a
       temporary index). Purpose: Windows' first MSI install, W0-W11/W6a
       and no-test-bridge; macOS M7/L7 and M7a/L7a and its first
       no-test-bridge; Linux unchanged
     - https://github.com/mriffle/CometGUI/actions/runs/46754435268 --
       **macOS** ``143026018981`` **green to its expected end**: package,
       checksums, the smoke M0-M12 and L5-L11 PASSED (M7 and L7:
       ``sun.jnu.encoding=UTF-8`` and the accented ``user.dir``; M7a and
       L7a: ``user.home`` the accented home, through
       ``CFFIXED_USER_HOME``, the password database's ``/Users/runner``
       printed beside it), no-test-bridge PASSED on the attached ``.dmg``,
       then Tier B exit 70. **Windows** ``143026019116``: the converter
       fetched by its pin (the run-2 repair holds); W0-W4, W8-W11 PASS
       (msiexec install and removal, the installed runtime,
       ``sun.jnu.encoding=Cp1252``); **W5, W6, W6a, W7 red**: CometGUI.exe
       ran (pid 7044) but showed only a window with an empty title,
       ``jvm.dll`` was never loaded, ``jcmd`` could not attach, and
       ``CloseMainWindow`` failed (killed after 60 s) -- the JVM never
       started; a new finding for round 4. **Linux** ``143026018812`` red
       at step 6, before anything of this round: ``manifest-verify`` COULD
       NOT VERIFY, 4 GitHub API requests answered HTTP 403 (the runner's
       shared address over the unauthenticated limit; the job holds no
       credential by design); the check refused to pass, correctly. Linux
       was green to Tier B at ``7558cd5`` in run 2. Logs
       ``_build/p16-orch/rel3/``
   * - ``phase16/release-4``
     - ``b73e0f2`` (unit 9 round 3's last commit: the Windows smoke reads
       the JVM in the process jpackage's launcher restarts itself as; the
       guard test's MS932 case asserted, not assumed) plus trigger commit
       ``a18a879`` (a push trigger naming this branch in ``release.yml``,
       nothing else), pushed by the fourteenth orchestrator 2026-12-02
       00:56 UTC. Purpose: prove the restart reading on Windows and complete
       Windows' first smoke and no-test-bridge; Linux and macOS again to
       Tier B
     - https://github.com/mriffle/CometGUI/actions/runs/46783062008 --
       **Windows** ``143125935904`` **green to its expected end**: W0-W11
       and W6a PASSED on ``CometGUI-1.0.0.msi`` (W5 a window titled
       CometGUI owned by pid 7796, which the started pid 4992 restarted
       itself as; W6a ``user.dir`` the accented launch directory, read by
       ``jcmd``; W7 the window closed and the started launcher exit 0;
       ``sun.jnu.encoding=Cp1252``), no-test-bridge PASSED on the
       ``msiexec /a`` image, then Tier B exit 70. **macOS**
       ``143125935993`` green to its expected end again (M0-M12, L5-L11,
       M7a, L7a; no-test-bridge PASSED). **Linux** ``143125935540`` red at
       step 6 again: ``manifest-verify`` COULD NOT VERIFY, the four
       repositories' release listings answered HTTP 403 (unauthenticated
       rate limit on the runner's address); nothing after it ran. Logs
       ``_build/p16-orch/rel4/``
   * - ``phase16/release-5``
     - ``d30dd7b`` plus trigger ``fd67b02`` (a push trigger naming this
       branch in ``release.yml``, nothing else), pushed by the fifteenth
       orchestrator 2026-12-02 02:36 UTC. Purpose: unit 9's Linux evidence
       and unit 9b on a runner; Windows and macOS again to Tier B
     - https://github.com/mriffle/CometGUI/actions/runs/46796310608 --
       **red by my error**: all three jobs red at step 7 (strict docs) on a
       too-short title underline in this work log; step 6 VERIFIED on all
       three. Not relied on for anything else. Logs
       ``_build/p16-orch/rel5/``
   * - ``phase16/release-6``
     - ``16ffc1b`` (unit 9's final code, ``b73e0f2``, plus unit 9b's
       ``5aced3f``..``e6d6f83`` and ``2340531``; nothing else but
       ``handoffs/``) plus trigger ``7ac26d9`` (the same one-line trigger),
       pushed by the fifteenth orchestrator 2026-12-02 02:40 UTC. Purpose:
       as run 5's
     - https://github.com/mriffle/CometGUI/actions/runs/46796853883 --
       **all three jobs green to their expected end**, step 13 Tier B exit
       70 (unit 10's stub). **Linux** ``143172980601``: manifest VERIFIED
       (not rate-limited), ``CometGUI-1.0.0-linux-x86_64.tar.gz`` sha256
       ``cf3b2a40...``, SBOM, SHA256SUMS; the smoke in the Debian 12
       container by digest, ``smoke-installed.sh: PASSED -- every check
       (S1-S15)``, S15 the decoy JDK on PATH and as ``JAVA_HOME`` ignored;
       no-test-bridge PASSED. **macOS** ``143172980137``: **unit 9b's wait
       fired on a runner** -- "rate limit: HTTP 403: GitHub's rate limit is
       spent (x-ratelimit-limit: 60, x-ratelimit-remaining: 0,
       x-ratelimit-used: 60, x-ratelimit-reset: 1796179546,
       x-ratelimit-resource: core) ... waiting 199 s, until
       2026-12-02T02:45:51Z by GitHub's clock (the response's Date
       header)", one wait, then "the wait is over; asking again" and
       "VERIFIED -- all 63 record(s) and member(s)"; ``CometGUI-1.0.0.dmg``;
       smoke M0-M12, L5-L11 PASSED; no-test-bridge PASSED. **Windows**
       ``143172980592``: manifest VERIFIED; ``CometGUI-1.0.0.msi``; smoke
       W0-W11, W6a PASSED; no-test-bridge PASSED. Logs
       ``_build/p16-orch/rel6/``
   * - ``phase16/release-7``
     - ``c0bd255`` (unit 10a's ``97a3185``..``1e0177c`` on top of run 6's
       commit; nothing else but ``handoffs/``) plus trigger ``d0fb627``
       (the same one-line trigger), pushed by the fifteenth orchestrator
       2026-12-02 05:47 UTC. Purpose stated before the push (*Current
       state*): 10a part B on Linux, part A's Windows measurement
     - https://github.com/mriffle/CometGUI/actions/runs/46819694076 --
       **every job at its expected end.** **Linux** ``143250041755``:
       through package, checksums, smoke and no-test-bridge, then
       "release-e2e.sh: PASSED -- canonical on
       CometGUI-1.0.0-linux-x86_64.tar.gz (SHA-256 c2e3fea2...): every test
       method ran and passed (181 s)" in the Debian 12 container by digest;
       "PASSED -- limelight: steps 26-27 of the canonical run ... (0 s)";
       "PASSED -- noxml ... (60 s)"; step 16 sign/notarise exit 70 by
       design. Step wall times 3 min 19 s, 0 s, 1 min 18 s. **Windows**
       ``143250041378``: check 5 measured (below); smoke W0-W11, W6a and
       no-test-bridge PASSED; step 13 "NOT RUN ON windows", exit 70.
       **macOS** ``143250041801``: smoke and no-test-bridge PASSED; step 13
       "NOT RUN ON macos", exit 70. **Check 5, verbatim in substance:**
       5a -- Comet 2026.02.2 and 2026.03.0, Percolator 3.07.1 and 3.06.5
       (and 3.09): ``RT_MANIFEST`` present, 381 bytes, ``activeCodePage``
       none; narrow ``fopen``/``_Fiopen``/``_configure_narrow_argv``. 5b --
       Comet 2026.03.0 and 2026.02.2, ``sun.jnu.encoding=Cp1252``: ASCII
       database path by ``comet.params`` SEARCHED (728 spectrum_query);
       "é" by ``comet.params`` FAILED, exit 1, "Error (2) - cannot read
       FASTA sequence database file ...fasta-\xC3\xA9\..."; "ł" by
       ``comet.params`` FAILED the same way; "é" by ``-D`` (2026.03.0)
       SEARCHED, 728, and the pepXML records the path "in Windows-1252"
       (byte E9 in a file that declares UTF-8); "ł" by ``-D`` NOT STARTED,
       refused by the guard. Logs ``_build/p16-orch/rel7/``
   * - ``phase16/release-8``
     - ``cbafcb0`` (unit 10a rounds 1-2 and unit 10b's ``f0aa254``..
       ``0b1bbb6``; nothing else but ``handoffs/``) plus trigger
       ``d34bdf6`` (the same one-line trigger), pushed by the sixteenth
       orchestrator 2026-12-02 21:49 UTC. Purpose stated before the push
       (*Current state*): unit 10b's condition 4 on Windows
     - https://github.com/mriffle/CometGUI/actions/runs/46978526937 --
       **every job at its expected end.** **Windows** ``143812750481``:
       ``release-platform-checks.sh: PASSED on windows``; 5a and 5b as run
       7 (both ASCII controls SEARCHED, 728); **5c, 8 PASS** on
       ``os.name=Windows Server 2025 sun.jnu.encoding=Cp1252`` (not
       forced): for Comet 2026.03.0 and 2026.02.2 the ASCII control
       PREPARED (a run recorded), and each of "é" (U+00E9) and "ł"
       (U+0142), in index modes none, peptide and fragment-ion, "refused
       before Comet started, with the guard's message ...; runs: 0 run
       directories; comet.params: 0 []; Comet outputs: 0 []"; the
       message on the runner: "database_name (Sequence database (FASTA))
       = D:\a\...\fasta-\u0142\k562-subset.fasta: the file's full path
       holds '\u0142' (U+0142), which is not a plain English letter,
       digit or punctuation mark. On Windows, Comet cannot open a file
       ... Move the file to a ..."; step 13 "NOT RUN ON windows", exit 70.
       **Linux** ``143812751063``: smoke S1-S15 PASSED; canonical PASSED
       (134 s), Limelight (0 s), no-XML (42 s) in the Debian 12 container
       on the exact archive; step 16 exit 70 by design. **macOS**
       ``143812751224``: smoke and no-test-bridge PASSED; step 13 "NOT RUN
       ON macos", exit 70. Logs ``_build/p16-orch/rel8/``
   * - ``phase16/release-9``
     - ``1af4395`` (unit 10c's ``ff29762``..``7ab03d4``; nothing else but
       ``handoffs/``) plus trigger ``5de7fb6``, pushed by the sixteenth
       orchestrator 2026-12-03 01:25 UTC. Purpose stated before the push:
       the first Windows and macOS Tier B runs, check 6 on Windows
     - https://github.com/mriffle/CometGUI/actions/runs/47011389807 --
       **red on two harness defects; Linux green.** **Windows**
       ``143929865368``: red at step 5, check 6 -- every one of the
       probe's seven cases OK on roots ``C:\|D:\`` ("cases|7"), but the
       script requires exactly 6: the grader's count is wrong, not the
       product; nothing after step 5 ran, so Windows Tier B did not run.
       **macOS** ``143929865011``: smoke and no-test-bridge PASSED; step 13
       canonical red in 10 s at method ``launch`` (24 reported, 1 failed,
       22 skipped after it): the ``assertAll`` "what the launched packaged
       JVM reports about itself", ``java.home`` reported under
       ``/private/var/folders/...``; which sub-assertion failed is cut off
       by the grader's 300-character message and the runner keeps no
       report (no artefact upload). **Linux** ``143929865336``: canonical,
       Limelight, no-XML PASSED in the container; step 16 exit 70. Logs
       ``_build/p16-orch/rel9/``
   * - ``phase16/release-10``
     - ``6b5426a`` (unit 10c round 2's ``72c055b``, ``265d54d``,
       ``7d649cd`` on run 9's commit; nothing else but ``handoffs/``) plus
       trigger ``2fcf8f1``, pushed by the sixteenth orchestrator 2026-12-03
       03:13 UTC. Purpose stated before the push: Windows into its first
       Tier B, macOS past ``launch``
     - https://github.com/mriffle/CometGUI/actions/runs/47026005631 --
       **red on all three, for three different reasons.** **Windows**
       ``143978966052``: check 6 PASSED (7 of 7 by name, roots
       ``C:\|D:\``); smoke and no-test-bridge PASSED; step 13 canonical
       red at ``launch`` after 191 s: "waited PT3M for the packaged
       application's bridge to write C:\Users\runneradmin\AppData\Local\Temp\junit-...\launch-1\bridge.port
       (or the process to end), observing 6835 times" -- the installed
       application never brought the test bridge up (cause unknown; the
       whole message, 228 characters, is in the log, so round 2's
       diagnostics work); 22 methods skipped after it. **macOS**
       ``143978966360``: red at step 5 in 41 s,
       ``release-platform-checks.sh: line 562: unexpected EOF while looking
       for matching`` (a backquote and a quote) -- round 2's check-6 grader does not parse in
       macOS's bash 3.2 (``bash -n`` is clean on this host's bash 5).
       **Linux** ``143978965870``: red at step 5, check 1's Maven: Maven
       Central answered 429 Too Many Requests for
       ``junit-bom-5.14.4.pom`` (the environment, not the change; the
       bounded download retry of ``.mvn/maven.config`` did not outlast
       it). Logs ``_build/p16-orch/rel10/``
   * - ``phase16/release-11``
     - ``9a65c72`` (unit 10c round 3's ``8cf35ab``..``36f86cc`` on run
       10's line; nothing else but ``handoffs/``) plus trigger, tip
       ``a80ce6f``, pushed by the seventeenth orchestrator 2026-12-03
       05:42 UTC. Purpose stated before the push: macOS parses the
       platform checks and gets past ``launch``; Windows' bridge comes up
       (port file without POSIX attributes); Linux unchanged
     - https://github.com/mriffle/CometGUI/actions/runs/47044604396 --
       **Linux** ``144041145840``: at its expected end -- platform checks,
       SBOM, package, checksums, smoke (S1-S15, in the container),
       no-test-bridge PASSED; canonical PASSED (127 s), Limelight PASSED,
       no-XML PASSED (39 s); step 16 sign/notarise exit 70. **macOS**
       ``144041145517``: "release-platform-checks.sh: PASSED on macos"
       (bash 3.2 fixed); SBOM, checksums, smoke (M0-M12, L5-L11),
       no-test-bridge PASSED; Tier B canonical on the .dmg: ``freshHome``
       and **``launch`` passed**; red at ``install``: "no Percolator record
       for macos/aarch64 claims XML_OUTPUT" (``ShippedManifest.
       newestXmlCapablePercolator`` looks only at aarch64 records; the
       manifest's XML-capable 3.07.1 for macOS is x86-64, which the
       specification runs under Rosetta 2 -- a harness expectation, not yet
       a product finding); 22 skipped. **Windows** ``144041146123``:
       platform checks PASSED (check 6 7 of 7); smoke, no-test-bridge
       PASSED; Tier B canonical on the .msi: the bridge came up (round 3's
       port-file fix confirmed, hypothesis 1); ``launch`` red on one
       sub-assertion of its assertAll: "PATH=C:\Windows\System32;C:\Windows;
       ...\install\CometGUI\app must end with the launcher's
       C:\Windows\System32;C:\Windows" -- jpackage's Windows launcher
       APPENDS its app directory, where round 1 assumed it prepends; 22
       skipped. Logs ``_build/p16-orch/rel11/``
   * - ``phase16/release-12``
     - ``591a1c2`` (unit 10c round 3b's ``9023d69``..``7619a83``; nothing
       else but ``handoffs/``) plus trigger, tip ``c617cb4``, pushed by the
       seventeenth orchestrator 2026-12-03 08:50 UTC; the LAST release run
       for 10c (``p16b-answers-1203``). Purpose stated before the push
     - https://github.com/mriffle/CometGUI/actions/runs/47070252643 --
       **Linux** ``144127523378``: at its expected end; canonical, Limelight
       and no-XML PASSED in the container; step 16 exit 70. **Windows**
       ``144127524112``: platform checks, smoke, no-test-bridge PASSED;
       Tier B canonical on the .msi: ``freshHome`` and **``launch``
       passed** (round 3b's PATH rule); ``install``: Comet 2026.03.0
       windows-x86-64 installed and probed, every claim observed
       (``PEPXML_OUTPUT``, ``PIN_OUTPUT``, ``COMPLETE_PARAMS_QUERY``,
       ``THERMO_RAW_WINDOWS``); **red at step 15**: Percolator 3.07.1
       windows-x86-64 downloaded, verified and probed, but the probe
       observed every claimed capability except ``XML_OUTPUT`` and
       ``XML_DECOY_OUTPUT`` ("every capability the manifest claims was
       observed by running the binary ... expected: <true> but was:
       <false>"); cause not established (the home holds "é"); 21 skipped.
       **macOS** ``144127524130``: platform checks, smoke, no-test-bridge
       PASSED; ``freshHome``, ``launch`` passed; Comet 2026.03.0
       macos-aarch64 NATIVE and Percolator 3.07.1 macos-x86-64
       **TRANSLATED_ROSETTA_2** installed and probed with ``XML_OUTPUT`` and
       ``XML_DECOY_OUTPUT`` observed (the runner has Rosetta 2); red at
       ``install``'s last wait (PT10M): the Run section still blocked on
       "Percolator 3.09, the default Percolator for the enabled downstream
       stages, is not installed" -- on macOS and Windows the manifest has a
       managed 3.09 (no XML), the product's default before Limelight is
       enabled; the harness expected the two installs to be enough, true
       only on Linux (no managed 3.09); 21 skipped (the job's own
       count; corrected from 22 by round 3c's agent). Logs
       ``_build/p16-orch/rel12/``

   * - ``phase16/release-13``
     - ``0af8369`` (units 10d ``283f2be``..``d4f44b2`` and 10e round 1
       ``42260ef``; nothing else but ``handoffs/``) plus trigger, tip
       ``ab31587``, pushed by the eighteenth orchestrator 2026-12-03
       17:04 UTC; the first of the two runs ``p16b-answers-1203b`` allows
       for 10d and 10e. Purpose stated before the push
     - https://github.com/mriffle/CometGUI/actions/runs/47158208267 --
       **Linux** ``144438011895``: at its expected end (step 16 exit 70).
       **Windows** ``144438012569``: check 7 (DIAGNOSTIC, ungraded):
       Percolator 3.07.1 (sha256 ``b9d9bbe8...``, "Build Date Jun 20
       2024") through the product's probe -- ASCII placement both XML
       capabilities observed; executable under "protéomique run" and
       workspace under "ws-é": documents written (48,259 / 100,055
       bytes, exit 0) and rejected, "Invalid byte 2 of 3-byte UTF-8
       sequence", byte ``E9`` in ``<command_line>``; Tier B red at its
       step 15 as in run 12. **macOS** ``144438012553``: the product's
       Rosetta 2 check answered PRESENT on the Tool Manager row (graded);
       3.07.1 under Rosetta 2 installed and probed, XML observed; red at
       the "two installs" wait (named remainder); 21 skipped. Logs
       ``_build/p16-orch/rel13/``
   * - ``phase16/release-14``
     - ``b86bd52`` (unit 10e round 2 ``ac59790``..``16a9acb``; nothing else
       but ``handoffs/``) plus trigger, tip ``e4a0ca1``, pushed by the
       nineteenth orchestrator 2026-12-04 00:59 UTC (run created 01:13,
       during a GitHub Actions incident); the last run
       ``p16b-owner-1203`` allows for 10d and 10e. Purpose stated before
       the push
     - https://github.com/mriffle/CometGUI/actions/runs/47241354719 --
       **Windows** ``144733291470``: check 7 REPAIRED (code page
       ``Cp1252``) for the four accented documents, the probe observing
       both XML capabilities from every placement; Tier B ``#install``
       past step 15 (3.07.1 ``XML_OUTPUT`` observed by execution from
       "protéomique run"), red at the "two installs" wait (named
       remainder); check 8: Comet 2026.03.0's pepXML from an accented
       run folder holds ``E9`` in ``summary_xml`` and
       ``search_summary/@base_name`` (and ``msms_run_summary/@base_name``
       with accented spectra) and ``CometPepXmlValidator`` REFUSES it --
       escalated. **Linux** ``144733290816``: Tier B 26 graded green; at
       its expected end (step 16 exit 70). **macOS** ``144733291829``:
       Tier B red at ``#launch`` ("a click on #nav-tool-manager did not
       select it"; run 13 passed it). Logs ``_build/p16-orch/rel14/``
   * - ``phase16/release-15``
     - ``cb3c395`` (unit 10f round 1 ``ae96393``..``45b3d6b``; nothing else
       but ``handoffs/``) plus trigger, tip ``21cc493``, pushed by the
       twentieth orchestrator 2026-12-04 ~04:46 UTC; the only run
       ``p16b-owner-1204`` allows for 10f. Purpose stated before the push
     - https://github.com/mriffle/CometGUI/actions/runs/47269064170 --
       **Windows** ``144826876996``: check 5d 4 of 4 (an "é" project
       folder, spectrum folder and spectrum name each refused before
       Comet, 0 runs / ``comet.params`` / outputs; ASCII prepared); check
       9 2 of 2 (a FASTA folder holding ``&`` refused); 5c 8 of 8; checks
       7 and 8 as run 14; Tier B red at the "two installs" wait (named
       remainder). **Linux** ``144826877100``: check 9 2 of 2; Tier B 26
       graded green; at its expected end (step 16 exit 70). **macOS**
       ``144826876779``: check 9 2 of 2; smoke PASSED; Tier B red at
       ``#launch`` again ("a click on #nav-tool-manager did not select
       it") -- recurs, unit 16. Logs ``_build/p16-orch/rel15/``
   * - ``phase16/release-16``
     - ``ef1e2aa`` (unit 10h round 1 ``b67abaa``..``402d568``; nothing else
       but ``handoffs/``) plus trigger, tip ``88a4f05``, pushed by the
       twenty-third orchestrator 2026-12-04 ~20:12 UTC; the one run
       ``p16b-owner-1204d`` allows for 10h. Purpose stated before the push
     - https://github.com/mriffle/CometGUI/actions/runs/47416184340 --
       **Windows** ``145332393122``: check 10 3 of 3 (a real search
       through ``CometWorkflow`` completed 8 of 8 stages from a runs
       folder under "protéomique run" and with an "é" spectra folder,
       REPAIRED, ``Cp1252`` read at run time, digests equal to
       ``files[]``; ASCII control no original); check 5d 6 of 6; "PASSED
       on windows"; Tier B red at the "two installs" wait (named
       remainder), the runs-folder refusal gone from its readiness text.
       **Linux** ``145332393574``: check 10 "not run on linux" with its
       reason; Tier B 26 graded green, Limelight 2, no-XML 17; step 16
       exit 70 as before. **macOS** ``145332393608``: platform checks and
       smoke PASSED; **Tier B passed ``#launch``** this time and stopped
       at the "two installs" wait (named remainder). Logs
       ``_build/p16-orch/rel16/``
   * - ``phase16/release-17``
     - ``9945d0bc`` (units 16j to 16m and the orchestrator's records;
       nothing else) plus trigger commit, tip ``706c03f4``, pushed by the
       twenty-sixth orchestrator 2026-12-06 23:50 UTC; the exit-gate
       release run (P16-49). Purpose stated before the push
     - https://github.com/mriffle/CometGUI/actions/runs/47718563739 --
       **every job at its expected end, first time** (read from each
       job's log, 2026-12-07 ~00:10 UTC). **Linux** ``146300547860``:
       steps 1-19 success; platform checks "PASSED on linux" (check 11
       "not run on linux" with its reason); checksums verified (4
       files); ``retention-days: 7``, "Artifact
       cometgui-release-ubuntu-latest has been successfully uploaded"
       (ID 16016523466); ``dependency-scan: canary control OK`` and
       "PASSED -- 20 coordinate(s) scanned against OSV"; smoke S1-S15,
       no-test-bridge, ``release-notices: PASSED`` (LICENSE and
       THIRD-PARTY-NOTICES.txt, 5 of 5 entries); MSI listing "not run on
       linux"; Tier B canonical, Limelight and no-XML PASSED (45
       "passed", 0 RED); step 20 sign/notarise exit 70 (by design).
       **Windows** ``146300547628``: steps 1-16 success; **check 11
       PASSED on NTFS for the first time** -- "before original|DOS
       read-only yes; POSIX view absent", "bare-delete|REFUSED:
       java.nio.file.AccessDeniedException", "reuse|REFUSED; run again:
       run-comet ...", "rerun|SUCCEEDED; 7 succeeded, 1 reused, 0
       otherwise of 8", "rerun-step|attempt 2, succeeded", "after
       original|DOS read-only yes ...; replaced yes", "[PASS] 11
       rerun-home-e-acute", "check 11 took 10 s"; "PASSED on windows";
       checks 5a-5d, 10 as before; notices PASSED on the ``.msi`` (260
       files, 1711 JAR entries); **the MSI listing ran for the first
       time**: "LISTED -- 9 Binary row(s) and 260 File row(s)" (Binary:
       JpCaDll, WixCA, WixUIWixca and six WixUI bitmaps/icons -- WiX's
       own parts, the evidence for the owner's WiX/MS-RL question);
       artefact uploaded (ID 16016517719); OSV PASSED; Tier B
       ``freshHome`` and ``launch`` passed, red at ``install``'s "two
       installs" wait (unit 10c's named remainder). **macOS**
       ``146300547833``: steps 1-16 success; platform checks PASSED;
       notices PASSED on the ``.dmg`` (223 files); artefact uploaded (ID
       16016571859); OSV PASSED; **Tier B ``launch`` passed** with 16k's
       ordered click, red at the same "two installs" wait. **Artefacts,
       checked by me:** listed (3), each ``expires_at`` 7 days after
       creation (2026-12-13 ~23:53-23:57 UTC); downloaded, unpacked, and
       every file of each ``SHA256SUMS`` verified with ``sha256sum -c``
       (``.tar.gz``, ``.msi``, ``.dmg``, both SBOMs: all OK); the Linux
       tarball lists ``lib/app/LICENSE`` and
       ``lib/app/THIRD-PARTY-NOTICES.txt``. Logs
       ``_build/p16-orch/rel17/``; downloads
       verified in ``scratch/p16/orch/rel17-art/`` and then deleted
       (never committed)
   * - ``phase16/pr-pipeline-10``
     - ``9945d0bc`` plus trigger commit (``pull-request.yml``), tip
       ``059b71fa``, pushed by the twenty-sixth orchestrator 2026-12-06
       23:50 UTC; the exit-gate pull-request run (P16-49). Purpose stated
       before the push
     - https://github.com/mriffle/CometGUI/actions/runs/47718564357 --
       **all ten jobs success** (read from each job's log, 2026-12-07
       ~02:10 UTC): gate ``146300549353`` 54 min (12 modules, 10,923
       tests, 0 failures, 91 opt-in skipped in the app; ``sbom-verify``,
       ``dependency-scan`` and ``check-workflows`` PASSED;
       ``flakiness-check`` "0 entries ... no release-critical test
       quarantined"); the nine PIT pieces success, 47 packages graded, 0
       below 80%, every target package mutated; tools the longest, 2 h
       15 min (timeout 247). Logs ``_build/p16-orch/prp10/``
   * - ``phase16/windows-raw-1``, ``-2``, ``-red-1`` (nightly)
     - ``586843e`` (unit 11 round 1) and ``434e514`` (round 2, the
       goldens) plus a three-line ``push`` trigger in ``nightly.yml``;
       ``-red-1`` adds the planted ``theoretical_fragment_ions = 0``;
       pushed by the twentieth orchestrator 2026-12-04; purposes stated
       before each push. Only the Windows job read
     - https://github.com/mriffle/CometGUI/actions/runs/47290809388
       (measuring: RED for want of goldens only; repeats equal),
       https://github.com/mriffle/CometGUI/actions/runs/47292791191
       (**GREEN**: both Comets equal to their reviewed goldens),
       https://github.com/mriffle/CometGUI/actions/runs/47292794543
       (planted defect: RED, 32 golden mismatches). Logs
       ``_build/p16-orch/wraw1/``, ``wraw2/``, ``wrawred1/``

Rejections and rework
=====================

Units sent back, why, and what changed.

**Unit 2, sent back once (2026-11-12).** Two defects found at sign-off.

#. ``check-fixture.sh --require-committed`` **could not go red on an altered
   committed file.** It compared the candidate with whatever bytes the
   checkout held, so a working-tree FASTA with a record removed, given as the
   candidate, was reported as "the committed fixture FASTA" and passed GREEN
   with exit 0. On a runner that is the case the flag exists for. Fixed in
   ``13f7b07``: the reference is the digest the committed accession list pins
   (``subset-sha256``), read by ``fixture_fasta.py``'s own reader; a checkout
   whose file differs from its pin, or a candidate that differs from it, is
   REFUSED with exit 3 before anything is searched; eight self-test cases over
   injured copies. Seen red by me, as recorded above.
#. ``check-fixture.sh --help`` described the self-test by the phase
   document's prediction (red on the decoy count and on training) and not by
   what it requires (red on ``psms-above-1pct``). Corrected in ``13f7b07``.

**Unit 3, a defect found after acceptance (2026-11-13).** Unit 3's item C
gave the Results run chooser a cell factory, and the end-to-end driver
refuses to say what a combo box shows once it has one, so
``TierACanonicalScenarioTest#relaunch`` failed and the ``e2e`` control was
red from ``5973c9e``. **I accepted unit 3 without running** ``e2e``: I chose
the controls by searching the harness scripts for the changed files' names,
and ``verify-e2e-gates.sh`` names none of them -- it drives the section
through the scenario classes, which are opt-in and so not in the reactor
``verify`` either. Unit 4's first agent found it. Repaired in unit 4's
second round (``ba86345``) at its cause: the chooser needs no cell factory.
``e2e`` is 50 of 50 again in my run at ``a502515``. **From here on a unit
that changes anything under** ``cometgui-ui`` **or the application's
sections is signed off with** ``e2e`` **and every section harness, whatever
the scripts name.**

**Unit 4, sent back once (2026-11-13)** -- to a fresh agent, the first
having run short of context with item H half done. The second round also
carried the ``e2e`` repair above. Nothing of the first round was rejected.

Deferred
========

Anything explicitly not done in this phase, with the reason and where it goes.

Nothing is deferred out of the phase so far. (At the pause, units 3 to 16
had not started; the owner resumed the phase the same day.)

Blockers escalated
==================

What was escalated to the main orchestrator, when, and the outcome.

**Escalated by the twenty-sixth orchestrator, 2026-12-07 (none blocked a
unit or the exit-gate runs; each is tier 1's to rule on or place).**

#. **``unmet`` accepted against a phase IN PROGRESS** (unit 16l): needed
   to write ruling 2's "unmet with what is missing" for phase 16's
   entries; still refused against NOT STARTED; unmet never counts as
   met. I accepted it; revert is one line in ``checks.py`` if tier 1
   reads it as a loosening.
#. **A 429 or 503 answered for ever with a Retry-After within 600 s is
   retried with no cap on the count** (Sphinx's ``limit_rate``); only the
   job's timeout ends it. Predates 16l.
#. **A checked anchor on a page Sphinx cannot decode is "ignored" and
   passes** the link check (unit 16l; recorded in ``testing.rst``).
#. **Two pages say** ``makeReadOnly``'s **DOS branch has never run**
   (``docs/reference/project_format.rst`` about line 217;
   ``docs/developer/workflow_engine.rst`` about line 1256). Release run
   17's check 11 has now observed it on NTFS; the sentences are false and
   want one small documentation unit.
#. **The e2e harness's control P** does not require the check-5d and
   check-10 self-test lines, and ``verify-all-gates.sh``'s e2e
   description names only check 6's (unit 16m).
#. **Codes and ids still shown** after ruling 5 (unit 16j): the
   Percolator resolver's reasons ("lacks XML_OUTPUT ...", graded by the
   percolator gate's control 4) and its Limelight status line;
   Provenance's invocation ids (``comet-01``), commands and payloads as
   recorded; the two Tool Manager domain sentences.
#. **Unit 16k's agent wrote its report before its last commit**
   (comment-only); recorded under *Unit 16k*; later briefs said
   "REPORT.txt LAST" and 16l and 16m kept to it.

**Escalated by the twenty-fifth orchestrator, 2026-12-05 (kept current;
none blocks a unit).**

#. **The macOS ``#launch`` red (unit 16d, Part B): undecided, a wait
   proposed.** From release runs 11-16 the cause cannot be told: always
   the scenario's first click, red in 14 and 15 only, the same runner
   image on both sides of each change, nothing in the tree between them.
   Leading hypothesis (the agent's, from the code): a harness defect --
   on macOS the robot's click goes through the window server, so nothing
   orders it before the selection is read. 16d added evidence only (the
   click step's failure message now reports focus, bounds, pointer and
   the presses the scene received). **Proposal, not adopted:** if that
   evidence shows a late click, ``clickOn`` waits, bounded, until the
   scene has received the release its robot posted. It is a wait, so
   it is tier 1's ruling; I have not briefed it.
#. **The release artefacts are visible to anyone signed in to GitHub**
   (unit 16e). The repository is public (``visibility public``, read
   through the API), so the artefacts 16e's upload keeps -- the three
   packages, ``SHA256SUMS``, the SBOM -- can be downloaded from a run's
   page for the retention period (GitHub's default 90 days) before the
   owner's release-time acts (``D-001``, the licence audit's sign-off,
   the WiX question). Tier 1's ruling ordered the upload; I proceed on it.
   Unit 16f puts ``LICENSE`` and the notices into every package before
   the exit-gate release run. If tier 1 wants a shorter
   ``retention-days`` or the upload only on that run, it is one line.
#. **A ``planned`` entry against a PARTIAL phase is still accepted**
   (unit 16g): the map's check fires only on PASSED, which is how the
   eight sat as planned. Tightening it to "PASSED or PARTIAL" (the test
   ``unmet`` now uses) would turn the eleven phase-16 ``planned`` entries
   red the moment ``STATUS.rst`` records phase 16 as PARTIAL or PASSED --
   right, but it changes the exit gate's own steps, so it is tier 1's.
#. **Two product observations from unit 16h**, not changed:
   ``SectionId.RUN``'s description (the specification's words, shown
   under the Run heading) lists inputs, tool versions and a parameter
   summary the Run section does not show; and a missing database is an
   error in the editor's summary while Run's parameter half says "The
   parameters do not block a run." (the engine half refuses the run;
   Save still allowed) -- listing it under the parameters would make Save
   refuse a fresh set, a product decision.
#. **A 503 is never red in the link check** (unit 16g): Sphinx reports it
   "ignored" whatever its Retry-After, and the wrapper grades only broken
   and timed-out rows. A policy question, not changed.
#. **The DOS branch of** ``PercolatorSteps.clearReadOnly`` **has never
   run** (unit 16d), like ``makeReadOnly``'s; every test of the retry
   fix runs on Linux with a stand-in for Windows' refusal. A Windows
   release run exercises a retry only if a check forces one; none does.

**Escalated by the twenty-fourth orchestrator, 2026-12-05 ~10:10, at its
stop for context. None blocks units 16d, 16e or the exit-gate
preparation; each bears on a grade at the exit gate.**

#. **The traceability map has no "unmet" kind** (unit 16c). Eight
   criteria with unmet halves keep "planned" entries against finished
   phases, each note stating what is unmet: ``AC-TST-01``, ``-03``,
   ``-05``, ``-10``, ``AC-RES-10``, ``AC-INS-02``, ``-07``, ``-09``.
   Options: (A) add an "unmet" evidence kind to ``scripts/traceability``
   (the report counts it apart from tested and human sign-off, so gate
   item 2 reads plainly as not met for those eight); (B) leave them
   "planned" and grade gate item 2 PARTIAL with the eight named.
   **Recommendation: A**, as a small unit before the exit-gate release
   run, so the report says "unmet" rather than "planned" for finished
   phases. No agent invented a kind.
#. **AC-INS-01 re-homed to hosted-runner smoke checks** (unit 16c) -- a
   judgement: tier 1 may prefer it recorded unmet (a hosted runner is not
   a clean user machine; the notes say so).
#. **The packages carry no licence notices** (unit 14b): no
   ``LICENSE``, no AtlantaFX MIT notice, no notice for Comet's ``-q``
   text; nothing in ``packaging/`` provides for one. GPL-3.0 section 4
   asks for the licence to go with the program. Owner's decision (the
   audit's *What the owner must do*, item 3); a fix would be a packaging
   change with a release run to prove it.
#. **The agent review's seven UX defects** (unit 15, AR-01 .. AR-07),
   beyond the residue list; their triage is the owner's (gate item 6).
   AR-04 (a false sentence shown to users) and AR-06 ("No problems."
   beside "Not found") are the two I would ask about first.
#. **Sphinx honours Retry-After with no cap** (unit 16a): a host always
   sending one would hold the link check to the job's timeout. Not
   today's failure.
#. **Two unit agents hung** on a command that never started (16a round
   1, 16b round 1) and woke ~05:50, when both stopped on my queued
   messages; 16b round 1's command then ran once (a no-op swap of a
   committed file, two Maven test runs), which round 2 accounted for.
   Both commands held ``rm`` on a variable, glob or ``$(...)`` path; every
   brief since warns against it. ``TaskStop`` could not stop them (owned
   by the agents themselves).

**Escalated by the twenty-second orchestrator, 2026-12-04 ~15:50: on
Windows, an account name with a non-English letter stops every search,
because the project folder cannot be chosen -- a choice of product
behaviour (owner or tier 1).**

*Plainly:* CometGUI keeps its one project inside the user's application
data folder -- on Windows ``C:\Users\<account>\AppData\Roaming\CometGUI\projects\default``
-- and has no setting to put it anywhere else. Unit 10f, by the owner's
answer of 2026-12-04 ("refuse clearly ... The user can avoid it"),
refuses a search on Windows when the project's runs folder has a
non-English letter in its path. So a scientist whose Windows account is
named, say, "José" cannot run any search at all in this release, and the
message tells them to move the project, which CometGUI gives no way to
do. The owner's premise -- that the user can avoid it by choosing another
folder -- holds for the spectrum files and the FASTA, but not for the
project folder. (The same holds on every platform for a home folder whose
name holds "&" or "<": every search with Comet 2026.02.2, and every
Limelight run with 2026.03.0, is refused -- much rarer.)

*Evidence, checked by me:* ``ProjectSession`` (cometgui-app) -- "offers no
way to choose one: by default it is ``projects/default`` under the
application data directory"; ``RunWiring.Setup.forThisApplication`` passes
``ProjectSession.defaultDirectory(applicationData)``;
``PlatformFileSystemAccess``: Windows ``%APPDATA%\CometGUI`` (``APPDATA``
honoured only when absolute), else ``HOME\AppData\Roaming\CometGUI``.
The unit 12 agent found it while documenting; ``known_limitations.rst``
(``known-limitations-windows-results-folder``) now says it plainly. The
fifteenth orchestrator's note that "the project and spectra folders are
the user's choice" was wrong about the project folder. Release run 15's
check 5d tested the refusal with the project folder set by the test
harness, not by a user.

*Options:*

* **A. Keep refusing, for this release, and say it properly.** Fix the
  refusal's words for the runs folder so they no longer ask the user to
  move the project, and tell them what does work (a Windows account whose
  name has only plain English letters). Smallest change; leaves those
  Windows users unable to search.
* **B. Repair Comet's results file on Windows, as 10e does for
  Percolator's.** Comet writes the folder's path into its pepXML in the
  Windows code page while the file says UTF-8; CometGUI would rewrite
  only those path attributes in a copy (``summary_xml``, the two
  ``base_name`` attributes, measured in release run 14), keep Comet's
  original beside it, and record it in provenance; the refusal of the
  runs folder would then be lifted (spectra and FASTA refusals kept, or
  lifted too if the same repair covers them -- to be measured). A unit of
  product work, its tests, and one release run on Windows.
* **C. Let the user choose where the project lives** (a project-folder
  setting). New feature; the brief's *Not yours* excludes new features
  beyond the residue list, so only the owner can add it.
* (Possible without code, untested: CometGUI honours an absolute
  ``APPDATA``, so starting it from a command prompt with ``APPDATA`` set
  to a plain folder would move its data. Not offered to users unless
  shown on a runner.)

*My recommendation:* **B**, with A's corrected words for any refusal
that remains -- the machinery and the owner's precedent (10e) exist, and
it makes the product usable for those scientists; A if the owner wants
nothing more in this release. Not a guess at the answer: I have
proceeded on neither.

*State when I stopped:* unit 12 accepted; units 13 to 16 drafted (briefs
in ``scratch/p16/orch/briefs/u13.txt``, ``u14a.txt``, ``u14b.txt``,
``u15.txt``, ``u16a.txt`` .. ``u16d.txt``), none dispatched. Units 13,
14a, 14b and 15 do not depend on the answer; 16d's Part C (Windows Tier
B's project folder) and the known-limitations entry do.

**Escalated by the nineteenth orchestrator, 2026-12-04 ~02:50: Comet's
pepXML from an accented folder on Windows (``p16b-owner-1203``,
condition 8: "If it does, stop and bring it to tier 1 with the
evidence") -- a choice of product behaviour.**

*Plainly:* on Windows, if the folder where a CometGUI project keeps its
runs has an accented letter anywhere in its path -- "é", "ü", "ø" --
every search fails. Comet copies that folder's path into its result file
(the pepXML) in the old Windows code page while declaring the file UTF-8,
the same fault Percolator has, and CometGUI (rightly) refuses to read a
file that is not what it says it is. The search stops at
``validate-comet-outputs``, right after Comet, with an error; nothing
wrong is ever shown. The same happens when the spectra's folder is
accented. Unlike Percolator's case, the user **can** avoid it: the
project and spectra folders are the user's choice (the tools' folder in
``%APPDATA%`` is not involved -- Comet does not write its own path).
Who meets it: a Windows user whose account name is accented and who
keeps data in their profile (Desktop, Documents, Downloads), or anyone
with an accented folder name. On Linux and macOS the file is correct.

*Evidence:* release run 14 (47241354719), Windows job ``144733291470``,
check 8 (DIAGNOSTIC; log ``_build/p16-orch/rel14/``): Comet 2026.03.0,
run as the product runs it. ASCII run folder: strict UTF-8, the
product's ``CometPepXmlValidator`` accepted 728 queries. Run folder
"prot\xE9omique run": byte ``E9`` at ``msms_pipeline_analysis/@summary_xml``
and ``search_summary/@base_name``; "NOT strict UTF-8"; "REFUSED by
CometPepXmlValidator ... Invalid byte 2 of 3-byte UTF-8 sequence"; the
JDK parser refused it too. Spectra also under the accented folder: a
third at ``msms_run_summary/@base_name``, refused. Source: Comet
v2026.03.0 ``CometWritePepXML.cpp`` 81-127, 148, 150, 190, 198 (paths
from ``_fullpath``, the narrow C runtime); ``resolve_fullpaths``
defaults on (``Params.h`` 379) and the product never sets it. Unit 10b
already refuses accented letters in Comet's five file parameters; the
run folder and the spectra folder are not among them. The Limelight
converter also reads this pepXML.

*Options:*

* **A -- refuse early and plainly (as the owner chose for Comet's file
  parameters on 2026-12-02).** On Windows, before a run starts, CometGUI
  checks the run folder and each spectrum file's folder and, if any
  holds a letter outside plain ASCII, says plainly that Comet on Windows
  cannot write its results for such a folder and names the folder, with
  the workaround (keep the project and spectra in a folder such as
  ``C:\CometData``). Small; changes no output; the known limitation is
  documented by unit 12.
* **B -- repair Comet's file too**, as Percolator's: re-encode the three
  path attributes from the code page, keep Comet's original beside the
  copy, record both; every reader of the pepXML (the product, the
  converter) on the copy. More code than Percolator's case (three
  attributes, the search's own validation step, reruns and the reuse
  rules) and a runner run, and none is left for 10d/10e.
* **C -- ask Comet for relative paths** (``resolve_fullpaths = 0``) so
  the run folder is not written; the spectrum's path would still be
  written as given. Changes Comet's output on every platform, so the
  goldens and pinned digests move; the converter's handling of relative
  names would need proof.

*My recommendation:* **A for this release**, consistent with the owner's
2026-12-02 answer for Comet's paths, because the user can always choose
a plain folder; B or C considered for a later release. This is the
owner's or tier 1's to choose, not mine. Until answered I have stopped:
unit 11 does not depend on it and is ready (P16-32).

**Escalated by the eighteenth orchestrator, 2026-12-03 ~17:40: unit 10e's
cause, confirmed on a Windows runner -- a choice of product behaviour
(the brief, ``p16b-answers-1203b``, finding 2; P16-34's round-2 stop).**

*Plainly:* on Windows, Percolator 3.07.1 **does** write its XML output
(the earlier record holds). But it copies its own command line into the
XML file, and Windows hands it that line in the old "ANSI" code page, not
in UTF-8. So whenever any path Percolator is given holds an accented
letter -- "é", "ü", "ø" -- the XML file it writes is broken: it says it is
UTF-8 and is not, and CometGUI (rightly) cannot read it. CometGUI then
reports that this Percolator "cannot write XML", and Limelight is
unavailable. Nothing is computed wrongly; the run's tables are fine; only
the XML (and so Limelight) is lost.

*Who meets it:* CometGUI keeps its managed tools in ``%APPDATA%\CometGUI``,
which is inside the user's Windows profile folder. **A Windows user whose
account name holds an accented letter (e.g. "José", "Müller") meets it on
every run**, wherever their data is: Percolator's own path is in the line.
Others meet it when their run folder holds one. On Linux and macOS paths
are UTF-8 and the file is correct.

*Evidence:* release run 13 (47158208267), Windows job 144438012569, check
7 (DIAGNOSTIC, ungraded; log ``_build/p16-orch/rel13/``): the same binary
(sha256 ``b9d9bbe8...``, "Percolator version 3.07.1, Build Date Jun 20
2024") through the product's own probe -- all-ASCII paths: ``XML_OUTPUT``
and ``XML_DECOY_OUTPUT`` observed; executable under "protéomique run":
both documents written (48,259 and 100,055 bytes, exit 0) and rejected,
"Invalid byte 2 of 3-byte UTF-8 sequence" at line 10, the byte ``E9`` in
``<command_line>...\prot\xE9omique run\...percolator.exe -X ...``;
workspace under "ws-é": the same, ``E9`` at ``ws-\xE9``. Upstream source
at ``rel-3-07-01``: ``Caller.cpp`` 98-105 builds the line from ``argv``;
``XMLInterface.cpp`` 424/440 writes it raw under ``encoding="UTF-8"``.
Reproduced on this host with Linux 3.07.1 by giving ``argv[0]`` the byte
0xE9. Release run 12's Tier B red at step 15 is this, from its home
"protéomique run". It is the same mechanism as Comet's pepXML path bytes
(release run 7) and the ``comet.params`` route the owner ruled on
2026-12-02 (``p16b-owner-1202b``: option A, refuse clearly, for this
release).

*Options:*

* **A -- refuse early and plainly (consistent with the owner's 2026-12-02
  answer).** On Windows, before the Percolator stage and at tool readiness,
  CometGUI checks the paths Percolator's command line will carry (its
  executable, the PIN file, the outputs; the probe's workspace) and, if
  any holds a non-ASCII letter, says plainly that Percolator on Windows
  cannot write its XML for such a path and which folder is the cause,
  instead of "cannot write XML". Runs without Limelight still work (the
  tables are correct). Limitation: a user whose **account name** is
  accented cannot use Limelight on Windows in this release (the tool
  folder is in the profile and cannot be moved today). Documented in unit
  12 as a known limitation. Small, no output file changes.
* **B -- repair the file.** On Windows, after Percolator writes its XML,
  CometGUI re-encodes the command-line bytes from the code page to UTF-8
  (keeping the original byte-for-byte in the run as provenance); the probe
  applies the same rule. Limelight works for everyone. Changes a tool's
  output file before the converter reads it; needs tests, provenance
  words, and a runner run.
* **C -- give Percolator only plain paths.** Run it with relative paths
  from its working folder and the executable reached by a plain path (a
  short 8.3 name or a copy outside the profile). Not guaranteed on every
  Windows volume (8.3 names can be disabled); the most engineering.

*My recommendation:* **A for this release**, as the owner chose for
Comet's paths on 2026-12-02, with B considered for a later release. It
leaves Limelight unavailable on Windows for users with an accented
account name, which the owner may judge too costly -- that trade-off is
the owner's or tier 1's, not mine. Until answered, 10e round 2 does not
start, and I have stopped as tier 1 instructs; unit 11 does not depend
on the answer and is ready to dispatch (P16-32).

**Escalated by the fifteenth orchestrator, 2026-12-02 ~06:05: the
``comet.params`` route on Windows -- a choice of product behaviour (tier
1's ruling, ``p16b-owner-1202``: "bring it to tier 1 with the evidence
and a recommendation; do not choose alone").**

*Plainly:* on Windows, if the folder holding the user's FASTA file has any
accented or non-English letter in its name -- even "é" -- Comet cannot open
the FASTA and the search fails at once with Comet's own message "cannot
read FASTA sequence database file". Nothing is searched wrongly; the run
fails loudly. Measured on a Windows runner (release run 7, 46819694076;
*Runner runs relied on*): none of the five Windows tool binaries opts
into UTF-8; ``comet.params`` is written as UTF-8 and Comet reads it in
the Windows code page. Giving the database on the command line (``-D``)
instead makes "é" work, but then Comet writes the path into its pepXML
in Windows-1252 bytes inside a file declared UTF-8 (unmeasured what the
product's pepXML reader, the Limelight converter and PDV do with that);
"ł" stays refused by unit 9's guard either way. The same file route
carries ``peff_obo``, ``compoundmods_file`` and ``spectral_library_name``,
which have no command-line form.

Options:

* **A (recommended): leave the delivery as it is; refuse early and
  plainly.** On Windows, CometGUI refuses before starting Comet a
  non-ASCII character in any of the four path parameters, with a message
  naming the file and the letters and saying to move it (the guard's
  shape). Today's outcome (the run fails) stays, but the user is told why
  by CometGUI instead of by Comet's "Error (2)". No golden, ``R-CMT-04``
  delivery, provenance or ``comet.params`` byte changes. Documented for
  users in unit 12 beside the code-page limitation. I can do this in unit
  10b on my own authority, but put it here so tier 1 sees the whole
  choice.
* **B: on Windows always give the database with** ``-D``. "é" (and any
  code-page letter) works for the FASTA; every Windows run records
  ``COMMAND_LINE`` delivery, so ``run.json``/provenance differ by platform;
  the pepXML's Windows-1252 path must first be shown to survive the
  product's reader, the converter and PDV (a further runner measurement);
  A still needed for the other three parameters.
* **C: write** ``comet.params`` **in the Windows code page on Windows.**
  Covers all four parameters for code-page letters; the canonical bytes,
  their ``R-PARAM-12`` digest, the ``comet.params`` goldens and the copy
  embedded in the Limelight XML become platform-dependent. Not
  recommended.

Until tier 1 answers, unit 10b's part on this waits; nothing else does.

**Answered 2026-12-02 by the owner** (brief, ``p16b-owner-1202b``):
option A, refuse clearly, for this release; options B and C are not
attempted in this phase. Placed in unit 10b (P16-26).

**Escalated by the fourteenth orchestrator, 2026-12-02.**

#. **The release job's ``manifest-verify`` step on Linux cannot reach
   GitHub's API.** Release runs 3 and 4 were red at step 6 on
   ``ubuntu-latest``: the four release listings answered HTTP 403, the
   unauthenticated limit of 60 requests an hour on the runner's shared
   address; the step correctly refuses to pass ("COULD NOT VERIFY"), and
   nothing after it runs, so Linux packaging and smoke at unit 9's final
   commit have no runner evidence. Runs 1 and 2, and the Windows and macOS
   jobs of runs 3 and 4, got through. Not a product defect; nothing was
   loosened. A choice for tier 1:

   * **A (my recommendation):** give that step the workflow's own
     read-only ``GITHUB_TOKEN`` for its API requests (``contents: read``,
     never printed; without it the step behaves as today), as tier 1
     allowed for the documentation link check on 2026-11-28. It changes
     the release job's "no credential by design".
   * **B:** re-run the failed Linux job by hand until the API answers,
     recorded each time; nothing changes, but release qualification can
     go red for reasons outside the project.
   * **C:** take the upstream-listing half of the manifest check out of
     the release job (it stays in the nightly job), keeping the pins'
     own verification there. That moves a check, so it may be the
     owner's.

#. **For tier 1 to record** (owner's condition 4): ``STATUS.rst``'s
   change log -- the product version 0.1.0-SNAPSHOT to 1.0.0 (``59fd599``,
   with ``9908c6b``), written once in ``pom.xml``; maven-enforcer's
   ``reactorModuleConvergence`` holds the 12 module POMs equal;
   ``docs/conf.py`` and three gate harnesses read it from ``pom.xml``;
   ``manifests/tools.json`` ``minimumCometGuiVersion`` 0.1.0 to 1.0.0 in
   26 records; artefacts ``CometGUI-1.0.0-linux-x86_64.tar.gz``,
   ``CometGUI-1.0.0.msi``, ``CometGUI-1.0.0.dmg``; a 0.x app-version
   refused before jpackage on every platform.
#. **A residue for tier 1** (unit 9 round 3's report, *G*): a Windows
   user whose folder names (or Windows account name) hold a letter the
   system's code page cannot hold (e.g. "ł" on an English Windows) cannot
   run Comet, Percolator, the converter or PDV on those files; CometGUI
   now refuses with a plain message instead of starting the tool on a
   damaged name. The ``comet.params`` route is placed in unit 10.

Escalated with the pause handoff, 2026-11-12. None is answered here.

#. **The floors** in the table under *Unit 2*: a proposal, for tier 1 to
   confirm (the brief).
#. **Percolator's warning that its negative samples are too few.** With one
   result per spectrum -- the configuration that is converted to Limelight
   XML -- Percolator prints it at 105 decoy PSMs or fewer. The whole proteome
   gives 120; every subset measured, up to 8,698 of 20,652 records, gives 90
   to 105. Percolator still trains and every run converts. No trimmed FASTA
   measured clears the warning, so the check reports it and does not grade
   it. Whether that is acceptable follows from the owner's decision to trim
   and is not an agent's to accept.
#. **What over-filtering does, measured, is not what the phase document and**
   ``D-006`` **predict.** With the identified proteins alone Percolator still
   trains and decoys do not disappear (2,812 decoy rows against 2,784); more
   PSMs pass 1% and fewer are rejected. The check is red on it for that
   reason, by name.
#. ``D-018`` says a pinned checksum of the proteome "can no longer be fetched
   at all" after a UniProt release; the 2026_02 bytes are still served by
   EMBL-EBI's QfO directory and its release archive (the agent's finding).
#. ``docs/developer/testing.rst`` calls the matrix pair runs "Limelight
   enabled"; they request XML and do not convert. With five results per
   spectrum the converter refuses the run (Phase 14's E5, still open), which
   is why the acceptance check converts a one-result run.
#. **Unit 5 will be larger than its row suggests** (the agent's inventory,
   ``docs/developer/test_fixtures.rst``, *What the change of FASTA touches*:
   129 files). Most real-binary tests search the proteome's first 1,000
   records, a different file with its own digest and committed index headers;
   four tests and one harness control need the whole proteome because they
   need a search long enough to cancel (Comet takes 2.6 s a file against the
   subset); and many tests read Phase 00's outputs under
   ``scratch/scientific-path`` by digest, which a runner does not have and
   which cannot be committed.
#. From unit 1, documents neither tier 2 nor tier 3 may edit: listed at the
   end of *Unit 1* above.
#. ``CONTRIBUTING.rst`` offers ``scripts/feasibility/check-docs.sh FILE.rst``
   as the single-file check, and it refuses any file outside
   ``docs/feasibility``; ``scripts/dev-verify.sh`` points a changed shell
   script at ``verify-shell-gates.sh``, which is the application-shell gate
   (both the unit 2 agent's findings, not checked by me).


Escalated by the third orchestrator, 2026-11-27, at its stop. None blocks
the next unit; none is answered here.

#. **The repeat key holds the label** (unit 4d). ``R-CMT-06`` names file,
   scan, charge and modified peptide; with ``decoy_search = 2`` a target and
   a decoy of one spectrum can share all four (``K562_3`` scan 11442,
   ``IEIEIK``) and both are kept, as condition 2's "a decoy row" reads. The
   requirement's words may want the label. Also: a ``SpecId`` Comet did not
   write is never a repeat.
#. **The determinism data gained an artefact** (``244a984``, ``ba19ddf``),
   ``comet-pepxml-for-converter``, compared with ``comet-pepxml``'s three
   tolerated fields; it touches a check tier 1 signed off in Phase 15.
#. **The merge's pepXML copies are in** ``events.log`` **only**, not in
   ``provenance.json``'s file list, so the Provenance section's disk check
   does not re-verify them; the conversion does.
#. **The over-filtering margin is 91 PSMs**, was 93 (``psms-above-1pct``
   with five results on the committed file; the drop changed the counts).
   No floor moved.
#. **The FASTA's absolute path reaches the Limelight server** (unit 4e):
   in ``conversion_program arguments`` (``-f``) and, whatever ``-f`` holds,
   in the ``comet.params`` the converter embeds, whose ``database_name`` the
   product requires absolute. The measured options are in *Unit 4e*.
#. **Upstream Percolator 4.00 and 4.00.01** (2026-11-19, -20) are not in
   ``manifests/tools.json``; the ``pipeline`` control is red on them until
   they are adopted or recorded as not adopted.
#. **The phase's test time** grows by about 78 s so far (4d 45, 5a 8, 4e 24,
   5b 1) on a reactor of about 52 minutes; each is measured in its unit.

**Tier 1's answers, 2026-11-27** (the brief, *Tier 1's answers -- 2026-11-27,
for the fourth orchestrator*), to the seven items above: (1) the repeat key
holds the label -- confirmed, specification revision 23; pages and test
comments quoting the old wording are brought into line in the unit that
next touches them. (2) A ``SpecId`` Comet did not write is never a repeat --
confirmed. (3) ``comet-pepxml-for-converter`` kept; tier 1 reads it at
sign-off. (4) The pepXML copies in ``events.log`` only -- accepted for this
phase; ``provenance.json``'s file list is not extended. (5) The 91-PSM
margin -- noted; no floor moves; the self-test stays in whatever runs the
check in CI. (6) The cancel tests' extra second and 78 s so far --
accepted; each unit's cost keeps being measured. (7) **With the owner, not
answered:** the FASTA's absolute path reaching the Limelight server
(nothing about it changes until tier 1 relays the answer), and Percolator
4.00 / 4.00.01 (not added to ``manifests/tools.json`` or to the not-adopted
list; the ``pipeline`` control stays red on it and is not counted green in
any sign-off).

Escalated by the fourth orchestrator, 2026-11-27.

#. **Unit 4f: what "partial" means for a failed stage's outputs.** When a
   multi-file Comet stage fails, the product records every output of the
   stage ``partial``, including the whole files of an invocation that
   exited 0; ``RealProvenanceGateTest.failedRun`` expects only the outputs
   of invocations that did not complete, so it is red whenever the
   invocations run one after the other -- on every 2- to 4-core runner.
   The specification does not decide it and the project's own documents
   and tests hold both readings. **Option A** (per stage; change the test's
   rule and two pages; no production change) or **option B** (per
   invocation; engine change). Evidence and costs in *Unit 4f*.
#. **May 5c run while 4f waits?** 5c (Phase 00's outputs made again from
   the committed FASTA) touches neither the engine nor the provenance
   record. Without an answer I do not start it.

**Tier 1's answers, 2026-11-27, to the two items above:** (1) **option A**,
per step; specification revision 24's ``R-PROV-01``; 4f's four acceptance
conditions are in the brief, *Tier 1's ruling on unit 4f*. (2) **No**: 5c
waits for 4f, serial as always; its script question is ruled in advance
(the drop, not a change of the results setting).

**The owner's answers, 2026-11-27** (relayed by tier 1; the brief, *The
owner's answers -- 2026-11-27*), and where each is placed:

#. **The FASTA's absolute path in the Limelight upload stays** (unit 4e's
   option O1); nothing in ``-f`` or the embedded ``comet.params`` changes.
   The user Limelight page says so plainly: **unit 12**.
#. **Percolator 4.00 and 4.00.01 are not adopted for this release**:
   **unit 4g**, a unit of its own, next after 4f (row above).
#. **``D-009`` is decided** ("Copyright (C) 2026 Michael Riffle and the
   University of Washington"; the exact line and scope in ``DECISIONS.rst``):
   the brief places it in "the licence-audit unit (13)"; in this log the
   licence audit is **unit 14** (13 is the developer tree), so it goes in
   **unit 14**, with every check holding the old wording changed to the
   new and never loosened to accept both, and CasanovoGUI's notices kept.
   Tier 1: the brief's "(13)" and this log's numbering differ; I read it
   as the licence-audit unit.


Escalated by the fifth orchestrator, 2026-11-28. **The phase is stopped on
it** (the brief: a question for tier 1 stops the orchestrator).

#. **Unit 5d, task 4: the** ``percolator-fixture`` **threshold, where two
   rules disagree.** Over the new fixture Percolator takes about 7% longer
   than over the old one (2.501 s and 2.518 s median in two full runs at
   ``fd42159``, slowest samples 2.568 s and 2.526 s; the old fixture the
   same day 2.343 s; baseline of 2026-11-06 2.144 s). The recorded
   procedure (``testing.rst``, *How a threshold is set*: "at least twice the
   median *and* one and a half times the slowest sample") gives **5.0 s**
   (5.04 s); the threshold is **4.5 s**. Retaking it by the procedure
   loosens it, which no unit may do; keeping it puts it below the
   procedure's own minimum (1.8 times the new median), which the procedure
   forbids for noise. Nothing is red today: every measurement passes
   against the present data. The options:

   * **A -- retake by the recorded procedure: 5.0 s**, with the baseline
     and every fixture-dependent threshold retaken in the same run, the new
     value shown red by an injection, and the rationale stating that the
     rise follows the change of input (Percolator on the trimmed FASTA's
     PIN), not of the product. It stays far inside its ceiling.
   * **B -- keep 4.5 s** and retake only the baseline: no threshold
     loosened, but tighter than the noise rule allows on this shared host
     (risk: a red on a loaded run that is noise, not a regression).

   **My recommendation: A.** The brief's split row asks for "the
   percolator-fixture threshold by the recorded procedure", the rise is
   the input's, and the ceiling still bounds it. It is not mine to loosen
   a threshold, so it waits for tier 1.

   The same retake would tighten ``gui-heap-peak`` (16 MiB to about
   9.7 MiB by the rule; it also needs the loaded-host noise check, a
   recorded red at the new value and the rationale that no longer cites
   unit 3's creep); ``cancel-comet`` does not move (its input did not
   change). Task 4 is done as one retake after the ruling, by a fresh
   agent.


Raised by the sixth orchestrator, 2026-11-28, for tier 1. None blocks the
next unit; none is answered here.

#. **``startup-first-window``** -- the recorded rule over the 2026-11-28
   full run gives 7062.9 ms against its threshold of 7000 ms (median
   3531 ms, slowest 3748 ms). Its input did not change, so it was not
   retaken and nothing about it changed; it passed. The owner's ruling says
   a threshold the procedure would loosen comes back to tier 1, so it is
   reported here (*Unit 5d, round 2*).
#. **``STATUS.rst`` and ``DECISIONS.rst``** still describe the local
   fixture as the whole proteome; since unit 5e nothing reads it but
   ``fixture-fasta.sh verify --source`` (*Unit 5e*).
#. **The** ``pipeline`` **control** now takes 24 to 37 minutes, most of it
   the documentation link check waiting out GitHub's rate limit (not a
   failure).


Escalated by the seventh orchestrator, 2026-11-29. **The phase is stopped
on item 1** (the brief, obligation 3: above about fifteen minutes, stop
that unit and escalate with the figure before adopting it).

#. **``D-016`` option B costs about 105 minutes, not 15.** PIT over the
   19 command-builder and stage-invalidation classes of
   ``org.cometgui.workflow`` (listed in *Unit 6*; checked against
   ``R-TEST-02`` and not narrowed) ran 1 h 52 min 24 s at the build's 16
   threads on this host: 7 min 31 s of coverage analysis, which the build
   already pays for ``workflow.state``, and 1 h 44 min 52 s of mutation
   analysis, which it would add. On a 4-thread runner, at least about
   2 h 40 min (computed from sampled minion counts, not measured). Almost
   all of it is mutants that time out under the real-binary workflow tests
   (106 minions killed for time). Had it been graded, every package would
   pass (520 of 523 detected). ``D-016``'s own words: "if it turns out to
   be large, that is reported to the owner rather than absorbed." Nothing
   of it is committed. The options I see, for tier 1 and the owner:

   * **B1 -- measure a narrower test set first.** The same 19 targets, with
     PIT's ``targetTests`` limited to the workflow module's tests that run
     no real tool (the real-binary classes are where the time-outs are).
     Fewer tests can only lower the score, so this is not a weakening: a
     package that falls below 80% gets tests. One unit measures it; adopted
     only if under the bound. Cost: one unit, about two hours of this
     host's PIT time.
   * **B2 -- adopt as measured**, about 105 minutes more per full build
     here and hours on a runner. Against the owner's build-economy rule.
   * **C -- leave it out for this release** and record ``R-TEST-02`` as
     met only in part for the workflow module, as ``D-016``'s option C
     reads.

   **My recommendation: B1**, because it may meet the owner's decision
   within the bound and costs one measurement; if it does not, C.
   ``testing.rst`` keeps saying, truly, that the engine and steps are not
   mutation-tested until this is answered.
#. **A step that throws an** ``Error`` **hangs the run** (found by unit
   6's agent, confirmed by me in ``RunExecution.java``, the catch at line
   266; unit 3b saw its symptom). A product defect in no residue list. I
   place it as **unit 6b** (P16-14): an ``Error`` from a step fails that
   step and ends the run as a failure, with a test red on the old code and
   the ``workflow``, ``provenanceui`` and ``e2e`` controls. It does not
   depend on item 1. **Tier 1: confirm the placement**, or say it waits.
#. **For tier 1 to record:** ``D-017`` is implemented at ``9d0fb50``
   (``AC-TST-02`` for the two modules); the raised gate was seen red on
   both counters (control 9 on lines; my injection on branches).

Nothing else blocks: units 7 to 16 do not depend on item 1, but by my
instructions a question for tier 1 stops me. If tier 1 says to go on while
the owner decides, the next unit is 6b, then 7 (its brief is drafted, in
``scratch/p16/orch/briefs/u7.txt``).

Escalated by the eighth orchestrator, 2026-11-29. **Not blocking**: by
tier 1's instruction unit 7 (as 7a) goes on while the owner decides.

#. **``D-016`` B with the fast tests costs about 80 minutes, not 15**
   (*Unit 6, round 2*). PIT over ``workflow.state`` and the 19 classes,
   with the 19 test classes that start a real tool left out, took 1 h 38
   min 40 s at 16 threads on this host, against 18 min 41 s for the
   module's PIT in the build today. Round 1 with every test: about 105
   minutes added. The ``taskset -c 0-3`` run was not made (the first was
   already over); no figure for it. Every package graded at or above 80%
   (engine 100, limelight 96.4, pdv 100, steps 93.1, state 100) -- **but
   the fast set leaves the cached Comet index's checksum-and-size check**
   (``SearchSteps$BuildIndex.verifyReusable``) **with no covering test**,
   a mutant of a kind ``R-TEST-02`` forbids to survive; only the
   real-binary tests reach it. So it could not be adopted as measured even
   if it were fast. Nothing of PIT is committed. The cost is mutants that
   time out (84) under the tests that run a whole stand-in workflow.
   No third configuration was tried. What I see for tier 1 and the owner,
   plainly: **C** -- leave the workflow module's command builders and
   stage invalidation out of mutation testing for this release and record
   ``R-TEST-02`` as met only in part (``D-016``'s option C), with the two
   measurements as the reason; or accept a slower build (about 80 to 105
   minutes more per full build here, more on a runner). A further
   configuration (a lower timeout factor, fewer targets) would be a third
   one, which needs the owner. **My recommendation: C**, because both
   measured options cost five to seven times the bound and the faster one
   also drops a checksum check out of view.


Escalated by the ninth orchestrator, 2026-11-29. **The phase is stopped on
item 1**, by my instructions (a question for tier 1 stops me).

#. **22 of the 34 test classes that need Phase 00's outputs cannot pass on
   any runner, or any clone at another path, while their pins stand**
   (*Unit 7c*). Making the outputs on a runner by checksum works and costs
   about 83 s, but 14 pinned files carry the run's date or this checkout's
   absolute path. Moving a pin is not mine or a unit's. The options (the
   agent's, checked by me):

   * **A -- pin those 14 files by a digest that leaves out the run's date
     and the checkout path** (including inside the base64 ``comet.params``
     in the Limelight XML), exact digests everywhere else, as a recorded
     change of pins with its review record; then one pull-request step,
     about 83 s, that makes the directory before ``maven-verify.sh``. The
     only option that makes all 34 run on a runner. The normalisation
     would need to be as narrow as the determinism grader's tolerance: the
     date attributes and the checkout prefix, nothing else, each shown to
     still go red on a changed score.
   * **B -- make the script write path-free outputs** (relative paths and
     ``database_name``). Removes the path, not the dates; narrows A, does
     not replace it.
   * **C -- leave the 22 not running on a runner**, named on the page
     (tier 1's ruling allows it for gate item 8). The pull-request pipeline
     is then red on a runner, so **gate item 7 is not met**.
   * **D -- host the remade outputs and fetch them by checksum.** They
     derive from the K562 spectra, whose terms are unestablished: the
     owner's ``D-006`` question.

   **My recommendation: A**, with B's relative paths where the script
   controls them, because it is cheap, keeps every value the tests compare,
   and fixes the portability defect for every clone; whether a pin may be
   held that way is tier 1's (and, if it counts as loosening, the owner's).
#. **Gate item 7 is wider than these 34.** The pull-request pipeline has
   not run on GitHub since 2026-09-02; the suites also read other
   gitignored inputs (the artefact mirror, ``scratch/phase06``,
   ``scratch/phase10/large``, ``scratch/limelight-upload-spike``,
   ``scratch/fixture-ci``, ``scratch/percolator/3.09``, whose wrapper's
   digest is pinned though the wrapper is in no repository file); and
   whether ``maven-verify.sh`` plus PIT fit the job's 90-minute timeout on
   a 4-core runner is unmeasured. **I can measure it** with one pushed
   branch (``phase16/pr-pipeline-1``: ``main`` plus one trigger commit
   adding a ``push`` trigger to ``pull-request.yml``, P16-1), reading which
   classes fail and the times; it changes nothing in the tree. **Tier 1:
   say whether to run it** (it would take one to two hours of runner time,
   waited on in a poll loop).
#. **Whether units 8 to 16 go on while 7c waits.** None depends on 7c's
   answer; unit 8's brief is drafted. **My recommendation: yes**, as tier 1
   ruled for ``D-016``.
#. **For tier 1 to know:** the optional 7c confirmation run was not pushed
   (its trigger commit would carry spike scripts, beyond P16-1); the stop
   does not depend on it.

Escalated by the ninth orchestrator, 2026-11-30 (second list): **the
pull-request run** ``phase16/pr-pipeline-1`` (tier 1's ruling; run
46330660173, trigger commit ``273a25d`` only). Not blocking unit 8.

#. **Every suite's outcome.** ``maven-verify.sh``: domain 1239, provenance
   709, process 286, results 1312 tests, all green; **cometgui-tools red**
   (1159 run, 30 failures, 8 errors); the reactor then SKIPPED installer,
   params (both), workflow, ui, app and architecture tests, and the job
   skipped artefacts, format evidence, ``test-gates.sh`` (coverage, ArchUnit,
   PIT), integration tests, docs, traceability, SBOM, OSV, workflows and
   flakiness. So only five of thirteen modules and none of the gates were
   measured.
#. **The time.** 8 min to the failure on a 4-CPU hosted runner; the
   90-minute question is **unanswered**, because the run stopped early.
   Measuring it needs either the missing inputs provided or the reactor run
   past a failing module (``--fail-at-end``) -- both change the pipeline,
   which is not mine.
#. **What 7c fixed holds on the runner.** The Phase 00 step: green, 84 s.
   Of the 17 ``cometgui-tools`` classes among the 34, 12 green on the
   normalised pins (``LimelightXmlJudgeTest`` 16, ``LimelightUploadClientTest``
   21, ``K562FidelityTest`` 17, ``PepXmlSetTest`` 13 ... no failures); the
   other 5 fail for inputs below (the importer jar; the X11 stack for
   PDV's display).
#. **Every gitignored input it lacked** (from ``cometgui-tools`` alone; the
   later modules never ran, so the list is a floor):

   * the artefact mirror ``scratch/phase05/artefacts``:
     ``v2026.02.2__comet.linux.exe``, ``v2026.03.0__comet.linux.exe``,
     ``rel-3-07-01__percolator-noxml-ubuntu-portable.zip``,
     ``rel-3-06-05__percolator-noxml-linux-portable.zip`` (each in the
     manifest, so fetchable by pin -- not done, not mine);
   * ``scratch/phase05/extract/deb-3.09/usr/bin/percolator`` (the 3.09
     payload extracted);
   * ``scratch/percolator/3.09/run-percolator-3.09.sh`` -- the hand-made
     wrapper whose SHA-256 is pinned though it is in no repository file;
   * ``scratch/limelight-upload-spike/artefacts/v8.3.1__limelightSubmitImport.jar``;
   * ``tools/x11-bookworm-20260829`` (the project-local Xvfb the PDV display
     tests need), which the pull-request job does not provision.

   Classes red for them: ``CometAdapterRealBinaryTest``,
   ``CometIndexRealBinaryTest``, ``CometRealBinaryTest``,
   ``PepXmlSearchHitReaderRealBinaryTest``, ``FakeLimelightServerTest``,
   ``PdvControllerRealPdvTest``, ``PdvFiguresRealTest``,
   ``PdvMzTabRealPdvTest``, ``RealCometFidelityTest``,
   ``RealPdvFidelityTest``, ``LocalPercolatorRegistrationTest``,
   ``PercolatorCommandRealBinaryTest``, ``PercolatorRealBinaryTest`` (13).
#. **What I see, for tier 1:** gate item 7 needs every input above (and
   whatever the later modules read) provided on the runner from pinned
   sources, or each class's dependence on it recorded; the wrapper needs
   its bytes committed or the pin replaced; the X11 stack's provisioning
   step added to the job. Each is a change to the pipeline or a pin, so I
   have done none of it. Nothing raised, nothing unpinned fetched.

Escalated by the tenth orchestrator, 2026-11-30: **unit 7d stopped on its
stop rule** (tier 1's condition 4: an input no pinned source gives) at
``5913560``. What landed is read and checked by me (*Unit 7d -- stopped*,
below); the reactor now passes ``cometgui-tools`` on the runner and stops
at ``cometgui-install`` on two tests that are tied to this host (run
46349149312). Not a question for the owner unless tier 1 makes it one.

#. **``RealBinaryProbeTest.theRealSymbolVersionFailure`` needs an input no
   pinned source gives:** ``scratch/phase05/stublib/libboost_filesystem.so.1.83.0``,
   a stub shared object built by hand from ``scratch/phase05/stublib/stub.c``
   (29 bytes, ``void __cometgui_stub(void){}``, never committed; the
   ``.so``'s digest is pinned nowhere). One class, one test
   (``StagedBinaries.stubLibraryDirectory``). Even with the stub, its
   expected loader text is this Debian 12 host's (``GLIBCXX_3.4.30``
   available, a ``GLIBC_2.38`` line).
#. **``HostCxxRuntimeTest.whatIsReadIsInsideTheBracket`` expects this host's
   loader:** its upper bound, ``GLIBCXX_3.4.32``, is "the 3.09 payload is
   refused naming it", true on Debian 12 only. ``ubuntu-latest`` is now
   **Ubuntu 26.04** (the job log's runner image; glibc newer, GLIBCXX
   3.4.35, uutils ``timeout``), where the 3.09 ``.deb`` payload loads.
#. **The options as I see them:**

   * **A -- run the pull-request job in a Debian 12 container pinned by
     digest** (``container: debian:12@sha256:...``): the job then runs on
     the specification's Linux baseline, the host every one of these tests
     was written against, and nothing they expect changes. Whatever the
     container needs (``curl``, ``gcc`` for the xkbcomp shim) is installed
     by named, versioned packages. With **stub.c committed** (the project's
     own 29 bytes, like the 3.09 launcher) and built in the provisioning
     step, held to what the test needs (its soname, the one symbol, no
     version node), not to a digest. Cost: one image pull, minutes of
     ``apt``; it also stops the job's host from moving with the
     ``ubuntu-latest`` label, which now means 26.04.
   * **B -- make the two tests' expectations follow the host they run on**,
     each still exact, derived from an independent reading of the host's
     own loader and ``libstdc++``, each shown red on a planted defect; with
     stub.c committed as in A. This changes what tests expect, so it is
     tier 1's.
   * **C -- record the two tests as tied to the baseline host** and not run
     on a runner. That excludes tests from the pull-request job, which
     tier 1's condition 4 forbids, so gate item 7 would be met only in
     part. The owner's.

   **My recommendation: A**, with stub.c committed, because it changes no
   test and makes the runner the baseline host; B if a container is not
   wanted.
#. **The 90-minute question is still open.** On the 4-CPU runner the job
   reaches ``maven-verify.sh`` after 2 min 10 s; the reactor then took 11 s,
   41 s, 59 s, 1:05, 1:47 and 4:54 for parent to ``cometgui-tools``, 44 s
   into ``cometgui-install`` (about 12 min 30 s in all). Installer, both
   parameter modules, workflow, ui, app, architecture tests and the gates
   stage (PIT at 4 threads on 4 CPUs) are unmeasured.
#. **Found on the way, for tier 1 to know:** the agent's static survey of
   the modules not yet reached found no other expectation tied to this
   host, and two possible ties to watch: ``LimelightUploadUiTest``'s secret
   sweep walks ``user.home``, which on a runner contains the checkout, its
   ``target/`` and ``_build/m2repo``; and ``FileSizeLimitRunTest`` runs
   ``/usr/bin/prlimit``. The X11 closure is fetched from
   ``deb.debian.org``'s pool, which keeps only current versions; a Debian
   point release that supersedes one of the 139 packages makes the step
   refuse (correctly, by digest). ``snapshot.debian.org`` would serve the
   same bytes indefinitely. Maven Central answered one run with "429 Too
   Many Requests" (run 46345438261): the job fetches every dependency from
   scratch on every run, by the workflow's own rule 2 (no caching action).
#. **Whether unit 8 goes on while 7d waits.** It does not depend on the
   answer. **My recommendation: yes**, as tier 1 ruled while 7c waited.

Escalated by the eleventh orchestrator, 2026-11-30: **unit 7d round 2
stopped: the pull-request job does not fit in 90 minutes.** Not the
container: in it the whole reactor is green on the runner, the two
Debian-12-bound tests and both watched risks included, and the one-byte
red is seen (*Unit 7d, round 2*). The question is what the job runs,
which tier 1's ruling makes the owner's.

#. **Each step's time** (run 46357607355, 4-CPU hosted runner, in the
   container): job set-up and the image pull 6 s; first checkout 2 s;
   packages 32 s; second checkout 3 s; build user under 1 s; toolchain
   11 s; font stack 2 s; venv 7 s; X11 40 s; Phase 00's outputs and the
   other inputs 83 s -- **3 min 6 s** to the reactor; ``maven-verify.sh``
   **41 min 53 s** (application 22:52, workflow 5:08, tools 3:55, ui
   3:09, results 1:32, the other eight 5:10 together); artefacts 6 s;
   format evidence 1 s; ``test-gates.sh``'s coverage gate, class audit and
   ArchUnit about 1 s -- **45 min 7 s** to PIT. **PIT** (4 threads, the
   build's rule at 4 cores) ran 44 min 53 s and had not finished when the
   job was cancelled. Never reached: integration tests (a census of
   integration-test sources, seconds), the strict documentation build,
   traceability, SBOM, OSV, the workflow check, flakiness -- each seconds
   to a few minutes on this host, unmeasured on a runner.
#. **PIT alone does not fit.** On this 64-core host at 16 threads the
   build's PIT took **1 h 36 min** (``_build/pitest.log``, the build of
   2026-11-07: results 39:37, tools 25:35, workflow 18:41, process 5:56,
   install 2:16, provenance 1:49, params-comet 1:36, domain 0:23). At 4
   threads on 4 CPUs it will take longer still; that figure is not
   measured, and measuring it needs a run of its own (GitHub's limit for
   one hosted job is 6 hours).
#. **What could move to the nightly jobs: the PIT mutation gate**, and
   nothing else needs to. Without it the job is about 45 minutes plus the
   seven unreached steps -- an estimate of 50 to 55 minutes, to be shown
   by one run. The specification's pull-request list names "PIT mutation
   tests for critical packages", and ``check-workflows.py`` requires a
   pull-request step for every clause of that list, so moving it changes
   the specification (tier 1's) and that check.
#. **The options as I see them, for tier 1 to put to the owner:**

   * **A -- PIT moves to the nightly pipeline**; the pull-request job
     keeps everything else, the coverage gate and ArchUnit included. One
     run then shows the job's time; one more measures PIT at 4 threads in
     the nightly, split by module if one job cannot hold it in 6 hours.
     Mutation testing still guards ``main`` every night, and tier 1's
     exit-gate build runs it in full.
   * **B -- PIT stays in the pull-request pipeline as parallel jobs, one
     per module**, each with its own timeout. A pull request then waits
     for the slowest module's PIT on 4 cores -- results, 40 minutes at 16
     threads here, so likely hours there. The 90 minutes would be raised
     for those jobs, which is the owner's.
   * **C -- the pull-request job runs PIT over the classes the pull request
     changes only** (``dev-verify.sh --mutation``'s mechanism), the full
     PIT nightly. This changes what the gate measures (a change that
     touches no target class meets no mutation gate), so it needs the
     owner and the specification too.

   **My recommendation: A**, because it keeps every gate and every
   threshold as it is, moves the one step that cannot fit, and leaves the
   pull-request job inside its 90 minutes on a 4-core runner.
#. **For tier 1 to know:** the font stack is fetched from
   ``deb.debian.org`` and can vanish as the X11 packages could have; the
   ruling did not name it and it is unchanged (recorded in
   ``test_fixtures.rst``). The digest pinned is the linux/amd64 manifest,
   not the multi-arch index, so it is exactly what the amd64 runner pulls.
#. **Whether unit 8 goes on while this waits.** It does not depend on the
   answer, and its own runner work is unit 9's. **My recommendation: yes.**

Escalated by the twelfth orchestrator, 2026-12-01: **unit 7d round 3
not accepted; round 4 ready, one question for tier 1.**

#. **Maven Central's "429 Too Many Requests"** on GitHub-hosted runners,
   always on the first artefact resolved, ``org.junit:junit-bom:pom:5.14.4``:
   runs 46345438261, 46518512248 (worded "Could not find") and
   46536764436 -- two of the last 20 jobs, one of them a gate job. With
   ten required checks per change, each resolving the whole dependency
   tree from Central, such a refusal turns a required check red at random
   until it is re-run. Not a project input and not the pipeline's
   defect; any repair touches a standing rule (*never add a retry*) or
   where dependencies come from, so it is not an agent's call. **Options**:
   A -- Maven's own HTTP transport made to wait and try again on 429 and
   503 as the server's ``Retry-After`` asks (a setting in
   ``.mvn/maven.config``, read by every build alike; a transport retry,
   not a test retry); B -- a second, pinned Maven Central mirror as the
   repository (a supply-chain change); C -- leave it: a red caused by 429
   is re-run by hand, and the owner's steps in ``testing.rst`` say so.
   **My recommendation: A**, recorded in the flakiness policy as a
   transport rule, shown red on a planted 429 that does not clear. Round
   4's brief excludes it until tier 1 rules.
#. **The two flaky cometgui-workflow tests** (run 46536764436): round 4's
   work, briefed in ``scratch/p16/orch/briefs/u7d-4.txt``; the cause may
   be a product defect (an engine's events thread outliving a run) or a
   test that counts every thread in the JVM.
#. **GitHub's release download answered "HTTP status 618"** once, for
   Percolator 3.07.1 in the nightly version matrix (my ``--only
   pipeline``; the rerun green). Upstream, recorded only.

Escalated by the thirteenth orchestrator, 2026-12-01: **macOS cannot be
packaged at version 0.1.0** (unit 9). jpackage on macOS refuses an
app-version whose first number is 0, for every macOS package type, with
no option to override it. CometGUI's version is ``0.1.0``. **Options**: A
-- the release version becomes 1.0.0 or above (the owner's: it is the
number people will cite; texts and a golden quoting ``0.1.0-SNAPSHOT``
move with it, the golden with a review record); B -- a stand-in version
given to jpackage and the bundle rewritten afterwards (rejected by me: it
patches a release artefact); C -- macOS packaging refuses with exit 70
naming the rule until A is decided (in force now, so unit 9 goes on).
**My recommendation: A**, put to the owner plainly ("the first release
must be numbered 1.0 or higher on a Mac; is 1.0.0 right?"). Until then
gate item 3 cannot be met on macOS.
