/*
 * CometGUI -- Comet to Percolator proteomics search workflow with provenance.
 * Copyright (C) 2026 The CometGUI authors.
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

package org.cometgui.app.testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import javafx.application.Platform;
import org.cometgui.domain.ports.ProcessListener;
import org.cometgui.domain.ports.ProcessRunner;
import org.cometgui.domain.ports.ToolCommand;
import org.cometgui.params.comet.model.CometParameters;
import org.cometgui.params.comet.model.ValueOrigin;
import org.cometgui.tools.process.ProcessService;
import org.cometgui.tools.process.StartedProcess;

/**
 * The real inputs a GUI test searches -- the pinned Comet 2026.03.0 binary and the {@code D-006}
 * fixture -- each held to the SHA-256 recorded for it, and a process runner that records every
 * launch. Per-module test helpers are this project's convention (P8-1); the hashes are the ones
 * {@code handoffs/PHASE-08-worklog.rst} records, typed out here.
 *
 * <p>Files read outside this module: {@code scratch/phase05/artefacts/v2026.03.0__comet.linux.exe}
 * and both K562 mzML under {@code scratch/fixture}; the committed fixture FASTA {@value #FASTA} and
 * the accession list {@value #ACCESSIONS} that pins it ({@link #subset}, {@link #committed}); and,
 * for the end-to-end tiers, the test fixture directory {@value #FIXTURE_DIRECTORY} that {@code
 * scripts/fixtures/fetch-fixture.sh} makes -- both K562 mzML files as served and a copy of the
 * committed FASTA ({@link #fixtureSpectra}, {@link #fixtureFasta}; Phase 16 part 5d). A missing or
 * changed input FAILS the test; nothing skips.
 *
 * <p>The tests that cancel a search search the whole committed FASTA ({@link #committed}) with
 * {@link #LASTING}: a setting that makes Comet search long enough to be caught searching, never a
 * larger database or a delay (Phase 16 part 5b).
 *
 * <p>{@link #subset} is <strong>the identified-only cut -- NOT FOR RATES</strong>: the first
 * {@value #CUT_RECORDS} records of the committed FASTA, in its order and byte for byte, whose
 * accession the list marks {@value #KEPT_AS}. Tier 1's ruling of 2026-11-26: a search of it may
 * prove files, records, parsing, command lines, parameters and counts pinned as regression values;
 * never a rate of identification, a q-value calibration, a comparison with the acceptance floors or
 * a golden a user reads, because those proteins were chosen as the ones these spectra identify. A
 * test that needs a rate searches the whole committed FASTA. The committed file's digest, size and
 * record count are read from the list's header, not typed here; the cut's digest is typed once in
 * this module. The workflow module's {@code IdentifiedOnlyCut} is the same few lines; test classes
 * are not shared across modules (P8-1).
 */
public final class RealSearch {

    /** The release searched. */
    public static final String RELEASE = "2026.03.0";

    /** The pinned linux/x86-64 Comet 2026.03.0. */
    public static final String COMET_SHA256 =
            "ad93b4cf60c2ed7afc2f41b8a3a05567c3938d999f17deb7b3676bc1fa91e7ed";

    private static final String MIRRORED_COMET =
            "scratch/phase05/artefacts/v2026.03.0__comet.linux.exe";

    private static final String MZML_3 = "scratch/fixture/20100614_Velos1_TaGe_SA_K562_3.mzML";

    private static final String MZML_3_FETCHED =
            "cbd0c1b37fb990e6f44528278956306754145ff7318ec7f89fed3b4d3c9b0bc7";

    private static final String MZML_3_LF =
            "a562f6e642b2880bece3134c43aa9581124788926bd1b9305c2db0bb506954da";

    private static final String MZML_4 = "scratch/fixture/20100614_Velos1_TaGe_SA_K562_4.mzML";

    private static final String MZML_4_FETCHED =
            "d30aa5af4b15e1c927616fce4dacfd68c6249e6cc2b7461913481c12d8408cfa";

    private static final String MZML_4_LF =
            "602aad75e18257feabdb94ece0fa82e19e5f17153eee4fb89875976920855c82";

    /**
     * The test fixture directory {@code scripts/fixtures/fetch-fixture.sh} makes by default,
     * relative to the repository root: the one fixture the end-to-end tiers, the version matrix,
     * the determinism suite and the performance suite search.
     */
    public static final String FIXTURE_DIRECTORY = "scratch/fixture-ci";

