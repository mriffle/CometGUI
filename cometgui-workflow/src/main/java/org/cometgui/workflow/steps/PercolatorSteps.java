/*
 * CometGUI -- Comet to Percolator proteomics search workflow with provenance.
 * Copyright (C) 2026 Michael Riffle and the University of Washington
 *
 * This program is free software: you can redistribute it and/or modify it
 * under the terms of the GNU General Public License, version 3, as published
 * by the Free Software Foundation. It is distributed WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 * PARTICULAR PURPOSE. See the GNU General Public License for details.
 *
 * The full licence is the LICENSE file at the root of this repository. If it
 * is missing, see <https://www.gnu.org/licenses/gpl-3.0.html>.
 *
 * SPDX-License-Identifier: GPL-3.0-only
 */

package org.cometgui.workflow.steps;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.DosFileAttributeView;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.cometgui.results.parser.LearnedWeights;
import org.cometgui.results.parser.PercolatorOutputException;
import org.cometgui.results.parser.ResultTableCounts;
import org.cometgui.results.parser.ResultTableReader;
import org.cometgui.results.parser.WeightsReader;
import org.cometgui.tools.comet.PinSummary;
import org.cometgui.tools.percolator.PercolatorArtefact;
import org.cometgui.tools.percolator.PercolatorPinCheck;
import org.cometgui.tools.percolator.PercolatorRefusedException;
import org.cometgui.tools.percolator.PoutCommandLineRepair;
import org.cometgui.tools.percolator.PoutDocument;
import org.cometgui.workflow.engine.Invocation;
import org.cometgui.workflow.engine.StepAction;
import org.cometgui.workflow.engine.StepContext;
import org.cometgui.workflow.engine.StepDeclaration;
import org.cometgui.workflow.engine.StepFailedException;

/**
 * The Percolator steps: resolving the selected build, running it once over the merged PIN, and
 * parsing what it wrote (design decisions P9-8, P9-9 and P9-10).
 *
 * <p>Percolator is launched only through {@link StepContext#invoke} -- the engine's one launcher --
 * and only after the merged PIN has passed {@link PercolatorPinCheck} with the run's one decoy
 * configuration. Its raw outputs are made read-only once it has succeeded and every one has been
 * checked ({@code R-PERC-07}); parsing reads them and never writes.
 */
final class PercolatorSteps {

    /** Write permissions, removed from each raw output on a POSIX file system. */
    private static final Set<PosixFilePermission> WRITE =
            EnumSet.of(
                    PosixFilePermission.OWNER_WRITE,
                    PosixFilePermission.GROUP_WRITE,
                    PosixFilePermission.OTHERS_WRITE);

    private PercolatorSteps() {}

    /**
     * {@code resolve-percolator}: the selected executable re-hashed -- never from the cache -- and
     * held to the SHA-256 it was selected at ({@code R-RUN-02}'s spirit); and, on Apple silicon, an
     * x86-64 Percolator held to a confirmed Rosetta 2 ({@code D-004}), checked now, immediately
     * before {@code run-percolator}, so the stage never meets a bad CPU type. A Percolator whose
     * path holds {@code &} or {@code <} and whose probe did not observe {@code XML_OUTPUT} -- a
     * managed build only when its manifest claims it -- is said, as a warning of the run, to leave
     * the run without Limelight export ({@link PreRunChecks#limelightFolderNotice}) -- a new search
     * and a derived rerun alike, since both run this step.
     */
    static final class ResolvePercolator implements StepAction {

        private final PercolatorRun run;

        ResolvePercolator(PercolatorRun run) {
            this.run = Objects.requireNonNull(run, "run");
        }

        @Override
        public StepDeclaration declaration() {
            return StepDeclaration.NOTHING;
        }

        @Override
        public void execute(StepContext context) throws StepFailedException, IOException {
            PercolatorSelection selection = run.choice().selection();
            Path executable = selection.executable();
            if (!Files.isRegularFile(executable) || !Files.isExecutable(executable)) {
                throw new StepFailedException(
                        "the selected Percolator executable "
                                + executable
                                + " does not exist or cannot be executed");
            }
            String now = run.hashes().rehash(executable).sha256();
            if (!now.equals(selection.sha256())) {
                throw new StepFailedException(
                        "the Percolator executable "
                                + executable
                                + " has SHA-256 "
                                + now
                                + ", but Percolator "
                                + selection.version().text()
                                + " was selected at "
                                + selection.sha256()
                                + "; it was replaced after it was selected, and is not run");
            }
            Optional<String> rosetta2 = PreRunChecks.rosetta2Refusal(run.rosetta2(), selection);
            if (rosetta2.isPresent()) {
                throw new StepFailedException(rosetta2.get());
            }
            PreRunChecks.limelightFolderNotice(selection).ifPresent(context::warn);
        }
    }

