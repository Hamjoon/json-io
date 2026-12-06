package com.cedarsoftware.io.writers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneId;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneOffset;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ZoneIdWriter_extractString_Test {

    private ZoneIdWriter writer;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh writer for each test.
        writer = new ZoneIdWriter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – not strictly required but keeps the pattern clear.
        writer = null;
    }

    /**
     * Supplies all successful test inputs together with their expected string IDs.
     */
    private static Stream<Arguments> validZoneIdProvider() {
        return Stream.of(// Normal cases
        Arguments.of(ZoneId.of("UTC"), "UTC"), Arguments.of(ZoneId.of("America/New_York"), "America/New_York"), Arguments.of(ZoneOffset.ofHours(5), "+05:00"), // Extreme ZoneOffsets
        Arguments.of(ZoneOffset.ofHoursMinutes(18, 0), "+18:00"), Arguments.of(ZoneOffset.ofHoursMinutes(-18, 0), "-18:00"), Arguments.of(ZoneOffset.ofHoursMinutes(0, 30), "+00:30"), Arguments.of(ZoneOffset.ofHoursMinutes(0, -45), "-00:45"), // Unusual ZoneId strings
        Arguments.of(ZoneId.of("GMT+2"), "GMT+02:00"), Arguments.of(ZoneId.of("GMT-5"), "GMT-05:00"), Arguments.of(ZoneId.of("Etc/GMT+5"), "Etc/GMT+5"), Arguments.of(ZoneId.of("UTC+0"), "UTC+0"));
    }

    /**
     * Supplies arguments that should cause either {@link NullPointerException}
     * or {@link ClassCastException}.
     */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Null input
        Arguments.of(null, NullPointerException.class), // Incompatible types
        Arguments.of("UTC", ClassCastException.class), Arguments.of(new Object(), ClassCastException.class));
    }

    @Test
    void extractString_returnsZoneIdId_forValidZoneId() {
        // given
        ZoneId zone = ZoneId.of("America/New_York");
        // when
        String result = writer.extractString(zone);
        // then
        assertEquals("America/New_York", result, "extractString should return the ZoneId's ID string");
    }

    @Test
    void extractString_throwsNullPointerException_whenArgumentIsNull() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> writer.extractString(nullObj), "extractString should throw NullPointerException for null argument");
    }

    @Test
    void extractString_throwsClassCastException_whenArgumentIsNotZoneId() {
        // given
        Object notAZoneId = "I am not a ZoneId";
        // when / then
        assertThrows(ClassCastException.class, () -> writer.extractString(notAZoneId), "extractString should throw ClassCastException for incompatible argument types");
    }

    /**
     * Verifies that {@code extractString} returns the exact ID string for a variety
     * of valid {@link ZoneId} and {@link ZoneOffset} instances, including edge‑case
     * offsets and unconventional zone identifiers.
     */
    @ParameterizedTest(name = "[{index}] extractString({0}) → \"{1}\"")
    @MethodSource("validZoneIdProvider")
    void extractString_returnsExpectedId(Object input, String expectedId) {
        // when
        String result = writer.extractString(input);
        // then
        assertEquals(expectedId, result, () -> "Expected ID \"" + expectedId + "\" but got \"" + result + "\"");
    }

    /**
     * Ensures that the method throws the correct exception type for invalid inputs.
     */
    @ParameterizedTest(name = "[{index}] extractString({0}) throws {1}")
    @MethodSource("invalidInputProvider")
    void extractString_throwsExpectedException(Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> writer.extractString(input), () -> "Expected " + expectedException.getSimpleName() + " for input: " + input);
    }
}
