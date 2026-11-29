package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class Resolver_getReferences_2_SBTest {

    @Test
    public void testGetReferences() throws Exception {
        // Simple JSON payload – we only need a Resolver instance, not explicit references.
        String json = "{\"@type\":\"java.util.HashMap\",\"key\":\"value\"}";

        // JsonReader does not have a no‑arg constructor.  Use the constructor that accepts
        // a ReadOptions instance (the default options are fine for this test).
        JsonReader reader = new JsonReader(new ReadOptions());

        // JsonReader reads from an InputStream, so convert the JSON string accordingly.
        ByteArrayInputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Object result = reader.read(in);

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
