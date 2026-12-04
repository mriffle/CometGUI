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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import org.cometgui.domain.ports.FileHashes;
import org.cometgui.domain.run.OutputBase;
import org.cometgui.domain.run.RunLayout;
import org.cometgui.domain.secrets.SecretRedactor;
import org.cometgui.provenance.events.ProvenanceEvent;
import org.cometgui.provenance.events.ProvenanceEventLogReader;
import org.cometgui.provenance.events.ProvenanceEventType;
import org.cometgui.tools.comet.CometOutputException;
import org.cometgui.tools.comet.PepXmlHitKey;
import org.cometgui.tools.comet.PepXmlHitRemoval;
import org.cometgui.tools.comet.PinMergeRecord;
import org.cometgui.workflow.engine.StepContext;
import org.cometgui.workflow.engine.StepFailedException;
import org.cometgui.workflow.state.EngineStep;

/**
 * The rows a PIN merge left out because Comet listed one candidate twice for a spectrum, and what
 * the run does about them ({@code R-CMT-06}, specification revision 22): the record, the words the
 * scientist reads, and the copy of Comet's pepXML the Limelight converter is given.
 *
 * <h2>The record</h2>
 *
 * <p>The {@code merge-pin} step's {@code stage.finished} event -- the merge's provenance event --
 * carries {@value #DROPPED_ROWS}, the number of rows left out (zero when nothing repeats), and for
 * the {@code n}-th, {@value #DROPPED_PREFIX}{@code <nnn>.} followed by {@value #FILE} (the per-file
 * PIN), {@value #SPECTRUM_FILE}, {@value #SCAN}, {@value #CHARGE}, {@value #PEPTIDE} (as Comet
 * wrote it), {@value #PSM_ID}, {@value #RANK}, {@value #LABEL} ({@code target} or {@code decoy}),
 * {@value #KEPT_PSM_ID} and {@value #KEPT_RANK} (the row kept). A run made before revision 22 has
 * no {@value #DROPPED_ROWS}.
 *
 * <h2>The words</h2>
 *
 * <p>Each row left out is one {@code warning.raised} event of the step, which the Provenance
 * section lists among the run's warnings, and the same sentence on the console ({@link
 * StepContext#warn}): {@link #inWords}.
 *
 * <h2>The copy for the converter</h2>
 *
 * <p>Comet's own pepXML and PIN files are left exactly as Comet wrote them. The Limelight converter
 * reads Comet's pepXML for the scores of each PSM Percolator scored and keeps, for one spectrum and
 * peptide, the <em>last</em> hit it reads; given Comet's file it would report the scores of the row
 * left out. So when the merge leaves out at least one row, the step writes {@value #DIRECTORY_NAME}
 * under the run's {@code inputs/} -- beside the merged PIN, the other file made from Comet's for a
 * tool to read -- with a copy of <em>every</em> pepXML Comet wrote for the run (the converter is
 * given a directory and reads each file it needs from it), each without the hits of the rows left
 * out of it ({@link PepXmlHitRemoval}, which checks each such hit against its row). The hits are
 * found from the same list the record holds: there is one list, made once by the merge. The event
 * carries {@value #COPY_DIRECTORY} and {@value #COPIES}, and for the {@code n}-th copy {@value
 * #COPY_PREFIX}{@code <nn>.} followed by {@value #COPY_SOURCE} (Comet's file), {@value
 * #COPY_SOURCE_SHA256}, {@value #COPY_FILE}, {@value #COPY_MD5}, {@value #COPY_SHA256} and {@value
 * #COPY_REMOVED}. A merge that leaves out nothing writes no copy, and the converter is given
 * Comet's own directory, which then holds nothing it would misread. A copy left by an earlier
 * attempt is deleted before the step runs again.
 */
public final class RepeatedRows {

    /** How many rows the merge left out. */
    public static final String DROPPED_ROWS = "merge.dropped-rows";

    /** Each row left out is under this prefix, its 1-based number in three digits and a dot. */
    public static final String DROPPED_PREFIX = "merge.dropped-";

    /** A row's per-file PIN. */
    public static final String FILE = "file";

