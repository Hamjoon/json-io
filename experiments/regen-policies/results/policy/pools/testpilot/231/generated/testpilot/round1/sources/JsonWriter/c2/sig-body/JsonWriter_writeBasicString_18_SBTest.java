package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeBasicString_18_SBTest {

    @Test
    public void testWriteBasicString() {
        // Test a normal string
        StringWriter writer1 = new StringWriter();
        try {
            JsonWriter.writeBasicString(writer1, "hello");
        } catch (IOException e) {
            fail("IOException should not be thrown for normal string");
        }
        assertEquals("\"hello\"", writer1.toString());

        // Test an empty string
        StringWriter writer2 = new StringWriter();
        try {
            JsonWriter.writeBasicString(writer2, "");
        } catch (IOException e) {
            fail("IOException should not be thrown for empty string");
        }
        assertEquals("\"\"", writer2.toString());

        // Test a string containing quotes and backslashes (no escaping is performed by writeBasicString)
        StringWriter writer3 = new StringWriter();
        String special = "He said, \"Hi!\" \\ test";
        try {
            JsonWriter.writeBasicString(writer3, special);
        } catch (IOException e) {
            fail("IOException should not be thrown for special characters");
        }
        assertEquals('"' + special + '"', writer3.toString());
    }
}
