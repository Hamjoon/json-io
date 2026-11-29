package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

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

        // Act – write the map to JSON using a ByteArrayOutputStream
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);               // use the constructor that accepts an OutputStream
        writer.write(data);
        String json = out.toString(StandardCharsets.UTF_8);    // retrieve the generated JSON

        // Assert – the JSON string must match the expected compact representation
        assertEquals("{\"name\":\"John\",\"age\":30,\"active\":true}", json);
    }
}
