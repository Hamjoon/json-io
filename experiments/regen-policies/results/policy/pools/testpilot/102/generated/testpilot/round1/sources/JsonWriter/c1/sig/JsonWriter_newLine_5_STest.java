package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_STest {

    @Test
    public void testNewLine() throws IOException {
        // Pretty‑print mode – a newline should be emitted
        StringWriter prettyOut = new StringWriter();
        JsonWriter prettyWriter = new JsonWriter(prettyOut, true);
        prettyWriter.newLine();
        assertEquals("\n", prettyOut.toString());

        // Compact mode – no newline should be emitted
        StringWriter compactOut = new StringWriter();
        JsonWriter compactWriter = new JsonWriter(compactOut, false);
        compactWriter.newLine();
        assertEquals("", compactOut.toString());
    }
}
