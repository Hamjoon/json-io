package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@link JsonWriter#flush()} method.
 */
public class JsonWriter_flush_16_SBTest {

    @Test
    public void testFlush() throws Exception {
        // Arrange – a mock OutputStream that JsonWriter will wrap
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        JsonWriter writer = new JsonWriter(mockOut);

        // Act – normal flush should delegate to the underlying stream
        writer.flush();

        // Assert – verify that flush() was invoked exactly once
        Mockito.verify(mockOut, Mockito.times(1)).flush();

        // Arrange – reset the mock and make flush() throw an IOException
        Mockito.reset(mockOut);
        Mockito.doThrow(new IOException("simulated failure")).when(mockOut).flush();

        // Act – flush should swallow the exception and not propagate it
        writer.flush();

        // Assert – flush was still called (exception was ignored)
        Mockito.verify(mockOut, Mockito.times(1)).flush();
    }
}
