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

package org.cometgui.provenance.json;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.DecimalStyle;
import java.util.Locale;
import java.util.Optional;
import java.util.TimeZone;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Every expected string in this file is hand-typed.
 *
 * <p>None of them was produced by running {@link CanonicalTimestamp} and copying its answer. The
 * instants are written as ISO text and the expected renderings are written as ISO text, and the two
 * were derived independently from what the format is specified to be: UTC, {@code
 * uuuu-MM-ddTHH:mm:ss.SSSZ}, truncated to milliseconds.
 */
class CanonicalTimestampTest {

    /** A locale whose numbering system is Thai digits, which are not ASCII. */
    private static final Locale THAI_DIGITS = Locale.forLanguageTag("th-TH-u-nu-thai");

    /** A locale whose numbering system is Arabic-Indic digits, which are not ASCII. */
    private static final Locale ARABIC_DIGITS = Locale.forLanguageTag("ar-EG-u-nu-arab");

    /** Turkish, whose dotless lower-case i breaks careless case folding. */
    private static final Locale TURKISH = Locale.of("tr", "TR");

    /**
     * A {@code null} of whatever type the call site needs, by a route no analyser folds away.
     *
     * <p>The same idiom, and the same reason, as {@code SecretRedactorTest.deliberateNull}:
     * SpotBugs at effort Max reports a null <em>literal</em> handed to a parameter that is
     * dereferenced on every path as {@code NP_NULL_PARAM_DEREF_ALL_TARGETS_DANGEROUS}, which is the
     * test's own purpose reported as a defect. The argument that arrives is exactly as null as
     * before.
     *
     * @param <T> the type the call site needs
     * @return {@code null}
     */
    private static <T> T deliberateNull() {
        return Optional.<T>empty().orElse(null);
    }

    @Nested
    @DisplayName("The shape")
    class Shape {

        @Test
        @DisplayName("is three fractional digits even when the instant has no nanoseconds")
        void isThreeDigitsForAWholeSecond() {
            assertEquals(
                    "2026-08-31T09:48:00.000Z",
                    CanonicalTimestamp.utcMillis(Instant.parse("2026-08-31T09:48:00Z")));
        }

        @Test
        @DisplayName("is the same shape for a whole second and for a fractional one")
        void isTheSameShapeWhateverTheClockDid() {
            String whole = CanonicalTimestamp.utcMillis(Instant.parse("2026-08-31T09:48:00Z"));
            String fractional =
                    CanonicalTimestamp.utcMillis(Instant.parse("2026-08-31T09:48:00.250Z"));

            // The property the class exists for, asserted as a property and not only as two
            // literals: a reader must not have to accept two grammars because a clock ticked.
            assertAll(
                    () -> assertEquals(24, whole.length()),
                    () -> assertEquals(24, fractional.length()),
                    () -> assertEquals('.', whole.charAt(19)),
                    () -> assertEquals('.', fractional.charAt(19)),
                    () -> assertEquals('Z', whole.charAt(23)),
                    () -> assertEquals('Z', fractional.charAt(23)));
        }

        @Test
        @DisplayName("truncates towards the past rather than rounding")
        void truncatesRatherThanRounds() {
            // .250999999 is nine tenths of a millisecond past .250.  Rounding would give .251 and
            // would record a moment that never happened; truncation is what the class documents.
            assertAll(
                    () ->
                            assertEquals(
                                    "2026-08-31T09:14:00.250Z",
                                    CanonicalTimestamp.utcMillis(
                                            Instant.parse("2026-08-31T09:14:00.250999999Z"))),
                    () ->
                            assertEquals(
                                    "2026-08-31T09:14:00.999Z",
                                    CanonicalTimestamp.utcMillis(
                                            Instant.parse("2026-08-31T09:14:00.999999999Z"))),
                    () ->
                            assertEquals(
                                    "2026-08-31T09:14:00.000Z",
                                    CanonicalTimestamp.utcMillis(
                                            Instant.parse("2026-08-31T09:14:00.000999999Z"))));
        }

        @Test
        @DisplayName("renders the epoch and the second before it")
        void rendersTheEpochAndTheSecondBeforeIt() {
            assertAll(
                    () ->
                            assertEquals(
                                    "1970-01-01T00:00:00.000Z",
                                    CanonicalTimestamp.utcMillis(Instant.EPOCH)),
                    () ->
                            assertEquals(
                                    "1969-12-31T23:59:59.000Z",
                                    CanonicalTimestamp.utcMillis(Instant.ofEpochSecond(-1L))),
                    () ->
                            assertEquals(
                                    "1969-12-31T23:59:59.500Z",
                                    CanonicalTimestamp.utcMillis(
                                            Instant.ofEpochSecond(-1L, 500_000_000L))));
        }

