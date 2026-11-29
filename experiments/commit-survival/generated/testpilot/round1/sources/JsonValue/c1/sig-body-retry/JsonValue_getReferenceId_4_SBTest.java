package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link JsonValue#getReferenceId()}.
 * <p>
 * The original test failed because {@code JsonValue} is abstract and cannot be instantiated
 * directly.  This version provides a minimal concrete subclass that implements the abstract
 * {@code writeJson} methods with no‑op bodies, allowing the test to create an instance and
 * verify the behaviour of {@code getReferenceId()} via reflection.
 */
public class JsonValue_getReferenceId_4_SBTest {

    /** Minimal concrete implementation of the abstract {@link JsonValue}. */
    private static class TestJsonValue extends JsonValue {
        @Override
        public void writeJson(JsonWriter writer) {
            // no‑op for testing
        }

        @Override
        public void writeJson(JsonWriter writer, boolean isMapKey) {
            // no‑op for testing
        }
    }

    @Test
    public void testGetReferenceId() throws Exception {
        // Create an instance of the concrete subclass
        JsonValue jsonValue = new TestJsonValue();

        // Access the private 'refId' field via reflection
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);

        // Set a non‑null reference id and verify the getter returns it
        Long expectedId = 123L;
        refIdField.set(jsonValue, expectedId);
        assertEquals("The reference id should match the value set via reflection",
                     expectedId, jsonValue.getReferenceId());

        // Set the reference id to null and verify the getter returns null
        refIdField.set(jsonValue, null);
        assertNull("The reference id should be null when the internal field is null",
                   jsonValue.getReferenceId());
    }
}
