package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_writeImpl_13_SBDTest {

    @Test
    public void testWriteImpl_nullObjectWritesNullString() throws IOException {
        // Arrange: a ByteArrayOutputStream to capture the JSON output
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        // Act: invoke the method under test with a null object.
        // The showType flag is irrelevant for null handling, but we set it to true
        // to ensure the method does not attempt to write a type tag.
        writer.writeImpl(null, true);
        writer.flush(); // ensure all data is written to the stream

        // Assert: the writer should have written the literal "null"
        String json = out.toString(StandardCharsets.UTF_8.name());
        assertEquals("null", json);
    }
}