    private static final String FIXTURE_MZML_3 =
            FIXTURE_DIRECTORY + "/20100614_Velos1_TaGe_SA_K562_3.mzML";

    private static final String FIXTURE_MZML_4 =
            FIXTURE_DIRECTORY + "/20100614_Velos1_TaGe_SA_K562_4.mzML";

    /** The file name of the committed FASTA, which the fixture directory holds a copy of. */
    public static final String FASTA_NAME = "uniprot-human-2026_02-k562-subset.fasta";

    private static final String FIXTURE_FASTA = FIXTURE_DIRECTORY + "/" + FASTA_NAME;

    private static final String REFILL_FIXTURE =
            " It is the gitignored test fixture (D-006); make it with bash"
                    + " scripts/fixtures/fetch-fixture.sh.";

    /** The committed fixture FASTA, relative to the repository root. */
    public static final String FASTA =
            "fixtures/human-k562-subset/uniprot-human-2026_02-k562-subset.fasta";

    /** The accession list whose header pins the FASTA, relative to the repository root. */
    public static final String ACCESSIONS = "fixtures/human-k562-subset/accessions.tsv";

    /** What the accession list calls the records the cut is taken from. */
    public static final String KEPT_AS = "identified";

    /** How many records so marked, from the first, the cut holds. */
    public static final int CUT_RECORDS = 500;

    /**
     * The SHA-256 of the identified-only cut: 392,463 bytes, the first record {@code
     * sp|P22626|ROA2_HUMAN}.
     */
    public static final String CUT_SHA256 =
            "c12a0261c8ae410cbaf7d5060e23a53c7d9a6d7f628d28422f102a09d978088e";

    /**
     * The search setting that makes a search of the committed FASTA last long enough to be
     * cancelled while Comet is searching: no enzyme rule ({@code search_enzyme_number = 0}, Comet's
     * {@code Cut_everywhere}), so every sub-sequence in the mass and length ranges is a candidate.
     * With one thread, Comet 2026.03.0 searches one K562 file this way for about 29 s after it
     * prints {@code Load spectra:} (29.0 to 29.8 s in ten runs, on all cores and on two; {@code
     * docs/developer/test_fixtures.rst}, "The tests that cancel a search"), where the release's own
     * trypsin takes about 6.4 s. A setting the parameter model accepts and validates, chosen in the
     * GUI tests in the Essentials view -- one choice, so a GUI test pays for one action; never a
     * sleep, a stand-in binary or a larger database.
     */
    public static final Map<String, String> LASTING = Map.of("search_enzyme_number", "0");

    private RealSearch() {}

    /**
     * The repository root, found by walking up to the directory holding {@code manifests}.
     *
     * @return the root
     */
    public static Path repositoryRoot() {
        Path cursor = Path.of("").toAbsolutePath();
        while (cursor != null && !Files.isDirectory(cursor.resolve("manifests"))) {
            cursor = cursor.getParent();
        }
        if (cursor == null) {
            throw new AssertionError("no repository root above " + Path.of("").toAbsolutePath());
        }
        return cursor;
    }

    /**
     * Stages the pinned Comet, executable, held to its SHA-256.
     *
     * @param destination where it goes
     * @return the executable
     * @throws IOException if it cannot be copied
     */
    public static Path stageComet(Path destination) throws IOException {
        Path mirrored = repositoryRoot().resolve(MIRRORED_COMET);
        assertTrue(
                Files.isRegularFile(mirrored),
                mirrored
                        + " does not exist. The mirror is gitignored; refill it by fetching the"
                        + " artefact from the URL in manifests/tools.json and checking its"
                        + " SHA-256. This test fails rather than skips.");
        Files.createDirectories(parentOf(destination));
        Files.copy(mirrored, destination, StandardCopyOption.REPLACE_EXISTING);
        Files.setPosixFilePermissions(
                destination,
                Set.of(
                        PosixFilePermission.OWNER_READ,
                        PosixFilePermission.OWNER_WRITE,
                        PosixFilePermission.OWNER_EXECUTE));
        assertEquals(COMET_SHA256, sha256(destination), "the staged Comet");
        return destination;
    }

