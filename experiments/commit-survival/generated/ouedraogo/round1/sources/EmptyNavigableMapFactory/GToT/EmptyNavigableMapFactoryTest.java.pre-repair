package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.Collections;
import java.util.NavigableMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EmptyNavigableMapFactoryTest {

    /** A minimal concrete Resolver – the factory does not use it, but the
     *  signature requires a non‑null instance for some tests. */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            // Pass nulls because the factory never touches the resolver.
            super(null, null, null);
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { /* no‑op */ }
    }

    private final EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();
    private final Resolver dummyResolver = new DummyResolver();

    /**
     * Basic happy‑path test: the factory must return an empty, immutable
     * {@link NavigableMap}.
     */
    @Test
    public void testNewInstanceReturnsEmptyNavigableMap() {
        JsonObject jsonObject = new JsonObject(); // content is irrelevant
        Object result = factory.newInstance(Object.class, jsonObject, dummyResolver);

        assertNotNull("Factory should never return null", result);
        assertTrue("Result must be a NavigableMap", result instanceof NavigableMap);
        NavigableMap<?, ?> map = (NavigableMap<?, ?>) result;

        // Verify that the map is empty
        assertTrue("Map should be empty", map.isEmpty());
        assertEquals("Size must be 0", 0, map.size());

        // Verify immutability – any mutating operation must throw
        try {
            map.put("key", "value");
            fail("Expected UnsupportedOperationException when trying to modify the empty map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            map.remove("key");
            fail("Expected UnsupportedOperationException when trying to remove from the empty map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * The factory ignores all parameters – passing different class objects,
     * a {@code null} {@link JsonObject}, or a {@code null} resolver must still
     * produce the same empty map.
     */
    @Test
    public void testNewInstanceIgnoresParameters() {
        // Different class types
        Object map1 = factory.newInstance(String.class, new JsonObject(), dummyResolver);
        Object map2 = factory.newInstance(Map.class, new JsonObject(), dummyResolver);
        Object map3 = factory.newInstance(Integer.class, null, null);   // nulls are allowed

        assertTrue(map1 instanceof NavigableMap);
        assertTrue(map2 instanceof NavigableMap);
        assertTrue(map3 instanceof NavigableMap);

        assertTrue(((NavigableMap<?, ?>) map1).isEmpty());
        assertTrue(((NavigableMap<?, ?>) map2).isEmpty());
        assertTrue(((NavigableMap<?, ?>) map3).isEmpty());
    }

    /**
     * {@link Collections#emptyNavigableMap()} returns a singleton instance.
     * Verify that repeated calls to the factory yield the identical object.
     */
    @Test
    public void testSingletonBehavior() {
        Object first = factory.newInstance(Object.class, new JsonObject(), dummyResolver);
        Object second = factory.newInstance(Object.class, new JsonObject(), dummyResolver);
        assertSame("Factory should return the same singleton instance each time", first, second);
    }

    /**
     * Edge case: ensure that the returned map indeed implements {@link java.util.SortedMap}
     * as part of the {@link NavigableMap} contract.
     */
    @Test
    public void testReturnedMapImplementsSortedMap() {
        Object result = factory.newInstance(Object.class, new JsonObject(), dummyResolver);
        assertTrue("Result should also be a SortedMap", result instanceof java.util.SortedMap);
    }
}
