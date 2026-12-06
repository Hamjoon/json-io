package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.Writer;
import java.io.ByteArrayOutputStream;

public class JsonWriter_writeArrayElementIfMatching_8_STest {

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // JsonWriter requires an OutputStream; we provide a dummy one because the
        // method under test writes directly to the supplied Writer argument.
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        // ---------- matching class (String) ----------
        Writer outMatch = new StringWriter();
        boolean writtenMatch = jsonWriter.writeArrayElementIfMatching(String.class, "hello", false, outMatch);
        assertTrue("Method should return true when the object matches the component class", writtenMatch);
        assertEquals("JSON output for a matching String should be quoted", "\"hello\"", outMatch.toString());

        // ---------- non‑matching class (String vs Integer) ----------
        Writer outNoMatch = new StringWriter();
        boolean writtenNoMatch = jsonWriter.writeArrayElementIfMatching(Integer.class, "hello", false, outNoMatch);
        assertFalse("Method should return false when the object does NOT match the component class", writtenNoMatch);
        assertEquals("No output should be written for a non‑matching element", "", outNoMatch.toString());

        // ---------- matching class with showType = true ----------
        Writer outShowType = new StringWriter();
        boolean writtenShowType = jsonWriter.writeArrayElementIfMatching(String.class, "world", true, outShowType);
        assertTrue("Method should return true when showType is true and the object matches", writtenShowType);
        // When showType is true, JsonWriter includes a type hint. The exact format is:
        // {"@type":"java.lang.String","value":"world"}  (or similar)
        // We verify that the output contains the type hint and the value.
        String result = outShowType.toString();
        assertTrue("Output should contain the type hint when showType is true", result.contains("@type"));
        assertTrue("Output should contain the original string value", result.contains("world"));
    }
}
