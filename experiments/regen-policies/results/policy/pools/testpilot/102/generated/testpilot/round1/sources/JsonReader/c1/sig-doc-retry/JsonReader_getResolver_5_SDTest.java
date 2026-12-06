package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_getResolver_5_SDTest {

    @Test
    public void testGetResolver() {
        // JsonReader no longer accepts a raw JSON string in its constructor.
        // Instead we create a ReadOptions instance (which can be empty) and pass it to the
        // JsonReader constructor.  The reader does not need to actually parse anything for
        // this test – we only want to verify that a non‑null resolver is supplied by default.
        JsonReader.ReadOptions options = new JsonReader.ReadOptions();
        JsonReader reader = new JsonReader(options);

        // Obtain the resolver that the reader is using.
        JsonReaderResolver resolver = reader.getResolver();

        // The resolver must never be null.
        assertNotNull("Resolver should not be null", resolver);

        // By default JsonReader uses an ObjectResolver (implementation name ends with
        // "ObjectResolver").  We verify that the concrete class matches this expectation.
        assertTrue(
                "Resolver should be an instance of the default ObjectResolver",
                resolver.getClass().getSimpleName().endsWith("ObjectResolver")
        );
    }
}
