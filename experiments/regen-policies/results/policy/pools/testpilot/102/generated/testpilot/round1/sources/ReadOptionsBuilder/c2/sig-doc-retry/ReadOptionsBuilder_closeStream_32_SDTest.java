package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SDTest {

    /**
     * Verifies that the {@code closeStream(boolean)} flag on {@link ReadOptionsBuilder}
     * correctly influences whether the supplied {@link java.io.InputStream} is closed
     * after a read operation performed by {@link JsonIo}.
     */
    @Test
    public void testCloseStream() throws IOException {
        // JSON payload – a simple integer value.
        byte[] json = "123".getBytes(StandardCharsets.UTF_8);

        // --------------------------------------------------------------------
        // Scenario 1: closeStream(false) – the stream must remain open.
        // --------------------------------------------------------------------
        TrackingInputStream streamNoClose = new TrackingInputStream(json);
        ReadOptions optsNoClose = new ReadOptionsBuilder()
                .closeStream(false)          // explicitly keep the stream open
                .build();

        // JsonIo.read(InputStream, ReadOptions) returns Object; cast to Integer.
        Integer resultNoClose = (Integer) JsonIo.read(streamNoClose, optsNoClose);
        assertEquals(Integer.valueOf(123), resultNoClose);
        assertFalse("Stream should NOT have been closed when closeStream(false) is set",
                streamNoClose.isClosed());

        // --------------------------------------------------------------------
        // Scenario 2: closeStream(true) – the stream must be closed.
        // --------------------------------------------------------------------
        TrackingInputStream streamClose = new TrackingInputStream(json);
        ReadOptions optsClose = new ReadOptionsBuilder()
                .closeStream(true)           // request the stream to be closed
                .build();

        Integer resultClose = (Integer) JsonIo.read(streamClose, optsClose);
        assertEquals(Integer.valueOf(123), resultClose);
        assertTrue("Stream should have been closed when closeStream(true) is set",
                streamClose.isClosed());
    }

    /**
     * Simple {@link ByteArrayInputStream} subclass that records whether {@code close()}
     * has been invoked.
     */
    private static class TrackingInputStream extends ByteArrayInputStream {
        private boolean closed = false;

        TrackingInputStream(byte[] buf) {
            super(buf);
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
