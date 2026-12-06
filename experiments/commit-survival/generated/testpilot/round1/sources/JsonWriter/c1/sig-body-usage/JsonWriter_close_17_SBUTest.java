package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class JsonWriter_close_17_SBUTest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // Scenario 1: normal close – the underlying stream is closed exactly once
        // -------------------------------------------------
        OutputStream normalOut = Mockito.mock(OutputStream.class);
        JsonWriter normalWriter = new JsonWriter(normalOut);

        normalWriter.close();

        // verify that close() was delegated to the underlying OutputStream
        Mockito.verify(normalOut, Mockito.times(1)).close();

        // -------------------------------------------------
        // Scenario 2: underlying stream throws an exception – JsonWriter.close() must swallow it
        // -------------------------------------------------
        OutputStream throwingOut = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("simulated failure")).when(throwingOut).close();

        JsonWriter throwingWriter = new JsonWriter(throwingOut);

        // The call must not propagate the IOException
        try {
            throwingWriter.close();
        } catch (Exception e) {
            fail("JsonWriter.close() should swallow exceptions from the underlying stream, but it threw: " + e);
        }

        // still verify that close() was attempted on the stream
        Mockito.verify(throwingOut, Mockito.times(1)).close();
    }
}
