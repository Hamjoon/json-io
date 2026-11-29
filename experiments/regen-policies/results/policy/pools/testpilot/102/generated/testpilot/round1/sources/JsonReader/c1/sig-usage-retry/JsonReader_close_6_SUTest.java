package com.cedarsoftware.io;

import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;

import static org.mockito.Mockito.*;

public class JsonReader_close_6_SUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream and a JsonReader that wraps it via ReadOptions
        InputStream mockInput = mock(InputStream.class);
        ReadOptions options = new ReadOptionsBuilder()
                .withInputStream(mockInput)
                .build();
        JsonReader reader = new JsonReader(options);

        // Act: close the JsonReader
        reader.close();

        // Assert: the underlying InputStream should be closed exactly once
        verify(mockInput, times(1)).close();

        // Act again: closing a second time should be safe and not invoke close again
        reader.close();

        // Assert: still only one close on the underlying stream
        verify(mockInput, times(1)).close();
    }
}
