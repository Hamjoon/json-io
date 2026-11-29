package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.OutputStream;
import java.io.IOException;

/**
 * Tests the {@link JsonWriter#flush()} method.
 * Verifies that the underlying {@link OutputStream} is flushed and that any
 * {@link IOException} thrown by the stream is silently ignored.
 */
public class JsonWriter_flush_16_SBTest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: create a mock OutputStream and a JsonWriter that uses it
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        JsonWriter writer = new JsonWriter(mockOut);

        // Act & Assert #1: normal flush should delegate to the stream's flush()
        writer.flush();
        Mockito.verify(mockOut, Mockito.times(1)).flush();

        // Act & Assert #2: if the underlying stream throws an exception,
        // JsonWriter.flush() must swallow it and not propagate it.
        Mockito.reset(mockOut);
        Mockito.doThrow(new IOException("simulated IO failure")).when(mockOut).flush();

        // No exception should be thrown from this call
        try {
            writer.flush();
        } catch (Exception e) {
            fail("JsonWriter.flush() should swallow exceptions from the underlying stream, but it threw: " + e);
        }

        // Verify that flush was still attempted on the mock
        Mockito.verify(mockOut, Mockito.times(1)).flush();
    }
}
