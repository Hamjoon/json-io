package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SBDTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a simple map that will be serialized.
        Map<String, Integer> map = new HashMap<>();
        map.put("alpha", 42);
        map.put("beta", 7);

        // Act: write the map to JSON using JsonWriter.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);   // JsonWriter writes to the supplied OutputStream
        writer.write(map);
        // Ensure all data is flushed to the underlying stream
        out.flush();

        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert: the resulting JSON must contain the expected key/value pairs.
        // JsonWriter adds type metadata (e.g., "@type") but we only care that the
        // logical content is present and correctly formatted.
        assertThat(json, Matchers.containsString("\"alpha\":42"));
        assertThat(json, Matchers.containsString("\"beta\":7"));
        // Also verify that the JSON is a JSON object (starts with '{' and ends with '}')
        assertTrue("JSON should start with '{'", json.trim().startsWith("{"));
        assertTrue("JSON should end with '}'", json.trim().endsWith("}"));
    }
}
