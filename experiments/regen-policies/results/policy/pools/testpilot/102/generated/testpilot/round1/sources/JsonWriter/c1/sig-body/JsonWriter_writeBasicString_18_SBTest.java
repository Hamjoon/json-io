package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeBasicString_18_SBTest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Simple non‑empty string
        StringWriter writer = new StringWriter();
        JsonWriter.writeBasicString(writer, "hello");
        assertEquals("\"hello\"", writer.toString());

        // Empty string
        writer.getBuffer().setLength(0);
        JsonWriter.writeBasicString(writer, "");
        assertEquals("\"\"", writer.toString());

        // String containing double‑quote characters (no escaping is performed by the method)
        writer.getBuffer().setLength(0);
        JsonWriter.writeBasicString(writer, "He said \"hi\"");
        assertEquals("\"He said \"hi\"\"", writer.toString());
    }
}
