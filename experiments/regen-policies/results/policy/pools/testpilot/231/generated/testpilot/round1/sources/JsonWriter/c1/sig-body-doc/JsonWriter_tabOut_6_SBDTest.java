package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SBDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: create a JsonWriter that writes to a StringWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter writer = new JsonWriter(stringWriter);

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

        // Assert: the output should contain a line separator followed by two spaces
        String expected = System.lineSeparator() + "  ";
        assertEquals("Output after tabOut is not as expected", expected, stringWriter.toString());

        // Also verify that the internal indent counter was decreased by one
        int currentIndent = indentField.getInt(writer);
        assertEquals("Indent level should have been decreased by one", 1, currentIndent);
    }
}
