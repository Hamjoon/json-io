package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_STest {

    @Test
    public void testTraverseJsonObject() {
        // Build a simple JsonObject that does not contain any @type information.
        // The Resolver should convert it into a plain java.util.Map.
        JsonObject json = new JsonObject();
        json.put("name", "Bob");
        json.put("age", 30);
        json.put("active", true);

        // Resolver is abstract – create an anonymous concrete implementation
        Resolver resolver = new Resolver() {
            @Override
            public Object resolveClass(Class<?> clazz, Object obj) {
                // No special handling – just return the supplied object
                return obj;
            }

            @Override
            public Class<?> resolveClass(String className) {
                // Resolve class names using the default class‑loader
                try {
                    return Class.forName(className);
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }
            }
        };

        // The generic return type is Object; we expect a Map for a plain JSON object.
        Object result = resolver.traverseJsonObject(json);

        // Verify that the result is a Map and contains the expected entries.
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        // The map should contain the same key/value pairs as the original JsonObject.
        assertEquals("Bob", map.get("name"));
        // JsonReader parses numbers as Long by default, so we compare with Long.
        assertEquals(30L, map.get("age"));
        assertEquals(Boolean.TRUE, map.get("active"));

        // Ensure that the returned Map is a different instance from the JsonObject.
        assertNotSame("Returned map should not be the same instance as the JsonObject", json, map);
    }
}
