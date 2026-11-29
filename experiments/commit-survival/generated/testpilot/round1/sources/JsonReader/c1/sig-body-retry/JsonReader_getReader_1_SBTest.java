package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 */
public class JsonReader_getReader_1_SBTest {

    @Test
    public void testGetReader() throws Exception {
        // ------------------------------------------------------------
        // Arrange: a known UTF‑8 string and its InputStream
        // ------------------------------------------------------------
        String original = "Hello, 世界!";                     // contains non‑ASCII characters
        byte[] bytes = original.getBytes("UTF-8");
        InputStream input = new ByteArrayInputStream(bytes);

        // ------------------------------------------------------------
        // Act: create a JsonReader and invoke the protected getReader method via reflection
        // ------------------------------------------------------------
        // JsonReader does not have a public no‑arg constructor.  The constructor that
        // accepts only ReadOptions is public and does not require an InputStream,
        // which is perfect for our test because we will supply the InputStream later.
        JsonReader jsonReader = new JsonReader(new ReadOptions());

        Method getReaderMethod = JsonReader.class.getDeclaredMethod("getReader", InputStream.class);
        getReaderMethod.setAccessible(true);
        Object result = getReaderMethod.invoke(jsonReader, input);

        assertNotNull("getReader should not return null", result);
        assertTrue("Result should be an instance of FastReader", result instanceof FastReader);
        FastReader fastReader = (FastReader) result;

        // ------------------------------------------------------------
        // Assert: reading from the FastReader yields the original string (proves UTF‑8 handling)
        // ------------------------------------------------------------
        StringBuilder sb = new StringBuilder();
        int ch;
        while ((ch = fastReader.read()) != -1) {
            sb.append((char) ch);
        }
        assertEquals("Content read from FastReader must match original UTF‑8 string",
                     original, sb.toString());

        // ------------------------------------------------------------
        // Additional sanity check: the FastReader should have been constructed
        // with the expected buffer size (8192).  FastReader stores its buffer size
        // in a private field named 'bufferSize' – access it via reflection.
        // ------------------------------------------------------------
        try {
            java.lang.reflect.Field bufferSizeField = FastReader.class.getDeclaredField("bufferSize");
            bufferSizeField.setAccessible(true);
            int bufferSize = bufferSizeField.getInt(fastReader);
            assertEquals("FastReader buffer size should be 8192 as defined in JsonReader#getReader",
                         8192, bufferSize);
        } catch (NoSuchFieldException ignored) {
            // If FastReader implementation changes and the field disappears, we simply skip this check.
        }
    }
}
