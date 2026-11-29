package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getReferenceId()}.
 */
public class JsonValue_getReferenceId_4_SBTest {

    @Test
    public void testGetReferenceId() throws Exception {
        // Create an anonymous concrete subclass of the abstract JsonValue
        JsonValue jsonValue = new JsonValue() {
            @Override
            public void writeJson(JsonWriter writer) {
                // No‑op for test purposes
            }

            @Override
            public JsonValueType getValueType() {
                // Return null – the value type is irrelevant for this test
                return null;
            }
        };

        // Access the private 'refId' field via reflection
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);

        // 1. Verify that a non‑null reference id is returned correctly
        Long expectedId = 123L;
        refIdField.set(jsonValue, expectedId);
        Long actualId = jsonValue.getReferenceId();
        assertEquals("The returned reference id should match the value set via reflection.", expectedId, actualId);

        // 2. Verify that a null reference id is handled correctly
        refIdField.set(jsonValue, null);
        assertNull("The returned reference id should be null when the internal field is null.", jsonValue.getReferenceId());
    }
}
