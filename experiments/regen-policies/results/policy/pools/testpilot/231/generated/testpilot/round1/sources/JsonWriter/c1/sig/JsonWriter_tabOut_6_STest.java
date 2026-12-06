package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.lang.reflect.Field;

public class JsonWriter_tabOut_6_STest {

    @Test
    public void testTabOut() throws Exception {
        // Prepare a JsonWriter that will write to a StringWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter writer = new JsonWriter(stringWriter);

        // Use reflection to enable pretty‑print mode and set an indent level
        Field prettyPrintField = JsonWriter.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        prettyPrintField.set(writer, true);

        Field indentField = JsonWriter.class.getDeclaredField("indent");
        indentField.setAccessible(true);
        indentField.setInt(writer, 3);   // three levels of indentation

        // Invoke the method under test
        writer.tabOut();

        // Expected output: a newline followed by three tab characters
        String expected = "\n\t\t\t";
        assertEquals("tabOut should emit a newline and the correct number of tabs when prettyPrint is enabled",
                     expected, stringWriter.toString());

        // Now verify that when prettyPrint is disabled nothing is written
        stringWriter.getBuffer().setLength(0); // clear buffer

        prettyPrintField.set(writer, false);
        writer.tabOut();
        assertEquals("tabOut should emit nothing when prettyPrint is disabled",
                     "", stringWriter.toString());
    }
}
