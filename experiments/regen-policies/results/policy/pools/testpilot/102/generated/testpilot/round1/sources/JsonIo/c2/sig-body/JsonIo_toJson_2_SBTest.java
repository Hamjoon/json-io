package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJson(OutputStream, Object, WriteOptions)}.
 */
public class JsonIo_toJson_2_SBTest {

    /**
     * Verifies that:
     * <ul>
     *   <li>The JSON representation of a simple map is written to the supplied {@link OutputStream}.</li>
     *   <li>The {@code closeStream} flag in {@link WriteOptions} controls whether the stream is closed after writing.</li>
     *   <li>A {@code null} {@code WriteOptions} argument falls back to the default options without throwing.</li>
     * </ul>
     */
    @Test
    public void testToJson() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a simple source object (a map) and the expected JSON fragments.
        // ------------------------------------------------------------
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        // JSON output order is not guaranteed, so we check for fragments.
        String fragmentA = "\"a\":1";
        String fragmentB = "\"b\":2";

        // ------------------------------------------------------------
        // 2. Verify that a non‑null WriteOptions with closeStream = true
        //    closes the stream after the call.
        // ------------------------------------------------------------
        TestOutputStream outClose = new TestOutputStream();
        WriteOptions optsClose = WriteOptionsBuilder.writeOptions()
                                                    .withCloseStream(true)
                                                    .build();

        JsonIo.toJson(outClose, source, optsClose);

        // The JSON must contain both fragments.
        String jsonClose = outClose.getCaptured();
        assertThat(jsonClose, Matchers.allOf(
                Matchers.containsString(fragmentA),
                Matchers.containsString(fragmentB)));

        // Because closeStream = true the stream should be marked closed.
        // Any further write must throw an IOException.
        try {
            outClose.write('x');
            fail("Expected IOException because the stream should be closed");
        } catch (IOException expected) {
            // expected – stream is closed
        }

        // ------------------------------------------------------------
        // 3. Verify that a WriteOptions with closeStream = false leaves the
        //    stream open, allowing further writes.
        // ------------------------------------------------------------
        TestOutputStream outOpen = new TestOutputStream();
        WriteOptions optsOpen = WriteOptionsBuilder.writeOptions()
                                                   .withCloseStream(false)
                                                   .build();

        JsonIo.toJson(outOpen, source, optsOpen);

        // JSON must still contain the expected fragments.
        String jsonOpen = outOpen.getCaptured();
        assertThat(jsonOpen, Matchers.allOf(
                Matchers.containsString(fragmentA),
                Matchers.containsString(fragmentB)));

        // The stream should still be writable.
        outOpen.write('y'); // should NOT throw
        // Verify that the extra byte was indeed appended.
        assertTrue(outOpen.getCaptured().endsWith("y"));

        // ------------------------------------------------------------
        // 4. Verify that passing a null WriteOptions uses the default options
        //    (which by default do NOT close the stream for a ByteArrayOutputStream).
        // ------------------------------------------------------------
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, source, null);
        String jsonDefault = baos.toString("UTF-8");
        assertThat(jsonDefault, Matchers.allOf(
                Matchers.containsString(fragmentA),
                Matchers.containsString(fragmentB)));
    }

    /**
     * Simple {@link OutputStream} implementation that records everything written to it
     * and can be configured to throw an {@link IOException} after being closed.
     */
    private static class TestOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            if (closed) {
                throw new IOException("Stream is closed");
            }
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (closed) {
                throw new IOException("Stream is closed");
            }
            delegate.write(b, off, len);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        /**
         * @return the data written to this stream as a UTF‑8 string.
         */
        String getCaptured() {
            return delegate.toString();
        }
    }
}
