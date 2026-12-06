package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.assertEquals;

public class JsonWriter_writeBasicString_18_SBDTest {

    @Test
    public void testWriteBasicString() throws Exception {
        // Prepare a set of inputs and the expected quoted outputs.
        String[][] cases = {
                {"hello", "\"hello\""},
                {"", "\"\""},
                {"line\nbreak", "\"line\nbreak\""},
                {"tab\tchar", "\"tab\tchar\""},
                {"quote\"inside", "\"quote\"inside\""},
                {"mix \n\t\"\\", "\"mix \n\t\"\\\""}
        };

        for (String[] c : cases) {
            String input = c[0];
            String expected = c[1];

            Writer writer = new StringWriter();
            JsonWriter.writeBasicString(writer, input);
            String actual = writer.toString();

            assertEquals("Failed for input: [" + input + "]", expected, actual);
        }
    }
}
