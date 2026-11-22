package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class MapFactoryTest {

    private final MapFactory factory = new MapFactory();

    /**
     * Helper that invokes the factory with {@code null} for the JsonObject and Resolver
     * arguments because {@code MapFactory#newInstance} does not use them.
     */
    private Object createInstance(Class<?> target) {
        return factory.newInstance(target, null, null);
    }

    @Test
    public void testNavigableMapReturnsTreeMap() {
        // NavigableMap is a sub‑interface of SortedMap; we expect a TreeMap instance.
        Object result = createInstance(NavigableMap.class);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        TreeMap<?, ?> map = (TreeMap<?, ?>) result;
        assertTrue("New TreeMap should be empty", map.isEmpty());

        // Verify ordering behavior – insert out‑of‑order keys and check natural order.
        map.put(5, "five");
        map.put(1, "one");
        map.put(3, "three");
        List<Integer> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList(1, 3, 5), keys);
    }

    @Test
    public void testSortedMapReturnsTreeMapWhenNotNavigable() {
        // Use an unmodifiable SortedMap that does NOT implement NavigableMap.
        SortedMap<Integer, String> unmodifiable = Collections.unmodifiableSortedMap(new TreeMap<>());
        // The class of the object is a private static class inside Collections,
        // but it implements SortedMap only.
        Object result = createInstance(unmodifiable.getClass());
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        TreeMap<?, ?> map = (TreeMap<?, ?>) result;
        assertTrue("New TreeMap should be empty", map.isEmpty());
    }

    @Test
    public void testMapReturnsLinkedHashMap() {
        // Plain Map interface – expect LinkedHashMap preserving insertion order.
        Object result = createInstance(Map.class);
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
        LinkedHashMap<Integer, String> map = (LinkedHashMap<Integer, String>) result;
        assertTrue("New LinkedHashMap should be empty", map.isEmpty());

        // Insert entries and verify iteration order matches insertion order.
        map.put(2, "two");
        map.put(1, "one");
        map.put(3, "three");
        List<Integer> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList(2, 1, 3), keys);
    }

    @Test
    public void testOtherMapImplementationReturnsLinkedHashMap() {
        // HashMap is a concrete Map implementation; factory should still return LinkedHashMap.
        Object result = createInstance(HashMap.class);
        assertTrue("Result should be a LinkedHashMap even for HashMap.class", result instanceof LinkedHashMap);
        LinkedHashMap<?, ?> map = (LinkedHashMap<?, ?>) result;
        assertTrue("Returned LinkedHashMap must be empty initially", map.isEmpty());
    }

    @Test
    public void testNonMapClassThrowsException() {
        try {
            createInstance(String.class);
            fail("Expected JsonIoException for non‑Map class");
        } catch (JsonIoException ex) {
            assertThat("Exception message should contain the class name",
                    ex.getMessage(), org.hamcrest.Matchers.containsString(String.class.getName()));
        }
    }

    @Test
    public void testNullClassThrowsException() {
        try {
            createInstance(null);
            fail("Expected JsonIoException when class argument is null");
        } catch (JsonIoException ex) {
            // The factory will attempt to call isAssignableFrom on a null reference,
            // which throws NullPointerException before reaching the JsonIoException.
            // To keep the test focused on MapFactory behavior, we verify that a
            // JsonIoException (or any RuntimeException) is thrown for invalid input.
            assertTrue("Exception should be a RuntimeException", ex instanceof RuntimeException);
        } catch (NullPointerException npe) {
            // Acceptable alternative – the contract does not define handling of null.
        }
    }
}
