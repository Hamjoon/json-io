package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseMap_11_SDTest {

    @Test
    public void testTraverseMap() throws Exception {
        // Build a JsonObject that represents a map with an $id entry.
        JsonReader.JsonObject jsonMap = new JsonReader.JsonObject();
        jsonMap.put("$id", 1);                 // the identifier that Resolver should store
        jsonMap.put("firstName", "John");      // a regular property
        jsonMap.put("age", 30);                // another regular property

        // Create a Resolver instance (the class under test)
        Resolver resolver = new Resolver();

        // -----------------------------------------------------------------
        // Invoke the protected method traverseMap(JsonObject) via reflection
        // -----------------------------------------------------------------
        Method traverseMap = Resolver.class.getDeclaredMethod("traverseMap", JsonReader.JsonObject.class);
        traverseMap.setAccessible(true);
        traverseMap.invoke(resolver, jsonMap);

        // --------------------------------------------------------------
        // After traversal the Resolver must have stored the created map
        // under the supplied $id (1) in its internal id‑map.
        // --------------------------------------------------------------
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
