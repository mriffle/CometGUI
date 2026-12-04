#!/usr/bin/env python3
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
"""smoke-installed-macos.py -- install the release .dmg on a macOS runner and
prove, from outside the application, that it starts and stops cleanly with a
java on PATH and JAVA_HOME that it must ignore, from a launch directory and a
home whose names are not ASCII, and with no locale in its environment
(PHASE-16 unit 9 round 2; the macOS form of scripts/package/smoke-installed.sh,
which reads an X display and Linux's /proc and cannot run here).

    python3 smoke-installed-macos.py --dmg DMG --converter-jar JAR --jcmd JCMD --work DIR

No test bridge: everything is read from macOS itself (hdiutil, the window
server's window list through CoreGraphics, the process table through libproc
and lsof) and from the application's own JVM through jcmd, the JDK's
diagnostic command tool, attached as any developer attaches it.  jcmd reads
the properties the packaged launcher's JVM is running with; it sets nothing.

THE CHECKS (each prints [PASS] or [FAIL] with its id; exit 1 if any failed):
  M0  hdiutil attaches the .dmg read-only; it holds CometGUI.app, which is
      copied with ditto into a new directory outside the checkout (as a user
      drags it to a folder of Applications); the image is detached; the
      bundle's launcher, launcher configuration and runtime java are there
  M0a the launcher configuration carries --enable-native-access=ALL-UNNAMED
      and no sun.jnu.encoding
  M1  the launch environment: a decoy JDK first on PATH and named by
      JAVA_HOME (its bin/java records that it ran and fails; its libjvm.dylib
      is not a library), HOME and CFFIXED_USER_HOME under
      <work>/protéomique łódź/ (WHERE macOS's JDK TAKES user.home, below), no
      LANG and no LC_* variable
  M2  the installed runtime's java runs; its java.home is the installed
      runtime; sun.jnu.encoding and native.encoding are printed
  M3  its --list-modules shows javafx.base, javafx.graphics, javafx.controls
  M4  that java runs the pinned Limelight converter JAR (--version), as the
      product launches the converter and PDV
  M5  the installed Contents/MacOS/CometGUI, started in that environment from
      the accented launch directory, shows an on-screen window owned by the
      process it started, whose owner is CometGUI (and whose title, where the
      window server gives titles, is CometGUI), within the deadline
  M6  that process's executable is the installed launcher (proc_pidpath), and
      the only libjvm.dylib it has mapped is the installed runtime's (lsof)
  M7  THE LAUNCHER'S LOCALE, through the packaged launcher: the JVM it
      started reports, by jcmd VM.system_properties, sun.jnu.encoding UTF-8
      and user.dir the accented launch directory, character for character
  M7a the same JVM's user.home is the accented home, character for character
      -- the directory the product's data directory is made under on macOS
      (user.home/Library/Application Support/CometGUI)
  M8  it stops cleanly: asked to quit as the Dock asks an application
      (NSRunningApplication terminate), it exits with status 0 within 60 s
  M9  it printed no exception and no restricted-method or native-access
      warning, and the decoy java never ran
  M10 nothing in the installation changed (path, size, SHA-256 of every file)
  M11 what it wrote went under the accented home: the launch directory is
      still empty, and nothing appeared in the real home's Library/
      Application Support/CometGUI; what it wrote under the accented home is
      listed
  M12 the installation is removed (a .dmg application has no uninstaller:
      the copied bundle is deleted) and is gone
Then M5-M9, M7a and M11 again (as L5-L9, L7a, L11) for one more launch with
LC_ALL=POSIX, the locale a POSIX shell gives when it names none.

WHERE macOS's JDK TAKES user.home (PHASE-16 unit 9 round 3).  Not from
$HOME.  Release run 2 (2026-12-01) set HOME to the accented home and the JVM
reported user.home='/Users/runner' (its M7 and L7 were red for that alone:
sun.jnu.encoding UTF-8 and the accented user.dir both FORMED).  OpenJDK's
java_props_md.c sets user.home on macOS by setUserHome
(java_props_macosx.c), which is NSHomeDirectory(); $HOME is read only when
that gives nothing or one character.  NSHomeDirectory is CoreFoundation's
home lookup, which (CFPlatform.c, _CFCopyHomeDirURLForUser) takes
CFFIXED_USER_HOME first, when the process is not set-uid, then the password
database's home -- the account's.  A user whose account home has such a name
gets it from the password database; the runner's account cannot be renamed,
so the launch environment names the accented home in CFFIXED_USER_HOME, the
variable macOS's own lookup honours, and in HOME, for anything that reads
HOME.  M7a then requires user.home to be that home exactly; its detail prints
the password database's home and HOME beside it, so a red M7a says which
source the JVM used.  The product reads no HOME on macOS: its data directory
is user.home's (cometgui-app PlatformFileSystemAccess).
"""

