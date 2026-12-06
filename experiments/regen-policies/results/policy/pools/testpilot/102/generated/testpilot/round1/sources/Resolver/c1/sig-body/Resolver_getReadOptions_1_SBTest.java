package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getReadOptions_1_SBTest {

    @Test
    public void testGetReadOptions() {
        // Arrange: create a ReadOptions instance with a custom setting
        ReadOptions customOptions = new ReadOptions();
        customOptions.setAllowNan(true); // any non‑default setting to differentiate

        // Create a JsonReader that uses the custom ReadOptions
        JsonReader reader = new JsonReader("{}", customOptions);

        // Act: construct a Resolver using the JsonReader
        Resolver resolver = new Resolver(reader);

        // Assert: the Resolver should return the same ReadOptions instance
        assertSame("Resolver should return the exact ReadOptions instance supplied to JsonReader",
                customOptions, resolver.getReadOptions());
    }
}
