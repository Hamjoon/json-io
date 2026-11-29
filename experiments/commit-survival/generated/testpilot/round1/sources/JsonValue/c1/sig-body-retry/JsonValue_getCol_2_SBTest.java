package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test that the {@code getCol()} method of {@link JsonValue} correctly returns the value stored in the
 * private {@code col} field.  Because {@code JsonValue} is abstract we use a concrete subclass
 * ({@link JsonObject}) for the actual instance.
 */
public class JsonValue_getCol_2_SBTest {

    @Test
    public void testGetCol() throws Exception {
        // Use a concrete subclass of JsonValue – JsonObject – for instantiation
        JsonObject jsonValue = new JsonObject();

        // Use reflection to set the private 'col' field to a known value
        Field colField = JsonValue.class.getDeclaredField("col");
        colField.setAccessible(true);
        colField.setInt(jsonValue, 123);

        // Verify that getCol() returns the value we set
        assertEquals("getCol() should return the value stored in the private 'col' field",
                     123, jsonValue.getCol());

        // Also verify the default value when the field is not explicitly set (should be 0)
        JsonObject defaultJsonValue = new JsonObject();
        assertEquals("Default column should be 0 when not set",
                     0, defaultJsonValue.getCol());
    }
}
