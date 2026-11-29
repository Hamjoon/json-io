package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

public class JsonWriter_writeBasicString_18_SBDTest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Simple case
        StringWriter sw1 = new StringWriter();
        JsonWriter.writeBasicString(sw1, "hello");
        assertEquals("\"hello\"", sw1.toString());

        // Empty string
        StringWriter sw2 = new StringWriter();
        JsonWriter.writeBasicString(sw2, "");
        assertEquals("\"\"", sw2.toString());

        // String containing characters that would normally need escaping
        String special = "line1\nline2\t\"quote\"\\backslash";
        StringWriter sw3 = new StringWriter();
        JsonWriter.writeBasicString(sw3, special);
        // The method does NOT escape, so the raw characters should appear between quotes
        assertEquals('"' + special + '"', sw3.toString());
    }
}
