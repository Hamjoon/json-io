package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SBUTest {

    /**
     * A ByteArrayOutputStream that throws an IOException if a write is attempted after it has been closed.
     */
    private static class TestOutputStream extends ByteArrayOutputStream {
        private boolean closed = false;

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        @Override
        public void write(int b) throws IOException {
            if (closed) {
                throw new IOException("Stream closed");
            }
            super.write(b);
        }
    }

    @Test
    public void testToJson() {
        // Arrange: a deterministic map so the JSON field order is predictable
        Map<String, Integer> data = new LinkedHashMap<>();
        data.put("a", 1);
        data.put("b", 2);

        // WriteOptions: close the stream after writing, no pretty‑print
        WriteOptions options = new WriteOptionsBuilder()
                .closeStream(true)   // we want to verify the stream is closed
                .prettyPrint(false)
                .build();

        TestOutputStream out = new TestOutputStream();

        // Act: write JSON to the stream
        JsonIo.toJson(out, data, options);

        // Assert: the JSON output is exactly what we expect
        String json = out.toString();
        assertEquals("{\"a\":1,\"b\":2}", json);

        // Assert: the stream has been closed (any further write should throw IOException)
        try {
            out.write('x');
            fail("Expected IOException because the stream should be closed");
        } catch (IOException e) {
            // Expected path – the stream is closed
            assertTrue(e.getMessage().contains("Stream closed"));
        }
    }
}
