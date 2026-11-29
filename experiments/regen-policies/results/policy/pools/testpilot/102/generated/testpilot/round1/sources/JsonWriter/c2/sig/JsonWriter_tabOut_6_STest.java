package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_STest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: create a JsonWriter that writes to a StringWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter writer = new JsonWriter(stringWriter);

        // Use reflection to set the private fields that control pretty‑printing
        // and the current indentation level.
        Field prettyPrintField = JsonWriter.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        prettyPrintField.set(writer, true);               // enable pretty printing

        Field indentField = JsonWriter.class.getDeclaredField("indent");
        indentField.setAccessible(true);
        indentField.setInt(writer, 3);                    // set indent level to 3

        // Act: invoke the method under test
        writer.tabOut();

        // Assert: the output should be a newline followed by three tab characters
        String expected = "\n\t\t\t";
        assertEquals("tabOut should emit a newline and the correct number of tabs",
                     expected, stringWriter.toString());

        // Verify that the indent level has not been altered by tabOut
        int indentAfter = indentField.getInt(writer);
        assertEquals("Indent level should remain unchanged after tabOut", 3, indentAfter);
    }
}
