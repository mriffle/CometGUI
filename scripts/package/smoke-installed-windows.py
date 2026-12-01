#!/usr/bin/env python3
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 The CometGUI authors.
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
"""smoke-installed-windows.py -- install the release MSI on a Windows runner and
prove, from outside the application, that it starts and stops cleanly with no
Java of its own on the machine and a home whose name is not ASCII (PHASE-16
unit 9; the Windows form of scripts/package/smoke-installed.sh, which reads an
X display and Linux's /proc and cannot run here).

    python smoke-installed-windows.py --msi MSI --converter-jar JAR --jcmd JCMD --work DIR

No test bridge: everything is read from Windows itself (msiexec, the process
table and its window title through PowerShell) and the file system.  Python
rather than bash because Git Bash rewrites arguments that look like paths
(scripts/ci/macos-gatekeeper-verify.sh says the same of the Windows driver).

THE CHECKS (each prints [PASS] or [FAIL] with its id; exit 1 if any failed):
  W0  msiexec installs the MSI per machine, silently, into a new directory
      outside the checkout (INSTALLDIR), exit 0; CometGUI.exe, the launcher
      configuration and the runtime's java.exe are there
  W1  the launch environment: no java on its PATH, no JAVA_HOME, APPDATA,
      LOCALAPPDATA and USERPROFILE under <work>\\protéomique łódź\\ (ł and ź
      are outside the ANSI code page of an English Windows)
  W2  the installed runtime's java runs; its java.home is the installed
      runtime; sun.jnu.encoding and native.encoding are printed
  W3  its --list-modules shows javafx.base, javafx.graphics, javafx.controls
  W4  that java runs the pinned Limelight converter JAR (--version), as the
      product launches the converter and PDV
  W5  the installed CometGUI.exe, started in that environment from an
      accented launch directory, shows a window titled CometGUI owned by the
      process it started (Get-Process MainWindowTitle), within the deadline
  W6  that process is the installed CometGUI.exe and the jvm.dll it has
      loaded is the installed runtime's
  W6a THE LAUNCHER'S LOCALE, through the packaged launcher (PHASE-16 unit 9
      round 2): the JVM it started reports, by jcmd VM.system_properties
      (the JDK's diagnostic tool, attached from outside; it sets nothing),
      user.dir the accented launch directory character for character;
      sun.jnu.encoding, native.encoding and user.home are printed as
      measured (user.home is the Windows profile's, not USERPROFILE's)
  W7  it stops cleanly: CloseMainWindow (the window's close button) makes it
      exit with status 0 within 60 s
  W8  it printed no exception and no restricted-method or native-access
      warning
  W9  nothing in the installation changed (path, size, SHA-256 of every file)
  W10 what it wrote went under the accented home: the launch directory is
      still empty, and the real %APPDATA%\\CometGUI and %LOCALAPPDATA%\\CometGUI
      did not appear; what it wrote under the accented home is listed
  W11 msiexec removes it again, exit 0, and the installation directory is gone

The read-only install-tree check of Linux (S5) has no counterpart: the runner
runs elevated, so the per-machine ACLs that keep a user out of Program Files
do not apply to it; W9 shows the application wrote nothing there.
"""

import argparse
import hashlib
import os
import shutil
import subprocess
import sys
import time

ACCENTED = "prot\u00e9omique \u0142\u00f3d\u017a"
FAILED = []


def say(text):
    # The paths printed hold characters outside the runner's ANSI code page,
    # which is what Python's stdout to a pipe defaults to; write UTF-8.
    sys.stdout.buffer.write((text + "\n").encode("utf-8", "backslashreplace"))
    sys.stdout.flush()


def check(cid, ok, detail):
    say(("[PASS] " if ok else "[FAIL] ") + cid + " " + detail)
    if not ok:
        FAILED.append(cid)
    return ok


def powershell(script):
    done = subprocess.run(
        ["powershell.exe", "-NoProfile", "-NonInteractive", "-Command", script],
        capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=60)
    return done.returncode, done.stdout.strip(), done.stderr.strip()


