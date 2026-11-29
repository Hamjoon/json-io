package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.Reader;
import java.io.IOException;

/**
 * Tests the {@link JsonReader#close()} method.
 */
public class JsonReader_close_6_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock Reader that will be wrapped by JsonReader via ReadOptions
        Reader mockReader = Mockito.mock(Reader.class);

        // Build ReadOptions that contain the mock Reader
        ReadOptions options = ReadOptions.builder()
                                         .fromReader(mockReader)
                                         .build();

        // Act: instantiate JsonReader with the options and close it
        JsonReader jsonReader = new JsonReader(options);
        jsonReader.close();

        // Assert: verify that the underlying Reader's close() method was invoked exactly once
        Mockito.verify(mockReader, Mockito.times(1)).close();
    }
}
