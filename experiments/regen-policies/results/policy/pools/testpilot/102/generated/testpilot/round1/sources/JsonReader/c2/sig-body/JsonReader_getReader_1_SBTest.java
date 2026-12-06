package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The test creates a concrete subclass of {@code JsonReader} that exposes the
 * protected method, feeds it an {@link InputStream} containing UTF‑8 encoded
 * characters and verifies that the returned {@code FastReader} correctly reads
 * the characters and is configured with the expected buffer size.
 */
public class JsonReader_getReader_1_SBTest {

    /** Concrete subclass that simply exposes the protected getReader method. */
    private static class ExposedJsonReader extends JsonReader {
        FastReader exposeGetReader(InputStream is) {
            return super.getReader(is);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // A string containing characters that require multi‑byte UTF‑8 encoding.
        final String original = "Hello, 世界 🌍!";
        // Encode the string as UTF‑8 bytes.
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        InputStream input = new ByteArrayInputStream(utf8Bytes);

        // Obtain the FastReader via the protected method.
        ExposedJsonReader reader = new ExposedJsonReader();
        FastReader fastReader = reader.exposeGetReader(input);
        assertNotNull("FastReader should not be null", fastReader);

        // Verify that FastReader is a Reader (it extends java.io.Reader in the library).
        assertTrue("FastReader should be a Reader", fastReader instanceof Reader);

        // Read all characters from the FastReader.
        char[] buffer = new char[utf8Bytes.length]; // buffer large enough
        int readCount = fastReader.read(buffer);
        assertEquals("Number of characters read should match original length",
                original.length(), readCount);
        String readBack = new String(buffer, 0, readCount);
        assertEquals("Content read through FastReader must equal original string",
                original, readBack);

        // Verify internal buffer size (65536) via reflection.
        // FastReader has a private int field named 'bufferSize' in the library.
        Field bufferSizeField = FastReader.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        int bufferSize = (int) bufferSizeField.get(fastReader);
        assertEquals("FastReader should be created with a buffer size of 65536",
                65536, bufferSize);
    }
}