    /** The spectrum file the row's PIN was searched from. */
    public static final String SPECTRUM_FILE = "spectrum-file";

    /** The row's scan. */
    public static final String SCAN = "scan";

    /** The row's charge. */
    public static final String CHARGE = "charge";

    /** The row's peptide, as Comet wrote it. */
    public static final String PEPTIDE = "peptide";

    /** The row's {@code SpecId}. */
    public static final String PSM_ID = "psm-id";

    /** The row's rank. */
    public static final String RANK = "rank";

    /** {@code target} or {@code decoy}. */
    public static final String LABEL = "label";

    /** The {@code SpecId} of the row kept. */
    public static final String KEPT_PSM_ID = "kept-psm-id";

    /** The rank of the row kept. */
    public static final String KEPT_RANK = "kept-rank";

    /** The directory of the copies, when there are any. */
    public static final String COPY_DIRECTORY = "merge.pepxml-copy.directory";

    /** How many copies there are. */
    public static final String COPIES = "merge.pepxml-copies";

    /** Each copy is under this prefix, its 1-based number in two digits and a dot. */
    public static final String COPY_PREFIX = "merge.pepxml-copy-";

    /** The Comet pepXML a copy was made from. */
    public static final String COPY_SOURCE = "source";

    /** That file's SHA-256 when the copy was made. */
    public static final String COPY_SOURCE_SHA256 = "source-sha256";

    /** The copy. */
    public static final String COPY_FILE = "file";

    /** The copy's MD5. */
    public static final String COPY_MD5 = "md5";

    /** The copy's SHA-256. */
    public static final String COPY_SHA256 = "sha256";

    /** How many hits the copy leaves out. */
    public static final String COPY_REMOVED = "removed";

    /** The copies' directory under the run's {@code inputs/}. */
    public static final String DIRECTORY_NAME = "pepxml";

    private RepeatedRows() {}

    /**
     * The directory the copies are written to.
     *
     * @param run the run
     * @return {@code inputs/pepxml} under the run's directory
     */
    public static Path directory(RunLayout run) {
        return Objects.requireNonNull(run, "run").inputsDirectory().resolve(DIRECTORY_NAME);
    }

    /**
     * What a row left out means, in words a scientist reads.
     *
     * @param row the row
     * @param spectrumFile the spectrum file its PIN was searched from
     * @return one sentence, naming the file, the scan, the charge and the peptide
     */
    public static String inWords(PinMergeRecord.Dropped row, Path spectrumFile) {
        Objects.requireNonNull(row, "row");
        return "Comet listed the same "
                + (row.decoy() ? "decoy " : "")
                + "peptide, "
                + row.modifiedPeptide()
                + ", twice for one spectrum -- scan "
                + row.scan()
                + " at charge "
                + row.charge()
                + " in "
                + Objects.requireNonNull(spectrumFile, "spectrumFile").getFileName()
                + " -- with two different scores. CometGUI kept the first listing (rank "
                + row.keptRank()
                + ") and left the second (rank "
                + row.rank()
                + ") out before Percolator, so the spectrum is scored once for that peptide."
                + " Comet's own files are unchanged.";
    }

