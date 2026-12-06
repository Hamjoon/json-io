package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.util.NavigableMap;
import java.util.Collections;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link EmptyNavigableMapFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic contract of {@code newInstance}</li>
 *   <li>Verification that parameters are ignored (including {@code null}s)</li>
 *   <li>Immutability of the returned map</li>
 *   <li>Singleton nature of {@code Collections.emptyNavigableMap()}</li>
 * </ul>
 */
public class EmptyNavigableMapFactoryTest {

    /**
     * Helper concrete Resolver implementation required only because {@code Resolver} is abstract.
     * All abstract methods are given no‑op implementations because the factory under test never
     * calls them.
     */
    private static class DummyResolver extends Resolver {
        DummyResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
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
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            // no‑op
        }
    }

    /**
     * Verify that {@code newInstance} returns a non‑null, empty {@link NavigableMap}
     * and that the map is indeed the singleton returned by {@code Collections.emptyNavigableMap()}.
     */
    @Test
    public void testNewInstanceReturnsEmptyNavigableMap() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();

        // Use a regular (non‑null) set of arguments – they are ignored by the implementation
        JsonObject dummyJson = new JsonObject();
        Resolver dummyResolver = new DummyResolver();

        Object result = factory.newInstance(String.class, dummyJson, dummyResolver);

        assertNotNull("Factory should never return null", result);
        assertTrue("Result should be an instance of NavigableMap", result instanceof NavigableMap);
        assertTrue("Returned map must be empty", ((NavigableMap<?, ?>) result).isEmpty());

        // Verify that the map is the exact singleton instance from Collections
        NavigableMap<?, ?> expected = Collections.emptyNavigableMap();
        assertSame("Factory should return the Collections.emptyNavigableMap singleton", expected, result);
    }

    /**
     * The factory must tolerate {@code null} arguments – it should still return the empty map.
     */
    @Test
    public void testNewInstanceIgnoresNullParameters() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();

        // All three arguments are null
        Object result = factory.newInstance(null, null, null);

        assertNotNull("Result must not be null when all arguments are null", result);
        assertTrue("Result must be a NavigableMap", result instanceof NavigableMap);
        assertTrue("Returned map must be empty", ((NavigableMap<?, ?>) result).isEmpty());

        // Confirm singleton identity again
        assertSame("Result should still be the singleton emptyNavigableMap", Collections.emptyNavigableMap(), result);
    }

    /**
     * The map returned by {@code Collections.emptyNavigableMap()} is immutable.
     * Attempting to modify it must throw {@link UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedMapIsImmutable() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();

        @SuppressWarnings("unchecked")
        NavigableMap<String, String> map = (NavigableMap<String, String>)
                factory.newInstance(Object.class, new JsonObject(), null);

        // This operation must fail
        map.put("key", "value");
    }

    /**
     * Multiple calls to {@code newInstance} must return the same singleton instance.
     */
    @Test
    public void testMultipleCallsReturnSameInstance() {
        EmptyNavigableMapFactory factory = new EmptyNavigableMapFactory();

        Object first = factory.newInstance(Integer.class, new JsonObject(), null);
        Object second = factory.newInstance(Double.class, null, new DummyResolver());

        assertSame("Subsequent calls should return the same singleton instance", first, second);
    }
}
