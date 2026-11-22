package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class MapFactoryTest {

    /** -----------------------------------------------------------------------
     *  Helper class – a minimal concrete Resolver implementation required to
     *  instantiate the MapFactory.newInstance(...) method.  All abstract methods
     *  are given no‑op implementations because the factory under test does not
     *  interact with the resolver.
     * ----------------------------------------------------------------------- */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        @Override
        public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return o; }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { /* no‑op */ }

        @Override
        protected void traverseMap(JsonObject jsonObj) { /* no‑op */ }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) { return false; }

        @Override
        public boolean isConvertable(Class<?> type) { return false; }

        @Override
        public SealedSupplier getSealedSupplier() { return null; }
    }

    // -----------------------------------------------------------------------
    //  Public method signatures extracted from MapFactory
    // -----------------------------------------------------------------------
    // public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)

    private final MapFactory factory = new MapFactory();
    private final JsonObject dummyJsonObject = new JsonObject(); // empty placeholder
    private final Resolver dummyResolver = new DummyResolver();

    // -----------------------------------------------------------------------
    //  Basic functional tests
    // -----------------------------------------------------------------------

    @Test
    public void testNewInstance_NavigableMap_returnsTreeMap() {
        Object result = factory.newInstance(NavigableMap.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a TreeMap for NavigableMap.class", result instanceof TreeMap);
        assertTrue("Returned map must be empty", ((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstance_SortedMap_returnsTreeMap() {
        Object result = factory.newInstance(SortedMap.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a TreeMap for SortedMap.class", result instanceof TreeMap);
        assertTrue("Returned map must be empty", ((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstance_Map_returnsLinkedHashMap() {
        Object result = factory.newInstance(Map.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a LinkedHashMap for Map.class", result instanceof LinkedHashMap);
        assertTrue("Returned map must be empty", ((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstance_SubclassOfMap_returnsLinkedHashMap() {
        class MyMap extends HashMap<String, Integer> { }
        Object result = factory.newInstance(MyMap.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a LinkedHashMap for a Map subclass", result instanceof LinkedHashMap);
    }

    @Test
    public void testNewInstance_SubclassOfNavigableMap_returnsTreeMap() {
        class MyTreeMap extends TreeMap<String, String> { }
        Object result = factory.newInstance(MyTreeMap.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a TreeMap for a NavigableMap subclass", result instanceof TreeMap);
    }

    // -----------------------------------------------------------------------
    //  Edge‑case and exception tests
    // -----------------------------------------------------------------------

    @Test(expected = JsonIoException.class)
    public void testNewInstance_UnrelatedClass_throwsJsonIoException() {
        factory.newInstance(String.class, dummyJsonObject, dummyResolver);
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstance_NullClass_throwsNPE() {
        factory.newInstance(null, dummyJsonObject, dummyResolver);
    }

    @Test
    public void testNewInstance_NullJsonObject_andResolver_areIgnored() {
        // The factory does not use jObj or resolver, so passing null should still work.
        Object result = factory.newInstance(Map.class, null, null);
        assertTrue(result instanceof LinkedHashMap);
    }

    @Test
    public void testNewInstance_InterfaceImplementationPriority() {
        // TreeMap implements both NavigableMap and SortedMap. The factory checks
        // NavigableMap first, then SortedMap. Ensure the first matching branch wins.
        class MyNavigableSortedMap extends TreeMap<String, String> implements NavigableMap<String, String> { }
        Object result = factory.newInstance(MyNavigableSortedMap.class, dummyJsonObject, dummyResolver);
        // The returned type must be TreeMap (the concrete type the factory creates)
        assertTrue(result instanceof TreeMap);
    }

    @Test
    public void testReturnedMapIsMutable() {
        Map<String, Integer> map = (Map<String, Integer>) factory.newInstance(Map.class, dummyJsonObject, dummyResolver);
        map.put("one", 1);
        assertEquals(Integer.valueOf(1), map.get("one"));
        map.clear();
        assertTrue(map.isEmpty());
    }
}
