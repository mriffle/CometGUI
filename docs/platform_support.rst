.. _user-platform-support:

================
Platform support
================

This page answers three questions for each kind of computer: **which
Percolator versions CometGUI installs for you there, which of them write the
Percolator XML file that Limelight conversion needs, and so whether
Limelight conversion works there out of the box.** It then says what has
actually been run on each platform, and what has not.

In short:

* **Linux (x86-64), Windows (x64) and Macs with Apple silicon**: yes,
  Limelight conversion works out of the box. CometGUI installs Percolator
  3.07.1, which writes the XML. On an Apple-silicon Mac this needs Apple's
  Rosetta 2 (`Rosetta 2 on Apple silicon`_).
* **Intel Macs**: Percolator 3.07.1 is installed and writes XML, but the
  Comet developers publish no Comet for an Intel Mac, so you must register a
  Comet you built yourself before you can search at all.
* **Percolator 3.09 and 4.x never write the XML**, on any platform, so a run
  rescored by them cannot be converted for Limelight.

Some folder and file names stop a tool from writing a readable file; on
Windows this includes **letters outside plain English** in the folders you
use. Those limits are listed on :doc:`known_limitations`; what to do when
something goes wrong is on :doc:`troubleshooting`.

.. |rarr| unicode:: U+2192

.. contents:: Contents
   :depth: 2
   :local:

.. _platform-support-percolator-limelight:

Percolator and Limelight on each platform
=========================================

*Managed* means CometGUI downloads and installs it for you from the Tool
Manager (:doc:`tool_manager`). *Writes XML* means the build can write the
Percolator XML file the Limelight converter reads; CometGUI does not take that
on trust -- it runs each build once when it is installed and uses only what it
saw the build do (:doc:`percolator`).

.. list-table:: Percolator versions, XML and Limelight, per platform
   :header-rows: 1
   :widths: 16 24 24 36

   * - Platform
     - Managed Percolator versions
     - Write XML
     - Limelight conversion out of the box?
   * - Linux x86-64
     - 3.07.1 (needs a Linux with glibc 2.34 or newer) and 3.06.5 (runs on
       older Linux). No 3.09 (``D-003``): register one you installed
       yourself if you want it.
     - 3.07.1 and 3.06.5 do. A 3.09 you register does not.
     - **Yes.** Switching Limelight conversion on selects 3.07.1.
   * - Windows x64
     - 3.07.1, 3.06.5 and 3.09. Each needs Microsoft's Visual C++
       runtime.
     - 3.07.1 and 3.06.5 do; 3.09 does not.
     - **Yes**, with 3.07.1. On a Windows account whose name holds an
       accented letter, CometGUI repairs Comet's and Percolator's results
       files (:ref:`comet-windows-pepxml-repair`); a letter the computer's
       code page cannot represent is still refused
       (:ref:`known-limitations-windows-spectrum-names`).
   * - macOS, Apple silicon
     - 3.07.1 and 3.06.5 (Intel builds, run under Rosetta 2), and 3.09 (an
       Apple-silicon build; needs macOS 15).
     - 3.07.1 and 3.06.5 do; 3.09 does not.
     - **Yes**, with 3.07.1, once Rosetta 2 is installed.
   * - macOS, Intel
     - 3.07.1 and 3.06.5 (need macOS 12.7). 3.09 is Apple-silicon only.
     - 3.07.1 and 3.06.5 do.
     - Percolator is ready, but **there is no managed Comet** for an Intel
       Mac (``D-011``): register a Comet you built yourself first.
   * - Linux ARM, Windows on ARM
     - None: no Percolator is published for them, and CometGUI does not
       support them in this release.
     - --
     - No.

