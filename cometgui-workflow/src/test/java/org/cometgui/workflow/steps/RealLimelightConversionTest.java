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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.xml.XMLConstants;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import org.cometgui.domain.run.AttemptOutcome;
import org.cometgui.domain.run.IndexMode;
import org.cometgui.domain.run.RunIdentity;
import org.cometgui.domain.run.RunLayout;
import org.cometgui.domain.secrets.SecretRedactor;
import org.cometgui.domain.tools.InstallHandle;
import org.cometgui.domain.tools.InstallProgressListener;
import org.cometgui.domain.tools.NoManagedBuild;
import org.cometgui.domain.tools.ToolCapability;
import org.cometgui.domain.tools.ToolInstallState;
import org.cometgui.domain.tools.ToolManager;
import org.cometgui.domain.tools.ToolName;
import org.cometgui.domain.tools.ToolOffer;
import org.cometgui.domain.tools.ToolOrigin;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.params.comet.model.DecoySource;
import org.cometgui.params.percolator.PercolatorSettings;
import org.cometgui.params.percolator.resolution.DownstreamStage;
import org.cometgui.params.percolator.resolution.PercolatorResolver;
import org.cometgui.provenance.events.ProvenanceEvent;
import org.cometgui.provenance.events.ProvenanceEventLogReader;
import org.cometgui.provenance.events.ProvenanceEventType;
import org.cometgui.tools.api.JavaRuntime;
import org.cometgui.tools.api.ToolRunOutcome;
import org.cometgui.tools.api.ToolRunner;
import org.cometgui.tools.limelight.LimelightConverter;
import org.cometgui.workflow.engine.ReuseRefusedException;
import org.cometgui.workflow.engine.RunRequest;
import org.cometgui.workflow.engine.RunResult;
import org.cometgui.workflow.engine.StepStateListener;
import org.cometgui.workflow.limelight.LimelightConversions;
import org.cometgui.workflow.limelight.LimelightConverted;
import org.cometgui.workflow.limelight.LimelightProvisioning;
import org.cometgui.workflow.limelight.LimelightReadiness;
import org.cometgui.workflow.storage.LimelightSettings;
import org.cometgui.workflow.storage.LimelightSettingsStore;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.xml.sax.SAXException;

/**
 * Phase 12 gate item 1 and {@code AC-LL-02}, and gate item 5's model half, against a REAL CometGUI
 * run: Comet 2026.03.0 on the two K562 mzML and the identified-only cut of the committed fixture
 * FASTA ({@link RealComet#subset}, not for rates; {@code decoy_search = 1}), then Percolator 3.07.1
 * with Limelight conversion enabled, through the real engine and the real process service -- the
 * inputs of {@code RealPercolatorRunTest} -- then the REAL pinned converter v2.8.1 through {@link
 * LimelightConversions}, twice.
 *
 * <p>Everything asserted is computed here independently: the Limelight XML is validated by this
 * test against the {@code limelight-xml.xsd} it reads out of the pinned JAR itself; its {@code psm}
 * elements are counted with this test's own StAX reader against the target PSM rows of the run's
 * own {@code psms.tsv}, counted here; and its MD5 and SHA-256 are this test's own digests.
 */
@EnabledOnOs(
        value = OS.LINUX,
        disabledReason =
                "only the linux/x86-64 Comet and Percolator binaries have ever been executed in"
                        + " this project")
class RealLimelightConversionTest {

    static final String CONVERTER_JAR =
            "scratch/phase05/artefacts/v2.8.1__cometPercolator2LimelightXML.jar";

    static final String CONVERTER_SHA256 =
            "843573396ce0654a0ac81582b378c496923e49dde71f40d750d890947774ece1";

    @TempDir private static Path scratch;

    private static RealProject project;

    private static PreparedRun prepared;

    private static RunResult result;

    private static RunIdentity identity;

    private static Path jar;

    private static LimelightConversions conversions;

    private static LimelightReadiness readiness;

    private static LimelightConverted first;

    private static LimelightConverted second;

    private static byte[] viewStateBefore;

    private static Path fastaFile;

    private static PreparedRun alone;

    private static RunResult aloneResult;

    private static LimelightConverted aloneConverted;

    private static Path asBefore;

