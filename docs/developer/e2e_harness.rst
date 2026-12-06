.. _dev-e2e-harness:

==================
End-to-end harness
==================

This page is for a developer who has to run, extend or debug CometGUI's
end-to-end tier: the application driven the way a scientist drives it, with
real Comet, Percolator, PDV and the Limelight converter, and with every claim
the application makes checked by test-owned code reading the files on disk.
It was written by Phase 14 (``phases/PHASE-14-e2e.rst``); the design decisions
it cites as ``P14-n`` and the findings it cites as ``En`` are recorded in
``handoffs/PHASE-14-worklog.rst``.

Everything here was built and run on one Linux x86-64 host. Nothing has been
executed on macOS or Windows; see :ref:`dev-e2e-gaps`.

.. contents:: Contents
   :depth: 2
   :local:

.. _dev-e2e-tiers:

The two tiers, and why both
===========================

``specification.rst``, *End-to-end harness: two tiers*, makes both mandatory,
because an in-process robot and a packaged application are different things.

Tier A -- the assembled application, in-process
   The real ``CometGuiApplication`` runs inside the test JVM over a brand-new
   home and an empty tool cache, driven through the GUI driver. In-process
   access makes waiting on observable state and independent recomputation
   practical, so Tier A carries the detailed scenario assertions.
   Classes: ``org.cometgui.app.e2e.tiera.TierACanonicalScenarioTest`` and
   ``TierANoXmlScenarioTest``.

Tier B -- the packaged artefact, out of process
   The exact archive ``scripts/package/build-app-image.sh`` built is
   installed read-only outside the repository and its launcher
   (``bin/CometGUI``, which execs jpackage's unmodified native launcher;
   :ref:`dev-e2e-launcher-locale`) is started as a separate process, with a
   fresh home, no ``java``
   on ``PATH`` and ``JAVA_HOME`` unset. A test-only loopback bridge drives it.
   Tier B proves that *packaging* did not break the product: the bundled
   runtime starts, tools download into the installed application's home, a
   complete run succeeds, provenance is written, and the install tree is not
   written to. Classes: ``org.cometgui.app.e2e.tierb.TierBCanonicalScenarioTest``,
   ``TierBNoXmlScenarioTest``, ``TierBLocaleControlTest`` and
   ``BridgeEndToEndTest``.

Both tiers run **the same scenario code** (:ref:`dev-e2e-one-driver`), and
neither calls ``WorkflowEngine.run()``: every action enters through the
controls a user operates (``R-TEST-05``).

Where the sources live
----------------------

``cometgui-app/src/test/java/org/cometgui/app/e2e/`` (P14-1: the phase
document's ``src/test/e2e/`` is read as "the end-to-end test tree", not a new
source root, which would need a new module and changes to the Spotless,
Checkstyle and census file sets):

.. list-table::
   :header-rows: 1
   :widths: 18 82

   * - Package
     - What it holds

   * - ``support``
     - ``@EndToEnd`` and ``EndToEndExtension`` (the opt-in and the locale
       assertion), ``RunnerLocale``, ``FreshHome``.
   * - ``oracle``
     - The independent readers and counters (:ref:`dev-e2e-oracles`), each
       with an ordinary unit test against hand-computed values.
   * - ``scenario``
     - ``CanonicalScenario``, ``DownstreamSteps``, ``NoXmlScenario`` and their
       helpers: tier-neutral steps that touch no scene-graph node, no JavaFX
       thread and no product class.
   * - ``tiera``
     - Tier A's composition (``TierAApplication``) and its two scenario
       classes.
   * - ``tierb``
     - Tier B's composition (``TierBApplication``), the install and launch
       (``InstalledCometGui``, ``LaunchedCometGui``, ``PackagedDisplay``), the
       bridge client (``BridgeClient``, ``BridgedUiDriver``,
       ``BridgedChooserScript``, ``BridgeJar``) and its test classes.
   * - ``bridge``
     - The test-only Java agent that runs *inside* the packaged application
       (:ref:`dev-e2e-bridge`).

The wait primitive and the remotable driver interface are in
``org.cometgui.app.uidriver`` beside the existing drivers. There is no
``failure`` subpackage, although P14-1 named one: the failure-path tests live
in the modules whose behaviour they exercise (:ref:`dev-e2e-failure-paths`).

.. _dev-e2e-running:

Running it
==========

Prerequisites
-------------

Check them first; the preflight takes about two seconds and changes nothing::

    bash scripts/verify-e2e-gates.sh --preflight

It refuses to continue (exit 3) and names what is missing. What it needs:

* **A built tree**: ``tools/env.sh`` and a populated ``_build/m2repo``
  (``bash scripts/build.sh`` once). Every end-to-end Maven command runs
  offline (``-o``).
* **The test fixture directory**, gitignored, ``scratch/fixture-ci``: the
  two Crux K562 mzML files, fetched by SHA-256 and kept as served, and a copy
  of the committed trimmed FASTA (``fixtures/human-k562-subset/``). Make and
  verify it with ``bash scripts/fixtures/fetch-fixture.sh``
  (:ref:`dev-test-fixtures`). It is the one fixture, for local testing and CI
  alike (``D-006`` and ``D-018``, decided 2026-11-12); since Phase 16 unit 5d
  the tiers read it instead of the old local fixture and the whole proteome,
  which nothing reads any more. Since Phase 16 unit 7b four nightly jobs fetch
  it on a runner. No pull-request or nightly job runs either tier; the
  release job's Linux end-to-end steps run Tier B since Phase 16 unit 10a
  (:ref:`dev-e2e-ci`).
  ``RealSearch`` checks every file's SHA-256 before use; a missing or changed
  file fails the test, never skips it.
* **Other gitignored inputs**: ``scratch/percolator/3.09/run-percolator-3.09.sh``
  (Percolator 3.09 as a registered local binary, because there is no Linux
  managed build of 3.09; see :ref:`dev-version-capabilities`),
  ``scratch/phase05/artefacts/`` (the pinned Comet, Percolator and converter
  artefacts the ordinary failure-path tests and the smoke test read) and
  ``scratch/scientific-path/``. All three are made, each only if absent and
  from pinned upstream inputs by SHA-256, by
  ``scripts/fixtures/make-phase00-outputs.sh`` (the pull-request job's step
  ``scripts/ci/phase00-outputs.sh``): the launcher is the committed
  ``scripts/fixtures/run-percolator-3.09.sh``, installed with 3.09's
  upstream ``.rpm`` and CentOS 8.5's Boost 1.66 beside it; the mirror is every
  file ``manifests/tools.json`` records (Phase 16 unit 7d). The same script
  also builds ``scratch/phase05/stublib/libboost_filesystem.so.1.83.0``, the
  stub library ``RealBinaryProbeTest`` reads, from the committed
  ``scripts/fixtures/libboost-filesystem-stub.c`` with ``gcc``, held to the
  SHA-256 of this host's copy (unit 7d round 2;
  :ref:`on a runner <dev-test-fixtures-runner>`). In the pull-request job all of this runs
  in its Debian 12 container, as the unprivileged user ``cometgui``. The
  opt-in tiers run in no pull-request or nightly job; the release job's
  Linux end-to-end steps run ``make-phase00-outputs.sh`` themselves before Tier B
  (:ref:`dev-e2e-release-steps`).
* **The project-local display**: the X11 closure
  ``tools/x11-bookworm-20260829`` and the font stack
  ``tools/fontstack-bookworm-20260829``, plus the host's ``gcc`` to compile
  ``scripts/feasibility/gui-spike/xkbcomp-path-shim.c``. Both tiers draw real
  windows on a private Xvfb started through the process service
  (``ProjectXvfb``). The X11 closure is made by ``scripts/fetch-x11stack.sh``
  (the pull-request job's step ``scripts/ci/x11stack.sh``): the 139 Debian 12
  packages of ``scripts/feasibility/gui-spike/headed-x11-closure.tsv``, each
  by its SHA-256, extracted without root, only if the directory is absent.
  Since unit 7d round 2 they are fetched from ``snapshot.debian.org`` at the
  one timestamp in the ``@snapshot`` row of
  ``scripts/ci/debian-12-container.tsv`` (the manifest's ``deb.debian.org``
  URLs, rebased), so that a superseded version cannot vanish from under the
  pins. Since unit 7d round 3 the font stack (``scripts/fetch-fontstack.sh``)
  is fetched from the same snapshot at the same timestamp, by its fourteen
  unchanged pins, all checked before anything is written under ``tools/``.
  In the pull-request job, ``gcc`` and the
  other host programs come from that list, installed in the job's Debian 12
  container (:ref:`on a runner <dev-test-fixtures-runner>`).
* **Network to GitHub release hosts.** The scenarios install the four tools
  the way a user does, from the URLs ``manifests/tools.json`` pins, on
  ``github.com``, whose downloads redirect to ``*.githubusercontent.com``.
  Tier A's JVM may reach exactly those hosts and loopback (its
  ``LoopbackGuard`` sinks every other connection and fails the test); Tier B's
  packaged application downloads them itself. No Limelight server is ever
  contacted: every upload goes to the ``D-007`` fake on loopback.
* **A non-root user.** The Tier B install is made read-only, and permission
  bits refuse root nothing.

The opt-in
----------

Every end-to-end class carries ``@EndToEnd`` (P14-2). It runs only when the
JVM has ``-Dcometgui.e2e=true``. Without it the class is **skipped with a
stated reason** naming the property's value, which surefire records as
skipped -- not run, not passed. ``scripts/build.sh`` therefore never runs an
end-to-end scenario. The oracle unit tests and the bridge's unit tests are
ordinary and always run.

The locale, asserted rather than inherited
-------------------------------------------

Run every end-to-end command under ``LC_ALL=C.UTF-8``. This project's build
host exports no locale at all, and in that state the JVM's
``sun.jnu.encoding`` is ``ANSI_X3.4-1968``: ``Path.of`` throws on any
non-ASCII path, so the space-and-accent paths the specification's failure list
names could not be exercised. A runner that silently skipped them would report
green while losing exactly the coverage a scientist's machine needs.

So the harness does not trust the environment it was given (P14-9):

* ``@EndToEnd`` asserts ``sun.jnu.encoding`` is UTF-8 **before anything else
  in the class**, and *fails* -- never skips -- naming the encodings and the
  remedy. Tier B makes the same assertion (``RunnerLocale``) over the values
  the *launched* packaged process reports through the bridge.
* ``-Dsun.jnu.encoding=UTF-8`` is **inert** -- the JVM fixes the value from the
  process locale before system properties apply -- so it is not a remedy and
  is refused in the packaged launcher's configuration. Starting the packaged
  application in a UTF-8 locale is the Linux launcher's job since Phase 16
  unit 8 (:ref:`dev-e2e-launcher-locale`); the harness still exports one,
  and still asserts it.
* ``scripts/verify-e2e-gates.sh`` exports ``LC_ALL`` and ``LANG`` itself and
  shows both assertions failing with no locale (controls L and B; B's through
  jpackage's native launcher, which starts the JVM in whatever locale it is
  given, while the same class shows the installed launcher repairing it). For its
  locale control it sets ``PYTHONCOERCECLOCALE=0``, because Python's PEP 538
  would otherwise coerce a C locale to ``C.UTF-8`` for its child processes.
* An end-to-end class must not build a ``Path`` in a static initialiser: that
  runs before the extension, and a non-ASCII path there fails with
  ``InvalidPathException`` instead of the locale diagnostic.

One class at a time
-------------------

Tier A, each scenario on its own::

    LC_ALL=C.UTF-8 mvn -B -o -pl cometgui-app -am test -Dtest=TierACanonicalScenarioTest \
        -Dsurefire.failIfNoSpecifiedTests=false -Dcometgui.e2e=true
    LC_ALL=C.UTF-8 mvn -B -o -pl cometgui-app -am test -Dtest=TierANoXmlScenarioTest \
        -Dsurefire.failIfNoSpecifiedTests=false -Dcometgui.e2e=true

Tier B needs the packaged archive first (:ref:`dev-e2e-packaging`); each class
installs it fresh and removes it afterwards::

    bash scripts/package/build-app-image.sh
    LC_ALL=C.UTF-8 mvn -B -o -pl cometgui-app -am test -Dtest=TierBCanonicalScenarioTest \
        -Dsurefire.failIfNoSpecifiedTests=false -Dcometgui.e2e=true

``TierBNoXmlScenarioTest``, ``TierBLocaleControlTest`` and
``BridgeEndToEndTest`` run the same way. The Tier B classes are
``@EnabledOnOs(LINUX)``: the Linux app-image is the only packaged artefact
built here.

The scenario steps are ordered test methods, each building on the last. Once a
step fails the remaining steps are skipped **naming the step that failed**,
rather than failing on the state it left. Read the first failure, not the
last.

Measured costs on the development host, from the unit sign-offs in the work
log: ``TierACanonicalScenarioTest`` 23 tests in about 73 s; the three Tier B
scenario classes together about 249 s; ``build-app-image.sh`` 24 s when the
reactor is already built. Every run downloads all four tools afresh from
GitHub, because every home is new.

The whole tier, graded
----------------------

``bash scripts/verify-e2e-gates.sh`` runs both tiers, the failure-path suite
and the injections, and grades all seven Phase 14 exit gate items; see
:ref:`dev-e2e-gate-harness`. It is also ``bash scripts/verify-all-gates.sh
--only e2e``. ``--help`` prints the full description of every control.

.. _dev-e2e-one-driver:

One driver, two tiers
=====================

Scenario logic is written once (P14-3), against
``org.cometgui.app.uidriver.RemotableUiDriver``: the part of ``FxUiDriver``
whose every argument and result is a ``String``, a ``boolean``, an ``int`` or a
``List<String>``. Controls are named by their stable identifiers
(``R-TEST-04``); actions are synthetic input, reads are scene-graph state on
the application thread; nothing calls a view-model or a controller.
``RemotableUiDriverShapeTest`` fails on a method with any other shape.

* **In Tier A** the implementation is one of the existing in-process drivers,
  ``TestFxUiDriver`` or ``RobotFxUiDriver``, which implement it through
  ``FxUiDriver``.
* **In Tier B** it is ``BridgedUiDriver``, which forwards each call over
  loopback to a ``RobotFxUiDriver`` running *inside* the packaged
  application. An ``AssertionError`` the far driver throws comes back with its
  message, so a remote failure reads as the in-process one would.

