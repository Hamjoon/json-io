package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.io.Writer;

/**
 * Tests for {@link JsonWriter#writeBasicString(Writer, String)}.
 */
public class JsonWriter_writeBasicString_18_SDTest {

    @Test
    public void testWriteBasicString() throws Exception {
        // Simple case – no special characters
        String simple = "simpleLabel";
        Writer w1 = new StringWriter();
        JsonWriter.writeBasicString(w1, simple);
        assertEquals("The writer should contain the exact string supplied", simple, w1.toString());

        // String containing characters that would normally be escaped in JSON
        String special = "line1\nline2\t\"quote\"\\backslash";
        Writer w2 = new StringWriter();
        JsonWriter.writeBasicString(w2, special);
        assertEquals("writeBasicString must write characters verbatim, without escaping", special, w2.toString());

        // Empty string
        String empty = "";
        Writer w3 = new StringWriter();
        JsonWriter.writeBasicString(w3, empty);
        assertEquals("An empty string should result in no output", empty, w3.toString());

        // Null handling – the method is expected to throw a NullPointerException
        // (the actual JsonWriter implementation throws NPE when writer is null)
        try {
            JsonWriter.writeBasicString(null, "test");
            fail("Expected NullPointerException when writer is null");
        } catch (NullPointerException ignored) {
            // expected
        }
    }
}
