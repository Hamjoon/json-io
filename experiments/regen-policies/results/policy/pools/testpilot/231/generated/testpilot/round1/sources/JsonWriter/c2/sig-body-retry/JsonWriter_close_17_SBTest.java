package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class JsonWriter_close_17_SBTest {

    @Test
    public void testClose() throws Exception {
        // ----- Normal close: verify that the underlying OutputStream's close() is invoked -----
        OutputStream normalStream = Mockito.mock(OutputStream.class);
        JsonWriter normalJsonWriter = new JsonWriter(normalStream);
        normalJsonWriter.close();
        Mockito.verify(normalStream, Mockito.times(1)).close();

        // ----- Exceptional close: OutputStream throws IOException, JsonWriter should swallow it -----
        OutputStream exceptionStream = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("simulated failure")).when(exceptionStream).close();
        JsonWriter exceptionJsonWriter = new JsonWriter(exceptionStream);
        // No exception should propagate from JsonWriter.close()
        exceptionJsonWriter.close();
        // Verify that close() was still attempted on the underlying stream
        Mockito.verify(exceptionStream, Mockito.times(1)).close();
    }
}
