package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_STest {

    @Test
    public void testWrite() {
        // Arrange – create a deterministic map so the JSON field order is predictable
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", "John");
        data.put("age", 30);
        data.put("active", true);

        // Act – write the map to JSON
        JsonWriter writer = new JsonWriter();
        writer.write(data);
        String json = writer.toString();

        // Assert – the JSON string must match the expected compact representation
        assertEquals("{\"name\":\"John\",\"age\":30,\"active\":true}", json);
    }
}
