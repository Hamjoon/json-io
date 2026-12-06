package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Test suite for {@link MapFactory}.
 *
 * Public methods extracted from {@code MapFactory}:
 * <ul>
 *   <li>Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)</li>
 * </ul>
 *
 * The tests cover normal behaviour, edge cases and expected exception handling.
 */
public class MapFactoryTest {

    /** Helper resolver – all abstract methods are given no‑op implementations because they are irrelevant for the tests. */
    private static Resolver createDummyResolver() {
        return new Resolver(null, null, null) {
            @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

            @Override protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return null; }

            @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

            @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

            @Override protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) { return null; }
        };
    }

    /** A minimal JsonObject instance – the factory does not inspect its contents, so a plain instance is sufficient. */
    private static JsonObject createDummyJsonObject() {
        return new JsonObject();
    }

    /*** ------------------- Basic functionality tests ------------------- ***/

    @Test
    public void testNewInstance_NavigableMap_returnsTreeMap() {
        MapFactory factory = new MapFactory();
        Object result = factory.newInstance(NavigableMap.class, createDummyJsonObject(), createDummyResolver());

        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        // Verify that the map is empty and mutable
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) result;
        assertTrue("Newly created map must be empty", map.isEmpty());
        map.put("key", "value");
        assertEquals("value", map.get("key"));
    }

    @Test
    public void testNewInstance_SortedMap_returnsTreeMap() {
        MapFactory factory = new MapFactory();
        Object result = factory.newInstance(SortedMap.class, createDummyJsonObject(), createDummyResolver());

        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        @SuppressWarnings("unchecked")
        SortedMap<Object, Object> map = (SortedMap<Object, Object>) result;
        assertTrue(map.isEmpty());
    }

    @Test
    public void testNewInstance_Map_returnsLinkedHashMap() {
        MapFactory factory = new MapFactory();
        Object result = factory.newInstance(Map.class, createDummyJsonObject(), createDummyResolver());

        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) result;
        assertTrue(map.isEmpty());
    }

    /*** ------------------- Edge‑case & exception tests ------------------- ***/

    @Test(expected = JsonIoException.class)
    public void testNewInstance_UnrelatedClass_throwsJsonIoException() {
        MapFactory factory = new MapFactory();
        // String does not implement Map, SortedMap or NavigableMap
        factory.newInstance(String.class, createDummyJsonObject(), createDummyResolver());
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstance_NullClass_throwsNullPointerException() {
        MapFactory factory = new MapFactory();
        factory.newInstance(null, createDummyJsonObject(), createDummyResolver());
    }

    @Test
    public void testNewInstance_NullResolverAndJsonObject_noException() {
        // The factory does not dereference jObj or resolver, so null values are acceptable.
        MapFactory factory = new MapFactory();
        Object result = factory.newInstance(Map.class, null, null);
        assertTrue(result instanceof LinkedHashMap);
    }

    @Test
    public void testNewInstance_ClassImplementsBothSortedAndMap_returnsTreeMap() {
        // TreeMap implements NavigableMap, SortedMap and Map; the factory should prefer TreeMap.
        MapFactory factory = new MapFactory();
        Object result = factory.newInstance(TreeMap.class, createDummyJsonObject(), createDummyResolver());
        assertTrue(result instanceof TreeMap);
        assertFalse(result instanceof LinkedHashMap);
    }

    @Test
    public void testNewInstance_CustomMapImplementation_returnsLinkedHashMap() {
        // A custom class that implements Map but not SortedMap/NavigableMap.
        class MyMap implements Map<Object, Object> {
            private final Map<Object, Object> delegate = new HashMap<>();

            public int size() { return delegate.size(); }
            public boolean isEmpty() { return delegate.isEmpty(); }
            public boolean containsKey(Object key) { return delegate.containsKey(key); }
            public boolean containsValue(Object value) { return delegate.containsValue(value); }
            public Object get(Object key) { return delegate.get(key); }
            public Object put(Object key, Object value) { return delegate.put(key, value); }
            public Object remove(Object key) { return delegate.remove(key); }
            public void putAll(Map<?, ?> m) { delegate.putAll(m); }
            public void clear() { delegate.clear(); }
            public Set<Object> keySet() { return delegate.keySet(); }
            public Collection<Object> values() { return delegate.values(); }
            public Set<Entry<Object, Object>> entrySet() { return delegate.entrySet(); }
        }

        MapFactory factory = new MapFactory();
        Object result = factory.newInstance(MyMap.class, createDummyJsonObject(), createDummyResolver());

        // According to the factory logic, any Map (that is not SortedMap/NavigableMap) yields a LinkedHashMap.
        assertTrue(result instanceof LinkedHashMap);
    }
}
