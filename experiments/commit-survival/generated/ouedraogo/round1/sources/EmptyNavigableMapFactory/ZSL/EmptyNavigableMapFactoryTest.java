package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.Collections;
import java.util.NavigableMap;

import static org.junit.Assert.*;

public class EmptyNavigableMapFactoryTest {

    /**
     * Helper method to create a fresh factory instance.
     */
    private EmptyNavigableMapFactory createFactory() {
        return new EmptyNavigableMapFactory();
    }

    /**
     * Verify that {@code newInstance} returns an empty {@link NavigableMap}
     * regardless of the supplied arguments.
     */
    @Test
    public void testNewInstanceReturnsEmptyNavigableMap() {
        EmptyNavigableMapFactory factory = createFactory();

        // Use a variety of dummy arguments – they should have no effect
        Class<?> dummyClass = String.class;
        JsonObject dummyJson = new JsonObject(); // an empty JsonObject
        Resolver dummyResolver = null; // Resolver is abstract; null is acceptable because the method does not use it

        Object result = factory.newInstance(dummyClass, dummyJson, dummyResolver);

        // The returned object must be a NavigableMap
        assertTrue("Result should be an instance of NavigableMap", result instanceof NavigableMap);

        @SuppressWarnings("unchecked")
        NavigableMap<Object, Object> map = (NavigableMap<Object, Object>) result;

        // The map must be empty
        assertTrue("Map should be empty", map.isEmpty());
        assertEquals("Map size should be 0", 0, map.size());

        // The map should not contain any key/value
        assertFalse("Map should not contain any key", map.containsKey("anyKey"));
        assertNull("Getting any key should return null", map.get("anyKey"));
    }

    /**
     * The map returned by {@code Collections.emptyNavigableMap()} is immutable.
     * Verify that mutating operations throw {@link UnsupportedOperationException}.
     */
    @Test
    public void testReturnedMapIsImmutable() {
        EmptyNavigableMapFactory factory = createFactory();
        @SuppressWarnings("unchecked")
        NavigableMap<Object, Object> map = (NavigableMap<Object, Object>) factory.newInstance(Object.class, new JsonObject(), null);

        // Attempt to put a new entry
        try {
            map.put("key", "value");
            fail("Expected UnsupportedOperationException on put()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Attempt to remove an entry
        try {
            map.remove("key");
            fail("Expected UnsupportedOperationException on remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Attempt to clear the map
        try {
            map.clear();
            fail("Expected UnsupportedOperationException on clear()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * {@code Collections.emptyNavigableMap()} returns a singleton instance.
     * Ensure the factory returns the same singleton on repeated calls.
     */
    @Test
    public void testSingletonBehavior() {
        EmptyNavigableMapFactory factory = createFactory();

        @SuppressWarnings("unchecked")
        NavigableMap<Object, Object> first = (NavigableMap<Object, Object>) factory.newInstance(Object.class, new JsonObject(), null);
        @SuppressWarnings("unchecked")
        NavigableMap<Object, Object> second = (NavigableMap<Object, Object>) factory.newInstance(String.class, new JsonObject(), null);

        // They should be the exact same object (reference equality)
        assertSame("Factory should return the same singleton instance", first, second);
    }

    /**
     * Verify that the map returned by the factory is exactly the same instance
     * that {@link Collections#emptyNavigableMap()} provides.
     */
    @Test
    public void testMatchesCollectionsEmptyNavigableMap() {
        EmptyNavigableMapFactory factory = createFactory();

        @SuppressWarnings("unchecked")
        NavigableMap<Object, Object> factoryMap = (NavigableMap<Object, Object>) factory.newInstance(Object.class, new JsonObject(), null);
        NavigableMap<Object, Object> jdkMap = Collections.emptyNavigableMap();

        assertSame("Factory map should be the JDK emptyNavigableMap singleton", jdkMap, factoryMap);
    }

    /**
     * Ensure that passing a non‑null but irrelevant JsonObject does not change the result.
     */
    @Test
    public void testWithPopulatedJsonObjectDoesNotAffectResult() {
        EmptyNavigableMapFactory factory = createFactory();

        JsonObject populated = new JsonObject();
        populated.put("irrelevant", "value");

        @SuppressWarnings("unchecked")
        NavigableMap<Object, Object> map = (NavigableMap<Object, Object>) factory.newInstance(Object.class, populated, null);

        assertTrue("Resulting map must still be empty", map.isEmpty());
    }
}
