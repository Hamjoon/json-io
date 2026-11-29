package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class JsonWriter_newLine_5_SBTest {

    @Test
    public void testNewLine() throws IOException {
        // Case 1: prettyPrint disabled – newLine should produce no output
        ByteArrayOutputStream baosNoPretty = new ByteArrayOutputStream();
        JsonWriter writerNoPretty = new JsonWriter(baosNoPretty, false);
        writerNoPretty.newLine();
        assertEquals("When prettyPrint is false, newLine() must not write anything",
                     "", baosNoPretty.toString(StandardCharsets.UTF_8.name()));

        // Case 2: prettyPrint enabled – newLine should write a line‑feed character
        ByteArrayOutputStream baosPretty = new ByteArrayOutputStream();
        JsonWriter writerPretty = new JsonWriter(baosPretty, true);
        writerPretty.newLine();
        assertEquals("When prettyPrint is true, newLine() must write a line‑feed",
                     "\n", baosPretty.toString(StandardCharsets.UTF_8.name()));
    }
}
