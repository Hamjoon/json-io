package com.cedarsoftware.io.writers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneOffset;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.util.stream.Stream;

class ZoneOffsetWriter_extractString_Test {

    private ZoneOffsetWriter writer;

    @BeforeEach
    void setupBeforeEach() {
        writer = new ZoneOffsetWriter();
    }

    @AfterEach
    void teardownAfterEach() {
        writer = null;
    }

    private static Stream<Arguments> validZoneOffsets() {
        return Stream.of(// UTC (zero offset) – should be normalized to "Z"
        Arguments.of(ZoneOffset.UTC, "Z"), // Positive hour offset
        Arguments.of(ZoneOffset.ofHours(5), "+05:00"), // Negative hour‑minute offset
        Arguments.of(ZoneOffset.ofHoursMinutes(-2, -30), "-02:30"), // Zero offset created via of("+00:00") – also normalized to "Z"
        Arguments.of(ZoneOffset.of("+00:00"), "Z"));
    }

    private static Stream<Arguments> boundaryZoneOffsets() {
        return Stream.of(Arguments.of(ZoneOffset.ofHours(18), "+18:00"), Arguments.of(ZoneOffset.ofHours(-18), "-18:00"));
    }

    private static Stream<Arguments> minuteOnlyOffsets() {
        return Stream.of(Arguments.of(ZoneOffset.ofHoursMinutesSeconds(0, 30, 0), "+00:30"), Arguments.of(ZoneOffset.ofHoursMinutes(5, 45), "+05:45"), Arguments.of(ZoneOffset.ofHoursMinutes(-3, -15), "-03:15"));
    }

    private static Stream<Arguments> secondOffsets() {
        return Stream.of(Arguments.of(ZoneOffset.ofHoursMinutesSeconds(5, 0, 30), "+05:00:30"), Arguments.of(ZoneOffset.ofHoursMinutesSeconds(-2, -30, -45), "-02:30:45"));
    }

    private static Stream<Arguments> alternativeZeroOffsets() {
        return Stream.of(Arguments.of(ZoneOffset.of("+00:00"), "Z"), Arguments.of(ZoneOffset.ofHoursMinutesSeconds(0, 0, 0), "Z"));
    }

    private static Stream<Arguments> invalidInputs() {
        return Stream.of(Arguments.of(null, NullPointerException.class), Arguments.of(Integer.valueOf(5), ClassCastException.class));
    }

    @Test
    void extractString_returnsId_forPositiveOffset() {
        // given
        // "+05:30"
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(5, 30, 0);
        // when
        String result = writer.extractString(offset);
        // then
        assertEquals("+05:30", result);
    }

    @Test
    void extractString_returnsId_forZeroOffset() {
        // given
        // "Z"
        ZoneOffset offset = ZoneOffset.UTC;
        // when
        String result = writer.extractString(offset);
        // then
        assertEquals("Z", result);
    }

    @Test
    void extractString_returnsId_forNegativeOffset() {
        // given
        // "-04:15"
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(-4, -15, 0);
        // when
        String result = writer.extractString(offset);
        // then
        assertEquals("-04:15", result);
    }

    @Test
    void extractString_throwsClassCastException_whenObjectIsNotZoneOffset() {
        // given
        Object notAnOffset = "not a ZoneOffset";
        // when / then
        assertThrows(ClassCastException.class, () -> writer.extractString(notAnOffset));
    }

    @Test
    void extractString_throwsNullPointerException_whenObjectIsNull() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> writer.extractString(nullObj));
    }

    /* -------------------------------------------------------------
     *  Valid ZoneOffset inputs (including zero, positive and negative)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → \"{1}\"")
    @MethodSource("validZoneOffsets")
    void extractString_returnsId_forValidOffsets(ZoneOffset offset, String expectedId) {
        // when
        String result = writer.extractString(offset);
        // then
        assertEquals(expectedId, result);
    }

    /* -------------------------------------------------------------
     *  Boundary ZoneOffset values (+/-18 hours)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → \"{1}\"")
    @MethodSource("boundaryZoneOffsets")
    void extractString_returnsId_forBoundaryOffsets(ZoneOffset offset, String expectedId) {
        String result = writer.extractString(offset);
        assertEquals(expectedId, result);
    }

    /* -------------------------------------------------------------
     *  Offsets that contain minutes only (no seconds)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → \"{1}\"")
    @MethodSource("minuteOnlyOffsets")
    void extractString_returnsId_forMinuteOnlyOffsets(ZoneOffset offset, String expectedId) {
        String result = writer.extractString(offset);
        assertEquals(expectedId, result);
    }

    /* -------------------------------------------------------------
     *  Offsets that contain seconds
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → \"{1}\"")
    @MethodSource("secondOffsets")
    void extractString_returnsId_forOffsetsWithSeconds(ZoneOffset offset, String expectedId) {
        String result = writer.extractString(offset);
        assertEquals(expectedId, result);
    }

    /* -------------------------------------------------------------
     *  Alternative creation forms for zero offset
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → \"{1}\"")
    @MethodSource("alternativeZeroOffsets")
    void extractString_returnsId_forAlternativeZeroOffsets(ZoneOffset offset, String expectedId) {
        String result = writer.extractString(offset);
        assertEquals(expectedId, result);
    }

    /* -------------------------------------------------------------
     *  Invalid inputs – null and non‑ZoneOffset objects
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] input={0} expects {1}")
    @MethodSource("invalidInputs")
    void extractString_throwsExpectedException_forInvalidInputs(Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> writer.extractString(input));
    }

    /* -------------------------------------------------------------
     *  Creation of an illegal ZoneOffset should fail before extraction
     * ------------------------------------------------------------- */
    @Test
    void creatingZoneOffsetBeyondAllowedRange_throwsDateTimeException() {
        // The constructor of ZoneOffset validates the range (+/-18 hours).
        assertThrows(DateTimeException.class, () -> ZoneOffset.ofHoursMinutesSeconds(25, 0, 0));
    }
}
