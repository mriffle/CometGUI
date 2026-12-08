=========
Decisions
=========

:Updated: 2026-11-27 (**D-009 decided**: Michael Riffle and the
   University of Washington are the copyright holders). Before that,
   2026-11-12 (D-016 decided, option B; D-017 decided, option A;
   D-006's CI fixture decided -- the K562 pair, as it is, with a trimmed
   FASTA; D-006 part 1 amended -- small test files may be kept in the
   repository where the licence permits; D-018 raised and decided, option A;
   RAW files found, D-019 raised and decided, option A. Later the same day,
   from Phase 16's first two units: what was measured is added to D-006,
   D-018 and D-019, and D-020 is raised -- Percolator's too-few-negatives
   warning on the trimmed FASTA -- **and decided, option A: acceptable**)

Decisions an implementing agent **must not make on its own**. Each names what
it blocks, the options with their costs, and a recommendation. ``D-009`` was
raised by Phase 01 on 2026-08-29; the numbering is open-ended, and a phase that
uncovers a question only the owner can answer gets a new entry rather than a
guess. When the owner
answers, record the answer, the date and the reasoning in the entry, set its
status to ``DECIDED``, and update ``STATUS.rst``.

An agent that invents an answer here -- adds a licence, picks a dataset, points
a test at a real server -- has made an error, not a shortcut.

Status values: ``OPEN``, ``DECIDED``, ``SUPERSEDED``.

----

D-001 -- CasanovoGUI source reuse
=================================

:Status: **DECIDED 2026-08-29**
:Raised: 2026-08-28
:Blocks: nothing further; phases 01, 02 and 16 implement it
:Owner: Project owner, with the CasanovoGUI copyright holders
:Decided by: Project owner, 2026-08-29, in session with the main orchestrator

**Question.** May CometGUI be derived from ``Noble-Lab/CasanovoGUI``, and at
what cost to CometGUI's own licensing?

.. important::

   **Upstream published a licence during Phase 00.** ``Noble-Lab/CasanovoGUI``
   added **GPL-3.0** in commit *"Add GNU General Public License v3.0"*, authored
   ``2026-08-29T01:56:35Z``. The Phase 00 work unit checked the repository
   *before* that commit and correctly recorded ``license = null``; the main
   orchestrator's independent re-check at sign-off, roughly an hour later,
   found the licence present. Both observations were accurate when made.

**Facts, verified by the main orchestrator on 2026-08-29 at sign-off.**

* ``GET /repos/Noble-Lab/CasanovoGUI`` returns
  ``license.spdx_id = "GPL-3.0"``.
* ``GET /repos/Noble-Lab/CasanovoGUI/license`` returns a ``LICENSE`` blob,
  35 149 bytes, sha ``f288702d2fa16d3cdf0035b15a9fcbc552cd88e7``, whose first
  lines are the canonical *GNU GENERAL PUBLIC LICENSE, Version 3, 29 June
  2007*.
* The commit list shows ``2026-08-29T01:56:35Z  Add GNU General Public License
  v3.0`` as the most recent commit, the one before it dated 2026-08-21.

**What this changes.** The question is no longer *"may we derive at all?"* --
GPL-3.0 grants that. It is now *"do we accept GPL-3.0 on CometGUI?"*, because
GPL-3.0 is strong copyleft: a work derived from CasanovoGUI must itself be
distributed under GPL-3.0. **This converts ``D-001`` from a permission problem
into a licence-choice problem, and couples it tightly to ``D-008``.** It must
be answered together with ``D-008``, not before it.

**Options.**

#. **Derive, and license CometGUI under GPL-3.0.** Now legally available and
   costs no negotiation. *Cost:* CometGUI is GPL-3.0 for good; institutional
   or commercial redistributors who need a permissive licence are excluded,
   and any future proprietary packaging is foreclosed.
#. **Write CometGUI independently and choose its licence freely.** The
   architecture is implementable from scratch, and Phase 00 lowered this cost
   measurably: the toolchain, packaging and GUI-automation patterns
   (Liberica Full JDK 25 + ``jpackage`` app-image + TestFX with an injected
   Monocle) were all established here without reference to CasanovoGUI.
   *Cost:* the shell, packaging and installer patterns -- roughly a phase of
   work, not a project.
#. **Ask upstream for an additional permissive licence** (dual-licensing).
   *Cost:* an email and goodwill, and upstream may decline; GPL-3.0 remains
   the fallback.

**DECISION (2026-08-29). Option 1: derive from CasanovoGUI, and release
CometGUI under GPL-3.0.** The owner accepted the copyleft commitment. The
derivation prohibition in ``R-SEC-01`` is lifted: Phase 02 may reuse
CasanovoGUI source, subject to the obligations below.

**Obligations this creates, which the implementing phases must honour.**

#. **``LICENSE``** at the repository root carries the full, unmodified GNU
   General Public License version 3 text. Phase 01 places it; it is no longer
   blocked. Do not paraphrase or truncate it.
#. **Attribution to CasanovoGUI is required, not optional.** Any file derived
   from ``Noble-Lab/CasanovoGUI`` retains its copyright notices and records the
   derivation. Phase 02 owns this.
#. **Source availability.** Every recipient of a CometGUI installer must be
   able to obtain the corresponding source. Phase 16 owns the mechanism, which
   depends on the still-open publication half of ``D-008``.
#. **Third-party attribution still applies.** Apache-2.0 is compatible with
   GPL-3.0 in this direction, so Comet, Percolator and the Limelight converter
   pose no compatibility problem; but if their binaries are *redistributed*
   rather than downloaded from upstream, Apache-2.0 s4 requires notices and a
   licence copy. None of the three ships a ``NOTICE`` file, which lightens
   this. Comet's ``LICENSE`` is Apache-2.0 plus an embedded MIT section (Gygi
   Lab, 2022), also GPL-3.0-compatible. Record all of it in
   ``docs/citations.rst``.
#. **The bundled JRE is unaffected.** Liberica is GPLv2 **with the Classpath
   Exception**, which exists precisely to permit this combination. GPLv2 alone
   would have been incompatible with the Apache-2.0 dependencies; GPL-3.0 is
   not.

**Still to confirm with upstream, and cheap.** Ask the CasanovoGUI authors to
confirm the grant covers the repository's **existing history** and not only
commits after ``2026-08-29T01:56:35Z``. The repository carries a merged
outside contribution, so the party adding the ``LICENSE`` file should confirm
the grant reaches prior contributions. This is a tidying action, not a blocker;
proceed while it is outstanding.

**``AC-REL-02``.** This entry is the recorded human sign-off for the licensing
criterion, per ``ONBOARDING.rst``'s finished condition. Phase 16's licence
audit still runs; it now verifies compliance rather than choosing a licence.

**Note on the fact table.** ``specification.rst``'s verified-facts row
"CasanovoGUI licence" and Phase 00's ``docs/feasibility/upstream-facts.rst``
both record the pre-commit ``license = null`` state. The fact-verification
script re-run at sign-off reports this row as ``CHANGED``, which is the script
working correctly.

----

D-002 -- XML-capable Percolator artefact strategy
=================================================

:Status: **DECIDED 2026-08-29**
:Raised: 2026-08-28
:Blocks: nothing further; phases 05, 09, 12, 15, 16 implement it
:Owner: Project owner, with the engineering team

**Decision.** Do not build Percolator from source. Use the most recent version
that publishes binaries for macOS, Windows and Linux *and* satisfies the XML
requirement. That version is **3.07.1** (``rel-3-07-01``, 2024-06-20).

**Verification of the decision (2026-08-29).**

* Linux: ``percolator-v3-07-linux-amd64.deb`` extracted without root and
  **executed** -- reports "Percolator version 3.07.1, Build Date Jun 20 2024";
  help lists ``-X, --xmloutput`` and ``-Z, --decoy-xml-output``. Highest
  required symbol version ``GLIBC_2.34``, so it runs on RHEL 9, Ubuntu 22.04
  and Debian 12 -- strictly better than 3.08.0's ``GLIBC_2.38``.
* macOS: ``percolator-v3-07-osx-x86_64.pkg`` is ``xar!`` + gzip + ``070707``
  cpio, extracted without root. Contains ``./usr/local/bin/percolator``
  (64-bit Mach-O), ``percolator_out.xsd`` and ``percolator_in.xsd``, and the
  strings ``xerces``, ``xmloutput``, ``pout.xml``, ``decoy-xml-output``.
  **x86-64 only** -- see ``D-004``.
* Windows: ``percolator-v3-07.exe`` is a valid NSIS installer (firstheader
  ``0xdeadbeef``). Its payload was not decompressed here, so XML capability is
  **inferred** from the naming A/B and from size (1776 KB versus the ``noxml``
  twin's 1193 KB, +49%, matching the pattern verified directly on the other
  two platforms). **Phase 00 must confirm this on a Windows runner** before
  the manifest claims it.

**Accepted trade.** 3.07.1 predates 3.08's change of default PEP regressor to
I-splines and predates the fix for PEP values exceeding 1.0 (#394, fixed in
3.08.1 and 3.09). Carried as version advisories (``R-PERC-11``) rather than
hidden. The alternatives were a version that cannot emit XML at all, or a
source build that has been ruled out.

**What remains engineering, not decision.** Payload extraction for three
package formats (``.deb`` verified, ``.pkg`` verified, NSIS to be established
in Phase 00); installing the XSD companions with the binary; detecting and
explaining Rosetta 2 on Apple silicon.

**Phase 00 correction, 2026-08-29 -- the decision stands, its rationale does
not.** Re-deriving *latest compatible* from live upstream data returns 3.7.1
(``rel-3-07-01``) under both a strict and an optimistic rule, so the chosen
version is right. But the reasoning recorded above -- that the ``noxml``
artefacts cannot produce the XML the Limelight converter needs -- is **false
for XML output**, verified by execution:

* The 3.07.1 Linux ``noxml`` build run as ``percolator -X out.xml in.pin``
  exits 0 and writes a well-formed ``percolator_out/15`` document whose bytes
  differ from the XML-capable build's output in **two lines only**, both inside
  ``<command_line>``. Confirmed independently by the main orchestrator at
  sign-off: 200 ``<psm>`` elements from each build, ``diff`` reports 2 differing
  lines.
