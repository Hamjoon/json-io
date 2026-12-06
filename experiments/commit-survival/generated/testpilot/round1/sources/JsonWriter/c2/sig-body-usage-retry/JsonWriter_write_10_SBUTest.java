package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonReader;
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
        // Build a deterministic map (LinkedHashMap preserves insertion order)
        Map<String, Object> original = new LinkedHashMap<>();
        original.put("int", 42);
        original.put("str", "hello");
        original.put("bool", true);

        // Write the map to JSON using a ByteArrayOutputStream (the JsonWriter API requires an OutputStream)
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(original);
        writer.close();                     // ensure all data is flushed
        String json = baos.toString(StandardCharsets.UTF_8.name());

        // Basic sanity checks on the produced JSON
        assertNotNull("JSON output should not be null", json);
        assertThat(json, Matchers.containsString("\"int\":42"));
        assertThat(json, Matchers.containsString("\"str\":\"hello\""));
        assertThat(json, Matchers.containsString("\"bool\":true"));

        // Verify that the JSON can be read back to an equal map (round‑trip test)
        // JsonReader in recent versions provides a static read(String) method.
        Object readBack = JsonReader.read(json);
        assertTrue("Deserialized object should be a Map", readBack instanceof Map);
        assertEquals("Round‑trip map should be equal to the original", original, readBack);
    }
}