There is therefore no second implementation of what a click or a selection
means. File dialogs are answered through ``ChooserScript``: a
``ScriptedChooserScript`` over the composition root's file-chooser seam in
Tier A, a ``BridgedChooserScript`` over the bridge in Tier B.

**What a click waits for** (Phase 16 unit 16k, ruling 1 of tier 1's
``p16b-owner-1206``). ``RobotFxUiDriver.clickOn`` aims on the application
thread, posts the robot's click, and then waits until the scene's own event
filter -- the one that records presses and releases for ``clickEvidence``
(unit 16d) -- has received the release that click produced: one more release
than the scene had received when the click was posted. Only then does it take
its barrier, so a read on the next line sees what the click did. The wait is
bounded by ``RobotFxUiDriver.CLICK_RELEASE_BOUND``, 5 s; when it runs out the
click fails with ``the release of the click on #ID was not received by the
scene within 5 s``, followed by 16d's evidence. It is **never a retry**: the
click is not made again, and no other wait is lengthened. It waits on the
harness's own input event, never on the product's response to it. It applies
on every platform. Under Monocle (Tier A and the GUI tests) the robot queues
the release on the application thread ahead of the barrier, so the wait ends
as soon as that thread reaches it. Where
the robot's input goes through a display or window server (Tier B: Xvfb,
the Windows desktop, macOS's window server) the release arrives when that
server delivers it, and the wait is however long that takes. It exists for
macOS: release runs 14 and 15 read ``#nav-tool-manager`` unselected
at Tier B's ``#launch``, and 16d's evidence was added to tell which cause it
was. 16d's evidence now ends with how long after the click was posted its
release was received. A latch carries the wait, not a poll, so it has no sleep
for ``check-no-fixed-sleep.sh`` to find. ``BridgedUiDriver`` adds nothing:
Tier B's click is this same method, run inside the packaged application.
``TestFxUiDriver`` does not wait this way. It runs only in the in-process GUI
tests under Monocle, never through a window server, and TestFX's own robot
waits for the application thread after each press and each release.
``ClickReleaseUiTest`` proves the wait with a stand-in for a late window
server: a filter on the window holds the release and hands it on 30 pulses
later. With the wait taken out of ``clickOn``, the toggle reads unselected,
which is the shape of the macOS red. A release that never arrives fails the
click in 5 s plus at most 2 s, after one press.

**Adding a step.** Write it in ``e2e.scenario`` against ``RemotableUiDriver``
and ``ChooserScript`` only. If it needs a driver operation that does not
exist, add it to ``RemotableUiDriver`` under the rules in that interface's
Javadoc (implemented once in ``AbstractFxUiDriver``, proved against the real
application through both drivers -- ``RemotableDriverUiTest`` -- before
anything relies on it). Unit 2 added ``isSelected`` that way. Never give a
scenario a path constant: every path comes from ``ScenarioLayout``.

.. _dev-e2e-tier-a:

Tier A's composition and its seams
==================================

``TierAApplication`` builds the real ``CometGuiApplication`` with
``RunWiring.Setup.forThisApplication`` and a production
``ApplicationServices`` (P14-4). The Tool Manager, the installer, the process
service and the workflow are the product's own; no tool is staged or
mirrored and no product class is replaced. Exactly these are test-supplied:

#. **The environment.** ``FreshHome.services()`` is
   ``ApplicationServices.forThisHost()`` with an ``EnvironmentReader`` -- the
   product's own domain port -- that answers ``user.home``, ``HOME``,
   ``XDG_DATA_HOME`` and ``APPDATA`` with the fresh home and ``DISPLAY`` with
   the project Xvfb, and delegates everything else. This matters doubly here:
   ``cometgui-app``'s surefire sets the test JVM's own ``XDG_DATA_HOME`` to the
   font stack under ``tools/``, so an application left to read the process
   environment would put its tool cache there.
#. **The file chooser.** The composition root's
   ``Function<Supplier<Window>, FileChooserPort>`` is a ``ScriptedChooser``.
   The specification names "the file chooser abstraction and its test
   injection" as a GUI-test requirement.
#. **PDV's display environment** -- a third seam where P14-4 named two, and
   stated as such. The product's ``PdvDisplay.fromHost`` passes PDV only
   ``DISPLAY`` and ``XAUTHORITY``; this host has no system ``libX11``, so the
   JVM PDV runs on cannot load ``libawt_xawt.so``. Tier A supplies
   ``PdvDisplay.fromHost`` over the application's environment plus the project
   closures' library and fontconfig locations, through ``RunWiring.Setup``
   built from ``forThisApplication``'s own parts. A real Linux desktop has the
   library. See E6 in :ref:`dev-e2e-gaps`.

``FreshHome`` creates ``<parent>/<segment>/home/`` with ``.local/share`` and
``AppData/Roaming`` beneath it; the segment can carry a space and an accented
letter. It does **not** create the application data directory: on a fresh
home that does not exist until the application makes it.
``assertNoToolPresent()`` walks the whole home, by the test's own rule for
where the data directory is, and never asks the product's Tool Manager.

**Restart.** ``Application.launch`` runs once per JVM, so step 29 stops the
first application through its own ``stop()`` (which releases the project
lock), then builds a new ``CometGuiApplication`` over a new composition root
from the same home, in the same JVM. Tier B's restart is a new process.

.. _dev-e2e-scenarios:

The scenarios
=============

The canonical scenario
----------------------

``CanonicalScenario`` and ``DownstreamSteps`` follow ``specification.rst``,
*Canonical E2E scenario*, steps 1 to 30, with these departures, each recorded
in the work log:

* **Tools are installed in the Tool Manager, not on Run** (P14-5, E1). The
  product requires Comet and Percolator to be installed in the Tool Manager
  section before Run; the scenario installs them there from an empty cache and
  asserts the download, checksum and probe states. PDV and the converter do
  install automatically on first use, and the scenario asserts they were
  absent before.
* **The project is the default project** (P14-6, E2). The product has no
  project chooser; step 5 uses ``projects/default``, created by the first run,
  and "reopen" is the relaunched application reopening it.
* **Step 10 leaves** ``num_output_lines`` **at Comet's default of 5**, and
  asserts it is untouched. Until Phase 16 unit 4d it set 1 (E5): with five
  results Comet lists one candidate twice for two spectra of this fixture and
  the pinned converter refused the run. Since specification revision 22 the
  product leaves such a repeated row out of the merged PIN and gives the
  converter a copy of Comet's pepXML without it (``R-CMT-06``), so the
  scenario runs and converts at the default. Step 19 holds the merged PIN to
  its sources' rows less the repeats it finds itself (``PinRepeats``) and
  requires the run to have recorded exactly those.
* **An added boundary step**, ``inclusiveCutoff``. The specification's own
  cutoffs (0.01, 0.005, 0.02) hit no q-value in this run exactly, so ``<=``
  turned into ``<`` passes them; the step filters at a cutoff equal to a
  q-value present in the file, which is what catches that defect.
* **Tier B splits step 25** into "PDV launched" and "PDV drew". On this host
  only the first is proved (E6).

Numbers from the Tier A run with top-1 output (Phase 14 unit 3, before unit
4d returned the scenario to Comet's default, and against the whole proteome,
before Phase 16 unit 5d; a dated record, not taken again): merged PIN rows equal the
summed rows of its sources; 1201 target PSMs, 1053 at q <= 0.01; Limelight
XML about 3.5 MB, schema-valid, 1201 PSMs; 28 declared files recomputed; the
submit key absent from 269 files in 15 encodings.

The no-XML scenario
-------------------

``NoXmlScenario`` reuses the canonical steps and follows *Second E2E
scenario: Percolator without XML*: Percolator 3.09 registered through the UI
as a local binary, a run, standard viewing, the Limelight explanation shown
before any conversion is attempted, the compatible rerun installing 3.07.1 only
after the explicit action, Comet not rerun, XML, conversion, and both
Percolator executions in provenance with distinct versions, checksums and
commands. The specification's other branch -- no managed XML-capable build for
the platform, so the UI offers local-binary registration -- is Phase 12's
``LimelightRerunUiTest``, not this scenario.

.. _dev-e2e-oracles:

Independent oracles
===================

A number the application shows is compared with one the application did not
compute (P14-7). The classes in ``e2e.oracle`` -- ``CometParamsFile``,
``PinFile``, ``QValueCounts``, ``PercolatorWeights``, ``BestTargetPsm``,
``LimelightXml``, ``FigureImage``, ``DirectorySnapshot`` -- use the JDK alone
and import nothing from ``org.cometgui`` outside the test tree; the two test
helpers they build on, ``OwnDigests`` (a ``MessageDigest`` loop) and
``IndependentCounts``, import nothing from it either. Each is proved by an
ordinary unit test whose expected values were worked out by hand and typed in,
so a reader that agreed with the product on a wrong answer would still be
caught.

**"Comet was not rerun"** is proved from disk first: the first run's Comet
outputs unchanged by bytes, inode and mtime (``DirectorySnapshot``), and no new
pepXML or PIN anywhere under the project. Only then is it cross-checked
against the product's own records. The product's records alone are never the
proof. Control 3i of the gate harness shows the disk assertion catching a
rerun that merely touches an mtime.

.. _dev-e2e-waiting:

Waiting without fixed sleeps
============================

``org.cometgui.app.uidriver.Await`` is the one way an end-to-end or GUI test
waits for a fact no event announces (P14-8): it observes a value until a
condition holds or a bound passes, evaluating before the first pause and after
every pause, and fails naming what was awaited, the bound, how many times it
looked and **the last value it saw**. The bound is a deadlock detector, not a
timing assumption. ``RunningApplication`` waits through it. Where an event
exists (a listener, a latch, a future), use the event instead.

``Await.pause`` is the only timed pause permitted. The check::

    bash scripts/e2e/check-no-fixed-sleep.sh
    bash scripts/e2e/check-no-fixed-sleep.sh --self-test

reads the **compiled** classes of ``org.cometgui.app.e2e`` and
``org.cometgui.app.uidriver`` and every ``cometgui-app`` test class they
reference, with ``javap`` -- so a static import, a method reference or a helper
cannot hide a call -- and scans their sources too. It fails on
``Thread.sleep``, ``TimeUnit.sleep``, ``LockSupport.park*``, ``Object.wait``,
a timed ``Thread.join``, TestFX's sleeps and ``WaitForAsyncUtils``, and the
timed-delay equivalents (``Timer.schedule``, a scheduled executor,
``CompletableFuture.delayedExecutor``, ``PauseTransition``), permitting the
one call in ``Await.pause`` by class *and* method, never by file. It needs
compiled test classes (``mvn -B -o -pl cometgui-app test-compile``); missing
or stale ones are exit 2, not a pass. At Phase 16 unit 16k it scanned 171
classes in about 3 s. ``--self-test`` injects each form into a copy and
requires it rejected.

The robot driver's click waits on a latch for its own release (see
:ref:`dev-e2e-one-driver`), so it has no pause for the check to find.
``ClickReleaseUiTest`` contains one timed thing, and it is not a wait. Its
stand-in for a late window server hands a held release on 30 pulses later,
through an ``AnimationTimer``. That timer models the server's lateness: no
thread waits on it. The test passes at any pulse rate at which 30 pulses take
less than the 5 s bound, because the click waits for the release itself.

.. _dev-e2e-bridge:

The test bridge
===============

Tier B needs to drive a packaged application in another process. P14-11 chose
a **test-only Java agent attached at launch to the unmodified installed
image**, after measurement showed the jpackage launcher's JVM reads
``JAVA_TOOL_OPTIONS`` (it prints ``Picked up JAVA_TOOL_OPTIONS``;
``JDK_JAVA_OPTIONS`` is ignored by that launcher). No test-enabled image is
built, and nothing in the packaged artefact names the bridge.

``bash scripts/e2e/build-bridge.sh`` jars it from ``cometgui-app``'s compiled
**test** classes into ``_build/e2e/bridge/cometgui-e2e-bridge.jar``
(``BridgeJar`` builds the same jar from the classes the test JVM is running,
through ``--classes`` and ``--class-path``). It holds the agent, the
``uidriver`` package with ``RobotFxUiDriver`` (not the TestFX driver) and
JUnit's assertion classes, and nothing else; the script lists the jar
afterwards and fails if it holds a product class or TestFX. ``LaunchedCometGui``
starts the installed ``bin/CometGUI`` through the process service with::

    JAVA_TOOL_OPTIONS=-javaagent:<bridge jar>=port-file=<port file>

That variable is split on whitespace, so neither path may contain any; the
fresh home with its space and accent is not in it.

What the agent does, and refuses:

* **Inert in any other JVM.** The product starts child JVMs (the converter and
  PDV, from the bundled runtime's ``bin/java``), and an environment variable
  can reach them. The first thing ``BridgeAgent.premain`` does is decide from
  two system properties -- ``sun.java.command`` naming
  ``org.cometgui.app.bootstrap.CometGuiLauncher`` and ``jpackage.app-path``
  naming an executable called ``CometGUI`` -- whether this is the packaged
  launcher, and otherwise it returns: no transformer, thread, socket, file or
  output. ``BridgeEndToEndTest#childJvmIsUntouched`` proves it with the
  installed runtime's ``java -jar`` of the converter and the same
  ``JAVA_TOOL_OPTIONS``.
* **Loopback only.** ``BridgeServer`` binds ``127.0.0.1`` from its four bytes on
  an ephemeral port, re-checks after binding that the socket is on loopback,
  and drops any client whose peer is not.
* **A per-launch token.** 32 random bytes, written with the port and pid to an
  owner-only port file (moved into place atomically), compared in constant
  time; never in the environment, the command line or any output. A request
  without it, or with another, is refused and the connection closed. Owner-only
  is POSIX permissions where the file system has them; Windows' NTFS has none
  and refuses them as an initial attribute, which kept the bridge from ever
  writing its port file on the Windows runner (release run 10), so there the
  file is created plain, under the user's own temporary directory (Phase 16
  unit 10c round 3).
* **Nothing but the driver.** A request is a ``RemotableUiDriver`` method,
  executed by one ``RobotFxUiDriver`` inside the application, or one of five
  ``bridge.`` operations: await the window, report the environment (encodings,
  ``java.home``, the variables a test asserts on), and three for file dialogs.
  No view-model, port, workflow or product class is reachable, which is how it
  cannot bypass parameter serialisation, validation or orchestration
  (``R-TEST-06``).
