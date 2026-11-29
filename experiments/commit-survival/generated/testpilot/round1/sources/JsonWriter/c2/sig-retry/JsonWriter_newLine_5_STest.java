package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link JsonWriter#newLine()} method.
 */
public class JsonWriter_newLine_5_STest {

    @Test
    public void testNewLine() throws Exception {
        // Arrange – a ByteArrayOutputStream to capture output and a JsonWriter configured for pretty‑print.
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(sink);

        // JsonWriter only emits a line separator when pretty‑print is enabled.
        // The field is private, so we enable it via reflection.
        Field prettyPrintField = JsonWriter.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        prettyPrintField.set(writer, true);   // the field is a primitive boolean

        // Act – invoke the method under test.
        writer.newLine();

        // Assert – the underlying writer should contain exactly the system line separator.
        String output = sink.toString(StandardCharsets.UTF_8.name());
        assertThat("Output should start with a line separator", output,
                Matchers.startsWith(System.lineSeparator()));
        assertEquals("Only a line separator should have been written",
                System.lineSeparator(), output);
    }
}
