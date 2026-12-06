package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonValue_getLine_Test {

    private TestJsonValue jsonValueWithLine;

    private TestJsonValue jsonValueDefault;

    /**
     * Simple concrete subclass of {@link JsonValue} for testing purposes.
     */
    private static class TestJsonValue extends JsonValue {

        /**
         * Constructor that allows the caller to initialise the protected {@code line} field.
         */
        TestJsonValue(int line) {
            // protected field, allowed in subclass
            this.line = line;
        }

        /**
         * No‑arg constructor – leaves {@code line} at its default value (0).
         */
        TestJsonValue() {
            // nothing to do
        }

        /**
         * Public mutator used in the “post‑construction modification” tests.
         */
        public void setLine(int line) {
            this.line = line;
        }

        @Override
        public boolean isArray() {
            // trivial implementation
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create instances before each test to keep them independent.
        jsonValueWithLine = new TestJsonValue(42);
        // line defaults to 0
        jsonValueDefault = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        jsonValueWithLine = null;
        jsonValueDefault = null;
    }

    @Test
    void getLine_returnsLineSetInConstructor() {
        // GIVEN the JsonValue instance was constructed with line = 42
        // WHEN we call getLine()
        int result = jsonValueWithLine.getLine();
        // THEN the returned value should be 42
        assertEquals(42, result, "getLine() should return the line number supplied via constructor");
    }

    @Test
    void getLine_returnsZeroWhenNotSet() {
        // GIVEN a JsonValue instance created with the no‑arg constructor (line defaults to 0)
        // WHEN we call getLine()
        int result = jsonValueDefault.getLine();
        // THEN the returned value should be 0
        assertEquals(0, result, "getLine() should return 0 when no line number has been assigned");
    }

    @ParameterizedTest(name = "[{index}] line={0} → expected={1}")
    @CsvSource({ // GetLineBasic
    // default value
    "0,   0", // positive value
    "10, 10", // negative value
    "-5, -5", // GetLineBoundary
    // Integer.MAX_VALUE
    "2147483647, 2147483647", // Integer.MIN_VALUE
    "-2147483648, -2147483648", // large positive number
    "123456789, 123456789" })
    void getLine_variousValues_returnExactStoredValue(int lineToSet, int expected) {
        // GIVEN a concrete JsonValue subclass with the desired line number
        TestJsonValue value = new TestJsonValue(lineToSet);
        // WHEN getLine() is invoked
        int actual = value.getLine();
        // THEN the result matches the value that was stored in the field
        assertEquals(expected, actual, () -> "Expected getLine() to return the line value set via constructor");
    }

    @Test
    void getLine_independentFromIdAndFinished() {
        // GIVEN a JsonValue with line = 42
        TestJsonValue value = new TestJsonValue(42);
        // WHEN other mutable state is altered
        value.setId(99);
        value.setFinished();
        // THEN line remains unchanged
        assertEquals(42, value.getLine(), "Line number must stay 42 after setId() and setFinished() calls");
    }

    @Test
    void getLine_independentFromReferenceIdAndTarget() {
        // GIVEN a JsonValue with line = 7
        TestJsonValue value = new TestJsonValue(7);
        // WHEN reference id and target are modified
        value.setReferenceId(123L);
        value.setTarget(new Object());
        // THEN line is still 7
        assertEquals(7, value.getLine(), "Line number must stay 7 after setReferenceId() and setTarget() calls");
    }

    @Test
    void getLine_reflectsPublicSetterChange() {
        // GIVEN a JsonValue with default line (0)
        TestJsonValue value = new TestJsonValue();
        // WHEN the public setLine(int) method changes the field to 55
        value.setLine(55);
        // THEN getLine() reports the new value
        assertEquals(55, value.getLine(), "getLine() should reflect the value set via the public setLine() method");
    }

    @Test
    void getLine_reflectsReflectionChange() throws Exception {
        // GIVEN a JsonValue with default line (0)
        TestJsonValue value = new TestJsonValue();
        // WHEN we use reflection to set the protected 'line' field to -100
        Field lineField = JsonValue.class.getDeclaredField("line");
        lineField.setAccessible(true);
        lineField.setInt(value, -100);
        // THEN getLine() returns the reflected value
        assertEquals(-100, value.getLine(), "getLine() should reflect the value changed via reflection");
    }
}