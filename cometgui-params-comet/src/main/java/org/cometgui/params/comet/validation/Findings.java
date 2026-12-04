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

package org.cometgui.params.comet.validation;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.cometgui.params.comet.model.CometParameters;
import org.cometgui.params.comet.schema.ParameterCategory;

/**
 * Collects the findings of one validation, attaching each to the category of its first parameter
 * and keeping each finding once (a rule over two parameters, such as the precursor pair, is reached
 * from both).
 */
final class Findings {

    private final CometParameters model;

    private final VersionSeverities severities;

    private final Set<Finding> found = new LinkedHashSet<>();

    /**
     * Collects the findings about one model, with the severities of its Comet version.
     *
     * @param model the model
     * @throws IllegalStateException if the record of the model's version does not state the
     *     version-scoped rules ({@link VersionSeverities})
     */
    Findings(CometParameters model) {
        this.model = model;
        // A model always has a record: CometParameters cannot be built for a version the metadata
        // has none of (its tuple codec refuses it).
        this.severities =
                VersionSeverities.of(model.metadata().version(model.version()).orElseThrow());
    }

    /**
     * Records a finding about modelled parameters.
     *
     * @param rule the rule
     * @param parameters the responsible parameters, first the one to show it at
     * @param message the message
     */
    void add(Rule rule, List<String> parameters, String message) {
        Optional<ParameterCategory> category =
                model.entry(parameters.get(0)).map(entry -> entry.definition().category());
        record(rule, parameters, category, message);
    }

    /**
     * Records a finding about one modelled parameter.
     *
     * @param rule the rule
     * @param parameter the responsible parameter
     * @param message the message
     */
    void add(Rule rule, String parameter, String message) {
        add(rule, List.of(parameter), message);
    }

    /**
     * Records a finding about a parameter the schema does not model, or about the file as a whole,
     * with no category.
     *
     * @param rule the rule
     * @param parameters the responsible parameters; may be empty
     * @param message the message
     */
    void addUncategorised(Rule rule, List<String> parameters, String message) {
        record(rule, parameters, Optional.empty(), message);
    }

    /**
     * Records a finding attached to a category but to no single parameter, such as one about an
     * enzyme row nothing references.
     *
     * @param rule the rule
     * @param category the category
     * @param message the message
     */
    void addToCategory(Rule rule, ParameterCategory category, String message) {
        record(rule, List.of(), Optional.of(category), message);
    }

    /**
     * Records a finding with the severity its rule has for the model's Comet version; a
     * version-scoped rule that version states as off records nothing.
     */
    private void record(
            Rule rule,
            List<String> parameters,
            Optional<ParameterCategory> category,
            String message) {
        severities
                .of(rule)
                .ifPresent(
                        severity ->
                                found.add(
                                        new Finding(
                                                rule, severity, parameters, category, message)));
    }

    ValidationReport report() {
        return new ValidationReport(new ArrayList<>(found));
    }
}
