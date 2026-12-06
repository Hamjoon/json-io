package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests the {@link JsonReader#close()} method.
 */
public class JsonReader_close_5_SUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a JSON payload and a spied InputStream so we can verify close()
        String json = "{\"key\":\"value\"}";
        ByteArrayInputStream realStream = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        ByteArrayInputStream spiedStream = Mockito.spy(realStream);

        // JsonReader now expects a ReadOptions instance; supply one that wraps the spied InputStream
        ReadOptions options = ReadOptions.builder()
                                         .inputStream(spiedStream)
                                         .build();

        JsonReader reader = new JsonReader(options);

        // Act: close the JsonReader
        reader.close();

        // Assert: the underlying InputStream's close() method was invoked exactly once
        Mockito.verify(spiedStream, Mockito.times(1)).close();

        // Additionally, verify that the stream is actually closed by attempting another read
        try {
            spiedStream.read();
            fail("Expected IOException because the stream should be closed after JsonReader.close()");
        } catch (IOException expected) {
            // Expected exception – the stream is closed.
        }
    }
}
