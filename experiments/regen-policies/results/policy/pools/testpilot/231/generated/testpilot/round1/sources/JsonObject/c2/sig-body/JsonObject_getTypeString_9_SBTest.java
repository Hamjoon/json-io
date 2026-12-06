package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getTypeString_9_SBTest {

    @Test
    public void testGetTypeString() {
        // Create a fresh JsonObject – the type string should be null by default.
        JsonObject jsonObject = new JsonObject();
        assertNull("Default typeString should be null", jsonObject.getTypeString());

        // Set a non‑null type string and verify the getter returns the same value.
        String expected = "com.example.MyClass";
        jsonObject.setTypeString(expected);
        assertEquals("Getter should return the value set via setTypeString()", expected, jsonObject.getTypeString());

        // Change the type string to an empty string and verify again.
        jsonObject.setTypeString("");
        assertEquals("Getter should handle empty strings correctly", "", jsonObject.getTypeString());
    }
}
