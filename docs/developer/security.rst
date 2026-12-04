.. _dev-security:

========
Security
========

The project's security rules in one place, with the code and the records that
carry each. The detail lives on the page that owns each part; this page says
what holds and where to look. It describes only what the code and the
committed records do -- what a release would still need (signing,
notarisation) is on :doc:`releasing`.

.. contents:: Contents
   :local:
   :depth: 1

Derived source keeps its upstream notices (``R-SEC-01``)
========================================================

``D-001`` made CometGUI a GPL-3.0 derivative of ``Noble-Lab/CasanovoGUI``.
``R-SEC-01`` requires every file derived from it to keep its upstream
copyright notices and record its derivation, **enforced by the build**. A
file is derived if and only if its path holds a ``/derived/`` segment; the
build runs a second Spotless header execution
(``config/license/java-header-derived.txt``) and a second Checkstyle rule set
(``config/checkstyle/checkstyle-derived.xml``) over exactly those files, and
each rule set rejects the other's header, so a derived file without its
upstream attribution or its per-file derivation record fails the build, and
so does a derivation claimed by a file that is not derived. The
wiring, and the derived files that exist today, are in
:doc:`architecture` (*The derived-file regime*); what to do when adding one is
``CONTRIBUTING.rst``, *Files derived from CasanovoGUI*.
``bash scripts/verify-quality-gates.sh`` shows each of these checks failing on
the defect it exists to catch (a derived file with the ordinary header, one
with no derivation record, a derivation claimed by a file that is not
derived, a derived file that no check would read). The licence audit of every
bundled and transitive component (``AC-REL-03``) is a separate, human-signed
record.

Downloads verified before anything runs (``R-SEC-02``)
======================================================

Every tool CometGUI installs is a pinned record in ``manifests/tools.json``:
an ``https`` URL, the size, the SHA-256 and the MD5. **SHA-256 is the only
integrity authority**; MD5 is recorded for provenance and decides nothing in
either direction (``org.cometgui.install.verify``: ``ArtefactVerifier``,
``VerificationOutcome``).

* ``VerifiedDownloader`` refuses to hand over a download whose SHA-256 is not
  the pinned one, deleting the file first; the installer's step 2, ``VERIFY_SHA256``, **hashes the file again** rather
  than believe the digest the download reported
  (``InstallPipeline.verifySha256``). A mismatch stops the install before
  extraction.
* A resumed download that fails its checksum is discarded and restarted from
  zero, because the asset host ignores ``If-Range`` and would otherwise splice
  two files (:doc:`tool_registry`, the download rules).
* The first time a tool's code runs is the probe, step 6, on the **staged**
  copy -- after the checksum, the expected layout and the executable bit, and
  before anything reaches the tool cache (``ToolProbe``). "Verified before
  launch" is a property of the order of the steps, not of anything a probe
  remembers to do.
* At step 4, ``VERIFY_EXPECTED_LAYOUT``, every path the manifest names must
  be present, and every member it pins a digest for is hashed and compared.

How the eight install steps run, and what each refuses, is in
:doc:`tool_registry`. The manifest itself is checked against upstream by the
nightly and release ``manifest-verify`` step (:ref:`dev-manifest-verify`).

Archive extraction (``R-SEC-05``)
=================================

Extraction is implemented once, in ``org.cometgui.install.archive``.
``ArtefactExtractor`` is the only entry point and chooses the reader from the
manifest's declared kind, never from a URL suffix; ``ExtractionGuard`` is the
only class that puts a file on disk, and a structural test
(``GuardBypassStructureTest``) reads the compiled classes to prove no reader
can create, write, link, copy or delete a file. Every kind -- zip, tar,
``.deb`` and ``.pkg`` payloads -- gets the same checks: path traversal,
absolute paths, unsafe symbolic links, and decompression bombs by ratio, by
absolute size and by entry count (``ExtractionLimits``). A truncated archive is
refused, and a payload compressed with anything but gzip or zlib is refused by
name. A ``.pkg``'s XML table of contents is parsed with ``DOCTYPE`` refused,
external entities not expanded, XInclude off and secure processing on, forced
onto the factory and tested as such. No installer is ever executed; payloads
are read. Detail: :doc:`tool_registry`, *Extraction, and the guards that apply
to every kind*.

Project-built binaries (``R-SEC-06``)
=====================================

None exist. ``D-002`` option C means CometGUI downloads upstream's own
artefacts and builds none, so ``R-SEC-06`` is vacuously satisfied
(:doc:`tool_registry`).

Processes
=========

Processes are started with argument arrays, never a shell string, and only
through ``ProcessService`` (``org.cometgui.tools.process``); the architecture
suite fails any ``ProcessBuilder`` or ``Runtime.exec`` elsewhere
(:doc:`architecture`). On Windows, ``NarrowCommandLineGuard`` refuses to start
a tool whose command line holds a character the code page would replace,
because the tool could then open a different file from the one named
(:ref:`known-limitations-windows-letters`).

