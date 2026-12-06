package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that {@link JsonValue#getReferenceId()} correctly returns the value stored in the
 * private {@code refId} field.  Because {@code JsonValue} is abstract we create a minimal
 * concrete subclass for the purpose of the test.
 */
public class JsonValue_getReferenceId_4_SBTest {

    /**
     * Simple concrete implementation of {@link JsonValue} that satisfies the abstract
     * contract.  The actual value and type are irrelevant for this test – we only need
     * an instantiable object.
     */
    private static final class DummyJsonValue extends JsonValue {
        @Override
        public Object getValue() {
            return null;
        }

        @Override
        public JsonType getJsonType() {
            // Any valid JsonType works; OBJECT is a safe default.
            return JsonType.OBJECT;
        }
    }

    @Test
    public void testGetReferenceId() throws Exception {
        // Create a JsonValue instance using the concrete dummy subclass
        JsonValue jsonValue = new DummyJsonValue();

        // By default the reference id should be null
        assertNull("Reference ID should be null when not set", jsonValue.getReferenceId());

        // Use reflection to set the private 'refId' field to a known value
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        Long expectedId = 123L;
        refIdField.set(jsonValue, expectedId);

        // Verify that getReferenceId returns the value we set
        assertEquals("Reference ID should match the value set via reflection",
                     expectedId, jsonValue.getReferenceId());
    }
}
