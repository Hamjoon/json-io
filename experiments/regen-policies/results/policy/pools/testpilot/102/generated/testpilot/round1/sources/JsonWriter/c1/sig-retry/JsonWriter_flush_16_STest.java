package com.cedarsoftware.io;

import org.junit.Test;
import java.io.OutputStream;
import static org.mockito.Mockito.*;

public class JsonWriter_flush_16_STest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: create a mock OutputStream to observe flush interactions
        OutputStream mockOut = mock(OutputStream.class);

        // Act: construct JsonWriter with the mock and invoke flush()
        JsonWriter jsonWriter = new JsonWriter(mockOut);
        jsonWriter.flush();

        // Assert: verify that the underlying OutputStream's flush method was called exactly once
        verify(mockOut, times(1)).flush();
        // No other interactions should have occurred
        verifyNoMoreInteractions(mockOut);
    }
}
