package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import static org.mockito.Mockito.*;

public class JsonWriter_close_17_SBUTest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // 1) Normal close – the underlying OutputStream should be closed exactly once
        // -------------------------------------------------
        OutputStream normalOut = mock(OutputStream.class);
        JsonWriter normalWriter = new JsonWriter(normalOut);
        normalWriter.close();
        verify(normalOut, times(1)).close();

        // -------------------------------------------------
        // 2) Exception during close – JsonWriter.close() must swallow the exception
        // -------------------------------------------------
        OutputStream exceptionOut = mock(OutputStream.class);
        doThrow(new IOException("simulated failure")).when(exceptionOut).close();

        JsonWriter exceptionWriter = new JsonWriter(exceptionOut);
        // No exception should be propagated to the caller
        exceptionWriter.close();

        // Verify that close() was still invoked on the stream
        verify(exceptionOut, times(1)).close();
    }
}
