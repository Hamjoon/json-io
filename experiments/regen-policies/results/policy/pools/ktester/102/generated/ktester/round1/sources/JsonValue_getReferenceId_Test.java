package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class JsonValue_getReferenceId_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete implementation JsonValue_getReferenceId_Test{@link JsonValue}.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonValue = null;
    }

    /**
     * Supplies a stream of {@link Arguments} where each argument consists of:
     * <ul>
     *   <li>value to set via {@code setReferenceId}</li>
     *   <li>expected value returned by {@code getReferenceId}</li>
     *   <li>human‑readable description for the test report</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> referenceIdProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(0L, 0L, "zero is handled like any other number"), org.junit.jupiter.params.provider.Arguments.of(12345L, 12345L, "positive value"), org.junit.jupiter.params.provider.Arguments.of(-999L, -999L, "negative value, no validation on sign"), org.junit.jupiter.params.provider.Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "upper boundary (Long.MAX_VALUE)"), org.junit.jupiter.params.provider.Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE, "lower boundary (Long.MIN_VALUE)"));
    }

    @Test
    @DisplayName("getReferenceId() returns null when no reference id has been set")
    void returnsNullWhenNotSet() {
        assertNull(jsonValue.getReferenceId(), "Reference id should be null before any call to setReferenceId");
    }

    @Test
    @DisplayName("setReferenceId(Long) stores the value and getReferenceId() returns it")
    void storesAndReturnsReferenceId() {
        Long expected = 42L;
        jsonValue.setReferenceId(expected);
        Long actual = jsonValue.getReferenceId();
        assertNotNull(actual, "Reference id should not be null after being set");
        assertEquals(expected, actual, "getReferenceId should return the value set via setReferenceId");
        // Verify that the same Long instance is returned (reference equality) – optional but useful.
        assertSame(expected, actual, "The same Long instance should be returned");
    }

    @Test
    @DisplayName("setReferenceId(null) resets the reference id to null")
    void resetsReferenceIdToNull() {
        // set a non‑null value first
        jsonValue.setReferenceId(99L);
        assertNotNull(jsonValue.getReferenceId(), "Reference id should be non‑null after setting a value");
        // now reset
        jsonValue.setReferenceId(null);
        assertNull(jsonValue.getReferenceId(), "Reference id should be null after setting it to null");
    }

    @ParameterizedTest(name = "setReferenceId({0}) → getReferenceId() returns {1} ({2})")
    @MethodSource("referenceIdProvider")
    @DisplayName("Various numeric reference ids are stored and retrieved correctly")
    void numericReferenceIds(Long toSet, Long expected, String _description) {
        jsonValue.setReferenceId(toSet);
        Long actual = jsonValue.getReferenceId();
        assertNotNull(actual, "Reference id should not be null after setting a value");
        assertEquals(expected, actual, "Returned reference id does not match the one that was set");
        // For primitive wrapper values, JDK may cache small values; we only assert equality here.
    }

    @Test
    @DisplayName("Overwriting an existing reference id returns the most recent value")
    void overwritingReferenceId() {
        jsonValue.setReferenceId(111L);
        // overwrite
        jsonValue.setReferenceId(222L);
        assertEquals(222L, jsonValue.getReferenceId(), "The second setReferenceId call should overwrite the first one");
    }

    @Test
    @DisplayName("Clearing after a non‑null reference id results in null")
    void clearAfterNonNull() {
        jsonValue.setReferenceId(555L);
        assertNotNull(jsonValue.getReferenceId(), "Reference id should be non‑null after being set");
        jsonValue.setReferenceId(null);
        assertNull(jsonValue.getReferenceId(), "Reference id should be null after being cleared with setReferenceId(null)");
    }

    @Test
    @DisplayName("The same Long instance that is set is returned (reference equality)")
    void sameInstanceReturned() {
        // autoboxed Long instance
        Long ref = 777L;
        jsonValue.setReferenceId(ref);
        Long result = jsonValue.getReferenceId();
        assertSame(ref, result, "getReferenceId should return the exact same Long instance that was passed to setReferenceId");
    }

    @Test
    @DisplayName("Calling getReferenceId() on a null JsonValue reference throws NPE")
    void nullInstanceThrowsNPE() {
        TestJsonValue nullJson = null;
        assertThrows(NullPointerException.class, () -> nullJson.getReferenceId(), "Invoking getReferenceId on a null reference must throw NullPointerException");
    }
}
