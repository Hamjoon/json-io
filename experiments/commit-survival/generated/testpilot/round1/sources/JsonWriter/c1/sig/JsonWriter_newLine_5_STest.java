package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code JsonWriter#newLine()} method.
 */
public class JsonWriter_newLine_5_STest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a StringWriter to capture output and a JsonWriter configured for pretty‑print.
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Force pretty‑print mode and zero indentation via reflection (the fields are private).
        Accessor.set(jsonWriter, "prettyPrint", true);
        Accessor.set(jsonWriter, "indent", 0);

        // Act: invoke the method under test.
        jsonWriter.newLine();

        // Assert: the writer should contain exactly one newline character.
        assertEquals("\n", stringWriter.toString());
    }
}
