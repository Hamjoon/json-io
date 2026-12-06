package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange – create a JsonWriter that writes to a StringWriter
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);

        // Force pretty‑print mode (tabOut only writes when prettyPrint == true)
        Accessor.setFieldValue(writer, "prettyPrint", true);

        // Set a known depth and tabSize so we can predict the output
        int depth = 3;
        int tabSize = 2;               // each level = 2 spaces
        Accessor.setFieldValue(writer, "depth", depth);
        Accessor.setFieldValue(writer, "tabSize", tabSize);

        // Ensure the internal tab buffer is null so tabOut will allocate it
        Accessor.setFieldValue(writer, "tab", null);

        // Act – invoke the method under test
        writer.tabOut();

        // Assert – the output should be a newline followed by depth*tabSize spaces
        String expected = "\n" + " ".repeat(depth * tabSize);
        assertEquals("Incorrect indentation produced by tabOut()", expected, sw.toString());

        // Additionally verify that the internal tab buffer was created and is large enough
        char[] tabBuffer = (char[]) Accessor.getFieldValue(writer, "tab");
        assertNotNull("Internal tab buffer should have been allocated", tabBuffer);
        assertTrue("Internal tab buffer should be at least as large as needed",
                tabBuffer.length >= depth * tabSize);
    }
}
