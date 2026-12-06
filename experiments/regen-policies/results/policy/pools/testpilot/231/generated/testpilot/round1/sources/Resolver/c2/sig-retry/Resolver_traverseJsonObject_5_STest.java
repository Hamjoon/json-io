package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link Resolver#traverseJsonObject(JsonObject)}.
 */
public class Resolver_traverseJsonObject_5_STest {

    @Test
    public void testTraverseJsonObject() {
        // Arrange: create a simple JsonObject that mimics a JSON map {"name":"test"}
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "test");

        // Act: invoke the method under test using an anonymous concrete Resolver
        Resolver resolver = new Resolver() { };
        Object result = resolver.traverseJsonObject(jsonObj);

        // Assert: the result should be a Map containing the same entry
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        assertEquals("Map should contain the expected key", "test", map.get("name"));
    }
}
