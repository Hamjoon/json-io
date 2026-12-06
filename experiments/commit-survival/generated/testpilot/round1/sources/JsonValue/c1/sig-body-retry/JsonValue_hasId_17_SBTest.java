package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link JsonValue#hasId()}.
 *
 * The original test tried to instantiate {@code JsonValue} directly, but the class is abstract.
 * This version defines a minimal concrete subclass that satisfies the abstract contract,
 * allowing us to set the private {@code id} field via reflection and verify the behaviour
 * of {@code hasId()}.
 */
public class JsonValue_hasId_17_SBTest {

    /** Minimal concrete implementation of the abstract {@link JsonValue}. */
    private static class TestJsonValue extends JsonValue {
        @Override
        public void writeJson(JsonWriter writer) {
            // No‑op – not needed for the hasId test
        }

        @Override
        public Object getValue() {
            // Return a dummy value; not used in this test
            return null;
        }
    }

    @Test
    public void testHasId() throws Exception {
        // Create an instance of the concrete subclass
        JsonValue jsonValue = new TestJsonValue();

        // Access the private 'id' field
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // id > 0 should return true
        idField.setLong(jsonValue, 1L);
        assertTrue("hasId() should return true when id is positive", jsonValue.hasId());

        // id == 0 should return false
        idField.setLong(jsonValue, 0L);
        assertFalse("hasId() should return false when id is zero", jsonValue.hasId());

        // id < 0 should also return false
        idField.setLong(jsonValue, -5L);
        assertFalse("hasId() should return false when id is negative", jsonValue.hasId());
    }
}
