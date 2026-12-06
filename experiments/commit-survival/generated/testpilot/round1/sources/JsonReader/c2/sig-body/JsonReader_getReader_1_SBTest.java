package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The method is exercised via a public wrapper in a test‑specific subclass.
 */
public class JsonReader_getReader_1_SBTest {

    /**
     * Simple subclass that exposes the protected {@code getReader} method.
     */
    private static class TestableJsonReader extends JsonReader {
        public FastReader getReaderPublic(InputStream in) {
            return super.getReader(in);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // Arrange – a string containing ASCII and a multibyte UTF‑8 character.
        String original = "Hello, café!";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        InputStream input = new ByteArrayInputStream(bytes);

        // Act – obtain a FastReader via the protected method.
        TestableJsonReader reader = new TestableJsonReader();
        FastReader fastReader = reader.getReaderPublic(input);

        // Assert – read all characters from the FastReader and compare.
        StringBuilder sb = new StringBuilder();
        int ch;
        while ((ch = fastReader.read()) != -1) {
            sb.append((char) ch);
        }
        assertEquals("The FastReader should return the exact original string", original, sb.toString());

        // Additional sanity check – the FastReader should be using UTF‑8.
        // The multibyte character 'é' (U+00E9) is two bytes in UTF‑8; if the reader
        // were using a different charset the resulting string would differ.
        assertTrue("The read string must contain the multibyte character 'é'",
                sb.toString().contains("é"));
    }
}
