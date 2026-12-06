package com.cedarsoftware.io;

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
        Object actual = idField.get(jsonValue);

        // The field is a primitive long, so reflection returns a Long wrapper.
        assertTrue("The id field should be of type Long", actual instanceof Long);
        long actualId = ((Number) actual).longValue();

        assertEquals("JsonValue#setId should store the supplied id", expectedId, actualId);
    }
}
