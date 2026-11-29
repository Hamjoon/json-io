package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#hasId()} method.
 *
 * {@link JsonValue} is abstract, so we use a concrete subclass
 * {@link JsonObject} for instantiation.
 */
public class JsonValue_hasId_17_STest {

    @Test
    public void testHasId() throws Exception {
        // Use a concrete, instantiable subclass of JsonValue.
        JsonValue jsonValue = new JsonObject();

        // By default the id field should be null → hasId() returns false.
        assertFalse("hasId() should be false when id is not set", jsonValue.hasId());

        // Use reflection to set the private 'id' field to a non‑null value.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(jsonValue, 42L);   // any non‑null value works

        // Now hasId() must return true.
        assertTrue("hasId() should be true when id is set", jsonValue.hasId());
    }
}
