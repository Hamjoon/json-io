package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_cleanup_9_STest {

    @Test
    public void testCleanup() throws Exception {
        // ------------------------------------------------------------
        // Arrange: create a Resolver instance without invoking its constructor
        // ------------------------------------------------------------
        // Obtain the Unsafe instance (works on all supported JDKs for the purpose of this test)
        Field unsafeField = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);

        // Allocate a Resolver instance even though it is abstract
        Resolver resolver = (Resolver) unsafe.allocateInstance(Resolver.class);

        // ------------------------------------------------------------
        // Populate the internal id‑to‑object map directly via reflection
        // ------------------------------------------------------------
        Field idToObjectField = Resolver.class.getDeclaredField("idToObject");
        idToObjectField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> idToObjectMap = (Map<Integer, Object>) idToObjectField.get(resolver);
        if (idToObjectMap == null) {
            idToObjectMap = new HashMap<>();
            idToObjectField.set(resolver, idToObjectMap);
        }
        idToObjectMap.put(1, "testValue");

        // Verify the map is populated before cleanup
        assertNotNull("idToObject map should exist", idToObjectMap);
        assertEquals("Map should contain one entry before cleanup", 1, idToObjectMap.size());

        // ------------------------------------------------------------
        // Also populate the object‑to‑id map if the field exists
        // ------------------------------------------------------------
        Field objectToIdField = null;
        Map<Object, Integer> objectToIdMap = null;
        try {
            objectToIdField = Resolver.class.getDeclaredField("objectToId");
            objectToIdField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Object, Integer> tmp = (Map<Object, Integer>) objectToIdField.get(resolver);
            if (tmp == null) {
                tmp = new HashMap<>();
                objectToIdField.set(resolver, tmp);
            }
            objectToIdMap = tmp;
            objectToIdMap.put("testValue", 1);
            assertNotNull("objectToId map should exist", objectToIdMap);
            assertEquals("Map should contain one entry before cleanup", 1, objectToIdMap.size());
        } catch (NoSuchFieldException ignored) {
            // The field may not be present in some versions – that's acceptable.
        }

        // ------------------------------------------------------------
        // Act: invoke the protected cleanup() method via reflection
        // ------------------------------------------------------------
        Method cleanupMethod = Resolver.class.getDeclaredMethod("cleanup");
        cleanupMethod.setAccessible(true);
        cleanupMethod.invoke(resolver);

        // ------------------------------------------------------------
        // Assert: internal maps are cleared after cleanup
        // ------------------------------------------------------------
        assertTrue("idToObject map should be empty after cleanup", idToObjectMap.isEmpty());

        if (objectToIdMap != null) {
            assertTrue("objectToId map should be empty after cleanup", objectToIdMap.isEmpty());
        }
    }
}
