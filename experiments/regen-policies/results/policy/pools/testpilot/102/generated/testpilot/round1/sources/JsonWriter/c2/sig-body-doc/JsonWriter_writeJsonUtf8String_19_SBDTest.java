package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeJsonUtf8String_19_SBDTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Test handling of a null string
        StringWriter nullWriter = new StringWriter();
        JsonWriter.writeJsonUtf8String(nullWriter, null);
        assertEquals("null", nullWriter.toString());

        // Build a complex string containing control characters, quotes, backslashes,
        // a forward slash, a non‑ASCII character, and a supplementary Unicode character.
        String complex = "A\bB\fC\nD\rE\t" + (char)0x7F + "F\"G\\H/Ié😀";

        // Expected JSON representation according to JsonWriter.writeJsonUtf8String logic
        String expected = "\"A\\bB\\fC\\nD\\rE\\t\\u007fF\\\"G\\\\H/Ié😀\"";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, complex);
        assertEquals(expected, writer.toString());
    }
}
