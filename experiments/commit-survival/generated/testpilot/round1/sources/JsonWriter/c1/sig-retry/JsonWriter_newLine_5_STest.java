package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code JsonWriter#newLine()} method.
 */
public class JsonWriter_newLine_5_STest {

    @Test
    public void testNewLine() throws IOException, ReflectiveOperationException {
        // Arrange: a ByteArrayOutputStream to capture output and a JsonWriter.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Force pretty‑print mode and zero indentation via reflection (the fields are private).
        Field prettyPrintField = JsonWriter.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        prettyPrintField.set(jsonWriter, true);

        Field indentField = JsonWriter.class.getDeclaredField("indent");
        indentField.setAccessible(true);
        indentField.setInt(jsonWriter, 0);

        // Act: invoke the method under test.
        jsonWriter.newLine();

        // Assert: the writer should contain exactly one newline character.
        assertEquals("\n", baos.toString("UTF-8"));
    }
}
