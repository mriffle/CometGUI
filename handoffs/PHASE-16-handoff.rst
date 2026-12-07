==========================================================================
PHASE-16 handoff -- Documentation and Release Qualification (SECOND PAUSE)
==========================================================================

.. note::

   **2026-12-07, tier 1: Phase 16 is signed off PARTIAL** at ``58af1caf``
   (``STATUS.rst``, *Phase 16: documentation and release qualification
   (signed off 2026-12-07)*). Build 11/11, gates 27/27, release run 17 and
   pull-request run 10 re-read, release artefacts downloaded and verified.
   No agent work is pending. What remains is the owner's list in that
   section and in the work log, *What only the owner can do*. The pause
   records below are kept as history.

:Phase: 16
:Written: 2026-11-14 by the second Phase-16 orchestrator (tier 2). It
   replaces the first orchestrator's pause record of 2026-11-12, whose
   substance on units 1 and 2 is carried below.
:Outcome: **PAUSED by the owner after unit 5a**, not finished. The owner,
   relayed by tier 1 on 2026-11-13: *"It looks like 5a is currently being
   run. When 5a finishes, I want a pause."* Units 1, 2, 3, 3b, 4 and 4c are
   accepted. **Unit 5a is PARTIAL**: half of it landed and is signed off;
   the other half was not dispatched, because it turns on a finding that is
   tier 1's to rule on. Units 5b to 5e and 6 to 16 have not started. **No
   exit-gate item is met.**
:Records: ``handoffs/PHASE-16-worklog.rst`` -- **this page is the map; the
   work log is the proof.** Each sign-off there names the commands run, the
   counts seen and the orchestrator's own injections. Its section *Current
   state -- a checkpoint kept true* is what a fresh session reads first.
:Commits: the first orchestrator's ``c15acef`` .. ``0659194``; the second's
   ``91efc6d`` .. the commit adding this page; tier 1's own among them. Nobody
   in this phase ran ``scripts/build.sh`` or the full
   ``scripts/verify-all-gates.sh``.

