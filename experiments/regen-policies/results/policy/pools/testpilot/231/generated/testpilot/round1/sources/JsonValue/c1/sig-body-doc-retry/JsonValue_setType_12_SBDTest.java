package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonValue#setType(java.lang.reflect.Type)}.
 */
public class JsonValue_setType_12_SBDTest {

    @Test
    public void testSetType() throws Exception {
        // Use a concrete subclass of JsonValue – JsonObject has a public no‑arg constructor.
        JsonValue jsonValue = new JsonObject();

        // Helper to read the private 'type' field
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // initially null
        assertNull("Initial type must be null", typeField.get(jsonValue));

        // 1. set null – should be a no‑op
        jsonValue.setType(null);
        assertNull("Type must stay null after setting null", typeField.get(jsonValue));

        // 2. set a resolved type (String.class) – should be stored
        jsonValue.setType(String.class);
        assertEquals("Type must be set to String.class", String.class, typeField.get(jsonValue));

        // 3. set the same type again – no change
        jsonValue.setType(String.class);
        assertEquals("Re‑setting the same type must leave it unchanged", String.class, typeField.get(jsonValue));

        // 4. set Object.class when a concrete type is already present – must be ignored
        jsonValue.setType(Object.class);
        assertEquals("Setting Object.class when type is already set must be ignored", String.class, typeField.get(jsonValue));

        // 5. attempt to set an unresolved type (a TypeVariable) – must throw JsonIoException
        // Create a generic class to obtain a TypeVariable instance
        class Dummy<T> { }
        Type unresolved = Dummy.class.getTypeParameters()[0]; // T

        try {
            jsonValue.setType(unresolved);
            fail("Expected JsonIoException for unresolved type variable");
        } catch (JsonIoException e) {
            assertTrue("Exception message must contain the type name",
                    e.getMessage().contains("Unresolved type"));
        }

        // after the exception the stored type must still be the previous resolved one
        assertEquals("Type must remain unchanged after failed setType", String.class, typeField.get(jsonValue));
    }
}
