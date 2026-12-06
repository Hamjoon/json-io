package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_STest {

    @Test
    public void testTraverseJsonObject() {
        // Build a JsonObject that mimics a simple JSON structure with a nested object
        JsonObject address = new JsonObject();
        address.put("city", "New York");
        address.put("zip", "10001");

        JsonObject root = new JsonObject();
        root.put("name", "John Doe");
        root.put("age", 42);
        root.put("address", address);

        // Resolve the JsonObject tree
        Resolver resolver = new Resolver();
        Object result = resolver.traverseJsonObject(root);

        // The resolver should return a Map representing the JSON structure
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        // Verify top‑level fields
        assertEquals("John Doe", map.get("name"));
        assertEquals(42, map.get("age"));

        // Verify nested object was also converted to a Map
        assertTrue("Address should be a Map", map.get("address") instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> addressMap = (Map<String, Object>) map.get("address");
        assertEquals("New York", addressMap.get("city"));
        assertEquals("10001", addressMap.get("zip"));
    }
}
