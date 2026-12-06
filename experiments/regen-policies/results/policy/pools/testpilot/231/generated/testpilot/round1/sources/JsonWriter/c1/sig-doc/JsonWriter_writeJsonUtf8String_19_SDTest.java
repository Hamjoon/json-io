package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeJsonUtf8String_19_SDTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Input string contains characters that must be escaped in JSON:
        //   - double quote (")
        //   - backslash (\)
        //   - newline (\n)
        //   - carriage return (\r)
        //   - tab (\t)
        //   - a control character (U+0001)
        String input = "a\"b\\c\n\r\t\u0001";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);

        // Expected JSON string literal (including surrounding quotes)
        String expected = "\"a\\\"b\\\\c\\n\\r\\t\\u0001\"";

        assertEquals(expected, writer.toString());
    }
}
