package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getCol_2_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * needed for testing the {@code getCol()} method.
     */
    private static class ConcreteJsonValue extends JsonValue {
        private final Object value;

        public ConcreteJsonValue(int line, int col, Object value) {
            super(line, col, value);
            this.value = value;
        }

        @Override
        public Object getValue() {
            return value;
        }
    }

    @Test
    public void testGetCol() {
        // Arrange: create a JsonValue with a known column number.
        int expectedLine = 3;
        int expectedCol = 15;
        String sampleValue = "sample";

        JsonValue jsonValue = new ConcreteJsonValue(expectedLine, expectedCol, sampleValue);

        // Act: retrieve the column number.
        int actualCol = jsonValue.getCol();

        // Assert: the column number matches the one supplied to the constructor.
        assertEquals(
                "The column number returned by getCol() should match the constructor argument.",
                expectedCol,
                actualCol
        );
    }
}
