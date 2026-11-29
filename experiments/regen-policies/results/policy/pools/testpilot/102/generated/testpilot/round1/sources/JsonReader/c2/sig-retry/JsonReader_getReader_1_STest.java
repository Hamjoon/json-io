package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The method is exercised via a small public wrapper defined in a test‑only subclass.
 */
public class JsonReader_getReader_1_STest {

    /** Simple subclass that makes the protected method accessible for testing. */
    private static class TestableJsonReader extends JsonReader {
        /** Calls a JsonReader constructor that exists in the library. */
        TestableJsonReader() {
            // JsonReader does not have a no‑arg constructor.
            // Use the constructor that accepts an InputStream and a ReadOptions (which may be null).
            super(new ByteArrayInputStream(new byte[0]), null);
        }

        /** Exposes the protected {@code getReader} method as a {@link Reader}. */
        Reader exposeGetReader(InputStream is) {
            return super.getReader(is);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // Arrange – a known JSON string and an InputStream over its UTF‑8 bytes.
        String json = "{\"name\":\"John\",\"age\":30}";
        InputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act – obtain a Reader via the protected method.
        TestableJsonReader reader = new TestableJsonReader();
        Reader fastReader = reader.exposeGetReader(input);

        // Assert – the Reader is not null and reads the exact same characters.
        assertNotNull("Reader should not be null", fastReader);

        StringBuilder sb = new StringBuilder();
        int ch;
        while ((ch = fastReader.read()) != -1) {
            sb.append((char) ch);
        }
        assertEquals("The content read by the Reader must match the original JSON",
                     json, sb.toString());
    }
}
