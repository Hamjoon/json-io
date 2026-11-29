package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SDTest {

    @Test
    public void testTabOut() throws Exception {
        // ---------- case 1 : prettyPrint = true ----------
        StringWriter sw1 = new StringWriter();
        JsonWriter writer1 = new JsonWriter(sw1);               // default ctor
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
        assertEquals("tabOut should emit a newline followed by the correct indentation",
                expected.toString(), sw1.toString());

        // ---------- case 2 : prettyPrint = false ----------
        StringWriter sw2 = new StringWriter();
        JsonWriter writer2 = new JsonWriter(sw2);
        // ensure pretty‑print is disabled
        prettyPrintField.setBoolean(writer2, false);
        // set a non‑zero depth to prove that nothing is written when prettyPrint is false
        depthField.setInt(writer2, 3);
        writer2.tabOut();

        assertEquals("When prettyPrint is false, tabOut must produce no output",
                "", sw2.toString());
    }
}
