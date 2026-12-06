package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonWriter_write_10_SBTest {

    @Test
    public void testWrite() {
        // Arrange: create a JsonWriter that writes to an internal StringWriter
        JsonWriter writer = new JsonWriter();

        // Act: write a simple String value
        writer.write("hello world");

        // Retrieve the generated JSON
        String json = writer.toString();

        // Assert: the output must be a JSON string literal (including the surrounding quotes)
        assertEquals("\"hello world\"", json);
    }
}
