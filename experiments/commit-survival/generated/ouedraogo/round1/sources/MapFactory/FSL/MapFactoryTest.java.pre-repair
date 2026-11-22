package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapFactoryTest {

    private final MapFactory factory = new MapFactory();

    /**
     * Helper that invokes newInstance with null JsonObject and Resolver
     * (the factory does not use them).
     */
    private Object create(Class<?> clazz) {
        return factory.newInstance(clazz, null, null);
    }

    // -----------------------------------------------------------------
    // Positive path tests – verify the concrete type returned for each
    // supported interface hierarchy.
    // -----------------------------------------------------------------

    @Test
    public void createsTreeMapForNavigableMapInterface() {
        Object result = create(NavigableMap.class);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        // TreeMap should be empty initially
        assertTrue(((TreeMap<?, ?>) result).isEmpty());
    }

    @Test
    public void createsTreeMapForNavigableMapImplementation() {
        // TreeMap itself implements NavigableMap
        Object result = create(TreeMap.class);
        assertTrue(result instanceof TreeMap);
        TreeMap<Integer, String> map = (TreeMap<Integer, String>) result;
        // Verify natural ordering behaviour
        map.put(5, "five");
        map.put(2, "two");
        map.put(9, "nine");
        assertArrayEquals(new Integer[]{2,5,9}, map.keySet().toArray(new Integer[0]));
    }

    @Test
    public void createsTreeMapForSortedMapWhenNotNavigable() {
        // The synchronized wrapper implements SortedMap but NOT NavigableMap
        SortedMap<Integer, String> syncSorted = Collections.synchronizedSortedMap(new TreeMap<>());
        Class<?> clazz = syncSorted.getClass();

        Object result = create(clazz);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        TreeMap<Integer, String> map = (TreeMap<Integer, String>) result;
        assertTrue(map.isEmpty());
    }

    @Test
    public void createsLinkedHashMapForMapInterface() {
        Object result = create(Map.class);
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
        assertTrue(((LinkedHashMap<?, ?>) result).isEmpty());
    }

    @Test
    public void createsLinkedHashMapForMapImplementation() {
        // LinkedHashMap implements Map but not SortedMap/NavigableMap
        Object result = create(LinkedHashMap.class);
        assertTrue(result instanceof LinkedHashMap);
        LinkedHashMap<String, Integer> map = (LinkedHashMap<String, Integer>) result;

        // Verify insertion order is preserved
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);
        assertArrayEquals(new String[]{"first","second","third"},
                map.keySet().toArray(new String[0]));
    }

    // -----------------------------------------------------------------
    // Negative path tests – verify exception handling for unsupported
    // classes.
    // -----------------------------------------------------------------

    @Test(expected = JsonIoException.class)
    public void throwsExceptionForNonMapClass() {
        // String does not implement Map, SortedMap or NavigableMap
        factory.newInstance(String.class, null, null);
    }

    @Test
    public void exceptionMessageContainsClassName() {
        try {
            factory.newInstance(Integer.class, null, null);
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(),
                    org.hamcrest.Matchers.containsString(Integer.class.getName()));
        }
    }

    // -----------------------------------------------------------------
    // Defensive tests – ensure method behaves as expected with null
    // arguments (null Class leads to NPE, which is acceptable as per
    // JDK contract of Class.isAssignableFrom).
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void nullClassThrowsNullPointerException() {
        factory.newInstance(null, null, null);
    }
}