import argparse
import ctypes
import ctypes.util
import hashlib
import os
import pwd
import shutil
import subprocess
import sys
import time

ACCENTED = "protéomique łódź"
FAILED = []


def say(text):
    sys.stdout.buffer.write((text + "\n").encode("utf-8", "backslashreplace"))
    sys.stdout.flush()


def check(cid, ok, detail):
    say(("[PASS] " if ok else "[FAIL] ") + cid + " " + detail)
    if not ok:
        FAILED.append(cid)
    return ok


def run(argv, **kw):
    done = subprocess.run(argv, capture_output=True, text=True, encoding="utf-8", errors="replace", **kw)
    return done.returncode, done.stdout, done.stderr


def tree(root):
    found = {}
    for here, _, files in os.walk(root):
        for name in files:
            path = os.path.join(here, name)
            if os.path.islink(path):
                found[os.path.relpath(path, root)] = ("link", os.readlink(path))
                continue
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


# --- CoreGraphics: the window server's list of on-screen windows -------------
_cf = ctypes.CDLL(ctypes.util.find_library("CoreFoundation"))
_cg = ctypes.CDLL(ctypes.util.find_library("CoreGraphics"))
_cf.CFArrayGetCount.restype = ctypes.c_long
_cf.CFArrayGetCount.argtypes = [ctypes.c_void_p]
_cf.CFArrayGetValueAtIndex.restype = ctypes.c_void_p
_cf.CFArrayGetValueAtIndex.argtypes = [ctypes.c_void_p, ctypes.c_long]
_cf.CFDictionaryGetValue.restype = ctypes.c_void_p
_cf.CFDictionaryGetValue.argtypes = [ctypes.c_void_p, ctypes.c_void_p]
_cf.CFStringCreateWithCString.restype = ctypes.c_void_p
_cf.CFStringCreateWithCString.argtypes = [ctypes.c_void_p, ctypes.c_char_p, ctypes.c_uint32]
_cf.CFStringGetCString.restype = ctypes.c_bool
_cf.CFStringGetCString.argtypes = [ctypes.c_void_p, ctypes.c_char_p, ctypes.c_long, ctypes.c_uint32]
_cf.CFNumberGetValue.restype = ctypes.c_bool
_cf.CFNumberGetValue.argtypes = [ctypes.c_void_p, ctypes.c_int, ctypes.c_void_p]
_cf.CFRelease.argtypes = [ctypes.c_void_p]
_cg.CGWindowListCopyWindowInfo.restype = ctypes.c_void_p
_cg.CGWindowListCopyWindowInfo.argtypes = [ctypes.c_uint32, ctypes.c_uint32]
_UTF8 = 0x08000100
_SINT64 = 4
_ON_SCREEN_ONLY = 1 << 0
_EXCLUDE_DESKTOP = 1 << 4


def _key(name):
    return _cf.CFStringCreateWithCString(None, name.encode(), _UTF8)