def tree(root):
    found = {}
    for here, _, files in os.walk(root):
        for name in files:
            path = os.path.join(here, name)
            with open(path, "rb") as handle:
                digest = hashlib.sha256(handle.read()).hexdigest()
            found[os.path.relpath(path, root)] = (os.path.getsize(path), digest)
    return found


def listing(root):
    out = []
    for here, _, files in os.walk(root):
        for name in files:
            out.append(os.path.relpath(os.path.join(here, name), root))
    return sorted(out)


def unescape(text):
    """java.util.Properties.store's escapes undone: \\uXXXX, \\t \\n \\r \\f, and a
    backslash before any other character (":", "=", "#", "!", " ", "\\")."""
    out, i = [], 0
    while i < len(text):
        ch = text[i]
        if ch == "\\" and i + 1 < len(text):
            nxt = text[i + 1]
            if nxt == "u" and i + 6 <= len(text):
                out.append(chr(int(text[i + 2:i + 6], 16)))
                i += 6
                continue
            out.append({"t": "\t", "n": "\n", "r": "\r", "f": "\f"}.get(nxt, nxt))
            i += 2
            continue
        out.append(ch)
        i += 1
    return "".join(out)


def jvm_properties(jcmd, pid):
    """The running JVM's system properties, by jcmd VM.system_properties, which
    prints them as Properties.store does: ASCII, everything else escaped."""
    done = subprocess.run([jcmd, str(pid), "VM.system_properties"], capture_output=True, timeout=120)
    text = done.stdout.decode("latin-1")
    props = {}
    for line in text.splitlines():
        if "=" in line and not line.startswith("#"):
            key, _, value = line.partition("=")
            props[unescape(key.strip())] = unescape(value)
    head = (text + done.stderr.decode("utf-8", "replace")).strip().splitlines()[:3]
    return done.returncode, props, head


