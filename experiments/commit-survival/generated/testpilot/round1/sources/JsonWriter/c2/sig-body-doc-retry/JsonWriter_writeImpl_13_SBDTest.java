package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_writeImpl_13_SBDTest {

    @Test
    public void testWriteImpl() throws IOException {
        // 1. null should be written as the literal "null"
        ByteArrayOutputStream baosNull = new ByteArrayOutputStream();
        JsonWriter writerNull = new JsonWriter(baosNull);
        writerNull.writeImpl(null, false);
        assertEquals("null", baosNull.toString(StandardCharsets.UTF_8.name()));

        // 2. Security‑sensitive types (e.g., ProcessBuilder) must also be written as "null"
        ByteArrayOutputStream baosSec = new ByteArrayOutputStream();
        JsonWriter writerSec = new JsonWriter(baosSec);
        writerSec.writeImpl(new ProcessBuilder(), false);
        assertEquals("null", baosSec.toString(StandardCharsets.UTF_8.name()));

        // 3. A simple Map with string keys should be rendered as a JSON object
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("int", 42);
        map.put("bool", true);
        map.put("str", "text");

        ByteArrayOutputStream baosMap = new ByteArrayOutputStream();
        JsonWriter writerMap = new JsonWriter(baosMap);
        writerMap.writeImpl(map, false);
        // The exact ordering is preserved by LinkedHashMap
        String expectedJson = "{\"int\":42,\"bool\":true,\"str\":\"text\"}";
        assertEquals(expectedJson, baosMap.toString(StandardCharsets.UTF_8.name()));
    }
}
