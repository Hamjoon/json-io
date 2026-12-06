package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonWriter#close()}.
 */
public class JsonWriter_close_17_SBTest {

    @Test
    public void testClose() {
        // -------------------------------------------------
        // Scenario 1: underlying OutputStream closes without error
        // -------------------------------------------------
        OutputStream normalOut = Mockito.mock(OutputStream.class);
        JsonWriter writer1 = new JsonWriter(normalOut);
        writer1.close();                                   // should invoke out.close()
        Mockito.verify(normalOut, Mockito.times(1)).close();

        // -------------------------------------------------
        // Scenario 2: underlying OutputStream throws an exception
        // -------------------------------------------------
        OutputStream exceptionOut = Mockito.mock(OutputStream.class);
        try {
            Mockito.doThrow(new IOException("boom")).when(exceptionOut).close();
        } catch (IOException ignored) {
            // Mockito.doThrow never actually throws here; this block is just for completeness.
        }

        JsonWriter writer2 = new JsonWriter(exceptionOut);
        try {
            writer2.close();                               // must swallow the IOException
        } catch (Exception e) {
            fail("JsonWriter.close() should swallow any exception thrown by the underlying OutputStream");
        }
        // Verify that close() was still attempted exactly once
        Mockito.verify(exceptionOut, Mockito.times(1)).close();
    }
}
