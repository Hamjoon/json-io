package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code JsonWriter#writeImpl(Object, boolean)} method.
 */
public class JsonWriter_writeImpl_13_STest {

    @Test
    public void testWriteImpl() throws Exception {
        // Arrange – a simple map that will be serialized
        Map<String, String> map = new HashMap<>();
        map.put("key", "value");

        // JsonWriter writes to the supplied OutputStream; we capture the output with a ByteArrayOutputStream
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        // Act – invoke the method under test with showType = true so that type information is emitted
        writer.writeImpl(map, true);

        // Assert – the generated JSON must contain the type marker and the map entry
        String json = out.toString(StandardCharsets.UTF_8.name());

        // The json‑io library prefixes type information with "@type"
        assertTrue("JSON should contain type information", json.contains("@type"));
        // The fully‑qualified class name of the map should be present
        assertTrue("JSON should contain the map's class name", json.contains("java.util.HashMap"));
        // The actual key/value pair must be present
        assertTrue("JSON should contain the map entry", json.contains("\"key\":\"value\""));
    }
}
