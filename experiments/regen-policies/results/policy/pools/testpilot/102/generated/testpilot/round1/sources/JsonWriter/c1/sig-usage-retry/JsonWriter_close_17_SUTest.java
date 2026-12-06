package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;

/**
 * Tests the {@link JsonWriter#close()} method.
 */
public class JsonWriter_close_17_SUTest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // Scenario 1: closeStream = true  → underlying stream should be closed
        // -------------------------------------------------
        OutputStream mockStream = Mockito.mock(OutputStream.class);
        WriteOptions optsClose = new WriteOptionsBuilder()
                .closeStream(true)
                .build();

        JsonWriter jsonWriterClose = new JsonWriter(mockStream, optsClose);
        jsonWriterClose.close();

        // verify that the underlying stream's close() was invoked exactly once
        Mockito.verify(mockStream, Mockito.times(1)).close();

        // -------------------------------------------------
        // Scenario 2: closeStream = false → underlying stream must stay open
        // -------------------------------------------------
        Mockito.reset(mockStream); // clear previous interactions
        WriteOptions optsNoClose = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        JsonWriter jsonWriterNoClose = new JsonWriter(mockStream, optsNoClose);
        jsonWriterNoClose.close();

        // verify that close() was never called on the underlying stream
        Mockito.verify(mockStream, Mockito.never()).close();
    }
}
