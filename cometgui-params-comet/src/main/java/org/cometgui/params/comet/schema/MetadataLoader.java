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

package org.cometgui.params.comet.schema;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import org.cometgui.domain.tools.ToolVersion;
import org.cometgui.params.comet.parser.ParamsLineReader;
import org.cometgui.provenance.json.JsonParseException;
import org.cometgui.provenance.json.JsonReader;
import org.cometgui.provenance.json.JsonValue;

/**
 * Reads the curated metadata file into a {@link CuratedMetadata}, and refuses a file it cannot
 * stand behind.
 *
 * <p>The file is read with the project's one JSON reader, {@link JsonReader}, which accepts whole
 * numbers only; that is why every bound and default here is a JSON string. On top of JSON
 * well-formedness this loader enforces the metadata's own rules, and names the parameter and field
 * that broke one: every field present (JSON {@code null} where a value is absent) and no field it
 * does not know; a parameter name Comet could declare, used once; a non-blank display name and
 * help; a known category, kind, visibility, serialisation and validator; a serialisation the kind
 * allows; labelled, distinct choices for an enumerated kind and none for any other; a default that
 * fits its kind, its choices and its own bounds; bounds only on numeric kinds, with {@code min <=
 * max}; a version range starting at a curated version; related parameters that exist; an allow-list
 * entry with a reason, for a parameter that is not also modelled; and an enzyme-table section
 * consistent with the enzyme-reference parameters. {@code R-PARAM-04} is enforced here too: a
 * tolerance-pair member may not carry the generic ordering rule.
 *
 * <p>Each version record carries its variable-modification tuple layout ({@code R-PARAM-09}),
 * checked by {@link VariableModLayout}'s own rules, and its {@link ParameterOverride}s: what that
 * release says differently about a parameter -- its default, choices, inline comment, short help or
 * help reference. Each override must name a parameter whose range claims the version, once, with an
 * {@code https://} source; it must replace at least one field, and nothing but those five; every
 * field it replaces must pass the rule the curated field passes and must differ from the curated
 * field; and the version's resulting default must be one of the version's resulting choices. An
 * override may instead, or as well, record CometGUI's {@code startingValue} for the release: it
 * comes with the {@code decision} that made it ({@code D-} and three digits), must fit the
 * parameter as a default must, and must differ from the release's own default. A parameter named as
 * Comet names a tuple slot ({@code variable_mod} and two digits) must be of kind {@link
 * ValueKind#VARIABLE_MOD_TUPLE} and the other way round; and a tuple default must hold as many
 * fields as the layout of every version it claims, and residues that version's {@link
 * ResidueAlphabet} accepts. The alphabet ({@code variableModTuple.residueAlphabet}: {@code
 * characters} and an {@code https://} {@code source}) is checked by {@link ResidueAlphabet}'s own
 * rules.
 *
 * <p>The format is documented in {@code docs/developer/comet_parameter_schema.rst}; the
 * documentation generator reads the same file with Python's standard library.
 */
public final class MetadataLoader {

    /** The bundled metadata, on the class path. */
    public static final String RESOURCE = "/org/cometgui/params/comet/schema/comet-parameters.json";

    /** The only {@code schemaVersion} this loader reads. */
    public static final int SCHEMA_VERSION = 1;

    private static final Pattern NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    private static final Pattern WHOLE = Pattern.compile("-?[0-9]+");

    private static final Pattern NON_NEGATIVE_WHOLE = Pattern.compile("[0-9]+");

    /**
     * How Comet names a tuple slot: {@code LoadParameters} in {@code Comet.cpp} at {@code
     * v2026.02.2} (line 552) sends any name of fourteen characters starting {@code variable_mod} to
     * the tuple reader; this project requires the two characters to be digits.
     */
    private static final Pattern TUPLE_SLOT = Pattern.compile("variable_mod[0-9]{2}");

    private static final String HTTPS = "https://";

    private static final List<String> TOP_FIELDS =
            List.of(
                    "schemaVersion",
                    "description",
                    "versions",
                    "categories",
                    "enzymeTable",
                    "internal",
                    "parameters");

    private static final List<String> VERSION_FIELDS =
            List.of(
                    "version",
                    "marker",
                    "parameterPages",
                    "source",
                    "variableModTuple",
                    "overrides",
                    "ruleSeverities",
                    "valueMigrations",
                    "indexFormats");

    private static final List<String> OVERRIDE_REQUIRED = List.of("name", "source");

    private static final List<String> OVERRIDE_OPTIONAL =
            java.util.stream.Stream.concat(
                            ParameterOverride.FIELDS.stream(),
                            ParameterOverride.STARTING_FIELDS.stream())
                    .toList();

    private static final List<String> RULE_SEVERITY_FIELDS = List.of("rule", "severity", "source");

    private static final List<String> INDEX_FORMAT_FIELDS = List.of("readable", "source");

    private static final List<String> MIGRATION_REQUIRED =
            List.of("from", "action", "reason", "source");

    private static final List<String> MIGRATION_OPTIONAL =
            List.of("parameter", "value", "rule", "field", "becomes");

    private static final List<String> TUPLE_FIELDS = List.of("source", "fields", "residueAlphabet");

    private static final List<String> ALPHABET_FIELDS = List.of("characters", "source");

    private static final List<String> TUPLE_ENTRY_FIELDS = List.of("field", "kind", "pair");

    private static final List<String> CATEGORY_FIELDS = List.of("id", "displayName");

    private static final List<String> ENZYME_FIELDS =
            List.of("header", "helpUrl", "rowFormat", "senseChoices", "referencedBy");

    private static final List<String> CHOICE_FIELDS = List.of("value", "label");

    private static final List<String> INTERNAL_FIELDS = List.of("name", "reason");

    private static final List<String> RANGE_FIELDS = List.of("from", "through");

    private static final List<String> PARAMETER_FIELDS =
            List.of(
                    "name",
                    "displayName",
                    "category",
                    "kind",
                    "visibility",
                    "default",
                    "min",
                    "max",
                    "choices",
                    "shortHelp",
                    "inlineComment",
                    "helpUrl",
                    "versions",
                    "serialization",
                    "validators",
                    "aliases",
                    "related");

