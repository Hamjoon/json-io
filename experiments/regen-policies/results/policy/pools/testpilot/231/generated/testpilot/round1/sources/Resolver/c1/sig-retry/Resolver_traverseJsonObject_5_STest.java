package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_STest {

    @Test
    public void testTraverseJsonObject() {
        // Build a JsonObject graph with a self‑reference using @id / @ref semantics
        JsonObject root = new JsonObject();
        root.put("@id", 1);
        root.put("value", "root");

        JsonObject child = new JsonObject();
        child.put("@ref", 1);               // reference back to root
        root.put("next", child);

        // Resolve the graph using an anonymous concrete Resolver (Resolver is abstract)
        Resolver resolver = new Resolver() {
            // No additional behavior required for this test
        };
        Object result = resolver.traverseJsonObject(root);

        // The resolver should return a Map (the concrete representation of the JSON object)
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        // The 'next' entry should resolve to the same Map instance as the root
        assertSame("The 'next' reference should resolve to the root map", map, map.get("next"));
        // Verify that the original value is still present
        assertEquals("root", map.get("value"));
    }
}