* **The chooser rewrite.** ``DialogsTransformer`` rewrites only the three
  method bodies of ``FxFileChooser``'s native-dialog object (the nested class
  implementing ``FxFileChooser$Dialogs``) to hand the configured
  ``FileChooser`` and owner window to ``BridgeDialogs``, which returns what the
  test queued. ``FxFileChooser`` itself -- titles, filters, suggested names,
  what a cancelled dialog means -- runs as shipped. It cannot rewrite
  ``javafx.stage.FileChooser``, because in the packaged runtime
  ``javafx.graphics`` belongs to the platform class loader, which cannot see
  the agent. Every rewrite and every failure is reported over the bridge, so a
  test requires the rewrite before relying on it. It uses the JDK's
  ``java.lang.classfile`` API, so the agent carries no bytecode library.

Tier B stops the application the way a user does: ``WM_DELETE_WINDOW`` sent
from outside by ``scripts/package/x11_windows.py``, then the process's own exit
with status 0. On Windows and macOS ``scripts/package/desktop_windows.py``
does it with the release smokes' own code: the window's ``CloseMainWindow()``
(the close button, W7) or ``NSRunningApplication terminate`` (the Dock's
Quit, M8).

.. _dev-e2e-tierb-platforms:

Tier B on Windows and macOS
---------------------------

Phase 16 unit 10c made the one Tier B harness platform-general rather than
copying it; ``TierBPlatform`` (from ``os.name``) is the one fact each class
branches on, and on Linux every class does exactly what it did before.

.. list-table::
   :header-rows: 1
   :widths: 18 27 27 28

   * - Piece
     - Linux
     - Windows
     - macOS
   * - The artefact (``InstalledCometGui``)
     - the ``.tar.gz`` in ``_build/package/linux``, by ``install-archive.sh``,
       made read-only
     - the ``.msi`` in ``_build/package/windows/image``, by ``msiexec /i
       /qn INSTALLDIR=...``, removed by ``msiexec /x`` (as smoke W0, W11)
     - the ``.dmg`` in ``_build/package/macos/image``: ``hdiutil attach
       -readonly``, ``ditto`` of ``CometGUI.app``, detach (as M0); removed
       by deleting the bundle
   * - Launcher, ``java.home``, class path
     - ``bin/CometGUI`` (execs ``lib/CometGUI``), ``lib/runtime``,
       ``lib/app``
     - ``CometGUI.exe`` (it restarts itself as a child, in which the JVM
       runs), ``runtime``, ``app``
     - ``Contents/MacOS/CometGUI``, ``Contents/runtime/Contents/Home``,
       ``Contents/app``
   * - Display (``PackagedDisplay``)
     - the project Xvfb, X11 closure and font stack
     - the hosted runner's interactive desktop (smoke W5)
     - the hosted runner's window server (smoke M5)
   * - Work directory (``TierBTemporaryDirectory``,
       ``TierBPlatform.workDirectory``)
     - JUnit's ``@TempDir`` in ``java.io.tmpdir``, as before; its real path
     - as Linux
     - in the runner's ``RUNNER_TEMP`` (as the macOS smoke works), and
       refused unless the path is its own real path: macOS's
       ``/var/folders`` is reached through ``/var -> /private/var``, and a
       fresh home there has two names -- ``user.home`` comes from
       ``NSHomeDirectory()``, whose path standardizing can drop the
       ``/private`` that ``getcwd`` and ``java.home`` report. Release run 9's
       macOS launch step went red with the work there (Phase 16 unit 10c
       round 2; ``TierBPlatformTest`` holds the rule on Linux with a link)
   * - Launch environment
     - ``PATH=/usr/bin:/bin``, ``LC_ALL=C.UTF-8``, ``HOME``,
       ``XDG_DATA_HOME``, ``DISPLAY`` and the closure's variables
     - the smoke's (W1): ``SystemRoot`` and the runner's system variables,
       ``PATH`` of ``System32`` and ``SystemRoot``, ``APPDATA``,
       ``LOCALAPPDATA``, ``USERPROFILE`` under the fresh home
     - the smoke's (M1) without its decoy: ``PATH``, ``HOME`` and
       ``CFFIXED_USER_HOME`` the fresh home, no locale variable
   * - Locale each launch is held to
     - ``sun.jnu.encoding`` UTF-8
     - ``sun.jnu.encoding`` the ANSI code page (Cp1252 on the runner, W6a),
       ``file.encoding`` UTF-8, the fresh home's whole path encodable in
       the code page
     - ``sun.jnu.encoding`` UTF-8
   * - ``PATH`` the JVM reports
     - exactly the launcher's
     - exactly the launcher's, then ``;`` and the installation's ``app``
       directory: jpackage's launcher appends that entry when ``PATH`` lacks
       it (OpenJDK 25 ``AppLauncher::createJvmLauncher``) and the restarted
       child inherits it; release run 11 measured it
       (``TierBPlatform.windowsLauncherPathProblem``)
     - exactly the launcher's (``/usr/bin/java``, Apple's stub, is on it on
       every Mac, so "no java on ``PATH``" is not required there)
   * - The bridge jar (``BridgeJar``)
     - ``scripts/e2e/build-bridge.sh``
     - built in Java by the script's rules (the script is GNU bash 4 and
       coreutils); ``BridgeJarTest`` holds the two jars to the same classes,
       byte for byte, and the same manifest, on Linux
     - as Windows (macOS's ``/bin/bash`` is 3.2)
   * - Closing (``LaunchedCometGui``)
     - ``WM_DELETE_WINDOW`` by ``x11_windows.py``
     - ``CloseMainWindow()`` by ``desktop_windows.py``
     - ``NSRunningApplication terminate`` by ``desktop_windows.py``
   * - Step 25, PDV
     - the figure where the host has a system ``libX11``, else the E6
       assertions (``PdvOnThisHost``)
     - the figure, as Tier A
     - the figure, as Tier A
   * - Inputs
     - the fixture, in the fresh home
     - the fixture's spectra in the fresh home (under "protéomique run");
       the FASTA on a plain-letter path, because the product refuses a
       non-ASCII ``database_name`` on Windows before Comet starts (unit 10b)
     - the fixture, in the fresh home

The end-to-end precondition (``EndToEndExtension``) and ``FreshHome`` require
a UTF-8 ``sun.jnu.encoding`` of the test JVM on Linux and macOS; on Windows,
where no JVM's is UTF-8, that the code page carries the homes' accented name.
The no-XML class and the locale control stay Linux's (``@EnabledOnOs``
Linux): the first needs a Percolator 3.09 pinned only for Linux, the second
is about the Linux launcher script. What a release run has shown of each
platform is in :ref:`dev-e2e-release-steps`. In short: on Windows and macOS
the canonical class installed the release ``.msi`` and ``.dmg``, launched the
packaged application with the bridge and installed the tools (release run 12,
2026-12-03), then went red inside its ``install`` step on both; no Tier B
class has passed whole there, and Phase 16 unit 10c stopped at that point,
graded PARTIAL (:ref:`dev-e2e-gaps`).

.. _dev-e2e-no-bridge:

Proving the bridge never ships
------------------------------

``scripts/ci/release-no-test-bridge.sh`` (P14-12, ``AC-TST-12``; the release
pipeline's *Verify that no test bridge is present*) inspects a packaged
artefact::

    bash scripts/ci/release-no-test-bridge.sh              # the archive build-app-image.sh wrote
    bash scripts/ci/release-no-test-bridge.sh ARTEFACT     # a .tar.gz or an app-image
    bash scripts/ci/release-no-test-bridge.sh --self-test

It reads every JAR and nested JAR entry by entry, every manifest, every loose
class, the runtime's module image (with ``jimage``) and every text file, the
launcher configuration ``lib/app/*.cfg`` first. It fails on any class of
``org/cometgui/app/e2e/**`` or ``org/cometgui/app/uidriver/**``, any class
compiled from a ``*/src/test/java`` source of this repository, TestFX, Monocle,
JUnit and similar frameworks, the ``D-007`` fake; on a JAR whose manifest makes
it a Java agent or extends the boot class path; and on ``-javaagent``,
``-agentlib``, ``-agentpath``, ``-Xbootclasspath``, ``JAVA_TOOL_OPTIONS``, the
``cometgui.e2e`` flag or the bridge's names in any text. It reports how much it
inspected, and an artefact with no JAR, class, launcher configuration or
runtime module is exit 2: "found nothing" is never "looked at nothing". On the
current Linux archive it inspects 14 JARs, 1511 class entries, one launcher
configuration and 29 runtime modules holding 24 134 classes, in about 2 s
(about two minutes if it must build the archive first). It is a real step of
the release pipeline and is executed by the ``pipeline`` control.

Gate item 7 -- "the bridge-absence check fails when the bridge is deliberately
included in a build" -- is ``--self-test``: it builds nine bridge-included
variants and requires each rejected, and an empty image refused as
uninspected. On Windows the release ``.msi`` is unpacked by an
administrative install (``msiexec /a``) and on macOS the release ``.dmg`` is
attached read-only (``hdiutil attach -readonly``), and the application inside
is inspected with the inspector's Windows or macOS layout (Phase 16 unit 9).

.. _dev-e2e-packaging:

Packaging
=========

P14-10. The configuration is committed; the script adds only what a build
knows (the version from the build identity, the input directory, the main JAR,
the module list, the destination):

.. list-table::
   :header-rows: 1
   :widths: 38 62

   * - File
     - What it is

   * - ``packaging/jpackage/common.args``
     - Every platform: name, main class
       ``org.cometgui.app.bootstrap.CometGuiLauncher``,
       ``--jlink-options "--strip-debug --no-man-pages --no-header-files"``
       and the two ``--enable-native-access`` options.
   * - ``packaging/jpackage/linux.args``
     - ``--type app-image``. Executed here.
   * - ``packaging/linux/CometGUI.sh``
     - The Linux launcher, installed as ``CometGUI/bin/CometGUI`` in place of
       jpackage's native launcher, which moves to ``CometGUI/lib/CometGUI``
       (:ref:`dev-e2e-launcher-locale`).
   * - ``packaging/jpackage/macos.args``, ``windows.args``
     - ``dmg`` and ``msi`` configuration. **Never executed**: jpackage is not
       a cross-compiler and no such host exists here.
   * - ``packaging/runtime-modules.txt``
     - The runtime's root modules, each with its reason.

``bin/java`` **is kept.** Without ``--jlink-options`` jpackage strips native
commands and the bundled runtime has no ``java`` launcher
(:doc:`/feasibility/toolchain`); the product launches PDV and the converter
from ``java.home/bin/java``, so such an image installs, starts, and cannot run
either tool. Supplying the option replaces jpackage's defaults, so the value is
those defaults minus ``--strip-native-commands``.

**The runtime's modules** are ``java.se``, ``javafx.controls``,
``jdk.unsupported``, ``jdk.httpserver``, ``jdk.charsets``, ``jdk.localedata``
and ``jdk.zipfs`` (29 modules once jlink resolves them). The list covers the
two third-party JARs this runtime also runs, not only the application, and
deliberately leaves out ``jdk.jdi`` (and with it ``jdk.attach`` and
``jdk.jdwp.agent``). ``java.instrument`` is present through ``java.se``, which
is what lets Tier B attach its agent; it was not added for the tests.
``build-app-image.sh`` checks that every module ``jdeps`` finds for the
application is present, but **not** what the two tools need: a unit 7
injection that dropped ``java.logging`` passed the build and was caught only
by Tier B.

``-Dsun.jnu.encoding`` **is refused** in the launcher configuration: it is
inert (see the locale section above). The launcher starts the JVM in a UTF-8
locale instead:

.. _dev-e2e-launcher-locale:

The launcher's locale
---------------------

Phase 16 unit 8; ``STATUS.rst``, *Risks currently live*, item 1. The JVM takes
``sun.jnu.encoding`` from the C library's locale, which the environment selects
(``LC_ALL``, then ``LC_CTYPE``, then ``LANG``) before any Java option applies;
with no UTF-8 locale it is ``ANSI_X3.4-1968`` and no path with an accented
letter can be formed. jpackage's launcher cannot set an environment variable,
so on Linux it no longer starts CometGUI directly:

* ``build-app-image.sh`` moves jpackage's native launcher from ``bin/CometGUI``
  to ``lib/CometGUI`` -- it reads ``lib/app/<its own name>.cfg`` under the
  directory two levels above itself, so it finds ``lib/app/CometGUI.cfg`` as
  before, and ``jpackage.app-path`` still ends in ``CometGUI`` -- and installs
  ``packaging/linux/CometGUI.sh`` as ``bin/CometGUI``.
* That script leaves the environment alone when its locale resolves to UTF-8
  **the way the JVM resolves it**: ``setlocale(LC_ALL, "")`` for every category
  at once, which fails as a whole -- leaving ``C`` -- when one category names a
  locale the machine does not have. ``locale charmap`` does not fail that way:
  it falls back category by category, warns ``Cannot set LC_ALL to default
  locale`` and may still print ``UTF-8`` (measured: ``LANG=fr_FR.UTF-8`` with
  ``LC_CTYPE=C.UTF-8``, on a machine without ``fr_FR``, gives ``UTF-8`` from
  ``locale charmap`` and ``ANSI_X3.4-1968`` in the JVM). So a locale counts as
  UTF-8 only when ``locale charmap`` prints ``UTF-8`` and nothing else.
* Otherwise, with ``LC_ALL`` unset, it sets ``LC_CTYPE`` alone to the first of
  ``C.UTF-8`` and ``en_US.UTF-8`` that resolves to UTF-8, keeping ``LANG`` and
  ``LC_MESSAGES`` -- the user's language; failing that (``LC_ALL`` set, or
  ``LANG`` naming a locale the machine lacks) it sets ``LC_ALL``. If no UTF-8
  locale exists it starts CometGUI anyway and says once, on standard error,
  what cannot work and how to fix it. Without a ``locale`` program it decides
  from the variables alone. Then it ``exec``\ s the native launcher: one
  process, the arguments byte for byte.

Three checks, each red on jpackage's launcher as it was:

