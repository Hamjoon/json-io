package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_write_10_STest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a JsonWriter that writes to an in‑memory stream
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        String input = "hello";

        // Act: write the object to the writer
        writer.write(input);
        writer.flush();                     // ensure all bytes are pushed to the stream
        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert: the output should be a JSON string literal with quotes
        assertEquals("\"hello\"", json);
    }
}
