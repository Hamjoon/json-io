package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests the {@code JsonWriter#newLine()} method.
 */
public class JsonWriter_newLine_5_SBTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange – a writer that captures the output
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Force a known indentation level (e.g., 2) so we can verify the tabbing after the newline.
        // The field name used by JsonWriter for indentation is "indent".
        Accessor.set(jsonWriter, "indent", 2);

        // Act – write a new line
        jsonWriter.newLine();

        // Assert – the output should start with a line‑separator and be followed by the expected
        // amount of indentation (two tab characters or two spaces, depending on the implementation).
        String result = stringWriter.toString();

        // The first character(s) must be a line separator.
        assertThat("Result should start with a line separator",
                result, Matchers.startsWith(System.lineSeparator()));

        // After the line separator there should be at least two indentation characters.
        String afterNewLine = result.substring(System.lineSeparator().length());
        assertTrue("There should be at least two indentation characters after the newline",
                afterNewLine.length() >= 2);
    }
}
