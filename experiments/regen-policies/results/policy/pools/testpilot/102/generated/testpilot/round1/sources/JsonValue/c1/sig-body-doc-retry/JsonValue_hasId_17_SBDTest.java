package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#hasId()}.
 */
public class JsonValue_hasId_17_SBDTest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * so that we can instantiate it for testing {@link JsonValue#hasId()}.
     */
    private static class DummyJsonValue extends JsonValue {
        @Override
        public void writeJson(JsonWriter writer) {
            // No‑op for test
        }

        @Override
        public void readJson(JsonReader reader) {
            // No‑op for test
        }
    }

    @Test
    public void testHasId() throws Exception {
        // Create a fresh JsonValue – it should have the default id of -1.
        JsonValue jsonValue = new DummyJsonValue();

        // Default state: id = -1 → hasId() must be false.
        assertFalse("Default JsonValue should not have a valid id", jsonValue.hasId());

        // Use reflection to set the private 'id' field to 0 (invalid id).
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.setLong(jsonValue, 0L);
        assertFalse("JsonValue with id 0 should not have a valid id", jsonValue.hasId());

        // Set the id to a positive value (valid id).
        idField.setLong(jsonValue, 42L);
        assertTrue("JsonValue with positive id should have a valid id", jsonValue.hasId());
    }
}
