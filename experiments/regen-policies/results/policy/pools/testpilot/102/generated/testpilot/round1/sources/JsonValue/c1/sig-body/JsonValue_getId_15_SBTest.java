package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getId()}.
 */
public class JsonValue_getId_15_SBTest {

    @Test
    public void testGetId() throws Exception {
        // Create an instance of JsonValue using the no‑arg constructor (may be private)
        JsonValue jsonValue = JsonValue.class.getDeclaredConstructor().newInstance();

        // Set the private 'id' field to a known value via reflection
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long expectedId = 123456789L;
        idField.setLong(jsonValue, expectedId);

        // Verify that getId() returns the value we set
        assertEquals("JsonValue#getId() should return the value stored in the private id field",
                     expectedId, jsonValue.getId());
    }
}
