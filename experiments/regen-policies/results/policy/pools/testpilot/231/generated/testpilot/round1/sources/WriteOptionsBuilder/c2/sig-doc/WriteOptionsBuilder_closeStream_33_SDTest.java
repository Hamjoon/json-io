package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Tests for {@link WriteOptionsBuilder#closeStream(boolean)}.
 */
public class WriteOptionsBuilder_closeStream_33_SDTest {

    /** Simple OutputStream that records whether {@code close()} was called. */
    private static class TrackingOutputStream extends ByteArrayOutputStream {
        boolean closed = false;

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    @Test
    public void testCloseStream() throws Exception {
        // Object to serialize – a simple string is sufficient.
        String payload = "test";

        // -------------------------------------------------
        // Case 1: closeStream(false) – the stream must stay open.
        // -------------------------------------------------
        TrackingOutputStream outNoClose = new TrackingOutputStream();
        WriteOptions optsNoClose = WriteOptionsBuilder.builder()
                .closeStream(false)
                .build();

        JsonIo.write(payload, outNoClose, optsNoClose);
        // The builder should have prevented the stream from being closed.
        assertFalse("Stream should remain open when closeStream(false) is set", outNoClose.closed);

        // -------------------------------------------------
        // Case 2: closeStream(true) – the stream must be closed.
        // -------------------------------------------------
        TrackingOutputStream outClose = new TrackingOutputStream();
        WriteOptions optsClose = WriteOptionsBuilder.builder()
                .closeStream(true)
                .build();

        JsonIo.write(payload, outClose, optsClose);
        // The default (or explicit true) must close the stream after writing.
        assertTrue("Stream should be closed when closeStream(true) is set", outClose.closed);
    }
}
