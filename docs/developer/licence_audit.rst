.. _dev-licence-audit:

=============
Licence audit
=============

.. important::

   **Prepared, not signed.** ``AC-REL-03`` ("Licence audit of all bundled and
   transitive components is complete") is a **human sign-off**
   (``specification.rst``). This page is the audit as compiled by Phase 16
   (unit 14b) on 2026-12-05 at commit ``5153cdd8``; it is not complete in the
   specification's sense until the owner has read it, decided the questions
   :ref:`dev-licence-audit-owner` lists, and signed the block at its end. No
   agent fills in that block. Unit 16f (2026-12-05) brought
   :ref:`dev-licence-audit-notices` and the items that depend on it up to
   date when every package began to carry its notices.

Every component CometGUI ships, every tool its Tool Manager downloads, every
tool the build, the tests and CI use, and every data file the repository holds
or its tests and CI fetch -- each with its source, its licence and the
attribution it requires, and how it reaches a user. Every licence claim names
where it was read. A licence that could not be established is written
**UNKNOWN** with what was tried, never guessed.

.. contents:: Contents
   :local:
   :depth: 1

.. _dev-licence-audit-method:

How this audit was compiled
===========================

* **The shipped Maven dependencies** were listed by Maven, not by hand:
  ``mvn -o -B -pl cometgui-app -am dependency:list -DincludeScope=runtime``
  (the runtime class path of the application module, which is what
  ``scripts/package/build-app-image.sh`` stages for ``jpackage``), and checked
  against the JARs the last Linux package build staged
  (``_build/package/linux/input/``, 12 JARs). The test- and build-scope
  components come from the CycloneDX SBOM ``scripts/ci/sbom.sh`` generates
  (run at this commit: ``sbom.sh: PASSED``, 31 components) and from the
  plugin declarations in the POMs, each plugin's licence read from its own POM
  (walking ``<parent>``) in ``_build/m2repo``.
* **The managed tools** are every record of ``manifests/tools.json``; their
  licences were read from the upstream licence file at each release tag.
* **The Java runtime and JavaFX** were read from the pinned JDK
  (``tools/liberica-jdk-25.0.4.1+1``: ``LICENSE``, ``readme.txt``,
  ``legal/``) and from the runtime image ``jpackage`` made
  (``lib/runtime/legal/``).
* **WiX and jpackage's Windows bundler** were read from their own sources at
  the pinned versions (:ref:`dev-licence-audit-msi`).
* **Data files** were enumerated with ``git ls-files`` over the fixtures and
  every module's test resources, and every URL the scripts, tests and
  workflows fetch was enumerated with ``git grep``.
* Upstream files were downloaded once, on 2026-12-05, into a scratch
  directory (never committed), and are cited below with the first 16
  hexadecimal digits of their SHA-256.

Counts
------

.. list-table::
   :header-rows: 1
   :widths: 60 40

   * - Category
     - Count
   * - Shipped in every package: CometGUI's own JARs
     - 11 (``cometgui-app`` and its 10 module dependencies)
   * - Shipped: third-party Maven components (direct and transitive)
     - 1 (AtlantaFX 2.1.0)
   * - Shipped: the Java runtime with JavaFX (jlinked), jpackage's launcher
     - 1 runtime of 29 modules; its ``legal/`` folder carries 34 third-party
       notice files
   * - Shipped in the Windows MSI only: WiX parts
     - see :ref:`dev-licence-audit-msi` (expected from source, not observed)
   * - Downloaded by the user's Tool Manager, never bundled
     - 4 tools, 26 manifest records, 18 distinct downloads and 10 companions
   * - Build- and test-only Maven components (SBOM, test scope)
     - 18
   * - Build plugins and their declared dependencies
     - 16 plugins, 3 plugin dependencies, 1 fetched JAR (Monocle)
   * - Other build, test and CI tools (toolchain, Python, GitHub Actions)
     - the JDK, Maven, WiX, bash 3.2.57 and jpackage; 22 Python packages;
       2 GitHub Actions
   * - Debian packages fetched for the X11 and font stacks
     - 153 (14 + 139)
   * - Data files committed (third-party content)
     - 2 UniProt FASTA files with attribution, plus test resources derived
       from Comet's and Percolator's output (below)
   * - Data files fetched by tests or CI, never committed
     - 3 spectrum files (2 mzML, 1 RAW)
   * - UNKNOWN entries
     - 5 (listed in :ref:`dev-licence-audit-unknown`)

CometGUI itself
===============

* **Licence: GPL-3.0-only.** ``LICENSE`` at the repository root is the full,
  unmodified GNU General Public License version 3 (SHA-256
  ``3972dc9744f6499f...``), held to its text by ``scripts/verify-license.sh``
  (the ``license`` gate). Every source file's header ends
  ``SPDX-License-Identifier: GPL-3.0-only``; the parent ``pom.xml`` declares
  GPL-3.0 in ``<licenses>`` and the SBOM records it for every reactor module.
* **Copyright holders** (``D-009``, decided by the owner 2026-11-27):

  ::

      Copyright (C) 2026 Michael Riffle and the University of Washington

* **Source:** ``https://github.com/mriffle/CometGUI.git`` (``D-008``); see
  :ref:`dev-licence-audit-source-offer`.

.. _dev-licence-audit-d009:

The ``D-009`` change, as ``D-009`` requires this audit to record
-----------------------------------------------------------------

Phase 16 unit 14a (commits ``26687ec6``, ``5b3afac8``, ``5500fa8e``,
``39ac3081``; accepted 2026-12-05) replaced the provisional line
``Copyright (C) 2026 The CometGUI authors.`` with ``D-009``'s line, one line
for one line, in **2,041 files**:

* **1,970 Java source headers** -- 1,958 module sources and tests (7 of them
  derived from CasanovoGUI), 8 CI probes under ``scripts/ci/`` and 4 files of
  the Limelight upload spike;
* **65 script headers** (41 shell, 24 Python), the Linux launcher
  ``packaging/linux/CometGUI.sh`` among them;
* **3 checks and templates** that hold the header:
  ``config/license/java-header.txt``, ``config/license/java-header-derived.txt``
  (line 3 only) and ``ViewModelIndependenceTest``'s constant -- each changed
  to the new wording, none loosened to accept either;
* **4 other places**: ``packaging/jpackage/common.args`` (``--vendor`` and
  ``--copyright``, which the installers' metadata carry), ``docs/conf.py``'s
  ``copyright``, ``CONTRIBUTING.rst`` and ``docs/developer/architecture.rst``.

The 7 CasanovoGUI-derived files keep their own notice ("Copyright (C) the
CasanovoGUI authors.") byte for byte; only their CometGUI line changed. The
product has no About text, so there was none to change. Historical records
(``DECISIONS.rst``, ``STATUS.rst`` and seven handoffs) keep the old line as
the record. Checked again for this audit: ``git grep -l`` of the new line
matches 2,041 files, 1,970 of them Java and 65 shell or Python.

**The documentation's author** (2026-12-05, unit 14b, by tier 1's ruling
``p16b-owner-1205``): ``docs/conf.py``'s ``author`` changed from "The
CometGUI project" to "Michael Riffle and the University of Washington",
matching its ``copyright`` and ``D-009``. Nothing in ``scripts/``, ``docs/``,
``.readthedocs.yaml`` or ``packaging/`` reads or checks that value. Three
throwaway Sphinx configurations written only to put other documents through
the strict build -- by ``scripts/ci/docs-build.sh``, by
``scripts/feasibility/check-docs.sh`` and by ``ProvenanceReportWriterTest`` --
carry their own ``author`` lines ("The CometGUI project", "CometGUI"); they
are never published and were left as they are.

**Found and not changed** (each is the owner's or tier 1's to decide):

* The 4 Limelight upload spike files
  (``scripts/spikes/limelight_upload_spike/{FakeLimelight,InJvmClient,StdinKeyLauncher,WireSchema}.java``)
  say "GPL-3.0-or-later" while the project is GPL-3.0-only (``D-001``,
  ``D-008``). They are a throwaway spike, not shipped.
* 8 Java files carry no header at all: the 4 files of
  ``scripts/feasibility/gui-spike/``,
  ``scripts/feasibility/jpackage-spike/ToolchainProbe.java``,
  ``scripts/feasibility/noxml-sweep/PoutXsdValidate.java`` and
  ``scripts/spikes/pdv_mztab_spike/{PdvObserver,PerPsmMgf}.java``. Also
  feasibility and spike code, not shipped.

What the packages carry
=======================

Every platform's package is the same application: ``jpackage`` over the
staged JARs and a jlinked Java runtime (``scripts/package/build-app-image.sh``;
the Linux ``tar.gz`` of an app-image, the Windows ``.msi``, the macOS
``.dmg``).

.. list-table::
   :header-rows: 1
   :widths: 22 14 22 42

   * - Component
     - Version
     - Licence (SPDX)
     - Source; where the licence was read
   * - CometGUI's JARs: ``cometgui-app``, ``-domain``, ``-install``,
       ``-params-comet``, ``-params-percolator``, ``-process``,
       ``-provenance``, ``-results``, ``-tools``, ``-ui``, ``-workflow``
     - 1.0.0
     - GPL-3.0-only
     - This repository; ``LICENSE``, the file headers, ``pom.xml``
   * - AtlantaFX (``io.github.mkpaz:atlantafx-base``), the interface's theme
     - 2.1.0
     - MIT
     - ``https://github.com/mkpaz/atlantafx``; ``<licenses>`` of
       ``atlantafx-parent-2.1.0.pom`` ("MIT License"), and the upstream
       ``LICENSE`` at tag ``v2.1.0`` (``dfb665c0ad491267``): "Copyright (c)
       [2022] [mkpaz]". The JAR itself carries no licence file.
   * - BellSoft Liberica JDK, Full edition (the jlinked runtime: ``java.se``,
       ``javafx.controls`` and five ``jdk.*`` modules, 29 in all), with
       JavaFX
     - 25.0.4.1+1
     - GPL-2.0-only WITH Classpath-exception-2.0
     - ``https://github.com/bell-sw/Liberica/releases``; the JDK's
       ``legal/java.base/LICENSE`` (GPL version 2 text with the Classpath
       exception, ``4b9abebc4338048a``), ``ASSEMBLY_EXCEPTION`` and
       ``ADDITIONAL_LICENSE_INFO``; each ``legal/javafx.*`` directory links
       to the same three files. ``readme.txt``: "BellSoft Liberica is a build
       of OpenJDK".
   * - The runtime's third-party parts (zlib-style notices, FreeType,
       HarfBuzz, libpng, ICU, CLDR, Xerces, Xalan, Mesa, PipeWire, JavaFX's
       libjpeg and others)
     - as the JDK
     - each its own
     - The 34 notice files in the runtime's ``legal/`` folder, which jlink
       copies into every runtime image: ``aes``, ``bcel``, ``c-libutl``,
       ``cldr``, ``colorimaging``, ``dom``, ``freetype``, ``gcc``,
       ``giflib``, ``harfbuzz``, ``icu``, ``jcup``, ``jpeg``, ``jpeg_fx``,
       ``lcms``, ``libpng``, ``mesa3d``, ``pipewire``, ``public_suffix``,
       ``santuario``, ``schema10part1``, ``schema10part2``, ``siphash``,
       ``thaidict``, ``unicode``, ``xalan``, ``xerces``, ``xhtml10``,
       ``xhtml10schema``, ``xhtml11``, ``xhtml11schema``, ``xmlspec``,
       ``xmlxsd``, ``xwd`` (``.md`` each)
   * - jpackage's native launcher (``lib/CometGUI``, ``libapplauncher``) and
       default icon (``CometGUI.png`` on Linux; no ``--icon`` is passed on any
       platform)
     - JDK 25.0.4.1
     - GPL-2.0-only WITH Classpath-exception-2.0
     - Resources of the JDK's ``jdk.jpackage`` module
       (``jpackageapplauncher``, ``libjpackageapplauncheraux.so``,
       ``JavaApp.png``), under the JDK's licence above
   * - The Linux launcher script ``bin/CometGUI``
     - 1.0.0
     - GPL-3.0-only
     - ``packaging/linux/CometGUI.sh`` in this repository
   * - **Windows only**: WiX parts compiled into the MSI
     - WiX 3.14.1.8722
     - MS-RL
     - See :ref:`dev-licence-audit-msi`

**Third-party content inside CometGUI's own JARs.**

* ``cometgui-params-comet`` carries Comet's own ``comet -q`` output for the
  two offered versions
  (``org/cometgui/params/comet/parser/defaults/{2026.02.2,2026.03.0}/comet-q.params``,
  copied unmodified, :doc:`comet_parameter_schema`), and
  ``comet-parameters.json`` starts each parameter's ``inlineComment`` from
  that output's comment, verbatim for 87 parameters. That text is written by
  Comet's authors; Comet is Apache-2.0 (:ref:`dev-licence-audit-managed`).
  CometGUI's help text was written for the project from Comet's documentation
  and source (:doc:`comet_parameter_schema`, *Where the words come from*).
  The modification presets cite Unimod for masses, which are numbers, not
  copied text.
* Seven source files are derived from CasanovoGUI (GPL-3.0); see
  :ref:`dev-licence-audit-d001`.

.. _dev-licence-audit-notices:

What notices the packages carry, and how it is checked
------------------------------------------------------

**The finding, and the ruling.** Until Phase 16 unit 16f no package carried
CometGUI's own ``LICENSE``, AtlantaFX's MIT notice (its JAR has none) or an
Apache-2.0 notice for Comet's ``-q`` text: measured on the Linux package
built 2026-12-03, the only licence or notice files in it were the runtime's
``lib/runtime/legal/``. GPL-3.0 section 4 asks that recipients be given "a
copy of this License along with the Program", and the MIT licence that its
notice "be included in all copies or substantial portions". Tier 1 ruled on
2026-12-05 (``p16b-owner-1205b``, item 3) that this is compliance, not a
choice: every package carries ``LICENSE`` and a third-party notices file, and
a release check fails when a package lacks them.

**What every package now carries.** Two files, beside the JARs in the
application's own folder:

* ``LICENSE``: the repository's, byte for byte -- the full GPL-3.0 text that
  ``scripts/verify-license.sh`` holds to its pinned SHA-256
  (``3972dc9744f6499f...``).
* ``THIRD-PARTY-NOTICES.txt``: committed as
  ``packaging/THIRD-PARTY-NOTICES.txt``, beside the jpackage configuration it
  is packaged with. One entry per component of *What the packages carry*
  above, each with what it is, where it is in the package, its licence (SPDX)
  and the notice or text that licence requires:

  .. list-table::
     :header-rows: 1
     :widths: 22 30 48

     * - Entry
       - Licence
       - The text it carries, and where that text was read
     * - ``CometGUI`` (its eleven JARs and, on Linux, the launcher script
         ``bin/CometGUI``)
       - GPL-3.0-only
       - ``D-009``'s copyright line; the ``LICENSE`` beside it; the seven
         CasanovoGUI-derived files' notice ("Copyright (C) the CasanovoGUI
         authors."), as the derived header states it
         (``config/license/java-header-derived.txt``).
     * - ``AtlantaFX 2.1.0``
       - MIT
       - AtlantaFX's ``LICENSE`` at tag ``v2.1.0``, the whole file, quoted
         byte for byte between marker lines: its SHA-256 is the audit's
         ``dfb665c0ad491267...`` above.
     * - ``Java runtime`` (Liberica 25.0.4.1+1 with JavaFX)
       - GPL-2.0-only WITH Classpath-exception-2.0
       - A pointer, not a copy: the runtime's own ``legal/`` folder carries
         its licence (``legal/java.base/LICENSE``, ``ASSEMBLY_EXCEPTION``,
         ``ADDITIONAL_LICENSE_INFO``) and every third-party notice of its
         parts, and jlink copies it into every runtime image. Its path in
         each package is given (table below).
     * - ``jpackage launcher`` (the native launcher and the default icon)
       - GPL-2.0-only WITH Classpath-exception-2.0
       - The runtime's ``legal/java.base/LICENSE``, as the entry above.
     * - ``Comet parameter text`` (the two ``comet-q.params`` and the
         comments ``comet-parameters.json`` starts from)
       - Apache-2.0
       - Comet's ``LICENSE`` at ``v2026.02.2`` and ``v2026.03.0``
         (byte-identical, ``a7bb1f78b5882641...``), its first 183 lines --
         "Copyright 2012-2026 Jimmy Eng", the grant, and the Apache License
         2.0 through "END OF TERMS AND CONDITIONS" -- quoted exactly but for
         line endings (the upstream file is CRLF; written as LF). SHA-256 of
         the quoted lines: ``912d1ac549cce955...``. Comet publishes no
         ``NOTICE`` file (*Managed tools*, below); the rest of its
         ``LICENSE`` names the third-party parts of Comet's programs and
         Thermo's terms, none of which is in a package.

  It also says, in one sentence, that the programs the Tool Manager
  downloads are not part of the package (*Managed tools*, below).

**Where the files are, per platform.** ``scripts/package/build-app-image.sh``
copies both into jpackage's ``--input`` directory with the JARs, and checks
the copies byte for byte; jpackage packages every file in ``--input`` ("All
files in the input directory will be packaged into the application image",
its ``--help``) into the application folder on every platform. That shared
input was chosen over ``--app-content`` because it needs no option of its
own and puts the files in the one folder the release job already inspects on
all three runners: ``release-no-test-bridge.sh`` has read the JARs there in
the Windows MSI and the macOS DMG on hosted runners (release run 4,
2026-12-02). ``--app-content`` puts its paths in a different place per
platform -- under ``lib/`` on Linux, at the root of the install folder on
Windows, and on macOS directly under ``Contents/``, beside ``Info.plist``.
The layouts are jpackage's own, read from the pinned JDK's ``jdk.jpackage``
module (``jdk.jpackage.internal.ApplicationLayoutUtils``, with ``javap``):
Windows ``app`` and ``runtime`` at the image's root; macOS ``Contents/app``,
``Contents/runtime/Contents/Home`` and the launcher in ``Contents/MacOS``;
Linux ``lib/app`` and ``lib/runtime``; the ``--app-content`` directory
``lib``, the root and ``Contents``.

.. list-table::
   :header-rows: 1
   :widths: 14 38 48

   * - Platform
     - ``LICENSE`` and ``THIRD-PARTY-NOTICES.txt``
     - The runtime's ``legal/`` folder
   * - Linux
     - ``CometGUI/lib/app/`` -- **measured** (unit 16f's build)
     - ``CometGUI/lib/runtime/legal/`` -- **measured**
   * - Windows
     - ``app\`` in the install folder -- from jpackage's Windows layout,
       where the MSI's JARs were read; the two files there **not yet
       observed**
     - ``runtime\legal\`` in the install folder -- from jpackage's layout
       (the runtime) and jlink's (``legal/``); **not yet observed**
   * - macOS
     - ``CometGUI.app/Contents/app/`` -- from jpackage's macOS layout, where
       the DMG's JARs were read; the two files there **not yet observed**
     - ``CometGUI.app/Contents/runtime/Contents/Home/legal/`` -- from
       jpackage's layout and jlink's; **not yet observed**

**How it is checked.** ``scripts/ci/release-notices.sh``, a release step on
every runner, straight after the no-test-bridge check, opens the **built
package** -- the Linux ``tar.gz`` read in place, the MSI unpacked by an
administrative install (``msiexec /a``, which installs nothing), the DMG
attached read-only -- once ``SHA256SUMS`` is verified, and fails, naming the
package and the file, when ``LICENSE`` is absent or not byte-identical to
the repository's (or the repository's is not the canonical text
``verify-license.sh`` pins); when the notices file is absent, empty, not
byte-identical to ``packaging/THIRD-PARTY-NOTICES.txt``, or lacks any
required entry -- its heading, its ``Licence:`` line, its landmarks (each
platform's ``legal/`` path among them) and, for AtlantaFX and Comet, the
quoted text whose SHA-256 must be the upstream one above; when the runtime's
``legal/java.base/LICENSE`` that the notices point to is absent; and when any
file of the package, or any entry of a JAR in its application folder, is a
spectrum file or names K562. ``scripts/ci/release_notices.py`` holds the list
of required entries, independently of the file it grades. Its
``--self-test`` (the ``notices`` control) builds small Linux, Windows- and
macOS-layout packages from the repository's two files and requires each
damage to be refused with its own words. **The Windows and macOS halves have
not run on a runner**: the exit-gate release run is the first that will show
them (:doc:`releasing`).

**No package carries the K562 spectra.** Measured on unit 16f's Linux
package: no file of its archive and no entry of its twelve JARs is a spectrum
file (``.mzML``, ``.mzXML``, ``.mgf``, ``.ms2``, ``.raw`` and kin) or names
K562; the packaging inputs are the staged JARs (the application's runtime
class path, whose resources come from ``src/main/resources``, not from test
resources or ``fixtures/``), the two notice files and the runtime. So the
notices carry no data terms. The release check above keeps it so on every
runner.

**What the notices do not cover, on purpose.**

* **The source offer** (:ref:`dev-licence-audit-source-offer`, item 4). The
  sentence naming the repository is not in the notices file: the repository
  URL lives in one place (the remote; ``D-008``, ``CLAUDE.md`` rule 5), and a
  build reads it from nowhere today, so a copy in the file would be a second
  place to keep. The release page carries it.
* **WiX's parts in the MSI.** The notices file describes the application
  image (the MSI's File table). The WiX custom-action DLLs and bitmaps that
  the MSI's Binary table is expected to hold are the owner's WiX question
  (:ref:`dev-licence-audit-msi`); if the owner keeps them (option A), their
  MS-RL notice is added then.
* **An installer licence page.** ``jpackage`` is given no ``--license-file``,
  so no installer shows a licence. It would be an option for the owner, not
  a requirement met by it: it changes the install flows the release job
  automates (on macOS a DMG that carries a licence agreement asks for it to
  be accepted before ``hdiutil attach`` attaches it, and the smoke test, the
  bridge check and this check attach it unattended; on Windows it adds WiX's
  licence dialog, :ref:`dev-licence-audit-msi`). The product also has no
  About text.

.. _dev-licence-audit-msi:

The Windows MSI and WiX (MS-RL)
===============================

What is known
-------------

* **WiX 3.14.1 is fetched** on the Windows runner by
  ``scripts/feasibility/install-toolchain.sh`` from
  ``https://github.com/wixtoolset/wix3/releases/download/wix3141rtm/wix314-binaries.zip``
  by SHA-256 ``6ac824e1642d6f72...``. Its licence, read from ``LICENSE.TXT``
  at tag ``wix3141rtm`` (``dfdf204878763521``): "Copyright (c) .NET
  Foundation and contributors. This software is released under the Microsoft
  Reciprocal License (MS-RL)". MS-RL section 3(A): "For any file you
  distribute that contains code from the software (in source code or binary
  format), you must provide recipients the source code to that file along
  with a copy of this license, which license will govern that file."
  Section 3(D): "If you distribute any portion of the software, you must
  retain all copyright, patent, trademark, and attribution notices that are
  present in the software."
* **The release run's log does not show the WiX commands.** Release run 15's
  Windows job log (job ``144826876996``) shows WiX installed and verified and
  one line from ``jpackage``: ``Detected [candle.exe] version
  [3.14.1.8722]``. ``build-app-image.sh`` keeps ``jpackage --verbose``'s
  output in the runner's ``logs/jpackage.log`` and does not print it, so no
  ``candle`` or ``light`` command line, and no ``-ext``, is in the log.
* **This host's JDK cannot show it either:** the Linux JDK's ``jdk.jpackage``
  module holds no Windows bundler and no ``.wxs`` template.
* **jpackage's own Windows sources** (``openjdk/jdk25u``, tag
  ``jdk-25.0.4.1-ga``, ``src/jdk.jpackage/windows/``) say what goes in:

  - ``WixPipeline.java`` (``fe65b488282924a1``) runs ``candle`` and ``light``
    with ``-ext WixUtilExtension`` always (lines 237 and 256).
  - ``WixUiFragmentBuilder.java`` (``4aecc63b135f09f7``) adds ``-ext
    WixUIExtension`` when the install-directory chooser, the shortcut prompt
    or a licence page is wanted (lines 96--105), and chooses WiX's
    ``WixUI_InstallDir`` dialog set when the chooser is (lines 160--171).
    ``packaging/jpackage/windows.args`` passes ``--win-dir-chooser``.
  - ``WixAppImageFragmentBuilder.java`` (``89069bbc2fa1016d``) always, with
    WiX 3.6 or later, adds a ``util:RemoveFolderEx`` element to clean the
    install directory on uninstall (lines 748 and 875).
  - ``main.wxs`` (``932c805a5b28bf73``) declares ``<Binary Id="JpCaDll"
    SourceFile="wixhelper.dll"/>`` (line 68): jpackage's own custom-action
    DLL, built from OpenJDK's ``libwixhelper``, whose source carries the
    JDK's GPL-2.0-with-Classpath-exception header -- not WiX code.

* **WiX's own sources** at ``wix3141rtm`` say what those references pull
  into the MSI:

  - ``RemoveFolderEx`` schedules the custom action ``WixRemoveFoldersEx``
    from ``<Binary Id="WixCA" SourceFile="...wixca.dll"/>``
    (``src/ext/UtilExtension/wixlib/UtilExtension_Platform.wxi``, lines 276
    and 321, ``31d0867cbbb3efde``): **WiX's compiled custom-action DLL.**
  - ``WixUI_InstallDir`` (``d106e533e72fa9a7``) uses ``WixUIValidatePath``,
    whose binary is ``<Binary Id="WixUIWixca" SourceFile="...uica.dll"/>``
    (``Common_Platform.wxi`` lines 14 and 18, ``71aba02e7c985b8e``): **a
    second compiled WiX DLL**; and ``WixUI_Common`` adds six Binary rows of
    WiX's bitmaps and icons (``WixUI_Bmp_Banner``, ``WixUI_Bmp_Dialog``,
    ``WixUI_Ico_Exclam``, ``WixUI_Ico_Info``, ``WixUI_Bmp_New``,
    ``WixUI_Bmp_Up``; ``Common.wxs`` lines 7--12), plus the dialog
    definitions and their English strings. Each of those files is headed
    "Licensed under the Microsoft Reciprocal License".
  - The dialog set includes the licence-agreement dialog, whose default text
    is WiX's placeholder ``License.rtf`` (Lorem ipsum); jpackage routes
    around that dialog when no ``--license-file`` is given. Whether the
    placeholder text is nevertheless linked into the MSI's tables is not
    known.

* **Expected, therefore, but not observed:** the MSI's Binary table holds
  ``JpCaDll`` (OpenJDK), ``WixCA`` and ``WixUIWixca`` (WiX, MS-RL) and the
  six WiX bitmaps and icons (MS-RL). By Windows Installer's design, Binary
  rows are used by the installer while it runs and are not installed as
  files; the File table should hold only the application image.
* **No MSI has been kept yet.** Every MSI built before Phase 16 unit 16e was
  discarded with its runner. Tier 1 ruled (``p16b-owner-1205``, item 1) that
  the release workflow keeps each runner's packages, ``SHA256SUMS`` and SBOM
  as run artefacts; since unit 16e ``release.yml`` does (the Windows runner's
  is ``cometgui-release-windows-latest``, :ref:`dev-releasing-artefacts`).
  The exit-gate release run is the first that can keep one.

What is not known, and what would settle it
-------------------------------------------

The MSI's actual Binary, File, Dialog and Control tables. A kept MSI
downloaded from the release run settles it, read by any of:

* **Linux or macOS:** ``msitools`` (GNOME): ``msiinfo tables
  CometGUI-1.0.0.msi`` lists the tables; ``msiinfo export CometGUI-1.0.0.msi
  Binary`` and ``... File`` list their rows; ``msiinfo streams`` and
  ``msiinfo extract`` take a Binary stream out to inspect it. Nothing is
  installed on this project's host, so it would run on the owner's machine
  or a runner.
* **Windows:** WiX 3's own ``dark.exe CometGUI-1.0.0.msi -x out`` decompiles
  the MSI and writes every Binary stream to ``out``; or Orca from the
  Windows SDK; or a PowerShell step on the release runner through the
  ``WindowsInstaller.Installer`` COM object (``OpenDatabase``, then the view
  ``SELECT Name FROM Binary``), which needs nothing installed.
* **Where the listing will appear:** since Phase 16 unit 16e the release
  job's step ``scripts/ci/release-msi-tables.sh`` (with
  ``release-msi-tables.ps1``) does exactly that on the Windows runner, after
  the MSI is built, checksummed, smoke-tested and checked for a test bridge,
  and after ``SHA256SUMS`` is verified once more: it prints the MSI's Binary table names
  and its File table (``File``, ``FileName``, ``FileSize``) in **the
  exit-gate release run's Windows log**, under the step *List the MSI's
  Binary and File tables*. It grades nothing about what the tables hold;
  until that run is read, what they hold is what this section expects, not
  what has been observed. The Dialog and Control tables are not listed; the
  kept MSI (above) answers those with any of the tools here.

