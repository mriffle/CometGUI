.. _user-workflow:

===================
The search workflow
===================

A **run** is one search: Comet searches each of your spectrum files against
your FASTA, CometGUI combines Comet's results, and Percolator rescores them
together and gives every match a q-value. Everything a run reads is checked
first, everything it writes goes into the run's own folder, and everything it
did is recorded (:doc:`provenance`). Your spectrum files and FASTA are never
changed.

This page says what happens in a run, in order, and where its files go. How
to start one is on :doc:`getting_started`.

.. contents:: Contents
   :depth: 2
   :local:

Before the run: the check
=========================

Whenever you change a setting or the spectrum files, the Run section checks
the whole run again, and **Run** stays disabled until the check has finished
and found nothing that would stop it. It checks, among other things:

* every Comet setting, on its own and in combination (:doc:`comet_parameters`);
* that the Comet and Percolator to be used are installed, are the builds
  that were selected, and still have the checksums they were installed with;
* that each spectrum file and the FASTA exist and can be read, and that the
  FASTA and your decoy settings make decoys exactly once (:doc:`decoys`);
* that no folder or file name would make a tool fail or write an unreadable
  file (:doc:`known_limitations`).

Each problem is listed in words that name the setting, file or folder. The
same check runs again at the start of the run itself, so nothing reaches Comet
without passing it.

The stages
==========

The stage stepper in the Run section shows the run's stages as they happen:

#. **Inputs** -- the checksums (MD5 and SHA-256) of every spectrum file and of
   the FASTA are taken and recorded.
#. **Validate** -- the check above, made again for this run.
#. **Comet** -- CometGUI writes the run's ``comet.params`` once, from your
   settings; builds a Comet index of the FASTA first when you asked for one;
   runs Comet once per spectrum file (several at once, when the computer has
   the cores); checks every file Comet wrote; and **merges** Comet's
   per-file results into one file for Percolator (the *merged PIN*).
#. **Percolator** -- Percolator rescores the merged PIN; CometGUI then reads
   its results back and checks them (:doc:`percolator`).
#. **Results** -- CometGUI builds the tables the Results section shows and
   seals the run's provenance record.

The stepper also shows PDV, Limelight XML and Limelight Upload as optional
stages. They are not part of a search: you start them yourself, on a finished
run, from the Visualisation and Limelight sections (:doc:`pdv`,
:doc:`limelight`).

**One thing CometGUI does to Comet's results before Percolator.** Comet
occasionally lists the same modified peptide twice for one spectrum, with two
scores. When merging, CometGUI keeps the first listing and leaves the second
out, says so in a warning, and records it; Comet's own files are not changed.
Why, and where it is recorded: :ref:`percolator-repeated-psm-rows`.

**When a stage fails**, the run stops there, the Run section says which step
failed and why, and the stages after it do not start. **Cancel** stops a run
at any point. Either way the run's folder keeps what was written, and its
record marks every file written by a step that did not finish as *partial* --
not to be used as a result of this run (:doc:`provenance`).

Where a run's files go
======================

CometGUI keeps one **project** inside your user account's application data
folder:

* Windows: ``%APPDATA%\CometGUI\projects\default``
* macOS: ``~/Library/Application Support/CometGUI/projects/default``
* Linux: ``~/.local/share/cometgui/projects/default`` (or under
  ``$XDG_DATA_HOME`` when that is set)

Each run gets its own folder under ``runs/``, named by when it was created --
for example ``20260828T231500Z-run-0001``. In it:

* ``parameters/`` -- the exact ``comet.params`` the run used, and the
  Percolator settings;
* ``outputs/comet/`` -- Comet's own results for each spectrum file (pepXML and
  PIN);
* ``inputs/pin/merged.pin`` -- the merged PIN Percolator read;
* ``outputs/percolator/`` -- Percolator's own results, made read-only;
* ``logs/`` -- one log per program the run started;
* ``provenance/`` -- the run's record;
* ``results/`` and ``exports/`` -- what CometGUI derived from the results, and
  the tables you export.

The full layout is in :doc:`reference/project_format`. The Provenance section's
**Open file location** opens a run's folder. CometGUI offers no way to choose
another project folder in this release (:doc:`known_limitations`).

Running again
=============

After a run, the Run section shows a **rerun preview**: what pressing **Run**
again would do with the current settings -- which steps would execute again
because something they depend on changed, and which results would be reused
from the earlier run. Change only a Percolator setting, for example, and
Comet's results are reused; change a Comet setting or a spectrum file, and
Comet runs again. Every run is a new run in its own folder; an earlier run is
never changed.

To rescore a finished run with another Percolator or other Percolator
settings without searching again, use **Rerun Percolator** in the Percolator
section (:doc:`percolator`), or, for Limelight, the rerun the Limelight section
offers (:doc:`limelight`). It creates a new run from the earlier run's merged
PIN, after checking that the file has not changed.
