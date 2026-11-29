package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_write_10_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a JsonWriter that writes to an internal ByteArrayOutputStream
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        // Act: write a simple String value
        writer.write("hello world");
        writer.flush(); // ensure all data is pushed to the stream

        // Retrieve the generated JSON
        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert: the output must be a JSON string literal (including the surrounding quotes)
        assertEquals("\"hello world\"", json);
    }
}