    /**
     * {@code run-percolator}: the archived settings verified, the merged PIN checked, then the one
     * invocation; afterwards every artefact the command lists must exist and hold bytes, nothing
     * else may be in the output directory -- no pout XML that was not asked for -- and each
     * artefact is made read-only.
     */
    static final class RunPercolator implements StepAction {

        private final PercolatorRun run;

        private final Deletion deletion;

        RunPercolator(PercolatorRun run) {
            this(run, Deletion.FILES);
        }

        private RunPercolator(PercolatorRun run, Deletion deletion) {
            this.run = Objects.requireNonNull(run, "run");
            this.deletion = Objects.requireNonNull(deletion, "deletion");
        }

        /**
         * The same step, deleting an earlier attempt's files through {@code deletion} -- the seam a
         * test stands Windows' delete in.
         */
        RunPercolator deletingWith(Deletion deletion) {
            return new RunPercolator(run, deletion);
        }

        @Override
        public StepDeclaration declaration() {
            return PercolatorDeclarations.runPercolator(run);
        }

        @Override
        public void execute(StepContext context)
                throws StepFailedException, IOException, InterruptedException {
            PercolatorSettingsFile.verify(
                    PercolatorDeclarations.settingsFile(run.layout()),
                    run.settings(),
                    run.hashes());
            PinSummary pin;
            try {
                pin = PercolatorPinCheck.check(run.layout().mergedPinFile(), run.decoys());
            } catch (PercolatorRefusedException refused) {
                throw new StepFailedException(refused.getMessage(), refused);
            }
            context.addDetail("pin.targets", Long.toString(pin.targets()));
            context.addDetail("pin.decoys", Long.toString(pin.decoys()));
            context.addDetail("pin.features", Integer.toString(pin.featureColumns().size()));

            Path out = Files.createDirectories(run.outputDirectory());
            for (Path artefact : run.command().artefacts().values()) {
                deleteEarlierAttempt(artefact, deletion);
            }
            if (run.mayRepairXml()) {
                deleteEarlierAttempt(
                        PercolatorDeclarations.poutXmlOriginal(run.layout()), deletion);
            }
            context.invoke(
                    new Invocation(
                            PercolatorDeclarations.INVOCATION,
                            run.tool(),
                            run.command().command()));

            Map<PercolatorArtefact, Path> artefacts = run.command().artefacts();
            for (Map.Entry<PercolatorArtefact, Path> artefact : artefacts.entrySet()) {
                Path file = artefact.getValue();
                if (!Files.isRegularFile(file) || Files.size(file) == 0) {
                    throw new StepFailedException(
                            "Percolator exited 0 but its "
                                    + PercolatorDeclarations.roleOf(artefact.getKey())
                                    + " file "
                                    + file
                                    + (Files.isRegularFile(file)
                                            ? " is empty"
                                            : " was not written"));
                }
            }
            List<String> unexpected = unexpected(out, artefacts);
            if (!unexpected.isEmpty()) {
                throw new StepFailedException(
                        "Percolator wrote "
                                + String.join(", ", unexpected)
                                + " in "
                                + out
                                + ", which its command did not ask for"
                                + (run.command().writesXml()
                                        ? ""
                                        : "; this run requested no pout XML and expects none"));
            }
            if (run.mayRepairXml()) {
                repairXml(context, artefacts.get(PercolatorArtefact.POUT_XML));
            }
            for (Path file : artefacts.values()) {
                makeReadOnly(file);
            }
            context.addDetail("outputs.count", Integer.toString(artefacts.size()));
            context.addDetail("outputs.read-only", "true");
        }