Options for the owner -- facts, not a recommendation
----------------------------------------------------

Whether MS-RL parts inside the MSI are acceptable beside GPL-3.0 is the
owner's judgement. MS-RL attaches to the WiX files distributed ("For any
file you distribute that contains code from the software"); it does not
claim CometGUI's own files ("You may license other files that are entirely
your own work and do not contain code from the software under any terms you
choose"). Whether the MSI as a whole counts as such a file is a legal
reading this audit does not make. The ways open:

A. **Ship the MSI as jpackage builds it** and meet MS-RL for the WiX parts:
   name them, give the MS-RL text and point at WiX's source at
   ``wix3141rtm`` beside the MSI on the release page.
B. **Drop** ``--win-dir-chooser``: by jpackage's source this removes
   ``WixUIExtension`` (the second DLL, the bitmaps and the dialogs) but not
   ``WixCA``, which ``RemoveFolderEx`` brings in always.
C. **Ship a Windows zip of the app-image instead of an MSI**: no WiX at all,
   and no installer (no Start-menu entry, no uninstall entry).
D. **Seek advice** (the University's technology-transfer or legal office)
   before the first public Windows release.

A later WiX (4 or 5) was not considered here; its licence was not read.

.. _dev-licence-audit-managed:

Managed tools -- downloaded by the user's Tool Manager, never bundled
=====================================================================

None of these is in any CometGUI package (``D-008``). When a user installs a
tool, CometGUI's Tool Manager downloads it **from the upstream project's own
release**, by the pinned URL and SHA-256 in ``manifests/tools.json``, onto the
user's computer. CometGUI runs each as a separate program; none is linked
into CometGUI.

.. list-table::
   :header-rows: 1
   :widths: 16 18 22 14 30

   * - Tool
     - Versions offered (platforms)
     - Source
     - Licence (SPDX)
     - Where read; attribution
   * - Comet
     - 2026.02.2 and 2026.03.0 (Linux x86-64 and aarch64, macOS aarch64,
       Windows x86-64)
     - ``https://github.com/UWPR/Comet/releases`` (tags ``v2026.02.2``,
       ``v2026.03.0``)
     - Apache-2.0, with MIT parts
     - Upstream ``LICENSE`` at both tags, byte-identical
       (``a7bb1f78b5882641``): "Copyright 2012-2026 Jimmy Eng ... licensed
       under the Apache License, Version 2.0, except where otherwise noted";
       third-party parts MSToolkit (Apache 2.0), twiddle.c ("permission to
       use; maintain copyright notice"), AScorePro and BS::thread_pool (MIT,
       "Copyright (c) 2022 Gygi Lab and the code authors"). No ``NOTICE``.
   * - Comet's Windows companions: ``CometWrapper.dll``,
       ``ThermoFisher.CommonCore.Data.dll``,
       ``ThermoFisher.CommonCore.RawFileReader.dll``
     - with each Comet version (Windows only)
     - The same Comet releases' assets
     - ``CometWrapper.dll``: Comet's (above). The two Thermo DLLs:
       **proprietary** (Thermo's RawFileReader licence)
     - Comet's ``LICENSE``, section "SOFTWARE LICENSE AGREEMENT ("License")
       FOR RawFileReader", Thermo Finnigan LLC; see below.
   * - Percolator
     - 3.07.1 (Linux x86-64, macOS x86-64, Windows x86-64), 3.06.5 (same
       three), 3.09 (macOS aarch64, Windows x86-64)
     - ``https://github.com/percolator/percolator/releases`` (tags
       ``rel-3-07-01``, ``rel-3-06-05``, ``rel-3-09``)
     - Apache-2.0, with MIT and BSD parts
     - Upstream ``license.txt`` at ``rel-3-07-01`` (``47af14373dcd0469``):
       Percolator, qvality, sqt2pin, mzidentml2pin under Apache 2.0,
       "Copyright 2006-2012 Lukas Käll"; the source bundle also holds Fido
       (MIT), libSVM (BSD-style, Chih-Chung Chang and Chih-Jen Lin) and
       MSToolkit (BSD). ``license.txt`` at ``rel-3-06-05`` and ``rel-3-09``
       is byte-identical.
   * - Percolator's two XML schemas (``percolator_in.xsd``,
       ``percolator_out.xsd``), a companion
     - from the 3.06.5 and 3.07.1 ``.deb`` / ``.pkg``
     - The same Percolator releases
     - Apache-2.0
     - As Percolator.
   * - PDV
     - 2.7.0 (every platform; one ZIP)
     - ``https://github.com/wenbostar/PDV/releases`` (tag ``v2.7.0``)
     - **GPL-3.0 by owner direction** (upstream contradictory)
     - Upstream ``LICENSE`` at ``v2.7.0`` is the GPL version 3 text
       (``8ceb4b9ee5adedde``); its ``pom.xml`` declares Apache-2.0
       (:doc:`/citations`). ``D-008``: treated as GPL-3.0; the upstream
       question is open. PDV's ZIP carries 183 library JARs under their own
       licences, which CometGUI neither redistributes nor audits
       (:doc:`/citations`).
   * - Limelight converter (``cometPercolator2LimelightXML.jar``)
     - 2.8.1 (every platform; one JAR)
     - ``https://github.com/yeastrc/limelight-import-comet-percolator/releases``
       (tag ``v2.8.1``)
     - Apache-2.0
     - Upstream ``LICENSE`` at ``v2.8.1`` (``1eb85fc97224598d``), the
       Apache License 2.0 text.

