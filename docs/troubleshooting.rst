.. _user-troubleshooting:

===============
Troubleshooting
===============

This page starts from what you see and says what it means and what to do.
CometGUI is built to stop **before** a tool starts whenever it can tell that
the tool would fail, and to say why in words that name the file, folder or
setting concerned. So the first thing to read is always CometGUI's own
message; this page explains the ones that need more than a sentence.

What CometGUI cannot do in this release, and the workarounds, are listed on
:doc:`known_limitations`. What each platform supports is on
:doc:`platform_support`.

.. contents:: Contents
   :depth: 2
   :local:

Where to look first
===================

* **The Run section.** Before a run, the pre-run check lists everything that
  would stop the run, one problem per line, and **Run** stays disabled until
  none is left. After a run, the section says how it ended and, for a failed
  run, which step failed and why.
* **The Console section.** Everything CometGUI and the tools say while they
  run, as it happens, with warnings and errors marked. It can be filtered by
  stage.
* **The run's folder.** Every run has its own folder in the project (the
  Provenance section's **Open file location** shows it). Inside it,
  ``logs/`` holds one log per program the run started (for example
  ``comet-01.log`` and ``percolator.log``), and ``provenance/events.log`` is
  the run's history, one event per line, written as the run goes -- so it is
  complete even for a run stopped by a crash (:doc:`provenance`).
* **The Provenance section.** Its **Warnings** part lists every warning the
  run recorded.
* **The Tool Manager.** A tool that failed to install, or that cannot run on
  this computer, says why on its own row (:doc:`tool_manager`).

.. _troubleshooting-limelight-unavailable:

Limelight conversion is unavailable
===================================

The Limelight converter needs Percolator's results **in Percolator's XML
format**, and only some Percolator versions can write it. Per platform, in
this release:

.. list-table::
   :header-rows: 1
   :widths: 22 39 39

   * - Platform
     - Percolator versions CometGUI installs
     - Which write the XML Limelight needs
   * - Linux x86-64
     - 3.07.1, 3.06.5
     - Both. (3.09 is not installed by CometGUI on Linux; one you register
       yourself writes no XML.)
   * - Windows x64
     - 3.07.1, 3.06.5, 3.09
     - 3.07.1 and 3.06.5; not 3.09
   * - macOS, Apple silicon
     - 3.07.1, 3.06.5 (under Rosetta 2), 3.09
     - 3.07.1 and 3.06.5; not 3.09
   * - macOS, Intel
     - 3.07.1, 3.06.5
     - Both -- but there is no Comet CometGUI can install there

So **Limelight conversion works out of the box on Linux, Windows and
Apple-silicon Macs**, with Percolator 3.07.1. Percolator 3.09 and 4.x never
write the XML; 4.00 and 4.00.01 are not offered in this release. More detail,
and what has been run on each platform: :doc:`platform_support`.

If the Percolator or Limelight section says conversion is unavailable, its
paragraph gives the reason. The usual ones:

**Limelight conversion is not switched on.** It is off by default. Switch on
**Limelight conversion** in the Percolator section *before* the run; CometGUI
then selects 3.07.1. For a run already made with 3.09, use **Rerun Percolator
with 3.07.1 for Limelight** in the Limelight section; Comet is not run again
(:doc:`limelight`).

**3.07.1 is not installed yet.** Install it from the Tool Manager. Until it
is installed and checked on your computer, CometGUI does not count its ability
to write XML.

**"... it runs only under Apple's Rosetta 2, and Rosetta 2 is not
installed."** See `Rosetta 2 on a Mac with Apple silicon`_.

**"Limelight export is unavailable with Percolator 3.07.1: the folder ...
holds '&' ..."** Your home folder's name holds ``&`` or ``<``. Searches still
run; see :ref:`known-limitations-percolator-folder` for what to do.

**A Percolator you registered yourself** that CometGUI did not see write its
XML. Register one that does (3.07.1, for example), kept in a folder whose path
has neither ``&`` nor ``<``.

.. _troubleshooting-rosetta:

Rosetta 2 on a Mac with Apple silicon
=====================================

**What you see.** The Percolator 3.07.1 or 3.06.5 row in the Tool Manager, the
Percolator section, or the Run section says::

    Percolator 3.07.1 is built for Intel (x86-64) Macs, so on this Mac with
    Apple silicon it runs only under Apple's Rosetta 2, and Rosetta 2 is not
    installed. ...

(or that CometGUI *could not confirm* that Rosetta 2 is installed).

**What to do.** Open Terminal and run::

    softwareupdate --install-rosetta

It may ask you to agree to Apple's licence and for your password. Then go
back to CometGUI; if the Tool Manager still shows the old state, restart
CometGUI. Details: :ref:`platform-support-rosetta`.

The run is refused because of a folder or file name
===================================================

**What you see.** The Run section's check (or the Comet Parameters section)
names a folder or a file and a character, with its code -- for example
``'é' (U+00E9)`` or ``'&' (U+0026)`` -- and says what to do.

**What it means.** That name would make a tool fail, or write a results file
that cannot be read back, so CometGUI stops before the tool starts. There are
two kinds:

* **On Windows: a letter outside plain English** (an accented letter, for
  example) in the folder of your FASTA or of any other file Comet reads from
  ``comet.params``, or in a spectrum file's own name; and in the folder of your
  spectrum files only a letter the computer's code page cannot represent (an
  accented letter of your Windows language there is repaired, see
  :ref:`comet-windows-pepxml-repair`).
