package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setId_16_STest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue} class.
     * Only the abstract accessor/mutator methods are implemented; the rest of
     * the behaviour (including {@code setId}/{@code getId}) is inherited from
     * the base class.
     */
    private static final class SimpleJsonValue extends JsonValue {
        private Object value;
        private Class<?> type;
        private boolean reference;

        SimpleJsonValue(Object payload) {
            super(payload);
            this.value = payload;
            this.type = payload == null ? null : payload.getClass();
        }

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public void setValue(Object v) {
            this.value = v;
        }

        @Override
        public Class<?> getType() {
            return type;
        }

        @Override
        public void setType(Class<?> t) {
            this.type = t;
        }

        @Override
        public boolean isReference() {
            return reference;
        }

        @Override
        public void setReference(boolean r) {
            this.reference = r;
        }
    }

    @Test
    public void testSetId() {
        // Arrange: create a JsonValue instance with a simple payload
        JsonValue jsonValue = new SimpleJsonValue("payload");

        // Act: set a specific id
        long expectedId = 123456789L;
        jsonValue.setId(expectedId);

        // Assert: the id stored inside the JsonValue matches the one we set
        assertEquals("JsonValue should return the id that was set via setId()", expectedId, jsonValue.getId());
    }
}
