package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Fixed test for {@link Resolver#traverseJsonObject(JsonObject)}.
 * <p>
 * The original test tried to instantiate {@code Resolver} directly, but
 * {@code Resolver} is abstract.  The fix creates an anonymous concrete
 * subclass that implements the abstract methods with minimal stub
 * implementations – the methods are never invoked by the test because
 * only {@code traverseJsonObject} is exercised.
 */
public class Resolver_traverseJsonObject_5_STest {

    @Test
    public void testTraverseJsonObject() {
        // Arrange: create a simple JsonObject with primitive values
        JsonObject root = new JsonObject();
        root.put("string", "value");
        root.put("int", 42);
        root.put("bool", true);

        // Act: invoke the method under test using a concrete Resolver instance
        Resolver resolver = new Resolver() {
            // The abstract methods are required only for compilation; they are
            // not used by this particular test.
            @Override
            public Object resolve(JsonObject jsonObject, JsonReader jsonReader) {
                // No custom resolution needed for this test.
                return null;
            }

            @Override
            public Class resolveClass(String className) {
                // Default to null – not needed for this test.
                return null;
            }

            @Override
            public Object resolveObject(Object obj, JsonReader jsonReader) {
                // Return the object unchanged.
                return obj;
            }
        };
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