.. note::

   **True now -- 2026-12-07 ~02:15, the twenty-sixth orchestrator,
   STOPPED at the exit gate, as tier 1's dispatch requires.**
   **Accepted this session:** **16j** (``66cbe3cb``; AR-03, AR-02,
   ruling 5), **16k** (``64885bb0``; the event-ordered click), **16l**
   (``ab9fc524``; the ``planned`` rule, 503s, retention 7 days), **16m**
   (``e13b7509``; check 11). **Exit-gate runs at** ``9945d0bc``:
   release run 17 (47718563739) every job at its expected end, check 11
   and the MSI listing green on Windows, macOS ``#launch`` passed, the
   artefacts kept 7 days and verified against ``SHA256SUMS`` after
   download; pull-request run 10 (47718564357) all ten jobs success.
   The nine items' proposed grades and the owner-only list are in the
   work log (*The exit gate -- proposed grades*; *What only the owner can
   do*). **Next:** tier 1 runs ``scripts/build.sh`` and the full
   ``verify-all-gates.sh`` and signs the phase off; this page becomes
   the phase-end handoff then. Nothing running, no injection, no agent
   live, tree clean.

   **Earlier -- 2026-12-06 ~07:10, the twenty-fifth orchestrator,
   STOPPED for context** at a unit boundary. **Accepted:** as below,
   plus **16d** (``0543c67e``), **16e** (``1c1cd153``), **16f**
   (``a9c7309a``), **16g** (``7e0fcba3``), **16h** (``6c8fe723``) and
   **16i** (``686f5563``). **First thing a successor does:** unit 16j
   from ``scratch/p16/orch/briefs/u16j.txt`` (AR-03, AR-02), then the
   exit-gate preparation as the work log's *Current state* (twenty-fifth
   block, "STOPPED for context") says. Nothing running, no injection in
   place, no unit agent live, tree clean, nothing pushed this session.
   Items for tier 1 are in the work log's *Blockers escalated*
   (twenty-fifth entry).

   **Earlier -- 2026-12-05 ~10:10, the twenty-fourth orchestrator,
   STOPPED for context** at a unit boundary. **Accepted:** units 1 to
   10b, 10d to 10h, 11, 12, 13, 14a, **14b** (``f50a8e9c``, the
   audit's sign-off line empty -- the owner's), **15** (``d1af78c6``,
   the six UX activities prepared, none run), **16a** (``9fe12c8d``),
   **16b** (``3d5bd811``) and **16c** (``1eda2c46``); 10c PARTIAL,
   accepted as such. **First thing a successor does:** unit 16d from
   ``scratch/p16/orch/briefs/u16d.txt`` (A6 and A7 added), then 16e
   from ``u16e.txt`` (P16-44; item 2b added), then the exit-gate
   preparation. Six items for tier 1 are in the work log's *Blockers
   escalated* (twenty-fourth entry); none blocks 16d or 16e. Nothing
   running, no injection in place, no unit agent live, tree clean.

   **Earlier -- 2026-12-05 ~00:40, the twenty-third orchestrator,
   STOPPED for context** at a unit boundary. The owner
   answered the twenty-second orchestrator's question: repair Comet's
   pepXML on Windows (brief, ``p16b-owner-1204d``). **Accepted:** units 1
   to 10b, 10d to 10h, 11 (**10h** accepted at ``402d568``,
   release run 16, 47416184340; an accented spectrum file name stays
   refused on Windows -- for tier 1), 12, **13** (``19c1621``) and
   **14a** (``39ac3081``, ``D-009``'s line); 10c PARTIAL, accepted as
   such. **First thing a successor does:** unit 14b from
   ``scratch/p16/orch/briefs/u14b.txt``; then 15, 16a to 16d (16b, 16c,
   16d amended), then the exit-gate preparation, as the work log's
   *Current state* (twenty-third block, "STOPPED for context") says.
   Nothing running, no injection in place, tree clean.

   **Earlier -- 2026-12-04 ~15:55, the twenty-second orchestrator,
   STOPPED for tier 1.** **Accepted:** units 1 to 10b, 10d to 10g, 11 and
   **12** (``63cc4a2`` .. ``c04f19e``); 10c PARTIAL, accepted as such.
   **Waiting on tier 1:** the project folder cannot be chosen, so on
   Windows an account name with a non-English letter makes 10f's refusal
   stop every search (work log, *Blockers escalated*, options A/B/C, my
   recommendation B). **Next, after the answer:** whatever unit it makes;
   then 13, 14a, 14b, 15, 16a to 16d from the drafted briefs in
   ``scratch/p16/orch/briefs/`` (P16-40). Nothing running, no injection in
   place, tree clean.

   **Earlier -- 2026-12-04 ~14:55, the twenty-first orchestrator,
   STOPPED for context.** **Accepted:** units 1 to 10b, 10d to 10g, and
   11; 10c PARTIAL, accepted as such. **First thing a successor does:**
   unit 12 from ``scratch/p16/orch/briefs/u12.txt`` (brought up to date,
   10g included), then 13 to 16, as the work log's *Current state*
   (twenty-first block, "STOPPED for context") says. Nothing running, no
   injection in place, tree clean.

   **Earlier -- 2026-12-04 ~09:05, the twenty-first orchestrator.**
   **Accepted:** units 1 to 10b, 10d to 10f, and **11** (my sign-off;
   AC-TST-11 tested, ``25dcc1f``); 10c PARTIAL, accepted as such. **Next:**
   unit 10g (``p16b-answers-1204b`` items 2 and 3; P16-38, brief
   ``scratch/p16/orch/briefs/u10g.txt``), then 12 to 16. If a session ends
   with 10g dispatched and not signed off, it is not accepted: read the
   work log's *Current state* (twenty-first block) first.

   **Earlier -- 2026-12-04 ~08:40, the twentieth orchestrator, STOPPED
   for context.** **Accepted:** units 1 to 10b, 10d, 10e and **10f** at
   ``45b3d6b`` (release run 15, 47269064170); 10c PARTIAL, accepted as
   such. **Unit 11 in progress, NOT accepted:** rounds 1-2 committed
   (``2280ea9``..``e5c4e39``), runner evidence complete -- the Windows
   RAW smoke test GREEN against reviewed goldens on run 47292791191 and
   RED on a planted defect (47292794543). **First thing a successor
   does:** unit 11's local sign-off and the AC-TST-11 map edit, as the
   work log's *Current state* (twentieth block, "STOPPED for context")
   says; then unit 12 (draft brief ``_build/p16-orch/briefs/u12.draft.txt``)
   and 13 to 16. Nothing running, no injection in place, tree clean.

   **Earlier -- 2026-12-04 ~06:20, the twentieth orchestrator.** 10f
   accepted; unit 11 dispatched.

   **Earlier -- 2026-12-04 ~02:45, the nineteenth orchestrator,
   STOPPED for tier 1.** **Accepted:** units 1 to 10b, 10d, and **10e**
   at ``16a9acb`` (the owner's option B: Percolator's ``<command_line>``
   repaired on Windows; release run 14, 47241354719, showed the probe
   observing 3.07.1's XML from "protéomique run" and Tier B past step
   15); 10c PARTIAL, accepted as such. **Waiting on tier 1:** 10e's
   condition 8 -- on Windows, Comet writes an accented run or spectra
   folder into its pepXML in the code page and the product refuses the
   file, so such a search fails (work log, *Blockers escalated*, options
   A/B/C, my recommendation A). **Next, after the answer:** whatever unit
   it makes, then unit 11 (P16-32) and 12 to 16. No release run remains
   for 10d/10e. Nothing running, no injection in place, tree clean.

   **Earlier -- 2026-12-03, the nineteenth orchestrator.** The owner
   answered 10e: **option B, repair Percolator's ``<command_line>`` element
   on Windows** (the brief, ``p16b-owner-1203``). **Accepted:** units 1 to
   10b and 10d; 10c PARTIAL, accepted as such. **In progress:** unit 10e
   round 2 (P16-36, brief ``scratch/p16/orch/briefs/u10e-2.txt``), then
   release run 14 (the last for 10d/10e), then unit 11 (P16-32) and 12 to
   16. A successor first establishes what 10e round 2 left (its commits,
   ``_build/p16u10e/r2/``, any ``INJECTION-IN-PROGRESS.txt``).

   **Earlier -- 2026-12-03 ~18:10, the eighteenth orchestrator, STOPPED
   for tier 1.** **Accepted:** units 1 to 10b; 10c closed PARTIAL and
   accepted as such by tier 1; **10d accepted** at ``d4f44b2``
   (``D-004``'s Rosetta 2 check; release run 13 showed the macOS present
   path). **Unit 10e waits on tier 1:** release run 13 (47158208267)
   confirmed the cause -- Percolator 3.07.1 on Windows writes XML, but
   copies its code-page command line into a file declared UTF-8, so any
   accented letter in its paths (including the user's account name, since
   the tools live in ``%APPDATA%``) makes the file unreadable; a choice of
   product behaviour, escalated (work log, *Blockers escalated*, options
   A/B/C). **Next, after the answer:** 10e round 2, release run 14 (the
   last for 10d/10e), then unit 11 (P16-32) and 12 to 16. Nothing
   running, no injection in place, tree clean.

   **Earlier -- 2026-12-03 ~16:10, the eighteenth orchestrator.** 10d
   accepted locally; 10e round 1 dispatched.

   **Earlier -- 2026-12-03, the seventeenth orchestrator, STOPPED at a
   clean point** (context, at a unit boundary). **Accepted:** units 1 to
   10b. **Unit 10c closed PARTIAL** at tier 1's limit (release runs 11
   and 12; Windows and macOS past the bridge, red inside ``install``;
   ``AC-TST-07`` met on Linux only), so unit 10 is PARTIAL; my sign-off
   batch green at ``33980e9``. **Next:** unit 11 with one fresh agent from
   ``scratch/p16/orch/briefs/u11.txt`` (P16-32), then 12 to 16; read the
   work log's *Current state*, the seventeenth block, "STOPPED". Two
   product findings for tier 1 are in that block. Nothing running, no
   injection in place.

   **Earlier -- 2026-12-03 ~03:45, the sixteenth orchestrator,
   STOPPED at a clean point** (context). **Accepted:** units 10a and 10b.
   **Unit 10c IN PROGRESS, NOT ACCEPTED** (rounds 1-2 committed; release
   runs 9 and 10 red: Windows Tier B's bridge never came up at
   ``launch``; macOS bash 3.2 cannot parse ``release-platform-checks.sh``;
   Linux hit Maven Central's 429). **Next:** 10c round 3 with one fresh
   agent, from the work log's *Current state*, the sixteenth block,
   "STOPPED"; then release run 11 and 10c's sign-off; then 11 to 16.
   Nothing running, no injection in place.

   **Earlier -- 2026-12-03 ~00:05, the sixteenth orchestrator.**
   **Accepted:** units 10a and 10b (the Windows guard, option A; release
   run 8, 46978526937, check 5c green on the Windows runner). **In
   progress:** unit 10c (P16-27, brief ``scratch/p16/orch/briefs/u10c.txt``,
   report ``_build/p16u10c/REPORT.txt``): Windows and macOS Tier B as far
   as each goes. If this session ends: read that report and the work
   log's *Current state*, the sixteenth block; check every
   ``INJECTION-IN-PROGRESS.txt`` under ``_build/``; finish 10c with one
   fresh agent; then 11 to 16.

   **Earlier -- 2026-12-02 ~20:10, the sixteenth orchestrator.**
   **Accepted:** unit 10a (rounds 1 and 2, ``97a3185``..``6cad55c``;
   release run 7; my gate batch at ``6cad55c`` green). The owner answered
   the ``comet.params`` route: option A, refuse clearly on Windows
   (``p16b-owner-1202b``). **Next:** unit 10b, that guard (P16-26, brief
   ``scratch/p16/orch/briefs/u10b.txt``), then 10c (Windows and macOS
   Tier B as far as each goes), then 11 to 16. If this session ends,
   read the work log's *Current state*, the sixteenth block, and check
   every ``INJECTION-IN-PROGRESS.txt`` under ``_build/``.

   **Earlier -- 2026-12-02 ~06:10, the fifteenth orchestrator, STOPPED
   at a clean point** (context). **Accepted:** units 9 and 9b (release run
   6, 46796853883, green to Tier B on all three runners; the rate-limit
   wait fired once on macOS and verified after it). **Unit 10a NOT
   ACCEPTED:** committed (``97a3185``..``1e0177c``), release run 7
   (46819694076) green at every job's expected end -- Linux's three
   release end-to-end steps PASSED on the exact artefact -- but my own
   sign-off checks are owed (work log, *Current state*, the fifteenth
   block, "STOPPED"). **Escalated to tier 1:** the ``comet.params`` route
   on Windows (any non-ASCII letter in the FASTA's folder makes Comet fail
   to read it; options A/B/C, A recommended; work log, *Blockers
   escalated*). Nothing running, nothing uncommitted, no injection.
   **Next:** sign off 10a; a fresh agent finishes 10a's words; tier 1's
   answer; then 10b and 11 to 16.

   **Earlier -- 2026-12-02 01:15, the fourteenth orchestrator, STOPPED at
   a clean point** (my context). **Unit 9: all rounds done, NOT
   ACCEPTED** -- commits ``59fd599``, ``7558cd5``, ``9908c6b``,
   ``77e7809``, ``d8598b7``, ``aee461e``, ``f3928aa``, ``9ad5da6``,
   ``b73e0f2``; release run 4 (46783062008) Windows and macOS green to
   Tier B; Linux red at ``manifest-verify`` on GitHub API 403s in runs 3
   and 4 (escalated). Nothing running, nothing uncommitted, no injection.
   **Next:** tier 1's ruling on the 403s; then the orchestrator's own
   sign-off of unit 9 (work log, *Current state*, the fourteenth block,
   "Unit 9 state at my stop") and one release run showing Linux to Tier
   B; then units 10 to 16.

   **Earlier -- 2026-12-01 21:20: unit 9
   round 3 IN PROGRESS** (P16-22, ``scratch/p16/orch/briefs/u9-3.txt``;
   report ``_build/p16u9/r3/REPORT.txt``). Round 2 done (``59fd599``,
   ``7558cd5``, ``9908c6b``, ``77e7809``); release run 2 (46720987942):
   Linux green to Tier B, Windows smoke and macOS M7/L7 red. **Earlier
   -- 17:40: unit 9
   round 2 IN PROGRESS** (P16-21), one fresh agent from
   ``scratch/p16/orch/briefs/u9-2.txt`` under the owner's answer (version
   1.0.0) and tier 1's rulings of 2026-12-01 (``p16b-owner-1201``). Units
   1 to 8 accepted, 7d included. If this session ends: read the work log's
   *Current state* (the fourteenth orchestrator's block),
   ``_build/p16u9/r2/REPORT.txt`` and ``report-draft.txt``, check every
   ``INJECTION-IN-PROGRESS.txt`` under ``_build/``, and finish unit 9 with
   one fresh agent; then ``phase16/release-2``.

   **Earlier -- 2026-12-01 11:45, the thirteenth orchestrator, STOPPED at
   a clean point** (my context). **Unit 7d accepted** (round 4:
   ``65ece3f``, ``43e6ecc``, ``5bf72ea``, ``81a2a48``; my repair
   ``3378f85``; run 46590636892 all ten jobs green at the final
   timeouts). **Unit 9 IN PROGRESS, paused** after release run 1
   (``98c434e``, ``92e6e12``; run 46637435093: macOS exit 70 as designed
   on jpackage's refusal of version 0.1.0, Linux's smoke and Windows' venv
   red). Nothing running, nothing uncommitted, no injection in place.
   **Escalated for tier 1:** macOS cannot be packaged at 0.1.0 (work log,
   *Blockers escalated*, the thirteenth orchestrator). **Next:** unit 9's
   next round with one fresh agent (work log, *Current state*, the
   thirteenth orchestrator), then ``phase16/release-2``.

   **Earlier -- 2026-12-01 08:45, the thirteenth orchestrator: unit 7d
   ACCEPTED** (round 4: ``65ece3f``, ``43e6ecc``, ``5bf72ea``,
   ``81a2a48``; my repair ``3378f85``; run 46590636892 all ten jobs green
   at the final timeouts). Units 1 to 8 accepted, 7d included. Nothing
   running, no injection in place. **Next:** unit 9 (the release workflow
   on three runners) from ``_build/p16-orch/briefs/u9.txt``; if it is in
   progress when this session ends, read ``_build/p16u9/REPORT.txt`` and
   ``report-draft.txt``, check every ``INJECTION-IN-PROGRESS.txt`` under
   ``_build/``, and finish it with one fresh agent.

   **Earlier -- 2026-12-01, the thirteenth orchestrator: unit 7d round 4
   IN PROGRESS** (P16-19), one agent from
   ``scratch/p16/orch/briefs/u7d-4.txt``.

   **Earlier -- 2026-12-01 03:45, the twelfth orchestrator, STOPPED at a
   unit boundary** (tier 1's instruction: context). **Unit 8 accepted**
   (``55e7458``, ``1af4e22``, ``fffeed4``). **Unit 7d not accepted**:
   round 3 (``bd13a85``, ``eacb761``, ``2f39d4b``, ``3d7d7a7``) put PIT in
   nine parallel pieces; on the runner the gate job is green in 49-55 min
   against 90, all nine pieces green, the planted red seen; but the last
   run showed two cometgui-workflow tests flaky on 4 cores and Maven
   Central's 429. Nothing running, nothing uncommitted, no injection in
   place. **Next:** tier 1's ruling on the 429 (work log, *Blockers
   escalated*, the twelfth orchestrator); then 7d round 4 from
   ``scratch/p16/orch/briefs/u7d-4.txt``; then ``phase16/pr-pipeline-9``
   and 7d's acceptance; unit 9 may run meanwhile.

   **Earlier -- 2026-11-30 18:05, the twelfth orchestrator: unit 7d round
   3 IN PROGRESS** (the owner's answer of 2026-11-30: PIT as its own
   required merge-gate check, split into parallel pieces; the gate job
   keeps the rest within 90 minutes; the font stack from
   ``snapshot.debian.org``). One agent from
   ``scratch/p16/orch/briefs/u7d-3.txt`` (P16-18); it pauses for each
   runner run, which I push (``phase16/pr-pipeline-6`` onward, the red
   ``phase16/pr-pipeline-red-2``). Units 1 to 7c accepted; 7d **not
   accepted**. If this session ends: read the work log's *Current state*,
   ``_build/p16u7d3/REPORT.txt`` and ``report-draft.txt``, check every
   ``INJECTION-IN-PROGRESS.txt`` under ``_build/``, and finish 7d with one
   fresh agent; unit 8 from ``scratch/p16/orch/briefs/u8.txt`` may run
   while a 7d runner run is in flight.

   **Earlier -- 2026-11-30 06:50, the eleventh orchestrator, STOPPED on a
   question for tier 1.** Unit 7d round 2 (``f803484``, ``7b90daf``,
   ``e2fd73e``; not accepted): the pull-request job runs in the Debian 12
   container on a runner, provisioning and the whole reactor green there
   (run 46357607355), and the one-byte wrong pin is red there (run
   46357608779); but the job was **cancelled at its 90-minute timeout
   inside PIT**, which alone takes longer. What the job runs is the
   owner's: options and my recommendation (A, PIT to the nightly) in the
   work log, *Blockers escalated*, the eleventh orchestrator. Nothing
   running, nothing uncommitted, no injection in place. **Next:** tier 1's
   answer; then 7d's next round, or unit 8 meanwhile if tier 1 says so.

   **Earlier -- 2026-11-30, the eleventh orchestrator: unit 7d round 2 IN
   PROGRESS** (tier 1's ruling, option A: the pull-request job in a Debian
   12 container pinned by digest; ``stub.c`` committed; the X11 packages
   from ``snapshot.debian.org``). One agent from
   ``scratch/p16/orch/briefs/u7d-2.txt`` (P16-17); it pauses for each
   runner run, which I push (``phase16/pr-pipeline-5`` onward, the red
   ``phase16/pr-pipeline-red-1``). Units 1 to 7c accepted; 7d **not
   accepted**. If this session ends: read the work log's *Current state*,
   ``_build/p16u7d2/REPORT.txt`` and ``report-draft.txt``, check every
   ``INJECTION-IN-PROGRESS.txt`` under ``_build/``, and finish 7d with one
   fresh agent; unit 8 from ``scratch/p16/orch/briefs/u8.txt`` may run
   while a 7d runner run is in flight.

   **Earlier -- 2026-11-30 05:00, the tenth orchestrator, STOPPED on a
   question for tier 1.** Unit 7d stopped on its stop rule at ``5913560``
   (not accepted): every input with a pinned source is provisioned on the
   runner and ``cometgui-tools`` is green there (run 46349149312); the
   reactor stops at ``cometgui-install`` on a stub library with no pinned
   source and a test tied to this Debian 12 host's loader (the runner is
   Ubuntu 26.04). Options and my recommendation in the work log,
   *Blockers escalated*, the tenth orchestrator. Nothing running, nothing
   uncommitted, no injection in place. **Next:** tier 1's answer; then 7d's
   next round, or unit 8 meanwhile if tier 1 says so.

   **Earlier -- 2026-11-30 02:00, the tenth orchestrator: unit 7d IN
   PROGRESS** (tier 1's ruling of 2026-11-30: the pull-request pipeline
   provisioned on a runner, before unit 8). One agent, from
   ``scratch/p16/orch/briefs/u7d.txt`` (P16-16); it pauses for each
   runner run, which I push (``phase16/pr-pipeline-2`` onward). Units 1
   to 7 accepted. If this session ends: 7d is **not accepted**; read the
   work log's *Current state* and the agent's ``_build/p16u7d/REPORT.txt``
   and ``report-draft.txt``, check ``_build/p16u7d/INJECTION-IN-PROGRESS.txt``,
   and finish 7d with one fresh agent. Then unit 8.

   **Earlier -- 2026-11-30 01:15, the ninth orchestrator, STOPPED at a
   unit boundary** (its context long). **Unit 7 is accepted** (7c round 2
   at ``25916b3``). The ``phase16/pr-pipeline-1`` run (46330660173) is read
   and with tier 1 (work log, *Blockers escalated*, the ninth
   orchestrator, second list): the Phase 00 step green on the runner in
   84 s; the reactor stops at ``cometgui-tools`` on other missing
   gitignored inputs, so the 90-minute question is unanswered. Nothing
   running, nothing uncommitted, no injection in place. **Next: unit 8**
   from ``scratch/p16/orch/briefs/u8.txt``, then 9 to 16. Read the work
   log's *Current state*.

   **Earlier -- 2026-11-29 14:30, the ninth orchestrator, STOPPED on a
   question for tier 1.** ``D-016`` decided by the owner, option C for this
   release; unit 6 closed PARTIAL for good. **Unit 7c stopped on its stop
   rule**: Phase 00's outputs can be made on a runner in about 83 s, but 22
   of the 34 classes pin files holding the run's date or this checkout's
   path, so they cannot pass on any runner while those pins stand. Its two
   documentation commits (``416434b``, ``af1adc3``) are accepted. Three
   questions are with tier 1 (work log, *Blockers escalated*, the ninth
   orchestrator): how the 22 hold those files; whether to measure the
   pull-request pipeline on a runner; whether 8 to 16 go on meanwhile.
   Nothing running, nothing uncommitted, no injection in place, nothing
   pushed. **Next:** tier 1's answer; unit 8's brief is drafted
   (``scratch/p16/orch/briefs/u8.txt``).

   **Earlier -- 2026-11-29 10:30, the eighth orchestrator, STOPPED at a
   unit boundary** (its context long after three units). Accepted by it:
   **7a** (``2d20c8f``; the ``tests`` floor 87 at ``3e8e1a7``) and **7b**
   (``a4386e3``: the nightly fixture jobs and the acceptance check real,
   green on a hosted runner, run 46249984063 on ``phase16/fixture-ci-1``).
   Unit 6 round 2 **stopped on condition 5** (the fast tests still add
   about 80 minutes and leave the cached index's checksum check
   uncovered; nothing of PIT committed); the figures are with tier 1 (work
   log, *Blockers escalated*, the eighth orchestrator). Unit 7 is split
   7a/7b/7c (P16-15). Nothing running in the tree, nothing uncommitted, no
   injection in place. **Next: unit 7c** from
   ``scratch/p16/orch/briefs/u7c.txt``, then 8 to 16. Read the work log's
   *Current state*.

   **Earlier -- 2026-11-29 03:40, the seventh orchestrator, STOPPED at a
   unit boundary** (its context long after two units). Tier 1 answered
   (``aa4158f``): ``D-016`` re-measured with the fast tests in unit 6
   round 2; 6b confirmed. Accepted by it: **6** PARTIAL (``D-017`` at
   ``9d0fb50``) and **6b** (``b13f890``: a step's ``Error`` fails the step
   and ends the run). Nothing running, nothing uncommitted, no injection in
   place, nothing pushed. **Next: dispatch unit 6 round 2** from
   ``scratch/p16/orch/briefs/u6-2.txt`` (briefed, not dispatched), then 7
   (``scratch/p16/orch/briefs/u7.txt``, to be brought up to date), 8 to 16.
   Read the work log's *Current state*.

   **Earlier -- 2026-11-29 00:35, the seventh orchestrator, STOPPED on a
   question for tier 1.** Unit 6 is **PARTIAL**: ``D-017`` accepted at
   ``9d0fb50`` (workflow and results held to 90/85, shown red on lines and
   on branches); ``D-016`` option B measured at about 105 minutes added to
   the build (bound: 15), so nothing of it is committed and it waits for
   tier 1 (work log, *Blockers escalated*, the seventh orchestrator). A
   defect found, a step's ``Error`` hanging the run, is placed as unit 6b
   (P16-14) for tier 1 to confirm. Nothing running, nothing uncommitted,
   no injection in place, nothing pushed. Next: tier 1's answer, then 6b,
   then 7 (brief drafted, ``scratch/p16/orch/briefs/u7.txt``), 8 to 16.
   Read the work log's *Current state*.

   **Earlier -- 2026-11-28 19:40, the sixth orchestrator, STOPPED at a
   unit boundary** (its context long after two units). Accepted by it:
   **5d round 2** (``0542f49``: ``percolator-fixture`` 4.5 to 5.0 s by the
   owner's ruling of 2026-11-28, ``gui-heap-peak`` 16 to 9.7 MiB) and
   **5e** (``37e78e8``: nothing reads ``scratch/fixture`` or the whole
   proteome; the ``proteome`` control). **Unit 5 is accepted.** Nothing
   running, nothing uncommitted, no injection in place, ``scratch/fixture``
   in place, nothing pushed. **Next: unit 6** (brief
   ``scratch/p16/orch/briefs/u6.txt``), then 7 to 16. Three notes for tier
   1 at the end of the work log's *Blockers escalated*. Read the work
   log's *Current state*.

   **Earlier -- 2026-11-28 03:00, the fifth orchestrator, STOPPED on a
   question for tier 1.** Accepted by it: **5c** (``da3022c``). **5d
   PARTIAL**: tasks 1-3, 5, 6 accepted at ``7153130``; task 4 (the
   performance baseline: the recorded rule would loosen
   ``percolator-fixture`` 4.5 s to 5.0 s) waits for tier 1's ruling (work
   log, *Blockers escalated*, the fifth orchestrator). Nothing running,
   nothing uncommitted, no injection in place, nothing pushed. Next: 5d
   round 2 on the ruling, then 5e, 6 to 16. Read the work log's
   *Current state*. The rest of this note is the fourth orchestrator's.

   **The fourth orchestrator, 2026-11-27 18:40, STOPPED at a
   unit boundary** (its own context ran short). Accepted: 1, 2, 3, 3b, 4,
   4c, **4d** (``ba19ddf``), **5a** (``6d1b2b5``), **4e** (``d4a8053``),
   **5b** (``23d858b``), **4f** (``5166549``; specification revision 24's
   ``R-PROV-01``), **4g** (``3c67704``; Percolator 4.00 and 4.00.01 not
   adopted, ``pipeline`` green). Nothing running, nothing uncommitted, no
   injection in place, nothing pushed since ``phase16/raw-trial-1``. **Next:
   unit 5c** (brief ready, ``scratch/p16/orch/briefs/u5c.txt``), then 5d,
   5e, 6 to 16. The owner's answers of 2026-11-27 are placed (unit 12 the
   Limelight page; unit 14 ``D-009``). A fresh session reads the work log's
   *Current state* first. The section *The third orchestrator, 2026-11-26
   to 27* below is that orchestrator's summary; everything after it is the
   pause record of 2026-11-14, kept as history.

