package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class JsonReader_getReader_1_STest {

    /** Simple concrete subclass that makes the protected method public for testing. */
    private static class TestableJsonReader extends JsonReader {
        public TestableJsonReader() {
            // JsonReader does not have a no‑arg constructor.
            // Use the constructor that accepts an InputStream and ReadOptions.
            // An empty stream and default options are sufficient for the test.
            super(new ByteArrayInputStream(new byte[0]), new ReadOptions());
        }

        /** Expose the protected getReader method. */
        public JsonReader.FastReader getReaderPublic(InputStream in) {
            return super.getReader(in);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // Arrange – a known byte sequence
        String payload = "abc";
        InputStream in = new ByteArrayInputStream(payload.getBytes("UTF-8"));

        // Act – obtain the FastReader via the exposed method
        TestableJsonReader reader = new TestableJsonReader();
        JsonReader.FastReader fastReader = reader.getReaderPublic(in);

        // Assert – FastReader should return the same characters in order
        assertNotNull("FastReader should not be null", fastReader);
        assertEquals('a', fastReader.read());
        assertEquals('b', fastReader.read());
        assertEquals('c', fastReader.read());
        // End of stream should be indicated by -1
        assertEquals(-1, fastReader.read());
    }
}
