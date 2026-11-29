package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_SBDTest {

    @Test
    public void testWrite() {
        // Arrange: a deterministic map so the JSON order is predictable
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", "John");
        map.put("age", 30);
        map.put("active", true);

        // Act: write the map to JSON
        JsonWriter writer = new JsonWriter();
        writer.write(map);
        String json = writer.toString();

        // Assert: basic sanity checks on the produced JSON
        assertNotNull("JSON output should not be null", json);
        String trimmed = json.trim();
        assertTrue("JSON should start with '{'", trimmed.startsWith("{"));
        assertTrue("JSON should end with '}'", trimmed.endsWith("}"));

        // Verify that each entry appears correctly in the JSON string
        assertThat(json, Matchers.containsString("\"name\":\"John\""));
        assertThat(json, Matchers.containsString("\"age\":30"));
        assertThat(json, Matchers.containsString("\"active\":true"));
    }
}