.. contents:: Contents
   :depth: 2
   :local:

The third orchestrator, 2026-11-26 to 27
========================================

The owner resumed the phase on 2026-11-26 after tier 1's rulings on E5 (the
PIN merge keeps the first of a repeated PSM row; specification revision 22,
``R-CMT-06``) and on 5a's cut (it stands for tests that pin files, records
and counts, never for a rate). Four units were done, one at a time, each
signed off by the orchestrator's own injections into production code, the
reactor ``verify`` and every gate harness that reads what changed
(``hardening`` alone on a quiet tree).

.. list-table::
   :header-rows: 1
   :widths: 6 12 82

   * - Unit
     - Verdict
     - What, and what was seen
   * - 4d
     - Accepted
     - **Repeated PSM rows dropped at the merge.** ``PinMerger`` leaves out a
       row repeating an earlier row of its file in label, scan, charge and
       modified peptide; the merge's event records each and the run says it
       in plain words; the Limelight converter reads a copy of Comet's
       pepXML without those hits, so a five-result run converts and its
       scores are the kept row's (XCorr 0.248 at scan 11483). Every check of
       the merged PIN brought to the rule strictly; the four pair goldens
       retaken with review records, each difference reproduced outside the
       product; the end-to-end scenario back at Comet's default. Four
       injections red; 14 controls green; matrix, determinism and the
       acceptance check green, its self-test red as required.
   * - 5a
     - Accepted
     - **The workflow and application tests** search 5a's identified-only
       cut at five results per spectrum; the page carries tier 1's ruling.
       Three injections red; 14 controls green.
   * - 4e
     - Accepted
     - **The Limelight XML's absolute paths.** The converter runs in the
       run's directory and names the run's files relative to it; the FASTA
       stays absolute (its options, and the absolute path inside the
       embedded ``comet.params``, are for tier 1). Two injections red; PIT
       96 of 96; 14 controls green.
   * - 5b
     - Accepted
     - **The cancel tests** search the committed FASTA made to last by one
       setting (no enzyme rule, one thread): a 29 s window on two cores
       against a delivery under 0.35 s; ``proteome()`` gone from the
       workflow; ``cancel-comet`` 500 to 130 ms by the recorded procedure.
       One injection red in all four classes; 14 controls green.

