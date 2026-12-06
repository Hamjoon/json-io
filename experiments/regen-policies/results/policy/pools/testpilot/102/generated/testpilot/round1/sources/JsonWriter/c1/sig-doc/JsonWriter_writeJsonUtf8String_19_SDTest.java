package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeJsonUtf8String_19_SDTest {

    @Test
    public void testWriteJsonUtf8String() throws Exception {
        // Input string containing characters that must be escaped in JSON
        String input = "Quote:\" Backslash:\\ NewLine:\n Tab:\t Backspace:\b FormFeed:\f CarriageReturn:\r";

        // Expected JSON string (including surrounding double quotes)
        String expected = "\"Quote:\\\" Backslash:\\\\ NewLine:\\n Tab:\\t Backspace:\\b FormFeed:\\f CarriageReturn:\\r\"";

        Writer writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        writer.flush();

        assertEquals("The JSON string written by JsonWriter.writeJsonUtf8String is not correctly escaped",
                expected, writer.toString());
    }
}
