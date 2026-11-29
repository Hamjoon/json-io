package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_getId_15_SBTest {

    @Test
    public void testGetId() throws Exception {
        // Arrange: create an instance of JsonValue and set its private 'id' field via reflection
        JsonValue jsonValue = new JsonValue();
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long expectedId = 123456789L;
        idField.setLong(jsonValue, expectedId);

        // Act: invoke the method under test
        long actualId = jsonValue.getId();

        // Assert: verify that the returned id matches the value we set
        assertEquals("JsonValue#getId() should return the value of the private 'id' field",
                     expectedId, actualId);
    }
}
