package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJson(OutputStream, Object, WriteOptions)}.
 */
public class JsonIo_toJson_2_SBUTest {

    /**
     * Verifies that JsonIo writes JSON to the supplied OutputStream respecting the
     * {@code prettyPrint} and {@code closeStream} options.
     */
    @Test
    public void testToJson() throws IOException {
        // ------------------------------------------------------------
        // 1. Prepare a simple source object
        // ------------------------------------------------------------
        Map<String, Object> source = new HashMap<>();
        source.put("name", "Alice");
        source.put("age", 30);

        // ------------------------------------------------------------
        // 2. Test with closeStream = true and prettyPrint = true
        // ------------------------------------------------------------
        TestOutputStream outClose = new TestOutputStream();
        WriteOptions optsClose = new WriteOptionsBuilder()
                .prettyPrint(true)   // produce multi‑line JSON
                .closeStream(true)   // JsonIo should close the stream
                .build();

        JsonIo.toJson(outClose, source, optsClose);

        // The output should contain line‑breaks because prettyPrint is enabled
        String jsonPretty = outClose.getContent();
        assertThat("Pretty‑printed JSON should contain a newline", jsonPretty, Matchers.containsString("\n"));
        // Verify that the stream was closed by JsonIo
        assertTrue("OutputStream should be marked as closed", outClose.isClosed());

        // Attempting to write after close must fail
        try {
            outClose.write('x');
            fail("Expected IOException when writing to a closed stream");
        } catch (IOException ignored) {
            // expected
        }

        // ------------------------------------------------------------
        // 3. Test with closeStream = false (stream stays open)
        // ------------------------------------------------------------
        TestOutputStream outOpen = new TestOutputStream();
        WriteOptions optsOpen = new WriteOptionsBuilder()
                .prettyPrint(false) // compact JSON
                .closeStream(false) // keep stream open
                .build();

        JsonIo.toJson(outOpen, source, optsOpen);

        // The output should be a single line (no newline characters)
        String jsonCompact = outOpen.getContent();
        assertThat("Compact JSON should not contain a newline", jsonCompact, Matchers.not(Matchers.containsString("\n")));

        // Stream must remain open
        assertFalse("OutputStream should remain open", outOpen.isClosed());

        // Writing after JsonIo call must succeed
        outOpen.write('x'); // should not throw
        // Ensure the extra byte is present at the end of the captured content
        assertTrue("Captured content should end with the extra byte", outOpen.getContent().endsWith("x"));
    }

    /**
     * Simple OutputStream that records written bytes, tracks whether {@code close()}
     * has been called, and throws an {@link IOException} on any write after being closed.
     */
    private static class TestOutputStream extends OutputStream {
        private final StringBuilder buffer = new StringBuilder();
        private boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            if (closed) {
                throw new IOException("Stream is closed");
            }
            buffer.append((char) b);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        String getContent() {
            return buffer.toString();
        }

        boolean isClosed() {
            return closed;
        }
    }
}
