# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
"""release_notices -- does a built CometGUI package carry its licence notices?

Tier 1's ruling of 2026-12-05 (handoffs/PHASE-16-BRIEF.rst, p16b-owner-1205b,
item 3; PHASE-16 unit 16f): every package carries the GPL-3.0 text (LICENSE)
and a third-party notices file covering every component it bundles, with the
licence text each licence requires, and a release check fails when a package
lacks them.  scripts/package/build-app-image.sh stages both files into
jpackage's --input, so they land beside the JARs in the application folder;
scripts/ci/release-notices.sh opens the built package and runs this over it.

Usage::

    python3 release_notices.py --root REPO --archive CometGUI-...tar.gz [--label NAME]
    python3 release_notices.py --root REPO --image DIR --layout linux|windows|macos [--label NAME]
    python3 release_notices.py --root REPO --self-test --jdk-legal JDK/legal/java.base/LICENSE

What it checks, every failure named with the package and the file:

* the repository's own two files first, which are what the package must
  carry: LICENSE is the canonical GPL-3.0 text (the SHA-256 that
  scripts/verify-license.sh pins, read from that script, the one place it is
  written), and packaging/THIRD-PARTY-NOTICES.txt has every required entry;
* the package's <app>/LICENSE: present, and byte-identical (SHA-256) to the
  repository's;
* the package's <app>/THIRD-PARTY-NOTICES.txt: present, not empty,
  byte-identical to the repository's, and holding every entry REQUIRED names
  -- a "COMPONENT: <name>" heading, its "Licence:" line, its landmarks, and
  for AtlantaFX and Comet the licence text quoted between marker lines whose
  SHA-256 equals the upstream text's (the audit's sources);
* the runtime's legal/java.base/LICENSE, which the notices file points to:
  present, the GPL version 2 with the Classpath exception;
* that no file in the package, and no entry of any JAR in its application
  folder, is a spectrum file or names K562 -- so the notices need no data
  terms (the ruling's third bullet).

It prints how much it read, and a package with no file in it is exit 2, never
a pass.  Exit status: 0 every check passed; 1 a check failed (named); 2 misuse
or nothing read.
"""

from __future__ import annotations

import argparse
import hashlib
import io
import os
import re
import shutil
import subprocess
import sys
import tarfile
import zipfile

NOTICES = "THIRD-PARTY-NOTICES.txt"
NOTICES_IN_REPO = os.path.join("packaging", NOTICES)

# Where the two files and the runtime's legal folder are, per layout, relative
# to the image root: the Linux app-image's CometGUI/, the folder holding
# CometGUI.exe on Windows (the MSI's administrative image), and
# CometGUI.app/Contents on macOS.  The application folder is where jpackage
# puts what --input holds, beside the JARs.
LAYOUTS = {
    "linux": ("lib/app", "lib/runtime/legal"),
    "windows": ("app", "runtime/legal"),
    "macos": ("app", "runtime/Contents/Home/legal"),
}

# The entries the notices file must hold: name -> (Licence: value, landmarks,
# quoted text or None).  A quoted text is (marker label, SHA-256 of the lines
# between "-----BEGIN <label>-----" and "-----END <label>-----").
#   AtlantaFX: its LICENSE at tag v2.1.0, the whole file, as
#     docs/developer/licence_audit.rst cites it (dfb665c0ad491267...).
#   Comet: its LICENSE at v2026.02.2 and v2026.03.0 (byte-identical,
#     a7bb1f78b5882641...), the first 183 lines -- the copyright line, the
#     grant and the Apache License 2.0 through END OF TERMS AND CONDITIONS --
#     with the upstream CRLF line endings written as LF.
REQUIRED = [
    ("CometGUI", "GPL-3.0-only",
     ["Copyright (C) 2026 Michael Riffle and the University of Washington",
      "the file LICENSE beside this one", "Copyright (C) the CasanovoGUI authors."],
     None),
    ("AtlantaFX 2.1.0", "MIT",
     ["atlantafx-base-2.1.0.jar", "https://github.com/mkpaz/atlantafx"],
     ("AtlantaFX LICENSE", "dfb665c0ad491267df165552b3c6686f11f1f542223dec841dc1d37383b5e77b")),
    ("Java runtime", "GPL-2.0-only WITH Classpath-exception-2.0",
     ["Liberica JDK", "25.0.4.1+1", "CometGUI/lib/runtime/legal/", "runtime\\legal\\",
      "CometGUI.app/Contents/runtime/Contents/Home/legal/", "legal/java.base/LICENSE"],
     None),
    ("jpackage launcher", "GPL-2.0-only WITH Classpath-exception-2.0",
     ["CometGUI/lib/CometGUI", "CometGUI.exe", "CometGUI.app/Contents/MacOS/CometGUI",
      "legal/java.base/LICENSE"],
     None),
    ("Comet parameter text", "Apache-2.0",
     ["comet-q.params", "comet-parameters.json", "https://github.com/UWPR/Comet"],
     ("Comet LICENSE", "912d1ac549cce955b90fa0ee050db9866eb90c88f50d9d2eeef9dd5ea6fdf1cd")),
]

