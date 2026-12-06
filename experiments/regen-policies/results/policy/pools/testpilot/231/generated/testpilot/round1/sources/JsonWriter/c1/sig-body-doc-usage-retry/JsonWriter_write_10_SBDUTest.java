package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_write_10_SBDUTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: a simple String value to be serialized
        String input = "hello world";

        // Act: use JsonWriter to write the value to a byte array output stream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(input);
        writer.flush(); // ensure all data is written
        String json = baos.toString(StandardCharsets.UTF_8.name());

        // Assert: the JSON output should be the quoted string
        assertEquals("\"hello world\"", json);
    }
}
