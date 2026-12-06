package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getReadOptions_1_STest {

    @Test
    public void testGetReadOptions() {
        // Create a JsonReader with a minimal JSON payload.
        JsonReader jsonReader = new JsonReader("{}");

        // Obtain the ReadOptions directly from the JsonReader for later comparison.
        ReadOptions expectedOptions = jsonReader.getReadOptions();
        assertNotNull("JsonReader should provide a non‑null ReadOptions instance", expectedOptions);

        // Construct the Resolver using the JsonReader.
        Resolver resolver = new Resolver(jsonReader);

        // Retrieve the ReadOptions via the Resolver.
        ReadOptions actualOptions = resolver.getReadOptions();

        // Verify that the Resolver returns the same ReadOptions instance that the JsonReader holds.
        assertNotNull("Resolver#getReadOptions should not return null", actualOptions);
        assertSame("Resolver#getReadOptions should return the same instance as JsonReader#getReadOptions",
                expectedOptions, actualOptions);
    }
}
