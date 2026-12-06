package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setId_16_SBTest {

    @Test
    public void testSetId() {
        // Arrange: create a concrete JsonValue instance via an anonymous subclass
        JsonValue jsonValue = new JsonValue() {
            @Override
            public void write(JsonWriter writer) {
                // No‑op implementation for testing purposes
            }
        };

        // Act: set a specific id
        long expectedId = 987654321L;
        jsonValue.setId(expectedId);

        // Assert: the id field should now contain the value we set.
        // JsonValue exposes the id field publicly, so we can read it directly.
        assertEquals("JsonValue#setId should store the supplied id", expectedId, jsonValue.id);
    }
}
