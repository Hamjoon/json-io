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

public class MapFactoryTest {

    /*** Helper – a minimal concrete Resolver implementation (no real behaviour needed for these tests) ***/
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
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
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
            return null;
        }
    }

    private final MapFactory factory = new MapFactory();
    private final JsonObject dummyJsonObject = new JsonObject();   // unused by MapFactory
    private final Resolver dummyResolver = new DummyResolver();

    /*** 1. Basic functionality tests ***/

    @Test
    public void newInstance_NavigableMap_returnsTreeMap() {
        Object result = factory.newInstance(NavigableMap.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
    }

    @Test
    public void newInstance_TreeMapClass_returnsTreeMap() {
        Object result = factory.newInstance(TreeMap.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
    }

    @Test
    public void newInstance_SortedMapInterface_returnsTreeMap() {
        Object result = factory.newInstance(SortedMap.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
    }

    @Test
    public void newInstance_MapInterface_returnsLinkedHashMap() {
        Object result = factory.newInstance(Map.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
    }

    @Test
    public void newInstance_HashMapClass_returnsLinkedHashMap() {
        Object result = factory.newInstance(HashMap.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
    }

    /*** 2. Edge‑case / exception tests ***/

    @Test(expected = NullPointerException.class)
    public void newInstance_nullClass_throwsNullPointerException() {
        // The factory does not guard against a null Class argument;
        // invoking isAssignableFrom on null triggers NPE.
        factory.newInstance(null, dummyJsonObject, dummyResolver);
    }

    @Test
    public void newInstance_nonMapClass_throwsJsonIoException() {
        try {
            factory.newInstance(String.class, dummyJsonObject, dummyResolver);
            fail("Expected JsonIoException for non‑Map class");
        } catch (JsonIoException ex) {
            assertTrue("Exception message should contain class name",
                    ex.getMessage().contains(String.class.getName()));
        }
    }

    @Test
    public void newInstance_nullJsonObjectAndResolver_stillCreatesInstance() {
        // JsonObject and Resolver are not used by the implementation,
        // they can safely be null.
        Object result = factory.newInstance(LinkedHashMap.class, null, null);
        assertTrue("Result should be a LinkedHashMap even when args are null",
                result instanceof LinkedHashMap);
    }

    @Test
    public void newInstance_interfaceExtendingMap_returnsLinkedHashMap() {
        // Define a custom interface that extends Map
        interface MyMap extends Map<String, Integer> {}
        // Use an anonymous class that implements the interface just to obtain a Class object
        class MyMapImpl extends HashMap<String, Integer> implements MyMap {}
        Object result = factory.newInstance(MyMapImpl.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a LinkedHashMap for a Map‑subtype not covered earlier",
                result instanceof LinkedHashMap);
    }

    /*** 3. Verify that the returned collections are empty (construction side‑effect) ***/

    @Test
    public void newInstance_returnedMap_isInitiallyEmpty() {
        Map<?,?> map1 = (Map<?,?>) factory.newInstance(NavigableMap.class, dummyJsonObject, dummyResolver);
        Map<?,?> map2 = (Map<?,?>) factory.newInstance(Map.class, dummyJsonObject, dummyResolver);
        assertTrue("TreeMap should be empty on creation", map1.isEmpty());
        assertTrue("LinkedHashMap should be empty on creation", map2.isEmpty());
    }
}