# The runtime's own licence, which the notices file points to.
RUNTIME_LICENSE_LANDMARKS = ["Version 2, June 1991", '"CLASSPATH" EXCEPTION TO THE GPL']

# A spectrum file, or anything naming the K562 data set.
SPECTRUM = re.compile(r"(k562|\.(mzml|mzxml|mzdata|mz5|mgf|ms2|raw)(\.gz)?$)", re.IGNORECASE)

HEADING = re.compile(r"^={20,}\nCOMPONENT: (.+)\n={20,}\n", re.MULTILINE)


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def canonical_license_sha(root: str) -> str:
    """The GPL-3.0 digest scripts/verify-license.sh pins -- read, not copied."""
    with open(os.path.join(root, "scripts", "verify-license.sh"), encoding="utf-8") as handle:
        match = re.search(r'^EXPECTED_SHA256="([0-9a-f]{64})"$', handle.read(), re.MULTILINE)
    if not match:
        raise SystemExit("release-notices: scripts/verify-license.sh pins no EXPECTED_SHA256; "
                         "nothing to compare LICENSE with")
    return match.group(1)


def notices_problems(text: str) -> tuple[list[str], int]:
    """Every required entry, graded on its own words -> (problems, checks made)."""
    problems, checks = [], 0
    headings = list(HEADING.finditer(text))
    sections = {}
    for index, heading in enumerate(headings):
        end = headings[index + 1].start() if index + 1 < len(headings) else len(text)
        sections[heading.group(1).strip()] = text[heading.end():end]
    for name, licence, landmarks, quoted in REQUIRED:
        checks += 1
        section = sections.get(name)
        if section is None:
            problems.append(f"lacks the entry for {name} (no 'COMPONENT: {name}' heading)")
            continue
        checks += 1
        found = re.search(r"^Licence: +(.+)$", section, re.MULTILINE)
        if not found or found.group(1).strip() != licence:
            problems.append(f"the entry for {name} does not say 'Licence:  {licence}' "
                            f"(it says {found.group(1).strip() if found else 'nothing'!r})")
        for landmark in landmarks:
            checks += 1
            if landmark not in section:
                problems.append(f"the entry for {name} lacks {landmark!r}")
        if quoted:
            checks += 1
            label, digest = quoted
            block = re.search(rf"^-----BEGIN {re.escape(label)}-----\n(.*?)^-----END {re.escape(label)}-----$",
                              section, re.MULTILINE | re.DOTALL)
            if not block:
                problems.append(f"the entry for {name} quotes no {label} (no BEGIN/END {label} marker lines)")
            elif sha256(block.group(1).encode("utf-8")) != digest:
                problems.append(f"the entry for {name} quotes a {label} whose SHA-256 is "
                                f"{sha256(block.group(1).encode('utf-8'))}, not the upstream text's {digest}: "
                                f"the licence text is altered, not quoted exactly")
    return problems, checks