    @BeforeAll
    static void searchRescoreAndConvert()
            throws IOException, InterruptedException, RunBlockedException, ReuseRefusedException {
        Path root = scratch.toRealPath();
        Path comet = RealComet.stageComet(RealComet.NEWER, root.resolve("bin/comet"));
        Path inputs = Files.createDirectories(root.resolve("inputs"));
        List<Path> spectra = RealComet.spectra(inputs);
        Path fasta = RealComet.subset(inputs.resolve("subset.fasta"));
        fastaFile = fasta;
        Path percolator = RealPercolator.stage3071(root.resolve("bin/percolator-3.07.1"));
        Set<ToolCapability> probed = RealPercolator.probe("3.07.1", percolator);
        ToolOffer offer =
                RealPercolator.offer(
                        "3.07.1",
                        ToolOrigin.MANAGED,
                        percolator,
                        probed,
                        RealPercolator.ADVISORIES_3071);
        project = RealProject.create(root.resolve("project"));
        Set<DownstreamStage> limelight = EnumSet.of(DownstreamStage.LIMELIGHT_CONVERSION);
        PercolatorChoice choice =
                new PercolatorChoice(
                        new PercolatorSelection(offer, percolator, RealComet.sha256(percolator)),
                        PercolatorSettings.defaults(),
                        limelight,
                        PercolatorResolver.resolve(List.of(offer), limelight));
        prepared =
                project.prepare(
                        new SearchRequest(
                                        RealComet.model(
                                                RealComet.NEWER,
                                                fasta,
                                                DecoySource.COMET_INTERNAL_CONCATENATED,
                                                4),
                                        spectra,
                                        RealComet.selection(RealComet.NEWER, comet),
                                        IndexMode.NONE)
                                .withPercolator(choice));
        result =
                project.engine()
                        .start(
                                new RunRequest(
                                        project.store(),
                                        project.lock(),
                                        prepared.layout(),
                                        prepared.plan(),
                                        prepared.inputs(),
                                        Set.of(),
                                        prepared.actions(),
                                        RealProject.application(),
                                        prepared.settings()),
                                StepStateListener.NONE)
                        .await(RealProject.RUN_BOUND)
                        .orElseThrow();
        identity = project.store().read(prepared.layout()).identity();

        jar = stageConverter(root);
        conversions = conversions(project, jar);
        RunLayout layout = prepared.layout();
        viewStateBefore =
                Files.exists(layout.viewStateFile())
                        ? Files.readAllBytes(layout.viewStateFile())
                        : null;
        readiness =
                conversions.check(
                        layout, identity, LimelightSettingsStore.read(layout), Optional.empty());
        first =
                conversions.convert(
                        layout, identity, LimelightSettingsStore.read(layout), Optional.empty());
        conversions.saveSettings(
                layout,
                LimelightSettingsStore.read(layout)
                        .withQCutoff(LimelightSettings.parseCutoff("0.05")));
        second =
                conversions.convert(
                        layout, identity, LimelightSettingsStore.read(layout), Optional.empty());

        // Phase 16 unit 4e. The first run's files converted as the product converted them
        // before: every path absolute, the converter in its JAR's directory.
        asBefore = convertAsBefore(root, layout, fasta);
        // And a run of K562_4 alone (five results, the same cut), whose merge leaves nothing
        // out, so the converter is given Comet's own outputs/comet and no copy.
        alone =
                project.prepare(
                        new SearchRequest(
                                        RealComet.model(
                                                RealComet.NEWER,
                                                fasta,
                                                DecoySource.COMET_INTERNAL_CONCATENATED,
                                                4),
                                        List.of(spectra.get(1)),
                                        RealComet.selection(RealComet.NEWER, comet),
                                        IndexMode.NONE)
                                .withPercolator(choice));
        aloneResult = project.run(alone);
        aloneConverted =
                conversions.convert(
                        alone.layout(),
                        project.store().read(alone.layout()).identity(),
                        LimelightSettingsStore.read(alone.layout()),
                        Optional.empty());
    }

