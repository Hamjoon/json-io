package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_setTypeString_10_STest {

    @Test
    public void testSetTypeString() {
        // Arrange: create a JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Act: set a non‑null type string
        String expectedType = "com.example.MyClass";
        jsonObject.setTypeString(expectedType);

        // Assert: the getter should return the same value
        assertEquals("The type string should be stored correctly", expectedType, jsonObject.getTypeString());

        // Act: set the type string to null
        jsonObject.setTypeString(null);

        // Assert: the getter should now return null
        assertNull("The type string should be null after setting null", jsonObject.getTypeString());
    }
}