class Package:
    """The files of a package: a Linux .tar.gz read in place, or an image directory."""

    def __init__(self, archive=None, image=None):
        self.archive, self.image, self.members = archive, image, {}
        if archive:
            self.tar = tarfile.open(archive, "r:gz")
            for member in self.tar.getmembers():
                if member.isdir():
                    continue
                name = member.name
                if not name.startswith("CometGUI/"):
                    self.members["../" + name] = member
                    continue
                self.members[name[len("CometGUI/"):]] = member
        else:
            for directory, subdirectories, files in os.walk(image):
                subdirectories.sort()
                for name in sorted(files):
                    path = os.path.join(directory, name)
                    self.members[os.path.relpath(path, image).replace(os.sep, "/")] = path

    def read(self, relative):
        member = self.members.get(relative)
        if member is None:
            return None
        if self.archive:
            handle = self.tar.extractfile(member)
            return handle.read() if handle else None
        try:
            with open(member, "rb") as handle:
                return handle.read()
        except OSError:
            return None


def check(root: str, package: Package, layout: str, label: str) -> int:
    app, legal = LAYOUTS[layout]
    failures = []

    def fail(message):
        failures.append(message)
        print(f"FAIL {label}: {message}")

    # -- the repository's files: what the package must carry ------------------
    canonical = canonical_license_sha(root)
    with open(os.path.join(root, "LICENSE"), "rb") as handle:
        repo_license = handle.read()
    if sha256(repo_license) != canonical:
        fail(f"the repository's LICENSE has SHA-256 {sha256(repo_license)}, not the canonical GPL-3.0 text's "
             f"{canonical} (scripts/verify-license.sh) -- a checkout that converted its line endings?")
    with open(os.path.join(root, NOTICES_IN_REPO), "rb") as handle:
        repo_notices = handle.read()
    repo_problems, repo_checks = notices_problems(repo_notices.decode("utf-8"))
    for problem in repo_problems:
        fail(f"the repository's {NOTICES_IN_REPO} {problem}")
    print(f"  repository: LICENSE {len(repo_license)} bytes; {NOTICES_IN_REPO} {len(repo_notices)} bytes, "
          f"{len(REQUIRED)} required entries, {repo_checks} checks")

    if not package.members:
        print(f"release-notices: NOTHING CHECKED -- {label} holds no file at all")
        return 2

    # -- LICENSE --------------------------------------------------------------
    where = f"{app}/LICENSE"
    data = package.read(where)
    if data is None:
        fail(f"LICENSE is absent (expected at {where})")
    elif sha256(data) != sha256(repo_license):
        fail(f"LICENSE differs from the repository's: {where} has SHA-256 {sha256(data)} ({len(data)} bytes), "
             f"the repository's LICENSE {sha256(repo_license)} ({len(repo_license)} bytes)")
    else:
        print(f"  {where}: {len(data)} bytes, SHA-256 {sha256(data)}, the repository's LICENSE")

    # -- the notices ----------------------------------------------------------
    where = f"{app}/{NOTICES}"
    data = package.read(where)
    entries = 0
    if data is None:
        fail(f"{NOTICES} is absent (expected at {where})")
    elif not data.strip():
        fail(f"{NOTICES} is empty ({where}, {len(data)} bytes)")
    else:
        if sha256(data) != sha256(repo_notices):
            fail(f"{NOTICES} differs from the repository's {NOTICES_IN_REPO}: {where} has SHA-256 {sha256(data)}, "
                 f"the repository's {sha256(repo_notices)}")
        problems, checks = notices_problems(data.decode("utf-8", errors="replace"))
        for problem in problems:
            fail(f"{where} {problem}")
        if not problems:
            entries = len(REQUIRED)
            print(f"  {where}: {len(data)} bytes, {entries} of {len(REQUIRED)} required entries, {checks} checks, "
                  f"2 quoted licence texts matching their upstream SHA-256")

    # -- the runtime's legal folder, which the notices point to ----------------
    where = f"{legal}/java.base/LICENSE"
    data = package.read(where)
    if not data:
        fail(f"the runtime's licence {where} is absent or empty; {NOTICES} points to the runtime's legal folder")
    else:
        text = data.decode("utf-8", errors="replace")
        missing = [landmark for landmark in RUNTIME_LICENSE_LANDMARKS if landmark not in text]
        if missing:
            fail(f"the runtime's licence {where} lacks {missing}: not the GPL version 2 with the Classpath exception")
        else:
            legal_files = sum(1 for name in package.members if name.startswith(legal + "/"))
            print(f"  {where}: {len(data)} bytes, the GPL version 2 with the Classpath exception; "
                  f"{legal_files} files in {legal}/")

    # -- no spectrum or K562 file ---------------------------------------------
    jars = jar_entries = spectra = 0
    for name in sorted(package.members):
        if SPECTRUM.search(os.path.basename(name)) or "k562" in name.lower():
            spectra += 1
            fail(f"carries a spectrum or K562 file: {name}")
        if name.startswith(app + "/") and name.lower().endswith(".jar"):
            content = package.read(name)
            try:
                with zipfile.ZipFile(io.BytesIO(content or b"")) as jar:
                    jars += 1
                    for entry in jar.namelist():
                        jar_entries += 1
                        if SPECTRUM.search(entry.rstrip("/").rsplit("/", 1)[-1]) or "k562" in entry.lower():
                            spectra += 1
                            fail(f"carries a spectrum or K562 file: {name}!{entry}")
            except zipfile.BadZipFile:
                fail(f"{name} is not a readable JAR")
    print(f"  read {len(package.members)} files of the package and {jar_entries} entries of {jars} JAR(s) in {app}/: "
          f"{spectra or 'no'} spectrum or K562 file(s)")
    if jars == 0:
        fail(f"no JAR in {app}/: this is not the application folder the notices describe")

    if failures:
        print(f"release-notices: FAILED -- {label}: {len(failures)} problem(s), named above")
        return 1
    print(f"release-notices: PASSED -- {label} carries LICENSE (the repository's GPL-3.0 text) and {NOTICES} "
          f"({entries} of {len(REQUIRED)} component entries); the runtime's legal/java.base/LICENSE present; "
          f"{len(package.members)} files and {jar_entries} JAR entries read, no spectrum or K562 file")
    return 0


