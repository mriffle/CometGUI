.. _user-release-notes:

=============
Release notes
=============

What changed in each release of CometGUI, including any change to the
scientific tools it installs or to which Percolator versions it offers, since
those change what a run can do.

.. contents:: Releases
   :local:
   :depth: 1

First release (1.0.0)
=====================

This is the first release of CometGUI. The version number, 1.0.0, is the one
the packages carry; the release date is set when the project's maintainer
publishes it.

What CometGUI does
------------------

CometGUI runs a complete Comet |rarr| Percolator search on your own computer,
from spectra and a FASTA to filtered results, and keeps a record of exactly
what it did.

* **It installs its own tools.** You install only CometGUI; it brings its own
  Java runtime. The Tool Manager downloads Comet, Percolator, the Limelight
  converter and PDV from their publishers' own release pages and checks every
  download against a SHA-256 checksum written into CometGUI before using it
  (:doc:`tool_manager`).
* **A parameter interface you can read.** Three levels -- Essentials,
  Advanced and Expert -- from the short list of settings a normal search
  needs to every parameter Comet has, each with its default, allowed values
  and help. Built-in presets,
  variable modifications and decoy strategies are explained on their own pages
  (:doc:`comet_parameters`, :doc:`comet_parameter_presets`,
  :doc:`variable_modifications`, :doc:`decoys`). The parameter reference is
  generated from the same description the application reads, so the two
  cannot disagree (:doc:`reference/comet_parameters_generated`).
* **The real workflow, step by step.** Comet searches each spectrum file,
  Percolator rescores the results, and each step's state is shown as it runs.
  After a run, a rerun preview shows which steps a change would run again and
  which results would be reused (:doc:`workflow`, :doc:`percolator`).
* **Results at 1% FDR**, PSMs and peptides, each filter changeable on its own,
  and the features Percolator learned to weight (:doc:`results`,
  :doc:`learned_feature_weights`).
* **Spectra in PDV**: select a PSM in the results and see its spectrum,
  annotated (:doc:`pdv`).
* **Limelight**: a Limelight XML file made from the run, and an upload to a
  Limelight server that happens only when you ask for it, after CometGUI has
  shown you the server and project (:doc:`limelight`).
* **Provenance.** Every run records the exact tool versions and checksums,
  the command each tool was started with, and the MD5 and SHA-256 of every
  input and output. The record exports as JSON or as a readable report, and
  can be checked against the files on disk (:doc:`provenance`).

The tools this release installs
-------------------------------

.. list-table::
   :header-rows: 1
   :widths: 30 70

   * - Tool
     - Versions offered
   * - Comet
     - 2026.02.2 and 2026.03.0 (no Comet is published for an Intel Mac)
   * - Percolator
     - 3.07.1 and 3.06.5 everywhere they are published, and 3.09 on Windows
       and on Apple-silicon Macs; 3.09 writes no XML, so Limelight conversion
       uses 3.07.1. Percolator 4.00 and 4.00.01 are not offered in this
       release.
   * - Limelight converter
     - 2.8.1
   * - PDV
     - 2.7.0

Which Percolator versions each platform gets, and where Limelight conversion
works out of the box, is on :doc:`platform_support`.

The packages
------------

* **Linux x86-64**: ``CometGUI-1.0.0-linux-x86_64.tar.gz``.
* **Windows x64**: ``CometGUI-1.0.0.msi``.
* **macOS**: ``CometGUI-1.0.0.dmg``, built on an Apple-silicon Mac.

Each comes with a ``SHA256SUMS`` file to check it against, and a software
bill of materials (SBOM) listing every component CometGUI is built from.
**The Windows and macOS packages are not signed, and the macOS one is not
notarised**, so each system warns you the first time you open it; what to do
is on :ref:`known-limitations-unsigned`. How to install: :doc:`installation`.

Known limitations
-----------------

What this release cannot do, and what to do instead, is listed in one place:
:doc:`known_limitations`. The ones most people meet first:

* on **Windows**, a letter outside plain English in the folder of a file Comet
  reads through its parameter file (such as the FASTA) or in a spectrum
  file's own name, and any letter the computer's code page cannot hold, is
  refused before the run starts, with a message naming it;
* on **every platform**, "&", "<" and '"' in some folder names and three Comet
  settings stop the tools from writing a readable results file, so CometGUI
  refuses them or says that Limelight export is unavailable;
* on an **Apple-silicon Mac**, Percolator 3.07.1 and 3.06.5 need Apple's
  Rosetta 2;
* CometGUI keeps its one project in a fixed place in your account, and a
  Percolator or Comet you register yourself lasts only until CometGUI exits.

.. |rarr| unicode:: U+2192
