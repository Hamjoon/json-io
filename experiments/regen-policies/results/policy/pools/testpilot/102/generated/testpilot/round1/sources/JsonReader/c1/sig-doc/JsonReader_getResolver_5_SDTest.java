package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_getResolver_5_SDTest {

    @Test
    public void testGetResolver() {
        // A minimal JSON payload that json‑io can parse.
        // The payload does not need to represent a real object – we only need a JsonReader instance.
        String json = "{\"@type\":\"java.util.HashMap\",\"key\":\"value\"}";

        // Create the JsonReader – the constructor parses the JSON lazily.
        JsonReader reader = new JsonReader(json);

        // Obtain the resolver that the reader is using.
        JsonReader.Resolver resolver = reader.getResolver();

        // The resolver must never be null.
        assertNotNull("Resolver should not be null", resolver);

        // By default JsonReader uses an ObjectResolver (which also implements MapResolver).
        // Verify that the concrete class is the expected one.
        assertTrue(
                "Resolver should be an instance of JsonReader.ObjectResolver",
                resolver instanceof JsonReader.ObjectResolver
        );
    }
}