* ``XML_SUPPORT`` gates the **pin-XML input** path, not the pout-XML output
  path. The ``noxml`` build's own message says so: ``--xml-in`` fails with
  *"ERROR: Compiler flag XML_SUPPORT was off, you cannot use the -k flag for
  pin-format input files"*. Comet writes tab-delimited PIN, so the product
  never needs that input path.
* Consequently ``--help`` text is **identical** between the twins -- both
  advertise ``--xmloutput`` and ``--decoy-xml-output``. A capability probe that
  greps help output discriminates nothing;
  ``scripts/feasibility/probe_xml_capability.py`` currently returns *"NOT
  XML-capable"* for a binary whose XML the Limelight converter consumed.
  ``R-PERC-02`` needs a **functional** probe: run the binary with ``-X`` on a
  tiny PIN and inspect the file it writes.

What does **not** change: 3.09 genuinely cannot emit XML (executed -- no XML
flags in help, no file written), so the ceiling remains 3.08.x; and 3.08's
``GLIBC_2.38`` floor and arm64-only macOS build keep **3.07.1 the right
answer**.

**The open question this raises,** costed for the owner:

* **A -- amend the rationale only.** *Cost:* a documentation edit. The
  artefact set, the manifest and Phase 05's scope are unchanged.
* **B -- also execute the Windows check.** A developer with a Windows machine
  runs the seven-step checklist in ``docs/feasibility/windows-artefact.rst``
  against ``percolator.exe`` sha256 ``044f3957...``; *cost:* ~15 minutes of one
  person, and it closes gate item 8's first branch. A GitHub Actions
  ``windows-latest`` runner is free and repeatable but is **blocked by
  ``D-008``**, there being no remote. A cloud Windows VM is under $1/hour plus
  credentials the project does not hold. Wine was assessed and **not
  attempted**: it would prove nothing about Windows.
* **C -- act on the ``noxml`` finding and re-scope Phase 05.** If the portable
  ``noxml`` archives can feed Limelight, the NSIS and ``xar``/cpio extraction
  paths become optional, and the Windows portable ZIP needs no installer
  handling at all. *Cost:* re-scoping Phase 05, plus one execution each on
  Windows and macOS to raise those halves above inference. *Benefit:* deletes
  the most fragile code the installer was going to contain.

**This is not an agent's call.** Option C changes what the product builds.

DECISION on the open question, 2026-08-29: **option C**
--------------------------------------------------------

:Decided by: Project owner, 2026-08-29, in session with the main orchestrator

**The product obtains Percolator from the portable ``noxml`` archives.** The
selected version is unchanged -- 3.07.1 remains the answer *latest compatible*
returns for a Limelight-enabled run -- but the artefact the installer fetches
changes from the operating-system package to the portable zip, on all three
tier-1 platforms.

**Why.** The premise that made package-payload extraction necessary is false.
``XML_SUPPORT`` gates the pin-XML **reader** (``--xml-in``), which Comet never
produces and the product never uses; the pout-XML **writer** is present in
every published 3.05--3.08 artefact, both twins, all three platforms, proven by
execution on Linux and by writer-literal byte markers elsewhere. A portable zip
needs no administrative rights, no installer execution and no payload
extraction anywhere.

**What this deletes.** Phase 05 does **not** implement ``NSIS_PAYLOAD`` and
does not extract the macOS ``.pkg`` for the binary. That was the most fragile
code the installer was going to contain, and it is now unwritten rather than
written and maintained.

**What this costs, carried explicitly rather than discovered in phase 05.**

#. **No portable archive ships an XSD.** Every portable zip upstream
   publishes -- Linux, macOS and Windows, 3.06.5 through 3.09 -- contains
   exactly one member: the bare executable. ``R-TOOL-02`` requires the XSD
   companions, so they come from the matching ``noxml`` ``.deb`` (Linux) or
   ``.pkg`` (macOS) as a second small download, using extraction code phase 00
   already proved and signed off. ``DEB_PAYLOAD`` and ``PKG_PAYLOAD`` therefore
   survive in ``R-TOOL-01``; ``NSIS_PAYLOAD`` does not. Vendoring the two XSDs
   in the repository would remove that download but is a redistribution
   question, which is **not decided** and which no agent may settle.
#. **The Windows portable zip is the bare ``percolator.exe`` and needs a
   Visual C++ runtime** -- ``MSVCP140.dll``, ``VCRUNTIME140.dll``,
   ``VCRUNTIME140_1.dll``, ``VCOMP140.DLL``. The NSIS installer ships nine such
   DLLs beside the binary; the zip ships none. Phase 05 must declare the
   runtime as a companion requirement and report its absence as a **loader**
   failure naming the DLL (``R-PLAT-03``), never as "not XML-capable". The NSIS
   installer's ``percolator.exe`` is byte-identical to the zip's (sha256
   ``b9d9bbe82bc4...f059f``, 707072 bytes), so extracting the DLLs from it is
   the fallback if shipping or requiring the redistributable proves
   unacceptable.
#. **The inference gap is unchanged.** No Windows or macOS Percolator binary
   has been executed anywhere in this project. Option C does not close that and
   was not chosen as if it did; it removes code, not uncertainty. Phases 05, 09
   and 15 must treat capability as probed on the host at runtime.

**Consequential edits made by the main orchestrator on taking this decision:**
``specification.rst`` revision 7 (the artefact section rewritten, ``R-TOOL-01``,
``R-TOOL-02`` and ``R-PERC-02`` amended), ``phases/PHASE-05-tool-registry.rst``
re-scoped, ``phases/index.rst`` and ``STATUS.rst`` updated.

----

Original analysis, retained
---------------------------

**Question.** The product's policy is to use the **latest compatible**
Percolator. How does CometGUI obtain that version -- one that can emit the XML
the Limelight converter requires -- on each tier-1 platform, without
administrative rights?

**Facts.** Verified 2026-08-28 from the upstream release assets:

* **The latest compatible version is 3.08.1** (tag ``rel-3-08-01``,
  2025-07-08), whose one commit fixes a PEP-greater-than-1.0 bug. It is a tag
  with no GitHub release: **no published binary exists for it on any
  platform**.
* Percolator 3.09 removed XML/XSD I/O (stated verbatim in its release notes),
  so no version newer than 3.08.1 can serve the Limelight path.
* XML has always been opt-in at build time:
  ``option(XML_SUPPORT ... OFF)``, pulling in Xerces-C and XSD. Upstream's
  ``noxml`` artefacts are just the default build. The option and its code are
  gone in 3.09.
* The Limelight converter still hard-requires Percolator XML -- its README and
  ``--help`` both say so -- and has had no substantive change since before the
  removal. There is no converter version that unblocks 3.09.
* Bioconda is not a way out: its Percolator package is deliberately built
  without the XSD/Xerces path and skips macOS entirely.
* ``rel-3-08`` publishes exactly five assets. The only XML-capable one is
  ``percolator-v3-08-linux-amd64.deb``. The macOS and Windows portable archives
  are ``percolator-noxml-*``.
* Every portable archive Percolator publishes, in every release inspected, is a
  ``noxml`` build. XML-capable builds are OS packages (``.deb``, ``.rpm``,
  ``.pkg``, installer ``.exe``).
* The 3.08 ``.deb`` extracts without root -- confirmed by extracting it -- but
  its binary requires ``GLIBC_2.38`` and ``GLIBCXX_3.4.32`` and fails to load
  on a glibc 2.36 host. That excludes Ubuntu 22.04, Debian 12 and RHEL 9.
* The newest XML-capable Windows and macOS builds are from ``rel-3-07-01``
  (2024): an installer ``.exe`` and an x86-64 ``.pkg``.

**Options.**

#. **Build it (``rel-3-08-01`` with ``-DXML_SUPPORT=ON``).** Percolator is
   Apache-2.0, so redistribution is permitted. Build in CometGUI CI for each
   tier-1 platform, statically linked or against an old glibc, publish as
   CometGUI release artefacts with checksums, register as ``project-built``.
   *Cost:* a Xerces-C/XSD build on three platforms plus maintenance.
   *Benefit:* the **only** option that delivers the latest compatible version
   at all; it also covers Windows and macOS and removes the glibc floor.
#. **Package-payload extraction.** Extract the upstream ``.deb``/``.rpm``/
   ``.pkg`` payloads in-process. *Cost:* modest for ``.deb`` (verified feasible
   in pure JDK code); harder for ``.pkg``; Windows' XML-capable artefact is an
   installer, so it does not solve Windows. *Ceiling:* 3.08.0 -- one release
   behind latest compatible, carrying the PEP-greater-than-1.0 defect -- and it
   inherits the glibc 2.38 floor.
#. **Older XML-capable version where nothing else exists.** 3.07.1 on Windows
   and macOS. *Cost:* installer extraction, macOS x86-64 only, and a two-year-
   old Percolator on two platforms.
#. **Platform-scoped feature.** Limelight conversion Linux-first, documented as
   such; local-binary registration elsewhere. *Cost:* the zero-manual-install
   promise is not met for Limelight on two platforms.

**Recommendation.** **Option 1**, because the instruction to use the latest
compatible Percolator cannot be satisfied any other way -- 3.08.1 has no binary
to download on any platform, so the choice is to build it or to ship something
older. Option 4 remains the honest interim state for platforms where the build
is not yet done: the UI says the Limelight path is unavailable there rather
than pretending. Options 2 and 3 are worth taking only as a stop-gap on a
single platform, and both mean shipping a Percolator with a known invalid-PEP
defect. Do not build the manifest or the UI around "3.08 means XML"; version
selection is computed from probed capability (``R-PERC-02``).

----

D-003 -- Managed Percolator version/platform coverage
=====================================================

:Status: **DECIDED 2026-08-30** -- carry three versions; let the probe decide
   each platform
