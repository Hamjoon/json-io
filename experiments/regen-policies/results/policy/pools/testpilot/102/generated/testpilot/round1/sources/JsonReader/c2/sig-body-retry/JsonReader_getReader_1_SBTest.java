package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Reader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The test creates a concrete subclass of {@code JsonReader} that exposes the
 * protected method, feeds it an {@link InputStream} containing UTF‑8 encoded
 * characters and verifies that the returned {@code Reader} correctly reads
 * the characters and is configured with the expected buffer size.
 */
public class JsonReader_getReader_1_SBTest {

    /** Concrete subclass that simply exposes the protected getReader method. */
    private static class ExposedJsonReader extends JsonReader {
        ExposedJsonReader() {
            // JsonReader does not have a no‑arg constructor.  Use the constructor
            // that accepts an InputStream and ReadOptions; the stream can be null
            // because we will supply the real stream when calling exposeGetReader.
            super((InputStream) null, new ReadOptions());
        }

        /** Expose the protected method for testing. */
        Reader exposeGetReader(InputStream is) {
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

        // Obtain the Reader via the protected method.
        ExposedJsonReader reader = new ExposedJsonReader();
        Reader fastReader = reader.exposeGetReader(input);
        assertNotNull("Reader should not be null", fastReader);

        // Verify that the returned object is indeed a Reader.
        assertTrue("Returned object should be a Reader", fastReader instanceof Reader);

        // Read all characters from the Reader.
        char[] buffer = new char[utf8Bytes.length]; // buffer large enough
        int readCount = fastReader.read(buffer);
        assertEquals("Number of characters read should match original length",
                original.length(), readCount);
        String readBack = new String(buffer, 0, readCount);
        assertEquals("Content read through Reader must equal original string",
                original, readBack);

        // Verify internal buffer size (65536) via reflection.
        // The concrete implementation returned by getReader is a FastReader
        // (a private static class inside JsonReader).  We obtain its class at runtime.
        Class<?> fastReaderClass = fastReader.getClass();
        Field bufferSizeField = fastReaderClass.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        int bufferSize = (int) bufferSizeField.get(fastReader);
        assertEquals("FastReader should be created with a buffer size of 65536",
                65536, bufferSize);
    }
}
