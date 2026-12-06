package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonValue#hasId()}.
 */
public class JsonValue_hasId_17_STest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * used only for testing the {@code hasId()} behaviour.
     */
    private static class TestJsonValue extends JsonValue {
        TestJsonValue(Object value) {
            super(value);
        }

        @Override
        public void write(JsonWriter writer) throws IOException {
            // No‑op – not needed for this test
        }
    }

    @Test
    public void testHasId() {
        // JsonValue without an id should report false
        JsonValue withoutId = new TestJsonValue(null);
        assertFalse("hasId() should be false when id is not set", withoutId.hasId());

        // JsonValue with an id should report true
        JsonValue withId = new TestJsonValue(null);
        try {
            Field idField = JsonValue.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(withId, 123L);   // any non‑null Long value
        } catch (Exception e) {
            fail("Unable to set private id field via reflection: " + e);
        }

        assertTrue("hasId() should be true when id is set", withId.hasId());
    }
}
