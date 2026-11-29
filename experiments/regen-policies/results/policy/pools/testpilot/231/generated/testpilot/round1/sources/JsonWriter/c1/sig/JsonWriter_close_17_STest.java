package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.Writer;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link JsonWriter#close()} method.
 */
public class JsonWriter_close_17_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Writer and pass it to JsonWriter
        Writer mockWriter = Mockito.mock(Writer.class);
        JsonWriter jsonWriter = new JsonWriter(mockWriter);

        // Act: close the JsonWriter
        jsonWriter.close();

        // Assert: the underlying Writer's close method must have been invoked exactly once
        Mockito.verify(mockWriter, Mockito.times(1)).close();

        // Additional sanity check: calling close again should not throw and should not invoke close again
        jsonWriter.close();
        Mockito.verify(mockWriter, Mockito.times(1)).close(); // still only one invocation
    }
}
