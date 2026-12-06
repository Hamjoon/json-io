package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public class JsonWriter_write_10_SBDUTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a deterministic map (LinkedHashMap preserves insertion order)
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", "text");

        // Act: write the map to JSON using JsonWriter
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        writer.write(map);
        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert: the JSON output matches the expected string exactly
        assertEquals("{\"a\":1,\"b\":\"text\"}", json);
    }
}
