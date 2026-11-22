package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class JsonValue_getLine_Test {

    /**
     * Simple concrete implementation of {@link JsonValue} for testing purposes.
     */
    private static class TestJsonValue extends JsonValue {

        /**
         * Creates an instance with the supplied line number.
         */
        TestJsonValue(int line) {
            this.line = line;
        }

        /**
         * Creates an instance with the default line number (0).
         */
        TestJsonValue() {
            // line defaults to 0
        }

        @Override
        public boolean isArray() {
            return false;
        }

        // The original source declares a package‑private clear() method.
        // Providing a no‑op implementation satisfies the compiler.
        @Override
        void clear() {
            // no‑op
        }
    }

    /**
     * Utility method that creates a {@link TestJsonValue} instance and forces the
     * protected {@code line} field to the supplied value via reflection.
     */
    private static TestJsonValue createWithLineViaReflection(int lineValue) throws Exception {
        // default line = 0
        TestJsonValue instance = new TestJsonValue();
        Field lineField = JsonValue.class.getDeclaredField("line");
        lineField.setAccessible(true);
        lineField.setInt(instance, lineValue);
        return instance;
    }

    @Test
    @DisplayName("getLine() returns the line number that was set via constructor")
    void testGetLineReturnsSetValue() {
        // GIVEN
        int expectedLine = 42;
        JsonValue jsonValue = new TestJsonValue(expectedLine);
        // WHEN
        int actualLine = jsonValue.getLine();
        // THEN
        assertEquals(expectedLine, actualLine, "getLine() should return the line number that was assigned to the instance");
    }

    @Test
    @DisplayName("getLine() returns 0 when the line number has not been set")
    void testGetLineDefaultZero() {
        // GIVEN
        // line defaults to 0
        JsonValue jsonValue = new TestJsonValue();
        // WHEN
        int actualLine = jsonValue.getLine();
        // THEN
        assertEquals(0, actualLine, "If no line number is set, getLine() should return the default value 0");
    }

    @Test
    @DisplayName("getLine() returns a negative line number set via reflection")
    void testGetLineNegativeViaReflection() throws Exception {
        // GIVEN
        int expected = -5;
        TestJsonValue jsonValue = createWithLineViaReflection(expected);
        // WHEN
        int actual = jsonValue.getLine();
        // THEN
        assertEquals(expected, actual, "getLine() should correctly return a negative line number set via reflection");
    }

    @Test
    @DisplayName("getLine() handles Integer.MAX_VALUE set via reflection")
    void testGetLineMaxIntViaReflection() throws Exception {
        // GIVEN
        int expected = Integer.MAX_VALUE;
        TestJsonValue jsonValue = createWithLineViaReflection(expected);
        // WHEN
        int actual = jsonValue.getLine();
        // THEN
        assertEquals(expected, actual, "getLine() should correctly return Integer.MAX_VALUE when set via reflection");
    }

    @Test
    @DisplayName("getLine() returns Integer.MIN_VALUE set via reflection")
    void testGetLineMinIntViaReflection() throws Exception {
        // GIVEN
        int expected = Integer.MIN_VALUE;
        TestJsonValue jsonValue = createWithLineViaReflection(expected);
        // WHEN
        int actual = jsonValue.getLine();
        // THEN
        assertEquals(expected, actual, "getLine() should correctly return Integer.MIN_VALUE when set via reflection");
    }

    @Test
    @DisplayName("getLine() returns a typical mid‑range positive value set via reflection")
    void testGetLineMidRangeViaReflection() throws Exception {
        // GIVEN
        int expected = 12_345;
        TestJsonValue jsonValue = createWithLineViaReflection(expected);
        // WHEN
        int actual = jsonValue.getLine();
        // THEN
        assertEquals(expected, actual, "getLine() should correctly return a typical mid‑range line number set via reflection");
    }

    @Test
    @DisplayName("Calling setFinished() does not change the stored line number")
    void testSetFinishedDoesNotAffectLine() throws Exception {
        // GIVEN
        int expectedLine = 77;
        TestJsonValue jsonValue = createWithLineViaReflection(expectedLine);
        // WHEN
        // invoke unrelated state‑changing method
        jsonValue.setFinished();
        int actualLine = jsonValue.getLine();
        // THEN
        assertEquals(expectedLine, actualLine, "The line number should remain unchanged after calling setFinished()");
    }
}
