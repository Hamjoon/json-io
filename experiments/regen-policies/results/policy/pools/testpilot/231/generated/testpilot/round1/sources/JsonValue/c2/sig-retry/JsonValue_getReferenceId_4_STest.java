package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_getReferenceId_4_STest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue} class.
     * Only the abstract methods are implemented; the rest of the behaviour
     * (including the {@code referenceId} field) is inherited from the
     * superclass.
     */
    private static final class DummyJsonValue extends JsonValue {
        private Object value;
        private JsonType type;

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public void setValue(Object value) {
            this.value = value;
        }

        @Override
        public JsonType getJsonType() {
            return type;
        }

        @Override
        public void setJsonType(JsonType type) {
            this.type = type;
        }
    }

    @Test
    public void testGetReferenceId() throws Exception {
        // Create a concrete JsonValue instance (the abstract class cannot be instantiated directly)
        JsonValue jsonValue = new DummyJsonValue();

        // The default reference id should be null.
        assertNull("Reference id should be null when not set", jsonValue.getReferenceId());

        // Use reflection to set the private 'referenceId' field.
        Long expectedId = 42L;
        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);
        refIdField.set(jsonValue, expectedId);

        // Verify that getReferenceId returns the value we set.
        assertEquals("Reference id should match the value that was set", expectedId, jsonValue.getReferenceId());
    }
}
