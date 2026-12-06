package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_flush_16_SBTest {

    @Test
    public void testFlush() throws Exception {
        // Create a mock Writer
        Writer mockWriter = Mockito.mock(Writer.class);

        // Instantiate JsonWriter with a dummy OutputStream (the real writer will be replaced)
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        // Inject the mock Writer into the private 'out' field of JsonWriter
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(jsonWriter, mockWriter);

        // 1) Normal flush – verify that the underlying Writer's flush() is invoked
        jsonWriter.flush();
        Mockito.verify(mockWriter, Mockito.times(1)).flush();

        // 2) Flush when the underlying Writer throws an exception – the exception must be swallowed
        Mockito.reset(mockWriter);
        Mockito.doThrow(new IOException("simulated IO error")).when(mockWriter).flush();

        // This call should NOT propagate the IOException
        jsonWriter.flush();

        // Verify that flush() was still called on the mock Writer despite the exception
        Mockito.verify(mockWriter, Mockito.times(1)).flush();
    }
}
