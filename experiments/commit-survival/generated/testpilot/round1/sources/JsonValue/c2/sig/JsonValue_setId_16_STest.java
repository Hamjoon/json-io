package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setId(long)}.
 */
public class JsonValue_setId_16_STest {

    @Test
    public void testSetId() throws Exception {
        // Arrange: create a JsonValue instance (using the default constructor)
        JsonValue jsonValue = new JsonValue();

        // Act: set the id to a known value
        long expectedId = 123456789L;
        jsonValue.setId(expectedId);

        // Assert: the private field "id" should now contain the expected value.
        // Use reflection because JsonValue does not expose a public getter for the id.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        Object actual = idField.get(jsonValue);
        assertTrue("The id field should be of type Long or long", actual instanceof Long || actual instanceof Integer);
        long actualId = ((Number) actual).longValue();
        assertEquals("JsonValue#setId should store the supplied id", expectedId, actualId);
    }
}
