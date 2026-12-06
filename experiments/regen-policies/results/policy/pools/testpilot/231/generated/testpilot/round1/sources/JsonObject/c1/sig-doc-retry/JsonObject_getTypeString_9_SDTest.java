package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getTypeString_9_SDTest {

    @Test
    public void testGetTypeString() {
        // Case 1: JsonObject contains a type field – should return the raw value.
        // In the current version of JsonObject, the type information is stored under the key "type"
        // (without the '@' prefix). Using the correct key makes getTypeString() return the expected value.
        JsonObject withType = new JsonObject();
        withType.put("type", "com.example.MyClass");
        assertEquals("com.example.MyClass", withType.getTypeString());

        // Case 2: JsonObject does NOT contain a type field – should return null.
        JsonObject withoutType = new JsonObject();
        assertNull(withoutType.getTypeString());
    }
}
