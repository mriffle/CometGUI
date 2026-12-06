.. _user-tool-manager:

============
Tool Manager
============

CometGUI installs the scientific tools it runs -- Comet, Percolator, PDV and
the Limelight converter -- so that you do not have to. The Tool Manager is
where you see which builds this machine can have, install one, watch it being
installed, and read what the installer found out about it afterwards.

Nothing here asks you to choose a download, find a checksum or unpack an
archive. What it does ask you to read is the **evidence** beside each claim,
because a build this project has watched run and a build nobody has ever
started are both offered here, and the difference matters.

.. note::

   **This page describes what the Tool Manager does.** It is complete about
   its own limits: :ref:`tool-manager-limits` lists the things it cannot do,
   rather than leaving you to find them. What each tool is *for* is in
   the pages for :doc:`percolator`, :doc:`pdv` and :doc:`limelight`; which
   builds exist for your platform is in :doc:`platform_support`.

.. contents:: Contents
   :depth: 2
   :local:

What you see
============

One line at the top says what the list holds -- ``6 tool builds on this
host.`` -- and then one row per build.

A row is a whole build, not a tool: a tool can appear more than once, because a
tool can have more than one version, and a binary you registered yourself is a
row of its own after the releases CometGUI can install.

Each row carries:

**The tool and the version**
    ``Percolator 3.07.1`` -- the tool by the name this guide uses (Comet,
    Percolator, PDV, Limelight converter), and the version as upstream spells
    it, always. (The directory it installs into uses a lower-case name and a
    normalised version, so you may see ``percolator/3.7.1/`` on disk. Same
    release.) A screen reader hears the same name: the row's **Install** is
    announced as "Install Percolator 3.07.1".

**Where it came from and what state it is in**
    ``CometGUI-managed: not installed``. See :ref:`tool-manager-row-states`.

**What the build can do, and how that is known**
    ``Capabilities: writes Percolator XML (observed by running it), writes
    decoys into Percolator XML (observed by running it)``, or ``Capabilities:
    none declared``. See :ref:`tool-manager-capabilities`.

**Advisories**
    The caveats that come with this version, each on its own line, or
    ``Advisories: none``. They are printed word for word as the registry holds
    them, because re-wording a caveat is the application saying something the
    registry did not.

**How large the download is**
    ``Download: 2,798,963 bytes``. See :ref:`tool-manager-download-size`.

**Why a build will not run here**, where that applies
    The loader diagnostic, printed exactly as produced, naming what the build
    requires, what this machine has, and what else you could use instead.

**Why the last install attempt failed**, where it did
    The install step that failed and the cause in its own words. See
    :ref:`tool-manager-failed-install`.

**Where it is installed**, once it is
    ``Installed at: ...``.

And two actions: **Install**, available for a managed build that is not
installed or whose last attempt did not succeed, and **Cancel**, available
while an install of that row is running.

.. _tool-manager-row-states:

The four kinds of row
=====================

.. list-table::
   :header-rows: 1
   :widths: 24 30 46

   * - Kind of row
     - What the row says
     - What you can do

   * - **Installed**
     - ``CometGUI-managed: installed``, with the path it installed to.
     - Nothing needs doing. The capabilities shown are the ones the installer
       probed on this machine.

   * - **Available**
     - ``CometGUI-managed: not installed``, or ``CometGUI-managed: the last
       install attempt did not succeed``, or ``CometGUI-managed: installing``
       while one is running.
     - **Install** fetches it. A failed attempt can be started again.

   * - **Unavailable on this platform**
     - ``CometGUI-managed: not published for this platform`` where upstream
       publishes nothing for this operating system and architecture, or
       ``CometGUI-managed: cannot run on this host`` where it is published but
       this machine does not meet what it requires -- for example
       Percolator 3.07.1 and 3.06.5 on a Mac with Apple silicon without
       Rosetta 2 (`When a build will not run here`_).
     - Nothing. The row is shown rather than hidden, with its reason, so that
       "where did Percolator 3.09 go?" has an answer. There is no Install
       action on it.

       The two differ in what else the row can say. *Cannot run on this host*
       comes from a real artefact record, so it carries that build's
       capabilities, its advisories and the diagnostic naming what is missing.
       *Not published for this platform* has no artefact record behind it here
       at all, so the row reads ``Capabilities: none declared``,
       ``Advisories: none`` and ``Download: nothing to fetch on this host`` --
       an absence of information, not a set of findings.

   * - **Your own binary**
     - ``Your own binary: installed``, for a Percolator or a Comet you
       registered yourself.
     - Nothing to download; it was never fetched. Note the limit in
       :ref:`tool-manager-limits`.

