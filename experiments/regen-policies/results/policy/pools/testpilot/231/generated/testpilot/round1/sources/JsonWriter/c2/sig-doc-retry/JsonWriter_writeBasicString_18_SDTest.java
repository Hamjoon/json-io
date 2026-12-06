package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_writeBasicString_18_SDTest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Normal, non‑null string – JsonWriter writes the value surrounded by quotes
        StringWriter sw1 = new StringWriter();
        JsonWriter.writeBasicString(sw1, "Hello, World!");
        assertEquals("\"Hello, World!\"", sw1.toString());

        // Empty string – should be written as two quotes with nothing between them
        StringWriter sw2 = new StringWriter();
        JsonWriter.writeBasicString(sw2, "");
        assertEquals("\"\"", sw2.toString());

        // Null string – the implementation writes the literal "null" (without quotes)
        StringWriter sw3 = new StringWriter();
        JsonWriter.writeBasicString(sw3, null);
        assertEquals("null", sw3.toString());
    }
}
