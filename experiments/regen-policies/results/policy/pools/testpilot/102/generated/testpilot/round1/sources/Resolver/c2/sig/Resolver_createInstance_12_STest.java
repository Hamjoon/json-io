package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

public class Resolver_createInstance_12_STest {

    @Test
    public void testCreateInstance() {
        // Arrange: build a JsonObject that represents an ArrayList instance
        JsonObject json = new JsonObject();
        json.put("@type", "java.util.ArrayList"); // the type marker used by Resolver

        // Act: ask the Resolver to create an instance from the JsonObject
        Resolver resolver = new Resolver();
        Object result = resolver.createInstance(json);

        // Assert: the result should be an empty ArrayList
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
        ArrayList<?> list = (ArrayList<?>) result;
        assertEquals("Newly created list should be empty", 0, list.size());
    }
}
