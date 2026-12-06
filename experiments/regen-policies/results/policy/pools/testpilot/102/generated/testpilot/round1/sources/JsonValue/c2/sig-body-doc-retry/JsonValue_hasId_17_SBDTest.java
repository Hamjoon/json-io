package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_hasId_17_SBDTest {

    /**
     * Concrete implementation of the abstract {@link JsonValue} class
     * used solely for testing the {@code hasId()} method.
     */
    private static class ConcreteJsonValue extends JsonValue {
        public ConcreteJsonValue(String type) {
            super(type);
        }

        @Override
        public Object getValue() {
            return null; // not needed for this test
        }

        @Override
        public void setValue(Object value) {
            // no‑op – not needed for this test
        }
    }

    @Test
    public void testHasId() {
        // JsonValue created with default constructor should have id = -1 (no id)
        JsonValue defaultValue = new ConcreteJsonValue("default");
        assertFalse("Default JsonValue should not have a valid id (id = -1)", defaultValue.hasId());

        // Manually set id to 0 – still not a valid id
        defaultValue.id = 0L;
        assertFalse("JsonValue with id = 0 should not be considered to have a valid id", defaultValue.hasId());

        // Set id to a positive number – now hasId() must return true
        defaultValue.id = 1L;
        assertTrue("JsonValue with id = 1 should be considered to have a valid id", defaultValue.hasId());

        // Additional sanity check with a larger positive id
        defaultValue.id = 123456789L;
        assertTrue("JsonValue with a large positive id should still be considered to have a valid id", defaultValue.hasId());
    }
}
