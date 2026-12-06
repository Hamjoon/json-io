package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class JsonReader_getReader_1_SDTest {

    /** Simple subclass that makes the protected method visible for testing. */
    private static class TestableJsonReader extends JsonReader {
        /** Construct a JsonReader with a dummy stream and default options. */
        TestableJsonReader() {
            super(new ByteArrayInputStream(new byte[0]), new ReadOptions());
        }

        /** Expose the protected {@code getReader} method. */
        public JsonReader.FastReader exposeGetReader(InputStream is) {
            return super.getReader(is);
        }
    }

    @Test
    public void testGetReader() throws IOException {
        // Arrange: a known JSON payload
        String json = "{\"key\":\"value\",\"number\":123}";
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        InputStream input = new ByteArrayInputStream(bytes);

        // Act: obtain the FastReader via the exposed method
        TestableJsonReader reader = new TestableJsonReader();
        JsonReader.FastReader fastReader = reader.exposeGetReader(input);

        // Assert: the FastReader is not null
        assertNotNull("FastReader should not be null", fastReader);

        // Read the entire content from the FastReader
        StringBuilder sb = new StringBuilder();
        char[] buffer = new char[16];
        int read;
        while ((read = fastReader.read(buffer)) != -1) {
            sb.append(buffer, 0, read);
        }
        fastReader.close();

        // Verify that the content read matches the original JSON string
        assertEquals("The content read from FastReader must match the original JSON",
                     json, sb.toString());
    }
}