    private MetadataLoader() {}

    /**
     * Loads the metadata bundled with this module.
     *
     * @return the checked metadata
     * @throws InvalidMetadataException if the bundled file breaks a rule
     * @throws UncheckedIOException if it cannot be read
     */
    public static CuratedMetadata loadBundled() {
        try (InputStream in = MetadataLoader.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                throw new UncheckedIOException(
                        new IOException("the class path holds no " + RESOURCE));
            }
            return load(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException unreadable) {
            throw new UncheckedIOException("cannot read " + RESOURCE, unreadable);
        }
    }

    /**
     * Loads metadata from a document.
     *
     * @param json the metadata file's text
     * @return the checked metadata
     * @throws InvalidMetadataException if the document is not JSON or breaks a rule, naming the
     *     parameter or section and the field
     */
    public static CuratedMetadata load(String json) {
        JsonValue root;
        try {
            root = JsonReader.parse(json);
        } catch (JsonParseException notJson) {
            throw new InvalidMetadataException("the document", "(none)", notJson.getMessage());
        }
        Node top = Node.of(root, "the document", "(root)");
        top.onlyFields(TOP_FIELDS);
        long schemaVersion = top.number("schemaVersion");
        if (schemaVersion != SCHEMA_VERSION) {
            throw top.failure(
                    "schemaVersion",
                    "is "
                            + schemaVersion
                            + ", and this loader reads version "
                            + SCHEMA_VERSION
                            + " only");
        }
        top.text("description");
        List<PendingVersion> pending = versions(top);
        categories(top);
        List<ParameterDefinition> parameters =
                parameters(top, pending.stream().map(PendingVersion::record).toList());
        List<CometVersionRecord> versions = new ArrayList<>();
        for (PendingVersion version : pending) {
            versions.add(version.withOverrides(overrides(version, parameters)));
        }
        tupleDefaults(parameters, versions);
        List<CometVersionRecord> withMigrations = new ArrayList<>();
        for (int index = 0; index < versions.size(); index++) {
            CometVersionRecord record = versions.get(index);
            withMigrations.add(
                    record.withValueMigrations(
                            valueMigrations(
                                    pending.get(index).node(), record, versions, parameters)));
        }
        versions = withMigrations;
        List<InternalParameter> internal = internal(top, parameters);
        EnzymeTableMetadata enzymeTable = enzymeTable(top, parameters);
        return new CuratedMetadata(SCHEMA_VERSION, versions, parameters, internal, enzymeTable);
    }

    /**
     * A version record read before the parameters it overrides.
     *
     * @param record the record, without its overrides
     * @param node where it is, for reporting an override
     */
    private record PendingVersion(CometVersionRecord record, Node node) {

        CometVersionRecord withOverrides(Map<String, ParameterOverride> overrides) {
            return new CometVersionRecord(
                    record.version(),
                    record.marker(),
                    record.parameterPages(),
                    record.source(),
                    record.variableModTuple(),
                    overrides,
                    record.ruleSeverities(),
                    record.valueMigrations(),
                    record.indexFormats());
        }
    }

    private static Map<String, ParameterOverride> overrides(
            PendingVersion pending, List<ParameterDefinition> parameters) {
        Node version = pending.node();
        ToolVersion curated = pending.record().version();
        List<JsonValue> array = version.array("overrides");
        Map<String, ParameterOverride> overrides = new LinkedHashMap<>();
        for (int index = 0; index < array.size(); index++) {
            Node entry = Node.of(array.get(index), version.where(), "overrides[" + index + "]");
            entry.onlyFields(OVERRIDE_REQUIRED, OVERRIDE_OPTIONAL);
            String name = entry.text("name");
            Node named = entry.renamed(version.where() + " override for \"" + name + "\"");
            ParameterDefinition definition =
                    parameters.stream()
                            .filter(p -> p.name().equals(name))
                            .findFirst()
                            .orElseThrow(
                                    () -> named.failure("name", "is not a modelled parameter"));
            if (!definition.supportedVersions().contains(curated)) {
                throw named.failure(
                        "name",
                        "is not modelled for Comet "
                                + curated.text()
                                + ", so that version has nothing to override");
            }
            if (overrides.containsKey(name)) {
                throw named.failure("name", "is overridden twice");
            }
            String source = named.url("source");
            if (ParameterOverride.FIELDS.stream().noneMatch(named::has)
                    && ParameterOverride.STARTING_FIELDS.stream().noneMatch(named::has)) {
                throw named.failure(
                        "name",
                        "replaces no field; an override names at least one of "
                                + ParameterOverride.FIELDS
                                + " or a startingValue");
            }
            overrides.put(name, override(named, definition, source));
        }
        return overrides;
    }