    /**
     * The two K562 spectrum files, LF-repaired into a directory, each held to its hash.
     *
     * @param directory where they go
     * @return {@code k562_3.mzML} and {@code k562_4.mzML}
     * @throws IOException if they cannot be read or written
     */
    public static List<Path> spectra(Path directory) throws IOException {
        return List.of(
                lfCopy(MZML_3, MZML_3_FETCHED, MZML_3_LF, directory.resolve("k562_3.mzML")),
                lfCopy(MZML_4, MZML_4_FETCHED, MZML_4_LF, directory.resolve("k562_4.mzML")));
    }

    /**
     * The two K562 spectrum files of the test fixture directory, LF-repaired into a directory, each
     * held to its hash as served and again after the repair -- for the end-to-end tiers.
     *
     * @param directory where they go
     * @return {@code k562_3.mzML} and {@code k562_4.mzML}
     * @throws IOException if they cannot be read or written
     */
    public static List<Path> fixtureSpectra(Path directory) throws IOException {
        return List.of(
                lfCopy(FIXTURE_MZML_3, MZML_3_FETCHED, MZML_3_LF, directory.resolve("k562_3.mzML")),
                lfCopy(
                        FIXTURE_MZML_4,
                        MZML_4_FETCHED,
                        MZML_4_LF,
                        directory.resolve("k562_4.mzML")));
    }

    /**
     * The test fixture directory's FASTA, copied and held to the digest the committed accession
     * list pins -- for the end-to-end tiers. It is the committed FASTA's bytes, read from the
     * fixture directory so that the tiers search exactly what the matrix searches.
     *
     * @param destination where it goes
     * @return the copy
     * @throws IOException if it cannot be read or written
     */
    public static Path fixtureFasta(Path destination) throws IOException {
        Path fasta = repositoryRoot().resolve(FIXTURE_FASTA);
        assertTrue(Files.isRegularFile(fasta), fasta + " does not exist." + REFILL_FIXTURE);
        Files.createDirectories(parentOf(destination));
        Files.copy(fasta, destination, StandardCopyOption.REPLACE_EXISTING);
        assertEquals(
                pins().get("subset-sha256"),
                sha256(destination),
                "the copy of " + fasta + " at " + destination + ": not the committed FASTA");
        return destination;
    }

    /**
     * The identified-only cut of the committed fixture FASTA -- <strong>NOT FOR RATES</strong> (the
     * class comment says why) -- written to a file and held to {@link #CUT_SHA256}, after the
     * committed file is held to the digest, the size and the record count its accession list pins.
     *
     * @param destination where it goes
     * @return the cut
     * @throws IOException if a file cannot be read or written
     */
    public static Path subset(Path destination) throws IOException {
        Set<String> wanted = new HashSet<>();
        for (String line : accessionLines()) {
            String[] fields = line.split("\t", -1);
            if (!line.startsWith("#") && fields.length == 2 && KEPT_AS.equals(fields[1])) {
                wanted.add(fields[0]);
            }
        }
        List<String> records = records(committedBytes());
        StringBuilder cut = new StringBuilder();
        int taken = 0;
        for (String record : records) {
            String[] bars = record.split("\\|", 3);
            assertEquals(3, bars.length, "a header without an accession between bars: " + record);
            if (taken < CUT_RECORDS && wanted.contains(bars[1])) {
                cut.append(record);
                taken++;
            }
        }
        assertEquals(CUT_RECORDS, taken, "records of " + FASTA + " marked " + KEPT_AS);
        byte[] bytes = cut.toString().getBytes(StandardCharsets.ISO_8859_1);
        assertEquals(
                CUT_SHA256,
                sha256(bytes),
                "the first " + CUT_RECORDS + " records of " + FASTA + " marked " + KEPT_AS);
        Files.createDirectories(parentOf(destination));
        return Files.write(destination, bytes);
    }

    /**
     * The whole committed fixture FASTA, written to a file, held to the digest, the size and the
     * record count its accession list pins, before and after the copy.
     *
     * @param destination where it goes
     * @return the copy
     * @throws IOException if a file cannot be read or written
     */
    public static Path committed(Path destination) throws IOException {
        byte[] bytes = committedBytes();
        Files.createDirectories(parentOf(destination));
        Path copy = Files.write(destination, bytes);
        assertEquals(
                pins().get("subset-sha256"), sha256(copy), "the copy of " + FASTA + " at " + copy);
        return copy;
    }

