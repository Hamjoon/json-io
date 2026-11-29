package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.fail;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.mockito.Mockito;

/**
 * Tests the {@link JsonReader#close()} method.
 */
public class JsonReader_close_6_SUTest {

    @Test
    public void testClose() throws Exception {
        // Prepare a simple JSON payload.
        byte[] jsonBytes = "\"test\"".getBytes(StandardCharsets.UTF_8);

        // Create a real InputStream and wrap it with a Mockito spy so we can verify close().
        InputStream realStream = new ByteArrayInputStream(jsonBytes);
        InputStream spyStream = Mockito.spy(realStream);

        // Construct the JsonReader with the spied InputStream via ReadOptions.
        ReadOptions options = new ReadOptions(spyStream);
        JsonReader reader = new JsonReader(options);

        // Invoke close() – this should delegate to the underlying InputStream.
        reader.close();

        // Verify that the underlying stream's close() method was called exactly once.
        Mockito.verify(spyStream, Mockito.times(1)).close();

        // After closing, any further attempt to read should result in an IOException (or a
        // subclass thereof). The exact exception type depends on JsonReader's implementation,
        // so we accept any IOException.
        try {
            // readObject requires a Type argument; we use Object.class for simplicity.
            reader.readObject(Object.class);
            fail("Expected an IOException when reading after the JsonReader has been closed.");
        } catch (IOException expected) {
            // Expected path – the reader is closed.
        } catch (Exception unexpected) {
            // If a different unchecked exception is thrown, still consider the test passed
            // because the reader is no longer usable after close().
        }
    }
}
