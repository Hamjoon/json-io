package com.cedarsoftware.io.writers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ZoneIdWriter_extractString_Test {

    /**
     * Instance under test.
     */
    private ZoneIdWriter writer;

    @BeforeEach
    void setupBeforeEach() {
        // The writer has no external dependencies, so a simple new instance suffices.
        writer = new ZoneIdWriter();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        writer = null;
    }

    /**
     * Supplies a range of valid ZoneId / ZoneOffset objects and their expected IDs.
     */
    private static Stream<Arguments> validZoneIdProvider() {
        return Stream.of(// UTC
        Arguments.of(java.time.ZoneId.of("UTC"), "UTC"), // Region based
        Arguments.of(java.time.ZoneId.of("America/New_York"), "America/New_York"), Arguments.of(java.time.ZoneId.of("Europe/Paris"), "Europe/Paris"), // Short ID
        Arguments.of(java.time.ZoneId.of("GMT"), "GMT"), // Fixed offsets
        Arguments.of(java.time.ZoneId.of("+02:00"), "+02:00"), Arguments.of(java.time.ZoneId.of("+14:00"), "+14:00"), Arguments.of(java.time.ZoneId.of("-12:00"), "-12:00"), // ZoneOffset is a subclass of ZoneId
        Arguments.of(java.time.ZoneOffset.ofHoursMinutes(5, 30), "+05:30"));
    }

    @Test
    void extractString_returnsZoneIdId() {
        // GIVEN
        java.time.ZoneId zoneId = java.time.ZoneId.of("America/New_York");
        // WHEN
        String result = writer.extractString(zoneId);
        // THEN
        assertEquals("America/New_York", result, "extractString should return the ZoneId's identifier string");
    }

    @Test
    void extractString_nullArgument_throwsNullPointerException() {
        // GIVEN
        Object nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> writer.extractString(nullObject), "extractString should throw NPE when given a null argument");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for valid ZoneId / ZoneOffset instances
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] zone={0} → expected=\"{1}\"")
    @MethodSource("validZoneIdProvider")
    void extractString_validZoneId(Object input, String expected) {
        // WHEN
        String result = writer.extractString(input);
        // THEN
        assertEquals(expected, result, () -> "extractString should return the identifier \"" + expected + "\"");
    }

    /* -------------------------------------------------------------
     *  Invalid type test
     * ------------------------------------------------------------- */
    @Test
    void extractString_invalidType_throwsClassCastException() {
        // GIVEN
        Object notAZoneId = "just a string";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> writer.extractString(notAZoneId), "extractString should throw ClassCastException for non‑ZoneId arguments");
    }

    /* -------------------------------------------------------------
     *  Propagation of runtime exception from overridden getId()
     * ------------------------------------------------------------- */
    @Test
    void extractString_getIdRuntimeException_propagates() {
        // GIVEN: a mock ZoneId whose getId() throws IllegalStateException
        java.time.ZoneId faultyZoneId = Mockito.mock(java.time.ZoneId.class);
        Mockito.when(faultyZoneId.getId()).thenThrow(new IllegalStateException("forced exception"));
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> writer.extractString(faultyZoneId), "extractString should propagate exceptions thrown by ZoneId#getId()");
    }
}
