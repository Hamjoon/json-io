package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonWriter_write_10_SDTest {

    @Test
    public void testWrite() {
        // Arrange: create a JsonWriter instance
        JsonWriter writer = new JsonWriter();

        // Act: write a null value (the simplest case that has a deterministic JSON representation)
        writer.write(null);
        String json = writer.toString();

        // Assert: the JSON output for a null reference must be the literal "null"
        assertEquals("null", json);
    }
}
