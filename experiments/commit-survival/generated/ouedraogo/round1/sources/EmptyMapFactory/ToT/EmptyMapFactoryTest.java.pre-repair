package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyMapFactoryTest {

    private final EmptyMapFactory factory = new EmptyMapFactory();

    /**
     * Verify that {@code newInstance} returns a non‑null, empty, immutable map
     * regardless of the supplied arguments (including {@code null} values).
     */
    @Test
    public void testNewInstanceReturnsEmptyImmutableMap() {
        // Act
        Object result = factory.newInstance(null, null, null);

        // Assert – result is a Map
        assertNotNull("Factory should never return null", result);
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) result;

        // Assert – map is empty
        assertTrue("Map should be empty", map.isEmpty());
        assertEquals("Map size should be 0", 0, map.size());

        // Assert – map is the standard Collections.emptyMap()
        assertSame("Factory should return the singleton emptyMap instance",
                Collections.emptyMap(), map);

        // Assert – map is immutable (UnsupportedOperationException on mutation)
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

        try {
            map.clear();
            fail("Expected UnsupportedOperationException when trying to clear the empty map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * The factory should ignore the supplied {@code Class} argument – it always
     * returns the same empty map instance.
     */
    @Test
    public void testClassArgumentIsIgnored() {
        Map<?, ?> mapFromMapClass = (Map<?, ?>) factory.newInstance(Map.class, null, null);
        Map<?, ?> mapFromStringClass = (Map<?, ?>) factory.newInstance(String.class, null, null);
        Map<?, ?> mapFromObjectClass = (Map<?, ?>) factory.newInstance(Object.class, null, null);

        // All returned maps must be the same singleton instance
        assertSame(mapFromMapClass, mapFromStringClass);
        assertSame(mapFromMapClass, mapFromObjectClass);
    }

    /**
     * Verify that passing a non‑null {@link JsonObject} and {@link Resolver}
     * does not affect the result.
     */
    @Test
    public void testNonNullJsonObjectAndResolverAreIgnored() {
        JsonObject dummyJson = new JsonObject(); // empty JsonObject, safe to use
        Resolver dummyResolver = null; // Resolver is abstract; passing null is permissible

        Map<?, ?> map = (Map<?, ?>) factory.newInstance(Map.class, dummyJson, dummyResolver);
        assertSame("Result should still be the singleton emptyMap", Collections.emptyMap(), map);
    }

    /**
     * Repeated invocations must consistently return the same immutable empty map.
     */
    @Test
    public void testRepeatedInvocationsReturnSameInstance() {
        for (int i = 0; i < 5; i++) {
            Object result = factory.newInstance(Map.class, null, null);
            assertSame("Each call should return the same singleton instance", Collections.emptyMap(), result);
        }
    }
}