def same(a, b):
    return os.path.normcase(os.path.normpath(a)) == os.path.normcase(os.path.normpath(b))


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--msi", required=True)
    parser.add_argument("--converter-jar", required=True)
    parser.add_argument("--jcmd", required=True)
    parser.add_argument("--work", required=True)
    parser.add_argument("--window-deadline", type=int, default=120)
    args = parser.parse_args()

    work = os.path.abspath(args.work)
    if os.path.exists(work):
        sys.exit(f"smoke-installed-windows.py: {work} exists; it must be new")
    install = os.path.join(work, "install", "CometGUI")
    home = os.path.join(work, ACCENTED, "home")
    launch = os.path.join(work, ACCENTED, "launch directory")
    appdata = os.path.join(home, "AppData", "Roaming")
    localappdata = os.path.join(home, "AppData", "Local")
    for d in (os.path.dirname(install), appdata, localappdata, launch):
        os.makedirs(d)
    real_appdata = os.environ.get("APPDATA", "")
    real_local = os.environ.get("LOCALAPPDATA", "")
    real_before = {p: os.path.exists(p) for p in (
        os.path.join(real_appdata, "CometGUI"), os.path.join(real_local, "CometGUI")) if p}

    # ---- W0 install ---------------------------------------------------------
    log = os.path.join(work, "msiexec-install.log")
    command = f'msiexec /i "{args.msi}" /qn /norestart INSTALLDIR="{install}" /l*v "{log}"'
    say("== install: " + command)
    status = subprocess.run(command, timeout=900).returncode
    exe = os.path.join(install, "CometGUI.exe")
    java = os.path.join(install, "runtime", "bin", "java.exe")
    cfg = os.path.join(install, "app", "CometGUI.cfg")
    present = all(os.path.isfile(p) for p in (exe, java, cfg))
    if not check("W0", status == 0 and present,
                 f"msiexec /i exit {status}; CometGUI.exe, app\\CometGUI.cfg, runtime\\bin\\java.exe "
                 f"{'present' if present else 'MISSING'} under {install}"):
        if os.path.isdir(os.path.dirname(install)):
            say("  installed: " + " ".join(listing(os.path.dirname(install))[:40]))
        return finish(work, args.msi, install, uninstall=status == 0)
    with open(cfg, encoding="utf-8", errors="replace") as handle:
        cfg_text = handle.read()
    say("  launcher configuration java-options: " + "; ".join(
        line for line in cfg_text.splitlines() if line.startswith("java-options")))
    check("W0a", "java-options=--enable-native-access=ALL-UNNAMED" in cfg_text.splitlines()
          and "jnu" not in cfg_text.lower(),
          "the launcher configuration carries --enable-native-access=ALL-UNNAMED and no sun.jnu.encoding")
    before = tree(install)
    say(f"  installation: {len(before)} files")

    # ---- W1 environment -----------------------------------------------------
    system_root = os.environ.get("SystemRoot", r"C:\Windows")
    path = os.pathsep.join([os.path.join(system_root, "System32"), system_root])
    env = {
        "SystemRoot": system_root, "SystemDrive": os.environ.get("SystemDrive", "C:"),
        "WINDIR": system_root, "PATH": path,
        "TEMP": os.environ.get("TEMP", ""), "TMP": os.environ.get("TMP", ""),
        "USERNAME": os.environ.get("USERNAME", ""), "COMPUTERNAME": os.environ.get("COMPUTERNAME", ""),
        "NUMBER_OF_PROCESSORS": os.environ.get("NUMBER_OF_PROCESSORS", "1"),
        "PROCESSOR_ARCHITECTURE": os.environ.get("PROCESSOR_ARCHITECTURE", "AMD64"),
        "APPDATA": appdata, "LOCALAPPDATA": localappdata, "USERPROFILE": home,
    }
    check("W1", shutil.which("java", path=path) is None and "JAVA_HOME" not in env,
          f"no java on PATH={path}, no JAVA_HOME; APPDATA={appdata}")

    # ---- W2-W4 the runtime --------------------------------------------------
    shown = subprocess.run([java, "-XshowSettings:properties", "-version"], env=env,
                           capture_output=True, text=True, encoding="utf-8", errors="replace")
    props = {}
    for line in shown.stderr.splitlines():
        if " = " in line:
            key, _, value = line.strip().partition(" = ")
            props[key] = value
    runtime = os.path.join(install, "runtime")
    check("W2", shown.returncode == 0 and same(props.get("java.home", ""), runtime),
          f"java runs (exit {shown.returncode}); java.home={props.get('java.home')}; "
          f"sun.jnu.encoding={props.get('sun.jnu.encoding')} native.encoding={props.get('native.encoding')}")
    modules = subprocess.run([java, "--list-modules"], env=env, capture_output=True, text=True)
    names = {m.split("@")[0] for m in modules.stdout.split()}
    check("W3", {"javafx.base", "javafx.graphics", "javafx.controls"} <= names,
          f"{len(names)} runtime modules, the three JavaFX modules among them")
    conv = subprocess.run([java, "-jar", args.converter_jar, "--version"], env=env,
                          capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=300)
    text = (conv.stdout + conv.stderr).strip()
    check("W4", conv.returncode == 0 and any(ch.isdigit() for ch in text),
          f"java -jar converter --version: exit {conv.returncode}: {text.splitlines()[0] if text else 'no output'}")

    # ---- W5-W8 the application ----------------------------------------------
    out_path = os.path.join(work, "app-output.txt")
    with open(out_path, "wb") as out:
        process = subprocess.Popen([exe], cwd=launch, env=env, stdout=out, stderr=subprocess.STDOUT)
        pid = process.pid
        title, deadline = "", time.time() + args.window_deadline
        while time.time() < deadline and process.poll() is None:
            _, title, _ = powershell(f"(Get-Process -Id {pid}).MainWindowTitle")
            if title:
                break
            time.sleep(1)
        check("W5", title == "CometGUI",
              f"a window titled {title!r} owned by pid {pid} "
              f"({'exited ' + str(process.returncode) if process.poll() is not None else 'running'})")
        if process.poll() is None:
            _, proc_path, _ = powershell(f"(Get-Process -Id {pid}).Path")
            _, jvm, _ = powershell(
                f"(Get-Process -Id {pid}).Modules | Where-Object {{ $_.ModuleName -eq 'jvm.dll' }} "
                f"| ForEach-Object {{ $_.FileName }}")
            check("W6", same(proc_path, exe) and bool(jvm) and same(jvm.splitlines()[0],
                  os.path.join(runtime, "bin", "server", "jvm.dll")),
                  f"process {proc_path}; jvm.dll {jvm or 'not loaded'}")
            code, props, head = jvm_properties(args.jcmd, pid)
            # same(): Windows paths compare without regard to case; an accented
            # letter lost or replaced still differs.
            check("W6a", code == 0 and same(props.get("user.dir", ""), launch),
                  f"jcmd VM.system_properties exit {code}: user.dir={props.get('user.dir')!r} "
                  f"(launched from {launch!r}); MEASURED sun.jnu.encoding={props.get('sun.jnu.encoding')} "
                  f"native.encoding={props.get('native.encoding')} user.home={props.get('user.home')!r}"
                  + ("" if code == 0 else f" ({head})"))
            _, closed, _ = powershell(f"(Get-Process -Id {pid}).CloseMainWindow()")
            try:
                code = process.wait(timeout=60)
            except subprocess.TimeoutExpired:
                process.kill()
                code = "still running after 60 s (killed)"
            check("W7", code == 0, f"CloseMainWindow() -> {closed}; exit status {code}")
        else:
            check("W6", False, "the process had already exited")
            check("W6a", False, "no process to read the properties of")
            check("W7", False, f"it exited by itself with status {process.returncode}")
    with open(out_path, encoding="utf-8", errors="replace") as handle:
        output = handle.read()
    bad = [line for line in output.splitlines()
           if "Exception" in line or "WARNING: A restricted method" in line
           or "WARNING: java.lang.System::load" in line or "native access" in line.lower()]
    say("  application output: " + (repr(output[:2000]) if output else "(nothing)"))
    check("W8", not bad, "no exception or native-access warning" if not bad else "; ".join(bad[:5]))

    # ---- W9-W10 what it wrote -----------------------------------------------
    after = tree(install)
    changed = sorted(set(before) ^ set(after)) + sorted(
        k for k in set(before) & set(after) if before[k] != after[k])
    check("W9", not changed, "nothing in the installation changed" if not changed
          else "changed: " + " ".join(changed[:20]))
    in_launch = listing(launch)
    in_home = listing(home)
    real_after = {p: os.path.exists(p) for p in real_before}
    appeared = [p for p in real_after if real_after[p] and not real_before[p]]
    check("W10", not in_launch and not appeared,
          f"launch directory {'empty' if not in_launch else in_launch}; real profile "
          f"{'untouched' if not appeared else 'GAINED ' + ' '.join(appeared)}; under the accented home: "
          f"{len(in_home)} file(s) {in_home[:12]}")
    return finish(work, args.msi, install, uninstall=True)


def finish(work, msi, install, uninstall):
    if uninstall:
        log = os.path.join(work, "msiexec-uninstall.log")
        status = subprocess.run(f'msiexec /x "{msi}" /qn /norestart /l*v "{log}"', timeout=900).returncode
        check("W11", status == 0 and not os.path.exists(os.path.join(install, "CometGUI.exe")),
              f"msiexec /x exit {status}; CometGUI.exe {'gone' if not os.path.exists(os.path.join(install, 'CometGUI.exe')) else 'STILL THERE'}")
    if FAILED:
        say(f"smoke-installed-windows.py: FAILED -- {', '.join(FAILED)}")
        return 1
    say("smoke-installed-windows.py: PASSED -- W0-W11 on the release MSI")
    return 0


if __name__ == "__main__":
    sys.exit(main())
