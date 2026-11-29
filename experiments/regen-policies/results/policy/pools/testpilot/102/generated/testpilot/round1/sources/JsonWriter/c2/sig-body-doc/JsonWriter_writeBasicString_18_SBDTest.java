package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeBasicString_18_SBDTest {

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

        // String with characters that would normally need escaping (method does NOT escape)
        String special = "line1\nline2\t\"quote\"";
        StringWriter sw3 = new StringWriter();
        JsonWriter.writeBasicString(sw3, special);
        assertEquals('"' + special + '"', sw3.toString());

        // Null argument should result in a NullPointerException (writer.write(null) throws NPE)
        StringWriter sw4 = new StringWriter();
        try {
            JsonWriter.writeBasicString(sw4, null);
            fail("Expected NullPointerException when writing a null string");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
