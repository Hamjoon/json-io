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
        // Scenario 1: normal close – underlying OutputStream should be closed exactly once.
        // -------------------------------------------------
        OutputStream normalOut = Mockito.mock(OutputStream.class);
        JsonWriter jsonWriter = new JsonWriter(normalOut);
        jsonWriter.close();
        // verify that close() was delegated to the underlying output stream
        Mockito.verify(normalOut, Mockito.times(1)).close();

        // -------------------------------------------------
        // Scenario 2: underlying OutputStream throws an exception – JsonWriter.close() must swallow it.
        // -------------------------------------------------
        OutputStream throwingOut = Mockito.mock(OutputStream.class);
        try {
            Mockito.doThrow(new IOException("simulated failure")).when(throwingOut).close();
        } catch (IOException ignored) {
            // This block will never be executed; the exception is only thrown when close() is invoked.
        }

        JsonWriter jsonWriterWithException = new JsonWriter(throwingOut);
        try {
            jsonWriterWithException.close(); // should not propagate the IOException
        } catch (Exception e) {
            fail("JsonWriter.close() should ignore exceptions from the underlying output stream, but it threw: " + e);
        }

        // verify that close() was still attempted on the underlying output stream
        Mockito.verify(throwingOut, Mockito.times(1)).close();
    }
}
