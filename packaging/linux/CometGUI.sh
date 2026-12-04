#!/bin/sh
#
# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# bin/CometGUI -- how the packaged CometGUI starts on Linux (PHASE-16 unit 8).
#
# scripts/package/build-app-image.sh installs this file as CometGUI/bin/CometGUI
# and moves jpackage's own native launcher to CometGUI/lib/CometGUI, where it
# still finds its configuration (lib/app/CometGUI.cfg: the native launcher
# takes the image's root as the directory two levels above itself and the
# configuration's name from its own).  A user, a desktop file and the test
# harnesses start bin/CometGUI; this script starts lib/CometGUI.
#
# WHY IT EXISTS.  The JVM takes sun.jnu.encoding -- the encoding it turns every
# file name into bytes with -- from the C library's locale, which the
# environment selects (LC_ALL, then LC_CTYPE, then LANG), before any Java
# option is applied.  With no UTF-8 locale it is ANSI_X3.4-1968, and Path.of
# throws InvalidPathException on any name with a non-ASCII character, before a
# line of CometGUI runs.  -Dsun.jnu.encoding=UTF-8 is accepted and changes
# nothing (STATUS.rst, "Risks currently live", item 1), and jpackage's
# launcher cannot set an environment variable.  So it is done here, before the
# JVM starts.
#
# WHAT IT DOES, in order:
#   1. If the environment's own locale, as the C library resolves it, is
#      UTF-8, nothing is changed: the user's locale, language and formats are
#      theirs.  "Resolves" is what the JVM does: setlocale(LC_ALL, "") for
#      every category at once, which fails as a whole -- leaving "C", ASCII --
#      when any one category names a locale this machine does not have.  The
#      locale program does not fail that way: it falls back category by
#      category, prints "Cannot set LC_ALL to default locale" on standard
#      error, and may still print UTF-8 (measured: LANG=fr_FR.UTF-8 with
#      LC_CTYPE=C.UTF-8 on a machine without fr_FR gives "UTF-8" and the
#      warning from "locale charmap", and ANSI_X3.4-1968 in the JVM).  So a
#      locale counts as UTF-8 here only when "locale charmap" prints UTF-8 and
#      nothing else, on either stream.
#   2. Otherwise, if LC_ALL is not set, LC_CTYPE alone is set to the first of
#      C.UTF-8 and en_US.UTF-8 under which the locale resolves to UTF-8.  The
#      encoding comes from LC_CTYPE alone, so LANG and LC_MESSAGES -- the
#      user's language -- are kept.  (When LANG names a locale this machine
#      does not have, the C library falls back to "C" for every category and
#      this step cannot work; step 3 then does.)
#   3. Otherwise LC_ALL is set to the first of them that resolves to UTF-8:
#      LC_ALL overrides every category, so a non-UTF-8 LC_ALL leaves no other
#      way.
#   4. If none resolves to UTF-8, CometGUI starts anyway and says once, on
#      standard error, that files and folders with non-ASCII names cannot be
#      opened and what to do about it.
#   Without a locale program (no glibc's "locale" on PATH) the decision is
#   made from the variables alone: a value naming UTF-8 is kept, anything else
#   gets LC_ALL=C.UTF-8.
# Then it replaces itself with lib/CometGUI (exec): one process, whose
# arguments are passed on byte for byte.
#
# scripts/package/check-launcher-locale.sh tests every step above against
# this file as installed; scripts/package/smoke-installed.sh (S12-S14) starts
# the installed launcher with no locale, LANG=C and LC_ALL=POSIX and requires
# CometGUI to have put its data under a non-ASCII XDG_DATA_HOME.
#
# POSIX sh only: it runs before anything CometGUI ships is available.

self=$(readlink -f -- "$0" 2>/dev/null) || self=
[ -n "$self" ] || self=$0
native="${self%/*}/../lib/CometGUI"
if [ ! -x "$native" ]; then
    echo "CometGUI: cannot start: the launcher $native is missing or not executable; reinstall CometGUI." >&2
    exit 127
fi

# utf8 TEXT -- whether TEXT, everything "locale charmap" printed on both
# streams, is a UTF-8 codeset and nothing else.
utf8() {
    case "$1" in
        UTF-8 | utf-8 | UTF8 | utf8) return 0 ;;
        *) return 1 ;;
    esac
}

if command -v locale > /dev/null 2>&1; then
    if ! utf8 "$(locale charmap 2>&1)"; then
        repaired=
        if [ -z "${LC_ALL-}" ]; then
            for candidate in C.UTF-8 en_US.UTF-8; do
                if utf8 "$(LC_CTYPE=$candidate locale charmap 2>&1)"; then
                    LC_CTYPE=$candidate
                    export LC_CTYPE
                    repaired=1
                    break
                fi
            done
        fi
        if [ -z "$repaired" ]; then
            for candidate in C.UTF-8 en_US.UTF-8; do
                if utf8 "$(LC_ALL=$candidate locale charmap 2>&1)"; then
                    LC_ALL=$candidate
                    export LC_ALL
                    repaired=1
                    break
                fi
            done
        fi
        if [ -z "$repaired" ]; then
            echo "CometGUI: warning: this computer offers no UTF-8 locale (tried C.UTF-8 and en_US.UTF-8)," \
                "so files and folders whose names have non-ASCII characters (such as" \
                "an accented letter) cannot be opened. Install or generate a UTF-8 locale," \
                "for example C.UTF-8, and start CometGUI again." >&2
        fi
    fi
else
    selected="${LC_ALL:-${LC_CTYPE:-${LANG:-}}}"
    case "$selected" in
        *.[Uu][Tt][Ff]-8 | *.[Uu][Tt][Ff]8 | *.[Uu][Tt][Ff]-8@* | *.[Uu][Tt][Ff]8@*) ;;
        *)
            LC_ALL=C.UTF-8
            export LC_ALL
            ;;
    esac
fi

exec "$native" "$@"