    /**
     * One override's fields, each held to the rule its curated field keeps, each required to differ
     * from it, and the version's resulting default required to be one of its resulting choices.
     */
    private static ParameterOverride override(
            Node named, ParameterDefinition definition, String source) {
        Optional<List<Choice>> choices = Optional.empty();
        if (named.has("choices")) {
            List<Choice> listed = choices(named, definition.kind());
            if (listed.equals(definition.choices())) {
                throw unchanged(named, "choices", "choices");
            }
            choices = Optional.of(listed);
        }
        List<Choice> versionChoices = choices.orElse(definition.choices());
        Optional<String> defaultValue = Optional.empty();
        if (named.has("default")) {
            String value = named.string("default");
            if (value.equals(definition.defaultValue())) {
                throw unchanged(named, "default", "default \"" + value + "\"");
            }
            defaultValue = Optional.of(value);
        }
        checkDefault(
                named,
                definition.kind(),
                definition.serialization(),
                defaultValue.orElse(definition.defaultValue()),
                definition.minimum(),
                definition.maximum(),
                versionChoices);
        boolean replacesComment = named.has("inlineComment");
        Optional<String> inlineComment = Optional.empty();
        if (replacesComment) {
            inlineComment = inlineComment(named);
            if (inlineComment.equals(definition.inlineComment())) {
                throw unchanged(named, "inlineComment", "inline comment");
            }
        }
        Optional<String> shortHelp = Optional.empty();
        if (named.has("shortHelp")) {
            shortHelp = Optional.of(named.text("shortHelp"));
            if (shortHelp.get().equals(definition.shortHelp())) {
                throw unchanged(named, "shortHelp", "short help");
            }
        }
        Optional<String> helpUrl = Optional.empty();
        if (named.has("helpUrl")) {
            helpUrl = Optional.of(named.url("helpUrl"));
            if (helpUrl.get().equals(definition.detailedHelpRef())) {
                throw unchanged(named, "helpUrl", "help reference");
            }
        }
        Optional<String> startingValue = Optional.empty();
        Optional<String> decision = Optional.empty();
        if (named.has("startingValue") || named.has("decision")) {
            startingValue = Optional.of(named.string("startingValue"));
            decision = Optional.of(named.text("decision"));
            String releaseDefault = defaultValue.orElse(definition.defaultValue());
            if (startingValue.get().equals(releaseDefault)) {
                throw named.failure(
                        "startingValue",
                        "repeats the release's own default \""
                                + releaseDefault
                                + "\"; a starting value records only a departure from it");
            }
            checkDefault(
                    named,
                    "startingValue",
                    definition.kind(),
                    definition.serialization(),
                    startingValue.get(),
                    definition.minimum(),
                    definition.maximum(),
                    versionChoices);
        }
        try {
            return new ParameterOverride(
                    definition.name(),
                    source,
                    defaultValue,
                    choices,
                    shortHelp,
                    helpUrl,
                    replacesComment,
                    inlineComment,
                    startingValue,
                    decision);
        } catch (IllegalArgumentException refused) {
            throw named.failure("decision", refused.getMessage());
        }
    }

    private static InvalidMetadataException unchanged(Node named, String field, String what) {
        return named.failure(
                field,
                "repeats the parameter's own curated "
                        + what
                        + "; an override records only a difference");
    }

    private static List<PendingVersion> versions(Node top) {
        List<JsonValue> array = top.array("versions");
        if (array.isEmpty()) {
            throw top.failure(
                    "versions", "is empty; the metadata must name the Comet versions it describes");
        }
        List<PendingVersion> records = new ArrayList<>();
        Set<ToolVersion> seen = new HashSet<>();
        for (int index = 0; index < array.size(); index++) {
            Node node = Node.of(array.get(index), "versions[" + index + "]", "versions");
            node.onlyFields(VERSION_FIELDS);
            ToolVersion version = node.version("version");
            CometVersionMarker marker;
            try {
                marker = CometVersionMarker.parse(node.text("marker"));
            } catch (IllegalArgumentException unparseable) {
                throw node.failure("marker", unparseable.getMessage());
            }
            if (!marker.toolVersion().equals(version)) {
                throw node.failure(
                        "marker",
                        "\""
                                + marker.text()
                                + "\" is Comet "
                                + marker.toolVersion().text()
                                + ", not "
                                + version.text());
            }
            if (!seen.add(version)) {
                throw node.failure("version", version.text() + " is listed twice");
            }
            String parameterPages = node.url("parameterPages");
            String source = node.url("source");
            VariableModLayout layout = tupleLayout(node);
            records.add(
                    new PendingVersion(
                            new CometVersionRecord(version, marker, parameterPages, source, layout)
                                    .withRuleSeverities(ruleSeverities(node))
                                    .withIndexFormats(indexFormats(node)),
                            node));
        }
        return records;
    }

    /**
     * A version record's {@code valueMigrations}: what migration into this release does with
     * particular values written for another. Each entry is held to its form against the two
     * releases it joins -- a choice of an enumerated parameter both model, or a well-formed rule
     * identifier and a tuple field both releases' layouts have. Which rules exist is the
     * validator's to know, so migration refuses an identifier that names none.
     */
    private static List<ValueMigration> valueMigrations(
            Node version,
            CometVersionRecord record,
            List<CometVersionRecord> all,
            List<ParameterDefinition> parameters) {
        List<JsonValue> array = version.array("valueMigrations");
        List<ValueMigration> migrations = new ArrayList<>();
        Set<String> matched = new HashSet<>();
        for (int index = 0; index < array.size(); index++) {
            Node entry =
                    Node.of(array.get(index), version.where(), "valueMigrations[" + index + "]");
            entry.onlyFields(MIGRATION_REQUIRED, MIGRATION_OPTIONAL);
            Node named = entry.renamed(version.where() + " value migration " + index);
            ToolVersion from = named.version("from");
            if (from.equals(record.version())) {
                throw named.failure(
                        "from",
                        "is this record's own version; a value migration carries a value written"
                                + " for another release");
            }
            CometVersionRecord source =
                    all.stream()
                            .filter(r -> r.version().equals(from))
                            .findFirst()
                            .orElseThrow(
                                    () ->
                                            named.failure(
                                                    "from",
                                                    "is Comet "
                                                            + from.text()
                                                            + ", which the metadata does not"
                                                            + " describe"));
            ValueMigration.Action action = named.constant("action", ValueMigration.Action.class);
            String reason = named.text("reason");
            String url = named.url("source");
            boolean byValue = named.has("parameter");
            if (byValue == named.has("rule")) {
                throw named.failure(
                        "parameter",
                        "an entry is matched by \"parameter\" and \"value\", or by \"rule\":"
                                + " exactly one");
            }
            Optional<String> becomes = Optional.empty();
            if (named.has("becomes")) {
                if (action != ValueMigration.Action.CONVERT) {
                    throw named.failure(
                            "becomes", "is given, and only a CONVERT entry has a target text");
                }
                becomes = Optional.of(named.string("becomes"));
            } else if (action == ValueMigration.Action.CONVERT) {
                throw named.failure("becomes", "is missing; a CONVERT entry names the target text");
            }
            Said said = new Said(action, becomes, reason, url);
            ValueMigration migration =
                    byValue
                            ? byValue(named, source, record, parameters, said)
                            : byRule(named, source, record, said);
            if (!matched.add(from.text() + " " + migration.matches())) {
                throw named.failure(
                        byValue ? "value" : "rule",
                        migration.matches() + " is matched a second time for Comet " + from.text());
            }
            migrations.add(migration);
        }
        return migrations;
    }

