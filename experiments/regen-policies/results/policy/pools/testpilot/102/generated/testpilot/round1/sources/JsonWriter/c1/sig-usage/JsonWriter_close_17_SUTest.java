package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Writer;

/**
 * Tests the {@link JsonWriter#close()} method.
 */
public class JsonWriter_close_17_SUTest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // Scenario 1: closeStream = true  → underlying writer should be closed
        // -------------------------------------------------
        Writer mockWriter = Mockito.mock(Writer.class);
        WriteOptions optsClose = new WriteOptionsBuilder()
                .closeStream(true)
                .build();

        JsonWriter jsonWriterClose = new JsonWriter(mockWriter, optsClose);
        jsonWriterClose.close();

        // verify that the underlying writer's close() was invoked exactly once
        Mockito.verify(mockWriter, Mockito.times(1)).close();

        // -------------------------------------------------
        // Scenario 2: closeStream = false → underlying writer must stay open
        // -------------------------------------------------
        Mockito.reset(mockWriter); // clear previous interactions
        WriteOptions optsNoClose = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        JsonWriter jsonWriterNoClose = new JsonWriter(mockWriter, optsNoClose);
        jsonWriterNoClose.close();

        // verify that close() was never called on the underlying writer
        Mockito.verify(mockWriter, Mockito.never()).close();
    }
}
