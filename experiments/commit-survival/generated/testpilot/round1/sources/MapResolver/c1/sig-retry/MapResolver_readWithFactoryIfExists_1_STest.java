package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link MapResolver#readWithFactoryIfExists(Object, Class)}.
 */
public class MapResolver_readWithFactoryIfExists_1_STest {

    /**
     * Verifies that {@code readWithFactoryIfExists} uses a static factory method
     * when one exists on the target type, and falls back to returning the original
     * map when no such factory is present.
     */
    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a map resolver (concrete instance) and a source map
        // --------------------------------------------------------------------
        // MapResolver's constructor requires three arguments (ReadOptions, ReferenceTracker, Converter).
        // For this test they are not used, so we can safely pass nulls.
        MapResolver resolver = new MapResolver(null, null, null) { /* anonymous concrete subclass */ };

        // source map that will be passed to the resolver
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("alpha", 42);

        // --------------------------------------------------------------------
        // Act – invoke the protected method via the concrete subclass
        // --------------------------------------------------------------------
        Object withFactory = resolver.readWithFactoryIfExists(source, MyMap.class);
        Object withoutFactory = resolver.readWithFactoryIfExists(source, HashMap.class);

        // --------------------------------------------------------------------
        // Assert – factory case
        // --------------------------------------------------------------------
        assertTrue("Result should be an instance of MyMap when a factory exists",
                withFactory instanceof MyMap);
        MyMap myMapResult = (MyMap) withFactory;
        // the factory copies all entries from the source map
        assertEquals("Factory should copy entries from the source map",
                Integer.valueOf(42), myMapResult.get("alpha"));
        // ensure the returned instance is *not* the original map object
        assertNotSame("Factory should create a new instance, not return the original map",
                source, myMapResult);

        // --------------------------------------------------------------------
        // Assert – no‑factory case
        // --------------------------------------------------------------------
        assertSame("When no factory exists the original map should be returned unchanged",
                source, withoutFactory);
    }

    /**
     * Simple map implementation that provides a static factory method
     * {@code of(Map)}. The factory creates a new {@code MyMap} and copies
     * all entries from the supplied map.
     */
    public static class MyMap extends LinkedHashMap<String, Integer> {
        private static final long serialVersionUID = 1L;

        public static MyMap of(Map<String, Integer> src) {
            MyMap m = new MyMap();
            if (src != null) {
                m.putAll(src);
            }
            return m;
        }
    }
}
