package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class ThrowableFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange: create a ThrowableFactory and a JsonObject that mimics the JSON representation
        ThrowableFactory factory = new ThrowableFactory();

        JsonObject json = new JsonObject();
        // The factory expects a "message" property (the exact name is based on the library's conventions)
        json.put("message", "Test exception message");

        // Provide a minimal Resolver implementation that safely returns null for any conversion request.
        Resolver resolver = (JsonObject j, Type t) -> null;

        // Act: ask the factory to create an IllegalArgumentException from the JSON
        Object result = factory.newInstance(IllegalArgumentException.class, json, resolver);

        // Assert: the result should be an IllegalArgumentException with the supplied message
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not an IllegalArgumentException", result instanceof IllegalArgumentException);
        IllegalArgumentException ex = (IllegalArgumentException) result;
        assertEquals("Exception message does not match", "Test exception message", ex.getMessage());

        // Additional check: the factory should also be able to create a RuntimeException with no message
        JsonObject emptyJson = new JsonObject(); // no "message" entry
        Object result2 = factory.newInstance(RuntimeException.class, emptyJson, resolver);
        assertNotNull("Factory returned null for RuntimeException", result2);
        assertTrue("Result is not a RuntimeException", result2 instanceof RuntimeException);
        RuntimeException re = (RuntimeException) result2;
        // When no message is supplied, the exception's message should be null
        assertNull("RuntimeException message should be null when not supplied", re.getMessage());
    }
}
