package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonValue_getCol_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete implementation of the abstract {@link JsonValue}.
     */
    private static class TestJsonValue extends JsonValue {

        TestJsonValue(int line, int col) {
            // protected fields are directly accessible
            this.line = line;
            this.col = col;
        }

        /**
         * Helper to change the column value directly (simulating a subclass method).
         */
        void setCol(int newCol) {
            this.col = newCol;
        }

        /**
         * Helper to change the line value (used in a specific test case).
         */
        void setLine(int newLine) {
            this.line = newLine;
        }

        @Override
        public boolean isArray() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test.
        jsonValue = new TestJsonValue(10, 20);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up instance reference.
        jsonValue = null;
    }

    private static Stream<Arguments> colModificationProvider() {
        return Stream.of(Arguments.of(42, 42), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE), Arguments.of(-7, -7));
    }

    @Test
    void getCol_returnsColumnSetInConstructor() {
        // GIVEN the JsonValue instance was created with col = 20 (see setupBeforeEach)
        // WHEN we call getCol()
        int actualCol = jsonValue.getCol();
        // THEN the returned column matches the value supplied at construction.
        assertEquals(20, actualCol, "getCol() should return the column value set via the constructor");
    }

    @Test
    void getCol_returnsZeroWhenNotExplicitlySet() {
        // GIVEN a JsonValue instance where the column is left at its default (0)
        TestJsonValue defaultColValue = new TestJsonValue(5, 0);
        // WHEN we call getCol()
        int actualCol = defaultColValue.getCol();
        // THEN the column is the default integer value 0.
        assertEquals(0, actualCol, "Default column should be 0 when not explicitly set");
    }

    @Test
    void modifiedColumnValueViaSubclassMethod() {
        // GIVEN a fresh instance
        // modify via subclass helper
        jsonValue.setCol(42);
        // WHEN
        int actual = jsonValue.getCol();
        // THEN
        assertEquals(42, actual, "After setting col via subclass method, getCol() must return the updated value");
    }

    @Test
    void modifiedColumnValueViaReflection() throws Exception {
        // GIVEN a fresh instance; use reflection to set a negative column
        Field colField = JsonValue.class.getDeclaredField("col");
        colField.setAccessible(true);
        colField.setInt(jsonValue, -7);
        // WHEN
        int actual = jsonValue.getCol();
        // THEN
        assertEquals(-7, actual, "Reflection-modified col should be reflected by getCol()");
    }

    @Test
    void maximumIntegerColumnValue() {
        jsonValue.setCol(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, jsonValue.getCol(), "getCol() should return Integer.MAX_VALUE when set to the maximum int value");
    }

    @Test
    void minimumIntegerColumnValue() {
        jsonValue.setCol(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, jsonValue.getCol(), "getCol() should return Integer.MIN_VALUE when set to the minimum int value");
    }

    @Test
    void columnUnchangedAfterSettingOtherFields() {
        // GIVEN a fresh instance with default col = 0
        jsonValue.setId(12345L);
        jsonValue.setReferenceId(777L);
        // using subclass helper (no public setter exists)
        jsonValue.setLine(99);
        // WHEN
        int actual = jsonValue.getCol();
        // THEN
        assertEquals(0, actual, "Modifying unrelated fields (id, line, refId) must not affect the column value");
    }

    @Test
    void columnAfterMultipleSequentialUpdates() {
        jsonValue.setCol(10);
        jsonValue.setCol(20);
        jsonValue.setCol(-5);
        assertEquals(-5, jsonValue.getCol(), "After sequential updates, the final column value should be returned");
    }

    @Test
    void columnRemainsUnchangedAfterCallingSetFinished() {
        jsonValue.setCol(33);
        // marks the JsonValue as finished
        jsonValue.setFinished();
        assertEquals(33, jsonValue.getCol(), "Calling setFinished() must not alter the column value");
    }

    // parameterized test; kept for illustration and future extension.
    @ParameterizedTest(name = "{index} => newCol={0}, expected={1}")
    @MethodSource("colModificationProvider")
    void parameterizedColModification(int newCol, int expected) {
        jsonValue.setCol(newCol);
        assertEquals(expected, jsonValue.getCol(), "Parameterized test: getCol() should reflect the value set via setCol()");
    }
}
