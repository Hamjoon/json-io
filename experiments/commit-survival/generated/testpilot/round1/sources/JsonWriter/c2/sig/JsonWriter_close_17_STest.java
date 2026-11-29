package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Writer;

/**
 * Tests the {@link JsonWriter#close()} method.
 */
public class JsonWriter_close_17_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Writer and a JsonWriter that wraps it
        Writer mockWriter = Mockito.mock(Writer.class);
        JsonWriter jsonWriter = new JsonWriter(mockWriter);

        // Act: close the JsonWriter
        jsonWriter.close();

        // Assert: the underlying Writer's close() method must be invoked exactly once
        Mockito.verify(mockWriter, Mockito.times(1)).close();

        // Additional sanity check: calling close again should not attempt to close the underlying writer again
        jsonWriter.close();
        Mockito.verify(mockWriter, Mockito.times(1)).close(); // still only one invocation
    }
}