        @Test
        @DisplayName("names its own pattern, so the schema documentation quotes one string")
        void namesItsOwnPattern() {
            assertEquals("uuuu-MM-dd'T'HH:mm:ss.SSS'Z'", CanonicalTimestamp.PATTERN);
        }
    }

    @Nested
    @DisplayName("The elapsed milliseconds")
    class ElapsedMillis {

        @Test
        @DisplayName("are counted from the truncated instants, not from the raw nanoseconds")
        void areCountedFromTheTruncatedInstants() {
            // 09:14:00.250999999 to 09:48:00.000 is 2 039 749.000001 ms raw, which truncates to
            // 2 039 749.  From the two values a DOCUMENT shows -- .250 and .000 -- it is
            // 33 min 59.750 s, counted by hand as 2 039 750 ms.  A reader can only check the
            // second, so the second is the answer this method must give, and the one-millisecond
            // gap is what makes this assertion able to tell the two derivations apart.
            assertEquals(
                    2039750L,
                    CanonicalTimestamp.millisBetween(
                            Instant.parse("2026-08-31T09:14:00.250999999Z"),
                            Instant.parse("2026-08-31T09:48:00Z")));
        }

        @Test
        @DisplayName("agree with the two rendered timestamps for every fixture in this file")
        void agreeWithTheRenderedTimestamps() {
            // 09:15:00.000 to 09:47:30.500 is 32 min 30.5 s; 09:47:31.000 to 09:49:02.125 is
            // 1 min 31.125 s.  Both counted by hand from the minutes and seconds, not computed.
            assertAll(
                    () ->
                            assertEquals(
                                    1950500L,
                                    CanonicalTimestamp.millisBetween(
                                            Instant.parse("2026-08-31T09:15:00Z"),
                                            Instant.parse("2026-08-31T09:47:30.500Z"))),
                    () ->
                            assertEquals(
                                    91125L,
                                    CanonicalTimestamp.millisBetween(
                                            Instant.parse("2026-08-31T09:47:31Z"),
                                            Instant.parse("2026-08-31T09:49:02.125Z"))),
                    () ->
                            assertEquals(
                                    0L,
                                    CanonicalTimestamp.millisBetween(
                                            Instant.parse("2026-08-31T09:47:31Z"),
                                            Instant.parse("2026-08-31T09:47:31.000999Z"))),
                    () ->
                            assertEquals(
                                    1L,
                                    CanonicalTimestamp.millisBetween(
                                            Instant.parse("2026-08-31T09:47:31Z"),
                                            Instant.parse("2026-08-31T09:47:31.001Z"))));
        }

        @Test
        @DisplayName("survive a Thai-digit default locale and a foreign default zone unchanged")
        void surviveAHostileEnvironment() {
            Locale originalDefault = Locale.getDefault();
            Locale originalFormat = Locale.getDefault(Locale.Category.FORMAT);
            TimeZone originalZone = TimeZone.getDefault();
            try {
                Locale.setDefault(THAI_DIGITS);
                TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Kiritimati"));

                assertEquals(
                        2039750L,
                        CanonicalTimestamp.millisBetween(
                                Instant.parse("2026-08-31T09:14:00.250999999Z"),
                                Instant.parse("2026-08-31T09:48:00Z")));
            } finally {
                Locale.setDefault(originalDefault);
                Locale.setDefault(Locale.Category.FORMAT, originalFormat);
                TimeZone.setDefault(originalZone);
            }
        }

        @Test
        @DisplayName("are negative when the end precedes the start, rather than silently clamped")
        void areNegativeWhenTheEndPrecedesTheStart() {
            // The record types refuse an end before a start; a serialiser is the wrong place to
            // re-litigate that, and a clamp to zero would hide a model defect behind a plausible
            // number.  Two seconds backwards, counted by hand.
            assertEquals(
                    -2000L,
                    CanonicalTimestamp.millisBetween(
                            Instant.parse("2026-08-31T09:48:02Z"),
                            Instant.parse("2026-08-31T09:48:00Z")));
        }

        @Test
        @DisplayName("reject a null start or end, naming the parameter")
        void rejectNullArguments() {
            Instant nullInstant = deliberateNull();
            Instant present = Instant.parse("2026-08-31T09:48:00Z");

            assertAll(
                    () ->
                            assertEquals(
                                    "start",
                                    assertThrows(
                                                    NullPointerException.class,
                                                    () ->
                                                            CanonicalTimestamp.millisBetween(
                                                                    nullInstant, present))
                                            .getMessage()),
                    () ->
                            assertEquals(
                                    "end",
                                    assertThrows(
                                                    NullPointerException.class,
                                                    () ->
                                                            CanonicalTimestamp.millisBetween(
                                                                    present, nullInstant))
                                            .getMessage()));
        }
    }

