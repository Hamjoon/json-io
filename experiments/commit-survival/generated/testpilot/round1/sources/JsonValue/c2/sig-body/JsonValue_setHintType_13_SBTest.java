package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setHintType(Class)}.
 */
public class JsonValue_setHintType_13_SBTest {

    @Test
    public void testSetHintType() throws Exception {
        // Arrange: create a JsonValue instance (uses the public no‑arg constructor if available)
        JsonValue jsonValue = new JsonValue();

        // Act & Assert: set a concrete hint type and verify the private field is updated
        jsonValue.setHintType(String.class);
        Field hintField = JsonValue.class.getDeclaredField("hintType");
        hintField.setAccessible(true);
        Object storedHint = hintField.get(jsonValue);
        assertEquals("Hint type should be set to String.class", String.class, storedHint);

        // Act & Assert: set another hint type and verify the change
        jsonValue.setHintType(Integer.class);
        storedHint = hintField.get(jsonValue);
        assertEquals("Hint type should be updated to Integer.class", Integer.class, storedHint);

        // Act & Assert: set hint type to null and verify the field is cleared
        jsonValue.setHintType(null);
        storedHint = hintField.get(jsonValue);
        assertNull("Hint type should be null after setting null", storedHint);
    }
}
