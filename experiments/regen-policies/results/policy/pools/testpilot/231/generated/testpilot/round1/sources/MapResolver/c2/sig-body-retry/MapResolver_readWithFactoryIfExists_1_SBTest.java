package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Type;

/**
 * Tests the protected {@code readWithFactoryIfExists(Object, Type)} method of {@link MapResolver}.
 * The method is expected to always return {@code null} because MapResolver does not support
 * custom readers for maps.
 */
public class MapResolver_readWithFactoryIfExists_1_SBTest {

    /**
     * Subclass that exposes the protected method for testing.
     * Supplies the required constructor arguments for {@link MapResolver}.
     */
    private static class TestMapResolver extends MapResolver {
        TestMapResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        Object invokeReadWithFactoryIfExists(Object o, Type t) {
            return super.readWithFactoryIfExists(o, t);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        TestMapResolver resolver = new TestMapResolver();

        // Test with a regular map instance
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Type mapType = Map.class;
        Object result = resolver.invokeReadWithFactoryIfExists(map, mapType);
        assertNull("readWithFactoryIfExists should return null for a map", result);

        // Test with a non‑map object (should also return null)
        Object result2 = resolver.invokeReadWithFactoryIfExists("some string", mapType);
        assertNull("readWithFactoryIfExists should return null for non‑map objects", result2);
    }
}
