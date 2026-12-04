#!/usr/bin/env python3
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
"""desktop_windows.py -- on a Windows or macOS desktop, find the packaged
application's window from OUTSIDE the application and ask it to close the way a
user does (PHASE-16 unit 10c; the Windows and macOS counterpart of
scripts/package/x11_windows.py, which Tier B's LaunchedCometGui uses on Linux).

    python desktop_windows.py wait  --pid PID --title TITLE --deadline SECONDS
    python desktop_windows.py close --pid PID

PID is the process the JVM runs in -- the one the test bridge reports.  The
release smokes measured both mechanisms on the hosted runners, and this script
runs THEIR code, loaded from scripts/package/smoke-installed-windows.py and
scripts/package/smoke-installed-macos.py, rather than a copy of it:

  Windows  "wait": the process's MainWindowTitle (Get-Process, through
           PowerShell; W5).  "close": its CloseMainWindow(), which is what the
           window's close button does (W7).
  macOS    "wait": an on-screen window owned by PID in the window server's list
           (CoreGraphics), whose owner name is TITLE (M5; the window server
           gives a title only to a process allowed to record the screen).
           "close": NSRunningApplication terminate, the Quit a user gives from
           the Dock (M8).

"wait" polls an observable fact (a bounded poll on the window list, not a fixed
sleep) until the window is there, prints "<id> <title>" and exits 0; exits 1
naming what it saw at the deadline, or as soon as PID has exited.  "close"
exits 0 when the request was delivered (the caller then waits for the process
to end), 1 otherwise, printing what happened.  Exit 2: misuse or a platform
other than Windows and macOS.
"""

import argparse
import importlib.util
import os
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))


def smoke(platform):
    """The release smoke's module for this platform, loaded from its file."""
    name = {"windows": "smoke-installed-windows.py", "macos": "smoke-installed-macos.py"}[platform]
    spec = importlib.util.spec_from_file_location("cometgui_smoke_" + platform, os.path.join(HERE, name))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def alive(pid):
    try:
        os.kill(pid, 0)
    except OSError:
        return False
    return True


def windows_title(module, pid):
    code, title, _ = module.powershell(f"(Get-Process -Id {pid} -ErrorAction Stop).MainWindowTitle")
    return code == 0, title


def windows_handle(module, pid):
    _, handle, _ = module.powershell(f"(Get-Process -Id {pid}).MainWindowHandle")
    return handle


def main():
    parser = argparse.ArgumentParser()
    sub = parser.add_subparsers(dest="command", required=True)
    wait = sub.add_parser("wait")
    wait.add_argument("--pid", type=int, required=True)
    wait.add_argument("--title", required=True)
    wait.add_argument("--deadline", type=int, required=True)
    close = sub.add_parser("close")
    close.add_argument("--pid", type=int, required=True)
    args = parser.parse_args()

    if sys.platform.startswith("win"):
        platform = "windows"
    elif sys.platform == "darwin":
        platform = "macos"
    else:
        print(f"desktop_windows.py: {sys.platform} is neither Windows nor macOS; "
              "use scripts/package/x11_windows.py on Linux", file=sys.stderr)
        return 2
    module = smoke(platform)

    if args.command == "wait":
        end = time.monotonic() + args.deadline
        seen = None
        while True:
            if platform == "windows":
                running, title = windows_title(module, args.pid)
                seen = title
                if running and title == args.title:
                    print(f"{windows_handle(module, args.pid)} {title}")
                    return 0
                if not running:
                    print(f"pid {args.pid} has exited; no window titled {args.title!r}")
                    return 1
            else:
                found = module.windows_of(args.pid)
                seen = found
                for owner, title, layer in found:
                    if owner == args.title and title in (None, "", args.title):
                        print(f"pid{args.pid}-layer{layer} {owner}")
                        return 0
                if not alive(args.pid):
                    print(f"pid {args.pid} has exited; no window owned by {args.title!r}")
                    return 1
            if time.monotonic() >= end:
                print(f"no window {args.title!r} of pid {args.pid} within {args.deadline} s; saw {seen!r}")
                return 1
            time.sleep(1)

    if platform == "windows":
        code, closed, err = module.powershell(f"(Get-Process -Id {args.pid} -ErrorAction Stop).CloseMainWindow()")
        print(f"CloseMainWindow() on pid {args.pid} -> {closed!r} (PowerShell exit {code}){' ' + err if err else ''}")
        return 0 if code == 0 and closed.strip() == "True" else 1
    asked = module.terminate(args.pid)
    print(f"NSRunningApplication terminate on pid {args.pid}: {asked}")
    return 0 if asked == "terminate -> True" else 1


if __name__ == "__main__":
    sys.exit(main())