A build that is not published here, and a build that cannot run here, are both
**shown and not hidden**. The rule is that the application must not *promise* a
one-click install that cannot work -- not that it should pretend a release does
not exist.

.. _tool-manager-no-managed-build:

When CometGUI has no build of a tool for your computer
------------------------------------------------------

Sometimes the developers of a tool publish no build of it at all for your kind
of computer. Then CometGUI has nothing to download, and the Tool Manager says
so in one sentence above the list, rather than leaving you to work it out from
a column of rows reading ``not published for this platform``.

**On an Intel Mac this is Comet.** The Comet developers publish macOS builds
for Apple silicon only -- both macOS files they publish are Apple-silicon
programs, whatever the file names suggest -- and an Apple-silicon program
cannot run on an Intel Mac. So on an Intel Mac the Tool Manager reads:

    No CometGUI-managed Comet exists for an Intel Mac (macos-x86-64): the Comet
    developers publish no build of it for this kind of computer, so there is
    nothing for CometGUI to download and install. You can register a Comet you
    have built or obtained yourself: CometGUI runs it to read its version and
    check what it can do, and then lists it below as your own binary.

Below it, **Register your own Comet...** opens a file chooser. CometGUI runs
the file you choose to read its Comet version, checksums it, and asks it for
its parameter files to see what it can do; if any of that fails you are told
which, in a sentence of its own, and nothing is added. A Comet registered this
way appears in the list as ``Your own binary: installed`` and a search whose
parameters are for that Comet release uses it. CometGUI did not download it,
so it carries an advisory saying so, and it is never assumed to read Thermo RAW
files.

Every Comet release is still listed, as ``not published for this platform``,
with no Install action: CometGUI does not offer an install that cannot work.
On an Apple silicon Mac, on Linux and on Windows none of this appears -- Comet
is installed from the Tool Manager as usual.

The same sentence appears for any tool, on any computer, for which CometGUI's
list of published builds has none -- for example Percolator on Linux on a
64-bit ARM processor, a platform release 1 does not support. Where CometGUI
cannot register a binary of that tool, the sentence says so and there is no
register action.

Your own Percolator
-------------------

Where no managed XML-capable Percolator exists for your platform, the
documented remedy is to point CometGUI at a Percolator you already have. A
binary registered that way must be **Percolator 3.05 or newer** -- an older one
is refused with a message naming the version found and the minimum required,
and something that is not Percolator at all is refused differently from
something that is merely too old.

What you then get is an ordinary row reading ``Your own binary: installed``,
with the capabilities CometGUI probed **by running that file here**, its MD5
and SHA-256 recorded for the provenance of any run that uses it, and one
advisory saying what it cannot do for you:

    This Percolator was registered from a file on this machine. CometGUI did
    not download it and cannot check it against a pinned checksum, so its
    provenance is whatever you know about where it came from. Its capabilities
    below were probed by running it here.

There is no download figure on the row, because there was no download.

.. _tool-manager-capabilities:

Capabilities, and the evidence behind them
==========================================

Every capability is shown in a few plain words, with how it was established
in brackets after it. There are three kinds of evidence and they mean
different things. (The tool list itself, and the table in
:doc:`platform_support`, record each one by a code, given here in brackets.)

