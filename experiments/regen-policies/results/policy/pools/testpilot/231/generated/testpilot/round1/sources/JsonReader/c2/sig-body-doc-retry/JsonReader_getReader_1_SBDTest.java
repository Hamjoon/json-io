package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 */
public class JsonReader_getReader_1_SBDTest {

    /**
     * Subclass that exposes the protected {@code getReader} method for testing.
     */
    private static class TestableJsonReader extends JsonReader {
        TestableJsonReader() {
            // JsonReader does not have a no‑arg constructor; use a constructor that
            // accepts an InputStream and ReadOptions.  The InputStream is not used
            // by {@code getReader}, so we can safely pass {@code null}.
            super(null, new ReadOptions());
        }

        JsonReader.FastReader exposeGetReader(InputStream is) {
            return super.getReader(is);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // Prepare a simple JSON payload.
        String json = "{\"hello\":\"world\"}";
        InputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Obtain the FastReader via the exposed method.
        TestableJsonReader reader = new TestableJsonReader();
        JsonReader.FastReader fastReader = reader.exposeGetReader(input);
        assertNotNull("FastReader should not be null", fastReader);

        // Verify that the FastReader wraps an InputStreamReader using UTF‑8.
        // FastReader has a private field that holds the underlying Reader (named "reader").
        Field readerField = JsonReader.FastReader.class.getDeclaredField("reader");
        readerField.setAccessible(true);
        Object innerReader = readerField.get(fastReader);
        assertTrue("Inner reader should be an InputStreamReader", innerReader instanceof InputStreamReader);
        InputStreamReader isr = (InputStreamReader) innerReader;
        assertEquals("Reader charset must be UTF-8",
                StandardCharsets.UTF_8.name(),
                isr.getEncoding());

        // Additionally, read through the FastReader and ensure the content matches.
        // FastReader implements java.io.Reader, so we can read characters directly.
        char[] buffer = new char[json.length()];
        int read = fastReader.read(buffer);
        assertEquals("Number of characters read should match JSON length", json.length(), read);
        String readBack = new String(buffer);
        assertEquals("Content read through FastReader must equal original JSON", json, readBack);
    }
}
