package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class MapFactoryTest {

    /** ----------------------------------------------------------------------
     *  Helper: a minimal concrete Resolver implementation.
     *  All abstract methods are given empty bodies because the MapFactory
     *  does not interact with the Resolver during the tests.
     *  ---------------------------------------------------------------------- */
    private static class DummyResolver extends Resolver {
        DummyResolver() {
            super(null, null, null);   // all constructor arguments are allowed to be null for the test
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { /* no‑op */ }
    }

    private final MapFactory factory = new MapFactory();
    private final JsonObject dummyJson = new JsonObject();
    private final Resolver dummyResolver = new DummyResolver();

    /** ----------------------------------------------------------------------
     *  1. Basic behaviour – NavigableMap
     *  ---------------------------------------------------------------------- */
    @Test
    public void newInstance_NavigableMap_returnsTreeMap() {
        Object result = factory.newInstance(NavigableMap.class, dummyJson, dummyResolver);
        assertTrue("Result should be a TreeMap for NavigableMap.class", result instanceof TreeMap);
        // Verify the map is empty and mutable
        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) result;
        assertTrue(map.isEmpty());
        map.put("one", 1);
        assertEquals(Integer.valueOf(1), map.get("one"));
    }

    /** ----------------------------------------------------------------------
     *  2. Basic behaviour – SortedMap (but not NavigableMap)
     *  ---------------------------------------------------------------------- */
    @Test
    public void newInstance_SortedMap_returnsTreeMap() {
        // Use a concrete class that implements SortedMap but not NavigableMap
        class SimpleSortedMap extends java.util.AbstractMap<String, String>
                implements SortedMap<String, String> {
            // Minimal required methods for compilation; they are never invoked in this test
            public Comparator<? super String> comparator() { return null; }
            public SortedMap<String, String> subMap(String fromKey, String toKey) { return null; }
            public SortedMap<String, String> headMap(String toKey) { return null; }
            public SortedMap<String, String> tailMap(String fromKey) { return null; }
            public String firstKey() { return null; }
            public String lastKey() { return null; }
            public Set<Entry<String, String>> entrySet() { return null; }
        }

        Object result = factory.newInstance(SortedMap.class, dummyJson, dummyResolver);
        assertTrue("Result should be a TreeMap for SortedMap.class", result instanceof TreeMap);
    }

    /** ----------------------------------------------------------------------
     *  3. Basic behaviour – generic Map
     *  ---------------------------------------------------------------------- */
    @Test
    public void newInstance_Map_returnsLinkedHashMap() {
        Object result = factory.newInstance(Map.class, dummyJson, dummyResolver);
        assertTrue("Result should be a LinkedHashMap for Map.class", result instanceof LinkedHashMap);
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) result;
        assertTrue(map.isEmpty());
        map.put("key", "value");
        assertEquals("value", map.get("key"));
    }

    /** ----------------------------------------------------------------------
     *  4. Edge case – unsupported type (e.g., Set)
     *  ---------------------------------------------------------------------- */
    @Test
    public void newInstance_UnsupportedClass_throwsJsonIoException() {
        try {
            factory.newInstance(Set.class, dummyJson, dummyResolver);
            fail("Expected JsonIoException for unsupported class");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("MapFactory handed Class for which it was not expecting"));
            assertTrue(e.getMessage().contains(Set.class.getName()));
        }
    }

    /** ----------------------------------------------------------------------
     *  5. Edge case – null Class argument
     *  ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void newInstance_NullClass_throwsNullPointerException() {
        factory.newInstance(null, dummyJson, dummyResolver);
    }

    /** ----------------------------------------------------------------------
     *  6. Edge case – class that implements both Map and NavigableMap
     *     (TreeMap itself) – should still return a TreeMap instance.
     *  ---------------------------------------------------------------------- */
    @Test
    public void newInstance_TreeMapClass_returnsTreeMap() {
        Object result = factory.newInstance(TreeMap.class, dummyJson, dummyResolver);
        assertTrue(result instanceof TreeMap);
    }
}
