package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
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
         * Creates a {@code JsonReader} instance using a no‑argument constructor
         * (via {@link JsonReader#JsonReader(ReadOptions)}).  The actual input
         * stream is supplied later to {@code exposeGetReader}.
         */
        TestableJsonReader() {
            super(new ReadOptions());
        }

        /**
         * Exposes the protected {@code getReader} method.
         *
         * @param in the input stream containing JSON
         * @return the {@code Reader} instance used internally by {@code JsonReader}
         */
        public Reader exposeGetReader(InputStream in) {
            // The protected method returns a FastReader, which is a subclass of Reader.
            return super.getReader(in);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // Arrange: a simple JSON payload
        String json = "{\"name\":\"Cedar\",\"value\":42}";
        InputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act: obtain the Reader via the testable subclass
        TestableJsonReader jsonReader = new TestableJsonReader();
        Reader reader = jsonReader.exposeGetReader(input);

        // Assert: the returned object is non‑null and of the expected type
        assertNotNull("Reader should not be null", reader);
        assertTrue("Returned object should be an instance of java.io.Reader",
                reader instanceof Reader);

        // Read the entire content from the Reader
        char[] buffer = new char[json.length()];
        int readCount = reader.read(buffer);
        assertEquals("Number of characters read should match JSON length", json.length(), readCount);
        String readBack = new String(buffer, 0, readCount);
        assertEquals("Content read from Reader must equal original JSON", json, readBack);

        // Clean up
        reader.close();
    }
}
