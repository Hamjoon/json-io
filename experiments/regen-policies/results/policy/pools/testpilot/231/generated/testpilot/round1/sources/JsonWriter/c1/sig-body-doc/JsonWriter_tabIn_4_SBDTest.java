package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SBDTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange – create a JsonWriter that writes to a StringWriter
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);

        // The JsonWriter keeps its current indentation level in a private field.
        // In the current library the field is called "tabCount".  Older versions used
        // "indent".  We locate whichever exists and set it to a known value (2).
        Field indentField;
        try {
            indentField = JsonWriter.class.getDeclaredField("tabCount");
        } catch (NoSuchFieldException e) {
            indentField = JsonWriter.class.getDeclaredField("indent");
        }
        indentField.setAccessible(true);
        indentField.setInt(writer, 2);               // start with two levels of indentation

        // Act – invoke the method under test
        writer.tabIn();

        // Assert – the internal indentation level must have been decreased by one
        int afterIndent = indentField.getInt(writer);
        assertEquals("Indentation level should be decreased by one after tabIn()", 1, afterIndent);

        // The tabIn method also writes a line‑break (and the new indentation) to the
        // underlying writer.  Verify that something was written.
        String output = sw.toString();
        assertTrue("Output should contain a line separator after tabIn()", 
                   output.contains("\n") || output.contains(System.lineSeparator()));
    }
}
