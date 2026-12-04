.. _ref-command-examples:

================
Command examples
================

This page shows the commands CometGUI runs, so that you can see exactly what
a run did and repeat a step by hand. They are shown as **argument arrays** --
one argument per element, never a shell string to be split -- because that is
how CometGUI starts every program: nothing is passed through a shell, and a
path with a space in it is one argument, not two.

**The exact array of every program a run started is in that run's
provenance**: ``tools[].argv`` in ``provenance.json``, with the working
directory and the environment it was given, and the Tools part of the
Provenance section (:doc:`/provenance`). The examples below have the shape of
those records; where this page and a run's record differ, the record is what
ran. ``<run>`` stands for the run's folder (:doc:`/workflow`).

.. contents:: Contents
   :depth: 2
   :local:

Comet: one command per spectrum file
====================================

::

    <comet>
      -P<run>/parameters/comet.params
      -N<base>
      <the spectrum file's absolute path>

* **Working directory:** ``<run>/outputs/comet``, so Comet writes
  ``<base>.pep.xml`` and ``<base>.pin`` there.
* **Environment** (as recorded on Linux): exactly ``LANG=C.UTF-8``, built by
  CometGUI rather than inherited, so that numbers are written with a decimal
  point whatever your own settings say.
* Comet's options take their value **attached** (``-P<file>``, not ``-P
  <file>``), as Comet's own help text writes them.
* ``-P`` is always the run's own archived parameter file -- the file
  CometGUI wrote once and recorded the checksum of. The database is named
  inside it (``database_name``); a run may instead give it as
  ``-D<database>``, and its record says which.
* ``<base>`` is the spectrum file's name without its extension. It is a bare
  name, not a path: Comet writes it at the start of every identifier in the
  PIN, so giving a path would put your folder names into every result table.
* There is exactly one spectrum file per command. (Given two, Comet ignores
  ``-N`` and writes its results beside your spectrum files.)

Two commands of one run differ only in ``-N`` and the spectrum file.

Percolator: one command per run
===============================

With Limelight conversion switched on and a build that accepts every option::

    <percolator>
      --results-psms           <run>/outputs/percolator/psms.tsv
      --results-peptides       <run>/outputs/percolator/peptides.tsv
      --decoy-results-psms     <run>/outputs/percolator/decoy-psms.tsv
      --decoy-results-peptides <run>/outputs/percolator/decoy-peptides.tsv
      --weights                <run>/outputs/percolator/weights.txt
      -X                       <run>/outputs/percolator/pout.xml
      --seed 1  --num-threads 3  --testFDR 0.01  --trainFDR 0.01  --maxiter 10
      --no-analytics
      <run>/inputs/pin/merged.pin

* **Working directory:** ``<run>/outputs/percolator``; **environment** (as
  recorded on Linux): exactly ``LANG=C.UTF-8``.
* ``-X`` and its file appear only when Limelight conversion is on and the
  build was seen to write XML. An option the build was not seen to accept is
  left out, and the run's record says which and why.
* ``--no-analytics`` stops Percolator from sending usage statistics; it is on
  every run whose build accepts it.

Each option, its capability and its source: :doc:`percolator_options`.

The Limelight converter
=======================

Started from the Limelight section on a finished run::

    <java> -jar <the converter's JAR>
      -c parameters/comet.params
      -p outputs/percolator/pout.xml
      -d inputs/pepxml
      -f <the FASTA's absolute path>
      -o outputs/limelight/limelight-1.xml.partial
      -q 0.01

* **Working directory:** ``<run>``, which is why the run's own files are named
  relative to it. The FASTA, which is outside the run, keeps its absolute path
  -- and so appears in the uploaded file (:ref:`limelight-what-the-file-shows`).
* ``-d`` is ``outputs/comet`` when the merge left no row out
  (:ref:`percolator-repeated-psm-rows`).
* The converter writes to a ``.partial`` name; CometGUI checks the file and
  only then gives it its final name.

The array is recorded in the conversion's ``limelight.converting`` event in
the run's ``provenance/events.log`` (:doc:`/limelight`).

Repeating a step by hand
========================

1. Copy the array from the run's provenance record, element by element.
2. Run it from the recorded working directory, with the recorded environment.
3. Write somewhere else: point ``-N``, the Percolator output options or
   ``-o`` at a folder of your own, so that the run's own files -- which its
   record holds the checksums of -- are left as they are.

The program itself is identified in the record by version and SHA-256; the
Tool Manager shows where the installed copy is.