Percolator 4.00 and 4.00.01 are published upstream but **not offered in this
release** (the owner's decision of 2026-11-27): they write no XML either, and
they train differently, so their results differ from 3.09's.

Before Limelight conversion is switched on, CometGUI's default Percolator is
the newest one that can run on your computer -- 3.09 on Windows and on an
Apple-silicon Mac with macOS 15 or later, 3.07.1 elsewhere. Switching Limelight conversion on in the Percolator section
moves the default to 3.07.1 and says so (:doc:`percolator`).

What has been seen on each platform
-----------------------------------

The table above is what CometGUI is built to do. What has actually been run
is narrower, and is stated here plainly. Every run named below was made by
the project's automated checks on a GitHub-hosted machine -- a fresh computer
with the hosting service's own software, **not a scientist's computer**. No
install on a real user's Mac or Windows computer has been recorded yet.

* **Linux x86-64**: the whole workflow -- install the tools, search, rescore,
  results, PDV and Limelight conversion -- has been run end to end through
  the application's window, by the automated checks and on a developer's
  machine.
* **Windows x64**: the package installs, starts, stops and uninstalls (release
  run 6). Percolator 3.07.1 was installed and seen to write its XML from a
  home folder whose name holds an accented letter, through the repair
  described on :ref:`percolator-windows-xml-repair` (release run 14); the
  release checks also run a real search to completion from a project under
  such a home folder and from an accented spectra folder, Comet's results file
  repaired as described on :ref:`comet-windows-pepxml-repair` (release run
  16). The
  refusals on :doc:`known_limitations` were seen to happen before Comet
  started (release runs 8 and 15). The nightly Thermo RAW check installs
  both Comet releases with their Thermo libraries and Percolator 3.07.1
  through CometGUI's own Tool Manager and runs CometGUI's Comet |rarr|
  Percolator workflow on a Thermo RAW file (nightly runs 47290809388 and
  47292791191). That check drives the workflow directly, not through the
  window: the whole workflow through the window has **not** yet been run on
  Windows, and no Limelight conversion has been made there.
* **macOS, Apple silicon**: the package installs, starts, stops and
  uninstalls (release run 6). CometGUI's Rosetta 2 check answered *present*,
  and Percolator 3.07.1 was installed, run under Rosetta 2 and seen to write
  its XML (release run 13). The whole workflow through the window has **not**
  yet been run on a Mac, and no Limelight conversion has been made there.
  What CometGUI says when Rosetta 2 is missing cannot be shown on a hosted
  machine, where it is always installed; it is shown by the application's
  own tests.
* **macOS, Intel**: nothing has been run.

**Folder and file names with non-English letters** (``protéomique``,
``Müller``) have been tested through the whole workflow -- project, spectrum
files, FASTA and tools all under such names -- **on Linux only** (the
failure-path scenario "paths containing Unicode", run with the real Comet and
Percolator). On Windows such names are refused before Comet starts
(:doc:`known_limitations`), and that refusal is what the Windows checks show.
On macOS they have not been tested.

.. _platform-support-rosetta:

Rosetta 2 on Apple silicon
--------------------------

Percolator 3.07.1 and 3.06.5 are published for Intel Macs only. A Mac with
Apple silicon runs them through Apple's translation layer, **Rosetta 2**, which
macOS does not always have installed (``D-004``).

**CometGUI checks for Rosetta 2** whenever it would need it: before it
installs such a Percolator, on its row in the Tool Manager, in the Percolator
section, in the Run section before the run, and immediately before the
Percolator stage starts. Without Rosetta 2 the Percolator stage does not start,
and CometGUI says::

    Percolator 3.07.1 is built for Intel (x86-64) Macs, so on this Mac with
    Apple silicon it runs only under Apple's Rosetta 2, and Rosetta 2 is not
    installed. To install Rosetta 2, open Terminal and run:
    softwareupdate --install-rosetta (it may ask you to agree to Apple's
    licence and for your password).

If the check cannot tell either way, the message says that CometGUI could not
confirm that Rosetta 2 is installed, and gives the same command.

**What to do:** open Terminal, run ``softwareupdate --install-rosetta``, and
go back to CometGUI. It does not remember the earlier answer, so its next
check -- for example the Run section's, before a run -- finds Rosetta 2. The
Tool Manager's rows are read when the section is built, so if a row still
shows the old state, restart CometGUI. On a Mac without Rosetta 2 but with
macOS 15 or later, Percolator 3.09 (an Apple-silicon build) still runs, so
searches without Limelight conversion work.

.. _platform-support-packages:

The CometGUI packages
---------------------

* **Linux x86-64**: an archive, ``CometGUI-<version>-linux-x86_64.tar.gz``,
  with its own SHA-256 file.
* **Windows x64**: an installer, ``CometGUI-<version>.msi``.
* **macOS**: a disk image, ``CometGUI-<version>.dmg``, built on an
  Apple-silicon machine.

The Windows and macOS packages are **not signed**, and the macOS one is not
notarised by Apple, so each system warns you the first time you open it:
:ref:`known-limitations-unsigned`. How to install: :doc:`installation`.

.. _platform-support-artefact-table:

The artefact table
==================

What follows is **what upstream publishes and what the installer pins**, read
from ``manifests/tools.json`` -- the same file the application reads at run
time. It is generated during the documentation build by
``scripts/toolmatrix.py`` rather than typed, so it cannot say something the
manifest does not; see :ref:`dev-tool-registry-generated-tables`.

Two things the table does not say, and a reader should not read into it.

**A declared capability is not a probed one.** The capability column is what
the manifest records *before* anything is installed, with the evidence behind
each claim: ``observed-by-execution`` where this project ran that binary on
that platform, ``inferred-from-artefact-bytes`` where the claim comes from
markers found inside the artefact, and ``unverified`` where it comes from
upstream's release notes alone. ``R-TOOL-07``'s probe runs the installed binary
on the host and its answer is the one the application acts on.

**The evidence column is the tool list's, written before the hosted-machine
runs of December 2026.** In it, only ``linux-x86-64`` carries capabilities
this project watched a binary perform, with one Windows exception: Percolator
3.07.1's portable ``noxml`` binary was executed once on a GitHub
``windows-latest`` runner, which is why that row's ``XML_OUTPUT`` reads
``observed-by-execution`` and names the run. The macOS and Windows runs
described in `What has been seen on each platform`_ came later and are not
written into this column. Either way, what CometGUI acts on is its own check
of the build installed on your computer, not this column.

**There is no Comet for an Intel Mac.** The table has no ``macos-x86-64``
Comet row, for any release, because the Comet developers have never published
one: both macOS files they publish are Apple-silicon (arm64) programs, whatever
their names suggest, and an Apple-silicon program cannot run on an Intel Mac
(``D-011``). On an Intel Mac the Tool Manager says so and offers to register a
Comet you have built yourself instead; see :ref:`tool-manager-no-managed-build`.
Percolator, PDV and the Limelight converter are unaffected there.

.. include:: /_generated/tool-platform-matrix.rsti

Where the numbers come from
---------------------------

Every URL, size, SHA-256 and licence behind the table is in the developer
documentation at :ref:`dev-tool-registry-provenance`, generated from the same
manifest in the same build.

.. _platform-support-version-matrix:

What has been run, and where: the version matrix
================================================

The table above says what upstream publishes. This one says what has actually
been **run**: the result of the version matrix, first run on
2026-11-06 and last on **2026-11-07** (at ``91fc9a7``, over the local test
data), on Linux x86-64, the only kind of machine this project has. Every
combination is one of four things:

* **run** -- installed from its upstream download by CometGUI's own Tool
  Manager into an empty tool cache, checked by running it, and passed;
* **unavailable** -- CometGUI does not offer it there, for the recorded reason;
* **unverified** -- CometGUI offers it, but no machine of that kind has run it
  yet. Unverified is not the same as working;
* (a combination that was run and failed would say so; none did.)

.. list-table:: Version matrix, 2026-11-07
   :header-rows: 1
   :widths: 16 21 21 21 21

   * - Platform
     - Comet 2026.02.2, 2026.03.0
     - Percolator 3.07.1, 3.06.5
     - Percolator 3.09
     - PDV 2.7.0, Limelight converter 2.8.1
   * - Linux x86-64
     - **run** (both): installed, ``-p``/``-q`` exactly as recorded, every
       Comet with every Percolator searched end to end over the local test
       data
     - **run** (both): installed, probed able to write XML for Limelight, run
       over CometGUI's own test input and every Comet search
     - **unavailable** -- no Linux download CometGUI can install (``D-003``).
       A 3.09 you install yourself and register **was run** and works,
       without XML
     - **run** (both): installed and identified; their own real runs are in
       the PDV and Limelight checks
   * - macOS Apple silicon
     - unverified
     - unverified (runs under Rosetta 2, ``D-004``; since this matrix,
       3.07.1 was installed and run under Rosetta 2 on a hosted machine:
       `What has been seen on each platform`_)
     - unverified
     - unverified
   * - macOS Intel
     - **unavailable** -- no Intel Comet exists (``D-011``); register one you
       built
     - unverified
     - **unavailable** -- 3.09 for macOS is Apple silicon only
     - unverified
   * - Windows x64
     - unverified; reading Thermo RAW files is unverified too (since this
       matrix, Comet has read a Thermo RAW file on a hosted Windows machine
       in the nightly Thermo RAW check)
     - unverified (since this matrix, 3.07.1 was installed and run on a
       hosted machine: `What has been seen on each platform`_)
     - unverified
     - unverified
   * - Linux ARM (aarch64)
     - unverified (not supported in release 1)
     - **unavailable** -- no ARM Linux Percolator is published
     - **unavailable**
     - unverified (not supported in release 1)
   * - Windows on ARM
     - **unavailable** -- not a platform CometGUI supports
     - **unavailable**
     - **unavailable**
     - **unavailable**

In all: 11 run, 14 unavailable, 36 unverified. "Run" is
one Linux machine, a developer's, not a clean computer of the kind a scientist
would install on. The search half -- every Comet and Percolator pair run over
spectra -- has since been run by a nightly job of its own on a hosted Linux
machine, over the project's test data set (``D-006``); this table predates
it. The full
list -- one row per tool, version and platform, 61 rows, with the reason for
each -- is the matrix's own report, which the developer
documentation explains at :ref:`dev-testing-version-matrix`. Where the
versions behave differently (different defaults, a different number of
results from the same data), the differences are listed at
:ref:`dev-version-matrix-advisories`.
