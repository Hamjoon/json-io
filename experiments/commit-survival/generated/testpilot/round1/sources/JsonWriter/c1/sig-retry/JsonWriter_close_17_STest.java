package com.cedarsoftware.io;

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
        // Arrange: create a mock OutputStream that JsonWriter will delegate to.
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        // Act: construct the JsonWriter with the mock and invoke close().
        JsonWriter jsonWriter = new JsonWriter(mockOut);
        jsonWriter.close();

        // Assert: verify that the underlying OutputStream's close() method was called exactly once.
        Mockito.verify(mockOut, Mockito.times(1)).close();
    }
}
