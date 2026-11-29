package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code JsonWriter#newLine()} method.
 */
public class JsonWriter_newLine_5_SBTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange – a writer that captures the output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Force a known indentation level (e.g., 2) so we can verify the tabbing after the newline.
        // The field name used by JsonWriter for indentation is "indent".
        Accessor.set(jsonWriter, "indent", Integer.valueOf(2));

        // Act – write a new line
        jsonWriter.newLine();

        // Assert – the output should start with a line‑separator and be followed by the expected
        // amount of indentation (two indentation characters, whatever the implementation uses).
        String result = baos.toString(StandardCharsets.UTF_8.name());

        // The first character(s) must be a line separator.
        assertThat("Result should start with a line separator",
                result, Matchers.startsWith(System.lineSeparator()));

        // After the line separator there should be at least two indentation characters.
        String afterNewLine = result.substring(System.lineSeparator().length());
        assertTrue("There should be at least two indentation characters after the newline",
                afterNewLine.length() >= 2);
    }
}
