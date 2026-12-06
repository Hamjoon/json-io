package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Tests the {@link JsonWriter#close()} method.
 */
public class JsonWriter_close_17_SBUTest {

    /**
     * Verifies that {@code JsonWriter.close()} forwards the close call to the underlying
     * {@link OutputStream} and that any exception thrown by the stream is swallowed.
     */
    @Test
    public void testClose() throws Exception {
        // ---------- scenario 1: normal close ----------
        TestOutputStream normalStream = new TestOutputStream();
        JsonWriter writer = new JsonWriter(normalStream);
        writer.close();
        assertTrue("The underlying stream should be marked as closed", normalStream.isClosed());

        // ---------- scenario 2: exception is swallowed ----------
        OutputStream faultyStream = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("simulated failure")).when(faultyStream).close();

        JsonWriter writerWithFault = new JsonWriter(faultyStream);
        // No exception should propagate out of close()
        writerWithFault.close();

        // Verify that close() was indeed invoked on the mock
        Mockito.verify(faultyStream).close();
    }

    /**
     * Simple {@link OutputStream} implementation that records whether {@code close()}
     * has been called.
     */
    private static class TestOutputStream extends OutputStream {
        private boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            // No-op – we only care about close()
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        boolean isClosed() {
            return closed;
        }
    }
}
