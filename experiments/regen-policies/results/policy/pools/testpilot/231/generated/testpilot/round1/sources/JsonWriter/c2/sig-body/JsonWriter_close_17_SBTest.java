package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_close_17_SBTest {

    @Test
    public void testClose() throws Exception {
        // ----- Normal close: verify that the underlying Writer's close() is invoked -----
        Writer normalWriter = Mockito.mock(Writer.class);
        JsonWriter normalJsonWriter = new JsonWriter(normalWriter);
        normalJsonWriter.close();
        Mockito.verify(normalWriter, Mockito.times(1)).close();

        // ----- Exceptional close: Writer throws IOException, JsonWriter should swallow it -----
        Writer exceptionWriter = Mockito.mock(Writer.class);
        Mockito.doThrow(new IOException("simulated failure")).when(exceptionWriter).close();
        JsonWriter exceptionJsonWriter = new JsonWriter(exceptionWriter);
        // No exception should propagate from JsonWriter.close()
        exceptionJsonWriter.close();
        // Verify that close() was still attempted on the underlying writer
        Mockito.verify(exceptionWriter, Mockito.times(1)).close();
    }
}
