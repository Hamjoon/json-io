package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import java.io.InputStream;
import java.io.IOException;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link JsonReader#close()} method.
 */
public class JsonReader_close_5_SUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream and a JsonReader that wraps it via ReadOptions
        InputStream mockInput = Mockito.mock(InputStream.class);
        ReadOptions options = ReadOptions.builder()
                                         .fromJson(mockInput)
                                         .build();
        JsonReader reader = new JsonReader(options);

        // Act: close the JsonReader
        reader.close();

        // Assert: the underlying InputStream's close method was invoked exactly once
        Mockito.verify(mockInput, Mockito.times(1)).close();

        // Act again: calling close a second time should not attempt to close the stream again
        reader.close();

        // Assert: still only one close on the underlying stream (idempotent close)
        Mockito.verify(mockInput, Mockito.times(1)).close();
    }
}
