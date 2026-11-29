package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Resolver_cleanup_10_STest {

    /**
     * Minimal concrete implementation of the abstract {@link Resolver} class.
     * The abstract methods are implemented with no‑op behaviour because the
     * test only exercises the protected {@code cleanup()} method and the
     * internal collections.
     */
    private static class TestResolver extends Resolver {
        @Override
        public Object resolveObject(Object obj) {
            // No custom resolution required for this test
            return obj;
        }

        @Override
        public String resolveId(Object obj) {
            // No custom ID generation required for this test
            return null;
        }

        @Override
        public Object resolveReference(String id) {
            // No custom reference resolution required for this test
            return null;
        }
    }

    @Test
    public void testCleanup() throws Exception {
        // Create a concrete Resolver instance
        Resolver resolver = new TestResolver();

        // Access internal state fields via reflection
        Field idToObjectField = Resolver.class.getDeclaredField("idToObject");
        idToObjectField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> idToObject = (Map<String, Object>) idToObjectField.get(resolver);

        Field objectToIdField = Resolver.class.getDeclaredField("objectToId");
        objectToIdField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, String> objectToId = (Map<Object, String>) objectToIdField.get(resolver);

        Field pendingField = Resolver.class.getDeclaredField("pending");
        pendingField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Object> pending = (Set<Object>) pendingField.get(resolver);

        // Verify that the maps/sets start empty
        assertTrue("idToObject should start empty", idToObject.isEmpty());
        assertTrue("objectToId should start empty", objectToId.isEmpty());
        assertTrue("pending should start empty", pending.isEmpty());

        // Populate the internal structures manually
        Object dummy1 = new Object();
        Object dummy2 = new Object();
        Object dummy3 = new Object();

        idToObject.put("dummyId", dummy1);
        objectToId.put(dummy2, "dummyId2");
        pending.add(dummy3);

        // Ensure they are now non‑empty
        assertFalse("idToObject should contain entries", idToObject.isEmpty());
        assertFalse("objectToId should contain entries", objectToId.isEmpty());
        assertFalse("pending should contain entries", pending.isEmpty());

        // Invoke the protected cleanup() method via reflection
        Method cleanupMethod = Resolver.class.getDeclaredMethod("cleanup");
        cleanupMethod.setAccessible(true);
        cleanupMethod.invoke(resolver);

        // After cleanup, all internal collections must be empty again
        assertTrue("idToObject should be empty after cleanup", idToObject.isEmpty());
        assertTrue("objectToId should be empty after cleanup", objectToId.isEmpty());
        assertTrue("pending should be empty after cleanup", pending.isEmpty());
    }
}
