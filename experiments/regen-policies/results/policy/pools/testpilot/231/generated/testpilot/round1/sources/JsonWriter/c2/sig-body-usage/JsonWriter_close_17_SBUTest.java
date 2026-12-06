package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link JsonWriter#close()} method.
 */
public class JsonWriter_close_17_SBUTest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // Scenario 1: normal close – the underlying stream is closed exactly once
        // -------------------------------------------------
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        WriteOptions options = new WriteOptionsBuilder().build();
        JsonWriter writer = new JsonWriter(mockOut, options);

        writer.close();                                   // invoke the method under test
        Mockito.verify(mockOut, Mockito.times(1)).close(); // verify close() was delegated

        // -------------------------------------------------
        // Scenario 2: underlying stream throws an exception – JsonWriter must swallow it
        // -------------------------------------------------
        Mockito.reset(mockOut);
        Mockito.doThrow(new IOException("simulated failure")).when(mockOut).close();

        JsonWriter writerWithFaultyStream = new JsonWriter(mockOut, options);
        // No exception should escape from close()
        writerWithFaultyStream.close();

        // Even though an exception was thrown, close() should still have been called once
        Mockito.verify(mockOut, Mockito.times(1)).close();
    }
}
