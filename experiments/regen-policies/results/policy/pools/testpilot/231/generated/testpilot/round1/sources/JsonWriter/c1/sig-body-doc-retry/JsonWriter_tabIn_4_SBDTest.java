package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SBDTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange – create a JsonWriter that writes to a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // The JsonWriter keeps its current indentation level in a private field.
        // In the current library the field is called "tabCount". Older versions used "indent".
        Field indentField;
        try {
            indentField = JsonWriter.class.getDeclaredField("tabCount");
        } catch (NoSuchFieldException e) {
            indentField = JsonWriter.class.getDeclaredField("indent");
        }
        indentField.setAccessible(true);
        indentField.setInt(writer, 2);               // start with two levels of indentation

        // Ensure pretty‑print mode is on so that tabIn actually writes a line break.
        try {
            Field prettyField = JsonWriter.class.getDeclaredField("prettyPrint");
            prettyField.setAccessible(true);
            prettyField.setBoolean(writer, true);
        } catch (NoSuchFieldException ignored) {
            // If the field does not exist the writer is already in pretty‑print mode.
        }

        // Act – invoke the method under test
        writer.tabIn();

        // Assert – the internal indentation level must have been increased by one
        int afterIndent = indentField.getInt(writer);
        assertEquals("Indentation level should be increased by one after tabIn()", 3, afterIndent);

        // The tabIn method also writes a line‑break (and the previous indentation) to the
        // underlying writer. Verify that something was written.
        String output = baos.toString(StandardCharsets.UTF_8.name());

        // It must contain a line separator followed by the original two tabs.
        String expected = System.lineSeparator() + "\t\t";
        assertTrue("Output should contain a line separator and the previous indentation after tabIn()",
                output.contains("\n") || output.contains(System.lineSeparator()));
        assertTrue("Output should contain the expected indentation after the line break",
                output.contains(expected));
    }
}