    /**
     * The pinned converter given the run's files by their absolute paths and run in its JAR's
     * directory -- the command the product ran before Phase 16 unit 4e -- writing beside the run.
     */
    private static Path convertAsBefore(Path root, RunLayout layout, Path fasta)
            throws IOException {
        Path out =
                Files.createDirectories(root.resolve("converted-as-before"))
                        .resolve("limelight-1.xml");
        List<String> arguments =
                List.of(
                        "-c",
                        layout.cometParamsFile().toString(),
                        "-p",
                        layout.root().resolve("outputs/percolator/pout.xml").toString(),
                        "-d",
                        layout.root().resolve("inputs/pepxml").toString(),
                        "-f",
                        fasta.toString(),
                        "-o",
                        out.toString(),
                        "-q",
                        "0.01");
        ToolRunOutcome ran =
                new ToolRunner(project.runner(), Duration.ofMinutes(5))
                        .run(
                                JavaRuntime.ofThisApplication()
                                        .jarCommand(jar, arguments, Map.of("LANG", "C.UTF-8")));
        assertEquals(0, ran.exitCode().orElse(-1), ran::joinedOutput);
        assertTrue(Files.isRegularFile(out), ran::joinedOutput);
        return out;
    }

    @AfterAll
    static void cleanUp() throws IOException {
        if (project != null) {
            project.close();
        }
    }

    /** The pinned converter v2.8.1, held to its SHA-256, staged as an installed tool's JAR. */
    static Path stageConverter(Path root) throws IOException {
        Path staged =
                Files.createDirectories(root.resolve("cache/limelight-converter/2.8.1"))
                        .resolve("cometPercolator2LimelightXML.jar");
        Path pinned = RealComet.repositoryRoot().resolve(CONVERTER_JAR);
        assertTrue(Files.isRegularFile(pinned), pinned + " is missing (gitignored scratch)");
        assertEquals(CONVERTER_SHA256, RealComet.sha256(pinned), "the pinned converter JAR");
        Files.copy(pinned, staged, StandardCopyOption.REPLACE_EXISTING);
        return staged;
    }

    /** The product's conversions over a project's own runner, hasher and console. */
    static LimelightConversions conversions(RealProject of, Path converterJar) throws IOException {
        return new LimelightConversions(
                new LimelightProvisioning(new InstalledConverter(converterJar)),
                of.runner(),
                of.hashes(),
                SecretRedactor.patternsOnly(),
                of.sink(),
                Clock.systemUTC(),
                RealPercolator.HOST,
                JavaRuntime.ofThisApplication(),
                LimelightConverter.DEFAULT_TIMEOUT,
                Set::of);
    }

    /** The Tool Manager's answer for an installed, verified converter at one JAR. */
    private record InstalledConverter(Path jar) implements ToolManager {

        @Override
        public List<ToolOffer> offers() {
            return List.of(
                    new ToolOffer(
                            ToolName.LIMELIGHT_CONVERTER,
                            ToolVersion.parse("2.8.1"),
                            ToolOrigin.MANAGED,
                            ToolInstallState.INSTALLED,
                            List.of(),
                            List.of(),
                            Optional.empty(),
                            Optional.of(jar),
                            OptionalLong.of(2_762_075L)));
        }

        @Override
        public List<NoManagedBuild> noManagedBuild() {
            return List.of();
        }

        @Override
        public InstallHandle install(
                ToolName tool, ToolVersion version, InstallProgressListener listener) {
            throw new UnsupportedOperationException("already installed");
        }

        @Override
        public ToolOffer registerLocalBinary(ToolName tool, Path executable) {
            throw new UnsupportedOperationException();
        }
    }

    private static List<ProvenanceEvent> events(ProvenanceEventType type) throws IOException {
        return ProvenanceEventLogReader.recover(
                        prepared.layout().eventLogFile(), SecretRedactor.patternsOnly())
                .events()
                .stream()
                .filter(event -> event.type() == type)
                .toList();
    }

    static List<String> argv(ProvenanceEvent event) {
        Map<String, String> payload = event.payload();
        int count = Integer.parseInt(payload.get(LimelightConversions.ARGV_COUNT));
        List<String> argv = new ArrayList<>(count);
        for (int index = 0; index < count; index++) {
            argv.add(payload.get(LimelightConversions.ARGV_PREFIX + index));
        }
        return argv;
    }

