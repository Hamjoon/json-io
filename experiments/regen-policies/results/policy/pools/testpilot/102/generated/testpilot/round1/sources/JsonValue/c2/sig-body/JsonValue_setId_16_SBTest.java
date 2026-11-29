package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setId_16_SBTest {

    @Test
    public void testSetId() {
        // Arrange: create a fresh JsonValue instance
        JsonValue jsonValue = new JsonValue();

        // Act: set the id to a known value
        long expectedId = 123456789L;
        jsonValue.setId(expectedId);

        // Assert: the internal id field reflects the value we set
        // In json-io the 'id' field is public, so we can read it directly.
        assertEquals("JsonValue#setId should store the supplied id", expectedId, jsonValue.id);
    }
}
