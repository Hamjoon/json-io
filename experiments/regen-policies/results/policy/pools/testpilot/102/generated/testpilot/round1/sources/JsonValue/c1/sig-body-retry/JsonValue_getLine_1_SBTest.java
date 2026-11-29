package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link JsonValue#getLine()}.
 *
 * The original test failed because {@code JsonValue} is declared as abstract in the
 * current version of the library, so it cannot be instantiated directly.
 *
 * To test the concrete behaviour we create a minimal concrete subclass that
 * supplies the required abstract methods.  The subclass simply forwards to the
 * protected constructor of {@code JsonValue} and returns the stored value.
 */
public class JsonValue_getLine_1_SBTest {

    /**
     * Minimal concrete implementation of {@code JsonValue} used only for testing.
     */
    private static class ConcreteJsonValue extends JsonValue {
        public ConcreteJsonValue(int line, int column, char type, Object value) {
            super(line, column, type, value);
        }

        // The abstract methods in the current library version.
        @Override
        public Object getValue() {
            return super.getValue();
        }

        @Override
        public char getTypeChar() {
            return super.getTypeChar();
        }
    }

    @Test
    public void testGetLine() {
        // Arrange: create a JsonValue with a known line number
        int expectedLine = 42;
        JsonValue jsonValue = new ConcreteJsonValue(expectedLine, 7, 's', "sample");

        // Act: retrieve the line number via getLine()
        int actualLine = jsonValue.getLine();

        // Assert: the returned line number matches the one supplied to the constructor
        assertEquals(
                "JsonValue#getLine() should return the line number supplied at construction",
                expectedLine,
                actualLine
        );
    }
}
