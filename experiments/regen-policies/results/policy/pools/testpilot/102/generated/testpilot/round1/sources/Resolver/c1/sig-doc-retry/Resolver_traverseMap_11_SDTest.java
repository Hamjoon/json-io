package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit test for the protected {@code Resolver#traverseMap(JsonObject)} method.
 * The test creates a simple JSON representation of a {@code java.util.HashMap},
 * invokes the method via a public wrapper, and then verifies that the internal
 * {@code objects} map of the {@code Resolver} contains the correctly materialised
 * Java {@code Map} instance.
 */
public class Resolver_traverseMap_11_SDTest {

    /**
     * A thin subclass that supplies the abstract members of {@link Resolver}
     * and exposes the protected {@code traverseMap} method as a public method
     * for testing purposes.
     */
    private static class TestResolver extends Resolver {
        public TestResolver() {
            // Resolver requires three arguments in its constructor.
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        // -----------------------------------------------------------------
        // Minimal implementations of the abstract methods required by Resolver
        // -----------------------------------------------------------------
        @Override
        protected Object resolveArray(Type type, List<Object> list) {
            // For the purpose of this test we simply return the list unchanged.
            return list;
        }

        @Override
        protected Object resolveObject(Type type, Map<String, Object> map) {
            // Return the map as‑is; the concrete type (HashMap) is not important for the test.
            return map;
        }

        // -----------------------------------------------------------------
        // Public wrapper around the protected method we want to test
        // -----------------------------------------------------------------
        public void publicTraverseMap(JsonObject jsonObj) {
            super.traverseMap(jsonObj);
        }
    }

    @Test
    public void testTraverseMap() throws Exception {
        // JSON that represents a HashMap with a single entry: {"key":"value"}
        // The json‑io format uses "@type" to indicate the concrete class and "@id" for object identity.
        String json = "{\"@type\":\"java.util.HashMap\",\"@id\":1,\"key\":\"value\"}";

        // Parse the JSON into a JsonObject (the internal representation used by Resolver)
        JsonObject jsonObj = JsonReader.readJsonObject(new StringReader(json));

        // Create the test resolver and invoke the protected method via the public wrapper
        TestResolver resolver = new TestResolver();
        resolver.publicTraverseMap(jsonObj);

        // Use reflection to obtain the private 'objects' field from Resolver.
        // This field maps object IDs (Integer) to the materialised Java objects.
        Field objectsField = Resolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> objectsMap = (Map<Integer, Object>) objectsField.get(resolver);

        // Verify that the map contains the entry with ID 1
        assertTrue("Resolver should contain an entry for @id 1", objectsMap.containsKey(1));

        // The value associated with ID 1 should be a java.util.Map with the expected entry.
        Object resolved = objectsMap.get(1);
        assertTrue("Resolved object should be a Map", resolved instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> resultMap = (Map<String, Object>) resolved;
        assertEquals("Map should contain exactly one entry", 1, resultMap.size());
        assertEquals("Map entry value should match JSON", "value", resultMap.get("key"));
    }
}
