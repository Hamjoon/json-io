package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_STest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: create a JsonWriter that writes to a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // Use reflection to set the private fields that control pretty‑printing
        // and the current indentation level.
        Field prettyPrintField = JsonWriter.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        prettyPrintField.set(writer, true);               // enable pretty printing

        Field indentField = JsonWriter.class.getDeclaredField("indent");
        indentField.setAccessible(true);
        indentField.setInt(writer, 3);                     // set indent level to 3

        // Act: invoke the method under test
        writer.tabOut();

        // Assert: the output should be a newline followed by three tab characters
        String actual = new String(baos.toByteArray(), StandardCharsets.UTF_8);
        String expected = "\n\t\t\t";
        assertEquals("tabOut should emit a newline and the correct number of tabs",
                     expected, actual);

        // Verify that the indent level has not been altered by tabOut
        int indentAfter = indentField.getInt(writer);
        assertEquals("Indent level should remain unchanged after tabOut", 3, indentAfter);
    }
}
