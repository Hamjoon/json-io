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

        // Null string should result in a NullPointerException (as the implementation
        // directly calls writer.write(s) without a null‑check)
        writer = new StringWriter();
        try {
            JsonWriter.writeBasicString(writer, null);
            fail("Expected NullPointerException when writing a null string");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
