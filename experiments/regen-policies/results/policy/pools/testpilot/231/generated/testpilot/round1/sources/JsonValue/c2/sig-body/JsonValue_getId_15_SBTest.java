package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_getId_15_SBTest {

    @Test
    public void testGetId() throws Exception {
        // Create a JsonValue instance using the default constructor.
        JsonValue jsonValue = new JsonValue();

        // By default the internal id field should be 0 (the primitive default).
        assertEquals("Default id should be 0", 0L, jsonValue.getId());

        // Use reflection to set the private 'id' field to a known value.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long expectedId = 987654321L;
        idField.setLong(jsonValue, expectedId);

        // Verify that getId() returns the value we injected.
        assertEquals("getId() should return the value set via reflection",
                     expectedId, jsonValue.getId());
    }
}