* **On every platform: "&", "<" or '"'** in those names, and in three Comet
  settings (``decoy_prefix``, ``pinfile_protein_delimiter`` and the selected
  enzyme's name and residues).

**What to do.** Do what the message says: move the files to a folder such as
``C:\proteomics`` (Windows) or rename them, and choose them again. Each case,
and why, is on :doc:`known_limitations`.

**If the message names "the project's runs folder" on Windows**, your Windows
account name holds a letter the computer's code page cannot represent (an
accented letter it can represent is repaired and never refused). CometGUI keeps
its project inside your account's application data folder and cannot move it;
the message says what works. See :ref:`known-limitations-windows-spectrum-names`.

.. _troubleshooting-long-paths:

Very long folder paths
======================

Comet has fixed limits on how long a path it is given can be. On Comet
2026.03.0 these were measured on Linux:

* **The FASTA's full path must be shorter than 511 bytes.** A longer one is
  refused by Comet when the search starts. CometGUI's own check allows longer
  paths, so this shows up as a failed Comet step rather than as a pre-run
  message.
* **The full path of the run's own parameter file** (``parameters/comet.params``
  inside the run's folder) **is cut at 511 bytes** by Comet. That path is made
  of your application data folder's path, the project's folder and the run's
  folder name, so a very long home folder path could reach it.

The name Comet gives its output files no longer depends on the run folder's
path -- Comet is given only the spectrum file's base name and writes in the
run's ``outputs/comet`` folder -- so deeply nested run folders no longer meet
this limit; only the two paths above do.

A byte is one plain English character; an accented or non-Latin letter takes
two or more. In practice, paths of a few hundred characters are well inside
these limits. Windows' own 260-character limit on paths has not been tested
with CometGUI.

A tool will not install
=======================

The Tool Manager row says *"the last install attempt did not succeed"* and,
under it, which install step failed and why. The common causes:

* **"SHA-256 mismatch"** -- the downloaded bytes are not the ones CometGUI
  expects, so they are thrown away and never run. Usually a network proxy or a
  damaged download; press **Install** again. If it repeats, something between
  you and the download site is changing the file.
* **"the pinned artefact is no longer available upstream: HTTP 404"** -- the
  tool's publisher has removed the file. CometGUI keeps no copy of any tool, so
  it cannot install that version; choose another version, or register a copy
  you have.
* **No network.** The step that failed is the download; press **Install**
  again when you are back online.

Full list: :ref:`tool-manager-failed-install`.

A tool will not start
=====================

* **Windows: a missing ``MSVCP140.dll`` or ``VCRUNTIME140.dll``.** Comet and
  Percolator need Microsoft's Visual C++ runtime. The row says which file is
  missing; install the Visual C++ Redistributable from Microsoft and try
  again. CometGUI never reports this as a missing capability.
* **Linux: Percolator 3.07.1 needs a newer system.** It needs glibc 2.34 or
  newer. On an older Linux the row says the build cannot run on this host and
  names 3.06.5 as an alternative, which runs on older systems and also writes
  the XML Limelight needs.
* **macOS, Intel: no Comet.** The Comet developers publish no Comet for an
  Intel Mac. The Tool Manager says so and offers to register a Comet you built
  yourself (:ref:`tool-manager-no-managed-build`).
* **Any platform: "CometGUI did not start ..."** followed by a part of a
  command line: on Windows, a name holds a letter this computer's code page
  cannot hold; see :doc:`known_limitations`.

What each row's diagnostic means: :ref:`tool-manager-diagnostics`.

The run stops before Percolator
===============================

* **The merged PIN has no decoys.** Percolator needs both target and decoy
  matches. Check your decoy settings (``decoy_search``, or a FASTA that already
  holds decoys with the right ``decoy_prefix``): :doc:`decoys`.
* **On a Mac with Apple silicon, Rosetta 2 is missing** and the selected
  Percolator needs it: `Rosetta 2 on a Mac with Apple silicon`_.
* **The run's folder, or Percolator's own path, holds "&" or "<"** and
  Limelight conversion is on: :ref:`known-limitations-xml-characters`.

Warnings you can expect
=======================

**"the number of negative samples read is too small to perform a correct
classification"** -- Percolator's warning when it has few decoy matches to
learn from. It is expected on small searches; the run finishes normally.
:ref:`percolator-few-decoys-warning`.

**"Comet listed the same peptide ... twice for one spectrum"** -- CometGUI
left Comet's second listing of the same match out before Percolator. Comet's
files are unchanged, and the run records it.
:ref:`percolator-repeated-psm-rows`.

A search finds few or no identifications
========================================

CometGUI does not judge the science of a search, but these are the usual
causes, roughly in order:

* the **mass tolerances** do not suit the instrument -- check the search
  preset you chose (:doc:`comet_parameter_presets`);
* the **FASTA** is for another organism, or the wrong file was chosen;
* the **enzyme** or **variable modifications** do not match how the sample was
  prepared (:doc:`variable_modifications`);
* the q-value cutoff in the Results section is stricter than you meant
  (:doc:`results`).

The Provenance section shows every Comet setting the run used, with where
each value came from and whether it differs from the release's default -- the
quickest way to see what the search actually did.

CometGUI will not open
======================

* **macOS or Windows warns that the application cannot be checked.** The
  packages are not signed in this release:
  :ref:`known-limitations-unsigned`.

Another CometGUI is using the project
=====================================

**"... is open in another CometGUI"** (or *locked by* another) in the Run
section's check. Only one CometGUI at a time can use the project. Close the
other one; CometGUI tries again at its next check.
