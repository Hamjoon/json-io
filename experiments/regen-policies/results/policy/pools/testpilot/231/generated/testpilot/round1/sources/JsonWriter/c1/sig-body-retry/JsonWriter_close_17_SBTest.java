package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonWriter#close()}.
 */
public class JsonWriter_close_17_SBTest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // Scenario 1: normal close – the underlying OutputStream should be closed exactly once.
        // -------------------------------------------------
        OutputStream normalOut = Mockito.mock(OutputStream.class);
        JsonWriter writer1 = new JsonWriter(normalOut);
        writer1.close();

        // verify that close() was delegated to the underlying OutputStream
        Mockito.verify(normalOut, Mockito.times(1)).close();

        // -------------------------------------------------
        // Scenario 2: underlying OutputStream throws an exception – JsonWriter.close() must swallow it.
        // -------------------------------------------------
        OutputStream exceptionOut = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("simulated failure")).when(exceptionOut).close();

        JsonWriter writer2 = new JsonWriter(exceptionOut);
        // The call must not propagate the IOException.
        writer2.close();

        // verify that close() was still attempted on the underlying OutputStream
        Mockito.verify(exceptionOut, Mockito.times(1)).close();
    }
}