_KEYS = {k: _key(k) for k in ("kCGWindowOwnerPID", "kCGWindowOwnerName", "kCGWindowName", "kCGWindowLayer")}


def _string(ref):
    if not ref:
        return None
    buf = ctypes.create_string_buffer(1024)
    return buf.value.decode("utf-8") if _cf.CFStringGetCString(ref, buf, 1024, _UTF8) else None


def _number(ref):
    if not ref:
        return None
    value = ctypes.c_int64()
    return value.value if _cf.CFNumberGetValue(ref, _SINT64, ctypes.byref(value)) else None


def windows_of(pid):
    """[(owner name, title or None, layer)] of the on-screen windows owned by pid."""
    found = []
    array = _cg.CGWindowListCopyWindowInfo(_ON_SCREEN_ONLY | _EXCLUDE_DESKTOP, 0)
    if not array:
        return found
    try:
        for i in range(_cf.CFArrayGetCount(array)):
            entry = _cf.CFArrayGetValueAtIndex(array, i)
            if _number(_cf.CFDictionaryGetValue(entry, _KEYS["kCGWindowOwnerPID"])) != pid:
                continue
            found.append((_string(_cf.CFDictionaryGetValue(entry, _KEYS["kCGWindowOwnerName"])),
                          _string(_cf.CFDictionaryGetValue(entry, _KEYS["kCGWindowName"])),
                          _number(_cf.CFDictionaryGetValue(entry, _KEYS["kCGWindowLayer"]))))
    finally:
        _cf.CFRelease(array)
    return found


# --- libproc: a process's executable ----------------------------------------
_proc = ctypes.CDLL(ctypes.util.find_library("proc") or "/usr/lib/libproc.dylib")
_proc.proc_pidpath.restype = ctypes.c_int
_proc.proc_pidpath.argtypes = [ctypes.c_int, ctypes.c_char_p, ctypes.c_uint32]


def executable_of(pid):
    buf = ctypes.create_string_buffer(4096)
    n = _proc.proc_pidpath(pid, buf, 4096)
    return buf.value.decode("utf-8", "replace") if n > 0 else None


# --- AppKit through the Objective-C runtime: ask an application to quit -----
_objc = ctypes.CDLL(ctypes.util.find_library("objc"))
ctypes.CDLL(ctypes.util.find_library("AppKit"))
_objc.objc_getClass.restype = ctypes.c_void_p
_objc.objc_getClass.argtypes = [ctypes.c_char_p]
_objc.sel_registerName.restype = ctypes.c_void_p
_objc.sel_registerName.argtypes = [ctypes.c_char_p]


def terminate(pid):
    """NSRunningApplication's terminate: the quit a user gives from the Dock."""
    send_pid = ctypes.CFUNCTYPE(ctypes.c_void_p, ctypes.c_void_p, ctypes.c_void_p, ctypes.c_int)(
        ("objc_msgSend", _objc))
    send_bool = ctypes.CFUNCTYPE(ctypes.c_bool, ctypes.c_void_p, ctypes.c_void_p)(("objc_msgSend", _objc))
    cls = _objc.objc_getClass(b"NSRunningApplication")
    app = send_pid(cls, _objc.sel_registerName(b"runningApplicationWithProcessIdentifier:"), pid)
    if not app:
        return "no NSRunningApplication for the pid"
    return "terminate -> " + str(send_bool(app, _objc.sel_registerName(b"terminate")))


def mapped_jvms(pid):
    code, out, err = run(["lsof", "-n", "-P", "-p", str(pid), "-Fn"], timeout=60)
    return sorted({line[1:] for line in out.splitlines() if line.startswith("n") and line.endswith("/libjvm.dylib")}), code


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


