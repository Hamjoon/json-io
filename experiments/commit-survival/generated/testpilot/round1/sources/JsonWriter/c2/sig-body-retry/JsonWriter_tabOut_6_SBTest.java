package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SBTest {

    @Test
    public void testTabOut() throws Exception {
        // -----------------------------------------------------------------
        // 1) When the indent level is 0, tabOut() should only emit a newline.
        // -----------------------------------------------------------------
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // Ensure the writer is in a known state (pretty‑print mode is not required
        // for tabOut – the method simply writes a newline and tabs based on the
        // current indent field).
        writer.tabOut();

        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("\n", result);

        // -----------------------------------------------------------------
        // 2) When the indent level is > 0, tabOut() should emit a newline
        //    followed by (indent‑1) tab characters.  The implementation of
        //    JsonWriter.tabOut() delegates to tab(out, -1) which writes:
        //        '\n' + (indent + -1) * '\t'
        // -----------------------------------------------------------------
        // Reset the ByteArrayOutputStream for the second part of the test.
        baos.reset();

        // Use reflection to set the private 'indent' field to a known value.
        Field indentField = JsonWriter.class.getDeclaredField("indent");
        indentField.setAccessible(true);
        indentField.setInt(writer, 4); // indent = 4 → expect 3 tabs after newline

        writer.tabOut();

        // Expected output: newline + 3 tab characters.
        String expected = "\n\t\t\t";
        result = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals(expected, result);
    }
}
