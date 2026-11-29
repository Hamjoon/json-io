package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_writeJsonUtf8String_19_STest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Arrange: a string containing characters that must be escaped in JSON
        String input = "a\"b\\c\n\r\t\u2028\u2029\u263A"; // includes quote, backslash, newline, carriage‑return, tab, line‑separator, paragraph‑separator, smiley

        // Expected JSON string literal (quotes added, special chars escaped)
        // According to JsonWriter implementation, characters above 0x7F are written directly,
        // while control characters are escaped using the standard JSON escape sequences.
        String expected = "\"a\\\"b\\\\c\\n\\r\\t\\u2028\\u2029\\u263A\"";

        StringWriter writer = new StringWriter();

        // Act: write the JSON string literal to the writer
        JsonWriter.writeJsonUtf8String(writer, input);

        // Assert: the writer's content matches the expected JSON string literal
        assertEquals("The JSON string literal was not written correctly.", expected, writer.toString());
    }
}
