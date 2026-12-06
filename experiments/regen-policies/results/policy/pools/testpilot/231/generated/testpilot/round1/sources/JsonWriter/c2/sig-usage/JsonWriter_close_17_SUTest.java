package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Writer;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests the {@link JsonWriter#close()} method.
 */
public class JsonWriter_close_17_SUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Writer and a WriteOptions that requests the stream be closed.
        Writer mockWriter = Mockito.mock(Writer.class);
        WriteOptions options = new WriteOptionsBuilder()
                .closeStream(true)   // ensure JsonWriter is supposed to close the underlying writer
                .build();

        JsonWriter jsonWriter = new JsonWriter(mockWriter, options);

        // Act: close the JsonWriter.
        jsonWriter.close();

        // Assert: the underlying writer's close method was invoked exactly once.
        verify(mockWriter, times(1)).close();

        // Additional sanity check: calling close again should not throw and should not invoke close again.
        jsonWriter.close();
        verify(mockWriter, times(1)).close(); // still only one invocation
    }
}
