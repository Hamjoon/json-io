package com.cedarsoftware.io;

import org.junit.Test;
import java.io.IOException;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link JsonValue#getCol()}.
 * <p>
 * The original test failed because {@code JsonValue} is abstract and cannot be instantiated directly.
 * This version creates a minimal concrete subclass that implements the required abstract method,
 * allowing us to instantiate it, set the private {@code col} field via reflection, and verify that
 * {@code getCol()} returns the expected value.
 * </p>
 */
public class JsonValue_getCol_2_SBTest {

    /** Minimal concrete implementation of the abstract {@link JsonValue}. */
    private static class ConcreteJsonValue extends JsonValue {
        @Override
        public void write(JsonWriter writer) throws IOException {
            // No‑op implementation – the test does not need any JSON output.
        }
    }

    @Test
    public void testGetCol() throws Exception {
        // Arrange: create a concrete JsonValue instance and set its private 'col' field via reflection
        JsonValue jsonValue = new ConcreteJsonValue();

        Field colField = JsonValue.class.getDeclaredField("col");
        colField.setAccessible(true);
        int expectedCol = 123;
        colField.setInt(jsonValue, expectedCol);

        // Act & Assert: getCol() should return the value we set
        assertEquals("The column number returned by getCol() should match the value set via reflection.",
                     expectedCol, jsonValue.getCol());
    }
}
