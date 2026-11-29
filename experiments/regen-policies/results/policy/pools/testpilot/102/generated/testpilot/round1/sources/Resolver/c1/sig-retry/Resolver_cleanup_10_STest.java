package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertTrue;

/**
 * Tests the protected {@code cleanup()} method of {@link Resolver}.
 * The test populates all collection and map fields of a Resolver instance,
 * invokes {@code cleanup()} via reflection and then verifies that those
 * fields are empty afterwards.
 *
 * The original test failed because {@link Resolver} is abstract and cannot be
 * instantiated directly.  A minimal concrete subclass is provided below that
 * implements the abstract contract with no‑op methods, allowing the test to
 * exercise the protected {@code cleanup()} logic.
 */
public class Resolver_cleanup_10_STest {

    /** Minimal concrete implementation of the abstract {@link Resolver}. */
    private static class TestResolver extends Resolver {
        @Override
        public Object resolve(Object o, String path) {
            // No‑op implementation for testing purposes.
            return null;
        }

        @Override
        public void setResolver(Resolver resolver) {
            // No‑op implementation for testing purposes.
        }
    }

    @Test
    public void testCleanup() throws Exception {
        // Create a fresh concrete Resolver instance
        Resolver resolver = new TestResolver();

        // Populate every Map or Collection field with a dummy entry
        for (Field field : Resolver.class.getDeclaredFields()) {
            field.setAccessible(true);
            Class<?> type = field.getType();

            if (Map.class.isAssignableFrom(type)) {
                @SuppressWarnings("unchecked")
                Map<Object, Object> map = new HashMap<>();
                map.put("dummyKey", "dummyValue");
                field.set(resolver, map);
            } else if (Collection.class.isAssignableFrom(type)) {
                @SuppressWarnings("unchecked")
                Collection<Object> coll = new java.util.ArrayList<>();
                coll.add("dummyItem");
                field.set(resolver, coll);
            }
        }

        // Invoke the protected cleanup() method via reflection
        Method cleanup = Resolver.class.getDeclaredMethod("cleanup");
        cleanup.setAccessible(true);
        cleanup.invoke(resolver);

        // Verify that every Map and Collection field is now empty
        for (Field field : Resolver.class.getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(resolver);
            if (value instanceof Map) {
                assertTrue("Map field '" + field.getName() + "' should be empty after cleanup",
                        ((Map<?, ?>) value).isEmpty());
            } else if (value instanceof Collection) {
                assertTrue("Collection field '" + field.getName() + "' should be empty after cleanup",
                        ((Collection<?>) value).isEmpty());
            }
        }
    }
}
