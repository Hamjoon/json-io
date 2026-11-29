package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.InputStream;
import java.io.Reader;
import java.io.ByteArrayInputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The test accesses the method via reflection, verifies that the returned
 * {@code Reader} reads the exact bytes supplied by the {@code InputStream},
 * and checks that the concrete class is the expected inner {@code FastReader}
 * implementation.
 */
public class JsonReader_getReader_1_SDTest {

    @Test
    public void testGetReader() throws Exception {
        // Arrange – a simple JSON payload
        String json = "{\"key\":\"value\"}";
        InputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act – obtain the protected getReader method via reflection
        Method getReaderMethod = JsonReader.class.getDeclaredMethod("getReader", InputStream.class);
        getReaderMethod.setAccessible(true);

        // JsonReader has no no‑arg constructor; use the constructor that accepts ReadOptions.
        // Passing null is acceptable because the method under test does not depend on the options.
        JsonReader jsonReaderInstance = new JsonReader((ReadOptions) null);

        Reader reader = (Reader) getReaderMethod.invoke(jsonReaderInstance, input);

        // Assert – the returned Reader should be the FastReader inner class
        Class<?> fastReaderClass = Class.forName("com.cedarsoftware.io.JsonReader$FastReader");
        assertTrue("Returned reader should be an instance of FastReader", fastReaderClass.isInstance(reader));

        // Read all characters from the Reader
        char[] buffer = new char[json.length()];
        int read = reader.read(buffer);
        assertEquals("Reader should read the full JSON payload", json.length(), read);
        String readBack = new String(buffer, 0, read);
        assertEquals("Content read from FastReader must match original JSON", json, readBack);

        // Clean‑up
        reader.close();
        input.close();
    }
}
