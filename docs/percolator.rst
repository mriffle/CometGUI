.. _user-percolator:

==========
Percolator
==========

Percolator re-scores Comet's matches: it learns, from the target and decoy
matches of your own search, which matches are trustworthy, and gives each one
a q-value. CometGUI runs it on the merged result file Comet writes for all your
spectrum files together (the *merged PIN*).

This page explains which Percolator CometGUI uses, why, and what each setting
in the **Percolator** section does. In one sentence: **CometGUI picks the
newest Percolator that can do everything the run needs, tells you when that is
not the newest one and why, and records the choice.**

.. note::

   Written for Phase 09 (Percolator Adapter and Version Capabilities) on
   2026-10-08, against the application as built, and brought up to date for
   the release in Phase 16. Everything described here as measured was
   measured on Linux x86-64 unless it says otherwise. On hosted Windows and
   Apple-silicon machines CometGUI has since installed Percolator 3.07.1 and
   seen it write its XML; what has and has not been run on each platform is
   on :ref:`platform-support-percolator-limelight`. The results tables and the learned
   weights view, built in Phase 10, have their own pages (:doc:`results`,
   :doc:`learned_feature_weights`), and so, since Phase 12, has Limelight
   conversion (:doc:`limelight`). This page says only what the Percolator
   section itself does.

.. contents:: Contents
   :depth: 2
   :local:

Which Percolator runs
=====================

Why the version matters
-----------------------

Percolator versions differ in one way that matters to CometGUI. **Percolator
3.09 can no longer write Percolator XML** (its "pout XML" output), and the
Limelight converter needs exactly that file. Every other output CometGUI uses
-- the PSM and peptide tables, the decoy tables and the learned feature
weights -- comes from 3.06.5, 3.07.1 and 3.09 alike. So:

