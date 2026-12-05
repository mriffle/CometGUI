.. _user-known-limitations:

=================
Known limitations
=================

This page lists, in one place, what CometGUI cannot do in this release and
what to do instead. Most entries are about **the names of folders and files**:
a few characters in a path, or a non-English letter in a path on Windows, stop
a scientific tool from writing a file that can be read back. CometGUI checks
for these **before** a tool starts and tells you exactly which folder or file
is the problem, so that a search never fails half-way through or, worse,
produces a file that looks fine and is not.

Each entry says what you see, why it happens, and what to do instead. Where
a decision recorded for this release says that a later release may lift the
limitation, the entry says so; otherwise nothing is promised.

The per-platform picture -- which Percolator versions CometGUI installs, which
of them write the file Limelight needs, and what has been run where -- is on
:doc:`platform_support`. Problems that are not limitations of CometGUI, and
how to diagnose them, are on :doc:`troubleshooting`.

.. contents:: Contents
   :depth: 2
   :local:

.. _known-limitations-windows-letters:

Windows: letters outside plain English in folder and file names
================================================================

**In short:** on Windows, keep your spectrum files, your FASTA file and any
other file you give Comet in a folder whose full path uses only plain English
letters, digits and ordinary punctuation -- for example ``C:\proteomics`` or
``C:\CometData``. A folder named ``protéomique`` or ``Müller``, or a file named
``échantillon.mzML``, is refused before the search starts, with a message that
names it.

Why: Windows programs such as Comet and Percolator are given file names
through an older route that can carry only the letters of the computer's
*code page* -- the limited alphabet Windows sets for each language (for an
English or Western European Windows, roughly the Latin letters with their
accents; for a Polish Windows, a different set). Some tools are stricter still
and need plain English letters only (the characters known as *ASCII*). The
entries below say which rule applies where.

These checks run on Windows only. On Linux and macOS, accented letters in
paths are not refused (but see the entries that apply to every platform,
further down).

Any letter the computer's code page cannot hold, for any tool
-------------------------------------------------------------

**What you see.** A message that begins *"CometGUI did not start ..."* and
names the program, the part of its command line that holds the letter, the
letter itself with its code (for example ``'ł' (U+0142)``), and this
computer's code page. The tool is not started.

**Why.** Windows would hand the program a different name in place of that
letter, so the program could fail to find the file -- or open the wrong one.
CometGUI refuses rather than let that happen. This check applies to every
program CometGUI starts on Windows: Comet, Percolator, PDV and the Limelight
converter.

**What to do.** Move the files to a folder whose name has none of the letters
the message lists, and choose them again.

The files Comet reads through its parameter file
------------------------------------------------

**What you see.** Before the search starts, the Run section refuses it with a
message such as::

    database_name (...) = C:\Users\...\protéomique\human.fasta: the file's full
    path holds 'é' (U+00E9), which is not a plain English letter, digit or
    punctuation mark. On Windows, Comet cannot open a file whose folder or file
    name holds such a character (one outside ASCII), so the search would fail.
    Move the file to a folder whose full path has only plain English letters,
    digits and ordinary punctuation -- for example C:\proteomics -- and choose
    it again.

This applies to the five Comet parameters that name a file: the sequence
database (``database_name``), ``peff_obo``, ``compoundmods_file``,
``spectral_library_name`` and ``protein_modslist_file``.

**Why.** Comet reads its parameter file (``comet.params``) using the Windows
code page, and on Windows it cannot open a file whose folder or name holds any
letter outside plain English -- even "é", which the code page can hold. It
stops with *"cannot read FASTA sequence database file"*. This was measured on
a Windows machine (a hosted GitHub runner, release run 7). Nothing about how
the FASTA is given to Comet changes; CometGUI only refuses early, with a
message you can act on.

**What to do.** Move the file to a folder such as ``C:\proteomics`` and choose
it again in the Comet Parameters section.

*A later release may lift this* -- for example by giving Comet these files by
another route. That needs the effect on Comet's results files, the Limelight
converter and PDV measured first, so it is not attempted in this release.

.. _comet-windows-pepxml-repair:

Comet's results file on Windows: repaired, not refused
------------------------------------------------------