    /** What a value migration does and why, read before what it matches. */
    private record Said(
            ValueMigration.Action action, Optional<String> becomes, String reason, String url) {}

    private static ValueMigration byValue(
            Node named,
            CometVersionRecord source,
            CometVersionRecord target,
            List<ParameterDefinition> parameters,
            Said said) {
        Optional<String> becomes = said.becomes();
        if (named.has("field")) {
            throw named.failure(
                    "field", "is given, and only an entry matched by rule names a tuple field");
        }
        String name = named.text("parameter");
        String value = named.string("value");
        ParameterDefinition curated =
                parameters.stream()
                        .filter(p -> p.name().equals(name))
                        .findFirst()
                        .orElseThrow(
                                () -> named.failure("parameter", "is not a modelled parameter"));
        for (CometVersionRecord release : List.of(source, target)) {
            if (!curated.supportedVersions().contains(release.version())) {
                throw named.failure(
                        "parameter",
                        name + " is not modelled for Comet " + release.version().text());
            }
        }
        if (!curated.kind().isEnumeration()) {
            throw named.failure(
                    "parameter",
                    name
                            + " is of kind "
                            + curated.kind()
                            + "; an entry matched by value names a choice of an enumerated"
                            + " parameter");
        }
        if (!isChoice(curated, source, value)) {
            throw named.failure(
                    "value",
                    "\""
                            + value
                            + "\" is not one of Comet "
                            + source.version().text()
                            + "'s choices for "
                            + name);
        }
        if (becomes.isPresent()) {
            if (!isChoice(curated, target, becomes.get())) {
                throw named.failure(
                        "becomes",
                        "\""
                                + becomes.get()
                                + "\" is not one of Comet "
                                + target.version().text()
                                + "'s choices for "
                                + name);
            }
            if (becomes.get().equals(value)) {
                throw named.failure(
                        "becomes", "repeats the value; a conversion writes another one");
            }
        } else if (said.action() == ValueMigration.Action.NOTICE
                && !isChoice(curated, target, value)) {
            throw named.failure(
                    "value",
                    "\""
                            + value
                            + "\" is not one of Comet "
                            + target.version().text()
                            + "'s choices, so it cannot be carried unchanged; convert or flag"
                            + " it");
        }
        return new ValueMigration(
                source.version(),
                Optional.of(name),
                Optional.of(value),
                Optional.empty(),
                said.action(),
                Optional.empty(),
                becomes,
                said.reason(),
                said.url());
    }

    /** Whether a text is one of a release's own choices for a parameter, its override applied. */
    private static boolean isChoice(
            ParameterDefinition curated, CometVersionRecord release, String text) {
        ParameterDefinition definition =
                release.override(curated.name()).map(o -> o.applyTo(curated)).orElse(curated);
        return definition.choices().stream().anyMatch(choice -> choice.value().equals(text));
    }

    private static ValueMigration byRule(
            Node named, CometVersionRecord source, CometVersionRecord target, Said said) {
        Optional<String> becomes = said.becomes();
        if (named.has("value")) {
            throw named.failure(
                    "value", "is given, and only an entry matched by a parameter names a value");
        }
        String rule = named.text("rule");
        if (!RuleSeverity.RULE_ID.matcher(rule).matches()) {
            throw named.failure("rule", "is not a rule identifier such as family.what_it_checks");
        }
        Optional<VariableModField> field = Optional.empty();
        if (becomes.isPresent()) {
            VariableModField rewritten = named.constant("field", VariableModField.class);
            for (CometVersionRecord release : List.of(source, target)) {
                if (release.variableModTuple().position(rewritten).isEmpty()) {
                    throw named.failure(
                            "field",
                            "Comet "
                                    + release.version().text()
                                    + "'s variable-modification tuple has no "
                                    + rewritten.label()
                                    + " field");
                }
            }
            checkField(named, rewritten, becomes.get());
            field = Optional.of(rewritten);
        } else if (named.has("field")) {
            throw named.failure(
                    "field", "is given, and only an entry that converts rewrites a tuple field");
        }
        return new ValueMigration(
                source.version(),
                Optional.empty(),
                Optional.empty(),
                Optional.of(rule),
                said.action(),
                field,
                becomes,
                said.reason(),
                said.url());
    }

    /** A tuple field's new text: one value of the field's kind. */
    private static void checkField(Node named, VariableModField field, String text) {
        switch (field.kind()) {
            case INTEGER -> requireNumber(named, "becomes", text, true);
            case DECIMAL -> requireNumber(named, "becomes", text, false);
            case RESIDUES -> {
                if (text.isBlank() || text.chars().anyMatch(Character::isWhitespace)) {
                    throw named.failure("becomes", "\"" + text + "\" is not one residue token");
                }
            }
        }
    }

    /**
     * A version record's {@code ruleSeverities}: for each version-scoped validation rule, what the
     * release's binary does with what the rule checks. Which rules exist, and which of them are
     * version-scoped, is the validator's to know; here each entry is held to its form.
     */
    private static Map<String, RuleSeverity> ruleSeverities(Node version) {
        List<JsonValue> array = version.array("ruleSeverities");
        Map<String, RuleSeverity> severities = new LinkedHashMap<>();
        for (int index = 0; index < array.size(); index++) {
            Node entry =
                    Node.of(array.get(index), version.where(), "ruleSeverities[" + index + "]");
            entry.onlyFields(RULE_SEVERITY_FIELDS);
            String rule = entry.text("rule");
            Node named = entry.renamed(version.where() + " severity of rule \"" + rule + "\"");
            if (!RuleSeverity.RULE_ID.matcher(rule).matches()) {
                throw named.failure(
                        "rule", "is not a rule identifier such as family.what_it_checks");
            }
            if (severities.containsKey(rule)) {
                throw named.failure("rule", "is stated twice");
            }
            RuleSeverity.Level level = named.constant("severity", RuleSeverity.Level.class);
            severities.put(rule, new RuleSeverity(rule, level, named.url("source")));
        }
        return severities;
    }

