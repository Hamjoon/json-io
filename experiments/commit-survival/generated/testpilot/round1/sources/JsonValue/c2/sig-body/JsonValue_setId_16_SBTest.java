package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setId_16_SBTest {

    @Test
    public void testSetId() {
        // Arrange: create a JsonValue instance (the default constructor is public)
        JsonValue jsonValue = new JsonValue();

        // Act: set a specific id
        long expectedId = 987654321L;
        jsonValue.setId(expectedId);

        // Assert: the id field should now contain the value we set.
        // JsonValue exposes the id field publicly, so we can read it directly.
        assertEquals("JsonValue#setId should store the supplied id", expectedId, jsonValue.id);
    }
}
