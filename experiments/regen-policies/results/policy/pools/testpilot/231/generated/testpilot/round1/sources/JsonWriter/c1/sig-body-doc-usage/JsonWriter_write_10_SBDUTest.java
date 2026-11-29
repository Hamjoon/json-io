package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonWriter_write_10_SBDUTest {

    @Test
    public void testWrite() {
        // Arrange: a simple String value to be serialized
        String input = "hello world";

        // Act: use JsonWriter to write the value
        JsonWriter writer = new JsonWriter();
        writer.write(input);
        String json = writer.toString();

        // Assert: the JSON output should be the quoted string
        assertEquals("\"hello world\"", json);
    }
}
