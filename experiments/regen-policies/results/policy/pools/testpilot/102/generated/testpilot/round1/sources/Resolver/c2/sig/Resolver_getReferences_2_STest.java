package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.io.StringReader;

import static org.junit.Assert.*;

public class Resolver_getReferences_2_STest {

    @Test
    public void testGetReferences() {
        // Build a JsonReader with a minimal, well‑formed JSON document.
        JsonReader jsonReader = new JsonReader(new StringReader("{}"));

        // Create a Resolver that will be used by the JsonReader during deserialization.
        Resolver resolver = new Resolver(jsonReader);

        // The first call to getReferences() must return a non‑null ReferenceTracker.
        Object first = resolver.getReferences();
        assertNotNull("Resolver#getReferences() returned null on first call", first);

        // Subsequent calls must return the exact same ReferenceTracker instance.
        Object second = resolver.getReferences();
        assertSame("Resolver#getReferences() did not return the same instance on subsequent calls",
                first, second);
    }
}
