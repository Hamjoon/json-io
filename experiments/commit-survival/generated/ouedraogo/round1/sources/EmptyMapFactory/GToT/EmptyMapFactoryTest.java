package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyMapFactoryTest {

    /**
     * Basic functionality test – the factory must always return an empty,
     * immutable map regardless of the supplied arguments.
     */
    @Test
    public void testNewInstanceReturnsEmptyImmutableMap() {
        EmptyMapFactory factory = new EmptyMapFactory();

        // Normal (non‑null) arguments – the concrete values are irrelevant.
        JsonObject dummyJson = new JsonObject();       // empty JsonObject
        Resolver dummyResolver = null;                // we cannot instantiate Resolver (abstract)

        Object result = factory.newInstance(Map.class, dummyJson, dummyResolver);

        // The result must be a Map and must be the standard empty map from Collections.
        assertTrue("Result should be a Map", result instanceof Map);
        Map<?, ?> map = (Map<?, ?>) result;

        // Verify it is empty and immutable.
        assertTrue("Map should be empty", map.isEmpty());
        assertEquals("Map size should be 0", 0, map.size());

        // The map returned by Collections.emptyMap() is a singleton; verify identity if possible.
        assertSame("Should be the same instance as Collections.emptyMap()", Collections.emptyMap(), map);
    }

    /**
     * Edge‑case test – all parameters are null. The method must still return the
     * same empty immutable map without throwing NullPointerException.
     */
    @Test
    public void testNewInstanceWithNullArguments() {
        EmptyMapFactory factory = new EmptyMapFactory();

        Object result = factory.newInstance(null, null, null);

        assertTrue("Result should be a Map even when arguments are null", result instanceof Map);
        Map<?, ?> map = (Map<?, ?>) result;
        assertTrue("Map should be empty", map.isEmpty());
    }

    /**
     * Verify that the returned map is truly immutable – any mutating operation
     * must throw UnsupportedOperationException.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedMapIsUnmodifiable_put() {
        EmptyMapFactory factory = new EmptyMapFactory();
        Map<?, ?> map = (Map<?, ?>) factory.newInstance(null, null, null);
        // This should throw UnsupportedOperationException.
        map.put("key", "value");
    }

    /**
     * Verify that other mutating operations also fail.
     */
    @Test
    public void testReturnedMapIsUnmodifiable_otherMutations() {
        EmptyMapFactory factory = new EmptyMapFactory();
        Map<?, ?> map = (Map<?, ?>) factory.newInstance(null, null, null);

        // remove()
        try {
            map.remove("any");
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // putAll()
        try {
            map.putAll(Collections.singletonMap("k", "v"));
            fail("putAll() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // clear()
        try {
            map.clear();
            fail("clear() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /**
     * Ensure that successive calls return the same singleton instance.
     */
    @Test
    public void testSingletonBehaviorAcrossCalls() {
        EmptyMapFactory factory = new EmptyMapFactory();

        Map<?, ?> first = (Map<?, ?>) factory.newInstance(null, null, null);
        Map<?, ?> second = (Map<?, ?>) factory.newInstance(String.class, new JsonObject(), null);
        Map<?, ?> third = (Map<?, ?>) factory.newInstance(Integer.class, null, null);

        assertSame("All calls should return the same singleton instance", first, second);
        assertSame("All calls should return the same singleton instance", first, third);
    }
}
