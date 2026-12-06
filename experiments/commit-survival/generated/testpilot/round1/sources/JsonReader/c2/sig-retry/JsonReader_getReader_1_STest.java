package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Reader;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The method is exercised via a concrete subclass that exposes it as a public method.
 */
public class JsonReader_getReader_1_STest {

    /**
     * Simple concrete subclass that makes the protected {@code getReader} method visible.
     * It also supplies a suitable constructor for {@link JsonReader}.
     */
    private static class TestJsonReader extends JsonReader {
        TestJsonReader() {
            // JsonReader does not have a no‑arg constructor; use the constructor that accepts {@link ReadOptions}.
            // A default {@code ReadOptions} instance is sufficient for this test.
            super(new ReadOptions());
        }

        /**
         * Exposes the protected {@code getReader} method as a public one.
         *
         * @param is the input stream to be wrapped
         * @return a {@link Reader} that reads from the supplied stream
         */
        Reader exposeGetReader(InputStream is) {
            // The original method returns a {@code FastReader}, which is a package‑private subclass of {@link Reader}.
            // Returning it as {@link Reader} is sufficient for the test.
            return super.getReader(is);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // Arrange – create a JsonReader subclass and an InputStream with known content.
        TestJsonReader jsonReader = new TestJsonReader();
        String payload = "hello";
        InputStream input = new ByteArrayInputStream(payload.getBytes("UTF-8"));

        // Act – obtain the Reader via the protected method.
        Reader reader = jsonReader.exposeGetReader(input);

        // Assert – the Reader is non‑null.
        assertNotNull("Reader should not be null", reader);

        // Read the characters back and verify they match the original payload.
        char[] buffer = new char[payload.length()];
        int charsRead = reader.read(buffer);
        assertEquals("Number of characters read should equal payload length",
                     payload.length(), charsRead);
        assertEquals("Content read by Reader should match original payload",
                     payload, new String(buffer));

        // Subsequent reads should indicate end‑of‑stream.
        int eof = reader.read();
        assertEquals("Reading after EOF should return -1", -1, eof);

        // Clean up.
        reader.close();
    }
}
