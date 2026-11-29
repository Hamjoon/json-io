package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_STest {

    @Test
    public void testNewLine() throws IOException {
        // Pretty‑print mode – a newline should be emitted
        ByteArrayOutputStream prettyOut = new ByteArrayOutputStream();
        JsonWriter prettyWriter = new JsonWriter(prettyOut, true);
        prettyWriter.newLine();
        assertEquals("\n", prettyOut.toString(StandardCharsets.UTF_8.name()));

        // Compact mode – no newline should be emitted
        ByteArrayOutputStream compactOut = new ByteArrayOutputStream();
        JsonWriter compactWriter = new JsonWriter(compactOut, false);
        compactWriter.newLine();
        assertEquals("", compactOut.toString(StandardCharsets.UTF_8.name()));
    }
}
