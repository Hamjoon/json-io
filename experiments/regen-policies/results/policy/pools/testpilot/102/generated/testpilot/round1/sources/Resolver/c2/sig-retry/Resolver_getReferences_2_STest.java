package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import static org.junit.Assert.*;

public class Resolver_getReferences_2_STest {

    @Test
    public void testGetReferences() {
        // Create a JsonReader using the default ReadOptions.
        // This constructor is available in the version of json‑io used for the tests.
        JsonReader jsonReader = new JsonReader(new ReadOptions());

        // Obtain the concrete Resolver that the JsonReader creates internally.
        Resolver resolver = jsonReader.getResolver();

        // The first call to getReferences() must return a non‑null ReferenceTracker.
        Object first = resolver.getReferences();
        assertNotNull("Resolver#getReferences() returned null on first call", first);

        // Subsequent calls must return the exact same ReferenceTracker instance.
        Object second = resolver.getReferences();
        assertSame("Resolver#getReferences() did not return the same instance on subsequent calls",
                first, second);
    }
}