def launch(label, prefix, app, runtime, exe, base, decoy, extra_env, args, real_support):
    """One launch of the installed launcher; prefix M (the full set) or L (LC_ALL=POSIX)."""
    home = os.path.join(base, "home")
    cwd = os.path.join(base, "launch directory")
    os.makedirs(home)
    os.makedirs(cwd)
    ran = os.path.join(decoy, "ran")
    env = {"PATH": f"{decoy}/bin:/usr/bin:/bin:/usr/sbin:/sbin", "JAVA_HOME": decoy, "HOME": home,
           "CFFIXED_USER_HOME": home,
           "USER": os.environ.get("USER", ""), "LOGNAME": os.environ.get("LOGNAME", ""),
           "TMPDIR": os.environ.get("TMPDIR", "/tmp")}
    env.update(extra_env)
    out_path = os.path.join(os.path.dirname(base), f"{prefix}-app-output.txt")
    support_before = os.path.exists(real_support)
    say(f"== launch {label}: {exe} from {cwd}")
    with open(out_path, "wb") as out:
        process = subprocess.Popen([exe], cwd=cwd, env=env, stdout=out, stderr=subprocess.STDOUT)
        pid = process.pid
        wins, deadline = [], time.time() + args.window_deadline
        while time.time() < deadline and process.poll() is None:
            wins = [w for w in windows_of(pid) if w[2] == 0]
            if wins:
                break
            time.sleep(1)
        owner, title = (wins[0][0], wins[0][1]) if wins else (None, None)
        check(f"{prefix}5", bool(wins) and owner == "CometGUI" and title in (None, "CometGUI"),
              f"{label}: on-screen window(s) of pid {pid}: {wins or 'none'} "
              f"({'exited ' + str(process.returncode) if process.poll() is not None else 'running'})")
        if process.poll() is None:
            exe_seen = executable_of(pid)
            jvms, lsof_code = mapped_jvms(pid)
            want_jvm = os.path.join(runtime, "Contents", "Home", "lib", "server", "libjvm.dylib")
            check(f"{prefix}6", exe_seen is not None and os.path.realpath(exe_seen) == os.path.realpath(exe)
                  and [os.path.realpath(j) for j in jvms] == [os.path.realpath(want_jvm)],
                  f"{label}: executable {exe_seen}; libjvm mapped (lsof exit {lsof_code}): {jvms or 'none'}; "
                  f"expected {want_jvm}")
            code, props, head = jvm_properties(args.jcmd, pid)
            jnu, udir, uhome = props.get("sun.jnu.encoding"), props.get("user.dir"), props.get("user.home")
            check(f"{prefix}7", code == 0 and jnu == "UTF-8" and udir == cwd,
                  f"{label}: jcmd VM.system_properties exit {code}: sun.jnu.encoding={jnu} "
                  f"native.encoding={props.get('native.encoding')} file.encoding={props.get('file.encoding')} "
                  f"user.dir={udir!r} (launched from {cwd!r})"
                  + ("" if code == 0 else f" ({head})"))
            check(f"{prefix}7a", code == 0 and uhome == home,
                  f"{label}: user.home={uhome!r}; the accented home {home!r} (CFFIXED_USER_HOME and HOME); "
                  f"the password database's home {pwd.getpwuid(os.getuid()).pw_dir!r}")
            asked = terminate(pid)
            try:
                status = process.wait(timeout=60)
            except subprocess.TimeoutExpired:
                process.kill()
                status = "still running after 60 s (killed)"
            check(f"{prefix}8", status == 0, f"{label}: {asked}; exit status {status}")
        else:
            check(f"{prefix}6", False, f"{label}: the process had already exited ({process.returncode})")
            check(f"{prefix}7", False, f"{label}: no process to read the properties of")
            check(f"{prefix}7a", False, f"{label}: no process to read the properties of")
            check(f"{prefix}8", False, f"{label}: it exited by itself with status {process.returncode}")
    with open(out_path, encoding="utf-8", errors="replace") as handle:
        output = handle.read()
    bad = [line for line in output.splitlines()
           if "Exception" in line or "WARNING: A restricted method" in line
           or "WARNING: java.lang.System::load" in line or "native access" in line.lower()]
    say(f"  application output ({label}): " + (repr(output[:2000]) if output else "(nothing)"))
    decoy_ran = open(ran, encoding="utf-8", errors="replace").read().strip() if os.path.exists(ran) else ""
    check(f"{prefix}9", not bad and not decoy_ran,
          f"{label}: " + ("no exception or native-access warning" if not bad else "; ".join(bad[:5]))
          + ("; the decoy java never ran" if not decoy_ran else f"; THE JAVA ON PATH RAN: {decoy_ran[:200]}"))
    in_cwd = listing(cwd)
    in_home = listing(home)
    appeared = os.path.exists(real_support) and not support_before
    check(f"{prefix}11", not in_cwd and not appeared,
          f"{label}: launch directory {'empty' if not in_cwd else in_cwd[:6]}; real {real_support} "
          f"{'untouched' if not appeared else 'APPEARED'}; under the accented home: {len(in_home)} file(s) "
          f"{in_home[:12]}")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--dmg", required=True)
    parser.add_argument("--converter-jar", required=True)
    parser.add_argument("--jcmd", required=True)
    parser.add_argument("--work", required=True)
    parser.add_argument("--window-deadline", type=int, default=120)
    args = parser.parse_args()

    work = os.path.abspath(args.work)
    if os.path.exists(work):
        sys.exit(f"smoke-installed-macos.py: {work} exists; it must be new")
    folder = os.path.join(work, "Applications")
    mount = os.path.join(work, "mount")
    os.makedirs(folder)
    os.makedirs(mount)
    app = os.path.join(folder, "CometGUI.app")
    contents = os.path.join(app, "Contents")
    exe = os.path.join(contents, "MacOS", "CometGUI")
    runtime = os.path.join(contents, "runtime")
    java = os.path.join(runtime, "Contents", "Home", "bin", "java")
    cfg = os.path.join(contents, "app", "CometGUI.cfg")
    real_support = os.path.join(os.path.expanduser("~"), "Library", "Application Support", "CometGUI")

    # ---- M0 install -----------------------------------------------------------
    code, out, err = run(["hdiutil", "attach", "-readonly", "-nobrowse", "-noautoopen",
                          "-mountpoint", mount, args.dmg], timeout=600)
    say(f"== hdiutil attach exit {code}: {(out + err).strip()[:400]}")
    held = sorted(os.listdir(mount)) if code == 0 else []
    copied = 1
    if code == 0 and "CometGUI.app" in held:
        copied, cout, cerr = run(["ditto", os.path.join(mount, "CometGUI.app"), app], timeout=600)
    dcode, dout, derr = run(["hdiutil", "detach", mount], timeout=300) if code == 0 else (1, "", "not attached")
    present = all(os.path.isfile(p) for p in (exe, java, cfg))
    if not check("M0", code == 0 and copied == 0 and dcode == 0 and present,
                 f"the image held {held}; ditto exit {copied}; detach exit {dcode}; "
                 f"Contents/MacOS/CometGUI, Contents/app/CometGUI.cfg, the runtime's bin/java "
                 f"{'present' if present else 'MISSING'} under {app}"):
        return finish(app)
    with open(cfg, encoding="utf-8", errors="replace") as handle:
        cfg_text = handle.read()
    say("  launcher configuration java-options: " + "; ".join(
        line for line in cfg_text.splitlines() if line.startswith("java-options")))
    check("M0a", "java-options=--enable-native-access=ALL-UNNAMED" in cfg_text.splitlines()
          and "jnu" not in cfg_text.lower(),
          "the launcher configuration carries --enable-native-access=ALL-UNNAMED and no sun.jnu.encoding")
    before = tree(app)
    say(f"  installation: {len(before)} files")

    # ---- M1 the decoy JDK and the environment -------------------------------
    decoy = os.path.join(work, "decoy-jdk")
    os.makedirs(os.path.join(decoy, "bin"))
    os.makedirs(os.path.join(decoy, "lib", "server"))
    with open(os.path.join(decoy, "bin", "java"), "w", encoding="utf-8") as handle:
        handle.write(f'#!/bin/sh\nprintf "%s\\n" "$0 $*" >> "{decoy}/ran"\n'
                     'echo "decoy java: the java on this machine must not be used" >&2\nexit 97\n')
    os.chmod(os.path.join(decoy, "bin", "java"), 0o755)
    with open(os.path.join(decoy, "lib", "server", "libjvm.dylib"), "w", encoding="utf-8") as handle:
        handle.write("not a library: the decoy JDK of smoke-installed-macos.py\n")
    found = shutil.which("java", path=f"{decoy}/bin:/usr/bin:/bin")
    check("M1", found == os.path.join(decoy, "bin", "java"),
          f"java on the launch PATH is the decoy {found}; JAVA_HOME={decoy}; no LANG, no LC_*; "
          f"the system's own /usr/bin/java {'is there too' if os.path.exists('/usr/bin/java') else 'is absent'}")

    # ---- M2-M4 the runtime ----------------------------------------------------
    plain = {"PATH": "/usr/bin:/bin", "HOME": os.path.join(work, "runtime-home")}
    os.makedirs(plain["HOME"])
    code, out, err = run([java, "-XshowSettings:properties", "-version"], env=plain)
    props = {}
    for line in err.splitlines():
        if " = " in line:
            key, _, value = line.strip().partition(" = ")
            props[key] = value
    want_home = os.path.join(runtime, "Contents", "Home")
    check("M2", code == 0 and os.path.realpath(props.get("java.home", "")) == os.path.realpath(want_home),
          f"java runs (exit {code}); java.home={props.get('java.home')}; "
          f"sun.jnu.encoding={props.get('sun.jnu.encoding')} native.encoding={props.get('native.encoding')}")
    code, out, err = run([java, "--list-modules"], env=plain)
    names = {m.split("@")[0] for m in out.split()}
    check("M3", {"javafx.base", "javafx.graphics", "javafx.controls"} <= names,
          f"{len(names)} runtime modules, the three JavaFX modules among them")
    code, out, err = run([java, "-jar", args.converter_jar, "--version"], env=plain, timeout=300)
    text = (out + err).strip()
    check("M4", code == 0 and "cometPercolator2LimelightXML.jar v2.8.1" in text,
          f"java -jar converter --version: exit {code}: {text.splitlines()[0] if text else 'no output'}")

    # ---- M5-M9, M11: the application, no locale variable ------------------------
    launch("no locale variable", "M", app, runtime, exe, os.path.join(work, ACCENTED), decoy, {}, args, real_support)

    # ---- M10 the installation unchanged --------------------------------------
    after = tree(app)
    changed = sorted(set(before) ^ set(after)) + sorted(
        k for k in set(before) & set(after) if before[k] != after[k])
    check("M10", not changed, "nothing in the installation changed" if not changed
          else "changed: " + " ".join(changed[:20]))

    # ---- L5-L9, L11: once more with LC_ALL=POSIX -------------------------------
    launch("LC_ALL=POSIX", "L", app, runtime, exe, os.path.join(work, ACCENTED + " POSIX"), decoy,
           {"LC_ALL": "POSIX"}, args, real_support)
    return finish(app)


def finish(app):
    if os.path.isdir(app):
        shutil.rmtree(app)
        check("M12", not os.path.exists(app), f"the installed bundle {app} removed")
    if FAILED:
        say(f"smoke-installed-macos.py: FAILED -- {', '.join(FAILED)}")
        return 1
    say("smoke-installed-macos.py: PASSED -- M0-M12 (M0a, M7a) and L5-L11 (L7a) on the release .dmg")
    return 0


if __name__ == "__main__":
    sys.exit(main())