*observed by running it* (``observed-by-execution``)
    This project ran **that build on that platform** and watched it do this.
    For Percolator's XML output that means: the binary was run over a synthetic
    input of 64 target and 64 decoy rows, and the file it wrote was opened and
    inspected -- the root element, the namespace and the exact number of PSM
    entries.

*inferred from the downloaded file without running it* (``inferred-from-artefact-bytes``)
    The claim comes from markers found inside the downloaded artefact, not from
    running it.

*claimed but not checked* (``unverified``)
    The claim comes from upstream's release material alone.

The capabilities a row can show, with the code the tool list records each one
by:

.. list-table::
   :header-rows: 1
   :widths: 50 50

   * - What the row says
     - Code in the tool list
   * - writes pepXML
     - ``PEPXML_OUTPUT``
   * - writes the PIN file Percolator reads
     - ``PIN_OUTPUT``
   * - lists all of its parameters
     - ``COMPLETE_PARAMS_QUERY``
   * - reads Thermo RAW files on Windows
     - ``THERMO_RAW_WINDOWS``
   * - can search with a fragment ion index
     - ``FRAGMENT_ION_INDEX``
   * - can search with a peptide index
     - ``PEPTIDE_INDEX``
   * - can search a range of scans
     - ``SCAN_RANGE``
   * - can name its output files
     - ``OUTPUT_BASENAME``
   * - writes Percolator XML
     - ``XML_OUTPUT``
   * - writes decoys into Percolator XML
     - ``XML_DECOY_OUTPUT``
   * - writes a table of PSM results
     - ``PSM_TSV_OUTPUT``
   * - writes a table of peptide results
     - ``PEPTIDE_TSV_OUTPUT``
   * - writes decoy results
     - ``DECOY_OUTPUT``
   * - writes its learned feature weights
     - ``WEIGHTS_OUTPUT``
   * - can use several threads
     - ``THREAD_OPTION``
   * - takes a random seed
     - ``SEED_OPTION``
   * - takes a test FDR threshold
     - ``TEST_FDR_OPTION``
   * - takes a training FDR threshold
     - ``TRAIN_FDR_OPTION``
   * - takes a limit on training iterations
     - ``MAX_ITERATIONS_OPTION``
   * - can be told not to send usage data
     - ``NO_ANALYTICS_OPTION``

The first eight are Comet's, the rest Percolator's.

Two things follow from this that are worth knowing.

**Before you install, the evidence is about the artefact; after you install, it
is about your machine.** The installer probes every build it installs and the
probe's answer is what the application acts on. A capability that the registry
claims and the probe does not find is not offered downstream.

**An empty capability list is an answer, not a gap.** ``Capabilities: none
declared`` on PDV and on the Limelight converter is correct: neither has a
capability of the kind this list describes. It does not mean the probe failed.

The words *verified*, *confirmed*, *proven* and *tested* are not used anywhere
in the registry of a build nobody has run -- so if a row does not say
*observed by running it*, nobody in this project had started that binary when
the tool list was written. Some have been run since, on hosted Windows and
Mac machines, without the list being changed; :doc:`platform_support` says
which. Either way, once a build is installed on your computer, what counts is
CometGUI's own check of it there.

.. _tool-manager-download-size:

The download size is the whole transfer
=======================================

``Download: 2,798,963 bytes`` on Percolator 3.07.1 for Linux is **the number
of bytes that will move**, not the size of one file and not the size of what
ends up on disk.

That build fetches two things: the 946,303-byte portable archive holding the
binary, and the 1,852,660-byte package the two XSD schema files are taken out
of. A figure naming only the first would be three times too small for the thing
it describes, in a number you would act on before starting a transfer on a slow
connection.

PDV has no companion download, so its figure is the artefact itself:
103,407,417 bytes. It is by far the largest of the four and the one worth
starting when you have the bandwidth.

Installing, watching and cancelling
===================================

Pressing **Install** starts the work on a background thread; the interface
stays responsive and the row reports where it has got to:

