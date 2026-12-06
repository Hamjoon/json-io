package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.mockito.Mockito.*;

public class JsonWriter_flush_16_SBTest {

    @Test
    public void testFlush() throws IOException {
        // Arrange: create a mock OutputStream and a JsonWriter that wraps it
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        JsonWriter jsonWriter = new JsonWriter(mockOut);

        // Act & Assert: normal flush should delegate to the underlying OutputStream
        jsonWriter.flush();
        verify(mockOut, times(1)).flush();

        // Arrange: make the underlying OutputStream throw an exception on flush
        reset(mockOut);
        doThrow(new IOException("simulated failure")).when(mockOut).flush();

        // Act: flush should swallow the exception and not propagate it
        jsonWriter.flush();

        // Assert: flush was still invoked exactly once despite the exception
        verify(mockOut, times(1)).flush();
    }
}
