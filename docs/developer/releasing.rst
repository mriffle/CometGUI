.. _dev-releasing:

=========
Releasing
=========

How a CometGUI release is qualified and what a maintainer does to make one:
the release workflow, what each platform's job builds and checks, the
artefacts, checksums and SBOM, what is **not** done (signing, notarisation,
publishing), the gates that must be green first, and the steps only a person
can take. :ref:`dev-release-checklist` at the end is the list to follow.

.. important::

   **No release of CometGUI has been made.** Nothing in this repository
   publishes anything: the release workflow builds and qualifies the
   artefacts on three runners and then stops, by design, at a signing step
   and a publishing step that refuse. Creating a tag and a GitHub release is
   the owner's act.

.. contents:: Contents
   :local:
   :depth: 1

.. _dev-releasing-version:

The version
===========

The version is written **once**, in the parent ``pom.xml`` (``1.0.0`` today,
the owner's answer of 2026-12-01), and every module inherits it; the Maven
enforcer's ``reactorModuleConvergence`` rule fails a module that names another.
Every artefact name carries it. A release version is three numbers and nothing
else -- no ``-SNAPSHOT`` or other suffix, because jpackage's ``.msi`` and
``.dmg`` carry only the numbers and the names would then differ between
platforms -- and a ``0.x`` version, which macOS's jpackage refuses, is refused
on every platform before jpackage runs (``scripts/ci/release-package.sh``,
``scripts/package/build-app-image.sh``).

.. _dev-releasing-workflow:

The release workflow
====================

``.github/workflows/release.yml`` is started **by hand only**
(``workflow_dispatch``: the *Run workflow* button on the repository's Actions
page, or ``gh workflow run release.yml --ref <branch>``). It has read
permission only, holds no credential, names no remote and uses no action but
the pinned checkout; ``scripts/ci/check-workflows.py`` fails it if that ever
changes (``--only workflows``).

One job, *Release qualification*, runs on ``ubuntu-latest``,
``windows-latest`` and ``macos-latest`` (``fail-fast: false``, 360 minutes
each). Every step is one ``scripts/ci/*.sh`` script, and the job **stops at
its first red step**, so a step runs only when every step above it exited 0:

.. list-table::
   :header-rows: 1
   :widths: 30 70

   * - Step (script)
     - What it does
   * - ``toolchain.sh``, ``python-env.sh``
     - The pinned JDK for the runner's platform (and, on Windows, the pinned
       WiX that jpackage makes the MSI with) and Maven, under ``tools/``; the
       project virtualenv for the documentation build.
   * - ``release-platform-checks.sh``
     - Before anything needs a package, so every runner reaches it: the
       product's replacing writes and the JDK's ``Files.move`` on this
       runner's file system; the pinned JDK's ``sun.jnu.encoding`` with an
       accented path; on Windows, what a native tool's narrow ``argv``
       receives, how Comet reads ``comet.params`` and the code-page checks
       and repairs that follow from it. Described check by check in
       :ref:`dev-e2e-release-steps`.
   * - ``nightly-manifest-verify.sh``
     - Every pinned tool artefact in ``manifests/tools.json`` downloaded and
       checked against its SHA-256, and the upstream release listings read
       for a newer release (``R-TEST-08``; :ref:`dev-manifest-verify`).
   * - ``docs-build.sh``
     - The strict documentation build, ``sphinx-build -n -W``, which also
       generates the Comet parameter reference
       (:ref:`dev-comet-parameter-generated-reference`) and the traceability
       report.
   * - ``sbom.sh``
     - The CycloneDX SBOM of the Maven reactor, JSON and XML, validated
       against the POMs (``sbom_verify.py``).
   * - ``release-package.sh``
     - ``scripts/package/build-app-image.sh``: the reactor, the jlinked
       runtime, the jpackage application image and this platform's archive
       or installer, each checked; then the release directory
       ``_build/release/<platform>/`` made afresh with the artefact and the
       SBOM, every file byte-identical to what was built.
   * - ``release-checksums.sh``
     - ``SHA256SUMS`` over every file in the release directory, refusing an
       artefact that is not the one the image build made, re-validating the
       SBOM copies, then verifying the result.
   * - ``release-smoke.sh``
     - Verifies ``SHA256SUMS``, installs that exact artefact outside the
       checkout with a clean, accented home and no locale variable, and starts
       it. Linux: the archive, in the pull-request job's Debian 12 container,
       smoke checks S1-S15 (among them the launcher's UTF-8 locale repair and
       a ``java`` on ``PATH`` it must ignore); Windows: the ``.msi`` through
       ``msiexec``; macOS: ``CometGUI.app`` copied out of the ``.dmg``.
   * - ``release-no-test-bridge.sh``
     - ``R-TEST-06``: no test bridge, test class, test framework or fake
       server anywhere in the packaged image or its runtime
       (:ref:`dev-e2e-no-bridge`, :doc:`security`).
   * - ``release-e2e-canonical.sh``, ``release-e2e-limelight.sh``,
       ``release-e2e-noxml.sh``
     - ``scripts/ci/release-e2e.sh``: Tier B, the whole canonical scenario,
       against the archive ``SHA256SUMS`` vouches for (compared byte for
       byte), graded from the run's own surefire report; the Limelight
       steps graded by name from that same run; the no-XML scenario.
       On Windows and macOS the canonical and Limelight steps run on the
       runner itself against the ``.msi`` or ``.dmg``; **the no-XML step
       exits 70 there** (no Percolator 3.09 is pinned for them, so it is not
       in this release). See :ref:`dev-e2e-release-steps`.
   * - ``release-sign-notarise.sh``
     - **Exits 70**: no signing infrastructure (below).
   * - ``release-publish.sh``
     - **Exits 70**: publishes nothing (below).

So the **expected end** of a good run is: on Linux, every step green up to
*Sign and notarise*, which exits 70; on Windows and macOS, every step green up
to *No-XML compatibility end-to-end*, which exits 70 naming why. A run that
stops anywhere earlier is red. What each release run reached on each runner
is recorded in ``handoffs/PHASE-16-worklog.rst`` (*Runner runs relied on*),
read from the jobs' own logs; it is not repeated here because it changes
with every run.

The whole pipeline can be rehearsed on this host, in a ``git archive`` of
``HEAD``, with ``bash scripts/ci/run-pipeline-locally.sh nightly release``
(the ``pipeline`` gate control). It runs the Linux half only.

.. _dev-releasing-artefacts:

Artefacts, checksums and the SBOM
=================================

Each runner's release directory, ``_build/release/<platform>/``, holds:

.. list-table::
   :header-rows: 1
   :widths: 44 56

   * - File
     - What it is
   * - ``CometGUI-<version>-linux-x86_64.tar.gz`` and its ``.sha256``
     - Linux x86-64: the application image as an archive, with the bundled
       runtime and the locale-repairing launcher ``bin/CometGUI``
       (:ref:`dev-e2e-launcher-locale`).
   * - ``CometGUI-<version>.msi``
     - Windows x64: the installer jpackage made with the pinned WiX.
   * - ``CometGUI-<version>.dmg``
     - macOS: the disk image, built on an Apple-silicon runner.
   * - ``CometGUI-<version>-sbom.cdx.json``, ``.cdx.xml``
     - The SBOM, CycloneDX, both formats.
   * - ``SHA256SUMS``
     - One ``<sha256>  <name>`` line per other file, sorted; the format
       ``sha256sum -c`` and ``shasum -a 256 -c`` read. A file added after it
       was written is refused as firmly as one missing.

**Where they appear: nowhere outside the job, today.** ``release.yml`` may use
no action but the checkout, so no step uploads the release directory, and it
is gone when the runner is. A release therefore needs a deliberate change,
which is the owner's (P16-5, below): a step that keeps or publishes the three
runners' release directories, gathered into one release with their
``SHA256SUMS`` and SBOMs, and the workflow check changed in the same commit to
admit exactly that step.

The application image is not byte-reproducible from run to run (three
builds of the Linux archive differed in size; recorded with unit 10a's
sign-off): ``SHA256SUMS`` vouches for the bytes of one run's artefacts, so the
files published must be the ones that run checksummed and tested.

.. _dev-releasing-not-done:

Signing, notarisation and publishing: not done
==============================================

Decided in the Phase 16 work log as P16-5: a step with no infrastructure
exits 70 naming what it would need, and never exits 0 having done nothing.
Making either step exit 0 to turn a run green is a gate weakening.

**Signing and notarisation** (``scripts/ci/release-sign-notarise.sh``).
Nothing this workflow produces is signed or notarised; the artefacts carry
SHA-256 checksums and nothing else that vouches for them. Users are told what
to expect (:ref:`known-limitations-unsigned`). Each would need:

* **macOS**: an Apple Developer Program membership; a *Developer ID
  Application* certificate (and a *Developer ID Installer* one for a
  ``.pkg``) in a keychain on the runner, for ``jpackage --mac-sign``;
  notarytool credentials (an App Store Connect API key, or an Apple ID with
  an app-specific password and the team ID); then ``xcrun notarytool submit
  --wait`` and ``xcrun stapler staple``.
* **Windows**: an Authenticode code-signing certificate (OV or EV, the latter
  usually on a hardware token or a cloud HSM) and ``signtool sign`` with an
  RFC 3161 timestamp server, over ``CometGUI.exe`` and the MSI.
* **Linux**: nothing is required of a ``tar.gz``; a detached signature over
  ``SHA256SUMS`` would need a project signing key whose public half is
  published.

Every one is a credential the owner would have to obtain and give to the
workflow as a secret, which ``check-workflows.py`` today refuses: both are the
owner's decisions.

**Publishing** (``scripts/ci/release-publish.sh``). Where CometGUI is
published is decided (``D-008``: the repository's remote). Whether and when a
release is published is the owner's act. The step would need the owner's
decision to publish, a token allowed to create a release given to the
workflow as a secret (which the workflow check would have to admit
deliberately), and the three runners' artefacts, ``SHA256SUMS`` and SBOMs
gathered into one release.

.. _dev-releasing-gates:

The gates that must be green before anything is published
=========================================================

All at the **same commit**, the one the release is made from:

* **The pull-request pipeline** (``.github/workflows/pull-request.yml``): the
  ``gate`` job -- compile, format and static analysis, unit tests, coverage,
  ArchUnit, the real-tool integration tests, the strict documentation build,
  the traceability report, the SBOM, **the dependency scan**, and the rest --
  and the ``mutation`` job's PIT pieces. The release workflow does not run
  the dependency scan itself, so this is where ``AC-REL-01``'s scan is seen
  green for the release commit.
* **The nightly pipeline** (``.github/workflows/nightly.yml``): the version
  matrix, the larger dataset, determinism, performance, the fixture
  acceptance check, the manifest verification and the documentation **link
  check** (``R-DOC-05``), with every stub that is still a stub exiting 70 and
  naming its owner.
* **The release workflow**, on all three runners, to the expected end above.
* **Locally, once per release**: ``bash scripts/build.sh`` green from a clean
  ``_build/``, and the whole of ``bash scripts/verify-all-gates.sh`` green.
  These are the full build and every gate's falsifiability control; together
  they take about four hours on this host (``STATUS.rst``), so by the owner's
  standing build-economy rule they are run **once at a release, or at a
  phase's exit gate, by the main orchestrator or the maintainer** -- not for
  every change (``CONTRIBUTING.rst``, *Before you report a unit done*;
  :doc:`testing`).
* **The documentation build Read the Docs runs**, below.

.. _dev-releasing-readthedocs:

The documentation build Read the Docs runs
==========================================

``.readthedocs.yaml`` asks for Ubuntu 24.04, Python 3.11, exactly
``docs/requirements.txt`` (the full pinned closure, Sphinx 9.0.4), the
``html`` builder on ``docs/conf.py``, and ``fail_on_warning: true`` -- the
``-W`` half of ``R-DOC-05``; the ``-n`` half is ``nitpicky = True`` in
``docs/conf.py``, because the configuration file has no key for it. The page
generators run inside that build (``conf.py``'s ``builder-inited`` handlers,
standard library only, since a Read the Docs build has no JDK), so a fresh
clone with no ``docs/_generated/`` must build.

**What has been verified, and how** (Phase 16 unit 13, 2026-12-04, on this
Linux host): a fresh ``git clone`` of the repository, a new virtualenv from
the host's Python 3.11.2 with exactly the pinned requirements (its ``pip
freeze`` equal to them, line for line), and the build that configuration
describes, run from ``docs/`` with an empty environment::

    python3.11 -m venv RTD-VENV
    RTD-VENV/bin/pip install -r docs/requirements.txt
    git clone <repository> CLONE
    cd CLONE/docs
    env -i PATH=/usr/bin:/bin HOME="$HOME" RTD-VENV/bin/python -m sphinx \
        -T -W --keep-going -b html -d _build/doctrees -D language=en \
        . OUT/html

It ends ``build succeeded.`` and exits 0, in about 15 seconds. ``-W
--keep-going`` is what ``fail_on_warning`` means (the configuration reference
linked from ``.readthedocs.yaml``); ``-b html`` and the source directory are
the ``builder`` and ``configuration`` keys; ``-T`` (full tracebacks), ``-d`` and
``-D language=en`` change no warning. The exact command line the hosted
service runs is not stated in its documentation and has not been seen, which
is one more reason the hosted build stays unverified (below).
``scripts/ci/docs-build.sh`` runs the same tree with ``sphinx-build -n -W -b
html docs docs/_build/html``, the command ``R-DOC-05`` fixes.

**What has not been verified: the hosted build.** No Read the Docs project is
connected to the repository, so ``AC-DOC-01``'s "Read the Docs builds
successfully" is **unverified**. Connecting one -- an account on Read the
Docs and the repository imported -- is the owner's step; no agent creates an
account anywhere.

.. _dev-releasing-people:

What only a person can do
=========================

These are the owner's. None of them is done by the workflow, and none is
recorded here as done:

* **The six UX-validation activities** (``AC-UX-01`` .. ``AC-UX-06``): domain
  and task analysis with an experienced Comet user, a heuristic evaluation
  with its defects triaged, a cognitive walkthrough of the primary workflow,
  a usability test with a routine proteomics user and one with an advanced
  Comet user, and a keyboard-only and accessibility review -- each held,
  recorded and its findings triaged (Phase 16 exit gate item 6).
* **Real installs on clean Mac and Windows machines** (and Linux): a person
  installs only CometGUI on a clean supported computer and completes the
  Definition of Done workflow (exit gate item 3). A hosted runner is a fresh
  machine with the image's own software: it is evidence for the automated
  half -- install, first start, locale, clean stop, uninstall, Tier B -- not
  for a user's computer, and not for what Gatekeeper or SmartScreen show a
  user opening an unsigned package.
* **The licence audit's sign-off** (``AC-REL-03``, exit gate item 4): every
  bundled and transitive component, managed tool and data file, with its
  source, licence and attribution, and the source offer GPL-3.0 requires.
  The audit is :doc:`licence_audit`, prepared and left unsigned; its
  *What the owner must do* lists the decisions it needs first.
* **``D-001`` confirmed** before any public redistribution (``AC-REL-02``,
  exit gate item 5; ``DECISIONS.rst``).
* **Connecting Read the Docs**, and reading its first build (above).
* **Marking the CI checks required** on the default branch, so a pull request
  cannot merge with the pipeline red.
* **Signing and publishing decisions**: whether to obtain the certificates and
  credentials above, and the change that keeps or publishes the artefacts.
* **Creating the tag and the GitHub release**, with the three platforms'
  artefacts, ``SHA256SUMS`` and SBOMs from the one qualified run, and the
  release notes (:doc:`/release_notes`).

.. _dev-release-checklist:

The release checklist
=====================

Follow it in order; a step that is not green stops the release.

#. **Choose the commit and the version.** Set the version in the parent
   ``pom.xml`` (three numbers, no suffix) if it changes, and write the
   release's entry in ``docs/release_notes.rst``: what changed, and any change
   to the managed tool versions or the Percolator versions offered.
#. **Confirm no decision is open** that blocks the release
   (``DECISIONS.rst``; ``STATUS.rst``), ``D-001`` included.
#. **Push the commit and read the pull-request pipeline** at it: the ``gate``
   job and every ``mutation`` piece green, the dependency scan among them.
#. **Read the nightly pipeline** at that commit: every real job green, the
   link check and the manifest verification included; every stub exiting 70
   and naming its owner.
#. **Run the full local build and gate suite once**: ``bash scripts/build.sh``
   from a clean ``_build/``, then ``bash scripts/verify-all-gates.sh``, both
   green; keep their logs.
#. **Build the documentation the way Read the Docs will**
   (:ref:`dev-releasing-readthedocs`) from a fresh clone of the commit: exit
   0, ``build succeeded.``.
#. **Run the release workflow** on the commit and read each of the three
   jobs' logs, not just their colour: every step green to the expected end
   (Linux to *Sign and notarise*; Windows and macOS to *No-XML compatibility
   end-to-end*), each exiting 70 with its own words and nothing earlier red.
   Check in the logs that the ``release-checksums.sh`` verification passed and
   the SBOM was validated on each.
#. **The human activities are recorded**: the six UX activities with their
   findings triaged; the clean-machine installs on Mac and Windows (and
   Linux) completing the Definition of Done workflow; the licence audit
   signed.
#. **The traceability report shows every** ``AC-`` **tested or carrying a
   recorded human sign-off** (``AC-DOC-02``), and no release-critical test is
   quarantined (``scripts/ci/quarantine.toml``).
#. **Decide signing**: either obtain the certificates and add the signing
   step deliberately, or release unsigned, as the user pages already say.
#. **Gather the artefacts** of that one qualified run -- the three release
   directories, each with its ``SHA256SUMS`` and SBOM -- by the means the
   owner chose (:ref:`dev-releasing-artefacts`), and check each
   ``SHA256SUMS`` again after the move (``sha256sum -c`` or ``shasum -a 256
   -c``).
#. **Create the tag and the GitHub release** from that commit, attach the
   artefacts, ``SHA256SUMS`` files and SBOMs, and paste the release notes.
   The release page and the release notes carry the source offer GPL-3.0
   requires, in the words of :ref:`dev-licence-audit-source-offer`.
#. **Connect Read the Docs** if it is not, build the tag there, and read the
   build's log: ``AC-DOC-01`` is proved only then.
#. **Update** ``STATUS.rst`` **and** ``docs/release_notes.rst`` with the date
   and anything the release itself changed.