``Downloading: 20,004,761 of 103,407,417 bytes``

then ``Verifying the download``, ``Extracting``, ``Installing``, ``Probing``
and finally ``Done`` -- or ``Cancelled``, or ``Failed``.

**Cancel** stops the transfer and deletes the partial file. This is the
deliberate design rather than an omission: a cancelled download does not leave
bytes behind that a later attempt would resume from and trust. The next attempt
starts from zero, which has been measured on the 103 MB PDV download -- two
requests, neither of them asking for a byte range.

An install that starts, ends or fails does not scroll the list, so a build you
have scrolled to while another one downloads is not moved away from the pointer
(a row above it still grows or shrinks by the line or two its own state adds or
removes). The keyboard focus stays in the row the install belongs to: on
**Cancel** while it runs, on **Install** again if it failed or was cancelled,
and on the row's state once the build is installed -- never on another build's
**Install**.

If a download arrives corrupt, it is rejected and **the tool is never run**.
The checksum check happens before anything is unpacked, and a failed check ends
the install without launching a process.

.. _tool-manager-failed-install:

When an install fails
---------------------

A row whose install did not succeed says so --
``CometGUI-managed: the last install attempt did not succeed`` -- and, under
it, why. The reason names the install step that failed, by its number and its
name, and then gives the cause exactly as the part of CometGUI that met it
worded it. Three examples:

* ``Install step 1 of 8, DOWNLOAD_TO_TEMPORARY_FILE, failed: SHA-256 mismatch,
  so the artefact is rejected and is never executed ...`` -- the bytes that
  arrived are not the bytes the manifest pins. The line goes on to give both
  digests.
* ``Install step 1 of 8, DOWNLOAD_TO_TEMPORARY_FILE, failed: the pinned artefact
  is no longer available upstream: HTTP 404 for ...`` -- the file has gone from
  the place upstream published it. CometGUI keeps no copy of any tool
  (``D-008``), so this is worded as an *availability* failure, with the URL and
  the checksum it expected, and never as a corrupt download or a broken tool.
* ``Install step 6 of 8, PROBE, failed: ...`` -- the build was downloaded and
  unpacked, but running it on this machine did not work. Where the build ran
  and then stopped, the line says what it exited with -- ``it exited with
  status 3`` -- because that number is often the only thing that tells one
  such failure from another.

The same line, prefixed with ``The install of <tool> <version> did not
succeed.``, is written to the console as an error, once per failed attempt.
Anything in the cause that looks like a credential -- a token in a URL, a
password -- is replaced with ``[REDACTED]`` before it reaches the row or the
console.

A cancelled install is not a failure: the row goes back to *not installed* and
carries no reason. Pressing **Install** again on a failed row starts a fresh
attempt, and the reason is cleared while it runs.

**The reason is still there after you close CometGUI and open it again.** It
is kept, already redacted, in a small text file in CometGUI's own tool cache --
``cache/failures/`` under the application-data folder, one file for each build
whose last attempt failed -- and the row reads it back. The console line is
not written again: it reports an attempt, and reopening the application makes
none. The file is removed when you press **Install** on that row again, and a
build that has since been installed never shows an older failure. If the file
cannot be written, the reason is shown for the rest of the session and the row
reads *not installed* after a restart.

.. _tool-manager-diagnostics:

When a build will not run here
==============================

A build that cannot start on this machine produces a diagnostic, and the row
shows it exactly as it was produced. It names three things: what the build
requires, what this machine has, and what else is available -- for example
``Alternatives: percolator 3.06.5 linux-x86-64``, or ``Alternatives: none
known -- registering a local binary is the documented remedy``.

A build that fails to *start* is never reported as lacking a capability. On
Windows, a missing Visual C++ runtime is reported as a missing
``MSVCP140.dll``, not as "this build cannot write XML" -- because the first
tells you to install a runtime and the second would send you to change
Percolator version for no reason.

