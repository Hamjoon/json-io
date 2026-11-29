package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_writeBasicString_18_SDTest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Simple string – JsonWriter writes it as a JSON string (quoted)
        String simple = "hello world";
        StringWriter sw1 = new StringWriter();
        JsonWriter.writeBasicString(sw1, simple);
        assertEquals("Simple string should be written as a quoted JSON string",
                "\"hello world\"", sw1.toString());

        // String containing characters that need escaping in JSON.
        // JsonWriter escapes them according to JSON rules.
        String complex = "line1\nline2\t\"quoted\"\r\b\f\\/";
        StringWriter sw2 = new StringWriter();
        JsonWriter.writeBasicString(sw2, complex);
        // Expected JSON representation:
        // "line1\nline2\t\"quoted\"\r\b\f\\/"
        String expectedComplex = "\"line1\\nline2\\t\\\"quoted\\\"\\r\\b\\f\\\\/\"";
        assertEquals("String with control characters should be correctly escaped and quoted",
                expectedComplex, sw2.toString());

        // Null handling – the method writes the literal "null" (without quotes)
        StringWriter sw3 = new StringWriter();
        JsonWriter.writeBasicString(sw3, null);
        assertEquals("null", sw3.toString());
    }
}
