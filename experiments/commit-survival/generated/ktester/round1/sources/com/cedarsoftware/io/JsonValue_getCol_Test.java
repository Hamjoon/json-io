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
     * Simple concrete implementation of {@link JsonValue} used only for testing.
     */
    private static class TestJsonValue extends JsonValue {

        TestJsonValue() {
            // default constructor – leaves {@code col} at its default value (0)
        }

        TestJsonValue(int line, int col) {
            this.line = line;
            this.col = col;
        }

        @Override
        public boolean isArray() {
            // not relevant for these tests
            return false;
        }

        // The remaining abstract methods are not needed for the current tests,
        // but they must be present to satisfy the compiler.
        @Override
        public void clear() {
        }

        @Override
        public long getId() {
            return 0;
        }

        @Override
        public Class<?> getJavaType() {
            return null;
        }

        @Override
        public String getJavaTypeName() {
            return null;
        }

        @Override
        public int getLine() {
            return line;
        }

        @Override
        public Long getReferenceId() {
            return null;
        }

        @Override
        public Object getTarget() {
            return null;
        }

        @Override
        public boolean hasId() {
            return false;
        }

        @Override
        public boolean isFinished() {
            return false;
        }

        @Override
        public boolean isReference() {
            return false;
        }

        @Override
        public void setFinished() {
        }

        @Override
        public Object setFinishedTarget(Object o, boolean isFinished) {
            return null;
        }

        @Override
        public void setHintType(Class<?> type) {
        }

        @Override
        public void setId(long id) {
        }

        @Override
        public void setJavaType(Class<?> type) {
        }

        @Override
        public void setReferenceId(Long id) {
        }

        @Override
        public void setTarget(Object target) {
        }
    }

    /**
     * Supplies the column values required by {@link #testGetColVariousValues(int)}.
     */
    private static Stream<Arguments> colValueProvider() {
        return Stream.of(// positive value
        Arguments.of(42), // negative value
        Arguments.of(-7), // max int
        Arguments.of(Integer.MAX_VALUE), // min int
        Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    @DisplayName("getCol() returns default column (0) when not set")
    void testGetColDefault() {
        // col defaults to 0
        JsonValue value = new TestJsonValue();
        assertEquals(0, value.getCol(), "When a JsonValue is created without specifying a column, getCol() should return 0.");
    }

    @Test
    @DisplayName("getCol() returns the column value supplied via constructor")
    void testGetColWithExplicitValue() {
        int expectedLine = 10;
        int expectedCol = 42;
        JsonValue value = new TestJsonValue(expectedLine, expectedCol);
        assertEquals(expectedCol, value.getCol(), "getCol() should return the column value that was set in the constructor.");
        assertEquals(expectedLine, value.getLine(), "The line value set via the constructor should be observable through getLine().");
    }

    /**
     * Parameterized test covering typical, edge‑case and extreme integer values.
     * The JSON test suite defines separate groups for positive, negative,
     * {@code Integer.MAX_VALUE} and {@code Integer.MIN_VALUE}.
     */
    @ParameterizedTest(name = "[{index}] col = {0}")
    @MethodSource("colValueProvider")
    @DisplayName("getCol() returns the column value that was set via constructor (parameterized)")
    void testGetColVariousValues(int colValue) {
        JsonValue value = new TestJsonValue(0, colValue);
        assertEquals(colValue, value.getCol(), () -> "Expected getCol() to return the value set via constructor: " + colValue);
    }

    @Test
    @DisplayName("getCol() reflects a value changed via reflection after construction")
    void testGetColAfterReflectionModification() throws Exception {
        // Create instance with default column (0)
        TestJsonValue value = new TestJsonValue();
        // Use reflection to change the protected 'col' field to 123
        Field colField = JsonValue.class.getDeclaredField("col");
        colField.setAccessible(true);
        colField.setInt(value, 123);
        // Verify that getCol() now returns the updated value
        assertEquals(123, value.getCol(), "After modifying the 'col' field via reflection, getCol() should return the new value.");
    }
}