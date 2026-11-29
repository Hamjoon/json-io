package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

/**
 * Tests for {@link Resolver#createInstance(com.cedarsoftware.io.JsonObject)}.
 */
public class Resolver_createInstance_12_SDTest {

    @Test
    public void testCreateInstance() {
        // Arrange: build a JsonObject that explicitly specifies the type to be created.
        JsonObject json = new JsonObject();
        json.put("@type", "java.util.ArrayList");   // fully‑qualified class name

        // Act: ask the Resolver to create an instance based on the JsonObject.
        Resolver resolver = new DefaultResolver();   // DefaultResolver is a concrete implementation
        Object instance = resolver.createInstance(json);

        // Assert: the returned object should be a (empty) ArrayList.
        assertNotNull("Resolver returned null", instance);
        assertTrue("Resolver did not create an ArrayList", instance instanceof ArrayList);
        assertEquals("Newly created list should be empty", 0, ((ArrayList<?>) instance).size());
    }
}
