package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class MapResolver_readWithFactoryIfExists_1_SBTest {

    /**
     * Helper subclass that makes the protected {@code readWithFactoryIfExists}
     * method visible for testing. The constructor supplies the arguments required
     * by {@link MapResolver}'s protected constructor.
     */
    private static class TestableMapResolver extends MapResolver {
        // The real MapResolver constructor requires three arguments.
        // For the purpose of this unit test we can safely pass {@code null}
        // because the method under test does not use them.
        public TestableMapResolver() {
            super(null, null, null);
        }

        @Override
        public Object readWithFactoryIfExists(Object o, Class<?> compType) {
            // Call the protected implementation in the superclass.
            return super.readWithFactoryIfExists(o, compType);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        TestableMapResolver resolver = new TestableMapResolver();

        // Test with a null object and a generic type.
        assertNull("Expected null when object is null",
                resolver.readWithFactoryIfExists(null, Object.class));

        // Test with a non‑null object and a concrete map type.
        Object dummy = new Object();
        assertNull("Expected null for any non‑null object",
                resolver.readWithFactoryIfExists(dummy, java.util.HashMap.class));

        // Test with a collection instance (should still return null).
        java.util.ArrayList<String> list = new java.util.ArrayList<>();
        assertNull("Expected null for collection instances",
                resolver.readWithFactoryIfExists(list, java.util.List.class));

        // Test with a map instance (still null because the method does not handle maps).
        java.util.HashMap<String, Integer> map = new java.util.HashMap<>();
        assertNull("Expected null for map instances",
                resolver.readWithFactoryIfExists(map, java.util.Map.class));
    }
}
