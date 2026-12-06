package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertTrue;

/**
 * Tests the protected {@code cleanup()} method of {@link Resolver}.
 * The test creates a concrete subclass that exposes the method, injects
 * non‑empty {@link Map} fields via reflection, invokes {@code cleanup()},
 * and then verifies that the maps have been cleared.
 */
public class Resolver_cleanup_10_STest {

    /** Simple concrete subclass that makes {@code cleanup()} public for testing. */
    private static class TestResolver extends Resolver {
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
