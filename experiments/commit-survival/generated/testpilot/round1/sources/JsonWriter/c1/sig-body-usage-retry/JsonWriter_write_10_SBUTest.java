package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SBUTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: a deterministic map so the JSON order is predictable
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("num", 42);
        map.put("str", "hello");

        // JsonWriter expects an OutputStream, not a Writer.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        // Act: write the map to JSON
        writer.write(map);
        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert: the JSON contains the expected key/value pairs
        assertThat(json, Matchers.containsString("\"num\":42"));
        assertThat(json, Matchers.containsString("\"str\":\"hello\""));

        // The writer is configured to show type information (the default behavior of write(Object))
        // Therefore the output should contain an @type field with the concrete class name.
        assertThat(json, Matchers.containsString("@type"));
        assertThat(json, Matchers.containsString(LinkedHashMap.class.getName()));
    }
}