:Raised: 2026-08-28 (carried from specification revision 1)
:Blocks: nothing further; Phases 05, 09 and 15 implement it
:Owner: Project owner
:Decided by: Project owner, 2026-08-30, accepting the main orchestrator's
   recommendation

**Question.** Beyond 3.07.1, which Percolator version and platform pairs does
the product offer as managed one-click installs?

**DECISION. Three versions are carried in the manifest.**

.. list-table::
   :header-rows: 1
   :widths: 14 26 60

   * - Version
     - Role
     - Why it is carried
   * - **3.07.1**
     - Default for a Limelight-enabled run
     - The newest release whose artefacts can write pout XML on all three
       tier-1 platforms. ``GLIBC_2.34`` on Linux. Already settled by
       ``D-002``.
   * - **3.09**
     - Current, for runs that do not need Limelight
     - The newest release. It cannot write pout XML at all -- verified by
       execution -- so it is never eligible for the Limelight path, but it is
       the right default for rescoring and results.
   * - **3.06.5**
     - Reach
     - Its ``noxml-linux-portable.zip`` requires only ``GLIBC_2.14``, the
       lowest floor found anywhere in the release history. It reaches older
       institutional Linux machines that 3.07.1's ``GLIBC_2.34`` excludes,
       which matters for a tool scientists run on whatever hardware the lab
       has.

**The set is an intent, not a promise per platform.** ``R-PERC-01`` already
governs: no version/platform pair is offered as a managed install unless a
verified artefact exists in the manifest **and** its post-install runtime probe
has passed on that platform. The three versions above say what the project
tries to offer; the probe says what it actually offers on the machine in front
of the user.

**Where that bites, from Phase 00's own findings -- do not let this surprise
Phase 05.**

* **3.09 on Linux is awkward and may end up unoffered.** It publishes **no
  Linux portable archive at all**. Its ``.deb`` requires ``GLIBC_2.38``, which
  excludes RHEL 9, Ubuntu 22.04 and Debian 12. Its ``.rpm`` has a
  ``GLIBC_2.14`` floor but needs Boost shared libraries it does not ship -- the
  extracted binary failed to load here with ``libboost_filesystem.so.1.66.0:
  cannot open shared object file`` and ran only once Boost 1.66 was supplied.
  Offering 3.09 on Linux therefore means either a glibc-2.38 host or solving
  the Boost dependency, and if neither holds the honest outcome is that Linux
  gets no 3.09 entry.
* **3.09 on macOS is arm64-only with a macOS 15.0 floor**, so it reaches
  *fewer* Macs than 3.07.1 x86-64 under Rosetta 2.
* **3.06.5 carries its own advisories.** It is two release lines old; known
  3.06-era behaviour around peptide protein IDs must be carried as a version
  advisory (``R-PERC-11``), not hidden. It is offered for reach, not
  recommended as a default.

**Populate the matrix from the functional probe, never from artefact names.**
This is not a style preference. Phase 00 proved the names lie: the ``noxml``
builds emit pout XML, both twins print identical ``--help``, and a probe that
greps for ``-X`` reports the wrong answer on a binary whose XML the Limelight
converter consumed. ``docs/platform_support.rst`` (``R-DOC-06``) publishes the
resulting matrix -- managed, local-binary-only, or unsupported -- per pair, and
CI does not test pairs the product does not offer.

----

D-004 -- macOS architecture policy
==================================

:Status: **DECIDED 2026-08-29**, as a consequence of ``D-002``
:Raised: 2026-08-28
:Blocks: nothing further; phases 05 and 16 implement it
:Owner: Project owner

**Decision.** The Percolator stage runs under **Rosetta 2** on Apple silicon.
Ruling out source builds leaves no ``arm64`` XML-capable Percolator: the only
XML-capable macOS artefact for 3.07.1 is ``osx-x86_64``. Comet still runs
natively (it publishes an ``aarch64`` macOS build), so only the Percolator
stage is translated. The application shall detect Apple silicon, verify Rosetta
2 is present before the stage runs, and explain the requirement rather than
failing with an exec-format error.

**Question.** On Apple silicon, how does the Percolator stage run?

**Facts.** Comet publishes native ``aarch64`` and ``x86-64`` macOS builds.
*Corrected 2026-10-05: false.* ``comet.macos.exe`` is arm64 like
``comet.aarch64.macos.exe`` (Mach-O CPU type ``0x0100000C``) in 2026.02.2 and
2026.03.0 alike. Nothing in this decision changes for Apple silicon; Intel
Macs are ``D-011``.
Percolator's XML-capable macOS artefacts are ``x86-64`` only; its 3.09 portable
macOS archive is not XML-capable.

**Options.** Require Rosetta 2 for the Percolator stage; ship a project-built
``arm64`` Percolator (a subset of ``D-002`` option 1); or scope the Limelight
path off macOS for release 1.

**Recommendation.** Decide together with ``D-002``; they share an answer.

----

D-005 -- PDV integration level
==============================

:Status: **DECIDED 2026-08-30** -- enhanced control mode, reached by generating
   mzTab from Comet + Percolator results
:Raised: 2026-08-28
:Blocks: nothing further; Phase 11 implements it
:Owner: Project owner
:Decided by: Project owner, 2026-08-30, after the main orchestrator inspected
   ``Noble-Lab/CasanovoGUI``

**Question.** Baseline open-in-PDV, or drive PDV so that selecting a PSM shows
its spectrum?

**DECISION. Drive PDV properly, as CasanovoGUI does, and build the mzTab
converter that makes it possible.** The owner: *"I want to drive PDV properly,
like CasanovoGUI does. If you need to make a mzTab converter for
comet+percolator results, do it. That will be a bit of a lift with its own
tests. It is essential this is accurate and true to the original results."*

**What the CasanovoGUI inspection established**, and it changed the shape of
this decision. That project drives PDV in production through
``PdvLauncher.java`` and ``PdvController.java``: the controller keeps a map of
*mzTab path to running PDV instance*, reserves an ephemeral loopback port,
polls ``/ready``, and sends a debounced ``/select?ref=<spectra_ref>`` when the
user clicks a peptide. Every launch is::

    java -jar PDV.jar denovo-gui --mztab <f> --spectrum <f> --port <n> [--hide-psm-table]

Their launcher has **no pepXML or mzID path at all**. So the control server is
real and proven, and the only door into it is mzTab. Casanovo emits mzTab
natively -- hence their ``MzTabScores.java`` -- and Comet plus Percolator does
not. That is the entire gap, and it is closable by generating the mzTab
ourselves.

**Why this beats both options the specification previously offered.** Revision 7
contemplated either a baseline-only integration or *a PDV fork* carrying a
database-search launcher. The mzTab route needs **no fork** -- so no divergent
binary to checksum, maintain and upstream -- and puts **no upstream
contribution on the critical path**, so release 1 does not wait on a third
party's schedule. It also lets CometGUI reuse CasanovoGUI's launcher and
controller wholesale, which ``D-001`` permits: what we supply is the input and
the results binding, not the machinery.

**The cost, accepted with eyes open.** An mzTab exporter is a real component
with its own test suite, and the owner said so when choosing it. The governing
constraint is fidelity, written into ``R-PDV-03`` as a falsifiable gate:
completeness and uniqueness asserted on both sides; values transcribed rather
than recomputed; a field mzTab wants and the source lacks left explicitly null
rather than defaulted or invented; modifications compared as parsed values
including position and mass; and export failing loudly, naming the PSM, if
anything cannot be represented faithfully. A partial mzTab presented as
complete is precisely the failure this rule exists to prevent.

**The landmine, named in advance.** ``spectra_ref`` must resolve to the spectrum
that actually produced the PSM. Phase 00 established that PDV, through
``msftbx``, numbers spectra by **1-based file position** while pepXML carries
the **instrument scan number**, and the two diverge for any scan-range subset --
this is exactly why PDV exited 0 having written nothing during Phase 00. A test
run on a file where the two orderings coincide proves nothing; ``R-PDV-03``
requires one where they differ.

**Sequencing Phase 11 should honour.** Spike the import first: prove PDV's
``MztabImport`` accepts an mzTab CometGUI generates rather than Casanovo's,
before building the exporter out. If it does not, the route needs rethinking,
and that is far cheaper to learn in a day than after the fidelity suite is
written. Build the baseline (open-in-PDV, CLI figures) alongside it, since it
satisfies four gate items independently.

**Unchanged from the original recommendation:** do not fork PDV, and never
automate screen coordinates -- in production or in tests.

**Recorded in:** specification revision 8 (``R-PDV-02``..``R-PDV-05``,
``AC-VIS-04``, ``AC-VIS-05``) and ``phases/PHASE-11-pdv.rst``.

----

D-006 -- Test fixture data and licensing
========================================

:Status: **DECIDED** -- the local-testing fixture delegated 2026-08-30; the
   CI spectra decided 2026-11-12 (the same two K562 files) with a trimmed
   FASTA; **part 1 amended 2026-11-12**: small test files may be kept in the
   repository where no licence is violated. **Wired into CI 2026-11-29**
   (Phase 16 unit 7b): the nightly large-dataset, determinism, performance
   and fixture-acceptance jobs fetch the two spectra by checksum, and the
   trimmed FASTA is committed under ``fixtures/``. First green on a hosted
   runner: run 46249984063, branch ``phase16/fixture-ci-1``. The Thermo
   RAW fixture is ``D-019``'s (decided 2026-11-12)
:Raised: 2026-08-28
:Blocks: Phases 00, 14, 16
:Owner: Project owner

**Question.** Which spectra and FASTA are the project's fixtures, under what
licence, vendored or fetched?

**Constraints.** Fixtures must be small enough to run in CI, real enough to
produce both target and decoy PIN rows, redistributable in a public repository
or fetchable reproducibly by checksum, and stable for the life of the goldens.
At least two spectrum files are needed to exercise the multi-file run model.

**Recommendation.** Prefer a small, explicitly licensed public dataset,
fetched by checksum rather than vendored, with the licence recorded in
``docs/citations.rst``.

**DECISION (2026-08-30), in three parts.**