PDV and the converter are run by CometGUI's bundled Java runtime; that is
running them, not distributing them.

**The Thermo RawFileReader terms, as they bear on CometGUI.** Comet's
``LICENSE`` reproduces Thermo's agreement for the two Thermo DLLs. Its section
4.3 forbids "distributing this Software with any software that is subject to
the General Public License (GPL) or similar license in a manner that would
create a combined work", and section 3 sets conditions on whoever
distributes it (an indemnity, a notice in an "About" box, an end-user
agreement against redistribution). The facts: CometGUI does not distribute
the DLLs -- no package contains them; the user's Tool Manager downloads them
from Comet's own release, beside ``comet.exe`` -- and CometGUI never loads
them: Comet does, in its own process. Whether that keeps CometGUI outside
Thermo's terms is the owner's reading. The CI's Windows RAW test downloads
them the same way, through the product. ThermoRawFileParser, which ships the
same reader, never enters the project (``phases/PHASE-16-release.rst``).

Build-, test- and CI-only components -- not shipped
===================================================

None of these is in any package or downloaded by the product.

Maven components of test scope (from the SBOM)
----------------------------------------------

Licences as each component's POM declares them, recorded by CycloneDX in
``_build/sbom/cometgui-sbom.json``.

.. list-table::
   :header-rows: 1
   :widths: 46 14 40

   * - Component
     - Version
     - Licence (as declared)
   * - ``org.junit.jupiter``: ``junit-jupiter``, ``-api``, ``-engine``,
       ``-params``; ``org.junit.platform``: ``junit-platform-commons``,
       ``-engine``
     - 5.14.4 / 1.14.4
     - EPL-2.0
   * - ``org.opentest4j:opentest4j``
     - 1.3.0
     - Apache-2.0
   * - ``org.apiguardian:apiguardian-api``
     - 1.1.2
     - Apache-2.0
   * - ``com.tngtech.archunit``: ``archunit``
     - 1.5.0
     - Apache-2.0; BSD-4-Clause (both declared)
   * - ``com.tngtech.archunit``: ``archunit-junit5``, ``-api``, ``-engine``,
       ``-engine-api``
     - 1.5.0
     - Apache-2.0
   * - ``org.testfx``: ``testfx-core``, ``testfx-junit5``
     - 4.0.18
     - EUPL-1.1 ("European Union Public Licence, Version 1.1")
   * - ``org.hamcrest:hamcrest``
     - 2.1
     - BSD-3-Clause
   * - ``org.osgi:org.osgi.core``
     - 6.0.0
     - Apache-2.0
   * - ``org.slf4j:slf4j-api``
     - 2.0.18
     - MIT

