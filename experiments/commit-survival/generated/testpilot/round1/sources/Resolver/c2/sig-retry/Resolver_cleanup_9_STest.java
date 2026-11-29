package com.cedarsoftware.io;

import com.cedarsoftware.io.DefaultResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_cleanup_9_STest {

    @Test
    public void testCleanup() throws Exception {
        // Arrange – create a concrete Resolver and populate its internal caches
        Resolver resolver = new DefaultResolver();

        // Register a regular object (id -> object and object -> id)
        String testObj = "sample";
        resolver.registerObject(testObj, 42L);

        // Register a name -> object mapping
        resolver.registerName("myName", testObj);

        // Register a name -> JsonObject mapping
        JsonObject jsonObj = new JsonObject();
        resolver.registerJsonObject("myJson", jsonObj);

        // Verify that the internal maps have been populated
        assertMapNotEmpty(resolver, "objectToId");
        assertMapNotEmpty(resolver, "idToObject");
        assertMapNotEmpty(resolver, "nameToObject");
        assertMapNotEmpty(resolver, "nameToJsonObject");

        // Act – invoke the protected cleanup() method via reflection
        Method cleanup = Resolver.class.getDeclaredMethod("cleanup");
        cleanup.setAccessible(true);
        cleanup.invoke(resolver);

        // Assert – after cleanup all internal maps should be empty (or null)
        assertMapEmpty(resolver, "objectToId");
        assertMapEmpty(resolver, "idToObject");
        assertMapEmpty(resolver, "nameToObject");
        assertMapEmpty(resolver, "nameToJsonObject");
    }

    /**
     * Helper that asserts a private field of type Map is not empty.
     */
    @SuppressWarnings("unchecked")
    private void assertMapNotEmpty(Resolver resolver, String fieldName) throws Exception {
        Field f = Resolver.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        Object value = f.get(resolver);
        assertNotNull("Field '" + fieldName + "' should not be null before cleanup", value);
        assertTrue("Field '" + fieldName + "' should be a Map", value instanceof Map);
        Map<Object, Object> map = (Map<Object, Object>) value;
        assertFalse("Map '" + fieldName + "' should contain entries before cleanup", map.isEmpty());
    }

    /**
     * Helper that asserts a private field of type Map is empty (or null after cleanup).
     */
    @SuppressWarnings("unchecked")
    private void assertMapEmpty(Resolver resolver, String fieldName) throws Exception {
        Field f = Resolver.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        Object value = f.get(resolver);
        // Some implementations set the map reference to null after cleanup; treat that as empty.
        if (value == null) {
            return;
        }
        assertTrue("Field '" + fieldName + "' should be a Map", value instanceof Map);
        Map<Object, Object> map = (Map<Object, Object>) value;
        assertTrue("Map '" + fieldName + "' should be empty after cleanup", map.isEmpty());
    }
}