#. **CometGUI does not redistribute spectrum or FASTA data.** The owner:
   *"We won't be redistributing the data in this project."* This removes the
   constraint the whole decision turned on. Phase 00 found the licence risk in
   every candidate was **vendoring**, never use: of the Crux spectra it wrote
   that "using them, and fetching them by checksum, is not in any practical
   doubt", and that only vendoring rested on an undocumented right. With
   redistribution off the table, that risk does not arise.

#. **The local-testing fixture is the implementer's choice**, delegated by the
   owner: *"for now, use whatever dataset you think is appropriate for local
   testing."* Recorded below, so it is a documented choice rather than a
   silent one.

#. **The CI fixture set is deferred, deliberately.** The owner intends "a
   trimmed down DDA set of mzML files that we can use to do automated testing
   via CI later" but declined to decide it now. **That half of ``D-006`` stays
   OPEN** and Phase 14 must not treat the local fixture below as if it were
   the CI fixture.

**The local fixture chosen under that delegation.** The input Phase 00 already
proved the whole scientific path with, unchanged:

.. list-table::
   :header-rows: 1
   :widths: 30 70

   * - File
     - Provenance
   * - ``20100614_Velos1_TaGe_SA_K562_3.mzML``
     - ``crux-toolkit/crux-toolkit``, ``test/smoke-tests/``, pinned at commit
       ``fc6335cc817c8629aac07c27f2ab4584ba10930f``. Human K562, LTQ Orbitrap
       Velos, DDA, HCD.
   * - ``20100614_Velos1_TaGe_SA_K562_4.mzML``
     - The same, and a second file so the multi-file run model is exercised.
   * - ``UP000005640_9606.fasta``
     - UniProt human reference proteome, 20 652 records, CC BY 4.0.

**Why this one.** It is the only candidate whose sole objection was
redistribution, and it produces the strongest search of the six -- Phase 00 took
it end to end to a 12.8 MB schema-valid Limelight XML with 3897 PSMs and 2985
reported peptides. The CC0 PRIDE alternative is licence-cleaner but pTyr
enriched, so a plain tryptic search finds little and the end-to-end test proves
correspondingly less. There is also a pleasing alignment: Crux is University of
Washington code from the same group as Comet.

**Conditions this choice carries, none optional.**

* **Fetched by checksum into gitignored ``scratch/``, never committed.** The
  moment a spectrum file is committed, this becomes a redistribution decision
  again and the owner's answer above no longer covers it.
* **The UniProt URL is not immutable** -- it is served from
  ``current_release/`` and the checksum changes at each UniProt release. The
  fetcher must fail loudly on a checksum mismatch rather than silently taking
  the new file.
* **Guard the CRLF corruption.** Phase 00 found these very mzML files arrive
  CRLF-corrupted, and Comet then exits **249** with ``parseOffset() 2: Syntax
  error parsing XML``. The corruption is provable against each file's own
  ``<fileChecksum>`` and ``<indexListOffset>``, and
  ``scripts/feasibility/run_scientific_path.sh`` already repairs a copy and
  refuses to proceed unless both invariants hold. Any phase that ingests
  indexed mzML needs the same defence.
* **Phase 16's licence audit still records what the tests fetch**, with URL,
  licence and checksum. Not redistributing lightens the obligation; it does
  not remove the need to say where the data came from.

**DECISION (2026-11-12), the CI half.** The owner: *"yes, use the K562 pair
as the CI fixture."* The two mzML files in the table above are the CI
spectra, unchanged and unfiltered. The owner had first asked about cutting a
smaller set with ``mriffle/miller-mzml-filterer``; tier 1 reported that these
files are already an excerpt (1,338 MS2 scans, 20.5 MB together, about 1,026
PSMs at 1% FDR, a search of a few seconds), so there is nothing worth
trimming, and the owner chose them as they are. Part 3 above is closed by
this.

What follows from it, and what it does not settle:

* **Every condition of the local fixture carries over to CI unchanged.** The
  files are fetched by checksum from the pinned ``crux-toolkit`` commit into
  the job's workspace, never committed and never cached into the repository;
  the CRLF defence applies on the runner as it does here.
* **Not implemented.** The project was paused when this was answered. The
  nightly jobs that name ``D-006`` still exit 70, and wiring the fetch into
  them is work for the Phase 16 brief. The nightly stays red until then.
* **The reviewed goldens should apply as they are**, because they are keyed
  by the fixture's digest and the fixture is the same -- *provided the FASTA
  is byte-identical too*. That is to be shown on a runner, not assumed.
* **The FASTA is not the whole proteome.** The owner, later on 2026-11-12:
  *"We shouldn't use a FASTA for the whole proteome, it's unnecessarily
  large. Add to phase 16 a step to get the FASTA and suitably filter it for
  our data, so that our CI will still run successfully, but not with an
  overly large FASTA."* The step is written into
  ``phases/PHASE-16-release.rst`` (*The CI fixture*). It replaces the FASTA
  in the table above for local testing and CI alike, so the fixture's digest
  changes and every golden is regenerated once, with its review record.
* **Where the trimmed FASTA is kept is** ``D-018``, decided the same day:
  it is committed. The whole proteome is served from ``current_release/``,
  whose bytes change at every UniProt release, after which a pinned checksum
  can no longer be fetched at all; a trimmed file made from it needs a home
  that does not move. *Corrected by measurement, Phase 16:* "at all" is
  wrong. ``current_release/`` did move (to 2026_04), but the 2026_02 bytes
  the fixture pins are still served by EMBL-EBI's archive of that release.
  The decision stands on the rest of its reasoning.
* **No Thermo RAW fixture yet.** The pair is mzML. See the amendment below
  for the owner's plan.

**AMENDMENT TO PART 1 (2026-11-12).** The owner: *"Assuming it doesn't
violate any licenses, we can host our small test mzMLs, FASTA, and RAWs in
our repository for CI purposes."* Part 1's rule against redistributing
spectrum or FASTA data no longer holds for small CI test files whose licence
permits it. It still holds for anything else. File by file:

* **The trimmed FASTA is committed** (``D-018``, option A). UniProt's licence
  is CC BY 4.0 and addresses redistribution explicitly
  (``docs/feasibility/fixture-candidates.rst``); the file carries UniProt's
  attribution and the release it was made from.
* **The two K562 mzML files stay fetched by checksum and are not committed.**
  The owner's condition is not met for them: Phase 00 found that the Crux
  repository's Apache-2.0 grant is written over Crux, and that nothing
  documents where these instrument files came from or under what terms they
  are redistributed (``fixture-candidates.rst``, *Licence -- and the caveat
  that matters*). Fetching them from the commit-pinned URL is unaffected and
  that URL does not move. Committing them needs their provenance and terms
  established first, which is the owner's to pursue, not an agent's to
  assume.
* **A RAW file is committed only if its own licence permits it**, read from
  the source for that file, never assumed from the archive it sits in.
* **Phase 16's licence audit records every data file the repository holds**,
  with its source, licence and attribution (``AC-REL-03``, a human sign-off).

**The owner's plan for a Thermo RAW fixture (2026-11-12).** Before Phase 16
starts, one agent with no other job looks for very small RAW files from a
reputable public source (ProteomeXchange, PRIDE): under 10 MB, ideally two,
one is enough, and it must give real identifications from Comet and
Percolator against a small FASTA. It was dispatched the same day and works
only under ``scratch/raw-scout/``. Comet reads RAW only on Windows, so on
this host a candidate is judged by converting it to mzML and searching that;
that Comet on Windows reads the file itself is shown later, on a runner.

* **If suitable files are found**, Phase 16 is amended to add them to CI.
* **If none is found**, the RAW part of CI is shelved, in the owner's words
  because *"we don't want tests to always fail"*, and kept on record as an
  outstanding item. Shelving means the job is taken out of the nightly and
  ``AC-TST-11`` is recorded as not met, with the reason. It never means a
  step that exits 0 having tested nothing.
* **Outcome (2026-11-12): suitable files were found.** Nine RAW files under
  10 MB, in two PRIDE projects, each give hundreds of identifications at 1%
  FDR. Phase 16 is amended (``phases/PHASE-16-release.rst``, *The Thermo RAW
  fixture*; exit gate item 9). Which file is used is ``D-019``. None is
  committed: both projects state their licence as *EBI terms of use*.
* **The filterer is not adopted.** It remains available if the owner later
  wants a fixture cut from a full-size run. If so: a selection of confident
  identifications only would leave Percolator too few decoys and poor matches
  to train on, so such a set keeps a deliberate share of both and is accepted
  only after the filtered file has itself been searched. *That prediction was
  tier 1's, and the FASTA half of it was measured in Phase 16 and is wrong
  in kind:* against the identified proteins alone Percolator still trains
  and has as many decoys; what changes is that more PSMs pass 1% and fewer
  are rejected (``docs/developer/test_fixtures.rst``). The rule that a
  filtered set is accepted only on a search of it is what caught this.

**Phase 00, 2026-08-29.** Six costed candidates with real sizes, parsed MS2
counts and licence URLs are in ``docs/feasibility/fixture-candidates.rst``.
The finding that matters: **PRIDE exposes a machine-readable per-project
``license`` field**, so "a PRIDE dataset" is not by itself a licence status --
each candidate must be checked individually. The spectra used to prove the
scientific path in this phase were an **ephemeral feasibility input**: they are
not committed, not vendored, and explicitly **not** the project's chosen
fixture. Choosing the fixture remains the owner's.

Phase 00 also produced a defence this decision should carry: **the fetched
mzML were CRLF-corrupted in transit and Comet exited 249** on them. The
corruption was proven against the files' own ``<fileChecksum>`` element. Any
fixture-fetching code must verify the checksum and fetch in binary mode.

----

D-007 -- Limelight test endpoint
================================

:Status: **DECIDED 2026-08-30** -- local fake is the default and is mandatory;
   the sandbox slot exists but has no endpoint named
:Raised: 2026-08-28
:Blocks: nothing further. Phase 12 builds the fake; Phase 14 wires the nightly
   slot. Pointing that slot at a real sandbox stays an owner input.
:Owner: Project owner
:Decided by: Project owner, 2026-08-30, accepting the main orchestrator's
   recommendation

