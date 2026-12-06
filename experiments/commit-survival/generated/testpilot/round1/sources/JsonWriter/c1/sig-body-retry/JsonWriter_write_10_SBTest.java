package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link JsonWriter#write(Object)} instance method.
 */
public class JsonWriter_write_10_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: a simple Integer value and a ByteArrayOutputStream to capture the JSON output.
        Integer value = 123;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        // Act: write the value using the instance method.
        writer.write(value);
        writer.flush();   // ensure all data is written to the underlying stream

        // Assert: the output should be the JSON representation of the integer (no surrounding quotes).
        assertEquals("123", out.toString(StandardCharsets.UTF_8.name()));
    }
}
