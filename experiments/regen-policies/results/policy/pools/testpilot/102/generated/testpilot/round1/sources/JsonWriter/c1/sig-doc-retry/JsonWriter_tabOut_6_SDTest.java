package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SDTest {

    @Test
    public void testTabOut() throws Exception {
        // ---------- case 1 : prettyPrint = true ----------
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);               // ctor expects OutputStream

        // force pretty‑print on
        Field prettyPrintField = JsonWriter.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        prettyPrintField.setBoolean(writer1, true);

        // set a known depth
        Field depthField = JsonWriter.class.getDeclaredField("depth");
        depthField.setAccessible(true);
        int depth = 2;
        depthField.setInt(writer1, depth);

        // obtain the indent string used by JsonWriter (normally two spaces)
        Field indentField = JsonWriter.class.getDeclaredField("indent");
        indentField.setAccessible(true);
        String indent = (String) indentField.get(writer1);

        // invoke the method under test
        writer1.tabOut();

        // build the expected output: newline + indent repeated 'depth' times
        StringBuilder expected = new StringBuilder();
        expected.append('\n');
        for (int i = 0; i < depth; i++) {
            expected.append(indent);
        }

        String actual = baos1.toString(StandardCharsets.UTF_8.name());
        assertEquals("tabOut should emit a newline followed by the correct indentation",
                expected.toString(), actual);

        // ---------- case 2 : prettyPrint = false ----------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);

        // ensure pretty‑print is disabled
        prettyPrintField.setBoolean(writer2, false);

        // set a non‑zero depth to prove that nothing is written when prettyPrint is false
        depthField.setInt(writer2, 3);
        writer2.tabOut();

        String actual2 = baos2.toString(StandardCharsets.UTF_8.name());
        assertEquals("When prettyPrint is false, tabOut must produce no output",
                "", actual2);
    }
}
