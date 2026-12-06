package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeBasicString_18_SBTest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Test a normal string
        StringWriter writer1 = new StringWriter();
        JsonWriter.writeBasicString(writer1, "hello");
        assertEquals("\"hello\"", writer1.toString());

        // Test an empty string
        StringWriter writer2 = new StringWriter();
        JsonWriter.writeBasicString(writer2, "");
        assertEquals("\"\"", writer2.toString());

        // Test a string containing special characters (they are not escaped by this method)
        String special = "line1\nline2\t\"quote\"";
        StringWriter writer3 = new StringWriter();
        JsonWriter.writeBasicString(writer3, special);
        assertEquals('"' + special + '"', writer3.toString());
    }
}