Build plugins and their declared dependencies
---------------------------------------------

Versions from the parent ``pom.xml``; licences from each artefact's own POM in
``_build/m2repo``, walking ``<parent>``.

.. list-table::
   :header-rows: 1
   :widths: 50 14 36

   * - Plugin or plugin dependency
     - Version
     - Licence (as declared)
   * - ``maven-clean-plugin``, ``maven-compiler-plugin``,
       ``maven-dependency-plugin``, ``maven-deploy-plugin``,
       ``maven-enforcer-plugin``, ``maven-install-plugin``,
       ``maven-jar-plugin``, ``maven-resources-plugin``,
       ``maven-surefire-plugin``, ``maven-checkstyle-plugin``
     - 3.5.0, 3.15.0, 3.11.0, 3.1.4, 3.6.3, 3.1.4, 3.5.1, 3.5.0, 3.5.6,
       3.6.0
     - Apache-2.0 (the Apache parent POM)
   * - ``maven-failsafe-plugin``
     - 3.5.6
     - **UNKNOWN**: declared in ``pluginManagement`` but never resolved; its
       POM is not in ``_build/m2repo``, so its licence was not read.
   * - ``spotless-maven-plugin`` and ``google-java-format`` (which Spotless
       fetches)
     - 3.10.1, 1.36.1
     - Apache-2.0
   * - ``spotbugs-maven-plugin``; ``com.github.spotbugs:spotbugs``
     - 4.10.4.0; 4.10.4
     - Apache-2.0; LGPL-2.1
   * - ``com.puppycrawl.tools:checkstyle``
     - 14.0.0
     - LGPL-2.1-or-later
   * - ``jacoco-maven-plugin``
     - 0.8.15
     - EPL-2.0
   * - ``pitest-maven``, ``pitest``, ``pitest-entry``;
       ``pitest-junit5-plugin``
     - 1.30.0; 1.2.3
     - Apache-2.0
   * - ``cyclonedx-maven-plugin``
     - 2.9.3
     - Apache-2.0
   * - ``org.testfx:openjfx-monocle`` (fetched JAR for headless GUI tests)
     - 21.0.2
     - GPL-2.0-only WITH Classpath-exception-2.0

The toolchain, Python and CI
----------------------------

.. list-table::
   :header-rows: 1
   :widths: 28 16 22 34

   * - Tool
     - Version
     - Licence
     - Source; where read
   * - BellSoft Liberica JDK Full (build and ``jpackage``; its runtime is
       shipped, above)
     - 25.0.4.1+1
     - GPL-2.0-only WITH Classpath-exception-2.0
     - ``install-toolchain.sh``, by SHA-256; the JDK's ``LICENSE`` and
       ``legal/``
   * - Apache Maven
     - 3.9.16
     - Apache-2.0
     - ``archive.apache.org``, by SHA-256; ``tools/apache-maven-3.9.16/LICENSE``
       and ``NOTICE``
   * - WiX Toolset (Windows runner only)
     - 3.14.1.8722
     - MS-RL
     - ``LICENSE.TXT`` at ``wix3141rtm``; see :ref:`dev-licence-audit-msi`
   * - GNU bash (``tools/bash-3.2.57``, to check scripts against macOS's
       bash 3.2)
     - 3.2.57
     - GPL-2.0-or-later
     - Built from GNU's tarball by SHA-256 (Phase 16 unit 7d); the licence
       read from that tarball's ``COPYING`` (GPL version 2) and ``shell.c``'s
       header ("either version 2, or (at your option) any later version").
   * - jpackage
     - JDK 25.0.4.1
     - as the JDK
     - Part of the JDK
   * - Sphinx and the documentation's Python packages
       (``docs/requirements.txt`` = ``requirements-dev.txt``): alabaster
       1.0.0, babel 2.18.0, certifi 2026.7.22, charset-normalizer 3.5.1,
       docutils 0.22.4, idna 3.19, imagesize 2.0.1, Jinja2 3.1.6, MarkupSafe
       3.0.3, packaging 26.3, Pygments 2.21.0, requests 2.34.2,
       roman-numerals 4.1.0, snowballstemmer 3.1.1, Sphinx 9.0.4, the six
       ``sphinxcontrib-*`` packages, urllib3 2.7.0
     - as listed
     - BSD-2/BSD-3 (most), MIT (charset-normalizer, imagesize, urllib3),
       MPL-2.0 (certifi), Apache-2.0 (requests), Apache-2.0 OR BSD-2-Clause
       (packaging), 0BSD OR CC0-1.0 (roman-numerals); docutils declares
       public domain, BSD and GPL for its parts
     - Each package's installed metadata in ``.venv`` (``License-Expression``,
       ``License`` or classifiers). The published documentation carries
       Sphinx's and alabaster's static files.
   * - GitHub Actions ``actions/checkout`` and ``actions/upload-artifact``
     - commits ``fbc6f399...``, ``043fb46d...``
     - MIT
     - ``LICENSE`` at each pinned commit (``3e855ffa704114a5``)
   * - The pull-request job's container: Debian 12 image by digest, plus 93
       packages from ``snapshot.debian.org`` (``scripts/ci/debian-12-container.tsv``)
     - as pinned
     - **UNKNOWN** per package
     - Debian main; each package's licence is in its own
       ``/usr/share/doc/<package>/copyright`` inside the container. Not read:
       the container's packages are not unpacked on this host.
   * - OSV (``api.osv.dev``), the dependency scan's vulnerability database
     - service
     - --
     - A public service queried, not a component.

