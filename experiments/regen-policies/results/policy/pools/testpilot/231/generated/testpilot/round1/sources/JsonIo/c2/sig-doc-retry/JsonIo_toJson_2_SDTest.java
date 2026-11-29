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
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJson(java.io.OutputStream, Object, WriteOptions)}.
 */
public class JsonIo_toJson_2_SDTest {

    /**
     * A ByteArrayOutputStream that behaves like a normal stream but throws an {@link IOException}
     * if a write is attempted after the stream has been closed.
     */
    private static class CloseAwareByteArrayOutputStream extends ByteArrayOutputStream {
        private boolean closed = false;

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        @Override
        public void write(int b) throws IOException {
            if (closed) {
                throw new IOException("Stream is closed");
            }
            super.write(b);
        }
    }

    @Test
    public void testToJson() throws IOException {
        // --------------------------------------------------------------------
        // 1. Default behavior (writeOptions == null) – stream should be closed
        // --------------------------------------------------------------------
        CloseAwareByteArrayOutputStream outDefault = new CloseAwareByteArrayOutputStream();
        Map<String, Object> data = new HashMap<>();
        data.put("a", 1);

        // Serialize with default options (null)
        JsonIo.toJson(outDefault, data, null);
        String jsonDefault = outDefault.toString("UTF-8");

        // Verify JSON content
        assertThat(jsonDefault, Matchers.containsString("\"a\":1"));

        // The default behavior closes the stream; any further write must fail
        try {
            outDefault.write('x');
            fail("Expected IOException because the stream should be closed after toJson with default options.");
        } catch (IOException expected) {
            // expected – stream is closed
        }

        // --------------------------------------------------------------------
        // 2. closeStream(false) – stream must remain open after serialization
        // --------------------------------------------------------------------
        CloseAwareByteArrayOutputStream outOpen = new CloseAwareByteArrayOutputStream();
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(false)   // keep the stream open
                .build();

        // Serialize with custom options that keep the stream open
        JsonIo.toJson(outOpen, data, opts);
        // Write additional data to prove the stream is still usable
        outOpen.write('x');

        String jsonOpen = outOpen.toString("UTF-8");

        // Verify JSON content is present
        assertThat(jsonOpen, Matchers.containsString("\"a\":1"));
        // Verify the extra byte we wrote is present at the end
        assertTrue("The stream should contain the extra 'x' character.", jsonOpen.endsWith("x"));
    }
}
