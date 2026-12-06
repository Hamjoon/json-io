package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_writeBasicString_18_SDTest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Simple string – should be written unchanged
        String simple = "hello world";
        StringWriter sw1 = new StringWriter();
        JsonWriter.writeBasicString(sw1, simple);
        assertEquals("Simple string should be written unchanged", simple, sw1.toString());

        // String containing characters that normally need escaping in JSON.
        // writeBasicString is documented to write the string without any special handling,
        // so the output must be exactly the same as the input.
        String complex = "line1\nline2\t\"quoted\"\r\b\f\\/";
        StringWriter sw2 = new StringWriter();
        JsonWriter.writeBasicString(sw2, complex);
        assertEquals("String with control characters should be written verbatim", complex, sw2.toString());

        // Null handling – the method is expected to write the literal "null"
        // (this matches the behaviour of the surrounding JsonWriter utilities).
        StringWriter sw3 = new StringWriter();
        JsonWriter.writeBasicString(sw3, null);
        assertEquals("null", sw3.toString());
    }
}
