package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class MapFactoryTest {

    /** Minimal concrete Resolver implementation – all abstract methods are no‑ops. */
    private static class DummyResolver extends Resolver {
        DummyResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
            return null;
        }
    }

    private final MapFactory factory = new MapFactory();
    private final DummyResolver resolver = new DummyResolver();
    private final JsonObject dummyJson = new JsonObject(); // content is irrelevant for these tests

    @Test
    public void testNewInstanceNavigableMapReturnsTreeMap() {
        Object result = factory.newInstance(NavigableMap.class, dummyJson, resolver);
        assertNotNull("Factory should not return null for NavigableMap", result);
        assertTrue("Result should be a TreeMap for NavigableMap class", result instanceof TreeMap);
        // Ensure the map is empty upon creation
        assertTrue("Newly created TreeMap should be empty", ((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceSortedMapReturnsTreeMap() {
        // TreeMap also implements NavigableMap, but we test the SortedMap branch explicitly
        Object result = factory.newInstance(SortedMap.class, dummyJson, resolver);
        assertNotNull("Factory should not return null for SortedMap", result);
        assertTrue("Result should be a TreeMap for SortedMap class", result instanceof TreeMap);
        assertTrue("Newly created TreeMap should be empty", ((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceMapReturnsLinkedHashMap() {
        Object result = factory.newInstance(Map.class, dummyJson, resolver);
        assertNotNull("Factory should not return null for Map", result);
        assertTrue("Result should be a LinkedHashMap for Map class", result instanceof LinkedHashMap);
        assertTrue("Newly created LinkedHashMap should be empty", ((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceConcreteMapSubclassReturnsLinkedHashMap() {
        // HashMap implements Map but not SortedMap/NavigableMap
        Object result = factory.newInstance(HashMap.class, dummyJson, resolver);
        assertNotNull("Factory should not return null for HashMap class", result);
        assertTrue("Result should be a LinkedHashMap for HashMap class", result instanceof LinkedHashMap);
        assertTrue("Newly created LinkedHashMap should be empty", ((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceTreeMapReturnsTreeMap() {
        // TreeMap implements NavigableMap, SortedMap and Map – first condition should win
        Object result = factory.newInstance(TreeMap.class, dummyJson, resolver);
        assertNotNull("Factory should not return null for TreeMap class", result);
        assertTrue("Result should be a TreeMap for TreeMap class", result instanceof TreeMap);
        assertTrue("Newly created TreeMap should be empty", ((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceUnsupportedClassThrowsException() {
        Class<?> unsupported = String.class; // not a Map type
        try {
            factory.newInstance(unsupported, dummyJson, resolver);
            fail("Expected JsonIoException for unsupported class type");
        } catch (JsonIoException ex) {
            assertNotNull("Exception message should not be null", ex.getMessage());
            assertTrue("Exception message should contain the class name",
                    ex.getMessage().contains(unsupported.getName()));
        }
    }
}
