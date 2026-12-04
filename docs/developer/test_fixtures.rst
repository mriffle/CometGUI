.. _dev-test-fixtures:

=============
Test fixtures
=============

This page is for a developer who has to run, change or rebuild the real data
CometGUI's tests search: two spectrum files and one protein database. It was
written by Phase 16 (``phases/PHASE-16-release.rst``, *The CI fixture*), work
unit 2, on 2026-11-12, when the database stopped being the whole human
proteome and became a subset cut to suit the spectra. It records what that
subset is, how it was chosen, what was measured to size it, the check that
decides whether a candidate is fit, and everything in the repository that the
change of database touches.

Everything here was measured on one Linux x86-64 host. Nothing has been run on
macOS or Windows; see :ref:`dev-test-fixtures-limits`.

.. contents:: Contents
   :depth: 2
   :local:

.. _dev-test-fixtures-what:

What the fixture is
===================

Three files, decided by the owner (``DECISIONS.rst``, ``D-006`` and
``D-018``).

.. list-table::
   :header-rows: 1
   :widths: 34 12 54

   * - File
     - Kept
     - What it is
   * - ``20100614_Velos1_TaGe_SA_K562_3.mzML``
     - fetched
     - Human K562 lysate, LTQ Orbitrap Velos, data-dependent HCD; 728 MS2
       spectra. From ``crux-toolkit``'s smoke tests at commit ``fc6335cc``,
       SHA-256 ``cbd0c1b3...0bc7`` as served. Never committed: the terms it
       is redistributed under have not been established (``D-006``,
       amendment to part 1).
   * - ``20100614_Velos1_TaGe_SA_K562_4.mzML``
     - fetched
     - The same, 610 MS2 spectra, SHA-256 ``d30aa5af...8cfa`` as served. A
       second file, so that the multi-file run model is exercised.
   * - ``fixtures/human-k562-subset/uniprot-human-2026_02-k562-subset.fasta``
     - committed
     - 3,698 of the 20,652 records of the UniProt human reference proteome,
       release 2026_02: 2,539,164 bytes, SHA-256
       ``bd252b62568d88881e0d13bcdfaa6b9db96666af0ba08fc51863fcd7bdec1b34``.
       ``ATTRIBUTION.txt`` beside it carries UniProt's licence statement
       (CC BY 4.0) and the changes made; ``accessions.tsv`` lists every kept
       accession.

Both spectrum files arrive from that address with carriage returns added in
transit, which breaks their index; every reader in the tests searches a copy
with the carriage returns removed (``D-006``). The fixture's digest -- the one
the reviewed goldens are keyed by, :ref:`dev-testing-version-matrix` -- over
the two files as served and this FASTA is
``1d530d5bc575bb240eb25c0b1d03622f28295cc8173904467264602908194f26``.

**Why the FASTA is a subset.** The owner, 2026-11-12: *"We shouldn't use a
FASTA for the whole proteome, it's unnecessarily large. Add to phase 16 a step
to get the FASTA and suitably filter it for our data, so that our CI will
still run successfully, but not with an overly large FASTA."* The whole
proteome is 13,731,881 bytes and is served only from an address whose content
changes at every UniProt release, so it can be neither committed sensibly nor
fetched by checksum for long. The subset is 18% of its size, is committed, and
Comet searches it in 2.6 s a file where the whole proteome takes 9.3 s (four
threads, this host).

**The fixture directory.** ``bash scripts/fixtures/fetch-fixture.sh`` makes
it, in ``scratch/fixture-ci`` by default (gitignored; never under
``fixtures/``): the two spectrum files fetched from the pinned commit and kept
as served, and a copy of the committed FASTA, each checked -- the spectra
against the fetcher's pins as served and, with their carriage returns removed,
against the LF pins every reader holds its copy to; the FASTA against the
digest its accession list pins and as ``fixture-fasta.sh describe`` checks it.
It refuses, naming the file, a checksum mismatch, a missing file, an altered
FASTA and any other ``*.mzML`` or ``*.fasta`` beside them, and never fetches
the proteome; ``fetch-fixture.sh verify`` checks a directory without the
network and ``fetch-fixture.sh self-test`` shows each refusal red offline (11
cases, about 8 s). The version matrix and its goldens, the determinism and
performance suites' fixture parts, the end-to-end tiers and the acceptance
check all read this directory since 2026-11-27 (Phase 16 unit 5d), and every
other test and gate harness that reads the spectra since 2026-11-28 (unit
5e): nothing reads the old local fixture, ``scratch/fixture``, any more.

**What else reads the FASTA.** The real-binary tests of ``cometgui-tools`` and
``cometgui-params-comet`` search a cut of the committed file since 2026-11-13
(:ref:`dev-test-fixtures-moved`), and the tests that cancel a search and Phase
00's outputs moved after them. :ref:`dev-test-fixtures-touches` is the list of
everything, as it stood before anything was moved, with what has moved
marked.

.. warning::

   The subset is a test fixture and nothing else. It was chosen to contain the
   proteins these two spectrum files identify, so a search of them against it
   is circular by construction, and a search of any other spectra against it
   would be wrong.

.. _dev-test-fixtures-source:

The source and its release
==========================

The source is the file the local fixture has used since Phase 00:
``UP000005640_9606.fasta``, the UniProt human reference proteome, canonical
sequences.

.. list-table::
   :header-rows: 1
   :widths: 30 70

   * - Fact
     - Value
   * - As served
     - ``UP000005640_9606.fasta.gz``, 7,752,225 bytes, SHA-256
       ``cf49a88c4812dabbd934cb3e2e00b449e70375816e4d47cda7cc5b77b0754024``
   * - Decompressed
     - 13,731,881 bytes, 20,652 records (20,329 Swiss-Prot, 323 TrEMBL), no
       carriage return, SHA-256
       ``2329a517bec9bd7269f9ce3b9252d8b959ae98bc41405a945c2d6134b284d5a0``
   * - UniProt release
     - 2026_02 (10-Jun-2026)
   * - Downloaded
     - 2026-08-29, by ``scripts/feasibility/fetch_ephemeral_input.py``, from
       UniProt's ``current_release/`` directory

**How the release is known.** The download address no longer proves it: since
04-Nov-2026 it serves release 2026_04, a different file of 7,740,211 bytes.
Three things do.

#. The fetcher pinned the checksum on 2026-08-29 and recorded that
   ``current_release/relnotes.txt`` announced 2026_02 that day
   (``docs/feasibility/fixture-candidates.rst``).
#. The gzip header of the served file is dated 2026-04-16 07:26:06 UTC, eight
   weeks before 2026_02 was published; the file UniProt serves for 2026_04 is
   dated 2026-09-01, nine weeks before its release.
#. **The same bytes are still served, labelled.** On 2026-11-12 the file
   ``https://ftp.ebi.ac.uk/pub/databases/reference_proteomes/QfO/Eukaryota/UP000005640_9606.fasta.gz``
   was downloaded and has the same SHA-256, ``cf49a88c...4024``. It is in
   EMBL-EBI's reference-proteome directory for the Quest for Orthologs, whose
   README says "Based on UniProt Release 2026_02", and its ``Last-Modified``
   is 16 Apr 2026 07:26:06 GMT -- the gzip header's own date.

The third settles it: the source is release 2026_02.

**Whether the source can still be fetched.** Yes, on 2026-11-12, from two
places at EMBL-EBI, and from nowhere at UniProt.

* The QfO address above. That directory is replaced once a year (its README),
  so the address is not permanent.
* The archive
  ``https://ftp.ebi.ac.uk/pub/databases/reference_proteomes/previous_releases/qfo_release-2026_02/QfO_release_2026_02.tar.gz``
  (2,358,805,957 bytes). Its member ``Eukaryota/UP000005640_9606.fasta.gz``
  was extracted on 2026-11-12 and is the same bytes, SHA-256
  ``cf49a88c...4024``. An archive of a past release is the nearest thing to a
  fixed address the source has; getting one 7.8 MB file out of it means
  downloading 2.4 GB.
* UniProt itself keeps no per-proteome file for a past release:
  ``previous_releases/release-2026_02/`` holds only whole-database archives
  of 1.6 GB and more.

This is why the subset is committed (``D-018``) rather than rebuilt from a
download.

.. _dev-test-fixtures-selection:

How the records were chosen
===========================

Two rules, both in ``scripts/fixtures/fixture_fasta.py`` and nowhere else.

**Identified: 698 records.** A protein is *identified* when Percolator names
it for a target PSM with a q-value of 0.01 or less in ``psms.tsv``, or for a
target peptide with a q-value of 0.01 or less in ``peptides.tsv``, in **any**
of eight runs of the K562 pair against the whole source through the product:
each of the four Comet and Percolator pairs the product offers on Linux x86-64
(Comet 2026.02.2 and 2026.03.0, Percolator 3.06.5 and 3.07.1), in each of the
two configurations of :ref:`dev-test-fixtures-check`. The details that matter:

* *Both tables, 1%.* 0.01 is the product's default filter at both levels, and
  "at or below" is how it compares. Taking the PSM table and the peptide table
  keeps every protein either level calls confident.
* *The union over every pair and both configurations*, so that the file suits
  each of them. One run names between 620 and 667 proteins; the union is 698.
* *A shared peptide keeps every protein it is listed for.* Percolator's
  ``proteinIds`` column holds all of them and all are taken, so the protein
  list of a confident peptide is the same against the subset as against the
  source.
* *Decoys are skipped.* Names carrying Comet's ``DECOY_`` prefix are made by
  Comet from the FASTA and are not records of it.

**Background: 3,000 records.** Every other record of the source is ranked by
the SHA-256 of its accession -- the text between the bars of its header, for
example ``P04637`` -- as lower-case hexadecimal, ascending, and the first
3,000 are kept. The rule uses no random number generator and does not depend
on the order of the file, so anyone can apply it again; and a larger
background keeps every record a smaller one kept, which is what makes the
sizes below comparable.

The subset is written in the source's order, each record copied byte for
byte. ``fixtures/human-k562-subset/accessions.tsv`` lists every kept
accession, in that order, with which of the two it was kept as, and records in
its header the source's digest and the size, record count and digest of the
subset it defines.

.. _dev-test-fixtures-sizing:

How large the background is, and why
====================================

A series of backgrounds was cut with the same rule and each searched by all
four pairs in both configurations: 72 runs of the product's workflow. Ranges
are over the four pairs; a single number means all four agree. "At 1%" is a
q-value of 0.01 or less; "above 1%" is the target PSMs that a 1% filter
rejects. Comet's time is the mean of its two per-file runs, four threads.

**Five results per spectrum** -- the version matrix's configuration:

.. list-table::
   :header-rows: 1
   :widths: 11 9 12 17 12 12 11 9 7

   * - Background
     - Records
     - Bytes
     - PIN rows (target / decoy)
     - PSMs at 1%
     - PSMs above 1%
     - Peptides at 1%
     - Decoy PSMs (at 1%)
     - Comet, s
   * - 0
     - 698
     - 563,574
     - 6,541 (3,729 / 2,812)
     - 1124--1149
     - 2580--2605
     - 658--672
     - 2,812 (11)
     - 1.4
   * - 250
     - 948
     - 721,870
     - 6,559 (3,787 / 2,772)
     - 1124--1151
     - 2636--2663
     - 666--677
     - 2,772 (10--11)
     - 1.5
   * - 500
     - 1,198
     - 897,295
     - 6,570 (3,821 / 2,749)
     - 1126--1132
     - 2689--2695
     - 663--672
     - 2,749 (10)
     - 1.6
   * - 1,000
     - 1,698
     - 1,218,700
     - 6,597 (3,849 / 2,748)
     - 1105--1116
     - 2733--2744
     - 652--659
     - 2,748 (10)
     - 1.8
   * - 2,000
     - 2,698
     - 1,882,627
     - 6,620 (3,850 / 2,770)
     - 1102--1125
     - 2725--2748
     - 648--664
     - 2,770 (10)
     - 2.2
   * - **3,000**
     - **3,698**
     - **2,539,164**
     - 6,631 (3,887 / 2,744)
     - 1092--1103
     - 2784--2795
     - 646--654
     - 2,744 (10)
     - 2.6
   * - 4,000
     - 4,698
     - 3,173,131
     - 6,634 (3,884 / 2,750)
     - 1090--1120
     - 2764--2794
     - 651--663
     - 2,750 (10)
     - 3.0
   * - 8,000
     - 8,698
     - 5,836,692
     - 6,661 (3,906 / 2,755)
     - 1082--1099
     - 2807--2824
     - 641--650
     - 2,755 (10)
     - 4.6
   * - whole proteome
     - 20,652
     - 13,731,881
     - 6,670 (3,886 / 2,784)
     - 1008--1053
     - 2833--2878
     - 592--602
     - 2,784 (9)
     - 9.3

**One result per spectrum** -- the configuration that is converted to
Limelight XML:

.. list-table::
   :header-rows: 1
   :widths: 13 19 12 13 12 13 18

   * - Background
     - PIN rows (target / decoy)
     - PSMs at 1%
     - PSMs above 1%
     - Peptides at 1%
     - Decoy PSMs (at 1%)
     - Percolator's negative-sample warning
   * - 0
     - 1,327 (1,237 / 90)
     - 1119--1124
     - 113--118
     - 653--661
     - 90 (10)
     - yes
   * - 250
     - 1,328 (1,232 / 96)
     - 1119--1130
     - 102--113
     - 653--659
     - 96 (10)
     - yes
   * - 500
     - 1,329 (1,224 / 105)
     - 1106--1114
     - 110--118
     - 648--653
     - 105 (10)
     - yes
   * - 1,000
     - 1,330 (1,227 / 103)
     - 1095--1105
     - 122--132
     - 641--647
     - 103 (9--10)
     - yes
   * - 2,000
     - 1,332 (1,234 / 98)
     - 1090--1108
     - 126--144
     - 641--651
     - 98 (9--10)
     - yes
   * - **3,000**
     - 1,333 (1,236 / 97)
     - 1087--1092
     - 144--149
     - 637--644
     - 97 (9)
     - yes
   * - 4,000
     - 1,334 (1,239 / 95)
     - 1079--1099
     - 140--160
     - 638--641
     - 95 (9)
     - yes
   * - 8,000
     - 1,335 (1,233 / 102)
     - 1076--1090
     - 143--157
     - 632--639
     - 102 (9)
     - yes
   * - whole proteome
     - 1,335 (1,215 / 120)
     - 1051--1075
     - 140--164
     - 620--623
     - 120 (9)
     - no

**Whether Percolator trained normally.** In all 72 runs it exited 0, trained
its three cross-validation bins to the tenth iteration and wrote three sets of
weights that are not all zero, and the product converted every
one-result-per-spectrum run to Limelight XML that is valid against the
converter's schema. The one difference is the warning in the last column,
which is the subject of :ref:`dev-test-fixtures-warning`.

What the identified proteins alone actually do
----------------------------------------------

The phase document expects a FASTA holding only the identified proteins to
leave Percolator "too few decoys and poor matches to train on" and a result
set in which everything passes 1%. Measured, it is milder than that and
different in kind:

* **Percolator still trains, and nothing fails.** Every run succeeds and
  converts.
* **Decoys do not disappear.** With five results per spectrum there are as
  many decoy rows as against the whole proteome (2,812 against 2,784). With
  one result per spectrum there are fewer, 90 against 120 -- but so there are
  at every size measured: the count wanders between 90 and 105 with no trend
  until the whole proteome is searched.
* **What changes is which PSMs pass.** Take proteins out of the FASTA and a
  weak but true match has fewer wrong candidates to be outscored by, so it
  passes; the identified proteins alone report 1124--1149 PSMs at 1% where
  the whole proteome reports 1008--1053, and the PSMs the filter rejects fall
  from 2833--2878 to 2580--2605. With one result per spectrum the rejected
  side falls from 140--164 to 113--118. The search is not broken; it is
  flattering, and it gives the filters less to reject.

That is the effect the size has to undo, and it recedes slowly: each doubling
of the background returns part of the rejected side, and no subset in the
series returns all of it.

Why 3,000 and not 2,000
-----------------------

3,000 is the smallest background in the series at which the PSMs rejected at
1%, with one result per spectrum, lie inside the whole proteome's own range
for every pair: 144, 146, 149 and 149, against 140 to 164. At 2,000 two of
the four pairs fall below that range (133 and 126; the others give 144 and
141). At 4,000 and 8,000 all four lie inside it again (140--160 and 143--157),
so 3,000 is not one lucky size. With five results per spectrum the rejected
side at 3,000 is 2784--2795, 98% of the whole proteome's smallest, and 93 PSMs
above the floor that catches over-filtering; at 2,000 the margin over that
floor is 34 and at 1,000 it is 42.

The acceptance check passes from a background of 1,000 (1,698 records,
1,218,700 bytes). Had size been the only consideration that file would do;
3,000 was chosen for the margin, and costs 1.3 MB more. Anyone who weighs it
the other way changes one number:
:ref:`dev-test-fixtures-rebuild`.

.. _dev-test-fixtures-warning:

Percolator's warning about too few negatives
--------------------------------------------

With one result per spectrum, Percolator prints, for every subset in the
series::

    Warning : the number of negative samples read is too small to perform a correct classification.

It prints this when it is given 105 decoy PSMs or fewer -- five for each of the
21 features of Comet's PIN (``src/Scores.cpp`` at Percolator's tag
``rel-3-07-01``) -- and then trains as usual. These 1,338 spectra give 120
decoy PSMs against the whole proteome, 15 above that line, and 90 to 105
against every subset up to 8,698 of the proteome's 20,652 records. **No
trimmed FASTA measured clears the warning**, and the series gives no reason to
expect one short of the whole proteome to.

So the warning cannot be an acceptance criterion: it would refuse every subset
and accept only the file the owner decided not to carry. The check prints it
wherever Percolator gave it, by name, and grades the decoy count against a
floor instead. What the warning costs was measured: the committed file's
one-result-per-spectrum runs report 1087--1092 PSMs and 637--644 peptides at
1%, against 1051--1075 and 620--623 for the whole proteome.

