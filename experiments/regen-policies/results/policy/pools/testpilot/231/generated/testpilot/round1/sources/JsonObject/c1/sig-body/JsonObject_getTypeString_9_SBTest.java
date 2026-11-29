package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getTypeString_9_SBTest {

    @Test
    public void testGetTypeString() throws Exception {
        // Create a fresh JsonObject – its typeString should be null by default.
        JsonObject jsonObject = new JsonObject();
        assertNull("typeString should be null for a newly created JsonObject", jsonObject.getTypeString());

        // Use reflection to set the private 'typeString' field to a known value.
        java.lang.reflect.Field typeStringField = JsonObject.class.getDeclaredField("typeString");
        typeStringField.setAccessible(true);
        String expected = "com.example.MyClass";
        typeStringField.set(jsonObject, expected);

        // Verify that getTypeString() returns the value we injected.
        assertEquals("getTypeString() should return the value set via reflection", expected, jsonObject.getTypeString());
    }
}
