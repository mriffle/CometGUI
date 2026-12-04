.. _user-faq:

==========================
Frequently asked questions
==========================

Short answers, each with the page that answers it properly.

.. contents:: Questions
   :depth: 1
   :local:

Do I need to install Comet or Percolator myself?
================================================

No. CometGUI downloads each tool from its publisher, checks it against the
checksum it expects, runs it once to see what it can do, and keeps it in its
own folder. You press **Install** in the Tool Manager. The exception is an
Intel Mac, for which no Comet is published: there you register a Comet you
built yourself. :doc:`tool_manager`, :doc:`platform_support`.

Which Percolator will my run use?
=================================

The newest one on your computer that can do everything the run needs. If you
switch on Limelight conversion, that is 3.07.1, because 3.09 cannot write the
XML file Limelight needs; the Percolator section tells you when it passed over
a newer version and why, and the run records it. :doc:`percolator`.

Why can't this run be converted for Limelight?
==============================================

Because its Percolator did not write Percolator XML -- usually because it was
3.09, or Limelight conversion was off when it ran. You do not need to search
again: the Limelight section offers to rescore the run with 3.07.1, reusing
Comet's results. :doc:`limelight`, :ref:`troubleshooting-limelight-unavailable`.

Does Limelight conversion work on my computer?
==============================================

Out of the box on Linux (x86-64), Windows (x64) and Macs with Apple silicon
(with Rosetta 2 installed). On an Intel Mac you first need a Comet of your
own. :ref:`platform-support-percolator-limelight`.

Why was my folder (or file) refused?
====================================

Its name would make a tool fail, or write a results file that cannot be read.
On Windows that is a letter outside plain English (such as "é") in the
FASTA's folder or in a spectrum file's own name, or, in a spectrum folder or
your account's folder, a letter the computer's code page cannot represent
(such as "ł" on an English Windows); an accented letter there that the code
page has is repaired, not refused (:ref:`comet-windows-pepxml-repair`). On
every platform it is ``&``, ``<`` or ``"``. Move or rename the file as the
message says. :doc:`known_limitations`.

Does CometGUI change my spectrum files or my FASTA?
===================================================

No. It reads them, records their checksums, and writes everything into the
run's own folder. Percolator's and Comet's own output files are not changed
either; where CometGUI needs a different version of one -- Comet's pepXML
without a repeated match, or on Windows Percolator's XML with one line
repaired -- it writes a copy and records both. :doc:`workflow`,
:doc:`provenance`.

What does "partial" mean in a run's record?
===========================================

"Do not use this file as a result of this run." Every file written by a step
that failed or was cancelled is marked partial, even one that happens to be
whole. :doc:`provenance`.

Percolator warned that "the number of negative samples read is too small". Is my run wrong?
===========================================================================================

No. Percolator had few decoy matches to learn from, which is expected on
small searches; it still trains and scores the run.
:ref:`percolator-few-decoys-warning`.

Will the uploaded Limelight file show anything about my computer?
=================================================================

Yes: the full path of your FASTA file, which anyone who can see the project
on the server can see. :ref:`limelight-what-the-file-shows`.

Is my Limelight submit key stored?
==================================

Never in a file of CometGUI's, a log or a run's record. If you tick
**Remember the key for this server**, it is kept in the desktop keyring on a
Linux computer that has one; elsewhere -- macOS, Windows, or Linux without a
keyring -- it is remembered only until CometGUI closes. :doc:`limelight`.

Can I see exactly what a run did?
=================================

Yes. The Provenance section shows every tool's version and checksum, every
setting with where its value came from, every command exactly as it ran, and
every file with its checksums; the same record is in the run's folder.
:doc:`provenance`, :doc:`reference/command_examples`.

Where are my runs?
==================

In CometGUI's project, inside your user account's application data folder;
each run has its own folder. The Provenance section's **Open file location**
opens it. :doc:`workflow`.