    @Nested
    @DisplayName("The zone")
    class Zone {

        @Test
        @DisplayName("is UTC even when the JVM default zone is fourteen hours away")
        void isUtcWhateverTheDefaultZoneIs() {
            TimeZone originalZone = TimeZone.getDefault();
            try {
                // Pacific/Kiritimati is UTC+14: an instant at 09:14 UTC is 23:14 the same day
                // there, so a writer that used the default zone would render a different hour and
                // no Z at all.
                TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Kiritimati"));

                assertEquals(
                        "2026-08-31T09:14:00.250Z",
                        CanonicalTimestamp.utcMillis(Instant.parse("2026-08-31T09:14:00.250Z")));
            } finally {
                TimeZone.setDefault(originalZone);
            }
        }

        @Test
        @DisplayName("is pinned into the shared formatter, not read from the JVM when it loads")
        void isPinnedIntoTheSharedFormatter() throws ReflectiveOperationException {
            // THE TWO TESTS AROUND THIS ONE CANNOT SEE ONE PARTICULAR DEFECT, AND THAT IS WHY THIS
            // EXISTS.  The formatter is a static final field, so a version that read
            // ZoneId.systemDefault() in the static INITIALISER is fixed before any test can call
            // TimeZone.setDefault -- and on a host whose default zone is already UTC, which is
            // every host with no TZ in its environment, it renders exactly the right string.  It
            // was injected to check: all 79 tests passed.  Reading the field is the only way to
            // tell "pinned to UTC" from "happened to load on a UTC machine", so the field is read.
            Field field = CanonicalTimestamp.class.getDeclaredField("UTC_MILLIS");
            field.setAccessible(true);
            DateTimeFormatter formatter = (DateTimeFormatter) field.get(null);

            assertAll(
                    // ZoneOffset.UTC, not ZoneId.of("UTC"): TimeZone.getDefault().toZoneId()
                    // returns the latter on a UTC host, and the two are not equal.
                    () -> assertEquals(ZoneOffset.UTC, formatter.getZone()),
                    () -> assertEquals(Locale.ROOT, formatter.getLocale()),
                    () -> assertEquals(DecimalStyle.STANDARD, formatter.getDecimalStyle()));
        }

        @Test
        @DisplayName("is UTC even when the default zone is behind and would change the date")
        void isUtcEvenWhenTheDefaultZoneWouldChangeTheDate() {
            TimeZone originalZone = TimeZone.getDefault();
            try {
                // Pacific/Midway is UTC-11: 09:14 UTC is 22:14 on the PREVIOUS day there.
                TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Midway"));

                assertEquals(
                        "2026-08-31T09:14:00.250Z",
                        CanonicalTimestamp.utcMillis(Instant.parse("2026-08-31T09:14:00.250Z")));
            } finally {
                TimeZone.setDefault(originalZone);
            }
        }
    }

    @Nested
    @DisplayName("The digits")
    class Digits {

        @Test
        @DisplayName("stay ASCII under a Thai-digit, an Arabic-digit and a Turkish default locale")
        void stayAsciiUnderHostileDefaultLocales() {
            Locale originalDefault = Locale.getDefault();
            Locale originalFormat = Locale.getDefault(Locale.Category.FORMAT);
            try {
                Instant moment = Instant.parse("2026-08-31T09:14:00.250Z");

                Locale.setDefault(THAI_DIGITS);
                String thai = CanonicalTimestamp.utcMillis(moment);
                Locale.setDefault(ARABIC_DIGITS);
                String arabic = CanonicalTimestamp.utcMillis(moment);
                Locale.setDefault(TURKISH);
                String turkish = CanonicalTimestamp.utcMillis(moment);

                assertAll(
                        () -> assertEquals("2026-08-31T09:14:00.250Z", thai),
                        () -> assertEquals("2026-08-31T09:14:00.250Z", arabic),
                        () -> assertEquals("2026-08-31T09:14:00.250Z", turkish));
            } finally {
                Locale.setDefault(originalDefault);
                Locale.setDefault(Locale.Category.FORMAT, originalFormat);
            }
        }