**Question.** What do upload tests talk to?

**Constraint, unchanged and absolute.** No automated test uploads to a
production Limelight server.

**DECISION. A local fake endpoint is the default, and every run uses it.** The
suite must work offline and must never depend on a third party being up. A
**nightly sandbox run is provisioned for but not configured**: no sandbox
instance has been named, and naming one is the owner's, not an agent's. Phase
14 leaves the slot wired and skipping with a stated reason -- not silently
passing -- so that supplying a URL later is configuration rather than
authorship.

**What makes the fake credible rather than a stub.** Phase 00 established that
the Limelight converter's XSD (65 905 bytes) lives **inside the distributed
JAR**, with no standalone copy in ``limelight-import-api`` or
``limelight-core``. The fake therefore extracts that schema at build time and
**validates what it receives against the real one**. A fake that accepts
anything would test nothing; this one can reject a malformed upload for the
same reason the real server would.

**Two cautions Phase 12 inherits, both verified by execution in Phase 00.**

* **The converter's exit status is unusable as a success signal.** It exits 0
  with no arguments at all, and exits 0 on an unrecognised option; it returns 1
  only when required options are present and the files behind them are missing.
  Judge it by its output file, never by its return code.
* **Percolator's own ``percolator_out.xsd`` rejects Percolator's own output**
  -- it fixes ``majorVersion`` at ``2`` while the binary writes ``3``. That is a
  different schema from the converter's, but the lesson transfers: validate
  against a schema only after proving the schema accepts known-good output.

**If a sandbox is wanted later**, the owner supplies the URL and whatever
credentials it needs, and the credentials never reach a log, a provenance
record or an export (``R-SEC-``). Until then the absence is recorded rather
than worked around.

----

D-008 -- CometGUI licence and distribution
==========================================

:Status: **DECIDED** -- licence and tool distribution 2026-08-29, publication
   location 2026-08-30. All three parts are now answered.
:Raised: 2026-08-28
:Blocks: Phase 16, and Windows CI for phase 00's gate item 8, and gate item 6
   of phase 01. **Does not block Phase 01 from running** -- see the note under
   the open half.
:Owner: Project owner

**DECIDED -- the licence.** CometGUI is released under **GPL-3.0**, following
from ``D-001``'s decision to derive from CasanovoGUI. Phase 01 places the full
GPLv3 text at the repository root and is unblocked for that deliverable.

**DECIDED 2026-08-29 -- tool binaries are downloaded, not redistributed.**
Comet, Percolator, PDV and the Limelight converter are fetched from upstream at
install time by **pinned URL and SHA-256**, as the specification's tool-registry
design already assumed. CometGUI's release artefacts contain none of them.

*What this settles.* CometGUI does not become an Apache-2.0 redistributor of
Comet, Percolator or the converter, so s4 notice obligations do not attach to
its release artefacts; PDV's unresolved upstream ``LICENSE``/``pom.xml``
contradiction cannot become a distribution problem, only a documentation one;
and the release artefacts stay small.

*What this costs, and it is not free.* Installation requires network access,
and **an upstream deletion or a re-tagged asset breaks installation for every
new user**. ``R-TEST-08``'s nightly manifest-verification job is therefore
load-bearing rather than advisory: it is the only thing that detects the
breakage before a user does. Phase 05 must also make the failure legible --
a vanished artefact is reported as an upstream availability failure with the
URL and expected checksum, never as a corrupt download or a probe failure.
Phase 16 should record a documented recovery path for a user whose artefact has
disappeared upstream, since the project holds no copy.

*Note on ``D-002`` option C.* The two decisions were taken together and are
consistent: the portable zips chosen there are downloaded by checksum like
everything else, and no artefact this project ships contains a third-party
binary.

**DECIDED 2026-08-30 -- CometGUI is published on GitHub, in a repository the
owner controls.** The repository is ``https://github.com/mriffle/CometGUI.git``.
The owner recorded two qualifications: it **may move before release**, and it
will **always be a GitHub repository under the owner's control**.

*What this settles.* The GPL-3.0 source-availability obligation has a mechanism:
recipients of an installer can obtain the corresponding source from the public
repository (Phase 16 still implements and documents the link). The prohibition
on creating a remote is **lifted**.

*What it unblocks, and this is the whole point of answering it.* GitHub Actions
runners become available, which is the only repeatable way to close the two gate
items this decision has been holding open:

* **Phase 00 gate item 8** -- no Windows binary has ever been executed anywhere
  in this project. A ``windows-latest`` runner executes the checklist in
  ``docs/feasibility/windows-artefact.rst`` and re-runs it on every change.
* **Phase 01 gate item 6** -- no pipeline has ever run on a pull request. The
  four workflow files exist and every step is proven locally; they have simply
  never been executed by GitHub.

Read the Docs also becomes buildable, which is ``AC-DOC-01``'s second clause.

*Constraints that follow, binding on every phase.* Because the location may
change, **the URL is kept in one place rather than scattered** through scripts,
POMs and configuration. Because the history is now published, **it is never
force-pushed and never rewritten**. Neither is a matter of taste: a moved
repository with the URL hard-coded in twenty files is a day of work, and a
rewritten public history breaks every clone.

**Question.** Under what licence is CometGUI released, where is it published,
and are project-built tool binaries distributed alongside it?

**Constraints.** Constrained by ``D-001`` (derivation) and ``D-002``
(redistributed binaries). *Superseded:* while this was open there was no git
remote and no agent could add one. Both halves are now answered above.

**Recommendation, as it stood.** Decide the licence early enough for phase 01
to place the file; defer publication until ``D-001`` is resolved and the
repository has been re-read for anything that should not be public.

**Phase 00, 2026-08-29 -- this decision then blocked something concrete.** Two
couplings, both now resolved:

* **``D-001`` and ``D-008`` are now one question.** CasanovoGUI became GPL-3.0
  today. Deriving from it commits CometGUI to GPL-3.0; declining that commits
  the project to writing the shell independently. Answer them together.
* **The cheapest repeatable route to Phase 00's one unmet gate item is Windows
  CI**, and there is nowhere to run it, because there is no remote and
  creating one is this decision. A free GitHub Actions ``windows-latest``
  runner would close gate item 8 permanently and would re-run on every change;
  without a remote, the only alternatives are a person with a Windows machine
  (~15 minutes, one-off, not repeatable) or a paid cloud VM.

**PDV, by owner direction 2026-08-29: treat it as GPL-3.0.** Its licensing is
self-contradictory upstream -- ``LICENSE`` at v2.7.0 is GPL-3.0 while its
``pom.xml`` declares Apache-2.0. The owner directed that the project proceed on
the assumption that **GPL-3.0 governs**, which is the conservative reading and
is now harmless: with CometGUI itself GPL-3.0, a GPL-3.0 PDV raises no
compatibility question in either direction.

Two things this assumption does **not** do, and which Phase 16 must still
close. It does not resolve the upstream contradiction -- ask the PDV authors
which licence governs, and record the answer. And it does not licence
redistribution of PDV under Apache terms: if the project ever needs the
permissive reading (for example to relicense or to redistribute PDV inside a
non-GPL artefact), that requires the upstream answer, not this assumption. Note
the assumption is directionally safe: assuming GPL-3.0 constrains the project
*more* than the Apache reading would, so acting on it cannot create a
violation.

----

D-009 -- The copyright holder named in every source file
=========================================================

:Status: **DECIDED 2026-11-27** -- Michael Riffle and the University of
   Washington (provisional answer of 2026-08-30 superseded)
:Raised: 2026-08-29, by Phase 01, at the main orchestrator's sign-off
:Blocks: nothing yet; Phase 16 cannot complete the licence audit without it,
   and it must be settled **before any public redistribution**
:Owner: Project owner

**Question.** Whose name goes on the copyright line of every CometGUI source
file?

**What exists today.** Phase 01 placed a GPL-3.0 header on all 61 Java files,
reading ``Copyright (C) 2026 The CometGUI authors.`` That is a deliberate
placeholder, not an answer: no legal entity is named anywhere in the project.
The phase orchestrator correctly declined to substitute a name and escalated
it, which is the behaviour ``ONBOARDING.rst`` asks for.

**Why an agent may not answer it.** A copyright line asserts who owns the work.
It is a legal claim about a real person or institution, it interacts with
``D-001`` (the project is a GPL-3.0 derivative of ``Noble-Lab/CasanovoGUI``,
whose own notices must be retained in any derived file) and with ``D-008``
(source availability follows from where the work is published), and it cannot
be inferred from anything in the repository.

**Options.** Named individual author(s); an institution or laboratory; or a
project-collective form such as "The CometGUI authors" made real by a
``CONTRIBUTORS`` file that lists who that is. The third is the cheapest and is
what the placeholder already assumes -- but it is only honest once the file
exists and is accurate.

**Recommendation, as it stood.** Decide it with the ``D-008`` publication
question, since both are answered by the same fact: who is publishing this and
on whose behalf.

**DECISION (2026-08-30), provisional.** The owner directed: *"For now, just say
The CometGUI authors."* The placeholder wording therefore becomes the answer,
unchanged, on every source file.

**What "for now" means, and why it is recorded rather than smoothed over.** This
is a deliberate deferral, not a settled legal position. The owner's git identity
is ``Michael Riffle <mriffle@uw.edu>``, and work carried out at a university
often carries an institutional copyright claim. That question is untouched. It
is free to answer today and tedious later -- retrofitting an institutional line
across every source file once there are hundreds of them is real work -- so
**Phase 16 must put this back to the owner before any public release** rather
than treating the placeholder as settled.

**What this does not authorise.** No agent substitutes a personal or
institutional name on the strength of this entry. The wording stays exactly
``Copyright (C) 2026 The CometGUI authors.`` until the owner says otherwise.

**DECISION (2026-11-27), final.** Put back to the owner by tier 1 during
Phase 16, with the University of Washington's possible claim named. The owner
answered: *"Use Michael Riffle and the University of Washington as the
copyright holders."* The line on every CometGUI source file becomes::

    Copyright (C) 2026 Michael Riffle and the University of Washington

