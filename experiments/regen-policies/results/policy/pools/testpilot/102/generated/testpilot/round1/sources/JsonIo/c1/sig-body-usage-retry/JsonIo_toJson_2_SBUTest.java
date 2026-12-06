package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SBUTest {

    /**
     * Tests {@link JsonIo#toJson(OutputStream, Object, WriteOptions)}:
     * <ul>
     *   <li>JSON is correctly written to the provided {@link OutputStream}.</li>
     *   <li>The {@code closeStream} flag in {@link WriteOptions} causes the stream to be closed.</li>
     *   <li>Passing {@code null} for {@code WriteOptions} falls back to the default options without throwing.</li>
     * </ul>
     */
    @Test
    public void testToJson() throws Exception {
        // ----- arrange -----
        // Simple map to be serialized
        Map<String, String> map = new HashMap<>();
        map.put("hello", "world");

        // OutputStream that records written bytes and whether close() was called
        TestOutputStream out = new TestOutputStream();

        // WriteOptions with closeStream = true and typeInfo disabled (so we get a clean JSON)
        WriteOptions options = new WriteOptionsBuilder()
                .closeStream(true)                     // we want the stream to be closed after writing
                .typeInfo(WriteOptions.TypeInfo.NO)    // suppress type metadata
                .build();

        // ----- act -----
        JsonIo.toJson(out, map, options);

        // ----- assert -----
        // Verify JSON content (compact form, no pretty‑print)
        String json = out.getContent().trim();
        assertEquals("{\"hello\":\"world\"}", json);

        // Verify that the stream was closed because closeStream was true
        assertTrue("OutputStream should be closed when closeStream=true", out.isClosed());

        // ----- additional check: null WriteOptions -----
        // Ensure that a null WriteOptions does not cause NPE and still writes JSON.
        TestOutputStream out2 = new TestOutputStream();
        JsonIo.toJson(out2, map, null);
        String json2 = out2.getContent().trim();

        // The default WriteOptions includes type information, so we only assert that the
        // expected key/value pair is present and that the stream remains open.
        assertTrue("JSON should contain the serialized entry", json2.contains("\"hello\":\"world\""));
        // The default WriteOptions does not close the stream, so it should remain open.
        assertFalse("Default WriteOptions should not close the stream", out2.isClosed());
    }

    /**
     * Minimal OutputStream implementation that records written data and whether close()
     * has been invoked. This avoids the behaviour of {@link java.io.ByteArrayOutputStream},
     * whose close() method is a no‑op.
     */
    private static class TestOutputStream extends OutputStream {
        private final java.io.ByteArrayOutputStream delegate = new java.io.ByteArrayOutputStream();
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

        /** Returns the UTF‑8 string that has been written to this stream. */
        String getContent() throws IOException {
            return delegate.toString("UTF-8");
        }

        /** Indicates whether {@link #close()} has been called. */
        boolean isClosed() {
            return closed;
        }
    }
}