    /** Deletes the copies an earlier attempt left, if any. */
    static void clear(RunLayout run) throws IOException {
        Path directory = directory(run);
        if (!Files.exists(directory, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }
        if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)) {
            Files.delete(directory);
            return;
        }
        try (Stream<Path> listed = Files.list(directory)) {
            for (Path file : listed.toList()) {
                Files.delete(file);
            }
        }
        Files.delete(directory);
    }

    /**
     * Records what the merge left out, says it, and writes the copies for the converter.
     *
     * @param context the {@code merge-pin} step's context
     * @param run the run
     * @param record the merge's record
     * @throws StepFailedException if a copy cannot be made, naming why; no copy is left
     * @throws IOException if a copy cannot be written or hashed
     */
    static void record(StepContext context, CometRun run, PinMergeRecord record)
            throws StepFailedException, IOException {
        RunLayout layout = run.layout();
        List<PinMergeRecord.Dropped> dropped = record.dropped();
        context.addDetail(DROPPED_ROWS, Integer.toString(dropped.size()));
        Map<Path, OutputBase> byPin = new LinkedHashMap<>();
        for (OutputBase output : run.outputs()) {
            byPin.put(layout.pinFile(output.base()), output);
        }
        for (int index = 0; index < dropped.size(); index++) {
            PinMergeRecord.Dropped row = dropped.get(index);
            OutputBase output =
                    Objects.requireNonNull(byPin.get(row.file()), "the PIN of a dropped row");
            String prefix = DROPPED_PREFIX + String.format(Locale.ROOT, "%03d", index + 1) + ".";
            context.addDetail(prefix + FILE, row.file().toString());
            context.addDetail(prefix + SPECTRUM_FILE, output.input().toString());
            context.addDetail(prefix + SCAN, Long.toString(row.scan()));
            context.addDetail(prefix + CHARGE, Integer.toString(row.charge()));
            context.addDetail(prefix + PEPTIDE, row.peptide());
            context.addDetail(prefix + PSM_ID, row.psmId());
            context.addDetail(prefix + RANK, Integer.toString(row.rank()));
            context.addDetail(prefix + LABEL, row.decoy() ? "decoy" : "target");
            context.addDetail(prefix + KEPT_PSM_ID, row.keptPsmId());
            context.addDetail(prefix + KEPT_RANK, Integer.toString(row.keptRank()));
            context.warn(inWords(row, output.input()));
        }
        if (dropped.isEmpty()) {
            return;
        }
        Path directory = Files.createDirectories(directory(layout));
        boolean separate = RunDeclarations.separateDecoys(run);
        int copies = 0;
        try {
            for (OutputBase output : run.outputs()) {
                Path pin = layout.pinFile(output.base());
                List<PepXmlHitRemoval.Removal> targets = new ArrayList<>();
                List<PepXmlHitRemoval.Removal> decoys = new ArrayList<>();
                for (PinMergeRecord.Dropped row : dropped) {
                    if (row.file().equals(pin)) {
                        (separate && row.decoy() ? decoys : targets).add(removal(row));
                    }
                }
                copies =
                        copy(
                                context,
                                run,
                                layout.pepXmlFile(output.base()),
                                directory,
                                targets,
                                copies);
                if (separate) {
                    copies =
                            copy(
                                    context,
                                    run,
                                    RunDeclarations.decoyPepXml(layout, output.base()),
                                    directory,
                                    decoys,
                                    copies);
                }
            }
        } catch (CometOutputException notCopied) {
            clear(layout);
            throw new StepFailedException(
                    "Comet's pepXML could not be copied without the "
                            + dropped.size()
                            + (dropped.size() == 1 ? " row" : " rows")
                            + " the merge left out, which the Limelight converter must not read: "
                            + notCopied.getMessage(),
                    notCopied);
        } catch (IOException | RuntimeException failed) {
            clear(layout);
            throw failed;
        }
        context.addDetail(COPY_DIRECTORY, directory.toString());
        context.addDetail(COPIES, Integer.toString(copies));
    }

    private static PepXmlHitRemoval.Removal removal(PinMergeRecord.Dropped row) {
        return new PepXmlHitRemoval.Removal(
                new PepXmlHitKey(row.scan(), row.charge(), row.rank()), row.peptide(), row.psmId());
    }

    private static int copy(
            StepContext context,
            CometRun run,
            Path source,
            Path directory,
            List<PepXmlHitRemoval.Removal> removals,
            int made)
            throws IOException {
        FileHashes before = run.hashes().rehash(source);
        Path target = directory.resolve(String.valueOf(source.getFileName()));
        PepXmlHitRemoval.Copy copy = PepXmlHitRemoval.write(source, target, removals);
        FileHashes after = run.hashes().rehash(source);
        if (!after.equals(before)) {
            throw new IOException(
                    "Comet's pepXML " + source + " changed while it was being copied");
        }
        FileHashes hashes = run.hashes().rehash(copy.copy());
        String prefix = COPY_PREFIX + String.format(Locale.ROOT, "%02d", made + 1) + ".";
        context.addDetail(prefix + COPY_SOURCE, source.toString());
        context.addDetail(prefix + COPY_SOURCE_SHA256, before.sha256());
        context.addDetail(prefix + COPY_FILE, copy.copy().toString());
        context.addDetail(prefix + COPY_MD5, hashes.md5());
        context.addDetail(prefix + COPY_SHA256, hashes.sha256());
        context.addDetail(prefix + COPY_REMOVED, Integer.toString(copy.removed()));
        return made + 1;
    }

    /**
     * What a run's merge recorded for the Limelight converter: the copies' directory and each copy
     * with its recorded checksums, when the merge left out at least one row.
     *
     * @param directory the copies' directory, as recorded
     * @param files each copy's file name with its recorded MD5 and SHA-256
     * @param droppedRows how many rows the merge left out
     */
    public record ForConverter(Path directory, Map<String, FileHashes> files, int droppedRows) {

        /**
         * Validates and copies.
         *
         * @throws NullPointerException if a component is {@code null}
         */
        public ForConverter {
            Objects.requireNonNull(directory, "directory");
            files = Map.copyOf(files);
        }
    }

    /**
     * What a searched run's merge recorded for the converter, read from its event log: the last
     * {@code merge-pin} event that finished other than skipped.
     *
     * @param searched the run whose Comet search and merge it was
     * @param redactor the secret rule set the event log is read with
     * @return the copies when the merge left out at least one row; empty when it left out none,
     *     when the run records no merge, or when it was made before revision 22 recorded what a
     *     merge leaves out -- in each of which Comet's own pepXML directory is what the converter
     *     reads, as before
     * @throws IOException if the event log cannot be read
     * @throws IllegalStateException if the merge's record is inconsistent -- rows left out and no
     *     copies, a copy without its checksums, or the merge's last run failed -- naming what
     */
    public static Optional<ForConverter> forConverter(RunLayout searched, SecretRedactor redactor)
            throws IOException {
        Objects.requireNonNull(searched, "searched");
        Objects.requireNonNull(redactor, "redactor");
        Path log = searched.eventLogFile();
        if (!Files.isRegularFile(log)) {
            return Optional.empty();
        }
        Map<String, String> merge = null;
        for (ProvenanceEvent event : ProvenanceEventLogReader.recover(log, redactor).events()) {
            Map<String, String> payload = event.payload();
            if (event.type() == ProvenanceEventType.STAGE_FINISHED
                    && EngineStep.MERGE_PIN.id().equals(payload.get(ProvenanceEvent.STAGE_KEY))
                    && !"skipped".equals(payload.get("state"))) {
                merge = payload;
            }
        }
        if (merge == null || !merge.containsKey(DROPPED_ROWS)) {
            return Optional.empty();
        }
        if (!"succeeded".equals(merge.get("state"))) {
            throw new IllegalStateException(
                    "the last merge of the PIN files recorded in "
                            + log
                            + " did not succeed, so what it left out of the merged PIN is not"
                            + " known");
        }
        int dropped = Integer.parseInt(merge.get(DROPPED_ROWS));
        if (dropped == 0) {
            return Optional.empty();
        }
        String directory = merge.get(COPY_DIRECTORY);
        String count = merge.get(COPIES);
        if (directory == null || count == null) {
            throw new IllegalStateException(
                    "the merge recorded in "
                            + log
                            + " left out "
                            + dropped
                            + " repeated rows and records no copy of Comet's pepXML without them");
        }
        Map<String, FileHashes> files = new LinkedHashMap<>();
        for (int index = 1; index <= Integer.parseInt(count); index++) {
            String prefix = COPY_PREFIX + String.format(Locale.ROOT, "%02d", index) + ".";
            String file = merge.get(prefix + COPY_FILE);
            String md5 = merge.get(prefix + COPY_MD5);
            String sha256 = merge.get(prefix + COPY_SHA256);
            if (file == null || md5 == null || sha256 == null) {
                throw new IllegalStateException(
                        "the merge recorded in "
                                + log
                                + " names pepXML copy "
                                + index
                                + " without its file and checksums");
            }
            files.put(String.valueOf(Path.of(file).getFileName()), new FileHashes(md5, sha256));
        }
        return Optional.of(new ForConverter(Path.of(directory), files, dropped));
    }
}
