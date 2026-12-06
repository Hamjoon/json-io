package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_STest {

    @Test
    public void testTabOut() throws Exception {
        // Prepare a JsonWriter that will write to a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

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
        String actual = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("tabOut should emit a newline and the correct number of tabs when prettyPrint is enabled",
                     expected, actual);

        // Now verify that when prettyPrint is disabled nothing is written
        baos.reset(); // clear buffer

        prettyPrintField.set(writer, false);
        writer.tabOut();

        assertEquals("tabOut should emit nothing when prettyPrint is disabled",
                     "", baos.toString(StandardCharsets.UTF_8.name()));
    }
}
