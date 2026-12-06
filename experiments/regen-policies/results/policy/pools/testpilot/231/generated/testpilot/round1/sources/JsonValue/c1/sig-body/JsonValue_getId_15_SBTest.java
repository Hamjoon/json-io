package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_getId_15_SBTest {

    @Test
    public void testGetId() throws Exception {
        // Arrange: create a JsonValue instance (using the default constructor)
        JsonValue jsonValue = new JsonValue();

        // Use reflection to set the private 'id' field to a known value
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long expectedId = 123456789L;
        idField.setLong(jsonValue, expectedId);

        // Act: retrieve the id via the public getter
        long actualId = jsonValue.getId();

        // Assert: the getter should return the value we set
        assertEquals("JsonValue#getId() should return the value of the private id field", expectedId, actualId);
    }
}