        /*
         * THE OWNER'S OPTION B OF 2026-12-03 (Phase 16 unit 10e), on Windows only: Percolator
         * 3.07.1 writes its <command_line> element in the code page under encoding="UTF-8", so
         * from an accented folder the document as written is unreadable.  PoutCommandLineRepair
         * decides; this writes.  Repaired: Percolator's file is renamed, byte for byte, to
         * pout.percolator-original.xml -- an optional output, hashed and recorded by the engine
         * with its role -- and the copy takes pout.xml, so every reader, the parse step and the
         * Limelight converter included, reads the copy, and the engine records the copy's digests
         * under pout.xml's role.  Not needed: nothing is written.  Refused: nothing is written and
         * the step fails with the rule's plain reason, naming the file.
         */
        private void repairXml(StepContext context, Path xml)
                throws StepFailedException, IOException {
            PoutCommandLineRepair.Verdict verdict = run.repair().judge(xml);
            if (verdict instanceof PoutCommandLineRepair.Refused refused) {
                throw new StepFailedException(refused.reason());
            }
            if (verdict instanceof PoutCommandLineRepair.Repaired repaired) {
                Path original = PercolatorDeclarations.poutXmlOriginal(run.layout());
                Files.move(xml, original);
                Files.write(xml, repaired.copy(), StandardOpenOption.CREATE_NEW);
                makeReadOnly(original);
                context.addDetail("pout.repair", "repaired");
                context.addDetail("pout.repair.element", PoutCommandLineRepair.ELEMENT);
                context.addDetail("pout.repair.code-page", repaired.codePage());
                context.addDetail("pout.repair.charset", repaired.charset());
                context.addDetail("pout.repair.original", original.toString());
                context.addDetail(
                        "pout.repair.original-sha256", run.hashes().rehash(original).sha256());
                context.addDetail("pout.repair.copy", xml.toString());
                context.addDetail("pout.repair.copy-sha256", run.hashes().rehash(xml).sha256());
                context.addDetail("pout.repair.command-line", repaired.commandLine());
                return;
            }
            context.addDetail(
                    "pout.repair",
                    "not needed: " + ((PoutCommandLineRepair.NotNeeded) verdict).why());
        }

        private static List<String> unexpected(Path out, Map<PercolatorArtefact, Path> artefacts)
                throws IOException {
            TreeSet<String> found = new TreeSet<>();
            try (Stream<Path> listed = Files.list(out)) {
                for (Path path : listed.toList()) {
                    if (!artefacts.containsValue(path)) {
                        found.add(String.valueOf(path.getFileName()));
                    }
                }
            }
            return new ArrayList<>(found);
        }
    }

    /**
     * How a step deletes a file: {@link Files#deleteIfExists} in the product. It is a seam, as the
     * repair rules are, so that a test can stand in Windows' delete, which refuses a file whose
     * read-only attribute is set -- a refusal no POSIX file system makes (Phase 16 unit 16d).
     */
    @FunctionalInterface
    interface Deletion {

        /** The product's. */
        Deletion FILES = Files::deleteIfExists;

        /**
         * Deletes a file if it exists.
         *
         * @param file the file
         * @throws IOException if it exists and cannot be deleted
         */
        void deleteIfExists(Path file) throws IOException;
    }

    /**
     * Deletes what an earlier attempt of a step wrote, before the step writes it again -- a retry,
     * or a step forced to run again. Raw outputs, and the originals a repair keeps, are read-only
     * ({@link #makeReadOnly}). On Windows the DOS read-only attribute makes the delete fail with
     * "access denied" -- {@link Files#delete} there calls Win32 {@code DeleteFile}, which refuses a
     * read-only file -- while on POSIX a delete needs only the folder's write permission. So the
     * flag is cleared first, through the same view that set it, and the file is then deleted.
     *
     * @param file the earlier attempt's file, which need not exist
     * @param deletion how the file is deleted
     * @throws IOException if the flag cannot be cleared or the file cannot be deleted
     */
    static void deleteEarlierAttempt(Path file, Deletion deletion) throws IOException {
        if (Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            clearReadOnly(file);
        }
        deletion.deleteIfExists(file);
    }

    /**
     * Undoes {@link #makeReadOnly}: the owner's write permission given back on a POSIX file system
     * when the file has none, the DOS read-only attribute cleared elsewhere. A file that is not
     * read-only is left as it is.
     *
     * @param file the file
     * @throws IOException if the change cannot be made
     */
    static void clearReadOnly(Path file) throws IOException {
        PosixFileAttributeView posix =
                Files.getFileAttributeView(
                        file, PosixFileAttributeView.class, LinkOption.NOFOLLOW_LINKS);
        if (posix != null) {
            Set<PosixFilePermission> permissions = EnumSet.noneOf(PosixFilePermission.class);
            permissions.addAll(posix.readAttributes().permissions());
            if (Collections.disjoint(permissions, WRITE)) {
                permissions.add(PosixFilePermission.OWNER_WRITE);
                posix.setPermissions(permissions);
            }
            return;
        }
        DosFileAttributeView dos =
                Files.getFileAttributeView(
                        file, DosFileAttributeView.class, LinkOption.NOFOLLOW_LINKS);
        if (dos != null && dos.readAttributes().isReadOnly()) {
            dos.setReadOnly(false);
        }
    }

