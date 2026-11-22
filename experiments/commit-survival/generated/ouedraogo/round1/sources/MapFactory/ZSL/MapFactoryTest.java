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
import static org.hamcrest.Matchers.*;

public class MapFactoryTest {

    private final MapFactory factory = new MapFactory();

    /**
     * Helper that calls {@link MapFactory#newInstance(Class, JsonObject, Resolver)}
     * with null JsonObject and Resolver because the implementation does not use them.
     */
    private Object createInstance(Class<?> clazz) {
        return factory.newInstance(clazz, null, null);
    }

    @Test
    public void testNewInstanceNavigableMapReturnsTreeMap() {
        Object result = createInstance(NavigableMap.class);
        assertThat("Result should be a TreeMap", result, instanceOf(TreeMap.class));
        // TreeMap should be empty initially
        assertTrue(((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceSortedMapReturnsTreeMap() {
        Object result = createInstance(SortedMap.class);
        assertThat("Result should be a TreeMap", result, instanceOf(TreeMap.class));
        assertTrue(((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceMapReturnsLinkedHashMap() {
        Object result = createInstance(Map.class);
        assertThat("Result should be a LinkedHashMap", result, instanceOf(LinkedHashMap.class));
        assertTrue(((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceTreeMapClassReturnsTreeMap() {
        // TreeMap implements NavigableMap, SortedMap and Map – the first matching branch should win.
        Object result = createInstance(TreeMap.class);
        assertThat("Result should be a TreeMap for TreeMap.class", result, instanceOf(TreeMap.class));
    }

    @Test
    public void testNewInstanceHashMapClassReturnsLinkedHashMap() {
        // HashMap implements Map but not SortedMap/NavigableMap – should fall back to LinkedHashMap.
        Object result = createInstance(HashMap.class);
        assertThat("Result should be a LinkedHashMap for HashMap.class", result, instanceOf(LinkedHashMap.class));

        // Verify insertion‑order semantics of LinkedHashMap
        @SuppressWarnings("unchecked")
        LinkedHashMap<String, Integer> map = (LinkedHashMap<String, Integer>) result;
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);
        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("first", "second", "third"), keys);
    }

    @Test
    public void testNewInstanceHashtableClassReturnsLinkedHashMap() {
        // Hashtable also implements Map only.
        Object result = createInstance(Hashtable.class);
        assertThat(result, instanceOf(LinkedHashMap.class));
    }

    @Test
    public void testNewInstanceUnsupportedClassThrowsException() {
        Class<?> unsupported = String.class; // does not implement Map hierarchy
        try {
            createInstance(unsupported);
            fail("Expected JsonIoException for unsupported class");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), containsString(unsupported.getName()));
        }
    }

    @Test
    public void testFactoryIsStatelessBetweenCalls() {
        // Call factory multiple times with different classes and ensure each result is independent.
        Object map1 = createInstance(Map.class);
        Object map2 = createInstance(NavigableMap.class);
        Object map3 = createInstance(SortedMap.class);

        assertNotSame(map1, map2);
        assertNotSame(map2, map3);
        assertNotSame(map1, map3);
    }

    // The ClassFactory interface also defines default methods; we verify they retain defaults.
    @Test
    public void testDefaultMethodsDoNotThrow() {
        // isObjectFinal default returns false (from interface default); call to ensure no NPE.
        assertFalse(factory.isObjectFinal());

        // gatherRemainingValues default does nothing; just ensure it can be called without exception.
        factory.gatherRemainingValues(null, null, Collections.emptyList(), Collections.emptySet());
    }
}
