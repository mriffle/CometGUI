.. _user-installation:

============
Installation
============

You install **CometGUI itself** from one package. It brings its own Java, so
you do not need Java on your computer. **The scientific tools -- Comet,
Percolator, PDV and the Limelight converter -- are not in the package**:
CometGUI downloads and installs them for you, from their publishers, in its
Tool Manager (:doc:`tool_manager`).

.. contents:: Contents
   :depth: 2
   :local:

Which package
=============

.. list-table::
   :header-rows: 1
   :widths: 25 45 30

   * - Computer
     - Package
     - Notes
   * - Linux x86-64
     - ``CometGUI-<version>-linux-x86_64.tar.gz``, with
       ``CometGUI-<version>-linux-x86_64.tar.gz.sha256``
     - An archive: unpack and run.
   * - Windows x64
     - ``CometGUI-<version>.msi``
     - An installer. Not signed in this release.
   * - macOS
     - ``CometGUI-<version>.dmg``
     - A disk image, built on a Mac with Apple silicon. Not signed or
       notarised in this release. It has not been tried on an Intel Mac.

Each release also carries a ``SHA256SUMS`` file listing the SHA-256 checksum
of every package, and a software bill of materials (SBOM) listing every
library inside CometGUI.

What each platform supports once installed -- in particular which Percolator
versions, and whether Limelight conversion works there out of the box -- is on
:doc:`platform_support`.

Check the download first
========================

Because the Windows and macOS packages are not signed, the checksum is the
way to know that the file you have is the file the project published. Compare
the package's SHA-256 with the line for it in ``SHA256SUMS``:

* Linux: ``sha256sum -c CometGUI-<version>-linux-x86_64.tar.gz.sha256``
  (it prints ``OK``);
* macOS: ``shasum -a 256 CometGUI-<version>.dmg``;
* Windows (in PowerShell): ``Get-FileHash CometGUI-<version>.msi -Algorithm
  SHA256``.

If the two differ, do not install the file: download it again.

Linux
=====

Unpack the archive into a folder of your own, and start CometGUI from it::

    mkdir -p ~/apps
    tar -xzf CometGUI-<version>-linux-x86_64.tar.gz -C ~/apps
    ~/apps/CometGUI/bin/CometGUI

CometGUI never writes into the folder it was unpacked into; you may make it
read-only. It needs a graphical desktop. To uninstall, delete the unpacked
``CometGUI`` folder.

Windows
=======

Run ``CometGUI-<version>.msi``. It lets you choose the installation folder,
and adds CometGUI to the Start menu (in a *CometGUI* group) and a shortcut to
the desktop. It installs CometGUI for every user of the computer, so Windows
may ask for an administrator's permission. Because the
installer is not signed, Windows may first show *Windows protected your PC*:
choose **More info**, then **Run anyway** -- only for a file whose checksum
you have checked (:ref:`known-limitations-unsigned`). To uninstall, use **Settings -> Apps** (or *Add or remove
programs*).

Comet and Percolator for Windows need **Microsoft's Visual C++ runtime**. If
it is missing, the Tool Manager says which file is missing
(``MSVCP140.dll``, for example); install the Visual C++ Redistributable from
Microsoft.

**Before you search on Windows**, read
:ref:`known-limitations-windows-letters`: folders whose names hold letters
outside plain English are refused, and in this release a Windows account
whose name holds such a letter cannot run searches.

macOS
=====

Open ``CometGUI-<version>.dmg`` and copy **CometGUI** into your Applications
folder. Because the package is not signed or notarised, macOS refuses to open
it the first time. Control-click (or right-click) CometGUI in Applications and
choose **Open**, then confirm; on recent macOS versions, open **System Settings
-> Privacy & Security** and choose **Open Anyway** (:ref:`known-limitations-unsigned`).
To uninstall, move CometGUI from Applications to the Trash.

On a Mac with **Apple silicon**, the Percolator builds that write the file
Limelight needs run under Apple's **Rosetta 2**. CometGUI checks for it and
tells you how to install it if it is missing (:ref:`platform-support-rosetta`).
On an **Intel Mac** there is no Comet CometGUI can install; you would need to
register a Comet you built yourself (:ref:`tool-manager-no-managed-build`).

The first start
===============

The first time it starts, CometGUI has no tools installed and no runs.
Everything it keeps is in one folder inside your user account's application
data folder:

* Windows: ``%APPDATA%\CometGUI``
* macOS: ``~/Library/Application Support/CometGUI``
* Linux: ``~/.local/share/cometgui`` (or ``$XDG_DATA_HOME/cometgui``)

That folder holds the tools CometGUI installs and your project with every run.
Uninstalling CometGUI removes the application, not this folder, so your
runs are kept. Delete the folder yourself if you want them and the tools gone.

Next: install the tools you need and run a first search, as described in
:doc:`getting_started`.
