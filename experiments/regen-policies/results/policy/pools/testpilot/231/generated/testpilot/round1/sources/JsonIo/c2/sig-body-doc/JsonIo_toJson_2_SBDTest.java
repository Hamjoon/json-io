package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SBDTest {

    /**
     * Tests {@link JsonIo#toJson(OutputStream, Object, WriteOptions)} for:
     * <ul>
     *   <li>correct JSON output</li>
     *   <li>default behavior of closing the stream</li>
     *   <li>ability to keep the stream open when {@code closeStream(false)} is set</li>
     * </ul>
     */
    @Test
    public void testToJson() throws IOException {
        // ---- 1. Verify default options (closeStream = true) ----
        RecordingOutputStream defaultStream = new RecordingOutputStream();
        Map<String, Integer> data = Collections.singletonMap("a", 1);
        JsonIo.toJson(defaultStream, data, null); // null => default WriteOptions

        // The JSON produced by JsonIo for a simple map is {"a":1}
        assertEquals("{\"a\":1}", defaultStream.getContent());

        // By default the stream must be closed
        assertTrue("Stream should be closed with default WriteOptions", defaultStream.isClosed());

        // ---- 2. Verify explicit option closeStream = false ----
        RecordingOutputStream keepOpenStream = new RecordingOutputStream();
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(false)   // keep the stream open after writing
                .build();

        JsonIo.toJson(keepOpenStream, data, opts);

        // JSON content must be identical
        assertEquals("{\"a\":1}", keepOpenStream.getContent());

        // Stream must remain open
        assertFalse("Stream should remain open when closeStream(false) is used", keepOpenStream.isClosed());

        // Additional write to prove the stream is still usable
        keepOpenStream.write(' ');
        assertEquals("{\"a\":1} ", keepOpenStream.getContent());
    }

    /**
     * Simple OutputStream that records everything written to it and whether {@code close()}
     * has been called. Delegates the actual byte storage to an internal {@link ByteArrayOutputStream}.
     */
    private static class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        public boolean isClosed() {
            return closed;
        }

        public String getContent() {
            return delegate.toString();
        }
    }
}
