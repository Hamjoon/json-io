package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.Writer;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests the {@link JsonWriter#close()} method.
 *
 * The test creates a {@link JsonWriter} instance with a mocked {@link Writer},
 * invokes {@code close()}, and verifies that the underlying writer is closed
 * exactly once.
 */
public class JsonWriter_close_17_SUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange – create a mock Writer
        Writer mockWriter = Mockito.mock(Writer.class);

        // Act – create JsonWriter with the mock and close it
        JsonWriter jsonWriter = new JsonWriter(mockWriter);
        jsonWriter.close();

        // Assert – the underlying writer should have been closed exactly once
        verify(mockWriter, times(1)).close();
    }
}
