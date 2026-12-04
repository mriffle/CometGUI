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

package org.cometgui.domain.tools;

import java.nio.file.Path;
import java.util.List;

/**
 * The seam through which the Tool Manager sees the installer, and the only one it has.
 *
 * <p><strong>What this seam protects.</strong> The architecture rules restrict {@code
 * org.cometgui.ui..} to {@code java..}, {@code javax..}, {@code javafx..} and the domain, workflow,
 * results, provenance and params packages -- and name neither {@code org.cometgui.install..} nor
 * {@code org.cometgui.tools..}. A second rule forbids the user interface from depending on {@code
 * java.net..}, {@code java.security..}, {@code java.util.zip..} or {@code java.util.jar..}. So a
 * view cannot reach a downloader, a hasher or an archive extractor, and the Tool Manager can be
 * driven in a test with no installer present at all.
 *
 * <p><strong>There is no implementation in this module and none in this work unit</strong>, exactly
 * as {@code org.cometgui.domain.ports.Downloader}, {@code HashService} and {@code ProcessRunner}
 * were declared before the phase that implemented them. Phase 05 units 2 to 8 build what stands
 * behind this interface -- the manifest and its reader, the downloader, the extractors, the atomic
 * install, the probes and local-binary registration -- and unit 9 builds the view that consumes it.
 *
 * <p><strong>{@link #offers()} is not to be called on the JavaFX application thread.</strong> It
 * checks that every installed build still starts on this host, which means starting it through the
 * process service -- for a JAR tool, a second Java virtual machine -- so it can take seconds, and a
 * caller reads it on a background thread and applies the answer on the interface thread. {@link
 * #install} returns as soon as the install has started, and is safe to call from the interface
 * thread.
 */
public interface ToolManager {

    /**
     * Every tool build this machine may be shown, in the order the Tool Manager should list them.
     *
     * <p>Includes builds that cannot be installed here -- unavailable on this platform, or
     * available but beyond this host's requirements -- because {@code R-PERC-01} is a rule about
     * not <em>promising</em> a build that cannot run, not a reason to hide that it exists. An offer
     * that will not run here carries the state and, where there is one, the {@link
     * LoaderDiagnostic} that explains it.
     *
     * @return the offers, immutable and possibly empty
     */
    List<ToolOffer> offers();

    /**
     * The tools of which no managed build exists for this machine at all.
     *
     * <p>A tool is listed exactly when the artefact manifest names no build of any release that
     * this platform can run -- so {@link #offers()} shows each of its releases as {@link
     * ToolInstallState#UNAVAILABLE_ON_THIS_PLATFORM} and there is nothing to install. The Tool
     * Manager says so in one sentence for the tool rather than leaving the user to infer it from a
     * column of unavailable rows, and offers local-binary registration where the product supports
     * it for that tool ({@code R-TOOL-08}). Derived from the manifest alone: nothing names a
     * platform or a release.
     *
     * @return the tools, in the order {@link #offers()} lists tools, immutable and usually empty
     */
    List<NoManagedBuild> noManagedBuild();

    /**
     * Starts installing one tool build and returns as soon as it is under way.
     *
     * <p>Progress, and the terminal phase the install ends in, arrive through {@code listener}. Use
     * a no-op listener rather than {@code null}.
     *
     * @param tool the tool to install
     * @param version the version to install, which must be one {@link #offers()} named
     * @param listener notified as the install proceeds
     * @return a handle that can cancel the install
     * @throws NullPointerException if any argument is {@code null}
     * @throws IllegalArgumentException if no offer names that tool and version
     */
    InstallHandle install(ToolName tool, ToolVersion version, InstallProgressListener listener);

    /**
     * Registers a binary already on the machine, which CometGUI did not install ({@code
     * R-TOOL-08}).
     *
     * <p>The implementation probes it, checks the minimum version the tool requires, records its
     * checksums and probes its capabilities <em>conservatively</em>: absent positive evidence of a
     * capability, the capability is absent. This is the documented remedy wherever no managed build
     * is available for the platform, so it is a supported path rather than an escape hatch.
     *
     * <p><strong>The registration is kept, and the binary appears in {@link #offers()} from here
     * on.</strong> A remedy whose result the Tool Manager cannot show is not a remedy. How long an
     * implementation keeps it is the implementation's to state; {@code
     * org.cometgui.install.manager.ManagedToolManager} keeps it for as long as it lives and says so
     * on the field that holds it.
     *
     * @param tool which tool the binary is claimed to be
     * @param executable the absolute path of the executable or JAR
     * @return the offer for the registered binary, with {@link ToolOrigin#LOCAL}
     * @throws ToolRegistrationException if the file is not that tool, is too old, or cannot be
     *     probed -- with a message naming what was found and what was required; or, on a Mac with
     *     Apple silicon, if it is an x86-64 file and Rosetta 2 was not confirmed installed ({@code
     *     D-004}), in {@link Rosetta2Requirement}'s words, before the file is run
     * @throws NullPointerException if either argument is {@code null}
     * @throws IllegalArgumentException if {@code executable} is not absolute
     */
    ToolOffer registerLocalBinary(ToolName tool, Path executable) throws ToolRegistrationException;
}
