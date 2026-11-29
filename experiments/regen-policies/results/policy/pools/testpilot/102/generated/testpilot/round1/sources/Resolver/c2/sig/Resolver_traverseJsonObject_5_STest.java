package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class Resolver_traverseJsonObject_5_STest {

    @Test
    public void testTraverseJsonObject() {
        // Arrange: create a simple JsonObject with primitive values
        JsonObject root = new JsonObject();
        root.put("string", "value");
        root.put("int", 42);
        root.put("bool", true);

        // Act: invoke the method under test
        Resolver resolver = new Resolver();
        Object result = resolver.traverseJsonObject(root);

        // Assert: the result should be a Map containing the same entries
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        assertEquals("value", map.get("string"));
        assertEquals(42, map.get("int"));
        assertEquals(true, map.get("bool"));
    }
}
