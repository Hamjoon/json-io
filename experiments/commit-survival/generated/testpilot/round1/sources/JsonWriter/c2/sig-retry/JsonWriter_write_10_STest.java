package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests the {@code JsonWriter#write(Object)} instance method.
 * The test creates a deterministic {@link LinkedHashMap}, writes it to a {@link ByteArrayOutputStream}
 * via {@code JsonWriter}, and verifies that the produced JSON string matches the expected
 * representation.
 */
public class JsonWriter_write_10_STest {

    @Test
    public void testWrite() throws Exception {
        // Arrange – a deterministic map so the JSON field order is predictable
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("intValue", 42);
        data.put("stringValue", "hello");
        data.put("booleanValue", true);

        // Act – write the map to a ByteArrayOutputStream using JsonWriter
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        writer.write(data);
        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert – the JSON string must exactly match the expected format
        // JsonWriter does not add whitespace by default.
        String expected = "{\"intValue\":42,\"stringValue\":\"hello\",\"booleanValue\":true}";
        assertEquals("JsonWriter should produce the correct JSON representation of the map", expected, json);
    }
}
