package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class Resolver_createInstance_11_SDTest {

    @Test
    public void testCreateInstance() {
        // Arrange – build a JsonObject that explicitly specifies the type to be created.
        JsonObject json = new JsonObject();
        json.put("@type", "java.util.ArrayList");   // fully‑qualified class name

        // Act – ask the Resolver to create an instance based on the JsonObject.
        Resolver resolver = new Resolver();               // create a Resolver instance
        Object result = resolver.createInstance(json);    // invoke the instance method

        // Assert – the returned object must be an empty ArrayList.
        assertNotNull("Resolver returned null", result);
        assertTrue("Result should be an ArrayList", result instanceof List);
        assertTrue("The created list should be empty", ((List<?>) result).isEmpty());

        // Additionally verify that the concrete class is exactly java.util.ArrayList.
        assertEquals("java.util.ArrayList", result.getClass().getName());
    }
}
