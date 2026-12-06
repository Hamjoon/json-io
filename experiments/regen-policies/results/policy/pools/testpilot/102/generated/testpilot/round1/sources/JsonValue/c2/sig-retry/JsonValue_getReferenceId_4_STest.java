package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_getReferenceId_4_STest {

    /**
     * A minimal concrete implementation of the abstract {@link JsonValue} class.
     * Only the abstract methods are implemented with simple stub behaviour – the
     * tests only need the {@code getReferenceId}/{@code setReferenceId} logic,
     * which is provided by the base class.
     */
    private static class TestJsonValue extends JsonValue {
        private Object value;

        public TestJsonValue() {
            super();
        }

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public void setValue(Object value) {
            this.value = value;
        }
    }

    @Test
    public void testGetReferenceId() throws Exception {
        // Create a concrete JsonValue instance via the test subclass.
        JsonValue jsonValue = new TestJsonValue();

        // Initially the reference id should be null.
        assertNull("Reference id should be null when not set", jsonValue.getReferenceId());

        // Use reflection to set the package‑private field 'referenceId'.
        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);

        // Set a reference id and verify the getter returns it.
        Long expectedId = 9876543210L;
        refIdField.set(jsonValue, expectedId);
        assertEquals("Reference id should match the value that was set",
                     expectedId, jsonValue.getReferenceId());

        // Change the reference id to another value and verify again.
        Long anotherId = 42L;
        refIdField.set(jsonValue, anotherId);
        assertEquals("Reference id should reflect the updated value",
                     anotherId, jsonValue.getReferenceId());
    }
}
