package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The test uses reflection to invoke the protected method and then
 * verifies that the returned {@code FastReader} instance can read
 * characters from the supplied {@code InputStream}.
 */
public class JsonReader_getReader_1_STest {

    @Test
    public void testGetReader() throws Exception {
        /* -----------------------------------------------------------------
         * JsonReader does not have a public no‑arg constructor.  The simplest
         * public constructor that can be used for the test is the one that
         * accepts a {@link ReadOptions} instance.  We create a default
         * ReadOptions object and instantiate an anonymous subclass of
         * JsonReader so that the protected method can be accessed.
         * ----------------------------------------------------------------- */
        ReadOptions opts = new ReadOptions();               // default options
        JsonReader jsonReader = new JsonReader(opts) { };   // anonymous subclass

        // -----------------------------------------------------------------
        // Prepare a simple InputStream with known content.
        // -----------------------------------------------------------------
        String payload = "hello";
        InputStream input = new ByteArrayInputStream(payload.getBytes(StandardCharsets.UTF_8));

        // -----------------------------------------------------------------
        // Use reflection to access the protected getReader method.
        // -----------------------------------------------------------------
        Method getReaderMethod = JsonReader.class.getDeclaredMethod("getReader", InputStream.class);
        getReaderMethod.setAccessible(true);
        Object fastReader = getReaderMethod.invoke(jsonReader, input);

        // -----------------------------------------------------------------
        // Verify that a non‑null FastReader instance was returned.
        // -----------------------------------------------------------------
        assertNotNull("FastReader should not be null", fastReader);
        assertTrue("Returned object should be a FastReader",
                fastReader.getClass().getSimpleName().contains("FastReader"));

        // -----------------------------------------------------------------
        // Use reflection to call the read() method on the FastReader.
        // FastReader implements a read() method that returns an int (character)
        // or -1 at EOF.
        // -----------------------------------------------------------------
        Method readMethod = fastReader.getClass().getMethod("read");

        int ch1 = (int) readMethod.invoke(fastReader);
        assertEquals("First character should be 'h'", 'h', ch1);

        int ch2 = (int) readMethod.invoke(fastReader);
        assertEquals("Second character should be 'e'", 'e', ch2);

        int ch3 = (int) readMethod.invoke(fastReader);
        assertEquals('l', ch3);

        int ch4 = (int) readMethod.invoke(fastReader);
        assertEquals('l', ch4);

        int ch5 = (int) readMethod.invoke(fastReader);
        assertEquals('o', ch5);

        int eof = (int) readMethod.invoke(fastReader);
        assertEquals("EOF should be -1", -1, eof);
    }
}
