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

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.cometgui.tools.limelight.LimelightWorkingDirectory;

/**
 * WorkingDirectoryProbe -- how the product's LimelightWorkingDirectory names files on this
 * runner's file system (PHASE-16 unit 10c; release-platform-checks.sh check 6, unit 4e's
 * Windows leftovers). Run on the cometgui-tools jar Maven builds, as a single-file program:
 *
 *   java -cp <cometgui-tools jar> WorkingDirectoryProbe.java RUN_PARENT OTHER_DIRECTORY
 *
 * RUN_PARENT is where a run directory and a run beside it are made, "-" for this JVM's own
 * temporary directory (C: on the Windows runner); they are deleted again. OTHER_DIRECTORY an existing directory that may be on
 * another drive (the checkout: D: on the Windows runner). Each case prints
 *
 *   PROBE|lwd|<case>|OK|<argument>            or
 *   PROBE|lwd|<case>|WRONG|got <argument>, want <expected>
 *
 * with the expectation written here independently of the class, from this file system's own
 * separator. The cases: a file under the run (a relative name with the separator), a file whose
 * name begins with "-" (".<separator>-..."), the run itself ("."), a file in a run beside it
 * reached as written (".." and the separator), and -- only when OTHER_DIRECTORY's root differs
 * from the run's, which on Windows means another drive -- that directory given as a run beside,
 * which must not stop the conversion, and a file in it, which is named by its absolute path
 * (a relative name cannot cross drives). It prints PROBE|lwd|roots|<run root>|<other root> and
 * PROBE|lwd|cases|<n>. Exit 0 when every case is OK, 1 otherwise.
 */
public final class WorkingDirectoryProbe {

    private static final List<String> LINES = new ArrayList<>();

    private static int wrong;

    private WorkingDirectoryProbe() {}

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.err.println("usage: WorkingDirectoryProbe RUN_PARENT OTHER_DIRECTORY");
            System.exit(2);
        }
        Path parent =
                Path.of("-".equals(args[0]) ? System.getProperty("java.io.tmpdir") : args[0])
                        .toAbsolutePath()
                        .toRealPath();
        Path other = Path.of(args[1]).toAbsolutePath().toRealPath();
        String sep = File.separator;
        Path run = Files.createTempDirectory(parent, "lwd-run-");
        Path beside = Files.createTempDirectory(parent, "lwd-beside-");
        Path pin = Files.createDirectories(run.resolve("outputs").resolve("comet")).resolve("k562_3.pin");
        Files.writeString(pin, "SpecId\tLabel\n");
        Path dash = run.resolve("-k562.target.pout.xml");
        Files.writeString(dash, "<x/>");
        Path besideFile = beside.resolve("k562_4.pin");
        Files.writeString(besideFile, "SpecId\tLabel\n");
        Path runRoot = run.getRoot();
        Path otherRoot = other.getRoot();
        System.out.println("PROBE|lwd|separator|" + sep);
        System.out.println("PROBE|lwd|roots|" + runRoot + "|" + otherRoot);

        LimelightWorkingDirectory plain = LimelightWorkingDirectory.ofRun(run, List.of(beside));
        expect("under-run", plain.argument(pin), "outputs" + sep + "comet" + sep + "k562_3.pin");
        expect("dash-name", plain.argument(dash), "." + sep + "-k562.target.pout.xml");
        expect("the-run", plain.argument(run), ".");
        expect(
                "beside-run",
                plain.argument(besideFile),
                ".." + sep + beside.getFileName() + sep + "k562_4.pin");
        if (!runRoot.equals(otherRoot)) {
            Path otherFile = other.resolve("lwd-probe-" + ProcessHandle.current().pid() + ".txt");
            LimelightWorkingDirectory across;
            try {
                across = LimelightWorkingDirectory.ofRun(run, List.of(other));
            } catch (RuntimeException failed) {
                LINES.add("PROBE|lwd|across-drives-beside|WRONG|threw " + failed);
                wrong++;
                across = null;
            }
            if (across != null) {
                LINES.add("PROBE|lwd|across-drives-beside|OK|the run's working directory was made");
                expect("across-drives-file", across.argument(otherFile), otherFile.toString());
            }
            expect("across-drives-no-beside", plain.argument(otherFile), otherFile.toString());
        } else {
            LINES.add("PROBE|lwd|across-drives|ONE ROOT|" + runRoot + " is the root of both");
        }
        for (Path made : List.of(pin, pin.getParent(), pin.getParent().getParent(), dash, run, besideFile, beside)) {
            Files.deleteIfExists(made);
        }
        LINES.forEach(System.out::println);
        long cases = LINES.stream().filter(l -> l.contains("|OK|") || l.contains("|WRONG|")).count();
        System.out.println("PROBE|lwd|cases|" + cases);
        System.exit(wrong == 0 ? 0 : 1);
    }

    private static void expect(String name, String got, String want) {
        if (got.equals(want)) {
            LINES.add("PROBE|lwd|" + name + "|OK|" + got);
        } else {
            LINES.add("PROBE|lwd|" + name + "|WRONG|got " + got + ", want " + want);
            wrong++;
        }
    }
}
