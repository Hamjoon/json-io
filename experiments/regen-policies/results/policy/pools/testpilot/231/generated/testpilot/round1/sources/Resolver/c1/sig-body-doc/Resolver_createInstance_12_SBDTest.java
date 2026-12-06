package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

public class Resolver_createInstance_12_SBDTest {

    @Test
    public void testCreateInstance() throws Exception {
        // JSON that explicitly specifies the type to be java.util.ArrayList
        String json = "{\"@type\":\"java.util.ArrayList\"}";
        // Parse the JSON into a JsonObject (the internal representation used by Resolver)
        JsonObject jsonObj = (JsonObject) JsonReader.readJsonObject(json);
        // Create a Resolver instance and invoke the method under test
        Resolver resolver = new Resolver();
        Object result = resolver.createInstance(jsonObj);
        // Verify that an ArrayList instance was created
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
        // Verify that the JsonObject's target was set to the newly created instance
        assertSame("JsonObject target should be set to the created instance", result, jsonObj.getTarget());
    }
}
