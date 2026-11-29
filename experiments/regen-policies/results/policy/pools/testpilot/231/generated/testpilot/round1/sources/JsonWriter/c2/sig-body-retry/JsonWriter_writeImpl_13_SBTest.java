package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_writeImpl_13_SBTest {

    @Test
    public void testWriteImpl() throws IOException {
        // 1. Normal primitive value should be written as JSON literal
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);
        writer1.writeImpl(42, false);               // showType = false
        writer1.flush();
        assertEquals("42", baos1.toString(StandardCharsets.UTF_8.name()));

        // 2. Null value should be written as JSON null
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);
        writer2.writeImpl(null, false);
        writer2.flush();
        assertEquals("null", baos2.toString(StandardCharsets.UTF_8.name()));

        // 3. Security‑sensitive types (ProcessBuilder) must be written as null regardless of value
        ByteArrayOutputStream baos3 = new ByteArrayOutputStream();
        JsonWriter writer3 = new JsonWriter(baos3);
        ProcessBuilder pb = new ProcessBuilder("echo", "test");
        writer3.writeImpl(pb, false);
        writer3.flush();
        assertEquals("null", baos3.toString(StandardCharsets.UTF_8.name()));

        // 4. When showType is true for a simple value, json‑io writes the type wrapper.
        //    For an Integer the output should be {"@type":"java.lang.Integer","value":42}
        ByteArrayOutputStream baos4 = new ByteArrayOutputStream();
        JsonWriter writer4 = new JsonWriter(baos4);
        writer4.writeImpl(42, true);                // showType = true
        writer4.flush();
        String json = baos4.toString(StandardCharsets.UTF_8.name());
        assertTrue(json.contains("@type"));
        assertTrue(json.contains("java.lang.Integer"));
        assertTrue(json.contains("42"));
    }
}
