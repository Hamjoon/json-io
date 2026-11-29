package com.cedarsoftware.io;

import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JsonWriter_close_17_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock OutputStream and a JsonWriter that wraps it
        OutputStream mockOut = mock(OutputStream.class);
        JsonWriter jsonWriter = new JsonWriter(mockOut);

        // Act: close the JsonWriter once
        jsonWriter.close();

        // Assert: the underlying OutputStream's close() method should have been invoked exactly once
        verify(mockOut, times(1)).close();

        // Act: close the JsonWriter a second time (should be safe and idempotent)
        jsonWriter.close();

        // Assert: the underlying OutputStream's close() method should now have been invoked twice total
        verify(mockOut, times(2)).close();
    }
}