    /**
     * A version record's {@code indexFormats}: the formats of existing {@code .idx} file the
     * release can search, each the {@code N} of a first line {@code Comet index database v<N>.},
     * and the {@code https://} reference to the release's reader. An empty list is legal: a release
     * that reads none of the versioned formats.
     */
    private static IndexFormats indexFormats(Node version) {
        Node formats =
                Node.of(version.required("indexFormats"), version.where(), "indexFormats")
                        .renamed(version.where() + " indexFormats");
        formats.onlyFields(INDEX_FORMAT_FIELDS);
        List<Integer> readable = new ArrayList<>();
        for (JsonValue element : formats.array("readable")) {
            if (!(element instanceof JsonValue.JsonNumber number)
                    || number.value() < 1
                    || number.value() > Integer.MAX_VALUE) {
                throw formats.failure(
                        "readable",
                        "must hold whole numbers of 1 or more: the N of the index formats"
                                + " (\"Comet index database vN\") the release reads");
            }
            int format = (int) number.value();
            if (readable.contains(format)) {
                throw formats.failure("readable", "lists format " + format + " twice");
            }
            readable.add(format);
        }
        return new IndexFormats(readable, Optional.of(formats.url("source")));
    }

    private static VariableModLayout tupleLayout(Node version) {
        Node layout =
                Node.of(version.required("variableModTuple"), version.where(), "variableModTuple");
        layout.onlyFields(TUPLE_FIELDS);
        String source = layout.url("source");
        List<VariableModLayout.Entry> entries = new ArrayList<>();
        List<JsonValue> array = layout.array("fields");
        for (int index = 0; index < array.size(); index++) {
            Node entry =
                    Node.of(
                            array.get(index),
                            version.where(),
                            "variableModTuple.fields[" + index + "]");
            entry.onlyFields(TUPLE_ENTRY_FIELDS);
            entries.add(
                    new VariableModLayout.Entry(
                            entry.constant("field", VariableModField.class),
                            entry.constant("kind", VariableModField.Kind.class),
                            entry.bool("pair")));
        }
        ResidueAlphabet alphabet = residueAlphabet(version, layout);
        try {
            return new VariableModLayout(entries, source, alphabet);
        } catch (IllegalArgumentException unusable) {
            throw version.failure("variableModTuple", unusable.getMessage());
        }
    }

    private static ResidueAlphabet residueAlphabet(Node version, Node layout) {
        String where = "variableModTuple.residueAlphabet";
        Node alphabet = Node.of(layout.required("residueAlphabet"), version.where(), where);
        alphabet.onlyFields(ALPHABET_FIELDS);
        String characters = alphabet.string("characters");
        String source = alphabet.url("source");
        try {
            return new ResidueAlphabet(characters, source);
        } catch (IllegalArgumentException unusable) {
            throw version.failure(where, unusable.getMessage());
        }
    }

    private static void tupleDefaults(
            List<ParameterDefinition> parameters, List<CometVersionRecord> versions) {
        for (ParameterDefinition definition : parameters) {
            if (definition.kind() != ValueKind.VARIABLE_MOD_TUPLE) {
                continue;
            }
            for (CometVersionRecord record : versions) {
                String value =
                        record.defaultOverride(definition.name()).orElse(definition.defaultValue());
                String[] tokens = value.split("\\s+");
                int fields = tokens.length;
                VariableModLayout layout = record.variableModTuple();
                int expected = layout.fields().size();
                if (!definition.supportedVersions().contains(record.version())) {
                    continue;
                }
                if (fields != expected) {
                    throw new InvalidMetadataException(
                            "parameter \"" + definition.name() + "\"",
                            "default",
                            "\""
                                    + value
                                    + "\" holds "
                                    + fields
                                    + " fields, and the tuple layout of Comet "
                                    + record.version().text()
                                    + " has "
                                    + expected);
                }
                String residues = tokens[layout.position(VariableModField.RESIDUES).orElseThrow()];
                Optional<Character> refused = layout.residueAlphabet().firstRefused(residues);
                if (refused.isPresent()) {
                    throw new InvalidMetadataException(
                            "parameter \"" + definition.name() + "\"",
                            "default",
                            "\""
                                    + value
                                    + "\" has the residues \""
                                    + residues
                                    + "\", and '"
                                    + refused.get()
                                    + "' is not in the residue alphabet of Comet "
                                    + record.version().text()
                                    + ": "
                                    + layout.residueAlphabet().describe());
                }
            }
        }
    }

    private static void categories(Node top) {
        List<JsonValue> array = top.array("categories");
        ParameterCategory[] expected = ParameterCategory.values();
        if (array.size() != expected.length) {
            throw top.failure(
                    "categories",
                    "lists "
                            + array.size()
                            + " categories, and the specification's Advanced mode has "
                            + expected.length
                            + ": "
                            + Arrays.stream(expected).map(ParameterCategory::id).toList());
        }
        for (int index = 0; index < expected.length; index++) {
            Node node = Node.of(array.get(index), "categories[" + index + "]", "categories");
            node.onlyFields(CATEGORY_FIELDS);
            String id = node.text("id");
            if (!id.equals(expected[index].id())) {
                throw node.failure(
                        "id", "is \"" + id + "\" where \"" + expected[index].id() + "\" belongs");
            }
            String displayName = node.text("displayName");
            if (!displayName.equals(expected[index].displayName())) {
                throw node.failure(
                        "displayName",
                        "is \""
                                + displayName
                                + "\" where \""
                                + expected[index].displayName()
                                + "\" belongs");
            }
        }
    }

