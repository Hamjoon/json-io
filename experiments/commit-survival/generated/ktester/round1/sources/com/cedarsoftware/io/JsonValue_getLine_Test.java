package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class JsonValue_getLine_Test {

    private JsonValue jsonValue;

    /**
     * Simple concrete subclass of {@link JsonValue} used only for testing.
     */
    private static class TestJsonValue extends JsonValue {

        /**
         * Constructs a {@code TestJsonValue} with the given line number.
         */
        TestJsonValue(int line) {
            // direct access to protected field
            this.line = line;
            // default column (not relevant for these tests)
            this.col = 0;
        }

        /**
         * Required abstract method – not used in these tests.
         */
        @Override
        public boolean isArray() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default create an instance with line = 0 (the default value of the field).
        jsonValue = new TestJsonValue(0);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        jsonValue = null;
    }

    @Test
    @DisplayName("getLine() returns the default line value (0) when not explicitly set")
    void testGetLineDefault() {
        // The instance created in @BeforeEach has line = 0.
        assertEquals(0, jsonValue.getLine(), "The default line number should be 0.");
    }

    @Test
    @DisplayName("getLine() returns the line value supplied via constructor")
    void testGetLineSet() {
        int expectedLine = 42;
        jsonValue = new TestJsonValue(expectedLine);
        assertEquals(expectedLine, jsonValue.getLine(), "getLine() should return the line number that was set in the constructor.");
    }

    @ParameterizedTest(name = "[{index}] line = {0}")
    @CsvSource({ "123,   'A concrete subclass sets line to a positive value (123)'", "-42,   'A concrete subclass sets line to a negative value (-42)'", "0,     'Explicitly set line to zero (should behave like default)'" })
    @DisplayName("getLine() returns the value that was set via constructor")
    void testGetLineVariousValues(int line, String description) {
        jsonValue = new TestJsonValue(line);
        assertEquals(line, jsonValue.getLine(), "getLine() must return the value set in the constructor: " + description);
    }

    @Test
    @DisplayName("getLine() reflects a value changed via reflection after construction")
    void testGetLineAfterReflectionChange() throws Exception {
        // start with line = 10
        jsonValue = new TestJsonValue(10);
        // change the protected field to 999 using reflection
        Field lineField = JsonValue.class.getDeclaredField("line");
        lineField.setAccessible(true);
        lineField.setInt(jsonValue, 999);
        assertEquals(999, jsonValue.getLine(), "After reflection change, getLine() should return the new value (999).");
    }

    @ParameterizedTest(name = "[{index}] line = {0}")
    @CsvSource({ Integer.MAX_VALUE + ", 'Integer.MAX_VALUE via reflection'", Integer.MIN_VALUE + ", 'Integer.MIN_VALUE via reflection'" })
    @DisplayName("getLine() correctly returns extreme integer bounds set via reflection")
    void testGetLineExtremeBounds(int line, String description) throws Exception {
        // start with any value
        jsonValue = new TestJsonValue(0);
        Field lineField = JsonValue.class.getDeclaredField("line");
        lineField.setAccessible(true);
        lineField.setInt(jsonValue, line);
        assertEquals(line, jsonValue.getLine(), "getLine() must handle extreme bounds: " + description);
    }

    @Test
    @DisplayName("line remains unchanged after setFinished()")
    void testLineUnaffectedBySetFinished() {
        jsonValue = new TestJsonValue(55);
        // method defined in JsonValue
        jsonValue.setFinished();
        assertEquals(55, jsonValue.getLine(), "Calling setFinished() must not modify the line value.");
    }

    @Test
    @DisplayName("line remains unchanged after setTarget(Object)")
    void testLineUnaffectedBySetTarget() {
        jsonValue = new TestJsonValue(77);
        jsonValue.setTarget(new Object());
        assertEquals(77, jsonValue.getLine(), "Calling setTarget() must not modify the line value.");
    }

    @Test
    @DisplayName("line remains unchanged after setReferenceId(Long)")
    void testLineUnaffectedBySetReferenceId() {
        jsonValue = new TestJsonValue(88);
        jsonValue.setReferenceId(123L);
        assertEquals(88, jsonValue.getLine(), "Calling setReferenceId() must not modify the line value.");
    }
}
