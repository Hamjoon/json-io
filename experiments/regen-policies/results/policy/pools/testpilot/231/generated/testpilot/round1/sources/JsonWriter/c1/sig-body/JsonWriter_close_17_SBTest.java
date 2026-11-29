package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.IOException;
import java.io.Writer;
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
        // Scenario 1: normal close – the underlying Writer should be closed exactly once.
        // -------------------------------------------------
        Writer normalWriter = Mockito.mock(Writer.class);
        JsonWriter writer1 = new JsonWriter(normalWriter);
        writer1.close();

        // verify that close() was delegated to the underlying Writer
        Mockito.verify(normalWriter, Mockito.times(1)).close();

        // -------------------------------------------------
        // Scenario 2: underlying Writer throws an exception – JsonWriter.close() must swallow it.
        // -------------------------------------------------
        Writer exceptionWriter = Mockito.mock(Writer.class);
        Mockito.doThrow(new IOException("simulated failure")).when(exceptionWriter).close();

        JsonWriter writer2 = new JsonWriter(exceptionWriter);
        // The call must not propagate the IOException.
        writer2.close();

        // verify that close() was still attempted on the underlying Writer
        Mockito.verify(exceptionWriter, Mockito.times(1)).close();
    }
}
