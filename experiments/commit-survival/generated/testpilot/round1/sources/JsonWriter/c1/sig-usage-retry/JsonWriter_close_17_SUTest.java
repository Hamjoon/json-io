package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.OutputStream;

import static org.mockito.Mockito.*;

public class JsonWriter_close_17_SUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock OutputStream and configure WriteOptions to close the stream
        OutputStream mockOut = mock(OutputStream.class);
        WriteOptions options = new WriteOptionsBuilder()
                                    .closeStream(true)   // ensure JsonWriter is supposed to close the underlying stream
                                    .build();

        JsonWriter jsonWriter = new JsonWriter(mockOut, options);

        // Act: invoke close on the JsonWriter
        jsonWriter.close();

        // Assert: the underlying OutputStream's close method was called exactly once
        verify(mockOut, times(1)).close();
    }
}
