package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeBasicString_18_SBTest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Normal string
        StringWriter sw1 = new StringWriter();
        JsonWriter.writeBasicString(sw1, "hello");
        assertEquals("\"hello\"", sw1.toString());

        // Empty string
        StringWriter sw2 = new StringWriter();
        JsonWriter.writeBasicString(sw2, "");
        assertEquals("\"\"", sw2.toString());

        // String containing quotes and backslashes (they are not escaped by writeBasicString)
        StringWriter sw3 = new StringWriter();
        JsonWriter.writeBasicString(sw3, "\"\\");
        // Expected output: opening quote, a double‑quote character, a backslash, closing quote
        assertEquals("\"\"\\\\\"", sw3.toString());

        // Null string should throw NullPointerException
        StringWriter sw4 = new StringWriter();
        try {
            JsonWriter.writeBasicString(sw4, null);
            fail("Expected NullPointerException when writing a null string");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
