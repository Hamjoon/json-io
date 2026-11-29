package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.OutputStream;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link JsonWriter#close()} method.
 */
public class JsonWriter_close_17_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock OutputStream and pass it to JsonWriter
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        JsonWriter jsonWriter = new JsonWriter(mockOut);

        // Act: close the JsonWriter
        jsonWriter.close();

        // Assert: the underlying OutputStream's close method must have been invoked exactly once
        Mockito.verify(mockOut, Mockito.times(1)).close();

        // Additional sanity check: calling close again should not throw and should not invoke close again
        jsonWriter.close();
        Mockito.verify(mockOut, Mockito.times(1)).close(); // still only one invocation
    }
}