    /**
     * Makes one raw output read-only ({@code R-PERC-07}): every write permission removed on a POSIX
     * file system, the DOS read-only attribute set elsewhere. Only the POSIX half has run; a retry
     * clears it again with {@link #deleteEarlierAttempt}.
     *
     * @param file the output
     * @throws IOException if neither view is available or the change cannot be made
     */
    static void makeReadOnly(Path file) throws IOException {
        PosixFileAttributeView posix =
                Files.getFileAttributeView(file, PosixFileAttributeView.class);
        if (posix != null) {
            Set<PosixFilePermission> permissions =
                    EnumSet.copyOf(posix.readAttributes().permissions());
            permissions.removeAll(WRITE);
            posix.setPermissions(permissions);
            return;
        }
        DosFileAttributeView dos = Files.getFileAttributeView(file, DosFileAttributeView.class);
        if (dos == null) {
            throw new IOException(
                    "the raw Percolator output "
                            + file
                            + " cannot be made read-only: its file system offers neither POSIX"
                            + " permissions nor a DOS read-only attribute");
        }
        dos.setReadOnly(true);
    }

    /**
     * {@code parse-percolator}: the PSM and peptide tables (target and decoy) through the one table
     * reader, the weights through the one weights reader -- the split count read from the file
     * ({@code R-PERC-09}) -- and the pout XML through the one pout reader when it was written. The
     * counts are recorded in the step's {@code stage.finished} event. Every file is only read.
     */
    static final class ParsePercolator implements StepAction {

        private final PercolatorRun run;

        ParsePercolator(PercolatorRun run) {
            this.run = Objects.requireNonNull(run, "run");
        }

        @Override
        public StepDeclaration declaration() {
            return PercolatorDeclarations.parsePercolator(run);
        }

        @Override
        public void execute(StepContext context) throws StepFailedException, IOException {
            Map<PercolatorArtefact, Path> artefacts = run.command().artefacts();
            try {
                for (PercolatorArtefact table :
                        List.of(
                                PercolatorArtefact.TARGET_PSMS,
                                PercolatorArtefact.TARGET_PEPTIDES,
                                PercolatorArtefact.DECOY_PSMS,
                                PercolatorArtefact.DECOY_PEPTIDES)) {
                    Path file = artefacts.get(table);
                    if (file != null) {
                        ResultTableCounts counts = ResultTableReader.forEach(file, row -> {});
                        String prefix = "tables." + PercolatorDeclarations.roleOf(table) + ".";
                        context.addDetail(prefix + "rows", Long.toString(counts.rows()));
                        context.addDetail(prefix + "known-q", Long.toString(counts.knownQValues()));
                        context.addDetail(
                                prefix + "unknown-q", Long.toString(counts.unknownQValues()));
                    }
                }
                Path weights = artefacts.get(PercolatorArtefact.WEIGHTS);
                if (weights == null) {
                    context.addDetail(
                            "weights.status",
                            PercolatorProvenance.weightsWarning(run.command()).orElseThrow());
                } else {
                    LearnedWeights learned = WeightsReader.read(weights);
                    context.addDetail("weights.splits", Integer.toString(learned.splitCount()));
                    context.addDetail(
                            "weights.features", Integer.toString(learned.featureNames().size()));
                }
            } catch (PercolatorOutputException refused) {
                throw new StepFailedException(refused.getMessage(), refused);
            }
            Path xml = artefacts.get(PercolatorArtefact.POUT_XML);
            if (xml == null) {
                context.addDetail("pout.status", "not requested");
                return;
            }
            PoutDocument pout = PoutDocument.read(xml);
            if (!pout.isPercolatorOutput()) {
                throw new StepFailedException(
                        "the pout XML "
                                + xml
                                + " is not Percolator output: its root element is "
                                + pout.rootElement()
                                + " in namespace "
                                + pout.namespace());
            }
            context.addDetail("pout.psms", Integer.toString(pout.psmCount()));
            context.addDetail("pout.peptides", Integer.toString(pout.peptideCount()));
            context.addDetail("pout.namespace", pout.namespace());
        }
    }
}
