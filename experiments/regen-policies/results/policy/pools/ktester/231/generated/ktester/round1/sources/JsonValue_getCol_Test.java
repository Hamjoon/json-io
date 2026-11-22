package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonValue_getCol_Test {

    /**
     * Simple concrete implementation of the abstract JsonValue for testing purposes.
     */
    static class TestJsonValue extends JsonValue {

        TestJsonValue() {
            // default col remains 0
        }

        TestJsonValue(int col) {
            // protected field can be accessed directly from a subclass
            this.col = col;
        }

        @Override
        public boolean isArray() {
            return false;
        }
    }

    /**
     * Supplies the data for the above parameterized test.
     */
    private static Stream<Arguments> defaultAndCustomProvider() {
        return Stream.of(// default value (no constructor argument, no reflection)
        Arguments.of(0, null, 0), // positive custom value via constructor
        Arguments.of(7, null, 7), // negative custom value via constructor
        Arguments.of(-4, null, -4), // reflection change after construction (initial 0 → 12)
        Arguments.of(0, 12, 12));
    }

    /**
     * Supplies the data for the boundary and independence test.
     */
    private static Stream<Arguments> boundaryAndIndependenceProvider() {
        return Stream.of(// Integer.MAX_VALUE
        Arguments.of(Integer.MAX_VALUE, null, false, Integer.MAX_VALUE), // Integer.MIN_VALUE
        Arguments.of(Integer.MIN_VALUE, null, false, Integer.MIN_VALUE), // Change line field; col should stay 5
        Arguments.of(5, 99, false, 5), // Call setFinished(); col should stay 10
        Arguments.of(10, null, true, 10));
    }

    @Test
    void getCol_returnsDefaultZero_whenNotSet() {
        // col defaults to 0
        JsonValue jsonValue = new TestJsonValue();
        assertEquals(0, jsonValue.getCol(), "Expected default column index to be 0 when not explicitly set");
    }

    @Test
    void getCol_returnsAssignedValue_whenSetViaSubclassConstructor() {
        int expectedCol = 42;
        JsonValue jsonValue = new TestJsonValue(expectedCol);
        assertEquals(expectedCol, jsonValue.getCol(), "Expected getCol() to return the column value assigned in the subclass constructor");
    }

    @Test
    void getCol_returnsNegativeValue_whenSetToNegative() {
        int expectedCol = -7;
        JsonValue jsonValue = new TestJsonValue(expectedCol);
        assertEquals(expectedCol, jsonValue.getCol(), "Expected getCol() to correctly return a negative column value");
    }

    /**
     * Group: default and custom column values (including reflection update).
     */
    @ParameterizedTest(name = "{index}: col={0} → expected={1}")
    @MethodSource("defaultAndCustomProvider")
    void getCol_variousScenarios(int initialCol, Integer newColViaReflection, int expected) throws Exception {
        TestJsonValue jsonValue = new TestJsonValue(initialCol);
        // If a reflective update is requested, apply it now
        if (newColViaReflection != null) {
            Field colField = JsonValue.class.getDeclaredField("col");
            colField.setAccessible(true);
            colField.setInt(jsonValue, newColViaReflection);
        }
        assertEquals(expected, jsonValue.getCol(), "getCol() should return the correct column after possible reflection update");
    }

    /**
     * Group: boundary values and field independence.
     */
    @ParameterizedTest(name = "{index}: col={0} → expected={1}")
    @MethodSource("boundaryAndIndependenceProvider")
    void getCol_boundaryAndIndependence(int colValue, Integer lineValue, boolean invokeSetFinished, int expected) throws Exception {
        TestJsonValue jsonValue = new TestJsonValue(colValue);
        // Change the protected `line` field via reflection if requested
        if (lineValue != null) {
            Field lineField = JsonValue.class.getDeclaredField("line");
            lineField.setAccessible(true);
            lineField.setInt(jsonValue, lineValue);
        }
        // Optionally call setFinished() to ensure it does not affect `col`
        if (invokeSetFinished) {
            jsonValue.setFinished();
        }
        assertEquals(expected, jsonValue.getCol(), "getCol() must remain independent of line changes and setFinished() calls");
    }
}