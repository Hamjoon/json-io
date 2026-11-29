package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SDTest {

    /** Helper to set a (possibly private) field via reflection. */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Helper to get a (possibly private) field via reflection. */
    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testTabOut() throws Exception {
        // Arrange – create a JsonWriter that writes to a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // Force pretty‑print mode (tabOut only writes when prettyPrint == true)
        setField(writer, "prettyPrint", true);

        // Set a known depth and tabSize so we can predict the output
        int depth = 3;
        int tabSize = 2;               // each level = 2 spaces
        setField(writer, "depth", depth);
        setField(writer, "tabSize", tabSize);

        // Ensure the internal tab buffer is null so tabOut will allocate it
        setField(writer, "tab", null);

        // Act – invoke the method under test
        writer.tabOut();

        // Assert – the output should be a newline followed by depth*tabSize spaces
        String expected = "\n" + " ".repeat(depth * tabSize);
        String actual = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("Incorrect indentation produced by tabOut()", expected, actual);

        // Additionally verify that the internal tab buffer was created and is large enough
        char[] tabBuffer = (char[]) getField(writer, "tab");
        assertNotNull("Internal tab buffer should have been allocated", tabBuffer);
        assertTrue("Internal tab buffer should be at least as large as needed",
                tabBuffer.length >= depth * tabSize);
    }
}
