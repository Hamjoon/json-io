package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link JsonWriter#writeBasicString(java.io.Writer, String)}.
 */
public class JsonWriter_writeBasicString_18_SDTest {

    @Test
    public void testWriteBasicString() throws Exception {
        // Normal alphanumeric string
        StringWriter writer1 = new StringWriter();
        String input1 = "SimpleString123";
        JsonWriter.writeBasicString(writer1, input1);
        assertEquals("The writer should contain the exact input string", input1, writer1.toString());

        // Empty string
        StringWriter writer2 = new StringWriter();
        String input2 = "";
        JsonWriter.writeBasicString(writer2, input2);
        assertEquals("Empty input should result in empty output", input2, writer2.toString());

        // String containing characters that would normally be escaped in JSON
        // writeBasicString is expected to write them verbatim.
        StringWriter writer3 = new StringWriter();
        String input3 = "Quote:\" Backslash:\\ NewLine:\n Tab:\t";
        JsonWriter.writeBasicString(writer3, input3);
        assertEquals("Special characters should be written verbatim", input3, writer3.toString());
    }
}
