package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The test uses reflection to invoke the protected method and then
 * inspects the returned {@code FastReader} to ensure it wraps an
 * {@code InputStreamReader} using UTF‑8 and the expected buffer size.
 */
public class JsonReader_getReader_1_SBDTest {

    @Test
    public void testGetReader() throws Exception {
        // Create a concrete JsonReader instance (anonymous subclass) so we can instantiate it.
        JsonReader jsonReader = new JsonReader() {
            // expose nothing – we will call the protected method via reflection
        };

        // Prepare a simple JSON payload.
        String json = "{\"key\":\"value\"}";
        InputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Use reflection to make the protected getReader method accessible.
        Method getReaderMethod = JsonReader.class.getDeclaredMethod("getReader", InputStream.class);
        getReaderMethod.setAccessible(true);

        // Invoke the method.
        Object fastReaderObj = getReaderMethod.invoke(jsonReader, input);
        assertNotNull("FastReader should not be null", fastReaderObj);
        assertTrue("Returned object should be a FastReader",
                fastReaderObj instanceof com.cedarsoftware.io.FastReader);

        // Inspect the internal InputStreamReader of FastReader.
        Field innerReaderField = fastReaderObj.getClass().getDeclaredField("reader");
        innerReaderField.setAccessible(true);
        Object innerReader = innerReaderField.get(fastReaderObj);
        assertNotNull("Inner reader should not be null", innerReader);
        assertTrue("Inner reader should be an InputStreamReader",
                innerReader instanceof InputStreamReader);

        InputStreamReader isr = (InputStreamReader) innerReader;
        // InputStreamReader#getEncoding returns the charset name.
        assertEquals("UTF-8", isr.getEncoding());

        // Verify the buffer size used by FastReader (expected 65536 as per source comment).
        Field bufferSizeField = fastReaderObj.getClass().getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        int bufferSize = (int) bufferSizeField.get(fastReaderObj);
        assertEquals("FastReader should use a buffer size of 65536", 65536, bufferSize);
    }
}
