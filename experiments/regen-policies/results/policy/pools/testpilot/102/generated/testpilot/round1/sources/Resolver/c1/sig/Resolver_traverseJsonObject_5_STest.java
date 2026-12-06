package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_STest {

    @Test
    public void testTraverseJsonObject() {
        // Build a JSON object graph with an $id and a $ref
        JsonObject child = new JsonObject();
        child.put("$id", "1");
        child.put("x", 42);

        JsonObject ref = new JsonObject();
        ref.put("$ref", "1");

        JsonObject root = new JsonObject();
        root.put("first", child);
        root.put("second", ref);
        root.put("plain", "value");

        // Resolve the graph
        Resolver resolver = new Resolver();
        @SuppressWarnings("unchecked")
        Map<String, Object> result = resolver.traverseJsonObject(root);

        // Verify that the plain field is unchanged
        assertEquals("value", result.get("plain"));

        // Verify that the $id object is present and contains its data
        Object firstObj = result.get("first");
        assertTrue(firstObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> firstMap = (Map<String, Object>) firstObj;
        assertEquals(42, firstMap.get("x"));

        // Verify that the $ref was replaced with the same instance as the $id object
        Object secondObj = result.get("second");
        assertSame(firstObj, secondObj);
    }
}
