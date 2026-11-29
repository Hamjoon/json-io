package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The test uses a subclass that exposes the method as public, then verifies
 * that the returned {@code Reader} correctly reads the supplied JSON.
 */
public class JsonReader_getReader_1_SBDTest {

    /**
     * Subclass of {@link JsonReader} that makes the protected {@code getReader}
     * method publicly accessible for testing.
     */
    private static class TestableJsonReader extends JsonReader {
        /** Construct a JsonReader with default {@link ReadOptions}. */
        TestableJsonReader() {
            super(new ReadOptions());
        }

        /** Expose the protected method as public for the test. */
        public Reader getReaderPublic(InputStream inputStream) {
            return super.getReader(inputStream);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // Prepare a simple JSON payload.
        String json = "{\"name\":\"John Doe\",\"age\":30}";
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        InputStream input = new ByteArrayInputStream(bytes);

        // Obtain the Reader via the exposed method.
        TestableJsonReader reader = new TestableJsonReader();
        Reader fastReader = reader.getReaderPublic(input);
        assertNotNull("Reader should not be null", fastReader);

        // Read the content back from the Reader.
        StringBuilder sb = new StringBuilder();
        char[] buffer = new char[64];
        int read;
        while ((read = fastReader.read(buffer)) != -1) {
            sb.append(buffer, 0, read);
        }
        fastReader.close();

        // Verify that the content read matches the original JSON.
        assertEquals("The Reader should return the exact JSON content", json, sb.toString());
    }
}