* ``scripts/package/check-launcher-locale.sh LAUNCHER JAVA``, which
  ``build-app-image.sh`` runs on every image: fifteen rows (L1-L15) -- no locale,
  ``LANG=C``, ``LANG=POSIX``, ``LC_ALL=POSIX``, ``LC_ALL=C``, a non-UTF-8
  ``LC_CTYPE``, a ``LANG`` the machine lacks, two UTF-8 locales left untouched,
  the arguments, a symbolic link, no ``locale`` program, no UTF-8 locale at
  all, the native launcher missing -- each graded on the ``sun.jnu.encoding``
  the JVM itself reports under the environment the launcher made, about 1 s.
  ``--self-test`` (about 9 s) requires eight damaged launchers each caught:
  the repair removed, the inert ``-Dsun.jnu.encoding``, ``locale``'s warning
  ignored, ``LC_ALL`` always set, a UTF-8 locale overridden, the arguments
  re-split, the link not resolved, no warning.
* ``smoke-installed.sh`` S12-S14: the installed launcher, with no display
  bridge, from an accented launch directory and home, with no locale,
  ``LANG=C`` and ``LC_ALL=POSIX`` -- the running process's locale variables,
  read from ``/proc``, resolve to UTF-8 (``LANG=C`` kept), its working
  directory is the accented one, and it starts, stops and stays quiet as S6-S9
  require.
* ``TierBLocaleControlTest``: through the bridge, the installed launcher
  started with no locale gives a process that reports a UTF-8
  ``sun.jnu.encoding`` and ``LC_CTYPE=C.UTF-8`` and reads its accented
  ``XDG_DATA_HOME`` unharmed, and the product's own path handling then installs
  Comet into the application data directory under it -- the executable on disk
  at ``.../protéomique run/home/.local/share/cometgui/tools/comet/...``. The
  same class's control starts the native launcher directly and requires the
  harness's locale assertion to fail.

**macOS and Windows keep jpackage's launcher.** On macOS the JDK takes
``sun.jnu.encoding`` as UTF-8 whatever the locale: release run 2 (2026-12-01,
run 46720987942) showed it through the packaged launcher, started from an
accented launch directory with no locale variable and with
``LC_ALL=POSIX`` -- ``jcmd`` read ``sun.jnu.encoding=UTF-8`` and the accented
``user.dir`` character for character. Its ``user.home`` was the account's
home, not the accented ``HOME`` the smoke test had set: macOS's JDK takes
``user.home`` from ``NSHomeDirectory()`` (``CFFIXED_USER_HOME``, then the
password database), not from ``HOME``, so the smoke test now names the
accented home in ``CFFIXED_USER_HOME`` too (Phase 16 unit 9 round 3). On
Windows ``sun.jnu.encoding`` is the ANSI code page, which no environment
variable changes, and Java's file paths are UTF-16, so ``Path.of`` takes an
accented name in any code page (release run 2's platform checks:
``Cp1252``, the accented path formed). What the code page cannot hold is lost
on a native tool's narrow command line -- Comet's, Percolator's and the JDK's
own ``java.exe``'s, which converts its command line to the ANSI code page --
and no launcher can repair that: release run 2 measured ``łódź`` arriving as
``lódz``. The product refuses such a start on Windows, naming the argument
(``NarrowCommandLineGuard`` in ``cometgui-process``). A path Comet reads from
``comet.params`` is stricter still: Comet on Windows cannot open it with any
character outside ASCII, so the pre-run check refuses one on Windows before
the run exists (``CometParamsPathGuard``, Phase 16 unit 10b; release
platform check 5c below).

The commands::

    bash scripts/package/build-app-image.sh
    bash scripts/package/install-archive.sh _build/package/linux/CometGUI-<version>-linux-x86_64.tar.gz DIR
    bash scripts/package/smoke-installed.sh DIR
    bash scripts/package/install-archive.sh --uninstall DIR

``build-app-image.sh`` writes the image under ``_build/package/linux/image/``
and the archive with its ``.sha256`` beside it (image about 169 MB, archive
about 61 MB), checking each stage's output -- byte-identical reactor JARs, no
test machinery, ``bin/java`` and the JavaFX modules present, the bundled
``java`` runs, the archive matches its checksum. ``--skip-maven`` reuses the
reactor's current outputs.

``install-archive.sh`` installs the way a user does, and stricter: it verifies
the checksum, extracts into a directory that must not exist and must be
**outside the repository** (where a path that works only in development would
go unnoticed), and makes the whole tree **read-only**, proving a probe write
is refused. It refuses to run as root.

``smoke-installed.sh`` checks the installed tree from outside, with no JDK on
``PATH`` and ``JAVA_HOME`` unset and no bridge (its header lists the checks
exactly): S1 the launch environment; S2
the runtime's ``bin/java`` runs with ``java.home`` inside the install and a
UTF-8 ``sun.jnu.encoding``; S3 the JavaFX modules; S4 that ``java`` runs the
pinned converter JAR; S5 the tree is read-only; S6 a viewable ``CometGUI``
window owned by the launcher on a private Xvfb; S7 ``/proc`` shows the
installed native launcher (``lib/CometGUI``, which ``bin/CometGUI`` execs) and
only the installed ``libjvm.so`` and glass library; S8 a clean exit 0 on
``WM_DELETE_WINDOW``; S9 no output but Prism's two no-GLX lines; S10 the
install tree unchanged; S11 writes confined to the fresh home; S12-S14 the
launcher's locale (:ref:`dev-e2e-launcher-locale`). About 19 s.
``--self-test`` installs twelve damaged copies and requires each caught by its
own check -- among them jpackage's launcher as it was and that launcher with
the inert ``-Dsun.jnu.encoding``, each red on S12-S14 -- about 9 minutes. Its header documents the exact launch environment this host
needs; Tier B uses the same one (``PackagedDisplay``). The library and
fontconfig variables in it stand in for a desktop's system libraries; a
scientist's machine needs none of them. Under a fresh ``XDG_DATA_HOME`` the
font stack needs a generated ``FONTCONFIG_FILE`` -- a test-environment detail
only.

.. _dev-e2e-release-steps:

The release steps
-----------------

Phase 16 unit 8 made the first three steps of ``.github/workflows/release.yml``
real; each runs the scripts above and adds no second implementation:

``scripts/ci/release-package.sh``
   Runs ``build-app-image.sh --online`` (Maven may fetch what a fresh runner's
   ``_build/m2repo`` lacks; the default stays offline) and ``sbom.sh``, then
   makes ``_build/release/<platform>/`` afresh: on Linux the archive and its
   ``.sha256``, on macOS and Windows the installer jpackage made, and the SBOM
   in both formats as ``CometGUI-<version>-sbom.cdx.json`` and ``.cdx.xml``.
   Every file must be byte-identical to what its step produced, and nothing
   else may be there. About 27 s here with the reactor built.
``scripts/ci/release-checksums.sh``
   Requires an artefact and the SBOM in the release directory; requires each
   artefact's SHA-256 to equal the one ``build-app-image.sh`` wrote for it (an
   artefact altered between the two steps is refused); validates the SBOM
   copies again with ``sbom_verify.py``; writes ``SHA256SUMS`` -- one
   ``<sha256>  <name>`` line per other file, sorted, the format
   ``sha256sum -c`` reads -- and verifies it. ``--verify`` only verifies: every
   line matches its file and the directory holds exactly the files named.
   ``--self-test`` refuses six damaged release directories of its own, each
   naming its damage (one byte changed, the artefact removed, a file added, a
   line removed, the file emptied, the file missing). About 2 s.
