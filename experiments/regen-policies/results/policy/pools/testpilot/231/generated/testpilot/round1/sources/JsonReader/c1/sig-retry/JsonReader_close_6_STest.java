package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringReader;

/**
 * Tests the {@link JsonReader#close()} method.
 */
public class JsonReader_close_6_STest {

    @Test
    public void testClose() throws Exception {
        // Prepare a simple JSON source and wrap it in a StringReader.
        String json = "{\"key\":\"value\"}";
        StringReader underlyingReader = new StringReader(json);

        // Configure ReadOptions to use the underlying StringReader.
        ReadOptions options = new ReadOptions();
        options.setReader(underlyingReader);

        // Create the JsonReader that will delegate to the underlying StringReader.
        JsonReader jsonReader = new JsonReader(options);

        // The JsonReader should be usable before it is closed.
        // (We don't need to actually parse the JSON for this test; just ensure no exception is thrown.)
        assertNotNull(jsonReader);

        // Close the JsonReader – this should also close the underlying StringReader.
        jsonReader.close();

        // After closing, attempting to read from the underlying StringReader must fail with IOException.
        try {
            underlyingReader.read();
            fail("Expected IOException when reading from a closed StringReader");
        } catch (IOException expected) {
            // Expected path – the underlying reader was closed by JsonReader#close().
        }

        // Closing the JsonReader a second time should be a no‑op and must not throw an exception.
        jsonReader.close(); // should not throw
    }
}
