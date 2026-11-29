package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Reader;

/**
 * Tests the {@link JsonReader#close()} method to ensure it correctly closes the underlying {@link Reader}.
 */
public class JsonReader_close_6_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Reader and a JsonReader that wraps it via ReadOptions
        Reader mockReader = Mockito.mock(Reader.class);
        ReadOptions options = new ReadOptions();
        options.setReader(mockReader);               // tell JsonReader which Reader to use
        JsonReader jsonReader = new JsonReader(options);

        // Act: close the JsonReader
        jsonReader.close();

        // Assert: verify that the underlying Reader's close() method was invoked exactly once
        Mockito.verify(mockReader, Mockito.times(1)).close();
    }
}