    /**
     * A model with {@link #LASTING} applied, as the user's own values.
     *
     * @param model the model
     * @return the model, searching with no enzyme rule
     */
    public static CometParameters lasting(CometParameters model) {
        CometParameters lasting = model;
        for (Map.Entry<String, String> setting : new TreeMap<>(LASTING).entrySet()) {
            lasting = lasting.withText(setting.getKey(), setting.getValue(), ValueOrigin.USER);
        }
        return lasting;
    }

    /**
     * Holds the {@code comet.params} a Comet launch was given -- its {@code -P} argument -- to
     * {@link #LASTING}, so a search that was meant to last cannot quietly be the short one.
     *
     * @param argv the launch's argument array
     * @throws IOException if the file cannot be read
     */
    public static void assertLasting(List<String> argv) throws IOException {
        assertEquals(new TreeMap<>(LASTING), lastingIn(argv), () -> "the lasting setting: " + argv);
    }

    /**
     * Holds a {@code comet.params} -- a run's {@code parameters/comet.params}, which Comet is given
     * -- to {@link #LASTING}.
     *
     * @param cometParams the file
     * @throws IOException if it cannot be read
     */
    public static void assertLastingIn(Path cometParams) throws IOException {
        assertEquals(
                new TreeMap<>(LASTING),
                lastingIn(cometParams),
                "the lasting setting in " + cometParams);
    }

    /**
     * The values the {@code comet.params} of a Comet launch -- its one {@code -P} argument -- gives
     * the parameters {@link #LASTING} names, by name.
     *
     * @param argv the launch's argument array
     * @return the values written, sorted by name
     * @throws IOException if the file cannot be read
     */
    public static Map<String, String> lastingIn(List<String> argv) throws IOException {
        List<String> files =
                argv.stream()
                        .filter(arg -> arg.startsWith("-P"))
                        .map(arg -> arg.substring(2))
                        .toList();
        assertEquals(1, files.size(), () -> "one -P argument in " + argv);
        return lastingIn(Path.of(files.get(0)));
    }

    private static Map<String, String> lastingIn(Path cometParams) throws IOException {
        Map<String, String> written = new TreeMap<>();
        for (String line : Files.readAllLines(cometParams, StandardCharsets.UTF_8)) {
            int equals = line.indexOf('=');
            if (equals > 0 && !line.startsWith("#")) {
                String name = line.substring(0, equals).strip();
                if (LASTING.containsKey(name)) {
                    String value = line.substring(equals + 1);
                    int comment = value.indexOf('#');
                    written.put(name, (comment < 0 ? value : value.substring(0, comment)).strip());
                }
            }
        }
        return written;
    }

    /** The accession list's lines. */
    private static List<String> accessionLines() throws IOException {
        Path list = repositoryRoot().resolve(ACCESSIONS);
        assertTrue(Files.isRegularFile(list), list + " does not exist; it is a committed file");
        return Files.readAllLines(list, StandardCharsets.US_ASCII);
    }

    /** The values the accession list's header records, by name. */
    private static Map<String, String> pins() throws IOException {
        Map<String, String> pins = new LinkedHashMap<>();
        for (String line : accessionLines()) {
            if (line.startsWith("#")) {
                String[] fields = line.substring(1).strip().split("\t", -1);
                if (fields.length == 2) {
                    pins.put(fields[0], fields[1]);
                }
            }
        }
        return pins;
    }

    /**
     * The committed FASTA's bytes, held to the digest, the size and the record count the accession
     * list pins.
     */
    private static byte[] committedBytes() throws IOException {
        Map<String, String> pins = pins();
        Path fasta = repositoryRoot().resolve(FASTA);
        assertTrue(Files.isRegularFile(fasta), fasta + " does not exist; it is a committed file");
        byte[] committed = Files.readAllBytes(fasta);
        assertEquals(
                pins.get("subset-sha256"),
                sha256(committed),
                FASTA + " is not the file " + ACCESSIONS + " pins (subset-sha256)");
        assertEquals(pins.get("subset-bytes"), Integer.toString(committed.length), "subset-bytes");
        assertEquals(
                pins.get("subset-records"),
                Integer.toString(records(committed).size()),
                "subset-records");
        return committed;
    }