**For tier 1** (the work log, *Blockers escalated*, the third
orchestrator's list): the label in the repeat key; the new determinism
artefact; the pepXML copies recorded in ``events.log`` only; the
over-filtering margin now 91; the FASTA's absolute path in the uploaded
file; upstream Percolator 4.00 and 4.00.01 not in the manifest (the
``pipeline`` control red on it); the phase's test-time growth (about 78 s).

**Found and placed:** a failed run's record is wrong, or its test is, on two
cores (unit 4f, next); stale ``D-006`` wording in
``run-performance.sh --help`` (unit 7).

In one paragraph
================

Comet for Windows reads the project's Thermo RAW fixture on a GitHub
runner. A FASTA trimmed to suit the K562 spectra is committed, reproducible
byte for byte, with an acceptance check tier 1 confirmed; the owner accepted
Percolator's warning on it (``D-020``, option A). All of Phase 15's residue
is fixed, each item with a test seen red on the old code, and four defects
that fixing it uncovered are fixed too: PSM identifiers no longer carry the
run's absolute path; the Provenance run selector no longer reads every run
it passes; a press on Install is no longer lost when another install ends;
the determinism grader's tie key now includes the scan it claimed to. The
move of the tests onto the committed FASTA has begun: the tools and
parameter modules' real-binary tests search a cut of it. The workflow and
application tests still search the whole proteome's first 1,000 records,
and moving them has met an open product defect (the Limelight converter
refuses a five-result run that holds a duplicated peptide). Nothing else in
the phase has started.

Units, and the evidence
=======================

Every figure below is from a run the orchestrator of the time made itself;
the commands and the injections are in the work log under each unit's name.

.. list-table::
   :header-rows: 1
   :widths: 6 12 82

   * - Unit
     - Verdict
     - What, and what was seen
   * - 1
     - Accepted
     - **The RAW trial.** ``scripts/spikes/windows-raw-trial/``; the WH8102
       proteome under ``fixtures/synechococcus-wh8102/``. Run
       ``43150059739`` on a Windows runner: both Comet releases read
       ``ph050213_18.raw`` directly (17,655 PIN rows; 873 / 761 and 894 /
       767 PSMs / peptides at q < 0.01). Two pin injections red.
   * - 2
     - Accepted
     - **The trimmed FASTA.** ``fixtures/human-k562-subset/`` (3,698
       records, 2,539,164 bytes, SHA-256 ``bd252b62...1b34``),
       ``scripts/fixtures/``. Rebuilt byte for byte from its source; the
       acceptance check green (60 criteria, four pairs, two
       configurations) and red on the identified proteins alone; tier 1
       confirmed the floors by its own run.
   * - 3
     - Accepted
     - **Residue A.** The merged PIN's rows are counted after writing
       (``PinMergeRowCountException``); the Results run chooser opens a run
       when a choice is committed; the retained-heap leak traced to
       discarded column headers and fixed; ``KeyboardOnlyNavigationUiTest``
       isolated. Injections into ``PinMerger`` and ``ResultsPane`` red;
       reactor ``verify`` green; 7 controls green; matrix GREEN. **Its
       cell factory broke** ``e2e`` **and I accepted it without running
       that control**; found by unit 4's agent, repaired in unit 4.
   * - 3b
     - Accepted
     - **PSM identifiers.** Comet is run in ``<run>/outputs/comet`` with
       ``-N<base>``; no identifier of a new run holds a path; runs made
       before still open, map, show in PDV and convert. The determinism
       tolerance lost its seven "run's own directory" fields; **the
       grader's tie key was repaired** (P16-10). Injections into
       ``RunLayout``, ``CometSearchCommands`` and ``determinism.py`` red;
       reactor green; 13 of 14 controls green and ``e2e`` 48 of 50, then 50
       of 50 on a rerun (see 4c); matrix and determinism GREEN against the
       unchanged goldens.
   * - 4
     - Accepted
     - **Residue B**, two rounds. The staged probe's refusal carries the
       exit status; a failed install's reason survives a restart;
       ``CometCapabilityProbe`` owns no workspace in ``/tmp``;
       ``SecretToolCredentialStore`` cancels on interrupt;
       ``ZipArchiveReader`` refuses lengths past the directory; the Windows
       manifest row for Comet 2026.02.2 lists its runtime libraries, held to
       the binary's import table by a test; fifteen GUI test classes no
       longer read the machine's application-data folder; the Provenance
       selector fixed over a shared ``CommittedChoice``. Eight injections
       red; reactor green; 14 controls green; matrix GREEN.
   * - 4c
     - Accepted
     - **A lost Install press.** One ``e2e`` run in five was red in
       ``NetworkUnavailableUiTest``. Cause in the product: a row disabling
       the action that holds the focus made JavaFX move the focus and
       scroll the list in the next frame. Fixed in ``ToolManagerPane``;
       reproduced 4 of 5 at a 4 Hz pulse on the old code, 0 of 5 after.
       Injection red; reactor green; 14 controls green.
   * - 5a
     - **PARTIAL**
     - **The seams, first half.** See the next section.

Unit 5a -- what landed, what did not, and why
=============================================

**Landed** (``e88e440``, ``6a2f7fc``, ``1984599``, ``581a659``): the
real-binary tests of ``cometgui-tools`` (7 classes) and
``cometgui-params-comet`` (6 classes), and one typed value in
``cometgui-domain``, search **a cut of the committed FASTA**: its first 500
records marked ``identified`` in ``accessions.tsv`` (392,463 bytes, SHA-256
``c12a0261...088e``; I recomputed the cut and its digest independently and
they agree). The six committed index headers, both ``SHA256SUMS`` and every
pinned count were taken again from both Comet releases (the table is in the
work log and in ``docs/developer/test_fixtures.rst``,
``dev-test-fixtures-moved``); the 42 validation verdicts were run again and
none changed; no bound was changed. ``verify-test-gates.sh``'s sandbox
carries ``fixtures/``; ``verify-param-gates.sh`` checks for the file. The
moved classes got no slower (tools 65.9 to 61.3 s, params-comet 15.3 to
12.2 s, the agent's figures).

**What the orchestrator saw of what landed** (the work log, *Unit 5a*):
three injections into production code the moved tests exercise, each red
(``PinReader`` counting decoys twice, ``CometIndexHeaderReader`` one peptide
too many, ``FastaDecoyRule`` one decoy entry too many); the reactor
``verify`` green in 52 min 36 s, 0 failures; sixteen controls, 15 green at
their floors (``tests`` 68, ``params`` 109, ``e2e`` 50 among them) and
``hardening`` red on its control C because I ran the ``verify`` beside it --
rerun alone, 35 of 35. Not shown by anyone: the ``tests`` control red
without the ``fixtures/`` copy in its sandbox.

**Not landed:** everything behind ``RealComet.subset`` (16 workflow classes
and the workflow's ``IndexHeaders``) and ``RealSearch.subset`` (10
application classes), with the three harness lists that follow them
(``percolator``, ``provenanceui``, ``workflow``). They still search the
whole proteome's first 1,000 records and still pass. The agent's unapplied
edits for them are in ``scratch/p16/u5a/patches/``.

**Why it stopped -- two findings, both for tier 1.**

#. **The cut is over-filtered in kind.** No "first N records" of the
   committed file met the tests' bounds, their time and a steady Percolator
   together (first 1,000: Percolator 22 s, twice; first 1,000 background
   records: Percolator exits 1; first 250: a bound of more than 3,000 PSMs
   missed). The first 500 identified records do. Choosing the cut was this
   tier's to do, by measured time, and I accept the agent's choice for the
   two modules it moved: those tests check that the adapters read what the
   tools wrote, not that a search is statistically sound. **Tier 1 should
   know** that a cut of identified proteins alone is what the owner's
   trimming step warned against for the fixture as a whole; here it is a
   cut for adapter tests, and the fixture itself is unchanged.
#. **The Limelight converter refuses a five-result run of any FASTA that
   holds** ``P38159`` **or** ``Q96E39`` (records 1,313 and 2,548 of the
   committed file): at scan 11483 of K562_3 Comet reports one peptide
   twice and converter v2.8.1 stops. On the cut, the workflow's
   ``RealLimelightConversionTest``, ``RealLimelightCompatibleRerunTest`` and
   ``RealIdentifiersTest.theEarlierRunIsStillConverted`` are refused; the
   application's Limelight tests search the same input. They pass today
   only because the proteome's first 1,000 records hold neither protein.
   **This is Phase 14's open finding E5 reached by the tests themselves**,
   and it is why the second half was not dispatched: the ways through are
   to search with one result per spectrum in the tests that convert (which
   changes what they exercise), to cut around the two proteins (which hides
   the defect), or to settle E5 in the product (a product decision). None
   is a unit agent's or this tier's to choose.

Gate items
==========

.. list-table::
   :header-rows: 1
   :widths: 6 16 78

   * - Item
     - Result
     - State at this pause
   * - 1
     - Not started
     - Units 12 and 13. The strict build passes on the tree as it is.
   * - 2
     - Not started
     - Unit 16. The six "planned, phase 15" entries stand.
   * - 3
     - Not started
     - Units 8 to 10.
   * - 4
     - Not started
     - Units 8, 9 and 14. Two data files are committed with their
       attribution and wait for the licence audit.
   * - 5
     - Not assessed
     - ``D-001`` is decided; the audit that records it is unit 14.
   * - 6
     - Not started
     - Unit 15. Nothing prepared; no finding exists. Two items are noted
       for its keyboard checklist (unit 4c).
   * - 7
     - Not started
     - Units 9 and 16. One intermittent red in a release-critical test was
       found and fixed at its cause (unit 4c); the quarantine register is
       still empty.
   * - 8
     - **Partial**
     - The trimmed FASTA exists; its acceptance check passes, was seen red
       on an over-filtered FASTA, and its floors are confirmed. Two of five
       modules' real-binary tests read a cut of it. **Not done:** the
       workflow and application tests (5a's second half), the cancel tests
       (5b), Phase 00's outputs (5c), the goldens and the single fixture
       (5d), the proof that nothing reads the whole proteome (5e), the CI
       jobs (7), which are still stubs that exit 70.
   * - 9
     - **Partial**
     - Step 1 only: Comet on a Windows runner reads the file (unit 1). The
       smoke test through the product is unit 11.

Pushed branches and runner runs
===============================

One branch and one run, both the first orchestrator's. **The second
orchestrator pushed nothing**, and no runner run is in flight.

* ``phase16/raw-trial-1`` at ``25abc52`` (``6dae9f5`` plus one commit adding
  ``.github/workflows/phase16-raw-trial.yml``). It stays on ``origin``.
* Run ``43150059739``, workflow ``phase16-raw-trial``, job
  ``130956861567``: success, 2026-11-12 03:43 to 03:44 UTC.

``main`` is tier 1's to push.

State on disk outside git
=========================

All under ignored directories.

Needed by a resume:

* ``scratch/fixture/`` -- the two K562 mzML files and the whole proteome.
  The workflow and application tests still read the proteome's first 1,000
  records from it; ``fixture-fasta.sh verify --source`` rebuilds from it.
* ``scratch/phase05/artefacts``, ``scratch/phase06/artefacts``,
  ``scratch/percolator/3.09``, ``scratch/scientific-path``,
  ``scratch/limelight-upload-spike/artefacts`` -- unchanged.
* ``_build/m2repo`` -- Maven's repository; every check ran offline.
* ``scratch/p16/orch/unit-standing.txt`` and ``scratch/p16/orch/briefs/``
  (``u3``, ``u3b``, ``u4``, ``u4r``, ``u4c``, ``u5a``, ``u5b``, ``u6``) and
  ``_build/p16-orch/briefs/u5c.txt`` -- what each unit agent was or would be
  given. Their substance is in the work log (*How the remaining units are
  briefed*), so their loss costs wording, not content.
* ``scratch/p16/u5a/patches/`` -- the 5a agent's unapplied workflow and
  application seam edits; ``scratch/p16/u5a/measure/`` -- the scripts its
  pinned numbers came from; ``_build/p16u5a/report-draft.txt`` -- its
  report.
* ``scratch/p16/u3/item-B-investigation.txt`` -- the record behind unit 3b.

Evidence, not needed: ``_build/p16-orch/u3``, ``u3b``, ``u4``, ``u4c``,
``u5a`` (my runs and injections, among them the red ``e2e`` run of
2026-11-13, ``u3b/e2e-red.log``); ``_build/p16u3`` .. ``_build/p16u5a`` (the
agents' logs); ``scratch/p16/u*`` (their working files);
``scratch/p16/tier1/`` is tier 1's.

**Nothing is left uncommitted in the tree, and no injection is in place**
(``git status`` empty; no ``INJECTION-IN-PROGRESS.txt`` under ``_build/``).

Decisions encountered
=====================

No ``D-`` item was answered by this tier. ``D-020`` was decided by the
owner (option A) while unit 3 ran, and the order went back to P16-3's.
Design decisions P16-1 to P16-10 are in the work log. **Tier 1 should look
at:**

* **P16-8** -- unit 5 split into 5a to 5e within the four rulings.
* **P16-9** -- the determinism tolerance's seven "run's own directory"
  fields removed with the identifier change.
* **P16-10** -- the determinism grader's tie key repaired (``git show
  0b18c18 -- scripts/matrix/determinism.py``). Stricter than before; it
  touches a check tier 1 signed off in Phase 15.
* **Unit 3b's reading of** ``R-CMT-03`` **and** ``R-PROC-04``: Comet now
  runs in ``outputs/comet`` inside the run with a bare ``-N``; the rules
  hold as written and no amendment was asked for.

Escalated to tier 1
===================

#. **Unit 5a's finding 2** (above): how the tests that convert for
   Limelight are to stand on the committed FASTA, given E5. The second half
   of 5a waits on it.
#. **Unit 5a's finding 1**: the cut of identified records, accepted by this
   tier for the adapter tests; say if it should not stand.
#. **A keyboard focus with no visible ring** rests on a Tool Manager row's
   state label after an install ends (unit 4c's fix). Whether that is
   acceptable is a person's judgement (``AC-UX``); it is listed for unit 15.
#. **Documents this tier may not edit:** ``STATUS.rst``'s Phase 15 residue
   list still names its items as open, and its line that
   ``KeyboardOnlyNavigationUiTest`` fails beside an installed Comet was a
   prediction (the test passed there; it was unisolated). The specification
   has no ``R-INS`` rule although documents cite one.
#. **Not in any residue list:** the Limelight XML's ``conversion_program
   arguments`` attribute carries the run's absolute paths, whatever PSM
   identifiers hold.
#. **A documentation duty from** ``D-020`` **not yet discharged:**
   ``docs/developer/test_fixtures.rst`` still says the warning is put to
   tier 1. It is placed in unit 5d (that page), 5e (``testing.rst``) and 12
   (the user pages); none has run.
#. **Unverified here:** unit 4's replace-on-write of a failed install's
   reason on Windows and macOS (for units 9 and 10).

Surprises
=========

* **A unit was accepted with** ``e2e`` **red.** The end-to-end classes are
  opt-in, so the reactor ``verify`` does not run them, and the harness
  script names none of the interface's files. From unit 4 on, a change to
  the interface, the engine or what a run writes is signed off with ``e2e``
  and every section harness.
* **Fixing the residue found four more defects**, each in code the residue
  list did not name (above, *In one paragraph*).
* **A grader could not see what it compared.** While identifiers began with
  a path the determinism grader's tie key held no scan.
* **A rare red was a real product defect.** One run in five; reproduced only
  by slowing the frame rate.
* **The committed FASTA makes the tests meet E5.** The old input avoided it
  by chance.
* **Percolator with one result per spectrum is slower and unsteady** on any
  input that identifies anything (2.5 to 13 s on the cut; the agent's
  figures). It will bear on the Limelight tests whatever is ruled.
* **A reactor** ``verify`` **beside the** ``hardening`` **control fails
  it**: its control C sees ``cometgui-*/target`` change. My doing, once;
  the standing text for unit agents now forbids it.
* **Two documentation builds at once break each other** (a ``ThemeError``
  from a file removed under the other): tier 1's and mine collided once on
  2026-11-13; mine was run again and passed.
* **A foreground command is moved to the background after 180 seconds**;
  an orchestrator waits in shorter calls.

First thing the next agent should do
====================================

**Tier 1:** record the pause; rule on 5a's two findings (the second
decides how 5a is finished); read P16-10. Nothing here needs a full build.

**The resuming phase orchestrator:** read the brief, then the work log from
*Current state* down. Confirm ``git status`` is clean, no
``INJECTION-IN-PROGRESS.txt`` exists under ``_build/``, and
``scratch/fixture`` is present. Then, **once tier 1 has ruled on finding
2**, dispatch one fresh agent for the rest of 5a (the workflow and
application seams, from ``scratch/p16/u5a/patches/`` as a starting point,
not as proof), sign it off with the reactor ``verify``, ``e2e`` and every
section harness, and go on in the work log's order: 5b, 5c, 5d, 5e, 6, 7,
then 8 to 16.
