package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setId_16_SBTest {

    @Test
    public void testSetId() {
        // Create a minimal concrete instance of the abstract JsonValue
        JsonValue jsonValue = new JsonValue() {
            @Override
            public void write(JsonWriter writer) {
                // No‑op implementation – we only need the object to exist for the test
            }
        };

        // Act: set the id to a known value
        long expectedId = 123456789L;
        jsonValue.setId(expectedId);

        // Assert: the internal id field reflects the value we set
        // In json-io the 'id' field is public, so we can read it directly.
        assertEquals("JsonValue#setId should store the supplied id", expectedId, jsonValue.id);
    }
}
