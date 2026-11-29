package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Type;
import java.io.IOException;

/**
 * Tests for {@link JsonValue#setType(Type)}.
 */
public class JsonValue_setType_12_STest {

    @Test
    public void testSetType() {
        // Arrange: create a concrete JsonValue instance (JsonValue is abstract) and a Type to set.
        JsonValue jsonValue = new JsonValue() {
            // Minimal implementations of the abstract methods required by JsonValue.
            @Override
            public void write(JsonWriter writer, Object value) throws IOException {
                // No‑op for testing purposes.
            }

            @Override
            public Object read(JsonReader reader, Type type) throws IOException {
                // Return null – the actual value is irrelevant for this test.
                return null;
            }
        };

        Type expectedType = String.class;

        // Act: set the type on the JsonValue.
        jsonValue.setType(expectedType);

        // Assert: the type stored inside JsonValue matches the one we set.
        assertEquals("The type should be set to String.class", expectedType, jsonValue.getType());

        // Additional check: setting the type to null should clear the stored type.
        jsonValue.setType(null);
        assertNull("The type should be null after setting null", jsonValue.getType());
    }
}
