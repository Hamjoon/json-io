package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeJsonUtf8String_19_SBDTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // 1. null input should produce the literal "null"
        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, null);
        assertEquals("null", writer.toString());

        // 2. String containing control characters, quotes, backslashes, slash, BMP and supplementary Unicode
        writer = new StringWriter();
        String mixed = "Hello\nWorld\"Test\\Slash/Ω𝄞";
        JsonWriter.writeJsonUtf8String(writer, mixed);
        // Expected JSON: "Hello\nWorld\"Test\\Slash/Ω𝄞"
        String expectedMixed = "\"Hello\\nWorld\\\"Test\\\\Slash/Ω𝄞\"";
        assertEquals(expectedMixed, writer.toString());

        // 3. String with all JSON‑escaped control characters, including DEL (0x7F)
        writer = new StringWriter();
        String controls = "\b\f\n\r\t\u007F";
        JsonWriter.writeJsonUtf8String(writer, controls);
        // Expected JSON: "\b\f\n\r\t\u007f"
        String expectedControls = "\"\\b\\f\\n\\r\\t\\u007f\"";
        assertEquals(expectedControls, writer.toString());
    }
}