``scripts/ci/release-smoke.sh``
   On Linux: ``release-checksums.sh --verify`` first, so an artefact altered
   after its checksum is refused before anything is installed; the X11
   closure and font stack provisioned where absent (``scripts/ci/x11stack.sh``,
   ``fontstack.sh``); the pinned converter JAR from ``scratch/phase05/`` or
   downloaded and checked against ``manifests/tools.json``; then the release
   archive -- the one ``release-package.sh`` made, never a fresh build --
   installed with ``install-archive.sh`` outside the checkout and
   ``smoke-installed.sh`` (S1-S15) run on it. S15 launches it with a decoy
   JDK first on ``PATH`` and named by ``JAVA_HOME`` and requires the decoy
   never to run. About 21 s here. On a GitHub runner the Linux smoke runs in
   the pull-request job's Debian 12 container (the image read from
   ``pull-request.yml``, the one place its digest is written; its packages
   and build user made by ``container-packages.sh`` and ``container-user.sh``)
   -- release run 1 showed the bare runner's own ``java`` and Mesa drivers
   turning S1, S9 and S12-S14 red for the runner's sake. On Windows
   (Phase 16 unit 9) the same verification and converter, then
   ``scripts/package/smoke-installed-windows.py`` installs the release MSI
   with ``msiexec`` outside the checkout, starts the installed
   ``CometGUI.exe`` with no Java on its ``PATH`` and an ``APPDATA`` whose
   name is not ASCII, and checks W0-W11 (its header): the window, the
   process and its ``jvm.dll``, a clean close, nothing written into the
   installation, and the uninstall; W6a reads the packaged JVM's ``user.dir``
   with ``jcmd`` and requires the accented launch directory. jpackage's
   Windows launcher starts itself again as a child process whenever ``PATH``
   does not hold the application's directory, and the JVM runs in that
   child, so W5-W7 read the window, ``jvm.dll`` and ``jcmd`` from the process
   that has the installed ``jvm.dll`` loaded and still require the started
   launcher to exit 0 (release run 3 read them from the parent and saw no
   JVM); a red W5 or W6 prints the process tree, its windows and dialog
   texts, Windows' hard-error popups and the launcher's ``JPACKAGE_DEBUG``
   trace. On macOS (round
   2) ``scripts/package/smoke-installed-macos.py`` attaches the release
   ``.dmg``, copies ``CometGUI.app`` out of it outside the checkout, and
   launches it with a decoy JDK on ``PATH`` and ``JAVA_HOME``, no locale
   variable (then ``LC_ALL=POSIX``) and an accented home and launch
   directory (the home named in ``HOME`` and in ``CFFIXED_USER_HOME``, where
   macOS's JDK takes ``user.home`` from): M0-M12 and L5-L11 (its header) --
   the window, the process and its ``libjvm.dylib``, the packaged JVM's
   ``sun.jnu.encoding`` and ``user.dir`` (M7) and ``user.home`` (M7a) read
   with ``jcmd``, a clean quit, nothing written into the bundle, and its
   removal. On Windows ``release-smoke.sh`` starts every native program with
   Git Bash's argument conversion off and each path converted on purpose
   (release run 2's Windows smoke stopped at its step 3 when the converter's
   URL suffix was rewritten into a path under Git's own directory).
``scripts/ci/release-e2e-canonical.sh``, ``release-e2e-limelight.sh``, ``release-e2e-noxml.sh``
   Phase 16 unit 10a; each is one line that runs ``scripts/ci/release-e2e.sh``
   with its step's name, whose header is the full account. On Linux the
   canonical and no-XML steps verify the release directory against
   ``SHA256SUMS``; require the archive Tier B installs (the one in
   ``_build/package/linux``, ``InstalledCometGui``) to be byte for byte the
   release archive; provision the display and the inputs from pinned sources
   where absent (``x11stack.sh``, ``fontstack.sh``,
   ``scripts/fixtures/make-phase00-outputs.sh``: the fixture by checksum,
   Percolator 3.09 from its upstream packages); run their Tier B classes in
   one Maven run under ``LC_ALL=C.UTF-8`` with ``-Dcometgui.e2e=true`` --
   ``TierBCanonicalScenarioTest`` and ``TierBLocaleControlTest``, or
   ``TierBNoXmlScenarioTest``; and grade the surefire XML that run wrote with
   ``scripts/ci/release_e2e_grade.py``: every ``@Test`` method each class
   declares ran once and passed, and zero tests, a skip, an assumption, a
   failure or a retry is red. Each failed test's complete failure message
   from the same XML -- every sub-assertion of an ``assertAll`` -- is printed
   under ``FAILURE MESSAGE`` (up to 6000 characters a failure, a longer one
   cut there and the cut said), because the release job keeps no report or
   log (its one upload keeps the packages, ``SHA256SUMS`` and SBOM; Phase 16
   unit 16e) and the job log is where a runner's red is read; the ``GRADED RED`` summaries
   keep the first line cut at 300 characters (``--self-test``: 18 cases;
   Phase 16 unit 10c round 2). A launch whose bridge writes no port file in
   the three minutes, or that exits first, fails with what it did
   (``LaunchDiagnosis``, Phase 16 unit 10c round 3): the process alive or its
   exit status; the test JVM's live descendants by pid, parent and command
   (the Windows launcher restarts itself); the port file's directory and what
   is in it; the ``JAVA_TOOL_OPTIONS`` passed and the agent jar; the tails of
   the launched process's standard output and standard error, kept as they
   arrive in ``stdout.txt`` and ``stderr.txt`` beside the port file; any log
   or JVM crash file under the fresh home and the launch directory (CometGUI
   writes no log of its own at start-up); and the fresh home's files --
   bounded to fit those 6000 characters. Before the grading, each line the
   scenario printed of the platform (``[canonical tier B]``, ``[no-XML tier
   B]``: the launched JVM's report and the steps' observations) is printed
   under ``observed:``, cut at 600 characters and not graded -- among them
   each build step 15 installed, its record's platform, how this host runs it
   (``NATIVE``, or ``TRANSLATED_ROSETTA_2`` for Percolator on Apple silicon,
   ``D-004``) and the capabilities the product's probe observed (Phase 16
   unit 10c round 3b). The scenario's Percolator is the newest record the
   product's own ``ArtefactExecutability`` lets the host run that claims
   ``XML_OUTPUT``, and step 9's reason is the one the product's resolver gives
   when the manifest offers a newer build without it (Percolator 3.09 on
   Windows and macOS); ``PercolatorDefaultRuleTest`` holds both to
   ``ArtefactManifest.select`` and ``PercolatorResolver.resolve`` on every
   platform the manifest names. The release
   directory is verified again afterwards, and the reports, the Maven log and
   a record of the archive's SHA-256 are kept under ``_build/release-e2e/``.
   ``release-e2e.sh --self-test`` (18 cases, about two seconds) holds the
   checks the steps make before Maven, on a stand-in tree in a temporary
   directory: the package archive a byte away from the release, the release
   changed after ``SHA256SUMS``, the Limelight step with no canonical record,
   a record of another SHA-256, a kept report changed or step 27 skipped;
   and, with ``uname`` answering as Windows or macOS over a stand-in ``.msi``
   or ``.dmg``, the canonical step on to the inputs with the package
   installer identical and red with it a byte away, the Limelight step green
   on a record of that installer, and the no-XML step exiting 70. The
   end-to-end harness's control P runs both self-tests
   (:ref:`dev-e2e-gate-harness`).
   The Limelight half of the canonical scenario is its steps 26-27
   (``limelightConversion``, ``upload``), two of the class's ordered methods
   that later steps build on, so it is not run a second time: the Limelight
   step requires the canonical step's record to name this release's archive by
   SHA-256 and its kept reports to match their recorded digests, and grades
   those two methods by name from that one run. On a GitHub runner the
   canonical and no-XML steps run in the pull-request job's Debian 12
   container, as the smoke test does; the Limelight step runs nothing of the
   product and stays on the runner. On this host from a sandbox of the
   working tree: canonical 77 s, Limelight 1 s, no-XML 53 s, the reactor
   built. Release run 7 (2026-12-02, run 46819694076, Linux job
   143250041755) ran all three on a fresh hosted runner, on the archive
   the job had just built and checksummed (SHA-256 ``c2e3fea2...``):
   canonical green, 24 of 24 scenario methods and 2 of 2 locale-control
   methods, in 3 min 19 s of the job (container packages 12 s, inputs
   97 s, Maven 82 s); Limelight green, steps 26-27 graded from that run, in
   0 s; no-XML green, 16 of 16 and ``cometNotRerun`` by name, in 1 min 18 s
   (inputs 1 s, already made, Maven 58 s). That shows the steps on a clean
   runner, in Debian 12 rather than the build's Ubuntu, on the exact
   released artefact; it does not show a desktop with a real display.
   **On Windows and macOS** (Phase 16 unit 10c) the canonical and Limelight
   steps run on the runner itself, against the ``.msi`` or ``.dmg`` the job
   built: the release directory verified, the installer Tier B installs (the
   one in ``_build/package/<platform>/image``) byte for byte the release one,
   the test fixture fetched by checksum, and ``TierBCanonicalScenarioTest``
   alone run and graded whole the same way. The Tier B harness is the same
   one made platform-general (:ref:`dev-e2e-tierb-platforms`).
   ``TierBLocaleControlTest`` is not run there: its subject is the Linux
   launcher script's locale repair. The no-XML step exits 70 there, "not in
   this release": its scenario registers Percolator 3.09 as a local binary,
   and the only 3.09 this project pins is the Linux one. Before unit 10c each
   step exited 70 on both (release runs 6 to 8). Release run 11 (2026-12-03,
   run 47044604396) was the first to bring the bridge up on both: on macOS
   (job 144041145517) ``launch`` passed and ``install`` went red on the
   harness's own lookup of an XML-capable Percolator for macos/aarch64; on
   Windows (job 144041146123) ``launch`` went red on its ``PATH``
   sub-assertion, because jpackage's launcher appends its ``app`` directory.
   Release run 12 (2026-12-03, run 47070252643), the last tier 1 allowed
   unit 10c, is how far Tier B has gone there. **Windows** (job
   144127524112): the ``.msi`` installed and the packaged application
   launched with the bridge -- ``freshHome`` and ``launch`` passed (the
   bridge's port file, the launcher's ``PATH`` rule, ``sun.jnu.encoding``
   Cp1252); step 15 installed Comet 2026.03.0 windows-x86-64, its probe
   observing every capability claimed, ``THERMO_RAW_WINDOWS`` among them;
   then red at step 15: Percolator 3.07.1 windows-x86-64 was downloaded,
   verified and probed, but the product's probe did not observe
   ``XML_OUTPUT`` or ``XML_DECOY_OUTPUT``. The cause is not established; it
   is a product finding for tier 1, and it means Limelight out of the box on
   Windows is not shown. 21 methods were skipped after it. **macOS**, Apple
   silicon (job 144127524130): the ``.dmg`` installed and the application
   launched with the bridge; step 15 installed Comet 2026.03.0 macos-aarch64
   (``NATIVE``) and Percolator 3.07.1 macos-x86-64
   (``TRANSLATED_ROSETTA_2``; the hosted runner has Rosetta 2), the probe
   observing ``XML_OUTPUT`` and ``XML_DECOY_OUTPUT``; then ``install``'s
   ten-minute wait on the Run section went red on "Percolator 3.09, the
   default Percolator for the enabled downstream stages, is not installed".
   On macOS and Windows the manifest has a managed Percolator 3.09 without
   XML, which the product makes the default before Limelight is enabled; the
   scenario expected the two installs to be enough, which holds only on
   Linux. That is a harness expectation, left as a named remainder. 21
   methods were skipped after it. **Linux** (job 144127523378) ran all three
   steps green on the exact archive: canonical 24 of 24 and 2 of 2
   locale-control methods, Limelight steps 26-27, no-XML 16 of 16. Unit 10c
   stopped there, graded PARTIAL under tier 1's ruling of 2026-12-03; what
   is left is in :ref:`dev-e2e-gaps`. The three do not use the
   stub helper, because they are real steps, and the pipeline control and
   the hardening census classify a step by whether it names that helper.

The version is set once, in ``pom.xml`` (1.0.0 for the first release, the
owner's choice of 2026-12-01). jpackage's macOS bundler refuses an
app-version whose first number is 0, and a release carries one number on
every platform, so ``build-app-image.sh`` refuses a 0.x version on every
platform before jpackage runs. Signing, notarising and publishing (``release-sign-notarise.sh``,
``release-publish.sh``) have no infrastructure and exit 70 naming what they
would need; the packaged end-to-end steps (``release-e2e-*.sh``) are real on
Linux, and on Windows and macOS since Phase 16 unit 10c except the no-XML
step, which exits 70 there. Every script those steps run, and every script
they start, must read the same under macOS's own ``/bin/bash`` 3.2, which
the macOS job uses: release run 10 stopped there at
``release-platform-checks.sh`` ("unexpected EOF") on a here-document inside
``$( )``. ``scripts/ci/bash32_compat.py``, run by ``check-workflows.py`` (the
``workflows`` gate), refuses a command substitution bash 3.2 would end
elsewhere and a bash-4 construct outside the lines it names as never run on
macOS (Phase 16 unit 10c round 3). ``scripts/ci/release-platform-checks.sh`` runs on every runner before
anything needs a package: ``ToolCache``'s replacing writes on that runner's
file system, the pinned JDK's ``Files.move`` onto an existing target, and the
pinned JDK's ``sun.jnu.encoding`` with an accented path (the JDK's own
behaviour, not the packaged launcher's). On Windows it also measures (check 5,
Phase 16 unit 10a) how Comet reads ``comet.params``: each offered Windows
Comet and Percolator binary's ``RT_MANIFEST`` and imports, and real Comet
searches whose ``comet.params``, written by the product's own writer, names a
FASTA in a folder called ``fasta-é`` or ``fasta-ł``. Release run 7 (2026-12-02,
run 46819694076, Windows job 143250041378) measured it. None of the five
binaries opts into UTF-8: each ``RT_MANIFEST`` is 381 bytes with no
``activeCodePage``, and each imports the narrow ``fopen``, ``std::_Fiopen`` and
``_configure_narrow_argv``. Comet 2026.03.0 and 2026.02.2 searched with an
ASCII FASTA path in ``comet.params`` (728 ``spectrum_query`` elements each).
With ``fasta-é`` or ``fasta-ł`` in that path both failed, exit 1, with Comet's
``Error (2) - cannot read FASTA sequence database file``: Comet reads the
UTF-8 file's path in the ANSI code page. Given by ``-D`` instead, the
``fasta-é`` path searched on 2026.03.0 (728), and the pepXML recorded it in
Windows-1252 bytes; the ``fasta-ł`` path by ``-D`` was not started, refused by
the narrow-command-line guard. Tier 1 and the owner chose, for this release,
that CometGUI on Windows refuses a non-ASCII character in the four path
parameters Comet reads from ``comet.params`` before Comet starts, and changes
nothing else (2026-12-02, option A). Phase 16 unit 10b built it:
``CometParamsPathGuard`` (``org.cometgui.params.comet.validation``, a mutation
target) refuses, on Windows only, any character above U+007F in
``database_name`` and in every other parameter the release metadata gives
the validator ``path`` -- five in Comet 2026.03.0 and 2026.02.2, the fifth
being ``protein_modslist_file``, which reaches Comet the same way -- one
message per parameter naming the file, each character with its U+ code, and a
folder such as ``C:\proteomics`` to move it to. The workflow's pre-run check
(``PreRunChecks``) adds those refusals to its problems, so Run readiness,
``prepare`` (no run directory is created) and every attempt's
``validate-configuration`` step refuse alike, in every index mode; the
``comet.params`` bytes, the database's delivery, goldens and provenance are
unchanged, and Linux and macOS are not checked. Check 5c measures it on the
Windows runner: ``scripts/ci/platform-checks/PreRunGuardProbe.java`` drives
the product's own ``CometWorkflow.check`` and ``prepare`` with the FASTA in
``fasta-ascii``, ``fasta-é`` and ``fasta-ł`` (both releases with no index
mode; 2026.03.0 also in the peptide and fragment-ion modes), and is graded
that the ASCII control is prepared and every accented case is refused with
the guard's message, leaving no run directory, no ``comet.params`` and no
Comet output. Check 5b's measurement of Comet itself is kept: it is where a
later release's fix (a code-page or command-line route, which needs the
pepXML, the converter and PDV measured first) starts. Release run 8
(2026-12-02, run 46978526937, Windows job 143812750481) ran check 5c on a
hosted Windows runner, which the probe saw by the product's own ``os.name``
reading (``Windows Server 2025``, not forced; ``sun.jnu.encoding`` ``Cp1252``):
8 of 8 graded cases passed, in 6.5 s of the job. For Comet 2026.03.0 and
2026.02.2 the ASCII control was prepared (one run directory, one
``comet.params``, no Comet output). ``fasta-é`` (U+00E9) and ``fasta-ł``
(U+0142) with no index mode on both releases, and on 2026.03.0 ``fasta-é``
in the peptide mode and ``fasta-ł`` in the fragment-ion mode, were each
blocked at Run readiness and refused by ``prepare`` before Comet started,
the guard's message the one problem, leaving 0 run directories, 0
``comet.params`` and 0 Comet outputs; the step ended
``release-platform-checks.sh: PASSED on windows``. That shows the product's
own pre-run path refusing on a real Windows host before any run directory
exists or Comet starts. It does not show a user's own Windows installation
(the packaged application, its user interface, a user's account and code
page); the user documentation of the refusal is Phase 16 unit 12's.

