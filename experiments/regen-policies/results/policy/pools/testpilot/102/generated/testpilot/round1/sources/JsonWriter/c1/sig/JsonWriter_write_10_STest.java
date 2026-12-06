package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonWriter_write_10_STest {

    @Test
    public void testWrite() {
        // Arrange: create a JsonWriter and a simple object to serialize
        JsonWriter writer = new JsonWriter();
        String input = "hello";

        // Act: write the object to the writer
        writer.write(input);
        String json = writer.toString();

        // Assert: the output should be a JSON string literal with quotes
        assertEquals("\"hello\"", json);
    }
}
