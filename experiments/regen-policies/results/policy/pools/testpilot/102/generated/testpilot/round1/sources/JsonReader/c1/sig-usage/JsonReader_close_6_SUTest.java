package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.io.InputStream;
import java.io.IOException;
import static org.mockito.Mockito.*;

public class JsonReader_close_6_SUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream and a JsonReader that wraps it
        InputStream mockInput = mock(InputStream.class);
        JsonReader reader = new JsonReader(mockInput);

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