The Debian packages of the X11 and font stacks
----------------------------------------------

``scripts/fetch-x11stack.sh`` and ``scripts/fetch-fontstack.sh`` fetch these
from Debian 12 "bookworm" main, each by SHA-256, and extract them without root
into ``tools/x11-bookworm-20260829`` and ``tools/fontstack-bookworm-20260829``
for the headed and font-rendering GUI tests. Licences below are the ``License:``
fields of each package's own ``usr/share/doc/<package>/copyright``, read by
program; a "free text" entry is a copyright file without the machine-readable
format, whose licence is in its prose.

.. csv-table:: The Debian 12 packages the X11 and font stacks fetch (test-only, never shipped)
   :header: "Stack", "Package", "Version", "Licences its copyright file declares"
   :widths: 14, 26, 22, 38

   "fonts", "``fontconfig-config``", "2.14.1-4", "free text, not machine-readable (read the file)"
   "fonts", "``fonts-dejavu-core``", "2.37-6", "GPL-2+; bitstream-vera"
   "fonts", "``libdatrie1``", "0.2.13-2+b1", "GPL-2+; LGPL-2.1+"
   "fonts", "``libfontconfig1``", "2.14.1-4", "free text, not machine-readable (read the file)"
   "fonts", "``libfreetype6``", "2.12.1+dfsg-5+deb12u4", "BSD-3-Clause; BSL-1.0; FSFAP; FTL; FTL and MIT; GPL-2+; GPL-3+; MIT; OpenGroup-BSD-like; Public-Domain; Zlib"
   "fonts", "``libfribidi0``", "1.0.8-2.1", "LGPL-2.1+"
   "fonts", "``libglib2.0-0``", "2.74.6-2+deb12u9", "AFL-2.0; AFL-2.0 or LGPL-2.1+; Apache-2.0 with LLVM exception; BSD-3-clause-pcre; CC-BY-SA-3.0; CC0-1.0; Expat; FSFULLR; GPL-2+; GPL-2+ with Autoconf exception; Iconv-PD; Janik-permissive; Kuchling-PD; LGPL-2+; LGPL-2+ and LGPL-2.1+ and FSFULLR and CC0-1.0 and Janik-permissive and Iconv-PD and Mingw-PD and Old-GLib-Tests-permissive; LGPL-2.1+; LGPL-2.1+ and BSD-3-clause-pcre; LGPL-2.1+ and Expat; LGPL-2.1+ and Kuchling-PD and Plumb-PD; LGPL-3+; Mingw-PD; Old-GLib-Tests-permissive; Plumb-PD; Unicode-DFS-2016; bzip2-1.0.6"
   "fonts", "``libgraphite2-3``", "1.3.14-1+deb12u1", "Artistic; Artistic or GPL-1+; GPL-1+; GPL-2+; LGPL-2.1+; LGPL-2.1+ or GPL-2+ or MPL-1.1; LGPL-2.1+ or MPL-1.1 or GPL-2+; MPL-1.1; custom-sil-open-font-license; public-domain"
   "fonts", "``libharfbuzz0b``", "6.0.0+dfsg-3", "Apache-2.0; CC0-1.0; Expat; FSFAP; FSFUL; FSFULLR; GPL-2+ with AutoConf exception; GPL-2+ with Font exception; GPL-2+ with LibTool exception; GPL-3+; GPL-3+ with AutoConf exception; ISC; LGPL-2.1+; MIT; Monotype; OFL-1.1; UFL-1.0; Unicode"
   "fonts", "``libpango-1.0-0``", "1.50.12+ds-1", "Apache-2; Apache-2 and Bitstream-Vera and OFL-1.1; Bitstream-Vera; CC0-1.0; Chromium-BSD-style; Example; GPL-2+; ICU; LGPL-2+; LGPL-2+ and ICU; LGPL-2+ and LGPL-2.1+; LGPL-2+ and TCL; LGPL-2.1+; OFL-1.1; TCL; Unicode"
   "fonts", "``libpangoft2-1.0-0``", "1.50.12+ds-1", "Apache-2; Apache-2 and Bitstream-Vera and OFL-1.1; Bitstream-Vera; CC0-1.0; Chromium-BSD-style; Example; GPL-2+; ICU; LGPL-2+; LGPL-2+ and ICU; LGPL-2+ and LGPL-2.1+; LGPL-2+ and TCL; LGPL-2.1+; OFL-1.1; TCL; Unicode"
   "fonts", "``libpng16-16``", "1.6.39-2+deb12u5", "Apache-2.0; BSD-3-clause; BSD-like-with-advertising-clause; GPL-2+; GPL-2+ or BSD-like-with-advertising-clause; expat; libpng; libpng OR Apache-2.0 OR BSD-3-clause"
   "fonts", "``libthai-data``", "0.1.29-1", "GPL-2+; LGPL-2.1+"
   "fonts", "``libthai0``", "0.1.29-1", "GPL-2+; LGPL-2.1+"
   "x11", "``adwaita-icon-theme``", "43-1", "CC-BY-3.0-US; CC-BY-SA-2.0-IT; CC-BY-SA-3.0 or LGPL-3; CC-BY-SA-3.0-US; CC-BY-SA-3.0-US or LGPL-3; CC-BY-SA-3.0-Unported; CC-BY-SA-4.0; GFDL-1.2+; GFDL-1.2+ or CC-BY-SA-3.0-Unported or CC-BY-SA-2.0-IT, and CC-BY-3.0-US; GPL-unspecified"
   "x11", "``at-spi2-common``", "2.46.0-5", "AFL-2.1; AFL-2.1 or GPL-2+; GPL-2; GPL-2+; LGPL-2+; LGPL-2.1+; public-domain"
   "x11", "``dbus-daemon``", "1.14.10-1~deb12u1", "AFL-2.1; BSD-3-clause; BSD-3-clause and BSD-3-clause-generic; BSD-3-clause-generic; Expat; FSF-unlimited-permission; GPL-2+; GPL-2+ or AFL-2.1, and Expat and Tcl-BSDish; GPL-2+ with Autoconf exception; LGPL-2.1+; Tcl-BSDish; autoconf-archive-permissive; g10-permissive"
   "x11", "``dbus-session-bus-common``", "1.14.10-1~deb12u1", "AFL-2.1; BSD-3-clause; BSD-3-clause and BSD-3-clause-generic; BSD-3-clause-generic; Expat; FSF-unlimited-permission; GPL-2+; GPL-2+ or AFL-2.1, and Expat and Tcl-BSDish; GPL-2+ with Autoconf exception; LGPL-2.1+; Tcl-BSDish; autoconf-archive-permissive; g10-permissive"
   "x11", "``dbus-user-session``", "1.14.10-1~deb12u1", "AFL-2.1; BSD-3-clause; BSD-3-clause and BSD-3-clause-generic; BSD-3-clause-generic; Expat; FSF-unlimited-permission; GPL-2+; GPL-2+ or AFL-2.1, and Expat and Tcl-BSDish; GPL-2+ with Autoconf exception; LGPL-2.1+; Tcl-BSDish; autoconf-archive-permissive; g10-permissive"
   "x11", "``dconf-gsettings-backend``", "0.40.0-4", "GPL-3; LGPL-2+"
   "x11", "``dconf-service``", "0.40.0-4", "GPL-3; LGPL-2+"
   "x11", "``fontconfig-config``", "2.14.1-4", "free text, not machine-readable (read the file)"
   "x11", "``fonts-dejavu-core``", "2.37-6", "GPL-2+; bitstream-vera"
   "x11", "``gtk-update-icon-cache``", "3.24.38-2~deb12u3", "Apache-2.0; CC-BY-SA-4.0; Expat; GPL-3+; LGPL-2+; LGPL-2+ and LGPL-2.1+ and Expat; LGPL-2+ and ZPL-2.1; LGPL-2+ or SWL; LGPL-2.1+; SWL; X11R5-permissive; ZPL-2.1; check-gdk-cairo-permissive; other; unencumbered"
   "x11", "``hicolor-icon-theme``", "0.17-2", "GPL-2+"
   "x11", "``libatk-bridge2.0-0``", "2.46.0-5", "AFL-2.1; AFL-2.1 or GPL-2+; GPL-2; GPL-2+; LGPL-2+; LGPL-2.1+; public-domain"
   "x11", "``libatk1.0-0``", "2.46.0-5", "AFL-2.1; AFL-2.1 or GPL-2+; GPL-2; GPL-2+; LGPL-2+; LGPL-2.1+; public-domain"
   "x11", "``libatspi2.0-0``", "2.46.0-5", "AFL-2.1; AFL-2.1 or GPL-2+; GPL-2; GPL-2+; LGPL-2+; LGPL-2.1+; public-domain"
   "x11", "``libavahi-client3``", "0.8-10+deb12u1", "free text, not machine-readable (read the file)"
   "x11", "``libavahi-common-data``", "0.8-10+deb12u1", "free text, not machine-readable (read the file)"
   "x11", "``libavahi-common3``", "0.8-10+deb12u1", "free text, not machine-readable (read the file)"
   "x11", "``libbsd0``", "0.11.7-2", "BSD-2-clause; BSD-2-clause-NetBSD; BSD-2-clause-author; BSD-2-clause-verbatim; BSD-3-clause; BSD-3-clause-John-Birrell; BSD-3-clause-Regents; BSD-3-clause-Regents and BSD-2-clause-NetBSD; BSD-3-clause-author; BSD-4-clause-Niels-Provos; Beerware; Expat; ISC; ISC-Original; libutil-David-Nugent; public-domain"
   "x11", "``libcairo-gobject2``", "1.16.0-7", "free text, not machine-readable (read the file)"
   "x11", "``libcairo2``", "1.16.0-7", "free text, not machine-readable (read the file)"
   "x11", "``libcap2``", "2.66-4+deb12u3+b1", "BSD-3-clause; BSD-3-clause or GPL-2; BSD-3-clause or GPL-2+; GPL-2; GPL-2+"
   "x11", "``libcolord2``", "1.4.6-2.2", "CC0-1.0; CC0-1.0 and NPES; GFDL-NIV; GPL-2+; LGPL-2.1+; NPES"
   "x11", "``libcups2``", "2.4.2-3+deb12u9", "Apache-2.0; Apache-2.0-with-GPL2-LGPL2-Exception; Apache-2.0-with-GPL2-LGPL2-Exception or BSD-2-clause; BSD-2-Clause; FSFUL; Zlib"
   "x11", "``libdatrie1``", "0.2.13-2+b1", "GPL-2+; LGPL-2.1+"
   "x11", "``libdbus-1-3``", "1.14.10-1~deb12u1", "AFL-2.1; BSD-3-clause; BSD-3-clause and BSD-3-clause-generic; BSD-3-clause-generic; Expat; FSF-unlimited-permission; GPL-2+; GPL-2+ or AFL-2.1, and Expat and Tcl-BSDish; GPL-2+ with Autoconf exception; LGPL-2.1+; Tcl-BSDish; autoconf-archive-permissive; g10-permissive"
   "x11", "``libdconf1``", "0.40.0-4", "GPL-3; LGPL-2+"
   "x11", "``libdeflate0``", "1.14-1", "Expat"
   "x11", "``libdrm-amdgpu1``", "2.4.114-1+b1", "free text, not machine-readable (read the file)"
   "x11", "``libdrm-common``", "2.4.114-1", "free text, not machine-readable (read the file)"
   "x11", "``libdrm-intel1``", "2.4.114-1+b1", "free text, not machine-readable (read the file)"
   "x11", "``libdrm-nouveau2``", "2.4.114-1+b1", "free text, not machine-readable (read the file)"
   "x11", "``libdrm-radeon1``", "2.4.114-1+b1", "free text, not machine-readable (read the file)"
   "x11", "``libdrm2``", "2.4.114-1+b1", "free text, not machine-readable (read the file)"
   "x11", "``libedit2``", "3.1-20221030-2", "BSD-3-clause"
   "x11", "``libelf1``", "0.188-2.1", "BSD-2-clause; GFDL-NIV-1.3; GPL-3+; GPL-3+ with Bison exception; LGPL-2.1+; LGPL-3+ or GPL-2+"
   "x11", "``libepoxy0``", "1.5.10-1", "Expat"
   "x11", "``libfontconfig1``", "2.14.1-4", "free text, not machine-readable (read the file)"
   "x11", "``libfontenc1``", "1.1.4-1", "free text, not machine-readable (read the file)"
   "x11", "``libfreetype6``", "2.12.1+dfsg-5+deb12u4", "BSD-3-Clause; BSL-1.0; FSFAP; FTL; FTL and MIT; GPL-2+; GPL-3+; MIT; OpenGroup-BSD-like; Public-Domain; Zlib"
   "x11", "``libfribidi0``", "1.0.8-2.1", "LGPL-2.1+"
   "x11", "``libgdk-pixbuf-2.0-0``", "2.42.10+dfsg-1+deb12u4", "CC0-1.0; GPL-2+; LGPL-2+; LGPL-2+ and LGPL-2.1+ and CC0-1.0; LGPL-2.1+"
   "x11", "``libgdk-pixbuf2.0-common``", "2.42.10+dfsg-1+deb12u4", "CC0-1.0; GPL-2+; LGPL-2+; LGPL-2+ and LGPL-2.1+ and CC0-1.0; LGPL-2.1+"
   "x11", "``libgl1-mesa-dri``", "22.3.6-1+deb12u2", "Apache-2.0; BSD-2-clause; BSD-3-google; BSL; GPL; Khronos; MIT; MLAA; SGI"
   "x11", "``libgl1``", "1.6.0-1", "Apache-2.0; BSD-1-clause; GPL; GPL-3+; MIT; public-domain"
   "x11", "``libglapi-mesa``", "22.3.6-1+deb12u2", "Apache-2.0; BSD-2-clause; BSD-3-google; BSL; GPL; Khronos; MIT; MLAA; SGI"
   "x11", "``libglib2.0-0``", "2.74.6-2+deb12u9", "AFL-2.0; AFL-2.0 or LGPL-2.1+; Apache-2.0 with LLVM exception; BSD-3-clause-pcre; CC-BY-SA-3.0; CC0-1.0; Expat; FSFULLR; GPL-2+; GPL-2+ with Autoconf exception; Iconv-PD; Janik-permissive; Kuchling-PD; LGPL-2+; LGPL-2+ and LGPL-2.1+ and FSFULLR and CC0-1.0 and Janik-permissive and Iconv-PD and Mingw-PD and Old-GLib-Tests-permissive; LGPL-2.1+; LGPL-2.1+ and BSD-3-clause-pcre; LGPL-2.1+ and Expat; LGPL-2.1+ and Kuchling-PD and Plumb-PD; LGPL-3+; Mingw-PD; Old-GLib-Tests-permissive; Plumb-PD; Unicode-DFS-2016; bzip2-1.0.6"
   "x11", "``libglvnd0``", "1.6.0-1", "Apache-2.0; BSD-1-clause; GPL; GPL-3+; MIT; public-domain"
   "x11", "``libglx-mesa0``", "22.3.6-1+deb12u2", "Apache-2.0; BSD-2-clause; BSD-3-google; BSL; GPL; Khronos; MIT; MLAA; SGI"
   "x11", "``libglx0``", "1.6.0-1", "Apache-2.0; BSD-1-clause; GPL; GPL-3+; MIT; public-domain"
   "x11", "``libgmp10``", "6.2.1+dfsg1-1.1", "GPL-2+; GPL-2+ or LGPL-3+; GPL-3+; GPL-3+ with Bison exception; LGPL-3+"
   "x11", "``libgnutls30``", "3.7.9-2+deb12u7", "Apache-2.0; BSD-3-Clause; CC0 license; Expat; GPLv3+; LGPLv2.1+; LGPLv3+_or_GPLv2+; The main library is licensed under GNU Lesser"
   "x11", "``libgraphite2-3``", "1.3.14-1+deb12u1", "Artistic; Artistic or GPL-1+; GPL-1+; GPL-2+; LGPL-2.1+; LGPL-2.1+ or GPL-2+ or MPL-1.1; LGPL-2.1+ or MPL-1.1 or GPL-2+; MPL-1.1; custom-sil-open-font-license; public-domain"
   "x11", "``libgssapi-krb5-2``", "1.20.1-2+deb12u5", "free text, not machine-readable (read the file)"
   "x11", "``libgtk-3-0``", "3.24.38-2~deb12u3", "Apache-2.0; CC-BY-SA-4.0; Expat; GPL-3+; LGPL-2+; LGPL-2+ and LGPL-2.1+ and Expat; LGPL-2+ and ZPL-2.1; LGPL-2+ or SWL; LGPL-2.1+; SWL; X11R5-permissive; ZPL-2.1; check-gdk-cairo-permissive; other; unencumbered"
   "x11", "``libgtk-3-common``", "3.24.38-2~deb12u3", "Apache-2.0; CC-BY-SA-4.0; Expat; GPL-3+; LGPL-2+; LGPL-2+ and LGPL-2.1+ and Expat; LGPL-2+ and ZPL-2.1; LGPL-2+ or SWL; LGPL-2.1+; SWL; X11R5-permissive; ZPL-2.1; check-gdk-cairo-permissive; other; unencumbered"
   "x11", "``libharfbuzz0b``", "6.0.0+dfsg-3", "Apache-2.0; CC0-1.0; Expat; FSFAP; FSFUL; FSFULLR; GPL-2+ with AutoConf exception; GPL-2+ with Font exception; GPL-2+ with LibTool exception; GPL-3+; GPL-3+ with AutoConf exception; ISC; LGPL-2.1+; MIT; Monotype; OFL-1.1; UFL-1.0; Unicode"
   "x11", "``libhogweed6``", "3.8.1-2", "Expat; GAP; GPL-2; GPL-2+; GPL-3+; GPL-3+ with Autoconf exception; LGPL-2+; LGPL-3+; LGPL-3+ or GPL-2+; public-domain"
   "x11", "``libice6``", "1.0.10-1", "free text, not machine-readable (read the file)"
   "x11", "``libicu72``", "72.1-3+deb12u1", "GPL-3; MIT"
   "x11", "``libidn2-0``", "2.3.3-1+b1", "GPL-2+; GPL-3+; LGPL-3+; LGPL-3+ or GPL-2+; Unicode"
   "x11", "``libjbig0``", "2.1-6.1", "GPL-2+"
   "x11", "``libjpeg62-turbo``", "2.1.5-2", "BSD-3-clause; BSD-BY-LC-NE; Expat; NTP; Zlib; zlib"
   "x11", "``libk5crypto3``", "1.20.1-2+deb12u5", "free text, not machine-readable (read the file)"
   "x11", "``libkrb5-3``", "1.20.1-2+deb12u5", "free text, not machine-readable (read the file)"
   "x11", "``libkrb5support0``", "1.20.1-2+deb12u5", "free text, not machine-readable (read the file)"
   "x11", "``liblcms2-2``", "2.14-2+deb12u1", "GPL-2+; GPL-3; IJG; MIT"
   "x11", "``liblerc4``", "4.0.0+ds-2", "Apache-2.0"
   "x11", "``libllvm15``", "15.0.6-4+b1", "APACHE-2-LLVM-EXCEPTIONS; BSD-3-Clause; BSD-3-clause; MIT; Python; solar-public-domain"
   "x11", "``libmd0``", "1.0.4-2", "BSD-2-clause; BSD-2-clause-NetBSD; BSD-3-clause; BSD-3-clause-Aaron-D-Gifford; Beerware; ISC; public-domain-md4; public-domain-md5; public-domain-sha1"
   "x11", "``libncursesw6``", "6.4-4", "UNKNOWN: its doc directory is a symlink in the extracted root; no copyright file read"
   "x11", "``libnettle8``", "3.8.1-2", "Expat; GAP; GPL-2; GPL-2+; GPL-3+; GPL-3+ with Autoconf exception; LGPL-2+; LGPL-3+; LGPL-3+ or GPL-2+; public-domain"
   "x11", "``libp11-kit0``", "0.24.1-2", "Apache-2.0; BSD-3-Clause; ISC; ISC+IBM; LGPL-2.1+; permissive-like-automake-output; same-as-rest-of-p11kit"
   "x11", "``libpam-modules``", "1.5.2-6+deb12u2", "BSD-3-clause or GPL; BSD-tcp_wrappers; Beerware; GPL-2; GPL-2+; GPL-3; GPL-3+ with Bison exception; LGPL-2+; public-domain"
   "x11", "``libpam-runtime``", "1.5.2-6+deb12u2", "BSD-3-clause or GPL; BSD-tcp_wrappers; Beerware; GPL-2; GPL-2+; GPL-3; GPL-3+ with Bison exception; LGPL-2+; public-domain"
   "x11", "``libpam-systemd``", "252.39-1~deb12u2", "CC0-1.0; Expat; GPL-2 with Linux-syscall-note exception; GPL-2+; LGPL-2.1+; public-domain"
   "x11", "``libpango-1.0-0``", "1.50.12+ds-1", "Apache-2; Apache-2 and Bitstream-Vera and OFL-1.1; Bitstream-Vera; CC0-1.0; Chromium-BSD-style; Example; GPL-2+; ICU; LGPL-2+; LGPL-2+ and ICU; LGPL-2+ and LGPL-2.1+; LGPL-2+ and TCL; LGPL-2.1+; OFL-1.1; TCL; Unicode"
   "x11", "``libpangocairo-1.0-0``", "1.50.12+ds-1", "Apache-2; Apache-2 and Bitstream-Vera and OFL-1.1; Bitstream-Vera; CC0-1.0; Chromium-BSD-style; Example; GPL-2+; ICU; LGPL-2+; LGPL-2+ and ICU; LGPL-2+ and LGPL-2.1+; LGPL-2+ and TCL; LGPL-2.1+; OFL-1.1; TCL; Unicode"
   "x11", "``libpangoft2-1.0-0``", "1.50.12+ds-1", "Apache-2; Apache-2 and Bitstream-Vera and OFL-1.1; Bitstream-Vera; CC0-1.0; Chromium-BSD-style; Example; GPL-2+; ICU; LGPL-2+; LGPL-2+ and ICU; LGPL-2+ and LGPL-2.1+; LGPL-2+ and TCL; LGPL-2.1+; OFL-1.1; TCL; Unicode"
   "x11", "``libpciaccess0``", "0.17-2", "free text, not machine-readable (read the file)"
   "x11", "``libpixman-1-0``", "0.42.2-1", "free text, not machine-readable (read the file)"
   "x11", "``libpng16-16``", "1.6.39-2+deb12u5", "Apache-2.0; BSD-3-clause; BSD-like-with-advertising-clause; GPL-2+; GPL-2+ or BSD-like-with-advertising-clause; expat; libpng; libpng OR Apache-2.0 OR BSD-3-clause"
   "x11", "``libproc2-0``", "4.0.2-3", "GPL-2.0+; LGPL-2.0+; LGPL-2.1+"
   "x11", "``libsensors-config``", "3.6.0-7.1", "free text, not machine-readable (read the file)"
   "x11", "``libsensors5``", "3.6.0-7.1", "free text, not machine-readable (read the file)"
   "x11", "``libsm6``", "1.2.3-1", "free text, not machine-readable (read the file)"
   "x11", "``libssl3``", "3.0.20-1~deb12u2", "Apache-2.0; Artistic; Artistic or GPL-1+; GPL-1+"
   "x11", "``libtasn1-6``", "4.19.0-2+deb12u1", "free text, not machine-readable (read the file)"
   "x11", "``libthai-data``", "0.1.29-1", "GPL-2+; LGPL-2.1+"
   "x11", "``libthai0``", "0.1.29-1", "GPL-2+; LGPL-2.1+"
   "x11", "``libtiff6``", "4.5.0-6+deb12u4", "Hylafax"
   "x11", "``libunistring2``", "1.0-2", "FreeSoftware; GFDL-1.2+; GPL-2+; GPL-2+ with distribution exception; GPL-3+; GPL-3+ or GFDL-1.2+; LGPL-3+; LGPL-3+ or GPL-2+; MIT"
   "x11", "``libunwind8``", "1.6.2-3", "Expat; GPL-2+"
   "x11", "``libwayland-client0``", "1.21.0-1", "X11"
   "x11", "``libwayland-cursor0``", "1.21.0-1", "X11"
   "x11", "``libwayland-egl1``", "1.21.0-1", "X11"
   "x11", "``libwebp7``", "1.2.4-0.2+deb12u1", "free text, not machine-readable (read the file)"
   "x11", "``libx11-6``", "1.8.4-2+deb12u2", "free text, not machine-readable (read the file)"
   "x11", "``libx11-data``", "1.8.4-2+deb12u2", "free text, not machine-readable (read the file)"
   "x11", "``libx11-xcb1``", "1.8.4-2+deb12u2", "free text, not machine-readable (read the file)"
   "x11", "``libxau6``", "1.0.9-1", "free text, not machine-readable (read the file)"
   "x11", "``libxaw7``", "1.0.14-1", "free text, not machine-readable (read the file)"
   "x11", "``libxcb-dri2-0``", "1.15-1", "free text, not machine-readable (read the file)"
   "x11", "``libxcb-dri3-0``", "1.15-1", "free text, not machine-readable (read the file)"
   "x11", "``libxcb-glx0``", "1.15-1", "free text, not machine-readable (read the file)"
   "x11", "``libxcb-present0``", "1.15-1", "free text, not machine-readable (read the file)"
   "x11", "``libxcb-randr0``", "1.15-1", "free text, not machine-readable (read the file)"
   "x11", "``libxcb-render0``", "1.15-1", "free text, not machine-readable (read the file)"
   "x11", "``libxcb-shm0``", "1.15-1", "free text, not machine-readable (read the file)"
   "x11", "``libxcb-sync1``", "1.15-1", "free text, not machine-readable (read the file)"
   "x11", "``libxcb-xfixes0``", "1.15-1", "free text, not machine-readable (read the file)"
   "x11", "``libxcb1``", "1.15-1", "free text, not machine-readable (read the file)"
   "x11", "``libxcomposite1``", "0.4.5-1", "free text, not machine-readable (read the file)"
   "x11", "``libxcursor1``", "1.2.1-1", "free text, not machine-readable (read the file)"
   "x11", "``libxdamage1``", "1.1.6-1", "free text, not machine-readable (read the file)"
   "x11", "``libxdmcp6``", "1.1.2-3", "free text, not machine-readable (read the file)"
   "x11", "``libxext6``", "1.3.4-1+b1", "free text, not machine-readable (read the file)"
   "x11", "``libxfixes3``", "6.0.0-2", "free text, not machine-readable (read the file)"
   "x11", "``libxfont2``", "2.0.6-1", "free text, not machine-readable (read the file)"
   "x11", "``libxi6``", "1.8-1+b1", "free text, not machine-readable (read the file)"
   "x11", "``libxinerama1``", "1.1.4-3", "free text, not machine-readable (read the file)"
   "x11", "``libxkbcommon0``", "1.5.0-1", "free text, not machine-readable (read the file)"
   "x11", "``libxkbfile1``", "1.1.0-1", "free text, not machine-readable (read the file)"
   "x11", "``libxml2``", "2.9.14+dfsg-1.3~deb12u6", "ISC; MIT-1"
   "x11", "``libxmu6``", "1.1.3-3", "free text, not machine-readable (read the file)"
   "x11", "``libxpm4``", "3.5.12-1.1+deb12u1", "free text, not machine-readable (read the file)"
   "x11", "``libxrandr2``", "1.5.2-2+b1", "free text, not machine-readable (read the file)"
   "x11", "``libxrender1``", "0.9.10-1.1", "free text, not machine-readable (read the file)"
   "x11", "``libxshmfence1``", "1.3-1", "free text, not machine-readable (read the file)"
   "x11", "``libxt6``", "1.2.1-1.1", "free text, not machine-readable (read the file)"
   "x11", "``libxtst6``", "1.2.3-1.1", "free text, not machine-readable (read the file)"
   "x11", "``libxxf86vm1``", "1.1.4-1+b2", "free text, not machine-readable (read the file)"
   "x11", "``libz3-4``", "4.8.12-3.1", "Expat; GPL-2+"
   "x11", "``procps``", "4.0.2-3", "GPL-2.0+; LGPL-2.0+; LGPL-2.1+"
   "x11", "``shared-mime-info``", "2.2-1", "free text, not machine-readable (read the file)"
   "x11", "``systemd-sysv``", "252.39-1~deb12u2", "CC0-1.0; Expat; GPL-2 with Linux-syscall-note exception; GPL-2+; LGPL-2.1+; public-domain"
   "x11", "``x11-xkb-utils``", "7.7+7", "free text, not machine-readable (read the file)"
   "x11", "``xkb-data``", "2.35.1-1", "free text, not machine-readable (read the file)"
   "x11", "``xserver-common``", "21.1.7-3+deb12u12", "free text, not machine-readable (read the file)"
   "x11", "``xvfb``", "21.1.7-3+deb12u12", "free text, not machine-readable (read the file)"

