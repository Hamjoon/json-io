package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader.FastReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonReader_getReader_1_SBTest {

    /**
     * Subclass that makes the protected {@code getReader} method visible for testing.
     * It supplies a minimal constructor required by {@link JsonReader}.
     */
    private static class TestJsonReader extends JsonReader {
        TestJsonReader() {
            // JsonReader does not have a no‑arg constructor; provide a dummy InputStream
            // and default ReadOptions so the object can be instantiated.
            super(new ByteArrayInputStream(new byte[0]), new ReadOptions());
        }

        FastReader exposeGetReader(InputStream input) {
            return super.getReader(input);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // Arrange – a simple UTF‑8 string and its InputStream
        String original = "The quick brown fox jumps over the lazy dog.";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(bytes);

        // Act – obtain the FastReader via the protected method
        TestJsonReader reader = new TestJsonReader();
        FastReader fastReader = reader.exposeGetReader(in);

        // Assert – the FastReader should read the exact same characters
        assertNotNull("FastReader should not be null", fastReader);
        assertTrue("FastReader should be a Reader", fastReader instanceof Reader);

        // Read all characters from the FastReader
        StringBuilder sb = new StringBuilder();
        Reader r = fastReader;
        char[] buffer = new char[16];
        int n;
        while ((n = r.read(buffer)) != -1) {
            sb.append(buffer, 0, n);
        }
        r.close();

        assertEquals("Content read through FastReader must match original string",
                original, sb.toString());
    }
}