    /** A FASTA's records, each from its header line through the line before the next header. */
    private static List<String> records(byte[] fasta) {
        String text = new String(fasta, StandardCharsets.ISO_8859_1);
        List<String> records = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int next = text.indexOf("\n>", start);
            int end = next < 0 ? text.length() : next + 1;
            records.add(text.substring(start, end));
            start = end;
        }
        return records;
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError("every Java runtime provides SHA-256", impossible);
        }
    }

    private static Path lfCopy(String fixture, String fetchedSha256, String lfSha256, Path copy)
            throws IOException {
        Path fetched = repositoryRoot().resolve(fixture);
        assertTrue(
                Files.isRegularFile(fetched),
                fetched
                        + " does not exist. It is a local, gitignored input (D-006); refill it"
                        + (fixture.startsWith(FIXTURE_DIRECTORY)
                                ? " with bash scripts/fixtures/fetch-fixture.sh."
                                : " with python3 scripts/feasibility/fetch_ephemeral_input.py."));
        assertEquals(fetchedSha256, sha256(fetched), "the fetched " + fetched);
        byte[] bytes = Files.readAllBytes(fetched);
        ByteArrayOutputStream repaired = new ByteArrayOutputStream(bytes.length);
        for (byte value : bytes) {
            if (value != '\r') {
                repaired.write(value);
            }
        }
        Files.createDirectories(parentOf(copy));
        Files.write(copy, repaired.toByteArray());
        assertEquals(lfSha256, sha256(copy), "the LF-repaired copy of " + fetched);
        return copy;
    }

    private static Path parentOf(Path file) {
        Path parent = file.toAbsolutePath().getParent();
        if (parent == null) {
            throw new AssertionError(file + " has no directory");
        }
        return parent;
    }

    /**
     * The SHA-256 of a file, computed here, independently of the product's hasher.
     *
     * @param file the file
     * @return 64 lower-case hexadecimal characters
     * @throws IOException if it cannot be read
     */
    public static String sha256(Path file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[65536];
            try (InputStream in = Files.newInputStream(file)) {
                int read;
                while ((read = in.read(buffer)) >= 0) {
                    digest.update(buffer, 0, read);
                }
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError("every Java runtime provides SHA-256", impossible);
        }
    }

    /**
     * The product's own process service, with every launch recorded: its argument array, the
     * started process (for its pid), and whether it was launched on the JavaFX thread.
     */
    public static final class LaunchRecorder implements ProcessRunner {

        /** One launch. */
        public record Launch(List<String> argv, StartedProcess process, boolean onFxThread) {

            /** Copies the argument array. */
            public Launch {
                argv = List.copyOf(argv);
            }

            @Override
            public List<String> argv() {
                return List.copyOf(argv);
            }
        }

        private final ProcessService delegate;

        private final List<Launch> launches = Collections.synchronizedList(new ArrayList<>());

        private final List<Watch> watches = new CopyOnWriteArrayList<>();

        /** A line some launched tool will print, awaited. */
        private record Watch(String needle, CompletableFuture<String> seen) {}

        /**
         * A recorder in front of a process service.
         *
         * @param delegate the service
         */
        public LaunchRecorder(ProcessService delegate) {
            this.delegate = delegate;
        }

        @Override
        public StartedProcess start(ToolCommand command, ProcessListener listener)
                throws IOException {
            boolean onFx = Platform.isFxApplicationThread();
            ProcessListener watched =
                    new ProcessListener() {
                        @Override
                        public void onStandardOutput(String line) {
                            listener.onStandardOutput(line);
                            seen(line);
                        }

                        @Override
                        public void onStandardError(String line) {
                            listener.onStandardError(line);
                            seen(line);
                        }

                        @Override
                        public void onExit(int exitCode) {
                            listener.onExit(exitCode);
                        }
                    };
            StartedProcess started = delegate.start(command, watched);
            launches.add(new Launch(command.argv(), started, onFx));
            return started;
        }

        /**
         * A future completed with the first line a launched tool prints, from now on, that contains
         * a text.
         *
         * @param needle the text
         * @return the future
         */
        public CompletableFuture<String> lineContaining(String needle) {
            Watch watch = new Watch(needle, new CompletableFuture<>());
            watches.add(watch);
            return watch.seen();
        }

        private void seen(String line) {
            for (Watch watch : watches) {
                if (line.contains(watch.needle())) {
                    watch.seen().complete(line);
                }
            }
        }

        /**
         * Every launch, oldest first.
         *
         * @return the launches
         */
        public List<Launch> launches() {
            synchronized (launches) {
                return List.copyOf(launches);
            }
        }
    }
}
