package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link JsonWriter#writeBasicString(java.io.Writer, String)}.
 */
public class JsonWriter_writeBasicString_18_SBDTest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Normal string
        StringWriter writer = new StringWriter();
        JsonWriter.writeBasicString(writer, "hello world");
        assertEquals("\"hello world\"", writer.toString());

        // Empty string
        writer = new StringWriter();
        JsonWriter.writeBasicString(writer, "");
        assertEquals("\"\"", writer.toString());

        // Null string – the current implementation writes the JSON literal null
        writer = new StringWriter();
        JsonWriter.writeBasicString(writer, null);
        assertEquals("null", writer.toString());
    }
}
