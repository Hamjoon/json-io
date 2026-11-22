package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.NavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyNavigableMapFactoryTest {

    /**
     * Expert 1 – basic happy‑path: the factory must always return an empty
     * NavigableMap regardless of the supplied arguments.
     */
    @Test
    public void testNewInstanceReturnsEmptyNavigableMap() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();

        // Normal usage – give a concrete class, a fresh JsonObject and a null resolver.
        NavigableMap<?,?> map = (NavigableMap<?,?>) factory.newInstance(
                java.util.TreeMap.class,
                new JsonObject(),
                null);

        assertNotNull("Factory must never return null", map);
        assertTrue("Returned map must be a NavigableMap", map instanceof NavigableMap);
        assertTrue("Returned map must be empty", map.isEmpty());
        assertEquals("Size must be 0", 0, map.size());
    }

    /**
     * Expert 2 – immutability check: Collections.emptyNavigableMap() returns an
     * immutable singleton. Any mutating operation must throw
     * UnsupportedOperationException.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedMapIsImmutable() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();
        NavigableMap<String, String> map = (NavigableMap<String, String>) factory.newInstance(
                null,
                new JsonObject(),
                null);

        // Attempt to modify – should throw.
        map.put("key", "value");
    }

    /**
     * Expert 3 – identity & parameter‑ignorance: the factory should ignore all
     * parameters and always return the same singleton instance.
     */
    @Test
    public void testSingletonIdentityAndParameterIgnorance() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();

        // Different combinations of arguments.
        NavigableMap<?,?> map1 = (NavigableMap<?,?>) factory.newInstance(
                java.util.TreeMap.class,
                new JsonObject(),
                null);

        NavigableMap<?,?> map2 = (NavigableMap<?,?>) factory.newInstance(
                java.util.HashMap.class,
                new JsonObject(),
                new Resolver(null, null, null) { // minimal concrete subclass
                    @Override public void traverseFields(JsonObject jsonObj) {}
                    @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
                    @Override protected void traverseCollection(JsonObject jsonObj) {}
                    @Override protected void traverseArray(JsonObject jsonObj) {}
                });

        // The factory must return the same singleton instance each time.
        assertSame("Factory must return the same singleton instance", map1, map2);
        assertSame("Singleton must be the same as Collections.emptyNavigableMap()", map1,
                Collections.emptyNavigableMap());
    }

    /**
     * Additional edge case – passing a JsonObject that already contains data.
     * The factory should still return an empty map and not try to copy the data.
     */
    @Test
    public void testJsonObjectWithContentIsIgnored() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();

        JsonObject populated = new JsonObject();
        populated.put("someKey", "someValue"); // JsonObject implements Map

        NavigableMap<?,?> result = (NavigableMap<?,?>) factory.newInstance(
                java.util.TreeMap.class,
                populated,
                null);

        assertTrue("Result must be empty even when JsonObject has entries", result.isEmpty());
    }

    /**
     * Edge case – null class argument. The method must still succeed.
     */
    @Test
    public void testNullClassArgument() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();

        NavigableMap<?,?> map = (NavigableMap<?,?>) factory.newInstance(
                null,
                new JsonObject(),
                null);

        assertNotNull("Map must not be null when class argument is null", map);
        assertTrue("Map must be empty", map.isEmpty());
    }
}
