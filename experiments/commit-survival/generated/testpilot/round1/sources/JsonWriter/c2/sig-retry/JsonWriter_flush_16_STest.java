package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.OutputStream;

import static org.mockito.Mockito.*;

public class JsonWriter_flush_16_STest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: create a mock OutputStream and pass it to JsonWriter
        OutputStream mockOut = mock(OutputStream.class);
        JsonWriter jsonWriter = new JsonWriter(mockOut);

        // Act: invoke the method under test
        jsonWriter.flush();

        // Assert: verify that the underlying OutputStream's flush method was called exactly once
        verify(mockOut, times(1)).flush();
    }
}
