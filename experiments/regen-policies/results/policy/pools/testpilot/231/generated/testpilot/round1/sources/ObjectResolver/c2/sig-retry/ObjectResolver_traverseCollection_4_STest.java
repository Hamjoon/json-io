package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code traverseCollection(JsonObject)} method of {@link ObjectResolver}.
 * The test creates a minimal {@link ObjectResolver} instance, registers a target collection
 * in its internal object map, builds a {@link JsonObject} that represents a serialized
 * collection and invokes the method via a public wrapper.  After traversal the collection
 * must contain the expected items.
 */
public class ObjectResolver_traverseCollection_4_STest {

    /**
     * Simple subclass exposing the protected {@code traverseCollection} method.
     * The constructor supplies the three arguments required by the current
     * {@link ObjectResolver} constructor: {@link ReadOptions}, {@link ReferenceTracker}
     * and {@link Converter}.  Simple default instances are sufficient for this
     * isolated unit test.
     */
    private static class TestResolver extends ObjectResolver {
        public TestResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        /** Calls the protected method under test. */
        public void invokeTraverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }
    }

    @Test
    public void testTraverseCollection() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare the resolver and inject an empty collection into its
        //    internal object map (the map that holds already‑created objects).
        // --------------------------------------------------------------------
        TestResolver resolver = new TestResolver();

        // Access the private 'objects' field of ObjectResolver.
        Field objectsField = ObjectResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Long, Object> objectsMap = (Map<Long, Object>) objectsField.get(resolver);
        if (objectsMap == null) {
            objectsMap = new HashMap<>();
            objectsField.set(resolver, objectsMap);
        }

        // The collection that will be populated by traverseCollection.
        List<Integer> targetList = new ArrayList<>();
        long collectionId = 1L;
        objectsMap.put(collectionId, targetList);

        // --------------------------------------------------------------------
        // 2. Build a JsonObject that mimics the JSON representation of a
        //    collection: it contains an "@id", an "@type" and an "@items" list.
        // --------------------------------------------------------------------
        JsonObject json = new JsonObject();
        json.put("@id", collectionId);
        json.put("@type", "java.util.ArrayList");
        // The items are simple primitives; JsonObject stores them as plain Java objects.
        json.put("@items", Arrays.asList(10, 20, 30));

        // --------------------------------------------------------------------
        // 3. Invoke the method under test.
        // --------------------------------------------------------------------
        resolver.invokeTraverseCollection(json);

        // --------------------------------------------------------------------
        // 4. Verify that the target collection now holds the expected values.
        // --------------------------------------------------------------------
        assertEquals("The collection should contain three elements", 3, targetList.size());
        assertThat("Elements must be in the order supplied", targetList, contains(10, 20, 30));
    }
}
