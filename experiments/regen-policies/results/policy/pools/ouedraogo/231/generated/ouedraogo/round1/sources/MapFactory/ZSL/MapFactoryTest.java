package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class MapFactoryTest {

    private final MapFactory factory = new MapFactory();

    /**
     * Helper that calls newInstance with a dummy JsonObject and a null Resolver.
     */
    private Object createInstance(Class<?> clazz) {
        return factory.newInstance(clazz, new JsonObject(), null);
    }

    @Test
    public void testNewInstance_NavigableMap_returnsTreeMap() {
        Object result = createInstance(NavigableMap.class);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        // Verify the concrete type is exactly TreeMap (no subclass)
        assertEquals("Concrete class should be TreeMap", TreeMap.class, result.getClass());
        // The map should be empty initially
        assertTrue(((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstance_SortedMap_returnsTreeMap() {
        Object result = createInstance(SortedMap.class);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        assertEquals("Concrete class should be TreeMap", TreeMap.class, result.getClass());
        assertTrue(((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstance_Map_returnsLinkedHashMap() {
        // Use a concrete class that implements Map but is not a SortedMap/NavigableMap
        Object result = createInstance(HashMap.class);
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
        assertEquals("Concrete class should be LinkedHashMap", LinkedHashMap.class, result.getClass());
        assertTrue(((Map<?, ?>) result).isEmpty());

        // Also verify that the Map interface itself triggers the same branch
        Object resultFromInterface = createInstance(Map.class);
        assertTrue("Result should be a LinkedHashMap when Map.class is supplied", resultFromInterface instanceof LinkedHashMap);
        assertEquals("Concrete class should be LinkedHashMap", LinkedHashMap.class, resultFromInterface.getClass());
    }

    @Test
    public void testNewInstance_ConcreteNavigableMapImplementation_returnsTreeMap() {
        // ConcurrentSkipListMap implements NavigableMap
        Object result = createInstance(ConcurrentSkipListMap.class);
        assertTrue("Result should be a TreeMap even for other NavigableMap implementations", result instanceof TreeMap);
        assertEquals("Concrete class should be TreeMap", TreeMap.class, result.getClass());
    }

    @Test
    public void testNewInstance_NonMapClass_throwsJsonIoException() {
        try {
            createInstance(String.class);
            fail("Expected JsonIoException to be thrown for non‑map class");
        } catch (JsonIoException ex) {
            String expectedMessage = "MapFactory handed Class for which it was not expecting: java.lang.String";
            assertEquals("Exception message should match expected", expectedMessage, ex.getMessage());
        }
    }
}
