package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for the protected {@code Resolver.traverseMap(JsonObject)} method.
 * The test creates a concrete subclass that exposes the protected method as public,
 * invokes it with a simple {@code JsonObject}, and verifies that the map contents
 * remain unchanged (i.e., the method does not corrupt the data or throw an exception).
 */
public class Resolver_traverseMap_11_STest {

    /**
     * Simple concrete subclass of {@link Resolver} that makes {@code traverseMap}
     * publicly accessible for testing.
     */
    private static class TestResolver extends Resolver {
        @Override
        public void traverseMap(JsonObject jsonObj) {
            super.traverseMap(jsonObj);
        }
    }

    @Test
    public void testTraverseMap() {
        // Arrange: create a JsonObject with a few entries.
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "Alice");
        jsonObj.put("age", 30);
        jsonObj.put("active", true);

        // Act: invoke the protected method via the public wrapper.
        TestResolver resolver = new TestResolver();
        resolver.traverseMap(jsonObj);

        // Assert: the JsonObject should still contain the original entries unchanged.
        assertEquals("Alice", jsonObj.get("name"));
        assertEquals(30, jsonObj.get("age"));
        assertEquals(true, jsonObj.get("active"));
        // Also verify that the size of the map is unchanged.
        assertEquals(3, jsonObj.size());
    }
}
