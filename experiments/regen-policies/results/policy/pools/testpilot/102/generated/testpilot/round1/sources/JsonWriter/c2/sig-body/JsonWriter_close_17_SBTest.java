package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.IOException;
import java.io.Writer;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonWriter#close()}.
 */
public class JsonWriter_close_17_SBTest {

    @Test
    public void testClose() {
        // -------------------------------------------------
        // Scenario 1: normal close – underlying Writer should be closed exactly once.
        // -------------------------------------------------
        Writer normalWriter = Mockito.mock(Writer.class);
        JsonWriter jsonWriter = new JsonWriter(normalWriter);
        jsonWriter.close();
        // verify that close() was delegated to the underlying writer
        Mockito.verify(normalWriter, Mockito.times(1)).close();

        // -------------------------------------------------
        // Scenario 2: underlying Writer throws an exception – JsonWriter.close() must swallow it.
        // -------------------------------------------------
        Writer throwingWriter = Mockito.mock(Writer.class);
        try {
            Mockito.doThrow(new IOException("simulated failure")).when(throwingWriter).close();
        } catch (IOException ignored) {
            // This block will never be executed; the exception is only thrown when close() is invoked.
        }

        JsonWriter jsonWriterWithException = new JsonWriter(throwingWriter);
        try {
            jsonWriterWithException.close(); // should not propagate the IOException
        } catch (Exception e) {
            fail("JsonWriter.close() should ignore exceptions from the underlying writer, but it threw: " + e);
        }

        // verify that close() was still attempted on the underlying writer
        Mockito.verify(throwingWriter, Mockito.times(1)).close();
    }
}
