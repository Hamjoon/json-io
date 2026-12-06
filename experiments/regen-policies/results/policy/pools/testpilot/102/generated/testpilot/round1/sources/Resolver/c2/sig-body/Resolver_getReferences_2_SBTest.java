package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReferenceTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getReferences_2_SBTest {

    @Test
    public void testGetReferences() {
        // Prepare a simple JSON payload that will be deserialized.
        // The payload does not need to contain explicit references; we only need a Resolver instance.
        String json = "{\"@type\":\"java.util.HashMap\",\"key\":\"value\"}";

        // Create a JsonReader and deserialize the JSON.
        JsonReader reader = new JsonReader();
        Object result = reader.read(json);

        // Verify that deserialization produced a non‑null result.
        assertNotNull("Deserialized object should not be null", result);

        // Obtain the Resolver used during deserialization.
        Resolver resolver = reader.getResolver();
        assertNotNull("Resolver should be available after reading", resolver);

        // Call getReferences() and verify it returns a non‑null ReferenceTracker.
        ReferenceTracker references = resolver.getReferences();
        assertNotNull("Resolver#getReferences() should return a non‑null ReferenceTracker", references);

        // The same ReferenceTracker instance should be returned on subsequent calls.
        ReferenceTracker secondCall = resolver.getReferences();
        assertSame("Subsequent calls to getReferences() should return the same instance",
                references, secondCall);
    }
}
