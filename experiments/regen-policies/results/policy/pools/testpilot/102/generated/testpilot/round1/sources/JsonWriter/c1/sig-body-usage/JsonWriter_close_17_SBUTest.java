package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests the {@link JsonWriter#close()} method.
 * <p>
 * The test verifies two behaviours:
 * <ul>
 *   <li>The underlying {@code OutputStream} is closed exactly once when {@code close()} is called.</li>
 *   <li>If the underlying stream throws an exception on {@code close()}, the exception is swallowed and
 *       does not propagate to the caller.</li>
 * </ul>
 */
public class JsonWriter_close_17_SBUTest {

    @Test
    public void testClose() throws Exception {
        // ---------- 1. Normal close, verify delegation ----------
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream()); // dummy stream
        // inject the mock into the private 'out' field
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(writer, mockOut);

        // ensure close hasn't been called yet
        verify(mockOut, Mockito.never()).close();

        // invoke close and verify delegation
        writer.close();
        verify(mockOut, times(1)).close();

        // ---------- 2. Exception‑swallowing behaviour ----------
        OutputStream badOut = Mockito.mock(OutputStream.class);
        // make close() throw an IOException
        when(badOut.close()).thenThrow(new IOException("simulated failure"));
        JsonWriter writerWithBadOut = new JsonWriter(new ByteArrayOutputStream());
        outField.set(writerWithBadOut, badOut);

        // close() should NOT propagate the IOException
        try {
            writerWithBadOut.close();
        } catch (Exception e) {
            fail("JsonWriter.close() should swallow exceptions from the underlying stream, but it threw: " + e);
        }

        // still, the underlying close() must have been invoked
        verify(badOut, times(1)).close();
    }
}
