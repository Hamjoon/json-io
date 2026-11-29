package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link ObjectResolver#traverseCollection(JsonObject)}.
 * The test creates a simple {@code ArrayList} instance, registers it with the
 * {@code ObjectResolver}'s internal object map, builds a {@code JsonObject}
 * that represents a collection with two string values and invokes the protected
 * {@code traverseCollection} method via a public wrapper in a test subclass.
 * After traversal the original list must contain the two values in order.
 */
public class ObjectResolver_traverseCollection_4_SDTest {

    /**
     * Subclass that exposes the protected {@code traverseCollection} method.
     */
    private static class TestResolver extends ObjectResolver {
        public TestResolver() {
            // The real ObjectResolver constructor expects three arguments:
            // ReadOptions, ReferenceTracker and Converter.
            // Passing {@code null} for all of them is sufficient for this isolated test
            // because we never use the reader or other services.
            super(null, null, null);
        }

        /** Public wrapper to call the protected method. */
        public void callTraverseCollection(JsonObject json) {
            super.traverseCollection(json);
        }
    }

    @Test
    public void testTraverseCollection() throws Exception {
        // 1. Prepare the target collection and register it with the resolver.
        List<String> target = new ArrayList<>();
        TestResolver resolver = new TestResolver();

        // Use reflection to inject the collection into the resolver's private 'objects' map.
        Field objectsField = ObjectResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Long, Object> objectsMap = (Map<Long, Object>) objectsField.get(resolver);
        objectsMap.put(1L, target);   // "$id" = 1

        // 2. Build a JsonObject that represents a collection with two string elements.
        JsonObject json = new JsonObject();
        json.put("$id", 1L);
        json.put("$type", "java.util.ArrayList");

        JsonArray values = new JsonArray();
        values.add("first");
        values.add("second");
        json.put("$values", values);

        // 3. Invoke the method under test.
        resolver.callTraverseCollection(json);

        // 4. Verify that the original collection was populated correctly.
        assertEquals("Collection should contain exactly two elements", 2, target.size());
        assertEquals("first", target.get(0));
        assertEquals("second", target.get(1));
    }
}