with CasanovoGUI's own notices kept wherever a file derives from it
(``D-001``). Phase 16 makes the change in its licence-audit unit: every source
file's header, every check that holds the header to the old wording (each
changed to the new wording, never loosened to accept either), and every other
place that names the holder -- packaging metadata, the About text, the
documentation's copyright setting, ``CONTRIBUTING.rst``. The licence audit
records the change. No agent alters this wording further.

**Superseded by that decision:** the paragraph below, kept as the record.

**Still worth doing, cheaply.** "The authors" currently names nobody. A
``CONTRIBUTORS`` file listing who they are would make the line true rather than
merely conventional. Not done here because the owner asked only for the wording;
Phase 16 owns it alongside the licence audit.

----

D-010 -- Which Comet version is the default
===========================================

:Status: **DECIDED 2026-10-04**
:Raised: 2026-10-02, by tier 1 at Phase 06 sign-off (Comet 2026.03.0 was
   released upstream on 2026-10-01 and was not in the release matrix)
:Blocks: Phase 07, which builds the editor on the default version's schema;
   the intake work package runs first
:Owner: Project owner

**Question.** Comet 2026.03.0 appeared one day before Phase 06 closed on
2026.02.2. Does the project adopt it, and as what?

**Why it is the owner's.** The specification named 2026.02.2 as *the* default
verified version, and 2026.03.0 is not a drop-in: it adds the ``^`` and ``$``
residue codes to ``variable_modNN``, rejects position fields 2026.02.2
accepted, changes what ``index_search_type`` means, makes AScorePro with
``variable_mod10``..``15`` an error, and moves ``.idx`` to format v5, which
earlier indexes cannot be searched with. Changing the default is a requirements
change, not an implementation detail.

**DECISION (2026-10-04).** The owner directed: *"Yes, let's support the latest
version of comet."*

**How tier 1 reads it, and what it is acting on.** 2026.03.0 becomes the
default verified version. 2026.02.2 **stays in the release matrix** as a
supported older version, whose parameter files import and migrate to the
default with a reviewable diff, so nothing Phase 06 built is thrown away and no
user's existing file stops loading. That second half is tier 1's reading, not
the owner's words; the owner can overrule it, and dropping 2026.02.2 later is a
deletion from the matrix, not a redesign. Specification revision 12 records the
change. The rule that a release enters the registry only after automated
compatibility and regression tests pass still applies in full: the intake work
package (``handoffs/COMET-2026-03-BRIEF.rst``) is what earns that entry.

**What this does not authorise.** No fact about 2026.03.0 is taken from its
release notes alone. Parameter counts, defaults and acceptance rules are
established by running the real binary, as they were for 2026.02.2.

----

D-011 -- What an Intel Mac gets, given no Intel macOS Comet exists
==================================================================

:Status: **DECIDED 2026-10-08** -- options A and D; D set aside by the
   owner on 2026-12-08, A stands
:Raised: 2026-10-05, by the Comet 2026.03.0 intake work package, confirmed by
   tier 1 from the upstream files' headers
:Blocks: the *macOS x86-64* release-target row (tier 2, best effort, not
   release-blocking); Phase 15's version matrix and Phase 16's release notes
:Owner: Project owner

**Question.** Comet's ``comet.macos.exe`` is an arm64 binary, as is
``comet.aarch64.macos.exe``, in 2026.02.2 and 2026.03.0 alike: upstream has
never published an Intel macOS Comet. An arm64 binary cannot run on an Intel
Mac (Rosetta 2 only translates the other way). What does CometGUI promise
Intel Mac users?

**What is wrong today.** Phase 05's manifest carries a 2026.02.2 row labelled
macOS x86-64 that points at the arm64 file. On an Intel Mac the product's
runtime probe (``R-PLAT-02``/``R-PLAT-03``) should refuse it as a
wrong-architecture binary rather than run it, but that has never been executed
on an Intel Mac. The intake did not add a 2026.03.0 row for it and left the
2026.02.2 row unchanged, correctly, pending this decision.

**Options.**

A. **Intel Macs get no managed Comet.** Remove the false row; on Intel macOS
   the Tool Manager offers local-binary registration only (a Comet the user
   built), and says why. Cheapest and honest; the platform stays tier 2.
B. **Drop Intel macOS from release 1** entirely, alongside Linux aarch64.
C. **Build Comet from source for Intel macOS** in CI. Contradicts the
   project's no-build-from-source stance for managed tools and adds a build
   the project must maintain.
D. **Ask upstream** (UWPR/Comet) for an x86-64 macOS asset; combinable with A.

**Recommendation.** A, plus D. It costs one manifest row and one diagnostic,
and the 2026.02.2 row is false whatever is chosen.

**DECISION (2026-10-08).** The owner directed: *"A plus D sounds good. I'll
handle D."* Intel macOS gets no managed Comet: the false 2026.02.2 row is
removed and the Tool Manager on an Intel Mac explains why and offers
local-binary registration (a tier-1 repair after Phase 10). **D -- asking
UWPR/Comet for an x86-64 macOS asset -- is the owner's own action**, not the
project's; an upstream asset, if published, enters the registry like any
other release.

**UPDATE (2026-12-08).** The owner: *"Intel Mac version probably isn't going
to happen."* Option D is no longer on the owner's list. Option A stands
unchanged and needs nothing from upstream: an Intel Mac gets no managed Comet,
the Tool Manager says why, and the user may register a Comet they built. The
manifest rule stays as written -- should upstream ever publish an x86-64 macOS
asset, it enters like any other release -- but nothing waits for one.

----

D-012 -- Comet's placeholder spectral library in a new configuration
====================================================================

:Status: **DECIDED 2026-10-07**
:Raised: 2026-10-07, by Phase 08 (escalation 3), confirmed by tier 1 from the
   real ``comet -q`` output of both releases
:Blocks: nothing further; a tier-1 repair implements it before Phase 09
:Owner: Project owner

**Question.** Comet's own generated parameter file, in 2026.02.2 and
2026.03.0 alike, sets ``spectral_library_name = /some/path/speclib.file`` --
a placeholder that exists nowhere -- and Comet fails a run that names a
missing library. CometGUI starts a new configuration from Comet's generated
defaults, so every new search was blocked (by Phase 08 unit 7b, before Comet
could fail) until the scientist cleared the field. Should CometGUI's starting
configuration differ from Comet's default here?

**Why it is the owner's.** It is a deliberate departure from the search
engine's own defaults in a scientific configuration, which the project
otherwise inherits verbatim.

**DECISION (2026-10-07).** The owner directed: *"Make the spectral library
change."* -- tier 1's recommendation: a new configuration starts with
``spectral_library_name`` empty (no spectral-library search), recorded as a
deliberate, per-release difference from Comet's generated default; the
field's help text is corrected for each release.

**What this does not change.** The bundled ``comet -q`` files stay byte-for-
byte the real binaries' output; the difference is a recorded override applied
when a configuration is created, visible as such. A file the scientist
imports keeps whatever it names. The pre-run block on a library path that does
not exist stays: it now fires only when someone has named one. Whether an
empty value disables spectral-library search is established by running both
real binaries, not assumed.

----

D-013 -- Percolator's usage analytics
=====================================

:Status: **DECIDED 2026-10-08** -- option A, implemented in Phase 10
:Raised: 2026-10-08, by Phase 09, confirmed by tier 1 in the binaries
:Blocks: nothing in the build; it decides what every user's machine sends
   to a third party
:Owner: Project owner

**Question.** Percolator posts usage analytics to Google by default
(``GoogleAnalytics::postToAnalytics``; the string
``http://www.google-analytics.com/`` is in every Percolator binary the project
has extracted, 3.07.1 and 3.09 alike). Every Percolator run CometGUI starts --
its capability probes, a scientist's searches, and this project's own tests --
may therefore contact Google Analytics. Both versions accept
``--no-analytics``. Should CometGUI pass it?

**Why it is the owner's.** It decides what the product sends from a
scientist's computer to a third party, and nothing in the specification
addresses telemetry at all.

