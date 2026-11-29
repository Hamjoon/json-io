package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link JsonWriter#writeJsonUtf8String(java.io.Writer, String)}.
 */
public class JsonWriter_writeJsonUtf8String_19_STest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Arrange: a string containing characters that must be escaped in JSON
        String input = "abc\"def\\ghi\n";

        // Act: write the JSON string representation to a StringWriter
        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);

        // Assert: the output must be a valid JSON string literal with proper escaping
        String expected = "\"abc\\\"def\\\\ghi\\n\"";
        assertEquals("The JSON string output is not correctly escaped", expected, writer.toString());
    }
}