    private static List<ParameterDefinition> parameters(
            Node top, List<CometVersionRecord> versions) {
        List<JsonValue> array = top.array("parameters");
        Map<String, ParameterDefinition> byName = new LinkedHashMap<>();
        Set<ToolVersion> curated = new HashSet<>();
        versions.forEach(record -> curated.add(record.version()));
        for (int index = 0; index < array.size(); index++) {
            Node unnamed = Node.of(array.get(index), "parameters[" + index + "]", "parameters");
            String name = unnamed.text("name");
            if (!NAME.matcher(name).matches()) {
                throw unnamed.failure("name", "\"" + name + "\" is not a name Comet could declare");
            }
            Node node = unnamed.renamed("parameter \"" + name + "\"");
            if (byName.containsKey(name)) {
                throw node.failure("name", "is defined twice");
            }
            node.onlyFields(PARAMETER_FIELDS);
            byName.put(name, parameter(node, name, curated));
        }
        for (ParameterDefinition definition : byName.values()) {
            Node node = new Node(null, "parameter \"" + definition.name() + "\"");
            Set<String> seen = new HashSet<>();
            for (String related : definition.related()) {
                if (related.equals(definition.name())) {
                    throw node.failure("related", "names the parameter itself");
                }
                if (!byName.containsKey(related)) {
                    throw node.failure(
                            "related", "names \"" + related + "\", which is not modelled");
                }
                if (!seen.add(related)) {
                    throw node.failure("related", "names \"" + related + "\" twice");
                }
            }
        }
        return List.copyOf(byName.values());
    }

    private static ParameterDefinition parameter(Node node, String name, Set<ToolVersion> curated) {
        String displayName = node.text("displayName");
        String categoryId = node.string("category");
        ParameterCategory category =
                ParameterCategory.fromId(categoryId)
                        .orElseThrow(
                                () ->
                                        node.failure(
                                                "category",
                                                "\""
                                                        + categoryId
                                                        + "\" is not one of "
                                                        + Arrays.stream(ParameterCategory.values())
                                                                .map(ParameterCategory::id)
                                                                .toList()));
        ValueKind kind = node.constant("kind", ValueKind.class);
        boolean slotName = TUPLE_SLOT.matcher(name).matches();
        if (slotName != (kind == ValueKind.VARIABLE_MOD_TUPLE)) {
            throw node.failure(
                    "kind",
                    slotName
                            ? "is " + kind + ", and Comet reads every variable_modNN as a tuple"
                            : "is VARIABLE_MOD_TUPLE, and Comet reads a tuple only under a"
                                    + " variable_modNN name");
        }
        VisibilityLevel visibility = node.constant("visibility", VisibilityLevel.class);
        SerializationRule serialization = node.constant("serialization", SerializationRule.class);
        if (!kind.allows(serialization)) {
            throw node.failure("serialization", serialization + " does not fit kind " + kind);
        }
        List<Choice> choices = choices(node, kind);
        Optional<String> minimum = bound(node, "min", kind);
        Optional<String> maximum = bound(node, "max", kind);
        if (minimum.isPresent()
                && maximum.isPresent()
                && new BigDecimal(minimum.get()).compareTo(new BigDecimal(maximum.get())) > 0) {
            throw node.failure("max", maximum.get() + " is below min " + minimum.get());
        }
        String defaultValue = node.string("default");
        checkDefault(node, kind, serialization, defaultValue, minimum, maximum, choices);
        String shortHelp = node.text("shortHelp");
        Optional<String> inlineComment = inlineComment(node);
        String helpUrl = node.url("helpUrl");
        VersionRange range = versionRange(node, curated);
        List<ValidatorId> validators = validators(node, kind);
        List<String> aliases = node.distinctTexts("aliases");
        List<String> related = node.distinctTexts("related");
        return new ParameterDefinition(
                name,
                displayName,
                category,
                kind,
                visibility,
                defaultValue,
                minimum,
                maximum,
                choices,
                shortHelp,
                inlineComment,
                helpUrl,
                range,
                serialization,
                validators,
                aliases,
                related);
    }

    /**
     * The curated comment the canonical writer puts after a value. It is written on the value's own
     * line after {@code #}, so it must be one line, and since the writer and the reader both trim
     * it, it may not be blank or carry white space at either end -- such a comment would not read
     * back as written.
     */
    private static Optional<String> inlineComment(Node node) {
        Optional<String> comment = node.optionalString("inlineComment");
        if (comment.isPresent()) {
            String text = comment.get();
            if (text.isBlank()) {
                throw node.failure("inlineComment", "is blank; write null for no comment");
            }
            if (text.contains("\n") || text.contains("\r")) {
                throw node.failure(
                        "inlineComment", "holds a line break; it is written on the value's line");
            }
            if (!text.equals(text.strip())) {
                throw node.failure(
                        "inlineComment", "has surrounding white space, which would not read back");
            }
        }
        return comment;
    }

    private static List<Choice> choices(Node node, ValueKind kind) {
        List<JsonValue> array = node.array("choices");
        if (kind.isEnumeration() && array.size() < 2) {
            throw node.failure("choices", "an enumerated kind needs at least two labelled choices");
        }
        if (!kind.isEnumeration() && !array.isEmpty()) {
            throw node.failure(
                    "choices", "kind " + kind + " is not enumerated, so it has no choices");
        }
        List<Choice> choices = new ArrayList<>();
        Set<String> values = new HashSet<>();
        for (int index = 0; index < array.size(); index++) {
            Node choice = Node.of(array.get(index), node.where(), "choices[" + index + "]");
            choice.onlyFields(CHOICE_FIELDS);
            String value = choice.text("value");
            String label = choice.text("label");
            if (kind == ValueKind.INTEGER_ENUM && !WHOLE.matcher(value).matches()) {
                throw node.failure(
                        "choices", "value \"" + value + "\" of an integer enum is not whole");
            }
            if (!values.add(value)) {
                throw node.failure("choices", "value \"" + value + "\" is listed twice");
            }
            choices.add(new Choice(value, label));
        }
        return choices;
    }

