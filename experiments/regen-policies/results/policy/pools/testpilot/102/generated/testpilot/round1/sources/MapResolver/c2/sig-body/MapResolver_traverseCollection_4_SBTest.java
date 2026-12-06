package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import static org.junit.Assert.*;

public class MapResolver_traverseCollection_4_SBTest {

    /**
     * Simple concrete subclass of {@link MapResolver} that provides no‑op implementations for the
     * abstract/protected helper methods used by {@code traverseCollection}. This allows us to test
     * the core collection‑traversal logic in isolation.
     */
    private static class TestMapResolver extends MapResolver {
        @Override
        protected Object createInstance(JsonObject jsonObj) {
            // For this test we never need to create a new collection instance – the target is already set.
            return null;
        }

        @Override
        protected void push(JsonObject jsonObj) {
            // No‑op – we are not testing reference handling in this unit test.
        }

        @Override
        protected References getReferences() {
            // Return an empty stub – reference handling is not exercised in this test.
            return new References() {
                @Override
                public JsonObject getOrThrow(Long id) {
                    throw new IllegalStateException("No references expected in this test");
                }
            };
        }

        @Override
        protected ReadOptions getReadOptions() {
            // All classes are considered referenceable for the purpose of this test.
            return new ReadOptions() {
                @Override
                public boolean isNonReferenceableClass(Class<?> rawType) {
                    return false;
                }
            };
        }

        @Override
        protected Injector getInjector() {
            // Not needed for this test.
            return null;
        }
    }

    @Test
    public void testTraverseCollection() {
        // Prepare a JsonObject that represents a collection with a mixture of simple values.
        JsonObject json = new JsonObject();
        Object[] items = new Object[] { "string", null, 42L, true, 3.14 };
        json.setItems(items);

        // Use a concrete mutable collection as the target.
        List<Object> target = new ArrayList<>();
        json.setTarget(target);

        // Ensure the JsonObject is not marked as finished before the call.
        assertFalse("JsonObject should start unfinished", json.isFinished);

        // Execute the method under test.
        TestMapResolver resolver = new TestMapResolver();
        resolver.traverseCollection(json);

        // Verify that the collection now contains exactly the same elements in order.
        assertEquals("Target collection size should match items length", items.length, target.size());
        for (int i = 0; i < items.length; i++) {
            assertEquals("Element at index " + i + " should match", items[i], target.get(i));
        }

        // Verify that the JsonObject is marked as finished after processing.
        assertTrue("JsonObject should be marked finished after traversal", json.isFinished);
    }
}
