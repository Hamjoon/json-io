package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.OutputStream;
import java.io.IOException;

/**
 * Tests the {@link JsonWriter#close()} method to ensure it forwards the close
 * call to the underlying {@link OutputStream} and that any exception thrown
 * by the underlying stream is silently ignored.
 */
public class JsonWriter_close_17_SBTest {

    @Test
    public void testClose() throws Exception {
        // ----- Normal close: underlying stream should receive a close call -----
        OutputStream normalOut = Mockito.mock(OutputStream.class);
        JsonWriter normalWriter = new JsonWriter(normalOut);
        normalWriter.close();
        // verify that close() was delegated exactly once
        Mockito.verify(normalOut, Mockito.times(1)).close();

        // ----- Exceptional close: underlying stream throws IOException -----
        OutputStream exceptionOut = Mockito.mock(OutputStream.class);
        // make the mock throw when close() is invoked
        Mockito.doThrow(new IOException("simulated failure")).when(exceptionOut).close();

        JsonWriter exceptionWriter = new JsonWriter(exceptionOut);
        // close() must not propagate the IOException
        try {
            exceptionWriter.close();
        } catch (Exception e) {
            fail("JsonWriter.close() should swallow exceptions from the underlying stream, but it threw: " + e);
        }
        // verify that close() was still attempted on the underlying stream
        Mockito.verify(exceptionOut, Mockito.times(1)).close();
    }
}
