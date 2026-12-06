package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonObject#get(Object)}.
 */
public class JsonObject_get_22_STest {

    @Test
    public void testGet() {
        // Arrange: create a JsonObject and populate it with diverse values
        JsonObject json = new JsonObject();
        Integer intValue = 42;
        String stringValue = "hello world";
        Object customObject = new Object();

        json.put("intKey", intValue);
        json.put("strKey", stringValue);
        json.put("objKey", customObject);

        // Act & Assert: retrieve values using the exact key objects
        assertEquals("Integer value should be returned for key \"intKey\"",
                     intValue, json.get("intKey"));
        assertEquals("String value should be returned for key \"strKey\"",
                     stringValue, json.get("strKey"));
        assertSame("The same object instance should be returned for key \"objKey\"",
                   customObject, json.get("objKey"));

        // Act & Assert: retrieve using a different but equal key instance
        assertEquals("Key equality should work with a new String instance",
                     intValue, json.get(new String("intKey")));

        // Act & Assert: non‑existent key should return null
        assertNull("Non‑existent key should return null", json.get("missingKey"));

        // Act & Assert: null key handling – JsonObject behaves like a Map,
        // so a null key is allowed and should return null when not present
        assertNull("Null key should return null when not present", json.get(null));

        // Populate a null key and verify retrieval
        json.put(null, "nullKeyValue");
        assertEquals("Value associated with null key should be returned",
                     "nullKeyValue", json.get(null));
    }
}
