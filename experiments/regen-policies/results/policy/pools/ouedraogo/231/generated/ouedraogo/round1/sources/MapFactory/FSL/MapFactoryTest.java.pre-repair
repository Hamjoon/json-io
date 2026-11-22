package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class MapFactoryTest {

    private final MapFactory factory = new MapFactory();

    /**
     * Helper that calls the factory with null JsonObject and Resolver
     * because the implementation does not use them.
     */
    private Object createInstance(Class<?> clazz) {
        return factory.newInstance(clazz, null, null);
    }

    @Test
    public void newInstance_ReturnsTreeMap_ForNavigableMap() {
        Object result = createInstance(NavigableMap.class);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        assertTrue("Result should be empty", ((TreeMap<?, ?>) result).isEmpty());

        // Verify that the returned map behaves like a NavigableMap (ordering)
        TreeMap<Integer, String> map = (TreeMap<Integer, String>) result;
        map.put(2, "b");
        map.put(1, "a");
        map.put(3, "c");
        assertEquals("a", map.firstEntry().getValue());
        assertEquals("c", map.lastEntry().getValue());
    }

    @Test
    public void newInstance_ReturnsTreeMap_ForSortedMapWhenNotNavigable() {
        // java.util.SortedMap is not a NavigableMap, so the SortedMap branch should be taken.
        Object result = createInstance(SortedMap.class);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        assertTrue("Result should be empty", ((TreeMap<?, ?>) result).isEmpty());

        // Ensure ordering semantics of a SortedMap
        TreeMap<String, Integer> map = (TreeMap<String, Integer>) result;
        map.put("b", 2);
        map.put("a", 1);
        map.put("c", 3);
        assertEquals(Integer.valueOf(1), map.firstEntry().getValue());
        assertEquals(Integer.valueOf(3), map.lastEntry().getValue());
    }

    @Test
    public void newInstance_ReturnsLinkedHashMap_ForPlainMap() {
        // HashMap implements Map but not SortedMap/NavigableMap
        Object result = createInstance(HashMap.class);
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
        assertTrue("Result should be empty", ((LinkedHashMap<?, ?>) result).isEmpty());

        // Verify insertion‑order preservation
        LinkedHashMap<String, Integer> map = (LinkedHashMap<String, Integer>) result;
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);
        assertArrayEquals(
                new String[]{"first", "second", "third"},
                map.keySet().toArray(new String[0])
        );
    }

    @Test
    public void newInstance_ThrowsException_ForNonMapClass() {
        try {
            createInstance(String.class);
            fail("Expected JsonIoException to be thrown for non‑Map class");
        } catch (JsonIoException ex) {
            // Verify that the message mentions the class name
            assertTrue("Exception message should contain the class name",
                    ex.getMessage().contains(String.class.getName()));
        }
    }

    @Test
    public void newInstance_HandlesConcreteMapImplementations() {
        // TreeMap also implements NavigableMap, should still return a new TreeMap instance
        Object result = createInstance(TreeMap.class);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        TreeMap<?, ?> map = (TreeMap<?, ?>) result;
        assertTrue("Returned TreeMap should be empty", map.isEmpty());

        // LinkedHashMap concrete class should be handled by the Map branch
        Object linkedResult = createInstance(LinkedHashMap.class);
        assertTrue("Result should be a LinkedHashMap", linkedResult instanceof LinkedHashMap);
        assertTrue("Returned LinkedHashMap should be empty", ((LinkedHashMap<?, ?>) linkedResult).isEmpty());
    }

    @Test
    public void newInstance_DoesNotUseJsonObjectOrResolverParameters() {
        // Pass non‑null dummy objects to ensure they are ignored without NPE
        JsonObject dummyJson = new JsonObject();
        Resolver dummyResolver = new Resolver(null, null, null) {
            @Override
            public void traverseFields(JsonObject jsonObj) {}
            @Override
            protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return null; }
            @Override
            protected void traverseCollection(JsonObject jsonObj) {}
            @Override
            protected void traverseArray(JsonObject jsonObj) {}
            @Override
            protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) { return null; }
        };

        Object result = factory.newInstance(Map.class, dummyJson, dummyResolver);
        assertTrue("Result should be a LinkedHashMap even when JsonObject/Resolver are non‑null",
                result instanceof LinkedHashMap);
    }
}
