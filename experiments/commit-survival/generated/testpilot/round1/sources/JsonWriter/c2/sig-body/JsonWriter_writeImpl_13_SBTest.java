package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeImpl_13_SBTest {

    @Test
    public void testWriteImpl() throws IOException {
        // Prepare a StringWriter to capture JsonWriter output
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);

        // 1. Verify that a null value is written as the JSON literal "null"
        writer.writeImpl(null, false);
        assertEquals("null", sw.toString());

        // Reset the StringWriter for the next case
        sw.getBuffer().setLength(0);

        // 2. Verify that a simple String is written as a quoted JSON string
        writer.writeImpl("hello world", false);
        assertEquals("\"hello world\"", sw.toString());

        // Reset again and test a prohibited type (ProcessBuilder) which must also be written as "null"
        sw.getBuffer().setLength(0);
        writer.writeImpl(new ProcessBuilder(), false);
        assertEquals("null", sw.toString());
    }
}
