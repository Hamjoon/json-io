package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.NavigableMap;
import java.util.NoSuchElementException;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyNavigableMapFactoryTest {

    /**
     * Verify that {@code newInstance} returns the singleton empty navigable map
     * regardless of the arguments supplied.
     */
    @Test
    public void testNewInstanceReturnsEmptyNavigableMap() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();

        // The method ignores its parameters – we can safely pass nulls.
        Object result = factory.newInstance(null, null, null);

        assertNotNull("Factory must not return null", result);
        assertTrue("Result must be a NavigableMap", result instanceof NavigableMap);
        NavigableMap<?, ?> map = (NavigableMap<?, ?>) result;

        // The map must be empty.
        assertTrue("Empty navigable map should be empty", map.isEmpty());

        // The map must be the same instance that Collections.emptyNavigableMap() returns.
        assertSame("Factory should return the Collections singleton",
                Collections.emptyNavigableMap(), map);
    }

    /**
     * Verify that multiple calls to {@code newInstance} return the *same* map instance.
     */
    @Test
    public void testSingletonBehaviour() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();

        NavigableMap<?, ?> first = (NavigableMap<?, ?>) factory.newInstance(String.class, new JsonObject(), null);
        NavigableMap<?, ?> second = (NavigableMap<?, ?>) factory.newInstance(Integer.class, new JsonObject(), null);

        assertSame("Both calls must return the same singleton instance", first, second);
    }

    /**
     * The map returned by {@code Collections.emptyNavigableMap()} is immutable.
     * Attempting to modify it must throw {@link UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testMapIsUnmodifiable_put() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();
        NavigableMap<String, String> map = (NavigableMap<String, String>) factory.newInstance(null, null, null);
        map.put("key", "value"); // should throw
    }

    /**
     * Verify that removal also fails with {@link UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testMapIsUnmodifiable_remove() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();
        NavigableMap<String, String> map = (NavigableMap<String, String>) factory.newInstance(null, null, null);
        map.remove("any"); // should throw
    }

    /**
     * The empty navigable map implements all {@link NavigableMap} navigation methods.
     * For an empty map, operations like {@code firstKey()} must throw {@link NoSuchElementException}.
     */
    @Test
    public void testNavigableOperationsOnEmptyMap() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();
        NavigableMap<Integer, String> map = (NavigableMap<Integer, String>) factory.newInstance(null, null, null);

        // The map is empty, so firstKey/lastKey should throw NoSuchElementException.
        try {
            map.firstKey();
            fail("firstKey() on an empty map must throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        try {
            map.lastKey();
            fail("lastKey() on an empty map must throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Navigational queries should return null when there is no element.
        assertNull("lowerEntry on empty map must return null", map.lowerEntry(10));
        assertNull("higherEntry on empty map must return null", map.higherEntry(10));
    }

    /**
     * Ensure that passing a non‑null {@link JsonObject} and a mock {@link Resolver}
     * does not affect the result. The factory does not use these arguments.
     */
    @Test
    public void testWithNonNullArguments() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();

        JsonObject dummyJson = new JsonObject(); // real instance, no special state required
        Resolver dummyResolver = new Resolver(null, null, null) {
            // All abstract methods are left unimplemented because they are never invoked
            // by the factory under test.
        };

        NavigableMap<?, ?> map = (NavigableMap<?, ?>) factory.newInstance(Object.class, dummyJson, dummyResolver);
        assertSame("Result must still be the singleton empty map", Collections.emptyNavigableMap(), map);
    }
}
