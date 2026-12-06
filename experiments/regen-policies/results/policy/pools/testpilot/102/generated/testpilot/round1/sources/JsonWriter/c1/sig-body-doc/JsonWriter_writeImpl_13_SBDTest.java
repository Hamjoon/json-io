package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriterOptions;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeImpl_13_SBDTest {

    @Test
    public void testWriteImpl() throws Exception {
        // Arrange: a StringWriter to capture the JSON output
        StringWriter out = new StringWriter();

        // JsonWriter with default options
        JsonWriterOptions options = new JsonWriterOptions();
        JsonWriter writer = new JsonWriter(out, options);

        // Act: write a simple String value without type information
        writer.writeImpl("hello world", false);

        // Assert: the output should be a JSON string literal
        assertEquals("\"hello world\"", out.toString());
    }
}
