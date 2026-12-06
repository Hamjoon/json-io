package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SDTest {

    @Test
    public void testWrite() {
        // Arrange – create a deterministic map (LinkedHashMap preserves insertion order)
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("int", 42);
        data.put("str", "hello");
        data.put("bool", true);

        // Act – write the map to JSON using JsonWriter
        JsonWriter writer = new JsonWriter();          // JsonWriter uses an internal StringBuilder
        writer.write(data);
        String json = writer.toString();

        // Assert – the JSON string must match the expected representation
        // LinkedHashMap guarantees the order, so we can compare the whole string.
        String expected = "{\"int\":42,\"str\":\"hello\",\"bool\":true}";
        assertEquals("JsonWriter should produce the correct JSON representation", expected, json);
    }
}
