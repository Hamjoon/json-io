package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import static org.junit.Assert.*;

public class JsonWriter_writeBasicString_18_SBDTest {

    @Test
    public void testWriteBasicString() throws Exception {
        // Normal string
        StringWriter sw1 = new StringWriter();
        JsonWriter.writeBasicString(sw1, "hello");
        assertEquals("\"hello\"", sw1.toString());

        // Empty string
        StringWriter sw2 = new StringWriter();
        JsonWriter.writeBasicString(sw2, "");
        assertEquals("\"\"", sw2.toString());

        // String containing characters that would normally need escaping
        // (the method under test does NOT escape them)
        String special = "Line1\nLine2\t\"quote\"";
        StringWriter sw3 = new StringWriter();
        JsonWriter.writeBasicString(sw3, special);
        assertEquals('"' + special + '"', sw3.toString());
    }
}
