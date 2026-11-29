package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getTypeString_9_STest {

    @Test
    public void testGetTypeString() {
        // Case 1: default JsonObject should have a null type string
        JsonObject defaultObj = new JsonObject();
        assertNull("Expected type string to be null for a newly created JsonObject", defaultObj.getTypeString());

        // Case 2: after setting a type, getTypeString should return the exact value supplied
        JsonObject typedObj = new JsonObject();
        String expectedType = "com.example.MyClass";
        typedObj.setType(expectedType);
        assertEquals("The type string returned does not match the one that was set", expectedType, typedObj.getTypeString());

        // Case 3: setting the type to an empty string should be reflected as such
        JsonObject emptyTypeObj = new JsonObject();
        emptyTypeObj.setType("");
        assertEquals("Empty type string should be returned unchanged", "", emptyTypeObj.getTypeString());
    }
}
