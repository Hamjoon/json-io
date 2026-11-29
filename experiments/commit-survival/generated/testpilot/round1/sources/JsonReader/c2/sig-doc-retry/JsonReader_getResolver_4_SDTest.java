package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_getResolver_4_SDTest {

    @Test
    public void testGetResolver() {
        // Arrange: create a JsonReader with a minimal JSON payload.
        String json = "{}";
        ReadOptions options = new ReadOptions(json);
        JsonReader reader = new JsonReader(options);

        // Act: obtain two resolver instances.
        Resolver resolver1 = reader.getResolver();
        Resolver resolver2 = reader.getResolver();

        // Assert: both resolvers are non‑null.
        assertNotNull("First resolver should not be null", resolver1);
        assertNotNull("Second resolver should not be null", resolver2);

        // Assert: each call returns a fresh copy, not the same instance.
        assertNotSame("Each call to getResolver() should return a new copy", resolver1, resolver2);

        // Assert: the returned objects are of the expected type.
        assertTrue("Resolver should be an instance of com.cedarsoftware.io.Resolver",
                resolver1 instanceof com.cedarsoftware.io.Resolver);
    }
}
