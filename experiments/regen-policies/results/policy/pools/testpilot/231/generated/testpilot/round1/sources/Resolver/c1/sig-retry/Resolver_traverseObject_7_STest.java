package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for the protected Resolver.traverseObject(JsonObject) method.
 */
public class Resolver_traverseObject_7_STest {

    @Test
    public void testTraverseObject() throws Exception {
        // Arrange: create a simple JsonObject with a primitive field and a nested JsonObject
        JsonObject inner = new JsonObject();
        inner.put("innerKey", "innerValue");

        JsonObject outer = new JsonObject();
        outer.put("name", "testName");
        outer.put("nested", inner);

        // Create a concrete Resolver instance via an anonymous subclass.
        // Only the abstract methods are overridden with no‑op implementations,
        // because this test only needs to exercise traverseObject().
        Resolver resolver = new Resolver() {
            @Override
            public Class resolveClass(String className) {
                // No custom class resolution needed for this test.
                return null;
            }

            @Override
            public Object resolveObject(JsonObject jsonObject) {
                // No custom object resolution needed for this test.
                return null;
            }

            @Override
            public String resolveClassName(Object obj) {
                // No custom class name resolution needed for this test.
                return null;
            }
        };

        // Use reflection to access the protected traverseObject method
        Method traverseMethod = Resolver.class.getDeclaredMethod("traverseObject", JsonObject.class);
        traverseMethod.setAccessible(true);

        // Act: invoke the method
        traverseMethod.invoke(resolver, outer);

        // Assert: the original structure is unchanged after traversal
        assertTrue("Outer JsonObject should still contain key 'name'", outer.containsKey("name"));
        assertEquals("Value for 'name' should remain unchanged", "testName", outer.get("name"));

        assertTrue("Outer JsonObject should still contain key 'nested'", outer.containsKey("nested"));
        Object nestedObj = outer.get("nested");
        assertTrue("Nested object should be a JsonObject", nestedObj instanceof JsonObject);

        JsonObject nested = (JsonObject) nestedObj;
        assertTrue("Nested JsonObject should contain key 'innerKey'", nested.containsKey("innerKey"));
        assertEquals("Value for 'innerKey' should remain unchanged", "innerValue", nested.get("innerKey"));
    }
}
