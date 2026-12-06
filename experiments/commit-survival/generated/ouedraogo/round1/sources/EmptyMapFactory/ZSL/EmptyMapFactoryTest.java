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
     * Verify that {@code newInstance} always returns the singleton empty map
     * regardless of the supplied arguments.
     */
    @Test
    public void testNewInstanceReturnsEmptyMapSingleton() {
        // First call with all null arguments
        Object result1 = factory.newInstance(null, null, null);
        assertNotNull("Result should never be null", result1);
        assertTrue("Result must be a Map", result1 instanceof Map);
        assertSame("Should be the Collections.emptyMap() singleton",
                Collections.emptyMap(), result1);

        // Second call with dummy arguments
        Class<?> dummyClass = Dummy.class;
        JsonObject dummyJson = new JsonObject(); // JsonObject has a public no‑arg ctor
        Resolver dummyResolver = null; // resolver is not used, null is acceptable

        Object result2 = factory.newInstance(dummyClass, dummyJson, dummyResolver);
        assertSame("Subsequent calls must return the same singleton instance",
                result1, result2);
    }

    /**
     * The map returned by {@code newInstance} must be empty.
     */
    @Test
    public void testReturnedMapIsEmpty() {
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) factory.newInstance(null, null, null);
        assertTrue("Map should be empty", map.isEmpty());
        assertEquals("Size must be zero", 0, map.size());
    }

    /**
     * The map returned must be immutable – any mutating operation should throw
     * {@link UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedMapIsUnmodifiable_put() {
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) factory.newInstance(null, null, null);
        map.put("key", "value"); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedMapIsUnmodifiable_remove() {
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) factory.newInstance(null, null, null);
        map.remove("any"); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedMapIsUnmodifiable_clear() {
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) factory.newInstance(null, null, null);
        map.clear(); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedMapIsUnmodifiable_putAll() {
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) factory.newInstance(null, null, null);
        map.putAll(Collections.singletonMap("k", "v")); // should throw
    }

    /**
     * Verify that the concrete class of the returned map is the internal
     * {@code Collections.EmptyMap} implementation.
     */
    @Test
    public void testReturnedMapConcreteClass() {
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) factory.newInstance(null, null, null);
        String className = map.getClass().getName();
        // The exact class name is implementation‑specific but for the JDK it is:
        // java.util.Collections$EmptyMap
        assertTrue("Class name should indicate an EmptyMap implementation",
                className.contains("EmptyMap"));
    }

    // A simple dummy class used only to prove that the 'Class' argument is ignored.
    private static class Dummy {
        // no content needed
    }
}
