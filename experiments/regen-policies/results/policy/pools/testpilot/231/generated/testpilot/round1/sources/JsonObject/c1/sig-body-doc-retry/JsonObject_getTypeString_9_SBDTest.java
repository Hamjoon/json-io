package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonObject#getTypeString()}.
 */
public class JsonObject_getTypeString_9_SBDTest {

    @Test
    public void testGetTypeString() {
        // Case 1: the JSON object contains an "@type" entry – the raw value should be returned.
        JsonObject jsonObjectWithType = new JsonObject();
        jsonObjectWithType.put("@type", "com.example.MyClass");
        assertEquals("com.example.MyClass", jsonObjectWithType.getTypeString());

        // Case 2: the JSON object does NOT contain an "@type" entry – the method should return null.
        JsonObject jsonObjectWithoutType = new JsonObject();
        assertNull(jsonObjectWithoutType.getTypeString());
    }
}
