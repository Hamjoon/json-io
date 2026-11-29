package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_cleanup_9_STest {

    @Test
    public void testCleanup() throws Exception {
        // Arrange: create a Resolver and add a known object so internal maps are populated
        Resolver resolver = new Resolver();
        resolver.addObject(1, "testValue");   // public API used by JsonReader during deserialization

        // Verify that the internal id-to-object map contains the entry before cleanup
        Field idToObjectField = Resolver.class.getDeclaredField("idToObject");
        idToObjectField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> idToObjectMap = (Map<Integer, Object>) idToObjectField.get(resolver);
        assertNotNull("idToObject map should exist", idToObjectMap);
        assertEquals("Map should contain one entry before cleanup", 1, idToObjectMap.size());

        // Also verify the object-to-id map (if present) is populated
        Field objectToIdField = null;
        Map<Object, Integer> objectToIdMap = null;
        try {
            objectToIdField = Resolver.class.getDeclaredField("objectToId");
            objectToIdField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Object, Integer> tmp = (Map<Object, Integer>) objectToIdField.get(resolver);
            objectToIdMap = tmp;
            assertNotNull("objectToId map should exist", objectToIdMap);
            assertEquals("Map should contain one entry before cleanup", 1, objectToIdMap.size());
        } catch (NoSuchFieldException ignored) {
            // Some versions of Resolver may not have this field; that's fine.
        }

        // Act: invoke the protected cleanup() method via reflection
        Method cleanupMethod = Resolver.class.getDeclaredMethod("cleanup");
        cleanupMethod.setAccessible(true);
        cleanupMethod.invoke(resolver);

        // Assert: internal maps are cleared after cleanup
        assertTrue("idToObject map should be empty after cleanup", idToObjectMap.isEmpty());

        if (objectToIdMap != null) {
            assertTrue("objectToId map should be empty after cleanup", objectToIdMap.isEmpty());
        }
    }
}
