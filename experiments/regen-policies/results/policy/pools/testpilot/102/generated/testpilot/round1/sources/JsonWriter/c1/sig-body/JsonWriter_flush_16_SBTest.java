package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Writer;

import static org.mockito.Mockito.*;

public class JsonWriter_flush_16_SBTest {

    @Test
    public void testFlush() throws IOException {
        // Arrange: create a mock Writer and a JsonWriter that wraps it
        Writer mockWriter = Mockito.mock(Writer.class);
        JsonWriter jsonWriter = new JsonWriter(mockWriter);

        // Act & Assert: normal flush should delegate to the underlying Writer
        jsonWriter.flush();
        verify(mockWriter, times(1)).flush();

        // Arrange: make the underlying Writer throw an exception on flush
        reset(mockWriter);
        doThrow(new IOException("simulated failure")).when(mockWriter).flush();

        // Act: flush should swallow the exception and not propagate it
        jsonWriter.flush();

        // Assert: flush was still invoked exactly once despite the exception
        verify(mockWriter, times(1)).flush();
    }
}
