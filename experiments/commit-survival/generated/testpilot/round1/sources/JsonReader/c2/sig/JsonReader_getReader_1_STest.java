package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The method is exercised via a concrete subclass that exposes it as a public method.
 */
public class JsonReader_getReader_1_STest {

    /**
     * Simple concrete subclass that makes the protected {@code getReader} method visible.
     */
    private static class TestJsonReader extends JsonReader {
        JsonReader.FastReader exposeGetReader(InputStream is) {
            return super.getReader(is);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // Arrange – create a JsonReader subclass and an InputStream with known content.
        TestJsonReader jsonReader = new TestJsonReader();
        String payload = "hello";
        InputStream input = new ByteArrayInputStream(payload.getBytes("UTF-8"));

        // Act – obtain the FastReader via the protected method.
        JsonReader.FastReader fastReader = jsonReader.exposeGetReader(input);

        // Assert – the FastReader is non‑null.
        assertNotNull("FastReader should not be null", fastReader);

        // Read the characters back and verify they match the original payload.
        char[] buffer = new char[payload.length()];
        int charsRead = fastReader.read(buffer);
        assertEquals("Number of characters read should equal payload length", payload.length(), charsRead);
        assertEquals("Content read by FastReader should match original payload", payload, new String(buffer));

        // Subsequent reads should indicate end‑of‑stream.
        int eof = fastReader.read();
        assertEquals("Reading after EOF should return -1", -1, eof);

        // Clean up.
        fastReader.close();
    }
}
