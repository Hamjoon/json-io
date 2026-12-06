package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getTypeString_9_SDTest {

    @Test
    public void testGetTypeString() {
        // Case 1: JsonObject contains a raw @type field
        JsonObject withType = new JsonObject();
        String expectedType = "com.example.MyClass";
        withType.put("@type", expectedType);
        assertEquals("The type string should be the raw value of the @type field",
                     expectedType, withType.getTypeString());

        // Case 2: JsonObject does NOT contain a @type field
        JsonObject withoutType = new JsonObject();
        assertNull("When no @type field is present, getTypeString() should return null",
                   withoutType.getTypeString());
    }
}
