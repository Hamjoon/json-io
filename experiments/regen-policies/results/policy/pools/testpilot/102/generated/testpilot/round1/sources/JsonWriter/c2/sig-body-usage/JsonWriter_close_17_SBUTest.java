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
 * Tests the {@link JsonWriter#close()} method.
 *
 * The test verifies two behaviours:
 * <ul>
 *   <li>The underlying {@link OutputStream} is closed when {@code close()} is called.</li>
 *   <li>If the underlying stream throws an exception on close, the exception is swallowed and
 *       does not propagate to the caller.</li>
 * </ul>
 */
public class JsonWriter_close_17_SBUTest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // 1. Normal close – the underlying stream should be closed.
        // -------------------------------------------------
        OutputStream normalOut = Mockito.mock(OutputStream.class);
        JsonWriter normalWriter = new JsonWriter(normalOut);
        normalWriter.close();

        // Verify that close() was delegated to the underlying stream.
        Mockito.verify(normalOut, Mockito.times(1)).close();

        // -------------------------------------------------
        // 2. Exceptional close – the writer must swallow any exception.
        // -------------------------------------------------
        OutputStream badOut = Mockito.mock(OutputStream.class);
        // Make the mock throw an IOException when close() is invoked.
        Mockito.doThrow(new IOException("simulated failure")).when(badOut).close();

        JsonWriter badWriter = new JsonWriter(badOut);
        // The call must not throw; if it does the test will fail.
        badWriter.close();

        // Still, the writer should have attempted to close the stream.
        Mockito.verify(badOut, Mockito.times(1)).close();
    }
}