Comet has the same habit as Percolator (below): on Windows it writes the path
of the folder it saves its results in, and the path of each spectrum file,
into its results file (the *pepXML*) in the code page, although the file says
it uses the international encoding (UTF-8). A letter such as "é" -- in your
Windows account name, which CometGUI's project folder holds
(``%APPDATA%\CometGUI\projects\default``), or in the folder of your
spectrum files -- would then make the file unreadable. **CometGUI repairs
those three paths in the file instead**: just after Comet finishes, it
re-writes only them in UTF-8, keeps Comet's own file beside the copy as
``<name>.pep.comet-original.xml``, and every later step -- the check of
Comet's output, the results, PDV and the Limelight conversion -- reads the
repaired copy. Nothing else in the file changes, the scores least of all, and
the run's provenance record says what was repaired (:ref:`what it records <provenance-comet-pepxml-repair>`).
So a Windows account whose name has an accented letter, and a spectra folder
such as ``C:\Données``, work. The release checks run a real search this way
on a hosted Windows runner (release run 16). On Linux and macOS nothing is
repaired: there Comet writes UTF-8.

.. _known-limitations-windows-spectrum-names:

What is still refused there on Windows
--------------------------------------

**What you see.** Before the search starts, a message naming one of these:

* **the name of a spectrum file** that holds any letter outside plain
  English, such as ``échantillon.mzML``;
* **the folder of a spectrum file**, or **the project's runs folder**, when it
  holds a letter that the computer's code page cannot represent at all (for
  example "ł" on an English or Western European Windows).

**Why.** A spectrum file's name goes further than its folder: Comet writes it
into every result it reports and into the file Percolator reads, and
Percolator copies it into its own results. Those files are not repaired, so
the name must be plain English. A letter outside the code page cannot even
reach Comet: Windows hands Comet a damaged path in its place.

**What to do.** Rename the spectrum file using plain English letters, or move
the spectrum files to a folder such as ``C:\CometData``, and choose them
again. If the message names **the project's runs folder**, your Windows account
name holds such a letter. CometGUI cannot move its project; the message says
what works -- a Windows account whose folder name uses only letters of the
code page, or setting Windows's *language for non-Unicode programs* to one
whose code page has the letter. A letter the code page has, such as "é" on an
English Windows, is not refused.

Percolator's XML on Windows: repaired, not refused
--------------------------------------------------

Percolator 3.07.1 has the same habit as Comet: on Windows it copies its own
command line into its XML results file in the code page. Because CometGUI
keeps the tools it installs inside your account's application data folder,
an accented account name would otherwise have made Limelight export impossible
with nothing you could move. **CometGUI repairs that one line instead** --
nothing else in the file, and never the scores -- and keeps Percolator's
original file beside the repaired copy. This is not a limitation; it is
explained on :ref:`percolator-windows-xml-repair`.

.. _known-limitations-xml-characters:

Every platform: "&", "<" and '"' in folder and file names
=========================================================

**In short:** on every platform, do not use ``&``, ``<`` or ``"`` in the names
of the folders and files you give CometGUI. A folder called
``Smith & Jones`` is the usual way to meet this.