        @Test
        @DisplayName("would not be ASCII if the locale reached the formatter, which is the point")
        void aLocaleAwareFormatterWouldNotBeAscii() {
            Locale originalDefault = Locale.getDefault();
            Locale originalFormat = Locale.getDefault(Locale.Category.FORMAT);
            try {
                Locale.setDefault(THAI_DIGITS);

                // The control that stops the test above from passing vacuously.  If Thai digits
                // were not reachable from a default-locale formatter on this JVM, the assertions
                // above would prove nothing at all.  java.text.NumberFormat is the locale-aware
                // path this project keeps out of the number path, and it does produce them.
                String localeAware = java.text.NumberFormat.getIntegerInstance().format(202L);

                // U+0E52 U+0E50 U+0E52, the Thai digits two, zero, two.  Three digits rather than
                // four so that no grouping separator joins them.
                assertEquals("๒๐๒", localeAware);
            } finally {
                Locale.setDefault(originalDefault);
                Locale.setDefault(Locale.Category.FORMAT, originalFormat);
            }
        }
    }

    @Nested
    @DisplayName("Reading back")
    class ReadingBack {

        @Test
        @DisplayName("reads the canonical form to the instant it names")
        void readsTheCanonicalForm() {
            assertAll(
                    () ->
                            assertEquals(
                                    Instant.parse("2026-08-31T09:14:00.250Z"),
                                    CanonicalTimestamp.parse("2026-08-31T09:14:00.250Z")),
                    () ->
                            assertEquals(
                                    Instant.EPOCH,
                                    CanonicalTimestamp.parse("1970-01-01T00:00:00.000Z")),
                    () ->
                            assertEquals(
                                    Instant.parse("2024-02-29T23:59:59.999Z"),
                                    CanonicalTimestamp.parse("2024-02-29T23:59:59.999Z")));
        }

        @Test
        @DisplayName("refuses every other shape, and a date that does not exist")
        void refusesOtherShapes() {
            for (String text :
                    new String[] {
                        "2026-08-31T09:14:00Z",
                        "2026-08-31T09:14:00.25Z",
                        "2026-08-31T09:14:00.2500Z",
                        "2026-08-31T09:14:00.250",
                        "2026-08-31T09:14:00.250+00:00",
                        "2026-08-31 09:14:00.250Z",
                        "2026-02-30T00:00:00.000Z",
                        "2026-02-29T00:00:00.000Z",
                        "2026-08-31T24:00:00.000Z",
                        "\u0e52\u0e50\u0e52\u0e56-08-31T09:14:00.250Z",
                        ""
                    }) {
                assertThrows(
                        DateTimeParseException.class,
                        () -> CanonicalTimestamp.parse(text),
                        () -> "accepted \"" + text + "\"");
            }
        }

        @Test
        @DisplayName("is the inverse of utcMillis at millisecond precision, under any locale")
        void invertsUtcMillis() {
            Locale before = Locale.getDefault();
            try {
                Locale.setDefault(THAI_DIGITS);
                Instant instant = Instant.parse("2026-08-31T09:14:00.250999999Z");
                assertEquals(
                        Instant.parse("2026-08-31T09:14:00.250Z"),
                        CanonicalTimestamp.parse(CanonicalTimestamp.utcMillis(instant)));
            } finally {
                Locale.setDefault(before);
            }
        }

        @Test
        @DisplayName("rejects null text, naming the parameter")
        void rejectsNull() {
            assertEquals(
                    "text",
                    assertThrows(
                                    NullPointerException.class,
                                    () -> CanonicalTimestamp.parse(deliberateNull()))
                            .getMessage());
        }
    }

    @Nested
    @DisplayName("The class itself")
    class TheClassItself {

        @Test
        @DisplayName("rejects a null instant, naming the parameter")
        void rejectsANullInstant() {
            NullPointerException thrown =
                    assertThrows(
                            NullPointerException.class,
                            () -> CanonicalTimestamp.utcMillis(deliberateNull()));

            assertEquals("instant", thrown.getMessage());
        }

        @Test
        @DisplayName("cannot be instantiated, even reflectively")
        void cannotBeInstantiated() throws NoSuchMethodException {
            Constructor<CanonicalTimestamp> constructor =
                    CanonicalTimestamp.class.getDeclaredConstructor();
            constructor.setAccessible(true);

            InvocationTargetException thrown =
                    assertThrows(InvocationTargetException.class, constructor::newInstance);

            assertAll(
                    () -> assertInstanceOf(AssertionError.class, thrown.getCause()),
                    () ->
                            assertEquals(
                                    "CanonicalTimestamp is a utility class and is never"
                                            + " instantiated",
                                    thrown.getCause().getMessage()));
        }
    }
}