* if you do **not** want Limelight conversion, the newest Percolator
  CometGUI offers is the best choice, and CometGUI uses it. That is 3.09:
  Percolator 4.00 and 4.00.01 exist upstream but are **not offered in this
  release** (the owner's decision of 2026-11-27) -- they write no XML either,
  and they train differently, so their results differ from 3.09's;
* if you **do**, CometGUI must use a Percolator that writes XML, and today the
  newest release that publishes such a build for Linux, Windows and macOS
  alike is **3.07.1** (``D-002``).

The default: "latest compatible"
--------------------------------

CometGUI does not have a built-in favourite version. Each time the list of
Percolator builds changes, or you switch Limelight conversion on or off, it
works the default out again: **the newest Percolator on this computer that has
been seen to do everything the switched-on stages need.** "Seen" is meant
literally -- CometGUI runs every Percolator it installs or registers on a small
test input and records what it actually does (see `What CometGUI checks before
it trusts a build`_). A claim it has not seen does not count.

What that gives today:

.. list-table::
   :header-rows: 1
   :widths: 30 35 35

   * - Situation
     - Limelight conversion off
     - Limelight conversion on
   * - Linux, managed builds only
     - 3.07.1 -- 3.09 publishes no Linux build CometGUI can install
       (``D-003``)
     - 3.07.1
   * - Linux, with 3.09 registered as your own binary
     - **3.09**, the newest offered
     - **3.07.1**, and CometGUI says it passed over 3.09 because 3.09 cannot
       write XML
   * - Windows
     - 3.09 (it must be installed from the :doc:`tool_manager` before it can
       run)
     - 3.07.1

**On a Mac**, 3.07.1's ability to write XML is, until you install it on your
computer, a claim from CometGUI's tool list rather than something CometGUI has
watched it do there, so it does not count yet. Until 3.07.1 is
installed, switching Limelight conversion on reports conversion as unavailable
and says that installing 3.07.1 will check it. This is deliberate: CometGUI
does not promise what it has not seen. (Upstream's 3.09 for macOS is for Apple
silicon only, and needs macOS 15.)

If a future Percolator release can write XML again, it becomes the default for
Limelight runs as soon as it is added to CometGUI's tool list and installed. No
part of CometGUI needs to change for that.

The Limelight switch, and the notice it gives
---------------------------------------------

The **Limelight conversion** check box in the Percolator section is how you
tell CometGUI whether this run needs Percolator XML. It is off by default.
Switching it changes the default Percolator when it has to, and a notice under
it says exactly what happened, for example::

    The default Percolator changed from 3.09 (registered local binary) to
    3.07.1 because Limelight conversion was switched on and needs XML_OUTPUT.

If nothing changed, the notice says that too. ``XML_OUTPUT`` is the name of
the capability "writes Percolator XML" (the full list is on
:doc:`reference/percolator_options`).

The switch only decides which Percolator runs and whether it is asked for XML.
The conversion itself is done in the Limelight section (:doc:`limelight`), and
only a run whose Percolator wrote XML can be converted there.

When a newer version was passed over
------------------------------------

When the default is not the newest Percolator on this computer, the section
lists every newer build it passed over and the reason, naming the version and
what it lacks::

    Using Percolator 3.07.1 rather than 3.09 (registered local binary)
    because 3.09 (registered local binary) lacks XML_OUTPUT, which Limelight
    conversion needs (the Limelight converter reads the Percolator XML that
    XML_OUTPUT writes).

The same sentence is written into the run's provenance record, so the answer
to "why did this run use an older Percolator?" is still there a year later.

Choosing a different version
----------------------------

The version list offers every Percolator that is installed or registered here,
with the default marked "the resolved default". You may choose another one.
Your choice is kept until you press **Use the default**, choose the default
again, or the build you chose disappears -- and the run's provenance records
that the build was your choice, not the default.

A managed build that is not installed is named under the list as installable
from the Tool Manager section; it cannot be chosen for running until it is
installed. If the default itself is not installed yet, **Run** says so and is
blocked until you install it.

If you choose 3.09 with Limelight conversion switched on, the run still works:
CometGUI does not ask 3.09 for XML it cannot write, and records that the XML
was not requested and why. That run cannot be converted for Limelight; see
`Rerunning Percolator with a compatible version`_.

Advisories
----------

Some versions come with caveats, shown in the section whenever that version is
selected and written into the run's provenance. They are part of CometGUI's
tool list, word for word. For example:

* **3.07.1** predates two changes: 3.08 switched the default way of
  computing posterior error probabilities (PEP) to I-splines, and 3.08.1 and
  3.09 fixed PEP values above 1.0 (upstream issue #394). So a 3.07.1 run
  computes PEP the older way, and a PEP above 1.0 can appear in its output.
  This is the price of XML today: the only alternatives are a version that
  cannot write XML at all, or building Percolator from source, which this
  project does not do.
* **3.06.5** is two release lines behind and is carried because it runs on
  older Linux systems; it is not a recommended default, and its handling of
  peptide protein identifiers is known to differ from later releases.
* Platform caveats, such as the Windows build needing a Visual C++ runtime, or
  the x86-64 macOS build needing Rosetta 2 on Apple silicon. Without Rosetta 2
  such a build is not installed and the Percolator stage does not start;
  CometGUI says so and gives the command that installs it
  (:ref:`platform-support-rosetta`).

When Limelight conversion is unavailable
========================================

If no Percolator on this computer has been seen to write XML, the section says
**Limelight conversion is unavailable**, explains why in one paragraph, and
offers the two documented remedies:

#. **Register a local Percolator binary** that can write Percolator XML (see
   below). CometGUI checks it and offers Limelight conversion if it does.
#. **Convert on a computer whose platform has an XML-capable Percolator**,
   rerunning Percolator there from this run's merged PIN.

The default then falls back to the newest Percolator that *can* run here, so
you still get your rescored results; only the conversion is unavailable.

Two causes have their own words:

* **On a Mac with Apple silicon without Rosetta 2**, the XML-capable builds
  cannot run, and the paragraph says that Rosetta 2 is needed and how to
  install it (:ref:`platform-support-rosetta`).
* **When the Percolator's folder holds "&" or "<"** -- for the builds CometGUI
  installs, that means your home folder's name holds one -- Percolator cannot
  write a readable XML file. The paragraph names the folder and the character,
  and says that searches still run and only the Limelight export is affected.
  The same words appear on the Tool Manager's Percolator row, in the Run
  section and in the run's warnings. This is a known limitation of this
  release, with what to do instead: :ref:`known-limitations-percolator-folder`.

Registering your own Percolator
===============================

**Register a local Percolator binary...** in the Percolator section lets you
point CometGUI at a Percolator already on your computer. CometGUI runs it to
read its version, refuses anything older than 3.05 or anything that is not
Percolator, records its checksums, and runs the same capability check as for a
managed install. The result appears in the version list as a "registered local
binary", with an advisory that CometGUI did not download it and cannot vouch
for where it came from.

This is also the only way to use **3.09 on Linux**. Upstream publishes no
Linux build of 3.09 that CometGUI can install: its ``.deb`` needs a newer C
library than most current Linux systems have, and its ``.rpm`` needs Boost
libraries it does not ship. This was decided and recorded (``D-003``): an
absent entry is honest; a fabricated one is not.

A registration lasts until CometGUI exits; it is not yet remembered between
sessions (:ref:`tool-manager-limits`).

What CometGUI checks before it trusts a build
=============================================

Every Percolator is checked by running it, once, when it is installed or
registered -- never by reading its version number or its help text. The check
runs the build twelve times on a small synthetic input of 64 target and 64
decoy rows, once per capability, and keeps a capability only if the build
visibly did it: the file it was asked to write exists with the expected rows,
or the run with that one option completed and produced its results. One
unsupported option therefore cannot hide another. It takes a few seconds per
build.

On Linux this check found that 3.06.5 and 3.07.1 can do all twelve things
CometGUI asks of a Percolator, and that 3.09 can do all of them except the two
XML ones. A build installed by an earlier version of CometGUI, whose check
knew about fewer capabilities, is shown as not installed until it is installed
again, so that it is checked again rather than believed.

.. _percolator-windows-xml-repair:

Percolator's XML on Windows
===========================

**What happens.** On Windows only, when Percolator 3.07.1 writes a path that
holds a non-English letter (an accented letter, say) into its XML file, it
writes that letter in the wrong encoding, and the file becomes unreadable for
the Limelight converter. When that happens, **CometGUI re-writes only that one
entry -- the record of Percolator's own command line -- in a copy of the file.
Scores and results are not touched.** Every other byte of the copy is
Percolator's own.

**What you find in the run's folder:**

* ``outputs/percolator/pout.percolator-original.xml`` -- Percolator's own file,
  unchanged, byte for byte;
* ``outputs/percolator/pout.xml`` -- CometGUI's copy with that one entry
  repaired. This is the file CometGUI and the Limelight converter read.

**When it happens, and when it does not.** Only on Windows, only when the
XML was asked for (Limelight conversion switched on), and only when that
entry is actually wrong. A file that is already correct -- the usual case,
when every folder involved has plain English names -- is left exactly as
Percolator wrote it, and no original copy is made. On Linux and macOS the
repair never runs.

**Only when it is safe.** CometGUI repairs the file only if everything outside
that entry is already correct, and only if the repaired copy then reads back
as valid XML. Otherwise the run stops with a message naming the file, and
nothing is written. The entry is decoded with the code page Windows actually
used for this computer (read when the run starts, never assumed).

**What the run records.** The run's provenance says that the repair was made,
in which file and which element (``command_line``), with which code page, and
both files' checksums; see :ref:`what the provenance page says about it <provenance-windows-xml-repair>`.

**Why.** Percolator copies its own command line into its XML file in the
Windows code page, although the file declares the international encoding
(UTF-8). Because CometGUI keeps the tools it installs inside your user
account's application data folder, a Windows account name with an accented
letter would otherwise have made Limelight export impossible, with nothing you
could move. CometGUI's check of a Percolator build when it is installed applies
the same repair, so that such a build is correctly seen to write XML. Comet's
results file gets the same kind of repair on Windows:
:ref:`comet-windows-pepxml-repair`.

.. _percolator-few-decoys-warning:

"The number of negative samples read is too small"
==================================================

On a small search you may see this warning from Percolator, in the Console
and in the run's Percolator log::

    Warning : the number of negative samples read is too small to perform a
    correct classification.

**What it means.** Percolator learns to tell good matches from bad ones by
comparing your target matches with decoy matches (the *negative samples*).
It prints this warning when it has few decoy matches to learn from -- about
five for each feature in the merged PIN, roughly a hundred for Comet's
features. This is expected on small inputs: one or two spectrum files
searched with one result per spectrum, or a small FASTA, where few spectra
have a decoy as their best match.

**What CometGUI does.** Nothing: Percolator still trains and scores the run,
and the run finishes normally. The project's own small test search, which is
converted for Limelight, prints this warning every time; the project's owner
judged that acceptable (``D-020``). For a search whose results you will rely
on, more spectra -- or more results per spectrum (``num_results``) -- give
Percolator more decoys to learn from.

.. _percolator-repeated-psm-rows:

When Comet lists the same match twice
=====================================

**What happens.** Occasionally Comet lists the same modified peptide twice for
one spectrum, with two different scores. Before Percolator runs, CometGUI
**leaves out the second listing** -- a row of the merged PIN that repeats an
earlier row's spectrum file, scan, charge, modified peptide and target-or-decoy
label -- and keeps the first. The spectrum is then scored once for that
peptide.

**Why.** Percolator and the Limelight converter would otherwise see two rows
for one match; the converter would mix the two rows' scores in one result.

**Where you see it.** Each row left out is a warning in the Console and in the
run's warnings, for example::

    Comet listed the same peptide, GGHM[15.9949]DDGGYSMNFNMSSSR, twice for one
    spectrum -- scan 11483 at charge 2 in k562_3.mzML -- with two different
    scores. CometGUI kept the first listing (rank 1) and left the second (rank
    3) out before Percolator, so the spectrum is scored once for that peptide.
    Comet's own files are unchanged.

**Where the run records it.** The merge's event in the run's provenance event
log (``provenance/events.log``) records how many rows were left out and, for
each, the file, scan, charge, peptide, rank and the row it repeats. Comet's
own files are never changed: when a row is left out, the Limelight converter is
given copies of Comet's pepXML files without those listings, kept in the run's
``inputs/pepxml/`` folder; the copies and their checksums are recorded in the
same event log. See :ref:`what the provenance page says about it <provenance-repeated-psm-rows>`.

Usage analytics are switched off
================================

Left to itself, Percolator sends usage statistics to Google Analytics every
time it runs. **CometGUI always tells it not to**, by passing
``--no-analytics``: on every run of the check above (the very first run of
the check is the one that finds out whether the build accepts the switch, and
every run after it carries the switch), on every search, and on every rerun.
This is not a setting; there is nothing to turn on or off.

It is checked like every other option: a build is given ``--no-analytics``
only if the check saw it accept it. All three versions CometGUI knows --
3.06.5, 3.07.1 and 3.09 -- accept it. A build that does not is still used, but
it cannot be stopped from sending its statistics, and the run's provenance
record says so. The one other moment CometGUI starts Percolator, reading its
version from its help text when it is installed or registered, happens before
the check and so is not given the switch.

The settings
============

Two filters, and two learning thresholds that are not filters
-------------------------------------------------------------

Two pairs of numbers in this section both default to 0.01, and they are
easily confused. They are different things.

**The PSM and peptide q-value filters** (on the section's main page) decide
which results you *see and export*: a PSM is shown when its q-value is at or
below the PSM filter, and a peptide when its q-value is at or below the
peptide filter. Each is 0.01 by default, may be anything from 0 to 1, and is
set independently of the other. Changing them **never reruns Percolator or
any other tool** and never changes Percolator's output files. They are the
same two filters the Results section shows: change them in either section and
both show the new value (see :doc:`results`).

**testFDR and trainFDR** (under **Advanced settings**) are part of
Percolator's own learning: ``trainFDR`` decides which matches Percolator
trains on, and ``testFDR`` the false discovery rate at which it chooses its
best model and reports its results. Changing them changes what Percolator
computes, so they take effect only when Percolator runs. Their descriptions on
screen say they are not the display filters (``R-PERC-04``).

Advanced settings
-----------------

.. list-table::
   :header-rows: 1
   :widths: 22 14 64

   * - Setting
     - Default
     - What it does
   * - ``testFDR``
     - 0.01
     - Learning threshold; see above. Greater than 0 and at most 1.
   * - ``trainFDR``
     - 0.01
     - Learning threshold; see above. Greater than 0 and at most 1.
   * - Random seed
     - 1
     - Decides how Percolator splits your matches for cross-validation. Fixed
       by default, and always recorded, so a run can be reproduced
       (``R-PERC-05``). From 1 to 20000.
   * - Maximum iterations
     - 10
     - The most training iterations Percolator runs. From 1 to 1000.
   * - Thread count
     - 3
     - How many threads Percolator trains with. Changes how long a run
       takes, not its results. From 1 to 128.

The defaults are Percolator's own, written down so that every run records
them. A value CometGUI cannot accept is refused beside its field, the field
keeps what you typed, and **Run** stays blocked until it is corrected.

A setting the selected build was not seen to accept is marked "Not supported
by this build" and is not passed to it; the run's provenance records that it
was not passed and why. If the seed in particular is not passed, provenance
records ``not-passed`` as the seed that ran, never a seed that was not used.
On the three versions CometGUI manages, every setting is accepted.

Rerunning Percolator with a compatible version
==============================================

If a run used a Percolator that cannot write XML -- 3.09, say -- and you then
want to convert it for Limelight, you do not need to search again. Switch
Limelight conversion on, so that the section selects an XML-capable build,
and press **Rerun Percolator** (under the settings). CometGUI shows what the
rerun will do before it starts, and then:

* creates a **new run**, which records which run it came from;
* reuses that run's merged PIN -- after checking that the file has not changed
  since the original run recorded its checksum; if it has, the rerun is
  refused, naming the file and both checksums;
* runs **Percolator only**. Comet is not run again; the new run's record
  refers to the original run's Comet search instead;
* leaves the **original run exactly as it was**, byte for byte.

The same button reruns Percolator with other settings or another build in
general; it is refused when nothing that Percolator depends on has changed. It
works from the last run of the current session. A rerun cannot itself be
rerun; rerun the original instead. The Limelight section offers the same rerun
for the run chosen in Results, labelled with the version it will use (for
example **Rerun Percolator with 3.07.1 for Limelight**; :doc:`limelight`).

What is kept, and what is recorded
==================================

**Percolator's own output files are never changed** (on Windows, one line of
the XML file is repaired in a copy and Percolator's original is kept beside
it: `Percolator's XML on Windows`_). After a successful run they are made
read-only in the run's ``outputs/percolator/`` directory:
``psms.tsv`` and ``peptides.tsv`` (the target results), ``decoy-psms.tsv`` and
``decoy-peptides.tsv``, ``weights.txt`` (the learned feature weights), and
``pout.xml`` only when XML was needed and the build can write it. Filtering
and export read them and write elsewhere (``R-PERC-07``).

Before Percolator starts, the merged PIN is checked: it must exist, have the
columns Percolator needs, contain readable numbers, and contain **both target
and decoy rows**. A merged PIN with no decoys stops the run with a message
naming your decoy settings, and Percolator is not started (``R-DEC-04``; see
also :doc:`decoys`).

The run's provenance record (:doc:`provenance`) holds, for Percolator:

* the version, whether it was managed or your own binary, its SHA-256, and the
  capabilities its check observed;
* whether it was the default or your choice, why the default was what it was,
  and each newer version passed over with what it lacked;
* the advisories shown for it;
* the exact command it ran -- including ``--no-analytics`` -- and anything
  requested but not passed, with why (a build that could not be given
  ``--no-analytics`` is recorded here);
* the settings, including the seed that actually ran;
* every output file with its MD5 and SHA-256.

The exact keys are listed in :ref:`ref-provenance-format-percolator-settings`;
the options CometGUI passes are on :doc:`reference/percolator_options`.
