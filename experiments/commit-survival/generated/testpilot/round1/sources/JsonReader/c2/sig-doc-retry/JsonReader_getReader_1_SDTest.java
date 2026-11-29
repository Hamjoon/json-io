package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Reader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The test uses reflection to invoke the method and verifies that the
 * returned {@code Reader} correctly reads the supplied JSON data and
 * that its concrete type is the expected {@code FastReader}.
 */
public class JsonReader_getReader_1_SDTest {

    @Test
    public void testGetReader() throws Exception {
        // JSON payload to be read
        String json = "{\"name\":\"John\",\"age\":30}";
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        InputStream input = new ByteArrayInputStream(bytes);

        // Create a JsonReader instance using a constructor that is actually available.
        // The ReadOptions instance can be the default one.
        JsonReader jsonReader = new JsonReader(new ReadOptions());

        // Use reflection to access the protected getReader method
        Method getReaderMethod = JsonReader.class.getDeclaredMethod("getReader", InputStream.class);
        getReaderMethod.setAccessible(true);
        Reader reader = (Reader) getReaderMethod.invoke(jsonReader, input);

        // Verify that the concrete class name contains "FastReader"
        String className = reader.getClass().getSimpleName();
        assertThat("Returned reader should be a FastReader implementation", className,
                Matchers.containsString("FastReader"));

        // Read all characters from the returned Reader
        char[] buffer = new char[json.length()];
        int read = reader.read(buffer);
        assertEquals("Reader should read the full JSON payload", json.length(), read);
        String readJson = new String(buffer, 0, read);
        assertEquals("Content read from FastReader must match original JSON", json, readJson);

        // Ensure EOF is reached
        assertEquals("Reader should be at EOF after full read", -1, reader.read());
        reader.close();
    }
}