**Why.** Comet and Percolator write file paths into their XML results files
without the *escaping* XML requires -- that is, without replacing these
characters by the codes XML uses for them. In XML, ``&`` and ``<`` have a
meaning of their own (and ``"`` does inside an attribute), so a path holding
one makes the whole file unreadable: CometGUI could not read Comet's results,
and the Limelight converter could not read Percolator's. This was measured on
a Linux computer with the very releases CometGUI installs; every program that
reads these files agreed. ``>`` and ``'`` break nothing and are not refused.
The measurements are recorded in the developer documentation at
:ref:`dev-e2e-xml-path-characters`.

**What you see.** Before the search (or before Percolator, where only
Percolator is affected), a message naming the folder or file and the
character, for example::

    The name of spectrum file 1, a&b.mzML (in /data/run1), holds '&' (U+0026),
    a character XML gives a meaning of its own. Comet writes it into its
    results file (the pepXML) without the escaping XML needs, so the results
    could not be read and the search would fail after Comet. Rename the file
    without '&' (U+0026) and choose it again.

**What is checked, and when:**

.. list-table::
   :header-rows: 1
   :widths: 40 20 40

   * - Path
     - Characters refused
     - When
   * - The name of each spectrum file
     - ``&`` ``<`` ``"``
     - Before every search
   * - Each file a Comet parameter names: the FASTA (``database_name``),
       ``peff_obo`` and the other file parameters
     - ``&`` ``<`` ``"``
     - Before every search
   * - The index Comet would search, when one is used (it is kept in the
       project's folder and named after the FASTA)
     - ``&`` ``<`` ``"``
     - Before every search
   * - The project's runs folder and each spectrum file's folder
     - ``&`` ``<`` ``"``
     - Before every search with Comet 2026.02.2. Comet 2026.03.0 escapes these
       two paths itself, so they are not refused for it.
   * - The project's runs folder, and the Percolator program's own path
     - ``&`` ``<``
     - Before Percolator, only when Percolator is asked to write its XML
       (that is, when Limelight conversion is switched on)

**The finding behind the last row.** Before this release's check existed, a
folder holding ``&`` made Percolator's XML unreadable **on every platform**,
and the problem appeared only when the Limelight conversion failed. CometGUI
now refuses it before Percolator starts.

**What to do.** Rename the folder or file without the character, or move the
files to another folder, and choose them again. The runs folder is inside your
user account's application data folder and cannot be moved in this release:
if your home folder's name holds ``&`` or ``<``, see the next entry.

.. _known-limitations-percolator-folder:

Every platform: a home folder whose name holds "&" or "<"
---------------------------------------------------------

**What you see.** Limelight export is unavailable, and CometGUI says why -- on
the Percolator row of the Tool Manager, in the Percolator section, in the Run
section and in the run's warnings::

    Limelight export is unavailable with Percolator 3.07.1: the folder ...
    holds '&' (U+0026), which Percolator copies into its XML results file in a
    way that makes that file unreadable, so CometGUI cannot use it for
    Limelight. Searches still run; only the Limelight export is affected. That
    folder is where CometGUI keeps the tools it installs, inside your user
    account's application data folder, so its name follows from your home
    folder's name, and CometGUI has no setting to move it. To export to
    Limelight, register a Percolator kept in a folder whose path has no '&' or
    '<' (in the Percolator section), or use CometGUI from a user account whose
    home folder's name has neither.

**Why.** CometGUI keeps the tools it installs inside your account's
application data folder, so that folder's name follows from your home folder's
name. Percolator copies its own path into its XML results file without
escaping, so a Percolator kept there cannot write a readable XML file. There
is no repair for this in this release.

This is said only for a Percolator release that would otherwise write XML --
3.07.1 and 3.06.5. Percolator 3.09 and 4.x write no XML anywhere, so they
never give Limelight export whatever their folder, and CometGUI says nothing
about the folder for them.

**What to do.** Searches still run and their results are complete; only the
Limelight export is affected. To export to Limelight, register a Percolator
that writes XML, kept in a folder whose path has neither ``&`` nor ``<``
(**Register a local Percolator binary...** in the Percolator section; see
:doc:`percolator`), or use CometGUI from another user account. A Percolator
you register yourself in such a folder gets its own message, which says that
CometGUI did not see it write its XML file and that its folder (or its file
name) holds the character -- without claiming that the folder was the cause.

**The project folder too.** CometGUI keeps its one project in the same
application data folder, so such a home folder puts the character in the
project's runs folder as well, and CometGUI cannot move the project. What
works and what does not, each said before the search starts:

* Comet 2026.03.0 searches from it; Comet 2026.02.2 does not (it writes the
  runs folder's path into its results file without escaping), so choose
  2026.03.0.
* A search without an index mode works; an index mode does not (the index is
  kept in the project's folder, and Comet writes its path unescaped).
* The search and Percolator's results work; the Limelight export does not
  (Percolator writes the run folder's path into its XML unescaped).

Because the runs folder is in the same application data folder, a home folder
holding ``&`` or ``<`` also means that a run with Limelight conversion
switched on is refused before Percolator (the table above), and that every
search with Comet 2026.02.2 is refused. Searches with Comet 2026.03.0 and
Limelight conversion off are not affected.

.. _known-limitations-xml-values:

Every platform: "&", "<" and '"' in three Comet settings
========================================================

**What you see.** In the Comet Parameters section, the setting is marked in
error and **Run** is blocked, with a message such as::

    decoy_prefix = DE&COY_ holds '&' (U+0026), a character XML gives a meaning
    of its own. Comet writes it into its results file (the pepXML) without the
    escaping XML needs, so the results could not be read and the search would
    fail after Comet. Remove it from the value, or use another character.

For the enzyme table the message names the row, for example *"enzyme row 1,
selected by search_enzyme_number and sample_enzyme_number: its name Tryp&sin
holds '&' (U+0026) ... Remove it from the row's name in the
[COMET_ENZYME_INFO] table, or use another character."*

**Which settings.** ``decoy_prefix``, ``pinfile_protein_delimiter``, and, in
the enzyme table (``[COMET_ENZYME_INFO]``), the **name and the cut and no-cut
residues of the rows the search selects** (by ``search_enzyme_number`` and
``sample_enzyme_number``). Rows the search does not select are not checked,
because Comet does not write them. This applies on every platform.

**Why.** Comet copies these values into its results file without escaping
them, exactly as it does the paths above, and ``decoy_prefix`` and the
delimiter also reach Percolator's results. No default value and nothing
CometGUI writes for you holds these characters; you meet this only if you type
one.

**What to do.** Use another character -- ``_`` or ``-`` for a decoy prefix,
for example.

.. _known-limitations-rosetta:

Apple silicon: Percolator needs Rosetta 2
=========================================

The Percolator builds that write XML (3.07.1 and 3.06.5) are published for
Intel Macs only. On a Mac with Apple silicon they run under Apple's
**Rosetta 2**, which is not installed on every Mac. This is a requirement
rather than a limitation of CometGUI: CometGUI checks for Rosetta 2 before it
installs such a build, in the Tool Manager, in the Percolator section, in the
Run section and immediately before the Percolator stage, and if it is missing
it says so and how to install it::

    softwareupdate --install-rosetta

(run in Terminal; it may ask you to agree to Apple's licence and for your
password). Details: :ref:`platform-support-rosetta`.

.. _known-limitations-unsigned:

The macOS and Windows packages are not signed
=============================================

**What you see.** The first time you open CometGUI, macOS or Windows warns
you that it cannot check the application or its developer, and may refuse to
open it.

**Why.** Signing a package (and, for macOS, having Apple *notarise* it) needs
certificates and credentials that this release does not have. The release
pipeline's signing step says so and does nothing else; nothing pretends to be
signed. The Linux archive is not signed either, but it comes with a
``SHA256SUMS`` file you can check it against.

**What to do.** This is what each system does with any unsigned application;
it has not been tried on a real user's computer with CometGUI's packages, so
the wording you see may differ:

* **macOS**: in Finder, Control-click (or right-click) CometGUI in
  Applications and choose **Open**, then confirm. On recent macOS versions,
  open **System Settings -> Privacy & Security** and choose **Open Anyway**
  next to the message about CometGUI.
* **Windows**: when *Windows protected your PC* appears, choose **More info**,
  then **Run anyway**.

Only do this for a package you downloaded from the project's own release page
and whose checksum matches. See :doc:`installation`.

Other limits worth knowing
==========================

* **One project, in a fixed place.** CometGUI keeps every run in one project
  inside your user account's application data folder and offers no way to
  choose another folder. Two copies of CometGUI cannot use it at once: the
  second is refused, naming the first.
* **Very long paths.** Comet cannot use a FASTA whose full path is 511 bytes
  or longer, and it cuts the path of the run's own parameter file at 511
  bytes. CometGUI does not check these lengths beforehand. Keep the FASTA's
  path, and your home folder's, well short of that; see
  :ref:`troubleshooting-long-paths`.
* **A Percolator or Comet you register yourself** lasts until CometGUI exits
  (:ref:`tool-manager-limits`).
* **Thermo RAW files** are read by Comet on Windows only.
