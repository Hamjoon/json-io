package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getId_15_STest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * required only to exercise the {@code getId()} method.
     */
    private static class TestJsonValue extends JsonValue {
        public TestJsonValue(Object value, long id) {
            super(value, id);
        }

        @Override
        public JsonType getJsonType() {
            // The actual type is irrelevant for this test.
            return JsonType.NULL;
        }

        @Override
        public Object getValue() {
            // The actual value is irrelevant for this test.
            return null;
        }
    }

    @Test
    public void testGetId() {
        // Arrange: create a concrete JsonValue with a known id.
        JsonValue jsonValue = new TestJsonValue(null, 12345L);

        // Act: retrieve the id via the getter.
        long actualId = jsonValue.getId();

        // Assert: the returned id must match the one supplied to the constructor.
        assertEquals("JsonValue#getId() should return the id supplied at construction",
                     12345L, actualId);
    }
}
