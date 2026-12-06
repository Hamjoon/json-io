package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonWriter#newLine()} method.
 */
public class JsonWriter_newLine_5_STest {

    @Test
    public void testNewLine() throws Exception {
        // Arrange – a StringWriter to capture output and a JsonWriter configured for pretty‑print.
        StringWriter sink = new StringWriter();
        JsonWriter writer = new JsonWriter(sink);

        // JsonWriter only emits a line separator when pretty‑print is enabled.
        // The field is private, so we enable it via reflection.
        Field prettyPrintField = JsonWriter.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        prettyPrintField.set(writer, Boolean.TRUE);

        // Act – invoke the method under test.
        writer.newLine();

        // Assert – the underlying writer should contain at least the system line separator.
        String output = sink.toString();
        assertThat("Output should start with a line separator", output,
                Matchers.startsWith(System.lineSeparator()));
        // No extra characters should be present for a fresh writer.
        assertEquals("Only a line separator should have been written",
                System.lineSeparator(), output);
    }
}
