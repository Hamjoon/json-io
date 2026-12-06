package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_writeImpl_13_SBDTest {

    @Test
    public void testWriteImpl() throws IOException {
        // 1. null should be written as the literal "null"
        StringWriter swNull = new StringWriter();
        JsonWriter writerNull = new JsonWriter(swNull);
        writerNull.writeImpl(null, false);
        assertEquals("null", swNull.toString());

        // 2. Security‑sensitive types (e.g., ProcessBuilder) must also be written as "null"
        StringWriter swSec = new StringWriter();
        JsonWriter writerSec = new JsonWriter(swSec);
        writerSec.writeImpl(new ProcessBuilder(), false);
        assertEquals("null", swSec.toString());

        // 3. A simple Map with string keys should be rendered as a JSON object
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("int", 42);
        map.put("bool", true);
        map.put("str", "text");

        StringWriter swMap = new StringWriter();
        JsonWriter writerMap = new JsonWriter(swMap);
        writerMap.writeImpl(map, false);
        // The exact ordering is preserved by LinkedHashMap
        String expectedJson = "{\"int\":42,\"bool\":true,\"str\":\"text\"}";
        assertEquals(expectedJson, swMap.toString());
    }
}