Credentials and upload (``R-SEC-03``, ``R-SEC-04``)
===================================================

The only credential the application holds is a Limelight submit-import key.
How it is handled, in brief (the detail, with the tests, is in
:ref:`dev-limelight-integration`):

* **One way in.** ``org.cometgui.domain.secrets.SessionSecrets.admit`` is the
  only way to make a ``Credential``; it registers the value with the session's
  redactor before it returns, and a ``Credential`` prints nothing of itself.
  The key is typed into a password field bound to nothing and emptied as soon
  as it is handed over.
* **Never on an argument array, in a URL, a log, the provenance record, the
  event log or an export.** The upload is an in-JVM client; the key travels only in
  the protocol's request bodies and file-parameters header, over ``https`` --
  plain ``http`` is accepted only to loopback. Redirects are never followed.
  Server messages are redacted with the key registered.
* **Redaction lives inside the writers.** ``SecretRedactor`` and
  ``SecretRegistry`` (``org.cometgui.domain.secrets``) are the one rule set,
  shared by the process service and every provenance writer; each writer takes
  a redactor as a constructor argument and has no overload without one, so a
  field added later cannot open a new leak path
  (:ref:`dev-provenance-schema-redaction`).
* **Kept between uses** only where it can be done without exposing it: the
  Linux Secret Service through ``secret-tool`` with the secret on standard
  input, where installed and answering (``SecretToolCredentialStore``; proved
  only against a scripted stand-in); otherwise, and on macOS and Windows, in
  memory for the session (``CredentialStores``, ``SessionCredentialStore``).
  Never in a file under a project.
* **Upload only on an explicit action** (``R-SEC-04``): no engine step plans
  one; ``LimelightUploads`` sends only on a single-use confirmation made from
  the destination the interface showed; architecture rules confine the client
  to that service and forbid product code from setting or choosing a proxy.
* **Tests cannot reach a real server**: every test JVM that can upload routes
  non-loopback HTTP(S) into a loopback sinkhole (``LoopbackGuard``), and a
  catch fails the test. Every upload in every test goes to the local fake
  (``D-007``).
* **Gate 7 is proved by search**: after converting, uploading and exporting, a
  seeded key is searched for, in every form, in every file under the project
  and the tool cache, every file written during the test under the temporary
  and home directories, the window's texts and the console.
* **No credential in any workflow.** ``scripts/ci/check-workflows.py`` fails
  any workflow file holding a ``secrets.`` reference, ``GITHUB_TOKEN``,
  ``id-token``, a write permission, ``gh release``, ``git push`` or
  ``git remote``, so the nightly Limelight sandbox step stays unconfigured
  until the owner decides how a key would reach it.

The dependency scan and its allowlist
=====================================

``scripts/ci/dependency-scan.sh`` (the scan is ``dependency-scan.py``) reads
the CycloneDX SBOM that ``scripts/ci/sbom.sh`` generates from the Maven reactor
and queries OSV (``https://api.osv.dev``). It runs in the pull-request
pipeline's ``gate`` job, after the SBOM step. It has **no offline mode**: an
unreachable OSV fails the step ("SCAN DID NOT RUN", exit 4) rather than
passing it. ``--self-test`` shows it failing on a known-vulnerable fixture, an
unreachable endpoint, a dead proxy, an endpoint that answers 200 with an
all-clear lie, malformed answers, every kind of bad allowlist entry and an
empty SBOM; ``scripts/verify-all-gates.sh --only depscan`` runs it.

The allowlist, ``scripts/ci/security/allowlist.json``, is **empty, which is
its correct state**. An entry accepts a known vulnerability into the shipped
product, so it is a reviewed change to that file, never a command-line flag:
each needs the advisory identifier, the package, a reason specific enough to
act on, and the date; an optional ``review_by`` date expires it; an entry that
matches no finding fails the scan, because a stale acceptance is a place for a
real finding to hide.

The SBOM is validated against the POMs (``scripts/ci/sbom_verify.py``) in both
pipelines and ships with each release's artefacts (:doc:`releasing`). It lists
what CometGUI is built from; the scientific tools it downloads at run time are
pinned in ``manifests/tools.json`` instead.

No test bridge in a release (``R-TEST-06``)
===========================================

The test bridge that drives the GUI in end-to-end tests must never ship.
``scripts/ci/release-no-test-bridge.sh`` runs ``scripts/ci/no_test_bridge.py``
over the packaged application image in the release workflow: every file name,
every JAR and nested JAR entry and manifest (an agent's ``Premain-Class`` and
the like), every loose class, every class in the bundled runtime's module
image (listed with the project JDK's ``jimage``), and every text file -- the
launcher configuration first -- for the bridge's attach option. A class in a
test-framework or bridge package, any class compiled from a ``src/test/java``
source, or the ``D-007`` fake Limelight server is a finding. An inspection
that looked at nothing (no JAR, no class, no launcher configuration, no
runtime module) is refused rather than reported clean. Detail:
:ref:`dev-e2e-no-bridge`.
