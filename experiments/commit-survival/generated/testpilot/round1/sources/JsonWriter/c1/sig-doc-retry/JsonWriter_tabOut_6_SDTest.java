package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: a writer that captures output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // Act: increase indentation twice, then out‑dent once and write a value
        writer.tabIn();   // level 1
        writer.tabIn();   // level 2
        writer.tabOut();  // back to level 1, should emit a newline + one indent
        writer.writeValue("x"); // writes the JSON string literal

        // Assert: the output should contain a newline followed by a single indent (2 spaces)
        // and then the quoted string value.
        String actual = baos.toString(StandardCharsets.UTF_8.name());
        String expected = "\n  \"x\"";
        assertEquals(expected, actual);
    }
}
