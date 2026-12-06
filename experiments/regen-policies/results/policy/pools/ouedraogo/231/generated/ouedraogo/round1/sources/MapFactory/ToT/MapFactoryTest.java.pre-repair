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
import static org.hamcrest.Matchers.*;

public class MapFactoryTest {

    private final MapFactory factory = new MapFactory();

    /**
     * Helper that calls {@code newInstance} with dummy {@code JsonObject} and {@code Resolver}
     * because the implementation does not use them.
     */
    private Object createInstance(Class<?> clazz) {
        // Passing null for JsonObject and Resolver is acceptable – they are not consulted.
        return factory.newInstance(clazz, null, null);
    }

    @Test
    public void createsTreeMapForNavigableMap() {
        Object result = createInstance(NavigableMap.class);
        assertThat("Factory should return a TreeMap for NavigableMap", result, instanceOf(TreeMap.class));

        // Verify that the returned map behaves like a normal map
        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) result;
        assertTrue("Newly created map must be empty", map.isEmpty());
        map.put("one", 1);
        assertEquals("Map should contain the inserted entry", Integer.valueOf(1), map.get("one"));
    }

    @Test
    public void createsTreeMapForSortedMap() {
        Object result = createInstance(SortedMap.class);
        assertThat("Factory should return a TreeMap for SortedMap", result, instanceOf(TreeMap.class));

        @SuppressWarnings("unchecked")
        SortedMap<String, String> map = (SortedMap<String, String>) result;
        assertTrue(map.isEmpty());
        map.put("a", "alpha");
        assertEquals("alpha", map.get("a"));
        // TreeMap preserves natural ordering – check ordering with a second key
        map.put("b", "beta");
        assertThat(map.firstKey(), is("a"));
        assertThat(map.lastKey(), is("b"));
    }

    @Test
    public void createsLinkedHashMapForPlainMapInterface() {
        Object result = createInstance(Map.class);
        assertThat("Factory should return a LinkedHashMap for Map", result, instanceOf(LinkedHashMap.class));

        @SuppressWarnings("unchecked")
        Map<Integer, String> map = (Map<Integer, String>) result;
        assertTrue(map.isEmpty());
        map.put(10, "ten");
        assertEquals("ten", map.get(10));
        // LinkedHashMap preserves insertion order – verify order of entrySet iterator
        map.put(20, "twenty");
        assertThat(map.keySet(), contains(10, 20));
    }

    @Test
    public void createsLinkedHashMapForConcreteMapImplementation() {
        // HashMap implements Map but is not a SortedMap or NavigableMap
        Object result = createInstance(HashMap.class);
        assertThat("Factory should return a LinkedHashMap for any Map that is not Sorted/Navigable", result, instanceOf(LinkedHashMap.class));
    }

    @Test
    public void createsTreeMapWhenClassIsTreeMapItself() {
        // TreeMap implements NavigableMap and SortedMap; the first branch (NavigableMap) should match.
        Object result = createInstance(TreeMap.class);
        assertThat(result, instanceOf(TreeMap.class));
    }

    @Test
    public void throwsJsonIoExceptionForNonMapClass() {
        try {
            createInstance(String.class);
            fail("Expected JsonIoException for non‑map class");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), containsString("MapFactory handed Class for which it was not expecting"));
            assertThat(ex.getMessage(), containsString(String.class.getName()));
        }
    }

    @Test(expected = NullPointerException.class)
    public void throwsNullPointerExceptionWhenClassIsNull() {
        // The implementation does not guard against a null argument; a NPE is the expected result.
        factory.newInstance(null, null, null);
    }
}
