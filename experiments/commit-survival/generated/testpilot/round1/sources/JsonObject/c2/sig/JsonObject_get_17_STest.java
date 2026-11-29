package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonObject#get(Object)}.
 */
public class JsonObject_get_17_STest {

    @Test
    public void testGet() {
        // Arrange: create a JsonObject and populate it with several entries
        JsonObject json = new JsonObject();
        json.put("int", 42);
        json.put("string", "hello");
        json.put("nullValue", null);
        JsonObject nested = new JsonObject();
        nested.put("innerKey", "innerValue");
        json.put("nested", nested);

        // Act & Assert: verify that get returns the expected values
        assertEquals("Integer value should be returned unchanged", 42, json.get("int"));
        assertEquals("String value should be returned unchanged", "hello", json.get("string"));
        assertNull("Explicit null value should be returned as null", json.get("nullValue"));
        assertSame("Nested JsonObject should be returned as the same instance", nested, json.get("nested"));

        // Act & Assert: verify behavior for missing keys
        assertNull("Missing key should return null", json.get("missing"));
        assertNull("Key of wrong type (e.g., StringBuilder) should return null", json.get(new StringBuilder("int")));

        // Act & Assert: verify that the returned object can be used further
        JsonObject retrievedNested = (JsonObject) json.get("nested");
        assertEquals("Inner key of nested object should be accessible", "innerValue", retrievedNested.get("innerKey"));
    }
}
