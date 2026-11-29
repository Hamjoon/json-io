package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_writeObject_15_STest {

    @Test
    public void testWriteObject() throws IOException {
        // Prepare a simple map to be serialized
        Map<String, Integer> map = new HashMap<>();
        map.put("answer", 42);

        // 1️⃣  writeObject with showType = false, bodyOnly = false
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);
        writer1.writeObject(map, false, false);
        writer1.flush();
        String json1 = baos1.toString(StandardCharsets.UTF_8.name());
        // Expected plain JSON representation without type information
        assertEquals("{\"answer\":42}", json1);

        // 2️⃣  writeObject with showType = true, bodyOnly = false
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);
        writer2.writeObject(map, true, false);
        writer2.flush();
        String json2 = baos2.toString(StandardCharsets.UTF_8.name());
        // When type information is requested, the output must contain the "@type" field
        assertTrue("JSON with type info should contain \"@type\"", json2.contains("\"@type\""));
        // The rest of the JSON should still contain the map entry
        assertTrue("JSON with type info should contain the map entry", json2.contains("\"answer\":42"));

        // 3️⃣  writeObject with showType = false, bodyOnly = true
        // bodyOnly=true should omit the outermost braces (the library writes only the body)
        ByteArrayOutputStream baos3 = new ByteArrayOutputStream();
        JsonWriter writer3 = new JsonWriter(baos3);
        writer3.writeObject(map, false, true);
        writer3.flush();
        String json3 = baos3.toString(StandardCharsets.UTF_8.name());
        // The result should be the inner content without surrounding braces
        assertEquals("\"answer\":42", json3);
    }
}
