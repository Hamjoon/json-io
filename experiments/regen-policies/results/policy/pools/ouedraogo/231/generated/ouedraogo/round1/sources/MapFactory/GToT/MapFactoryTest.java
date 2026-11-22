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
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class MapFactoryTest {

    private final MapFactory factory = new MapFactory();

    /**
     * Helper that creates a dummy {@link Resolver}. The {@code newInstance} method does not use the
     * resolver, therefore a minimal concrete subclass with empty implementations is sufficient.
     */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return o; }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) { return null; }
    }

    private static final Resolver DUMMY_RESOLVER = new DummyResolver();
    private static final JsonObject DUMMY_JSON = null; // not used by MapFactory

    /*** BASIC FUNCTIONALITY TESTS ***/

    @Test
    public void testNewInstance_NavigableMap_ReturnsTreeMap() {
        Object result = factory.newInstance(NavigableMap.class, DUMMY_JSON, DUMMY_RESOLVER);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
    }

    @Test
    public void testNewInstance_SortedMap_ReturnsTreeMap() {
        // SortedMap is a super‑type of NavigableMap; the factory should still return a TreeMap.
        Object result = factory.newInstance(SortedMap.class, DUMMY_JSON, DUMMY_RESOLVER);
        assertTrue("Result should be a TreeMap for SortedMap", result instanceof TreeMap);
    }

    @Test
    public void testNewInstance_Map_ReturnsLinkedHashMap() {
        Object result = factory.newInstance(Map.class, DUMMY_JSON, DUMMY_RESOLVER);
        assertTrue("Result should be a LinkedHashMap for plain Map", result instanceof LinkedHashMap);
    }

    @Test
    public void testNewInstance_ConcreteMapImplementation_ReturnsLinkedHashMap() {
        // HashMap implements Map but not SortedMap/NavigableMap.
        Object result = factory.newInstance(HashMap.class, DUMMY_JSON, DUMMY_RESOLVER);
        assertTrue("Result should be a LinkedHashMap for HashMap class", result instanceof LinkedHashMap);
    }

    @Test
    public void testNewInstance_ConcurrentMap_ReturnsLinkedHashMap() {
        // ConcurrentMap extends Map.
        Object result = factory.newInstance(ConcurrentMap.class, DUMMY_JSON, DUMMY_RESOLVER);
        assertTrue("Result should be a LinkedHashMap for ConcurrentMap", result instanceof LinkedHashMap);
    }

    /*** EDGE‑CASE & EXCEPTION TESTS ***/

    @Test
    public void testNewInstance_UnsupportedClass_ThrowsJsonIoException() {
        try {
            factory.newInstance(String.class, DUMMY_JSON, DUMMY_RESOLVER);
            fail("Expected JsonIoException for unsupported class");
        } catch (JsonIoException ex) {
            assertTrue("Exception message should contain the class name",
                    ex.getMessage().contains(String.class.getName()));
        }
    }

    @Test
    public void testNewInstance_NullClass_ThrowsNullPointerException() {
        try {
            factory.newInstance(null, DUMMY_JSON, DUMMY_RESOLVER);
            fail("Expected NullPointerException when class argument is null");
        } catch (NullPointerException expected) {
            // expected path – NavigableMap.class.isAssignableFrom(null) throws NPE
        }
    }

    @Test
    public void testNewInstance_NullResolver_DoesNotThrow() {
        // The resolver is unused; passing null should be safe.
        Object result = factory.newInstance(Map.class, DUMMY_JSON, null);
        assertTrue("Result should still be a LinkedHashMap when resolver is null", result instanceof LinkedHashMap);
    }

    @Test
    public void testNewInstance_NullJsonObject_DoesNotThrow() {
        // The JsonObject is unused; passing null should be safe.
        Object result = factory.newInstance(Map.class, null, DUMMY_RESOLVER);
        assertTrue("Result should still be a LinkedHashMap when JsonObject is null", result instanceof LinkedHashMap);
    }
}
