package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests the {@link JsonWriter#close()} method.
 */
public class JsonWriter_close_17_SUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock OutputStream and a WriteOptions that requests the stream be closed.
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        WriteOptions options = new WriteOptionsBuilder()
                .closeStream(true)   // ensure JsonWriter is supposed to close the underlying stream
                .build();

        JsonWriter jsonWriter = new JsonWriter(mockOut, options);

        // Act: close the JsonWriter.
        jsonWriter.close();

        // Assert: the underlying stream's close method was invoked exactly once.
        verify(mockOut, times(1)).close();

        // Additional sanity check: calling close again should not throw and should not invoke close again.
        jsonWriter.close();
        verify(mockOut, times(1)).close(); // still only one invocation
    }
}
