package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getReadOptions_1_SBTest {

    @Test
    public void testGetReadOptions() {
        // Arrange: create a ReadOptions instance and a JsonReader that uses it
        ReadOptions readOptions = new ReadOptions();               // default options
        JsonReader jsonReader = new JsonReader("{}", readOptions); // simple empty JSON

        // Act: create a Resolver with the JsonReader and retrieve its ReadOptions
        Resolver resolver = new Resolver(jsonReader);
        ReadOptions result = resolver.getReadOptions();

        // Assert: the Resolver should return the exact same ReadOptions instance
        assertSame("Resolver should return the ReadOptions supplied to JsonReader",
                   readOptions, result);
    }
}
