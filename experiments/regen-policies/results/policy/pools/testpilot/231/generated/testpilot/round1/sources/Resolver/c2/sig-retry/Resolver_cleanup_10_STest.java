package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_cleanup_10_STest {

    /**
     * A minimal concrete implementation of the abstract {@link Resolver} class.
     * Only the abstract methods are stubbed out – the test exercises only the
     * protected {@code cleanup()} method and the internal reference map, so the
     * bodies can remain empty.
     */
    private static class TestResolver extends Resolver {
        @Override
        public void addReference(Object reference) {
            // No‑op – the test populates the map directly via reflection.
        }

        @Override
        public Object resolveReference(Object reference) {
            // No‑op – not needed for this test.
            return null;
        }
    }

    @Test
    public void testCleanup() throws Exception {
        // Create a concrete Resolver instance.
        Resolver resolver = new TestResolver();

        // Locate the first Map field inside Resolver – this is the internal reference cache.
        Field mapField = null;
        for (Field f : Resolver.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Resolver should contain a Map field for references", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Integer, Object> refMap = (Map<Integer, Object>) mapField.get(resolver);
        // Populate the map directly (the concrete implementation of addReference is not required for this test).
        refMap.put(1, "firstReference");

        // Verify that the map contains the entry we just added.
        assertTrue("Reference map should contain at least one entry after manual insertion", refMap.size() > 0);

        // Invoke the protected cleanup() method via reflection.
        Method cleanup = Resolver.class.getDeclaredMethod("cleanup");
        cleanup.setAccessible(true);
        cleanup.invoke(resolver);

        // After cleanup the internal map must be empty.
        assertEquals("Reference map should be empty after cleanup()", 0, refMap.size());
    }
}
