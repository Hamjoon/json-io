package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_STest {

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        JsonWriter writer = new JsonWriter();

        // ---------- case 1: matching type (Integer) ----------
        Writer out1 = new StringWriter();
        boolean written1 = writer.writeArrayElementIfMatching(Integer.class, 42, false, out1);
        assertTrue("Method should return true when the object matches the component class", written1);
        assertEquals("42", out1.toString());

        // ---------- case 2: non‑matching type (String component, Integer value) ----------
        Writer out2 = new StringWriter();
        boolean written2 = writer.writeArrayElementIfMatching(String.class, 42, false, out2);
        assertFalse("Method should return false when the object does NOT match the component class", written2);
        assertEquals("Writer should remain untouched when there is no match", "", out2.toString());

        // ---------- case 3: matching type with showType = true ----------
        // When showType is true the writer adds a type hint. The exact format depends on JsonWriter
        // implementation, but we can at least verify that something is written and that the method
        // still reports a successful write.
        Writer out3 = new StringWriter();
        boolean written3 = writer.writeArrayElementIfMatching(Integer.class, 7, true, out3);
        assertTrue("Method should still return true when showType is true and the type matches", written3);
        String result3 = out3.toString();
        // The result must contain the numeric value; the type hint (if any) will also be present.
        assertThat("Output should contain the numeric value when showType is true", result3, org.hamcrest.Matchers.containsString("7"));
    }
}