    private static Optional<String> bound(Node node, String field, ValueKind kind) {
        Optional<String> text = node.optionalString(field);
        if (text.isPresent()) {
            if (!kind.isBoundedNumeric()) {
                throw node.failure(
                        field, "is given, but kind " + kind + " is not a bounded number");
            }
            requireNumber(node, field, text.get(), kind.isWholeNumbers());
        }
        return text;
    }

    private static void checkDefault(
            Node node,
            ValueKind kind,
            SerializationRule serialization,
            String value,
            Optional<String> minimum,
            Optional<String> maximum,
            List<Choice> choices) {
        checkDefault(node, "default", kind, serialization, value, minimum, maximum, choices);
    }

    private static void checkDefault(
            Node node,
            String field,
            ValueKind kind,
            SerializationRule serialization,
            String value,
            Optional<String> minimum,
            Optional<String> maximum,
            List<Choice> choices) {
        if (!value.equals(value.strip())) {
            throw node.failure(field, "has surrounding white space, which Comet never writes");
        }
        if (value.isEmpty()) {
            if (!serialization.allowsEmpty()) {
                throw node.failure(
                        field, "is empty, and serialization " + serialization + " is not");
            }
            return;
        }
        switch (kind) {
            case INTEGER_ENUM, STRING_ENUM -> {
                if (choices.stream().noneMatch(choice -> choice.value().equals(value))) {
                    throw node.failure(field, "\"" + value + "\" is not one of its choices");
                }
            }
            case BOOLEAN_FLAG, ION_SERIES_FLAG -> {
                if (!"0".equals(value) && !"1".equals(value)) {
                    throw node.failure(field, "\"" + value + "\" is not 0 or 1");
                }
            }
            case ENZYME_REFERENCE -> {
                if (!NON_NEGATIVE_WHOLE.matcher(value).matches()) {
                    throw node.failure(field, "\"" + value + "\" is not an enzyme number");
                }
            }
            case INTEGER,
                    DECIMAL,
                    TOLERANCE_PAIR_MEMBER,
                    INTEGER_RANGE,
                    DECIMAL_RANGE,
                    DECIMAL_LIST ->
                    checkNumbers(node, field, kind, serialization, value, minimum, maximum);
            default -> {
                // STRING, FILE_PATH and VARIABLE_MOD_TUPLE: free text here; the tuple's layout is
                // the structured value types' to check.
            }
        }
    }

    private static void checkNumbers(
            Node node,
            String field,
            ValueKind kind,
            SerializationRule serialization,
            String value,
            Optional<String> minimum,
            Optional<String> maximum) {
        String[] tokens = value.split("\\s+");
        int expected =
                serialization == SerializationRule.TWO_VALUES
                        ? 2
                        : serialization == SerializationRule.SINGLE_VALUE ? 1 : tokens.length;
        if (tokens.length != expected) {
            throw node.failure(
                    field, "\"" + value + "\" holds " + tokens.length + " values, not " + expected);
        }
        for (String token : tokens) {
            BigDecimal number = requireNumber(node, field, token, kind.isWholeNumbers());
            if (minimum.isPresent() && number.compareTo(new BigDecimal(minimum.get())) < 0) {
                throw node.failure(field, token + " is below its own min " + minimum.get());
            }
            if (maximum.isPresent() && number.compareTo(new BigDecimal(maximum.get())) > 0) {
                throw node.failure(field, token + " is above its own max " + maximum.get());
            }
        }
    }

    private static BigDecimal requireNumber(Node node, String field, String text, boolean whole) {
        if (whole && !WHOLE.matcher(text).matches()) {
            throw node.failure(field, "\"" + text + "\" is not a whole number");
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException notANumber) {
            throw node.failure(field, "\"" + text + "\" is not a number");
        }
    }

    private static VersionRange versionRange(Node node, Set<ToolVersion> curated) {
        Node range = Node.of(node.required("versions"), node.where(), "versions");
        range.onlyFields(RANGE_FIELDS);
        ToolVersion from = range.version("from");
        if (!curated.contains(from)) {
            throw node.failure(
                    "versions",
                    "starts at Comet "
                            + from.text()
                            + ", which is not one of the curated versions");
        }
        Optional<ToolVersion> through =
                range.optionalString("through").map(text -> range.parseVersion("through", text));
        try {
            return new VersionRange(from, through);
        } catch (IllegalArgumentException backwards) {
            throw node.failure("versions", backwards.getMessage());
        }
    }

    private static List<ValidatorId> validators(Node node, ValueKind kind) {
        List<ValidatorId> validators = new ArrayList<>();
        for (String id : node.distinctTexts("validators")) {
            validators.add(
                    ValidatorId.fromId(id)
                            .orElseThrow(
                                    () ->
                                            node.failure(
                                                    "validators",
                                                    "\""
                                                            + id
                                                            + "\" is not one of "
                                                            + Arrays.stream(ValidatorId.values())
                                                                    .map(ValidatorId::id)
                                                                    .toList())));
        }
        if (kind == ValueKind.TOLERANCE_PAIR_MEMBER
                && validators.contains(ValidatorId.ORDERED_RANGE)) {
            throw node.failure(
                    "validators",
                    "a signed tolerance-pair member is validated by its own rule (R-PARAM-04),"
                            + " never by the generic ordered_range rule");
        }
        return validators;
    }

