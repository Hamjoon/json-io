package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#hasId()}.
 */
public class JsonValue_hasId_17_SBDTest {

    @Test
    public void testHasId() throws Exception {
        // Use a concrete subclass of JsonValue because JsonValue itself is abstract
        JsonValue json = new JsonObject();

        // Access the private 'id' field via reflection
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // id = -1 (default for JsonObject) → hasId() should be false
        idField.setLong(json, -1L);
        assertFalse("hasId() should return false for id = -1", json.hasId());

        // id = 0 → hasId() should be false
        idField.setLong(json, 0L);
        assertFalse("hasId() should return false for id = 0", json.hasId());

        // id = 1 → hasId() should be true
        idField.setLong(json, 1L);
        assertTrue("hasId() should return true for id = 1", json.hasId());

        // id = 42 → hasId() should be true
        idField.setLong(json, 42L);
        assertTrue("hasId() should return true for id = 42", json.hasId());
    }
}
