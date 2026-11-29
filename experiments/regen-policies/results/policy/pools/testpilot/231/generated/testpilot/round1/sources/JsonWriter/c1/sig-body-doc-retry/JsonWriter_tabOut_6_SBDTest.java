package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SBDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: create a JsonWriter that writes to a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // Enable pretty‑print mode (tabOut only writes when prettyPrint is true)
        Field prettyPrintField = JsonWriter.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        prettyPrintField.setBoolean(writer, true);

        // Set an initial indent level of 2 (so after tabOut it will become 1)
        Field indentField = JsonWriter.class.getDeclaredField("indent");
        indentField.setAccessible(true);
        indentField.setInt(writer, 2);

        // Act: invoke the method under test
        writer.tabOut();

        // Assert: the output should contain a line separator followed by a single space
        // (tabOut decrements the indent before writing the spaces)
        String expected = System.lineSeparator() + " ";
        String actual = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("Output after tabOut is not as expected", expected, actual);

        // Also verify that the internal indent counter was decreased by one
        int currentIndent = indentField.getInt(writer);
        assertEquals("Indent level should have been decreased by one", 1, currentIndent);
    }
}
