package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_newLine_5_SBTest {

    @Test
    public void testNewLine() throws IOException {
        // Case 1: prettyPrint disabled – newLine should produce no output
        StringWriter swNoPretty = new StringWriter();
        JsonWriter writerNoPretty = new JsonWriter(swNoPretty, false);
        writerNoPretty.newLine();
        assertEquals("When prettyPrint is false, newLine() must not write anything",
                     "", swNoPretty.toString());

        // Case 2: prettyPrint enabled – newLine should write a line‑feed character
        StringWriter swPretty = new StringWriter();
        JsonWriter writerPretty = new JsonWriter(swPretty, true);
        writerPretty.newLine();
        assertEquals("When prettyPrint is true, newLine() must write a line‑feed",
                     "\n", swPretty.toString());
    }
}
