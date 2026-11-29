package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_setId_16_STest {

    @Test
    public void testSetId() throws Exception {
        // Arrange: create a JsonValue instance (uses the default constructor)
        JsonValue jsonValue = new JsonValue();

        // Act: set the id to a known value
        jsonValue.setId(42L);

        // Assert: the private field "id" now holds the value we set
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long storedId = (Long) idField.get(jsonValue);
        assertEquals(42L, storedId);

        // Act again: change the id to a different value
        jsonValue.setId(100L);

        // Assert: the field reflects the new value
        long updatedId = (Long) idField.get(jsonValue);
        assertEquals(100L, updatedId);
    }
}
