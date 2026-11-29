package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getType()}.
 */
public class JsonValue_getType_11_SBTest {

    @Test
    public void testGetType() throws Exception {
        // Create a JsonValue instance via reflection (default constructor may be non‑public)
        JsonValue jsonValue = JsonValue.class.getDeclaredConstructor().newInstance();

        // Access the private 'type' field
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // First scenario: set type to STRING and verify
        typeField.set(jsonValue, JsonValue.Type.STRING);
        assertEquals("The type should be STRING", JsonValue.Type.STRING, jsonValue.getType());

        // Second scenario: set type to ARRAY and verify
        typeField.set(jsonValue, JsonValue.Type.ARRAY);
        assertEquals("The type should be ARRAY", JsonValue.Type.ARRAY, jsonValue.getType());
    }
}