This is a consequence of the owner's decision to trim the FASTA, and the
owner accepted it (``DECISIONS.rst``, ``D-020``, option A, 2026-11-12: *"yes,
it is acceptable"*). The fixture's one-result-per-spectrum runs carry the
warning because a search that reports one result for each of 1,338 spectra
against a FASTA a fifth the size of the proteome gives Percolator fewer than
106 decoys to learn from; Percolator trains anyway, and the decoy count is held
to its floor instead. The committed FASTA stands as it is, and the check goes
on printing the warning wherever Percolator gives it without grading it (on
2026-11-27: 97 decoy PSMs in each ``top1`` run, a note in the summary).

.. _dev-test-fixtures-check:

The acceptance check
====================

``scripts/fixtures/check-fixture.sh`` takes a directory holding the two K562
files and one FASTA and exits 0 only if a search of them behaves like a real
one, for every Comet and Percolator pair the product offers on the host. It is
how a candidate FASTA is accepted and how an over-filtered one is refused
(PHASE-16 exit gate item 8).

What it runs
------------

One Maven invocation of two opt-in classes of ``cometgui-app``:
``VersionMatrixCensus``, which writes what the product's Tool Manager offers
here, and ``FixtureAcceptancePairs``. The second installs every offered Comet
and Percolator and the Limelight converter from their pinned upstream
addresses into an empty cache, as the version matrix does, and runs each pair
through ``VersionMatrixPairs.runOnce`` -- the one way the matrix, the
determinism suite and the performance suite run the workflow through the
product's run port -- twice:

``matrix``
   exactly the matrix's pair run: the release's defaults with the fixture's
   FASTA, ``decoy_search = 1``, four threads, Percolator's defaults. Comet
   reports its top five results for each spectrum. The goldens are taken from
   this run.
``top1``
   the same with ``num_output_lines = 1``, followed by the product's own
   Limelight conversion (``RunWiring.limelight``, the port the Limelight
   section uses). It was added because, with five results, Comet can list one
   candidate twice for a spectrum, with two different scores, and converter
   v2.8.1 refused the whole run (``handoffs/PHASE-14-worklog.rst``, E5); unit
   2 saw that again against the whole proteome, all four pairs refused at
   scan 11483. **The cause is Comet**, and since specification revision 22
   (``R-CMT-06``, the owner's ruling of 2026-11-26) the product leaves such a
   repeated row out of the merged PIN, records it, and gives the converter a
   copy of Comet's pepXML without it, so a five-result run converts. The
   configuration and its floors are unchanged; its reason is now history.

   Both configurations' runs are checked against the rule: the merged PIN
   must hold the per-file PINs' rows less exactly the rows that repeat an
   earlier row of their own file (the same label, scan, charge and peptide
   between the flanking residues), which ``fixture_acceptance.py`` finds
   itself, and the run must have recorded exactly those rows as left out.

Each run has its own fresh project under the report directory and is left
there. The JUnit class asserts only what is exact and applies no floor. The
grading is ``scripts/fixtures/fixture_acceptance.py``'s, which derives the
runs it expects from the census and ``manifests/tools.json``, counts every
figure again from the files -- the PIN's labels, the q-values with
``decimal``, the weights, Percolator's own log, the ``psm`` elements of the
Limelight XML -- and requires its counts to equal the product's.

It reads no golden. A FASTA that has just been made has a new fixture digest
and no reviewed golden (``R-TEST-07``), and the check has to be able to judge
it first.

The criteria and the floors
---------------------------

Every criterion is reported by name, with its value and its floor, for every
pair in each configuration.

.. list-table::
   :header-rows: 1
   :widths: 26 74

   * - Criterion
     - Met when
   * - ``workflow-succeeded``
     - the attempt succeeded through the run port, over the fixture digest
       the check computed itself, configured as the floors file says
   * - ``percolator-trained``
     - Percolator exited 0, trained three cross-validation bins, reached an
       iteration, wrote three weight sets that are not all zero, and did not
       warn that its *positive* samples are too few
   * - ``percolator-wrote-results``
     - the four tables and the weights hold rows; the PIN's target and decoy
       rows are the tables' rows; the product's readers count what the check
       counts
   * - ``psms-at-1pct``
     - target PSMs with q <= 0.01 reach the floor
   * - ``peptides-at-1pct``
     - target peptides with q <= 0.01 reach the floor
   * - ``decoy-psms``
     - the decoy PSMs Percolator scored reach the floor
   * - ``psms-above-1pct``
     - target PSMs with q > 0.01 reach the floor: PSMs fall on both sides of
       the 1% line
   * - ``limelight-valid``
     - (``top1``) the product converted the run; the file is valid against
       the schema inside the installed converter JAR, validated by the test
       with the JDK's validator; it holds one ``psm`` element for each target
       PSM row. A Percolator build whose probe observed no XML output is
       reported "n/a", and the check is red if no run at all was converted.

The floors are in ``scripts/fixtures/fixture-acceptance.json``, each with the
rule it follows, the counts it was set from for every pair and the reasoning.
They are a **proposal**: the phase orchestrator records them and tier 1
confirms them. Every floor is derived from the whole-proteome search -- the
real one -- and never from a run that was failing.

.. list-table::
   :header-rows: 1
   :widths: 9 17 7 15 15 15 22

   * - Run
     - Criterion
     - Floor
     - Whole proteome
     - Committed file
     - Identified only
     - Rule
   * - ``matrix``
     - ``psms-at-1pct``
     - 957
     - 1008, 1036, 1013, 1053
     - 1099, 1101, 1092, 1103
     - 1149, 1129, 1144, 1124
     - 95% of the smallest whole-proteome count
   * - ``matrix``
     - ``peptides-at-1pct``
     - 562
     - 599, 602, 592, 598
     - 648, 653, 646, 654
     - 668, 672, 670, 658
     - 95% of the smallest
   * - ``matrix``
     - ``decoy-psms``
     - 2644
     - 2784
     - 2744
     - 2812
     - 95% of the whole-proteome count
   * - ``matrix``
     - ``psms-above-1pct``
     - **2691**
     - 2878, 2850, 2873, 2833
     - 2788, 2786, 2795, 2784
     - **2580, 2600, 2585, 2605**
     - 95% of the smallest
   * - ``top1``
     - ``psms-at-1pct``
     - 998
     - 1051, 1059, 1065, 1075
     - 1087, 1090, 1092, 1087
     - 1119, 1124, 1119, 1124
     - 95% of the smallest
   * - ``top1``
     - ``peptides-at-1pct``
     - 589
     - 621, 620, 623, 623
     - 640, 637, 644, 640
     - 653, 660, 654, 661
     - 95% of the smallest
   * - ``top1``
     - ``decoy-psms``
     - 80
     - 120
     - 97
     - 90
     - two thirds of the whole-proteome count
   * - ``top1``
     - ``psms-above-1pct``
     - 93
     - 164, 156, 150, 140
     - 149, 146, 144, 149
     - 118, 113, 118, 113
     - two thirds of the smallest

Counts are listed in the order Comet 2026.02.2 with Percolator 3.06.5 and
3.07.1, then Comet 2026.03.0 with the same two. Why each floor is where it is:

* **The identifications (four floors).** A subset that keeps the proteins the
  spectra come from must identify what the real search identifies, to within
  a twentieth. A subset finds *more*, so these floors do not catch
  over-filtering; they catch a FASTA that has lost the identified proteins.
  The background alone, with those 698 records left out, gives 0 PSMs and 0
  peptides at 1% in every run, and Percolator 3.06.5 exits 1 on it with one
  result per spectrum.
* ``psms-above-1pct`` **with five results per spectrum is the floor that
  catches over-filtering.** It measures the effect described above directly.
  95% of what the real search rejects is red for the identified proteins
  alone, by 86 to 111 PSMs; red for 250 background records; red for one pair
  of four at 500; green from 1,000.
* ``decoy-psms`` **with five results per spectrum** hardly depends on the
  FASTA (2,744 to 2,812 at every size). A count far below the real search's
  would mean decoys were not searched or the PIN lost rows.
* **The two small counts of the one-result run** have the wider allowance of
  two thirds. A count near 150 differs by up to 24 between the four pairs on
  one FASTA, where a count near 2,800 differs by 45 at most; and no subset
  reaches 95% of the whole proteome's 120 decoy PSMs. Neither is relied on to
  catch over-filtering: the identified proteins alone pass both.

A floor is never lowered to make a run pass. A red run means the FASTA, the
tools or the product changed, and that is what has to be explained.

How to run it
-------------

The check needs a directory holding the three files: the fixture directory
(:ref:`dev-test-fixtures-what`)::

    bash scripts/fixtures/fetch-fixture.sh
    bash scripts/fixtures/check-fixture.sh scratch/fixture-ci --offline

It prints one block for each pair in each configuration and ends::

     SUMMARY  ok 60  RED 0  n/a 0  problems 0  notes (reported, not graded) 4
     VERDICT  GREEN -- every criterion met for every pair in both configurations

The report is ``_build/fixture-acceptance/fixture-acceptance.txt`` and
``.json``, beside every run's directory. ``--out DIR`` puts it elsewhere;
``--require-committed`` also refuses a FASTA that is not the committed
fixture's (below); ``--grade REPORT --fixture DIR`` grades an existing report
again without searching. ``--offline`` is for a machine whose ``_build/m2repo``
already holds the build's dependencies; the tools are downloaded from GitHub
either way.

**What it decides about the FASTA's identity.** Without
``--require-committed`` it judges any candidate and says in its report whether
the FASTA is the committed one. That is deliberate: the check exists to judge
a file *before* it is committed, and its own controls are candidates. A job
that must run on the committed file and no other passes the flag.

"The committed fixture FASTA" means one thing: a file whose SHA-256 is the
digest the committed accession list pins (``subset-sha256`` in
``accessions.tsv``, read by ``fixture_fasta.py``'s own reader). It never means
"the same bytes as the file in this checkout", because a checkout that rewrote
the file, or a commit that changed the FASTA without its list, would then
vouch for itself. With the flag the check is refused, exit 3, before anything
is searched, when the FASTA given differs from the pin, and also when the
committed file in the checkout differs from it; each refusal names the file
and both digests. Without the flag the report says ``NOT the committed fixture
FASTA`` for any other bytes and adds a ``WARNING`` line when the checkout's
own file is not its pin.

**How long it takes.** About 130 s on this host for the committed file (134
and 129 s in two runs: eight runs of the workflow and four conversions; Comet
2.6 s a file). The runs are serial on any machine
-- nothing in the check runs concurrently, so it needs no fallback at four
cores or fewer -- and Comet uses the matrix's four threads.

Exit status: 0 green; 1 red; 2 misuse; 3 refused -- no fixture named, the
directory or a spectrum file missing, a spectrum file that is not the K562
file of that name, no FASTA or more than one, or with ``--require-committed``
a FASTA or a checkout that is not the pinned bytes -- having searched nothing;
7 a self-test control did not behave as required.

What its red looks like
-----------------------

``bash scripts/fixtures/check-fixture.sh --self-test scratch/fixture-ci --offline``
proves the check can fail. It first runs 50 cases that search nothing
(``--self-test-grading`` runs these alone, in a second): 38 graded over
constructed measurements -- each floor one below, a failed attempt, a missing
run, a count the product reads differently, and six of the merge over
constructed run directories (a merged PIN missing a row that is not a
repeat, one that keeps a repeat whether or not the run recorded it, a
recorded list that differs from the one the check finds, a run that records
no count, and the right merge, green); 4 refusals of a fixture; and 8 of
the committed FASTA's identity, over copies of the committed file and list
under ``_build/`` -- a candidate that differs from the pin, a checkout whose
file differs from its pin, that file or the list missing, each refused under
``--require-committed`` and never called the committed fixture FASTA. Then it
cuts two FASTA files from the one in the directory with the committed accession
list, puts each in a directory of its own with the spectra, and runs the whole
check on each:

* **The over-filtered FASTA** -- the 698 identified proteins and nothing else,
  563,574 bytes. It must be red on ``psms-above-1pct`` in the ``matrix``
  configuration for every pair, and on no criterion of another name, with
  every run having searched::

       comet-2026.03.0_percolator-3.07.1  [matrix]
         ok   psms-at-1pct              1124  (floor: 957)
         ok   peptides-at-1pct          658  (floor: 562)
         ok   decoy-psms                2812  (floor: 2644)
         RED  psms-above-1pct           2605  (floor: 2691)
       ...
       SUMMARY  ok 56  RED 4  n/a 0  problems 0  notes (reported, not graded) 4
       VERDICT  RED -- psms-above-1pct [matrix]

* **The background only** -- the 3,000 background records with the identified
  proteins left out. It must be red on ``psms-at-1pct`` and
  ``peptides-at-1pct`` in both configurations (0 against floors of 957, 562,
  998 and 589).

The self-test took about 220 s here (222 and 221 s in two runs) and ends
``self-test OK`` only when both were red for those reasons.

.. _dev-test-fixtures-rebuild:

Rebuilding the file
===================

``scripts/fixtures/fixture-fasta.sh`` wraps ``fixture_fasta.py``. Every
command that reads the source refuses any bytes but the pinned ones.

Check the committed file against its list, with no source::

    bash scripts/fixtures/fixture-fasta.sh describe

Rebuild it from the source and the committed list and compare byte for byte::

    bash scripts/fixtures/fixture-fasta.sh verify --source scratch/fixture/UP000005640_9606.fasta

``verify`` also checks that the list's background accessions are exactly the
first of the rule's ranking over the source, so the list cannot drift from the
rule. ``build --source FASTA --out FILE`` writes the file instead of comparing
it, and refuses to leave one whose digest is not the list's.

Make the list again from search results -- for a different background size,
or after the product offers a new Comet or Percolator::

    mkdir -p _build/fixture-whole
    cp scratch/fixture/20100614_Velos1_TaGe_SA_K562_3.mzML \
       scratch/fixture/20100614_Velos1_TaGe_SA_K562_4.mzML \
       scratch/fixture/UP000005640_9606.fasta _build/fixture-whole/
    bash scripts/fixtures/check-fixture.sh _build/fixture-whole --offline \
        --out _build/fixture-acceptance-whole
    bash scripts/fixtures/fixture-fasta.sh identify \
        --report _build/fixture-acceptance-whole \
        --source scratch/fixture/UP000005640_9606.fasta \
        --background 3000 --out _build/accessions.tsv

``identify`` refuses a report whose runs searched anything but the source.
With the tools of 2026-11-12 the list it writes is the committed one, byte for
byte. A different list is a different FASTA: it has to pass the acceptance
check, its attribution file and this page have to be brought up to date, and
every golden keyed by the fixture's digest has to be reviewed again
(``R-TEST-07``).

.. _dev-test-fixtures-ci:

The fixture in CI
=================

Since 2026-11-29 (Phase 16 unit 7b) the nightly jobs that waited on ``D-006``
run on the fixture. Each fetches it in its own checkout, under every condition
``D-006`` sets for the spectra:

* ``bash scripts/fixtures/fetch-fixture.sh --dest _build/ci-fixture`` -- the
  two K562 files by SHA-256 from the pinned ``crux-toolkit`` commit, kept as
  served, each also held, with its carriage returns removed, to the LF pin
  every reader searches (the CRLF defence); the committed FASTA copied beside
  them and held to the digest its accession list pins. A mismatch, a missing
  file or an extra ``*.mzML`` or ``*.fasta`` is refused, exit 1, before
  anything is searched. A file already there whose checksum differs is
  downloaded again and checked, never used.
* never the whole proteome; ``_build/`` is gitignored, nothing fetched is
  committed, and no nightly job uploads an artefact (``check-workflows.py``
  allows the upload action only in the two platform workflows);
* the job's real work is then given that directory by name (``--fixture``),
  so ``COMETGUI_MATRIX_FIXTURE`` is not read and no job can be pointed at
  another directory.

.. list-table::
   :header-rows: 1
   :widths: 20 40 40

   * - Job (step)
     - What it runs after the fetch
     - Threads and forks, at two and four cores
   * - ``large-dataset`` (``nightly-large-dataset.sh``)
     - ``run-matrix.sh --part pairs``: every offered pair installed by the
       Tool Manager and run through the workflow, each ``RUN-PASSED`` only
       against its reviewed golden for the fixture's digest
     - Maven one test JVM at a time (``forkCount`` 1, ``reuseForks`` false,
       no ``-T``), the pairs one after another, at any core count. Comet
       ``num_threads`` 4, fixed by ``VersionMatrixPairs`` so the search is
       configured alike on every host (four threads on two cores, or one a
       core); Percolator its own default, 3
   * - ``determinism-fixture`` (``nightly-determinism-fixture.sh``)
     - ``run-matrix.sh --part determinism``: both halves, every
       configuration of ``determinism-data.json``
     - Serial, as above. The thread counts are the suite's subject, not a
       fallback: Comet 4, 1 and 0 ("every core": 2 or 4), Percolator 3 and
       1 (8 in the synthetic half only)
   * - ``performance-fixture`` (``nightly-performance-fixture.sh``)
     - ``run-performance.sh --self-test``, then ``--part fixture``, graded
       against the runner's profile: exit 4 on any runner without one, every
       GitHub-hosted runner among them
     - Serial, as above. Measured as a user runs it: the product's default
       Comet ``num_threads`` 0 (2 or 4), Percolator 3; the cancelled search
       one Comet thread
   * - ``fixture-acceptance`` (``nightly-fixture-acceptance.sh``)
     - ``check-fixture.sh DIR --require-committed``, then ``check-fixture.sh
       --self-test DIR`` whatever the first gave; exits with the check's
       status if it was not 0, else the self-test's
     - Serial, as above; Comet 4 (the matrix's configuration)

**Why the acceptance check has a job of its own.** Tier 1 confirmed the floors
on condition that whatever runs the check in CI keeps the self-test that is red
on the identified proteins alone, because only ``psms-above-1pct`` catches
over-filtering, by a margin of about 90 PSMs. A job that fails at its first red
step would hide the self-test behind a red check, and a red pair golden
behind either; in its own job the check is graded on its own every night and
its self-test always runs. It is the most expensive of the four (below).

**Measured on this host**, each step run as a runner runs it -- in a ``git
archive`` of ``HEAD`` with ``tools/``, ``.venv/`` and ``_build/m2repo`` linked
in and no ``scratch/`` -- confined with ``taskset -c 0-3`` and ``taskset -c 0-1``, the spectra
downloaded each time:

.. list-table::
   :header-rows: 1
   :widths: 26 14 14 46

   * - Step
     - 4 cores
     - 2 cores
     - What it reported
   * - ``nightly-large-dataset.sh``
     - 149 s
     - 173 s
     - ``RUN-PASSED 4  RUN-FAILED 0  UNAVAILABLE 14  UNVERIFIED 43``,
       ``VERDICT GREEN``
   * - ``nightly-determinism-fixture.sh``
     - 332 s
     - 397 s
     - ``VERDICT GREEN -- every repeat and variation agrees within the
       documented tolerance; every control differs``
   * - ``nightly-performance-fixture.sh``
     - 172 s
     - 201 s
     - exit 4: "no recorded profile matches this host (... cpus 4, the
       profile's 64)" (``cpus 2`` at two cores), every value measured and
       reported
   * - ``nightly-fixture-acceptance.sh``
     - 449 s
     - 525 s
     - the check ``ok 60  RED 0``, ``VERDICT GREEN``; ``self-test OK``

Each was also shown red, in a sandbox copy, on a defect of its own:

* a pair golden's ``psms.tsv.passingDefaultCutoff`` raised by one
  (``large-dataset``): exit 1, ``RUN-FAILED`` on that pair, "expected 1094,
  observed 1093", and the review rule's refusal of an unreviewed golden;
* the CRLF defence removed from ``VersionMatrixPairs``
  (``determinism-fixture``): exit 1, every fixture run's Comet ``exited with
  code 249`` (the corruption ``D-006`` records), "no successful baseline ...
  nothing compared", the synthetic half green;
* the fetcher's SHA-256 pin for ``_K562_4.mzML`` altered
  (``performance-fixture``): exit 1 in 1 s, the download refused ("checksum
  mismatch; the file has been deleted") and ``fetch-fixture: REFUSED``,
  nothing measured. A present file with one byte changed is no such defect:
  the fetcher downloads it again and checks the new copy;
* one residue of the committed FASTA changed (``fixture-acceptance``): exit 1
  in 2 s, ``fetch-fixture: REFUSED`` naming the FASTA and both digests,
  nothing searched.

**What one hosted runner has shown (2026-11-29).** One run of ``nightly.yml``
on ``ubuntu-latest``, pushed from the branch ``phase16/fixture-ci-1``: commit
``1b99621`` plus a commit that adds only a push trigger naming that branch
(``5ff8332``), run https://github.com/mriffle/CometGUI/actions/runs/46249984063 (the runner: Intel Xeon Platinum 8573C, 4 CPUs, 15.6
GiB). Each fixture job fetched the fixture (digest ``1d530d5b...``, every
file verified):

* ``large-dataset``: success -- ``RUN-PASSED 4  RUN-FAILED 0  UNAVAILABLE 14
  UNVERIFIED 43``, ``VERDICT GREEN``, every pair equal to its reviewed golden;
* ``determinism-fixture``: success, ``VERDICT GREEN``, every control
  differing;
* ``fixture-acceptance``: success -- the check on the committed FASTA ``ok 60
  RED 0``, ``psms-above-1pct`` [matrix] 2,782 to 2,793 against its floor of
  2,691, the same values as on this host at four cores; the self-test OK, the
  over-filtered FASTA red on ``psms-above-1pct`` (2,579 to 2,608);
* ``performance-fixture``: exit 4, ``NO BASELINE FOR THIS RUNNER PROFILE``,
  as designed -- every value measured (``comet-fixture`` 5.91 s,
  ``percolator-fixture`` 1.83 s, ``cancel-comet`` 11.4 ms, medians of five)
  and none graded;
* ``gui-tests``, the Windows RAW test and the Limelight sandbox: exit 70, each
  with the text it now prints.

That is one run, on one runner model, on Linux x86-64. It shows that the
goldens and floors taken here hold on that runner; it does not show that they
hold on every hosted runner, on another day's runner image, or on macOS or
Windows. A red against a golden or a floor on a later run is a finding,
recorded with its counts; no golden is regenerated and no floor moves to make
it green (``R-TEST-07``; tier 1's conditions on the floors). The Phase 16 work
log records each runner run.

**What the GUI suites still lack on a runner.** ``nightly-gui-tests.sh`` stays a
stub that exits 70: the fixture is fetchable, but both end-to-end tiers draw on
the project-local Xvfb closure, which no CI step provisions; both no-XML
scenarios register a Percolator 3.09 binary staged by hand under
``scratch/percolator/3.09``; and Tier B needs the packaged archive
(:ref:`dev-e2e-ci`).
*Since Phase 16 unit 7d* the pull-request job provisions the first two --
the Xvfb closure (``scripts/ci/x11stack.sh``, Debian 12's 139 pinned
packages) and ``scratch/percolator/3.09`` with its committed launcher
(``scripts/ci/phase00-outputs.sh``) -- for the Maven suites' display and
3.09 tests. The nightly GUI job is not wired to them, and Tier B's packaged
archive is still not made on a runner, so the stub stands.

.. _dev-test-fixtures-moved:

What has been moved, and what moving it found
=============================================

Phase 16, unit 5a: its first half 2026-11-13, its second half 2026-11-27.
This section is the record the unit was asked to keep of how it chose what the
moved tests search. Everything was measured
on the one Linux x86-64 host, with the two pinned Comet releases and
Percolator 3.07.1 run directly, four Comet threads.

**Moved.** In ``cometgui-tools``: ``CometIndexRealBinaryTest``,
``CometAdapterRealBinaryTest``, ``CometIndexHeaderReaderTest``,
``PepXmlSearchHitReaderRealBinaryTest``, ``RealCometFidelityTest``,
``PercolatorCommandRealBinaryTest`` and ``IndependenceGuardTest``, through
``RealCometSearch`` and a new helper ``FixtureFasta``; the six committed index
headers and their two ``SHA256SUMS``. In ``cometgui-params-comet``: the
validation corpus, ``ValidationCorpusRealBinaryTest``,
``MigratedFileRealBinaryTest``, ``IndexCompatibilityRealBinaryTest`` and the
typed values in ``IndexDescriptions`` and ``FastaDecoyRulesTest``. In
``cometgui-domain``: one typed value in ``PreRunFactValuesTest``. The 42
verdicts of the validation corpus were run again on both Comet releases
against the new database and none changed.

In the second half, after unit 4d: everything behind ``RealComet.subset`` in
``cometgui-workflow`` -- ``RealAwkwardPathRunTest``, ``RealChangedInputTest``,
``RealCometRunTest``, ``RealDecoyBlockTest`` (with ``RealComet.decoySubset``),
``RealIdentifiersTest``, ``RealIndexCacheTest``, ``RealIndexTest``,
``RealLimelightCompatibleRerunTest``, ``RealLimelightConversionTest``,
``RealMergeMismatchTest``, ``RealMergeRowLossTest``, ``RealPathParameterTest``,
``RealPercolatorRerunTest``, ``RealPercolatorRunTest``, ``RealStepTest`` and
``SealFailureRunTest`` -- with the workflow's ``IndexHeaders``, ``RealComet``
now serving unit 4d's ``IdentifiedOnlyCut``; and everything behind
``RealSearch.subset`` in ``cometgui-app`` -- ``GateWorld`` and
``RealProvenanceGateTest``, ``RealRunUiTest``, ``LimelightConversionUiTest``,
``LimelightRerunUiTest``, ``LimelightUploadUiTest``,
``NetworkUnavailableUiTest``, ``PdvFirstUseUiTest``, ``PdvLiveWindowUiTest``,
``PercolatorRerunUiTest`` and ``ProvenanceSectionUiTest``. The harnesses
``verify-percolator-gates.sh``, ``verify-provenance-ui-gates.sh`` and
``verify-workflow-gates.sh`` follow them. Every count those tests pin was
taken again from both Comet releases run directly, each script first giving
the old value on the old input, and every merged-PIN count is the per-file
rows less the rows Comet repeats, found by the test's own code and equal to
the run's record. The tests that convert search at five results per spectrum
and convert through the merge's copies.

**Not moved by unit 5a.** The tests that cancel a search and the helpers that
give them the whole proteome, ``RealComet.proteome`` and
``RealSearch.proteome`` (``RealCancellationTest``, ``RealCancelUiTest``, the
cancelled runs of ``ProvenanceSectionUiTest`` and ``RealProvenanceGateTest``):
part 5b, which has moved them (:ref:`dev-test-fixtures-cancel`). Phase 00's
search outputs and the tests that read them: part 5c. The end-to-end tiers,
the goldens and the suites graded against the fixture: part 5d. The other
documents that quote the old numbers: part 5e.

**What the moved tests search.** Not the whole committed file and not its
first records: the first 500 records of the committed file, in its order and
byte for byte, that ``accessions.tsv`` marks ``identified`` -- 392,463 bytes,
SHA-256 ``c12a0261c8ae410cbaf7d5060e23a53c7d9a6d7f628d28422f102a09d978088e``.
Each helper holds the committed file to the digest, size and record count the
accession list's header pins, and the cut to that digest.

.. admonition:: Tier 1's ruling on the cut, confirmed 2026-11-26

   **What it is.** The first 500 records of the committed FASTA that
   ``accessions.tsv`` marks ``identified``, in the file's order and byte for
   byte. It is derived from the committed file and pinned by its digest; it
   changes neither the fixture nor its acceptance check, whose floors are
   graded on the whole committed FASTA.

   **What it may be used for.** Tests that prove files, records, parsing,
   command lines, parameters, and counts pinned as regression values. The
   tests that convert to Limelight XML search it at **five results per
   spectrum**, and the cut keeps ``P38159`` and ``Q96E39``: scan 11483 of
   ``K562_3`` is left out at the merge (unit 4d, ``R-CMT-06``) and the
   conversion succeeds, which those tests now exercise.

   **What it must never be used for.** A claim about a rate: identifications
   at an FDR as a measure of quality, q-value calibration, a comparison with
   the acceptance check's floors, or a golden a user or the scientific-path
   report reads. A test that needs a rate searches the **whole committed
   FASTA**, with its time measured and recorded.

   **Why.** The proteins were chosen because these spectra identify them, so
   a count at 1% on this cut describes the choice, not the search: 796 to 832
   PSMs at 1% on the cut, against 162 for the committed file's first 500
   records in order (the table below). No figure from the cut is to be cited
   as how well CometGUI identifies. The helpers that serve it --
   ``FixtureFasta`` (tools and parameters), ``IdentifiedOnlyCut`` and
   ``RealComet.subset`` (workflow), ``RealSearch.subset`` (application) --
   say so in their documentation.

**Why not a simpler cut.** The ruling was that the modules' ``verify`` must
not grow and that no test's bound may be lowered. One test,
``RealCometFidelityTest``, requires more than 3,000 PSMs from a search with
two static labels. Measured:

.. list-table::
   :header-rows: 1
   :widths: 24 13 15 16 16 16

   * - What is searched
     - Records
     - Comet, s a file (2026.03.0)
     - Percolator 3.07.1, s, five results
     - PSMs at 1%
     - PSMs of the labelled search
   * - whole proteome's first 1,000 (before)
     - 1,000
     - 1.37, 1.26
     - 1.4--1.5
     - 0
     - 4,170
   * - committed file, whole
     - 3,698
     - 2.58, 2.60
     - 1.8--1.9
     - 1,097--1,133
     - 5,346
   * - committed file, first 250
     - 250
     - 1.07, 0.87
     - 1.0--3.2
     - 0
     - **2,439**
   * - first 450
     - 450
     - 1.18, 0.99
     - **1.3--13.7**
     - 136--159
     - 3,147
   * - first 500
     - 500
     - 1.17, 0.99
     - **5.0**
     - 162
     - 3,263
   * - first 1,000
     - 1,000
     - 1.41, 1.29
     - **22.2**
     - 231
     - 4,175
   * - first 1,500
     - 1,500
     - **1.78, 1.49**
     - 1.6--2.3
     - 429--463
     - 4,633
   * - first 1,000 marked ``background``
     - 1,000
     - 1.52, 1.35
     - **exits 1**
     - 0
     - 4,082
   * - first 500 marked ``identified`` (chosen)
     - 500
     - 1.29, 1.07
     - 1.7--1.9
     - 796--832
     - 3,562

Comet's two figures are the K562_3 and K562_4 files, the mean of three runs
(of one run for 450, 500 and 1,500 records). A Percolator range is over
random seeds 1, 2, 3, 4, 7 and 42 and both releases' PINs where more than one
was run; 22.2 s was measured twice. Bold marks what rules a row out: the
bound not cleared, Percolator slow or erratic, Percolator failing, or Comet
slower than before. No cut of the file's first records passes all three.

With one result per spectrum Percolator 3.07.1 is slower and less steady on
every input measured that identifies anything. Over six runs each (seeds 1, 2
and 7, both releases' PINs): 2.5 to 3.5 s on the chosen cut with one run of
13.0 s, 2.8 to 10.2 s on the whole committed file, 1.8 to 12.9 s on the first
1,500 records, against 1.4 to 2.8 s before. The first 1,500 records also hold
``P38159``, the subject of the second finding below.

**The affected classes' time.** Run alone, before and after, once each:

.. list-table::
   :header-rows: 1
   :widths: 30 20 20 30

   * - Module
     - Before, s
     - After, s
     - Tests, failures
   * - ``cometgui-tools`` (7 classes)
     - 65.9
     - 61.3
     - 93, 0
   * - ``cometgui-params-comet`` (6 classes)
     - 15.3
     - 12.2
     - 185, 0
   * - ``cometgui-domain`` (1 class)
     - 0.12
     - 0.13
     - 7, 0
   * - ``cometgui-workflow`` (17 classes, second half)
     - 255.1, 254.4
     - 257.6, 258.9
     - 79, 0
   * - ``cometgui-app`` (10 classes, second half)
     - 392.0, 393.9
     - 398.7, 396.4
     - 47, 0

The second half's figures are two runs each, before at ``5dc438c`` and after,
each in a ``git archive`` copy of its commit with nothing else running. The
workflow classes grow by about 3.5 s (1.4%) and the application's by about
4.6 s (1.2%). The classes that gain are those that run Percolator several
times or convert: Percolator 3.07.1 at five results takes 1.7 to 1.9 s on the
cut against 1.4 to 1.5 s on the proteome's first 1,000 records (the table
above), and a run that converts now writes the merge's pepXML copies. Within
the ruling that fixes the cut, nothing would remove it.

**First finding: the helper that makes a target-decoy FASTA split records at
every** ``>``. The committed file holds ``DNA dC->dU-editing enzyme
APOBEC-3H`` (``Q6NTF7``), which that split turned into two records, one with
no sequence. The three copies of the helper now split where a line begins
with ``>``. On the old input both give the same bytes. The second half gave
the workflow's copy, ``RealComet.decoySubset``, the same split. ``Q6NTF7`` is
a background record, not in the cut, so on the cut both splits give the same
bytes as well (``1030b29d...``); the split matters only to a cut that holds
it.

**Second finding: Comet lists one candidate twice for a spectrum, and converter
v2.8.1 refused the run.** With five results per spectrum and any FASTA that
holds ``P38159`` or ``Q96E39`` (records 1,313 and 2,548 of the committed
file), Comet 2026.02.2 and 2026.03.0 both list
``R.GGHM[15.9949]DDGGYSMNFNMSSSR.G`` twice for scan 11483 of ``K562_3`` at
charge 2: PIN ranks 1 and 3, XCorr 0.248 and 0.239, with the oxidation on
residue 11 at rank 2 between them (the pepXML's ``hit_rank`` reads 1, 1 and
2, because Comet's ranks tie). Both rows reached Percolator's XML, and the
converter stopped with "Got more than one entry ... for the same scan to the
same reported peptide". The cause is Comet, not the product and not the
FASTA. At the time three workflow tests that convert five-result runs passed
only because the whole proteome's first 1,000 records hold neither protein,
and on the cut all three were refused; the unit stopped and put the question
up. Since unit 4d those three -- ``RealLimelightConversionTest``,
``RealLimelightCompatibleRerunTest`` and
``RealIdentifiersTest.theEarlierRunIsStillConverted`` -- and the application's
Limelight tests search the cut at five results and convert; where the merge
left a row out, the converter is given its copies in ``inputs/pepxml/``, which
``RealLimelightConversionTest`` and ``LimelightConversionUiTest`` assert.

**What became of it.** The owner ruled on 2026-11-26 that CometGUI keeps the
first instance, before Percolator (specification revision 22, ``R-CMT-06``;
Phase 16 unit 4d). The merge now leaves out a row that repeats an earlier row
of its own per-file PIN in label, scan, charge and modified peptide, records
each row it leaves out in its provenance event and as a warning in plain
words, leaves Comet's own files exactly as written, and gives the converter a
copy of Comet's pepXML from which the same hits are removed, kept in the run's
``inputs/pepxml/``. On this cut that is exactly one row, from both releases;
measured on the committed file and on the whole proteome as well:

.. list-table::
   :header-rows: 1
   :widths: 30 18 52

   * - What is searched
     - Comet
     - Rows left out
   * - this cut
     - both
     - ``K562_3`` scan 11483, charge 2, rank 3
   * - committed file, whole
     - both
     - that row, and ``K562_4`` scan 10245, charge 3, rank 2
       (``MM[15.9949]ASFQRSNSHDK``)
   * - whole proteome
     - 2026.03.0
     - the same two
   * - whole proteome
     - 2026.02.2
     - those two, and the decoy ``K562_4`` scan 10165, charge 4, rank 2
   * - whole proteome's first 1,000
     - 2026.03.0
     - none
   * - whole proteome's first 1,000
     - 2026.02.2
     - three decoy rows (``K562_3`` scan 11705; ``K562_4`` scans 10165 and
       10513)

No search measured holds one modified peptide at two charges for one scan,
which the ruling does not cover. With ``decoy_search = 2`` one spectrum's
target and decoy rows can share their ``SpecId`` and their residues (scan
11442 of ``K562_3``, ``IEIEIK``); a target and a decoy are two candidates from
two databases, never a repeat of each other, and both are kept. The workflow's
real-binary test of the rule, ``RealRepeatedRowsTest``, searches this cut at
five results with both releases, converts, and names the one row; the tools
module's merge of the cut holds 3,543 + 2,906 - 1 = 6,448 rows (3,519 target).

When the first half stopped, the workflow classes that needed no change of a
pinned value ran on the cut in 111.2 s against 107.8 s before (one run each).
The second half's measurement of every moved class is in the table of the
affected classes' time above.

.. _dev-test-fixtures-raw:

The Thermo RAW fixture
======================

Phase 16 unit 11, 2026-12-04 (``AC-TST-11``; ``phases/PHASE-16-release.rst``,
*The Thermo RAW fixture*, step 2). The specification asks the nightly
pipeline for "a Windows Thermo RAW smoke test where infrastructure permits".
Comet reads Thermo RAW files only on Windows, with ``CometWrapper.dll`` and
the two ``ThermoFisher.CommonCore`` libraries beside ``comet.exe``, so the
test runs on nightly.yml's Windows job and nowhere else.

**What the fixture is.** Three things, none of them the K562 fixture above:

* ``ph050213_18.raw`` from PRIDE project ``PXD002914`` (an LTQ Velos run of
  *Synechococcus* WH8102, 9,961,477 bytes, SHA-256 ``b5ebbb2e...01c6c``), the
  file the owner chose (``D-019``; the fallback ``ph280213_36.raw`` is used
  only if this one stops reading on Windows, and any other file is a question
  for the owner). Its project states *EBI terms of use*, which is not a
  licence to redistribute, so it is **fetched, never committed**:
  ``scripts/ci/windows_raw_smoke.py fetch`` downloads it once, holds it to its
  size and SHA-256, and refuses anything else -- a mismatch, a failed download
  (no retry), or a file beside it in the directory.
* ``fixtures/synechococcus-wh8102/UP000001422_84588.fasta``, the organism's
  UniProt proteome (2,513 records, CC BY 4.0, committed whole with its
  ``ATTRIBUTION.txt``), copied beside the RAW file and held to its pin.
* ``fixtures/synechococcus-wh8102/ion-trap-search.params``, the seven Comet
  values ``D-019`` records for these low-resolution ion-trap spectra (a 3.0 Da
  precursor window in amu, no isotope error, ``fragment_bin_tol`` 1.0005 with
  offset 0.4, M peak only). Changing one changes the search, and so the
  golden.

The directory is ``_build/raw-smoke/fixture`` in the job's checkout: a plain
ASCII path, because on Windows the product refuses a spectrum folder holding
a letter outside ASCII, ``&``, ``<`` or ``"`` (units 10b and 10f), and
``fetch`` refuses one too. No RAW converter is used anywhere (*No RAW
converter enters the project*).

**What runs.** ``scripts/ci/nightly-windows-raw.sh``, after the job's
toolchain and virtualenv steps:

#. the fetch above;
#. one Maven run of ``org.cometgui.app.matrix.WindowsRawSmoke``
   (``cometgui-app`` test code, opt-in with ``-Dcometgui.matrix=true``). The
   product's Tool Manager, over an empty cache, installs every Comet the
   product offers on Windows (2026.02.2 and 2026.03.0 today), each with its
   three Thermo companions, and Percolator 3.07.1, all from their pinned
   upstream URLs. For each Comet the product's whole workflow -- its run
   port, command builders and engine, exactly as the version matrix runs a
   pair (``VersionMatrixPairs.pair``) -- searches the RAW file itself against
   the FASTA with the release's defaults, decoys, four Comet threads, the
   seven values and Percolator's fixed seed, then does it again in a second
   fresh project. Every exact check the matrix makes of a pair applies, and
   four more: the probe advertises ``THERMO_RAW_WINDOWS`` with the three
   companions beside ``comet.exe``; provenance records the RAW file as an
   input at the digest found here; Comet's pepXML holds at least one
   ``spectrum_query``; the second run gives every golden value of the first;
#. ``windows_raw_smoke.py grade``: green only when every Comet
   ``manifests/tools.json`` offers on ``windows-x86-64`` (read independently
   of the product) has both its runs, every check passed, the searched file
   is ``D-019``'s and the fixture this one, at least one spectrum was
   searched, the goldens obey ``R-TEST-07``'s review rule, Maven exited 0, and
   the first run equals its reviewed golden exactly.

On any other host the script refuses, exit 3, and searches nothing; the
JUnit class fails the same way.

**The golden.** One per Comet,
``cometgui-app/src/test/resources/goldens/comet-<c>_percolator-3.07.1/fixture-<digest>.windows-x86-64.json``
beside the pair's Linux goldens, keyed by the RAW fixture's digest (the
matrix's rule: the SHA-256 of the sorted ``<sha256>  <name>`` lines of the
RAW file and the FASTA, ``08b968fb...3d4b``). It holds the values the version
matrix holds for a pair -- PIN, PSM and peptide counts at the default cut-off
(q <= 0.01), their decoys, digests of the sorted selected identifiers,
the weights' shape, the pout XML counts -- and ``pepxml.spectrumQueries``. It
is compared exactly, with no tolerance: on one platform at a fixed seed and
thread count nothing these values come from varies, and the job measures that
every night with its second run. It is taken from a runner, never from
``D-019``'s figures: reading the RAW file Comet loads fewer spectra than from
a converted mzML and assigns charge differently, so the counts differ by about
3% (unit 1). Until a reviewed golden is committed the job is red, naming the
missing golden and printing its candidate for review; the candidate is never
written into the tree.

**The two goldens** (unit 11 round 2, 2026-12-04), taken from the measuring
run -- nightly.yml run ``47290809388``, Windows job ``144898485715``, at
``fafd8f4`` -- with their review records in each directory's
``REVIEW.json``:

* ``comet-2026.02.2_percolator-3.07.1/fixture-08b968fb4503067489dd394082795fe18b1042d0fdaf3f0c55c3eb38a7df3d4b.windows-x86-64.json``
* ``comet-2026.03.0_percolator-3.07.1/fixture-08b968fb4503067489dd394082795fe18b1042d0fdaf3f0c55c3eb38a7df3d4b.windows-x86-64.json``

.. list-table::
   :header-rows: 1
   :widths: 16 22 14 14 14 20

   * - Comet
     - PIN rows (target / decoy)
     - PSMs, q <= 0.01
     - Peptides, q <= 0.01
     - Decoy PSMs / peptides
     - Spectrum queries
   * - 2026.02.2
     - 17,651 (9,672 / 7,979)
     - 901
     - 755
     - 8 / 6
     - 3,531
   * - 2026.03.0
     - 17,653 (9,672 / 7,981)
     - 936
     - 807
     - 8 / 7
     - 3,531

Each also pins the four selected-identifier digests, the weights' shape (3
splits by 22 features) and the pout XML counts: 21 values. Each file is the
grade's printed candidate byte for byte, taken from the job log by program,
with only its ``fixture`` and ``why`` written (``check_goldens.py`` refuses
the candidate's placeholders); the same program checked that the candidate
equals what the log printed for the first run *and* for its repeat, all 21
values. They are not unit 1's figures and are not meant to be: unit 1's bare
tools on the same RAW file gave 873 / 761 and 894 / 767 (and ``D-019``'s 906
/ 787 is a converted mzML on Linux), with another base parameter file, all
cores, Percolator's own defaults on Comet's own PIN and q < 0.01; each
review record sets out the differences. A second runner run equal to them is
what makes ``AC-TST-11`` tested: nightly run ``47292791191`` (2026-12-04,
branch ``phase16/windows-raw-2``) was, both Comets equal to their goldens,
and run ``47292794543``, with ``theoretical_fragment_ions = 0`` planted, red
against them on 16 values per Comet.

**What it proves, and what it does not.** That on a GitHub ``windows-latest``
runner the product installs the Windows Comets with their companions,
advertises ``THERMO_RAW_WINDOWS``, and its own workflow searches a real Thermo
RAW file through Percolator to reviewed counts. Not: a clean end-user machine
(the runner image has the Visual C++ runtime and .NET that Comet needs), the
packaged ``.msi`` (Tier B in ``release.yml`` runs that, with mzML), any other
RAW file or instrument, Percolator other than 3.07.1, or the GUI.

**How it was seen red.** On this Linux host (no Windows machine): the script
refuses (exit 3); with a stand-in ``uname`` answering ``MINGW64`` it fetched
the real file from PRIDE and held it to its pin, and the class refused on
Linux, so the grade was red with "no row" for all four runs; with the pin's
last digit changed it refused the file as "PIN MISMATCH ... These are not
D-019's bytes" before Maven. ``windows_raw_smoke.py --self-test`` shows each
grading red on synthetic rows -- a count unlike the golden, zero spectra, a
missing run, a failed check, another RAW file or fixture, no golden, a
golden with no review record, Maven red -- and the clean rows green (24
cases, offline). A run of the class's mechanics over an mzML on Linux (a
working-tree change, restored) passed every check but ``THERMO_RAW_WINDOWS``,
which was red as it must be there, and its second run equalled its first.
After the goldens were committed (round 2), the grade was run on this host
over the runner's four rows, rebuilt from the job log, and the RAW fixture
directory rebuilt from the same two files (its digest recomputed, equal):
GREEN, both first runs "equal to its reviewed golden", every metric line the
runner printed printed again; with one pinned count raised by one (a recorded
working-tree change, restored) RED, "golden comet-2026.02.2_percolator-3.07.1:
'psms.tsv.passingDefaultCutoff' expected 902, observed 901", and the review
rule's refusal of the unreviewed bytes.

**Time.** On this host the class's four runs took about 47 s (8 to 9 s each
over an mzML), plus Maven's build. On the runner (run ``47290809388``) the
job took about three minutes: Maven 137 s with the reactor's compile, the
class 72 s, each of the four searches 13 to 15 s, plus the toolchain and
virtualenv steps and one 10 MB download.

.. _dev-test-fixtures-cancel:

The tests that cancel a search
==============================

Phase 16, unit 5b, 2026-11-27. Four tests and one performance measurement
cancel Comet while it searches, and until this unit they searched the whole
proteome because that took long enough: ``RealCancellationTest``
(``cometgui-workflow``), ``RealCancelUiTest``, the cancelled runs of
``ProvenanceSectionUiTest`` and ``RealProvenanceGateTest`` (``cometgui-app``)
and the performance suite's ``cancel-comet``. Each now searches the **whole
committed FASTA** -- not 5a's cut, which is too short -- with **one Comet
thread** and **one setting that makes the search last: no enzyme rule**
(``search_enzyme_number = 0``, Comet's ``Cut_everywhere``). The setting is
``RealComet.LASTING`` and ``RealSearch.LASTING``; the code-built searches apply
it to the model (``lasting``), the two GUI tests choose ``0. Cut_everywhere``
in the Essentials view (``ParameterEditorApp.enterLasting``), and every one
holds the ``comet.params`` Comet was given to it. It is a setting the parameter
model accepts and the pre-run checks validate; nothing sleeps, no binary is a
stand-in, and nothing reads the whole proteome. ``RealComet.proteome`` is gone;
``RealSearch.proteome`` stays for the end-to-end tiers alone (part 5d).

How the setting was chosen
--------------------------

The rule was to measure the window before choosing: for each candidate, the
time from the moment the tests' trigger is observable -- Comet has printed the
line ``- Load spectra: 728``, after which it is searching -- to Comet's own
exit when it is **not** cancelled. Comet 2026.03.0 was run directly on
``K562_3`` (LF-repaired) with the release's ``comet -p`` parameters,
``decoy_search = 1``, ``num_threads = 1`` and the PIN output, the candidate's
changes, and its output read line by line as the process service reads it (a
line ends at ``\n`` or ``\r``). Five runs on all 64 CPUs and five confined to
two (``taskset -c 0-1``), one after another, nothing else running; the host's
one-minute load average was between 0.6 and 1.2 throughout.

.. list-table::
   :header-rows: 1
   :widths: 34 10 13 18 12

   * - Searched with
     - CPUs
     - To the trigger, s
     - Window: least / median / most, s
     - Comet's memory
   * - whole proteome, release settings (before)
     - 64
     - 1.11--1.14
     - 30.37 / 30.40 / 30.50
     - 213 MB
   * - whole proteome, release settings (before)
     - 2
     - 0.97--1.13
     - 30.28 / 30.39 / 30.45
     - 213 MB
   * - committed FASTA, release settings
     - 64
     - 1.05--1.13
     - 6.33 / 6.38 / 6.40
     - 211 MB
   * - committed FASTA, release settings
     - 2
     - 1.00--1.10
     - 6.34 / 6.38 / 6.45
     - 212 MB
   * - committed, semi-specific (``num_enzyme_termini = 1``)
     - 64
     - 0.96--1.14
     - 12.39 / 12.65 / 12.72
     - 213 MB
   * - committed, semi-specific
     - 2
     - 0.97--1.10
     - 12.35 / 12.44 / 12.63
     - 213 MB
   * - committed, phospho STY (``variable_mod02``)
     - 64
     - 1.06--1.13
     - 26.14 / 26.16 / 26.18
     - 212 MB
   * - committed, phospho STY
     - 2
     - 0.99--1.10
     - 26.00 / 26.08 / 26.13
     - 212 MB
   * - committed, semi-specific and 3 amu either side
     - 64
     - 0.98--1.08
     - 50.88 / 51.06 / 51.58
     - 205 MB
   * - committed, semi-specific and 3 amu either side
     - 2
     - 1.00--1.10
     - 50.81 / 51.00 / 51.97
     - 205 MB
   * - **committed, no enzyme rule** (chosen)
     - 64
     - 1.04--1.14
     - **29.07 / 29.11 / 29.25**
     - 213 MB
   * - **committed, no enzyme rule** (chosen)
     - 2
     - 0.98--1.10
     - **29.05 / 29.29 / 29.71**
     - 213 MB

Single runs also measured: a precursor window of 500 ppm either side, 7.1 s;
3 amu either side alone, 9.1 s; five missed cleavages, 6.5 s; phospho STY and
deamidation NQ together, 75.2 s.

**Two cores change nothing here.** Comet searches with one thread, so the
window is set by one core's speed, not by how many there are; a CPU twice as
fast as this host's Xeon Gold 6226R would halve it. What two cores can change
is how long the test takes to deliver the cancellation once it has seen the
trigger, with the JVM, the GUI and Comet sharing them -- measured below.

**Why no enzyme rule.** The semi-specific search with 3 amu either side was
chosen first and lasts longest, but a GUI test enters it as four Essentials
entries, and that cost the two GUI tests about 3.5 s each: the four classes
took 97.7 and 98.1 s against 90.8 to 92.5 s before. No enzyme rule is one
choice, holds Comet for 29 s -- the whole proteome held it for 30 s -- and the
window is as steady on two CPUs as on 64.

The time the tests need, and the margin
---------------------------------------

The time from the trigger to the cancellation, read from each run's own
records -- the stage log's timestamp of the ``Load spectra:`` line, the event
log's ``cancel-requested`` transition of ``run-comet``, and the stage log's
last line -- over the fifteen runs below (ten on all 64 CPUs, five with Maven
and everything it started confined to two):

.. list-table::
   :header-rows: 1
   :widths: 30 10 30 30

   * - Test
     - CPUs
     - Trigger to cancel-requested, ms
     - Trigger to Comet's stage ended, ms
   * - ``RealCancellationTest``
     - 64 / 2
     - 3--5 / 4--11
     - 36--57 / 43--54
   * - ``RealProvenanceGateTest``
     - 64 / 2
     - 0--1 / 3--4
     - 35--61 / 41--59
   * - ``RealCancelUiTest``
     - 64 / 2
     - 291--333 / 281--299
     - 347--382 / 316--339
   * - ``ProvenanceSectionUiTest``
     - 64 / 2
     - 309--347 / 288--309
     - 359--399 / 338--353

The GUI tests' third of a second is the robot reading the Run section and
pressing Cancel. The slowest delivery, 347 ms, against the shortest window
measured, 29.05 s: 28.7 s to spare, a window 84 times the time the test needs.
A CPU three times as fast as this host's would still leave 9 s.

**Green on repeat.** The four classes, 24 tests, ten times in a row on all
CPUs: 10 of 10 green, 98 to 129 s each. Five times confined to two CPUs: every
cancelling test green 5 of 5; and in all five runs one test that does not
cancel, ``RealProvenanceGateTest.failedRun``, is red -- see below.

**A finding on two CPUs, not this unit's to fix.** ``failedRun`` searches
``K562_3`` and a damaged file at four threads. On two CPUs the engine's
concurrency bound runs the two Comet invocations one after the other
(``ConcurrencyBound``: two cores over four threads is one at a time), so
``K562_3`` completes before the damaged file fails -- and the record still
marks ``K562_3``'s completed outputs partial: "partial in the record:
[k562_3 completed, damaged failed] ==> expected: <[output pepxml
damaged.pep.xml, output pin damaged.pin]> but was: <[output pepxml
k562_3.pep.xml, output pin k562_3.pin, output pepxml damaged.pep.xml, output
pin damaged.pin]>". It is red the same way at ``2f96cc8``, before this unit
(one run, confined the same way), and on 64 CPUs it is green only because the
two invocations overlap and ``K562_3`` is stopped. A two-core runner would see
it. Reported to the phase orchestrator; nothing here changes it.

*Since then:* tier 1 ruled that the record is right and the test was wrong:
every output of a step that did not succeed is ``partial``, whole or not
(``R-PROV-01``, specification revision 24). Phase 16's unit 4f brought
``failedRun`` to that rule; its expectation now comes from ``run-comet``'s
state, so it is the same on two CPUs and on 64.

What the tests assert, and how they were seen red
-------------------------------------------------

The assertions are those they had: Comet running when cancelled, Comet and
every descendant gone by pid, the run and its Comet stage cancelled, the
outputs Comet had begun recorded partial, and the record saying so. Two were
added. Each test holds the ``comet.params`` Comet was given to the lasting
setting, so a search meant to last cannot quietly be the short one. And
``RealCancelUiTest`` holds Comet's exit status to not 0: with the process
service sending no stop, Comet finished its search and the stepper still
showed Comet cancelled, and only the rerun preview's text gave it away.

Each test was run with cancellation broken in production code and with the
cancellation delivered late, each change made in the working tree with
``_build/p16u5b/INJECTION-IN-PROGRESS.txt`` written first, the file restored
and held to its SHA-256 with ``sha256sum -c`` after:

.. list-table::
   :header-rows: 1
   :widths: 30 70

   * - Change
     - What went red (tests run, failed)
   * - The process service sends no stop at all
       (``StartedProcess.requestCancellation`` neither signals nor kills after
       the grace)
     - ``RealCancellationTest`` 1, 1: "expected: <CANCELLED> but was:
       <SUCCEEDED>" (the ``run-comet`` step). The application's three classes
       23, 4: ``RealProvenanceGateTest.cancelledRun`` "the Comet stage ==>
       expected: <cancelled> but was: <completed>", "its exit ==> expected: not
       equal but was: <0>" (and ``failedRun``, whose sibling was no longer
       stopped); ``ProvenanceSectionUiTest.aCancelledRun`` "comet-01: comet
       2026.03.0 -- completed, exit status 0"; ``RealCancelUiTest`` only at its
       rerun preview, which reused ``run-comet`` -- its stepper still showed
       Comet cancelled. ``cancel-comet``: 29.7 and 31.1 s against 130 ms, and
       "every run-comet step ended CANCELLED ... expected <0> but was <2>".
   * - The engine does not deliver the cancellation
       (``RunExecution.cancel`` marks each running step ``CANCEL_REQUESTED``
       and no longer calls its ``requestCancellation``)
     - 24, 4: ``RealCancellationTest`` as above;
       ``RealProvenanceGateTest.cancelledRun`` and
       ``ProvenanceSectionUiTest.aCancelledRun`` four failures each, as above;
       ``RealCancelUiTest`` "Comet's exit status: stopped by the cancellation,
       not a search that had finished (which exits 0) before Cancel reached
       it ==> expected: not equal but was: <0>" -- the check this unit added
       after the row above.
   * - The cancellation arrives late: each test, and ``cancel-comet``, waits
       for Comet to exit by itself before it cancels (test code, five files)
     - 24, 4, each as in the row above. ``cancel-comet``: the times passed
       (39 and 64 ms -- the tree was already gone) and the new check is red, 2
       of 2; before this unit's checks the measurement would have been green.
   * - The recorded injection: ``requestCancellation`` waits up to 3 s for the
       tool to exit by itself before signalling it
     - ``cancel-comet``: 3054 and 3062 ms against 130 ms (in 2026-11 it read
       1.6 s, because the old search finished inside the wait).

The four classes' time, each run alone (``-Dtest=`` with the four classes,
``-am``, nothing else running): before, at ``2f96cc8`` in a ``git archive``
copy, 91.2, 90.8, 91.7 and 92.5 s; after, 92.0, 92.8, 93.2 and 92.5 s.

.. list-table::
   :header-rows: 1
   :widths: 34 22 22

   * - Class
     - Before, s (four runs)
     - After, s (four runs)
   * - ``RealCancellationTest``
     - 2.9, 3.0, 3.0, 3.1
     - 2.7, 2.7, 2.6, 2.6
   * - ``RealProvenanceGateTest`` (17 tests)
     - 25.9, 25.3, 25.5, 25.8
     - 25.4, 25.4, 26.0, 25.3
   * - ``RealCancelUiTest``
     - 19.6, 20.0, 20.4, 20.6
     - 20.8, 21.3, 20.6, 21.1
   * - ``ProvenanceSectionUiTest`` (5 tests)
     - 42.9, 42.4, 42.8, 43.1
     - 43.1, 43.3, 43.9, 43.5
   * - all four
     - 91.2, 90.8, 91.7, 92.5 (mean 91.6)
     - 92.0, 92.8, 93.2, 92.5 (mean 92.6)

**The cancel tests are about a second slower in total, not faster.** The
proteome cost them nothing measurable -- each cancels about a second into
Comet's run, whatever the database -- and each GUI test now makes one more
choice in the Essentials view, about 0.6 s of the robot's time; the two
code-built tests are a little faster. No measured candidate is cheaper for the
window it gives: semi-specific digestion is also one entry but holds Comet for
12.4 s, and every other candidate is more than one. Making the GUI tests as
fast as before would mean giving up the window or the Essentials view, and
this unit does neither; it is put to the phase orchestrator.

**The performance measurement.** ``cancel-comet`` was taken again by the
recorded procedure (:ref:`dev-testing-performance`, *How a threshold is set*):
two full runs of the suite with ``COMETGUI_MATRIX_FIXTURE`` a directory holding
the two K562 files and the committed FASTA, ``propose`` on each: medians 51.3
and 58.7 ms (37.1 to 86.8 ms), the rule's figures 130.2 and 117.3 ms; five
samples with 32 of the 64 cores kept busy by a stand-in co-tenant, 38.5 to
47.1 ms. The threshold is 130 ms, from the slower run, against 500 ms before;
the baseline row is the run at ``11554ef``, and nothing else in the profile
was taken again.

.. _dev-test-fixtures-touches:

What the change of FASTA touches
================================

Measured before anything was changed, at commit ``33c1108``, and left for the
unit that moves the tests. Nothing below has been edited, except where a part
says it was made again (Phase 00's search outputs, 2026-11-27) and where a row
says what was done and when (units 5a to 5e). Since 2026-11-28 (unit 5e)
``bash scripts/fixtures/check-no-proteome.sh`` proves that nothing the rows
list still reads the whole proteome or the old local fixture
(:ref:`dev-test-fixtures-limits`).

How it was searched
-------------------

Two passes over the tracked files.

*First, every file that names the fixture.* ::

    git grep -l -E 'UP000005640|scratch/fixture|2329a517|cf49a88c|5005d961|8b704dcb|13731881|13,731,881|7752225|7,752,225|20652|20,652|20 652|scientific-path|COMETGUI_MATRIX_FIXTURE|cometgui\.matrix\.fixture'

The patterns are the FASTA's name, the fixture directory, the SHA-256 of the
FASTA, of its ``.gz`` and of its first 1,000 records, the fixture digest the
goldens are keyed by, the FASTA's two sizes and its record count as they are
variously written, the directory of Phase 00's search outputs, and the version
matrix's named input. At ``33c1108`` it lists **129 files**: 104 outside
``handoffs/`` and 25 handoffs.

*Second, every test that reaches the fixture only through a helper class*,
and so holds none of those strings itself: the uses of each helper named
below were listed with ``git grep -l`` on its class and method names, and each
user read for the numbers it pins.

*Third, a net for what both passes miss:* ``git grep -l -i k562`` lists 195
files. The 67 that neither pass had found were read where they match. Most use
``k562_3.mzML`` as an invented file name in constructed data, or mention the
fixture in a comment; the few that quote a number from a search are in the
last table.

In the tables, **moves** says what has to change when the FASTA does:

``path``
   the file names the FASTA's location or file name
``digest``
   it pins a SHA-256 that will differ
``counts``
   it pins numbers that came from a search and will differ
``duration``
   it relies on the search lasting long enough to be interrupted
``text``
   it describes the present fixture in words or quotes its numbers
``no``
   it does not move

Where the FASTA is named: the seams
-----------------------------------

Change these and every test behind them follows.

.. list-table::
   :header-rows: 1
   :widths: 40 44 16

   * - File
     - What it pins
     - Moves
   * - ``cometgui-app/src/test/java/org/cometgui/app/testing/RealSearch.java``
     - ``scratch/fixture/UP000005640_9606.fasta``; its SHA-256
       ``2329a517...``; ``SUBSET_SHA256`` ``5005d961...``, the digest of *the
       proteome's first 1,000 records*, which ``subset()`` cuts
     - path, digest. Spectra: done 2026-11-28 (unit 5e), read from the fixture
       directory ``scratch/fixture-ci`` (the same bytes, the same pins)
   * - ``cometgui-tools/src/test/java/org/cometgui/tools/testing/RealCometSearch.java``
     - the same three, and the first-1,000 subset it searches
     - path, digest. Spectra: done 2026-11-28 (unit 5e), read from the fixture
       directory ``scratch/fixture-ci`` (the same bytes, the same pins)
   * - ``cometgui-workflow/src/test/java/org/cometgui/workflow/steps/RealComet.java``
     - the same three; ``proteome()`` and ``subset()``
     - path, digest. Spectra: done 2026-11-28 (unit 5e), read from the fixture
       directory ``scratch/fixture-ci`` (the same bytes, the same pins)
   * - ``cometgui-tools/src/test/java/org/cometgui/tools/comet/CometIndexRealBinaryTest.java``
     - the same three; a census of 1,000 records and no decoy, and of 2,000
       with 1,000 decoys
     - path, digest
   * - ``cometgui-tools/src/test/java/org/cometgui/tools/comet/CometAdapterRealBinaryTest.java``
     - cuts the first 1,000 records; 1,807 target rows; 728 and 607 spectrum
       queries (the spectra's, not the FASTA's)
     - digest, counts. Spectra: done 2026-11-28 (unit 5e), read from the fixture
       directory ``scratch/fixture-ci`` (the same bytes, the same pins)
   * - ``cometgui-tools/src/test/java/org/cometgui/tools/limelight/LimelightFixtures.java``
     - the FASTA's path and SHA-256, given to the converter with Phase 00's
       outputs (below)
     - path, digest
   * - ``cometgui-params-comet/src/test/resources/fixtures/comet-validation/corpus.json``
     - ``database.file``, its SHA-256, ``records: 1000`` and ``subsetSha256``
     - path, digest. Spectra: done 2026-11-28 (unit 5e), ``spectra.file`` names
       ``scratch/fixture-ci/``
   * - ``cometgui-params-comet/src/test/java/org/cometgui/params/comet/validation/ValidationCorpusRealBinaryTest.java``
     - reads the corpus's FASTA and holds it to those digests; 42 cases, two
       Comet releases, over scans 11188--11192
     - path; the verdicts must be run again. Spectra: done 2026-11-28 (unit 5e), read from the fixture
       directory ``scratch/fixture-ci`` (the same bytes, the same pins)
   * - ``cometgui-params-comet/src/test/java/org/cometgui/params/comet/migration/MigratedFileRealBinaryTest.java``
     - the same inputs, held to the corpus's digests
     - path, digest. Spectra: done 2026-11-28 (unit 5e), read from the fixture
       directory ``scratch/fixture-ci`` (the same bytes, the same pins)
   * - ``cometgui-app/src/test/java/org/cometgui/app/e2e/tiera/TierAApplication.java``,
       ``.../e2e/tierb/TierBApplication.java``
     - stage the whole proteome under the name ``UP000005640_9606.fasta``;
       that name is in a message a gate greps for (below)
     - path
   * - ``cometgui-app/src/test/java/org/cometgui/app/matrix/VersionMatrixPairs.java``,
       ``DeterminismPairs.java``, ``PerformanceFixture.java``,
       ``MatrixSupport.java``
     - no path: the fixture is the named input. Three refusal messages say
       "D-006's CI fixture is OPEN; locally, scratch/fixture"
     - text. done 2026-11-27 (unit 5d): they name ``fetch-fixture.sh`` and
       ``scratch/fixture-ci``

Tests behind the seams
----------------------

None of these names the FASTA. Each searches it, or its first 1,000 records,
through a helper above.

.. list-table::
   :header-rows: 1
   :widths: 26 52 22

   * - Helper
     - Tests, and what they pin
     - Moves
   * - ``RealSearch.proteome`` -- **the whole proteome**
     - ``TierACanonicalScenarioTest``, ``TierANoXmlScenarioTest``,
       ``TierBCanonicalScenarioTest``, ``TierBNoXmlScenarioTest``,
       ``TierBLocaleControlTest`` (through the two application classes):
       counts are recomputed by the scenario's oracles, not typed.
       ``RealCancelUiTest``, ``ProvenanceSectionUiTest``,
       ``RealProvenanceGateTest`` (its cancelled run): cancel Comet once it
       has printed "Load spectra:"
     - the tiers: none typed, run again. The three cancelling tests:
       **duration**
   * - ``RealSearch.subset`` -- the first 1,000 records
     - ``GateWorld`` and ``RealProvenanceGateTest`` (record lists naming
       ``subset.fasta``); ``RealRunUiTest`` (merged PIN 6,472 rows = 3,554 +
       2,918; 3,285 target rows); ``LimelightConversionUiTest``,
       ``LimelightRerunUiTest``, ``LimelightUploadUiTest``,
       ``NetworkUnavailableUiTest``, ``PdvFirstUseUiTest``,
       ``PdvLiveWindowUiTest``, ``PercolatorRerunUiTest``,
       ``ProvenanceSectionUiTest``
     - digest; counts in ``RealRunUiTest``
   * - ``RealComet.subset``
     - ``RealCometRunTest`` (3,554, 2,918, 6,472), ``RealStepTest`` (6,472;
       1,807 and 118 target rows), ``RealDecoyBlockTest`` (messages quoting
       "0 of 1000 records", "1000 of 2000 records" and the proteome's first
       record, ``DECOY_sp|A0A075B6H9|LV469_HUMAN``, which is **not** in the
       subset), ``RealIndexTest``, ``RealIndexCacheTest``,
       ``RealChangedInputTest``, ``RealMergeMismatchTest``,
       ``RealPathParameterTest``, ``RealAwkwardPathRunTest``,
       ``RealPercolatorRunTest``, ``RealPercolatorRerunTest``,
       ``RealLimelightConversionTest``,
       ``RealLimelightCompatibleRerunTest``, ``SealFailureRunTest``
     - digest; counts and text where given
   * - ``RealComet.proteome`` -- the whole proteome
     - ``RealCancellationTest``: Comet at one thread, cancelled after "Load
       spectra: 728" (about 31 s for one file against the whole proteome)
     - **duration**
   * - ``RealCometSearch``
     - ``PepXmlSearchHitReaderRealBinaryTest`` (more than 100 queries),
       ``RealCometFidelityTest`` (more than 3,000 PSMs; more than 1,000 decoy
       rows sharing a target's identifier), ``PercolatorCommandRealBinaryTest``,
       ``IndependenceGuardTest``
     - digest; the bounds must be checked
   * - ``CometIndexRealBinaryTest``'s subset and ``IndexHeaders``
     - the index headers both Comet releases write for the first-1,000
       subset, **committed** under
       ``cometgui-tools/src/test/resources/fixtures/comet-index/`` (six
       header files and two ``SHA256SUMS``, which name the fixture nowhere),
       and their values typed out in ``IndexHeaders`` (tools and workflow),
       ``CometIndexHeaderReaderTest``, ``IndexDescriptions`` and
       ``PreRunFactValuesTest`` (``NumPeptides: 129327``; 81,849)
     - digest and counts, if the subset changes
   * - the validation corpus and ``IndexDescriptions``
     - ``ValidationCorpusTest``, ``IndexCompatibilityRealBinaryTest``,
       ``IndexCompatibilityRulesTest``, ``FastaDecoyRulesTest``: descriptions
       of the same subset's index
     - only if the subset changes

**The first 1,000 records.** Most real-binary tests do not search the whole
proteome: they cut its first 1,000 records and pin that cut's digest
(``5005d961...``). The first 1,000 records of the committed subset are other
records -- its first is ``sp|O95757|HS74L_HUMAN`` -- so whichever way those
tests are moved, that digest and every count taken from that search change.

**The tests that need a long search.** Four tests and one performance
measurement cancel Comet in mid-search, and they use the whole proteome
because it takes long enough. Against the committed subset Comet finishes a
file in 2.6 s at four threads. Each has to be shown still to catch Comet
searching.

Phase 00's search outputs
-------------------------

``scripts/feasibility/run_scientific_path.sh`` searched the K562 pair against
the whole proteome with Comet 2026.02.2 on 2026-08-29 and left its outputs
under ``scratch/scientific-path/``. They are derived from spectra and are not
committed. Many tests read them, each file held to a SHA-256, and pin its
counts: 6,670 PIN rows (3,897 target, 2,773 decoy), 1,026 PSMs and 603 of
2,985 peptides at 1%.

**Made again, 2026-11-27 (Phase 16, unit 5c): a change of input.** The same
script, changed only in its input, searched the K562 pair against the
committed FASTA (3,698 records, SHA-256 ``bd252b62...1b34``, held to the
accession list by ``fixture-fasta.sh describe --fasta``) with the same tools
-- Comet 2026.02.2, Percolator 3.07.1, its ``noxml`` build and 3.09.0,
converter v2.8.1 -- the same ``scripts/feasibility/comet.params`` (five
results per spectrum, ``decoy_search = 1``) and the same steps. Every step
exited 0, the Limelight conversion included. The new outputs are in
``scratch/scientific-path/``; the old ones are kept, untouched, in
``scratch/scientific-path.whole-proteome/`` until the unit is accepted. New
counts: 6,638 PIN rows (3,903 target, 2,735 decoy), 1,117 PSMs and 666 of
2,891 peptides at 1%.

* **No row Comet repeats.** Neither per-file PIN holds a row that repeats an
  earlier one in spectrum file, scan, charge, label and modified peptide
  (``R-CMT-06``, revision 23's key), counted independently; nor the same
  modified peptide at two charges for one scan. The script therefore drops
  nothing and hands Percolator and the converter Comet's own files.
* **No too-few-negatives warning** (``D-020``): with five results per
  spectrum Percolator reads 2,735 decoy PSMs. It prints the mix-max warning
  it printed in 2026-08 (3,903 targets against 2,735 decoys).
* **What these files are not.** They are the outputs of the script's own tool
  invocations, not of CometGUI's workflow. The main search passes Comet no
  ``-N``, so every file and every PIN ``SpecId`` is named after the input's
  base name (``20100614_Velos1_TaGe_SA_K562_3_<scan>_<charge>_<rank>``).
* **What is reproducible.** Run twice, at two output directories: the PINs,
  Percolator's tables and weights and ``comet/comet.params`` are byte for byte
  the same; the pepXML differs in its ``date`` and in the absolute paths of
  the output directory, the Percolator XML in those paths, and the Limelight
  XML in its ``conversion_date`` and those paths. A remade directory
  therefore matches the pins of the tables and not of the XML files.
  *Measured again 2026-11-29 (unit 7c), in another checkout:* there
  ``comet/comet.params`` differs too, because the script writes the FASTA's
  absolute path into its ``database_name``, and so does every file that
  carries the parameter file (the Limelight XML holds it, base64-encoded).
  The pinned digests of those files therefore hold only for a directory made
  in a checkout at this host's path, on the day it was made
  (:ref:`on a runner <dev-test-fixtures-runner>`).
  Since 2026-11-29 those fourteen files are pinned by a digest that leaves
  out the run's date and the checkout root, so a remade directory meets every
  pin (:ref:`dev-test-fixtures-normalized`).
* **How to make it.** ``bash scripts/feasibility/run_scientific_path.sh``
  (spectra fetched by checksum, ``--spectra-only``) or ``...
  --skip-fetch`` with the two files in ``scratch/fixture``. It refuses a FASTA
  other than the committed one (exit 2) unless given ``--any-fasta``, spectra
  whose SHA-256 differs, and tools whose version banner differs. The tools
  are Phase 00's extractions under ``scratch/`` (or the paths in ``COMET``,
  ``PERC_371``, ``PERC_309`` and ``PERC_NOXML``); a clean clone does not
  have them. ``bash scripts/fixtures/make-phase00-outputs.sh`` fetches them
  by SHA-256 and makes the whole directory, in a clone at any path.

.. list-table::
   :header-rows: 1
   :widths: 40 44 16

   * - File
     - What it pins
     - Moves
   * - ``scripts/feasibility/run_scientific_path.sh``,
       ``scripts/feasibility/comet.params``
     - reads ``${FIXTURE_DIR}/UP000005640_9606.fasta``, requires 20,652
       records; the parameter file names ``/workspace/scratch/fixture/...``
     - path, counts, if run again. FIXTURE_DIR's default: done 2026-11-28 (unit 5e),
       ``scratch/fixture-ci``; ``comet.params`` keeps its old line, which the
       script replaces (``check-no-proteome.sh`` holds it to that)
   * - ``cometgui-tools/src/test/java/org/cometgui/tools/testing/K562Run.java``
     - the two pepXML files and Percolator's target and decoy tables, by
       digest. Read by ``K562FidelityTest``, ``RealPdvFidelityTest``,
       ``UnrepresentableTest``, ``IndependenceGuardTest``,
       ``PdvMzTabExporterRealTest``, ``PdvMzTabRealPdvTest``,
       ``PdvControllerRealPdvTest``, ``PdvFiguresRealTest``,
       ``PepXmlSearchHitReaderRealFileTest`` (728, 3,638, 1,956, 489, 1,454
       and 607, 3,032, 1,766, 326, 1,268), ``MzMlSpectrumReaderTest`` and
       ``PdvMgfWriterTest`` (spectra only)
     - digest, counts. Spectra: done 2026-11-28 (unit 5e), read from the fixture
       directory ``scratch/fixture-ci`` (the same bytes, the same pins)
   * - ``cometgui-tools/src/test/java/org/cometgui/tools/limelight/LimelightFixtures.java``
     - twelve paths under ``scratch/scientific-path``. Read by
       ``LimelightConverterRealTest`` (3,897 PSMs), ``LimelightXmlJudgeTest``
       (3,897; 7,794 and 7,795 errors), ``PercolatorXmlPsmsTest`` (3,897;
       2,130 and 1,767; 2,773 and 2,780; 6,670), ``PepXmlSetTest``,
       ``LimelightConverterTest``, ``LimelightUploadClientTest``,
       ``LimelightSandboxUploadTest``, ``FakeLimelightServerTest``
     - digest, counts
   * - ``cometgui-workflow/src/test/java/org/cometgui/workflow/limelight/LimelightFixtures.java``,
       ``LimelightUploadsTest.java``
     - Phase 00's ``limelight.xml`` by digest, which the stand-in converter
       of that package writes; one corrupted copy
     - digest
   * - ``cometgui-workflow/src/test/java/org/cometgui/workflow/pdv/PdvMzTabsFidelityTest.java``
     - the pepXML files and tables by digest; "13340 compared", "6670
       compared"
     - digest, counts. Spectra: done 2026-11-28 (unit 5e), read from the fixture
       directory ``scratch/fixture-ci`` (the same bytes, the same pins)
   * - ``cometgui-results/src/test/java/org/cometgui/results/testing/RealK562.java``,
       ``RealK562Test.java``
     - ten Percolator outputs by digest, and their counts at five cut-offs.
       Read by ``ResultTableReaderOffsetsTest`` (3,897),
       ``WeightsSummaryIndependentTest``, ``WeightsExportTest``,
       ``ExportTables``, ``ResultStoreContract``
     - digest, counts
   * - ``cometgui-results/src/test/resources/org/cometgui/results/real-k562/PROVENANCE.txt``,
       ``.../parser/WEIGHTS-SUMMARY.txt``
     - the same digests and counts, in words; names the proteome and its
       20 652 records
     - text
   * - ``cometgui-ui/src/test/java/org/cometgui/ui/viewmodel/results/ResultsFixtures.java``
     - three of those outputs. Read by ``ResultTableScratchFixturesTest``,
       ``WeightsViewModelTest``
     - digest, counts
   * - ``cometgui-app/src/test/java/org/cometgui/app/testing/K562Outputs.java``
     - the same outputs and their counts at five cut-offs (3,897 / 982 /
       1,026 / 1,171; 2,773; 2,985 / 567 / 603). Read by
       ``ResultsCountsUiTest``, ``ResultsExportUiTest`` (2,326),
       ``ResultsWeightsUiTest``
     - digest, counts
   * - ``cometgui-app/src/test/java/org/cometgui/app/config/ProjectLimelightUploadPortTest.java``
     - Phase 00's ``limelight.xml``
     - digest
   * - ``cometgui-app/src/test/resources/org/cometgui/app/testing/results/FIXTURES.txt``,
       ``cometgui-ui/src/test/resources/org/cometgui/ui/viewmodel/results/FIXTURES.txt``
     - name the directory; the files they list are Percolator's output over
       CometGUI's synthetic PIN, not K562
     - no

The table above is the inventory as it stood before the change, with the
values of the search of the whole proteome. On 2026-11-27 every digest and
count in it was taken again from the new files (Phase 16 unit 5c, commits
``15c13fb`` to ``588530e``), and the gate harnesses that quote them with it
(see "Gate harnesses" below). ``scratch/fixture/UP000005640_9606.fasta`` is
no longer read by any of these tests; the end-to-end tiers and the
validation corpus that still read it are other parts' (see "Where the FASTA
is named: the seams").

**The counts, old and new.** Each new value was counted twice: by the
product's own reader, in the test that pins it (which passes only when the
reader gives that value), and by a plain count of the file (``awk`` and
Python over the text, ``scripts/fixtures/counters/counts.py`` and
``join.py``, which first gave every old value from the old files). The two
agree on every row. The counters were written in unit 5c and committed in unit
5e; run once more on 2026-11-28 over ``scratch/scientific-path``, they gave
every figure in the table below again (``python3 -I
scripts/fixtures/counters/counts.py scratch/scientific-path``, and the same
for ``join.py``).

.. list-table::
   :header-rows: 1
   :widths: 34 20 20 26

   * - What is counted
     - 2026-08-29
     - 2026-11-27 (both counts)
     - Pinned by
   * - pepXML ``_3``: queries, hits, ``mod_aminoacid_mass``,
       ``alternative_protein``, ``modification_info``
     - 728, 3,638, 1,956, 489, 1,454
     - 728, 3,631, 1,943, 319, 1,462
     - ``PepXmlSearchHitReaderRealFileTest``
   * - pepXML ``_4``: the same
     - 607, 3,032, 1,766, 326, 1,268
     - 607, 3,007, 1,767, 243, 1,285
     - the same
   * - PIN rows ``_3`` (target, decoy)
     - 3,638 (2,130, 1,508)
     - 3,631 (2,130, 1,501)
     - ``PercolatorXmlPsmsTest``
   * - PIN rows ``_4`` (target, decoy)
     - 3,032 (1,767, 1,265)
     - 3,007 (1,773, 1,234)
     - the same
   * - ties where ``hit_rank`` is not the position (``_3``, ``_4``)
     - 81, 99
     - 82, 90
     - ``PepXmlSearchHitReaderRealFileTest``
   * - hits whose protein set differs (``_3``, ``_4``)
     - 31, 12
     - 10, 2
     - the same
   * - target PSMs at q 0 / 0.005 / 0.01 / 0.05 / 1
     - 0 / 982 / 1,026 / 1,171 / 3,897
     - 0 / 1,113 / 1,117 / 1,203 / 3,903
     - ``RealK562``, ``K562Outputs``, ``ResultsFixtures``
   * - decoy PSMs, the same cut-offs
     - 0 / 4 / 9 / 57 / 2,773
     - 0 / 4 / 10 / 59 / 2,735
     - the same
   * - target peptides, the same cut-offs
     - 0 / 567 / 603 / 681 / 2,985
     - 0 / 663 / 666 / 714 / 2,891
     - the same
   * - decoy peptides, the same cut-offs
     - 0 / 2 / 5 / 33 / 2,359
     - 0 / 2 / 5 / 35 / 2,237
     - the same
   * - ``psms.target.txt`` rows of six fields, of seven to sixteen
     - 3,596, 301
     - 3,688, 215
     - ``ResultTableReaderOffsetsTest``
   * - Percolator XML PSMs; ``-Z`` PSMs and decoys; concatenated PSMs and
       decoys
     - 3,897; 6,670 and 2,773; 6,670 and 2,780
     - 3,903; 6,638 and 2,735; 6,630 and 2,723
     - ``PercolatorXmlPsmsTest``
   * - Limelight XML: PSMs, peptides, bytes
     - 3,897, 2,985, 12,797,113
     - 3,903, 2,891, 11,239,398
     - ``LimelightConverterRealTest``, ``LimelightXmlJudgeTest``;
       ``LimelightUploadLeakTest`` (its traffic bound was 12,000,000 bytes,
       just under the old size; it is now the file's own size)
   * - schema errors of the two corrupted copies; ``truncated.xml``'s failing
       line
     - 7,794 and 7,795; 114,132
     - 7,806 and 7,807; 109,521
     - ``LimelightXmlJudgeTest``
   * - mzTab rows; values the fidelity suite compares
     - 6,670; 13,340
     - 6,638; 13,276
     - ``K562FidelityTest``, ``PdvMzTabsFidelityTest``
   * - rows naming more than one protein (both tables)
     - 402
     - 289
     - ``verify-pdv-gates.sh`` control 6c
   * - weights: the three top ranks; ``lnrSp``'s mean absolute weight and
       standard deviation
     - ``lnrSp`` first; 0.33633, 0.07919
     - ``lnrSp``, ``lnExpect``, ``Mass``; 0.36067, 0.06220
     - ``WeightsSummaryIndependentTest``, ``WEIGHTS-SUMMARY.txt``

Percolator 3.07.1 and 3.09 give the same tables, and their weights files are
byte for byte the same. Every file a test pins by SHA-256 has the digest in
``_build/p16u5c/new.SHA256SUMS`` (25 digests in the changed tests, all of the
new files; none of the old).

**The successors, and the rule each was chosen by.** A test that named one
PSM of the old files names, in the new files, the PSM its own rule picks.
Every value it types was read again from the new files, not from a failure
message.

* ``UnrepresentableTest``: "the first ``_3`` row of the target table", since
  its injections are made in copies of ``_3``'s pepXML and mzML. Old
  ``..._3_11367_2_1``; new ``..._3_11800_3_1`` (``K.IQVHYYEDGNVQLVSHK.D``,
  two proteins, unmodified, five hits).
* ``PdvMzTabExporterRealTest.theFirstTargetPsm``: "the first row of the
  target table", both files. New ``..._4_10162_3_1``
  (``R.SLGVDMDDKDDAHYAVQAR.R``), so its spectrum is ``ms_run[2]``'s first
  entry.
* ``PdvMzTabRealPdvTest.everySampledRowIsSelectable``: the first spectrum in
  the target table whose five hits are all targets (old ``_3`` 11288 z4, new
  ``_3`` 11626 z2); the first target row (new ``_4`` 10162 z3); the doubly
  modified ``_4`` 10175 z5 (unchanged); the first and the last decoy rows (old
  ``_4`` 10599 z3 and ``_3`` 11738 z2; new ``_3`` 11293 z2 and ``_3``
  11901 z2), and, because both of those are now ``_3``'s, the first decoy row
  of ``_4`` (9976 z2), so that decoys of both files are still sampled.
* ``PdvControllerRealPdvTest``: the other spectrum is the first ``_3`` row
  (11800 z3); the shared spectrum is the first ``_3`` spectrum in the target
  table with five target PSMs whose ranks 1 and 2 carry no modification and
  another of whose ranks carries exactly one, an oxidised methionine -- the
  properties the test's constants exercise. Old 11288 z4 (rank 3, residue 2);
  new 11707 z3 (rank 4, ``KLPSSFPAGM[15.9949]DVDK``, residue 10).
* ``PdvFiguresRealTest`` keeps scan 11367 z2 (``FNLTYVSHDGDDK``), which is
  still Comet's first hit for that scan; its comment no longer calls it
  Percolator's top PSM (it is now the 31st target row).
* The pepXML reader's tests: the tied pair is the first query whose hits 3
  and 4 tie at rank 3 as one peptide oxidised on different residues, followed
  by another peptide at rank 4 (old 11262 z3, new 11367 z2); "two scans" is
  the query after 11483 (11485 z2); the hand-checked residues are the first
  variable and static ones in the file (scan 11189 hit 3, M2; scan 11190 hit
  1, C10), since none of the first query's hits is modified now.
* The mzTab decoy rows of ``PdvMzTabExporterRealTest``: the last decoy row
  (``_3`` 11901 z2 rank 5) and the first decoy row of ``_4`` (9976 z2).

**What a clean clone needs before the script runs.** With the fixture
fetched, a clean clone still lacks the tools: the script uses Phase 00's
extractions under ``scratch/`` and provisions none of them. Each is checked
at step 0 and its absence, or another version's banner, ends the script with
exit 2 naming it (``PREREQUISITE MISSING: ...``).

.. list-table::
   :header-rows: 1
   :widths: 30 46 24

   * - Tool and version
     - Where the script looks
     - Override
   * - Comet 2026.02.2 (``Comet version "2026.02 rev. 2 (6edec91)"``)
     - ``scratch/upstream/comet.linux.exe``
     - ``COMET``
   * - Percolator 3.07.1
     - ``scratch/percolator/3.07.1-linux-x86_64/usr/bin/percolator``, and its
       ``usr/share/xml/percolator/xml-pout-1-5/percolator_out.xsd`` beside it
     - ``PERC_371`` (the schema has none: it is always read from the default
       directory)
   * - Percolator 3.09.0 (the wrapper; the binary needs the Boost libraries
       of the CentOS build it came from)
     - ``scratch/percolator/3.09/run-percolator-3.09.sh``
     - ``PERC_309``
   * - Percolator 3.07.1, the ``noxml`` build
     - ``scratch/windows/linuxcontrol/noxml/usr/bin/percolator``
     - ``PERC_NOXML``
   * - the project JDK
     - ``tools/env.sh``, then ``java`` on ``PATH``
     - none
   * - the converter v2.8.1 JAR
     - fetched by the script from its GitHub release, held to its SHA-256
     - none
   * - the two spectrum files
     - fetched by checksum into ``scratch/fixture`` (``--spectra-only``), or
       already there with ``--skip-fetch``
     - ``FIXTURE_DIR``

``python3`` and ``curl`` must be on ``PATH``. The output directory is
``RUN_ROOT`` (default ``scratch/scientific-path``). Providing these tools on
a CI runner is Phase 16 unit 7's, not this part's.

The script refuses a FASTA other than the committed one unless given
``--any-fasta``, because ``fixture-fasta.sh describe --fasta`` refuses it:
the committed FASTA less one record (3,697 records) failed on its SHA-256,
its size and its accession list, and the script exited 2 (``REFUSED``).

**The tests that do not run without these files.** Measured 2026-11-27:
``scratch/scientific-path`` was renamed aside, the 51 test classes that name
Phase 00's outputs or a helper that reads them (``K562Run``, both
``LimelightFixtures``, ``LimelightUploadsTest.converted``, ``RealK562``,
``ExportTables``, ``ResultStoreContract``, ``ResultsFixtures``,
``K562Outputs``) were run in one reactor
(one ``mvn -o -B -pl cometgui-tools,cometgui-results,cometgui-ui,cometgui-workflow,cometgui-app
-am test -Dtest=<the 51 classes> -Dsurefire.failIfNoSpecifiedTests=false
-Dmaven.test.failure.ignore=true`` over the classes of the table below but
``LimelightUploadLeakTest``, which was run on its own; a recipe that renames a fixture
directory, so it is described here rather than committed), and the directory
was put back and checked against its digests. Counted from the Surefire reports: **34 classes fail;
none skips.** Every failure names the missing file and says the test fails
rather than skips. "With" is the class's test count with the files present;
"Without" is what the reports show with them absent -- where a class fails in
its set-up, the report shows one failed test for the whole class.

.. list-table::
   :header-rows: 1
   :widths: 18 46 12 24

   * - Module
     - Class
     - With
     - Without
   * - ``cometgui-tools``
     - ``PepXmlHitRemovalTest``
     - 12
     - 12 fail
   * - ``cometgui-tools``
     - ``PepXmlSearchHitReaderRealFileTest``
     - 5
     - 5 fail
   * - ``cometgui-tools``
     - ``PepXmlSetTest``
     - 13
     - 1 fails
   * - ``cometgui-tools``
     - ``PercolatorXmlPsmsTest``
     - 12
     - 3 fail
   * - ``cometgui-tools``
     - ``FakeLimelightServerTest``
     - 4
     - 2 fail
   * - ``cometgui-tools``
     - ``LimelightConverterRealTest``
     - 9
     - 7 fail
   * - ``cometgui-tools``
     - ``LimelightConverterTest``
     - 16
     - 6 fail
   * - ``cometgui-tools``
     - ``LimelightSandboxUploadTest``
     - 5 (1 skipped, opt-in)
     - 1 fails (the same 1 skipped)
   * - ``cometgui-tools``
     - ``LimelightUploadClientTest``
     - 21
     - 12 fail
   * - ``cometgui-tools``
     - ``LimelightXmlJudgeTest``
     - 16
     - the class fails
   * - ``cometgui-tools``
     - ``K562FidelityTest``
     - 17
     - the class fails
   * - ``cometgui-tools``
     - ``RealPdvFidelityTest``
     - 2
     - the class fails
   * - ``cometgui-tools``
     - ``UnrepresentableTest``
     - 5
     - 5 fail
   * - ``cometgui-tools``
     - ``PdvControllerRealPdvTest``
     - 3
     - the class fails
   * - ``cometgui-tools``
     - ``PdvFiguresRealTest``
     - 2
     - 2 fail
   * - ``cometgui-tools``
     - ``PdvMzTabExporterRealTest``
     - 7
     - the class fails
   * - ``cometgui-tools``
     - ``PdvMzTabRealPdvTest``
     - 2
     - the class fails
   * - ``cometgui-results``
     - ``RealK562Test``
     - 14
     - 10 fail
   * - ``cometgui-results``
     - ``ResultTableReaderOffsetsTest``
     - 9
     - 1 fails
   * - ``cometgui-results``
     - ``WeightsSummaryIndependentTest``
     - 7
     - 2 fail
   * - ``cometgui-results``
     - ``WeightsExportTest``
     - 10
     - 2 fail
   * - ``cometgui-results``
     - ``TableExportGateTest``
     - 45
     - 16 fail
   * - ``cometgui-results``
     - ``DiskResultStoreTest``
     - 444
     - 157 fail
   * - ``cometgui-results``
     - ``InMemoryResultStoreTest``
     - 447
     - 157 fail
   * - ``cometgui-ui``
     - ``ResultTableScratchFixturesTest``
     - 2
     - 1 fails
   * - ``cometgui-ui``
     - ``WeightsViewModelTest``
     - 5
     - 1 fails
   * - ``cometgui-workflow``
     - ``LimelightConversionsTest``
     - 38
     - 9 fail
   * - ``cometgui-workflow``
     - ``LimelightUploadsTest``
     - 13
     - 11 fail
   * - ``cometgui-workflow``
     - ``LimelightUploadLeakTest``
     - 2
     - 1 fails
   * - ``cometgui-workflow``
     - ``PdvMzTabsFidelityTest``
     - 2
     - 2 fail
   * - ``cometgui-app``
     - ``ProjectLimelightUploadPortTest``
     - 11
     - 11 fail (errors)
   * - ``cometgui-app``
     - ``ResultsCountsUiTest``
     - 4
     - the class fails
   * - ``cometgui-app``
     - ``ResultsExportUiTest``
     - 6
     - the class fails
   * - ``cometgui-app``
     - ``ResultsWeightsUiTest``
     - 5
     - the class fails

The other 17 classes that name them pass without them:
``CometAdapterRealBinaryTest``, ``IndependenceGuardTest``,
``LimelightConversionRequestTest``, ``LimelightConverterCommandTest``,
``LimelightSchemaTest``, ``MzMlSpectrumReaderTest``, ``PdvMgfWriterTest``
(tools); ``DiskIndexInvalidationTest``, ``DiskLargeFixtureTest``,
``LargeExportTest``, ``TableExportBehaviourTest`` (results);
``ResultTableViewModelTest``, ``ResultsValuesTest``, ``ResultsViewModelTest``
(ui); ``LimelightCompatibilityTest``, ``LimelightProvisioningTest``,
``PoutForConverterTest`` (workflow).

.. _dev-test-fixtures-runner:

**On a runner (measured 2026-11-29, Phase 16 unit 7c).** A runner has no
``scratch/scientific-path``. Two steps of the pull-request pipeline's one job
run these classes: ``maven-verify.sh`` (``scripts/build.sh --only build``,
every module's Surefire suite) and ``test-gates.sh`` (PIT, whose
``targetTests`` is every test class, so its unmutated run meets them too). No
other job does: the nightly "real checks" job runs only the link check, the
release workflow runs only named classes (four ``ToolCacheTest`` methods in
its platform checks and, on Linux, the Tier B classes in its end-to-end steps,
Phase 16 unit 10a), and the "GUI suites" job
(``nightly-gui-tests.sh``, which would include the three ``cometgui-app``
results classes) is a stub that exits 70. On a runner as the pipeline stands,
therefore, the 34 classes above fail.

**Making the directory on a runner works, and takes about a minute.** Every
tool the script needs is published upstream, so a job can fetch each by
SHA-256: Comet 2026.02.2's ``comet.linux.exe``, Percolator 3.07.1's
``percolator-v3-07-linux-amd64.deb`` and ``percolator-noxml-v3-07-linux-amd64.deb``,
3.09's ``percolator-v3-09-linux-x86_64.rpm`` with CentOS 8.5's two Boost 1.66
packages (the digests in :doc:`../feasibility/percolator-artefacts` and
``manifests/tools.json``), and the converter, which the script fetches
itself. The 34 also read two files of the artefact mirror (the converter
JAR and PDV 2.7.0's zip, both in ``manifests/tools.json``) and, for
``ResultTableScratchFixturesTest``, the large results fixture, which
``scripts/fixtures/large-results-fixture.py`` writes. Measured in a ``git
archive`` of ``HEAD`` with no ``scratch/``, confined with ``taskset -c
0-3``: ``fetch-fixture.sh`` 2 s, the tools 3 s, the two mirror files and the
large fixture 16 s, ``run_scientific_path.sh --skip-fetch`` 62 s, every
stage green; then the 34 classes 320 s.

**But 22 of the 34 classes still fail against that directory, and cannot pass
on a runner while their pins stand.** The 34 were run against it (the
reactor command above, in the same checkout): the 12 that read only
Percolator's tables and weights pass (``cometgui-results`` 7, ``cometgui-ui`` 2, and ``ResultsCountsUiTest``,
``ResultsExportUiTest`` and ``ResultsWeightsUiTest``); the 17 of
``cometgui-tools``, the 4 of ``cometgui-workflow`` and
``ProjectLimelightUploadPortTest`` fail, every failure a SHA-256 mismatch on
one of 14 pinned files that hold a date or this checkout's absolute path:
both pepXML files and ``comet.params`` (in ``comet/`` and in
``decoy-chain/comet/``), four Percolator XML files (3.07.1's, its copy in
``comet/``, and the decoy chain's ``concat`` and ``withZ``), the Limelight
XML and the three corrupted copies made from it. No job can make
those bytes again: Comet and the converter write the date of the run, and a
runner's checkout is not at this host's path. Making these classes run on a
runner needs a decision on how they hold those files; until then they are the
classes that do not run on a runner.
*Decided and done 2026-11-29 (round 2):* they are held by a normalized digest,
and the pull-request job makes the directory
(:ref:`dev-test-fixtures-normalized`). One of the 34 stays red on a runner:
``FakeLimelightServerTest``'s two tests of the real importer need
``scratch/limelight-upload-spike/artefacts/v8.3.1__limelightSubmitImport.jar``,
which the step does not fetch -- tier 1 ruled that the pull-request run
measures the gitignored inputs outside Phase 00's directory and that nothing
unpinned is fetched on a unit's authority. Measured in a ``git archive``
checkout with the directory remade: the other 33 classes pass.

**They are not the only inputs a runner lacks.** The same suites also read
the artefact mirror ``scratch/phase05/artefacts``, ``scratch/phase06``, the
large results fixture ``scratch/phase10/large``, the importer under
``scratch/limelight-upload-spike``, the fixture directory
``scratch/fixture-ci`` and the Percolator 3.09 wrapper under
``scratch/percolator/3.09``, whose own SHA-256 is pinned though the wrapper is
not in the repository. The helpers that read the mirror, the large fixture
and the wrapper fail rather than skip when the file is missing (the others
were not examined). Which of these a runner can make, and how many classes
read them, has not been measured.
*Provisioned 2026-11-30 (Phase 16 unit 7d),* after the pull-request run
46330660173 stopped at ``cometgui-tools`` for want of them. Two steps of the
pull-request job now make every one of them that has a pinned source, each
only if absent, each by SHA-256 before use, a mismatch refused before
anything is written:

* ``scripts/ci/phase00-outputs.sh`` (``make-phase00-outputs.sh``): the
  **artefact mirror** -- every artefact and companion ``manifests/tools.json``
  records, 28 files, by the manifest's digests (the tests derive a file's name
  from its row, so the whole manifest is the input, not a chosen few); the
  **Percolator payloads** under ``scratch/phase05/extract``: 3.07.1's and
  3.06.5's portable binaries taken out of their zips and held to the
  manifest's ``memberSha256``, and 3.09's ``.deb`` extracted by
  ``scripts/feasibility/extract_deb.py``, the command that made this host's
  copy (the two trees are identical), its ``usr/bin/percolator`` held to the
  pin recorded beside the ``.deb``'s in
  :doc:`../feasibility/percolator-artefacts`; **Percolator 3.09** under
  ``scratch/percolator/3.09`` with the committed launcher
  ``scripts/fixtures/run-percolator-3.09.sh`` (bytes unchanged); **Comet
  2024.01.0** under ``scratch/phase06/artefacts`` (the digest recorded in
  :doc:`comet_parameter_schema`); and the **Limelight importer**
  ``limelightSubmitImport.jar`` v8.3.1 (URL, size and digest recorded in
  :doc:`limelight_upload_spike`; it is a test program, not a managed tool, so
  it is not in ``manifests/tools.json``).
* ``scripts/ci/x11stack.sh`` (``scripts/fetch-x11stack.sh``, factored out of
  ``javafx-headed-xvfb.sh``): ``tools/x11-bookworm-20260829``, the 139 Debian
  12 packages of ``scripts/feasibility/gui-spike/headed-x11-closure.tsv``.

In a ``git archive`` checkout with no ``scratch/`` and no X11 stack, under
``taskset -c 0-3``, the X11 step took 33 s and the other 91 s, and every file
they made is byte for byte this host's copy.

*Provisioned too since 2026-11-30 (unit 7d round 2, tier 1's option A):*
``scratch/phase05/stublib/libboost_filesystem.so.1.83.0``, the stub library
``RealBinaryProbeTest`` puts on ``LD_LIBRARY_PATH`` to get past 3.09's
missing-object failure to the symbol-version failure behind it. Until then
it was built by hand from a C file only in ``scratch/`` and pinned nowhere.
Its source, 29 bytes, is now committed as
``scripts/fixtures/libboost-filesystem-stub.c`` with its bytes unchanged,
SHA-256 ``d8ee0333b944c65bf7fecc5d651e2198c9ca339ce449c4bd61dcc3e737edc399``.
``make-phase00-outputs.sh`` builds the library, only if it is absent, by the
command that made this host's copy -- ``gcc -shared -fPIC -o
libboost_filesystem.so.1.83.0 stub.c``, in a directory holding the source as
``stub.c``, because the compiler writes the source file's name into the
library -- and holds it to the SHA-256 of this host's copy (15,024 bytes),
``a5ca5f96e362d172fb60e48a4a764318950272e1b5e25bd244646d580633c858``. The
build is reproducible with Debian 12's gcc 12.2.0-14+deb12u1 and binutils
2.40-2, the versions the pull-request container installs, so the library's
own digest is the pin. A source or a library with other bytes is refused
with nothing written.

**Where the pull-request job runs (since unit 7d round 2).** Its build and
test steps run in a Debian 12 container -- the image
``.github/workflows/pull-request.yml`` names by digest, Debian 12.15 -- as
an unprivileged user, as on this project's Debian 12 host, where the
real-binary tests and the tests that expect a refused read or write were
written. Two root steps prepare it, then every other step runs as that
user: ``scripts/ci/container-packages.sh`` installs what the image lacks of
this host's packages, 93 of them, each by name, exact version and SHA-256
from ``scripts/ci/debian-12-container.tsv``, from ``snapshot.debian.org`` at
the one timestamp in that list's ``@snapshot`` row (apt's signature and hash
checks on); ``scripts/ci/container-user.sh`` makes the user ``cometgui``
with the runner account's uid and gives it the checkout. Outside that
container neither script installs or makes anything (as root on a host
each refuses); ``bash scripts/ci/container-packages.sh --check-download
DIR`` proves the list without root, downloading all 93 from the snapshot
into ``DIR`` and holding each to its row by the check the container makes.
The X11 step's 139 packages come from the same snapshot, at the same
timestamp, by the same pins. So, since unit 7d round 3, do the font
stack's fourteen (``scripts/fetch-fontstack.sh``, the step
``scripts/ci/fontstack.sh``): the pool path, file and SHA-256 of each are
Phase 00's, and only the host moved, from ``deb.debian.org``, which drops a
superseded version, to ``snapshot.debian.org`` at that one timestamp, where
all fourteen are present with the pinned bytes. All fourteen are checked
before anything is written under ``tools/``, so a wrong byte is refused with
nothing written.

.. _dev-test-fixtures-normalized:

The fourteen normalized pins
----------------------------

**Decided by the owner on 2026-11-29 (Phase 16 unit 7c, option A), done the
same day (unit 7c round 2).** The fourteen files of Phase 00's outputs that
hold the run's date or the checkout's absolute path are pinned by a digest
that leaves out only those two things. Every other byte of them is compared,
and every other file keeps its exact SHA-256. A directory made in any clone,
on any day, from the pinned inputs therefore meets the same pins.

**One normalizer, in one place.**
``cometgui-tools/src/test/java/org/cometgui/tools/testing/Phase00Normalizer.java``.
Every pin of the fourteen goes through its ``pinDigest``: in
``cometgui-tools`` through ``K562Run`` and ``LimelightFixtures.real``; in
``cometgui-workflow`` (``LimelightFixtures.pinned``, ``LimelightUploadsTest``,
``PdvMzTabsFidelityTest``) and ``cometgui-app``
(``ProjectLimelightUploadPortTest``) through a ``Phase00Pins`` class that
compiles that one source file at test time, as ``PdvMzTabsFidelityTest``
compiles the fidelity suite, and normalizes nothing itself. (A ``test-jar``
of ``cometgui-tools`` would have put its test classes on those modules' test
classpath for every Surefire and PIT run; compiling the one file changes no
POM.) Its list ``NORMALIZED`` names the fourteen and nothing else; for any
other path ``pinDigest`` is the exact SHA-256. Where the product itself
records and compares a file's digest (``PepXmlSet``'s recorded checksums, an
upload's SHA-256), the tests give it the file's exact digest, taken after the
pin held (``LimelightFixtures.exactOf``).

It reads the bytes as ISO-8859-1, so every byte it does not touch is hashed
as it is on disk, and it touches exactly two things:

* **The run's date and time**, replaced by ``@RUN_DATE@``, in two fields
  only, and only when the value has the shape of an ISO date and time:

  - pepXML: ``msms_pipeline_analysis/@date`` (Comet's time of the search,
    ``2026-11-27T18:49:10``);
  - Limelight XML: ``conversion_program/@conversion_date`` (the converter's,
    ``2026-11-27T18:49:16.598Z``).

  A date in any other field is compared.
* **The absolute path of the checkout root**, wherever it is followed by
  ``/``, replaced by ``@CHECKOUT_ROOT@``. Only that prefix: the rest of the
  path, the FASTA's file name and a spectrum file's included, is compared.
  The root is the checkout the outputs were made in (``Phase00Normalizer.madeIn``):
  the test's own checkout, or, where its ``scratch/`` is a symbolic link to
  another checkout's -- as every gate harness's sandbox and
  ``run-pipeline-locally.sh`` link it -- that checkout, as the link names it.
  Measured 2026-11-29, it occurs in these fields: pepXML
  ``msms_pipeline_analysis/@summary_xml``, ``msms_run_summary/@base_name``,
  ``search_summary/@base_name``, ``search_database/@local_path`` and the
  ``database_name`` parameter; ``comet.params``' ``database_name`` line;
  Percolator XML ``process_info/command_line``; Limelight XML
  ``conversion_program/@arguments`` and, inside
  ``configuration_file[@file_name="comet.params"]/file_content``, the base64
  ``comet.params``, which is decoded, normalized the same way and encoded
  again before the digest is taken.

**The self-test.** ``Phase00NormalizerTest`` edits the real files -- a pepXML
file, its ``comet.params``, the Percolator XML and the Limelight XML, the
base64 ``comet.params`` included -- with string edits of its own. Red: a
one-residue change, a one-digit score change, a changed FASTA file name, a
path that differs after the checkout root, and a date-shaped string in a
field the normalizer does not name (``search_summary/@date``,
``msms_run_summary/@msManufacturer``, ``conversion_program/@version``, a
comment line). Green: the same files with another date, and with another
checkout root; and a checkout whose ``scratch/`` links to this one's reads the
same pins (red before ``madeIn``: 9 run, 1 failed). In life: this host's directory (made 2026-11-27 in this
checkout) and one made 2026-11-29 in a ``git archive`` sandbox at another
path give the same fourteen normalized digests and different exact ones, and
every other pinned file of the directory has the same exact digest in both.

**Made on a runner.** ``bash scripts/fixtures/make-phase00-outputs.sh``
makes the directory, and the few other local inputs its tests read, from
pinned inputs only, each fetched by SHA-256 and refused on a mismatch: the
spectra by ``fetch-fixture.sh``; Comet 2026.02.2, the converter JAR and PDV
2.7.0's zip from ``manifests/tools.json``; Percolator 3.07.1, its noxml
build and 3.09.0 with CentOS 8.5's Boost 1.66 by the digests recorded in
:doc:`../feasibility/percolator-artefacts` and the manifest; the large
results fixture by ``large-results-fixture.py``; then
``run_scientific_path.sh --skip-fetch``. It makes each only if absent and
overwrites nothing, so a developer's directory, and the working tree
``run-pipeline-locally.sh`` links in, are left as they are. The pull-request
job runs it (``scripts/ci/phase00-outputs.sh``) before ``maven-verify.sh``.
Measured 2026-11-29 in a ``git archive`` checkout with no ``scratch/``,
confined with ``taskset -c 0-3``: 83 s. *Since Phase 16 unit 7d* the
Percolator 3.09 launcher is the committed
``scripts/fixtures/run-percolator-3.09.sh`` (the hand-made file's bytes,
SHA-256 ``fe1b018a...``, unchanged, so its four pins stand), installed to
``scratch/percolator/3.09`` with the ``.rpm`` and Boost payloads laid out as
it expects; the script no longer makes a launcher of its own under
``scratch/phase00-tools/``. The 3.09 binary it runs is the same file either
way (the same ``.rpm``), and none of the fourteen files holds its path. What
else the script now makes is under :ref:`On a runner <dev-test-fixtures-runner>`.

**The review record (``R-TEST-07``'s rule, applied to a change of pins).**
Each of the fourteen: its old, exact pin, its new, normalized pin, and why.
No science changed: the new pin is the normalized digest of the very files
the old pins held.

.. list-table::
   :header-rows: 1
   :widths: 22 26 26 26

   * - File (under ``scratch/scientific-path/``)
     - Old pin (exact SHA-256)
     - New pin (normalized SHA-256)
     - Why it is normalized
   * - ``comet/20100614_Velos1_TaGe_SA_K562_3.pep.xml``
     - ``e73b6c844a9d5da6580389b630a61c1f9bc643bcf464bb68d809fa12176bc865``
     - ``95aab182ae12021ec8a9c4ee57fbfa851e4d7051f11c862476a963c204b2075e``
     - Comet writes the time of the search in ``msms_pipeline_analysis/@date`` and the checkout root in five path fields
   * - ``comet/20100614_Velos1_TaGe_SA_K562_4.pep.xml``
     - ``fd57b2b79a71ab3f8d7c9e148802f911649c517af77f76fa19b748b4d76e5db7``
     - ``d8b11bfeed294abf34989f8d7a28dae4a9259187a9007b724443d7cc212096ea``
     - Comet writes the time of the search in ``msms_pipeline_analysis/@date`` and the checkout root in five path fields
   * - ``comet/comet.params``
     - ``9dfea5966f353a00eca5a70d507b9b92bad00fed092c5942ee45f56762d15e6f``
     - ``f5dc6ff8cfc6729f5e096005907ea6929af016247f2aa560f1c6131ab264a6a3``
     - the script writes the FASTA's absolute path into ``database_name``
   * - ``comet/percolator.pout.xml``
     - ``bc21fcb220e659491b852e529c8b8732785488c472523be20039a1dad6276728``
     - ``1a4ce9d19b5fbc00e3c07645372f1088a338554857f5cd5040582be5f6e9bda4``
     - Percolator writes its own and its inputs' absolute paths into ``process_info/command_line``; a byte-identical copy of ``percolator-3.07.1/percolator.pout.xml``, pinned through that file (no test names this path)
   * - ``corrupt/bogus-element.xml``
     - ``a7d0f86e51ec5bdbaedb25747fa675d5321dee87ea3bcbb11cf5927bcc702f41``
     - ``679aa522df628d9e698a28c9f9e0ee3aa9f309bf3d8b0495eb5efbac06e36aed``
     - a structural edit of ``limelight.xml`` (the same date and paths)
   * - ``corrupt/missing-attribute.xml``
     - ``065e024df4e3b7c22b429fa4588d7c093f3a10026916fd08bdcb69d2779f25aa``
     - ``811fad4c9f2a67749acb3da2ef58d9347532aa93327f0fe1246a9af7cfe3d7f5``
     - a structural edit of ``limelight.xml`` (the same date and paths)
   * - ``corrupt/truncated.xml``
     - ``cb66a04ecd12c1e55b809f50547501413fce552e303a4925e0e6d88e581fd6ef``
     - ``fae8c59288ff3a0246015a718ea278bcdaccb37e33ee44c6d1d10f12e298fdd0``
     - a structural edit of ``limelight.xml`` (the same date and paths)
   * - ``decoy-chain/comet/20100614_Velos1_TaGe_SA_K562_3.pep.xml``
     - ``ef6fc107103324a6f302c4ea5aef9902bc11ab5621b0612167b4a6e4afadcff8``
     - ``4b2a3b2e0d461b04b31f1c4401f23d1230c0e54cdfbdc2ef43222d5acb860176``
     - Comet writes the time of the search in ``msms_pipeline_analysis/@date`` and the checkout root in five path fields
   * - ``decoy-chain/comet/20100614_Velos1_TaGe_SA_K562_4.pep.xml``
     - ``a62e3196a1fc70042a08c5b060a921d632610e6d2d420520cc7209154b2b3359``
     - ``7aca89b62b5a2610dc51de8eece562723a330948fc3ce617ce34216347192e57``
     - Comet writes the time of the search in ``msms_pipeline_analysis/@date`` and the checkout root in five path fields
   * - ``decoy-chain/comet/comet.params``
     - ``c6ac738fa465d477f4b947be3218049e0d60a41594846e6496dac4eb4bb43dd5``
     - ``605f88250f889220da457e21cdc062247e11cb4d2a362f578090d32d815fa6a8``
     - the script writes the FASTA's absolute path into ``database_name``
   * - ``decoy-chain/concat.pout.xml``
     - ``1937de2be514f938bb179f5fd606325fcdc67d6e318bdbfbed0ffa5e6b599a54``
     - ``f776189ede50f9683ddd82b084e3ef9f771f60416e4374a8aa558a4458cd8353``
     - Percolator writes its own and its inputs' absolute paths into ``process_info/command_line``
   * - ``decoy-chain/withZ.pout.xml``
     - ``efa2a8fb75e1be7bcd21c6a786e98f113177a2647ed6c9135e84c7ce1ba14d9e``
     - ``6831e18505babd9ba932d345abe03fe042943c76b2a3d7164533a5ec76fac41b``
     - Percolator writes its own and its inputs' absolute paths into ``process_info/command_line``
   * - ``limelight/limelight.xml``
     - ``7dc3342d10497bd9011992ba023bc9239bfbc961a47fc06321963109fcb735b1``
     - ``0a4ab9c2133a5bd303e116fd640052990f195909a2129dd34981203a97d3a4f0``
     - the converter writes ``conversion_date``, the checkout root in ``arguments``, and ``comet.params`` (with its path) base64-encoded
   * - ``percolator-3.07.1/percolator.pout.xml``
     - ``bc21fcb220e659491b852e529c8b8732785488c472523be20039a1dad6276728``
     - ``1a4ce9d19b5fbc00e3c07645372f1088a338554857f5cd5040582be5f6e9bda4``
     - Percolator writes its own and its inputs' absolute paths into ``process_info/command_line``

**The size pins of the same files.** Two tests also pinned
``limelight/limelight.xml``'s byte size, ``11_239_398L``, which holds the
checkout root's length (a directory remade at a root 19 characters longer
gave 11,239,517 bytes). The orchestrator's reading of the owner's answer,
2026-11-29, for tier 1 to read: they follow the same normalizer. The pinned
constant is the byte length of the normalized file
(``Phase00Normalizer.pinLength``; ``LimelightFixtures.LIMELIGHT_XML_NORMALIZED_BYTES``),
an exact number; where the product reports a size, the test compares it with
the file's exact size, read after the normalized pin and length have held
(``LimelightFixtures.sizeOf``). A search of every tracked file for each of
the fourteen files' sizes, in every spelling, found no other.

.. list-table::
   :header-rows: 1
   :widths: 34 18 18 30

   * - Pin
     - Old (exact bytes)
     - New (normalized bytes)
     - Why
   * - ``LimelightXmlJudgeTest.theRealOutputIsAccepted``, the judge's
       ``summary.size()``
     - 11,239,398
     - 11,239,213
     - the size includes the checkout root's length, five times in
       ``arguments`` and once in the base64 ``comet.params``
   * - ``LimelightUploadClientTest``'s ``REAL_SIZE``, now ``realSize()``: bytes
       sent, received and reported to the listener
     - 11,239,398
     - 11,239,213
     - the same file and the same reason

Reviewed 2026-11-29 by the Phase 16 unit 7c round 2 agent: nothing is
loosened beyond the run's date in the two fields named and the checkout
root's prefix. No tool, spectrum or FASTA checksum changed.

Goldens, baselines and data
---------------------------

.. list-table::
   :header-rows: 1
   :widths: 40 44 16

   * - File
     - What it pins
     - Moves
   * - ``cometgui-app/src/test/resources/goldens/comet-*_percolator-*/fixture-8b704dcb...linux-x86-64.json``
       (four)
     - every value of a pair run over fixture digest ``8b704dcb...``; the
       text names ``scratch/fixture`` and the proteome
     - all of it: the new digest is ``1d530d5b...``, so four new goldens.
       Done 2026-11-27 (unit 5d): taken by the recorded procedure over the
       fixture directory, the old four removed in the same commit; the matrix
       over the old fixture at that commit still gave the old values exactly
   * - ``cometgui-app/src/test/resources/goldens/comet-*_percolator-*/REVIEW.json``
       (four)
     - the review record of each golden, by the golden's SHA-256
     - a new record for each (``R-TEST-07``). Done 2026-11-27 (unit 5d):
       each explains every difference -- the rows gone with their proteins,
       the candidates that moved into the freed places, the PIN features that
       depend on the database, Percolator's retraining -- and unit 4d's drop;
       the old golden's records are removed with it (history at ``5aacc37``)
   * - ``cometgui-app/src/test/resources/goldens/percolator-*/`` (three)
     - goldens over the synthetic PIN, digest ``a6ab6336...``
     - no; checked 2026-11-27: the matrix's candidates for them equal them
   * - ``scripts/perf/performance-data.json``
     - for this host's profile, the thresholds of ``percolator-fixture``
       (5.0 s, from a median of 2.52 s over ``1d530d5b...``) and
       ``cancel-comet`` (130 ms, from 58.7 ms; unit 5b), and the recorded
       baseline; ``comet-fixture`` is informational
     - counts; ``cancel-comet``: **duration**. Done 2026-11-28 (unit 5d
       round 2): ``percolator-fixture``, ``comet-fixture`` and
       ``gui-heap-peak`` taken again by the recorded procedure from one full
       run over the fixture directory (``percolator-fixture`` from 4.5 s,
       approved by the owner on 2026-11-28; ``gui-heap-peak`` tightened from
       16 to 9.7 MiB), each with ``retaken``; ``cancel-comet`` unchanged
   * - ``scripts/matrix/determinism-data.json``
     - the runs and the tolerance; no value from a search
     - no; unchanged (2026-11-27)
   * - ``scripts/matrix/matrix-data.json``
     - advisories for the differences between versions' pair results
     - check: the differing keys may change. Checked 2026-11-27 (unit 5d):
       both pair advisories still match what the matrix observes and their
       words still hold (the same PIN row counts across Comet releases, the
       same decoy counts at 1% across Percolators); nothing added or removed
   * - ``docs/traceability-map.toml``
     - two commands written with ``COMETGUI_MATRIX_FIXTURE=<fixture dir>``;
       notes saying the runs were over the local fixture
     - text. Checked 2026-11-28 (unit 5e): the commands name ``<fixture dir>``
       and the notes already say since when it is the fixture directory

Gate harnesses
--------------

Each lists the scratch files it needs and stops when one is missing.

.. list-table::
   :header-rows: 1
   :widths: 34 50 16

   * - File
     - What it names
     - Moves
   * - ``scripts/verify-e2e-gates.sh``
     - the three fixture files (lines 202--204); the expected diagnostic
       ``UP000005640_9606\.fasta: not declared as an input`` (line 1534)
     - moved 2026-11-27 (unit 5d): the fixture directory's three files, and
       the same diagnostic for ``uniprot-human-2026_02-k562-subset\.fasta``
   * - ``scripts/verify-limelight-gates.sh``
     - the three fixture files and eight of Phase 00's outputs, by name; it
       quotes none of their values (read 2026-11-27)
     - path. done 2026-11-28 (unit 5e): the fixture directory's spectra and the
       committed FASTA; a missing one is named with ``fetch-fixture.sh``
   * - ``scripts/verify-pdv-gates.sh``
     - the same; expected diagnostics quoting Phase 00's PSMs, scores and
       counts. Moved 2026-11-27 (unit 5c): each is the first failure the
       check reports on the new files, by the rule the old one was -- 6a and
       6b the first mzTab row (``..._K562_4_10162_3_1``: ``0.000835527``,
       ``2.63919``, ``1.20337e-07``), 6c 6,638 rows of which 289 name several
       proteins, 6d the first row with a cysteine (``_4`` 10175 z5, residue
       2), 6e 3,903 targets and 2,735 decoys, 7a ``ms_run[2]:index=10162``
       beyond 3,007 entries, 7b the first charge disagreement
       (``ms_run[2]:index=238``), 7c the first row sharing an earlier row's
       spectrum (``..._3_11460_3_2``, ``index=9``), 5b the row of
       ``PdvControllerRealPdvTest``'s first selection (``_3`` 11800 z3, row 2,
       so PDV draws row 3), 8a and 8b ``UnrepresentableTest``'s PSM
       (``..._3_11800_3_1``). Computed by
       ``scripts/fixtures/counters/pdvsim.py`` (``python3 -I
       scripts/fixtures/counters/pdvsim.py scratch/scientific-path
       scratch/fixture-ci``), which first gave every old string from the old
       files and gave 6a, 6b and 7a's again on 2026-11-28
     - moved
   * - ``scripts/verify-param-gates.sh``
     - ``CORPUS_SPECTRA`` and ``CORPUS_PROTEOME``
     - path. done 2026-11-28 (unit 5e): ``CORPUS_SPECTRA`` in the fixture
       directory (``CORPUS_PROTEOME`` went in unit 5a)
   * - ``scripts/verify-percolator-gates.sh``,
       ``scripts/verify-provenance-ui-gates.sh``
     - the three fixture files; the second also greps for ``input fasta
       subset.fasta``
     - path. done 2026-11-28 (unit 5e): the fixture directory's spectra; the
       second's control 4a is unit 16's and untouched
   * - ``scripts/verify-test-gates.sh``, ``scripts/verify-workflow-gates.sh``
     - require ``scratch/fixture`` to exist; the first also requires Phase
       00's Percolator outputs (five files of ``percolator-3.07.1``, by
       name; it quotes none of their values)
     - path. done 2026-11-28 (unit 5e): each requires both spectrum files in the
       fixture directory, naming the missing one and ``fetch-fixture.sh``.
       Done 2026-11-29 (unit 7a): the first requires every file of Phase
       00's outputs a test reads, 24 by name under ``comet/``,
       ``percolator-3.07.1/``, ``percolator-3.09/``, ``limelight/``,
       ``corrupt/`` and ``decoy-chain/`` (existence; each test holds its
       file to its own digest), naming the missing one and
       ``run_scientific_path.sh``
   * - ``scripts/verify-results-gates.sh``
     - Phase 00's Percolator outputs; controls 7a and 7b quote ``lnrSp``'s
       standard deviation and mean absolute weight. Moved 2026-11-27 (unit
       5c) to the new weights' (``0.06219503374243174`` against
       ``0.07617304860207008``; ``0.3606666666666667``), computed by
       ``scripts/fixtures/counters/weights_injections.py``, which first gave the
       old strings from the old file; 7b's rank (1, 21) and 7c's (``Charge1``,
       18, 19) are unchanged. Run again on 2026-11-28 it gives every one of
       these exactly but 7a's expected value, which it gives as
       ``0.062195033742431724``, two units in the last place from the
       ``0.06219503374243174`` Java prints and the harness quotes (its sums are
       not in Java's order); the ``results`` control grades the harness's
       string against the real assertion
     - moved
   * - ``scripts/verify-hardening-gates.sh``
     - the text of a CI stub it injects into
     - text. done 2026-11-29 (unit 7b): controls K and Ka read
       ``nightly-windows-raw.sh``, the one PHASE-15 stub left, whose text
       names neither ``D-006`` nor the old fixture. Since unit 11
       (2026-12-04) it is real, K requires it real and Ka plants a stub in
       its place (:ref:`dev-test-fixtures-raw`)

CI steps and the suites' own messages
-------------------------------------

.. list-table::
   :header-rows: 1
   :widths: 40 44 16

   * - File
     - What it says
     - Moves
   * - ``scripts/ci/nightly-large-dataset.sh``,
       ``nightly-determinism-fixture.sh``,
       ``nightly-performance-fixture.sh``, ``nightly-gui-tests.sh``,
       ``nightly-windows-raw.sh``, ``release-e2e-canonical.sh``,
       ``release-e2e-limelight.sh``, ``release-e2e-noxml.sh``
     - stubs that exit 70 saying ``D-006``'s CI fixture is open and
       ``scratch/fixture`` is not it
     - text, then real work. done 2026-11-29 (unit 7b): the first three are
       real -- each fetches the fixture directory into the job's own
       ``_build/ci-fixture`` with ``fetch-fixture.sh`` and runs the matrix's
       pairs, the determinism suite or the performance suite's fixture part
       over it -- and a new step, ``nightly-fixture-acceptance.sh``, runs the
       acceptance check with ``--require-committed`` and its self-test
       (:ref:`dev-test-fixtures-ci`). The other five stay stubs that exit 70,
       each saying what it waits for now: a display on the runner,
       Percolator 3.09 or the packaged archive (``nightly-gui-tests.sh``, the
       three ``release-e2e-*``), or the RAW smoke test through the product
       (``nightly-windows-raw.sh``, unit 11); none names ``D-006`` as open.
       Since unit 10a (2026-12-02) the three ``release-e2e-*`` are real on
       Linux and fetch the fixture there (:ref:`dev-e2e-release-steps`), and
       since unit 11 (2026-12-04) ``nightly-windows-raw.sh`` is real
       (:ref:`dev-test-fixtures-raw`)
   * - ``.github/workflows/nightly.yml``
     - three comments saying no fixture exists on a runner
     - text. done 2026-11-29 (unit 7b), with a toolchain step in each
       fixture job and the ``fixture-acceptance`` job
   * - ``scripts/matrix/matrix.py``, ``determinism.py``, ``run-matrix.sh``,
       ``scripts/perf/performance.py``, ``run-performance.sh``
     - refusal messages and usage naming ``scratch/fixture`` as the local
       fixture
     - moved 2026-11-27 (unit 5d): they name ``fetch-fixture.sh`` and
       ``scratch/fixture-ci``, as do the three JUnit classes' refusals

Documents
---------

.. list-table::
   :header-rows: 1
   :widths: 40 44 16

   * - File
     - What it says
     - Moves
   * - ``docs/developer/testing.rst``
     - commands with ``COMETGUI_MATRIX_FIXTURE=scratch/fixture``; the
       fixture described as the K562 pair and the human proteome; numbers
       from present runs throughout
     - text. done 2026-11-28 (unit 5e): the commands, the fixture, ``D-020``'s
       warning, the goldens' review records and the CI state made true; dated
       evidence marked as dated
   * - ``docs/developer/e2e_harness.rst``,
       ``limelight_integration.rst``, ``pdv_integration.rst``,
       ``results_model.rst``, ``workflow_engine.rst``,
       ``version_capabilities.rst``, ``comet_parameter_schema.rst``
     - name ``scratch/fixture``, the proteome or its first 1,000 records,
       and quote counts (1,201 and 1,053; 3,285 and 3,187; the subset's
       digest)
     - text. done 2026-11-28 (unit 5e): each statement of what the tests read
       made true; counts quoted as current retaken from the present tests,
       dated findings marked as dated
   * - ``docs/developer/limelight_upload_spike.rst``,
       ``pdv_mztab_spike.rst``, ``docs/reference/percolator_options.rst``
     - cite Phase 00's outputs
     - no: dated findings
   * - ``docs/feasibility/fixture-candidates.rst``,
       ``scientific-path.rst``, ``small-thermo-raw-files.rst``,
       ``pdv-converter-spike.rst``; ``phases/PHASE-00-feasibility.rst``
     - Phase 00 evidence: the fetch, the source's digests, the first search
     - no: dated evidence
   * - ``scripts/feasibility/fetch_ephemeral_input.py``,
       ``pdv_spike.sh``; ``scripts/spikes/limelight_upload_spike.py``,
       ``pdv_mztab_spike.py``
     - the fetcher pins the source; the spikes read Phase 00's outputs
     - no, unless the fetcher is to fetch the source again: its address now
       serves release 2026_04. Since 2026-11-28 (unit 5e)
       ``check-no-proteome.sh`` exempts these as evidence and is red if any
       test, script, gate or job runs the part of one that reads the
       proteome or the old fixture
   * - ``docs/decoys.rst``
     - a user-facing example of a message, quoting "1807 target rows" from
       the search of the first 1,000 records
     - text, if the example is to stay a real one. done 2026-11-28 (unit 5e): retaken from ``RealStepTest``'s present
       run, 1942 target rows
   * - ``docs/developer/tool_registry.rst``, ``manifests/tools.json``
     - the evidence notes of the Comet 2026.03.0 intake (2026-10-04): PIN
       rows and spectrum queries of two partial searches against the whole
       proteome
     - no: dated evidence
   * - ``cometgui-tools/src/test/java/org/cometgui/tools/comet/PinText.java``
     - the 23 feature values of one real PIN row (scan 11188), used as
       constructed text
     - no
   * - ``DECISIONS.rst``, ``STATUS.rst``
     - ``D-006``'s table names ``UP000005640_9606.fasta``, 20 652 records
     - tier 1's
   * - 25 files under ``handoffs/``
     - the record of earlier phases
     - no: history
   * - six classes under ``cometgui-tools/src/main/java``
       (``CometSearchCommands``, ``PinHeader``, ``LimelightConverterCommand``,
       ``LimelightQValueCutoff``, ``PepXmlSet``, ``PercolatorCommands``)
     - comments citing ``docs/feasibility/scientific-path.rst`` as evidence
     - no

.. _dev-test-fixtures-limits:

What this page does not establish
=================================

* **Linux x86-64 only.** Every count here is from one host. The floors have
  never been met, or missed, on a macOS or Windows runner, and Comet's and
  Percolator's counts can differ between platforms; the margins were chosen
  with that in mind and have not been tested against it.
* **The floors were confirmed by tier 1** on 2026-11-12, by running the
  check, and the owner accepted reporting Percolator's negative-sample warning
  without failing on it the same day (``D-020``, option A).
* **The series is one sample at each size.** The background rule is fixed, so
  each size is one particular set of records; another rule would give other
  counts at the same size.
* **The list of what the change touches can miss a file that names nothing.**
  It was made by searching for the fixture's names, digests and sizes and for
  the helpers that read it. A committed file *derived* from the fixture that
  quotes none of those is found only by reading: one such group was, the
  index headers under ``fixtures/comet-index``. There may be another.
* **What the no-proteome check sees.** Since 2026-11-28 (unit 5e) the tree is
  moved: every test, golden, baseline and gate harness that searches real
  spectra reads the fixture directory and the committed FASTA, and
  ``bash scripts/fixtures/check-no-proteome.sh`` (the ``proteome`` control of
  ``verify-all-gates.sh``; ``--self-test`` shows each planted reader red) is
  red on any test, script, gate or job that reads the whole proteome
  (``UP000005640_9606.fasta``), a file cut from it or an output of a search
  against it by a digest that identifies it, or the old local fixture
  directory. Its one allowed exception, ``fixture-fasta.sh verify --source``,
  is named in it. It reads text, by a stated rule -- code is a reader,
  comments and the named classes of record (documentation, the FASTA's
  derivation, dated records, Phase 00's and the spikes' evidence) are
  mentions -- so a reader handed the proteome's path from outside the tree, or
  a cut of it pinned nowhere under another name, is not seen. A CI stub's
  printed text was exempt too until 2026-11-29 (unit 7b), when no stub named
  the old fixture any more; it is read as code since.
* **What the CI jobs have shown, and no more.** Since 2026-11-29 (unit 7b)
  the nightly's ``large-dataset``, ``determinism-fixture``,
  ``performance-fixture`` and ``fixture-acceptance`` jobs fetch the fixture
  on a runner. One run on one hosted Linux runner, the same day, passed
  against the reviewed goldens and cleared every floor, with the self-test
  red where it must be (:ref:`dev-test-fixtures-ci`). One run is one sample;
  the floors are still unmeasured on macOS and Windows.
