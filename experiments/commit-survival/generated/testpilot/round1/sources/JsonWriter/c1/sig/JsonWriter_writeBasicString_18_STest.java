package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeBasicString_18_STest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Test a variety of characters that require escaping in JSON strings
        String[] inputs = new String[] {
                "",                                 // empty string
                "simple",                           // no escaping needed
                "quote\"test",                      // double quote
                "backslash\\test",                  // backslash
                "newline\ncarriage\rreturn",        // control characters \n and \r
                "tab\tcharacter",                   // tab
                "formfeed\ftest",                   // form feed
                "backspace\btest",                  // backspace
                "unicode\u0001test",                // control char < 0x20 (U+0001)
                "unicode\u001Ftest",                // control char < 0x20 (U+001F)
                "mix \"\\\n\r\t\b\f\u0002 end"      // mixed all
        };

        String[] expected = new String[] {
                "\"\"",
                "\"simple\"",
                "\"quote\\\"test\"",
                "\"backslash\\\\test\"",
                "\"newline\\ncarriage\\rreturn\"",
                "\"tab\\tcharacter\"",
                "\"formfeed\\ftest\"",
                "\"backspace\\btest\"",
                "\"unicode\\u0001test\"",
                "\"unicode\\u001Ftest\"",
                "\"mix \\\"\\\\\\n\\r\\t\\b\\f\\u0002 end\""
        };

        for (int i = 0; i < inputs.length; i++) {
            StringWriter writer = new StringWriter();
            JsonWriter.writeBasicString(writer, inputs[i]);
            String actual = writer.toString();
            assertEquals("Failed at index " + i, expected[i], actual);
        }
    }
}
