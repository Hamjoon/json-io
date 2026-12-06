package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeBasicString_18_STest {

    @Test
    public void testWriteBasicString() throws IOException {
        // 1. Normal string with characters that need escaping – JsonWriter.writeBasicString
        //    does NOT escape characters, it only surrounds the value with quotes.
        StringWriter writer1 = new StringWriter();
        String input1 = "Hello \"World\"\nNewLine\tTab\\Backslash";
        JsonWriter.writeBasicString(writer1, input1);
        String expected1 = "\"Hello \\\"World\\\"\nNewLine\tTab\\Backslash\"";
        assertEquals("Escaped JSON string does not match expected output", expected1, writer1.toString());

        // 2. Empty string should produce two quotes
        StringWriter writer2 = new StringWriter();
        JsonWriter.writeBasicString(writer2, "");
        String expected2 = "\"\"";
        assertEquals("Empty string should be written as \"\"", expected2, writer2.toString());

        // 3. Null input should be written as the literal null (no surrounding quotes)
        StringWriter writer3 = new StringWriter();
        JsonWriter.writeBasicString(writer3, null);
        String expected3 = "null";
        assertEquals("Null input should be written as the literal null", expected3, writer3.toString());
    }
}
