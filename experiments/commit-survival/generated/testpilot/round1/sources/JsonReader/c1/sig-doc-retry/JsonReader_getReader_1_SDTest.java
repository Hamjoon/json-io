package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Reader;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class JsonReader_getReader_1_SDTest {

    /** Simple subclass that makes the protected method public for testing. */
    private static class TestableJsonReader extends JsonReader {
        /** Construct a JsonReader with dummy options – we only need the protected method. */
        public TestableJsonReader() {
            super(new ReadOptions());
        }

        /** Expose the protected {@code getReader} method. */
        public Reader getReaderPublic(InputStream in) {
            return super.getReader(in);
        }
    }

    @Test
    public void testGetReader() throws IOException {
        // JSON payload – any valid JSON will do.
        String json = "{\"name\":\"John Doe\",\"age\":30,\"active\":true}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Obtain the reader via the public wrapper.
        TestableJsonReader readerWrapper = new TestableJsonReader();
        Reader reader = readerWrapper.getReaderPublic(in);

        // Verify that the returned object is the expected FastReader implementation.
        // The FastReader class is a private static inner class of JsonReader,
        // but its simple name contains "FastReader".
        assertNotNull("Reader should not be null", reader);
        assertTrue("Reader should be an instance of FastReader",
                reader.getClass().getSimpleName().contains("FastReader"));

        // Read the entire content from the Reader and compare with the original JSON.
        BufferedReader br = new BufferedReader(reader);
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line);
        }
        br.close();

        assertEquals("The content read from the FastReader must match the original JSON",
                json, sb.toString());
    }
}
