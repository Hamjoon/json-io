package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SBDTest {

    /**
     * A ByteArrayOutputStream that remembers when it has been closed and
     * throws an IOException on any subsequent write operation.
     */
    private static final class CloseDetectingOutputStream extends ByteArrayOutputStream {
        private boolean closed = false;

        @Override
        public void close() throws IOException {
            super.close();
            closed = true;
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
    public void testToJson() throws Exception {
        // ------------------------------------------------------------
        // 1. Default WriteOptions (null) – stream should be closed after write
        // ------------------------------------------------------------
        CloseDetectingOutputStream defaultOut = new CloseDetectingOutputStream();
        Map<String, Integer> sample = new HashMap<>();
        sample.put("alpha", 42);
        JsonIo.toJson(defaultOut, sample, null);
        String defaultJson = defaultOut.toString("UTF-8");
        assertTrue("JSON should contain the key \"alpha\"", defaultJson.contains("\"alpha\""));

        // after the call the stream is expected to be closed (default behaviour)
        try {
            defaultOut.write(0);
            fail("Expected IOException because the stream should be closed after toJson with default options");
        } catch (IOException ignored) {
            // expected
        }

        // ------------------------------------------------------------
        // 2. Custom WriteOptions with closeStream = false – stream stays open
        // ------------------------------------------------------------
        ByteArrayOutputStream openOut = new ByteArrayOutputStream();
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(mockOptions.isCloseStream()).thenReturn(false);
        JsonIo.toJson(openOut, sample, mockOptions);
        String openJson = openOut.toString("UTF-8");
        assertTrue("JSON should contain the key \"alpha\" when using mock options", openJson.contains("\"alpha\""));

        // stream must still be writable
        openOut.write('X');
        String afterWrite = openOut.toString("UTF-8");
        assertTrue("Stream should still be open and contain the extra character", afterWrite.endsWith("X"));

        // verify that JsonIo consulted the option
        Mockito.verify(mockOptions).isCloseStream();

        // ------------------------------------------------------------
        // 3. Null OutputStream – should throw IllegalArgumentException
        // ------------------------------------------------------------
        try {
            JsonIo.toJson(null, sample, null);
            fail("Expected IllegalArgumentException for null OutputStream");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
