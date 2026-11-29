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
        // Scenario 1: underlying writer closes without error
        // -------------------------------------------------
        Writer normalWriter = Mockito.mock(Writer.class);
        JsonWriter writer1 = new JsonWriter(normalWriter);
        writer1.close();                                   // should invoke out.close()
        Mockito.verify(normalWriter, Mockito.times(1)).close();

        // -------------------------------------------------
        // Scenario 2: underlying writer throws an exception
        // -------------------------------------------------
        Writer exceptionWriter = Mockito.mock(Writer.class);
        try {
            Mockito.doThrow(new IOException("boom")).when(exceptionWriter).close();
        } catch (IOException ignored) {
            // Mockito.doThrow never actually throws here; this block is just for completeness.
        }

        JsonWriter writer2 = new JsonWriter(exceptionWriter);
        try {
            writer2.close();                               // must swallow the IOException
        } catch (Exception e) {
            fail("JsonWriter.close() should swallow any exception thrown by the underlying writer");
        }
        // Verify that close() was still attempted exactly once
        Mockito.verify(exceptionWriter, Mockito.times(1)).close();
    }
}
