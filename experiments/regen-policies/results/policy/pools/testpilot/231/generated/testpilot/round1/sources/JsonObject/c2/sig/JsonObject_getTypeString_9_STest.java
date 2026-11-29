package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_getTypeString_9_STest {

    @Test
    public void testGetTypeString() throws Exception {
        // Create a fresh JsonObject – by default the type string should be null.
        JsonObject jsonObject = new JsonObject();
        assertNull("Default type string should be null", jsonObject.getTypeString());

        // Use reflection to inject a known type string into the private field.
        Field typeStringField = JsonObject.class.getDeclaredField("typeString");
        typeStringField.setAccessible(true);
        String expectedType = "com.example.MyClass";
        typeStringField.set(jsonObject, expectedType);

        // Verify that getTypeString() now returns the injected value.
        assertEquals("The injected type string should be returned", expectedType, jsonObject.getTypeString());
    }
}
