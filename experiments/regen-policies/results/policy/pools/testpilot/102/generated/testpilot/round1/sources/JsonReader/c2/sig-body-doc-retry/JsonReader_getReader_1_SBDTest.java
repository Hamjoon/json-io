package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The test uses reflection to invoke the protected method and then
 * inspects the returned {@code FastReader} (a package‑private inner class)
 * to ensure it wraps an {@code InputStreamReader} using UTF‑8 and the
 * expected buffer size.
 */
public class JsonReader_getReader_1_SBDTest {

    @Test
    public void testGetReader() throws Exception {
        /* -----------------------------------------------------------------
         *  JsonReader does not have a public no‑arg constructor.  The most
         *  convenient public constructor is {@code JsonReader(ReadOptions)}.
         *  We create an anonymous subclass using that constructor so that
         *  we can call the protected {@code getReader} method via reflection.
         * ----------------------------------------------------------------- */
        JsonReader jsonReader = new JsonReader(new ReadOptions()) {
            // no additional behaviour – we only need an instance
        };

        // Simple JSON payload – the content itself is irrelevant for this test.
        String json = "{\"key\":\"value\"}";
        InputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // -----------------------------------------------------------------
        //  Obtain the protected method and make it accessible.
        // -----------------------------------------------------------------
        Method getReaderMethod = JsonReader.class.getDeclaredMethod("getReader", InputStream.class);
        getReaderMethod.setAccessible(true);

        // -----------------------------------------------------------------
        //  Invoke the method.
        // -----------------------------------------------------------------
        Object fastReaderObj = getReaderMethod.invoke(jsonReader, input);
        assertNotNull("FastReader should not be null", fastReaderObj);

        // FastReader is a package‑private static inner class of JsonReader.
        // We cannot reference it directly, so we verify its name via reflection.
        String fastReaderClassName = fastReaderObj.getClass().getSimpleName();
        assertEquals("Returned object should be a FastReader", "FastReader", fastReaderClassName);

        // -----------------------------------------------------------------
        //  Inspect the internal InputStreamReader of FastReader.
        // -----------------------------------------------------------------
        Field innerReaderField = fastReaderObj.getClass().getDeclaredField("reader");
        innerReaderField.setAccessible(true);
        Object innerReader = innerReaderField.get(fastReaderObj);
        assertNotNull("Inner reader should not be null", innerReader);
        assertTrue("Inner reader should be an InputStreamReader",
                innerReader instanceof InputStreamReader);

        InputStreamReader isr = (InputStreamReader) innerReader;
        // InputStreamReader#getEncoding returns the charset name.
        assertEquals("UTF-8", isr.getEncoding());

        // -----------------------------------------------------------------
        //  Verify the buffer size used by FastReader (expected 65536 as per source comment).
        // -----------------------------------------------------------------
        Field bufferSizeField = fastReaderObj.getClass().getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        int bufferSize = (int) bufferSizeField.get(fastReaderObj);
        assertEquals("FastReader should use a buffer size of 65536", 65536, bufferSize);
    }
}