**On a Mac with Apple silicon, Rosetta 2.** Percolator 3.07.1 and 3.06.5 are
Intel builds and run there only under Apple's Rosetta 2. CometGUI checks for
it before it installs either build and whenever it reads their rows. Without
it, the row cannot be installed and says::

    Percolator 3.07.1 is built for Intel (x86-64) Macs, so on this Mac with
    Apple silicon it runs only under Apple's Rosetta 2, and Rosetta 2 is not
    installed. To install Rosetta 2, open Terminal and run:
    softwareupdate --install-rosetta (it may ask you to agree to Apple's
    licence and for your password).

A Comet or Percolator for Intel Macs that you register yourself on such a Mac
is refused the same way, before it is run. Percolator 3.09, an Apple-silicon
build, is not affected. See :ref:`platform-support-rosetta`.

**A Percolator in a folder whose name holds "&" or "<".** CometGUI keeps the
tools it installs in a folder inside your user account's application data
folder. If your home folder's name holds ``&`` or ``<``, Percolator 3.07.1 and
3.06.5 cannot write a readable XML file from there, so their rows say that
*Limelight export is unavailable* with that Percolator, naming the folder and
the character; searches still run. Percolator 3.09 writes no XML anywhere, so
its row says nothing about the folder. What to do:
:ref:`known-limitations-percolator-folder`.

.. _tool-manager-limits:

What this section cannot do
===========================

Stated plainly, because finding these out by trying is worse.

**A registered local binary lasts the session.** A Percolator or Comet you
register yourself is checksummed, probed and shown as ``Your own binary``, and
it is forgotten when the application exits: CometGUI does not remember
registrations between sessions.

**This screen registers a binary only for a tool it has no build of.** The
register action appears only in the sentence described in
:ref:`tool-manager-no-managed-build` -- on an Intel Mac, for Comet. A
Percolator of your own is registered from the Percolator section --
**Register a local Percolator binary...**, with a file chooser
(:doc:`percolator`) -- and appears here as ``Your own binary: installed``.

**There is no Refresh.** Rows are read when the section is built and again
around an install. A tool installed or removed outside CometGUI while it is
running is not noticed until the application is restarted.

**Advisories hang off an artefact record, so a release with none here shows
none.** Percolator 3.09 publishes nothing for Linux. The row is still there,
reading ``not published for this platform`` -- but with no artefact record
behind it on this machine it carries no advisories, so the advisory saying that
3.09 cannot emit the XML the Limelight path needs is not shown on Linux. The
Percolator section names a newer version it passed over, with the capability
it lacks, only for a version that can run here -- a 3.09 you registered
yourself, for example (:doc:`percolator`).

**The long notes behind each capability are not shown.** Each capability in the
registry carries a sentence recording who established it and what they saw.
Those are in the developer documentation, at :ref:`dev-tool-registry-provenance`
and :ref:`dev-tool-registry-evidence`, not in the row.

**Reading the list is not free.** With four tools installed, building the
offered list starts three processes -- two binaries and a Java runtime -- and
took 353 ms on the development machine, because every installed build is asked
whether it still starts. On a slower machine that is a visible pause when the
section is opened.

**Windows and macOS have been seen only on hosted machines.** On a hosted
Apple-silicon Mac, the Tool Manager installed Percolator 3.07.1 after its
Rosetta 2 check answered *present*, and saw it write XML under Rosetta 2
(release run 13). On hosted Windows machines it installed Percolator 3.07.1
and saw it write XML from a home folder whose name holds an accented letter
(release run 14), and installed both Comet releases with their Thermo
libraries (the nightly Thermo RAW check). A hosted machine is a fresh computer
with the hosting service's own software, not a clean end-user machine; no
install on a real user's Mac or Windows computer has been recorded. What
CometGUI says when Rosetta 2 is missing has not been seen on a Mac (hosted
Macs have it); it is held by the application's own tests. Everything else
described here as measured was measured on Linux x86-64.
