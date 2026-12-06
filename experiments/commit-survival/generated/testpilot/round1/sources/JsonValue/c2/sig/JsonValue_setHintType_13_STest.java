package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setHintType(Class)}.
 */
public class JsonValue_setHintType_13_STest {

    @Test
    public void testSetHintType() throws Exception {
        // Arrange: create a JsonValue instance (default constructor is package‑private but accessible via reflection)
        JsonValue jsonValue = (JsonValue) JsonValue.class.getDeclaredConstructor().newInstance();

        // Access the private 'hintType' field to verify the effect of setHintType
        Field hintField = JsonValue.class.getDeclaredField("hintType");
        hintField.setAccessible(true);

        // Act & Assert: set a non‑null hint type and verify the field is updated
        Class<?> expectedHint = java.util.ArrayList.class;
        jsonValue.setHintType(expectedHint);
        assertEquals("Hint type should be set to the provided class", expectedHint, hintField.get(jsonValue));

        // Act & Assert: set a null hint type and verify the field is cleared
        jsonValue.setHintType(null);
        assertNull("Hint type should be cleared when null is supplied", hintField.get(jsonValue));
    }
}
