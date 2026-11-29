package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SDTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange – create a deterministic map (LinkedHashMap preserves insertion order)
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("int", 42);
        data.put("str", "hello");
        data.put("bool", true);

        // Act – write the map to JSON using JsonWriter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);   // JsonWriter requires an OutputStream
        writer.write(data);
        String json = baos.toString(StandardCharsets.UTF_8.name());

        // Assert – the JSON string must match the expected representation
        // LinkedHashMap guarantees the order, so we can compare the whole string.
        String expected = "{\"int\":42,\"str\":\"hello\",\"bool\":true}";
        assertEquals("JsonWriter should produce the correct JSON representation", expected, json);
    }
}