Binaries the test fixtures fetch
--------------------------------

``scripts/fixtures/make-phase00-outputs.sh`` (and the manifest verification)
fetch, each by SHA-256, into gitignored ``scratch/``: every artefact and
companion of ``manifests/tools.json`` (licences above); Percolator 3.07.1's
and 3.09's upstream ``.deb`` and ``.rpm`` (Apache-2.0, as Percolator); CentOS
8.5's ``boost-filesystem`` and ``boost-system`` 1.66.0 RPMs from
``vault.centos.org`` (licence **UNKNOWN**: not read from the RPMs); Comet 2024.01.0's Linux binary for the schema-migration fixtures
(Apache-2.0, :doc:`comet_parameter_schema`); and Limelight's
``limelightSubmitImport.jar`` 8.3.1, run only against CometGUI's local
stand-in server (Apache-2.0, ``limelight-core`` ``LICENSE``; :doc:`/citations`).

.. _dev-licence-audit-data:

Data files
==========

Committed to the repository
---------------------------

.. list-table::
   :header-rows: 1
   :widths: 30 20 50

   * - File
     - Licence
     - Source and attribution
   * - ``fixtures/human-k562-subset/uniprot-human-2026_02-k562-subset.fasta``
       (3,698 records), with ``accessions.tsv``
     - CC-BY-4.0
     - UniProt release 2026_02, ``UP000005640_9606.fasta.gz``; a subset
       (``D-018``). ``ATTRIBUTION.txt`` beside it reproduces UniProt's
       copyright statement (from UniProt's ``previous_releases/LICENSE``,
       read 2026-11-12), links the licence and states the change made, as
       CC BY 4.0 requires. Checked for this audit.
   * - ``fixtures/synechococcus-wh8102/UP000001422_84588.fasta`` (2,513
       records, whole and unaltered)
     - CC-BY-4.0
     - UniProt release 2026_04, for the Windows RAW test (``D-019``).
       ``ATTRIBUTION.txt`` beside it reproduces the same statement. Its
       ``ion-trap-search.params`` is the project's own.
   * - Comet's own output files in test resources: ``comet -p`` and ``-q``
       for 2024.01.0, 2026.02.2, 2026.03.0, their migrated forms, the index
       file headers (``fixtures/comet*``), and Comet's three example
       parameter files ``comet.params.{high-high,high-low,low-low}``
       (downloaded 2026-10-02 from Comet's documentation)
     - Apache-2.0 (Comet's)
     - Written by Comet or published with Comet's documentation; each
       directory pins its files in ``SHA256SUMS``.
   * - Percolator's output over CometGUI's own synthetic PIN
       (``cometgui-results/.../parser/real/``, and byte-identical copies in
       ``cometgui-ui`` and ``cometgui-app``)
     - Apache-2.0 (Percolator's), over the project's own input
     - ``PROVENANCE.txt`` in that directory: no K562 or UniProt data.
   * - Comet pepXML and Percolator pout XML from release-run probes
       (``cometgui-tools/src/test/resources/fixtures/pepxml-code-page/``,
       ``.../pout-command-line/``)
     - **derived from the K562 spectra** and the committed FASTA
     - Results (peptides, scores, UniProt accessions) of searching a K562
       mzML against the committed subset on a Windows runner. See the
       finding below.
   * - Constructed fixtures (``constructed/``, ``comet-shapes.pep.xml``,
       ``comet-validation/corpus.json``), the goldens
       (``cometgui-app/src/test/resources/goldens/``)
     - GPL-3.0-only (the project's)
     - Written for the project. The goldens hold counts and digests of
       sorted identifier lists only, never identifications.
   * - ``submit-import-wire-v16.xsd`` (five copies)
     - Apache-2.0 (derived)
     - Generated by JAXB from the classes of Limelight's
       ``limelightSubmitImport.jar`` 8.3.1 (:doc:`/citations`).

Fetched by tests or CI, never committed
---------------------------------------

.. list-table::
   :header-rows: 1
   :widths: 30 20 50

   * - File
     - Licence
     - Source
   * - ``20100614_Velos1_TaGe_SA_K562_3.mzML`` and ``..._4.mzML``
     - **Not established** (see ``D-006``)
     - ``crux-toolkit/crux-toolkit`` ``test/smoke-tests/`` at commit
       ``fc6335cc817c8629aac07c27f2ab4584ba10930f``, by SHA-256. The
       repository's Apache-2.0 grant is written over Crux;
       nothing documents where these instrument files came from or under what
       terms they are redistributed
       (``docs/feasibility/fixture-candidates.rst``). Fetched by the CI
       fixture jobs (``scripts/fixtures/fetch_fixture.py``).
   * - ``ph050213_18.raw`` (PRIDE ``PXD002914``)
     - "EBI terms of use" (PRIDE's per-project ``license`` field)
     - ``https://ftp.pride.ebi.ac.uk/pride/data/archive/2015/10/PXD002914/``,
       by SHA-256 (``D-019``), by the Windows RAW nightly job. Not CC0 and not
       read as permission to redistribute; never committed.
   * - The whole UniProt human proteome ``UP000005640_9606.fasta.gz``
     - CC-BY-4.0
     - Fetched only by Phase 00's ``fetch_ephemeral_input.py`` without
       ``--spectra-only``, which the ``proteome`` control keeps out of every
       test and CI job; the one exception is the proof that the committed
       subset rebuilds from it.

.. _dev-licence-audit-source-offer:

The source offer GPL-3.0 requires
=================================

GPL-3.0 section 6 lets object code be conveyed "by offering access from a
designated place ... and offer[ing] equivalent access to the Corresponding
Source in the same way through the same place at no further charge", provided
there are "clear directions next to the object code saying where to find the
Corresponding Source" (6(d)); section 4 adds "give all recipients a copy of
this License along with the Program". The mechanism ``D-001`` and ``D-008``
chose is the public repository: ``https://github.com/mriffle/CometGUI.git``,
kept in one place (the remote; ``D-008``).

**What each release must say, and where** (the owner's act at release time;
nothing here creates a tag or a release):

#. **The tag.** Each release is a git tag of the qualified commit, naming
   the version in ``pom.xml`` (for example ``v1.0.0``), pushed to the repository
   above and never moved; the tag is the Corresponding Source of that
   release's packages. GitHub also offers the tag's source as ZIP and tar.gz
   on the release page.
#. **The release page**, next to the packages, states: "CometGUI is free
   software under the GNU General Public License version 3 (GPL-3.0-only).
   The complete corresponding source code of this release is the tag
   ``v<version>`` of https://github.com/mriffle/CometGUI, also downloadable
   from this page as *Source code (zip)* and *Source code (tar.gz)*." It
   links ``LICENSE`` at that tag, and names the third-party parts with their
   licences (this page's *What the packages carry*; and, for the Windows
   MSI, the WiX parts and the MS-RL if the owner keeps them,
   :ref:`dev-licence-audit-msi`).
#. **The release notes** (:doc:`/release_notes`) carry the same sentence for
   the release.
#. **Inside the packages**, a copy of ``LICENSE`` -- done since Phase 16
   unit 16f: every package carries ``LICENSE`` and
   ``THIRD-PARTY-NOTICES.txt``, and a release check fails without them
   (:ref:`dev-licence-audit-notices`). The source statement is not in the
   packages: the repository URL lives in one place, and nothing reads it at
   build time (same section).
#. **For as long as needed**: section 6(d) requires the source to stay
   available while the object code is offered. If the repository moves
   (``D-008`` allows it), the old release pages must still say where the
   source is.

:doc:`releasing` names the licence audit's sign-off among the owner-only
acts and its checklist step *Create the tag and the GitHub release* points
here for the words.

.. _dev-licence-audit-d001:

``D-001``'s obligations for the CasanovoGUI derivation
======================================================

.. list-table::
   :header-rows: 1
   :widths: 34 66

   * - Obligation (``D-001``)
     - How it is met
   * - 1. ``LICENSE`` at the root carries the full, unmodified GPL-3.0 text
     - Met. SHA-256 ``3972dc9744f6499f...``; ``scripts/verify-license.sh``
       holds it to the canonical text and rejects five damaged copies (the
       ``license`` gate).
   * - 2. Files derived from CasanovoGUI retain its notices and record the
       derivation
     - Met in the source. 7 files, each under a ``/derived/`` path
       (``AtlantaFxThemes``, ``ConsolePane``, ``PdvController``,
       ``DenovoGuiCommand`` and three ``package-info``), from upstream commit
       ``480b3013e7f8fb51a2b8c58681043821e3e7f865``. Each carries
       ``config/license/java-header-derived.txt`` ("derived from
       Noble-Lab/CasanovoGUI and has been modified ... Copyright (C) the
       CasanovoGUI authors.") and a per-file derivation record naming its
       upstream file and commit; the second Spotless and Checkstyle file set
       fails the build without either (``R-SEC-01``; the ``quality`` gate's
       derived-file controls; :doc:`security`). Unit 14a changed only
       CometGUI's own line in them.
   * - 3. Every recipient of an installer can obtain the corresponding source
     - Mechanism decided (``D-008``), wording above
       (:ref:`dev-licence-audit-source-offer`); **not yet done** -- no tag or
       release exists. Since Phase 16 unit 16f every package carries
       ``LICENSE`` and the third-party notices, checked by a release step
       (:ref:`dev-licence-audit-notices`); the packages do not carry the
       source statement.
   * - 4. Third-party attribution; Comet, Percolator and the converter are
       downloaded, not redistributed
     - Met for the managed tools (``D-008``: downloaded from upstream at
       install time) and recorded in :doc:`/citations`, which now lists
       Comet, Percolator, the converter, PDV, AtlantaFX and the Java runtime.
       Inside the packages: ``THIRD-PARTY-NOTICES.txt`` since Phase 16 unit
       16f (:ref:`dev-licence-audit-notices`).
   * - 5. The bundled runtime is GPLv2 with the Classpath Exception
     - Confirmed: Liberica 25.0.4.1+1's ``LICENSE`` ends with the Classpath
       exception; the jlinked runtime carries ``legal/``.
   * - Still to confirm with upstream: the CasanovoGUI grant covers the
       repository's history before ``2026-08-29T01:56:35Z``
     - **Open**, the owner's (no agent contacts upstream).
   * - ``D-008``: ask the PDV authors which licence governs
     - **Open**, the owner's.

.. _dev-licence-audit-unknown:

UNKNOWN, and what was tried
===========================

#. ``maven-failsafe-plugin`` 3.5.6: its POM was never resolved into
   ``_build/m2repo`` (declared, unused); not read.
#. The pull-request container's 93 Debian packages and its base image: not
   unpacked on this host; each package's ``copyright`` file not read.
#. One X11-stack package (``libncursesw6``) whose doc directory is a symlink
   in the extracted root; and 67 stack packages whose copyright files are
   free text, not summarised here (the files are there to read).
#. The CentOS Boost RPMs' licence: not read from the RPMs.
#. The two K562 mzML files' terms: never established (``D-006``); and
   whether the derived identifications committed from them (the
   ``pepxml-code-page`` and ``pout-command-line`` fixtures) need those terms.

Also not established, and named rather than guessed: what the built MSI
contains (:ref:`dev-licence-audit-msi`), and whether WiX's project has
published a reading of MS-RL for built MSIs (its FAQ and documentation pages
at ``wixtoolset.org/docs/`` were searched and say nothing on it).

.. _dev-licence-audit-owner:

What the owner must do
======================

In plain words:

#. **Read this page.** Each claim says where it was read; spot-check any.
#. **Decide the WiX question** (:ref:`dev-licence-audit-msi`): ship the MSI
   as built and meet MS-RL for its WiX parts, drop the folder chooser, ship
   a zip instead, or take advice. The listing of a kept MSI from the
   exit-gate release run can settle the facts first.
#. **The notices inside the packages** (:ref:`dev-licence-audit-notices`).
   Tier 1 ruled them compliance, not a choice (2026-12-05): every package
   now carries ``LICENSE`` and ``THIRD-PARTY-NOTICES.txt``, and a release
   step fails without them. What stays yours: whether the notices file says
   enough (read it: ``packaging/THIRD-PARTY-NOTICES.txt``), and whether the
   installers should also show a licence page -- an option, not done,
   because it changes the install the release job automates.
#. **Confirm the data files' licences permit what CI does**: the UniProt
   files (CC BY 4.0, committed with attribution); the K562 spectra (fetched
   from Crux's repository, terms never established) and the identifications
   derived from them that are committed; the RAW file ("EBI terms of use",
   fetched, not committed).
#. **Note the Thermo RawFileReader terms** (:ref:`dev-licence-audit-managed`)
   for the DLLs the Tool Manager downloads from Comet's release on Windows.
#. **The two upstream questions** only the owner may ask: CasanovoGUI's grant
   over its earlier history (``D-001``) and PDV's governing licence
   (``D-008``).
#. **Publish the source offer** with the first release
   (:ref:`dev-licence-audit-source-offer`).
#. **Sign below.**

Sign-off
========

To be completed by the owner. Left empty on purpose.

.. list-table::
   :widths: 30 70

   * - Name
     -
   * - Date
     -
   * - Decision (accepted / accepted with conditions / not accepted)
     -
   * - The WiX (MS-RL) question, as decided
     -
   * - Conditions or notes
     -
