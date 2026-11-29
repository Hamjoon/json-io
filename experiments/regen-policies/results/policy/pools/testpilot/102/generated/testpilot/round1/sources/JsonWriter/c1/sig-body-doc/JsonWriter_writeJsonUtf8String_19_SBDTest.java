package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.IOException;
import static org.junit.Assert.*;

public class JsonWriter_writeJsonUtf8String_19_SBDTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // 1. null input
        StringWriter swNull = new StringWriter();
        JsonWriter.writeJsonUtf8String(swNull, null);
        assertEquals("null", swNull.toString());

        // 2. empty string
        StringWriter swEmpty = new StringWriter();
        JsonWriter.writeJsonUtf8String(swEmpty, "");
        assertEquals("\"\"", swEmpty.toString());

        // 3. control characters (backspace, formfeed, newline, carriage return, tab)
        String control = "\b\f\n\r\t";
        StringWriter swControl = new StringWriter();
        JsonWriter.writeJsonUtf8String(swControl, control);
        assertEquals("\"\\b\\f\\n\\r\\t\"", swControl.toString());

        // 4. DEL character (0x7F) should be escaped as \\u007f
        String del = "\u007F";
        StringWriter swDel = new StringWriter();
        JsonWriter.writeJsonUtf8String(swDel, del);
        assertEquals("\"\\u007f\"", swDel.toString());

        // 5. quote and backslash characters
        String quoteBackslash = "\"\\";
        StringWriter swQuoteBackslash = new StringWriter();
        JsonWriter.writeJsonUtf8String(swQuoteBackslash, quoteBackslash);
        assertEquals("\"\\\"\\\\\"", swQuoteBackslash.toString());

        // 6. forward slash (should not be escaped)
        String slash = "/";
        StringWriter swSlash = new StringWriter();
        JsonWriter.writeJsonUtf8String(swSlash, slash);
        assertEquals("\"/\"", swSlash.toString());

        // 7. non‑ASCII BMP character (e.g., é)
        String nonAscii = "é";
        StringWriter swNonAscii = new StringWriter();
        JsonWriter.writeJsonUtf8String(swNonAscii, nonAscii);
        assertEquals("\"é\"", swNonAscii.toString());

        // 8. supplementary character (emoji 😀, code point U+1F600)
        String supplementary = "😀";
        StringWriter swSupplementary = new StringWriter();
        JsonWriter.writeJsonUtf8String(swSupplementary, supplementary);
        assertEquals("\"😀\"", swSupplementary.toString());

        // 9. Mixed complex string
        String mixed = "Line1\nLine2\t\"Quote\"\\Backslash/Slash\u007Fé😀";
        StringWriter swMixed = new StringWriter();
        JsonWriter.writeJsonUtf8String(swMixed, mixed);
        String expectedMixed = "\"Line1\\nLine2\\t\\\"Quote\\\"\\\\Backslash/Slash\\u007fé😀\"";
        assertEquals(expectedMixed, swMixed.toString());
    }
}
