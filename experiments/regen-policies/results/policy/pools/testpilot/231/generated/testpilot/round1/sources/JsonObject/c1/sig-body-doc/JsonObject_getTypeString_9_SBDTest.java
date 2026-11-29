package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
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
        Map<String, Object> withType = new HashMap<>();
        withType.put("@type", "com.example.MyClass");
        JsonObject jsonObjectWithType = new JsonObject(withType);
        assertEquals("com.example.MyClass", jsonObjectWithType.getTypeString());

        // Case 2: the JSON object does NOT contain an "@type" entry – the method should return null.
        Map<String, Object> withoutType = new HashMap<>();
        JsonObject jsonObjectWithoutType = new JsonObject(withoutType);
        assertNull(jsonObjectWithoutType.getTypeString());
    }
}
