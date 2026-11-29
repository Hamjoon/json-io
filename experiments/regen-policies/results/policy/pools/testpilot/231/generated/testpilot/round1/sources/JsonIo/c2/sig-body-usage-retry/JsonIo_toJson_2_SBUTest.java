package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SBUTest {

    /**
     * Simple OutputStream that delegates to a {@link ByteArrayOutputStream}
     * while remembering whether {@code close()} was invoked.
     */
    private static final class CloseTrackingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();               // ByteArrayOutputStream's close does nothing
        }

        public boolean isClosed() {
            return closed;
        }

        public String toString(String charsetName) throws IOException {
            return delegate.toString(charsetName);
        }
    }

    @Test
    public void testToJson() throws Exception {
        // Arrange: a deterministic map so JSON order is predictable
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Use a real ByteArrayOutputStream wrapped in a helper that tracks close()
        CloseTrackingOutputStream out = new CloseTrackingOutputStream();

        // Build WriteOptions that request the stream be closed after writing
        WriteOptions options = new WriteOptionsBuilder()
                .closeStream(true)   // ensure close() is invoked
                .build();

        // Act: write JSON to the output stream
        JsonIo.toJson(out, map, options);

        // Assert: the stream was closed
        assertTrue("OutputStream should have been closed", out.isClosed());

        // Assert: the JSON output matches the expected string
        String json = out.toString("UTF-8");
        assertEquals("{\"a\":1,\"b\":2}", json);
    }
}