# ===========================================================================
# --self-test: damaged copies of a small package built from the repository's
# own two files, each refused with its own words; clean ones accepted.
# ===========================================================================
def self_test(root: str, jdk_legal: str) -> int:
    work = os.path.join(root, "_build", "release-notices", "self-test")
    if os.path.isdir(work):
        shutil.rmtree(work)
    os.makedirs(work)
    with open(os.path.join(root, "LICENSE"), "rb") as handle:
        license_bytes = handle.read()
    with open(os.path.join(root, NOTICES_IN_REPO), "rb") as handle:
        notices = handle.read().decode("utf-8")
    with open(jdk_legal, "rb") as handle:
        runtime_license = handle.read()

    def build(name, layout="linux", license_data=license_bytes, notices_data=notices.encode("utf-8"),
              runtime=runtime_license, extra=None, jar_extra=None):
        top = os.path.join(work, name)
        image = os.path.join(top, "CometGUI") if layout == "linux" else os.path.join(top, "image")
        app, legal = LAYOUTS[layout]
        os.makedirs(os.path.join(image, app))
        os.makedirs(os.path.join(image, legal, "java.base"))
        if license_data is not None:
            with open(os.path.join(image, app, "LICENSE"), "wb") as handle:
                handle.write(license_data)
        if notices_data is not None:
            with open(os.path.join(image, app, NOTICES), "wb") as handle:
                handle.write(notices_data)
        if runtime is not None:
            with open(os.path.join(image, legal, "java.base", "LICENSE"), "wb") as handle:
                handle.write(runtime)
        with zipfile.ZipFile(os.path.join(image, app, "cometgui-app-0.0.0.jar"), "w") as jar:
            jar.writestr("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\n")
            jar.writestr("org/cometgui/app/Main.class", b"\xca\xfe\xba\xbe")
            for entry in jar_extra or []:
                jar.writestr(entry, b"x")
        for relative in extra or []:
            path = os.path.join(image, relative)
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path, "wb") as handle:
                handle.write(b"x")
        if layout != "linux":
            return ["--image", image, "--layout", layout]
        archive = os.path.join(work, f"{name}.tar.gz")
        with tarfile.open(archive, "w:gz") as tar:
            tar.add(image, arcname="CometGUI")
        return ["--archive", archive]

    def without(component):
        heading = re.compile(rf"^={{20,}}\nCOMPONENT: {re.escape(component)}\n={{20,}}\n.*?(?=^={{20,}}\nCOMPONENT: |\Z)",
                             re.MULTILINE | re.DOTALL)
        damaged = heading.sub("", notices, count=1)
        assert damaged != notices, f"self-test: the {component} entry was not found to remove"
        return damaged.encode("utf-8")

    def replaced(old, new):
        assert notices.count(old) >= 1, f"self-test: {old!r} not in the notices file"
        return notices.replace(old, new, 1).encode("utf-8")

    altered_license = bytearray(license_bytes)
    altered_license[1000] = ord("X") if altered_license[1000] != ord("X") else ord("Y")
    cases = [
        ("clean Linux archive", build("clean"), 0, [r"^release-notices: PASSED -- "]),
        ("(i) LICENSE removed", build("license-removed", license_data=None), 1,
         [r"FAIL .*: LICENSE is absent \(expected at lib/app/LICENSE\)"]),
        ("(ii) LICENSE altered by one byte", build("license-altered", license_data=bytes(altered_license)), 1,
         [r"FAIL .*: LICENSE differs from the repository's: lib/app/LICENSE has SHA-256"]),
        ("(iii) notices removed", build("notices-removed", notices_data=None), 1,
         [r"FAIL .*: THIRD-PARTY-NOTICES\.txt is absent \(expected at lib/app/THIRD-PARTY-NOTICES\.txt\)"]),
        ("(iv) AtlantaFX's entry removed", build("atlantafx-removed", notices_data=without("AtlantaFX 2.1.0")), 1,
         [r"lacks the entry for AtlantaFX 2\.1\.0 \(no 'COMPONENT: AtlantaFX 2\.1\.0' heading\)",
          r"THIRD-PARTY-NOTICES\.txt differs from the repository's"]),
        ("(iv) Comet's entry removed", build("comet-removed", notices_data=without("Comet parameter text")), 1,
         [r"lacks the entry for Comet parameter text"]),
        ("(iv) the Java runtime's entry removed", build("runtime-removed", notices_data=without("Java runtime")), 1,
         [r"lacks the entry for Java runtime"]),
        ("notices emptied", build("notices-empty", notices_data=b"\n"), 1,
         [r"THIRD-PARTY-NOTICES\.txt is empty"]),
        ("the MIT text altered by one word", build("mit-altered", notices_data=replaced(
            "free of charge, to any person", "free of charge, to every person")), 1,
         [r"the entry for AtlantaFX 2\.1\.0 quotes a AtlantaFX LICENSE whose SHA-256 is [0-9a-f]{64}, "
          r"not the upstream text's dfb665c0"]),
        ("Comet's Apache text cut short", build("apache-cut", notices_data=replaced(
            "   END OF TERMS AND CONDITIONS\n", "")), 1,
         [r"quotes a Comet LICENSE whose SHA-256 is [0-9a-f]{64}, not the upstream text's 912d1ac5"]),
        ("a licence line changed", build("licence-line", notices_data=replaced(
            "Licence:  MIT", "Licence:  BSD-3-Clause")), 1,
         [r"the entry for AtlantaFX 2\.1\.0 does not say 'Licence:  MIT' \(it says 'BSD-3-Clause'\)"]),
        ("a platform's runtime legal path dropped", build("legal-path", notices_data=replaced(
            "runtime\\legal\\ in the folder", "runtime in the folder")), 1,
         [r"the entry for Java runtime lacks 'runtime\\\\legal\\\\'"]),
        ("the runtime's licence absent", build("runtime-licence-absent", runtime=None), 1,
         [r"the runtime's licence lib/runtime/legal/java\.base/LICENSE is absent or empty"]),
        ("a spectrum file in a JAR", build("spectrum-in-jar", jar_extra=["data/run1.mzML"]), 1,
         [r"carries a spectrum or K562 file: lib/app/cometgui-app-0\.0\.0\.jar!data/run1\.mzML"]),
        ("a K562 file in the package", build("k562-file", extra=["lib/app/K562_3.txt"]), 1,
         [r"carries a spectrum or K562 file: lib/app/K562_3\.txt"]),
        ("clean Windows image", build("windows-clean", layout="windows"), 0, [r"^release-notices: PASSED -- "]),
        ("Windows image without LICENSE", build("windows-no-license", layout="windows", license_data=None), 1,
         [r"LICENSE is absent \(expected at app/LICENSE\)"]),
        ("clean macOS image", build("macos-clean", layout="macos"), 0, [r"^release-notices: PASSED -- "]),
        ("macOS image without the runtime's licence", build("macos-no-runtime", layout="macos", runtime=None), 1,
         [r"the runtime's licence runtime/Contents/Home/legal/java\.base/LICENSE is absent"]),
    ]
    empty = os.path.join(work, "empty")
    os.makedirs(empty)
    cases.append(("an empty package", ["--image", empty, "--layout", "linux"], 2,
                  [r"NOTHING CHECKED -- .* holds no file at all"]))

    verdicts, missed = [], 0
    for name, arguments, want, patterns in cases:
        run = subprocess.run([sys.executable, "-I", os.path.abspath(__file__), "--root", root, *arguments,
                              "--label", name], capture_output=True, text=True)
        out = run.stdout + run.stderr
        problems = []
        if run.returncode != want:
            problems.append(f"exit {run.returncode}, expected {want}")
        for pattern in patterns:
            if not re.search(pattern, out, re.MULTILINE):
                problems.append(f"no line matching /{pattern}/")
        if want != 0 and re.search(r"^release-notices: PASSED", out, re.MULTILINE):
            problems.append("it said PASSED")
        if problems:
            missed += 1
            verdicts.append(f"MISSED  {name}: {'; '.join(problems)}")
            print(f"######## {name}\n" + "\n".join("    " + line for line in out.splitlines()[:30]))
        else:
            verdicts.append(f"OK      {name}: exit {run.returncode}, {len(patterns)} expected line(s) seen")
    print("\n".join("  " + verdict for verdict in verdicts))
    refused = sum(1 for _, _, want, _ in cases if want != 0)
    accepted = len(cases) - refused
    if missed:
        print(f"release-notices --self-test: FAILED -- {missed} of {len(cases)} case(s) not graded as expected")
        return 1
    print(f"release-notices --self-test: PASSED -- {refused} damaged packages refused with their own words, "
          f"{accepted} clean packages (Linux archive, Windows and macOS images) accepted")
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--root", required=True)
    parser.add_argument("--archive")
    parser.add_argument("--image")
    parser.add_argument("--layout", choices=sorted(LAYOUTS), default="linux")
    parser.add_argument("--label")
    parser.add_argument("--self-test", action="store_true")
    parser.add_argument("--jdk-legal")
    args = parser.parse_args()
    root = os.path.abspath(args.root)
    if args.self_test:
        if not args.jdk_legal:
            parser.error("--self-test needs --jdk-legal (the project JDK's legal/java.base/LICENSE)")
        return self_test(root, args.jdk_legal)
    if bool(args.archive) == bool(args.image):
        parser.error("give one of --archive or --image")
    if args.archive:
        if args.layout != "linux":
            parser.error("an archive is the Linux app-image's tar.gz")
        package = Package(archive=args.archive)
    else:
        if not os.path.isdir(args.image):
            parser.error(f"no image directory at {args.image}")
        package = Package(image=args.image)
    label = args.label or os.path.basename(args.archive or args.image.rstrip("/\\"))
    print(f"release-notices: {label} ({args.layout} layout)")
    return check(root, package, args.layout, label)


if __name__ == "__main__":
    sys.exit(main())
