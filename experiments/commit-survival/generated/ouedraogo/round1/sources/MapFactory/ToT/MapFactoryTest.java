package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link MapFactory}.
 *
 * <p>The tests cover all logical branches of {@link MapFactory#newInstance(Class, JsonObject, Resolver)}:
 * <ul>
 *   <li>When the requested type is {@link NavigableMap}</li>
 *   <li>When the requested type is {@link SortedMap} (but not {@link NavigableMap})</li>
 *   <li>When the requested type is a generic {@link Map}</li>
 *   <li>When the requested type is not a {@code Map} at all – an exception must be thrown</li>
 * </ul>
 *
 * <p>A tiny concrete {@link Resolver} implementation is provided because {@code Resolver}
 * is abstract and the factory does not actually use any of its behaviour.
 */
public class MapFactoryTest {

    /** Simple concrete Resolver – only the abstract methods are stubbed. */
    private static class DummyResolver extends Resolver {
        DummyResolver() {
            super(new ReadOptions(), new ReferenceTracker(), null);
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { /* no‑op */ }

        @Override protected void traverseMap(JsonObject jsonObj) { /* no‑op */ }
    }

    private final MapFactory factory = new MapFactory();
    private final JsonObject dummyJsonObject = new JsonObject();   // never inspected by the factory
    private final Resolver dummyResolver = new DummyResolver();

    @Test
    public void newInstance_givenNavigableMap_returnsTreeMap() {
        Object result = factory.newInstance(NavigableMap.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        // Verify it behaves like a NavigableMap (TreeMap implements NavigableMap)
        NavigableMap<?, ?> map = (NavigableMap<?, ?>) result;
        assertTrue("New map must be empty", map.isEmpty());
        // Adding a key/value proves the map is functional
        map.put("a", 1);
        assertEquals(Integer.valueOf(1), map.get("a"));
    }

    @Test
    public void newInstance_givenSortedMap_returnsTreeMap() {
        // SortedMap is a super‑interface of NavigableMap; we test a concrete class that implements only SortedMap
        class SimpleSortedMap extends TreeMap<String, Integer> implements SortedMap<String, Integer> {}
        Object result = factory.newInstance(SortedMap.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a TreeMap for SortedMap", result instanceof TreeMap);
        SortedMap<?, ?> map = (SortedMap<?, ?>) result;
        assertTrue("Map must be empty initially", map.isEmpty());
        map.put("b", 2);
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    public void newInstance_givenMap_returnsLinkedHashMap() {
        // Use a concrete Map type that is not SortedMap (e.g., Hashtable) to hit the Map branch
        Object result = factory.newInstance(Hashtable.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a LinkedHashMap for generic Map", result instanceof LinkedHashMap);
        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) result;
        assertTrue("Map must start empty", map.isEmpty());
        map.put("c", 3);
        assertEquals(Integer.valueOf(3), map.get("c"));
        // LinkedHashMap preserves insertion order – verify order of a second entry
        map.put("d", 4);
        assertEquals("c", map.keySet().iterator().next());
    }

    @Test
    public void newInstance_givenNonMapClass_throwsJsonIoException() {
        try {
            factory.newInstance(String.class, dummyJsonObject, dummyResolver);
            fail("Expected JsonIoException for non‑map class");
        } catch (JsonIoException ex) {
            assertTrue("Exception message should contain the offending class name",
                    ex.getMessage().contains(String.class.getName()));
        }
    }

    @Test
    public void newInstance_givenInterfaceMap_returnsLinkedHashMap() {
        // Directly request the Map interface itself
        Object result = factory.newInstance(Map.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a LinkedHashMap when Map.class is requested", result instanceof LinkedHashMap);
    }

    @Test
    public void newInstance_givenSubclassOfTreeMap_returnsTreeMap() {
        // A subclass of TreeMap still satisfies NavigableMap; the factory should still return a plain TreeMap
        class MyTreeMap extends TreeMap<String, String> {}
        Object result = factory.newInstance(MyTreeMap.class, dummyJsonObject, dummyResolver);
        assertTrue("Result should be a TreeMap even for a subclass of TreeMap", result instanceof TreeMap);
        // Ensure the concrete type is exactly TreeMap, not the subclass
        assertEquals(TreeMap.class, result.getClass());
    }
}