Check 7 (Windows only, Phase 16 unit 10e) is a diagnostic and grades
nothing: no ``[PASS]`` or ``[FAIL]`` line, and nothing in it changes the
script's exit status. Release run 12's Tier B scenario saw the product's
probe observe every capability of Percolator 3.07.1 on Windows except
``XML_OUTPUT`` and ``XML_DECOY_OUTPUT``, while its home's path held
``protéomique run``. Check 7 runs
``scripts/ci/platform-checks/PercolatorXmlProbe.java`` on check 5's jars
against the 3.07.1 executable check 5a fetched and verified (5a now keeps a
ZIP's verified member on disk). It prints the binary's own ``-h`` (exit code,
version banner, the lines naming ``--xmloutput`` and ``--decoy-xml-output``),
then runs the product's own ``PercolatorCapabilityProbe``, unchanged, through
the product's ``ProcessService`` three times: the executable in
``exe-ascii`` with the probe's workspace in ``ws-ascii`` (the control), the
executable in ``protéomique run`` (Tier B's shape), and the workspace in
``ws-é``. A process runner placed between the probe and the process service
prints, for each ``-X`` and ``-X -Z`` run, the argument array, the exit code,
the end of standard output and standard error, the document's size and
``PoutDocument``'s reading of it or its parse exception, the bytes around
its first non-ASCII byte and its ``<command_line>`` element as written; then
the capabilities the probe returned. Each line is prefixed ``DIAGNOSTIC``.
What it is for: Percolator 3.07.1 writes its own command line, ``argv[0]``
first, into the ``<command_line>`` element of a document it declares UTF-8
(``Caller::parseOptions`` and ``XMLInterface::writeXML`` at tag
``rel-3-07-01``), and on Windows a narrow ``argv`` is in the ANSI code page,
where ``é`` is the single byte ``0xE9``. On Linux, the same 3.07.1 given an
``argv[0]`` holding that byte writes a document ``PoutDocument`` refuses
("Invalid byte 2 of 3-byte UTF-8 sequence"), and given it in UTF-8 a document
it accepts. Release run 13 showed exactly that on the Windows runner (code
page 1252): the single byte ``0xE9`` at offset 558 of both documents, from
the executable's folder and from the workspace's alike.

Since unit 10e round 2 the product repairs that one element on Windows (the
owner's option B of 2026-12-03; ``PoutCommandLineRepair``, applied by the
probe and by ``run-percolator`` -- :doc:`../reference/project_format`), and
check 7 shows the repair: after each document's line, the rule's verdict on
it (``REPAIRED``, ``NOT NEEDED`` or ``REFUSED`` with its reason), the code
page read from ``sun.jnu.encoding`` as the product reads it, the original's
SHA-256 and, when repaired, the copy's SHA-256, the copy's reading and the
probe's rule applied to it; then a summary line, ``DIAGNOSTIC: 7 the repair
rule on each document; ...``. It still grades nothing: the platform checks
run before the scenarios, and the graded proof of the repair on Windows is
Tier B's install step (step 15), which fails unless every capability the
manifest claims for 3.07.1 is observed from its ``protéomique run`` home.

Check 8 (Windows only, unit 10e round 2, the owner's condition 8) is a
diagnostic too: does Comet's pepXML carry code-page bytes when the run folder
is accented? Comet ``v2026.03.0`` writes ``msms_pipeline_analysis/@summary_xml``
and ``search_summary/@base_name`` from ``_fullpath`` of its output base (the
run's ``outputs/comet`` and the ``-N`` name) and ``msms_run_summary/@base_name``
from ``_fullpath`` of the spectrum (``resolve_fullpaths`` at its default of 1,
which the product does not change); ``_fullpath`` is narrow, so on Windows an
accented folder in those paths arrives in the ANSI code page under
``encoding="UTF-8"``. ``scripts/ci/platform-checks/PepXmlRunFolderProbe.java``
starts the fetched Comet 2026.03.0 as the product does (its ``comet.params``
writer, ``RunLayout``, ``CometSearchCommands``, ``ProcessService``) three
times -- the control on plain paths, the project under ``protéomique run``
with the spectrum plain, and the project and spectrum both under it (Tier B's
shape) -- with the FASTA plain each time, and prints every attribute or text
of the pepXML holding a byte outside ASCII, whether the file is strict UTF-8,
whether the product's ``CometPepXmlValidator`` (what ``validate-comet-outputs``
applies to every search) accepts it, and whether the JDK's XML parser reads it
to the end -- the converter is a Java program reading a document declared
UTF-8, which a conforming parser must refuse if it is not. The product's
readers are not changed and the repair is not extended to pepXML; what check 8
shows goes to tier 1.

.. _dev-e2e-xml-path-characters:

Which characters in a path break the XML Comet and Percolator write (Phase 16 unit 10f)
---------------------------------------------------------------------------------------

Tier 1 ruled on 2026-12-04 that a character in a path that breaks the XML a
tool writes, which the product or the Limelight converter then reads, is
refused before that stage, on every platform -- but only the characters
measured to break it, in the paths measured to carry it. This is the
measurement, made on the Linux development host on 2026-12-04 before any
refusal was written (transcripts ``_build/p16u10f/measure.txt`` and
``measure-extra.txt``, not committed).

*How.* Each of ``&``, ``<``, ``>``, ``"`` and ``'`` was put in a folder name
(``f&older``, ...) and that folder used, one at a time, as the project's
runs folder's parent, a spectrum file's folder, the FASTA's folder (by
``comet.params`` and, on 2026.03.0, by ``-D`` as the index modes give it), the
folder of a ``peff_obo`` file, and the folder of Percolator's executable; the
character was also put in a spectrum file's own name (``k562&3.mzML``).
Comet 2026.03.0 and 2026.02.2 (the pinned Linux binaries, SHA-256
``ad93b4cf...`` and ``af515b6e...``) searched fixture spectrum file
``20100614_Velos1_TaGe_SA_K562_3.mzML`` against the committed FASTA exactly as
the product starts a search (``CanonicalParamsWriter``, ``RunLayout``,
``CometSearchCommands``, ``ProcessService``); ``PinMerger`` merged the PIN, and
Percolator 3.07.1 -- the only offered release that writes XML on Linux --
ran on it as the product builds the command (``PercolatorCommands`` with the
capabilities the product's own probe observed, XML asked for). Each pepXML
was read by ``CometPepXmlValidator`` (``validate-comet-outputs``, every
search), ``PepXmlSearchHitReader`` (PDV's mzTab export and the results) and
the JDK's StAX parser; each Percolator XML by ``PoutDocument``,
``PercolatorXmlPsms`` (the conversion's reader) and StAX; and the pinned
converter v2.8.1 itself was run on every case (``java -jar`` with ``-c -p -d
-f -o -q 0.01``). In every case all the readers agreed, and the converter
wrote its Limelight XML (exit 0) exactly when both documents were read.
The ASCII control was read by all of them (728 ``spectrum_query``).

.. list-table:: A character in the path: does the document stay readable?
   :header-rows: 1
   :widths: 30 26 22 22

   * - Path
     - Where the tool writes it
     - ``&``, ``<``
     - ``"``
   * - Project runs folder, Comet 2026.03.0
     - ``summary_xml``, ``search_summary/@base_name`` (escaped)
     - read
     - read
   * - Project runs folder, Comet 2026.02.2
     - the same, **not escaped**
     - **refused**
     - **refused**
   * - Spectrum folder, Comet 2026.03.0
     - ``msms_run_summary/@base_name`` (escaped)
     - read
     - read
   * - Spectrum folder, Comet 2026.02.2
     - the same, **not escaped**
     - **refused**
     - **refused**
   * - Spectrum file name, both releases
     - ``spectrum_query/@spectrum`` (the ``-N`` name), **not escaped**
     - **refused**
     - **refused**
   * - FASTA (``comet.params`` or ``-D``), ``peff_obo``, both releases
     - ``<parameter value>``, **not escaped**
     - **refused**
     - **refused**
   * - Run folder, Percolator 3.07.1
     - ``<command_line>`` text, **not escaped**
     - **refused**
     - read
   * - Percolator's own folder, 3.07.1
     - ``<command_line>`` text, **not escaped**
     - **refused**
     - read
   * - Spectrum file name, Percolator 3.07.1
     - ``psm_id`` attributes (from the PIN's ``SpecId``), **not escaped**
     - **refused**
     - **refused**

``>`` and ``'`` were read in every path by every reader, on both Comet
releases and Percolator: neither is refused anywhere. Comet echoes every
parameter's value with one unescaped ``fprintf`` (``CometWritePepXML.cpp``
line 303, v2026.03.0), so the measured ``database_name`` and ``peff_obo``
stand for every parameter the release metadata gives the validator ``path``;
``-D`` sets ``database_name`` (``Comet.cpp`` line 129), which is why an index
mode's index path is echoed too. Comet 2026.03.0 escapes the three header
paths (``CometWritePepXML.cpp`` lines 126-133); 2026.02.2 does not. With
Percolator in a folder holding ``&`` or ``<`` the product's own capability
probe did not observe ``XML_OUTPUT`` (its own probe document is broken the
same way), so the product never asks that build for XML and the user met
"cannot write XML" rather than a refusal; ``>``, ``"`` and ``'`` there were
observed. Since unit 10g (tier 1's ruling of 2026-12-04, item 2) that is said,
never silently, wherever it matters (``PercolatorXmlFolder``,
``org.cometgui.domain.tools``, a mutation target, which also holds the one copy
of ``&`` and ``<`` that ``XmlPathCharacterGuard`` refuses in Percolator's
text). Its one rule, ``limelightUnavailable(ToolOffer)``, which every place
below calls, says it only for an installed Percolator whose probe did not
observe ``XML_OUTPUT`` and whose executable's folder -- the managed tools
folder, or a registered binary's own folder, which registration probes by the
same route -- or file name holds ``&`` or ``<``, and then (unit 10g round 2):

* a **managed** build only when the manifest claims ``XML_OUTPUT`` for it on
  this platform and the probe did not confirm it (the offer's unconfirmed
  claims, ``R-TOOL-07``). Those words name the folder as the reason. A managed
  build whose manifest claims no XML (3.09, 4.x) writes none in any folder, so
  nothing is said for it, and the product's own words for a build without XML
  stand;
* a **registered** build, which nothing declares the capabilities of, is told
  only what is known: it was not seen writing its XML results file, and its
  folder (or file name) holds the character, which makes that file unreadable
  for any Percolator that does write it -- not that the folder is the reason.

Where it is said: the Tool Manager row (under its capabilities), the
Percolator section's Limelight status and, with Limelight switched on, its
selection reason (instead of the generic "no Percolator here has been observed
to have XML_OUTPUT"), and the Run section (after the preview; it blocks
nothing), naming the folder and each character with its U+ code, and what to
do; before the stage, ``resolve-percolator`` -- which a new search and a
compatible-version rerun both run, each tested (``LimelightFolderNoticeTest``,
``PercolatorRerunTest``) -- records the same words as a warning of the run
(event log and console), and the record of the pout XML (``not requested:
...``), which the Limelight section reads, ends with them. The search runs as
before; nothing is refused, repaired or moved, and the probe is unchanged.

``"``, ``<`` and ``>`` cannot be in a Windows file name; ``&`` and
``'`` can. Comet also echoes every other parameter's value unescaped; which
non-path values break the pepXML, and their refusal, are
:ref:`dev-e2e-xml-value-characters` (unit 10g).

*What is refused* (``XmlPathCharacterGuard``,
``org.cometgui.params.comet.validation``, a mutation target), on every
platform, by the workflow's pre-run check (Run readiness, ``prepare`` and
every attempt's ``validate-configuration``), so a refused run has no run
directory. Before Comet: ``&``, ``<`` and ``"`` in each spectrum file's
name, in every set ``path`` parameter -- in an index mode, the index Comet
is given by ``-D`` (``<project>/index-cache/<key>/<FASTA name>.idx``) in
``database_name``'s place -- and, for Comet 2026.02.2 only, in the project's
runs folder and each spectrum folder. Before a Percolator whose command will
write XML (``PercolatorCommand.writesXml``: an enabled stage needs it and the
build's probe observed ``XML_OUTPUT``): ``&`` and ``<`` in the runs folder
and in Percolator's own path -- in the search's check and in the
compatible-version rerun's, which share ``PreRunChecks.percolatorProblems``.
``>`` and ``'`` are never refused. Check 9 of ``release-platform-checks.sh``
grades it on every runner (a FASTA in ``fasta-&``).

.. _dev-e2e-xml-value-characters:

Which characters in a parameter value break the pepXML (Phase 16 unit 10g)
--------------------------------------------------------------------------

Tier 1 ruled on 2026-12-04 that the reasoning for paths holds for any value
Comet writes into its pepXML unescaped: measure which values reach it and which
characters break it there, then refuse exactly those, in exactly those values,
at parameter validation. This is the measurement, made on the Linux development
host on 2026-12-04 before any refusal was written (transcripts
``_build/p16u10g/measure.txt``, ``measure-extra.txt`` and
``measure-extra2.txt``, program ``scratch/p16/u10g/ValueCharMeasure.java``
built on 10f's; none committed).

*How.* The bundled metadata's 118 parameters were sorted by value kind: five
``path`` parameters (judged by 10f, above, and not again here), two free-text
``STRING`` values (``decoy_prefix``, ``pinfile_protein_delimiter``), one
``STRING_ENUM`` and seventeen ``INTEGER_ENUM`` choices, fifteen
``variable_modNN`` tuples, and numbers (whole, decimal, flags, ranges, the
tolerance pair, ``mass_offsets``, the three enzyme numbers); beside them, the
``[COMET_ENZYME_INFO]`` table's rows, which an imported ``comet.params``
carries. Each of ``&``, ``<``, ``>``, ``"`` and ``'`` was put in a
representative value of each kind -- through the editor's route
(``CometParameters.withText``) and through an import (``CometParamsParser``
over the canonical file with that one line changed) -- and judged by
``CometValidator``. Every value the product accepted was written by
``CanonicalParamsWriter`` and searched by Comet 2026.03.0 and 2026.02.2 (the
pinned Linux binaries) exactly as 10f's harness does; the pepXML was read by
``CometPepXmlValidator``, ``PepXmlSearchHitReader`` and the JDK's StAX parser,
the PIN merged by ``PinMerger`` and run through Percolator 3.07.1 with XML
asked for, the pout XML read by ``PoutDocument``, ``PercolatorXmlPsms`` and
StAX, and the pinned converter v2.8.1 run on both. The two releases agreed in
all 46 cases that reached Comet; every reader agreed in every case; the
converter wrote its Limelight XML exactly when both documents were read; the
ASCII controls were read by all of them (728 ``spectrum_query``).

.. list-table:: A character in a value: does the pepXML stay readable?
   :header-rows: 1
   :widths: 30 34 12 12 12

   * - Value
     - Where Comet writes it
     - ``&``, ``<``
     - ``"``
     - ``>``, ``'``
   * - ``decoy_prefix``
     - ``<parameter value>`` only (line 303), **not escaped**; through the
       PIN, Percolator's ``<protein_id>`` text, **not escaped**
     - **refused** (both)
     - **refused** (pepXML; pout read)
     - read
   * - ``pinfile_protein_delimiter``
     - the same
     - **refused** (both)
     - **refused** (pepXML; pout read)
     - read
   * - Name of the enzyme row ``sample_enzyme_number`` names
     - ``sample_enzyme/@name``, **not escaped**
     - **refused**
     - **refused**
     - read
   * - Name of the enzyme row ``search_enzyme_number`` names
     - ``enzymatic_search_constraint/@enzyme``, **not escaped**
     - **refused**
     - **refused**
     - read
   * - Cut and no-cut residues of the row ``sample_enzyme_number`` names
     - ``specificity/@cut`` and ``@no_cut``, **not escaped**
     - **refused**
     - **refused**
     - read
   * - A row named only by ``search_enzyme2_number``, or by no number
     - nowhere
     - read
     - read
     - read
   * - ``variable_modNN`` residues; every number
     - --
     - cannot hold it
     - cannot hold it
     - cannot hold it
   * - ``activation_method`` and every other choice
     - --
     - not a choice
     - not a choice
     - not a choice

"Cannot hold it": the product's own reader refuses the text in the editor and
on import (``"M&" holds '&'; a residue token is letters A-Z ...``, ``"5&" is
not a whole number``, ``"1.0&" is not a number``), so the value never exists.
"Not a choice": the ``choice`` validator refuses it as an error. Neither
release's defaults, nor any value the product writes, holds any of the five
characters. The decoy prefix and the delimiter reach the pout XML through the
PIN's protein column (1524 and 166 rows in the measurement), where ``&`` and
``<`` break it too; the pepXML breaks first, so the search would stop at
``validate-comet-outputs`` before Percolator.

*What is refused* (``XmlValueCharacterRule``,
``org.cometgui.params.comet.validation``, a mutation target), on every
platform, as an error of ``CometValidator`` -- so the parameter editor shows it
at the field and blocks Run, and the pre-run check (Run readiness, ``prepare``
and every attempt's ``validate-configuration``) refuses the run before a run
directory exists: ``&``, ``<`` and ``"`` (``XmlPathCharacterGuard.IN_ATTRIBUTE``,
the one copy) in ``decoy_prefix`` and ``pinfile_protein_delimiter``
(``text.breaks_pepxml``); in the name of the enzyme row ``sample_enzyme_number``
or ``search_enzyme_number`` selects, and in the cut and no-cut residues of the
row ``sample_enzyme_number`` selects (``enzyme_table.row_breaks_pepxml``,
attached to the numbers that select the row). Each message names the value,
each character with its U+ code, and says to remove it or use another
character. ``>`` and ``'``, a row only ``search_enzyme2_number`` selects and a
row nothing selects are never refused. The ``path`` parameters stay
``XmlPathCharacterGuard``'s.

.. _dev-e2e-pepxml-paths-windows:

Accented project and spectrum folders on Windows (Phase 16 unit 10f)
--------------------------------------------------------------------

Check 8 showed (release run 14, 2026-12-04, run 47241354719, Windows job
144733291470) that Comet 2026.03.0 on Windows writes the run folder's path,
and from an accented spectra folder the spectrum's path, in the ANSI code
page under ``encoding="UTF-8"``: ``CometPepXmlValidator`` and the JDK's
parser refused the file, and the search stopped at ``validate-comet-outputs``.
The owner chose on 2026-12-04 to refuse it clearly before Comet starts.
``CometPepXmlPathGuard`` (``org.cometgui.params.comet.validation``, a mutation
target) refuses, on Windows only, any character above U+007F in the project's
runs folder (the rest of Comet's working directory -- the run directory's
timestamp and id and ``outputs/comet`` -- is ASCII by construction), in each
spectrum file's folder (one message per folder, naming its files), and in
each spectrum file's own name, which ``msms_run_summary/@base_name`` carries
through the same narrow ``_fullpath`` and from which the ``-N`` name in the
other two is derived. Each message names the folder or file, each character
with its U+ code, and a plain folder such as ``C:\CometData``. The pre-run
check adds them after 10b's, so readiness, ``prepare`` and
``validate-configuration`` refuse alike. Linux and macOS are not checked;
Comet's output, ``resolve_fullpaths``, the goldens and the validator are
unchanged. Check 5d grades it on the Windows runner with
``PreRunGuardProbe.java`` (the ASCII control prepared; the project under
``protéomique run``, the spectrum in ``spectres é`` and a spectrum named
``protéome.mzML`` each refused by that guard alone with U+00E9, leaving no
run directory, ``comet.params`` or Comet output). Tier B's fresh home keeps
its project and spectra under ``protéomique run``, so on Windows its run
would now be refused at Run readiness; the scenario is not changed to avoid
it.

*Superseded for the runs folder and the spectra folders by unit 10h* (below):
the owner chose on 2026-12-04 to repair Comet's pepXML instead, because the
project folder cannot be chosen. ``CometPepXmlPathGuard`` now refuses, in those
two folders, only a letter the run-time code page cannot represent (its
message for the runs folder no longer asks the user to move the project), and
still refuses any letter above U+007F in a spectrum file's name (measured to
reach the PIN). Windows Tier B keeps its project under ``protéomique run``:
it now tests the repair.

.. _dev-e2e-pepxml-code-page-measured:

What an accented folder puts in a run's files on Windows, measured (Phase 16 unit 10h)
---------------------------------------------------------------------------------------

The owner chose on 2026-12-04 to repair Comet's pepXML on Windows, as unit
10e repairs Percolator's, because CometGUI keeps its one project under
``%APPDATA%\CometGUI`` and a user cannot choose another folder. Before any
repair was written, this host measured which attributes Comet writes from
the runs folder, a spectra folder and a spectrum file's name, and which
*other* files of the run -- that the product or the Limelight converter
reads -- carry the same bytes (transcripts ``_build/p16u10h/measure.txt``
and ``measure-decoy2.txt``, not committed; program
``scratch/p16/u10h/measure.py``).

*How.* Linux file names are bytes, so a folder or file whose name holds the
single byte ``E9`` -- what Windows's narrow ``argv`` and ``_fullpath`` hand
Comet for "é" in code page 1252 -- makes the Linux Comet write ``E9``
exactly where the Windows Comet does. The folders were made from Python
with byte paths (Java cannot name them under a UTF-8 file-name encoding).
The pinned Linux Comet 2026.03.0 and 2026.02.2 (SHA-256 ``ad93b4cf...`` and
``af515b6e...``) were started as release run 14 shows the product starting
the Windows one: ``-P<run>/parameters/comet.params``, ``-N<base>``, the
spectrum's absolute path, working directory ``<run>/outputs/comet``, with
the product's own ``comet.params`` (``decoy_search = 1``; a second set with
``decoy_search = 2``). The fixture spectrum file
``20100614_Velos1_TaGe_SA_K562_3.mzML`` (its CR-free copy) searched the
committed FASTA in a plain folder. Percolator 3.07.1 then ran on the PIN as
the product runs it (``-X``, the four tables, the weights; the PIN's
repeated rows left out first, as ``merge-pin`` does), and the pinned
converter v2.8.1 ran on copies of the pepXML (unit 4d's repeated hits
removed) and the pout XML in a plain folder: as written, and with only the
attributes below (and 10e's ``<command_line>``) decoded from code page 1252.

*Comet's pepXML, both releases alike* (each case also searched with
``decoy_search = 2``: the separate ``<base>.decoy.pep.xml`` carries the
same three):

======================================  ==========================================  ===========================================
case                                    attributes holding ``E9``                   every other file of the run
======================================  ==========================================  ===========================================
runs folder ``protéomique run``         ``msms_pipeline_analysis/@summary_xml``,    PIN, Percolator's four tables, weights:
                                        ``search_summary/@base_name``               ASCII; pout XML: only ``<command_line>``
                                                                                    (10e's repair); converter: refuses the
                                                                                    file as written, reads the decoded copy
                                                                                    (exit 0), its Limelight XML ASCII
spectra folder ``spectres é``           ``msms_run_summary/@base_name``             all ASCII; converter as above
spectrum name ``protéome.mzML``         the three above, and                        PIN ``SpecId`` (3629 rows); Percolator's
                                        ``spectrum_query/@spectrum`` (728)          tables' ``PSMId``; pout XML
                                                                                    ``psm/@p:psm_id`` and ``<psm_id>`` (2112
                                                                                    each); converter refuses both
ASCII control                           none                                        all ASCII; converter exit 0
======================================  ==========================================  ===========================================

*What it decides.* The runs folder and a spectra folder reach no file but
Comet's pepXML (and Percolator's ``<command_line>``, which unit 10e already
repairs), so the repair covers exactly the three attributes and the
refusal of a letter the code page holds is lifted for those two path kinds.
A spectrum file's name reaches the PIN through ``-N`` (Comet builds each
row's ``SpecId`` from it) and from there Percolator's tables and its pout
XML outside ``<command_line>``: those are not Comet's pepXML, the owner's
answer covers that file only, so a non-ASCII letter in a spectrum file's
name stays refused on Windows. The converter's Limelight XML holds none of
these paths. The product's mzTab is written by the product, from the
pepXML it reads. Release run 14's Windows document has the ``E9`` bytes at
exactly the offsets the measured layout predicts (387 and 889; 387, 588 and
909 with the spectra there too): the fixtures
``cometgui-tools/src/test/resources/fixtures/pepxml-code-page/`` are built
from it.

*What was built* (unit 10h). ``CometPepXmlRepair`` (``cometgui-tools``,
``org.cometgui.tools.comet``, a mutation target) is the one rule: Windows only
(off Windows the file is not read); strict UTF-8 throughout, or not declared
as Comet declares it, is *not needed*; exactly one start tag of each of the
three elements, carrying its attribute; every byte outside the three values
strict UTF-8, else *refused* naming the byte; the values decoded with the code
page from ``WindowsCodePage`` (never a replacement character); the copy read
to its end by ``CometPepXmlValidator``'s own hardened parser. ``run-comet``
applies it after Comet exits; the files and the record are on
:ref:`ref-provenance-format-comet-pepxml-repair`. The fixtures from run 14's
bytes, ASCII and UTF-8 left alone with no original written, an invalid byte
refused, code pages 1252, 1250 and 1251, and never off Windows are
``CometPepXmlRepairTest``; the stage, the record, separate decoys and the
readers are ``CometPepXmlRepairStageTest`` (a stand-in Comet that writes the
three paths through ``iconv -t CP1252``).

*Release checks* (``scripts/ci/release-platform-checks.sh``). Check **5d** now
grades what the product does: the ASCII control, a project under
``protéomique run`` and a spectrum in ``spectres é`` *prepared*; a project
under ``łódź`` and a spectrum in ``spectres ł`` (outside code page 1252) and a
spectrum named ``protéome.mzML`` *refused* by the Windows pepXML guard alone,
leaving no run directory, ``comet.params`` or Comet output. ``PreRunGuardProbe``
takes ``--force-code-page NAME`` beside ``--force-windows`` to show those
verdicts on Linux. Check **10** (new, graded, Windows only) runs
``PepXmlRepairRunProbe.java``: a real search with the fetched Comet 2026.03.0
through ``CometWorkflow.check``, ``prepare`` and ``start`` on the product's
workflow engine, from a project at ``<home>\AppData\Roaming\CometGUI\
projects\default`` with ``<home>`` plain (the control) and under
``protéomique run``, the spectrum also in ``<home>\spectres é`` in the third
case. It passes only if every case completes, the control needed no repair and
left no original, and each accented case was *repaired* with the code page read
at run time (``run-comet``'s detail and the run's setting equal to
``sun.jnu.encoding``), both files present with the SHA-256 ``files[]``
records, the copy holding "é" as UTF-8 and ``validate-comet-outputs`` counting
spectrum queries. Off Windows it prints why it is not run. Its grade and 5d's
are exercised by ``--self-test`` on unit 10h's verdicts and on each way they
can fail, release run 15's 5d verdicts among them.

*A step run again over its read-only outputs* (check **11**, graded, Windows
only; Phase 16 unit 16m, tier 1's ruling p16b-owner-1206, item 4). The
product makes a step's raw outputs read-only -- ``PercolatorSteps.makeReadOnly``,
which on a file system without POSIX permissions sets the DOS read-only
attribute -- and a step that runs again first clears that flag and then
deletes the earlier attempt's files (``deleteEarlierAttempt`` and
``clearReadOnly``, unit 16d), because Windows' ``DeleteFile`` refuses a
read-only file. On Linux every test of it uses a stand-in for that refusal
(``WindowsDelete``). Check 11 runs ``PepXmlRepairRunProbe.java``'s case
``rerun-home-e-acute``: check 10's ``home-e-acute`` search, after which
``run-comet`` has repaired the pepXML and made the original and the copy
read-only; then the same run again as the application's retry starts it
(``WorkflowRunPort.retry``): one byte appended to the run's ``k562_3.pin`` so
that a recorded result no longer matches, the engine's reuse check refusing
and offering the steps to run again, and that attempt started. It passes only
if the first attempt completed and repaired; both files carried the DOS
read-only attribute with no POSIX view, read through the DOS view; the control
-- a file of the probe's own made read-only by the product's
``RunResultFiles.makeReadOnly`` -- was refused by a bare ``Files.delete`` with
``AccessDeniedException`` (so the check can see the fix missing: without it,
``run-comet``'s delete is that delete); the reuse check refused with
``run-comet`` among the steps to run again; the retry's attempt succeeded with
no failure (every step run again succeeded, the rest reused), ``run-comet``'s
last ``stage.finished`` in attempt 2, succeeded and repaired;
and both files were replaced (modified later than the first attempt's) and
read-only again. A missing line is red. Off Windows it prints why it is not
run. Its grade is exercised by ``--self-test`` on eighteen transcripts, among
them the one the probe prints with the fix removed (``run-comet`` failed with
``AccessDeniedException``, nothing replaced); its sequence runs on Linux in
``CometPepXmlRepairStageTest#theReleaseChecksRetryReplacesTheReadOnlyFiles``
under ``WindowsDelete``, which is red with ``clearReadOnly`` removed from
``deleteEarlierAttempt``. Neither shows NTFS: the check's first run on NTFS is
a release run's, and none has run it yet.

.. _dev-e2e-failure-paths:

The failure-path map
====================

Gate item 4: "every failure-path scenario in the specification has a passing
test". ``scripts/e2e/failure-paths.toml`` lists the 25 scenarios of
``specification.rst``, *Failure-path scenarios*, in its words and order, each
with its status (``covered`` or ``partial``) and the tests that exercise it.
A test is a ``class#method`` id with a level (``gui-e2e``, ``gui``,
``integration``, ``unit+real``, ``unit``) and a run (``ordinary``, which
``scripts/build.sh`` runs, or ``e2e``). Most tests live in the module whose
behaviour they exercise -- ``cometgui-app``, ``cometgui-install``,
``cometgui-workflow`` and others -- and many predate Phase 14; units 8a and 8b
added the missing ones.

::

    bash scripts/e2e/check-failure-paths.sh
    bash scripts/e2e/check-failure-paths.sh --reports DIR... --scope all
    bash scripts/e2e/check-failure-paths.sh --self-test

The checker re-parses the specification's paragraph on every run, so a
scenario cannot be dropped, added or reworded in the map alone; requires every
mapped test to exist and not be ``@Disabled``; and, given surefire reports,
requires every mapped test in scope to have run and passed (a skip, a missing
report and a run of zero each fail). A ``partial`` scenario fails it unless
``--allow-partial`` is given. Today: 25 of 25 covered, 61 distinct tests in 12
test source trees, about 5 s for ``--self-test``.

**To add a test** for a scenario, add a ``[[scenario.test]]`` to that
scenario and run the checker; to change the list itself, the specification
changes first.

The suite found product defects that are recorded, not repaired, in this phase:
E9 to E15 below.

.. _dev-e2e-gate-harness:

The gate harness
================

``bash scripts/verify-e2e-gates.sh`` (P14-14; ``e2e`` in
``scripts/verify-all-gates.sh``, floor 48 graded checks) never works in the
working tree. It extracts ``git archive HEAD`` into ``_build/e2e-gate-sandbox``
-- so **uncommitted changes are not what it grades**, and it says so -- and
symlinks in the gitignored ``scratch/``, ``tools/`` and ``_build/m2repo``
(read offline, digested before and after). Every Maven run is started under a
child subreaper, so the real Comet, Percolator, PDV, Xvfb and CometGUI
processes the tests leave are found and ended; one that survives ``KILL`` is a
harness failure.

.. list-table::
   :header-rows: 1
   :widths: 10 14 76

   * - Control
     - Gate item
     - What it proves

   * - A
     - 1, 3
     - Both Tier A scenarios, once, under ``LC_ALL=C.UTF-8``: every ``@Test``
       method counted as **run** from that run's surefire XML against the
       source, none skipped, ``sun.jnu.encoding`` UTF-8, ``cometNotRerun``
       named. Its bytecode is the baseline every injection is compared with.
   * - L
     - 1
     - ``TierACanonicalScenarioTest`` with every locale variable removed fails
       before any step, naming the encoding.
   * - P
     - 2
     - ``build-app-image.sh`` in the sandbox; the archive's ``.sha256``
       verified before Tier B and after every control; the archive installed
       and smoke-tested, and ``smoke-installed.sh --self-test``. Since Phase
       16 unit 10a round 2 also the release end-to-end steps' two
       self-tests, each ``PASSED`` line matched whole:
       ``release_e2e_grade.py --self-test`` (the grader those steps depend
       on: a skip, zero tests, a failure or a retry graded red) and
       ``release-e2e.sh --self-test`` (its checks before Maven, on a
       stand-in tree in seconds: the package archive a byte away from the
       release, no canonical record or one naming another SHA-256, a kept
       report changed, step 27 skipped, Windows and macOS exiting 70). Since
       unit 10c round 3 also ``release-platform-checks.sh --self-test``
       (check 6's grade by case name over twelve fake transcripts: release
       run 9's green one and eleven red), its ``PASSED`` line and count
       matched whole; since unit 10f also its pre-run line (ten
       transcripts), and since unit 16m its check-11 line (eighteen
       transcripts), each matched whole.
   * - B
     - 2, 3
     - The three Tier B classes against that archive, every method run and
       passed; ``TierBLocaleControlTest`` shows the launched-process locale
       check failing through jpackage's native launcher, and the installed
       launcher repairing the locale.
   * - 4
     - 4
     - Every ``ordinary`` test the map names, run fresh; the checker graded
       over exactly those reports plus A's and B's (``--scope all``); its
       ``--self-test``.
   * - 6
     - 6
     - ``check-no-fixed-sleep.sh`` on the sandbox's compiled tree, and its
       ``--self-test``.
   * - 7
     - 7
     - ``release-no-test-bridge.sh`` on the clean archive, and its
       ``--self-test``.
   * - 3i
     - 3
     - ``PercolatorRerun.copy`` touching the first run's file: the no-XML
       Tier A test red at ``cometNotRerun`` on the disk assertion, the step
       before it green.
   * - 5q
     - 5
     - ``QValueFilter.classify``'s ``<=`` made ``<``: red at
       ``inclusiveCutoff``, while step 21 at 0.01 stays green.
   * - 5p
     - 5
     - ``ManifestWriter.render`` leaving the searched FASTA out of
       ``provenance.json``: red at step 28.
   * - 5b
     - 5
     - ``LimelightUploadClient`` skipping the final submit while the screen
       still says submitted -- a bypass the product's own guards do not catch:
       red at step 27.
   * - H
     - --
     - The harness itself: a missing anchor, an injection that reaches the
       source but not the bytecode, a green graded as red, a red without its
       expected words, and a real run without the opt-in in which every test
       was skipped -- each must be reported as a HARNESS FAILURE.
   * - C
     - --
     - Every restoration reached the bytecode: a recompile identical to the
       baseline, every damaged source back to its pristine digest, the archive
       still verifying, the shared repository's jars unchanged.

Each injection goes into **production code**: its anchor must match exactly
once, the compiled form of the damaged class must differ from the baseline and
every other compiled file must be identical, and the red must be in the named
test **with the expected failure's own words** -- a red for another reason is a
harness failure, never a pass. Gate item 5's three injections are in the
canonical Tier A test; 5q was first shown in Tier B too (unit 7).

**Cost.** Each scenario class runs once in its clean form; the injections rerun
only the Tier A test they need, and there is no final clean rerun (control C
proves the restorations instead). The run that signed off unit 9 graded 48
controls in 1084 s. The harness prints each control's time and the total on
its ``SUMMARY`` line.

``--only IDS`` runs named controls plus the clean Tier A run every one needs;
``--self-test`` runs H; ``--preflight`` checks the host and stops. Exit 0 every
control bit; 1 a control failed; 2 misuse; 3 the environment is not ready; 4 a
harness failure.

.. _dev-e2e-ci:

CI, D-006 and D-007
===================

**No pull-request or nightly job runs the end-to-end tier** (P14-13); only
the release job runs Tier B: green on Linux, and since Phase 16 unit 10c run
on Windows and macOS, where it has not passed (below). Its data is no longer
the reason: the test fixture directory, which the owner chose on 2026-11-12 for
local testing and CI alike (``D-006``, ``D-018``), is fetched on a runner by
``scripts/fixtures/fetch-fixture.sh`` since Phase 16 unit 7b, as the nightly's
fixture jobs do (:ref:`dev-test-fixtures-ci`). What a runner lacks is read from
the tests: a display (both tiers draw on the project-local Xvfb closure,
``ProjectXvfb``, which no CI step provisions), a Percolator 3.09 binary for
the no-XML scenarios (``RealPercolators.WRAPPER_309``, staged by hand under
``scratch/percolator/3.09``), and for Tier B the packaged artefact on the
runner. ``nightly-gui-tests.sh`` remains a stub that exits 70 and names what
it waits for, with the local command to run meanwhile; its owner is still
PHASE-14, and reassigning it is tier 1's decision. The release job's three
end-to-end steps have all three since Phase 16 unit 10a, on Linux: the
release artefact the job built, the display and Percolator 3.09 from pinned
sources, in the Debian 12 container (:ref:`dev-e2e-release-steps`); release
run 7 (2026-12-02, run 46819694076) ran them green on a hosted Linux runner.
On Windows and macOS (Phase 16 unit 10c) the runner's own desktop is the
display and the canonical step needs only the fixture; no Percolator 3.09 is
pinned there, so the no-XML step does not run. Release run 12 (2026-12-03,
run 47070252643) took the canonical step there as far as its ``install``
step, red on both (:ref:`dev-e2e-release-steps`).

``release-no-test-bridge.sh`` is real, and since Phase 16 unit 8 so are
``release-package.sh``, ``release-checksums.sh`` and, on Linux,
``release-smoke.sh`` (:ref:`dev-e2e-release-steps`), which provisions its own
display.

``D-007``: every upload in every test goes to the local fake on loopback
(``FakeLimelightServer``; see :ref:`dev-limelight-integration`). The nightly
sandbox slot, ``scripts/ci/nightly-limelight-sandbox.sh`` with its
``nightly.yml`` job, is wired and exits 70 while
``COMETGUI_LIMELIGHT_SANDBOX_URL`` is empty; there is no default URL. Naming a
sandbox is the owner's decision, and so is how its submit key reaches CI: the
workflow check forbids ``secrets.`` references.

.. _dev-e2e-gaps:

Known gaps and residue
======================

What the end-to-end tier does not prove, and what it found, stated plainly.
"Escalated" means reported to tier 1 for a decision or a later phase; nothing
below was changed in the product by Phase 14 except E3 and E4.

.. list-table::
   :header-rows: 1
   :widths: 10 90

   * - Item
     - Gap or finding

   * - Platforms
     - **The end-to-end tiers pass on Linux x86-64 only.** The macOS and
       Windows argfiles ran for the first time on the release runners in
       release run 2 (2026-12-01, run 46720987942): the ``.dmg`` and
       ``.msi`` built and checksummed, the macOS smoke test ran the
       installed application (red only on ``user.home``, M7/L7), the
       Windows smoke test stopped before installing. The macOS bundler
       rejects a version whose first number is zero (release run 1), hence
       1.0.0. Release run 6 (2026-12-02, run 46796853883) was green on all
       three runners through the smoke test and ``release-no-test-bridge.sh``.
       Since Phase 16 unit 10c the canonical and Limelight steps run Tier B
       on the Windows ``.msi`` and the macOS ``.dmg`` on those runners
       (:ref:`dev-e2e-tierb-platforms`). **AC-TST-07 is not met on
       Windows or macOS.** Phase 16 unit 10c stopped at tier 1's limit of two
       more release runs, graded PARTIAL (2026-12-03). Release run 12
       (2026-12-03, run 47070252643) reached this far
       (:ref:`dev-e2e-release-steps`): on Windows (job 144127524112) the
       ``.msi`` installed, the application launched with the bridge, and
       Comet 2026.03.0 installed and probed, then red at step 15 because the
       product's probe did not observe Percolator 3.07.1's ``XML_OUTPUT`` and
       ``XML_DECOY_OUTPUT``; on macOS (job 144127524130) the ``.dmg``
       installed, the application launched with the bridge, and Comet
       (native) and Percolator 3.07.1 (under Rosetta 2) installed and probed,
       then red at the ``install`` step's wait on the Run section, which named
       the managed Percolator 3.09, the product's default there before
       Limelight is enabled, as not installed. **Named remainders**, graded
       PARTIAL and never counted as passes: the canonical scenario beyond
       those points on Windows and macOS (its remaining steps, Limelight among
       them), including the harness's expectation that the two installs are
       enough, which holds only on Linux; the no-XML scenario off Linux, not
       in this release (no pinned Percolator 3.09 for Windows or macOS; the
       step exits 70 there); the locale control, which is Linux's only; and
       "ł" through the Windows interface, which rests on runner evidence only
       (below). **Two product findings, for tier 1:** on Windows the product's
       probe did not observe Percolator 3.07.1's XML capability on a hosted
       runner, cause not established, so Limelight out of the box on Windows
       is not shown (release run 12); and ``D-004`` requires the application
       to detect Apple silicon, verify Rosetta 2 before the Percolator stage
       and explain it, which the product did not do -- without Rosetta 2 the
       probe failed as ``EXECUTION_FAILED`` with no mention of Rosetta (unit
       10c round 3b). Unit 10d added the check
       (:ref:`dev-tool-registry-rosetta-2`); the macOS job's canonical
       ``install`` step records the product's PRESENT answer at the Percolator
       3.07.1 row (an observation line beginning ``D-004 Rosetta 2 check``),
       and the absent path cannot be shown on a hosted runner. On Windows, the code page: the fresh home's "é"
       runs through the scenario; a letter outside the code page ("ł") is
       recorded from the release smoke and platform checks only -- the
       application starts and stops cleanly with it in ``APPDATA`` and the
       launch directory (W1-W10, release runs 6-8), and a tool start that
       would carry it is refused before the tool starts (check 5b, release
       run 7; check 5c, release run 8). No Tier B step drives a "ł" path
       through the application's user interface: a Windows-only test class is
       refused by the flakiness policy (a platform condition that turns a test
       off on Linux).
   * - CI
     - The release job's three end-to-end steps run Tier B on Linux since
       Phase 16 unit 10a, against the exact release archive, in the Debian 12
       container (:ref:`dev-e2e-release-steps`); release run 7 (2026-12-02,
       run 46819694076, Linux job 143250041755) ran them green on a fresh
       hosted runner, and release run 12 (2026-12-03, run 47070252643, Linux
       job 144127523378) again. On Windows and macOS the canonical step has
       run since Phase 16 unit 10c and has not passed (Platforms, above).
       No pull-request or nightly job runs either tier: ``nightly-gui-tests.sh``
       is a stub (:ref:`dev-e2e-ci`).
   * - Smoke test
     - ``smoke-installed.sh`` runs on the release archive in
       ``release-smoke.sh`` since Phase 16 unit 8, on Linux; release run 7
       (Linux job 143250041755) ran it green, S1-S15 in 57 s in the Debian 12
       container. Its ``--self-test`` is run by the end-to-end harness's
       control P (:ref:`dev-e2e-gate-harness`). Tier B repeats its
       launch-environment, runtime and install-tree checks.
   * - E1
     - Tools are not installed automatically on Run: the product needs Comet
       and Percolator installed in the Tool Manager first (canonical step 15,
       ``AC-INS-02``). Escalated.
   * - E2
     - No project chooser; step 5 uses the default project. Escalated.
   * - E3
     - Sections never learned of an install after a garbage collection (a
       listener on a weakly held wrapper). **Repaired** in unit 2b.
   * - E4
     - The converter could not be installed under a non-ASCII home (its probe
       ran with an empty environment). **Repaired**.
   * - E5
     - With Comet's default top 5 the pinned converter refused this fixture's
       run (Comet lists one candidate twice for a spectrum). **Settled** by
       the owner on 2026-11-26: the merge keeps the first and leaves the
       repeat out (specification revision 22, ``R-CMT-06``; Phase 16 unit
       4d). The scenario runs at Comet's default again.
   * - E6
     - PDV drawing is **not proved in Tier B on this host**: the packaged
       application has no seam through which PDV can be given the project's
       X11 libraries, and the host has none. Tier B proves PDV is installed and
       launched from the installed runtime, failing only on ``libX11.so.6``.
       Tier A proves the drawing through its third seam.
   * - E7
     - When the packaged application's ``start`` fails, the process stays
       alive with no window. Escalated, not repaired.
   * - E8
     - Under a non-UTF-8 locale an accented ``XDG_DATA_HOME`` is dropped
       without a word and the tool cache goes under ``user.home``.
       **Repaired on Linux** in Phase 16 unit 8: the launcher starts the JVM
       in a UTF-8 locale (:ref:`dev-e2e-launcher-locale`), and
       ``TierBLocaleControlTest`` now asserts the install lands under the
       accented home. Under a JVM started in a non-UTF-8 locale some other way
       ``PlatformFileSystemAccess`` still drops the variable without a word.
   * - E9--E11
     - Found by the failure-path suite: a failed install never says why (E9);
       the pre-run path-length limit is not Comet's 511-byte limit (E10); the
       stepper shows Percolator "Running" after a Comet failure (E11).
       Escalated. **E9 repaired** in Phase 15 unit 1: the row, the port's
       offer and the console's log carry the failing install step and the
       cause's words, through the one redactor; ``NetworkUnavailableUiTest``
       asserts them word for word.
   * - E12
     - **Serious**: a run whose provenance could not be written was recorded
       SUCCEEDED. **Repaired** between Phases 14 and 15: such a run ends
       FAILED with the reason in the result, ``run.json`` and the event log,
       and the interface says so. Failure paths 17 and 18 map the tests
       (``SealFailureRunTest``, ``FileSizeLimitRunTest``,
       ``SealFailureUiTest``).
   * - E13--E15
     - A stale-lock takeover is never shown (E13); an interrupted run is
       labelled "running" (E14) and cannot be retried (E15). Escalated.
   * - GUI list
     - The end-to-end tier and the GUI suite together have not been audited
       item by item against the specification's *JavaFX GUI automation*
       list; the learned-weights chart it names does not exist
       (``WeightsPane`` draws none). ``AC-TST-05`` stays open on that.

See also :ref:`dev-testing` for the rest of the test suite and
:ref:`dev-traceability` for the evidence each acceptance criterion carries.
