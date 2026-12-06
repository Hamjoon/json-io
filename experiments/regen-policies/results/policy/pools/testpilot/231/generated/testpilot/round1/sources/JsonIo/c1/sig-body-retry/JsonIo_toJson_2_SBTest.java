package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SBTest {

    /**
     * Verifies that {@link JsonIo#toJson(java.io.OutputStream, Object, WriteOptions)} correctly writes JSON
     * to the supplied {@link java.io.OutputStream} and respects the {@code closeStream} flag in {@link WriteOptions}.
     */
    @Test
    public void testToJson() throws IOException {
        // ---- 1. Prepare a simple source object ----
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 42);
        source.put("beta", 7);

        // ---- 2. Test with closeStream = true ----
        RecordingOutputStream outClose = new RecordingOutputStream();
        // Build WriteOptions with closeStream = true using the available builder API
        WriteOptions optsClose = new WriteOptionsBuilder()
                .withCloseStream(true)
                .build();

        JsonIo.toJson(outClose, source, optsClose);

        // The JSON produced by JsonIo for a Map is deterministic (field order is the map's iteration order,
        // which for a HashMap is not guaranteed).  To make the test robust we compare the parsed content.
        String jsonClose = outClose.toString("UTF-8");
        assertTrue("JSON output should contain key \"alpha\"", jsonClose.contains("\"alpha\""));
        assertTrue("JSON output should contain key \"beta\"", jsonClose.contains("\"beta\""));
        assertTrue("JSON output should contain value 42", jsonClose.contains("42"));
        assertTrue("JSON output should contain value 7", jsonClose.contains("7"));
        assertTrue("OutputStream should have been closed when closeStream=true", outClose.isClosed());

        // ---- 3. Test with closeStream = false ----
        RecordingOutputStream outNoClose = new RecordingOutputStream();
        WriteOptions optsNoClose = new WriteOptionsBuilder()
                .withCloseStream(false)
                .build();

        JsonIo.toJson(outNoClose, source, optsNoClose);

        String jsonNoClose = outNoClose.toString("UTF-8");
        assertEquals("JSON output should be identical regardless of closeStream flag", jsonClose, jsonNoClose);
        assertFalse("OutputStream should NOT have been closed when closeStream=false", outNoClose.isClosed());
    }

    /**
     * Simple {@link ByteArrayOutputStream} subclass that records whether {@code close()} was invoked.
     */
    private static class RecordingOutputStream extends ByteArrayOutputStream {
        private boolean closed = false;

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
