package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_getCol_2_SBTest {

    @Test
    public void testGetCol() throws Exception {
        // Create an instance of JsonValue (the class has a no‑arg constructor in json‑io)
        JsonValue jsonValue = new JsonValue();

        // Use reflection to set the private 'col' field to a known value
        Field colField = JsonValue.class.getDeclaredField("col");
        colField.setAccessible(true);
        colField.setInt(jsonValue, 123);

        // Verify that getCol() returns the value we set
        assertEquals("getCol() should return the value stored in the private 'col' field",
                     123, jsonValue.getCol());

        // Also verify the default value when the field is not explicitly set (should be 0)
        JsonValue defaultJsonValue = new JsonValue();
        assertEquals("Default column should be 0 when not set",
                     0, defaultJsonValue.getCol());
    }
}
