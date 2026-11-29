package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.FastReader;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonReader_getReader_1_SBTest {

    /**
     * Subclass that makes the protected {@code getReader} method visible for testing.
     */
    private static class TestableJsonReader extends JsonReader {
        FastReader exposeGetReader(InputStream is) {
            return super.getReader(is);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // Prepare a UTF‑8 encoded string containing both ASCII and non‑ASCII characters.
        String original = "Hello, 世界!";

        // Convert the string to a byte array and wrap it in an InputStream.
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        InputStream input = new ByteArrayInputStream(bytes);

        // Obtain the FastReader via the protected method.
        TestableJsonReader jsonReader = new TestableJsonReader();
        FastReader fastReader = jsonReader.exposeGetReader(input);
        assertNotNull("FastReader should not be null", fastReader);

        // Read all characters from the FastReader.
        StringBuilder sb = new StringBuilder();
        char[] buffer = new char[1024];
        int read;
        while ((read = fastReader.read(buffer)) != -1) {
            sb.append(buffer, 0, read);
        }
        fastReader.close();

        // Verify that the content read matches the original string,
        // confirming that the InputStream was wrapped with UTF‑8 decoding.
        assertEquals("Content read from FastReader must match original UTF‑8 string",
                original, sb.toString());
    }
}
