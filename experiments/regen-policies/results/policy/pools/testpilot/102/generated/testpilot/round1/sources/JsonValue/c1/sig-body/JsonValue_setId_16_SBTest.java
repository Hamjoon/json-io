package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_setId_16_SBTest {

    @Test
    public void testSetId() throws Exception {
        // Arrange
        JsonValue jsonValue = new JsonValue();
        long expectedId = 123456789L;

        // Act
        jsonValue.setId(expectedId);

        // Assert – use reflection to read the private 'id' field
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long actualId = idField.getLong(jsonValue);

        assertEquals("The id field should be set to the value passed to setId()", expectedId, actualId);
    }
}
