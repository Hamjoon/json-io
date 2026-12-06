package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 */
public class JsonReader_getReader_1_SDTest {

    /**
     * Subclass that makes the protected {@code getReader} method visible for testing.
     */
    private static class TestableJsonReader extends JsonReader {
        /**
         * Exposes the protected {@code getReader} method.
         *
         * @param in the input stream containing JSON
         * @return the {@code FastReader} instance used internally by {@code JsonReader}
         */
        public JsonReader.FastReader exposeGetReader(InputStream in) {
            return super.getReader(in);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // Arrange: a simple JSON payload
        String json = "{\"name\":\"Cedar\",\"value\":42}";
        InputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act: obtain the FastReader via the testable subclass
        TestableJsonReader jsonReader = new TestableJsonReader();
        JsonReader.FastReader fastReader = jsonReader.exposeGetReader(input);

        // Assert: the returned object is non‑null and of the expected type
        assertNotNull("FastReader should not be null", fastReader);
        assertTrue("Returned object should be an instance of JsonReader.FastReader",
                fastReader instanceof JsonReader.FastReader);

        // Read the entire content from the FastReader
        char[] buffer = new char[json.length()];
        int readCount = fastReader.read(buffer);
        assertEquals("Number of characters read should match JSON length", json.length(), readCount);
        String readBack = new String(buffer, 0, readCount);
        assertEquals("Content read from FastReader must equal original JSON", json, readBack);

        // Clean up
        fastReader.close();
    }
}
