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
        StringWriter sw = new StringWriter();
        JsonWriter.writeBasicString(sw, "hello");
        assertEquals("\"hello\"", sw.toString());

        // Empty string
        sw = new StringWriter();
        JsonWriter.writeBasicString(sw, "");
        assertEquals("\"\"", sw.toString());

        // Null string should throw NullPointerException (writer.write(null) does this)
        sw = new StringWriter();
        try {
            JsonWriter.writeBasicString(sw, null);
            fail("Expected NullPointerException when writing a null string");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
