package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;
import java.util.ArrayList;

/**
 * Fixed test for {@link Resolver#createInstance(JsonObject)}.
 * <p>
 * The original test failed because:
 * <ul>
 *   <li>{@code JsonReader.readJsonObject(String)} does not exist – the API expects a {@link java.io.Reader}.</li>
 *   <li>{@code Resolver} is abstract and cannot be instantiated directly.</li>
 * </ul>
 * This version uses {@code new StringReader(json)} to obtain a {@code JsonObject}
 * and creates an anonymous concrete subclass of {@code Resolver} that provides the
 * required {@code resolveClass} implementation.
 */
public class Resolver_createInstance_12_SBDTest {

    @Test
    public void testCreateInstance() throws Exception {
        // JSON that explicitly specifies the type to be java.util.ArrayList
        String json = "{\"@type\":\"java.util.ArrayList\"}";

        // Parse the JSON into a JsonObject (the internal representation used by Resolver)
        JsonObject jsonObj = (JsonObject) JsonReader.readJsonObject(new StringReader(json));

        // Create a concrete Resolver instance (Resolver is abstract)
        Resolver resolver = new Resolver() {
            @Override
            public Class resolveClass(String className) throws ClassNotFoundException {
                // Default resolution – delegate to the standard Class.forName
                return Class.forName(className);
            }
        };

        // Invoke the method under test
        Object result = resolver.createInstance(jsonObj);

        // Verify that an ArrayList instance was created
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);

        // Verify that the JsonObject's target was set to the newly created instance
        assertSame("JsonObject target should be set to the created instance",
                result, jsonObj.getTarget());
    }
}
