package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link JsonWriter#newLine()} method.
 */
public class JsonWriter_newLine_5_STest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a StringWriter to capture the output and a JsonWriter configured for pretty printing.
        StringWriter out = new StringWriter();
        JsonWriter writer = new JsonWriter(out, true);   // prettyPrint = true

        // Act: invoke newLine()
        writer.newLine();

        // Assert: the output should contain exactly one platform‑specific line separator.
        String expected = System.lineSeparator();
        assertEquals("JsonWriter.newLine() should write a single line separator", expected, out.toString());
    }
}