**Options.** A. Always pass ``--no-analytics`` where the probe observes it
(one capability, one probe observation, one command-builder line, by Phase
09's estimate). B. Pass it, with a setting to allow analytics. C. Leave
Percolator's default and say so in the documentation.

**Recommendation.** A. A desktop tool that installs other tools for the
scientist should not, by default, report on their use to a third party they
never chose; and the project's own test runs should not either. It is cheap,
capability-gated, and reversible.

**DECISION (2026-10-08).** The owner directed: *"Let's use the no analytics
switch."* Implemented as a unit tier 1 added to Phase 10: ``--no-analytics``
is passed on every Percolator run, probe runs included, wherever the probe
observes it, and is recorded in provenance; a build that lacks it is not
refused. Tier 1 confirmed from Percolator's source that a ``--help`` launch
never reaches the analytics call (3.07.1 posts only from ``Caller::run()``;
3.09's call is commented out), so the switch-free ``--help`` launches send
nothing.

----

D-014 -- Whether a timed-out mutant counts as detected
=======================================================

:Status: **DECIDED 2026-11-05** -- option A, to be implemented in Phase 15
:Raised: 2026-09-18, by tier 1 (``STATUS.rst``, the mutation drift section)
:Blocks: Phase 15 exit gate item 2
:Owner: Project owner

**Question.** ``scripts/build.sh`` scores the 80% mutation gate on
``status='KILLED'`` alone. PIT counts ``TIMED_OUT`` -- a mutant that made the
tests run past PIT's time limit -- as detected. So a mutant on the boundary
moves the gated number with machine load, in the failing direction, while
PIT's own verdict does not change.

**Options.** A. Count ``TIMED_OUT`` as detected, as PIT does. B. Keep
``KILLED`` alone.

**Recommendation.** A. The tests did notice the mutant, by never finishing.
And the gate stops reading machine load, which matters more now that gate
controls run concurrently.

**DECISION (2026-11-05).** The owner chose A, asked in plain terms: *"Count as
caught."* ``SURVIVED``, ``NO_COVERAGE`` and every other status still count
against the score. A ``TIMED_OUT`` mutant is listed by name in the gate's
output, so a hang that is really a broken test stays visible.

----

D-015 -- What the 80% mutation threshold is measured over
=========================================================

:Status: **DECIDED 2026-11-05** -- option A, to be implemented in Phase 15
:Raised: 2026-10-02, by Phase 06 (``STATUS.rst``, ``status-p06-signed``)
:Blocks: Phase 15 exit gate item 2
:Owner: Project owner

**Question.** ``scripts/build.sh`` grades mutation module-wide. In a
deliberate test, ``cometgui-params-comet``'s validation package fell to 37.5%
while the module stayed at 88.7%, and the build passed. Phase 15's gate item
2 says *">= 80% in the critical packages"*.

**Options.** A. Each critical package separately, each at least 80%. B.
Module-wide, as now.

**Recommendation.** A. It is what the gate says, and a weak package cannot
hide behind strong ones.

**DECISION (2026-11-05).** The owner chose A: *"Each area separately."* Every
package ``R-TEST-02`` names as critical (the PIT ``targetClasses`` list) is
graded on its own at 80% or more, with ``TIMED_OUT`` counted as in ``D-014``.
A critical package with no mutations at all is a failure, not a pass. The
module-wide figure may still be printed, but it grades nothing.

----

D-016 -- Whether the workflow module's code is mutation-tested
==============================================================

:Status: **DECIDED 2026-11-29: option C for this release** -- left out,
   ``R-TEST-02`` met only in part; revisit after the release. (Option B was
   chosen 2026-11-12, then measured twice in Phase 16 and found too costly.)
:Raised: 2026-11-07, by Phase 15 (``handoffs/PHASE-15-handoff.rst``, escalation 1)
:Blocks: nothing in Phase 16's gate; ``R-TEST-02`` is met only in part until
   option B is implemented
:Owner: Project owner

**Question.** ``R-TEST-02`` names command builders and stage invalidation as
critical code for mutation testing. Both live in ``org.cometgui.workflow.*``,
which is not in PIT's target list. Phase 15 tried adding it: PIT ran for more
than 2 h 45 min and had not finished, so it was left out under the
build-economy rule. Every other critical package is graded (47 of 47 at or
above 80% at the Phase 15 sign-off).

**Options.**

A. Add the whole workflow module. Costs at least 2 h 45 min more per full
   build, probably more, and more on a 2- or 4-core CI runner.
B. Add only the command-builder and stage-invalidation classes. The cost is
   not yet measured; a phase agent would measure it before it is adopted.
C. Leave it out, and record ``R-TEST-02`` as met only in part.

**Recommendation.** B. It tests the code the requirement names, and the cost
is measured before anything is committed to.

**DECISION (2026-11-12).** The owner chose B: *"option b is fine."* The
command-builder and stage-invalidation classes of ``org.cometgui.workflow.*``
become PIT targets, each of their packages graded on its own at 80% or more
as in ``D-015``, with ``TIMED_OUT`` counted as in ``D-014``. The rest of the
workflow module stays out of the target list. The added wall clock is
measured by a phase agent and recorded before the targets are adopted; if it
turns out to be large, that is reported to the owner rather than absorbed.
Nothing is implemented yet -- the project was paused when this was answered
-- so ``R-TEST-02`` stays met only in part until Phase 16 lands it.

**Measured, and reported to the owner (2026-11-29).** Phase 16 unit 6
measured option B: PIT over the 19 command-builder and stage-invalidation
classes took 1 h 52 min at 16 threads, about 105 minutes added to the build
on this host, against the brief's bound of about fifteen minutes. A 4-core
runner would take at least 2 h 40 min (computed, not measured). The score
was 520 of 523 mutants detected. Most of the time goes on mutants that time
out under the tests that run the real tools. Tier 1 put three choices to the
owner: re-measure with PIT limited to the tests that start no real tool;
adopt as measured; or leave it out for this release.

**The owner's answer (2026-11-29): re-measure with the fast tests.** PIT
runs only the tests that start no real external program. The tests it
leaves out still run in the normal build. Adopt only if the added time is
within the bound and every package still grades at 80% or more, with
``TIMED_OUT`` counted as in ``D-014``. If either fails, nothing is adopted
and the result goes back to the owner.

**Re-measured (2026-11-29, Phase 16 unit 6 round 2).** With the fast tests
only, PIT over the workflow module took 1 h 38 min 40 s at 16 threads,
against 18 min 41 s in that day's build: about 80 minutes added, still five
times the bound. The 4-core run was not started, because the 16-thread run
was already over the bound. Every package still graded at 80% or more
(engine 100, limelight 96.4, pdv 100, steps 93.1, state 100). But the fast
set left the cached Comet index's checksum-and-size check
(``SearchSteps$BuildIndex.verifyReusable``) with no covering test, and
``R-TEST-02`` does not allow a surviving mutant there. So neither measured
configuration could be adopted. Nothing of PIT was committed.

**DECISION (2026-11-29): option C for this release.** The owner chose to
leave it out: *"Leave it out this release."* The command-builder and
stage-invalidation classes of ``org.cometgui.workflow.*`` are not PIT
targets in this release. ``R-TEST-02`` is recorded as met only in part,
with both measurements above as the reason, and is revisited after the
release. The rest of the project's PIT targets are unchanged. The
workflow module stays held to 90% lines and 85% branches (``D-017``).

----

D-017 -- Whether the workflow and results modules count as core domain logic
============================================================================

:Status: **DECIDED 2026-11-12** -- option A, to be implemented in Phase 16
:Raised: 2026-11-07, by Phase 15 (``handoffs/PHASE-15-handoff.rst``, escalation 2)
:Blocks: ``AC-TST-02`` (coverage gates pass) being recorded as fully met
:Owner: Project owner

**Question.** The coverage rule holds "core domain logic" to 90% lines and 85%
branches. No record says whether ``cometgui-workflow`` (the run pipeline) and
``cometgui-results`` (reading Percolator's results) are core domain logic.

**Options.** A. Yes: hold both to 90/85. B. No: keep their present module
thresholds.

**Recommendation.** A. Both already pass it with room to spare -- measured by
tier 1 at the Phase 15 sign-off: workflow 97.4% lines and 94.3% branches,
results 98.1% and 95.4% -- so it costs nothing today and stops either
slipping later.

**DECISION (2026-11-12).** The owner chose A: *"yes."* ``cometgui-workflow``
and ``cometgui-results`` are core domain logic and are held to 90% lines and
85% branches. Nothing is implemented yet -- the project was paused when this
was answered. Phase 16 raises the two module thresholds in the build and
shows the raised gate going red on a deliberate defect; until then
``AC-TST-02`` is not recorded as fully met.

----

D-018 -- Where the trimmed fixture FASTA is kept
================================================

:Status: **DECIDED 2026-11-12** -- option A, to be implemented in Phase 16
:Raised: 2026-11-12, by tier 1, from the owner's direction that the fixture
   use a trimmed FASTA (``D-006``)
:Blocks: the last two steps of Phase 16's CI fixture work (regenerating the
   goldens and wiring the fetch into CI); not the trimming itself
:Owner: Project owner

**Question.** Phase 16 makes a small FASTA from the UniProt human reference
proteome, trimmed to suit the K562 spectra. CI and local testing must then
get exactly that file, byte for byte, for as long as the goldens live. Where
does it come from?

**Why an agent may not answer it.** ``D-006`` part 1: *"We won't be
redistributing the data in this project"*, and the entry records that as
covering spectrum and FASTA data alike. Committing the file, or uploading it
anywhere, is redistribution. UniProt's licence (CC BY 4.0) permits it with
attribution; whether the project does it is the owner's rule to change.

**Options.**

A. **Commit the trimmed FASTA to the repository**, with UniProt's
   attribution and the release it was made from. An exception to ``D-006``
   part 1 for this one file; the spectra stay fetched, never committed. The
   file never moves, CI downloads nothing from UniProt, and a clean clone
   has it.
B. **Commit only the list of accessions; rebuild the file in each job** from
   UniProt, entry by entry at pinned entry versions. Nothing is
   redistributed. Every run then depends on UniProt answering some hundreds
   or thousands of requests, and whether UniProt serves old entry versions
   in a form that reproduces the bytes has **not been tested**.
C. **Commit only the list; download the whole current proteome in each job
   and filter it.** Nothing is redistributed, but the result changes whenever
   UniProt revises one of the kept sequences, so the checksum and the goldens
   break at unpredictable releases -- and every job still downloads the
   whole proteome, which is what the owner asked to stop.
D. **The owner hosts the file** somewhere stable outside the repository (a
   release asset, an archive with a DOI), fetched by checksum like the
   spectra. Still redistribution, by the owner rather than the repository.

**Recommendation.** A. It is the only option with no moving part, the licence
allows it, and the file is small. B is the choice if the rule against
redistributing is to hold without exception, and it needs a spike first.

**DECISION (2026-11-12).** A, by the owner's amendment to ``D-006`` part 1
the same day: *"Assuming it doesn't violate any licenses, we can host our
small test mzMLs, FASTA, and RAWs in our repository for CI purposes."* The
trimmed FASTA is committed with UniProt's attribution (CC BY 4.0) and the
UniProt release it was made from, and is recorded in the licence audit. It
does not exist yet; Phase 16 makes it.

**Made (Phase 16, unit 2, 2026-11-12).**
``fixtures/human-k562-subset/uniprot-human-2026_02-k562-subset.fasta``: 3,698
records (the 698 proteins behind a confident identification, and 3,000
others chosen by a fixed rule), 2,539,164 bytes, SHA-256 ``bd252b62...1b34``,
cut from UniProt release 2026_02 and rebuilt byte for byte from the committed
accession list. How it was sized and what it is held to are in
``docs/developer/test_fixtures.rst``. Tier 1 re-ran its acceptance check and
confirmed the floors (``STATUS.rst``). One consequence is the owner's to
weigh: ``D-020``.

----

D-019 -- Which Thermo RAW file is the CI fixture
================================================

:Status: **DECIDED 2026-11-12** -- option A, ``ph050213_18.raw``, to be
   implemented in Phase 16
:Raised: 2026-11-12, by tier 1, from the RAW search the owner asked for
   (``D-006``)
:Blocks: Phase 16's RAW fixture work and exit gate item 9; nothing else
:Owner: Project owner

**Question.** The search found Thermo RAW files that meet the owner's
criteria -- under 10 MB, from PRIDE, real identifications from Comet and
Percolator against a small FASTA. Whose data becomes the fixture is not an
agent's choice. Which file, and one or two?

**What was measured, and how.** Comet cannot read RAW on Linux, so each file
was converted to mzML with ThermoRawFileParser in a scratch directory and
that was searched: Comet 2026.02.2, then Percolator 3.07.1 (3.09 gave the
same counts). All are low-resolution ion-trap runs, so seven Comet values
were changed from the project's feasibility parameters, the same seven for
every file and the first setting tried: ``peptide_mass_tolerance_upper =
3.0``, ``peptide_mass_tolerance_lower = -3.0``, ``peptide_mass_units = 0``,
``isotope_error = 0``, ``fragment_bin_tol = 1.0005``, ``fragment_bin_offset
= 0.4``, ``theoretical_fragment_ions = 1``. The figures are the search
agent's, read from the files Percolator wrote; tier 1 re-derived the first
row itself (size, SHA-256, the PRIDE ``license`` field, PIN rows, both
counts, the FASTA's record count) and it agrees. The agent's full report is
kept, at the owner's request, as
``docs/feasibility/small-thermo-raw-files.rst``.

``PXD002914``, *Low temperature adaptation in marine Synechococcus*: LTQ
Velos, gel fractions of a whole-cell lysate. FASTA: UniProt
``UP000001422_84588`` (strain WH8102), 2,513 records, 1.08 MB. Files at
``https://ftp.pride.ebi.ac.uk/pride/data/archive/2015/10/PXD002914/``.

.. list-table::
   :header-rows: 1
   :widths: 24 12 10 18 36

   * - File
     - Bytes
     - MS2
     - PSMs / peptides at q < 0.01
     - SHA-256
   * - ``ph050213_18.raw``
     - 9,961,477
     - 2,060
     - 906 / 787
     - ``b5ebbb2e24dcbdbeeb44ddff690c102f7901a43c5d004edc501dadf9c9e01c6c``
   * - ``ph280213_36.raw``
     - 8,796,695
     - 2,562
     - 509 / 467
     - ``c283a0ca7d5f2f6631abf5c2cc08be19f725b7bd6af7707fd00c70c68f25572c``
   * - ``ph280213_35.raw``
     - 9,470,344
     - 2,830
     - 475 / 360
     - ``75b9eb0db660bda39e38a82a31d2a1bef35aacdc27f2f41f78c67c360850d60a``
   * - ``ph071212_DV_07.raw``
     - 9,419,062
     - 2,609
     - 420 / 348
     - ``858672c364532f0b76175fc56209a56290679da7202162fdf1173e0040201270``

``PXD000211``, an Arabidopsis membrane-fraction study on an LCQ Deca XP
(2008): five files of 7.8 to 9.9 MB giving 239 to 571 PSMs. Its FASTA is the
Arabidopsis proteome, 27,368 records and 14.4 MB, and its RAW files are an
old format version.

Two CC0 files on MassIVE were also searched. Percolator trains on them but
reports no peptide at 1%, and MassIVE refused downloads with HTTP 429 after
five files, so they are not candidates.

**What is not known.** That Comet on Windows opens any of these files. The
conversion shows the spectra can be identified; it does not show the Windows
path. ``ph050213_18.raw`` has 1,032 empty MS1 scans, every ``PXD002914``
file has a few empty MS2 scans, and no MS2 scan carries a precursor charge.
``PXD002914`` holds two strains and does not say which file is which; all
four were searched against WH8102 only.

**Licence.** Both projects state *EBI terms of use* in PRIDE's per-project
``license`` field. That is not CC0 and is not read here as permission to
redistribute, so whichever file is chosen is fetched by checksum from PRIDE
and not committed. PRIDE publishes an MD5 for each file, and all nine match.

**Options.**

A. ``ph050213_18.raw`` alone. The strongest single file, with a FASTA that
   is small without any trimming.
B. ``ph050213_18.raw`` and ``ph280213_35.raw`` as a pair (1,466 PSMs and 982
   peptides in one Percolator run). Twice the download for a second file the
   smoke test does not need: runs of several files are already covered by
   the mzML pair.
C. A ``PXD000211`` file. Works, but brings a 14 MB FASTA to trim and the
   oldest RAW format of the set.
D. None. Shelve the RAW job as in ``D-006``.

**Recommendation.** A, with ``ph280213_36.raw`` as the fallback if the
Windows runner cannot read the first because of its empty MS1 scans.

**DECISION (2026-11-12).** The owner chose A: *"Let's go with your
recommendation for D-019 (ph050213_18.raw)."* One file,
``ph050213_18.raw`` from ``PXD002914``, fetched by checksum from PRIDE and
not committed, searched against the *Synechococcus* WH8102 proteome with the
seven ion-trap values above. ``ph280213_36.raw`` is the fallback the
recommendation named, used only if the Windows runner cannot read the first;
a file outside this entry's table is a new question for the owner. Nothing
is implemented, and the Windows path is still unproven: Phase 16 tries it on
a runner first (``phases/PHASE-16-release.rst``, *The Thermo RAW fixture*).

The owner also asked that the search report be kept as useful beyond this
project; it is committed as ``docs/feasibility/small-thermo-raw-files.rst``.

**The Windows trial (Phase 16, unit 1, 2026-11-12): it reads.** Comet for
Windows opened ``ph050213_18.raw`` directly on a GitHub Windows runner, with
both Comet releases, and Percolator 3.07.1 trained on the result (run
``43150059739`` on branch ``phase16/raw-trial-1``). The fallback was not
needed.

.. list-table::
   :header-rows: 1
   :widths: 22 39 39

   * - Comet
     - RAW read on Windows: PSMs / peptides at q < 0.01
     - Converted mzML on Linux: PSMs / peptides at q < 0.01
   * - 2026.02.2
     - 873 / 761
     - 906 / 787
   * - 2026.03.0
     - 894 / 767
     - 920 / 797

Two things in this entry are narrower than they read. The 906 / 787 in the
table above is Comet 2026.02.2's figure only. And reading the RAW file
itself, Comet loads fewer spectra than from the converted mzML (3,531
against 3,624) and assigns charge differently, so the direct read gives
about 3% fewer identifications. That is a difference between two ways of
reading the file, not a fault. The golden for the smoke test is therefore
taken from a Windows runner, never from the figures above. The figures in
this paragraph are the phase's; tier 1 has confirmed only that the run
completed successfully and re-reads its log at the phase's sign-off.

----

D-020 -- Whether Percolator's too-few-negatives warning is acceptable in the CI fixture
=======================================================================================

:Status: **DECIDED 2026-11-12** -- option A, the warning is acceptable
:Raised: 2026-11-12, by Phase 16's second unit, through tier 1
:Blocks: nothing now. It held back Phase 16's switch of the tests and
   goldens to the trimmed FASTA, and the CI wiring that follows it
:Owner: Project owner

**Question.** With the trimmed FASTA, Percolator prints a warning on one
kind of run. Is a CI fixture that always produces that warning acceptable?

**What happens.** The fixture is searched two ways. With five results per
spectrum there is no warning. With **one result per spectrum** -- the
configuration that is converted for Limelight -- Percolator prints::

    Warning : the number of negative samples read is too small to perform a correct classification.

It prints this when it is given 105 decoy PSMs or fewer: five for each of
the 21 features in Comet's PIN. The two K562 files hold 1,338 MS2 spectra,
and most are identified, so few spectra have a decoy as their best match:

.. list-table::
   :header-rows: 1
   :widths: 34 22 22 22

   * - FASTA
     - Decoy PSMs, one result per spectrum
     - Warning
     - PSMs / peptides at 1%
   * - Whole human proteome (20,652 records)
     - 120
     - no
     - 1051--1075 / 620--623
   * - Committed trimmed FASTA (3,698 records)
     - 97
     - yes
     - 1087--1092 / 637--644
   * - Every other size tried, 698 to 8,698 records
     - 90 to 105
     - yes
     - --

Percolator then trains as usual -- three cross-validation bins, non-zero
weights -- in every one of the 72 runs measured, and every one-result run
converts to Limelight XML that validates. The whole proteome clears the line
by only 15 decoys. No trimmed size clears it, and the series shows no trend
that says a larger one would.

**Why an agent may not answer it.** Whether a result made under that warning
is good enough to stand as the project's reference result is a scientific
judgment, and it follows from the owner's own decision to trim the FASTA.

**Options.**

A. **Accept it.** The fixture exists to show that the pipeline runs and that
   its numbers do not drift, not to make a statistical claim. The warning is
   printed by the acceptance check wherever Percolator gives it, the decoy
   count is held to a floor, and the documentation says plainly that the
   fixture's one-result runs carry it. Nothing changes in what was built.
B. **Add spectra** so that more than 105 decoys appear: a third mzML file.
   That is a new fixture file, which is the owner's choice of data
   (``D-006``); none has been looked for or measured, and every count and
   golden would be taken from the larger set.
C. **Keep the whole proteome for the one-result runs only.** The warning
   goes, by a margin of 15 decoys. CI again downloads the 13.7 MB file the
   owner asked to stop using, and the project carries two FASTA files.

**Recommendation.** A.

**How the phase proceeds meanwhile.** The units that do not depend on the
answer run first. The unit that moves the tests and regenerates the goldens
waits for it.

**DECISION (2026-11-12).** The owner chose A: *"re: D-020: yes, it is
acceptable."* The committed trimmed FASTA stands as it is. The acceptance
check goes on printing the warning wherever Percolator gives it and does
not grade it; the decoy count stays held to its floor; and the developer
and user documentation say plainly that the fixture's one-result-per-spectrum
runs carry the warning and why. The units that waited may now run.