    private static List<InternalParameter> internal(
            Node top, List<ParameterDefinition> parameters) {
        List<JsonValue> array = top.array("internal");
        List<InternalParameter> entries = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int index = 0; index < array.size(); index++) {
            Node unnamed = Node.of(array.get(index), "internal[" + index + "]", "internal");
            unnamed.onlyFields(INTERNAL_FIELDS);
            String name = unnamed.text("name");
            Node node = unnamed.renamed("internal parameter \"" + name + "\"");
            String reason = node.text("reason");
            if (parameters.stream().anyMatch(p -> p.name().equals(name))) {
                throw node.failure("name", "is both modelled and allow-listed");
            }
            if (!seen.add(name)) {
                throw node.failure("name", "is allow-listed twice");
            }
            entries.add(new InternalParameter(name, reason));
        }
        return entries;
    }

    private static EnzymeTableMetadata enzymeTable(Node top, List<ParameterDefinition> parameters) {
        Node node = Node.of(top.required("enzymeTable"), "enzymeTable", "enzymeTable");
        node.onlyFields(ENZYME_FIELDS);
        String header = node.text("header");
        if (!header.equals(ParamsLineReader.ENZYME_HEADER)) {
            throw node.failure(
                    "header", "is \"" + header + "\", not " + ParamsLineReader.ENZYME_HEADER);
        }
        List<Choice> sense = new ArrayList<>();
        List<JsonValue> array = node.array("senseChoices");
        if (array.isEmpty()) {
            throw node.failure("senseChoices", "is empty; the sense field's values need labels");
        }
        for (int index = 0; index < array.size(); index++) {
            Node choice = Node.of(array.get(index), "enzymeTable", "senseChoices[" + index + "]");
            choice.onlyFields(CHOICE_FIELDS);
            sense.add(new Choice(choice.text("value"), choice.text("label")));
        }
        List<String> referencedBy = node.distinctTexts("referencedBy");
        for (String name : referencedBy) {
            boolean reference =
                    parameters.stream()
                            .anyMatch(
                                    p ->
                                            p.name().equals(name)
                                                    && p.kind() == ValueKind.ENZYME_REFERENCE);
            if (!reference) {
                throw node.failure(
                        "referencedBy",
                        "names \"" + name + "\", which is not a modelled enzyme reference");
            }
        }
        for (ParameterDefinition definition : parameters) {
            if (definition.kind() == ValueKind.ENZYME_REFERENCE
                    && !referencedBy.contains(definition.name())) {
                throw node.failure(
                        "referencedBy",
                        "omits \"" + definition.name() + "\", which is an enzyme reference");
            }
        }
        return new EnzymeTableMetadata(
                header, node.url("helpUrl"), node.text("rowFormat"), sense, referencedBy);
    }

    /**
     * One JSON object being read, and where it is, so that every failure can say so.
     *
     * @param object the object, or {@code null} for a node used only to report
     * @param where where in the file it is
     */
    private record Node(JsonValue.JsonObject object, String where) {

        static Node of(JsonValue value, String where, String field) {
            if (!(value instanceof JsonValue.JsonObject jsonObject)) {
                throw new InvalidMetadataException(where, field, "must be a JSON object");
            }
            return new Node(jsonObject, where);
        }

        Node renamed(String newWhere) {
            return new Node(object, newWhere);
        }

        InvalidMetadataException failure(String field, String problem) {
            return new InvalidMetadataException(where, field, problem);
        }

        void onlyFields(List<String> allowed) {
            onlyFields(allowed, List.of());
        }

        void onlyFields(List<String> required, List<String> optional) {
            for (String field : required) {
                required(field);
            }
            List<String> allowed = new ArrayList<>(required);
            allowed.addAll(optional);
            for (String present : object.members().keySet()) {
                if (!allowed.contains(present)) {
                    throw failure(
                            present, "is not a field this format has; expected only " + allowed);
                }
            }
        }

        boolean has(String field) {
            return object.member(field).isPresent();
        }

        JsonValue required(String field) {
            return object.member(field)
                    .orElseThrow(
                            () ->
                                    failure(
                                            field,
                                            "is missing; every field is required, null where"
                                                    + " absent"));
        }

        String string(String field) {
            if (!(required(field) instanceof JsonValue.JsonString text)) {
                throw failure(field, "must be a string");
            }
            return text.value();
        }

        String text(String field) {
            String text = string(field);
            if (text.isBlank()) {
                throw failure(field, "is blank");
            }
            return text;
        }

        String url(String field) {
            String text = text(field);
            if (!text.startsWith(HTTPS)) {
                throw failure(field, "\"" + text + "\" is not an https:// reference");
            }
            return text;
        }

        Optional<String> optionalString(String field) {
            JsonValue value = required(field);
            if (value instanceof JsonValue.JsonNull) {
                return Optional.empty();
            }
            if (!(value instanceof JsonValue.JsonString text)) {
                throw failure(field, "must be a string or null");
            }
            return Optional.of(text.value());
        }

        boolean bool(String field) {
            if (!(required(field) instanceof JsonValue.JsonBoolean flag)) {
                throw failure(field, "must be true or false");
            }
            return flag.value();
        }

        long number(String field) {
            if (!(required(field) instanceof JsonValue.JsonNumber number)) {
                throw failure(field, "must be a whole number");
            }
            return number.value();
        }

        List<JsonValue> array(String field) {
            if (!(required(field) instanceof JsonValue.JsonArray array)) {
                throw failure(field, "must be an array");
            }
            return array.elements();
        }

        List<String> distinctTexts(String field) {
            List<String> texts = new ArrayList<>();
            for (JsonValue element : array(field)) {
                if (!(element instanceof JsonValue.JsonString text) || text.value().isBlank()) {
                    throw failure(field, "must hold non-blank strings only");
                }
                if (texts.contains(text.value())) {
                    throw failure(field, "holds \"" + text.value() + "\" twice");
                }
                texts.add(text.value());
            }
            return texts;
        }

        ToolVersion version(String field) {
            return parseVersion(field, text(field));
        }

        ToolVersion parseVersion(String field, String text) {
            try {
                return ToolVersion.parse(text);
            } catch (IllegalArgumentException notAVersion) {
                throw failure(field, notAVersion.getMessage());
            }
        }

        <E extends Enum<E>> E constant(String field, Class<E> type) {
            String text = string(field);
            for (E constant : type.getEnumConstants()) {
                if (constant.name().equals(text)) {
                    return constant;
                }
            }
            throw failure(
                    field,
                    "\"" + text + "\" is not one of " + Arrays.toString(type.getEnumConstants()));
        }
    }
}
