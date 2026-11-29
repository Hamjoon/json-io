package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The test uses reflection to invoke the method and then reads the
 * returned {@code FastReader} to verify that it correctly streams the
 * supplied JSON data.
 */
public class JsonReader_getReader_1_STest {

    @Test
    public void testGetReader() throws Exception {
        // Arrange – a simple JSON payload
        String json = "{\"a\":1,\"b\":\"text\"}";
        InputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act – create a JsonReader using a constructor that is publicly available
        // (the constructor that accepts only ReadOptions).  This gives us a usable
        // instance without needing to supply an InputStream up‑front.
        ReadOptions options = new ReadOptions();
        JsonReader jsonReader = new JsonReader(options);

        // Use reflection to call the protected getReader method
        Method getReaderMethod = JsonReader.class.getDeclaredMethod("getReader", InputStream.class);
        getReaderMethod.setAccessible(true);
        Object fastReader = getReaderMethod.invoke(jsonReader, input);

        // Assert – the returned object should not be null and must be an instance of the expected inner class
        assertNotNull("FastReader instance should not be null", fastReader);
        assertTrue("Returned object should be a FastReader",
                fastReader.getClass().getSimpleName().contains("FastReader"));

        // Use reflection to read all characters from the FastReader
        Method readMethod = fastReader.getClass().getMethod("read");
        StringBuilder sb = new StringBuilder();
        int ch;
        while ((ch = (int) readMethod.invoke(fastReader)) != -1) {
            sb.append((char) ch);
        }

        // Verify that the content read from the FastReader matches the original JSON string
        assertEquals("Content read from FastReader must match the original JSON", json, sb.toString());
    }
}
