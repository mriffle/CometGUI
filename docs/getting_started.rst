.. _user-getting-started:

===============
Getting started
===============

This page is the shortest honest path through CometGUI: install the tools,
choose your spectra and a FASTA, pick a preset, run the search, and look at the
results. Each step links to the page that explains it properly.

Before you start, install CometGUI itself (:doc:`installation`), and have at
hand:

* one or more **spectrum files** -- mzML, mzXML, MGF or MS2 (Thermo RAW on
  Windows only);
* a **FASTA** file of protein sequences for your organism. CometGUI does not
  add decoy sequences to it; Comet makes decoys while it searches (or your
  FASTA may already hold them -- see :doc:`decoys`).

On **Windows**, keep both in a folder whose full path has only plain English
letters, digits and ordinary punctuation, such as ``C:\proteomics``: the FASTA
must be, and spectrum file names must be. (An accented letter in your Windows
account name, or in your spectra folder's path, is fine: CometGUI repairs the
file Comet writes, see :ref:`comet-windows-pepxml-repair`.) On every
platform, avoid ``&``, ``<`` and ``"`` in folder and file names. CometGUI
refuses such names before the search starts and says why
(:doc:`known_limitations`).

1. Install the tools
====================

Open the **Tool Manager** from the navigation. It
lists Comet, Percolator, PDV and the Limelight converter, each with a row per
version, and says for each whether it is installed, can be installed, or is not
available for your computer and why.

Press **Install** on the newest **Comet** and on the **Percolator** you need:

* if you will **not** send results to Limelight, the Percolator section's
  default (3.09 on Windows and on Apple-silicon Macs with macOS 15 or later,
  3.07.1 elsewhere);
* if you **will**, Percolator **3.07.1**, which writes the file Limelight
  needs (:doc:`platform_support`).

CometGUI downloads each tool from its publisher, checks it against the
checksum it expects, and runs it once to see what it can do. Nothing is
installed outside CometGUI's own folder. PDV and the Limelight converter can
be installed later, when you first need them. On a Mac with Apple silicon,
Percolator 3.07.1 needs Apple's Rosetta 2; CometGUI says so and how to
install it (:ref:`platform-support-rosetta`). More: :doc:`tool_manager`.

2. Choose your inputs
=====================

Open **Comet Parameters**. Its **Essentials** level starts with **Inputs**:

* press **Add spectrum files...** and choose your spectrum files; each shows
  whether it was found and can be read;
* set the **database** (``database_name``) to your FASTA file.

3. Choose a preset
==================

Still in Essentials, under **Search preset**, choose the preset that matches
your instrument -- low-, high- or mixed-resolution. CometGUI shows every
setting the preset would change, with your value and the preset's, **before**
anything changes; apply it if it is what you want
(:doc:`comet_parameter_presets`). Then check the precursor tolerance, the
fragment ions, the enzyme and the modifications below it. Any problem is
shown at the setting and in the summary at the top of the editor
(:doc:`comet_parameters`).

If you want Limelight conversion later, open the **Percolator** section and
switch on **Limelight conversion** now, before the run (:doc:`percolator`).

4. Run the search
=================

Open **Run**. Its check lists anything that would stop the run -- a setting
in error, a tool not installed, a file that cannot be read -- and **Run** stays
disabled until there is nothing left to fix. Press **Run**.

The stage stepper shows Comet and then Percolator as they run, and the
**Console** shows what each tool says. Comet searches each spectrum file, its
results are combined, and Percolator rescores them together. **Cancel** stops
the run; files a step had written before it stopped are kept, and the run's
record marks them *partial* -- not to be used as results. What a run
is and does: :doc:`workflow`.

5. Look at the results
======================

Open **Results**. It shows the newest run: a summary, the peptide-spectrum
matches (PSMs) and the peptides that pass the q-value cutoff (1% by default),
and the features Percolator learned to weight (:doc:`results`,
:doc:`learned_feature_weights`). From there you can:

* export the tables;
* look at a spectrum and its matched peptide in PDV (:doc:`pdv`);
* convert the run for Limelight and upload it (:doc:`limelight`);
* see exactly what the run did -- every tool version and checksum, every
  setting, every command -- in **Provenance** (:doc:`provenance`).

Everything the run wrote is in its own folder, and nothing in your spectrum
or FASTA folders is changed.

If something goes wrong
=======================

Read CometGUI's message first: it names the file, folder or setting
concerned. Then see :doc:`troubleshooting`.
