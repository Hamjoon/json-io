package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#newLine()}.
 */
public class JsonWriter_newLine_5_SDTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a ByteArrayOutputStream to capture output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Act: write a newline, then some text, then another newline
        jsonWriter.newLine();               // first newline
        jsonWriter.write("test");           // some content
        jsonWriter.newLine();               // second newline

        // Flush to ensure all data is written to the underlying stream
        jsonWriter.flush();

        // Convert the captured bytes to a String (UTF‑8 is the default charset used by JsonWriter)
        String actual = baos.toString(StandardCharsets.UTF_8.name());

        // Assert: the captured string should contain exactly "\n" before and after "test"
        String expected = "\n" + "test" + "\n";
        assertEquals("JsonWriter should insert a newline character when newLine() is called",
                     expected, actual);
    }
}
