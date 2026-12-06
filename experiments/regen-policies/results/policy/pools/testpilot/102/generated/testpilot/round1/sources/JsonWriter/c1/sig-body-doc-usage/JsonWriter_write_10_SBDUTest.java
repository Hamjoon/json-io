package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

public class JsonWriter_write_10_SBDUTest {

    @Test
    public void testWrite() {
        // Arrange: create a deterministic map (LinkedHashMap preserves insertion order)
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", "text");

        // Act: write the map to JSON using JsonWriter
        JsonWriter writer = new JsonWriter();
        writer.write(map);
        String json = writer.toString();

        // Assert: the JSON output matches the expected string exactly
        assertEquals("{\"a\":1,\"b\":\"text\"}", json);
    }
}
