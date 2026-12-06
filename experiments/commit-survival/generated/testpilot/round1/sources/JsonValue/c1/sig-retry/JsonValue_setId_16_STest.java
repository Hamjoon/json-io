package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setId(long)}.
 */
public class JsonValue_setId_16_STest {

    @Test
    public void testSetId() throws Exception {
        // Arrange: create a concrete JsonValue instance (JsonObject is a concrete subclass)
        JsonValue jsonValue = new JsonObject();

        // Act: set the id to a known value
        long expectedId = 123456789L;
        jsonValue.setId(expectedId);

        // Assert: the private field "id" should now contain the expected value.
        // Use reflection because JsonValue does not expose a public getter for the id.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long actualId = (Long) idField.get(jsonValue);
        assertEquals("JsonValue#setId should store the provided id", expectedId, actualId);
    }
}
