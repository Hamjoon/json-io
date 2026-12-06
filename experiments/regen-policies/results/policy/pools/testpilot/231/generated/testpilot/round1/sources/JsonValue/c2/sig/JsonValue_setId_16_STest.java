package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setId_16_STest {

    @Test
    public void testSetId() {
        // Arrange: create a JsonValue instance with a simple payload
        JsonValue jsonValue = new JsonValue("payload");

        // Act: set a specific id
        long expectedId = 123456789L;
        jsonValue.setId(expectedId);

        // Assert: the id stored inside the JsonValue matches the one we set
        assertEquals("JsonValue should return the id that was set via setId()", expectedId, jsonValue.getId());
    }
}
