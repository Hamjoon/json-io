package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.io.IOException;

/**
 * Test that the {@code setId} method correctly updates the private {@code id} field of a {@link JsonValue}
 * instance. Because {@link JsonValue} is abstract we provide a minimal concrete subclass that implements the
 * required abstract method.
 */
public class JsonValue_setId_16_STest {

    /** Minimal concrete implementation of {@link JsonValue} for testing purposes. */
    private static class TestJsonValue extends JsonValue {
        @Override
        public void writeJson(JsonWriter writer, Map<String, Object> refMap) throws IOException {
            // No‑op: we only need an instance to test {@code setId}.
        }
    }

    @Test
    public void testSetId() throws Exception {
        // Arrange: create a concrete JsonValue instance.
        JsonValue jsonValue = new TestJsonValue();

        // Act: set the id to a known value.
        jsonValue.setId(42L);

        // Assert: the private field "id" now holds the value we set.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long storedId = (Long) idField.get(jsonValue);
        assertEquals(42L, storedId);

        // Act again: change the id to a different value.
        jsonValue.setId(100L);

        // Assert: the field reflects the new value.
        long updatedId = (Long) idField.get(jsonValue);
        assertEquals(100L, updatedId);
    }
}
