package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The test uses reflection to invoke the protected method and then
 * verifies that the returned {@code FastReader} instance can read
 * characters from the supplied {@code InputStream}.
 */
public class JsonReader_getReader_1_STest {

    @Test
    public void testGetReader() throws Exception {
        // Create a concrete instance of JsonReader (anonymous subclass)
        JsonReader jsonReader = new JsonReader() {};

        // Prepare a simple InputStream with known content
        String payload = "hello";
        InputStream input = new ByteArrayInputStream(payload.getBytes("UTF-8"));

        // Use reflection to access the protected getReader method
        Method getReaderMethod = JsonReader.class.getDeclaredMethod("getReader", InputStream.class);
        getReaderMethod.setAccessible(true);
        Object fastReader = getReaderMethod.invoke(jsonReader, input);

        // Verify that a non‑null FastReader instance was returned
        assertNotNull("FastReader should not be null", fastReader);
        // The class name should contain 'FastReader' (inner class of JsonReader)
        assertTrue("Returned object should be a FastReader",
                fastReader.getClass().getSimpleName().contains("FastReader"));

        // Use reflection to call the read() method on the FastReader.
        // FastReader implements a read() method that returns an int (character) or -1 at EOF.
        Method readMethod = fastReader.getClass().getMethod("read");
        // Read first character and verify it matches the payload
        int ch1 = (int) readMethod.invoke(fastReader);
        assertEquals("First character should be 'h'", 'h', ch1);
        // Read second character
        int ch2 = (int) readMethod.invoke(fastReader);
        assertEquals("Second character should be 'e'", 'e', ch2);
        // Continue reading to ensure the rest of the string is read correctly
        int ch3 = (int) readMethod.invoke(fastReader);
        assertEquals('l', ch3);
        int ch4 = (int) readMethod.invoke(fastReader);
        assertEquals('l', ch4);
        int ch5 = (int) readMethod.invoke(fastReader);
        assertEquals('o', ch5);
        // End of stream should return -1
        int eof = (int) readMethod.invoke(fastReader);
        assertEquals("EOF should be -1", -1, eof);
    }
}
