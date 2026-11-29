package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.OutputStream;
import java.io.IOException;
import static org.mockito.Mockito.*;

public class JsonWriter_close_17_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock OutputStream and a JsonWriter that wraps it
        OutputStream mockOut = mock(OutputStream.class);
        JsonWriter jsonWriter = new JsonWriter(mockOut);

        // Act: close the JsonWriter
        jsonWriter.close();

        // Assert: the underlying OutputStream should have been flushed and closed exactly once
        verify(mockOut, times(1)).flush();
        verify(mockOut, times(1)).close();
        verifyNoMoreInteractions(mockOut);
    }
}
