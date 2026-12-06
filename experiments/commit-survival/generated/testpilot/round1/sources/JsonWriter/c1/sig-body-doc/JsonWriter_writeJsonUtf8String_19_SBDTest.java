package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeJsonUtf8String_19_SBDTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Input contains all special JSON characters plus control and non‑ASCII characters
        String input = "\b\f\t\n\r\"\\\u0001é\u20AC";

        // Expected JSON string:
        //   - surrounding double quotes
        //   - \b, \f, \t, \n, \r escaped as \b \f \t \n \r
        //   - double quote escaped as \"
        //   - backslash escaped as \\
        //   - control char 0x01 escaped as \u0001
        //   - characters > 0x7F written directly (UTF‑8)
        String expected = "\"\\b\\f\\t\\n\\r\\\"\\\\\\u0001é€\"";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);

        assertEquals(expected, writer.toString());
    }
}
