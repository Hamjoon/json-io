package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_writeImpl_13_SBTest {

    @Test
    public void testWriteImpl() throws IOException {
        // 1. Normal primitive value should be written as JSON literal
        StringWriter sw1 = new StringWriter();
        JsonWriter writer1 = new JsonWriter(sw1);
        writer1.writeImpl(42, false);               // showType = false
        assertEquals("42", sw1.toString());

        // 2. Null value should be written as JSON null
        StringWriter sw2 = new StringWriter();
        JsonWriter writer2 = new JsonWriter(sw2);
        writer2.writeImpl(null, false);
        assertEquals("null", sw2.toString());

        // 3. Security‑sensitive types (ProcessBuilder) must be written as null regardless of value
        StringWriter sw3 = new StringWriter();
        JsonWriter writer3 = new JsonWriter(sw3);
        ProcessBuilder pb = new ProcessBuilder("echo", "test");
        writer3.writeImpl(pb, false);
        assertEquals("null", sw3.toString());

        // 4. When showType is true for a simple value, json‑io writes the type wrapper.
        //    For an Integer the output should be {"@type":"java.lang.Integer","value":42}
        StringWriter sw4 = new StringWriter();
        JsonWriter writer4 = new JsonWriter(sw4);
        writer4.writeImpl(42, true);                // showType = true
        // The exact format may vary with library version; we assert that the type information is present.
        String json = sw4.toString();
        assertTrue(json.contains("@type"));
        assertTrue(json.contains("java.lang.Integer"));
        assertTrue(json.contains("42"));
    }
}
