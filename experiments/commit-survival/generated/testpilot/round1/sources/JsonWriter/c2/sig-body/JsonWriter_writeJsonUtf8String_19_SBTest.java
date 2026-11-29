package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeJsonUtf8String_19_SBTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Input string containing characters that must be escaped in JSON
        String input = "He said, \"Hello\\World\"\nNew line\tTab\bBackspace\rCarriage\fFormfeed";

        // Expected JSON string (including surrounding double quotes)
        String expected = "\"He said, \\\"Hello\\\\World\\\"\\nNew line\\tTab\\bBackspace\\rCarriage\\fFormfeed\"";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        String actual = writer.toString();

        assertEquals("The JSON string output should match the expected escaped representation",
                     expected, actual);
    }
}
