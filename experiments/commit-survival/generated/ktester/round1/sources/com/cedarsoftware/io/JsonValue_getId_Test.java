package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class JsonValue_getId_Test {

    private TestJsonValue jsonValue;

    /**
     * Concrete test implementation of {@link JsonValue}.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            // Not relevant for the getId() tests.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helpful when debugging memory‑related issues.
        jsonValue = null;
    }

    @Test
    @DisplayName("Default id should be -1L")
    void defaultId_isMinusOne() {
        // GIVEN – a newly constructed JsonValue (handled by @BeforeEach)
        // WHEN
        long actualId = jsonValue.getId();
        // THEN
        assertEquals(-1L, actualId, "A newly created JsonValue must have id = -1L (the sentinel value).");
    }

    @Test
    @DisplayName("setId changes the value returned by getId")
    void setId_updatesId() {
        // GIVEN
        long expectedId = 42L;
        jsonValue.setId(expectedId);
        // WHEN
        long actualId = jsonValue.getId();
        // THEN
        assertEquals(expectedId, actualId, "After calling setId, getId must return the newly assigned value.");
    }

    @Test
    @DisplayName("Multiple calls to setId overwrite the previous id")
    void setId_multipleAssignments() {
        // GIVEN
        jsonValue.setId(10L);
        assertEquals(10L, jsonValue.getId(), "First assignment should be reflected.");
        // WHEN
        jsonValue.setId(999L);
        long actualId = jsonValue.getId();
        // THEN
        assertEquals(999L, actualId, "Subsequent calls to setId must replace the previous id.");
    }

    @ParameterizedTest(name = "{index} ⇒ setId({0}) → getId() = {1}")
    @CsvSource({ // inputId, expectedId, description (description is ignored by CsvSource)
    "-1, -1, 'Default id after construction'", "0, 0, 'Zero is handled correctly'", "12345, 12345, 'Positive id'", "9223372036854775807, 9223372036854775807, 'Long.MAX_VALUE'", "-42, -42, 'Negative id different from default'", "111, 111, 'First assignment in multi‑set scenario'", "777, 777, 'Last assignment in multi‑set scenario'" })
    @DisplayName("JsonValue.getId() basic behavior – various numeric values")
    void getId_basicBehavior(long inputId, long expectedId) {
        // GIVEN – start from a fresh instance (default id = -1)
        if (inputId != -1) {
            // -1 represents the untouched default case
            jsonValue.setId(inputId);
        }
        // WHEN
        long actual = jsonValue.getId();
        // THEN
        assertEquals(expectedId, actual, () -> "Expected getId() to return " + expectedId + " after setId(" + inputId + ").");
    }

    @Test
    @DisplayName("Multiple setId calls – last value wins (111 then 777)")
    void getId_multipleSetCalls() {
        // GIVEN
        jsonValue.setId(111L);
        jsonValue.setId(777L);
        // WHEN
        long actual = jsonValue.getId();
        // THEN
        assertEquals(777L, actual, "When setId is called multiple times, the last value should be returned.");
    }

    @Test
    @DisplayName("clear() resets id to -1L")
    void clear_resetsId() {
        // GIVEN
        jsonValue.setId(555L);
        assertEquals(555L, jsonValue.getId(), "Pre‑condition: id should be 555 before clear.");
        // WHEN
        // package‑private, accessible because test is in same package
        jsonValue.clear();
        // THEN
        assertEquals(-1L, jsonValue.getId(), "After clear() the id must be reset to the default sentinel value -1L.");
    }

    @Test
    @DisplayName("setId(Long.MIN_VALUE) is stored correctly")
    void setId_longMinValue() {
        // GIVEN
        long min = Long.MIN_VALUE;
        jsonValue.setId(min);
        // WHEN
        long actual = jsonValue.getId();
        // THEN
        assertEquals(min, actual, "The minimum long value must be stored and returned without overflow.");
    }

    @Test
    @DisplayName("setId(Long.MAX_VALUE) is stored correctly")
    void setId_longMaxValue() {
        // GIVEN
        long max = Long.MAX_VALUE;
        jsonValue.setId(max);
        // WHEN
        long actual = jsonValue.getId();
        // THEN
        assertEquals(max, actual, "The maximum long value must be stored and returned without overflow.");
    }

    @Test
    @DisplayName("Zero followed by a non‑zero id")
    void zeroThenNonZero() {
        // GIVEN
        jsonValue.setId(0L);
        assertEquals(0L, jsonValue.getId(), "Zero should be stored correctly.");
        // WHEN
        jsonValue.setId(2021L);
        long actual = jsonValue.getId();
        // THEN
        assertEquals(2021L, actual, "After assigning a non‑zero value, getId() must reflect the new value.");
    }

    @Test
    @DisplayName("Unrelated setters do not modify id")
    void unrelatedSettersDoNotAffectId() {
        // GIVEN
        long expectedId = 7777L;
        jsonValue.setId(expectedId);
        // Apply a bunch of unrelated mutations
        jsonValue.setJavaType(String.class);
        jsonValue.setHintType(Integer.class);
        jsonValue.setTarget(new Object());
        jsonValue.setReferenceId(99L);
        jsonValue.setFinished();
        // WHEN
        long actual = jsonValue.getId();
        // THEN
        assertEquals(expectedId, actual, "Calls to other setters must leave the id unchanged.");
    }

    @Test
    @DisplayName("Repeated identical setId calls keep the same id")
    void repeatedIdenticalSetId() {
        // GIVEN
        long repeat = 3333L;
        jsonValue.setId(repeat);
        jsonValue.setId(repeat);
        jsonValue.setId(repeat);
        // WHEN
        long actual = jsonValue.getId();
        // THEN
        assertEquals(repeat, actual, "Setting the same id multiple times should leave the value unchanged.");
    }
}
