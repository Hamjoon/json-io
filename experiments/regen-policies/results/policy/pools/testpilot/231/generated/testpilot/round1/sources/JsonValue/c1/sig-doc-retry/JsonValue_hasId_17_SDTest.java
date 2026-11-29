package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#hasId()}.
 */
public class JsonValue_hasId_17_SDTest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * required for testing the {@code hasId()} logic.
     */
    private static class DummyJsonValue extends JsonValue {
        public DummyJsonValue(Object value) {
            super(value);
        }

        @Override
        public Object getValue() {
            return null;
        }

        @Override
        public void setValue(Object value) {
            // no‑op for test
        }

        @Override
        public JsonValue getParent() {
            return null;
        }

        @Override
        public void setParent(JsonValue parent) {
            // no‑op for test
        }
    }

    @Test
    public void testHasId() throws Exception {
        // JsonValue defaults to an id of -1 (no id)
        JsonValue defaultValue = new DummyJsonValue(null);
        assertFalse("Default JsonValue should not have an id", defaultValue.hasId());

        // Use reflection to manipulate the private 'id' field for further scenarios
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        JsonValue jv = new DummyJsonValue(null);

        // id = -1  (explicitly set)
        idField.setLong(jv, -1L);
        assertFalse("id = -1 should not be considered a valid id", jv.hasId());

        // id = 0  (zero is not a valid id)
        idField.setLong(jv, 0L);
        assertFalse("id = 0 should not be considered a valid id", jv.hasId());

        // id = 1  (first valid id)
        idField.setLong(jv, 1L);
        assertTrue("id = 1 should be considered a valid id", jv.hasId());

        // id = 42 (any positive number is valid)
        idField.setLong(jv, 42L);
        assertTrue("id = 42 should be considered a valid id", jv.hasId());

        // id = -5 (negative numbers are never valid)
        idField.setLong(jv, -5L);
        assertFalse("Negative id should not be considered a valid id", jv.hasId());
    }
}
