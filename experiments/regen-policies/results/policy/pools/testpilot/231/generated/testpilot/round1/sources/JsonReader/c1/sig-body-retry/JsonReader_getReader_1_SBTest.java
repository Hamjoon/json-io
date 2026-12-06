package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Reader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 */
public class JsonReader_getReader_1_SBTest {

    /**
     * Subclass that exposes the protected {@code getReader} method as public.
     * The {@code JsonReader} class does not have a no‑arg constructor, so we
     * invoke the {@code JsonReader(ReadOptions)} constructor with default options.
     */
    private static class TestJsonReader extends JsonReader {
        TestJsonReader() {
            super(new ReadOptions());   // use the constructor that only needs ReadOptions
        }

        /** Expose the protected method for the test. */
        public Reader getReaderPublic(InputStream is) {
            return super.getReader(is);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // Prepare a UTF‑8 string containing ASCII and non‑ASCII characters.
        String original = "Hello © 😀";
        byte[] data = original.getBytes(StandardCharsets.UTF_8);
        InputStream input = new ByteArrayInputStream(data);

        // Obtain the FastReader (as a Reader) via the exposed method.
        TestJsonReader jsonReader = new TestJsonReader();
        Reader fastReader = jsonReader.getReaderPublic(input);
        assertNotNull("Reader should not be null", fastReader);

        // Verify that the Reader correctly reads the UTF‑8 content.
        StringBuilder sb = new StringBuilder();
        char[] buf = new char[32];
        int n;
        while ((n = fastReader.read(buf)) != -1) {
            sb.append(buf, 0, n);
        }
        assertEquals("Content read by Reader must match original UTF‑8 string",
                original, sb.toString());

        // Verify the internal buffer size (expected 65536) via reflection.
        Field bufferField = fastReader.getClass().getDeclaredField("buf");
        bufferField.setAccessible(true);
        char[] internalBuf = (char[]) bufferField.get(fastReader);
        assertEquals("Reader internal buffer size must be 65536",
                65536, internalBuf.length);
    }
}
