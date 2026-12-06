package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;
import org.mockito.Mockito;

public class JsonWriter_writeBasicString_18_SBDTest {

    @Test
    public void testWriteBasicString() throws IOException {
        // 1. Normal string
        StringWriter sw1 = new StringWriter();
        JsonWriter.writeBasicString(sw1, "hello");
        assertEquals("\"hello\"", sw1.toString());

        // 2. Empty string
        StringWriter sw2 = new StringWriter();
        JsonWriter.writeBasicString(sw2, "");
        assertEquals("\"\"", sw2.toString());

        // 3. String containing characters that are *not* escaped by this method
        String special = "line1\nline2\t\"quote\"";
        StringWriter sw3 = new StringWriter();
        JsonWriter.writeBasicString(sw3, special);
        // The method simply wraps the raw string in quotes
        assertEquals('\"' + special + '\"', sw3.toString());

        // 4. Verify the low‑level Writer interactions using a mock
        Writer mockWriter = Mockito.mock(Writer.class);
        JsonWriter.writeBasicString(mockWriter, "test");
        // The method should write a quote, then the string, then another quote
        Mockito.verify(mockWriter).write('\"');
        Mockito.verify(mockWriter).write("test");
        // The quote character should be written exactly twice
        Mockito.verify(mockWriter, Mockito.times(2)).write('\"');
    }
}
