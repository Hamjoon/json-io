package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseMap_11_SDTest {

    /**
     * A minimal concrete implementation of {@link Resolver}.  The current
     * version of json‑io makes {@code Resolver} abstract (it expects the
     * concrete subclass to provide object/array resolution).  For the purpose
     * of this test we only need the {@code traverseMap} behaviour, so the
     * abstract methods are implemented as no‑ops that simply return the
     * supplied value.
     */
    private static class TestResolver extends Resolver {
        @Override
        protected Object resolveObject(Map<String, Object> map, Class<?> type) throws Exception {
            // No special handling required for this test – just return the map.
            return map;
        }

        @Override
        protected Object resolveArray(List<Object> list, Class<?> type) throws Exception {
            // No special handling required for this test – just return the list.
            return list;
        }
    }

    @Test
    public void testTraverseMap() throws Exception {
        // -----------------------------------------------------------------
        // Build a map that mimics the JSON structure the original test used.
        // It contains a special "$id" entry that Resolver should store in
        // its internal id‑map, plus a couple of regular properties.
        // -----------------------------------------------------------------
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("$id", 1);                 // the identifier that Resolver should store
        jsonMap.put("firstName", "John");      // a regular property
        jsonMap.put("age", 30);                // another regular property

        // -----------------------------------------------------------------
        // Create a concrete Resolver instance (the class under test)
        // -----------------------------------------------------------------
        Resolver resolver = new TestResolver();

        // -----------------------------------------------------------------
        // Invoke the protected method traverseMap(Map<String,Object>) via reflection
        // -----------------------------------------------------------------
        Method traverseMap = Resolver.class.getDeclaredMethod("traverseMap", Map.class);
        traverseMap.setAccessible(true);
        traverseMap.invoke(resolver, jsonMap);

        // -----------------------------------------------------------------
        // After traversal the Resolver must have stored the created map
        // under the supplied $id (1) in its internal id‑map.
        // -----------------------------------------------------------------
        Field idMapField = Resolver.class.getDeclaredField("idMap");
        idMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> idMap = (Map<Integer, Object>) idMapField.get(resolver);

        // Verify that the id‑map contains the entry we expect
        assertNotNull("Resolver's idMap should not be null after traversal", idMap);
        assertTrue("Resolver's idMap should contain key 1", idMap.containsKey(1));

        Object stored = idMap.get(1);
        assertTrue("Stored object should be a Map", stored instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> storedMap = (Map<String, Object>) stored;

        // The stored map must contain the original properties (without $id)
        assertEquals("John", storedMap.get("firstName"));
        assertEquals(30, storedMap.get("age"));
        // $id should not be present in the resolved map
        assertFalse("Resolved map must not contain $id key", storedMap.containsKey("$id"));
    }
}