    static boolean adjacent(List<String> argv, String option, String value) {
        for (int index = 0; index + 1 < argv.size(); index++) {
            if (argv.get(index).equals(option) && argv.get(index + 1).equals(value)) {
                return true;
            }
        }
        return false;
    }

    private static String digest(Path file, String algorithm) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            try (InputStream in = Files.newInputStream(file)) {
                byte[] buffer = new byte[1 << 16];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    digest.update(buffer, 0, read);
                }
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException missing) {
            throw new IllegalStateException(missing);
        }
    }

    /** The target PSM rows of the run's own psms.tsv, counted here: lines after the header. */
    private static long targetPsmRows() throws IOException {
        List<String> lines =
                Files.readAllLines(
                        prepared.layout().root().resolve("outputs/percolator/psms.tsv"),
                        StandardCharsets.UTF_8);
        return lines.stream().skip(1).filter(line -> !line.isBlank()).count();
    }

    /** What this test reads from a Limelight XML with its own StAX reader. */
    private record Read(long psms, List<String> psmQFilters) {}

    private static Read read(Path file) throws IOException {
        XMLInputFactory factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        long psms = 0;
        List<String> filters = new ArrayList<>();
        try (InputStream in = Files.newInputStream(file)) {
            XMLStreamReader reader = factory.createXMLStreamReader(in);
            while (reader.hasNext()) {
                if (reader.next() == XMLStreamConstants.START_ELEMENT) {
                    String name = reader.getLocalName();
                    if ("psm".equals(name)) {
                        psms++;
                    } else if ("filterable_psm_annotation_type".equals(name)
                            && "q-value".equals(reader.getAttributeValue(null, "name"))) {
                        filters.add(reader.getAttributeValue(null, "default_filter_value"));
                    }
                }
            }
            reader.close();
        } catch (XMLStreamException malformed) {
            throw new IOException(malformed);
        }
        return new Read(psms, filters);
    }

    /** Valid against the schema this test reads out of the pinned JAR itself. */
    private static void validate(Path file) throws IOException, SAXException {
        SchemaFactory schemas = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        schemas.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        schemas.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            ZipEntry entry = zip.getEntry("limelight-xml.xsd");
            assertTrue(entry != null, "the converter JAR carries limelight-xml.xsd");
            try (InputStream xsd = zip.getInputStream(entry)) {
                Validator validator = schemas.newSchema(new StreamSource(xsd)).newValidator();
                validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
                validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
                validator.validate(new StreamSource(file.toFile()));
            }
        }
    }

    @Test
    @DisplayName(
            "gate 1, AC-LL-02: the real run's real conversion is a valid Limelight XML holding"
                    + " every target PSM of the run's own table, checksummed into provenance with"
                    + " this test's own MD5 and SHA-256, -q 0.01 and -d <run>/inputs/pepxml (the"
                    + " merge's copies without the one row Comet repeats); the run's PSM ids hold"
                    + " no directory, so the converter is given the run's own Percolator XML")
    void gate1ARealConversion() throws IOException, SAXException {
        assertEquals(
                AttemptOutcome.SUCCEEDED, result.outcome(), () -> result.failures().toString());
        assertTrue(readiness.ready(), () -> readiness.refusals().toString());
        RunLayout layout = prepared.layout();
        Path file = layout.root().resolve("outputs/limelight/limelight-1.xml");
        validate(file);
        Read read = read(file);
        long targets = targetPsmRows();
        ProvenanceEvent converted = events(ProvenanceEventType.LIMELIGHT_CONVERTED).get(0);
        Map<String, String> payload = converted.payload();
        List<String> argv = argv(converted);
        Path poutFile = layout.root().resolve("outputs/percolator/pout.xml");
        List<String> roles = new ArrayList<>();
        for (int input = 1; payload.containsKey("input." + input + ".role"); input++) {
            roles.add(payload.get("input." + input + ".role"));
        }
        assertAll(
                () -> assertEquals(file, first.file()),
                () -> assertTrue(targets > 0, "the run found target PSMs"),
                () -> assertEquals(targets, read.psms(), "every target PSM of psms.tsv"),
                () ->
                        assertTrue(
                                RunIdentifiers.assertIds(
                                                poutFile.toString(),
                                                RunIdentifiers.poutIds(poutFile),
                                                List.of("k562_3", "k562_4"))
                                        > targets,
                                "every psm_id of the run's Percolator XML -- each PSM's and each"
                                        + " peptide's -- is <base>_<scan>_<charge>_<rank>"),
                () ->
                        assertTrue(
                                adjacent(argv, "-p", "outputs/percolator/pout.xml"),
                                () -> "the converter reads the run's own pout.xml: " + argv),
                () ->
                        assertEquals(
                                List.of(
                                        "comet-params",
                                        "percolator-xml",
                                        "pepxml",
                                        "pepxml-for-converter",
                                        "pepxml",
                                        "pepxml-for-converter",
                                        "fasta"),
                                roles,
                                "no copy of the Percolator XML is made or recorded; Comet's"
                                        + " pepXML and the merge's copy without the left-out"
                                        + " row, for each file"),
                () ->
                        assertTrue(
                                !Files.exists(layout.limelightWorkDirectory())
                                        || RunEvidence.listing(layout.limelightWorkDirectory())
                                                .isEmpty(),
                                "and none is in the run's results/limelight"),
                () -> assertEquals(List.of("0.01"), read.psmQFilters()),
                () -> assertEquals(digest(file, "SHA-256"), payload.get("output.sha256")),
                () -> assertEquals(digest(file, "MD5"), payload.get("output.md5")),
                () -> assertEquals(digest(file, "SHA-256"), first.hashes().sha256()),
                () -> assertEquals(Long.toString(Files.size(file)), payload.get("output.size")),
                () -> assertEquals(Long.toString(targets), payload.get("output.psms")),
                () -> assertTrue(adjacent(argv, "-q", "0.01"), argv::toString),
                () ->
                        assertTrue(
                                adjacent(argv, "-d", "inputs/pepxml"),
                                () ->
                                        "the converter is given the merge's copies, not Comet's"
                                                + " own directory: "
                                                + argv),
                () ->
                        assertEquals(
                                List.of("k562_3_11483_2_3 repeats k562_3_11483_2_1"),
                                RepeatedPinRows.in(
                                        List.of(
                                                layout.pinFile("k562_3"),
                                                layout.pinFile("k562_4"))),
                                "the one row Comet repeats on the identified-only cut, found here"),
                () ->
                        assertEquals(
                                List.of("k562_3_11483_2_3 repeats k562_3_11483_2_1"),
                                RunEvidence.recordedRepeats(layout),
                                "the merge records exactly that row as left out (revision 22)"),
                () ->
                        assertEquals(
                                List.of("k562_3.pep.xml", "k562_4.pep.xml"),
                                RunEvidence.listing(RepeatedRows.directory(layout)),
                                "and writes a copy of each Comet pepXML for the converter"),
                () -> assertEquals("2.8.1", payload.get("tool.version")),
                () -> assertEquals(CONVERTER_SHA256, payload.get("converter.jar.sha256")),
                () -> assertEquals(digest(jar, "MD5"), payload.get("converter.jar.md5")),
                () ->
                        assertEquals(
                                digest(layout.cometParamsFile(), "SHA-256"),
                                payload.get("input.1.sha256")),
                () -> assertEquals("comet-params", payload.get("input.1.role")),
                () -> assertEquals("percolator-xml", payload.get("input.2.role")),
                () ->
                        assertEquals(
                                digest(
                                        layout.root().resolve("outputs/percolator/pout.xml"),
                                        "SHA-256"),
                                payload.get("input.2.sha256")),
                () ->
                        assertFalse(
                                Files.getPosixFilePermissions(file)
                                        .contains(
                                                java.nio.file.attribute.PosixFilePermission
                                                        .OWNER_WRITE),
                                "the kept file is read-only"),
                () ->
                        assertEquals(
                                1,
                                events(ProvenanceEventType.LIMELIGHT_CONVERTING).stream()
                                        .filter(
                                                event ->
                                                        event.payload()
                                                                .get("output.path")
                                                                .equals(file.toString()))
                                        .count()),
                () ->
                        assertTrue(
                                Files.readString(
                                                layout.root()
                                                        .resolve("logs/limelight-converter.log"))
                                        .contains("Validating Limelight XML"),
                                "the converter's own output is in its log"));
    }

    @Test
    @DisplayName(
            "gate 5: a changed Limelight cutoff reaches the next real conversion's -q and its"
                    + " file's PSM q-value filter, filters no PSM, and leaves the display filters"
                    + " alone")
    void gate5TheCutoffReachesTheRealFile() throws IOException, SAXException {
        RunLayout layout = prepared.layout();
        Path file = layout.root().resolve("outputs/limelight/limelight-2.xml");
        validate(file);
        Read read = read(file);
        ProvenanceEvent converted = events(ProvenanceEventType.LIMELIGHT_CONVERTED).get(1);
        List<String> argv = argv(converted);
        assertAll(
                () -> assertEquals(file, second.file()),
                () -> assertEquals(List.of("0.05"), read.psmQFilters()),
                () ->
                        assertEquals(
                                List.of("0.01"),
                                read(layout.root().resolve("outputs/limelight/limelight-1.xml"))
                                        .psmQFilters(),
                                "the first file is kept as it was"),
                () -> assertEquals(targetPsmRows(), read.psms(), "the cutoff filters nothing"),
                () -> assertTrue(adjacent(argv, "-q", "0.05"), argv::toString),
                () -> assertEquals("0.05", converted.payload().get("limelight.q-cutoff")),
                () ->
                        assertEquals(
                                digest(file, "SHA-256"), converted.payload().get("output.sha256")),
                () ->
                        assertEquals(
                                viewStateBefore == null,
                                !Files.exists(layout.viewStateFile()),
                                "the display filters' file is as it was"),
                () ->
                        assertTrue(
                                viewStateBefore == null
                                        || java.util.Arrays.equals(
                                                viewStateBefore,
                                                Files.readAllBytes(layout.viewStateFile()))),
                () ->
                        assertEquals(
                                "0.05", LimelightSettingsStore.read(layout).qCutoff().argument()));
    }

    /** The arguments the converter records for a run's files, named relative to the run. */
    private static String relativeArguments(String pepXml, int conversion, String cutoff) {
        return "-c parameters/comet.params -p outputs/percolator/pout.xml -d "
                + pepXml
                + " -f "
                + fastaFile
                + " -o outputs/limelight/limelight-"
                + conversion
                + ".xml.partial -q "
                + cutoff;
    }

    @Test
    @DisplayName(
            "Phase 16 unit 4e: the converter runs in the run's directory and is given the run's"
                    + " files relative to it, so the conversion_program arguments the REAL"
                    + " converter writes into the Limelight XML name no directory of this machine"
                    + " but the FASTA's -- with the merge's copies, and for a run that left"
                    + " nothing out, Comet's own outputs/comet")
    void theArgumentsNameTheRunsFilesRelativeToTheRun() throws IOException {
        RunLayout layout = prepared.layout();
        RunLayout aloneLayout = alone.layout();
        ProvenanceEvent converting = events(ProvenanceEventType.LIMELIGHT_CONVERTING).get(0);
        Map<String, String> payload = converting.payload();
        List<String> argv = argv(converting);
        List<String> inputPaths = new ArrayList<>();
        for (int input = 1; payload.containsKey("input." + input + ".path"); input++) {
            inputPaths.add(payload.get("input." + input + ".path"));
        }
        List<String> aloneArgv =
                argv(
                        ProvenanceEventLogReader.recover(
                                        aloneLayout.eventLogFile(), SecretRedactor.patternsOnly())
                                .events()
                                .stream()
                                .filter(
                                        event ->
                                                event.type()
                                                        == ProvenanceEventType.LIMELIGHT_CONVERTED)
                                .findFirst()
                                .orElseThrow());
        assertAll(
                () ->
                        assertEquals(
                                relativeArguments("inputs/pepxml", 1, "0.01"),
                                LimelightXmlComparison.attribute(
                                        first.file(), "conversion_program", "arguments"),
                                "the first conversion, exactly"),
                () ->
                        assertEquals(
                                relativeArguments("inputs/pepxml", 2, "0.05"),
                                LimelightXmlComparison.attribute(
                                        second.file(), "conversion_program", "arguments"),
                                "the second, at its own cutoff"),
                () ->
                        assertEquals(
                                AttemptOutcome.SUCCEEDED,
                                aloneResult.outcome(),
                                () -> aloneResult.failures().toString()),
                () ->
                        assertEquals(
                                List.of(),
                                RunEvidence.recordedRepeats(aloneLayout),
                                "K562_4 alone: the merge leaves nothing out"),
                () ->
                        assertFalse(
                                Files.exists(RepeatedRows.directory(aloneLayout)),
                                "and writes no copy"),
                () ->
                        assertEquals(
                                relativeArguments("outputs/comet", 1, "0.01"),
                                LimelightXmlComparison.attribute(
                                        aloneConverted.file(), "conversion_program", "arguments"),
                                "a run whose merge left nothing out: Comet's own directory"),
                () ->
                        assertEquals(
                                layout.root().toString(),
                                payload.get("process.working-directory"),
                                "the converter ran in the run's directory"),
                () ->
                        assertEquals(
                                List.of(
                                        "-c",
                                        "parameters/comet.params",
                                        "-p",
                                        "outputs/percolator/pout.xml",
                                        "-d",
                                        "inputs/pepxml",
                                        "-f",
                                        fastaFile.toString(),
                                        "-o",
                                        "outputs/limelight/limelight-1.xml.partial",
                                        "-q",
                                        "0.01"),
                                argv.subList(3, argv.size()),
                                "the record keeps the argument array exactly as it ran"),
                () ->
                        assertEquals(
                                List.of(jar.toString(), "-jar"),
                                List.of(argv.get(2), argv.get(1)),
                                "after the launcher, -jar and the JAR's absolute path"),
                () -> assertEquals("outputs/comet", aloneArgv.get(aloneArgv.indexOf("-d") + 1)),
                () ->
                        assertEquals(
                                List.of(
                                        layout.cometParamsFile().toString(),
                                        layout.root()
                                                .resolve("outputs/percolator/pout.xml")
                                                .toString(),
                                        layout.pepXmlFile("k562_3").toString(),
                                        layout.root()
                                                .resolve("inputs/pepxml/k562_3.pep.xml")
                                                .toString(),
                                        layout.pepXmlFile("k562_4").toString(),
                                        layout.root()
                                                .resolve("inputs/pepxml/k562_4.pep.xml")
                                                .toString(),
                                        fastaFile.toString()),
                                inputPaths,
                                "and every input by its absolute path"),
                () ->
                        assertEquals(
                                layout.root()
                                        .resolve("outputs/limelight/limelight-1.xml")
                                        .toString(),
                                payload.get("output.path")),
                () ->
                        assertFalse(
                                Files.readString(first.file(), StandardCharsets.UTF_8)
                                        .contains(runs(layout).toString()),
                                "the project's runs directory is nowhere in the file"),
                () ->
                        assertFalse(
                                Files.readString(aloneConverted.file(), StandardCharsets.UTF_8)
                                        .contains(runs(aloneLayout).toString()),
                                "nor in the other run's"));
    }

    /** The project's runs directory, which holds a run's. */
    private static Path runs(RunLayout layout) {
        return Objects.requireNonNull(layout.root().getParent(), "a run's directory has a parent");
    }

    @Test
    @DisplayName(
            "Phase 16 unit 4e: element by element, the file is the one the REAL converter writes"
                    + " from absolute paths in its JAR's directory, but for conversion_program's"
                    + " arguments and conversion date")
    void otherwiseTheFileIsTheOneAbsolutePathsWrite() throws IOException {
        Set<String> differences = LimelightXmlComparison.differences(first.file(), asBefore);
        String before =
                LimelightXmlComparison.attribute(asBefore, "conversion_program", "arguments");
        assertAll(
                () ->
                        assertEquals(
                                new TreeSet<>(
                                        List.of(
                                                "/limelight_input/conversion_program@arguments",
                                                "/limelight_input/conversion_program"
                                                        + "@conversion_date")),
                                new TreeSet<>(differences),
                                () -> "what differs: " + differences),
                () ->
                        assertTrue(
                                LimelightXmlComparison.elementCount(asBefore) > 10_000,
                                "a whole file is compared"),
                () ->
                        assertTrue(
                                before.contains(prepared.layout().root().toString()),
                                () ->
                                        "the comparison's own control: given absolute paths, the"
                                                + " converter records the run's directory: "
                                                + before));
    }
}
