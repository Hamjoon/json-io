package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.FastReader;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonReader_getReader_1_SBDTest {

    /**
     * Subclass that makes the protected {@code getReader(InputStream)} method visible for testing.
     */
    private static class JsonReaderExposer extends JsonReader {
        public FastReader exposeGetReader(InputStream is) {
            return super.getReader(is);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // JSON containing ASCII and a non‑ASCII character to verify UTF‑8 handling
        String json = "{\"message\":\"Hello, world!\", \"emoji\":\"\uD83D\uDE00\", \"accent\":\"café\"}";
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        InputStream input = new ByteArrayInputStream(bytes);

        JsonReaderExposer reader = new JsonReaderExposer();
        FastReader fastReader = reader.exposeGetReader(input);
        assertNotNull("FastReader should not be null", fastReader);

        // Read all characters from the FastReader
        StringBuilder sb = new StringBuilder();
        char[] buffer = new char[256];
        int read;
        while ((read = fastReader.read(buffer)) != -1) {
            sb.append(buffer, 0, read);
        }
        fastReader.close();

        assertEquals("The content read from FastReader must match the original JSON", json, sb.toString());
    }
}
