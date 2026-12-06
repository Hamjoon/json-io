package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertTrue;

/**
 * Tests the protected {@code cleanup()} method of {@link Resolver}.
 * The test creates a concrete subclass that exposes the method, injects
 * non‑empty {@link Map} fields via reflection, invokes {@code cleanup()},
 * and then verifies that the maps have been cleared.
 */
public class Resolver_cleanup_10_STest {

    /** Concrete subclass that makes {@code cleanup()} public for testing
     *  and provides dummy implementations for all abstract methods of {@link Resolver}. */
    private static class TestResolver extends Resolver {

        /* -----------------------------------------------------------------
         *  Dummy implementations of the many abstract methods required by
         *  Resolver.  They simply return {@code null} because the test only
         *  cares about the protected {@code cleanup()} behaviour.
         * ----------------------------------------------------------------- */
        @Override public Object resolveArray(Type type, List<Object> list) { return null; }
        @Override public Object resolveObject(Type type, Map<String, Object> map) { return null; }
        @Override public Object resolveMap(Type type, Map<Object, Object> map) { return null; }
        @Override public Object resolveEnum(Type type, String name) { return null; }
        @Override public Object resolveClass(Type type, String className) { return null; }
        @Override public Object resolveReference(Object reference) { return null; }
        @Override public Object resolvePrimitive(Type type, Object value) { return null; }
        @Override public Object resolveNull(Type type) { return null; }
        @Override public Object resolveString(Type type, String value) { return null; }
        @Override public Object resolveNumber(Type type, Number value) { return null; }
        @Override public Object resolveBoolean(Type type, Boolean value) { return null; }
        @Override public Object resolveDate(Type type, Date value) { return null; }
        @Override public Object resolveCollection(Type type, Collection<Object> collection) { return null; }
        @Override public Object resolveSet(Type type, Set<Object> set) { return null; }

        @Override public Object resolveArray(Object array) { return null; }
        @Override public Object resolveObject(Object object) { return null; }
        @Override public Object resolveMap(Object map) { return null; }
        @Override public Object resolveEnum(Object enumObj) { return null; }
        @Override public Object resolveClass(Object classObj) { return null; }
        @Override public Object resolveReference(Object reference) { return null; }
        @Override public Object resolvePrimitive(Object primitive) { return null; }
        @Override public Object resolveNull(Object nullObj) { return null; }
        @Override public Object resolveString(Object string) { return null; }
        @Override public Object resolveNumber(Object number) { return null; }
        @Override public Object resolveBoolean(Object bool) { return null; }
        @Override public Object resolveDate(Object date) { return null; }
        @Override public Object resolveCollection(Object collection) { return null; }
        @Override public Object resolveSet(Object set) { return null; }

        /** Exposes the protected {@code cleanup()} method for the test. */
        public void callCleanup() {
            super.cleanup();
        }
    }

    @Test
    public void testCleanup() throws Exception {
        // Create the test resolver and locate all Map fields declared in Resolver.
        TestResolver resolver = new TestResolver();
        Field[] fields = Resolver.class.getDeclaredFields();

        // Populate each Map field with a dummy entry so we can verify that cleanup clears them.
        for (Field f : fields) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<Object, Object> map = new HashMap<>();
                map.put("dummyKey", "dummyValue");
                f.set(resolver, map);
            }
        }

        // Invoke the method under test.
        resolver.callCleanup();

        // After cleanup every Map field should be empty.
        for (Field f : fields) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<Object, Object> map = (Map<Object, Object>) f.get(resolver);
                assertTrue("Map field '" + f.getName() + "' should be empty after cleanup", map.isEmpty());
            }
        }
    }
}
