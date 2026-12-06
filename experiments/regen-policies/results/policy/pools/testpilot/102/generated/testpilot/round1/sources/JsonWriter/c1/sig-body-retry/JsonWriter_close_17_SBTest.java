package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_close_17_SBTest {

    @Test
    public void testClose() throws Exception {
        // ---------- Scenario 1: normal close, out.close() is invoked ----------
        Writer mockOut = Mockito.mock(Writer.class);

        JsonWriter writer = new JsonWriter(mockOut);
        // invoke close()
        writer.close();

        // verify that the underlying writer's close() was called exactly once
        Mockito.verify(mockOut, Mockito.times(1)).close();

        // ---------- Scenario 2: out.close() throws, JsonWriter.close() swallows it ----------
        Writer mockOutWithException = Mockito.mock(Writer.class);
        Mockito.doThrow(new IOException("simulated failure")).when(mockOutWithException).close();

        JsonWriter writerWithException = new JsonWriter(mockOutWithException);
        // should NOT propagate the IOException
        try {
            writerWithException.close();
        } catch (Exception e) {
            fail("JsonWriter.close() should swallow exceptions from the underlying writer, but it threw: " + e);
        }

        // still verify that close() was attempted on the mock
        Mockito.verify(mockOutWithException, Mockito.times(1)).close();
    }
}
